package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID

/** Nur die aktive Kennung weicht ab. Die Lease wird ohne gezählten Versuch zurückgegeben (SPEC-241 Nr. 2 b)). */
internal class OtherActiveKey : RuntimeException(null, null, false, false)

private class RekeyStock(
    val seal: String, val mac: MacStock, val keys: Map<String, PseudonymKeyState>,
    val recorded: Map<String, PseudonymKeyRecord>,
)

internal class GroupProgress(
    val changes: Map<String, RecordValue?>, val completed: Boolean,
)

/**
 * Der Lauf liest den Umfang ohne Sperren und prüft die Schlüssel für die Gruppe erneut unter der Siegelbindung. Aus
 * einer Version eines anderen Mandanten liest er weder Form noch Token (SPEC-300 Nr. 5).
 */
internal class RekeyVault(
    objects: ObjectStore,
    private val vault: PseudonymVault?,
    private val provider: PseudonymKeyProvider,
    private val store: RecordPseudonymKeyStore,
    private val batchSize: Int,
    private val log: FrameworkLog,
) {
    private val objects = objects.checked()

    fun count(tx: Transaction, tenant: TenantId, row: Record): Long {
        stock(tx, tenant, LockMode.NONE)
        var count = 0L
        var after: UUID? = null
        do {
            val page = objects.page(tx, tenant, row.text("type_id"), after, COUNT_PAGE)
            count += page.size
            after = page.lastOrNull()?.id
        } while (page.size == COUNT_PAGE)
        return count
    }

    private fun stock(tx: Transaction, tenant: TenantId, lock: LockMode): RekeyStock {
        val seal = store.readSeal(tx, tenant, lock) ?: unavailable()
        val recorded = store.readKeys(tx, tenant).associateBy { it.keyId }
        val view = PseudonymKeyView.read(provider, tenant) ?: unavailable()
        val mac = view.active[KeyPurpose.MAC] ?: unavailable()
        val active = view.active[KeyPurpose.VAULT] ?: unavailable()
        val keys = view.keys.associateBy { it.keyId }
        if (vault == null || keys[seal.keyId]?.purpose != KeyPurpose.VAULT ||
            recorded.values.any { it.required && keys[it.keyId]?.purpose != it.purpose }) unavailable()
        if (seal.keyId != active.keyId || activeMac(recorded) != mac.keyId) throw OtherActiveKey()
        if (active.validFrom != seal.validFrom || recorded[seal.keyId]?.canBeActive == false ||
            recorded[seal.keyId]?.purpose == KeyPurpose.MAC) unavailable()
        val readable = keys.filterValues { it.purpose == KeyPurpose.MAC }
        return RekeyStock(seal.keyId, MacStock(mac.keyId, readable), keys, recorded)
    }

    fun migrate(tx: Transaction, tenant: TenantId, row: Record, total: Long): GroupProgress {
        val context = AttributeContext(tenant, row.text("type_id"), row.text("attribute_id"))
        val stock = stock(tx, tenant, LockMode.SHARED)
        val after = (row.fields["cursor"] as RecordValue.Uuid?)?.value
        val limit = (batchSize.toLong() + 1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val page = objects.page(tx, tenant, context.typeId, after, limit)
        val group = page.take(batchSize)
        val completed = page.size <= batchSize
        val seen = mutableMapOf<String, Boolean>()
        var opened = row.opened()
        var unreadable = row.runView().unreadable ?: 0L
        for (item in group) {
            val results = objects.versions(tx, tenant, context.typeId, item.id).mapNotNull { version ->
                val stored = version.properties[context.attributeId] ?: return@mapNotNull null
                val form = (stored as? PseudonymizedValue)?.form ?: invalid(context, item.id)
                val token = form.removePrefix("T1.")
                if (form == token || !isCanonicalFormBytes(token)) invalid(context, item.id)
                seen.getOrPut(token) { migrateEntry(tx, context, item.id, token, stock) }
            }
            if (true in results) opened++
            if (false in results) unreadable++
        }
        val processed = row.countOf("processed") + group.size
        return GroupProgress(mapOf(
            "processed" to TypedValue.Integer(processed),
            "total" to TypedValue.Integer(if (completed) processed else maxOf(total, processed)),
            "cursor" to (group.lastOrNull()?.id ?: after)?.let(RecordValue::Uuid),
            "unreadable" to TypedValue.Integer(unreadable),
            "opened_count" to TypedValue.Integer(opened),
        ), completed)
    }

    private fun migrateEntry(
        tx: Transaction, context: AttributeContext, id: UUID, token: String, stock: RekeyStock,
    ): Boolean = pseudonymOperation(propagateInterruption = true) {
        val bound = checkNotNull(vault)
        val entry = bound.getForUpdate(tx, context.tenantId, context, token) ?: invalid(context, id)
        if (entry.context != context || entry.token != token || entry.refCount <= 0) invalid(context, id)
        val old = stock.keys[entry.sealKeyId]
        val remaining = entry.lookups.filter { stock.mac.keys[it.keyId]?.destroyedAt == null }
        if (old?.destroyedAt != null || stock.recorded[entry.sealKeyId]?.destroyedAt != null) {
            if (remaining.size != entry.lookups.size) {
                bound.reseal(tx, context.tenantId, context, token, entry.sealKeyId, entry.sealed, remaining)
            }
            false
        } else {
            if (old?.purpose != KeyPurpose.VAULT) unavailable()
            reseal(tx, bound, entry, stock)
            true
        }
    }

    private fun reseal(tx: Transaction, bound: PseudonymVault, entry: VaultEntry, stock: RekeyStock) {
        val context = entry.context
        val tenant = context.tenantId
        val aad = vaultAssociatedData(context, entry.token)
        val clear = provider.open(tenant, entry.sealKeyId, entry.sealed, aad)
        try {
            val value = TypedValue.Text(clear.decodeToString(throwOnInvalidSequence = true))
            val equality = PseudonymEqualityForms(provider, bound, store)
            val added = equality.tokenLookups(context, value, stock.mac)
            val sealed = provider.seal(tenant, stock.seal, clear, aad)
            bound.reseal(tx, tenant, context, entry.token, stock.seal, sealed, entry.combined(stock.mac, added))
        } finally {
            clear.fill(0)
        }
    }

    private fun invalid(context: AttributeContext, id: UUID): Nothing {
        log.log(LogLevel.ERROR, "blf.pseudonymization.invalid", mapOf(
            "tenant_id" to context.tenantId.value, "object_id" to id.toString(), "attribute_id" to context.attributeId,
        ))
        unavailable()
    }

    private fun unavailable(): Nothing = throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)

    private companion object {
        const val COUNT_PAGE = 500
    }
}
