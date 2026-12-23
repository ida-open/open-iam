package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet

/** Historische Positionsverpflichtung innerhalb des gebundenen Versionsintervalls. */
internal data class HistoricalPosition(val version: Long, val attributeId: String)

/** Lokale fachliche Herkunftsregel, bestimmt an den autoritativen Versionsfakten. */
internal sealed interface HistoricalFact {
    data object Event : HistoricalFact
    data object Carried : HistoricalFact
    data class Foreign(val causes: CauseSet) : HistoricalFact
    data class Own(val reads: Set<HistoricalPosition>) : HistoricalFact
}

/** Die tatsächliche Herleitung des produktiven Versionsdurchlaufs. */
internal data class OriginStep(
    val fact: HistoricalFact,
    val successors: Set<HistoricalPosition>,
    val contribution: CauseSet? = null,
)

/** Abgelöster technischer Herkunftsgraph mit ausgewiesener Wurzelmenge. */
internal class OriginResolution(roots: Set<HistoricalPosition>, steps: Map<HistoricalPosition, OriginStep>) {
    val roots: Set<HistoricalPosition> = java.util.Set.copyOf(roots)
    val steps: Map<HistoricalPosition, OriginStep> = java.util.Collections.unmodifiableMap(steps.mapValues { (_, step) ->
        val fact = when (val recorded = step.fact) {
            is HistoricalFact.Own -> HistoricalFact.Own(java.util.Set.copyOf(recorded.reads))
            is HistoricalFact.Foreign -> HistoricalFact.Foreign(recorded.causes.immutableSnapshot())
            else -> recorded
        }
        step.copy(
            fact = fact, successors = java.util.Set.copyOf(step.successors),
            contribution = step.contribution?.immutableSnapshot(),
        )
    })
}

/**
 * Abgeschlossene Fremdbeitragssammlung der tatsächlich benötigten Positionen.
 * Die Wurzeln und ihr gesamter Abschluss werden gegen die unabhängig gelesenen lokalen Fakten geprüft.
 */
internal class CheckedHistoryOrigin private constructor(
    contributions: List<CauseSet>, positions: Set<HistoricalPosition>,
) {
    val contributions: List<CauseSet> = java.util.List.copyOf(contributions.map(CauseSet::immutableSnapshot))

    /** Die Wurzeln und jede Position, über die die Herleitung lief. */
    val positions: Set<HistoricalPosition> = java.util.Set.copyOf(positions)

    companion object {
        fun verify(
            eventVersion: Long,
            lockedVersion: Long,
            reads: Set<String>,
            resolution: OriginResolution,
            fact: (HistoricalPosition) -> HistoricalFact?,
        ): CheckedHistoryOrigin? {
            if (eventVersion > lockedVersion) return null
            val roots = reads.mapTo(linkedSetOf()) { HistoricalPosition(lockedVersion, it) }
            if (resolution.roots != roots) return null
            val remaining = ArrayDeque(roots)
            val visited = linkedSetOf<HistoricalPosition>()
            while (remaining.isNotEmpty()) {
                val position = remaining.removeFirst()
                if (!visited.add(position)) continue
                if (position.version !in eventVersion..lockedVersion) return null
                val step = resolution.steps[position] ?: return null
                val expected = fact(position) ?: return null
                if (step != expectedStep(position, eventVersion, expected)) return null
                if (step.successors.any { it.version !in eventVersion until position.version }) return null
                remaining.addAll(step.successors)
            }
            if (resolution.steps.keys != visited) return null
            return CheckedHistoryOrigin(resolution.steps.values.mapNotNull { it.contribution }, visited)
        }

        private fun expectedStep(
            position: HistoricalPosition,
            eventVersion: Long,
            fact: HistoricalFact,
        ): OriginStep? {
            if (position.version == eventVersion) {
                return if (fact == HistoricalFact.Event) OriginStep(fact, emptySet()) else null
            }
            val previous = setOf(position.copy(version = position.version - 1))
            return when (fact) {
                HistoricalFact.Event -> null
                HistoricalFact.Carried -> OriginStep(fact, previous)
                is HistoricalFact.Foreign -> OriginStep(fact, previous, fact.causes)
                is HistoricalFact.Own -> OriginStep(fact, fact.reads)
            }
        }
    }
}

/** Abgelöster fachlicher Urheberwert für geprüfte Bindungen; der Port-Wert trägt seine übergebenen Mengen. */
internal fun CauseSet.immutableSnapshot(): CauseSet = CauseSet.of(
    java.util.Collections.unmodifiableSet(LinkedHashSet(origins)),
    java.util.Collections.unmodifiableSet(LinkedHashSet(actors)),
    unknown,
)
