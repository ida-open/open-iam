package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.PseudonymConflict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class StepConflictsTest {
    private val pseudonym = TransactionFailed(TransactionFailed.Kind.CONFLICT, PseudonymConflict())
    private val plain = TransactionFailed(TransactionFailed.Kind.CONFLICT)

    /**
     * Der zweite Konflikt der Pseudonymisierung endet mit `PSEUDONYMIZATION_UNAVAILABLE` als Abweisung des Schritts,
     * auch mit einem gewöhnlichen Konflikt dazwischen und im letzten erlaubten Durchlauf.
     *
     * @spec SPEC-237 Nr. 4 · zweiter Konflikt im Prozessschritt
     */
    @Test
    fun `der zweite Konflikt der Pseudonymisierung endet mit PSEUDONYMIZATION_UNAVAILABLE`() {
        for (before in listOf(listOf(pseudonym), listOf(pseudonym, plain), listOf(plain, pseudonym))) {
            for (maximum in listOf(before.size + 1, 5)) {
                val conflicts = StepConflicts(maximum)
                before.forEach(conflicts::retryOrThrow)
                val failure = assertThrows<StepSourceFailure> { conflicts.retryOrThrow(pseudonym) }.failure
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, (failure as BlfException).code)
            }
        }
    }

    /**
     * Fällt der erste Konflikt der Pseudonymisierung in den letzten erlaubten Durchlauf, bleibt der Fehler unverändert.
     *
     * @spec SPEC-237 Nr. 4 · erster Konflikt im letzten Durchlauf
     */
    @Test
    fun `der erste Konflikt im letzten Durchlauf bleibt unverändert`() {
        for (runs in listOf(1, 5)) {
            val conflicts = StepConflicts(runs)
            repeat(runs - 1) { conflicts.retryOrThrow(plain) }
            assertSame(pseudonym, assertThrows<TransactionFailed> { conflicts.retryOrThrow(pseudonym) })
        }
    }

    /**
     * Ein gewöhnlicher Konflikt wiederholt bis zur Höchstzahl, auch nach einem der Pseudonymisierung; ein anderer
     * Fehler wiederholt nie.
     *
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `jeder andere Fehler folgt der allgemeinen Regel`() {
        for (first in listOf(plain, pseudonym)) {
            val conflicts = StepConflicts(3)
            conflicts.retryOrThrow(first)
            conflicts.retryOrThrow(plain)
            assertSame(plain, assertThrows<TransactionFailed> { conflicts.retryOrThrow(plain) })
        }
        for (kind in TransactionFailed.Kind.entries - TransactionFailed.Kind.CONFLICT) {
            for (failure in listOf(TransactionFailed(kind), TransactionFailed(kind, PseudonymConflict()))) {
                assertSame(failure, assertThrows<TransactionFailed> { StepConflicts(5).retryOrThrow(failure) })
            }
        }
    }
}
