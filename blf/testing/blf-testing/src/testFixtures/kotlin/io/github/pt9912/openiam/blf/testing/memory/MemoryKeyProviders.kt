package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.LookupKeyCustody
import io.github.pt9912.openiam.blf.testing.PseudonymKeyCustody
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val IV_BYTES = 12
private const val TAG_BITS = 128
private const val MINIMUM_PSEUDONYM_KEY_BITS = 128

private fun secretOf(vararg parts: String): ByteArray =
    MessageDigest.getInstance("SHA-256").digest(parts.joinToString("|").toByteArray(Charsets.UTF_8))

private fun hmac(secret: ByteArray, input: ByteArray): ByteArray =
    Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(secret, "HmacSHA256")) }.doFinal(input)

/** `PseudonymKeyProvider` im Speicher mit der Verwahrung dahinter; die Vernichtung bestätigt der Betreiber. */
class MemoryPseudonymKeys(
    private val defect: PseudonymDefect?,
    override val confirmationRequired: Boolean = true,
) : PseudonymKeyProvider, PseudonymKeyCustody {
    private class Slot(var state: PseudonymKeyState, val secret: ByteArray)

    private val slots = LinkedHashMap<Pair<String, String>, Slot>()
    private val confirmed = HashSet<String>()
    private val random = SecureRandom()
    private var reachable = true
    private var destructionClock = 0L

    @Synchronized
    override fun introduce(tenantId: TenantId, keyId: String, purpose: KeyPurpose, bits: Int, validFrom: Instant) {
        val owner = if (defect == PseudonymDefect.KEY_SHARED_ACROSS_TENANTS) "" else tenantId.value
        slots[tenantId.value to keyId] =
            Slot(PseudonymKeyState(keyId, purpose, bits, validFrom), secretOf(owner, keyId))
    }

    private fun change(tenantId: TenantId, keyId: String, update: (PseudonymKeyState) -> PseudonymKeyState) {
        val slot = slots.getValue(tenantId.value to keyId)
        slot.state = update(slot.state)
    }

    @Synchronized
    override fun retire(tenantId: TenantId, keyId: String, at: Instant) = change(tenantId, keyId) {
        it.copy(retiredAt = at)
    }

    @Synchronized
    override fun revoke(tenantId: TenantId, keyId: String, at: Instant) = change(tenantId, keyId) {
        it.copy(revokedAt = at)
    }

    @Synchronized
    override fun compromise(tenantId: TenantId, keyId: String, from: Instant) =
        change(tenantId, keyId) { it.copy(compromisedFrom = from) }

    @Synchronized
    override fun confirmDestruction(tenantId: TenantId) {
        confirmed += tenantId.value
    }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    private fun requireReachable() {
        if (!reachable) throw IllegalStateException("Verwahrung nicht erreichbar")
    }

    private fun shown(state: PseudonymKeyState) =
        if (defect == PseudonymDefect.KEYS_DROP_STATE_TIMES) {
            state.copy(retiredAt = null, revokedAt = null, compromisedFrom = null)
        } else {
            state
        }

    private fun slotOf(tenantId: TenantId, keyId: String, ignoreTenant: Boolean): Slot? =
        slots[tenantId.value to keyId]
            ?: if (ignoreTenant) slots.entries.firstOrNull { it.key.second == keyId }?.value else null

    @Synchronized
    override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
        if (!reachable && defect == PseudonymDefect.KEYS_ERROR_ON_UNREACHABLE) {
            throw AssertionError("keys bei ausgefallener Verwahrung")
        }
        if (!reachable && defect == PseudonymDefect.KEYS_EMPTY_ON_UNREACHABLE) return emptyList()
        requireReachable()
        val own = slots.filterKeys { defect == PseudonymDefect.KEYS_IGNORE_TENANT || it.first == tenantId.value }
        return own.values.map { shown(it.state) }
            .filter { defect != PseudonymDefect.KEYS_DROP_DESTROYED || it.destroyedAt == null }
    }

    @Synchronized
    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String {
        requireReachable()
        val ignoresRevocation = defect == PseudonymDefect.ACTIVE_KEY_IGNORES_REVOCATION
        val active = slots.filterKeys { it.first == tenantId.value }.values.map { it.state }
            .filter { it.purpose == purpose }
            .filter { it.bits >= MINIMUM_PSEUDONYM_KEY_BITS || defect == PseudonymDefect.ACTIVE_KEY_IGNORES_SIZE }
            .filter { ignoresRevocation || (it.revokedAt == null && it.compromisedFrom == null) }
            .filter { it.retiredAt == null || defect == PseudonymDefect.ACTIVE_KEY_IGNORES_RETIREMENT }
            .filter { it.destroyedAt == null || defect == PseudonymDefect.ACTIVE_KEY_IGNORES_DESTRUCTION }
            .maxByOrNull { it.validFrom }?.keyId
        if (active == null && defect == PseudonymDefect.ACTIVE_KEY_EMPTY_WHEN_NONE) return ""
        return active ?: throw IllegalStateException("kein aktiver Schlüssel")
    }

    @Synchronized
    override fun keyState(tenantId: TenantId, keyId: String): PseudonymKeyState {
        requireReachable()
        val ignoreTenant = defect == PseudonymDefect.KEY_STATE_IGNORES_TENANT
        val slot = slotOf(tenantId, keyId, ignoreTenant)
        if (slot == null && defect == PseudonymDefect.KEY_STATE_UNKNOWN_EMPTY) {
            return PseudonymKeyState("", KeyPurpose.MAC, 0, Instant.EPOCH)
        }
        val found = slot ?: throw NoSuchElementException("unbekannter Schlüssel")
        if (found.state.destroyedAt != null && defect == PseudonymDefect.KEY_STATE_DESTROYED_THROWS) {
            throw IllegalStateException("Schlüssel vernichtet")
        }
        return shown(found.state)
    }

    private fun usable(tenantId: TenantId, keyId: String): ByteArray {
        requireReachable()
        val ignoreTenant = defect == PseudonymDefect.KEY_OPS_IGNORE_TENANT
        val slot = slotOf(tenantId, keyId, ignoreTenant)
        val found = slot ?: throw NoSuchElementException("unbekannter Schlüssel")
        if (found.state.destroyedAt != null && defect != PseudonymDefect.DESTROY_KEEPS_KEYS_USABLE) {
            throw IllegalStateException("Schlüssel vernichtet")
        }
        if (found.state.retiredAt != null && defect == PseudonymDefect.RETIRED_KEY_BECOMES_UNREADABLE) {
            throw NoSuchElementException("Schlüssel nicht lesbar")
        }
        return found.secret
    }

    @Synchronized
    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray =
        hmac(usable(tenantId, keyId), input)

    @Synchronized
    override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray {
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(usable(tenantId, keyId), "AES"), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(aad)
        return iv + cipher.doFinal(plaintext)
    }

    @Synchronized
    override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(TAG_BITS, sealed.copyOfRange(0, IV_BYTES))
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(usable(tenantId, keyId), "AES"), spec)
        cipher.updateAAD(aad)
        return cipher.doFinal(sealed, IV_BYTES, sealed.size - IV_BYTES)
    }

    override fun randomBytes(n: Int): ByteArray = ByteArray(n).also(random::nextBytes)

    @Synchronized
    override fun destroyKeys(tenantId: TenantId): KeyDestruction {
        val awaiting = confirmationRequired && tenantId.value !in confirmed
        val ignoresConfirmation = defect == PseudonymDefect.DESTROY_IGNORES_CONFIRMATION
        if (awaiting && !ignoresConfirmation) {
            if (defect == PseudonymDefect.DESTROY_PENDING_DESTROYS) destroy(tenantId)
            return KeyDestruction.PENDING
        }
        destroy(tenantId)
        return KeyDestruction.DESTROYED
    }

    private fun destroy(tenantId: TenantId) {
        val reaching = defect == PseudonymDefect.DESTROY_REACHES_OTHER_TENANT
        val renew = defect == PseudonymDefect.DESTROY_NOT_IDEMPOTENT
        slots.filterKeys { reaching || it.first == tenantId.value }.values.forEach { slot ->
            if (slot.state.destroyedAt == null || renew) {
                slot.state = slot.state.copy(destroyedAt = Instant.EPOCH.plusSeconds(destructionClock++))
            }
        }
    }
}

/** `LookupKeyProvider` im Speicher mit der Verwahrung dahinter. */
class MemoryLookupKeys(private val defect: PseudonymDefect?) : LookupKeyProvider, LookupKeyCustody {
    private val keyIds = LinkedHashMap<Pair<String, LookupPurpose>, MutableList<String>>()
    private var reachable = true
    private var calls = 0L

    @Synchronized
    override fun activate(tenantId: TenantId, purpose: LookupPurpose, keyId: String) {
        val list = keyIds.getOrPut(tenantId.value to purpose) { ArrayList() }
        if (defect == PseudonymDefect.LOOKUP_ROTATION_DROPS_FORMER) list.clear()
        list.remove(keyId)
        list += keyId
    }

    @Synchronized
    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    private fun requireReachable() {
        if (!reachable) throw IllegalStateException("Verwahrung nicht erreichbar")
    }

    private fun visible(tenantId: TenantId, purpose: LookupPurpose): List<String> =
        if (defect == PseudonymDefect.LOOKUP_IGNORES_TENANT) {
            keyIds.filterKeys { it.second == purpose }.values.flatten().distinct()
        } else {
            keyIds[tenantId.value to purpose].orEmpty()
        }

    @Synchronized
    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String {
        requireReachable()
        return keyIds[tenantId.value to purpose]?.lastOrNull() ?: throw IllegalStateException("kein aktiver Schlüssel")
    }

    @Synchronized
    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> {
        if (!reachable && defect == PseudonymDefect.LOOKUP_LIST_ERROR_ON_UNREACHABLE) {
            throw AssertionError("readableKeyIds bei ausgefallener Verwahrung")
        }
        if (!reachable && defect == PseudonymDefect.LOOKUP_EMPTY_ON_UNREACHABLE) return emptyList()
        requireReachable()
        val readable = visible(tenantId, purpose)
        return if (defect == PseudonymDefect.LOOKUP_ACTIVE_NOT_READABLE) readable.dropLast(1) else readable
    }

    @Synchronized
    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        if (!reachable && defect == PseudonymDefect.LOOKUP_MAC_ERROR_ON_UNREACHABLE) {
            throw AssertionError("mac bei ausgefallener Verwahrung")
        }
        if (defect != PseudonymDefect.LOOKUP_MAC_WORKS_UNREACHABLE) requireReachable()
        val known = LookupPurpose.entries.any { keyId in visible(tenantId, it) }
        if (!known) throw NoSuchElementException("Schlüssel nicht lesbar")
        val owner = if (defect == PseudonymDefect.LOOKUP_SHARED_ACROSS_TENANTS) "" else tenantId.value
        val generation = if (defect == PseudonymDefect.LOOKUP_ROTATION_CHANGES_MAC) {
            keyIds.values.sumOf { it.size }.toString()
        } else {
            ""
        }
        val nonce = if (defect == PseudonymDefect.LOOKUP_MAC_NOT_STABLE) (calls++).toString() else ""
        val signed = if (defect == PseudonymDefect.LOOKUP_MAC_IGNORES_INPUT) ByteArray(0) else input
        val result = hmac(secretOf(owner, keyId, generation), signed + nonce.toByteArray())
        return if (defect == PseudonymDefect.LOOKUP_MAC_SHORT) result.copyOf(result.size / 2) else result
    }
}
