package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.EffectiveRoleSourceContract
import io.github.pt9912.openiam.blf.testing.EffectiveRoleSubject
import io.github.pt9912.openiam.blf.testing.ModuleContractAccess
import io.github.pt9912.openiam.blf.testing.PlannedAccess
import io.github.pt9912.openiam.blf.testing.PlannedRelationSourceContract
import io.github.pt9912.openiam.blf.testing.PlannedRelationSubject
import io.github.pt9912.openiam.blf.testing.Responsibilities
import io.github.pt9912.openiam.blf.testing.ResponsibilitySourceContract
import io.github.pt9912.openiam.blf.testing.ResponsibilitySubject
import io.github.pt9912.openiam.blf.testing.RoleAssignments
import io.github.pt9912.openiam.iam.access.OpenAccessRequests
import io.github.pt9912.openiam.iam.access.OpenRoleRequest
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.iam.types.access.Role
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.nio.file.Path
import java.sql.Connection
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Die benannten ISO-01-Kataloge lesen den produktiven Access-Bestand in getrennten PostgreSQL-Läufen. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AccessSourcesContractDurchstichTest {
    private val open = mutableListOf<AccessContractFixture>()
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        installDerivedSchema(TEMPLATE, Referenzschema.registry(AccessContractFixture.registry), work)
        archive = ArchivePostgresFixture(work.resolve("access-contract-archive"))
    }

    @AfterAll
    fun closeFixtures() {
        open.forEach(AccessContractFixture::close)
        if (::archive.isInitialized) archive.close()
    }

    @Test
    fun `Rollenquelle hält den ISO-01-Katalog in PostgreSQL`() {
        EffectiveRoleSourceContract.run("postgresql") {
            val fixture = fixture("effective")
            EffectiveRoleSubject(fixture.sources.roles, fixture, fixture.reads, fixture.accesses)
        }.assertPassed()
    }

    @Test
    fun `Vormerkungsquelle hält den ISO-01-Katalog in PostgreSQL`() {
        PlannedRelationSourceContract.run("postgresql") {
            val fixture = fixture("planned")
            PlannedRelationSubject(fixture.sources.planned, fixture, fixture.reads, fixture.accesses)
        }.assertPassed()
    }

    @Test
    fun `Verantwortungsquelle hält den ISO-01-Katalog in PostgreSQL`() {
        ResponsibilitySourceContract.run("postgresql") {
            val fixture = fixture("owners")
            ResponsibilitySubject(fixture.sources.responsibilities, Responsibilities(fixture::addOwner), fixture.reads, fixture.accesses)
        }.assertPassed()
    }

    private fun fixture(name: String) = AccessContractFixture(createProbeDatabase("access_iso_$name", TEMPLATE), archive.archive())
        .also { open += it }

    private companion object {
        const val TEMPLATE = "access_iso_template"
    }
}

/** Daten der Fachmodule in PostgreSQL; Antragsbeiträge entstehen am vorgesehenen Port der Fixture. */
private class AccessContractFixture(url: String, archive: PostgresArchive) : RoleAssignments, PlannedAccess, AutoCloseable {
    private val time = Instant.parse("2029-01-01T00:00:00Z")
    private val counter = AccessContractCounter()
    val accesses = ModuleContractAccess(counter::read)
    val reads = PostgresUnitOfWork.rightsSnapshot { counter.observe(DriverManager.getConnection(url)) }
    private val keys = PgLookupKeys()
    private val app = Basiskomposition({ DriverManager.getConnection(url) }, clock = Clock { time }, registry = registry,
        identityLookupKeys = keys, identityDeletionArchive = archive, identityMarkArchive = archive)
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val records = PostgresRecordStore(javaClass.classLoader, listOf("open-iam-access", "open-iam-identity"))
    private val requests = AccessContractRequests()
    val sources = app.accessReads(governance = true, requests = requests)

    init {
        listOf(ContractTenants.A, ContractTenants.B).forEach { tenant ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, time))
            }
            keys.register(tenant)
            write(tenant) { tx ->
                records.insert(tx, tenant, "iam_principal_state", Record(mapOf(
                    "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(true),
                )))
            }
        }
    }

    override fun addIdentity(tenantId: TenantId, identityId: UUID) =
        write(tenantId) { tx -> ensureIdentity(tx, tenantId, identityId) }

    override fun defineRole(tenantId: TenantId, roleId: String, permissions: Set<String>) = write(tenantId) { tx ->
        objects.insert(tx, tenantId, role(tenantId, roleId, permissions, emptyList()))
    }

    override fun assign(
        tenantId: TenantId, identityId: UUID, roleId: String, assignmentId: String, validFrom: Instant, validTo: Instant?,
    ) = write(tenantId) { tx ->
        records.insert(tx, tenantId, "iam_role_assignment", Record(mapOf(
            "assignment_id" to text(assignmentId), "identity_id" to text(identityId), "role_id" to text(roleId),
            "valid_from" to text(validFrom), "valid_to" to validTo?.let { RecordValue.DateTime(it) },
            "state" to text("SCHEDULED"), "origin_kind" to text("DIRECT"), "origin_causes" to text("{}"),
            "version" to TypedValue.Integer(1),
        )))
    }

    override fun requestAssign(
        tenantId: TenantId, identityId: UUID, roleId: String, requestId: String, validFrom: Instant?,
        validTo: Instant?, approved: Boolean,
    ) = requests.role(tenantId, identityId, OpenRoleRequest(requestId, roleId, validFrom, validTo))

    override fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef) = write(tenantId) { tx ->
        ensureIdentity(tx, tenantId, identityId)
        records.insert(tx, tenantId, "iam_access_grant", Record(mapOf(
            "grant_id" to text(UUID.randomUUID()), "offer_id" to text(UUID.randomUUID()),
            "identity_id" to text(identityId), "target_id" to text(relation.targetId),
            "relation_type_id" to text(relation.relationTypeId), "state" to text("SCHEDULED"),
            "valid_from" to RecordValue.DateTime(time.plusSeconds(5)), "origin_kind" to text("DIRECT"),
            "origin_causes" to text("{}"), "version" to TypedValue.Integer(1),
        )))
    }

    override fun request(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef) {
        addIdentity(tenantId, identityId)
        requests.relation(tenantId, identityId, requestId, relation)
    }

    fun addOwner(tenantId: TenantId, roleId: String, principal: Actor, identityId: UUID, dormant: Boolean): Unit =
        write(tenantId) { tx ->
            ensureIdentity(tx, tenantId, identityId)
            val previous = objects.find(tx, tenantId, "role", UUID.fromString(roleId), forUpdate = true)
            val owner = CanonicalJson.write(listOf(principal.issuer, principal.principalId))
            if (previous == null) {
                objects.insert(tx, tenantId, role(tenantId, roleId, emptySet(), listOf(owner)))
            } else {
                val owners = (previous.properties.getValue("owners") as ObjectValue.TextList).values + owner
                val updated = previous.copy(version = previous.version + 1,
                    properties = previous.properties + ("owners" to ObjectValue.TextList(owners)))
                assertTrue(objects.update(tx, tenantId, updated, previous.version))
            }
            val key = keys.digest(tenantId, principal, "active")
            insertOwnerLink(tx, tenantId, principal, identityId, key)
            if (dormant) insertDormancy(tx, tenantId, roleId, identityId, key)
        }

    private fun ensureIdentity(tx: Transaction, tenantId: TenantId, id: UUID) {
        if (objects.find(tx, tenantId, "identity", id, forUpdate = false) != null) return
        objects.insert(tx, tenantId, instance(tenantId, id, "identity", emptyMap()))
        records.insert(tx, tenantId, "iam_identity_lifecycle", Record(mapOf(
            "identity_id" to text(id), "kind" to text("PERSON"), "state" to text("ACTIVE"),
            "ever_active" to TypedValue.Bool(true), "since" to text(time), "version" to TypedValue.Integer(1),
        )))
    }

    private fun insertOwnerLink(tx: Transaction, tenantId: TenantId, principal: Actor, identity: UUID, key: String) {
        records.insertIfAbsent(tx, tenantId, "iam_principal_link", Record(PrincipalPair.records(principal).fields + mapOf(
            "link_id" to RecordValue.Uuid(UUID.nameUUIDFromBytes(key.encodeToByteArray())),
            "identity_id" to RecordValue.Uuid(identity), "key_id" to text("active"), "principal_key" to text(key),
            "version" to TypedValue.Integer(1),
        )))
    }

    private fun insertDormancy(tx: Transaction, tenantId: TenantId, roleId: String, identity: UUID, key: String) {
        records.insert(tx, tenantId, "iam_dormant_link", Record(mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(identity),
            "kind" to text("ROLE_OWNER"), "link_key" to text(UUID.randomUUID()), "ref" to text(roleId),
            "key_id" to text("active"), "principal_key" to text(key),
            "party_person_ids" to RecordValue.Json("[]"), "since" to RecordValue.DateTime(time),
            "version" to TypedValue.Integer(1),
        )))
    }

    private fun role(tenantId: TenantId, id: String, permissions: Set<String>, owners: List<String>) =
        instance(tenantId, UUID.fromString(id), "role", mapOf(
            "name" to text(id), "description" to text("Vertragsrolle"),
            "permissions" to ObjectValue.TextList(permissions.toList()), "owners" to ObjectValue.TextList(owners),
            "approvalRequired" to TypedValue.Bool(true),
            "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
            "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
        ))

    private fun instance(tenant: TenantId, id: UUID, type: String, properties: Map<String, ObjectValue>) =
        ObjectInstance(tenant, id, type, checkNotNull(registry.snapshot(type)).version, 1, properties)

    private fun <T> write(tenant: TenantId, use: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), use)

    private fun text(value: Any) = TypedValue.Text(value.toString())

    override fun close() = app.close()

    companion object {
        val registry = Basiskomposition.registry(listOf(AccessPolicyReadTypes))
    }
}

private class AccessContractRequests : OpenAccessRequests {
    private val roles = mutableMapOf<Pair<TenantId, UUID>, MutableList<OpenRoleRequest>>()
    private val relations = mutableMapOf<Pair<TenantId, UUID>, MutableMap<String, RelationRef>>()

    fun role(tenantId: TenantId, identityId: UUID, request: OpenRoleRequest) {
        roles.getOrPut(tenantId to identityId, ::mutableListOf).add(request)
    }

    fun relation(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef) {
        relations.getOrPut(tenantId to identityId, ::mutableMapOf)[requestId] = relation
    }

    override fun roleAssignments(tx: Transaction, tenantId: TenantId, identityId: UUID) =
        roles[tenantId to identityId].orEmpty()

    override fun plannedAccess(
        tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?,
    ) = relations[tenantId to identityId].orEmpty().filterKeys { it != excludedRequestId }.values.toList()
}

/** Zählt Anfragen an den JDBC-Anschluss ab Eintritt in die geprüfte Operation. */
private class AccessContractCounter {
    private val statements = AtomicLong()

    fun read(): Long = statements.get()

    fun observe(connection: Connection): Connection = Connection::class.java.cast(Proxy.newProxyInstance(
        Connection::class.java.classLoader, arrayOf(Connection::class.java),
    ) { _, method, args ->
        if (method.name in setOf("prepareStatement", "createStatement", "prepareCall")) statements.incrementAndGet()
        try {
            method.invoke(connection, *(args ?: emptyArray()))
        } catch (failure: InvocationTargetException) {
            throw failure.targetException
        }
    })
}

internal object AccessPolicyReadTypes : TypeModuleProvider {
    override val types = listOf(Role::class.java)
}
