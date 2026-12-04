package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Alle genannten Angaben gelten zugleich (SPEC-489 Nr. 2). */
data class RecalculationJobFilter(val status: RecalculationStatus? = null, val objectId: UUID? = null)

/** Sicht auf einen Auftrag: weder Ursachen noch `causes` noch Werte (SPEC-489 Nr. 2). */
data class RecalculationJobView(
    val jobId: UUID,
    val objectId: UUID,
    val ruleVersion: RuleVersion,
    val status: RecalculationStatus,
    val attempts: Int,
    val nextRunAt: Instant? = null,
)

/** [restrictedToReadable] ist wahr, wenn ein nicht erlaubter Auftrag fehlt (SPEC-489 Nr. 2). */
data class RecalculationJobPage(
    val items: List<RecalculationJobView>,
    val nextCursor: String?,
    val restrictedToReadable: Boolean,
)

/**
 * Driving Port der Neuberechnungsaufträge (SPEC-489; Umsetzung `blf-engine`). Jeder Aufruf wirkt allein im Mandanten
 * des Sicherheitskontexts und verlangt je Auftrag `recalculation.resume` und `object.read` am Objekt des Auftrags.
 * Eine Abweisung wirft [BlfException]; `resume` und `discard` prüfen in der Reihenfolge Berechtigung, Zustand.
 *
 * Ohne `status` führt `list` die Aufträge jedes Zustands, auch `COMPLETED` und `DISCARDED` (SPEC-489 Nr. 2); Fixture,
 * Szenarien und Double dieses Ports nennen `DISCARDED` als Namen und lassen den Zustand in `list` weg (Träger
 * `slice-173`).
 */
interface RecalculationJobPort {
    fun list(
        context: SecurityContext,
        filter: RecalculationJobFilter,
        cursor: String?,
        limit: Int?,
    ): RecalculationJobPage

    fun resume(context: SecurityContext, jobId: UUID, commandId: String)

    fun discard(context: SecurityContext, jobId: UUID, commandId: String)
}
