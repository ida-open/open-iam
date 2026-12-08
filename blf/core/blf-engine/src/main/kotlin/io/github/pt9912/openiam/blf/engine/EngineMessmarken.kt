package io.github.pt9912.openiam.blf.engine

internal enum class EngineMarke { QUEUE_CLAIM, JOB, JOB_ATTEMPT, RULE_LOAD, RULE_EVALUATE }

private val messmarkenAktiv = java.lang.Boolean.getBoolean("openiam.recalculation.diagnostics")

/** Der Standardpfad erreicht keine JFR-Klasse und misst keine Zeit. */
internal inline fun <T> messmarke(
    marke: EngineMarke,
    detail: String = "",
    ergebnis: (T) -> String = { "OK" },
    anzahl: (T) -> Int = { -1 },
    arbeit: () -> T,
): T {
    if (!messmarkenAktiv) return arbeit()
    val start = System.nanoTime()
    var status = "FAILED"
    var menge = -1
    try {
        return arbeit().also {
            status = ergebnis(it)
            menge = anzahl(it)
        }
    } catch (unterbrochen: InterruptedException) {
        status = "INTERRUPTED"
        throw unterbrochen
    } finally {
        EngineJfr.melden(marke, detail, start, status, menge)
    }
}
