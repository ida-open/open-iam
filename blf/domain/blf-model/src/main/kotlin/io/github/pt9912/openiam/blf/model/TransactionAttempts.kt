package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed

/** Prüft die Untergrenze der Installationseinstellung `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
fun checkTransactionAttempts(attempts: Int) {
    if (attempts < 1) {
        throw InitializationFailed(
            ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "TRANSACTION_MAX_ATTEMPTS",
        )
    }
}
