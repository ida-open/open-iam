package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.RecordContractTable

/** `RecordStore` im Speicher für die Tabelle der Fälle: Primärschlüssel `id`, Index über `grp` und `rank`. */
class MemoryRecordStore(private val defect: Defect?, private val table: RecordContractTable) : RecordStore {
    private val indexColumns = listOf("grp", "rank", "id")

    private fun fold(value: TypedValue): TypedValue =
        if (defect == Defect.CASE_INSENSITIVE && value is TypedValue.Text) {
            TypedValue.Text(value.value.lowercase())
        } else {
            value
        }

    private fun key(tenantId: TenantId, id: TypedValue) = Key("record", tenantId.value, table.name to fold(id))

    private fun idOf(key: List<TypedValue>) = key.single()

    private fun rows(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) = tx.memory().entries("record")
        .filterKeys { (ignoreTenant || it.tenant == tenantId.value) && (it.id as Pair<*, *>).first == table.name }

    override fun get(
        tx: Transaction,
        tenantId: TenantId,
        table: String,
        key: List<TypedValue>,
        lock: LockMode,
    ): Record? {
        tx.requireScope(tenantId)
        val stored = key(tenantId, idOf(key))
        tx.memory().lock(stored, lock)
        if (defect != Defect.IGNORES_TENANT_READ) return tx.memory().get(stored) as Record?
        return rows(tx, tenantId, true).entries.firstOrNull { it.key.id == stored.id }?.value as Record?
    }

    override fun insert(tx: Transaction, tenantId: TenantId, table: String, record: Record) {
        tx.requireScope(tenantId)
        tx.memory().put(key(tenantId, record.fields.getValue("id")!!), record)
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        table: String,
        key: List<TypedValue>,
        expected: Record,
        changes: Record,
    ): Boolean {
        tx.requireScope(tenantId)
        val stored = key(tenantId, idOf(key))
        val foreign = rows(tx, tenantId, true).keys.firstOrNull { it.id == stored.id }
        val target = if (defect == Defect.IGNORES_TENANT_WRITE) foreign ?: stored else stored
        val current = tx.memory().get(target) as Record?
            ?: if (defect == Defect.UPDATE_CREATES_RECORD) Record(emptyMap()) else return false
        val matches = expected.fields.all { (column, value) -> current.fields[column] == value }
        if (!matches && defect != Defect.STALE_VERSION_ACCEPTED) return false
        val merged = current.fields.toMutableMap()
        changes.fields.forEach { (column, value) ->
            if (value == null) merged.remove(column) else merged[column] = value
        }
        tx.memory().put(target, Record(merged))
        return true
    }

    override fun find(tx: Transaction, tenantId: TenantId, table: String, query: RecordQuery): RecordPage {
        tx.requireScope(tenantId)
        val columns = if (query.index == null) listOf("id") else indexColumns
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        val matching = rows(tx, tenantId, ignoreTenant).values.map { it as Record }
            .filter { record ->
                query.equals.withIndex().all { (index, value) -> same(record.fields[columns[index]], value) }
            }
            .filter { record -> within(record, columns, query) }
            .sortedWith(order(columns))
            .take(query.limit)
        matching.forEach { record -> tx.memory().lock(key(tenantId, record.fields.getValue("id")!!), query.lock) }
        return RecordPage(matching)
    }

    private fun same(stored: TypedValue?, wanted: TypedValue?) = when {
        stored == null || wanted == null -> stored == wanted
        else -> fold(stored) == fold(wanted)
    }

    private fun within(record: Record, columns: List<String>, query: RecordQuery): Boolean {
        val bound = query.to ?: return true
        if (defect == Defect.IGNORES_TO_BOUND) return true
        val value = record.fields[columns[query.equals.size]] ?: return false
        val comparison = compare(value, bound.value)
        return comparison < 0 || (bound.inclusive && comparison == 0)
    }

    private fun compare(left: TypedValue, right: TypedValue): Int = when {
        left is TypedValue.Integer && right is TypedValue.Integer -> left.value.compareTo(right.value)
        left is TypedValue.Text && right is TypedValue.Text -> left.value.compareTo(right.value)
        else -> error("Werte verschiedener Art: $left, $right")
    }

    private fun order(columns: List<String>) = Comparator<Record> { left, right ->
        columns.firstNotNullOfOrNull { column ->
            val a = left.fields[column]
            val b = right.fields[column]
            val missingFirst = if (defect == Defect.NULLS_FIRST) -1 else 1
            when {
                a == null && b == null -> null
                a == null -> missingFirst
                b == null -> -missingFirst
                else -> compare(a, b).takeIf { it != 0 }
            }
        } ?: 0
    }
}
