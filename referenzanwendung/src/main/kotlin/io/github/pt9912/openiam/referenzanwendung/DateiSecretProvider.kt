package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.nio.file.Files
import java.nio.file.Path
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Base64

/** Art eines Secrets nach SPEC-095 f). */
enum class SecretKind {
    PASSWORD,
    BEARER_TOKEN,
    CLIENT_CREDENTIALS,
    KEY_AND_CERTIFICATE_CHAIN,
}

/** Datei des Betriebs zu einer Referenz: ihr Pfad und die Art des Werts, den sie trägt. */
class SecretFile(val path: Path, val kind: SecretKind)

/** `resolve` liefert keinen Wert; Meldung nennt Referenz und Pfad, nie einen Teil der Datei (SPEC-187 Nr. 13 c)). */
class SecretUnavailable(message: String) : RuntimeException(message)

/**
 * `SecretProvider` der Referenzanwendung (SPEC-187 Nr. 13, ADR-0037 Nr. 9): liest den Wert zu einer Referenz bei jedem
 * `resolve` aus der Datei, die [files] der Referenz zuordnet. Die Datei ist ein JSON-Objekt in UTF-8 mit genau den
 * Schlüsseln ihrer Art, jeder Wert eine nicht leere Zeichenkette; `KEY_AND_CERTIFICATE_CHAIN` führt `privateKey` als
 * PEM-Block `PRIVATE KEY` (PKCS #8) und `certificateChain` als PEM-Blöcke `CERTIFICATE`, das eigene zuerst, ohne Text
 * außerhalb der Blöcke. Jede Abweichung, auch eine fehlende oder nicht lesbare Datei, ist eine [SecretUnavailable]
 * ohne Ursache.
 * Grenze: Er prüft nicht, ob Schlüssel und erstes Zertifikat zusammengehören; eine Datei über [MAX_BYTES] gilt als
 * ungültig, und er liest höchstens [MAX_BYTES] Bytes mehr eins. Scheitert `resolve`, nennt das Log Referenz und Pfad.
 */
class DateiSecretProvider(
    private val files: Map<SecretRef, SecretFile>,
    private val log: System.Logger = System.getLogger("open-iam.secrets"),
) : SecretProvider {
    /** Wahr, wenn die Betriebskonfiguration zu [ref] einen Pfad nennt. */
    fun knows(ref: SecretRef): Boolean = ref in files

    override fun resolve(ref: SecretRef): SecretValue {
        val name = "${ref.scope}/${ref.name}"
        val file = files[ref] ?: throw unavailable("Secret $name hat keinen Pfad")
        return load(file) ?: throw unavailable("Secret $name aus ${file.path} ist kein gültiger Wert")
    }

    /** Meldung und Log (Stufe `WARNING`) nennen Referenz und Pfad, nie einen Teil der Datei. */
    private fun unavailable(message: String): SecretUnavailable {
        log.log(System.Logger.Level.WARNING, message)
        return SecretUnavailable(message)
    }

    private fun load(file: SecretFile): SecretValue? = try {
        val text = readText(file.path)
        val fields = text?.let { fields(file.kind, JsonReader.read(it)) }
        fields?.let { build(file.kind, it) }
    } catch (failure: IOException) {
        null
    } catch (failure: IllegalArgumentException) {
        null
    } catch (failure: GeneralSecurityException) {
        null
    }

    private fun readText(path: Path): String? {
        if (Files.size(path) > MAX_BYTES) return null
        val bytes = Files.newInputStream(path).use { it.readNBytes(MAX_BYTES.toInt() + 1) }
        if (bytes.size > MAX_BYTES) return null
        val strict = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        return strict.decode(ByteBuffer.wrap(bytes)).toString()
    }

    private fun fields(kind: SecretKind, json: Any?): Map<String, String>? {
        val map = json as? Map<*, *> ?: return null
        if (map.keys != KEYS.getValue(kind)) return null
        val texts = map.entries.associate { (key, value) -> key as String to value as? String }
        return if (texts.values.any { it.isNullOrEmpty() }) null else texts.mapValues { it.value.orEmpty() }
    }

    private fun build(kind: SecretKind, fields: Map<String, String>): SecretValue? = when (kind) {
        SecretKind.PASSWORD -> SecretValue.Password(fields.getValue("password"))
        SecretKind.BEARER_TOKEN -> SecretValue.BearerToken(fields.getValue("token"))
        SecretKind.CLIENT_CREDENTIALS ->
            SecretValue.ClientCredentials(fields.getValue("clientId"), fields.getValue("clientSecret"))
        SecretKind.KEY_AND_CERTIFICATE_CHAIN -> {
            val key = privateKey(fields.getValue("privateKey"))
            val chain = certificateChain(fields.getValue("certificateChain"))
            if (key == null || chain == null) null else SecretValue.KeyAndCertificateChain(key, chain)
        }
    }

    private fun privateKey(pem: String): PrivateKey? {
        val bodies = blocks(pem, "PRIVATE KEY")
        val der = bodies?.singleOrNull() ?: return null
        return KEY_ALGORITHMS.firstNotNullOfOrNull { algorithm ->
            try {
                KeyFactory.getInstance(algorithm).generatePrivate(PKCS8EncodedKeySpec(der))
            } catch (failure: GeneralSecurityException) {
                null
            }
        }
    }

    private fun certificateChain(pem: String): List<X509Certificate>? {
        val bodies = blocks(pem, "CERTIFICATE")?.takeIf { it.isNotEmpty() } ?: return null
        val factory = CertificateFactory.getInstance("X.509")
        return bodies.map { factory.generateCertificate(ByteArrayInputStream(it)) as X509Certificate }
    }

    /** Die Inhalte aller Blöcke `label` in [pem]; `null`, wenn Text außerhalb der Blöcke steht. */
    private fun blocks(pem: String, label: String): List<ByteArray>? {
        val block = Regex("-----BEGIN $label-----([A-Za-z0-9+/=\\s]*)-----END $label-----")
        if (block.replace(pem, "").isNotBlank()) return null
        return block.findAll(pem).map { Base64.getMimeDecoder().decode(it.groupValues[1]) }.toList()
    }

    companion object {
        /** Größte Datei, die der Provider liest. */
        const val MAX_BYTES = 1L shl 20

        private val KEYS = mapOf(
            SecretKind.PASSWORD to setOf("password"),
            SecretKind.BEARER_TOKEN to setOf("token"),
            SecretKind.CLIENT_CREDENTIALS to setOf("clientId", "clientSecret"),
            SecretKind.KEY_AND_CERTIFICATE_CHAIN to setOf("privateKey", "certificateChain"),
        )

        /** Verfahren, deren PKCS-#8-Schlüssel der Provider annimmt; die Datei nennt das Verfahren nicht. */
        private val KEY_ALGORITHMS = listOf("RSA", "EC", "Ed25519", "Ed448", "RSASSA-PSS", "DSA")
    }
}
