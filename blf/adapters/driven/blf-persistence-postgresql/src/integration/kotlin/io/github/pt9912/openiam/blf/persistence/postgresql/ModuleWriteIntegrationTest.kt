package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MitPersistenzUmgebung::class)
class ModuleWriteIntegrationTest {
    /** @spec SPEC-386 Nr. 6 · K9 Rechte-Lesesicht sperrt die gelesene Mandantenzeile und verbietet Schreiben */
    @Test
    fun `der Lesestand hält die gemeinsame Zeilensperre und weist die UPDATE-Anweisung ab`(
        umgebung: PersistenzTestumgebung,
    ) {
        val url = umgebung.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val snapshot = PostgresUnitOfWork.rightsSnapshot { DriverManager.getConnection(url) }
        val tenants = PostgresTenantRegistry()
        val tenant = ContractTenants.A
        snapshot.execute(TransactionScope.Tenant(tenant)) { tx ->
            val current = checkNotNull(tenants.find(tx, tenant, LockMode.SHARED))
            connect(url) { other ->
                other.prepareStatement("SELECT tenant_id FROM blf_tenant WHERE tenant_id = ? FOR UPDATE NOWAIT").use {
                    it.setString(1, tenant.value)
                    assertEquals("55P03", assertThrows<SQLException> { it.executeQuery().close() }.sqlState)
                }
            }
            assertThrows<IllegalStateException> { tenants.update(tx, current, current.version) }
            assertEquals(current, tenants.find(tx, tenant, LockMode.SHARED))
        }
    }

    /** @spec SPEC-256 Nr. 1 · K4 Übernahme mit bisherigem Nachweis */
    @Test
    fun `Übernahme sperrt bisherige und neue Artefakte vor der ersten wartenden Sperre`(db: PersistenzTestumgebung) {
        migration(db) { connection, change ->
            PostgresReplayCatalogSetup.adoptModules(connection, change.target.manifest, change.target.manifest, "")
        }
    }

    /** @spec SPEC-256 Nr. 1 · K4 Migration allein der Modultabellen */
    @Test
    fun `Modulwechsel sperrt bisherige und neue Artefakte vor der ersten wartenden Sperre`(db: PersistenzTestumgebung) {
        migration(db) { connection, change -> PostgresReplayCatalogSetup.migrateModules(connection, change, "SELECT 1") }
    }

    /** @spec SPEC-256 Nr. 1 · K4 gemeinsame Migration mit dem Bestandskatalog */
    @Test
    fun `Katalogwechsel sperrt bisherige und neue Artefakte vor der ersten wartenden Sperre`(db: PersistenzTestumgebung) {
        val catalog = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
        migration(db) { connection, change ->
            PostgresReplayCatalogSetup.migrate(connection, catalog, catalog, "SELECT 1", change)
        }
    }

    /** @spec SPEC-386 Nr. 6 · K9 Das Zeitbudget der Policy erhält die Schreibsperre. */
    @Test
    fun `die Verbindung im Zeitbudget der Policy weist das UPDATE ab`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val snapshot = PostgresUnitOfWork.rightsSnapshot { DriverManager.getConnection(url) }
        val tenants = PostgresTenantRegistry()
        val tenant = ContractTenants.A
        snapshot.execute(TransactionScope.Tenant(tenant)) { tx ->
            val current = checkNotNull(tenants.find(tx, tenant, LockMode.SHARED))
            val view = PostgresPolicyDataSource(emptyList()).view(tx, tx.scope, null) as BudgetedPolicyReadView
            val failure = assertThrows<IllegalStateException> {
                view.withinPolicyBudget(5000) { tenants.update(tx, current, current.version) }
            }
            assertEquals("Schreibende Anweisung in der Rechte-Lesesicht", failure.message)
        }
    }

    /** @spec SPEC-386 Nr. 6 · K9 Die schreibende Tresorfunktion verwendet SELECT. */
    @Test
    fun `die Lesesicht weist das Löschen über die Tresorfunktion ab`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val snapshot = PostgresUnitOfWork.rightsSnapshot { DriverManager.getConnection(url) }
        val tenant = ContractTenants.A
        snapshot.execute(TransactionScope.Tenant(tenant)) { tx ->
            val failure = assertThrows<IllegalStateException> { PostgresPseudonymVault().eraseTenant(tx, tenant, 1) }
            assertEquals("Schreibende Anweisung in der Rechte-Lesesicht", failure.message)
        }
    }

    private fun migration(db: PersistenzTestumgebung, path: (Connection, PostgresModuleMigration) -> Unit) {
        val layouts = Modulnachweis.ressourcen() + Modulnachweis.typen()
        fun inventory(name: String) = Modulnachweis.zuordnung(layouts + CurrentModuleLayout(name, null, emptyList()))
        val previous = inventory("bisher")
        val target = inventory("neu")
        val migration = PostgresModuleMigration(previous, target)
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        connect(url) { PostgresReplayCatalogSetup.adoptModules(it, previous.manifest, previous.manifest, "") }
        fun upgrade() = connect(url) { path(it, migration) }
        for (name in listOf("bisher", "neu")) {
            occupied(url, name) {
                competingRead(url, "blf_installation_module_origin", ::upgrade)
            }
            assertEquals(previous.manifest, manifest(url))
        }
        store(url).bind(setOf("unbeteiligt")).use { upgrade() }
        assertEquals(target.manifest, manifest(url))
    }

    /** @spec SPEC-256 Nr. 1 · K4 auch das erzeugte Installationsskript schützt den neuen Namen */
    @Test
    fun `die erste Veröffentlichung schließt die Namen der Installation aus`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        db.sql(url, "DELETE FROM blf_installation_replay_catalog")
        val catalog = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
        val inventory = Modulnachweis.zuordnung(Modulnachweis.ressourcen() + Modulnachweis.typen())
        val locks = PostgresReplayCatalogSetup.beforeInstallation(inventory)
        val script = PostgresReplayCatalogSetup.newInstallation(catalog, inventory)
        occupied(url, Modulnachweis.TYPEN) {
            connect(url) { connection -> connection.createStatement().use { it.execute(locks) } }
        }
        occupied(url, Modulnachweis.TYPEN) {
            competingRead(url, "blf_installation_replay_catalog") {
                connect(url) { connection -> connection.createStatement().use { it.execute(script) } }
            }
        }
        db.sql(url, locks + script)
        assertEquals(inventory.manifest, manifest(url))
    }

    /** @spec SPEC-256 Nr. 1 · K4 Die Veröffentlichung ist bereits während der ersten Bestandslesung gesperrt. */
    @Test
    fun `Formübernahme hält die Veröffentlichung vor der Bestimmung der Eigentümer fest`(db: PersistenzTestumgebung) {
        val url = Formtabellennachweis.vorher(db)
        var checked = false
        connect(url) { database ->
            val observed = object : Connection by database {
                override fun prepareStatement(sql: String): PreparedStatement {
                    if (!checked && sql.contains("FROM pg_catalog.pg_class table_class")) {
                        val failure = assertThrows<IllegalStateException> { Formtabellennachweis.uebernehmen(url) }
                        assertEquals("Bereitstellung belegt", failure.message)
                        checked = true
                    }
                    return database.prepareStatement(sql)
                }
            }
            assertTrue(Formtabellennachweis.uebernehmen(observed).installed.isNotEmpty())
        }
        assertTrue(checked)
    }

    /** @spec SPEC-256 Nr. 1 · K4 Kein temporärer Namenszwilling bestimmt den Ausschluss. */
    @Test
    fun `temporäre Tabellen ersetzen weder Modulnachweis noch Bestandskatalog`(db: PersistenzTestumgebung) {
        val url = Formtabellennachweis.vorher(db)
        for (table in listOf("blf_installation_module_origin", "blf_installation_replay_catalog")) {
            for (missing in listOf(false, true)) {
                connect(url) { owner ->
                    owner.autoCommit = false
                    owner.createStatement().use {
                        it.execute("SET LOCAL search_path TO public")
                        if (missing) it.execute("ALTER TABLE public.$table RENAME TO umbenannt")
                        it.execute("CREATE TEMP TABLE $table (fremd text)")
                    }
                    val failure = assertThrows<IllegalStateException> {
                        ModuleSchemaExclusion.forTables(owner, setOf("obj_contract_object"))
                    }
                    assertEquals(SHADOWED, failure.message)
                    owner.rollback()
                }
            }
        }
    }

    /** @spec SPEC-256 Nr. 1 · K4 ein Altwechsel ohne Zuordnung und eine benannte Änderung in beiden Richtungen */
    @Test
    fun `Formtabellen verlangen alle Eigentümer und ohne Inventar den Ausschluss jeder Bindung`(
        db: PersistenzTestumgebung,
    ) {
        val url = Formtabellennachweis.vorher(db)
        for (layout in Formtabellennachweis.typen) {
            occupied(url, layout.artifactName) { Formtabellennachweis.uebernehmen(url) }
        }
        store(url).bind(setOf("unbeteiligt")).use { Formtabellennachweis.uebernehmen(url) }
        val old = Formtabellennachweis.vorher(db)
        db.sql(old, "DELETE FROM blf_installation_module_origin")
        occupied(old, "anderes-modul") { Formtabellennachweis.uebernehmen(old) }
        connect(old) { owner ->
            owner.autoCommit = false
            ModuleSchemaExclusion.forTables(owner, setOf("obj_contract_object"))
            val unavailable = assertThrows<TransactionFailed> { store(old).bind(setOf("weiteres")).close() }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, unavailable.kind)
            work(old).execute(TransactionScope.Installation) { tx -> assertFalse(store(old).tryExclude(tx, "weiteres")) }
            assertThrows<IllegalStateException> { Formtabellennachweis.uebernehmen(old) }
            owner.rollback()
        }
        Formtabellennachweis.uebernehmen(old)
    }

    /** @spec SPEC-256 Nr. 1 · K4 die Prozessaktivierung kennt das betroffene Ressourcenmodul */
    @Test
    fun `die Einrichtung der Prozessaktivierung verlangt ein freies Prozessmodul`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        db.sql(url, "DROP TABLE blf_process_abort, blf_process_effective")
        fun upgrade() = connect(url) {
            ProcessActivationUpgradeFixture.install(it, PersistenzTestumgebung.ddl("prozessaktivierung"))
        }
        occupied(url, "blf-process", ::upgrade)
        store(url).bind(setOf("blf-catalog")).use { upgrade() }
    }

    /** @spec SPEC-446 Nr. 5 · K4 und H13 Die Übernahme liest das bestehende Verzeichnis unter gemeinsamem Schlüssel. */
    @Test
    fun `vor Veröffentlichung gilt der gemeinsame Verzeichnisschlüssel des Adapters`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val layouts = Modulnachweis.ressourcen() + Modulnachweis.typen()
        Modulnachweis.einrichten(url, layouts)
        val previous = manifest(url)
        val target = Modulnachweis.zuordnung(layouts + Modulnachweis.typen("neue-typen")).manifest
        val store = PostgresInstallationManifestStore(Modulnachweis.quellen, layouts)
        val original = DriverManager.getConnection(url)
        val key = PostgresUnitOfWork { original }.execute(TransactionScope.Installation) { tx ->
            store.write(tx)
            original.createStatement().use { statement ->
                statement.executeQuery(
                    "SELECT (classid::bigint << 32) | objid::bigint FROM pg_locks WHERE pid = pg_backend_pid() " +
                        "AND locktype = 'advisory' AND mode = 'ExclusiveLock' AND granted AND objsubid = 1",
                ).use { rows ->
                    assertTrue(rows.next())
                    rows.getLong(1).also { assertFalse(rows.next()) }
                }
            }
        }
        fun adopt() = connect(url) { PostgresReplayCatalogSetup.adoptModules(it, target, target, "") }
        connect(url) { owner ->
            owner.autoCommit = false
            owner.createStatement().use { it.execute("SELECT pg_advisory_xact_lock($key)") }
            assertEquals("55P03", assertThrows<SQLException> { adopt() }.sqlState)
            owner.rollback()
        }
        assertEquals(previous, manifest(url))
        adopt()
        assertEquals(target, manifest(url))
    }

    /** @spec SPEC-256 Nr. 1 · K4 Das übergebene Form-DDL darf die folgende Nachweislesung nicht umlenken. */
    @Test
    fun `die Formübernahme prüft die Tabellen auch nach dem DDL`(db: PersistenzTestumgebung) {
        val url = Formtabellennachweis.vorher(db)
        val previous = manifest(url)
        val name = "blf_installation_module_origin"
        val failure = assertThrows<IllegalStateException> {
            Formtabellennachweis.uebernehmen(url, "; CREATE TEMP TABLE IF NOT EXISTS $name (LIKE public.$name)")
        }
        assertEquals(SHADOWED, failure.message)
        assertEquals(previous, manifest(url))
        assertTrue(Formtabellennachweis.uebernehmen(url).installed.isNotEmpty())
    }

    /** @spec SPEC-256 Nr. 1 · K4 TEMP verdeckt den vorhandenen Modulnachweis vor der Prozessaktivierung. */
    @Test
    fun `die Prozessaktivierung weist den verdeckten Modulnachweis vor der Einrichtung ab`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        Modulnachweis.einrichten(url, Modulnachweis.ressourcen() + Modulnachweis.typen())
        val previous = manifest(url)
        db.sql(url, "DROP TABLE blf_process_abort, blf_process_effective")
        val ddl = PersistenzTestumgebung.ddl("prozessaktivierung")
        for (table in listOf("blf_installation_module_origin", "blf_process_instance")) {
            connect(url) { connection ->
                connection.createStatement().use { it.execute("CREATE TEMP TABLE $table (LIKE public.$table)") }
                val failure = assertThrows<IllegalStateException> {
                    ProcessActivationUpgradeFixture.install(connection, ddl)
                }
                assertEquals(SHADOWED, failure.message)
            }
            assertEquals(previous, manifest(url))
        }
        connect(url) { ProcessActivationUpgradeFixture.install(it, ddl) }
    }

    /** @spec SPEC-256 Nr. 1 · K4 Übernahme, Umstellung, Vorskript und DDL-Folge sehen dieselben Tabellen. */
    @Test
    fun `Bereitstellung weist abweichende Tabellen auch nach dem DDL ab`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val layouts = Modulnachweis.ressourcen() + Modulnachweis.typen()
        Modulnachweis.einrichten(url, layouts)
        val inventory = Modulnachweis.zuordnung(layouts)
        val change = PostgresModuleMigration(inventory, inventory)
        val replay = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
        val table = "blf_rule_package_sequence"
        val shadow = "CREATE TEMP TABLE $table (LIKE public.$table)"
        fun reject(action: (Connection) -> Unit) = connect(url) { connection ->
            connection.createStatement().use { it.execute(shadow) }
            val failure = assertThrows<IllegalStateException> { action(connection) }
            assertEquals(SHADOWED, failure.message)
        }
        reject { PostgresReplayCatalogSetup.adoptModules(it, inventory.manifest, inventory.manifest, "") }
        reject { PostgresReplayCatalogSetup.migrateModules(it, change, "SELECT 1") }
        reject { PostgresReplayCatalogSetup.migrate(it, replay, replay, "SELECT 1", change) }
        connect(url) { connection ->
            val failure = assertThrows<IllegalStateException> {
                PostgresReplayCatalogSetup.migrateModules(connection, change, shadow)
            }
            assertEquals(SHADOWED, failure.message)
        }
        connect(url) { connection ->
            connection.createStatement().use { statement ->
                statement.execute(shadow)
                val failure = assertThrows<SQLException> {
                    statement.execute(PostgresReplayCatalogSetup.beforeInstallation(inventory))
                }
                assertEquals("P0001", failure.sqlState)
                assertTrue(SHADOWED in failure.message.orEmpty())
            }
        }
        assertEquals(inventory.manifest, manifest(url))
    }

    /** @spec SPEC-428 Nr. 8 b) · K11 Das Artefakt behält nur die Ressource in seiner aktuellen Deklaration. */
    @Test
    fun `Ressource und frühere Historie desselben Artefakts verhindern einzeln die Entfernung`(
        db: PersistenzTestumgebung,
    ) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val current = reducedLayout(url)
        val use = store(url)
        val manifest = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(current))
        fun checkEmpty(expected: Boolean) {
            work(url).execute(TransactionScope.Installation) { tx ->
                assertTrue(use.tryExclude(tx, current.artifactName))
                val facts = manifest.write(tx).inspect(current)
                assertEquals(expected, EmptyModuleProof.proveEmpty(facts) != null)
                assertEquals(expected, use.provenEmpty(tx, current.artifactName))
            }
            assertEquals(expected, Modulnachweis.austragen(url, current))
        }
        checkEmpty(true)
        db.sql(url, "INSERT INTO blf_rule_package_sequence (counter_id, last_sequence, tenant_id) " +
            "VALUES ('probe', 1, '${ContractTenants.B.value}')")
        checkEmpty(false)
        db.sql(url, "DELETE FROM blf_rule_package_sequence")
        checkEmpty(true)
        history(db, url)
        checkEmpty(false)
        db.sql(url, "DELETE FROM obj_contract_other_object_history")
        checkEmpty(true)
        db.sql(url, "DELETE FROM blf_installation_module_origin")
        work(url).execute(TransactionScope.Installation) { tx ->
            assertTrue(use.tryExclude(tx, current.artifactName))
            assertFalse(use.provenEmpty(tx, current.artifactName))
        }
        assertFalse(Modulnachweis.austragen(url, current))
    }

    /** @spec SPEC-256 Nr. 1 · K10 und K11 Ein fremdes Verzeichnis oder ein zweiter Nachweis liefert keine Freigabe. */
    @Test
    fun `gültige Kopien ersetzen weder Verzeichnis noch Herkunft noch Katalog`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val current = reducedLayout(url)
        val use = store(url)
        val manifest = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(current))
        val directory = listOf("blf_installation_module", "blf_installation_module_lock")
        for (table in directory + listOf("blf_installation_module_origin", "blf_installation_replay_catalog")) {
            val foreign = PostgresUnitOfWork {
                DriverManager.getConnection(url).also { connection ->
                    connection.createStatement().use { it.execute("CREATE TEMP TABLE $table AS TABLE public.$table") }
                }
            }
            foreign.execute(TransactionScope.Installation) { tx ->
                assertTrue(use.tryExclude(tx, current.artifactName))
                assertFalse(use.provenEmpty(tx, current.artifactName), table)
            }
            val failure = assertThrows<ManifestUnreadable> {
                foreign.execute(TransactionScope.Installation) { tx ->
                    assertTrue(use.tryExclude(tx, current.artifactName))
                    val access = manifest.write(tx)
                    if (table !in directory) access.inspect(current)
                }
            }
            assertEquals(SHADOWED, failure.cause?.message, table)
            if (table in directory) assertThrows<ManifestUnreadable> {
                foreign.execute(TransactionScope.Installation) { tx -> manifest.read(tx) }
            }
        }
    }

    /** @spec SPEC-446 Nr. 5 · K10 Der lesende Verzeichniszugang prüft die Identität unabhängig vom Werkzeug. */
    @Test
    fun `der lesende Zugang weist verdeckte Verzeichnistabellen vor dem Zugriff ab`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val manifest = PostgresInstallationManifestStore(Modulnachweis.quellen, emptyList())
        for (table in listOf("blf_installation_module", "blf_installation_module_lock")) {
            val foreign = PostgresUnitOfWork {
                DriverManager.getConnection(url).also { connection ->
                    connection.createStatement().use { it.execute("CREATE TEMP TABLE $table AS TABLE public.$table") }
                }
            }
            val failure = assertThrows<ManifestUnreadable> {
                foreign.execute(TransactionScope.Installation) { tx -> manifest.read(tx) }
            }
            assertEquals(SHADOWED, failure.cause?.message, table)
        }
    }

    /** @spec SPEC-256 Nr. 1 · K11 Beide Beobachtungen treffen die belegte öffentliche Historie. */
    @Test
    fun `eine leere Historie im vorangestellten Schema verdeckt keine Daten`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val current = reducedLayout(url)
        val use = store(url)
        val manifest = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(current))
        val table = "obj_contract_other_object_history"
        history(db, url)
        db.sql(url, "CREATE SCHEMA fremd; CREATE TABLE fremd.$table (LIKE public.$table)")
        val foreign = PostgresUnitOfWork {
            DriverManager.getConnection(url).also { connection ->
                connection.createStatement().use { it.execute("SET search_path TO fremd, public") }
            }
        }
        foreign.execute(TransactionScope.Installation) { tx ->
            assertTrue(use.tryExclude(tx, current.artifactName))
            val facts = manifest.write(tx).inspect(current)
            assertTrue(EmptyModuleProof.proveEmpty(facts) == null)
            assertFalse(use.provenEmpty(tx, current.artifactName))
        }
        db.sql(url, "DROP TABLE public.$table")
        assertThrows<TransactionFailed> {
            foreign.execute(TransactionScope.Installation) { tx ->
                assertTrue(use.tryExclude(tx, current.artifactName))
                use.provenEmpty(tx, current.artifactName)
            }
        }
    }

    /** @spec SPEC-256 Nr. 1 · K4 Eine verdeckte pg_class darf die Fortschreibung nicht unterdrücken. */
    @Test
    fun `die Prozessaktivierung schreibt die Herkunft auch bei temporärer pg_class fort`(
        db: PersistenzTestumgebung,
    ) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val all = Modulnachweis.zuordnung(Modulnachweis.ressourcen() + Modulnachweis.typen())
        val old = Modulnachweis.ohne(all, "blf_process_abort", "blf_process_effective").manifest
        db.sql(url, "DROP TABLE blf_process_abort, blf_process_effective")
        connect(url) { PostgresReplayCatalogSetup.adoptModules(it, old, old, "") }
        assertEquals(old, manifest(url))
        connect(url) { connection ->
            shadowCatalog(connection, "pg_class")
            ProcessActivationUpgradeFixture.install(connection, PersistenzTestumgebung.ddl("prozessaktivierung"))
        }
        assertEquals(all.manifest, manifest(url))
    }

    /** @spec SPEC-256 Nr. 1 · K4 Auch bei leerer temporärer pg_class prüft das Skript die physische Zuordnung. */
    @Test
    fun `die Veröffentlichung erkennt eine nicht zugeordnete Tabelle trotz verdecktem Systemkatalog`(
        db: PersistenzTestumgebung,
    ) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        db.sql(url, "DELETE FROM blf_installation_replay_catalog; CREATE TABLE ext_ohne_modul (id int)")
        val modules = Modulnachweis.zuordnung(Modulnachweis.ressourcen() + Modulnachweis.typen())
        val inventory = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
        val script = PostgresReplayCatalogSetup.newInstallation(inventory, modules)
        connect(url) { connection ->
            shadowCatalog(connection, "pg_class")
            val failure = assertThrows<SQLException> { connection.createStatement().use { it.execute(script) } }
            assertEquals("P0001", failure.sqlState)
            assertTrue("ext_ohne_modul" in failure.message.orEmpty())
        }
    }

    /** @spec SPEC-256 Nr. 1 · K4 Auch eine verdeckte Tabelle in public verlangt eine Zuordnung. */
    @Test
    fun `eine temporäre Sicht verdeckt keine unbekannte Tabelle bei der Veröffentlichung`(db: PersistenzTestumgebung) {
        unassigned(db, "CREATE TABLE public.ext_unbekannt (id int); CREATE TEMP VIEW ext_unbekannt AS SELECT 1 AS id")
    }

    /** @spec SPEC-256 Nr. 1 · K4 Eine sichtbare Tabelle mit Modulpräfix verlangt ebenfalls eine Zuordnung. */
    @Test
    fun `eine sichtbare fremde Tabelle verhindert die Veröffentlichung`(db: PersistenzTestumgebung) {
        unassigned(db, "CREATE TEMP TABLE ext_unbekannt (id int)")
    }

    private fun unassigned(db: PersistenzTestumgebung, ddl: String) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        db.sql(url, "DELETE FROM blf_installation_replay_catalog")
        val modules = Modulnachweis.zuordnung(Modulnachweis.ressourcen() + Modulnachweis.typen())
        val inventory = PostgresReplayInventory.fromSnapshots(DdlFixtureQuellen.registryStoreTypes)
        val script = PostgresReplayCatalogSetup.newInstallation(inventory, modules)
        connect(url) { connection ->
            connection.createStatement().use { statement ->
                statement.execute(ddl)
                val failure = assertThrows<SQLException> { statement.execute(script) }
                assertEquals("P0001", failure.sqlState)
                assertTrue("ext_unbekannt" in failure.message.orEmpty())
                statement.executeQuery("SELECT 1 FROM public.blf_installation_replay_catalog").use { rows ->
                    assertFalse(rows.next())
                }
            }
        }
    }

    /** @spec SPEC-256 Nr. 1 · K4 Die Kataloglesung trifft stets die tatsächlichen PostgreSQL-Relationen. */
    @Test
    fun `der physische Katalog bleibt bei gleichnamigen temporären Tabellen unverändert`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        connect(url) { connection ->
            val tables = PostgresCatalogDigest.tables(connection)
            val digest = PostgresCatalogDigest.read(connection, tables)
            assertTrue("blf_installation_module" in tables)
            for (name in listOf("pg_class", "pg_namespace", "pg_attribute", "pg_collation", "pg_attrdef",
                "pg_constraint", "pg_index")) {
                shadowCatalog(connection, name)
            }
            assertEquals(tables, PostgresCatalogDigest.tables(connection))
            assertEquals(digest, PostgresCatalogDigest.read(connection, tables))
        }
    }

    /** @spec SPEC-446 Nr. 5 · K10 Der frische Verzeichniszugang liest Schlüsselspalten und Constraint im Katalog. */
    @Test
    fun `temporäre Katalogtabellen ändern Registrierung und bestätigte Lesung nicht`(db: PersistenzTestumgebung) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val current = reducedLayout(url)
        val names = setOf(current.artifactName)
        for (table in listOf("pg_index", "pg_attribute", "pg_constraint")) {
            val foreign = PostgresUnitOfWork {
                DriverManager.getConnection(url).also { shadowCatalog(it, table) }
            }
            val directory = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(current))
            foreign.execute(TransactionScope.Installation) { tx ->
                assertEquals(names, directory.write(tx).register(names).artifactNames)
            }
            foreign.execute(TransactionScope.Installation) { tx ->
                assertEquals(names, directory.read(tx).readComplete().artifactNames)
            }
        }
        assertTrue(Modulnachweis.austragen(url, current))
    }

    /** @spec SPEC-428 Nr. 8 b) · K10 Fehler beim Verzeichnis vor der einzelnen Zeile. */
    @Test
    fun `ein frischer Zugang erkennt ein fehlendes Verzeichnis als Lesefehler`(db: PersistenzTestumgebung) {
        missingDirectory(db, "blf_installation_module")
    }

    /** @spec SPEC-428 Nr. 8 b) · K10 Fehler beim gemeinsamen Verzeichnisschlüssel. */
    @Test
    fun `ein frischer Zugang erkennt die fehlende Sperrtabelle als Lesefehler`(db: PersistenzTestumgebung) {
        missingDirectory(db, "blf_installation_module_lock")
    }

    /** @spec SPEC-428 Nr. 4 · K3 Verzeichnis und Sperrtabelle sind vor der ersten Registrierung erforderlich. */
    @Test
    fun `eine fehlende Pflichtquelle verhindert den ersten Eintrag mit Lesefehler`(db: PersistenzTestumgebung) {
        for (table in listOf("blf_installation_module", "blf_installation_module_lock")) {
            val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
            val current = reducedLayout(url)
            db.sql(url, "DROP TABLE public.$table")
            val directory = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(current))
            assertThrows<ManifestUnreadable>(table) {
                work(url).execute(TransactionScope.Installation) { tx ->
                    directory.write(tx).register(setOf(current.artifactName))
                }
            }
        }
    }

    /** @spec SPEC-428 Nr. 4 · K3 Auch die vollständige Lesung verlangt beide Quellen. */
    @Test
    fun `eine fehlende Pflichtquelle verhindert die vollständige Verzeichnislesung`(db: PersistenzTestumgebung) {
        for (table in listOf("blf_installation_module", "blf_installation_module_lock")) {
            val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
            db.sql(url, "DROP TABLE public.$table")
            val directory = PostgresInstallationManifestStore(Modulnachweis.quellen, emptyList())
            assertThrows<ManifestUnreadable>(table) {
                work(url).execute(TransactionScope.Installation) { tx -> directory.read(tx).readComplete() }
            }
        }
    }

    private fun missingDirectory(db: PersistenzTestumgebung, table: String) {
        val url = db.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val current = reducedLayout(url)
        db.sql(url, "DROP TABLE public.$table")
        val directory = PostgresInstallationManifestStore(Modulnachweis.quellen, listOf(current))
        assertThrows<ManifestUnreadable>(table) {
            work(url).execute(TransactionScope.Installation) { tx ->
                assertTrue(store(url).tryExclude(tx, current.artifactName))
                directory.write(tx).inspect(current)
            }
        }
    }

    private fun shadowCatalog(connection: Connection, name: String) {
        connection.createStatement().use { statement ->
            fun same() = statement.executeQuery(
                "SELECT pg_catalog.to_regclass('$name') = pg_catalog.to_regclass('pg_catalog.$name')",
            ).use { rows ->
                assertTrue(rows.next())
                rows.getBoolean(1).also { assertFalse(rows.wasNull()) }
            }
            assertTrue(same(), name)
            val columns = if (name == "pg_class") {
                "oid oid, relname name, relkind \"char\", relnamespace oid, relispartition boolean"
            } else "fremd text"
            statement.execute("CREATE TEMP TABLE $name ($columns)")
            assertFalse(same(), name)
        }
    }

    private fun reducedLayout(url: String): CurrentModuleLayout {
        val resource = "blf-catalog"
        val previous = CurrentModuleLayout(Modulnachweis.TYPEN, resource, DdlFixtureQuellen.registryStoreTypes)
        Modulnachweis.einrichten(url, Modulnachweis.ressourcen(resource) + previous)
        return CurrentModuleLayout(previous.artifactName, resource, emptyList())
    }

    private fun history(db: PersistenzTestumgebung, url: String) {
        db.sql(url, "INSERT INTO obj_contract_other_object_history (tenant_id, id, schema_version, version, state) " +
            "VALUES ('${ContractTenants.B.value}', '${java.util.UUID.randomUUID()}', '', 1, '{}')")
    }

    private companion object {
        const val SHADOWED = "Abweichendes Schema für eine Tabelle der Modulinstallation"
    }

    private fun manifest(url: String): String = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT manifest FROM blf_installation_module_origin").use { rows ->
                check(rows.next())
                rows.getString(1)
            }
        }
    }

    private fun connect(url: String, action: (Connection) -> Unit) {
        DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { it.execute("SET lock_timeout = '800ms'") }
            action(connection)
        }
    }

    private fun competingRead(url: String, table: String, action: () -> Unit) = connect(url) { reader ->
        reader.autoCommit = false
        reader.createStatement().use { it.execute("LOCK TABLE $table IN ACCESS SHARE MODE") }
        try {
            action()
        } finally {
            reader.rollback()
        }
    }

    private fun work(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun store(url: String) = PostgresModuleUseStore { DriverManager.getConnection(url) }

    private fun occupied(url: String, name: String, action: () -> Unit) {
        fun rejected() {
            val failure = assertThrows<Exception> { action() }
            if (failure is SQLException) assertEquals("P0001", failure.sqlState)
            assertTrue("belegt" in failure.message.orEmpty(), failure.toString())
        }
        val use = store(url)
        use.bind(setOf(name)).use { binding ->
            rejected()
            work(url).execute(TransactionScope.Tenant(ContractTenants.A)) { tx ->
                binding.protect(tx)
                binding.close()
                rejected()
            }
        }
        work(url).execute(TransactionScope.Installation) { tx ->
            assertTrue(use.tryExclude(tx, name))
            rejected()
        }
    }
}
