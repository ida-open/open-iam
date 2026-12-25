package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.Modulnachweis.austragen
import io.github.pt9912.openiam.blf.persistence.postgresql.Modulnachweis.ressourcen
import io.github.pt9912.openiam.blf.persistence.postgresql.Modulnachweis.typen
import io.github.pt9912.openiam.blf.persistence.postgresql.Modulnachweis.zuordnung
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.FORMTABELLEN_VORHER
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.MODULHERKUNFT_VORHER
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.ddl
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.hinweg
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.Connection
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Nachweis der Modultabellen: Ersteinrichtung, Übernahme, Migration und die Werkzeugläufe auf Kopien des
 * Referenzschemas. Ob ein Modul ausgetragen wird, sagt [Modulnachweis.austragen].
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class ModultabellenNachweisIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val bestand = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
    private val alle = zuordnung(ressourcen() + typen())

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** @spec SPEC-256 Nr. 1 · Nachweis der Ersteinrichtung; das Austragen entfernt allein den Verzeichniseintrag */
    @Test
    fun `H1 Die Ersteinrichtung belegt leere Module und ihr Nachweis überlebt das Austragen`() {
        val url = ersteinrichtung(alle)
        val nachweis = nachweis(url)
        assertEquals(1, nachweis.size)
        for (layout in ressourcen() + typen()) {
            // Das Modul `blf-engine` trägt das Verzeichnis selbst; mit seinem Eintrag ist dessen Tabelle nie leer.
            assertEquals(layout.artifactName != "blf-engine", austragen(url, layout), layout.artifactName)
            assertEquals(nachweis, nachweis(url), layout.artifactName)
        }
    }

    /** @spec SPEC-428 Nr. 8 b) · eine Zeile allein im zweiten Mandanten hält das Modul der Ressource und das der Typen */
    @Test
    fun `H2 Eine Zeile allein im zweiten Mandanten verhindert das Austragen`() {
        val ressource = ersteinrichtung(alle)
        umgebung.sql(ressource, zaehler(ContractTenants.B.value))
        assertFalse(austragen(ressource, ressource("blf-catalog")))
        assertTrue(austragen(ressource, typen()))

        val typ = ersteinrichtung(alle)
        umgebung.sql(typ, objekt("obj_contract_other_object"))
        assertFalse(austragen(typ, typen()))
        assertTrue(austragen(typ, ressource("blf-catalog")))
    }

    /** @spec SPEC-256 Nr. 1 · eine Zeile allein in der Objekttabelle eines früheren Layouts */
    @Test
    fun `H3 Eine Zeile allein in der Objekttabelle eines früheren Layouts verhindert das Austragen`() =
        belegtImFrueherenLayout(objekt("obj_contract_other_object"))

    /** @spec SPEC-256 Nr. 1 · eine Zeile allein in der Historie eines früheren Layouts */
    @Test
    fun `H3 Eine Zeile allein in der Historie eines früheren Layouts verhindert das Austragen`() =
        belegtImFrueherenLayout(historie("obj_contract_other_object_history"))

    /** @spec SPEC-256 Nr. 1 · eine Zeile allein in der Tabelle einer früheren Ressource */
    @Test
    fun `H3 Eine Zeile allein in einer früheren Tabelle der Ressource verhindert das Austragen`() {
        // Die geltende Fassung von `blf-catalog` legt keine Tabelle mehr an.
        val heute = CurrentModuleLayout("blf-catalog", null, emptyList())
        val url = ersteinrichtung(zuordnung(ressourcen() + typen() + heute))
        assertTrue(austragen(url, heute))
        umgebung.sql(url, zaehler())
        assertFalse(austragen(url, heute))
    }

    /** @spec SPEC-428 Nr. 8 b) · eine Zeile allein in einer Tabelle, die keine Schemaressource mehr nennt */
    @Test
    fun `H3 Eine von Hand in die Zuordnung übernommene Tabelle verhindert das Austragen`() {
        val frueher = "table blf-security resource ext_frueher ext_frueher"
        val zeilen = alle.manifest.trimEnd().lines()
        val stelle = zeilen.indexOfLast { it.startsWith("table blf-security resource ") } + 1
        val unterlage = (zeilen.take(stelle) + frueher + zeilen.drop(stelle)).joinToString("\n", postfix = "\n")
        val url = ersteinrichtung(null)
        umgebung.sql(url, "CREATE TABLE ext_frueher (id uuid)")
        uebernehmen(url, PostgresModuleInventory.parse(unterlage))
        assertTrue(austragen(url, ressource("blf-security")))
        umgebung.sql(url, "INSERT INTO ext_frueher VALUES ('${UUID.randomUUID()}')")
        assertFalse(austragen(url, ressource("blf-security")))
    }

    /** @spec SPEC-428 Nr. 8 b) · eine Zeile allein in der Historie des geltenden Layouts */
    @Test
    fun `H3 Eine Zeile allein in der Historie des geltenden Layouts verhindert das Austragen`() {
        val url = ersteinrichtung(alle)
        umgebung.sql(url, historie("obj_contract_other_object_history"))
        assertFalse(austragen(url, typen()))
    }

    private fun belegtImFrueherenLayout(zeile: String) {
        val heute = CurrentModuleLayout(Modulnachweis.TYPEN, null, emptyList())
        val url = ersteinrichtung(zuordnung(ressourcen() + typen() + heute))
        assertTrue(austragen(url, heute))
        umgebung.sql(url, zeile)
        assertFalse(austragen(url, heute))
    }

    /** @spec SPEC-256 Nr. 1 · ohne eingerichteten Nachweis gibt es keinen Leerheitsbeleg */
    @Test
    fun `H4 Ohne Nachweis bleibt ein leeres Modul eingetragen`() {
        assertFalse(austragen(ersteinrichtung(null), typen()))
        assertFalse(austragen(umgebung.datenbank(MODULHERKUNFT_VORHER), typen()))
    }

    /** @spec SPEC-256 Nr. 1 · ein Artefakt, das der Nachweis nicht nennt, auch ohne eigene Tabellen */
    @Test
    fun `H4 Ein nicht genanntes Artefakt bleibt eingetragen`() {
        val url = ersteinrichtung(zuordnung(ressourcen() + typen("andere-typen")))
        assertFalse(austragen(url, typen()))
        assertFalse(austragen(url, CurrentModuleLayout("unbekannt", null, emptyList())))
        assertTrue(austragen(url, typen("andere-typen")))
    }

    /** @spec SPEC-256 Nr. 1 · der Nachweis nennt eine Tabelle der geltenden Deklaration nicht */
    @Test
    fun `H4 Ein Nachweis ohne eine deklarierte Tabelle hält den Eintrag`() {
        val name = "obj_contract_other_object_history"
        val andere = CurrentModuleLayout("andere-typen", null, DdlFixtureQuellen.registryStoreTypes)
        val vollstaendig = zuordnung(ressourcen() + typen() + andere)
        val luecke = PostgresModuleInventory.parse(vollstaendig.manifest.lineSequence()
            .filterNot { it.startsWith("table ${Modulnachweis.TYPEN} ") && it.endsWith(" $name") }.joinToString("\n"))
        val url = ersteinrichtung(luecke)
        assertFalse(austragen(url, typen()))
        assertTrue(austragen(url, andere))
    }

    /** @spec SPEC-256 Nr. 1 · eine veränderte Zuordnung und eine veränderte Prüfsumme */
    @Test
    fun `H4 Ein widersprüchlicher Nachweis hält den Eintrag`() {
        val leer = CurrentModuleLayout("blf-catalog", null, emptyList())
        val kuerzer = zuordnung(ressourcen("blf-catalog") + typen() + leer).manifest
        for (aenderung in listOf("manifest = '$kuerzer'", "digest = repeat('0', 64)", "manifest = manifest || ' '")) {
            val url = ersteinrichtung(alle)
            umgebung.sql(url, "UPDATE $NACHWEIS SET $aenderung")
            assertFalse(austragen(url, ressource("blf-catalog")), aenderung)
            assertFalse(austragen(url, typen()), aenderung)
        }
    }

    /** @spec SPEC-256 Nr. 1 · der Bestandskatalog wechselte, ohne dass der Nachweis folgte */
    @Test
    fun `H4 Ein Nachweis von einem anderen Stand hält den Eintrag`() {
        val url = ersteinrichtung(alle)
        val anderer = PostgresReplayInventory.layouts(
            listOf("contract_object", "contract_other_object", "spaeter"),
            listOf("contract_relation", "contract_relation_single"),
        )
        umgebung.sql(url, "UPDATE blf_installation_replay_catalog SET manifest = '${anderer.manifest}', " +
            "digest = '${Sha256.hex(anderer.manifest)}'")
        assertFalse(austragen(url, typen()))
        assertFalse(austragen(url, ressource("blf-catalog")))
    }

    /** @spec SPEC-256 Nr. 1 · ein genanntes Artefakt ohne Tabellen ist belegt leer */
    @Test
    fun `H5 Ein nachweislich tabellenloses Modul wird ausgetragen`() {
        val ohneTabellen = CurrentModuleLayout("test-ohne-tabellen", null, emptyList())
        val url = ersteinrichtung(zuordnung(ressourcen() + typen() + ohneTabellen))
        umgebung.sql(url, objekt("obj_contract_other_object"))
        assertTrue(austragen(url, ohneTabellen))
    }

    /** @spec SPEC-256 Nr. 1 · eine gemeinsame Tabelle zählt für beide Artefakte */
    @Test
    fun `H6 Eine gemeinsame belegte Tabelle hält beide Module`() {
        val zweites = typen("weitere-typen")
        val url = ersteinrichtung(zuordnung(ressourcen() + typen() + zweites))
        assertTrue(austragen(url, typen()))
        assertTrue(austragen(url, zweites))
        umgebung.sql(url, objekt("obj_contract_other_object"))
        assertFalse(austragen(url, typen()))
        assertFalse(austragen(url, zweites))
    }

    /** @spec SPEC-256 Nr. 1 · unvollständiges oder fehlendes Ausgangsinventar je Weg der Migration */
    @Test
    fun `H7 Eine Migration mit unvollständigem Ausgangsinventar ändert nichts`() {
        val unvollstaendig = Modulnachweis.ohne(alle, "obj_contract_other_object_history")
        for ((weg, lauf) in migrationen(unvollstaendig, alle)) {
            val url = ersteinrichtung(alle)
            val vorher = stand(url)
            assertThrows<IllegalStateException>(weg) { verbunden(url, lauf) }
            assertEquals(vorher, stand(url), weg)
        }
        val url = ersteinrichtung(alle)
        val vorher = stand(url)
        assertThrows<IllegalStateException> {
            verbunden(url) { PostgresReplayCatalogSetup.migrate(it, bestand, bestand, NEUE_SPALTE) }
        }
        assertEquals(vorher, stand(url))
    }

    /** @spec SPEC-256 Nr. 1 · Schema und Nachweis fallen gemeinsam zurück, je Weg der Bereitstellung */
    @Test
    fun `H7 Eine scheiternde Schemaänderung lässt Schema und Nachweis unverändert`() {
        val scheitert = "$NEUE_SPALTE; SELECT 1 / 0"
        for ((weg, lauf) in migrationen(alle, alle, scheitert)) {
            val url = ersteinrichtung(alle)
            val vorher = stand(url)
            assertThrows<Exception>(weg) { verbunden(url, lauf) }
            assertEquals(vorher, stand(url), weg)
        }
        val ohne = umgebung.datenbank(MODULHERKUNFT_VORHER)
        val vorher = stand(ohne)
        assertThrows<Exception> { uebernehmen(ohne, alle, ddl = "${ddl("modulherkunft")}; SELECT 1 / 0") }
        assertEquals(vorher, stand(ohne))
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
        )
        for (skript in skripte) for ((weg, lauf) in migrationen(alle, alle, skript)) {
            val url = ersteinrichtung(alle)
            val vorher = nachweis(url)
            assertTransaktionBeendet("$weg: $skript") { verbunden(url, lauf) }
            assertTrue("ext_neu" in tabellen(url), "$weg: $skript")
            assertEquals(vorher, nachweis(url), "$weg: $skript")
        }
        for (ende in listOf("COMMIT", "COMMIT; SELECT 1 / 0")) {
            val url = umgebung.datenbank(MODULHERKUNFT_VORHER)
            val skript = "${ddl("modulherkunft")}; $ende"
            assertTransaktionBeendet("adoptModules: $ende") { uebernehmen(url, alle, ddl = skript) }
            assertEquals(emptyList<String>(), nachweis(url), ende)
            assertFalse(austragen(url, typen()), ende)
        }
        for ((weg, lauf) in migrationen(alle, alle, "$anlage; SELECT 1 / 0")) {
            val fehler = assertThrows<java.sql.SQLException>(weg) { verbunden(ersteinrichtung(alle), lauf) }
            assertEquals("22012", fehler.sqlState, weg)
        }
    }

    /** @spec SPEC-256 Nr. 1 · dasselbe für das DDL einer Formtabelle der Werte */
    @Test
    fun `H10 Ein DDL der Formtabellen mit eigener Transaktionsanweisung bricht die Übernahme ab`() {
        for (ende in listOf("COMMIT", "COMMIT; SELECT 1 / 0")) {
            val url = vorFormtabellen()
            val vorher = nachweis(url)
            assertTransaktionBeendet(ende) { formtabellen(url, "; $ende") }
            assertEquals(vorher, nachweis(url), ende)
        }
    }

    /** @spec SPEC-256 Nr. 1 · ein Nachweis, der nach dem DDL nicht entsteht, nimmt auch das DDL zurück */
    @Test
    fun `H7 Ein scheiternder Nachweis nimmt die Schemaänderung zurück`() {
        // Das Ziel nennt die Tabelle, die das DDL anlegt, nicht.
        for ((weg, lauf) in migrationen(alle, alle, "CREATE TABLE ext_neu (id uuid)")) {
            val url = ersteinrichtung(alle)
            val vorher = stand(url)
            assertThrows<Exception>(weg) { verbunden(url, lauf) }
            assertEquals(vorher, stand(url), weg)
        }
        // Die Übernahme legt ihre eigene Tabelle an, bevor die Zuordnung scheitert.
        val ohne = umgebung.datenbank(MODULHERKUNFT_VORHER)
        val vorher = stand(ohne)
        val luecke = Modulnachweis.ohne(alle, "obj_contract_other_object_history")
        assertThrows<Exception> { uebernehmen(ohne, luecke) }
        assertEquals(vorher, stand(ohne))
    }

    /** @spec SPEC-256 Nr. 1 · gelungene Migration je Weg; ohne Nachweis davor entsteht keiner */
    @Test
    fun `H7 Eine gelungene Migration schreibt einen bestehenden Nachweis fort und legt keinen an`() {
        val ziel = zuordnung(ressourcen() + typen() + CurrentModuleLayout("neu-ohne-tabellen", null, emptyList()))
        for ((weg, lauf) in migrationen(alle, ziel)) {
            val url = ersteinrichtung(alle)
            verbunden(url, lauf)
            assertEquals(ziel.manifest, zuordnungIn(url), weg)
            val ohne = ersteinrichtung(null)
            verbunden(ohne, lauf)
            assertEquals(emptyList<String>(), nachweis(ohne), weg)
        }
    }

    /** @spec SPEC-256 Nr. 1 · Restore ohne Nachweis und Übernahme gegen das Inventar des Sicherungsstands */
    @Test
    fun `H8 Eine Sicherung ohne Nachweis verlangt die Übernahme mit ihrem eigenen Inventar`() {
        val url = umgebung.wiederhergestellteKopie(umgebung.datenbank(MODULHERKUNFT_VORHER))
        assertFalse(austragen(url, typen()))
        // Die Anwendung ordnet dieselben Tabellen heute einem anderen Artefakt zu.
        val heute = zuordnung(ressourcen() + typen("andere-typen"))
        // Die Tabelle des Verzeichnisses gehört zu `blf-engine` und führt seit dem ersten Eintrag Zeilen.
        eintragen(url, "blf-engine")
        val vorher = stand(url)
        for ((sicherung, migration) in listOf(alle to heute, heute to alle)) {
            val fehler = assertThrows<IllegalStateException> { uebernehmen(url, sicherung, migration) }
            assertTrue("weicht vom Inventar" in fehler.message.orEmpty(), fehler.message)
        }
        assertEquals(vorher, stand(url))
        assertFalse(austragen(url, typen()))
        uebernehmen(url, alle)
        assertEquals(alle.manifest, zuordnungIn(url))
        assertTrue(austragen(url, typen()))
    }

    /** @spec SPEC-256 Nr. 1 · ein Restore stellt den Nachweis mit den Datentabellen desselben Stands wieder her */
    @Test
    fun `H8 Eine Sicherung mit Nachweis trägt ihn in die Wiederherstellung`() {
        val quelle = ersteinrichtung(alle)
        val url = umgebung.wiederhergestellteKopie(quelle)
        assertEquals(nachweis(quelle), nachweis(url))
        assertTrue(austragen(url, typen()))
    }

    /** @spec SPEC-256 Nr. 1 · Übernahme eines Bestands, dessen Nachweis nicht mehr gilt */
    @Test
    fun `H8 Die Übernahme ersetzt einen widersprüchlichen Nachweis`() {
        val url = ersteinrichtung(alle)
        umgebung.sql(url, "UPDATE $NACHWEIS SET digest = 'x'")
        assertFalse(austragen(url, typen()))
        eintragen(url, "blf-engine")
        uebernehmen(url, alle)
        assertTrue(austragen(url, typen()))
    }

    /**
     * @spec SPEC-256 Nr. 1 · Vergleich der Zuordnung mit dem physischen Schema
     * @spec SPEC-256 Nr. 5 · je Präfix eine Tabelle ohne Zuordnung
     */
    @Test
    fun `H9 Eine Tabelle ohne Zuordnung verhindert den Nachweis je Präfix`() {
        for (praefix in listOf("obj", "rel", "pfm", "pfv", "blf", "iam", "ext")) {
            val fremd = "${praefix}_fremd"
            val url = ersteinrichtung(null)
            umgebung.sql(url, "CREATE TABLE $fremd (id uuid)")
            val vorher = stand(url)
            assertNamesTable(fremd) { uebernehmen(url, alle) }
            assertEquals(vorher, stand(url), praefix)
        }
        val geteilt = ersteinrichtung(null)
        umgebung.sql(geteilt, "CREATE TABLE ext_geteilt (id uuid) PARTITION BY HASH (id)")
        assertNamesTable("ext_geteilt") { uebernehmen(geteilt, alle) }
        val anwendung = ersteinrichtung(null)
        umgebung.sql(anwendung, "CREATE TABLE kundentabelle (id uuid)")
        uebernehmen(anwendung, alle)
        assertTrue(austragen(anwendung, typen()))
    }

    /** @spec SPEC-256 Nr. 1 · Vergleich mit dem physischen Schema bei Ersteinrichtung, Migration und Werkzeuglauf */
    @Test
    fun `H9 Eine Tabelle ohne Zuordnung verhindert den Nachweis auf jedem Weg`() {
        for ((weg, lauf) in migrationen(alle, alle)) {
            val url = ersteinrichtung(alle)
            umgebung.sql(url, "CREATE TABLE ext_fremd (id uuid)")
            val vorher = stand(url)
            assertNamesTable("ext_fremd") { verbunden(url, lauf) }
            assertEquals(vorher, stand(url), weg)
        }
        val leer = umgebung.leereDatenbank()
        val skript = ddl(REFERENZSCHEMA) + "\nCREATE TABLE ext_fremd (id uuid);\n"
        assertNamesTable("ext_fremd") {
            umgebung.sql(leer, skript + PostgresReplayCatalogSetup.newInstallation(bestand, alle))
        }
        assertEquals(emptyList<String>(), tabellen(leer))

        val prozess = vorProzessaktivierung()
        umgebung.sql(prozess, "CREATE TABLE ext_fremd (id uuid)")
        val vorher = stand(prozess)
        assertNamesTable("ext_fremd") { prozessaktivierung(prozess) }
        assertEquals(vorher, stand(prozess))
    }

    /** @spec SPEC-256 Nr. 1 · eine Zuordnung, die eine Tabelle nennt, die es nicht gibt, je Weg der Bereitstellung */
    @Test
    fun `H9 Eine genannte Tabelle ohne Bestand verhindert den Nachweis`() {
        val fehlend = "blf_pseudonymization_run"
        val url = ersteinrichtung(null)
        umgebung.sql(url, "DROP TABLE $fehlend")
        eintragen(url, Modulnachweis.TYPEN, *DdlFixtureQuellen.REFERENZ_MODULE.toTypedArray())
        val vorher = stand(url)
        assertNamesTable(fehlend) { uebernehmen(url, alle) }
        assertEquals(vorher, stand(url))

        for ((weg, lauf) in migrationen(alle, alle, "DROP TABLE $fehlend")) {
            val bestehend = ersteinrichtung(alle)
            val davor = stand(bestehend)
            assertNamesTable(fehlend) { verbunden(bestehend, lauf) }
            assertEquals(davor, stand(bestehend), weg)
        }
        val leer = umgebung.leereDatenbank()
        val skript = ddl(REFERENZSCHEMA) + "\nDROP TABLE $fehlend;\n"
        assertNamesTable(fehlend) {
            umgebung.sql(leer, skript + PostgresReplayCatalogSetup.newInstallation(bestand, alle))
        }
        assertEquals(emptyList<String>(), tabellen(leer))
    }

    /** @spec SPEC-256 Nr. 1 · `process-activation-upgrade` schreibt den Nachweis je neuer Tabelle fort */
    @Test
    fun `H10 Die Einrichtung der Prozessaktivierung schreibt den Nachweis fort`() {
        val prozess = ressource("blf-process")
        val zeilen = mapOf(
            "blf_process_abort" to "(activated_at, actor_issuer, actor_principal_id, below_sequence, causes, " +
                "definition_id, package_id, pending, tenant_id) VALUES ('', '', '', 1, '', 'd', 'p', '', '$B')",
            "blf_process_effective" to "(definition_id, effective_from, package_id, tenant_id) VALUES ('d', '', 'p', '$B')",
        )
        for ((tabelle, zeile) in zeilen) {
            val url = vorProzessaktivierung()
            prozessaktivierung(url)
            assertEquals(alle.manifest, zuordnungIn(url))
            assertTrue(austragen(url, prozess))
            umgebung.sql(url, "INSERT INTO $tabelle $zeile")
            assertFalse(austragen(url, prozess), tabelle)
        }
    }

    /** @spec SPEC-256 Nr. 1 · `value-form-upgrade` schreibt den Nachweis des Artefakts mit dem Typ fort */
    @Test
    fun `H10 Die Übernahme in Formtabellen schreibt den Nachweis fort`() {
        for (tabelle in DdlFixtureQuellen.FORMTABELLEN.values) {
            val url = vorFormtabellen()
            assertEquals(3, formtabellen(url).installed.size)
            assertEquals(zuordnung(formLayouts).manifest, zuordnungIn(url))
            for (typen in formTypen) assertTrue(austragen(url, typen), typen.artifactName)
            umgebung.sql(url, "SET session_replication_role = replica; INSERT INTO $tabelle " +
                "(form, id, key_id, tenant_id, value_form) VALUES ('f', '${UUID.randomUUID()}', 'k', '$B', 'v')")
            for (typen in formTypen) assertFalse(austragen(url, typen), "$tabelle ${typen.artifactName}")
        }
    }

    /** @spec SPEC-256 Nr. 1 · die nachgerüstete Lauftabelle der Pseudonymisierung steht im Nachweis */
    @Test
    fun `H10 Die Nachrüstung der Lauftabelle schreibt den Nachweis fort`() {
        val lauftabelle = "blf_pseudonymization_run"
        val vorher = Modulnachweis.ohne(alle, lauftabelle)
        val url = umgebung.datenbank(REFERENZSCHEMA)
        umgebung.sql(url, "DROP TABLE $lauftabelle")
        uebernehmen(url, vorher)
        assertFalse(austragen(url, ressource("blf-security")))
        val fortgeschrieben = verbunden(url) {
            PostgresReplayCatalogSetup.migrateModules(it, PostgresModuleMigration(vorher, alle),
                hinweg("pseudonymization-run-upgrade"))
        }
        assertTrue(fortgeschrieben)
        assertEquals(alle.manifest, zuordnungIn(url))
        assertTrue(austragen(url, ressource("blf-security")))
        umgebung.sql(url, "INSERT INTO $lauftabelle (attempts, attribute_id, causes, kind, lease_version, next_run_at, " +
            "processed, run_id, started_at, status, tenant_id, type_id) VALUES (0, 'a', '', 'REKEY_VAULT', 0, now(), 0, " +
            "'${UUID.randomUUID()}', now(), 'OPEN', '$B', 't')")
        assertFalse(austragen(url, ressource("blf-security")))
    }

    /** @spec SPEC-256 Nr. 1 · die nachgerüstete Freigabeliste der Installation, eine Tabelle ohne Mandanten */
    @Test
    fun `H10 Die Nachrüstung der Freigabeliste der Installation schreibt den Nachweis fort`() {
        val liste = "blf_installation_allowlist"
        val vorher = Modulnachweis.ohne(alle, liste)
        val anlage = ddl(REFERENZSCHEMA).split(';').single { it.trimStart().startsWith("CREATE TABLE \"$liste\"") }
        val url = umgebung.datenbank(REFERENZSCHEMA)
        umgebung.sql(url, "DROP TABLE $liste")
        uebernehmen(url, vorher)
        assertFalse(austragen(url, ressource("blf-catalog")))
        verbunden(url) {
            PostgresReplayCatalogSetup.migrateModules(it, PostgresModuleMigration(vorher, alle), anlage)
        }
        assertEquals(alle.manifest, zuordnungIn(url))
        assertTrue(austragen(url, ressource("blf-catalog")))
        umgebung.sql(url, "INSERT INTO $liste (entries, version) VALUES ('[]', 1)")
        assertFalse(austragen(url, ressource("blf-catalog")))
    }

    /** @spec SPEC-256 Nr. 1 · ohne Nachweis legt kein Werkzeuglauf einen an; ein widersprüchlicher hält ihn an */
    @Test
    fun `H10 Ein Werkzeuglauf legt keinen Nachweis an und weist einen widersprüchlichen ab`() {
        val laeufe: Map<String, Pair<() -> String, (String) -> Any>> = mapOf(
            "Prozessaktivierung" to (::vorProzessaktivierung to { url: String -> prozessaktivierung(url) }),
            "Formtabellen" to (::vorFormtabellen to { url: String -> formtabellen(url) }),
        )
        for ((name, lauf) in laeufe) {
            val (aufbau, werkzeug) = lauf
            val ohne = aufbau().also { umgebung.sql(it, "DELETE FROM $NACHWEIS") }
            werkzeug(ohne)
            assertEquals(emptyList<String>(), nachweis(ohne), name)
            val ohneKatalog = aufbau().also {
                umgebung.sql(it, "DELETE FROM $NACHWEIS; DELETE FROM blf_installation_replay_catalog")
            }
            werkzeug(ohneKatalog)
            assertEquals(emptyList<String>(), nachweis(ohneKatalog), name)
            val alt = aufbau().also { umgebung.sql(it, "DROP TABLE $NACHWEIS") }
            werkzeug(alt)
            assertFalse(NACHWEIS in tabellen(alt), name)
            val falsch = aufbau().also { umgebung.sql(it, "UPDATE $NACHWEIS SET digest = 'x'") }
            val vorher = stand(falsch)
            assertThrows<IllegalStateException>(name) { werkzeug(falsch) }
            assertEquals(vorher, stand(falsch), name)
        }
    }

    /** @spec SPEC-256 Nr. 1 · die Registrierung in der Laufzeit verändert den Nachweis nicht */
    @Test
    fun `H11 Das Eintragen eines weiteren Moduls ergänzt den Nachweis nicht`() {
        val url = ersteinrichtung(alle)
        val nachweis = nachweis(url)
        val weiteres = CurrentModuleLayout("weiteres", null, emptyList())
        val dazu = typen("weitere-typen")
        val store = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(weiteres, dazu, typen()))
        PostgresUnitOfWork { DriverManager.getConnection(url) }.execute(TransactionScope.Installation) { tx ->
            store.write(tx).register(setOf(weiteres.artifactName, dazu.artifactName, Modulnachweis.TYPEN))
        }
        assertEquals(nachweis, nachweis(url))
        assertFalse(austragen(url, weiteres))
        assertFalse(austragen(url, dazu))
        assertEquals(nachweis, nachweis(url))
    }

    /** @spec SPEC-256 Nr. 1 · eine fortbestehende Tabelle behält ihre Zuordnung */
    @Test
    fun `H12 Keine Bereitstellung entzieht einer bestehenden Tabelle ihr Artefakt`() {
        val beide = zuordnung(ressourcen() + typen() + typen("weitere-typen"))
        for (ziel in listOf(alle, Modulnachweis.ohne(beide, "obj_contract_other_object").let { ohne ->
            // Allein das erste Artefakt behält die Tabelle.
            PostgresModuleInventory.parse(beide.manifest.lineSequence().filterNot {
                it.startsWith("table weitere-typen ") && it !in ohne.manifest.lines()
            }.joinToString("\n"))
        })) {
            for ((weg, lauf) in migrationen(beide, ziel) + uebernahme(ziel)) {
                val url = ersteinrichtung(beide)
                val vorher = stand(url)
                val fehler = assertThrows<IllegalStateException>(weg) { verbunden(url, lauf) }
                assertTrue("obj_contract_other_object (weitere-typen)" in fehler.message.orEmpty(), weg)
                assertEquals(vorher, stand(url), weg)
            }
        }
    }

    /** @spec SPEC-256 Nr. 1 · mit dem Entfernen seiner Tabelle entfällt ein altes Layout aus der Zuordnung */
    @Test
    fun `H12 Mit der Tabelle entfällt ihre Zuordnung`() {
        val lauftabelle = "blf_pseudonymization_run"
        val ziel = Modulnachweis.ohne(alle, lauftabelle)
        for ((weg, lauf) in migrationen(alle, ziel, "DROP TABLE $lauftabelle")) {
            val url = ersteinrichtung(alle)
            verbunden(url, lauf)
            assertEquals(ziel.manifest, zuordnungIn(url), weg)
        }
    }

    /** @spec SPEC-256 Nr. 1 · keine Zuordnung belegter Tabellen an ein nicht eingetragenes Artefakt */
    @Test
    fun `H13 Belegte Tabellen fallen keinem nicht eingetragenen Modul zu`() {
        val neu = typen("neue-typen")
        val ziel = zuordnung(ressourcen() + typen() + neu)
        for ((weg, lauf) in migrationen(alle, ziel) + uebernahme(ziel)) {
            val url = ersteinrichtung(alle)
            umgebung.sql(url, historie("obj_contract_other_object_history"))
            val vorher = stand(url)
            val fehler = assertThrows<IllegalStateException>(weg) { verbunden(url, lauf) }
            assertTrue("obj_contract_other_object_history (neue-typen)" in fehler.message.orEmpty(), weg)
            assertEquals(vorher, stand(url), weg)

            eintragen(url, "neue-typen")
            verbunden(url, lauf)
            assertFalse(austragen(url, neu), weg)

            val leer = ersteinrichtung(alle)
            verbunden(leer, lauf)
            assertTrue(austragen(leer, neu), weg)
        }
    }

    /** @spec SPEC-256 Nr. 1 · dasselbe bei der ersten Übernahme und bei der über einen nicht mehr gültigen Nachweis */
    @Test
    fun `H13 Die erste Übernahme ordnet Daten keinem ausgetragenen Modul zu`() {
        val aufbauten = mapOf(
            "ohne Tabelle des Nachweises" to { umgebung.datenbank(MODULHERKUNFT_VORHER) },
            "ohne Nachweis" to { ersteinrichtung(null) },
            "ungültiger Nachweis" to {
                ersteinrichtung(alle).also { umgebung.sql(it, "UPDATE $NACHWEIS SET digest = 'x'") }
            },
        )
        for ((name, aufbau) in aufbauten) {
            val url = aufbau()
            umgebung.sql(url, historie("obj_contract_other_object_history"))
            val vorher = stand(url)
            val fehler = assertThrows<IllegalStateException>(name) { uebernehmen(url, alle) }
            assertTrue("obj_contract_other_object_history (${Modulnachweis.TYPEN})" in fehler.message.orEmpty(), name)
            assertEquals(vorher, stand(url), name)
            eintragen(url, Modulnachweis.TYPEN, "blf-engine")
            uebernehmen(url, alle)
            assertFalse(austragen(url, typen()), name)
        }
    }

    private fun eintragen(url: String, vararg namen: String) = umgebung.sql(url,
        "INSERT INTO blf_installation_module (module_name) VALUES ${namen.joinToString { "('$it')" }}")

    /** Je Weg der Migration ein Lauf von [ausgang] nach [ziel] mit [ddl] auf dem Referenzschema. */
    private fun migrationen(
        ausgang: PostgresModuleInventory, ziel: PostgresModuleInventory, ddl: String = NEUE_SPALTE,
    ): Map<String, (Connection) -> Unit> {
        val module = PostgresModuleMigration(ausgang, ziel)
        return mapOf(
            "migrate" to { PostgresReplayCatalogSetup.migrate(it, bestand, bestand, ddl, module) },
            "migrateModules" to { PostgresReplayCatalogSetup.migrateModules(it, module, ddl) },
        )
    }

    private fun uebernahme(ziel: PostgresModuleInventory): Map<String, (Connection) -> Unit> =
        mapOf("adoptModules" to { PostgresReplayCatalogSetup.adoptModules(it, ziel.manifest, ziel.manifest, "") })

    private fun uebernehmen(
        url: String, sicherung: PostgresModuleInventory, migration: PostgresModuleInventory = sicherung,
        ddl: String = ddl("modulherkunft"),
    ) = verbunden(url) { PostgresReplayCatalogSetup.adoptModules(it, sicherung.manifest, migration.manifest, ddl) }

    /** Eine leere Datenbank mit dem Referenzschema und dem Nachweis [module] aus demselben Skript. */
    private fun ersteinrichtung(module: PostgresModuleInventory?): String = umgebung.leereDatenbank().also { url ->
        umgebung.sql(url, ddl(REFERENZSCHEMA) + "\n" + PostgresReplayCatalogSetup.newInstallation(bestand, module))
    }

    private fun vorProzessaktivierung(): String {
        val neu = arrayOf("blf_process_abort", "blf_process_effective")
        return umgebung.datenbank(REFERENZSCHEMA).also { url ->
            umgebung.sql(url, "DROP TABLE ${neu.joinToString()}")
            uebernehmen(url, Modulnachweis.ohne(alle, *neu))
        }
    }

    private fun prozessaktivierung(url: String) = verbunden(url) {
        ProcessActivationUpgradeFixture.install(it, ddl("prozessaktivierung"))
    }

    /** Zwei Artefakte tragen die Typen mit Formtabellen der Werte. */
    private val formTypen = listOf("form-typen", "weitere-form-typen")
        .map { CurrentModuleLayout(it, null, DdlFixtureQuellen.valueFormTypes) }
    private val formLayouts = formTypen + ressource("blf-process") + ressource("blf-engine")

    /** `formtabellen-vorher` mit dem Modulverzeichnis und dem Nachweis seiner Tabellen. */
    private fun vorFormtabellen(): String = umgebung.datenbank(FORMTABELLEN_VORHER).also { url ->
        umgebung.sql(url, ddl(REFERENZSCHEMA).split(';')
            .filter { it.trimStart().startsWith("CREATE TABLE \"blf_installation_module") && "module_origin" !in it }
            .joinToString(";"))
        uebernehmen(url, Modulnachweis.ohne(zuordnung(formLayouts), *DdlFixtureQuellen.FORMTABELLEN.values.toTypedArray()))
    }

    private fun formtabellen(url: String, zusatz: String = ""): ValueFormUpgradeResult = verbunden(url) { connection ->
        PostgresValueFormUpgrade.install(connection, DdlFixtureQuellen.FORMTABELLEN.map { (paar, name) ->
            val typ = if (paar == "formtabelle-code") "contract_other_object" else "contract_object"
            ValueFormTable(name, "obj_$typ", hinweg(paar).trimEnd().removeSuffix(";") + zusatz)
        }, Duration.ofDays(14), Instant.now())
    }

    private fun assertTransaktionBeendet(fall: String, lauf: () -> Unit) {
        val fehler = assertThrows<IllegalStateException>(fall) { lauf() }
        for (teil in listOf("beendet die Transaktion", "ohne Nachweis", "Sicherung von vor dem Lauf")) {
            assertTrue(teil in fehler.message.orEmpty(), "$fall: ${fehler.message}")
        }
    }

    private fun assertNamesTable(tabelle: String, lauf: () -> Unit) {
        val fehler = assertThrows<java.sql.SQLException>(tabelle) { lauf() }
        assertTrue(tabelle in fehler.message.orEmpty(), fehler.message)
    }

    private fun ressource(name: String) = CurrentModuleLayout(name, name, emptyList())

    private fun objekt(tabelle: String) = "INSERT INTO $tabelle (tenant_id, id, schema_version, version) " +
        "VALUES ('$B', '${UUID.randomUUID()}', '', 1)"

    private fun historie(tabelle: String) = "INSERT INTO $tabelle (tenant_id, id, schema_version, version, state) " +
        "VALUES ('$B', '${UUID.randomUUID()}', '', 1, '{}')"

    private fun zaehler(mandant: String = B) =
        "INSERT INTO blf_rule_package_sequence (counter_id, last_sequence, tenant_id) VALUES ('probe', 1, '$mandant')"

    /** Tabellen, Spalten, Bestandskatalog, Nachweis und Modulverzeichnis. */
    private fun stand(url: String): List<List<String>> = listOf(
        werte(url, "SELECT table_name || '.' || column_name FROM information_schema.columns " +
            "WHERE table_schema = 'public' ORDER BY 1"),
        werte(url, "SELECT manifest || digest FROM blf_installation_replay_catalog"),
        if (NACHWEIS in tabellen(url)) nachweis(url) else emptyList(),
        werte(url, "SELECT module_name FROM blf_installation_module ORDER BY 1"),
    )

    /** Die Zuordnung des Nachweises; ob er gilt, sagt das Austragen. */
    private fun zuordnungIn(url: String): String? = werte(url, "SELECT manifest FROM $NACHWEIS").singleOrNull()

    private fun nachweis(url: String) = werte(url, "SELECT manifest || stand || digest FROM $NACHWEIS")

    private fun tabellen(url: String) = werte(url, "SELECT tablename FROM pg_tables WHERE schemaname = 'public'")

    private fun werte(url: String, sql: String): List<String> = verbunden(url) { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun <T> verbunden(url: String, work: (Connection) -> T): T = DriverManager.getConnection(url).use(work)

    private companion object {
        const val NACHWEIS = "blf_installation_module_origin"
        const val NEUE_SPALTE = "ALTER TABLE blf_rule_package_sequence ADD COLUMN probe text"
        val B: String = ContractTenants.B.value
    }
}
