package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant

data class PseudonymKeyRecord(
    val keyId: String,
    val purpose: KeyPurpose,
    val activatedAt: Instant? = null,
    val retiredAt: Instant? = null,
    val revokedAt: Instant? = null,
    val compromisedFrom: Instant? = null,
    val destroyedAt: Instant? = null,
    val version: Long,
) {
    internal val canBeActive: Boolean
        get() = listOf(retiredAt, revokedAt, compromisedFrom, destroyedAt).all { it == null }

    internal val requiredMac: Boolean
        get() = purpose == KeyPurpose.MAC && required

    internal val required: Boolean
        get() = destroyedAt == null &&
            listOf(activatedAt, retiredAt, revokedAt, compromisedFrom).any { it != null }
}

data class PseudonymSealState(val keyId: String, val validFrom: Instant)

/** Transaktionaler Schlüsselbestand für Vergleich, Siegelung und Abgleich (SPEC-236 Nr. 4 und 7). */
class RecordPseudonymKeyStore(private val records: RecordStore) : RecordedMacKeys {
    override fun read(tx: Transaction, tenantId: TenantId): Set<String> =
        readKeys(tx, tenantId).filter(PseudonymKeyRecord::requiredMac).mapTo(linkedSetOf(), PseudonymKeyRecord::keyId)

    fun readKeys(tx: Transaction, tenantId: TenantId): List<PseudonymKeyRecord> {
        requireKeyScope(tx, tenantId)
        return buildList {
            var query = RecordQuery(limit = KEY_PAGE_SIZE)
            do {
                val page = records.find(tx, tenantId, KEY_TABLE, query)
                page.records.mapTo(this, ::keyRecord)
                query = query.copy(after = page.next)
            } while (query.after != null)
        }
    }

    fun readKey(tx: Transaction, tenantId: TenantId, keyId: String): PseudonymKeyRecord? {
        requireKeyScope(tx, tenantId)
        return records.get(tx, tenantId, KEY_TABLE, listOf(TypedValue.Text(keyId)), LockMode.NONE)?.let(::keyRecord)
    }

    /** Der erwartete Datensatz bezeichnet die Grundlage des Abgleichs. Seine Fassung gewinnt den CAS. */
    fun compareAndSetKey(
        tx: Transaction, tenantId: TenantId, expected: PseudonymKeyRecord?, next: PseudonymKeyRecord,
    ): Boolean {
        requireKeyScope(tx, tenantId)
        require(validKeyId(next.keyId))
        if (next.purpose == KeyPurpose.VAULT) readSeal(tx, tenantId, LockMode.EXCLUSIVE)
        val row = keyRow(next)
        if (expected == null) {
            require(next.version == 1L)
            return records.insertIfAbsent(tx, tenantId, KEY_TABLE, row)
        }
        checkProgress(expected, next)
        return records.update(tx, tenantId, KEY_TABLE, listOf(TypedValue.Text(next.keyId)),
            Record(keyRow(expected).fields - "key_id"), Record(row.fields - "key_id"))
    }

    fun readSeal(tx: Transaction, tenantId: TenantId, lock: LockMode = LockMode.NONE): PseudonymSealState? {
        requireKeyScope(tx, tenantId)
        val row = records.get(tx, tenantId, SEAL_TABLE, SEAL_KEY, lock) ?: return null
        return PseudonymSealState(row.text("key_id"), checkNotNull(row.instant("valid_from")))
    }

    /** Der Abgleich ersetzt eine vorhandene Siegelzeile ausschließlich durch einen später eingeführten Schlüssel. */
    fun compareAndSetSeal(
        tx: Transaction, tenantId: TenantId, expected: PseudonymSealState?, next: PseudonymSealState,
    ): Boolean {
        requireKeyScope(tx, tenantId)
        require(validKeyId(next.keyId))
        if (readSeal(tx, tenantId, LockMode.EXCLUSIVE) != expected) return false
        val recorded = readKey(tx, tenantId, next.keyId)
        if (expected != null && recorded == null) return false
        if (recorded != null && (recorded.purpose != KeyPurpose.VAULT || !recorded.canBeActive)) return false
        val details = mapOf("key_id" to TypedValue.Text(next.keyId), "valid_from" to instantValue(next.validFrom))
        if (expected == null) {
            return records.insertIfAbsent(tx, tenantId, SEAL_TABLE,
                Record(details + ("state_key" to SEAL_KEY.single())))
        }
        require(next.keyId != expected.keyId && next.validFrom > expected.validFrom)
        val previous = Record(mapOf(
            "key_id" to TypedValue.Text(expected.keyId), "valid_from" to instantValue(expected.validFrom),
        ))
        return records.update(tx, tenantId, SEAL_TABLE, SEAL_KEY, previous, Record(details))
    }

    private fun checkProgress(old: PseudonymKeyRecord, next: PseudonymKeyRecord) {
        require(old.keyId == next.keyId && old.purpose == next.purpose)
        require(next.version == Math.addExact(old.version, 1L))
        require(retains(old.activatedAt, next.activatedAt) && retains(old.retiredAt, next.retiredAt))
        require(retains(old.revokedAt, next.revokedAt) && retains(old.destroyedAt, next.destroyedAt))
        require(old.compromisedFrom == null || next.compromisedFrom?.let { it <= old.compromisedFrom } == true)
        require(old.activatedAt != null || next.activatedAt == null || next.canBeActive)
    }

    private fun retains(old: Instant?, next: Instant?): Boolean = old == null || old == next

    private fun keyRecord(row: Record) = PseudonymKeyRecord(
        keyId = row.text("key_id"),
        purpose = KeyPurpose.valueOf(row.text("purpose")),
        activatedAt = row.instant("activated_at"),
        retiredAt = row.instant("retired_at"),
        revokedAt = row.instant("revoked_at"),
        compromisedFrom = row.instant("compromised_from"),
        destroyedAt = row.instant("destroyed_at"),
        version = (row.fields.getValue("version") as TypedValue.Integer).value,
    )

    private fun keyRow(key: PseudonymKeyRecord) = Record(mapOf(
        "key_id" to TypedValue.Text(key.keyId), "purpose" to TypedValue.Text(key.purpose.name),
        "activated_at" to instantValue(key.activatedAt), "retired_at" to instantValue(key.retiredAt),
        "revoked_at" to instantValue(key.revokedAt), "compromised_from" to instantValue(key.compromisedFrom),
        "destroyed_at" to instantValue(key.destroyedAt), "version" to TypedValue.Integer(key.version),
    ))

    private fun Record.text(name: String): String = (fields.getValue(name) as TypedValue.Text).value

    private fun Record.instant(name: String): Instant? = (fields[name] as TypedValue.Text?)?.value?.let(Instant::parse)

    /** Die kanonische Zeitform erhält auch den Anteil unter einer Mikrosekunde. */
    private fun instantValue(value: Instant?): TypedValue.Text? = value?.toString()?.let(TypedValue::Text)

    private companion object {
        const val KEY_TABLE = "blf_pseudonym_key"
        const val KEY_PAGE_SIZE = 100
        const val SEAL_TABLE = "blf_pseudonym_seal_state"
        val SEAL_KEY = listOf(TypedValue.Text("seal"))
    }
}

internal fun requireKeyScope(tx: Transaction, tenantId: TenantId) {
    if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
}

internal fun validKeyId(key: String) = KEY_ID.matches(key)

private val KEY_ID = Regex("[A-Za-z0-9_-]{1,64}")
