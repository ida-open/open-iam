package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Beitrag gelesener Stände zu den Urhebern (SPEC-457 Nr. 6): [KnownEmpty], wenn die Auswertung keinen Stand gelesen
 * hat, sonst [Causes] mit der Vereinigung ihrer Mengen.
 */
sealed interface StandReadContribution {
    data object KnownEmpty : StandReadContribution

    data class Causes(val causes: CauseSet) : StandReadContribution
}

/**
 * Lesungen eines Ausdrucks: [stands] aus den Trägern der gelesenen Stände, [resultSteps] die gelesenen früheren
 * Regelschritte, je Kennung einmal in der Reihenfolge ihres ersten Auftretens.
 */
class ExpressionReadCauses(val stands: StandReadContribution, resultSteps: List<String> = emptyList()) {
    val resultSteps: List<String> = java.util.List.copyOf(resultSteps)
}

/**
 * Urheber der Lesungen einer Auswertung (SPEC-457 Nr. 6). Bei `EVALUATE_RULE` steht [rule], [fields] ist leer, und
 * [subject] trägt die Menge von `$id` des auslösenden Objekts. Bei `APPLY_COMMAND` steht je Befehlsfeld genau ein
 * Eintrag in [fields], [rule] fehlt, und [subject] ist [StandReadContribution.KnownEmpty], wenn kein Feld das
 * auslösende Objekt liest. Die Form prüft der Aufrufer.
 */
class StepReadCauses(
    val subject: StandReadContribution,
    val rule: ExpressionReadCauses? = null,
    fields: Map<String, ExpressionReadCauses> = emptyMap(),
) {
    val fields: Map<String, ExpressionReadCauses> = java.util.Map.copyOf(fields)
}

/** Eingaben eines Schritts und die Urheber ihrer Lesungen aus demselben Aufruf. */
class StepInputsWithCauses(val result: StepInputs, val readCauses: StepReadCauses)

/**
 * [StepEvaluation] mit den Urhebern ihrer Lesungen (SPEC-457 Nr. 6): Sie wertet einmal aus und liest jede Menge danach
 * in derselben Transaktion aus dem neuesten Stand ihres Trägers (SPEC-402 Nr. 7 d)).
 */
interface StepCauseEvaluation : StepEvaluation {
    fun evaluateWithCauses(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subjectId: UUID?,
        results: Map<String, Boolean>,
        correlationId: String,
    ): StepInputsWithCauses
}

/**
 * Ergebnis einer Kandidatenauswertung mit den Urhebern ihrer Lesungen: genau eines von [result] und [observed];
 * [observed], wenn die Umsetzung [ObservedProcessCandidateEvaluation] ist. Die Form prüft der Aufrufer.
 */
class CandidateStepInputsWithCauses(
    val result: CandidateStepInputs?,
    val observed: ObservedCandidateStepInputs?,
    val readCauses: StepReadCauses,
)

/** [ProcessCandidateEvaluation] mit den Urhebern ihrer Lesungen, wie [StepCauseEvaluation] (SPEC-457 Nr. 6). */
interface ProcessCandidateCauseEvaluation : ProcessCandidateEvaluation {
    fun evaluateWithCauses(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): CandidateStepInputsWithCauses
}
