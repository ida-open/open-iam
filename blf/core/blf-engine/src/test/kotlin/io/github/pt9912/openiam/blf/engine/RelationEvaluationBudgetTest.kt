package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RelationEvaluationBudgetTest {
    private val tenant = TenantId("path")
    private val source = ObjectInstance(tenant, UUID(0, 1), "person", "", 1, emptyMap())

    @Test
    fun `Tiefe zählt Relationsschritte vor dem Zugriff auf das Pfadbild`() {
        val attr = Expr.Attr("name", List(RulePackageReader.MAX_EXPRESSION_DEPTH) { "next" })
        assertLimit("maxDepth") { Evaluator.evaluate(attr, source) }
    }

    /** @spec SPEC-174 Der Standard erlaubt 1.048.576 Eingabebytes und weist 1.048.577 als maxInputBytes ab. */
    @Test
    fun `das vorbereitete Pfadbild trägt Ergebnis und Eingabebytes`() {
        val attr = Expr.Attr("name", listOf("next"))
        val target = source.copy(properties = mapOf("name" to TypedValue.Text("Ende")))
        val prepared = ResolvedRelationPath(listOf(target), 4L)
        assertEquals(TypedValue.Text("Ende"), Evaluator.evaluate(attr, source, mapOf(attr.path to prepared)))
        val atLimit = prepared.copy(inputBytes = 1_048_576L)
        assertEquals(TypedValue.Text("Ende"), Evaluator.evaluate(attr, source, mapOf(attr.path to atLimit)))
        assertLimit("maxInputBytes") {
            Evaluator.evaluate(attr, source, mapOf(attr.path to prepared.copy(inputBytes = 1_048_577L)))
        }
    }

    @Test
    fun `deterministische Grenzen nennen beim Überschreiten ihren Namen`() {
        val budget = ExpressionBudget(maxSteps = 2, maxInputBytes = 4, maxValueBytes = 4)
        val target = source.copy(properties = mapOf("name" to TypedValue.Text("ä")))
        repeat(2) {
            budget.input(target)
            budget.step()
        }
        budget.value(TypedValue.Text("ää"))
        assertLimit("maxInputBytes") { budget.input(target) }
        assertLimit("maxSteps") { budget.step() }
        assertLimit("maxValueBytes") { budget.value(TypedValue.Text("äää")) }
    }

    @Test
    fun `Objektkennung, UUID-Attribut und textgleicher Wert haben verschiedene Grenzen`() {
        val uuid = TypedValue.Text(source.id.toString())
        val field = source.copy(properties = mapOf("reference" to uuid))
        val attr = Expr.Attr("reference")
        val identity = Expr.Attr(Expr.Attr.ID)
        val literal = Expr.Literal(AttributeType.UUID, uuid)
        val path = Expr.Attr("reference", listOf("next"))
        val image = mapOf(path.path to ResolvedRelationPath(listOf(field), 16, uuidAttributes = setOf("reference")))
        fun budget() = ExpressionBudget(maxInputBytes = 16, maxValueBytes = 16)
        assertEquals(uuid, Evaluator.evaluate(identity, source, emptyMap(), budget = budget()))
        assertEquals(uuid, Evaluator.evaluate(attr, field, emptyMap(), setOf("reference"), budget()))
        assertEquals(uuid, Evaluator.evaluate(path, source, image, budget = budget()))
        assertEquals(uuid, Evaluator.evaluate(Expr.Call("coalesce", listOf(literal, literal)),
            source, emptyMap(), budget = budget()))
        assertLimit("maxInputBytes") { Evaluator.evaluate(attr, field, emptyMap(), budget = budget()) }
        assertLimit("maxValueBytes") {
            Evaluator.evaluate(Expr.Literal(AttributeType.TEXT, uuid), source, emptyMap(), budget = budget())
        }
    }

    @Test
    fun `viele skalare Pfade behalten das Vorlesebudget des Max-1-Wegs`() {
        val state = InMemoryState().apply { tenants += tenant }
        val objects = InMemoryObjects(state)
        val snapshot = SchemaSnapshot(source.typeId, "", emptyList(),
            listOf(RelationDefinition("left", source.typeId, 0, 1), RelationDefinition("right", source.typeId, 0, 1)),
        )
        val stands = RuleStands(StubCatalog(listOf(snapshot)), ProcessDeclarations(emptyList()))
        val relations = object : RelationStore by UnusedRelations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ): List<RelationInstance> =
                listOf(RelationInstance(tenantId, UUID(0, 4), relationTypeId, sourceId, sourceId, 1))
        }
        val paths = List(2048) { index ->
            List(25) { step -> if (index and (1 shl step) == 0) "left" else "right" }
        }
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, source)
            val prepared = RelationExpressionReads(tx, stands, objects, relations).resolve(source, paths)
            assertEquals(paths.size, prepared.size)
            prepared.values.forEach { assertNull(it.failure) }
        }
    }

    /**
     * @spec SPEC-043 f) Schon die Vorbereitung eines Listenpfads bricht unter drei Schritten ab.
     * @spec SPEC-460 Nr. 3 Der Pfad verbraucht eine Tiefenstufe.
     */
    @Test
    fun `das Vorlesen eines Listenpfads zaehlt Knoten Quelle und Kante`() {
        val state = InMemoryState().apply { tenants += tenant }
        val objects = InMemoryObjects(state)
        val snapshot = SchemaSnapshot(source.typeId, "", emptyList(),
            listOf(RelationDefinition("next", source.typeId, 0, null)))
        val relations = object : RelationStore by UnusedRelations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ): List<RelationInstance> =
                listOf(RelationInstance(tenantId, UUID(0, 7), relationTypeId, sourceId, sourceId, 1))
        }
        val path = listOf("next")
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, source)
            fun load(steps: Int): ResolvedRelationPath {
                val stands = RuleStands(StubCatalog(listOf(snapshot)), ProcessDeclarations(emptyList()),
                    EngineLimits(maxSteps = steps))
                return RelationExpressionReads(tx, stands, objects, relations).resolve(source, listOf(path)).getValue(path)
            }
            assertEquals(listOf(source), load(3).targets)
            val failure = checkNotNull(load(2).failure) as EvaluationBudgetExceeded
            assertEquals("maxSteps", failure.limit)
            assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
        }
    }

    /**
     * @spec SPEC-043 d) Das Lesen der Beziehung läuft vor der Zeitmessung des Ausdrucks.
     * @spec SPEC-460 Nr. 3 Der Pfad verbraucht eine Tiefenstufe.
     */
    @Test
    fun `eine langsame Lesung zählt nicht zur Dauer und die Zielposition zählt einen Schritt`() {
        var time = 0L
        val limits = EngineLimits(maxDuration = 1, maxSteps = 2) { time }
        val state = InMemoryState().apply { tenants += tenant }
        val snapshot = SchemaSnapshot(source.typeId, "", emptyList(),
            listOf(RelationDefinition("next", source.typeId, 0, 1)))
        val stands = RuleStands(StubCatalog(listOf(snapshot)), ProcessDeclarations(emptyList()), limits)
        val objects = InMemoryObjects(state)
        val relations = object : RelationStore by UnusedRelations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ): List<RelationInstance> {
                time += 5_000_000L
                return listOf(RelationInstance(tenantId, UUID(0, 8), relationTypeId, sourceId, sourceId, 1))
            }
        }
        val attr = Expr.Attr(Expr.Attr.ID, listOf("next"))
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, source)
            val path = RelationExpressionReads(tx, stands, objects, relations).resolve(source, listOf(attr.path))
            val value = Evaluator.evaluate(attr, source, path, budget = limits.budget())
            assertEquals(TypedValue.Text(source.id.toString()), value)
            assertLimit("maxSteps") { Evaluator.evaluate(attr, source, path, budget = EngineLimits(maxSteps = 1).budget()) }
            assertLimit("maxDepth") { Evaluator.evaluate(attr, source, path, budget = EngineLimits(maxDepth = 1).budget()) }
        }
    }

    private fun assertLimit(limit: String, work: () -> Unit) {
        val failure = assertThrows<EvaluationBudgetExceeded> { work() }
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
        assertEquals(limit, failure.limit)
    }
}
