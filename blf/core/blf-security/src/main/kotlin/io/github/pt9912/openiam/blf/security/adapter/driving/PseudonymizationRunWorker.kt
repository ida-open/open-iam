package io.github.pt9912.openiam.blf.security.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.provisioningBackoff
import io.github.pt9912.openiam.blf.model.WorkerLoop
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference
import kotlin.random.Random

/**
 * Worker der Arbeit `PSEUDONYMIZATION_RUN` im Prozess der Anwendung (SPEC-486 Nr. 1): Ein Faden ruft sie für
 * `ALL_TENANTS` auf und wartet [idleWait] (mehr als 0), wenn der Aufruf keinen Rest meldet. Wann ein Abgleich fällig
 * ist, entscheidet [port]. Nach einer Ausnahme wartet er
 * höchstens [idleWait] und sonst das Backoff nach SPEC-166.
 * Die letzte Ausnahme steht in [lastFailure]. Einen Error behandelt [errors].
 */
class PseudonymizationRunWorker(
    private val port: BackgroundWorkPort,
    private val idleWait: Duration = Duration.ofSeconds(1),
) : AutoCloseable {
    private val running = WorkerLoop()
    val errors get() = running.errors

    val lastFailure = AtomicReference<Throwable?>(null)

    init {
        require(!idleWait.isNegative && !idleWait.isZero) { "idleWait ist mehr als 0" }
    }

    fun start(): PseudonymizationRunWorker = synchronized(running) {
        running.open()
        launch()
        this
    }

    private fun launch(before: Thread? = null) {
        if (before != null && !running.pause(idleWait)) return
        synchronized(running) {
            if (before != null && !running.active()) return
            val next = Thread({ if (running.ready(before)) loop() }, "pseudonymization-run").apply { isDaemon = true }
            running.register(next, before)
            next.start()
        }
    }

    private fun loop() {
        val work = BackgroundWork.PSEUDONYMIZATION_RUN
        var failures = 0
        while (running.active() && errors.allowed(work.name)) {
            val more = try {
                val result = errors.run(work.name, running::halt) { port.runDue(work, WorkScope.AllTenants) }
                if (result == null) {
                    if (errors.allowed(work.name)) launch(Thread.currentThread())
                    return
                }
                result.more
            } catch (failure: RuntimeException) {
                lastFailure.set(failure)
                null
            }
            failures = if (more == null) failures + 1 else 0
            if (more == true) continue
            val wait = if (failures == 0) idleWait else minOf(idleWait, provisioningBackoff(failures, Random.Default))
            if (!running.pause(wait)) return
        }
    }

    /** Hält den Faden an und wartet von außen bis zum Ende seines laufenden Aufrufs. */
    override fun close() = running.close()
}
