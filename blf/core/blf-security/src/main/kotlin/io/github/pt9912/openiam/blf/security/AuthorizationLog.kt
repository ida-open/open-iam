package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder
import java.util.concurrent.TimeUnit

/** Strukturierte Autorisierungsereignisse nach SPEC-128. */
internal object AuthorizationLog {
    private val timestamp = DateTimeFormatterBuilder().appendInstant(3).toFormatter()
    private val logger: System.Logger = System.getLogger("open-iam.authorization")

    fun providerUnavailable(caller: Caller, action: String, now: Instant, started: Long) = write(
        caller, action, now, started,
        mapOf("result" to ErrorCode.POLICY_UNAVAILABLE.name, "outcome" to "FAILED", "code" to ErrorCode.POLICY_UNAVAILABLE.name),
    )

    fun aborted(caller: Caller, action: String, now: Instant, started: Long) = write(
        caller, action, now, started, mapOf("result" to "ABORTED", "outcome" to "ABORTED", "code" to null),
    )

    fun inactiveIdentity(caller: Caller, action: String?, now: Instant, started: Long) = write(
        caller, action, now, started,
        mapOf("result" to ErrorCode.ACCESS_DENIED.name, "outcome" to "DENY", "code" to ErrorCode.ACCESS_DENIED.name),
    )

    private fun write(caller: Caller, action: String?, now: Instant, started: Long, result: Map<String, String?>) {
        logger.log(
            System.Logger.Level.WARNING,
            CanonicalJson.write(
                mapOf(
                    "timestamp" to timestamp.format(now),
                    "correlation_id" to caller.call.correlationId,
                    "tenant_id" to caller.tenantId.value,
                    "operation" to "authorize",
                    "duration_ms" to TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started),
                ) + (action?.let { mapOf("action" to it) }.orEmpty()) + result,
            ),
        )
    }
}
