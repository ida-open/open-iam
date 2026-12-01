package io.github.pt9912.openiam.build.architecture

import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Die Tabellen unter tools/repo/architecture/ und die Port-Namen aus SPEC-279 Nr. 1. Jeder Lesefehler landet in
 * fehler und macht den Lauf zum ungueltigen Pruefaufbau (Exit 2).
 */
class Konfiguration(val wurzel: File) {
    val fehler = mutableListOf<String>()
    val verzeichnis = File(wurzel, "tools/repo/architecture")

    val rollen: Map<String, ModulRolle> = lesen("rollen.txt", 4).mapNotNull { (nr, f) ->
        val rolle = Rolle.von(f[1])
        val art = Art.von(f[2])
        val zweite = f[3].takeUnless { it == "-" }
        when {
            rolle == null -> fehlerBei("rollen.txt", nr, "unbekannte Rolle '${f[1]}'")
            art == null -> fehlerBei("rollen.txt", nr, "unbekannte Art '${f[2]}'")
            zweite != null && zweite != "adapter.driving" && zweite != "adapter.driven" ->
                fehlerBei("rollen.txt", nr, "unbekanntes Paket der zweiten Rolle '$zweite'")
            else -> ModulRolle(f[0], rolle, art, zweite)
        }
    }.associateBy { it.modul }

    /** Verzeichnis (relativ) zu Rolle und Art. */
    val verzeichnisse: Map<String, Pair<Rolle, Art>> = lesen("verzeichnisse.txt", 3).mapNotNull { (nr, f) ->
        val rolle = Rolle.von(f[1])
        val art = Art.von(f[2])
        if (rolle == null || art == null) fehlerBei("verzeichnisse.txt", nr, "unbekannte Rolle oder Art") else
            f[0].trimEnd('/') to (rolle to art)
    }.toMap()

    val kanten: Map<String, Set<String>> = lesen("kanten.txt", 2).associate { (_, f) ->
        f[0] to (if (f[1] == "-") emptySet() else f[1].split(",").map { it.trim() }.toSet())
    }

    val technik: List<Technik> = lesen("technik.txt", 4).map { (_, f) ->
        fun liste(s: String) = if (s == "-" || s == "keiner") emptyList() else s.split(",").map { it.trim() }
        Technik(f[0], liste(f[1]), liste(f[2]), liste(f[3]).toSet(), f[3] == "keiner")
    }

    val ausnahmen: List<Ausnahme> = lesen("ausnahmen.txt", 8).mapNotNull { (nr, f) ->
        val leer = f.indexOfFirst { it.isBlank() }
        val scope = f[2].split(":", limit = 2)
        val ablauf = try {
            LocalDate.parse(f[6])
        } catch (e: DateTimeParseException) {
            null
        }
        val rolle = rollen[scope[0]]
        when {
            leer >= 0 -> fehlerBei("ausnahmen.txt", nr, "unvollstaendige Ausnahme (Feld ${leer + 1} leer, SPEC-080)")
            ablauf == null -> fehlerBei("ausnahmen.txt", nr, "expiresAt '${f[6]}' ist kein Datum JJJJ-MM-TT")
            f[1] !in REGELN -> fehlerBei("ausnahmen.txt", nr, "ruleId '${f[1]}' gehoert nicht zu diesem Gate")
            rolle == null -> fehlerBei("ausnahmen.txt", nr, "Scope '${f[2]}' nennt kein Modul (scope-fremd, SPEC-080)")
            f[1] == "HEX-02" && rolle.rolle == Rolle.KERN ->
                fehlerBei("ausnahmen.txt", nr, "eine Ausnahme fuer HEX-02 im Kern legitimiert eine " +
                    "Kernabhaengigkeit (SPEC-076 b))")
            else -> Ausnahme(f[0], f[1], scope[0], scope.getOrNull(1)?.trimEnd('/'), ablauf, nr)
        }
    }.also { liste ->
        liste.groupBy { it.exceptionId }.filterValues { it.size > 1 }.keys.forEach {
            fehler += "ausnahmen.txt: exceptionId $it ist doppelt"
        }
    }

    private val spec279: List<String> = run {
        val zeilen = File(wurzel, "spec/specification.md").takeIf { it.isFile }?.readLines()
        if (zeilen == null) {
            fehler += "spec/specification.md fehlt"
            emptyList()
        } else {
            val start = zeilen.indexOfFirst { it.startsWith("### SPEC-279 ") }
            if (start < 0) {
                fehler += "spec/specification.md: Abschnitt SPEC-279 fehlt"
                emptyList()
            } else {
                val ende = (start + 1 until zeilen.size).firstOrNull { zeilen[it].startsWith("### ") } ?: zeilen.size
                zeilen.subList(start, ende)
            }
        }
    }

    /** Die Namen der Driving und Driven Ports aus SPEC-279 Nr. 1. */
    val ports: Set<String> = run {
        val namen = mutableSetOf<String>()
        var drin = false
        for (zeile in spec279) {
            val punkt = Regex("""^\s+- \*\*([^*]+):\*\*""").find(zeile)
            if (punkt != null) drin = punkt.groupValues[1] == "Driving Port" || punkt.groupValues[1] == "Driven Port"
            else if (zeile.isBlank() || Regex("""^\d+\. """).containsMatchIn(zeile)) drin = false
            if (drin) {
                Regex("`([A-Z][A-Za-z0-9]+)`").findAll(zeile).forEach { namen += it.groupValues[1] }
            }
        }
        if (namen.isEmpty()) fehler += "SPEC-279 Nr. 1: keine Driving oder Driven Ports gefunden"
        namen
    }

    /** Rolle zu Modulen aus der Tabelle in SPEC-279 Nr. 2; ein Name mit `*` am Ende ist ein Praefix. */
    val specRollen: Map<Rolle, Set<String>> = run {
        val ergebnis = mutableMapOf<Rolle, MutableSet<String>>()
        val kopf = spec279.indexOfFirst { it.trim() == "| Rolle | Module |" }
        if (kopf < 0) fehler += "SPEC-279 Nr. 2: Tabelle der Rollen fehlt"
        else for (zeile in spec279.drop(kopf + 2)) {
            if (!zeile.trim().startsWith("|")) break
            val spalten = zeile.trim().trim('|').split("|")
            val rolle = SPEC_ROLLEN[spalten[0].trim()]
            if (rolle == null) {
                fehler += "SPEC-279 Nr. 2: unbekannte Rolle '${spalten[0].trim()}'"
                continue
            }
            ergebnis.getOrPut(rolle) { mutableSetOf() } += modulNamen(spalten.drop(1).joinToString("|"))
        }
        ergebnis
    }

    /** Modul zu Paket der zweiten Rolle aus der Tabelle in SPEC-279 Nr. 2 b). */
    val specZweiteRollen: Map<String, String> = run {
        val ergebnis = mutableMapOf<String, String>()
        val kopf = spec279.indexOfFirst { it.trim() == "| Modul | Hauptrolle | Paket der zweiten Rolle |" }
        if (kopf < 0) fehler += "SPEC-279 Nr. 2 b): Tabelle der zweiten Rollen fehlt"
        else for (zeile in spec279.drop(kopf + 2)) {
            if (!zeile.trim().startsWith("|")) break
            val spalten = zeile.trim().trim('|').split("|")
            val paket = Regex("`(adapter\\.driv(?:ing|en))`").find(spalten.getOrElse(2) { "" })?.groupValues?.get(1)
            if (paket == null) fehler += "SPEC-279 Nr. 2 b): Zeile ohne Paket: ${zeile.trim()}"
            else modulNamen(spalten[0]).forEach { ergebnis[it] = paket }
        }
        ergebnis
    }

    fun technikFuerPaket(name: String): Technik? = technik.firstOrNull { t -> t.pakete.any { name.startsWith(it) } }

    /**
     * Technik einer Fremdkoordinate `gruppe:artefakt`. Ein Eintrag ohne `:` trifft die Gruppe und ihre Untergruppen, einer
     * mit `:` genau diese Koordinate (etwa `org.xerial:sqlite-jdbc`). Es gilt der erste passende Eintrag.
     */
    fun technikFuerKoordinate(koordinate: String): Technik? {
        val gruppe = koordinate.substringBefore(":")
        return technik.firstOrNull { t ->
            t.gruppen.any { if (":" in it) koordinate == it else gruppe == it || gruppe.startsWith("$it.") }
        }
    }

    private fun modulNamen(text: String) =
        Regex("`((?:blf|open-iam)-[a-z0-9-]+\\*?)`").findAll(text).map { it.groupValues[1] }.toSet()

    private fun <T> fehlerBei(datei: String, nr: Int, text: String): T? {
        fehler += "$datei:$nr: $text"
        return null
    }

    /** Zeilen der Tabelle ohne Kommentare und Leerzeilen, je Zeile genau `felder` Felder. */
    private fun lesen(name: String, felder: Int): List<Pair<Int, List<String>>> {
        val datei = File(verzeichnis, name)
        if (!datei.isFile) {
            fehler += "tools/repo/architecture/$name fehlt"
            return emptyList()
        }
        return datei.readLines().mapIndexedNotNull { i, zeile ->
            if (zeile.isBlank() || zeile.startsWith("#")) return@mapIndexedNotNull null
            val f = zeile.split("|").map { it.trim() }
            if (f.size != felder) fehlerBei<Unit>(name, i + 1, "$felder Felder erwartet, ${f.size} gefunden")
                .let { null }
            else (i + 1) to f
        }
    }

    private companion object {
        val SPEC_ROLLEN = mapOf(
            "Kern" to Rolle.KERN,
            "Anwendungsschicht der IAM-Module" to Rolle.ANWENDUNG,
            "Driving Adapter" to Rolle.DRIVING,
            "Driven Adapter" to Rolle.DRIVEN,
            "Komposition" to Rolle.KOMPOSITION,
            "Werkzeug außerhalb des Hexagons" to Rolle.WERKZEUG,
            "Deklaration ohne Rolle im Hexagon" to Rolle.DEKLARATION,
            "Ohne Laufzeitrolle" to Rolle.OHNE,
        )
    }
}
