package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Die Übergänge, die der Port als Befehl führt (SPEC-224 Nr. 3); die zeitgesteuerten `*_DUE` fehlen hier. */
object LifecycleTransitions {
    const val DEACTIVATE = "DEACTIVATE"
    const val CHANGE_REASON = "CHANGE_REASON"
    const val SET_RETURN_DATE = "SET_RETURN_DATE"
    const val SET_ENTRY_DATE = "SET_ENTRY_DATE"
    const val SET_EXIT_DATE = "SET_EXIT_DATE"
    const val SET_REJOIN_DATE = "SET_REJOIN_DATE"
    const val REACTIVATE = "REACTIVATE"
}

/**
 * Befehl an den Lebenszyklus einer Identität (SPEC-224 Nr. 5, SPEC-228 Anm. 1). [transition] und [reason] sind
 * Zeichenketten: Ein Befehl außerhalb von [LifecycleTransitions] ist `LIFECYCLE_TRANSITION_INVALID`, ein fehlender oder
 * unbekannter Grund `LIFECYCLE_REASON_INVALID`; beides weist die Umsetzung ab (SPEC-224 Nr. 3 und Nr. 4). [reason] steht
 * bei `DEACTIVATE` und `CHANGE_REASON`, [returnDate] bei `DEACTIVATE` und `SET_RETURN_DATE`, [date] bei den
 * Datumsbefehlen; fehlt [date], wird das Datum entfernt (SPEC-339 Nr. 3).
 */
data class LifecycleCommand(
    val transition: String,
    val commandId: String,
    val expectedVersion: Long,
    val reason: String? = null,
    val returnDate: LocalDate? = null,
    val date: LocalDate? = null,
)

/** Lesesicht des Lebenszyklus (SPEC-228 Anm. 1); `exitDue` ist keine gespeicherte Angabe (SPEC-339 Nr. 3 a)). */
data class IdentityLifecycleView(
    val kind: IdentityKind,
    val state: DirectoryState,
    val reason: DirectoryReason?,
    val returnDate: LocalDate?,
    val entryDate: LocalDate?,
    val exitDate: LocalDate?,
    val rejoinDate: LocalDate?,
    val exitDue: Boolean,
    val since: Instant,
    val deletionDueAt: Instant?,
    val version: Long,
)

/**
 * Driving Port des Lebenszyklus einer Identität (SPEC-224; Umsetzung `open-iam-identity`). [execute] liefert die Sicht
 * nach dem Übergang; eine Wiederholung mit derselben `commandId` liefert die des ersten Aufrufs. Eine Abweisung wirft
 * `BlfException`.
 */
interface IdentityLifecyclePort {
    fun execute(context: SecurityContext, identityId: UUID, command: LifecycleCommand): IdentityLifecycleView

    fun get(context: SecurityContext, identityId: UUID): IdentityLifecycleView
}
