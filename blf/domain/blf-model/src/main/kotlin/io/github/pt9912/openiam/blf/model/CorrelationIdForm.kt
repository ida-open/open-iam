package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed

/** Installationsweite Form der vom Aufrufer mitgegebenen Korrelationskennung (SPEC-042 h), SPEC-494). */
class CorrelationIdForm(tokenMaxLength: String? = null) {
    private val maximum = tokenMaxLength?.let {
        it.toIntOrNull()?.takeIf { length -> length in 36..128 }
            ?: throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = PARAMETER)
    }

    /** Prüft vor der Datenhaltung, ohne die vom Aufrufer übergebene Kennung im Fehler zu nennen. */
    fun check(value: String) {
        val valid = if (maximum == null) UUID_FORM.matches(value)
            else value.length in 1..maximum && TOKEN_FORM.matches(value)
        if (!valid) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "correlationId hat nicht die Form nach SPEC-042 h)")
        }
    }

    private companion object {
        const val PARAMETER = "CORRELATION_ID_TOKEN_MAX_LENGTH"
        val UUID_FORM = Regex("[0-9A-Fa-f]{8}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{12}")
        val TOKEN_FORM = Regex("[A-Za-z0-9._:-]+")
    }
}
