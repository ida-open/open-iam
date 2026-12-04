package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Abbildung einer Spalte der Quelle auf ein Attribut; ein geführtes (`led`) bestimmt die Quelle (SPEC-356 Nr. 2). */
data class SourceColumn(val column: String, val attributeId: String, val led: Boolean)

/** Wie die Spalte der Einheit sie benennt (SPEC-356 Nr. 1). */
enum class SourceUnitBy { UNIT_ID, NAME }

data class SourceUnitMapping(val column: String, val by: SourceUnitBy)

data class SourceManagerMapping(val column: String, val attributeId: String)

/** Zeitplan der Läufe: alle [everyHours] Stunden ab [startAt] (SPEC-356 Nr. 3 e)). */
data class SourceSchedule(val everyHours: Int, val startAt: Instant)

/** Verhalten beim Verschwinden eines Datensatzes (SPEC-356 Nr. 1); ohne Angabe gilt `REPORT`. */
enum class SourceDisappearance { REPORT, LEAVE }

/**
 * Inhalt einer Konfiguration ohne `configVersion`, `authors`, `changedBy` und `checkedMatchAttributes`
 * (SPEC-356 Nr. 1 b)). Ein fehlender Wert einer Schwelle ist die Voreinstellung nach SPEC-369 bis SPEC-372 und
 * SPEC-381. Der Typ prüft keinen Wert: Ein Verstoß ist `SOURCE_CONFIGURATION_INVALID` und gehört der Umsetzung.
 */
data class SourceConfigurationContent(
    val bindingId: String,
    val columns: List<SourceColumn>,
    val correlationAttributeId: String,
    val entryDateColumn: String? = null,
    val exitDateColumn: String? = null,
    val unit: SourceUnitMapping? = null,
    val manager: SourceManagerMapping? = null,
    val onDisappearance: SourceDisappearance? = null,
    val lossPercent: Int? = null,
    val changePercent: Int? = null,
    val minimumCount: Int? = null,
    val windowHours: Int? = null,
    val holdPeriodHours: Int? = null,
    val schedule: SourceSchedule? = null,
)

enum class SourceState { ACTIVE, REMOVED }

/** Lesesicht der Quelle (SPEC-356 Nr. 1) ohne `tenantId`. */
data class SourceView(val sourceId: UUID, val state: SourceState, val effectiveVersion: Long?, val version: Long)

enum class SourceChangeState { PENDING, APPROVED, REJECTED, WITHDRAWN, LAPSED }

/** Ein Vorschlag mit Inhalt und dessen `contentDigest` (SPEC-356 Nr. 1 und Nr. 4). */
data class SourceChangeView(
    val changeId: UUID,
    val sourceId: UUID,
    val content: SourceConfigurationContent,
    val contentDigest: String,
    val proposedBy: ActorRecord,
    val state: SourceChangeState,
    val decidedBy: ActorRecord?,
    val version: Long,
)

enum class SourceRunKind { REQUESTED, SCHEDULED, PROBE }

enum class SourceRunState { RUNNING, HELD, APPLYING, APPLIED, PROBED, FAILED, EXPIRED, SUPERSEDED }

enum class SourceEndReason { HOLD_PERIOD, DATA_DELETED, SOURCE_REMOVED, RESTORE }

/** Grund, aus dem ein Lauf anhält (SPEC-360 Nr. 4), geschlossene Menge. */
enum class SourceHoldReasonCode { FIRST_RUN, EMPTY_SOURCE, LOSS_THRESHOLD, CHANGE_THRESHOLD }

/** Ein Anhaltegrund des Laufs mit Zahlen und Fenster (SPEC-359 Nr. 10). */
data class SourceHoldReason(
    val reason: SourceHoldReasonCode,
    val affected: Long,
    val base: Long,
    val percent: Int,
    val minimum: Int,
    val windowStart: Instant?,
)

/** Lesesicht eines Laufs (SPEC-359 Nr. 1) ohne `tenantId`, Digests, Basiswerte und `causes`. */
data class SourceRunView(
    val runId: UUID,
    val sourceId: UUID,
    val kind: SourceRunKind,
    val state: SourceRunState,
    val configVersion: Long,
    val requestedBy: ActorRecord?,
    val releasedBy: ActorRecord?,
    val startedAt: Instant,
    val runDate: LocalDate,
    val heldAt: Instant?,
    val dueAt: Instant?,
    val endedAt: Instant?,
    val holdReasons: List<SourceHoldReason>,
    val endReason: SourceEndReason?,
    val failureCode: ErrorCode?,
    val version: Long,
)

/** Ergebnis je Datensatz oder je Identität ohne Datensatz (SPEC-359 Nr. 6 und Nr. 10 a)), geschlossene Menge. */
enum class SourceReportResult { CREATED, CHANGED, UNCHANGED, REJECTED, MISSING, EXITED, EXIT_PENDING }

/** Grund einer Abweisung (SPEC-359 Nr. 6), geschlossene Menge. */
enum class SourceRejectReason {
    INVALID,
    CORRELATION_MISSING,
    DUPLICATE,
    AMBIGUOUS,
    BLOCKED,
    IDENTITY_KIND,
    OTHER_SOURCE,
    UNIT_REFERENCE,
    MANAGER_REFERENCE,
    CONFLICT,
}

/** Kennzeichen eines Eintrags (SPEC-359 Nr. 6), geschlossene Menge. */
enum class SourceReportFlag { LINKED, HELD_BACK, DATE_NOT_APPLIED, STILL_DELIVERED, EXIT_APPLIED }

/**
 * Eintrag des Berichts: Kennungen und Namen der Attribute, nie Werte (SPEC-359 Nr. 10). [reason] steht allein bei
 * `REJECTED`, [position] fehlt bei `MISSING`, `EXITED` und `EXIT_PENDING`, [blockId] steht bei `BLOCKED`.
 */
data class SourceReportEntry(
    val position: Long?,
    val identityId: UUID?,
    val result: SourceReportResult?,
    val reason: SourceRejectReason?,
    val blockId: UUID?,
    val names: List<String>,
    val flags: List<SourceReportFlag>,
)

/**
 * Bericht eines Laufs (SPEC-359 Nr. 10); die Seite trägt die Einträge, der Kopf steht in jeder Seite gleich. [counts]
 * führt die 22 Namen der Mengen `SourceReportResult`, `SourceRejectReason` und `SourceReportFlag` mit ihrer Zahl, auch
 * `0` (Nr. 10 b)).
 */
data class SourceReportView(
    val runId: UUID,
    val sourceId: UUID,
    val kind: SourceRunKind,
    val state: SourceRunState,
    val configVersion: Long,
    val startedAt: Instant,
    val endedAt: Instant?,
    val failureCode: ErrorCode?,
    val holdReasons: List<SourceHoldReason>,
    val windowHours: Int,
    val counts: Map<String, Long>,
    val entries: IamPage<SourceReportEntry>,
)

/**
 * Eine geplante Änderung eines gehaltenen Laufs (SPEC-360 Nr. 6 a)): [old] und [new] sind bei Einheit und Vorgesetzten
 * ein `TypedValue.Text` mit der Kennung, bei einem pseudonymisierten Attribut mit der Form, sonst der Wert.
 */
data class HeldValue(
    val position: Long,
    val identityId: UUID?,
    val name: String,
    val old: TypedValue?,
    val new: TypedValue?,
)

enum class SourceBlockKind { UNLINKED, DELETED }

/** Sperre oder Sperrvermerk (SPEC-362 Nr. 1 und Nr. 4 d)). */
data class SourceBlockView(
    val blockId: UUID,
    val kind: SourceBlockKind,
    val sourceId: UUID,
    val identityId: UUID,
    val createdAt: Instant,
)

/**
 * Teil von [SourcePort]: Konfiguration und Entfernen der Quelle (SPEC-356 Nr. 4 bis 6). Das Anlegen und jede Änderung
 * ist ein Vorschlag; [propose] ohne `sourceId` legt eine Quelle an (SPEC-356 Nr. 1 a)). [approve] und [reject] sind
 * entscheidende Handlungen und tragen den `contentDigest` des vorgelegten Inhalts.
 *
 * Grenze: Die wirksame Konfiguration einer Quelle ist über keine Operation lesbar; `change` liefert Vorschläge,
 * `sources` die `effectiveVersion`. Ob eine Operation sie liefern soll, entscheidet der Operator.
 */
interface SourcePortConfiguration {
    fun propose(
        context: SecurityContext,
        commandId: String,
        sourceId: UUID?,
        content: SourceConfigurationContent,
    ): SourceChangeView

    fun change(context: SecurityContext, changeId: UUID): SourceChangeView

    fun approve(
        context: SecurityContext,
        changeId: UUID,
        contentDigest: String,
        expectedVersion: Long,
        commandId: String,
    ): SourceChangeView

    fun reject(
        context: SecurityContext,
        changeId: UUID,
        contentDigest: String,
        expectedVersion: Long,
        commandId: String,
    ): SourceChangeView

    fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String): SourceChangeView

    fun remove(context: SecurityContext, sourceId: UUID, expectedVersion: Long, commandId: String): SourceView

    /** Die Quellen, aufsteigend nach `sourceId` (`source.report.read`, SPEC-366 Nr. 10 c)). */
    fun sources(context: SecurityContext, cursor: String?, limit: Int?): IamPage<SourceView>
}

/**
 * Teil von [SourcePort]: Läufe, Bericht und Freigabe (SPEC-359 Nr. 2 und Nr. 10, SPEC-360 Nr. 7). Ein Lauf ist
 * asynchron: [requestRun] und [probe] liefern ihn in `RUNNING`.
 */
interface SourcePortRuns {
    fun requestRun(context: SecurityContext, sourceId: UUID, commandId: String): SourceRunView

    fun probe(context: SecurityContext, sourceId: UUID, commandId: String): SourceRunView

    /** Die Läufe, jüngster zuerst, dann nach `runId` (`source.report.read`, SPEC-366 Nr. 10 c)). */
    fun runs(context: SecurityContext, sourceId: UUID, cursor: String?, limit: Int?): IamPage<SourceRunView>

    fun report(context: SecurityContext, runId: UUID, cursor: String?, limit: Int?): SourceReportView

    /** Verlangt `source.release`; ein Lauf, der nicht `HELD` ist, ist `SOURCE_RUN_STATE_INVALID` (SPEC-360 Nr. 6). */
    fun heldValues(context: SecurityContext, runId: UUID, cursor: String?, limit: Int?): IamPage<HeldValue>

    /** Eine entscheidende Handlung (SPEC-348 Nr. 1). */
    fun release(context: SecurityContext, runId: UUID, expectedVersion: Long, commandId: String): SourceRunView
}

/** Teil von [SourcePort]: Verknüpfungen, Sperren und Sperrvermerke (SPEC-362 Nr. 4). */
interface SourcePortLinks {
    /** Entfernt die Verknüpfung und schreibt eine Sperre mit `blockId` gleich `linkId`. */
    fun unlink(
        context: SecurityContext,
        sourceId: UUID,
        identityId: UUID,
        expectedVersion: Long,
        commandId: String,
    ): SourceBlockView

    fun liftBlock(context: SecurityContext, blockId: UUID, commandId: String)

    fun blocks(context: SecurityContext, cursor: String?, limit: Int?): IamPage<SourceBlockView>
}

/**
 * Driving Port der führenden Quellen (SPEC-366 Nr. 1; Umsetzung `open-iam-identity`): die Vereinigung seiner Teile.
 * Schreibende Aufrufe tragen `commandId` und liefern bei Wiederholung das erste Ergebnis ohne zweite Wirkung. Eine
 * Abweisung wirft `BlfException`.
 */
interface SourcePort : SourcePortConfiguration, SourcePortRuns, SourcePortLinks
