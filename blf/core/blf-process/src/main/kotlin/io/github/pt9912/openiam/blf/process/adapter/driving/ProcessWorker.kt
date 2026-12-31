package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ProvisioningBackoff
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.model.WorkerErrors
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference
import kotlin.random.Random

/**
 * Worker für `PROCESS_ABORT`, `PROCESS_STEP` ohne Adapter, `PROCESS_WAKE` mit Adapter sowie `PROCESS_CLEANUP`
 * (SPEC-454, SPEC-486). Er bearbeitet alle Mandanten und ruft eine Arbeit ohne Rest nach ihrem Abstand erneut auf:
 * `PROCESS_CLEANUP` nach [cleanupInterval], die übrigen nach [idleWait]. Nach einem gescheiterten Aufruf wartet sie
 * [backoff] für die so vielte Wiederholung in Folge, höchstens ihren Abstand (SPEC-486 Nr. 1 b)).
 *
 * Ohne Adapter führt er [threads] Fäden, mit Adapter einen (SPEC-454 Nr. 7). Takt und Backoff gelten je Arbeit für alle
 * Fäden gemeinsam ([WorkRounds]); allein `PROCESS_STEP` läuft in mehreren zugleich.
 * Die letzte Ausnahme hält [lastFailure]. Einen Error behandelt [errors].
 * Ein unterbrochener Faden beginnt keine Arbeit mehr.
 */
class ProcessWorker internal constructor(
    private val port: BackgroundWorkPort,
    private val idleWait: Duration,
    private val withAdapter: Boolean,
    private val cleanupInterval: Duration,
    private val threads: Int,
    private val time: WorkerTime,
    private val backoff: (Long) -> Duration,
) : AutoCloseable {
    constructor(
        port: BackgroundWorkPort, idleWait: Duration = Duration.ofSeconds(1), withAdapter: Boolean = false,
        cleanupInterval: Duration = Duration.ofHours(1), threads: Int = PROCESS_WORKER_THREADS,
    ) : this(
        port, idleWait, withAdapter, cleanupInterval, threads, SystemWorkerTime, ProvisioningBackoff(Random.Default),
    )

    private var current: WorkThreads? = null

    /** Sperre je Arbeit, Rückruf und Messung nach SPEC-486 Nr. 5. */
    val errors = WorkerErrors()

    val lastFailure = AtomicReference<Throwable?>(null)

    init {
        require(!idleWait.isNegative && !idleWait.isZero) { "idleWait ist mehr als 0" }
        require(cleanupInterval >= Duration.ofSeconds(1)) { "EVENT_CAUSES_CLEANUP_INTERVAL ist mindestens eine Sekunde" }
        validateThreads(threads)
    }

    @Synchronized
    fun start(): ProcessWorker {
        check(current == null) { "der Worker läuft schon" }
        errors.open()
        val activity = if (withAdapter) BackgroundWork.PROCESS_WAKE else BackgroundWork.PROCESS_STEP
        val rounds = WorkRounds(
            linkedMapOf(
                BackgroundWork.PROCESS_CLEANUP to cleanupInterval, BackgroundWork.PROCESS_ABORT to idleWait,
                activity to idleWait,
            ),
            parallel = setOf(BackgroundWork.PROCESS_STEP), allowed = { errors.allowed(it.name) }, backoff = backoff,
        )
        current = WorkThreads(rounds, time, idleWait, errors, lastFailure::set, ::run)
        checkNotNull(current).start(if (withAdapter) 1 else threads)
        return this
    }

    private fun run(work: BackgroundWork): WorkResult = port.runDue(work, WorkScope.AllTenants)

    /** [close] mit der Frist [SHUTDOWN_TIMEOUT]. */
    override fun close() {
        close(SHUTDOWN_TIMEOUT)
    }

    /**
     * Hält die Fäden an, wartet höchstens [timeout] (0 oder mehr) auf ihre laufenden Aufrufe, ohne sie zu unterbrechen,
     * und nennt die Zahl derer, die danach noch laufen (SPEC-428 Nr. 7). Ein weiterer Aufruf wartet auf diese; ohne
     * laufenden Aufruf darf der Worker neu starten, und im Rest der Frist wartet [close] auf das Ende der Fäden.
     *
     * Grenze: Ein laufender Aufruf beginnt seine Arbeit in weiteren Mandanten, solange der Zustand der Komposition
     * `READY` ist. Wer das Framework abschaltet, setzt deshalb zuerst den Zustand.
     */
    fun close(timeout: Duration): Int {
        require(!timeout.isNegative) { "die Frist beim Abschalten ist 0 oder mehr (SPEC-434)" }
        val stopping = synchronized(this) { current } ?: return 0
        val running = stopping.stop(timeout)
        errors.close()
        synchronized(this) { if (running == 0 && current === stopping) current = null }
        return running
    }

    companion object {
        /** `PROCESS_WORKER_THREADS` (SPEC-1010): Fäden je Replikat ohne Prozess-Adapter, Default und kleinster Wert. */
        const val PROCESS_WORKER_THREADS = 2

        /** `FRAMEWORK_SHUTDOWN_TIMEOUT` (SPEC-434). */
        val SHUTDOWN_TIMEOUT: Duration = Duration.ofSeconds(30)

        /** Weist weniger als [PROCESS_WORKER_THREADS] Fäden mit `INSTALLATION_CONFIGURATION_INVALID` ab. */
        fun validateThreads(threads: Int) {
            if (threads < PROCESS_WORKER_THREADS) {
                throw InitializationFailed(
                    ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "PROCESS_WORKER_THREADS",
                )
            }
        }
    }
}
