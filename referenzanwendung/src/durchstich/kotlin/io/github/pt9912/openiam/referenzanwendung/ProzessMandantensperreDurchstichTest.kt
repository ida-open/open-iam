package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import java.nio.file.Path
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Eine Sperre des Mandanten während der Übernahme eines Entzugs gegen PostgreSQL (F2). Die Definition erlaubt einen
 * Versuch mit 30 Sekunden Lease; die Uhr der Komposition steht und rückt allein mit [now] vor.
 */
class ProzessMandantensperreDurchstichTest {
    private lateinit var url: String
    private val connections = { DriverManager.getConnection(url) }
    private val registry = Basiskomposition.registry()
    private val freigabe = Freigabe()
    private var now: Instant = Instant.now()

    private fun app() = Basiskomposition(
        connections, clock = Clock { now }, targets = emptyList(),
        secrets = SecretProvider { error("nicht aufgerufen") },
        identityLookupKeys = LegacyIdentityFixture.keys, identityDeletionArchive = LegacyIdentityFixture.archive,
        identityMarkArchive = LegacyIdentityFixture.archive, registry = registry,
    )

    private fun context(tenant: TenantId) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.now(),
        correlationId = UUID.randomUUID().toString(),
    )

    private fun runDue(app: Basiskomposition, tenant: TenantId) =
        app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant)).processed

    /** Ein Mandant mit zugewiesener Rolle und einer Instanz, deren nächste Schritte die Rolle entziehen. */
    private fun prepare(app: Basiskomposition, tenant: TenantId) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            val known = LegacyIdentityFixture.provision(tenant)
            app.tenants.insert(tx, Tenant(known, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            insertLegacyRole(tx, tenant, Basiskomposition.ROLLE_BERICHTE, "berichte", "reports.read", false)
        }
        val stand = app.rules.submit(context(tenant), PACKAGE, freigabe.nachweis(tenant, PACKAGE)).stand
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        val identity = app.commands.create(context(tenant), ObjectCreation("anlage", "identity", mapOf(
            "x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text("ada-${UUID.randomUUID()}@example.org"),
            "x_department" to TypedValue.Text("berichte"),
        ))).objectId
        while (runDue(app, tenant) > 0) continue
        assertEquals("ACTIVE", assignment(tenant))
        app.commands.update(context(tenant), ObjectUpdate(
            "wechsel", "identity", identity, 1, mapOf("x_department" to TypedValue.Text("vertrieb")),
        ))
    }

    /** Sperrt den Mandanten und hebt die Sperre nach [duration] auf, mit den Einträgen nach SPEC-301 Nr. 1 f). */
    private fun suspendFor(app: Basiskomposition, tenant: TenantId, duration: Duration) {
        change(app, tenant) { it.copy(state = TenantState.SUSPENDED, locks = it.locks + TenantLock(now)) }
        assertEquals(0, runDue(app, tenant), "Übernahme während der Sperre")
        now += duration
        change(app, tenant) {
            it.copy(state = TenantState.ACTIVE, locks = it.locks.dropLast(1) + it.locks.last().copy(until = now))
        }
    }

    private fun change(app: Basiskomposition, tenant: TenantId, next: (Tenant) -> Tenant) =
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            val stored = checkNotNull(app.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
            check(app.tenants.update(tx, next(stored).copy(version = stored.version + 1), stored.version))
        }

    private fun <T> single(sql: String, tenant: TenantId, read: (ResultSet) -> T): T = connections().use {
        it.prepareStatement(sql).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows ->
                check(rows.next())
                read(rows)
            }
        }
    }

    private fun assignment(tenant: TenantId) =
        single("SELECT state FROM iam_role_assignment WHERE tenant_id = ?", tenant) { it.getString(1) }

    private fun instance(tenant: TenantId) = single(
        "SELECT status, current_step, step_attempts FROM blf_process_instance WHERE tenant_id = ? " +
            "AND definition_id = 'rolle_bei_aenderung'",
        tenant,
    ) { Triple(it.getString(1), it.getString(2), it.getLong(3)) }

    /**
     * Der Übernehmende stürzt je Schritt nach der Übernahme ab; danach beginnt eine Sperre und endet vor oder nach
     * Ablauf der Lease. `EVALUATE_RULE` und `END_ASSIGNMENT` laufen beim nächsten Aufruf, der Entzug wirkt.
     *
     * @spec SPEC-454 Nr. 3 c) Übernahme nach einer Sperre des Mandanten
     * @spec SPEC-301 Nr. 1 f) locks bei der Übernahme eines Prozessschritts
     */
    @Test
    fun `eine Sperre während der Lease hält den Entzug beim letzten Versuch nicht auf`(@TempDir work: Path) {
        url = installDerivedSchema("prozess_sperre_lease", Referenzschema.registry(registry), work)
        val mandanten = Mandanten(2)
        app().use { app ->
            for (lock in listOf(Duration.ofSeconds(5), Duration.ofSeconds(90))) {
                val tenant = mandanten.next()
                prepare(app, tenant)
                for (step in listOf("check", "revoke")) {
                    assertEquals(step, app.processes.claim(tenant).single().currentStep)
                    now += Duration.ofSeconds(1)
                    suspendFor(app, tenant, lock)
                    assertEquals(Triple("RUNNING", step, 1L), instance(tenant), "$lock")
                    now += LEASE
                    assertEquals(1, runDue(app, tenant), "$lock $step")
                }
                assertEquals("COMPLETED" to 1L, instance(tenant).let { it.first to it.third }, "$lock")
                assertEquals("ENDED", assignment(tenant), "$lock")
            }
        }
    }

    /**
     * Gegenlauf: Die Sperre begann und endete vor der Übernahme; der Absturz danach verbraucht den einzigen Versuch.
     *
     * @spec SPEC-454 Nr. 3 c) Absturz zählt als gescheiterter Versuch
     */
    @Test
    fun `eine Sperre vor der Übernahme lässt den Absturz zählen`(@TempDir work: Path) {
        url = installDerivedSchema("prozess_sperre_vorher", Referenzschema.registry(registry), work)
        app().use { app ->
            val tenant = Mandanten(1).next()
            prepare(app, tenant)
            suspendFor(app, tenant, Duration.ofSeconds(5))
            now += Duration.ofSeconds(1)
            app.processes.claim(tenant).single()
            now += LEASE
            assertEquals(0, runDue(app, tenant))
            assertEquals(Triple("FAILED", "check", 1L), instance(tenant))
            assertEquals("ACTIVE", assignment(tenant))
        }
    }

    private companion object {
        val LEASE: Duration = Duration.ofSeconds(30)

        /** Das Paket der Anwendung mit einem Versuch und 30 Sekunden je Schritt der Änderungsdefinition. */
        val PACKAGE = String(Basiskomposition.anzeigenameMitRolle()).let { text ->
            val marker = "\"id\": \"rolle_bei_aenderung\","
            check(marker in text)
            text.replace(marker, "$marker \"retryPolicy\": {\"maxAttempts\": \"1\"}, " +
                "\"timeoutPolicy\": {\"stepTimeoutSeconds\": \"30\"},").toByteArray()
        }
    }
}
