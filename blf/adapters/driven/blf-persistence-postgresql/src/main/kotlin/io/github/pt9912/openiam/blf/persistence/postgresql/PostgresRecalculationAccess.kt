package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Anweisungen und UUID-Mengen verwenden dieselbe Transaktionsverbindung. */
internal interface RecalculationAccess {
    val sql: RecordSql

    fun <T> queryObjects(sql: String, tenantId: TenantId, objectIds: List<UUID>, read: (RecordRows) -> T): T
}

internal fun openRecalculationAccess(tx: Transaction, tenantId: TenantId): RecalculationAccess =
    JdbcRecalculationAccess(tx.jdbc(tenantId))
