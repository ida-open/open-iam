package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue

/**
 * `RecordStore` im Speicher über die Tabellen aus [declarations] (SPEC-446 Nr. 2): Primärschlüssel aus einer oder
 * mehreren Spalten oder allein aus `tenant_id` (leerer `key`, ein Satz je Mandant), Indizes ohne und mit
 * Eindeutigkeit, eindeutige Indizes `type: equality`, Fremdschlüssel mit `restrict`, `required` und `max_length`; Werte
 * nach [RecordValues]. Eine andere Tabelle weist jede Operation mit einer `IllegalArgumentException` ab, ebenso einen
 * nicht deklarierten Index, eine fremde Spalte und einen Wert falschen Typs. Ein Index `type: equality` dient keiner
 * Abfrage. `eraseTenant` leert die Mandantentabellen, verweisende vor den Tabellen, auf die sie verweisen.
 */
class MemoryRecordStore private constructor(
    private val defect: Defect?,
    private val declarations: RecordDeclarations,
    private val manifest: Boolean,
) : RecordStore {
    constructor(defect: Defect?, declarations: RecordDeclarations) : this(defect, declarations, false)
    private val values = RecordValues(defect)
    private val constraints = RecordConstraints(defect, declarations)

    private fun tableOf(name: String, tenantId: TenantId?): RecordTable {
        if ((name in ManifestTables.reserved) != manifest) throw ScopeViolation()
        if (name.startsWith(INSTALLATION_PREFIX) != (tenantId == null)) throw ScopeViolation()
        if (tenantId == null && defect == Defect.RECORD_REJECTS_INSTALLATION) throw ScopeViolation()
        val table = declarations.tables[name]
        if (tenantId == null && table == null) throw ScopeViolation()
        return requireNotNull(table) { "Tabelle nicht deklariert: $name" }
    }

    private fun Transaction.checkRecordScope(tenantId: TenantId?) {
        if (tenantId != null) checkScope(defect, tenantId)
    }

    private fun Record.checkColumns(table: RecordTable) = fields.keys.forEach {
        require(it in table.columns && it != TENANT) { "Spalte nicht deklariert: ${table.name}.$it" }
    }

    /** Die Speicherform des Schlüssels; [caseless] vereint die Schreibweise eines `text`-Werts. */
    private fun keyOf(table: RecordTable, key: List<RecordValue?>, caseless: Boolean = false): List<RecordValue> {
        require(key.size == table.key.size) { "Schlüssel passt nicht zur Tabelle ${table.name}" }
        val stored = table.key.zip(key).map { (column, value) ->
            constraints.fold(requireNotNull(values.stored(table.columns.getValue(column), value)), caseless)
        }
        return if (defect == Defect.RECORD_KEY_FIRST_COLUMN_ONLY) stored.take(1) else stored
    }

    private fun stored(tenantId: TenantId?, table: RecordTable, key: List<RecordValue?>, caseless: Boolean = false) =
        Key(KIND, tenantId?.value, table.name to keyOf(table, key, caseless))

    private fun keyValues(table: RecordTable, record: Record) = table.key.map { record.fields[it] }

    override fun get(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        lock: LockMode,
    ): Record? {
        val declared = tableOf(table, tenantId)
        val stored = stored(tenantId, declared, key)
        if (defect == Defect.RECORD_SCOPE_CHECK_AFTER_LOCK) tx.memory().lock(stored, lock)
        tx.checkRecordScope(tenantId)
        tx.memory().lock(stored, lock)
        val foreign = defect == Defect.IGNORES_TENANT_READ ||
            (defect == Defect.RECORD_SINGLE_READS_OTHER_TENANT && declared.key.isEmpty())
        val own = tx.memory().get(stored) as Record?
        if (!foreign || (own != null && defect != Defect.IGNORES_TENANT_READ)) return own?.let { shown(declared, it) }
        return constraints.rows(tx, tenantId, declared.name, true).entries
            .firstOrNull { it.key.id == stored.id }?.value as Record?
    }

    /** [record], wie `get` ihn liefert; allein eine Verletzung an fehlenden, leeren und Null-Werten ändert ihn. */
    private fun shown(table: RecordTable, record: Record): Record {
        val (type, absent, present) = when (defect) {
            Defect.RECORD_JSON_ABSENT_READS_EMPTY -> Triple(RecordColumnType.JSON, null, RecordValue.Json("[]"))
            Defect.RECORD_JSON_EMPTY_READS_ABSENT -> Triple(RecordColumnType.JSON, RecordValue.Json("[]"), null)
            Defect.RECORD_INTEGER_ABSENT_READS_ZERO -> Triple(RecordColumnType.BIGINTEGER, null, TypedValue.Integer(0))
            Defect.RECORD_INTEGER_ZERO_READS_ABSENT -> Triple(RecordColumnType.BIGINTEGER, TypedValue.Integer(0), null)
            else -> return record
        }
        val columns = table.columns.filterValues { it.type == type && !it.required }.keys
        return Record(record.fields + columns.filter { record.fields[it] == absent }.associateWith { present })
    }

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        tx.checkRecordScope(tenantId)
        write(tx, tenantId, tableOf(table, tenantId), record, ifAbsent = false)
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
        tx.checkRecordScope(tenantId)
        return write(tx, tenantId, tableOf(table, tenantId), record, ifAbsent = true)
    }

    /** Die Speicherform des Datensatzes: jede genannte Spalte nach ihrem Typ und `max_length`. */
    private fun written(table: RecordTable, record: Record): Record {
        record.checkColumns(table)
        return Record(
            record.fields.mapValues { (name, value) -> values.written(name, table.columns.getValue(name), value) },
        )
    }

    /** Legt den Datensatz an; `false` nur bei `ifAbsent` und belegtem Primärschlüssel. */
    private fun write(
        tx: Transaction,
        tenantId: TenantId?,
        table: RecordTable,
        given: Record,
        ifAbsent: Boolean,
    ): Boolean {
        val record = written(table, given)
        val key = keyValues(table, record)
        key.forEach { requireNotNull(it) { "Datensatz ohne Primärschlüssel" } }
        val caseless = ifAbsent && defect == Defect.RECORD_INSERT_IF_ABSENT_CASE_INSENSITIVE
        val wanted = keyOf(table, key, caseless)
        val ignoreTenant = defect == Defect.UNIQUE_ACROSS_TENANTS
        val secondAccepted = defect == Defect.RECORD_SINGLE_SECOND_ACCEPTED && table.key.isEmpty()
        val taken = !secondAccepted && constraints.rows(tx, tenantId, table.name, ignoreTenant).keys.any { other ->
            ((other.id as Pair<*, *>).second as List<*>).map { constraints.fold(it as RecordValue, caseless) } == wanted
        }
        val self = stored(tenantId, table, key)
        if (taken) return occupied(tx, table, record, stored(tenantId, table, key, caseless), self, ifAbsent)
        constraints.checkRequired(tx, table, record, defect == Defect.RECORD_REQUIRED_NOT_ENFORCED_ON_INSERT)
        if (defect != Defect.RECORD_FK_NOT_ENFORCED_ON_INSERT) checkReferences(tx, tenantId, table, record)
        val unchecked = defect == Defect.RECORD_UNIQUE_NOT_ENFORCED_ON_INSERT ||
            (ifAbsent && defect == Defect.RECORD_INSERT_IF_ABSENT_IGNORES_UNIQUE)
        constraints.checkUnique(tx, tenantId, table, record, self, UniqueCheck(false, !unchecked, null))
        tx.memory().put(self, record)
        return true
    }

    private fun occupied(
        tx: Transaction,
        table: RecordTable,
        record: Record,
        stored: Key,
        self: Key,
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
        if (defect != Defect.RECORD_PK_NOT_ENFORCED) throw tx.aborting(RecordViolation(table.name, PRIMARY_KEY))
        tx.memory().put(self, record)
        return true
    }

    /** Jeder Fremdschlüssel mit Wert trifft einen Datensatz desselben Mandanten. */
    private fun checkReferences(tx: Transaction, tenantId: TenantId?, table: RecordTable, record: Record) {
        for (reference in table.references) {
            val value = record.fields[reference.column] ?: continue
            val target = declarations.tables.getValue(reference.target)
            if (tx.memory().get(stored(tenantId, target, listOf(value))) == null) {
                throw tx.aborting(RecordViolation(table.name, reference.name))
            }
        }
    }

    /** Jede Spalte aus [expected] trägt ihren Wert; [gap] trifft allein mit einer Verletzung einen anderen Stand. */
    private fun matches(
        table: RecordTable,
        current: Record,
        expected: Record,
        firstOnly: Boolean,
        never: Boolean,
        gap: (Defect?, RecordValue?, RecordValue?) -> Boolean,
    ) = (if (firstOnly) expected.fields.entries.take(1) else expected.fields.entries).all { (column, value) ->
        val wanted = values.stored(table.columns.getValue(column), value)
        val found = current.fields[column]
        (wanted != null || !never) && (found == wanted || gap(defect, wanted, found))
    }

    /** Der Datensatz unter [key], bei [Defect.IGNORES_TENANT_WRITE] auch der eines anderen Mandanten. */
    private fun target(tx: Transaction, tenantId: TenantId?, table: RecordTable, key: List<RecordValue>): Key {
        val stored = stored(tenantId, table, key)
        if (defect != Defect.IGNORES_TENANT_WRITE) return stored
        return constraints.rows(tx, tenantId, table.name, true).keys.firstOrNull { it.id == stored.id } ?: stored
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
        val declared = tableOf(table, tenantId)
        expected.checkColumns(declared)
        val changed = written(declared, changes)
        require(changed.fields.isNotEmpty() && changed.fields.keys.none { it in declared.key }) {
            "Änderung am Schlüssel"
        }
        val target = target(tx, tenantId, declared, key)
        val current = tx.memory().get(target) as Record?
            ?: if (defect == Defect.UPDATE_CREATES_RECORD) Record(emptyMap()) else return false
        val firstOnly = defect == Defect.RECORD_UPDATE_EXPECTED_FIRST_ONLY
        val never = defect == Defect.RECORD_UPDATE_MISSING_NEVER_MATCHES
        val stale = !matches(declared, current, expected, firstOnly, never, RecordGaps::updateMatches)
        if (stale && defect != Defect.STALE_VERSION_ACCEPTED) return false
        val merged = current.fields.toMutableMap()
        changed.fields.forEach { (column, given) ->
            val value = RecordGaps.updated(defect, declared.columns.getValue(column), given)
            if (value == null) merged.remove(column) else merged[column] = value
        }
        val record = Record(merged)
        constraints.checkRequired(tx, declared, record, defect == Defect.RECORD_REQUIRED_NOT_ENFORCED_ON_UPDATE)
        if (defect != Defect.RECORD_FK_NOT_ENFORCED_ON_UPDATE) checkReferences(tx, tenantId, declared, record)
        val check = UniqueCheck(
            includeSelf = defect == Defect.RECORD_UNIQUE_COLLIDES_WITH_SELF,
            plain = defect != Defect.RECORD_UNIQUE_NOT_ENFORCED_ON_UPDATE,
            changed = changed.fields.keys,
        )
        constraints.checkUnique(tx, tenantId, declared, record, target, check)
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
        val declared = tableOf(table, tenantId)
        expected.checkColumns(declared)
        val target = target(tx, tenantId, declared, key)
        val current = tx.memory().get(target) as Record? ?: return defect == Defect.RECORD_DELETE_ABSENT_TRUE
        val firstOnly = defect == Defect.RECORD_DELETE_EXPECTED_FIRST_ONLY
        val never = defect == Defect.RECORD_DELETE_MISSING_NEVER_MATCHES
        val stale = !matches(declared, current, expected, firstOnly, never, RecordGaps::deleteMatches)
        if (stale && defect != Defect.DELETE_STALE_VERSION_ACCEPTED) return false
        if (defect != Defect.RECORD_FK_NOT_ENFORCED_ON_DELETE) constraints.checkReferrers(tx, tenantId, declared, current)
        if (defect != Defect.DELETE_NOTHING) tx.memory().remove(target)
        return true
    }

    /** Die Spalten der Ordnung: die des Index, dann die noch nicht genannten des Primärschlüssels. */
    private fun orderColumns(table: RecordTable, query: RecordQuery): List<String> {
        val indexed = when (val name = query.index) {
            null -> table.key
            else -> {
                val index = requireNotNull(table.indices[name]) { "Index nicht deklariert: ${table.name}.$name" }
                require(!index.equality) { "Ein Index type: equality dient keiner Abfrage: $name" }
                index.columns
            }
        }
        val bounded = query.equals.size + (if (query.from != null || query.to != null) 1 else 0)
        require(bounded <= indexed.size) { "Abfrage nennt mehr Spalten als der Index" }
        return (indexed + table.key).distinct()
    }

    /** Die Abfrage mit den Speicherformen ihrer Werte. */
    private fun prepared(table: RecordTable, query: RecordQuery, columns: List<String>): RecordQuery {
        fun column(index: Int) = table.columns.getValue(columns[index])
        fun bound(bound: Bound?) =
            bound?.let { Bound(requireNotNull(values.stored(column(query.equals.size), it.value)), it.inclusive) }
        val equals = query.equals.mapIndexed { index, value -> values.stored(column(index), value) }
        val after = query.after?.let { cursor ->
            require(cursor.position.size == columns.size) { "Cursor gehört zu einer anderen Abfrage" }
            RecordCursor(cursor.position.mapIndexed { index, value -> values.stored(column(index), value) })
        }
        return query.copy(equals = equals, from = bound(query.from), to = bound(query.to), after = after)
    }

    override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
        val declared = tableOf(table, tenantId)
        val columns = orderColumns(declared, query)
        val prepared = prepared(declared, query, columns)
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        val view = RecordSelection(defect, values, constraints, columns)
        if (defect == Defect.RECORD_SCOPE_CHECK_AFTER_LOCK) {
            val early = view.select(constraints.rows(tx, tenantId, declared.name, ignoreTenant), prepared, false)
            lockAll(tx, tenantId, declared, early, query.lock)
        }
        tx.checkRecordScope(tenantId)
        val selected = view.select(constraints.rows(tx, tenantId, declared.name, ignoreTenant), prepared, false)
        val ordered = view.ordered(selected, prepared)
        val behind = view.behind(ordered, prepared)
        val page = if (defect == Defect.RECORD_LIMIT_IGNORED) behind else behind.take(query.limit)
        val shown = if (defect == Defect.RECORD_DESCENDING_LIMIT_BEFORE_REVERSE && query.descending) {
            ordered.reversed().take(query.limit).reversed()
        } else {
            page
        }
        lockAll(tx, tenantId, declared, shown, query.lock)
        return RecordPage(shown, view.next(behind, shown, prepared))
    }

    private fun lockAll(tx: Transaction, tenantId: TenantId?, table: RecordTable, records: List<Record>, lock: LockMode) =
        records.forEach { tx.memory().lock(stored(tenantId, table, keyValues(table, it)), lock) }

    override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long {
        val declared = tableOf(table, tenantId)
        val columns = orderColumns(declared, query)
        val prepared = prepared(declared, query, columns).copy(descending = false)
        tx.checkRecordScope(tenantId)
        val ignoreTenant = defect == Defect.IGNORES_TENANT_SELECTION
        val view = RecordSelection(defect, values, constraints, columns)
        val selected = view.select(constraints.rows(tx, tenantId, declared.name, ignoreTenant), prepared, true)
        val ordered = view.ordered(selected, prepared)
        val shown = if (defect == Defect.RECORD_COUNT_AFTER) view.behind(ordered, prepared) else ordered
        val counted = if (defect == Defect.RECORD_COUNT_LIMITED) shown.take(query.limit) else shown
        if (defect == Defect.RECORD_COUNT_LOCKS) lockAll(tx, tenantId, declared, counted, query.lock)
        return counted.size.toLong()
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        tx.checkScope(defect, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val ignoreTenant = defect == Defect.RECORD_ERASE_IGNORES_TENANT
        val victims = constraints.erasureOrder().flatMap { name ->
            constraints.rows(tx, tenantId, name, ignoreTenant).keys
                .sortedBy { (it.id as Pair<*, *>).second.toString() + it.tenant }
        }
        val removed = if (defect == Defect.ERASE_IGNORES_LIMIT) victims else victims.take(limit)
        removed.forEach { tx.memory().remove(it) }
        return if (defect == Defect.ERASE_COUNT_IS_LIMIT) limit else removed.size
    }

    internal companion object {
        fun manifest(declarations: RecordDeclarations): MemoryRecordStore =
            MemoryRecordStore(null, declarations, true)

        const val KIND = "record"
        const val TENANT = "tenant_id"
        const val PRIMARY_KEY = "primary_key"
        const val INSTALLATION_PREFIX = "blf_installation_"
    }
}
