package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MitPersistenzUmgebung::class)
class InstallationModulesIntegrationTest {
    private val source = PersistenzTestumgebung.REFERENZSCHEMA
    private val resources = DdlFixtureQuellen.modulKopien(source)
    private val tenant = ContractTenants.B

    /** @spec SPEC-428 Nr. 8 b) Die Tabellen der Ressource werden auch im zweiten Mandanten auf Bestand geprüft. */
    @Test
    fun `Der Satz einer Modultabelle verhindert den Leerheitsnachweis`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(source)
        val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val resource = "blf-catalog"
        val layout = CurrentModuleLayout("test-resource", resource, emptyList())
        val manifest = PostgresInstallationManifestStore(resources, listOf(layout))
        Modulnachweis.einrichten(url, Modulnachweis.ressourcen(resource) + layout + Modulnachweis.typen())
        val records = PostgresRecordStore(resources, listOf(resource))
        work.execute(TransactionScope.Installation) { tx -> manifest.write(tx).register(setOf(layout.artifactName)) }
        fun empty() = work.execute(TransactionScope.Installation) { tx ->
            EmptyModuleProof.proveEmpty(manifest.write(tx).inspect(layout)) != null
        }
        assertTrue(empty())
        work.execute(TransactionScope.Tenant(tenant)) { tx ->
            records.insert(tx, tenant, "blf_rule_package_sequence", Record(mapOf(
                "counter_id" to TypedValue.Text("probe"), "last_sequence" to TypedValue.Integer(1),
            )))
        }
        assertFalse(empty())
    }

    /** @spec SPEC-428 Nr. 8 b) Eine belegte Typtabelle verhindert auch ohne Modulressource den Leerheitsnachweis. */
    @Test
    fun `Ein Datensatz des registrierten Typs verhindert den Leerheitsnachweis`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(source)
        val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val types = DdlFixtureQuellen.registryStoreTypes
        val layout = CurrentModuleLayout("test-types", null, types)
        val manifest = PostgresInstallationManifestStore(resources, listOf(layout))
        Modulnachweis.einrichten(url, Modulnachweis.ressourcen() + layout)
        val objects = PostgresRegisteredObjectStore(types)
        work.execute(TransactionScope.Installation) { tx -> manifest.write(tx).register(setOf(layout.artifactName)) }
        fun empty() = work.execute(TransactionScope.Installation) { tx ->
            EmptyModuleProof.proveEmpty(manifest.write(tx).inspect(layout)) != null
        }
        assertTrue(empty())
        work.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, UUID.randomUUID(), "contract_object", "", 1,
                mapOf("name" to TypedValue.Text("Probe"))))
        }
        assertFalse(empty())
    }
}
