package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.FrameworkEvent
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FrameworkEventTableTest {
    /**
     * @spec SPEC-465 Nr. 4 Ereignistypen des Frameworks und Module der Basiskomposition
     * @spec SPEC-005 Nr. 5 a) für Deklarationen gesperrte Namen
     */
    @Test
    fun `Reader und Deklarationsprüfung kennen die Frameworkereignisse der Tabelle`() {
        assertEquals(System.getProperty("openiam.jvm.test").toInt(), Runtime.version().feature())
        val lines = Files.readAllLines(Path.of(System.getProperty("openiam.eventSpecification")))
        val table = lines.dropWhile { !it.startsWith("### SPEC-465 ") }.takeWhile { !it.startsWith("5. ") }
            .dropWhile { !it.startsWith("| `type` | Modul |") }.drop(2).takeWhile { it.startsWith('|') }
        val events = table.filterNot { it.startsWith("| deklarierter Typ ") }.associate { line ->
            val cells = line.split('|')
            cells[1].trim().removeSurrounding("`") to cells[2].trim().removeSurrounding("`")
        }
        assertEquals(events.keys, DeklarierteEreignistypen.FRAMEWORK)
        val core = setOf(RulePackageReader.OBJECT_CHANGED, RulePackageReader.RELATION_CHANGED)
        assertEquals(events.keys, core + FrameworkEvent.entries.map { it.type })
        val bound = events.filterValues { it == "open-iam-access" || it == "open-iam-identity" }.keys
        assertEquals(bound, Basiskomposition.PROZESS_DEKLARATIONEN.eventTypes.filterNot { it.declared }
            .map { it.type }.toSet())
    }
}
