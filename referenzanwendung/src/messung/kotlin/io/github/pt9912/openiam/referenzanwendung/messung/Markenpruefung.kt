package io.github.pt9912.openiam.referenzanwendung.messung

import java.io.File

internal object Markenpruefung {
    fun auswerten(lauf: Lauf, ns: Long?, daten: Laufdaten, ergebnis: Laufergebnis) {
        val modus = lauf.diagnose ?: return
        val laufkennung = lauf.signal.name
        File(lauf.signal, "zeit.tsv").writeText("lauf\tmodus\tkoordinator_ns\n$laufkennung\t$modus\t${ns ?: "-"}\n")
        if (ergebnis.urteil != "PASS") return
        check(ns != null && ns > 0) { "Ungültiges monotones Koordinatorfenster" }
        val aufnahme = lauf.signal.resolve("aufnahme")
        if (modus == "aus") {
            check(!aufnahme.exists()) { "Aufnahme im Aus-Pfad" }
            return
        }
        for (nr in 1..lauf.replikate) {
            val marken = Markendaten.lesen(aufnahme.toPath(), laufkennung, nr)
            val fenster = Markenhierarchie.bilden(marken)
            pflichtmarken(fenster, lauf.profil, daten.schreibCommits(nr))
            exportieren(aufnahme, laufkennung, nr, fenster)
        }
    }

    fun pflichtmarken(fenster: List<Markenfenster>, profil: Messprofil, schreibCommits: Int) {
        val marken = fenster.map { it.marke }
        val jobs = marken.count { it.operation == "JOB" && it.status == "COMPLETED" }
        check(jobs == schreibCommits) { "Abgeschlossene Aufträge und Schreib-Commits weichen ab" }
        val geschrieben = fenster.filter { es -> es.marke.operation == "TX" &&
            es.direkt.any { it.operation == "OUTBOX_INSERT" } && es.marke.status == "OK" }
        check(geschrieben.size == schreibCommits) { "Schreibtransaktionen ohne Outbox-Marke" }
        val proVersuch = fenster.filter { it.marke.operation == "TX" }.groupBy { it.eltern }
        for (tx in geschrieben) {
            schreibevidenz(tx, profil)
            vorbereitung(tx, proVersuch[tx.eltern].orEmpty())
        }
        check(marken.filter { it.operation == "QUEUE_CLAIM" && it.status == "OK" }.sumOf { it.anzahl } >= jobs) {
            "Abgeschlossene Aufträge ohne markierte Übernahme"
        }
        if (profil == Messprofil.A) check(marken.none { it.operation == "RIGHTS_WRITE" }) { "ADVANCE in Profil A" }
    }

    private fun vorbereitung(schreiben: Markenfenster, versuch: List<Markenfenster>) {
        check(schreiben.eltern?.status == "COMPLETED") { "Schreibtransaktion ohne abgeschlossenen Versuch" }
        val lesen = versuch.singleOrNull { it.marke.status == "OK" && it.marke.ende <= schreiben.marke.start }
            ?: error("Vorbereitungstransaktion fehlt")
        val erfolge = lesen.direkt.filter { it.status == "OK" }
        val typen = erfolge.map { it.operation }.toSet()
        check(typen.containsAll(setOf("RULE_EVALUATE", "POOL_WAIT", "JDBC_COMMIT")) &&
            ("POOL_VALIDATE" in typen || "POOL_OPEN" in typen) &&
            erfolge.any { it.operation == "RULE_LOAD" && it.detail == "REFERENCE" }) {
            "Unvollständige Marke in der Vorbereitungstransaktion"
        }
    }

    private fun schreibevidenz(tx: Markenfenster, profil: Messprofil) {
        check(tx.eltern?.operation == "JOB_ATTEMPT") { "Schreibtransaktion ohne Auftragsversuch" }
        val erfolge = tx.direkt.filter { it.status == "OK" }
        val pflicht = setOf("AUDIT_HEAD_LOCK", "AUDIT_INSERT", "AUDIT_HEAD_UPDATE", "OUTBOX_INSERT", "JDBC_COMMIT")
        check(erfolge.map { it.operation }.toSet().containsAll(pflicht)) { "Unvollständige Marke in Schreibtransaktion" }
        check(erfolge.any { it.operation == "RIGHTS_LOCK" && it.detail == profil.modus.name }) { "Falsche Rechte-Sperre" }
        val erwarteteSchreibmarken = if (profil == Messprofil.B) 1 else 0
        check(erfolge.count { it.operation == "RIGHTS_WRITE" } == erwarteteSchreibmarken) { "Falscher Zählerfortschritt" }
    }

    private fun exportieren(verzeichnis: File, lauf: String, nr: Int, fenster: List<Markenfenster>) {
        File(verzeichnis, "marker-$nr.tsv").bufferedWriter().use { out ->
            out.appendLine("lauf\treplikat\tquelle\tfolge\toperation\tdetail\tfaden\tstart_ns\tdauer_ns\tstatus\tanzahl" +
                "\teltern_quelle\teltern_folge\trest_ns")
            for (eintrag in fenster) {
                val m = eintrag.marke
                val rest = if (m.operation in setOf("TX", "JOB", "QUEUE_CLAIM", "JOB_ATTEMPT")) eintrag.rest() else "-"
                val eltern = eintrag.eltern
                out.appendLine(listOf(lauf, nr, m.quelle, m.folge, m.operation, m.detail, m.faden, m.start, m.dauer,
                    m.status, m.anzahl, eltern?.quelle ?: "-", eltern?.folge ?: "-", rest).joinToString("\t"))
            }
        }
    }
}
