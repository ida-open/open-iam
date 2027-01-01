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
 * Lesungen eines `attr`-Knotens eines Befehlsfelds. [expressionPath] ist der Weg vom Feldausdruck zum Knoten (SPEC-124,
 * `originalState`). [reads] nennt bei einer direkten Lesung die Position des auslösenden Objekts, über Relationen je
 * erreichtem Weg die Position des Endobjekts, auch gleiche und auch ohne Wert, und ist ohne erreichtes Objekt leer.
 */
class CandidateNodeReads(val expressionPath: String, reads: List<CandidateRead>) {
    val reads: List<CandidateRead> = java.util.List.copyOf(reads)
}

/**
 * Ergebnis einer Kandidatenauswertung mit den Urhebern ihrer Lesungen: genau eines von [result] und [observed];
 * [observed], wenn die Umsetzung [ObservedProcessCandidateEvaluation] ist. [fieldNodes] nennt bei `APPLY_COMMAND` je
 * Feld die Lesungen jedes `attr`-Knotens in der Reihenfolge der Auswertung. Die Form prüft der Aufrufer.
 */
class CandidateStepInputsWithCauses @JvmOverloads constructor(
    val result: CandidateStepInputs?,
    val observed: ObservedCandidateStepInputs?,
    val readCauses: StepReadCauses,
    fieldNodes: Map<String, List<CandidateNodeReads>> = emptyMap(),
) {
    val fieldNodes: Map<String, List<CandidateNodeReads>> = java.util.Map.copyOf(
        fieldNodes.mapValues { (_, nodes) -> java.util.List.copyOf(nodes) },
    )
}

/**
 * Gespeicherte Eingaben eines Felds (SPEC-401 Nr. 4 a) (2)): [subject] trägt die direkt gelesenen Werte des auslösenden
 * Objekts, [paths] je Relationspfad die erreichten Objekte in ihrer damaligen Version, je Weg eines, und [results] die
 * gelesenen Regelresultate. [evaluatedAttributes] nennt die erneut ausgewerteten Positionen von [subject].
 */
class RecordedFieldInputs(
    val subject: ObjectInstance,
    paths: Map<List<String>, List<ObjectInstance>>,
    results: Map<String, Boolean>,
    evaluatedAttributes: Set<String>,
) {
    val evaluatedAttributes: Set<String> = java.util.Set.copyOf(evaluatedAttributes)
    val paths: Map<List<String>, List<ObjectInstance>> = java.util.Map.copyOf(paths)
    val results: Map<String, Boolean> = java.util.Map.copyOf(results)
}

/**
 * Der Schritt liest ein Attribut mit `UndeterminedValue` und hat deshalb kein Ergebnis (SPEC-401 Nr. 4 a) (7)). [code]
 * ist `EVALUATION_BASIS_DORMANT` bei `EVALUATE_RULE`, `EVALUATION_ERROR` bei einem Befehlsfeld außerhalb von
 * `properties` und `EVALUATION_BASIS_DORMANT`, wenn die Standwahl den unbestimmten Wert erst in einem Feld `properties`
 * eines ausgewerteten Befehls findet. [reads] nennt die gelesenen direkten Positionen der Regel bzw. aller Felder, wenn
 * die Auswertung eines Kandidaten scheiterte, sonst nichts. Jeder andere Fehler trägt diesen Typ nicht, auch nicht mit
 * demselben Code.
 */
class UndeterminedAttributeRead(
    code: ErrorCode, message: String = code.name, reads: List<CandidateRead> = emptyList(),
) : BlfException(code, message) {
    val reads: List<CandidateRead> = java.util.List.copyOf(reads)
}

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

    /**
     * Wert des Felds [field] von [step] allein aus [inputs], in der Form, in der `UPDATE_OBJECT` ihn speichert
     * (SPEC-401 Nr. 4 a) (2)), bei Pseudonymisierung als Klartext allein im Speicher des Schritts. Die Auswertung
     * liest weder Relationen noch Objekte. Ergibt das Feld so keinen Wert, fehlt
     * ein Pfad des Ausdrucks in den Eingaben oder gehört eines ihrer Objekte einem anderen Mandanten, ist das
     * `EVALUATION_ERROR`.
     */
    fun evaluateRecorded(
        tx: Transaction, tenantId: TenantId, step: StepRef, field: String, inputs: RecordedFieldInputs,
    ): ObjectValue

    /**
     * [attributeIds] und jedes weitere Attribut des Typs [typeId], das nach den aktiven Ständen des Mandanten in eines
     * von ihnen eingeht, unmittelbar oder über andere berechnete Attribute, auch anderer Typen (SPEC-457 Nr. 6 i)).
     * Attribute anderer Typen stehen nicht im Ergebnis. Der Aufruf liest in [tx] allein den Regelkatalog und wertet
     * nichts aus. Lädt ein aktiver Stand nicht, endet er mit `RULE_SNAPSHOT_UNAVAILABLE` oder
     * `RULE_PACKAGE_INTEGRITY_FAILED`, nie mit einer kleineren Menge.
     */
    fun calculationInputs(
        tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>,
    ): Set<String>
}

/**
 * Unterbricht die offene Position eines Kandidaten eine Regel oder einen Befehl, übernimmt der Abbruch die Urheber
 * aller Eingaben aus demselben Aufruf von [ProcessCandidateCauseEvaluation] (SPEC-401 Nr. 4 a) (5), SPEC-457 Nr. 6).
 */
fun interface OpenConditionReads {
    fun record(causes: StepReadCauses)
}
