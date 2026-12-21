package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.DdlFixtureQuellen
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Snapshot der DDL-Fixtures der Persistenz gegen den Core (SPEC-542 Anm. 10 Nr. 8 a)). Die Snapshots
 * `registryStoreTypes`, `policyDataTypes`, `schemaAbleitungTypes` und `listenobjektTypes` von `DdlFixtureQuellen`
 * gleichen in jedem Feld außer `version` denen, die die Typregistratur aus den Testtypen bildet; `version` ist im Core
 * der Hash über die übrigen Felder und im Fixture leer. Aus den Testtypen und den Schemaressourcen der Module leitet
 * der Adapter ein neutrales Schema ab, das `schema.yaml` der Paare `referenzschema`, `policydaten`, `schemaableitung`
 * und `listenobjekt` Byte für Byte gleicht; für `schemaableitung` liest die Ableitung die Modulkopie, die
 * `DurchstichAltformTest` hält. `schema.yaml` von `berechnungsstand` gleicht `Referenzschema.recalculationStands()`. Jede Kopie unter `ddl/referenzschema/module/` gleicht der Ressource ihres Moduls Byte
 * für Byte. Die Fixtures liegen als
 * Testressourcen unter `persistenz/ddl/` (`build.gradle.kts`, `processTestResources`), `DdlFixtureQuellen` liegt in
 * der Testausgabe der Persistenz. Kopplung: `DdlFixtureTest` der Persistenz hält dieselben Dateien gegen ihren
 * Snapshot.
 */
class DdlFixtureCoreTest {
    @Test
    fun `der Snapshot des Referenzschemas gleicht dem der Typregistratur`() {
        val core = TypeRegistry.register(listOf(RegistryStoreTestTypes)).snapshots
        assertEquals(ohneVersion(core), ohneVersion(DdlFixtureQuellen.registryStoreTypes))
    }

    @Test
    fun `der Snapshot der Policydaten gleicht dem der Typregistratur`() {
        val core = TypeRegistry.register(listOf(PolicyDatenTestTypes)).snapshots
        assertEquals(ohneVersion(core), ohneVersion(DdlFixtureQuellen.policyDataTypes))
    }

    @Test
    fun `der Snapshot der Schemaableitung gleicht dem der Typregistratur`() {
        val core = TypeRegistry.register(listOf(SchemaAbleitungTestTypes)).snapshots
        assertEquals(ohneVersion(core), ohneVersion(DdlFixtureQuellen.schemaAbleitungTypes))
    }

    @Test
    fun `der Berechnungsstand der Persistenz gleicht der Ableitung der Referenzanwendung`() {
        val core = Referenzschema.recalculationStands().toByteArray()
        assertArrayEquals(Files.readAllBytes(DDL.resolve("berechnungsstand/schema.yaml")), core)
    }

    /** @spec SPEC-256 Nr. 6 Neutrale abgeleitete Ergänzung der Prozessaktivierungs-Tabellen */
    @Test
    fun `die Prozessaktivierung der Persistenz gleicht der Ableitung der Referenzanwendung`() {
        val core = Referenzschema.processActivation().toByteArray()
        assertArrayEquals(Files.readAllBytes(DDL.resolve("prozessaktivierung/schema.yaml")), core)
    }

    @Test
    fun `der Snapshot des Listenobjekts gleicht dem der Typregistratur`() {
        val core = TypeRegistry.register(listOf(ListenobjektTestTypes)).snapshots
        assertEquals(ohneVersion(core), ohneVersion(DdlFixtureQuellen.listenobjektTypes))
    }

    @Test
    fun `das Listenobjekt der Persistenz gleicht der Ableitung aus dem Core`() {
        val snapshots = TypeRegistry.register(listOf(ListenobjektTestTypes)).snapshots
        val core = PostgresSchema.derive(snapshots, object : ClassLoader(null) {}, emptyList()).toByteArray()
        assertArrayEquals(Files.readAllBytes(DDL.resolve("listenobjekt/schema.yaml")), core)
    }

    @Test
    fun `die Schemaableitung der Persistenz gleicht der Ableitung aus dem Core`() {
        val snapshots = TypeRegistry.register(listOf(SchemaAbleitungTestTypes)).snapshots
        val module = DdlFixtureQuellen.modulKopien("schemaableitung")
        val core = PostgresSchema.derive(snapshots, module, listOf(DdlFixtureQuellen.SYSTEM_RECORD_MODUL)).toByteArray()
        assertArrayEquals(Files.readAllBytes(DDL.resolve("schemaableitung/schema.yaml")), core)
    }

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
        fun ohneVersion(snapshots: List<SchemaSnapshot>): List<SchemaSnapshot> =
            snapshots.map { it.copy(version = "") }.sortedBy { it.typeId }

        val DDL: Path = Path.of(checkNotNull(DdlFixtureCoreTest::class.java.getResource("/persistenz/ddl")).toURI())
    }
}
