package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.WorkResult

/** Fällige und bearbeitete Zählerzeilen im Bestand der Installation. Die Gruppengröße ist der Fixture-Wert. */
internal class MemoryIssuerSummaries(private val groupSize: Int, private val defect: EntryDefect?) {
    private val ready = ArrayDeque<String>()
    private val done = ArrayList<String>()
    private var next = 0

    @Synchronized
    fun makeDue(count: Int): Set<String> = buildSet {
        repeat(count) {
            val id = "issuer-counter-${next++}"
            ready.addLast(id)
            add(id)
        }
    }

    @Synchronized
    fun due(): Set<String> = ready.toSet()

    @Synchronized
    fun processed(): List<String> = done.toList()

    @Synchronized
    fun run(): WorkResult {
        if (ready.isEmpty() && defect == EntryDefect.WORK_ISSUER_EMPTY_PROCESSED) return WorkResult(1, false)
        val count = if (defect == EntryDefect.WORK_ISSUER_OVER_LIMIT) ready.size else minOf(groupSize, ready.size)
        val more = ready.size > count && defect != EntryDefect.WORK_ISSUER_HIDES_REST
        if (defect != EntryDefect.WORK_ISSUER_REPORTS_WITHOUT_PROCESSING) {
            repeat(count) { done.add(ready.removeFirst()) }
        }
        return WorkResult(count, more)
    }
}
