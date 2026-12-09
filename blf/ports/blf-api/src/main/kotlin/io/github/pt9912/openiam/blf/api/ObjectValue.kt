package io.github.pt9912.openiam.blf.api

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/** Portable Wertform eines Objektattributs (SPEC-001). */
sealed interface ObjectValue {
    /** Exakte Dezimalzahl. Nachgestellte Dezimalnullen ändern den Wert nicht. */
    class Decimal(value: BigDecimal) : ObjectValue {
        val value: BigDecimal = normalizedDecimal(value)

        override fun equals(other: Any?): Boolean = other is Decimal && value == other.value

        override fun hashCode(): Int = value.hashCode()
    }

    data class Date(val value: LocalDate) : ObjectValue

    data class DateTime(val value: Instant) : ObjectValue

    class TextList(values: List<String>) : ObjectValue {
        val values: List<String> = java.util.List.copyOf(values)

        override fun equals(other: Any?): Boolean = other is TextList && values == other.values

        override fun hashCode(): Int = values.hashCode()
    }

    class IntegerList(values: List<Long>) : ObjectValue {
        val values: List<Long> = java.util.List.copyOf(values)

        override fun equals(other: Any?): Boolean = other is IntegerList && values == other.values

        override fun hashCode(): Int = values.hashCode()
    }

    /** Geordnete exakte Dezimalwerte. Dezimalnullen ändern den Wert eines Elements nicht. */
    class DecimalList(values: List<BigDecimal>) : ObjectValue {
        val values: List<BigDecimal> = java.util.List.copyOf(values.map(::normalizedDecimal))

        override fun equals(other: Any?): Boolean = other is DecimalList && values == other.values

        override fun hashCode(): Int = values.hashCode()
    }
}

private fun normalizedDecimal(value: BigDecimal): BigDecimal = try {
    value.stripTrailingZeros()
} catch (_: ArithmeticException) {
    value
}
