package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.memory.DrivingDefect.*
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OperatorBindingPort
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.ActingPrincipal
import io.github.pt9912.openiam.blf.testing.BindingChange
import io.github.pt9912.openiam.blf.testing.OperatorBindingSourceFixture
import java.net.URI
import java.net.URISyntaxException
import java.nio.file.InvalidPathException
import java.nio.file.Path

private const val MAX_ID = 64

/**
 * `OperatorBindingPort` im Speicher mit der Fixture dahinter (SPEC-357). Je Mandant ein Stand; die Belegungen der
 * Werte (`SecretRef`, `workloadIdentity`, `location`) führt das Double über alle Mandanten.
 */
class MemoryOperatorBindings(private val defect: DrivingDefect?) : OperatorBindingPort, OperatorBindingSourceFixture {
    private data class TargetRemoval(val targetId: String, val bindingId: String)

    private val stands = HashMap<TenantId, List<OperatorBinding>>()
    private val events = HashMap<TenantId, MutableList<BindingChange>>()
    private val claims = HashMap<String, TenantId>()
    private val naming = HashMap<TenantId, MutableList<TargetRemoval>>()
    private val sourceProfiles = HashMap<String, Boolean>()
    private val removals = HashMap<TenantId, MutableList<String>>()
    private var failNext = false

    private fun key(tenantId: TenantId) =
        if (defect == OB_TENANTS_SHARE_STATE) TenantId("shared") else tenantId

    @Synchronized
    override fun adopted(tenantId: TenantId): List<OperatorBinding> = stands[key(tenantId)].orEmpty()

    @Synchronized
    override fun changes(tenantId: TenantId): List<BindingChange> = events[key(tenantId)].orEmpty().toList()

    @Synchronized
    override fun nameTarget(tenantId: TenantId, targetId: String, bindingId: String) {
        naming.getOrPut(tenantId) { ArrayList() } += TargetRemoval(targetId, bindingId)
    }

    @Synchronized
    override fun removedTargets(tenantId: TenantId): List<String> = removals[tenantId].orEmpty().toList()

    @Synchronized
    override fun registerSourceType(adapterType: String, usesNetwork: Boolean) {
        sourceProfiles[adapterType] = usesNetwork
    }

    @Synchronized
    override fun failNextAdoption() {
        failNext = true
    }

    @Synchronized
    override fun apply(
        tenantId: TenantId,
        bindings: List<OperatorBinding>,
        removedBindingIds: List<String>,
        changedBy: Actor?,
    ) {
        refuseActivity()
        val old = adopted(tenantId)
        val wanted = valuesOf(bindings)
        if (defect == OB_CLAIM_HELD_BY_REJECTED) wanted.keys.forEach { claims.putIfAbsent(it, tenantId) }
        reject(tenantId, old, bindings, removedBindingIds, wanted, changedBy)
        val gone = targetsToRemove(tenantId, old, bindings, removedBindingIds)
        if (gone.any { !fromSource(it, old) } && !removalAllowed(changedBy)) {
            refuseRemoval(tenantId, old, bindings, wanted.keys, gone, changedBy)
        }
        val unchanged = same(old, bindings)
        if (unchanged && !recordsUnchanged(gone, removedBindingIds)) return
        val effectiveIds = when (defect) {
            OB_UNKNOWN_ID_RECORDED, OB_UNKNOWN_ID_RECORDED_ON_CHANGE -> removedBindingIds
            else -> gone.map { it.bindingId }
        }
        if (failNext) fail(tenantId, old, bindings, wanted.keys, gone)
        claims.entries.removeAll { it.value == tenantId && defect != OB_CLAIM_NOT_RELEASED }
        wanted.filterValues { it != "reference" || defect != OB_CLAIM_REFERENCE_NOT_HELD }.keys
            .forEach { claims[it] = tenantId }
        stands[key(tenantId)] = bindings
        removeTargets(tenantId, gone)
        if (defect != OB_CHANGE_NOT_RECORDED) {
            record(tenantId, "EXECUTED", old, bindings, effectiveIds, changedBy)
        }
    }

    /** Wahr für die Entfernung, die allein `OB_SOURCE_REMOVAL_PROPAGATED` bildet; sie verlangt keinen Principal. */
    private fun fromSource(removal: TargetRemoval, old: List<OperatorBinding>) =
        old.any { it.bindingId == removal.bindingId && it.kind == BindingKind.SOURCE }

    private fun removalAllowed(changedBy: Actor?) = when (defect) {
        OB_REMOVAL_WITHOUT_ACTOR_ACCEPTED -> true
        OB_REMOVAL_ACTOR_NOT_READ -> false
        else -> ActingPrincipal.of(changedBy) != null
    }

    /** Weist das Entfernen von Zielen ohne handelnden Principal ab; Stand, Belegungen und Ziele bleiben. */
    private fun refuseRemoval(
        tenantId: TenantId,
        old: List<OperatorBinding>,
        bindings: List<OperatorBinding>,
        wanted: Set<String>,
        gone: List<TargetRemoval>,
        changedBy: Actor?,
    ): Nothing {
        when (defect) {
            OB_ACTOR_MISSING_APPLIES_REST -> stands[key(tenantId)] = bindings
            OB_ACTOR_MISSING_HOLDS_CLAIMS -> wanted.forEach { claims[it] = tenantId }
            OB_ACTOR_MISSING_REMOVES_TARGET -> removeTargets(tenantId, gone)
            else -> Unit
        }
        val times = when (defect) {
            OB_ACTOR_MISSING_NOT_RECORDED -> 0
            OB_ACTOR_MISSING_RECORDED_TWICE -> 2
            else -> 1
        }
        val reason = missingActorCode(OB_ACTOR_MISSING_WRONG_REASON).name
        repeat(times) { record(tenantId, "REJECTED", old, old, emptyList(), changedBy, reason) }
        throw BlfException(missingActorCode(OB_ACTOR_MISSING_WRONG_CODE))
    }

    private fun missingActorCode(wrong: DrivingDefect) =
        if (defect == wrong) ErrorCode.OPERATOR_BINDING_INVALID else ErrorCode.OPERATOR_BINDING_ACTOR_MISSING

    private fun recordsUnchanged(gone: List<TargetRemoval>, removedIds: List<String>) =
        (gone.isNotEmpty() && defect != OB_REMOVAL_ONLY_IGNORED) || defect == OB_EQUAL_LIST_RECORDED ||
            (defect == OB_UNKNOWN_ID_RECORDED && removedIds.isNotEmpty())

    private fun removeTargets(tenantId: TenantId, gone: List<TargetRemoval>) {
        removals.getOrPut(tenantId) { ArrayList() } += gone.map { it.targetId }.distinct()
    }

    private fun fail(
        tenantId: TenantId,
        old: List<OperatorBinding>,
        bindings: List<OperatorBinding>,
        wanted: Set<String>,
        gone: List<TargetRemoval>,
    ): Nothing {
        failNext = false
        when (defect) {
            OB_FAILURE_KEEPS_STATE -> stands[key(tenantId)] = bindings
            OB_FAILURE_HOLDS_CLAIMS -> wanted.forEach { claims[it] = tenantId }
            OB_FAILURE_FREES_CLAIMS -> claims.entries.removeAll { it.value == tenantId }
            OB_FAILURE_RECORDS_EVENT -> record(tenantId, "EXECUTED", old, bindings, gone.map { it.bindingId }, null)
            OB_FAILURE_REMOVES_TARGET -> removeTargets(tenantId, gone)
            else -> Unit
        }
        val code = if (defect == OB_FAILURE_WRONG_CODE) ErrorCode.OPERATOR_BINDING_INVALID
        else ErrorCode.PERSISTENCE_UNAVAILABLE
        throw BlfException(code)
    }

    private fun reject(
        tenantId: TenantId,
        old: List<OperatorBinding>,
        bindings: List<OperatorBinding>,
        removed: List<String>,
        wanted: Map<String, String>,
        changedBy: Actor?,
    ) {
        val holder = wanted.entries.firstOrNull { (value, origin) ->
            claims[value]?.let { it != tenantId } == true && claimChecked(origin)
        }?.let { claims[it.key] }
        val foreign = bindings.firstOrNull { it.tenantId != tenantId }?.tenantId
            .takeUnless { defect == OB_FOREIGN_TENANT_ACCEPTED }
        val invalid = foreign != null || holder != null || idsInvalid(old, bindings, removed) || kindsInvalid(bindings)
        if (!invalid) return
        if (defect == OB_INVALID_APPLIED) stands[key(tenantId)] = bindings
        if (defect != OB_INVALID_NOT_RECORDED) {
            val exposed = foreign?.value.takeIf { defect == OB_REJECT_EVENT_NAMES_FOREIGN_TENANT }
            val reason = listOfNotNull(ErrorCode.OPERATOR_BINDING_INVALID.name, exposed).joinToString(" ")
            record(tenantId, "REJECTED", old, old, emptyList(), changedBy, reason)
        }
        val text = when {
            defect == OB_REJECT_ERROR_NAMES_FOREIGN_TENANT && foreign != null -> "fremde tenantId ${foreign.value}"
            defect == OB_CLAIM_NAMES_HOLDER && holder != null -> "gebunden in ${holder.value}"
            else -> "invalid"
        }
        throw BlfException(ErrorCode.OPERATOR_BINDING_INVALID, text)
    }

    /** Wahr, wenn ein Wert der Herkunft [origin], den ein anderer Mandant hält, nach der Verletzung geprüft wird. */
    private fun claimChecked(origin: String): Boolean = when (origin) {
        "secret" -> defect != OB_CLAIM_SECRET_UNCHECKED
        "workload" -> defect != OB_CLAIM_WORKLOAD_UNCHECKED
        "location" -> defect != OB_CLAIM_LOCATION_UNCHECKED
        else -> defect != OB_CLAIM_REFERENCE_UNCHECKED
    }

    /** Die Werte, die die Bindungen belegen, mit ihrer Herkunft; ein Verweis zählt wie ein Secret. */
    private fun valuesOf(bindings: List<OperatorBinding>): Map<String, String> {
        val values = LinkedHashMap<String, String>()
        for (binding in bindings) {
            binding.referenceSecretRefs.orEmpty().forEach { values["secret:${it.scope}/${it.name}"] = "reference" }
            binding.secretRefs.forEach { values["secret:${it.scope}/${it.name}"] = "secret" }
            binding.workloadIdentity?.let { values["workload:$it"] = "workload" }
            binding.location?.let { values["location:$it"] = "location" }
        }
        return values
    }

    private fun idsInvalid(
        old: List<OperatorBinding>,
        bindings: List<OperatorBinding>,
        removed: List<String>,
    ): Boolean {
        val ids = bindings.map { it.bindingId }
        val duplicate = ids.toSet().size < ids.size && defect != OB_ID_DUPLICATE_ACCEPTED
        val omitted = old.any { it.bindingId !in ids && it.bindingId !in removed } &&
            defect != OB_OMITTED_BINDING_ACCEPTED
        val both = ids.any { it in removed } && defect != OB_BOTH_LISTS_ACCEPTED
        return duplicate || omitted || both || (ids + removed).any { !idForm(it) }
    }

    private fun idForm(id: String): Boolean {
        val pattern = when (defect) {
            OB_ID_FORM_UNCHECKED -> Regex(".*")
            OB_ID_DOT_ACCEPTED -> Regex("[A-Za-z0-9_.-]{1,$MAX_ID}")
            OB_ID_UNICODE_ACCEPTED -> Regex("[\\p{L}0-9_-]{1,$MAX_ID}")
            OB_ID_EMPTY_ACCEPTED -> Regex("[A-Za-z0-9_-]{0,$MAX_ID}")
            OB_ID_LENGTH_65_ACCEPTED -> Regex("[A-Za-z0-9_-]{1,${MAX_ID + 1}}")
            OB_ID_LENGTH_64_REFUSED -> Regex("[A-Za-z0-9_-]{1,${MAX_ID - 1}}")
            else -> Regex("[A-Za-z0-9_-]{1,$MAX_ID}")
        }
        return pattern.matches(id)
    }

    private fun kindsInvalid(bindings: List<OperatorBinding>): Boolean {
        val targets = bindings.filter { it.kind == BindingKind.TARGET }
        val ids = targets.mapNotNull { it.targetId }
        val duplicate = ids.toSet().size < ids.size && defect != OB_TARGET_DUPLICATE_ACCEPTED
        val secrets = bindings.flatMap { it.secretRefs }.toSet()
        return duplicate || bindings.any { binding ->
            when (binding.kind) {
                BindingKind.SOURCE -> sourceInvalid(binding)
                BindingKind.TARGET -> targetInvalid(binding) || referenceInvalid(binding, secrets)
            }
        }
    }

    private fun sourceInvalid(binding: OperatorBinding): Boolean {
        val location = binding.location
        if (location == null && defect != OB_SOURCE_WITHOUT_LOCATION_ACCEPTED) return true
        if (binding.referenceSecretRefs != null && defect != OB_SOURCE_WITH_REFERENCES_ACCEPTED) return true
        return when (binding.adapterType) {
            "csv" -> location != null && defect != OB_CSV_RELATIVE_PATH_ACCEPTED && !isAbsolute(location)
            "successfactors" -> !validSuccessFactorsLocation(location) || networkSourceInvalid(binding)
            else -> ownSourceInvalid(binding)
        }
    }

    private fun ownSourceInvalid(binding: OperatorBinding): Boolean {
        val profile = sourceProfiles[binding.adapterType] ?: return false
        return defect == OB_CUSTOM_TYPES_REFUSED || (profile && networkSourceInvalid(binding))
    }

    private fun validSuccessFactorsLocation(location: String?): Boolean {
        if (defect == OB_SUCCESSFACTORS_LOCATION_UNCHECKED) return true
        if (location == null) return false
        val uri = try {
            URI(location)
        } catch (_: URISyntaxException) {
            return false
        }
        val host = uri.host ?: return false
        val validAuthority = uri.rawAuthority == host ||
            (defect == OB_SUCCESSFACTORS_EMPTY_PORT_ACCEPTED && uri.rawAuthority == "$host:")
        return uri.scheme == "https" && host == host.lowercase() && validAuthority &&
            uri.rawQuery == null && uri.rawFragment == null && uri.rawPath.matches(Regex("/[^/]+"))
    }

    private fun isAbsolute(location: String): Boolean = try {
        Path.of(location).isAbsolute
    } catch (_: InvalidPathException) {
        false
    }

    private fun networkSourceInvalid(binding: OperatorBinding) =
        (binding.endpoints.isEmpty() && defect != OB_NETWORK_WITHOUT_ENDPOINT_ACCEPTED) ||
            (binding.secretRefs.isEmpty() && defect != OB_NETWORK_WITHOUT_SECRET_ACCEPTED)

    private fun targetInvalid(binding: OperatorBinding) =
        (binding.targetId == null && defect != OB_TARGET_WITHOUT_TARGET_ID_ACCEPTED) ||
            (binding.endpoints.isEmpty() && defect != OB_TARGET_WITHOUT_ENDPOINT_ACCEPTED) ||
            (binding.secretRefs.isEmpty() && defect == OB_TARGET_REQUIRES_SECRET)

    private fun referenceInvalid(binding: OperatorBinding, secrets: Set<SecretRef>) =
        binding.referenceSecretRefs.orEmpty().any { it in secrets } &&
            defect != OB_REFERENCE_EQUALS_SECRET_ACCEPTED

    /** Die Ziele, für die die Übernahme den Vertrag der Entfernung ruft (SPEC-357 Nr. 4 und Nr. 2). */
    private fun targetsToRemove(
        tenantId: TenantId,
        old: List<OperatorBinding>,
        bindings: List<OperatorBinding>,
        removed: List<String>,
    ): List<TargetRemoval> {
        val kept = bindings.mapNotNull { it.targetId }.toSet()
        fun replaced(targetId: String) = targetId in kept && defect != OB_REPLACEMENT_REMOVES_TARGET
        val fromStand = if (defect == OB_REMOVAL_NOT_PROPAGATED) emptyList() else {
            old.filter { it.bindingId in removed && (it.kind == BindingKind.TARGET || sourceRemoves()) }
                .map { TargetRemoval(it.targetId ?: it.bindingId, it.bindingId) }.filterNot { replaced(it.targetId) }
        }
        val unknown = removed.filter { id -> old.none { it.bindingId == id } }
        val fromNaming = when {
            defect == OB_UNKNOWN_ID_IGNORED -> emptyList()
            defect == OB_UNKNOWN_ID_REMOVES_ALL && unknown.isNotEmpty() ->
                naming[tenantId].orEmpty()
            else -> naming[tenantId].orEmpty().filter {
                it.bindingId in unknown && (!replaced(it.targetId) || defect == OB_UNKNOWN_ID_REMOVES_REPLACED)
            }
        }
        val matched = if (defect == OB_UNKNOWN_ID_REMOVES_ONE) fromNaming.distinctBy { it.bindingId } else fromNaming
        return fromStand + matched
    }

    private fun sourceRemoves() = defect == OB_SOURCE_REMOVAL_PROPAGATED

    private fun same(old: List<OperatorBinding>, new: List<OperatorBinding>): Boolean {
        if (defect == OB_COMPARE_ORDER_SENSITIVE) return old.map(::form) == new.map(::form)
        val byId = old.associateBy { it.bindingId }
        return old.size == new.size &&
            new.all { binding -> byId[binding.bindingId]?.let { form(it) == form(binding) } == true }
    }

    private fun form(binding: OperatorBinding) = binding.copy(
        settings = binding.settings.takeUnless { defect == OB_COMPARE_IGNORES_SETTINGS },
        endpoints = binding.endpoints.takeUnless { defect == OB_COMPARE_IGNORES_ENDPOINTS }.orEmpty(),
        secretRefs = binding.secretRefs.takeUnless { defect == OB_COMPARE_IGNORES_SECRETS }.orEmpty(),
        referenceSecretRefs = binding.referenceSecretRefs.takeUnless { defect == OB_COMPARE_IGNORES_REFERENCES },
        singleHolder = binding.singleHolder.takeUnless { defect == OB_COMPARE_IGNORES_SINGLE_HOLDER },
        location = binding.location.takeUnless { defect == OB_COMPARE_IGNORES_LOCATION },
        adapterType = binding.adapterType.takeUnless { defect == OB_COMPARE_IGNORES_ADAPTER_TYPE }.orEmpty(),
        targetId = binding.targetId.takeUnless { defect == OB_COMPARE_IGNORES_TARGET_ID },
        workloadIdentity = binding.workloadIdentity.takeUnless { defect == OB_COMPARE_IGNORES_WORKLOAD },
        technicalAccounts = binding.technicalAccounts.takeUnless { defect == OB_COMPARE_IGNORES_ACCOUNTS }
            .orEmpty(),
    )

    private fun record(
        tenantId: TenantId,
        outcome: String,
        old: List<OperatorBinding>,
        new: List<OperatorBinding>,
        removedIds: List<String>,
        changedBy: Actor?,
        reason: String? = null,
    ) {
        val before = old.associateBy { it.bindingId }
        val after = new.associateBy { it.bindingId }
        val added = after.keys - before.keys
        val unknown = removedIds.filter { it !in before }.takeIf { outcome == "EXECUTED" }.orEmpty()
        val removed = (before.keys - after.keys) + unknown
        val changed = (after.keys intersect before.keys).filter {
            form(before.getValue(it)) != form(after.getValue(it))
        }
        val swapped = defect == OB_EVENT_SWAPS_ADDED_AND_REMOVED
        val ids = listOfNotNull("added=$added", "removed=$removed", "changed=$changed", reason)
        events.getOrPut(key(tenantId)) { ArrayList() } += BindingChange(
            outcome, eventActor(outcome, changedBy), if (swapped) removed.toSet() else added,
            if (swapped) added else removed.toSet(),
            if (defect == OB_EVENT_OMITS_CHANGED) emptySet() else changed.toSet(),
            (ids + leaks(new)).joinToString(" "),
        )
    }

    private fun eventActor(outcome: String, changedBy: Actor?): Actor {
        val default = Actor("system", if (defect == OB_EVENT_DEFAULT_ACTOR_WRONG) "allowlist" else "operator-binding")
        val executed = outcome == "EXECUTED"
        val given = when (defect) {
            OB_EVENT_ACTOR_IGNORES_CHANGED_BY -> null
            OB_REJECT_ACTOR_IGNORES_CHANGED_BY -> changedBy.takeIf { executed }
            else -> changedBy
        }
        val unchecked = defect == (if (executed) OB_CHANGE_ACTOR_UNCHECKED else OB_REJECT_ACTOR_UNCHECKED)
        return (if (unchecked) given else ActingPrincipal.of(given)) ?: default
    }

    private fun leaks(bindings: List<OperatorBinding>): List<String> = bindings.flatMap { binding ->
        listOfNotNull(
            binding.location.takeIf { defect == OB_EVENT_NAMES_LOCATION },
            binding.endpoints.firstOrNull()?.host.takeIf { defect == OB_EVENT_NAMES_HOST },
            binding.secretRefs.firstOrNull()?.name.takeIf { defect == OB_EVENT_NAMES_SECRET },
        )
    }
}
