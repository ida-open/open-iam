package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ProcessAdvance
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.ProcessEngineFixture
import io.github.pt9912.openiam.blf.testing.ScriptedStepPort
import java.time.Duration
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Engine im Speicher: Was `wake` annimmt, steht in [accepted] und übersteht [restart]; ein Worker ruft `advance` des
 * Ersatzes, nach `WAIT` nach `delay`, nach einer Ausnahme nach kurzer Wartezeit und ohne Höchstzahl. Mit
 * [duplicateCalls] ruft der Worker `advance` je Lauf zweimal (SPEC-454 Nr. 5: Doppelte schaden nicht); er wertet die
 * erste Antwort. [close] beendet den Worker. Fälligkeiten und Warten des Workers stehen auf [clock]; jeder Aufruf
 * kostet [STEP] auf ihr, sodass auch eine Folge von Aufrufen ohne Wartezeit die Uhr vorstellt.
 */
class MemoryProcessEngine(
    private val steps: ProcessStepPort,
    private val defect: EngineDefect?,
    private val duplicateCalls: Boolean = false,
    private val clock: ContractClock = ContractClock.wall(),
) : ProcessExecution, ProcessEngineFixture, AutoCloseable {
    private class Entry(val ref: ProcessExecutionRef, var dueAtMillis: Long, var failures: Int = 0)

    /** Ein Worker: Er ruft die fälligen Ausführungen aus [scheduled], bis [stopped] gesetzt ist. */
    private inner class Worker {
        @Volatile
        var stopped = false

        init {
            clock.start(THREAD_NAME, ::loop)
        }

        fun stop() {
            stopped = true
            clock.changed()
        }

        private fun loop() {
            while (!stopped) {
                val (seen, next) = synchronized(this@MemoryProcessEngine) {
                    generation to scheduled.entries.minByOrNull { it.value }?.toPair()
                }
                val wait = next?.let { it.second - now() }
                if (wait == null || wait > 0) {
                    clock.awaitUntil(wait?.let(Duration::ofMillis) ?: FOREVER) { stopped || changedSince(seen) }
                } else {
                    clock.awaitUntil(STEP) { stopped }
                    if (claim(next.first, next.second)) run(next.first)
                }
            }
        }

        private fun changedSince(seen: Long) = synchronized(this@MemoryProcessEngine) { generation != seen }

        /** Nimmt die Fälligkeit aus [scheduled]; ein beendeter Worker nimmt nichts, auch keine gleich fällige neue. */
        private fun claim(instanceId: UUID, due: Long): Boolean = synchronized(this@MemoryProcessEngine) {
            if (stopped || scheduled[instanceId] != due) return false
            scheduled.remove(instanceId)
            generation++
            true
        }
    }

    private val accepted = HashMap<UUID, Entry>()

    /** Fällige Aufrufe je Ausführung mit dem Zeitpunkt in Millisekunden der Uhr. */
    private val scheduled = HashMap<UUID, Long>()
    private var generation = 0L
    private var worker = Worker()

    @Volatile
    private var reachable = true

    @Synchronized
    override fun close() {
        unschedule()
        worker.stop()
    }

    private fun now() = clock.nanoTime() / NANOS_PER_MILLI

    @Synchronized
    override fun wake(execution: ProcessExecutionRef) {
        if (!reachable && defect == EngineDefect.WAKE_ERROR_ON_UNREACHABLE) {
            throw AssertionError("wake bei nicht erreichbarer Engine")
        }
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
        if (!reachable && defect == EngineDefect.CANCEL_ERROR_ON_UNREACHABLE) {
            throw AssertionError("cancel bei nicht erreichbarer Engine")
        }
        if (unreachable(EngineDefect.CANCEL_SWALLOWS_UNREACHABLE)) return
        val known = accepted[execution.instanceId] != null
        check(known || defect != EngineDefect.CANCEL_UNKNOWN_FAILS) { "Ausführung unbekannt" }
        if (!known && defect == EngineDefect.CANCEL_UNKNOWN_ENDS_OTHERS) {
            unschedule()
            accepted.clear()
        }
        if (defect == EngineDefect.CANCEL_KEEPS_RUNNING) return
        accepted.remove(execution.instanceId)
        if (scheduled.remove(execution.instanceId) != null) changed()
    }

    /** Wahr, wenn die Engine nicht erreichbar ist und [swallowing] den Fehler verschluckt; sonst wirft sie. */
    private fun unreachable(swallowing: EngineDefect): Boolean {
        if (reachable) return false
        check(defect == swallowing) { "Engine nicht erreichbar" }
        return true
    }

    @Synchronized
    override fun restart() {
        unschedule()
        worker.stop()
        worker = Worker()
        if (defect == EngineDefect.RESTART_LOSES_EXECUTIONS) accepted.clear()
        accepted.values.forEach { schedule(it.ref.instanceId, maxOf(0L, it.dueAtMillis - now())) }
    }

    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    private fun unschedule() {
        scheduled.clear()
        changed()
    }

    private fun schedule(instanceId: UUID, delayMillis: Long) {
        scheduled[instanceId] = now() + delayMillis
        changed()
    }

    private fun changed() {
        generation++
        clock.changed()
    }

    private fun run(instanceId: UUID) {
        val entry = synchronized(this) { accepted[instanceId] } ?: return
        val duplicate = if (duplicateCalls) startDuplicate(entry.ref) else null
        val outcome = runCatching { steps.advance(entry.ref) }
        duplicate?.let { clock.awaitUntil(JOIN) { it.get() } }
        synchronized(this) {
            if (accepted[instanceId] !== entry) return
            outcome.fold({ answered(entry, it) }, { failed(entry) })
        }
    }

    /**
     * Der zweite, gleichzeitige Aufruf derselben Ausführung. Ein [ScriptedStepPort] hält den Schritt, bis beide
     * Aufrufe eintrafen, sodass keiner nach der Antwort des anderen kommt. Das Ergebnis wird wahr, wenn der Aufruf
     * zurückkam.
     */
    private fun startDuplicate(ref: ProcessExecutionRef): AtomicBoolean {
        val scripted = steps as? ScriptedStepPort
        val base = scripted?.arrivals(ref.instanceId) ?: 0
        scripted?.duringStep = { id, _ -> clock.awaitUntil(GATE) { scripted.arrivals(id) >= base + 2 } }
        val returned = AtomicBoolean()
        clock.start(THREAD_NAME) {
            runCatching { steps.advance(ref) }
            returned.set(true)
        }
        return returned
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
        val delay = when {
            defect == EngineDefect.IGNORES_DELAY -> 0
            answer.delay == null && defect == EngineDefect.WAIT_WITHOUT_DELAY_AWAITS_WAKE -> return
            else -> answer.delay?.toMillis() ?: ENGINE_WAIT_MILLIS
        }
        entry.dueAtMillis = now() + delay
        schedule(entry.ref.instanceId, delay)
    }

    private companion object {
        const val THREAD_NAME = "memory-engine-worker"
        const val NANOS_PER_MILLI = 1_000_000L
        const val RETRY_MILLIS = 5L
        val STEP: Duration = Duration.ofMillis(1)
        const val ENGINE_WAIT_MILLIS = 20L
        const val MAX_FAILURES = 10
        val JOIN: Duration = Duration.ofSeconds(2)
        val GATE: Duration = Duration.ofMillis(500)
        val FOREVER: Duration = Duration.ofDays(1)
    }
}
