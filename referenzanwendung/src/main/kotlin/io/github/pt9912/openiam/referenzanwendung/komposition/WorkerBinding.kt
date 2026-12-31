package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.HaltedWork
import io.github.pt9912.openiam.blf.model.WorkerErrors
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import io.github.pt9912.openiam.blf.security.adapter.driving.IssuerRejectionWorker
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker

/**
 * Fehlerbehandlung der Worker genau eines Replikats (SPEC-486 Nr. 5). Eine angehaltene Arbeit bleibt für jeden Worker
 * dieses Objekts gesperrt, auch für später erzeugte, und ihr Momentwert steht bis [close]. Bei einem
 * `VirtualMachineError` ruft der Worker [endJvm] mit Status 1. Kopplung: Jede Worker-Fabrik der Komposition gibt ihren Worker über [bind] zurück.
 */
internal class WorkerBinding(
    private val observability: ObservabilityPort?,
    private val clock: Clock,
    private val endJvm: (Int) -> Unit,
) : AutoCloseable {
    private val halted = HaltedWork()

    fun bind(worker: RecalculationWorker) = worker.also { bind(it.errors) }

    fun bind(worker: ProcessWorker) = worker.also { bind(it.errors) }

    fun bind(worker: PseudonymizationRunWorker) = worker.also { bind(it.errors) }

    fun bind(worker: IssuerRejectionWorker) = worker.also { bind(it.errors) }

    fun bind(worker: ProvisioningWorker) = worker.also { bind(it.errors, "open-iam.provisioning") }

    /** Der Logger [name] gilt ohne Beobachtungsadapter. */
    private fun bind(errors: WorkerErrors, name: String = "blf.worker") {
        errors.bind(halted, FrameworkLog(observability, clock, name)) { endJvm(1) }
    }

    /** Beendet die Messung mit der Komposition. */
    override fun close() = halted.close()
}
