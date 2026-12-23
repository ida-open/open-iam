package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance


/** Wiederanwendung von Vermerken und Löschungen der Ablage beim Start, geprüft am Bestand in PostgreSQL. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ArchivwiederanwendungPostgresTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val tenants = Mandanten(6)
    private val keys = PgLookupKeys()
    private val registry = Basiskomposition.registry(listOf(PrincipalReadTestTypes), "referenzanwendung")
    private val records = PostgresRecordStore()
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture
    private lateinit var app: Basiskomposition

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("archive_replay_probe", Referenzschema.registry(registry), work)
        val grants = Basiskomposition.GRANTS + listOf("object.create", "relation.create")
            .map { Grant("iam-admin", it, "principal_probe") }
        archive = ArchivePostgresFixture(work.resolve("empty-archive"))
        val checked = archive.archive()
        app = Basiskomposition({ DriverManager.getConnection(url) }, grants, clock = Clock { now }, registry = registry,
            identityLookupKeys = keys, identityDeletionArchive = checked, identityMarkArchive = checked)
    }

    @AfterAll
    fun closeApp() {
        if (::app.isInitialized) app.close()
        if (::archive.isInitialized) archive.close()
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
     * @spec SPEC-362 Nr. 5 und 6 · SPEC-428 Nr. 3 f)
     *   archiviertes `CLEAR` zu bestehendem `SOURCE_BLOCK` und erneuter Start
     */
    @Test
    fun `archiviertes Ende eines Sperrvermerks bleibt am PostgreSQL-Bestand auch nach erneutem Start`(
        @TempDir work: Path,
    ) {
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

    private fun bootstrapActions(tenant: TenantId): List<String> = bootstrapAudit(tenant).map { it.first }

    /** Aktion und Korrelation je Auditeintrag des Starts. */
    private fun bootstrapAudit(tenant: TenantId): List<Pair<String, String>> =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement("SELECT action, correlation_id FROM blf_audit WHERE tenant_id = ? " +
                "AND actor_issuer = 'system' AND actor_principal_id = 'bootstrap'").use { query ->
                query.setString(1, tenant.value)
                query.executeQuery().use { rows ->
                    buildList { while (rows.next()) add(rows.getString(1) to rows.getString(2)) }
                }
            }
        }

    /** Ein Zugriff [active] mit Relation, ein vorgemerkter und einer mit derselben Kennung im Mandanten [other]. */
    private inner class Zugriffe(val tenant: TenantId, val other: TenantId) {
        val identities = List(2) { create(tenant, "identity") }
        val target = create(tenant, "principal_probe")
        val active: UUID = app.commands.createRelation(context(tenant), RelationCreation(UUID.randomUUID().toString(),
            "incoming_identity_probe", target, identities.first())).relationId
        val scheduled: UUID = UUID.randomUUID()

        init {
            grant(tenant, active, identities.first(), target, "ACTIVE")
            grant(tenant, scheduled, identities.last(), target, "SCHEDULED")
            grant(other, scheduled, create(other, "identity"), create(other, "principal_probe"), "SCHEDULED")
        }

        private fun grant(tenantId: TenantId, id: UUID, identity: UUID, targetId: UUID, state: String) = tx(tenantId) {
            records.insert(it, tenantId, "iam_access_grant", Record(mapOf(
                "grant_id" to TypedValue.Text(id.toString()), "identity_id" to TypedValue.Text(identity.toString()),
                "target_id" to TypedValue.Text(targetId.toString()),
                "offer_id" to TypedValue.Text(UUID.randomUUID().toString()),
                "relation_type_id" to TypedValue.Text("incoming_identity_probe"), "state" to TypedValue.Text(state),
                "valid_from" to RecordValue.DateTime(now), "origin_kind" to TypedValue.Text("REQUEST"),
                "origin_causes" to TypedValue.Text(CauseSetCodec.write(fixtureOperationCauses)),
                "version" to TypedValue.Integer(1), "live_key" to TypedValue.Text(id.toString()),
            )))
        }

        fun stored(tenantId: TenantId, id: UUID): Record = tx(tenantId) {
            checkNotNull(records.get(it, tenantId, "iam_access_grant", listOf(TypedValue.Text(id.toString())),
                LockMode.NONE))
        }

        fun revisions(): List<Long> = tx(tenant) { transaction ->
            identities.map { id ->
                val row = records.get(transaction, tenant, "iam_assignment_revision",
                    listOf(RecordValue.Uuid(id)), LockMode.NONE)
                (row?.fields?.get("revision") as TypedValue.Integer?)?.value ?: 0L
            }
        }

        fun assertEnded() {
            tx(tenant) {
                assertNull(PostgresRegisteredObjectStore(registry.snapshots).find(it, tenant,
                    "principal_probe", target, false))
                assertNull(PostgresRelationStore(registry.snapshots).find(it, tenant,
                    "incoming_identity_probe", active))
            }
            for (id in listOf(active, scheduled)) {
                val fields = stored(tenant, id).fields
                assertEquals(TypedValue.Text("ENDED"), fields["state"])
                assertEquals(TypedValue.Text("TARGET_DELETED"), fields["end_reason"])
                assertEquals(TypedValue.Integer(2), fields["version"])
                assertNull(fields["live_key"])
            }
        }
    }

    /** @spec SPEC-125 g) (2), (7) und (9) · SPEC-424 Nr. 1 g) · Archivabschluss aktiver und vorgemerkter Zugriffe */
    @Test
    fun `Archivierte Zielobjektlöschung beendet aktive und vorgemerkte Zugriffe mit einer gemeinsamen Korrelation`(
        @TempDir work: Path,
    ) {
        val access = Zugriffe(tenant(), tenant())
        val tenant = access.tenant
        val before = access.revisions()
        ArchivePostgresFixture(work.resolve("grant-archive")).use { archive ->
            val checked = archive.archive()
            checked.append(DeletionEntry(tenant, access.target, now))
            repeat(2) {
                startAndClose(checked)
                access.assertEnded()
            }
        }
        assertTrue(before.zip(access.revisions()).all { (old, new) -> new > old }, "assignmentRevision je Zugriff")
        val actions = bootstrapAudit(tenant)
        assertEquals(mapOf("ACCESS_GRANT_CHANGE" to 2, "OBJECT_DELETE" to 1, "CAUSES_UNKNOWN" to 1),
            actions.groupingBy { it.first }.eachCount())
        val correlation = actions.map { it.second }.distinct().single()
        val events = tx(tenant) { PostgresOutboxStore().unsent(it, tenant, null, 100) }
            .filter { (JsonReader.read(it.body.decodeToString()) as Map<*, *>)["correlationId"] == correlation }
        assertEquals(mapOf("AccessGrantChanged.v1" to 2, "ObjectChanged.v2" to 1, "RelationChanged.v2" to 1),
            events.groupingBy { it.type }.eachCount())
        assertTrue(events.all { it.causes.unknown })
        assertEquals(setOf(access.active, access.scheduled),
            events.filter { it.type == "AccessGrantChanged.v1" }.map { it.aggregateId }.toSet())
        val foreign = access.stored(access.other, access.scheduled).fields
        assertEquals(TypedValue.Text("SCHEDULED"), foreign["state"])
        assertEquals(TypedValue.Integer(1), foreign["version"])
    }

    private fun tenant(): TenantId = tenants.next().also { tenant ->
        app.unitOfWork.execute(TransactionScope.Installation) {
            app.tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        keys.register(tenant)
        tx(tenant) {
            records.insert(it, tenant, "iam_principal_state", Record(mapOf(
                "revision" to TypedValue.Integer(0), "had_person" to TypedValue.Bool(false),
            )))
            records.insert(it, tenant, "iam_tenant_time_zone", Record(mapOf("zone" to TypedValue.Text("UTC"))))
        }
    }

    private fun create(tenant: TenantId, type: String): UUID = app.commands.create(context(tenant),
        ObjectCreation(UUID.randomUUID().toString(), type, emptyMap())).objectId

    private fun context(tenant: TenantId) = SecurityContext("a-person", "USER", "https://idp.example", tenant.value,
        null, setOf("iam-admin"), now, UUID.randomUUID().toString())

    private fun <T> tx(tenant: TenantId, run: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), run)
}
