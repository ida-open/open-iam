package io.github.pt9912.openiam.blf.testing

import java.io.ByteArrayInputStream
import java.security.KeyPair
import java.security.Signature
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

/** Selbstsigniertes Zertifikat für die Fälle von `SecretProvider`: DER von Hand, gelesen von der JDK. */
internal object ContractCertificates {
    private val ecdsaWithSha256 =
        byteArrayOf(0x06, 0x08, 0x2A, 0x86.toByte(), 0x48, 0xCE.toByte(), 0x3D, 0x04, 0x03, 0x02)
    private val commonName = byteArrayOf(0x06, 0x03, 0x55, 0x04, 0x03)

    private fun der(tag: Int, content: ByteArray): ByteArray {
        val length = when {
            content.size < 0x80 -> byteArrayOf(content.size.toByte())
            content.size < 0x100 -> byteArrayOf(0x81.toByte(), content.size.toByte())
            else -> byteArrayOf(0x82.toByte(), (content.size shr 8).toByte(), content.size.toByte())
        }
        return byteArrayOf(tag.toByte()) + length + content
    }

    fun selfSigned(pair: KeyPair): X509Certificate {
        val algorithm = der(0x30, ecdsaWithSha256)
        val name = der(0x30, der(0x31, der(0x30, commonName + der(0x0C, "contract".toByteArray()))))
        val validity = der(0x30, der(0x17, "300101000000Z".toByteArray()) + der(0x17, "400101000000Z".toByteArray()))
        val version = der(0xA0, der(0x02, byteArrayOf(2)))
        val serial = der(0x02, byteArrayOf(1))
        val tbs = der(0x30, version + serial + algorithm + name + validity + name + pair.public.encoded)
        val signature = Signature.getInstance("SHA256withECDSA").run {
            initSign(pair.private)
            update(tbs)
            sign()
        }
        val certificate = der(0x30, tbs + algorithm + der(0x03, byteArrayOf(0) + signature))
        val parsed = CertificateFactory.getInstance("X.509").generateCertificate(ByteArrayInputStream(certificate))
        return parsed as X509Certificate
    }
}
