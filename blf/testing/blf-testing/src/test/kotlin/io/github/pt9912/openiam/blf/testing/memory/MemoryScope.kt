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
