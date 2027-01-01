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
import io.github.pt9912.openiam.blf.model.ActingPrincipal
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.testing.AllowlistChange
import io.github.pt9912.openiam.blf.testing.AllowlistInstallationFixture
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PublicKey
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

private val SYSTEM = Actor("system", "allowlist")
private val installationIdForm = Regex("[A-Za-z0-9_-]{1,64}")
private val p256Parameters = AlgorithmParameters.getInstance("EC").run {
    init(ECGenParameterSpec("secp256r1"))
    getParameterSpec(ECParameterSpec::class.java)
}

/**
 * `AllowlistPort` im Speicher mit der Fixture dahinter (SPEC-336). Je Geltungsraum ein Stand mit `version` ab 0 (leer)
 * und die erfassten Ereignisse `ALLOWLIST_CHANGE`; die Mandanten A und B bestehen im Zustand `ACTIVE`.
 */
class MemoryAllowlist(private val defect: DrivingDefect?) : AllowlistPort, AllowlistInstallationFixture {
    private class Stand(var version: Long = 0, var entries: List<AllowlistEntry> = emptyList())

    private val stands = HashMap<TransactionScope, Stand>()
    private val events = HashMap<TransactionScope, MutableList<AllowlistChange>>()
    private val tenants = hashMapOf(ContractTenants.A to TenantState.ACTIVE, ContractTenants.B to TenantState.ACTIVE)
    private var ready = true
    private var installationId: String? = "contract-installation-default"

    @Synchronized
    override fun setInstallationId(installationId: String?) {
        this.installationId = installationId
    }
    private var failNext = false
    private var keepStandOnRetry: TransactionScope? = null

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
        refuseActivity()
        if (scope is TransactionScope.Tenant) requireTenant(scope.tenantId)
        if (defect != AL_INSTALLATION_VALIDATED_LATE) requireInstallationId(scope)
        val stand = stand(scope)
        requireValidList(scope, stand, entries, changedBy)
        if (defect == AL_INSTALLATION_VALIDATED_LATE) requireInstallationId(scope)
        if (same(stand.entries, entries) && defect != AL_EQUAL_LIST_CHANGES) {
            val version = if (stand.version == 0L && defect == AL_INITIAL_EMPTY_VERSION_ONE) 1L else stand.version
            return AllowlistState(version, defect == AL_EQUAL_LIST_REPORTS_CHANGED)
        }
        val before = stand.entries
        if (failNext) fail(scope, stand, entries)
        stand.entries = if (defect == AL_MERGES_INSTEAD_OF_REPLACING) merged(before, entries) else entries
        stand.version = nextVersion(stand.version)
        if (defect != AL_CHANGE_NOT_RECORDED) record(scope, "EXECUTED", stand, changedBy, before)
        if (keepStandOnRetry == scope) {
            stand.entries = before
            keepStandOnRetry = null
        }
        return AllowlistState(stand.version, true)
    }

    private fun nextVersion(previous: Long): Long = when {
        defect == AL_VERSION_NOT_INCREMENTED -> previous
        defect == AL_FIRST_VERSION_TWO && previous == 0L -> 2L
        else -> previous + 1
    }

    private fun requireValidList(scope: TransactionScope, stand: Stand, entries: List<AllowlistEntry>, by: Actor?) {
        if (!invalid(entries) && !refusedActor(by)) return
        val before = if (defect == AL_REJECTION_NAMES_KEYS) emptyList() else stand.entries
        if (defect == AL_INVALID_APPLIED) stand.entries = entries
        val actor = if (defect == AL_REJECTION_ACTOR_SYSTEM) null else by
        if (defect != AL_INVALID_NOT_RECORDED) record(scope, "REJECTED", stand, actor, before)
        throw BlfException(ErrorCode.ALLOWLIST_INVALID)
    }

    private fun refusedActor(by: Actor?) =
        defect == AL_ACTOR_INVALIDATES_LIST && by != null && ActingPrincipal.of(by) == null

    private fun fail(scope: TransactionScope, stand: Stand, entries: List<AllowlistEntry>): Nothing {
        failNext = false
        keepStandOnRetry = scope.takeIf { defect == AL_FAILURE_RETRY_LEAVES_STAND && stand.entries.isNotEmpty() }
        if (defect == AL_FAILURE_KEEPS_STATE) stand.entries = entries
        if (defect == AL_FAILURE_CONSUMES_VERSION) stand.version++
        if (defect == AL_FAILURE_RECORDS_EVENT) record(scope, "EXECUTED", stand, null, stand.entries)
        val code = if (defect == AL_FAILURE_WRONG_CODE) ErrorCode.ALLOWLIST_INVALID
        else ErrorCode.PERSISTENCE_UNAVAILABLE
        throw BlfException(code)
    }

    private fun requireInstallationId(scope: TransactionScope) {
        if (scope == TransactionScope.Installation && defect != AL_INSTALLATION_ID_UNCHECKED &&
            installationId?.matches(installationIdForm) != true
        ) {
            throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        }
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
        if (entries.any(::excludedCharacters)) return true
        val shared = entries.groupBy { it.publicKey }.values.filter { it.size > 1 }
        return shared.any(::conflicting) || entries.any { !canonical(it) }
    }

    private fun excludedCharacters(entry: AllowlistEntry): Boolean {
        val principal = entry.principal
        return (defect != AL_KEY_ID_CHARACTERS_UNCHECKED && !AuditJson.isIJsonText(entry.keyId)) ||
            (defect != AL_PRINCIPAL_CHARACTERS_UNCHECKED && principal != null &&
                !ActingPrincipal.hasPermittedCharacters(principal))
    }

    private fun conflicting(group: List<AllowlistEntry>): Boolean {
        if (defect == AL_SHARED_KEY_REJECTED) return true
        val principals = group.map { it.principal }
        val named = principals.filterNotNull().toSet()
        val mixed = null in principals && named.isNotEmpty()
        return (named.size > 1 && defect != AL_KEY_PRINCIPAL_CONFLICT_ACCEPTED) ||
            (mixed && defect != AL_KEY_WITH_AND_WITHOUT_PRINCIPAL_ACCEPTED)
    }

    private fun canonical(entry: AllowlistEntry): Boolean {
        val key = entry.publicKey
        val decoded = runCatching { Base64.getDecoder().decode(key) }.getOrNull()
        return when (defect) {
            AL_KEY_FORM_UNCHECKED -> true
            AL_KEY_FORM_LENGTH_ONLY -> key.length % 4 == 0
            AL_KEY_FORM_DECODES_ONLY -> decoded != null
            else -> decoded != null && Base64.getEncoder().encodeToString(decoded) == key &&
                validSpki(entry.algorithm, decoded)
        }
    }

    private fun validSpki(algorithm: KeyAlgorithm, bytes: ByteArray): Boolean {
        if (defect == AL_KEY_DER_UNCHECKED || isCanonicalSpki(algorithm, bytes)) return true
        return defect == AL_KEY_TRAILING_DER_ACCEPTED && bytes.lastOrNull() == 0.toByte() &&
            isCanonicalSpki(algorithm, bytes.copyOf(bytes.size - 1))
    }

    private fun isCanonicalSpki(algorithm: KeyAlgorithm, der: ByteArray): Boolean {
        val parsed = parseKey(algorithm, der) ?: return false
        if (!parsed.encoded.contentEquals(der)) return false
        return when (parsed) {
            is EdECPublicKey -> parsed.params.name == "Ed25519"
            is ECPublicKey -> defect != AL_VALID_P256_REFUSED &&
                (defect == AL_KEY_CURVE_UNCHECKED || isP256(parsed.params))
            else -> false
        }
    }

    private fun parseKey(algorithm: KeyAlgorithm, der: ByteArray): PublicKey? {
        val expected = when (algorithm) {
            KeyAlgorithm.ED25519 -> "Ed25519"
            KeyAlgorithm.ECDSA_P256 -> "EC"
        }
        val parsed = parse(expected, der)
        if (parsed != null || defect != AL_KEY_ALGORITHM_UNCHECKED) return parsed
        return parse(if (expected == "EC") "Ed25519" else "EC", der)
    }

    private fun parse(algorithm: String, der: ByteArray): PublicKey? = try {
        KeyFactory.getInstance(algorithm).generatePublic(X509EncodedKeySpec(der))
    } catch (_: GeneralSecurityException) {
        null
    }

    private fun isP256(parameters: ECParameterSpec) = with(parameters) {
        curve == p256Parameters.curve && generator == p256Parameters.generator &&
            order == p256Parameters.order && cofactor == p256Parameters.cofactor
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

    private fun eventVersion(outcome: String, version: Long): Long = when {
        defect == AL_EVENT_VERSION_STALE -> version - 1
        defect == AL_REJECTION_INITIAL_VERSION_ONE && outcome == "REJECTED" && version == 0L -> 1L
        defect == AL_REJECTION_VERSION_NEXT && outcome == "REJECTED" && version > 0L -> version + 1
        else -> version
    }

    private fun actor(outcome: String, changedBy: Actor?): Actor {
        if (defect == AL_EVENT_ACTOR_IGNORES_CHANGED_BY) return SYSTEM
        val unchecked = defect == AL_CHANGE_ACTOR_UNCHECKED && outcome == "EXECUTED" ||
            defect == AL_REJECTION_ACTOR_UNCHECKED && outcome == "REJECTED"
        val named = if (unchecked) changedBy else ActingPrincipal.of(changedBy)
        return named ?: if (defect == AL_EVENT_DEFAULT_ACTOR_WRONG) Actor("system", "operator-binding") else SYSTEM
    }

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
        val id = when (scope) {
            is TransactionScope.Tenant -> scope.tenantId.value.takeUnless { defect == AL_EVENT_OBJECT_WRONG }
                ?: "allowlist"
            TransactionScope.Installation -> installationId.orEmpty().takeUnless {
                defect == AL_INSTALLATION_EVENT_ID_WRONG ||
                    defect == AL_REJECTION_INSTALLATION_ID_WRONG && outcome == "REJECTED"
            } ?: "installation"
        }
        events.getOrPut(key(scope)) { ArrayList() } += AllowlistChange(
            outcome, actor(outcome, changedBy), id, eventVersion(outcome, stand.version),
            if (swapped) removed else added, if (swapped) added else removed,
            if (defect == AL_EVENT_OMITS_CHANGED) emptySet() else changed,
        )
    }
}
