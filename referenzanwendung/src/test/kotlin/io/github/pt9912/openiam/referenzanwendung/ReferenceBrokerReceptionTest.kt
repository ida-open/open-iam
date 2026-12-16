package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.VerifiedBrokerEvent
import io.github.pt9912.openiam.referenzanwendung.komposition.CompositionReadProbe
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReferenceBrokerReceptionTest {
    private val tenant = TenantId("werkstatt")
    private val scope = TransactionScope.Tenant(tenant)
    private val occurred = Instant.parse("2026-03-05T07:00:00Z")
    private val work = CompositionReadProbe(emptyList())
    private val outbox = RecordedOutbox(tenant, occurred.plusSeconds(1))
    private val deliveries = mutableListOf<Delivery>()
    private val declarations = ProcessDeclarations(
        emptyList(), listOf(EventTypeDeclaration("RoleChanged.v1", declared = false)),
    )

    /** @spec SPEC-429 Nr. 5 d) und e), Nr. 9 Die Prüfung erhält die Namen und Typen der gebundenen Rollen. */
    @Test
    fun `Brokerprüfung unterscheidet Calculation und Prozess und erhält die Dauerhaftigkeit`() {
        val calculation = handler(BrokerKernelRole.RECALCULATION)
        val process = handler(BrokerKernelRole.PROCESS)
        val calculationRequest = SubscriptionRequest(
            "blf_Werkstatt_recalculation", listOf("ObjectChanged.v2", "RelationChanged.v2"),
        )
        val processRequest = SubscriptionRequest(
            "blf_Werkstatt_process", listOf("ObjectChanged.v2", "RelationChanged.v2", "RoleChanged.v1"),
        )

        val standalone = PublisherProbe(BrokerVerdict.VERIFIED)
        reception(standalone, Durability.REQUIRED, mapOf(BrokerKernelRole.RECALCULATION to calculation)).use {
            it.start()
        }
        assertEquals(BrokerVerification(listOf(calculationRequest), Durability.REQUIRED), standalone.requests.single())

        val combined = PublisherProbe(BrokerVerdict.VERIFIED)
        val roles = mapOf(BrokerKernelRole.RECALCULATION to calculation, BrokerKernelRole.PROCESS to process)
        reception(combined, Durability.DEVIATION, roles).use { it.start() }
        val checked = combined.requests.single()
        assertEquals(Durability.DEVIATION, checked.durability)
        assertEquals(2, checked.subscriptions.size)
        assertEquals(setOf(calculationRequest, processRequest), checked.subscriptions.toSet())
        assertTrue(deliveries.isEmpty())
        assertTrue(work.transactions.isEmpty())
    }

    /**
     * @spec SPEC-428 Nr. 3 c) und 7 Ein erneuter Prüfaufruf öffnet den Eingang. Beim Herunterfahren wird keine neue Arbeit aufgenommen.
     * @spec SPEC-429 Nr. 6 und 9 c) Die Aufnahme wartet auf VERIFIED. Eine regulär zugestellte Nachricht erreicht ihre Rolle.
     */
    @Test
    fun `Brokerfreigabe erlaubt reguläre Aufnahme und Stopp sperrt weitere Zustellung`() {
        val message = relationCreated()
        val publisher = PublisherProbe(BrokerVerdict.UNREACHABLE)
        val role = BrokerKernelRole.RECALCULATION
        val subscription = "blf_Werkstatt_recalculation"
        val port = reception(publisher, Durability.REQUIRED, mapOf(role to handler(role))).use {
            it.start()
            assertEquals(IntakeResult.RETRY, it.port.receive(subscription, message))
            assertEquals(1, work.transactions.size)
            assertTrue(outbox.lookups.isEmpty())
            assertTrue(deliveries.isEmpty())

            publisher.verdict = BrokerVerdict.VERIFIED
            assertEquals(BrokerVerdict.VERIFIED, it.verifyBroker())
            assertEquals(BrokerVerdict.VERIFIED, it.verifyBroker())
            assertEquals(2, publisher.requests.size)
            assertEquals(publisher.requests.first(), publisher.requests.last())
            assertEquals(IntakeResult.ACKNOWLEDGE, it.port.receive(subscription, message))
            it.port
        }

        assertEquals(IntakeResult.RETRY, port.receive(subscription, message))
        assertEquals(2, work.transactions.size)
        val delivered = deliveries.single()
        val lookup = outbox.lookups.single()
        assertEquals(role, delivered.role)
        assertSame(work.transactions.last(), delivered.tx)
        assertEquals(scope, delivered.tx.scope)
        assertEquals(TraceRead(delivered.tx, tenant, outbox.entry.eventId), lookup)
        assertEquals(tenant, delivered.event.tenantId)
        assertEquals(outbox.entry.eventId, delivered.event.eventId)
        assertEquals(occurred, delivered.event.occurredAt)
        assertEquals(outbox.entry.causes, delivered.event.causes)
        assertEquals(message.type, delivered.event.type)
        assertArrayEquals(message.body, delivered.event.body)
    }

    private fun reception(
        publisher: MessagePublisher,
        durability: Durability,
        roles: Map<BrokerKernelRole, BrokerRoleHandler>,
    ) = ReferenceBrokerReception(
        CalculationMessaging(publisher, Observer, durability = durability),
        "Werkstatt", declarations, roles, work, outbox, Clock { occurred.plusSeconds(2) },
    )

    private fun handler(role: BrokerKernelRole) = BrokerRoleHandler { tx, event ->
        deliveries += Delivery(role, tx, event)
        IntakeResult.ACKNOWLEDGE
    }

    private fun relationCreated(): InboundMessage {
        val relation = UUID.fromString("a1000000-1b01-4199-8c11-000000000001")
        val source = UUID.fromString("a1000000-1b01-4199-8c11-000000000002")
        val target = UUID.fromString("a1000000-1b01-4199-8c11-000000000003")
        val draft = EventDraft(
            UUID.fromString("a1000000-1b01-4199-8c11-000000000004"), "RelationChanged.v2", relation, 1, occurred,
            "a1000000-1b01-4199-8c11-000000000005", source.toString(), mapOf(
                "relationId" to relation.toString(), "relationTypeId" to "team_mitglied",
                "sourceId" to source.toString(), "targetId" to target.toString(), "version" to 1L,
                "change" to "CREATED",
            ),
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "modell-editor"))),
        )
        work.execute(scope) { OutboxEventWriter(outbox).append(it, tenant, draft) }
        return outbox.entry.let { InboundMessage(it.type, it.headers, it.body) }
    }

    private data class Delivery(val role: BrokerKernelRole, val tx: Transaction, val event: VerifiedBrokerEvent)
    private data class TraceRead(val tx: Transaction, val tenantId: TenantId, val id: UUID)

    private class RecordedOutbox(private val tenant: TenantId, private val sentAt: Instant) : OutboxStore {
        lateinit var entry: OutboxEntry
            private set
        val lookups = mutableListOf<TraceRead>()

        override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
            assertEquals(tenant, tenantId)
            assertEquals(TransactionScope.Tenant(tenant), tx.scope)
            this.entry = entry
        }

        override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? {
            lookups += TraceRead(tx, tenantId, eventId)
            return entry.takeIf { tenantId == tenant && it.eventId == eventId }?.let {
                OutboxTrace(it.eventId, it.occurredAt, it.causes, sentAt, it.messageDigest)
            }
        }

        override fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): Nothing = wrongPort()
        override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): Nothing = wrongPort()
        override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Nothing =
            wrongPort()

        override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Nothing = wrongPort()
        override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Nothing = wrongPort()
        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Nothing = wrongPort()

        private fun wrongPort(): Nothing = throw AssertionError("Die Aufnahme liest nur den gespeicherten Nachweis")
    }

    internal class PublisherProbe(var verdict: BrokerVerdict) : MessagePublisher {
        val requests = mutableListOf<BrokerVerification>()

        override fun verify(request: BrokerVerification): BrokerVerdict {
            requests += request
            return verdict
        }

        override fun publish(message: OutboundMessage): Nothing = throw AssertionError("Der Eingang versendet nicht")
    }

    internal object Observer : ObservabilityPort {
        override fun startSpan(span: SpanStart): Nothing = throw AssertionError("Die Aufnahme erzeugt keinen Span")
        override fun count(name: String, delta: Long, attributes: Map<String, String>) = Unit
        override fun record(name: String, value: Double, attributes: Map<String, String>) = Unit
        override fun gauge(name: String, read: () -> List<Sample>): Nothing =
            throw AssertionError("Die Aufnahme legt keine Momentmetrik an")
        override fun log(entry: LogEntry) = Unit
        override fun currentTraceContext() = null
    }
}
