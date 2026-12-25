package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Unterlage der Modultabellen: Bildung aus Layouts, kanonische Form und Skript der Ersteinrichtung. */
class PostgresModuleInventoryTest {
    private val resources = DdlFixtureQuellen.modulKopien("referenzschema")
    private val types = CurrentModuleLayout("typen", null, DdlFixtureQuellen.valueFormTypes)
    private val process = CurrentModuleLayout("blf-process", "blf-process", emptyList())
    private val empty = CurrentModuleLayout("leer", null, emptyList())
    private val inventory = PostgresModuleInventory.fromLayouts(resources, listOf(types, process, empty))

    /** @spec SPEC-256 Nr. 1 · je Artefakt alle Tabellen; Historie und Formtabellen stehen beim Typ */
    @Test
    fun `Die Zuordnung nennt je Artefakt seine Tabellen und unterscheidet leer von unbekannt`() {
        val forms = DdlFixtureQuellen.FORMTABELLEN.values
        val objects = listOf("obj_contract_object", "obj_contract_other_object")
        val expected = objects + objects.map { "${it}_history" } +
            forms + forms.map { it.replace("pfv_", "pfm_") }
        assertEquals(expected.toSet(), inventory.tables("typen"))
        assertEquals(emptySet<String>(), inventory.tables("leer"))
        assertNull(inventory.tables("unbekannt"))
        assertTrue("blf_process_instance" in checkNotNull(inventory.tables("blf-process")))
        assertTrue("table typen object contract_object obj_contract_object_history" in inventory.manifest.lines())
    }

    /** @spec SPEC-256 Nr. 1 · ein früheres Layout desselben Artefakts ergänzt seine Tabellen */
    @Test
    fun `Mehrere Layouts eines Artefakts ergeben zusammen seine Tabellen`() {
        val current = CurrentModuleLayout("typen", null, DdlFixtureQuellen.valueFormTypes.take(1))
        val earlier = CurrentModuleLayout("typen", null, DdlFixtureQuellen.valueFormTypes.drop(1))
        val both = PostgresModuleInventory.fromLayouts(resources, listOf(current, earlier))
        assertEquals(inventory.tables("typen"), both.tables("typen"))
    }

    @Test
    fun `Allein die kanonische Unterlage wird gelesen`() {
        assertEquals(inventory.manifest, PostgresModuleInventory.parse(inventory.manifest).manifest)
        val header = "open-iam module-tables 1\n"
        val table = "table a resource ext_eins ext_eins\n"
        PostgresModuleInventory.parse("${header}artifact a\n$table")
        val invalid = mapOf(
            "leer" to "", "Kopf" to "open-iam module-tables 2\nartifact a\n", "Zeilenende" to "${header}artifact a",
            "ohne Artefakt" to header + table, "doppeltes Artefakt" to "${header}artifact a\nartifact a\n",
            "doppelte Tabelle" to "${header}artifact a\n$table$table", "Folge" to "${header}artifact b\nartifact a\n",
            "Feldzahl" to "${header}artifact a\ntable a resource ext_eins\n",
            "Art" to "${header}artifact a\ntable a view ext_eins ext_eins\n",
            "Präfix" to "${header}artifact a\ntable a resource kunde kunde\n",
            "Kennung" to "${header}artifact a\ntable a resource ext_zwei ext_eins\n",
            "Typ" to "${header}artifact a\ntable a object konto obj_rolle\n",
            "Relation" to "${header}artifact a\ntable a relation von rel_nach\n",
            "Bezeichner" to "${header}artifact a\ntable a resource ext_a;b ext_a;b\n",
            "Name" to "${header}artifact a'b\n",
        )
        for ((case, manifest) in invalid) {
            assertThrows<IllegalArgumentException>(case) { PostgresModuleInventory.parse(manifest) }
        }
    }

    /** @spec SPEC-256 Nr. 1 · Zuordnung und Bestandskatalog gehören zu demselben Stand */
    @Test
    fun `Das Skript der Ersteinrichtung verlangt dieselben Typen wie der Bestandskatalog`() {
        val replay = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.valueFormTypes)
        val script = PostgresReplayCatalogSetup.newInstallation(replay, inventory)
        assertTrue(inventory.manifest in script)
        assertTrue(ModuleOriginProof.TABLE !in PostgresReplayCatalogSetup.newInstallation(replay))
        val other = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
        assertThrows<IllegalArgumentException> { PostgresReplayCatalogSetup.newInstallation(other, inventory) }
        val fewer = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.valueFormTypes.take(1))
        assertThrows<IllegalArgumentException> { PostgresReplayCatalogSetup.newInstallation(fewer, inventory) }
    }
}
