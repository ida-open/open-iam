package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

internal fun requireAccessScope(tx: Transaction, tenantId: TenantId) {
    if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
}

internal fun ObjectStoreReads.hasIdentity(tx: Transaction, tenantId: TenantId, identityId: UUID): Boolean =
    find(tx, tenantId, AssignmentGate.IDENTITY, identityId, forUpdate = false) != null

internal fun ObjectStoreReads.role(tx: Transaction, tenantId: TenantId, roleId: String): ObjectInstance? {
    val id = try {
        UUID.fromString(roleId).takeIf { it.toString() == roleId }
    } catch (_: IllegalArgumentException) {
        null
    }
    return id?.let { find(tx, tenantId, AssignmentGate.ROLE, it, forUpdate = false) }
}

internal fun RecordStore.accessRows(
    tx: Transaction, tenantId: TenantId, table: String, index: String? = null, identityId: UUID? = null,
): Sequence<Record> = sequence {
    val identity = listOfNotNull(identityId?.let { TypedValue.Text(it.toString()) })
    var after: RecordCursor? = null
    do {
        val page = find(tx, tenantId, table, RecordQuery(index, identity, after = after, limit = ACCESS_PAGE_SIZE))
        yieldAll(page.records)
        after = page.next
    } while (after != null)
}

internal fun Record.accessText(column: String): String = (fields.getValue(column) as TypedValue.Text).value

internal const val ACCESS_PAGE_SIZE = 100
