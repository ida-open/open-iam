package io.github.pt9912.openiam.blf.security.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.provisioningBackoff
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference
import kotlin.random.Random

/**
 * Worker der Arbeit `PSEUDONYMIZATION_RUN` im Prozess der Anwendung (SPEC-486 Nr. 1): Ein Faden ruft sie für
 * `ALL_TENANTS` auf und wartet [idleWait] (mehr als 0), wenn der Aufruf keinen Rest meldet. Wann ein Abgleich fällig
 * ist, entscheidet [port]. Nach einem Fehler wartet er
 * höchstens [idleWait] und sonst das Backoff nach SPEC-166. Der letzte Fehler steht in [lastFailure].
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
        var failures = 0
        while (!stopped) {
            val more = run()
            failures = if (more == null) failures + 1 else 0
            if (more == true) continue
            val wait = if (failures == 0) idleWait else minOf(idleWait, provisioningBackoff(failures, Random.Default))
            try {
                Thread.sleep(wait)
            } catch (interrupted: InterruptedException) {
                return
            }
        }
    }

    private fun run(): Boolean? = try {
        port.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants).more
    } catch (failure: RuntimeException) {
        lastFailure.set(failure)
        null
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
