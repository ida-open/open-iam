package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest

/**
 * Jede Verletzung färbt genau die Fälle rot, die ihre Zusage prüfen (SPEC-299 Nr. 2 c)): Die Menge ist gleich, nicht
 * Teilmenge — ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall, der die Zusage nicht prüft.
 */
internal fun <D : Enum<D>> violationTests(
    all: Array<D>,
    catalog: Map<D, Set<String>>,
    run: (D) -> ContractReport,
): List<DynamicTest> {
    val missing = all.toSet() - catalog.keys
    val complete = dynamicTest("der Katalog führt jede Verletzung, fehlend: $missing") {
        assertEquals(emptySet<D>(), missing)
    }
    return listOf(complete) +
        catalog.map { (defect, failing) ->
            dynamicTest(defect.name) {
                val report = run(defect)
                assertEquals(failing, report.failures.map { it.fixtureId }.toSet(), "rote Fälle bei $defect")
                assertEquals(emptyList<String>(), report.errors.map { it.fixtureId }, "nicht beobachtbar bei $defect")
            }
        }
}

internal fun v(vararg failing: String): Set<String> = failing.toSet()
