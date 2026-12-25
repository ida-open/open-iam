package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.ActingPrincipal
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Übernimmt vollständige Mandantenlisten mit Schlüsselhistorie und Audit (SPEC-336). */
class TenantAllowlist(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    private val tenants: TenantRegistry,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val initialized: () -> Boolean,
) : AllowlistPort {
    private val activationBlocked = ConcurrentHashMap.newKeySet<TenantId>()
    private val locks = Array(LOCK_COUNT) { Any() }
    private val log = FrameworkLog(null, clock, TenantAllowlist::class.java.name)

    override fun apply(scope: TransactionScope, entries: List<AllowlistEntry>, changedBy: Actor?): AllowlistState {
        val principal = ActingPrincipal.of(changedBy)
        if (changedBy != null && principal == null) warnActor(scope)
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val tenant = scope as? TransactionScope.Tenant ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        val supplied = entries.toList()
        val valid = ApprovalKeys.validAllowlist(supplied)
        return ordered(tenant.tenantId) {
            val state = adopt(tenant, supplied.takeIf { valid }, principal ?: SYSTEM)
                ?: throw BlfException(ErrorCode.ALLOWLIST_INVALID)
            activationBlocked.remove(tenant.tenantId)
            state
        }
    }

    /** Meldet eine Angabe `changedBy` ohne handelnden Principal, ohne ihren Wert (SPEC-336 Nr. 1). */
    private fun warnActor(scope: TransactionScope) = log.log(
        LogLevel.WARN, "changedBy nennt keinen handelnden Principal",
        FrameworkLog.scopeFields(scope) + ("operation" to "applyAllowlist"),
    )

    /** Adoption und Aktivierung desselben Mandanten beobachten den lokalen Abweisungszustand in Aufrufreihenfolge. */
    internal fun <T> ordered(tenantId: TenantId, work: () -> T): T =
        synchronized(locks[Math.floorMod(tenantId.hashCode(), locks.size)], work)

    internal fun canActivate(tenantId: TenantId): Boolean = tenantId !in activationBlocked

    internal fun current(tx: Transaction, tenantId: TenantId): AdoptedAllowlist = records.find(
        tx, tenantId, TABLE, RecordQuery(descending = true, limit = 1),
    ).records.singleOrNull()?.let(AllowlistRecords::read) ?: AdoptedAllowlist(0, emptyList())

    internal fun historical(tx: Transaction, tenantId: TenantId, version: Long): AdoptedAllowlist? =
        records.get(tx, tenantId, TABLE, listOf(TypedValue.Integer(version)), LockMode.NONE)
            ?.let(AllowlistRecords::read)

    private fun adopt(scope: TransactionScope.Tenant, entries: List<AllowlistEntry>?, actor: Actor): AllowlistState? {
        var attempt = 1
        while (true) {
            try {
                return unitOfWork.execute(scope) { tx -> apply(tx, scope, entries, actor) }
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT ||
                    attempt >= RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS
                ) {
                    if (entries != null) activationBlocked.add(scope.tenantId)
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    private fun apply(
        tx: Transaction,
        scope: TransactionScope.Tenant,
        entries: List<AllowlistEntry>?,
        actor: Actor,
    ): AllowlistState? {
        requireActive(tx, scope.tenantId)
        return try {
            applyToActiveTenant(tx, scope, entries, actor)
        } catch (failure: TransactionFailed) {
            throw failure
        } catch (failure: RuntimeException) {
            throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE, failure)
        }
    }

    private fun applyToActiveTenant(
        tx: Transaction,
        scope: TransactionScope.Tenant,
        entries: List<AllowlistEntry>?,
        actor: Actor,
    ): AllowlistState? {
        val tenantId = scope.tenantId
        val before = current(tx, tenantId)
        if (entries == null) {
            append(tx, scope, actor, before.version, null)
            return null
        }
        val after = entries.sortedBy(AllowlistEntry::keyId)
        if (before.entries == after) return AllowlistState(before.version, false)

        val version = before.version + 1
        val record = AllowlistRecords.write(AdoptedAllowlist(version, after))
        if (!records.insertIfAbsent(tx, tenantId, TABLE, record)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        append(tx, scope, actor, version, changes(before.entries, after))
        return AllowlistState(version, true)
    }

    private fun requireActive(tx: Transaction, tenantId: TenantId) {
        when (tenants.find(tx, tenantId, LockMode.EXCLUSIVE)?.state) {
            TenantState.ACTIVE -> Unit
            null, TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
        }
    }

    private fun append(
        tx: Transaction,
        scope: TransactionScope.Tenant,
        actor: Actor,
        version: Long,
        change: AllowlistChange?,
    ) {
        val auditId = UUID.randomUUID()
        val draft = AuditEventDraft(
            tenantId = scope.tenantId,
            auditId = auditId,
            actor = actor,
            action = "ALLOWLIST_CHANGE",
            objectRef = ObjectRef("ALLOWLIST", null, scope.tenantId.value, version),
            occurredAt = clock.now(),
            correlationId = auditId.toString(),
            outcome = if (change == null) "REJECTED" else "EXECUTED",
            reasonCode = ErrorCode.ALLOWLIST_INVALID.name.takeIf { change == null },
            allowlistChange = change,
        )
        audit.append(tx, scope, listOf(draft))
    }

    private fun changes(before: List<AllowlistEntry>, after: List<AllowlistEntry>): AllowlistChange {
        val previous = before.associateBy(AllowlistEntry::keyId)
        val adopted = after.associateBy(AllowlistEntry::keyId)
        return AllowlistChange(
            (adopted.keys - previous.keys).sorted(),
            (previous.keys - adopted.keys).sorted(),
            (previous.keys intersect adopted.keys).filter { previous[it] != adopted[it] }.sorted(),
        )
    }

    private companion object {
        const val TABLE = "blf_allowlist"
        const val LOCK_COUNT = 64
        val SYSTEM = Actor("system", "allowlist")
    }
}
