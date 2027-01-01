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
import io.github.pt9912.openiam.blf.model.ActivityExecutionContext
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Übernimmt vollständige Listen je Mandant und für die Installation mit Schlüsselhistorie und Audit (SPEC-336). Jeder
 * Geltungsraum führt Stand, `version` und Sperre nach einem Fehlschlag für sich. Die Übergabe für die Installation
 * verlangt eine gültige [installationId] (SPEC-354); die eines Mandanten braucht sie nicht.
 */
class TenantAllowlist(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    private val tenants: TenantRegistry,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val installationId: String?,
    private val initialized: () -> Boolean,
) : AllowlistPort {
    private val activationBlocked = ConcurrentHashMap.newKeySet<TransactionScope>()
    private val locks = Array(LOCK_COUNT) { Any() }
    private val log = FrameworkLog(null, clock, TenantAllowlist::class.java.name)

    override fun apply(scope: TransactionScope, entries: List<AllowlistEntry>, changedBy: Actor?): AllowlistState {
        val principal = ActingPrincipal.of(changedBy)
        if (changedBy != null && principal == null) warnActor(scope)
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        if (ActivityExecutionContext.isActive()) {
            log.log(
                LogLevel.WARN, "Aufruf aus einer Activity abgewiesen",
                FrameworkLog.scopeFields(scope) + ("operation" to "applyAllowlist") + ("code" to "ACCESS_DENIED"),
            )
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        val objectId = objectId(scope)
        val supplied = entries.toList()
        val valid = ApprovalKeys.validAllowlist(supplied)
        return ordered(scope) {
            val state = adopt(Handover(scope, objectId, supplied.takeIf { valid }, principal ?: SYSTEM))
                ?: throw BlfException(ErrorCode.ALLOWLIST_INVALID)
            activationBlocked.remove(scope)
            state
        }
    }

    /** Eine Übergabe: [objectId] ist `id` im Ereignis, [entries] fehlt bei einer ungültigen Liste. */
    private class Handover(
        val scope: TransactionScope,
        val objectId: String,
        val entries: List<AllowlistEntry>?,
        val actor: Actor,
    )

    /** `tenantId` bzw. `installationId` als Kennung des Gegenstands (SPEC-336 Nr. 3). */
    private fun objectId(scope: TransactionScope): String = when (scope) {
        is TransactionScope.Tenant -> scope.tenantId.value
        TransactionScope.Installation -> installationId?.takeIf(INSTALLATION_ID::matches)
            ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
    }

    /** Meldet eine Angabe `changedBy` ohne handelnden Principal, ohne ihren Wert (SPEC-336 Nr. 1). */
    private fun warnActor(scope: TransactionScope) = log.log(
        LogLevel.WARN, "changedBy nennt keinen handelnden Principal",
        FrameworkLog.scopeFields(scope) + ("operation" to "applyAllowlist"),
    )

    /** Adoption und Aktivierung im selben Geltungsraum beobachten den lokalen Abweisungszustand in Aufrufreihenfolge. */
    internal fun <T> ordered(scope: TransactionScope, work: () -> T): T =
        synchronized(locks[Math.floorMod(scope.hashCode(), locks.size)], work)

    /** Falsch von einer gescheiterten Übernahme bis zur nächsten gelungenen Übergabe in [scope] (SPEC-336 Nr. 5). */
    internal fun canActivate(scope: TransactionScope): Boolean = scope !in activationBlocked

    /** Der geltende Stand in [scope]; vor der ersten Übernahme `version` 0 ohne Einträge (SPEC-336 Nr. 2). */
    internal fun current(tx: Transaction, scope: TransactionScope): AdoptedAllowlist = records.find(
        tx, scope.tenant(), scope.table(), RecordQuery(descending = true, limit = 1),
    ).records.singleOrNull()?.let(AllowlistRecords::read) ?: AdoptedAllowlist(0, emptyList())

    /** Der Stand [version] in [scope] aus der Schlüsselhistorie (SPEC-185 Anm. 2). */
    internal fun historical(tx: Transaction, scope: TransactionScope, version: Long): AdoptedAllowlist? =
        stored(tx, scope, version, LockMode.NONE)?.let(AllowlistRecords::read)

    private fun stored(tx: Transaction, scope: TransactionScope, version: Long, lock: LockMode): Record? =
        records.get(tx, scope.tenant(), scope.table(), listOf(TypedValue.Integer(version)), lock)

    private fun adopt(handover: Handover): AllowlistState? {
        var attempt = 1
        while (true) {
            try {
                return unitOfWork.execute(handover.scope) { tx -> apply(tx, handover) }
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT ||
                    attempt >= RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS
                ) {
                    if (handover.entries != null) activationBlocked.add(handover.scope)
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                attempt++
            }
        }
    }

    private fun apply(tx: Transaction, handover: Handover): AllowlistState? {
        val scope = handover.scope
        if (scope is TransactionScope.Tenant) requireActive(tx, scope.tenantId)
        return try {
            applyToOpenScope(tx, handover)
        } catch (failure: TransactionFailed) {
            throw failure
        } catch (failure: RuntimeException) {
            throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE, failure)
        }
    }

    private fun applyToOpenScope(tx: Transaction, handover: Handover): AllowlistState? {
        val scope = handover.scope
        val before = current(tx, scope)
        val entries = handover.entries
        if (entries == null) {
            if (scope == TransactionScope.Installation) holdNextVersion(tx, before.version + 1)
            append(tx, handover, before.version, null)
            return null
        }
        val after = entries.sortedBy(AllowlistEntry::keyId)
        if (before.entries == after) return AllowlistState(before.version, false)

        val version = before.version + 1
        val record = AllowlistRecords.write(AdoptedAllowlist(version, after))
        if (!records.insertIfAbsent(tx, scope.tenant(), scope.table(), record)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        append(tx, handover, version, changes(before.entries, after))
        return AllowlistState(version, true)
    }

    /**
     * Hält den Schlüssel der nächsten Version der Installation bis zum Ende der Transaktion, sodass das Ereignis der
     * Abweisung den geltenden Stand nennt; ist die Version inzwischen gespeichert, beginnt die Transaktion neu. Beim
     * Mandanten leistet das die Sperre seines Satzes in [requireActive].
     */
    private fun holdNextVersion(tx: Transaction, version: Long) {
        if (stored(tx, TransactionScope.Installation, version, LockMode.EXCLUSIVE) != null) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    private fun requireActive(tx: Transaction, tenantId: TenantId) {
        when (tenants.find(tx, tenantId, LockMode.EXCLUSIVE)?.state) {
            TenantState.ACTIVE -> Unit
            null, TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
            TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
        }
    }

    private fun append(tx: Transaction, handover: Handover, version: Long, change: AllowlistChange?) {
        val auditId = UUID.randomUUID()
        val draft = AuditEventDraft(
            tenantId = handover.scope.tenant(),
            installationId = handover.objectId.takeIf { handover.scope == TransactionScope.Installation },
            auditId = auditId,
            actor = handover.actor,
            action = "ALLOWLIST_CHANGE",
            objectRef = ObjectRef("ALLOWLIST", null, handover.objectId, version),
            occurredAt = clock.now(),
            correlationId = auditId.toString(),
            outcome = if (change == null) "REJECTED" else "EXECUTED",
            reasonCode = ErrorCode.ALLOWLIST_INVALID.name.takeIf { change == null },
            allowlistChange = change,
        )
        audit.append(tx, handover.scope, listOf(draft))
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

    private fun TransactionScope.tenant(): TenantId? = (this as? TransactionScope.Tenant)?.tenantId

    private fun TransactionScope.table(): String =
        if (this is TransactionScope.Tenant) "blf_allowlist" else "blf_installation_allowlist"

    internal fun requireReady() {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
    }

    private companion object {
        const val LOCK_COUNT = 64
        val SYSTEM = Actor("system", "allowlist")
    }
}
