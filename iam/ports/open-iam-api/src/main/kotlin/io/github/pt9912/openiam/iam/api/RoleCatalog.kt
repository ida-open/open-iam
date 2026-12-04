package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/**
 * Vollständige Definition einer Rolle (SPEC-308 Nr. 1) mit den Erweiterungsattributen `x_` in [extensions]; sie steht
 * in `RoleView` und in `proposed` des Vorschlags (SPEC-314 Nr. 8 c)). Der Typ prüft keinen Wert: Einen Verstoß
 * weist die Umsetzung ab.
 */
data class RoleDefinition(
    val name: String,
    val description: String,
    val permissions: List<String>,
    val owners: List<Actor>,
    val approvalRequired: Boolean,
    val approvalStages: List<ApprovalStage>,
    val identityKinds: List<IdentityKind>,
    val maxAssignmentDays: Int?,
    val extensions: Map<String, TypedValue>,
)

/**
 * Definition im Vorschlag (SPEC-314 Nr. 8 c)): [approvalRequired], [approvalStages] und [identityKinds] sind nullbar.
 * Ein nicht genanntes Feld ist bei `CREATE` die Voreinstellung nach SPEC-308 Nr. 1, bei `UPDATE` ein Verstoß gegen die
 * Definition, den die Umsetzung abweist.
 */
data class RoleDefinitionInput(
    val name: String,
    val description: String,
    val permissions: List<String>,
    val owners: List<Actor>,
    val approvalRequired: Boolean?,
    val approvalStages: List<ApprovalStage>?,
    val identityKinds: List<IdentityKind>?,
    val maxAssignmentDays: Int?,
    val extensions: Map<String, TypedValue>,
)

/** Eine Rolle mit der `version` ihres Objekts. */
data class RoleView(val roleId: UUID, val definition: RoleDefinition, val version: Long)

/**
 * Änderungsvorschlag einer Rolle (SPEC-308 Nr. 2) ohne `tenantId`; [proposed] fehlt bei `DELETE`, [baseVersion] bei
 * `CREATE`.
 */
data class RoleChangeView(
    val changeId: UUID,
    val roleId: UUID,
    val kind: ChangeKind,
    val baseVersion: Long?,
    val proposed: RoleDefinition?,
    val requestedBy: ActorRecord,
    val requestedAt: Instant,
    val state: CatalogChangeState,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val version: Long,
)

/**
 * Driving Port des Rollenkatalogs (SPEC-314 Nr. 1 und Nr. 8; Umsetzung `open-iam-access`): Vorschlag, Freigabe,
 * Rücknahme und Lesen (SPEC-308 Nr. 2, Nr. 3 und Nr. 7). Schreibende Aufrufe tragen `commandId` und liefern bei
 * Wiederholung das erste Ergebnis. Eine Abweisung wirft `BlfException`.
 */
interface RoleCatalogPort {
    /**
     * `role.change.propose`. [roleId] fehlt bei `CREATE`, die Kennung vergibt der Vorschlag (SPEC-308 Nr. 2 b)).
     * [expectedVersion] ist die `version` der Rolle bei `UPDATE` und `DELETE`.
     */
    fun propose(
        context: SecurityContext,
        roleId: UUID?,
        kind: ChangeKind,
        proposed: RoleDefinitionInput?,
        expectedVersion: Long?,
        commandId: String,
    ): RoleChangeView

    /** `role.change.approve`, entscheidende Handlung (SPEC-308 Nr. 3); [expectedVersion] ist die des Vorschlags. */
    fun decide(
        context: SecurityContext,
        changeId: UUID,
        decision: ApprovalDecision,
        expectedVersion: Long,
        commandId: String,
    ): RoleChangeView

    /** Nur `requestedBy` nimmt einen Vorschlag in `PENDING` zurück (SPEC-308 Nr. 2). */
    fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String): RoleChangeView

    fun change(context: SecurityContext, changeId: UUID): RoleChangeView

    /** `role.read` oder die Leseberechtigung des Objekts (SPEC-308 Nr. 7). */
    fun get(context: SecurityContext, roleId: UUID): RoleView

    /** Die Rollen, aufsteigend nach `roleId`, seitenweise (SPEC-314 Nr. 8 e)). */
    fun list(context: SecurityContext, cursor: String?, limit: Int?): IamPage<RoleView>
}
