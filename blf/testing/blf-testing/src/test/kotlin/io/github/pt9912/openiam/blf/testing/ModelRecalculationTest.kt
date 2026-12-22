package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.memory.TypedOnlyRecalculationStore
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Erstbestimmung eines rechtewirksamen berechneten Attributs aus der Anlage im neutralen Profil ohne
 * Identitätszuordnungen, gegen die Doubles des Testkits.
 */
internal class ModelRecalculationTest {
    private val now = Instant.parse("2026-01-10T12:00:00Z")
    private val world = EngineWorld(TENANT)
    private val catalog = PackageCatalog(listOf(SNAPSHOT)).apply { activate(TENANT, RULES) }
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))

    /** Attribute, die das aktive Modell liest; leer, solange das Kontrollmodell aktiv ist. */
    private var modelReads: Set<String> = emptySet()
    private val rights = RecalculationRightsSource { _, _ ->
        RecalculationRights(ModelRecalculationRights(MODEL, mapOf(TYPE to modelReads)), emptyMap())
    }

    /** Urheber, die eine Delegation der Outbox für die Spur eines Ereignisses an Stelle der abgelegten liefert. */
    private val traceCauses = mutableMapOf<UUID, CauseSet>()
    private val provenance = object : OutboxStore by world.outbox {
        override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID) =
            world.outbox.trace(tx, tenantId, eventId)?.let { trace ->
                traceCauses[eventId]?.let { trace.copy(causes = it) } ?: trace
            }
    }
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        catalog, emptyList(), { now },
        recalculation = RecalculationScheduler(
            stands, world.jobs, { now }, trackOpenInputs = true, commandRights = rights, relations = world.relations,
        ),
        ledger = world.ledger { now }, counters = world.counters, relations = world.relations,
        standCauses = MemoryStandCauseStore(),
    )
    private fun runnerOn(jobs: RecalculationStore) = RecalculationRunner(
        world.memoryUnitOfWork, world.tenants, jobs, world.objects, stands, component, { now }, world.counters,
        rights, provenanceOutbox = provenance, relations = world.relations,
    )

    private val runner = runnerOn(world.jobs)

    /** Die Erstbestimmung der Anlage, mit Vermerk des berechneten Attributs ([blocked]), über den Speicher [jobs]. */
    private fun firstDetermination(jobs: RecalculationStore, blocked: Boolean): JobOutcome {
        val id = create(1)
        modelReads = setOf("x_display_name")
        val job = checkNotNull(runner.claim(TENANT)).single { it.objectId == id }
        if (blocked) {
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "autor")))
            val block = RecalculationBlock(TENANT, id, "x_display_name", TypedValue.Text("alt"), emptyList(), causes,
                emptyList(), now, 1)
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
                assertTrue(world.jobs.putBlock(tx, TENANT, block, null))
            }
        }
        return runnerOn(jobs).process(checkNotNull(world.state.jobs[TENANT to job.jobId]))
    }

    /** @spec SPEC-386 Nr. 4 e) */
    @Test
    fun `die Erstbestimmung der Anlage gelingt ohne Vermerk`() {
        assertEquals(JobOutcome.COMPLETED, firstDetermination(world.jobs, blocked = false))
    }

    /**
     * Rot, wenn der Nachweis der Erstbestimmung einen Vermerk des Attributs über den portablen Zugang nicht sieht.
     *
     * @spec SPEC-441 Nr. 6 i)
     */
    @Test
    fun `ein Vermerk des Attributs weist die Erstbestimmung ab`() {
        assertEquals(JobOutcome.RETRY, firstDetermination(world.jobs, blocked = true))
    }

    /**
     * Rot, wenn der Nachweis ohne portablen Zugang den Vermerk über den skalaren Zugang nicht sieht.
     *
     * @spec SPEC-441 Nr. 6 i)
     */
    @Test
    fun `ein Vermerk des Attributs weist die Erstbestimmung ohne portablen Zugang ab`() {
        val jobs = TypedOnlyRecalculationStore(world.jobs)
        assertEquals(JobOutcome.RETRY, firstDetermination(jobs, blocked = true))
    }

    /** @spec SPEC-386 Nr. 4 e) */
    @Test
    fun `identisch gebundener Principal mit Identitaet oder Person erfuellt den neutralen Anlagenachweis nicht`() {
        val objects = listOf(create(1), create(2))
        modelReads = setOf("x_display_name")
        val queued = checkNotNull(runner.claim(TENANT)).associateBy { it.objectId }
        val mark = revision()
        for ((index, objectId) in objects.withIndex()) {
            val job = queued.getValue(objectId)
            val actor = job.causes.actors.single()
            val bound = if (index == 0) {
                actor.copy(identityId = UUID.randomUUID())
            } else {
                actor.copy(personId = UUID.randomUUID())
            }
            rebind(job, CauseSet.of(job.causes.origins, setOf(bound)))
            val updated = checkNotNull(world.state.jobs[TENANT to job.jobId])
            assertEquals(JobOutcome.RETRY, runner.process(updated))
            assertEquals(1L, checkNotNull(world.state.objects[Triple(TENANT, TYPE, objectId)]).version)
            assertEquals(3, causes(objectId).size)
        }
        assertEquals(mark, revision())
    }

    /** Bindet Auftrag, offene Eingaben und die Spur des Anlageereignisses an dieselben Urheber [proof]. */
    private fun rebind(job: RecalculationJob, proof: CauseSet) {
        val open = causes(job.objectId)
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            assertTrue(world.jobs.update(tx, TENANT, job.copy(causes = proof), job.leaseVersion))
            world.jobs.removeOpenCauses(tx, TENANT, job.objectId)
            open.forEach { world.jobs.addOpenCause(tx, TENANT, it.copy(causes = proof)) }
        }
        traceCauses[checkNotNull(open.first().eventId)] = proof
    }

    private fun causes(id: UUID) = world.memoryUnitOfWork
        .execute(TransactionScope.Tenant(TENANT)) { world.jobs.openCauses(it, TENANT, listOf(id)) }

    private fun revision() = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) {
        world.counters.lock(it, TENANT, CounterKey.Rights, CounterMode.READ)
    }

    private fun create(index: Int) = component.create(CALLER, ObjectCreation("anlage-$index", TYPE, mapOf(
        "x_given_name" to TypedValue.Text("Ada $index"),
        "x_family_name" to TypedValue.Text("Lovelace"),
        "x_email" to TypedValue.Text("ada-$index@example.org"),
    ))).objectId

    private companion object {
        const val TYPE = "blf_messperson"
        val TENANT = TenantId("messung")
        val MODEL = ModelStand("blf-messmodell", "1.0.0", 2)
        val SNAPSHOT = SchemaSnapshot(
            TYPE, "",
            listOf("x_given_name", "x_family_name", "x_email").map { PropertyDefinition(it, DataType.TEXT) } +
                PropertyDefinition("x_display_name", DataType.TEXT, calculated = true),
            emptyList(),
        )
        val RULES = """
            {"formatVersion":"1","packageId":"anzeigename-blf-messung","version":"1.0.0","schemaRefs":["$TYPE"],
             "rules":[{"ruleId":"display_name","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
               "attributeId":"x_display_name","value":{"op":"concat","args":[
                 {"op":"trim","args":[{"op":"attr","source":"resource","name":"x_given_name"}]},
                 {"op":"literal","type":"TEXT","value":" "},
                 {"op":"trim","args":[{"op":"attr","source":"resource","name":"x_family_name"}]}]}}}]}
        """.trimIndent()
        val CALLER = SecurityContext(
            principalId = "steuerung", principalType = "USER", issuer = "https://messung.example",
            tenantId = TENANT.value, identityId = null, permissions = setOf("object.create", "object.read"),
            authenticatedAt = Instant.EPOCH, correlationId = UUID(0, 7).toString(),
        )
    }
}
