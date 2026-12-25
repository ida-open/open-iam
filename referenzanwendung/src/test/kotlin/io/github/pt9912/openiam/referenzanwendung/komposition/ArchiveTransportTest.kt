package io.github.pt9912.openiam.referenzanwendung.komposition

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.Executors
import java.util.concurrent.CyclicBarrier
import io.github.pt9912.openiam.referenzanwendung.ReferenceBrokerReceptionTest
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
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
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicReference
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
    @Timeout(30)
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
            val time = AtomicReference(now)
            lateinit var transport: ArchiveTransport
            val pause = { delay: Duration ->
                waits += delay
                time.updateAndGet { it.plus(delay) }
                deletionArchive.failWrites(false)
                if (transport.pendingCount() == 0L) {
                    idle.countDown()
                    CountDownLatch(1).await()
                }
            }
            transport = ArchiveTransport(Interruptible(storeFailures), tenants, deletionDelivery, markDelivery,
                Clock { time.get() }, null, Random(12), pause)
            transport.use {
                it.start()
                idle.await()
                assertEquals(0L, transport.pendingCount())
            }
            assertTrue(waits.dropLast(1).sumOf { it.toMillis() } in 1600L..2400L, "Backoff der ersten Wiederholung")
            assertEquals(Duration.ofSeconds(1), waits.last(), "Leerlauf")
        }
    }

    /**
     * Mandant A scheitert dauerhaft am Löschprotokoll. B liefert mehr als eine Seite und A seine Vermerke ohne Wartezeit;
     * allein das Löschprotokoll von A wartet nach seinem Backoff.
     *
     * @spec SPEC-411 Nr. 2 · SPEC-166 Backoff je Mandant und Art der Ablage
     */
    @Test
    @Timeout(30)
    fun `Ein dauerhaft scheiternder Rückstand hält keinen anderen auf`() {
        val mark = MarkEntry(active, MarkCategory.SOURCE_BLOCK, UUID(3, 1).toString(), MarkOp.CLEAR, null, recorded)
        work.execute(TransactionScope.Tenant(active)) { tx ->
            objects.recordDeletion(tx, active, DeletionEntry(active, UUID(2, 1), recorded))
            ledger.record(tx, active, mark)
        }
        work.execute(TransactionScope.Tenant(deleted)) { tx ->
            for (index in 1..201L) objects.recordDeletion(tx, deleted, DeletionEntry(deleted, UUID(4, index), recorded))
        }
        val time = AtomicReference(now)
        val attempts = CopyOnWriteArrayList<Instant>()
        val failing = object : DeletionLogArchive by deletionArchive {
            override fun append(entry: DeletionEntry) {
                if (entry.tenantId == active) {
                    attempts += time.get()
                    error("nicht erreichbar")
                }
                deletionArchive.append(entry)
            }
        }
        val pendingAtFirstPause = AtomicReference<Long>()
        val done = CountDownLatch(1)
        lateinit var transport: ArchiveTransport
        val pause = { delay: Duration ->
            pendingAtFirstPause.compareAndSet(null, transport.pendingCount())
            time.updateAndGet { it.plus(delay) }
            if (attempts.size >= 4) {
                done.countDown()
                CountDownLatch(1).await()
            }
        }
        transport = ArchiveTransport(work, tenants, DeletionArchiveDelivery(work, objects, failing), markDelivery,
            Clock { time.get() }, null, Random(12), pause)

        transport.use {
            it.start()
            done.await()
        }

        assertEquals(1L, pendingAtFirstPause.get(), "vor der ersten Wartezeit steht allein der scheiternde Eintrag aus")
        val gaps = attempts.zipWithNext { earlier, later -> Duration.between(earlier, later).toMillis() }
        assertEquals(listOf(true, true, true), gaps.zip(listOf(2000L, 4000L, 8000L)) { gap, base ->
            gap in base * 8 / 10..base * 12 / 10
        }, "Backoff des scheiternden Rückstands: $gaps")
    }

    /**
     * Der Faden hält trotz Unterbrechung an, und der schließende Faden ist unterbrochen: Das Schließen endet ohne
     * Fehler, die Momentmetrik ist abgemeldet, und das Unterbrechungszeichen steht noch.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    @Timeout(30)
    fun `Ein unterbrochenes Schließen meldet die Momentmetrik ab`() {
        val waiting = CountDownLatch(1)
        val release = AtomicReference(false)
        var unregistered = 0
        val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration { unregistered++ }
        }
        val transport = ArchiveTransport(work, tenants, deletionDelivery, markDelivery, Clock { now }, observer) {
            waiting.countDown()
            while (!release.get()) Thread.onSpinWait()
        }
        transport.start()
        waiting.await()
        Thread.currentThread().interrupt()
        transport.close()
        assertTrue(Thread.interrupted(), "das Unterbrechungszeichen fehlt")
        assertEquals(1, unregistered)
        release.set(true)
        transport.close()
        assertEquals(1, unregistered)
    }

    /** @spec SPEC-411 Nr. 2 Logeintrag je Wiederholung über 300 s ohne Inhalte */
    @Test
    @Timeout(30)
    fun `Eine Wiederholung meldet allein einen Rückstand über 300 Sekunden und ohne Inhalte`() {
        val id = UUID(6, 1)
        work.execute(TransactionScope.Tenant(active)) { tx ->
            objects.recordDeletion(tx, active, DeletionEntry(active, id, recorded))
        }
        deletionArchive.failWrites(true)
        for ((age, expected) in listOf(300L to 0, 301L to 1)) {
            val entries = CopyOnWriteArrayList<LogEntry>()
            val observer = object : ObservabilityPort by ReferenceBrokerReceptionTest.Observer {
                override fun gauge(name: String, read: () -> List<Sample>) = Registration { }
                override fun log(entry: LogEntry) { entries += entry }
            }
            val waiting = CountDownLatch(1)
            val transport = ArchiveTransport(work, tenants, deletionDelivery, markDelivery,
                Clock { recorded.plusSeconds(age) }, observer, Random(12)) {
                waiting.countDown()
                CountDownLatch(1).await()
            }
            transport.use {
                it.start()
                waiting.await()
            }
            assertEquals(expected, entries.size, "Alter $age s")
            for (entry in entries) {
                assertEquals(LogLevel.WARN to emptyMap<String, String>(), entry.level to entry.fields)
                assertTrue(listOf(id.toString(), active.value).none { it in entry.message })
            }
        }
    }

    /** @spec SPEC-411 Nr. 2 mehrere Instanzen schreiben denselben Eintrag ohne Wirkung */
    @Test
    @Timeout(30)
    fun `Zwei Instanzen senden denselben Eintrag zugleich und buchen ihn einmal aus`() {
        val entry = DeletionEntry(active, UUID(7, 1), recorded)
        work.execute(TransactionScope.Tenant(active)) { tx -> objects.recordDeletion(tx, active, entry) }
        val both = CyclicBarrier(2)
        val sent = AtomicInteger()
        val shared = object : DeletionLogArchive by deletionArchive {
            override fun append(entry: DeletionEntry) {
                both.await()
                sent.incrementAndGet()
                synchronized(both) { deletionArchive.append(entry) }
            }
        }
        val pool = Executors.newFixedThreadPool(2)
        try {
            List(2) { DeletionArchiveDelivery(work, objects, shared) }
                .map { instance -> pool.submit<Boolean> { instance.deliver(active, 10) } }
                .forEach { assertTrue(it.get()) }
        } finally {
            pool.shutdownNow()
        }
        assertEquals(2, sent.get())
        assertEquals(listOf(entry), deletionArchive.list(active, Instant.MIN, null, 10).entries)
        work.execute(TransactionScope.Tenant(active)) { tx -> assertEquals(0L, deletionDelivery.count(tx, active)) }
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
