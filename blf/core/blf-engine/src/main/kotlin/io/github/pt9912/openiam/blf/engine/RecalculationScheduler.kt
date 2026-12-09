package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.rules.AttributeRef
import java.util.UUID

/**
 * Legt in der Transaktion einer Objektänderung je erreichter Wurzel und aktivem Regelstand einen Auftrag an
 * (SPEC-026, LH-FA-03.a). Bei einer Anlage entstehen die eigenen Berechnungen des angelegten Objekts.
 * Ursache ist das geänderte Objekt in seiner neuen Version.
 */
class RecalculationScheduler(
    private val stands: RuleStands,
    private val jobs: RecalculationStore,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
    private val trackOpenInputs: Boolean = false,
    private val commandRights: RecalculationRightsSource? = null,
    private val relations: RelationStore? = null,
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

    /** Löscht die eigenen offenen Urheber und werttragenden Vermerke in der Transaktion der Objektlöschung. */
    internal fun removeDeletedObjectData(tx: Transaction, stored: ObjectInstance) {
        val tenantId = stored.tenantId
        for (block in jobs.blocksOf(tx, tenantId, stored.id).sortedBy { it.attributeId }) {
            if (!jobs.removeBlock(tx, tenantId, stored.id, block.attributeId, block.version)) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
        }
        jobs.removeOpenCauses(tx, tenantId, stored.id)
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
        if (after.tenantId != tenantId) throw ScopeViolation()
        val changed = before?.let {
            (it.properties.keys + after.properties.keys)
                .filter { key -> it.properties[key] != after.properties[key] }
                .toSet()
        }
        val active = stands.active(tx, tenantId)
        val reverse = ReverseRelationReads(tx, tenantId, ReadObject(after.typeId, after.id), stands, relations)
        val scheduled = active.flatMap { stand ->
            val roots = if (changed == null) {
                setOfNotNull(ReadObject(after.typeId, after.id).takeIf { root ->
                    stand.graph.any { it.writes.typeId == root.typeId }
                })
            } else {
                affected(stand, after.typeId, changed, reverse)
            }
            roots.mapNotNull { root -> scheduleRoot(tx, after, root, stand.ruleVersion, causes) }
        }
        if (trackOpenInputs) {
            val read = active.flatMap { it.graph }.flatMap { it.readPaths }
                .filter { it.typeId == after.typeId && (before != null || it.path.isEmpty()) }
            val changedInputs = read.map { it.attributeId }.toSet().intersect(changed ?: after.properties.keys)
            val inputs = changedInputs.sorted().map<String, String?> { it } + if (before == null) listOf(null)
                else emptyList()
            recordInputs(tx, after, causes, checkNotNull(eventId), inputs, scheduled)
        }
        return scheduled
    }

    private fun affected(
        stand: LoadedStand, endType: String, changed: Set<String>, reverse: ReverseRelationReads,
    ): Set<ReadObject> = buildSet {
        for (rule in stand.graph) {
            val rootType = rule.writes.typeId
            for (read in rule.readPaths) {
                if (read.typeId == endType && read.attributeId in changed) {
                    reverse.roots(rootType, read.path).forEach { add(ReadObject(rootType, it)) }
                }
            }
        }
    }

    private fun scheduleRoot(
        tx: Transaction, cause: ObjectInstance, root: ReadObject, stand: RuleVersion, causes: CauseSet,
    ): RecalculationJob? {
        val tenantId = cause.tenantId
        val existing = jobs.findByCause(tx, tenantId, root.id, stand, cause.id, cause.version, forUpdate = false)
        if (existing != null) {
            return existing.takeIf {
                trackOpenInputs && it.status != RecalculationStatus.COMPLETED &&
                    it.status != RecalculationStatus.DISCARDED
            }
        }
        return RecalculationJob(
            tenantId = tenantId, jobId = ids(), objectId = root.id, typeId = root.typeId,
            ruleVersion = stand, causeId = cause.id, causeVersion = cause.version, causes = causes,
            status = RecalculationStatus.PENDING, attempts = 0, nextRunAt = clock.now(),
            leaseVersion = 0, leaseUntil = null,
        ).also { jobs.insert(tx, tenantId, it) }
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
