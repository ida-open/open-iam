package io.github.pt9912.openiam.blf.engine.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.WorkerLoop
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Neuberechnung im Prozess der Anwendung (SPEC-026, SPEC-279 Nr. 2 d)): [threads] Fäden rufen
 * je eine Gruppe Aktivierungsaufträge und Neuberechnungen für `ALL_TENANTS` ab. Genau ein Faden übernimmt je
 * [catchupInterval] das Nachholen offener Urheber (SPEC-419), beginnend beim Start. Ist [events] gebunden, ruft
 * jeder Faden je Durchlauf auch `EVENT_PROCESSING` ab (SPEC-492 Nr. 6). Die Fäden warten [idleWait], wenn keine weitere
 * Arbeit fällig ist (mehr als 0; ein anderer Wert weist der Bau mit `IllegalArgumentException` ab). Die letzte Ausnahme
 * steht in [lastFailure]. Einen Error behandelt [errors].
 */
class RecalculationWorker(
    private val port: BackgroundWorkPort,
    private val threads: Int = RECALCULATION_WORKER_THREADS,
    private val idleWait: Duration = RECALCULATION_IDLE_WAIT,
    private val activation: BackgroundWorkPort? = null,
    private val catchup: BackgroundWorkPort? = null,
    private val catchupInterval: Duration = EVENT_CAUSES_CLEANUP_INTERVAL,
    private val events: BackgroundWorkPort? = null,
) : AutoCloseable {
    private val running = WorkerLoop()
    val errors get() = running.errors
    private val pace = BackgroundWork.entries.associateWith {
        RetryPace(if (it == BackgroundWork.RECALCULATION_CATCHUP) catchupInterval else idleWait)
    }

    val lastFailure = AtomicReference<Throwable?>(null)

    init {
        require(threads >= 1) { "threads ist mindestens 1 (SPEC-511)" }
        require(!idleWait.isNegative && !idleWait.isZero) { "idleWait ist mehr als 0 (SPEC-512)" }
        require(catchupInterval >= Duration.ofSeconds(1)) { "catchupInterval ist mindestens 1 s (SPEC-419)" }
    }

    fun start(): RecalculationWorker = synchronized(running) {
        running.open()
        pace.values.forEach { it.reset() }
        repeat(threads) { launch("recalculation-$it") }
        this
    }

    private fun launch(name: String, before: Thread? = null) {
        if (before != null && !running.pause(idleWait)) return
        synchronized(running) {
            if (before != null && !running.active()) return
            val next = Thread({ if (running.ready(before)) loop() }, name).apply { isDaemon = true }
            running.register(next, before)
            next.start()
        }
    }

    private fun loop() {
        while (running.active()) {
            val moreActivations = activation?.let { run(it, BackgroundWork.RULE_ACTIVATION) } ?: false
            val moreCatchup = catchup?.let { run(it, BackgroundWork.RECALCULATION_CATCHUP) } ?: false
            val moreEvents = events?.let { run(it, BackgroundWork.EVENT_PROCESSING) } ?: false
            val moreRecalculations = run(port, BackgroundWork.RECALCULATION)
                ?: return launch(Thread.currentThread().name, Thread.currentThread())
            if (!moreActivations && !moreCatchup && !moreEvents && !moreRecalculations) {
                val delay = pace.filterKeys { errors.allowed(it.name) }.values
                    .fold(idleWait) { wait, work -> work.shorten(wait) }
                if (!running.pause(delay)) return
            }
        }
    }

    /** Null verlangt den Wechsel des Fadens nach einem gezählten Fehler der Neuberechnung. */
    private fun run(workPort: BackgroundWorkPort, work: BackgroundWork): Boolean? {
        if (!running.active() || !errors.allowed(work.name)) return false
        val timing = pace.getValue(work)
        val call = timing.begin(work == BackgroundWork.RECALCULATION_CATCHUP) ?: return false
        val more = try {
            val result = errors.run(work.name, running::halt) { workPort.runDue(work, WorkScope.AllTenants) }
            if (result == null && work == BackgroundWork.RECALCULATION && errors.allowed(work.name)) {
                timing.finish(call, null, replace = true)
                return null
            }
            result?.more
        } catch (failure: RuntimeException) {
            lastFailure.set(failure)
            null
        }
        timing.finish(call, more)
        return more == true
    }

    /** Hält die Fäden an und wartet, bis jeder seinen laufenden Aufruf beendet hat. */
    override fun close() = running.close()

    companion object {
        /** `RECALCULATION_WORKER_THREADS` (SPEC-511): Fäden je Replikat. */
        const val RECALCULATION_WORKER_THREADS = 1

        /** `EVENT_CAUSES_CLEANUP_INTERVAL` (SPEC-419), auch für das Nachholen. */
        val EVENT_CAUSES_CLEANUP_INTERVAL: Duration = Duration.ofHours(1)

        /** `RECALCULATION_IDLE_WAIT` (SPEC-512): Wartezeit, wenn nichts fällig ist. */
        val RECALCULATION_IDLE_WAIT: Duration = Duration.ofSeconds(1)
    }
}
