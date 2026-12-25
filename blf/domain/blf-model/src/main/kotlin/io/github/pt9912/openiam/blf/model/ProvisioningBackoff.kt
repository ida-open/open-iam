package io.github.pt9912.openiam.blf.model

import java.time.Duration
import kotlin.random.Random

/**
 * `PROVISIONING_BACKOFF` (SPEC-166): 2 s · 2^(Wiederholung − 1), Jitter ±20 %, höchstens 300 s auch nach dem Jitter.
 */
class ProvisioningBackoff(private val random: Random) : (Long) -> Duration {
    override fun invoke(attempt: Long): Duration {
        val base = 2_000.0 * Math.pow(2.0, (attempt - 1).coerceIn(0, 30).toDouble())
        val jittered = minOf(base, MAX_MILLIS.toDouble()) * (1.0 + random.nextDouble(-0.2, 0.2))
        return Duration.ofMillis(minOf(jittered.toLong(), MAX_MILLIS))
    }

    private companion object {
        const val MAX_MILLIS = 300_000L
    }
}
