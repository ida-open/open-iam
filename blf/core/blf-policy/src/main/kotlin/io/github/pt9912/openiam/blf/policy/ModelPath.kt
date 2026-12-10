package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.util.PriorityQueue
import java.util.UUID

internal enum class PathRepeat { ONCE, ONE_OR_MORE, ZERO_OR_MORE }

internal data class ModelPathStep(
    val relationId: String,
    val sourceType: String,
    val targetType: String,
    val direction: PathDirection,
    val repeat: PathRepeat,
) {
    fun end(forward: Boolean): RelationEnd =
        if (forward == (direction == PathDirection.FORWARD)) RelationEnd.SOURCE else RelationEnd.TARGET

    fun type(end: RelationEnd): String = if (end == RelationEnd.SOURCE) sourceType else targetType

    fun otherType(end: RelationEnd): String = if (end == RelationEnd.SOURCE) targetType else sourceType
}

internal data class PathNode(val typeId: String, val id: UUID)

/** Verfolgt jeweils einen vollständigen Schritt ab dem günstigeren Ende (SPEC-385 Nr. 5). */
internal class ModelPath(
    private val view: PolicyReadView,
    private val includeDormant: Boolean,
    private val effort: () -> Unit,
) {
    var sawDormant = false
        private set

    fun matches(start: PathNode, identity: UUID, steps: List<ModelPathStep>): Boolean =
        matches(mapOf(start to 0), identity, steps)

    private fun matches(starts: Map<PathNode, Int>, identity: UUID, steps: List<ModelPathStep>): Boolean {
        var left = starts
        var right = mapOf(PathNode("identity", identity) to 0)
        var leftDepth = depth(left)
        var rightDepth = 0
        var lower = 0
        var upper = steps.lastIndex
        while (lower <= upper) {
            val nextLeft = steps[lower]
            val nextRight = steps[upper]
            if (count(left, nextLeft, true) <= count(right, nextRight, false)) {
                left = expand(left, nextLeft, true, rightDepth)
                leftDepth = maxOf(leftDepth, depth(left))
                lower++
            } else {
                right = expand(right, nextRight, false, leftDepth)
                rightDepth = maxOf(rightDepth, depth(right))
                upper--
            }
        }
        return left.keys.any { it in right }
    }

    /** Bei NEW beginnt ein Verbotsweg mit den vorgeschlagenen ausgehenden Beziehungen. */
    fun matchesProposed(proposed: List<ProposedRelation>, identity: UUID, steps: List<ModelPathStep>): Boolean {
        val first = steps.first()
        if (first.direction != PathDirection.FORWARD) return false
        val starts = proposed.filter { it.relationTypeId == first.relationId }.map { edge ->
            effort()
            PathNode(first.targetType, edge.targetId)
        }.toSet()
        val tail = if (first.repeat == PathRepeat.ONCE) steps.drop(1)
            else listOf(first.copy(repeat = PathRepeat.ZERO_OR_MORE)) + steps.drop(1)
        return matches(starts.associateWith { 1 }, identity, tail)
    }

    /** Verfolgt einen Wegabschnitt vom erhaltenen Ende bis zu den anderen Enden. */
    fun ends(origin: PathNode, steps: List<ModelPathStep>, forward: Boolean): Set<PathNode> {
        val traversal = if (forward) steps else steps.asReversed()
        val end = traversal.fold(mapOf(origin to 0)) { nodes, step -> expand(nodes, step, forward, 0) }
        return end.keys
    }

    private fun depth(nodes: Map<PathNode, Int>) = nodes.values.maxOrNull() ?: 0

    private fun count(nodes: Map<PathNode, Int>, step: ModelPathStep, forward: Boolean): Long {
        val end = step.end(forward)
        return nodes.keys.asSequence().filter { it.typeId == step.type(end) }.fold(0L) { total, node ->
            val count = view.count(step.relationId, node.id, end)
            if (count < 0L) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            if (Long.MAX_VALUE - total < count) Long.MAX_VALUE else total + count
        }
    }

    private fun expand(
        origins: Map<PathNode, Int>, step: ModelPathStep, forward: Boolean, oppositeDepth: Int,
    ): Map<PathNode, Int> {
        val end = step.end(forward)
        val reached = if (step.repeat == PathRepeat.ZERO_OR_MORE) origins.toMutableMap() else mutableMapOf()
        val pending = PriorityQueue(compareBy<Position> { it.depth }.thenBy { it.node.id.toString() })
        origins.forEach { (node, depth) -> pending.add(Position(node, depth)) }
        val visited = HashSet<PathNode>()
        while (pending.isNotEmpty()) {
            val (node, depth) = pending.remove()
            if (node.typeId != step.type(end) || !visited.add(node)) continue
            for (id in neighbors(step.relationId, node.id, end)) {
                val nextDepth = depth + 1
                val target = PathNode(step.otherType(end), id)
                if (target !in reached && nextDepth + oppositeDepth > MAX_DEPTH) {
                    throw BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)
                }
                reached.merge(target, nextDepth, ::minOf)
                if (step.repeat != PathRepeat.ONCE && target !in visited) pending.add(Position(target, nextDepth))
            }
        }
        return reached
    }

    private fun neighbors(relationId: String, node: UUID, end: RelationEnd): Sequence<UUID> = sequence {
        var after: UUID? = null
        while (true) {
            val page = view.relations(relationId, node, end, after, PAGE_SIZE)
            if (page.isEmpty()) break
            for (edge in page) {
                effort()
                if (edge.dormant) sawDormant = true
                if (includeDormant || !edge.dormant) yield(edge.other(end))
            }
            after = page.last().relation.relationId
            if (page.size < PAGE_SIZE) break
        }
    }

    private fun ViewRelation.other(end: RelationEnd) = when (end) {
        RelationEnd.SOURCE -> relation.targetId
        RelationEnd.TARGET -> relation.sourceId
    }

    private data class Position(val node: PathNode, val depth: Int)

    private companion object {
        const val MAX_DEPTH = 16
        const val PAGE_SIZE = 64
    }
}
