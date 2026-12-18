package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ISSUER
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Ausnahmen eines anderen Vertrags als der Prüfung beim Laden in der Prüfung einer Aktivierung. */
class FremderVertragInDerAktivierungTest {
    private val fixture = CatalogFixture()
    private val catalog = fixture.catalog()

    private fun submit(file: ByteArray = fixture.pkg()) =
        catalog.submit(fixture.context(), file, fixture.approval(file, fixture.author, fixture.approver)).stand

    private fun activate(stand: RuleStand) =
        catalog.activate(fixture.context(), stand.packageId, stand.version, stand.digest)

    private fun active() = fixture.read { tx -> catalog.activeStands(tx, fixture.tenant) }

    /** Aktiver Stand `anzeige` 1 und ein entgegengenommener Stand 2. */
    private fun second(): Pair<RuleStand, RuleStand> {
        val first = submit()
        activate(first)
        return first to submit(fixture.pkg(version = "2"))
    }

    /**
     * Wirft das Lesen der aktiven Stände in der Prüfung der Aktivierung eine Abweisung beim Laden eines anderen Stands,
     * eine `BlfException` oder eine `IllegalArgumentException`, ist das kein Ladevorgang. Die `BlfException`-Typen
     * weisen die Aktivierung mit ihrem Code ab, und das Ereignis `REJECTED` nennt den Aufrufer, diesen Code und keinen
     * Übergang; die `IllegalArgumentException` erreicht den Aufrufer unverändert ohne Ereignis. Der aktive Stand bleibt.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-041 e) Abweisung mit Ereignis REJECTED
     * @spec SPEC-041 h)
     */
    @Test
    fun `Ausnahme eines anderen Vertrags in der Pruefung der Aktivierung ist kein Ladevorgang`() {
        val (first, next) = second()
        val foreign = RejectedStand("fremd", "9", "sha256:" + "1".repeat(64))
        val failures = listOf(
            RejectedRulePackageLoad(foreign, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH),
            RejectedModelLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
        )
        val caller = fixture.context()
        for (failure in failures) {
            fixture.records.failure = { operation, table -> failure.takeIf { operation == "find" && table == "blf_rule_package_state" } }
            val before = fixture.audit.size
            val thrown = assertThrows<BlfException> {
                catalog.activate(caller, next.packageId, next.version, next.digest)
            }
            fixture.records.failure = { _, _ -> null }
            assertEquals(failure.code, thrown.code)
            assertFalse(thrown is RejectedRulePackageLoad || thrown is RejectedModelLoad, "${failure::class.simpleName}")
            val event = fixture.audit.drop(before).single()
            assertEquals("REJECTED" to failure.code.name, event.outcome to event.reasonCode)
            assertEquals(Actor(ISSUER, caller.principalId), event.actor)
            assertNull(event.ruleApproval, "${failure::class.simpleName}")
        }
        val unreadable = IllegalArgumentException("Zustand unlesbar")
        fixture.records.failure = { operation, table -> unreadable.takeIf { operation == "find" && table == "blf_rule_package_state" } }
        val before = fixture.audit.size
        assertSame(unreadable, assertThrows<IllegalArgumentException> { activate(next) })
        fixture.records.failure = { _, _ -> null }
        assertEquals(before, fixture.audit.size)
        assertEquals(listOf(first), active())
    }
}
