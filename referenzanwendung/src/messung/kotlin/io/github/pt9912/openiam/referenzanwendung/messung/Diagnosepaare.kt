package io.github.pt9912.openiam.referenzanwendung.messung

import java.io.File

internal object Diagnosepaare {
    fun auswerten(signal: File, ergebnisse: List<Laufergebnis>): Int {
        val profilA = ergebnisse.filter { it.profil == Messprofil.A }
        check(ergebnisse.size == 7 && profilA.size == 6 && profilA.map { it.digest }.distinct().size == 1)
        check(ergebnisse.all { it.auftraege == ergebnisse.first().auftraege && it.replikate == 2 &&
            it.urteil == "PASS" && it.rest == 0 && it.erneutUebernommen == 0 })
        val differenzen = (1..3).map { paar ->
            check(profilA.count { it.paar == paar } == 2)
            val aus = zeit(signal, "A-lauf$paar-r2-aus", "aus")
            val an = zeit(signal, "A-lauf$paar-r2-an", "an")
            val delta = an - aus
            println("DIAGNOSEPAAR paar=$paar aus_ns=$aus an_ns=$an delta_ns=$delta delta_prozent=${format(100.0 * delta / aus, 3)}")
            delta
        }
        println("DIAGNOSESTREUUNG A median_ns=${differenzen.sorted()[1]} min_ns=${differenzen.min()} max_ns=${differenzen.max()}")
        println("DIAGNOSEPROBE B marken_ns=${zeit(signal, "B-lauf1-r2-an", "an")}")
        return 0
    }

    private fun zeit(signal: File, lauf: String, modus: String): Long {
        val zeilen = File(signal, "$lauf/zeit.tsv").readLines()
        check(zeilen.size == 2 && zeilen[0] == "lauf\tmodus\tkoordinator_ns")
        val felder = zeilen[1].split('\t')
        check(felder.size == 3 && felder[0] == lauf && felder[1] == modus)
        return felder[2].toLong().also { check(it > 0) }
    }
}
