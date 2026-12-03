package io.github.pt9912.openiam.blf.api

/**
 * Wert eines berechneten Attributs, der noch nicht bestimmt ist (SPEC-001, SPEC-340 Nr. 7): nie gleichbedeutend mit
 * einem fehlenden Wert, und aus ihm folgt keine Erlaubnis (SPEC-382 Nr. 1 h)).
 */
data object UndeterminedValue : TypedValue

/** Wert eines pseudonymisierten Attributs (SPEC-001, SPEC-235 Nr. 3): allein die Form, nie der Klartext. */
data class PseudonymizedValue(val form: String) : TypedValue
