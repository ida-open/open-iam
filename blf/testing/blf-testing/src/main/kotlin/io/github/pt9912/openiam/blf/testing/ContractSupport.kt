package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * Zeiten der Fälle mit gleichzeitigen Transaktionen (SPEC-087): Jede Aussage, dass etwas geschieht, wartet bis zu
 * [deadline]; die Aussage, dass etwas wartet, beobachtet [waitWindow] lang ab der Ankunft der Aufgabe am Aufruf, ob sie
 * fertig wird. Verstreicht eine Frist, ohne dass der Fall selbst die Ursache hält, ist der Fall `ERROR`.
 */
data class ContractTiming(
    val waitWindow: Duration = Duration.ofMillis(300),
    val deadline: Duration = Duration.ofSeconds(10),
)

/** Fehlerinjektion des Aufrufers (SPEC-087): Er kennt seinen Adapter, der Fall bestimmt Art und Zeitpunkt. */
fun interface ContractFaults {
    /** Der nächste Commit einer Transaktion scheitert mit [kind]; danach arbeitet der Adapter wieder regulär. */
    fun failNextCommit(kind: TransactionFailed.Kind)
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
internal class Arrival {
    internal val latch = CountDownLatch(1)

    /** Aufzurufen in der Transaktion, nach Faden-Start und Verbindung, unmittelbar vor dem beobachteten Aufruf. */
    fun reached() = latch.countDown()
}

/**
 * Eine Aufgabe in einem eigenen Faden, etwa eine Transaktion, die offen bleibt, während der Fall weiterläuft. Eine
 * Aufgabe, deren Warten der Fall beobachtet, ruft [Arrival.reached] vor dem beobachteten Aufruf.
 */
internal class Background<T>(private val timing: ContractTiming, work: (Arrival) -> T) {
    private val future = CompletableFuture<T>()
    private val arrival = Arrival()

    init {
        Thread {
            try {
                future.complete(work(arrival))
            } catch (failure: Throwable) {
                future.completeExceptionally(failure)
            }
        }.apply { isDaemon = true }.start()
    }

    /**
     * Wahr, wenn die Aufgabe [ContractTiming.waitWindow] nach ihrer Ankunft nicht fertig ist. Faden-Start und
     * Verbindung zählen nicht ins Fenster; kommt die Aufgabe innerhalb der Frist weder an noch zum Ende, ist das ein
     * Timeout (`ContractError`). Die Grenze: Ein Adapter, der erst nach der Ankunft länger als das Fenster zum
     * Antworten braucht, gilt als wartend.
     */
    fun stillWaiting(): Boolean {
        val deadline = timing.deadline.toMillis()
        val start = System.nanoTime()
        while (!arrival.latch.await(5, TimeUnit.MILLISECONDS)) {
            if (future.isDone) return false
            if (TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) > deadline) {
                throw ContractError("die Aufgabe erreichte den Aufruf nicht innerhalb der Frist ${timing.deadline}")
            }
        }
        return try {
            future.get(timing.waitWindow.toMillis(), TimeUnit.MILLISECONDS)
            false
        } catch (_: TimeoutException) {
            true
        } catch (_: ExecutionException) {
            false
        }
    }

    fun isDone(): Boolean = future.isDone

    /** Das Ergebnis oder der Fehler der Aufgabe; sie wird bis zur Frist erwartet. */
    fun outcome(): Result<T> = try {
        Result.success(future.get(timing.deadline.toMillis(), TimeUnit.MILLISECONDS))
    } catch (_: TimeoutException) {
        throw ContractError("keine Antwort innerhalb der Frist ${timing.deadline}")
    } catch (failure: ExecutionException) {
        Result.failure(failure.cause ?: failure)
    }

    /**
     * Wie [outcome], für eine Aufgabe, die nichts hält außer dem, was der Fall selbst hält: Bleibt die Antwort aus, ist
     * der Adapter die Ursache, und der Fall verletzt den Vertrag ([what] nennt den Gegenstand), statt zu `ERROR` zu
     * führen.
     */
    fun outcomeWhileHeld(what: String): Result<T> = try {
        Result.success(future.get(timing.deadline.toMillis(), TimeUnit.MILLISECONDS))
    } catch (_: TimeoutException) {
        throw ContractViolation("$what: keine Antwort innerhalb der Frist ${timing.deadline}")
    } catch (failure: ExecutionException) {
        Result.failure(failure.cause ?: failure)
    }

    fun result(): T = outcome().getOrElse { throw it }

    /** Die Aufgabe ist fertig und endete mit `CONFLICT` (SPEC-441 Nr. 2 d)). */
    fun isConflict(): Boolean =
        (outcome().exceptionOrNull() as? TransactionFailed)?.kind == TransactionFailed.Kind.CONFLICT
}

/** Ein Signal zwischen Fäden mit Frist. */
internal class Signal(private val timing: ContractTiming) {
    private val latch = CountDownLatch(1)

    fun release() = latch.countDown()

    /** Wie [await], für ein Ereignis, das allein vom Adapter abhängt (eine Sperre, die der Fall nicht hält). */
    fun awaitUnlessBlocked(what: String) {
        oracle(latch.await(timing.deadline.toMillis(), TimeUnit.MILLISECONDS)) {
            "$what: kein Ereignis innerhalb der Frist ${timing.deadline}"
        }
    }

    fun await() {
        if (!latch.await(timing.deadline.toMillis(), TimeUnit.MILLISECONDS)) {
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
