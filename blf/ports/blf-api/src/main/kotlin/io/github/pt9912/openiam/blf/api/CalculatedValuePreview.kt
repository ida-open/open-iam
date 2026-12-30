package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Zu prüfende Definitionen, gelesene Kandidaten für Neuberechnung und übriger Aufwand (SPEC-388 Nr. 1 d)). */
data class PreviewSelection(
    val affectedAttributes: Set<CalculatedAttributeRef>,
    val pendingCandidates: Set<CalculatedObjectAttributeRef>,
    val remainingEffort: Long,
)

data class CalculatedAttributeRef(val typeId: String, val attributeId: String)

data class CalculatedObjectAttributeRef(val typeId: String, val objectId: UUID, val attributeId: String)

sealed interface PreviewResult {
    /** Je begonnenem Attribut ein Eintrag über alle Sichten, auch bei Abbruch (SPEC-388 Nr. 1 d)). */
    val evaluations: List<AuditEvaluation>

    /** Je Wert ein Eintrag ohne festgelegte Reihenfolge; der Aufwand liegt in 0..remainingEffort. */
    data class Values(
        val entries: List<PreviewedValue>, val effort: Long, override val evaluations: List<AuditEvaluation>,
    ) : PreviewResult

    /** Eine erforderliche bestehende Referenz fehlt im Mandanten; die Form eines Werts löst `MissingInput` nie aus. */
    data class MissingInput(override val evaluations: List<AuditEvaluation>) : PreviewResult

    /** Der erste Schritt über der Aufwandsgrenze beendet die Vorschau. */
    data class LimitExceeded(override val evaluations: List<AuditEvaluation>) : PreviewResult

    /** Die Laufzeit einer Berechnung hat die Grenze überschritten (SPEC-388 Nr. 1 d)). */
    data class TimedOut(override val evaluations: List<AuditEvaluation>) : PreviewResult
}

/** Lesefehler oder Ausfall nach Regelbeginn mit den bis dahin erfassten Ständen (SPEC-388 Nr. 1 a) und d)). */
class PreviewUnavailable(val evaluations: List<AuditEvaluation>) : BlfException(ErrorCode.POLICY_UNAVAILABLE)

/** Werte mit und ohne ruhende Beziehungen; [pending] beschreibt den Vorherstand. */
data class PreviewedValue(
    val ref: CalculatedObjectAttributeRef,
    val all: PreviewValues,
    val withoutDormant: PreviewValues,
    val pending: Boolean,
)

/**
 * Jeder Wert in seiner Form nach SPEC-001, auch eine Liste. `null` bedeutet abwesender Wert; ein unbestimmter Wert
 * bleibt unbestimmt (SPEC-388 Nr. 1 d)).
 */
data class PreviewValues(val before: ObjectValue?, val after: ObjectValue?)

/** Berechnet die Vorschau im Lesestand des Aufrufers (SPEC-388 Nr. 1 d)). */
interface CalculatedValuePreview {
    /**
     * Beobachtet die aktiven Regelstände und schreibt weder Werte, Versionen, Aufträge, Ereignisse noch Audit.
     * Nach Beginn einer Auswertung übergibt [PreviewUnavailable] bei Ausfall die Stände an den Wächter.
     * [TransactionFailed], [ScopeViolation] und [Error] erreichen den Aufrufer unverändert.
     */
    fun preview(
        tx: Transaction,
        tenantId: TenantId,
        change: PlannedChange,
        selection: PreviewSelection,
    ): PreviewResult
}
