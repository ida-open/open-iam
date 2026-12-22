package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.ObjectStoreDeletions
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant

/** Liefert ausschließlich festgeschriebene Löschprotokolleinträge und bestätigt sie nach dem Archiv-Commit. */
class DeletionArchiveDelivery(
    private val work: UnitOfWork,
    private val deletions: ObjectStoreDeletions,
    private val archive: DeletionLogArchive,
) {
    /** Vollständige Rückstandszahl innerhalb der Transaktion des Bestandslesers. */
    fun count(tx: Transaction, tenantId: TenantId): Long = deletions.countPendingDeletions(tx, tenantId)

    /** Liefert den Zeitpunkt des ältesten ausstehenden Eintrags. */
    fun oldest(tx: Transaction, tenantId: TenantId): Instant? =
        deletions.pendingDeletions(tx, tenantId, 1).firstOrNull()?.deletedAt

    /** Eine begrenzte Seite je Mandant. Jeder bestätigte Eintrag wird gesondert ausgebucht. */
    fun deliver(tenantId: TenantId, limit: Int): Boolean {
        val scope = TransactionScope.Tenant(tenantId)
        val page = work.execute(scope) { tx -> deletions.pendingDeletions(tx, tenantId, limit) }
        for (entry in page) {
            archive.append(entry)
            work.execute(scope) { tx -> deletions.confirmArchived(tx, tenantId, entry) }
        }
        return page.isNotEmpty()
    }
}
