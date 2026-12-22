package io.github.pt9912.openiam.iam.provisioning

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
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.iam.api.DurableMarkLedger
import java.util.UUID

/** Die Provisionierung liest ihre eigene Kategorie beim gebundenen Archivstart. */
class AccountExemptionArchiveReplay(
    private val work: UnitOfWork,
    private val archive: DurableMarkArchive,
    records: RecordStore,
    private val ledger: DurableMarkLedger,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val observer: ObservabilityPort?,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    private val exemptions = RecordAccountExemptions(records, ledger, clock, ids)

    fun apply(tenantId: TenantId) {
        var cursor: String? = null
        val seen = hashSetOf<String>()
        do {
            val page = try {
                archive.list(tenantId, MarkCategory.ACCOUNT_EXEMPTION, cursor, PAGE_SIZE)
            } catch (failure: RuntimeException) {
                throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE).also { it.initCause(failure) }
            }
            for (entry in page.entries) {
                if (entry.tenantId != tenantId || entry.category != MarkCategory.ACCOUNT_EXEMPTION) {
                    throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE)
                }
                if (applyEntry(entry)) observer?.count("blf.causes.unknown", 1, mapOf("origin" to "OPERATION"))
            }
            cursor = page.nextCursor
            if (cursor != null && !seen.add(cursor)) throw InitializationFailed(ErrorCode.ARCHIVE_UNAVAILABLE)
        } while (cursor != null)
    }

    /** Wahr, wenn der Eintrag `unknown` in einen Datensatz geschrieben hat (SPEC-402 Nr. 7 i)). */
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
                    val applied = exemptions.applyArchived(tx, tenantId, entry, CAUSES, correlation,
                        expiryRests = tenant.state != TenantState.ACTIVE)
                    val unclosed = entry.op == MarkOp.CLEAR &&
                        !ledger.closed(tx, tenantId, entry.category, entry.markId)
                    if (unclosed) ledger.close(tx, tenantId, entry.category, entry.markId, entry.recordedAt)
                    if (applied.events.isEmpty() && !unclosed) throw NoEffect()
                    val unknown = if (!applied.unknown) emptyList() else listOf(AuditEventDraft(tenantId, ids(),
                        BOOTSTRAP, "CAUSES_UNKNOWN", ObjectRef("ACCOUNT_EXEMPTION", null, entry.markId, null),
                        clock.now(), correlation, "EXECUTED"))
                    if (applied.events.isNotEmpty()) audit.append(tx, scope, applied.events + unknown)
                    applied.unknown
                }
            } catch (_: NoEffect) {
                return false
            } catch (_: InvalidArchivedExemption) {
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
        const val PAGE_SIZE = 1000
        const val MAX_ATTEMPTS = 5
        val BOOTSTRAP = Actor("system", "bootstrap")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    }
}
