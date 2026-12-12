package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Kopien des Durchstich-Bestands bei den Fixtures der Persistenz: Jede Altform unter `altformen/` besteht aus
 * Abschnitten, die je mit der Zeile [ABSCHNITT] beginnen und bis zum nächsten Abschnitt, zur Zeile [ERGAENZUNG]
 * oder zum Dateiende reichen; jeder Abschnitt steht Byte für Byte in `schema/durchstich.sql` der Referenzanwendung.
 * Was nach [ERGAENZUNG] steht, hält dieser Test nicht. Die Modulkopie unter `ddl/schemaableitung/module/` gleicht der
 * Ressource `durchstich-record.yaml` des Quellsatzes `durchstich` Byte für Byte; beide liest der Test als
 * Testressource (`build.gradle.kts`, `processTestResources`).
 */
class DurchstichAltformTest {
    @Test
    fun `jeder Abschnitt einer Altform steht unverändert im Durchstich-DDL`() {
        val quelle = checkNotNull(javaClass.getResource("/schema/durchstich.sql")).readText()
        val altformen = Files.list(FIXTURES.resolve("altformen")).use { pfade -> pfade.sorted().toList() }
        assertTrue(altformen.isNotEmpty(), "keine Altform")
        for (altform in altformen) {
            val abschnitte = abschnitte(Files.readString(altform))
            assertTrue(abschnitte.isNotEmpty(), "$altform ohne Abschnitt")
            for (abschnitt in abschnitte) {
                assertTrue(abschnitt.isNotBlank() && abschnitt in quelle, "$altform: Abschnitt fehlt\n$abschnitt")
            }
        }
    }

    @Test
    fun `die Modulkopie der Schemaableitung gleicht der Ressource des Durchstichs`() {
        val ressource = checkNotNull(javaClass.getResourceAsStream("/durchstich/durchstich-record.yaml")).use {
            it.readAllBytes()
        }
        val kopie = FIXTURES.resolve("ddl/schemaableitung/module/durchstich-record.yaml")
        assertArrayEquals(ressource, Files.readAllBytes(kopie))
    }

    private fun abschnitte(text: String): List<String> {
        val zeilen = text.substringBefore("\n$ERGAENZUNG\n").split('\n')
        val result = mutableListOf<String>()
        var aktuell: MutableList<String>? = null
        for (zeile in zeilen) {
            if (zeile == ABSCHNITT) {
                aktuell?.let { result += it.joinToString("\n") }
                aktuell = mutableListOf()
            } else {
                aktuell?.add(zeile)
            }
        }
        aktuell?.let { result += it.joinToString("\n").trimEnd('\n') }
        return result
    }

    private companion object {
        const val ABSCHNITT = "-- Abschnitt aus durchstich.sql"
        const val ERGAENZUNG = "-- Ergaenzung"

        val FIXTURES: Path = Path.of(checkNotNull(DurchstichAltformTest::class.java.getResource("/persistenz")).toURI())
    }
}
