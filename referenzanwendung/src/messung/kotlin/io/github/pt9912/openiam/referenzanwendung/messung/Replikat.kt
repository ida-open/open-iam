package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelMeasurement
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.atomic.AtomicInteger

/**
 * Ein Worker-Replikat der Messung bindet je Profil einen `RecalculationWorker` in Grundeinstellung (Fäden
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

        try {
            val ausgang = mitAufnahme(signal, nummer) { ausfuehren(url, nummer, signal) }
            fertig(signal, nummer, ausgang.verarbeitet, ausgang.fehler, ausgang.grundeinstellung)
        } catch (fehler: Exception) {
            fertig(signal, nummer, 0, fehlerText(fehler), "-")
            throw fehler
        }
    }

    private fun mitAufnahme(signal: File, nummer: Int, arbeit: () -> Endmeldung): Endmeldung {
        val lauf = System.getenv("MESSUNG_MARKEN_LAUF") ?: return arbeit()
        val aufnahme = try {
            Messaufnahme.starten(signal.resolve("aufnahme").toPath(), lauf, nummer)
        } catch (_: LinkageError) {
            error("JFR nicht verfügbar")
        }
        try {
            return arbeit()
        } finally {
            if (!aufnahme.beenden()) System.err.println("Diagnoseaufnahme für Replikat $nummer ungültig")
        }
    }

    private fun ausfuehren(url: String, nummer: Int, signal: File): Endmeldung {
        lateinit var verbindungen: MessendeVerbindungen
        val katalog = Katalogmessung()
        val bindung = Messbindung { DriverManager.getConnection(url) }
        val app = aufbau(bindung, katalog) { vorrat -> MessendeVerbindungen(vorrat, bindung).also { verbindungen = it } }
        return app.komposition.use {
            val verarbeitet = AtomicInteger()
            val port = BackgroundWorkPort { work, scope ->
                app.recalculation.runDue(work, scope).also { verarbeitet.addAndGet(it.processed) }
            }
            val worker = RecalculationWorker(port)
            File(signal, "bereit-$nummer").writeText("${ProcessHandle.current().pid()}\n")
            val start = File(signal, "start")
            val stopp = File(signal, "stopp")
            while (!start.exists() && !stopp.exists()) Thread.sleep(100)
            if (!stopp.exists()) worker.start()
            try {
                while (!stopp.exists() && worker.lastFailure.get() == null) Thread.sleep(100)
            } finally {
                worker.close()
            }
            File(signal, "ausleihen-$nummer.csv").printWriter().use { aus ->
                aus.println(Ausleihe.KOPF)
                verbindungen.ausleihen.forEach { aus.println(it.zeile(nummer)) }
            }
            File(signal, "katalog-$nummer.csv").writeText(katalog.zeilen(nummer).joinToString("\n", postfix = "\n"))
            val fehler = worker.lastFailure.get()?.let(::fehlerText) ?: "-"
            val nachweis = bindung.nachweis(verbindungen.ausleihen)
            Endmeldung(verarbeitet.get(), fehler, grundeinstellung(app.persistence) + " " + nachweis)
        }
    }

    private fun fertig(signal: File, nummer: Int, verarbeitet: Int, fehler: String, einstellung: String) {
        val temporaer = File(signal, ".fertig-$nummer")
        temporaer.writeText("verarbeitet=$verarbeitet\nfehler=$fehler\ngrundeinstellung=$einstellung\n")
        Files.move(temporaer.toPath(), File(signal, "fertig-$nummer").toPath(),
            StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    private fun fehlerText(fehler: Throwable): String =
        "${fehler::class.java.name}: ${fehler.message}".replace('\n', ' ').replace('\r', ' ')

    private fun aufbau(connect: () -> Connection, katalog: Katalogmessung, lease: (() -> Connection) -> () -> Connection): Aufbau {
        return when (System.getenv("MESSUNG_PROFIL") ?: "legacy") {
            "legacy" -> {
                val app = MessIdentity.app(connect, lease = lease, workerCatalog = katalog::binden)
                Aufbau(app, app.recalculation, app.persistence)
            }
            "modell" -> {
                val app = BlfModelComposition(connect, BlfModelMeasurement.INSTALLATION,
                    lease = lease, workerCatalog = katalog::binden)
                app.attach(MessLookup.MANDANT)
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

    private fun umgebung(name: String): String = System.getenv(name)?.takeIf { it.isNotBlank() } ?: error("$name fehlt")
}
