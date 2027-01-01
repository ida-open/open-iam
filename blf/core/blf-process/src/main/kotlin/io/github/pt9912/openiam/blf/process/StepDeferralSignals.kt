package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.model.WorkFailure

/**
 * Zähler `blf.process.step.deferred` (SPEC-684) und Logeintrag (SPEC-128) je Durchlauf eines Schritts, der wegen eines
 * Fehlers ohne Versuch wiederholt wird (SPEC-124). Der Zähler trägt allein den Code, der Eintrag Kennungen und Code.
 * Ohne [observability] geht der Eintrag an `System.Logger`, und der Zähler entfällt (SPEC-455 Nr. 5). Eine Ausnahme des
 * Adapters bleibt ohne Wirkung (SPEC-455 Nr. 4).
 */
internal class StepDeferralSignals(private val observability: ObservabilityPort?, private val clock: Clock) {
    /** Der Aufrufer hat die Buchung des Durchlaufs festgeschrieben (SPEC-455 Nr. 2 b)). */
    fun deferred(instance: ProcessInstance, code: String) = WorkFailure.uncounted {
        signal(instance, code)
    }

    private fun signal(instance: ProcessInstance, code: String) {
        val fields = mapOf(
            "tenant_id" to instance.tenantId.value, "correlation_id" to instance.correlationId,
            "instance_id" to instance.instanceId.toString(), "step_id" to instance.currentStep, "code" to code,
        )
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
        const val METRIC = "blf.process.step.deferred"
        const val MESSAGE = "Prozessschritt wird ohne Versuch wiederholt"
        val LOG: System.Logger = System.getLogger(StepDeferralSignals::class.java.name)
    }
}
