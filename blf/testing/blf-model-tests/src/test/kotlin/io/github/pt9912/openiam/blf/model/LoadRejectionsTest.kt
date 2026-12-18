package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Vermerk der Abweisungen eines Ladevertrags je Vorgang im Faden. */
class LoadRejectionsTest {
    private val stand = RejectedStand("paket", "1", "sha256:" + "0".repeat(64))

    private fun rulesRejected(): RejectedRulePackageLoad = assertThrows {
        LoadRejections.rules { throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) }
    }

    private fun modelRejected(): RejectedModelLoad = assertThrows {
        LoadRejections.model { throw RejectedModelLoad(stand, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH) }
    }

    /**
     * Nach dem Ende eines Vorgangs ist im Faden nichts mehr vermerkt: weder die Abweisung des beendeten Vorgangs, auch
     * nach einem Ende durch eine Ausnahme, noch eine Abweisung eines Ladevertrags außerhalb jedes Vorgangs.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     */
    @Test
    fun `nach dem Vorgang ist nichts mehr vermerkt`() {
        val ended = LoadRejections.within { rulesRejected().also { assertTrue(LoadRejections.noted(it)) } }
        assertFalse(LoadRejections.noted(ended))

        var thrown: RejectedModelLoad? = null
        val escaped = assertThrows<RejectedModelLoad> {
            LoadRejections.within { throw modelRejected().also { thrown = it } }
        }
        assertSame(thrown, escaped)
        assertFalse(LoadRejections.noted(escaped))

        val outside = rulesRejected()
        assertFalse(LoadRejections.noted(outside))
        LoadRejections.within { assertFalse(LoadRejections.noted(outside) || LoadRejections.noted(ended)) }
    }

    /**
     * Ein schon offener Vorgang schließt einen inneren ein: Nach dem inneren Vorgang trägt der äußere den Vermerk
     * seiner eigenen Abweisung weiter und kennt auch die Abweisung aus dem inneren. Eine gleichartige Ausnahme, die
     * kein Ladevertrag geworfen hat, ist nicht vermerkt.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     */
    @Test
    fun `ein offener Vorgang schliesst den inneren ein`() {
        LoadRejections.within {
            val own = rulesRejected()
            val inner = LoadRejections.within { modelRejected() }
            assertTrue(LoadRejections.noted(own), "eigene Abweisung des äußeren Vorgangs")
            assertTrue(LoadRejections.noted(inner), "Abweisung aus dem inneren Vorgang")
            val foreign: BlfException = RejectedModelLoad(stand, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)
            assertFalse(LoadRejections.noted(foreign))
        }
    }
}
