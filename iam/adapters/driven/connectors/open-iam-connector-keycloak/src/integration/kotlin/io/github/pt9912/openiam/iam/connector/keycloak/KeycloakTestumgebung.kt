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

    private fun token(): String {
        val form = "grant_type=client_credentials&client_id=openiam-fixture&client_secret=" +
            URLEncoder.encode(fixtureSecret, Charsets.UTF_8)
        val request = HttpRequest.newBuilder(base.resolve("/realms/$REALM/protocol/openid-connect/token"))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form)).build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200) { "Token der Fixture: ${response.statusCode()}" }
        return (JsonReader.read(response.body()) as Map<*, *>)["access_token"] as String
    }

    /** Ein Aufruf der Admin-API des Realms [REALM] als `openiam-fixture`; Status außerhalb 2xx ist ein Fehler. */
    fun admin(method: String, path: String, body: String? = null): Any? {
        val request = HttpRequest.newBuilder(base.resolve("/admin/realms/$REALM$path"))
            .header("Authorization", "Bearer ${token()}")
            .header("Content-Type", "application/json")
            .method(method, body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody())
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() in 200..299) { "Admin-API $method $path: ${response.statusCode()} ${response.body()}" }
        return response.body().takeIf { it.isNotBlank() }?.let(JsonReader::read)
    }

    fun adminList(path: String): List<Map<*, *>> = (admin("GET", path) as List<*>).map { it as Map<*, *> }

    override fun close() {
        try {
            run("down", "-v", "--remove-orphans")
        } finally {
            directory.toFile().deleteRecursively()
        }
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
        private const val COMPOSE_TIMEOUT_SECONDS = 300L

        private fun eigenschaft(name: String) =
            checkNotNull(System.getProperty(name)) { "Integrationslauf ohne $name — make integration-test" }
    }
}
