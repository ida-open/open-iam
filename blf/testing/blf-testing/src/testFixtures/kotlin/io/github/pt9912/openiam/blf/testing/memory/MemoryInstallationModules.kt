package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Prüft alle Satzarten der Modulressource und der zugeordneten Typen über alle Mandanten. */
class MemoryInstallationModules(
    declarations: RecordDeclarations,
    snapshots: Collection<SchemaSnapshot>,
) {
    private val tables = declarations.tables.keys
    private val types = snapshots.map { it.typeId }.toSet()
    private val relations = snapshots.flatMap { it.relationDefinitions }.map { it.relationId }.toSet()

    fun tablesEmpty(tx: Transaction): Boolean {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        val memory = tx.memory()
        return memory.entries(MemoryRecordStore.KIND).keys.none { (it.id as Pair<*, *>).first in tables } &&
            listOf("object", "object-version").all { kind ->
                memory.entries(kind).values.none { (it as ObjectInstance).typeId in types }
            } && memory.entries("object-forms").keys.none { (it.id as FormsKey).typeId in types } &&
            memory.entries("relation").values.none { (it as RelationInstance).relationTypeId in relations }
    }
}
