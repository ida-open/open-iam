package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import java.io.File
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Der ganze Weg der Referenzanwendung gegen PostgreSQL und Keycloak (LH-FA-05, Scope von LH-QA-24): Die Anlage einer
 * Identität der Abteilung `berichte` rechnet `x_display_name` neu, der Prozess des Pakets weist über die Zuweisungsschranke
 * die Rolle zu, die Schranke meldet sie über `DesiredStateParticipant`, und die Provisionierung legt die Realm-Rolle in
 * Keycloak an; die Änderung der Abteilung entzieht sie auf demselben Weg. Neuberechnung, Prozess und Provisionierung
 * laufen nebeneinander in dieser JVM; der Test wartet auf Zustände in der Datenbank und liest Keycloak über eigene
 * Aufrufe der Admin-API zurück, unabhängig vom Connector. Am Ende rechnet er die Audit-Kette des Mandanten nach; sie führt zu jedem Auftrag sein Ergebnis-Ereignis.
 * Ein eigener Fall startet die volle Anwendung an einem Altschema.
 * Grenze: Die Rolle legt der Test als Datensatz an, ohne Vorlage und Freigabe nach LH-FA-38 f).
 * Grenze: Die Provisionierung läuft im Takt eines Fadens, den der Test stellt ([Takt]); `ProvisioningWorker` hat keine
 * eigene Zeitsteuerung.
 */
@Tag("ganzer-weg")
class GanzerWegTest {
    private fun property(name: String) = System.getProperty(name).orEmpty().also { check(it.isNotBlank()) { "$name fehlt" } }

    private val jdbcUrl = property("openiam.durchstich.jdbcUrl")
    private val keycloakUrl = URI(property("openiam.keycloak.url"))

    /** Je Lauf erzeugt von tools/repo/durchstich-keycloak.sh, aus der Umgebung; steht nicht im Repo (ADR-0063 Nr. 4). */
    private val clientSecret = System.getenv("OPENIAM_KEYCLOAK_CLIENT_SECRET").orEmpty().also {
        check(it.isNotBlank()) { "OPENIAM_KEYCLOAK_CLIENT_SECRET fehlt" }
    }

    /** Vertrauensanker des Connectors und der Kontrolle: allein das je Lauf erzeugte Zertifikat der Testinstanz. */
    private val anchors: KeyStore = KeyStore.getInstance("PKCS12").apply {
        load(null, null)
        File(property("openiam.keycloak.caFile")).inputStream().use { input ->
            setCertificateEntry("keycloak", CertificateFactory.getInstance("X.509").generateCertificate(input))
        }
    }

    /** Kontext der Kontrolle, die Keycloak unabhängig vom Connector liest. */
    private val tls: SSLContext = SSLContext.getInstance("TLS").apply {
        init(null, TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(anchors) }.trustManagers, null)
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val freigabe = Freigabe()
    /** Datei des Laufs mit `clientId` und `clientSecret`, vom Skript des Laufs abgelegt (SPEC-187 Nr. 13 e)). */
    private val secrets = DateiSecretProvider(
        mapOf(
            Basiskomposition.KEYCLOAK_SECRET to
                SecretFile(Path.of(property("openiam.keycloak.secretFile")), SecretKind.CLIENT_CREDENTIALS),
        ),
    )
    /** Zeitgrenze je Aufruf 5 s; die Bindung übernimmt sie vom Connector. */
    private val timeouts = TargetTimeouts(request = Duration.ofSeconds(5))
    private val tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
    private val app = Basiskomposition(
        connections,
        secrets = secrets,
        targets = listOf(
            Basiskomposition.keycloak(
                tenant,
                Endpoint(keycloakUrl.scheme, keycloakUrl.host, keycloakUrl.port),
                anchors,
                timeouts,
            ),
        ),
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )
    private val http = HttpClient.newBuilder().sslContext(tls).build()
    private val context = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    @AfterEach
    fun closeApp() {
        app.close()
    }

    /**
     * Die volle Anwendung samt Ablage und Modulteilnehmern startet mit einem Typstand, der zum Schema der Datenbank nicht
     * kompatibel ist. Sie führt danach diesen Typstand und lässt Spalten, Bedingungen und Indizes unverändert.
     *
     * @spec LH-FA-07 Negative Inkompatibler Typstand startet die volle Anwendung und erhält das Altschema.
     */
    @Test
    fun `die volle Anwendung startet mit inkompatiblem Typstand am Altschema`(@TempDir work: Path) {
        val old = releaseRegistry(ReleaseOne::class.java)
        val url = installDerivedSchema("ganzer_weg_altschema", Referenzschema.registry(old), work)
        PostgresUnitOfWork { DriverManager.getConnection(url) }.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry()
                .insert(tx, Tenant(LegacyIdentityFixture.provision(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        fun catalog() = DriverManager.getConnection(url).use { it.physicalCatalog() }
        val before = catalog()
        assertTrue(before.any { "|a_label|" in it } && before.none { "|a_hint|" in it })

        val snapshot = Basiskomposition(
            { DriverManager.getConnection(url) },
            grants = listOf(Grant("iam-admin", "schema.read", typeId = null)),
            registry = releaseRegistry(ReleaseRequired::class.java),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { started -> checkNotNull(started.schemaQueries.getType(context, RELEASE_TYPE)) }

        assertTrue(snapshot.propertyDefinitions.single { it.attributeId == "hint" }.required)
        assertEquals(before, catalog())
    }

    /**
     * @spec SPEC-401 Nr. 1 Im lokalen Prozess bewirken ASSIGN_ROLE und END_ASSIGNMENT die regelbasierte Zuweisung und ihren Entzug.
     * @spec SPEC-119 Nr. 3 Zuweisung und Entzug führen zu verifizierten Aufträgen und entsprechenden Realm-Rollen am selben Zielkonto.
     * @spec SPEC-123 Die Audit-Ereignisse führen beide Zuweisungsübergänge und genau ein verifiziertes Ergebnis je Auftrag. Die gespeicherte Kette trägt die erwarteten Sequenzen, Hash-Verknüpfungen und den erwarteten Kopf.
     */
    @Test
    fun `anlegen, Regel, Rolle, provisionieren und entziehen auf einem Weg`() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        val endpoint = Endpoint(keycloakUrl.scheme, keycloakUrl.host, keycloakUrl.port)
        app.operatorBindings.apply(tenant, listOf(Basiskomposition.keycloakOperatorBinding(tenant, endpoint)), emptyList())
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            insertLegacyRole(tx, tenant, Basiskomposition.ROLLE_BERICHTE, "berichte", "reports.read", false)
        }
        val file = Basiskomposition.anzeigenameMitRolle()
        val stand = app.rules.submit(context, file, freigabe.nachweis(tenant, file)).stand
        app.rules.activate(context, stand.packageId, stand.version, stand.digest)

        var identity: UUID? = null
        val provisioning = app.provisioningWorker()
        app.worker(idleWait = Duration.ofMillis(20)).start().use { recalculation ->
            app.processWorker().start().use { processes ->
                Takt { provisioning.runOnce() }.use { orders ->
                    val failures = { "Neuberechnung ${recalculation.lastFailure.get()}; Prozess ${processes.lastFailure.get()}; Provisionierung ${orders.lastFailure.get()}" }
                    identity = walk(failures)
                    assertNull(recalculation.lastFailure.get())
                    assertNull(processes.lastFailure.get())
                    assertNull(orders.lastFailure.get())
                }
            }
        }
        chain(checkNotNull(identity))
    }

    private fun walk(failures: () -> String): UUID {
        val username = "ada-${UUID.randomUUID().toString().take(8)}@example.org"
        val properties = mapOf(
            "x_given_name" to TypedValue.Text("Ada"),
            "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text(username),
            "x_department" to TypedValue.Text("berichte"),
        )
        val identity = app.commands.create(context, ObjectCreation("anlage-1", "identity", properties)).objectId

        await("x_display_name zurückgeschrieben", failures) {
            jobs().all { it == "COMPLETED" } && displayName(identity) == "Ada Lovelace"
        }
        await("Zuweisung über den Prozess", failures) {
            instances().all { it == "COMPLETED" } && assignments().map { it.first } == listOf("ACTIVE")
        }
        assertEquals("RULE", assignments().single().third)
        await("Auftrag der Zuweisung VERIFIED", failures) { orders().lastOrNull() == "VERIFIED" && orders().all { it == "VERIFIED" } }
        assertEquals(setOf("viewer"), realmRoles(username), "Recht in Keycloak, zurückgelesen")

        val version = version(identity)
        app.commands.update(context, ObjectUpdate("aenderung-1", "identity", identity, version, mapOf("x_department" to TypedValue.Text("vertrieb"))))

        await("Zuweisung beendet", failures) {
            instances().all { it == "COMPLETED" } && assignments().map { it.first to it.second } == listOf("ENDED" to "REVOKED")
        }
        await("Auftrag des Entzugs VERIFIED", failures) { orders().size >= 2 && orders().all { it == "VERIFIED" } }
        assertEquals(emptySet<String>(), realmRoles(username), "Recht in Keycloak entfernt, zurückgelesen")
        assertEquals(1, users(username).size, "das verwaltete Konto bleibt")
        return identity
    }

    /** Wartet, bis [done] zutrifft; nach 60 s endet der Fall mit dem gelesenen Zustand. */
    private fun await(what: String, failures: () -> String, done: () -> Boolean) {
        val deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos()
        while (!done()) {
            check(System.nanoTime() < deadline) {
                "$what: nicht erreicht; Neuberechnung ${jobs()}, Instanzen ${instances()}, Zuweisungen ${assignments()}, " +
                    "Aufträge ${orders()}; ${failures()}"
            }
            Thread.sleep(50)
        }
    }

    /** Ruft [step] im Takt in einem eigenen Faden, bis [close]; der letzte Fehler steht in [lastFailure]. */
    private class Takt(private val step: () -> Unit) : AutoCloseable {
        val lastFailure = AtomicReference<Throwable?>(null)

        @Volatile
        private var stopped = false
        private val thread = Thread(::loop, "provisioning").apply {
            isDaemon = true
            start()
        }

        private fun loop() {
            while (!stopped) {
                try {
                    step()
                } catch (failure: RuntimeException) {
                    lastFailure.set(failure)
                }
                try {
                    Thread.sleep(50)
                } catch (interrupted: InterruptedException) {
                    return
                }
            }
        }

        override fun close() {
            stopped = true
            thread.interrupt()
            thread.join()
        }
    }

    private fun <T> query(sql: String, vararg args: Any, read: (ResultSet) -> T): List<T> = connections().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, arg -> statement.setObject(index + 1, arg) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    private fun jobs() = query("SELECT status FROM blf_recalculation_job WHERE tenant_id = ? ORDER BY cause_version", tenant.value) { it.getString(1) }

    private fun displayName(identity: UUID) =
        query("SELECT x_display_name FROM obj_identity WHERE tenant_id = ? AND id = ?", tenant.value, identity) { it.getString(1) }.single()

    private fun version(identity: UUID) =
        query("SELECT version FROM obj_identity WHERE tenant_id = ? AND id = ?", tenant.value, identity) { it.getLong(1) }.single()

    private fun instances() =
        query("SELECT status FROM blf_process_instance WHERE tenant_id = ? ORDER BY definition_id", tenant.value) { it.getString(1) }

    /** Zustand, Grund des Endes und Herkunft jeder Zuweisung des Mandanten. */
    private fun assignments() = query("SELECT state, end_reason, origin_kind FROM iam_role_assignment WHERE tenant_id = ?", tenant.value) {
        Triple(it.getString(1), it.getString(2), it.getString(3))
    }

    private fun orders() =
        query("SELECT state FROM iam_provisioning_order WHERE tenant_id = ? ORDER BY desired_version", tenant.value) { it.getString(1) }

    /**
     * Rechnet die Kette des Mandanten nach (SPEC-249): Wurzel, Anschluss, jeder Hash einschließlich `governance`, Sequenz
     * und Kopf; Zuweisung und Entzug stehen je einmal als `EXECUTED` und unterscheiden sich in `transition` (`CREATE`
     * bzw. `END` mit `endReason`), `governance` nennt genau Identität, Rolle und Zuweisung.
     */
    private fun chain(identity: UUID) {
        val scope = TransactionScope.Tenant(tenant)
        val sequences = query("SELECT audit_id, sequence FROM blf_audit WHERE tenant_id = ?", tenant.value) {
            it.getObject(1, UUID::class.java) to it.getLong(2)
        }.toMap()
        val rows = app.unitOfWork.execute(scope) { tx ->
            app.auditChain.records(tx, scope, null, 100).map { record ->
                val event = record.event
                ChainRow(event.draft, event.previousHash, event.eventHash, sequences.getValue(event.draft.auditId))
            }
        }
        assertEquals(sequences.size, rows.size)
        rows.forEachIndexed { index, row ->
            assertEquals(index + 1L, row.sequence, "Sequenz")
            assertEquals(if (index == 0) Sha256.hex(tenant.value) else rows[index - 1].hash, row.previous, "Anschluss bei ${row.sequence}")
            assertEquals(ChainedAuditWriter.eventHash(row.draft, row.previous), row.hash, "Hash bei ${row.sequence}")
        }
        val head = query("SELECT sequence, event_hash FROM blf_audit_head WHERE tenant_id = ?", tenant.value) { it.getLong(1) to it.getString(2) }
        assertEquals(listOf(rows.size.toLong() to rows.last().hash), head, "Kopf")
        val changes = rows.map { it.draft }.filter { it.action == "ROLE_ASSIGNMENT_CHANGE" }
        assertEquals(listOf("EXECUTED", "EXECUTED"), changes.map { it.outcome })
        val assignment = query("SELECT assignment_id FROM iam_role_assignment WHERE tenant_id = ?", tenant.value) { it.getString(1) }.single()
        val governance = Governance(
            transition = "CREATE",
            identityId = identity.toString(),
            roleId = Basiskomposition.ROLLE_BERICHTE.toString(),
            assignmentId = assignment,
        )
        assertEquals(
            listOf(governance, governance.copy(transition = "END", endReason = "REVOKED")),
            changes.map { it.governance },
            "governance von Zuweisung (CREATE) und Entzug (END)",
        )
        provisioningResults(rows)
    }

    /**
     * Jeder Auftrag steht mit genau einem Ereignis `PROVISIONING_RESULT` in der Kette, allein `VERIFIED`, vom Handelnden der
     * Provisionierung, ohne `reasonCode` und `governance`; die Ereignisse der Aufträge folgen dem der Zuweisung bzw. des
     * Entzugs, und das letzte der Kette gehört dem jüngsten Auftrag.
     */
    private fun provisioningResults(rows: List<ChainRow>) {
        val orderIds = query("SELECT order_id FROM iam_provisioning_order WHERE tenant_id = ? ORDER BY desired_version", tenant.value) { it.getString(1) }
        assertTrue(orderIds.size >= 2, "Zuweisung und Entzug sind je ein Auftrag")
        val results = rows.filter { it.draft.action == "PROVISIONING_RESULT" }
        assertEquals(orderIds.toSet(), results.map { it.draft.objectRef.id }.toSet(), "ein Ereignis je Auftrag")
        assertEquals(orderIds.size, results.size, "nie zwei Ereignisse zu einem Auftrag")
        results.forEach {
            val draft = it.draft
            assertEquals(Actor("system", "provisioning-worker"), draft.actor)
            assertEquals("PROVISIONING_ORDER", draft.objectRef.kind)
            assertEquals("VERIFIED", draft.outcome)
            assertNull(draft.reasonCode)
            assertNull(draft.governance)
        }
        val firstChange = rows.indexOfFirst { it.draft.action == "ROLE_ASSIGNMENT_CHANGE" }
        assertTrue(rows.indexOfFirst { it.draft.action == "PROVISIONING_RESULT" } > firstChange, "das Ergebnis folgt der Zuweisung")
        assertEquals(orderIds.last(), rows.last().draft.objectRef.id, "das letzte Ereignis ist das Ergebnis des Entzugs")
        assertEquals("PROVISIONING_RESULT", rows.last().draft.action)
    }

    private class ChainRow(val draft: AuditEventDraft, val previous: String, val hash: String, val sequence: Long)

    // Kontrolle unabhängig vom Connector: eigene Aufrufe der Admin-API mit den Zugangsdaten der Testinstanz.

    private fun token(): String {
        val form = "grant_type=client_credentials&client_id=openiam-provisioning&client_secret=" +
            URLEncoder.encode(clientSecret, Charsets.UTF_8)
        val request = HttpRequest.newBuilder(keycloakUrl.resolve("/realms/openiam-ziel/protocol/openid-connect/token"))
            .header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form)).build()
        return (JsonReader.read(http.send(request, HttpResponse.BodyHandlers.ofString()).body()) as Map<*, *>)["access_token"] as String
    }

    private fun admin(path: String): Any? {
        val request = HttpRequest.newBuilder(keycloakUrl.resolve("/admin/realms/openiam-ziel$path"))
            .header("Authorization", "Bearer ${token()}").GET().build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200) { "Admin-API ${response.statusCode()}" }
        return JsonReader.read(response.body())
    }

    private fun users(username: String): List<Map<*, *>> =
        (admin("/users?username=${URLEncoder.encode(username, Charsets.UTF_8)}&exact=true") as List<*>).map { it as Map<*, *> }

    private fun realmRoles(username: String): Set<String> {
        val id = users(username).single()["id"] as String
        return (admin("/users/$id/role-mappings/realm") as List<*>).map { (it as Map<*, *>)["name"] as String }
            .filter { !it.startsWith("default-roles-") }.toSet()
    }
}
