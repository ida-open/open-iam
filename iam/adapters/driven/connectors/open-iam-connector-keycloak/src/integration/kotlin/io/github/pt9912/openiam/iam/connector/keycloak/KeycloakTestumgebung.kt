package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.model.JsonReader
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Testumgebung der Integrationseinheit (SPEC-542 Anm. 10 Nr. 2): Keycloak aus `src/integration/compose.yaml` unter dem
 * Compose-Projekt des Laufs. Die Client-Geheimnisse von `openiam-provisioning` (Connector) und `openiam-fixture`
 * (Aufbau und Kontrolle, `realm-admin`) entstehen je Lauf und kommen nach `up --no-start` mit `docker compose cp` in den
 * Dienst (Nr. 3 c)). [admin] ruft die Admin-API mit `openiam-fixture` unmittelbar, ohne Proxy und ohne Connector. Die
 * Dienste entfernt [close] und danach `tools/repo/integration-test.sh`.
 */
internal class KeycloakTestumgebung : AutoCloseable {
    private val directory = Files.createTempDirectory("keycloak-integration")
    private val compose = listOf("docker", "compose", "-p", eigenschaft("openiam.integration.composeProjekt"),
        "-f", eigenschaft("openiam.integration.composeDatei"))
    val provisioningSecret: String = UUID.randomUUID().toString()
    private val fixtureSecret = UUID.randomUUID().toString()
    private val http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()
    lateinit var base: URI
        private set

    init {
        try {
            val input = Files.createDirectories(directory.resolve("input"))
            Files.writeString(input.resolve("provisioning.secret"), provisioningSecret)
            Files.writeString(input.resolve("fixture.secret"), fixtureSecret)
            run("up", "--no-start", "--pull", "never")
            run("cp", "$input/.", "keycloak:/keycloak-input")
            run("up", "-d", "--wait", "--pull", "never", "keycloak")
            base = URI("http://" + run("port", "keycloak", "8080").trim())
        } catch (failure: Throwable) {
            runCatching { close() }
            throw failure
        }
    }

    private fun token(realm: String): String {
        val form = "grant_type=client_credentials&client_id=openiam-fixture&client_secret=" +
            URLEncoder.encode(fixtureSecret, Charsets.UTF_8)
        val request = HttpRequest.newBuilder(base.resolve("${realmPath("/realms", realm)}/protocol/openid-connect/token"))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form)).build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200) { "Token der Fixture: ${response.statusCode()}" }
        return (JsonReader.read(response.body()) as Map<*, *>)["access_token"] as String
    }

    /**
     * Ein Aufruf der Admin-API des Realms [realm] als `openiam-fixture`; Status außerhalb 2xx ist ein Fehler. Den Namen
     * des Realms kodiert `java.net.URI`, nicht der Connector.
     */
    fun admin(method: String, path: String, body: String? = null, realm: String = REALM): Any? {
        val request = HttpRequest.newBuilder(base.resolve("${realmPath("/admin/realms", realm)}$path"))
            .header("Authorization", "Bearer ${token(realm)}")
            .header("Content-Type", "application/json")
            .method(method, body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody())
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() in 200..299) { "Admin-API $method $path: ${response.statusCode()} ${response.body()}" }
        return response.body().takeIf { it.isNotBlank() }?.let(JsonReader::read)
    }

    fun adminList(path: String, realm: String = REALM): List<Map<*, *>> =
        (admin("GET", path, realm = realm) as List<*>).map { it as Map<*, *> }

    /** [prefix] und [realm] als ein Segment, prozentkodiert in UTF-8. */
    private fun realmPath(prefix: String, realm: String): String = URI(null, null, "$prefix/$realm", null).toASCIIString()

    /** Die Dienste entfernt allein `tools/repo/integration-test.sh`, nachdem es ihren Zustand gelesen hat. */
    override fun close() {
        directory.toFile().deleteRecursively()
    }

    private fun run(vararg args: String): String {
        val log = Files.createTempFile(directory, "compose-", ".log")
        try {
            val process = ProcessBuilder(compose + args).redirectErrorStream(true).redirectOutput(log.toFile()).start()
            if (!process.waitFor(COMPOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                error("Keycloak-Testkommando ${args.first()} hat seine Laufzeit überschritten")
            }
            val output = Files.readString(log)
            check(process.exitValue() == 0) {
                val redacted = listOf(provisioningSecret, fixtureSecret).fold(output) { text, secret ->
                    text.replace(secret, "[geschützt]")
                }
                "Keycloak-Testkommando ${args.first()}, Exit ${process.exitValue()}: $redacted"
            }
            return output
        } finally {
            Files.deleteIfExists(log)
        }
    }

    companion object {
        const val REALM = "openiam-ziel"

        /**
         * Zweiter Realm aus `src/integration/realm-kodiert.json`: Sein Name muss im Pfad kodiert werden, und ein
         * zweites Dekodieren machte aus `%2F` ein `/`.
         */
        const val KODIERT = "\u0130zmir \u00CC 100%2F"
        private const val COMPOSE_TIMEOUT_SECONDS = 300L

        private fun eigenschaft(name: String) =
            checkNotNull(System.getProperty(name)) { "Integrationslauf ohne $name — make integration-test" }
    }
}
