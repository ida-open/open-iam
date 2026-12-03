package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageSignature
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.ApprovalTuple
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.ReadPackage
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.time.Instant
import java.util.Base64

/**
 * Unterschrift, wie die Entgegennahme sie festhält (SPEC-041 g) (2)): mit dem Principal ihres Schlüssels zu dem
 * Zeitpunkt.
 */
internal data class ReceivedSignature(
    val role: ApprovalRole,
    val keyId: String,
    val approvalPolicyVersion: String,
    val signedAt: String,
    val signature: String,
    val principal: Actor,
    val receivedAt: String,
) {
    /** Dieselbe Unterschrift derselben Rolle ist schon festgehalten. */
    fun matches(role: ApprovalRole, other: PackageSignature): Boolean =
        this.role == role && keyId == other.keyId && signedAt == other.signedAt && signature == other.signature
}

/** Festgehaltener Nachweis eines Stands: Bindung und jede entgegengenommene Unterschrift, keine ersetzt. */
internal data class ReceivedApproval(
    val installationId: String,
    val scope: TransactionScope,
    val signatures: List<ReceivedSignature>,
) {
    fun json(): String = CanonicalJson.write(
        mapOf(
            "installationId" to installationId,
            "tenantId" to (scope as? TransactionScope.Tenant)?.tenantId?.value,
            "signatures" to signatures.map {
                mapOf(
                    "role" to it.role.name, "keyId" to it.keyId, "approvalPolicyVersion" to it.approvalPolicyVersion,
                    "signedAt" to it.signedAt, "signature" to it.signature, "issuer" to it.principal.issuer,
                    "principalId" to it.principal.principalId, "receivedAt" to it.receivedAt,
                )
            },
        ),
    )

    companion object {
        /** Liest [json]; eine andere Form ist `RULE_PACKAGE_INTEGRITY_FAILED`. */
        fun parse(text: String): ReceivedApproval = try {
            val root = JsonReader.read(text) as Map<*, *>
            val scope = (root["tenantId"] as String?)?.let { TransactionScope.Tenant(TenantId(it)) }
                ?: TransactionScope.Installation
            val signatures = (root["signatures"] as List<*>).map {
                val item = it as Map<*, *>
                fun field(name: String) = item[name] as String
                ReceivedSignature(
                    ApprovalRole.valueOf(field("role")), field("keyId"), field("approvalPolicyVersion"),
                    field("signedAt"),
                    field("signature"), Actor(field("issuer"), field("principalId")), field("receivedAt"),
                )
            }
            ReceivedApproval(root["installationId"] as String, scope, signatures)
        } catch (failure: RuntimeException) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Nachweis des Stands unlesbar")
        }
    }
}

/**
 * Prüfung des Freigabenachweises (SPEC-041 c) bis e), SPEC-463 Nr. 6 und 7) gegen die eigene `INSTALLATION_ID` und die
 * Allowlist des Mandanten, die die Komposition übergibt; sie ist zugleich die Schlüsselhistorie beim Laden. Jede
 * Abweisung ist eine [BlfException] mit dem Code nach SPEC-041 e).
 *
 * Grenze: ohne dieselbe Person (SPEC-041 c) zweiter Satz) und ohne Übernahme der Allowlist (SPEC-336).
 */
internal class PackageApprovals(
    private val installationId: String,
    private val allowlist: (TenantId) -> List<AllowlistEntry>,
) {
    init {
        require(INSTALLATION_ID.matches(installationId)) {
            "INSTALLATION_CONFIGURATION_INVALID: INSTALLATION_ID nach SPEC-354"
        }
    }

    /**
     * Form des Nachweises nach der Berechtigung, vor jedem Inhalt: `approvalPolicyVersion` und `signedAt` (SPEC-463 Nr.
     * 6 b)).
     */
    fun checkForm(approval: PackageApproval) {
        val signedAt = listOfNotNull(approval.author, approval.approver).map { it.signedAt }
        if (!VERSION.matches(approval.approvalPolicyVersion) || !signedAt.all(::isSignedAt)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Nachweis hat nicht die Form nach SPEC-463 Nr. 6 b)")
        }
    }

    /**
     * Entgegennahme (SPEC-041 d), g) (1) und (2)): Nachweis gleich der Datei, Bindung an diese Installation und den
     * Mandanten, ein neuer Stand nur mit Unterschrift des Erstellers; jede neue Unterschrift gilt zum Zeitpunkt [now].
     * Liefert den Nachweis mit den bisher festgehaltenen und den neuen Unterschriften.
     */
    fun receive(
        tenantId: TenantId,
        read: ReadPackage,
        approval: PackageApproval,
        known: ReceivedApproval?,
        now: Instant,
    ): ReceivedApproval {
        if (
            approval.packageId != read.content.packageId ||
            approval.version != read.content.version ||
            approval.digest != read.digest
        ) {
            throw BlfException(
                ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                "Nachweis nennt einen anderen Stand als die Datei",
            )
        }
        if (approval.installationId != installationId || approval.scope != TransactionScope.Tenant(tenantId)) {
            throw BlfException(
                ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH,
                "Nachweis für eine andere Installation oder einen anderen Mandanten",
            )
        }
        if (known == null && approval.author == null)
            throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "Unterschrift des Erstellers fehlt")
        val held = known?.signatures.orEmpty()
        val tuple = ApprovalTuple(
            installationId,
            approval.scope,
            approval.packageId,
            approval.version,
            approval.digest,
            approval.approvalPolicyVersion,
        )
        val added = listOf(ApprovalRole.AUTHOR to approval.author, ApprovalRole.APPROVER to approval.approver)
            .mapNotNull { (role, signature) -> signature?.let { role to it } }
            .filter { (role, signature) -> held.none { it.matches(role, signature) } }
            .map { (role, signature) ->
                val entry = admitted(tenantId, signature.keyId, signature.signedAt, now)
                verify(entry, tuple.bytes(role, signature.signedAt), signature.signature)
                ReceivedSignature(
                    role, signature.keyId, approval.approvalPolicyVersion, signature.signedAt, signature.signature,
                    checkNotNull(entry.principal), now.toString(),
                )
            }
        return ReceivedApproval(installationId, approval.scope, held + added)
    }

    /**
     * Vor der Aktivierung (SPEC-041 c) bis e)): je Rolle die zuletzt entgegengenommene Unterschrift, gültig zum
     * Zeitpunkt [now] und zu ihrem `signedAt`; verschiedene öffentliche Schlüssel, auch unter zwei `keyId`, und
     * verschiedene Principals, verglichen mit jeder festgehaltenen und der heutigen Zuordnung.
     */
    fun checkActivation(tenantId: TenantId, stand: RuleStand, received: ReceivedApproval, now: Instant) {
        checkBinding(tenantId, received)
        val (author, approver) = ApprovalRole.entries.map { role ->
            received.signatures.lastOrNull { it.role == role }
                ?: throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "Unterschrift ${role.name} fehlt")
        }
        val entries = listOf(author, approver).map { signature ->
            admitted(tenantId, signature.keyId, signature.signedAt, now).also {
                verify(
                    it,
                    tuple(stand, received, signature).bytes(signature.role, signature.signedAt),
                    signature.signature,
                )
            }
        }
        val (authorKey, approverKey) = entries
        if (keyValue(authorKey) == keyValue(approverKey)) {
            throw BlfException(
                ErrorCode.RULE_PACKAGE_NOT_APPROVED,
                "derselbe Schlüssel für beide Rollen, auch unter zwei keyId",
            )
        }
        fun principals(role: ApprovalRole, entry: AllowlistEntry) =
            received.signatures.filter { it.role == role && it.keyId == entry.keyId }.map { it.principal }.toSet() +
                checkNotNull(entry.principal)
        if (
            principals(ApprovalRole.AUTHOR, authorKey).intersect(
                principals(ApprovalRole.APPROVER, approverKey),
            ).isNotEmpty()
        ) {
            throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "derselbe Principal für beide Rollen")
        }
    }

    /**
     * Beim Laden (SPEC-041 d), SPEC-185 Anm. 2): Bindung und jede festgehaltene Unterschrift gegen die
     * Schlüsselhistorie.
     */
    fun checkLoad(tenantId: TenantId, stand: RuleStand, received: ReceivedApproval) {
        checkBinding(tenantId, received)
        if (ApprovalRole.entries.any { role -> received.signatures.none { it.role == role } }) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Unterschrift fehlt")
        }
        received.signatures.forEach { signature ->
            val entry = allowlist(tenantId).singleOrNull { it.keyId == signature.keyId }
                ?: throw BlfException(
                    ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                    "${stand.packageId}: Schlüssel unbekannt",
                )
            verify(
                entry,
                tuple(stand, received, signature).bytes(signature.role, signature.signedAt),
                signature.signature,
            )
        }
    }

    private fun checkBinding(tenantId: TenantId, received: ReceivedApproval) {
        if (received.installationId != installationId || received.scope != TransactionScope.Tenant(tenantId)) {
            throw BlfException(
                ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH,
                "Stand einer anderen Installation oder eines anderen Mandanten",
            )
        }
    }

    private fun tuple(stand: RuleStand, received: ReceivedApproval, signature: ReceivedSignature) =
        ApprovalTuple(
            received.installationId,
            received.scope,
            stand.packageId,
            stand.version,
            stand.digest,
            signature.approvalPolicyVersion,
        )

    /**
     * Zugelassener Schlüssel (SPEC-041 c) und e), SPEC-185 Anm. 2): genau ein Eintrag zum `keyId`, nicht widerrufen,
     * [now] und `signedAt` in `validFrom` bis `validUntil`, mit Principal.
     */
    private fun admitted(tenantId: TenantId, keyId: String, signedAt: String, now: Instant): AllowlistEntry {
        val entry = allowlist(tenantId).singleOrNull { it.keyId == keyId }
            ?: throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Schlüssel nicht in der Allowlist")
        val signed = Instant.parse(signedAt)
        val revoked = entry.revokedAt?.let { it <= now } ?: false
        if (revoked || listOf(now, signed).any { it < entry.validFrom || it > entry.validUntil }) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Schlüssel abgelaufen oder widerrufen")
        }
        if (entry.principal == null) throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "Schlüssel ohne Principal")
        return entry
    }

    /**
     * Unterschrift nach SPEC-463 Nr. 6 c); ein unlesbarer oder nicht kanonisch kodierter Schlüssel oder Wert gilt als
     * ungültige Unterschrift.
     */
    private fun verify(entry: AllowlistEntry, bytes: ByteArray, signature: String) {
        val valid = try {
            val key = publicKey(entry)
            Signature.getInstance(if (entry.algorithm == KeyAlgorithm.ED25519) "Ed25519" else "SHA256withECDSA").run {
                initVerify(key)
                update(bytes)
                verify(decode(signature))
            }
        } catch (failure: GeneralSecurityException) {
            false
        } catch (failure: IllegalArgumentException) {
            false
        }
        if (!valid) throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Unterschrift ungültig")
    }

    private fun publicKey(entry: AllowlistEntry): PublicKey {
        val spec = X509EncodedKeySpec(decode(entry.publicKey))
        return when (entry.algorithm) {
            KeyAlgorithm.ED25519 -> KeyFactory.getInstance("Ed25519").generatePublic(spec)
            KeyAlgorithm.ECDSA_P256 -> (KeyFactory.getInstance("EC").generatePublic(spec) as ECPublicKey).also {
                if (it.params.curve != P256.curve || it.params.order != P256.order)
                    throw GeneralSecurityException("keine Kurve P-256")
            }
        }
    }

    /** Der Schlüssel als Wert (Punkt der Kurve), unabhängig von der Kodierung, in der die Allowlist ihn führt. */
    private fun keyValue(entry: AllowlistEntry): Any = when (val key = publicKey(entry)) {
        is EdECPublicKey -> key.point.let { it.isXOdd to it.y }
        is ECPublicKey -> key.w
        else -> throw GeneralSecurityException("Schlüsselart nicht zugelassen")
    }

    /**
     * Base64 in kanonischer Form (SPEC-463 Nr. 6 c)): mit Auffüllzeichen, und die Kodierung der Bytes ergibt den Wert;
     * sonst `IllegalArgumentException`.
     */
    private fun decode(base64: String): ByteArray {
        val bytes = Base64.getDecoder().decode(base64)
        require(Base64.getEncoder().encodeToString(bytes) == base64) { "Base64 nicht in kanonischer Form" }
        return bytes
    }

    private fun isSignedAt(text: String): Boolean = SIGNED_AT.matches(text) &&
        runCatching { Instant.parse(text) }.isSuccess

    private companion object {
        val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")
        val VERSION = Regex("[A-Za-z0-9._-]{1,64}")
        val SIGNED_AT = Regex("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z")
        val P256: ECParameterSpec = AlgorithmParameters.getInstance("EC")
            .apply { init(ECGenParameterSpec("secp256r1")) }
            .getParameterSpec(ECParameterSpec::class.java)
    }
}
