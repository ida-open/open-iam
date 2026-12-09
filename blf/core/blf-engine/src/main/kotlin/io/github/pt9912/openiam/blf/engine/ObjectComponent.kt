package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.model.loadRejection
import java.util.UUID

/**
 * Object-Komponente: setzt `ObjectCommandPort` und `ObjectQueryPort` als Transaktionsskript um (SPEC-440 Nr. 5).
 * Reihenfolge eines ändernden Aufrufs: Form, Rechtezähler, Mandant und Principal, Ledger, Berechtigung,
 * Existenz und Version, Schema, Objekt, Outbox, Mitschreibende, Ledger-Aufzeichnung und Audit. Eine Abweisung wegen
 * unbekannter Typ- oder Attributkennung oder mit `OBJECT_NOT_FOUND` erfasst ein Ereignis `REJECTED` nach SPEC-442.
 * Bei `CONFLICT` läuft das Skript erneut, insgesamt höchstens [maxAttempts] mal (SPEC-441 Nr. 2 e)).
 *
 * Objekt- und Relationsereignisse gehen über [events] in die Outbox. Das Objekt und seine eingebetteten
 * Relationsänderungen werden in derselben Transaktion geschrieben (SPEC-440 Nr. 2 c)).
 *
 * Grenze: Geschützte Schreibwerte, synchrone Validierungsregeln und die Prüfung auf eigene Vorteile aus
 * Objektlöschungen und Relationsänderungen liegen außerhalb des geteilten Schreibpfads (SPEC-440 Nr. 5).
 * Ohne die Löschbereinigung bleiben Objekte mit Tresorwerten in ihrer Historie oder offenen Aufgaben erhalten.
 * Eine erfolglose Modell- oder Identitätsprüfung mit Auditereignis nimmt den Rechtezähler geteilt (SPEC-442 Nr. 1 c)).
 */
class ObjectComponent(
    private val unitOfWork: UnitOfWork,
    private val objects: ObjectStore,
    events: EventWriter,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    private val catalog: CatalogView,
    private val participants: List<MutationParticipant>,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
    private val maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    private val recalculation: RecalculationScheduler? = null,
    ledger: CommandLedger? = null,
    counters: CounterStore? = null,
    private val pseudonymKeys: PseudonymKeyProvider? = null,
    private val isManagedType: (String) -> Boolean = { false },
    private val modelAttributeChecks: Boolean = false,
    relations: RelationStore? = null,
    relationAccess: (String, String) -> RelationPortAccess? = { _, _ -> null },
    private val initialized: () -> Boolean = { true },
    private val effectIds: () -> UUID = ids,
) : ObjectCommandPort, ObjectQueryPort {
    private val ledger = ledger ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val counters = counters ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val queries = ObjectListings(objects, catalog, authorization, relations, relationAccess)
    private val relationWriter = ObjectRelationWriter(objects, catalog, authorization, relations, relationAccess, ids)
    private val writer = EngineObjectWriter(objects, catalog, events, clock, ids, recalculation, effectIds)

    init {
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        checkRelationForm(command.relations.map { it.relationTypeId })
        val properties = command.properties.mapValues { (_, value) -> checkNotNull(normalizeObjectValue(value)) }
        val changes = listOf(ObjectWriteChange.Create(command.typeId, command.schemaVersion, properties))
        val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
            "typeId" to command.typeId, "schemaVersion" to command.schemaVersion,
            "relations" to command.relations.map(::additionContent),
        ), properties)
        return transaction(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId, changes)
            val key = key(caller, "ObjectCommandPort.create", command.commandId)
            val snapshot = catalog.snapshot(command.typeId)
            val protected = protectedAttributes(snapshot)
            replay(tx, caller, key, content, protected)?.let {
                return@transaction ObjectCommandResultJson.read(it.result)
            }
            val handle = writer.open(tx, writeContext(caller), changes)
            val resource = Resource(ResourceKind.NEW, command.typeId, proposed = properties - protected,
                proposedProtected = protected.intersect(properties.keys),
                proposedRelations = command.relations.map { ProposedRelation(it.relationTypeId, it.targetId) })
            val questions = writeQuestions(Question(OBJECT_CREATE, resource), properties.keys)
            authorization.authorize(tx, caller, questions)
            val relationAuth = command.relations.map { relationWriter.addition(tx, caller, resource, it) }
            val rejection = RejectionTarget(caller, AUDIT_CREATE, command.typeId, objectId = null)
            checkManaged(snapshot?.typeId, relationAuth, rejection)
            val recorded = (questions + relationAuth.flatMap { it.questions }).map {
                it.copy(resource = it.resource.copy(
                    proposed = null, proposedProtected = null, proposedRelations = null,
                ))
            }
            applyWrite(tx, handle, rejection, key, recorded, caller, { digestForWrite(content, protected) }) {
                embeddedPlan(tx, caller, snapshot, null, command.relations, emptyList(), relationAuth)
            }
        }
    }

    override fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        checkRelationForm(command.addRelations.map { it.relationTypeId } +
            command.removeRelations.map { it.relationTypeId })
        val properties = command.properties.mapValues { (_, value) -> normalizeObjectValue(value) }
        val changes = listOf(ObjectWriteChange.Update(
            command.typeId, command.objectId, command.expectedVersion, command.schemaVersion, properties,
        ))
        val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
            "typeId" to command.typeId, "objectId" to command.objectId.toString(),
            "expectedVersion" to command.expectedVersion, "schemaVersion" to command.schemaVersion,
            "addRelations" to command.addRelations.map(::additionContent),
            "removeRelations" to command.removeRelations.map {
                mapOf("relationTypeId" to it.relationTypeId, "relationId" to it.relationId.toString(),
                    "expectedVersion" to it.expectedVersion)
            },
        ), properties)
        return transaction(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId, changes)
            val key = key(caller, "ObjectCommandPort.update", command.commandId)
            val snapshot = catalog.snapshot(command.typeId)
            val protected = protectedAttributes(snapshot)
            replay(tx, caller, key, content, protected)?.let {
                return@transaction ObjectCommandResultJson.read(it.result)
            }
            val handle = writer.open(tx, writeContext(caller), changes)
            val question = Question(OBJECT_UPDATE, resourceOf(command.typeId, handle.before))
            val questions = writeQuestions(question, properties.keys)
            authorization.authorize(tx, caller, questions)
            val removals = command.removeRelations.map { removal ->
                val found = if (catalog.relation(removal.relationTypeId) != null) {
                    relationWriter.find(tx, tenantId, removal.relationTypeId, removal.relationId)
                } else null
                removal to found?.takeIf { it.sourceId == command.objectId }
            }
            val relationAuth = command.addRelations.map { relationWriter.addition(tx, caller, question.resource, it) } +
                removals.map { (removal, found) ->
                    relationWriter.removal(tx, caller, removal.relationTypeId, question.resource, found)
                }
            val rejection = RejectionTarget(caller, AUDIT_UPDATE, command.typeId, command.objectId)
            checkManaged(snapshot?.typeId, relationAuth, rejection)
            val recorded = questions + relationAuth.flatMap { it.questions }
            applyWrite(tx, handle, rejection, key, recorded, caller, { digestForWrite(content, protected) }) {
                embeddedPlan(tx, caller, snapshot, command.objectId, command.addRelations, removals, relationAuth)
            }
        }
    }

    private fun additionContent(addition: RelationAddition): Map<String, String> =
        mapOf("relationTypeId" to addition.relationTypeId, "targetId" to addition.targetId.toString())

    private fun checkManaged(typeId: String?, auth: List<RelationAuthorization>, rejection: RejectionTarget) {
        if (typeId?.let(isManagedType) == true || auth.any { it.declaration?.let(relationWriter::managed) == true }) {
            throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
        }
    }

    private fun embeddedPlan(
        tx: Transaction, caller: Caller, snapshot: SchemaSnapshot?, sourceId: UUID?, additions: List<RelationAddition>,
        removals: List<Pair<RelationToRemove, RelationInstance?>>, authorizations: List<RelationAuthorization>,
    ): RelationPlan {
        val type = checkNotNull(snapshot)
        for (access in authorizations) {
            val declaration = access.declaration
                ?: throw AuditableObjectWriteRejection(ErrorCode.SCHEMA_VALIDATION_FAILED)
            if (declaration.sourceTypeId != type.typeId) throw BlfException(ErrorCode.RELATION_INVALID)
        }
        val removed = removals.map { (command, found) ->
            val relation = found ?: throw AuditableObjectWriteRejection(ErrorCode.OBJECT_NOT_FOUND)
            checkVersion(relation.version, command.expectedVersion)
            relation
        }.distinct()
        val touched = (additions.map { it.relationTypeId } + removed.map { it.relationTypeId }).toSet()
        val definitions = type.relationDefinitions.filter { it.relationId in touched || sourceId == null }
        return relationWriter.plan(tx, caller.tenantId, sourceId, definitions, additions, removed)
    }

    private fun applyWrite(
        tx: Transaction, handle: WriteHandle, rejection: RejectionTarget, key: CommandKey,
        questions: List<Question>, caller: Caller, digestForWrite: () -> CommandDigest,
        planRelations: () -> RelationPlan,
    ): ObjectWriteResult = try {
        writer.validate(handle)
        val plan = planRelations()
        if (plan.changes) checkActiveModel(tx, caller, rejection)
        val digest = digestForWrite()
        val applied = writer.apply(handle)
        val objectResult = applied.results.single().result
        val related = relationWriter.apply(tx, key.tenantId, objectResult.objectId, plan)
        val events = applied.auditEvents + relationEvents(tx, caller, related)
        if (applied.changes.isNotEmpty()) participants.forEach { it.apply(tx, key.tenantId, applied.changes) }
        val result = objectResult.copy(relations = related.requested.map {
            WrittenRelation(it.relationTypeId, it.relationId, it.targetId)
        })
        val subjects = applied.subjects + (related.requested + related.removed).map { it.targetId }
        record(tx, key, digest, questions, result, subjects.distinct())
        if (events.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(key.tenantId), events)
        result
    } catch (rejectionFromWriter: AuditableObjectWriteRejection) {
        throw rejection.of(rejectionFromWriter.code)
    }

    private fun relationEvents(tx: Transaction, caller: Caller, applied: AppliedRelations): List<AuditEventDraft> {
        val write = writeContext(caller)
        return applied.removed.map { writer.effects.relation(tx, it, write, deleted = true) } +
            applied.added.map { writer.effects.relation(tx, it, write, deleted = false) }
    }

    private fun writeContext(caller: Caller): WriteContext {
        val actor = ActorRecord(caller.principal.issuer, caller.principal.principalId)
        return WriteContext(
            caller.tenantId, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor)), listOf(actor),
            caller.call.correlationId, WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
        )
    }

    private fun resolveWriter(
        tx: Transaction, context: SecurityContext, tenantId: TenantId, changes: List<ObjectWriteChange>? = null,
    ): Caller {
        val mode = changes?.let { writer.prepare(tx, tenantId, it) } ?: CounterMode.SHARED
        counters.lock(tx, tenantId, CounterKey.Rights, mode)
        val caller = authorization.resolve(tx, context, LockMode.SHARED)
        authorization.authorize(tx, caller, emptyList())
        return caller
    }

    private fun key(caller: Caller, operation: String, commandId: String) = CommandKey(
        caller.tenantId, CommandCaller.Principal(caller.principal.issuer, caller.principal.principalId),
        operation, commandId,
    )

    private fun protectedAttributes(snapshot: SchemaSnapshot?): Set<String> =
        snapshot?.propertyDefinitions.orEmpty().filter { it.pseudonymization != Pseudonymization.NONE }
            .mapTo(mutableSetOf()) { it.attributeId }

    private fun digestForWrite(content: ObjectCommandContent, protected: Set<String>): CommandDigest {
        val digest = content.fresh(protected, pseudonymKeys)
        if (content.properties.keys.any { it in protected }) throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        return digest
    }

    private fun replay(
        tx: Transaction,
        caller: Caller,
        key: CommandKey,
        content: ObjectCommandContent,
        protected: Set<String>,
    ): CommandReplay? {
        val replay = ledger.lookup(tx, key) { content.replay(protected, pseudonymKeys, it) } ?: return null
        val questions = replay.questions.map { question ->
            val resource = question.resource
            val now = when (resource.kind) {
                ResourceKind.NEW -> resource.copy(
                    proposed = content.properties.filterValues { it != null }
                        .mapValues { checkNotNull(it.value) } - protected,
                    proposedProtected = protected.intersect(content.properties.keys),
                )
                ResourceKind.OBJECT -> {
                    val typeId = checkNotNull(resource.typeId)
                    val exists = objects.find(tx, caller.tenantId, typeId, checkNotNull(resource.objectId), false)
                    if (exists == null) resource.copy(kind = ResourceKind.ALL_OF_TYPE, objectId = null) else resource
                }
                else -> resource
            }
            question.copy(resource = now)
        }
        authorization.authorize(tx, caller, questions)
        return replay
    }

    private fun record(
        tx: Transaction, key: CommandKey, digest: CommandDigest, questions: List<Question>, reply: ObjectWriteResult,
        subjects: List<UUID>,
    ) {
        ledger.record(tx, key, digest, CommandReplay(questions, ObjectCommandResultJson.write(reply)), subjects)
    }

    override fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance {
        val tenantId = checkForm(context, commandId = null, typeId = typeId, attributeIds = emptySet())
        return transaction(tenantId) { tx ->
            if (modelAttributeChecks) counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            val caller = authorization.resolve(tx, context, LockMode.SHARED)
            val snapshot = catalog.snapshot(typeId)
            val stored = snapshot?.let { objects.find(tx, tenantId, typeId, objectId, forUpdate = modelAttributeChecks) }
            authorization.authorize(tx, caller, listOf(Question(OBJECT_READ, resourceOf(typeId, stored))))
            if (snapshot == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekannter Typ")
            readable(tx, caller, stored ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND))
        }
    }

    private fun writeQuestions(objectQuestion: Question, properties: Set<String>): List<Question> =
        listOf(objectQuestion) + if (modelAttributeChecks) properties.sorted().map {
            Question("attribute.write", objectQuestion.resource.copy(attributeId = it))
        } else emptyList()

    private fun readable(tx: Transaction, caller: Caller, stored: ObjectInstance): ObjectInstance {
        if (!modelAttributeChecks) return stored
        val ids = stored.properties.keys.sorted()
        val decisions = authorization.authorize(tx, caller, ids.map {
            Question("attribute.read", resourceOf(stored.typeId, stored).copy(attributeId = it))
        })
        val hidden = ids.zip(decisions).filter { (_, decision) -> decision.outcome == PolicyDecision.Outcome.HIDE }
            .map { (id, _) -> id }
        return stored.copy(properties = stored.properties - hidden.toSet())
    }

    override fun delete(context: SecurityContext, command: ObjectDeletion): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, emptySet())
        return transaction(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId)
            val key = key(caller, "ObjectCommandPort.delete", command.commandId)
            val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
                "typeId" to command.typeId, "objectId" to command.objectId.toString(),
                "expectedVersion" to command.expectedVersion,
            ), emptyMap())
            replay(tx, caller, key, content, emptySet())?.let {
                return@transaction ObjectCommandResultJson.read(it.result)
            }
            val snapshot = catalog.snapshot(command.typeId)
            val stored = snapshot?.let { objects.find(tx, tenantId, command.typeId, command.objectId, true) }
            val questions = listOf(Question("object.delete", resourceOf(command.typeId, stored)))
            authorization.authorize(tx, caller, questions)
            val rejection = RejectionTarget(caller, "OBJECT_DELETE", command.typeId, command.objectId)
            checkManaged(snapshot?.typeId, emptyList(), rejection)
            if (snapshot == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            val before = stored ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            checkVersion(before.version, command.expectedVersion)
            val relations = objectRemovalRelations(tx, before, snapshot)
            checkActiveModel(tx, caller, rejection)
            checkDeletionCleanup(tx, before, rejection)
            val removed = relationWriter.apply(tx, tenantId, before.id, RelationPlan(relations, emptyList()))
            try {
                if (!objects.delete(tx, tenantId, before.typeId, before.id, before.version)) {
                    throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
                }
            } catch (conflict: StoreViolation) {
                if (conflict.code != StoreViolationCode.OBJECT_REFERENCED) throw conflict
                throw BlfException(ErrorCode.OBJECT_REFERENCED)
            }
            objects.recordDeletion(tx, tenantId, DeletionEntry(tenantId, before.id, clock.now()))
            val deletionEvent = writer.effects.deletedObject(tx, before, writeContext(caller))
            val events = relationEvents(tx, caller, removed) + deletionEvent
            val result = objectWriteResult(before).copy(version = before.version + 1)
            record(tx, key, content.fresh(emptySet(), pseudonymKeys), questions, result, listOf(before.id))
            audit.append(tx, TransactionScope.Tenant(tenantId), events)
            result
        }
    }

    private fun objectRemovalRelations(tx: Transaction, stored: ObjectInstance, snapshot: SchemaSnapshot):
        List<RelationInstance> {
        val incoming = catalog.relationsTo(stored.typeId).flatMap { declaration ->
            val references = relationWriter.byTarget(tx, stored.tenantId, declaration.definition.relationId, stored.id)
                .filter { it.sourceId != stored.id }
            if (references.isNotEmpty() && !relationWriter.removedWithTarget(declaration)) {
                throw BlfException(ErrorCode.OBJECT_REFERENCED)
            }
            references
        }
        val outgoing = snapshot.relationDefinitions.flatMap { declaration ->
            relationWriter.bySource(tx, stored.tenantId, declaration.relationId, stored.id)
        }
        return incoming + outgoing
    }

    private fun checkDeletionCleanup(tx: Transaction, stored: ObjectInstance, rejection: RejectionTarget) {
        if (objects.versions(tx, stored.tenantId, stored.typeId, stored.id).any { version ->
                version.properties.values.any { it is PseudonymizedValue }
            }
        ) throw rejection.of(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        if (recalculation?.deletionNeedsCleanup(tx, stored) == true) {
            throw rejection.of(ErrorCode.POLICY_UNAVAILABLE)
        }
    }

    override fun createRelation(context: SecurityContext, command: RelationCreation): RelationWriteResult {
        val tenantId = checkForm(context, command.commandId, command.relationTypeId, emptySet())
        return transaction(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId)
            val key = key(caller, "ObjectCommandPort.createRelation", command.commandId)
            val requested = RelationAddition(command.relationTypeId, command.targetId)
            val content = ObjectCommandContent(tenantId, command.relationTypeId, additionContent(requested) +
                ("sourceId" to command.sourceId.toString()), emptyMap())
            replay(tx, caller, key, content, emptySet())?.let {
                return@transaction ObjectCommandResultJson.readRelation(it.result)
            }
            val declaration = catalog.relation(command.relationTypeId)
            val foundType = objects.typeOf(tx, tenantId, command.sourceId)
            val typeId = foundType ?: declaration?.sourceTypeId ?: command.relationTypeId
            val stored = foundType?.let { objects.find(tx, tenantId, it, command.sourceId, true) }
            val authorized = relationWriter.addition(tx, caller, resourceOf(typeId, stored), requested)
            val rejection = RejectionTarget(caller, "RELATION_CREATE", command.relationTypeId, null)
            checkManaged(declaration?.sourceTypeId, listOf(authorized), rejection)
            if (declaration == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            if (stored == null) throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            if (stored.typeId != declaration.sourceTypeId) throw BlfException(ErrorCode.RELATION_INVALID)
            val plan = relationWriter.plan(tx, tenantId, stored.id, listOf(declaration.definition), listOf(requested),
                emptyList())
            if (plan.changes) checkActiveModel(tx, caller, rejection)
            val applied = relationWriter.apply(tx, tenantId, stored.id, plan)
            val relation = applied.requested.single()
            val result = RelationWriteResult(relation.relationId, relation.version)
            finishRelation(tx, caller, key, content, authorized.questions, relation, result, applied)
        }
    }

    override fun deleteRelation(context: SecurityContext, command: RelationDeletion): RelationWriteResult {
        val tenantId = checkForm(context, command.commandId, command.relationTypeId, emptySet())
        return transaction(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId)
            val key = key(caller, "ObjectCommandPort.deleteRelation", command.commandId)
            val content = ObjectCommandContent(tenantId, command.relationTypeId, mapOf(
                "relationTypeId" to command.relationTypeId, "relationId" to command.relationId.toString(),
                "expectedVersion" to command.expectedVersion,
            ), emptyMap())
            replay(tx, caller, key, content, emptySet())?.let {
                return@transaction ObjectCommandResultJson.readRelation(it.result)
            }
            val declaration = catalog.relation(command.relationTypeId)
            val typeId = declaration?.sourceTypeId ?: command.relationTypeId
            val observed = declaration?.let {
                relationWriter.find(tx, tenantId, command.relationTypeId, command.relationId)
            }
            val source = observed?.let { objects.find(tx, tenantId, typeId, it.sourceId, true) }
            val stored = source?.let { relationWriter.find(tx, tenantId, command.relationTypeId, command.relationId) }
            val resource = resourceOf(typeId, source)
            val authorized = relationWriter.removal(tx, caller, command.relationTypeId, resource, stored)
            val rejection = RejectionTarget(caller, "RELATION_DELETE", command.relationTypeId, command.relationId)
            checkManaged(declaration?.sourceTypeId, listOf(authorized), rejection)
            if (declaration == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            val relation = stored ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            checkVersion(relation.version, command.expectedVersion)
            val plan = relationWriter.plan(tx, tenantId, relation.sourceId, listOf(declaration.definition),
                emptyList(), listOf(relation))
            checkActiveModel(tx, caller, rejection)
            val applied = relationWriter.apply(tx, tenantId, relation.sourceId, plan)
            val result = RelationWriteResult(relation.relationId, relation.version + 1)
            finishRelation(tx, caller, key, content, authorized.questions, relation, result, applied)
        }
    }

    private fun finishRelation(
        tx: Transaction, caller: Caller, key: CommandKey, content: ObjectCommandContent, questions: List<Question>,
        relation: RelationInstance, result: RelationWriteResult, applied: AppliedRelations,
    ): RelationWriteResult {
        val events = relationEvents(tx, caller, applied)
        ledger.record(
            tx, key, content.fresh(emptySet(), pseudonymKeys),
            CommandReplay(questions, ObjectCommandResultJson.writeRelation(result)),
            listOf(relation.sourceId, relation.targetId).distinct(),
        )
        if (events.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(key.tenantId), events)
        return result
    }

    private fun checkActiveModel(tx: Transaction, caller: Caller, rejection: RejectionTarget) {
        try {
            if (catalog.activeModel(tx, TransactionScope.Tenant(caller.tenantId)) != null) {
                throw rejection.of(ErrorCode.POLICY_UNAVAILABLE)
            }
        } catch (failure: RejectedModelLoad) {
            throw AuditedAuthorizationRejection(
                ErrorCode.POLICY_UNAVAILABLE,
                failure.stand.loadRejection(caller, failure.code, clock.now(), effectIds()),
            )
        }
    }

    private fun checkVersion(actual: Long, expected: Long) {
        if (actual != expected) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    private fun checkRelationForm(types: List<String>) {
        if (types.any { !IDENTIFIER.matches(it) }) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    override fun list(context: SecurityContext, typeId: String, cursor: String?, limit: Int?): ObjectPage =
        listing(context, typeId) { tx, caller -> queries.list(tx, caller, typeId, cursor, limit) }

    override fun getRelation(context: SecurityContext, relationTypeId: String, relationId: UUID): RelationInstance =
        listing(context, relationTypeId) { tx, caller -> queries.getRelation(tx, caller, relationTypeId, relationId) }

    override fun listRelations(context: SecurityContext, query: RelationQuery): RelationPage {
        val tenantId = checkForm(context, commandId = null, typeId = query.relationTypeId, attributeIds = emptySet())
        if ((query.sourceId == null) == (query.targetId == null)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return readTransaction(context, tenantId) { tx, caller -> queries.listRelations(tx, caller, query) }
    }

    private fun <T> listing(context: SecurityContext, typeId: String, read: (Transaction, Caller) -> T): T {
        val tenantId = checkForm(context, commandId = null, typeId = typeId, attributeIds = emptySet())
        return readTransaction(context, tenantId, read)
    }

    private fun <T> readTransaction(context: SecurityContext, tenantId: TenantId, read: (Transaction, Caller) -> T): T =
        transaction(tenantId) { tx ->
            if (modelAttributeChecks) counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            read(tx, authorization.resolve(tx, context, LockMode.SHARED))
        }

    /**
     * Prüft ohne Zugriff auf die Datenhaltung: Mandantenkontext und Form der Kennungen (SPEC-440 Nr. 5). Eine `typeId`
     * oder `attributeId` außerhalb der Form nach SPEC-253 Nr. 2 weist ohne Audit-Ereignis ab; in ein Ereignis gelangt
     * damit allein eine Kennung dieser Form (SPEC-123 f)). Die `correlationId` ist eine UUID in Kleinschreibung
     * (SPEC-042 h), SPEC-460 Nr. 4); eine andere Form weist ebenso ab, und ihr Wert steht in keiner Meldung.
     *
     * Grenze: ohne die Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH` (SPEC-494).
     */
    private fun checkForm(
        context: SecurityContext,
        commandId: String?,
        typeId: String,
        attributeIds: Set<String>,
    ): TenantId {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenant = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(tenant)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        if (!CORRELATION_ID.matches(context.correlationId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "correlationId hat nicht die Form nach SPEC-042 h)")
        }
        if (commandId != null && !COMMAND_ID.matches(commandId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "commandId hat nicht die Form nach SPEC-443 Nr. 1")
        }
        if (!IDENTIFIER.matches(typeId) || attributeIds.any { !ATTRIBUTE_ID.matches(it) }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Kennung hat nicht die Form nach SPEC-253 Nr. 2")
        }
        return TenantId(tenant)
    }

    /** Ein vorhandenes Objekt wird im Stand vor dem Command gefragt, ein fehlendes auf Typebene (SPEC-126). */
    private fun resourceOf(typeId: String, stored: ObjectInstance?): Resource =
        if (stored == null) Resource(ResourceKind.ALL_OF_TYPE, typeId)
        else Resource(ResourceKind.OBJECT, typeId, stored.id)

    /**
     * Schreibt die vorbereitete berechnete Version [changed] an das gesperrte [stored] zurück.
     * Outbox, Mitschreibende, Aufträge und Audit-Ereignis gehören zur Transaktion des Aufrufers (SPEC-004, SPEC-123).
     */
    internal fun writeBack(
        tx: Transaction,
        job: RecalculationJob,
        stored: ObjectInstance,
        changed: ObjectInstance,
        relevant: Set<String> = emptySet(),
        finish: () -> Unit = {},
    ) {
        check(objects.update(tx, job.tenantId, changed, stored.version)) { "Objekt ohne Sperre geändert" }
        write(
            tx,
            Writer(job.tenantId, RECALCULATION_ACTOR, job.jobId.toString(), job.causes, job.ruleVersion),
            stored,
            changed,
            rightsChange = relevant.takeIf { it.isNotEmpty() }?.let { AuditRightsChange(it.sorted(), emptyList()) },
        ) { finish() }
    }

    internal fun auditRejectedModel(tx: Transaction, job: RecalculationJob, failure: RejectedModelLoad) {
        val now = clock.now()
        val caller = Caller(job.tenantId, Principal("system", "recalculation", null),
            Call(now, emptySet(), job.jobId.toString()))
        val event = failure.stand.loadRejection(caller, failure.code, now, ids())
        audit.append(tx, TransactionScope.Tenant(job.tenantId), listOf(event))
    }

    internal fun calculatedChange(stored: ObjectInstance, values: Map<String, TypedValue?>): ObjectInstance? {
        val snapshot = catalog.snapshot(stored.typeId) ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        val calculated = snapshot.propertyDefinitions.filter { it.calculated }.map { it.attributeId }.toSet()
        check(calculated.containsAll(values.keys)) { "allein berechnete Attribute" }
        val merged = stored.properties.toMutableMap()
        values.forEach { (attributeId, value) ->
            if (value == null) merged.remove(attributeId) else merged[attributeId] = value
        }
        checkObjectWriteValues(snapshot, merged)
        if (merged == stored.properties) return null
        return stored.copy(schemaVersion = snapshot.version, version = stored.version + 1, properties = merged)
    }

    /** Angaben zur bestehenden Rückschreibetransaktion des Workers. */
    private class Writer(
        val tenantId: TenantId,
        val actor: Actor,
        val correlationId: String,
        val causes: CauseSet,
        val ruleVersion: RuleVersion?,
    )

    /** Outbox, Aufträge, Mitschreibende und zuletzt Audit in der Rückschreibetransaktion (SPEC-004, SPEC-440). */
    private fun write(
        tx: Transaction,
        caller: Writer,
        before: ObjectInstance?,
        after: ObjectInstance,
        rightsChange: AuditRightsChange? = null,
        record: (ObjectWriteResult) -> Unit = {},
    ): ObjectWriteResult {
        val event = writer.effects.write(
            tx, before, after, caller.actor, caller.correlationId, caller.causes, caller.ruleVersion, rightsChange,
        )
        participants.forEach { it.apply(tx, caller.tenantId, listOf(ObjectChange(before, after))) }
        val result = objectWriteResult(after)
        record(result)
        audit.append(tx, TransactionScope.Tenant(caller.tenantId), listOf(event))
        return result
    }

    /**
     * Führt [work] aus. Eine Abweisung, die ein Audit verlangt, rollt die Transaktion zurück; danach schreibt eine neue
     * Transaktion allein ihr Ereignis, und erst nach deren Commit erreicht der Code den Aufrufer (SPEC-442 Nr. 1).
     * Gelingt das Schreiben nicht, ist die Antwort `PERSISTENCE_UNAVAILABLE` (SPEC-442 Nr. 3).
     */
    private fun <T> transaction(tenantId: TenantId, work: (Transaction) -> T): T = try {
        attempts(tenantId, work)
    } catch (rejection: AuditedAuthorizationRejection) {
        reject(tenantId, rejection.code, rejection.event)
    } catch (rejection: AuditedRejection) {
        reject(tenantId, rejection.code, rejection.event)
    }

    private fun reject(tenantId: TenantId, code: ErrorCode, event: AuditEventDraft): Nothing {
        attempts(tenantId) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            audit.append(tx, TransactionScope.Tenant(tenantId), listOf(event))
        }
        throw BlfException(code)
    }

    private fun <T> attempts(tenantId: TenantId, work: (Transaction) -> T): T {
        var attempt = 1
        while (true) {
            try {
                return unitOfWork.execute(TransactionScope.Tenant(tenantId), work)
            } catch (failed: TransactionFailed) {
                if (failed.kind != TransactionFailed.Kind.CONFLICT || attempt >= maxAttempts) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    /** Abweisung einer Schreibanfrage, die ein Ereignis `REJECTED` verlangt (SPEC-123 e)). */
    private class AuditedRejection(val code: ErrorCode, val event: AuditEventDraft) : RuntimeException(code.name)

    /** Was ein Ereignis der Abweisung nennt: Aktion des Commands und Objektbezug, ohne Attributwerte. */
    private inner class RejectionTarget(
        private val caller: Caller,
        private val action: String,
        private val typeId: String,
        private val objectId: UUID?,
    ) {
        fun of(code: ErrorCode): RuntimeException = AuditedRejection(
            code,
            AuditEventDraft(
                tenantId = caller.tenantId,
                auditId = effectIds(),
                actor = Actor(caller.principal.issuer, caller.principal.principalId),
                action = action,
                objectRef = ObjectRef("OBJECT", typeId, objectId?.toString().orEmpty(), null),
                occurredAt = clock.now(),
                correlationId = caller.call.correlationId,
                outcome = "REJECTED",
                reasonCode = code.name,
            ),
        )
    }

    companion object {
        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        const val OBJECT_CHANGED = "ObjectChanged.v2"
        const val OBJECT_CREATE = "object.create"
        const val OBJECT_UPDATE = "object.update"
        const val OBJECT_READ = "object.read"
        const val AUDIT_CREATE = "OBJECT_CREATE"
        const val AUDIT_UPDATE = "OBJECT_UPDATE"

        /** Handelnder des Zurückschreibens im Systemkontext (SPEC-042 e)). */
        val RECALCULATION_ACTOR = Actor("system", "recalculation")

        private val COMMAND_ID = Regex("[A-Za-z0-9_.:-]{1,128}")
        private val CORRELATION_ID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")

        /** Kennungen nach SPEC-253 Nr. 2 mit der Zeichengrenze nach SPEC-262. */
        private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
        private val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")
    }
}
