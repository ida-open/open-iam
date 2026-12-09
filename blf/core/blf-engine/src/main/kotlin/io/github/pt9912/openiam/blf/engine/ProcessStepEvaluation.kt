package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStore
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
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/**
 * Umsetzung von `StepEvaluation` (SPEC-457 Nr. 1) über die geladenen Stände: Sie liest den gebundenen Stand (fehlt er,
 * `RULE_SNAPSHOT_UNAVAILABLE`; ein anderer Digest `RULE_PACKAGE_INTEGRITY_FAILED`) und das auslösende Objekt im Stand
 * beim Schritt, ohne Sperre (SPEC-462 Nr. 2 c)); fehlt es, ist das `EVALUATION_ERROR`. `EVALUATE_RULE` trifft zu, wenn
 * `when` wahr ist (SPEC-461 Nr. 4), und vergibt eine neue `decisionId`. Ein unbestimmtes Ergebnis meldet
 * `EVALUATION_BASIS_DORMANT` (SPEC-340 Nr. 7 a)). Bei `APPLY_COMMAND` fehlt kein Feld, sonst
 * `EVALUATION_ERROR` (SPEC-462 Nr. 4). Sie schreibt nichts und wertet `correlationId` nicht aus.
 */
class ProcessStepEvaluation(
    private val stands: RuleStands,
    private val objects: ObjectStore,
    private val ids: () -> UUID = UUID::randomUUID,
) : StepEvaluation {
    override fun evaluate(
        tx: Transaction,
        tenantId: TenantId,
        step: StepRef,
        subjectId: UUID?,
        results: Map<String, Boolean>,
        correlationId: String,
    ): StepInputs {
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
        val subject = subjectId?.let { objects.find(tx, tenantId, definition.trigger.typeId, it, forUpdate = false) }
            ?: throw BlfException(
                ErrorCode.EVALUATION_ERROR,
                "${step.definitionId}/${step.stepId}: auslösendes Objekt fehlt",
            )
        val uuidAttributes = stands.uuidAttributes(subject.typeId)
        return when (val current = definition.step(step.stepId)) {
            is Step.EvaluateRule -> {
                val rule = stand.rules.single { it.ruleId == current.ruleId }
                check(rule.effect is Effect.Decide) { "EVALUATE_RULE ohne Regel DECIDE" }
                val result = rule.condition?.let {
                    Evaluator.evaluate(it, subject, emptyMap(), uuidAttributes)
                }
                if (result == UndeterminedValue) throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
                StepInputs(result == TypedValue.Bool(true), ids(), emptyMap())
            }
            is Step.ApplyCommand -> StepInputs(
                matched = null,
                decisionId = null,
                values = current.fields.mapValues { (name, expr) ->
                    (Evaluator.evaluate(expr, subject, emptyMap(), uuidAttributes) as? TypedValue)
                        ?: throw BlfException(
                            ErrorCode.EVALUATION_ERROR,
                            "${step.definitionId}/${step.stepId}: Feld $name fehlt",
                        )
                },
            )
            is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer ->
                error("Der Schritt benötigt keine Auswertung (SPEC-457 Nr. 1)")
        }
    }
}
