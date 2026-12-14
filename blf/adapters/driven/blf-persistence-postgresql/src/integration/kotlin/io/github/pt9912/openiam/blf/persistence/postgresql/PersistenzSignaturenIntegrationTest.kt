package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Record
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
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Signaturen der Persistenz-Ports auf dem DDL-Fixture `referenzschema` gegen PostgreSQL (LH-FA-02, LH-FA-36):
 * `RecordStore.find` ohne `index` über den Primärschlüssel (SPEC-446 Nr. 3 f)), `RecordStore.update` allein bei
 * passendem Datensatz und im eigenen Mandanten, `TenantRegistry.list` mit und ohne `state` (SPEC-441 Nr. 3 e)) und die
 * Textform des `CauseSet` in `blf_outbox`, `blf_recalculation_job` und den Provisionierungsaufträgen (SPEC-402 Nr. 5).
 * Die Aufträge schreibt der Testtyp [Provisionierungsauftrag].
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PersistenzSignaturenIntegrationTest {
    private lateinit var jdbcUrl: String
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val unitOfWork = PostgresUnitOfWork(connections)
    private val tenants = PostgresTenantRegistry()
    private val records = PostgresRecordStore(
        DdlFixtureQuellen.modulKopien(REFERENZSCHEMA), listOf("blf-catalog", "open-iam-provisioning"),
    )
    private val subject = UUID.randomUUID()

    @BeforeAll
    fun schema(umgebung: PersistenzTestumgebung) {
        jdbcUrl = umgebung.datenbank(REFERENZSCHEMA, mandanten = false)
    }

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    private fun newTenant(): TenantId = TenantId("t-" + UUID.randomUUID().toString().take(8)).also {
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
    }

    /** @spec SPEC-446 Nr. 3 f) · Primärschlüssel als Standardindex */
    @Test
    fun `find ohne index liefert über den Primärschlüssel, nach ihm geordnet und begrenzt`() {
        val a = newTenant()
        val b = newTenant()
        val now = Instant.now()
        val own = (1L..3L).map { order(now, it) }
        tx(a) { tx -> own.reversed().forEach { records.insert(tx, a, Provisionierungsauftrag.TABELLE, it.satz()) } }
        tx(b) { tx -> records.insert(tx, b, Provisionierungsauftrag.TABELLE, order(now, 1).satz()) }
        val ids = own.map { it.orderId.toString() }.sorted()
        fun find(query: RecordQuery) = tx(a) { records.find(it, a, Provisionierungsauftrag.TABELLE, query) }.records
            .map { (it.fields.getValue("order_id") as TypedValue.Text).value }

        assertEquals(ids, find(RecordQuery(limit = 10)))
        assertEquals(ids.take(2), find(RecordQuery(limit = 2)))
        assertEquals(listOf(ids[1]), find(RecordQuery(equals = listOf(TypedValue.Text(ids[1])), limit = 10)))
        assertEquals(
            emptyList<String>(),
            find(RecordQuery(equals = listOf(TypedValue.Text(UUID.randomUUID().toString())), limit = 10)),
        )
    }

    /** @spec SPEC-446 Nr. 3 a) und e) · Compare-and-Set je Mandant */
    @Test
    fun `RecordStore schreibt allein bei passendem Datensatz und im eigenen Mandanten`() {
        val owner = newTenant()
        val other = newTenant()
        val table = "blf_rule_package_sequence"
        connections().use { connection ->
            connection.prepareStatement(
                "INSERT INTO $table (tenant_id, counter_id, last_sequence) VALUES (?, 'rule_package', 1)",
            ).use {
                it.setString(1, owner.value)
                it.executeUpdate()
            }
        }
        val key = listOf(TypedValue.Text("rule_package"))
        val one = Record(mapOf("last_sequence" to TypedValue.Integer(1)))
        val two = Record(mapOf("last_sequence" to TypedValue.Integer(2)))
        val results = tx(owner) { tx ->
            listOf(
                records.update(tx, owner, table, key, expected = two, changes = two),
                records.get(tx, owner, table, key, LockMode.NONE)?.fields?.get("last_sequence"),
            )
        }
        assertEquals(listOf(false, TypedValue.Integer(1)), results)
        val foreign = tx(other) { tx ->
            listOf(
                records.update(tx, other, table, key, expected = one, changes = two),
                records.get(tx, other, table, key, LockMode.NONE),
            )
        }
        assertEquals(listOf(false, null), foreign)
        val stored = connections().use { connection ->
            connection.prepareStatement("SELECT last_sequence FROM $table WHERE tenant_id = ?").use {
                it.setString(1, owner.value)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getLong(1)) } }
            }
        }
        assertEquals(listOf(1L), stored)
    }

    /** @spec SPEC-441 Nr. 3 d) · vollständiger Mandantensatz und Versionsvergleich */
    @Test
    fun `update speichert state, version und jeden Eintrag von locks, eine veraltete version ist false`() {
        val a = newTenant()
        val locked = Tenant(
            a, TenantState.SUSPENDED, 2, Instant.EPOCH,
            listOf(TenantLock(Instant.parse("2030-01-02T03:04:05.123456Z"), Instant.parse("2030-01-03T00:00:00Z")),
                TenantLock(Instant.parse("2030-02-01T00:00:00Z"))),
        )
        fun update(tenant: Tenant, expected: Long) =
            unitOfWork.execute(TransactionScope.Installation) { tenants.update(it, tenant, expected) }
        fun find() = tx(a) { tenants.find(it, a, LockMode.NONE) }

        assertEquals(false, update(locked, 5))
        assertEquals(Tenant(a, TenantState.ACTIVE, 1, Instant.EPOCH), find())
        assertEquals(true, update(locked, 1))
        assertEquals(locked, find())
        assertEquals(false, update(locked, 1))
    }

    /** @spec SPEC-441 Nr. 2 g) · abweichender Geltungsraum ohne Kennung */
    @Test
    fun `ein anderer Mandant im Geltungsraum eines Mandanten ist eine ScopeViolation ohne Kennung`() {
        val a = newTenant()
        val b = newTenant()
        val failure = assertThrows(ScopeViolation::class.java) {
            tx(a) { tenants.find(it, b, LockMode.NONE) }
        }
        assertEquals(false, failure.message.orEmpty().contains(b.value))
        assertThrows(ScopeViolation::class.java) {
            tx(a) {
                records.get(it, b, Provisionierungsauftrag.TABELLE, listOf(TypedValue.Text("x")), LockMode.NONE)
            }
        }
    }

    /** @spec SPEC-441 Nr. 3 f) · Grenze des Geltungsraums des Mandantenspeichers */
    @Test
    fun `list in TENANT eines Mandanten und ein Datensatz eines anderen Mandanten sind eine ScopeViolation`() {
        val a = newTenant()
        val b = newTenant()
        val now = Instant.now()
        val foreign = RecalculationJob(
            b, UUID.randomUUID(), UUID.randomUUID(), "identity", RuleVersion("p", "1"), UUID.randomUUID(), 1, causesOf,
            RecalculationStatus.PENDING, 0, now, 0, null,
        )
        val relation =
            RelationInstance(b, UUID.randomUUID(), "role_assignment", UUID.randomUUID(), UUID.randomUUID(), 1)
        val calls = mapOf<String, (Transaction) -> Unit>(
            "TenantRegistry.list" to { tx -> tenants.list(tx, null) },
            "RecalculationStore.insert" to { tx -> PostgresRecalculationStore().insert(tx, a, foreign) },
            "RelationStore.insert" to { tx -> PostgresRelationStore().insert(tx, a, relation) },
        )
        for ((name, call) in calls) {
            val failure = assertThrows(ScopeViolation::class.java, { tx(a) { call(it) } }, name)
            assertEquals(false, failure.message.orEmpty().contains(b.value), name)
        }
        assertEquals(true, unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, null) }.isNotEmpty())
    }

    /** @spec SPEC-441 Nr. 3 e) · Zustandsfilter und UTF-8-Ordnung der Mandanten */
    @Test
    fun `list liefert ohne state alle Mandanten, auch DELETED, nach der Bytefolge der Kennung`() {
        val suffix = UUID.randomUUID().toString().take(8)
        val states = mapOf(
            "B$suffix" to TenantState.ACTIVE, "a$suffix" to TenantState.DELETED, "_$suffix" to TenantState.SUSPENDED,
        )
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            states.forEach { (id, state) -> tenants.insert(tx, Tenant(TenantId(id), state, 1, Instant.EPOCH)) }
        }
        fun list(state: TenantState?) = unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, state) }
            .filter { it.tenantId.value.endsWith(suffix) }

        assertEquals(listOf("B$suffix", "_$suffix", "a$suffix"), list(null).map { it.tenantId.value })
        assertEquals(listOf("B$suffix"), list(TenantState.ACTIVE).map { it.tenantId.value })
        assertEquals(listOf("a$suffix"), list(TenantState.DELETED).map { it.tenantId.value })
        assertEquals(listOf("_$suffix"), list(TenantState.SUSPENDED).map { it.tenantId.value })
        assertEquals(emptyList<Tenant>(), list(TenantState.DELETION_PENDING))
    }

    /** @spec SPEC-451 Nr. 7 · CauseSet im Provisionierungsauftrag */
    @Test
    fun `der Auftrag gibt sein CauseSet mit Erzeugern und Handelnden unverändert zurück`() {
        val a = newTenant()
        val causes = CauseSet.of(
            setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL),
            setOf(
                ActorRecord("https://idp", "p-1", UUID.randomUUID(), UUID.randomUUID()),
                ActorRecord("system", "x\"y\\z"),
            ),
        )
        val stored = order(Instant.now(), 1).copy(causes = causes)
        tx(a) { records.insert(it, a, Provisionierungsauftrag.TABELLE, stored.satz()) }

        val read = tx(a) { records.get(it, a, Provisionierungsauftrag.TABELLE, stored.schluessel, LockMode.NONE) }
        val text = (checkNotNull(read).fields.getValue("causes") as TypedValue.Text).value
        assertEquals(CauseSetCodec.write(causes), text)
        assertEquals(causes, CauseSetCodec.read(text))
    }

    private val causesOf = CauseSet.of(
        setOf(CauseOrigin.COMMAND, CauseOrigin.APPROVAL),
        setOf(
            ActorRecord("https://idp", "p-1", UUID.randomUUID(), UUID.randomUUID()),
            ActorRecord("system", "x\"y\\z"),
        ),
        unknown = true,
    )

    /**
     * @spec SPEC-441 Nr. 5 · unverändertes CauseSet der Outbox
     * @spec SPEC-402 Nr. 5 · CauseSet-Kodierung
     */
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

    /** @spec SPEC-441 Nr. 6 · CauseSet des Auftrags über find und due */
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

    private fun order(now: Instant, desiredVersion: Long) = Provisionierungsauftrag(
        subjectId = subject,
        desiredVersion = desiredVersion,
        correlationId = "c-$desiredVersion",
        zeitpunkt = now,
        causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "signaturen"))),
    )
}
