package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultReidentification
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.ReidentificationPeople
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Der Port des Kerns über Satzspeicher, Befehlsbuch und Tresor derselben Speicherdatenbank. */
internal class ReidentificationKernelFixture : ReidentificationUnboundAssignments, ReidentificationObjectRights,
    ReidentificationIdentityObservations, ReidentificationResolutionObservations {
    override val grantTtl: Duration = Duration.ofHours(1)
    override val commandIdRetention: Duration = Duration.ofDays(7)
    private var ready = true
    private var now = Instant.parse("2030-01-01T00:00:00Z")
    private val clock = Clock { now }
    val world = SatzWelt(clock = clock)
    private val ledger = DefaultCommandLedger(MemoryCommandStore(null), clock)
    private val objects = MemoryObjectStore(null)

    /** Antwort auf `find`, wie der Kern sie vom Speicher erhält. */
    var served: (ObjectInstance?) -> ObjectInstance? = { it }
    private val delivering = object : ObjectStore by objects {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            served(objects.find(tx, tenantId, typeId, objectId, forUpdate))
    }

    /** Fragen an die Policy, je Prüfung eine Liste. */
    val asked = mutableListOf<List<Question>>()
    val pseudo = ObjectPortKernelPseudonyms(world.database, world.unit)
    private val tenants = setOf(ContractTenants.A, ContractTenants.B)
    private val states = mutableMapOf<TenantId, TenantState>()
    private val owners = mutableMapOf<GrantObject, TenantId>()
    private val people = ReidentificationPeople(null)
    private val access = PermissionAuthorization(tenants, attributesFollowObject = false)
    private val identities = GrantIdentities(people)
    private val properties = listOf(
        PropertyDefinition("email", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
        PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
        PropertyDefinition("nationalId", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
    )
    private val type = SchemaSnapshot("contact", "1", properties, emptyList())

    init {
        tenants.forEach { world.tenant(it) }
    }

    private val authorization = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            val caller = access.resolve(tx, context, lock)
            when (states[caller.tenantId]) {
                TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
                TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
                else -> Unit
            }
            if (!people.bound) {
                if (context.identityId != null) throw BlfException(ErrorCode.IDENTITY_CONTEXT_MISMATCH)
                return caller
            }
            val actor = Actor(context.issuer, context.principalId)
            return caller.copy(identity = identities.resolve(tx, caller.tenantId, actor, context.identityId, now))
        }

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> =
            questions.also { asked += it }.map { question ->
                val resource = question.resource
                val limited = question.action == READ && resource.kind == ResourceKind.OBJECT &&
                    "$READ:${resource.typeId}:${resource.objectId}" in caller.call.permissions
                if (limited) PolicyDecision(PolicyDecision.Outcome.ALLOW)
                else access.authorize(tx, caller, listOf(question)).single()
            }
    }

    private fun kernel(links: PrincipalIdentity?) = DefaultReidentification(
        world.unit, authorization, delivering, links, world.counters, world.writer, clock, ledger, world.records,
        PackageCatalog(listOf(type)), pseudo.vault, pseudo.keys, { ready }, CorrelationIdForm("128"), null, grantTtl,
    )

    private var current = kernel(null)

    /** Beim Einbinden wechselt die Komposition. Beide Instanzen sehen denselben festgeschriebenen Stand. */
    fun subject() = ReidentificationSubject(object : ReidentificationPort {
        override fun request(
            context: SecurityContext, typeId: String, objectId: UUID, attributeIds: List<String>,
            purpose: ReidentificationPurpose, commandId: String,
        ) = current.request(context, typeId, objectId, attributeIds, purpose, commandId)

        override fun read(context: SecurityContext, grantId: UUID) = current.read(context, grantId)

        override fun decide(context: SecurityContext, grantId: UUID, decision: GrantDecision, commandId: String) =
            current.decide(context, grantId, decision, commandId)

        override fun execute(context: SecurityContext, grantId: UUID) = current.execute(context, grantId)
    }, this)

    override fun bindIdentityManagement() {
        people.bound = true
        current = kernel(identities)
    }

    override fun assign(principal: SecurityContext, assignment: IdentityAssignment, identity: AssignedIdentity) =
        people.assign(principal, assignment, identity)

    override fun identityLookupCount() = people.lookupCount

    override fun principal(
        tenantId: TenantId, principalId: String, permissions: Set<String>, canRead: Boolean, issuer: String,
    ) = SecurityContext(
        principalId, "USER", issuer, tenantId.value, null, if (canRead) permissions + READ else permissions, now, "corr",
    )

    override fun readOnlyAt(principal: SecurityContext, target: GrantObject) =
        principal.copy(permissions = principal.permissions.filterNotTo(mutableSetOf()) {
            it == READ || it.startsWith("$READ:")
        } + "$READ:${target.typeId}:${target.id}")

    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        states[tenantId] = state
    }

    override fun advance(by: Duration) {
        now = now.plus(by)
    }

    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun tokenizedObject(tenantId: TenantId, plain: Map<String, String>) =
        mixedObject(tenantId, plain, emptyMap())

    override fun stableObject(tenantId: TenantId, attributeId: String, plain: String) =
        mixedObject(tenantId, emptyMap(), mapOf(attributeId to plain))

    override fun mixedObject(
        tenantId: TenantId, tokenized: Map<String, String>, stable: Map<String, String>,
    ): GrantObject {
        val ref = GrantObject(type.typeId, UUID(5L, owners.size + 1L))
        val values = (tokenized + stable).mapValues { (id, value) ->
            val mode = if (id in stable) Pseudonymization.DETERMINISTIC else Pseudonymization.TOKENIZED
            PseudonymWriteValue(mode, TypedValue.Text(value))
        }
        val origin = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("issuer", "operator")))
        world.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            val forms = pseudo.writes.formsForVersion(tx, tenantId, ref.typeId, values, emptyMap())
            val obj = ObjectInstance(tenantId, ref.id, ref.typeId, type.version, 1, forms.mapValues { it.value.value })
            objects.insert(tx, tenantId, obj, forms.mapValues { it.value.equalityForms },
                (values.keys + "\$id").associateWith { origin })
        }
        owners[ref] = tenantId
        return ref
    }

    override fun deleteObject(objectRef: GrantObject) {
        val tenant = owners.getValue(objectRef)
        world.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            check(objects.delete(tx, tenant, objectRef.typeId, objectRef.id, 1))
        }
    }

    override fun makeNotReidentifiable(objectRef: GrantObject, attributeId: String) {
        val tenant = owners.getValue(objectRef)
        val entry = pseudo.entries(tenant).single { it.context.attributeId == attributeId }
        world.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            pseudo.vault.release(tx, tenant, entry.context, entry.token)
        }
    }

    override fun resolutionCallCount(backend: ResolutionOutage) = when (backend) {
        ResolutionOutage.KEY_PROVIDER -> pseudo.keys.callCount
        ResolutionOutage.VAULT -> pseudo.vault.callCount
    }

    override fun failResolution(outage: ResolutionOutage?) {
        val tenant = ContractTenants.A
        pseudo.keys.faults.fail(tenant, "keys", if (outage == ResolutionOutage.KEY_PROVIDER) Int.MAX_VALUE else 0) {
            IllegalStateException("Provider")
        }
        pseudo.vault.faults.fail(tenant, "get", if (outage == ResolutionOutage.VAULT) Int.MAX_VALUE else 0) {
            IllegalStateException("Tresor")
        }
    }

    fun grantCount(tenant: TenantId) = world.unit.execute(TransactionScope.Tenant(tenant)) {
        world.records.count(it, tenant, "blf_reidentification_grant", RecordQuery(limit = 1))
    }

    private companion object {
        const val READ = "attribute.read"
    }
}

/** Die Personen der Vertragsfixture hinter den Identitätsabfragen der Rückführung. */
private class GrantIdentities(private val people: ReidentificationPeople) : PrincipalIdentity {
    private fun Actor.context(tenant: TenantId, at: Instant) =
        SecurityContext(principalId, "USER", issuer, tenant.value, null, emptySet(), at, "corr")

    override fun resolve(
        tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?, at: Instant,
    ): CallerIdentity? {
        val user = principal.context(tenantId, at).copy(identityId = claimedIdentityId)
        people.resolve(user, "resolve", null) {}
        val id = people.actor(user).identityId ?: return null
        val service = people.assignment(user) == IdentityAssignment.ACTIVE_SERVICE
        return CallerIdentity(id.toString(), if (service) IdentityKind.SERVICE else IdentityKind.PERSON, true)
    }

    override fun actorRecord(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant) =
        people.actor(principal.context(tenantId, at))

    override fun requireDecisive(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant) =
        people.requireCondition(principal.context(tenantId, at), null)

    override fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord) =
        people.sameActor(tenantId.value, first, Actor(second.issuer, second.principalId).context(tenantId, Instant.EPOCH)) != null

    override fun belongsTo(
        tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID, previousPersonId: UUID?,
    ): Boolean = error("Kein Stellungsvergleich bei der Rückführung")

    override fun identitiesOfActors(
        tx: Transaction, tenantId: TenantId, actors: List<ActorRecord>, change: IdentityMembershipChange,
    ): List<ActorIdentities> = error("Keine Änderung der Identitätszuordnung bei der Rückführung")
}
