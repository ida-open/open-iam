package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.ModuleScopeFault
import io.github.pt9912.openiam.blf.testing.memory.ModuleScopeViolation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/** Jede Scope-Probe hält die Abweisung vor Datenzugriff an ihrer Operation. */
class ModuleScopeViolationTest {
    private data class Probe(val portId: String, val operation: String, val label: String)

    private val probes = listOf(
        Probe(RightsChangeGuardContract.PORT_ID, "guard.open", "open mit abweichendem Mandanten"),
        Probe(RightsChangeGuardContract.PORT_ID, "guard.checkObject", "check mit fremdem Objekt"),
        Probe(RightsChangeGuardContract.PORT_ID, "guard.checkHandle", "check mit Handle eines anderen Geltungsraums"),
        Probe(PolicyModelCompilerContract.PORT_ID, "compiler.check", "check mit abweichendem Geltungsraum"),
        Probe(PolicyModelCompilerContract.PORT_ID, "compiler.checkCandidate", "checkCandidate mit abweichendem Geltungsraum"),
        Probe(CalculatedValuePreviewContract.PORT_ID, "preview.preview", "preview mit abweichendem Mandanten"),
        Probe(CalculatedValuePreviewContract.PORT_ID, "preview.object", "preview mit fremdem Objekt"),
        Probe(EffectiveRoleSourceContract.PORT_ID, "roles.effective", "effective mit abweichendem Mandanten"),
        Probe(EffectiveRoleSourceContract.PORT_ID, "roles.unended", "unended mit abweichendem Mandanten"),
        Probe(PlannedRelationSourceContract.PORT_ID, "planned.planned", "planned mit abweichendem Mandanten"),
        Probe(ResponsibilitySourceContract.PORT_ID, "responsibility.ownersOf", "ownersOf mit abweichendem Mandanten"),
        Probe(ResponsibilitySourceContract.PORT_ID, "responsibility.rolesOf", "rolesOf mit abweichendem Mandanten"),
    )

    /**
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-304 Nr. 1
     */
    @TestFactory
    fun `der Fall entdeckt fehlende Scope-Pruefungen und verfruehte Zugriffe`() = probes.flatMap { probe ->
        ModuleScopeViolation.entries.map { violation ->
            DynamicTest.dynamicTest("${probe.operation} $violation") {
                val report = PolicyMemoryContracts.modules.getValue(probe.portId)(
                    null, ModuleScopeFault(probe.operation, violation),
                )
                assertTrue(report.errors.isEmpty(), report.errors.toString())
                assertEquals(listOf("ISO-01"), report.failures.map { it.fixtureId }, report.failures.toString())
                val detail = report.failures.single().detail.orEmpty()
                assertTrue(detail.startsWith(probe.label), detail)
                if (violation == ModuleScopeViolation.EARLY_ACCESS) {
                    assertTrue(detail.contains("Datenzugriff vor der Abweisung"), detail)
                }
            }
        }
    }
}
