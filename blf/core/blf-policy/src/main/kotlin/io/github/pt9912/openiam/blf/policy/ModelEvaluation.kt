package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr

internal data class ModelRule(
    val typeId: String?,
    val actions: Set<String>,
    val attributes: Set<String>?,
    val prohibited: Boolean,
    val condition: Expr?,
)

internal data class ModelRules(
    val rules: List<ModelRule>,
    val protected: Map<Pair<String, String>, Outcome>,
) {
    fun decide(request: PolicyRequest, properties: () -> Map<String, ObjectValue>?): Outcome {
        if (request.subject.identity?.active == false) return Outcome.DENY
        val resource = request.resource
        val values by lazy(properties)
        val evaluation = ModelEvaluation(request) { values }
        val allowed = ArrayList<ModelRule>()
        var prohibited = false
        for (rule in rules) {
            if (request.action !in rule.actions || !matchesResource(rule, request)) continue
            if (rule.attributes != null && resource.attributeId !in rule.attributes) continue
            if (!rule.prohibited && request.subject.process != null) continue
            if (evaluation.matches(rule.condition, rule.prohibited)) {
                if (rule.prohibited) prohibited = true else allowed.add(rule)
            }
        }
        return result(request, prohibited, allowed)
    }

    private fun result(request: PolicyRequest, prohibited: Boolean, allowed: List<ModelRule>): Outcome {
        val resource = request.resource
        val reading = request.action == "attribute.read"
        if (!reading && request.action != "attribute.write") {
            return if (!prohibited && allowed.isNotEmpty()) Outcome.ALLOW else Outcome.DENY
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

private class ModelEvaluation(
    private val request: PolicyRequest,
    private val properties: () -> Map<String, ObjectValue>?,
) {
    private var effort = 0

    fun matches(expression: Expr?, prohibited: Boolean): Boolean {
        if (expression == null) return true
        if (references(expression, "resource")) {
            when (request.resource.kind) {
                ResourceKind.ALL_OF_TYPE -> return prohibited
                ResourceKind.ANY_OF_TYPE -> return !prohibited
                else -> Unit
            }
        }
        if (request.call == null && references(expression, "call")) return prohibited
        val value = evaluate(expression)
        return if (value is TypedValue.Bool) value.value else prohibited
    }

    private fun references(expr: Expr, source: String): Boolean = when (expr) {
        is Expr.Attr -> if (source == "call") expr.name.startsWith("call.") else !expr.name.startsWith("call.")
        is Expr.Call -> expr.args.any { references(it, source) }
        is Expr.Literal, is Expr.DecimalLiteral -> false
    }

    private fun evaluate(expr: Expr): ObjectValue? {
        step()
        val value = when (expr) {
            is Expr.Literal -> expr.value
            is Expr.DecimalLiteral -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            is Expr.Attr -> {
                if (expr.name == "call.permissions") ObjectValue.TextList(checkNotNull(request.call).permissions.sorted())
                else readResource(expr.name)
            }
            is Expr.Call -> operation(expr)
        }
        checkSize(value)
        return value
    }

    private fun readResource(name: String): ObjectValue? =
        if (name in request.resource.proposedProtected.orEmpty()) UndeterminedValue
        else when (val value = properties()?.get(name)) {
            is PseudonymizedValue -> UndeterminedValue
            else -> value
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
