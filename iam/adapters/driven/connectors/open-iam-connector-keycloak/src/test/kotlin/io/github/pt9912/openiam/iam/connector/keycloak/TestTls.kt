package io.github.pt9912.openiam.iam.connector.keycloak

import java.nio.file.Files
import java.security.KeyStore
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext

/** Schlüssel und Zertifikate der Testserver, je Lauf mit `keytool` der laufenden JDK erzeugt. */
    internal val PASSWORD: String = UUID.randomUUID().toString()

    /** Schlüssel und selbstsigniertes Zertifikat mit dem Namen [san], je Lauf mit `keytool` der laufenden JDK erzeugt. */
    internal fun keystore(san: String): KeyStore {
        val dir = Files.createTempDirectory("keycloak-target-test")
        val file = dir.resolve("server.p12")
        val keytool = ProcessBuilder(
            "${System.getProperty("java.home")}/bin/keytool", "-genkeypair", "-alias", "server", "-keyalg", "EC",
            "-groupname", "secp256r1", "-sigalg", "SHA256withECDSA", "-dname", "CN=localhost",
            "-ext", "SAN=$san", "-validity", "1", "-storetype", "PKCS12", "-keystore", file.toString(),
            "-storepass", PASSWORD, "-keypass", PASSWORD,
        ).redirectErrorStream(true).start()
        check(keytool.waitFor(60, TimeUnit.SECONDS) && keytool.exitValue() == 0) { "keytool scheiterte" }
        return KeyStore.getInstance("PKCS12").apply { Files.newInputStream(file).use { load(it, PASSWORD.toCharArray()) } }
            .also { Files.delete(file); Files.delete(dir) }
    }

    /** Für `127.0.0.1`. */
    internal val LOCAL: KeyStore = keystore("ip:127.0.0.1")

    /** Für einen anderen Namen. */
    internal val OTHER: KeyStore = keystore("dns:anders.example")

    internal fun serverTls(keys: KeyStore): SSLContext = SSLContext.getInstance("TLS").apply {
        val managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(keys, PASSWORD.toCharArray()) }
        init(managers.keyManagers, null, null)
    }

    /** Vertrauensanker: allein das Zertifikat aus [keys]. */
    internal fun anchors(keys: KeyStore): KeyStore = KeyStore.getInstance("PKCS12").apply {
        load(null, null)
        setCertificateEntry("server", keys.getCertificate("server"))
    }
