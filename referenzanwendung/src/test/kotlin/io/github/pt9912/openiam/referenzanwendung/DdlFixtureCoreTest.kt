package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Snapshot der DDL-Fixtures der Persistenz gegen den Core (SPEC-542 Anm. 10 Nr. 8 a)): Die Typregistratur leitet aus
 * den Testtypen mit den Schemaressourcen der Module des Core das neutrale Schema ab, und es gleicht `schema.yaml` der
 * Paare `referenzschema` und `policydaten` unter `src/integration/fixtures/ddl/` von `blf-persistence-postgresql` Byte
 * für Byte. Jede Kopie unter `ddl/referenzschema/module/` gleicht der Ressource ihres Moduls Byte für Byte. Die
 * Fixtures liegen als Testressourcen unter `persistenz/ddl/` (`build.gradle.kts`, `processTestResources`).
 * Kopplung: `DdlFixtureTest` der Persistenz hält dieselben Dateien gegen ihren Snapshot.
 */
class DdlFixtureCoreTest {
    @Test
    fun `das Referenzschema der Persistenz gleicht der Ableitung aus dem Core`() {
        val core = Referenzschema.registry(TypeRegistry.register(listOf(RegistryStoreTestTypes))).toByteArray()
        assertArrayEquals(Files.readAllBytes(DDL.resolve("referenzschema/schema.yaml")), core)
    }

    @Test
    fun `die Policydaten der Persistenz gleichen der Ableitung aus dem Core`() {
        val snapshots = TypeRegistry.register(listOf(PolicyDatenTestTypes)).snapshots
        val core = PostgresSchema.derive(snapshots, object : ClassLoader(null) {}, emptyList()).toByteArray()
        assertArrayEquals(Files.readAllBytes(DDL.resolve("policydaten/schema.yaml")), core)
    }

    @Test
    fun `jede Modulkopie des Referenzschemas gleicht der Ressource ihres Moduls`() {
        val kopien = Files.list(DDL.resolve("referenzschema/module")).use { it.toList() }
        assertTrue(kopien.isNotEmpty(), "keine Modulkopie")
        for (kopie in kopien) {
            val name = "META-INF/open-iam/schema/${kopie.fileName}"
            val ressource = checkNotNull(javaClass.classLoader.getResourceAsStream(name)) { "$name fehlt im Core" }
            assertArrayEquals(ressource.use { it.readAllBytes() }, Files.readAllBytes(kopie), kopie.toString())
        }
    }

    private companion object {
        val DDL: Path = Path.of(checkNotNull(DdlFixtureCoreTest::class.java.getResource("/persistenz/ddl")).toURI())
    }
}
