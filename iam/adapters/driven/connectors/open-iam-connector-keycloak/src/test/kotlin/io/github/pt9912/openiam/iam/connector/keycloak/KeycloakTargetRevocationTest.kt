package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.pki.TestPki
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.nio.file.Files
import java.security.InvalidAlgorithmParameterException
import java.security.KeyStore
import java.time.Duration
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Rückrufprüfung des Trust-Managers, gegen die Test-PKI ([TestPki]) mit OCSP-Responder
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

    /** @spec SPEC-267 Nr. 7 a) */
    @Test
    fun `eine gültige Kette mit Status in OCSP und Sperrliste wird angenommen`() {
        assertAccepted(pki.leaf(intermediate))
    }

    /** @spec SPEC-267 Nr. 7 a) sonst die Sperrliste */
    @Test
    fun `eine gültige Kette wird allein mit der Sperrliste angenommen, wenn der OCSP-Responder ausfällt`() {
        intermediate.ocsp = TestPki.Ocsp.ERROR
        pki.root.ocsp = TestPki.Ocsp.ERROR
        assertAccepted(pki.leaf(intermediate))
    }

    /** @spec SPEC-267 Nr. 7 a) sonst OCSP */
    @Test
    fun `eine gültige Kette wird allein mit OCSP angenommen, wenn es keine Sperrliste gibt`() {
        intermediate.crl = false
        pki.root.crl = false
        assertAccepted(pki.leaf(intermediate))
    }

    /** @spec SPEC-267 Nr. 7 a) */
    @Test
    fun `ein zurückgerufenes Blatt weist OCSP ab`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        intermediate.crl = false
        assertRejected(leaf)
        assertAnswered("ocsp ${intermediate.index} ${leaf.certificate.serialNumber}: revoked")
    }

    /** @spec SPEC-267 Nr. 7 a) */
    @Test
    fun `ein zurückgerufenes Blatt weist die Sperrliste ab`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        intermediate.ocsp = TestPki.Ocsp.ERROR
        assertRejected(leaf)
        assertAnswered("ocsp ${intermediate.index}: Fehler", "crl ${intermediate.index} ${leaf.certificate.serialNumber}: revoked")
    }

    /** @spec SPEC-267 Nr. 7 Rückrufstatus jedes Zertifikats im Pfad */
    @Test
    fun `ein zurückgerufenes Zwischenzertifikat weist die Kette ab, auch wenn das Blatt gültig ist`() {
        val leaf = pki.leaf(intermediate)
        pki.root.revoke(intermediate.certificate)
        assertRejected(leaf)
        assertAnswered("ocsp ${pki.root.index} ${intermediate.certificate.serialNumber}: revoked")
    }

    /** @spec SPEC-267 Nr. 7 a) Status nicht ermittelbar */
    @Test
    fun `ein Blatt ohne Verteilpunkt hat keinen ermittelbaren Status und wird abgewiesen`() {
        val leaf = pki.leaf(intermediate, TestPki.Points(ocsp = false, crl = false))
        assertRejected(leaf)
        assertTrue(pki.answered.none { " ${leaf.certificate.serialNumber}:" in it }, "der Status des Blatts wurde erfragt: ${pki.answered}")
        assertAnswered("ocsp ${pki.root.index} ${intermediate.certificate.serialNumber}: good")
    }

    /** @spec SPEC-267 Nr. 7 a) Status nicht ermittelbar */
    @Test
    fun `ein Zwischenzertifikat ohne Verteilpunkt hat keinen ermittelbaren Status und weist die Kette ab`() {
        val bare = pki.intermediate("Zwischenstelle ohne Verteilpunkt", points = TestPki.Points(ocsp = false, crl = false))
        assertRejected(pki.leaf(bare))
        assertTrue(pki.answered.none { it.startsWith("ocsp ${pki.root.index} ") || it.startsWith("crl ${pki.root.index} ") }, "${pki.answered}")
    }

    /** @spec SPEC-267 Nr. 7 a) Status nicht ermittelbar */
    @Test
    fun `ein Blatt, dessen Statusdienste nicht antworten, wird abgewiesen`() {
        intermediate.ocsp = TestPki.Ocsp.ERROR
        intermediate.crl = false
        assertRejected(pki.leaf(intermediate))
        assertAnswered("ocsp ${intermediate.index}: Fehler", "crl ${intermediate.index}: fehlt")
    }

    /** @spec SPEC-267 Nr. 7 a) Status nicht ermittelbar */
    @Test
    fun `ein Blatt, dessen OCSP-Antwort den Status nicht kennt und das keine Sperrliste hat, wird abgewiesen`() {
        intermediate.ocsp = TestPki.Ocsp.UNKNOWN
        intermediate.crl = false
        val leaf = pki.leaf(intermediate)
        assertRejected(leaf)
        assertAnswered("ocsp ${intermediate.index} ${leaf.certificate.serialNumber}: unknown", "crl ${intermediate.index}: fehlt")
    }

    /** @spec SPEC-293 Voreinstellung REQUIRE */
    @Test
    fun `die Voreinstellung ist REQUIRE, auch ausdrücklich gesetzt weist der Connector das zurückgerufene Blatt ab`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        assertEquals(RevocationCheck.REQUIRE, KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }).revocation)
        assertRejected(leaf, RevocationCheck.REQUIRE)
    }

    /** @spec SPEC-293 OFF prüft den Rückrufstatus nicht */
    @Test
    fun `mit OFF nimmt der Connector ein zurückgerufenes Blatt an und prüft den Status nicht`() {
        val leaf = pki.leaf(intermediate)
        intermediate.revoke(leaf.certificate)
        assertAccepted(leaf, RevocationCheck.OFF)
        val bare = pki.leaf(intermediate, TestPki.Points(ocsp = false, crl = false))
        assertAccepted(bare, RevocationCheck.OFF)
    }

    /** @spec SPEC-293 OFF, die übrige Prüfung gilt unverändert */
    @Test
    fun `mit OFF weist der Connector ein zurückgerufenes Blatt mit falschem Namen weiter ab`() {
        val leaf = pki.leaf(intermediate, address = "10.1.2.3")
        intermediate.revoke(leaf.certificate)
        assertRejected(leaf, RevocationCheck.OFF)
    }

    /** @spec SPEC-293 OFF, die übrige Prüfung gilt unverändert */
    @Test
    fun `mit OFF weist der Connector ein abgelaufenes Zertifikat weiter ab`() {
        assertRejected(pki.leaf(intermediate, expired = true), RevocationCheck.OFF)
    }

    /** @spec SPEC-293 OFF, die übrige Prüfung gilt unverändert */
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
    fun `ein Statusdienst, der nach der Zeitgrenze des Verbindungsaufbaus antwortet, endet vorübergehend`() {
        intermediate.delay = Duration.ofSeconds(40)
        val started = System.nanoTime()
        val failure = failureWith(pki.leaf(intermediate), null, TargetTimeouts(connect = Duration.ofSeconds(1), request = Duration.ofSeconds(100)))!!
        assertEquals(ErrorClass.RETRYABLE, failure.errorClass)
        assertTrue(Duration.ofNanos(System.nanoTime() - started) < Duration.ofSeconds(10))
        assertEquals(0, requests.get())
    }

    @Test
    fun `ein Statusdienst, der nach der Zeitgrenze des Aufrufs antwortet, endet vorübergehend`() {
        intermediate.delay = Duration.ofSeconds(40)
        val started = System.nanoTime()
        val failure = failureWith(pki.leaf(intermediate), null, TargetTimeouts(connect = Duration.ofSeconds(100), request = Duration.ofSeconds(1)))!!
        assertEquals(ErrorClass.RETRYABLE, failure.errorClass)
        assertTrue(Duration.ofNanos(System.nanoTime() - started) < Duration.ofSeconds(10))
        assertEquals(0, requests.get())
    }

    /** @spec SPEC-267 Nr. 7 a) Status nicht ermittelbar */
    @Test
    fun `ein Statusdienst, der länger braucht als die Plattform wartet, ist TRANSPORT_NOT_SECURED`() {
        val started = System.nanoTime()
        val output = run(
            WaitProbe::class.java,
            "-Dcom.sun.security.ocsp.timeout=2", "-Dcom.sun.security.ocsp.readtimeout=2",
            "-Dcom.sun.security.crl.timeout=2", "-Dcom.sun.security.crl.readtimeout=2",
        )
        assertEquals("PERMANENT TRANSPORT_NOT_SECURED 0", output.trim().lines().last(), output)
        assertTrue(Duration.ofNanos(System.nanoTime() - started) < Duration.ofSeconds(60))
    }

    @Test
    fun `ein Anker-Speicher ohne Zertifikat lässt den Konstruktor bei REQUIRE mit der Ausnahme der Plattform enden, bei OFF baut er`() {
        val empty = KeyStore.getInstance("PKCS12").apply { load(null, null) }
        val secrets = { _: SecretRef -> SecretValue.ClientCredentials("c", "s") }
        assertThrows(InvalidAlgorithmParameterException::class.java) { KeycloakTarget(secrets, empty) }
        assertEquals(RevocationCheck.OFF, KeycloakTarget(secrets, empty, revocation = RevocationCheck.OFF).revocation)
    }

    /** @spec SPEC-267 Nr. 7 Vertrauensanker der Plattform */
    @Test
    fun `ohne Anker gelten alle der Plattform auch bei der Rückrufprüfung`() {
        val output = run(PlatformProbe::class.java)
        assertEquals(listOf("verbunden", "verbunden", "TRANSPORT_NOT_SECURED"), output.trim().lines().takeLast(3), output)
    }

    /** Startet [main] in eigenem Prozess mit den Optionen [options] und liefert seine Ausgabe. */
    private fun run(main: Class<*>, vararg options: String): String {
        val probe = ProcessBuilder(
            listOf("${System.getProperty("java.home")}/bin/java") + options + listOf("-cp", System.getProperty("java.class.path"), main.name),
        ).redirectErrorStream(true).start()
        val finished = probe.waitFor(120, TimeUnit.SECONDS)
        if (!finished) probe.destroyForcibly()
        val output = probe.inputStream.bufferedReader().use { it.readText() }
        assertTrue(finished, output)
        return output
    }

    /**
     * Eigener Prozess mit Wartezeiten der Plattform von 2 s je Statusabfrage (Optionen des Aufrufers): Ein Statusdienst
     * antwortet nach 40 s, `connect` und `request` des Aufrufs betragen 100 s; meldet Fehlerklasse, `reasonCode` und die
     * Zahl der Anfragen, die den Server erreichten.
     */
    object WaitProbe {
        @JvmStatic
        fun main(args: Array<String>) {
            TestPki().use { pki ->
                val issuer = pki.intermediate("Test-Zwischenstelle")
                issuer.delay = Duration.ofSeconds(40)
                val requests = AtomicInteger()
                val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
                    httpsConfigurator = HttpsConfigurator(serverTls(pki.leaf(issuer).keys(PASSWORD.toCharArray())))
                    createContext("/") { exchange ->
                        requests.incrementAndGet()
                        exchange.requestBody.use { it.readAllBytes() }
                        exchange.sendResponseHeaders(404, -1)
                        exchange.close()
                    }
                    start()
                }
                try {
                    val target = KeycloakTarget(
                        { _ -> SecretValue.ClientCredentials("c", "s") },
                        pki.anchors(),
                        TargetTimeouts(connect = Duration.ofSeconds(100), request = Duration.ofSeconds(100)),
                    )
                    val failure = target.readState(ref(server), obj()).failure
                    println("${failure?.errorClass} ${failure?.reasonCode} ${requests.get()}")
                } finally {
                    server.stop(0)
                }
            }
        }
    }

    /**
     * Eigener Prozess, dessen Anker der Plattform die Wurzeln zweier Test-PKIs sind: Je ein Blatt unter beiden wird
     * angenommen, ein zurückgerufenes unter der ersten abgewiesen; meldet je `TRANSPORT_NOT_SECURED` oder `verbunden`.
     */
    object PlatformProbe {
        @JvmStatic
        fun main(args: Array<String>) {
            TestPki().use { first ->
                TestPki().use { second ->
                    val file = Files.createTempFile("plattform-anker", ".p12")
                    val anchors = KeyStore.getInstance("PKCS12").apply {
                        load(null, null)
                        setCertificateEntry("erste", first.root.certificate)
                        setCertificateEntry("zweite", second.root.certificate)
                    }
                    anchors.store(Files.newOutputStream(file), PASSWORD.toCharArray())
                    System.setProperty("javax.net.ssl.trustStore", file.toString())
                    System.setProperty("javax.net.ssl.trustStoreType", "PKCS12")
                    System.setProperty("javax.net.ssl.trustStorePassword", PASSWORD)
                    val issuer = first.intermediate("Test-Zwischenstelle")
                    val revoked = first.leaf(issuer)
                    issuer.revoke(revoked.certificate)
                    val leaves = listOf(first.leaf(issuer), second.leaf(second.intermediate("Zweite Zwischenstelle")), revoked)
                    leaves.forEach { println(connect(it)) }
                    Files.delete(file)
                }
            }
        }

        private fun connect(leaf: TestPki.Leaf): String {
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
                return if (code == "TRANSPORT_NOT_SECURED") code else "verbunden"
            } finally {
                server.stop(0)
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
    private fun readWith(leaf: TestPki.Leaf, revocation: RevocationCheck?): String? = failureWith(leaf, revocation)?.reasonCode

    /** Der Fehler des Lesens gegen einen Server mit [leaf] und den Zeitgrenzen [timeouts]; `null` ohne Fehler. */
    private fun failureWith(leaf: TestPki.Leaf, revocation: RevocationCheck?, timeouts: TargetTimeouts = TargetTimeouts()): ConnectorFailure? {
        val server = serve(leaf.keys(PASSWORD.toCharArray()))
        val secrets = { _: SecretRef -> SecretValue.ClientCredentials("c", "s") }
        val target = if (revocation == null) KeycloakTarget(secrets, pki.anchors(), timeouts) else KeycloakTarget(secrets, pki.anchors(), timeouts, revocation)
        return target.readState(ref(server), obj()).failure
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
