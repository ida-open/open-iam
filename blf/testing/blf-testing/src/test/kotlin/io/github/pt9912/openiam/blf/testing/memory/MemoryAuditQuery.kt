package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.AuditEntry
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditPage
import io.github.pt9912.openiam.blf.api.AuditQueryPort
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AuditFieldAccess
import io.github.pt9912.openiam.blf.testing.AuditQueryFixture
import io.github.pt9912.openiam.blf.testing.AuditRecordFixture
import io.github.pt9912.openiam.blf.testing.auditB
import java.util.UUID

internal class MemoryAuditQuery(
    private val defect: AuditDrivingDefect?,
    private val world: MemoryDrivingAudit = MemoryDrivingAudit(),
) : AuditQueryPort, AuditQueryFixture, AuditRecordFixture by world {
    private data class Reader(val tenant: String?, val issuer: String, val principal: String)
    private data class Resource(val reader: Reader, val identityId: UUID, val attribute: String)

    private val readers = mutableSetOf<Reader>()
    private val fields = mutableMapOf<Resource, AuditFieldAccess>()
    private val reads = mutableMapOf<TransactionScope, Int>()

    override fun queryReadCount(scope: TransactionScope) = reads[scope] ?: 0

    private fun SecurityContext.reader() = Reader(tenantId, issuer, principalId)

    override fun allowAuditRead(context: SecurityContext) {
        readers += context.reader()
    }

    override fun fieldAccess(context: SecurityContext, identityId: UUID, attribute: String, access: AuditFieldAccess) {
        fields[Resource(context.reader(), identityId, attribute)] = access
    }

    override fun removeArchivedPrefix(scope: TransactionScope, auditId: UUID) = world.transact(scope) { tx ->
        world.removeThrough(tx, scope, auditId)
    }

    override fun list(context: SecurityContext, cursor: UUID?, limit: Int?): AuditPage {
        val scope = activeScope(context)
        val reader = context.reader()
        prematureScope(scope)?.let { early -> world.transact(early) { tx -> read(tx, early) } }
        if (defect != AuditDrivingDefect.QUERY_CURSOR_BEFORE_POLICY) requireRead(reader)
        val requested = limit ?: DEFAULT_LIMIT
        if (requested !in 1..MAX_LIMIT) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return world.transact(scope) { tx -> page(reader, cursor, requested, read(tx, scope), scope) }
    }

    private fun prematureScope(scope: TransactionScope) = when (defect) {
        AuditDrivingDefect.QUERY_READ_BEFORE_POLICY -> scope
        AuditDrivingDefect.QUERY_READ_FOREIGN_BEFORE_POLICY -> auditB
        else -> null
    }

    private fun read(tx: Transaction, scope: TransactionScope): List<AuditRecord> {
        reads[scope] = queryReadCount(scope) + 1
        return world.records(tx, scope)
    }

    private fun activeScope(context: SecurityContext): TransactionScope.Tenant {
        val tenantId = context.tenantId?.let(::TenantId) ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        when (world.state(tenantId)) {
            TenantState.ACTIVE -> Unit
            TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
            else -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
        }
        return TransactionScope.Tenant(tenantId)
    }

    private fun requireRead(reader: Reader) {
        if (reader !in readers) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    private fun page(
        reader: Reader, cursor: UUID?, limit: Int, stored: List<AuditRecord>, scope: TransactionScope,
    ): AuditPage {
        val all = when (defect) {
            AuditDrivingDefect.QUERY_NO_ARCHIVE -> stored - world.archive(scope).toSet()
            AuditDrivingDefect.QUERY_IGNORES_TENANT -> stored + world.chain(TransactionScope.Installation)
            AuditDrivingDefect.QUERY_ORDER_BY_ID -> stored.sortedBy { it.event.draft.auditId }
            AuditDrivingDefect.QUERY_ORDER_BY_TIME -> stored.sortedBy { it.event.draft.occurredAt }
            else -> stored
        }
        val start = positionAfter(all, cursor)
        if (defect == AuditDrivingDefect.QUERY_CURSOR_BEFORE_POLICY) requireRead(reader)
        val rest = all.drop(start)
        val items = rest.take(limit).map { project(reader, it.event) }
        val hasMore = rest.size > limit || defect == AuditDrivingDefect.QUERY_EXTRA_CURSOR
        return AuditPage(items, if (hasMore) items.lastOrNull()?.event?.draft?.auditId else null)
    }

    private fun positionAfter(records: List<AuditRecord>, cursor: UUID?): Int {
        if (cursor == null) return 0
        val index = records.indexOfFirst { it.event.draft.auditId == cursor }
        if (index < 0 && defect != AuditDrivingDefect.QUERY_FIRST_FOR_MISSING) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return index + 1
    }

    private fun project(reader: Reader, event: AuditEvent): AuditEntry {
        val stored = event.draft.lifecycle ?: return AuditEntry(event, false)
        val identityId = UUID.fromString(event.draft.objectRef.id)
        val projected = stored.project(reader, identityId)
        return AuditEntry(event.copy(draft = event.draft.copy(lifecycle = projected)), projected != stored)
    }

    private fun LifecycleChange.project(reader: Reader, identity: UUID): LifecycleChange {
        val before = fromReason.visible(reader, identity, "reason")
        val after = toReason.visible(reader, identity, "reason")
        val projected = copy(fromReason = before, toReason = after,
            returnDate = returnDate.visible(reader, identity, "returnDate"),
            entryDate = entryDate.visible(reader, identity, "entryDate"),
            exitDate = exitDate.visible(reader, identity, "exitDate"),
            rejoinDate = rejoinDate.visible(reader, identity, "rejoinDate"))
        return if (defect == AuditDrivingDefect.QUERY_REDACT_ALL_DATES && projected.exitDate != exitDate)
            projected.copy(entryDate = null) else projected
    }

    private fun <T> T?.visible(reader: Reader, identity: UUID, attribute: String): T? {
        if (this == null) return null
        if (defect == AuditDrivingDefect.QUERY_EXPOSE_FIELD && attribute == "rejoinDate") return this
        return when (fields[Resource(reader, identity, attribute)]) {
            AuditFieldAccess.ALLOW -> this
            AuditFieldAccess.FAILED_UNAVAILABLE -> rejectPolicy(ErrorCode.POLICY_UNAVAILABLE)
            AuditFieldAccess.FAILED_LIMIT_EXCEEDED -> rejectPolicy(ErrorCode.POLICY_LIMIT_EXCEEDED)
            else -> null
        }
    }

    private fun rejectPolicy(code: ErrorCode): Nothing? {
        if (defect == AuditDrivingDefect.QUERY_FAILED_AS_HIDE) return null
        throw BlfException(code)
    }

    private companion object {
        const val DEFAULT_LIMIT = 100
        const val MAX_LIMIT = 1_000
    }
}
