package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.DirectoryFacts
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.InstallationManifestWrite
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue

internal object ManifestTables {
    const val DIRECTORY = "blf_installation_module"
    const val LOCK = "blf_installation_module_lock"
    const val NAME = "module_name"
    val reserved = setOf(DIRECTORY, LOCK)
    val lockKey = listOf(TypedValue.Text("manifest"))
}

/** Der dedizierte Manifestzugang bindet die reservierten Tabellen und die tatsächlichen Modullayouts. */
class PostgresInstallationManifestStore(
    private val classLoader: ClassLoader,
    layouts: Collection<CurrentModuleLayout>,
) : InstallationManifestStore {
    private val layouts = layouts.associateBy { it.artifactName }
    private val records = PostgresRecordStore(ManifestTables.reserved, emptySet(), null)

    init {
        require(this.layouts.size == layouts.size)
    }

    override fun read(tx: Transaction): InstallationManifestRead {
        records.get(tx, null, ManifestTables.LOCK, ManifestTables.lockKey, LockMode.SHARED)
        return PostgresManifestRead(tx, records)
    }

    override fun write(tx: Transaction): InstallationManifestWrite {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        records.get(tx, null, ManifestTables.LOCK, ManifestTables.lockKey, LockMode.EXCLUSIVE)
        return PostgresManifestWrite(tx, records, classLoader, layouts)
    }
}

private open class PostgresManifestRead(
    protected val tx: Transaction,
    protected val records: RecordStore,
) : InstallationManifestRead {
    override fun readComplete(): DirectoryFacts {
        tx.jdbc(null)
        return try {
            completeDirectory()
        } catch (failure: Exception) {
            throw tx.aborting(ManifestUnreadable(failure))
        }
    }

    private fun completeDirectory(): DirectoryFacts {
        val query = RecordQuery(limit = PAGE_SIZE)
        val count = records.count(tx, null, ManifestTables.DIRECTORY, query)
        val names = LinkedHashSet<String>()
        val cursors = HashSet<RecordCursor>()
        var cursor: RecordCursor? = null
        do {
            val page = records.find(tx, null, ManifestTables.DIRECTORY, query.copy(after = cursor))
            for (record in page.records) {
                val name = (record.fields.getValue(ManifestTables.NAME) as TypedValue.Text).value
                check(names.add(name)) { "Modulverzeichnis enthält doppelte Einträge" }
            }
            cursor = page.next
            check(cursor == null || page.records.isNotEmpty() && cursors.add(cursor)) {
                "Modulverzeichnis: unvollständiger Cursorfortschritt"
            }
        } while (cursor != null)
        return DirectoryFacts(names, count)
    }

    private companion object {
        const val PAGE_SIZE = 64
    }
}

private class PostgresManifestWrite(
    tx: Transaction,
    records: RecordStore,
    private val classLoader: ClassLoader,
    private val layouts: Map<String, CurrentModuleLayout>,
) : PostgresManifestRead(tx, records), InstallationManifestWrite {
    private data class Inspection(val facts: TableFacts, val row: Record?)

    private var inspection: Inspection? = null

    override fun register(artifacts: Set<String>): DirectoryFacts {
        tx.jdbc(null)
        inspection = null
        val requested = artifacts.toSet()
        for (artifact in requested) {
            records.insertIfAbsent(tx, null, ManifestTables.DIRECTORY, Record(mapOf(
                ManifestTables.NAME to TypedValue.Text(artifact),
            )))
        }
        val facts = readComplete()
        if (!facts.artifactNames.containsAll(requested)) {
            throw tx.aborting(ManifestUnreadable(IllegalStateException("Registrierungsnachzustand unvollständig")))
        }
        return facts
    }

    override fun inspect(layout: CurrentModuleLayout): TableFacts {
        tx.jdbc(null)
        inspection = null
        val declared = layouts[layout.artifactName]
        require(declared != null && declared.layoutIdentity == layout.layoutIdentity)
        val row = records.get(tx, null, ManifestTables.DIRECTORY, key(layout.artifactName), LockMode.EXCLUSIVE)
        return try {
            val facts = observeLayout(declared)
            inspection = Inspection(facts, row)
            facts
        } catch (failure: Exception) {
            throw tx.aborting(ManifestUnreadable(failure))
        }
    }

    private fun observeLayout(layout: CurrentModuleLayout): TableFacts {
        val tables = PostgresSchema.recordModuleTables(classLoader, listOfNotNull(layout.resourceArtifact)).keys +
            SnapshotSchemaTables.derive(layout.snapshots).keys
        val expected = tables.map(::TableIdentity).toSet()
        val observed = tx.jdbc(null).createStatement().use { statement ->
            expected.map { table ->
                val state = statement.executeQuery("SELECT 1 FROM ${identifier(table.name)} LIMIT 1").use {
                    if (it.next()) TableState.OCCUPIED else TableState.EMPTY
                }
                TableFact(table, state)
            }
        }
        return TableFacts(layout.artifactName, layout.layoutIdentity, expected, observed)
    }

    override fun remove(proof: EmptyModuleProof): Boolean {
        tx.jdbc(null)
        val checked = inspection
        require(checked != null && checked.facts === proof.facts) { "Leerheitsbeleg gehört nicht zum Zugang" }
        inspection = null
        val key = key(checked.facts.artifactName)
        val current = records.get(tx, null, ManifestTables.DIRECTORY, key, LockMode.EXCLUSIVE)
        if (current != checked.row) return false
        return current == null || records.delete(tx, null, ManifestTables.DIRECTORY, key, current)
    }

    private fun key(artifactName: String) = listOf(TypedValue.Text(artifactName))
}
