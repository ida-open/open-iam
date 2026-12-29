package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.ContractViolation
import java.time.Duration

/** Der Aufruf endet mit `BlfException` des Codes [code] ([what] nennt den Aufruf); liefert die Ausnahme. */
internal fun expectCode(code: ErrorCode, what: String, call: () -> Any?): BlfException {
    val attempt = runCatching(call)
    val failure = attempt.exceptionOrNull()
        ?: throw ContractViolation("$what liefert ${attempt.getOrNull()}, erwartet $code")
    if (failure !is BlfException || failure.code != code) throw failure
    return failure
}

/** [n] Tage als Dauer. */
internal fun days(n: Long): Duration = Duration.ofDays(n)
