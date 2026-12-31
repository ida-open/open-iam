package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.checked
import io.github.pt9912.openiam.blf.rules.AttributeRef
import java.util.UUID

/**
 * Plant Aufträge je erreichter Wurzel und aktivem Regelstand (SPEC-026, LH-FA-03.a). Mit Broker schreibt
 * die Mutation nur offene Eingaben. Die verifizierte Zustellung bestimmt die Wurzeln und bindet die Aufträge.
 */
class RecalculationScheduler(
    internal val stands: RuleStands,
    jobs: RecalculationStore,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
    private val trackOpenInputs: Boolean = false,
    private val commandRights: RecalculationRightsSource? = null,
    relations: RelationStore? = null,
    private val brokerScheduling: Boolean = false,
) {
    private val jobs = jobs.checked()
    private val relations = relations?.checked()

    /** Die neutrale Komposition weist rechtewirksame Befehle ohne vollständige Vorschau ab. */
    internal fun changesModelInput(tx: Transaction, before: ObjectInstance?, after: ObjectInstance): Boolean {
        val attributes = commandRights?.let { LoadRejections.model { it.current(tx, after.tenantId) } }
            ?.model?.attributesByType.orEmpty()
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
        val references = when (val store = jobs as? PortableRecalculationBlocks) {
            null -> jobs.blocksOf(tx, tenantId, stored.id).map { it.attributeId to it.version }
            else -> store.portableBlocksOf(tx, tenantId, stored.id).map { it.key.attributeId to it.version }
        }
        for ((attributeId, version) in references.sortedBy { it.first }) {
            if (!jobs.removeBlock(tx, tenantId, stored.id, attributeId, version)) {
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
        val change = CalculationChange(tenantId, after.id, after.version, ReadObject(after.typeId, after.id), causes)
        val inputs = objectInputs(active, change.source, changed, after)
        if (brokerScheduling) {
            recordInputs(tx, change, checkNotNull(eventId), inputs)
            return emptyList()
        }
        val scheduled = scheduleObjects(tx, active, change, changed)
        if (trackOpenInputs && inputs.isNotEmpty()) {
            recordInputs(tx, change, checkNotNull(eventId), inputs)
            attach(tx, change.tenantId, eventId, scheduled)
        }
        return scheduled
    }

    /** Gelöschte Relationen werden lokal vor der ersten Änderung des Relationsbestands ausgewertet. */
    internal fun relationChanged(
        tx: Transaction, relation: RelationInstance, version: Long, eventId: UUID, causes: CauseSet,
        deletedObject: UUID? = null,
    ) {
        val active = stands.active(tx, relation.tenantId)
        if (active.none { stand -> stand.graph.any { rule ->
                rule.readPaths.any { relation.relationTypeId in it.path }
            } }) return
        val change = relationChange(relation, version, causes)
        val writeInput = trackOpenInputs || brokerScheduling
        if (writeInput) recordInputs(tx, change, eventId, listOf(null))
        if (!brokerScheduling) {
            val scheduled = scheduleRelation(tx, active, change, deletedObject)
            if (writeInput) attach(tx, change.tenantId, eventId, scheduled)
        }
    }

    internal fun receive(tx: Transaction, event: VerifiedBrokerEvent, objects: ObjectStoreReads) {
        val mutation = CalculationEvent.read(event, event.causes, stands) ?: return
        val source = mutation.change.source
        // Die Quellsperre serialisiert das Lesen und Binden derselben offenen Änderung.
        val stored = objects.find(tx, event.tenantId, source.typeId, source.id, forUpdate = true)
        if (stored == null) {
            jobs.attachJobs(tx, event.tenantId, event.eventId, emptyList())
            return
        }
        val inputs = jobs.openCauses(tx, event.tenantId, listOf(source.id))
            .filter { it.changeId == event.eventId && it.jobs == null }
        if (inputs.isEmpty()) return
        if (inputs.any { !mutation.matches(it) }) reject(IntakeRejection.EVENT_MESSAGE_MISMATCH)
        materialize(tx, mutation.change, event.eventId, inputs, event.causes)
    }

    /** Die Typauflösung liest vor allen Quellsperren der Nachholgruppe. */
    internal fun catchupSourceType(
        tx: Transaction, tenantId: TenantId, input: OpenInputCause,
        objectType: (Transaction, TenantId, UUID) -> String?,
    ): String? {
        val relationType = input.relationTypeId ?: return objectType(tx, tenantId, input.objectId)
        return stands.relation(relationType)?.sourceTypeId
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "Nicht registrierte Relation")
    }

    /** Die Quellsperre und das erneute Lesen teilen die Auftragsgrenze mit dem Broker-Eingang. */
    internal fun catchUp(
        tx: Transaction, tenantId: TenantId, input: OpenInputCause, objects: ObjectStoreReads, type: String?,
    ): Boolean {
        val stored = type?.let { objects.find(tx, tenantId, it, input.objectId, forUpdate = true) }
        val remaining = jobs.openCauses(tx, tenantId, listOf(input.objectId))
            .filter { it.changeId == input.changeId && it.jobs == null }
        if (remaining.isEmpty()) return false
        if (stored == null) {
            jobs.attachJobs(tx, tenantId, input.changeId, emptyList())
            return true
        }
        val link = input.relationTypeId?.let { RelationInput(it, checkNotNull(input.targetId)) }
        val change = CalculationChange(
            tenantId, input.causeId, input.causeVersion, ReadObject(stored.typeId, input.objectId), input.causes, link,
        )
        materialize(tx, change, input.changeId, remaining, input.causes)
        return true
    }

    private fun materialize(
        tx: Transaction, change: CalculationChange, changeId: UUID, inputs: List<OpenInputCause>, original: CauseSet,
    ) {
        val causes = CauseSet.of(
            original.origins + inputs.flatMap { it.causes.origins },
            original.actors + inputs.flatMap { it.causes.actors },
            original.unknown || inputs.any { it.causes.unknown },
        )
        val active = stands.active(tx, change.tenantId)
        val work = change.copy(causes = causes)
        val scheduled = if (change.relation == null) {
            val attributes = inputs.map { it.attributeId }
            val changed = attributes.filterNotNull().toSet().takeUnless { null in attributes }
            scheduleObjects(tx, active, work, changed)
        } else {
            scheduleRelation(tx, active, work)
        }
        attach(tx, change.tenantId, changeId, scheduled)
    }

    private fun objectInputs(
        active: List<LoadedStand>, source: ReadObject, changed: Set<String>?, after: ObjectInstance,
    ): List<String?> {
        if (!trackOpenInputs && !brokerScheduling) return emptyList()
        val graph = active.flatMap { it.graph }
        val read = graph.flatMap { it.readPaths }.filter { it.typeId == source.typeId }
        val changedInputs = read.map { it.attributeId }.toSet().intersect(changed ?: after.properties.keys)
        val initialInput = changed == null && (read.isNotEmpty() || graph.any { it.writes.typeId == source.typeId })
        return if (initialInput) changedInputs.sorted() + listOf(null) else changedInputs.sorted()
    }

    private fun scheduleObjects(
        tx: Transaction, active: List<LoadedStand>, change: CalculationChange, changed: Set<String>?,
    ): List<RecalculationJob> {
        val source = change.source
        val reverse = ReverseRelationReads(tx, change.tenantId, source, stands, relations)
        return active.flatMap { stand ->
            val affected = affected(stand, source.typeId, changed, reverse)
            val roots = if (changed == null && stand.graph.any { it.writes.typeId == source.typeId }) {
                affected + source
            } else {
                affected
            }
            roots.mapNotNull { root -> scheduleRoot(tx, change, root, stand.ruleVersion) }
        }
    }

    private fun scheduleRelation(
        tx: Transaction, active: List<LoadedStand>, change: CalculationChange, deletedObject: UUID? = null,
    ): List<RecalculationJob> {
        val relation = checkNotNull(change.relation)
        val reverse = ReverseRelationReads(tx, change.tenantId, change.source, stands, relations)
        return active.flatMap { stand ->
            val roots = buildSet {
                for (rule in stand.graph) {
                    val rootType = rule.writes.typeId
                    for (read in rule.readPaths) {
                        read.path.forEachIndexed { index, step ->
                            if (step == relation.relationTypeId) {
                                reverse.roots(rootType, read.path.take(index))
                                    .filterNot { it == deletedObject }.forEach { add(ReadObject(rootType, it)) }
                            }
                        }
                    }
                }
            }
            roots.mapNotNull { scheduleRoot(tx, change, it, stand.ruleVersion) }
        }
    }

    private fun affected(
        stand: LoadedStand, endType: String, changed: Set<String>?, reverse: ReverseRelationReads,
    ): Set<ReadObject> = buildSet {
        for (rule in stand.graph) {
            val rootType = rule.writes.typeId
            for (read in rule.readPaths) {
                if (read.typeId == endType && (changed == null || read.attributeId in changed)) {
                    reverse.roots(rootType, read.path).forEach { add(ReadObject(rootType, it)) }
                }
            }
        }
    }

    private fun relationChange(relation: RelationInstance, version: Long, causes: CauseSet): CalculationChange {
        val type = stands.relation(relation.relationTypeId)?.sourceTypeId
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "Nicht registrierte Relation")
        return CalculationChange(
            relation.tenantId, relation.relationId, version, ReadObject(type, relation.sourceId), causes,
            RelationInput(relation.relationTypeId, relation.targetId),
        )
    }

    private fun scheduleRoot(
        tx: Transaction, change: CalculationChange, root: ReadObject, stand: RuleVersion,
    ): RecalculationJob? {
        val tenantId = change.tenantId
        val existing = jobs.findByCause(tx, tenantId, root.id, stand, change.id, change.version, forUpdate = false)
        if (existing != null) {
            return existing.takeIf {
                (trackOpenInputs || brokerScheduling) && it.status != RecalculationStatus.COMPLETED &&
                    it.status != RecalculationStatus.DISCARDED
            }
        }
        return RecalculationJob(
            tenantId = tenantId, jobId = ids(), objectId = root.id, typeId = root.typeId,
            ruleVersion = stand, causeId = change.id, causeVersion = change.version, causes = change.causes,
            status = RecalculationStatus.PENDING, attempts = 0, nextRunAt = clock.now(),
            leaseVersion = 0, leaseUntil = null,
        ).also { jobs.insert(tx, tenantId, it) }
    }

    private fun recordInputs(tx: Transaction, change: CalculationChange, eventId: UUID, inputs: List<String?>) {
        for (attribute in inputs) {
            jobs.addOpenCause(tx, change.tenantId, OpenInputCause(
                tenantId = change.tenantId, changeId = eventId, objectId = change.source.id, attributeId = attribute,
                relationTypeId = change.relation?.relationTypeId, targetId = change.relation?.targetId,
                causeId = change.id, causeVersion = change.version, eventId = eventId,
                causes = change.causes, jobs = null,
            ))
        }
    }

    private fun attach(tx: Transaction, tenantId: TenantId, eventId: UUID, scheduled: List<RecalculationJob>) {
        jobs.attachJobs(tx, tenantId, eventId, scheduled.map { it.jobId }.distinct())
    }
}
