package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/** Zustand eines Laufs der Bestandsaufnahme, geschlossene Menge (SPEC-363 Nr. 1). */
enum class InventoryRunState { RUNNING, COMPLETED, FAILED }

/** Einstufung eines Kontos, geschlossene Menge (SPEC-363 Nr. 7). */
enum class InventoryClassification { MANAGED, TECHNICAL, EXEMPT, ORPHANED, AMBIGUOUS, NOT_ASSIGNABLE, ASSIGNABLE }

/** Lesesicht eines Laufs (SPEC-363 Nr. 1) ohne `tenantId`; [failureReason] steht bei `FAILED`. */
data class InventoryRunView(
    val runId: UUID,
    val targetId: String,
    val mappingVersion: Long,
    val state: InventoryRunState,
    val requestedBy: ActorRecord,
    val startedAt: Instant,
    val endedAt: Instant?,
    val failureReason: String?,
    val causes: CauseSet,
    val version: Long,
)

/** Ein Feld des Kontos im Bericht; [value] fehlt, wo [masked] wahr ist (SPEC-363 Nr. 8). */
data class InventoryAttribute(val name: String, val value: TypedValue?, val masked: Boolean)

/** Ein Eintrag des Berichts (SPEC-363 Nr. 1): ein Konto des Ziels, seine Einstufung und die getroffenen Identitäten. */
data class InventoryEntryView(
    val entryNo: Long,
    val externalId: String,
    val name: String?,
    val classification: InventoryClassification,
    val identityIds: List<UUID>,
    val memberships: List<TargetGrant>,
    val attributes: List<InventoryAttribute>,
    val exemptionId: UUID?,
    val serviceAccount: Boolean,
    val administrativeRights: Boolean,
)

/**
 * Der jüngste Bericht eines Ziels (SPEC-363 Nr. 8): [runId] nennt den Lauf, aus dem er stammt.
 *
 * Grenze: Die Spezifikation nennt den Ergebnistyp von `report` nicht; der Bericht trägt die `runId` des
 * gelesenen Laufs, weil das Lesen mit ihr erfasst wird (SPEC-366 Nr. 3).
 */
data class InventoryReport(val runId: UUID, val entries: IamPage<InventoryEntryView>)

/** Ein Konto und die Identität, der es zugeordnet werden soll (SPEC-364 Nr. 1). */
data class AssignmentEntry(val externalId: String, val identityId: UUID)

/**
 * Eine Änderung, die die Erstübernahme und der Sollzustand am Konto bewirken (SPEC-364 Nr. 3); [hidden] ist wahr, wo
 * der Wert aus einem Attribut stammt, das der Principal nicht lesen darf, dann fehlen [old] und [new].
 *
 * Grenze: SPEC-364 Nr. 3 nennt den Typ von `old` und `new` nicht. `Difference` (SPEC-450 Nr. 5) führt Listen und keine
 * Angabe `hidden`; dieser Typ führt je einen Wert wie `HeldValue` (SPEC-360 Nr. 6 a)) und bildet ein mehrwertiges
 * Feld nicht ab.
 */
data class AssignmentChange(
    val kind: DifferenceKind,
    val name: String,
    val old: TypedValue?,
    val new: TypedValue?,
    val hidden: Boolean,
)

/** Vorschau je Eintrag (SPEC-364 Nr. 3). */
data class AssignmentPreviewEntry(val externalId: String, val identityId: UUID, val changes: List<AssignmentChange>)

/** Ergebnis der Vorschau: [previewDigest] ist SHA-256 über den gelesenen Stand (SPEC-364 Nr. 3). */
data class AssignmentPreview(val entries: List<AssignmentPreviewEntry>, val previewDigest: String)

/**
 * Lesesicht einer Ausnehmung (SPEC-364 Nr. 1) ohne `tenantId`, Schlüssel und Suchwerte; [justification] und
 * [externalId] entfallen mit dem Ende der Ausnehmung.
 *
 * Grenze: Die Spezifikation nennt den Ergebnistyp von `exemptions` nicht; der Typ führt die Felder des
 * Datensatzes ohne `keyId`, `accountMac` und `matchMac`. Einen Zustand „beendet“ (SPEC-364 Nr. 6) führt der Datensatz
 * nicht, der Typ also keinen.
 */
data class AccountExemptionView(
    val exemptionId: UUID,
    val targetId: String,
    val externalId: String?,
    val justification: String?,
    val until: Instant?,
    val exemptedBy: ActorRecord,
    val causes: CauseSet,
    val version: Long,
)

/**
 * Driving Port der Bestandsaufnahme der Zielsysteme und der Zuordnung ihrer Konten (SPEC-366 Nr. 1, SPEC-363,
 * SPEC-364; Umsetzung `open-iam-provisioning`). Schreibende Aufrufe tragen `commandId` und liefern bei Wiederholung
 * das erste Ergebnis ohne zweite Wirkung. Eine Abweisung wirft `BlfException`.
 *
 * Grenze: Der Block in SPEC-364 Nr. 1 führt keinen Sicherheitskontext; jeder Port trägt den Mandantenkontext
 * (SPEC-366 Nr. 6), der Kontext steht als erster Parameter. `request`, `report` und `exemptions`
 * stehen in Prosa ohne Ergebnistyp, `assign`, `exempt` und `liftExemption` im Block ohne Ergebnis.
 */
interface InventoryPort {
    /** `inventory.run`; legt den Lauf in `RUNNING` an (SPEC-363 Nr. 2). */
    fun request(context: SecurityContext, targetId: String, commandId: String): InventoryRunView

    /** `inventory.read`; das Lesen wird erfasst (SPEC-363 Nr. 8). */
    fun report(context: SecurityContext, targetId: String, cursor: String?, limit: Int?): InventoryReport

    /** `inventory.assign`; ohne Wirkung (SPEC-364 Nr. 3). */
    fun previewAssignment(context: SecurityContext, targetId: String, entries: List<AssignmentEntry>): AssignmentPreview

    /** `inventory.assign`, entscheidende Handlung; [previewDigest] stammt aus der Vorschau (SPEC-364 Nr. 4). */
    fun assign(
        context: SecurityContext,
        targetId: String,
        entries: List<AssignmentEntry>,
        previewDigest: String,
        commandId: String,
    )

    /** `inventory.exempt`, entscheidende Handlung; [until] ist optional (SPEC-364 Nr. 5). */
    fun exempt(
        context: SecurityContext,
        targetId: String,
        externalId: String,
        justification: String,
        until: Instant?,
        commandId: String,
    )

    /** `inventory.exemption.lift`; keine entscheidende Handlung (SPEC-364 Nr. 6). */
    fun liftExemption(context: SecurityContext, exemptionId: UUID, expectedVersion: Long, commandId: String)

    /** Die Ausnehmungen des Ziels; `inventory.read` (SPEC-366 Nr. 2). */
    fun exemptions(
        context: SecurityContext,
        targetId: String,
        cursor: String?,
        limit: Int?,
    ): IamPage<AccountExemptionView>
}
