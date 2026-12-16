package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import java.net.Socket
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.cert.CertPathBuilder
import java.security.cert.CertPathValidatorException
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.PKIXBuilderParameters
import java.security.cert.PKIXCertPathChecker
import java.security.cert.PKIXRevocationChecker
import java.security.cert.TrustAnchor
import java.security.cert.X509CertSelector
import java.security.cert.X509Certificate
import java.security.interfaces.ECPublicKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PSSParameterSpec
import javax.net.ssl.CertPathTrustManagerParameters
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLEngine
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509ExtendedTrustManager
import javax.net.ssl.X509TrustManager

/** Vertrauensanker der Verbindung `archive` mit dem TLS-Standardprofil nach SPEC-267. */
class ArchiveTlsProfile(private val anchors: KeyStore? = null) {
    internal fun context(): SSLContext = try {
        val parameters = PKIXBuilderParameters(caAnchors(), X509CertSelector())
        parameters.isRevocationEnabled = false
        val checker = CertPathBuilder.getInstance("PKIX").revocationChecker as PKIXRevocationChecker
        parameters.addCertPathChecker(checker)
        parameters.addCertPathChecker(CertificateSignatures())
        val trust = TrustManagerFactory.getInstance("PKIX")
        trust.init(CertPathTrustManagerParameters(parameters))
        val platform = trust.trustManagers.filterIsInstance<X509ExtendedTrustManager>().singleOrNull()
            ?: throw GeneralSecurityException("PKIX-Trust-Manager fehlt")
        SSLContext.getInstance("TLS").apply { init(null, arrayOf(ArchiveServerTrust(platform)), null) }
    } catch (_: GeneralSecurityException) {
        throw BlfException(ErrorCode.TRANSPORT_NOT_SECURED)
    }

    private fun caAnchors(): Set<TrustAnchor> {
        val certificates = anchors?.let { store ->
            store.aliases().asSequence().filter(store::isCertificateEntry).mapNotNull {
                store.getCertificate(it) as? X509Certificate
            }.toList()
        } ?: platformCertificates()
        // Ein Endzertifikat bleibt Teil des geprüften Pfads, auch wenn es im Trust Store steht.
        return certificates.filter { it.basicConstraints >= 0 }.mapTo(mutableSetOf()) { TrustAnchor(it, null) }
    }

    private fun platformCertificates(): List<X509Certificate> {
        val platform = TrustManagerFactory.getInstance("PKIX").apply { init(null as KeyStore?) }
        return platform.trustManagers.filterIsInstance<X509TrustManager>().flatMap { it.acceptedIssuers.asList() }
    }
}

internal class ArchiveServerTrust(private val platform: X509ExtendedTrustManager) : X509ExtendedTrustManager() {
    override fun getAcceptedIssuers(): Array<X509Certificate> = platform.acceptedIssuers

    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) =
        platform.checkClientTrusted(chain, authType)

    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String, socket: Socket) =
        platform.checkClientTrusted(chain, authType, socket)

    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String, engine: SSLEngine) =
        platform.checkClientTrusted(chain, authType, engine)

    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
        checkLeaf(chain)
        platform.checkServerTrusted(chain, authType)
    }

    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String, socket: Socket) {
        checkLeaf(chain)
        platform.checkServerTrusted(chain, authType, socket)
    }

    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String, engine: SSLEngine) {
        checkLeaf(chain)
        platform.checkServerTrusted(chain, authType, engine)
    }

    private fun checkLeaf(chain: Array<X509Certificate>) {
        val certificate = chain.firstOrNull() ?: throw CertificateException("Serverzertifikat fehlt")
        certificate.checkValidity()
        val keyAccepted = when (val key = certificate.publicKey) {
            is RSAPublicKey -> key.modulus.bitLength() >= RSA_MIN_BITS
            is ECPublicKey -> key.params.order.bitLength() >= EC_MIN_BITS
            else -> false
        }
        val serverEku = certificate.extendedKeyUsage.orEmpty().any { it == SERVER_AUTH || it == ANY_EKU }
        val digitalSignature = certificate.keyUsage?.getOrNull(0) == true
        if (!keyAccepted || !serverEku || !digitalSignature || certificate.basicConstraints >= 0) {
            throw CertificateException("Serverzertifikat außerhalb des Profils")
        }
    }

    private companion object {
        const val RSA_MIN_BITS = 3000
        const val EC_MIN_BITS = 251
        const val SERVER_AUTH = "1.3.6.1.5.5.7.3.1"
        const val ANY_EKU = "2.5.29.37.0"
    }
}

internal class CertificateSignatures : PKIXCertPathChecker() {
    override fun init(forward: Boolean) {
        if (forward) throw CertPathValidatorException("Pfadprüfung beginnt am Vertrauensanker")
    }

    override fun isForwardCheckingSupported() = false

    override fun getSupportedExtensions(): Set<String> = emptySet()

    override fun check(certificate: Certificate, unresolved: MutableCollection<String>?) {
        val cert = certificate as X509Certificate
        val allowed = when (cert.sigAlgOID) {
            in ECDSA_SHA2 -> true
            in RSA_PKCS1_SHA2 -> true
            RSA_PSS -> pss(cert)
            else -> false
        }
        if (!allowed) throw CertPathValidatorException("Zertifikatssignatur außerhalb des Profils")
    }

    private fun pss(cert: X509Certificate): Boolean = try {
        val parameters = AlgorithmParameters.getInstance("RSASSA-PSS").apply { init(cert.sigAlgParams) }
        val pss = parameters.getParameterSpec(PSSParameterSpec::class.java)
        pss.digestAlgorithm in SHA2 && pss.mgfAlgorithm == "MGF1" &&
            (pss.mgfParameters as? MGF1ParameterSpec)?.digestAlgorithm == pss.digestAlgorithm
    } catch (failure: Exception) {
        throw CertPathValidatorException("Ungültige PSS-Parameter", failure)
    }

    private companion object {
        const val RSA_PSS = "1.2.840.113549.1.1.10"
        val ECDSA_SHA2 = setOf("1.2.840.10045.4.3.2", "1.2.840.10045.4.3.3", "1.2.840.10045.4.3.4")
        val RSA_PKCS1_SHA2 = setOf("1.2.840.113549.1.1.11", "1.2.840.113549.1.1.12", "1.2.840.113549.1.1.13")
        val SHA2 = setOf("SHA-256", "SHA-384", "SHA-512")
    }
}
