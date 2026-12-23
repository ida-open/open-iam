package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.PseudonymConflict

/**
 * Ein gemeinsames Konfliktbudget für Vorprüfung, Wirkung und Replay-Neuprüfung desselben Schritts: höchstens [maximum]
 * Durchläufe bei `CONFLICT` (SPEC-441 Nr. 2 e)). Ein Konflikt der Pseudonymisierung ([PseudonymConflict]) wiederholt
 * höchstens einmal: Der zweite, gleich welcher Ursache, endet mit `PSEUDONYMIZATION_UNAVAILABLE` (SPEC-237 Nr. 4).
 */
internal class StepConflicts(private val maximum: Int) {
    private var attempt = 1
    private var pseudonymConflict = false

    /** Kehrt zurück, wenn der Durchlauf wiederholt wird. */
    fun retryOrThrow(failure: TransactionFailed) {
        if (failure.kind != TransactionFailed.Kind.CONFLICT) throw failure
        if (failure.cause is PseudonymConflict) {
            if (pseudonymConflict) throw StepSourceFailure(BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE))
            pseudonymConflict = true
        }
        if (attempt >= maximum) throw failure
        attempt++
    }
}
