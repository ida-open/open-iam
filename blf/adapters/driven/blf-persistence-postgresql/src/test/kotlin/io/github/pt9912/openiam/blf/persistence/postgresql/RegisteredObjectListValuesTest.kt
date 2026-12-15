package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecordValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class RegisteredObjectListValuesTest {
    /** @spec SPEC-254 Nr. 6 · Dezimallisten kanonisieren gleiche Werte und erhalten deren Reihenfolge */
    @Test
    fun canonicalizesDecimalListsByValueWhileRetainingOrder() {
        val property = RegisteredObjectProperty(
            PropertyDefinition("wert", DataType.LIST, elementType = DataType.DECIMAL, decimal = DecimalDefinition(8, 2)),
            "objekt",
        )
        val first = ObjectValue.DecimalList(listOf(BigDecimal("1000.00"), BigDecimal("-2.500"), BigDecimal("0.00")))
        val equal = ObjectValue.DecimalList(listOf(BigDecimal("1E+3"), BigDecimal("-2.5"), BigDecimal.ZERO))
        val reversed = ObjectValue.DecimalList(equal.values.reversed())
        val canonical = """["1E+3","-2.5","0"]"""
        assertEquals(RecordValue.Json(canonical), property.physical(first))
        assertEquals(RecordValue.Json(canonical), property.physical(equal))
        assertEquals(RecordValue.Json("""["0","-2.5","1E+3"]"""), property.physical(reversed))
        assertEquals(listOf("1E+3", "-2.5", "0"), objectHistoryValue(first))
    }

    /** @spec SPEC-001 · gespeicherte Text- und Ganzzahllisten tragen typisierte Elemente in Reihenfolge */
    @Test
    fun bindsAndReadsTextAndIntegerListsInOrder() {
        val text = RegisteredObjectProperty(PropertyDefinition("wert", DataType.LIST, elementType = DataType.TEXT), "objekt")
        val integer = RegisteredObjectProperty(
            PropertyDefinition("wert", DataType.LIST, elementType = DataType.INTEGER),
            "objekt",
        )
        val words = ObjectValue.TextList(listOf("z", "a"))
        val numbers = ObjectValue.IntegerList(listOf(4L, -2L))
        assertEquals(RecordValue.Json("""["z","a"]"""), text.physical(words))
        assertEquals(words, text.fromHistory(listOf("z", "a")))
        assertEquals(RecordValue.Json("[4,-2]"), integer.physical(numbers))
        assertEquals(numbers, integer.fromHistory(listOf(4L, -2L)))
    }
}
