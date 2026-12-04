package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/**
 * Vollständige Definition eines Zugriffsangebots (SPEC-423 Nr. 1) mit den Erweiterungsattributen `x_` in [extensions]
 * (SPEC-314 Nr. 8 c)). Der Typ prüft keinen Wert: Einen Verstoß weist die Umsetzung ab. [responsibleRelationTypeId]
 * steht mit einer Stufe `OWNERS` und fehlt ohne sie (SPEC-423 Nr. 1 c)).
 */
data class AccessOfferDefinition(
    val name: String,
    val description: String,
    val relationTypeId: String,
    val approvalRequired: Boolean,
    val approvalStages: List<ApprovalStage>,
    val identityKinds: List<IdentityKind>,
    val maxAccessDays: Int?,
    val responsibleRelationTypeId: String?,
    val displayAttributeId: String?,
    val extensions: Map<String, TypedValue>,
)

/**
 * Definition im Vorschlag (SPEC-314 Nr. 8 c)): [approvalRequired], [approvalStages] und [identityKinds] sind nullbar.
 * Ein nicht genanntes Feld ist bei `CREATE` die Voreinstellung nach SPEC-423 Nr. 1, bei `UPDATE` ein Verstoß gegen die
 * Definition, den die Umsetzung abweist.
 */
data class AccessOfferDefinitionInput(
    val name: String,
    val description: String,
    val relationTypeId: String,
    val approvalRequired: Boolean?,
    val approvalStages: List<ApprovalStage>?,
    val identityKinds: List<IdentityKind>?,
    val maxAccessDays: Int?,
    val responsibleRelationTypeId: String?,
    val displayAttributeId: String?,
    val extensions: Map<String, TypedValue>,
)

/** Ein Zugriffsangebot mit der `version` seines Objekts. */
data class AccessOfferView(val offerId: UUID, val definition: AccessOfferDefinition, val version: Long)

/**
 * Änderungsvorschlag eines Zugriffsangebots (SPEC-423 Nr. 2) ohne `tenantId`; [proposed] fehlt bei `DELETE`,
 * [baseVersion] bei `CREATE`.
 */
data class AccessOfferChangeView(
    val changeId: UUID,
    val offerId: UUID,
    val kind: ChangeKind,
    val baseVersion: Long?,
    val proposed: AccessOfferDefinition?,
    val requestedBy: ActorRecord,
    val requestedAt: Instant,
    val state: CatalogChangeState,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val version: Long,
)

/**
 * Driving Port der Zugriffsangebote (SPEC-423 Nr. 2, SPEC-314 Nr. 8; Umsetzung `open-iam-access`). Schreibende Aufrufe
 * tragen `commandId` und liefern bei Wiederholung das erste Ergebnis. Eine Abweisung wirft `BlfException`.
 */
interface AccessOfferPort {
    /**
     * `access.offer.change.propose`. [offerId] fehlt bei `CREATE`; [expectedVersion] ist die `version` des Angebots bei
     * `UPDATE` und `DELETE`.
     */
    fun propose(
        context: SecurityContext,
        offerId: UUID?,
        kind: ChangeKind,
        proposed: AccessOfferDefinitionInput?,
        expectedVersion: Long?,
        commandId: String,
    ): AccessOfferChangeView

    /** `access.offer.change.approve`, entscheidende Handlung (SPEC-423 Nr. 3); [expectedVersion] gilt dem Vorschlag. */
    fun decide(
        context: SecurityContext,
        changeId: UUID,
        decision: ApprovalDecision,
        expectedVersion: Long,
        commandId: String,
    ): AccessOfferChangeView

    /** Nur `requestedBy` nimmt einen Vorschlag in `PENDING` zurück (SPEC-423 Nr. 2). */
    fun withdraw(
        context: SecurityContext,
        changeId: UUID,
        expectedVersion: Long,
        commandId: String,
    ): AccessOfferChangeView

    /** `access.offer.read` oder die Leseberechtigung des Objekts (SPEC-423 Nr. 5). */
    fun get(context: SecurityContext, offerId: UUID): AccessOfferView

    fun list(context: SecurityContext, cursor: String?, limit: Int?): IamPage<AccessOfferView>
}
