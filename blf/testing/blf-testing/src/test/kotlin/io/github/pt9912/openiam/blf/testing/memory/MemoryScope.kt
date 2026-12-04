package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

/**
 * Ein mandantengebundener Speicher nimmt im Geltungsraum `TENANT(t)` allein `tenantId` = `t`; im Geltungsraum
 * `INSTALLATION` prüft er nicht (SPEC-441 Nr. 3 f)).
 */
internal fun Transaction.requireScope(tenantId: TenantId) {
    val own = scope
    if (own is TransactionScope.Tenant && own.tenantId != tenantId) throw ScopeViolation()
}

/** Der Geltungsraum [scope] einer Kettenoperation passt zur Transaktion: in `TENANT(t)` allein `TENANT(t)`. */
internal fun Transaction.requireChainScope(scope: TransactionScope) {
    val own = this.scope
    if (own is TransactionScope.Tenant && own != scope) throw ScopeViolation()
}

/** Ordnung einer Kennung: vorzeichenlose Folge ihrer 16 Bytes (SPEC-441 Nr. 4 e)). */
internal val unsignedUuidOrder = Comparator<UUID> { left, right ->
    val high = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
    if (high != 0) high else java.lang.Long.compareUnsigned(left.leastSignificantBits, right.leastSignificantBits)
}

/** Wie [requireScope], mit der eingespielten Verletzung [Defect.SCOPE_NOT_CHECKED] (keine Prüfung). */
internal fun Transaction.checkScope(defect: Defect?, tenantId: TenantId) {
    if (defect != Defect.SCOPE_NOT_CHECKED) requireScope(tenantId)
}

/** Ein Datensatz mit eigenem Mandanten gleicht dem des Aufrufs, in jedem Geltungsraum (SPEC-441 Nr. 2 g) (3)). */
internal fun checkArgumentTenant(defect: Defect?, tenantId: TenantId, own: TenantId) {
    if (defect != Defect.ARGUMENT_TENANT_IGNORED && own != tenantId) throw ScopeViolation()
}

/** Ordnung einer Kennung mit der eingespielten Verletzung [Defect.PAGE_ORDER_SIGNED] (mit Vorzeichen). */
internal fun uuidOrder(defect: Defect?): Comparator<UUID> =
    if (defect == Defect.PAGE_ORDER_SIGNED) Comparator { left, right -> left.compareTo(right) } else unsignedUuidOrder

/** Die eingespielten Verletzungen einer Seitenabfrage: `after` ignoriert, `after` eingeschlossen, `limit` ignoriert. */
internal class Paging(val ignoresAfter: Defect, val inclusive: Defect, val ignoresLimit: Defect)

/** Die Seitenabfragen von `list` und `unsent`. */
internal val LIST_PAGING = Paging(Defect.PAGE_IGNORES_AFTER, Defect.PAGE_AFTER_INCLUSIVE, Defect.PAGE_IGNORES_LIMIT)

/**
 * Eine Seite hinter [after] in der Ordnung [order] der Stelle `key`, höchstens [limit]; die eingespielten Verletzungen
 * von [paging] brechen genau eine Zusage.
 */
internal fun <T, K> List<T>.pageAfter(
    key: (T) -> K,
    order: Comparator<K>,
    after: K?,
    limit: Int,
    defect: Defect?,
    paging: Paging = LIST_PAGING,
): List<T> {
    val sorted = sortedWith { left, right -> order.compare(key(left), key(right)) }
    val behind = when {
        after == null || defect == paging.ignoresAfter -> sorted
        defect == paging.inclusive -> sorted.filter { order.compare(key(it), after) >= 0 }
        else -> sorted.filter { order.compare(key(it), after) > 0 }
    }
    return if (defect == paging.ignoresLimit) behind else behind.take(limit)
}

private fun <T> missingFirst(defect: Defect?, left: T?, right: T?, both: (T, T) -> Int): Int {
    val last = if (defect == Defect.KEY_MISSING_LAST) -1 else 1
    return when {
        left == null && right == null -> 0
        left == null -> -last
        right == null -> last
        else -> both(left, right)
    }
}

/** Ordnung eines Textes im Schlüssel: Bytefolge in UTF-8, ein fehlender Text vor jedem Wert (SPEC-441 Nr. 6 e)). */
internal fun keyText(defect: Defect?, left: String?, right: String?): Int = missingFirst(defect, left, right) { l, r ->
    if (defect == Defect.KEY_TEXT_ORDER_UTF16) {
        l.compareTo(r)
    } else {
        val a = l.toByteArray(Charsets.UTF_8)
        val b = r.toByteArray(Charsets.UTF_8)
        val common = (0 until minOf(a.size, b.size)).firstOrNull { a[it] != b[it] }
        if (common != null) (a[common].toInt() and 0xff) - (b[common].toInt() and 0xff) else a.size - b.size
    }
}

/** Ordnung einer Kennung im Schlüssel, eine fehlende vor jeder Kennung. */
internal fun keyId(defect: Defect?, left: UUID?, right: UUID?): Int =
    missingFirst(defect, left, right) { l, r -> uuidOrder(defect).compare(l, r) }
