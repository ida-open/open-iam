package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.DirectoryFacts
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.InstallationManifestWrite
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson

internal object ManifestTables {
    const val DIRECTORY = "blf_installation_module"
    const val LOCK = "blf_installation_module_lock"
    const val NAME = "module_name"
    val reserved = setOf(DIRECTORY, LOCK)
    val lockKey = listOf(TypedValue.Text("manifest"))
}

/**
 * Der gebundene Memory-Manifestzugang verwendet die tatsächlichen Ressourcen- und Snapshotdeklarationen.
 * [provisioned] ist der Nachweis der Bereitstellung: je Artefakt das geltende und jedes frühere Layout. Ohne Eintrag
 * dort gibt es für ein Artefakt keine Beobachtung und keinen Leerheitsbeleg (SPEC-256 Nr. 1). [access] umhüllt den
 * Speicher der reservierten Tabellen, etwa mit einem Lesefehler.
 */
class MemoryInstallationManifestStore(
    private val declarations: RecordDeclarations,
    layouts: Collection<CurrentModuleLayout>,
    private val provisioned: Collection<CurrentModuleLayout> = emptyList(),
    access: (RecordStore) -> RecordStore = { it },
) : InstallationManifestStore {
    private val layouts = layouts.associateBy { it.artifactName }
    private val records = access(MemoryRecordStore.manifest(declarations))

    init {
        require(this.layouts.size == layouts.size)
    }

    override fun read(tx: Transaction): InstallationManifestRead {
        records.get(tx, null, ManifestTables.LOCK, ManifestTables.lockKey, LockMode.SHARED)
        return MemoryManifestRead(tx, records)
    }

    override fun write(tx: Transaction): InstallationManifestWrite {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        records.get(tx, null, ManifestTables.LOCK, ManifestTables.lockKey, LockMode.EXCLUSIVE)
        return MemoryManifestWrite(tx, records, declarations, layouts, provisioned)
    }
}

private open class MemoryManifestRead(
    protected val tx: Transaction,
    protected val records: RecordStore,
) : InstallationManifestRead {
    override fun readComplete(): DirectoryFacts {
        tx.memory()
        return try {
            completeDirectory()
        } catch (failure: TransactionFailed) {
            throw failure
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

private class MemoryManifestWrite(
    tx: Transaction,
    records: RecordStore,
    private val declarations: RecordDeclarations,
    private val layouts: Map<String, CurrentModuleLayout>,
    private val provisioned: Collection<CurrentModuleLayout>,
) : MemoryManifestRead(tx, records), InstallationManifestWrite {
    private data class Inspection(val facts: TableFacts, val row: Record?)

    private var inspection: Inspection? = null

    override fun register(artifacts: Set<String>): DirectoryFacts {
        tx.memory()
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
        tx.memory()
        inspection = null
        val declared = layouts[layout.artifactName]
        require(declared != null && declared.layoutIdentity == layout.layoutIdentity)
        val row = records.get(tx, null, ManifestTables.DIRECTORY, key(layout.artifactName), LockMode.EXCLUSIVE)
        return try {
            val facts = MemoryLayoutObservations(declarations, declared, provisioned).read(tx.memory())
            inspection = Inspection(facts, row)
            facts
        } catch (failure: Exception) {
            throw tx.aborting(ManifestUnreadable(failure))
        }
    }

    override fun remove(proof: EmptyModuleProof): Boolean {
        tx.memory()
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

/** Die logischen Tabellen des Nachweises; er führt jede Tabelle der geltenden Moduldeklaration [layout]. */
private class MemoryLayoutObservations(
    private val declarations: RecordDeclarations,
    private val layout: CurrentModuleLayout,
    provisioned: Collection<CurrentModuleLayout>,
) {
    private val proven = provisioned.filter { it.artifactName == layout.artifactName }

    fun read(memory: MemoryTransaction): TableFacts {
        val declared = readers(layout)
        check(proven.isNotEmpty()) { "Kein Nachweis der Modultabellen für ${layout.artifactName}" }
        val tableReaders = proven.map(::readers).fold(emptyMap<TableIdentity, (MemoryTransaction) -> Boolean>()) { all, own ->
            all + own
        }
        check(tableReaders.keys.containsAll(declared.keys)) { "Der Nachweis nennt nicht alle deklarierten Tabellen" }
        val observed = tableReaders.map { (table, empty) ->
            val state = if (empty(memory)) TableState.EMPTY else TableState.OCCUPIED
            TableFact(table, state)
        }
        return TableFacts(layout.artifactName, layout.layoutIdentity, tableReaders.keys, observed)
    }

    private fun readers(layout: CurrentModuleLayout): Map<TableIdentity, (MemoryTransaction) -> Boolean> = buildMap {
        for (table in layout.resourceArtifact?.let(declarations::resourceTables).orEmpty()) {
            put(identity("record", table)) { memory ->
                memory.entries(MemoryRecordStore.KIND).keys.none { (it.id as Pair<*, *>).first == table }
            }
        }
        for (snapshot in layout.snapshots) {
            val typeId = snapshot.typeId
            put(identity("object", typeId)) { memory ->
                memory.entries("object").values.none { (it as ObjectInstance).typeId == typeId }
            }
            put(identity("object-version", typeId)) { memory ->
                memory.entries("object-version").values.none { (it as ObjectVersionWithProvenance).instance.typeId == typeId }
            }
            for (relation in snapshot.relationDefinitions) {
                put(identity("relation", relation.relationId)) { memory ->
                    memory.entries("relation").values.none { (it as RelationInstance).relationTypeId == relation.relationId }
                }
            }
            for (property in snapshot.propertyDefinitions.filter { it.pseudonymization == Pseudonymization.DETERMINISTIC }) {
                put(identity("object-forms", typeId, property.attributeId)) { memory ->
                    memory.entries("object-forms").keys.none { key ->
                        val form = key.id as FormsKey
                        form.typeId == typeId && form.attributeId == property.attributeId
                    }
                }
                put(identity(MemoryValueForms.KIND, typeId, property.attributeId)) { memory ->
                    memory.entries(MemoryValueForms.KIND).keys.none { key ->
                        val form = key.id as ValueFormKey
                        form.typeId == typeId && form.attributeId == property.attributeId
                    }
                }
            }
        }
    }

    private fun identity(vararg coordinates: String): TableIdentity =
        TableIdentity(CanonicalJson.write(coordinates.toList()))
}
