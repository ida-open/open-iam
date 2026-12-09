package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CorrelationIdFormTest {
    @Test
    fun `die optionale Installationskonfiguration akzeptiert ganze Zahlen von 36 bis 128`() {
        for (invalid in listOf("", "35", "129", "40.0", "vierzig", "9999999999")) {
            val failure = assertThrows<InitializationFailed> { CorrelationIdForm(invalid) }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("CORRELATION_ID_TOKEN_MAX_LENGTH", failure.parameter)
        }
        for (limit in listOf(36, 128)) {
            val form = CorrelationIdForm(limit.toString())
            form.check("x".repeat(limit))
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED,
                assertThrows<BlfException> { form.check("x".repeat(limit + 1)) }.code)
        }
    }
}
