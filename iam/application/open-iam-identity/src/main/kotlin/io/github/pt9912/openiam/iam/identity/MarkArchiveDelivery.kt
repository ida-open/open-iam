package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant

/** Die ausstehenden Identity-Vermerke werden erst nach dem bestätigten Archiv-Append ausgebucht. */
class MarkArchiveDelivery(
    private val work: UnitOfWork,
    private val tenants: TenantRegistry,
    private val ledger: RecordDurableMarkLedger,
    private val archive: DurableMarkArchive,
) {
    fun count(tx: Transaction, tenantId: TenantId): Long = ledger.pendingCount(tx, tenantId)

    fun oldest(tx: Transaction, tenantId: TenantId): Instant? = ledger.pending(tx, tenantId, 1)
        .firstOrNull()?.recordedAt

    /** Der Mandantensatz hält den Versand mit dem Löschlauf in derselben Sperrordnung. */
    fun deliver(tenantId: TenantId, limit: Int): Boolean {
        val scope = TransactionScope.Tenant(tenantId)
        return work.execute(scope) { tx ->
            val tenant = tenants.find(tx, tenantId, LockMode.SHARED)
            if (tenant == null || tenant.state == TenantState.DELETED || tenant.erasureStartedAt != null) {
                return@execute false
            }
            val page = ledger.pending(tx, tenantId, limit)
            for (entry in page) {
                archive.append(entry)
                ledger.confirm(tx, tenantId, entry)
            }
            page.isNotEmpty()
        }
    }
}
