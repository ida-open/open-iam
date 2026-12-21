package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker für `PROCESS_ABORT`, `PROCESS_STEP` ohne Adapter, `PROCESS_WAKE` mit Adapter sowie `PROCESS_CLEANUP`
 * (SPEC-454, SPEC-486). Er bearbeitet alle Mandanten und wartet bei leerer Arbeit [idleWait].
 * Den letzten Fehler eines Aufrufs hält [lastFailure].
 */
class ProcessWorker(
    private val port: BackgroundWorkPort,
    private val idleWait: Duration = Duration.ofSeconds(1),
    private val withAdapter: Boolean = false,
    private val cleanupInterval: Duration = Duration.ofHours(1),
) : AutoCloseable {
    private var thread: Thread? = null

    @Volatile
    private var stopped = false

    val lastFailure = AtomicReference<Throwable?>(null)

    init {
        require(!idleWait.isNegative && !idleWait.isZero) { "idleWait ist mehr als 0" }
        require(cleanupInterval >= Duration.ofSeconds(1)) { "EVENT_CAUSES_CLEANUP_INTERVAL ist mindestens eine Sekunde" }
    }

    @Synchronized
    fun start(): ProcessWorker {
        check(thread == null) { "der Worker läuft schon" }
        stopped = false
        thread = Thread(::loop, "process-step").apply {
            isDaemon = true
            start()
        }
        return this
    }

    private fun loop() {
        val activity = if (withAdapter) BackgroundWork.PROCESS_WAKE else BackgroundWork.PROCESS_STEP
        var nextCleanup = System.nanoTime()
        while (!stopped) {
            val now = System.nanoTime()
            val moreCleanup = if (now - nextCleanup >= 0L) {
                val more = run(BackgroundWork.PROCESS_CLEANUP)
                if (!more) nextCleanup = now + cleanupInterval.toNanos()
                more
            } else {
                false
            }
            val moreAborts = run(BackgroundWork.PROCESS_ABORT)
            val more = run(activity) || moreCleanup || moreAborts
            if (!more) {
                try {
                    Thread.sleep(idleWait.toMillis())
                } catch (interrupted: InterruptedException) {
                    return
                }
            }
        }
    }

    private fun run(work: BackgroundWork): Boolean = try {
        port.runDue(work, WorkScope.AllTenants).more
    } catch (failure: RuntimeException) {
        lastFailure.set(failure)
        false
    }

    /** Hält den Faden an und wartet, bis er seinen laufenden Aufruf beendet hat. */
    @Synchronized
    override fun close() {
        stopped = true
        thread?.interrupt()
        thread?.join()
        thread = null
    }
}
