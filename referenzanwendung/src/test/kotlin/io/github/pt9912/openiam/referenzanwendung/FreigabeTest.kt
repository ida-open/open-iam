package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageSignature
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.time.Instant
import java.util.Base64
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FreigabeTest {
    private val installation = "werkstatt-installation"
    private val tenant = TenantId("werkstatt")
    private val freigabe = Freigabe(installation)

    /**
     * @spec SPEC-041 a) und c) Ersteller und Freigebender sind über verschiedene öffentliche Schlüssel zugeordnet.
     * @spec SPEC-463 Nr. 6 b) und c) Kanonische Zeitform und Ed25519-Signaturen eines TENANT-Nachweises.
     */
    @Test
    fun `Regelpaket und Modell liefern zwei unabhängig prüfbare Rollenunterschriften`() {
        val entries = freigabe.allowlist(tenant)

        for (fixture in listOf(rule, model)) {
            val proof = freigabe.nachweis(tenant, fixture.formatted)
            val author = requireNotNull(proof.author)
            val approver = requireNotNull(proof.approver)
            assertProof(proof, fixture)
            val authorEntry = entries.single { it.keyId == author.keyId }
            val approverEntry = entries.single { it.keyId == approver.keyId }
            assertNotEquals(author.keyId, approver.keyId)
            assertNotEquals(authorEntry.publicKey, approverEntry.publicKey)
            assertNotEquals(requireNotNull(authorEntry.principal), requireNotNull(approverEntry.principal))
            assertTrue(verifies(authorEntry, author, bytes(fixture, "AUTHOR", author)))
            assertTrue(verifies(approverEntry, approver, bytes(fixture, "APPROVER", approver)))
        }
    }

    /** @spec SPEC-463 Nr. 3 und 4 Leerraum und Schlüsselreihenfolge ändern den Paketdigest nicht. */
    @Test
    fun `Kanonische Paketbytes und umgeordnete Eingabe ergeben denselben eigenen SHA256-Digest`() {
        for (fixture in listOf(rule, model)) {
            val reordered = freigabe.nachweis(tenant, fixture.formatted)
            val canonical = freigabe.nachweis(tenant, fixture.canonical)

            assertEquals(fixture.digest, reordered.digest)
            assertEquals(fixture.digest, canonical.digest)
        }
    }

    /** @spec SPEC-041 a) Die signierte Aussage bindet Rolle, Mandant und Installation. */
    @Test
    fun `Eine Unterschrift deckt nur ihre Rolle ihren Mandanten und ihre Installation`() {
        val proof = freigabe.nachweis(tenant, rule.formatted)
        val author = requireNotNull(proof.author)
        val key = freigabe.allowlist(tenant).single { it.keyId == author.keyId }

        assertTrue(verifies(key, author, bytes(rule, "AUTHOR", author)))
        assertFalse(verifies(key, author, bytes(rule, "APPROVER", author)))
        assertFalse(verifies(key, author, bytes(rule, "AUTHOR", author, scope = TenantId("labor"))))
        assertFalse(verifies(key, author, bytes(rule, "AUTHOR", author, instance = "labor-installation")))
    }

    /** @spec SPEC-041 g) (1) Ein Erstellernachweis trägt die gültige Signatur des Erstellers. */
    @Test
    fun `Erstellernachweise für beide Paketarten tragen keine Freigabesignatur`() {
        for (fixture in listOf(rule, model)) {
            val proof = freigabe.nachweis(tenant, fixture.formatted, freigabe = false)
            val author = requireNotNull(proof.author)
            val key = freigabe.allowlist(tenant).single { it.keyId == author.keyId }

            assertProof(proof, fixture)
            assertNull(proof.approver)
            assertTrue(verifies(key, author, bytes(fixture, "AUTHOR", author)))
        }
    }

    private fun assertProof(proof: PackageApproval, fixture: PackageFixture) {
        assertEquals(installation, proof.installationId)
        assertEquals(TransactionScope.Tenant(tenant), proof.scope)
        assertEquals(fixture.packageId, proof.packageId)
        assertEquals("1", proof.version)
        assertEquals(fixture.digest, proof.digest)
        assertEquals("referenzanwendung-1", proof.approvalPolicyVersion)
    }

    private fun bytes(
        fixture: PackageFixture,
        role: String,
        signature: PackageSignature,
        scope: TenantId = tenant,
        instance: String = installation,
    ): ByteArray = listOf(
        "rule-package", role, instance, "TENANT", scope.value, fixture.packageId, "1",
        fixture.digest, "referenzanwendung-1", signature.signedAt,
    ).joinToString(separator = ",", prefix = "[", postfix = "]") { "\"$it\"" }.encodeToByteArray()

    private fun verifies(entry: AllowlistEntry, signature: PackageSignature, bytes: ByteArray): Boolean {
        assertEquals(KeyAlgorithm.ED25519, entry.algorithm)
        assertTrue(Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z""").matches(signature.signedAt))
        val time = Instant.parse(signature.signedAt)
        assertTrue(time in entry.validFrom..entry.validUntil)
        val publicKey = base64(entry.publicKey)
        val signed = base64(signature.signature)
        assertEquals(64, signed.size)
        return Signature.getInstance("Ed25519").run {
            initVerify(KeyFactory.getInstance("Ed25519").generatePublic(X509EncodedKeySpec(publicKey)))
            update(bytes)
            verify(signed)
        }
    }

    private fun base64(encoded: String): ByteArray = Base64.getDecoder().decode(encoded).also {
        assertEquals(encoded, Base64.getEncoder().encodeToString(it))
    }

    private class PackageFixture(val packageId: String, fields: List<String>) {
        private val canonicalFields =
            (listOf("\"formatVersion\":\"1\"", "\"packageId\":\"$packageId\"") + fields + "\"version\":\"1\"").sorted()
        val canonical = canonicalFields.joinToString(",", "{", "}").encodeToByteArray()
        val formatted = canonicalFields.asReversed().joinToString(",\n  ", "{\n  ", "\n}").encodeToByteArray()
        val digest = "sha256:" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical))
    }

    private val rule = PackageFixture("anzeige", listOf(
        """"metadata":{"beschreibung":"Für die Ansicht"}""",
        """"rules":[{"effect":{"attributeId":"x_display_name","kind":"SET_CALCULATED_ATTRIBUTE","value":""" +
            """{"op":"literal","type":"TEXT","value":"Ada"}},"ruleId":"anzeigen","typeId":"identity"}]""",
        """"schemaRefs":["identity"]""",
    ))

    private val model = PackageFixture("modell", listOf(
        """"policyModel":{"protectedAttributes":[],"rules":[{"actions":["rulepackage.submit"],""" +
            """"effect":"ALLOWANCE","resource":"TENANT","ruleId":"einreichen"}],"testCases":[{"caseId":"annahme",""" +
            """"expected":"ALLOW","request":{"action":"rulepackage.submit","principal":{"issuer":"https://idp.example",""" +
            """"principalId":"ersteller"},"resource":{"kind":"TENANT"}},"state":{"identities":[],"objects":[],""" +
            """"principals":[],"records":[],"relations":[],"roles":[]}}]}""",
    ))
}
