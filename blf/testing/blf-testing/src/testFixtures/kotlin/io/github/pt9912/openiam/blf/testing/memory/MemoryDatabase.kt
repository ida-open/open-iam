package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.ContractFaults
import io.github.pt9912.openiam.blf.testing.ContractWriteFaults
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference

/** Schlüssel eines Datensatzes im Speicher: Art, Mandant (oder `null`) und Kennung. */
data class Key(val kind: String, val tenant: String?, val id: Any)

private object Removed

/**
 * Festgeschriebener Bestand im Speicher; Schreibvorgänge einer Transaktion werden gemeinsam oder gar nicht sichtbar.
 * Eine Sperre wartet bis zu [lockTimeout] auf [clock].
 */
class MemoryDatabase(
    val defect: Defect? = null,
    internal val clock: ContractClock = ContractClock.wall(),
    internal val lockTimeout: Duration = Duration.ofSeconds(DEFAULT_LOCK_TIMEOUT_SECONDS),
) {
    private val monitor = Any()
    private val committed = LinkedHashMap<Key, Any>()
    val locks = MemoryLocks(defect, clock, lockTimeout)

    /** Offene Transaktion je Faden, gemeinsam für jede [MemoryUnitOfWork] dieses Speichers (SPEC-441 Nr. 2 b)). */
    internal val active = ThreadLocal<MemoryTransaction?>()

    @Volatile
    private var nextCommitFault: TransactionFailed.Kind? = null

    val faults = ContractFaults { kind -> nextCommitFault = kind }

    @Volatile
    private var nextWriteFault = false

    /** Das nächste Schreiben einer Transaktion endet mit `UNAVAILABLE` und bricht sie ab (SPEC-441 Nr. 2 a)). */
    val writeFaults = ContractWriteFaults { nextWriteFault = true }

    fun committedValue(key: Key): Any? = synchronized(monitor) { committed[key] }

    fun committedEntries(kind: String): Map<Key, Any> =
        synchronized(monitor) { committed.filterKeys { it.kind == kind } }

    internal fun apply(writes: Map<Key, Any>) = synchronized(monitor) {
        writes.forEach { (key, value) -> if (value === Removed) committed.remove(key) else committed[key] = value }
    }

    internal fun takeFault(): TransactionFailed.Kind? = nextCommitFault.also { nextCommitFault = null }

    internal fun takeWriteFault(): Boolean = nextWriteFault.also { nextWriteFault = false }

    private companion object {
        const val DEFAULT_LOCK_TIMEOUT_SECONDS = 5L
    }
}

/**
 * Transaktion im Speicher: Schreibvorgänge liegen in einer Überlagerung bis zum Commit. Nach [abort] ist sie
 * abgebrochen (SPEC-441 Nr. 2 a)): Jeder weitere Zugriff ist ein Programmfehler (`IllegalStateException`), und
 * `MemoryUnitOfWork` schreibt nichts fest.
 */
class MemoryTransaction(override val scope: TransactionScope, val database: MemoryDatabase) : Transaction {
    internal val confirmationLocks = mutableSetOf<Pair<TenantId, StandKey>>()
    internal val writes = LinkedHashMap<Key, Any>()
    @Volatile
    private var closed = false

    internal fun close() {
        closed = true
    }

    @Volatile
    var aborted = false
        private set

    /**
     * Bricht die Transaktion ab und liefert [failure]: eine `RecordViolation`, eine `StoreViolation` von `ObjectStore`
     * oder `RelationStore`, ein Fehler der Datenhaltung, mit dem eine Operation endet, oder ein `CONFLICT`, das ein
     * Speicher selbst meldet (Zähler, Auftragskennung, Folge der Berechnungsstände, Sperre nach der Frist).
     */
    fun <T : Throwable> abort(failure: T): T {
        if (database.defect != Defect.ABORT_NOT_KEPT) aborted = true
        return failure
    }

    internal fun requireOpen() {
        check(!closed) { "die Transaktion ist beendet" }
        check(!aborted) { "die Transaktion ist abgebrochen (SPEC-441 Nr. 2 a))" }
    }

    fun get(key: Key): Any? {
        requireOpen()
        return if (key in writes) writes[key].takeUnless { it === Removed } else database.committedValue(key)
    }

    /** Alle Datensätze einer Art, wie diese Transaktion sie sieht. */
    fun entries(kind: String): Map<Key, Any> {
        requireOpen()
        val merged = LinkedHashMap(database.committedEntries(kind))
        writes.filterKeys { it.kind == kind }.forEach { (key, value) ->
            if (value === Removed) merged.remove(key) else merged[key] = value
        }
        return merged
    }

    fun put(key: Key, value: Any) {
        write()
        writes[key] = value
        if (database.defect == Defect.NO_ROLLBACK) database.apply(mapOf(key to value))
    }

    fun remove(key: Key) {
        write()
        writes[key] = Removed
        if (database.defect == Defect.NO_ROLLBACK) database.apply(mapOf(key to Removed))
    }

    /** Eine Sperre, die nicht gewährt wird, endet mit `CONFLICT` und bricht die Transaktion ab. */
    fun lock(key: Key, mode: LockMode) {
        requireOpen()
        try {
            database.locks.acquire(this, key, mode)
        } catch (failure: TransactionFailed) {
            throw abort(failure)
        }
    }

    private fun write() {
        requireOpen()
        if (database.takeWriteFault()) throw abort(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE))
    }
}

/**
 * Sperren mit geteilten und ausschließlichen Haltern, Vorrang der wartenden ausschließlichen und Wiedereintritt. Eine
 * wartende Sperre wartet auf [clock]; nach [timeout] endet sie mit `CONFLICT`.
 */
class MemoryLocks(private val defect: Defect?, private val clock: ContractClock, private val timeout: Duration) {
    private class Waiter(val owner: Any, val mode: LockMode)

    private class Entry {
        val holders = LinkedHashMap<Any, LockMode>()
        val queue = ArrayList<Waiter>()
    }

    private val monitor = Any()
    private val entries = HashMap<Key, Entry>()

    private fun keyOf(key: Key) = if (defect == Defect.LOCK_IGNORES_TENANT) key.copy(tenant = null, id = key.kind) else key

    fun acquire(owner: Any, key: Key, mode: LockMode) {
        if (mode == LockMode.NONE || defect == Defect.LOCK_NOT_HELD) return
        val waiter = Waiter(owner, mode)
        val entry = synchronized(monitor) { entries.getOrPut(keyOf(key)) { Entry() }.also { it.queue += waiter } }
        val granted = clock.awaitUntil(timeout) { synchronized(monitor) { grant(entry, waiter) } }
        if (!granted) {
            synchronized(monitor) { entry.queue.remove(waiter) }
            clock.changed()
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        clock.changed()
    }

    private fun grant(entry: Entry, waiter: Waiter): Boolean {
        if (!grantable(entry, waiter)) return false
        entry.queue.remove(waiter)
        val held = entry.holders[waiter.owner]
        entry.holders[waiter.owner] =
            if (held == LockMode.EXCLUSIVE || waiter.mode == LockMode.EXCLUSIVE) LockMode.EXCLUSIVE else waiter.mode
        return true
    }

    /** Erteilt die ausschließliche Sperre, wenn niemand sonst hält oder wartet; sonst `false` (`due` übergeht Gehaltenes). */
    fun tryAcquireExclusive(owner: Any, key: Key): Boolean = synchronized(monitor) {
        val entry = entries.getOrPut(keyOf(key)) { Entry() }
        val free = entry.holders.keys.all { it === owner } && entry.queue.isEmpty()
        if (free) entry.holders[owner] = LockMode.EXCLUSIVE
        free
    }

    internal fun tryAcquireShared(owner: Any, key: Key): Boolean = synchronized(monitor) {
        val entry = entries.getOrPut(keyOf(key)) { Entry() }
        val free = entry.holders.values.none { it == LockMode.EXCLUSIVE } && entry.queue.isEmpty()
        if (free) entry.holders[owner] = LockMode.SHARED
        free
    }

    internal fun holdsExclusive(owner: Any, key: Key): Boolean = synchronized(monitor) {
        entries[keyOf(key)]?.holders?.get(owner) == LockMode.EXCLUSIVE
    }

    fun releaseAll(owner: Any) {
        synchronized(monitor) { entries.values.forEach { it.holders.remove(owner) } }
        clock.changed()
    }

    /** Wer ausschließlich hält, erhält jede Sperre desselben Gegenstands erneut, auch vor Wartenden. */
    private fun grantable(entry: Entry, waiter: Waiter): Boolean {
        if (entry.holders[waiter.owner] == LockMode.EXCLUSIVE) return true
        val others = entry.holders.filterKeys { it !== waiter.owner }
        val ahead = entry.queue.takeWhile { it !== waiter }
        return when (waiter.mode) {
            LockMode.EXCLUSIVE -> others.isEmpty() && ahead.none { it.mode == LockMode.EXCLUSIVE }
            LockMode.SHARED -> others.values.none { it == LockMode.EXCLUSIVE } && sharedMayPass(entry, waiter, ahead)
            LockMode.NONE -> true
        }
    }

    private fun sharedMayPass(entry: Entry, waiter: Waiter, ahead: List<Waiter>): Boolean {
        val reentry = waiter.owner in entry.holders && defect != Defect.LOCK_NO_REENTRY
        val priority = defect == Defect.LOCK_NO_PRIORITY
        return reentry || priority || ahead.none { it.mode == LockMode.EXCLUSIVE }
    }
}

/**
 * `UnitOfWork` im Speicher; die Verletzungen des Commits und des Abbruchs spielt [Defect] ein. Kehrt `work` in einer
 * abgebrochenen Transaktion normal zurück, endet `execute` mit einer `IllegalStateException` und schreibt nichts fest
 * (SPEC-441 Nr. 2 a)). Ein Aufruf im Faden einer offenen Transaktion desselben Speichers endet sofort mit einer
 * `IllegalStateException`, gleich über welche Instanz (Nr. 2 b)).
 */
class MemoryUnitOfWork(private val database: MemoryDatabase) : UnitOfWork {
    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        check(database.active.get() == null) { "verschachtelte Transaktionen gibt es nicht (SPEC-441 Nr. 2 b))" }
        val tx = MemoryTransaction(scope, database)
        database.active.set(tx)
        try {
            val result = if (movedToOtherThread(scope)) elsewhere { work(tx) } else work(tx)
            tx.requireOpen()
            commit(tx)
            return result
        } catch (failure: TransactionFailed) {
            throw failure
        } catch (failure: Throwable) {
            if (database.defect == Defect.ABORT_ERROR_WRAPPED) throw IllegalStateException("abgebrochen", failure)
            throw failure
        } finally {
            database.active.remove()
            tx.close()
            database.locks.releaseAll(tx)
        }
    }

    private fun movedToOtherThread(scope: TransactionScope) = when (database.defect) {
        Defect.WORK_IN_OTHER_THREAD -> scope == TransactionScope.Installation
        Defect.TENANT_WORK_IN_OTHER_THREAD -> scope is TransactionScope.Tenant
        else -> false
    }

    /**
     * Führt [work] in einem Faden der Uhr aus und wartet auf der Uhr auf sein Ende, höchstens doppelt so lange wie eine
     * Sperre; eine Sperre im verlegten `work` wartet damit wie im Faden des Aufrufers.
     */
    private fun <T> elsewhere(work: () -> T): T {
        val result = AtomicReference<Result<T>?>()
        database.clock.start("unit-of-work-elsewhere") { result.set(runCatching(work)) }
        check(database.clock.awaitUntil(database.lockTimeout.multipliedBy(2)) { result.get() != null }) {
            "das verlegte work endete nicht"
        }
        return checkNotNull(result.get()).getOrThrow()
    }

    private fun commit(tx: MemoryTransaction) {
        val fault = database.takeFault()
        when {
            fault == null -> database.apply(tx.writes)
            database.defect == Defect.COMMIT_FAILURE_SWALLOWED -> Unit
            fault == TransactionFailed.Kind.OUTCOME_UNKNOWN -> {
                database.apply(tx.writes)
                throw TransactionFailed(fault)
            }
            else -> {
                if (database.defect == Defect.COMMIT_APPLIED_ON_UNAVAILABLE) database.apply(tx.writes)
                val reported = if (database.defect == Defect.COMMIT_WRONG_KIND) TransactionFailed.Kind.CONFLICT else fault
                throw TransactionFailed(reported)
            }
        }
    }
}
