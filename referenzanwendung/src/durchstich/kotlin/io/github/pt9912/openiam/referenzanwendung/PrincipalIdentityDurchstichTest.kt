package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.IdentityPersonChange
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PrincipalIdentityChange
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.iam.identity.DormantPosition
import io.github.pt9912.openiam.iam.identity.PrincipalPair
import java.nio.file.Path
import java.security.SecureRandom
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.util.HexFormat
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** Principal-Auflösung, Personenvergleich und Ruhenssicht am PostgreSQL-Adapter. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PrincipalIdentityDurchstichTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val principal = Actor("https://idp.example", "a-person")
    private val tenants = Mandanten(16)
    private val keys = PgLookupKeys()
    private val registry = Basiskomposition.registry(listOf(PrincipalReadTestTypes))
    private val records = PostgresRecordStore()
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture
    private lateinit var app: Basiskomposition
    private lateinit var withoutLookupKeys: Basiskomposition

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("principal_identity_probe", Referenzschema.registry(registry), work)
        val grants = Basiskomposition.GRANTS + listOf("object.create", "object.read", "relation.create")
            .map { Grant("iam-admin", it, "principal_probe") } + listOf(Grant("iam-admin", "object.create", "org_unit"),
                Grant("organisation-admin", "organisation.manage", "org_unit"))
        archive = ArchivePostgresFixture(work.resolve("identity-archive"))
        val checkedArchive = archive.archive()
        app = Basiskomposition({ DriverManager.getConnection(url) }, grants, clock = Clock { now }, registry = registry,
            identityLookupKeys = keys, identityDeletionArchive = checkedArchive, identityMarkArchive = checkedArchive)
        withoutLookupKeys = Basiskomposition({ DriverManager.getConnection(url) }, grants, clock = Clock { now },
            registry = registry, identityLookupKeys = PgLookupKeys(), identityDeletionArchive = checkedArchive, identityMarkArchive = checkedArchive)
    }

    @AfterAll
    fun closeApp() {
        if (::withoutLookupKeys.isInitialized) withoutLookupKeys.close()
        if (::app.isInitialized) app.close()
        if (::archive.isInitialized) archive.close()
    }

    @Test
    fun `registrierte Identität verlangt Schlüssel und Archiv vor jeder Anfrage`() {
        val missingKeys = assertThrows(InitializationFailed::class.java) {
            Basiskomposition({ error("Startprüfung vor PostgreSQL") }, registry = registry)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingKeys.code)
        assertEquals("LookupKeyProvider", missingKeys.port)
        val checked = archive.archive()
        val missingDeletion = assertThrows(InitializationFailed::class.java) {
            Basiskomposition({ error("Startprüfung vor PostgreSQL") }, registry = registry, identityLookupKeys = keys,
                identityMarkArchive = checked)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingDeletion.code)
        assertEquals("DeletionLogArchive", missingDeletion.port)
        val missingMarks = assertThrows(InitializationFailed::class.java) {
            Basiskomposition({ error("Startprüfung vor PostgreSQL") }, registry = registry, identityLookupKeys = keys,
                identityDeletionArchive = checked)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingMarks.code)
        assertEquals("DurableMarkArchive", missingMarks.port)
    }

    @Test
    fun `vorhandener Archivvermerk wird vor der Freigabe des registrierten Profils gelesen`() {
        val tenant = tenant()
        val checked = archive.archive()
        val payload = CanonicalJson.write(mapOf(
            "sourceId" to UUID.randomUUID().toString(), "identityId" to UUID.randomUUID().toString(),
            "kind" to "UNLINKED", "keyId" to "active", "mac" to "0".repeat(64),
        ))
        checked.append(MarkEntry(tenant, MarkCategory.SOURCE_BLOCK, UUID.randomUUID().toString(), MarkOp.SET, payload, now))
        try {
            val missingRestore = assertThrows(InitializationFailed::class.java) {
                Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                    identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked)
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingRestore.code)
            assertEquals("ArchiveRestore", missingRestore.port)
        } finally {
            checked.purge(tenant)
        }
    }

    @Test
    fun `bereits gebundene Ablage muss beim Start erreichbar sein`() {
        val checked = archive.archive()
        archive.stop()
        try {
            val unavailable = assertThrows(InitializationFailed::class.java) {
                Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                    identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked)
            }
            assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, unavailable.code)
        } finally {
            archive.start()
        }
    }

    @Test
    fun `vorhandene archivierte Löschung hält den Start bis zur Wiederanwendung geschlossen`(@TempDir work: Path) {
        val tenant = tenant()
        ArchivePostgresFixture(work.resolve("deletion-archive")).use { archive ->
            val checked = archive.archive()
            checked.append(DeletionEntry(tenant, UUID.randomUUID(), now))
            val missingRestore = assertThrows(InitializationFailed::class.java) {
                Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                    identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked)
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingRestore.code)
            assertEquals("ArchiveRestore", missingRestore.port)
        }
    }

    @Test
    fun `fachliche Personenanlage schreibt Objekt und Lifecycle einmalig`() {
        val tenant = tenant()
        val module = checkNotNull(app.personCreation)
        val commandId = "fachliche-person"
        val properties = mapOf("x_given_name" to TypedValue.Text("Rita"))
        val permitted = context(tenant)
        rejected(ErrorCode.ACCESS_DENIED) {
            module.create(permitted.copy(permissions = emptySet()), commandId, properties)
        }
        val created = module.create(permitted, commandId, properties)
        assertEquals(created, module.create(permitted, commandId, properties))
        assertEquals(1L, created.version)
        tx(tenant) { transaction ->
            val store = PostgresRegisteredObjectStore(registry.snapshots)
            val stored = checkNotNull(store.find(transaction, tenant, "identity", created.identityId, false))
            assertEquals(properties, stored.properties)
            val key = listOf(TypedValue.Text(created.identityId.toString()))
            val lifecycle = records.get(transaction, tenant, "iam_identity_lifecycle", key, LockMode.NONE)
            assertEquals(TypedValue.Text("PERSON"), lifecycle?.fields?.get("kind"))
            assertEquals(TypedValue.Text("ACTIVE"), lifecycle?.fields?.get("state"))
            assertEquals(TypedValue.Integer(1), lifecycle?.fields?.get("version"))
            assertEquals(1, store.versions(transaction, tenant, "identity", created.identityId).size)
        }
    }

    @Test
    fun `direkte Organisationsanlage wird ohne Fachänderung erfasst`() {
        val tenant = tenant()
        val creation = ObjectCreation("managed-organisation", "org_unit", emptyMap())
        rejected(ErrorCode.MANAGED_TYPE_WRITE_REJECTED) { app.commands.create(context(tenant), creation) }
        tx(tenant) { transaction ->
            assertNull(records.get(transaction, tenant, "iam_org_revision", emptyList(), LockMode.NONE))
            val store = PostgresRegisteredObjectStore(registry.snapshots)
            assertTrue(store.page(transaction, tenant, "org_unit", null, 2).isEmpty())
        }
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT action, outcome, reason_code FROM blf_audit WHERE tenant_id = ?").use {
                it.setString(1, tenant.value)
                it.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    assertEquals("ORGANISATION_CHANGE", rows.getString(1))
                    assertEquals("REJECTED", rows.getString(2))
                    assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED.name, rows.getString(3))
                    assertFalse(rows.next())
                }
            }
        }
    }

    @Test
    fun `führende Organisation legt Wurzel nach Berechtigung und mit einmaliger Revision an`() {
        val tenant = tenant()
        val module = checkNotNull(app.organisationRootCreation)
        val commandId = "organisation-root"
        rejected(ErrorCode.ACCESS_DENIED) { module.create(context(tenant), commandId, "Betrieb") }
        val allowed = context(tenant).copy(permissions = setOf("organisation-admin"))
        val result = module.create(allowed, commandId, "Betrieb")
        assertEquals(result, module.create(allowed, commandId, "Betrieb"))
        tx(tenant) { transaction ->
            val counter = records.get(transaction, tenant, "iam_org_revision", emptyList(), LockMode.NONE)
            assertEquals(TypedValue.Integer(1), counter?.fields?.get("revision"))
            val store = PostgresRegisteredObjectStore(registry.snapshots)
            val root = store.find(transaction, tenant, "org_unit", result.unitId, false)
            assertEquals(TypedValue.Text("Betrieb"), root?.properties?.get("name"))
        }
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(
                "SELECT outcome, object_id FROM blf_audit WHERE tenant_id = ? AND action = 'ORGANISATION_CHANGE' ORDER BY sequence",
            ).use {
                it.setString(1, tenant.value)
                it.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    assertEquals("REJECTED", rows.getString(1))
                    assertTrue(rows.next())
                    assertEquals("EXECUTED", rows.getString(1))
                    assertEquals(result.unitId.toString(), rows.getString(2))
                    assertFalse(rows.next())
                }
            }
        }
    }

    @Test
    fun `gewöhnliche Relation wartet auf Revision und legt den Ruheeintrag im Commit ab`() {
        val tenant = tenant()
        val actorIdentity = create(tenant)
        val departed = create(tenant)
        tx(tenant) { transaction ->
            val initial = records.get(transaction, tenant, "iam_identity_lifecycle",
                listOf(TypedValue.Text(departed.toString())), LockMode.NONE)
            assertEquals(TypedValue.Text("ACTIVE"), initial?.fields?.get("state"))
        }
        seedLink(tenant, principal, actorIdentity)
        lifecycle(tenant, departed, Record(mapOf(
            "state" to TypedValue.Text("DISABLED"), "reason" to TypedValue.Text("LEFT"),
        )))
        val caller = context(tenant, actorIdentity)
        val source = app.commands.create(caller, ObjectCreation(
            UUID.randomUUID().toString(), "principal_probe", emptyMap(),
        )).objectId
        val link = RelationCreation(UUID.randomUUID().toString(), "incoming_identity_probe", source, departed)
        val reference = RelationRef(link.relationTypeId, source, departed)
        val key = listOf(RecordValue.Uuid(departed))
        val executor = Executors.newSingleThreadExecutor()
        try {
            val written = tx(tenant) { transaction ->
                assertNull(records.get(transaction, tenant, "iam_assignment_revision", key, LockMode.EXCLUSIVE))
                val pending = executor.submit<UUID> { app.commands.createRelation(caller, link).relationId }
                assertTrue(waitingOnRevision())
                assertFalse(pending.isDone)
                assertEquals(listOf(false), app.identityReads().dormancy.restricted(transaction, tenant, listOf(reference)))
                pending
            }.get(5, TimeUnit.SECONDS)
            tx(tenant) { transaction ->
                val row = records.get(transaction, tenant, "iam_assignment_revision", key, LockMode.NONE)
                assertEquals(TypedValue.Integer(1), row?.fields?.get("revision"))
                assertEquals(listOf(true), app.identityReads().dormancy.restricted(transaction, tenant, listOf(reference)))
                assertEquals(departed, app.relations.find(transaction, tenant, link.relationTypeId, written)?.targetId)
            }
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun `geführtes Attribut bleibt unverändert und die freie Änderung hält die Person des Principals fest`() {
        val tenant = tenant()
        val id = app.commands.create(context(tenant), ObjectCreation(
            "source-protected-person", "identity", mapOf("x_given_name" to TypedValue.Text("Rita")),
        )).objectId
        seedLink(tenant, principal, id)
        bindSource(tenant, id)
        val caller = context(tenant, id)
        val same = app.commands.update(caller, ObjectUpdate(
            "source-same", "identity", id, 1, mapOf("x_given_name" to TypedValue.Text("Rita")),
        ))
        assertEquals(1L, same.version)
        rejected(ErrorCode.ATTRIBUTE_SOURCE_MANAGED) {
            app.commands.update(caller, ObjectUpdate(
                "source-changed", "identity", id, 1, mapOf("x_given_name" to TypedValue.Text("Tina")),
            ))
        }
        val allowed = app.commands.update(caller, ObjectUpdate(
            "source-free", "identity", id, 1, mapOf("x_family_name" to TypedValue.Text("Muster")),
        ))
        assertEquals(2L, allowed.version)
        val store = PostgresRegisteredObjectStore(registry.snapshots)
        tx(tenant) { transaction ->
            val saved = store.read(transaction, tenant, "identity", id, 2, 2).single()
            assertEquals(TypedValue.Text("Rita"), saved.instance.properties["x_given_name"])
            val provenance = checkNotNull(saved.provenance)
            assertEquals(setOf(ActorRecord(principal.issuer, principal.principalId, id, id)), provenance.causes.actors)
            val event = checkNotNull(provenance.objectEvent)
            assertEquals(provenance.causes, PostgresOutboxStore().trace(transaction, tenant, event.eventId)?.causes)
        }
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND reason_code = ?").use {
                it.setString(1, tenant.value)
                it.setString(2, ErrorCode.ATTRIBUTE_SOURCE_MANAGED.name)
                it.executeQuery().use { rows -> rows.next(); assertEquals(1, rows.getInt(1)) }
            }
        }
    }

    private fun bindSource(tenant: TenantId, identity: UUID) = tx(tenant) { transaction ->
        val source = RecordValue.Uuid(UUID.randomUUID())
        val initial = TypedValue.Integer(1)
        records.insert(transaction, tenant, "iam_source", Record(mapOf(
            "source_id" to source, "state" to TypedValue.Text("ACTIVE"),
            "version" to initial, "effective_version" to initial,
        )))
        records.insert(transaction, tenant, "iam_source_configuration", Record(mapOf(
            "source_id" to source, "config_version" to initial, "columns" to RecordValue.Json(CanonicalJson.write(listOf(
                mapOf("column" to "givenName", "attributeId" to "x_given_name", "led" to true),
            ))),
        )))
        records.insert(transaction, tenant, "iam_source_link", Record(mapOf(
            "source_id" to source, "link_id" to RecordValue.Uuid(UUID.randomUUID()),
            "identity_id" to RecordValue.Uuid(identity), "key_id" to TypedValue.Text("active"),
            "correlation_mac" to TypedValue.Text("0".repeat(64)), "version" to initial,
        )))
    }

    @Test
    fun `Objektlesepfad verwendet die Zuordnung und erfasst Abweisungen am Mandanten`() {
        val tenant = tenant(zone = "America/Los_Angeles")
        val person = create(tenant)
        val otherTenant = tenant()
        val otherPerson = create(otherTenant)
        seedLink(tenant, principal, person)
        seedLink(otherTenant, principal, otherPerson)
        val reads = app.identityReads()
        assertEquals(person, reads.objects.get(context(tenant, person), "identity", person).id)
        tx(tenant) {
            val unknown = Actor(principal.issuer, "unbound")
            assertNull(reads.principals.resolve(it, tenant, unknown, null, now))
            rejected(ErrorCode.IDENTITY_CONTEXT_MISSING) { reads.principals.requireDecisive(it, tenant, unknown, now) }
            reads.principals.requireDecisive(it, tenant, principal, now)
        }
        assertEquals(otherPerson, reads.objects.get(context(otherTenant, otherPerson), "identity", otherPerson).id)
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) {
            reads.objects.get(context(tenant, otherPerson), "identity", person)
        }
        assertEquals(1, rejectedContexts(tenant))
        assertEquals(0, rejectedContexts(otherTenant))
        assertThrows(ScopeViolation::class.java) {
            tx(tenant) { reads.principals.resolve(it, otherTenant, principal, null, now) }
        }
        lifecycle(tenant, person, Record(mapOf("state" to TypedValue.Text("DISABLED"))))
        rejected(ErrorCode.ACCESS_DENIED) { reads.objects.get(context(tenant, person), "identity", person) }
        val datedExit = Record(mapOf("state" to TypedValue.Text("ACTIVE"),
            "exit_date" to RecordValue.Date(LocalDate.parse("2099-12-10"))))
        lifecycle(tenant, person, datedExit)
        lifecycle(otherTenant, otherPerson, datedExit)
        assertEquals(person, reads.objects.get(context(tenant, person), "identity", person).id)
        rejected(ErrorCode.ACCESS_DENIED) {
            reads.objects.get(context(otherTenant, otherPerson), "identity", otherPerson)
        }
    }

    @Test
    fun `Objektlesepfad verlangt die erfasste Mandantenzeitzone`() {
        val tenant = tenant(zone = null)
        val person = create(tenant)
        seedLink(tenant, principal, person)
        val reads = app.identityReads()
        rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) {
            reads.objects.get(context(tenant, person), "identity", person)
        }
    }

    @Test
    fun `Lesesicht bindet Typregistratur und listet die registrierte Relation`() {
        Basiskomposition({ DriverManager.getConnection(url) }).use { legacy ->
            rejected(ErrorCode.PORT_NOT_CONFIGURED) { legacy.identityReads() }
        }
        val tenant = tenant()
        val person = create(tenant)
        seedLink(tenant, principal, person)
        val caller = context(tenant, person)
        val source = app.commands.create(caller, ObjectCreation(
            UUID.randomUUID().toString(), "principal_probe", emptyMap(),
        )).objectId
        val target = app.commands.create(caller, ObjectCreation(
            UUID.randomUUID().toString(), "principal_probe", emptyMap(),
        )).objectId
        val relation = app.commands.createRelation(caller, RelationCreation(
            UUID.randomUUID().toString(), "principal_probe_link", source, target,
        ))
        val page = app.identityReads().objects.listRelations(caller, RelationQuery(
            "principal_probe_link", sourceId = source,
        ))
        assertEquals(RelationInstance(tenant, relation.relationId, "principal_probe_link", source, target, 1),
            page.items.single())
        assertNull(page.nextCursor)
    }

    @Test
    fun `anonymisierte Zeile unterscheidet Abweichung fehlendes Ziel und fehlenden Schlüssel`() {
        val tenant = tenant()
        val objectId = create(tenant)
        val detached = UUID.randomUUID()
        seedLink(tenant, principal, detached, former = objectId)
        val reads = app.identityReads()
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) {
            reads.objects.get(context(tenant, objectId), "identity", objectId)
        }
        rejected(ErrorCode.ACCESS_DENIED) { reads.objects.get(context(tenant), "identity", objectId) }
        assertEquals(2, rejectedContexts(tenant))
        val absentKeys = withoutLookupKeys.identityReads()
        rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) {
            absentKeys.objects.get(context(tenant), "identity", objectId)
        }
        assertEquals(2, rejectedContexts(tenant))
    }

    @Test
    fun `exakte Eindeutigkeit speichert lange Principalpaare und unterscheidet zwei Werte`() {
        val tenant = tenant()
        val first = create(tenant)
        val second = create(tenant)
        val longIssuer = largeUnicode(0x10000)
        val longPrincipal = largeUnicode(0x20000)
        val actor = Actor(longIssuer, longPrincipal)
        val other = Actor(longIssuer, longPrincipal.dropLast(2) + "ändern")
        seedLink(tenant, actor, first, escapedPair = true)
        seedLink(tenant, other, second)
        val identity = app.identityReads().principals
        assertEquals(first.toString(), tx(tenant) { identity.resolve(it, tenant, actor, null, now)?.identityId })
        assertEquals(second.toString(), tx(tenant) { identity.resolve(it, tenant, other, null, now)?.identityId })
        val collision = assertThrows(RecordViolation::class.java) {
            seedLink(tenant, actor, second, keyId = "rotated")
        }
        assertTrue(collision.constraint.contains("iam_principal_link_pair"))
    }

    @Test
    fun `Personenprojektion enthält Dienstidentität und wartet auf eine konkurrierende Zuordnung`() {
        val tenant = tenant()
        val person = create(tenant)
        val other = create(tenant)
        val service = create(tenant)
        lifecycle(tenant, service, Record(mapOf("kind" to TypedValue.Text("SERVICE"))))
        tx(tenant) {
            app.relations.insert(it, tenant, RelationInstance(
                tenant, UUID.randomUUID(), "identity_responsible", service, person, 1,
            ))
        }
        val link = seedLink(tenant, principal, service)
        val readers = app.identityReads()
        val prior = ActorRecord(principal.issuer, principal.principalId, service, person)
        val change = IdentityMembershipChange(
            listOf(IdentityPersonChange(service, person, other)),
            listOf(PrincipalIdentityChange(principal, service, other)),
        )
        val sqlStarted = CountDownLatch(1)
        val pool = Executors.newSingleThreadExecutor()
        try {
            val writer = tx(tenant) { tx ->
                val projection = readers.principals.identitiesOfActors(tx, tenant, listOf(prior), change).single()
                assertEquals(mapOf(person to setOf(person, service)), projection.before)
                assertEquals(mapOf(person to setOf(person), other to setOf(other, service)), projection.after)
                val future = pool.submit<Boolean> { reassign(tenant, link, other, sqlStarted) }
                assertTrue(sqlStarted.await(5, TimeUnit.SECONDS))
                assertTrue(waitingOnRevision())
                assertFalse(future.isDone)
                assertTrue(readers.principals.samePerson(tx, tenant, prior, ActorRecord("i", "other", person, person)))
                future
            }
            assertTrue(writer.get(5, TimeUnit.SECONDS))
        } finally {
            pool.shutdownNow()
        }
        tx(tenant) {
            assertEquals(other, readers.principals.actorRecord(it, tenant, principal, now).identityId)
            assertTrue(readers.principals.belongsTo(it, tenant, prior, service, person))
        }
    }

    @Test
    fun `Ruhenssicht bewahrt die Stellung nach dem Umhängen und liefert Relationen in Eingabereihenfolge`() {
        val tenant = tenant()
        val first = create(tenant)
        val second = create(tenant)
        val link = seedLink(tenant, principal, first)
        val relation = RelationRef("identity_responsible", first, second)
        val reversed = RelationRef("identity_responsible", second, first)
        val reads = app.identityReads()
        seedDormancy(tenant, first, relation)
        assertTrue(reassign(tenant, link, second, CountDownLatch(1)))
        tx(tenant) {
            assertEquals(second, reads.principals.actorRecord(it, tenant, principal, now).identityId)
            assertEquals(listOf(false, true, true, false), reads.dormancy.restricted(
                it, tenant, listOf(reversed, relation, relation, reversed),
            ))
            assertTrue(reads.dormancy.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-a", principal))
            assertFalse(reads.dormancy.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-b", principal))
            rejected(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE) {
                val unavailable = withoutLookupKeys.identityReads().dormancy
                unavailable.isDormant(it, tenant, DormantPosition.ROLE_OWNER, "role-a", principal)
            }
        }
    }

    private fun seedDormancy(tenant: TenantId, identity: UUID, relation: RelationRef) = tx(tenant) { tx ->
        val common = mapOf(
            "identity_id" to RecordValue.Uuid(identity), "party_person_ids" to RecordValue.Json("[]"),
            "since" to RecordValue.DateTime(now), "version" to TypedValue.Integer(1),
        )
        records.insert(tx, tenant, "iam_dormant_link", Record(common + mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "kind" to TypedValue.Text("ROLE_OWNER"),
            "ref" to TypedValue.Text("role-a"), "link_key" to TypedValue.Text("role-entry"),
            "key_id" to TypedValue.Text("active"),
            "principal_key" to TypedValue.Text(keys.digest(tenant, principal, "active")),
        )))
        records.insert(tx, tenant, "iam_dormant_link", Record(common + mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "kind" to TypedValue.Text("RELATION"),
            "relation_type_id" to TypedValue.Text(relation.relationTypeId),
            "link_key" to TypedValue.Text("relation-entry"),
            "source_id" to RecordValue.Uuid(relation.sourceId), "target_id" to RecordValue.Uuid(relation.targetId),
        )))
    }

    private fun seedLink(
        tenant: TenantId, actor: Actor, identity: UUID, former: UUID? = null, keyId: String = "active",
        escapedPair: Boolean = false,
    ): UUID {
        val link = UUID.randomUUID()
        val pair = if (former == null) PrincipalPair.records(actor).fields.toMutableMap() else mutableMapOf()
        if (escapedPair) {
            val encoded = (pair.getValue("principal_pair") as RecordValue.Json).value
            pair["principal_pair"] = RecordValue.Json(encoded.replaceFirst("[", "\\u005b"))
        }
        tx(tenant) { tx ->
            records.insert(tx, tenant, "iam_principal_link", Record(pair + mapOf(
                "link_id" to RecordValue.Uuid(link), "identity_id" to RecordValue.Uuid(identity),
                "person_id" to former?.let { RecordValue.Uuid(it) }, "version" to TypedValue.Integer(1),
                "key_id" to TypedValue.Text(keyId),
                "principal_key" to TypedValue.Text(keys.digest(tenant, actor, keyId)),
            )))
        }
        return link
    }

    private fun reassign(tenant: TenantId, link: UUID, target: UUID, started: CountDownLatch): Boolean = tx(tenant) {
        started.countDown()
        check(records.update(it, tenant, "iam_principal_state", emptyList(), Record(mapOf(
            "revision" to TypedValue.Integer(0),
        )), Record(mapOf("revision" to TypedValue.Integer(1)))))
        records.update(it, tenant, "iam_principal_link", listOf(RecordValue.Uuid(link)), Record(emptyMap()),
            Record(mapOf("identity_id" to RecordValue.Uuid(target))))
    }

    private fun waitingOnRevision(): Boolean = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            repeat(100) {
                val waiting = statement.executeQuery(
                    "SELECT EXISTS(SELECT 1 FROM pg_stat_activity WHERE wait_event_type = 'Lock' " +
                        "AND wait_event = 'advisory' AND datname = current_database())",
                ).use { it.next(); it.getBoolean(1) }
                if (waiting) return true
                Thread.sleep(25)
            }
            false
        }
    }

    private fun tenant(zone: String? = "UTC"): TenantId = tenants.next().also { tenant ->
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        keys.register(tenant)
        tx(tenant) {
            records.insert(it, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            if (zone != null) {
                records.insert(it, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text(zone))))
            }
        }
    }

    private fun create(tenant: TenantId): UUID = app.commands.create(context(tenant), ObjectCreation(
        UUID.randomUUID().toString(), "identity", emptyMap(),
    )).objectId

    private fun lifecycle(tenant: TenantId, identityId: UUID, changes: Record) = tx(tenant) {
        assertTrue(records.update(
            it, tenant, "iam_identity_lifecycle", listOf(TypedValue.Text(identityId.toString())),
            Record(emptyMap()), changes,
        ))
    }

    private fun context(tenant: TenantId, identityId: UUID? = null) = SecurityContext(
        principal.principalId, "USER", principal.issuer, tenant.value, identityId?.toString(),
        setOf("iam-admin"), now, UUID.randomUUID().toString(),
    )

    private fun rejected(code: ErrorCode, run: () -> Unit) =
        assertEquals(code, assertThrows(BlfException::class.java) { run() }.code)

    private fun <T> tx(tenant: TenantId, run: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), run)

    private fun rejectedContexts(tenant: TenantId): Int = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement(
            "SELECT count(*) FROM blf_audit WHERE tenant_id = ? AND action = 'IDENTITY_CONTEXT_REJECTED'",
        )
            .use { query ->
                query.setString(1, tenant.value)
                query.executeQuery().use { rows -> rows.next(); rows.getInt(1) }
            }
    }

    private fun largeUnicode(start: Int): String =
        (0 until 900).map { offset -> String(Character.toChars(start + offset * 31)) }.joinToString("")
}

@ObjectType("principal_probe")
@Relation(id = "principal_probe_link", target = "principal_probe", min = 0)
@Relation(id = "incoming_identity_probe", target = "identity", min = 0)
private class PrincipalReadProbe

private object PrincipalReadTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(PrincipalReadProbe::class.java)
}

/** Die Probe hält separate 256-Bit-Schlüssel je Aufbau und Mandant. */
internal class PgLookupKeys : LookupKeyProvider {
    private val secrets = mutableMapOf<TenantId, Map<String, ByteArray>>()

    fun register(tenant: TenantId) {
        secrets[tenant] = listOf("active", "rotated").associateWith { ByteArray(32).also(SecureRandom()::nextBytes) }
    }

    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String =
        "active".also { check(secrets.getValue(tenantId).containsKey(it)) }

    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> =
        secrets.getValue(tenantId).keys.toList()

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(secrets.getValue(tenantId).getValue(keyId), "HmacSHA256"))
        }.doFinal(input)

    fun digest(tenant: TenantId, actor: Actor, keyId: String): String = HexFormat.of().formatHex(
        mac(tenant, keyId, CanonicalJson.bytes(listOf("principal-link", tenant.value, actor.issuer, actor.principalId))),
    )
}
