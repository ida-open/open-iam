package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleUseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
internal class ModuleWritePostgresTest {
    /** @spec SPEC-428 Nr. 8 a) · K3 Verlust zwischen Lesung und Audit des Laufzeitports */
    @Test
    fun `getrenntes Audit verlangt Schutz vor dem Rechtezaehler und verliert keine Anfrage an die nächste Bindung`(
        @TempDir work: Path,
    ) {
        val db = installDerivedSchema("module_runtime", Referenzschema.registry(ProtectedValuesFixture.registry), work)
        ProtectedValuesFixture.install(db)
        val session = BindingProbe()
        ProtectedValuesFixture(db, "modul-laufzeit", session::observe).use { fixture ->
            RuntimeDatabase(fixture).use { scenario ->
                with(scenario) {
                    val runner = app.recalculation
                    val catalog = app.rules
                    val source = create("nick" to TypedValue.Text("name"))
                    install(rule("pair", reject, call("eq", attr("pin"), attr("pin"))))
                    val proposed = validation(source, mapOf("pin" to TypedValue.Text("new")))
                    assertTrue(runtime.validate(caller, proposed).rejections.any { it.ruleId == "pair" })
                    val before = test.searchAudit()
                    assertEquals("EXECUTED", before.last())
                    var lost = false
                    val audit = mutableListOf<String>()
                    test.observed({ kind, sql ->
                        if (!lost && kind == "commit") {
                            session.disconnect()
                            lost = true
                        } else if (lost && kind == "prepare" && sql != READ_RELEASE) audit += sql
                    }) {
                        fails(ErrorCode.PERSISTENCE_UNAVAILABLE) { runtime.validate(caller, proposed) }
                        assertNotReady(runtime)
                        assertStopped(runner, catalog, caller)
                    }
                    assertTrue(audit.isNotEmpty() && audit.all { it == PROTECTION }, audit.toString())
                    assertEquals(before, test.searchAudit())
                    test.replica(test.keys).use { assertNotReady(runtime) }
                }
            }
        }
    }

    /** @spec SPEC-428 Nr. 8 a) · K3 Objektbefehl und Hintergrundarbeit in der Modellkomposition */
    @Test
    fun `Befehl und Worker erkennen den Verlust vor Facharbeit und die alte Instanz bleibt gesperrt`(
        @TempDir work: Path,
    ) {
        val db = installDerivedSchema("module_model", BlfModelComposition.schema(), work)
        val installation = BlfModelMeasurement.INSTALLATION
        val tenant = TenantId("modul-modell")
        val connect = { DriverManager.getConnection(db) }
        val command = ObjectCreation("anlage", BlfModelComposition.TYPE, mapOf(
            "x_given_name" to TypedValue.Text("Vorname"), "x_family_name" to TypedValue.Text("Familie"),
        ))
        BlfModelComposition(connect, installation).use { first ->
            val setup = BlfModelMeasurement(first, tenant, Freigabe(installation))
            setup.initialize()
            for (worker in listOf(false, true)) {
                val session = BindingProbe()
                BlfModelComposition({ session.observe(connect()) }, installation).use { replica ->
                    replica.attach(tenant)
                    assertThrows<IllegalStateException> { replica.attach(tenant) }
                    replica.unitOfWork.execute(TransactionScope.Tenant(tenant)) { }
                    val port = replica.runtime
                    val caller = setup.context()
                    val runner = replica.recalculation
                    val catalog = replica.catalog
                    fun run() {
                        if (worker) replica.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(tenant))
                        else replica.objects.create(caller, command)
                    }
                    session.disconnect()
                    assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { run() }.code)
                    assertTrue(session.sql.isNotEmpty() && session.sql.all { it == PROTECTION }, session.sql.toString())
                    assertNotReady(port)
                    assertStopped(runner, catalog, caller)
                    assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { run() }.code)
                    BlfModelComposition(connect, installation).use { replacement ->
                        replacement.attach(tenant)
                        assertNotReady(port)
                    }
                }
            }
            first.objects.create(setup.context(), command)
        }
    }

    private fun assertStopped(runner: BackgroundWorkPort, catalog: RuleCatalogPort, caller: SecurityContext) {
        val invalid = caller.copy(tenantId = null)
        val approval = PackageApproval("invalid", TransactionScope.Installation, "", "", "", "", null, null)
        fun stopped(action: () -> Unit) {
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { action() }.code)
        }
        stopped { catalog.submit(invalid, byteArrayOf(), approval) }
        stopped { catalog.activate(invalid, "", "", "") }
        for (scope in listOf(WorkScope.Tenant(TenantId("t")), WorkScope.AllTenants, WorkScope.Installation)) {
            stopped { runner.runDue(BackgroundWork.RECALCULATION, scope) }
        }
    }

    /** Die Sitzung mit der letzten geteilten Sitzungssperre gehört dem zuletzt gestarteten Replikat. */
    private class BindingProbe {
        private val owner = Thread.currentThread()
        private lateinit var binding: Connection
        val sql = mutableListOf<String>()
        fun observe(connection: Connection): Connection = object : Connection by connection {
            override fun prepareStatement(sql: String): PreparedStatement {
                if (Thread.currentThread() === owner) {
                    if (sql == "SELECT pg_try_advisory_lock_shared(?)") binding = connection
                    this@BindingProbe.sql.add(sql)
                }
                return connection.prepareStatement(sql)
            }
        }

        fun disconnect() {
            binding.close()
            sql.clear()
        }
    }

    private companion object {
        /** Freigabe des geteilten Rechtezählers nach dem Commit des Lesestands, vor der Transaktion des Audits. */
        const val READ_RELEASE = "SELECT pg_advisory_unlock_shared(?)"
        const val PROTECTION = "SELECT pg_try_advisory_xact_lock_shared(?)"
    }
}

/** K4 · Ein Altwechsel ohne Zuordnung darf bei Belegung in keiner der drei Phasen beginnen. */
internal fun assertUpgradeExcluded(url: String, install: (() -> Connection) -> Unit) {
    val connect = { DriverManager.getConnection(url) }
    val port = PostgresModuleUseStore(connect)
    val unit = PostgresUnitOfWork(connect)
    val artifact = "referenzanwendung"
    connect().use { connection ->
        connection.createStatement().use {
            it.execute("CREATE SCHEMA fremd")
            it.execute("CREATE TABLE fremd.blf_installation_module_origin (fremd text)")
        }
    }
    fun rejected() {
        val failure = assertThrows<IllegalStateException> {
            install {
                connect().also { connection ->
                    connection.createStatement().use { it.execute("SET search_path TO fremd, public") }
                }
            }
        }
        assertEquals("Modulbestand belegt", failure.message)
    }
    port.bind(setOf(artifact)).use { binding ->
        rejected()
        unit.execute(TransactionScope.Installation) { tx ->
            binding.protect(tx)
            binding.close()
            rejected()
        }
    }
    unit.execute(TransactionScope.Installation) { tx ->
        assertTrue(port.tryExclude(tx, artifact))
        rejected()
    }
}
