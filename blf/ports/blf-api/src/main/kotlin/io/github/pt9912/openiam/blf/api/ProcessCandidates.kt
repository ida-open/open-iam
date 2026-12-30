package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Auswertung einer Kandidatengrundlage (SPEC-457 Nr. 5); ergänzt [StepEvaluation], Umsetzung `blf-engine`, Aufrufer
 * `blf-process` in derselben Transaktion. Sie liest die direkten Attribute des auslösenden Objekts allein aus
 * [CandidateSubject.instance], prüft den Mandanten des Kandidaten gegen [tenantId] vor jedem Zugriff und schreibt weder
 * Zustand noch Audit (a), c)). Fehler und Grenzen gelten wie bei [StepEvaluation] (b)).
 */
fun interface ProcessCandidateEvaluation {
    fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): CandidateStepInputs
}

/** Fakultative tatsächliche Positionsbeobachtung derselben Kandidatenauswertung im Aufruf (SPEC-457 Nr. 5 d)). */
interface ObservedProcessCandidateEvaluation : ProcessCandidateEvaluation {
    fun evaluateObserved(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): ObservedCandidateStepInputs
}

/**
 * Reguläre Inputs und separat beobachtete technische Positionsbezüge desselben Auswertungsaufrufs.
 * Die Beobachtungslisten und die Feldzuordnung sind abgelöste, unveränderliche Snapshots (SPEC-457 Nr. 5 d)).
 */
class ObservedCandidateStepInputs(
    val inputs: CandidateStepInputs,
    ruleReads: List<CandidateRead>? = null,
    fieldReads: Map<String, List<CandidateRead>> = emptyMap(),
) {
    val ruleReads: List<CandidateRead>? = ruleReads?.let { java.util.List.copyOf(it) }
    val fieldReads: Map<String, List<CandidateRead>> = java.util.Map.copyOf(
        fieldReads.mapValues { (_, reads) -> java.util.List.copyOf(reads) },
    )
}

/**
 * Grundlage eines Kandidaten (SPEC-457 Nr. 5 a)): [instance] liefert die direkten Lesungen; eine Position ohne Eintrag
 * in [positionVersions] gilt mit [inputObjectVersion]. [evaluatedAttributes] nennt die Positionen aus erneuter
 * Auswertung auf O. N trägt die leere Menge.
 */
data class CandidateSubject(
    val instance: ObjectInstance,
    val inputObjectVersion: Long,
    val positionVersions: Map<String, Long> = emptyMap(),
    val evaluatedAttributes: Set<String>,
)

/**
 * Fachliches Ergebnis einer Kandidatenauswertung (SPEC-457 Nr. 5 b), c)): [result] in der Form von [StepInputs].
 * [ruleDependencies] steht bei `EVALUATE_RULE`, [fieldDependencies] je
 * ausgewertetem Befehlsfeld.
 */
data class CandidateStepInputs(
    val result: StepInputs,
    val ruleDependencies: CandidateDependencies? = null,
    val fieldDependencies: Map<String, CandidateDependencies> = emptyMap(),
)

/** Ausgewertete direkte Positionen und `result`-Bezüge einer Regel oder eines Felds (SPEC-457 Nr. 5 b)). */
data class CandidateDependencies(val reads: List<CandidateRead>, val resultSteps: List<String> = emptyList())

/** Eine gelesene Position mit der Version, aus der sie stammt (SPEC-457 Nr. 5). */
data class CandidateRead(val typeId: String, val objectId: UUID, val version: Long, val attributeId: String)

/**
 * Entscheidungsgrundlage eines Regelergebnisses der Kandidatenwahl (SPEC-456 Nr. 5 a)), ohne Attributwerte: bei O ist
 * [inputObjectVersion] die Ereignisversion, bei N die gesperrte; [lockedObjectVersion] ist bei beiden die gesperrte.
 */
data class ProcessDecisionBasis(
    val candidate: Candidate,
    val inputObjectVersion: Long,
    val ownOverlays: List<OwnOverlay>,
    val lockedObjectVersion: Long,
) {
    enum class Candidate { O, N }

    /** Überlagerte Positionen einer Eigenversion in Commit-Reihenfolge. */
    data class OwnOverlay(val version: Long, val attributeIds: List<String>)
}

/**
 * Ein vorbereiteter Befehl (SPEC-401 Nr. 3 b)): gebunden an die Transaktion seiner Vorbereitung und die geprüften
 * Eingaben; allein der Handler, der ihn vorbereitet hat, wendet ihn an. [outcome] ist das Ergebnis, das `apply`
 * liefert.
 */
interface PreparedProcessCommand {
    val outcome: CommandResult.Outcome

    /** Bei `REPLACE_RELATION` besteht die Beziehung zum bisherigen Ziel unter der Sperre (SPEC-401 Nr. 4 k)). */
    val previousRelationPresent: Boolean get() = false
}

/**
 * Ergänzender Handler einer Befehlsart unter der Standwahl (SPEC-401 Nr. 3 b), Nr. 4 d)). [prepare] führt die
 * fachlichen Prüfungen einschließlich der eigenen Vorteile mit den Urhebern des Kontexts aus und schreibt nichts; eine
 * Abweisung ist [CommandRejected]. [apply] schreibt die Wirkung des vorbereiteten Befehls oder liefert das vorbereitete
 * `NO_EFFECT` ohne Fachmutation.
 */
interface ProcessCandidateCommandHandler : ProcessCommandHandler {
    fun prepare(
        tx: Transaction,
        context: ProcessCommandContext,
        fields: Map<String, ObjectValue>,
        fieldProvenance: List<ProcessFieldProvenance>,
    ): PreparedProcessCommand

    fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult
}
