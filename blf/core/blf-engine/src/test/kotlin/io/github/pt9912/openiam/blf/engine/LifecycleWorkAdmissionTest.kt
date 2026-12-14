package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.LifecycleState
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout

@Timeout(10)
internal class LifecycleWorkAdmissionTest {
    /**
     * Koordinierte Aufrufe sehen denselben Zustand wie der Lebenszyklus, auch nach Rückkehr zu CREATED beim Scheitern
     * der Initialisierung und beim Abschalten.
     *
     * @spec SPEC-428 Nr. 1 gemeinsamer Zustand der Koordination
     */
    @Test
    fun `Koordinierte Arbeit sieht den gesetzten Lebenszykluszustand`() {
        val admission = LifecycleWorkAdmission()
        assertEquals(LifecycleState.CREATED, admission.state())
        val sequence = listOf(
            LifecycleState.INITIALIZING, LifecycleState.CREATED, LifecycleState.INITIALIZING,
            LifecycleState.READY, LifecycleState.SHUTTING_DOWN, LifecycleState.CLOSED,
        )
        sequence.forEach { state ->
            admission.transitionTo(state)
            assertEquals(state, admission.state())
            assertEquals(state, admission.coordinate { it })
        }
    }

    /**
     * Der Übergang kann erst wirksam werden, wenn der bereits koordinierte Aufruf die gemeinsame Serialisierung
     * verlassen hat. Der nächste koordinierte Aufruf sieht danach SHUTTING_DOWN.
     *
     * @spec SPEC-428 Nr. 1 Serialisierung von Zustandswechsel und Aufnahme
     */
    @Test
    fun `Zustandswechsel wartet auf die laufende koordinierte Entscheidung`() {
        val admission = LifecycleWorkAdmission()
        admission.transitionTo(LifecycleState.INITIALIZING)
        admission.transitionTo(LifecycleState.READY)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val firstDecision = AtomicReference<LifecycleState>()
        val changed = AtomicBoolean()

        val caller = thread(isDaemon = true) {
            admission.coordinate { state ->
                firstDecision.set(state)
                entered.countDown()
                release.await()
            }
        }
        try {
            entered.await()
            val shutdown = thread(isDaemon = true) {
                admission.transitionTo(LifecycleState.SHUTTING_DOWN)
                changed.set(true)
            }
            try {
                while (!changed.get() && shutdown.state != Thread.State.BLOCKED && shutdown.isAlive) {
                    if (Thread.interrupted()) throw InterruptedException()
                    Thread.yield()
                }
                assertFalse(changed.get())
            } finally {
                release.countDown()
                shutdown.join()
            }
        } finally {
            release.countDown()
            caller.join()
        }
        assertEquals(LifecycleState.READY, firstDecision.get())
        assertEquals(LifecycleState.SHUTTING_DOWN, admission.coordinate { it })
    }
}
