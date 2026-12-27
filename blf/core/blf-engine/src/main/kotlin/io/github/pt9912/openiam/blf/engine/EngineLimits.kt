package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.util.concurrent.TimeUnit

/**
 * Grenzen einer Auswertung (SPEC-043). [maxDuration] zählt Millisekunden. [nanoTime] liefert die monotone Zeit in
 * Nanosekunden und dient allein der Differenz innerhalb der Rechnung. Eine Komposition bindet dieselben Grenzen an
 * alle ihre Auswertungen über [RuleStands].
 */
class EngineLimits(
    val maxSteps: Int = 100_000,
    val maxDepth: Int = RulePackageReader.MAX_EXPRESSION_DEPTH,
    val maxDuration: Long = 1_000L,
    val maxInputBytes: Long = 1_048_576L,
    val maxValueBytes: Long = 1_048_576L,
    private val nanoTime: () -> Long = System::nanoTime,
) {
    init {
        valid(maxSteps > 0, "maxSteps")
        valid(maxDepth in 1..RulePackageReader.MAX_EXPRESSION_DEPTH, "maxDepth")
        valid(maxDuration > 0, "maxDuration")
        valid(maxInputBytes > 0, "maxInputBytes")
        valid(maxValueBytes > 0, "maxValueBytes")
    }

    private fun valid(valid: Boolean, parameter: String) {
        if (!valid) throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = parameter)
    }

    internal fun budget(onStep: () -> Unit = {}) = ExpressionBudget(
        maxSteps, maxInputBytes, maxValueBytes, maxDepth, TimeUnit.MILLISECONDS.toNanos(maxDuration), nanoTime, onStep,
    )
}
