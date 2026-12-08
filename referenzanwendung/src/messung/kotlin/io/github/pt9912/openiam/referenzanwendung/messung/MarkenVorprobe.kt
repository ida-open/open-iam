package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresConnectionPool
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Duration
import jdk.jfr.Recording
import jdk.jfr.consumer.RecordingFile

/** Nutzt eine isolierte Kopie eines über die Ports erzeugten A-Bestands mit einem Auftrag. */
internal object MarkenVorprobe {
    @JvmStatic
    fun main(args: Array<String>) {
        val verzeichnis = Path.of(args[1])
        val verbindung = { DriverManager.getConnection(args[0]) }
        val aufnahme = Messaufnahme.starten(verzeichnis, "Vorprobe", 1)
        val fachlich = runCatching {
            pool(verbindung)
            Recording().use {
                it.start()
                queue(verbindung)
            }
        }
        val beendet = aufnahme.beenden()
        fachlich.getOrThrow()
        check(beendet) { "Vorprobe konnte die Aufnahme nicht schließen" }
        val daten = Markendaten.lesen(verzeichnis, "Vorprobe", 1)
        val ersteQueue = daten.first { it.operation == "QUEUE_CLAIM" }
        pruefePool(daten.filter { it.ende <= ersteQueue.start })
        pruefeQueue(daten)
        pflichtmarken(daten)
        rotation(verzeichnis)
        luecke(verzeichnis)
        val lauf = runCatching { Markendaten.lesen(verzeichnis, "AndererLauf", 1) }.exceptionOrNull()
        check(lauf?.message == "Endmanifest fehlt, Bindung oder Status ungültig")
        println("MARKEN-GEGENPROBE falsche Laufbindung erkannt")
        println("MARKEN-VORPROBE Poolgrenzen, Claims, Auftrag, Versuch, TX und JFR-Vollständigkeit PASS")
    }

    private fun pool(verbinden: () -> Connection) {
        lateinit var erste: Connection
        var oeffnungen = 0
        val quelle = {
            verbinden().also { if (++oeffnungen == 1) erste = it }
        }
        PostgresConnectionPool(quelle, PersistenceSettings(connections = 1, connectionWait = Duration.ofMillis(120))).use { pool ->
            val tx = PostgresUnitOfWork(pool)
            pool().use {
                val timeout = runCatching { tx.execute(TransactionScope.Installation) { error("Slot ist belegt") } }
                check((timeout.exceptionOrNull() as? TransactionFailed)?.kind == TransactionFailed.Kind.UNAVAILABLE)
                try {
                    Thread.currentThread().interrupt()
                    check(runCatching { pool() }.exceptionOrNull() is SQLException)
                } finally {
                    Thread.interrupted()
                }
            }
            erste.close()
            tx.execute(TransactionScope.Installation) { Unit }
            check(oeffnungen == 2)
        }
    }

    private fun queue(verbinden: () -> Connection) {
        val tenant = TenantId("t-messung")
        var erste: Connection? = null
        val quelle = { verbinden().also { if (erste == null) erste = it } }
        Basiskomposition(quelle, persistence = PersistenceSettings(connections = 1)).use { app ->
            val auftraege = checkNotNull(app.recalculation.claim(tenant))
            check(auftraege.size == 2)
            checkNotNull(erste).close()
            auftraege.forEach { check(app.recalculation.process(it) == JobOutcome.COMPLETED) }
            check(checkNotNull(app.recalculation.claim(tenant)).isEmpty())
            check(app.recalculation.claim(TenantId("t-fehlt"), unknownIsError = false) == null)
            val unbekannt = runCatching { app.recalculation.claim(TenantId("t-fehlt")) }.exceptionOrNull()
            check((unbekannt as? BlfException)?.code == ErrorCode.TENANT_UNKNOWN)
        }
    }

    private fun pruefePool(daten: List<Marke>) {
        val wait = daten.filter { it.operation == "POOL_WAIT" }
        val timeout = wait.single { it.status == "TIMEOUT" }
        check(timeout.dauer >= Duration.ofMillis(120).toNanos())
        check(wait.count { it.status == "INTERRUPTED" } == 1)
        val invalid = daten.single { it.operation == "POOL_VALIDATE" && it.status == "INVALID" }
        val ersatz = daten.single { it.operation == "POOL_OPEN" }
        check(invalid.ende <= ersatz.start && invalid.faden == ersatz.faden)
        check(daten.any { it.operation == "POOL_VALIDATE" && it.status == "OK" })
        val tx = daten.filter { it.operation == "TX" }
        check(tx.any { it.status == "FAILED" && it.start <= timeout.start && it.ende >= timeout.ende })
        check(daten.any { it.operation == "JDBC_COMMIT" && it.status == "OK" })
    }

    private fun pruefeQueue(daten: List<Marke>) {
        val claims = daten.filter { it.operation == "QUEUE_CLAIM" }
        check(claims.map { it.status to it.anzahl }.toSet() == setOf("OK" to 2, "EMPTY" to 0, "FAILED" to -1, "SKIPPED" to -1))
        val jobs = daten.filter { it.operation == "JOB" && it.status == "COMPLETED" }
        val versuche = daten.filter { it.operation == "JOB_ATTEMPT" && it.status == "COMPLETED" }
        check(jobs.size == 2 && versuche.size == 2)
        jobs.zip(versuche).forEach { (job, versuch) ->
            check(job.start <= versuch.start && job.ende >= versuch.ende && job.faden == versuch.faden)
            check(daten.count { it.operation == "TX" && it.start >= versuch.start && it.ende <= versuch.ende } == 2)
        }
    }

    private fun pflichtmarken(daten: List<Marke>) {
        val ersterClaim = daten.first { it.operation == "QUEUE_CLAIM" }
        val auftraege = daten.filter { it.start >= ersterClaim.start }
        val fenster = Markenhierarchie.bilden(auftraege)
        Markenpruefung.pflichtmarken(fenster, Messprofil.A, 2)
        val ersatz = fenster.single { tx -> tx.marke.operation == "TX" &&
            tx.direkt.any { it.operation == "RULE_EVALUATE" } && tx.direkt.any { it.operation == "POOL_OPEN" } }
        check(ersatz.direkt.any { it.operation == "POOL_VALIDATE" && it.status == "INVALID" })
        val leer = runCatching { Markenpruefung.pflichtmarken(emptyList(), Messprofil.A, 2) }.exceptionOrNull()
        check(leer?.message == "Abgeschlossene Aufträge und Schreib-Commits weichen ab")
        val ohneErsatz = Markenhierarchie.bilden(auftraege - ersatz.direkt.single { it.operation == "POOL_OPEN" })
        val poolLuecke = runCatching { Markenpruefung.pflichtmarken(ohneErsatz, Messprofil.A, 2) }.exceptionOrNull()
        check(poolLuecke?.message == "Unvollständige Marke in der Vorbereitungstransaktion")
        val regel = auftraege.first { it.operation == "RULE_EVALUATE" }
        val ohneRegel = Markenhierarchie.bilden(auftraege - regel)
        val luecke = runCatching { Markenpruefung.pflichtmarken(ohneRegel, Messprofil.A, 2) }.exceptionOrNull()
        check(luecke?.message == "Unvollständige Marke in der Vorbereitungstransaktion")
        val zuSpaet = regel.copy(start = auftraege.maxOf { it.ende } + 1)
        val fremd = runCatching { Markenhierarchie.bilden(auftraege - regel + zuSpaet) }.exceptionOrNull()
        check(fremd?.message == "Fehlendes Elternfenster für RULE_EVALUATE")
        println("MARKEN-GEGENPROBE fehlende Regelmarke, Ersatzöffnung, leere Aufnahme und falsches Kindfenster erkannt")
    }

    private fun rotation(verzeichnis: Path) {
        val roh = Files.readAllBytes(verzeichnis.resolve("marker-1.jfr"))
        val ersterChunk = ByteBuffer.wrap(roh).getLong(8).toInt()
        check(ersterChunk > 0 && ersterChunk < roh.size) { "Keine vollständigen Folgeschunks" }
        val gekuerzt = Files.createDirectory(verzeichnis.resolve("fehlender-chunk"))
        val datei = gekuerzt.resolve("marker-1.jfr")
        Files.write(datei, roh.copyOfRange(ersterChunk, roh.size))
        Files.copy(verzeichnis.resolve("marker-1.manifest"), gekuerzt.resolve("marker-1.manifest"))
        check(RecordingFile.readAllEvents(datei).isNotEmpty()) { "Gekürzte Aufnahme enthält keine Daten" }
        val fehler = runCatching { Markendaten.lesen(gekuerzt, "Vorprobe", 1) }.exceptionOrNull()
        check(fehler?.message == "Fehlende oder doppelte Folge in Postgres")
        println("MARKEN-GEGENPROBE Verlust eines vollständigen JFR-Chunks erkannt")
    }

    private fun luecke(verzeichnis: Path) {
        val original = verzeichnis.resolve("marker-1.jfr")
        val falsch = Files.createDirectory(verzeichnis.resolve("lesbare-luecke"))
        Files.copy(verzeichnis.resolve("marker-1.manifest"), falsch.resolve("marker-1.manifest"),
            StandardCopyOption.REPLACE_EXISTING)
        RecordingFile(original).use { datei ->
            datei.write(falsch.resolve("marker-1.jfr")) { event ->
                event.eventType.name != "openiam.RecalculationEngine" || event.getLong("folge") != 1L
            }
        }
        val fehler = runCatching { Markendaten.lesen(falsch, "Vorprobe", 1) }.exceptionOrNull()
        check(fehler?.message == "Fehlende oder doppelte Folge in Engine")
    }
}
