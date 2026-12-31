package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch

/** Fehler gezielt nur bei der Meldung des Aufschubs. Der Worker hat eine eigene Logzeile. */
internal class WorkerSignals(
    private val point: String = "", private val problem: Throwable? = null,
) : ObservabilityPort by MemoryObservability(null) {
    val reports = CopyOnWriteArrayList<String>()
    val tenants = CopyOnWriteArrayList<String>()
    val lines = CopyOnWriteArrayList<LogEntry>()
    val reported = CountDownLatch(1)
    private val readers = ConcurrentHashMap<() -> List<Sample>, String>()

    override fun count(name: String, delta: Long, attributes: Map<String, String>) {
        if (name.endsWith(".work.tenant.failed")) tenants += name
        if (name == "blf.process.step.deferred") signal("count")
    }

    override fun log(entry: LogEntry) {
        if (entry.message == "Prozessschritt wird ohne Versuch wiederholt") signal("log")
        if (entry.message == "Hintergrundarbeit im Mandanten gescheitert") tenants += "log"
        if ("error" in entry.fields) {
            lines += entry
            reported.countDown()
        }
    }

    override fun gauge(name: String, read: () -> List<Sample>): Registration {
        readers[read] = name
        return Registration { readers.remove(read) }
    }

    fun values() = readers.flatMap { (read, name) -> read().map { name to it } }

    private fun signal(name: String) {
        reports += name
        if (name == point && problem != null) throw problem
    }
}
