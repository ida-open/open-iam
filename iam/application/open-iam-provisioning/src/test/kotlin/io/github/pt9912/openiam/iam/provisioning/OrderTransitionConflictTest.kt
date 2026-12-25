package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class OrderTransitionConflictTest : ProvisioningFixture() {
    private val work = IamBackgroundWork.PROVISIONING_ORDER

    private fun port(attempts: Int) = OrderProcessor(
        uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters,
        random = NO_JITTER, transactionAttempts = attempts,
        standCauses = objects.standCauses,
    )

    /** Die ersten [count] Versuche, [state] zu speichern, rollen mit CONFLICT zurück. */
    private fun conflicts(state: OrderState, count: Int): List<OrderState> {
        val attempts = mutableListOf<OrderState>()
        records.failUpdateWhen = { changes ->
            if (changes.fields["state"] == TypedValue.Text(state.name)) {
                attempts += state
                TransactionFailed(TransactionFailed.Kind.CONFLICT).takeIf { attempts.size <= count }
            } else null
        }
        return attempts
    }

    /**
     * @spec SPEC-441 Nr. 2 d) und e)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `ein VERIFIED nach einmaligem Konflikt verbraucht keine lesende Wiederholung`() {
        assign()
        val attempts = conflicts(OrderState.VERIFIED, 1)
        assertEquals(1, port(2).runDue(work, WorkScope.Tenant(tenant)).processed)
        assertEquals(2, attempts.size)
        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state)
        assertEquals(0, order.readRetries)
        assertEquals(1, order.attempts)
        assertEquals(2, target.writes)
        assertNotNull(account())
    }

    /**
     * @spec SPEC-441 Nr. 2 d) und e)
     * @spec SPEC-445
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `fünf Konflikte beim VERIFIED erschöpfen das Standardbudget und der Port meldet den Ausfall`() {
        assign()
        val attempts = conflicts(OrderState.VERIFIED, 5)
        val failure = assertThrows<BlfException> { processor.runDue(work, WorkScope.Tenant(tenant)) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(5, attempts.size)
        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state)
        assertEquals(1, order.readRetries)
        assertEquals(1, order.attempts)
        assertEquals(2, target.writes)
        assertNull(account())
    }

    /**
     * @spec SPEC-441 Nr. 2 d) und e)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `der Folgeübergang wiederholt seinen Konflikt lokal und zählt die Wiederholung nur einmal`() {
        assign()
        objects.failNextInsert = IllegalStateException("Konto nicht schreibbar")
        val attempts = conflicts(OrderState.RECONCILING, 1)
        assertEquals(1, port(2).runDue(work, WorkScope.Tenant(tenant)).processed)
        assertEquals(2, attempts.size)
        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state)
        assertEquals(1, order.readRetries)
        assertEquals(1, order.attempts)
        assertEquals(2, target.writes)
        assertNull(account())
    }

    /**
     * @spec SPEC-441 Nr. 2 d) und e)
     * @spec SPEC-445
     */
    @Test
    fun `bei ausgeschöpftem Konfliktbudget des Folgeübergangs meldet der Port den Ausfall`() {
        assign()
        objects.failNextInsert = IllegalStateException("Konto nicht schreibbar")
        val attempts = conflicts(OrderState.RECONCILING, 2)
        val failure = assertThrows<BlfException> { port(2).runDue(work, WorkScope.Tenant(tenant)) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(2, attempts.size)
        val order = orders().single()
        assertEquals(OrderState.IN_PROGRESS, order.state)
        assertEquals(0, order.readRetries)
        assertEquals(1, order.attempts)
        assertEquals(2, target.writes)
        assertNull(account())
    }
}
