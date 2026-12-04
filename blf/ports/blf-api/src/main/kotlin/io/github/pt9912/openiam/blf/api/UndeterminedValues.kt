package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Eintrag der Liste: das Attribut des Objekts mit Vermerk `RecalculationBlock` seit [since] (SPEC-403 Nr. 1). */
data class UndeterminedEntry(val typeId: String, val objectId: UUID, val attributeId: String, val since: Instant)

/** [restrictedToReadable] ist wahr, wenn ein nicht lesbarer Eintrag fehlt (SPEC-403 Nr. 2). */
data class UndeterminedPage(
    val items: List<UndeterminedEntry>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
)

/** Stand eines Regelpakets, den eine Vorschau auswertete (SPEC-403 Nr. 1). */
data class EvaluatedStand(val packageId: String, val version: String, val digest: String)

/**
 * Vorschau eines unbestimmten Werts (SPEC-403 Nr. 3). [value] fehlt, wenn die Regel das Attribut nicht setzt (SPEC-461
 * Nr. 2). Der Wert steht allein in der Antwort: Die Textform nennt ihn nicht.
 */
data class UndeterminedPreview(
    val objectId: UUID,
    val attributeId: String,
    val value: TypedValue?,
    val ruleStand: EvaluatedStand,
    val blockVersion: Long,
    val previewDigest: String,
) {
    override fun toString(): String = "UndeterminedPreview(objectId=$objectId, attributeId=$attributeId)"
}

/**
 * Driving Port zum Bestätigen unbestimmter berechneter Werte (SPEC-403; Umsetzung `blf-engine`). `confirm` verlangt
 * `previewDigest` und `commandId` als Pflicht (SPEC-403 Nr. 4, SPEC-443 Nr. 1). Eine Abweisung wirft [BlfException].
 */
interface UndeterminedValuePort {
    fun list(context: SecurityContext, cursor: String?, limit: Int?): UndeterminedPage

    fun preview(context: SecurityContext, objectId: UUID, attributeId: String): UndeterminedPreview

    fun confirm(context: SecurityContext, objectId: UUID, attributeId: String, previewDigest: String, commandId: String)
}
