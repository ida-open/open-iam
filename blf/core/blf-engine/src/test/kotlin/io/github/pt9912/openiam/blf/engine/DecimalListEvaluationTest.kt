package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class DecimalListEvaluationTest {
    private val tenant = TenantId("listen")
    private val root = ObjectInstance(tenant, UUID(0, 1), "root", "", 1, emptyMap())
    private val ends = SchemaSnapshot("end", "", listOf(PropertyDefinition("amount", DataType.DECIMAL)), emptyList())
    private val read = Expr.Attr("amount", listOf("many"))

    @Test
    fun `berechnete Elemente prüfen Vor- und Nachkommastellen ohne Rundung`() {
        val standard = component(4, 2)
        val input = evaluate("-2.50", "0.00", "0.0100", "99.99")
        val change = standard.calculatedChange(root, mapOf("amounts" to input))
        assertEquals(decimals("-2.5", "0", "0.01", "99.99"), change?.properties?.get("amounts"))
        for (invalid in listOf("0.001", "1.001", "100.00")) {
            assertEvaluationError {
                standard.calculatedChange(root, mapOf("amounts" to evaluate("-2.50", invalid)))
            }
        }

        val fractional = component(2, 2)
        assertNotNull(fractional.calculatedChange(root, mapOf("amounts" to evaluate("0", "0.99"))))
        assertEvaluationError { fractional.calculatedChange(root, mapOf("amounts" to evaluate("1"))) }
        assertEvaluationError { component(4, 2, maxItems = 1).calculatedChange(root, mapOf("amounts" to input)) }
    }

    @Test
    fun `38 Stellen können ins Ziel geschrieben werden, 39 überschreiten die Ausdrucksgrenze`() {
        val writer = component(39, 0)
        val valid = "9".repeat(38)
        val changed = writer.calculatedChange(root, mapOf("amounts" to evaluate(valid)))
        assertEquals(decimals(valid), changed?.properties?.get("amounts"))
        assertEvaluationError { writer.calculatedChange(root, mapOf("amounts" to evaluate("9".repeat(39)))) }
        val literal = Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal("8".repeat(39))))
        assertEvaluationError { Evaluator.evaluate(literal, root, emptyMap()) }
    }

    @Test
    fun `ein Pfad mit Mehrfachschritt liefert auch ohne Endobjekte einen typisierten Listenwert`() {
        assertEquals(decimals(), evaluate())
        val image = mapOf(read.path to ResolvedRelationPath(emptyList(), 0, collectionEnd = ends))
        assertEquals(TypedValue.Bool(false), Evaluator.evaluate(Expr.Call("exists", listOf(read)), root, image))
        assertEquals(TypedValue.Bool(false), Evaluator.evaluate(Expr.Call("isNull", listOf(read)), root, image))
    }

    @Test
    fun `ein unbestimmter Endwert macht die ganze Liste auch innerhalb eines Aufrufs unbestimmt`() {
        val known = root.copy(
            typeId = "end", id = UUID(0, 2), properties = mapOf("amount" to ObjectValue.Decimal(BigDecimal.ONE)),
        )
        val unknown = known.copy(id = UUID(0, 3), properties = mapOf("amount" to UndeterminedValue))
        val image = mapOf(read.path to ResolvedRelationPath(listOf(known, unknown), 8, collectionEnd = ends))
        val guarded = Expr.Call("if", listOf(Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(true)), read, read))
        val exists = Expr.Call("exists", listOf(read))

        for (expr in listOf(read, guarded, exists)) {
            assertEquals(UndeterminedValue, Evaluator.evaluate(expr, root, image))
        }
    }

    private fun evaluate(vararg strings: String): ObjectValue? {
        val targets = strings.mapIndexed { index, text ->
            root.copy(typeId = "end", id = UUID(0, 2L + index),
                properties = mapOf("amount" to ObjectValue.Decimal(BigDecimal(text))))
        }
        val related = mapOf(read.path to ResolvedRelationPath(targets, targets.size * 8L, collectionEnd = ends))
        return Evaluator.evaluate(read, root, related)
    }

    private fun component(precision: Int, scale: Int, maxItems: Int? = null): ObjectComponent {
        val state = InMemoryState().apply { tenants += tenant }
        val attribute = PropertyDefinition(
            "amounts", DataType.LIST, elementType = DataType.DECIMAL, decimal = DecimalDefinition(precision, scale),
            calculated = true, size = maxItems?.let { SizeDefinition(null, it) },
        )
        val snapshot = SchemaSnapshot("root", "", listOf(attribute), emptyList())
        return ObjectComponent(
            InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)),
            PermissionAuthorization(state), InMemoryAudit(state), StubCatalog(listOf(snapshot)), emptyList(),
            { Instant.EPOCH }, ledger = InMemoryLedger(state), counters = SharedCounter,
        )
    }

    private fun assertEvaluationError(run: () -> Unit) =
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { run() }.code)

    private fun decimals(vararg strings: String) = ObjectValue.DecimalList(strings.map(::BigDecimal))
}
