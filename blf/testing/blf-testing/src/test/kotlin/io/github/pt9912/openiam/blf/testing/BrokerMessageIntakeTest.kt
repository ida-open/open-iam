package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.VerifiedBrokerEvent
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Nachrichteneingang gegen die Doubles des Testkits: Abweisungen mit Signal,
 * die Spur der Outbox als Quelle von Urhebern und Prüfwert und die Brokerprüfung vor der Empfangsfreigabe.
 */
internal class BrokerMessageIntakeTest {
    private val world = EngineWorld(TENANT, FOREIGN)
    private val observability = MemoryObservability(null)
    private val clock = ContractClock.wall()
    private var now: Instant = OCCURRED
    private var connections = 0
    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            connections++
            return world.memoryUnitOfWork.execute(scope, work)
        }
    }
    private val requests = mutableListOf<BrokerVerification>()
    private val brokers = mutableListOf<MemoryBroker>()

    @AfterEach
    fun close() {
        brokers.forEach { it.close() }
        observability.close()
    }

    /**
     * @spec SPEC-402 Nr. 3 e)
     * @spec SPEC-402 Nr. 3 h)
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `Transportfelder Urheber und Mandant bestimmen die Reihenfolge der Abweisung`() {
        val message = message(TENANT, OBJECT, UUID.fromString("abcdef00-0000-0000-0000-000000000001"))
        val port = port(mapOf(BrokerKernelRole.PROCESS to handler("process"),
            BrokerKernelRole.RECALCULATION to handler("recalculation")))
        val altered = message.body.copyOf().also { it[0] = 0 }
        rejection(port, PROCESS, InboundMessage(OBJECT, message.headers, altered), "EVENT_MESSAGE_MISMATCH", OBJECT)
        rejection(port, PROCESS, InboundMessage(RELATION, message.headers, message.body), "EVENT_MESSAGE_MISMATCH",
            RELATION)
        val upper = message.headers + ("messageId" to eventId(message).toString().uppercase())
        rejection(port, PROCESS, InboundMessage(OBJECT, upper, message.body), "EVENT_MESSAGE_MISMATCH", OBJECT)
        val wrongTenant = message.headers + ("tenantId" to FOREIGN.value)
        rejection(port, PROCESS, InboundMessage(OBJECT, wrongTenant, message.body), "CAUSES_MISSING", OBJECT)

        val foreign = stored(FOREIGN, OBJECT, UUID.randomUUID()) { row ->
            brokerFixtureDigest(row.type, TENANT, row.eventId.toString(), row.body)
        }
        rejection(port, PROCESS, foreign, "EVENT_MESSAGE_MISMATCH", OBJECT)
        rejection(port, PROCESS, InboundMessage(OBJECT, message.headers - "tenantId", message.body),
            "TENANT_CONTEXT_MISSING", OBJECT)
        val unreadableId = message.headers + ("messageId" to "1-0-0-0-1")
        rejection(port, PROCESS, InboundMessage(OBJECT, unreadableId, message.body), "unreadable", "unreadable")
        rejection(port, PROCESS, InboundMessage("unregistered-type", message.headers, message.body), "unreadable",
            "unreadable")

        val stale = stored(TENANT, OBJECT, UUID.randomUUID()) { Sha256.hex("verfälscht".encodeToByteArray()) }
        rejection(port, PROCESS, stale, "EVENT_MESSAGE_MISMATCH", OBJECT)
        val withoutDigest = port(mapOf(BrokerKernelRole.PROCESS to handler("process")), outbox = object :
            OutboxStore by world.outbox {
            override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID) =
                world.outbox.trace(tx, tenantId, eventId)?.copy(messageDigest = null)
        })
        rejection(withoutDigest, PROCESS, message, "EVENT_MESSAGE_MISMATCH", OBJECT)
        val unreadableCauses = port(mapOf(BrokerKernelRole.PROCESS to handler("process")), outbox = object :
            OutboxStore by world.outbox {
            override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID) =
                world.outbox.trace(tx, tenantId, eventId)?.copy(causes = null)
        })
        rejection(unreadableCauses, PROCESS, InboundMessage(OBJECT, message.headers, altered), "CAUSES_MISSING", OBJECT)
        assertEquals(0L, committed("process"))
        assertEquals(0L, committed("recalculation"))
        val before = signals().size
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(RECALCULATION, InboundMessage(OTHER, emptyMap(), altered)))
        assertEquals(IntakeResult.RETRY, port.receive("blf_wrong_process", message))
        assertEquals(before, signals().size)
    }

    /**
     * @spec SPEC-402 Nr. 3 g)
     * @spec SPEC-402 Nr. 3 h)
     */
    @Test
    fun `historischer Body Digest bleibt erhalten und wird im Intake abgewiesen`() {
        val pending = stored(TENANT, OBJECT, UUID.randomUUID()) { Sha256.hex(it.body) }
        val sent = stored(TENANT, OBJECT, UUID.randomUUID()) { Sha256.hex(it.body) }
        val current = message(TENANT, OBJECT, UUID.randomUUID())
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            for (old in listOf(pending, sent)) assertTrue(world.outbox.markHandled(tx, TENANT, eventId(old), now))
            assertTrue(world.outbox.markSent(tx, TENANT, eventId(sent), now))
        }
        val port = port(mapOf(BrokerKernelRole.PROCESS to handler("process")))
        for (old in listOf(pending, sent)) {
            rejection(port, PROCESS, old, "EVENT_MESSAGE_MISMATCH", OBJECT)
            assertEquals(Sha256.hex(old.body), trace(TENANT, old)?.messageDigest)
        }
        assertNull(trace(TENANT, pending)?.sentAt)
        assertEquals(OCCURRED, trace(TENANT, sent)?.sentAt)
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, current))
        assertEquals(1L, committed("process"))
    }

    /** @spec SPEC-429 Nr. 9 c) */
    @Test
    fun `Brokeradapter verifiziert die gemeinsame Typmenge vor der Empfangsfreigabe`() {
        val message = message(TENANT, DECLARED, UUID.randomUUID())
        val port = port(mapOf(BrokerKernelRole.PROCESS to handler("process"),
            BrokerKernelRole.RECALCULATION to handler("recalculation")), verified = false)
        val broker = broker(port)
        broker.setReachable(false)
        val adapter = object : MessagePublisher by broker {
            override fun verify(request: BrokerVerification): BrokerVerdict {
                requests += request
                return broker.verify(request)
            }
        }
        val before = connections

        port.startWorkers()
        assertEquals(BrokerVerdict.UNREACHABLE, port.verifyBroker(adapter, Durability.REQUIRED))
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        assertEquals(before, connections)

        broker.setReachable(true)
        assertEquals(BrokerVerdict.VERIFIED, port.verifyBroker(adapter, Durability.REQUIRED))
        assertEquals(BrokerVerdict.VERIFIED, port.verifyBroker(adapter, Durability.REQUIRED))
        assertEquals(2, requests.size)
        val verification = requests.last()
        assertEquals(Durability.REQUIRED, verification.durability)
        assertEquals(
            mapOf(PROCESS to listOf(OBJECT, RELATION, OTHER, DECLARED).sorted(),
                RECALCULATION to listOf(OBJECT, RELATION).sorted()),
            verification.subscriptions.associate { it.name to it.types },
        )
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, message))
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(RECALCULATION, message))
        assertEquals(1L, committed("process"))
        assertEquals(0L, committed("recalculation"))
        port.stopWorkers()
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
    }

    /**
     * Zwei gleichzeitige Prüfungen führen eine Prüfung des Brokers aus und teilen deren Ergebnis. Nr. 9 e) von SPEC-429
     * nennt nur, dass der Prozess nach `VERIFIED` nicht erneut prüft; die Gleichzeitigkeit vor `VERIFIED` nennt kein
     * Satz.
     */
    @Test
    fun `gleichzeitige Brokerpruefungen teilen den ersten bestaetigten Erfolg`() {
        val port = port(mapOf(BrokerKernelRole.PROCESS to handler("process")), verified = false)
        val broker = broker(port)
        val attempts = AtomicInteger()
        val entered = AtomicBoolean()
        val released = AtomicBoolean()
        val adapter = object : MessagePublisher by broker {
            override fun verify(request: BrokerVerification): BrokerVerdict {
                if (attempts.incrementAndGet() == 1) {
                    entered.set(true)
                    clock.changed()
                    check(clock.awaitUntil(DEADLINE) { released.get() })
                }
                return broker.verify(request)
            }
        }
        val verdicts = arrayOfNulls<BrokerVerdict>(2)
        val first = clock.start("erste-pruefung") { verdicts[0] = port.verifyBroker(adapter, Durability.REQUIRED) }
        try {
            assertTrue(clock.awaitUntil(DEADLINE) { entered.get() })
            val second = clock.start("zweite-pruefung") {
                verdicts[1] = port.verifyBroker(adapter, Durability.REQUIRED)
            }
            assertTrue(clock.awaitUntil(DEADLINE) { second.state == Thread.State.BLOCKED })
            assertEquals(1, attempts.get())
            released.set(true)
            clock.changed()
            assertTrue(clock.awaitUntil(DEADLINE) { !first.isAlive && !second.isAlive })
            assertEquals(listOf(BrokerVerdict.VERIFIED, BrokerVerdict.VERIFIED), verdicts.toList())
            assertEquals(1, attempts.get())
        } finally {
            released.set(true)
            clock.changed()
        }
    }

    /**
     * @spec SPEC-300 Nr. 8
     * @spec SPEC-421
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `nicht lesbare Transportfelder enden vor dem Persistenzzugriff`() {
        val message = message(TENANT, RELATION, UUID.randomUUID())
        val port = port(mapOf(BrokerKernelRole.PROCESS to handler("process")))
        val before = connections
        val missingTenant = listOf(message.headers - "tenantId", message.headers + ("tenantId" to ""))
        for (headers in missingTenant) {
            rejection(port, PROCESS, InboundMessage(RELATION, headers - "messageId", message.body),
                "TENANT_CONTEXT_MISSING", RELATION)
        }
        val unreadable = listOf(
            message.headers + ("tenantId" to "foreign tenant"),
            message.headers - "messageId",
            message.headers + ("messageId" to "invalid"),
        )
        for (headers in unreadable) {
            rejection(port, PROCESS, InboundMessage(RELATION, headers, message.body), "unreadable", "unreadable")
        }
        rejection(port, PROCESS, InboundMessage("Unregistered.v1", emptyMap(), message.body),
            "unreadable", "unreadable")
        assertEquals(before, connections)
        assertEquals(0L, committed("process"))
    }

    /**
     * @spec SPEC-402 Nr. 3 a)
     * @spec SPEC-402 Nr. 3 c)
     * @spec SPEC-402 Nr. 3 e)
     * @spec SPEC-402 Nr. 3 h)
     */
    @Test
    fun `Fristende hat Vorrang vor dem Prüfwert und fehlt bei offener Versandbestätigung`() {
        val message = message(TENANT, RELATION, UUID.randomUUID())
        val unsent = message(TENANT, RELATION, UUID.randomUUID())
        val sent = now.plusSeconds(17)
        val end = sent.plus(Duration.ofDays(1))
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            assertTrue(world.outbox.markSent(tx, TENANT, eventId(message), sent))
        }
        val handled = mutableListOf<VerifiedBrokerEvent>()
        val port = port(mapOf(BrokerKernelRole.PROCESS to BrokerRoleHandler { _, event ->
            handled += event
            IntakeResult.ACKNOWLEDGE
        }), retentionDays = 1)

        now = end.minusNanos(1)
        val traceHeaders = message.headers + ("traceparent" to "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01")
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, InboundMessage(RELATION, traceHeaders, message.body)))
        val event = handled.single()
        assertEquals(eventId(message), event.eventId)
        assertEquals(TENANT, event.tenantId)
        assertEquals(OCCURRED, event.occurredAt)
        assertEquals(CAUSES, event.causes)
        assertArrayEquals(message.body, event.body)
        assertTrue(signals().isEmpty())

        now = end
        val altered = InboundMessage(RELATION, message.headers, message.body + 0.toByte())
        rejection(port, PROCESS, altered, "CAUSES_MISSING", RELATION)
        now = end.plusNanos(1)
        rejection(port, PROCESS, message, "CAUSES_MISSING", RELATION)
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            assertEquals(1, world.outbox.purgeSent(tx, TENANT, sent, 1))
        }
        assertNull(trace(TENANT, message))
        rejection(port, PROCESS, altered, "CAUSES_MISSING", RELATION)
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, unsent))
        assertEquals(listOf(eventId(message), eventId(unsent)), handled.map { it.eventId })
    }

    /**
     * @spec SPEC-428 Nr. 1 Freigabe am Worker-Teilnehmer
     * @spec SPEC-428 Nr. 7
     * @spec SPEC-429 Nr. 9 c)
     */
    @Test
    fun `Worker nimmt nur in READY nach Start und Brokerprüfung Arbeit auf`() {
        val message = message(TENANT, RELATION, UUID.randomUUID())
        val lifecycle = LifecycleWorkAdmission()
        val port = port(mapOf(BrokerKernelRole.PROCESS to handler("process")), verified = false, lifecycle = lifecycle)
        val broker = broker(port)
        broker.setReadRight(false)
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        lifecycle.transitionTo(LifecycleState.INITIALIZING)
        val before = connections
        assertThrows(BlfException::class.java) { port.verifyBroker(broker, Durability.REQUIRED) }
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        broker.setReadRight(true)
        assertEquals(BrokerVerdict.VERIFIED, port.verifyBroker(broker, Durability.REQUIRED))
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        lifecycle.transitionTo(LifecycleState.READY)
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        assertEquals(before, connections)
        port.startWorkers()
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(PROCESS, message))
        assertEquals(1L, committed("process"))

        lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        lifecycle.transitionTo(LifecycleState.CLOSED)
        assertEquals(IntakeResult.RETRY, port.receive(PROCESS, message))
        assertEquals(before + 1, connections)
        assertEquals(1L, committed("process"))
    }

    /**
     * @spec SPEC-428 Nr. 7
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `eine laufende Zustellung bestätigt den Commit vor Ablauf der Abschaltfrist`() {
        val first = message(TENANT, RELATION, UUID.randomUUID())
        val second = message(TENANT, RELATION, UUID.randomUUID())
        val cases = mapOf(LifecycleState.SHUTTING_DOWN to IntakeResult.ACKNOWLEDGE,
            LifecycleState.CLOSED to IntakeResult.RETRY)
        for ((finishIn, response) in cases) {
            val counter = "shutdown-${finishIn.name.lowercase()}"
            val rejected = "$counter-rejected"
            val timing = ContractTiming(clock = ManualContractClock())
            val entered = Signal(timing)
            val release = Signal(timing)
            val lifecycle = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) }
            val port = port(mapOf(BrokerKernelRole.PROCESS to BrokerRoleHandler { tx, event ->
                if (event.eventId == eventId(first)) {
                    world.counters.lock(tx, event.tenantId, CounterKey.Package(counter), CounterMode.ADVANCE)
                    entered.release()
                    release.await()
                } else {
                    world.counters.lock(tx, event.tenantId, CounterKey.Package(rejected), CounterMode.ADVANCE)
                }
                IntakeResult.ACKNOWLEDGE
            }), lifecycle = lifecycle)
            val delivery = Background(timing) { port.receive(PROCESS, first) }
            val result = try {
                entered.await()
                assertEquals(1, port.pendingDeliveries())
                lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
                port.stopWorkers()
                assertEquals(IntakeResult.RETRY, port.receive(PROCESS, second))
                assertEquals(1, port.pendingDeliveries())
                lifecycle.transitionTo(finishIn)
                assertFalse(delivery.isDone())
                assertEquals(0L, committed(counter), finishIn.name)
                assertEquals(0L, committed(rejected), finishIn.name)
                release.release()
                delivery.result()
            } finally {
                release.release()
                delivery.outcome()
            }
            assertEquals(response, result, finishIn.name)
            if (response == IntakeResult.ACKNOWLEDGE) {
                assertEquals(1L, committed(counter), finishIn.name)
            }
            assertEquals(0, port.pendingDeliveries())
        }
    }

    private fun port(
        handlers: Map<BrokerKernelRole, BrokerRoleHandler>,
        outbox: OutboxStore = world.outbox,
        verified: Boolean = true,
        lifecycle: LifecycleWorkAdmission = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) },
        retentionDays: Int = BrokerIntakeBinding.DEFAULT_RETENTION_DAYS,
    ): BrokerMessageIntake {
        val binding = BrokerIntakeBinding(
            INSTALLATION, DECLARATIONS, InitializationRequest(), handlers, retentionDays = retentionDays,
        )
        val port = BrokerMessageIntake(binding, unitOfWork, outbox, { now }, observability, lifecycle)
        if (verified) {
            port.verifyBroker(broker(port), Durability.REQUIRED)
            port.startWorkers()
        }
        return port
    }

    private fun broker(port: BrokerMessageIntake) = MemoryBroker(port, null).also { brokers += it }

    private fun handler(name: String) = object : BrokerRoleHandler {
        override fun beforeTrace(tx: Transaction, tenantId: TenantId) {
            world.counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
        }

        override fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult {
            assertEquals(TENANT, event.tenantId)
            world.counters.lock(tx, TENANT, CounterKey.Package(name), CounterMode.ADVANCE)
            return IntakeResult.ACKNOWLEDGE
        }
    }

    private fun committed(name: String): Long = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) {
        world.counters.lock(it, TENANT, CounterKey.Package(name), CounterMode.READ)
    }

    private fun message(tenant: TenantId, type: String, id: UUID): InboundMessage =
        persist(tenant, row(tenant, type, id))

    /** Legt eine vollständige Hülle mit dem für die Probe vorgegebenen Prüfwert ab. */
    private fun stored(tenant: TenantId, type: String, id: UUID, digest: (OutboxEntry) -> String): InboundMessage {
        val row = row(tenant, type, id)
        return persist(tenant, OutboxEntry(
            row.eventId, row.aggregateId, row.occurredAt, row.type, row.key, row.headers, row.traceContext,
            row.body, digest(row), row.causes,
        ))
    }

    private fun persist(tenant: TenantId, row: OutboxEntry): InboundMessage =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.outbox.append(tx, tenant, row)
            val stored = world.outbox.unhandled(tx, tenant, 100).single { it.eventId == row.eventId }
            InboundMessage(stored.type, stored.headers, stored.body)
        }

    private fun row(tenant: TenantId, type: String, id: UUID): OutboxEntry {
        val subject = UUID.randomUUID()
        val source = UUID.randomUUID()
        val payload = when (type) {
            OBJECT -> mapOf("typeId" to ModellWelt.TYPE, "change" to "CREATED")
            RELATION -> mapOf("relationId" to subject.toString(), "relationTypeId" to ModellWelt.DOCUMENT_LINK,
                "sourceId" to source.toString(), "targetId" to UUID.randomUUID().toString(), "version" to 1L,
                "change" to "CREATED")
            DECLARED -> mapOf("definitionId" to "fixture-notice", "instanceId" to subject.toString())
            else -> error("Für $type gibt es keinen regulären Fixture-Entwurf")
        }
        val key = if (type == RELATION) source else subject
        val schemaVersion = if (type == OBJECT) checkNotNull(ModellWelt.REGISTRY.snapshot(ModellWelt.TYPE)).version else null
        val draft = EventDraft(id, type, subject, 1, OCCURRED, UUID(0, 7).toString(), key.toString(), payload, CAUSES)
        return brokerEventRow(tenant, draft, schemaVersion)
    }

    private fun trace(tenant: TenantId, message: InboundMessage) = world.memoryUnitOfWork
        .execute(TransactionScope.Tenant(tenant)) { world.outbox.trace(it, tenant, eventId(message)) }

    private fun signals(): List<ReceivedSignal> {
        observability.export()
        return observability.received()
    }

    private fun rejection(port: BrokerMessageIntake, subscription: String, message: InboundMessage, code: String,
        label: String) {
        val before = signals().size
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(subscription, message))
        val expected = mapOf("code" to code, "event_type" to label)
        assertEquals(
            listOf(
                ReceivedSignal.Counter("blf.events.rejected", 1, expected),
                ReceivedSignal.Log(LogLevel.WARN, now.truncatedTo(ChronoUnit.MILLIS), "Brokerzustellung abgewiesen",
                    expected),
            ),
            signals().drop(before),
        )
    }

    private companion object {
        const val INSTALLATION = "Broker_Probe"
        const val OBJECT = "ObjectChanged.v2"
        const val RELATION = "RelationChanged.v2"
        const val OTHER = "RoleAssignmentChanged.v1"
        const val DECLARED = "ReferenceNotice.v1"
        const val RECALCULATION = "blf_Broker_Probe_recalculation"
        const val PROCESS = "blf_Broker_Probe_process"
        val TENANT = TenantId("intake-check")
        val FOREIGN = TenantId("intake-foreign")
        val OCCURRED: Instant = Instant.parse("2030-01-02T03:04:05.123456Z")
        val DEADLINE: Duration = Duration.ofSeconds(12)
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fixture")))
        val DECLARATIONS = ProcessDeclarations(
            emptyList(),
            listOf(EventTypeDeclaration(OTHER, declared = false), EventTypeDeclaration(DECLARED, declared = true)),
        )

        fun eventId(message: InboundMessage): UUID = UUID.fromString(message.headers.getValue("messageId"))
    }
}
