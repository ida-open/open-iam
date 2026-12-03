package io.github.pt9912.openiam.blf.api

import java.time.Instant

/** Ergebnis einer Übergabe: der entgegengenommene Stand mit seiner `sequence` (SPEC-041 g) (1)). */
data class SubmitResult(val stand: RuleStand)

/**
 * Unterschrift einer Rolle (SPEC-041): `signedAt` in der Form nach SPEC-268. [signature] ist Base64 mit Auffüllzeichen
 * nach RFC 4648 Abschnitt 4 (Standard-Alphabet, ohne Zeilenumbrüche), kanonisch: der Wert gleicht dem erneut kodierten
 * dekodierten Wert (SPEC-463 Nr. 6 c)). Die Prüfung behandelt eine andere Form, die ein Dekoder annimmt, als ungültige
 * Unterschrift.
 */
data class PackageSignature(val keyId: String, val signedAt: String, val signature: String)

/**
 * Freigabenachweis eines Stands (SPEC-041). [scope] nennt den Mandanten bzw. die Installation, für die unterschrieben
 * ist; [author] und [approver] fehlen, wo die Übergabe sie nicht mitgibt (SPEC-463 Nr. 7). Ein Principal steht nicht
 * darin, ihn nennt die Allowlist zum `keyId`.
 */
data class PackageApproval(
    val installationId: String,
    val scope: TransactionScope,
    val packageId: String,
    val version: String,
    val digest: String,
    val approvalPolicyVersion: String,
    val author: PackageSignature?,
    val approver: PackageSignature?,
)

/** Verfahren eines Freigeber-Schlüssels (SPEC-185 Anm. 2, SPEC-463 Nr. 6 c)). */
enum class KeyAlgorithm { ED25519, ECDSA_P256 }

/**
 * Eintrag der Allowlist der Freigeber-Schlüssel (SPEC-336 Nr. 1): [publicKey] ist DER `SubjectPublicKeyInfo` in Base64
 * mit Auffüllzeichen nach RFC 4648 Abschnitt 4 (Standard-Alphabet, ohne Zeilenumbrüche), kanonisch: der Wert gleicht
 * dem erneut kodierten dekodierten Wert (SPEC-336 Nr. 1, SPEC-463 Nr. 6 c)). Die Prüfung einer Unterschrift behandelt
 * einen anders kodierten Schlüssel als ungültige Unterschrift. Ein Eintrag ohne [principal] trägt keine Unterschrift
 * (SPEC-041 c)).
 */
data class AllowlistEntry(
    val keyId: String,
    val algorithm: KeyAlgorithm,
    val publicKey: String,
    val principal: Actor?,
    val validFrom: Instant,
    val validUntil: Instant,
    val revokedAt: Instant? = null,
)

/**
 * Driving Port der Regelpakete eines Mandanten (SPEC-041 g), Umsetzung `blf-catalog`). `submit` nimmt die Bytes der
 * Paketdatei (SPEC-463 Nr. 1) mit ihrem Freigabenachweis; `activate` macht einen entgegengenommenen Stand zum aktiven.
 * Eine Abweisung wirft [BlfException].
 *
 * Grenze: ohne Pakete der Installation.
 */
interface RuleCatalogPort {
    fun submit(context: SecurityContext, packageFile: ByteArray, approval: PackageApproval): SubmitResult

    fun activate(context: SecurityContext, packageId: String, version: String, digest: String): RuleStand
}
