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
 * `read`, `decide` und `execute` prüfen die Frist nach ihren Berechtigungsprüfungen, `execute` auch nach der
 * Prüfung auf den Anfordernden. Eine Abweisung vor der Fristprüfung ändert den Zustand nicht. Ein festgestellter
 * Ablauf bleibt bei zurückgestellter Uhr `EXPIRED` (SPEC-239 Nr. 3 g) und Nr. 4).
 */
interface ReidentificationPort {
    /**
     * Legt eine Freigabe in `REQUESTED` an und liefert ihre Kennung. Ein Attribut mit `DETERMINISTIC` ist
     * `REIDENTIFICATION_NOT_POSSIBLE`, und es entsteht keine Freigabe; einen vernichteten Schlüssel und einen fehlenden
     * Tresoreintrag erkennt erst [execute] (SPEC-239 Nr. 4 a)).
     */
    fun request(
        context: SecurityContext,
        typeId: String,
        objectId: UUID,
        attributeIds: List<String>,
        purpose: ReidentificationPurpose,
        commandId: String,
    ): UUID

    /** Berechtigtes Lesen liefert ab `expiresAt` für eine offene Freigabe `EXPIRED` (SPEC-239 Nr. 3 a) und g)). */
    fun read(context: SecurityContext, grantId: UUID): ReidentificationGrant

    /**
     * `APPROVE` und `REJECT` verlangen `REQUESTED` vor `expiresAt`. Ist eine offene Freigabe nach Prüfung der
     * Berechtigung fällig, wird sie `EXPIRED` und die Entscheidung ist `REIDENTIFICATION_GRANT_INVALID`
     * (SPEC-239 Nr. 3 g)).
     */
    fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String)

    /**
     * Prüft in dieser Reihenfolge Berechtigung und Leserecht, den Anfordernden (eine unbekannte `grantId` und ein
     * anderer Principal sind `ACCESS_DENIED`), den Zustand `APPROVED` vor `expiresAt`
     * (`REIDENTIFICATION_GRANT_INVALID`) und zuletzt die Rückführbarkeit (`REIDENTIFICATION_NOT_POSSIBLE`)
     * (SPEC-239 Nr. 4 b)).
     */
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
    val total: Long?,
    val startedAt: Instant,
    val destroyedKeyId: String? = null,
    val unreadable: Long? = null,
)

data class PseudonymizationRunPage(val items: List<PseudonymizationRunView>, val nextCursor: String?)

/**
 * Driving Port der Läufe der Pseudonymisierung (SPEC-484); Umsetzung in `blf-security`. `list` ordnet aufsteigend nach
 * `runId` als vorzeichenlose Folge der 16 Bytes (SPEC-484 Nr. 3); `cursor` ist für den Aufrufer undurchsichtig.
 */
interface PseudonymizationRunPort {
    fun list(context: SecurityContext, cursor: String?, limit: Int?): PseudonymizationRunPage

    fun read(context: SecurityContext, runId: UUID): PseudonymizationRunView

    fun resume(context: SecurityContext, runId: UUID, commandId: String)
}
