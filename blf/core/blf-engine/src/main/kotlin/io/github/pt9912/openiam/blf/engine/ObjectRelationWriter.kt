package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.util.UUID

/** Liest und ändert Relationen in der Transaktion unter der Sperre ihrer Quelle (SPEC-441 Nr. 4 b)). */
internal class ObjectRelationWriter(
    private val objects: ObjectStore,
    private val catalog: CatalogView,
    private val authorization: AuthorizationStep,
    private val store: RelationStore?,
    private val markings: (String, String) -> RelationPortAccess?,
    private val ids: () -> UUID,
) {
    fun find(tx: Transaction, tenantId: TenantId, typeId: String, id: UUID): RelationInstance? =
        requiredStore().find(tx, tenantId, typeId, id)

    fun addition(
        tx: Transaction, caller: Caller, source: Resource, requested: RelationAddition,
    ): RelationAuthorization {
        val declaration = catalog.relation(requested.relationTypeId)
        val target = declaration?.let { targetRead(tx, caller, it, requested.targetId) }
        val write = Question("relation.create", source.copy(
            relationTypeId = requested.relationTypeId, targetId = requested.targetId,
        ))
        authorization.authorize(tx, caller, listOf(write))
        return RelationAuthorization(declaration, target?.let { listOf(it, write) } ?: listOf(write))
    }

    fun removal(
        tx: Transaction, caller: Caller, relationTypeId: String, source: Resource, relation: RelationInstance?,
    ): RelationAuthorization {
        val declaration = catalog.relation(relationTypeId)
        val target = if (declaration != null && relation != null) {
            targetRead(tx, caller, declaration, relation.targetId)
        } else null
        val questions = buildList {
            if (target != null) add(target)
            if (relation == null) add(Question(
                ObjectComponent.OBJECT_READ, Resource(ResourceKind.ALL_OF_TYPE, checkNotNull(source.typeId)),
            ))
            val resource = source.copy(relationTypeId = relationTypeId, targetId = relation?.targetId)
            add(Question("relation.delete", resource))
        }
        val remaining = if (target == null) questions else questions.drop(1)
        authorization.authorize(tx, caller, remaining)
        return RelationAuthorization(declaration, questions)
    }

    private fun targetRead(
        tx: Transaction, caller: Caller, declaration: RegisteredRelation, targetId: UUID,
    ): Question {
        val targetType = declaration.definition.targetTypeId
        if (objects.typeOf(tx, caller.tenantId, targetId) != targetType) throw BlfException(ErrorCode.RELATION_INVALID)
        val question = Question(ObjectComponent.OBJECT_READ, Resource(ResourceKind.OBJECT, targetType, targetId))
        try {
            authorization.authorize(tx, caller, listOf(question))
        } catch (denied: BlfException) {
            if (denied.code == ErrorCode.ACCESS_DENIED) throw BlfException(ErrorCode.RELATION_INVALID)
            throw denied
        }
        return question
    }

    fun managed(declaration: RegisteredRelation): Boolean =
        markings(declaration.sourceTypeId, declaration.definition.relationId)?.managed == true

    fun plan(
        tx: Transaction, tenantId: TenantId, sourceId: UUID?, definitions: List<RelationDefinition>,
        additions: List<RelationAddition>, removals: List<RelationInstance>,
    ): RelationPlan {
        val changes = definitions.map { definition ->
            val current = if (sourceId == null) emptyList() else bySource(tx, tenantId, definition.relationId, sourceId)
            val removing = removals.filter { it.relationTypeId == definition.relationId }
            val remaining = current.filterNot { it in removing }.associateBy { it.targetId }
            val requested = additions.filter { it.relationTypeId == definition.relationId }.distinct()
            val count = remaining.size + requested.count { it.targetId !in remaining }
            if (count < definition.min || definition.max?.let { count > it } == true) {
                throw BlfException(ErrorCode.RELATION_INVALID)
            }
            RelationPlan(removing, requested.map { it to remaining[it.targetId] })
        }
        return RelationPlan(changes.flatMap { it.removed }, changes.flatMap { it.requested })
    }

    fun apply(tx: Transaction, tenantId: TenantId, sourceId: UUID, plan: RelationPlan): AppliedRelations {
        plan.removed.forEach { remove(tx, tenantId, it) }
        val added = mutableListOf<RelationInstance>()
        val requested = plan.requested.map { (request, existing) ->
            existing ?: RelationInstance(tenantId, ids(), request.relationTypeId, sourceId, request.targetId, 1)
                .also { relation ->
                    try {
                        requiredStore().insert(tx, tenantId, relation)
                    } catch (conflict: StoreViolation) {
                        if (conflict.code != StoreViolationCode.RELATION_INVALID) throw conflict
                        throw BlfException(ErrorCode.RELATION_INVALID)
                    }
                    added += relation
                }
        }
        return AppliedRelations(plan.removed, added, requested)
    }

    fun remove(tx: Transaction, tenantId: TenantId, relation: RelationInstance) {
        if (!requiredStore().delete(tx, tenantId, relation.relationTypeId, relation.relationId, relation.version)) {
            throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
        }
    }

    fun bySource(tx: Transaction, tenantId: TenantId, typeId: String, source: UUID): List<RelationInstance> =
        all { after -> requiredStore().bySource(tx, tenantId, typeId, source, after, SCAN_SIZE) }

    fun byTarget(tx: Transaction, tenantId: TenantId, typeId: String, target: UUID): List<RelationInstance> =
        all { after -> requiredStore().byTarget(tx, tenantId, typeId, target, after, SCAN_SIZE) }

    fun lockUpdateRelations(
        tx: Transaction, tenantId: TenantId, snapshot: SchemaSnapshot?, command: ObjectUpdate,
    ): List<Pair<RelationToRemove, RelationInstance?>> {
        if (command.addRelations.isEmpty() && command.removeRelations.isEmpty()) return emptyList()
        val observed = command.removeRelations.associateWith { removal ->
            catalog.relation(removal.relationTypeId)?.let {
                find(tx, tenantId, removal.relationTypeId, removal.relationId)
                    ?.takeIf { it.sourceId == command.objectId }
            }
        }
        val source = snapshot?.let { RelationEnd(it.typeId, command.objectId) }
        lockCommandObjects(tx, tenantId, source, command.addRelations, observed.values.filterNotNull())
        return command.removeRelations.map { removal ->
            val current = catalog.relation(removal.relationTypeId)?.let {
                reread(tx, tenantId, removal.relationTypeId, removal.relationId, observed[removal],
                    command.objectId)
            }
            removal to current
        }
    }

    fun lockCommandObjects(
        tx: Transaction, tenantId: TenantId, source: RelationEnd?,
        additions: List<RelationAddition>, removals: List<RelationInstance>,
    ): Map<RelationEnd, ObjectInstance?> {
        val targets = additions.mapNotNull { target(it.relationTypeId, it.targetId) } +
            removals.mapNotNull { target(it.relationTypeId, it.targetId) }
        return lockObjects(tx, tenantId, targets + listOfNotNull(source))
    }

    /** Nach der Quellsperre zählt die aktuelle Relation. Ein neuer Endpunkt braucht einen neuen Sperrplan. */
    fun reread(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID,
        observed: RelationInstance?, source: UUID? = null,
    ): RelationInstance? {
        val found = find(tx, tenantId, relationTypeId, relationId)?.takeIf { source == null || it.sourceId == source }
        if (found != null && found != observed) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        return found
    }

    fun lockObjectRemoval(
        tx: Transaction, tenantId: TenantId, typeId: String, id: UUID, snapshot: SchemaSnapshot,
    ): ObjectRemovalLocks {
        val self = RelationEnd(typeId, id)
        val additional = incoming(tx, tenantId, self, markedOnly = true).map { (declaration, relation) ->
            RelationEnd(declaration.sourceTypeId, relation.sourceId)
        }
        val outgoing = outgoing(tx, tenantId, snapshot, id).mapNotNull { target(it.relationTypeId, it.targetId) }
        val locked = lockObjects(tx, tenantId, additional + outgoing + self)
        return ObjectRemovalLocks(locked[self], locked.keys)
    }

    fun objectRemovalRelations(
        tx: Transaction, stored: ObjectInstance, snapshot: SchemaSnapshot, locks: ObjectRemovalLocks,
    ): List<RelationInstance> {
        val incoming = incoming(tx, stored.tenantId, RelationEnd(stored.typeId, stored.id))
        for ((declaration, relation) in incoming) {
            if (!removedWithTarget(declaration)) throw BlfException(ErrorCode.OBJECT_REFERENCED)
            requireLocked(RelationEnd(declaration.sourceTypeId, relation.sourceId), locks)
        }
        val outgoing = outgoing(tx, stored.tenantId, snapshot, stored.id)
        outgoing.forEach { relation -> requireLocked(target(relation.relationTypeId, relation.targetId), locks) }
        return incoming.map { it.second } + outgoing
    }

    private fun target(relationTypeId: String, targetId: UUID): RelationEnd? =
        catalog.relation(relationTypeId)?.let { RelationEnd(it.definition.targetTypeId, targetId) }

    private fun requireLocked(end: RelationEnd?, locks: ObjectRemovalLocks) {
        if (end != null && end !in locks.ends) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    private fun outgoing(
        tx: Transaction, tenantId: TenantId, snapshot: SchemaSnapshot, id: UUID,
    ): List<RelationInstance> = snapshot.relationDefinitions.flatMap { declaration ->
        bySource(tx, tenantId, declaration.relationId, id)
    }

    private fun lockObjects(tx: Transaction, tenantId: TenantId, ends: List<RelationEnd>):
        Map<RelationEnd, ObjectInstance?> =
        ends.distinct().sortedWith(compareBy({ it.typeId }, { it.id.toString() })).associateWith { end ->
            objects.find(tx, tenantId, end.typeId, end.id, forUpdate = true)
        }

    private fun incoming(
        tx: Transaction, tenantId: TenantId, target: RelationEnd, markedOnly: Boolean = false,
    ): List<Pair<RegisteredRelation, RelationInstance>> =
        catalog.relationsTo(target.typeId).filter { !markedOnly || removedWithTarget(it) }.flatMap { declaration ->
            byTarget(tx, tenantId, declaration.definition.relationId, target.id)
                .filter { it.sourceId != target.id || declaration.sourceTypeId != target.typeId }
                .map { declaration to it }
        }

    private fun removedWithTarget(declaration: RegisteredRelation): Boolean =
        markings(declaration.sourceTypeId, declaration.definition.relationId)?.removedWithTarget == true

    private fun requiredStore(): RelationStore = store ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

    private fun all(page: (UUID?) -> List<RelationInstance>): List<RelationInstance> = buildList {
        var after: UUID? = null
        do {
            val next = page(after)
            addAll(next)
            after = next.lastOrNull()?.relationId
        } while (next.size == SCAN_SIZE)
    }

    private companion object {
        const val SCAN_SIZE = 100
    }
}

internal data class RelationEnd(val typeId: String, val id: UUID)

internal data class ObjectRemovalLocks(val stored: ObjectInstance?, val ends: Set<RelationEnd>)

internal data class RelationAuthorization(val declaration: RegisteredRelation?, val questions: List<Question>)

internal data class RelationPlan(
    val removed: List<RelationInstance>,
    val requested: List<Pair<RelationAddition, RelationInstance?>>,
) {
    val changes: Boolean get() = removed.isNotEmpty() || requested.any { it.second == null }
}

internal data class AppliedRelations(
    val removed: List<RelationInstance>,
    val added: List<RelationInstance>,
    val requested: List<RelationInstance>,
)
