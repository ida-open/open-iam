package io.github.pt9912.openiam.blf.testing.pki

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import io.github.pt9912.openiam.blf.testing.ContractClock
import java.io.ByteArrayInputStream
import java.math.BigInteger
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import javax.security.auth.x500.X500Principal

/**
 * Test-PKI der Harness mit Rückrufstatus (SPEC-267 Nr. 10): eine Wurzel und Zwischenzertifikate, jedes mit einem
 * OCSP-Responder und einer Sperrliste als Verteilpunkt. Schlüssel und Zertifikate entstehen je Instanz im Prozess, die
 * Statusdienste lauschen auf `127.0.0.1`; nichts verlässt den Rechner.
 * Ein Widerruf ([Issuer.revoke]) gilt in OCSP-Antwort und Sperrliste zugleich. [Issuer.ocsp] und [Issuer.crl] stellen
 * je einen der beiden Wege ab. Eine zurückgehaltene Antwort ([Issuer.delay]) wartet auf [clock]; gegen einen echten
 * Client ist das die Wanduhr.
 */
class TestPki(private val clock: ContractClock = ContractClock.wall()) : AutoCloseable {
    private val serials = AtomicInteger(1)
    private val status: HttpServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val issuers = mutableListOf<Issuer>()
    private val parentOf = mutableMapOf<Issuer, Issuer>()

    /** Was die Statusdienste beantwortet haben, je Antwort `ocsp|crl <Aussteller> <Seriennummer>: <Status>`; eine Sperrliste nennt jede zurückgerufene Nummer. */
    val answered: MutableList<String> = java.util.Collections.synchronizedList(mutableListOf())

    /** Die Wurzel; ihr Zertifikat ist der Vertrauensanker. */
    val root: Issuer = issuer("Test-Wurzel", null)

    private val workers = Executors.newCachedThreadPool { task -> Thread(task).apply { isDaemon = true } }

    init {
        status.executor = workers
        status.start()
    }

    /** Antwort des OCSP-Responders eines Ausstellers. */
    enum class Ocsp { ANSWER, UNKNOWN, ERROR }

    /** Aussteller mit Schlüssel, Zertifikat und den beiden Statusdiensten. */
    inner class Issuer internal constructor(val index: Int, val key: KeyPair, val name: X500Principal) {
        lateinit var certificate: X509Certificate
            internal set
        internal val issued: MutableSet<BigInteger> = ConcurrentHashMap.newKeySet()
        private val revoked: MutableSet<BigInteger> = ConcurrentHashMap.newKeySet()

        @Volatile
        var ocsp: Ocsp = Ocsp.ANSWER

        @Volatile
        var crl: Boolean = true

        /** Wartezeit vor jeder Antwort von OCSP-Responder und Sperrliste dieses Ausstellers. */
        @Volatile
        var delay: Duration = Duration.ZERO

        val ocspUrl: String get() = "http://127.0.0.1:${status.address.port}/ocsp/$index"
        val crlUrl: String get() = "http://127.0.0.1:${status.address.port}/crl/$index"

        fun revoke(cert: X509Certificate) {
            revoked += cert.serialNumber
        }

        internal fun isRevoked(serial: BigInteger): Boolean = serial in revoked

        internal fun revokedSerials(): Set<BigInteger> = revoked.toSet()
    }

    /** Ein Blatt mit Schlüssel und der Kette, die der Server sendet (Blatt zuerst, ohne Wurzel). */
    class Leaf(val certificate: X509Certificate, val key: PrivateKey, val chain: List<X509Certificate>) {
        fun keys(password: CharArray): KeyStore = KeyStore.getInstance("PKCS12").apply {
            load(null, null)
            setKeyEntry("server", key, password, (listOf(certificate) + chain).toTypedArray())
        }
    }

    /** Verteilpunkte, die ein Zertifikat trägt. */
    data class Points(val ocsp: Boolean = true, val crl: Boolean = true)

    /** Der Vertrauensanker: allein das Zertifikat der Wurzel. */
    fun anchors(): KeyStore = KeyStore.getInstance("PKCS12").apply {
        load(null, null)
        setCertificateEntry("wurzel", root.certificate)
    }

    /** Ein Zwischenzertifikat unter [parent] (Voreinstellung die Wurzel). */
    fun intermediate(name: String, parent: Issuer = root, points: Points = Points()): Issuer {
        val child = issuer(name, parent)
        child.certificate = sign(child, child.key.public.encoded, parent, ca = true, address = null, points)
        return child
    }

    /** Ein wählbares Blatt für einen lokalen TLS-Endpunkt unter [issuer]. */
    fun leaf(
        issuer: Issuer,
        points: Points = Points(),
        address: String = "127.0.0.1",
        expired: Boolean = false,
        commonName: String = "localhost",
        key: KeyPair = newKey(),
    ): Leaf {
        val cert = sign(Subject(commonName, key.public.encoded), issuer, ca = false, address, points, expired)
        val chain = generateSequence(issuer) { if (it === root) null else parentOf.getValue(it) }.takeWhile { it !== root }.map { it.certificate }.toList()
        return Leaf(cert, key.private, chain)
    }

    override fun close() {
        status.stop(0)
        workers.shutdownNow()
    }

    private fun issuer(name: String, parent: Issuer?): Issuer {
        val created = Issuer(issuers.size, newKey(), X500Principal("CN=$name"))
        issuers += created
        if (parent == null) {
            created.certificate = sign(created, created.key.public.encoded, created, ca = true, address = null, Points(ocsp = false, crl = false))
        } else {
            parentOf[created] = parent
        }
        status.createContext("/ocsp/${created.index}") { exchange -> answerOcsp(created, exchange) }
        status.createContext("/crl/${created.index}") { exchange -> answerCrl(created, exchange) }
        return created
    }

    private class Subject(val cn: String, val publicKey: ByteArray)

    private fun sign(subject: Issuer, publicKey: ByteArray, issuer: Issuer, ca: Boolean, address: String?, points: Points): X509Certificate =
        build(subject.name, publicKey, issuer, ca, address, points).also { issuer.issued += it.serialNumber }

    private fun sign(subject: Subject, issuer: Issuer, ca: Boolean, address: String?, points: Points, expired: Boolean): X509Certificate =
        build(X500Principal("CN=${subject.cn}"), subject.publicKey, issuer, ca, address, points, expired).also { issuer.issued += it.serialNumber }

    private fun build(
        subject: X500Principal,
        publicKey: ByteArray,
        issuer: Issuer,
        ca: Boolean,
        address: String?,
        points: Points,
        expired: Boolean = false,
    ): X509Certificate {
        val serial = BigInteger.valueOf(serials.getAndIncrement().toLong() + SERIAL_BASE)
        val now = Instant.now()
        val extensions = mutableListOf<ByteArray>()
        if (ca) {
            extensions += extension(BASIC_CONSTRAINTS, critical = true, Der.seq(Der.bool(true)))
            extensions += extension(KEY_USAGE, critical = true, Der.tlv(Der.BIT_STRING, byteArrayOf(1, KEY_CERT_SIGN_AND_CRL_SIGN)))
        }
        if (address != null) {
            extensions += extension(KEY_USAGE, critical = true, Der.tlv(Der.BIT_STRING, byteArrayOf(7, DIGITAL_SIGNATURE)))
            extensions += extension(EXTENDED_KEY_USAGE, false, Der.seq(Der.oid(SERVER_AUTH)))
            val octets = address.split('.').map { it.toInt().toByte() }.toByteArray()
            extensions += extension(SUBJECT_ALT_NAME, critical = false, Der.seq(Der.tlv(IP_ADDRESS, octets)))
        }
        if (points.ocsp) {
            extensions += extension(AUTHORITY_INFO_ACCESS, false, Der.seq(Der.seq(Der.oid(OCSP_METHOD), Der.ia5(URI, issuer.ocspUrl))))
        }
        if (points.crl) {
            val name = Der.explicit(0, Der.explicit(0, Der.ia5(URI, issuer.crlUrl)))
            extensions += extension(CRL_DISTRIBUTION_POINTS, false, Der.seq(Der.seq(name)))
        }
        val tbs = Der.seq(
            Der.explicit(0, Der.int(2)),
            Der.int(serial),
            ECDSA_SHA256,
            issuer.name.encoded,
            Der.seq(Der.utc(now.minus(Duration.ofDays(2))), Der.utc(if (expired) now.minus(Duration.ofDays(1)) else now.plus(Duration.ofDays(1)))),
            subject.encoded,
            publicKey,
            Der.explicit(3, Der.seq(*extensions.toTypedArray())),
        )
        val der = Der.seq(tbs, ECDSA_SHA256, Der.bits(signature(issuer.key.private, tbs)))
        return parse(der)
    }

    private fun parse(der: ByteArray): X509Certificate =
        CertificateFactory.getInstance("X.509").generateCertificate(ByteArrayInputStream(der)) as X509Certificate

    private fun extension(oid: String, critical: Boolean, value: ByteArray): ByteArray =
        if (critical) {
            Der.seq(Der.oid(oid), Der.bool(true), Der.octets(value))
        } else {
            Der.seq(Der.oid(oid), Der.octets(value))
        }

    private fun answerCrl(issuer: Issuer, exchange: HttpExchange) {
        exchange.requestBody.use { it.readAllBytes() }
        stall(issuer)
        if (!issuer.crl) {
            answered += "crl ${issuer.index}: fehlt"
            return respond(exchange, 404, ByteArray(0))
        }
        val now = Instant.now()
        issuer.revokedSerials().forEach { answered += "crl ${issuer.index} $it: revoked" }
        val revoked = issuer.revokedSerials().map { Der.seq(Der.int(it), Der.utc(now.minus(Duration.ofMinutes(30)))) }
        val parts = mutableListOf(
            ECDSA_SHA256,
            issuer.name.encoded,
            Der.utc(now.minus(Duration.ofHours(1))),
            Der.utc(now.plus(Duration.ofDays(1))),
        )
        if (revoked.isNotEmpty()) parts += Der.seq(*revoked.toTypedArray())
        val tbs = Der.seq(*parts.toTypedArray())
        respond(exchange, 200, Der.seq(tbs, ECDSA_SHA256, Der.bits(signature(issuer.key.private, tbs))))
    }

    private fun answerOcsp(issuer: Issuer, exchange: HttpExchange) {
        val request = exchange.requestBody.use { it.readAllBytes() }
        stall(issuer)
        if (issuer.ocsp == Ocsp.ERROR) {
            answered += "ocsp ${issuer.index}: Fehler"
            return respond(exchange, 500, ByteArray(0))
        }
        val encoded = if (exchange.requestMethod == "GET") {
            Base64.getDecoder().decode(URLDecoder.decode(exchange.requestURI.rawPath.substringAfter("/ocsp/${issuer.index}/"), Charsets.UTF_8))
        } else {
            request
        }
        val certId = Der.parse(encoded).single().children()[0].children().first { it.tag == Der.SEQUENCE }.children().first().children().first()
        val serial = BigInteger(certId.children()[3].value)
        val (label, state) = when {
            issuer.ocsp == Ocsp.UNKNOWN || serial !in issuer.issued -> "unknown" to Der.tlv(OCSP_UNKNOWN, ByteArray(0))
            issuer.isRevoked(serial) -> "revoked" to Der.tlv(OCSP_REVOKED, Der.generalized(Instant.now().minus(Duration.ofMinutes(30))))
            else -> "good" to Der.tlv(OCSP_GOOD, ByteArray(0))
        }
        answered += "ocsp ${issuer.index} $serial: $label"
        val now = Instant.now()
        val single = Der.seq(certId.raw, state, Der.generalized(now.minus(Duration.ofMinutes(1))), Der.explicit(0, Der.generalized(now.plus(Duration.ofHours(1)))))
        val data = Der.seq(Der.explicit(1, issuer.name.encoded), Der.generalized(now), Der.seq(single))
        val basic = Der.seq(data, ECDSA_SHA256, Der.bits(signature(issuer.key.private, data)))
        val bytes = Der.seq(Der.oid(OCSP_BASIC), Der.octets(basic))
        respond(exchange, 200, Der.seq(Der.tlv(Der.ENUMERATED, byteArrayOf(0)), Der.explicit(0, bytes)))
    }

    /** Hält die Antwort des Ausstellers um [Issuer.delay] zurück; ein Abbruch des Servers beendet das Warten. */
    private fun stall(issuer: Issuer) {
        if (!issuer.delay.isZero) clock.sleep(issuer.delay)
    }

    private fun respond(exchange: HttpExchange, status: Int, body: ByteArray) {
        exchange.sendResponseHeaders(status, if (body.isEmpty()) -1 else body.size.toLong())
        if (body.isNotEmpty()) exchange.responseBody.use { it.write(body) }
        exchange.close()
    }

    private fun newKey(): KeyPair = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

    private fun signature(key: PrivateKey, data: ByteArray): ByteArray =
        Signature.getInstance("SHA256withECDSA").apply { initSign(key); update(data) }.sign()

    private companion object {
        const val SERIAL_BASE = 1_000L
        const val IP_ADDRESS = 0x87
        const val URI = 0x86
        const val OCSP_GOOD = 0x80
        const val OCSP_REVOKED = 0xA1
        const val OCSP_UNKNOWN = 0x82
        const val KEY_CERT_SIGN_AND_CRL_SIGN: Byte = 0x06
        const val DIGITAL_SIGNATURE: Byte = -128
        const val EXTENDED_KEY_USAGE = "2.5.29.37"
        const val SERVER_AUTH = "1.3.6.1.5.5.7.3.1"
        const val BASIC_CONSTRAINTS = "2.5.29.19"
        const val KEY_USAGE = "2.5.29.15"
        const val SUBJECT_ALT_NAME = "2.5.29.17"
        const val CRL_DISTRIBUTION_POINTS = "2.5.29.31"
        const val AUTHORITY_INFO_ACCESS = "1.3.6.1.5.5.7.1.1"
        const val OCSP_METHOD = "1.3.6.1.5.5.7.48.1"
        const val OCSP_BASIC = "1.3.6.1.5.5.7.48.1.1"
        val ECDSA_SHA256: ByteArray = Der.seq(Der.oid("1.2.840.10045.4.3.2"))
    }
}
