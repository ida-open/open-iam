package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import java.time.Instant
import java.util.UUID

/*
 * Hilfen der Fälle von `ObjectStore`: lesen den Zustand eines Mandanten über die Operationen des Ports.
 */

internal const val OBJECT_LIMIT = 100
internal const val MAX_PAGE_CALLS = 20
internal val OBJECT_OLDEST: Instant = Instant.parse("2026-12-01T08:00:00Z")

internal fun ObjectStoreSubject.find(tenantId: TenantId, id: UUID) =
    unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, STORE_OBJECT_TYPE, id, false) }

internal fun ObjectStoreSubject.versions(tenantId: TenantId, id: UUID) =
    unitOfWork.read(tenantId) { tx -> store.versions(tx, tenantId, STORE_OBJECT_TYPE, id) }

internal fun ObjectStoreSubject.page(tenantId: TenantId, after: UUID?, limit: Int) =
    unitOfWork.read(tenantId) { tx -> store.page(tx, tenantId, STORE_OBJECT_TYPE, after, limit) }

internal fun ObjectStoreSubject.pending(tenantId: TenantId, limit: Int = OBJECT_LIMIT) =
    unitOfWork.read(tenantId) { tx -> store.pendingDeletions(tx, tenantId, limit) }

internal fun ObjectStoreSubject.pendingCount(tenantId: TenantId) =
    unitOfWork.read(tenantId) { tx -> store.countPendingDeletions(tx, tenantId) }

internal fun ObjectStoreSubject.byForm(tenantId: TenantId, after: UUID?, limit: Int, vararg forms: String) =
    byFormValues(tenantId, FORM_ATTRIBUTE, after, limit, forms.map { TypedValue.Text(it) })

internal fun ObjectStoreSubject.byFormValues(
    tenantId: TenantId,
    attributeId: String,
    after: UUID?,
    limit: Int,
    values: List<TypedValue>,
) = unitOfWork.read(tenantId) { tx ->
    store.pageByValue(tx, tenantId, STORE_OBJECT_TYPE, attributeId, ValueMatch.FORM_TABLE, values, after, limit)
}

internal fun ObjectStoreSubject.byForm(tenantId: TenantId, vararg forms: String) =
    byForm(tenantId, null, OBJECT_LIMIT, *forms)

internal fun ObjectStoreSubject.byColumn(
    tenantId: TenantId,
    after: UUID?,
    limit: Int,
    attribute: String,
    value: String,
) =
    unitOfWork.read(tenantId) { tx ->
        store.pageByValue(
            tx, tenantId, STORE_OBJECT_TYPE, attribute, ValueMatch.COLUMN, listOf(TypedValue.Text(value)), after, limit,
        )
    }

internal fun ObjectStoreSubject.insert(
    tenantId: TenantId,
    id: UUID,
    name: String,
    code: String? = null,
    vararg forms: String,
) {
    val given = formsOf(*forms.map { contractForm(KEY_ONE, it) }.toTypedArray())
    unitOfWork.inTenant(tenantId) { tx ->
        store.insertFixture(tx, tenantId, contractObjectWith(id, 1, name, code, tenantId).carrying(given), given)
    }
}

/**
 * Zahl der Gleichheitsformen von [keyId] an [attributeId], die des geltenden Stands und die je Wert abgelegten zusammen
 * (SPEC-441 Nr. 4 d)): was `removeForms` in einer Transaktion nennt, die danach abbricht.
 */
internal fun ObjectStoreSubject.countForms(
    tenantId: TenantId, keyId: String, attributeId: String = FORM_ATTRIBUTE,
): Int {
    var count = 0
    unitOfWork.abortAfter(TransactionScope.Tenant(tenantId)) { tx ->
        count = store.removeForms(tx, tenantId, STORE_OBJECT_TYPE, attributeId, keyId, OBJECT_LIMIT)
    }
    return count
}

internal fun entries(vararg ids: UUID, version: Long = 1) = ids.map { ObjectEntry(it, version) }

internal fun unsigned(ids: List<UUID>) = ids.sortedWith { left, right ->
    val high = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
    if (high != 0) high else java.lang.Long.compareUnsigned(left.leastSignificantBits, right.leastSignificantBits)
}

/** Sammelt `page` ab `after = null` in Seiten zu [size], bis eine leer ist; keine Seite hat mehr als [size]. */
internal fun ObjectStoreSubject.collect(tenantId: TenantId, size: Int, fetch: (UUID?, Int) -> List<ObjectEntry>) =
    buildList {
        var after: UUID? = null
        repeat(MAX_PAGE_CALLS) {
            val next = fetch(after, size)
            oracle(next.size <= size) { "eine Seite mit limit $size trägt ${next.size} Einträge ($tenantId)" }
            if (next.isEmpty()) return@buildList
            addAll(next)
            after = next.last().id
        }
        throw ContractViolation("die Seiten enden nicht nach $MAX_PAGE_CALLS Abrufen ($tenantId)")
    }

/** Ruft `eraseTenant` mit [limit], bis es 0 nennt; jede Zahl ist höchstens [limit]. */
internal fun ObjectStoreSubject.drain(tenantId: TenantId, limit: Int): List<Int> = buildList {
    repeat(MAX_PAGE_CALLS) {
        val erased = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            store.eraseTenant(tx, tenantId, limit)
        }
        oracle(erased <= limit) { "eraseTenant mit limit $limit nannte $erased" }
        add(erased)
        if (erased == 0) return@buildList
    }
    throw ContractViolation("eraseTenant nennt nach $MAX_PAGE_CALLS Aufrufen weiter Datensätze")
}

/**
 * Der Zustand eines Mandanten nach den Kennungen [ids] und den Formen [forms], wie ihn die lesenden Operationen zeigen;
 * [formCounts] nennt die Formen unter [KEY_ONE] und [KEY_TWO] nach [countForms].
 */
internal data class Stand(
    val objects: List<Any?>,
    val versions: List<Any>,
    val page: List<ObjectEntry>,
    val forms: List<ObjectEntry>,
    val pending: List<DeletionEntry>,
    val formCounts: List<Int>,
)

internal fun ObjectStoreSubject.stand(tenantId: TenantId, ids: List<UUID>, forms: List<String>) = Stand(
    ids.map { find(tenantId, it) }, ids.map { versions(tenantId, it) }, page(tenantId, null, OBJECT_LIMIT),
    byForm(tenantId, *forms.toTypedArray()), pending(tenantId),
    listOf(KEY_ONE, KEY_TWO).map { countForms(tenantId, it) },
)


internal fun ObjectInstance.name() = (properties["name"] as TypedValue.Text).value
