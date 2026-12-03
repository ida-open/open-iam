package io.github.pt9912.openiam.blf.api

import java.time.Instant

/** W3C Trace Context (SPEC-455 Nr. 1). */
data class TraceContext(val traceparent: String, val tracestate: String? = null)

/** Beginn eines Spans; `parent` fehlt, dann gilt der laufende Kontext (SPEC-455 Nr. 3). */
data class SpanStart(
    val name: String,
    val parent: TraceContext? = null,
    val attributes: Map<String, String> = emptyMap(),
)

/** Ein Span; `result` ist der Wert, den der Span als Ergebnis trägt (SPEC-131). */
interface Span {
    fun context(): TraceContext?

    fun end(result: String)
}

/** Messwert eines Momentwerts mit seinen Attributen. */
data class Sample(val value: Double, val attributes: Map<String, String> = emptyMap())

/** Anmeldung eines Momentwerts; [unregister] beendet das Abrufen. */
fun interface Registration {
    fun unregister()
}

enum class LogLevel { DEBUG, INFO, WARN, ERROR }

/** Logeintrag; `message` ist ein fester Text ohne Werte (SPEC-455 Nr. 2). */
data class LogEntry(
    val level: LogLevel,
    val timestamp: Instant,
    val message: String,
    val fields: Map<String, String> = emptyMap(),
)

/**
 * Driven Port der Telemetrie (SPEC-455 Nr. 1). Keine Operation wirft, wartet auf den Empfänger oder verändert ein
 * fachliches Ergebnis; weder Framework noch Adapter fügen Attributwerte, Tokens oder Secrets hinzu (SPEC-455 Nr. 2
 * und Nr. 4). Audit-Ereignisse laufen nie über diesen Port.
 */
interface ObservabilityPort {
    fun startSpan(span: SpanStart): Span

    /** Zähler; gezählt wird nach dem Commit der gezählten Änderung (SPEC-455 Nr. 2 b)). */
    fun count(name: String, delta: Long, attributes: Map<String, String> = emptyMap())

    /** Verteilung, in Sekunden (SPEC-455 Nr. 2 a)). */
    fun record(name: String, value: Double, attributes: Map<String, String> = emptyMap())

    /** Momentwert; der Adapter ruft `read` in seinem Exportabstand, scheitert es, entfällt der Wert dieses Abrufs. */
    fun gauge(name: String, read: () -> List<Sample>): Registration

    fun log(entry: LogEntry)

    fun currentTraceContext(): TraceContext?
}
