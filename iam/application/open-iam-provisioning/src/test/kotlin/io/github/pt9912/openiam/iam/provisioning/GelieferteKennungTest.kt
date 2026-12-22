package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Antwort einer Anlage trifft ein, nachdem die Lease des anlegenden Workers endete und ein zweiter den Auftrag
 * übernahm. Das Ziel führt kein Kennzeichen: Allein die gelieferte Kennung belegt das Eigentum.
 */
class GelieferteKennungTest : ProvisioningFixture() {
    private lateinit var answer: () -> Unit

    init {
        target.ignoresMarker = true
    }

    /** Legt das Konto an und lässt den zweiten Worker laufen, bevor der erste die Antwort sieht. */
    private fun takeover(arrange: () -> Unit) {
        target.delayedAnswer = { deliver ->
            answer = deliver
            clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
            arrange()
            worker.runOnce()
        }
        assign()
        worker.runOnce()
    }

    /** Die Antwort trifft ein, sobald die Übernahme bestätigt ist und bevor der zweite Worker liest. */
    private fun answerAfterClaim() {
        uow.committed = {
            if (orders().single().leaseVersion == 2L) {
                uow.committed = {}
                answer()
            }
        }
    }

    /** Die Sicherheitssperre schreibt den Sollzustand `DISABLED`. */
    private fun hold() {
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
        reportChange()
    }

    private fun assertVerifiedAtOwnAccount() {
        val order = orders().last()
        assertEquals(OrderState.VERIFIED, order.state, order.lastReasonCode)
        val own = target.users.values.single()
        assertEquals(own.id, pair().externalId)
        assertEquals(TypedValue.Text(own.id), account()!!.properties["external_id"])
    }

    /** @spec SPEC-365 Nr. 3 a) Antwort nach der Übernahme vor dem ersten Lesen */
    @Test
    fun `K-1 die Antwort nach der Übernahme belegt das Konto für den zweiten Worker`() {
        takeover(::answerAfterClaim)

        assertVerifiedAtOwnAccount()
        assertEquals(setOf("viewer"), roles())
    }

    /** @spec SPEC-365 Nr. 3 a) Antwort während des Lesens des zweiten Workers */
    @Test
    fun `K-2 die Antwort während des ersten Lesens belegt das Konto`() {
        takeover {
            target.onRead = {
                target.onRead = {}
                answer()
            }
        }

        assertVerifiedAtOwnAccount()
    }

    /** @spec SPEC-365 Nr. 3 a) Antwort nach dem Ende des zweiten Auftrags */
    @Test
    fun `K-3 nach dem Ende des zweiten Auftrags wirkt die Sperre am eigenen Konto`() {
        takeover {}
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, orders().single().lastReasonCode, "ohne Antwort kein Nachweis")
        answer()

        hold()
        worker.runOnce()

        assertVerifiedAtOwnAccount()
        assertFalse(target.users.values.single().enabled)
    }

    /** @spec SPEC-319 Nr. 6 das erste Aktivieren steht ab der gemeldeten Anlage aus, auch nach der Übernahme */
    @Test
    fun `K-4 an Active Directory bleibt das erste Aktivieren nach der späten Antwort offen`() {
        target.targetType = ACTIVE_DIRECTORY

        var before = 0
        takeover {
            before = target.read.size
            answerAfterClaim()
        }

        assertTrue(pair().activationPending)
        assertEquals(true, target.read[before].activationPending, "schon das erste Lesen des zweiten Workers")
        assertTrue(target.read.drop(before).all { it.activationPending == true })
        assertVerifiedAtOwnAccount()
        assertFalse(target.users.values.single().enabled, "der Auftrag aktiviert nicht")
        assertEquals(TypedValue.Bool(true), account()!!.properties["activation_pending"])
    }

    /** @spec SPEC-319 Nr. 6 a) Ende mit dem verifizierten Deaktivieren, auch vor einer weiteren Meldung der Anlage */
    @Test
    fun `K-5 das verifizierte Deaktivieren beendet das ausstehende Aktivieren dauerhaft`() {
        target.targetType = ACTIVE_DIRECTORY
        takeover(::answerAfterClaim)
        hold()
        worker.runOnce()
        assertVerifiedAtOwnAccount()
        assertFalse(pair().activationPending)
        assertEquals(TypedValue.Bool(false), account()!!.properties["activation_pending"])

        answer()

        assertFalse(pair().activationPending)
    }

    /** @spec SPEC-319 Nr. 6 allein Active Directory führt das ausstehende Aktivieren */
    @Test
    fun `K-6 ein anderes Ziel führt kein ausstehendes Aktivieren`() {
        takeover(::answerAfterClaim)

        assertFalse(pair().activationPending)
        assertTrue(target.read.all { it.activationPending == null })
        assertVerifiedAtOwnAccount()
        assertNull(account()!!.properties["activation_pending"])
    }

    /** @spec SPEC-365 Nr. 3 a) der Nachweis gilt allein dem Objekt mit der gelieferten Kennung */
    @Test
    fun `K-7 ein fremdes Konto mit gleichem Abgleichswert ist durch die gelieferte Kennung nicht belegt`() {
        takeover {
            answerAfterClaim()
            val own = target.users.values.single()
            target.users.clear()
            target.users["fremd"] = own.copy(id = "fremd")
        }

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertNull(account())
    }

    /** @spec SPEC-319 Nr. 6 ein Paar des Bestands ohne Angabe führt kein ausstehendes Aktivieren */
    @Test
    fun `K-8 ein Paar ohne Angabe gilt als nicht ausstehend`() {
        val pair = TargetPair("ziel", identity, ACTIVE_DIRECTORY, 1, "id", 1)
        val stored = ProvisioningRecords.record(pair)

        val read = ProvisioningRecords.pair(Record(stored.fields + ("activation_pending" to null)))

        assertEquals(pair, read)
    }

    private companion object {
        const val ACTIVE_DIRECTORY = "active-directory"
    }
}
