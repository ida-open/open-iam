package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * `VLT-CT-07`: `getForUpdate` liefert den vollständigen aktuellen Eintrag oder `null`, prüft den Geltungsraum und
 * bindet den Eintrag bis zum Ende der Transaktion (SPEC-236 Nr. 8 j), SPEC-441 Nr. 2 c)). Eine zweite gebundene Lesung
 * und jede ändernde Operation warten auf dieses Ende, `find` und `get` nicht. Der Fall wartet auf eine Antwort bis zur
 * Frist aus [PseudonymVaultSubject.timing]; die haltende Transaktion wartet höchstens das [HOLD_FACTOR]-Fache auf ihren
 * nächsten Schritt.
 */
internal class PseudonymVaultBinding(private val subject: PseudonymVaultSubject) {
    private val unitOfWork = subject.unitOfWork
    private val vault = subject.vault
    private val timing = subject.timing
    private val own = AttributeContext(A, "contract-type", "attr-1")

    fun check() {
        readsTheWholeEntry()
        unknownIsNullWithoutLock()
        checksTheScope()
        readsDoNotWait()
        secondBindingSeesTheEndOfTheFirst()
        changesWait()
    }

    private fun entry(token: String, refCount: Long = 2, context: AttributeContext = own) = VaultEntry(
        context, token, listOf(VaultLookup("k1", bytes("$token-m1")), VaultLookup("k2", bytes("$token-m2"))),
        "vk-1", bytes("siegel-$token"), refCount,
    )

    /** Der Stand von [before] nach [resealAs]: ein behaltener und ein neuer Suchschlüssel, neue Siegelung. */
    private fun resealed(before: VaultEntry, refCount: Long) = VaultEntry(
        before.context, before.token, listOf(before.lookups[1], VaultLookup("k3", bytes("${before.token}-m3"))),
        "vk-2", bytes("neu-${before.token}"), refCount,
    )

    private fun resealAs(tx: Transaction, after: VaultEntry) =
        vault.reseal(tx, A, own, after.token, after.sealKeyId, after.sealed, after.lookups)

    private fun insert(tenantId: TenantId, entry: VaultEntry) =
        unitOfWork.inTenant(tenantId) { tx -> vault.insert(tx, tenantId, entry) }

    private fun bind(tx: Transaction, token: String) = vault.getForUpdate(tx, A, own, token)

    private fun expect(what: String, expected: VaultEntry?, actual: VaultEntry?) =
        oracle(PseudonymVaultContract.same(expected, actual)) {
            val wanted = if (expected == null) "null" else "den vollständigen Stand mit refCount ${expected.refCount}"
            val found = actual?.let { "refCount ${it.refCount}, ${it.lookups.size} Suchschlüssel, ${it.sealKeyId}" }
            "$what liefert nicht $wanted, sondern $found"
        }

    private fun readsTheWholeEntry() {
        val stored = entry("b-read")
        insert(A, stored)
        expect("getForUpdate", stored, unitOfWork.read(A) { tx -> bind(tx, stored.token) })
        expect("getForUpdate in INSTALLATION", stored, unitOfWork.execute(TransactionScope.Installation) { tx ->
            bind(tx, stored.token)
        })
    }

    /** Während eine Transaktion den unbekannten Eintrag gebunden gelesen hat, liest und legt ihn eine zweite an. */
    private fun unknownIsNullWithoutLock() {
        val absent = entry("b-absent")
        unitOfWork.inTenant(A) { tx ->
            expect("getForUpdate für Unbekanntes", null, bind(tx, absent.token))
            Background(timing) {
                unitOfWork.inTenant(A) { other ->
                    expect("getForUpdate für Unbekanntes daneben", null, bind(other, absent.token))
                    vault.insert(other, A, absent)
                }
            }.outcomeWhileHeld("getForUpdate für Unbekanntes hält eine Sperre").getOrThrow()
        }
    }

    private fun checksTheScope() {
        val foreign = own.copy(tenantId = B)
        val inB = entry("b-only-b", context = foreign)
        insert(B, inB)
        insert(A, entry("b-other"))
        fun rejected(what: String, scope: TransactionScope, tenantId: TenantId) =
            expectScopeViolation("getForUpdate $what", listOf(A.value, B.value, inB.token)) {
                unitOfWork.execute(scope) { tx -> vault.getForUpdate(tx, tenantId, foreign, inB.token) }
            }
        rejected("mit dem Kontext von B unter A", TransactionScope.Tenant(A), A)
        rejected("mit dem Kontext von B unter A in INSTALLATION", TransactionScope.Installation, A)
        rejected("mit Aufrufmandant B in der Transaktion von A", TransactionScope.Tenant(A), B)
        expect("getForUpdate eines Tokens nur in B", null, unitOfWork.read(A) { tx -> bind(tx, inB.token) })
        expect("getForUpdate eines Tokens nur in einem anderen Attribut", null, unitOfWork.read(A) { tx ->
            vault.getForUpdate(tx, A, own.copy(attributeId = "attr-2"), "b-other")
        })
        expect("getForUpdate unter B", inB, unitOfWork.read(B) { tx -> vault.getForUpdate(tx, B, foreign, inB.token) })
    }

    /**
     * Die erste Transaktion bindet den Eintrag, schreibt ihn fort und endet mit Abbruch oder Commit; die zweite liest
     * ihn vorher rein und dann gebunden. Bis zum Ende der ersten bleibt die zweite gebundene Lesung aus.
     */
    private fun secondBindingSeesTheEndOfTheFirst() {
        val aborted = entry("b-abort")
        secondBinding("nach Abbruch", aborted, aborted, abort = true) { tx -> advance(tx, aborted) }
        val committed = entry("b-commit")
        secondBinding("nach Commit", committed, resealed(committed, 3)) { tx -> advance(tx, committed) }
        val removed = entry("b-remove")
        secondBinding("nach Entfernen und Commit", removed, null) { tx ->
            repeat(2) { vault.release(tx, A, own, removed.token) }
        }
    }

    private fun advance(tx: Transaction, before: VaultEntry) {
        val after = resealed(before, before.refCount + 1)
        vault.addRef(tx, A, own, before.token)
        resealAs(tx, after)
        expect("getForUpdate nach eigener Änderung", after, bind(tx, before.token))
    }

    private fun secondBinding(
        what: String,
        before: VaultEntry,
        after: VaultEntry?,
        abort: Boolean = false,
        change: (Transaction) -> Unit,
    ) {
        insert(A, before)
        val second: (Transaction, Arrival) -> VaultEntry? = { tx, arrival ->
            vault.get(tx, A, own, before.token)
            arrival.reached()
            bind(tx, before.token)
        }
        whileBound(before, abort, change) { holder ->
            val waiter = Background(timing) { arrival ->
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> second(tx, arrival) }
            }
            expectWaiting("die zweite gebundene Lesung", waiter)
            holder.change()
            expectWaiting("die zweite gebundene Lesung nach der Änderung", waiter)
            holder.end()
            val outcome = waiter.outcomeWhileHeld("die zweite gebundene Lesung $what").getOrThrow()
            expect("die zweite gebundene Lesung $what", after, outcome)
        }
    }

    private fun expectWaiting(what: String, waiter: Background<VaultEntry?>) {
        if (waiter.stillWaiting()) return
        waiter.outcome().getOrThrow()
        throw ContractViolation("$what endet vor der ersten Transaktion, statt zu warten")
    }

    /** Läuft vor den Teilen, die `get` neben einer Bindung aufrufen: Ein wartendes `get` endet an dieser Prüfung. */
    private fun readsDoNotWait() {
        val stored = entry("b-plain")
        insert(A, stored)
        whileBound(stored, change = { tx -> vault.addRef(tx, A, own, stored.token) }) { holder ->
            for (state in listOf("gebundenem", "geändertem")) {
                val lookup = stored.lookups.first()
                val reads: Map<String, (Transaction) -> VaultEntry?> = mapOf(
                    "get" to { tx -> vault.get(tx, A, own, stored.token) },
                    "find" to { tx -> vault.find(tx, A, own, lookup.keyId, lookup.mac) },
                )
                for ((name, read) in reads) {
                    val what = "$name neben $state Eintrag"
                    val outcome = Background(timing) { unitOfWork.read(A, read) }.outcomeWhileHeld(what)
                    oracle(outcome.isSuccess) { "$what endet mit ${outcome.exceptionOrNull()}" }
                    expect(what, stored, outcome.getOrNull())
                }
                if (state == "gebundenem") holder.change()
            }
            holder.end()
        }
    }

    /**
     * Jede ändernde Operation beginnt, solange der Eintrag nur gebunden ist, wartet und setzt nach dem Commit auf dem
     * erhöhten `refCount` der ersten Transaktion auf, nach dem Abbruch auf dem vorherigen. Die Meldung nennt jede
     * Operation, die davon abweicht.
     */
    private fun changesWait() {
        val changes: Map<String, (Transaction, VaultEntry) -> Any?> = linkedMapOf(
            "addRef" to { tx, entry -> vault.addRef(tx, A, own, entry.token) },
            "release" to { tx, entry -> vault.release(tx, A, own, entry.token) },
            "reseal" to { tx, entry -> resealAs(tx, resealed(entry, entry.refCount)) },
            "eraseTenant" to { tx, _ -> vault.eraseTenant(tx, A, ERASE_ALL) },
        )
        val findings = listOf(false, true).flatMap { abort ->
            changes.mapNotNull { (name, change) -> changeWaits(name, abort, change) }
        }
        oracle(findings.isEmpty()) { findings.joinToString("; ") }
    }

    private fun changeWaits(name: String, abort: Boolean, change: (Transaction, VaultEntry) -> Any?): String? {
        val end = if (abort) "Abbruch" else "Commit"
        val before = entry("b-$name-$end")
        insert(A, before)
        val left = if (abort) before.refCount else before.refCount + 1
        val after = when (name) {
            "addRef" -> entry(before.token, left + 1)
            "release" -> entry(before.token, left - 1)
            "reseal" -> resealed(before, left)
            else -> null
        }
        return whileBound(before, abort, { tx -> vault.addRef(tx, A, own, before.token) }) { holder ->
            val waiter = Background(timing) { arrival ->
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    arrival.reached()
                    change(tx, before)
                }
            }
            if (!waiter.stillWaiting()) {
                "$name wartet nicht auf den gebundenen Eintrag (${waiter.outcome().exceptionOrNull() ?: "Erfolg"})"
            } else {
                holder.change()
                holder.end()
                val failure = waiter.outcomeWhileHeld("$name nach $end der Bindung").exceptionOrNull()
                val stored = unitOfWork.read(A) { tx -> vault.get(tx, A, own, before.token) }
                when {
                    failure != null -> "$name endet nach $end der Bindung mit $failure"
                    !PseudonymVaultContract.same(after, stored) -> "$name setzt nach $end nicht auf deren Stand auf"
                    else -> null
                }
            }
        }
    }

    /**
     * Führt [body] aus, während eine Transaktion [entry] allein mit `getForUpdate` gebunden hält. [Holder.change] lässt
     * sie [change] ausführen, [Holder.end] beendet sie mit Commit oder bei [abort] mit Abbruch.
     */
    private fun <T> whileBound(
        entry: VaultEntry,
        abort: Boolean = false,
        change: (Transaction) -> Unit,
        body: (Holder) -> T,
    ): T {
        val holder = Holder(entry, abort, change)
        try {
            holder.awaitBound()
            return body(holder)
        } finally {
            holder.release()
        }
    }

    private inner class Holder(entry: VaultEntry, private val abort: Boolean, change: (Transaction) -> Unit) {
        /** Länger als jede Frist des Falls: Ein Warten auf die Bindung läuft vor der haltenden Transaktion ab. */
        private val patient = timing.copy(deadline = timing.deadline.multipliedBy(HOLD_FACTOR))
        private val mayChange = Signal(patient)
        private val mayEnd = Signal(patient)

        @Volatile
        private var steps = 0

        private val task = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                expect("getForUpdate der ersten Transaktion", entry, bind(tx, entry.token))
                step()
                mayChange.await()
                change(tx)
                step()
                mayEnd.await()
                if (abort) throw AbortedWork("Abbruch der ersten Transaktion")
            }
        }

        private fun step() {
            steps++
            timing.clock.changed()
        }

        fun awaitBound() = awaitStep(1)

        fun change() {
            mayChange.release()
            awaitStep(2)
        }

        fun end() {
            mayEnd.release()
            val failure = task.outcome().exceptionOrNull()
            if (failure != null && !(abort && failure is AbortedWork)) throw failure
        }

        fun release() {
            mayChange.release()
            mayEnd.release()
        }

        private fun awaitStep(count: Int) {
            val reached = timing.clock.awaitUntil(timing.deadline) { steps >= count || task.isDone() }
            if (steps >= count) return
            if (reached) task.result()
            throw ContractError("die erste Transaktion erreicht Schritt $count nicht")
        }
    }

    private companion object {
        const val ERASE_ALL = 1_000
        const val HOLD_FACTOR = 10L
    }
}
