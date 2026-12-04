package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * Operationen von `OutboxStore` und `RecalculationStore`, die der Adapter auf den Tabellen des Durchstichs umsetzt,
 * gegen PostgreSQL (LH-FA-03, LH-FA-04, LH-FA-36, SPEC-441 Nr. 5 und Nr. 6): `trace` und `eraseTenant` der Outbox,
 * `list`, `countPending`, `countQuarantined`, `unfinished` und `eraseTenant` der Aufträge. Beide Mandanten führen
 * dieselben Kennungen, sodass allein `tenant_id` sie trennt.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OutboxUndNeuberechnungsspeicherTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val app = Basiskomposition(connections)
    private val outbox = PostgresOutboxStore()
    private val jobs = PostgresRecalculationStore()
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "p-1")))
    private val rules = RuleVersion("p", "1")
    private val otherRules = RuleVersion("p", "2")

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    private fun newTenant(): TenantId = TenantId("t-" + UUID.randomUUID().toString().take(8)).also {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
    }

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    private fun entry(eventId: UUID, at: Instant, digest: String) = OutboxEntry(
        eventId, UUID.randomUUID(), at, "t", "k", emptyMap(), null, ByteArray(1), digest, causes,
    )

    @Test
    fun `trace nennt Kennung, Zeitpunkt, Urheber und Prüfwert der Zeile des Mandanten, ohne sentAt`() {
        val a = newTenant()
        val b = newTenant()
        val shared = UUID.randomUUID()
        val at = Instant.parse("2030-01-02T03:04:05.123456Z")
        tx(a) { outbox.append(it, a, entry(shared, at, "digest-a")) }
        tx(b) { outbox.append(it, b, entry(shared, at.plusSeconds(1), "digest-b")) }

        assertEquals(OutboxTrace(shared, at, causes, null, "digest-a"), tx(a) { outbox.trace(it, a, shared) })
        assertEquals(
            OutboxTrace(shared, at.plusSeconds(1), causes, null, "digest-b"),
            tx(b) { outbox.trace(it, b, shared) },
        )
        assertNull(tx(a) { outbox.trace(it, a, UUID.randomUUID()) })
    }

    @Test
    fun `trace einer Zeile ohne gültiges CauseSet nennt keine causes`() {
        val a = newTenant()
        val eventId = UUID.randomUUID()
        tx(a) { outbox.append(it, a, entry(eventId, Instant.parse("2030-01-02T03:04:05Z"), "digest")) }
        connections().use { connection ->
            connection.prepareStatement("UPDATE blf_outbox SET causes = ? WHERE tenant_id = ? AND event_id = ?").use {
                it.setString(1, "kein CauseSet")
                it.setString(2, a.value)
                it.setObject(3, eventId)
                it.executeUpdate()
            }
        }

        val trace = checkNotNull(tx(a) { outbox.trace(it, a, eventId) })
        assertNull(trace.causes)
        assertEquals("digest", trace.messageDigest)
    }

    @Test
    fun `eraseTenant der Outbox entfernt höchstens limit Zeilen des Mandanten und nennt ihre Zahl`() {
        val a = newTenant()
        val b = newTenant()
        val ids = List(3) { UUID.randomUUID() }
        val inB = UUID.randomUUID()
        val at = Instant.parse("2030-01-02T03:04:05Z")
        tx(a) { tx -> ids.forEach { outbox.append(tx, a, entry(it, at, "a")) } }
        tx(b) { outbox.append(it, b, entry(inB, at, "b")) }

        assertEquals(listOf(2, 1, 0), List(3) { tx(a) { tx -> outbox.eraseTenant(tx, a, 2) } })
        assertEquals(listOf(null, null, null), ids.map { id -> tx(a) { outbox.trace(it, a, id) } })
        assertEquals("b", tx(b) { outbox.trace(it, b, inB) }?.messageDigest)
    }

    @Test
    fun `die nicht umgesetzten Operationen prüfen vor dem Abbruch den Geltungsraum`() {
        val a = newTenant()
        val b = newTenant()
        val calls = mapOf<String, (Transaction, TenantId) -> Unit>(
            "unsent" to { tx, t -> outbox.unsent(tx, t, null, 1) },
            "unhandled" to { tx, t -> outbox.unhandled(tx, t, 1) },
            "markHandled" to { tx, t -> outbox.markHandled(tx, t, UUID.randomUUID(), Instant.EPOCH) },
            "markSent" to { tx, t -> outbox.markSent(tx, t, UUID.randomUUID(), Instant.EPOCH) },
            "purgeSent" to { tx, t -> outbox.purgeSent(tx, t, Instant.EPOCH, 1) },
        ) + unsupportedOfJobs()
        for ((name, call) in calls) {
            assertThrows(UnsupportedOperationException::class.java, { tx(a) { call(it, a) } }, name)
            assertThrows(ScopeViolation::class.java, { tx(a) { call(it, b) } }, name)
        }
    }

    /** Jede Operation des Neuberechnungsspeichers, die der Adapter nicht umsetzt. */
    private fun unsupportedOfJobs(): Map<String, (Transaction, TenantId) -> Unit> {
        val any = UUID.randomUUID()
        val activation = { t: TenantId -> ActivationJob(t, "p", 1, "identity", causes, null, false, 1) }
        val cause = { t: TenantId -> OpenInputCause(t, any, any, "x", null, null, any, 1, null, causes, null) }
        val block = { t: TenantId -> RecalculationBlock(t, any, "x", null, emptyList(), causes, Instant.EPOCH, 1) }
        return mapOf(
            "completeJob" to { tx, t -> jobs.completeJob(tx, t, any) },
            "insertActivation" to { tx, t -> jobs.insertActivation(tx, t, activation(t)) },
            "openActivations" to { tx, t -> jobs.openActivations(tx, t) },
            "updateActivation" to { tx, t -> jobs.updateActivation(tx, t, activation(t), 1) },
            "addOpenCause" to { tx, t -> jobs.addOpenCause(tx, t, cause(t)) },
            "openCauses" to { tx, t -> jobs.openCauses(tx, t, listOf(any)) },
            "removeOpenCauses" to { tx, t -> jobs.removeOpenCauses(tx, t, any) },
            "attachJobs" to { tx, t -> jobs.attachJobs(tx, t, any, listOf(any)) },
            "unattachedCauses" to { tx, t -> jobs.unattachedCauses(tx, t, null, 1) },
            "findBlock" to { tx, t -> jobs.findBlock(tx, t, any, "x") },
            "blocksOf" to { tx, t -> jobs.blocksOf(tx, t, any) },
            "putBlock" to { tx, t -> jobs.putBlock(tx, t, block(t), null) },
            "removeBlock" to { tx, t -> jobs.removeBlock(tx, t, any, "x", 1) },
            "blocks" to { tx, t -> jobs.blocks(tx, t, null, 1) },
        )
    }

    @Test
    fun `update und insert eines Auftrags eines anderen Mandanten sind eine ScopeViolation ohne Kennung`() {
        val a = newTenant()
        val b = newTenant()
        val foreign = job(b, UUID.randomUUID(), RecalculationStatus.PENDING, UUID.randomUUID())
        val own = job(a, foreign.jobId, RecalculationStatus.PENDING, foreign.objectId)
        tx(a) { jobs.insert(it, a, own) }
        for ((name, call) in mapOf<String, (Transaction) -> Unit>(
            "insert" to { tx -> jobs.insert(tx, a, foreign) },
            "update" to { tx -> jobs.update(tx, a, foreign, 0) },
        )) {
            val failure = assertThrows(ScopeViolation::class.java, { tx(a) { call(it) } }, name)
            assertEquals(false, failure.message.orEmpty().contains(b.value), name)
        }
        assertEquals(listOf(own), tx(a) { jobs.list(it, a, null, null, null, 10) })
        assertEquals(emptyList<RecalculationJob>(), tx(b) { jobs.list(it, b, null, null, null, 10) })
    }

    private fun job(
        tenant: TenantId,
        id: UUID,
        status: RecalculationStatus,
        objectId: UUID,
        ruleVersion: RuleVersion = rules,
    ) = RecalculationJob(
        tenant, id, objectId, "identity", ruleVersion, UUID.randomUUID(), 1, causes, status, 0,
        Instant.parse("2030-01-01T00:00:00Z"), 0, null,
    )

    /** Kennung mit gesetztem höchsten Bit: vorzeichenlos die größte, nach `UUID.compareTo` die kleinste. */
    private fun high(low: Long) = UUID(Long.MIN_VALUE, low)

    @Test
    fun `list ordnet nach der vorzeichenlosen jobId, filtert nach status und objectId und blättert mit after`() {
        val a = newTenant()
        val b = newTenant()
        val o1 = UUID.randomUUID()
        val o2 = UUID.randomUUID()
        val pending = job(a, UUID(0, 1), RecalculationStatus.PENDING, o1)
        val quarantined = job(a, UUID(0, 3), RecalculationStatus.QUARANTINED, o2)
        val discarded = job(a, UUID(0, 5), RecalculationStatus.DISCARDED, o1)
        val last = job(a, high(2), RecalculationStatus.QUARANTINED, o1)
        val inB = job(b, UUID(0, 1), RecalculationStatus.QUARANTINED, o1)
        tx(a) { tx -> listOf(last, discarded, pending, quarantined).forEach { jobs.insert(tx, a, it) } }
        tx(b) { jobs.insert(it, b, inB) }
        val all = listOf(pending, quarantined, discarded, last)

        fun list(status: RecalculationStatus? = null, objectId: UUID? = null, after: UUID? = null, limit: Int = 10) =
            tx(a) { jobs.list(it, a, status, objectId, after, limit) }
        assertEquals(all, list())
        assertEquals(all.take(2), list(limit = 2))
        assertEquals(all.drop(2), list(after = quarantined.jobId))
        assertEquals(emptyList<RecalculationJob>(), list(after = last.jobId))
        assertEquals(listOf(quarantined, last), list(status = RecalculationStatus.QUARANTINED))
        assertEquals(listOf(pending, discarded, last), list(objectId = o1))
        assertEquals(listOf(last), list(RecalculationStatus.QUARANTINED, o1))
        assertEquals(listOf(discarded), list(RecalculationStatus.DISCARDED))
        assertEquals(listOf(inB), tx(b) { jobs.list(it, b, null, null, null, 10) })
    }

    @Test
    fun `countPending, countQuarantined und unfinished zählen je Mandant und Stand der Regeln`() {
        val a = newTenant()
        val b = newTenant()
        val o1 = UUID.randomUUID()
        val o2 = UUID.randomUUID()
        val aJobs = listOf(
            job(a, UUID.randomUUID(), RecalculationStatus.PENDING, o1),
            job(a, UUID.randomUUID(), RecalculationStatus.PENDING, o1, otherRules),
            job(a, UUID.randomUUID(), RecalculationStatus.PENDING, o2, otherRules),
            job(a, UUID.randomUUID(), RecalculationStatus.QUARANTINED, o1),
            job(a, UUID.randomUUID(), RecalculationStatus.COMPLETED, o2),
            job(a, UUID.randomUUID(), RecalculationStatus.IN_PROGRESS, o1),
        )
        tx(a) { tx -> aJobs.forEach { jobs.insert(tx, a, it) } }
        tx(b) { jobs.insert(it, b, job(b, UUID.randomUUID(), RecalculationStatus.QUARANTINED, o1)) }

        assertEquals(mapOf(rules to 1L, otherRules to 2L), tx(a) { jobs.countPending(it, a) })
        assertEquals(mapOf(rules to 1L), tx(a) { jobs.countQuarantined(it, a) })
        assertEquals(emptyMap<RuleVersion, Long>(), tx(b) { jobs.countPending(it, b) })
        assertEquals(mapOf(rules to 1L), tx(b) { jobs.countQuarantined(it, b) })
        assertEquals(
            setOf(aJobs[0], aJobs[1], aJobs[3], aJobs[5]),
            tx(a) { jobs.unfinished(it, a, listOf(o1)) }.toSet(),
        )
        assertEquals(setOf(aJobs[2]), tx(a) { jobs.unfinished(it, a, listOf(o2)) }.toSet())
        assertEquals(emptyList<RecalculationJob>(), tx(a) { jobs.unfinished(it, a, emptyList()) })
    }

    @Test
    fun `eraseTenant der Aufträge entfernt höchstens limit Aufträge des Mandanten und nennt ihre Zahl`() {
        val a = newTenant()
        val b = newTenant()
        val o = UUID.randomUUID()
        tx(a) { tx -> repeat(3) { jobs.insert(tx, a, job(a, UUID.randomUUID(), RecalculationStatus.PENDING, o)) } }
        val inB = job(b, UUID.randomUUID(), RecalculationStatus.PENDING, o)
        tx(b) { jobs.insert(it, b, inB) }

        assertEquals(listOf(2, 1, 0), List(3) { tx(a) { tx -> jobs.eraseTenant(tx, a, 2) } })
        assertEquals(emptyList<RecalculationJob>(), tx(a) { jobs.list(it, a, null, null, null, 10) })
        assertEquals(listOf(inB), tx(b) { jobs.list(it, b, null, null, null, 10) })
    }
}
