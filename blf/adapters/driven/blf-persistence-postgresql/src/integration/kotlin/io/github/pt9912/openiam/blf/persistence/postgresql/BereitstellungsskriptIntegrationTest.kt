package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.MODULHERKUNFT_VORHER
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.ddl
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/** Übergebene Skripte, die die Transaktion der Bereitstellung selbst beenden, auf Kopien des Referenzschemas. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class BereitstellungsskriptIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val bestand = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
    private val alle = Modulnachweis.zuordnung(Modulnachweis.ressourcen() + Modulnachweis.typen())

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /**
     * Der Abbruch nennt die beendete Transaktion auch dann, wenn das Skript danach scheitert. Ein Fehler ohne eigene
     * Transaktionsanweisung bleibt der Fehler der Datenbank.
     *
     * @spec SPEC-256 Nr. 1 · ein Skript, das die gemeinsame Transaktion beendet, je Weg der Bereitstellung
     */
    @Test
    fun `H7 Ein Skript mit eigener Transaktionsanweisung bricht den Lauf mit einer Anweisung an den Betreiber ab`() {
        val anlage = "CREATE TABLE ext_neu (id uuid)"
        val skripte = listOf(
            "BEGIN; $anlage; COMMIT", "$anlage; COMMIT AND CHAIN", "ROLLBACK; $anlage",
            "$anlage; COMMIT; SELECT 1 / 0", "ROLLBACK; BEGIN; $anlage; COMMIT; SELECT 1 / 0",
            "$anlage; COMMIT; BEGIN; SELECT 1 / 0",
            "$anlage; COMMIT; BEGIN; $NAMENSGLEICH", "$anlage; COMMIT AND CHAIN; $NAMENSGLEICH",
            "$anlage; COMMIT; BEGIN; $NAMENSGLEICH; SELECT 1 / 0",
        )
        for (skript in skripte) for ((weg, lauf) in migrationen(skript)) {
            val url = ersteinrichtung()
            val vorher = nachweis(url)
            assertTransaktionBeendet("$weg: $skript") { verbunden(url, lauf) }
            assertTrue("ext_neu" in tabellen(url), "$weg: $skript")
            assertEquals(vorher, nachweis(url), "$weg: $skript")
        }
        for (ende in listOf("COMMIT", "COMMIT; SELECT 1 / 0")) {
            val url = umgebung.datenbank(MODULHERKUNFT_VORHER)
            val skript = "${ddl("modulherkunft")}; $ende"
            assertTransaktionBeendet("adoptModules: $ende") { uebernehmen(url, skript) }
            assertEquals(emptyList<String>(), nachweis(url), ende)
            assertFalse(Modulnachweis.austragen(url, Modulnachweis.typen()), ende)
        }
        for ((weg, lauf) in migrationen("$anlage; SELECT 1 / 0")) {
            val fehler = assertThrows<SQLException>(weg) { verbunden(ersteinrichtung(), lauf) }
            assertEquals("22012", fehler.sqlState, weg)
        }
    }

    /** @spec SPEC-256 Nr. 1 · dasselbe für das DDL einer Formtabelle der Werte */
    @Test
    fun `H10 Ein DDL der Formtabellen mit eigener Transaktionsanweisung bricht die Übernahme ab`() {
        for (ende in listOf("COMMIT", "COMMIT; SELECT 1 / 0")) {
            val url = Formtabellennachweis.vorher(umgebung)
            val vorher = nachweis(url)
            assertTransaktionBeendet(ende) { Formtabellennachweis.uebernehmen(url, "; $ende") }
            assertEquals(vorher, nachweis(url), ende)
        }
    }

    /** Enthält [fall] eine scheiternde Anweisung, nennt der Abbruch auch ihren Fehler und trägt ihn als Ursache. */
    private fun assertTransaktionBeendet(fall: String, lauf: () -> Unit) {
        val fehler = assertThrows<IllegalStateException>(fall) { lauf() }
        for (teil in listOf("beendet die Transaktion", "ohne Nachweis", "Sicherung von vor dem Lauf")) {
            assertTrue(teil in fehler.message.orEmpty(), "$fall: ${fehler.message}")
        }
        if ("SELECT 1 / 0" !in fall) return
        assertTrue("division by zero" in fehler.message.orEmpty(), "$fall: ${fehler.message}")
        assertEquals("22012", (fehler.cause as? SQLException)?.sqlState, fall)
    }

    /** Je Weg der Migration ein Lauf mit [ddl], dessen Ziel die Zuordnung des Ausgangs ist. */
    private fun migrationen(ddl: String): Map<String, (Connection) -> Unit> {
        val module = PostgresModuleMigration(alle, alle)
        return mapOf(
            "migrate" to { PostgresReplayCatalogSetup.migrate(it, bestand, bestand, ddl, module) },
            "migrateModules" to { PostgresReplayCatalogSetup.migrateModules(it, module, ddl) },
        )
    }

    private fun uebernehmen(url: String, ddl: String) =
        verbunden(url) { PostgresReplayCatalogSetup.adoptModules(it, alle.manifest, alle.manifest, ddl) }

    private fun ersteinrichtung(): String = umgebung.leereDatenbank().also { url ->
        umgebung.sql(url, ddl(REFERENZSCHEMA) + "\n" + PostgresReplayCatalogSetup.newInstallation(bestand, alle))
    }

    private fun nachweis(url: String) =
        werte(url, "SELECT manifest || stand || digest FROM blf_installation_module_origin")

    private fun tabellen(url: String) = werte(url, "SELECT tablename FROM pg_tables WHERE schemaname = 'public'")

    private fun werte(url: String, sql: String): List<String> = verbunden(url) { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun <T> verbunden(url: String, work: (Connection) -> T): T = DriverManager.getConnection(url).use(work)

    private companion object {
        /** Ein fester Name in der Form des Sicherungspunkts der Bereitstellung. */
        const val NAMENSGLEICH = "SAVEPOINT open_iam_bereitstellung"
    }
}
