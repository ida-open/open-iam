package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue

/**
 * Wie [RecordConstraints.checkUnique] prüft: [includeSelf] vergleicht auch mit dem eigenen Datensatz, [plain] prüft
 * die Indizes ohne `type: equality`, [changed] beschränkt auf Indizes über eine geänderte Spalte.
 */
internal data class UniqueCheck(val includeSelf: Boolean, val plain: Boolean, val changed: Set<String>?)

/** `required`, Verweise, Eindeutigkeit und Löschreihenfolge über die Tabellen aus [declarations]. */
internal class RecordConstraints(private val defect: Defect?, private val declarations: RecordDeclarations) {
    /** Vereint die Schreibweise eines `text`-Werts bei [Defect.CASE_INSENSITIVE] oder [caseless]. */
    fun fold(value: RecordValue, caseless: Boolean = false): RecordValue =
        if ((caseless || defect == Defect.CASE_INSENSITIVE) && value is TypedValue.Text) {
            TypedValue.Text(value.value.lowercase())
        } else {
            value
        }

    fun rows(tx: Transaction, tenantId: TenantId?, table: String, ignoreTenant: Boolean) =
        tx.memory().entries(MemoryRecordStore.KIND)
            .filterKeys { (ignoreTenant || it.tenant == tenantId?.value) && (it.id as Pair<*, *>).first == table }

    /** Jede Spalte mit `required` außerhalb des Schlüssels trägt einen Wert; der Name der Verletzung ist die Spalte. */
    fun checkRequired(tx: Transaction, table: RecordTable, record: Record, skipped: Boolean) {
        if (skipped) return
        val missing = table.columns.entries.firstOrNull { (name, column) ->
            column.required && name != MemoryRecordStore.TENANT && name !in table.key && record.fields[name] == null
        }
        if (missing != null) throw tx.aborting(RecordViolation(table.name, missing.key))
    }

    /** Ein Datensatz, auf den ein anderer desselben Mandanten verweist, bleibt stehen. */
    fun checkReferrers(tx: Transaction, tenantId: TenantId?, table: RecordTable, current: Record) {
        if (table.key.size != 1) return
        val own = current.fields[table.key[0]]
        for (referrer in declarations.tables.values) {
            for (reference in referrer.references.filter { it.target == table.name }) {
                val referenced = rows(tx, tenantId, referrer.name, false).values
                    .any { (it as Record).fields[reference.column] == own }
                if (referenced) throw tx.aborting(RecordViolation(referrer.name, reference.name))
            }
        }
    }

    /**
     * Ein Wert jedes eindeutigen Index kommt je Mandant einmal vor; ein Datensatz ohne Wert in einer seiner Spalten
     * kollidiert nicht.
     */
    fun checkUnique(
        tx: Transaction,
        tenantId: TenantId?,
        table: RecordTable,
        record: Record,
        self: Key,
        check: UniqueCheck,
    ) {
        for (index in table.indices.values.filter { it.unique }) {
            if (check.changed != null && index.columns.none { it in check.changed }) continue
            when {
                index.equality && defect != Defect.RECORD_EQUALITY_NOT_ENFORCED ->
                    checkIndex(tx, tenantId, table, index, record, self, false)
                !index.equality && check.plain -> checkIndex(tx, tenantId, table, index, record, self, check.includeSelf)
            }
        }
    }

    private fun checkIndex(
        tx: Transaction,
        tenantId: TenantId?,
        table: RecordTable,
        index: RecordIndex,
        record: Record,
        self: Key,
        includeSelf: Boolean,
    ) {
        val caseless = !index.equality && defect == Defect.RECORD_UNIQUE_CASE_INSENSITIVE
        fun valuesOf(row: Record) = index.columns.map { row.fields[it]?.let { value -> fold(value, caseless) } }
        val wanted = valuesOf(record)
        val missing = wanted.any { it == null }
        if (missing && (index.equality || !nullsCollide())) return
        val sameTransaction = missing && defect == Defect.RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH
        val clash = rows(tx, tenantId, table.name, defect == Defect.UNIQUE_ACROSS_TENANTS).any { (other, row) ->
            counts(tx, other, self, sameTransaction, includeSelf) && valuesOf(row as Record) == wanted
        }
        if (!clash) return
        val wrong = !index.equality && defect == Defect.RECORD_VIOLATION_WRONG_CONSTRAINT
        throw tx.aborting(RecordViolation(table.name, if (wrong) MemoryRecordStore.PRIMARY_KEY else index.name))
    }

    /** Ob der Datensatz [other] für den Vergleich mit [self] zählt. */
    private fun counts(tx: Transaction, other: Key, self: Key, sameTransaction: Boolean, includeSelf: Boolean): Boolean {
        val written = !sameTransaction || other in tx.memory().writes
        val another = includeSelf || other.id != self.id || other.tenant != self.tenant
        return written && another
    }

    /** Ob ein fehlender Wert mit einem anderen fehlenden kollidiert: je nach eingespielter Verletzung. */
    private fun nullsCollide() = when (defect) {
        Defect.RECORD_UNIQUE_NULLS_COLLIDE, Defect.RECORD_UNIQUE_NULLS_COLLIDE_IN_BATCH -> true
        else -> false
    }

    /** Die Mandantentabellen für `eraseTenant`: verweisende vor ihren Zielen, sonst nach Namen. */
    fun erasureOrder(): List<String> {
        val tenantTables = declarations.tables.values.filter { !it.installation }.sortedBy { it.name }
        val referrers = tenantTables.associateTo(HashMap()) { table ->
            table.name to tenantTables.count { other -> other.references.any { it.target == table.name } }
        }
        val order = ArrayList<String>()
        val pending = tenantTables.toMutableList()
        while (pending.isNotEmpty()) {
            val next = requireNotNull(pending.firstOrNull { referrers.getValue(it.name) == 0 }) {
                "Die Fremdschlüssel der Mandantentabellen bilden einen Zyklus"
            }
            pending.remove(next)
            order += next.name
            next.references.forEach { referrers[it.target] = referrers.getValue(it.target) - 1 }
        }
        return when (defect) {
            Defect.RECORD_ERASE_PARENTS_FIRST -> order.reversed()
            Defect.RECORD_ERASE_SKIPS_CHILD_TABLE ->
                order.filter { name -> declarations.tables.getValue(name).references.isEmpty() }
            else -> order
        }
    }
}

/** `equals`, Grenzen, Ordnung, `after` und `next` einer Abfrage über die Spalten [columns]. */
internal class RecordSelection(
    private val defect: Defect?,
    private val values: RecordValues,
    private val constraints: RecordConstraints,
    private val columns: List<String>,
) {
    fun select(rows: Map<Key, Any>, query: RecordQuery, forCount: Boolean): List<Record> {
        val skipEquals = forCount && defect == Defect.RECORD_COUNT_IGNORES_EQUALS
        val firstOnly =
            defect == if (forCount) Defect.RECORD_COUNT_EQUALS_FIRST_ONLY else Defect.RECORD_FIND_EQUALS_FIRST_ONLY
        val named = if (firstOnly) query.equals.take(1) else query.equals
        return rows.values.map { it as Record }
            .filter { record ->
                skipEquals || named.withIndex().all { (index, value) -> same(record.fields[columns[index]], value) }
            }
            .filter { record -> within(record, query, forCount) }
            .filter { record ->
                !(forCount && defect == Defect.RECORD_COUNT_SKIPS_MISSING) || record.fields[columns[0]] != null
            }
    }

    private fun same(stored: RecordValue?, wanted: RecordValue?) = when {
        stored == null || wanted == null -> stored == wanted
        else -> constraints.fold(stored) == constraints.fold(wanted)
    }

    private fun within(record: Record, query: RecordQuery, forCount: Boolean): Boolean {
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

    private fun compare(left: RecordValue, right: RecordValue) = values.compare(left, right)

    /** Aufsteigende Ordnung der Spalten, fehlende Werte zuletzt (SPEC-446 Nr. 3 f)). */
    private val ascending = Comparator<List<RecordValue?>> { left, right ->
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

    private fun position(record: Record): List<RecordValue?> = columns.map { record.fields[it] }

    /** Die Ordnung der Abfrage: aufsteigend oder, bei `descending`, umgekehrt. */
    private fun effective(descending: Boolean): Comparator<List<RecordValue?>> = when {
        !descending || defect == Defect.RECORD_DESCENDING_IGNORED -> ascending
        defect == Defect.RECORD_DESCENDING_TIE_ASCENDING -> Comparator { left, right ->
            val head = columns.size - 1
            val first = ascending.compare(left.take(head) + listOf(null), right.take(head) + listOf(null))
            if (first != 0) -first else ascending.compare(left, right)
        }
        else -> ascending.reversed()
    }

    fun ordered(records: List<Record>, query: RecordQuery): List<Record> {
        val order = effective(query.descending)
        return records.sortedWith { left, right -> order.compare(position(left), position(right)) }
    }

    fun behind(ordered: List<Record>, query: RecordQuery): List<Record> {
        val cursor = query.after ?: return ordered
        if (defect == Defect.RECORD_AFTER_IGNORED) return ordered
        val order = effective(query.descending && defect != Defect.RECORD_DESCENDING_AFTER_ASCENDING)
        return ordered.filter { record ->
            val compared = order.compare(position(record), cursor.position)
            if (defect == Defect.RECORD_AFTER_INCLUSIVE) compared >= 0 else compared > 0
        }
    }

    fun next(behind: List<Record>, page: List<Record>, query: RecordQuery): RecordCursor? {
        val more = behind.size > page.size
        return when {
            page.isEmpty() || defect == Defect.RECORD_NEXT_NEVER -> null
            defect == Defect.RECORD_NEXT_WHEN_FULL && page.size == query.limit -> RecordCursor(position(page.last()))
            !more -> null
            defect == Defect.RECORD_NEXT_SKIPS_ONE -> RecordCursor(position(behind[page.size]))
            else -> RecordCursor(position(page.last()))
        }
    }
}
