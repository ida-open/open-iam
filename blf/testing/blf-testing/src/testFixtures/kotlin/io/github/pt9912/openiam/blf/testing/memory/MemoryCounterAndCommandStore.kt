package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.time.Instant
import java.util.UUID

/** `CounterStore` im Speicher: ein Zähler je Mandant und [CounterKey], ein nie erhöhter steht auf 0. */
class MemoryCounterStore(private val defect: Defect?) : CounterStore {
    private fun key(tenantId: TenantId, counter: CounterKey) =
        Key("counter", if (defect == Defect.IGNORES_TENANT_READ) null else tenantId.value, counter)

    private fun stand(tx: Transaction, key: Key) = tx.memory().get(key) as Long? ?: 0L

    private fun check(tx: Transaction, tenantId: TenantId) {
        if (defect != Defect.SCOPE_NOT_CHECKED) tx.requireScope(tenantId)
    }

    override fun lock(
        tx: Transaction,
        tenantId: TenantId,
        counter: CounterKey,
        mode: CounterMode,
        expected: Long?,
    ): Long {
        check(tx, tenantId)
        val key = key(tenantId, counter)
        when (mode) {
            CounterMode.READ -> Unit
            CounterMode.SHARED -> tx.memory().lock(key, LockMode.SHARED)
            CounterMode.EXCLUSIVE, CounterMode.ADVANCE -> tx.memory().lock(key, LockMode.EXCLUSIVE)
        }
        val seen = stand(tx, key)
        val afterAdvance = defect == Defect.COUNTER_EXPECTED_AFTER_ADVANCE && mode == CounterMode.ADVANCE
        val compared = if (afterAdvance) seen + 1 else seen
        if (expected != null && compared != expected && defect != Defect.COUNTER_EXPECTED_IGNORED) {
            throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
        }
        if (mode != CounterMode.ADVANCE || defect == Defect.COUNTER_NOT_ADVANCED) return seen
        tx.memory().put(key, seen + 1)
        return if (defect == Defect.COUNTER_ADVANCE_RETURNS_OLD) seen else seen + 1
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        check(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val mine = tx.memory().entries("counter").keys
            .filter { defect == Defect.IGNORES_TENANT_WRITE || it.tenant == tenantId.value }.take(limit)
        mine.forEach { tx.memory().remove(it) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else mine.size
    }
}

/** `CommandStore` im Speicher: eine Aufzeichnung je [CommandKey]; `lock` sperrt auch einen Schlüssel ohne eine. */
class MemoryCommandStore(private val defect: Defect?) : CommandStore {
    private fun check(tx: Transaction, tenantId: TenantId, keyTenant: TenantId? = null) {
        if (defect == Defect.SCOPE_NOT_CHECKED) return
        tx.requireScope(tenantId)
        val mismatch = keyTenant != null && keyTenant != tenantId
        if (defect != Defect.COMMAND_KEY_TENANT_IGNORED && mismatch) throw ScopeViolation()
    }

    private fun key(tenantId: TenantId, key: CommandKey) = Key("command", tenantId.value, key.copy(tenantId = tenantId))

    /** Die Aufzeichnung des Schlüssels im Mandanten, bei der Verletzung auch die eines anderen Mandanten. */
    private fun stored(tx: Transaction, tenantId: TenantId, key: CommandKey): Pair<Key, Any?> {
        val own = key(tenantId, key)
        if (defect != Defect.IGNORES_TENANT_READ) return own to tx.memory().get(own)
        val any = tx.memory().entries("command").entries.firstOrNull {
            (it.key.id as CommandKey).copy(tenantId = tenantId) == own.id
        }
        return (any?.key ?: own) to any?.value
    }

    private fun records(tx: Transaction, tenantId: TenantId): List<Pair<Key, CommandRecord>> =
        tx.memory().entries("command")
            .filterKeys { defect == Defect.IGNORES_TENANT_WRITE || it.tenant == tenantId.value }
            .map { (key, value) -> key to value as CommandRecord }

    override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord? {
        check(tx, tenantId, key.tenantId)
        val (slot, existing) = stored(tx, tenantId, key)
        if (defect != Defect.COMMAND_LOCK_ONLY_EXISTING || existing != null) tx.memory().lock(slot, LockMode.EXCLUSIVE)
        return stored(tx, tenantId, key).second as CommandRecord?
    }

    override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
        check(tx, tenantId, record.key.tenantId)
        tx.memory().put(key(tenantId, record.key), record)
    }

    override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        check(tx, tenantId)
        if (defect == Defect.DROP_DIGESTS_NOOP) return
        records(tx, tenantId).filter { objectId in it.second.subjects }.forEach { (key, record) ->
            tx.memory().put(
                key,
                record.copy(
                    digest = null,
                    macKeyId = if (defect == Defect.DROP_DIGESTS_KEEPS_MAC_KEY) record.macKeyId else null,
                ),
            )
        }
    }

    override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
        check(tx, tenantId)
        records(tx, tenantId)
            .filter { defect == Defect.REMOVE_BY_CALLER_ALL_CALLERS || it.second.key.caller == caller }
            .forEach { tx.memory().remove(it.first) }
    }

    override fun purge(tx: Transaction, tenantId: TenantId, createdUntil: Instant, limit: Int): Int {
        check(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val expired = records(tx, tenantId)
            .filter { defect == Defect.PURGE_REMOVES_ALL_CALLERS || it.second.key.caller is CommandCaller.Principal }
            .filter { defect == Defect.PURGE_IGNORES_AGE || it.second.createdAt.isBefore(createdUntil) }
            .sortedBy { it.second.createdAt }
        val removed = if (defect == Defect.PURGE_IGNORES_LIMIT) expired else expired.take(limit)
        removed.forEach { tx.memory().remove(it.first) }
        return removed.size
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        check(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val removed = records(tx, tenantId).take(limit)
        removed.forEach { tx.memory().remove(it.first) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else removed.size
    }
}
