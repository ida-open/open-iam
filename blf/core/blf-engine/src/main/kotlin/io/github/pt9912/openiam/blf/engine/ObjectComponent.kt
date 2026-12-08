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
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventDraft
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
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPage
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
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
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.loadRejection
import java.util.UUID

/**
 * Object-Komponente: setzt `ObjectCommandPort` und `ObjectQueryPort` als Transaktionsskript um (SPEC-440 Nr. 5).
 * Reihenfolge eines ändernden Aufrufs: Form, Rechtezähler, Mandant und Principal, Ledger, Berechtigung,
 * Existenz und Version, Schema, Objekt, Outbox, Mitschreibende, Ledger-Aufzeichnung und Audit. Eine Abweisung wegen
 * unbekannter Typ- oder Attributkennung oder mit `OBJECT_NOT_FOUND` erfasst ein Ereignis `REJECTED` nach SPEC-442. Bei `CONFLICT` läuft
 * das Skript erneut, insgesamt höchstens [maxAttempts] mal (SPEC-441 Nr. 2 e)).
 *
 * Ein berechnetes Attribut setzt kein Command (SPEC-253 Nr. 3); ein Command, das eines nennt, weist ab wie eine
 * unbekannte Attributkennung. Mit [recalculation] legt jede Änderung in ihrer Transaktion die Neuberechnungsaufträge an
 * (SPEC-026), auch das Zurückschreiben ([writeBack]). Jede Änderung hängt ihr Ereignis `ObjectChanged.v2` über
 * [events] an (SPEC-440 Nr. 6 h)); ruft der Schreiber einen Prozesskern, entstehen im selben Commit die
 * Prozessinstanzen (SPEC-454 Nr. 7, SPEC-492 Nr. 3).
 *
 * Grenze: Der Weg ohne aktives Modell nutzt den geteilten Rechtezähler. Relationen, Validierungen, geschützte
 * Schreibwerte und die Prüfung auf eigene Vorteile sind nicht gebunden. Die Transaktion eines Modell- oder
 * Identitätskontext-Audits nimmt den Rechtezähler geteilt (SPEC-442 Nr. 1 c)).
 * `delete`, `createRelation`, `deleteRelation`, `list`,
 * `getRelation` und `listRelations` sind nicht umgesetzt und enden mit [UnsupportedOperationException]; ein Command
 * mit `relations`, `addRelations` oder `removeRelations` endet ebenso, bevor es etwas schreibt. Die Ergebnisse tragen
 * keine Relationen und keine Entscheidungen. Kein Szenario von `make contract-test` läuft gegen die Komponente.
 */
class ObjectComponent(
    private val unitOfWork: UnitOfWork,
    private val objects: ObjectStore,
    private val events: EventWriter,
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
) : ObjectCommandPort, ObjectQueryPort {
    private val ledger = ledger ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val counters = counters ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)

    init {
        require(maxAttempts >= 1) { "maxAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun create(context: SecurityContext, command: ObjectCreation): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        if (command.relations.isNotEmpty()) notImplemented("create mit relations")
        val properties = command.properties.mapValues { (_, value) -> checkNotNull(normalizeObjectValue(value)) }
        val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
            "typeId" to command.typeId, "schemaVersion" to command.schemaVersion, "relations" to emptyList<Any>(),
        ), properties)
        return mutation(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId)
            val key = key(caller, "ObjectCommandPort.create", command.commandId)
            val snapshot = catalog.snapshot(command.typeId)
            val protected = protectedAttributes(snapshot)
            replay(tx, caller, key, content, protected)
            val resource = Resource(ResourceKind.NEW, command.typeId, proposed = properties - protected,
                proposedProtected = protected.intersect(properties.keys))
            val question = Question(OBJECT_CREATE, resource)
            val questions = writeQuestions(question, properties.keys)
            authorization.authorize(tx, caller, questions)
            val rejection = RejectionTarget(caller, AUDIT_CREATE, command.typeId, objectId = null)
            if (snapshot == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            if (isManagedType(snapshot.typeId)) throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
            checkKnown(snapshot, properties.keys, rejection)
            checkCommandValues(properties)
            checkValues(snapshot, properties)
            checkSchemaVersion(snapshot, command.schemaVersion, rejection)
            val digest = digestForWrite(content, protected)
            val created = ObjectInstance(tenantId, ids(), command.typeId, snapshot.version, 1, properties)
            checkModelInputWrite(tx, null, created, rejection)
            storeObject(snapshot) { objects.insert(tx, tenantId, created) }
            write(tx, Writer.of(caller), null, created) { reply ->
                val recorded = questions.map {
                    it.copy(resource = it.resource.copy(proposed = null, proposedProtected = null))
                }
                record(tx, key, digest, recorded, reply)
            }
        }
    }

    override fun update(context: SecurityContext, command: ObjectUpdate): ObjectWriteResult {
        val tenantId = checkForm(context, command.commandId, command.typeId, command.properties.keys)
        if (command.addRelations.isNotEmpty() || command.removeRelations.isNotEmpty()) {
            notImplemented("update mit addRelations oder removeRelations")
        }
        val properties = command.properties.mapValues { (_, value) -> normalizeObjectValue(value) }
        val content = ObjectCommandContent(tenantId, command.typeId, mapOf(
            "typeId" to command.typeId, "objectId" to command.objectId.toString(),
            "expectedVersion" to command.expectedVersion, "schemaVersion" to command.schemaVersion,
            "addRelations" to emptyList<Any>(), "removeRelations" to emptyList<Any>(),
        ), properties)
        return mutation(tenantId) { tx ->
            val caller = resolveWriter(tx, context, tenantId)
            val key = key(caller, "ObjectCommandPort.update", command.commandId)
            val snapshot = catalog.snapshot(command.typeId)
            val protected = protectedAttributes(snapshot)
            replay(tx, caller, key, content, protected)
            val stored = snapshot?.let {
                objects.find(tx, tenantId, command.typeId, command.objectId, forUpdate = true)
            }
            val question = Question(OBJECT_UPDATE, resourceOf(command.typeId, stored))
            val questions = writeQuestions(question, properties.keys)
            authorization.authorize(tx, caller, questions)
            val rejection = RejectionTarget(caller, AUDIT_UPDATE, command.typeId, command.objectId)
            if (snapshot == null) throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
            if (isManagedType(snapshot.typeId)) throw rejection.of(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
            if (stored == null) throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)
            if (stored.version != command.expectedVersion) throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
            checkKnown(snapshot, properties.keys, rejection)
            checkSchemaVersion(snapshot, command.schemaVersion, rejection)
            checkCommandValues(properties)
            val merged = stored.properties.toMutableMap()
            properties.forEach { (attributeId, value) ->
                if (value == null) merged.remove(attributeId) else merged[attributeId] = value
            }
            checkValues(snapshot, merged)
            val digest = digestForWrite(content, protected)
            if (merged == stored.properties) {
                result(stored).also { record(tx, key, digest, questions, it) }
            } else {
                val changed = stored.copy(
                    schemaVersion = snapshot.version,
                    version = stored.version + 1,
                    properties = merged,
                )
                checkModelInputWrite(tx, stored, changed, rejection)
                if (!storeObject(snapshot) { objects.update(tx, tenantId, changed, command.expectedVersion) }) {
                    throw BlfException(ErrorCode.OBJECT_VERSION_CONFLICT)
                }
                write(tx, Writer.of(caller), stored, changed) { record(tx, key, digest, questions, it) }
            }
        }
    }

    private fun checkModelInputWrite(
        tx: Transaction, before: ObjectInstance?, after: ObjectInstance, rejection: RejectionTarget,
    ) {
        if (recalculation?.changesModelInput(tx, before, after) == true) {
            throw rejection.of(ErrorCode.POLICY_UNAVAILABLE)
        }
    }

    private inline fun <T> storeObject(snapshot: SchemaSnapshot, work: () -> T): T = try {
        work()
    } catch (failure: StoreViolation) {
        if (failure.code != StoreViolationCode.UNIQUENESS_VIOLATED) throw failure
        val code = ErrorCode.UNIQUENESS_VIOLATED
        val attribute = snapshot.propertyDefinitions.firstOrNull { it.attributeId == failure.attributeId }
        throw BlfException(code, attribute?.let { "properties.${it.attributeId}" } ?: code.name)
    }

    private fun resolveWriter(tx: Transaction, context: SecurityContext, tenantId: TenantId): Caller {
        counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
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
    ) {
        val replay = ledger.lookup(tx, key) { content.replay(protected, pseudonymKeys, it) } ?: return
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
        throw Replayed(ObjectCommandResultJson.read(replay.result))
    }

    private fun record(
        tx: Transaction, key: CommandKey, digest: CommandDigest, questions: List<Question>, reply: ObjectWriteResult,
    ) {
        ledger.record(tx, key, digest, CommandReplay(questions, ObjectCommandResultJson.write(reply)),
            listOf(reply.objectId))
    }

    private fun mutation(tenantId: TenantId, work: (Transaction) -> ObjectWriteResult): ObjectWriteResult = try {
        transaction(tenantId, work)
    } catch (replay: Replayed) {
        replay.result
    }

    private class Replayed(val result: ObjectWriteResult) : RuntimeException()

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

    override fun delete(context: SecurityContext, command: ObjectDeletion): ObjectWriteResult =
        notImplemented("delete")

    override fun createRelation(context: SecurityContext, command: RelationCreation): RelationWriteResult =
        notImplemented("createRelation")

    override fun deleteRelation(context: SecurityContext, command: RelationDeletion): RelationWriteResult =
        notImplemented("deleteRelation")

    override fun list(context: SecurityContext, typeId: String, cursor: String?, limit: Int?): ObjectPage =
        notImplemented("list")

    override fun getRelation(context: SecurityContext, relationTypeId: String, relationId: UUID): RelationInstance =
        notImplemented("getRelation")

    override fun listRelations(context: SecurityContext, query: RelationQuery): RelationPage =
        notImplemented("listRelations")

    private fun notImplemented(operation: String): Nothing =
        throw UnsupportedOperationException("$operation: nicht umgesetzt in der Object-Komponente")

    /** Eine `schemaVersion`, die nicht die des Snapshots ist, weist ohne Mutation ab (SPEC-440 Nr. 2 g)). */
    private fun checkSchemaVersion(snapshot: SchemaSnapshot, requested: String?, rejection: RejectionTarget) {
        if (requested != null && requested != snapshot.version) {
            throw rejection.of(ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
        }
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
     * Eine unbekannte Attributkennung und ein berechnetes Attribut weisen die Schreibanfrage mit Audit ab (SPEC-123 e),
     * SPEC-253 Nr. 3).
     */
    private fun checkKnown(snapshot: SchemaSnapshot, attributeIds: Set<String>, rejection: RejectionTarget) {
        val writable = snapshot.propertyDefinitions.filterNot { it.calculated }.map { it.attributeId }.toSet()
        if (!writable.containsAll(attributeIds)) {
            throw rejection.of(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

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
        checkValues(snapshot, merged)
        if (merged == stored.properties) return null
        return stored.copy(schemaVersion = snapshot.version, version = stored.version + 1, properties = merged)
    }

    private fun checkCommandValues(values: Map<String, ObjectValue?>) {
        if (values.values.any { it is PseudonymizedValue || it is UndeterminedValue }) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun checkValues(snapshot: SchemaSnapshot, values: Map<String, ObjectValue>) {
        val finding = objectValueFindings(snapshot, values).firstOrNull() ?: return
        throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "${finding.path}: ${finding.code}")
    }

    /** Wer schreibt: Mandant, Handelnder, Korrelation, Urheber und bei einer Regel deren Stand. */
    private class Writer(
        val tenantId: TenantId,
        val actor: Actor,
        val correlationId: String,
        val causes: CauseSet,
        val ruleVersion: RuleVersion?,
    ) {
        companion object {
            fun of(caller: Caller) = Writer(
                caller.tenantId,
                Actor(caller.principal.issuer, caller.principal.principalId),
                caller.call.correlationId,
                CauseSet.of(
                    setOf(CauseOrigin.COMMAND),
                    setOf(ActorRecord(caller.principal.issuer, caller.principal.principalId)),
                ),
                ruleVersion = null,
            )
        }
    }

    /**
     * Outbox, Aufträge, Mitschreibende und zuletzt das Audit derselben Änderung (SPEC-440 Nr. 2 h), Nr. 5 l) und n),
     * SPEC-026).
     */
    private fun write(
        tx: Transaction,
        caller: Writer,
        before: ObjectInstance?,
        after: ObjectInstance,
        rightsChange: AuditRightsChange? = null,
        record: (ObjectWriteResult) -> Unit = {},
    ): ObjectWriteResult {
        val now = clock.now()
        val change = if (before == null) "CREATED" else "UPDATED"
        val eventId = ids()
        events.append(
            tx,
            caller.tenantId,
            EventDraft(
                eventId = eventId,
                type = OBJECT_CHANGED,
                aggregateId = after.id,
                aggregateVersion = after.version,
                occurredAt = now,
                correlationId = caller.correlationId,
                key = after.id.toString(),
                payload = mapOf("typeId" to after.typeId, "change" to change),
                causes = caller.causes,
            ),
        )
        recalculation?.schedule(tx, caller.tenantId, before, after, caller.causes, eventId)
        participants.forEach { it.apply(tx, caller.tenantId, listOf(ObjectChange(before, after))) }
        val result = result(after)
        record(result)
        audit.append(
            tx,
            TransactionScope.Tenant(caller.tenantId),
            listOf(
                AuditEventDraft(
                    tenantId = caller.tenantId,
                    auditId = ids(),
                    actor = caller.actor,
                    action = if (before == null) AUDIT_CREATE else AUDIT_UPDATE,
                    objectRef = ObjectRef("OBJECT", after.typeId, after.id.toString(), after.version),
                    occurredAt = now,
                    correlationId = caller.correlationId,
                    outcome = "EXECUTED",
                    rulePackageId = caller.ruleVersion?.packageId,
                    rulePackageVersion = caller.ruleVersion?.version,
                    rightsChange = rightsChange,
                ),
            ),
        )
        return result
    }

    private fun result(stored: ObjectInstance) =
        ObjectWriteResult(stored.id, stored.version, stored.schemaVersion, emptyList(), emptyList())

    /**
     * Führt [work] aus. Eine Abweisung, die ein Audit verlangt, rollt die Transaktion zurück; danach schreibt eine neue
     * Transaktion allein ihr Ereignis, und erst nach deren Commit erreicht der Code den Aufrufer (SPEC-442 Nr. 1).
     * Gelingt das Schreiben nicht, ist die Antwort `PERSISTENCE_UNAVAILABLE` (SPEC-442 Nr. 3).
     */
    private fun <T> transaction(tenantId: TenantId, work: (Transaction) -> T): T {
        val rejected = try {
            return attempts(tenantId, work)
        } catch (rejection: AuditedAuthorizationRejection) {
            attempts(tenantId) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                audit.append(tx, TransactionScope.Tenant(tenantId), listOf(rejection.event))
            }
            throw BlfException(rejection.code)
        } catch (rejection: AuditedRejection) {
            rejection
        }
        attempts(tenantId) { tx -> audit.append(tx, TransactionScope.Tenant(tenantId), listOf(rejected.event)) }
        throw BlfException(rejected.code)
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
                auditId = ids(),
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
