package beispiel

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.testing.Determination
import io.github.pt9912.openiam.blf.testing.Determination.Effect
import io.github.pt9912.openiam.blf.testing.ObjectSeed
import io.github.pt9912.openiam.blf.testing.PolicyContract
import io.github.pt9912.openiam.blf.testing.PolicyDeterminations
import io.github.pt9912.openiam.blf.testing.PolicyFindFailureControl
import io.github.pt9912.openiam.blf.testing.PolicyModelPlacement
import io.github.pt9912.openiam.blf.testing.PolicySubject
import java.util.UUID

internal fun policybeleg(): String {
    val run = { violated: Boolean ->
        PolicyContract.run("beispiel-policy") {
            val state = PolicyState()
            val records = PolicyObjects()
            PolicySubject(
                BeispielPolicy(state, violated), BeispielPolicy(state, violated), state, records, records, records,
            )
        }
    }
    // POL-CT-06 braucht die Identitätszuordnung und entscheidende Handlung des Autorisierungsschritts.
    val fixtures = numbered("POL-CT", 19) - "POL-CT-06" +
        listOf("POL-CT-26", "POL-CT-24", "POL-CT-25", "ISO-01", "ISO-03")
    return beleg("OWN-ADAPTER-04", run(false), run(true), fixtures, "POL-CT-05")
}

private class PolicyState : PolicyDeterminations, PolicyModelPlacement {
    private val byTenant = mutableMapOf<TenantId, MutableSet<Determination>>()
    private val models = mutableMapOf<TenantId, ModelStand>()
    var reachable = true
        private set

    override fun determine(tenantId: TenantId, determination: Determination) {
        byTenant.getOrPut(tenantId, ::mutableSetOf).add(determination)
    }

    override fun revoke(tenantId: TenantId, determination: Determination) {
        byTenant[tenantId]?.remove(determination)
    }

    override fun setAvailable(available: Boolean) {
        this.reachable = available
    }

    override fun placeModel(tenantId: TenantId, stand: ModelStand) {
        models[tenantId] = stand
    }

    fun rules(tenant: TenantId): Set<Determination> = byTenant[tenant].orEmpty()

    fun model(tenant: TenantId): ModelStand? = models[tenant]

    fun remove(tenant: TenantId) {
        byTenant.remove(tenant)
        models.remove(tenant)
    }
}

private class BeispielPolicy(
    private val state: PolicyState,
    private val acceptInactive: Boolean,
) : PolicyPort {
    override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
        if (view.scope != TransactionScope.Tenant(request.tenantId)) throw ScopeViolation()
        if (!state.reachable) return unavailable()
        val model = state.model(request.tenantId)
        if (!acceptInactive && request.subject.identity?.active == false) return PolicyDecision(Outcome.DENY, model = model)
        if (!present(view, request)) return PolicyDecision(Outcome.DENY, model = model)
        val matching = state.rules(request.tenantId).filter {
            matchesSubject(it, request) && matchesResource(it, request, view)
        }
        return PolicyDecision(outcome(matching, request), model = model)
    }

    /** Ein Attribut ohne Festlegung fehlt im Abruf (`HIDE`); `DENY` verweigerte den ganzen Abruf (SPEC-382 Nr. 9 d)). */
    private fun outcome(matching: List<Determination>, request: PolicyRequest): Outcome {
        val prohibitions = matching.filter { it.effect == Effect.PROHIBITION }
        val anyOfType = request.resource.kind == ResourceKind.ANY_OF_TYPE
        val hasBlock = prohibitions.any { !anyOfType || it.objectId == null }
        val hasAllowance = matching.any { rule ->
            rule.effect == Effect.ALLOWANCE && (!anyOfType || prohibitions.none { it.objectId == rule.objectId })
        }
        return when {
            (hasBlock || !hasAllowance) && request.action == "attribute.read" -> Outcome.HIDE
            hasBlock || !hasAllowance -> Outcome.DENY
            else -> Outcome.ALLOW
        }
    }

    override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>): List<PolicyDecision> =
        requests.map { decide(view, it) }

    /**
     * Identität und Ziel einer Frage `relation.*` müssen im Mandanten der Anfrage bestehen. Eine Identität ist ein
     * Objekt des Typs `identity`; die Beziehungen dieses Beispiels verbinden Objekte desselben Typs.
     */
    private fun present(view: PolicyReadView, request: PolicyRequest): Boolean {
        val identity = request.subject.identity?.identityId
        val identityKnown = identity == null ||
            runCatching { UUID.fromString(identity) }.getOrNull()?.let { view.find("identity", it) } != null
        val resource = request.resource
        val target = resource.targetId
        val targetKnown = !request.action.startsWith("relation.") ||
            target != null && view.find(checkNotNull(resource.typeId), target) != null
        return identityKnown && targetKnown
    }

    override fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest): PolicyDecision {
        if (view.scope != TransactionScope.Installation) throw ScopeViolation()
        return if (state.reachable) PolicyDecision(Outcome.DENY) else unavailable()
    }

    override fun deleteTenant(tenantId: TenantId) {
        state.remove(tenantId)
    }

    private fun unavailable() = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)

    private fun matchesSubject(rule: Determination, request: PolicyRequest): Boolean =
        rule.action == request.action && rule.process == request.subject.process &&
            (rule.principal == null || rule.principal == request.subject.principal) &&
            (rule.identityId == null || rule.identityId == request.subject.identity?.identityId) &&
            (!rule.requiresCall || request.call != null)

    private fun matchesResource(rule: Determination, request: PolicyRequest, view: PolicyReadView): Boolean {
        val resource = request.resource
        if (rule.typeId != resource.typeId || !matchesObject(rule, resource.kind, resource.objectId)) return false
        return when {
            request.action.startsWith("attribute.") || request.action.startsWith("calculated.value.") ->
                if (rule.attributeId == null) !resource.explicit else rule.attributeId == resource.attributeId
            request.action.startsWith("relation.") ->
                (if (rule.relationTypeId == null) !resource.explicit else rule.relationTypeId == resource.relationTypeId) &&
                    (rule.targetId == null || rule.targetId == resource.targetId)
            else -> valueApplies(rule, request, view) &&
                (rule.relationTypeId == null || resource.proposedRelations.orEmpty().any {
                    it.relationTypeId == rule.relationTypeId && (rule.targetId == null || it.targetId == rule.targetId)
                })
        }
    }

    private fun matchesObject(rule: Determination, kind: ResourceKind, id: UUID?): Boolean = when {
        rule.objectId == null || kind == ResourceKind.ANY_OF_TYPE -> true
        kind == ResourceKind.ALL_OF_TYPE -> rule.effect == Effect.PROHIBITION
        else -> rule.objectId == id
    }

    private fun valueApplies(rule: Determination, request: PolicyRequest, view: PolicyReadView): Boolean {
        val attribute = rule.attributeId ?: return true
        val resource = request.resource
        if (attribute in resource.proposedProtected.orEmpty()) return rule.effect == Effect.PROHIBITION
        val value = when (resource.kind) {
            ResourceKind.NEW -> resource.proposed?.get(attribute)
            ResourceKind.OBJECT -> view.find(checkNotNull(resource.typeId), checkNotNull(resource.objectId))
                ?.properties?.get(attribute)
            else -> null
        }
        return when (value) {
            null -> false
            is UndeterminedValue, is PseudonymizedValue -> rule.effect == Effect.PROHIBITION
            else -> true
        }
    }
}

private class PolicyObjects : PolicyDataSource, UnitOfWork, ObjectSeed, PolicyFindFailureControl {
    private val byTenant = mutableMapOf<TenantId, MutableMap<UUID, ObjectInstance>>()
    private var findFault: Throwable? = null

    override fun setFindFailure(failure: Throwable?) {
        findFault = failure
    }

    private class Work(override val scope: TransactionScope) : Transaction {
        private val thread = Thread.currentThread()
        var open = true

        fun checkScope(expected: TransactionScope = scope) {
            if (!open || thread != Thread.currentThread() || scope != expected) throw ScopeViolation()
        }
    }

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val transaction = Work(scope)
        try {
            return work(transaction)
        } finally {
            transaction.open = false
        }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, instance: ObjectInstance) {
        (tx as Work).checkScope(TransactionScope.Tenant(tenantId))
        if (instance.tenantId != tenantId) throw ScopeViolation()
        byTenant.getOrPut(tenantId, ::mutableMapOf)[instance.id] = instance
    }

    override fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView {
        (tx as Work).checkScope(scope)
        val rows = (scope as? TransactionScope.Tenant)?.let { byTenant[it.tenantId] }.orEmpty()
        return object : PolicyReadView {
            override val scope = scope
            override val transaction = tx

            override fun find(typeId: String, objectId: UUID): ObjectInstance? {
                tx.checkScope()
                findFault?.let { throw it }
                return rows[objectId]?.takeIf { it.typeId == typeId }
            }

            override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> {
                tx.checkScope()
                return rows.values.filter { it.typeId == typeId && (after == null || it.id.toString() > after.toString()) }
                    .sortedBy { it.id.toString() }.take(limit)
            }

            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long {
                tx.checkScope()
                return 0
            }

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
                emptyList<EqualityForm>()

            override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
                List<EqualityForm>? = find(typeId, objectId)?.let { emptyList() }

            override fun relations(
                relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
            ): List<ViewRelation> {
                tx.checkScope()
                return emptyList()
            }
        }
    }
}
