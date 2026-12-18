package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class NumberBranchRecalculationTest : RecalculationFixture() {
    /**
     * Z2 und Z3 in der Neuberechnung: `add(coalesce(amount, rank), 1)` mit fehlendem `amount` und dem größten `INTEGER`
     * rechnet in `DECIMAL` und schreibt die Summe über 64 Bit in das berechnete Attribut `total`.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     * @spec SPEC-460 Nr. 6 add
     */
    @Test
    fun `die Neuberechnung rechnet mit dem gewaehlten INTEGER-Wert als DECIMAL`() {
        catalog.activate(a, """{"formatVersion": "1", "packageId": "zahl", "version": "1", "schemaRefs": ["zaehler"],
            "rules": [{"ruleId": "total", "typeId": "zaehler",
              "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "total",
                "value": {"op": "add", "args": [{"op": "coalesce", "args": [
                  {"op": "attr", "source": "resource", "name": "amount"},
                  {"op": "attr", "source": "resource", "name": "rank"}]},
                  {"op": "literal", "type": "INTEGER", "value": "1"}]}}}]}""")
        val largest = mapOf("rank" to TypedValue.Integer(Long.MAX_VALUE))
        val created = component.create(context(a), ObjectCreation("z-1", "zaehler", largest))

        assertEquals(WorkResult(1, more = false), runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))

        val row = state.objects.getValue(Triple(a, "zaehler", created.objectId))
        assertEquals(ObjectValue.Decimal(BigDecimal("9223372036854775808")), row.properties["total"])
    }
}
