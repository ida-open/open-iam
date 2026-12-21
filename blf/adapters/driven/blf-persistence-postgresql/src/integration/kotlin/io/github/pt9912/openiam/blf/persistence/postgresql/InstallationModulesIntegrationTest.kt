package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.sql.DriverManager
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MitPersistenzUmgebung::class)
class InstallationModulesIntegrationTest {
    private val source = PersistenzTestumgebung.SCHEMAABLEITUNG
    private val resources = DdlFixtureQuellen.modulKopien(source)
    private val resource = DdlFixtureQuellen.SYSTEM_RECORD_MODUL
    private val tenant = TenantId("b")

    /** @spec SPEC-428 Nr. 8 b) Die Tabellen der Ressource werden auch im zweiten Mandanten auf Bestand geprüft. */
    @Test
    fun `Der Satz einer Modultabelle verhindert den Leerheitsnachweis`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(source)
        val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val tables = PostgresInstallationModules(resources, CurrentModuleLayout(resource, resource, emptyList()))
        val records = PostgresRecordStore(resources, listOf(resource))
        assertTrue(work.execute(TransactionScope.Installation) { EmptyModuleProof.proveEmpty(tables.inspect(it)) != null })
        work.execute(TransactionScope.Tenant(tenant)) { tx ->
            records.insert(tx, tenant, "blf_durchstich_record_parent", Record(mapOf("id" to TypedValue.Text("auftrag-1"))))
        }
        assertFalse(work.execute(TransactionScope.Installation) { EmptyModuleProof.proveEmpty(tables.inspect(it)) != null })
    }

    /** @spec SPEC-428 Nr. 8 b) Eine belegte Typtabelle verhindert auch ohne Modulressource den Leerheitsnachweis. */
    @Test
    fun `Ein Datensatz des registrierten Typs verhindert den Leerheitsnachweis`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(source)
        val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val types = DdlFixtureQuellen.schemaAbleitungTypes
        val tables = PostgresInstallationModules(resources, CurrentModuleLayout("schema-test", null, types))
        val objects = PostgresRegisteredObjectStore(types)
        assertTrue(work.execute(TransactionScope.Installation) { EmptyModuleProof.proveEmpty(tables.inspect(it)) != null })
        work.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insert(tx, tenant, ObjectInstance(tenant, UUID.randomUUID(), "schema_device", "v", 1,
                mapOf("code" to TypedValue.Text("geraet-1"), "state" to TypedValue.Text("ACTIVE"))))
        }
        assertFalse(work.execute(TransactionScope.Installation) { EmptyModuleProof.proveEmpty(tables.inspect(it)) != null })
    }
}
