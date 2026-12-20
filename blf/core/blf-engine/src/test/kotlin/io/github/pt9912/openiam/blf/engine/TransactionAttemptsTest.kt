package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class TransactionAttemptsTest : RecalculationFixture() {
    /** @spec SPEC-445 */
    @Test
    fun `Objekttransaktionen weisen ein ungueltiges Transaktionsbudget ab`() {
        for (budget in listOf(0, -1)) {
            val failure = assertThrows<InitializationFailed> {
                component(maxAttempts = budget)
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("TRANSACTION_MAX_ATTEMPTS", failure.parameter)
            assertEquals(0, unitOfWork.attempts)
        }
        component(maxAttempts = 1)
    }

    /** @spec SPEC-445 */
    @Test
    fun `Neuberechnung weist ein ungueltiges Transaktionsbudget ab`() {
        for (budget in listOf(0, -1)) {
            val failure = assertThrows<InitializationFailed> {
                runner(transactionAttempts = budget)
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("TRANSACTION_MAX_ATTEMPTS", failure.parameter)
            assertEquals(0, unitOfWork.attempts)
        }
        runner(transactionAttempts = 1)
    }
}
