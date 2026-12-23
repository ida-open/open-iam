package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue

/**
 * Verletzungen von [MemoryRecordStore], die an einer `json`- oder `biginteger`-Spalte ohne `required` das Fehlen eines
 * Werts, die leere Liste bzw. 0 und einen Wert verwechseln: beim Vergleich mit `expected` und beim Schreiben durch
 * `update` (SPEC-446 Nr. 3 b) und e)).
 */
internal object RecordGaps {
    private val EMPTY = RecordValue.Json("[]")
    private val ZERO = TypedValue.Integer(0)

    /** Ob [expected] mit der Verletzung [defect] den Wert [current] trifft, von dem es abweicht. */
    fun updateMatches(defect: Defect?, expected: RecordValue?, current: RecordValue?): Boolean = when (defect) {
        Defect.RECORD_UPDATE_ABSENT_MATCHES_EMPTY -> expected == null && current == EMPTY
        Defect.RECORD_UPDATE_ABSENT_MATCHES_ZERO -> expected == null && current == ZERO
        Defect.RECORD_UPDATE_ABSENT_MATCHES_VALUE -> expected == null && isValue(current)
        Defect.RECORD_UPDATE_EMPTY_MATCHES_ABSENT -> expected == EMPTY && current == null
        Defect.RECORD_UPDATE_ZERO_MATCHES_ABSENT -> expected == ZERO && current == null
        else -> false
    }

    /** Wie [updateMatches], für `delete`. */
    fun deleteMatches(defect: Defect?, expected: RecordValue?, current: RecordValue?): Boolean = when (defect) {
        Defect.RECORD_DELETE_ABSENT_MATCHES_EMPTY -> expected == null && current == EMPTY
        Defect.RECORD_DELETE_ABSENT_MATCHES_ZERO -> expected == null && current == ZERO
        Defect.RECORD_DELETE_ABSENT_MATCHES_VALUE -> expected == null && isValue(current)
        Defect.RECORD_DELETE_EMPTY_MATCHES_ABSENT -> expected == EMPTY && current == null
        Defect.RECORD_DELETE_ZERO_MATCHES_ABSENT -> expected == ZERO && current == null
        else -> false
    }

    /** Der Wert, den `update` mit der Verletzung [defect] statt [value] in [column] schreibt; sonst [value]. */
    fun updated(defect: Defect?, column: RecordColumn, value: RecordValue?): RecordValue? {
        if (column.required) return value
        val json = column.type == RecordColumnType.JSON
        val integer = column.type == RecordColumnType.BIGINTEGER
        return when (defect) {
            Defect.RECORD_UPDATE_EMPTY_WRITES_ABSENT -> value.takeUnless { it == EMPTY }
            Defect.RECORD_UPDATE_ZERO_WRITES_ABSENT -> value.takeUnless { it == ZERO }
            Defect.RECORD_UPDATE_ABSENT_WRITES_EMPTY -> if (json) value ?: EMPTY else value
            Defect.RECORD_UPDATE_ABSENT_WRITES_ZERO -> if (integer) value ?: ZERO else value
            Defect.RECORD_UPDATE_LIST_WRITES_EMPTY -> if (value is RecordValue.Json && isList(value)) EMPTY else value
            Defect.RECORD_UPDATE_NUMBER_WRITES_ZERO -> if (value is TypedValue.Integer) ZERO else value
            else -> value
        }
    }

    private fun isValue(value: RecordValue?) = value != null && value != EMPTY && value != ZERO

    private fun isList(value: RecordValue.Json) = value.value.startsWith("[")
}
