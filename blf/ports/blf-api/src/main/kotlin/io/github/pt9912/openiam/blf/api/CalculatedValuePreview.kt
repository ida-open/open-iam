package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Wert eines berechneten Attributs vor und nach einer vorgesehenen Änderung nach den aktiven Regelständen (SPEC-388
 * Nr. 1). [before] fehlt bei einem Objekt, das die Änderung anlegt; [pending] ist wahr, wenn für den Wert eine
 * Neuberechnung aussteht: Dann bestimmt die Vorschau [before] aus den gespeicherten Eingaben statt aus dem
 * gespeicherten Wert (SPEC-386 Nr. 4 g)).
 */
data class PreviewedValue(
    val typeId: String,
    val objectId: UUID,
    val attributeId: String,
    val before: TypedValue?,
    val after: TypedValue?,
    val pending: Boolean,
)

/**
 * Vertrag der Vorschau berechneter Attribute (SPEC-388 Nr. 1), Umsetzung `blf-engine`; sie schreibt nichts. Die
 * Signatur ist eine Lesart von SPEC-388 Nr. 1: Die Zeile nennt Inhalt, keine Form.
 */
interface CalculatedValuePreview {
    /** Die betroffenen Objekte berechneter Attribute von [tenantId] mit ihren Werten vor und nach [change]. */
    fun preview(tx: Transaction, tenantId: TenantId, change: PlannedChange): List<PreviewedValue>
}
