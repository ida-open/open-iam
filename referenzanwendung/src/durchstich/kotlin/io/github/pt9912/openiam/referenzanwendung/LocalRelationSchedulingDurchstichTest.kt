package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der Objektport legt gefundene Neuberechnungen mit der Änderung fest und der Worker schreibt das Ergebnis. */
class LocalRelationSchedulingDurchstichTest {
    private val registry = TypeRegistry.register(listOf(Types))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val tenant = TenantId("lokal")
    private val foreign = TenantId("fremd")
    private val roots = 1..102

    @Test
    fun `lokaler Commit findet alle Ausgangsobjekte über bestehende Kanten`(@TempDir work: Path) {
        val url = installDerivedSchema("lokale_relationssuche", Referenzschema.registry(registry), work)
        val grants = Basiskomposition.GRANTS + listOf(END, OTHER).map { Grant("iam-admin", "object.update", it) }
        val reject = MutationParticipant { _, _, changes ->
            if (changes.any { it.after.properties["name"] == TypedValue.Text("Abbruch") }) {
                throw WriteAborted()
            }
        }
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry,
            furtherParticipants = listOf(reject)).use { app ->
            activate(app, tenant)
            activate(app, foreign)
            val edges = seed(app)
            val caller = context(tenant)
            val aborted = update(END, 201, "name", "Abbruch")
            assertThrows<WriteAborted> { app.commands.update(caller, aborted) }
            assertEquals(TypedValue.Text("alt"), stored(app, tenant, END, 201).properties["name"])
            assertTrue(listJobs(app, tenant).isEmpty())

            assertEquals(2L, app.commands.update(caller, update(OTHER, 203, "name", "Fremder Typ")).version)
            assertTrue(listJobs(app, tenant).isEmpty())

            val first = update(END, 201, "name", "Erstes Ende")
            val second = update(END, 202, "name", "Zweites Ende")
            val result = app.commands.update(caller, first)
            assertEquals(2L, result.version)
            assertEquals(2L, app.commands.update(caller, second).version)
            val expected = expectedJobs(edges, 201) + expectedJobs(edges, 202)
            val scheduled = listJobs(app, tenant)
            assertEquals(expected, scheduled.map { Triple(it.objectId, it.ruleVersion, it.causeId) }.toSet())
            assertEquals(expected.size, scheduled.size)
            assertTrue(scheduled.all { it.typeId == ROOT && it.causeVersion == 2L })
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(caller.issuer, caller.principalId)))
            assertTrue(scheduled.all { it.causes == causes && it.status == RecalculationStatus.PENDING })
            assertTrue(listJobs(app, foreign).isEmpty())
            app.commands.update(context(foreign), update(END, 403, "name", "Fremder Mandant"))
            val foreignJobs = listJobs(app, foreign)
            assertEquals(2, foreignJobs.size)
            assertTrue(foreignJobs.all { it.objectId == id(401) && it.causeId == id(403) })

            assertEquals(result, app.commands.update(caller, first))
            app.commands.update(caller, update(END, 201, "note", "Unbeteiligt", version = 2))
            assertEquals(scheduled, listJobs(app, tenant))

            val completed = drain(app)
            assertEquals(scheduled.map { it.jobId }.toSet(), completed)
            assertEquals(TypedValue.Text("Erstes Ende"), stored(app, tenant, ROOT, 1).properties["summary"])
            assertEquals(TypedValue.Text("Zweites Ende"), stored(app, tenant, ROOT, 2).properties["direct"])
            assertEquals(TypedValue.Text("Erstes Ende"), stored(app, tenant, ROOT, 102).properties["copy"])
            assertEquals(TypedValue.Text("alt"), stored(app, tenant, ROOT, 103).properties["summary"])
            assertEquals(TypedValue.Text("alt"), stored(app, foreign, ROOT, 401).properties["summary"])
        }
    }

    private fun drain(app: Basiskomposition): Set<UUID> = buildSet {
        while (true) {
            val claimed = app.recalculation.claim(tenant).orEmpty()
            if (claimed.isEmpty()) break
            for (job in claimed) {
                assertEquals(JobOutcome.COMPLETED, app.recalculation.process(job))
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

    private fun activate(app: Basiskomposition, tenant: TenantId) {
        val scope = TransactionScope.Tenant(tenant)
        val freigabe = Freigabe()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(scope, freigabe.eintraege)
        val context = context(tenant)
        val via = "\"$CHAIN\",\"$FINISH\""
        val rule = { attribute: String, path: String ->
            """{"ruleId":"$attribute","typeId":"$ROOT","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
               "attributeId":"$attribute","value":{"op":"attr","source":"resource","name":"name","path":[$path]}}}"""
        }
        for ((packageId, rules) in mapOf(
            "bericht" to listOf(rule("summary", via), rule("direct", "\"$DIRECT\"")),
            "kopie" to listOf(rule("copy", via)),
        )) {
            val file = """
                {"formatVersion":"1","packageId":"$packageId","version":"1",
                 "schemaRefs":["$ROOT","$MIDDLE","$END"],"rules":[${rules.joinToString(",")}]}
            """.trimIndent().toByteArray()
            val stand = app.rules.submit(context, file, freigabe.nachweis(tenant, file)).stand
            app.rules.activate(context, stand.packageId, stand.version, stand.digest)
        }
    }

    private data class Edge(val tenant: TenantId, val name: String, val source: Int, val target: Int)

    private fun seed(app: Basiskomposition): List<Edge> {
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
            app.unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                items.forEach { (number, typeId) ->
                    val properties = when (typeId) {
                        ROOT -> mapOf("summary" to old, "direct" to old, "copy" to old)
                        END -> mapOf("name" to old, "note" to old)
                        else -> mapOf("name" to old)
                    }
                    val version = checkNotNull(registry.snapshot(typeId)).version
                    objects.insert(tx, tenantId, ObjectInstance(tenantId, id(number), typeId, version, 1, properties))
                }
                edges.withIndex().filter { it.value.tenant == tenantId }.forEach { (index, edge) ->
                    // Die Relation bestimmt den Seitencursor, auch wenn ihre Reihenfolge von der Quelle abweicht.
                    val relationId = id(3000 - index)
                    app.relations.insert(tx, tenantId,
                        RelationInstance(tenantId, relationId, edge.name, id(edge.source), id(edge.target), 1))
                }
            }
        }
        return edges
    }

    private fun listJobs(app: Basiskomposition, tenant: TenantId): List<RecalculationJob> =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> jobs.list(tx, tenant, null, null, null, 300) }

    private fun stored(app: Basiskomposition, tenant: TenantId, typeId: String, number: Int): ObjectInstance =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            checkNotNull(objects.find(tx, tenant, typeId, id(number), forUpdate = false))
        }

    private fun update(typeId: String, number: Int, attribute: String, value: String, version: Long = 1) =
        ObjectUpdate("update-$number-$attribute-$version", typeId, id(number), version,
            mapOf(attribute to TypedValue.Text(value)), checkNotNull(registry.snapshot(typeId)).version)

    private fun context(tenant: TenantId) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.now(),
        correlationId = UUID.randomUUID().toString(),
    )

    private class WriteAborted : RuntimeException()

    private object Types : TypeModuleProvider {
        override val types: List<Class<*>> =
            listOf(Report::class.java, Entry::class.java, Contact::class.java, Unrelated::class.java)
    }

    @ObjectType(ROOT)
    @Relation(id = CHAIN, target = MIDDLE, max = 1)
    @Relation(id = DIRECT, target = END, max = 1)
    @Relation(id = IGNORED, target = END, max = 1)
    private data class Report(@Calculated val summary: String?, @Calculated val direct: String?, @Calculated val copy: String?)

    @ObjectType(MIDDLE)
    @Relation(id = FINISH, target = END, max = 1)
    private data class Entry(val name: String)

    @ObjectType(END)
    private data class Contact(val name: String, val note: String)

    @ObjectType(OTHER)
    private data class Unrelated(val name: String)

    private companion object {
        const val ROOT = "pfadbericht"
        const val MIDDLE = "pfadstelle"
        const val END = "pfadkontakt"
        const val OTHER = "pfadfremd"
        const val CHAIN = "bericht_stelle"
        const val DIRECT = "bericht_kontakt"
        const val IGNORED = "bericht_unbeteiligte_kante"
        const val FINISH = "stelle_kontakt"

        fun id(number: Int): UUID = UUID(0, number.toLong())
    }
}
