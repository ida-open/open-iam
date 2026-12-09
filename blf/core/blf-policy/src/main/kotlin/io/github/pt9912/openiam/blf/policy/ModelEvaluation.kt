package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID

internal data class ModelRule(
    val typeId: String?,
    val actions: Set<String>,
    val attributes: Set<String>?,
    val prohibited: Boolean,
    val condition: Expr?,
    val permission: String?,
    val path: List<ModelPathStep>,
    val relationTypes: Set<String>?,
    val target: ModelTarget?,
)

internal data class ModelTarget(val typeId: String?, val path: List<ModelPathStep>, val condition: Expr?)

internal data class ModelRules(
    val rules: List<ModelRule>,
    val protected: Map<Pair<String, String>, Outcome>,
    val relationTargets: Map<String, String>,
) {
    fun decide(request: PolicyRequest, view: PolicyReadView): Outcome {
        if (request.subject.identity?.active == false) return Outcome.DENY
        val identity = request.subject.identity?.let { UUID.fromString(it.identityId) }
        val subject = identity?.let { view.find("identity", it) }
        if (identity != null && subject == null) return Outcome.DENY
        val resource = request.resource
        val stored = if (resource.kind == ResourceKind.OBJECT) {
            view.find(checkNotNull(resource.typeId), checkNotNull(resource.objectId)) ?: return Outcome.DENY
        } else null
        val targetType = relationTargets[resource.relationTypeId]
        if (request.action.startsWith("relation.") && (targetType == null || resource.targetId == null)) {
            return Outcome.DENY
        }
        val target = targetType?.let { type -> resource.targetId?.let { view.find(type, it) } }
        if (resource.targetId != null && target == null) return Outcome.DENY
        val values = ModelValues(
            stored?.properties ?: resource.proposed.orEmpty(), subject?.properties, target?.properties,
        )
        val evaluation = ModelEvaluation(request, view, values, true)
        val withDormant = decide(evaluation, request, identity, targetType)
        if (!evaluation.graph.sawDormant) return withDormant
        val withoutDormant = decide(ModelEvaluation(request, view, values, false), request, identity, targetType)
        return if (withDormant == withoutDormant) withDormant
            else if (withDormant == Outcome.DENY || withoutDormant == Outcome.DENY) Outcome.DENY else Outcome.HIDE
    }

    private fun decide(
        evaluation: ModelEvaluation, request: PolicyRequest, identity: UUID?, targetType: String?,
    ): Outcome {
        val resource = request.resource
        val allowed = ArrayList<ModelRule>()
        var prohibited = false
        for (rule in rules) {
            if (request.action !in rule.actions || !matchesResource(rule, request)) continue
            if (rule.attributes != null && resource.attributeId !in rule.attributes) continue
            if (rule.relationTypes != null && resource.relationTypeId !in rule.relationTypes) continue
            if (!rule.prohibited && request.subject.process != null) continue
            val permission = rule.permission == null || (identity != null && request.subject.roles.any {
                rule.permission in it.permissions
            })
            val path = evaluation.path(rule.path, identity, rule.prohibited)
            val condition = evaluation.matches(rule.condition, rule.prohibited)
            val target = evaluation.target(rule.target, targetType, identity, rule.prohibited)
            if (permission && path && condition && target) {
                if (rule.prohibited) prohibited = true else allowed.add(rule)
            }
        }
        return result(request, prohibited, allowed)
    }

    private fun result(request: PolicyRequest, prohibited: Boolean, allowed: List<ModelRule>): Outcome {
        val resource = request.resource
        val reading = request.action == "attribute.read"
        if (!reading && request.action != "attribute.write") {
            val matching = if (request.action.startsWith("relation.") && resource.explicit) {
                allowed.any { it.relationTypes != null }
            } else allowed.isNotEmpty()
            return if (!prohibited && matching) Outcome.ALLOW else Outcome.DENY
        }
        val denied = protected[resource.typeId to resource.attributeId]
        if (resource.explicit || denied != null) {
            if (!prohibited && allowed.any { it.attributes != null }) return Outcome.ALLOW
            return if (reading) denied ?: Outcome.HIDE else Outcome.DENY
        }
        return if (!prohibited) Outcome.ALLOW else if (reading) Outcome.HIDE else Outcome.DENY
    }

    private fun matchesResource(rule: ModelRule, request: PolicyRequest): Boolean =
        if (rule.typeId == null) request.resource.kind == ResourceKind.TENANT
        else rule.typeId == request.resource.typeId
}

private data class ModelValues(
    val resource: Map<String, ObjectValue>,
    val subject: Map<String, ObjectValue>?,
    val target: Map<String, ObjectValue>?,
)

private class ModelEvaluation(
    private val request: PolicyRequest,
    view: PolicyReadView,
    private val values: ModelValues,
    includeDormant: Boolean,
) {
    private var effort = 0
    val graph = ModelPath(view, includeDormant) { step() }

    fun path(steps: List<ModelPathStep>, identity: UUID?, prohibited: Boolean): Boolean {
        if (steps.isEmpty()) return true
        if (identity == null) return false
        return when (request.resource.kind) {
            ResourceKind.ALL_OF_TYPE -> prohibited
            ResourceKind.ANY_OF_TYPE -> !prohibited
            ResourceKind.NEW -> prohibited &&
                graph.matchesProposed(request.resource.proposedRelations.orEmpty(), identity, steps)
            ResourceKind.OBJECT -> graph.matches(
                PathNode(checkNotNull(request.resource.typeId), checkNotNull(request.resource.objectId)),
                identity, steps,
            )
            else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
    }

    fun target(target: ModelTarget?, actualType: String?, identity: UUID?, prohibited: Boolean): Boolean {
        if (target == null) return true
        val typeMatches = target.typeId == null || target.typeId == actualType
        val node = actualType?.let { type -> request.resource.targetId?.let { PathNode(type, it) } }
        val pathMatches = target.path.isEmpty() ||
            (node != null && identity != null && graph.matches(node, identity, target.path))
        val condition = matches(target.condition, prohibited)
        return typeMatches && pathMatches && condition
    }

    fun matches(expression: Expr?, prohibited: Boolean): Boolean {
        if (expression == null) return true
        val names = attributes(expression)
        if (names.any { '.' !in it }) {
            when (request.resource.kind) {
                ResourceKind.ALL_OF_TYPE -> return prohibited
                ResourceKind.ANY_OF_TYPE -> return !prohibited
                else -> Unit
            }
        }
        if (names.any(::missingSource)) return prohibited
        val value = evaluate(expression)
        return if (value is TypedValue.Bool) value.value else prohibited
    }

    private fun attributes(expr: Expr): List<String> = when (expr) {
        is Expr.Attr -> listOf(expr.name)
        is Expr.Call -> expr.args.flatMap(::attributes)
        is Expr.Literal, is Expr.DecimalLiteral -> emptyList()
    }

    private fun missingSource(name: String): Boolean = when {
        name.startsWith("subject.") -> values.subject == null
        name.startsWith("target.") -> values.target == null
        name == "principal.principalType" -> request.call == null || request.subject.principal == null
        name.startsWith("principal.") -> request.subject.principal == null
        name.startsWith("call.") -> request.call == null
        else -> false
    }

    private fun evaluate(expr: Expr): ObjectValue? {
        step()
        val value = when (expr) {
            is Expr.Literal -> expr.value
            is Expr.DecimalLiteral -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            is Expr.Attr -> read(expr.name)
            is Expr.Call -> operation(expr)
        }
        checkSize(value)
        return value
    }

    private fun read(name: String): ObjectValue? = when (name) {
        "call.permissions" -> ObjectValue.TextList(checkNotNull(request.call).permissions.sorted())
        "call.time" -> TypedValue.Text(checkNotNull(request.call).time.toString())
        "principal.systemRoles" -> ObjectValue.TextList(request.subject.systemRoles.map { it.roleId }.sorted())
        "principal.issuer" -> request.subject.principal?.issuer?.let { TypedValue.Text(it) }
        "principal.principalId" -> request.subject.principal?.principalId?.let { TypedValue.Text(it) }
        "principal.principalType" -> request.subject.principal?.principalType?.let { TypedValue.Text(it) }
        else -> readAttribute(name)
    }

    private fun readAttribute(name: String): ObjectValue? {
        val value = when {
            name.startsWith("subject.") -> values.subject?.get(name.substringAfter('.'))
            name.startsWith("target.") -> values.target?.get(name.substringAfter('.'))
            name in request.resource.proposedProtected.orEmpty() -> UndeterminedValue
            else -> values.resource[name]
        }
        return if (value is PseudonymizedValue) UndeterminedValue else value
    }

    private fun operation(expr: Expr.Call): ObjectValue? {
        val args = expr.args.map(::evaluate)
        val attr = expr.args.singleOrNull() as? Expr.Attr
        if (attr != null && attr.name in request.resource.proposedProtected.orEmpty()) {
            if (expr.op == "exists") return TypedValue.Bool(true)
            if (expr.op == "isNull") return TypedValue.Bool(false)
        }
        if (args.any { it == UndeterminedValue }) return UndeterminedValue
        if (expr.op == "coalesce") return args.firstOrNull { it != null }
        if (expr.op == "exists") {
            val value = args.single()
            return TypedValue.Bool(value != null && (value !is ObjectValue.TextList || value.values.isNotEmpty()))
        }
        if (expr.op == "isNull") return TypedValue.Bool(args.single() == null)
        if (args.any { it == null }) return UndeterminedValue
        return apply(expr.op, args)
    }

    private fun apply(op: String, args: List<ObjectValue?>): TypedValue.Bool {
        val actual = when (op) {
            "eq" -> args[0] == args[1]
            "ne" -> args[0] != args[1]
            "not" -> !(args.single() as TypedValue.Bool).value
            "and" -> args.all { (it as TypedValue.Bool).value }
            "or" -> args.any { (it as TypedValue.Bool).value }
            "containsItem" -> {
                val list = (args[0] as ObjectValue.TextList).values
                step(list.size)
                (args[1] as TypedValue.Text).value in list
            }
            else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
        return TypedValue.Bool(actual)
    }

    private fun step(count: Int = 1) {
        effort += count
        if (effort > MAX_EFFORT) throw BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)
    }

    private fun checkSize(value: ObjectValue?) {
        val bytes = when (value) {
            is TypedValue.Text -> value.value.toByteArray(Charsets.UTF_8).size.toLong()
            is ObjectValue.TextList -> value.values.sumOf { it.toByteArray(Charsets.UTF_8).size.toLong() }
            else -> 0
        }
        if (bytes > MAX_VALUE_BYTES) throw BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)
    }

    private companion object {
        const val MAX_EFFORT = 10_000
        const val MAX_VALUE_BYTES = 1_048_576
    }
}
