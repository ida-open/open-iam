package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.model.WorkFailure

/**
 * Zähler `blf.recalculation.deferred` (SPEC-1000) und Logeintrag (SPEC-128) je Durchlauf eines Auftrags, der wegen
 * eines Fehlers ohne Versuch wiederholt wird (SPEC-004 h)). Der Zähler trägt allein den Code, der Eintrag Mandant,
 * Auftrag und Code. Ohne [observability] geht der Eintrag an `System.Logger`, und der Zähler entfällt (SPEC-455 Nr. 5).
 * Eine Ausnahme des Adapters bleibt ohne Wirkung (SPEC-455 Nr. 4).
 */
internal class RecalculationDeferralSignals(
    private val observability: ObservabilityPort?, private val clock: Clock,
) {
    /** Der Aufrufer hat die Buchung des Durchlaufs festgeschrieben (SPEC-455 Nr. 2 b)). */
    fun deferred(job: RecalculationJob, code: ErrorCode) = WorkFailure.uncounted { signal(job, code.name) }

    private fun signal(job: RecalculationJob, code: String) {
        val fields = mapOf("tenant_id" to job.tenantId.value, "job_id" to job.jobId.toString(), "code" to code)
        val port = observability
        if (port == null) {
            val line = fields.entries.joinToString(" ", "$MESSAGE ") { "${it.key}=${it.value}" }
            LOG.log(System.Logger.Level.WARNING, line)
            return
        }
        send { port.count(METRIC, 1, mapOf("code" to code)) }
        send { port.log(LogEntry(LogLevel.WARN, clock.now(), MESSAGE, fields)) }
    }

    private fun send(report: () -> Unit) {
        try {
            report()
        } catch (_: Exception) {
            return
        }
    }

    private companion object {
        const val METRIC = "blf.recalculation.deferred"
        const val MESSAGE = "Neuberechnung wird ohne Versuch wiederholt"
        val LOG: System.Logger = System.getLogger(RecalculationDeferralSignals::class.java.name)
    }
}
