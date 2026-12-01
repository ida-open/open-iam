package io.github.pt9912.openiam.build.architecture

import java.io.File

/**
 * Was ohne Uebersetzung pruefbar ist: Rollen und Verzeichnisse (Pruefaufbau), Modulgraph, Quelltext (Paket der zweiten
 * Rolle, Ort der Ports) und die Befunde von a-check. Die Bytecode-Pruefung laeuft nur nach einer Vorpruefung ohne
 * offenen Befund.
 */
class Vorpruefung(
    private val konfiguration: Konfiguration,
    private val module: List<GradleModul>,
    private val aCheckAusgabe: File,
    private val aCheckExit: File,
) {
    val wurzel: File = konfiguration.wurzel
    val fehler = mutableListOf<String>()
    val befunde = mutableListOf<Befund>()
    private val regeln = Regeln(konfiguration)
    private val rollen = konfiguration.rollen

    /** Paket zu Modul aus dem Quelltext, fuer die Aufloesung der Importe aus a-check. */
    private val paketeJeModul = mutableMapOf<String, MutableSet<String>>()
    var quelldateien = 0
        private set
    var kantenGeprueft = 0
        private set
    var aCheckBefunde = 0
        private set

    fun laufen(): Vorpruefung {
        fehler += konfiguration.fehler
        pruefaufbau()
        if (fehler.isEmpty()) {
            modulgraph()
            quelltext()
            aCheck()
        }
        return this
    }

    fun endpunkt(modul: String, paket: String?): Endpunkt? {
        val rolle = rollen[modul] ?: return null
        return Endpunkt(rolle, paketRolle(rolle, paket))
    }

    private fun paketRolle(rolle: ModulRolle, paket: String?): Rolle? {
        val p = paket ?: return null
        return when {
            ".adapter.driving." in "$p." -> Rolle.DRIVING
            ".adapter.driven." in "$p." -> Rolle.DRIVEN
            else -> null
        }.takeIf { it != null && rolle.zweiteRolle != null }
    }

    private fun pruefaufbau() {
        if (module.isEmpty()) fehler += "keine Gradle-Projekte gefunden: die Pruefmenge ist leer"
        val namen = module.map { it.name }.toSet()
        module.filter { it.name !in rollen }.forEach {
            fehler += "Modul ${it.name} (${it.verzeichnis}) hat keine Rolle in tools/repo/architecture/rollen.txt " +
                "(SPEC-279 Nr. 2)"
        }
        rollen.keys.filter { it !in namen }.forEach { fehler += "rollen.txt nennt $it, settings.gradle.kts nicht" }
        konfiguration.kanten.keys.filter { it !in namen }.forEach { fehler += "kanten.txt nennt $it, settings.gradle.kts nicht" }
        namen.filter { it !in konfiguration.kanten && rollen[it]?.rolle != Rolle.KOMPOSITION }.forEach {
            fehler += "kanten.txt fuehrt $it nicht"
        }
        for (m in module) {
            val rolle = rollen[m.name] ?: continue
            val ort = konfiguration.verzeichnisse.keys.filter { m.verzeichnis == it || m.verzeichnis.startsWith("$it/") }
                .maxByOrNull { it.length }
            val soll = ort?.let { konfiguration.verzeichnisse.getValue(it) }
            if (soll != rolle.rolle to rolle.art) {
                fehler += "Modul ${m.name} liegt in ${m.verzeichnis}, das ist nicht das Verzeichnis fuer " +
                    "${rolle.rolle.bezeichnung}/${rolle.art.bezeichnung} (verzeichnisse.txt)"
            }
        }
        // Ein Verzeichnis mit Build-Datei ausserhalb der Modulliste wird nicht gebaut; seine Tests laufen nie.
        val projektVerzeichnisse = module.map { it.verzeichnis }.toSet()
        wurzel.walkTopDown()
            .onEnter { d -> d == wurzel || d.name !in UEBERSPRUNGEN && !d.name.startsWith(".") }
            .filter { it.isFile && it.name == "build.gradle.kts" && it.parentFile != wurzel }
            .map { it.parentFile.relativeTo(wurzel).invariantSeparatorsPath }
            .filter { it !in projektVerzeichnisse }
            .sorted()
            .forEach { fehler += "$it/build.gradle.kts gehoert zu keinem Projekt in settings.gradle.kts" }
        // Die Rollen gegen die Tabellen der Spezifikation.
        for ((rolle, specModule) in konfiguration.specRollen) {
            if (rolle == Rolle.KOMPOSITION) continue
            val hier = rollen.values.filter { it.rolle == rolle }.map { it.modul }.toSet()
            val gedeckt = hier.filter { m -> specModule.any { s -> m == s || s.endsWith("*") && m.startsWith(s.dropLast(1)) } }
            (hier - gedeckt.toSet()).forEach { fehler += "rollen.txt: $it ist ${rolle.bezeichnung}, SPEC-279 Nr. 2 nicht" }
            specModule.filter { s -> !s.endsWith("*") && s !in hier }.forEach {
                fehler += "SPEC-279 Nr. 2: $it ist ${rolle.bezeichnung}, rollen.txt nicht"
            }
        }
        // .a-check.yml nennt jedes Modul unter resolution und jede Technik unter tech.
        val aCheckKonfiguration = File(wurzel, ".a-check.yml").takeIf { it.isFile }?.readText()
        if (aCheckKonfiguration == null) fehler += ".a-check.yml fehlt"
        else {
            for (m in module) for (sprache in listOf("kotlin", "java")) {
                if ("- ${m.verzeichnis}/src/main/$sprache/io/github/pt9912/openiam\n" !in aCheckKonfiguration) {
                    fehler += ".a-check.yml: resolution.$sprache.roots fuehrt ${m.verzeichnis} nicht"
                }
            }
            for (paket in konfiguration.technik.flatMap { it.pakete }) {
                if ("pattern: \"${paket.trimEnd('.')}\"" !in aCheckKonfiguration) {
                    fehler += ".a-check.yml: tech fuehrt ${paket.trimEnd('.')} aus technik.txt nicht"
                }
            }
        }
        val zweiteHier = rollen.values.filter { it.zweiteRolle != null }.associate { it.modul to it.zweiteRolle!! }
        if (konfiguration.specZweiteRollen.isNotEmpty() && zweiteHier != konfiguration.specZweiteRollen) {
            fehler += "Zweite Rollen weichen ab: rollen.txt $zweiteHier, SPEC-279 Nr. 2 b) ${konfiguration.specZweiteRollen}"
        }
    }

    private fun modulgraph() {
        val graph = mutableMapOf<String, MutableSet<String>>()
        for (m in module) {
            val von = rollen.getValue(m.name)
            val datei = "${m.verzeichnis}/build.gradle.kts"
            graph.getOrPut(m.name) { mutableSetOf() }
            for (k in m.kanten.distinctBy { it.projekt to it.ziel }) {
                kantenGeprueft++
                if (k.projekt) {
                    graph.getValue(m.name) += k.ziel
                    val nach = rollen[k.ziel] ?: continue
                    if (!regeln.projektkanteErlaubt(von, nach)) {
                        befunde += Befund(regeln.regelDerKante(Endpunkt(von, null), Endpunkt(nach, null)), m.name,
                            datei, null, ":${k.ziel}", "gradle",
                            "Projektkante ${m.name} -> ${k.ziel} (${k.konfiguration}) steht nicht in den Matrizen")
                    }
                } else {
                    val gruppe = k.ziel.substringBefore(":")
                    val technik = konfiguration.technikFuerKoordinate(k.ziel)
                    val regel = when {
                        von.rolle == Rolle.DEKLARATION && gruppe != "org.jetbrains.kotlin" -> "SPEC-076.d"
                        von.rolle == Rolle.OHNE -> "SPEC-061"
                        technik != null -> regeln.regelDerTechnik(Endpunkt(von, null), technik)
                        else -> null
                    }
                    if (regel != null) {
                        befunde += Befund(regel, m.name, datei, null, k.ziel, "gradle",
                            "Fremdabhaengigkeit ${k.ziel} (${k.konfiguration})" + (technik?.let { ", Technik ${it.name}" } ?: ""))
                    }
                }
            }
        }
        for (zyklus in Regeln.zyklen(graph)) {
            val erster = zyklus.first()
            val verzeichnis = module.first { it.name == erster }.verzeichnis
            befunde += Befund("HEX-01", erster, "$verzeichnis/build.gradle.kts", null,
                "Zyklus: " + zyklus.joinToString(", "), "gradle", "Zyklus im Modulgraph (SPEC-076 a))")
        }
    }

    private fun quelltext() {
        for (m in module) {
            val rolle = rollen.getValue(m.name)
            for (datei in quellen(m)) {
                quelldateien++
                val relativ = datei.relativeTo(wurzel).invariantSeparatorsPath
                val zeilen = datei.readLines()
                val paket = zeilen.firstNotNullOfOrNull { PAKET.find(it)?.groupValues?.get(1) }
                if (paket != null) paketeJeModul.getOrPut(m.name) { mutableSetOf() } += paket
                val segment = paket?.let { p -> listOf("adapter.driving", "adapter.driven").firstOrNull { ".$it." in ".$p." } }
                if (segment != null && rolle.zweiteRolle != segment) {
                    befunde += Befund("HEX-01", m.name, relativ, zeilen.indexOfFirst { PAKET.containsMatchIn(it) } + 1,
                        paket, "quelltext", "Paket $segment in einem Modul ohne diese zweite Rolle (SPEC-279 Nr. 2 c))")
                }
                if (rolle.art == Art.PORT) continue
                zeilen.forEachIndexed { i, zeile ->
                    val name = SCHNITTSTELLE.find(zeile)?.groupValues?.get(1)
                    if (name != null && name in konfiguration.ports) {
                        befunde += Befund("HEX-05", m.name, relativ, i + 1, "Port $name", "quelltext",
                            "Driving oder Driven Port ausserhalb von blf-api und open-iam-api (SPEC-279 Nr. 2 e))")
                    }
                }
            }
        }
    }

    private fun aCheck() {
        val exit = aCheckExit.takeIf { it.isFile }?.readText()?.trim()
        val zeilen = aCheckAusgabe.takeIf { it.isFile }?.readLines()?.filter { it.isNotBlank() }
        if (exit == null || zeilen == null) {
            fehler += "a-check: kein Ergebnis unter ${aCheckExit.parentFile} (Werkzeug nicht gelaufen)"
            return
        }
        when {
            exit == "0" && zeilen.isEmpty() -> return
            exit == "1" && zeilen.isNotEmpty() -> Unit
            exit == "2" -> {
                fehler += "a-check: Konfigurations- oder Nutzungsfehler (Exit 2)"
                return
            }
            else -> {
                fehler += "a-check: Exit $exit mit ${zeilen.size} Befundzeile(n) ist kein gueltiges Ergebnis"
                return
            }
        }
        for (zeile in zeilen) {
            aCheckBefunde++
            val treffer = A_CHECK.matchEntire(zeile)
            if (treffer == null) {
                fehler += "a-check: Zeile ohne Form pfad:zeile: regel: meldung: $zeile"
                continue
            }
            val (pfad, nr, regel, meldung) = treffer.destructured
            val befund = zuordnen(pfad, nr.toInt(), regel, meldung)
            if (befund == null) fehler += "a-check: Befund ohne Zuordnung zu einer Regel-ID: $zeile"
            else befunde += befund
        }
    }

    /**
     * Ein a-check-Befund als Befund dieses Gates mit einer Regel-ID aus HEX-01 bis HEX-05 (ADR-0014); null heisst:
     * keine Zuordnung, ein Werkzeugfehler.
     */
    private fun zuordnen(pfad: String, nr: Int, regel: String, meldung: String): Befund? {
        if (regel !in A_CHECK_REGELN) return null
        val modul = module.filter { pfad.startsWith("${it.verzeichnis}/") }.maxByOrNull { it.verzeichnis.length }
            ?: return null
        val datei = File(wurzel, pfad)
        val zeilen = datei.takeIf { it.isFile }?.readLines() ?: return null
        val paket = zeilen.firstNotNullOfOrNull { PAKET.find(it)?.groupValues?.get(1) }
        val von = endpunkt(modul.name, paket) ?: return null
        val symbol = zeilen.getOrNull(nr - 1)?.let { IMPORT.find(it)?.groupValues?.get(1) } ?: return null
        val id = if (symbol.startsWith(BASISPAKET)) {
            val nach = aufloesen(symbol) ?: return null
            regeln.hexRegelDerKante(von, nach) ?: return null
        } else {
            val technik = konfiguration.technikFuerPaket(symbol) ?: return null
            regeln.hexRegelDerTechnik(von, technik) ?: return null
        }
        return Befund(id, modul.name, pfad, nr, symbol, "a-check", "$regel: $meldung")
    }

    /** Modul und Paketrolle eines Symbols aus dem Quelltext; null, wenn kein oder mehr als ein Modul das Paket fuehrt. */
    fun aufloesen(symbol: String): Endpunkt? {
        val ohneStern = symbol.removeSuffix(".*")
        val kandidaten = listOf(ohneStern.substringBeforeLast("."), ohneStern)
        for (paket in kandidaten) {
            val module = paketeJeModul.filterValues { paket in it }.keys
            if (module.size == 1) return endpunkt(module.single(), paket)
        }
        return null
    }

    companion object {
        val PAKET = Regex("""^\s*package\s+([\w.]+)""")
        val IMPORT = Regex("""^\s*import\s+(?:static\s+)?([\w.]+(?:\.\*)?)""")
        val SCHNITTSTELLE = Regex(
            """^\s*(?:(?:public|internal|private|protected|sealed|fun|expect|actual|abstract)\s+)*""" +
                """(?:interface|@interface)\s+([A-Z]\w*)""",
        )
        val A_CHECK = Regex("""^(.+?):(\d+): ([a-z-]+): (.*)$""")
        val A_CHECK_REGELN = setOf("core-impurity", "app-impurity", "port-impurity", "lateral-adapter", "tech-leak",
            "wrong-direction")
        val UEBERSPRUNGEN = setOf("build", "build-logic", "tools", "gradle", "docs", "spec", "harness", "node_modules")

        fun quellen(m: GradleModul, wurzel: File): Sequence<File> =
            listOf("src/main/kotlin", "src/main/java").map { File(File(wurzel, m.verzeichnis), it) }
                .filter { it.isDirectory }.asSequence()
                .flatMap { it.walkTopDown().filter { f -> f.isFile && (f.extension == "kt" || f.extension == "java") } }
                .sortedBy { it.path }
    }

    private fun quellen(m: GradleModul) = quellen(m, wurzel)
}
