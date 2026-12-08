package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageSignature
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.ApprovalTuple
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.iam.access.AssignmentGate
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Base64

/**
 * Ersteller und Freigebender der Referenzanwendung (SPEC-041): je ein Ed25519-Schlüsselpaar, das diese Instanz beim
 * Anlegen erzeugt; der private Teil liegt allein im Speicher. [eintraege] enthält beide öffentlichen Schlüssel
 * mit ihren Principals für die Übergabe an den Betreiber-Port. [nachweis] unterschreibt
 * ein Paket für einen Mandanten der Installation [installationId] (SPEC-463 Nr. 6); gelesen wird es mit den
 * [deklarationen] der Befehle.
 *
 * Die Schlüssel leben so lange wie die Instanz; ihre Gültigkeit reicht von [GUELTIG_AB] bis [GUELTIG_BIS], damit eine
 * Komposition mit gestellter Uhr sie annimmt.
 */
class Freigabe(
    private val installationId: String = Basiskomposition.INSTALLATION_ID,
    private val deklarationen: ProcessDeclarations = AssignmentGate.DECLARATIONS,
) {
    private val ersteller = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
    private val freigebender = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()

    /** Beide Einträge, gleich für jeden Mandanten. */
    val eintraege: List<AllowlistEntry> = listOf(eintrag(ERSTELLER, ersteller), eintrag(FREIGEBER, freigebender))

    /** Historische Schlüsselliste für Belege aus der Referenzkomposition mit derselben Freigabe. */
    val allowlist: (TenantId) -> List<AllowlistEntry> = { eintraege }

    /** Nachweis für [paket] im Mandanten [tenantId]; [freigabe] falsch lässt die Unterschrift des Freigebenden weg. */
    fun nachweis(tenantId: TenantId, paket: ByteArray, freigabe: Boolean = true): PackageApproval {
        val read = PackageEnvelope.read(paket)
        if (!read.isModel) RulePackageReader.read(read, deklarationen)
        val scope = TransactionScope.Tenant(tenantId)
        val tuple = ApprovalTuple(installationId, scope, read.packageId, read.version, read.digest, POLICY)
        val signedAt = FORMAT.format(Instant.now())
        fun sign(role: ApprovalRole, keys: KeyPair, keyId: String) = PackageSignature(
            keyId, signedAt,
            Signature.getInstance("Ed25519").run {
                initSign(keys.private)
                update(tuple.bytes(role, signedAt))
                Base64.getEncoder().encodeToString(sign())
            },
        )
        return PackageApproval(
            installationId, scope, tuple.packageId, tuple.version, tuple.digest, POLICY,
            sign(ApprovalRole.AUTHOR, ersteller, ERSTELLER),
            if (freigabe) sign(ApprovalRole.APPROVER, freigebender, FREIGEBER) else null,
        )
    }

    private fun eintrag(keyId: String, keys: KeyPair) = AllowlistEntry(
        keyId, KeyAlgorithm.ED25519, Base64.getEncoder().encodeToString(keys.public.encoded), Actor(ISSUER, keyId),
        GUELTIG_AB, GUELTIG_BIS,
    )

    companion object {
        const val ERSTELLER = "ersteller"
        const val FREIGEBER = "freigeber"
        const val ISSUER = "https://idp.example"
        const val POLICY = "referenzanwendung-1"
        val GUELTIG_AB: Instant = Instant.parse("2020-01-01T00:00:00Z")
        val GUELTIG_BIS: Instant = Instant.parse("2100-01-01T00:00:00Z")

        /** `signedAt` nach SPEC-268: UTC mit Millisekunden und `Z`. */
        private val FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)
    }
}
