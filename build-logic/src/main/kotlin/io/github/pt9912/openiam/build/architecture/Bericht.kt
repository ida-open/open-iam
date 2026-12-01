package io.github.pt9912.openiam.build.architecture

import java.io.File
import java.time.LocalDate

/**
 * Ausnahmen nach SPEC-080 und der Bericht nach SPEC-081: JSON und JUnit XML mit Regel-ID, Modul, Datei, verletzter
 * Abhaengigkeit, Ergebnis und Ausnahme-ID. Exit nach SPEC-121 Nr. 4: 2 bei einem Fehler des Pruefaufbaus oder des
 * Werkzeugs, 1 bei einem Befund ohne gueltige Ausnahme, sonst 0.
 */
object Bericht {
    /** Deckt jede gueltige Ausnahme ihre Befunde; jede abgelaufene wird selbst ein Befund. */
    fun ausnahmenAnwenden(befunde: List<Befund>, ausnahmen: List<Ausnahme>, heute: LocalDate): List<Befund> {
        fun deckt(a: Ausnahme, b: Befund) =
            a.ruleId == b.ruleId && a.modul == b.modul && (a.pfad == null || b.datei.startsWith(a.pfad))
        val ergebnis = befunde.map { b ->
            val a = ausnahmen.firstOrNull { deckt(it, b) } ?: return@map b
            if (!heute.isAfter(a.ablauf)) b.copy(exceptionId = a.exceptionId, gedeckt = true)
            else b.copy(exceptionId = a.exceptionId, meldung = b.meldung + " (Ausnahme ${a.exceptionId} abgelaufen)")
        }
        val abgelaufen = ausnahmen.filter { heute.isAfter(it.ablauf) }.map {
            Befund("SPEC-080", it.modul, "tools/repo/architecture/ausnahmen.txt", it.zeile, it.ruleId, "ausnahme",
                "Ausnahme ${it.exceptionId} ist am ${it.ablauf} abgelaufen", exceptionId = it.exceptionId)
        }
        return (ergebnis + abgelaufen).sortedWith(compareBy({ it.ruleId }, { it.modul }, { it.datei }, { it.zeile ?: 0 },
            { it.abhaengigkeit }))
    }

    fun exitCode(fehler: List<String>, befunde: List<Befund>) = when {
        fehler.isNotEmpty() -> 2
        befunde.any { !it.gedeckt } -> 1
        else -> 0
    }

    fun schreiben(
        ziel: File,
        fehler: List<String>,
        befunde: List<Befund>,
        pruefmenge: Map<String, Any>,
    ): Int {
        val exit = exitCode(fehler, befunde)
        val status = when (exit) {
            0 -> "PASS"
            1 -> "FAIL"
            else -> "ERROR"
        }
        ziel.mkdirs()
        File(ziel, "architecture-check.json").writeText(json(status, exit, fehler, befunde, pruefmenge))
        File(ziel, "architecture-check.xml").writeText(junit(fehler, befunde))
        File(ziel, "exit-code").writeText("$exit\n")
        return exit
    }

    /** Eine Zeile je Ergebnis fuer die Konsole; die Fixtures pruefen gegen diese Form. */
    fun zeilen(fehler: List<String>, befunde: List<Befund>): List<String> =
        fehler.map { "ERROR $it" } + befunde.map { b ->
            val ort = b.datei + (b.zeile?.let { ":$it" } ?: "")
            val ergebnis = if (b.gedeckt) "PASS" else "FAIL"
            "$ergebnis ${b.ruleId} ${b.modul} $ort ${b.abhaengigkeit}" + (b.exceptionId?.let { " exceptionId=$it" } ?: "")
        }

    private fun json(status: String, exit: Int, fehler: List<String>, befunde: List<Befund>, menge: Map<String, Any>) =
        buildString {
            append("{\n  \"gate\": \"architecture-check\",\n")
            append("  \"status\": ${s(status)},\n  \"exitCode\": $exit,\n")
            append("  \"scope\": {")
            append(menge.entries.joinToString(", ") { (k, v) -> "${s(k)}: ${if (v is Number) v else s(v.toString())}" })
            append("},\n  \"errors\": [")
            append(fehler.joinToString(",") { "\n    ${s(it)}" })
            append(if (fehler.isEmpty()) "],\n" else "\n  ],\n")
            append("  \"results\": [")
            append(befunde.joinToString(",") { b ->
                "\n    {\"ruleId\": ${s(b.ruleId)}, \"component\": ${s(b.modul)}, \"file\": ${s(b.datei)}, " +
                    "\"line\": ${b.zeile ?: "null"}, \"dependency\": ${s(b.abhaengigkeit)}, " +
                    "\"result\": ${s(if (b.gedeckt) "PASS" else "FAIL")}, " +
                    "\"exceptionId\": ${b.exceptionId?.let(::s) ?: "null"}, \"source\": ${s(b.quelle)}, " +
                    "\"message\": ${s(b.meldung)}}"
            })
            append(if (befunde.isEmpty()) "]\n}\n" else "\n  ]\n}\n")
        }

    private fun junit(fehler: List<String>, befunde: List<Befund>): String {
        val faelle = mutableListOf<String>()
        fehler.forEachIndexed { i, f ->
            faelle += "  <testcase classname=\"architecture-check.Pruefaufbau\" name=\"Fehler ${i + 1}\">" +
                "<error message=\"${x(f)}\"/></testcase>"
        }
        for (regel in REGELN) {
            val eigene = befunde.filter { it.ruleId == regel }
            if (eigene.isEmpty() && fehler.isEmpty()) {
                faelle += "  <testcase classname=\"architecture-check.$regel\" name=\"$regel ohne Befund\"/>"
            }
            for (b in eigene) {
                val name = x("${b.modul} ${b.datei}${b.zeile?.let { ":$it" } ?: ""} ${b.abhaengigkeit}")
                val inhalt = if (b.gedeckt) "<system-out>exceptionId=${x(b.exceptionId!!)}</system-out>" else
                    "<failure message=\"${x(b.meldung)}\">${x("exceptionId=${b.exceptionId ?: "-"} " +
                        "source=${b.quelle}")}</failure>"
                faelle += "  <testcase classname=\"architecture-check.$regel\" name=\"$name\">$inhalt</testcase>"
            }
        }
        val failures = befunde.count { !it.gedeckt }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<testsuite name=\"architecture-check\" tests=\"${faelle.size}\" failures=\"$failures\" " +
            "errors=\"${fehler.size}\">\n" + faelle.joinToString("\n") + "\n</testsuite>\n"
    }

    private fun s(text: String) = buildString {
        append('"')
        for (c in text) when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '\n' -> append("\\n")
            c < ' ' -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
        append('"')
    }

    private fun x(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;")
}
