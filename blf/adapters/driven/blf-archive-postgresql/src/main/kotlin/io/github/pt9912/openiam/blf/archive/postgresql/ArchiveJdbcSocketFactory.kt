package io.github.pt9912.openiam.blf.archive.postgresql

import java.net.InetAddress
import java.net.Socket
import java.util.Properties
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/** Durch pgJDBC instanziierte Socket-Fabrik des Profils `archive`. */
class ArchiveJdbcSocketFactory internal constructor(private val delegate: SSLSocketFactory) : SSLSocketFactory() {
    constructor(properties: Properties) :
        this(checkNotNull(factories[properties.getProperty("sslfactoryarg")]).socketFactory)

    private val suites = SUITES.filter { it in delegate.supportedCipherSuites }.toTypedArray()

    override fun getDefaultCipherSuites() = suites.copyOf()
    override fun getSupportedCipherSuites() = suites.copyOf()

    override fun createSocket(socket: Socket, host: String, port: Int, autoClose: Boolean): Socket =
        secured(delegate.createSocket(socket, host, port, autoClose))

    override fun createSocket(host: String, port: Int): Socket = secured(delegate.createSocket(host, port))

    override fun createSocket(host: String, port: Int, local: InetAddress, localPort: Int): Socket =
        secured(delegate.createSocket(host, port, local, localPort))

    override fun createSocket(host: InetAddress, port: Int): Socket = secured(delegate.createSocket(host, port))

    override fun createSocket(host: InetAddress, port: Int, local: InetAddress, localPort: Int): Socket =
        secured(delegate.createSocket(host, port, local, localPort))

    override fun createSocket(): Socket = secured(delegate.createSocket())

    private fun secured(socket: Socket): SSLSocket = (socket as SSLSocket).apply {
        sslParameters = sslParameters.apply {
            protocols = PROTOCOLS.filter { it in supportedProtocols }.toTypedArray()
            cipherSuites = suites
            namedGroups = GROUPS
            signatureSchemes = SIGNATURES
            endpointIdentificationAlgorithm = "HTTPS"
        }
    }

    companion object {
        private val factories = ConcurrentHashMap<String, SSLContext>()

        /** Bindung gilt bis zur Rückkehr des Treibers, auch bei dessen eigenem Login-Thread. */
        internal fun <T> bound(context: SSLContext, connect: (String) -> T): T {
            val id = UUID.randomUUID().toString()
            factories[id] = context
            try {
                return connect(id)
            } finally {
                factories.remove(id)
            }
        }

        private val PROTOCOLS = listOf("TLSv1.3", "TLSv1.2")
        private val GROUPS = arrayOf(
            "brainpoolP256r1", "brainpoolP384r1", "brainpoolP512r1",
            "brainpoolP256r1tls13", "brainpoolP384r1tls13", "brainpoolP512r1tls13",
            "secp256r1", "secp384r1", "secp521r1", "ffdhe3072", "ffdhe4096",
        )
        private val SIGNATURES = arrayOf(
            "rsa_pss_rsae_sha256", "rsa_pss_rsae_sha384", "rsa_pss_rsae_sha512",
            "rsa_pss_pss_sha256", "rsa_pss_pss_sha384", "rsa_pss_pss_sha512",
            "ecdsa_secp256r1_sha256", "ecdsa_secp384r1_sha384", "ecdsa_secp521r1_sha512",
            "ecdsa_brainpoolP256r1tls13_sha256", "ecdsa_brainpoolP384r1tls13_sha384",
            "ecdsa_brainpoolP512r1tls13_sha512",
        )
        private val SUITES = listOf(
            "TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256", "TLS_AES_128_CCM_SHA256",
            "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256",
            "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
            "TLS_ECDHE_ECDSA_WITH_AES_256_CCM", "TLS_ECDHE_ECDSA_WITH_AES_128_CCM",
        )
    }
}
