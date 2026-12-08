package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup

/** `PseudonymVault` im Speicher: Einträge liegen in der Transaktion des Aufrufers (SPEC-236 Nr. 1). */
class MemoryPseudonymVault(private val defect: PseudonymDefect?) : PseudonymVault {
    private fun owner(tenantId: TenantId, context: AttributeContext) =
        if (defect == PseudonymDefect.VAULT_CONTEXT_TENANT_WINS) context.tenantId else tenantId

    private fun checkScope(tx: Transaction, tenantId: TenantId) {
        if (defect != PseudonymDefect.VAULT_SCOPE_NOT_CHECKED) tx.requireScope(tenantId)
    }

    private fun checkScope(tx: Transaction, tenantId: TenantId, context: AttributeContext) {
        checkScope(tx, tenantId)
        if (defect != PseudonymDefect.VAULT_CONTEXT_TENANT_WINS && context.tenantId != tenantId) {
            throw ScopeViolation()
        }
    }

    private fun slot(tenantId: TenantId, context: AttributeContext, token: String) =
        Key("vault", tenantId.value, context to token)

    private fun rows(tx: Transaction, tenantId: TenantId, all: Boolean = false) =
        tx.memory().entries("vault").filterKeys { all || it.tenant == tenantId.value }
            .mapValues { it.value as VaultEntry }

    private fun write(tx: Transaction, key: Key, entry: VaultEntry) {
        tx.memory().put(key, entry)
        if (defect == PseudonymDefect.VAULT_WRITES_ESCAPE_TRANSACTION) tx.memory().database.apply(mapOf(key to entry))
    }

    private fun erase(tx: Transaction, key: Key) = tx.memory().remove(key)

    private fun stored(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
        checkScope(tx, tenantId, context)
        val owner = owner(tenantId, context)
        if (defect == PseudonymDefect.VAULT_GET_IGNORES_ATTRIBUTE) {
            return rows(tx, owner).values.firstOrNull { it.token == token && it.context.typeId == context.typeId }
        }
        return tx.memory().get(slot(owner, context, token)) as VaultEntry?
    }

    override fun find(
        tx: Transaction,
        tenantId: TenantId,
        context: AttributeContext,
        keyId: String,
        mac: ByteArray,
    ): VaultEntry? {
        checkScope(tx, tenantId, context)
        val ignoreKeyId = defect == PseudonymDefect.VAULT_FIND_IGNORES_KEY_ID
        val found = rows(tx, owner(tenantId, context)).values.firstOrNull { entry ->
            entry.context == context &&
                entry.lookups.any { (ignoreKeyId || it.keyId == keyId) && it.mac.contentEquals(mac) }
        }
        if (found == null) {
            val foreign = defect == PseudonymDefect.VAULT_READ_THROWS_FOR_FOREIGN &&
                rows(tx, tenantId, all = true).values.any { it.lookups.any { held -> held.mac.contentEquals(mac) } }
            if (foreign || defect == PseudonymDefect.VAULT_FIND_THROWS_FOR_UNKNOWN) throw NoSuchElementException("find")
        }
        return found
    }

    override fun get(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
        val found = stored(tx, tenantId, context, token)
        if (found != null) return found
        val foreign = defect == PseudonymDefect.VAULT_READ_THROWS_FOR_FOREIGN &&
            rows(tx, tenantId, all = true).values.any { it.token == token }
        if (foreign || defect == PseudonymDefect.VAULT_GET_THROWS_FOR_UNKNOWN) throw NoSuchElementException("get")
        if (defect == PseudonymDefect.VAULT_GET_PLACEHOLDER_FOR_UNKNOWN) {
            return VaultEntry(context, token, emptyList(), "", ByteArray(0), 0)
        }
        return null
    }

    private fun sameLookup(left: VaultLookup, right: VaultLookup) =
        left.keyId == right.keyId && left.mac.contentEquals(right.mac)

    private fun duplicate(tx: Transaction, tenantId: TenantId, entry: VaultEntry): Boolean {
        val scope = defect == PseudonymDefect.VAULT_UNIQUE_ACROSS_TENANTS
        val peers = rows(tx, tenantId, all = scope).values.filter {
            it.context.typeId == entry.context.typeId && it.context.attributeId == entry.context.attributeId
        }
        val sameToken = peers.any { it.token == entry.token }
        val sameLookup = defect != PseudonymDefect.VAULT_DUPLICATE_LOOKUP_ACCEPTED &&
            peers.any { peer -> peer.lookups.any { held -> entry.lookups.any { sameLookup(it, held) } } }
        return (sameToken && defect != PseudonymDefect.VAULT_DUPLICATE_TOKEN_REPLACES) || sameLookup
    }

    /** Die Abweisung nach SPEC-236 Nr. 8 c): `UNIQUENESS_VIOLATED` mit `typeId` und `attributeId` des Kontexts. */
    private fun uniqueness(context: AttributeContext) = when (defect) {
        PseudonymDefect.VAULT_DUPLICATE_WRONG_CODE ->
            StoreViolation(StoreViolationCode.OBJECT_REFERENCED, context.typeId, context.attributeId)
        PseudonymDefect.VAULT_DUPLICATE_WITHOUT_CONTEXT -> StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED)
        else -> StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, context.typeId, context.attributeId)
    }

    override fun insert(tx: Transaction, tenantId: TenantId, entry: VaultEntry) {
        checkScope(tx, tenantId, entry.context)
        val count = entry.refCount
        val validCount = when (defect) {
            PseudonymDefect.VAULT_INSERT_ACCEPTS_ZERO_REFS -> count >= 0
            PseudonymDefect.VAULT_INSERT_ACCEPTS_NEGATIVE_REFS -> count != 0L
            PseudonymDefect.VAULT_INSERT_REJECTS_ONE_REF -> count > 1
            else -> count > 0
        }
        require(validCount) { "refCount muss positiv sein" }
        if (duplicate(tx, tenantId, entry)) {
            if (defect == PseudonymDefect.VAULT_DUPLICATE_SILENT) return
            throw uniqueness(entry.context)
        }
        val first = defect == PseudonymDefect.VAULT_KEEPS_FIRST_LOOKUP_ONLY
        val lookups = if (first) entry.lookups.take(1) else entry.lookups
        write(tx, slot(owner(tenantId, entry.context), entry.context, entry.token), copy(entry, lookups = lookups))
    }

    private fun copy(
        entry: VaultEntry,
        lookups: List<VaultLookup> = entry.lookups,
        sealKeyId: String = entry.sealKeyId,
        sealed: ByteArray = entry.sealed,
        refCount: Long = entry.refCount,
    ) = VaultEntry(entry.context, entry.token, lookups, sealKeyId, sealed, refCount)

    /** Ein Eintrag mit gleichem Suchschlüssel im Kontext, der nicht [entry] ist (SPEC-236 Nr. 8 f)). */
    private fun takenByOther(tx: Transaction, tenantId: TenantId, entry: VaultEntry, lookups: List<VaultLookup>) =
        rows(tx, tenantId).values.any { other ->
            other.context == entry.context &&
                (other.token != entry.token || defect == PseudonymDefect.VAULT_RESEAL_REJECTS_OWN_LOOKUP) &&
                other.lookups.any { held -> lookups.any { sameLookup(it, held) } }
        }

    /** `addRef` und `reseal` für einen Eintrag, den es nicht gibt, sind eine Ausnahme (SPEC-236 Nr. 8 d)). */
    private fun unknown(silent: Boolean, operation: String, sealed: ByteArray? = null) {
        if (silent) return
        val leaked = if (defect == PseudonymDefect.VAULT_FAILURE_MESSAGE_LEAKS_SEALED && sealed != null) {
            " " + String(sealed, Charsets.UTF_8)
        } else {
            ""
        }
        throw NoSuchElementException("$operation: kein Eintrag$leaked")
    }

    override fun addRef(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
        val entry = stored(tx, tenantId, context, token)
            ?: return unknown(defect == PseudonymDefect.VAULT_ADDREF_UNKNOWN_SILENT, "addRef")
        val step = if (defect == PseudonymDefect.VAULT_ADDREF_NO_INCREMENT) 0 else 1
        write(tx, slot(owner(tenantId, context), entry.context, token), copy(entry, refCount = entry.refCount + step))
    }

    private fun releasable(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String): VaultEntry? {
        if (defect != PseudonymDefect.VAULT_RELEASE_IGNORES_ATTRIBUTE) return stored(tx, tenantId, context, token)
        checkScope(tx, tenantId, context)
        return rows(tx, owner(tenantId, context)).values.firstOrNull { it.token == token }
    }

    override fun release(tx: Transaction, tenantId: TenantId, context: AttributeContext, token: String) {
        val entry = releasable(tx, tenantId, context, token)
            ?: return unknown(defect != PseudonymDefect.VAULT_RELEASE_UNKNOWN_THROWS, "release")
        val key = slot(owner(tenantId, context), entry.context, token)
        val remaining = entry.refCount - 1
        val gone = if (defect == PseudonymDefect.VAULT_RELEASE_REMOVES_AT_ONE) remaining <= 1 else remaining <= 0
        if (gone && defect != PseudonymDefect.VAULT_RELEASE_KEEPS_AT_ZERO) {
            erase(tx, key)
        } else {
            write(tx, key, copy(entry, refCount = remaining))
        }
    }

    override fun reseal(
        tx: Transaction,
        tenantId: TenantId,
        context: AttributeContext,
        token: String,
        sealKeyId: String,
        sealed: ByteArray,
        lookups: List<VaultLookup>,
    ) {
        val entry = stored(tx, tenantId, context, token)
            ?: return unknown(defect == PseudonymDefect.VAULT_RESEAL_UNKNOWN_SILENT, "reseal", sealed)
        val checked = defect != PseudonymDefect.VAULT_RESEAL_ACCEPTS_FOREIGN_LOOKUP
        if (checked && takenByOther(tx, tenantId, entry, lookups)) throw uniqueness(entry.context)
        val kept = if (defect == PseudonymDefect.VAULT_RESEAL_KEEPS_OLD_LOOKUPS) entry.lookups + lookups else lookups
        val refCount = if (defect == PseudonymDefect.VAULT_RESEAL_RESETS_REF_COUNT) 1 else entry.refCount
        write(tx, slot(owner(tenantId, context), entry.context, token), copy(entry, kept, sealKeyId, sealed, refCount))
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        checkScope(tx, tenantId)
        val validLimit = when (defect) {
            PseudonymDefect.VAULT_ERASE_ACCEPTS_ZERO_LIMIT -> limit >= 0
            PseudonymDefect.VAULT_ERASE_ACCEPTS_NEGATIVE_LIMIT -> limit != 0
            PseudonymDefect.VAULT_ERASE_REJECTS_LIMIT_ONE -> limit > 1
            else -> limit > 0
        }
        require(validLimit) { "limit muss positiv sein" }
        val all = defect == PseudonymDefect.VAULT_ERASE_ALL_TENANTS
        val held = rows(tx, tenantId, all).keys.toList()
        val bound = when (defect) {
            PseudonymDefect.VAULT_ERASE_IGNORES_LIMIT -> held.size
            PseudonymDefect.VAULT_ERASE_ONE_OVER_LIMIT -> limit + 1
            PseudonymDefect.VAULT_ERASE_ONE_UNDER_LIMIT -> maxOf(limit - 1, 0)
            else -> limit
        }
        val removed = held.take(bound.coerceAtLeast(0))
        removed.forEach { erase(tx, it) }
        return if (defect == PseudonymDefect.VAULT_ERASE_COUNT_IS_LIMIT) limit else removed.size
    }
}
