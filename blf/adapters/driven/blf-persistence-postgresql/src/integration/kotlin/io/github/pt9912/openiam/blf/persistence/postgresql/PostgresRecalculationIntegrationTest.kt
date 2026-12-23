package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import io.github.pt9912.openiam.blf.testing.ContractTenants
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import java.sql.DriverManager
import java.time.Instant
import java.util.Properties
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/** Neuberechnungsspeicher auf dem DDL-Fixture `grundschema`: Ursachen, Sperren, Seitenanker und Vermerke. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresRecalculationIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val a = ContractTenants.A
    private val b = ContractTenants.B
    private val now = Instant.parse("2030-06-01T12:00:00.123456Z")
    private val store = PostgresRecalculationStore()
    private val escaped = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "a\u0000b\nq")))
    private val ordinary = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** @spec SPEC-441 Nr. 6 · getrennte Aufträge je Ursache und geschützte Einfügung */
    @Test
    fun `UUID und gleichlautende Paketkennung trennen Identität und deduplizieren gleichzeitige Einfügungen`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val uuid = id(151)
        val packageId = uuid.toString()
        val change = job(51, ordinary).copy(ruleVersion = RuleVersion(packageId, "1"))
        val activation = activationJob(52, packageId)
        insertConcurrently(db, change, change.copy(jobId = id(57)))
        insertConcurrently(db, activation, activation.copy(jobId = id(53)))
        db.inTenant(a) { store.insert(it, a, activation.copy(jobId = id(54))) }
        val saved = db.inTenant(a) { store.due(it, a, now, 10) }
        assertEquals(setOf(RecalculationCause.Change(uuid), RecalculationCause.Activation(packageId)),
            saved.map { it.cause }.toSet())
        assertEquals(2, saved.size)
        val conflict = assertThrows(TransactionFailed::class.java) {
            db.inTenant(a) { store.insert(it, a, change.copy(causeVersion = 4)) }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
        val occupiedId = assertThrows(TransactionFailed::class.java) {
            db.inTenant(a) { store.insert(it, a, activation.copy(jobId = change.jobId)) }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, occupiedId.kind)
        val changedVersion = activation.copy(jobId = id(55), causeVersion = 4)
        val otherStand = activation.copy(jobId = id(56), ruleVersion = RuleVersion(packageId, "2"))
        db.inTenant(a) {
            store.insert(it, a, changedVersion)
            store.insert(it, a, otherStand)
        }
        assertEquals(4, db.inTenant(a) { store.due(it, a, now, 10) }.size)
        db.inTenant(b) { store.insert(it, b, activation.copy(tenantId = b)) }
        assertEquals(listOf(activation.copy(tenantId = b)), db.inTenant(b) { store.due(it, b, now, 10) })
    }

    /** @spec SPEC-441 Nr. 6 · typisierte Auftragsursache */
    @Test
    fun `Store weist gespeicherte Aufträge mit beiden oder ohne Ursache ab`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val old = job(51, ordinary)
        db.inTenant(a) { store.insert(it, a, old) }
        val row = "WHERE tenant_id = '${a.value}' AND job_id = '${old.jobId}'"
        db.ddl("UPDATE blf_recalculation_job SET activation_cause_package_id = 'p' $row")
        assertThrows(IllegalStateException::class.java) { db.inTenant(a) { store.find(it, a, old.jobId, false) } }
        db.ddl("UPDATE blf_recalculation_job SET activation_cause_package_id = NULL, cause_id = NULL $row")
        assertThrows(IllegalStateException::class.java) { db.inTenant(a) { store.find(it, a, old.jobId, false) } }
    }

    /** @spec SPEC-441 Nr. 6 · CauseSet bleibt lesbar und nach Aktualisierung erhalten */
    @Test
    fun `alte JSONB Ursachen bleiben am nativen Typ und nach Umstellung auf Text lesbar`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val old = CauseSet.of(
            setOf(CauseOrigin.COMMAND),
            setOf(ActorRecord("https://idp", "old\\n\n\t\"p\"")),
        )
        val oldJob = job(52, old)
        db.ddl("ALTER TABLE blf_recalculation_job ALTER COLUMN causes TYPE jsonb USING causes::jsonb")
        db.inTenant(a) { store.insert(it, a, oldJob) }
        assertEquals(oldJob, db.inTenant(a) { store.find(it, a, oldJob.jobId, false) })
        db.ddl("ALTER TABLE blf_recalculation_job ALTER COLUMN causes TYPE text USING causes::text")
        assertEquals(oldJob, db.inTenant(a) { store.find(it, a, oldJob.jobId, false) })
        db.inTenant(a) { assertTrue(store.update(it, a, oldJob.copy(causes = escaped, leaseVersion = 2), 1)) }
        assertEquals(escaped, db.inTenant(a) { store.find(it, a, oldJob.jobId, false)?.causes })
    }

    /** @spec SPEC-441 Nr. 6 a) · konkurrierende Abschlüsse auf derselben Urheberzeile */
    @Test
    fun `konkurrierende Abschlüsse auf derselben Urheberzeile lassen keinen Auftrag wieder erscheinen`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val first = id(1)
        val second = id(2)
        val input = cause(jobs = listOf(first, second))
        db.inTenant(a) { store.addOpenCause(it, a, input) }
        val holding = CountDownLatch(1)
        val finish = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val owner = threads.submit {
                db.connectionAs("recalc-owner").execute(TransactionScope.Tenant(a)) { tx ->
                    store.completeJob(tx, a, first)
                    holding.countDown()
                    check(finish.await(10, TimeUnit.SECONDS)) { "Der Controller gab den Abschluss nicht frei" }
                }
            }
            val waiting = try {
                assertTrue(holding.await(5, TimeUnit.SECONDS))
                threads.submit {
                    db.connectionAs("recalc-waiter").execute(TransactionScope.Tenant(a)) { tx ->
                        store.completeJob(tx, a, second)
                    }
                }.also(db::awaitLock)
            } finally {
                finish.countDown()
            }
            owner.get(5, TimeUnit.SECONDS)
            waiting.get(5, TimeUnit.SECONDS)
        }
        assertEquals(emptyList<OpenInputCause>(), db.inTenant(a) { store.openCauses(it, a, listOf(input.objectId)) })
    }

    /** @spec SPEC-441 Nr. 2 g) (3) und Nr. 6 e) · Mandant und Ordnung der Seitenanker */
    @Test
    fun `Seitenanker gehören in beiden Transaktionsgeltungsräumen zum angefragten Mandanten`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val first = cause(null)
        val second = first.copy(targetId = id(6))
        val firstBlock = RecalculationBlock(a, first.objectId, "name", null, emptyList(), escaped, emptyList(), now, 1)
        val secondBlock = firstBlock.copy(attributeId = "surname")
        db.inTenant(a) { tx ->
            store.addOpenCause(tx, a, second)
            store.addOpenCause(tx, a, first)
            assertTrue(store.putBlock(tx, a, secondBlock, null))
            assertTrue(store.putBlock(tx, a, firstBlock, null))
        }
        for (scope in listOf(TransactionScope.Tenant(a), TransactionScope.Installation)) {
            db.unit.execute(scope) { tx ->
                assertEquals(listOf(second), store.unattachedCauses(tx, a, first.copy(causeVersion = 12), 1))
                assertEquals(listOf(secondBlock), store.blocks(tx, a, firstBlock.copy(version = 12), 1))
                assertThrows(ScopeViolation::class.java) {
                    store.unattachedCauses(tx, a, first.copy(tenantId = b), 1)
                }
                assertThrows(ScopeViolation::class.java) {
                    store.blocks(tx, a, firstBlock.copy(tenantId = b), 1)
                }
            }
        }
    }

    /** @spec SPEC-441 Nr. 6 d) · Vermerk bewahrt den typisierten Ausgangswert */
    @Test
    fun `ein Vermerk speichert die Pseudonymform unterscheidbar von gleichlautendem Text`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val form = "D1.contract-key.c2VhbGVk"
        val block = RecalculationBlock(a, id(71), "name", PseudonymizedValue(form), emptyList(), escaped, emptyList(), now, 1)
        val text = block.copy(baseline = TypedValue.Text(form), version = 2)
        db.inTenant(a) { assertTrue(store.putBlock(it, a, block, null)) }
        assertEquals(block, db.inTenant(a) { store.findBlock(it, a, block.objectId, block.attributeId) })
        db.inTenant(a) { assertTrue(store.putBlock(it, a, text, block.version)) }
        assertEquals(text, db.inTenant(a) { store.findBlock(it, a, block.objectId, block.attributeId) })
        assertThrows(IllegalArgumentException::class.java) {
            db.inTenant(a) { store.putBlock(it, a, text.copy(baseline = UndeterminedValue, version = 3), text.version) }
        }
        assertEquals(text, db.inTenant(a) { store.findBlock(it, a, block.objectId, block.attributeId) })
    }

    private fun insertConcurrently(db: Database, first: RecalculationJob, second: RecalculationJob) {
        val entered = CountDownLatch(1)
        val finish = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val owner = threads.submit {
                db.connectionAs("recalc-owner").execute(TransactionScope.Tenant(a)) { tx ->
                    store.insert(tx, a, first)
                    entered.countDown()
                    check(finish.await(10, TimeUnit.SECONDS)) { "Der Controller gab die Einfügung nicht frei" }
                }
            }
            val waiting = try {
                assertTrue(entered.await(5, TimeUnit.SECONDS))
                threads.submit {
                    db.connectionAs("recalc-waiter").execute(TransactionScope.Tenant(a)) { tx ->
                        store.insert(tx, a, second)
                    }
                }.also(db::awaitLock)
            } finally {
                finish.countDown()
            }
            owner.get(5, TimeUnit.SECONDS)
            waiting.get(5, TimeUnit.SECONDS)
        }
    }

    private fun activationJob(number: Long, packageId: String) = job(number, ordinary).copy(
        ruleVersion = RuleVersion(packageId, "1"), cause = RecalculationCause.Activation(packageId),
    )

    private fun cause(jobs: List<UUID>?) = OpenInputCause(
        a, id(3), id(4), null, "assignment", id(5), id(6), 7, null, escaped, jobs,
    )

    private fun job(number: Long, causes: CauseSet) = RecalculationJob(
        a, id(number), id(101), "person", RuleVersion("p", "1"), id(151), 3,
        causes, RecalculationStatus.PENDING, 0, now, 1, null,
    )

    private fun id(number: Long) = UUID(0, number)

    private class Database(private val url: String) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }

        fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
            unit.execute(TransactionScope.Tenant(tenant), work)

        fun ddl(sql: String) {
            DriverManager.getConnection(url).use { connection -> connection.createStatement().use { it.execute(sql) } }
        }

        fun connectionAs(name: String) = PostgresUnitOfWork {
            val info = Properties().apply { setProperty("ApplicationName", name) }
            DriverManager.getConnection(url, info)
        }

        fun awaitLock(waiting: Future<*>) {
            val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
            val query = "SELECT EXISTS (SELECT 1 FROM pg_stat_activity waiter JOIN pg_stat_activity owner " +
                "ON owner.pid = ANY(pg_blocking_pids(waiter.pid)) WHERE waiter.application_name = 'recalc-waiter' " +
                "AND owner.application_name = 'recalc-owner' AND waiter.wait_event_type = 'Lock')"
            do {
                if (check(query)) return
                check(!waiting.isDone) { "Die zweite Transaktion wartete nicht auf die erste" }
                Thread.sleep(10)
            } while (System.nanoTime() < until)
            error("PostgreSQL meldet keine wartende Transaktion")
        }

        private fun check(sql: String): Boolean = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows -> rows.next() && rows.getBoolean(1) }
            }
        }
    }
}
