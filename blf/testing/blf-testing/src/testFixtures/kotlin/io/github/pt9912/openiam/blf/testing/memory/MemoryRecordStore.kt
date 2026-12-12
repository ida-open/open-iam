package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.RecordContractTable

/**
 * `RecordStore` im Speicher für die Tabellen der Fälle: Die Tabelle `name` führt den Primärschlüssel `id`, den Index
 * über `(grp, rank)` und den eindeutigen Index über `code`; die Tabelle `childName` den Primärschlüssel `id`, die
 * `required`-Spalte `parent` und den Fremdschlüssel auf `name`. Die Installationstabelle führt denselben fachlichen
 * Primärschlüssel und Datensätze ohne Mandanten.
 */
class MemoryRecordStore(private val defect: Defect?, private val tables: RecordContractTable) : RecordStore {
    private val parentName = tables.name
    private val childName = tables.childName
    private val installationName = tables.installationName

    private fun tableOf(name: String, tenantId: TenantId?): String {
        if ((tenantId == null) != (name == installationName)) throw ScopeViolation()
        if (tenantId == null && defect == Defect.RECORD_REJECTS_INSTALLATION) throw ScopeViolation()
        require(name == parentName || name == childName || name == installationName) { "Tabelle nicht deklariert" }
        return name
    }

    private fun Transaction.checkRecordScope(tenantId: TenantId?) {
        if (tenantId != null) checkScope(defect, tenantId)
    }

    private fun fold(value: RecordValue, caseless: Boolean = defect == Defect.CASE_INSENSITIVE): RecordValue =
        if (caseless && value is TypedValue.Text) TypedValue.Text(value.value.lowercase()) else value

    private fun key(tenantId: TenantId?, table: String, id: RecordValue, caseless: Boolean = false) =
        Key("record", tenantId?.value, table to fold(id, caseless || defect == Defect.CASE_INSENSITIVE))

    private fun rows(tx: Transaction, tenantId: TenantId?, table: String, ignoreTenant: Boolean) =
        tx.memory().entries("record")
            .filterKeys { (ignoreTenant || it.tenant == tenantId?.value) && (it.id as Pair<*, *>).first == table }

    private fun violation(table: String, constraint: String) = RecordViolation(table, constraint)

    private fun orderColumns(table: String, index: String?): List<String> = when {
        index == null -> listOf("id")
        table == parentName && index == tables.indexName -> listOf("grp", "rank", "id")
        table == parentName && index == tables.uniqueIndexName -> listOf("code", "id")
        else -> throw IllegalArgumentException("Index nicht deklariert")
    }

    private fun idOf(id: List<RecordValue>) = id.single()

    override fun get(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        lock: LockMode,
    ): Record? {
        val name = tableOf(table, tenantId)
        val stored = key(tenantId, name, idOf(key))
        if (defect == Defect.RECORD_SCOPE_CHECK_AFTER_LOCK) tx.memory().lock(stored, lock)
        tx.checkRecordScope(tenantId)
        tx.memory().lock(stored, lock)
        if (defect != Defect.IGNORES_TENANT_READ) return tx.memory().get(stored) as Record?
        return rows(tx, tenantId, name, true).entries.firstOrNull { it.key.id == stored.id }?.value as Record?
    }

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        tx.checkRecordScope(tenantId)
        write(tx, tenantId, tableOf(table, tenantId), record, ifAbsent = false)
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
        tx.checkRecordScope(tenantId)
        return write(tx, tenantId, tableOf(table, tenantId), record, ifAbsent = true)
    }

    /** Legt den Datensatz an; `false` nur bei `ifAbsent` und belegtem Primärschlüssel. */
    private fun write(tx: Transaction, tenantId: TenantId?, table: String, record: Record, ifAbsent: Boolean): Boolean {
        val id = requireNotNull(record.fields["id"]) { "Datensatz ohne Primärschlüssel" }
        val caseless = ifAbsent && defect == Defect.RECORD_INSERT_IF_ABSENT_CASE_INSENSITIVE
        val stored = key(tenantId, table, id, caseless)
        val ignoreTenant = defect == Defect.UNIQUE_ACROSS_TENANTS
        val wanted = fold(id, caseless || defect == Defect.CASE_INSENSITIVE)
        val taken = rows(tx, tenantId, table, ignoreTenant).keys.any {
            fold((it.id as Pair<*, *>).second as RecordValue, caseless || defect == Defect.CASE_INSENSITIVE) == wanted
        }
        if (taken) return occupied(tx, tenantId, table, record, stored, ifAbsent)
        checkRequired(table, record, defect == Defect.RECORD_REQUIRED_NOT_ENFORCED_ON_INSERT)
        checkReferences(tx, tenantId, table, record, defect == Defect.RECORD_FK_NOT_ENFORCED_ON_INSERT)
        val unchecked = defect == Defect.RECORD_UNIQUE_NOT_ENFORCED_ON_INSERT ||
            (ifAbsent && defect == Defect.RECORD_INSERT_IF_ABSENT_IGNORES_UNIQUE)
        if (!unchecked) checkUnique(tx, tenantId, table, record, stored, includeSelf = false)
        tx.memory().put(key(tenantId, table, id), record)
        return true
    }

    private fun occupied(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        record: Record,
        stored: Key,
        ifAbsent: Boolean,
    ): Boolean {
        if (ifAbsent) {
            when (defect) {
                Defect.RECORD_INSERT_IF_ABSENT_OVERWRITES -> tx.memory().put(stored, record)
                Defect.RECORD_INSERT_IF_ABSENT_ALWAYS_TRUE -> return true
                else -> Unit
            }
            return false
        }
        if (defect != Defect.RECORD_PK_NOT_ENFORCED) throw violation(table, "primary_key")
        tx.memory().put(key(tenantId, table, record.fields.getValue("id")!!), record)
        return true
    }

    private fun checkRequired(table: String, record: Record, skipped: Boolean) {
        if (skipped || table != childName) return
        if (record.fields["parent"] == null) throw violation(table, "parent")
    }

    private fun checkReferences(tx: Transaction, tenantId: TenantId?, table: String, record: Record, skipped: Boolean) {
        if (skipped || table != childName) return
        val parent = record.fields["parent"] ?: return
        if (tx.memory().get(key(tenantId, parentName, parent)) == null) throw violation(table, tables.childReference)
    }

    /** Ein Wert des eindeutigen Index kommt je Mandant einmal vor; Datensätze ohne Wert kollidieren nicht. */
    private fun checkUnique(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        record: Record,
        self: Key,
        includeSelf: Boolean,
    ) {
        if (table != parentName) return
        val caseless = defect == Defect.RECORD_UNIQUE_CASE_INSENSITIVE
        val value = record.fields["code"]
        if (value == null && !nullsCollide()) return
        val sameTransaction = value == null && defect == Defect.RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH
        val clash = rows(tx, tenantId, table, defect == Defect.UNIQUE_ACROSS_TENANTS).filter { (other, row) ->
            val written = !sameTransaction || other in tx.memory().writes
            val another = includeSelf || other.id != self.id || other.tenant != self.tenant
            written && another &&
                (row as Record).fields["code"]?.let { fold(it, caseless) } == value?.let { fold(it, caseless) }
        }
        if (clash.isEmpty()) return
        val wrong = defect == Defect.RECORD_VIOLATION_WRONG_CONSTRAINT
        val constraint = if (wrong) "primary_key" else tables.uniqueIndexName
        throw violation(table, constraint)
    }

    /** Ob ein fehlender Wert mit einem anderen fehlenden kollidiert: je nach eingespielter Verletzung. */
    private fun nullsCollide() = when (defect) {
        Defect.RECORD_UNIQUE_NULLS_COLLIDE, Defect.RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH -> true
        else -> false
    }

    private fun matches(current: Record, expected: Record, firstOnly: Boolean, missingNeverMatches: Boolean): Boolean {
        val checked = if (firstOnly) expected.fields.entries.take(1) else expected.fields.entries
        return checked.all { (column, value) ->
            (value != null || !missingNeverMatches) && current.fields[column] == value
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
        changes: Record,
    ): Boolean {
        tx.checkRecordScope(tenantId)
        val name = tableOf(table, tenantId)
        val stored = key(tenantId, name, idOf(key))
        val foreign = rows(tx, tenantId, name, true).keys.firstOrNull { it.id == stored.id }
        val target = if (defect == Defect.IGNORES_TENANT_WRITE) foreign ?: stored else stored
        val current = tx.memory().get(target) as Record?
            ?: if (defect == Defect.UPDATE_CREATES_RECORD) Record(emptyMap()) else return false
        val firstOnly = defect == Defect.RECORD_UPDATE_EXPECTED_FIRST_ONLY
        val never = defect == Defect.RECORD_UPDATE_MISSING_NEVER_MATCHES
        if (!matches(current, expected, firstOnly, never) && defect != Defect.STALE_VERSION_ACCEPTED) return false
        val merged = current.fields.toMutableMap()
        changes.fields.forEach { (column, value) ->
            if (value == null) merged.remove(column) else merged[column] = value
        }
        val record = Record(merged)
        checkRequired(name, record, defect == Defect.RECORD_REQUIRED_NOT_ENFORCED_ON_UPDATE)
        checkReferences(tx, tenantId, name, record, defect == Defect.RECORD_FK_NOT_ENFORCED_ON_UPDATE)
        if ("code" in changes.fields && defect != Defect.RECORD_UNIQUE_NOT_ENFORCED_ON_UPDATE) {
            checkUnique(tx, tenantId, name, record, target, defect == Defect.RECORD_UNIQUE_COLLIDES_WITH_SELF)
        }
        tx.memory().put(target, record)
        return true
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
    ): Boolean {
        tx.checkRecordScope(tenantId)
        val name = tableOf(table, tenantId)
        val stored = key(tenantId, name, idOf(key))
        val foreign = rows(tx, tenantId, name, true).keys.firstOrNull { it.id == stored.id }
        val target = if (defect == Defect.IGNORES_TENANT_WRITE) foreign ?: stored else stored
        val current = tx.memory().get(target) as Record? ?: return defect == Defect.RECORD_DELETE_ABSENT_TRUE
        val firstOnly = defect == Defect.RECORD_DELETE_EXPECTED_FIRST_ONLY
        val never = defect == Defect.RECORD_DELETE_MISSING_NEVER_MATCHES
        val stale = !matches(current, expected, firstOnly, never)
        if (stale && defect != Defect.DELETE_STALE_VERSION_ACCEPTED) return false
        val referenced = name == parentName && rows(tx, tenantId, childName, false).values
            .any { (it as Record).fields["parent"] == current.fields["id"] }
        if (referenced && defect != Defect.RECORD_FK_NOT_ENFORCED_ON_DELETE) {
            throw violation(childName, tables.childReference)
        }
        if (defect != Defect.DELETE_NOTHING) tx.memory().remove(target)
        return true
    }

    override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
        val name = tableOf(table, tenantId)
        val columns = orderColumns(name, query.index)
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        if (defect == Defect.RECORD_SCOPE_CHECK_AFTER_LOCK) {
            lockAll(tx, tenantId, name, selection(tx, tenantId, name, query, columns, ignoreTenant, false), query.lock)
        }
        tx.checkRecordScope(tenantId)
        val selected = selection(tx, tenantId, name, query, columns, ignoreTenant, forCount = false)
        val ordered = ordered(selected, columns, query)
        val behind = behind(ordered, columns, query)
        val page = if (defect == Defect.RECORD_LIMIT_IGNORED) behind else behind.take(query.limit)
        val shown = if (defect == Defect.RECORD_DESCENDING_LIMIT_BEFORE_REVERSE && query.descending) {
            ordered.reversed().take(query.limit).reversed()
        } else {
            page
        }
        lockAll(tx, tenantId, name, shown, query.lock)
        return RecordPage(shown, next(behind, shown, columns, query))
    }

    private fun lockAll(tx: Transaction, tenantId: TenantId?, table: String, records: List<Record>, lock: LockMode) =
        records.forEach { tx.memory().lock(key(tenantId, table, it.fields.getValue("id")!!), lock) }

    private fun selection(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        query: RecordQuery,
        columns: List<String>,
        ignoreTenant: Boolean,
        forCount: Boolean,
    ): List<Record> {
        val skipEquals = forCount && defect == Defect.RECORD_COUNT_IGNORES_EQUALS
        val firstOnly =
            defect == if (forCount) Defect.RECORD_COUNT_EQUALS_FIRST_ONLY else Defect.RECORD_FIND_EQUALS_FIRST_ONLY
        val named = if (firstOnly) query.equals.take(1) else query.equals
        return rows(tx, tenantId, table, ignoreTenant).values.map { it as Record }
            .filter { record ->
                skipEquals || named.withIndex().all { (index, value) ->
                    same(record.fields[columns[index]], value)
                }
            }
            .filter { record -> within(record, columns, query, forCount) }
            .filter { record ->
                !(forCount && defect == Defect.RECORD_COUNT_SKIPS_MISSING) || record.fields[columns[0]] != null
            }
    }

    private fun same(stored: RecordValue?, wanted: RecordValue?) = when {
        stored == null || wanted == null -> stored == wanted
        else -> fold(stored) == fold(wanted)
    }

    private fun within(record: Record, columns: List<String>, query: RecordQuery, forCount: Boolean): Boolean {
        val value = record.fields[columns.getOrNull(query.equals.size) ?: return true]
        val from = query.from.takeUnless {
            defect == Defect.RECORD_FROM_IGNORED || (forCount && defect == Defect.RECORD_COUNT_IGNORES_FROM)
        }
        val to = query.to.takeUnless {
            defect == Defect.IGNORES_TO_BOUND || (forCount && defect == Defect.RECORD_COUNT_IGNORES_TO)
        }
        if (value == null) {
            return (from == null || defect == Defect.RECORD_FROM_KEEPS_MISSING) &&
                (to == null || defect == Defect.RECORD_TO_KEEPS_MISSING)
        }
        return aboveFrom(value, from) && belowTo(value, to)
    }

    private fun aboveFrom(value: RecordValue, from: Bound?): Boolean {
        if (from == null) return true
        val inclusive = when (defect) {
            Defect.RECORD_FROM_ALWAYS_INCLUSIVE -> true
            Defect.RECORD_FROM_ALWAYS_EXCLUSIVE -> false
            else -> from.inclusive
        }
        return compare(value, from.value).let { it > 0 || (inclusive && it == 0) }
    }

    private fun belowTo(value: RecordValue, to: Bound?): Boolean {
        if (to == null) return true
        val inclusive = when (defect) {
            Defect.RECORD_TO_ALWAYS_INCLUSIVE -> true
            Defect.RECORD_TO_ALWAYS_EXCLUSIVE -> false
            else -> to.inclusive
        }
        return compare(value, to.value).let { it < 0 || (inclusive && it == 0) }
    }

    private fun compare(left: RecordValue, right: RecordValue): Int = when {
        left is TypedValue.Integer && right is TypedValue.Integer -> left.value.compareTo(right.value)
        left is TypedValue.Text && right is TypedValue.Text -> left.value.compareTo(right.value)
        else -> error("Werte verschiedener Art: $left, $right")
    }

    /** Aufsteigende Ordnung der Spalten, fehlende Werte zuletzt (SPEC-446 Nr. 3 f)). */
    private fun ascending(columns: List<String>) = Comparator<List<RecordValue?>> { left, right ->
        columns.indices.firstNotNullOfOrNull { index ->
            val a = left[index]
            val b = right[index]
            val missingFirst = if (defect == Defect.NULLS_FIRST) -1 else 1
            when {
                a == null && b == null -> null
                a == null -> missingFirst
                b == null -> -missingFirst
                else -> compare(a, b).takeIf { it != 0 }
            }
        } ?: 0
    }

    private fun position(record: Record, columns: List<String>): List<RecordValue?> = columns.map { record.fields[it] }

    /** Die Ordnung der Abfrage: aufsteigend oder, bei `descending`, umgekehrt. */
    private fun effective(columns: List<String>, descending: Boolean): Comparator<List<RecordValue?>> {
        val up = ascending(columns)
        return when {
            !descending || defect == Defect.RECORD_DESCENDING_IGNORED -> up
            defect == Defect.RECORD_DESCENDING_TIE_ASCENDING -> Comparator { left, right ->
                val head = columns.size - 1
                val first = up.compare(left.take(head) + listOf(null), right.take(head) + listOf(null))
                if (first != 0) -first else up.compare(left, right)
            }
            else -> up.reversed()
        }
    }

    private fun ordered(records: List<Record>, columns: List<String>, query: RecordQuery): List<Record> {
        val order = effective(columns, query.descending)
        return records.sortedWith { left, right -> order.compare(position(left, columns), position(right, columns)) }
    }

    private fun behind(ordered: List<Record>, columns: List<String>, query: RecordQuery): List<Record> {
        val cursor = query.after ?: return ordered
        if (defect == Defect.RECORD_AFTER_IGNORED) return ordered
        val order = effective(columns, query.descending && defect != Defect.RECORD_DESCENDING_AFTER_ASCENDING)
        return ordered.filter { record ->
            val compared = order.compare(position(record, columns), cursor.position)
            if (defect == Defect.RECORD_AFTER_INCLUSIVE) compared >= 0 else compared > 0
        }
    }

    private fun next(
        behind: List<Record>,
        page: List<Record>,
        columns: List<String>,
        query: RecordQuery,
    ): RecordCursor? {
        val more = behind.size > page.size
        return when {
            page.isEmpty() || defect == Defect.RECORD_NEXT_NEVER -> null
            defect == Defect.RECORD_NEXT_WHEN_FULL && page.size == query.limit ->
                RecordCursor(position(page.last(), columns))
            !more -> null
            defect == Defect.RECORD_NEXT_SKIPS_ONE -> RecordCursor(position(behind[page.size], columns))
            else -> RecordCursor(position(page.last(), columns))
        }
    }

    override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long {
        val name = tableOf(table, tenantId)
        val columns = orderColumns(name, query.index)
        tx.checkRecordScope(tenantId)
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        val selected = selection(tx, tenantId, name, query, columns, ignoreTenant, forCount = true)
        val ordered = ordered(selected, columns, query.copy(descending = false))
        val shown = when {
            defect == Defect.RECORD_COUNT_AFTER -> behind(ordered, columns, query.copy(descending = false))
            else -> ordered
        }
        val counted = if (defect == Defect.RECORD_COUNT_LIMITED) shown.take(query.limit) else shown
        if (defect == Defect.RECORD_COUNT_LOCKS) lockAll(tx, tenantId, name, counted, query.lock)
        return counted.size.toLong()
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        tx.checkScope(defect, tenantId)
        val ignoreTenant = defect == Defect.RECORD_ERASE_IGNORES_TENANT
        val tablesInOrder = when (defect) {
            Defect.RECORD_ERASE_PARENTS_FIRST -> listOf(parentName, childName)
            Defect.RECORD_ERASE_SKIPS_CHILD_TABLE -> listOf(parentName)
            else -> listOf(childName, parentName)
        }
        val victims = tablesInOrder.flatMap { name ->
            rows(tx, tenantId, name, ignoreTenant).keys.sortedBy { (it.id as Pair<*, *>).second.toString() + it.tenant }
        }
        val removed = if (defect == Defect.ERASE_IGNORES_LIMIT) victims else victims.take(limit)
        removed.forEach { tx.memory().remove(it) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else removed.size
    }
}
