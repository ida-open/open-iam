package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.rules.AttributeRef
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
    private val trackOpenInputs: Boolean = false,
    private val commandRights: RecalculationRightsSource? = null,
) {
    /** Die neutrale Komposition weist rechtewirksame Befehle ohne vollständige Vorschau ab. */
    internal fun changesModelInput(tx: Transaction, before: ObjectInstance?, after: ObjectInstance): Boolean {
        val attributes = commandRights?.current(tx, after.tenantId)?.model?.attributesByType.orEmpty()
        if (attributes.isEmpty()) return false
        val read = attributes.flatMap { (type, ids) -> ids.map { AttributeRef(type, it) } }.toSet()
        val dependencies = readDependencies(read, stands.active(tx, after.tenantId).flatMap { it.graph })
        return dependencies.any {
            it.typeId == after.typeId && before?.properties?.get(it.attributeId) != after.properties[it.attributeId]
        }
    }

    /** Offene Aufträge, Urheber und Berechnungsvermerke halten das Objekt bis zur Löschbereinigung im Bestand. */
    internal fun deletionNeedsCleanup(tx: Transaction, stored: ObjectInstance): Boolean {
        val subject = listOf(stored.id)
        return jobs.unfinished(tx, stored.tenantId, subject).isNotEmpty() ||
            jobs.openCauses(tx, stored.tenantId, subject).isNotEmpty() ||
            jobs.blocksOf(tx, stored.tenantId, stored.id).isNotEmpty()
    }

    fun schedule(
        tx: Transaction,
        tenantId: TenantId,
        before: ObjectInstance?,
        after: ObjectInstance,
        causes: CauseSet,
    ): List<RecalculationJob> = schedule(tx, tenantId, before, after, causes, eventId = null)

    fun schedule(
        tx: Transaction,
        tenantId: TenantId,
        before: ObjectInstance?,
        after: ObjectInstance,
        causes: CauseSet,
        eventId: UUID?,
    ): List<RecalculationJob> {
        val changed = before?.let {
            (it.properties.keys + after.properties.keys)
                .filter { key -> it.properties[key] != after.properties[key] }
                .toSet()
        }
        val active = stands.active(tx, tenantId)
        val scheduled = active.mapNotNull { stand ->
            val rules = stand.graph.filter { it.writes.typeId == after.typeId }
            val affected = if (changed == null) {
                rules.isNotEmpty()
            } else {
                rules.any { rule -> rule.readPaths.any {
                    it.path.isEmpty() && it.typeId == after.typeId && it.attributeId in changed
                } }
            }
            if (!affected) return@mapNotNull null
            val existing = jobs.findByCause(
                tx, tenantId, after.id, stand.ruleVersion, after.id, after.version, forUpdate = false,
            )
            if (existing != null) {
                return@mapNotNull existing.takeIf {
                    trackOpenInputs && it.status != RecalculationStatus.COMPLETED &&
                        it.status != RecalculationStatus.DISCARDED
                }
            }
            RecalculationJob(
                tenantId = tenantId, jobId = ids(), objectId = after.id, typeId = after.typeId,
                ruleVersion = stand.ruleVersion, causeId = after.id, causeVersion = after.version, causes = causes,
                status = RecalculationStatus.PENDING, attempts = 0, nextRunAt = clock.now(),
                leaseVersion = 0, leaseUntil = null,
            ).also { jobs.insert(tx, tenantId, it) }
        }
        if (trackOpenInputs) {
            val read = active.flatMap { it.graph }.flatMap { it.readPaths }
                .filter { it.path.isEmpty() && it.typeId == after.typeId }
            val changedInputs = read.map { it.attributeId }.toSet().intersect(changed ?: after.properties.keys)
            val inputs = changedInputs.sorted().map<String, String?> { it } + if (before == null) listOf(null)
                else emptyList()
            recordInputs(tx, after, causes, checkNotNull(eventId), inputs, scheduled)
        }
        return scheduled
    }

    private fun recordInputs(
        tx: Transaction, after: ObjectInstance, causes: CauseSet, eventId: UUID,
        inputs: List<String?>, scheduled: List<RecalculationJob>,
    ) {
        if (inputs.isEmpty()) return
        val tenantId = after.tenantId
        for (attribute in inputs) {
            jobs.addOpenCause(tx, tenantId, OpenInputCause(
                tenantId = tenantId, changeId = eventId, objectId = after.id, attributeId = attribute,
                relationTypeId = null, targetId = null, causeId = after.id, causeVersion = after.version,
                eventId = eventId, causes = causes, jobs = null,
            ))
        }
        jobs.attachJobs(tx, tenantId, eventId, scheduled.map { it.jobId }.distinct())
    }
}
