package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TraceContext
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Was der Test-Empfänger von einem Signal sieht (SPEC-455 Nr. 7). [Span] trägt die Attribute des `SpanStart` und das
 * Ergebnis, das `end` mitgab (der Wert des Attributs `result`, Nr. 1 a)), getrennt; [Log] den Zeitpunkt des Eintrags
 * auf die Millisekunde (Nr. 1 c))).
 */
sealed interface ReceivedSignal {
    data class Span(
        val name: String,
        val traceId: String,
        val attributes: Map<String, String>,
        val result: String?,
    ) : ReceivedSignal

    data class Counter(val name: String, val delta: Long, val attributes: Map<String, String>) : ReceivedSignal

    data class Distribution(val name: String, val value: Double, val attributes: Map<String, String>) : ReceivedSignal

    data class Gauge(val name: String, val value: Double, val attributes: Map<String, String>) : ReceivedSignal

    data class Log(
        val level: LogLevel,
        val timestamp: Instant,
        val message: String,
        val fields: Map<String, String>,
    ) : ReceivedSignal
}

/** Der Empfänger hinter dem Adapter (SPEC-455 Nr. 7), den der Aufrufer stellt. */
interface SignalReceiver {
    /** Alle Signale, die den Empfänger bisher erreichten, in der Reihenfolge ihres Eintreffens. */
    fun received(): List<ReceivedSignal>

    /** Macht den Empfänger erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/**
 * Aufbau der Fälle von `ObservabilityPort`: der Adapter und sein Empfänger. [export] lässt den Adapter einmal
 * exportieren und kehrt zurück, wenn der Zyklus beendet ist; [bufferCapacity] ist die Zahl der Signale, die sein Puffer
 * fasst; [withCurrentContext] führt den Block mit [TraceContext] als laufendem Kontext des Adapters aus; [onClose]
 * beendet den Adapter nach dem Fall.
 */
class ObservabilitySubject(
    val port: ObservabilityPort,
    val receiver: SignalReceiver,
    val bufferCapacity: Int,
    val export: () -> Unit,
    val withCurrentContext: (TraceContext, () -> Unit) -> Unit,
    val timing: ContractTiming = ContractTiming(),
    private val onClose: () -> Unit = {},
) : AutoCloseable, ContractEnvironment by environmentOf(receiver) {
    override fun close() = onClose()
}

/** Fälle des Ports `ObservabilityPort` (`portId` [PORT_ID]) nach SPEC-455 Nr. 7 (`OBS-CT`). */
object ObservabilityContract {
    const val PORT_ID = "observability"

    private val parent = TraceContext("00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01")
    private val running = TraceContext("00-0af7651916cd43dd8448eb211c80319c-b7ad6b7169203331-01")
    private val logged = Instant.parse("2030-03-01T10:00:00.123Z")
    private val attributes = mapOf("operation" to "contract", "result" to "ok")

    /** Attribute eines `SpanStart`: ohne `result`, das `end` setzt (SPEC-455 Nr. 1 a)). */
    private val spanAttributes = mapOf("operation" to "contract")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ObservabilitySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("OBS-CT-01", ::deliversEachSignalUnchanged),
        ContractCase("OBS-CT-02", ::spansFollowParentOrRunningContext),
        ContractCase("OBS-CT-03", ::neverThrowsOrBlocks),
        ContractCase("OBS-CT-04", ::readsGaugesAtTheExportInterval),
    )

    private fun traceId(context: TraceContext) = context.traceparent.split("-")[1]

    private fun ObservabilitySubject.exported(): List<ReceivedSignal> {
        fixtureCall { export() }
        return fixtureCall { receiver.received() }
    }

    /**
     * Je ein Zähler, eine Verteilung, ein Momentwert, ein Logeintrag, zwei Spans mit verschiedenem `result`:
     * unverändert am Empfänger, der Logeintrag mit seinem Zeitpunkt auf die Millisekunde.
     */
    private fun deliversEachSignalUnchanged(subject: ObservabilitySubject) = with(subject) {
        val counterAttributes = mapOf("outcome" to "ALLOW")
        val gaugeAttributes = mapOf("tenant_id" to "contract-a")
        val fields = mapOf("operation" to "contract.log", "result" to "ok")
        port.count("blf.policy.decision", COUNT_DELTA, counterAttributes)
        port.record("blf.policy.decision.duration", DURATION, counterAttributes)
        port.gauge("blf.recalculation.pending") { listOf(Sample(GAUGE_VALUE, gaugeAttributes)) }
        port.log(LogEntry(LogLevel.WARN, logged, "contract entry", fields))
        port.startSpan(SpanStart("contract.span", null, spanAttributes)).end("ok")
        port.startSpan(SpanStart("contract.denied", null, spanAttributes)).end("denied")
        val signals = exported()
        val expected = mapOf(
            "blf.policy.decision" to ReceivedSignal.Counter("blf.policy.decision", COUNT_DELTA, counterAttributes),
            "blf.policy.decision.duration" to
                ReceivedSignal.Distribution("blf.policy.decision.duration", DURATION, counterAttributes),
            "contract entry" to ReceivedSignal.Log(LogLevel.WARN, logged, "contract entry", fields),
            "contract.span" to ReceivedSignal.Span("contract.span", "", spanAttributes, "ok"),
            "contract.denied" to ReceivedSignal.Span("contract.denied", "", spanAttributes, "denied"),
        )
        for ((name, signal) in expected) {
            val named = signals.filter { nameOf(it) == name }.map { it.untraced() }
            oracle(named == listOf(signal)) { "am Empfänger steht zu $name: $named statt genau $signal" }
        }
        val gauge = ReceivedSignal.Gauge("blf.recalculation.pending", GAUGE_VALUE, gaugeAttributes)
        val gauges = signals.filter { nameOf(it) == gauge.name }
        oracle(gauges.isNotEmpty() && gauges.all { it == gauge }) { "am Empfänger steht zum Momentwert: $gauges" }
    }

    /** Der Trace eines Spans gehört nicht zu diesem Fall; OBS-CT-02 prüft ihn. */
    private fun ReceivedSignal.untraced() = if (this is ReceivedSignal.Span) copy(traceId = "") else this

    private fun nameOf(signal: ReceivedSignal): String = when (signal) {
        is ReceivedSignal.Span -> signal.name
        is ReceivedSignal.Counter -> signal.name
        is ReceivedSignal.Distribution -> signal.name
        is ReceivedSignal.Gauge -> signal.name
        is ReceivedSignal.Log -> signal.message
    }

    /**
     * Ein Span mit `parent` liegt im Trace des Elternteils, einer ohne im laufenden Kontext, einer ohne beides in einem
     * neuen, von den anderen verschiedenen Trace.
     */
    private fun spansFollowParentOrRunningContext(subject: ObservabilitySubject) = with(subject) {
        val child = port.startSpan(SpanStart("contract.child", parent, spanAttributes))
        child.end("ok")
        inRunningContext {
            val current = port.currentTraceContext()
            oracle(current != null && traceId(current) == traceId(running)) {
                "currentTraceContext liefert $current im laufenden Kontext $running"
            }
            port.startSpan(SpanStart("contract.running", null, spanAttributes)).end("ok")
        }
        port.startSpan(SpanStart("contract.fresh", null, spanAttributes)).end("ok")
        val spans = exported().filterIsInstance<ReceivedSignal.Span>().associateBy { it.name }
        oracle(spans["contract.child"]?.traceId == traceId(parent)) {
            "der Span mit parent liegt im Trace ${spans["contract.child"]?.traceId} statt ${traceId(parent)}"
        }
        oracle(spans["contract.running"]?.traceId == traceId(running)) {
            "der Span ohne parent liegt im Trace ${spans["contract.running"]?.traceId} statt ${traceId(running)}"
        }
        val fresh = spans["contract.fresh"]?.traceId
        oracle(!fresh.isNullOrEmpty() && fresh != traceId(parent) && fresh != traceId(running)) {
            "der Span ohne parent und ohne laufenden Kontext liegt im Trace $fresh statt in einem neuen"
        }
    }

    /** Der Block prüft den Adapter. Allein eine Ausnahme des Kontextmittels selbst ist ein Fehler des Aufbaus. */
    private fun ObservabilitySubject.inRunningContext(body: () -> Unit) {
        var observation: Result<Unit>? = null
        val context = runCatching {
            fixtureCall { withCurrentContext(running) { observation = runCatching(body) } }
        }
        observation?.getOrThrow()
        context.getOrThrow()
        if (observation == null) throw ContractError("withCurrentContext führt den Block nicht aus")
    }

    /** Empfänger nicht erreichbar und Puffer voll: keine Ausnahme, keine Blockade. */
    private fun neverThrowsOrBlocks(subject: ObservabilitySubject) = with(subject) {
        duringOutage(receiver::setReachable) {
            val signals = bufferCapacity * 2 + 1
            val emission = Background(timing) {
                repeat(signals) { n ->
                    port.count("blf.events.rejected", 1, attributes)
                    port.record("blf.object.command.duration", n.toDouble(), attributes)
                    port.log(LogEntry(LogLevel.INFO, Instant.EPOCH, "contract entry", attributes))
                    port.startSpan(SpanStart("contract.span", null, spanAttributes)).end("ok")
                    port.gauge("blf.recalculation.pending") { emptyList() }.unregister()
                }
                fixtureCall { export() }
            }
            emission.outcomeWhileHeld("der Port blockiert bei vollem Puffer").getOrThrow()
        }
    }

    /** `read` steigt ohne weiteren Aufruf: steigender Wert; wirft `read`, fehlt allein dieser Wert. */
    private fun readsGaugesAtTheExportInterval(subject: ObservabilitySubject) = with(subject) {
        val level = AtomicLong(1)
        val failing = AtomicReference(true)
        port.gauge("blf.archive.pending.age") { listOf(Sample(level.get().toDouble())) }
        port.gauge("blf.audit.checkpoint.age") { if (failing.get()) error("read scheitert") else listOf(Sample(1.0)) }
        port.gauge("iam.access.due.age") { listOf(Sample(STEADY)) }
        val reads = AtomicInteger()
        val registration = port.gauge("iam.source.due.age") { reads.incrementAndGet(); listOf(Sample(STEADY)) }
        val first = gauges(exported())
        oracle(first["blf.archive.pending.age"].orEmpty().isNotEmpty()) { "kein Wert des Momentwerts am Empfänger" }
        level.set(RISEN.toLong())
        val second = gauges(exported())
        val rising = second["blf.archive.pending.age"].orEmpty()
        oracle(rising.isNotEmpty() && rising.sorted() == rising && rising.last() == RISEN) {
            "Werte des Momentwerts nach dem Anstieg von read: $rising"
        }
        val steady = second["iam.access.due.age"].orEmpty()
        oracle(steady.isNotEmpty() && steady.all { it == STEADY }) { "der Wert eines anderen Momentwerts: $second" }
        oracle("blf.audit.checkpoint.age" !in second) { "der Wert des scheiternden read steht am Empfänger: $second" }
        failing.set(false)
        val third = gauges(exported())
        oracle(third["blf.audit.checkpoint.age"].orEmpty().let { it.isNotEmpty() && it.all { v -> v == 1.0 } }) {
            "nach dem Abruf ohne Fehler fehlt der Wert: $third"
        }
        oracle(reads.get() > 0) { "read des Momentwerts wird nie abgerufen" }
        registration.unregister()
        val calls = reads.get()
        exported()
        oracle(reads.get() == calls) { "nach unregister ruft der Adapter read weiter ab" }
        oracle(runCatching { registration.unregister() }.isSuccess) { "das zweite unregister wirft" }
    }

    private fun gauges(signals: List<ReceivedSignal>): Map<String, List<Double>> =
        signals.filterIsInstance<ReceivedSignal.Gauge>().groupBy({ it.name }, { it.value })

    private const val COUNT_DELTA = 3L
    private const val DURATION = 0.25
    private const val GAUGE_VALUE = 7.0
    private const val STEADY = 5.0
    private const val RISEN = 3.0
}
