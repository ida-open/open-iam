package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.iam.access.RecordEffectiveRoles
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.iam.types.access.Role
import java.math.BigDecimal
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

internal class TenantPolicyGraphFixture(private val url: String, val tenant: TenantId) {
    val scope = TransactionScope.Tenant(tenant)
    val transactions = PostgresUnitOfWork(::connect)
    private val reader = PostgresUnitOfWork.rightsSnapshot(::connect)
    private val records = PostgresRecordStore(javaClass.classLoader, modules)
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val relations = PostgresRelationStore(registry.snapshots)
    private val roleSource = RecordEffectiveRoles(records, objects)
    private val tenants = PostgresTenantRegistry()
    private val data = PostgresPolicyDataSource(registry.snapshots)
    private val audit = ChainedAuditWriter(PostgresAuditLog(INSTALLATION), INSTALLATION) { now }
    private val allowlist = TenantAllowlist(transactions, records, tenants, audit, { now }, INSTALLATION, { true })
    val policy = TenantModelPolicy({ catalog }, registry::snapshot, ::candidate, registry.snapshots)
    val catalog: RulePackageCatalog = RulePackageCatalog(transactions, records, DefaultAuthorizationStep(tenants, policy, data) { now },
        audit, registry.snapshots, null, { now }, INSTALLATION, allowlist, PostgresCounterStore(),
        modelCompiler = policy, registry = registry)
    private val principal = Principal("https://idp.example", "operator", "USER")

    fun prepare(amount: BigDecimal? = null) {
        transactions.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now)) }
        transactions.execute(scope) { tx ->
            val document = mutableMapOf<String, ObjectValue>("name" to TypedValue.Text("sichtbar"))
            if (amount != null) document["amount"] = ObjectValue.Decimal(amount)
            addObject(tx, DOCUMENT, DOCUMENT_ID, document)
            addObject(tx, "org_unit", UNIT, mapOf("name" to TypedValue.Text("unten")))
            addObject(tx, "org_unit", PARENT, mapOf("name" to TypedValue.Text("oben")))
            addObject(tx, "identity", IDENTITY, mapOf("x_department" to TypedValue.Text("review")))
            addObject(tx, "role", ROLE, roleProperties())
            listOf(DOCUMENT_EDGE, PARENT_EDGE, IDENTITY_EDGE, ROLE_EDGE).forEach { (type, id, source, target) ->
                relations.insert(tx, tenant, RelationInstance(tenant, id, type, source, target, 1), fixtureOperationCauses)
            }
            records.insert(tx, tenant, ASSIGNMENTS, assignment())
        }
    }

    fun install(bytes: ByteArray = TenantPolicyGraphModel.bytes()) {
        val keys = signingKeys()
        val context = caller()
        val stand = catalog.submit(context, bytes, keys.nachweis(tenant, bytes)).stand
        catalog.activate(context, stand.packageId, stand.version, stand.digest)
    }

    fun submit(bytes: ByteArray) {
        val keys = signingKeys()
        catalog.submit(caller(), bytes, keys.nachweis(tenant, bytes))
    }

    private fun signingKeys() = Freigabe(INSTALLATION).also { allowlist.apply(scope, it.eintraege) }

    private fun caller() = SecurityContext(principal.principalId, "USER", principal.issuer, tenant.value, null,
        emptySet(), now, UUID.randomUUID().toString())

    fun decide(
        action: String = "object.read",
        resource: Resource = Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID),
        process: PolicyProcess? = null,
        at: Instant? = null,
        wrap: (PolicyReadView) -> PolicyReadView = { it },
    ) = reader.execute(scope) { tx ->
        val request = request(tx, action, resource, process, at)
        policy.decide(wrap(data.view(tx, scope, restricted)), request)
    }

    private fun request(tx: Transaction, action: String, resource: Resource, process: PolicyProcess?, at: Instant?):
        PolicyRequest {
        val subject = if (process != null) Subject(null, emptySet(), process = process)
            else Subject(principal, emptySet(), CallerIdentity(IDENTITY.toString(), IdentityKind.PERSON, true), roleGrants(tx))
        val call = at?.let { Call(it, emptySet(), UUID.randomUUID().toString()) }
        return PolicyRequest(tenant, action, subject, call, resource)
    }

    fun <T> readWithCallerTimeout(milliseconds: Int, work: (PolicyReadView, PolicyRequest, Connection) -> T): T {
        lateinit var connection: Connection
        val timed = PostgresUnitOfWork.rightsSnapshot {
            connect().also { raw ->
                raw.createStatement().use { it.execute("SET statement_timeout = $milliseconds") }
                connection = raw
            }
        }
        return timed.execute(scope) { tx ->
            val resource = Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID)
            val request = request(tx, "object.read", resource, null, null)
            work(data.view(tx, scope, restricted), request, connection)
        }
    }

    fun <T> whileGraphLocked(work: () -> T): T {
        val held = CountDownLatch(1)
        val release = CountDownLatch(1)
        return Executors.newSingleThreadExecutor().use { executor ->
            val blocker = executor.submit {
                connect().use { connection ->
                    connection.autoCommit = false
                    connection.createStatement().use { it.execute("LOCK TABLE rel_org_unit_parent IN ACCESS EXCLUSIVE MODE") }
                    held.countDown()
                    release.await(5, TimeUnit.SECONDS)
                    connection.rollback()
                }
            }
            try {
                check(held.await(3, TimeUnit.SECONDS)) { "PostgreSQL-Testblocker hält die Tabelle nicht" }
                work()
            } finally {
                release.countDown()
                blocker.get(3, TimeUnit.SECONDS)
            }
        }
    }

    /** Nur das Zielattribut ändert sich; die Beziehungen bleiben liegen. */
    fun renameTarget(value: String) = transactions.execute(scope) { tx ->
        val target = checkNotNull(objects.find(tx, tenant, "org_unit", PARENT, false))
        val updated = target.copy(version = target.version + 1,
            properties = target.properties + ("name" to text(value)))
        check(objects.updateFixture(tx, tenant, updated, target.version))
    }

    fun setPermissions(permissions: List<String>) = transactions.execute(scope) { tx ->
        val role = checkNotNull(objects.find(tx, tenant, "role", ROLE, false))
        val updated = role.copy(version = role.version + 1,
            properties = role.properties + ("permissions" to ObjectValue.TextList(permissions)))
        check(objects.updateFixture(tx, tenant, updated, role.version))
    }

    fun removeAssignment() = transactions.execute(scope) { tx ->
        val key = listOf(text(ASSIGNMENT_ID))
        val current = checkNotNull(records.get(tx, tenant, ASSIGNMENTS, key, LockMode.NONE))
        check(records.delete(tx, tenant, ASSIGNMENTS, key, current))
        check(relations.delete(tx, tenant, ROLE_EDGE.type, ROLE_EDGE.id, 1, fixtureOperationCauses))
    }

    fun breakPath() = transactions.execute(scope) { tx ->
        check(relations.delete(tx, tenant, PARENT_EDGE.type, PARENT_EDGE.id, 1, fixtureOperationCauses))
    }

    fun withUnreadablePath(work: () -> Unit) {
        fun rename(source: String, target: String) = connect().use { c ->
            c.createStatement().use { it.execute("ALTER TABLE $source RENAME TO $target") }
        }
        rename("rel_org_unit_parent", "rel_org_unit_parent_hidden")
        try {
            work()
        } finally {
            rename("rel_org_unit_parent_hidden", "rel_org_unit_parent")
        }
    }

    private val restricted = RestrictedRelationSource { tx, tenantId, refs ->
        refs.map { ref ->
            ref.relationTypeId == DOCUMENT_EDGE.type && relations.between(tx, tenantId, DORMANT, ref.sourceId, ref.targetId) != null
        }
    }

    private fun roleGrants(tx: Transaction): List<RoleGrant> = roleSource.effective(tx, tenant, IDENTITY, now)

    private fun addObject(tx: Transaction, type: String, id: UUID, properties: Map<String, ObjectValue>) =
        objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, checkNotNull(registry.snapshot(type)).version, 1, properties))

    private fun candidate(tx: Transaction, scope: TransactionScope, ref: PackageRef) =
        catalog.modelCandidate(tx, scope, ref)

    private fun assignment() = Record(mapOf("assignment_id" to text(ASSIGNMENT_ID), "identity_id" to text(IDENTITY.toString()),
        "role_id" to text(ROLE.toString()), "valid_from" to text(now.minusSeconds(1).toString()), "state" to text("ACTIVE"),
        "origin_kind" to text("DIRECT"), "origin_causes" to text(assignmentCauses()),
        "live_key" to text("policy-probe"), "version" to TypedValue.Integer(1)))

    private fun assignmentCauses() = CauseSetCodec.write(
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(principal.issuer, principal.principalId))),
    )

    private fun roleProperties(): Map<String, ObjectValue> = mapOf(
        "name" to text("Leser"), "description" to text("Prüfrolle"), "permissions" to ObjectValue.TextList(listOf(PERMISSION)),
        "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"owner\"]")), "approvalRequired" to TypedValue.Bool(true),
        "approvalStages" to ObjectValue.TextList(listOf("OWNERS")), "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
    )

    private fun text(value: String) = TypedValue.Text(value)

    private fun connect() = DriverManager.getConnection(url)

    private data class Edge(val type: String, val id: UUID, val source: UUID, val target: UUID)

    companion object {
        const val DOCUMENT = "policy_document"
        const val PERMISSION = "document:read"
        const val DOCUMENT_LINK = "document_unit"
        private const val DORMANT = "policy_probe_dormant"
        private const val INSTALLATION = "policy-probe"
        private const val ASSIGNMENTS = "iam_role_assignment"
        private const val ASSIGNMENT_ID = "00000000-0000-0000-0000-000000000022"
        val DOCUMENT_ID = UUID(0, 30)
        val UNIT = UUID(0, 31)
        val PARENT = UUID(0, 32)
        val IDENTITY = UUID(0, 33)
        val ROLE = UUID(0, 34)
        private val DOCUMENT_EDGE = Edge(DOCUMENT_LINK, UUID(0, 40), DOCUMENT_ID, UNIT)
        private val PARENT_EDGE = Edge("org_unit_parent", UUID(0, 41), UNIT, PARENT)
        private val IDENTITY_EDGE = Edge("identity_unit", UUID(0, 42), IDENTITY, PARENT)
        private val ROLE_EDGE = Edge("role_assignment", UUID(0, 43), ROLE, IDENTITY)
        private val now = Instant.parse("2099-01-01T00:00:00Z")
        private val modules = listOf("blf-catalog", "open-iam-access")
        private val registry = Basiskomposition.registry(listOf(GraphTypes), "referenzanwendung")

        fun schema() = PostgresSchema.derive(registry.snapshots, TenantPolicyGraphFixture::class.java.classLoader, modules)
    }
}

private object GraphTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java, PolicyDocument::class.java)
}

@ObjectType("policy_document")
@Relation(id = "document_unit", target = "org_unit", min = 0)
@Relation(id = "policy_probe_dormant", target = "org_unit", min = 0)
private data class PolicyDocument(
    val name: String,
    @Decimal(precision = 6, scale = 2) val amount: BigDecimal?,
    @Decimal(precision = 6, scale = 2) val amounts: List<BigDecimal>?,
)
