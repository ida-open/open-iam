package io.github.pt9912.openiam.blf.security.frist

import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Ruft `keys` des [provider] für Policy und Regelvergleich auf eigenem Thread. Die Wartezeit beträgt höchstens
 * `POLICY_MAX_DURATION` (SPEC-388 Nr. 7 b), SPEC-393). Das Paket `frist` ist Zone ohne Befund nach `ARCH-NEG-40` a)
 * (SPEC-082): Der Provider erhält keine `Transaction`. `null` heißt: `keys` warf eine `Exception`, lief über die Frist
 * oder lieferte keine Liste. Einen `Error` aus `keys` wirft der Aufruf unverändert weiter.
 */
internal class KeysWithinDeadline(private val provider: PseudonymKeyProvider) {
    fun read(tenantId: TenantId, timeoutNanos: Long = MAX_NANOS): List<PseudonymKeyState>? {
        if (timeoutNanos <= 0) return null
        val task = FutureTask<List<PseudonymKeyState>?> {
            val keys: List<PseudonymKeyState>? = provider.keys(tenantId)
            keys?.let { java.util.List.copyOf(it) }
        }
        // Der Provider besitzt keine Transaktion. Geerbte Thread-Locals bleiben im aufrufenden Faden.
        Thread.ofVirtual().inheritInheritableThreadLocals(false).start(task)
        return try {
            task.get(minOf(timeoutNanos, MAX_NANOS), TimeUnit.NANOSECONDS)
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
    }
    companion object {
        private const val POLICY_MAX_DURATION_MS = 1_000L
        val MAX_NANOS = TimeUnit.MILLISECONDS.toNanos(POLICY_MAX_DURATION_MS)
    }
}
