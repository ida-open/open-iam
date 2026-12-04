package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Klartext eines pseudonymisierten Attributs; die Textform nennt nie den Wert (SPEC-239 Nr. 3 e)). */
data class ClearValue(val value: String) {
    override fun toString(): String = "ClearValue"
}

/** Zweck einer Rückführung, ein Code ohne Freitext (SPEC-239 Nr. 3 b)). */
enum class ReidentificationPurpose { DATA_SUBJECT_REQUEST, SECURITY_INCIDENT, LEGAL_OBLIGATION, OPERATIONAL_SUPPORT }

/** Zustand einer Freigabe (SPEC-239 Nr. 3 a)). */
enum class GrantStatus { REQUESTED, APPROVED, REJECTED, USED, EXPIRED }

/** Entscheidung über eine Anforderung (SPEC-484). */
enum class GrantDecision { APPROVE, REJECT }

/** Das Objekt einer Freigabe (SPEC-239 Nr. 3). */
data class GrantObject(val typeId: String, val id: UUID)

/**
 * Freigabe einer Rückführung für genau ein Objekt (SPEC-239 Nr. 3); `requestedBy` und `approvedBy` tragen
 * `ActorRecord`.
 */
data class ReidentificationGrant(
    val tenantId: TenantId,
    val grantId: UUID,
    val objectRef: GrantObject,
    val attributeIds: List<String>,
    val purpose: ReidentificationPurpose,
    val requestedBy: ActorRecord,
    val approvedBy: ActorRecord?,
    val status: GrantStatus,
    val requestedAt: Instant,
    val approvedAt: Instant?,
    val expiresAt: Instant?,
    val usedAt: Instant?,
)

/** Ergebnis der Ausführung: der Klartext je Attribut; er erscheint nur hier (SPEC-484). */
data class ReidentifiedValues(val values: Map<String, ClearValue>)

/**
 * Driving Port der Rückführung (SPEC-484); Umsetzung in `blf-security`. Der Mandant ist der des Sicherheitskontexts.
 */
interface ReidentificationPort {
    fun request(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
        commandId: String,
    ): UUID

    fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant

    fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String)

    fun execute(context: SecurityContext, grantId: UUID): ReidentifiedValues
}

/** Art eines Laufs der Pseudonymisierung (SPEC-241 Nr. 2). */
enum class PseudonymizationRunKind { REKEY_VAULT, PURGE_KEY_FORMS }

/** Zustand eines Laufs (SPEC-241 Nr. 2). */
enum class PseudonymizationRunStatus { PENDING, RUNNING, COMPLETED, QUARANTINED }

/** Sicht auf einen Lauf; [sealKeyId] ist ein `keyId`, nie Schlüsselmaterial (SPEC-484 Nr. 3). */
data class PseudonymizationRunView(
    val runId: UUID,
    val kind: PseudonymizationRunKind,
    val typeId: String,
    val attributeId: String,
    val sealKeyId: String?,
    val status: PseudonymizationRunStatus,
    val processed: Long,
    val total: Long,
    val startedAt: Instant,
)

data class PseudonymizationRunPage(val items: List<PseudonymizationRunView>, val nextCursor: String?)

/** Driving Port der Läufe der Pseudonymisierung (SPEC-484); Umsetzung in `blf-security`. */
interface PseudonymizationRunPort {
    fun list(context: SecurityContext, cursor: String?, limit: Int?): PseudonymizationRunPage

    fun read(context: SecurityContext, runId: UUID): PseudonymizationRunView

    fun resume(context: SecurityContext, runId: UUID, commandId: String)
}
