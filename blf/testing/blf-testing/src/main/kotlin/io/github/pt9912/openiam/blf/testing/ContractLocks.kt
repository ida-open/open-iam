package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.Collections

/**
 * Sperre eines Gegenstands im Mandanten [tenantId], wie `RecordStore.get` und `TenantRegistry.find` sie bieten:
 * [acquire] sperrt in `tx` mit dem Modus, [acquireOther] auf anderem Weg (etwa `find` statt `get`). [conflictAllowed]
 * lässt für die wartende Transaktion `CONFLICT` statt des Wartens zu (SPEC-441 Nr. 9, `PERS-CT-09`); [reentry] fügt
 * die erneute geteilte Sperre der haltenden Transaktion hinzu (SPEC-446 Nr. 3 d)).
 */
internal class LockSubject(
    val unitOfWork: UnitOfWork,
    val tenantId: TenantId,
    val timing: ContractTiming,
    val conflictAllowed: Boolean,
    val reentry: Boolean,
    val acquire: (Transaction, LockMode) -> Unit,
    val acquireOther: (Transaction, LockMode) -> Unit = acquire,
)

private fun LockSubject.hold(mode: LockMode, acquired: Signal, finish: Signal) = Background(timing) {
    unitOfWork.inTenant(tenantId) { tx ->
        acquire(tx, mode)
        acquired.release()
        finish.await()
    }
}

private fun LockSubject.waitFor(mode: LockMode, order: MutableList<String>, name: String) =
    Background(timing) { arrival ->
        unitOfWork.inTenant(tenantId) { tx ->
            arrival.reached()
            acquire(tx, mode)
            order += name
        }
    }

/** Ende einer Aufgabe, die bei [conflictAllowed] mit `CONFLICT` statt mit Warten antworten darf. */
private fun LockSubject.expectWaitOrConflict(waiter: Background<Unit>, what: String): Boolean {
    if (waiter.stillWaiting()) return true
    val failure = waiter.outcome().exceptionOrNull()
    oracle(conflictAllowed && waiter.isConflict()) {
        val ended = if (failure == null) "die Sperre wurde erteilt" else "die wartende Transaktion endete mit $failure"
        "$what: $ended, statt zu warten"
    }
    return false
}

/** Eine geteilte Sperre hält eine ausschließliche an, bis ihre Transaktion endet. */
internal fun LockSubject.sharedHoldsExclusive() = holdsAgainst(LockMode.SHARED, LockMode.EXCLUSIVE)

/** Eine ausschließliche Sperre hält eine geteilte an, bis ihre Transaktion endet. */
internal fun LockSubject.exclusiveHoldsShared() = holdsAgainst(LockMode.EXCLUSIVE, LockMode.SHARED)

private fun LockSubject.holdsAgainst(held: LockMode, requested: LockMode) {
    val acquired = Signal(timing)
    val finish = Signal(timing)
    val order = Collections.synchronizedList(mutableListOf<String>())
    val holder = hold(held, acquired, finish)
    try {
        acquired.await()
        val waiter = waitFor(requested, order, "waiter")
        val waits = expectWaitOrConflict(waiter, "$requested hinter $held")
        oracle(!waits || order.isEmpty()) { "$requested erhielt den Gegenstand, während $held gehalten wurde" }
        finish.release()
        holder.result()
        if (waits) waiter.result()
    } finally {
        finish.release()
    }
}

/**
 * Eine wartende ausschließliche Sperre hat Vorrang vor später angeforderten geteilten (SPEC-441 Nr. 3 d)); bei
 * [LockSubject.reentry] erhält die Transaktion, die geteilt hält, die geteilte erneut, ohne sich hinter die wartende
 * zu stellen (SPEC-446 Nr. 3 d)). Die dritte Sperre läuft auf [LockSubject.acquire] und auf [LockSubject.acquireOther].
 */
internal fun LockSubject.exclusivePriority() {
    for (third in listOf(acquire, acquireOther)) priorityRound(third)
}

private fun LockSubject.priorityRound(third: (Transaction, LockMode) -> Unit) {
    val acquired = Signal(timing)
    val again = Signal(timing)
    val reentered = Signal(timing)
    val firstEnds = Signal(timing)
    val secondFinishes = Signal(timing)
    val secondHolds = Signal(timing)
    val events = Collections.synchronizedList(mutableListOf<String>())
    val first = Background(timing) {
        unitOfWork.inTenant(tenantId) { tx ->
            acquire(tx, LockMode.SHARED)
            acquired.release()
            again.await()
            if (reentry) acquire(tx, LockMode.SHARED)
            events += "first-reentered"
            reentered.release()
            firstEnds.await()
        }
    }
    try {
        acquired.await()
        val second = Background(timing) { arrival ->
            unitOfWork.inTenant(tenantId) { tx ->
                arrival.reached()
                acquire(tx, LockMode.EXCLUSIVE)
                events += "second-got"
                secondHolds.release()
                secondFinishes.await()
                events += "second-end"
            }
        }
        if (!expectWaitOrConflict(second, "EXCLUSIVE hinter SHARED")) return
        val later = Background(timing) { arrival ->
            unitOfWork.inTenant(tenantId) { tx ->
                arrival.reached()
                third(tx, LockMode.SHARED)
                events += "third-got"
            }
        }
        oracle(later.stillWaiting()) { "SHARED hinter wartender EXCLUSIVE erhielt den Gegenstand (Vorrang verletzt)" }
        again.release()
        reentered.awaitUnlessBlocked("die erste Transaktion erhält die geteilte Sperre nicht erneut (Wiedereintritt)")
        firstEnds.release()
        first.result()
        secondHolds.awaitUnlessBlocked("die ausschließliche Sperre erhält den Gegenstand nach der geteilten nicht")
        oracle(later.stillWaiting()) { "SHARED erhielt den Gegenstand vor dem Ende der ausschließlichen Sperre" }
        secondFinishes.release()
        second.result()
        later.result()
        val expected = listOf("first-reentered", "second-got", "second-end", "third-got")
        oracle(events == expected) { "Reihenfolge der Sperren $events, erwartet $expected" }
    } finally {
        again.release()
        firstEnds.release()
        secondFinishes.release()
    }
}
