package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AffectedObject
import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DecisionTrace
import io.github.pt9912.openiam.blf.api.Effect as TraceEffect
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.EvaluationResult
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.attributeNodes
import java.util.UUID

/**
 * Ein Stand des Aufrufs. Die Vorbereitung verfolgt die Pfade sämtlicher Bedingungen vor der ersten Rechnung.
 * Die Auswertung nutzt dieselben aufgelösten Ziele. Für die Validierungen gilt der Kern des Objektbefehls.
 */
internal class RuntimeImage(
    private val tx: Transaction, catalog: CatalogView, private val stands: RuleStands,
    private val access: RuntimeAccess, private val proposal: RuntimeChange, private val active: List<LoadedStand>,
    private val restricted: RestrictedRelationSource?, equality: ProtectedEquality,
) {
    private val resource = proposal.resource
    private val tenant = resource.tenantId
    private val equality = equality.supplied(resource)
    private val definitions = active.definitions()
    private val affected by lazy(LazyThreadSafetyMode.NONE) {
        PreviewTargets(tx, tenant, catalog, stands, proposal.relations, proposal.planned)
            .affected(proposal.change, definitions)
    }
    private val inputs = mutableMapOf<Pair<LoadedStand, Rule>, ValidationViews>()
    private val calculations = mutableMapOf<CalculatedObjectAttributeRef, ValidationViews>()
    private val calculated = mutableMapOf<Pair<CalculatedObjectAttributeRef, Boolean>, ObjectValue?>()
    private val queryNames = linkedSetOf<String>()
    private val required = linkedSetOf<ReadObject>()
    private val attributes = linkedSetOf<Pair<ObjectInstance, String>>()
    val findings get() = proposal.findings

    fun check(decisions: List<Pair<LoadedStand, Rule>>) {
        for ((stand, rule) in ValidationRules.applicable(active, resource.typeId) + decisions) {
            val reads = stand.validationReads[rule.ruleId] ?: stand.decisionReads[rule.ruleId].orEmpty()
            val views = prepare(resource, reads, rule.condition)
            inputs[stand to rule] = views
        }
        access.query(resource.typeId, queryNames)
        for ((type, id) in required) access.read(type, id)
        for ((target, name) in attributes) access.attribute(target, name)
    }

    private fun prepare(source: ObjectInstance, reads: Collection<AttributeRead>, expr: Expr?): ValidationViews {
        val resolver = RelationExpressionReads(tx, stands, proposal.reads, proposal.planned)
        val paths = reads.map { it.path }.filter { it.isNotEmpty() }.distinct()
        val all = resolver.resolve(source, paths)
        val without = resolver.withoutDormant(tenant, restricted)?.resolve(source, paths)
        required += resolver.pathObjects.filterNot { it.typeId == resource.typeId && it.id == resource.id }
        for (path in all.values + without.orEmpty().values) {
            val failure = path.failure ?: continue
            if (failure is TransactionFailed || failure is EvaluationBudgetExceeded) throw failure
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        for (read in reads) {
            val targets = if (read.path.isEmpty()) listOf(source) else all.getValue(read.path).targets
            for (target in targets) requirePosition(target, read.attributeId)
        }
        expr?.let { queries(it, source, all) }
        return ValidationViews(all, without, equality, proposal.invalid)
    }

    private fun queries(expr: Expr, source: ObjectInstance, paths: Map<List<String>, ResolvedRelationPath>) {
        if (expr !is Expr.Call) return
        if (expr.op == "eq" || expr.op == "ne") {
            for (attr in expr.args.filterIsInstance<Expr.Attr>()) {
                val local = if (attr.path.isEmpty()) source === resource else
                    paths[attr.path]?.targets.orEmpty().any { it === resource }
                if (local && proposal.protected(attr.name)) queryNames += attr.name
            }
        }
        expr.args.forEach { queries(it, source, paths) }
    }

    private fun requirePosition(target: ObjectInstance, name: String) {
        if (target === resource && (proposal.before == null || proposal.supplied(name))) return
        attributes += target to name
        val ref = CalculatedObjectAttributeRef(target.typeId, target.id, name)
        val rule = definitions[ref.attribute()] ?: return
        if (ref !in affected || ref in calculations) return
        calculations[ref] = prepare(target, rule.dependency.readPaths, rule.expr)
    }

    fun validations() = ValidationRules.evaluate(active, resource, stands.uuidAttributes(resource.typeId),
        { stand, rule -> inputs.getValue(stand to rule) }, {}, stands.limits).rejections

    fun result(request: EvaluationRequest, stand: LoadedStand, rules: List<Rule>): EvaluationResult {
        if (findings.any { it.code in INVALID_CHANGE }) invalidRequest()
        val rejected = if (request.simulate) validations() else emptyList()
        val matched = rules.filter { matches(stand, it) }
        val trace = DecisionTrace(UUID.randomUUID(), stand.stand.packageId, stand.stand.version, resource.version,
            matched.map { it.ruleId }, matched.map { it.effect(stand.stand.packageId) }, request.correlationId, false)
        val objects = if (request.simulate) {
            listOf(AffectedObject(resource.typeId, resource.id)) +
                affected.map { AffectedObject(it.typeId, it.objectId) }
        } else emptyList()
        val distinct = objects.distinct()
        val visible = distinct.filter { it.objectId == resource.id || access.readable(it.typeId, it.objectId) }
        return EvaluationResult(trace, visible, visible.size != distinct.size, rejected)
    }

    private fun matches(stand: LoadedStand, rule: Rule): Boolean {
        val expr = rule.condition ?: return true
        val views = inputs.getValue(stand to rule)
        val dual = views.withoutDormant != null || calculations.values.any { it.withoutDormant != null }
        val results = (if (dual) listOf(false, true) else listOf(false)).map { without ->
            val value = calculate(expr, resource, views, stand.decimalChoices, without)
            if (value === UndeterminedValue) throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
            value == TypedValue.Bool(true)
        }
        if (rule.effect is Effect.Decide && results.distinct().size > 1) {
            throw BlfException(ErrorCode.EVALUATION_BASIS_DORMANT)
        }
        return results.all { it }
    }

    private fun calculate(
        expr: Expr, source: ObjectInstance, views: ValidationViews, decimals: Set<Expr>, without: Boolean,
    ): ObjectValue? {
        val paths = if (without) views.withoutDormant ?: views.all else views.all
        val related = paths.mapValues { (_, path) ->
            path.copy(targets = path.targets.map { computed(it, without, expr, path, paths) })
        }
        val local = computed(source, without, expr, null, paths)
        return Evaluator.evaluate(expr, local, related, stands.uuidAttributes(source.typeId),
            stands.limits.budget(), decimals, equality)
    }

    private fun computed(
        target: ObjectInstance, without: Boolean, expr: Expr, path: ResolvedRelationPath?,
        paths: Map<List<String>, ResolvedRelationPath>,
    ): ObjectInstance {
        if (calculations.isEmpty()) return target
        val properties = target.properties.toMutableMap()
        for (node in expr.attributeNodes()) {
            val attr = node.attr
            if (paths[attr.path] !== path) continue
            val ref = CalculatedObjectAttributeRef(target.typeId, target.id, attr.name)
            val views = calculations[ref] ?: continue
            val rule = definitions.getValue(ref.attribute())
            val key = ref to without
            if (key !in calculated) calculated[key] = calculate(rule.expr, target, views, rule.decimalChoices, without)
            val value = calculated[key]
            if (value == null) properties.remove(attr.name) else properties[attr.name] = value
        }
        return target.copy(properties = properties)
    }

    private companion object {
        val INVALID_CHANGE = setOf(
            "UNKNOWN_ATTRIBUTE", "SCHEMA_VALIDATION_FAILED", "TYPE_MISMATCH", "RELATION_INVALID",
            "ATTRIBUTE_CONSTRAINT_VIOLATED",
        )
    }
}

private fun Rule.effect(id: String): TraceEffect = when (val value = effect) {
    is Effect.Decide -> TraceEffect(id, ruleId, EffectKind.DECIDE,
        decision = value.decision, explanation = value.explanation)
    is Effect.RequestAction -> TraceEffect(id, ruleId, EffectKind.REQUEST_ACTION, action = value.action)
    else -> error("Keine Entscheidungsregel")
}
