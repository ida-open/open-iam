package io.github.pt9912.openiam.blf.api

import java.time.Duration
import java.util.UUID

/**
 * Adresse einer Ausführung beim Prozess-Adapter. An die Engine gehen allein diese Felder, keine Attributwerte, Urheber
 * oder Zugangsdaten (SPEC-454 Nr. 1 und Nr. 8).
 */
data class ProcessExecutionRef(val tenantId: TenantId, val instanceId: UUID, val correlationId: String)

/** Weiterer Verlauf nach einem Schritt: sofort wieder aufrufen, nach `delay` oder `wake` wieder aufrufen, beenden. */
enum class ProcessNext { CONTINUE, WAIT, DONE }

/**
 * Ergebnis von [ProcessStepPort.advance]. `delay` ist eine Dauer von mindestens 0 mit der Auflösung einer Millisekunde
 * und gilt allein bei `WAIT`; das Framework rechnet es mit [Clock] (SPEC-454 Nr. 1 und Nr. 3 d)). Ein `WAIT` ohne
 * `delay` liefert allein ein Aufrufer außer dem Framework; der Adapter liest es als `WAIT` mit der Wartezeit der Engine
 * (SPEC-454 Nr. 5), nie als „allein nach `wake`“.
 */
data class ProcessAdvance(val next: ProcessNext, val delay: Duration? = null) {
    init {
        require(delay == null || (!delay.isNegative && delay.nano % NANOS_PER_MILLI == 0)) {
            "delay ist eine Dauer von mindestens 0 in ganzen Millisekunden: $delay"
        }
    }

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000
    }
}

/**
 * Driven Port zur Workflow-Engine (SPEC-454 Nr. 1): Der Adapter sorgt allein dafür, dass
 * [ProcessStepPort.advance] dauerhaft wieder aufgerufen wird. Beide Operationen sind idempotent und gelingen erst, wenn
 * die Engine den Auftrag dauerhaft angenommen hat; ist sie nicht erreichbar, ist das eine Ausnahme, nie ein stiller
 * Erfolg (SPEC-454 Nr. 4).
 */
interface ProcessExecution {
    /** Sichert, dass zur Instanz eine Ausführung besteht und `advance` ohne weitere Verzögerung aufgerufen wird. */
    fun wake(execution: ProcessExecutionRef)

    /** Beendet die Ausführung; eine unbekannte ist ein Erfolg. */
    fun cancel(execution: ProcessExecutionRef)
}

/**
 * Driving Port, den der Worker eines Prozess-Adapters ruft (SPEC-454 Nr. 1); Umsetzung `blf-process`. Er nimmt keinen
 * Sicherheitskontext und liest den Mandanten aus [ProcessExecutionRef] (SPEC-454 Nr. 9). Ein gescheiterter Schritt ist
 * ein Ergebnis, eine Ausnahme meldet allein, dass der Aufruf nicht ausgeführt werden konnte (SPEC-454 Nr. 3 e)).
 */
fun interface ProcessStepPort {
    fun advance(execution: ProcessExecutionRef): ProcessAdvance
}
