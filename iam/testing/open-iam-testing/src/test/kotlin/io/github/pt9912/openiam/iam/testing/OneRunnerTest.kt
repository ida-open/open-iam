package io.github.pt9912.openiam.iam.testing

import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * `open-iam-testing` führt keinen eigenen Ablauf der Fälle: Die übersetzten Klassen des Moduls
 * tragen weder eine Funktion `runCases`, `runIamCases` oder `oracle` noch eine Klasse `ContractCase` oder `IamCase`.
 * Eine zweite Fassung färbt den Test rot, in jeder Datei und unter jedem Dateinamen.
 *
 * @spec SPEC-299 Nr. 2 e)
 */
class OneRunnerTest {
    private val functions = listOf("runCases", "runIamCases", "oracle")
    private val classes = setOf("ContractCase", "IamCase")

    private fun classNames(): List<String> {
        val location = Path.of(TargetReferencesContract::class.java.protectionDomain.codeSource.location.toURI())
        val files = if (Files.isDirectory(location)) {
            Files.walk(location).use { paths -> paths.map { location.relativize(it).toString() }.toList() }
        } else {
            JarFile(location.toFile()).use { jar -> jar.entries().toList().map { it.name } }
        }
        return files.filter { it.endsWith(".class") }.map { it.removeSuffix(".class").replace('/', '.') }
    }

    @Test
    fun `die Klassen von open-iam-testing definieren keinen eigenen Ablauf der Faelle`() {
        val names = classNames()
        assertTrue(names.any { it.endsWith("TargetReferencesContract") }) { "Klassen des Moduls nicht gefunden" }
        val loader = TargetReferencesContract::class.java.classLoader
        val found = names.flatMap { name ->
            val type = Class.forName(name, false, loader)
            val own = if (type.simpleName in classes) listOf("Klasse ${type.name}") else emptyList()
            own + type.declaredMethods.filter { method -> functions.any { method.name.startsWith(it) } }
                .map { "Funktion ${type.name}.${it.name}" }
        }
        assertEquals(emptyList<String>(), found)
    }
}
