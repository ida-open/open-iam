package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.process.StepOutcome
import io.github.pt9912.openiam.iam.access.AssignmentGate
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.math.BigDecimal
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** REG-E2E-016 liest sortierte Mehrfachpfade; eine Kantenlöschung stößt die Neuberechnung rückwärts an. */
class MultiRelationPathDurchstichTest {
    private val registry = TypeRegistry.register(listOf(Types))
    private val snapshot = checkNotNull(registry.snapshot(TYPE))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val jobs = PostgresRecalculationStore()
    private val tenant = TenantId("listenpfade")
    private val scope = TransactionScope.Tenant(tenant)
    private val freigabe = Freigabe()
    private val promoted = "promoted" to ObjectValue.Decimal(BigDecimal("7"))
    private val context = SecurityContext(
        "admin-1", "USER", "https://idp.example", tenant.value, null, setOf("iam-admin"), Instant.now(),
        id(900).toString(),
    )

    @Test
    fun `REG-E2E-016 sortiert Werte und behält Wege sowie beide historischen Ergebnisse`(@TempDir work: Path) {
        val url = installDerivedSchema("mehrfachpfade", Referenzschema.registry(registry), work)
        val grants = Basiskomposition.GRANTS + listOf("object.update", "object.read", "relation.delete")
            .map { Grant("iam-admin", it, TYPE) }
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry).use { app ->
            val pinned = activate(app)
            val first = Graph(100, listOf(39, 38, 37, 36, 35))
            val second = Graph(200, listOf(35, 36, 37, 38, 39))
            val graphs = listOf(first, second)
            graphs.forEach { seed(app, pinned, it) }
            drain(app, graphs.flatMap { listOf(it.root, it.empty) }.toSet())

            val before = outputs(
                listOf("10", "9", "9", "\uE000", "𐀀"), listOf(-2L, 9L, 9L, 10L),
                listOf("-2.50", "9007199254740992.01", "9007199254740992.01", "9007199254740992.02"),
            )
            val after = outputs(
                listOf("10", "\uE000", "𐀀", "𐀀", "𐀀"), listOf(-7L, -7L, -2L, 10L),
                listOf("-2.50", "0.0100", "0.0100", "9007199254740992.02"),
            )
            for (graph in graphs) {
                val empty = outputs(emptyList(), emptyList(), emptyList())
                assertVersions(app, graph.empty, listOf(emptyMap(), empty + promoted))
                assertVersions(app, graph.root, listOf(emptyMap(), before + promoted))
                changeSharedTarget(app, graph)
                app.commands.update(context, ObjectUpdate(
                    "refresh-${graph.root}", TYPE, graph.root, 2, mapOf("refresh" to TypedValue.Bool(true)),
                    snapshot.version,
                ))
            }
            drain(app, graphs.map { it.root }.toSet())
            graphs.forEach { graph ->
                val initial = before + promoted
                assertVersions(app, graph.root, listOf(emptyMap(), initial, initial, after + promoted))
            }
            removeOneRoute(app, pinned, first, before, after)
        }
    }

    private fun removeOneRoute(
        app: Basiskomposition, pinned: RuleVersion, graph: Graph,
        before: Map<String, ObjectValue>, after: Map<String, ObjectValue>,
    ) {
        val cause = id(graph.base + 70)
        app.commands.deleteRelation(context, RelationDeletion("remove-first-route", ONE, cause, 1))
        val scheduled = app.unitOfWork.execute(scope) { tx ->
            jobs.list(tx, tenant, RecalculationStatus.PENDING, null, null, 10)
        }.single()
        assertEquals(graph.root, scheduled.objectId)
        assertEquals(pinned, scheduled.ruleVersion)
        assertEquals(cause, scheduled.causeId)
        assertEquals(2L, scheduled.causeVersion)
        drain(app, setOf(graph.root))
        val removed = outputs(
            listOf("10", "\uE000", "𐀀", "𐀀"), listOf(-7L, -2L, 10L),
            listOf("-2.50", "0.0100", "9007199254740992.02"),
        )
        val initial = before + promoted
        assertVersions(app, graph.root, listOf(emptyMap(), initial, initial, after + promoted, removed + promoted))
    }

    @Test
    fun `Objektspalte und Historie lesen nur kanonische Dezimalstrings und bewahren bestehende Listen`(@TempDir work: Path) {
        val url = installDerivedSchema("dezimallisten_codec", Referenzschema.registry(registry), work)
        val id = id(1)
        val stored = outputs(
            listOf("9", "10"), listOf(9L, 10L), listOf("0.00", "1000", "9007199254740992.01", "9007199254740992.02"),
        )
        Basiskomposition({ DriverManager.getConnection(url) }, registry = registry).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.unitOfWork.execute(scope) { tx -> objects.insert(tx, tenant, instance(id, stored)) }
            assertVersions(app, id, listOf(stored))
            assertStoredJson(url, id)

            val malformed = listOf("\"-0\"", "\"1000\"", "\"-2.50\"", "1.25", "null")
            for (token in malformed) {
                val json = """["0",$token,"1E+3"]"""
                writeJson(url, id, """
                    UPDATE obj_listenobjekt SET a_amounts = ?::jsonb WHERE tenant_id = ? AND id = ?
                """.trimIndent(), json)
                val live = assertThrows<IllegalStateException> {
                    app.unitOfWork.execute(scope) { tx -> objects.find(tx, tenant, TYPE, id, forUpdate = false) }
                }
                assertEquals("gespeicherter Objektstand passt nicht zum registrierten Typ", live.message)
                writeJson(url, id, """
                    UPDATE obj_listenobjekt_history SET state = ?::jsonb WHERE tenant_id = ? AND id = ?
                """.trimIndent(), """{"amounts":$json}""")
                val historical = assertThrows<IllegalStateException> {
                    app.unitOfWork.execute(scope) { tx -> objects.versions(tx, tenant, TYPE, id) }
                }
                assertEquals(live.message, historical.message)
            }
        }
    }

    @Test
    fun `ein unbestimmtes Attribut stoppt DECIDE vor dem Prozesszweig mit Folgebefehl`(@TempDir work: Path) {
        val url = installDerivedSchema("unbestimmtes_decide", Referenzschema.registry(registry), work)
        val grants = Basiskomposition.GRANTS + Grant("iam-admin", "object.create", TYPE)
        lateinit var catalog: CatalogView
        Basiskomposition({ DriverManager.getConnection(url) }, grants = grants, registry = registry,
            workerCatalog = { installed ->
                catalog = installed
                installed
            },
        ).use { app ->
            val stand = publish(app, decidePackage())
            val subjectId = app.commands.create(context, ObjectCreation("dormant", TYPE, emptyMap())).objectId
            app.unitOfWork.execute(scope) { tx ->
                val before = checkNotNull(objects.find(tx, tenant, TYPE, subjectId, forUpdate = true))
                val dormant = before.copy(version = 2, properties = mapOf("eligible" to UndeterminedValue))
                assertTrue(objects.update(tx, tenant, dormant, before.version))
            }
            val ref = StepRef(stand.packageId, stand.version, stand.digest, "dormant", "check")
            val evaluation = ProcessStepEvaluation(RuleStands(catalog, AssignmentGate.DECLARATIONS), objects)
            val failure = assertThrows<BlfException> {
                app.unitOfWork.execute(scope) { tx ->
                    evaluation.evaluate(tx, tenant, ref, subjectId, emptyMap(), context.correlationId)
                }
            }
            assertEquals(ErrorCode.EVALUATION_BASIS_DORMANT, failure.code)
            val process = app.processes.claim(tenant).single()
            assertEquals("check", process.currentStep)
            assertEquals(StepOutcome.FAILED, app.processes.step(process))
            assertTrue(app.processes.claim(tenant).isEmpty())
        }
    }

    private fun decidePackage(): ByteArray = """
        {"formatVersion":"1","packageId":"ruhezustand","version":"1","schemaRefs":["$TYPE"],
          "rules":[{"ruleId":"dormant","typeId":"$TYPE",
            "when":{"op":"not","args":[{"op":"attr","source":"resource","name":"eligible"}]},
            "effect":{"kind":"DECIDE","decision":"READY","explanation":"Berechnung bereit"}}],
          "processes":[{"id":"dormant","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"CREATED"},
            "retryPolicy":{"maxAttempts":"1"},"steps":[
              {"stepId":"check","type":"EVALUATE_RULE","ruleId":"dormant"},
              {"stepId":"branch","type":"BRANCH","on":"check","then":"END","otherwise":"command"},
              {"stepId":"command","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                "identityId":{"op":"attr","source":"resource","name":"${'$'}id"},
                "roleId":{"op":"literal","type":"UUID","value":"${Basiskomposition.ROLLE_BERICHTE}"}
              }}
            ]}]}
    """.trimIndent().toByteArray()

    private fun assertStoredJson(url: String, id: UUID) = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement("""
            SELECT o.a_texts, o.a_numbers, o.a_amounts, h.state
            FROM obj_listenobjekt o JOIN obj_listenobjekt_history h USING (tenant_id, id, version)
            WHERE o.tenant_id = ? AND o.id = ?
        """.trimIndent()).use { statement ->
            statement.setString(1, tenant.value)
            statement.setObject(2, id)
            statement.executeQuery().use { rows ->
                assertTrue(rows.next())
                val expected = mapOf(
                    "texts" to listOf("9", "10"),
                    "numbers" to listOf(9L, 10L),
                    "amounts" to listOf("0", "1E+3", "9007199254740992.01", "9007199254740992.02"),
                )
                assertEquals(expected["texts"], JsonReader.read(rows.getString(1)))
                assertEquals(expected["numbers"], JsonReader.read(rows.getString(2)))
                assertEquals(expected["amounts"], JsonReader.read(rows.getString(3)))
                assertEquals(expected, JsonReader.read(rows.getString(4)))
            }
        }
    }

    private fun writeJson(url: String, id: UUID, update: String, json: String) =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(update).use {
                it.setString(1, json)
                it.setString(2, tenant.value)
                it.setObject(3, id)
                assertEquals(1, it.executeUpdate())
            }
        }

    private fun activate(app: Basiskomposition): RuleVersion {
        val rules = listOf("text" to "texts", "number" to "numbers", "amount" to "amounts").joinToString(",") {
            (attribute, output) ->
            val value = """{"op":"attr","source":"resource","name":"$attribute","path":["$MANY","$ONE"]}"""
            val refresh = """{"op":"attr","source":"resource","name":"refresh"}"""
            """{"ruleId":"$output","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"$output","value":{"op":"if","args":[$refresh,$value,$value]}}}"""
        }
        val scalarRule = """{"ruleId":"promoted","typeId":"$TYPE","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"promoted","value":{"op":"attr","source":"resource","name":"integer_input"}}}"""
        val file = """{"formatVersion":"1","packageId":"listenpfad","version":"1",
            "schemaRefs":["$TYPE"],"rules":[$rules,$scalarRule]}""".toByteArray()
        val stand = publish(app, file)
        return RuleVersion(stand.packageId, stand.version)
    }

    private fun publish(app: Basiskomposition, file: ByteArray): RuleStand {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(scope, freigabe.eintraege)
        val stand = app.rules.submit(context, file, freigabe.nachweis(tenant, file)).stand
        app.rules.activate(context, stand.packageId, stand.version, stand.digest)
        return stand
    }

    private fun seed(app: Basiskomposition, pinned: RuleVersion, graph: Graph) =
        app.unitOfWork.execute(scope) { tx ->
            val endValues = listOf(
                element("9", 9L, "9007199254740992.01"),
                element("10", 10L, "9007199254740992.02"),
                element("𐀀", -2L, "-2.50"),
                mapOf("text" to TypedValue.Text("\uE000")),
                emptyMap(),
            )
            for (root in listOf(graph.root, graph.empty)) {
                val input = mapOf("refresh" to TypedValue.Bool(false), "integer_input" to TypedValue.Integer(7L))
                objects.insert(tx, tenant, instance(root, input))
                jobs.insert(tx, tenant, RecalculationJob(
                    tenant, root, root, TYPE, pinned, root, 1,
                    CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
                    RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null,
                ))
            }
            graph.ends.zip(endValues).forEach { (end, values) -> objects.insert(tx, tenant, instance(end, values)) }
            val targets = graph.ends.take(1) + graph.ends
            targets.forEachIndexed { index, end ->
                val branch = id(graph.base + 10 + index)
                objects.insert(tx, tenant, instance(branch, emptyMap()))
                app.relations.insert(tx, tenant, edge(graph, index, MANY, graph.root, branch))
                app.relations.insert(tx, tenant, edge(graph, index + 10, ONE, branch, end))
            }
        }

    private fun changeSharedTarget(app: Basiskomposition, graph: Graph) = app.unitOfWork.execute(scope) { tx ->
        val target = graph.ends.first()
        val old = checkNotNull(objects.find(tx, tenant, TYPE, target, forUpdate = true))
        val changed = old.copy(version = 2, properties = element("𐀀", -7L, "0.0100"))
        assertTrue(objects.update(tx, tenant, changed, old.version))
    }

    private fun drain(app: Basiskomposition, roots: Set<UUID>) {
        val completed = buildSet {
            while (true) {
                val claimed = app.recalculation.claim(tenant).orEmpty()
                if (claimed.isEmpty()) break
                for (job in claimed) {
                    assertEquals(JobOutcome.COMPLETED, app.recalculation.process(job))
                    add(job.objectId)
                }
            }
        }
        assertEquals(roots, completed)
    }

    private fun assertVersions(app: Basiskomposition, root: UUID, expected: List<Map<String, ObjectValue>>) =
        app.unitOfWork.execute(scope) { tx ->
            val stored = checkNotNull(objects.find(tx, tenant, TYPE, root, forUpdate = false))
            val history = objects.versions(tx, tenant, TYPE, root)
            assertEquals(expected.indices.map { it + 1L }, history.map { it.version })
            assertEquals(expected, history.map { it.properties - "refresh" - "integer_input" })
            assertEquals(expected.last(), stored.properties - "refresh" - "integer_input")
        }

    private fun instance(id: UUID, values: Map<String, ObjectValue>) =
        ObjectInstance(tenant, id, TYPE, snapshot.version, 1, values)

    private fun edge(graph: Graph, offset: Int, relation: String, source: UUID, end: UUID) =
        RelationInstance(tenant, id(graph.base + 60 + offset), relation, source, end, 1)

    private fun element(text: String, number: Long, amount: String): Map<String, ObjectValue> =
        mapOf("text" to TypedValue.Text(text), "number" to TypedValue.Integer(number),
            "amount" to ObjectValue.Decimal(BigDecimal(amount)))

    private fun outputs(texts: List<String>, numbers: List<Long>, amounts: List<String>): Map<String, ObjectValue> =
        mapOf("texts" to ObjectValue.TextList(texts), "numbers" to ObjectValue.IntegerList(numbers),
            "amounts" to ObjectValue.DecimalList(amounts.map(::BigDecimal)))

    private class Graph(val base: Int, endNumbers: List<Int>) {
        val root = id(base + 1)
        val empty = id(base + 2)
        val ends = endNumbers.map { id(base + it) }
    }

    private object Types : TypeModuleProvider {
        override val types: List<Class<*>> = listOf(PathNode::class.java)
    }

    @ObjectType(TYPE)
    @Relation(id = MANY, target = TYPE)
    @Relation(id = ONE, target = TYPE, max = 1)
    private data class PathNode(
        val refresh: Boolean?,
        val integer_input: Long?,
        @Calculated @Decimal(16, 2) val promoted: BigDecimal?,
        @Calculated val eligible: Boolean?,
        val text: String?,
        val number: Long?,
        @Decimal(precision = 45, scale = 4) val amount: BigDecimal?,
        @Calculated val texts: List<String>?,
        @Calculated val numbers: List<Long>?,
        @Calculated @Decimal(precision = 45, scale = 4) val amounts: List<BigDecimal>?,
    )

    private companion object {
        const val TYPE = "listenobjekt"
        const val MANY = "listen_auswahl"
        const val ONE = "listen_ziel"

        fun id(number: Int): UUID = UUID(0, number.toLong())
    }
}
