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
 * Befehl an den Lebenszyklus einer Identität; die Felder folgen der Anfrage der Schnittstelle (SPEC-228 Anm. 1) und den
 * Übergängen (SPEC-224 Nr. 3). [transition] und [reason] sind Zeichenketten: Ein Befehl außerhalb von
 * [LifecycleTransitions] ist `LIFECYCLE_TRANSITION_INVALID`, ein fehlender oder unbekannter Grund
 * `LIFECYCLE_REASON_INVALID`; beides weist die Umsetzung ab (SPEC-224 Nr. 3 und Nr. 4). [reason] steht bei
 * `DEACTIVATE` und `CHANGE_REASON`, [returnDate] bei `DEACTIVATE` und `SET_RETURN_DATE`, [date] bei den Datumsbefehlen;
 * fehlt [date], wird das Datum entfernt (SPEC-339 Nr. 3).
 *
 * Grenze: Die Spezifikation führt keinen Typ `LifecycleCommand`; SPEC-224 und SPEC-228 nennen die Befehle des Ports und
 * die Felder der REST-Anfrage, nicht die Signatur des Ports. Der Typ ist Bau-Setzung.
 */
data class LifecycleCommand(
    val transition: String,
    val commandId: String,
    val expectedVersion: Long,
    val reason: String? = null,
    val returnDate: LocalDate? = null,
    val date: LocalDate? = null,
)

/**
 * Lesesicht des Lebenszyklus mit den Feldern der `GET`-Antwort (SPEC-228 Anm. 1); `exitDue` ist keine gespeicherte
 * Angabe (SPEC-339 Nr. 3 a)).
 *
 * Grenze: Die Spezifikation führt keinen Typ `IdentityLifecycleView`; der Typ ist Bau-Setzung.
 */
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
 * Driving Port des Lebenszyklus einer Identität (SPEC-224 Nr. 3 und Nr. 5; Umsetzung `open-iam-identity`). [execute]
 * liefert die Sicht nach dem Übergang; eine Wiederholung mit derselben `commandId` liefert die des ersten Aufrufs. Eine
 * Abweisung wirft `BlfException`.
 *
 * Grenze: Die Spezifikation nennt „Befehle des Ports `IdentityLifecyclePort`“ (SPEC-224 Nr. 3), nicht die Operationen
 * [execute] und [get] und ihre Signaturen; beide sind Bau-Setzung nach der REST-Schnittstelle (SPEC-228).
 */
interface IdentityLifecyclePort {
    fun execute(context: SecurityContext, identityId: UUID, command: LifecycleCommand): IdentityLifecycleView

    fun get(context: SecurityContext, identityId: UUID): IdentityLifecycleView
}
