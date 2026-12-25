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
 * Hintergrundarbeit je Mandant (SPEC-486 Nr. 1 a) bis c)): Scheitert sie in einem Mandanten, laufen die übrigen; der
 * Aufruf endet danach mit `PERSISTENCE_UNAVAILABLE` und der Ausnahme des ersten gescheiterten als Ursache. Jedes
 * Scheitern zählt in [counter]; je Arbeit, Mandant und Code schreibt [log] höchstens einen Eintrag in [QUIET]. Weder
 * Zähler noch Eintrag nennen den Text der Ausnahme.
 *
 * Unverändert und ohne Meldung verlassen beide Aufrufe `NOT_INITIALIZED`, ein `java.lang.Error` und der Abbruch des
 * aufrufenden Fadens: eine `InterruptedException` oder jedes Scheitern bei gesetztem Unterbrechungszeichen.
 *
 * Kopplung: Die Frist gilt je Objekt dieser Klasse; eine Umsetzung des Arbeits-Ports hält genau eines. Prüfung von
 * Arbeit und Geltungsraum und das Lesen der Mandantenliste liegen beim Aufrufer, davor.
 */
class TenantRun(private val log: FrameworkLog, private val clock: Clock, private val counter: String) {
    private data class Reported(val work: String, val tenantId: TenantId, val code: ErrorCode?)

    private val reported = ConcurrentHashMap<Reported, Instant>()

    /**
     * Ruft [run] für [tenants] in aufsteigender Folge der Kennung. `TENANT_UNKNOWN` lässt den Mandanten ohne Meldung
     * aus. Ist nach einem gelungenen Mandanten das Unterbrechungszeichen gesetzt, beginnt kein weiterer, und `more` ist
     * wahr.
     */
    fun all(work: String, tenants: List<TenantId>, run: (TenantId) -> WorkResult): WorkResult {
        var processed = 0
        var more = false
        var first: Exception? = null
        for (tenantId in tenants.sortedBy { it.value }) {
            try {
                val result = run(tenantId)
                processed += result.processed
                more = more || result.more
            } catch (failure: Exception) {
                if (code(failure) == ErrorCode.TENANT_UNKNOWN && !interrupted(failure)) continue
                failed(work, tenantId, failure)
                first = first ?: failure
            }
            if (Thread.currentThread().isInterrupted) {
                more = true
                break
            }
        }
        first?.let { throw unavailable(it) }
        return WorkResult(processed, more)
    }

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

    /** Wahr, wenn für [key] ein Eintrag fällig ist; er gilt damit als geschrieben, und abgelaufene Fristen entfallen. */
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
