package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der Objektport legt über bestehende Kanten gefundene Neuberechnungen mit der Änderung fest; der Läufer schreibt sie. */
internal class LocalRelationSchedulingTest {
    private val tenant = TenantId("lokal")
    private val foreign = TenantId("fremd")
    private val roots = 1..102
    private val world = EngineWorld(tenant, foreign)
    private val unitOfWork = world.memoryUnitOfWork
    private val objects = world.objects
    private val relations = world.relations
    private val snapshots = listOf(
        SchemaSnapshot(ROOT, "", listOf("summary", "direct", "copy").map {
            PropertyDefinition(it, DataType.TEXT, calculated = true)
        }, listOf(RelationDefinition(CHAIN, MIDDLE, 0, 1), RelationDefinition(DIRECT, END, 0, 1),
            RelationDefinition(IGNORED, END, 0, 1))),
        SchemaSnapshot(MIDDLE, "", listOf(PropertyDefinition("name", DataType.TEXT, required = true)),
            listOf(RelationDefinition(FINISH, END, 0, 1))),
        SchemaSnapshot(END, "", listOf("name", "note").map { PropertyDefinition(it, DataType.TEXT, required = true) },
            emptyList()),
        SchemaSnapshot(OTHER, "", listOf(PropertyDefinition("name", DataType.TEXT, required = true)), emptyList()),
    )
    private val catalog = PackageCatalog(snapshots).apply {
        val via = "\"$CHAIN\",\"$FINISH\""
        val rule = { attribute: String, path: String ->
            """{"ruleId":"$attribute","typeId":"$ROOT","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
               "attributeId":"$attribute","value":{"op":"attr","source":"resource","name":"name","path":[$path]}}}"""
        }
        for (owner in listOf(tenant, foreign)) {
            for ((packageId, rules) in mapOf(
                "bericht" to listOf(rule("summary", via), rule("direct", "\"$DIRECT\"")),
                "kopie" to listOf(rule("copy", via)),
            )) {
                activate(owner, """
                    {"formatVersion":"1","packageId":"$packageId","version":"1",
                     "schemaRefs":["$ROOT","$MIDDLE","$END"],"rules":[${rules.joinToString(",")}]}
                """.trimIndent())
            }
        }
    }
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val jobs = world.jobs
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val reject = MutationParticipant { _, _, changes ->
        if (changes.any { it.after.properties["name"] == TypedValue.Text("Abbruch") }) throw WriteAborted()
    }
    private val component = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(world.outbox), world.authorization, world.audit, catalog, listOf(reject),
        { now }, recalculation = RecalculationScheduler(stands, jobs, { now }, relations = relations),
        ledger = world.ledger { now }, counters = world.counters, relations = relations,
        standCauses = MemoryStandCauseStore(),
    )
    private val runner = RecalculationRunner(
        unitOfWork, world.tenants, jobs, objects, stands, component, { now }, world.counters,
        { _, _ -> RecalculationRights(null, emptyMap()) }, relations = relations,
    )

    /**
     * @spec LH-FA-03.a Nr. 1
     * @spec LH-FA-03.a Nr. 2
     * @spec LH-FA-03.a Nr. 3
     */
    @Test
    fun `lokaler Commit findet alle Ausgangsobjekte über bestehende Kanten`() {
        val edges = seed()
        val caller = context(tenant)
        assertThrows<WriteAborted> { component.update(caller, update(END, 201, "name", "Abbruch")) }
        assertEquals(TypedValue.Text("alt"), stored(tenant, END, 201).properties["name"])
        assertTrue(jobsOf(tenant).isEmpty())

        assertEquals(2L, component.update(caller, update(OTHER, 203, "name", "Fremder Typ")).version)
        assertTrue(jobsOf(tenant).isEmpty())

        val first = update(END, 201, "name", "Erstes Ende")
        val second = update(END, 202, "name", "Zweites Ende")
        val result = component.update(caller, first)
        assertEquals(2L, result.version)
        assertEquals(2L, component.update(caller, second).version)
        val expected = expectedJobs(edges, 201) + expectedJobs(edges, 202)
        val scheduled = jobsOf(tenant)
        assertEquals(expected, scheduled.map { Triple(it.objectId, it.ruleVersion, cause(it)) }.toSet())
        assertEquals(expected.size, scheduled.size)
        assertTrue(scheduled.all { it.typeId == ROOT && it.causeVersion == 2L })
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(caller.issuer, caller.principalId)))
        assertTrue(scheduled.all { it.causes == causes && it.status == RecalculationStatus.PENDING })
        assertTrue(jobsOf(foreign).isEmpty())
        component.update(context(foreign), update(END, 403, "name", "Fremder Mandant"))
        val foreignJobs = jobsOf(foreign)
        assertEquals(2, foreignJobs.size)
        assertTrue(foreignJobs.all { it.objectId == id(401) && cause(it) == id(403) })

        assertEquals(result, component.update(caller, first))
        component.update(caller, update(END, 201, "note", "Unbeteiligt", version = 2))
        assertEquals(scheduled.toSet(), jobsOf(tenant).toSet())

        val completed = drain()
        assertEquals(scheduled.map { it.jobId }.toSet(), completed)
        assertEquals(TypedValue.Text("Erstes Ende"), stored(tenant, ROOT, 1).properties["summary"])
        assertEquals(TypedValue.Text("Zweites Ende"), stored(tenant, ROOT, 2).properties["direct"])
        assertEquals(TypedValue.Text("Erstes Ende"), stored(tenant, ROOT, 102).properties["copy"])
        assertEquals(TypedValue.Text("alt"), stored(tenant, ROOT, 103).properties["summary"])
        assertEquals(TypedValue.Text("alt"), stored(foreign, ROOT, 401).properties["summary"])
    }

    private fun drain(): Set<UUID> = buildSet {
        while (true) {
            val claimed = runner.claim(tenant).orEmpty()
            if (claimed.isEmpty()) break
            for (job in claimed) {
                assertEquals(JobOutcome.COMPLETED, runner.process(job))
                add(job.jobId)
            }
        }
    }

    private fun expectedJobs(edges: List<Edge>, end: Int): Set<Triple<UUID, RuleVersion, UUID>> = buildSet {
        for (root in roots.toList() + 103) {
            val middle = edges.singleOrNull { it.tenant == tenant && it.name == CHAIN && it.source == root }?.target
            val via = edges.any { it.tenant == tenant && it.name == FINISH && it.source == middle && it.target == end }
            val direct = edges.any { it.tenant == tenant && it.name == DIRECT && it.source == root && it.target == end }
            if (via || direct) add(Triple(id(root), RuleVersion("bericht", "1"), id(end)))
            if (via) add(Triple(id(root), RuleVersion("kopie", "1"), id(end)))
        }
    }

    private data class Edge(val tenant: TenantId, val name: String, val source: Int, val target: Int)

    private fun seed(): List<Edge> {
        val edges = roots.map { Edge(tenant, CHAIN, it, 1010) } + listOf(
            Edge(tenant, FINISH, 1010, 201),
            Edge(tenant, DIRECT, 1, 201),
            Edge(tenant, DIRECT, 2, 202),
            Edge(tenant, IGNORED, 103, 201),
            Edge(foreign, CHAIN, 401, 402),
            Edge(foreign, FINISH, 402, 403),
        )
        val old = TypedValue.Text("alt")
        val own = (roots.toList() + 103).map { it to ROOT } + listOf(1010 to MIDDLE, 201 to END, 202 to END, 203 to OTHER)
        val other = listOf(401 to ROOT, 402 to MIDDLE, 403 to END)
        for ((tenantId, items) in mapOf(tenant to own, foreign to other)) {
            unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                items.forEach { (number, typeId) ->
                    val properties = when (typeId) {
                        ROOT -> mapOf("summary" to old, "direct" to old, "copy" to old)
                        END -> mapOf("name" to old, "note" to old)
                        else -> mapOf("name" to old)
                    }
                    objects.insertFixture(tx, tenantId, ObjectInstance(tenantId, id(number), typeId, "", 1, properties))
                }
                edges.withIndex().filter { it.value.tenant == tenantId }.forEach { (index, edge) ->
                    // Die Kennung der Relation bestimmt den Seitencursor; ihre Ordnung weicht von der der Quelle ab.
                    relations.insert(tx, tenantId,
                        RelationInstance(tenantId, id(3000 - index), edge.name, id(edge.source), id(edge.target), 1), fixtureOperationCauses)
                }
            }
        }
        return edges
    }

    private fun cause(job: RecalculationJob) = (job.cause as RecalculationCause.Change).id

    private fun jobsOf(tenantId: TenantId) = world.state.jobs.values.filter { it.tenantId == tenantId }

    private fun stored(tenantId: TenantId, typeId: String, number: Int) =
        checkNotNull(world.state.objects[Triple(tenantId, typeId, id(number))])

    private fun update(typeId: String, number: Int, attribute: String, value: String, version: Long = 1) =
        ObjectUpdate("update-$number-$attribute-$version", typeId, id(number), version,
            mapOf(attribute to TypedValue.Text(value)))

    private fun context(tenantId: TenantId) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenantId.value,
        identityId = null, permissions = setOf("object.read", "object.update"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID(0, 5).toString(),
    )

    private class WriteAborted : RuntimeException()

    private fun id(number: Int): UUID = UUID(0, number.toLong())

    private companion object {
        const val ROOT = "pfadbericht"
        const val MIDDLE = "pfadstelle"
        const val END = "pfadkontakt"
        const val OTHER = "pfadfremd"
        const val CHAIN = "bericht_stelle"
        const val DIRECT = "bericht_kontakt"
        const val IGNORED = "bericht_unbeteiligte_kante"
        const val FINISH = "stelle_kontakt"
    }
}
