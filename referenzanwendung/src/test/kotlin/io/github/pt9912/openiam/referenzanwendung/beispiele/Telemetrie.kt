package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TraceContext
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.CopyOnWriteArrayList

/** Was der Empfänger erhält. */
sealed interface Signal {
    class Zaehler(val name: String, val anzahl: Long, val attribute: Map<String, String>) : Signal
    class Verteilung(val name: String, val wert: Double, val attribute: Map<String, String>) : Signal
    class Momentwert(val name: String, val wert: Sample) : Signal
    class Eintrag(val eintrag: LogEntry) : Signal

    /** [kontext] ist der Kontext des Spans, [eltern] der übergeordnete; ohne ihn beginnt hier der Trace. */
    class Abschnitt(
        val start: SpanStart, val kontext: TraceContext, val eltern: TraceContext?,
        val beginn: Instant, val ende: Instant, val ergebnis: String,
    ) : Signal
}

/** Beispiel: Puffer mit fester Größe vor dem [empfaenger], der wirft, wenn er nicht erreichbar ist. */
class Signalpuffer(plaetze: Int, private val empfaenger: (Signal) -> Unit) {
    private val wartend = ArrayBlockingQueue<Signal>(plaetze)

    /** Kehrt sofort zurück. Ist der Puffer voll, entfällt das Signal. */
    fun annehmen(signal: Signal) {
        wartend.offer(signal)
    }

    /** Sendet, was wartet; scheitert der Empfänger, bleibt der Rest für den nächsten Aufruf. */
    @Synchronized
    fun senden() {
        repeat(wartend.size) {
            if (runCatching { empfaenger(wartend.peek()) }.isFailure) return
            wartend.poll()
        }
    }
}

/** Beispiel: eigene Umsetzung des Ports. Rufen Sie [exportieren] regelmäßig in einem eigenen Faden auf. */
class GepufferteTelemetrie(private val puffer: Signalpuffer, private val uhr: Clock) : ObservabilityPort {
    private val momentwerte = CopyOnWriteArrayList<Momentwert>()
    private val laufend = ThreadLocal<TraceContext?>()

    fun exportieren() {
        puffer.senden()
        for (momentwert in momentwerte) {
            momentwert.lesen().forEach { puffer.annehmen(Signal.Momentwert(momentwert.name, it)) }
        }
        puffer.senden()
    }

    /** Führt [arbeit] mit [kontext] als laufendem Kontext aus. */
    fun imKontext(kontext: TraceContext, arbeit: () -> Unit) {
        val vorher = laufend.get()
        laufend.set(kontext)
        try {
            arbeit()
        } finally {
            laufend.set(vorher)
        }
    }

    override fun count(name: String, delta: Long, attributes: Map<String, String>) =
        puffer.annehmen(Signal.Zaehler(name, delta, attributes))

    override fun record(name: String, value: Double, attributes: Map<String, String>) =
        puffer.annehmen(Signal.Verteilung(name, value, attributes))

    override fun log(entry: LogEntry) = puffer.annehmen(Signal.Eintrag(entry))

    override fun gauge(name: String, read: () -> List<Sample>): Registration {
        val momentwert = Momentwert(name, read)
        momentwerte += momentwert
        return Registration {
            momentwert.beenden()
            momentwerte -= momentwert
        }
    }

    override fun currentTraceContext(): TraceContext? = laufend.get()

    override fun startSpan(span: SpanStart): Span {
        val eltern = (span.parent ?: laufend.get())?.takeIf { TRACEPARENT.matches(it.traceparent) }
        val trace = eltern?.traceparent?.split('-')?.get(1) ?: hex()
        val kontext = TraceContext("00-$trace-${hex().take(SPAN_ZEICHEN)}-01", eltern?.tracestate)
        val beginn = uhr.now()
        return object : Span {
            override fun context() = kontext

            override fun end(result: String) =
                puffer.annehmen(Signal.Abschnitt(span, kontext, eltern, beginn, uhr.now(), result))
        }
    }

    private fun hex() = UUID.randomUUID().toString().replace("-", "")

    /** Nach [beenden] beginnt kein Abruf mehr; ein laufender endet vorher. */
    private class Momentwert(val name: String, private val abruf: () -> List<Sample>) {
        private var aktiv = true

        /** Scheitert der Abruf, entfallen die Werte dieses Durchgangs. */
        @Synchronized
        fun lesen(): List<Sample> = if (aktiv) runCatching(abruf).getOrDefault(emptyList()) else emptyList()

        @Synchronized
        fun beenden() {
            aktiv = false
        }
    }

    private companion object {
        val TRACEPARENT = Regex("[0-9a-f]{2}-[0-9a-f]{32}-[0-9a-f]{16}-[0-9a-f]{2}.*")
        const val SPAN_ZEICHEN = 16
    }
}
