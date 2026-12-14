package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.ReceivedSignal
import io.github.pt9912.openiam.blf.testing.SignalReceiver
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * Adapter und Empfänger im Speicher: Signale gehen in einen Puffer der Größe [CAPACITY], der Export liest die
 * Momentwerte und liefert den Puffer an den Empfänger, wenn er erreichbar ist; ein voller Puffer verwirft das neue
 * Signal. [close] gibt jeden Aufrufer frei, den ein voller Puffer mit `BLOCKS_WHEN_FULL` auf [clock] hält, und meldet
 * die Freigabe an [clock]; [blocked] zählt die Aufrufer, die ein voller Puffer hält. Nach [close] hält der Puffer
 * keinen Aufrufer mehr, [blocked] bleibt 0.
 */
class MemoryObservability(
    private val defect: EngineDefect?,
    private val clock: ContractClock = ContractClock.wall(),
) : ObservabilityPort, SignalReceiver, AutoCloseable {
    private class Gauge(val name: String, val read: () -> List<Sample>, val first: List<Sample>?) {
        var unregistered = false
    }

    private val buffer = ArrayList<ReceivedSignal>()
    private val delivered = ArrayList<ReceivedSignal>()
    private val gauges = ArrayList<Gauge>()
    private val current = ThreadLocal<TraceContext?>()
    private var lastTrace: String? = null

    @Volatile
    private var reachable = true

    @Volatile
    private var closed = false

    /** Die Sperre für [held]: Ein Aufrufer meldet sich unter ihr an, und `close` setzt [closed] unter ihr. */
    private val gate = Any()
    private var held = 0

    /** Die Zahl der Aufrufer, die ein voller Puffer gerade hält. */
    fun blocked(): Int = synchronized(gate) { held }

    override fun close() {
        synchronized(gate) { closed = true }
        clock.changed()
    }

    override fun received(): List<ReceivedSignal> = synchronized(delivered) { delivered.toList() }

    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    fun withCurrentContext(context: TraceContext, block: () -> Unit) {
        val before = current.get()
        current.set(context)
        try {
            block()
        } finally {
            current.set(before)
        }
    }

    override fun currentTraceContext(): TraceContext? = current.get()

    private fun name(name: String) = if (defect == EngineDefect.CHANGES_NAME) "otel.$name" else name

    private fun attributes(attributes: Map<String, String>) =
        if (defect == EngineDefect.ADDS_ATTRIBUTE) attributes + ("service.name" to "contract") else attributes

    private fun offer(signal: ReceivedSignal) {
        if (!reachable && defect == EngineDefect.THROWS_WHEN_UNREACHABLE) error("Empfänger nicht erreichbar")
        synchronized(buffer) {
            if (buffer.size >= CAPACITY && defect == EngineDefect.BLOCKS_WHEN_FULL && hold()) {
                try {
                    clock.awaitUntil(HELD) { closed }
                } finally {
                    release()
                }
            }
            if (buffer.size < CAPACITY) buffer.add(signal)
        }
    }

    /** Wahr, wenn der Aufrufer hält; nach [close] hält keiner. */
    private fun hold(): Boolean = synchronized(gate) {
        if (!closed) held++
        !closed
    }

    private fun release() {
        synchronized(gate) { held-- }
        clock.changed()
    }

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        val counted = if (defect == EngineDefect.CHANGES_VALUE) delta + 1 else delta
        offer(ReceivedSignal.Counter(name(name), counted, attributes(attributes)))
    }

    override fun record(name: String, value: Double, attributes: Map<String, String>) =
        offer(ReceivedSignal.Distribution(name(name), value, attributes(attributes)))

    override fun log(entry: LogEntry) {
        val fields = if (defect == EngineDefect.DROPS_LOG_FIELDS) emptyMap() else attributes(entry.fields)
        val timestamp = if (defect == EngineDefect.LOG_TIMESTAMP_AT_EXPORT) Instant.now() else entry.timestamp
        offer(ReceivedSignal.Log(entry.level, timestamp.truncatedTo(ChronoUnit.MILLIS), entry.message, fields))
    }

    override fun gauge(name: String, read: () -> List<Sample>): Registration {
        val first = if (defect == EngineDefect.GAUGE_READ_ONCE) read() else null
        val gauge = Gauge(name, read, first)
        synchronized(gauges) { gauges.add(gauge) }
        return Registration {
            check(!gauge.unregistered || defect != EngineDefect.UNREGISTER_TWICE_THROWS) { "bereits abgemeldet" }
            gauge.unregistered = true
            if (defect != EngineDefect.UNREGISTER_KEEPS_READING) synchronized(gauges) { gauges.remove(gauge) }
        }
    }

    override fun startSpan(span: SpanStart): Span {
        val traceId = traceIdOf(span)
        return object : Span {
            override fun context() = TraceContext("00-$traceId-${UUID.randomUUID().toString().take(SPAN_ID)}-01")

            override fun end(result: String) {
                val reported = if (defect == EngineDefect.END_RESULT_CONSTANT) "ok" else result
                offer(ReceivedSignal.Span(name(span.name), traceId, attributes(span.attributes), reported))
            }
        }
    }

    private fun traceIdOf(span: SpanStart): String {
        val parent = span.parent
        val running = current.get()
        val chosen = when {
            parent != null && defect != EngineDefect.PARENT_IGNORED -> traceId(parent)
            parent == null && running != null && defect != EngineDefect.CURRENT_IGNORED -> traceId(running)
            defect == EngineDefect.FRESH_SPAN_JOINS_LAST_TRACE && lastTrace != null -> lastTrace!!
            else -> UUID.randomUUID().toString().replace("-", "")
        }
        lastTrace = chosen
        return chosen
    }

    private fun traceId(context: TraceContext) = context.traceparent.split("-")[1]

    /** Ein Exportzyklus: Momentwerte lesen, den Puffer an den Empfänger liefern, wenn er erreichbar ist. */
    fun export() {
        val sampled = readGauges()
        synchronized(buffer) {
            sampled.forEach { if (buffer.size < CAPACITY) buffer.add(it) }
            if (reachable) {
                synchronized(delivered) { delivered.addAll(buffer) }
                buffer.clear()
            }
        }
    }

    private fun readGauges(): List<ReceivedSignal> {
        val registered = synchronized(gauges) { gauges.toList() }
        val outcomes = registered.map { gauge -> gauge to runCatching { gauge.first ?: gauge.read() } }
        if (defect == EngineDefect.GAUGE_FAILURE_DROPS_ALL && outcomes.any { it.second.isFailure }) return emptyList()
        return outcomes.flatMap { (gauge, samples) ->
            samples.getOrNull().orEmpty().map {
                ReceivedSignal.Gauge(name(gauge.name), it.value, attributes(it.attributes))
            }
        }
    }

    companion object {
        const val CAPACITY = 20
        private val HELD: Duration = Duration.ofDays(1)
        private const val SPAN_ID = 16
    }
}
