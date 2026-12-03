package io.github.pt9912.openiam.referenzanwendung

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate
import java.util.Base64

/** Schlüssel und Zertifikat, die `keytool` der laufenden JDK je Aufruf erzeugt; keiner liegt im Repository. */
class TestZertifikate(val key: PrivateKey, val certificate: X509Certificate) {
    val keyPem: String get() = pem("PRIVATE KEY", key.encoded)
    val certificatePem: String get() = pem("CERTIFICATE", certificate.encoded)

    companion object {
        private const val STORE_PASSWORD = "test-store-4711"

        /** Erzeugt ein selbstsigniertes Zertifikat mit dem Namen `CN=<name>` in einem Verzeichnis des Laufs. */
        fun erzeugen(name: String, directory: Path, rsa: Boolean = false): TestZertifikate {
            val store = directory.resolve("$name.p12")
            val keytool = File(System.getProperty("java.home"), "bin/keytool").path
            val process = ProcessBuilder(
                keytool, "-genkeypair", "-alias", name, *algorithm(rsa), "-dname", "CN=$name", "-validity", "1",
                "-storetype", "PKCS12",
                "-keystore", store.toString(), "-storepass", STORE_PASSWORD, "-keypass", STORE_PASSWORD,
            ).redirectErrorStream(true).start()
            val output = process.inputStream.readBytes().decodeToString()
            check(process.waitFor() == 0) { "keytool endete mit Fehler: $output" }
            val keys = KeyStore.getInstance("PKCS12")
            Files.newInputStream(store).use { keys.load(it, STORE_PASSWORD.toCharArray()) }
            return TestZertifikate(
                keys.getKey(name, STORE_PASSWORD.toCharArray()) as PrivateKey,
                keys.getCertificate(name) as X509Certificate,
            )
        }

        private fun algorithm(rsa: Boolean) = if (rsa) {
            arrayOf("-keyalg", "RSA", "-keysize", "2048", "-sigalg", "SHA256withRSA")
        } else {
            arrayOf("-keyalg", "EC", "-groupname", "secp256r1", "-sigalg", "SHA256withECDSA")
        }

        fun pem(label: String, der: ByteArray): String =
            "-----BEGIN $label-----\n" + Base64.getMimeEncoder(64, "\n".toByteArray()).encodeToString(der) +
                "\n-----END $label-----\n"
    }
}
