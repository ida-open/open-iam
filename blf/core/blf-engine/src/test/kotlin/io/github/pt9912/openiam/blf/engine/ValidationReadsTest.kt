package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.follows
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Validierungen eines geladenen Stands am Objekt- und Relationsbestand im Speicher: ein Artikel mit einer Abteilung
 * (`department`, höchstens eine), Prüfern (`reviewers`, beliebig viele) und der Leitung einer Abteilung (`head`).
 * Der Bestand nennt jede Beziehung als Paar aus Quelle und Ziel, `dormant` die ruhenden.
 */
class ValidationReadsTest {
    private val tenant = TenantId("validation")
    private val blank = PropertyDefinition("blank", DataType.BOOLEAN)
    private val note = PropertyDefinition("note", DataType.TEXT)
    private val snapshots = listOf(
        SchemaSnapshot("article", "", listOf(blank), listOf(
            RelationDefinition("department", "unit", 0, 1), RelationDefinition("reviewers", "unit", 0, null),
        )),
        SchemaSnapshot("unit", "", listOf(blank, note), listOf(RelationDefinition("head", "unit", 0, 1))),
    )
    private val article = instance("article", 1)
    private val first = instance("unit", 2)
    private val second = instance("unit", 3)
    private val state = InMemoryState().apply { tenants += tenant }
    private val edges = mutableListOf<RelationRef>()
    private val dormant = mutableSetOf<RelationRef>()
    private val asked = mutableListOf<List<RelationRef>>()
    private var restricted: RestrictedRelationSource? = RestrictedRelationSource { _, tenantId, relations ->
        assertEquals(tenant, tenantId)
        asked += relations
        relations.map { it in dormant }
    }
    private val relations = object : RelationStore by UnusedRelations {
        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ): List<RelationInstance> = edges
            .filter { it.relationTypeId == relationTypeId && it.sourceId == sourceId }
            .map { RelationInstance(tenantId, it.targetId, relationTypeId, sourceId, it.targetId, 1) }
            .sortedBy { it.relationId.toString() }.filter { after == null || it.relationId.follows(after) }.take(limit)
    }

    private fun instance(type: String, id: Long, note: String? = null) = ObjectInstance(
        tenant, UUID(0, id), type, "", 1,
        mapOf("blank" to TypedValue.Bool(true)) + note?.let { mapOf("note" to TypedValue.Text(it)) }.orEmpty(),
    )

    private fun edge(relation: String, source: ObjectInstance, target: ObjectInstance) =
        RelationRef(relation, source.id, target.id).also { edges += it }

    private fun attr(vararg path: String) =
        """{"op":"attr","source":"resource","name":"blank","path":[${path.joinToString { "\"$it\"" }}]}"""

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    private fun count(value: Int, vararg path: String) =
        call("eq", call("size", attr(*path)), """{"op":"literal","type":"INTEGER","value":"$value"}""")

    /** Wertet je Bedingung eine Regel `r0`, `r1`, … am Artikel aus. */
    private fun evaluate(
        vararg conditions: String, stored: List<ObjectInstance> = listOf(first, second),
    ): ValidationFindings {
        val rules = conditions.mapIndexed { index, condition ->
            """{"ruleId":"r$index","typeId":"article","when":$condition,"effect":{"kind":"REJECT","code":"C"}}"""
        }
        val catalog = StubCatalog(snapshots)
        catalog.activate(tenant, """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["article","unit"],
            "rules":[${rules.joinToString()}]}""")
        val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
        val objects = InMemoryObjects(state)
        return InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            stored.forEach { objects.insertFixture(tx, tenant, it) }
            val equality = ProcessEqualityViews(stands, null).equality(tx, tenant)
            val reads = ValidationReads(tx, stands, objects, relations, restricted, equality)
            val views = { stand: LoadedStand, rule: Rule -> reads.views(stand, rule, article) }
            ValidationRules.evaluate(stands.active(tx, tenant), article, emptySet(), views, {})
        }
    }

    private fun failure(vararg conditions: String, stored: List<ObjectInstance> = listOf(first, second)) =
        when (val failure = assertThrows<RuntimeException> { evaluate(*conditions, stored = stored) }) {
            is BlfException -> failure.code
            is TransactionFailed -> failure.kind
            else -> throw failure
        }

    private fun ValidationFindings.rejected() = rejections.map { it.ruleId }

    private fun entry(vararg matched: String) = AuditEvaluation("p", "1", matchedRuleIds = matched.toList())

    /**
     * @spec SPEC-461 Nr. 3 b)
     * @spec SPEC-460 Nr. 3 c)
     * @spec SPEC-340 Nr. 3 d) eine Sicht ohne ruhende Relation
     */
    @Test
    fun `ohne ruhende Beziehung liest eine Validierung ihre Pfade in einer Sicht`() {
        val direct = edge("department", article, first)
        val head = edge("head", first, second)
        val result = evaluate(call("exists", attr("department", "head")), call("isNull", attr("department", "head")))
        assertEquals(listOf("r0"), result.rejected())
        assertEquals(listOf(entry("r0"), entry()), result.evaluations)
        assertEquals(List(2) { listOf(direct, head) }, asked)
    }

    /**
     * @spec SPEC-340 Nr. 3 d) (2) Ablehnung in einer der beiden Sichten, auch hinter dem ersten Schritt
     * @spec SPEC-123 Ausgewertete Regeln a) beide Durchläufe sind eine Auswertung
     */
    @Test
    fun `eine ruhende Beziehung an jeder Stelle des Pfads fehlt allein in der zweiten Sicht`() {
        val direct = edge("department", article, first)
        val head = edge("head", first, second)
        for (resting in listOf(direct, head)) {
            dormant.clear()
            dormant += resting
            val path = attr("department", "head")
            val result = evaluate(call("exists", path), call("isNull", path))
            assertEquals(listOf("r0", "r1"), result.rejected(), "$resting")
            assertEquals(listOf(entry("r0"), entry("r1")), result.evaluations, "$resting")
            state.objects.clear()
        }
    }

    /** @spec SPEC-123 Ausgewertete Regeln a) beide Durchläufe ohne Ablehnung */
    @Test
    fun `lehnt keine der beiden Sichten ab, entsteht ein Eintrag ohne Treffer`() {
        dormant += edge("department", article, first)
        val never = call("and", call("exists", attr("department")), call("isNull", attr("department")))
        val result = evaluate(never)
        assertEquals(emptyList<String>(), result.rejected())
        assertEquals(listOf(entry()), result.evaluations)
    }

    /** @spec SPEC-340 Nr. 3 d) ohne die ruhenden, die übrigen Relationen bleiben */
    @Test
    fun `die zweite Sicht einer Sammlung behaelt die nicht ruhenden Beziehungen`() {
        edge("reviewers", article, first)
        dormant += edge("reviewers", article, second)
        val result = evaluate(count(2, "reviewers"), count(1, "reviewers"), count(0, "reviewers"))
        assertEquals(listOf("r0", "r1"), result.rejected())
    }

    /** @spec SPEC-340 Nr. 3 d) die Grenzen nach SPEC-043 gelten je Durchlauf */
    @Test
    fun `jede Sicht hat ihr eigenes Eingabebudget`() {
        val large = instance("unit", 2, "x".repeat(600_000))
        edge("reviewers", article, large)
        dormant += edge("reviewers", article, second)
        assertEquals(listOf("r0"), evaluate(count(1, "reviewers"), stored = listOf(large, second)).rejected())
    }

    /** @spec SPEC-341 Nr. 1 f) */
    @Test
    fun `ohne Pfad oder ohne erreichte Beziehung bleibt der Ruhestand ungefragt`() {
        val direct = """{"op":"attr","source":"resource","name":"blank"}"""
        val result = evaluate(call("exists", direct), call("isNull", attr("department")))
        assertEquals(listOf("r0", "r1"), result.rejected())
        assertEquals(listOf(entry("r0"), entry("r1")), result.evaluations)
        assertEquals(emptyList<List<RelationRef>>(), asked)
    }

    /** @spec SPEC-340 Nr. 3 d) */
    @Test
    fun `ohne gebundene Quelle des Ruhestands gilt eine Sicht`() {
        restricted = null
        edge("department", article, first)
        assertEquals(listOf(entry("r0")), evaluate(call("exists", attr("department"))).evaluations)
    }

    /** Eine Antwort mit anderer Zahl von Einträgen weist keine Beziehung zu. @spec SPEC-341 Nr. 1 f) je Eintrag */
    @Test
    fun `eine unvollstaendige Antwort zum Ruhestand beendet die Auswertung`() {
        restricted = RestrictedRelationSource { _, _, _ -> emptyList() }
        edge("department", article, first)
        assertThrows<IllegalStateException> { evaluate(call("exists", attr("department"))) }
    }

    /**
     * @spec SPEC-461 Nr. 6 der Fehler des Pfads
     * @spec SPEC-441 Nr. 1 b) fehlendes Ende einer Relation
     * @spec SPEC-460 Nr. 11 der erste Fehler von links
     */
    @Test
    fun `ein Fehler beim Aufloesen endet mit seinem Code in der Reihenfolge des Ausdrucks`() {
        val large = instance("unit", 2, "x".repeat(1_100_000))
        edge("department", article, large)
        val both = call("and", call("exists", attr("reviewers")), call("exists", attr("department")))
        val swapped = call("and", call("exists", attr("department")), call("exists", attr("reviewers")))
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure(both, stored = listOf(large)))
        state.objects.clear()
        edge("reviewers", article, second)
        assertEquals(TransactionFailed.Kind.CONFLICT, failure(both, stored = listOf(large)))
        state.objects.clear()
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure(swapped, stored = listOf(large)))
    }
}
