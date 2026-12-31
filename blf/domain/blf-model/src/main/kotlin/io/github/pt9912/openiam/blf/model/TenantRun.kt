package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

/**
 * Hintergrundarbeit je Mandant (SPEC-486 Nr. 1 a) bis c)). Jede gemeldete Ausnahme zählt in [counter].
 * Je Arbeit, Mandant und Code schreibt [log] höchstens einen Eintrag in [QUIET]. Weder Zähler noch Eintrag
 * nennen den Text der Ausnahme.
 *
 * `NOT_INITIALIZED`, `VirtualMachineError` und der Abbruch des Fadens verlassen beide Aufrufe sofort und unverändert
 * ohne Meldung. Als Abbruch gelten eine `InterruptedException` und jedes Scheitern bei gesetztem Unterbrechungszeichen.
 * [one] gibt jeden `Error` sofort weiter.
 *
 * Kopplung: Die Frist gilt je Objekt dieser Klasse; eine Umsetzung des Arbeits-Ports hält genau eines. Prüfung von
 * Arbeit und Geltungsraum und das Lesen der Mandantenliste liegen beim Aufrufer, davor.
 */
class TenantRun(private val log: FrameworkLog, private val clock: Clock, private val counter: String) {
    private data class Reported(val work: String, val tenantId: TenantId, val code: ErrorCode?)

    private val reported = ConcurrentHashMap<Reported, Instant>()

    /**
     * Ruft [run] in aufsteigender Folge der Mandantenkennung auf. `TENANT_UNKNOWN` lässt den Mandanten ohne Meldung
     * aus. Bei anderen Ausnahmen und gewöhnlichen `Error` aus [run] laufen die übrigen Mandanten. Am Ende hat der
     * erste `Error` Vorrang vor `PERSISTENCE_UNAVAILABLE` mit der ersten gemeldeten Ausnahme als Ursache.
     * Ist nach einem gelungenen Mandanten das Unterbrechungszeichen gesetzt, beginnt kein weiterer.
     */
    fun all(work: String, tenants: List<TenantId>, run: (TenantId) -> WorkResult): WorkResult {
        var processed = 0
        var more = false
        var firstFailure: Exception? = null
        var firstError: Error? = null
        for (tenantId in tenants.sortedBy { it.value }) {
            val result = try {
                run(tenantId)
            } catch (failure: Exception) {
                if (!deleted(failure)) {
                    failed(work, tenantId, failure)
                    firstFailure = firstFailure ?: failure
                }
                null
            } catch (failure: Error) {
                if (failure is VirtualMachineError) throw failure
                if (Thread.currentThread().isInterrupted) throw failure
                WorkFailure.tenantFailed(failure)
                firstError = firstError ?: failure
                null
            }
            if (result != null) {
                processed += result.processed
                more = more || result.more
            }
            if (Thread.currentThread().isInterrupted) {
                more = true
                break
            }
        }
        firstError?.let(WorkFailure::rethrow)
        firstFailure?.let { throw unavailable(it) }
        return WorkResult(processed, more)
    }

    private fun deleted(failure: Exception) =
        code(failure) == ErrorCode.TENANT_UNKNOWN && !interrupted(failure)

    /** Ruft [run] für [tenantId]; `TENANT_UNKNOWN` verlässt den Aufruf unverändert und ohne Meldung. */
    fun one(work: String, tenantId: TenantId, run: (TenantId) -> WorkResult): WorkResult = try {
        run(tenantId)
    } catch (failure: Exception) {
        if (code(failure) == ErrorCode.TENANT_UNKNOWN) throw failure
        failed(work, tenantId, failure)
        throw unavailable(failure)
    }

    /** Meldet [failure]; ein Fehler des Aufrufs selbst und der Abbruch des Fadens verlassen ihn unverändert. */
    private fun failed(work: String, tenantId: TenantId, failure: Exception) {
        if (interrupted(failure)) {
            Thread.currentThread().interrupt()
            throw failure
        }
        val code = code(failure)
        if (code == ErrorCode.NOT_INITIALIZED) throw failure
        val named = code?.let { mapOf("code" to it.name) }.orEmpty()
        log.count(counter, mapOf("work" to work) + named)
        if (!due(Reported(work, tenantId, code))) return
        val fields = mapOf("operation" to work) + FrameworkLog.scopeFields(TransactionScope.Tenant(tenantId)) + named
        log.log(LogLevel.WARN, "Hintergrundarbeit im Mandanten gescheitert", fields)
    }

    private fun interrupted(failure: Exception) =
        failure is InterruptedException || Thread.currentThread().isInterrupted

    private fun code(failure: Exception): ErrorCode? = (failure as? BlfException)?.code

    /** Wahr, wenn für [key] ein Eintrag fällig ist; er gilt als geschrieben, und abgelaufene Fristen entfallen. */
    private fun due(key: Reported): Boolean {
        val now = clock.now()
        var due = false
        reported.compute(key) { _, last ->
            due = last == null || now >= last + QUIET
            if (due) now else last
        }
        if (due) reported.values.removeIf { now >= it + QUIET }
        return due
    }

    private fun unavailable(cause: Exception): BlfException =
        BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE).apply { initCause(cause) }

    private companion object {
        /** Höchstwartezeit nach SPEC-166. */
        val QUIET: Duration = Duration.ofSeconds(300)
    }
}
