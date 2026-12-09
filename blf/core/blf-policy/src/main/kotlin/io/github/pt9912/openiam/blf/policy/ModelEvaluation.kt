package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.NumericExpressions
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
    val process: PolicyProcess?,
)

internal data class ModelTarget(val typeId: String?, val path: List<ModelPathStep>, val condition: Expr?)

internal data class ModelRules(
    val rules: List<ModelRule>,
    val protected: Map<Pair<String, String>, Outcome>,
    val relationTargets: Map<String, String>,
) {
    fun decide(request: PolicyRequest, view: PolicyReadView): Outcome {
        val inputs = inputs(request, view) ?: return Outcome.DENY
        val evaluation = ModelEvaluation(request, view, inputs.values, true)
        val withDormant = decide(evaluation, request, inputs)
        if (!evaluation.graph.sawDormant) return withDormant
        val withoutDormant = decide(ModelEvaluation(request, view, inputs.values, false), request, inputs)
        if (withDormant == withoutDormant) return withDormant
        return if (withDormant == Outcome.DENY || withoutDormant == Outcome.DENY) Outcome.DENY else Outcome.HIDE
    }

    private fun inputs(request: PolicyRequest, view: PolicyReadView): ModelInputs? {
        val caller = request.subject.identity
        if (caller?.active == false) return null
        val identity = caller?.let { UUID.fromString(it.identityId) }
        val subject = identity?.let { view.find("identity", it) ?: return null }
        val resource = request.resource
        val resourceValues = resourceValues(view, resource) ?: return null
        val targetType = relationTargets[resource.relationTypeId]
        if (request.action.startsWith("relation.") && (targetType == null || resource.targetId == null)) return null
        val target = resource.targetId?.let { view.find(targetType ?: return null, it) ?: return null }
        return ModelInputs(identity, targetType, ModelValues(resourceValues, subject?.properties, target?.properties))
    }

    private fun resourceValues(view: PolicyReadView, resource: Resource): Map<String, ObjectValue>? =
        if (resource.kind == ResourceKind.OBJECT) {
            view.find(checkNotNull(resource.typeId), checkNotNull(resource.objectId))?.properties
        } else resource.proposed.orEmpty()

    private fun decide(evaluation: ModelEvaluation, request: PolicyRequest, inputs: ModelInputs): Outcome {
        val allowed = ArrayList<ModelRule>()
        var prohibited = false
        for (rule in rules) {
            if (!applies(rule, request) || !matches(rule, evaluation, request, inputs)) continue
            if (rule.prohibited) prohibited = true else allowed.add(rule)
        }
        return result(request, prohibited, allowed)
    }

    private fun applies(rule: ModelRule, request: PolicyRequest): Boolean {
        val resource = request.resource
        if (request.action !in rule.actions || !matchesResource(rule, request)) return false
        if (rule.attributes != null && resource.attributeId !in rule.attributes) return false
        if (rule.relationTypes != null && resource.relationTypeId !in rule.relationTypes) return false
        return rule.process == request.subject.process || (rule.prohibited && rule.process == null)
    }

    private fun matches(
        rule: ModelRule, evaluation: ModelEvaluation, request: PolicyRequest, inputs: ModelInputs,
    ): Boolean {
        val permission = rule.permission == null || (inputs.identity != null && request.subject.roles.any {
            rule.permission in it.permissions
        })
        val path = evaluation.path(rule.path, inputs.identity, rule.prohibited)
        val condition = evaluation.matches(rule.condition, rule.prohibited)
        val target = evaluation.target(rule.target, inputs.targetType, inputs.identity, rule.prohibited)
        return permission && path && condition && target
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

private data class ModelInputs(val identity: UUID?, val targetType: String?, val values: ModelValues)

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
        is Expr.Literal, is Expr.DecimalLiteral, is Expr.DateTimeLiteral -> emptyList()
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
            is Expr.DecimalLiteral -> expr.value
            is Expr.DateTimeLiteral -> expr.value
            is Expr.Attr -> read(expr.name)
            is Expr.Call -> operation(expr)
        }
        checkSize(value)
        return value
    }

    private fun read(name: String): ObjectValue? = when (name) {
        "call.permissions" -> ObjectValue.TextList(checkNotNull(request.call).permissions.sorted())
        "call.time" -> ObjectValue.DateTime(checkNotNull(request.call).time)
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
        if (expr.op == "exists") return TypedValue.Bool(hasValue(args.single()))
        if (expr.op == "isNull") return TypedValue.Bool(args.single() == null)
        if (expr.op in NumericExpressions.arithmetic) {
            if (args.any { it == null }) return null
            return NumericExpressions.evaluate(expr.op, args.filterNotNull())
        }
        if (args.any { it == null }) return UndeterminedValue
        return apply(expr.op, args.filterNotNull())
    }

    private fun hasValue(value: ObjectValue?): Boolean = when (value) {
        null -> false
        is ObjectValue.TextList -> value.values.isNotEmpty()
        is ObjectValue.IntegerList -> value.values.isNotEmpty()
        is ObjectValue.DecimalList -> value.values.isNotEmpty()
        else -> true
    }

    private fun apply(op: String, args: List<ObjectValue>): TypedValue.Bool {
        val actual = when (op) {
            "eq", "ne" -> NumericExpressions.equal(args[0], args[1]) == (op == "eq")
            in NumericExpressions.ordering -> NumericExpressions.ordered(
                op, NumericExpressions.compare(args[0], args[1]) ?: compare(args),
            )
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

    private fun compare(args: List<ObjectValue>): Int = when (val left = args[0]) {
        is ObjectValue.DateTime -> left.value.compareTo((args[1] as ObjectValue.DateTime).value)
        is TypedValue.Text -> java.util.Arrays.compareUnsigned(
            left.value.toByteArray(Charsets.UTF_8), (args[1] as TypedValue.Text).value.toByteArray(Charsets.UTF_8),
        )
        else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    }

    private fun step(count: Int = 1) {
        effort += count
        if (effort > MAX_EFFORT) throw BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)
    }

    private fun checkSize(value: ObjectValue?) {
        val bytes = when (value) {
            is TypedValue.Text -> value.value.toByteArray(Charsets.UTF_8).size.toLong()
            is ObjectValue.DateTime, is TypedValue.Integer, is ObjectValue.Decimal -> 8L
            is ObjectValue.IntegerList -> value.values.size * 8L
            is ObjectValue.DecimalList -> value.values.size * 8L
            is ObjectValue.TextList -> value.values.sumOf { it.toByteArray(Charsets.UTF_8).size.toLong() }
            else -> 0
        }
        if (bytes > MAX_VALUE_BYTES) throw BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)
        NumericExpressions.checkDigits(value)
    }

    private companion object {
        const val MAX_EFFORT = 10_000
        const val MAX_VALUE_BYTES = 1_048_576
    }
}
