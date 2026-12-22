package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.DeletionArchiveDelivery
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeletionLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.identity.MarkArchiveDelivery
import io.github.pt9912.openiam.iam.identity.RecordDurableMarkLedger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class ArchiveTransportTest {
    private val work = MemoryUnitOfWork(MemoryDatabase())
    private val objects = MemoryObjectStore(null)
    private val tenants = MemoryTenantRegistry(null)
    private val ledger = RecordDurableMarkLedger(MemoryRecordStore(null, RecordDeclarations.load()))
    private val deletionArchive = MemoryDeletionLog(null)
    private val markArchive = MemoryMarkArchive(null)
    private val deletionDelivery = DeletionArchiveDelivery(work, objects, deletionArchive)
    private val markDelivery = MarkArchiveDelivery(work, tenants, ledger, markArchive)
    private val active = TenantId("werkstatt-a")
    private val deleted = TenantId("werkstatt-b")
    private val recorded = Instant.EPOCH.plusNanos(917)
    private val now = Instant.EPOCH.plusSeconds(600)

    init {
        work.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(active, TenantState.ACTIVE, 1, recorded))
            tenants.insert(tx, Tenant(deleted, TenantState.DELETED, 1, recorded))
        }
    }

    /** @spec SPEC-411 Nr. 2 · Festgeschriebener Rückstand, bestätigter Versand und erneuter Lauf. */
    @Test
    fun `Vollständiger Rückstand bleibt während der Störung und wird begrenzt nachgeholt`() {
        val first = DeletionEntry(active, UUID(0, 1), recorded)
        val second = DeletionEntry(active, UUID(0, 2), recorded.plusSeconds(1))
        val formerTenant = DeletionEntry(deleted, null, recorded)
        val mark = MarkEntry(active, MarkCategory.SOURCE_BLOCK, "archivbeleg", MarkOp.CLEAR, null, recorded)
        work.execute(TransactionScope.Tenant(active)) { tx ->
            objects.recordDeletion(tx, active, first)
            objects.recordDeletion(tx, active, second)
            ledger.record(tx, active, mark)
        }
        work.execute(TransactionScope.Tenant(deleted)) { tx -> objects.recordDeletion(tx, deleted, formerTenant) }
        deletionArchive.failWrites(true)
        markArchive.failWrites(true)
        val transport = ArchiveTransport(work, tenants, deletionDelivery, markDelivery, Clock { now }, null)
        assertEquals(4L, transport.pendingCount())
        assertTrue(transport.pendingAges().all { it.value > 300.0 })
        assertThrows<IllegalStateException> { deletionDelivery.deliver(active, 1) }
        assertThrows<IllegalStateException> { markDelivery.deliver(active, 1) }
        assertEquals(4L, transport.pendingCount())

        deletionArchive.failWrites(false)
        markArchive.failWrites(false)
        val restarted = ArchiveTransport(work, tenants, deletionDelivery, markDelivery, Clock { now }, null)
        assertEquals(4L, restarted.pendingCount())
        deletionDelivery.deliver(active, 1)
        assertEquals(3L, restarted.pendingCount())
        deletionDelivery.deliver(active, 1)
        deletionDelivery.deliver(deleted, 1)
        markDelivery.deliver(active, 1)
        assertEquals(0L, restarted.pendingCount())
        assertTrue(restarted.pendingAges().all { it.value == 0.0 })
        assertEquals(listOf(first, second), deletionArchive.list(active, Instant.MIN, null, 2).entries)
        assertEquals(listOf(formerTenant), deletionArchive.list(deleted, Instant.MIN, null, 1).entries)
        assertEquals(listOf(mark), markArchive.list(active, mark.category, null, 1).entries)
        work.execute(TransactionScope.Tenant(active)) { tx ->
            assertTrue(ledger.closed(tx, active, mark.category, mark.markId))
        }
    }

    /**
     * Der Worker läuft nach einem Fehler der Ablage und nach einem des Fachspeichers weiter und holt den Rückstand nach
     * dem Backoff ohne neuen Anlass nach; danach wartet er den Leerlauf ab und endet mit `close`.
     *
     * @spec SPEC-411 Nr. 2 · SPEC-166
     */
    @Test
    fun `Der Worker liefert den Rückstand nach einem Fehler nach`() {
        class Interruptible(var failures: Int) : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (failures-- > 0) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                return this@ArchiveTransportTest.work.execute(scope, work)
            }
        }
        listOf(0 to true, 1 to false).forEachIndexed { index, (storeFailures, archiveFails) ->
            work.execute(TransactionScope.Tenant(active)) { tx ->
                objects.recordDeletion(tx, active, DeletionEntry(active, UUID(1, index.toLong()), recorded))
            }
            deletionArchive.failWrites(archiveFails)
            val waits = CopyOnWriteArrayList<Duration>()
            val idle = CountDownLatch(1)
            val pause = { delay: Duration ->
                waits += delay
                deletionArchive.failWrites(false)
                if (waits.size == 2) {
                    idle.countDown()
                    CountDownLatch(1).await()
                }
            }
            ArchiveTransport(Interruptible(storeFailures), tenants, deletionDelivery, markDelivery, Clock { now }, null,
                Random(12), pause).use { transport ->
                transport.start()
                assertTrue(idle.await(30, TimeUnit.SECONDS), "der Worker läuft nach dem Fehler weiter")
                assertEquals(0L, transport.pendingCount())
            }
            assertTrue(waits.first().toMillis() in 1600L..2400L, "Backoff der ersten Wiederholung")
            assertEquals(Duration.ofSeconds(1), waits.last(), "Leerlauf")
        }
    }

    /** @spec SPEC-166 · Jede Wiederholung bleibt in der gültigen Wartezeit. */
    @Test
    fun `Wiederanlauf hat auch nach vielen Wiederholungen begrenztes Backoff`() {
        val transport = ArchiveTransport(work, tenants, deletionDelivery, markDelivery, Clock { now }, null, Random(12))
        assertTrue(transport.backoff(1).toMillis() in 1600L..2400L)
        assertTrue(transport.backoff(2).toMillis() in 3200L..4800L)
        assertTrue((9..60).all { transport.backoff(it).toMillis() in 240_000L..300_000L })
    }
}
