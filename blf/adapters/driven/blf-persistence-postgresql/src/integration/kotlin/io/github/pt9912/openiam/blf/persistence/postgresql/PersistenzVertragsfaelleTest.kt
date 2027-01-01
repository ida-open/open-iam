package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.testing.InstallationManifestContract
import io.github.pt9912.openiam.blf.testing.ModuleUseContract
import io.github.pt9912.openiam.blf.testing.ModuleUseSubject
import io.github.pt9912.openiam.blf.testing.InstallationManifestSubject
import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.POLICYDATEN
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.SATZTABELLEN
import io.github.pt9912.openiam.blf.testing.AuditChainStoreContract
import io.github.pt9912.openiam.blf.testing.AuditChainStoreSubject
import io.github.pt9912.openiam.blf.testing.AuditLogContract
import io.github.pt9912.openiam.blf.testing.AuditLogSubject
import io.github.pt9912.openiam.blf.testing.CommandStoreContract
import io.github.pt9912.openiam.blf.testing.CommandStoreSubject
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.CounterStoreContract
import io.github.pt9912.openiam.blf.testing.CounterStoreSubject
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.testing.ObjectStoreContract
import io.github.pt9912.openiam.blf.testing.ObjectStoreReader
import io.github.pt9912.openiam.blf.testing.ObjectStoreSubject
import io.github.pt9912.openiam.blf.testing.OutboxStoreContract
import io.github.pt9912.openiam.blf.testing.OutboxStoreSubject
import io.github.pt9912.openiam.blf.testing.PolicyDataSourceContract
import io.github.pt9912.openiam.blf.testing.PseudonymVaultContract
import io.github.pt9912.openiam.blf.testing.PseudonymVaultSubject
import io.github.pt9912.openiam.blf.testing.RecalculationStoreContract
import io.github.pt9912.openiam.blf.testing.RecalculationStoreSubject
import io.github.pt9912.openiam.blf.testing.RecordContractTable
import io.github.pt9912.openiam.blf.testing.RecordStoreContract
import io.github.pt9912.openiam.blf.testing.RecordStoreSubject
import io.github.pt9912.openiam.blf.testing.RelationStoreContract
import io.github.pt9912.openiam.blf.testing.RelationStoreSubject
import io.github.pt9912.openiam.blf.testing.StandCauseStoreContract
import io.github.pt9912.openiam.blf.testing.StandCauseStoreSubject
import io.github.pt9912.openiam.blf.testing.TenantRegistryContract
import io.github.pt9912.openiam.blf.testing.TenantRegistrySubject
import io.github.pt9912.openiam.blf.testing.UnitOfWorkContract
import io.github.pt9912.openiam.blf.testing.UnitOfWorkSubject
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Vertragsfälle des Testkits gegen PostgreSQL ohne Komposition (SPEC-542 Anm. 10 Nr. 1 b)) je Port aus
 * `src/integration/ports`, auf den DDL-Fixtures unter `ddl/` (Nr. 8). Den Bericht aller Läufe
 * legt die Klasse nach SPEC-081 ab; `tools/repo/integration-test.sh` vergleicht ihn je Port mit dem Fake-Lauf (Nr. 2).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PersistenzVertragsfaelleTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val berichte = mutableListOf<ContractReport>()

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) { this.umgebung = umgebung }

    @AfterAll
    fun shutdown() {
        System.getProperty("openiam.integration.bericht")?.let { verzeichnis ->
            val bericht = berichte.reduce(ContractReport::plus)
            Files.writeString(Path.of(verzeichnis, "contract-test.json"), bericht.toJson())
            Files.writeString(Path.of(verzeichnis, "contract-test.xml"), bericht.toJUnitXml())
        }
    }

    private fun bericht(report: ContractReport): ContractReport = report.also { berichte += it }

    private fun unit(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    /** @spec SPEC-441 Nr. 9 PERS-CT-30 Bindung und Ausschluss auf unabhängigen Sitzungen */
    @Test
    fun `ModuleUseStore erfüllt den Persistenzvertrag`() {
        val snapshots = DdlFixtureQuellen.registryStoreTypes.filter { it.typeId == "contract_object" }
        val layout = CurrentModuleLayout("manifest-probe", "blf-catalog", snapshots)
        val empty = CurrentModuleLayout("contract-empty", null, emptyList())
        val others = CurrentModuleLayout("manifest-unavailable", null, DdlFixtureQuellen.registryStoreTypes - snapshots)
        val objects = PostgresRegisteredObjectStore(snapshots)
        bericht(ModuleUseContract.run("postgresql") {
            val url = umgebung.datenbank(REFERENZSCHEMA)
            Modulnachweis.einrichten(url, Modulnachweis.ressourcen("blf-catalog") + layout + others + empty)
            ModuleUseSubject(
                unit(url), unit(url), PostgresModuleUseStore { DriverManager.getConnection(url) },
                layout.artifactName, empty.artifactName,
                occupy = { tx -> objects.insertFixture(tx, ContractTenants.B, ObjectInstance(
                    ContractTenants.B, UUID(0, 17), "contract_object", "", 1, mapOf("name" to TypedValue.Text("Probe")),
                )) },
                forgetProof = { umgebung.sql(url, "DELETE FROM blf_installation_module_origin") },
            )
        }).assertPassed()
    }
    /** @spec SPEC-441 Nr. 9 · vollständiges Verzeichnis, Nachzustand und tatsächliches Layout */
    @Test
    fun `InstallationManifestStore erfüllt den Persistenzvertrag`() {
        val loader = DdlFixtureQuellen.modulKopien(REFERENZSCHEMA)
        val snapshots = DdlFixtureQuellen.registryStoreTypes.filter { it.typeId == "contract_object" }
        val layout = CurrentModuleLayout("manifest-probe", "blf-catalog", snapshots)
        val unreadable = CurrentModuleLayout("manifest-unavailable", null, DdlFixtureQuellen.registryStoreTypes - snapshots)
        val unproven = CurrentModuleLayout("manifest-unproven", "blf-catalog", snapshots)
        val expected = setOf(
            "blf_allowlist", "blf_installation_allowlist", "blf_rule_package_lifecycle", "blf_rule_package_receipt",
            "blf_rule_package_sequence", "blf_rule_package_state", "obj_contract_object",
            "obj_contract_object_history", "rel_contract_relation", "rel_contract_relation_single",
            "pfm_5cf046f4c2662027", "pfm_8bff1d9e5ffa121c", "pfv_5cf046f4c2662027", "pfv_8bff1d9e5ffa121c",
        ).mapTo(mutableSetOf(), ::TableIdentity)
        val store = PostgresInstallationManifestStore(loader, listOf(layout, unreadable, unproven))
        val records = PostgresRecordStore(loader, DdlFixtureQuellen.REFERENZ_MODULE)
        val objects = PostgresRegisteredObjectStore(snapshots)
        val missingDirectory = unit(umgebung.datenbank(GRUNDSCHEMA))
        bericht(InstallationManifestContract.run("postgresql") {
            val url = umgebung.datenbank(REFERENZSCHEMA)
            Modulnachweis.einrichten(url, Modulnachweis.ressourcen("blf-catalog") + layout + unreadable)
            umgebung.sql(url, "DROP TABLE obj_contract_other_object_history")
            val faults = CommitFehler(url)
            InstallationManifestSubject(
                PostgresUnitOfWork(faults::verbindung), store, records, layout, expected, unreadable, unproven,
                occupy = { tx -> objects.insertFixture(tx, ContractTenants.B, ObjectInstance(
                    ContractTenants.B, UUID(0, 17), "contract_object", "", 1, mapOf("name" to TypedValue.Text("Probe")),
                )) },
                unreadableDirectory = {
                    missingDirectory.execute(TransactionScope.Installation) { tx -> store.read(tx).readComplete() }
                },
                commitFaults = faults,
            )
        }).assertPassed()
    }


    /** @spec SPEC-441 Nr. 3 d) · vollständiger Mandantensatz mit exakten Zeitpunkten */
    @Test
    fun `der Mandantenspeicher erfüllt seinen Vertrag und hält exakte Zeitpunkte`() {
        val url = umgebung.datenbank(GRUNDSCHEMA, mandanten = false)
        val unit = unit(url)
        val store = PostgresTenantRegistry()
        bericht(TenantRegistryContract.run("postgresql") {
            umgebung.sql(url, "TRUNCATE blf_tenant")
            TenantRegistrySubject(unit, store)
        }).assertPassed()

        val id = TenantId("loeschfrist")
        val scope = TransactionScope.Tenant(id)
        val since = Instant.parse("2030-01-02T03:04:05.000000499Z")
        val due = since.plusSeconds(86_400)
        val pending = Tenant(id, TenantState.DELETION_PENDING, 1, since, listOf(TenantLock(since)), due)
        unit.execute(scope) { tx -> store.insert(tx, pending) }
        val stored = requireNotNull(unit.execute(scope) { tx -> store.find(tx, id, LockMode.NONE) })
        assertTrue(due.minusNanos(1) < requireNotNull(stored.deletionDueAt), "Löschfrist beginnt zum exakten Instant")
        assertEquals(pending, stored)
        val erasing = pending.copy(version = 2, erasureStartedAt = due.plusNanos(37))
        unit.execute(scope) { tx -> assertTrue(store.update(tx, erasing, pending.version)) }
        val listed = unit.execute(TransactionScope.Installation) { tx -> store.list(tx, TenantState.DELETION_PENDING) }
        assertEquals(erasing, listed.single { it.tenantId == id })
    }

    @Test
    fun `CommandStore erfüllt den Persistenzvertrag und weist eine Grenze von null ab`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        val unit = unit(url)
        val store = PostgresCommandStore()
        bericht(CommandStoreContract.run("postgresql") {
            umgebung.sql(url, "TRUNCATE blf_command")
            CommandStoreSubject(unit, store)
        }).assertPassed()
        val tenant = ContractTenants.A
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertThrows(IllegalArgumentException::class.java) { store.eraseTenant(tx, tenant, 0) }
            assertThrows(IllegalArgumentException::class.java) { store.purge(tx, tenant, Instant.EPOCH, 0) }
        }
    }

    @Test
    fun `OutboxStore erfüllt den Persistenzvertrag`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        val unit = unit(url)
        val store = PostgresOutboxStore()
        val rows = OutboxZeilen(url, unit, store)
        bericht(OutboxStoreContract.run("postgresql") {
            umgebung.sql(url, "TRUNCATE blf_outbox")
            OutboxStoreSubject(unit, store, rows)
        }).assertPassed()
    }

    /**
     * @spec SPEC-441 Nr. 6 · Werte und zeitliche Fälligkeit des Neuberechnungsspeichers
     * @spec SPEC-441 Nr. 6 Vertragsfall PERS-CT-12 (due nach eigener Änderung in derselben Transaktion)
     */
    @Test
    fun `RecalculationStore erfüllt den Persistenzvertrag und hält exakte Werte`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        val unit = unit(url)
        val store = PostgresRecalculationStore()
        val clear = "TRUNCATE blf_recalculation_job, blf_activation_job, blf_open_input_cause, " +
            "blf_recalculation_block, blf_recalculation_stand"
        bericht(RecalculationStoreContract.run("postgresql") {
            umgebung.sql(url, clear)
            RecalculationStoreSubject(unit, store)
        }).assertPassed()
        umgebung.sql(url, clear)
        NeuberechnungsWerte(unit, store).pruefen()

        val jobId = UUID(0, 51)
        val tenant = ContractTenants.A
        val outOfRange = Int.MAX_VALUE.toLong() + 1L
        umgebung.sql(url, "UPDATE blf_recalculation_job SET attempts = $outOfRange " +
            "WHERE tenant_id = '${tenant.value}' AND job_id = '$jobId'")
        val failure = assertThrows(TransactionFailed::class.java) {
            unit.execute(TransactionScope.Tenant(tenant)) { tx -> store.find(tx, tenant, jobId, false) }
        }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
        assertEquals("22003", (failure.cause as SQLException).sqlState)
    }

    @Test
    fun `Tresor erfüllt VLT-CT und Isolation mit eingeschränktem Anwendungslogin`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        umgebung.sql(url, "CREATE ROLE $OWNER NOLOGIN; CREATE ROLE $APP LOGIN; GRANT USAGE ON SCHEMA public TO $APP")
        umgebung.sql(url, PostgresVaultSetup.sql(OWNER, APP))
        val unit = PostgresUnitOfWork { umgebung.connectionAs(url, APP) }
        val vault = PostgresPseudonymVault()
        val report = bericht(PseudonymVaultContract.run("postgresql") {
            umgebung.sql(url, "TRUNCATE blf_vault.blf_vault_lookup, blf_vault.blf_vault_entry")
            PseudonymVaultSubject(unit, vault)
        })
        assertEquals(VAULT_CASES, report.cases.map { it.fixtureId })
        report.assertPassed()
    }

    @Test
    fun `AuditChainStore erfüllt die Kettenverträge einschließlich PERS-CT-16`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        val unit = unit(url)
        val log = PostgresAuditLog(INSTALLATION)
        val chain = PostgresAuditChainStore(INSTALLATION)
        val report = bericht(AuditChainStoreContract.run("postgresql") {
            umgebung.sql(url, AUDIT_CLEAR)
            AuditChainStoreSubject(unit, log, chain)
        })
        assertTrue(report.cases.any { it.fixtureId == "PERS-CT-16" })
        report.assertPassed()
    }

    @Test
    fun `AuditLog erfüllt den Persistenzvertrag`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        val unit = unit(url)
        val log = PostgresAuditLog(INSTALLATION)
        val chain = PostgresAuditChainStore(INSTALLATION)
        bericht(AuditLogContract.run("postgresql") {
            umgebung.sql(url, AUDIT_CLEAR)
            AuditLogSubject(unit, log, { scope ->
                unit.execute(scope) { chain.records(it, scope, null, Int.MAX_VALUE) }
            })
        }).assertPassed()
    }

    @Test
    fun `CounterStore erfüllt den Persistenzvertrag`() {
        val url = umgebung.datenbank(GRUNDSCHEMA)
        val unit = unit(url)
        bericht(CounterStoreContract.run("postgresql") {
            umgebung.sql(url, "TRUNCATE blf_package_counter, blf_policy_revision")
            CounterStoreSubject(unit, PostgresCounterStore())
        }).assertPassed()
    }

    /** @spec SPEC-256 Nr. 3 · gleiches Vertragsorakel der Relations-Fremdschlüssel mit und ohne RESTRICT */
    @Test
    fun `Objekt- und Relationsverträge gelten mit RESTRICT und ohne ausdrückliche Löschaktion`() {
        val ddl = PersistenzTestumgebung.ddl(REFERENZSCHEMA)
        val names = """\bfk_rel_contract_relation(?:_single)?_(?:source|target)\b"""
        val relations = Regex("""(?is)($names[^;]*?)\s+ON DELETE RESTRICT""")
        assertEquals(4, relations.findAll(ddl).count())
        objektUndRelation(REFERENZSCHEMA)
        umgebung.vorlage("referenzschema_ohne_restrict", ddl.replace(relations, "\$1"))
        objektUndRelation("referenzschema_ohne_restrict")
    }

    @Test
    fun `UnitOfWork erfüllt den Persistenzvertrag mit Fehlern vor und nach dem Commit`() {
        bericht(UnitOfWorkContract.run("postgresql") {
            val fehler = CommitFehler(umgebung.datenbank(REFERENZSCHEMA, mandanten = false))
            val snapshots = DdlFixtureQuellen.registryStoreTypes
            UnitOfWorkSubject(
                PostgresUnitOfWork(fehler::verbindung), VertragsObjekte(PostgresRegisteredObjectStore(snapshots)),
                PostgresTenantRegistry(), fehler,
            )
        }).assertPassed()
    }

    /**
     * `PERS-CT-27` unter `TENANT(A)` auf dem Weg mit Rechtesperre vor dem Lesestand (`rightsSnapshot`,
     * `withSharedRights`): `execute` aus dem Thread des Falls führt `work` in genau diesem Thread aus. Den Weg mit
     * `READ COMMITTED` unter beiden Geltungsräumen fährt der Vertragslauf von `UnitOfWork` in dieser Klasse; `INSTALLATION` weist dieser Weg ab.
     *
     * @spec PERS-CT-27
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `UnitOfWork mit Rechtesperre führt work unter dem Mandanten im Thread des Aufrufers aus`() {
        val url = umgebung.datenbank(GRUNDSCHEMA, mandanten = false)
        val snapshot = PostgresUnitOfWork.rightsSnapshot { DriverManager.getConnection(url) }
        val caller = Thread.currentThread()
        val worker = snapshot.execute(TransactionScope.Tenant(ContractTenants.A)) { Thread.currentThread() }
        assertTrue(worker === caller) { "work lief im Faden ${worker.name}, nicht im Aufrufer ${caller.name}" }
    }

    /**
     * Die Fälle des `RecordStore` laufen über eine Verbindungsquelle mit [SchreibFehler]; `PERS-CT-28` lässt damit
     * PostgreSQL das nächste Schreiben abweisen.
     *
     * @spec SPEC-441 Nr. 9 · UTF-8-Text der Modulressource gleicht der Probe-Deklaration des Testkits
     */
    @Test
    fun `RecordStore erfüllt den Persistenzvertrag auf den Tabellen der Modulressource`() {
        val module = DdlFixtureQuellen.modulKopien(SATZTABELLEN)
        val kopie = requireNotNull(module.getResource("META-INF/open-iam/schema/${DdlFixtureQuellen.RECORD_MODUL}.yaml"))
        assertEquals(RecordStoreContract.probeDeclaration(), kopie.readText(Charsets.UTF_8)) {
            "die Modulkopie gleicht der Probe-Deklaration des Testkits nicht; es läuft kein Fall"
        }
        val store = PostgresRecordStore(module, listOf(DdlFixtureQuellen.RECORD_MODUL))
        bericht(RecordStoreContract.run("postgresql") {
            val fehler = SchreibFehler(umgebung.datenbank(SATZTABELLEN))
            RecordStoreSubject(PostgresUnitOfWork(fehler::verbindung), store, RecordContractTable.PROBE, fehler)
        }).assertPassed()
    }

    /** @spec SPEC-446 Nr. 2 und Nr. 3 h) · Abweisung nicht deklarierter Tabellen im Mandantenpfad */
    @Test
    fun `RecordStore mit Modulressourcen weist im Mandantenpfad jede nicht deklarierte Tabelle ab`() {
        SatzspeicherTabellen(unit(umgebung.datenbank(REFERENZSCHEMA)), DdlFixtureQuellen.modulKopien(REFERENZSCHEMA))
            .pruefen()
    }

    @Test
    fun `PolicyDataSource erfüllt PDS-CT und Isolation auf der Lesesicht`() {
        bericht(PolicyDataSourceContract.run("postgresql") {
            PolicyDatenSicht.subjekt(unit(umgebung.datenbank(POLICYDATEN)))
        }).assertPassed()
    }

    /**
     * Dieselbe `relationId` ein zweites Mal in A ist eine verletzte Eindeutigkeit; in B gelingt sie, und beide
     * Relationen stehen danach nebeneinander.
     *
     * @spec SPEC-441 Nr. 4 c) · gewöhnliche Eindeutigkeit im registrierten Relationspfad
     */
    @Test
    fun `Doppelter Schlüssel einer registrierten Relation meldet UNIQUENESS_VIOLATED`() {
        val snapshots = DdlFixtureQuellen.registryStoreTypes
        val unit = unit(umgebung.datenbank(REFERENZSCHEMA))
        val objects = PostgresRegisteredObjectStore(snapshots)
        val relations = PostgresRelationStore(snapshots)
        val tenant = ContractTenants.A
        val other = ContractTenants.B
        val source = UUID.randomUUID()
        val target = UUID.randomUUID()
        val relation = RelationInstance(tenant, UUID.randomUUID(), "contract_relation", source, target, 1)
        val scope = TransactionScope.Tenant(tenant)
        fun insertEnds(tx: Transaction, owner: TenantId) = listOf(source, target).forEach { id ->
            objects.insertFixture(tx, owner, ObjectInstance(owner, id, "contract_object", "", 1,
                mapOf("name" to TypedValue.Text("Ende"))))
        }
        unit.execute(scope) { tx ->
            insertEnds(tx, tenant)
            relations.insert(tx, tenant, relation, fixtureOperationCauses)
        }

        val failure = assertThrows(StoreViolation::class.java) {
            unit.execute(scope) { tx -> relations.insert(tx, tenant, relation.copy(version = 2), fixtureOperationCauses) }
        }

        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
        assertEquals("contract_relation", failure.relationTypeId)
        assertEquals(relation, unit.execute(scope) { tx ->
            relations.find(tx, tenant, relation.relationTypeId, relation.relationId)
        })
        val foreign = relation.copy(tenantId = other)
        val stored = unit.execute(TransactionScope.Tenant(other)) { tx ->
            insertEnds(tx, other)
            relations.insert(tx, other, foreign, fixtureOperationCauses)
            relations.find(tx, other, relation.relationTypeId, relation.relationId)
        }
        assertEquals(foreign, stored)
    }

    /**
     * @spec PERS-CT-29 Einrichtung, Mengenvereinigung, Bestätigung, Versionsgrenze, Mandant und Rollback
     */
    @Test
    fun `StandCauseStore erfüllt die Verträge der Urheberträger`() {
        val snapshots = DdlFixtureQuellen.standCauseTypes
        bericht(StandCauseStoreContract.run("postgresql") {
            val url = umgebung.datenbank(PersistenzTestumgebung.URHEBERVERTRAG)
            val objects = PostgresRegisteredObjectStore(snapshots)
            StandCauseStoreSubject(unit(url), PostgresStandCauseStore(objects), objects, PostgresRelationStore(snapshots)) {
                tx, instance -> HistoricalFixtureObjects.insert(tx, instance, snapshots)
            }
        }).assertPassed()
    }

    private fun objektUndRelation(vorlage: String) {
        val snapshots = DdlFixtureQuellen.registryStoreTypes
        bericht(ObjectStoreContract.run("postgresql-$vorlage") {
            val url = umgebung.datenbank(vorlage)
            val persistence = PostgresRegisteredObjectStore(snapshots)
            ObjectStoreSubject(unit(url), object : ObjectStore by persistence {}, PostgresRelationStore(snapshots), persistence) { types, kinds ->
                val registered = snapshots.filter { it.typeId in types }.map { snapshot ->
                    snapshot.copy(relationDefinitions = snapshot.relationDefinitions.filter { it.relationId in kinds })
                }
                val objects = PostgresRegisteredObjectStore(registered)
                val relations = PostgresRelationStore(registered)
                ObjectStoreReader(unit(url), objects, objects.registeredTypeIds, checkNotNull(relations.registeredRelationIds))
            }
        }).assertPassed()
        bericht(RelationStoreContract.run("postgresql-$vorlage") {
            RelationStoreSubject(unit(umgebung.datenbank(vorlage)), PostgresRelationStore(snapshots),
                PostgresRegisteredObjectStore(snapshots))
        }).assertPassed()
    }

    /** Exakte Werte des Auftragsspeichers: Nanosekunden, NUL im Text und die Reihenfolge der fälligen Aufträge. */
    private class NeuberechnungsWerte(
        private val unit: PostgresUnitOfWork,
        private val store: PostgresRecalculationStore,
    ) {
        private val a = ContractTenants.A
        private val now = Instant.parse("2030-06-01T12:00:00.123456Z")
        private val escaped = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp", "a\u0000b\nq")))

        fun pruefen() {
            val pending = job(51).copy(nextRunAt = now.plusNanos(1))
            val leased = job(52).copy(
                causeId = id(152), status = RecalculationStatus.IN_PROGRESS, nextRunAt = now,
                leaseUntil = now.plusNanos(2),
            )
            val discarded = job(53).copy(
                causeId = id(153), status = RecalculationStatus.DISCARDED, nextRunAt = now.minusNanos(1),
            )
            val activation = ActivationJob(a, "p", 1, "person", escaped, id(6), false, 1)
            val input = OpenInputCause(a, id(3), id(4), null, "assignment", id(5), id(6), 7, null, escaped, null)
            val block = RecalculationBlock(
                a, input.objectId, "name", TypedValue.Text("x\u0000y"),
                listOf(
                    RecalculationBlockInput(
                        input.objectId, input.attributeId, input.relationTypeId, input.targetId, true,
                    ),
                ),
                escaped, listOf(RecalculationBlockJob(id(8), escaped)), now.plusNanos(3), 1,
            )
            inTenant { tx ->
                store.insert(tx, a, pending)
                store.insert(tx, a, leased)
                store.insert(tx, a, discarded)
                store.insertActivation(tx, a, activation)
                store.addOpenCause(tx, a, input)
                assertTrue(store.putBlock(tx, a, block, null))
            }
            assertEquals(emptyList<RecalculationJob>(), inTenant { store.due(it, a, now, 10) })
            assertEquals(listOf(pending), inTenant { store.due(it, a, now.plusNanos(1), 10) })
            assertEquals(listOf(leased, pending), inTenant { store.due(it, a, now.plusNanos(2), 10) })
            assertEquals(listOf(leased, pending), inTenant { store.due(it, a, now.plusNanos(3), 10) })
            assertEquals(discarded, inTenant { store.find(it, a, discarded.jobId, false) })
            assertEquals(listOf(activation), inTenant { store.openActivations(it, a) })
            assertEquals(listOf(input), inTenant { store.unattachedCauses(it, a, null, 10) })
            assertEquals(listOf(block), inTenant { store.blocks(it, a, null, 10) })
        }

        private fun <T> inTenant(work: (Transaction) -> T): T =
            unit.execute(TransactionScope.Tenant(a), work)

        private fun job(number: Long) = RecalculationJob(
            a, id(number), id(101), "person", RuleVersion("p", "1"), id(151), 3,
            escaped, RecalculationStatus.PENDING, 0, now, 1, null,
        )

        private fun id(number: Long) = UUID(0, number)
    }

    private companion object {
        const val OWNER = "vault_owner"
        const val APP = "vault_app"
        const val INSTALLATION = "contract-installation"
        const val AUDIT_CLEAR = "TRUNCATE blf_audit, blf_audit_head, blf_audit_checkpoint, " +
            "blf_installation_audit_event, blf_installation_audit_head, blf_installation_audit_checkpoint"
        val VAULT_CASES = (1..7).map { "VLT-CT-0$it" } + listOf("ISO-01", "ISO-02", "ISO-03", "ISO-04", "ISO-06")
    }
}
