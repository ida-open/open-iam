package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageSignature
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.ApprovalTuple
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.security.GeneralSecurityException
import java.security.Signature
import java.time.Instant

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
    val allowlistVersion: Long? = null,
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
                ) + listVersion(it)
            },
        ),
    )

    private fun listVersion(signature: ReceivedSignature): Map<String, Long> =
        signature.allowlistVersion?.let { mapOf("allowlistVersion" to it) }.orEmpty()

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
                    if (item.containsKey("allowlistVersion")) {
                        (item["allowlistVersion"] as Long).also { require(it > 0) }
                    } else null,
                )
            }
            ReceivedApproval(root["installationId"] as String, scope, signatures)
        } catch (failure: RuntimeException) {
            throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Nachweis des Stands unlesbar")
        }
    }
}

/** Form der Kennung der Installation (SPEC-354). */
internal val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")

/**
 * Prüfung des Freigabenachweises (SPEC-041 c) bis e), SPEC-463 Nr. 6 und 7) gegen die eigene `INSTALLATION_ID` und die
 * übernommene Allowlist des Mandanten. Beim Laden wird jede Unterschrift über die Schlüsselhistorie geprüft.
 * Die explizite Altschlüsselquelle trägt unversionierte Belege. Jede Abweisung trägt den Code nach SPEC-041 e).
 *
 * Grenze: Prüfung desselben Principals, ohne dieselbe Person (SPEC-041 c) zweiter Satz).
 */
internal class PackageApprovals(
    private val installationId: String,
    private val legacyKeys: (TenantId) -> List<AllowlistEntry>,
    private val allowlist: TenantAllowlist? = null,
) {
    init {
        if (!INSTALLATION_ID.matches(installationId)) {
            throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "INSTALLATION_ID")
        }
    }

    fun requireReady() {
        allowlist?.requireReady()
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
        tx: Transaction,
        tenantId: TenantId,
        read: PackageEnvelope,
        approval: PackageApproval,
        known: ReceivedApproval?,
        now: Instant,
    ): ReceivedApproval {
        if (
            approval.packageId != read.packageId ||
            approval.version != read.version ||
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
        val source = current(tx, tenantId)
        val added = listOf(ApprovalRole.AUTHOR to approval.author, ApprovalRole.APPROVER to approval.approver)
            .mapNotNull { (role, signature) -> signature?.let { role to it } }
            .filter { (role, signature) -> held.none { it.matches(role, signature) } }
            .map { (role, signature) ->
                val entry = admitted(source.entries, signature.keyId, signature.signedAt, now)
                verify(entry, tuple.bytes(role, signature.signedAt), signature.signature)
                ReceivedSignature(
                    role, signature.keyId, approval.approvalPolicyVersion, signature.signedAt, signature.signature,
                    checkNotNull(entry.principal), now.toString(), source.version.takeIf { it > 0 },
                )
            }
        return ReceivedApproval(installationId, approval.scope, held + added)
    }

    /**
     * Vor der Aktivierung (SPEC-041 c) bis e)): je Rolle die zuletzt entgegengenommene Unterschrift, gültig zum
     * Zeitpunkt [now] und zu ihrem `signedAt`; verschiedene öffentliche Schlüssel, auch unter zwei `keyId`, und
     * verschiedene Principals, verglichen mit jeder festgehaltenen und der heutigen Zuordnung.
     */
    fun <T> ordered(tenantId: TenantId, work: () -> T): T =
        if (allowlist == null) work() else allowlist.ordered(TransactionScope.Tenant(tenantId), work)

    fun requireActivationReady(tenantId: TenantId) {
        if (allowlist?.canActivate(TransactionScope.Tenant(tenantId)) == false) {
            throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "Übernahme der Freigeberliste ausstehend")
        }
    }

    fun checkActivation(
        tx: Transaction,
        tenantId: TenantId,
        stand: RuleStand,
        received: ReceivedApproval,
        now: Instant,
    ): Set<Actor> {
        checkBinding(tenantId, received)
        val (author, approver) = ApprovalRole.entries.map { role ->
            received.signatures.lastOrNull { it.role == role }
                ?: throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "Unterschrift ${role.name} fehlt")
        }
        val current = current(tx, tenantId).entries
        val entries = listOf(author, approver).map { signature ->
            admitted(current, signature.keyId, signature.signedAt, now).also {
                verify(
                    it,
                    tuple(stand, received, signature).bytes(signature.role, signature.signedAt),
                    signature.signature,
                )
            }
        }
        val (authorKey, approverKey) = entries
        val authorValue = ApprovalKeys.value(ApprovalKeys.publicKey(authorKey))
        val approverValue = ApprovalKeys.value(ApprovalKeys.publicKey(approverKey))
        if (authorValue == approverValue) {
            throw BlfException(
                ErrorCode.RULE_PACKAGE_NOT_APPROVED,
                "derselbe Schlüssel für beide Rollen, auch unter zwei keyId",
            )
        }
        fun principals(role: ApprovalRole, entry: AllowlistEntry) =
            received.signatures.filter { it.role == role && it.keyId == entry.keyId }.map { it.principal }.toSet() +
                checkNotNull(entry.principal)
        val authors = principals(ApprovalRole.AUTHOR, authorKey)
        val approvers = principals(ApprovalRole.APPROVER, approverKey)
        if (authors.intersect(approvers).isNotEmpty()) {
            throw BlfException(ErrorCode.RULE_PACKAGE_NOT_APPROVED, "derselbe Principal für beide Rollen")
        }
        return authors + approvers
    }

    /**
     * Beim Laden (SPEC-041 d), SPEC-185 Anm. 2): Bindung und jede festgehaltene Unterschrift gegen die
     * Schlüsselhistorie. Je historischer Version gilt für diesen Aufruf die zuerst gelesene Liste.
     */
    fun checkLoad(
        tx: Transaction, tenantId: TenantId, stand: RuleStand, received: ReceivedApproval, requireApprover: Boolean,
    ) {
        checkBinding(tenantId, received)
        if (received.signatures.none { it.role == ApprovalRole.AUTHOR } ||
            (requireApprover && received.signatures.none { it.role == ApprovalRole.APPROVER })
        ) {
            throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "${stand.packageId}: Unterschrift fehlt")
        }
        val histories = mutableMapOf<Long, List<AllowlistEntry>>()
        received.signatures.forEach { signature ->
            val bytes = tuple(stand, received, signature).bytes(signature.role, signature.signedAt)
            val version = signature.allowlistVersion
            val entries = keys {
                if (version == null) legacyKeys(tenantId) else histories.getOrPut(version) {
                    allowlist?.historical(tx, TransactionScope.Tenant(tenantId), version)?.entries.orEmpty()
                }
            }
            checkHistoricalSignature(signature, bytes, entries)
        }
    }

    private fun checkHistoricalSignature(
        signature: ReceivedSignature,
        bytes: ByteArray,
        entries: List<AllowlistEntry>,
    ) {
        val candidates = if (allowlist == null) {
            listOfNotNull(entries.singleOrNull { it.keyId == signature.keyId })
        } else {
            entries.filter { it.keyId == signature.keyId && it.principal == signature.principal }
        }
        if (candidates.none { verified(it, bytes, signature.signature) }) {
            throw LoadCheckFailed(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Schlüssel oder Signatur unbestätigt")
        }
    }

    private fun current(tx: Transaction, tenantId: TenantId): AdoptedAllowlist =
        keys { allowlist?.current(tx, TransactionScope.Tenant(tenantId)) ?: AdoptedAllowlist(0, legacyKeys(tenantId)) }

    /**
     * Lesen der Schlüssel aus Allowlist oder Anwendung. Eine Abweisung beim Laden, die es wirft, nennt einen Stand, den
     * diese Prüfung nicht geladen hat: sie erreicht den Aufrufer als `BlfException` mit ihrem Code ohne Stand
     * (SPEC-041 i)). Dasselbe gilt für [ContentNotLoadable].
     */
    private fun <T> keys(read: () -> T): T = try {
        read()
    } catch (failure: RejectedRulePackageLoad) {
        throw BlfException(failure.code, failure.message ?: failure.code.name)
    } catch (failure: ContentNotLoadable) {
        throw BlfException(failure.code, failure.message ?: failure.code.name)
    } catch (failure: RejectedModelLoad) {
        throw BlfException(failure.code, failure.message ?: failure.code.name)
    }

    private fun checkBinding(tenantId: TenantId, received: ReceivedApproval) {
        if (received.installationId != installationId || received.scope != TransactionScope.Tenant(tenantId)) {
            throw LoadCheckFailed(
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
    private fun admitted(entries: List<AllowlistEntry>, keyId: String, signedAt: String, now: Instant): AllowlistEntry {
        val entry = entries.singleOrNull { it.keyId == keyId }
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
        if (!verified(entry, bytes, signature)) {
            throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "Unterschrift ungültig")
        }
    }

    private fun verified(entry: AllowlistEntry, bytes: ByteArray, signature: String): Boolean = try {
        val key = ApprovalKeys.publicKey(entry)
        Signature.getInstance(if (entry.algorithm == KeyAlgorithm.ED25519) "Ed25519" else "SHA256withECDSA").run {
            initVerify(key)
            update(bytes)
            verify(ApprovalKeys.decode(signature))
        }
    } catch (_: GeneralSecurityException) {
        false
    } catch (_: IllegalArgumentException) {
        false
    }

    private fun isSignedAt(text: String): Boolean = SIGNED_AT.matches(text) &&
        runCatching { Instant.parse(text) }.isSuccess

    private companion object {
        val VERSION = Regex("[A-Za-z0-9._-]{1,64}")
        val SIGNED_AT = Regex("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z")
    }
}
