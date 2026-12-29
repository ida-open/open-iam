package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.iam.access.OpenAccessRequests
import io.github.pt9912.openiam.iam.access.OpenRoleRequest
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import io.github.pt9912.openiam.referenzanwendung.komposition.ReferenceAccessReads
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Access-Bestand und Rollenverantwortung im PostgreSQL-Lesestand der Referenzkomposition. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AccessReadDurchstichTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val tenants = Mandanten(8)
    private val keys = PgLookupKeys()
    private val registry = Basiskomposition.registry(listOf(AccessPolicyReadTypes), "referenzanwendung")
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val records = PostgresRecordStore(javaClass.classLoader, listOf("open-iam-access", "open-iam-identity"))
    private val owner = Actor("https://idp.example", "ä-owner")
    private val coOwner = Actor("https://idp.example", """other"owner""")
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture
    private lateinit var app: Basiskomposition
    private lateinit var withoutLookupKeys: Basiskomposition
    private lateinit var reads: ReferenceAccessReads

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("access_policy_reads", Referenzschema.registry(registry), work)
        archive = ArchivePostgresFixture(work.resolve("access-archive"))
        val checkedArchive = archive.archive()
        app = Basiskomposition(::connect, clock = Clock { now }, registry = registry,
            identityLookupKeys = keys, identityDeletionArchive = checkedArchive, identityMarkArchive = checkedArchive)
        withoutLookupKeys = Basiskomposition(::connect, clock = Clock { now }, registry = registry,
            identityLookupKeys = PgLookupKeys(), identityDeletionArchive = checkedArchive, identityMarkArchive = checkedArchive)
        reads = app.accessReads()
    }

    @AfterAll
    fun closeApp() {
        if (::withoutLookupKeys.isInitialized) withoutLookupKeys.close()
        if (::app.isInitialized) app.close()
        if (::archive.isInitialized) archive.close()
    }

    /**
     * @spec SPEC-315 Wirksamkeit innerhalb der Gültigkeit
     * @spec SPEC-388 Nr. 1 e) (1) Fehler bei unauflösbaren Rollenreferenzen im Mandanten
     */
    @Test
    fun `Rollen aus Zuweisungssätzen prüfen das halboffene Intervall vor dem Arbeiter`() {
        val a = tenant()
        val b = tenant()
        val shared = UUID.randomUUID()
        val onlyB = UUID.randomUUID()
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val from = now.minusSeconds(1)
        val to = now.plusSeconds(1)
        val later = now.plusSeconds(5)
        identity(a, shared)
        identity(b, shared)
        identity(b, onlyB)
        role(a, first, "p-a")
        role(a, second, "p-next")
        role(b, first, "p-b")
        val key = assignment(a, shared, first, from, to, "SCHEDULED")
        val future = assignment(a, shared, second, later, null, "SCHEDULED")
        assignment(a, shared, second, from, null, "ENDED")
        val otherKey = assignment(b, shared, first, from, null, "ACTIVE", key)
        assignment(b, onlyB, first, from, null, "ACTIVE")
        val expected = RoleGrant(first.toString(), key, setOf("p-a"))
        read(a) { tx ->
            assertEquals(emptyList<RoleGrant>(), reads.roles.effective(tx, a, shared, from.minusNanos(1)))
            assertEquals(listOf(expected), reads.roles.effective(tx, a, shared, from))
            assertEquals(listOf(expected), reads.roles.effective(tx, a, shared, to.minusNanos(1)))
            assertEquals(emptyList<RoleGrant>(), reads.roles.effective(tx, a, shared, to))
            assertEquals(listOf(RoleGrant(second.toString(), future, setOf("p-next"))),
                reads.roles.effective(tx, a, shared, later))
            assertEquals(setOf(
                RoleAssignmentCandidate.Assignment(key, first.toString(), setOf("p-a"), from, to),
                RoleAssignmentCandidate.Assignment(future, second.toString(), setOf("p-next"), later, null),
            ), reads.roles.unended(tx, a, shared).toSet())
            assertEquals(emptyList<RoleAssignmentCandidate>(), reads.roles.unended(tx, a, onlyB))
            assertThrows(ScopeViolation::class.java) { reads.roles.effective(tx, b, shared, from) }
            assertThrows(ScopeViolation::class.java) { reads.roles.unended(tx, b, shared) }
            val sources = app.accessReads(governance = true, requests = Requests(roles = listOf(
                OpenRoleRequest("antrag-a", first.toString(), null, to),
            )))
            assertEquals(
                listOf(RoleAssignmentCandidate.OpenAssignRequest("antrag-a", first.toString(), setOf("p-a"), null, to)),
                sources.roles.unended(tx, a, shared).filterIsInstance<RoleAssignmentCandidate.OpenAssignRequest>(),
            )
        }
        read(b) { tx ->
            assertEquals(listOf(RoleGrant(first.toString(), otherKey, setOf("p-b"))),
                reads.roles.effective(tx, b, shared, to))
        }
        assertUnresolvableRoleReferencesFail()
    }

    private fun assertUnresolvableRoleReferencesFail() {
        val localTenant = tenant()
        val otherTenant = tenant()
        val withAssignment = UUID.randomUUID()
        val withRequest = UUID.randomUUID()
        val localRole = UUID.randomUUID()
        val foreignRole = UUID.randomUUID()
        identity(localTenant, withAssignment)
        identity(localTenant, withRequest)
        role(localTenant, localRole, "p-a")
        role(otherTenant, foreignRole, "p-foreign")
        assignment(localTenant, withAssignment, localRole, now, null, "ACTIVE")
        assignment(localTenant, withAssignment, foreignRole, now, null, "ACTIVE")
        val requestReads = app.accessReads(governance = true, requests = Requests(roles = listOf(
            OpenRoleRequest("antrag-a", localRole.toString(), null, null),
            OpenRoleRequest("antrag-ohne-rolle", foreignRole.toString(), null, null),
        )))
        read(localTenant) { tx ->
            val effectiveFailure = assertThrows(BlfException::class.java) {
                reads.roles.effective(tx, localTenant, withAssignment, now)
            }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, effectiveFailure.code)
            val storedFailure = assertThrows(BlfException::class.java) {
                reads.roles.unended(tx, localTenant, withAssignment)
            }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, storedFailure.code)
            val requestFailure = assertThrows(BlfException::class.java) {
                requestReads.roles.unended(tx, localTenant, withRequest)
            }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, requestFailure.code)
        }
    }

    /** @spec SPEC-388 Nr. 1 e) (2) */
    @Test
    fun `Vormerkungen stammen aus den Access-Sätzen des Mandanten`() {
        val a = tenant()
        val b = tenant()
        val shared = UUID.randomUUID()
        val onlyB = UUID.randomUUID()
        val relation = RelationRef("project_member", shared, UUID.randomUUID())
        val other = relation.copy(targetId = UUID.randomUUID())
        identity(a, shared)
        identity(b, shared)
        identity(b, onlyB)
        access(a, relation, "SCHEDULED")
        access(a, relation, "ENDED")
        access(a, relation.copy(targetId = UUID.randomUUID()), "ACTIVE")
        val expired = relation.copy(targetId = UUID.randomUUID())
        val atEnd = relation.copy(targetId = UUID.randomUUID())
        val untilFuture = relation.copy(targetId = UUID.randomUUID())
        access(a, expired, "SCHEDULED", now.minusSeconds(1))
        access(a, atEnd, "SCHEDULED", now)
        access(a, untilFuture, "SCHEDULED", now.plusSeconds(5))
        access(b, other, "SCHEDULED")
        access(b, relation.copy(sourceId = onlyB), "SCHEDULED")
        read(a) { tx ->
            assertEquals(setOf(relation, untilFuture), reads.planned.planned(tx, a, shared, "antrag-a", now).toSet())
            assertEquals(setOf(relation, atEnd, untilFuture),
                reads.planned.planned(tx, a, shared, null, now.minusSeconds(1)).toSet())
            assertEquals(emptyList<RelationRef>(), reads.planned.planned(tx, a, onlyB, null, now))
            assertThrows(ScopeViolation::class.java) { reads.planned.planned(tx, b, shared, null, now) }
        }
        read(b) { tx -> assertEquals(listOf(other), reads.planned.planned(tx, b, shared, null, now)) }
        val error = assertThrows(BlfException::class.java) { app.accessReads(governance = true) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, error.code)
        val bound = app.accessReads(governance = true, requests = Requests(relation, other))
        read(a) { tx ->
            assertEquals(setOf(relation, other, untilFuture), bound.planned.planned(tx, a, shared, null, now).toSet())
            assertEquals(setOf(relation, untilFuture), bound.planned.planned(tx, a, shared, "antrag-a", now).toSet())
        }
        withoutGrantsTable {
            val failure = assertThrows(TransactionFailed::class.java) {
                read(a) { tx -> reads.planned.planned(tx, a, shared, null, now) }
            }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
        }
    }

    @Test
    fun `Owner-Paare bleiben bei mehrfacher Zuordnung eindeutig und Ruhen folgt dem Principal`() {
        val a = tenant()
        val b = tenant()
        val shared = UUID.randomUUID()
        val onlyB = UUID.randomUUID()
        val changed = UUID.randomUUID()
        val role = UUID.randomUUID()
        val onlyRoleB = UUID.randomUUID()
        identity(a, shared)
        identity(a, changed)
        identity(b, shared)
        identity(b, onlyB)
        role(a, role, "p-a", listOf(owner, coOwner, Actor(owner.issuer, "ungebunden")))
        role(b, role, "p-b")
        role(b, onlyRoleB, "p-other")
        val link = link(a, owner, shared)
        link(a, coOwner, shared)
        link(b, owner, onlyB)
        dormant(a, role, owner, shared)
        read(a) { tx ->
            assertEquals(OwnersOfRole(1, listOf(Responsible(shared, false))), reads.responsibilities.ownersOf(tx, a, role.toString()))
            assertEquals(RolesOfIdentity(1, listOf(ResponsibleRole(role.toString(), false))),
                reads.responsibilities.rolesOf(tx, a, shared))
            assertEquals(OwnersOfRole(0, emptyList()), reads.responsibilities.ownersOf(tx, a, onlyRoleB.toString()))
            assertEquals(RolesOfIdentity(0, emptyList()), reads.responsibilities.rolesOf(tx, a, onlyB))
            assertThrows(ScopeViolation::class.java) { reads.responsibilities.ownersOf(tx, b, role.toString()) }
            assertThrows(ScopeViolation::class.java) { reads.responsibilities.rolesOf(tx, b, shared) }
        }
        moveLink(a, link, changed)
        read(a) { tx ->
            val owners = reads.responsibilities.ownersOf(tx, a, role.toString())
            assertEquals(2L, owners.count)
            assertEquals(setOf(Responsible(shared, false), Responsible(changed, true)), owners.owners.toSet())
            assertEquals(RolesOfIdentity(1, listOf(ResponsibleRole(role.toString(), true))),
                reads.responsibilities.rolesOf(tx, a, changed))
        }
        read(b) { tx ->
            assertEquals(OwnersOfRole(1, listOf(Responsible(onlyB, false))), reads.responsibilities.ownersOf(tx, b, role.toString()))
            val roles = reads.responsibilities.rolesOf(tx, b, onlyB)
            assertEquals(2L, roles.count)
            assertEquals(setOf(ResponsibleRole(role.toString(), false), ResponsibleRole(onlyRoleB.toString(), false)),
                roles.roles.toSet())
        }
        val withoutKey = withoutLookupKeys.accessReads()
        val failure = assertThrows(BlfException::class.java) {
            read(a) { tx -> withoutKey.responsibilities.ownersOf(tx, a, role.toString()) }
        }
        assertEquals(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE, failure.code)
    }

    private fun withoutGrantsTable(use: () -> Unit) {
        tableName("iam_access_grant", "hidden_access_grant")
        try {
            use()
        } finally {
            tableName("hidden_access_grant", "iam_access_grant")
        }
    }

    private fun tableName(source: String, target: String) = connect().use { c ->
        c.createStatement().use { it.execute("ALTER TABLE $source RENAME TO $target") }
    }

    private fun tenant(): TenantId = tenants.next().also { tenant ->
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        keys.register(tenant)
        write(tenant) { tx ->
            records.insert(tx, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(true),
            )))
        }
    }

    private fun identity(tenant: TenantId, id: UUID) = write(tenant) { tx ->
        addObject(tx, tenant, "identity", id, emptyMap())
        records.insert(tx, tenant, "iam_identity_lifecycle", Record(mapOf(
            "identity_id" to text(id), "kind" to text("PERSON"), "state" to text("ACTIVE"),
            "ever_active" to TypedValue.Bool(true), "since" to text(now), "version" to TypedValue.Integer(1),
        )))
    }

    private fun role(tenant: TenantId, id: UUID, permission: String, owners: List<Actor> = listOf(owner)) =
        write(tenant) { tx ->
            addObject(tx, tenant, "role", id, mapOf(
                "name" to text(id), "description" to text("Testrolle"),
                "permissions" to ObjectValue.TextList(listOf(permission)),
                "owners" to ObjectValue.TextList(owners.map { CanonicalJson.write(listOf(it.issuer, it.principalId)) }),
                "approvalRequired" to TypedValue.Bool(true),
                "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            ))
        }

    private fun addObject(
        tx: Transaction, tenant: TenantId, type: String, id: UUID, values: Map<String, ObjectValue>,
    ) = objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, checkNotNull(registry.snapshot(type)).version, 1, values))

    private fun assignment(
        tenant: TenantId, identity: UUID, role: UUID, from: Instant, to: Instant?, state: String,
        id: String = UUID.randomUUID().toString(),
    ) = write(tenant) { tx ->
        records.insert(tx, tenant, "iam_role_assignment", Record(mapOf(
            "assignment_id" to text(id), "identity_id" to text(identity), "role_id" to text(role),
            "valid_from" to text(from), "valid_to" to to?.let { RecordValue.DateTime(it) },
            "state" to text(state), "origin_kind" to text("DIRECT"), "origin_causes" to text("{}"),
            "version" to TypedValue.Integer(1),
        )))
        id
    }

    private fun access(tenant: TenantId, relation: RelationRef, state: String, validTo: Instant? = null) =
        write(tenant) { tx ->
            records.insert(tx, tenant, "iam_access_grant", Record(mapOf(
                "grant_id" to text(UUID.randomUUID()), "offer_id" to text(UUID.randomUUID()),
                "identity_id" to text(relation.sourceId), "relation_type_id" to text(relation.relationTypeId),
                "target_id" to text(relation.targetId), "state" to text(state),
                "valid_from" to RecordValue.DateTime(now.minusSeconds(5)),
                "valid_to" to validTo?.let { RecordValue.DateTime(it) }, "origin_kind" to text("DIRECT"),
                "origin_causes" to text("{}"), "version" to TypedValue.Integer(1),
            )))
        }

    private fun link(tenant: TenantId, principal: Actor, identity: UUID): UUID = write(tenant) { tx ->
        val id = UUID.randomUUID()
        records.insert(tx, tenant, "iam_principal_link", Record(PrincipalPair.records(principal).fields + mapOf(
            "link_id" to RecordValue.Uuid(id), "identity_id" to RecordValue.Uuid(identity),
            "key_id" to text("active"), "principal_key" to text(keys.digest(tenant, principal, "active")),
            "version" to TypedValue.Integer(1),
        )))
        id
    }

    private fun moveLink(tenant: TenantId, link: UUID, identity: UUID) = write(tenant) { tx ->
        assertTrue(records.update(tx, tenant, "iam_principal_state", emptyList(),
            Record(mapOf("revision" to TypedValue.Integer(0))), Record(mapOf("revision" to TypedValue.Integer(1)))))
        assertTrue(records.update(tx, tenant, "iam_principal_link", listOf(RecordValue.Uuid(link)), Record(emptyMap()),
            Record(mapOf("identity_id" to RecordValue.Uuid(identity)))))
    }

    private fun dormant(tenant: TenantId, role: UUID, principal: Actor, identity: UUID) = write(tenant) { tx ->
        records.insert(tx, tenant, "iam_dormant_link", Record(mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(identity),
            "kind" to text("ROLE_OWNER"), "link_key" to text(UUID.randomUUID()), "ref" to text(role),
            "key_id" to text("active"), "principal_key" to text(keys.digest(tenant, principal, "active")),
            "party_person_ids" to RecordValue.Json("[]"), "since" to RecordValue.DateTime(now),
            "version" to TypedValue.Integer(1),
        )))
    }

    private fun connect() = DriverManager.getConnection(url)

    private fun <T> read(tenant: TenantId, use: (Transaction) -> T): T =
        PostgresUnitOfWork.rightsSnapshot(::connect).execute(TransactionScope.Tenant(tenant), use)

    private fun <T> write(tenant: TenantId, use: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), use)

    private fun text(value: Any) = TypedValue.Text(value.toString())

    private class Requests(
        val first: RelationRef? = null,
        val second: RelationRef? = null,
        val roles: List<OpenRoleRequest> = emptyList(),
    ) : OpenAccessRequests {
        override fun roleAssignments(tx: Transaction, tenantId: TenantId, identityId: UUID) = roles

        override fun plannedAccess(
            tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?,
        ) = if (excludedRequestId == "antrag-a") emptyList() else listOfNotNull(first, second)
    }

}
