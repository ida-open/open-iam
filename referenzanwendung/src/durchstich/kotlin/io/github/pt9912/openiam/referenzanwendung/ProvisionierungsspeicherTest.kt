package io.github.pt9912.openiam.referenzanwendung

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
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.OrderState
import io.github.pt9912.openiam.iam.provisioning.ProvisioningOrder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import io.github.pt9912.openiam.iam.provisioning.Verification
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Speicheroperationen der Provisionierung gegen PostgreSQL (LH-FA-36, SPEC-300 Nr. 5, SPEC-446 Nr. 3 e)): Mandantenfilter
 * von `RelationStore.byTarget` und der Index-Abfrage von `RecordStore`, Versionsbedingung von `RelationStore.delete`.
 * Beide Mandanten führen dieselben Kennungen, sodass allein `tenant_id` sie trennt.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProvisionierungsspeicherTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val app = Basiskomposition(connections)
    private val records = PostgresRecordStore()
    private val relations = PostgresRelationStore()
    private val identity = UUID.randomUUID()
    private val role = UUID.randomUUID()

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    /** Mandant mit Identität und Rolle unter den Kennungen dieses Tests. */
    private fun tenant(): TenantId {
        val tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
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

    private fun relation(tenant: TenantId) = RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1)

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    @Test
    fun `byTarget liefert allein die Relationen des eigenen Mandanten`() {
        val a = tenant()
        val b = tenant()
        val own = relation(a)
        tx(a) { relations.insert(it, a, own) }
        tx(b) { relations.insert(it, b, relation(b)) }

        assertEquals(listOf(own), tx(a) { relations.byTarget(it, a, "role_assignment", identity, null, 10) })
    }

    @Test
    fun `bySource liefert allein die Relationen der Quelle im eigenen Mandanten`() {
        val a = tenant()
        val b = tenant()
        val own = RelationInstance(a, UUID.randomUUID(), "role_assignment", role, identity, 1)
        tx(a) { relations.insert(it, a, own) }
        tx(b) { relations.insert(it, b, relation(b)) }

        assertEquals(listOf(own), tx(a) { relations.bySource(it, a, "role_assignment", role, null, 10) })
        assertTrue(tx(a) { relations.bySource(it, a, "role_assignment", identity, null, 10) }.isEmpty())
    }

    @Test
    fun `bySource blättert mit after aufsteigend nach relationId, ohne den Cursor und ohne Wiederholung`() {
        val a = tenant()
        val b = tenant()
        val ids = List(5) { UUID(0, it + 1L) }
        tx(a) { tx -> ids.reversed().forEach { relations.insert(tx, a, RelationInstance(a, it, "role_assignment", role, identity, 1)) } }
        tx(b) { tx -> ids.forEach { relations.insert(tx, b, RelationInstance(b, it, "role_assignment", role, identity, 1)) } }
        fun page(after: UUID?) = tx(a) { relations.bySource(it, a, "role_assignment", role, after, 2) }.map { it.relationId }

        val first = page(null)
        val second = page(first.last())
        val third = page(second.last())

        assertEquals(listOf(ids[0], ids[1]), first)
        assertEquals(listOf(ids[2], ids[3]), second)
        assertEquals(listOf(ids[4]), third)
        assertTrue(page(third.last()).isEmpty())
        assertEquals(listOf(ids[3]), tx(a) { relations.bySource(it, a, "role_assignment", role, ids[2], 1) }.map { it.relationId })
    }

    @Test
    fun `bySource ordnet die Kennung als vorzeichenlose Bytefolge, auch mit gesetztem höchsten Bit`() {
        val a = tenant()
        val ordered = listOf(UUID(1, 0), UUID(Long.MAX_VALUE, 0), UUID(Long.MIN_VALUE, 0), UUID(-1L, -1L))
        tx(a) { tx -> ordered.reversed().forEach { relations.insert(tx, a, RelationInstance(a, it, "role_assignment", role, identity, 1)) } }
        fun page(after: UUID?) = tx(a) { relations.bySource(it, a, "role_assignment", role, after, 2) }.map { it.relationId }

        assertEquals(ordered.take(2), page(null))
        assertEquals(ordered.drop(2), page(ordered[1]))
        assertEquals(listOf(ordered[3]), page(ordered[2]))
    }

    @Test
    fun `delete entfernt allein bei passender Version`() {
        val a = tenant()
        val own = relation(a)
        tx(a) { relations.insert(it, a, own) }

        assertFalse(tx(a) { relations.delete(it, a, "role_assignment", own.relationId, own.version + 1) })
        assertEquals(1, tx(a) { relations.byTarget(it, a, "role_assignment", identity, null, 10) }.size)
        assertTrue(tx(a) { relations.delete(it, a, "role_assignment", own.relationId, own.version) })
        assertTrue(tx(a) { relations.byTarget(it, a, "role_assignment", identity, null, 10) }.isEmpty())
    }

    @Test
    fun `die Abfrage über den Index der Fälligkeit liefert allein Aufträge des eigenen Mandanten`() {
        val a = tenant()
        val b = tenant()
        val now = Instant.now()
        tx(a) { records.insert(it, a, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order(a, now, "a"))) }
        tx(b) { records.insert(it, b, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order(b, now, "b"))) }

        val due = tx(a) {
            records.find(
                it,
                a,
                ProvisioningRecords.ORDER_TABLE,
                RecordQuery(
                    index = ProvisioningRecords.DUE_INDEX,
                    equals = listOf(TypedValue.Text(OrderState.PENDING.name)),
                    to = Bound(RecordValue.DateTime(now), inclusive = true),
                    limit = 10,
                ),
            ).records
        }
        assertEquals(listOf(TypedValue.Text("a")), due.map { it.fields["correlation_id"] })
    }

    @Test
    fun `Sollzustand und Verifikation erhalten freie Zieltexte einschließlich U+0000`() {
        val tenant = tenant()
        val now = Instant.ofEpochMilli(1_234)
        val grant = TargetGrant("realm-role", "reports\u0000reader", "group\u0000id")
        val initial = order(tenant, now, "free-target-values")
        val pending = initial.copy(desired = initial.desired.copy(assignments = listOf(grant)))
        val verification = Verification(now, "connector\u0000object", listOf(grant), TargetObjectState.ACTIVE)
        val completed = pending.copy(state = OrderState.VERIFIED, verification = verification, version = 2L)
        val encoded = ProvisioningRecords.record(pending)
        val changes = ProvisioningRecords.record(completed)
        val key = ProvisioningRecords.orderKey(pending.orderId)
        tx(tenant) { tx -> records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, encoded) }
        tx(tenant) { tx ->
            val loaded = records.get(tx, tenant, ProvisioningRecords.ORDER_TABLE, key, LockMode.EXCLUSIVE)!!
            assertEquals(pending.desired, ProvisioningRecords.order(tenant, loaded).desired)
            assertTrue(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, key, loaded,
                Record(ProvisioningRecords.mutable(completed))))
        }
        val reread = tx(tenant) { tx -> records.get(tx, tenant, ProvisioningRecords.ORDER_TABLE, key, LockMode.NONE)!! }
        assertEquals(completed, ProvisioningRecords.order(tenant, reread))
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
    private fun order(tenant: TenantId, now: Instant, correlationId: String): ProvisioningOrder {
        val commandId = ProvisioningOrder.commandId("ziel", identity, 1)
        return ProvisioningOrder(
            tenantId = tenant,
            orderId = ProvisioningOrder.orderId(commandId),
            commandId = commandId,
            targetId = "ziel",
            bindingId = "ziel",
            subjectTypeId = "identity",
            subjectId = identity,
            subjectPersonIds = emptyList(),
            desiredVersion = 1,
            mappingVersion = 1,
            desired = TargetObject(identity, "user", TypedValue.Text("ada"), state = TargetObjectState.ACTIVE, assignments = emptyList()),
            causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "speicher"))),
            state = OrderState.PENDING,
            attempts = 0,
            readRetries = 0,
            nextRunAt = now,
            leaseVersion = 0,
            leaseUntil = null,
            outcomeUnknown = false,
            visibleUntil = null,
            externalId = null,
            lastErrorCode = null,
            lastReasonCode = null,
            verification = null,
            correlationId = correlationId,
            createdAt = now,
            version = 1,
        )
    }
}
