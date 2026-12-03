package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Status einer Prozessinstanz, eine geschlossene Menge (SPEC-124). */
enum class ProcessStatus { RUNNING, COMPLETED, FAILED, ABORTED }

/** Filter von [ProcessInstanceQueryPort.list]: Alle genannten Angaben gelten zugleich (SPEC-491 Nr. 3). */
data class ProcessInstanceFilter(
    val status: ProcessStatus? = null,
    val definitionId: String? = null,
    val correlationId: String? = null,
)

/**
 * Sicht auf eine Instanz (SPEC-491): weder `causes` noch Ergebnisse von Regeln, vorgemerkte Ereignisse oder Werte;
 * `subjectId` steht nur, wenn der Principal das Objekt lesen darf.
 */
data class ProcessInstanceView(
    val instanceId: UUID,
    val packageId: String,
    val definitionId: String,
    val definitionVersion: String,
    val status: ProcessStatus,
    val currentStep: String,
    val correlationId: String,
    val subjectId: UUID?,
    val stepAttempts: Int,
    val nextRunAt: Instant?,
    val waitUntil: Instant?,
)

data class ProcessInstancePage(val items: List<ProcessInstanceView>, val nextCursor: String?)

/**
 * Driving Port zum Lesen der Prozessinstanzen (SPEC-491); Umsetzung `blf-process`. Berechtigung `process.read`,
 * Deny-by-default, allein im Mandanten des Sicherheitskontexts; eine unbekannte und eine fremde Kennung sind
 * `ACCESS_DENIED`. `list` ändert nichts und ist nicht auditiert.
 */
interface ProcessInstanceQueryPort {
    fun get(context: SecurityContext, instanceId: UUID): ProcessInstanceView

    /** Aufsteigend nach `instanceId`, höchstens `limit` (SPEC-491 Nr. 3). */
    fun list(
        context: SecurityContext,
        filter: ProcessInstanceFilter,
        cursor: String? = null,
        limit: Int? = null,
    ): ProcessInstancePage
}
