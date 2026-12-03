package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ProcessAdvance
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.testing.ProcessEngineFixture
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/**
 * Engine im Speicher: Was `wake` annimmt, steht in [accepted] und übersteht [restart]; ein Worker ruft `advance` des
 * Ersatzes, nach `WAIT` nach `delay`, nach einer Ausnahme nach kurzer Wartezeit und ohne Höchstzahl.
 */
class MemoryProcessEngine(private val steps: ProcessStepPort, private val defect: EngineDefect?) :
    ProcessExecution, ProcessEngineFixture {
    private class Entry(val ref: ProcessExecutionRef, var dueAtMillis: Long, var failures: Int = 0)

    private val accepted = HashMap<UUID, Entry>()
    private val scheduled = HashMap<UUID, ScheduledFuture<*>>()
    private var worker: ScheduledExecutorService = newWorker()

    @Volatile
    private var reachable = true

    private fun newWorker(): ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor {
        Thread(it).apply { isDaemon = true }
    }

    private fun now() = System.nanoTime() / NANOS_PER_MILLI

    @Synchronized
    override fun wake(execution: ProcessExecutionRef) {
        if (unreachable(EngineDefect.WAKE_SWALLOWS_UNREACHABLE)) return
        val existing = accepted[execution.instanceId]
        val waiting = existing != null && existing.dueAtMillis > now()
        if (defect == EngineDefect.WAKE_IGNORED_WHILE_WAITING && waiting) return
        val entry = existing ?: Entry(execution, now()).also { accepted[execution.instanceId] = it }
        entry.dueAtMillis = now()
        schedule(execution.instanceId, 0)
    }

    @Synchronized
    override fun cancel(execution: ProcessExecutionRef) {
        if (unreachable(EngineDefect.CANCEL_SWALLOWS_UNREACHABLE)) return
        val known = accepted[execution.instanceId] != null
        check(known || defect != EngineDefect.CANCEL_UNKNOWN_FAILS) { "Ausführung unbekannt" }
        if (defect == EngineDefect.CANCEL_KEEPS_RUNNING) return
        accepted.remove(execution.instanceId)
        scheduled.remove(execution.instanceId)?.cancel(false)
    }

    /** Wahr, wenn die Engine nicht erreichbar ist und [swallowing] den Fehler verschluckt; sonst wirft sie. */
    private fun unreachable(swallowing: EngineDefect): Boolean {
        if (reachable) return false
        check(defect == swallowing) { "Engine nicht erreichbar" }
        return true
    }

    @Synchronized
    override fun restart() {
        scheduled.values.forEach { it.cancel(false) }
        scheduled.clear()
        worker.shutdownNow()
        worker = newWorker()
        if (defect == EngineDefect.RESTART_LOSES_EXECUTIONS) accepted.clear()
        accepted.values.forEach { schedule(it.ref.instanceId, maxOf(0L, it.dueAtMillis - now())) }
    }

    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    private fun schedule(instanceId: UUID, delayMillis: Long) {
        scheduled.remove(instanceId)?.cancel(false)
        scheduled[instanceId] = worker.schedule({ run(instanceId) }, delayMillis, TimeUnit.MILLISECONDS)
    }

    private fun run(instanceId: UUID) {
        val entry = synchronized(this) { accepted[instanceId] } ?: return
        val outcome = runCatching { steps.advance(entry.ref) }
        synchronized(this) {
            if (accepted[instanceId] !== entry) return
            outcome.fold({ answered(entry, it) }, { failed(entry) })
        }
    }

    private fun failed(entry: Entry) {
        entry.failures++
        if (defect == EngineDefect.ABANDONS_AFTER_FAILURES && entry.failures >= MAX_FAILURES) {
            accepted.remove(entry.ref.instanceId)
        } else {
            entry.dueAtMillis = now() + RETRY_MILLIS
            schedule(entry.ref.instanceId, RETRY_MILLIS)
        }
    }

    private fun answered(entry: Entry, answer: ProcessAdvance) {
        entry.failures = 0
        val id = entry.ref.instanceId
        when (answer.next) {
            ProcessNext.CONTINUE -> schedule(id, 0)
            ProcessNext.WAIT -> waitFor(entry, answer)
            ProcessNext.DONE ->
                if (defect == EngineDefect.CALLS_AFTER_DONE) schedule(id, RETRY_MILLIS) else accepted.remove(id)
        }
    }

    private fun waitFor(entry: Entry, answer: ProcessAdvance) {
        val delay = if (defect == EngineDefect.WAIT_WITHOUT_DELAY) 0 else answer.delay?.toMillis() ?: return
        entry.dueAtMillis = now() + delay
        schedule(entry.ref.instanceId, delay)
    }

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
        const val RETRY_MILLIS = 5L
        const val MAX_FAILURES = 10
    }
}
