package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Bindung des Abbruchs an die Sperre, die das gebundene Double nach seiner Frist nicht gewährt. */
class MemoryLockAbortTest {
    /**
     * Eine zweite Transaktion hält den Schlüssel h1 ausschließlich. `work` schreibt d1, fordert h1 an, die Uhr des
     * Doubles überschreitet die Frist, und `work` fängt das `CONFLICT` und kehrt normal zurück. `execute` endet mit
     * einer Ausnahme ohne Fehlercode, und d1 ist nicht festgeschrieben.
     *
     * @spec SPEC-441 Nr. 2 a)
     * @spec SPEC-441 Nr. 9
     */
    @Test
    fun `eine nach der Frist nicht gewaehrte Sperre bricht die Transaktion ab, auch wenn work das CONFLICT faengt`() {
        val clock = ManualContractClock()
        val subject = MemoryPersistence(timing = ContractTiming(deadline = Duration.ofSeconds(1), clock = clock))
            .recordStore()
        val table = subject.table.name
        val store = subject.store
        val held = listOf(recText("h1"))
        val acquired = AtomicBoolean()
        val finish = AtomicBoolean()
        val holder = clock.start("halter") {
            subject.unitOfWork.inTenant(A) { tx ->
                store.get(tx, A, table, held, LockMode.EXCLUSIVE)
                acquired.set(true)
                clock.changed()
                check(clock.awaitUntil(HOLDER_WAIT) { finish.get() })
            }
        }
        assertTrue(clock.awaitUntil(HOLDER_WAIT) { acquired.get() })

        val failure = runCatching {
            subject.unitOfWork.inTenant(A) { tx ->
                store.insert(tx, A, table, recRecord("d1", note = "eins", code = "c1"))
                val conflict = assertThrows(TransactionFailed::class.java) {
                    store.get(tx, A, table, held, LockMode.EXCLUSIVE)
                }
                assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
            }
        }.exceptionOrNull()
        finish.set(true)
        clock.changed()
        holder.join(JOIN_MILLIS)

        assertTrue(failure is IllegalStateException, "$failure")
        assertNull(subject.unitOfWork.read(A) { tx -> store.get(tx, A, table, listOf(recText("d1")), LockMode.NONE) })
    }

    private companion object {
        /** Länger als die Frist des Doubles: Die Uhr stellt zuerst bis zum Ablauf der Sperrfrist vor. */
        val HOLDER_WAIT: Duration = Duration.ofHours(1)
        const val JOIN_MILLIS = 10_000L
    }
}
