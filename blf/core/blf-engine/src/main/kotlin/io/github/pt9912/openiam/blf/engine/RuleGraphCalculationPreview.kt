package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewUnavailable
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.rules.AttributeRef
import io.github.pt9912.openiam.blf.rules.RuleDependency
import java.util.UUID

/** Vorschau aktiver Regelwerte im unveränderten Mandantenlesestand. */
class RuleGraphCalculationPreview(
    private val stands: RuleStands,
    private val catalog: CatalogView,
    private val objects: ObjectStoreReads,
    private val relations: RelationStore,
    jobs: RecalculationStore,
    private val data: PolicyDataSource,
    private val restricted: RestrictedRelationSource,
) : CalculatedValuePreview {
    private val jobs = jobs.checked()
    private val blocks = RecalculationBlockAccess(this.jobs)

    override fun preview(
        tx: Transaction, tenantId: TenantId, change: PlannedChange, selection: PreviewSelection,
    ): PreviewResult {
        val scope = TransactionScope.Tenant(tenantId)
        if (tx.scope != scope || change.plannedForeignObject(tenantId)) throw ScopeViolation()
        val budget = PreviewRun(selection.remainingEffort)
        return try {
            val view = data.view(tx, scope, restricted)
            val before = MutationReadView(view, tenantId, change, after = false)
            val after = MutationReadView(view, tenantId, change, after = true)
            val active = activeDefinitions(tx, tenantId)
            val requested = selection.affectedAttributes + selection.pendingCandidates.map { it.attribute() }
            val dependencies = readDependencies(
                requested.mapTo(mutableSetOf()) { AttributeRef(it.typeId, it.attributeId) },
                active.values.map { it.dependency },
            )
            val definitions = active.filterKeys { AttributeRef(it.typeId, it.attributeId) in dependencies }
            val first = PreviewImage(tx, tenantId, before, definitions, budget, includeDormant = true)
            val second = PreviewImage(tx, tenantId, after, definitions, budget, includeDormant = true)
            val changes = PreviewTargets(tx, tenantId, catalog, stands, first.edges, second.edges)
                .affected(change, definitions)
            val references = changes.filterTo(mutableSetOf()) { it.attribute() in selection.affectedAttributes }
            references += selection.pendingCandidates.filter { it.attribute() in definitions }
            val result = references.mapNotNull { ref ->
                previewed(ref, ref in changes, first, second, before, after, budget)
            }
            PreviewResult.Values(result, budget.consumed, budget.entries())
        } catch (_: PreviewLimit) {
            PreviewResult.LimitExceeded(budget.entries())
        } catch (_: PreviewMissing) {
            PreviewResult.MissingInput(budget.entries())
        } catch (failure: RuntimeException) {
            budget.failed(failure)
        }
    }

    private fun activeDefinitions(tx: Transaction, tenantId: TenantId): Map<CalculatedAttributeRef, PreviewRule> {
        val rules = stands.active(tx, tenantId).flatMap { stand ->
            val byRule = stand.graph.associateBy { it.ruleId }
            stand.rules.mapNotNull { rule ->
                val effect = rule.effect as? Effect.SetCalculated ?: return@mapNotNull null
                val output = CalculatedAttributeRef(rule.typeId, effect.attributeId)
                output to PreviewRule(byRule.getValue(rule.ruleId), effect.value, stand.decimalChoices,
                    AuditEvaluation(stand.stand.packageId, stand.stand.version, matchedRuleIds = listOf(rule.ruleId)))
            }
        }
        check(rules.map { it.first }.distinct().size == rules.size)
        return rules.toMap()
    }

    private fun previewed(
        ref: CalculatedObjectAttributeRef, affected: Boolean, before: PreviewImage, after: PreviewImage,
        beforeView: MutationReadView, afterView: MutationReadView, budget: PreviewRun,
    ): PreviewedValue? {
        if (beforeView.find(ref.typeId, ref.objectId) == null && afterView.find(ref.typeId, ref.objectId) == null) {
            throw PreviewMissing()
        }
        val dormantReads = before.dormantReads + after.dormantReads
        val pending = before.pending(ref)
        if (!affected && !pending) return null
        val all = PreviewValues(before.value(ref, baseline = true), after.value(ref, baseline = false))
        val active = if (before.dormantReads + after.dormantReads == dormantReads) all else PreviewValues(
            before.withoutDormant(beforeView, budget).value(ref, baseline = true),
            after.withoutDormant(afterView, budget).value(ref, baseline = false),
        )
        return PreviewedValue(ref, all, active, pending)
    }

    private inner class PreviewImage(
        private val tx: Transaction,
        private val tenantId: TenantId,
        private val view: MutationReadView,
        private val definitions: Map<CalculatedAttributeRef, PreviewRule>,
        private val budget: PreviewRun,
        private val includeDormant: Boolean,
    ) {
        var dormantReads = 0L
            private set
        private val computing = mutableSetOf<CalculatedObjectAttributeRef>()
        private val results = mutableMapOf<Pair<CalculatedObjectAttributeRef, Boolean>, ObjectValue?>()
        private val state = mutableMapOf<CalculatedObjectAttributeRef, Boolean>()
        private val pendingChecks = mutableSetOf<CalculatedObjectAttributeRef>()
        private val activations by lazy { jobs.openActivations(tx, tenantId).map { it.typeId }.toSet() }
        private val equality = ProtectedEquality(stands) { operand ->
            view.calculationForms(operand.resource.typeId, operand.resource.id, operand.name, operand.value.form)
        }
        private val reads = object : ObjectStoreReads by objects {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ): ObjectInstance = view.find(typeId, objectId) ?: throw PreviewMissing()
        }
        val edges: RelationStore = object : RelationStore by relations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID,
                after: UUID?, limit: Int,
            ): List<RelationInstance> = edgePage(relationTypeId, sourceId, RelationEnd.SOURCE, after, limit)

            override fun byTarget(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID,
                after: UUID?, limit: Int,
            ): List<RelationInstance> = edgePage(relationTypeId, targetId, RelationEnd.TARGET, after, limit)
        }

        private fun edgePage(
            typeId: String, node: UUID, end: RelationEnd, after: UUID?, limit: Int,
        ): List<RelationInstance> {
            val selected = ArrayList<RelationInstance>()
            var cursor = after
            do {
                val page = view.relations(typeId, node, end, cursor, limit - selected.size)
                for (edge in page) {
                    budget.step()
                    if (edge.dormant) dormantReads++
                    if (includeDormant || !edge.dormant) selected += edge.relation
                }
                if (page.isEmpty()) break
                cursor = page.last().relation.relationId
            } while (selected.size < limit)
            return selected
        }

        fun withoutDormant(other: MutationReadView, effort: PreviewRun): PreviewImage =
            PreviewImage(tx, tenantId, other, definitions, effort, includeDormant = false)

        fun pending(ref: CalculatedObjectAttributeRef): Boolean {
            state[ref]?.let { return it }
            if (!pendingChecks.add(ref)) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            try {
                return pendingInputs(ref).also { state[ref] = it }
            } finally {
                pendingChecks.remove(ref)
            }
        }

        private fun pendingInputs(ref: CalculatedObjectAttributeRef): Boolean {
            val root = view.find(ref.typeId, ref.objectId) ?: return false
            if (ref.typeId in activations) return true
            if (jobs.unfinished(tx, tenantId, listOf(ref.objectId)).isNotEmpty()) return true
            val rule = definitions[ref.attribute()] ?: return false
            val groups = rule.dependency.readPaths.groupBy { it.path }
            val resolver = RelationExpressionReads(tx, stands, reads, edges)
            val related = resolver.resolve(root, groups.keys.filter { it.isNotEmpty() })
            related.values.requireReadable()
            val inputs = groups.flatMap { (path, reads) ->
                val targets = if (path.isEmpty()) listOf(root) else related[path]?.targets.orEmpty()
                targets.flatMap { target ->
                    reads.map { CalculatedObjectAttributeRef(target.typeId, target.id, it.attributeId) }
                }
            }
            val objects = (resolver.pathObjects.map { it.id } + root.id).distinct()
            val open = jobs.openCauses(tx, tenantId, objects)
            if (open.any { cause ->
                    inputs.any { it.objectId == cause.objectId && it.attributeId == cause.attributeId } ||
                        resolver.pathRelations.any { it.sourceId == cause.objectId &&
                            it.relationTypeId == cause.relationTypeId && it.targetId == cause.targetId } ||
                        cause.objectId == root.id && cause.attributeId == null && cause.relationTypeId == null
                }) return true
            return inputs.any { it.attribute() in definitions && pending(it) }
        }

        fun value(ref: CalculatedObjectAttributeRef, baseline: Boolean): ObjectValue? {
            val key = ref to baseline
            if (key in results) return results[key]
            if (!computing.add(ref)) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            try {
                val stored = view.find(ref.typeId, ref.objectId) ?: return null
                val result = evaluate(ref, baseline, stored)
                results[key] = result
                return result
            } finally {
                computing.remove(ref)
            }
        }

        private fun evaluate(
            ref: CalculatedObjectAttributeRef, baseline: Boolean, stored: ObjectInstance,
        ): ObjectValue? {
            val block = blocks.find(tx, tenantId, ref.objectId, ref.attributeId)
            if (baseline && block != null) return block.baseline
            val rule = definitions[ref.attribute()] ?: return stored.properties[ref.attributeId]
            val paths = rule.dependency.readPaths.groupBy { it.path }
            val local = calculateInputs(stored, paths[emptyList()].orEmpty().map { it.attributeId }, baseline)
            val resolver = RelationExpressionReads(tx, stands, reads, edges)
            val related = resolver.resolve(local, paths.keys.filter { it.isNotEmpty() }).mapValues { (path, image) ->
                val attributes = paths.getValue(path).map { it.attributeId }
                image.copy(targets = image.targets.map { calculateInputs(it, attributes, baseline) })
            }
            budget.started(ref.attribute(), rule)
            val result = try {
                Evaluator.evaluate(rule.expr, local, related, stands.uuidAttributes(stored.typeId),
                    stands.limits.budget(budget::step), rule.decimalChoices, equality)
                    .also { budget.succeeded(ref.attribute(), rule) }
            } catch (failure: BlfException) {
                if (failure.code == ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) {
                    throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                }
                if (!failure.isEvaluationFailure()) throw failure
                stored.properties[ref.attributeId]
            }
            return result
        }

        private fun calculateInputs(
            stored: ObjectInstance, attributes: List<String>, baseline: Boolean,
        ): ObjectInstance {
            if (attributes.none { CalculatedAttributeRef(stored.typeId, it) in definitions }) return stored
            val values = stored.properties.toMutableMap()
            for (id in attributes) {
                val reference = CalculatedObjectAttributeRef(stored.typeId, stored.id, id)
                if (reference.attribute() !in definitions) continue
                val result = value(reference, baseline)
                if (result == null) values.remove(id) else values[id] = result
            }
            return stored.copy(properties = values)
        }
    }
}

internal data class PreviewRule(
    val dependency: RuleDependency, val expr: Expr, val decimalChoices: Set<Expr>, val evaluation: AuditEvaluation,
)

internal fun CalculatedObjectAttributeRef.attribute() = CalculatedAttributeRef(typeId, attributeId)

internal fun PlannedChange.plannedForeignObject(tenantId: TenantId): Boolean = objects.any { entry ->
    listOfNotNull(entry.before, entry.after).any { it.tenantId != tenantId }
}

/** Alle Bilder desselben Aufrufs teilen den Aufwand und die Auswertungen je Attribut. */
private class PreviewRun(private val max: Long) {
    private val evaluations = linkedMapOf<CalculatedAttributeRef, AuditEvaluation>()

    fun started(attribute: CalculatedAttributeRef, rule: PreviewRule) {
        evaluations.getOrPut(attribute) { rule.evaluation.copy(matchedRuleIds = emptyList()) }
    }

    fun succeeded(attribute: CalculatedAttributeRef, rule: PreviewRule) {
        evaluations[attribute] = rule.evaluation
    }

    fun entries() = evaluations.values.toList()

    fun failed(failure: RuntimeException): PreviewResult.TimedOut {
        if (failure is BlfException && failure.code == ErrorCode.EVALUATION_TIMEOUT) {
            return PreviewResult.TimedOut(entries())
        }
        if (failure is TransactionFailed || failure is ScopeViolation || evaluations.isEmpty()) throw failure
        throw PreviewUnavailable(entries())
    }

    var consumed = 0L
        private set

    init {
        require(max >= 0)
    }

    fun step() {
        if (consumed >= max) throw PreviewLimit()
        consumed++
    }
}

/** Fehler der Auswertung selbst: Der Wert behält seinen gespeicherten Stand. Jeder andere beendet die Vorschau. */
private fun RuntimeException.isEvaluationFailure() = this is BlfException &&
    code in setOf(ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BUDGET_EXCEEDED)

/** Wirft den ersten am Pfad festgehaltenen Fehler, der die Vorschau beendet. */
private fun Collection<ResolvedRelationPath>.requireReadable() {
    mapNotNull { it.failure }.firstOrNull { !it.isEvaluationFailure() }?.let { throw it }
}

private class PreviewLimit : RuntimeException()
private class PreviewMissing : RuntimeException()
