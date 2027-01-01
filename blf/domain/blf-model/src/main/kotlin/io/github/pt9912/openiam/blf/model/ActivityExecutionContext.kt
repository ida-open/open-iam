package io.github.pt9912.openiam.blf.model

/**
 * Ausführungskontext einer Activity (SPEC-401 Nr. 3 d)). Neu erzeugte Threads erben dieselben Marken,
 * sofern sie vererbbare Thread-Lokale übernehmen. Bereits laufende Threads eines Pools erben keine.
 */
object ActivityExecutionContext {
    private class Mark(val outer: Mark?) {
        @Volatile
        var active = true
    }

    private val current = InheritableThreadLocal<Mark>()

    /** Auch ein Kind des inneren Aufrufs bleibt an einen noch laufenden äußeren Aufruf gebunden. */
    fun isActive(): Boolean = activeMark() != null

    /** Die Marke gilt bis zur Rückkehr oder Ausnahme von [execute], auch auf weiterlaufenden Kindern. */
    fun <T> run(execute: () -> T): T {
        val mark = Mark(activeMark())
        current.set(mark)
        try {
            return execute()
        } finally {
            mark.active = false
            if (mark.outer == null) current.remove() else current.set(mark.outer)
        }
    }

    private fun activeMark(): Mark? {
        var mark = current.get()
        while (mark != null && !mark.active) mark = mark.outer
        return mark
    }
}
