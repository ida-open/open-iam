package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.CalculationBrokerRole
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationCatchup
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Das Nachholen bindet offene Eingaben, deren Outbox-Ereignis nicht mehr wirken kann, über dieselbe Planung wie der
 * Brokereingang, gegen die Doubles des Testkits.
 */
internal class RecalculationCatchupTest {
    private var now = Instant.parse("2026-01-10T12:00:00Z")
    private val world = EngineWorld(TENANT, FOREIGN)
    private val retention = Duration.ofDays(BrokerIntakeBinding.DEFAULT_RETENTION_DAYS.toLong())
    private val packages = PackageCatalog(listOf(SNAPSHOT)).apply {
        for (tenant in listOf(TENANT, FOREIGN)) activate(tenant, rules())
    }
    private val catalog: CatalogView = object : CatalogView by packages {
        override fun relation(relationTypeId: String) = SNAPSHOT.relationDefinitions
            .singleOrNull { it.relationId == relationTypeId }?.let { RegisteredRelation(TYPE, it) }
    }
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val scheduler = RecalculationScheduler(
        stands, world.jobs, { now }, trackOpenInputs = true, relations = world.relations, brokerScheduling = true,
    )
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        catalog, emptyList(), { now }, recalculation = scheduler, ledger = world.ledger { now },
        counters = world.counters, relations = world.relations,
        standCauses = MemoryStandCauseStore(),
    )
    private val runner = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, world.jobs, world.objects, stands, component, { now }, world.counters,
        { _, _ -> RecalculationRights(null, emptyMap()) }, relations = world.relations,
    )
    private val observability = MemoryObservability(null)
    private val lifecycle = LifecycleWorkAdmission()
    private val intake = BrokerMessageIntake(
        BrokerIntakeBinding(
            INSTALLATION, ProcessDeclarations(emptyList()), InitializationRequest(),
            mapOf(BrokerKernelRole.RECALCULATION to
                CalculationBrokerRole(world.counters, world.tenants, world.objects, scheduler)),
        ),
        world.memoryUnitOfWork, world.outbox, { now }, observability, lifecycle,
    )
    private val broker = MemoryBroker(intake, null)

    init {
        lifecycle.transitionTo(LifecycleState.INITIALIZING)
        intake.verifyBroker(broker, Durability.REQUIRED)
        lifecycle.transitionTo(LifecycleState.READY)
        intake.startWorkers()
        for (tenant in listOf(TENANT, FOREIGN)) seed(tenant)
    }

    @AfterEach
    fun close() {
        broker.close()
        observability.close()
    }

    /** @spec SPEC-486 Nr. 1 b) und c) */
    @Test
    fun `RECALCULATION_CATCHUP meldet den ausgefallenen Mandanten und erreicht die übrigen`() {
        val checks = TenantFailureChecks(TENANT, FOREIGN)
        checks.exercise(BackgroundWork.RECALCULATION_CATCHUP, catchup(1, checks = checks))
    }

    /**
     * @spec SPEC-402 Nr. 3 c)
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen`() {
        val catchup = catchup(groupSize = 1)
        change(3, "neuer Wert", "anna")
        val outdated = deliveries(id(3)).single()
        component.deleteRelation(caller("clara"), RelationDeletion("remove", TAIL, id(15), 1))
        val removed = deliveries(id(15)).single()
        change(5, "ungesendet", "bert")
        val unsent = deliveries(id(5)).single()
        markSent(removed, now.minusSeconds(1))
        markSent(outdated, now)

        now = now.plus(retention).minusSeconds(1)
        assertEquals(1, inTenant { tx -> world.outbox.purgeSent(tx, TENANT, now.minus(retention), 100) })
        assertEquals(WorkResult(1, false), catchup.run(WorkScope.AllTenants))
        assertEquals(listOf(id(15)), jobs(TENANT).map { it.causeId })
        now = now.plusSeconds(1)
        assertEquals(WorkResult(1, false), catchup.run(WorkScope.AllTenants))
        val jobs = jobs(TENANT).associateBy { it.causeId }
        assertEquals(setOf(id(3), id(15)), jobs.keys)
        assertEquals(setOf(ActorRecord(ISSUER, "anna")), jobs.getValue(id(3)).causes.actors)
        assertEquals(setOf(ActorRecord(ISSUER, "clara")), jobs.getValue(id(15)).causes.actors)
        val inputs = inTenant { tx -> world.jobs.openCauses(tx, TENANT, listOf(id(2), id(3), id(4))) }
        val bound = inputs.filter { it.changeId in setOf(outdated.eventId, removed.eventId) }
        assertEquals(setOf(outdated.eventId, removed.eventId), bound.map { it.changeId }.toSet())
        assertTrue(bound.all { it.jobs?.size == 1 })
        assertNull(inTenant { tx -> world.jobs.openCauses(tx, TENANT, listOf(id(5))) }
            .single { it.changeId == unsent.eventId }.jobs)
        assertEquals(WorkResult(0, false), catchup.run(WorkScope.AllTenants))

        for (late in listOf(outdated, removed)) {
            assertEquals(IntakeResult.ACKNOWLEDGE, intake.receive(SUBSCRIPTION, InboundMessage(late.type, late.headers,
                late.body)))
        }
        observability.export()
        val missing = observability.received().filterIsInstance<ReceivedSignal.Counter>()
            .filter { it.attributes["code"] == "CAUSES_MISSING" }
        assertEquals(2, missing.size)
        assertEquals(jobs.keys, jobs(TENANT).map { it.causeId }.toSet())
        drain()
        assertEquals(TypedValue.Text("neuer Wert"), value(1, "summary"))
        assertNull(value(1, "alternate"))
        assertTrue(jobs(FOREIGN).isEmpty())
    }

    /** @spec SPEC-486 Nr. 1 */
    @Test
    fun `gesperrter Mandant ruht und ein fälliger Rest wird angezeigt`() {
        val catchup = catchup(groupSize = 1)
        change(3, "links", "anna")
        change(5, "rechts", "bert")
        for (number in listOf(3, 5)) markSent(deliveries(id(number)).single(), now)
        now = now.plus(retention)
        assertEquals(WorkResult(0, false), catchup.run(WorkScope.Tenant(FOREIGN)))
        assertEquals(WorkResult(1, true), catchup.run(WorkScope.AllTenants))
        world.memoryUnitOfWork.execute(TransactionScope.Installation) { tx ->
            val current = checkNotNull(world.tenants.find(tx, TENANT, LockMode.EXCLUSIVE))
            world.tenants.update(tx, current.copy(state = TenantState.SUSPENDED, version = current.version + 1),
                current.version)
        }
        assertEquals(WorkResult(0, false), catchup.run(WorkScope.Tenant(TENANT)))
        assertEquals(WorkResult(0, false), catchup.run(WorkScope.AllTenants))
        assertEquals(1, jobs(TENANT).size)
    }

    private fun catchup(groupSize: Int, checks: TenantFailureChecks? = null) = RecalculationCatchup(
        world.memoryUnitOfWork, checks?.failing(world.tenants) ?: world.tenants,
        world.counters, world.jobs, world.outbox, world.objects, scheduler,
        { now }, { true }, retention, groupSize,
        observability = checks,
    )

    private fun RecalculationCatchup.run(scope: WorkScope) = runDue(BackgroundWork.RECALCULATION_CATCHUP, scope)

    private fun seed(tenant: TenantId) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
        for (number in 1..7) {
            val properties = if (number == 1) {
                mapOf("name" to text("Wurzel")) + listOf("summary", "copy", "alternate").associateWith { text("alt") }
            } else {
                mapOf("name" to text("alt"))
            }
            world.objects.insertFixture(tx, tenant, ObjectInstance(tenant, id(number), TYPE, "", 1, properties))
        }
        val links = listOf(
            Link(11, PREFIX, 1, 2), Link(12, DUPLICATE, 1, 2), Link(13, TAIL, 2, 3),
            Link(14, ALTERNATE, 1, 4), Link(15, TAIL, 4, 5), Link(16, SPARE, 6, 3),
        )
        for (link in links) {
            world.relations.insert(tx, tenant,
                RelationInstance(tenant, id(link.number), link.type, id(link.source), id(link.target), 1), fixtureOperationCauses)
        }
    }

    private fun change(number: Int, name: String, actor: String) = component.update(
        caller(actor), ObjectUpdate("change-$number", TYPE, id(number), 1, mapOf("name" to text(name))),
    )

    private fun deliveries(cause: UUID): List<OutboxEntry> =
        inTenant { tx -> world.outbox.unsent(tx, TENANT, null, 100).filter { it.aggregateId == cause } }

    private fun markSent(row: OutboxEntry, sentAt: Instant) =
        inTenant { tx -> world.outbox.markSent(tx, TENANT, row.eventId, sentAt) }

    private fun jobs(tenant: TenantId) = world.state.jobs.values.filter { it.tenantId == tenant }
        .map { Job((it.cause as RecalculationCause.Change).id, it.causes) }

    private data class Job(val causeId: UUID, val causes: CauseSet)

    private fun value(number: Int, attribute: String) =
        checkNotNull(world.state.objects[Triple(TENANT, TYPE, id(number))]).properties[attribute]

    private fun drain() {
        var due = runner.claim(TENANT).orEmpty()
        while (due.isNotEmpty()) {
            due.forEach { assertEquals(JobOutcome.COMPLETED, runner.process(it)) }
            due = runner.claim(TENANT).orEmpty()
        }
    }

    private fun <T> inTenant(work: (Transaction) -> T): T =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT), work)

    private data class Link(val number: Int, val type: String, val source: Int, val target: Int)

    private fun rules(): String {
        val assignments = mapOf(
            "summary" to listOf(PREFIX, TAIL),
            "copy" to listOf(DUPLICATE, TAIL),
            "alternate" to listOf(ALTERNATE, TAIL),
        )
        val rules = assignments.map { (attribute, path) ->
            val jsonPath = path.joinToString(",") { "\"$it\"" }
            """{"ruleId":"$attribute","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"$attribute","value":{"op":"attr","source":"resource","name":"name","path":[$jsonPath]}}}"""
        }
        return """{"formatVersion":"1","packageId":"route","version":"1","schemaRefs":["$TYPE"],
          "rules":[${rules.joinToString(",")}]}"""
    }

    private companion object {
        const val TYPE = "calculationnode"
        const val PREFIX = "calc_prefix"
        const val DUPLICATE = "calc_duplicate"
        const val ALTERNATE = "calc_alternate"
        const val TAIL = "calc_tail"
        const val SPARE = "calc_spare"
        const val INSTALLATION = "Catchup_Probe"
        const val SUBSCRIPTION = "blf_Catchup_Probe_recalculation"
        const val ISSUER = "https://idp.example"
        val TENANT = TenantId("berechnung")
        val FOREIGN = TenantId("andere_berechnung")
        val SNAPSHOT = SchemaSnapshot(
            TYPE, "",
            listOf(PropertyDefinition("name", DataType.TEXT)) +
                listOf("summary", "copy", "alternate").map { PropertyDefinition(it, DataType.TEXT, calculated = true) },
            listOf(PREFIX, DUPLICATE, ALTERNATE, TAIL, SPARE).map { RelationDefinition(it, TYPE, 0, 1) },
        )
        val OPERATIONS = setOf("object.read", "object.update", "relation.delete", "relation.create")

        fun id(number: Int) = UUID(0, number.toLong())

        fun text(value: String) = TypedValue.Text(value)

        fun caller(actor: String, tenant: TenantId = TENANT) = SecurityContext(
            principalId = actor, principalType = "USER", issuer = ISSUER, tenantId = tenant.value, identityId = null,
            permissions = OPERATIONS, authenticatedAt = Instant.EPOCH, correlationId = UUID(0, 9).toString(),
        )
    }
}
