package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive

/** Prüft die gebundene Ablage vor der Freigabe des registrierten Identity-Profils (SPEC-411 Nr. 7 und 8). */
internal class IdentityArchiveStartup(
    private val deletionArchive: PostgresArchive,
    private val markArchive: PostgresArchive,
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
) {
    fun check() {
        try {
            deletionArchive.checkConnection()
            if (markArchive !== deletionArchive) markArchive.checkConnection()
            val active = unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, null) }
                .filter { it.state != TenantState.DELETED }
            for (tenant in active) {
                val id = tenant.tenantId
                if (deletionArchive.hasArchivedDeletions(id) ||
                    MarkCategory.entries.any { markArchive.list(id, it, cursor = null, limit = 1).entries.isNotEmpty() }
                ) {
                    throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "ArchiveRestore")
                }
            }
        } catch (failure: InitializationFailed) {
            throw failure
        } catch (failure: BlfException) {
            throw InitializationFailed(failure.code)
        }
    }
}
