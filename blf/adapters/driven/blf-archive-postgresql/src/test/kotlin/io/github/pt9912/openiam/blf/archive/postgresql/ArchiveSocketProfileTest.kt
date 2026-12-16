package io.github.pt9912.openiam.blf.archive.postgresql

import java.net.InetAddress
import java.net.Socket
import java.util.Properties
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSession
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArchiveSocketProfileTest {
    /**
     * @spec SPEC-267 Nr. 1 a) Bindung von TLS-Profil und Servername am Socket.
     * @spec SPEC-267 Nr. 2 bis 5 Erlaubte Protokolle, Suites, Gruppen und Signaturverfahren.
     */
    @Test
    fun bindetNurErlaubteProtokolleUndSuitesMitVollstaendigemProfil() {
        val probe = ProfileSocket()
        val factory = ArchiveJdbcSocketFactory(ProfileSocketFactory(probe))
        Socket().use { transport -> factory.createSocket(transport, "archiv.local", 5432, false) }
        val parameters = probe.sslParameters
        assertArrayEquals(arrayOf("TLSv1.3", "TLSv1.2"), parameters.protocols)
        assertArrayEquals(arrayOf("TLS_AES_256_GCM_SHA384", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"),
            parameters.cipherSuites)
        assertArrayEquals(parameters.cipherSuites, factory.defaultCipherSuites)
        assertArrayEquals(parameters.cipherSuites, factory.supportedCipherSuites)
        assertEquals("HTTPS", parameters.endpointIdentificationAlgorithm)
        assertEquals(listOf(
            "brainpoolP256r1", "brainpoolP384r1", "brainpoolP512r1", "brainpoolP256r1tls13", "brainpoolP384r1tls13",
            "brainpoolP512r1tls13", "secp256r1", "secp384r1", "secp521r1", "ffdhe3072", "ffdhe4096",
        ), parameters.namedGroups.toList())
        assertEquals(listOf(
            "rsa_pss_rsae_sha256", "rsa_pss_rsae_sha384", "rsa_pss_rsae_sha512", "rsa_pss_pss_sha256",
            "rsa_pss_pss_sha384", "rsa_pss_pss_sha512", "ecdsa_secp256r1_sha256", "ecdsa_secp384r1_sha384",
            "ecdsa_secp521r1_sha512", "ecdsa_brainpoolP256r1tls13_sha256", "ecdsa_brainpoolP384r1tls13_sha384",
            "ecdsa_brainpoolP512r1tls13_sha512",
        ), parameters.signatureSchemes.toList())
    }

    /** @spec SPEC-267 Nr. 2 Ein fehlendes erlaubtes Protokoll wird nicht an den Socket gebunden. */
    @Test
    fun bindetNurVonDerPlattformAngeboteneProtokolle() {
        val probe = ProfileSocket(protocols = arrayOf("TLSv1.2", "TLSv1.1"))
        val factory = ArchiveJdbcSocketFactory(ProfileSocketFactory(probe))
        factory.createSocket()
        assertArrayEquals(arrayOf("TLSv1.2"), probe.sslParameters.protocols)
    }

    /** @spec SPEC-267 Nr. 1 a) Jeder von der Archivfabrik erzeugte Socket trägt das TLS-Profil. */
    @Test
    fun bindetDasProfilBeiAllenAdressvarianten() {
        val loopback = InetAddress.getLoopbackAddress()
        val forms = listOf<(ArchiveJdbcSocketFactory) -> Socket>(
            { it.createSocket("archiv.local", 5432) },
            { it.createSocket("archiv.local", 5432, loopback, 0) },
            { it.createSocket(loopback, 5432) },
            { it.createSocket(loopback, 5432, loopback, 0) },
        )
        forms.forEach { create ->
            val socket = ProfileSocket()
            val factory = ArchiveJdbcSocketFactory(ProfileSocketFactory(socket))
            assertSame(socket, create(factory))
            assertEquals("HTTPS", socket.sslParameters.endpointIdentificationAlgorithm)
            assertArrayEquals(arrayOf("TLSv1.3", "TLSv1.2"), socket.sslParameters.protocols)
        }
    }

    @Test
    fun verwendetDieTLSFabrikNurInnerhalbIhrerTreiberbindung() {
        val properties = Properties()
        ArchiveJdbcSocketFactory.bound(SSLContext.getDefault()) { token ->
            properties.setProperty("sslfactoryarg", token)
            assertTrue(ArchiveJdbcSocketFactory(properties).supportedCipherSuites.isNotEmpty())
        }
        assertThrows(IllegalStateException::class.java) { ArchiveJdbcSocketFactory(properties) }
    }
}

private class ProfileSocketFactory(private val socket: ProfileSocket) : SSLSocketFactory() {
    override fun getDefaultCipherSuites(): Array<String> = socket.supportedCipherSuites
    override fun getSupportedCipherSuites(): Array<String> = socket.supportedCipherSuites
    override fun createSocket(socket: Socket, host: String, port: Int, autoClose: Boolean): Socket = this.socket
    override fun createSocket(host: String, port: Int): Socket = socket
    override fun createSocket(host: String, port: Int, local: InetAddress, localPort: Int): Socket = socket
    override fun createSocket(host: InetAddress, port: Int): Socket = socket
    override fun createSocket(host: InetAddress, port: Int, local: InetAddress, localPort: Int): Socket = socket
    override fun createSocket(): Socket = socket
}

private class ProfileSocket(
    private val protocols: Array<String> = arrayOf("TLSv1.2", "TLSv1", "TLSv1.3"),
) : SSLSocket() {
    private var parameters = SSLParameters()

    override fun getSupportedCipherSuites(): Array<String> = arrayOf(
        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_AES_256_GCM_SHA384",
    )

    override fun getEnabledCipherSuites(): Array<String> = parameters.cipherSuites
    override fun setEnabledCipherSuites(suites: Array<String>) { parameters.cipherSuites = suites }
    override fun getSupportedProtocols(): Array<String> = protocols
    override fun getEnabledProtocols(): Array<String> = parameters.protocols
    override fun setEnabledProtocols(protocols: Array<String>) { parameters.protocols = protocols }
    override fun getSSLParameters(): SSLParameters = parameters
    override fun setSSLParameters(parameters: SSLParameters) { this.parameters = parameters }
    override fun getSession(): SSLSession = error("Profilprobe baut keine Sitzung auf")
    override fun startHandshake() = error("Profilprobe startet keinen Handshake")
    override fun addHandshakeCompletedListener(listener: javax.net.ssl.HandshakeCompletedListener) = Unit
    override fun removeHandshakeCompletedListener(listener: javax.net.ssl.HandshakeCompletedListener) = Unit
    override fun setUseClientMode(mode: Boolean) = Unit
    override fun getUseClientMode(): Boolean = true
    override fun setNeedClientAuth(need: Boolean) = Unit
    override fun getNeedClientAuth(): Boolean = false
    override fun setWantClientAuth(want: Boolean) = Unit
    override fun getWantClientAuth(): Boolean = false
    override fun setEnableSessionCreation(flag: Boolean) = Unit
    override fun getEnableSessionCreation(): Boolean = true
}
