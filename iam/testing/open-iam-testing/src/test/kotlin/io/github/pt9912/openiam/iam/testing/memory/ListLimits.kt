package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode

internal const val LIST_DEFAULT_LIMIT = 100
internal const val LIST_MAX_LIMIT = 1000

/** `limit` einer Liste nach SPEC-288; die Schalter spielen je eine Abweichung ein. */
internal class LimitRules(
    private val defaultUnbounded: Boolean = false,
    private val zeroAccepted: Boolean = false,
    private val negativeAccepted: Boolean = false,
    private val aboveMaxAccepted: Boolean = false,
    private val maxRejected: Boolean = false,
    private val oneRejected: Boolean = false,
) {
    /** Die Zahl der Einträge der Seite bei [available] Einträgen; eine Zahl außerhalb von 1 bis 1000 ist abgewiesen. */
    fun pageSize(limit: Int?, available: Int): Int {
        if (limit == null) return if (defaultUnbounded) available else LIST_DEFAULT_LIMIT
        val refused = (limit == 0 && !zeroAccepted) || (limit < 0 && !negativeAccepted) ||
            (limit > LIST_MAX_LIMIT && !aboveMaxAccepted) || (limit == LIST_MAX_LIMIT && maxRejected) ||
            (limit == 1 && oneRejected)
        if (refused) throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return if (limit < 1) available else limit
    }
}
