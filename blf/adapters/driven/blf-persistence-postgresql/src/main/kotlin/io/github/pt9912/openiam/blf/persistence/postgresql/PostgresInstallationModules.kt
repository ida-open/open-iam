package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope

/**
 * Die Beobachtungsdomäne sind die nachgewiesenen Tabellen des Artefakts, auch Historie und frühere Layouts. Der
 * Nachweis enthält dabei jede Tabelle der registrierten Ressourcen- und Snapshot-Schemaableitung. Fehlt er oder nennt er
 * eine davon nicht, endet die Beobachtung mit einer Ausnahme (SPEC-256 Nr. 1).
 */
internal class PostgresInstallationModules(classLoader: ClassLoader, private val layout: CurrentModuleLayout) {
    private val declared = PostgresSchema.recordModuleTables(classLoader, listOfNotNull(layout.resourceArtifact)).keys +
        SnapshotSchemaTables.derive(layout.snapshots).keys

    fun inspect(tx: Transaction): TableFacts {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        PublicModuleTables.requireSame(tx.jdbc(null), PublicModuleTables.proof)
        val modules = checkNotNull(ModuleOriginProof.read(JdbcRecordSql(tx.jdbc(null)))) {
            "Kein Nachweis der Modultabellen eingerichtet"
        }
        val proven = checkNotNull(modules.tables(layout.artifactName)) {
            "Der Nachweis nennt das Artefakt ${layout.artifactName} nicht"
        }
        check(proven.containsAll(declared)) { "Der Nachweis nennt nicht alle Tabellen von ${layout.artifactName}" }
        val expected = proven.map(::TableIdentity).toSet()
        return TableFacts(layout.artifactName, layout.layoutIdentity, expected, tx.observeModuleTables(expected))
    }
}

internal fun Transaction.observeModuleTables(tables: Set<TableIdentity>): List<TableFact> =
    jdbc(null).createStatement().use { statement ->
        tables.map { table ->
            val state = statement.executeQuery("SELECT 1 FROM public.${identifier(table.name)} LIMIT 1").use {
                if (it.next()) TableState.OCCUPIED else TableState.EMPTY
            }
            TableFact(table, state)
        }
    }
