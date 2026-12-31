package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.WorkResult
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Je Replikat eine Sperre über alle seine Worker, mit einem Momentwert je angehaltener Arbeit (SPEC-486 Nr. 5 c)).
 * Ausschließlich ein Neustart des Replikats ersetzt sie. [close] beendet die Messung, die Sperre bleibt.
 */
class HaltedWork : AutoCloseable {
    private val halted = ConcurrentHashMap.newKeySet<String>()
    private val gauges = mutableListOf<Registration>()
    private var closed = false

    internal fun allows(work: String) = work !in halted

    /** Der erste Aufruf je Arbeit meldet den Wert über [log] an, bis [close] einmal. */
    @Synchronized
    internal fun halt(work: String, metric: String, log: FrameworkLog?) {
        if (!halted.add(work) || closed || log == null) return
        runCatching { gauges += log.gauge(metric) { listOf(Sample(1.0, mapOf("work" to work))) } }
    }

    @Synchronized
    override fun close() {
        closed = true
        gauges.forEach { it.unregister() }
        gauges.clear()
    }
}

/**
 * Fehlergrenze genau eines Workers (SPEC-486 Nr. 5). Die Komposition bindet [bind] vor dem Start.
 * Ohne Bindung hat der Worker seine eigene Sperre und keinen Rückruf.
 */
class WorkerErrors(
    private val metric: String = "blf.work.halted",
    private val fallback: System.Logger = System.getLogger("blf.worker"),
) {
    private var replica = HaltedWork()
    private var log: FrameworkLog? = null
    private var onFatal: ((VirtualMachineError) -> Unit)? = null
    private val fatal = AtomicBoolean()
    @Volatile
    private var used = false

    @Synchronized
    fun bind(replica: HaltedWork, log: FrameworkLog, onFatal: ((VirtualMachineError) -> Unit)? = null) {
        check(!used && this.log == null)
        this.replica = replica
        this.log = log
        this.onFatal = onFatal
    }

    @Synchronized
    fun open() {
        check(!fatal.get()) { "Der Worker ist nach einem VM-Fehler beendet" }
        used = true
    }

    fun allowed(work: String) = !fatal.get() && replica.allows(work)

    /** Null bei ausgelassenem Aufruf oder Error. Nur für eine weiter zugelassene Arbeit gilt Nr. 5 b). */
    fun run(work: String, stop: () -> Unit, call: () -> WorkResult): WorkResult? {
        used = true
        if (!allowed(work)) return null
        return WorkFailure.observe<WorkResult?>({ failure, counted ->
            if (failure is VirtualMachineError) {
                val first = fatal.compareAndSet(false, true)
                if (first) runCatching(stop)
                report(work, "VIRTUAL_MACHINE_ERROR")
                if (first) runCatching { onFatal?.invoke(failure) }
            } else {
                if (!counted) replica.halt(work, metric, log)
                report(work, "ERROR")
            }
            null
        }, call)
    }

    /** Die Zeile erhält ausschließlich die beiden festen Felder, auch ohne Adapter. */
    private fun report(work: String, kind: String) {
        runCatching {
            val fields = mapOf("operation" to work, "error" to kind)
            log?.log(LogLevel.ERROR, MESSAGE, fields)
                ?: fallback.log(System.Logger.Level.ERROR, "$MESSAGE operation=$work error=$kind")
        }
    }

    private companion object {
        const val MESSAGE = "Hintergrundarbeit mit Fehler beendet"
    }
}
