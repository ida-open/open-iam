package io.github.pt9912.openiam.blf.security.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.WorkerLoop
import java.time.Duration

/** Prüft nach dem Start und alle 60 Sekunden (SPEC-536). Einen Rest bearbeitet der Faden sofort weiter. */
class IssuerRejectionWorker internal constructor(
    private val port: BackgroundWorkPort,
    private val pause: (Duration) -> Unit,
) : AutoCloseable {
    constructor(port: BackgroundWorkPort) : this(port, Thread::sleep)

    private val running = WorkerLoop()
    val errors get() = running.errors

    @Volatile
    var lastFailure: RuntimeException? = null
        private set

    fun start(): IssuerRejectionWorker = synchronized(running) {
        running.open()
        val next = Thread(::loop, "issuer-rejection-summary").apply { isDaemon = true }
        running.register(next)
        next.start()
        this
    }

    private fun loop() {
        val work = BackgroundWork.ISSUER_REJECTION_SUMMARY
        while (running.active() && errors.allowed(work.name)) {
            val more = try {
                errors.run(work.name, running::halt) { port.runDue(work, WorkScope.Installation) }?.more ?: return
            } catch (failure: RuntimeException) {
                lastFailure = failure
                false
            }
            if (!more && !running.pause(Duration.ofSeconds(60), pause)) return
        }
    }

    override fun close() = running.close()
}
