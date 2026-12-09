package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LocalEventConsumer
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.VerifiedBrokerEvent
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

/** Produktions-UoW, -Outbox, -Writer und -Intake mit beobachtbaren Rollenanschlüssen. */
internal class BrokerIntakePostgresFixture(private val url: String, name: String) {
    val tenant = TenantId(name)
    val scope = TransactionScope.Tenant(tenant)
    val connections = AtomicInteger()
    val outbox = PostgresOutboxStore()
    val unit = PostgresUnitOfWork {
        connections.incrementAndGet()
        connection()
    }
    val observed = BrokerSignalsProbe()
    var now: Instant = OCCURRED
    private val counters = PostgresCounterStore()

    init {
        unit.execute(TransactionScope.Installation) {
            PostgresTenantRegistry().insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
    }

    fun connection(): Connection = DriverManager.getConnection(url)

    fun message(type: String = OBJECT, id: UUID = UUID.randomUUID()): InboundMessage {
        val subject = UUID.randomUUID()
        val draft = EventDraft(
            id, type, subject, 1, OCCURRED, "fixture-correlation", subject.toString(), mapOf("typeId" to "identity"),
            CAUSES,
        )
        return unit.execute(scope) {
            OutboxEventWriter(outbox).append(it, tenant, draft)
            val row = outbox.unhandled(it, tenant, 100).single { entry -> entry.eventId == id }
            InboundMessage(row.type, row.headers, row.body)
        }
    }

    fun port(
        handlers: Map<BrokerKernelRole, BrokerRoleHandler>,
        request: InitializationRequest = InitializationRequest(),
        consumers: List<LocalEventConsumer> = emptyList(),
        adapter: OutboxStore = outbox,
        work: UnitOfWork = unit,
        verified: Boolean = true,
        lifecycle: LifecycleWorkAdmission = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) },
    ): BrokerMessageIntake = BrokerMessageIntake(
        binding(handlers, request, consumers), work, adapter, { now }, observed, lifecycle,
    ).also { if (verified) it.verifyBroker(ProbeBrokerPublisher(), Durability.REQUIRED) }

    fun markSent(message: InboundMessage) {
        unit.execute(scope) { assertTrue(outbox.markSent(it, tenant, eventId(message), now)) }
    }

    fun trace(message: InboundMessage) = unit.execute(scope) { outbox.trace(it, tenant, eventId(message)) }

    fun unreadableCauses(message: InboundMessage) {
        update(message, "causes", "{}")
    }

    fun storedDigest(message: InboundMessage, value: String) {
        update(message, "message_digest", value)
    }

    private fun update(message: InboundMessage, column: String, value: String) {
        connection().use { database ->
            database.prepareStatement("UPDATE blf_outbox SET $column = ? WHERE tenant_id = ? AND event_id = ?").use {
                it.setString(1, value)
                it.setString(2, tenant.value)
                it.setObject(3, eventId(message))
                assertEquals(1, it.executeUpdate())
            }
        }
    }

    fun handler(name: String, accept: (VerifiedBrokerEvent) -> IntakeResult = { IntakeResult.ACKNOWLEDGE }) =
        object : BrokerRoleHandler {
            override fun beforeTrace(tx: Transaction, tenantId: TenantId) {
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            }

            override fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult {
                assertEquals(tenant, event.tenantId)
                counters.lock(tx, tenant, CounterKey.Package(name), CounterMode.ADVANCE)
                return accept(event)
            }
        }

    fun committed(name: String): Long = unit.execute(scope) {
        counters.lock(it, tenant, CounterKey.Package(name), CounterMode.READ)
    }

    companion object {
        const val INSTALLATION = "Broker_Probe"
        const val OBJECT = "ObjectChanged.v2"
        const val RELATION = "RelationChanged.v2"
        const val OTHER = "RoleAssignmentChanged.v1"
        const val DECLARED = "ReferenceNotice.v1"
        const val RECALCULATION = "blf_Broker_Probe_recalculation"
        const val PROCESS = "blf_Broker_Probe_process"
        const val CONSUMER = "blf_Broker_Probe_consumer"
        val OCCURRED: Instant = Instant.parse("2030-01-02T03:04:05.123456Z")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fixture")))

        fun eventId(message: InboundMessage): UUID = UUID.fromString(message.headers.getValue("messageId"))

        fun binding(
            handlers: Map<BrokerKernelRole, BrokerRoleHandler>,
            request: InitializationRequest,
            consumers: List<LocalEventConsumer>,
        ) = BrokerIntakeBinding(INSTALLATION, DECLARATIONS, request, handlers, consumers)

        private val DECLARATIONS = ProcessDeclarations(
            emptyList(), listOf(EventTypeDeclaration(OTHER, declared = false), EventTypeDeclaration(DECLARED, declared = true)),
        )
    }
}

internal class BrokerSignalsProbe : ObservabilityPort {
    data class Count(val name: String, val attributes: Map<String, String>)

    val counts = mutableListOf<Count>()
    val logs = mutableListOf<LogEntry>()

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        assertEquals(1L, delta)
        counts += Count(name, attributes)
    }

    override fun log(entry: LogEntry) {
        logs += entry
    }

    override fun startSpan(span: SpanStart) = error("Kein Span im Eingangstest")
    override fun record(name: String, value: Double, attributes: Map<String, String>) = error("Keine Zeitmetrik")
    override fun gauge(name: String, read: () -> List<Sample>) = error("Keine Momentmetrik")
    override fun currentTraceContext() = null
}

internal class ProbeBrokerPublisher(var verdict: BrokerVerdict = BrokerVerdict.VERIFIED) : MessagePublisher {
    val requests = mutableListOf<BrokerVerification>()

    override fun verify(request: BrokerVerification): BrokerVerdict {
        requests += request
        return verdict
    }

    override fun publish(message: OutboundMessage) = error("Kein ausgehender Versand im Eingangstest")
}
