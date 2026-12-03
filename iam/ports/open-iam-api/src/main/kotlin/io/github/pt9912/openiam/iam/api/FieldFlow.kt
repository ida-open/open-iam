package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/**
 * Feldschlüssel einer gelesenen oder geschriebenen Angabe (SPEC-509 Nr. 1). Zwei Schlüssel sind dieselbe Angabe, wenn
 * [sameAs] wahr ist; `equals` vergleicht die Werte genau.
 */
data class FieldKey(val system: String, val field: String, val selector: Map<String, String> = emptyMap()) {
    /**
     * Wahr, wenn `system` und `field` gleich lang sind und je Zeichen nach der einfachen Groß- und danach der einfachen
     * Kleinbuchstabenabbildung gleichen, und wenn kein `selector`-Name in beiden mit verschiedenen Werten steht
     * (SPEC-509 Nr. 1 a) bis c)). Das ist `String.equals` mit `ignoreCase`: unabhängig von der Locale, ohne
     * Normalisierung; `ı` gleicht `i`, das Kelvin-Zeichen gleicht `k`, `ß` gleicht `SS` nicht, NFC gleicht NFD nicht.
     * `selector`-Namen und -Werte gelten genau. Die Beziehung ist symmetrisch und nicht transitiv: Ein Schlüssel ohne
     * `selector` gleicht jedem Schlüssel mit demselben `system` und `field`.
     */
    fun sameAs(other: FieldKey): Boolean =
        system.equals(other.system, ignoreCase = true) &&
            field.equals(other.field, ignoreCase = true) &&
            selector.none { (name, value) -> other.selector[name]?.let { it != value } ?: false }
}

/**
 * Die Schlüssel der anderen Seite für die Prüfung gegen Kreisläufe (SPEC-509 Nr. 4): `readKeys` die der wirksamen
 * Quellkonfigurationen eines Mandanten (Umsetzung `open-iam-identity`), `writtenKeys` die `writtenFields` der wirksamen
 * Abbildungen (Umsetzung `open-iam-provisioning`). Eine entfernte Quelle und ein entferntes Ziel zählen nicht.
 */
interface FieldFlowDirectory {
    fun readKeys(tx: Transaction, tenantId: TenantId): List<FieldKey>

    fun writtenKeys(tx: Transaction, tenantId: TenantId): List<FieldKey>
}
