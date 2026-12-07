package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode

internal fun bytes(text: String): ByteArray = text.toByteArray(Charsets.UTF_8)

/**
 * Der Aufruf endet mit einer Ausnahme; ein Ergebnis, auch ein leeres, ist eine Verletzung ([what] nennt den Aufruf).
 */
internal fun expectFailure(what: String, call: () -> Any?) {
    val attempt = runCatching(call)
    oracle(attempt.isFailure) { "$what liefert ${attempt.getOrNull()} statt einer Ausnahme" }
}

/** Der Ausfallaufruf endet mit einer `Exception`; ein Rückgabewert verletzt die Zusage (SPEC-087). */
internal fun expectOutageFailure(what: String, call: () -> Any?) {
    val attempt = attemptWithException(what, includeErrorMessage = false, call = call)
    oracle(attempt.isFailure) { "$what liefert ${attempt.getOrNull()} statt einer Ausnahme" }
}

/** Der Aufruf liefert nichts oder endet mit einer Ausnahme, nie einen Wert ([what] nennt den Aufruf). */
internal fun expectNotFound(what: String, call: () -> Any?) {
    val attempt = runCatching(call)
    oracle(attempt.getOrNull() == null) { "$what liefert ${attempt.getOrNull()}, erwartet kein Ergebnis" }
}

/** Der Aufruf endet mit `BlfException` des Codes [code] ([what] nennt den Aufruf). */
internal fun expectCode(code: ErrorCode, what: String, call: () -> Any?) {
    val attempt = runCatching(call)
    val failure = attempt.exceptionOrNull()
        ?: throw ContractViolation("$what liefert ${attempt.getOrNull()}, erwartet $code")
    oracle(failure is BlfException && failure.code == code) { "$what endet mit $failure, erwartet $code" }
}
