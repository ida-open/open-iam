package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.HaltedWork
import io.github.pt9912.openiam.blf.model.WorkerErrors

/**
 * Fehlerbehandlung der Worker genau eines Replikats (SPEC-486 Nr. 5). Eine angehaltene Arbeit bleibt für jeden Worker
 * dieses Objekts gesperrt, auch für später erzeugte, und ihr Momentwert steht bis [close]. Bei einem
 * `VirtualMachineError` ruft der Worker [endJvm] mit Status 1. Kopplung: Jede Worker-Fabrik der Komposition übergibt die
 * Fehlerbehandlung ihres Workers an [bind].
 */
internal class WorkerBinding(
    private val observability: ObservabilityPort?,
    private val clock: Clock,
    private val endJvm: (Int) -> Unit,
) : AutoCloseable {
    private val halted = HaltedWork()

    /** Der Logger [logger] gilt ohne Beobachtungsadapter. */
    fun bind(errors: WorkerErrors, logger: String = "blf.worker") {
        errors.bind(halted, FrameworkLog(observability, clock, logger)) { endJvm(1) }
    }

    /** Beendet die Messung mit der Komposition. */
    override fun close() = halted.close()
}
