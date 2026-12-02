package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.io.File
import java.sql.DriverManager
import java.util.concurrent.atomic.AtomicInteger

/**
 * Ein Worker-Replikat der Messung: eine `Basiskomposition` mit ihrem `RecalculationWorker` in Grundeinstellung (Fäden
 * nach SPEC-511, Wartezeit nach SPEC-512, Übernahme nach SPEC-510). Verbindungen nach [Variante], jede Ausleihe
 * gemessen.
 *
 * Ablauf über Dateien im Signalverzeichnis: legt `bereit-<n>` an, startet den Worker mit dem Erscheinen von `start`,
 * hält ihn mit dem Erscheinen von `stopp` an und schreibt danach `ausleihen-<n>.csv` und zuletzt `fertig-<n>`
 * (Aufträge, die `runDue` als verarbeitet meldet, und den letzten Fehler des Workers).
 *
 * Die Allowlist der Komposition liest es aus [Freigeber], abgelegt von `laden` der Steuerung.
 *
 * Umgebung: `MESSUNG_JDBC_URL`, `MESSUNG_VARIANTE`, `MESSUNG_REPLIKAT` (Nummer), `MESSUNG_SIGNAL` (Verzeichnis).
 */
object Replikat {
    private const val VORRAT_GROESSE = 2

    @JvmStatic
    fun main(args: Array<String>) {
        val url = umgebung("MESSUNG_JDBC_URL")
        val variante = Variante.valueOf(umgebung("MESSUNG_VARIANTE"))
        val nummer = umgebung("MESSUNG_REPLIKAT").toInt()
        val signal = File(umgebung("MESSUNG_SIGNAL"))

        val vorrat = if (variante == Variante.VORRAT) Verbindungsvorrat(url, VORRAT_GROESSE) else null
        val verbindungen = MessendeVerbindungen(vorrat ?: { DriverManager.getConnection(url) })
        val allowlist = Freigeber.lesen()
        val app = Basiskomposition(verbindungen, allowlist = { allowlist })
        val verarbeitet = AtomicInteger()
        val port = BackgroundWorkPort { work, scope -> app.recalculation.runDue(work, scope).also { verarbeitet.addAndGet(it.processed) } }
        val worker = RecalculationWorker(port)

        File(signal, "bereit-$nummer").writeText("${ProcessHandle.current().pid()}\n")
        warten(File(signal, "start"))
        worker.start()
        warten(File(signal, "stopp"))
        worker.close()
        vorrat?.close()

        File(signal, "ausleihen-$nummer.csv").printWriter().use { aus ->
            aus.println(Ausleihe.KOPF)
            verbindungen.ausleihen.forEach { aus.println(it.zeile(nummer)) }
        }
        val fehler = worker.lastFailure.get()?.let { "${it::class.java.name}: ${it.message}" } ?: "-"
        File(signal, "fertig-$nummer").writeText("verarbeitet=${verarbeitet.get()}\nfehler=$fehler\n")
    }

    private fun warten(datei: File) {
        while (!datei.exists()) Thread.sleep(1)
    }

    private fun umgebung(name: String): String = System.getenv(name)?.takeIf { it.isNotBlank() } ?: error("$name fehlt")
}
