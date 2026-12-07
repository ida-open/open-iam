package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Ein für das Ereignis ausgewerteter Stand (SPEC-123, „Ausgewertete Regeln“). */
data class AuditEvaluation(
    val packageId: String,
    val rulePackageVersion: String,
    val decisionId: UUID? = null,
    val matchedRuleIds: List<String>,
)

/** Änderungen am übernommenen Bestand der Freigeber-Schlüssel (SPEC-336 Nr. 3). */
data class AllowlistChange(
    val addedKeyIds: List<String>,
    val removedKeyIds: List<String>,
    val changedKeyIds: List<String>,
)

/** Zeitpunkt im Lebenszyklus des Regelpakets, den das Audit erfasst (SPEC-041 h) und i)). */
enum class RuleApprovalTransition { RECEIVED, ACTIVATED, LOADED }

/** Kennungen einer Unterschrift im Audit, ohne die Signaturbytes oder den Schlüssel (SPEC-041 h)). */
data class AuditApprovalSigner(val issuer: String, val principalId: String, val keyId: String)

/** Entgegennahme, Aktivierung oder fehlgeschlagenes Laden eines Regelpakets (SPEC-041 h) und i)). */
data class RuleApprovalChange(
    val transition: RuleApprovalTransition,
    val version: String,
    val digest: String,
    val author: AuditApprovalSigner? = null,
    val approver: AuditApprovalSigner? = null,
) {
    init {
        require(transition != RuleApprovalTransition.LOADED || (author == null && approver == null)) {
            "Ein fehlgeschlagenes Laden nennt keine Unterzeichner"
        }
    }
}

/** Entscheidungsverweis für Ablage und Zustellung (SPEC-411 Nr. 10, SPEC-429 Nr. 13, SPEC-492 Nr. 7 e)). */
data class AuditDecisionJustification(val justification: String) {
    init {
        require(REFERENCE.matches(justification)) { "justification muss ein Entscheidungsverweis sein" }
    }

    private companion object {
        val REFERENCE = Regex("[A-Za-z0-9._:/-]{1,128}")
    }
}

/** Anzahl und Zeitraum einer Überführung oder Entfernung (SPEC-123, „Append-only und Aufbewahrung“). */
data class AuditRetentionRange(val count: Long, val from: Instant, val to: Instant) {
    init {
        require(count >= 0) { "Die Anzahl der Ereignisse ist nicht negativ" }
    }
}

/** Die Wartung einer Audit-Kette trägt die für ihre Aktion benannten Felder (SPEC-123 a)). */
data class AuditChainMaintenance(
    val transferred: AuditRetentionRange? = null,
    val removed: AuditRetentionRange? = null,
    val lastRemovedHash: String? = null,
    val restoreId: String? = null,
    val gap: AuditGap? = null,
    val headAuditId: UUID? = null,
) {
    init {
        require(lastRemovedHash == null || HASH.matches(lastRemovedHash)) {
            "lastRemovedHash hat die Form nach SPEC-123"
        }
        require(restoreId == null || RESTORE_ID.matches(restoreId)) { "restoreId hat die Form nach SPEC-428" }
    }

    private companion object {
        val HASH = Regex("[0-9a-f]{64}")
        val RESTORE_ID = Regex("[A-Za-z0-9_-]{1,64}")
    }
}

/** Anzahl und Zeitbereich der in einem Ausstellerfenster gesammelten Abweisungen (SPEC-352 Nr. 7 f)). */
data class IssuerRejectionSummary(val count: Long, val from: Instant, val to: Instant) {
    init {
        require(count > 0) { "Eine Zusammenfassung erfasst mindestens eine Abweisung" }
    }
}

/** Bestätigung für ein berechnetes Attribut (SPEC-403 Nr. 4). */
data class CalculationConfirmation(val attributeId: String)
