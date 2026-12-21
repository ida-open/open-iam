package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/**
 * Umsetzung von `StepEvaluation` (SPEC-457 Nr. 1) über die geladenen Stände: Sie liest den gebundenen Stand (fehlt er,
 * `RULE_SNAPSHOT_UNAVAILABLE`; ein anderer Digest `RULE_PACKAGE_INTEGRITY_FAILED`) und das auslösende Objekt im Stand
 * beim Schritt, ohne Sperre (SPEC-462 Nr. 2 c)); fehlt es, ist das `EVALUATION_ERROR`. `EVALUATE_RULE` trifft zu, wenn
 * `when` wahr ist (SPEC-461 Nr. 4), und vergibt eine neue `decisionId`. Ein unbestimmtes Ergebnis meldet
 * `EVALUATION_BASIS_DORMANT` (SPEC-340 Nr. 7 a)). Bei `APPLY_COMMAND` hat jedes Feld einen Wert, sonst
 * `EVALUATION_ERROR` (SPEC-462 Nr. 4). Ein Feld `properties.<attributeId>` trägt den Wert des Attributs in der Form nach
 * SPEC-001, auch unbestimmt oder pseudonymisiert; jedes andere Feld trägt ein `TypedValue`, ein unbestimmter oder
 * pseudonymisierter Wert ist dort `EVALUATION_ERROR` (SPEC-401 Nr. 1 e) (4), (5)). Sie schreibt nichts und wertet
 * `correlationId` nicht aus.
 *
 * Als `ProcessCandidateEvaluation` (SPEC-457 Nr. 5) wertet sie dieselben Schritte über das Objekt des Kandidaten aus,
 * ohne das gespeicherte Objekt zu lesen; ein Kandidat eines anderen Mandanten ist `EVALUATION_ERROR` vor dem ersten
 * Zugriff. Die Abhängigkeiten je Regel bzw. Feld stammen aus dem ausgewerteten fachlichen Wert und tragen die
 * tatsächlich gelesenen direkten Positionen mit ihren Versionen, bei einem Ausdruck ohne Lesepositionen leer.
 * Der fakultative [ObservedProcessCandidateEvaluation]-Aufruf liefert daneben die tatsächlichen Positionslesungen
 * derselben Auswertung als aufruflokale technische Beobachtung nach SPEC-457 Nr. 5 d).
 *
 * Grenze: Die direkte Auswertung wertet jedes Argument aus. `resultSteps` bleibt leer, solange `result` nicht
 * produktiv angebunden ist (slice-312).
 */
class ProcessStepEvaluation(
    private val stands: RuleStands,
    private val objects: ObjectStore,
    private val ids: () -> UUID = UUID::randomUUID,
) : StepEvaluation, ObservedProcessCandidateEvaluation {
    override fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subjectId: UUID?,
        results: Map<String, Boolean>,
        correlationId: String,
    ): StepInputs {
        val bound = bound(tx, tenantId, step)
        val subject = subjectId?.let {
            objects.find(tx, tenantId, bound.definition.trigger.typeId, it, forUpdate = false)
        } ?: throw BlfException(
            ErrorCode.EVALUATION_ERROR,
            "${step.definitionId}/${step.stepId}: auslösendes Objekt fehlt",
        )
        return inputs(bound, step, subject).result
    }

    override fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): CandidateStepInputs = candidateInputs(tx, tenantId, step, subject)

    override fun evaluateObserved(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subject: CandidateSubject,
        results: Map<String, Boolean>,
        correlationId: String,
    ): ObservedCandidateStepInputs {
        val observations = PositionObservations()
        val inputs = candidateInputs(tx, tenantId, step, subject, observations)
        return observations.snapshot(inputs, subject)
    }

    private fun candidateInputs(
        tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
        observations: PositionObservations? = null,
    ): CandidateStepInputs {
        if (subject.instance.tenantId != tenantId) {
            throw BlfException(
                ErrorCode.EVALUATION_ERROR, "${step.definitionId}/${step.stepId}: Mandant des Kandidaten",
            )
        }
        return inputs(bound(tx, tenantId, step), step, subject.instance, subject, observations)
    }

    private class Bound(val rules: List<Rule>, val definition: ProcessDefinition, val decimalChoices: Set<Expr>)

    private fun bound(tx: Transaction, tenantId: TenantId, step: StepRef): Bound {
        val stand = stands.of(tx, tenantId, RuleVersion(step.packageId, step.version))
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${step.packageId}: Stand fehlt")
        if (stand.stand.digest != step.digest) {
            throw RejectedRulePackageLoad(
                RejectedStand(step.packageId, step.version, step.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            )
        }
        val definition = stand.processes.firstOrNull { it.id == step.definitionId }
            ?: throw BlfException(
                ErrorCode.EVALUATION_ERROR,
                "${step.packageId}/${step.definitionId}: Definition fehlt",
            )
        return Bound(stand.rules, definition, stand.decimalChoices)
    }

    private fun inputs(
        bound: Bound,
        step: StepRef,
        subject: ObjectInstance,
        candidate: CandidateSubject? = null,
        observations: PositionObservations? = null,
    ): CandidateStepInputs {
        val uuidAttributes = stands.uuidAttributes(subject.typeId)
        fun evaluate(expr: Expr, field: String?): InputValue {
            if (candidate == null) {
                val value = Evaluator.evaluate(
                    expr, subject, emptyMap(), uuidAttributes, decimalChoices = bound.decimalChoices,
                )
                return InputValue(value, null)
            }
            val result = Evaluator.evaluateCandidate(
                expr, candidate, uuidAttributes, decimalChoices = bound.decimalChoices, observe = observations != null,
            )
            observations?.record(field, result.observedPositions)
            return InputValue(result.value, CandidateDependencies(result.reads))
        }
        return when (val current = bound.definition.step(step.stepId)) {
            is Step.EvaluateRule -> {
                val rule = bound.rules.single { it.ruleId == current.ruleId }
                check(rule.effect is Effect.Decide) { "EVALUATE_RULE ohne Regel DECIDE" }
                val result = rule.condition?.let { evaluate(it, null) }
                if (rule.condition == null) observations?.record(null, emptyList())
                if (result?.value == UndeterminedValue) throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
                CandidateStepInputs(
                    StepInputs(result?.value == TypedValue.Bool(true), ids(), emptyMap()),
                    ruleDependencies = result?.dependencies ?: candidate?.let { CandidateDependencies(emptyList()) },
                )
            }
            is Step.ApplyCommand -> {
                val fields = current.fields.mapValues { (name, expr) ->
                    val evaluated = evaluate(expr, name)
                    if (evaluated.value == null || !isFieldValue(name, evaluated.value)) {
                        throw BlfException(
                            ErrorCode.EVALUATION_ERROR,
                            "${step.definitionId}/${step.stepId}: Feld $name ohne Wert",
                        )
                    }
                    evaluated
                }
                CandidateStepInputs(
                    StepInputs(null, null, fields.mapValues { (_, field) -> checkNotNull(field.value) }),
                    fieldDependencies = if (candidate == null) emptyMap()
                    else fields.mapValues { (_, field) -> checkNotNull(field.dependencies) },
                )
            }
            is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer ->
                error("Der Schritt benötigt keine Auswertung (SPEC-457 Nr. 1)")
        }
    }

    private class InputValue(val value: ObjectValue?, val dependencies: CandidateDependencies?)
}

/** Aufruflokaler Sammler, dessen Snapshot nur die technischen Positionsbezüge des Kandidaten trägt. */
private class PositionObservations {
    private var rule: List<String>? = null
    private val fields = linkedMapOf<String, List<String>>()

    fun record(field: String?, positions: List<String>) {
        if (field == null) rule = positions else fields[field] = positions
    }

    fun snapshot(inputs: CandidateStepInputs, subject: CandidateSubject): ObservedCandidateStepInputs =
        ObservedCandidateStepInputs(
            inputs,
            rule?.map(subject::positionRead),
            fields.mapValues { (_, positions) -> positions.map(subject::positionRead) },
        )
}

/**
 * Ein Feld `properties.<attributeId>` trägt jeden Wert; jedes andere ein `TypedValue`, weder unbestimmt noch
 * pseudonymisiert (SPEC-401 Nr. 1 e) (5)).
 */
private fun isFieldValue(name: String, value: ObjectValue): Boolean =
    name.startsWith(ObjectProcessObjectCommands.PROPERTY_PREFIX) ||
        value is TypedValue && value != UndeterminedValue && value !is PseudonymizedValue
