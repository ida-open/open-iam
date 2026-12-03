package io.github.pt9912.openiam.iam.provisioning.adapter.driving

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.util.concurrent.atomic.AtomicReference

/**
 * Worker der Provisionierungsaufträge (Driving Adapter, SPEC-279 Nr. 2 a)): ruft je Mandant `runDue` für
 * `PROVISIONING_ORDER` mit `TENANT`, bis keine Gruppe mehr fällig ist oder [maxGroups] Gruppen gelaufen sind. Die Mandanten nennt der Aufrufer.
 * Die Ausnahme eines Aufrufs für einen Mandanten beendet nur dessen Lauf: Der Worker schreibt sie mit der Kennung des
 * Mandanten in das Log (`System.Logger` `open-iam.provisioning`), hält die letzte in [lastFailure] und läuft mit den
 * übrigen Mandanten weiter.
 * Grenze: Der Worker hat keine eigene Zeitsteuerung; einen Lauf löst `runOnce` aus.
 */
class ProvisioningWorker(
    private val work: IamBackgroundWorkPort,
    private val tenants: () -> List<TenantId>,
    private val maxGroups: Int = 10,
) {
    private val log = System.getLogger("open-iam.provisioning")

    /** Die letzte Ausnahme, die ein Lauf für einen Mandanten fing. */
    val lastFailure = AtomicReference<Throwable?>(null)

    /** Ein Lauf über alle Mandanten; liefert die Zahl der bearbeiteten Aufträge. */
    fun runOnce(): Int = tenants().sumOf { tenantId ->
        try {
            runTenant(tenantId)
        } catch (failure: RuntimeException) {
            lastFailure.set(failure)
            log.log(
                System.Logger.Level.ERROR,
                "Provisionierung des Mandanten ${tenantId.value} endet mit ${failure::class.java.name}",
                failure,
            )
            0
        }
    }

    private fun runTenant(tenantId: TenantId): Int {
        var processed = 0
        for (group in 1..maxGroups) {
            val result = work.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenantId))
            processed += result.processed
            if (!result.more) break
        }
        return processed
    }
}
