package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.SystemRoleProvider
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.format.DateTimeFormatterBuilder
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/** Ruft den Provider außerhalb des Transaktionsfadens auf und begrenzt die Wartezeit nach SPEC-382 Nr. 3. */
internal class SystemRolesAtDecision(private val provider: SystemRoleProvider, private val clock: Clock) {
    fun read(caller: Caller, action: String): Set<SystemRole> {
        val started = System.nanoTime()
        val principal = caller.principal
        val task = FutureTask<Set<SystemRole>?> {
            val roles: Set<SystemRole>? = provider.roles(caller.tenantId, principal.issuer, principal.principalId)
            val snapshot = roles?.let { java.util.Set.copyOf(it) }
            snapshot.takeIf { System.nanoTime() - started <= TIMEOUT_NANOS }
        }
        // Der Provider besitzt keine Transaktion. Geerbte Thread-Locals bleiben im aufrufenden Faden.
        Thread.ofVirtual().inheritInheritableThreadLocals(false).start(task)
        val roles = await(task, started)
        if (roles != null) return roles
        logFailure(caller, action, started)
        throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    }

    private fun await(task: FutureTask<Set<SystemRole>?>, started: Long): Set<SystemRole>? = try {
        task.get(maxOf(0L, TIMEOUT_NANOS - (System.nanoTime() - started)), TimeUnit.NANOSECONDS)
    } catch (failure: ExecutionException) {
        val cause = failure.cause
        if (cause is Error) throw cause
        null
    } catch (_: TimeoutException) {
        task.cancel(true)
        null
    } catch (_: InterruptedException) {
        task.cancel(true)
        Thread.currentThread().interrupt()
        null
    }

    private fun logFailure(caller: Caller, action: String, started: Long) {
        logger.log(
            System.Logger.Level.WARNING,
            CanonicalJson.write(
                mapOf(
                    "timestamp" to logTimestamp.format(clock.now()),
                    "correlation_id" to caller.call.correlationId,
                    "tenant_id" to caller.tenantId.value,
                    "operation" to "authorize",
                    "result" to ErrorCode.POLICY_UNAVAILABLE.name,
                    "duration_ms" to TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started),
                    "action" to action,
                    "outcome" to "FAILED",
                    "code" to ErrorCode.POLICY_UNAVAILABLE.name,
                ),
            ),
        )
    }

    private companion object {
        const val POLICY_MAX_DURATION_MS = 1_000L
        val TIMEOUT_NANOS = TimeUnit.MILLISECONDS.toNanos(POLICY_MAX_DURATION_MS)
        val logTimestamp = DateTimeFormatterBuilder().appendInstant(3).toFormatter()
        val logger: System.Logger = System.getLogger("open-iam.authorization")
    }
}
