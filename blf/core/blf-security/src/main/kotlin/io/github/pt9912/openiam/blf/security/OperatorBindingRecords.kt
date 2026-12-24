package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue

internal class OperatorBindingRecords(private val records: RecordStore) {
    data class Stand(val version: Long, val bindings: Map<String, OperatorBinding>)

    fun stand(tx: Transaction, tenantId: TenantId, lock: LockMode = LockMode.NONE): Stand {
        val version = records.get(tx, tenantId, STATE, listOf(stateKey), lock)?.version() ?: 0L
        val bindings = buildMap {
            var query = RecordQuery(limit = BATCH_SIZE)
            do {
                val page = records.find(tx, tenantId, BINDINGS, query)
                for (row in page.records) {
                    val id = row.text("binding_id")
                    put(id, OperatorBindingCodec.read(tenantId, id, row.text("payload")))
                }
                query = query.copy(after = page.next)
            } while (query.after != null)
        }
        return Stand(version, bindings)
    }

    fun initialize(tx: Transaction, tenantId: TenantId): Boolean = records.insertIfAbsent(
        tx, tenantId, STATE, Record(mapOf("state_key" to stateKey, "version" to TypedValue.Integer(0))),
    )

    fun change(tx: Transaction, tenantId: TenantId, old: Stand, next: Map<String, OperatorBinding>) {
        for (id in (old.bindings.keys - next.keys).sorted()) {
            val row = bindingRow(old.bindings.getValue(id))
            if (!records.delete(tx, tenantId, BINDINGS, listOf(TypedValue.Text(id)), row)) throw conflict()
        }
        for ((id, binding) in next.toSortedMap()) {
            val before = old.bindings[id]
            if (before == null) records.insert(tx, tenantId, BINDINGS, bindingRow(binding))
            else if (before != binding) updateBinding(tx, tenantId, before, binding)
        }
        if (!records.update(tx, tenantId, STATE, listOf(stateKey), revision(old.version), revision(old.version + 1))) {
            throw conflict()
        }
    }

    private fun updateBinding(tx: Transaction, tenantId: TenantId, old: OperatorBinding, binding: OperatorBinding) {
        val change = Record(mapOf("payload" to TypedValue.Text(OperatorBindingCodec.write(binding))))
        if (!records.update(tx, tenantId, BINDINGS, listOf(TypedValue.Text(old.bindingId)), bindingRow(old), change)) {
            throw conflict()
        }
    }

    fun claims(tx: Transaction, tenantId: TenantId, before: Set<String>, after: Set<String>) {
        for (key in (after - before).sorted()) claim(tx, tenantId, key)
        for (key in (before - after).sorted()) unclaim(tx, tenantId, key)
    }

    private fun claim(tx: Transaction, tenantId: TenantId, key: String) {
        if (records.insertIfAbsent(tx, null, CLAIMS, claimRow(tenantId, key))) return
        val existing = records.get(tx, null, CLAIMS, listOf(TypedValue.Text(key)), LockMode.NONE) ?: throw conflict()
        if (existing.text("holder") != tenantId.value) throw InvalidOperatorBinding()
    }

    private fun unclaim(tx: Transaction, tenantId: TenantId, key: String) {
        if (!records.delete(tx, null, CLAIMS, listOf(TypedValue.Text(key)), claimRow(tenantId, key))) throw conflict()
    }

    fun releaseClaims(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        require(limit > 0)
        val query = RecordQuery(index = HOLDER_INDEX, equals = listOf(TypedValue.Text(tenantId.value)), limit = limit)
        val page = records.find(tx, null, CLAIMS, query)
        for (row in page.records) unclaim(tx, tenantId, row.text("claim_key"))
        return page.records.size
    }

    fun resetClaims(tx: Transaction, tenantId: TenantId) {
        while (releaseClaims(tx, tenantId, BATCH_SIZE) > 0) Unit
    }

    /**
     * Hält fest, dass der Restore [restoreId] bei [tenantId] gewirkt hat, in der Transaktion des Zurücksetzens;
     * `false`, wenn er schon gewirkt hat. Kopplung: Die Zeile steht neben der Versionszeile [stateKey].
     */
    fun markRestored(tx: Transaction, tenantId: TenantId, restoreId: String): Boolean = records.insertIfAbsent(
        tx, tenantId, STATE,
        Record(mapOf("state_key" to TypedValue.Text(RESTORE_KEY + restoreId), "version" to TypedValue.Integer(0))),
    )

    fun resetStand(tx: Transaction, tenantId: TenantId) {
        val state = records.get(tx, tenantId, STATE, listOf(stateKey), LockMode.EXCLUSIVE)
        while (true) {
            val rows = records.find(tx, tenantId, BINDINGS, RecordQuery(limit = BATCH_SIZE)).records
            if (rows.isEmpty()) break
            for (row in rows) {
                if (!records.delete(tx, tenantId, BINDINGS, listOf(TypedValue.Text(row.text("binding_id"))), row)) {
                    throw conflict()
                }
            }
        }
        if (state != null && !records.delete(tx, tenantId, STATE, listOf(stateKey), state)) throw conflict()
    }

    private fun bindingRow(binding: OperatorBinding) = Record(mapOf(
        "binding_id" to TypedValue.Text(binding.bindingId),
        "payload" to TypedValue.Text(OperatorBindingCodec.write(binding)),
    ))

    private fun revision(version: Long) = Record(mapOf("version" to TypedValue.Integer(version)))

    private fun claimRow(tenantId: TenantId, key: String) = Record(mapOf(
        "claim_key" to TypedValue.Text(key), "holder" to TypedValue.Text(tenantId.value),
    ))

    private fun Record.text(column: String) = (fields[column] as TypedValue.Text).value

    private fun Record.version() = (fields["version"] as TypedValue.Integer).value

    private fun conflict() = TransactionFailed(TransactionFailed.Kind.CONFLICT)

    private companion object {
        const val STATE = "blf_operator_binding_state"
        const val BINDINGS = "blf_operator_binding"
        const val CLAIMS = "blf_installation_binding_claim"
        const val HOLDER_INDEX = "blf_installation_binding_claim_holder"
        const val BATCH_SIZE = 100
        const val RESTORE_KEY = "restore/"
        val stateKey = TypedValue.Text("active")
    }
}
