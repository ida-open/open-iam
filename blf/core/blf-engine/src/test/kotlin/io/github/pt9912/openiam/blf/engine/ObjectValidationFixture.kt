package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuthorizationDenied
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.blf.api.ValueMatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/**
 * Objektport mit gebundenen Validierungen. [resourceType] führt über `department` (höchstens eine) und `reviewers` zu
 * `unit`, `unit` über `head` zurück zu [resourceType]; `code` ist eindeutig.
 */
internal abstract class ObjectValidationFixture(
    protected val resourceType: String = "article",
    protected val probe: ValidationData? = null,
) {
    protected val tenant = TenantId("validation")
    protected val state = InMemoryState().apply { tenants += tenant }
    private val guardedAttributes = if (probe == null) emptyList() else listOf(
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
    )
    private val peer = if (probe == null) emptyList() else listOf(RelationDefinition("peer", resourceType, 0, 1))
    private val article = SchemaSnapshot(resourceType, "", listOf(
        PropertyDefinition("blank", DataType.BOOLEAN), PropertyDefinition("code", DataType.TEXT, unique = true),
        PropertyDefinition("score", DataType.INTEGER),
    ) + guardedAttributes, peer + listOf(
        RelationDefinition("department", "unit", 0, 1), RelationDefinition("reviewers", "unit", 0, null),
    ))
    private val unit = SchemaSnapshot("unit", "", listOf(PropertyDefinition("blank", DataType.BOOLEAN)),
        listOf(RelationDefinition("head", resourceType, 0, 1)))
    private val relationTypes = listOf(article, unit).flatMap { type ->
        type.relationDefinitions.map { RegisteredRelation(type.typeId, it, removedWithTarget = true) }
    }
    protected val stub = StubCatalog(listOf(article, unit))
    protected val catalog = object : CatalogView by stub {
        override fun relation(relationTypeId: String) =
            relationTypes.singleOrNull { it.definition.relationId == relationTypeId }

        override fun deletionDeclarations(typeId: String) =
            DeletionDeclarations(false, relationTypes.filter { it.definition.targetTypeId == typeId })
    }
    protected val stands = RuleStands(catalog, ProcessDeclarations(emptyList()), observer = probe)
    protected val rows = mutableMapOf<UUID, RelationInstance>()
    protected val dormant = mutableSetOf<RelationRef>()
    protected val restricted = RestrictedRelationSource { _, _, asked -> asked.map { it in dormant } }

    /** Ist es gesetzt, entscheidet die Autorisierung jede Frage mit dieser Entscheidung. */
    protected var decision: PolicyDecision? = null

    /** Ist es gesetzt, verneint die Autorisierung jede Frage nach diesem Stand. */
    protected var deniedBy: ModelStand? = null
    private val permissions = PermissionAuthorization(state)
    private val authorization = object : AuthorizationStep by permissions {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> =
            permissions.authorize(tx, caller, questions).map {
                deniedBy?.let { stand -> throw AuthorizationDenied(stand) }
                decision ?: it
            }
    }
    private val memory = InMemoryObjects(state)

    /** Mit Rechtevergleich nimmt ein Befehl den Rechtezähler auch exklusiv. */
    private val exclusive = object : CounterStore by SharedCounter {
        override fun lock(
            tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
        ) = 0L
    }

    /** Läuft nach jeder Lesung eines Objekts ohne Sperre bzw. nach jeder Lesung der Urheber eines Stands. */
    protected var afterFind: (ObjectInstance) -> Unit = {}
    protected var afterCauses: (StandKey) -> Unit = {}
    private val standCauses = object : StandCauseStore by InMemoryStandCauses(state) {
        override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey) =
            InMemoryStandCauses(state).read(tx, tenantId, stand).also { afterCauses(stand) }
    }

    /** Läuft vor jeder Lesung eines Objekts nach Kennung; [finds] hält die Lesungen in ihrer Folge. */
    protected var beforeFind: (Find) -> Unit = {}
    protected val finds = mutableListOf<Find>()

    /** Lesung eines Objekts nach Kennung. */
    protected data class Find(val typeId: String, val id: UUID, val forUpdate: Boolean)

    /** Die Antwort einer Relationsseite, wie der Speicher sie liefert. */
    protected var delivered: (List<RelationInstance>) -> List<RelationInstance> = { it }

    /** Der Code, den die schreibende Operation dieses Namens statt ihrer Wirkung meldet. */
    protected val violations = mutableMapOf<Write, StoreViolationCode>()

    /** Schreibende Operationen von Objekt- und Relationsspeicher. */
    protected enum class Write { OBJECT_INSERT, OBJECT_UPDATE, OBJECT_DELETE, RELATION_INSERT, RELATION_DELETE }

    private fun writing(operation: Write) {
        violations[operation]?.let { throw StoreViolation(it) }
    }

    protected val runtimeObjects: ObjectStore get() = objects
    protected val runtimeRelations: RelationStore get() = relations

    private val objects = object : ObjectStore by memory {
        override fun find(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
        ): ObjectInstance? {
            probe?.lastRead = tx
            val read = Find(typeId, objectId, forUpdate)
            finds += read
            beforeFind(read)
            return memory.find(tx, tenantId, typeId, objectId, forUpdate)?.also { if (!forUpdate) afterFind(it) }
        }

        override fun insert(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
            equalityForms: Map<String, List<EqualityForm>>, causes: StandCauses,
        ) {
            writing(Write.OBJECT_INSERT)
            memory.insert(tx, tenantId, instance, equalityForms, causes)
        }

        override fun update(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
            equalityForms: Map<String, List<EqualityForm>>, writtenProperties: Map<String, ObjectValue?>,
            causes: StandCauses,
        ): Boolean {
            writing(Write.OBJECT_UPDATE)
            return memory.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
        }

        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
            state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second

        override fun pageByValue(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, match: ValueMatch,
            values: List<ObjectValue>, after: UUID?, limit: Int,
        ) = state.objects.values.filter { it.typeId == typeId && it.properties[attributeId] in values }.take(limit)
            .map { ObjectEntry(it.id, it.version) }

        override fun delete(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
        ): Boolean {
            writing(Write.OBJECT_DELETE)
            return state.objects.remove(Triple(tenantId, typeId, objectId)) != null
        }

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
            emptyList<ObjectInstance>()

        override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) = Unit
    }
    private val relations = object : RelationStore by UnusedRelations {
        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
            rows[relationId]?.takeIf { it.relationTypeId == relationTypeId }

        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
            writing(Write.RELATION_INSERT)
            rows[relation.relationId] = relation
            unite(tx, relation, causes)
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
            causes: CauseSet,
        ): Boolean {
            writing(Write.RELATION_DELETE)
            unite(tx, rows.remove(relationId) ?: return false, causes)
            return true
        }

        private fun unite(tx: Transaction, relation: RelationInstance, causes: CauseSet) {
            val source = checkNotNull(catalog.relation(relation.relationTypeId)).sourceTypeId
            InMemoryStandCauses(state).unite(
                tx, tenant, StandKey.Edges(source, relation.sourceId, relation.relationTypeId), causes,
            )
        }

        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = page(after, limit) { it.relationTypeId == relationTypeId && it.sourceId == sourceId }

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = page(after, limit) { it.relationTypeId == relationTypeId && it.targetId == targetId }

        private fun page(after: UUID?, limit: Int, matches: (RelationInstance) -> Boolean) = delivered(rows.values
            .filter(matches).sortedBy { it.relationId.toString() }
            .filter { after == null || it.relationId.follows(after) }.take(limit))
    }

    private val ledger = object : CommandLedger by InMemoryLedger(state) {
        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = Unit
    }

    /** Eingang des führenden Moduls für den verwalteten Typ aus [component]. */
    protected lateinit var creator: BoundObjectCreator

    protected fun component(
        validations: ObjectValidations? = ObjectValidations(stands, restricted, probe?.source),
        managed: String? = null,
        rights: ObjectMutationRights? = null, guards: List<MutationGuard> = emptyList(),
    ) = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH }, ledger = ledger,
        counters = if (rights == null) SharedCounter else exclusive, relations = relations,
        isManagedType = { it == managed },
        relationAccess = { _, _ -> RelationPortAccess(managed = false) }, versionProvenance = memory,
        standCauses = standCauses, validations = validations, rightsMutation = rights, guards = guards,
        moduleCreations = listOfNotNull(managed?.let { type ->
            ModuleObjectCreation(type, "ModulePort.create", "unit.manage") { creator = it }
        }),
    )

    /** Der Port allein mit einer Neuberechnung nach [scheduled], ohne eigene Bindung der Validierungen. */
    protected fun scheduledComponent(scheduled: RuleStands) = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), catalog, emptyList(), { Instant.EPOCH }, ledger = ledger, counters = SharedCounter,
        relations = relations, versionProvenance = memory, standCauses = InMemoryStandCauses(state),
        recalculation = RecalculationScheduler(scheduled, InMemoryJobs(state), { Instant.EPOCH }),
    )

    protected val port = component()

    /** Vorgesehene Beziehung zur frischen Kennung, bevor ein Objekt oder eine Beziehung im Speicher liegt. */
    protected fun checkNew(resource: ObjectInstance, forms: Map<String, List<EqualityForm>>) {
        val plan = RelationPlan(emptyList(), listOf(RelationAddition("peer", resource.id) to null))
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            ObjectValidations(stands, restricted, probe?.source).check(
                tx, resource, plan, objects, relations, EvaluatedStands(), forms,
            )
        }
    }
    protected val context = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf(
            "object.create", "object.update", "object.read", "object.delete", "relation.create", "relation.delete",
            "unit.manage",
        ),
        authenticatedAt = Instant.EPOCH, correlationId = UUID(0, 77).toString(),
    )

    protected fun seed(type: String, id: Long, vararg values: Pair<String, ObjectValue>): ObjectInstance =
        state.seed(ObjectInstance(tenant, UUID(0, id), type, "", 1, mapOf(*values)))

    protected fun link(type: String, source: ObjectInstance, target: ObjectInstance, id: Long) =
        RelationInstance(tenant, UUID(1, id), type, source.id, target.id, 1).also { rows[it.relationId] = it }

    protected fun yes() = TypedValue.Bool(true)
    protected fun no() = TypedValue.Bool(false)

    protected fun activate(packageId: String, version: String = "1", vararg conditions: String) =
        stub.activate(tenant, packageFile(packageId, version, *conditions))

    /** Je Bedingung eine Regel `r0`, `r1`, … an `article` mit dem Code `Denied`. */
    protected fun packageFile(packageId: String, version: String, vararg conditions: String) =
        """{"formatVersion":"1","packageId":"$packageId","version":"$version","schemaRefs":["article","unit"],
            "rules":[${conditions.withIndex().joinToString { (index, condition) ->
            """{"ruleId":"r$index","typeId":"article","when":$condition,"effect":{"kind":"REJECT","code":"Denied"}}"""
        }}]}"""

    protected fun attr(name: String, vararg path: String) =
        """{"op":"attr","source":"resource","name":"$name"${
            if (path.isEmpty()) "" else ""","path":[${path.joinToString { "\"$it\"" }}]"""
        }}"""

    protected fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    protected fun integer(value: Int) = """{"op":"literal","type":"INTEGER","value":"$value"}"""

    protected fun entry(packageId: String, vararg matched: String, version: String = "1") =
        AuditEvaluation(packageId, version, matchedRuleIds = matched.toList())

    protected fun denied(packageId: String, ruleId: String, version: String = "1") =
        RuleRejection(packageId, version, ruleId, "Denied")

    /** Alles außer dem Audit, das eine abgewiesene Änderung unverändert lassen muss. */
    protected fun remains() = listOf(
        state.objects.toMap(), state.history.toList(), rows.toMap(), state.outbox.toList(), state.jobs.toMap(),
        state.commands.toMap(), state.standCauses.toMap(), state.versionProofs.toMap(),
    )

    /** Der Aufruf endet mit [code] und hinterlässt allein [events] Auditereignisse. */
    protected fun failed(code: ErrorCode, events: Int = 0, work: () -> Unit): BlfException {
        val before = remains()
        val audited = state.audit.size
        val failure = assertThrows<BlfException> { work() }
        assertEquals(code, failure.code)
        assertEquals(before, remains())
        assertEquals(audited + events, state.audit.size)
        return failure
    }

    /** Abweisung durch Validierungen mit ihrem Ereignis; liefert die Befunde. */
    protected fun rejected(action: String, evaluations: List<AuditEvaluation>, work: () -> Unit): List<RuleRejection> {
        val failure = failed(ErrorCode.VALIDATION_RULE_REJECTED, events = 1, work = work) as ValidationRulesRejected
        val event = state.audit.last()
        assertEquals(listOf(action, "REJECTED", "VALIDATION_RULE_REJECTED", context.correlationId),
            listOf(event.action, event.outcome, event.reasonCode, event.correlationId))
        assertEquals(evaluations, event.evaluations)
        return failure.rejections
    }
}
