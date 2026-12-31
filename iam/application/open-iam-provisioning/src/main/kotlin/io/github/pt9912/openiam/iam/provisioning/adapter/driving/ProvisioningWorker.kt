package io.github.pt9912.openiam.iam.provisioning.adapter.driving

import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.model.WorkerErrors
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Provisionierungsaufträge (Driving Adapter, SPEC-279 Nr. 2 a)): ruft `runDue` für `PROVISIONING_ORDER`
 * mit `ALL_TENANTS` (SPEC-486 Nr. 1 a)), bis keine Gruppe mehr fällig ist oder [maxGroups] Gruppen gelaufen sind; die
 * Mandanten liest die Umsetzung des Ports. Nach einer Ausnahme oder einem Error liefert der Lauf 0.
 * [lastFailure] trägt die Ausnahme,
 * der Logeintrag allein Arbeit und gegebenenfalls Code (SPEC-486 Nr. 1 b)).
 * Grenze: Der Worker hat keine eigene Zeitsteuerung; einen Lauf löst `runOnce` aus.
 */
class ProvisioningWorker(
    private val work: IamBackgroundWorkPort,
    private val maxGroups: Int = 10,
    private val log: System.Logger = System.getLogger("open-iam.provisioning"),
) : AutoCloseable {
    val errors = WorkerErrors("iam.work.halted", log)

    /** Die letzte Ausnahme, die ein Lauf fing. */
    val lastFailure = AtomicReference<Throwable?>(null)

    /** Ein Lauf über alle Mandanten; liefert die Zahl der bearbeiteten Aufträge. */
    fun runOnce(): Int = try {
        runGroups()
    } catch (failure: RuntimeException) {
        lastFailure.set(failure)
        val code = (failure as? BlfException)?.code?.let { " code=$it" }.orEmpty()
        log.log(System.Logger.Level.ERROR, "operation=PROVISIONING_ORDER$code")
        0
    }

    private fun runGroups(): Int {
        var processed = 0
        for (group in 1..maxGroups) {
            val type = IamBackgroundWork.PROVISIONING_ORDER
            val result = errors.run(type.name, {}) { work.runDue(type, WorkScope.AllTenants) } ?: return 0
            processed += result.processed
            if (!result.more) break
        }
        return processed
    }

    /** Die Messung endet auch dann, wenn die Arbeit im Replikat gesperrt bleibt. */
    override fun close() = errors.close()
}
