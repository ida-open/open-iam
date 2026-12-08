package io.github.pt9912.openiam.referenzanwendung.messung

import java.nio.file.Files
import java.nio.file.Path
import jdk.jfr.consumer.RecordedEvent
import jdk.jfr.consumer.RecordingFile

internal data class Marke(
    val quelle: String,
    val folge: Long,
    val operation: String,
    val detail: String,
    val faden: Long,
    val start: Long,
    val dauer: Long,
    val status: String,
    val anzahl: Int,
) {
    val ende: Long get() = Math.addExact(start, dauer)
}

internal object Markendaten {
    private const val PREFIX = "openiam.Recalculation"
    private val quellen = setOf("Engine", "Postgres")

    fun lesen(verzeichnis: Path, lauf: String, replikat: Int): List<Marke> {
        val soll = manifest(Files.readAllLines(verzeichnis.resolve("marker-$replikat.manifest")), lauf, replikat)
        val marken = RecordingFile(verzeichnis.resolve("marker-$replikat.jfr")).use {
            buildList {
                while (it.hasMoreEvents()) add(leseMarke(it.readEvent(), lauf, replikat))
            }
        }
        vollstaendig(marken, soll)
        return marken
    }

    private fun leseMarke(event: RecordedEvent, lauf: String, replikat: Int): Marke {
        val typ = event.eventType.name
        val quelle = typ.removePrefix(PREFIX)
        check(typ.startsWith(PREFIX) && quelle in quellen) { "Fremdes JFR-Ereignis: $typ" }
        check(event.getString("lauf") == lauf && event.getInt("replikat") == replikat) { "Fremde Messlaufbindung" }
        val marke = Marke(quelle, event.getLong("folge"), event.getString("marke"), event.getString("detail"),
            event.getLong("faden"), event.getLong("start"), event.getLong("dauer"), event.getString("status"),
            event.getInt("anzahl"))
        check(marke.start >= 0 && marke.dauer >= 0 && marke.ende >= marke.start && marke.faden >= 0)
        Markenform.pruefen(marke)
        return marke
    }

    private data class Soll(val letzteFolge: Long, val typen: Map<String, Int>)

    private fun manifest(zeilen: List<String>, lauf: String, replikat: Int): Map<String, Soll> {
        check(zeilen.take(4) == listOf("schema=1", "lauf=$lauf", "replikat=$replikat", "status=OK")) {
            "Endmanifest fehlt, Bindung oder Status ungültig"
        }
        val teile = zeilen.drop(4).joinToString("\n").split(Regex("(?m)^\\["))
        check(teile.first().isEmpty() && teile.size == 3)
        val werte = teile.drop(1).associate {
            val felder = it.lines()
            check(felder.size >= 4 && felder[0].endsWith("]") && felder[2] == "OK")
            val typ = felder[0].dropLast(1)
            val zaehler = felder.drop(3).filter(String::isNotEmpty).map { feld ->
                feld.substringBefore("=") to feld.substringAfter("=").toInt()
            }
            check(zaehler.map { count -> count.first }.toSet().size == zaehler.size)
            val letzte = felder[1].toLong()
            check(letzte >= 0 && zaehler.all { count -> count.second >= 0 } &&
                zaehler.sumOf { count -> count.second.toLong() } == letzte)
            typ to Soll(letzte, zaehler.toMap())
        }
        check(werte.keys == quellen)
        return werte
    }

    private fun vollstaendig(marken: List<Marke>, soll: Map<String, Soll>) {
        val gruppiert = marken.groupBy { it.quelle }
        for ((quelle, daten) in soll) {
            val beobachtet = gruppiert[quelle].orEmpty()
            val folge = beobachtet.map { it.folge }.sorted()
            check(folge.size.toLong() == daten.letzteFolge && folge.withIndex().all { (i, wert) -> wert == i + 1L }) {
                "Fehlende oder doppelte Folge in $quelle"
            }
            val typen = beobachtet.groupingBy { it.operation }.eachCount()
            check(typen == daten.typen.filterValues { it > 0 }) { "Abweichendes Typzählwerk in $quelle" }
        }
    }
}
