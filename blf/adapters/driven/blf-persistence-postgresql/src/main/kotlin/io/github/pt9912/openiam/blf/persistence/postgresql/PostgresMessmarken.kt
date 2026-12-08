package io.github.pt9912.openiam.blf.persistence.postgresql

internal enum class PostgresMarke {
    POOL_WAIT, POOL_VALIDATE, POOL_OPEN, TX, JDBC_COMMIT, JDBC_ROLLBACK,
    RIGHTS_LOCK, RIGHTS_WRITE, AUDIT_HEAD_LOCK, AUDIT_INSERT, AUDIT_HEAD_UPDATE, OUTBOX_INSERT,
}

private val messmarkenAktiv = java.lang.Boolean.getBoolean("openiam.recalculation.diagnostics")

/** Der Standardpfad erreicht keine JFR-Klasse und misst keine Zeit. */
internal inline fun <T> messmarke(
    marke: PostgresMarke,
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
        PostgresJfr.melden(marke, detail, start, status, menge)
    }
}
