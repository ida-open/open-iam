package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Effect
import java.math.BigDecimal
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Z1 bis Z3 in Regeln: Der Stand, den [RuleStands] lädt, trägt die Aufrufe `if` und `coalesce` vom Typ `DECIMAL` aus
 * der Typprüfung, und [Evaluator] gibt ihren gewählten `INTEGER`-Wert als `DECIMAL` desselben Zahlenwerts zurück, auch
 * wenn das Argument `DECIMAL` von `coalesce` fehlt. [LH-FA-03]
 */
class NumberBranchEvaluationTest {
    private val tenant = TenantId("zahlzweige")
    private val state = InMemoryState().apply { tenants += tenant }
    private val counter = SchemaSnapshot("zaehler", "", listOf(
        PropertyDefinition("flag", DataType.BOOLEAN), PropertyDefinition("rank", DataType.INTEGER),
        PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(20, 2)),
        PropertyDefinition("total", DataType.DECIMAL, decimal = DecimalDefinition(30, 2), calculated = true),
    ), emptyList())

    private fun attr(name: String) = """{"op": "attr", "source": "resource", "name": "$name"}"""

    private fun call(op: String, vararg args: String) = """{"op": "$op", "args": [${args.joinToString()}]}"""

    /** Wert der Regel, die [value] nach `total` schreibt, am Objekt mit [values], ausgewertet im geladenen Stand. */
    private fun evaluated(value: String, vararg values: Pair<String, ObjectValue>): ObjectValue? {
        val catalog = StubCatalog(listOf(counter))
        catalog.activate(tenant, """
            {"formatVersion": "1", "packageId": "zahl", "version": "1", "schemaRefs": ["zaehler"],
            "rules": [{"ruleId": "total", "typeId": "zaehler",
              "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "total", "value": $value}}]}""")
        val stand = InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            RuleStands(catalog, ProcessDeclarations(emptyList())).active(tx, tenant).single()
        }
        val expr = (stand.rules.single().effect as Effect.SetCalculated).value
        val resource = ObjectInstance(tenant, UUID(0, 1), "zaehler", "", 1, values.toMap())
        return Evaluator.evaluate(expr, resource, emptyMap(), decimalChoices = stand.decimalChoices)
    }

    private fun decimal(value: String) = ObjectValue.Decimal(BigDecimal(value))

    /**
     * Z1, Z2: Der gewählte `INTEGER`-Wert ist ein `DECIMAL`; ein gewählter `DECIMAL`-Wert bleibt, ebenso der
     * `INTEGER`-Wert von `if` mit zwei Zweigen `INTEGER`. Bei `coalesce` fehlt das Argument `DECIMAL`, und das erste
     * nicht fehlende ist `INTEGER`.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei if und coalesce
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `gewaehlter INTEGER-Wert von if und coalesce ist DECIMAL`() {
        val one = "rank" to TypedValue.Integer(1)
        val yes = "flag" to TypedValue.Bool(true)
        val no = "flag" to TypedValue.Bool(false)
        val amount = "amount" to decimal("2.5")
        assertEquals(decimal("1"), evaluated(call("if", attr("flag"), attr("rank"), attr("amount")), yes, one, amount))
        assertEquals(decimal("1"), evaluated(call("if", attr("flag"), attr("amount"), attr("rank")), no, one, amount))
        assertEquals(decimal("2.5"), evaluated(call("if", attr("flag"), attr("rank"), attr("amount")), no, one, amount))
        assertEquals(decimal("1"), evaluated(call("coalesce", attr("rank"), attr("amount")), one))
        assertEquals(decimal("1"), evaluated(call("coalesce", attr("amount"), attr("rank"), attr("rank")), one))
        assertEquals(decimal("2.5"), evaluated(call("coalesce", attr("amount"), attr("rank")), one, amount))
        assertEquals(TypedValue.Integer(1), evaluated(call("if", attr("flag"), attr("rank"), attr("rank")), yes, one))
    }

    /**
     * Z3: `add` über den gewählten Wert rechnet in `DECIMAL`; mit dem größten `INTEGER` liegt die Summe über 64 Bit.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     * @spec SPEC-460 Nr. 6 add
     */
    @Test
    fun `add ueber den gewaehlten Wert rechnet in DECIMAL`() {
        val largest = "rank" to TypedValue.Integer(Long.MAX_VALUE)
        val one = """{"op": "literal", "type": "INTEGER", "value": "1"}"""
        val sum = call("add", call("coalesce", attr("rank"), attr("amount")), one)
        assertEquals(decimal("9223372036854775808"), evaluated(sum, largest))
    }
}
