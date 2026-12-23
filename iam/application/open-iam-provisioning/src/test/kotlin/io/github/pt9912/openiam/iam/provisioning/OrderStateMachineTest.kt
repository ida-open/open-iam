package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Übergänge und Grenzen der Zustandsmaschine eines Provisionierungsauftrags. */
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
        causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "schranke"))),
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

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-164
     */
    @Test
    fun `Übernahme setzt Lease und Fencing-Version`() {
        val claimed = OrderStateMachine.claim(order, now)
        assertEquals(OrderState.IN_PROGRESS, claimed.state)
        assertEquals(1, claimed.leaseVersion)
        assertEquals(now.plusSeconds(300), claimed.leaseUntil)
        assertEquals(claimed.leaseUntil, claimed.nextRunAt)
        assertEquals(2, claimed.version)
    }

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-210
     */
    @Test
    fun `unbekannter Ausgang und abgelaufene Lease lesen zuerst`() {
        val unknown = OrderStateMachine.claim(order.copy(state = OrderState.RETRYABLE, outcomeUnknown = true), now)
        assertEquals(OrderState.RECONCILING, unknown.state)

        val expired = OrderStateMachine.claim(order.copy(state = OrderState.IN_PROGRESS, nextRunAt = now), now)
        assertEquals(OrderState.RECONCILING, expired.state)
        assertEquals(1, expired.readRetries, "Lease-Ablauf ohne gesendeten Aufruf zählt lesend")
    }

    /**
     * @spec SPEC-451 Nr. 5
     */
    @Test
    fun `nicht fällig ist ein Auftrag vor nextRunAt und in jedem Endzustand`() {
        assertFalse(OrderStateMachine.isDue(order.copy(nextRunAt = now.plusMillis(1)), now))
        for (state in listOf(OrderState.VERIFIED, OrderState.QUARANTINED, OrderState.DISCARDED)) {
            assertFalse(OrderStateMachine.isDue(order.copy(state = state), now))
        }
        assertTrue(OrderStateMachine.isDue(order, now))
    }

    /**
     * @spec SPEC-166
     * @spec SPEC-210
     */
    @Test
    fun `lesender Fehler wartet mit Backoff und endet nach der Grenze in der Quarantäne`() {
        var current = order
        val waits = mutableListOf<Duration>()
        repeat(ProvisioningLimits.MAX_READ_RETRIES) {
            current = OrderStateMachine.readFailed(current, ConnectorFailure(ErrorClass.RETRYABLE), now, NO_JITTER)
            assertEquals(OrderState.RETRYABLE, current.state)
            waits += Duration.between(now, current.nextRunAt)
        }
        assertEquals(listOf(2L, 4, 8, 16, 32, 64, 128, 256).map(Duration::ofSeconds), waits)
        assertEquals(0, current.attempts)

        val exhausted = OrderStateMachine.readFailed(current, ConnectorFailure(ErrorClass.RETRYABLE), now, NO_JITTER)
        assertEquals(OrderState.QUARANTINED, exhausted.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, exhausted.lastReasonCode)
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `Backoff hat die Höchstwartezeit 300 s`() {
        assertEquals(Duration.ofSeconds(300), ProvisioningLimits.backoff(9, NO_JITTER))
        assertEquals(Duration.ofSeconds(300), ProvisioningLimits.backoff(40, NO_JITTER))
    }

    private fun secs(n: Long) = Duration.ofSeconds(n)

    private fun retryable(retryAfter: Duration?) = ConnectorFailure(ErrorClass.RETRYABLE, retryAfter = retryAfter)

    private fun waitAfterRead(retries: Int, retryAfter: Duration?): Duration {
        val failed = OrderStateMachine.readFailed(order.copy(readRetries = retries - 1), retryable(retryAfter), now, NO_JITTER)
        return Duration.between(now, failed.nextRunAt)
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter über dem Backoff bestimmt die Frist des lesenden Fehlers, darunter der Backoff`() {
        assertEquals(secs(30), waitAfterRead(2, secs(30)), "r 30 s über dem Backoff 4 s")
        assertEquals(secs(4), waitAfterRead(2, secs(3)), "r 3 s unter dem Backoff 4 s")
        assertEquals(secs(4), waitAfterRead(2, secs(4)), "r gleich dem Backoff")
        assertEquals(secs(4), waitAfterRead(2, null), "ohne r der Backoff")
        assertEquals(secs(4), waitAfterRead(2, Duration.ZERO))
        assertEquals(secs(4), waitAfterRead(2, secs(-5)), "ein negatives r verkürzt den Backoff nicht")
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter über der Höchstwartezeit ergibt genau die Höchstwartezeit, ohne Jitter auf r`() {
        assertEquals(secs(300), waitAfterRead(2, secs(301)))
        assertEquals(secs(300), waitAfterRead(2, secs(100_000)))
        assertEquals(secs(300), waitAfterRead(2, secs(300)), "r auf der Höchstwartezeit")
        assertEquals(secs(299), waitAfterRead(2, secs(299)), "r unter der Höchstwartezeit gilt unverändert, ohne Aufschlag")
        assertEquals(secs(300), ProvisioningLimits.wait(9, secs(1), NO_JITTER), "Backoff über der Höchstwartezeit wird gedeckelt")
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter wird in Millisekunden genau gelesen`() {
        assertEquals(Duration.ofMillis(7_500), waitAfterRead(1, Duration.ofMillis(7_500)))
        assertEquals(secs(2), waitAfterRead(1, Duration.ofMillis(1_999)))
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter gilt für den lesenden Fehler mit unbekanntem Ausgang ohne gesendeten Aufruf`() {
        val failed = OrderStateMachine.applyFailed(order, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN, retryAfter = secs(40)), writeSent = false, now, NO_JITTER)
        assertEquals(now.plusSeconds(40), failed.nextRunAt)
        assertEquals(1, failed.readRetries)
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter gilt nach einem gesendeten Aufruf für temporären Fehler und unbekannten Ausgang`() {
        val started = order.copy(attempts = 2, outcomeUnknown = true)
        val retryable = OrderStateMachine.applyFailed(started, retryable(secs(50)), writeSent = true, now, NO_JITTER)
        assertEquals(OrderState.RETRYABLE, retryable.state)
        assertEquals(now.plusSeconds(50), retryable.nextRunAt, "r 50 s über dem Backoff 4 s")
        assertEquals(now.plusSeconds(4), OrderStateMachine.applyFailed(started, retryable(secs(1)), writeSent = true, now, NO_JITTER).nextRunAt)
        assertEquals(now.plusSeconds(300), OrderStateMachine.applyFailed(started, retryable(secs(900)), writeSent = true, now, NO_JITTER).nextRunAt)

        val unknown = OrderStateMachine.applyFailed(started, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN, retryAfter = secs(50)), writeSent = true, now, NO_JITTER)
        assertEquals(OrderState.RECONCILING, unknown.state)
        assertEquals(now.plusSeconds(50), unknown.nextRunAt)
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter gilt für den nicht lesbaren Istzustand nach ACCEPTED`() {
        val acted = order.copy(attempts = 2)
        assertEquals(now.plusSeconds(60), OrderStateMachine.mismatch(acted, readable = false, now, NO_JITTER, secs(60)).nextRunAt)
        assertEquals(now.plusSeconds(4), OrderStateMachine.mismatch(acted, readable = false, now, NO_JITTER, secs(2)).nextRunAt)
        assertEquals(now.plusSeconds(4), OrderStateMachine.mismatch(acted, readable = false, now, NO_JITTER).nextRunAt)
        assertEquals(now, OrderStateMachine.mismatch(acted, readable = true, now, NO_JITTER, secs(60)).nextRunAt, "lesbar: sofort, r gehört dem Fehler")
    }

    /**
     * @spec SPEC-210
     * @spec SPEC-138 Nr. 5
     */
    @Test
    fun `ein nicht lesbarer Istzustand zählt als lesende Wiederholung, im Sichtbarkeitsfenster wie außerhalb`() {
        val open = order.copy(attempts = 2, readRetries = 3, outcomeUnknown = true, visibleUntil = now.plusSeconds(300), leaseUntil = now.plusSeconds(100))
        val unreadable = OrderStateMachine.mismatch(open, readable = false, now, NO_JITTER, secs(60))
        assertNull(unreadable.leaseUntil, "der Übergang gibt die Lease frei")
        assertEquals(open.version + 1, unreadable.version)
        assertEquals(OrderState.RECONCILING, unreadable.state)
        assertTrue(unreadable.outcomeUnknown)
        assertEquals(4, unreadable.readRetries)
        assertEquals(2, unreadable.attempts)
        assertEquals(now.plusSeconds(60), unreadable.nextRunAt, "r des Ziels, nicht der Backoff des Fensters")

        val waiting = OrderStateMachine.mismatch(open, readable = true, now, NO_JITTER, secs(60))
        assertEquals(3, waiting.readRetries, "das Lesen im Fenster zählt nicht (SPEC-138 Nr. 5)")
        assertEquals(now.plusSeconds(2), waiting.nextRunAt)

        val closed = OrderStateMachine.mismatch(open.copy(visibleUntil = null), readable = false, now, NO_JITTER, secs(60))
        assertEquals(4, closed.readRetries)
        assertEquals(now.plusSeconds(60), closed.nextRunAt)
    }

    /**
     * @spec SPEC-210
     */
    @Test
    fun `die lesenden Wiederholungen eines nicht lesbaren Istzustands enden nach der Grenze in der Quarantäne`() {
        val before = order.copy(attempts = 1, outcomeUnknown = true, readRetries = ProvisioningLimits.MAX_READ_RETRIES - 1)
        val last = OrderStateMachine.mismatch(before, readable = false, now, NO_JITTER)
        assertEquals(OrderState.RECONCILING, last.state)
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES, last.readRetries)

        val exhausted = OrderStateMachine.mismatch(before.copy(readRetries = ProvisioningLimits.MAX_READ_RETRIES), readable = false, now, NO_JITTER)
        assertEquals(OrderState.QUARANTINED, exhausted.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, exhausted.lastReasonCode)
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES + 1, exhausted.readRetries)

        val readable = OrderStateMachine.mismatch(before.copy(readRetries = ProvisioningLimits.MAX_READ_RETRIES), readable = true, now, NO_JITTER)
        assertEquals(OrderState.RECONCILING, readable.state, "eine lesbare Abweichung zählt nicht gegen die lesenden Wiederholungen")
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES, readable.readRetries)
    }

    /**
     * @spec SPEC-119 Nr. 3
     */
    @Test
    fun `retryAfter ändert weder Versuchs- noch Lesezähler`() {
        val withR = OrderStateMachine.readFailed(order, retryable(secs(120)), now, NO_JITTER)
        val without = OrderStateMachine.readFailed(order, retryable(null), now, NO_JITTER)
        assertEquals(without.copy(nextRunAt = withR.nextRunAt), withR)
    }

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-165
     */
    @Test
    fun `unbekannter Ausgang nach einem Schreiben führt nach RECONCILING, die Versuche begrenzen`() {
        val started = OrderStateMachine.writeStarted(OrderStateMachine.claim(order, now))
        assertEquals(1, started.attempts)
        assertTrue(started.outcomeUnknown)

        val unknown = OrderStateMachine.applyFailed(started, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), writeSent = true, now, NO_JITTER)
        assertEquals(OrderState.RECONCILING, unknown.state)
        assertTrue(unknown.outcomeUnknown)

        val last = started.copy(attempts = ProvisioningLimits.MAX_ATTEMPTS)
        val exhausted = OrderStateMachine.applyFailed(last, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), writeSent = true, now, NO_JITTER)
        assertEquals(OrderState.QUARANTINED, exhausted.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, exhausted.lastReasonCode)
    }

    /**
     * @spec SPEC-119 Nr. 3
     */
    @Test
    fun `ein Fehler ohne gesendeten Aufruf zählt nicht als Versuch`() {
        val failed = OrderStateMachine.applyFailed(order, ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), writeSent = false, now, NO_JITTER)
        assertEquals(OrderState.RETRYABLE, failed.state)
        assertFalse(failed.outcomeUnknown)
        assertEquals(1, failed.readRetries)
        assertEquals(0, failed.attempts)
    }

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-139
     */
    @Test
    fun `dauerhafter Fehler und Mehrdeutigkeit gehen ohne Wiederholung in die Quarantäne`() {
        val permanent = OrderStateMachine.applyFailed(order, ConnectorFailure(ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS"), true, now, NO_JITTER)
        assertEquals(OrderState.QUARANTINED, permanent.state)
        assertEquals("INSUFFICIENT_RIGHTS", permanent.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, permanent.lastErrorCode)

        val ambiguous = OrderStateMachine.readFailed(order, ConnectorFailure(ErrorClass.AMBIGUOUS), now, NO_JITTER)
        assertEquals(OrderStateMachine.MATCH_AMBIGUOUS, ambiguous.lastReasonCode)
        assertNull(ambiguous.lastErrorCode)
    }

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-165
     */
    @Test
    fun `abweichender Istzustand nach dem letzten Versuch ist VERIFICATION_MISMATCH`() {
        val again = OrderStateMachine.mismatch(order.copy(attempts = 1), readable = true, now, NO_JITTER)
        assertEquals(OrderState.RECONCILING, again.state)
        assertEquals(now, again.nextRunAt)

        val last = OrderStateMachine.mismatch(order.copy(attempts = ProvisioningLimits.MAX_ATTEMPTS), readable = true, now, NO_JITTER)
        assertEquals(OrderState.QUARANTINED, last.state)
        assertEquals(OrderStateMachine.VERIFICATION_MISMATCH, last.lastReasonCode)
    }

    /**
     * @spec SPEC-451 Nr. 7
     */
    @Test
    fun `Auftrag und Zielvorgabe überstehen den Datensatz unverändert`() {
        val full = order.copy(
            desired = order.desired!!.copy(assignments = listOf(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("CLIENT_ROLE", "r", "app"))),
            leaseUntil = now,
            externalId = "x",
            verification = Verification(now, "x", listOf(TargetGrant("REALM_ROLE", "viewer"))),
        )
        val back = ProvisioningRecords.order(full.tenantId, ProvisioningRecords.record(full))
        assertEquals(full, back)
    }

    /**
     * @spec SPEC-138 Nr. 5
     */
    @Test
    fun `der nächste Lauf im Sichtbarkeitsfenster liest nach dem Backoff, spätestens am Ende des Fensters`() {
        val backoff = ProvisioningLimits.backoff(1, NO_JITTER)
        val long = OrderStateMachine.visibilityWait(order.copy(visibleUntil = now.plusSeconds(300)), now, NO_JITTER)
        assertEquals(now.plus(backoff), long.nextRunAt)
        val short = OrderStateMachine.visibilityWait(order.copy(visibleUntil = now.plusMillis(500)), now, NO_JITTER)
        assertEquals(now.plusMillis(500), short.nextRunAt, "nie hinter dem Ende des Fensters")
        assertEquals(OrderState.RECONCILING, short.state)
        assertTrue(short.outcomeUnknown)
    }

    private val lower = FixedRandom(0.0)
    private val upper = FixedRandom(1.0)

    /**
     * @spec SPEC-166
     */
    @Test
    fun `der Jitter liegt im Band ±20 % um den Backoff, am unteren Rand, in der Mitte und am oberen Rand`() {
        assertEquals(Duration.ofMillis(1_600), ProvisioningLimits.backoff(1, lower))
        assertEquals(Duration.ofMillis(2_000), ProvisioningLimits.backoff(1, NO_JITTER))
        assertEquals(Duration.ofMillis(2_400), ProvisioningLimits.backoff(1, upper))
        assertEquals(Duration.ofMillis(6_400), ProvisioningLimits.backoff(3, lower))
        assertEquals(Duration.ofMillis(8_000), ProvisioningLimits.backoff(3, NO_JITTER))
        assertEquals(Duration.ofMillis(9_600), ProvisioningLimits.backoff(3, upper))
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `die Höchstwartezeit gilt nach dem Jitter, auch wenn der Backoff darunter liegt`() {
        assertEquals(secs(300), ProvisioningLimits.backoff(8, upper), "256 s mit +20 % wären 307,2 s")
        assertEquals(Duration.ofMillis(204_800), ProvisioningLimits.backoff(8, lower))
        assertEquals(secs(300), ProvisioningLimits.backoff(9, upper), "Backoff auf der Höchstwartezeit, Jitter nach oben")
        assertEquals(secs(240), ProvisioningLimits.backoff(9, lower), "Jitter nach unten unterschreitet sie")
        assertEquals(secs(300), ProvisioningLimits.wait(8, null, upper))
        assertEquals(secs(300), ProvisioningLimits.wait(40, secs(1), upper))
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `retryAfter bekommt keinen Jitter, auch nicht mit der Quelle am Rand`() {
        assertEquals(secs(30), ProvisioningLimits.wait(2, secs(30), lower))
        assertEquals(secs(30), ProvisioningLimits.wait(2, secs(30), upper))
        assertEquals(Duration.ofMillis(7_500), ProvisioningLimits.wait(1, Duration.ofMillis(7_500), upper))
        assertEquals(Duration.ofMillis(4_800), ProvisioningLimits.wait(2, secs(1), upper), "r unter dem Band: der gejitterte Backoff")
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `liegt retryAfter im Jitter-Band, ist die Wartezeit das Maximum aus gejittertem Backoff und r`() {
        // Backoff 32 s, Band 25,6 s bis 38,4 s
        assertEquals(secs(30), ProvisioningLimits.wait(5, secs(30), lower), "r über dem unteren Rand: r")
        assertEquals(Duration.ofMillis(38_400), ProvisioningLimits.wait(5, secs(30), upper), "r unter dem oberen Rand: der Backoff")
        assertEquals(secs(35), ProvisioningLimits.wait(5, secs(35), NO_JITTER), "r über dem ungejitterten Backoff 32 s")
        assertEquals(secs(32), ProvisioningLimits.wait(5, secs(30), NO_JITTER), "r unter dem Backoff in der Mitte")
    }

    /**
     * @spec SPEC-166
     */
    @Test
    fun `die Quelle wirkt auf jede Wartezeit der Zustandsmaschine`() {
        val started = OrderStateMachine.writeStarted(order)
        assertEquals(now.plusMillis(1_600), OrderStateMachine.readFailed(order, retryable(null), now, lower).nextRunAt)
        assertEquals(now.plusMillis(2_400), OrderStateMachine.readFailed(order, retryable(null), now, upper).nextRunAt)
        assertEquals(now.plusMillis(1_600), OrderStateMachine.applyFailed(started, retryable(null), writeSent = true, now, lower).nextRunAt)
        assertEquals(now.plusMillis(2_400), OrderStateMachine.applyFailed(started, retryable(null), writeSent = true, now, upper).nextRunAt)
        val acted = started.copy(state = OrderState.RECONCILING)
        assertEquals(now.plusMillis(1_600), OrderStateMachine.mismatch(acted, readable = false, now, lower).nextRunAt)
        assertEquals(now.plusMillis(2_400), OrderStateMachine.mismatch(acted, readable = false, now, upper).nextRunAt)
    }

    /**
     * @spec SPEC-166
     * @spec SPEC-138 Nr. 5
     */
    @Test
    fun `im Sichtbarkeitsfenster läuft der Jitter mit, und das Ende des Fensters bleibt der Deckel`() {
        val open = order.copy(visibleUntil = now.plusSeconds(300))
        assertEquals(now.plusMillis(1_600), OrderStateMachine.visibilityWait(open, now, lower).nextRunAt)
        assertEquals(now.plusMillis(2_400), OrderStateMachine.visibilityWait(open, now, upper).nextRunAt)
        val closing = order.copy(visibleUntil = now.plusSeconds(2))
        assertEquals(now.plusMillis(1_600), OrderStateMachine.visibilityWait(closing, now, lower).nextRunAt, "vor dem Ende")
        assertEquals(now.plusSeconds(2), OrderStateMachine.visibilityWait(closing, now, upper).nextRunAt, "2,4 s lägen hinter dem Ende")
        val viaMismatch = OrderStateMachine.mismatch(closing.copy(attempts = 1), readable = true, now, upper)
        assertEquals(now.plusSeconds(2), viaMismatch.nextRunAt, "dasselbe über die Abweichung im Fenster")
    }

    @Test
    fun `die Abweichung im Sichtbarkeitsfenster wartet mit der gezogenen Frist aus der übergebenen Quelle`() {
        val source = FixedRandom(0.0)
        val waiting = OrderStateMachine.mismatch(order.copy(attempts = 1, visibleUntil = now.plusSeconds(300)), readable = true, now, source)
        assertEquals(now.plusMillis(1_600), waiting.nextRunAt)
        assertEquals(1, source.draws, "eine Ziehung aus der übergebenen Quelle, keine aus einer anderen")
    }
}
