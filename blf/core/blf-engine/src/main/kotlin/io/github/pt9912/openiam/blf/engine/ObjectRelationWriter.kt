package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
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
    private val store: RelationStore?,
    private val markings: (String, String) -> RelationPortAccess?,
    private val ids: () -> UUID,
    private val standCauses: StandCauseStore? = null,
    private val beforeObjectLocks: (Transaction, TenantId, List<RelationEnd>) -> Unit,
) {
    fun find(tx: Transaction, tenantId: TenantId, typeId: String, id: UUID): RelationInstance? =
        requiredStore().find(tx, tenantId, typeId, id)

    fun addition(
        tx: Transaction, caller: Caller, source: Resource, requested: RelationAddition,
        authorization: AuthorizationStep,
    ): RelationAuthorization {
        val declaration = catalog.relation(requested.relationTypeId)
        val target = declaration?.let { targetRead(tx, caller, it, requested.targetId, authorization) }
        val write = Question("relation.create", source.copy(
            relationTypeId = requested.relationTypeId, targetId = requested.targetId,
        ))
        authorization.authorize(tx, caller, listOf(write))
        return RelationAuthorization(declaration, target?.let { listOf(it, write) } ?: listOf(write))
    }

    /**
     * Die Leserechte an Stelle einer entfernten Relation: das Ziel, ohne Relation Quell- und Zieltyp, ohne Deklaration
     * allein die genannte Kennung (SPEC-383 Nr. 4 a) und b)).
     */
    fun removalReads(relationTypeId: String, relation: RelationInstance?): List<Question> {
        val declaration = catalog.relation(relationTypeId) ?: return listOf(typeRead(relationTypeId))
        val targetType = declaration.definition.targetTypeId
        if (relation == null) return listOf(typeRead(declaration.sourceTypeId), typeRead(targetType))
        return readQuestions(Resource(ResourceKind.OBJECT, targetType, relation.targetId))
    }

    /** Fragt `relation.delete` allein für eine vorhandene [relation]; ohne sie ist kein Ziel bekannt. */
    fun removal(
        tx: Transaction, caller: Caller, relationTypeId: String, source: Resource, relation: RelationInstance?,
        authorization: AuthorizationStep,
    ): RelationAuthorization {
        val questions = listOfNotNull(relation?.let {
            Question("relation.delete", source.copy(relationTypeId = relationTypeId, targetId = it.targetId))
        })
        if (questions.isNotEmpty()) authorization.authorize(tx, caller, questions)
        return RelationAuthorization(catalog.relation(relationTypeId), questions)
    }

    private fun typeRead(typeId: String) =
        Question(ObjectComponent.OBJECT_READ, Resource(ResourceKind.ALL_OF_TYPE, typeId))

    /** Ein fehlendes und ein nicht lesbares Ziel einer Anlage enden gleich mit `RELATION_INVALID` (SPEC-126). */
    private fun targetRead(
        tx: Transaction, caller: Caller, declaration: RegisteredRelation, targetId: UUID,
        authorization: AuthorizationStep,
    ): Question {
        val targetType = declaration.definition.targetTypeId
        if (objects.find(tx, caller.tenantId, targetType, targetId, forUpdate = false) == null) {
            throw BlfException(ErrorCode.RELATION_INVALID)
        }
        val question = Question(ObjectComponent.OBJECT_READ, Resource(ResourceKind.OBJECT, targetType, targetId))
        try {
            authorization.requireAllowed(tx, caller, question)
        } catch (denied: BlfException) {
            if (denied.code == ErrorCode.ACCESS_DENIED) throw BlfException(ErrorCode.RELATION_INVALID)
            throw denied
        }
        return question
    }

    fun managed(declaration: RegisteredRelation): Boolean =
        markings(declaration.sourceTypeId, declaration.definition.relationId)?.managed == true

    /**
     * Unterschied zwischen dem Stand vor und nach der Änderung je Relationsart (SPEC-440 Nr. 2 e), SPEC-401 Nr. 1 d)):
     * Eine Relation in [removals], deren Ziel [additions] derselben Art nennt, bleibt bestehen und paart sich mit der
     * Anfrage; Kardinalität und `changes` sehen allein den Unterschied.
     */
    fun plan(
        tx: Transaction, tenantId: TenantId, sourceId: UUID?, definitions: List<RelationDefinition>,
        additions: List<RelationAddition>, removals: List<RelationInstance>,
    ): RelationPlan {
        val changes = definitions.map { definition ->
            val current = if (sourceId == null) emptyList() else bySource(tx, tenantId, definition.relationId, sourceId)
            val requested = additions.filter { it.relationTypeId == definition.relationId }.distinct()
            val kept = requested.map { it.targetId }.toSet()
            val removing = removals.filter { it.relationTypeId == definition.relationId && it.targetId !in kept }
            val remaining = current.filterNot { it in removing }.associateBy { it.targetId }
            val count = remaining.size + requested.count { it.targetId !in remaining }
            if (count < definition.min || definition.max?.let { count > it } == true) {
                throw BlfException(ErrorCode.RELATION_INVALID)
            }
            RelationPlan(removing, requested.map { it to remaining[it.targetId] })
        }
        return RelationPlan(changes.flatMap { it.removed }, changes.flatMap { it.requested })
    }

    fun apply(
        tx: Transaction, tenantId: TenantId, sourceId: UUID, plan: RelationPlan, causes: CauseSet,
    ): AppliedRelations {
        plan.removed.forEach { remove(tx, tenantId, it, causes) }
        val added = mutableListOf<RelationInstance>()
        val requested = plan.requested.map { (request, existing) ->
            existing?.also { relation ->
                val sourceType = checkNotNull(catalog.relation(relation.relationTypeId)).sourceTypeId
                unchanged(tx, tenantId, StandKey.Edges(sourceType, relation.sourceId, relation.relationTypeId), causes)
            } ?: RelationInstance(tenantId, ids(), request.relationTypeId, sourceId, request.targetId, 1)
                .also { relation ->
                    try {
                        requiredStore().insert(tx, tenantId, relation, causes)
                    } catch (conflict: StoreViolation) {
                        throw BlfException(INSERT_VIOLATIONS[conflict.code] ?: throw conflict)
                    }
                    added += relation
                }
        }
        return AppliedRelations(plan.removed, added, requested)
    }

    /** Vereinigt die Urheber einer verlangten, bereits bestehenden oder wirkungsgleichen Kantenmenge. */
    fun unchanged(tx: Transaction, tenantId: TenantId, stand: StandKey.Edges, causes: CauseSet) {
        val store = standCauses ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        store.unite(tx, tenantId, stand, causes)
    }

    fun remove(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
        val removed = requiredStore().delete(tx, tenantId, relation.relationTypeId, relation.relationId,
            relation.version, causes)
        if (!removed) {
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

    fun prepareObjectRemoval(
        tx: Transaction, tenantId: TenantId, id: UUID, snapshot: SchemaSnapshot?,
    ): ObjectRemovalLocks {
        if (snapshot == null) return ObjectRemovalLocks(null, emptySet(), null)
        val declarations = catalog.deletionDeclarations(snapshot.typeId)
        if (declarations == null) {
            val stored = objects.find(tx, tenantId, snapshot.typeId, id, forUpdate = false)
            return ObjectRemovalLocks(stored, emptySet(), null)
        }
        val self = RelationEnd(snapshot.typeId, id)
        if (declarations.participantRequired) {
            val locked = lockObjects(tx, tenantId, listOf(self))
            return ObjectRemovalLocks(locked[self], emptySet(), declarations)
        }
        val removable = declarations.incomingRelations.filter { it.removedWithTarget }
        val additional = incoming(tx, tenantId, self, removable).map { (declaration, relation) ->
            RelationEnd(declaration.sourceTypeId, relation.sourceId)
        }
        val outgoing = outgoing(tx, tenantId, snapshot, id).map { (definition, relation) ->
            RelationEnd(definition.targetTypeId, relation.targetId)
        }
        val locked = lockObjects(tx, tenantId, additional + outgoing + self)
        return ObjectRemovalLocks(locked[self], locked.keys, declarations)
    }

    fun objectRemovalRelations(
        tx: Transaction, stored: ObjectInstance, snapshot: SchemaSnapshot, locks: ObjectRemovalLocks,
    ): List<RelationInstance> {
        val targetEnd = RelationEnd(stored.typeId, stored.id)
        val incoming = incoming(tx, stored.tenantId, targetEnd, checkNotNull(locks.declarations).incomingRelations)
        for ((declaration, relation) in incoming) {
            if (!declaration.removedWithTarget) throw BlfException(ErrorCode.OBJECT_REFERENCED)
            requireLocked(RelationEnd(declaration.sourceTypeId, relation.sourceId), locks)
        }
        val outgoing = outgoing(tx, stored.tenantId, snapshot, stored.id)
        for ((definition, relation) in outgoing) {
            requireLocked(RelationEnd(definition.targetTypeId, relation.targetId), locks)
        }
        return incoming.map { it.second } + outgoing.map { it.second }
    }

    private fun target(relationTypeId: String, targetId: UUID): RelationEnd? =
        catalog.relation(relationTypeId)?.let { RelationEnd(it.definition.targetTypeId, targetId) }

    private fun requireLocked(end: RelationEnd, locks: ObjectRemovalLocks) {
        if (end !in locks.ends) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    private fun outgoing(
        tx: Transaction, tenantId: TenantId, snapshot: SchemaSnapshot, id: UUID,
    ): List<Pair<RelationDefinition, RelationInstance>> = snapshot.relationDefinitions.flatMap { declaration ->
        bySource(tx, tenantId, declaration.relationId, id).map { declaration to it }
    }

    private fun lockObjects(
        tx: Transaction, tenantId: TenantId, ends: List<RelationEnd>,
    ): Map<RelationEnd, ObjectInstance?> {
        val ordered = ends.distinct().sortedWith(compareBy({ it.typeId }, { it.id.toString() }))
        beforeObjectLocks(tx, tenantId, ordered)
        return ordered.associateWith { end -> objects.find(tx, tenantId, end.typeId, end.id, forUpdate = true) }
    }

    private fun incoming(
        tx: Transaction, tenantId: TenantId, target: RelationEnd, declarations: List<RegisteredRelation>,
    ): List<Pair<RegisteredRelation, RelationInstance>> =
        declarations.flatMap { declaration ->
            byTarget(tx, tenantId, declaration.definition.relationId, target.id)
                .filter { it.sourceId != target.id || declaration.sourceTypeId != target.typeId }
                .map { declaration to it }
        }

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

        /** Codes, die `RelationStore.insert` nach SPEC-441 Nr. 4 c) meldet, und der Code, den [apply] daraus wirft. */
        val INSERT_VIOLATIONS = mapOf(
            StoreViolationCode.RELATION_INVALID to ErrorCode.RELATION_INVALID,
            StoreViolationCode.UNIQUENESS_VIOLATED to ErrorCode.UNIQUENESS_VIOLATED,
        )
    }
}

internal data class RelationEnd(val typeId: String, val id: UUID)

internal data class ObjectRemovalLocks(
    val stored: ObjectInstance?,
    val ends: Set<RelationEnd>,
    val declarations: DeletionDeclarations?,
)

internal data class RelationAuthorization(val declaration: RegisteredRelation?, val questions: List<Question>)

/** Eine Relationsart ohne Deklaration endet vor Existenz und Version des Objekts (SPEC-440 Nr. 5 f)). */
internal fun checkDeclared(auth: List<RelationAuthorization>, rejection: ObjectRejectionTarget) {
    if (auth.any { it.declaration == null }) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
}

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
