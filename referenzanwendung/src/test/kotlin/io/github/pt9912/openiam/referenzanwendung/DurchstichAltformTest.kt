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
 * Was nach [ERGAENZUNG] steht, hält dieser Test nicht. Die Altformen in [OHNE_KOPIE] sind keine Kopie und haben
 * keinen Abschnitt; sie liegen allein bei den Fixtures. Die Modulkopien unter `ddl/schemaableitung/module/` gleichen
 * den Ressourcen `durchstich-record.yaml` und `durchstich-record-values.yaml` des Quellsatzes `durchstich` Byte für
 * Byte, ebenso jede ganze Kopie in [GANZE_KOPIEN] ihrer Ressource unter `schema/` des Quellsatzes; beide Seiten liest
 * der Test als Testressource (`build.gradle.kts`, `processTestResources`).
 */
class DurchstichAltformTest {
    @Test
    fun `jeder Abschnitt einer Altform steht unverändert im Durchstich-DDL`() {
        val quelle = checkNotNull(javaClass.getResource("/schema/durchstich.sql")).readText()
        val alle = Files.list(FIXTURES.resolve("altformen")).use { pfade -> pfade.sorted().toList() }
        val ganz = GANZE_KOPIEN.keys.map { it.substringAfterLast('/') }.toSet()
        val altformen = alle.filterNot { it.fileName.toString() in OHNE_KOPIE || it.fileName.toString() in ganz }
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
    fun `eine Altform ohne Kopie liegt bei den Fixtures und hat keinen Abschnitt`() {
        for (name in OHNE_KOPIE) {
            val text = Files.readString(FIXTURES.resolve("altformen/$name"))
            assertTrue(abschnitte(text).isEmpty(), "$name mit Abschnitt")
        }
    }

    @Test
    fun `jede Modulkopie der Schemaableitung gleicht der Ressource des Durchstichs`() {
        for (name in listOf("durchstich-record.yaml", "durchstich-record-values.yaml")) {
            val ressource = checkNotNull(javaClass.getResourceAsStream("/durchstich/$name")).use { it.readAllBytes() }
            val kopie = FIXTURES.resolve("ddl/schemaableitung/module/$name")
            assertArrayEquals(ressource, Files.readAllBytes(kopie), name)
        }
    }

    @Test
    fun `jede ganze Kopie gleicht der Ressource des Durchstichs`() {
        for ((kopie, ressource) in GANZE_KOPIEN) {
            val erwartet = checkNotNull(javaClass.getResourceAsStream(ressource)).use { it.readAllBytes() }
            assertArrayEquals(erwartet, Files.readAllBytes(FIXTURES.resolve(kopie)), kopie)
        }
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
        val OHNE_KOPIE = setOf("audit-writer-legacy.sql", "record-types-legacy.sql")
        val GANZE_KOPIEN = mapOf(
            "altformen/recalculation-job-legacy.sql" to "/durchstich/schema/recalculation-job-legacy.sql",
            "ddl/auftrag-historisch/quelle/registry-text-v2.yaml" to "/durchstich/schema/registry-text-v2.yaml",
        )

        val FIXTURES: Path = Path.of(checkNotNull(DurchstichAltformTest::class.java.getResource("/persistenz")).toURI())
    }
}
