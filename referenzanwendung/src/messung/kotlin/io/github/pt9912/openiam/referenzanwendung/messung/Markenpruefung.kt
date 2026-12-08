package io.github.pt9912.openiam.referenzanwendung.messung

import java.io.File

internal object Markenpruefung {
    fun auswerten(lauf: Lauf, ns: Long?, daten: Laufdaten, ergebnis: Laufergebnis) {
        val modus = lauf.diagnose ?: return
        val laufkennung = lauf.signal.name
        File(lauf.signal, "zeit.tsv").writeText("lauf\tmodus\tkoordinator_ns\n$laufkennung\t$modus\t${ns ?: "-"}\n")
        if (ergebnis.urteil != "PASS") return
        check(ns != null && ns > 0) { "Ungültiges monotones Koordinatorfenster" }
        for (nr in 1..lauf.replikate) {
            if (modus == "aus") {
                check(!File(lauf.signal, "marker-$nr.jfr").exists() && !File(lauf.signal, "marker-$nr.manifest").exists()) {
                    "Aufnahme im Aus-Pfad"
                }
                continue
            }
            val marken = Markendaten.lesen(lauf.signal.toPath(), laufkennung, nr)
            val fenster = Markenhierarchie.bilden(marken)
            pflichtmarken(fenster, lauf.profil, daten.schreibCommits(nr))
            exportieren(lauf.signal, laufkennung, nr, fenster)
        }
    }

    private fun pflichtmarken(fenster: List<Markenfenster>, profil: Messprofil, schreibCommits: Int) {
        val marken = fenster.map { it.marke }
        val jobs = marken.count { it.operation == "JOB" && it.status == "COMPLETED" }
        check(jobs == schreibCommits) { "Abgeschlossene Aufträge und Schreib-Commits weichen ab" }
        val geschrieben = fenster.filter { es -> es.marke.operation == "TX" &&
            es.direkt.any { it.operation == "OUTBOX_INSERT" } && es.marke.status == "OK" }
        check(geschrieben.size == schreibCommits) { "Schreibtransaktionen ohne Outbox-Marke" }
        for (tx in geschrieben) schreibevidenz(tx, profil)
        if (schreibCommits == 0) return
        val pflicht = setOf("QUEUE_CLAIM", "JOB_ATTEMPT", "RULE_LOAD", "RULE_EVALUATE", "POOL_WAIT", "POOL_VALIDATE")
        val vorhanden = marken.filter { it.status in setOf("OK", "COMPLETED") }.map { it.operation }.toSet()
        check(vorhanden.containsAll(pflicht)) { "Pflichtmarken fehlen: ${pflicht - vorhanden}" }
        if (profil == Messprofil.A) check(marken.none { it.operation == "RIGHTS_WRITE" }) { "ADVANCE in Profil A" }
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
