package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.api.WriteDecision
import io.github.pt9912.openiam.iam.provisioning.OrderState
import io.github.pt9912.openiam.iam.provisioning.ProvisioningOrder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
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
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows

/**
 * Provisionierung einer Rolle gegen Keycloak aus Docker Compose (LH-FA-05, LH-FA-25, LH-QA-24): Die Meldung über
 * `DesiredStateParticipant` legt in ihrer Transaktion einen Auftrag an, der Worker legt Konto und Realm-Rolle an und
 * verifiziert durch Zurücklesen; das Ende entfernt die Rolle; Wiederholung wirkt nicht doppelt; nach einem Ausfall holt
 * der Auftrag die Wirkung nach. Die Meldung übernimmt der Test als Double der Zuweisungsschranke: Er setzt die Relation
 * `role_assignment` und ruft `changed` in derselben Transaktion; die Kontrolle liest Keycloak unabhängig vom Connector.
 */
@Tag("keycloak")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KeycloakDurchstichTest {
    private fun property(name: String) = System.getProperty(name).orEmpty().also { check(it.isNotBlank()) { "$name fehlt" } }

    private val jdbcUrl = property("openiam.durchstich.jdbcUrl")
    private val keycloakUrl = URI(property("openiam.keycloak.url"))
    private val composeProject = property("openiam.keycloak.composeProject")
    private val composeFiles = property("openiam.keycloak.composeFiles").split(':')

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

    /** Zeitgrenze je Aufruf 5 s, damit der angehaltene Container nicht 30 s bindet; die Bindung übernimmt sie vom Connector. */
    private val timeouts = TargetTimeouts(request = Duration.ofSeconds(5))
    private val mandanten = Mandanten(25)

    /** Mandanten, deren Ziel der zweite Realm der Instanz ist: sein User Profile deklariert `openiam_owner` nicht. */
    private val ohneKennzeichen = Mandanten(2)
    private val endpoint = Endpoint(keycloakUrl.scheme, keycloakUrl.host, keycloakUrl.port)
    /** Die Fixtures adressieren dasselbe kurzlebige Test-Secret über getrennte Betreiberreferenzen. */
    private val secrets = DateiSecretProvider((mandanten.all + ohneKennzeichen.all).associate { tenant ->
        secretRef(tenant) to SecretFile(Path.of(property("openiam.keycloak.secretFile")), SecretKind.CLIENT_CREDENTIALS)
    })
    private val targets = mandanten.all.map { keycloak(it) } + ohneKennzeichen.all.map { tenant ->
        keycloak(tenant).mit { binding ->
            binding.copy(mapping = binding.mapping.copy(scope = mapOf("realm" to listOf(REALM_OHNE_KENNZEICHEN))))
        }
    }

    private fun keycloak(tenant: TenantId) = Basiskomposition.keycloak(
        tenant, endpoint, anchors, timeouts, targetId = targetId(tenant),
    )

    private fun targetId(tenant: TenantId) = "keycloak-${tenant.value}"

    private fun secretRef(tenant: TenantId) = SecretRef("referenzanwendung", targetId(tenant))

    private var offset: Duration = Duration.ZERO
    private val clock = Clock { Instant.now().plus(offset) }
    private val role = UUID.randomUUID()

    /** Rolle, deren Berechtigung die Client-Rolle `reader` von `reports-app` und die Gruppe `/berichte` führt. */
    private val team = UUID.randomUUID()
    private val app = Basiskomposition(
        connections,
        clock = clock,
        secrets = secrets,
        targets = targets,
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zuweisungsschranke")))
    private val http = HttpClient.newBuilder().sslContext(tls).build()

    @AfterAll
    fun closeApp() {
        app.close()
    }

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    private class Scene(val tenant: TenantId, val identity: UUID, val username: String)

    /**
     * Mandant mit Rolle und einer Identität, deren `email` der `username` in Keycloak wird; mit [bound] gesetzt nennt die
     * Komposition die Zielkonfiguration dieses Mandanten.
     */
    private fun scene(
        bound: Boolean = true,
        username: String = "ada-${UUID.randomUUID().toString().take(8)}@example.org",
        tenants: Mandanten = mandanten,
    ): Scene {
        val tenant = if (bound) tenants.next() else tenants.unbound()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        if (bound) {
            val binding = Basiskomposition.keycloakOperatorBinding(tenant, endpoint, secretRef(tenant), targetId(tenant))
            app.operatorBindings.apply(tenant, listOf(binding), emptyList())
        }
        connections().use { c ->
            listOf(Triple(role, "berichte", Basiskomposition.REPORTS_READ), Triple(team, "team", Basiskomposition.REPORTS_TEAM))
                .forEach { (id, name, permission) ->
                    c.prepareStatement(
                        "INSERT INTO obj_role (tenant_id, id, schema_version, version, name, permissions) " +
                            "VALUES (?, ?, '', 1, ?, ?)",
                    ).use {
                        it.setString(1, tenant.value)
                        it.setObject(2, id)
                        it.setString(3, name)
                        it.setString(4, "[\"$permission\"]")
                        it.executeUpdate()
                    }
                }
        }
        val context = SecurityContext("admin-1", "USER", "https://idp.example", tenant.value, null, setOf("iam-admin"), Instant.now(), UUID.randomUUID().toString())
        val properties = mapOf(
            "x_given_name" to TypedValue.Text("Ada"),
            "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text(username),
        )
        val identity = app.commands.create(context, ObjectCreation("anlage-1", "identity", properties)).objectId
        return Scene(tenant, identity, username)
    }

    /** Double der Zuweisungsschranke: Relation setzen und Änderung melden, in einer Transaktion. */
    private fun assign(scene: Scene, roleId: UUID = role): RelationInstance = app.unitOfWork.execute(TransactionScope.Tenant(scene.tenant)) { tx ->
        val relation = RelationInstance(scene.tenant, UUID.randomUUID(), "role_assignment", roleId, scene.identity, 1)
        app.relations.insert(tx, scene.tenant, relation, fixtureOperationCauses)
        app.desiredState.changed(tx, scene.tenant, listOf(scene.identity), causes, "corr-1")
        relation
    }

    private fun end(scene: Scene, relation: RelationInstance) = app.unitOfWork.execute(TransactionScope.Tenant(scene.tenant)) { tx ->
        check(app.relations.delete(tx, scene.tenant, relation.relationTypeId, relation.relationId, relation.version, fixtureOperationCauses))
        app.desiredState.changed(tx, scene.tenant, listOf(scene.identity), causes, "corr-1")
    }

    /** @spec SPEC-125 g) (8) Ein offener Auftrag zu einer Identität verlangt das installierte Modul ohne account. */
    @Test
    fun `Archivstart ohne Provisionierung erhält den Auftrag zur Identität`(@TempDir work: Path) {
        val scene = scene()
        assertEquals(null, Basiskomposition.registry().snapshot("account"))
        val target = keycloak(scene.tenant).mit { configured ->
            val mappings = configured.mapping.objects.map { it.copy(accountRule = AccountRule(AccountRule.Mode.ALL)) }
            configured.copy(mapping = configured.mapping.copy(objects = mappings))
        }
        Basiskomposition(connections, secrets = secrets, targets = listOf(target),
            identityLookupKeys = LegacyIdentityFixture.keys,
            identityDeletionArchive = LegacyIdentityFixture.archive,
            identityMarkArchive = LegacyIdentityFixture.archive,
        ).use { full ->
            full.unitOfWork.execute(TransactionScope.Tenant(scene.tenant)) { tx ->
                full.desiredState.changed(tx, scene.tenant, listOf(scene.identity), causes, "startprobe")
            }
        }
        val order = orders(scene).single()
        assertEquals(scene.identity, order.subjectId)
        assertEquals(OrderState.PENDING, order.state)
        fun storedObject() = app.unitOfWork.execute(TransactionScope.Tenant(scene.tenant)) { tx ->
            checkNotNull(PostgresObjectStore().find(tx, scene.tenant, "identity", scene.identity, false))
        }
        val original = storedObject()
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            val ports = archive.archive()
            fun start() = Basiskomposition(connections, provisioningEnabled = false,
                identityLookupKeys = LegacyIdentityFixture.keys,
                identityDeletionArchive = ports, identityMarkArchive = ports)
            start().close()
            val entry = DeletionEntry(scene.tenant, scene.identity, Instant.EPOCH)
            ports.append(entry)
            val failure = assertThrows<InitializationFailed> { start().close() }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals("open-iam-provisioning", failure.port)
            assertEquals(scene.tenant, failure.tenantId)
            assertEquals(listOf(entry), ports.list(scene.tenant, Instant.MIN, null, 2).entries)
        }
        assertEquals(listOf(order), orders(scene))
        assertEquals(original, storedObject())
    }

    private fun worker(scene: Scene) = app.provisioningWorker()

    private fun orders(scene: Scene): List<ProvisioningOrder> = connections().use { c ->
        c.prepareStatement("SELECT * FROM iam_provisioning_order WHERE tenant_id = ? ORDER BY desired_version").use {
            it.setString(1, scene.tenant.value)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        val fields = (1..rows.metaData.columnCount)
                            .map { i -> rows.metaData.getColumnName(i) }
                            .filter { name -> name != "tenant_id" }
                            .associateWith { name ->
                                when (name) {
                                    "created_at", "next_run_at", "visible_until", "lease_until" ->
                                        rows.getObject(name, java.time.OffsetDateTime::class.java)?.toInstant()
                                            ?.let { RecordValue.DateTime(it) }
                                    "subject_person_ids" -> rows.getString(name)?.let { RecordValue.Json(it) }
                                    else -> when (val value = rows.getObject(name)) {
                                        null -> null
                                        is String -> TypedValue.Text(value)
                                        is Boolean -> TypedValue.Bool(value)
                                        is Number -> TypedValue.Integer(value.toLong())
                                        else -> error("Spalte $name")
                                    }
                                }
                            }
                        add(ProvisioningRecords.order(scene.tenant, Record(fields)))
                    }
                }
            }
        }
    }

    // Kontrolle unabhängig vom Connector: eigene Aufrufe der Admin-API mit den Zugangsdaten der Testinstanz.

    private fun token(realm: String): String {
        val form = "grant_type=client_credentials&client_id=openiam-provisioning&client_secret=" +
            URLEncoder.encode(clientSecret, Charsets.UTF_8)
        val request = HttpRequest.newBuilder(keycloakUrl.resolve("/realms/$realm/protocol/openid-connect/token"))
            .header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form)).build()
        return (JsonReader.read(http.send(request, HttpResponse.BodyHandlers.ofString()).body()) as Map<*, *>)["access_token"] as String
    }

    private fun admin(path: String, realm: String = REALM): Any? {
        val request = HttpRequest.newBuilder(keycloakUrl.resolve("/admin/realms/$realm$path"))
            .header("Authorization", "Bearer ${token(realm)}").GET().build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200) { "Admin-API ${response.statusCode()}" }
        return JsonReader.read(response.body())
    }

    private fun users(username: String, realm: String = REALM): List<Map<*, *>> =
        (admin("/users?username=${URLEncoder.encode(username, Charsets.UTF_8)}&exact=true", realm) as List<*>).map { it as Map<*, *> }

    private fun realmRoles(username: String): Set<String> {
        val id = users(username).single()["id"] as String
        return (admin("/users/$id/role-mappings/realm") as List<*>).map { (it as Map<*, *>)["name"] as String }
            .filter { !it.startsWith("default-roles-") }.toSet()
    }

    /** Rollen des Clients `reports-app`, die der Benutzer unmittelbar trägt. */
    private fun clientRoles(username: String): Set<String> {
        val id = users(username).single()["id"] as String
        val client = (admin("/clients?clientId=reports-app") as List<*>).map { it as Map<*, *> }.single()["id"] as String
        return (admin("/users/$id/role-mappings/clients/$client") as List<*>).map { (it as Map<*, *>)["name"] as String }.toSet()
    }

    private fun groupPaths(username: String): Set<String> {
        val id = users(username).single()["id"] as String
        return (admin("/users/$id/groups") as List<*>).map { (it as Map<*, *>)["path"] as String }.toSet()
    }

    private fun <T> query(sql: String, vararg args: Any, read: (java.sql.ResultSet) -> T): List<T> = connections().use { c ->
        c.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, value -> statement.setObject(index + 1, value) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    /** Legt einen Benutzer an der Admin-API an, wie ein Fremder oder ein Versuch, dessen Antwort verloren ging. */
    private fun createUser(username: String, marker: String?): String {
        val attributes = marker?.let { ""","attributes":{"${Basiskomposition.OWNERSHIP_MARKER}":["$it"]}""" }.orEmpty()
        val request = HttpRequest.newBuilder(keycloakUrl.resolve("/admin/realms/openiam-ziel/users"))
            .header("Authorization", "Bearer ${token(REALM)}").header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("""{"username":"$username","enabled":true$attributes}""")).build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 201) { "Anlage ${response.statusCode()} ${response.body()}" }
        return response.headers().firstValue("Location").orElseThrow().substringAfterLast('/')
    }

    private fun marker(username: String): List<*>? =
        (users(username).single().let { admin("/users/${it["id"]}") } as Map<*, *>)["attributes"]
            ?.let { ((it as Map<*, *>)[Basiskomposition.OWNERSHIP_MARKER]) as List<*>? }

    private companion object {
        const val REALM = "openiam-ziel"

        /** Realm aus `realm-openiam-ohne-kennzeichen.json`: wie [REALM], ohne das Attribut des Kennzeichens im User Profile. */
        const val REALM_OHNE_KENNZEICHEN = "openiam-ohne-kennzeichen"
    }

    private fun compose(action: String) {
        val files = composeFiles.flatMap { listOf("-f", it) }
        val process = ProcessBuilder(listOf("docker", "compose", "-p", composeProject) + files + listOf(action, "keycloak"))
            .redirectErrorStream(true).start()
        check(process.waitFor(120, TimeUnit.SECONDS) && process.exitValue() == 0) { "docker compose $action keycloak" }
    }

    /**
     * @spec SPEC-300 Nr. 9 b) Bei der Zuweisung im Mandanten ohne Zielkonfiguration entsteht kein Auftrag. Der Worker verarbeitet null Aufträge, im konfigurierten Realm fehlt der Testbenutzer.
     */
    @Test
    fun `ein Mandant ohne Zielkonfiguration bekommt keinen Auftrag, und Keycloak bleibt unberührt`() {
        val scene = scene(bound = false)

        assign(scene)

        assertEquals(emptyList<ProvisioningOrder>(), orders(scene))
        assertEquals(0, worker(scene).runOnce())
        assertEquals(emptyList<Any>(), users(scene.username), "die Referenz der Zugangsdaten gilt nur in den Mandanten der Bindungen")
    }

    /**
     * @spec SPEC-220 Nr. 8 c) Ein nicht vorhandener Benutzer mit gemischt geschriebenem Service-Account-Präfix führt zu MAPPING_VIOLATION ohne Kontoanlage.
     */
    @Test
    fun `ein Abgleichswert mit service-account- endet mit MAPPING_VIOLATION, in Keycloak entsteht kein Benutzer`() {
        val scene = scene(username = "Service-Account-" + UUID.randomUUID().toString().take(8))
        assign(scene)

        worker(scene).runOnce()

        val order = orders(scene).single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals("MAPPING_VIOLATION", order.lastReasonCode)
        assertEquals(emptyList<Any>(), users(scene.username))
        assertEquals(emptyList<Any>(), query("SELECT 1 FROM obj_account WHERE tenant_id = ?", scene.tenant.value) { it.getInt(1) })
    }

    /**
     * @spec SPEC-119 Nr. 3 Der zunächst offene Auftrag endet VERIFIED. Lesung am Ziel und gespeicherter Stand zeigen dieselbe Realm-Rolle.
     */
    @Test
    fun `Zuweisung legt Konto und Realm-Rolle an, der Auftrag ist erst nach dem Zurücklesen verifiziert`() {
        val scene = scene()
        assign(scene)

        val pending = orders(scene).single()
        assertEquals(OrderState.PENDING, pending.state, "Auftrag entsteht in der Transaktion der Meldung")
        assertTrue(users(scene.username).isEmpty(), "vor dem Worker kein Aufruf des Ziels")

        assertEquals(1, worker(scene).runOnce())

        val done = orders(scene).single()
        assertEquals(OrderState.VERIFIED, done.state)
        assertEquals(setOf("viewer"), realmRoles(scene.username))
        val id = users(scene.username).single()["id"]
        assertEquals(id, done.verification!!.externalId)
        assertEquals(listOf("viewer"), done.verification!!.assignments.map { it.name })
    }

    /**
     * @spec SPEC-220 Nr. 2 Client-Rolle und Gruppe werden in Keycloak zugeordnet und wieder entzogen.
     * @spec SPEC-119 Nr. 3 Die beiden verifizierten Sollstände stimmen mit den am Ziel gelesenen Zuordnungen überein.
     */
    @Test
    fun `Client-Rolle und Gruppe werden zugeordnet und entzogen, verifiziert erst nach dem Zurücklesen`() {
        val scene = scene()
        val relation = assign(scene, team)

        assertEquals(1, worker(scene).runOnce())

        val done = orders(scene).single()
        assertEquals(OrderState.VERIFIED, done.state)
        assertEquals(setOf("reader"), clientRoles(scene.username))
        assertEquals(setOf("/berichte"), groupPaths(scene.username))
        assertEquals(
            setOf("reader" to "reports-app", "/berichte" to null),
            done.verification!!.assignments.map { it.name to it.qualifier }.toSet(),
        )

        end(scene, relation)
        worker(scene).runOnce()

        val ended = orders(scene).last()
        assertEquals(OrderState.VERIFIED, ended.state)
        assertEquals(emptyList<Any>(), ended.verification!!.assignments)
        assertEquals(emptySet<String>(), clientRoles(scene.username))
        assertEquals(emptySet<String>(), groupPaths(scene.username))
    }

    /**
     * @spec SPEC-094 Die verworfene Transaktion der Sollmeldung hinterlässt weder einen Auftrag noch eine Zielwirkung.
     */
    @Test
    fun `scheitert die Transaktion der Meldung, entsteht kein Auftrag`() {
        val scene = scene()
        assertThrows<IllegalStateException> {
            app.unitOfWork.execute(TransactionScope.Tenant(scene.tenant)) { tx ->
                app.relations.insert(tx, scene.tenant, RelationInstance(scene.tenant, UUID.randomUUID(), "role_assignment", role, scene.identity, 1), fixtureOperationCauses)
                app.desiredState.changed(tx, scene.tenant, listOf(scene.identity), causes, "corr-1")
                error("Abbruch nach der Meldung")
            }
        }
        assertTrue(orders(scene).isEmpty())
        assertEquals(0, worker(scene).runOnce())
        assertTrue(users(scene.username).isEmpty())
    }

    /**
     * @spec SPEC-220 Nr. 2 Beim Ende der Zuweisung ist die Realm-Rolle im Ziel entzogen, das Konto bleibt bestehen.
     * @spec SPEC-119 Nr. 3 Der Entzugsauftrag ist verifiziert und die Zuordnung am Ziel fehlt.
     */
    @Test
    fun `das gemeldete Ende entfernt die Realm-Rolle, belegt durch Zurücklesen`() {
        val scene = scene()
        val relation = assign(scene)
        worker(scene).runOnce()
        assertEquals(setOf("viewer"), realmRoles(scene.username))

        end(scene, relation)
        assertEquals(listOf(OrderState.VERIFIED, OrderState.PENDING), orders(scene).map { it.state })
        worker(scene).runOnce()

        val ended = orders(scene).last()
        assertEquals(OrderState.VERIFIED, ended.state)
        assertEquals(emptyList<Any>(), ended.verification!!.assignments)
        assertEquals(emptySet<String>(), realmRoles(scene.username))
        assertEquals(1, users(scene.username).size, "das verwaltete Konto bleibt")
    }

    /**
     * @spec SPEC-365 Nr. 3 c) und d) Zielbenutzer und gespeicherter Nachweis tragen dasselbe Kennzeichen. Das lokale Konto verweist über account_of und externe Kennung auf Identität und Paar.
     */
    @Test
    fun `mit VERIFIED entsteht das Konto, und das Kennzeichen steht im Ziel wie im gespeicherten Nachweis`() {
        val scene = scene()
        assign(scene)
        worker(scene).runOnce()

        val id = users(scene.username).single()["id"]
        val accounts = query("SELECT external_id, state, target_id FROM obj_account WHERE tenant_id = ?", scene.tenant.value) {
            listOf(it.getString(1), it.getString(2), it.getString(3))
        }
        assertEquals(listOf(listOf(id, "ACTIVE", targetId(scene.tenant))), accounts)
        assertEquals(
            listOf(1),
            query("SELECT count(*) FROM rel_account_of WHERE tenant_id = ? AND target_id = ?", scene.tenant.value, scene.identity) { it.getInt(1) },
        )
        assertEquals(
            listOf(true to id),
            query("SELECT ever_managed, external_id FROM iam_target_pair WHERE tenant_id = ?", scene.tenant.value) { it.getBoolean(1) to it.getString(2) },
        )
        val stored = query("SELECT marker FROM iam_account_creation WHERE tenant_id = ?", scene.tenant.value) { it.getString(1) }
        assertEquals(1, stored.size)
        assertEquals(stored, marker(scene.username), "das Kennzeichen steht als Benutzerattribut im Ziel")
    }

    /**
     * @spec SPEC-253 Nr. 10 c) Reguläre VERIFIED-Nachführung eines vorhandenen Legacy-Kontos
     * @spec SPEC-441 Nr. 4 g) (2) Die benannte Änderung bleibt im tatsächlich gebundenen Legacy-Layout
     */
    @Test
    fun `verifiziertes Ziel schreibt ein vorhandenes historisches Legacy-Konto nach`() {
        val scene = scene()
        val targetId = targetId(scene.tenant)
        val accountId = UUID.nameUUIDFromBytes("account:$targetId:${scene.identity}".toByteArray(Charsets.UTF_8))
        val objects = PostgresObjectStore()
        val stands = PostgresStandCauseStore(objects)
        val initial = ObjectInstance(scene.tenant, accountId, "account", "", 1, mapOf(
            "target_id" to TypedValue.Text(targetId), "external_id" to TypedValue.Text("historical-local-id"),
            "state" to TypedValue.Text("DISABLED"), "service_account" to TypedValue.Bool(false),
            "stable_id" to TypedValue.Text("historical-stable-id"),
        ))
        val scope = TransactionScope.Tenant(scene.tenant)
        app.unitOfWork.execute(scope) { tx ->
            objects.insertFixture(tx, scene.tenant, initial)
            app.relations.insert(tx, scene.tenant,
                RelationInstance(scene.tenant, accountId, "account_of", accountId, scene.identity, 1), fixtureOperationCauses)
        }
        assign(scene)
        worker(scene).runOnce()

        val verified = orders(scene).single()
        assertEquals(OrderState.VERIFIED, verified.state, verified.lastReasonCode)
        val found = users(scene.username).single()["id"] as String
        assertEquals(found, verified.verification?.externalId)
        app.unitOfWork.execute(scope) { tx ->
            val account = checkNotNull(objects.find(tx, scene.tenant, "account", accountId, false))
            assertEquals(2L, account.version)
            assertEquals(TypedValue.Text(found), account.properties["external_id"])
            assertEquals(verified.verification?.stableId?.let(TypedValue::Text), account.properties["stable_id"])
            assertEquals(listOf(initial, account), objects.versions(tx, scene.tenant, "account", accountId))
            val expected = CauseSet.of(fixtureOperationCauses.origins + verified.causes.origins, verified.causes.actors)
            assertEquals(expected, stands.read(tx, scene.tenant, StandKey.Position("account", accountId, "external_id")))
            assertEquals(expected, stands.read(tx, scene.tenant, StandKey.Position("account", accountId, "stable_id")))
            assertEquals(fixtureOperationCauses, stands.read(tx, scene.tenant, StandKey.Position("account", accountId)))
        }
    }

    /**
     * @spec SPEC-365 Nr. 3 c) Der gespeicherte Kennzeichenwert identifiziert das im Test vorangelegte Konto, das der Auftrag ohne zweite Anlage übernimmt.
     */
    @Test
    fun `eine Anlage mit verlorener Antwort erkennt der nächste Versuch als eigene`() {
        val scene = scene()
        val marker = UUID.randomUUID().toString().replace("-", "")
        assign(scene)
        connections().use { c ->
            c.prepareStatement(
                "INSERT INTO iam_account_creation (tenant_id, target_id, object_id, marker, created_at) " +
                    "VALUES (?, ?, ?, ?, ?)",
            ).use {
                it.setString(1, scene.tenant.value)
                it.setString(2, targetId(scene.tenant))
                it.setString(3, scene.identity.toString())
                it.setString(4, marker)
                it.setObject(5, Instant.EPOCH.atOffset(ZoneOffset.UTC))
                it.executeUpdate()
            }
        }
        val id = createUser(scene.username, marker)

        worker(scene).runOnce()

        val done = orders(scene).single()
        assertEquals(OrderState.VERIFIED, done.state, done.lastReasonCode)
        assertEquals(1, users(scene.username).size, "kein zweiter Benutzer")
        assertEquals(setOf("viewer"), realmRoles(scene.username))
        assertEquals(listOf(id), query("SELECT external_id FROM obj_account WHERE tenant_id = ?", scene.tenant.value) { it.getString(1) })
    }

    /**
     * @spec SPEC-365 Nr. 2 e) und Nr. 3 Gleicher Abgleichswert ohne passenden Eigentumsnachweis führt zu SCOPE_VIOLATION. Das Zielkonto bleibt ohne neue Rolle.
     */
    @Test
    fun `ein Benutzer mit gleichem Abgleichsmerkmal ohne oder mit fremdem Kennzeichen wird nicht übernommen`() {
        listOf(null, "fremd" + UUID.randomUUID().toString().replace("-", "")).forEach { foreign ->
            val scene = scene()
            createUser(scene.username, foreign)
            assign(scene)

            worker(scene).runOnce()

            val order = orders(scene).single()
            assertEquals(OrderState.QUARANTINED, order.state)
            assertEquals("SCOPE_VIOLATION", order.lastReasonCode)
            assertEquals(emptySet<String>(), realmRoles(scene.username), "nichts geschrieben")
            assertEquals(emptyList<Any>(), query("SELECT 1 FROM obj_account WHERE tenant_id = ?", scene.tenant.value) { it.getInt(1) })
        }
    }

    /**
     * @spec SPEC-365 Nr. 3 c) Fehlt das Eigentumskennzeichen nach der Anlage im Ziel, endet der Auftrag QUARANTINED mit TARGET_DEFINITION_MISSING, ohne verwaltetes Konto.
     */
    @Test
    fun `ein Realm ohne das Attribut openiam_owner zeigt das Kennzeichen nach der Anlage nicht, der Auftrag endet mit TARGET_DEFINITION_MISSING`() {
        val scene = scene(tenants = ohneKennzeichen)
        assign(scene)

        worker(scene).runOnce()

        val order = orders(scene).single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals("TARGET_DEFINITION_MISSING", order.lastReasonCode)
        val created = users(scene.username, REALM_OHNE_KENNZEICHEN).single()
        assertEquals(null, (admin("/users/${created["id"]}", REALM_OHNE_KENNZEICHEN) as Map<*, *>)["attributes"]?.let { (it as Map<*, *>)[Basiskomposition.OWNERSHIP_MARKER] }, "Keycloak führt das Attribut nicht")
        assertEquals(1, query("SELECT marker FROM iam_account_creation WHERE tenant_id = ?", scene.tenant.value) { it.getString(1) }.size, "der Nachweis liegt vor der Anlage")
        assertEquals(emptyList<Any>(), query("SELECT 1 FROM obj_account WHERE tenant_id = ?", scene.tenant.value) { it.getInt(1) }, "ohne Nachweis im Ziel kein verwaltetes Konto")
        assertEquals(emptyList<Any>(), users(scene.username), "der erste Realm bleibt unberührt")
    }

    /**
     * @spec SPEC-094 Die wiederholte Sollmeldung legt keinen weiteren Auftrag an, der erneute Connector-Aufruf erzeugt kein zweites Konto und behält die Zuordnungen bei.
     */
    @Test
    fun `Wiederholung ist wirkungsgleich`() {
        val scene = scene()
        assign(scene)
        worker(scene).runOnce()
        val order = orders(scene).single()

        app.unitOfWork.execute(TransactionScope.Tenant(scene.tenant)) { tx ->
            app.desiredState.changed(tx, scene.tenant, listOf(scene.identity), causes, "corr-1")
        }
        assertEquals(1, orders(scene).size, "gleiche Meldung ohne Änderung: kein zweiter Auftrag")
        assertEquals(0, worker(scene).runOnce())

        val session = object : ApplySession {
            override fun beforeWrite() = WriteDecision.PROCEED

            override fun recordDelivered(externalId: String) = Unit

            override fun recordCreation(proof: CreationProof) = Unit
        }
        val binding = app.targetBindings.single { it.tenantId == scene.tenant }
        val connector = binding.target
        val target = binding.ref()
        val again = ProvisioningCommand(order.commandId, order.correlationId, target, order.desired.copy(externalId = order.externalId))
        repeat(2) { assertEquals(ProvisioningResult.Outcome.ACCEPTED, connector.apply(again, session).outcome) }
        val create = ProvisioningCommand(order.commandId, order.correlationId, target, order.desired)
        assertEquals(ProvisioningResult.Outcome.ALREADY_PRESENT, connector.apply(create, session).outcome)

        assertEquals(1, users(scene.username).size)
        assertEquals(setOf("viewer"), realmRoles(scene.username))
        assertTrue(connector.readState(target, again.obj).matches.single().differences.isEmpty())
    }

    /**
     * @spec SPEC-119 Nr. 3 Der erste Lesefehler führt zu RETRYABLE und erhöht nur den Leseversuchszähler. Bei erreichbarem Ziel gelingt die verifizierte Zuordnung.
     */
    @Test
    fun `nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach`() {
        val scene = scene()
        compose("pause")
        try {
            assign(scene)
            worker(scene).runOnce()
            val waiting = orders(scene).single()
            assertEquals(OrderState.RETRYABLE, waiting.state)
            assertEquals(1, waiting.readRetries)
            assertEquals(0, waiting.attempts, "ohne gesendeten schreibenden Aufruf kein Versuch")
        } finally {
            compose("unpause")
        }
        // Die Frist nach dem ersten Fehler liegt mit dem Jitter ±20 % zwischen 1,6 s und 2,4 s (SPEC-166).
        offset = offset.plusSeconds(3)
        assertEquals(1, worker(scene).runOnce())

        assertEquals(OrderState.VERIFIED, orders(scene).single().state)
        assertEquals(setOf("viewer"), realmRoles(scene.username))
    }
}
