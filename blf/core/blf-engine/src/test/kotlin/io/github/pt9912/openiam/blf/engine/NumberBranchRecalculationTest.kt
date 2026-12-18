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
     * Z2 in der Neuberechnung: `coalesce(amount, rank)` mit fehlendem `amount` schreibt den Wert von `rank` als `DECIMAL`
     * in das berechnete Attribut `total` vom Typ `DECIMAL`.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     */
    @Test
    fun `die Neuberechnung schreibt den gewaehlten INTEGER-Wert als DECIMAL`() {
        catalog.activate(a, """{"formatVersion": "1", "packageId": "zahl", "version": "1", "schemaRefs": ["zaehler"],
            "rules": [{"ruleId": "total", "typeId": "zaehler",
              "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "total",
                "value": {"op": "coalesce", "args": [{"op": "attr", "source": "resource", "name": "amount"},
                  {"op": "attr", "source": "resource", "name": "rank"}]}}}]}""")
        val created = component.create(context(a), ObjectCreation("z-1", "zaehler", mapOf("rank" to TypedValue.Integer(7))))

        assertEquals(WorkResult(1, more = false), runner().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))

        val row = state.objects.getValue(Triple(a, "zaehler", created.objectId))
        assertEquals(ObjectValue.Decimal(BigDecimal("7")), row.properties["total"])
    }
}
