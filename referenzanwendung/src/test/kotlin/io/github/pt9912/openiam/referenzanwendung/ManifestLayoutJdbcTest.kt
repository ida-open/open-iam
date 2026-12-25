package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresInstallationManifestStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Unit-Probe der regulären Manifestzugänge des JDBC-Adapters auf einer neutralen Layoutdeklaration. */
class ManifestLayoutJdbcTest {
    /**
     * @spec SPEC-446 Nr. 5 · tatsächliche Lesung der deklarierten Objekt- und Historientabelle
     * @spec SPEC-256 Nr. 1 · ohne Nachweis endet die Beobachtung derselben leeren Tabellen mit einer Ausnahme
     */
    @Test
    fun `die lesende Verzeichnisbindung und Layoutbeobachtung verwenden die konkrete Deklaration`() {
        val database = ModulstartDatenbank()
        val objectTable = "obj_probe_type"
        val historyTable = "obj_probe_type_history"
        database.layoutTables[objectTable] = false
        database.layoutTables[historyTable] = false
        val work = PostgresUnitOfWork { database.open() }
        val layout = CurrentModuleLayout("probe-layout", null, listOf(SchemaSnapshot("probe_type", "", emptyList(), emptyList())))
        val replay = PostgresReplayInventory.fromSnapshots(layout.snapshots).manifest
        val stand = Sha256.hex(replay)
        val modules = PostgresModuleInventory.fromLayouts(javaClass.classLoader, listOf(layout)).manifest
        database.installed[ModulstartDatenbank.REPLAY] = listOf(replay, stand)
        val manifest = PostgresInstallationManifestStore(javaClass.classLoader, listOf(layout))
        val scope = TransactionScope.Installation
        work.execute(scope) { tx -> manifest.write(tx).register(setOf(layout.artifactName)) }
        val directory = work.execute(scope) { tx -> manifest.read(tx).readComplete() }
        assertEquals(setOf(layout.artifactName), directory.artifactNames)
        assertEquals(1L, directory.rowCount)
        assertThrows<ManifestUnreadable> { work.execute(scope) { tx -> manifest.write(tx).inspect(layout) } }
        database.installed[ModulstartDatenbank.ORIGIN] =
            listOf(modules, stand, Sha256.hex("$stand\n$modules"))
        val empty = work.execute(scope) { tx -> manifest.write(tx).inspect(layout) }
        assertEquals(setOf(TableIdentity(objectTable), TableIdentity(historyTable)), empty.expectedTables)
        assertEquals(mapOf(TableIdentity(objectTable) to TableState.EMPTY, TableIdentity(historyTable) to TableState.EMPTY),
            empty.observedTables.associate { it.table to it.state })
        assertNotNull(EmptyModuleProof.proveEmpty(empty))
        database.layoutTables[historyTable] = true
        val occupied = work.execute(scope) { tx -> manifest.write(tx).inspect(layout) }
        assertEquals(mapOf(TableIdentity(objectTable) to TableState.EMPTY, TableIdentity(historyTable) to TableState.OCCUPIED),
            occupied.observedTables.associate { it.table to it.state })
        assertNull(EmptyModuleProof.proveEmpty(occupied))
    }
}
