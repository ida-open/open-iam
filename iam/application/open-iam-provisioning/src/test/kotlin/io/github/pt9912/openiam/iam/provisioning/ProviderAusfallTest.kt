package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Ein Ziel, dessen `SecretProvider` keinen Wert liefert, wirft aus `readState` oder `apply`: Der
 * Aufrufer endet den Versuch als `RETRYABLE`, nach einem gesendeten schreibenden Aufruf als `OUTCOME_UNKNOWN`
 * (ADR-0037 Nr. 9 a)), und das Log nennt die Klasse der Ausnahme, nie ihre Meldung.
 */
class ProviderAusfallTest : ProvisioningFixture() {
    private class ProviderFailed(message: String) : RuntimeException(message)

    private val logger = RecordingLogger()
    private val own = ProvisioningWorker(
        OrderProcessor(
            uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, random = NO_JITTER,
            log = logger,
            standCauses = objects.standCauses,
        ),
    )
    private val secretText = "Wert-GEHEIM-4711"

    private fun assertLoggedWithoutText() {
        val entry = logger.entries.single()
        assertEquals(System.Logger.Level.WARNING, entry.level)
        assertTrue(entry.message.contains(ProviderFailed::class.java.name), entry.message)
        assertFalse(entry.message.contains(secretText), entry.message)
        assertEquals(null, entry.thrown)
    }

    /**
     * @spec SPEC-095 f) (2)
     */
    @Test
    fun `scheitert der Provider beim Lesen, endet der Versuch RETRYABLE ohne schreibenden Aufruf`() {
        managed()
        target.onRead = { throw ProviderFailed(secretText) }
        assign()

        own.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RETRYABLE, order.state)
        assertEquals(1, order.readRetries)
        assertEquals(0, order.attempts)
        assertFalse(order.outcomeUnknown)
        assertEquals(0, target.writes)
        assertLoggedWithoutText()
    }

    /**
     * @spec SPEC-095 f) (2)
     */
    @Test
    fun `scheitert der Provider in apply vor dem ersten schreibenden Aufruf, endet der Versuch RETRYABLE`() {
        managed()
        target.onApply = { throw ProviderFailed(secretText) }
        assign()

        own.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RETRYABLE, order.state)
        assertFalse(order.outcomeUnknown)
        assertEquals(0, target.writes)
        assertLoggedWithoutText()
    }

    @Test
    fun `scheitert der Provider nach einem gesendeten schreibenden Aufruf, ist der Ausgang unbekannt`() {
        managed()
        target.afterWrite = { throw ProviderFailed(secretText) }
        assign()

        own.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state, "unbekannter Ausgang: erst lesen")
        assertTrue(order.outcomeUnknown)
        assertEquals(1, target.writes)
        assertLoggedWithoutText()
    }
}
