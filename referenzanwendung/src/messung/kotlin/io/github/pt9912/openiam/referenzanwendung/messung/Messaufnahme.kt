package io.github.pt9912.openiam.referenzanwendung.messung

import java.lang.reflect.Method
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import jdk.jfr.Event
import jdk.jfr.FlightRecorder
import jdk.jfr.Recording
import jdk.jfr.RecordingState

/** Die optionale Aufnahme startet vor dem Aufbau der Messkomposition. */
internal class Messaufnahme private constructor(
    private val aufnahme: Recording,
    private val temporaer: Path,
    private val ziel: Path,
    private val manifest: Path,
    private val lauf: String,
    private val replikat: Int,
    private val zaehlwerke: Map<String, Method>,
) {
    fun beenden(): Boolean {
        var okay = false
        try {
            if (aufnahme.state == RecordingState.RUNNING) {
                aufnahme.stop()
                aufnahme.dump(temporaer)
                Files.move(temporaer, ziel, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                okay = true
            }
        } catch (_: Exception) {
            okay = false
        } finally {
            val geschlossen = runCatching { aufnahme.close() }.isSuccess
            okay = okay && geschlossen
            runCatching { Files.deleteIfExists(temporaer) }
        }
        val daten = runCatching { zaehlwerke.mapValues { (_, method) -> method.invoke(null) as String } }
        okay = okay && daten.getOrNull()?.values?.all { it.lineSequence().elementAtOrNull(1) == "OK" } == true
        return runCatching {
            val text = buildString {
                appendLine("schema=1")
                appendLine("lauf=$lauf")
                appendLine("replikat=$replikat")
                appendLine("status=${if (okay) "OK" else "FEHLER"}")
                daten.getOrNull()?.forEach { (art, zeilen) -> appendLine("[$art]"); append(zeilen) }
            }
            Files.writeString(manifest, text)
            okay
        }.getOrDefault(false)
    }

    /** Die Prozessprobe schließt die JFR-Aufnahme während eines freigegebenen Laufs. */
    fun unterbrechen() {
        aufnahme.close()
    }

    companion object {
        const val STANDARD_LIMIT = 16L * 1024 * 1024
        private val quelle = mapOf(
            "Engine" to "io.github.pt9912.openiam.blf.engine.Engine",
            "Postgres" to "io.github.pt9912.openiam.blf.persistence.postgresql.Postgres",
        )

        fun starten(verzeichnis: Path, lauf: String, replikat: Int, limit: Long = STANDARD_LIMIT): Messaufnahme {
            require(lauf.matches(Regex("[A-Za-z0-9_-]{1,64}")) && replikat > 0 && limit in 1..STANDARD_LIMIT)
            check(FlightRecorder.isAvailable()) { "JFR nicht verfügbar" }
            val temp = Files.createTempFile(verzeichnis, ".marker-$replikat-", ".jfr")
            val aufnahme = Recording()
            try {
                vorbereiten(aufnahme, limit, lauf, replikat)
                val zaehlwerke = quelle.mapValues { (_, prefix) ->
                    val event = Class.forName(prefix + "Markenereignis").asSubclass(Event::class.java)
                    aufnahme.enable(event).withoutThreshold().withoutStackTrace()
                    Class.forName(prefix + "Jfr").getMethod("manifest")
                }
                aufnahme.start()
                return Messaufnahme(aufnahme, temp, verzeichnis.resolve("marker-$replikat.jfr"),
                    verzeichnis.resolve("marker-$replikat.manifest"), lauf, replikat, zaehlwerke)
            } catch (failure: Throwable) {
                runCatching { aufnahme.close() }.exceptionOrNull()?.let(failure::addSuppressed)
                runCatching { Files.deleteIfExists(temp) }.exceptionOrNull()?.let(failure::addSuppressed)
                throw failure
            }
        }

        private fun vorbereiten(aufnahme: Recording, limit: Long, lauf: String, replikat: Int) {
            aufnahme.maxSize = limit
            aufnahme.setToDisk(true)
            System.setProperty("openiam.recalculation.diagnostics.origin", System.nanoTime().toString())
            System.setProperty("openiam.recalculation.diagnostics.run", lauf)
            System.setProperty("openiam.recalculation.diagnostics.replica", replikat.toString())
            System.setProperty("openiam.recalculation.diagnostics", "true")
        }
    }
}
