package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.api.RejectedStand

/**
 * Was ein gescheiterter Durchlauf über seine Quelle nennt. Code und Ereignis hat allein eine [StepSourceFailure] oder
 * eine [CalculationInputsUnavailable].
 */
internal class StepFailure(failure: RuntimeException) {
    private val unanswered = failure as? CalculationInputsUnavailable
    private val source = unanswered?.failure ?: (failure as? StepSourceFailure)?.failure
    private val rejection = source as? CommandRejected
    private val code: String? =
        if (source is RejectedModelLoad) ErrorCode.POLICY_UNAVAILABLE.name
        else (source as? BlfException)?.code?.name ?: rejection?.reasonCode

    /** Das Ereignis, das die Abweisung des Befehls mitführt. */
    val event get() = rejection?.event

    /** Eigener Vorteil von O neben dem maßgeblichen Fehler von N (SPEC-401 Nr. 4 k) (6)). */
    val additionalRejection = (failure as? StepSourceFailure)?.additionalRejection

    /** Die Ladeabweisung eines Regelpakets. */
    val ruleLoad: Boolean get() = source is RejectedRulePackageLoad

    /** Stand und Code einer Ladeabweisung von Regelpaket oder Modell. */
    val rejectedLoad: Pair<RejectedStand, ErrorCode>? = when (source) {
        is RejectedRulePackageLoad -> source.rejectedStand to source.code
        is RejectedModelLoad -> source.stand to source.code
        else -> null
    }

    /** Der Code, wenn der Durchlauf nicht als Versuch zählt (SPEC-382 Nr. 7, SPEC-124, SPEC-457 Nr. 6 i) (2)). */
    val deferral: String? get() = code?.takeIf { unanswered != null || it in DEFERRAL_CODES }

    /** Eine Abweisung ohne Wiederholung (SPEC-401 Nr. 3 e) (3), SPEC-402 Nr. 8). */
    val final: Boolean get() = code in FINAL_CODES

    private companion object {
        val DEFERRAL_CODES = setOf(
            ErrorCode.POLICY_UNAVAILABLE.name, ErrorCode.POLICY_LIMIT_EXCEEDED.name,
            ErrorCode.PSEUDONYMIZATION_UNAVAILABLE.name,
        )
        val FINAL_CODES = setOf(ErrorCode.OWN_ADVANTAGE_REJECTED.name, ErrorCode.CAUSES_MISSING.name)
    }
}
