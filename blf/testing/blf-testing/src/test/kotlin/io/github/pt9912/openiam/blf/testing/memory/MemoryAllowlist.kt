package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.memory.DrivingDefect.*
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.AllowlistChange
import io.github.pt9912.openiam.blf.testing.AllowlistFixture
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.util.Base64

private val SYSTEM = Actor("system", "allowlist")

/**
 * `AllowlistPort` im Speicher mit der Fixture dahinter (SPEC-336). Je Geltungsraum ein Stand mit `version` ab 0 (leer)
 * und die erfassten Ereignisse `ALLOWLIST_CHANGE`; die Mandanten A und B bestehen im Zustand `ACTIVE`.
 */
class MemoryAllowlist(private val defect: DrivingDefect?) : AllowlistPort, AllowlistFixture {
    private class Stand(var version: Long = 0, var entries: List<AllowlistEntry> = emptyList())

    private val stands = HashMap<TransactionScope, Stand>()
    private val events = HashMap<TransactionScope, MutableList<AllowlistChange>>()
    private val tenants = hashMapOf(ContractTenants.A to TenantState.ACTIVE, ContractTenants.B to TenantState.ACTIVE)
    private var ready = true
    private var failNext = false

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    @Synchronized
    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        tenants[tenantId] = state
    }

    @Synchronized
    override fun adopted(scope: TransactionScope): List<AllowlistEntry> = stand(scope).entries

    @Synchronized
    override fun changes(scope: TransactionScope): List<AllowlistChange> = events[key(scope)].orEmpty().toList()

    @Synchronized
    override fun failNextAdoption() {
        failNext = true
    }

    private fun key(scope: TransactionScope): TransactionScope =
        if (defect == AL_SCOPES_SHARE_STATE) TransactionScope.Installation else scope

    private fun stand(scope: TransactionScope) = stands.getOrPut(key(scope)) { Stand() }

    @Synchronized
    override fun apply(scope: TransactionScope, entries: List<AllowlistEntry>, changedBy: Actor?): AllowlistState {
        if (!ready && defect != AL_READY_UNCHECKED) throw BlfException(ErrorCode.NOT_INITIALIZED)
        if (scope is TransactionScope.Tenant) requireTenant(scope.tenantId)
        val stand = stand(scope)
        if (invalid(entries)) {
            if (defect == AL_INVALID_APPLIED) stand.entries = entries
            if (defect != AL_INVALID_NOT_RECORDED) record(scope, "REJECTED", stand, null, emptyList())
            throw BlfException(ErrorCode.ALLOWLIST_INVALID)
        }
        if (same(stand.entries, entries) && defect != AL_EQUAL_LIST_CHANGES) {
            return AllowlistState(stand.version, defect == AL_EQUAL_LIST_REPORTS_CHANGED)
        }
        val before = stand.entries
        if (failNext) fail(scope, stand, entries)
        stand.entries = if (defect == AL_MERGES_INSTEAD_OF_REPLACING) merged(before, entries) else entries
        if (defect != AL_VERSION_NOT_INCREMENTED) stand.version++
        if (defect != AL_CHANGE_NOT_RECORDED) record(scope, "EXECUTED", stand, changedBy, before)
        return AllowlistState(stand.version, true)
    }

    private fun fail(scope: TransactionScope, stand: Stand, entries: List<AllowlistEntry>): Nothing {
        failNext = false
        if (defect == AL_FAILURE_KEEPS_STATE) stand.entries = entries
        if (defect == AL_FAILURE_CONSUMES_VERSION) stand.version++
        if (defect == AL_FAILURE_RECORDS_EVENT) record(scope, "EXECUTED", stand, null, stand.entries)
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun merged(before: List<AllowlistEntry>, entries: List<AllowlistEntry>) =
        before.filter { old -> entries.none { it.keyId == old.keyId } } + entries

    private fun requireTenant(tenantId: TenantId) {
        val state = tenants[tenantId]
        val code = when {
            state == null -> ErrorCode.TENANT_UNKNOWN.takeUnless { defect == AL_UNKNOWN_TENANT_ADOPTS }
            state == TenantState.SUSPENDED -> ErrorCode.TENANT_SUSPENDED.takeUnless { defect == AL_SUSPENDED_ADOPTS }
            state == TenantState.DELETION_PENDING ->
                ErrorCode.TENANT_SUSPENDED.takeUnless { defect == AL_DELETION_PENDING_ADOPTS }
            state == TenantState.DELETED ->
                if (defect == AL_DELETED_AS_SUSPENDED) ErrorCode.TENANT_SUSPENDED else ErrorCode.TENANT_UNKNOWN
            else -> null
        }
        if (code != null) throw BlfException(code)
    }

    private fun invalid(entries: List<AllowlistEntry>): Boolean {
        if (defect != AL_DUPLICATE_KEY_ACCEPTED && entries.map { it.keyId }.toSet().size < entries.size) {
            return true
        }
        val shared = entries.groupBy { it.publicKey }.values.filter { it.size > 1 }
        return shared.any(::conflicting) || entries.any { !canonical(it.publicKey) }
    }

    private fun conflicting(group: List<AllowlistEntry>): Boolean {
        if (defect == AL_SHARED_KEY_REJECTED) return true
        val principals = group.map { it.principal }
        val named = principals.filterNotNull().toSet()
        val mixed = null in principals && named.isNotEmpty()
        return (named.size > 1 && defect != AL_KEY_PRINCIPAL_CONFLICT_ACCEPTED) ||
            (mixed && defect != AL_KEY_WITH_AND_WITHOUT_PRINCIPAL_ACCEPTED)
    }

    private fun canonical(key: String): Boolean {
        val decoded = runCatching { Base64.getDecoder().decode(key) }.getOrNull()
        return when (defect) {
            AL_KEY_FORM_UNCHECKED -> true
            AL_KEY_FORM_LENGTH_ONLY -> key.length % 4 == 0
            AL_KEY_FORM_DECODES_ONLY -> decoded != null
            else -> decoded != null && Base64.getEncoder().encodeToString(decoded) == key
        }
    }

    /** Gleich sind zwei Listen, wenn je `keyId` die verglichenen Felder gleichen (ohne Bedeutung der Reihenfolge). */
    private fun same(old: List<AllowlistEntry>, new: List<AllowlistEntry>): Boolean {
        if (defect == AL_COMPARE_ORDER_SENSITIVE) return old.map(::form) == new.map(::form)
        val byKey = old.associateBy { it.keyId }
        return old.size == new.size && new.all { entry -> byKey[entry.keyId]?.let { form(it) == form(entry) } == true }
    }

    private fun form(entry: AllowlistEntry) = entry.copy(
        validFrom = if (defect == AL_COMPARE_IGNORES_VALIDITY) java.time.Instant.EPOCH else entry.validFrom,
        validUntil = if (defect == AL_COMPARE_IGNORES_VALIDITY) java.time.Instant.EPOCH else entry.validUntil,
        revokedAt = if (defect == AL_COMPARE_IGNORES_REVOCATION) null else entry.revokedAt,
        algorithm = if (defect == AL_COMPARE_IGNORES_KEY) KeyAlgorithm.ED25519 else entry.algorithm,
        publicKey = if (defect == AL_COMPARE_IGNORES_KEY) "" else entry.publicKey,
        principal = if (defect == AL_COMPARE_IGNORES_PRINCIPAL) null else entry.principal,
    )

    private fun record(
        scope: TransactionScope,
        outcome: String,
        stand: Stand,
        changedBy: Actor?,
        before: List<AllowlistEntry>,
    ) {
        val old = before.associateBy { it.keyId }
        val new = stand.entries.associateBy { it.keyId }
        val added = (new.keys - old.keys)
        val removed = (old.keys - new.keys)
        val changed = (new.keys intersect old.keys).filter { old.getValue(it) != new.getValue(it) }.filterNot {
            defect == AL_EVENT_PRINCIPAL_CHANGE_NOT_COUNTED &&
                old.getValue(it).copy(principal = null) == new.getValue(it).copy(principal = null)
        }.toSet()
        val swapped = defect == AL_EVENT_SWAPS_ADDED_AND_REMOVED
        val defaultActor = if (defect == AL_EVENT_DEFAULT_ACTOR_WRONG) Actor("system", "operator-binding") else SYSTEM
        val actor = if (defect == AL_EVENT_ACTOR_IGNORES_CHANGED_BY) SYSTEM else changedBy ?: defaultActor
        val id = when (scope) {
            is TransactionScope.Tenant -> scope.tenantId.value.takeUnless { defect == AL_EVENT_OBJECT_WRONG }
                ?: "allowlist"
            TransactionScope.Installation -> "installation"
        }
        events.getOrPut(key(scope)) { ArrayList() } += AllowlistChange(
            outcome, actor, id, if (defect == AL_EVENT_VERSION_STALE) stand.version - 1 else stand.version,
            if (swapped) removed else added, if (swapped) added else removed,
            if (defect == AL_EVENT_OMITS_CHANGED) emptySet() else changed,
        )
    }
}
