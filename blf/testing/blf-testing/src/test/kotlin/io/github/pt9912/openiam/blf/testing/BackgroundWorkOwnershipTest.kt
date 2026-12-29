package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryBackgroundWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Szenarien von `BackgroundWorkPort` laufen je Umsetzung (Spalte „Umsetzung“ der Tabelle): Jede Umsetzung,
 * die allein ihre Arbeit führt, besteht sie, ohne dass eine Arbeit des Kerns vorausgesetzt ist.
 *
 * @spec SPEC-486 Nr. 4
 */
class BackgroundWorkOwnershipTest {
    private fun runFor(owned: Set<BackgroundWork>) =
        BackgroundWorkScenarios.run("memory-owned") {
            val port = MemoryBackgroundWork(null, owned)
            val fixture = if (BackgroundWork.ISSUER_REJECTION_SUMMARY in owned) port
            else object : BackgroundWorkFixture by port {}
            BackgroundWorkSubject(port, fixture)
        }

    @Test
    fun `die Umsetzung der Prozess-Engine besteht die Szenarien mit ihrer Arbeit`() {
        runFor(MemoryBackgroundWork.PROCESS_WORK).assertPassed()
    }

    @Test
    fun `die Umsetzung der Sicherheit besteht die Szenarien mit ihrer Arbeit`() {
        runFor(MemoryBackgroundWork.SECURITY_WORK).assertPassed()
    }

    @Test
    fun `BGW-SC-04 weist die fehlende Fixture für den Schlüsselabgleich aus`() {
        val coverage = BackgroundWorkScenarios.run("memory-no-reconciliation-fixture") {
            val port = MemoryBackgroundWork(null, MemoryBackgroundWork.SECURITY_WORK)
            val fixture = object : IssuerRejectionSummaryFixture by port {}
            BackgroundWorkSubject(port, fixture)
        }
        coverage.assertPassed()
        val omitted = coverage.cases.single { it.fixtureId == "BGW-SC-04" }.partial.orEmpty()
        assertTrue("Schlüsselabgleich bleibt ungeprüft" in omitted)
        val observed = runFor(MemoryBackgroundWork.SECURITY_WORK).cases.single { it.fixtureId == "BGW-SC-04" }
        assertFalse("Schlüsselabgleich bleibt ungeprüft" in observed.partial.orEmpty())
    }

    @Test
    fun `die Umsetzung der Engine besteht die Szenarien mit ihrer Arbeit`() {
        runFor(MemoryBackgroundWork.KERNEL_WORK - MemoryBackgroundWork.SECURITY_WORK).assertPassed()
    }

    @Test
    fun `allein die Szenarien zur Mandantenarbeit nennen deren Fehlen`() {
        assertInstallationCoverage(runFor(setOf(BackgroundWork.ISSUER_REJECTION_SUMMARY)))
        for (owned in listOf(MemoryBackgroundWork.SECURITY_WORK, MemoryBackgroundWork.PROCESS_WORK)) {
            val report = runFor(owned)
            report.assertPassed()
            assertTrue(report.cases.none { "Keine Mandantenarbeit" in it.partial.orEmpty() })
        }
    }
}

internal fun assertInstallationCoverage(report: ContractReport) {
    report.assertPassed()
    assertEquals((1..9).map { "BGW-SC-0$it" }, report.cases.map { it.fixtureId })
    assertEquals(
        listOf(3, 4, 6, 7, 9).map { "BGW-SC-0$it" },
        report.cases.filter { "Keine Mandantenarbeit" in it.partial.orEmpty() }.map { it.fixtureId },
    )
}
