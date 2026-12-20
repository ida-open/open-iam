package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Tabellen einer gebundenen Schemaressource und ihrer registrierten Typen nach SPEC-428 Nr. 8 b). */
class PostgresInstallationModules(
    classLoader: ClassLoader,
    resourceArtifact: String?,
    snapshots: Collection<SchemaSnapshot>,
) {
    private val tables = PostgresSchema.recordModuleTables(classLoader, listOfNotNull(resourceArtifact)).keys +
        SnapshotSchemaTables.derive(snapshots).keys

    fun tablesEmpty(tx: Transaction): Boolean {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        val connection = tx.jdbc(null)
        return connection.createStatement().use { statement ->
            tables.all { table ->
                statement.executeQuery("SELECT 1 FROM ${identifier(table)} LIMIT 1").use {
                    !it.next()
                }
            }
        }
    }
}
