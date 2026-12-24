package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import java.time.Duration
import kotlin.random.Random

/** Was ein gescheiterter Durchlauf über seine Quelle nennt; ohne [StepSourceFailure] fehlen Code und Ereignis. */
internal class StepFailure(failure: RuntimeException) {
    private val source = (failure as? StepSourceFailure)?.failure
    private val rejection = source as? CommandRejected
    private val code: String? =
        if (source is RejectedModelLoad) ErrorCode.POLICY_UNAVAILABLE.name
        else (source as? BlfException)?.code?.name ?: rejection?.reasonCode

    /** Das Ereignis, das die Abweisung des Befehls mitführt. */
    val event get() = rejection?.event

    /** Die Ladeabweisung eines Regelpakets. */
    val ruleLoad: Boolean get() = source is RejectedRulePackageLoad

    /** Stand und Code einer Ladeabweisung von Regelpaket oder Modell. */
    val rejectedLoad: Pair<RejectedStand, ErrorCode>? = when (source) {
        is RejectedRulePackageLoad -> source.rejectedStand to source.code
        is RejectedModelLoad -> source.stand to source.code
        else -> null
    }

    /** Der Code, wenn der Durchlauf nicht als Versuch zählt (SPEC-382 Nr. 7, SPEC-124). */
    val deferral: String? get() = code?.takeIf { it in DEFERRAL_CODES }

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

/**
 * `PROVISIONING_BACKOFF` (SPEC-166): 2 s · 2^(Wiederholung − 1), Jitter ±20 %, höchstens 300 s auch nach dem Jitter.
 */
internal class StepBackoff(private val random: Random) : (Long) -> Duration {
    override fun invoke(attempt: Long): Duration {
        val base = 2_000.0 * Math.pow(2.0, (attempt - 1).coerceIn(0, 30).toDouble())
        val jittered = minOf(base, MAX_MILLIS.toDouble()) * (1.0 + random.nextDouble(-0.2, 0.2))
        return Duration.ofMillis(minOf(jittered.toLong(), MAX_MILLIS))
    }

    private companion object {
        const val MAX_MILLIS = 300_000L
    }
}
