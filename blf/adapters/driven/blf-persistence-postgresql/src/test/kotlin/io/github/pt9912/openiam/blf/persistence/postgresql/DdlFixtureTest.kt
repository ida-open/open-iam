package io.github.pt9912.openiam.blf.persistence.postgresql

import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Ableitung der neutralen Schemas der DDL-Fixtures: Je Verzeichnis unter `ddl/` leitet der Adapter aus dem Snapshot das
 * neutrale Schema ab, und es gleicht `ddl/<Verzeichnis>/schema.yaml` Byte für Byte; eine Kopie des Fixtures mit einem
 * geänderten Byte gleicht ihm nicht. Je Migrationspaar gilt dasselbe für `before.yaml` und `after.yaml`. Die
 * Verzeichnisse mit `schema.yaml` unter `ddl/` sind genau die Einträge der Ableitung, die mit `before.yaml` genau die
 * der Migrationspaare; ein Paar ohne Eintrag ist rot. Dass auch jeder Eintrag ein Verzeichnis hat, hält der Test
 * zusätzlich fest; die Spezifikation nennt es nicht. Das Referenzschema liest jede Modulressource allein aus den
 * Kopien der Fixtures; das Verzeichnis der Satztabellen führt die Ressource des Satzmoduls, das des Referenzschemas
 * nicht.
 *
 * @spec SPEC-542 Anm. 10 Nr. 8 a)
 */
class DdlFixtureTest {
    @TestFactory
    fun `die Ableitung gleicht dem Fixture des neutralen Schemas Byte für Byte`(): List<DynamicTest> =
        DdlFixtureQuellen.ableitungen.map { (name, ableitung) ->
            DynamicTest.dynamicTest(name) { assertArrayEquals(fixture(name), ableitung()) }
        }

    @TestFactory
    fun `eine Kopie mit einem geänderten Byte gleicht der Ableitung nicht`(): List<DynamicTest> =
        DdlFixtureQuellen.ableitungen.map { (name, ableitung) ->
            DynamicTest.dynamicTest(name) {
                val kopie = fixture(name).also { it[0] = (it[0] + 1).toByte() }
                assertFalse(ableitung().contentEquals(kopie))
            }
        }

    @TestFactory
    fun `die Ableitung gleicht Ausgangs- und Zielschema jedes Migrationspaars Byte für Byte`(): List<DynamicTest> =
        migrationsSchemas().map { (name, datei, ableitung) ->
            DynamicTest.dynamicTest("$name/$datei") { assertArrayEquals(fixture(name, datei), ableitung()) }
        }

    @TestFactory
    fun `eine Kopie eines Schemas des Migrationspaars mit einem geänderten Byte gleicht der Ableitung nicht`():
        List<DynamicTest> = migrationsSchemas().map { (name, datei, ableitung) ->
            DynamicTest.dynamicTest("$name/$datei") {
                val kopie = fixture(name, datei).also { it[0] = (it[0] + 1).toByte() }
                assertFalse(ableitung().contentEquals(kopie))
            }
        }

    @Test
    fun `jedes Paar unter ddl hat eine Ableitung und jede Ableitung ein Paar`() {
        assertEquals(DdlFixtureQuellen.ableitungen.keys.sorted(), paare("schema.yaml"))
    }

    @Test
    fun `jedes Migrationspaar unter ddl hat eine Ableitung und jede Ableitung ein Migrationspaar`() {
        assertEquals(DdlFixtureQuellen.migrationen.keys.sorted(), paare("before.yaml"))
    }

    @Test
    fun `das Referenzschema liest jede Modulressource aus den Kopien`() {
        val loader = DdlFixtureQuellen.modulKopien("referenzschema")
        for (modul in DdlFixtureQuellen.REFERENZ_MODULE) {
            assertEquals(1, loader.getResources("META-INF/open-iam/schema/$modul.yaml").toList().size, modul)
        }
        assertEquals(0, loader.getResources("META-INF/open-iam/postgresql-base.yaml").toList().size)
        val satz = "META-INF/open-iam/schema/${DdlFixtureQuellen.RECORD_MODUL}.yaml"
        assertEquals(0, loader.getResources(satz).toList().size)
        assertEquals(1, DdlFixtureQuellen.modulKopien("satztabellen").getResources(satz).toList().size)
    }

    private fun migrationsSchemas(): List<Triple<String, String, () -> ByteArray>> =
        DdlFixtureQuellen.migrationen.flatMap { (name, migration) ->
            listOf(Triple(name, "before.yaml", migration.vorher), Triple(name, "after.yaml", migration.nachher))
        }

    /** Die Verzeichnisse unter `ddl/` des Testklassenpfads mit einer Datei [datei], relativ zu `ddl/`, sortiert. */
    private fun paare(datei: String): List<String> {
        val url = checkNotNull(javaClass.getResource("/ddl")) { "Verzeichnis ddl fehlt" }
        check(url.protocol == "file") { "ddl liegt nicht als Verzeichnis vor: $url" }
        val wurzel = Path.of(url.toURI())
        return Files.walk(wurzel).use { pfade ->
            pfade.filter { it.fileName.toString() == datei && Files.isRegularFile(it) }
                .map { wurzel.relativize(it.parent).toString().replace('\\', '/') }
                .sorted().toList()
        }
    }

    private fun fixture(name: String, datei: String = "schema.yaml"): ByteArray =
        checkNotNull(javaClass.getResourceAsStream("/ddl/$name/$datei")) {
            "Fixture ddl/$name/$datei fehlt"
        }.use { it.readAllBytes() }
}
