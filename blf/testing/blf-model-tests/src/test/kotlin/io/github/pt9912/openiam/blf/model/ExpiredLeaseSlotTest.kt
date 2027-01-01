package io.github.pt9912.openiam.blf.model

import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

@Timeout(10)
internal class ExpiredLeaseSlotTest {
    private var now = Instant.EPOCH
    private val slot = ExpiredLeaseSlot { now }
    private fun take(worker: Boolean = true) = slot.during(worker) { it.reserve(now.plusSeconds(300)) }

    /** @spec SPEC-486 Nr. 5 e) Belegung bis zur Frist auch in der weiteren Transaktion */
    @Test
    fun `eine hängende Prüfung oder Folge bleibt bis zur Frist allein und gibt den Nachfolger nicht frei`() {
        for (inCheck in listOf(true, false)) {
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            val failure = LinkageError()
            fun block() {
                entered.countDown()
                release.await()
            }
            Executors.newSingleThreadExecutor().use { executor ->
                val probe = executor.submit<Error> {
                    assertThrows<Error> {
                        slot.during(worker = true) {
                            check(it.reserve(now.plusSeconds(300)))
                            it.verify({ if (!inCheck) block() }) {
                                if (inCheck) block()
                                throw failure
                            }
                        }
                    }
                }
                try {
                    entered.await()
                    now = now.plusSeconds(299)
                    assertFalse(take())
                    now = now.plusSeconds(1)
                    slot.during(worker = true) {
                        assertTrue(it.reserve(now.plusSeconds(300)))
                        release.countDown()
                        assertSame(failure, probe.get())
                        assertFalse(take())
                    }
                } finally {
                    release.countDown()
                }
                assertTrue(take())
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 e) und f) Freigabe bei Fehler der weiteren Transaktion */
    @Test
    fun `auch eine gescheiterte Folge gibt den Platz frei und bewahrt den Fehler der Prüfung`() {
        val failure = LinkageError()
        var attempted = false
        assertSame(failure, assertThrows<Error> {
            slot.during(worker = true) {
                check(it.reserve(now.plusSeconds(300)))
                it.verify({ attempted = true; throw LinkageError() }) { throw failure }
            }
        })
        assertTrue(attempted)
        assertTrue(take())
    }

    /** @spec SPEC-486 Nr. 5 e) VM-Fehler gibt den Platz auch nach Fristablauf nicht frei */
    @Test
    fun `der Platz bleibt nach VM-Fehler gesperrt`() {
        val fatal = StackOverflowError()
        assertSame(fatal, assertThrows<StackOverflowError> {
            slot.during(worker = true) {
                check(it.reserve(now.plusSeconds(300)))
                throw fatal
            }
        })
        now = now.plusSeconds(301)
        assertFalse(take())
        assertTrue(take(worker = false))
    }

    /** @spec SPEC-486 Nr. 5 e) Auch ein VM-Fehler der weiteren Transaktion sperrt allein bei `runDue` auf Dauer. */
    @Test
    fun `außerhalb des Workers ist der Platz nach VM-Fehlern frei`() {
        for (worker in listOf(true, false)) {
            val slot = ExpiredLeaseSlot { now }
            fun attempt(): Unit = slot.during(worker) {
                check(it.reserve(now.plusSeconds(300)))
                it.verify({ throw OutOfMemoryError() }) { throw LinkageError() }
            }
            assertThrows<OutOfMemoryError> { attempt() }
            assertEquals(!worker, slot.during(worker) { it.reserve(now.plusSeconds(300)) })
        }
    }
}
