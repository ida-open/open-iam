package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Ableitung der neutralen Schemas der DDL-Fixtures (SPEC-542 Anm. 10 Nr. 8 a)): Je Verzeichnis unter `ddl/` leitet der
 * Adapter aus dem Snapshot das neutrale Schema ab, und es gleicht `ddl/<Verzeichnis>/schema.yaml` Byte für Byte; eine
 * Kopie des Fixtures mit einem geänderten Byte gleicht ihm nicht.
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

    @Test
    fun `das Referenzschema liest jede Modulressource aus den Kopien`() {
        val loader = DdlFixtureQuellen.modulKopien()
        for (modul in DdlFixtureQuellen.REFERENZ_MODULE) {
            assertEquals(1, loader.getResources("META-INF/open-iam/schema/$modul.yaml").toList().size, modul)
        }
        assertEquals(0, loader.getResources("META-INF/open-iam/postgresql-base.yaml").toList().size)
    }

    private fun fixture(name: String): ByteArray =
        checkNotNull(javaClass.getResourceAsStream("/ddl/$name/schema.yaml")) {
            "Fixture ddl/$name/schema.yaml fehlt"
        }.use { it.readAllBytes() }
}
