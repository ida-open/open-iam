package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Aufbau der Fälle von `TenantRegistry`: die `UnitOfWork` und der Speicher. Jeder Fall legt die Mandantensätze, die er
 * liest, mit `insert` im Geltungsraum der Installation an, auch die von [ContractTenants.A] und [ContractTenants.B],
 * und liest sie über `find` im Geltungsraum des Mandanten (SPEC-441 Nr. 3 f)); weitere Kennungen der Fälle heißen
 * `contract-p`, `contract-q`, `contract-r`, `contract-state-<zustand>`, `contract-field-<feld>`,
 * `contract-update-<verlauf>` und `contract-insert-race`. Der Aufrufer hält alle diese Kennungen ohne Mandantensatz.
 */
class TenantRegistrySubject(
    val unitOfWork: UnitOfWork,
    val store: TenantRegistry,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `TenantRegistry` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object TenantRegistryContract {
    const val PORT_ID = "tenant-registry"
    private val P = TenantId("contract-p")
    private val Q = TenantId("contract-q")
    private val R = TenantId("contract-r")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> TenantRegistrySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-11", ::recordsLocksAndScopes),
        ContractCase("PERS-CT-18", ::scopeIsChecked),
        ContractCase("ISO-07", ::lockOfOneTenantLeavesTheOther),
    )

    /** Mandantensätze legt die Installation an; Lesen und Sperren laufen im Geltungsraum des Mandanten. */
    private fun TenantRegistrySubject.insert(vararg tenants: Tenant) =
        unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.forEach { store.insert(tx, it) } }

    private fun TenantRegistrySubject.find(tenantId: TenantId, lock: LockMode = LockMode.NONE) =
        unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, lock) }

    /**
     * Abbruch nach `insert` lässt keinen Mandantensatz, Abbruch nach `update` den Satz unverändert; festgeschrieben ist
     * er unverändert sichtbar.
     */
    private fun abortKeepsNothing(subject: TenantRegistrySubject) = with(subject) {
        val created = Tenant(A, TenantState.ACTIVE, 1, SINCE)
        val write: (Transaction) -> Unit = { tx -> store.insert(tx, created) }
        abortAfterEachWrite(unitOfWork, TransactionScope.Installation, listOf(write), PORT_ID) { find(A) == null }
        insert(created)
        oracle(find(A) == created) { "der festgeschriebene Mandantensatz ist nicht unverändert sichtbar" }
        val changed = created.copy(state = TenantState.SUSPENDED, version = 2, locks = listOf(TenantLock(LOCKED_AT)))
        val change: (Transaction) -> Unit = { tx ->
            oracle(store.update(tx, changed, 1)) { "update mit gültiger Version" }
        }
        abortAfterEachWrite(unitOfWork, TransactionScope.Installation, listOf(change), PORT_ID) { find(A) == created }
        unitOfWork.execute(TransactionScope.Installation) { tx -> change(tx) }
        oracle(find(A) == changed) { "der festgeschriebene update ist nicht unverändert sichtbar" }
    }

    private fun recordsLocksAndScopes(subject: TenantRegistrySubject) {
        recordsAndLocks(subject)
        updatesWithVersion(subject)
        updatesEveryField(subject)
        scopesAndOrder(subject)
        concurrentInsertConflicts(subject)
    }

    /**
     * Zwei Transaktionen lesen denselben Mandantensatz als nicht geführt und legen ihn an: Die zweite wartet und endet
     * nach dem Commit der ersten mit `CONFLICT`; gespeichert bleibt der Satz der ersten.
     */
    private fun concurrentInsertConflicts(subject: TenantRegistrySubject) = with(subject) {
        val winner = Tenant(TenantId("contract-insert-race"), TenantState.ACTIVE, 1, SINCE)
        val inserted = Signal(timing)
        val commit = Signal(timing)
        fun readsNothing(tx: Transaction) = oracle(store.find(tx, winner.tenantId, LockMode.NONE) == null) {
            "find nennt einen Mandantensatz, den niemand festschrieb"
        }
        val first = Background(timing) {
            unitOfWork.execute(TransactionScope.Installation) { tx ->
                readsNothing(tx)
                store.insert(tx, winner)
                inserted.release()
                commit.await()
            }
        }
        try {
            inserted.await()
            val second = Background(timing) { arrival ->
                unitOfWork.execute(TransactionScope.Installation) { tx ->
                    readsNothing(tx)
                    arrival.reached()
                    store.insert(tx, winner.copy(state = TenantState.SUSPENDED, version = 2))
                }
            }
            oracle(second.stillWaiting()) { "das zweite insert wartet nicht auf die erste Transaktion" }
            commit.release()
            first.result()
            oracle(second.isConflict()) { "das zweite insert endet nicht mit CONFLICT: ${second.outcome()}" }
        } finally {
            commit.release()
        }
        oracle(find(winner.tenantId) == winner) { "gespeichert ist nicht der Satz der ersten Transaktion" }
    }

    private fun expectScopeError(what: String, foreign: TenantId, call: () -> Unit) =
        expectScopeViolation(what, listOf(foreign.value), call)

    /**
     * Geltungsraum nach SPEC-441 Nr. 3 f): `find` in der Installation für jeden Satz, im Mandanten für dessen Satz,
     * ebenso `insert` mit `tenant.tenantId`; `list` allein in der Installation, aufsteigend nach der UTF-8-Bytefolge.
     */
    private fun scopesAndOrder(subject: TenantRegistrySubject) = with(subject) {
        val own = Tenant(P, TenantState.ACTIVE, 1, SINCE)
        val other = Tenant(Q, TenantState.SUSPENDED, 2, SINCE)
        insert(own, other)
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            oracle(store.find(tx, P, LockMode.NONE) == own) { "find in der Installation liefert nicht den Satz von P" }
            oracle(store.find(tx, Q, LockMode.NONE) == other) {
                "find in der Installation liefert nicht den Satz von Q"
            }
        }
        oracle(find(P) == own) { "find im Mandanten P liefert nicht dessen Satz" }
        expectScopeError("find des Satzes von Q im Mandanten P", Q) {
            unitOfWork.read(P) { tx -> store.find(tx, Q, LockMode.NONE) }
        }
        val third = Tenant(R, TenantState.ACTIVE, 1, SINCE)
        expectScopeError("insert des Satzes von R im Mandanten P", R) {
            unitOfWork.execute(TransactionScope.Tenant(P)) { tx -> store.insert(tx, third) }
        }
        oracle(find(R) == null) { "insert im falschen Geltungsraum legte einen Satz an" }
        expectScopeError("update des Satzes von Q im Mandanten P", Q) {
            unitOfWork.execute(TransactionScope.Tenant(P)) { tx -> store.update(tx, other.copy(version = 3), 2) }
        }
        oracle(find(Q) == other) { "update im falschen Geltungsraum änderte den Satz" }
        unitOfWork.execute(TransactionScope.Tenant(R)) { tx -> store.insert(tx, third) }
        oracle(find(R) == third) { "insert des eigenen Satzes im Mandanten liefert ihn nicht" }
        expectScopeError("list im Mandanten P", Q) {
            unitOfWork.execute(TransactionScope.Tenant(P)) { tx -> store.list(tx, null) }
        }
        orderedList(subject)
    }

    private fun orderedList(subject: TenantRegistrySubject) = with(subject) {
        val ids = listOf("0num", "Zeta", "_under", "alpha", "-dash")
        insert(
            *ids.mapIndexed { index, id ->
                Tenant(TenantId(id), TenantState.entries[index % 4], 1, SINCE)
            }.toTypedArray(),
        )
        val all = unitOfWork.execute(TransactionScope.Installation) { tx -> store.list(tx, null) }
        val mine = all.map { it.tenantId.value }.filter { it in ids }
        oracle(mine == listOf("-dash", "0num", "Zeta", "_under", "alpha")) {
            "list ordnet nicht nach der Bytefolge: $mine"
        }
        oracle(TenantState.DELETED in all.map { it.state }) { "list ohne state liefert die Sätze in DELETED nicht" }
        val suspended = unitOfWork.execute(TransactionScope.Installation) { tx ->
            store.list(tx, TenantState.SUSPENDED)
        }
        oracle(suspended.isNotEmpty() && suspended.all { it.state == TenantState.SUSPENDED }) {
            "list mit state liefert nicht allein die Sätze dieses Zustands"
        }
        val expectedSuspended = all.filter { it.state == TenantState.SUSPENDED }.map { it.tenantId.value }
        oracle(suspended.map { it.tenantId.value } == expectedSuspended) {
            "list mit state ordnet nicht wie list ohne"
        }
    }

    /**
     * `insert` und `update` speichern jedes Feld unverändert, auch alle Einträge von `locks` (abgeschlossene und
     * offene); `update` mit veralteter `version` ist `false` ohne Wirkung (SPEC-441 Nr. 3 d)).
     */
    private fun updatesWithVersion(subject: TenantRegistrySubject) = with(subject) {
        val tenantId = TenantId("contract-update-version")
        val withLocks = Tenant(
            tenantId, TenantState.SUSPENDED, 3, SINCE,
            listOf(TenantLock(LOCKED_AT, LOCKED_AT.plusSeconds(60)), TenantLock(LOCKED_AT.plusSeconds(120))),
        )
        insert(withLocks)
        oracle(find(tenantId) == withLocks) { "find liest die Einträge von locks nicht unverändert: ${find(tenantId)}" }
        val resumed = withLocks.copy(
            state = TenantState.ACTIVE, version = 4,
            locks = listOf(withLocks.locks[0], withLocks.locks[1].copy(until = LOCKED_AT.plusSeconds(180))),
        )
        val stale = unitOfWork.execute(TransactionScope.Installation) { tx -> store.update(tx, resumed, 2) }
        oracle(!stale && find(tenantId) == withLocks) { "update mit veralteter version wirkte oder meldete true" }
        val fresh = unitOfWork.execute(TransactionScope.Installation) { tx -> store.update(tx, resumed, 3) }
        oracle(fresh && find(tenantId) == resumed) {
            "update mit passender version speicherte den Satz nicht unverändert"
        }
        val again = unitOfWork.execute(TransactionScope.Installation) { tx -> store.update(tx, resumed, 3) }
        oracle(!again) { "update mit der version vor dem letzten update meldete true" }
    }

    /**
     * Mandantensätze, die einander Feld für Feld folgen, wie der Löschvorgang sie schreibt (SPEC-301 Nr. 1 c)): `due`
     * trägt `deletionDueAt`, `started` zusätzlich `erasureStartedAt`, `pending` zusätzlich `keyDestructionPending`,
     * `keys` zusätzlich `recordedDestroyedKeys` (nicht aufsteigend); dazu `since` auf einem Mikrosekundenwert.
     */
    private fun fieldTenants(): List<Tenant> {
        fun tenant(name: String) = Tenant(TenantId("contract-field-$name"), TenantState.DELETION_PENDING, 1, SINCE)
        val due = tenant("due").copy(deletionDueAt = DUE_AT)
        val started = due.copy(tenantId = TenantId("contract-field-started"), erasureStartedAt = STARTED_AT)
        val pending = started.copy(tenantId = TenantId("contract-field-pending"), keyDestructionPending = true)
        val keys = pending.copy(
            tenantId = TenantId("contract-field-keys"), recordedDestroyedKeys = listOf("key-2", "key-1"),
        )
        val since = tenant("since").copy(state = TenantState.ACTIVE, since = SINCE.plusMillis(1).plusNanos(1_000))
        return listOf(since, due, started, pending, keys)
    }

    /**
     * `update` speichert jedes Feld, auch ein neu gesetztes, und `since` (Löschvorgang, SPEC-301 Nr. 1 c)), und nimmt
     * ein Feld zurück, das der neue Satz nicht trägt (`CANCEL_DELETION`: `deletionDueAt` entfällt).
     */
    private fun updatesEveryField(subject: TenantRegistrySubject) = with(subject) {
        val run = Tenant(TenantId("contract-update-run"), TenantState.ACTIVE, 1, SINCE)
        val pending = run.copy(
            state = TenantState.DELETION_PENDING, version = 2, since = SINCE.plusSeconds(10), deletionDueAt = DUE_AT,
            locks = listOf(TenantLock(SINCE.plusSeconds(10))),
        )
        val started = pending.copy(
            version = 3, erasureStartedAt = STARTED_AT, keyDestructionPending = true,
            recordedDestroyedKeys = listOf("key-2"),
        )
        val continued = started.copy(version = 4, recordedDestroyedKeys = listOf("key-2", "key-1"))
        updateAlong(run, listOf(pending, started, continued))
        val cancel = Tenant(TenantId("contract-update-cancel"), TenantState.ACTIVE, 1, SINCE)
        val requested = cancel.copy(
            state = TenantState.DELETION_PENDING, version = 2, since = SINCE.plusSeconds(10), deletionDueAt = DUE_AT,
            locks = listOf(TenantLock(SINCE.plusSeconds(10))),
        )
        val cancelled = requested.copy(
            state = TenantState.ACTIVE, version = 3, since = SINCE.plusSeconds(20), deletionDueAt = null,
            locks = listOf(TenantLock(SINCE.plusSeconds(10), SINCE.plusSeconds(20))),
        )
        updateAlong(cancel, listOf(requested, cancelled))
    }

    private fun TenantRegistrySubject.updateAlong(initial: Tenant, steps: List<Tenant>) {
        insert(initial)
        var version = initial.version
        for (next in steps) {
            val updated = unitOfWork.execute(TransactionScope.Installation) { tx -> store.update(tx, next, version) }
            oracle(updated) { "update auf version ${next.version} wurde abgewiesen" }
            val read = find(next.tenantId)
            oracle(read == next) { "update speichert nicht jedes Feld unverändert: $read, erwartet $next" }
            version = next.version
        }
    }

    private fun TenantRegistrySubject.lockSubject() = LockSubject(
        unitOfWork, A, timing, conflictAllowed = false, reentry = false,
        acquire = { tx, mode -> store.find(tx, A, mode) },
    )

    /**
     * Jeder Mandantensatz unverändert gelesen, Sperren halten einander an, Vorrang der wartenden ausschließlichen.
     */
    private fun recordsAndLocks(subject: TenantRegistrySubject) = with(subject) {
        val byState = TenantState.entries.mapIndexed { index, state ->
            val id = TenantId("contract-state-${state.name.lowercase().replace('_', '-')}")
            Tenant(id, state, index + 1L, SINCE.plusSeconds(index.toLong()))
        }
        val stored = byState + fieldTenants()
        insert(*stored.toTypedArray())
        for (tenant in stored) {
            for (mode in LockMode.entries) {
                oracle(find(tenant.tenantId, mode) == tenant) { "find mit $mode liest $tenant nicht unverändert" }
            }
        }
        insert(Tenant(A, TenantState.ACTIVE, 1, SINCE))
        val locks = lockSubject()
        locks.sharedHoldsExclusive()
        locks.exclusiveHoldsShared()
        locks.exclusivePriority()
    }

    private fun lockOfOneTenantLeavesTheOther(subject: TenantRegistrySubject) = with(subject) {
        insert(Tenant(A, TenantState.ACTIVE, 1, SINCE), Tenant(B, TenantState.ACTIVE, 1, SINCE))
        suspendWaitsForRunningMutation(unitOfWork, store, timing)
    }

    /**
     * `PERS-CT-18`: In `TENANT(P)` sind `find`, `insert` und `update` für den Satz von Q und `list` eine
     * `ScopeViolation` ohne Kennung in der Meldung, die Transaktion rollt zurück, Q bleibt unverändert; in der
     * Installation gelingt jeder Aufruf, ebenso die Aufrufe mit P.
     */
    private fun scopeIsChecked(subject: TenantRegistrySubject) = with(subject) {
        val own = Tenant(P, TenantState.ACTIVE, 1, SINCE)
        val other = Tenant(Q, TenantState.ACTIVE, 1, SINCE)
        insert(own, other)
        val calls: Map<String, (Transaction) -> Unit> = linkedMapOf(
            "find" to { tx -> store.find(tx, Q, LockMode.SHARED) },
            "insert" to { tx -> store.insert(tx, Tenant(R, TenantState.ACTIVE, 1, SINCE)) },
            "update" to { tx -> store.update(tx, other.copy(state = TenantState.SUSPENDED, version = 2), 1) },
            "list" to { tx -> store.list(tx, null) },
        )
        for ((name, call) in calls) {
            expectScopeError("$name in TENANT(P)", if (name == "insert") R else Q) {
                unitOfWork.execute(TransactionScope.Tenant(P)) { tx ->
                    oracle(store.update(tx, own.copy(version = 2), 1)) { "update des eigenen Satzes" }
                    call(tx)
                }
            }
            oracle(find(P) == own && find(Q) == other && find(R) == null) { "$name in TENANT(P) wirkte" }
        }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            oracle(store.find(tx, Q, LockMode.NONE) == other) { "find von Q in der Installation" }
            oracle(store.update(tx, other.copy(version = 2), 1)) { "update von Q in der Installation" }
            store.insert(tx, Tenant(R, TenantState.ACTIVE, 1, SINCE))
            oracle(store.list(tx, null).size >= 3) { "list in der Installation" }
        }
        unitOfWork.execute(TransactionScope.Tenant(P)) { tx ->
            oracle(store.update(tx, own.copy(version = 2), 1)) { "update des Satzes von P in TENANT(P)" }
        }
        oracle(find(P)?.version == 2L && find(Q)?.version == 2L && find(R) != null) { "die gelungenen Aufrufe fehlen" }
    }
}

private val LOCKED_AT = java.time.Instant.parse("2030-01-02T03:04:05Z")

private val SINCE = java.time.Instant.parse("2030-03-04T05:06:07.123456Z")

private val DUE_AT = java.time.Instant.parse("2030-04-05T00:00:00Z")

private val STARTED_AT = java.time.Instant.parse("2030-04-06T07:08:09.654321Z")

/**
 * `ISO-07` (SPEC-304 Nr. 1): Eine laufende Mutation unter A hält den Mandantensatz geteilt; `SUSPEND` von A (Sperre
 * ausschließlich, dann `update` auf `SUSPENDED`) wartet auf sie, eine Mutation, die danach beginnt, steht hinter der
 * wartenden Sperre und liest nach deren Commit den gesperrten Zustand; die Sperre von B wartet nicht.
 * Voraussetzung: A und B stehen als aktive Mandantensätze der Version 1.
 */
internal fun suspendWaitsForRunningMutation(unitOfWork: UnitOfWork, store: TenantRegistry, timing: ContractTiming) {
    val running = Signal(timing)
    val commit = Signal(timing)
    val mutation = Background(timing) {
        unitOfWork.inTenant(A) { tx ->
            store.find(tx, A, LockMode.SHARED)
            running.release()
            commit.await()
        }
    }
    try {
        running.await()
        val suspendA = Background(timing) { arrival ->
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                arrival.reached()
                val current = checkNotNull(store.find(tx, A, LockMode.EXCLUSIVE)) { "Mandantensatz von A fehlt" }
                val locked = current.copy(
                    state = TenantState.SUSPENDED, version = current.version + 1,
                    locks = current.locks + TenantLock(SUSPENDED_AT),
                )
                oracle(store.update(tx, locked, current.version)) {
                    "update des Zustandswechsels SUSPEND wurde abgewiesen"
                }
            }
        }
        val suspendB = Background(timing) { unitOfWork.inTenant(B) { tx -> store.find(tx, B, LockMode.EXCLUSIVE) } }
        oracle(suspendB.outcomeWhileHeld("die Sperre von B wartet auf die Mutation unter A").isSuccess) {
            "die Sperre von B endete mit einem Fehler"
        }
        oracle(suspendA.stillWaiting()) { "die Sperre von A wartet nicht auf die laufende Mutation unter A" }
        val later = Background(timing) { arrival ->
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                arrival.reached()
                store.find(tx, A, LockMode.SHARED)
            }
        }
        oracle(later.stillWaiting()) { "eine Mutation unter A überholte die wartende Sperre von A" }
        commit.release()
        mutation.result()
        suspendA.result()
        val seen = later.result()
        oracle(seen?.state == TenantState.SUSPENDED && seen.locks.size == 1) {
            "eine Mutation unter A, die nach SUSPEND beginnt, liest nicht den gesperrten Zustand: $seen"
        }
    } finally {
        commit.release()
    }
}

private val SUSPENDED_AT = java.time.Instant.parse("2030-01-02T03:04:05Z")
