package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.util.UUID

/** Der nur im Archivstart gebundene Wirkungsdienst verwendet die bestehenden Objekt-, Relations- und Folgebausteine. */
internal class ArchivedObjectDeletion(
    private val work: UnitOfWork,
    private val objects: ObjectStore,
    private val counters: CounterStore,
    private val catalog: CatalogView,
    private val mutations: ObjectMutationHooks,
    private val relations: ObjectRelationWriter,
    private val effects: ObjectWriteEffects,
    private val cleanup: ObjectDeletionCleanup,
    private val commands: ObjectCommandLedger,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val ids: () -> UUID,
    private val maxAttempts: Int,
) {
    /**
     * Eine bestätigte einzelne Archivzeile ist die Eingangsgrenze. Wiederholungen lesen den Typ erneut vor der Sperre.
     */
    fun apply(entry: DeletionEntry, binding: ArchiveReplayBinding): Boolean {
        val scope = TransactionScope.Tenant(entry.tenantId)
        val correlation = ids().toString()
        repeat(maxAttempts) {
            try {
                val planned =
                    work.execute(scope) { tx -> entry.objectId?.let { objects.typeOf(tx, entry.tenantId, it) } }
                return work.execute(scope) { tx -> applyLocked(tx, entry, planned, correlation, binding) }
            } catch (_: NoEffect) {
                return false
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT) throw unavailable(failure)
            } catch (failure: InitializationFailed) {
                throw failure
            } catch (failure: BlfException) {
                throw InitializationFailed(failure.code).also { it.initCause(failure) }
            } catch (failure: RuntimeException) {
                throw unavailable(failure)
            }
        }
        throw unavailable(null)
    }

    private fun applyLocked(tx: Transaction, entry: DeletionEntry, planned: String?, correlation: String,
        binding: ArchiveReplayBinding,
    ): Boolean {
        val tenant = entry.tenantId
        counters.lock(tx, tenant, CounterKey.Rights, CounterMode.ADVANCE)
        val current = binding.tenants.find(tx, tenant, LockMode.SHARED)
        if (current == null || current.state == TenantState.DELETED) throw NoEffect()
        val id = entry.objectId ?: throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "ArchiveRestore")
        mutations.lock(tx, tenant, MutationTargets(planned, deletesObject = true))
        if (planned != null) mutations.lockBeforeObjects(tx, tenant, listOf(MutationObjectReference(planned, id)))
        val subject = objects.lockReplaySubject(tx, tenant, id) ?: throw NoEffect()
        if (subject.typeId != planned) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        binding.requireCurrent(tx, tenant, subject)
        val before = checkNotNull(objects.find(tx, tenant, subject.typeId, id, true))
        if (before.tenantId != tenant) throw ScopeViolation()
        check(before.id == id && before.typeId == subject.typeId)
        val write = WriteContext(tenant, CAUSES, listOf(BOOTSTRAP), correlation,
            WritePath.LEADING_MODULE, WriteValidations.NONE)
        applyEffects(tx, before, subject, write, entry)
        return true
    }

    private fun applyEffects(tx: Transaction, before: ObjectInstance, subject: ReplaySubject,
        write: WriteContext, entry: DeletionEntry,
    ) {
        val currentRelations = attachedRelations(tx, before, subject)
        val plans = mutations.replayDeletion(tx, before, write.causes, write.correlationId)
        val own = ownAudit(plans, currentRelations)
        val auxiliary = auxiliaryObjects(tx, before, plans, currentRelations, own.keys)
        val participantEvents = plans.flatMap { it.auditEvents }
        check(participantEvents.all { it.tenantId == write.tenantId && it.correlationId == write.correlationId &&
            it.actor == BOOTSTRAP_ACTOR })
        val removedObjects = auxiliary + before
        removedObjects.forEach { cleanup.remove(tx, write.tenantId, it) }
        val (named, remaining) = currentRelations.partition { it.mutationRef() in own.keys }
        val namedEvents = removeRelations(tx, named, before, write)
            .filterNot { (relation, _) -> own[relation.mutationRef()] == true }.map { it.second }
        val auxiliaryEvents = auxiliary.map { removeObject(tx, it, write, entry) }
        val relationEvents = namedEvents + removeRelations(tx, remaining, before, write).map { it.second }
        val objectEvents = auxiliaryEvents + removeObject(tx, before, write, entry)
        val change = MutationChange(removedObjects.map { PlannedObjectChange(it, null, emptyMap()) },
            removedRelations = (named + remaining).map(RelationInstance::mutationRef))
        mutations.applied(tx, write.tenantId, change, write.causes, write.correlationId)
        audit.append(tx, TransactionScope.Tenant(write.tenantId), participantEvents + relationEvents + objectEvents +
            AuditEventDraft(write.tenantId, ids(), BOOTSTRAP_ACTOR, "CAUSES_UNKNOWN",
                ObjectRef("OBJECT", before.typeId, before.id.toString(), before.version + 1), clock.now(),
                write.correlationId, "EXECUTED"))
    }

    private fun removeRelations(tx: Transaction, removed: List<RelationInstance>, root: ObjectInstance,
        write: WriteContext) =
        removed.map { relation ->
            val eventId = effects.beforeRelationDeletion(tx, relation, write, root.id)
            relations.remove(tx, write.tenantId, relation, write.causes)
            relation to effects.relation(tx, relation, write, eventId)
        }

    private fun removeObject(tx: Transaction, stored: ObjectInstance, write: WriteContext,
        entry: DeletionEntry): AuditEventDraft {
        if (!objects.delete(tx, write.tenantId, stored.typeId, stored.id, stored.version)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        objects.recordDeletion(tx, write.tenantId, entry.copy(objectId = stored.id))
        commands.dropDigests(tx, write.tenantId, stored.id)
        return effects.deletedObject(tx, stored, write)
    }

    private fun attachedRelations(tx: Transaction, root: ObjectInstance,
        subject: ReplaySubject): List<RelationInstance> {
        val results = subject.relationTypeIds.sorted().flatMap { kind ->
            val declaration = catalog.relation(kind) ?: throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED,
                parameter = kind, tenantId = root.tenantId)
            val from = if (declaration.sourceTypeId == root.typeId) relations.bySource(tx, root.tenantId, kind, root.id)
                else emptyList()
            val to = if (declaration.definition.targetTypeId == root.typeId) relations.byTarget(tx, root.tenantId, kind,
                root.id)
                else emptyList()
            from + to
        }
        if (results.any { it.tenantId != root.tenantId }) throw ScopeViolation()
        return results.distinctBy { it.relationTypeId to it.relationId }
    }

    /**
     * Teilnehmer liefern für den Wiederanwendungsweg ausschließlich die geschuldeten Objekt-/Relationsfolgen und Audit.
     */
    private fun ownAudit(plans: List<RemovalEffect>, current: List<RelationInstance>): Map<RelationRef, Boolean> {
        check(plans.all { it.assignments.isEmpty() && it.records.isEmpty() && it.pending.isEmpty() &&
            it.identityMembership.identities.isEmpty() && it.identityMembership.principalLinks.isEmpty() })
        val available = current.map(RelationInstance::mutationRef).toSet()
        val named = plans.flatMap { it.relations }
        check(named.all { it.relation in available })
        return named.groupBy { it.relation }.mapValues { (_, rows) -> rows.any { it.ownAudit } }
    }

    private fun auxiliaryObjects(tx: Transaction, root: ObjectInstance, plans: List<RemovalEffect>,
        current: List<RelationInstance>, named: Set<RelationRef>,
    ): List<ObjectInstance> = plans.flatMap { it.objects }.distinct().map { requested ->
        check(requested.typeId != root.typeId || requested.objectId != root.id)
        check(current.any { relation -> relation.mutationRef() in named &&
            matchesAuxiliary(root, requested, relation) })
        val stored = checkNotNull(objects.find(tx, root.tenantId, requested.typeId, requested.objectId, true))
        if (stored.tenantId != root.tenantId) throw ScopeViolation()
        check(stored.typeId == requested.typeId && stored.id == requested.objectId)
        stored
    }

    private fun matchesAuxiliary(root: ObjectInstance, extra: MutationObjectReference,
        relation: RelationInstance): Boolean {
        val declaration = checkNotNull(catalog.relation(relation.relationTypeId))
        return (declaration.sourceTypeId == extra.typeId && relation.sourceId == extra.objectId &&
            declaration.definition.targetTypeId == root.typeId && relation.targetId == root.id) ||
            (declaration.definition.targetTypeId == extra.typeId && relation.targetId == extra.objectId &&
                declaration.sourceTypeId == root.typeId && relation.sourceId == root.id)
    }

    private fun unavailable(cause: Throwable?): InitializationFailed =
        InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(cause) }

    private class NoEffect : RuntimeException(null, null, false, false)

    private companion object {
        val BOOTSTRAP = ActorRecord("system", "bootstrap")
        val BOOTSTRAP_ACTOR = Actor("system", "bootstrap")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
    }
}
