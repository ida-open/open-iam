package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Der Scanner sieht die Eingaben am Port vor der Puffergrenze des Testadapters. Bei Momentwerten erfasst er
 * den Namen bei der Anmeldung und sämtliche Messwerte jedes Abrufs durch den Adapter. [received] zeigt die
 * tatsächlich ausgelieferten Signale des Adapters.
 */
internal class PseudonymSignals(private val adapter: MemoryObservability = MemoryObservability(null)) :
    ObservabilityPort by adapter, AutoCloseable by adapter {
    private val inputs = ConcurrentLinkedQueue<String>()

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        inputs.add("$name $delta $attributes")
        adapter.count(name, delta, attributes)
    }

    override fun record(name: String, value: Double, attributes: Map<String, String>) {
        inputs.add("$name $value $attributes")
        adapter.record(name, value, attributes)
    }

    override fun log(entry: LogEntry) {
        inputs.add(entry.toString())
        adapter.log(entry)
    }

    override fun gauge(name: String, read: () -> List<Sample>) = adapter.gauge(name.also { inputs.add(it) }) {
        read().also { samples -> samples.forEach { inputs.add(it.toString()) } }
    }

    override fun startSpan(span: SpanStart): Span {
        inputs.add(span.toString())
        val active = adapter.startSpan(span)
        return object : Span by active {
            override fun end(result: String) {
                inputs.add(result)
                active.end(result)
            }
        }
    }

    fun export() = adapter.export()

    fun received() = adapter.received()

    fun captured(): List<String> = inputs.toList()
}
