package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.ObjectValidations
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymEqualityForms
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecalculationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.TypedOnlyRecalculationStore
import java.time.Instant
import java.util.Collections
import java.util.UUID

/** Die Vertragsfälle bedienen die echten Ports; Zeit, Policy, Registry und Speicher liegen im Testaufbau. */
internal class ObjectPortKernelFixture(typedOnlyJobs: Boolean = false) :
    ObjectPseudonymFixture, AuthorizationStep, CatalogView {
    private val database = MemoryDatabase()
    private val outbox = MemoryOutboxStore(database)
    val state = ObjectPortKernelState(database, outbox.rows)
    val managedTypes = mutableSetOf<String>()
    val participantRequiredTypes = mutableSetOf<String>()
    val relationFlags = mutableMapOf<String, RelationPortAccess>()
    val authorizationQuestions = mutableListOf<Question>()
    var model: RuleStandContent? = null
    var deletionBound = true
    private val declarations = linkedMapOf<String, RelationDeclaration>()
    private val types = mutableMapOf<String, List<PropertyDefinition>>()
    private val grants = mutableMapOf<Pair<TenantId, Principal>, ObjectRights>()
    private val tenants = MemoryTenantRegistry(null)
    private val setup = MemoryUnitOfWork(database)
    private var initialized = true
    private val next = ArrayDeque<UUID>()
    private var sequence = 0L
    val unitOfWork = ObjectPortKernelUnitOfWork(database, state.writes)
    val pseudonyms = ObjectPortKernelPseudonyms(database, PeerUnitOfWork(MemoryUnitOfWork(database)))
    val audit = ObjectPortKernelAudit()
    val visits = Collections.synchronizedList(mutableListOf<Pair<Transaction, String>>())
    private val commandStorage = MemoryCommandStore(null)
    val commands: CommandStore = object : CommandStore by commandStorage {
        override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey) =
            commandStorage.lock(tx, tenantId, key).also { visits += tx to "ledger" }
    }
    private val counterStorage = MemoryCounterStore(null)
    private val counters: CounterStore = object : CounterStore by counterStorage {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            counterStorage.lock(tx, tenantId, counter, mode, expected).also { visits += tx to "rights" }
    }
    private val relationStorage = MemoryRelationStore(null)
    private val relations: RelationStore = object : RelationStore by relationStorage {
        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = relationStorage.bySource(tx, tenantId, relationTypeId, sourceId, after, limit).also {
            visits += tx to "relations"
        }
    }
    val jobs: RecalculationStore = MemoryRecalculationStore(null).let {
        if (typedOnlyJobs) TypedOnlyRecalculationStore(it) else it
    }
    private val persistedObjects = MemoryObjectStore(null, tokenizedAttributes = setOf("phone"))
    val storage: ObjectStore = observedObjects(persistedObjects)
    val component = bindComponent()

    fun bindComponent(
        participants: List<MutationParticipant> = emptyList(),
        moduleCreations: List<ModuleObjectCreation> = emptyList(),
        guards: List<MutationGuard> = emptyList(),
        equality: PseudonymValueEquality? = null,
        work: UnitOfWork = unitOfWork,
        forms: PseudonymVersionForms? = pseudonyms.forms,
        rights: ObjectMutationRights? = null,
        maxAttempts: Int = ObjectComponent.TRANSACTION_MAX_ATTEMPTS,
        vault: PseudonymVault? = pseudonyms.vault,
        objects: ObjectStore = storage,
        validations: ObjectValidations? = null,
    ) = ObjectComponent(
        work, objects, OutboxEventWriter(outbox), this, audit, this,
        participants, { Instant.EPOCH }, ids = { next.removeFirstOrNull() ?: UUID(1, ++sequence) },
        ledger = DefaultCommandLedger(commands, { Instant.EPOCH }), counters = counters,
        isManagedType = managedTypes::contains, relations = relations, relationAccess = { _, id -> relationFlags[id] },
        initialized = { initialized }, effectIds = UUID::randomUUID,
        recalculation = RecalculationScheduler(RuleStands(this, ProcessDeclarations(emptyList())), jobs, { Instant.EPOCH }),
        moduleCreations = moduleCreations, guards = guards, pseudonymEquality = equality, versionProvenance = persistedObjects,
        standCauses = MemoryStandCauseStore(), pseudonymKeys = pseudonyms.keys, deletionVault = vault,
        pseudonymForms = forms, rightsMutation = rights, maxAttempts = maxAttempts,
        tenants = tenants,
        validations = validations,
    )

    fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    private fun observedObjects(store: ObjectStore): ObjectStore = object : ObjectStore by store {
        override fun find(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
        ): ObjectInstance? = store.find(tx, tenantId, typeId, objectId, forUpdate).also { stored ->
            visits += tx to "object-read"
            if (forUpdate && stored != null) state.objectLocks += Triple(tenantId, typeId, objectId)
        }

        override fun insert(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
            equalityForms: Map<String, List<EqualityForm>>,
            causes: StandCauses,
        ) {
            visits += tx to "object-insert"
            store.insert(tx, tenantId, instance, equalityForms, causes)
        }
    }

    private val guarded = List(2) { mutableListOf<MutationChange>() }
    private val equalityForms = with(pseudonyms) { PseudonymEqualityForms(keys, vault, recorded) }
    private var compares = false

    /** Die Vertragsfälle laufen an einer Komponente mit zwei Wächtern, die jede Änderung zulassen und festhalten. */
    fun subject(): ObjectPortsSubject {
        val observed = bindComponent(
            guards = guarded.map { changes ->
                object : MutationGuard {
                    override fun stands(tenantId: TenantId, change: MutationChange) = emptyList<StandKey>()

                    override fun check(tx: Transaction, context: WriteContext, change: MutationChange) =
                        MutationVerdict.Allow.also { changes += change }
                }
            },
            equality = { tx, attribute, _, mode, stored, proposed ->
                if (compares) equalityForms.matches(tx, attribute, mode, stored, proposed) else null
            },
        )
        return ObjectPortsSubject(observed, observed, this)
    }

    override fun guardedChanges(): List<List<MutationChange>> = guarded.map { it.toList() }

    override fun comparePseudonyms(enabled: Boolean) {
        compares = enabled
    }

    override val schemaVersion = "sha256:object-ports"

    override fun declareType(
        typeId: String, attributes: Set<String>, calculated: Set<String>, pseudonymized: Map<String, PseudonymizationMode>,
    ) {
        types[typeId] = attributes.sorted().map { id ->
            PropertyDefinition(id, DataType.TEXT, required = id == "name", calculated = id in calculated,
                pseudonymization = pseudonymized[id]?.let { Pseudonymization.valueOf(it.name) } ?: Pseudonymization.NONE)
        }
    }

    fun declareProperties(typeId: String, properties: List<PropertyDefinition>) {
        types[typeId] = properties
    }

    override fun declareRelation(declaration: RelationDeclaration) {
        declarations[declaration.relationTypeId] = declaration
        relationFlags[declaration.relationTypeId] = RelationPortAccess(
            readableViaObjectPorts = declaration.readableViaObjectPorts,
        )
    }

    override fun snapshot(typeId: String): SchemaSnapshot? = types[typeId]?.let { attributes ->
        SchemaSnapshot(typeId, schemaVersion, attributes, declarations.values.filter { it.sourceTypeId == typeId }
            .map { definition(it) }.sortedBy { it.relationId })
    }

    override fun relation(relationTypeId: String): RegisteredRelation? =
        declarations[relationTypeId]?.let(::registered)

    override fun deletionDeclarations(typeId: String): DeletionDeclarations? {
        if (!deletionBound || typeId !in types) return null
        val incoming = declarations.values.filter { it.targetTypeId == typeId }.map(::registered)
        return DeletionDeclarations(typeId in participantRequiredTypes, incoming)
    }

    private fun registered(declaration: RelationDeclaration) = RegisteredRelation(
        declaration.sourceTypeId, definition(declaration),
        removedWithTarget = relationFlags[declaration.relationTypeId]?.removedWithTarget == true,
    )

    override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent? = model

    private fun definition(declaration: RelationDeclaration) = RelationDefinition(
        declaration.relationTypeId, declaration.targetTypeId, declaration.min, declaration.max,
    )

    override fun nextIds(vararg ids: UUID) { next.addAll(ids) }

    override fun setReady(ready: Boolean) { initialized = ready }

    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        setup.execute(TransactionScope.Tenant(tenantId)) { tx ->
            val current = tenants.find(tx, tenantId, LockMode.EXCLUSIVE)
            if (current == null) {
                tenants.insert(tx, Tenant(tenantId, state, 1, Instant.EPOCH))
            } else {
                check(tenants.update(tx, current.copy(state = state, version = current.version + 1), current.version))
            }
        }
    }

    override fun setKeys(tenantId: TenantId, keys: List<PseudonymKeyState>, active: Map<KeyPurpose, String>) =
        pseudonyms.keys.set(tenantId, KernelKeyStock(keys, active))

    override fun recordKeys(tenantId: TenantId) = pseudonyms.reconcile(tenantId)

    override fun limitSeals(tenantId: TenantId, remaining: Long) = pseudonyms.keys.limitSeals(tenantId, remaining)

    override fun vaultFindCalls(tenantId: TenantId): Int = pseudonyms.vault.findCalls(tenantId)

    override fun failPseudonymization(
        tenantId: TenantId, operation: PseudonymOperation, attempts: Int, message: String,
    ) {
        val failure = { IllegalStateException(message) }
        when (operation) {
            PseudonymOperation.MAC -> pseudonyms.keys.faults.fail(tenantId, "mac", attempts, failure)
            PseudonymOperation.VAULT_FIND -> pseudonyms.vault.faults.fail(tenantId, "find", attempts, failure)
            PseudonymOperation.VAULT_INSERT -> pseudonyms.vault.faults.fail(tenantId, "insert", attempts, failure)
            PseudonymOperation.VAULT_ADD_REF -> pseudonyms.vault.faults.fail(tenantId, "addRef", attempts, failure)
        }
    }

    override fun conflictOnLookup(tenantId: TenantId, attempts: Int, winner: Boolean): PseudonymizedValue? =
        pseudonyms.vault.conflict(tenantId, attempts, winner)

    override fun principal(tenantId: TenantId, principalId: String, rights: ObjectRights, issuer: String): SecurityContext {
        setup.execute(TransactionScope.Tenant(tenantId)) { tx ->
            if (tenants.find(tx, tenantId, LockMode.EXCLUSIVE) == null) {
                tenants.insert(tx, Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH))
            }
        }
        grants[tenantId to Principal(issuer, principalId, "USER")] = rights
        return SecurityContext(
            principalId, "USER", issuer, tenantId.value, null, emptySet(), Instant.EPOCH, UUID.randomUUID().toString(),
        )
    }

    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        val tenant = TenantId(checkNotNull(context.tenantId))
        when (tenants.find(tx, tenant, lock)?.state) {
            TenantState.ACTIVE -> Unit
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
            null, TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
        }
        return Caller(
            tenant, Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )
    }

    override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
        val rights = grants[caller.tenantId to caller.principal] ?: ObjectRights()
        authorizationQuestions += questions
        return questions.map { question ->
            val resource = question.resource
            if (question.action == "attribute.read" && resource.attributeId in rights.hiddenAttributes) {
                return@map PolicyDecision(PolicyDecision.Outcome.HIDE)
            }
            val allowed = when (question.action) {
                "attribute.read" -> resource.attributeId !in rights.deniedAttributes
                "attribute.write" -> resource.attributeId !in rights.unwritableAttributes
                "object.read" -> readable(caller.tenantId, resource, rights)
                "object.create", "organisation.manage" -> resource.typeId in rights.create
                "object.update" -> resource.typeId in rights.update
                "object.delete" -> resource.typeId in rights.delete
                "relation.create" -> resource.relationTypeId in rights.createRelation &&
                    resource.relationTypeId in declarations
                "relation.delete" -> resource.relationTypeId in rights.deleteRelation
                else -> false
            }
            if (!allowed) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }

    private fun readable(tenant: TenantId, resource: Resource, rights: ObjectRights): Boolean {
        if (resource.typeId in rights.readTypes) return true
        return when (resource.kind) {
            ResourceKind.OBJECT -> resource.objectId in rights.readObjects
            ResourceKind.ANY_OF_TYPE -> state.objects.values.any {
                it.tenantId == tenant && it.typeId == resource.typeId && it.id in rights.readObjects
            }
            else -> false
        }
    }
}
