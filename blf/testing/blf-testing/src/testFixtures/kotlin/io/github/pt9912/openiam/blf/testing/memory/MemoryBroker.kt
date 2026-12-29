package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.testing.BrokerFixture
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.ContractEnvironment
import io.github.pt9912.openiam.blf.testing.MessagingContract
import io.github.pt9912.openiam.blf.testing.StoredMessage
import io.github.pt9912.openiam.blf.testing.TargetViolation
import java.io.IOException
import java.io.UncheckedIOException
import java.time.Duration
import java.util.UUID

/**
 * Broker mit [BrokerFixture.NODES] Knoten im Speicher und dem Adapter davor: Eine Nachricht gilt als bestätigt, wenn
 * mindestens zwei Knoten sie führen; ein Verbraucherfaden stellt sie jedem passenden Abonnement zu, bis die
 * Verarbeitung `ACKNOWLEDGE` liefert (SPEC-429 Nr. 2, Nr. 6 und Nr. 12). Mit [duplicateDeliveries] stellt er jede
 * Nachricht doppelt zu (SPEC-429 Nr. 3: mindestens einmal); mit [subscribesPerTarget] abonniert er je Ziel und stellt
 * jeder Rolle auch Typen zu, die sie nicht verarbeitet (SPEC-429 Nr. 6: sie quittiert sie mit `ACKNOWLEDGE`);
 * [close] beendet den Verbraucherfaden. Verbraucher und verspätetes Ablegen warten auf [clock].
 */
class MemoryBroker(
    private val intake: MessageIntakePort,
    private val defect: EngineDefect?,
    private val duplicateDeliveries: Boolean = false,
    private val subscribesPerTarget: Boolean = false,
    private val clock: ContractClock = ContractClock.wall(),
) : MessagePublisher,
    BrokerFixture,
    ContractEnvironment,
    AutoCloseable {
    private class Held(val message: OutboundMessage, val key: String, val nodes: MutableSet<Int>)

    private class Subscription(val name: String, val types: Set<String>, var active: Boolean) {
        val unacknowledged = LinkedHashSet<UUID>()
        val deliveries = HashMap<UUID, Int>()
    }

    private val held = LinkedHashMap<UUID, Held>()
    private val subscriptions = LinkedHashMap<String, Subscription>()
    private val running = BooleanArray(BrokerFixture.NODES) { true }
    private val removed = BooleanArray(BrokerFixture.NODES)
    private var violated: TargetViolation? = null
    private var reachable = true
    private var full = false
    private var consumers = true
    private var readRight = true
    private var unchecked = false

    @Volatile
    private var closed = false

    /** Wahr, sobald der Verbraucher seine Schleife verlassen hat. */
    @Volatile
    private var stopped = false

    private val consumer: Thread

    override val violations = listOf(
        TargetViolation(TARGET, "replication.factor"),
        TargetViolation(TARGET, "min.insync.replicas"),
        TargetViolation(TARGET, "unclean.leader.election"),
    )

    override val leaderNode = 0

    init {
        consumer = clock.start(CONSUMER_THREAD, ::consume)
    }

    override fun close() {
        closed = true
        consumer.interrupt()
        clock.changed()
        clock.awaitUntil(CLOSE_WAIT) { stopped }
    }

    @Synchronized
    override fun verify(request: BrokerVerification): BrokerVerdict {
        if (!reachable) return unreachableVerdict()
        if (!readRight && defect != EngineDefect.IGNORES_MISSING_READ_RIGHT) throw invalid(TARGET, "read")
        val breach = violated.takeIf { checksTargets(request.durability) && !unchecked }
        if (breach != null) {
            if (defect == EngineDefect.CREATES_BEFORE_REJECTING) bind(request)
            throw invalid(breach.target, breach.setting)
        }
        bind(request)
        return BrokerVerdict.VERIFIED
    }

    private fun unreachableVerdict(): BrokerVerdict {
        if (defect == EngineDefect.UNREACHABLE_AS_INVALID) throw invalid(TARGET, "connection")
        return BrokerVerdict.UNREACHABLE
    }

    private fun checksTargets(durability: Durability): Boolean = when (durability) {
        Durability.REQUIRED -> defect != EngineDefect.ACCEPTS_VIOLATING_TARGET
        Durability.DEVIATION -> defect == EngineDefect.DEVIATION_STILL_CHECKED
    }

    private fun invalid(target: String, setting: String): BlfException {
        val named = if (defect == EngineDefect.ERROR_WITHOUT_TARGET) "" else "Ziel $target"
        val configured = if (defect == EngineDefect.ERROR_WITHOUT_SETTING) "" else ", Einstellung $setting"
        return BlfException(ErrorCode.MESSAGING_CONFIGURATION_INVALID, "$named$configured")
    }

    private fun bind(request: BrokerVerification) {
        val late = defect == EngineDefect.SUBSCRIPTION_STARTS_AT_FIRST_RECEIVE && !consumers
        for (wanted in request.subscriptions) {
            val types = wanted.types.filter { defect != EngineDefect.IGNORES_RELATION_TYPE || it != RELATION_TYPE }
            subscriptions.getOrPut(wanted.name) { Subscription(wanted.name, types.toSet(), !late) }
        }
    }

    @Synchronized
    override fun publish(message: OutboundMessage) {
        if (!reachable) {
            return refuse(
                EngineDefect.PUBLISH_OK_WHEN_UNREACHABLE,
                UncheckedIOException(IOException("Broker nicht erreichbar")),
            )
        }
        if (full) return refuse(EngineDefect.PUBLISH_OK_WHEN_FULL, IllegalStateException("Speicher voll"))
        val up = (0 until BrokerFixture.NODES).filter { running[it] && !removed[it] }
        val needed = if (defect == EngineDefect.CONFIRMS_WITH_ONE_COPY) 1 else REQUIRED_COPIES
        check(up.size >= needed) { "nur ${up.size} Knoten verfügbar" }
        val holders = when (defect) {
            EngineDefect.LEADER_ONLY_COPY -> setOf(leaderNode)
            EngineDefect.CONFIRMS_WITH_ONE_COPY -> setOf(up.first())
            else -> up.toSet()
        }
        if (defect == EngineDefect.PUBLISH_BEFORE_STORED) {
            clock.start(LATE_THREAD) {
                if (!clock.awaitUntil(LATE_STORE) { closed }) synchronized(this) { store(message, holders) }
            }
        } else {
            store(message, holders)
        }
    }

    private fun refuse(swallowing: EngineDefect, failure: Exception) {
        if (defect != swallowing) throw failure
    }

    private fun store(message: OutboundMessage, holders: Set<Int>) {
        val key = if (defect == EngineDefect.CHANGES_KEY) message.key.lowercase() else message.key
        held[message.messageId] = Held(message, key, holders.toMutableSet())
        val matching = subscriptions.values.filter {
            (message.type in it.types || subscribesPerTarget) && it.active
        }
        val receivers = if (defect == EngineDefect.ONE_ROLE_ONLY) matching.take(1) else matching
        if (consumers || defect != EngineDefect.DROPS_WHILE_CONSUMERS_DOWN) {
            receivers.forEach { it.unacknowledged.add(message.messageId) }
        }
    }

    @Synchronized
    override fun violate(violation: TargetViolation) {
        violated = violation
    }

    @Synchronized
    override fun restoreTargets() {
        violated = null
    }

    @Synchronized
    override fun reachable(): Boolean = reachable && !full && readRight && consumers && violated == null &&
        running.indices.all { removed[it] || running[it] }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
        if (reachable && defect == EngineDefect.UNREACHABLE_THEN_UNCHECKED) unchecked = true
    }

    @Synchronized
    override fun setStorageFull(full: Boolean) {
        this.full = full
    }

    @Synchronized
    override fun setNodeRunning(index: Int, running: Boolean) {
        if (!removed[index]) this.running[index] = running
    }

    @Synchronized
    override fun removeNode(index: Int) {
        removed[index] = true
        running[index] = false
        held.values.forEach { it.nodes.remove(index) }
    }

    @Synchronized
    override fun setConsumersRunning(running: Boolean) {
        consumers = running
    }

    @Synchronized
    override fun setReadRight(granted: Boolean) {
        readRight = granted
    }

    @Synchronized
    override fun stored(messageId: UUID): StoredMessage? = held[messageId]?.let {
        StoredMessage(it.message.type, it.key, it.message.headers, it.nodes.size)
    }

    @Synchronized
    override fun state(): String = "subscriptions=${subscriptions.keys}; violated=$violated"

    private class Due(val subscription: Subscription, val id: UUID, val message: OutboundMessage)

    private fun consume() {
        try {
            while (!closed) {
                val due = synchronized(this) { dueDeliveries() }
                due.forEach(::deliver)
                if (duplicateDeliveries) due.forEach(::deliver)
                clock.awaitUntil(POLL) { closed }
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } finally {
            stopped = true
        }
    }

    private fun dueDeliveries(): List<Due> {
        if (!consumers) return emptyList()
        subscriptions.values.forEach { it.active = true }
        return subscriptions.values.flatMap { subscription ->
            subscription.unacknowledged.mapNotNull { id ->
                held[id]?.takeIf(::servable)?.let { Due(subscription, id, it.message) }
            }
        }
    }

    private fun servable(entry: Held) = entry.nodes.any { running[it] && !removed[it] }

    private fun deliver(due: Due) {
        val message = due.message
        val redelivery = (due.subscription.deliveries[due.id] ?: 0) > 0
        val inbound = InboundMessage(typeOf(message), headersOf(message), bodyOf(message, redelivery))
        val name = due.subscription.name.let { if (defect == EngineDefect.RENAMES_SUBSCRIPTION) it.lowercase() else it }
        val result = runCatching { intake.receive(name, inbound) }
        synchronized(this) { conclude(due, result) }
    }

    private fun typeOf(message: OutboundMessage) =
        if (defect == EngineDefect.CHANGES_TYPE) message.type.lowercase() else message.type

    private fun headersOf(message: OutboundMessage) =
        if (defect == EngineDefect.DROPS_HEADERS) message.headers.filterKeys { it in KEPT_HEADERS } else message.headers

    private fun bodyOf(message: OutboundMessage, redelivery: Boolean) = when {
        defect == EngineDefect.CHANGES_BODY -> String(message.body, Charsets.UTF_8).toByteArray()
        defect == EngineDefect.EMPTIES_BODY_ON_REDELIVERY && redelivery -> ByteArray(0)
        else -> message.body
    }

    private fun conclude(due: Due, result: Result<IntakeResult>) {
        val subscription = due.subscription
        val count = (subscription.deliveries[due.id] ?: 0) + 1
        subscription.deliveries[due.id] = count
        val acknowledged = result.getOrNull() == IntakeResult.ACKNOWLEDGE
        val abandoned = when {
            result.isFailure -> defect == EngineDefect.NO_REDELIVERY_AFTER_ABORT
            !acknowledged -> defect == EngineDefect.NO_REDELIVERY_AFTER_RETRY
            else -> false
        }
        val dropped = defect == EngineDefect.DROPS_AFTER_MAX_DELIVERIES && count >= MAX_DELIVERIES
        if (acknowledged && defect == EngineDefect.ACKNOWLEDGE_REMOVES_FOR_ALL_ROLES) {
            subscriptions.values.forEach { it.unacknowledged.remove(due.id) }
        }
        if (acknowledged || abandoned || dropped) subscription.unacknowledged.remove(due.id)
    }

    private companion object {
        const val CONSUMER_THREAD = "memory-broker-consumer"
        const val LATE_THREAD = "memory-broker-late-store"
        val CLOSE_WAIT: Duration = Duration.ofSeconds(1)
        const val RELATION_TYPE = MessagingContract.RELATION_TYPE
        const val TARGET = "contract-target"
        const val REQUIRED_COPIES = 2
        val POLL: Duration = Duration.ofMillis(3)
        val LATE_STORE: Duration = Duration.ofMillis(200)
        const val MAX_DELIVERIES = 25
        val KEPT_HEADERS = setOf("tenantId", "messageId")
    }
}
