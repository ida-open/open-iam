package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.ContractEnvironment
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.testing.TargetAction
import io.github.pt9912.openiam.iam.testing.TargetFixture
import io.github.pt9912.openiam.iam.testing.TargetObjectSeed
import io.github.pt9912.openiam.iam.testing.TargetWrite
import java.net.InetSocketAddress
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.security.KeyStore
import java.util.Collections
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext

/**
 * Das Ziel der Vertragsfälle (SPEC-299 Nr. 2 d)): ein HTTPS-Proxy auf `127.0.0.1` vor dem Keycloak aus [umgebung].
 * Er leitet jede Anfrage unverändert weiter, schreibt die schreibenden Aufrufe der Admin-API als [TargetWrite] mit und
 * spielt die Störungen des Vertrags ein, ohne dass die Anfrage Keycloak erreicht: Lesen 503, ein Schreiben nach seiner
 * Fehlerklasse 429 (`RETRYABLE`), 500 (`OUTCOME_UNKNOWN`) oder 400 (`PERMANENT`), ein abgewiesener Entzug 403. Die
 * verlorene Antwort einer Anlage erreicht Keycloak und kommt als 502 zurück. [loseMatchValue] formt allein die Antwort
 * auf das Lesen des Benutzers über seine Kennung um. Ausgangszustände legt [seed] über
 * `partialImport` mit der Kennung des Falls an; [objects] liest Keycloak unmittelbar. Zuordnungen sind Gruppen
 * (`GROUP`, Pfad); Konten von Programmen (`service-account-…`) gehören nicht zum Inhalt.
 * Sein Zertifikat für `127.0.0.1` entsteht je Lauf mit `keytool` der laufenden JDK; [anchors] ist allein dieses.
 */
internal class KeycloakZiel(private val umgebung: KeycloakTestumgebung) :
    TargetFixture, ContractEnvironment, AutoCloseable {
    override fun reachable(): Boolean {
        umgebung.adminList("/users?max=1")
        return true
    }

    private val password = UUID.randomUUID().toString()
    private val keys = keystore()
    private val workers = Executors.newCachedThreadPool()
    private val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        httpsConfigurator = HttpsConfigurator(SSLContext.getInstance("TLS").apply {
            val managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
                .apply { init(keys, password.toCharArray()) }
            init(managers.keyManagers, null, null)
        })
        executor = workers
        createContext("/") { exchange -> handle(exchange) }
        start()
    }
    private val http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER)
        .version(HttpClient.Version.HTTP_1_1).build()
    private val journal = Collections.synchronizedList(mutableListOf<TargetWrite>())
    private val groupPaths: Map<String, String> =
        umgebung.adminList("/groups?first=0&max=100").associate { it["id"] as String to it["path"] as String }

    /** Zahl der Anfragen, die den Proxy erreicht haben, auch die an den Token-Endpunkt. */
    val requests = AtomicInteger()

    /** Zahl der Auflösungen von Zugangsdaten durch den Connector des Falls. */
    val credentials = AtomicInteger()

    override fun accesses(): Int = requests.get() + credentials.get()

    /** Je Benutzer, wie der Proxy sein `username` in einer Antwort umformt: entfernt (wahr) oder zu einer Zahl. */
    private val lostNames = Collections.synchronizedMap(mutableMapOf<String, Boolean>())

    override fun loseMatchValue(externalId: String, readable: Boolean) { lostNames[externalId] = readable }

    /** Jede Anfrage am Proxy als Methode und Pfad mit Abfrage, kodiert, in Reihenfolge; der Fall leert sie. */
    val log: MutableList<String> = Collections.synchronizedList(mutableListOf())

    @Volatile
    private var readsFail = false
    private val writeFaults = Collections.synchronizedMap(mutableMapOf<TargetAction, List<ConnectorFailure>>())
    private val rejections = Collections.synchronizedMap(mutableMapOf<TargetGrant, String>())

    @Volatile
    private var loseCreation = false

    val port: Int get() = server.address.port

    /** Vertrauensanker des Connectors: allein das Zertifikat des Proxys. */
    val anchors: KeyStore = KeyStore.getInstance("PKCS12").apply {
        load(null, null)
        setCertificateEntry("proxy", keys.getCertificate("server"))
    }

    override fun seed(objects: List<TargetObjectSeed>) {
        users().forEach { umgebung.admin("DELETE", "/users/${it["id"]}") }
        if (objects.isNotEmpty()) {
            val users = objects.map { seed ->
                mapOf<String, Any?>(
                    "id" to seed.externalId,
                    "username" to ((seed.matchValue as? TypedValue.Text)?.value ?: error("Abgleichswert ohne Text")),
                    "enabled" to (seed.state != TargetObjectState.DISABLED),
                    "attributes" to seed.marker?.let { mapOf(MARKER to listOf(it)) }.orEmpty(),
                    "groups" to seed.assignments.map { grant ->
                        check(grant.kind == KeycloakTarget.GROUP) { "Zuordnung $grant ist keine Gruppe" }
                        grant.name
                    }.sorted(),
                )
            }
            umgebung.admin("POST", "/partialImport",
                CanonicalJson.write(mapOf("ifResourceExists" to "FAIL", "users" to users)))
        }
        journal.clear()
        readsFail = false
        writeFaults.clear()
        rejections.clear()
        lostNames.clear()
        loseCreation = false
    }

    override fun objects(): List<TargetObjectSeed> = users().map { user ->
        val id = user["id"] as String
        val marker = ((user["attributes"] as? Map<*, *>)?.get(MARKER) as? List<*>)?.firstOrNull() as? String
        TargetObjectSeed(
            externalId = id,
            matchValue = TypedValue.Text(user["username"] as String),
            state = if (user["enabled"] == true) TargetObjectState.ACTIVE else TargetObjectState.DISABLED,
            assignments = umgebung.adminList("/users/$id/groups")
                .map { TargetGrant(KeycloakTarget.GROUP, it["path"] as String) }.toSet(),
            marker = marker,
        )
    }

    private fun users(): List<Map<*, *>> = umgebung.adminList("/users?first=0&max=1000&briefRepresentation=false")
        .filterNot { (it["username"] as String).startsWith("service-account-") }

    override fun writes(): List<TargetWrite> = synchronized(journal) { journal.toList() }

    override fun failReads() { readsFail = true }

    override fun failWrite(action: TargetAction, failure: ConnectorFailure) {
        writeFaults.merge(action, listOf(failure)) { waiting, next -> waiting + next }
    }

    override fun rejectRevocation(grant: TargetGrant, reasonCode: String) { rejections[grant] = reasonCode }

    override fun loseNextCreationResponse() { loseCreation = true }

    private fun handle(exchange: HttpExchange) {
        requests.incrementAndGet()
        val method = exchange.requestMethod
        val path = exchange.requestURI.rawPath + (exchange.requestURI.rawQuery?.let { "?$it" } ?: "")
        log += "$method $path"
        val body = exchange.requestBody.use { it.readAllBytes() }
        val admin = ADMIN.find(exchange.requestURI.rawPath)?.groupValues?.get(1)
        val writes = if (admin == null || method == "GET") emptyList() else classify(method, admin, body)
        val (status, answer, headers) = when {
            admin != null && method == "GET" && readsFail -> Reply(SERVICE_UNAVAILABLE)
            else -> fault(writes) ?: pass(exchange, method, path, body, writes)
        }
        headers.forEach { (name, value) -> exchange.responseHeaders.add(name, value) }
        exchange.sendResponseHeaders(status, if (answer.isEmpty()) -1 else answer.size.toLong())
        if (answer.isNotEmpty()) exchange.responseBody.use { it.write(answer) }
        exchange.close()
    }

    /** Die gestellte Abweisung oder Störung der schreibenden Aufrufe; `null`, wenn keine ansteht. */
    private fun fault(writes: List<Pair<TargetAction, TargetGrant?>>): Reply? {
        val status = when {
            writes.any { write -> write.second?.let { it in rejections } == true } -> FORBIDDEN
            else -> statusOf(writes.firstNotNullOfOrNull { nextFault(it.first) } ?: return null)
        }
        writes.forEach { (action, grant) -> journal += TargetWrite(action, grant, false) }
        return Reply(status)
    }

    /** Entnimmt den nächsten gestellten Fehler der Art [action]; `null`, wenn keiner ansteht. */
    private fun nextFault(action: TargetAction): ConnectorFailure? {
        val waiting = writeFaults[action] ?: return null
        if (waiting.size == 1) writeFaults.remove(action) else writeFaults[action] = waiting.drop(1)
        return waiting.first()
    }

    /** Leitet an Keycloak weiter und vermerkt die Aufrufe; eine verlorene Antwort auf das Anlegen wird 502. */
    private fun pass(
        exchange: HttpExchange,
        method: String,
        path: String,
        body: ByteArray,
        writes: List<Pair<TargetAction, TargetGrant?>>,
    ): Reply {
        val forwarded = forward(exchange, method, path, body)
        val applied = forwarded.status in 200..299
        writes.forEach { (action, grant) -> journal += TargetWrite(action, grant, applied) }
        if (loseCreation && writes.any { it.first == TargetAction.CREATE }) {
            loseCreation = false
            return Reply(BAD_GATEWAY)
        }
        val lost = USER_READ.matchEntire(path)?.groupValues?.get(1)?.let { lostNames[it] }
        return if (lost == null || !applied) forwarded else forwarded.copy(body = withoutName(forwarded.body, lost))
    }

    /** Die Antwort eines Benutzers ohne `username` ([absent]) bzw. mit einer Zahl an seiner Stelle. */
    private fun withoutName(body: ByteArray, absent: Boolean): ByteArray {
        val user = (JsonReader.read(String(body, Charsets.UTF_8)) as Map<*, *>).entries
            .associate { (name, value) -> name as String to value }
        val changed = if (absent) user - "username" else user + ("username" to 1L)
        return CanonicalJson.write(changed).toByteArray()
    }

    /** Die schreibenden Aufrufe einer Anfrage an die Admin-API, je mit Art und Zuordnung. */
    private fun classify(method: String, admin: String, body: ByteArray): List<Pair<TargetAction, TargetGrant?>> {
        val groups = USER_GROUP.matchEntire(admin)
        val roles = ROLE_MAPPING.matchEntire(admin)
        return when {
            method == "POST" && admin == "/users" -> listOf(TargetAction.CREATE to null)
            method == "PUT" && USER.matches(admin) -> {
                val enabled = (JsonReader.read(String(body, Charsets.UTF_8)) as? Map<*, *>)?.get("enabled")
                listOf((if (enabled == false) TargetAction.DEACTIVATE else TargetAction.ACTIVATE) to null)
            }
            method == "DELETE" && USER.matches(admin) -> listOf(TargetAction.DELETE to null)
            groups != null -> {
                val grant = groupPaths[groups.groupValues[1]]?.let { TargetGrant(KeycloakTarget.GROUP, it) }
                listOf((if (method == "DELETE") TargetAction.REVOKE else TargetAction.ASSIGN) to grant)
            }
            roles != null -> (JsonReader.read(String(body, Charsets.UTF_8)) as List<*>).map { role ->
                val name = (role as Map<*, *>)["name"] as String
                val grant = if (roles.groupValues[1] == "realm") TargetGrant(KeycloakTarget.REALM_ROLE, name) else null
                (if (method == "DELETE") TargetAction.REVOKE else TargetAction.ASSIGN) to grant
            }
            else -> emptyList()
        }
    }

    private fun forward(exchange: HttpExchange, method: String, path: String, body: ByteArray): Reply {
        val request = HttpRequest.newBuilder(umgebung.base.resolve(path))
            .method(method, if (body.isEmpty()) HttpRequest.BodyPublishers.noBody()
                else HttpRequest.BodyPublishers.ofByteArray(body))
            .apply {
                FORWARDED.forEach { name -> exchange.requestHeaders.getFirst(name)?.let { header(name, it) } }
            }
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofByteArray())
        val headers = listOf("Location", "Retry-After", "Content-Type").mapNotNull { name ->
            response.headers().firstValue(name).orElse(null)?.let { name to it }
        }
        return Reply(response.statusCode(), response.body(), headers)
    }

    private fun statusOf(failure: ConnectorFailure): Int = when (failure.errorClass) {
        ErrorClass.RETRYABLE -> TOO_MANY_REQUESTS
        ErrorClass.OUTCOME_UNKNOWN -> INTERNAL_ERROR
        else -> BAD_REQUEST
    }

    private data class Reply(
        val status: Int,
        val body: ByteArray = ByteArray(0),
        val headers: List<Pair<String, String>> = emptyList(),
    )

    private fun keystore(): KeyStore {
        val dir = Files.createTempDirectory("keycloak-proxy")
        val file = dir.resolve("server.p12")
        try {
            val keytool = ProcessBuilder(
                "${System.getProperty("java.home")}/bin/keytool", "-genkeypair", "-alias", "server", "-keyalg", "EC",
                "-groupname", "secp256r1", "-sigalg", "SHA256withECDSA", "-dname", "CN=localhost",
                "-ext", "SAN=ip:127.0.0.1", "-validity", "1", "-storetype", "PKCS12", "-keystore", file.toString(),
                "-storepass", password, "-keypass", password,
            ).redirectErrorStream(true).start()
            check(keytool.waitFor(KEYTOOL_SECONDS, TimeUnit.SECONDS) && keytool.exitValue() == 0) {
                "keytool scheiterte"
            }
            return KeyStore.getInstance("PKCS12")
                .apply { Files.newInputStream(file).use { load(it, password.toCharArray()) } }
        } finally {
            dir.toFile().deleteRecursively()
        }
    }

    override fun close() {
        server.stop(0)
        workers.shutdownNow()
    }

    companion object {
        /** Feld des Kennzeichens im User Profile des Realms. */
        const val MARKER = "openiam_owner"
        private val ADMIN = Regex("^/admin/realms/[^/]+(/.*)$")
        private val USER_READ = Regex("^/admin/realms/[^/]+/users/([^/?]+)(?:\\?.*)?$")
        private val USER = Regex("^/users/[^/]+$")
        private val USER_GROUP = Regex("^/users/[^/]+/groups/([^/]+)$")
        private val ROLE_MAPPING = Regex("^/users/[^/]+/role-mappings/(realm|clients/[^/]+)$")
        private val FORWARDED = listOf("Authorization", "Content-Type", "Accept")
        private const val KEYTOOL_SECONDS = 60L
        private const val BAD_REQUEST = 400
        private const val FORBIDDEN = 403
        private const val TOO_MANY_REQUESTS = 429
        private const val INTERNAL_ERROR = 500
        private const val BAD_GATEWAY = 502
        private const val SERVICE_UNAVAILABLE = 503
    }
}
