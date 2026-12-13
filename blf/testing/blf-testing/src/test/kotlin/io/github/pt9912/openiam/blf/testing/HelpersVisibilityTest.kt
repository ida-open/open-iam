package io.github.pt9912.openiam.blf.testing

import java.lang.reflect.Modifier
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * `runCases` und `oracle` sind öffentlich: Kotlin übersetzt `internal` für Funktionen zu einem
 * Namen mit `$`-Suffix, so dass der Modifikator `internal` diesen Test rot färbt. Für `ContractCase` belegt der Test
 * nichts: Eine `internal`-Klasse ist zur Laufzeit öffentlich, und dieser Test liegt im selben Modul. Dass `ContractCase`
 * für ein anderes Modul sichtbar ist, belegt allein die Übersetzung von `open-iam-testing`, das sie nutzt.
 *
 * @spec SPEC-299 Nr. 2 e) `runCases` und `oracle`
 */
class HelpersVisibilityTest {
    private val facade = Class.forName("io.github.pt9912.openiam.blf.testing.ContractCasesKt")

    @Test
    fun `runCases und oracle sind oeffentliche Funktionen unter ihrem Namen`() {
        for (name in listOf("runCases", "oracle")) {
            val method = facade.declaredMethods.singleOrNull { it.name == name }
            assertTrue(method != null && Modifier.isPublic(method.modifiers)) { "$name ist nicht öffentlich" }
        }
    }
}
