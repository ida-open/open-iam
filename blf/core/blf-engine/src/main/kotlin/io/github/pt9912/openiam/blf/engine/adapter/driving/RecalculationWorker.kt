package io.github.pt9912.openiam.blf.engine.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Neuberechnung im Prozess der Anwendung (SPEC-026, SPEC-279 Nr. 2 d)): [threads] Fäden rufen
 * je eine Gruppe Aktivierungsaufträge und Neuberechnungen für `ALL_TENANTS` ab. Genau ein Faden übernimmt je
 * [catchupInterval] das Nachholen offener Urheber (SPEC-419), beginnend beim Start. Ist [events] gebunden, ruft
 * jeder Faden je Durchlauf auch `EVENT_PROCESSING` ab (SPEC-492 Nr. 6). Die Fäden warten [idleWait], wenn keine weitere
 * Arbeit fällig ist (mehr als 0; ein anderer Wert weist der Bau mit `IllegalArgumentException` ab). Ein Fehler eines
 * Aufrufs hält den Faden nicht an; der letzte steht in [lastFailure].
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
    private val running = mutableListOf<Thread>()
    private val nextCatchup = AtomicLong()

    @Volatile
    private var stopped = false

    val lastFailure = AtomicReference<Throwable?>(null)

    init {
        require(threads >= 1) { "threads ist mindestens 1 (SPEC-511)" }
        require(!idleWait.isNegative && !idleWait.isZero) { "idleWait ist mehr als 0 (SPEC-512)" }
        require(catchupInterval >= Duration.ofSeconds(1)) { "catchupInterval ist mindestens 1 s (SPEC-419)" }
    }

    @Synchronized
    fun start(): RecalculationWorker {
        check(running.isEmpty()) { "der Worker läuft schon" }
        stopped = false
        nextCatchup.set(System.nanoTime())
        repeat(threads) { index ->
            running += Thread(::loop, "recalculation-$index").apply {
                isDaemon = true
                start()
            }
        }
        return this
    }

    private fun loop() {
        while (!stopped) {
            val moreActivations = activation?.let { run(it, BackgroundWork.RULE_ACTIVATION) } ?: false
            val moreCatchup = runCatchup()
            val moreEvents = events?.let { run(it, BackgroundWork.EVENT_PROCESSING) } ?: false
            val moreRecalculations = run(port, BackgroundWork.RECALCULATION)
            if (!moreActivations && !moreCatchup && !moreEvents && !moreRecalculations) {
                try {
                    Thread.sleep(idleWait)
                } catch (interrupted: InterruptedException) {
                    Thread.currentThread().interrupt()
                    return
                }
            }
        }
    }

    private fun runCatchup(): Boolean {
        val workPort = catchup ?: return false
        val now = System.nanoTime()
        val due = nextCatchup.get()
        if (now - due < 0 || !nextCatchup.compareAndSet(due, now + catchupInterval.toNanos())) return false
        val more = run(workPort, BackgroundWork.RECALCULATION_CATCHUP)
        if (more) nextCatchup.set(System.nanoTime())
        return more
    }

    private fun run(workPort: BackgroundWorkPort, work: BackgroundWork): Boolean = try {
        workPort.runDue(work, WorkScope.AllTenants).more
    } catch (failure: RuntimeException) {
        lastFailure.set(failure)
        false
    }

    /** Hält die Fäden an und wartet, bis jeder seinen laufenden Aufruf beendet hat. */
    @Synchronized
    override fun close() {
        stopped = true
        running.forEach { it.interrupt() }
        running.forEach { it.join() }
        running.clear()
    }

    companion object {
        /** `RECALCULATION_WORKER_THREADS` (SPEC-511): Fäden je Replikat. */
        const val RECALCULATION_WORKER_THREADS = 1

        /** `EVENT_CAUSES_CLEANUP_INTERVAL` (SPEC-419), auch für das Nachholen. */
        val EVENT_CAUSES_CLEANUP_INTERVAL: Duration = Duration.ofHours(1)

        /** `RECALCULATION_IDLE_WAIT` (SPEC-512): Wartezeit, wenn nichts fällig ist. */
        val RECALCULATION_IDLE_WAIT: Duration = Duration.ofSeconds(1)
    }
}
