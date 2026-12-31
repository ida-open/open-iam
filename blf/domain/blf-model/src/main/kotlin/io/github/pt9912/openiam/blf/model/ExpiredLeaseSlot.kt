package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Clock
import java.time.Duration
import java.time.Instant

/**
 * Ein Platz je Arbeit im Replikat für die Übernahme nach Ablauf einer Lease (SPEC-486 Nr. 5 e)).
 * Ein späteres Ende des abgelösten Aufrufs lässt den Nachfolger unberührt.
 */
class ExpiredLeaseSlot(private val clock: Clock) {
    private var owner: Attempt? = null
    private var deadline = Instant.MIN
    private var stopped = false

    /**
     * [work] umfasst Übernahme und Ausführung, bei der letzten Prüfung auch die weitere Transaktion. [worker] ist wahr
     * für `runDue`: Allein dort sperrt ein `VirtualMachineError` den Platz auf Dauer, und allein dort gilt diese Sperre.
     */
    fun <T> during(worker: Boolean, work: (Attempt) -> T): T {
        val attempt = Attempt(worker)
        try {
            return work(attempt)
        } catch (failure: Error) {
            if (failure is VirtualMachineError) attempt.stop()
            attempt.complete(failure)
            throw failure
        } finally {
            attempt.release()
        }
    }

    /** Sicht von `runDue`. */
    fun busy(): Boolean = synchronized(this) { stopped || occupied() }

    private fun occupied() = owner != null && clock.now() < deadline

    inner class Attempt internal constructor(private val worker: Boolean) {
        private var recovery: (() -> Unit)? = null

        fun busy(): Boolean = synchronized(this@ExpiredLeaseSlot) { worker && stopped || occupied() }

        /** Hinter der eigenen Gruppe ist die nächste abgelaufene Lease wieder bearbeitbar. */
        fun blockedByOther(): Boolean = synchronized(this@ExpiredLeaseSlot) { owner !== this && busy() }

        internal fun stop() = synchronized(this@ExpiredLeaseSlot) { if (worker) stopped = true }

        /** Die Frist der Leseprobe läuft ab dieser Zusage, nach Fälligkeitssuche und Vorbereitung. */
        fun reserveCheck(duration: Duration): Boolean = synchronized(this@ExpiredLeaseSlot) {
            reserve(clock.now().plus(duration))
        }

        fun reserve(until: Instant): Boolean = synchronized(this@ExpiredLeaseSlot) {
            if (busy()) return false
            owner = this
            deadline = until
            true
        }

        /** Eine zurückgerollte Übernahme gibt den Platz vor der Konfliktwiederholung frei. */
        fun release() = synchronized(this@ExpiredLeaseSlot) {
            if (owner === this) owner = null
        }

        /** Nur ein Fehler aus [check] löst [finish] nach dem Rollback aus (SPEC-486 Nr. 5 f)). */
        fun <T> verify(finish: () -> Unit, check: () -> T): T = try {
            WorkFailure.counted(check)
        } catch (failure: Error) {
            recovery = finish
            throw failure
        }

        internal fun complete(failure: Error) {
            val finish = recovery ?: return
            try {
                finish()
            } catch (fatal: VirtualMachineError) {
                stop()
                if (failure !is VirtualMachineError) throw fatal
            } catch (_: Throwable) {
                // Die abgelaufene Lease bleibt fällig. Der Aufrufer erhält den Fehler der Prüfung.
            }
        }
    }
}
