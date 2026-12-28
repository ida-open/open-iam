package io.github.pt9912.openiam.blf.model

import java.time.Duration
import kotlin.random.Random

private const val BACKOFF_INITIAL_MILLIS = 2_000L
private const val BACKOFF_MAX_MILLIS = 300_000L

/** `PROVISIONING_BACKOFF` (SPEC-166): 2 s · 2^(Versuch − 1), Jitter ±20 %, höchstens 300 s auch nach dem Jitter. */
fun provisioningBackoff(attempt: Int, random: Random): Duration {
    val base = BACKOFF_INITIAL_MILLIS.toDouble() * Math.pow(2.0, (attempt - 1).coerceIn(0, 30).toDouble())
    val jittered = minOf(base, BACKOFF_MAX_MILLIS.toDouble()) * (1.0 + random.nextDouble(-0.2, 0.2))
    return Duration.ofMillis(minOf(jittered.toLong(), BACKOFF_MAX_MILLIS))
}
