package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState.ACTIVE
import io.github.pt9912.openiam.iam.api.TargetObjectState.DELETED
import io.github.pt9912.openiam.iam.api.TargetObjectState.DISABLED
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Das verwaltete Konto fehlt im Ziel: Ausgang des Auftrags und Meldung `ACCOUNT_MISSING` (SPEC-450 Nr. 2 g)), mit und
 * ohne ein ausgenommenes Konto gleichen Abgleichswerts.
 */
class VerschwundenesKontoTest {
    /**
     * A-15: Ist das verwaltete Konto verschwunden und trägt ein ausgenommenes seinen Abgleichswert, endet die Sperre
     * ohne Schreiben `VERIFIED` und meldet beide Konten mit ihren Suchwerten; `ACTIVE` ist an ihm `SCOPE_VIOLATION`.
     *
     * @spec SPEC-450 Nr. 2 g) (1) und (2) · SPEC-365 Nr. 2 · SPEC-123 g)
     */
    @Test
    fun `A-15 die Sperre eines verschwundenen Kontos berührt das ausgenommene nicht`() {
        listOf(DISABLED, DELETED).forEach { state ->
            ExemptionWorld().run {
                sameValue()
                pair("u-1")
                order(state, emptyList())
                settled(OrderState.VERIFIED, null, state.name)
                noWrite()
                assertEquals(ExemptionWorld.FOREIGN, target().users["u-9"])
                assertEquals(listOf(missing(accountRef = ref("u-1"), found = true, foundAccountRef = ref("u-9"))), drifts())
            }
        }
        ExemptionWorld().run {
            sameValue()
            pair("u-1")
            order(ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer")))
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertEquals(emptyList<Drift>(), drifts())
        }
    }

    /**
     * Ohne ein anderes Konto an seiner Stelle meldet die Sperre das verschwundene Konto, das Löschen nicht; das
     * `account` führt nach der Sperre `DISABLED`.
     *
     * @spec SPEC-450 Nr. 2 g) (1) · SPEC-123 g)
     */
    @Test
    fun `ein verschwundenes Konto ohne ein anderes meldet allein die Sperre`() {
        ExemptionWorld().run {
            pair("u-1")
            order(DISABLED, emptyList())
            settled(OrderState.VERIFIED, null)
            noWrite()
            assertEquals("DISABLED", accountState())
            assertEquals(listOf(missing(accountRef = ref("u-1"), found = false)), drifts())
        }
        ExemptionWorld().run {
            pair("u-1")
            order(DELETED, emptyList())
            settled(OrderState.VERIFIED, null)
            noWrite()
            assertEquals(emptyList<Drift>(), drifts())
        }
    }

    /**
     * Ohne verfügbaren Suchschlüssel entsteht die Meldung ohne Suchwerte.
     *
     * @spec SPEC-123 g)
     */
    @Test
    fun `die Meldung des verschwundenen Kontos entsteht ohne Suchschlüssel`() {
        listOf<ExemptionWorld.() -> Unit>({ keys.available = false }, { use(null) }).forEach { without ->
            ExemptionWorld().run {
                without()
                target().users["u-9"] = ExemptionWorld.FOREIGN
                pair("u-1")
                order(DISABLED, emptyList())
                settled(OrderState.VERIFIED, null)
                assertEquals(listOf(missing(accountRef = null, found = true)), drifts())
            }
        }
    }

    /**
     * Scheitert das Anfügen der Meldung, sind weder `VERIFIED` noch das `account` geschrieben; der nächste Versuch
     * schreibt beides mit genau einer Meldung.
     *
     * @spec SPEC-450 Nr. 2 g) (1) · SPEC-253 Nr. 10 c)
     */
    @Test
    fun `die Meldung des verschwundenen Kontos steht in der Transaktion von VERIFIED`() = ExemptionWorld().run {
        sameValue()
        pair("u-1")
        order(DISABLED, emptyList())
        failDrift(true)
        run()
        assertEquals(OrderState.RETRYABLE, only().state)
        assertNull(accountState())
        assertEquals(0, events())
        failDrift(false)
        settled(OrderState.VERIFIED, null)
        assertEquals("DISABLED", accountState())
        assertEquals(1, drifts().size)
    }
}
