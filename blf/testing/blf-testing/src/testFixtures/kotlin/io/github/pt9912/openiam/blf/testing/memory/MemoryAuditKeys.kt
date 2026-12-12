package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditKeyCustody
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PublicKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.time.Instant

/** `AuditKeyProvider` im Speicher mit der Schlüsselverwaltung dahinter (SPEC-458). */
class MemoryAuditKeys(private val defect: AuditDefect?) : AuditKeyProvider, AuditKeyCustody {
    private class Slot(var key: AuditSigningKey, val pair: KeyPair)

    private val slots = LinkedHashMap<Pair<TransactionScope, String>, Slot>()
    private val sharedPairs = HashMap<Pair<String, AuditKeyAlgorithm>, KeyPair>()
    private var reachable = true

    @Synchronized
    override fun introduce(
        scope: TransactionScope,
        keyId: String,
        algorithm: AuditKeyAlgorithm,
        validFrom: Instant,
        validUntil: Instant?,
    ) {
        val pair = if (defect == AuditDefect.KEY_INSTALLATION_WRONG_CURVE && keyId == "inst-ec") {
            generate(algorithm, "secp384r1")
        } else if (defect == AuditDefect.KEY_SHARED_ACROSS_SCOPES) {
            sharedPairs.getOrPut(keyId to algorithm) { generate(algorithm) }
        } else {
            generate(algorithm)
        }
        val tenantId = (scope as? TransactionScope.Tenant)?.tenantId
        slots[scope to keyId] =
            Slot(AuditSigningKey(tenantId, keyId, algorithm, pair.public, validFrom, validUntil), pair)
    }

    private fun generate(algorithm: AuditKeyAlgorithm, curve: String = "secp256r1"): KeyPair = when (algorithm) {
        AuditKeyAlgorithm.ED25519 -> KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
        AuditKeyAlgorithm.ECDSA_P256 ->
            KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec(curve)) }.generateKeyPair()
    }

    @Synchronized
    override fun revoke(scope: TransactionScope, keyId: String, at: Instant) {
        val slot = slots.getValue(scope to keyId)
        slot.key = slot.key.copy(revokedAt = at)
    }

    @Synchronized
    override fun compromise(scope: TransactionScope, keyId: String, from: Instant) {
        val slot = slots.getValue(scope to keyId)
        slot.key = slot.key.copy(compromisedFrom = from)
    }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    private fun shown(scope: TransactionScope, key: AuditSigningKey): AuditSigningKey {
        var shown = key
        if (defect == AuditDefect.KEYS_DROP_STATE_TIMES) shown = shown.copy(revokedAt = null, compromisedFrom = null)
        if (defect == AuditDefect.KEYS_SWAP_REVOKED_COMPROMISED) {
            shown = shown.copy(revokedAt = key.compromisedFrom, compromisedFrom = key.revokedAt)
        }
        if (defect == AuditDefect.KEYS_DROP_VALID_UNTIL) shown = shown.copy(validUntil = null)
        if (defect == AuditDefect.KEYS_DROP_VALID_FROM) shown = shown.copy(validFrom = Instant.EPOCH)
        if (defect == AuditDefect.KEYS_TENANT_ID_MISSING) shown = shown.copy(tenantId = null)
        if (defect == AuditDefect.KEYS_INSTALLATION_TENANT_ID_SET && scope == TransactionScope.Installation) {
            shown = shown.copy(tenantId = TenantId("someone"))
        }
        if (defect == AuditDefect.KEYS_WRONG_ALGORITHM) {
            val other = if (key.algorithm == AuditKeyAlgorithm.ED25519) {
                AuditKeyAlgorithm.ECDSA_P256
            } else {
                AuditKeyAlgorithm.ED25519
            }
            shown = shown.copy(algorithm = other)
        }
        if (defect == AuditDefect.KEY_INSTALLATION_INVALID_SPKI && key.keyId == "inst-ec") {
            shown = shown.copy(publicKey = object : PublicKey by shown.publicKey {
                override fun getEncoded(): ByteArray = byteArrayOf(1, 2, 3)
            })
        }
        return shown
    }

    private fun failWithError(scope: TransactionScope, tenant: AuditDefect, installation: AuditDefect) {
        val expected = if (scope == TransactionScope.Installation) installation else tenant
        if (!reachable && defect == expected) throw AssertionError("Schlüsselverwaltung nicht erreichbar")
    }

    @Synchronized
    override fun keys(scope: TransactionScope): List<AuditSigningKey> {
        failWithError(
            scope,
            AuditDefect.TENANT_KEYS_ERROR_ON_UNREACHABLE,
            AuditDefect.INSTALLATION_KEYS_ERROR_ON_UNREACHABLE,
        )
        if (!reachable && defect == AuditDefect.KEYS_EMPTY_ON_UNREACHABLE) return emptyList()
        check(reachable) { "Schlüsselverwaltung nicht erreichbar" }
        check(defect != AuditDefect.KEYS_THROW_WITHOUT_KEYS || slots.keys.any { it.first == scope }) {
            "kein Schlüssel angelegt"
        }
        return slots.filter { defect == AuditDefect.KEYS_IGNORE_SCOPE || it.key.first == scope }
            .map { shown(it.key.first, it.value.key) }
            .filter {
                defect != AuditDefect.KEYS_DROP_INACTIVE ||
                    (it.validUntil == null && it.revokedAt == null && it.compromisedFrom == null)
            }
    }

    @Synchronized
    override fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray {
        failWithError(
            scope,
            AuditDefect.TENANT_SIGN_ERROR_ON_UNREACHABLE,
            AuditDefect.INSTALLATION_SIGN_ERROR_ON_UNREACHABLE,
        )
        if (!reachable && defect == AuditDefect.SIGN_SILENT_ON_UNREACHABLE) return ByteArray(0)
        check(reachable) { "Schlüsselverwaltung nicht erreichbar" }
        val slot = if (defect == AuditDefect.SIGN_IGNORES_SCOPE) {
            slots.entries.firstOrNull { it.key.second == keyId }?.value
        } else {
            slots[scope to keyId]
        }
        if (slot == null) return missingKey(keyId)
        require(data.isNotEmpty() || defect != AuditDefect.SIGN_EMPTY_DATA) { "leere Daten" }
        val scheme = when {
            slot.key.algorithm == AuditKeyAlgorithm.ED25519 -> "Ed25519"
            defect == AuditDefect.SIGN_INSTALLATION_ECDSA_RAW && scope == TransactionScope.Installation ->
                "SHA256withECDSAinP1363Format"
            else -> "SHA256withECDSA"
        }
        val signed = if (defect == AuditDefect.SIGN_OTHER_DATA) data + byteArrayOf(1) else data
        return Signature.getInstance(scheme).run {
            initSign(signer(scope, slot))
            update(signed)
            sign()
        }
    }

    private fun missingKey(keyId: String): ByteArray {
        if (defect == AuditDefect.SIGN_UNKNOWN_KEY_EMPTY) return ByteArray(0)
        if (defect == AuditDefect.SIGN_UNKNOWN_KEY_ERROR) throw Error("Abweisung fehlt")
        if (defect == AuditDefect.SIGN_DISTINGUISHES_FOREIGN && slots.keys.any { it.second == keyId }) {
            throw NoSuchElementException("Schlüssel gehört einem anderen Geltungsraum")
        }
        throw NoSuchElementException("unbekannter Schlüssel")
    }

    private fun signer(scope: TransactionScope, slot: Slot) =
        if (defect == AuditDefect.SIGN_INSTALLATION_ECDSA_FOREIGN &&
            scope == TransactionScope.Installation && slot.key.algorithm == AuditKeyAlgorithm.ECDSA_P256
        ) {
            generate(AuditKeyAlgorithm.ECDSA_P256).private
        } else {
            slot.pair.private
        }
}
