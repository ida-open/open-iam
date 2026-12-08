package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.cert.CertPathBuilder
import java.security.cert.CertPathValidatorException
import java.security.cert.Certificate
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
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/** Effektive Einstellungen der Verbindung `archive` nach SPEC-267. */
class ArchiveTlsProfile(
    private val anchors: KeyStore? = null,
    private val rsaMinBits: Int = DEFAULT_RSA_BITS,
    private val allowCertificatePkcs1: Boolean = true,
    private val requireRevocation: Boolean = true,
    private val justification: String? = null,
) {
    internal fun context(): SSLContext {
        val deviates = rsaMinBits != DEFAULT_RSA_BITS || !allowCertificatePkcs1 || !requireRevocation
        if (rsaMinBits !in MIN_RSA_BITS..MAX_RSA_BITS || deviates && justification?.matches(REFERENCE) != true) {
            throw BlfException(ErrorCode.TRANSPORT_CONFIGURATION_INVALID)
        }
        try {
            val parameters = anchors?.let { PKIXBuilderParameters(it, X509CertSelector()) }
                ?: PKIXBuilderParameters(platformAnchors(), X509CertSelector())
            parameters.isRevocationEnabled = false
            if (requireRevocation) {
                val checker = CertPathBuilder.getInstance("PKIX").revocationChecker as PKIXRevocationChecker
                parameters.addCertPathChecker(checker)
            }
            parameters.addCertPathChecker(CertificateProfile(rsaMinBits, allowCertificatePkcs1))
            val trust = TrustManagerFactory.getInstance("PKIX")
            trust.init(CertPathTrustManagerParameters(parameters))
            return SSLContext.getInstance("TLS").apply { init(null, trust.trustManagers, null) }
        } catch (_: GeneralSecurityException) {
            throw BlfException(ErrorCode.TRANSPORT_NOT_SECURED)
        }
    }

    private fun platformAnchors(): Set<TrustAnchor> {
        val platform = TrustManagerFactory.getInstance("PKIX").apply { init(null as KeyStore?) }
        return platform.trustManagers.filterIsInstance<X509TrustManager>()
            .flatMap { it.acceptedIssuers.asList() }.mapTo(mutableSetOf()) { TrustAnchor(it, null) }
    }

    private companion object {
        const val DEFAULT_RSA_BITS = 3000
        const val MIN_RSA_BITS = 2048
        const val MAX_RSA_BITS = 4096
        val REFERENCE = Regex("[A-Za-z0-9._:/-]{1,128}")
    }
}

private class CertificateProfile(private val rsaMinBits: Int, private val allowPkcs1: Boolean) : PKIXCertPathChecker() {
    override fun init(forward: Boolean) {
        if (forward) throw CertPathValidatorException("Pfadprüfung beginnt am Vertrauensanker")
    }

    override fun isForwardCheckingSupported() = false

    override fun getSupportedExtensions(): Set<String> = emptySet()

    override fun check(certificate: Certificate, unresolved: MutableCollection<String>?) {
        val cert = certificate as X509Certificate
        val allowed = when (cert.sigAlgOID) {
            in ECDSA_SHA2 -> true
            in RSA_PKCS1_SHA2 -> allowPkcs1
            RSA_PSS -> pss(cert)
            else -> false
        }
        if (!allowed) throw CertPathValidatorException("Zertifikatssignatur außerhalb des Profils")
        if (cert.basicConstraints < 0) checkLeaf(cert)
    }

    private fun checkLeaf(cert: X509Certificate) {
        val bits = when (val key = cert.publicKey) {
            is RSAPublicKey -> key.modulus.bitLength() >= rsaMinBits
            is ECPublicKey -> key.params.order.bitLength() >= MIN_EC_BITS
            else -> false
        }
        if (!bits || cert.extendedKeyUsage.orEmpty().none { it == SERVER_AUTH || it == ANY_EKU }) {
            throw CertPathValidatorException("Serverzertifikat außerhalb des Profils")
        }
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
        const val MIN_EC_BITS = 251
        const val SERVER_AUTH = "1.3.6.1.5.5.7.3.1"
        const val ANY_EKU = "2.5.29.37.0"
        const val RSA_PSS = "1.2.840.113549.1.1.10"
        val ECDSA_SHA2 = setOf("1.2.840.10045.4.3.2", "1.2.840.10045.4.3.3", "1.2.840.10045.4.3.4")
        val RSA_PKCS1_SHA2 = setOf("1.2.840.113549.1.1.11", "1.2.840.113549.1.1.12", "1.2.840.113549.1.1.13")
        val SHA2 = setOf("SHA-256", "SHA-384", "SHA-512")
    }
}
