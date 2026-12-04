package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ModelContentError
import java.util.Arrays

/**
 * Reihenfolge von `contentErrors` (SPEC-387 Nr. 10 c)): aufsteigend nach `ruleId`, `fieldPath`, `code`; Text nach der
 * Bytefolge in UTF-8, ein fehlender Wert vor jedem vorhandenen, ein gleicher Eintrag einmal. Mit einer
 * [PolicyQueryDefect] der Gruppe `ERRORS_*` bricht sie genau die Zusage, die der Name nennt.
 */
internal object ContentErrorOrder {
    fun arrange(defect: PolicyQueryDefect?, errors: List<ModelContentError>): List<ModelContentError> {
        val once = if (defect == PolicyQueryDefect.ERRORS_DUPLICATES) errors else errors.distinct()
        val ascending = once.sortedWith(order(defect))
        return when (defect) {
            PolicyQueryDefect.ERRORS_UNSORTED -> once
            PolicyQueryDefect.ERRORS_DESCENDING -> ascending.reversed()
            else -> ascending
        }
    }

    private fun order(defect: PolicyQueryDefect?): Comparator<ModelContentError> {
        val text = textOrder(defect)
        val code = Comparator<ModelContentError> { a, b ->
            if (defect == PolicyQueryDefect.ERRORS_CODE_BY_ORDINAL) a.code.compareTo(b.code)
            else text.compare(a.code.name, b.code.name)
        }
        val rule = Comparator<ModelContentError> { a, b -> text.compare(a.ruleId, b.ruleId) }
        val field = Comparator<ModelContentError> { a, b -> text.compare(a.fieldPath, b.fieldPath) }
        return if (defect == PolicyQueryDefect.ERRORS_CODE_BEFORE_FIELD) {
            rule.thenComparing(code).thenComparing(field)
        } else {
            rule.thenComparing(field).thenComparing(code)
        }
    }

    private fun textOrder(defect: PolicyQueryDefect?): Comparator<String?> {
        val bytes = Comparator<String> { a, b ->
            Arrays.compareUnsigned(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))
        }
        val value = if (defect == PolicyQueryDefect.ERRORS_UTF16_ORDER) naturalOrder() else bytes
        return if (defect == PolicyQueryDefect.ERRORS_MISSING_LAST) nullsLast(value) else nullsFirst(value)
    }
}
