package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Umwandlung `INTEGER` nach `DECIMAL` bei `if` (zweites und drittes Argument) und `coalesce` (SPEC-460 Nr. 5): Die
 * Typprüfung sammelt jeden dieser Aufrufe vom Typ `DECIMAL` in einer Menge aus [set], die Auswertung gibt den gewählten
 * Wert eines gesammelten Aufrufs über [widened] zurück. Die Menge vergleicht Knoten nach Identität, sodass zwei
 * gleich geschriebene Aufrufe an Stellen verschiedenen Typs getrennt bleiben.
 */
object DecimalChoices {
    val OPERATIONS: Set<String> = setOf("if", "coalesce")

    fun set(): MutableSet<Expr> = Collections.newSetFromMap(IdentityHashMap())

    /** `DECIMAL`, wenn alle [types] Zahlen sind und eine davon `DECIMAL` ist; `INTEGER` bei lauter `INTEGER`. */
    fun numberType(types: List<DataType>): DataType? = when {
        !types.all(NumericExpressions::isNumber) -> null
        DataType.DECIMAL in types -> DataType.DECIMAL
        else -> DataType.INTEGER
    }

    /** Ein `INTEGER`-Wert als `DECIMAL` desselben Zahlenwerts; jeder andere Wert und ein fehlender bleiben. */
    fun widened(value: ObjectValue?): ObjectValue? =
        if (value is TypedValue.Integer) ObjectValue.Decimal(BigDecimal.valueOf(value.value)) else value
}
