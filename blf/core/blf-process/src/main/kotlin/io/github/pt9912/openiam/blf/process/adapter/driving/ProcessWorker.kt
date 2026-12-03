package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Prozessinstanzen ohne Prozess-Adapter im Prozess der Anwendung (SPEC-454 Nr. 7, SPEC-279 Nr. 2 b)): ein
 * Faden ruft `BackgroundWorkPort.runDue(PROCESS_STEP, ALL_TENANTS)`, bis nichts mehr fällig ist, und wartet dann
 * [idleWait] (mehr als 0). Ein Fehler eines Aufrufs hält den Faden nicht an; der letzte steht in [lastFailure].
 */
class ProcessWorker(
    private val port: BackgroundWorkPort,
    private val idleWait: Duration = Duration.ofSeconds(1),
) : AutoCloseable {
    private var thread: Thread? = null

    @Volatile
    private var stopped = false

    val lastFailure = AtomicReference<Throwable?>(null)

    init {
        require(!idleWait.isNegative && !idleWait.isZero) { "idleWait ist mehr als 0" }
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
        while (!stopped) {
            val more = try {
                port.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants).more
            } catch (failure: RuntimeException) {
                lastFailure.set(failure)
                false
            }
            if (!more) {
                try {
                    Thread.sleep(idleWait.toMillis())
                } catch (interrupted: InterruptedException) {
                    return
                }
            }
        }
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
