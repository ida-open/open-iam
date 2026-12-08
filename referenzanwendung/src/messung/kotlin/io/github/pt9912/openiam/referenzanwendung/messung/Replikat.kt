package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelMeasurement
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.atomic.AtomicInteger

/**
 * Ein Worker-Replikat der Messung: eine `Basiskomposition` mit ihrem `RecalculationWorker` in Grundeinstellung (Fäden
 * nach SPEC-511, Wartezeit nach SPEC-512, Übernahme nach SPEC-510) und dem Vorrat der Verbindungen in Grundeinstellung
 * (SPEC-441 Nr. 2 h)); jede Ausleihe des Vorrats ist gemessen.
 *
 * Ablauf über Dateien im Signalverzeichnis: legt `bereit-<n>` an, startet den Worker mit dem Erscheinen von `start`,
 * hält ihn mit dem Erscheinen von `stopp` an und schreibt danach `ausleihen-<n>.csv` und zuletzt `fertig-<n>`
 * (Aufträge, die `runDue` als verarbeitet meldet, den letzten Fehler des Workers und die Werte der Grundeinstellung).
 *
 * Das Replikat liest den übernommenen Freigeberstand über seinen Katalog aus der Datenbank.
 *
 * Umgebung: `MESSUNG_JDBC_URL`, `MESSUNG_REPLIKAT` (Nummer), `MESSUNG_SIGNAL` (Verzeichnis).
 */
object Replikat {
    @JvmStatic
    fun main(args: Array<String>) {
        val url = umgebung("MESSUNG_JDBC_URL")
        val nummer = umgebung("MESSUNG_REPLIKAT").toInt()
        val signal = File(umgebung("MESSUNG_SIGNAL"))

        lateinit var verbindungen: MessendeVerbindungen
        val app = aufbau(url) { vorrat -> MessendeVerbindungen(vorrat).also { verbindungen = it } }
        val verarbeitet = AtomicInteger()
        val port = BackgroundWorkPort { work, scope -> app.recalculation.runDue(work, scope).also { verarbeitet.addAndGet(it.processed) } }
        val worker = RecalculationWorker(port)

        File(signal, "bereit-$nummer").writeText("${ProcessHandle.current().pid()}\n")
        warten(File(signal, "start"))
        worker.start()
        warten(File(signal, "stopp"))
        worker.close()
        app.komposition.close()

        File(signal, "ausleihen-$nummer.csv").printWriter().use { aus ->
            aus.println(Ausleihe.KOPF)
            verbindungen.ausleihen.forEach { aus.println(it.zeile(nummer)) }
        }
        val fehler = worker.lastFailure.get()?.let { "${it::class.java.name}: ${it.message}" } ?: "-"
        File(signal, "fertig-$nummer").writeText(
            "verarbeitet=${verarbeitet.get()}\nfehler=$fehler\ngrundeinstellung=${grundeinstellung(app.persistence)}\n",
        )
    }

    private fun aufbau(url: String, lease: (() -> Connection) -> () -> Connection): Aufbau {
        val connect = { DriverManager.getConnection(url) }
        return when (System.getenv("MESSUNG_PROFIL") ?: "legacy") {
            "legacy" -> {
                val app = Basiskomposition(connect, lease = lease)
                Aufbau(app, app.recalculation, app.persistence)
            }
            "modell" -> {
                val app = BlfModelComposition(connect, BlfModelMeasurement.INSTALLATION, lease = lease)
                Aufbau(app, app.recalculation, app.persistence)
            }
            else -> error("Unbekanntes Messprofil")
        }
    }

    private data class Aufbau(
        val komposition: AutoCloseable, val recalculation: BackgroundWorkPort, val persistence: PersistenceSettings,
    )

    /** Fäden, Aufträge je Übernahme und Vorrat der Verbindungen, die dieses Replikat fährt (SPEC-203 Nr. 2 e)). */
    private fun grundeinstellung(vorrat: PersistenceSettings): String =
        "faeden=${RecalculationWorker.RECALCULATION_WORKER_THREADS} uebernahme=${RecalculationRunner.RECALCULATION_CLAIM_SIZE} " +
            "vorrat=${vorrat.connections} wartegrenze_s=${vorrat.connectionWait.seconds} " +
            "hoechstalter_min=${vorrat.connectionMaxLifetime.toMinutes()}"

    private fun warten(datei: File) {
        while (!datei.exists()) Thread.sleep(1)
    }

    private fun umgebung(name: String): String = System.getenv(name)?.takeIf { it.isNotBlank() } ?: error("$name fehlt")
}
