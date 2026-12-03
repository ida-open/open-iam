package io.github.pt9912.openiam.iam.provisioning.adapter.driving

import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Provisionierungsaufträge (Driving Adapter, SPEC-279 Nr. 2 a)): ruft `runDue` für `PROVISIONING_ORDER`
 * mit `ALL_TENANTS` (SPEC-486 Nr. 1 a)), bis keine Gruppe mehr fällig ist oder [maxGroups] Gruppen gelaufen sind; die
 * Mandanten liest die Umsetzung des Ports. Die Ausnahme eines Aufrufs beendet den Lauf: Der Worker schreibt sie in das
 * Log (`System.Logger` `open-iam.provisioning`), hält sie in [lastFailure] und liefert 0. Sie trägt keine Kennung eines
 * Mandanten; der Port setzt nach SPEC-486 Nr. 1 b) allein bei `PERSISTENCE_UNAVAILABLE` mit den übrigen Mandanten fort.
 * Grenze: Der Worker hat keine eigene Zeitsteuerung; einen Lauf löst `runOnce` aus.
 */
class ProvisioningWorker(
    private val work: IamBackgroundWorkPort,
    private val maxGroups: Int = 10,
) {
    private val log = System.getLogger("open-iam.provisioning")

    /** Die letzte Ausnahme, die ein Lauf fing. */
    val lastFailure = AtomicReference<Throwable?>(null)

    /** Ein Lauf über alle Mandanten; liefert die Zahl der bearbeiteten Aufträge. */
    fun runOnce(): Int = try {
        runGroups()
    } catch (failure: RuntimeException) {
        lastFailure.set(failure)
        log.log(System.Logger.Level.ERROR, "Provisionierung endet mit ${failure::class.java.name}", failure)
        0
    }

    private fun runGroups(): Int {
        var processed = 0
        for (group in 1..maxGroups) {
            val result = work.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)
            processed += result.processed
            if (!result.more) break
        }
        return processed
    }
}
