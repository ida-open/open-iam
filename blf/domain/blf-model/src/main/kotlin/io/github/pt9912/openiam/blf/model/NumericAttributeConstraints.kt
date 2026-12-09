package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RangeDefinition
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal

/**
 * Numerische Attributgrenzen des registrierten Snapshots für geschriebene Objektwerte und Policy-Prüffälle.
 * Andere Wertformen haben keine numerischen Grenzen.
 */
fun PropertyDefinition.acceptsNumericConstraints(value: ObjectValue): Boolean = when (value) {
    is TypedValue.Integer -> range.contains(BigDecimal.valueOf(value.value))
    is ObjectValue.Decimal -> range.contains(value.value) && decimal.fits(value.value)
    is ObjectValue.IntegerList -> size.contains(value.values.size)
    is ObjectValue.DecimalList -> size.contains(value.values.size) && value.values.all { decimal.fits(it) }
    else -> true
}

private fun SizeDefinition?.contains(length: Int): Boolean =
    this == null || length >= (min ?: 0) && length <= (max ?: Int.MAX_VALUE)

private fun RangeDefinition?.contains(value: BigDecimal): Boolean =
    this == null || value >= BigDecimal(min) && value <= BigDecimal(max)

private fun DecimalDefinition?.fits(value: BigDecimal): Boolean =
    this != null && (value.signum() == 0 ||
        value.scale() <= scale && value.precision().toLong() - value.scale() <= precision - scale)
