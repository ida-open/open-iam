package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ExpressionValue
import io.github.pt9912.openiam.blf.model.expressionValue
import java.util.UUID

/**
 * Grenze der Auswertung: Tiefe eines Wegs (SPEC-385 Nr. 5), Aufwand und Wertgröße (SPEC-385 Nr. 6), im Guard dazu
 * dessen Aufwand und die Vorschau mit `LimitExceeded` (SPEC-388 Nr. 1 d)). In der Entscheidung von `TenantModelPolicy`
 * und im Ergebnis von `ModelRightsChangeGuard` ergibt allein sie `POLICY_LIMIT_EXCEEDED`; eine Ausnahme der Sicht mit
 * demselben Code ist ein Ausfall beim Lesen und `POLICY_UNAVAILABLE` (SPEC-382 Nr. 1 b), SPEC-388 Nr. 1 a)).
 */
internal class PolicyLimitExceeded : BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)

/**
 * Regel eines Modells; [decimalChoices] sind die Aufrufe `if` und `coalesce` vom Typ `DECIMAL` ihrer Bedingungen. Die
 * Ressource ist `{ typeId }` mit [typeId], `{ recordKind }` mit [recordKind], ohne beide `TENANT`.
 */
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
    val decimalChoices: Set<Expr> = emptySet(),
    val recordKind: RecordKind? = null,
)

internal data class ModelTarget(val typeId: String?, val path: List<ModelPathStep>, val condition: Expr?)

internal data class ModelRules(
    val rules: List<ModelRule>,
    val protected: Map<Pair<String, String>, Outcome>,
    val relationTargets: Map<String, String>,
    val maxValueBytes: Long = 1_048_576L,
) {
    fun decide(request: PolicyRequest, view: PolicyReadView): Outcome {
        val inputs = inputs(request, view) ?: return Outcome.DENY
        val evaluation = ModelEvaluation(request, view, inputs, true, maxValueBytes)
        val withDormant = decide(evaluation, request, inputs)
        if (!evaluation.graph.sawDormant) return withDormant
        val withoutDormant = decide(ModelEvaluation(request, view, inputs, false, maxValueBytes), request, inputs)
        if (withDormant == withoutDormant) return withDormant
        return if (withDormant == Outcome.DENY || withoutDormant == Outcome.DENY) Outcome.DENY else Outcome.HIDE
    }

    /**
     * Eingaben der Entscheidung; ohne sie ist das Ergebnis `DENY`: bei `active` falsch (SPEC-385 Nr. 2), bei einer
     * Identität, die die Sicht des Mandanten nicht führt (SPEC-382 Nr. 1 c)), bei einem `OBJECT`, das sie nicht führt,
     * und bei einer Frage `relation.*` mit nicht registrierter Art oder einem Ziel, das sie nicht führt (SPEC-382
     * Nr. 1 h)). Die Sicht liest allein den Mandanten der Anfrage (SPEC-385 Nr. 11), also gleicht ein Objekt eines
     * anderen Mandanten einem, das in keinem besteht.
     */
    private fun inputs(request: PolicyRequest, view: PolicyReadView): ModelInputs? {
        val caller = request.subject.identity
        if (caller?.active == false) return null
        val identity = caller?.let { UUID.fromString(it.identityId) }
        val subject = identity?.let { view.find("identity", it) ?: return null }
        val resource = request.resource
        val resourceValues = resourceValues(view, resource) ?: return null
        val targetType = relationTargets[resource.relationTypeId]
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
        val condition = evaluation.matches(rule.condition, rule.prohibited, rule.decimalChoices)
        val target = evaluation.target(rule, inputs.targetType, inputs.identity)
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

    /** `{ typeId }` passt bei gleichem Typ, `{ recordKind }` bei einem Datensatz gleicher Art (SPEC-385 Nr. 1). */
    private fun matchesResource(rule: ModelRule, request: PolicyRequest): Boolean {
        val resource = request.resource
        return when {
            rule.recordKind != null -> resource.kind == ResourceKind.RECORD && resource.recordKind == rule.recordKind
            rule.typeId == null -> resource.kind == ResourceKind.TENANT
            else -> rule.typeId == resource.typeId
        }
    }
}

private data class ModelInputs(val identity: UUID?, val targetType: String?, val values: ModelValues)

private data class ModelValues(
    val resource: Map<String, ObjectValue>,
    val subject: Map<String, ObjectValue>?,
    val target: Map<String, ObjectValue>?,
)

private class ModelEvaluation(
    private val request: PolicyRequest,
    private val view: PolicyReadView,
    private val inputs: ModelInputs,
    includeDormant: Boolean,
    maxValueBytes: Long,
) {
    private val values = inputs.values
    private var effort = 0
    private val expressions = ExpressionValues(maxValueBytes, ::step)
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

    fun target(rule: ModelRule, actualType: String?, identity: UUID?): Boolean {
        val target = rule.target ?: return true
        val typeMatches = target.typeId == null || target.typeId == actualType
        val node = actualType?.let { type -> request.resource.targetId?.let { PathNode(type, it) } }
        val pathMatches = target.path.isEmpty() ||
            (node != null && identity != null && graph.matches(node, identity, target.path))
        val condition = matches(target.condition, rule.prohibited, rule.decimalChoices)
        return typeMatches && pathMatches && condition
    }

    fun matches(expression: Expr?, prohibited: Boolean, decimalChoices: Set<Expr>): Boolean {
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
        val value = (evaluate(expression, decimalChoices) as? ExpressionValue.Portable)?.value
        return if (value is TypedValue.Bool) value.value else prohibited
    }

    private fun attributes(expr: Expr): List<String> = when (expr) {
        is Expr.Result -> error("result nur im Prozess")
        is Expr.Attr -> listOf(expr.name)
        is Expr.Call -> expr.args.flatMap(::attributes)
        is Expr.Literal, is Expr.DecimalLiteral, is Expr.DateTimeLiteral, is Expr.DateLiteral,
        is Expr.ListLiteral, is Expr.EnumLiteral -> emptyList()
    }

    private fun missingSource(name: String): Boolean = when {
        name.startsWith("subject.") -> values.subject == null
        name.startsWith("target.") -> values.target == null
        name == "principal.principalType" -> request.call == null || request.subject.principal == null
        name.startsWith("principal.") -> request.subject.principal == null
        name.startsWith("call.") -> request.call == null
        else -> false
    }

    private fun evaluate(expr: Expr, decimalChoices: Set<Expr>): ExpressionValue? {
        step()
        val value = when (expr) {
            is Expr.Literal -> expr.value.expressionValue()
            is Expr.DecimalLiteral -> expr.value.expressionValue()
            is Expr.DateTimeLiteral -> expr.value.expressionValue()
            is Expr.DateLiteral -> expr.value.expressionValue()
            is Expr.EnumLiteral -> expr.value.expressionValue()
            is Expr.ListLiteral -> expr.value
            is Expr.Result -> error("result nur im Prozess")
            is Expr.Attr -> read(expr.name).expressionValue()
            is Expr.Call -> operation(expr, decimalChoices)
        }
        return expressions.checkedValue(value)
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

    /**
     * Ein pseudonymisierter Wert bleibt als Form stehen; `eq` und `ne` zweier solcher Werte entscheidet
     * [pseudonymsEqual], jede andere Funktion [ExpressionValues]. Bei `RECORD` liest `resource.<field>` die `fields`
     * der Anfrage nach [RecordFields.read].
     */
    private fun readAttribute(name: String): ObjectValue? {
        val resource = request.resource
        return when {
            name.startsWith("subject.") -> values.subject?.get(name.substringAfter('.'))
            name.startsWith("target.") -> values.target?.get(name.substringAfter('.'))
            resource.kind == ResourceKind.RECORD ->
                resource.recordKind?.let { RecordFields.read(it, name, resource.fields) }
            name in resource.proposedProtected.orEmpty() -> UndeterminedValue
            else -> values.resource[name]
        }
    }

    private fun operation(expr: Expr.Call, decimalChoices: Set<Expr>): ExpressionValue? {
        val args = expr.args.map { evaluate(it, decimalChoices) }
        val attr = expr.args.singleOrNull() as? Expr.Attr
        if (attr != null && attr.name in request.resource.proposedProtected.orEmpty()) {
            if (expr.op == "exists") return TypedValue.Bool(true).expressionValue()
            if (expr.op == "isNull") return TypedValue.Bool(false).expressionValue()
        }
        if (expr.op == "eq" || expr.op == "ne") {
            val left = (args.getOrNull(0) as? ExpressionValue.Portable)?.value
            val right = (args.getOrNull(1) as? ExpressionValue.Portable)?.value
            if (left is PseudonymizedValue && right is PseudonymizedValue) {
                val equal = pseudonymsEqual(left, expr.args[0], right, expr.args[1])
                return (equal?.let { TypedValue.Bool(it == (expr.op == "eq")) } ?: UndeterminedValue).expressionValue()
            }
        }
        return expressions.operationValue(expr.op, args, expr in decimalChoices)
    }

    /**
     * SPEC-385 Nr. 4 a): bestimmt allein für zwei Werte aus Objekten der Lesesicht; im Prüffall ([CaseFormView]) genau
     * bei gleicher Textform gleich.
     */
    private fun pseudonymsEqual(
        left: PseudonymizedValue, leftExpr: Expr, right: PseudonymizedValue, rightExpr: Expr,
    ): Boolean? {
        val leftForms = forms(leftExpr) ?: return null
        val rightForms = forms(rightExpr) ?: return null
        if (view is CaseFormView) return left.form == right.form
        return PseudonymEquality.equal(left, leftForms, right, rightForms)
    }

    /** Gleichheitsformen des Objekts der Lesesicht, aus dem [expr] liest; ein vorgeschlagener Wert hat keines. */
    private fun forms(expr: Expr): (() -> List<EqualityForm>)? {
        val name = (expr as? Expr.Attr)?.name ?: return null
        val resource = request.resource
        val node = when {
            name.startsWith("subject.") -> inputs.identity?.let { PathNode("identity", it) }
            name.startsWith("target.") ->
                inputs.targetType?.let { type -> resource.targetId?.let { PathNode(type, it) } }
            '.' in name || name in resource.proposedProtected.orEmpty() -> null
            resource.kind != ResourceKind.OBJECT -> null
            else -> PathNode(checkNotNull(resource.typeId), checkNotNull(resource.objectId))
        } ?: return null
        val attributeId = name.substringAfter('.')
        return { view.equalityForms(node.typeId, node.id, attributeId) }
    }

    private fun step(count: Int = 1) {
        effort += count
        if (effort > MAX_EFFORT) throw PolicyLimitExceeded()
    }

    private companion object {
        const val MAX_EFFORT = 10_000
    }
}
