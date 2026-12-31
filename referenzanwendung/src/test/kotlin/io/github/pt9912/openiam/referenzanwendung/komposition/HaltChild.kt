package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.ModulstartDatenbank

/**
 * Eigene JVM mit einer Komposition in der Voreinstellung. Ihr Worker trifft auf einen geworfenen `OutOfMemoryError`.
 * Endet sie nicht darüber, ist ihr Status 3.
 */
internal object HaltChild {
    const val HOOK = "Shutdown-Hook gelaufen"
    const val STARTED = "Worker gestartet"

    @JvmStatic
    fun main(args: Array<String>) {
        Runtime.getRuntime().addShutdownHook(Thread { println(HOOK) })
        val probe = WorkerProbe(RecalculationRunner::class.java, OutOfMemoryError("Probe"))
        val worker = when (args.single()) {
            "base" -> Basiskomposition(
                ModulstartDatenbank()::open, registry = ModulstartDatenbank.registry,
                identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive(),
                persistence = PersistenceSettings(connections = 1), lease = probe::lease,
            ).worker()
            else -> WorkerProbe.ready(
                BlfModelComposition(WorkerProbe.modelDatabase()::open, "worker-modell", lease = probe::lease),
            ).worker()
        }
        println(STARTED)
        worker.start()
        WorkerProbe.await { false }
        Runtime.getRuntime().halt(3)
    }
}
