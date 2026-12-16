package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive

/** Prüft die gebundene Ablage vor der Freigabe des registrierten Identity-Profils (SPEC-411 Nr. 7 und 8). */
internal class IdentityArchiveStartup(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val checkDeletionArchive: () -> Unit,
    private val checkSeparateMarkArchive: (() -> Unit)?,
    private val hasDeletions: (TenantId) -> Boolean,
    private val hasMarks: (TenantId, MarkCategory) -> Boolean,
) {
    constructor(
        deletionArchive: PostgresArchive,
        markArchive: PostgresArchive,
        unitOfWork: UnitOfWork,
        tenants: TenantRegistry,
    ) : this(
        unitOfWork, tenants,
        deletionArchive::checkConnection,
        if (markArchive === deletionArchive) null else markArchive::checkConnection,
        deletionArchive::hasArchivedDeletions,
        { tenantId, category -> markArchive.list(tenantId, category, cursor = null, limit = 1).entries.isNotEmpty() },
    )

    fun check() {
        try {
            checkDeletionArchive()
            checkSeparateMarkArchive?.invoke()
            val active = unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, null) }
                .filter { it.state != TenantState.DELETED }
            for (tenant in active) {
                val id = tenant.tenantId
                if (hasDeletions(id) || MarkCategory.entries.any { hasMarks(id, it) }) {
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
