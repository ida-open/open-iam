package io.github.pt9912.openiam.blf.archive.postgresql

import java.math.BigInteger
import java.net.Socket
import java.security.AlgorithmParameters
import java.security.KeyStore
import java.security.Principal
import java.security.PublicKey
import java.security.cert.CertPathValidatorException
import java.security.cert.CertificateException
import java.security.cert.CertificateExpiredException
import java.security.cert.X509Certificate
import java.security.interfaces.ECPublicKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PSSParameterSpec
import java.time.Instant
import java.util.Date
import javax.net.ssl.SSLEngine
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509ExtendedTrustManager
import javax.net.ssl.X509TrustManager
import javax.security.auth.x500.X500Principal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ArchiveTrustProfileTest {
    /** @spec SPEC-267 Nr. 6 und 7 Prüfung des Blattes vor der Plattformprüfung. */
    @Test
    fun laesstNurGeeigneteEndzertifikateZurPlattformWeiter() {
        val delegate = TrustProbe()
        val trust = ArchiveServerTrust(delegate)
        val rsaAtLimit = LeafProbe(key = RsaProbe(3000))
        val ecAtLimit = LeafProbe(key = EcProbe(251), extendedUsage = listOf("2.5.29.37.0"))
        trust.checkServerTrusted(arrayOf<X509Certificate>(rsaAtLimit), "RSA")
        trust.checkServerTrusted(arrayOf<X509Certificate>(ecAtLimit), "EC")

        val rejected = listOf(
            LeafProbe(key = RsaProbe(2999)),
            LeafProbe(key = EcProbe(250)),
            LeafProbe(key = OtherKey),
            LeafProbe(expired = true),
            LeafProbe(extendedUsage = null),
            LeafProbe(extendedUsage = listOf("1.3.6.1.5.5.7.3.2")),
            LeafProbe(usage = null),
            LeafProbe(usage = booleanArrayOf(false, true)),
            LeafProbe(ca = true),
        )
        rejected.forEach { leaf ->
            assertThrows(CertificateException::class.java) {
                trust.checkServerTrusted(arrayOf<X509Certificate>(leaf), "RSA")
            }
        }
        assertThrows(CertificateException::class.java) { trust.checkServerTrusted(emptyArray<X509Certificate>(), "RSA") }
        assertEquals(2, delegate.checked.size)
        assertSame(rsaAtLimit, delegate.checked[0])
        assertSame(ecAtLimit, delegate.checked[1])
    }

    /** @spec SPEC-267 Nr. 5 Zertifikatssignaturen mit ECDSA, PKCS#1 und passenden PSS-Parametern. */
    @Test
    fun trenntErlaubteZertifikatssignaturenVonAnderenVerfahren() {
        val checker = CertificateSignatures()
        checker.check(LeafProbe(oid = "1.2.840.10045.4.3.2"), null)
        checker.check(LeafProbe(oid = "1.2.840.113549.1.1.11"), null)
        checker.check(LeafProbe(oid = PSS, signatureParameters = pss("SHA-256", MGF1ParameterSpec.SHA256)), null)

        val invalid = listOf(
            LeafProbe(oid = "1.2.840.113549.1.1.5"),
            LeafProbe(oid = PSS, signatureParameters = pss("SHA-1", MGF1ParameterSpec.SHA1)),
            LeafProbe(oid = PSS, signatureParameters = pss("SHA-256", MGF1ParameterSpec.SHA384)),
            LeafProbe(oid = PSS, signatureParameters = byteArrayOf(0x10, 0x11)),
        )
        invalid.forEach { leaf ->
            assertThrows(CertPathValidatorException::class.java) { checker.check(leaf, null) }
        }
    }

    /**
     * @spec SPEC-267 Nr. 7 Für Standardkonfiguration und übergebenen CA-Speicher entsteht je ein Kontext für TLS.
     */
    @Test
    fun erzeugtArchivkontextMitPlattformUndEigenemVertrauensanker() {
        val defaults = ArchiveTlsProfile().context()
        assertEquals("TLS", defaults.protocol)

        val managers = TrustManagerFactory.getInstance("PKIX").apply { init(null as KeyStore?) }.trustManagers
        val anchor = managers.filterIsInstance<X509TrustManager>().asSequence()
            .flatMap { it.acceptedIssuers.asSequence() }.first { it.basicConstraints >= 0 }
        val anchors = KeyStore.getInstance("JKS").apply {
            load(null, null)
            setCertificateEntry("ca", anchor)
        }
        assertEquals("TLS", ArchiveTlsProfile(anchors).context().protocol)
    }

    /** @spec SPEC-267 Nr. 7 Blattprüfung bei Übergabe eines Sockets oder einer TLS-Engine. */
    @Test
    fun prueftDasEndzertifikatAuchAnSocketUndEngine() {
        val delegate = TrustProbe()
        val trust = ArchiveServerTrust(delegate)
        val valid = arrayOf<X509Certificate>(LeafProbe())
        val invalid = arrayOf<X509Certificate>(LeafProbe(usage = null))
        Socket().use { socket ->
            trust.checkServerTrusted(valid, "RSA", socket)
            assertThrows(CertificateException::class.java) { trust.checkServerTrusted(invalid, "RSA", socket) }
        }
        val engine = SSLContext.getDefault().createSSLEngine()
        trust.checkServerTrusted(valid, "RSA", engine)
        assertThrows(CertificateException::class.java) { trust.checkServerTrusted(invalid, "RSA", engine) }
        assertEquals(2, delegate.checked.size)
        delegate.checked.forEach { assertSame(valid.single(), it) }
    }

    @Test
    fun fuehrtDieZertifikatspruefungVomVertrauensankerAus() {
        val checker = CertificateSignatures()
        assertFalse(checker.isForwardCheckingSupported)
        assertEquals(emptySet<String>(), checker.supportedExtensions)
        checker.init(false)
        assertThrows(CertPathValidatorException::class.java) { checker.init(true) }
    }

    private fun pss(digest: String, mgf: MGF1ParameterSpec): ByteArray =
        AlgorithmParameters.getInstance("RSASSA-PSS").apply {
            init(PSSParameterSpec(digest, "MGF1", mgf, 32, 1))
        }.encoded

    private companion object {
        const val PSS = "1.2.840.113549.1.1.10"
    }
}

private class TrustProbe : X509ExtendedTrustManager() {
    val checked = mutableListOf<X509Certificate>()
    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String, socket: Socket) = Unit
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String, engine: SSLEngine) = Unit
    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) { checked += chain.first() }
    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String, socket: Socket) =
        checkServerTrusted(chain, authType)
    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String, engine: SSLEngine) =
        checkServerTrusted(chain, authType)
}

private class LeafProbe(
    private val key: PublicKey = RsaProbe(3072),
    private val expired: Boolean = false,
    private val extendedUsage: List<String>? = listOf("1.3.6.1.5.5.7.3.1"),
    private val usage: BooleanArray? = booleanArrayOf(true),
    private val ca: Boolean = false,
    private val oid: String = "1.2.840.113549.1.1.11",
    private val signatureParameters: ByteArray? = null,
) : X509Certificate() {
    override fun getPublicKey(): PublicKey = key
    override fun checkValidity() { if (expired) throw CertificateExpiredException("abgelaufen") }
    override fun checkValidity(date: Date) = checkValidity()
    override fun getExtendedKeyUsage(): List<String>? = extendedUsage
    override fun getKeyUsage(): BooleanArray? = usage
    override fun getBasicConstraints(): Int = if (ca) 0 else -1
    override fun getSigAlgOID(): String = oid
    override fun getSigAlgParams(): ByteArray? = signatureParameters
    override fun getVersion(): Int = 3
    override fun getSerialNumber(): BigInteger = BigInteger.ONE
    override fun getIssuerX500Principal(): X500Principal = X500Principal("CN=Probe-CA")
    override fun getSubjectX500Principal(): X500Principal = X500Principal("CN=archive.local")
    @Deprecated("X.500-Principal verwenden")
    override fun getIssuerDN(): Principal = issuerX500Principal
    @Deprecated("X.500-Principal verwenden")
    override fun getSubjectDN(): Principal = subjectX500Principal
    override fun getNotBefore(): Date = Date.from(Instant.EPOCH)
    override fun getNotAfter(): Date = Date.from(Instant.parse("2099-01-01T00:00:00Z"))
    override fun getTBSCertificate(): ByteArray = byteArrayOf()
    override fun getSignature(): ByteArray = byteArrayOf()
    override fun getSigAlgName(): String = oid
    override fun getIssuerUniqueID(): BooleanArray? = null
    override fun getSubjectUniqueID(): BooleanArray? = null
    override fun getCriticalExtensionOIDs(): Set<String> = emptySet()
    override fun getNonCriticalExtensionOIDs(): Set<String> = emptySet()
    override fun getExtensionValue(oid: String): ByteArray? = null
    override fun hasUnsupportedCriticalExtension(): Boolean = false
    override fun getEncoded(): ByteArray = byteArrayOf()
    override fun verify(key: PublicKey) = Unit
    override fun verify(key: PublicKey, sigProvider: String) = Unit
    override fun toString(): String = "Blattprofil-Probe"
}

private class RsaProbe(private val bits: Int) : RSAPublicKey {
    override fun getModulus(): BigInteger = BigInteger.ONE.shiftLeft(bits - 1)
    override fun getPublicExponent(): BigInteger = BigInteger.valueOf(65537)
    override fun getFormat(): String = "X.509"
    override fun getAlgorithm(): String = "RSA"
    override fun getEncoded(): ByteArray = byteArrayOf()
}

private class EcProbe(private val bits: Int) : ECPublicKey {
    private val curve = AlgorithmParameters.getInstance("EC").apply {
        init(ECGenParameterSpec("secp256r1"))
    }.getParameterSpec(ECParameterSpec::class.java)

    override fun getParams(): ECParameterSpec =
        ECParameterSpec(curve.curve, curve.generator, BigInteger.ONE.shiftLeft(bits - 1), curve.cofactor)
    override fun getW(): ECPoint = curve.generator
    override fun getFormat(): String = "X.509"
    override fun getAlgorithm(): String = "EC"
    override fun getEncoded(): ByteArray = byteArrayOf()
}

private object OtherKey : PublicKey {
    override fun getFormat(): String = "X.509"
    override fun getAlgorithm(): String = "andere Schlüsselart"
    override fun getEncoded(): ByteArray = byteArrayOf()
}
