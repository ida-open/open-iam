package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException

/**
 * Zeiten der Fälle mit gleichzeitigen Transaktionen (SPEC-087): Jede Aussage, dass etwas geschieht, wartet bis zu
 * [deadline]; die Aussage, dass etwas wartet, beobachtet [waitWindow] lang ab der Ankunft der Aufgabe am Aufruf, ob sie
 * fertig wird. Verstreicht eine Frist, ohne dass der Fall selbst die Ursache hält, ist der Fall `ERROR`. Beide Zeiten
 * vergehen auf [clock] (ADR-0106 Nr. 1 b)); ohne Angabe ist das die Wanduhr.
 */
data class ContractTiming(
    val waitWindow: Duration = Duration.ofMillis(300),
    val deadline: Duration = Duration.ofSeconds(10),
    val clock: ContractClock = ContractClock.wall(),
)

/** Fehlerinjektion des Aufrufers (SPEC-087): Er kennt seinen Adapter, der Fall bestimmt Art und Zeitpunkt. */
fun interface ContractFaults {
    /** Der nächste Commit einer Transaktion scheitert mit [kind]; danach arbeitet der Adapter wieder regulär. */
    fun failNextCommit(kind: TransactionFailed.Kind)
}

/**
 * Fehlerinjektion des Aufrufers am Schreiben (SPEC-087, SPEC-299 Nr. 2 d)): Das nächste Schreiben eines Speichers in
 * der Datenhaltung scheitert mit einem Fehler der Datenhaltung, der die Transaktion abbricht (SPEC-441 Nr. 2 a));
 * danach arbeitet der Adapter regulär.
 */
fun interface ContractWriteFaults {
    fun failNextWrite()
}

/** Ein Schreibvorgang einer Transaktion, die danach abbrechen soll. */
internal class AbortedWork(message: String) : RuntimeException(message)

internal fun UnitOfWork.inTenant(tenantId: TenantId, work: (Transaction) -> Unit) =
    execute(TransactionScope.Tenant(tenantId), work)

/** Führt [work] in einer Transaktion aus und bricht danach ab; der Abbruch erreicht den Aufrufer unverändert. */
internal fun UnitOfWork.abortAfter(scope: TransactionScope, work: (Transaction) -> Unit) {
    val abort = AbortedWork("Abbruch nach dem Schreiben")
    val thrown = try {
        execute(scope) { tx ->
            work(tx)
            throw abort
        }
        null
    } catch (failure: AbortedWork) {
        failure
    }
    oracle(thrown === abort) { "der Fehler von work erreicht den Aufrufer unverändert nicht (SPEC-441 Nr. 2 a))" }
}

/** Die Aufgabe meldet, dass sie unmittelbar vor dem Aufruf steht, dessen Warten der Fall beobachtet. */
internal class Arrival(private val clock: ContractClock) {
    @Volatile
    internal var arrived = false
        private set

    /** Aufzurufen in der Transaktion, nach Faden-Start und Verbindung, unmittelbar vor dem beobachteten Aufruf. */
    fun reached() {
        arrived = true
        clock.changed()
    }
}

/**
 * Eine Aufgabe in einem eigenen Faden, etwa eine Transaktion, die offen bleibt, während der Fall weiterläuft. Eine
 * Aufgabe, deren Warten der Fall beobachtet, ruft [Arrival.reached] vor dem beobachteten Aufruf.
 */
internal class Background<T>(private val timing: ContractTiming, work: (Arrival) -> T) {
    private val future = CompletableFuture<T>()
    private val clock = timing.clock
    private val arrival = Arrival(clock)

    init {
        clock.start("contract-background") {
            try {
                future.complete(work(arrival))
            } catch (failure: Throwable) {
                future.completeExceptionally(failure)
            }
        }
    }

    /**
     * Wahr, wenn die Aufgabe [ContractTiming.waitWindow] nach ihrer Ankunft nicht fertig ist. Faden-Start und
     * Verbindung zählen nicht ins Fenster; kommt die Aufgabe innerhalb der Frist weder an noch zum Ende, ist das ein
     * Timeout (`ContractError`). Die Grenze: Ein Adapter, der erst nach der Ankunft länger als das Fenster zum
     * Antworten braucht, gilt als wartend.
     */
    fun stillWaiting(): Boolean {
        if (!clock.awaitUntil(timing.deadline) { arrival.arrived || future.isDone }) {
            throw ContractError("die Aufgabe erreichte den Aufruf nicht innerhalb der Frist ${timing.deadline}")
        }
        if (!arrival.arrived) return false
        return !clock.awaitUntil(timing.waitWindow) { future.isDone }
    }

    fun isDone(): Boolean = future.isDone

    /** Das Ergebnis oder der Fehler der Aufgabe; sie wird bis zur Frist erwartet. */
    fun outcome(): Result<T> {
        if (!clock.awaitUntil(timing.deadline) { future.isDone }) {
            throw ContractError("keine Antwort innerhalb der Frist ${timing.deadline}")
        }
        return done()
    }

    /**
     * Wie [outcome], für eine Aufgabe, die nichts hält außer dem, was der Fall selbst hält: Bleibt die Antwort aus, ist
     * der Adapter die Ursache, und der Fall verletzt den Vertrag ([what] nennt den Gegenstand), statt zu `ERROR` zu
     * führen.
     */
    fun outcomeWhileHeld(what: String): Result<T> {
        if (!clock.awaitUntil(timing.deadline) { future.isDone }) {
            throw ContractViolation("$what: keine Antwort innerhalb der Frist ${timing.deadline}")
        }
        return done()
    }

    private fun done(): Result<T> = try {
        Result.success(future.get())
    } catch (failure: ExecutionException) {
        Result.failure(failure.cause ?: failure)
    }

    fun result(): T = outcome().getOrElse { throw it }

    /** Die Aufgabe ist fertig und endete mit `CONFLICT` (SPEC-441 Nr. 2 d)). */
    fun isConflict(): Boolean =
        (outcome().exceptionOrNull() as? TransactionFailed)?.kind == TransactionFailed.Kind.CONFLICT
}

/** Ein Signal zwischen Fäden mit Frist auf der Uhr von [timing]. */
internal class Signal(private val timing: ContractTiming) {
    @Volatile
    private var released = false

    fun release() {
        released = true
        timing.clock.changed()
    }

    /** Wie [await], für ein Ereignis, das allein vom Adapter abhängt (eine Sperre, die der Fall nicht hält). */
    fun awaitUnlessBlocked(what: String) {
        oracle(timing.clock.awaitUntil(timing.deadline) { released }) {
            "$what: kein Ereignis innerhalb der Frist ${timing.deadline}"
        }
    }

    fun await() {
        if (!timing.clock.awaitUntil(timing.deadline) { released }) {
            throw ContractError("ein erwartetes Ereignis trat nicht innerhalb der Frist ${timing.deadline} ein")
        }
    }
}

/**
 * Bricht nach jedem Schreibvorgang der Folge [writes] (nach dem ersten, den ersten beiden usw.) ab und verlangt jedes
 * Mal, dass [unchanged] den Zustand vor der Transaktion meldet (SPEC-441 Nr. 9, `PERS-CT-01`).
 */
internal fun abortAfterEachWrite(
    unitOfWork: UnitOfWork,
    scope: TransactionScope,
    writes: List<(Transaction) -> Unit>,
    port: String,
    unchanged: () -> Boolean,
) {
    for (count in writes.indices.map { it + 1 }) {
        unitOfWork.abortAfter(scope) { tx -> writes.take(count).forEach { it(tx) } }
        oracle(unchanged()) { "$port: nach Abbruch nach $count Schreibvorgängen ist der Zustand verändert" }
    }
}
