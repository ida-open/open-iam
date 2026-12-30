package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.PreviewContract
import io.github.pt9912.openiam.blf.testing.PreviewState
import io.github.pt9912.openiam.blf.testing.PreviewStateReader
import io.github.pt9912.openiam.blf.testing.PreviewWorld
import io.github.pt9912.openiam.blf.testing.recalcJob
import java.time.Instant
import java.util.UUID

/** Vorschau über die Regel und die beiden Lesesichten des Fallaufbaus. */
internal class MemoryPreview(private val defect: PolicyDefect?, private val accesses: ModuleMemoryAccess) :
    PreviewWorld, PreviewStateReader, CalculatedValuePreview {
    private var timeout = false

    override fun exceedDuration() {
        timeout = true
    }

    private data class Link(val tenantId: TenantId, val relation: RelationRef, val dormant: Boolean)
    private data class Entry(val instance: ObjectInstance, val pending: Boolean)
    private data class Read(
        val id: UUID, val attributeId: String, val before: ObjectInstance?, val after: ObjectInstance?,
    )

    private val factors = LinkedHashMap<TenantId, Long>()
    private val objects = LinkedHashMap<Pair<TenantId, UUID>, Entry>()
    private val targets = HashSet<Pair<TenantId, UUID>>()
    private val links = ArrayList<Link>()
    private val jobs = HashMap<TenantId, MutableSet<RecalculationJob>>()
    private val events = HashMap<TenantId, MutableMap<UUID, String>>()
    private val audit = HashMap<TenantId, MutableList<AuditRecord>>()

    override fun activateStand(tenantId: TenantId, factor: Long) {
        factors[tenantId] = factor
    }

    override fun addObject(instance: ObjectInstance, pending: Boolean) {
        val tenantId = instance.tenantId
        val id = instance.id
        objects[tenantId to id] = Entry(instance, pending)
        if (pending) addJob(tenantId, id)
    }

    override fun addHistory(tenantId: TenantId, objectId: UUID) {
        addEvent(tenantId, objectId)
        addAudit(tenantId, objectId)
    }

    override fun addTarget(tenantId: TenantId, identityId: UUID) {
        targets += tenantId to identityId
    }

    override fun link(tenantId: TenantId, sourceId: UUID, identityId: UUID, dormant: Boolean) {
        links += Link(tenantId, RelationRef(PreviewContract.DEPENDENCY, sourceId, identityId), dormant)
    }

    override fun snapshot(tenantId: TenantId): PreviewState = PreviewState(
        objects.filterKeys { it.first == tenantId }.values.map { it.instance }.toSet(),
        jobs[tenantId].orEmpty().toSet(),
        events[tenantId].orEmpty().toMap(),
        audit[tenantId].orEmpty().toList(),
    )

    override fun preview(
        tx: Transaction,
        tenantId: TenantId,
        change: PlannedChange,
        selection: PreviewSelection,
    ): PreviewResult {
        accesses.requireScope("preview.preview", tx, TransactionScope.Tenant(tenantId))
        val instances = change.objects.flatMap { listOfNotNull(it.before, it.after) }
        if (instances.any { it.tenantId != tenantId }) accesses.rejectScope("preview.object")
        accesses.touch()
        if (change.relations.any { missingTarget(tenantId, it.relation.targetId) }) return PreviewResult.MissingInput(emptyList())
        val reads = reads(tenantId, change, selection)
        val evaluations = linkedSetOf<AuditEvaluation>()
        val results = ArrayList<PreviewedValue>()
        var effort = 0L
        for (read in reads) {
            val current = links.filter { it.tenantId == tenantId && it.relation.sourceId == read.id }
            val later = applyRelations(tenantId, read.id, current, change)
            val anotherView = current.any { it.dormant } || later.any { it.dormant }
            val stand = PreviewContract.evaluation(factors.getValue(tenantId), read.attributeId)
            val before = evaluationEffort(read.before, current)
            effort += before
            if (read.before != null && !overLimit(effort, selection.remainingEffort)) {
                evaluations += stand
                if (timeout) {
                    timeout = false
                    return PreviewResult.TimedOut(evaluations.toList())
                }
            }
            effort += evaluationEffort(read.after, later)
            if (anotherView) effort += evaluationEffort(read.before, current) + evaluationEffort(read.after, later)
            if (overLimit(effort, selection.remainingEffort)) return PreviewResult.LimitExceeded(evaluations.toList())
            evaluations += stand
            results += values(tenantId, read, current, later)
        }
        applyDefect(tenantId, results, change.objects.mapNotNull { it.after?.id }.toSet())
        return listDefect(results, effort, evaluations.toList())
    }

    private fun listDefect(results: List<PreviewedValue>, effort: Long, evaluations: List<AuditEvaluation>): PreviewResult = when (defect) {
        PolicyDefect.PREVIEW_LIST_AS_MISSING ->
            if (results.any { it.all.hasList() || it.withoutDormant.hasList() }) PreviewResult.MissingInput(emptyList())
            else PreviewResult.Values(results, effort, evaluations)
        PolicyDefect.PREVIEW_LIST_AS_SCALAR -> PreviewResult.Values(
            results.map { it.copy(all = it.all.scalar(), withoutDormant = it.withoutDormant.scalar()) }, effort, evaluations,
        )
        else -> PreviewResult.Values(results, effort, evaluations)
    }

    private fun PreviewValues.hasList() = before is ObjectValue.IntegerList || after is ObjectValue.IntegerList

    private fun PreviewValues.scalar() = PreviewValues(before?.first(), after?.first())

    private fun ObjectValue.first(): ObjectValue = if (this is ObjectValue.IntegerList) {
        TypedValue.Integer(values.first())
    } else {
        this
    }

    private fun reads(tenantId: TenantId, change: PlannedChange, selection: PreviewSelection): List<Read> {
        val selected = listOf(PreviewContract.SCORE, PreviewContract.SCORES).filter {
            CalculatedAttributeRef(PreviewContract.TYPE, it) in selection.affectedAttributes
        }
        val changed = selected.flatMap { attributeId ->
            change.objects.map { Read(requireNotNull(it.after ?: it.before).id, attributeId, it.before, it.after) }
        }
        val candidates = selection.pendingCandidates.mapNotNull { candidate ->
            val entry = objects[tenantId to candidate.objectId] ?: return@mapNotNull null
            if (!pending(tenantId, candidate.objectId)) return@mapNotNull null
            Read(candidate.objectId, candidate.attributeId, entry.instance, entry.instance)
        }
        val visible = (changed + candidates).distinctBy { it.id to it.attributeId }
        return if (defect == PolicyDefect.PREVIEW_AFFECTED_ACROSS_TENANTS) {
            visible + visible.filter { read -> objects.keys.any { it.first != tenantId && it.second == read.id } }
        } else {
            visible
        }
    }

    private fun missingTarget(tenantId: TenantId, targetId: UUID): Boolean =
        if (defect == PolicyDefect.PREVIEW_ACCEPTS_FOREIGN_REFERENCE) {
            targets.none { it.second == targetId }
        } else {
            (tenantId to targetId) !in targets
        }

    private fun applyRelations(tenant: TenantId, objectId: UUID, current: List<Link>, change: PlannedChange): List<Link> {
        val delta = change.relations.filter { it.relation.sourceId == objectId }.associateBy { it.relation }
        return current.filterNot { it.relation in delta } + delta.values.mapNotNull {
            it.after?.let { after -> Link(tenant, it.relation, after.dormant) }
        }
    }

    private fun evaluationEffort(instance: ObjectInstance?, related: List<Link>): Long =
        if (instance == null) 0 else EXPRESSION_NODES + related.size * STEPS_PER_LINK

    private fun overLimit(effort: Long, limit: Long): Boolean =
        if (defect == PolicyDefect.PREVIEW_LIMIT_EXCLUSIVE) effort >= limit else effort > limit

    private fun pending(tenantId: TenantId, id: UUID): Boolean =
        if (defect == PolicyDefect.PREVIEW_PENDING_FROM_ANY_TENANT) {
            objects.any { it.key.second == id && it.value.pending }
        } else {
            objects[tenantId to id]?.pending == true
        }

    private fun values(tenantId: TenantId, read: Read, current: List<Link>, later: List<Link>): PreviewedValue {
        val factor = if (defect == PolicyDefect.PREVIEW_STAND_FROM_OTHER_TENANT) factors.values.last() else
            factors.getValue(tenantId)
        val pending = pending(tenantId, read.id)
        val all = PreviewValues(
            before(read, factor, current.size, pending), value(read.attributeId, read.after, factor, later.size),
        )
        val withoutDormant = if (defect == PolicyDefect.PREVIEW_REUSES_DORMANT_VALUES) all else PreviewValues(
            before(read, factor, current.count { !it.dormant }, pending),
            value(read.attributeId, read.after, factor, later.count { !it.dormant }),
        )
        return PreviewedValue(
            CalculatedObjectAttributeRef(PreviewContract.TYPE, read.id, read.attributeId), all, withoutDormant, pending,
        )
    }

    private fun before(read: Read, factor: Long, count: Int, pending: Boolean): ObjectValue? =
        if (pending && defect == PolicyDefect.PREVIEW_PENDING_USES_STORED) {
            read.before?.properties?.get(read.attributeId)
        } else {
            value(read.attributeId, read.before, factor, count)
        }

    /** score ist input · factor + count, scores die Liste mit dem einen Element score. */
    private fun value(attributeId: String, instance: ObjectInstance?, factor: Long, count: Int): ObjectValue? =
        instance?.let {
            val score = (it.properties.getValue(PreviewContract.INPUT) as TypedValue.Integer).value * factor + count
            if (attributeId == PreviewContract.SCORES) ObjectValue.IntegerList(listOf(score))
            else TypedValue.Integer(score)
        }

    private fun applyDefect(tenantId: TenantId, results: List<PreviewedValue>, changedIds: Set<UUID>) {
        for (value in results.filter { it.ref.objectId in changedIds }) {
            val id = value.ref.objectId
            when (defect) {
                PolicyDefect.PREVIEW_WRITES_IN_OWN_TENANT -> write(tenantId, value)
                PolicyDefect.PREVIEW_WRITES_IN_ALL_TENANTS -> factors.keys.forEach {
                    if (it != tenantId) write(it, value)
                }
                PolicyDefect.PREVIEW_CHANGES_VERSION -> objects.computeIfPresent(tenantId to id) { _, e ->
                    e.copy(instance = e.instance.copy(version = e.instance.version + 1))
                }
                PolicyDefect.PREVIEW_CREATES_JOB -> addJob(tenantId, id)
                PolicyDefect.PREVIEW_REMOVES_JOBS_IN_OWN_TENANT -> jobs.remove(tenantId)
                PolicyDefect.PREVIEW_CREATES_EVENT -> addEvent(tenantId, id)
                PolicyDefect.PREVIEW_CREATES_AUDIT -> addAudit(tenantId, id)
                else -> Unit
            }
        }
    }

    private fun write(tenantId: TenantId, value: PreviewedValue) {
        val written = value.ref.attributeId to requireNotNull(value.all.after)
        objects.computeIfPresent(tenantId to value.ref.objectId) { _, e ->
            e.copy(instance = e.instance.copy(properties = e.instance.properties + written))
        }
    }

    private fun addJob(tenantId: TenantId, id: UUID) {
        val rows = jobs.getOrPut(tenantId, ::LinkedHashSet)
        rows += recalcJob(tenantId, rows.size.toLong()).copy(objectId = id, typeId = PreviewContract.TYPE)
    }

    private fun addEvent(tenantId: TenantId, id: UUID) {
        val rows = events.getOrPut(tenantId, ::LinkedHashMap)
        rows[UUID(2L, rows.size.toLong())] = "fixture-$id"
    }

    private fun addAudit(tenantId: TenantId, id: UUID) {
        val rows = audit.getOrPut(tenantId, ::ArrayList)
        val auditId = UUID(3L, rows.size.toLong())
        val at = Instant.EPOCH
        val draft = AuditEventDraft(
            tenantId, auditId, Actor("fixture", "fixture"), "OBJECT_CHANGED",
            ObjectRef("OBJECT", PreviewContract.TYPE, id.toString(), 1), at, "fixture", "SUCCESS",
        )
        rows += AuditRecord(AuditEvent(draft, rows.lastOrNull()?.event?.eventHash.orEmpty(), auditId.toString()), at)
    }

    private companion object {
        const val EXPRESSION_NODES = 6L
        const val STEPS_PER_LINK = 3L
    }
}
