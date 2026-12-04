package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PathStep
import io.github.pt9912.openiam.blf.testing.StepSeed
import java.util.PriorityQueue
import java.util.UUID

/**
 * Ergebnis der Suche nach dem Weg einer Regel: [steps] sind die Schritte vom Objekt zur Identität (`null`, wenn die
 * beiden Seiten keinen Knoten teilen), [depth] die Summe der Tiefen beider Seiten (SPEC-385 Nr. 5), [examined] die Zahl
 * der geprüften Beziehungen (SPEC-385 Nr. 6).
 */
internal class PathResult(val steps: List<PathStep>?, val depth: Int, val examined: Int)

/**
 * Suche nach dem Beziehungsweg einer Regel (SPEC-385 Nr. 5): von beiden Enden, die Seite mit weniger Beziehungen am
 * nächsten Schritt zuerst, bei Gleichstand die des Objekts; ein Schritt wird ganz verfolgt, ein wiederholter als
 * Breitensuche. Mit einer [PolicyQueryAnswerDefect] der Gruppe `DEPTH_*`, `SIDE_*` oder `PATH_*` bricht sie genau die
 * Zusage, die der Name nennt.
 */
internal class PathSearch(private val edges: List<Edge>, private val defect: PolicyQueryAnswerDefect?) {
    /** Knoten einer Seite: [dist] Beziehungen vom Anfang der Seite, [trail] die Schritte dorthin in Wegrichtung. */
    private class Reached(val dist: Int, val trail: List<PathStep>)

    private class Expansion(val reached: Map<UUID, Reached>, val examined: Int)

    /** Eine Seite der Suche: ihre Knoten und die größte Tiefe, die sie bisher erreicht hat. */
    private class Side(val nodes: Map<UUID, Reached>, val depth: Int)

    private fun d(wanted: PolicyQueryAnswerDefect) = defect == wanted

    fun search(steps: List<StepSeed>, objectId: UUID?, identityId: UUID?): PathResult {
        if (objectId == null || identityId == null) return PathResult(null, 0, 0)
        var objectSide = Side(mapOf(objectId to Reached(0, emptyList())), 0)
        var identitySide = Side(mapOf(identityId to Reached(0, emptyList())), 0)
        var first = 0
        var last = steps.size - 1
        var examined = 0
        while (first <= last) {
            val objectCost = cost(steps[first], objectSide.nodes.keys, fromObject = true)
            val identityCost = cost(steps[last], identitySide.nodes.keys, fromObject = false)
            val objectTurn = if (d(PolicyQueryAnswerDefect.SIDE_WITH_MORE_RELATIONS)) {
                objectCost >= identityCost
            } else {
                objectCost <= identityCost
            }
            val expansion = if (objectTurn) {
                expand(objectSide.nodes, steps[first++], fromObject = true)
            } else {
                expand(identitySide.nodes, steps[last--], fromObject = false)
            }
            examined += expansion.examined
            val previous = if (objectTurn) objectSide else identitySide
            val depth = maxOf(previous.depth, expansion.reached.values.maxOfOrNull { it.dist } ?: 0)
            val side = Side(expansion.reached, depth)
            if (objectTurn) objectSide = side else identitySide = side
        }
        val found = meeting(objectSide, identitySide)
        val depth = if (d(PolicyQueryAnswerDefect.DEPTH_OBJECT_SIDE_ONLY)) objectSide.depth else {
            objectSide.depth + identitySide.depth
        }
        return PathResult(found, depth, examined)
    }

    private fun meeting(objectSide: Side, identitySide: Side): List<PathStep>? {
        val shared = objectSide.nodes.keys.filter { it in identitySide.nodes }
        val best = shared.minWithOrNull(
            compareBy<UUID> { objectSide.nodes.getValue(it).dist + identitySide.nodes.getValue(it).dist }
                .thenBy { it.toString() },
        )
        if (best != null) return objectSide.nodes.getValue(best).trail + identitySide.nodes.getValue(best).trail
        return objectSide.nodes.values.firstOrNull()?.trail?.takeIf { d(PolicyQueryAnswerDefect.PATH_END_NOT_CHECKED) }
    }

    /** Beziehungen der Art von [step], die von den [nodes] der Seite aus zu prüfen sind. */
    private fun cost(step: StepSeed, nodes: Set<UUID>, fromObject: Boolean) =
        nodes.sumOf { node -> followed(node, step, fromObject).size }

    private fun alongEdge(step: StepSeed, fromObject: Boolean) = (step.direction == PathDirection.FORWARD) == fromObject

    private fun followed(node: UUID, step: StepSeed, fromObject: Boolean): List<Edge> {
        val along = alongEdge(step, fromObject)
        return edges.filter { it.relationId == step.relationId && (if (along) it.from else it.to) == node }
    }

    private fun stepOf(edge: Edge, step: StepSeed) =
        if (step.direction == PathDirection.FORWARD) {
            PathStep(step.relationId, step.direction, edge.from, edge.to)
        } else {
            PathStep(step.relationId, step.direction, edge.to, edge.from)
        }

    /** Der Schritt [step] von allen [side]-Knoten aus; ein wiederholter folgt der Beziehung mindestens einmal. */
    private fun expand(side: Map<UUID, Reached>, step: StepSeed, fromObject: Boolean): Expansion {
        val along = alongEdge(step, fromObject)
        val reached = HashMap<UUID, Reached>()
        val queue = PriorityQueue<Pair<UUID, Reached>>(compareBy { it.second.dist })
        side.toSortedMap(compareBy { it.toString() }).forEach { (node, from) -> queue += node to from }
        val done = HashSet<UUID>()
        var examined = 0
        while (queue.isNotEmpty()) {
            val (node, from) = queue.poll()
            if (!done.add(node)) continue
            for (edge in followed(node, step, fromObject)) {
                examined++
                val next = if (along) edge.to else edge.from
                val line = if (fromObject) from.trail + stepOf(edge, step) else listOf(stepOf(edge, step)) + from.trail
                val known = reached[next]
                if (known != null && known.dist <= from.dist + 1) continue
                reached[next] = Reached(from.dist + 1, line)
                if (step.repeated) queue += next to reached.getValue(next)
            }
        }
        return Expansion(reached, examined)
    }
}
