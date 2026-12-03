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
 * Fälle ohne Kennung; sie tragen hier die Nummer ihrer Reihenfolge in Nr. 11, Buchstabe a), b), c), d) und f) folgen
 * als 12 bis 15. Der Prüfwert (Buchstabe f)) braucht die Verarbeitung des Frameworks und ist kein Fall dieses Testkits.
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

    /** Zahl der Wiederholungen von MSG-CT-04: `viele` nennt die Spezifikation ohne Zahl. */
    const val MANY_RETRIES = 40

    private val recalculation = SubscriptionRequest("blf_inst-1_recalculation", listOf(OBJECT_TYPE, RELATION_TYPE))
    private val process =
        SubscriptionRequest("blf_inst-1_process", listOf(OBJECT_TYPE, RELATION_TYPE, PROCESS_ONLY_TYPE))
    private val roles = listOf(recalculation, process)

    private class Rig(val intake: RecordingIntake, val subject: MessagingSubject) {
        val timing get() = subject.timing
        val broker get() = subject.broker
        val publisher get() = subject.publisher
        private var counter = 0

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
        ContractCase("MSG-CT-10", ::rejectsUnsuitableTargets),
        ContractCase("MSG-CT-11", ::usesSubscriptionNamesUnchanged),
        ContractCase("MSG-CT-12", ::reportsUnreachableBeforeInvalid),
        ContractCase("MSG-CT-13", ::failsWithOneNodeLeft),
        ContractCase("MSG-CT-14", ::deliversAfterLeaderLoss),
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

    private fun refusesPublish(rig: Rig, what: String, impair: () -> Unit, restore: () -> Unit) {
        impair()
        val message = rig.message()
        oracle(runCatching { rig.publisher.publish(message) }.isFailure) { "publish gelingt bei $what" }
        oracle(rig.broker.stored(message.messageId) == null) { "bei $what führt der Broker die Nachricht dennoch" }
        restore()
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
        settle(rig.timing)
        oracle(rig.intake.deliveries(message.messageId).size == 3) { "nach ACKNOWLEDGE stellt der Broker erneut zu" }
    }

    /** [MANY_RETRIES] Mal `RETRY`: Die Nachricht geht nicht verloren, der Broker legt sie nicht ab. */
    private fun redeliversManyTimesWithoutLoss(rig: Rig) {
        rig.ready(listOf(process))
        val message = rig.message()
        rig.intake.respond(message.messageId) { n ->
            if (n <= MANY_RETRIES) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE
        }
        rig.publisher.publish(message)
        oracle(awaitCount(rig.timing, MANY_RETRIES + 1) { rig.intake.deliveries(message.messageId).size }) {
            "nach ${rig.intake.deliveries(message.messageId).size} Zustellungen endet die Wiederholung"
        }
    }

    /** Je Rolle jede Nachricht ihrer Typen; ein Typ allein der einen Rolle erreicht nur sie. */
    private fun deliversEachMessageToEachRole(rig: Rig) {
        rig.ready()
        val shared = rig.message()
        val processOnly = rig.message(type = PROCESS_ONLY_TYPE)
        rig.publisher.publish(shared)
        rig.publisher.publish(processOnly)
        roles.forEach { rig.awaitDelivery(shared, it.name, "geteilter Typ") }
        rig.awaitDelivery(processOnly, process.name, "Typ der Rolle process")
    }

    /** Alle Verbraucher fallen aus, nachdem sie empfangen haben: Was währenddessen versandt wird, kommt danach an. */
    private fun keepsMessagesWhileAllConsumersAreDown(rig: Rig) {
        rig.ready()
        val before = rig.message()
        rig.publisher.publish(before)
        roles.forEach { rig.awaitDelivery(before, it.name, "vor dem Ausfall") }
        rig.broker.setConsumersRunning(false)
        val during = rig.message()
        rig.publisher.publish(during)
        rig.broker.setConsumersRunning(true)
        roles.forEach { rig.awaitDelivery(during, it.name, "versandt während des Ausfalls") }
    }

    /** Eine Nachricht vor dem ersten Empfang einer Rolle geht ihr nicht verloren (SPEC-429 Nr. 5 b)). */
    private fun keepsMessagesSentBeforeTheFirstReceive(rig: Rig) {
        rig.broker.setConsumersRunning(false)
        rig.ready()
        val message = rig.message()
        rig.publisher.publish(message)
        rig.broker.setConsumersRunning(true)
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

    /** Typ und Inhalt byte-gleich, auch Bytes, die kein UTF-8 sind (Nr. 4). */
    private fun keepsTypeAndBodyByteEqual(rig: Rig) {
        rig.ready(listOf(process))
        val body = ByteArray(BYTE_VALUES) { it.toByte() } + "{\"ä\":\"€\"}\r\n".toByteArray()
        val message = rig.message(body = body)
        rig.publisher.publish(message)
        rig.awaitDelivery(message, process.name, "Inhalt")
        val received = rig.intake.deliveries(message.messageId).first().message
        oracle(received.type == message.type) { "type ${received.type} statt ${message.type}" }
        oracle(received.body.contentEquals(body)) { "body weicht von den versandten Bytes ab" }
    }

    /** `verify` mit verletzendem Ziel und ohne Leserecht: `MESSAGING_CONFIGURATION_INVALID` (Nr. 9, Nr. 11 a)). */
    private fun rejectsUnsuitableTargets(rig: Rig) {
        if (!rig.subject.satisfiesDurability) {
            expectInvalid(rig, Durability.REQUIRED, null)
            return
        }
        oracle(rig.broker.violations.isNotEmpty()) { "der Aufbau nennt kein verletzendes Ziel" }
        for (violation in rig.broker.violations) {
            rig.broker.violate(violation)
            val before = rig.broker.state()
            expectInvalid(rig, Durability.REQUIRED, violation)
            oracle(rig.broker.state() == before) { "verify ändert den Broker bei ${violation.setting}" }
            val verdict = rig.publisher.verify(BrokerVerification(roles, Durability.DEVIATION))
            oracle(verdict == BrokerVerdict.VERIFIED) { "mit DEVIATION besteht ${violation.target} nicht: $verdict" }
            rig.broker.restoreTargets()
        }
        rig.broker.setReadRight(false)
        for (durability in Durability.entries) expectInvalid(rig, durability, null)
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
        rig.broker.setReachable(false)
        val verdict = rig.publisher.verify(BrokerVerification(roles, Durability.REQUIRED))
        oracle(verdict == BrokerVerdict.UNREACHABLE) { "verify liefert $verdict bei nicht erreichbarem Broker" }
        rig.broker.setReachable(true)
        val violation = rig.broker.violations.firstOrNull()
        if (violation != null && rig.subject.satisfiesDurability) rig.broker.violate(violation)
        expectInvalid(rig, Durability.REQUIRED, violation.takeIf { rig.subject.satisfiesDurability })
    }

    /** Nur ein Knoten kann die Nachricht speichern: `publish` scheitert (Nr. 11 c)). */
    private fun failsWithOneNodeLeft(rig: Rig) {
        if (refusesRequired(rig)) return
        rig.ready()
        val others = (0 until BrokerFixture.NODES).filter { it != rig.broker.leaderNode }
        others.forEach { rig.broker.setNodeRunning(it, false) }
        val message = rig.message()
        oracle(runCatching { rig.publisher.publish(message) }.isFailure) { "publish gelingt mit einem Knoten" }
        oracle(rig.broker.stored(message.messageId) == null) { "der Broker führt die Nachricht trotz des Fehlers" }
    }

    /** Bestätigt, nicht quittiert, dann fällt der führende Knoten samt Datenträger aus: Die Nachricht kommt an. */
    private fun deliversAfterLeaderLoss(rig: Rig) {
        if (refusesRequired(rig)) return
        rig.ready()
        rig.broker.setConsumersRunning(false)
        val message = rig.message()
        rig.publisher.publish(message)
        rig.broker.removeNode(rig.broker.leaderNode)
        rig.broker.setConsumersRunning(true)
        roles.forEach { rig.awaitDelivery(message, it.name, "nach dem Ausfall des führenden Knotens") }
    }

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

    private const val MIN_COPIES = 2
    private const val BYTE_VALUES = 256
}
