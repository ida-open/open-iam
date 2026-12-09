package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.testing.ObjectPortFixture
import io.github.pt9912.openiam.blf.testing.ObjectPortsSubject
import io.github.pt9912.openiam.blf.testing.ObjectRights
import io.github.pt9912.openiam.blf.testing.RelationDeclaration
import java.time.Instant
import java.util.UUID

/** Die Vertragsfälle bedienen die echten Ports; Zeit, Policy, Registry und Speicher liegen im Testaufbau. */
internal class ObjectPortKernelFixture : ObjectPortFixture, AuthorizationStep, CatalogView {
    val state = InMemoryState()
    val managedTypes = mutableSetOf<String>()
    val participantRequiredTypes = mutableSetOf<String>()
    val relationFlags = mutableMapOf<String, RelationPortAccess>()
    val authorizationQuestions = mutableListOf<Question>()
    var model: RuleStandContent? = null
    var deletionBound = true
    private val declarations = linkedMapOf<String, RelationDeclaration>()
    private val types = mutableMapOf<String, List<PropertyDefinition>>()
    private val grants = mutableMapOf<Pair<TenantId, Principal>, ObjectRights>()
    private val tenantStates = mutableMapOf<TenantId, TenantState>()
    private var initialized = true
    private val next = ArrayDeque<UUID>()
    private var sequence = 0L
    val unitOfWork = InMemoryUnitOfWork(state)
    val audit = InMemoryAudit(state)
    val storage = InMemoryObjects(state)
    val relations = InMemoryRelations(state)
    val component = ObjectComponent(
        unitOfWork, storage, OutboxEventWriter(InMemoryOutbox(state)), this, audit, this,
        emptyList(), { Instant.EPOCH }, ids = { next.removeFirstOrNull() ?: UUID(1, ++sequence) },
        ledger = InMemoryLedger(state), counters = SharedCounter, isManagedType = managedTypes::contains,
        relations = relations, relationAccess = { _, id -> relationFlags[id] }, initialized = { initialized },
        effectIds = UUID::randomUUID,
        recalculation = RecalculationScheduler(
            RuleStands(this, ProcessDeclarations(emptyList())), InMemoryJobs(state), { Instant.EPOCH },
        ),
    )

    fun subject(): ObjectPortsSubject = ObjectPortsSubject(component, component, this)

    override val schemaVersion = "sha256:object-ports"

    override fun declareType(
        typeId: String, attributes: Set<String>, calculated: Set<String>, pseudonymized: Map<String, PseudonymizationMode>,
    ) {
        types[typeId] = attributes.sorted().map { id ->
            PropertyDefinition(id, DataType.TEXT, required = id == "name", calculated = id in calculated,
                pseudonymization = pseudonymized[id]?.let { Pseudonymization.valueOf(it.name) } ?: Pseudonymization.NONE)
        }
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

    override fun setTenantState(tenantId: TenantId, state: TenantState) { tenantStates[tenantId] = state }

    override fun setKeys(tenantId: TenantId, keys: List<PseudonymKeyState>, active: Map<KeyPurpose, String>) =
        error("Der Aufbau fährt die allgemeinen Objekt- und Relationsfälle")

    override fun recordKeys(tenantId: TenantId) = error("Der allgemeine Objektpfad ändert keine Schlüssel")

    override fun limitSeals(tenantId: TenantId, remaining: Long) = error("Der allgemeine Objektpfad versiegelt nichts")

    override fun principal(tenantId: TenantId, principalId: String, rights: ObjectRights, issuer: String): SecurityContext {
        grants[tenantId to Principal(issuer, principalId, "USER")] = rights
        return SecurityContext(
            principalId, "USER", issuer, tenantId.value, null, emptySet(), Instant.EPOCH, UUID.randomUUID().toString(),
        )
    }

    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        val tenant = TenantId(checkNotNull(context.tenantId))
        when (tenantStates[tenant] ?: TenantState.ACTIVE) {
            TenantState.ACTIVE -> Unit
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
            TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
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
            val allowed = when (question.action) {
                "object.read" -> readable(caller.tenantId, resource, rights)
                "object.create" -> resource.typeId in rights.create
                "object.update" -> resource.typeId in rights.update
                "object.delete" -> resource.typeId in rights.delete
                "relation.create" -> resource.relationTypeId in rights.createRelation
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
