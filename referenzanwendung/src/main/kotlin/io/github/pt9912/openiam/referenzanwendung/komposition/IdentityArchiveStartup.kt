package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.engine.BoundInitializationParticipant
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.engine.RegisteredComposition
import io.github.pt9912.openiam.referenzanwendung.registerForInitialization
import java.time.Instant

/** Prüft das Archiv des gebundenen Identity-Moduls vor der Startfreigabe (SPEC-411 Nr. 7 und 8). */
internal class IdentityArchiveStartup(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val checkDeletionArchive: () -> Unit,
    private val checkSeparateMarkArchive: (() -> Unit)?,
    private val hasDeletions: (TenantId) -> Boolean,
    private val hasMarks: ((TenantId, MarkCategory) -> Boolean)?,
    private val requireDeletionBinding: (TenantId) -> Unit,
) {
    constructor(
        deletionArchive: PostgresArchive,
        markArchive: PostgresArchive,
        unitOfWork: UnitOfWork,
        tenants: TenantRegistry,
        requireDeletionBinding: (TenantId) -> Unit,
        applicable: (DeletionEntry) -> Boolean,
    ) : this(
        deletionArchive, markArchive, unitOfWork, tenants, requireDeletionBinding, applicable,
        deletionArchive::checkConnection, if (markArchive === deletionArchive) null else markArchive::checkConnection,
    )

    constructor(
        deletionArchive: DeletionLogArchive,
        markArchive: DurableMarkArchive?,
        unitOfWork: UnitOfWork,
        tenants: TenantRegistry,
        requireDeletionBinding: (TenantId) -> Unit,
        applicable: (DeletionEntry) -> Boolean,
        checkDeletion: () -> Unit,
        checkMarks: (() -> Unit)?,
    ) : this(
        unitOfWork, tenants, checkDeletion, checkMarks,
        { tenant -> hasApplicableDeletion(deletionArchive, tenant, applicable) },
        markArchive?.let { archive ->
            { tenantId, category -> archive.list(tenantId, category, cursor = null, limit = 1).entries.isNotEmpty() }
        },
        requireDeletionBinding,
    )

    fun initialize(
        modules: ModuleRegistry,
        participants: Collection<BoundInitializationParticipant> = emptyList(),
        replayDeletions: ((TenantId) -> Unit)? = null,
        replayMarks: MarkReplay = MarkReplay.UNBOUND,
    ): RegisteredComposition {
        check(replayDeletions, replayMarks)
        return modules.registerForInitialization(participants)
    }

    fun check(replayMarks: MarkReplay = MarkReplay.UNBOUND) = check(null, replayMarks)

    private fun check(replayDeletions: ((TenantId) -> Unit)?, replayMarks: MarkReplay) {
        try {
            checkDeletionArchive()
            checkSeparateMarkArchive?.invoke()
            val active = unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, null) }
                .filter { it.state != TenantState.DELETED }
            val waiting = mutableSetOf<MarkCategory>()
            for (tenant in active) {
                val id = tenant.tenantId
                val deletion = hasDeletions(id)
                if (deletion) {
                    requireDeletionBinding(id)
                    val replay = replayDeletions
                        ?: throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "ArchiveRestore")
                    replay(id)
                }
                val (bound, unbound) = MarkCategory.entries.filter { hasMarks?.invoke(id, it) == true }
                    .partition { it in replayMarks.bound }
                waiting += unbound
                if (bound.isNotEmpty()) replayMarks.apply(id, bound.toSet())
            }
            waiting.sorted().forEach(replayMarks.reportUnbound)
        } catch (failure: InitializationFailed) {
            throw failure
        } catch (failure: BlfException) {
            throw InitializationFailed(failure.code)
        }
    }
}

/**
 * Anwenden der Vermerke je Mandant. [bound] nennt die Kategorien, deren Modul gebunden ist; Einträge jeder anderen
 * bleiben unverändert in der Ablage, und [reportUnbound] erhält jede gefundene einmal je Initialisierung (SPEC-362
 * Nr. 6 d)).
 */
internal class MarkReplay(
    val bound: Set<MarkCategory>,
    val apply: (TenantId, Set<MarkCategory>) -> Unit,
    val reportUnbound: (MarkCategory) -> Unit,
) {
    companion object {
        val UNBOUND = MarkReplay(emptySet(), { _, _ -> }, {})
    }
}

private const val ARCHIVE_PAGE_SIZE = 1000

private fun hasApplicableDeletion(archive: DeletionLogArchive, tenant: TenantId, applicable: (DeletionEntry) -> Boolean): Boolean {
    var cursor: String? = null
    do {
        val page = archive.list(tenant, Instant.MIN, cursor, ARCHIVE_PAGE_SIZE)
        for (entry in page.entries) {
            check(entry.tenantId == tenant)
            if (applicable(entry)) return true
        }
        cursor = page.nextCursor
    } while (cursor != null)
    return false
}
