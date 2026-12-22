package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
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
    private val tenants = Mandanten(22)
    private val keys = PgLookupKeys()
    private val registry = Basiskomposition.registry(listOf(PrincipalReadTestTypes), "referenzanwendung")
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

    /** @spec SPEC-428 Nr. 3 a) Fehlende Ports des registrierten Profils */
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

    /** @spec SPEC-428 Nr. 3 f) und SPEC-362 Nr. 6 · tatsächlicher Quellenvermerk vor Starterfolg. */
    @Test
    fun `vorhandener Archivvermerk wird vor der Freigabe des registrierten Profils gelesen`() {
        val tenant = tenant()
        val checked = archive.archive()
        val payload = CanonicalJson.write(mapOf(
            "sourceId" to UUID.randomUUID().toString(), "identityId" to UUID.randomUUID().toString(),
            "kind" to "UNLINKED", "keyId" to "active", "mac" to "0".repeat(43),
        ))
        val mark = UUID.randomUUID()
        checked.append(MarkEntry(tenant, MarkCategory.SOURCE_BLOCK, mark.toString(), MarkOp.SET, payload, now))
        try {
            Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked).use { started ->
                tx(tenant) { transaction ->
                    val stored = records.get(transaction, tenant, "iam_source_block", listOf(RecordValue.Uuid(mark)), LockMode.NONE)
                    assertEquals(TypedValue.Text("UNLINKED"), stored?.fields?.get("kind"))
                }
                val result = started.commands.create(context(tenant), ObjectCreation("after-mark", "identity",
                    mapOf("x_given_name" to TypedValue.Text("Werk"))))
                assertEquals(result.objectId, started.queries.get(context(tenant), "identity", result.objectId).id)
            }
        } finally {
            checked.purge(tenant)
        }
    }

    /**
     * Die Zurückhaltung steht nach dem ersten Start vollständig in PostgreSQL; der zweite Start ändert nichts.
     *
     * @spec SPEC-362 Nr. 5 und 6 · SPEC-428 Nr. 3 f) archiviertes `SET` zu `SOURCE_HOLDBACK` und erneuter Start
     */
    @Test
    fun `archivierte Zurückhaltung einer Quelle wirkt am PostgreSQL-Bestand genau einmal`(@TempDir work: Path) {
        val tenant = tenant()
        val other = tenant()
        val (mark, objectId, person, run) = List(4) { UUID.randomUUID() }
        val payload = CanonicalJson.write(mapOf("objectId" to objectId.toString(), "name" to "department",
            "runId" to run.toString(), "beneficiaryPersonIds" to listOf(person.toString())))
        ArchivePostgresFixture(work.resolve("holdback-archive")).use { archive ->
            val checked = archive.archive()
            checked.append(MarkEntry(tenant, MarkCategory.SOURCE_HOLDBACK, mark.toString(), MarkOp.SET, payload, now))

            startAndClose(checked)

            val first = checkNotNull(storedMark(tenant, "iam_source_holdback", mark))
            assertEquals(mapOf("object_id" to RecordValue.Uuid(objectId), "name" to TypedValue.Text("department"),
                "run_id" to RecordValue.Uuid(run), "created_at" to RecordValue.DateTime(now),
                "version" to TypedValue.Integer(1), "source_id" to null, "key_id" to null, "correlation_mac" to null),
                listOf("object_id", "name", "run_id", "created_at", "version", "source_id", "key_id", "correlation_mac")
                    .associateWith { first.fields[it] })
            assertEquals(listOf(person.toString()),
                JsonReader.read((first.fields.getValue("beneficiary_person_ids") as RecordValue.Json).value))
            assertEquals(listOf("SOURCE_LINK_CHANGE"), bootstrapActions(tenant))
            assertNull(storedMark(other, "iam_source_holdback", mark))

            startAndClose(checked)

            assertEquals(first, storedMark(tenant, "iam_source_holdback", mark))
            assertEquals(listOf("SOURCE_LINK_CHANGE"), bootstrapActions(tenant))
        }
    }

    /**
     * Das `CLEAR` entfernt den Sperrvermerk des früheren Starts und schließt ihn; das weiter archivierte `SET` legt ihn
     * beim zweiten Start nicht neu an. Der gleichnamige Vermerk eines anderen Mandanten bleibt.
     *
     * @spec SPEC-362 Nr. 5 und 6 · SPEC-428 Nr. 3 f) archiviertes `CLEAR` zu bestehendem `SOURCE_BLOCK` und erneuter Start
     */
    @Test
    fun `archiviertes Ende eines Sperrvermerks bleibt am PostgreSQL-Bestand auch nach erneutem Start`(@TempDir work: Path) {
        val tenant = tenant()
        val other = tenant()
        val mark = UUID.randomUUID()
        fun set(id: TenantId) = MarkEntry(id, MarkCategory.SOURCE_BLOCK, mark.toString(), MarkOp.SET,
            CanonicalJson.write(mapOf("kind" to "UNLINKED", "sourceId" to UUID.randomUUID().toString(),
                "identityId" to UUID.randomUUID().toString(), "keyId" to "active", "mac" to "0".repeat(43))), now)
        ArchivePostgresFixture(work.resolve("block-archive")).use { archive ->
            val checked = archive.archive()
            listOf(tenant, other).map(::set).forEach(checked::append)
            startAndClose(checked)
            val foreign = checkNotNull(storedMark(other, "iam_source_block", mark))
            assertEquals(TypedValue.Text("UNLINKED"), storedMark(tenant, "iam_source_block", mark)?.fields?.get("kind"))
            assertNull(closedMark(tenant, mark))
            checked.append(MarkEntry(tenant, MarkCategory.SOURCE_BLOCK, mark.toString(), MarkOp.CLEAR, null, now))

            startAndClose(checked)

            val closed = checkNotNull(closedMark(tenant, mark))
            repeat(2) { round ->
                if (round == 1) startAndClose(checked)
                assertNull(storedMark(tenant, "iam_source_block", mark))
                assertEquals(closed, closedMark(tenant, mark))
                assertEquals(List(2) { "SOURCE_LINK_CHANGE" }, bootstrapActions(tenant))
                assertEquals(foreign, storedMark(other, "iam_source_block", mark))
                assertNull(closedMark(other, mark))
            }
        }
    }

    private fun startAndClose(archive: PostgresArchive) = Basiskomposition({ DriverManager.getConnection(url) },
        clock = Clock { now }, registry = registry, identityLookupKeys = keys, identityDeletionArchive = archive,
        identityMarkArchive = archive).close()

    private fun storedMark(tenant: TenantId, table: String, id: UUID): Record? = tx(tenant) {
        records.get(it, tenant, table, listOf(RecordValue.Uuid(id)), LockMode.NONE)
    }

    private fun closedMark(tenant: TenantId, id: UUID): Record? = tx(tenant) {
        records.get(it, tenant, "iam_closed_mark",
            listOf(TypedValue.Text("SOURCE_BLOCK"), TypedValue.Text(id.toString())), LockMode.NONE)
    }

    private fun bootstrapActions(tenant: TenantId): List<String> = DriverManager.getConnection(url).use { connection ->
        connection.prepareStatement("SELECT action FROM blf_audit WHERE tenant_id = ? AND actor_issuer = 'system' " +
            "AND actor_principal_id = 'bootstrap'").use { query ->
            query.setString(1, tenant.value)
            query.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    /** @spec SPEC-428 Nr. 3 c) Erreichbarkeit der Ablage */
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

    /** @spec SPEC-428 Nr. 3 f) und SPEC-125 g) · tatsächlicher Abschluss vor der Freigabe und Wiederholung. */
    @Test
    fun `vorhandene archivierte Löschung wirkt vor der Freigabe genau einmal`(@TempDir work: Path) {
        val tenant = tenant()
        ArchivePostgresFixture(work.resolve("deletion-archive")).use { archive ->
            val checked = archive.archive()
            val objectId = create(tenant)
            checked.append(DeletionEntry(tenant, objectId, now))
            repeat(2) {
                Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                    identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked).use { started ->
                    assertEquals(ErrorCode.OBJECT_NOT_FOUND, assertThrows(BlfException::class.java) {
                        started.queries.get(context(tenant), "identity", objectId)
                    }.code)
                    tx(tenant) { transaction ->
                        val objectStore = PostgresRegisteredObjectStore(registry.snapshots)
                        assertNull(objectStore.find(transaction, tenant, "identity", objectId, false))
                        assertTrue(objectStore.versions(transaction, tenant, "identity", objectId).isEmpty())
                        assertNull(records.get(transaction, tenant, "iam_identity_lifecycle", listOf(TypedValue.Text(objectId.toString())), LockMode.NONE))
                    }
                }
            }
        }
    }

    /** @spec SPEC-125 g) (2), (7) und (9) · SPEC-424 Nr. 1 g) · tatsächlicher Archivabschluss aktiver und vorgemerkter Zugriffe. */
    @Test
    fun `Archivierte Zielobjektlöschung beendet aktive und vorgemerkte Zugriffe mit einer gemeinsamen Korrelation`(@TempDir work: Path) {
        val tenant = tenant()
        val other = tenant()
        val activeIdentity = create(tenant)
        val scheduledIdentity = create(tenant)
        val foreignIdentity = create(other)
        val target = app.commands.create(context(tenant), ObjectCreation(UUID.randomUUID().toString(), "principal_probe", emptyMap())).objectId
        val foreignTarget = app.commands.create(context(other), ObjectCreation(UUID.randomUUID().toString(), "principal_probe", emptyMap())).objectId
        val relation = app.commands.createRelation(context(tenant), RelationCreation(UUID.randomUUID().toString(),
            "incoming_identity_probe", target, activeIdentity))
        val activeGrant = relation.relationId
        val scheduledGrant = UUID.randomUUID()
        val offer = UUID.randomUUID()
        fun seed(tenantId: TenantId, id: UUID, identity: UUID, targetId: UUID, state: String) = tx(tenantId) { transaction ->
            records.insert(transaction, tenantId, "iam_access_grant", Record(mapOf(
                "grant_id" to TypedValue.Text(id.toString()), "identity_id" to TypedValue.Text(identity.toString()),
                "target_id" to TypedValue.Text(targetId.toString()), "offer_id" to TypedValue.Text(offer.toString()),
                "relation_type_id" to TypedValue.Text("incoming_identity_probe"), "state" to TypedValue.Text(state),
                "valid_from" to RecordValue.DateTime(now), "origin_kind" to TypedValue.Text("REQUEST"),
                "origin_causes" to TypedValue.Text(CauseSetCodec.write(fixtureOperationCauses)),
                "version" to TypedValue.Integer(1), "live_key" to TypedValue.Text(id.toString()),
            )))
        }
        seed(tenant, activeGrant, activeIdentity, target, "ACTIVE")
        seed(tenant, scheduledGrant, scheduledIdentity, target, "SCHEDULED")
        seed(other, scheduledGrant, foreignIdentity, foreignTarget, "SCHEDULED")
        fun revisions() = tx(tenant) { transaction ->
            listOf(activeIdentity, scheduledIdentity).map { id ->
                val row = records.get(transaction, tenant, "iam_assignment_revision",
                    listOf(RecordValue.Uuid(id)), LockMode.NONE)
                (row?.fields?.get("revision") as TypedValue.Integer?)?.value ?: 0L
            }
        }
        val revisionsBefore = revisions()
        ArchivePostgresFixture(work.resolve("grant-archive")).use { archive ->
            val checked = archive.archive()
            checked.append(DeletionEntry(tenant, target, now))
            repeat(2) {
                Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
                    identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked).use {
                    tx(tenant) { transaction ->
                        assertNull(PostgresRegisteredObjectStore(registry.snapshots).find(transaction, tenant, "principal_probe", target, false))
                        assertNull(PostgresRelationStore(registry.snapshots).find(transaction, tenant, "incoming_identity_probe", relation.relationId))
                        for (id in listOf(activeGrant, scheduledGrant)) {
                            val row = checkNotNull(records.get(transaction, tenant, "iam_access_grant",
                                listOf(TypedValue.Text(id.toString())), LockMode.NONE))
                            assertEquals(TypedValue.Text("ENDED"), row.fields["state"])
                            assertEquals(TypedValue.Text("TARGET_DELETED"), row.fields["end_reason"])
                            assertEquals(TypedValue.Integer(2), row.fields["version"])
                            assertNull(row.fields["live_key"])
                        }
                    }
                }
            }
        }
        assertTrue(revisionsBefore.zip(revisions()).all { (before, after) -> after > before }, "assignmentRevision je Zugriff")
        val actions = DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT action, correlation_id FROM blf_audit WHERE tenant_id = ? AND actor_issuer = 'system' AND actor_principal_id = 'bootstrap'")
                .use { query ->
                    query.setString(1, tenant.value)
                    query.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1) to rows.getString(2)) } }
                }
        }
        assertEquals(mapOf("ACCESS_GRANT_CHANGE" to 2, "OBJECT_DELETE" to 1, "CAUSES_UNKNOWN" to 1),
            actions.groupingBy { it.first }.eachCount())
        val correlation = actions.map { it.second }.distinct().single()
        val events = tx(tenant) { transaction -> PostgresOutboxStore().unsent(transaction, tenant, null, 100) }
            .filter { (JsonReader.read(it.body.decodeToString()) as Map<*, *>)["correlationId"] == correlation }
        assertEquals(mapOf("AccessGrantChanged.v1" to 2, "ObjectChanged.v2" to 1, "RelationChanged.v2" to 1),
            events.groupingBy { it.type }.eachCount())
        assertTrue(events.all { it.causes.unknown })
        assertEquals(setOf(activeGrant, scheduledGrant), events.filter { it.type == "AccessGrantChanged.v1" }.map { it.aggregateId }.toSet())
        tx(other) { transaction ->
            val foreign = checkNotNull(records.get(transaction, other, "iam_access_grant",
                listOf(TypedValue.Text(scheduledGrant.toString())), LockMode.NONE))
            assertEquals(TypedValue.Text("SCHEDULED"), foreign.fields["state"])
            assertEquals(TypedValue.Integer(1), foreign.fields["version"])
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
            "correlation_mac" to TypedValue.Text("0".repeat(43)), "version" to initial,
        )))
    }

    /** @spec SPEC-346 Nr. 3 Mandantengebundene Auflösung und Audit bei widersprechendem Kontext */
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
    fun `Lesesicht bindet Typregistratur und listet die registrierte Relation`() {
        val missing = assertThrows(InitializationFailed::class.java) { Basiskomposition({ DriverManager.getConnection(url) }) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("LookupKeyProvider", missing.port)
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

    /** @spec SPEC-346 Nr. 3 Auflösung einer anonymisierten Zuordnung und fehlender Schlüssel */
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

    /** @spec SPEC-348 Nr. 5 Personenprojektion mit Dienstidentität und paralleler Zuordnung */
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
            ), fixtureOperationCauses)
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

    private fun seedLink(
        tenant: TenantId, actor: Actor, identity: UUID, former: UUID? = null, keyId: String = "active",
    ): UUID {
        val link = UUID.randomUUID()
        val pair = if (former == null) PrincipalPair.records(actor).fields else emptyMap()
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
    private val secrets = java.util.concurrent.ConcurrentHashMap<TenantId, Map<String, ByteArray>>()

    fun register(tenant: TenantId) {
        secrets.computeIfAbsent(tenant) {
            LookupPurpose.entries.flatMap(::ids).associateWith { ByteArray(32).also(SecureRandom()::nextBytes) }
        }
    }

    private fun ids(purpose: LookupPurpose): List<String> = listOf("active", "rotated").map { id ->
        if (purpose == LookupPurpose.PRINCIPAL_LINK) id else "${purpose.name}:$id"
    }

    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String =
        readableKeyIds(tenantId, purpose).first()

    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> =
        ids(purpose).also { check(secrets.getValue(tenantId).keys.containsAll(it)) }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray =
        Mac.getInstance("HmacSHA256").apply {
            init(SecretKeySpec(secrets.getValue(tenantId).getValue(keyId), "HmacSHA256"))
        }.doFinal(input)

    fun digest(tenant: TenantId, actor: Actor, keyId: String): String = HexFormat.of().formatHex(
        mac(tenant, keyId, CanonicalJson.bytes(listOf("principal-link", tenant.value, actor.issuer, actor.principalId))),
    )
}
