package io.github.pt9912.openiam.blf.security.frist

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.SystemRoleProvider
import io.github.pt9912.openiam.blf.security.AuthorizationLog
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Ruft den Provider außerhalb des Transaktionsfadens auf und begrenzt die Wartezeit nach SPEC-382 Nr. 3. Das Paket
 * `frist` ist Zone ohne Befund nach `ARCH-NEG-40` a) (SPEC-082): Der Provider erhält keine `Transaction`.
 */
internal class SystemRolesAtDecision(
    private val provider: SystemRoleProvider,
    private val clock: Clock,
    private val nanoTime: () -> Long = System::nanoTime,
    private val waitForRoles: (FutureTask<Set<SystemRole>?>, Long) -> Set<SystemRole>? = { task, nanos ->
        task.get(nanos, TimeUnit.NANOSECONDS)
    },
) {
    fun read(caller: Caller, action: String): Set<SystemRole> {
        val started = nanoTime()
        val principal = caller.principal
        val task = FutureTask<Set<SystemRole>?> {
            val roles: Set<SystemRole>? = provider.roles(caller.tenantId, principal.issuer, principal.principalId)
            val snapshot = roles?.let { java.util.Set.copyOf(it) }
            snapshot.takeIf { nanoTime() - started <= TIMEOUT_NANOS }
        }
        // Der Provider besitzt keine Transaktion. Geerbte Thread-Locals bleiben im aufrufenden Faden.
        Thread.ofVirtual().inheritInheritableThreadLocals(false).start(task)
        val roles = await(task, started)
        if (roles != null) return roles
        // Der Fachcode bleibt auch bei einem Fehler beim Loggen erhalten.
        runCatching { AuthorizationLog.providerUnavailable(caller, action, clock.now(), started) }
        throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    }

    private fun await(task: FutureTask<Set<SystemRole>?>, started: Long): Set<SystemRole>? = try {
        waitForRoles(task, maxOf(0L, TIMEOUT_NANOS - (nanoTime() - started)))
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

    private companion object {
        const val POLICY_MAX_DURATION_MS = 1_000L
        val TIMEOUT_NANOS = TimeUnit.MILLISECONDS.toNanos(POLICY_MAX_DURATION_MS)
    }
}
