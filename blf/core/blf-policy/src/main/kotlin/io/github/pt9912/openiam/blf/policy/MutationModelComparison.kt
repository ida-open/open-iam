package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.MutationReadView
import java.util.UUID

/** Vergleicht jede berührte Modellregel einzeln, getrennt für beide Ruhenssichten. */
internal class MutationModelComparison(
    private val change: PlannedChange,
    private val before: PolicyReadView,
    private val after: PolicyReadView,
    private val budget: MutationEffort,
) {
    private var values: Map<CalculatedObjectAttributeRef, PreviewedValue> = emptyMap()
    private var roots: Set<PathNode> = emptySet()

    /** Bestimmte Enden je Identität, Weg und Ruhenssicht; [reached] und [check] zählen jedes einmal. */
    private val pathRoots = HashMap<PathKey, Set<PathNode>>()

    constructor(
        change: PlannedChange, before: PolicyReadView, after: PolicyReadView, preview: PreviewResult.Values,
        budget: MutationEffort,
    ) : this(change, before, after, budget) {
        use(preview)
    }

    /** Werte der Vorschau; erst danach vergleicht [check]. */
    fun use(preview: PreviewResult.Values) {
        values = preview.entries.associateBy { it.ref }
        roots = change.objects.mapNotNull { it.before?.let { node -> PathNode(node.typeId, node.id) } }
            .toSet() + values.keys.map { PathNode(it.typeId, it.objectId) }
    }

    /**
     * SPEC-386 Nr. 4 g): die `x`, die der Vergleich über eine geänderte Beziehung an Wegen der Regeln [rules] für
     * [identity] erreicht, beschränkt auf Objekte der Typen [types]; in beiden Ruhenssichten.
     */
    fun reached(
        identity: UUID, was: Boolean, will: Boolean, rules: List<ModelRule>, access: List<RelationRef>,
        types: Set<String>,
    ): Set<PathNode> {
        if (rules.isEmpty()) return emptySet()
        val previous = withAccess(before, access)
        val planned = withAccess(after, access)
        return buildSet {
            for (includeDormant in listOf(true, false)) {
                val old = Side(previous, false, includeDormant)
                val new = Side(planned, true, includeDormant)
                for (rule in rules) {
                    if (rule.typeId == null) continue
                    if (rule.typeId in types) addAll(changedPathRoots(rule, false, identity, was, will, old, new))
                    if (rule.target == null) continue
                    addAll(changedPathRoots(rule, true, identity, was, will, old, new).filter { it.typeId in types })
                }
            }
        }
    }
    /** Ohne Vorherbild geplante Objekte; sie zählen nicht als `x`, als `i` aber weiter (SPEC-386 Nr. 4 e)). */
    private val created = change.objects.mapNotNull { entry ->
        entry.after?.takeIf { entry.before == null }?.let { PathNode(it.typeId, it.id) }
    }.toSet()
    /** Angelegte und gelöschte Objekte; beide zählen nicht als `x` (SPEC-386 Nr. 4 e)). */
    private val outside = change.objects.filter { it.before == null || it.after == null }.map { entry ->
        val node = checkNotNull(entry.before ?: entry.after)
        PathNode(node.typeId, node.id)
    }.toSet()

    fun check(identity: UUID, was: Boolean, will: Boolean, rules: List<ModelRule>, access: List<RelationRef>) {
        if (rules.isEmpty()) return
        val previous = withAccess(before, access)
        val planned = withAccess(after, access)
        for (includeDormant in listOf(true, false)) {
            val old = Side(previous, false, includeDormant)
            val new = Side(planned, true, includeDormant)
            for (rule in rules) compareRule(rule, identity, was, will, old, new)
        }
    }

    private fun compareRule(rule: ModelRule, identity: UUID, was: Boolean, will: Boolean, old: Side, new: Side) {
        val subject = PathNode("identity", identity)
        if (was != will || subject in roots || subject in created) {
            val left = old.condition(rule, subject, null, null, was)
            val right = new.condition(rule, subject, null, null, will)
            if (advantage(left, right, rule.prohibited)) reject()
        }

        val typeId = rule.typeId ?: return
        val affected = roots.filterTo(mutableSetOf()) { it.typeId == typeId }
        affected += changedPathRoots(rule, false, identity, was, will, old, new)
        for (resource in affected.sortedBy { it.id.toString() }) {
            if (resource in outside) continue
            val left = old.condition(rule, subject, resource, null, was)
            val right = new.condition(rule, subject, resource, null, will)
            if (advantage(left, right, rule.prohibited)) reject()
        }

        rule.target?.let { target ->
            val typed = roots.filterTo(mutableSetOf()) { target.typeId == null || it.typeId == target.typeId }
            typed += changedPathRoots(rule, true, identity, was, will, old, new)
            for (node in (typed - outside).sortedWith(compareBy({ it.typeId }, { it.id.toString() }))) {
                val left = old.condition(rule, subject, null, node, was)
                val right = new.condition(rule, subject, null, node, will)
                if (advantage(left, right, rule.prohibited)) reject()
            }
        }
    }

    private fun changedPathRoots(
        rule: ModelRule, target: Boolean, identity: UUID, was: Boolean, will: Boolean, old: Side, new: Side,
    ): Set<PathNode> = pathRoots.getOrPut(PathKey(identity, rule, target, old.includeDormant)) {
        val path = if (target) rule.target?.path.orEmpty() else rule.path
        changedPathRootsOnce(path, identity, was, will, old, new)
    }

    private fun changedPathRootsOnce(
        path: List<ModelPathStep>, identity: UUID, was: Boolean, will: Boolean, old: Side, new: Side,
    ): Set<PathNode> = buildSet {
        path.forEachIndexed { index, step ->
            for (relation in change.relations) {
                if (relation.relation.relationTypeId != step.relationId) continue
                val end = step.end(forward = true)
                val id = if (end == RelationEnd.SOURCE) relation.relation.sourceId else relation.relation.targetId
                val origin = PathNode(step.type(end), id)
                val remaining = path.drop(index)
                val before = was && old.graph.matches(origin, identity, remaining)
                val after = will && new.graph.matches(origin, identity, remaining)
                if (before == after) continue
                val side = if (before) old else new
                val prefix = if (step.repeat == PathRepeat.ONCE) path.take(index)
                    else path.take(index) + step.copy(repeat = PathRepeat.ZERO_OR_MORE)
                addAll(side.graph.ends(origin, prefix, forward = false))
            }
        }
    }

    private fun withAccess(view: PolicyReadView, access: List<RelationRef>): PolicyReadView {
        if (access.isEmpty()) return view
        val tenantId = (view.scope as TransactionScope.Tenant).tenantId
        val additions = access.distinct().mapNotNull { relation ->
            val present = existing(view, relation)
            if (present == false) null else PlannedRelationChange(
                relation, present?.let(::RelationState), RelationState(false),
            )
        }
        return MutationReadView(view, tenantId, PlannedChange(emptyList(), additions), true)
    }

    private fun existing(view: PolicyReadView, relation: RelationRef): Boolean? {
        var after: UUID? = null
        do {
            val page = view.relations(relation.relationTypeId, relation.sourceId, RelationEnd.SOURCE, after, PAGE_SIZE)
            for (edge in page) {
                budget.step()
                if (edge.relation.targetId == relation.targetId) return edge.dormant
            }
            after = page.lastOrNull()?.relation?.relationId
        } while (page.size == PAGE_SIZE)
        return null
    }

    /** Schlüssel je Regel als Objekt: Zwei gleiche Regeln eines Modells zählen ihren Aufwand je für sich. */
    private class PathKey(
        val identity: UUID, val rule: ModelRule, val target: Boolean, val includeDormant: Boolean,
    ) {
        override fun equals(other: Any?): Boolean = other is PathKey && identity == other.identity &&
            rule === other.rule && target == other.target && includeDormant == other.includeDormant

        override fun hashCode(): Int =
            java.util.Objects.hash(identity, System.identityHashCode(rule), target, includeDormant)
    }

    private inner class Side(
        private val view: PolicyReadView,
        private val later: Boolean,
        val includeDormant: Boolean,
    ) {
        val graph = ModelPath(view, includeDormant) { budget.step() }

        fun condition(
            rule: ModelRule, subject: PathNode, resource: PathNode?, target: PathNode?, eligible: Boolean,
        ): MutationCondition {
            if (!eligible) return FALSE
            val base = path(rule.path, resource, subject)
            val targetPath = path(rule.target?.path.orEmpty(), target, subject)
            val reader = MutationConditionReader(
                { name -> attribute(name, subject, resource, target) },
                { name -> unbound(name, resource, target) },
                { name -> pseudonym(name, subject, resource, target) },
                rule.decimalChoices, budget.maxValueBytes,
            ) { budget.step() }
            val condition = reader.read(rule.condition)
            val targetCondition = reader.read(rule.target?.condition)
            return combine(base, targetPath, condition, targetCondition)
        }

        private fun path(steps: List<ModelPathStep>, node: PathNode?, subject: PathNode): MutationCondition {
            if (steps.isEmpty()) return TRUE
            if (node == null) return MutationCondition.Open("Weg")
            return if (graph.matches(node, subject.id, steps)) TRUE else FALSE
        }

        private fun attribute(
            name: String, subject: PathNode, resource: PathNode?, target: PathNode?,
        ): ObjectValue? {
            val node = node(name, subject, resource, target) ?: return null
            val id = name.substringAfter('.')
            val ref = CalculatedObjectAttributeRef(node.typeId, node.id, id)
            val planned = values[ref]
            if (planned == null) return stored(name, node)?.properties?.get(id)
            val value: PreviewValues = if (includeDormant) planned.all else planned.withoutDormant
            return if (later) value.after else value.before
        }

        /**
         * Objekt, dessen gespeicherten Wert die Bedingung liest. Ein `x` hat ein Vorherbild oder folgt aus einer
         * Relation; fehlt sein Objekt in der Sicht, ist die Prüfung `POLICY_UNAVAILABLE` (SPEC-441 Nr. 1 b)).
         * Angelegte und gelöschte Objekte vergleicht [compareRule] nicht als `x`. Eine Identität ohne Objekt hat keine
         * Werte.
         */
        private fun stored(name: String, node: PathNode): ObjectInstance? =
            view.find(node.typeId, node.id)
                ?: if (name.startsWith("subject.")) null else throw BlfException(ErrorCode.POLICY_UNAVAILABLE)

        private fun node(name: String, subject: PathNode, resource: PathNode?, target: PathNode?): PathNode? = when {
            name.startsWith("subject.") -> subject
            name.startsWith("target.") -> target
            else -> resource
        }

        /**
         * Herkunft eines pseudonymisierten Werts nach SPEC-386 Nr. 4 a): nachher offen für einen Wert `D1`, den die
         * Änderung setzt und dessen Formen `afterEqualityForms` nicht nennt; sonst die Formen der Sicht dieser Seite.
         */
        private fun pseudonym(
            name: String, subject: PathNode, resource: PathNode?, target: PathNode?,
        ): PseudonymSource? {
            val node = node(name, subject, resource, target) ?: return null
            val attributeId = name.substringAfter('.')
            if (later && pending(node, attributeId)) return PseudonymSource.Pending
            return PseudonymSource.of(view, node.typeId, node.id, attributeId)
        }

        private fun unbound(name: String, resource: PathNode?, target: PathNode?) =
            name.startsWith("call.") || name.startsWith("principal.") ||
                name.startsWith("target.") && target == null || '.' !in name && resource == null
    }

    /** Gesetzt nach SPEC-388 Nr. 1 b): `after` trägt den Wert, `before` fehlt oder trägt eine andere Form. */
    private fun pending(node: PathNode, attributeId: String): Boolean {
        val entry = change.objects.firstOrNull { entry ->
            (entry.before ?: entry.after)?.let { PathNode(it.typeId, it.id) } == node
        } ?: return false
        val value = entry.after?.properties?.get(attributeId) as? PseudonymizedValue ?: return false
        return value.form.startsWith("D1.") && attributeId !in entry.afterEqualityForms &&
            entry.before?.properties?.get(attributeId) != value
    }

    private fun advantage(before: MutationCondition, after: MutationCondition, prohibited: Boolean): Boolean {
        if (before == after) return false
        return if (prohibited) before.possible(true) && !after.certain(true)
            else after.possible(false) && !before.certain(false)
    }

    private fun combine(vararg parts: MutationCondition): MutationCondition {
        if (FALSE in parts) return FALSE
        val residual = parts.filterNot { it == TRUE }
        return when (residual.size) {
            0 -> TRUE
            1 -> residual.single()
            else -> MutationCondition.Call("and", residual)
        }
    }

    private fun reject(): Nothing = throw OwnAdvantageRejected()

    private companion object {
        const val PAGE_SIZE = 64
        val TRUE = MutationCondition.Fixed(TypedValue.Bool(true))
        val FALSE = MutationCondition.Fixed(TypedValue.Bool(false))
    }
}

/**
 * Vorteil nach SPEC-386 Nr. 5 aus dem Vergleich der Regeln. In `ModelRightsChangeGuard.outcome` ergibt allein sie
 * `OWN_ADVANTAGE_REJECTED`; eine Ausnahme der Sicht oder eines anderen Vertrags mit demselben Code ist
 * `POLICY_UNAVAILABLE` (SPEC-388 Nr. 1 a)). Das Beenden von Zuweisungen (`compareEnd`, SPEC-386 Nr. 7 b)) gibt den Code
 * ohne diese Ausnahme direkt zurück.
 */
internal class OwnAdvantageRejected : BlfException(ErrorCode.OWN_ADVANTAGE_REJECTED)
