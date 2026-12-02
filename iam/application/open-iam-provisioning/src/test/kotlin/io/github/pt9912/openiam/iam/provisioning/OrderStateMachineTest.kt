package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Übergänge nach SPEC-119 Nr. 3 und die Grenzen nach SPEC-164 bis SPEC-166 und SPEC-210. */
class OrderStateMachineTest {
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val order = ProvisioningOrder(
        tenantId = TenantId("t-1"),
        orderId = UUID.randomUUID(),
        commandId = "c",
        targetId = "kc",
        bindingId = "b-1",
        subjectTypeId = "identity",
        subjectId = UUID.randomUUID(),
        subjectPersonIds = emptyList(),
        desiredVersion = 1,
        mappingVersion = 1,
        desired = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada"), state = TargetObjectState.ACTIVE, assignments = emptyList()),
        causes = CauseSet.of(CauseSet.Cause("test", "schranke")),
        state = OrderState.PENDING,
        attempts = 0,
        readRetries = 0,
        nextRunAt = now,
        leaseVersion = 0,
        leaseUntil = null,
        outcomeUnknown = false,
        visibleUntil = null,
        externalId = null,
        lastErrorCode = null,
        lastReasonCode = null,
        verification = null,
        correlationId = "k",
        createdAt = now,
        version = 1,
    )

    @Test
    fun `Übernahme setzt Lease und Fencing-Version`() {
        val claimed = OrderStateMachine.claim(order, now)
        assertEquals(OrderState.IN_PROGRESS, claimed.state)
        assertEquals(1, claimed.leaseVersion)
        assertEquals(now.plusSeconds(300), claimed.leaseUntil)
        assertEquals(claimed.leaseUntil, claimed.nextRunAt)
        assertEquals(2, claimed.version)
    }

    @Test
    fun `unbekannter Ausgang und abgelaufene Lease lesen zuerst`() {
        val unknown = OrderStateMachine.claim(order.copy(state = OrderState.RETRYABLE, outcomeUnknown = true), now)
        assertEquals(OrderState.RECONCILING, unknown.state)

        val expired = OrderStateMachine.claim(order.copy(state = OrderState.IN_PROGRESS, nextRunAt = now), now)
        assertEquals(OrderState.RECONCILING, expired.state)
        assertEquals(1, expired.readRetries, "Lease-Ablauf ohne gesendeten Aufruf zählt lesend")
    }

    @Test
    fun `nicht fällig ist ein Auftrag vor nextRunAt und in jedem Endzustand`() {
        assertFalse(OrderStateMachine.isDue(order.copy(nextRunAt = now.plusMillis(1)), now))
        for (state in listOf(OrderState.VERIFIED, OrderState.QUARANTINED, OrderState.DISCARDED)) {
            assertFalse(OrderStateMachine.isDue(order.copy(state = state), now))
        }
        assertTrue(OrderStateMachine.isDue(order, now))
    }

    @Test
    fun `lesender Fehler wartet mit Backoff und endet nach der Grenze in der Quarantäne`() {
        var current = order
        val waits = mutableListOf<Duration>()
        repeat(ProvisioningLimits.MAX_READ_RETRIES) {
            current = OrderStateMachine.readFailed(current, ConnectorFailure(ErrorClass.RETRYABLE), now)
            assertEquals(OrderState.RETRYABLE, current.state)
            waits += Duration.between(now, current.nextRunAt)
        }
        assertEquals(listOf(2L, 4, 8, 16, 32, 64, 128, 256).map(Duration::ofSeconds), waits)
        assertEquals(0, current.attempts)

        val exhausted = OrderStateMachine.readFailed(current, ConnectorFailure(ErrorClass.RETRYABLE), now)
        assertEquals(OrderState.QUARANTINED, exhausted.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, exhausted.lastReasonCode)
    }

    @Test
    fun `Backoff hat die Höchstwartezeit 300 s`() {
        assertEquals(Duration.ofSeconds(300), ProvisioningLimits.backoff(9))
        assertEquals(Duration.ofSeconds(300), ProvisioningLimits.backoff(40))
    }

    @Test
    fun `unbekannter Ausgang nach einem Schreiben führt nach RECONCILING, die Versuche begrenzen`() {
        val started = OrderStateMachine.writeStarted(OrderStateMachine.claim(order, now))
        assertEquals(1, started.attempts)
        assertTrue(started.outcomeUnknown)

        val unknown = OrderStateMachine.applyFailed(started, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), writeSent = true, now)
        assertEquals(OrderState.RECONCILING, unknown.state)
        assertTrue(unknown.outcomeUnknown)

        val last = started.copy(attempts = ProvisioningLimits.MAX_ATTEMPTS)
        val exhausted = OrderStateMachine.applyFailed(last, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), writeSent = true, now)
        assertEquals(OrderState.QUARANTINED, exhausted.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, exhausted.lastReasonCode)
    }

    @Test
    fun `ein Fehler ohne gesendeten Aufruf zählt nicht als Versuch`() {
        val failed = OrderStateMachine.applyFailed(order, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), writeSent = false, now)
        assertEquals(OrderState.RETRYABLE, failed.state)
        assertFalse(failed.outcomeUnknown)
        assertEquals(1, failed.readRetries)
        assertEquals(0, failed.attempts)
    }

    @Test
    fun `dauerhafter Fehler und Mehrdeutigkeit gehen ohne Wiederholung in die Quarantäne`() {
        val permanent = OrderStateMachine.applyFailed(order, ConnectorFailure(ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS"), true, now)
        assertEquals(OrderState.QUARANTINED, permanent.state)
        assertEquals("INSUFFICIENT_RIGHTS", permanent.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, permanent.lastErrorCode)

        val ambiguous = OrderStateMachine.readFailed(order, ConnectorFailure(ErrorClass.AMBIGUOUS), now)
        assertEquals(OrderStateMachine.MATCH_AMBIGUOUS, ambiguous.lastReasonCode)
        assertNull(ambiguous.lastErrorCode)
    }

    @Test
    fun `abweichender Istzustand nach dem letzten Versuch ist VERIFICATION_MISMATCH`() {
        val again = OrderStateMachine.mismatch(order.copy(attempts = 1), readable = true, now)
        assertEquals(OrderState.RECONCILING, again.state)
        assertEquals(now, again.nextRunAt)

        val last = OrderStateMachine.mismatch(order.copy(attempts = ProvisioningLimits.MAX_ATTEMPTS), readable = true, now)
        assertEquals(OrderState.QUARANTINED, last.state)
        assertEquals(OrderStateMachine.VERIFICATION_MISMATCH, last.lastReasonCode)
    }

    @Test
    fun `Auftrag und Zielvorgabe überstehen den Datensatz unverändert`() {
        val full = order.copy(
            desired = order.desired.copy(assignments = listOf(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("CLIENT_ROLE", "r", "app"))),
            leaseUntil = now,
            externalId = "x",
            verification = Verification(now, "x", listOf(TargetGrant("REALM_ROLE", "viewer"))),
        )
        val back = ProvisioningRecords.order(full.tenantId, ProvisioningRecords.record(full))
        assertEquals(full, back)
    }

    @Test
    fun `der nächste Lauf im Sichtbarkeitsfenster liest nach dem Backoff, spätestens am Ende des Fensters`() {
        val backoff = ProvisioningLimits.backoff(1)
        val long = OrderStateMachine.visibilityWait(order.copy(visibleUntil = now.plusSeconds(300)), now)
        assertEquals(now.plus(backoff), long.nextRunAt)
        val short = OrderStateMachine.visibilityWait(order.copy(visibleUntil = now.plusMillis(500)), now)
        assertEquals(now.plusMillis(500), short.nextRunAt, "nie hinter dem Ende des Fensters")
        assertEquals(OrderState.RECONCILING, short.state)
        assertTrue(short.outcomeUnknown)
    }
}
