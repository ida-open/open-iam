package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.lang.System.Logger.Level
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.ResourceBundle

/** `DateiSecretProvider` liest je Referenz eine Datei der konfigurierten Art. */
class DateiSecretProviderTest {
    @TempDir
    lateinit var directory: Path

    private val ref = SecretRef("test", "ziel")
    private val leak = "GEHEIMER-INHALT-4711"

    private fun provider(kind: SecretKind, file: Path) = DateiSecretProvider(mapOf(ref to SecretFile(file, kind)))

    private fun file(content: String, name: String = "wert.json"): Path =
        directory.resolve(name).also { Files.writeString(it, content) }

    private fun text(value: String) =
        "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""

    private fun json(vararg fields: Pair<String, String>) =
        fields.joinToString(",", "{", "}") { (key, value) -> "\"$key\":${text(value)}" }

    /**
     * @spec SPEC-187 Nr. 13 a) Das PASSWORD-Objekt liefert seinen Passwortwert.
     */
    @Test
    fun `die Art PASSWORD liefert das Passwort`() {
        val value = provider(SecretKind.PASSWORD, file(json("password" to "test-passwort-4711"))).resolve(ref)

        assertEquals("test-passwort-4711", (value as SecretValue.Password).password)
    }

    /**
     * @spec SPEC-187 Nr. 13 a) Das BEARER_TOKEN-Objekt liefert seinen Tokenwert.
     */
    @Test
    fun `die Art BEARER_TOKEN liefert das Token`() {
        val value = provider(SecretKind.BEARER_TOKEN, file(json("token" to "test-token-4711"))).resolve(ref)

        assertEquals("test-token-4711", (value as SecretValue.BearerToken).token)
    }

    /**
     * @spec SPEC-187 Nr. 13 a) Das CLIENT_CREDENTIALS-Objekt liefert Clientkennung und zugehörigen Wert.
     */
    @Test
    fun `die Art CLIENT_CREDENTIALS liefert clientId und clientSecret`() {
        val content = json("clientId" to "test-client", "clientSecret" to "test-geheimnis-4711")

        val value = provider(SecretKind.CLIENT_CREDENTIALS, file(content)).resolve(ref)

        assertEquals("test-client", (value as SecretValue.ClientCredentials).clientId)
        assertEquals("test-geheimnis-4711", value.clientSecret)
    }

    /**
     * @spec SPEC-187 Nr. 13 a) Schlüssel und Zertifikatskette werden mit dem eigenen Zertifikat zuerst gelesen.
     */
    @Test
    fun `die Art KEY_AND_CERTIFICATE_CHAIN liefert Schluessel und Kette mit dem eigenen Zertifikat zuerst`() {
        val own = TestZertifikate.erzeugen("eigenes", directory)
        val issuer = TestZertifikate.erzeugen("aussteller", directory)
        val content = json("privateKey" to own.keyPem, "certificateChain" to own.certificatePem + issuer.certificatePem)

        val value = provider(SecretKind.KEY_AND_CERTIFICATE_CHAIN, file(content)).resolve(ref)

        value as SecretValue.KeyAndCertificateChain
        assertEquals(own.key, value.privateKey)
        assertEquals(listOf(own.certificate, issuer.certificate), value.certificateChain)
        assertFalse(value.toString().contains(own.certificate.subjectX500Principal.name))
    }

    /**
     * @spec SPEC-187 Nr. 13 a) Äußerer Leerraum bleibt beim Lesen des Passwortwerts unberücksichtigt.
     */
    @Test
    fun `Leerraum um das Objekt gehoert nicht zum Wert`() {
        val content = "\r\n  " + json("password" to "test-passwort-4711") + "\r\n"

        val value = provider(SecretKind.PASSWORD, file(content)).resolve(ref)

        assertEquals("test-passwort-4711", (value as SecretValue.Password).password)
    }

    /**
     * @spec SPEC-187 Nr. 13 b) und c) Abweichende Dateiformen liefern keinen Wert und keinen Dateiinhalt im Fehler.
     */
    @Test
    fun `jede Abweichung der Datei einer Art laesst resolve ohne Wert scheitern und nennt keinen Inhalt`() {
        val passwords = mapOf(
            "leer" to "",
            "abgeschnitten" to "{\"password\":\"$leak",
            "Text nach dem Objekt" to json("password" to leak) + " x",
            "falscher Schluessel" to json("token" to leak),
            "Feld fehlt" to "{}",
            "Feld leer" to json("password" to ""),
            "Feld kein Text" to "{\"password\":42}",
            "Feld Liste" to "{\"password\":[\"$leak\"]}",
            "Feld null" to "{\"password\":null}",
            "zusaetzlicher Schluessel" to json("password" to leak, "extra" to "x"),
            "doppelter Schluessel" to "{\"password\":\"a\",\"password\":\"$leak\"}",
            "kein Objekt" to "[\"$leak\"]",
            "zu gross" to json("password" to "a".repeat(DateiSecretProvider.MAX_BYTES.toInt())),
        )
        for ((name, content) in passwords) assertUnavailable(name, SecretKind.PASSWORD, file(content))

        val tokens = mapOf(
            "leer" to "",
            "abgeschnitten" to "{\"token\":\"$leak",
            "Text nach dem Objekt" to json("token" to leak) + " x",
            "falscher Schluessel" to json("password" to leak),
            "Feld leer" to json("token" to ""),
            "Feld kein Text" to "{\"token\":true}",
            "zusaetzlicher Schluessel" to json("token" to leak, "extra" to "x"),
        )
        for ((name, content) in tokens) assertUnavailable("BEARER_TOKEN $name", SecretKind.BEARER_TOKEN, file(content))

        val clients = mapOf(
            "leer" to "",
            "abgeschnitten" to "{\"clientId\":\"test-client\",\"clientSecret\":\"$leak",
            "clientSecret fehlt" to json("clientId" to leak),
            "clientId leer" to json("clientId" to "", "clientSecret" to leak),
        )
        for ((name, content) in clients) assertUnavailable(name, SecretKind.CLIENT_CREDENTIALS, file(content))
    }

    /**
     * @spec SPEC-187 Nr. 13 b) und c) Ein Pfad ohne Datei, ein Verzeichnis und ungültiges UTF-8 liefern keinen Wert.
     */
    @Test
    fun `eine fehlende, eine nicht lesbare und eine nicht UTF-8 Datei lassen resolve ohne Wert scheitern`() {
        val bytes = "{\"password\":\"".toByteArray() + byteArrayOf(-1, -2) + "\"}".toByteArray()
        val invalid = directory.resolve("bytes.json").also { Files.write(it, bytes) }

        assertUnavailable("fehlende Datei", SecretKind.PASSWORD, directory.resolve("fehlt.json"))
        assertUnavailable("Verzeichnis", SecretKind.PASSWORD, directory)
        assertUnavailable("kein UTF-8", SecretKind.PASSWORD, invalid)
    }

    /**
     * @spec SPEC-187 Nr. 13 b) und c) Fehlerhafte Schlüssel- oder Zertifikatsdaten liefern keinen Wert.
     */
    @Test
    fun `eine Datei der Art KEY_AND_CERTIFICATE_CHAIN mit Mangel laesst resolve ohne Wert scheitern`() {
        val own = TestZertifikate.erzeugen("eigenes", directory)
        val garbage = TestZertifikate.pem("PRIVATE KEY", leak.toByteArray())
        val garbageCertificate = TestZertifikate.pem("CERTIFICATE", leak.toByteArray())
        val cases = mapOf(
            "Schluessel ohne Block" to (leak to own.certificatePem),
            "Schluessel kein PKCS 8" to (garbage to own.certificatePem),
            "Schluessel ist ein Zertifikat" to (own.certificatePem to own.certificatePem),
            "zwei Schluessel" to (own.keyPem + own.keyPem to own.certificatePem),
            "Text vor dem Schluessel" to (leak + "\n" + own.keyPem to own.certificatePem),
            "Kette ohne Block" to (own.keyPem to leak),
            "Kette ohne Zertifikat" to (own.keyPem to own.keyPem),
            "Kette nur Leerraum" to (own.keyPem to " \n"),
            "Zertifikat unlesbar" to (own.keyPem to garbageCertificate),
            "Text hinter der Kette" to (own.keyPem to own.certificatePem + leak),
        )

        for ((name, pems) in cases) {
            val content = json("privateKey" to pems.first, "certificateChain" to pems.second)
            assertUnavailable(name, SecretKind.KEY_AND_CERTIFICATE_CHAIN, file(content))
        }
    }

    /**
     * @spec SPEC-187 Nr. 13 Die direkte Auflösung einer Referenz ohne Pfad liefert keinen Wert.
     */
    @Test
    fun `eine Referenz ohne Pfad laesst resolve ohne Wert scheitern`() {
        val provider = DateiSecretProvider(emptyMap())

        val failure = assertThrows<SecretUnavailable> { provider.resolve(ref) }

        assertTrue(failure.message.orEmpty().contains("test/ziel"))
        assertFalse(provider.knows(ref))
    }

    /**
     * @spec SPEC-187 Nr. 13 d) Nach dem Dateitausch liest der nächste Aufruf den neuen Wert.
     */
    @Test
    fun `ein getauschter Wert wirkt ab dem naechsten resolve`() {
        val path = file(json("password" to "test-alt-4711"))
        val provider = provider(SecretKind.PASSWORD, path)
        assertEquals("test-alt-4711", (provider.resolve(ref) as SecretValue.Password).password)

        val next = file(json("password" to "test-neu-4711"), "neu.json")
        Files.move(next, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)

        assertEquals("test-neu-4711", (provider.resolve(ref) as SecretValue.Password).password)
    }

    /**
     * @spec SPEC-187 Nr. 13 b) und c) Eine leere oder abgeschnittene Schlüsseldatei liefert keinen Wert.
     */
    @Test
    fun `eine leere oder abgeschnittene Datei der Art KEY_AND_CERTIFICATE_CHAIN laesst resolve ohne Wert scheitern`() {
        val own = TestZertifikate.erzeugen("eigenes", directory)
        val complete = json("privateKey" to own.keyPem, "certificateChain" to own.certificatePem)

        assertUnavailable("leer", SecretKind.KEY_AND_CERTIFICATE_CHAIN, file(""))
        assertUnavailable("abgeschnitten", SecretKind.KEY_AND_CERTIFICATE_CHAIN, file(complete.dropLast(40)))
    }

    /**
     * @spec SPEC-187 Nr. 13 a) Der gelesene Schlüssel der RSA-Datei entspricht dem hinterlegten Schlüssel.
     */
    @Test
    fun `ein RSA-Schluessel mit Kette wird angenommen`() {
        val own = TestZertifikate.erzeugen("rsa-eigenes", directory, rsa = true)
        val content = json("privateKey" to own.keyPem, "certificateChain" to own.certificatePem)

        val value = provider(SecretKind.KEY_AND_CERTIFICATE_CHAIN, file(content)).resolve(ref)

        assertEquals(own.key, (value as SecretValue.KeyAndCertificateChain).privateKey)
    }

    /**
     * @spec SPEC-187 Nr. 13 Jede Referenz bleibt auf ihren konfigurierten Pfad begrenzt.
     */
    @Test
    fun `jede Referenz liefert allein die Datei ihres Pfads, auch ohne Pfad nie die einer anderen`() {
        val other = SecretRef("test", "anderes")
        val unknown = SecretRef("test", "unbekannt")
        val provider = DateiSecretProvider(
            mapOf(
                ref to SecretFile(file(json("password" to "test-eins-4711"), "eins.json"), SecretKind.PASSWORD),
                other to SecretFile(file(json("token" to "test-zwei-4711"), "zwei.json"), SecretKind.BEARER_TOKEN),
            ),
        )

        assertEquals("test-eins-4711", (provider.resolve(ref) as SecretValue.Password).password)
        assertEquals("test-zwei-4711", (provider.resolve(other) as SecretValue.BearerToken).token)
        val failure = assertThrows<SecretUnavailable> { provider.resolve(unknown) }
        assertTrue(failure.message.orEmpty().contains("test/unbekannt"))
        assertTrue(provider.knows(ref) && provider.knows(other) && !provider.knows(unknown))
    }

    /**
     * Die Probe hält die technische Byteobergrenze dieses Dateiproviders.
     */
    @Test
    fun `eine Datei mit genau MAX_BYTES wird gelesen, eine mit einem Byte mehr nicht`() {
        val padding = " ".repeat(DateiSecretProvider.MAX_BYTES.toInt() - json("password" to "test-4711").length)
        val atLimit = file(json("password" to "test-4711") + padding, "grenze.json")
        val over = file(json("password" to "test-4711") + padding + " ", "darueber.json")

        val value = provider(SecretKind.PASSWORD, atLimit).resolve(ref)
        assertEquals("test-4711", (value as SecretValue.Password).password)
        assertUnavailable("ein Byte zu gross", SecretKind.PASSWORD, over)
    }

    /**
     * @spec SPEC-187 Nr. 13 c) Ist die Gerätedatei vorhanden, nennt die Abweisung Referenz und Pfad.
     */
    @Test
    fun `ein Pfad auf ein Geraet ohne Ende laesst resolve ohne Wert scheitern`() {
        val device = Path.of("/dev/zero")
        assumeTrue(Files.exists(device))

        assertUnavailable("Geraet", SecretKind.PASSWORD, device)
    }

    /**
     * @spec SPEC-187 Nr. 13 c) Die Warnung nennt Referenz und Pfad. Der gesetzte Testwert fehlt.
     */
    @Test
    fun `scheitert resolve, nennt das Log Referenz und Pfad und keinen Inhalt`() {
        val entries = mutableListOf<String>()
        val logger = object : System.Logger {
            override fun getName() = "test"

            override fun isLoggable(level: Level) = true

            override fun log(level: Level, bundle: ResourceBundle?, msg: String?, thrown: Throwable?) {
                entries += "$level $msg ${thrown?.message}"
            }

            override fun log(level: Level, bundle: ResourceBundle?, format: String?, p: Array<out Any?>?) {
                entries += "$level $format"
            }
        }
        val path = file(json("password" to leak, "extra" to "x"))

        val files = mapOf(ref to SecretFile(path, SecretKind.PASSWORD))
        assertThrows<SecretUnavailable> { DateiSecretProvider(files, logger).resolve(ref) }

        val entry = entries.single()
        assertTrue(entry.startsWith("WARNING") && entry.contains("test/ziel") && entry.contains(path.toString()), entry)
        assertFalse(entry.contains(leak), entry)
    }

    private fun assertUnavailable(name: String, kind: SecretKind, path: Path) {
        val failure = assertThrows<SecretUnavailable>(name) { provider(kind, path).resolve(ref) }
        val message = failure.message.orEmpty()
        assertTrue(message.contains("test/ziel") && message.contains(path.toString()), "$name: Referenz und Pfad")
        assertFalse(message.contains(leak), "$name: kein Inhalt in der Meldung")
        assertNull(failure.cause, "$name: keine Ursache")
    }
}
