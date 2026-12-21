package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Die Beobachtungsdomäne stammt aus der registrierten Ressourcen- und Snapshot-Schemaableitung. */
internal class PostgresInstallationModules(classLoader: ClassLoader, private val layout: CurrentModuleLayout) {
    private val tables = PostgresSchema.recordModuleTables(classLoader, listOfNotNull(layout.resourceArtifact)).keys +
        SnapshotSchemaTables.derive(layout.snapshots).keys

    fun inspect(tx: Transaction): TableFacts {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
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
}
