package io.github.pt9912.openiam.blf.security.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration

/** Prüft nach dem Start und alle 60 Sekunden (SPEC-536). Einen Rest bearbeitet der Faden sofort weiter. */
class IssuerRejectionWorker internal constructor(
    private val port: BackgroundWorkPort,
    private val pause: (Duration) -> Unit,
) : AutoCloseable {
    constructor(port: BackgroundWorkPort) : this(port, Thread::sleep)

    private var thread: Thread? = null

    @Volatile
    private var stopped = false

    @Volatile
    var lastFailure: RuntimeException? = null
        private set

    @Synchronized
    fun start(): IssuerRejectionWorker {
        check(thread == null)
        stopped = false
        thread = Thread(::loop, "issuer-rejection-summary").apply {
            isDaemon = true
            start()
        }
        return this
    }

    private fun loop() {
        while (!stopped) {
            val more = try {
                port.runDue(BackgroundWork.ISSUER_REJECTION_SUMMARY, WorkScope.Installation).more
            } catch (failure: RuntimeException) {
                lastFailure = failure
                false
            }
            if (!more && !stopped) {
                try {
                    pause(Duration.ofSeconds(60))
                } catch (_: InterruptedException) {
                    return
                }
            }
        }
    }

    @Synchronized
    override fun close() {
        stopped = true
        thread?.interrupt()
        thread?.join()
        thread = null
    }
}
