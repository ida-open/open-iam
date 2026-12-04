package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue

/** Constraint des Primärschlüssels in einer [RecordViolation] (SPEC-446 Nr. 3 g)). */
internal const val PRIMARY_KEY_CONSTRAINT = "primary_key"

/** Spalte, deren Fehlen die Tabelle `child` ablehnt (`required`); der Name der Verletzung ist der Spaltenname. */
internal const val CHILD_REQUIRED_COLUMN = "parent"

internal fun recText(value: String) = TypedValue.Text(value)

/** Datensatz der Tabelle `name`; eine nicht genannte Spalte hat keinen Wert. */
internal fun recRecord(
    id: String,
    grp: String? = null,
    rank: Long? = null,
    note: String? = null,
    code: String? = null,
) = Record(
    listOfNotNull(
        "id" to recText(id),
        grp?.let { "grp" to recText(it) },
        rank?.let { "rank" to TypedValue.Integer(it) },
        note?.let { "note" to recText(it) },
        code?.let { "code" to recText(it) },
    ).toMap(),
)

/** Datensatz der Tabelle `child`; ohne [parent] fehlt die `required`-Spalte. */
internal fun recChild(id: String, parent: String?) =
    Record(listOfNotNull("id" to recText(id), parent?.let { CHILD_REQUIRED_COLUMN to recText(it) }).toMap())

internal fun recNote(value: String?) = Record(mapOf("note" to value?.let(::recText)))

/** Ein fehlender Wert gleicht einem `null` (SPEC-446 Nr. 3 e)); verglichen wird allein, was gesetzt ist. */
internal fun Record?.set() = this?.fields?.filterValues { it != null }

internal fun RecordStoreSubject.getRecord(tenantId: TenantId, id: String, tableName: String = table.name) =
    unitOfWork.read(tenantId) { tx -> store.get(tx, tenantId, tableName, listOf(recText(id)), LockMode.NONE) }.set()

internal fun RecordStoreSubject.page(tenantId: TenantId, query: RecordQuery, tableName: String = table.name) =
    unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, tableName, query) }

internal fun RecordStoreSubject.idsOf(page: RecordPage) =
    page.records.map { (it.fields["id"] as TypedValue.Text).value }

internal fun RecordStoreSubject.find(tenantId: TenantId, query: RecordQuery, tableName: String = table.name) =
    idsOf(page(tenantId, query, tableName))

internal fun RecordStoreSubject.count(tenantId: TenantId, query: RecordQuery, tableName: String = table.name) =
    unitOfWork.read(tenantId) { tx -> store.count(tx, tenantId, tableName, query) }

internal fun RecordStoreSubject.insert(tenantId: TenantId, vararg records: Record) =
    unitOfWork.inTenant(tenantId) { tx -> records.forEach { store.insert(tx, tenantId, table.name, it) } }

internal fun RecordStoreSubject.insertChildren(tenantId: TenantId, vararg records: Record) =
    unitOfWork.inTenant(tenantId) { tx -> records.forEach { store.insert(tx, tenantId, table.childName, it) } }

/** Abfrage über den Index `(grp, rank)`; `equals` nennt die ersten Spalten, ein `null` einen fehlenden Wert. */
internal fun RecordStoreSubject.index(
    vararg equals: String?,
    from: Bound? = null,
    to: Bound? = null,
    descending: Boolean = false,
    after: RecordCursor? = null,
    limit: Int = 100,
    lock: LockMode = LockMode.NONE,
) = RecordQuery(
    table.indexName, equals.map { value -> value?.let(::recText) }, from, to, descending, after, limit, lock,
)

/** Abfrage über den Primärschlüssel; `equals` nennt die Kennung. */
internal fun primary(
    vararg equals: String,
    descending: Boolean = false,
    after: RecordCursor? = null,
    limit: Int = 100,
) = RecordQuery(null, equals.map(::recText), null, null, descending, after, limit)

/** Abfrage über den eindeutigen Index auf `code`. */
internal fun RecordStoreSubject.unique(vararg equals: String?, limit: Int = 100) =
    RecordQuery(table.uniqueIndexName, equals.map { value -> value?.let(::recText) }, limit = limit)

/** Alle Seiten der Abfrage, in der Reihenfolge der Seiten; jede Seite mit der Kennung der Datensätze und `next`. */
internal fun RecordStoreSubject.pages(tenantId: TenantId, first: RecordQuery, limitSteps: Int = 50): List<RecordPage> {
    val pages = ArrayList<RecordPage>()
    var query = first
    while (true) {
        val current = page(tenantId, query)
        pages += current
        oracle(pages.size <= limitSteps) { "die Seiten der Abfrage enden nicht (next steht immer)" }
        query = query.copy(after = current.next ?: return pages)
    }
}

/**
 * Der Schreibaufruf endet mit einer [RecordViolation] der Tabelle [tableName] und dem Constraint [constraint]; ihre
 * Meldung nennt keinen der [forbidden] Werte (SPEC-446 Nr. 3 g)). Die Transaktion rollt zurück.
 */
internal fun RecordStoreSubject.expectViolation(
    what: String,
    tableName: String?,
    constraint: String,
    forbidden: List<String> = emptyList(),
    call: (Transaction) -> Unit,
) {
    val failure = runCatching { unitOfWork.execute(TransactionScope.Tenant(ContractTenants.A), call) }.exceptionOrNull()
    oracle(failure is RecordViolation) {
        "$what: " + (failure?.let { "Ausnahme ${it::class.java.simpleName} statt RecordViolation" } ?: "kein Fehler")
    }
    val violation = failure as RecordViolation
    oracle(tableName == null || violation.table == tableName) {
        "$what: RecordViolation nennt die Tabelle ${violation.table}, erwartet $tableName"
    }
    oracle(violation.constraint == constraint) {
        "$what: RecordViolation nennt den Constraint ${violation.constraint}, erwartet $constraint"
    }
    oracle(forbidden.none { violation.message.orEmpty().contains(it) }) {
        "$what: die Meldung nennt einen fremden Wert"
    }
}

/**
 * Die Frist eines Halters, der warten muss, solange die Gegenseite eine Frist lang beobachtet: länger als diese, damit
 * der Halter die Sperre nicht schon beim Ablauf der Frist der Gegenseite abgibt.
 */
internal fun ContractTiming.holding() = copy(deadline = deadline.multipliedBy(HOLD_FACTOR))

private const val HOLD_FACTOR = 3L
