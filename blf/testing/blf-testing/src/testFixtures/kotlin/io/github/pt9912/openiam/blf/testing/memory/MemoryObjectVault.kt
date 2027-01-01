package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VaultEntry
import io.github.pt9912.openiam.blf.api.VaultLookup
import io.github.pt9912.openiam.blf.testing.PseudonymOperation
import io.github.pt9912.openiam.blf.testing.PseudonymOperation.*
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect.*
import java.nio.ByteBuffer
import java.time.Instant
import java.util.Base64

internal data class SealRow(val keyId: String, val validFrom: Instant)

internal class PseudonymCallFailure(val operation: PseudonymOperation, message: String) : RuntimeException(message)

/** Die Zahl fehlschlagender Aufrufe je Adapteroperation und Mandant. */
internal class PseudonymFaults {
    private class Fault(var remaining: Int, val message: String)

    private val faults = HashMap<Pair<TenantId, PseudonymOperation>, Fault>()

    fun fail(tenantId: TenantId, operation: PseudonymOperation, attempts: Int, message: String) {
        faults[tenantId to operation] = Fault(attempts, message)
    }

    fun check(tenantId: TenantId, operation: PseudonymOperation) {
        val fault = faults[tenantId to operation] ?: return
        if (fault.remaining <= 0) return
        fault.remaining--
        throw PseudonymCallFailure(operation, fault.message)
    }
}

/** Gemeinsame Transaktion für Siegelzeile und Tresoreinträge (SPEC-236 Nr. 7 und Nr. 8). */
internal class MemoryObjectVault(private val defect: ObjectPortDefect?, private val faults: PseudonymFaults) {
    private class ForcedConflict(var remaining: Int, var winningToken: String?)

    private val database = MemoryDatabase()
    private val unit = MemoryUnitOfWork(database)
    private val vault = MemoryPseudonymVault(null)
    private val conflicts = HashMap<TenantId, ForcedConflict>()
    private val finds = HashMap<TenantId, Int>()
    private var sequence = 0L

    fun findCalls(tenantId: TenantId): Int = finds[tenantId] ?: 0

    fun conflict(tenantId: TenantId, attempts: Int, winner: Boolean): PseudonymizedValue? {
        val token = if (winner) nextToken() else null
        conflicts[tenantId] = ForcedConflict(attempts, token)
        return token?.let(::form)
    }

    private fun sealSlot(tenantId: TenantId) = Key("object-seal", tenantId.value, tenantId)

    fun sealRow(tx: Transaction, tenantId: TenantId) = tx.memory().get(sealSlot(tenantId)) as SealRow?

    fun recordSeal(tx: Transaction, tenantId: TenantId, row: SealRow) {
        val slot = sealSlot(tenantId)
        tx.memory().put(slot, row)
        if (defect == CMD_PSEUDO_SEAL_ROW_ESCAPES_TRANSACTION) database.apply(mapOf(slot to row))
    }

    fun <T> reconcile(tenantId: TenantId, work: (Transaction) -> T): T =
        unit.execute(TransactionScope.Tenant(tenantId), work)

    /** Jeder erneute Versuch nach einem doppelten Suchschlüssel liest den festgeschriebenen Stand. */
    fun <T> mutation(tenantId: TenantId, work: (Transaction) -> T): T {
        val retries = when (defect) {
            CMD_PSEUDO_LOOKUP_CONFLICT_NOT_RETRIED -> 0
            CMD_PSEUDO_LOOKUP_CONFLICT_RETRIED_TWICE -> 2
            else -> 1
        }
        repeat(retries) {
            try {
                return reconcile(tenantId, work)
            } catch (failure: StoreViolation) {
                if (failure.code != StoreViolationCode.UNIQUENESS_VIOLATED) throw failure
            }
        }
        return reconcile(tenantId, work)
    }

    fun find(tx: Transaction, context: AttributeContext, lookups: List<VaultLookup>): VaultEntry? =
        lookups.firstNotNullOfOrNull {
            finds[context.tenantId] = findCalls(context.tenantId) + 1
            faults.check(context.tenantId, VAULT_FIND)
            vault.find(tx, context.tenantId, context, it.keyId, it.mac)
        }

    private fun nextToken(): String = Base64.getUrlEncoder().withoutPadding()
        .encodeToString(ByteBuffer.allocate(Long.SIZE_BYTES).putLong(++sequence).array())

    private fun form(token: String) = PseudonymizedValue("T1.$token")

    fun insert(tx: Transaction, context: AttributeContext, lookups: List<VaultLookup>, row: SealRow): PseudonymizedValue {
        val tenantId = context.tenantId
        faults.check(tenantId, VAULT_INSERT)
        val entry = VaultEntry(context, nextToken(), lookups, row.keyId, ByteArray(0), 1)
        val conflict = conflicts[tenantId]
        if (conflict != null && conflict.remaining > 0) competingInsert(tx, entry, conflict)
        vault.insert(tx, tenantId, entry)
        return form(entry.token)
    }

    private fun competingInsert(tx: Transaction, entry: VaultEntry, conflict: ForcedConflict) {
        conflict.remaining--
        val tenantId = entry.context.tenantId
        val winner = conflict.winningToken
        val peer = VaultEntry(entry.context, winner ?: nextToken(), entry.lookups, entry.sealKeyId, ByteArray(0), 1)
        conflict.winningToken = null
        if (winner == null) {
            vault.insert(tx, tenantId, peer)
        } else {
            PeerUnitOfWork(unit).execute(TransactionScope.Tenant(tenantId)) { vault.insert(it, tenantId, peer) }
        }
    }

    fun reseal(tx: Transaction, entry: VaultEntry, lookups: List<VaultLookup>, row: SealRow) =
        vault.reseal(tx, entry.context.tenantId, entry.context, entry.token, row.keyId, ByteArray(0), lookups)

    fun retain(tx: Transaction, context: AttributeContext, token: String): PseudonymizedValue {
        faults.check(context.tenantId, VAULT_ADD_REF)
        vault.addRef(tx, context.tenantId, context, token)
        return form(token)
    }
}
