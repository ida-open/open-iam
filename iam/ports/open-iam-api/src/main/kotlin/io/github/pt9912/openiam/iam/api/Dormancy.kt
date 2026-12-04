package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext
import java.util.UUID

/** Art eines Ruheeintrags (SPEC-340 Nr. 1), geschlossene Menge. */
enum class DormantLinkKind { RELATION, ROLE_OWNER, ROLE_APPROVER, OFFER_APPROVER, REVIEWER }

/** Ein Ruheeintrag; [relationExists] sagt, ob die Beziehung besteht (SPEC-340 Nr. 5). */
data class DormancyEntryView(
    val entryId: String,
    val kind: DormantLinkKind,
    val version: Long,
    val relationExists: Boolean,
)

/** Ein Eintrag der Bestätigung mit seiner erwarteten Version (SPEC-340 Nr. 5). */
data class DormancyConfirmation(val entryId: String, val expectedVersion: Long)

/**
 * Driving Port der ruhenden Beziehungen (SPEC-340 Nr. 5; Umsetzung `open-iam-identity`). [confirm] gilt für alle
 * genannten Einträge oder keinen und ist eine entscheidende Handlung (SPEC-348 Nr. 2). Eine Abweisung wirft
 * `BlfException`.
 */
interface DormancyPort {
    /** Die Einträge dieser Identität, auch einer gelöschten (`identity.dormancy.read`). */
    fun list(context: SecurityContext, identityId: UUID): List<DormancyEntryView>

    fun confirm(context: SecurityContext, identityId: UUID, entries: List<DormancyConfirmation>, commandId: String)
}
