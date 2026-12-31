package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.testing.Determination
import io.github.pt9912.openiam.blf.testing.Determination.Effect
import io.github.pt9912.openiam.blf.testing.PolicyDeterminations
import io.github.pt9912.openiam.blf.testing.PolicyModelPlacement
import java.util.UUID

/** Festlegungen je Mandant im Speicher, von allen Instanzen der Umsetzung geteilt. */
class MemoryDeterminations(private val defect: PolicyDefect? = null) : PolicyDeterminations, PolicyModelPlacement {
    private val byTenant = HashMap<TenantId, MutableList<Determination>>()
    private val models = HashMap<TenantId, ModelStand>()

    @Volatile
    var available = true
        private set

    @Synchronized
    override fun determine(tenantId: TenantId, determination: Determination) {
        byTenant.getOrPut(tenantId) { ArrayList() } += determination
    }

    @Synchronized
    override fun revoke(tenantId: TenantId, determination: Determination) {
        if (defect == PolicyDefect.POLICY_REVOKE_ALL_TENANTS) {
            byTenant.values.forEach { it.remove(determination) }
        } else {
            byTenant[tenantId]?.remove(determination)
        }
    }

    override fun setAvailable(available: Boolean) {
        this.available = available
    }

    @Synchronized
    override fun placeModel(tenantId: TenantId, stand: ModelStand) {
        models[tenantId] = stand
    }

    @Synchronized
    fun modelOf(tenantId: TenantId): ModelStand? =
        if (defect == PolicyDefect.POLICY_DENY_MODEL_FROM_OTHER_TENANT) {
            models.entries.firstOrNull { it.key != tenantId }?.value
        } else {
            models[tenantId]
        }

    @Synchronized
    fun of(tenantId: TenantId): List<Determination> = byTenant[tenantId].orEmpty().toList()

    @Synchronized
    fun all(): List<Determination> = byTenant.values.flatten()

    @Synchronized
    fun remove(tenantId: TenantId) {
        byTenant.remove(tenantId)
    }

    @Synchronized
    fun removeAll() = byTenant.clear()
}

/** Bedingung einer Festlegung an einen Wert: keine, nicht erfüllt, mit bekanntem oder mit unbekanntem Wert. */
private enum class Condition { NONE, ABSENT, KNOWN, UNKNOWN }

/**
 * `PolicyPort` im Speicher über [store]. Allein mit [PolicyDefect.POLICY_DECISION_CACHED] hält eine Instanz ihre
 * Entscheidungen.
 */
class MemoryPolicy(private val store: MemoryDeterminations, private val defect: PolicyDefect?) : PolicyPort {
    private val cache = HashMap<PolicyRequest, PolicyDecision>()
    private val seen = HashMap<Pair<String, UUID>, ObjectInstance?>()
    private val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)

    @Synchronized
    override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        when (defect) {
            PolicyDefect.POLICY_READ_FAILURE_AS_DENY -> return readFailureAsDenial(view, request)
            PolicyDefect.POLICY_SWALLOWS_READ_TRANSACTION,
            PolicyDefect.POLICY_SWALLOWS_READ_SCOPE,
            PolicyDefect.POLICY_SWALLOWS_READ_ERROR,
            -> return readBoundaryAsUnavailable(view, request)
            PolicyDefect.POLICY_DECISION_CACHED -> Unit
            else -> return evaluate(view, request)
        }
        return cache.getOrPut(request) { evaluate(view, request) }
    }

    private fun readFailureAsDenial(view: PolicyReadView, request: PolicyRequest): PolicyDecision = try {
        evaluate(view, request)
    } catch (failure: IllegalStateException) {
        PolicyDecision(Outcome.DENY)
    }

    private fun readBoundaryAsUnavailable(view: PolicyReadView, request: PolicyRequest): PolicyDecision = try {
        evaluate(view, request)
    } catch (failure: TransactionFailed) {
        if (defect != PolicyDefect.POLICY_SWALLOWS_READ_TRANSACTION) throw failure
        failed
    } catch (failure: ScopeViolation) {
        if (defect != PolicyDefect.POLICY_SWALLOWS_READ_SCOPE) throw failure
        failed
    } catch (failure: Error) {
        if (defect != PolicyDefect.POLICY_SWALLOWS_READ_ERROR) throw failure
        failed
    }

    override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>): List<PolicyDecision> {
        val decisions = requests.map { decide(view, it) }
        return when {
            defect == PolicyDefect.POLICY_BATCH_REVERSED -> decisions.reversed()
            defect == PolicyDefect.POLICY_BATCH_TOO_FEW_ON_OUTAGE && !store.available -> decisions.drop(1)
            defect == PolicyDefect.POLICY_BATCH_TOO_MANY_ON_OUTAGE && !store.available -> decisions + decisions
            else -> decisions
        }
    }

    override fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest): PolicyDecision {
        if (!store.available) return unavailable()
        val fromTenants = defect == PolicyDefect.POLICY_INSTALLATION_FROM_TENANTS &&
            store.all().any { it.effect == Effect.ALLOWANCE && it.action == request.action }
        return PolicyDecision(if (fromTenants) Outcome.ALLOW else Outcome.DENY)
    }

    override fun deleteTenant(tenantId: TenantId) {
        when (defect) {
            PolicyDefect.POLICY_DELETE_NOOP -> Unit
            PolicyDefect.POLICY_DELETE_ALL_TENANTS -> store.removeAll()
            PolicyDefect.POLICY_DELETE_NOT_IDEMPOTENT -> {
                check(store.of(tenantId).isNotEmpty()) { "Mandant ohne Festlegungen" }
                store.remove(tenantId)
            }
            else -> store.remove(tenantId)
        }
    }

    private fun unavailable(): PolicyDecision = when (defect) {
        PolicyDefect.POLICY_FAIL_OPEN -> PolicyDecision(Outcome.ALLOW)
        PolicyDefect.POLICY_UNAVAILABLE_AS_DENY -> PolicyDecision(Outcome.DENY)
        PolicyDefect.POLICY_UNAVAILABLE_AS_ERROR -> throw Error("Fehler der Laufzeit")
        PolicyDefect.POLICY_THROWS_ON_OUTAGE -> throw IllegalStateException("Festlegungen nicht erreichbar")
        else -> failed
    }

    private fun evaluate(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        if (!store.available) return unavailable()
        if (request.subject.identity?.active == false && defect != PolicyDefect.POLICY_INACTIVE_ALLOWED) {
            return PolicyDecision(Outcome.DENY)
        }
        if (!present(view, request)) return denial(view, request)
        val pool = if (defect == PolicyDefect.POLICY_IGNORES_TENANT) store.all() else store.of(request.tenantId)
        val relevant = pool.filter { it.action == request.action && concerns(it, request) }
        val prohibited = relevant.any { it.effect == Effect.PROHIBITION && holds(it, request, view) }
        val allowed = relevant.any { it.effect == Effect.ALLOWANCE && holds(it, request, view) }
        val fromObject = defect == PolicyDefect.POLICY_EXPLICIT_FROM_OBJECT && request.resource.explicit &&
            request.action == ATTRIBUTE_READ && pool.any { it.action == "object.read" && covers(it, request.resource) }
        val outcome = outcome(request, prohibited, allowed || fromObject)
        return if (outcome == Outcome.DENY) denial(view, request) else PolicyDecision(outcome)
    }

    /**
     * Ob die zugeordnete Identität und bei `relation.*` das Ziel in der Sicht des Mandanten vorhanden sind
     * (SPEC-382 Nr. 1 c) und h)). Die Identität ist ein Objekt des Typs `identity` mit ihrer `identityId` als Kennung;
     * die Beziehungen der Fälle verbinden Objekte desselben Typs, also liest das Double das Ziel im Typ der Ressource.
     */
    private fun present(view: PolicyReadView, request: PolicyRequest): Boolean {
        val identity = request.subject.identity?.identityId
        val identityKnown = identity == null || defect == PolicyDefect.POLICY_UNKNOWN_IDENTITY_ALLOWED ||
            exists(view, IDENTITY_TYPE, uuidOrNull(identity), defect == PolicyDefect.POLICY_IDENTITY_ACROSS_TENANTS)
        val resource = request.resource
        val acrossTenants = defect == PolicyDefect.POLICY_TARGET_ACROSS_TENANTS
        val targetKnown = !request.action.startsWith("relation.") ||
            defect == PolicyDefect.POLICY_UNKNOWN_TARGET_ALLOWED ||
            exists(view, resource.typeId.orEmpty(), resource.targetId, acrossTenants)
        return identityKnown && targetKnown
    }

    private fun uuidOrNull(text: String): UUID? = runCatching { UUID.fromString(text) }.getOrNull()

    /** Ob die Sicht das Objekt führt; mit [anyTenant] genügt ein Objekt in einem anderen Mandanten. */
    private fun exists(view: PolicyReadView, typeId: String, id: UUID?, anyTenant: Boolean): Boolean {
        if (id == null) return false
        if (view.find(typeId, id) != null) return true
        return anyTenant && (view as? MemoryPolicyView)?.knowsForeignObject(typeId, id) == true
    }

    private fun denial(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        val resource = request.resource
        val denied = PolicyDecision(Outcome.DENY, model = store.modelOf(request.tenantId))
        if (defect != PolicyDefect.POLICY_DENY_LEAKS_CODE && defect != PolicyDefect.POLICY_DENY_LEAKS_MODEL) return denied
        val foreign = (view as? MemoryPolicyView)?.knowsForeignObject(resource.typeId, resource.objectId) == true
        if (!foreign) return denied
        return if (defect == PolicyDefect.POLICY_DENY_LEAKS_CODE) denied.copy(code = ErrorCode.ACCESS_DENIED)
        else denied.copy(model = ModelStand("foreign", "1.0.0", 1))
    }

    private fun outcome(request: PolicyRequest, prohibited: Boolean, allowed: Boolean): Outcome {
        val read = request.action == ATTRIBUTE_READ
        val permitted = request.action in request.call?.permissions.orEmpty() &&
            defect == PolicyDefect.POLICY_PERMISSIONS_ALLOW
        return when {
            prohibited -> if (read && defect != PolicyDefect.POLICY_HIDE_AS_DENY) Outcome.HIDE else Outcome.DENY
            allowed || permitted || defect == PolicyDefect.POLICY_ALLOW_BY_DEFAULT -> Outcome.ALLOW
            read && (request.resource.explicit || defect != PolicyDefect.POLICY_ATTRIBUTE_DEFAULT_DENY) -> Outcome.HIDE
            else -> Outcome.DENY
        }
    }

    /** Wer fragt (Principal, Identität, Prozess) und ob ein `call` vorliegt, soweit die Festlegung es verlangt. */
    private fun concerns(determination: Determination, request: PolicyRequest): Boolean {
        val subject = request.subject
        val process = subject.process
        val processFits = if (process != null) {
            determination.process == process || defect == PolicyDefect.POLICY_PROCESS_ANY
        } else {
            determination.process == null || defect == PolicyDefect.POLICY_PRINCIPAL_MATCHES_PROCESS
        }
        val wanted = determination.principal
        val principalFits = wanted == null ||
            (subject.principal?.let { it.issuer == wanted.issuer && it.principalId == wanted.principalId } == true)
        val identityFits = determination.identityId == null || subject.identity?.identityId == determination.identityId
        val callFits = !determination.requiresCall || request.call != null ||
            defect == PolicyDefect.POLICY_REQUIRES_CALL_IGNORED
        return processFits && principalFits && identityFits && callFits
    }

    /** Ob die Festlegung die Ressource trifft und ihre Bedingung an Attribut, Art und Ziel oder Wert erfüllt ist. */
    private fun holds(determination: Determination, request: PolicyRequest, view: PolicyReadView): Boolean {
        val resource = request.resource
        if (!covers(determination, resource)) return false
        return when {
            request.action.startsWith("attribute.") || request.action.startsWith("calculated.value.") ->
                namesAttribute(determination, resource)
            request.action.startsWith("relation.") -> namesRelation(determination, resource)
            else -> when (condition(determination, resource, view)) {
                Condition.NONE, Condition.KNOWN -> true
                Condition.ABSENT -> false
                Condition.UNKNOWN -> unknownCounts(determination)
            }
        }
    }

    /** Ein unbekannter Wert lässt ein Verbot zutreffen und eine Erlaubnis nicht (SPEC-382 Nr. 1 h)). */
    private fun unknownCounts(determination: Determination): Boolean = when (defect) {
        PolicyDefect.POLICY_UNKNOWN_VALUE_ALLOWS -> true
        PolicyDefect.POLICY_UNKNOWN_VALUE_NOT_PROHIBITING -> false
        else -> determination.effect == Effect.PROHIBITION
    }

    private fun covers(determination: Determination, resource: Resource): Boolean {
        val sameType = determination.typeId != null && determination.typeId == resource.typeId
        val prohibition = determination.effect == Effect.PROHIBITION
        val typewide = determination.objectId == null
        return when (resource.kind) {
            ResourceKind.OBJECT -> sameType && (typewide || determination.objectId == resource.objectId)
            ResourceKind.NEW -> sameType && typewide
            ResourceKind.ALL_OF_TYPE -> sameType && allOfCovers(prohibition, typewide)
            ResourceKind.ANY_OF_TYPE -> sameType && anyOfCovers(prohibition, typewide)
            ResourceKind.TENANT -> determination.typeId == null && typewide
            ResourceKind.RECORD -> false
        }
    }

    private fun allOfCovers(prohibition: Boolean, typewide: Boolean): Boolean = when {
        typewide -> true
        prohibition -> defect != PolicyDefect.POLICY_ALL_OF_IGNORES_OBJECT_PROHIBITION
        else -> defect == PolicyDefect.POLICY_ALL_OF_FROM_OBJECT
    }

    private fun anyOfCovers(prohibition: Boolean, typewide: Boolean): Boolean =
        if (prohibition) typewide else typewide || defect != PolicyDefect.POLICY_ANY_OF_NEEDS_TYPEWIDE

    private fun explicitRequired(resource: Resource) =
        resource.explicit && defect != PolicyDefect.POLICY_EXPLICIT_IGNORED

    private fun namesAttribute(determination: Determination, resource: Resource): Boolean {
        val general = determination.attributeId == null
        val named = !general && determination.attributeId == resource.attributeId
        return named || (general && (!explicitRequired(resource) || determination.effect == Effect.PROHIBITION))
    }

    private fun namesRelation(determination: Determination, resource: Resource): Boolean {
        val typeFits = determination.relationTypeId == null || determination.relationTypeId == resource.relationTypeId
        val targetFits = determination.targetId == null || determination.targetId == resource.targetId
        val general = determination.relationTypeId == null
        val needsName = explicitRequired(resource) && determination.effect == Effect.ALLOWANCE
        return typeFits && targetFits && (!general || !needsName)
    }

    private fun condition(determination: Determination, resource: Resource, view: PolicyReadView): Condition {
        val attributeId = determination.attributeId
        val relationTypeId = determination.relationTypeId
        return when {
            attributeId != null -> attributeCondition(attributeId, resource, view)
            relationTypeId != null -> relationCondition(relationTypeId, determination.targetId, resource)
            else -> Condition.NONE
        }
    }

    private fun attributeCondition(attributeId: String, resource: Resource, view: PolicyReadView): Condition {
        if (resource.kind == ResourceKind.NEW) {
            val ignored = defect == PolicyDefect.POLICY_PROPOSED_IGNORED
            return when {
                ignored -> Condition.ABSENT
                resource.proposed.orEmpty().containsKey(attributeId) -> Condition.KNOWN
                attributeId in resource.proposedProtected.orEmpty() -> Condition.UNKNOWN
                else -> Condition.ABSENT
            }
        }
        val objectId = resource.objectId
        if (resource.kind != ResourceKind.OBJECT || objectId == null) return Condition.ABSENT
        return when (read(view, resource.typeId.orEmpty(), objectId)?.properties?.get(attributeId)) {
            null -> Condition.ABSENT
            UndeterminedValue, is PseudonymizedValue -> Condition.UNKNOWN
            else -> Condition.KNOWN
        }
    }

    /** Liest über die Sicht; die Mandantenmutation ersetzt nur einen erfolgreichen Leseausgang. */
    private fun read(view: PolicyReadView, typeId: String, objectId: UUID): ObjectInstance? {
        val scoped = view.find(typeId, objectId)
        if (defect != PolicyDefect.POLICY_READS_OBJECT_ACROSS_TENANTS) return scoped
        val key = typeId to objectId
        if (key !in seen) seen[key] = scoped
        return seen[key]
    }

    private fun relationCondition(relationTypeId: String, targetId: UUID?, resource: Resource): Condition {
        val proposed = resource.proposedRelations.orEmpty()
        val met = resource.kind == ResourceKind.NEW && defect != PolicyDefect.POLICY_PROPOSED_IGNORED &&
            proposed.any { it.relationTypeId == relationTypeId && (targetId == null || it.targetId == targetId) }
        return if (met) Condition.KNOWN else Condition.ABSENT
    }

    private companion object {
        const val ATTRIBUTE_READ = "attribute.read"
        const val IDENTITY_TYPE = "identity"
    }
}
