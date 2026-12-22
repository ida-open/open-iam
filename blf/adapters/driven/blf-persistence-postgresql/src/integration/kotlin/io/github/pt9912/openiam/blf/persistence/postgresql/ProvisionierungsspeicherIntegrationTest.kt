package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.Provisionierungsauftrag.Nachweis
import io.github.pt9912.openiam.blf.persistence.postgresql.Provisionierungsauftrag.Zuordnung
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Speicheroperationen der Provisionierung gegen PostgreSQL (LH-FA-36, SPEC-300 Nr. 5, SPEC-446 Nr. 3 e)) auf dem
 * DDL-Fixture `referenzschema` mit der Altform `durchstich-objekte.sql`: Mandantenfilter von `RelationStore.byTarget`
 * und der Index-Abfrage von `RecordStore`, Versionsbedingung von `RelationStore.delete`, freie Zieltexte der Aufträge.
 * Beide Mandanten führen dieselben Kennungen, sodass allein `tenant_id` sie trennt. Die Aufträge schreibt der Testtyp
 * [Provisionierungsauftrag].
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class ProvisionierungsspeicherIntegrationTest {
    private lateinit var jdbcUrl: String
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val unitOfWork = PostgresUnitOfWork(connections)
    private val tenants = PostgresTenantRegistry()
    private val records =
        PostgresRecordStore(DdlFixtureQuellen.modulKopien(REFERENZSCHEMA), listOf("open-iam-provisioning"))
    private val relations = PostgresRelationStore()
    private val identity = UUID.randomUUID()
    private val role = UUID.randomUUID()

    @BeforeAll
    fun schema(umgebung: PersistenzTestumgebung) {
        jdbcUrl = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
        umgebung.ergaenzeLegacyObjekte(jdbcUrl, DdlFixtureQuellen.registryStoreTypes)
    }

    /** Mandant mit Identität und Rolle unter den Kennungen dieses Tests. */
    private fun tenant(): TenantId {
        val tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        connections().use { c ->
            for (sql in listOf(
                "INSERT INTO obj_identity (tenant_id, id, schema_version, version, x_given_name, x_family_name) " +
                    "VALUES (?, ?, '', 1, 'Ada', 'Lovelace')",
                "INSERT INTO obj_role (tenant_id, id, schema_version, version, name) VALUES (?, ?, '', 1, 'berichte')",
            )) {
                c.prepareStatement(sql).use {
                    it.setString(1, tenant.value)
                    it.setObject(2, if (sql.contains("obj_role")) role else identity)
                    it.executeUpdate()
                }
            }
        }
        return tenant
    }

    private fun relation(tenant: TenantId) =
        RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1)

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    /** @spec SPEC-300 Nr. 5 · Zielrelationen je Mandant */
    @Test
    fun `byTarget liefert allein die Relationen des eigenen Mandanten`() {
        val a = tenant()
        val b = tenant()
        val own = relation(a)
        tx(a) { relations.insert(it, a, own, fixtureOperationCauses) }
        tx(b) { relations.insert(it, b, relation(b), fixtureOperationCauses) }

        assertEquals(listOf(own), tx(a) { relations.byTarget(it, a, "role_assignment", identity, null, 10) })
    }

    /** @spec SPEC-300 Nr. 5 · Quellrelationen je Mandant */
    @Test
    fun `bySource liefert allein die Relationen der Quelle im eigenen Mandanten`() {
        val a = tenant()
        val b = tenant()
        val own = RelationInstance(a, UUID.randomUUID(), "role_assignment", role, identity, 1)
        tx(a) { relations.insert(it, a, own, fixtureOperationCauses) }
        tx(b) { relations.insert(it, b, relation(b), fixtureOperationCauses) }

        assertEquals(listOf(own), tx(a) { relations.bySource(it, a, "role_assignment", role, null, 10) })
        assertTrue(tx(a) { relations.bySource(it, a, "role_assignment", identity, null, 10) }.isEmpty())
    }

    /** @spec SPEC-441 Nr. 4 e) · Ordnung und Seitenübergang von bySource */
    @Test
    fun `bySource blättert mit after aufsteigend nach relationId, ohne den Cursor und ohne Wiederholung`() {
        val a = tenant()
        val b = tenant()
        val ids = List(5) { UUID(0, it + 1L) }
        tx(a) { tx ->
            ids.reversed().forEach {
                relations.insert(tx, a, RelationInstance(a, it, "role_assignment", role, identity, 1), fixtureOperationCauses)
            }
        }
        tx(b) { tx ->
            ids.forEach { relations.insert(tx, b, RelationInstance(b, it, "role_assignment", role, identity, 1), fixtureOperationCauses) }
        }
        fun page(after: UUID?) =
            tx(a) { relations.bySource(it, a, "role_assignment", role, after, 2) }.map { it.relationId }

        val first = page(null)
        val second = page(first.last())
        val third = page(second.last())

        assertEquals(listOf(ids[0], ids[1]), first)
        assertEquals(listOf(ids[2], ids[3]), second)
        assertEquals(listOf(ids[4]), third)
        assertTrue(page(third.last()).isEmpty())
        assertEquals(
            listOf(ids[3]),
            tx(a) { relations.bySource(it, a, "role_assignment", role, ids[2], 1) }.map { it.relationId },
        )
    }

    /** @spec SPEC-441 Nr. 4 e) · vorzeichenlose Kennung von bySource */
    @Test
    fun `bySource ordnet die Kennung als vorzeichenlose Bytefolge, auch mit gesetztem höchsten Bit`() {
        val a = tenant()
        val ordered = listOf(UUID(1, 0), UUID(Long.MAX_VALUE, 0), UUID(Long.MIN_VALUE, 0), UUID(-1L, -1L))
        tx(a) { tx ->
            ordered.reversed().forEach {
                relations.insert(tx, a, RelationInstance(a, it, "role_assignment", role, identity, 1), fixtureOperationCauses)
            }
        }
        fun page(after: UUID?) =
            tx(a) { relations.bySource(it, a, "role_assignment", role, after, 2) }.map { it.relationId }

        assertEquals(ordered.take(2), page(null))
        assertEquals(ordered.drop(2), page(ordered[1]))
        assertEquals(listOf(ordered[3]), page(ordered[2]))
    }

    /** @spec SPEC-441 Nr. 4 b) · erwartete Version beim Löschen */
    @Test
    fun `delete entfernt allein bei passender Version`() {
        val a = tenant()
        val own = relation(a)
        tx(a) { relations.insert(it, a, own, fixtureOperationCauses) }

        assertFalse(tx(a) { relations.delete(it, a, "role_assignment", own.relationId, own.version + 1, fixtureOperationCauses) })
        assertEquals(1, tx(a) { relations.byTarget(it, a, "role_assignment", identity, null, 10) }.size)
        assertTrue(tx(a) { relations.delete(it, a, "role_assignment", own.relationId, own.version, fixtureOperationCauses) })
        assertTrue(tx(a) { relations.byTarget(it, a, "role_assignment", identity, null, 10) }.isEmpty())
    }

    /** @spec SPEC-300 Nr. 5 · Fälligkeitsabfrage auf Aufträge des Mandanten */
    @Test
    fun `die Abfrage über den Index der Fälligkeit liefert allein Aufträge des eigenen Mandanten`() {
        val a = tenant()
        val b = tenant()
        val now = Instant.now()
        tx(a) { records.insert(it, a, Provisionierungsauftrag.TABELLE, order(now, "a").satz()) }
        tx(b) { records.insert(it, b, Provisionierungsauftrag.TABELLE, order(now, "b").satz()) }

        val due = tx(a) {
            records.find(
                it,
                a,
                Provisionierungsauftrag.TABELLE,
                RecordQuery(
                    index = Provisionierungsauftrag.FAELLIGKEIT,
                    equals = listOf(TypedValue.Text("PENDING")),
                    to = Bound(RecordValue.DateTime(now), inclusive = true),
                    limit = 10,
                ),
            ).records
        }
        assertEquals(listOf(TypedValue.Text("a")), due.map { it.fields["correlation_id"] })
    }

    /** @spec SPEC-451 Nr. 7 · Zielvorgabe und Verifikation in der Textkodierung */
    @Test
    fun `Sollzustand und Verifikation erhalten freie Zieltexte einschließlich U+0000`() {
        val tenant = tenant()
        val now = Instant.ofEpochMilli(1_234)
        val grant = Zuordnung("realm-role", "reports\u0000reader", "group\u0000id")
        val pending = order(now, "free-target-values").copy(zuordnungen = listOf(grant))
        val verification = Nachweis(now, "connector\u0000object", listOf(grant), "ACTIVE")
        val completed = pending.copy(state = "VERIFIED", nachweis = verification, version = 2L)
        val encoded = pending.satz()
        val changes = completed.satz()
        val key = pending.schluessel
        tx(tenant) { tx -> records.insert(tx, tenant, Provisionierungsauftrag.TABELLE, encoded) }
        tx(tenant) { tx ->
            val loaded = records.get(tx, tenant, Provisionierungsauftrag.TABELLE, key, LockMode.EXCLUSIVE)!!
            assertEquals(TypedValue.Text(pending.desired()), loaded.fields["desired"])
            assertTrue(records.update(tx, tenant, Provisionierungsauftrag.TABELLE, key, loaded,
                Record(completed.veraenderlich())))
        }
        val reread = tx(tenant) { tx -> records.get(tx, tenant, Provisionierungsauftrag.TABELLE, key, LockMode.NONE)!! }
        assertEquals(changes, reread)
        connections().use { connection ->
            connection.prepareStatement(
                "SELECT desired, verification FROM iam_provisioning_order WHERE tenant_id = ? AND order_id = ?",
            ).use { statement ->
                statement.setString(1, tenant.value)
                statement.setString(2, pending.orderId.toString())
                statement.executeQuery().use { rows ->
                    assertTrue(rows.next())
                    listOf("desired", "verification").forEach { column ->
                        assertEquals("text", rows.metaData.getColumnTypeName(rows.findColumn(column)))
                        assertEquals((changes.fields.getValue(column) as TypedValue.Text).value, rows.getString(column))
                        assertTrue(rows.getString(column).contains("\\u0000"))
                    }
                }
            }
        }
    }

    /** Fälliger Auftrag unter derselben Kennung in jedem Mandanten; `correlationId` unterscheidet sie. */
    private fun order(now: Instant, correlationId: String) = Provisionierungsauftrag(
        subjectId = identity,
        desiredVersion = 1,
        correlationId = correlationId,
        zeitpunkt = now,
        causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "speicher"))),
    )
}
