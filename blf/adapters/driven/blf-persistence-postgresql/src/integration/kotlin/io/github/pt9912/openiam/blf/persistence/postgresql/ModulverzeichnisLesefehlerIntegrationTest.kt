package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.CONFLICT
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.UNAVAILABLE
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Lesungen des Modulverzeichnisses an PostgreSQL, wenn der Server sie mit abgelaufener Sperrzeit oder verlorener
 * Verbindung beendet: an der Sperrtabelle, an den Einträgen und beim Prüfen, ob beide Tabellen die vorgesehenen sind.
 */
@ExtendWith(MitPersistenzUmgebung::class)
class ModulverzeichnisLesefehlerIntegrationTest {
    private val stellen = mapOf<String, (String) -> Boolean>(
        "Prüfung der Tabellen" to { "to_regclass" in it && "unnest" in it },
        "Sperrtabelle" to { "FROM blf_installation_module_lock " in it },
        "Zählung der Einträge" to { "count(*) FROM blf_installation_module " in it },
        "Seite der Einträge" to { "FROM blf_installation_module " in it && "count(*)" !in it },
    )
    private val arten = mapOf("55P03" to CONFLICT, "08006" to UNAVAILABLE)

    /**
     * @spec SPEC-446 Nr. 5 Fehler der Datenhaltung an beiden reservierten Tabellen, auch beim Nehmen der Sperre
     * @spec SPEC-441 Nr. 2 h) (5)
     */
    @Test
    fun `beide Tabellen des Modulverzeichnisses geben einen Fehler der Datenhaltung mit seiner Art weiter`(
        umgebung: PersistenzTestumgebung,
    ) {
        val quelle = Lesefehlerquelle(umgebung.datenbank(REFERENZSCHEMA))
        val store = PostgresInstallationManifestStore(Modulnachweis.quellen, emptyList())
        val zugaenge = mapOf<String, (Transaction) -> InstallationManifestRead>(
            "read" to store::read, "write" to store::write,
        )
        for ((zugang, oeffnen) in zugaenge) for ((stelle, trifft) in stellen) for ((state, art) in arten) {
            val fall = "$zugang, $stelle, $state"
            val seen = mutableListOf<Throwable>()
            val failure = assertThrows<TransactionFailed>(fall) {
                quelle.unit.execute(TransactionScope.Installation) { tx ->
                    quelle.failNext(state, trifft)
                    try {
                        oeffnen(tx).readComplete()
                    } catch (failed: Exception) {
                        seen += failed
                        throw failed
                    }
                }
            }
            assertEquals(listOf<Throwable>(failure), seen, fall)
            assertEquals(art, failure.kind, fall)
            assertEquals(state, (failure.cause as SQLException).sqlState, fall)
            quelle.unit.execute(TransactionScope.Installation) { tx -> oeffnen(tx).readComplete() }
        }
    }
}
