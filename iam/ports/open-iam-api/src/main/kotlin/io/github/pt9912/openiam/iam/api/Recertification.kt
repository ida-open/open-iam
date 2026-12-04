package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/** Zustand einer Kampagne, geschlossene Menge (SPEC-312 Nr. 1). */
enum class CampaignState { DRAFT, PENDING, RUNNING, ESCALATED, CLOSED }

/** Status einer Position, geschlossene Menge (SPEC-312 Nr. 1). */
enum class RecertificationItemStatus { OPEN, CONFIRMED, REVOKED, OVERDUE, LAPSED }

/** Entscheidung über eine Position (SPEC-312 Nr. 3). */
enum class RecertificationDecision { CONFIRM, REVOKE }

/** Ursache, aus der eine Kampagne keinen automatischen Entzug mehr ausführt, geschlossene Menge (SPEC-312 Nr. 8). */
enum class AutoRevokeBlockCause { TENANT_LOCK, RESTORE }

/** `autoRevokeBlocked` einer Kampagne und ihres Berichts (SPEC-312 Nr. 8). */
data class AutoRevokeBlock(val cause: AutoRevokeBlockCause, val at: Instant)

/**
 * Angabe zum Anlegen einer Kampagne (SPEC-312 Nr. 2 a)): genau eine der Listen [roleIds], [offerIds] und [identityIds]
 * ist gesetzt. Der Typ prüft das nicht; ein Verstoß weist die Umsetzung ab.
 */
data class CampaignDefinition(
    val roleIds: List<UUID>?,
    val offerIds: List<UUID>?,
    val identityIds: List<UUID>?,
    val reviewers: List<Actor>,
    val deadline: Instant,
    val autoRevoke: Boolean,
)

/** Lesesicht einer Kampagne ohne Positionen (SPEC-312 Nr. 1) ohne `tenantId`. */
data class CampaignView(
    val campaignId: UUID,
    val roleIds: List<UUID>?,
    val offerIds: List<UUID>?,
    val identityIds: List<UUID>?,
    val reviewers: List<Actor>,
    val deadline: Instant,
    val autoRevoke: Boolean,
    val createdBy: ActorRecord,
    val startedBy: ActorRecord?,
    val approvedBy: ActorRecord?,
    val state: CampaignState,
    val startedAt: Instant?,
    val closedAt: Instant?,
    val autoRevokeBlocked: AutoRevokeBlock?,
    val version: Long,
)

/** Eine Position der Kampagne (SPEC-312 Nr. 1); bei einem Zugriff ist [assignmentId] die `accessId`. */
data class CampaignItem(
    val campaignId: UUID,
    val assignmentId: UUID,
    val identityId: UUID,
    val subjectPersonId: UUID,
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
    val status: RecertificationItemStatus,
    val overdueAt: Instant?,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val represented: Representation?,
    val deputyshipId: UUID?,
    val appointedBy: ActorRecord?,
    val version: Long,
)

/**
 * Position im Bericht (SPEC-312 Nr. 6): [representedIdentityId] steht bei Vertretung, [responsible] bei einer
 * Dienstidentität, [identityAttributes] trägt ein pseudonymisiertes Attribut nur als Pseudonym.
 */
data class CampaignReportItem(
    val assignmentId: UUID,
    val identityId: UUID,
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
    val status: RecertificationItemStatus,
    val overdueAt: Instant?,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val representedIdentityId: UUID?,
    val identityKind: IdentityKind,
    val responsible: ResponsibleView?,
    val identityAttributes: Map<String, TypedValue>,
)

/** Bericht einer Kampagne (SPEC-312 Nr. 6): der Kopf in jeder Seite gleich, die Positionen seitenweise. */
data class CampaignReport(
    val campaignId: UUID,
    val state: CampaignState,
    val autoRevokeBlocked: AutoRevokeBlock?,
    val items: IamPage<CampaignReportItem>,
)

/** Eine Position der Vorschau des Starts (SPEC-312 Nr. 7). */
data class StartPreviewItem(
    val assignmentId: UUID,
    val identityId: UUID,
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
)

/**
 * Vorschau des Starts einer Kampagne mit `autoRevoke` (SPEC-312 Nr. 7): [restrictedToReadable] ist wahr, wenn eine
 * Position des Umfangs nicht gezeigt wird; [reviewerMissing] steht allein, wenn es falsch ist; [previewDigest] gilt
 * dem ganzen Umfang (Nr. 7 g)).
 */
data class CampaignStartPreview(
    val campaignId: UUID,
    val version: Long,
    val autoRevokeBlocked: AutoRevokeBlock?,
    val items: List<StartPreviewItem>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
    val reviewerMissing: Boolean?,
    val previewDigest: String,
)

/**
 * Driving Port der Rezertifizierung (SPEC-314 Nr. 1; Umsetzung `open-iam-governance`). Schreibende Aufrufe tragen
 * `commandId`. Eine Abweisung wirft `BlfException`. Kein Port schreibt nach der Anlage `roleIds`, `offerIds`,
 * `identityIds`, `reviewers`, `deadline` oder `autoRevoke` (SPEC-312 Nr. 7).
 *
 * Grenze: `start`, `previewStart`, `decideStart`, `withdrawStart` (SPEC-312 Nr. 7) und `decide` (SPEC-312 Nr. 3)
 * stehen mit Parametern. Anlegen, Lesen der Kampagne und Bericht stehen als Prosa (SPEC-312 Nr. 2 und Nr. 6) und als
 * Zeile der Schnittstelle (SPEC-331), ohne Parameter und Ergebnis; das Ergebnis von `start`, `decideStart`,
 * `withdrawStart` und `decide` nennt keine Stelle, die Form des Berichts auch nicht. Der Block führt
 * keinen Sicherheitskontext; er steht als erster Parameter.
 */
interface RecertificationPort {
    /** `recertification.manage`; legt die Kampagne in `DRAFT` an (SPEC-312 Nr. 2). */
    fun create(context: SecurityContext, definition: CampaignDefinition, commandId: String): CampaignView

    /** `recertification.manage`; bei `autoRevoke` legt der Aufruf den Start vor (SPEC-312 Nr. 2 b), Nr. 7). */
    fun start(context: SecurityContext, campaignId: UUID, expectedVersion: Long, commandId: String): CampaignView

    /** `recertification.approve`; ändert nichts und ist keine entscheidende Handlung (SPEC-312 Nr. 7 g)). */
    fun previewStart(context: SecurityContext, campaignId: UUID, cursor: String?, limit: Int?): CampaignStartPreview

    /**
     * `recertification.approve`, entscheidende Handlung (SPEC-312 Nr. 7 b)); `APPROVE` trägt [previewDigest],
     * `REJECT` liest ihn nicht.
     */
    fun decideStart(
        context: SecurityContext,
        campaignId: UUID,
        decision: ApprovalDecision,
        previewDigest: String?,
        expectedVersion: Long,
        commandId: String,
    ): CampaignView

    /** `recertification.manage`; in `PENDING` und nur der Principal in `startedBy` (SPEC-312 Nr. 7). */
    fun withdrawStart(
        context: SecurityContext,
        campaignId: UUID,
        expectedVersion: Long,
        commandId: String,
    ): CampaignView

    /**
     * Entscheidet die Position [assignmentId], eine entscheidende Handlung (SPEC-312 Nr. 3);
     * [representedIdentityId] nennt die vertretene Person bei einer Entscheidung in Vertretung (SPEC-412 Nr. 6).
     */
    fun decide(
        context: SecurityContext,
        campaignId: UUID,
        assignmentId: UUID,
        decision: RecertificationDecision,
        representedIdentityId: UUID?,
        expectedVersion: Long,
        commandId: String,
    ): CampaignItem

    /** Die Kampagne ohne Positionen und Bericht (SPEC-312 Nr. 6). */
    fun campaign(context: SecurityContext, campaignId: UUID): CampaignView

    /** Kampagne und Bericht lesen Prüfende mit `recertification.decide`, andere nach SPEC-312 Nr. 6. */
    fun report(context: SecurityContext, campaignId: UUID, cursor: String?, limit: Int?): CampaignReport
}
