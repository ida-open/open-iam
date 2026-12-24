package io.github.pt9912.openiam.blf.security.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Arbeit `PSEUDONYMIZATION_RUN` im Prozess der Anwendung (SPEC-486 Nr. 1): Ein Faden ruft sie für
 * `ALL_TENANTS` auf und wartet [idleWait] (mehr als 0), wenn der Aufruf keinen Rest meldet. Wann ein Abgleich fällig
 * ist, entscheidet [port]. Ein Fehler eines Aufrufs hält den Faden nicht an; der letzte steht in [lastFailure].
 */
class PseudonymizationRunWorker(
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
    fun start(): PseudonymizationRunWorker {
        check(thread == null) { "der Worker läuft schon" }
        stopped = false
        thread = Thread(::loop, "pseudonymization-run").apply {
            isDaemon = true
            start()
        }
        return this
    }

    private fun loop() {
        while (!stopped) {
            if (run()) continue
            try {
                Thread.sleep(idleWait)
            } catch (interrupted: InterruptedException) {
                return
            }
        }
    }

    private fun run(): Boolean = try {
        port.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants).more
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
