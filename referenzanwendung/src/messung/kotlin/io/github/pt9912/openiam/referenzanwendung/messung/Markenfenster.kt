package io.github.pt9912.openiam.referenzanwendung.messung

internal data class Markenfenster(val marke: Marke, val eltern: Marke?, val direkt: MutableList<Marke> = mutableListOf()) {
    /** Exklusive Zeit im lokalen Fenster. Direkte Intervalle werden vereinigt. */
    fun rest(): Long {
        var belegt = 0L
        var letztesEnde = marke.start
        for (teil in direkt.sortedBy { it.start }) {
            val beginn = maxOf(teil.start, letztesEnde)
            if (teil.ende > beginn) belegt += teil.ende - beginn
            letztesEnde = maxOf(letztesEnde, teil.ende)
        }
        return marke.dauer - belegt
    }
}

internal object Markenhierarchie {
    fun bilden(marken: List<Marke>): List<Markenfenster> = marken.groupBy { it.faden }.values.flatMap(::faden)

    private fun faden(marken: List<Marke>): List<Markenfenster> {
        val ordnung = compareBy<Marke> { it.start }.thenByDescending { it.ende }.thenBy { tiefe(it.operation) }
        val offen = ArrayDeque<Markenfenster>()
        return marken.sortedWith(ordnung).map { kind ->
            while (offen.isNotEmpty() && offen.last().marke.ende <= kind.start) offen.removeLast()
            val eltern = offen.lastOrNull()
            check(eltern == null || kind.ende <= eltern.marke.ende) { "Überkreuztes lokales Messfenster" }
            check(zulaessig(kind.operation, eltern?.marke?.operation)) { "Fehlendes Elternfenster für ${kind.operation}" }
            val fenster = Markenfenster(kind, eltern?.marke)
            eltern?.direkt?.add(kind)
            if (tiefe(kind.operation) < 3) offen.addLast(fenster)
            fenster
        }
    }

    private fun zulaessig(kind: String, eltern: String?): Boolean = when (kind) {
        "JOB", "QUEUE_CLAIM" -> eltern == null
        "JOB_ATTEMPT" -> eltern == "JOB"
        "TX" -> eltern in setOf(null, "JOB", "JOB_ATTEMPT", "QUEUE_CLAIM")
        else -> eltern == "TX"
    }

    private fun tiefe(operation: String): Int = when (operation) {
        "JOB", "QUEUE_CLAIM" -> 0
        "JOB_ATTEMPT" -> 1
        "TX" -> 2
        else -> 3
    }
}
