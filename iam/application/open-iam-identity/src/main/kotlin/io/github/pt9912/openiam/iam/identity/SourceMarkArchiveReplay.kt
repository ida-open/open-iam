package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceAttributes
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceLinks
import java.util.UUID

/** Der Start liest die beiden Identity-Kategorien ausschließlich aus der gebundenen Ablage. */
class SourceMarkArchiveReplay(
    private val work: UnitOfWork,
    private val archive: DurableMarkArchive,
    private val records: RecordStore,
    stands: StandCauseStore,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val observer: ObservabilityPort?,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    private val marks = RecordSourceMarks(records, RecordSourceLinks(records, stands), RecordDurableMarkLedger(records))

    fun apply(tenantId: TenantId) {
        for (category in CATEGORIES) {
            var cursor: String? = null
            val seen = hashSetOf<String>()
            do {
                val page = try {
                    archive.list(tenantId, category, cursor, PAGE_SIZE)
                } catch (failure: RuntimeException) {
                    throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE).also { it.initCause(failure) }
                }
                for (entry in page.entries) {
                    if (entry.tenantId != tenantId || entry.category != category) {
                        throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE)
                    }
                    if (applyEntry(entry)) observer?.count("blf.causes.unknown", 1, mapOf("origin" to "OPERATION"))
                }
                cursor = page.nextCursor
                if (cursor != null && !seen.add(cursor)) throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE)
            } while (cursor != null)
        }
    }

    /** Wahr, wenn der Eintrag eine Verknüpfung und damit `unknown` in deren Stand geschrieben hat. */
    private fun applyEntry(entry: MarkEntry): Boolean {
        val tenantId = entry.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val correlation = ids().toString()
        repeat(MAX_ATTEMPTS) {
            try {
                return work.execute(scope) { tx ->
                    counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.ADVANCE)
                    val tenant = tenants.find(tx, tenantId, LockMode.SHARED)
                    if (tenant == null || tenant.state == TenantState.DELETED) throw NoEffect()
                    advanceRevision(records, tx, tenantId, RecordSourceAttributes.REVISION_TABLE, emptyList())
                    val effect = marks.apply(tx, tenantId, entry, CAUSES)
                    if (effect.kind == MarkEffect.Kind.NONE) throw NoEffect()
                    val unlinked = effect.kind == MarkEffect.Kind.UNLINKED
                    if (unlinked || effect.kind == MarkEffect.Kind.CHANGED) {
                        val change = AuditEventDraft(tenantId, ids(), BOOTSTRAP, "SOURCE_LINK_CHANGE",
                            checkNotNull(effect.reference), clock.now(), correlation, "EXECUTED")
                        audit.append(tx, scope,
                            if (unlinked) listOf(change, change.copy(auditId = ids(), action = "CAUSES_UNKNOWN"))
                            else listOf(change))
                    }
                    unlinked
                }
            } catch (_: NoEffect) {
                return false
            } catch (_: InvalidArchivedMark) {
                throw InitializationFailed(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, parameter = entry.category.name,
                    tenantId = tenantId)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT) throw unavailable(failure)
            } catch (failure: RuntimeException) {
                throw unavailable(failure)
            }
        }
        throw unavailable(null)
    }

    private fun unavailable(cause: Throwable?): InitializationFailed =
        InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(cause) }

    private class NoEffect : RuntimeException(null, null, false, false)

    private companion object {
        val CATEGORIES = listOf(MarkCategory.SOURCE_BLOCK, MarkCategory.SOURCE_HOLDBACK)
        const val PAGE_SIZE = 1000
        const val MAX_ATTEMPTS = 5
        val BOOTSTRAP = Actor("system", "bootstrap")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    }
}
