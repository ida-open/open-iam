package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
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
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.Question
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
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WriteHandle
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.model.loadRejection
import java.util.UUID

/**
 * Object-Komponente: setzt `ObjectCommandPort` und `ObjectQueryPort` als Transaktionsskript um (SPEC-440 Nr. 5).
 * Mit [ObjectMutationRights] prüft jeder Versuch den Mandanten vor der Sperrwahl und erneut zwischen Rechtezähler
 * und Versionsvergleich. [MutationAuthorizationStep.completeMutation] läuft beim Replay oder nach der
 * Teilnehmersperre. Eine Abweisung wegen unbekannter Typ- oder Attributkennung oder mit `OBJECT_NOT_FOUND`
 * erfasst ein Ereignis `REJECTED` nach SPEC-442.
 * Bei `CONFLICT` läuft das Skript erneut, insgesamt höchstens [maxAttempts] mal (SPEC-441 Nr. 2 e)).
 *
 * Objekt- und Relationsereignisse gehen über [events] in die Outbox. Das Objekt und seine eingebetteten
 * Relationsänderungen werden in derselben Transaktion geschrieben (SPEC-440 Nr. 2 c)).
 *
 * Mit gebundener [ObjectMutationRights] prüfen Anlegen, Ändern, Löschen und die Relationsbefehle auf eigene Vorteile
 * (SPEC-440 Nr. 5 k)). Ohne sie weist ein aktives Modell mit `POLICY_UNAVAILABLE` ab: Löschen und Entfernen einer
 * Relation stets, Anlegen und Ändern mit Relationsänderung und Anlegen einer noch nicht bestehenden Relation.
 * Mit gebundener [PseudonymVersionForms] schreiben Anlegen, Ändern und die Objektbefehle eines Prozesses neue Werte
 * pseudonymisierter Attribute, ohne sie weisen sie mit `PSEUDONYMIZATION_UNAVAILABLE` ab.
 *
 * Anlegen, Ändern und die Relationsbefehle werten bei einer wirksamen Änderung die aktiven Validierungen an der Quelle
 * aus, nach der Eindeutigkeit und vor der Prüfung auf eigene Vorteile (SPEC-461 Nr. 3, SPEC-440 Nr. 5 j)). Ohne eigene
 * Bindung in [validations] gelten die Stände von [recalculation]; ohne beide enden diese Befehle bei aktiven
 * Regelständen mit `PORT_NOT_CONFIGURED`. Die Befehle eines Prozesses ([processCommands]) werten sie ebenso aus und
 * melden ihr Ergebnis nach der Prüfung auf eigene Vorteile, in die die Urheber der gelesenen Stände eingehen (SPEC-401
 * Nr. 4 d), SPEC-402 Nr. 7 f)); am Objektport zählt dort allein der aufrufende Principal.
 * Die generische Löschung weist Typen mit Pflichtteilnehmer ab und räumt gebundene Speicher nach SPEC-125 d) auf.
 * Ändern, Löschen und die Relationsbefehle stellen alle Leserechte zuerst, einzeln und in der Folge Objekt bzw. Quelle,
 * genannte Attribute, Ziele entfernter Relationen, auch bei einer Wiederholung (SPEC-383 Nr. 4). Jeder Lesezugriff
 * sperrt den Rechtezähler geteilt vor dem Mandantensatz und keine Objektzeile (SPEC-382 Nr. 10 b)).
 * Eine erfolglose Modell- oder Identitätsprüfung mit Auditereignis nimmt den Rechtezähler geteilt (SPEC-442 Nr. 1 c)).
 */
class ObjectComponent(
    private val unitOfWork: UnitOfWork,
    objects: ObjectStore,
    events: EventWriter,
    private val authorization: AuthorizationStep,
    private val audit: AuditWriter,
    private val catalog: CatalogView,
    participants: List<MutationParticipant>,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
    maxAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    private val recalculation: RecalculationScheduler? = null,
    ledger: CommandLedger? = null,
    counters: CounterStore? = null,
    private val pseudonymKeys: PseudonymKeyProvider? = null,
    private val isManagedType: (String) -> Boolean = { false },
    relations: RelationStore? = null,
    relationAccess: (String, String) -> RelationPortAccess? = { _, _ -> null },
    private val initialized: () -> Boolean = { true },
    private val effectIds: () -> UUID = ids,
    deletionVault: PseudonymVault? = null,
    private val readUnitOfWork: UnitOfWork = unitOfWork,
    versionProvenance: ObjectVersionProvenanceStore? = objects as? ObjectVersionProvenanceStore,
    private val correlationIds: CorrelationIdForm = CorrelationIdForm(),
    guards: List<MutationGuard> = emptyList(),
    moduleCreations: List<ModuleObjectCreation> = emptyList(),
    pseudonymEquality: PseudonymValueEquality? = null,
    private val rightsMutation: ObjectMutationRights? = null,
    standCauses: StandCauseStore? = null,
    pseudonymForms: PseudonymVersionForms? = null,
    validations: ObjectValidations? = recalculation?.let { ObjectValidations(it.stands) },
    private val tenants: TenantRegistry? = null,
) : ObjectCommandPort, ObjectQueryPort {
    private val objects = objects.checked()
    private val checkedRelations = relations?.checked()
    private val mutations = ObjectMutationHooks(participants.toList(), guards.toList())
    private val deletionCleanup = ObjectDeletionCleanup(this.objects, deletionVault, recalculation)
    private val commands = ObjectCommandLedger(
        ledger ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED), this.objects, authorization, pseudonymKeys,
    )
    private val counters = counters ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val transactions = ObjectTransactions(unitOfWork, this.counters, audit, mutations, maxAttempts, clock, effectIds)
    private val queries = ObjectListings(this.objects, catalog, authorization, checkedRelations, relationAccess)
    private val relationWriter = ObjectRelationWriter(
        this.objects, catalog, checkedRelations, relationAccess, ids, standCauses,
    ) {
        tx, tenantId, ordered ->
        mutations.lockBeforeObjects(tx, tenantId, ordered.map { MutationObjectReference(it.typeId, it.id) })
    }
    private val writer = EngineObjectWriter(
        this.objects, catalog, events, clock, ids, recalculation, effectIds, versionProvenance, pseudonymEquality,
        deletionVault, rightsMutation, standCauses, pseudonymForms,
    )
    private val validation = CommandValidation(validations, catalog, this.objects, checkedRelations)
    internal val writeBack = ObjectWriteBack(this.objects, writer, mutations, audit, clock, ids, effectIds)
    private val archivedDeletion = ArchivedObjectDeletion(unitOfWork, this.objects, this.counters, catalog, mutations,
        relationWriter, writer.effects, deletionCleanup, commands, audit, clock, effectIds, maxAttempts)

    /** Nur der gebundene Archivstart reicht bestätigte Einträge vor der Startfreigabe ein. */
    internal fun applyArchivedDeletion(entry: DeletionEntry, binding: ArchiveReplayBinding): Boolean {
        check(!initialized()) { "Archivwiederanwendung gehört vor die Startfreigabe" }
        return archivedDeletion.apply(entry, binding)
    }


    /** Relations- und Objektbefehle eines Prozesses (SPEC-401 Nr. 1 und Nr. 3 b)); die Komposition bindet sie. */
    val processCommands = ObjectProcessCommands(this.objects, catalog, relationWriter, writer, mutations,
        rightsMutation, validation, isManagedType, audit, clock, effectIds)

    override fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult =
        create(context, command, leading = null)

    init {
        if (rightsMutation != null && tenants == null) throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        for (definition in moduleCreations) {
            require(isManagedType(definition.typeId) == (definition.managedPermission != null))
            definition.bind(BoundObjectCreator { context, commandId, values ->
                create(context, ObjectCreation(commandId, definition.typeId, values), definition)
            })
        }
    }

    private fun create(
        context: SecurityContext, command: ObjectCreation, leading: ModuleObjectCreation?,
    ): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        checkRelationForm(command.relations.map { it.relationTypeId })
        val properties = command.properties.mapValues { (_, value) -> checkNotNull(normalizeObjectValue(value)) }
        val changes = listOf(ObjectWriteChange.Create(command.typeId, command.schemaVersion, properties))
        val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
            "typeId" to command.typeId, "schemaVersion" to command.schemaVersion,
            "relations" to command.relations.map(::additionContent),
        ), properties, command.relations.map { ProposedRelation(it.relationTypeId, it.targetId) })
        val relations = command.relations.mapTo(mutableSetOf()) { it.relationTypeId }
        val targets = MutationTargets(command.typeId, relations, createsObject = true)
        return plannedMutation(tenantId, context.correlationId, ObjectCommandResultJson::read, { tx ->
            writer.prepareMutation(tx, tenantId, changes, relations)
        }) { tx, prepared ->
            val snapshot = catalog.snapshot(command.typeId)
            val protected = protectedAttributes(snapshot)
            val operation = leading?.operation ?: "ObjectCommandPort.create"
            val (caller, key, commandWrite, handleRights) = commandAccess(
                tx, context, tenantId, operation, command.commandId, content, targets, protected, changes, prepared,
            )
            relationWriter.lockCommandObjects(tx, tenantId, null, command.relations, emptyList())
            val path = if (leading == null) WritePath.OBJECT_COMMAND else WritePath.LEADING_MODULE
            val write = commandWrite.copy(path = path)
            val handle = writer.open(tx, write, changes)
            val resource = Resource(ResourceKind.NEW, command.typeId, proposed = properties - protected,
                proposedProtected = protected.intersect(properties.keys),
                proposedRelations = content.proposedRelations.takeIf { it.isNotEmpty() })
            val evaluated = EvaluatedStands()
            val step = evaluated.recording(authorization)
            val rejection = ObjectRejectionTarget(caller, clock, effectIds, AUDIT_CREATE, command.typeId,
                objectId = null, auditDraft = leading?.auditDraft, evaluated = evaluated)
            val managedPermission = leading?.managedPermission
            val question = Question(managedPermission ?: OBJECT_CREATE, resource)
            val questions = if (managedPermission == null) writeQuestions(question, properties.keys) else listOf(question)
            try {
                step.authorize(tx, caller, questions)
            } catch (denied: BlfException) {
                if (managedPermission != null && denied.code == ErrorCode.ACCESS_DENIED) throw rejection.of(denied.code)
                throw denied
            }
            val relationAuth = command.relations.map { relationWriter.addition(tx, caller, resource, it, step) }
            if (managedPermission == null) checkManaged(snapshot?.typeId, relationAuth, rejection)
            checkDeclared(relationAuth, rejection)
            val recorded = (questions + relationAuth.flatMap { it.questions }).map {
                it.copy(resource = it.resource.copy(
                    proposed = null, proposedProtected = null, proposedRelations = null,
                ))
            }
            applyWrite(tx, handle, rejection, key, recorded, caller, content, protected,
                write = write, auditDraft = leading?.auditDraft, prepared = prepared, handleRights = handleRights,
            ) { removed ->
                embeddedPlan(tx, caller, snapshot, null, command.relations, removed, relationAuth)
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
        ), properties, removedRelations = command.removeRelations.map { it.relationId })
        val relationTypes = (command.addRelations.map { it.relationTypeId } +
            command.removeRelations.map { it.relationTypeId }).toSet()
        return plannedMutation(tenantId, context.correlationId, ObjectCommandResultJson::read, { tx ->
            writer.prepareMutation(tx, tenantId, changes, relationTypes)
        }) { tx, prepared ->
            val snapshot = catalog.snapshot(command.typeId)
            val protected = protectedAttributes(snapshot)
            val (caller, key, write, handleRights) = commandAccess(
                tx, context, tenantId, "ObjectCommandPort.update", command.commandId, content,
                MutationTargets(command.typeId, relationTypes), protected, changes, prepared,
            )
            val removals = relationWriter.lockUpdateRelations(tx, tenantId, snapshot, command)
            val handle = writer.open(tx, write, changes)
            val question = Question(OBJECT_UPDATE, resourceOf(command.typeId, handle.before))
            val questions = writeQuestions(question, properties.keys)
            val reads = readQuestions(question.resource, properties.keys) +
                removals.sortedBy { (removal, _) -> removal.relationId.toString() }.flatMap { (removal, found) ->
                    relationWriter.removalReads(removal.relationTypeId, found)
                }
            val evaluated = EvaluatedStands()
            val step = evaluated.recording(authorization)
            step.requireReads(tx, caller, reads)
            step.authorize(tx, caller, questions)
            val relationAuth = command.addRelations.map {
                relationWriter.addition(tx, caller, question.resource, it, step)
            } +
                removals.map { (removal, found) ->
                    relationWriter.removal(tx, caller, removal.relationTypeId, question.resource, found, step)
                }
            val rejection = ObjectRejectionTarget(caller, clock, effectIds, AUDIT_UPDATE, command.typeId,
                command.objectId, evaluated = evaluated)
            checkManaged(snapshot?.typeId, relationAuth, rejection)
            checkDeclared(relationAuth, rejection)
            val recorded = reads + questions + relationAuth.flatMap { it.questions }
            applyWrite(tx, handle, rejection, key, recorded, caller, content, protected, removals, write,
                prepared = prepared, handleRights = handleRights) { removed ->
                embeddedPlan(tx, caller, snapshot, command.objectId, command.addRelations, removed, relationAuth)
            }
        }
    }

    private fun checkManaged(typeId: String?, auth: List<RelationAuthorization>, rejection: ObjectRejectionTarget) {
        if (typeId?.let(isManagedType) == true) throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
        val relation = auth.mapNotNull { it.declaration }.firstOrNull(relationWriter::managed)
        if (relation != null) {
            throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED, relation.definition.relationId)
        }
    }

    /** Eine Relationsart ohne Deklaration endet vor Existenz und Version des Objekts (SPEC-440 Nr. 5 f)). */
    private fun checkDeclared(auth: List<RelationAuthorization>, rejection: ObjectRejectionTarget) {
        if (auth.any { it.declaration == null }) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun embeddedPlan(
        tx: Transaction, caller: Caller, snapshot: SchemaSnapshot?, sourceId: UUID?, additions: List<RelationAddition>,
        removed: List<RelationInstance>, authorizations: List<RelationAuthorization>,
    ): RelationPlan {
        val type = checkNotNull(snapshot)
        for (access in authorizations) {
            val declaration = checkNotNull(access.declaration)
            if (declaration.sourceTypeId != type.typeId) throw BlfException(ErrorCode.RELATION_INVALID)
        }
        val touched = (additions.map { it.relationTypeId } + removed.map { it.relationTypeId }).toSet()
        val definitions = type.relationDefinitions.filter { it.relationId in touched || sourceId == null }
        return relationWriter.plan(tx, caller.tenantId, sourceId, definitions, additions, removed)
    }

    private fun applyWrite(
        tx: Transaction, handle: WriteHandle, rejection: ObjectRejectionTarget, key: CommandKey,
        questions: List<Question>, caller: Caller, content: ObjectCommandContent, protected: Set<String>,
        removals: List<Pair<RelationToRemove, RelationInstance?>> = emptyList(),
        write: WriteContext,
        auditDraft: ((AuditEventDraft) -> AuditEventDraft)? = null,
        prepared: ObjectMutationRights.Prepared? = null,
        handleRights: RightsChangeHandle? = null,
        planRelations: (List<RelationInstance>) -> RelationPlan,
    ): ObjectWriteResult = try {
        writer.validateVersion(handle)
        val removed = removals.map { (command, found) ->
            val relation = found ?: throw AuditableObjectWriteRejection(ErrorCode.OBJECT_NOT_FOUND)
            checkVersion(relation.version, command.expectedVersion)
            relation
        }.distinct()
        writer.validate(handle)
        val plan = planRelations(removed)
        checkMutation(tx, write, rejection) {
            val objectChange = writer.plan(handle)
            val after = checkNotNull(objectChange.after)
            val compared = writer.comparedPseudonyms(handle)
            val attributes = if (compared.isEmpty()) emptyMap()
                else mapOf(MutationObjectReference(after.typeId, after.id) to compared)
            plan.mutation(after.id).copy(objects = listOf(objectChange), comparedPseudonymAttributes = attributes)
        }
        if (prepared == null && plan.changes) checkActiveModel(tx, caller, rejection)
        val digest = content.fresh(protected, pseudonymKeys)
        writer.formVersion(handle)
        val planned = writer.plan(handle)
        if (planned.after != planned.before || plan.changes) {
            validation.check(tx, checkNotNull(planned.after), plan, rejection, planned.afterEqualityForms)
        }
        val checked = prepared?.let {
            checkNotNull(rightsMutation).check(tx, it, checkNotNull(handleRights), caller.call.time,
                write, planned, plan, rejection)
        }
        val checkedWrite = (checked?.write ?: write).copy(evaluations = rejection.evaluated.entries())
        val (applied, related) = writer.afterObjectWrite(handle, checkedWrite, checked?.audit, checked != null) { id ->
            applyRelations(tx, checkedWrite, id, plan)
        }
        val objectResult = applied.results.single().result
        val objectEvents = if (auditDraft == null) applied.auditEvents else applied.auditEvents.map(auditDraft)
        val relationEvents = related.events(tx, checkedWrite, writer.effects)
        val events = objectEvents + if (checked?.audit == null) relationEvents else
            relationEvents.map { it.copy(rightsChange = checked.audit) }
        mutations.applied(tx, key.tenantId, related.relations.mutation().copy(
            objects = applied.changes.map { PlannedObjectChange(it.before, it.after, planned.afterEqualityForms) },
        ), checkedWrite.causes, checkedWrite.correlationId)
        val result = objectResult.copy(relations = related.relations.requested.map {
            WrittenRelation(it.relationTypeId, it.relationId, it.targetId)
        })
        val subjects = if (content.properties.values.any { it != null }) applied.subjects else emptyList()
        commands.record(tx, key, digest, questions, ObjectCommandResultJson.write(result), subjects)
        if (events.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(key.tenantId), events)
        result
    } catch (rejectionFromWriter: AuditableObjectWriteRejection) {
        throw rejection.of(rejectionFromWriter.code)
    }

    private fun applyRelations(
        tx: Transaction, write: WriteContext, source: UUID, plan: RelationPlan, deletedObject: UUID? = null,
    ): RelationEffects {
        val deletions = plan.removed.associateWith {
            writer.effects.beforeRelationDeletion(tx, it, write, deletedObject)
        }
        return RelationEffects(relationWriter.apply(tx, write.tenantId, source, plan, write.causes), deletions)
    }

    /** Rechtezähler und Mandant vor dem Ledger, Teilnehmersperren vor der neuen fachlichen Änderung. */
    private fun commandAccess(
        tx: Transaction, context: SecurityContext, tenantId: TenantId, operation: String, commandId: String,
        content: ObjectCommandContent, targets: MutationTargets, protected: Set<String> = emptySet(),
        changes: List<ObjectWriteChange>? = null,
        prepared: ObjectMutationRights.Prepared? = null,
    ): CommandAccess {
        val mode = prepared?.mode ?: changes?.let { writer.prepare(tx, tenantId, it) } ?: CounterMode.SHARED
        counters.lock(tx, tenantId, CounterKey.Rights, mode)
        val participantAuthorization = authorization as? MutationAuthorizationStep
        val initial = participantAuthorization?.beginMutation(tx, context)
            ?: authorization.resolve(tx, context, LockMode.SHARED)
        if (prepared != null) checkNotNull(rightsMutation).verify(tx, tenantId, prepared)
        val access = lazy(LazyThreadSafetyMode.NONE) {
            val resolved = participantAuthorization?.completeMutation(tx, context, initial)
                ?: MutationCaller(initial, ActorRecord(initial.principal.issuer, initial.principal.principalId))
            authorization.authorize(tx, resolved.caller, emptyList())
            resolved
        }
        if (participantAuthorization == null) access.value
        val key = key(initial, operation, commandId)
        commands.replay(tx, key, content, protected) { access.value.caller }
        mutations.lock(tx, tenantId, targets)
        val (caller, actor) = access.value
        val write = WriteContext(
            caller.tenantId, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor)), listOf(actor),
            caller.call.correlationId, WritePath.OBJECT_COMMAND, WriteValidations.APPLY,
        )
        val guard = if (prepared == null) null
            else LoadRejections.model { checkNotNull(rightsMutation).guard.open(tx, tenantId) }
        return CommandAccess(caller, key, write, guard)
    }

    private data class CommandAccess(
        val caller: Caller, val key: CommandKey, val write: WriteContext, val rights: RightsChangeHandle?,
    )

    private fun key(caller: Caller, operation: String, commandId: String) = CommandKey(
        caller.tenantId, CommandCaller.Principal(caller.principal.issuer, caller.principal.principalId),
        operation, commandId,
    )

    private fun <T> mutation(
        tenantId: TenantId, correlationId: String, readReplay: (String) -> T, work: (Transaction) -> T,
    ): T = try {
        transactions.execute(tenantId, correlationId, work = work)
    } catch (replay: ObjectCommandLedger.Replayed) {
        readReplay(replay.result)
    }

    /** Jeder Versuch mit Rechteprüfung prüft den Mandanten vor der Lesetransaktion für die Sperrart. */
    private fun <T> plannedMutation(
        tenantId: TenantId, correlationId: String, readReplay: (String) -> T,
        prepare: (Transaction) -> ObjectMutationRights.Prepared?,
        work: (Transaction, ObjectMutationRights.Prepared?) -> T,
    ): T {
        if (rightsMutation == null) return mutation(tenantId, correlationId, readReplay) { tx -> work(tx, null) }
        return try {
            transactions.executePrepared(tenantId, correlationId, prepare = {
                prepareObjectMutation(tenantId, checkNotNull(tenants), unitOfWork, readUnitOfWork, prepare)
            }, work = work)
        } catch (replay: ObjectCommandLedger.Replayed) {
            readReplay(replay.result)
        }
    }

    override fun get(context: SecurityContext, typeId: String, objectId: UUID): ObjectInstance =
        listing(context, typeId) { tx, caller ->
            val snapshot = catalog.snapshot(typeId)
            val stored = snapshot?.let {
                objects.find(tx, caller.tenantId, typeId, objectId, forUpdate = false)
            }
            authorization.requireAllowed(tx, caller, Question(OBJECT_READ, resourceOf(typeId, stored)))
            if (snapshot == null) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "unbekannter Typ")
            readable(tx, caller, stored ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND))
        }

    private fun writeQuestions(objectQuestion: Question, properties: Set<String>): List<Question> =
        listOf(objectQuestion) + attributeQuestions(ATTRIBUTE_WRITE, objectQuestion.resource, properties)

    /** Die Attribute mit `ALLOW`; `HIDE` lässt eines weg, `DENY` verweigert den Abruf (SPEC-126). */
    private fun readable(tx: Transaction, caller: Caller, stored: ObjectInstance): ObjectInstance {
        val questions = attributeQuestions(ATTRIBUTE_READ, resourceOf(stored.typeId, stored), stored.properties.keys)
        val decisions = authorization.authorize(tx, caller, questions)
        val allowed = questions.zip(decisions).filter { (_, decision) ->
            when (decision.outcome) {
                PolicyDecision.Outcome.ALLOW -> true
                PolicyDecision.Outcome.HIDE -> false
                PolicyDecision.Outcome.DENY -> throw BlfException(ErrorCode.ACCESS_DENIED)
                PolicyDecision.Outcome.FAILED -> throw BlfException(decision.code ?: ErrorCode.POLICY_UNAVAILABLE)
            }
        }.mapTo(mutableSetOf()) { (question, _) -> question.resource.attributeId }
        return stored.copy(properties = stored.properties.filterKeys { it in allowed })
    }

    override fun delete(context: SecurityContext, command: ObjectDeletion): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, emptySet())
        return plannedMutation(tenantId, context.correlationId, ObjectCommandResultJson::read, { tx ->
            writer.prepareDeletion(tx, tenantId, command.typeId)
        }) { tx, prepared ->
            val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
                "typeId" to command.typeId, "objectId" to command.objectId.toString(),
                "expectedVersion" to command.expectedVersion,
            ), emptyMap())
            val (caller, key, commandWrite, handleRights) = commandAccess(tx, context, tenantId,
                "ObjectCommandPort.delete", command.commandId, content,
                MutationTargets(command.typeId, deletesObject = true), prepared = prepared)
            val snapshot = catalog.snapshot(command.typeId)
            val removal = relationWriter.prepareObjectRemoval(tx, tenantId, command.objectId, snapshot)
            val resource = resourceOf(command.typeId, removal.stored)
            val reads = readQuestions(resource)
            val questions = listOf(Question("object.delete", resource))
            val evaluated = EvaluatedStands()
            val step = evaluated.recording(authorization)
            step.requireReads(tx, caller, reads)
            step.authorize(tx, caller, questions)
            val rejection = ObjectRejectionTarget(caller, clock, effectIds, "OBJECT_DELETE", command.typeId,
                command.objectId, evaluated = evaluated)
            checkManaged(snapshot?.typeId, emptyList(), rejection)
            if (snapshot == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            val deletion = removal.declarations ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
            val before = removal.stored ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            checkVersion(before.version, command.expectedVersion)
            if (deletion.participantRequired) throw rejection.of(ErrorCode.POLICY_UNAVAILABLE)
            val relations = relationWriter.objectRemovalRelations(tx, before, snapshot, removal)
            val planned = MutationChange(listOf(PlannedObjectChange(before, null, emptyMap())),
                removedRelations = relations.map(RelationInstance::mutationRef))
            checkMutation(tx, commandWrite, rejection) { planned }
            val plan = RelationPlan(relations, emptyList())
            val checked = checkRights(tx, prepared, handleRights, caller, commandWrite, planned.objects, plan,
                before.id, rejection)
            val write = (checked?.write ?: commandWrite).copy(evaluations = evaluated.entries())
            try {
                deletionCleanup.remove(tx, tenantId, before)
            } catch (failure: AuditableObjectWriteRejection) {
                throw rejection.of(failure.code)
            }
            val removed = applyRelations(tx, write, before.id, plan, before.id)
            deleteObjectRow(tx, before)
            objects.recordDeletion(tx, tenantId, DeletionEntry(tenantId, before.id, clock.now()))
            commands.dropDigests(tx, tenantId, before.id)
            val deletionEvent = writer.effects.deletedObject(tx, before, write)
            val events = (removed.events(tx, write, writer.effects) + deletionEvent).withRights(checked)
            mutations.applied(tx, tenantId, planned, write.causes, write.correlationId)
            val result = objectWriteResult(before).copy(version = before.version + 1)
            commands.record(tx, key, content.fresh(emptySet(), pseudonymKeys), reads + questions,
                ObjectCommandResultJson.write(result), emptyList())
            audit.append(tx, TransactionScope.Tenant(tenantId), events)
            result
        }
    }

    private fun deleteObjectRow(tx: Transaction, before: ObjectInstance) {
        try {
            if (!objects.delete(tx, before.tenantId, before.typeId, before.id, before.version)) {
                throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
            }
        } catch (_: StoreViolation) {
            throw BlfException(ErrorCode.OBJECT_REFERENCED)
        }
    }

    override fun createRelation(context: SecurityContext, command: RelationCreation): RelationWriteResult {
        val tenantId = checkForm(context, command.commandId, command.relationTypeId, emptySet())
        return plannedMutation(tenantId, context.correlationId, ObjectCommandResultJson::readRelation, { tx ->
            writer.prepareRelation(tx, tenantId, command.relationTypeId)
        }) { tx, prepared ->
            val requested = RelationAddition(command.relationTypeId, command.targetId)
            val content = ObjectCommandContent(tenantId, command.relationTypeId, additionContent(requested) +
                ("sourceId" to command.sourceId.toString()), emptyMap())
            val (caller, key, commandWrite, handleRights) = commandAccess(
                tx, context, tenantId, "ObjectCommandPort.createRelation", command.commandId,
                content, MutationTargets(null, setOf(command.relationTypeId)), prepared = prepared,
            )
            val declaration = catalog.relation(command.relationTypeId)
            val foundType = objects.typeOf(tx, tenantId, command.sourceId)
            val typeId = foundType ?: declaration?.sourceTypeId ?: command.relationTypeId
            val source = foundType?.let { RelationEnd(it, command.sourceId) }
            val locked = relationWriter.lockCommandObjects(tx, tenantId, source, listOf(requested), emptyList())
            val stored = source?.let(locked::get)
            val resource = resourceOf(typeId, stored)
            val reads = readQuestions(resource)
            val evaluated = EvaluatedStands()
            val step = evaluated.recording(authorization)
            step.requireReads(tx, caller, reads)
            val authorized = relationWriter.addition(tx, caller, resource, requested, step)
            val rejection = ObjectRejectionTarget(caller, clock, effectIds, "RELATION_CREATE",
                command.relationTypeId, null, evaluated = evaluated)
            checkManaged(declaration?.sourceTypeId, listOf(authorized), rejection)
            checkDeclared(listOf(authorized), rejection)
            if (stored == null) throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            if (stored.typeId != checkNotNull(declaration).sourceTypeId) throw BlfException(ErrorCode.RELATION_INVALID)
            val plan = relationWriter.plan(tx, tenantId, stored.id, listOf(declaration.definition), listOf(requested),
                emptyList())
            checkMutation(tx, commandWrite, rejection) { plan.mutation(stored.id) }
            if (plan.changes) validation.check(tx, stored, plan, rejection)
            val checked = if (!plan.changes) null else checkRights(tx, prepared, handleRights, caller, commandWrite,
                emptyList(), plan, stored.id, rejection)
            val write = (checked?.write ?: commandWrite).copy(evaluations = evaluated.entries())
            val applied = applyRelations(tx, write, stored.id, plan)
            mutations.applied(tx, tenantId, applied.relations.mutation(), write.causes, write.correlationId)
            val relation = applied.relations.requested.single()
            val result = RelationWriteResult(relation.relationId, relation.version)
            finishRelation(tx, key, content, reads + authorized.questions, result,
                applied.events(tx, write, writer.effects).withRights(checked))
        }
    }

    override fun deleteRelation(context: SecurityContext, command: RelationDeletion): RelationWriteResult {
        val tenantId = checkForm(context, command.commandId, command.relationTypeId, emptySet())
        return plannedMutation(tenantId, context.correlationId, ObjectCommandResultJson::readRelation, { tx ->
            writer.prepareRelation(tx, tenantId, command.relationTypeId)
        }) { tx, prepared ->
            val content = ObjectCommandContent(tenantId, command.relationTypeId, mapOf(
                "relationTypeId" to command.relationTypeId, "relationId" to command.relationId.toString(),
                "expectedVersion" to command.expectedVersion,
            ), emptyMap(), removedRelations = listOf(command.relationId))
            val (caller, key, commandWrite, handleRights) = commandAccess(
                tx, context, tenantId, "ObjectCommandPort.deleteRelation", command.commandId,
                content, MutationTargets(null, setOf(command.relationTypeId)), prepared = prepared,
            )
            val declaration = catalog.relation(command.relationTypeId)
            val typeId = declaration?.sourceTypeId ?: command.relationTypeId
            val observed = declaration?.let {
                relationWriter.find(tx, tenantId, command.relationTypeId, command.relationId)
            }
            val source = observed?.let { RelationEnd(typeId, it.sourceId) }
            val locked = relationWriter.lockCommandObjects(tx, tenantId, source, emptyList(), listOfNotNull(observed))
            val stored = declaration?.let {
                relationWriter.reread(tx, tenantId, command.relationTypeId, command.relationId, observed)
            }
            val resource = resourceOf(typeId, source?.let(locked::get))
            val reads = (if (stored == null) emptyList() else readQuestions(resource)) +
                relationWriter.removalReads(command.relationTypeId, stored)
            val evaluated = EvaluatedStands()
            val step = evaluated.recording(authorization)
            step.requireReads(tx, caller, reads)
            val authorized = relationWriter.removal(tx, caller, command.relationTypeId, resource, stored, step)
            val rejection = ObjectRejectionTarget(caller, clock, effectIds, "RELATION_DELETE",
                command.relationTypeId, command.relationId, evaluated = evaluated)
            checkManaged(declaration?.sourceTypeId, listOf(authorized), rejection)
            checkDeclared(listOf(authorized), rejection)
            val relation = stored ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            val end = source?.let(locked::get) ?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            checkVersion(relation.version, command.expectedVersion)
            val plan = relationWriter.plan(tx, tenantId, relation.sourceId,
                listOf(checkNotNull(declaration).definition), emptyList(), listOf(relation))
            checkMutation(tx, commandWrite, rejection) { plan.mutation(relation.sourceId) }
            validation.check(tx, end, plan, rejection)
            val checked = checkRights(tx, prepared, handleRights, caller, commandWrite, emptyList(), plan,
                relation.sourceId, rejection)
            val write = (checked?.write ?: commandWrite).copy(evaluations = evaluated.entries())
            val applied = applyRelations(tx, write, relation.sourceId, plan)
            mutations.applied(tx, tenantId, applied.relations.mutation(), write.causes, write.correlationId)
            val result = RelationWriteResult(relation.relationId, relation.version + 1)
            finishRelation(tx, key, content, reads + authorized.questions, result,
                applied.events(tx, write, writer.effects).withRights(checked))
        }
    }

    private fun finishRelation(
        tx: Transaction, key: CommandKey, content: ObjectCommandContent, questions: List<Question>,
        result: RelationWriteResult, events: List<AuditEventDraft>,
    ): RelationWriteResult {
        commands.record(
            tx, key, content.fresh(emptySet(), pseudonymKeys), questions,
            ObjectCommandResultJson.writeRelation(result), emptyList(),
        )
        if (events.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(key.tenantId), events)
        return result
    }

    private fun checkMutation(
        tx: Transaction, write: WriteContext, rejection: ObjectRejectionTarget, change: () -> MutationChange,
    ) {
        mutations.rejection(tx, write, change)?.let { throw rejection.of(it) }
    }

    /**
     * Mit gebundener Prüfung prüft `RightsChangeGuard` das Delta (SPEC-440 Nr. 5 k)); ohne sie weist ein aktives
     * Modell ab.
     */
    private fun checkRights(
        tx: Transaction, prepared: ObjectMutationRights.Prepared?, handle: RightsChangeHandle?, caller: Caller,
        write: WriteContext, objects: List<PlannedObjectChange>, plan: RelationPlan, source: UUID,
        rejection: ObjectRejectionTarget,
    ): ObjectMutationRights.Checked? {
        if (prepared == null) {
            checkActiveModel(tx, caller, rejection)
            return null
        }
        return checkNotNull(rightsMutation).check(tx, prepared, checkNotNull(handle), caller.call.time, write,
            objects, plan, source, rejection)
    }

    private fun checkActiveModel(tx: Transaction, caller: Caller, rejection: ObjectRejectionTarget) {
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
        transactions.execute(tenantId, context.correlationId, readUnitOfWork) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            read(tx, authorization.resolve(tx, context, LockMode.SHARED))
        }

    /**
     * Prüft ohne Zugriff auf die Datenhaltung: Mandantenkontext und Form der Kennungen (SPEC-440 Nr. 5). Eine `typeId`
     * oder `attributeId` außerhalb der Form nach SPEC-253 Nr. 2 weist ohne Audit-Ereignis ab; in ein Ereignis gelangt
     * damit allein eine Kennung dieser Form (SPEC-123 f)). Die Korrelationskennung folgt der installierten Form
     * (SPEC-042 h), SPEC-494); ihr Wert steht in keiner Fehlermeldung.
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
        correlationIds.check(context.correlationId)
        if (commandId != null && !COMMAND_ID.matches(commandId)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "commandId hat nicht die Form nach SPEC-443 Nr. 1")
        }
        if (!IDENTIFIER.matches(typeId) || attributeIds.any { !ATTRIBUTE_ID.matches(it) }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Kennung hat nicht die Form nach SPEC-253 Nr. 2")
        }
        return TenantId(tenant)
    }

    internal fun calculatedChange(stored: ObjectInstance, values: Map<String, ObjectValue?>): ObjectInstance? =
        catalog.calculatedChange(stored, values)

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

        /** Kennungen nach SPEC-253 Nr. 2 mit der Zeichengrenze nach SPEC-262. */
        private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
        private val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")
    }
}

/** Angewandte Relationsänderung mit den Löschereignissen je entfernter Relation. */
private data class RelationEffects(val relations: AppliedRelations, val deletions: Map<RelationInstance, UUID>) {
    /** Ereignisse der entfernten, dann der angelegten Relationen. */
    fun events(tx: Transaction, write: WriteContext, effects: ObjectWriteEffects): List<AuditEventDraft> =
        relations.removed.map { effects.relation(tx, it, write, deletions.getValue(it)) } +
            relations.added.map { effects.relation(tx, it, write) }
}

private fun additionContent(addition: RelationAddition): Map<String, String> =
    mapOf("relationTypeId" to addition.relationTypeId, "targetId" to addition.targetId.toString())

private fun List<AuditEventDraft>.withRights(checked: ObjectMutationRights.Checked?): List<AuditEventDraft> {
    val rights = checked?.audit ?: return this
    return map { it.copy(rightsChange = rights) }
}

/** Ein vorhandenes Objekt wird im Stand vor dem Command gefragt, ein fehlendes auf Typebene (SPEC-126). */
private fun resourceOf(typeId: String, stored: ObjectInstance?): Resource =
    if (stored == null) Resource(ResourceKind.ALL_OF_TYPE, typeId)
    else Resource(ResourceKind.OBJECT, typeId, stored.id)

private fun protectedAttributes(snapshot: SchemaSnapshot?): Set<String> =
    snapshot?.propertyDefinitions.orEmpty().filter { it.pseudonymization != Pseudonymization.NONE }
        .mapTo(mutableSetOf()) { it.attributeId }

private fun checkVersion(actual: Long, expected: Long) {
    if (actual != expected) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
}
