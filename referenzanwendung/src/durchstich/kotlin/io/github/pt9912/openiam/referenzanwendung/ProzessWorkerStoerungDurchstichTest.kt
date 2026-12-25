package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Der `ProcessWorker` der Komposition gegen PostgreSQL, wenn der gebundene Stand einer Instanz nicht lädt. */
class ProzessWorkerStoerungDurchstichTest {
    private lateinit var url: String
    private val connections = { DriverManager.getConnection(url) }
    private val registry = Basiskomposition.registry()
    private val freigabe = Freigabe(deklarationen = Basiskomposition.prozessDeklarationen(listOf(MELDUNG)))

    private fun app(declared: List<String>) = Basiskomposition(
        connections, secrets = SecretProvider { error("nicht aufgerufen") }, targets = emptyList(),
        identityLookupKeys = LegacyIdentityFixture.keys, identityDeletionArchive = LegacyIdentityFixture.archive,
        identityMarkArchive = LegacyIdentityFixture.archive, declaredEventTypes = declared, registry = registry,
    )

    private fun context(tenant: TenantId) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = Instant.now(),
        correlationId = UUID.randomUUID().toString(),
    )

    /** Ein Mandant mit den aktiven Paketen [files] und je Definition einer Instanz am ersten Schritt. */
    private fun prepare(app: Basiskomposition, tenant: TenantId, files: List<ByteArray>) {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            val known = LegacyIdentityFixture.provision(tenant)
            app.tenants.insert(tx, Tenant(known, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        for (file in files) {
            val stand = app.rules.submit(context(tenant), file, freigabe.nachweis(tenant, file)).stand
            app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        }
        app.commands.create(context(tenant), ObjectCreation("anlage", "identity", mapOf(
            "x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text("ada-${UUID.randomUUID()}@example.org"),
            "x_department" to TypedValue.Text("berichte"),
        )))
    }

    private data class Row(val status: String, val step: String, val attempts: Long, val deferrals: Long)

    private fun instances(): Map<Pair<String, String>, Row> = connections().use { connection ->
        connection.prepareStatement("SELECT tenant_id, definition_id, status, current_step, step_attempts, " +
            "step_deferrals FROM blf_process_instance").use { statement ->
            statement.executeQuery().use { rows ->
                buildMap {
                    while (rows.next()) put(rows.getString(1) to rows.getString(2),
                        Row(rows.getString(3), rows.getString(4), rows.getLong(5), rows.getLong(6)))
                }
            }
        }
    }

    /** Lässt den Worker laufen, bis [done] gilt, und nennt seinen letzten Fehler. */
    private fun work(app: Basiskomposition, done: (Map<Pair<String, String>, Row>) -> Boolean): Throwable? =
        app.processWorker().start().use { worker ->
            val deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos()
            while (!done(instances())) {
                check(System.nanoTime() < deadline) { "${instances()}; ${worker.lastFailure.get()}" }
                Thread.sleep(20)
            }
            worker.lastFailure.get()
        }

    /**
     * M10: Eine entfernte Deklaration hält allein die Instanz an, deren Stand sie nennt. Das zweite Paket desselben
     * Mandanten und der Mandant dahinter laufen zu Ende; mit der Deklaration endet auch die erste.
     *
     * @spec SPEC-005 Nr. 3 Übernahme ohne ladbaren Stand
     * @spec SPEC-124 Übernahme nicht möglich
     * @spec SPEC-454 Nr. 7
     */
    @Test
    fun `ohne eine Deklaration läuft allein die Instanz nicht weiter die sie braucht`(@TempDir work: Path) {
        url = installDerivedSchema("prozess_worker_stoerung", Referenzschema.registry(registry), work)
        val (first, second) = Mandanten(2).all.sortedBy { it.value }
        app(listOf(MELDUNG)).use { app ->
            prepare(app, first, listOf(REPORTING, CHECKING))
            prepare(app, second, listOf(CHECKING))
        }
        val stuck = first.value to "melden"
        val others = setOf(first.value to "pruefen", second.value to "pruefen")
        assertEquals(others + stuck, instances().keys)
        assertEquals(setOf("RUNNING"), instances().values.map { it.status }.toSet())

        app(emptyList()).use { app ->
            assertNull(work(app) { rows -> others.all { rows.getValue(it).status == "COMPLETED" } })
        }
        val waiting = instances().getValue(stuck)
        assertEquals(Triple("RUNNING", "melden", 0L), Triple(waiting.status, waiting.step, waiting.attempts))
        assertTrue(waiting.deferrals > 0)

        app(listOf(MELDUNG)).use { app ->
            assertNull(work(app) { rows -> rows.getValue(stuck).status == "COMPLETED" })
        }
    }

    private companion object {
        const val MELDUNG = "Gemeldet.v1"
        val REPORTING = paket("meldung", "melden", """{"stepId":"melden","type":"EMIT_EVENT","eventType":"$MELDUNG"}""")
        val CHECKING = paket("pruefung", "pruefen", """{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"gesehen"}""")

        fun paket(packageId: String, definition: String, step: String) =
            """{"formatVersion":"1","packageId":"$packageId","version":"1","schemaRefs":["identity"],
            "rules":[{"ruleId":"gesehen","typeId":"identity",
              "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
            "processes":[{"id":"$definition",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[$step]}]}""".toByteArray()
    }
}
