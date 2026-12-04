package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.util.UUID

/** Art eines Ruheeintrags (SPEC-340 Nr. 1), geschlossene Menge. */
enum class DormantLinkKind { RELATION, ROLE_OWNER, ROLE_APPROVER, OFFER_APPROVER, REVIEWER }

/**
 * Ein Ruheeintrag mit den Feldern des Datensatzes außer `keyId`, `principalKey` und `partyPersonIds`; [relationExists]
 * sagt, ob die Beziehung besteht (SPEC-341 Nr. 10 b), SPEC-340 Nr. 5).
 */
data class DormancyEntryView(
    val entryId: UUID,
    val identityId: UUID,
    val kind: DormantLinkKind,
    val relationTypeId: String?,
    val sourceId: UUID?,
    val targetId: UUID?,
    val ref: String?,
    val since: Instant,
    val version: Long,
    val relationExists: Boolean,
)

/** Ein Eintrag der Bestätigung mit seiner erwarteten Version (SPEC-340 Nr. 5). */
data class DormancyConfirmation(val entryId: UUID, val expectedVersion: Long)

/**
 * Driving Port der ruhenden Beziehungen (SPEC-340 Nr. 5; Umsetzung `open-iam-identity`). [confirm] gilt für alle
 * genannten Einträge oder keinen und ist eine entscheidende Handlung (SPEC-348 Nr. 2). Eine Abweisung wirft
 * `BlfException`.
 */
interface DormancyPort {
    /** Die Einträge dieser Identität, auch einer gelöschten, aufsteigend nach `entryId` (`identity.dormancy.read`). */
    fun list(context: SecurityContext, identityId: UUID, cursor: String?, limit: Int?): IamPage<DormancyEntryView>

    fun confirm(context: SecurityContext, identityId: UUID, entries: List<DormancyConfirmation>, commandId: String)
}
