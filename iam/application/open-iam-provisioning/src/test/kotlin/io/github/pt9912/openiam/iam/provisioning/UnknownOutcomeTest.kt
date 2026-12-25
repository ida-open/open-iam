package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration

private const val VIEWER = "revoke:REALM_ROLE:viewer"

/**
 * Ein frischer Aufbau je Lauf: Das verwaltete Konto `u-1` trägt `viewer` und [other], und der Auftrag 1 entzieht beide, in
 * der Reihenfolge ihrer Namen. `viewer` ist das Recht, das die Rolle `reports.read` wieder erteilt.
 */
private class RevokingWorld(val other: String, window: Duration? = null) : ProvisioningFixture() {
    private val own = binding.copy(
        mapping = mapping.copy(positiveList = mapping.positiveList + TargetGrant("REALM_ROLE", "writer")), visibilityWindow = window,
    )
    private val ownProcessor = OrderProcessor(uow, records, objects, relations, listOf(own), clock, audit, activeTenants(tenant), counters,
        random = NO_JITTER, standCauses = objects.standCauses)
    val ziel get() = target
    val otherKey = "revoke:REALM_ROLE:$other"

    init {
        managed()
        target.users.getValue("u-1").roles += setOf("viewer", other)
        reportChange()
    }

    fun run() = ownProcessor.runProvisioning(tenant)

    fun states() = orders().map { it.state }

    fun first() = orders().first()

    fun held() = roles()

    /** Eine neue Sollversion erteilt `viewer` wieder. */
    fun grantAgain() = assign()

    fun advance(duration: Duration) = clock.advance(duration)

    /** Der Entzug von `viewer` geht unbekannt aus und wirkt erst nach [late]; der andere scheitert mit [otherClass]. */
    fun viewerUnknown(late: Duration?, otherClass: ErrorClass? = null) {
        ziel.failOn[VIEWER] = ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN)
        late?.let { ziel.lateEffects[VIEWER] = it }
        otherClass?.let { ziel.failOn[otherKey] = ConnectorFailure(it) }
    }
}

/**
 * Pflichtfälle am Auftrag zu einem Entzug mit unbekanntem Ausgang neben einem vorübergehenden Fehler, zu `STOPPED` nach und
 * ohne gesendeten Aufruf und zu einer neuen Sollversion, bevor der Entzug wirkt, gegen das Ziel-Double.
 */
class UnknownOutcomeTest {
    /** Nach dieser Dauer ist der Rest der Lease kleiner als das Schreibbudget, die Lease läuft noch. */
    private val almostExpired = ProvisioningLimits.LEASE.minus(Duration.ofSeconds(20))

    private val backoff = ProvisioningLimits.backoff(1, NO_JITTER)

    /** Mit `editor` geht der Entzug mit unbekanntem Ausgang als zweiter hinaus, mit `writer` als erster. */
    private val bothOrders = listOf("editor", "writer")

    private fun RevokingWorld.assertOpen(what: String) {
        assertEquals(OrderState.RECONCILING, first().state, what)
        assertTrue(first().outcomeUnknown, what)
        assertEquals(1, first().attempts, what)
    }

    /**
     * Von zwei Entzügen geht einer vorübergehend, der andere mit unbekanntem Ausgang aus, in beiden Reihenfolgen: Der Auftrag
     * wartet mit unbekanntem Ausgang auf das Lesen.
     *
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge am Auftrag
     */
    @Test
    fun `gehen zwei Entzüge vorübergehend und unbekannt aus, bleibt der Ausgang des Auftrags in beiden Reihenfolgen unbekannt`() {
        for (other in bothOrders) RevokingWorld(other).run {
            viewerUnknown(late = null, ErrorClass.RETRYABLE)

            run()

            assertEquals(setOf("write:$VIEWER", "write:$otherKey"), ziel.calls.filter { it != "read" }.toSet(), "beide gesendet")
            assertOpen(other)
        }
    }

    /**
     * Der Entzug von `viewer` geht neben einem vorübergehenden Fehler mit unbekanntem Ausgang aus und wirkt verspätet; davor
     * erteilt eine neue Sollversion `viewer` wieder. Der neue Auftrag wartet, bis das Lesen den früheren klärt, danach ordnet
     * er zu. Mit Sichtbarkeitsfenster klärt erst das Lesen nach dem Fenster.
     *
     * @spec SPEC-225 Nr. 3 b)
     * @spec SPEC-138 Nr. 5
     */
    @Test
    fun `wirkt ein Entzug mit unbekanntem Ausgang erst nach der neuen Sollversion, besteht das wieder erteilte Recht am Schluss`() {
        for (other in bothOrders) for (window in listOf(null, Duration.ofSeconds(300))) RevokingWorld(other, window).run {
            viewerUnknown(late = if (window == null) Duration.ofMillis(1) else Duration.ofSeconds(60), ErrorClass.RETRYABLE)
            run()
            ziel.failOn.clear()
            grantAgain()

            grantedAfterClarification("$other, Fenster $window", window)
        }
    }

    /** Der jüngere Auftrag wartet auf die Klärung des früheren, ordnet danach `viewer` zu und endet `VERIFIED`. */
    private fun RevokingWorld.grantedAfterClarification(what: String, window: Duration?) {
        val sent = ziel.writes
        run()
        assertEquals(listOf(OrderState.RECONCILING, OrderState.PENDING), states(), "$what: der jüngere wartet")
        advance(backoff)
        if (window != null) {
            run()
            assertEquals(listOf(OrderState.RECONCILING, OrderState.PENDING), states(), "$what: im Fenster nicht geklärt")
            advance(window)
        }
        assertEquals(sent, ziel.writes, "$what: kein Aufruf vor der Klärung")
        assertGranted(what)
    }

    /** Die nächsten Läufe klären den früheren Auftrag und ordnen `viewer` zu. */
    private fun RevokingWorld.assertGranted(what: String) {
        repeat(3) { run() }

        assertEquals(listOf(OrderState.DISCARDED, OrderState.VERIFIED), states(), what)
        assertEquals(OrderStateMachine.SUPERSEDED, first().lastReasonCode, what)
        assertEquals(setOf("viewer"), held(), "$what: das wieder erteilte Recht besteht")
        assertTrue("write:assign:REALM_ROLE:viewer" in ziel.calls, "$what: der jüngere ordnet zu")
    }

    /**
     * Nach dem ersten Entzug mit unbekanntem Ausgang reicht die Lease für keinen weiteren Aufruf: `STOPPED`, mit und ohne
     * Angabe des Ausgangs in `failure`. Der Auftrag bleibt mit unbekanntem Ausgang offen, der nächste Lauf liest zuerst.
     *
     * @spec SPEC-450 Nr. 6 b) STOPPED am Auftrag
     * @spec SPEC-450 Nr. 6 g)
     */
    @Test
    fun `STOPPED nach einem Entzug mit unbekanntem Ausgang lässt den Auftrag offen, der nächste Lauf liest zuerst`() {
        for (named in listOf(true, false)) RevokingWorld("writer").run {
            viewerUnknown(late = null)
            ziel.stoppedNamesUnknown = named
            ziel.afterCall = { advance(almostExpired) }

            run()

            assertEquals(listOf("read", "write:$VIEWER"), ziel.calls, "STOP vor dem zweiten Entzug")
            assertOpen("failure genannt: $named")
            ziel.failOn.clear()
            ziel.afterCall = {}
            ziel.calls.clear()
            run()
            assertEquals(listOf("read", "write:$VIEWER", "write:$otherKey"), ziel.calls.take(3), "zuerst gelesen")
            assertEquals(OrderState.VERIFIED, first().state)
        }
    }

    /**
     * Die neue Sollversion entsteht zwischen zwei Entzügen, der erste endete mit unbekanntem Ausgang: Kein weiterer Aufruf
     * geht hinaus, der Auftrag bleibt offen, bis das Lesen ihn klärt, und das wieder erteilte Recht besteht am Schluss.
     *
     * @spec SPEC-450 Nr. 6 b) STOP bei überholter desiredVersion
     * @spec SPEC-225 Nr. 3 b)
     */
    @Test
    fun `eine neue Sollversion zwischen zwei Entzügen verwirft den Auftrag erst nach dem klärenden Lesen`() {
        for (window in listOf(null, Duration.ofSeconds(300))) RevokingWorld("writer", window).run {
            viewerUnknown(late = if (window == null) Duration.ofMillis(1) else Duration.ofSeconds(60))
            ziel.afterCall = {
                ziel.afterCall = {}
                grantAgain()
            }

            run()

            assertEquals(listOf("read", "write:$VIEWER"), ziel.calls.take(2))
            assertTrue("write:$otherKey" !in ziel.calls, "kein weiterer Entzug des überholten Auftrags")
            assertOpen("Fenster $window")
            ziel.failOn.clear()
            advance(Duration.ofMillis(1))
            if (window != null) {
                run()
                assertEquals(listOf(OrderState.RECONCILING, OrderState.PENDING), states(), "im Fenster nicht geklärt")
                advance(window)
            }
            assertGranted("Fenster $window")
        }
    }

    /**
     * `STOP` vor dem ersten schreibenden Aufruf: Der Auftrag wird wiederholt, ohne unbekannten Ausgang und ohne gezählten
     * Versuch.
     *
     * @spec SPEC-450 Nr. 6 g) STOPPED ohne gesendeten Aufruf
     */
    @Test
    fun `STOPPED vor dem ersten schreibenden Aufruf zählt keinen Versuch und lässt keinen unbekannten Ausgang`() {
        RevokingWorld("writer").run {
            ziel.onApply = { advance(almostExpired) }

            run()

            assertEquals(listOf("read"), ziel.calls)
            assertEquals(OrderState.RETRYABLE to false, first().state to first().outcomeUnknown)
            assertEquals(0, first().attempts)
        }
    }

    /**
     * Eine Ausnehmung entsteht nach dem ersten Entzug, der mit unbekanntem Ausgang endete: Der Auftrag bleibt offen und endet
     * nicht mit dem Grund der Ausnehmung, bevor er liest.
     *
     * @spec SPEC-450 Nr. 6 b) STOPPED am Auftrag
     * @spec SPEC-450 Nr. 6 g)
     */
    @Test
    fun `eine Ausnehmung nach einem Entzug mit unbekanntem Ausgang beendet den Auftrag nicht vor dem Lesen`() {
        ExemptionWorld().run {
            given(ExemptionWrite("Entzug", TargetObjectState.DISABLED, emptyList()) { true })
            target().failOn["disable"] = ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN)
            target().afterCall = {
                target().afterCall = {}
                exempt("u-1", match = null, comparison = null)
            }

            run()

            assertEquals(listOf("read", "write:disable"), target().calls)
            assertEquals(OrderState.RECONCILING to true, only().state to only().outcomeUnknown)
            assertEquals(null, only().lastReasonCode)
        }
    }
}
