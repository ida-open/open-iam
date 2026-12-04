package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/**
 * Zustand einer Ausnahme der Funktionstrennung, geschlossene Menge. Gültig ist sie in `ACTIVE`, solange `now` vor
 * `validUntil` liegt und die Person der genannten Identität `personId` ist (SPEC-311 Nr. 4 c)).
 */
enum class SodExceptionState { ACTIVE, EXPIRED, ENDED }

/** Lesesicht einer Ausnahme (SPEC-311 Nr. 4) ohne `tenantId`. */
data class SodExceptionView(
    val exceptionId: UUID,
    val identityId: UUID,
    val personId: UUID,
    val identityIds: List<UUID>,
    val packageId: String,
    val sodRuleId: String,
    val justification: String?,
    val grantedBy: ActorRecord,
    val grantedAt: Instant,
    val validUntil: Instant,
    val state: SodExceptionState,
    val version: Long,
)

/** Anlass einer Meldung eines Konflikts, geschlossene Menge (SPEC-311 Nr. 6). */
enum class SodConflictCause { RULE_ACTIVATION, EXCEPTION_EXPIRED }

/**
 * Meldung eines Konflikts (SPEC-311 Nr. 6) ohne `tenantId`: [identityId] ist die Identität der Person, [identityIds]
 * nennt die Identitäten, an deren Zuweisungen er besteht. [causeRef] ist die Paketversion bzw. die `exceptionId`.
 */
data class SodConflictView(
    val identityId: UUID,
    val identityIds: List<UUID>,
    val packageId: String,
    val sodRuleId: String,
    val roleIds: List<UUID>,
    val cause: SodConflictCause,
    val causeRef: String,
    val detectedAt: Instant,
    val causes: CauseSet,
)

/**
 * Driving Port der Ausnahmen der Funktionstrennung und der Konflikte (SPEC-314 Nr. 1; Umsetzung
 * `open-iam-governance`). Eine Abweisung wirft `BlfException`.
 *
 * Grenze: Die Spezifikation nennt den Port, keinen Block seiner Operationen. Operation und Parameter
 * folgen SPEC-311 Nr. 4 und Nr. 6 d) und der Zeile der Schnittstelle (SPEC-330); wie die Antwort von [conflicts] „den
 * Stand der Ausnahmen“ trägt (SPEC-311 Nr. 6 d)), nennt die Spezifikation nicht.
 */
interface SodExceptionPort {
    /**
     * Genehmigt eine Ausnahme für die Regel `(packageId, sodRuleId)` und die Identitäten der Person von [identityId];
     * `sod.exception.approve`, eine entscheidende Handlung (SPEC-311 Nr. 4 a)). Widerruf und Verlängerung gibt es
     * nicht (SPEC-311 Nr. 4 c)).
     */
    fun approve(
        context: SecurityContext,
        identityId: UUID,
        packageId: String,
        sodRuleId: String,
        justification: String,
        validUntil: Instant,
        commandId: String,
    ): SodExceptionView

    /** Die aktuellen Konflikte; `sod.conflict.read` (SPEC-311 Nr. 6 d)). */
    fun conflicts(context: SecurityContext, cursor: String?, limit: Int?): IamPage<SodConflictView>
}
