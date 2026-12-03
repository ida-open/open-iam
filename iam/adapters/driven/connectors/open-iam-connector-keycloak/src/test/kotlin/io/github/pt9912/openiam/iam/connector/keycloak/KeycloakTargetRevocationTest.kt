package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetRef
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.nio.file.Files
import java.security.KeyStore
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Rückrufprüfung des Trust-Managers nach SPEC-267 Nr. 7 a) und SPEC-293, gegen die Test-PKI ([TestPki]) mit OCSP-Responder
 * und Sperrliste je Aussteller. Der Server sendet das Blatt und die Zwischenzertifikate; der Connector erhält allein die
 * Wurzel als Vertrauensanker. Eine abgewiesene Verbindung erreicht den Server nicht: Er zählt jede Anfrage, die ihn
 * erreicht, und damit jedes Geheimnis, das gesendet ist.
 */
class KeycloakTargetRevocationTest {
    private val pki = TestPki()
    private val intermediate = pki.intermediate("Test-Zwischenstelle")
    private val servers = mutableListOf<HttpsServer>()
    private val requests = AtomicInteger()

    @AfterEach
    fun stop() {
        servers.forEach { it.stop(0) }
        pki.close()
    }

    @Test
    fun `eine gültige Kette mit Status in OCSP und Sperrliste wird angenommen`() {
        assertAccepted(pki.leaf(intermediate))
    }

    @Test
    fun `eine gültige Kette wird allein mit der Sperrliste angenommen, wenn der OCSP-Responder ausfällt`() {
        intermediate.ocsp = TestPki.Ocsp.ERROR
        pki.root.ocsp = TestPki.Ocsp.ERROR
        assertAccepted(pki.leaf(intermediate))
    }

    @Test
    fun `eine gültige Kette wird allein mit OCSP angenommen, wenn es keine Sperrliste gibt`() {
        intermediate.crl = false
        pki.root.crl = false
        assertAccepted(pki.leaf(intermediate))
    }

    @Test
    fun `ein zurückgerufenes Blatt weist OCSP ab`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        intermediate.crl = false
        assertRejected(leaf)
        assertAnswered("ocsp ${intermediate.index} ${leaf.certificate.serialNumber}: revoked")
    }

    @Test
    fun `ein zurückgerufenes Blatt weist die Sperrliste ab`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        intermediate.ocsp = TestPki.Ocsp.ERROR
        assertRejected(leaf)
        assertAnswered("ocsp ${intermediate.index}: Fehler", "crl ${intermediate.index} ${leaf.certificate.serialNumber}: revoked")
    }

    @Test
    fun `ein zurückgerufenes Zwischenzertifikat weist die Kette ab, auch wenn das Blatt gültig ist`() {
        val leaf = pki.leaf(intermediate)
        pki.root.revoke(intermediate.certificate)
        assertRejected(leaf)
        assertAnswered("ocsp ${pki.root.index} ${intermediate.certificate.serialNumber}: revoked")
    }

    @Test
    fun `ein Blatt ohne Verteilpunkt hat keinen ermittelbaren Status und wird abgewiesen`() {
        val leaf = pki.leaf(intermediate, TestPki.Points(ocsp = false, crl = false))
        assertRejected(leaf)
        assertTrue(pki.answered.none { " ${leaf.certificate.serialNumber}:" in it }, "der Status des Blatts wurde erfragt: ${pki.answered}")
        assertAnswered("ocsp ${pki.root.index} ${intermediate.certificate.serialNumber}: good")
    }

    @Test
    fun `ein Zwischenzertifikat ohne Verteilpunkt hat keinen ermittelbaren Status und weist die Kette ab`() {
        val bare = pki.intermediate("Zwischenstelle ohne Verteilpunkt", points = TestPki.Points(ocsp = false, crl = false))
        assertRejected(pki.leaf(bare))
        assertTrue(pki.answered.none { it.startsWith("ocsp ${pki.root.index} ") || it.startsWith("crl ${pki.root.index} ") }, "${pki.answered}")
    }

    @Test
    fun `ein Blatt, dessen Statusdienste nicht antworten, wird abgewiesen`() {
        intermediate.ocsp = TestPki.Ocsp.ERROR
        intermediate.crl = false
        assertRejected(pki.leaf(intermediate))
        assertAnswered("ocsp ${intermediate.index}: Fehler", "crl ${intermediate.index}: fehlt")
    }

    @Test
    fun `ein Blatt, dessen OCSP-Antwort den Status nicht kennt und das keine Sperrliste hat, wird abgewiesen`() {
        intermediate.ocsp = TestPki.Ocsp.UNKNOWN
        intermediate.crl = false
        val leaf = pki.leaf(intermediate)
        assertRejected(leaf)
        assertAnswered("ocsp ${intermediate.index} ${leaf.certificate.serialNumber}: unknown", "crl ${intermediate.index}: fehlt")
    }

    @Test
    fun `die Voreinstellung ist REQUIRE, auch ausdrücklich gesetzt weist der Connector das zurückgerufene Blatt ab`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        assertEquals(RevocationCheck.REQUIRE, KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }).revocation)
        assertRejected(leaf, RevocationCheck.REQUIRE)
    }

    @Test
    fun `mit OFF nimmt der Connector ein zurückgerufenes Blatt an und prüft den Status nicht`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        assertAccepted(leaf, RevocationCheck.OFF)
        val bare = pki.leaf(intermediate, TestPki.Points(ocsp = false, crl = false))
        assertAccepted(bare, RevocationCheck.OFF)
    }

    @Test
    fun `mit OFF weist der Connector ein zurückgerufenes Blatt mit falschem Namen weiter ab`() {
        val leaf = pki.leaf(intermediate, address = "10.1.2.3")
        intermediate.revoke(leaf.certificate)
        assertRejected(leaf, RevocationCheck.OFF)
    }

    @Test
    fun `mit OFF weist der Connector ein abgelaufenes Zertifikat weiter ab`() {
        assertRejected(pki.leaf(intermediate, expired = true), RevocationCheck.OFF)
    }

    @Test
    fun `mit OFF weist der Connector eine Kette ab, die nicht zum Anker führt`() {
        TestPki().use { foreign ->
            val leaf = foreign.leaf(foreign.intermediate("Fremde Zwischenstelle"))
            assertRejected(leaf, RevocationCheck.OFF)
        }
    }

    @Test
    fun `ein Zertifikat, das selbst Vertrauensanker ist, wird ohne Verteilpunkt angenommen`() {
        val server = serve(LOCAL)
        val target = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(LOCAL))
        assertNotEquals("TRANSPORT_NOT_SECURED", target.readState(ref(server), obj()).failure?.reasonCode)
        assertTrue(requests.get() > 0)
    }

    @Test
    fun `ohne Anker gelten die der Plattform auch bei der Rückrufprüfung`() {
        val probe = ProcessBuilder(
            "${System.getProperty("java.home")}/bin/java", "-cp", System.getProperty("java.class.path"), PlatformProbe::class.java.name,
        ).redirectErrorStream(true).start()
        val finished = probe.waitFor(120, TimeUnit.SECONDS)
        if (!finished) probe.destroyForcibly()
        val output = probe.inputStream.bufferedReader().use { it.readText() }
        assertTrue(finished, output)
        assertEquals(listOf("verbunden", "TRANSPORT_NOT_SECURED"), output.trim().lines().takeLast(2), output)
    }

    /**
     * Eigener Prozess, dessen Anker der Plattform allein die Wurzel einer Test-PKI sind: Das Blatt wird angenommen und das
     * zurückgerufene abgewiesen; meldet je `TRANSPORT_NOT_SECURED` oder `verbunden`.
     */
    object PlatformProbe {
        @JvmStatic
        fun main(args: Array<String>) {
            TestPki().use { pki ->
                val file = Files.createTempFile("plattform-anker", ".p12")
                pki.anchors().store(Files.newOutputStream(file), PASSWORD.toCharArray())
                System.setProperty("javax.net.ssl.trustStore", file.toString())
                System.setProperty("javax.net.ssl.trustStoreType", "PKCS12")
                System.setProperty("javax.net.ssl.trustStorePassword", PASSWORD)
                val issuer = pki.intermediate("Test-Zwischenstelle")
                val good = pki.leaf(issuer)
                val revoked = pki.leaf(issuer)
                issuer.revoke(revoked.certificate)
                for (leaf in listOf(good, revoked)) {
                    val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
                        httpsConfigurator = HttpsConfigurator(serverTls(leaf.keys(PASSWORD.toCharArray())))
                        createContext("/") { exchange ->
                            exchange.requestBody.use { it.readAllBytes() }
                            val body = """{"access_token":"t"}""".toByteArray()
                            exchange.sendResponseHeaders(200, body.size.toLong())
                            exchange.responseBody.use { it.write(body) }
                        }
                        start()
                    }
                    try {
                        val code = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }).readState(ref(server), obj()).failure?.reasonCode
                        println(if (code == "TRANSPORT_NOT_SECURED") code else "verbunden")
                    } finally {
                        server.stop(0)
                    }
                }
                Files.delete(file)
            }
        }
    }

    private fun assertAnswered(vararg lines: String) {
        lines.forEach { assertTrue(it in pki.answered, "$it fehlt unter ${pki.answered}") }
    }

    private fun assertAccepted(leaf: TestPki.Leaf, revocation: RevocationCheck? = null) {
        assertNotEquals("TRANSPORT_NOT_SECURED", readWith(leaf, revocation))
        assertTrue(requests.get() > 0, "die Anfrage erreichte den Server nicht")
    }

    private fun assertRejected(leaf: TestPki.Leaf, revocation: RevocationCheck? = null) {
        assertEquals("TRANSPORT_NOT_SECURED", readWith(leaf, revocation))
        assertEquals(0, requests.get(), "ein Geheimnis erreichte den Server")
    }

    /** Der `reasonCode` des Lesens gegen einen Server mit [leaf]; `null` ohne Fehler. */
    private fun readWith(leaf: TestPki.Leaf, revocation: RevocationCheck?): String? {
        val server = serve(leaf.keys(PASSWORD.toCharArray()))
        val secrets = { _: SecretRef -> SecretValue.ClientCredentials("c", "s") }
        val target = if (revocation == null) KeycloakTarget(secrets, pki.anchors()) else KeycloakTarget(secrets, pki.anchors(), revocation = revocation)
        return target.readState(ref(server), obj()).failure?.reasonCode
    }

    /** HTTPS-Server mit dem Schlüssel unter `server` in [keys]; er beantwortet den Token-Aufruf und zählt jede Anfrage. */
    private fun serve(keys: KeyStore): HttpsServer {
        val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            httpsConfigurator = HttpsConfigurator(serverTls(keys))
            createContext("/") { exchange ->
                requests.incrementAndGet()
                exchange.requestBody.use { it.readAllBytes() }
                val token = exchange.requestURI.rawPath.endsWith("/openid-connect/token")
                val body = if (token) """{"access_token":"t"}""".toByteArray() else ByteArray(0)
                exchange.sendResponseHeaders(if (token) 200 else 404, if (body.isEmpty()) -1 else body.size.toLong())
                if (body.isNotEmpty()) exchange.responseBody.use { it.write(body) }
                exchange.close()
            }
            start()
        }
        servers += server
        return server
    }

    private companion object {
        fun ref(server: HttpsServer) = TargetRef(
            TenantId("t-1"),
            "kc",
            1,
            TargetMapping(scope = mapOf("realm" to listOf("ziel")), objects = emptyList(), entitlements = emptyList(), positiveList = emptyList()),
            TargetAccess("b", listOf(Endpoint("https", "127.0.0.1", server.address.port)), listOf(SecretRef("s", "kc"))),
        )

        fun obj() = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1")
    }
}
