package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.PseudonymConflict

/** Der Konflikt, den die Pseudonymisierung feststellt; die Mutation wiederholt ihn einmal (SPEC-237 Nr. 4). */
internal fun pseudonymConflict() = TransactionFailed(TransactionFailed.Kind.CONFLICT, PseudonymConflict())

/** Die geteilt gesperrte Siegelzeile; ohne [held] fehlte sie beim Vorbereiten. */
internal class ProposedSeal(val held: PseudonymSealState?)

/** Bindung des Siegelschlüssels vor der ersten Tresoroperation in der Mutation (SPEC-236 Nr. 7 a) und b)). */
class PseudonymSealBinding(
    private val store: RecordPseudonymKeyStore,
    private val keys: PseudonymKeyProvider,
) {
    fun acquire(tx: Transaction, tenantId: TenantId): PseudonymSealState =
        held(tx, tenantId) ?: initialize(tx, tenantId)

    /** Sperrt und prüft eine vorhandene Zeile; ohne sie prüft es den aktiven Schlüssel und legt nichts an. */
    internal fun propose(tx: Transaction, tenantId: TenantId): ProposedSeal = held(tx, tenantId)
        ?.let { ProposedSeal(it) } ?: ProposedSeal(null).also { providerSeal(tx, tenantId) }

    /** Die gesperrte Zeile aus [propose]; eine dort fehlende legt es an (SPEC-236 Nr. 7 b)). */
    internal fun record(tx: Transaction, tenantId: TenantId, proposed: ProposedSeal): PseudonymSealState =
        proposed.held ?: initialize(tx, tenantId)

    private fun held(tx: Transaction, tenantId: TenantId): PseudonymSealState? {
        if (store.readSeal(tx, tenantId) == null) return null
        val current = store.readSeal(tx, tenantId, LockMode.SHARED) ?: unavailable()
        if (current != providerSeal(tx, tenantId)) unavailable()
        return current
    }

    private fun initialize(tx: Transaction, tenantId: TenantId): PseudonymSealState {
        if (store.readSeal(tx, tenantId, LockMode.EXCLUSIVE) != null) throw pseudonymConflict()
        val active = providerSeal(tx, tenantId)
        if (!store.compareAndSetSeal(tx, tenantId, null, active)) throw pseudonymConflict()
        return active
    }

    private fun providerSeal(tx: Transaction, tenantId: TenantId): PseudonymSealState {
        val active = providerActive(tenantId)
        val recorded = store.readKey(tx, tenantId, active.keyId)
        if (recorded != null && (recorded.purpose != KeyPurpose.VAULT || !recorded.canBeActive)) unavailable()
        return PseudonymSealState(active.keyId, active.validFrom)
    }

    private fun providerActive(tenantId: TenantId): PseudonymKeyState = try {
        val id = keys.activeKeyId(tenantId, KeyPurpose.VAULT)
        val key = keys.keys(tenantId).single { it.keyId == id }
        check(validKeyId(id) && key.purpose == KeyPurpose.VAULT && key.bits >= MIN_KEY_BITS)
        check(listOf(key.retiredAt, key.revokedAt, key.compromisedFrom, key.destroyedAt).all { it == null })
        check(keys.activeKeyId(tenantId, KeyPurpose.VAULT) == id)
        key
    } catch (_: Exception) {
        unavailable()
    }

    private fun unavailable(): Nothing = throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)

    private companion object {
        const val MIN_KEY_BITS = 128
    }
}
