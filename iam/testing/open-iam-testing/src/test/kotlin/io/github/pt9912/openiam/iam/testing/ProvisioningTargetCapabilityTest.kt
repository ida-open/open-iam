package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.Verdict
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.testing.memory.TargetDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/**
 * Fähigkeitskennzeichen von `provisioning-target`: `uniqueMatchKey` verlangt in `TGT-CT-01` genau
 * einen Treffer ohne `failure`, `targetDerivedReasonCode` im sechsten Fall von `TGT-CT-14` einen nicht leeren
 * `reasonCode` des Ziels statt dem der Fixture. Ohne Kennzeichen gelten die Fälle wie für das Double.
 *
 * @spec SPEC-450 Nr. 10 Fähigkeiten des Ziels im Aufbau der Fälle
 */
class ProvisioningTargetCapabilityTest {
    /** Hülle um das Double, die das Ergebnis von `readState` bzw. `apply` umformt. */
    private class Hull(
        private val inner: ProvisioningTarget,
        private val read: (TargetState) -> TargetState = { it },
        private val applied: (ProvisioningResult) -> ProvisioningResult = { it },
    ) : ProvisioningTarget by inner {
        override fun readState(target: TargetRef, obj: TargetObject) = read(inner.readState(target, obj))

        override fun apply(command: ProvisioningCommand, session: ApplySession) = applied(inner.apply(command, session))
    }

    private fun ContractReport.red() = failures.map { it.fixtureId }.toSet()

    /**
     * @spec SPEC-299 Nr. 2 d) (1)
     * @spec TGT-CT-01
     */
    @Test
    fun `nach dem Seitenfehler ist das Ziel auch bei verletztem Orakel wieder lesbar`() {
        val passed = MemoryContracts.target().cases.single { it.fixtureId == "TGT-CT-01" }
        assertEquals(Verdict.PASS, passed.verdict, passed.detail)
        val failed = MemoryContracts.target(TargetDefect.READ_ERROR_SWALLOWED).failures.single {
            it.fixtureId == "TGT-CT-01"
        }
        assertFalse(failed.detail.orEmpty().contains("Testinstanz"), failed.detail)
    }

    @Test
    fun `mit beiden Kennzeichen besteht das Double alle Faelle`() {
        MemoryContracts.target(uniqueMatchKey = true, targetDerivedReasonCode = true).assertPassed()
    }

    /**
     * Die Reihenfolge der Entzüge untereinander ist am Port frei: Auch ein Ziel, das erst die Zuordnungen entzieht und
     * zuletzt deaktiviert, besteht alle Fälle.
     *
     * @spec TGT-CT-14 unabhängig von der Reihenfolge der Entzüge
     * @spec SPEC-450 Nr. 6 f)
     */
    @Test
    fun `ein Double, das nach den Entzuegen deaktiviert, besteht alle Faelle`() {
        MemoryContracts.target(deactivatesLast = true).assertPassed()
    }

    /** @spec TGT-CT-01 mit uniqueMatchKey */
    @Test
    fun `mit uniqueMatchKey faerbt ein zweiter Treffer bei zwei Objekten im Ziel TGT-CT-01 rot`() {
        val report = MemoryContracts.target(uniqueMatchKey = true, wrap = { inner, fixture ->
            Hull(inner, read = { state ->
                val seen = state.matches.map { it.externalId }.toSet()
                val others = fixture.objects().filter { it.externalId !in seen }
                if (fixture.objects().size != 2 || state.matches.size != 1) state
                else state.copy(matches = state.matches +
                    others.map { state.matches[0].copy(externalId = it.externalId) })
            })
        })

        assertEquals(setOf("TGT-CT-01"), report.red())
    }

    /** @spec TGT-CT-01 mit uniqueMatchKey */
    @Test
    fun `mit uniqueMatchKey faerbt ein Treffer mit failure bei zwei Objekten im Ziel TGT-CT-01 rot`() {
        val report = MemoryContracts.target(uniqueMatchKey = true, wrap = { inner, fixture ->
            Hull(inner, read = { state ->
                if (fixture.objects().size != 2 || state.matches.isEmpty()) state
                else state.copy(failure = ConnectorFailure(ConnectorFailure.ErrorClass.AMBIGUOUS, "MATCH_AMBIGUOUS"))
            })
        })

        assertEquals(setOf("TGT-CT-01"), report.red())
    }

    /** @spec TGT-CT-01 ohne uniqueMatchKey */
    @Test
    fun `ohne uniqueMatchKey bleibt der Fall mit zwei Treffern und rot bei AMBIGUOUS`() {
        assertEquals(setOf("TGT-CT-01"), MemoryContracts.target(TargetDefect.READ_AMBIGUOUS_WITH_FAILURE).red())
    }

    /** @spec TGT-CT-14 sechster Fall, mit targetDerivedReasonCode */
    @Test
    fun `mit targetDerivedReasonCode besteht ein eigener reasonCode des Ziels, ohne nicht`() {
        val own = { inner: ProvisioningTarget, _: TargetFixture ->
            Hull(inner, applied = { result ->
                result.copy(rejectedRevocations = result.rejectedRevocations?.map { it.copy(reasonCode = "EIGEN") })
            })
        }

        MemoryContracts.target(targetDerivedReasonCode = true, wrap = own).assertPassed()
        assertEquals(setOf("TGT-CT-14"), MemoryContracts.target(wrap = own).red())
    }

    /** @spec TGT-CT-14 sechster Fall, mit targetDerivedReasonCode */
    @Test
    fun `mit targetDerivedReasonCode faerbt ein leerer reasonCode TGT-CT-14 rot`() {
        val report = MemoryContracts.target(TargetDefect.REJECTED_WITHOUT_REASON, targetDerivedReasonCode = true)

        assertEquals(setOf("TGT-CT-14"), report.red())
    }

    /** @spec TGT-CT-14 sechster Fall, mit targetDerivedReasonCode */
    @Test
    fun `mit targetDerivedReasonCode faerbt eine Abweisung ohne grant TGT-CT-14 rot`() {
        val report = MemoryContracts.target(TargetDefect.REJECTED_WITHOUT_GRANT, targetDerivedReasonCode = true)

        assertEquals(setOf("TGT-CT-14"), report.red())
    }
}
