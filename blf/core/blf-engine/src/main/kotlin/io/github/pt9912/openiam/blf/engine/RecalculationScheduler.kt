package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/**
 * Legt in der Transaktion einer Objektänderung die Neuberechnungsaufträge an (SPEC-026, LH-FA-03.a Nr. 1 und 2): je
 * aktivem Stand einen, wenn eine seiner Regeln am Typ des Objekts ein geändertes Attribut liest, bei einer Anlage, wenn
 * eine seiner Regeln den Typ liest. Ursache ist das Objekt in seiner neuen Version; ein Auftrag mit gleichem
 * `(objectId, ruleVersion, causeId, causeVersion)` entsteht nicht zweimal.
 *
 * Grenze: ohne Pfade über Relationen, ohne Vereinigen der Urheber mit einem schon vorhandenen gleichen Auftrag.
 */
class RecalculationScheduler(
    private val stands: RuleStands,
    private val jobs: RecalculationStore,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    fun schedule(
        tx: Transaction,
        tenantId: TenantId,
        before: ObjectInstance?,
        after: ObjectInstance,
        causes: CauseSet,
    ): List<RecalculationJob> {
        val changed = before?.let {
            (it.properties.keys + after.properties.keys)
                .filter { key -> it.properties[key] != after.properties[key] }
                .toSet()
        }
        return stands.active(tx, tenantId).mapNotNull { stand ->
            val rules = stand.graph.filter { it.writes.typeId == after.typeId }
            val affected = if (changed == null) {
                rules.isNotEmpty()
            } else {
                rules.any { rule -> rule.reads.any { it.typeId == after.typeId && it.attributeId in changed } }
            }
            if (!affected) return@mapNotNull null
            val existing = jobs.findByCause(
                tx,
                tenantId,
                after.objectId,
                stand.ruleVersion,
                after.objectId,
                after.version,
                forUpdate = false,
            )
            if (existing != null) return@mapNotNull null
            RecalculationJob(
                tenantId = tenantId,
                jobId = ids(),
                objectId = after.objectId,
                typeId = after.typeId,
                ruleVersion = stand.ruleVersion,
                causeId = after.objectId,
                causeVersion = after.version,
                causes = causes,
                status = RecalculationStatus.PENDING,
                attempts = 0,
                nextRunAt = clock.now(),
                leaseVersion = 0,
                leaseUntil = null,
            ).also { jobs.insert(tx, tenantId, it) }
        }
    }
}
