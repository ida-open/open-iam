package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ProvisioningBackoff
import java.time.Duration
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.random.Random

/**
 * Worker für `PROCESS_ABORT`, `PROCESS_STEP` ohne Adapter, `PROCESS_WAKE` mit Adapter sowie `PROCESS_CLEANUP`
 * (SPEC-454, SPEC-486). Er bearbeitet alle Mandanten und ruft eine Arbeit ohne Rest nach ihrem Abstand erneut auf:
 * `PROCESS_CLEANUP` nach [cleanupInterval], die übrigen nach [idleWait]. Nach einem gescheiterten Aufruf wartet sie
 * [backoff] für die so vielte Wiederholung in Folge, höchstens ihren Abstand (SPEC-486 Nr. 1 b)).
 * Den letzten Fehler eines Aufrufs hält [lastFailure]. Ein unterbrochener Faden beginnt keine Arbeit mehr.
 */
class ProcessWorker internal constructor(
    private val port: BackgroundWorkPort,
    private val idleWait: Duration,
    private val withAdapter: Boolean,
    private val cleanupInterval: Duration,
    private val backoff: (Long) -> Duration,
) : AutoCloseable {
    constructor(
        port: BackgroundWorkPort, idleWait: Duration = Duration.ofSeconds(1), withAdapter: Boolean = false,
        cleanupInterval: Duration = Duration.ofHours(1),
    ) : this(port, idleWait, withAdapter, cleanupInterval, ProvisioningBackoff(Random.Default))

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
        val rounds = WorkRounds(
            linkedMapOf(
                BackgroundWork.PROCESS_CLEANUP to cleanupInterval, BackgroundWork.PROCESS_ABORT to idleWait,
                activity to idleWait,
            ), backoff, ::run,
        )
        try {
            while (!stopped && !Thread.currentThread().isInterrupted) {
                val wait = rounds.round(System.nanoTime())
                if (wait > 0L) TimeUnit.NANOSECONDS.sleep(wait)
            }
        } catch (interrupted: InterruptedException) {
            return
        }
    }

    /** Ob [work] einen Rest meldet; `null` nach einem gescheiterten Aufruf. */
    private fun run(work: BackgroundWork): Boolean? = try {
        port.runDue(work, WorkScope.AllTenants).more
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
