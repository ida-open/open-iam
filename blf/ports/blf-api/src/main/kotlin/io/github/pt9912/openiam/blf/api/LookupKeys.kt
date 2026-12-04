package io.github.pt9912.openiam.blf.api

/** Zweck eines Suchschlüssels (SPEC-346 Nr. 2 a)). */
enum class LookupPurpose { PRINCIPAL_LINK, SOURCE_CORRELATION, ACCOUNT_EXEMPTION }

/**
 * Driven Port der Suchschlüssel (SPEC-346 Nr. 2): Die Schlüssel haben 256 Bit und gehören je einem Mandanten. Ein
 * Aufruf für einen Schlüssel eines anderen Mandanten wirft; ist die Verwahrung nicht erreichbar, werfen
 * [readableKeyIds] und [mac], nie ein leerer Bestand als Erfolg.
 */
interface LookupKeyProvider {
    /** Der aktive Schlüssel des [purpose]; wirft, wenn keiner aktiv ist. */
    fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String

    /** Jeder Schlüssel des [purpose], den der Mandant lesen kann; der aktive gehört dazu. */
    fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String>

    /** HMAC-SHA-256 über [input] unter dem lesbaren Schlüssel [keyId]; wirft für einen nicht lesbaren. */
    fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray
}
