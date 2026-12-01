package io.github.pt9912.openiam.iam.provisioning.adapter.driving

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.ProvisioningWorkPort

/**
 * Worker der Provisionierungsaufträge (Driving Adapter, SPEC-279 Nr. 2 a)): ruft je Mandant `runDue`, bis keine Gruppe
 * mehr fällig ist oder [maxGroups] Gruppen gelaufen sind. Die Mandanten nennt der Aufrufer.
 * Grenze: Der Worker hat keine eigene Zeitsteuerung; einen Lauf löst `runOnce` aus.
 */
class ProvisioningWorker(
    private val work: ProvisioningWorkPort,
    private val tenants: () -> List<TenantId>,
    private val maxGroups: Int = 10,
) {
    /** Ein Lauf über alle Mandanten; liefert die Zahl der bearbeiteten Aufträge. */
    fun runOnce(): Int = tenants().sumOf { tenantId ->
        var processed = 0
        for (group in 1..maxGroups) {
            val result = work.runDue(tenantId)
            processed += result.processed
            if (!result.more) break
        }
        processed
    }
}
