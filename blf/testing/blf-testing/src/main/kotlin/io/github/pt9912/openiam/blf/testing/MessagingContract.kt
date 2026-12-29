package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import java.util.UUID

/**
 * Fälle des Ports `MessagePublisher` (`portId` [PORT_ID]) nach SPEC-429 Nr. 11 (`MSG-CT`). Die Spezifikation nennt die
 * Fälle ohne Kennung; sie tragen hier die Nummer ihrer Reihenfolge im ersten Satz von Nr. 11: `MSG-CT-01` bis `-11`.
 * `MSG-CT-10` führt zugleich Buchstabe a), `MSG-CT-12` Buchstabe b), `-13` Buchstabe c), `-14` Buchstabe d) und
 * `-15` Buchstabe f) (Buchstabe g)). `MSG-CT-15` braucht das Mittel [MessagingSubject.pendingIntake]; fehlt es, steht
 * der Fall im Bericht als `ERROR` (Buchstabe i)).
 */
object MessagingContract {
    const val PORT_ID = "messaging"
    const val MESSAGE_ID_HEADER = "messageId"
    const val TENANT_ID_HEADER = "tenantId"
    const val TRACE_HEADER = "traceparent"

    /** Ereignistypen, die die Konfiguration des Adapters kennt (SPEC-429 Nr. 5); die Ziele stellt der Aufrufer. */
    const val OBJECT_TYPE = "ObjectChanged.v2"
    const val RELATION_TYPE = "RelationChanged.v2"
    const val PROCESS_ONLY_TYPE = "IdentityLifecycleChanged.v1"

    /** Zahl der Wiederholungen von MSG-CT-04: mindestens 25 aufeinanderfolgende `RETRY` (SPEC-429 Nr. 11 h)). */
    const val MANY_RETRIES = 25

    private val recalculation = SubscriptionRequest("blf_inst-1_recalculation", listOf(OBJECT_TYPE, RELATION_TYPE))
    private val process =
        SubscriptionRequest("blf_inst-1_process", listOf(OBJECT_TYPE, RELATION_TYPE, PROCESS_ONLY_TYPE))
    private val roles = listOf(recalculation, process)

    private class Rig(val intake: RecordingIntake, val subject: MessagingSubject) :
        AutoCloseable, ContractEnvironment by environmentOf(subject.broker) {
        val timing get() = subject.timing
        val broker: BrokerFixture = BrokerControls(subject.broker)
        val publisher get() = subject.publisher
        private var counter = 0

        /** Was der Lauf von `MSG-CT-10` ausließ (`null`: nichts). */
        var skipped: String? = null

        override fun close() = subject.close()

        fun message(
            type: String = OBJECT_TYPE,
            key: String = "contract-key",
            body: ByteArray = "{\"contract\":true}".toByteArray(),
            extra: Map<String, String> = emptyMap(),
        ): OutboundMessage {
            val id = UUID.nameUUIDFromBytes("msg-ct-${counter++}".toByteArray())
            val headers = mapOf(
                TENANT_ID_HEADER to ContractTenants.A.value,
                MESSAGE_ID_HEADER to id.toString(),
                TRACE_HEADER to "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01",
            ) + extra
            return OutboundMessage(id, ContractTenants.A, type, key, headers, body)
        }

        /** Prüft die Rollen mit der Dauerhaftigkeit, die der Broker erfüllt; der Adapter beginnt danach den Empfang. */
        fun ready(requests: List<SubscriptionRequest> = roles) {
            val durability = if (subject.satisfiesDurability) Durability.REQUIRED else Durability.DEVIATION
            val verdict = publisher.verify(BrokerVerification(requests, durability))
            oracle(verdict == BrokerVerdict.VERIFIED) { "verify liefert $verdict bei erreichbarem Broker" }
        }

        /** Beobachtet zweimal [ContractTiming.waitWindow] lang; liefert die Zustellungen nach jedem Fenster. */
        fun stableDeliveries(message: OutboundMessage): Pair<Int, Int> {
            observeQuiet(timing)
            val first = intake.deliveries(message.messageId).size
            observeQuiet(timing)
            return first to intake.deliveries(message.messageId).size
        }

        /** Versendet [message] und wartet, bis die Umsetzung eine weitere Zustellung unter ihrer Kennung quittiert. */
        fun publishAcknowledged(message: OutboundMessage, what: String) {
            val acknowledged = {
                intake.deliveries(message.messageId).count { it.answer == IntakeResult.ACKNOWLEDGE }
            }
            val before = acknowledged()
            publisher.publish(message)
            oracle(awaitTrue(timing) { acknowledged() > before }) {
                "die Umsetzung quittiert die Nachricht mit $what nicht innerhalb der Frist ${timing.deadline}"
            }
        }

        fun awaitDelivery(message: OutboundMessage, subscription: String, what: String) = oracle(
            awaitTrue(timing) { intake.deliveries(message.messageId).any { it.subscription == subscription } },
        ) { "$what: ${message.type} wird $subscription nicht innerhalb der Frist ${timing.deadline} zugestellt" }
    }

    /**
     * Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau, dessen
     * Empfang die Verarbeitung des übergebenen Ersatzes ruft.
     */
    fun run(adapterId: String, factory: (MessageIntakePort) -> MessagingSubject): ContractReport =
        runCases(PORT_ID, adapterId, { RecordingIntake().let { Rig(it, factory(it)) } }, cases)

    private val cases = listOf(
        ContractCase("MSG-CT-01", ::confirmsAfterStoring),
        ContractCase("MSG-CT-02", ::failsWhenFullOrUnreachable),
        ContractCase("MSG-CT-03", ::redeliversAfterRetryAndAbort),
        ContractCase("MSG-CT-04", ::redeliversManyTimesWithoutLoss),
        ContractCase("MSG-CT-05", ::deliversEachMessageToEachRole),
        ContractCase("MSG-CT-06", ::keepsMessagesWhileAllConsumersAreDown),
        ContractCase("MSG-CT-07", ::keepsMessagesSentBeforeTheFirstReceive),
        ContractCase("MSG-CT-08", ::keepsHeadersAndKey),
        ContractCase("MSG-CT-09", ::keepsTypeAndBodyByteEqual),
        ContractCase("MSG-CT-10", { it.skipped }, ::rejectsUnsuitableTargets),
        ContractCase("MSG-CT-11", ::usesSubscriptionNamesUnchanged),
        ContractCase("MSG-CT-12", ::reportsUnreachableBeforeInvalid),
        ContractCase("MSG-CT-13", ::failsWithOneNodeLeft),
        ContractCase("MSG-CT-14", ::deliversAfterLeaderLoss),
        ContractCase("MSG-CT-15", ::rejectsAlteredMessages),
    )

    /** `publish` kehrt erst zurück, wenn der Broker die Nachricht führt, mit mindestens zwei Kopien (Nr. 2). */
    private fun confirmsAfterStoring(rig: Rig) {
        rig.ready()
        val message = rig.message()
        rig.publisher.publish(message)
        val stored = rig.broker.stored(message.messageId)
        oracle(stored != null) { "publish kehrt zurück, ohne dass der Broker die Nachricht führt" }
        val required = if (rig.subject.satisfiesDurability) MIN_COPIES else 1
        val copies = stored!!.copies
        oracle(copies >= required) { "nach publish tragen $copies Kopien die Nachricht, nötig $required" }
    }

    /** Voller und nicht erreichbarer Broker: `publish` ist ein Fehler, nichts wird geführt; danach geht es wieder. */
    private fun failsWhenFullOrUnreachable(rig: Rig) {
        rig.ready()
        refusesPublish(rig, "vollem Broker", { rig.broker.setStorageFull(true) }, { rig.broker.setStorageFull(false) })
        refusesPublish(
            rig,
            "nicht erreichbarem Broker",
            { rig.broker.setReachable(false) },
            { rig.broker.setReachable(true) },
        )
        val message = rig.message()
        rig.publisher.publish(message)
        rig.awaitDelivery(message, process.name, "nach der Wiederherstellung")
    }

    /** Ein Fehler von `publish` ist jede `RuntimeException` ohne festen Typ (SPEC-429 Nr. 1). */
    private fun publishFails(rig: Rig, message: OutboundMessage) =
        runCatching { rig.publisher.publish(message) }.exceptionOrNull() is RuntimeException

    private fun refusesPublish(rig: Rig, what: String, impair: () -> Unit, restore: () -> Unit) {
        impair()
        AutoCloseable { restore() }.use {
            val message = rig.message()
            oracle(publishFails(rig, message)) { "publish gelingt bei $what" }
            oracle(rig.broker.stored(message.messageId) == null) { "bei $what führt der Broker die Nachricht dennoch" }
        }
    }

    /** `RETRY` und ein Abbruch der Verarbeitung: der Broker stellt erneut zu, bis `ACKNOWLEDGE` kommt. */
    private fun redeliversAfterRetryAndAbort(rig: Rig) {
        rig.ready(listOf(process))
        val message = rig.message()
        rig.intake.respond(message.messageId) { n ->
            when (n) {
                1 -> IntakeResult.RETRY
                2 -> error("Verarbeitung abgebrochen")
                else -> IntakeResult.ACKNOWLEDGE
            }
        }
        rig.publisher.publish(message)
        oracle(awaitCount(rig.timing, 3) { rig.intake.deliveries(message.messageId).size }) {
            "nach RETRY und Abbruch stellt der Broker ${rig.intake.deliveries(message.messageId).size} von 3 Malen zu"
        }
        val (settled, later) = rig.stableDeliveries(message)
        oracle(settled == later) { "nach ACKNOWLEDGE stellt der Broker erneut zu: $settled, dann $later" }
    }

    /**
     * [MANY_RETRIES] Mal `RETRY`: Die Nachricht geht nicht verloren, der Broker legt sie nicht ab. Der Aufrufer stellt
     * das Backoff nach `RETRY` auf höchstens 100 ms (SPEC-429 Nr. 11 h)); die Zahl der Zustellungen ist eine
     * Untergrenze.
     */
    private fun redeliversManyTimesWithoutLoss(rig: Rig) {
        rig.ready(listOf(process))
        val message = rig.message()
        rig.intake.respond(message.messageId) { n ->
            if (n <= MANY_RETRIES) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE
        }
        rig.publisher.publish(message)
        val reached = awaitCount(rig.timing, MANY_RETRIES + 1) { rig.intake.deliveries(message.messageId).size }
        oracle(reached) { "nach ${rig.intake.deliveries(message.messageId).size} Zustellungen endet die Wiederholung" }
    }

    /**
     * Je Rolle jede Nachricht ihrer Typen (`ObjectChanged.v2` und `RelationChanged.v2` an beide, ein Typ der Rolle
     * `process` an sie); die Quittung einer Rolle nimmt die Nachricht den anderen nicht. Ob eine Rolle auch Typen
     * erhält, die sie nicht verarbeitet, prüft der Fall nicht (SPEC-429 Nr. 6: sie quittiert sie mit `ACKNOWLEDGE`).
     */
    private fun deliversEachMessageToEachRole(rig: Rig) {
        rig.ready()
        val shared = rig.message()
        val relation = rig.message(type = RELATION_TYPE)
        val processOnly = rig.message(type = PROCESS_ONLY_TYPE)
        val retried = rig.message()
        rig.intake.respond(retried.messageId, process.name) { n ->
            if (n == 1) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE
        }
        listOf(shared, relation, processOnly, retried).forEach(rig.publisher::publish)
        listOf(shared, relation).forEach { message ->
            roles.forEach { rig.awaitDelivery(message, it.name, "Typ ${message.type}") }
        }
        rig.awaitDelivery(processOnly, process.name, "Typ der Rolle process")
        rig.awaitDelivery(retried, recalculation.name, "Nachricht mit RETRY der anderen Rolle")
        val ownDeliveries = { rig.intake.deliveries(retried.messageId).count { it.subscription == process.name } }
        oracle(awaitCount(rig.timing, 2, ownDeliveries)) {
            "nach der Quittung der Rolle recalculation stellt der Broker der Rolle process nicht erneut zu"
        }
    }

    /** Alle Verbraucher fallen aus, nachdem sie empfangen haben: Was währenddessen versandt wird, kommt danach an. */
    private fun keepsMessagesWhileAllConsumersAreDown(rig: Rig) {
        rig.ready()
        val before = rig.message()
        rig.publisher.publish(before)
        roles.forEach { rig.awaitDelivery(before, it.name, "vor dem Ausfall") }
        val during = rig.message()
        duringOutage(rig.broker::setConsumersRunning) { rig.publisher.publish(during) }
        roles.forEach { rig.awaitDelivery(during, it.name, "versandt während des Ausfalls") }
    }

    /** Eine Nachricht vor dem ersten Empfang einer Rolle geht ihr nicht verloren (SPEC-429 Nr. 5 b)). */
    private fun keepsMessagesSentBeforeTheFirstReceive(rig: Rig) {
        val message = rig.message()
        duringOutage(rig.broker::setConsumersRunning) {
            rig.ready()
            rig.publisher.publish(message)
        }
        roles.forEach { rig.awaitDelivery(message, it.name, "versandt vor dem ersten Empfang") }
    }

    /** Header und Schlüssel erreichen Verarbeitung und Broker unverändert (Nr. 3 und Nr. 4). */
    private fun keepsHeadersAndKey(rig: Rig) {
        rig.ready(listOf(process))
        val message = rig.message(key = "Key/ä-0042", extra = mapOf("x-contract" to "Wert 1; a=b"))
        rig.publisher.publish(message)
        rig.awaitDelivery(message, process.name, "Header")
        val received = rig.intake.deliveries(message.messageId).first().message.headers
        val changed = message.headers.filter { (name, value) -> received[name] != value }
        oracle(changed.isEmpty()) { "Header verändert oder fehlend: $changed, geliefert $received" }
        val key = rig.broker.stored(message.messageId)?.key
        oracle(key == message.key) { "der Broker führt den Schlüssel $key statt ${message.key}" }
    }

    /** Typ und Inhalt byte-gleich, auch Bytes, die kein UTF-8 sind, bei jeder Zustellung, auch der erneuten (Nr. 4). */
    private fun keepsTypeAndBodyByteEqual(rig: Rig) {
        rig.ready(listOf(process))
        val body = ByteArray(BYTE_VALUES) { it.toByte() } + "{\"ä\":\"€\"}\r\n".toByteArray()
        val message = rig.message(body = body)
        rig.intake.respond(message.messageId) { n -> if (n == 1) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE }
        rig.publisher.publish(message)
        val redelivered = awaitCount(rig.timing, 2) { rig.intake.deliveries(message.messageId).size }
        oracle(redelivered) {
            "nach RETRY stellt der Broker nicht erneut zu"
        }
        for ((number, delivery) in rig.intake.deliveries(message.messageId).withIndex()) {
            oracle(delivery.message.type == message.type) {
                "Zustellung ${number + 1}: type ${delivery.message.type} statt ${message.type}"
            }
            oracle(delivery.message.body.contentEquals(body)) {
                "Zustellung ${number + 1}: body weicht von den versandten Bytes ab"
            }
        }
    }

    /** `verify` mit verletzendem Ziel und ohne Leserecht: `MESSAGING_CONFIGURATION_INVALID` (Nr. 9, Nr. 11 a)). */
    private fun rejectsUnsuitableTargets(rig: Rig) {
        if (!rig.subject.satisfiesDurability) {
            rig.skipped = "bei einem Broker ohne Nr. 12 (Nr. 14 b)) nur der Fehler mit REQUIRED; ohne verletzendes " +
                "Ziel, ohne Leserecht und ohne DEVIATION"
            expectInvalid(rig, Durability.REQUIRED, null)
            return
        }
        oracle(rig.broker.violations.isNotEmpty()) { "der Aufbau nennt kein verletzendes Ziel" }
        for (violation in rig.broker.violations) {
            AutoCloseable { rig.broker.restoreTargets() }.use {
                rig.broker.violate(violation)
                val before = rig.broker.state()
                expectInvalid(rig, Durability.REQUIRED, violation)
                oracle(rig.broker.state() == before) { "verify ändert den Broker bei ${violation.setting}" }
                val verdict = rig.publisher.verify(BrokerVerification(roles, Durability.DEVIATION))
                oracle(verdict == BrokerVerdict.VERIFIED) {
                    "mit DEVIATION besteht ${violation.target} nicht: $verdict"
                }
            }
        }
        duringOutage(rig.broker::setReadRight) {
            for (durability in Durability.entries) expectInvalid(rig, durability, null)
        }
    }

    /** Die Namen der Abonnements erreichen die Verarbeitung unverändert, auch in der Schreibweise (Nr. 5 e)). */
    private fun usesSubscriptionNamesUnchanged(rig: Rig) {
        val named = SubscriptionRequest("blf_Inst-Ab12_process", listOf(OBJECT_TYPE))
        rig.ready(listOf(named))
        val message = rig.message()
        rig.publisher.publish(message)
        rig.awaitDelivery(message, named.name, "Name des Abonnements")
    }

    /** Nicht erreichbar: `UNREACHABLE`; danach erreichbar mit verletzter Bedingung: der Fehler (Nr. 11 b)). */
    private fun reportsUnreachableBeforeInvalid(rig: Rig) {
        duringOutage(rig.broker::setReachable) {
            val verdict = rig.publisher.verify(BrokerVerification(roles, Durability.REQUIRED))
            oracle(verdict == BrokerVerdict.UNREACHABLE) { "verify liefert $verdict bei nicht erreichbarem Broker" }
        }
        val violation = rig.broker.violations.firstOrNull().takeIf { rig.subject.satisfiesDurability }
        if (violation == null) return expectInvalid(rig, Durability.REQUIRED, null)
        AutoCloseable { rig.broker.restoreTargets() }.use {
            rig.broker.violate(violation)
            expectInvalid(rig, Durability.REQUIRED, violation)
        }
    }

    /** Nur ein Knoten kann die Nachricht speichern: `publish` scheitert (Nr. 11 c)). */
    private fun failsWithOneNodeLeft(rig: Rig) {
        if (refusesRequired(rig)) return
        rig.ready()
        val others = (0 until BrokerFixture.NODES).filter { it != rig.broker.leaderNode }
        rig.broker.withNodesDown(others) {
            val message = rig.message()
            oracle(publishFails(rig, message)) { "publish gelingt mit einem Knoten" }
            oracle(rig.broker.stored(message.messageId) == null) { "der Broker führt die Nachricht trotz des Fehlers" }
        }
    }

    /** Jeder angehaltene Knoten hat seinen eigenen Wiederanlauf, auch bei einem Fehler am nächsten Knoten. */
    private fun BrokerFixture.withNodesDown(nodes: List<Int>, work: () -> Unit) {
        val node = nodes.firstOrNull() ?: return work()
        duringOutage({ setNodeRunning(node, it) }) { withNodesDown(nodes.drop(1), work) }
    }

    /** Bestätigt, nicht quittiert, dann fällt der führende Knoten samt Datenträger aus: Die Nachricht kommt an. */
    private fun deliversAfterLeaderLoss(rig: Rig) {
        if (refusesRequired(rig)) return
        rig.ready()
        val message = rig.message()
        duringOutage(rig.broker::setConsumersRunning) {
            rig.publisher.publish(message)
            rig.broker.removeNode(rig.broker.leaderNode)
        }
        roles.forEach { rig.awaitDelivery(message, it.name, "nach dem Ausfall des führenden Knotens") }
    }

    /**
     * Prüfwert (Nr. 11 f)) über Adapter und Umsetzung: unter der `eventId` einer anstehenden Verarbeitung je eine
     * Nachricht mit einem anderen Typ derselben Rolle und mit einem veränderten Byte in `body`, danach die
     * unveränderte. Jede veränderte endet mit `ACKNOWLEDGE`, mindestens einer Abweisung `EVENT_MESSAGE_MISMATCH` und
     * ohne Wirkung; die unveränderte mit `ACKNOWLEDGE`, genau einer Wirkung und ohne weitere Abweisung. Ohne Mittel
     * ist der Fall nicht ausführbar (Nr. 11 i)): [ContractError], im Bericht `ERROR`.
     */
    private fun rejectsAlteredMessages(rig: Rig) {
        val pending = rig.subject.pendingIntake ?: throw ContractError(
            "nicht ausführbar: der Aufbau reicht keine Umsetzung von MessageIntakePort mit anstehender Verarbeitung " +
                "(SPEC-429 Nr. 11 i))",
        )
        rig.intake.forwardTo(fixtureCall { pending.intake })
        val durability = if (rig.subject.satisfiesDurability) Durability.REQUIRED else Durability.DEVIATION
        fixtureCall { pending.ready(rig.publisher, durability) }
        val original = fixtureCall { pending.pending() }
        val other = fixtureCall { pending.types }.firstOrNull { it != original.type }
        oracle(other != null) { "der Aufbau nennt keinen zweiten Typ der Rolle neben ${original.type}" }
        oracle(original.body.isNotEmpty()) { "die anstehende Nachricht hat keinen Inhalt" }
        val body = original.body.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        val variants = listOf(
            "anderem type $other" to original.with(type = other!!),
            "verändertem Byte in body" to original.with(body = body),
        )
        for ((what, variant) in variants) {
            val before = fixtureCall { pending.rejections(MISMATCH) }
            rig.publishAcknowledged(variant, what)
            val after = fixtureCall { pending.rejections(MISMATCH) }
            oracle(after > before) { "die Nachricht mit $what wird nicht als $MISMATCH abgewiesen" }
            oracle(fixtureCall { pending.effects(original.messageId) } == 0) {
                "die Nachricht mit $what wirkt"
            }
        }
        val before = fixtureCall { pending.rejections(MISMATCH) }
        rig.publishAcknowledged(original, "unveränderter Nachricht")
        observeQuiet(rig.timing)
        val effects = fixtureCall { pending.effects(original.messageId) }
        oracle(effects == 1) { "die unveränderte Nachricht wirkt $effects Mal statt genau einmal" }
        oracle(fixtureCall { pending.rejections(MISMATCH) } == before) {
            "die unveränderte Nachricht wird abgewiesen"
        }
    }

    private fun OutboundMessage.with(type: String = this.type, body: ByteArray = this.body) =
        OutboundMessage(messageId, tenantId, type, key, headers, body)

    /** Nr. 14 b): Ein Broker ohne Nr. 12 lässt `verify` mit `REQUIRED` scheitern; das ist dann das Orakel. */
    private fun refusesRequired(rig: Rig): Boolean {
        if (rig.subject.satisfiesDurability) return false
        expectInvalid(rig, Durability.REQUIRED, null)
        return true
    }

    private fun expectInvalid(rig: Rig, durability: Durability, violation: TargetViolation?) {
        val outcome = runCatching { rig.publisher.verify(BrokerVerification(roles, durability)) }
        val failure = outcome.exceptionOrNull() as? BlfException
            ?: throw ContractViolation("verify liefert ${outcome.getOrNull()} statt MESSAGING_CONFIGURATION_INVALID")
        oracle(failure.code == ErrorCode.MESSAGING_CONFIGURATION_INVALID) { "verify scheitert mit ${failure.code}" }
        val text = failure.message.orEmpty()
        val missing = listOfNotNull(violation?.target, violation?.setting).filterNot { text.contains(it) }
        oracle(missing.isEmpty()) { "die Meldung nennt $missing nicht: $text" }
    }

    private const val MISMATCH = "EVENT_MESSAGE_MISMATCH"
    private const val MIN_COPIES = 2
    private const val BYTE_VALUES = 256
}
