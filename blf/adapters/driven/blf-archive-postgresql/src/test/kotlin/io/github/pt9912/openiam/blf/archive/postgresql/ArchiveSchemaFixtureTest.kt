package io.github.pt9912.openiam.blf.archive.postgresql

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/**
 * Ableitung des neutralen Schemas der Integrationseinheit: Das Archiv leitet sein Schema nicht aus Typen ab, es
 * liefert es als Ressource aus; das Fixture `ddl/schema.yaml` neben dem DDL gleicht ihr Byte für Byte, und eine Kopie
 * mit einem geänderten Byte gleicht ihr nicht.
 *
 * @spec SPEC-542 Anm. 10 Nr. 8 a)
 */
class ArchiveSchemaFixtureTest {
    private val fixture = checkNotNull(javaClass.getResourceAsStream("/ddl/schema.yaml")) {
        "Fixture ddl/schema.yaml fehlt"
    }.use { it.readAllBytes() }

    @Test
    fun `das Fixture des neutralen Schemas gleicht der Ressource des Archivs Byte für Byte`() {
        assertArrayEquals(PostgresArchive.schema(), fixture)
    }

    @Test
    fun `eine Kopie mit einem geänderten Byte gleicht der Ressource nicht`() {
        val kopie = fixture.copyOf().also { it[0] = (it[0] + 1).toByte() }
        assertFalse(PostgresArchive.schema().contentEquals(kopie))
    }
}
