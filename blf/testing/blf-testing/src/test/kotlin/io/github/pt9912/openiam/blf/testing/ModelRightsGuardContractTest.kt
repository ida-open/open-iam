package io.github.pt9912.openiam.blf.testing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** `ModelRightsChangeGuard` durch die Vertragsfälle des Testkits. */
class ModelRightsGuardContractTest {
    /**
     * Von `RCG-CT-01` weicht allein (f) ab: Ohne unbekannte Urheber zählt ein Eintrag mit `onlyBy` wie jeder andere
     * bekannte. Jede andere Zeile bis (i) besteht, und die Isolation (`ISO-01`) besteht ganz. Zeile (j) prüft der Fall
     * vor dem ersten Modell; mit Modell belegt sie `UnknownCausesGuardTest`.
     *
     * @spec SPEC-304 Nr. 1
     * @spec SPEC-386 Nr. 3
     * @spec SPEC-388 Nr. 1 b) (1)
     */
    @Test
    fun `der ausgelieferte Guard weicht allein bei der Ausnahme ohne unbekannte Urheber ab`() {
        val cases = RightsChangeGuardContract.run("blf-policy") { ModelRightsGuardWorld().subject() }.cases
        assertEquals(listOf("ISO-01", "RCG-CT-01"), cases.map { it.fixtureId })
        assertEquals(
            listOf("PASS", "FAIL"), cases.map { it.verdict.name }, cases.joinToString("\n") { it.detail.orEmpty() },
        )
        assertEquals(
            "RCG-CT-01 weicht ab: (f) liefert Reject(code=OWN_ADVANTAGE_REJECTED), erwartet Allow",
            cases.last().detail,
        )
    }
}
