package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.OrderState
import io.github.pt9912.openiam.iam.provisioning.ProvisioningOrder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Signaturen der Persistenz-Ports gegen PostgreSQL (LH-FA-02, LH-FA-36): `RecordStore.find` ohne `index` über den
 * Primärschlüssel (SPEC-446 Nr. 3 f)), `TenantRegistry.list` mit und ohne `state` (SPEC-441 Nr. 3 e)) und die Textform
 * des `CauseSet` in `blf_outbox`, `blf_recalculation_job` und den Provisionierungsaufträgen (SPEC-402 Nr. 5);
 * `origin_causes` schreibt allein `AssignmentGate`, einen Leser gibt es nicht.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PersistenzSignaturenTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val app = Basiskomposition(connections)
    private val records = PostgresRecordStore()
    private val subject = UUID.randomUUID()

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    private fun newTenant(): TenantId = TenantId("t-" + UUID.randomUUID().toString().take(8)).also {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
    }

    @Test
    fun `find ohne index liefert über den Primärschlüssel, nach ihm geordnet und begrenzt`() {
        val a = newTenant()
        val b = newTenant()
        val now = Instant.now()
        val own = (1L..3L).map { order(a, now, it) }
        tx(a) { tx -> own.reversed().forEach { records.insert(tx, a, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(it)) } }
        tx(b) { tx -> records.insert(tx, b, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order(b, now, 1))) }
        val ids = own.map { it.orderId.toString() }.sorted()
        fun find(query: RecordQuery) = tx(a) { records.find(it, a, ProvisioningRecords.ORDER_TABLE, query) }.records
            .map { (it.fields.getValue("order_id") as TypedValue.Text).value }

        assertEquals(ids, find(RecordQuery(limit = 10)))
        assertEquals(ids.take(2), find(RecordQuery(limit = 2)))
        assertEquals(listOf(ids[1]), find(RecordQuery(equals = listOf(TypedValue.Text(ids[1])), limit = 10)))
        assertEquals(emptyList<String>(), find(RecordQuery(equals = listOf(TypedValue.Text(UUID.randomUUID().toString())), limit = 10)))
    }

    @Test
    fun `update speichert state, version und jeden Eintrag von locks, eine veraltete version ist false`() {
        val a = newTenant()
        val locked = Tenant(
            a, TenantState.SUSPENDED, 2, Instant.EPOCH,
            listOf(TenantLock(Instant.parse("2030-01-02T03:04:05.123456Z"), Instant.parse("2030-01-03T00:00:00Z")),
                TenantLock(Instant.parse("2030-02-01T00:00:00Z"))),
        )
        fun update(tenant: Tenant, expected: Long) =
            app.unitOfWork.execute(TransactionScope.Installation) { app.tenants.update(it, tenant, expected) }
        fun find() = tx(a) { app.tenants.find(it, a, LockMode.NONE) }

        assertEquals(false, update(locked, 5))
        assertEquals(Tenant(a, TenantState.ACTIVE, 1, Instant.EPOCH), find())
        assertEquals(true, update(locked, 1))
        assertEquals(locked, find())
        assertEquals(false, update(locked, 1))
    }

    @Test
    fun `ein anderer Mandant im Geltungsraum eines Mandanten ist eine ScopeViolation ohne Kennung`() {
        val a = newTenant()
        val b = newTenant()
        val failure = assertThrows(ScopeViolation::class.java) {
            tx(a) { app.tenants.find(it, b, LockMode.NONE) }
        }
        assertEquals(false, failure.message.orEmpty().contains(b.value))
        assertThrows(ScopeViolation::class.java) { tx(a) { records.get(it, b, ProvisioningRecords.ORDER_TABLE, listOf(TypedValue.Text("x")), LockMode.NONE) } }
    }

    @Test
    fun `list in TENANT eines Mandanten und ein Datensatz eines anderen Mandanten sind eine ScopeViolation`() {
        val a = newTenant()
        val b = newTenant()
        val now = Instant.now()
        val foreign = RecalculationJob(
            b, UUID.randomUUID(), UUID.randomUUID(), "identity", RuleVersion("p", "1"), UUID.randomUUID(), 1, causesOf,
            RecalculationStatus.PENDING, 0, now, 0, null,
        )
        val relation = RelationInstance(b, UUID.randomUUID(), "role_assignment", UUID.randomUUID(), UUID.randomUUID(), 1)
        val calls = mapOf<String, (Transaction) -> Unit>(
            "TenantRegistry.list" to { tx -> app.tenants.list(tx, null) },
            "RecalculationStore.insert" to { tx -> PostgresRecalculationStore().insert(tx, a, foreign) },
            "RelationStore.insert" to { tx -> app.relations.insert(tx, a, relation) },
        )
        for ((name, call) in calls) {
            val failure = assertThrows(ScopeViolation::class.java, { tx(a) { call(it) } }, name)
            assertEquals(false, failure.message.orEmpty().contains(b.value), name)
        }
        assertEquals(true, app.unitOfWork.execute(TransactionScope.Installation) { app.tenants.list(it, null) }.isNotEmpty())
    }

    @Test
    fun `list liefert ohne state alle Mandanten, auch DELETED, nach der Bytefolge der Kennung`() {
        val suffix = UUID.randomUUID().toString().take(8)
        val states = mapOf("B$suffix" to TenantState.ACTIVE, "a$suffix" to TenantState.DELETED, "_$suffix" to TenantState.SUSPENDED)
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            states.forEach { (id, state) -> app.tenants.insert(tx, Tenant(TenantId(id), state, 1, Instant.EPOCH)) }
        }
        fun list(state: TenantState?) = app.unitOfWork.execute(TransactionScope.Installation) { app.tenants.list(it, state) }
            .filter { it.tenantId.value.endsWith(suffix) }

        assertEquals(listOf("B$suffix", "_$suffix", "a$suffix"), list(null).map { it.tenantId.value })
        assertEquals(listOf("B$suffix"), list(TenantState.ACTIVE).map { it.tenantId.value })
        assertEquals(listOf("a$suffix"), list(TenantState.DELETED).map { it.tenantId.value })
        assertEquals(listOf("_$suffix"), list(TenantState.SUSPENDED).map { it.tenantId.value })
        assertEquals(emptyList<Tenant>(), list(TenantState.DELETION_PENDING))
    }

    @Test
    fun `der Auftrag gibt sein CauseSet mit Erzeugern und Handelnden unverändert zurück`() {
        val a = newTenant()
        val causes = CauseSet.of(
            setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL),
            setOf(ActorRecord("https://idp", "p-1", UUID.randomUUID(), UUID.randomUUID()), ActorRecord("system", "x\"y\\z")),
        )
        val stored = order(a, Instant.now(), 1).copy(causes = causes)
        tx(a) { records.insert(it, a, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(stored)) }

        val read = tx(a) {
            records.get(it, a, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(stored.orderId), LockMode.NONE)
        }
        assertEquals(causes, ProvisioningRecords.order(a, checkNotNull(read)).causes)
        assertEquals(causes, CauseSetCodec.read(CauseSetCodec.write(causes)))
    }

    private val causesOf = CauseSet.of(
        setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL),
        setOf(
            ActorRecord("https://idp", "p-1", UUID.randomUUID(), UUID.randomUUID()),
            ActorRecord("system", "x\"y\\z"),
        ),
        unknown = true,
    )

    @Test
    fun `die Outbox schreibt das CauseSet in der Textform des Codecs`() {
        val a = newTenant()
        val eventId = UUID.randomUUID()
        tx(a) {
            val entry = OutboxEntry(
                eventId, UUID.randomUUID(), Instant.now(), "t", "k", emptyMap(), null, ByteArray(0), "d", causesOf,
            )
            PostgresOutboxStore().append(it, a, entry)
        }

        val text = connections().use { connection ->
            connection.prepareStatement("SELECT causes FROM blf_outbox WHERE tenant_id = ? AND event_id = ?").use {
                it.setString(1, a.value)
                it.setObject(2, eventId)
                it.executeQuery().use { rows -> rows.next(); rows.getString(1) }
            }
        }
        assertEquals(CauseSetCodec.write(causesOf), text)
        assertEquals(causesOf, CauseSetCodec.read(text))
    }

    @Test
    fun `der Neuberechnungsauftrag gibt sein CauseSet über find und due unverändert zurück`() {
        val a = newTenant()
        val store = PostgresRecalculationStore()
        val now = Instant.now()
        val job = RecalculationJob(
            a, UUID.randomUUID(), UUID.randomUUID(), "identity", RuleVersion("p", "1"), UUID.randomUUID(), 1, causesOf,
            RecalculationStatus.PENDING, 0, now.minusSeconds(1), 0, null,
        )
        tx(a) { store.insert(it, a, job) }

        val found = tx(a) { store.find(it, a, job.jobId, forUpdate = false) }
        assertEquals(causesOf, checkNotNull(found).causes)
        assertEquals(listOf(causesOf), tx(a) { store.due(it, a, now, 10) }.map { it.causes })
    }

    private fun order(tenant: TenantId, now: Instant, desiredVersion: Long): ProvisioningOrder {
        val commandId = ProvisioningOrder.commandId("ziel", subject, desiredVersion)
        return ProvisioningOrder(
            tenantId = tenant,
            orderId = ProvisioningOrder.orderId(commandId),
            commandId = commandId,
            targetId = "ziel",
            bindingId = "ziel",
            subjectTypeId = "identity",
            subjectId = subject,
            subjectPersonIds = emptyList(),
            desiredVersion = desiredVersion,
            mappingVersion = 1,
            desired = TargetObject(subject, "user", TypedValue.Text("ada"), state = TargetObjectState.ACTIVE, assignments = emptyList()),
            causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "signaturen"))),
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
            correlationId = "c-$desiredVersion",
            createdAt = now,
            version = 1,
        )
    }
}
