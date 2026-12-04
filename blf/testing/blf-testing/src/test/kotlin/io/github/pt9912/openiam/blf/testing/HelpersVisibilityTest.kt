package io.github.pt9912.openiam.blf.testing

import java.lang.reflect.Modifier
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * `runCases`, `ContractCase` und `oracle` sind öffentlich (SPEC-299 Nr. 2 e)): Ein Modul, das `blf-testing` bindet,
 * ruft sie, ohne einen eigenen Ablauf zu führen. Ein Modifikator `internal` färbt den Test rot, denn Kotlin übersetzt
 * ihn für Funktionen zu einem Namen mit `$`-Suffix.
 */
class HelpersVisibilityTest {
    private val facade = Class.forName("io.github.pt9912.openiam.blf.testing.ContractCasesKt")

    @Test
    fun `ContractCase ist eine oeffentliche Klasse`() {
        assertTrue(Modifier.isPublic(ContractCase::class.java.modifiers)) { "ContractCase ist nicht öffentlich" }
    }

    @Test
    fun `runCases und oracle sind oeffentliche Funktionen unter ihrem Namen`() {
        for (name in listOf("runCases", "oracle")) {
            val method = facade.declaredMethods.singleOrNull { it.name == name }
            assertTrue(method != null && Modifier.isPublic(method.modifiers)) { "$name ist nicht öffentlich" }
        }
    }
}
