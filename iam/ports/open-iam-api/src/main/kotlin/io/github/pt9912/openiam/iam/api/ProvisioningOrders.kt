package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Zustand eines Provisionierungsauftrags, geschlossene Menge (SPEC-119 Nr. 3). */
enum class ProvisioningOrderState {
    PENDING,
    IN_PROGRESS,
    RETRYABLE,
    RECONCILING,
    VERIFIED,
    QUARANTINED,
    DISCARDED,
}

/** Manuelle Entscheidung über einen Auftrag (SPEC-483 Nr. 5). */
enum class OrderDecision { RESUME, DISCARD, RENEW }

/** Filter der Liste; alle genannten Angaben gelten zugleich (SPEC-483 Nr. 4). */
data class OrderFilter(val targetId: String?, val state: ProvisioningOrderState?, val subjectId: UUID?)

/**
 * Sicht auf einen Auftrag (SPEC-483 Nr. 2): ohne `desired`, `verification`, Kennungen im Ziel, Zuordnungen, Personen
 * und `causes`; Attributwerte und Pseudonyme verlassen den Port nicht. [lastErrorCode] ist ein `ErrorCode`,
 * [lastReasonCode] ein Ursachencode als Text (SPEC-314 Nr. 8 b)).
 */
data class ProvisioningOrderView(
    val orderId: UUID,
    val targetId: String,
    val subjectTypeId: String,
    val subjectId: UUID,
    val state: ProvisioningOrderState,
    val attempts: Int,
    val readRetries: Int,
    val nextRunAt: Instant?,
    val lastErrorCode: ErrorCode?,
    val lastReasonCode: String?,
    val outcomeUnknown: Boolean,
    val superseded: Boolean,
    val createdAt: Instant,
    val version: Long,
)

/** Seite der Aufträge; [restrictedToReadable] ist wahr, wo nicht erlaubte Aufträge fehlen (SPEC-483 Nr. 4). */
data class ProvisioningOrderPage(
    val items: List<ProvisioningOrderView>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
)

/** Ergebnis je Auftrag von `resumeTarget` (SPEC-483 Nr. 6 c)). */
enum class ResumeOutcome { RESUMED, REJECTED }

/**
 * Ein Auftrag im Ergebnis von `resumeTarget`; [code] steht bei `REJECTED`.
 */
data class ResumeItem(val orderId: UUID, val result: ResumeOutcome, val code: ErrorCode?)

/** Ergebnis von `resumeTarget`: nur lesbare Aufträge, sonst ist [restrictedToReadable] wahr (SPEC-483 Nr. 6 e)). */
data class ResumeResult(val items: List<ResumeItem>, val restrictedToReadable: Boolean)

/** Grundlage, auf der ein Ziel freigegeben werden kann, geschlossene Menge (SPEC-483 Nr. 9 b)). */
enum class ReleaseBasis { REMOVED, NEVER_MANAGED }

/** Ein Ziel, dessen Konto die Löschung der Identität bestätigt freigeben kann (SPEC-483). */
data class ReleasableTarget(val targetId: String, val basis: ReleaseBasis)

/** Die freigebbaren Ziele einer Identität, aufsteigend nach `targetId` (SPEC-483 Nr. 10). */
data class ReleasableTargets(val targets: List<ReleasableTarget>)

/**
 * Driving Port der Provisionierungsaufträge (SPEC-483; Umsetzung `open-iam-provisioning`), auch ohne
 * Identitätsverwaltung nutzbar. Schreibende Aufrufe tragen `commandId` (SPEC-443). Eine Abweisung wirft
 * `BlfException`. SPEC-483 nennt weder `FieldKey` noch die Verweise der Ziele noch Typen von
 * `ProvisioningTarget`; der Port nutzt sie nicht.
 */
interface ProvisioningOrderPort {
    /** `provisioning.order.read` und `object.read` am Quellobjekt (SPEC-483 Nr. 1). */
    fun read(context: SecurityContext, orderId: UUID): ProvisioningOrderView

    /** Aufsteigend nach `orderId`; `nextCursor` ist die Kennung des letzten gelieferten (SPEC-483 Nr. 4). */
    fun list(context: SecurityContext, filter: OrderFilter, cursor: String?, limit: Int?): ProvisioningOrderPage

    /** `provisioning.order.decide`; [expectedVersion] ist die `version` des Auftrags (SPEC-483 Nr. 5). */
    fun decide(
        context: SecurityContext,
        orderId: UUID,
        decision: OrderDecision,
        expectedVersion: Long,
        commandId: String,
    )

    /**
     * Wirkt auf die Aufträge des Ziels in `QUARANTINED` mit dem `reasonCode` `RETRIES_EXHAUSTED` oder
     * `TRANSPORT_NOT_SECURED`, dem Grund eines Auftrags (`lastReasonCode`; SPEC-483 Nr. 6).
     */
    fun resumeTarget(context: SecurityContext, targetId: String, commandId: String): ResumeResult

    fun releasableTargets(context: SecurityContext, identityId: UUID): ReleasableTargets

    /** `provisioning.account.release`; [targetIds] nennt genau die zu bestätigenden Ziele (SPEC-483 Nr. 9). */
    fun confirmAccountRelease(context: SecurityContext, identityId: UUID, targetIds: List<String>, commandId: String)
}
