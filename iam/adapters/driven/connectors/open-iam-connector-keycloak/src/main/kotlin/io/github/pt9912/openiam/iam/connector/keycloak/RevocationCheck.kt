package io.github.pt9912.openiam.iam.connector.keycloak

import java.security.KeyStore
import java.security.cert.CertPathBuilder
import java.security.cert.PKIXBuilderParameters
import java.security.cert.PKIXRevocationChecker
import java.security.cert.TrustAnchor
import java.security.cert.X509CertSelector
import javax.net.ssl.CertPathTrustManagerParameters
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * Ob der Trust-Manager des Keycloak-Ziels den Rückrufstatus jedes Zertifikats im Pfad prüft
 * (`TRANSPORT_TLS_REVOCATION_CHECK`, SPEC-293). [REQUIRE] ist die Voreinstellung. Mit [OFF] entfällt allein der
 * Rückruf; Kette, Servername und Gültigkeit prüft der Trust-Manager unverändert (SPEC-267 Nr. 7 a)).
 */
enum class RevocationCheck {
    REQUIRE,
    OFF,
    ;

    /**
     * Der Trust-Manager `PKIX` über [anchors]; ohne Anker die der Plattform. Bei [REQUIRE] prüft der
     * `PKIXRevocationChecker` der Plattform jedes Zertifikat des Pfads ohne Anker: zuerst eine gestapelte OCSP-Antwort
     * (gewertet von der Plattform, ohne Fall), dann OCSP, dann die Sperrliste. Er läuft ohne Option; ist der Status
     * eines Zertifikats nicht ermittelbar, scheitert die Prüfung.
     */
    internal fun trustManagers(anchors: KeyStore?): Array<TrustManager> {
        val factory = TrustManagerFactory.getInstance("PKIX")
        when (this) {
            OFF -> factory.init(anchors)
            REQUIRE -> factory.init(CertPathTrustManagerParameters(checked(anchors)))
        }
        return factory.trustManagers
    }

    private fun checked(anchors: KeyStore?): PKIXBuilderParameters {
        val selector = X509CertSelector()
        val parameters =
            if (anchors != null) PKIXBuilderParameters(anchors, selector)
            else PKIXBuilderParameters(platformAnchors(), selector)
        parameters.isRevocationEnabled = false
        parameters.addCertPathChecker(CertPathBuilder.getInstance("PKIX").revocationChecker as PKIXRevocationChecker)
        return parameters
    }

    private fun platformAnchors(): Set<TrustAnchor> {
        val platform = TrustManagerFactory.getInstance("PKIX").apply { init(null as KeyStore?) }
        return platform.trustManagers.filterIsInstance<X509TrustManager>()
            .flatMap { it.acceptedIssuers.toList() }
            .map { TrustAnchor(it, null) }
            .toSet()
    }
}
