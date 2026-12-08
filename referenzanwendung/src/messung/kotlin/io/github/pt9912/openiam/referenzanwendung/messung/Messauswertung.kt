package io.github.pt9912.openiam.referenzanwendung.messung

import java.io.File
import java.util.Locale

internal data class Laufergebnis(
    val profil: Messprofil,
    val paar: Int,
    val replikate: Int,
    val auftraege: Int,
    val dauer: Long,
    val digest: String,
    val urteil: String,
    val rechteSeriell: Long,
    val ketteSeriell: Long,
    val innenMittel: Double,
    val aussenMittel: Double,
    val innenP50: Double,
    val ladeP50: Double,
    val rest: Int,
    val erneutUebernommen: Int,
) {
    fun schreiben(datei: File) {
        if (!datei.exists()) datei.writeText(KOPF + "\n")
        datei.appendText(listOf(profil, paar, replikate, auftraege, dauer, digest, urteil, rechteSeriell, ketteSeriell,
            innenMittel, aussenMittel, innenP50, ladeP50, rest, erneutUebernommen).joinToString("\t") + "\n")
    }

    companion object {
        const val KOPF = "profil\tpaar\treplikate\tauftraege\tdauer_ns\tdigest\turteil\trechte_seriell_ns\tkette_seriell_ns" +
            "\tinnen_mittel_ns\taussen_mittel_ns\tinnen_p50_ns\tlade_p50_ns\trestbestand\tmehrfach_uebernommen"

        fun lesen(datei: File): List<Laufergebnis> {
            val zeilen = datei.readLines()
            check(zeilen.firstOrNull() == KOPF) { "Ergebnistabelle ohne gültigen Kopf" }
            return zeilen.drop(1).map { zeile ->
                val t = zeile.split("\t")
                check(t.size == 15) { "Unvollständige Ergebniszeile" }
                Laufergebnis(Messprofil.valueOf(t[0]), t[1].toInt(), t[2].toInt(), t[3].toInt(), t[4].toLong(),
                    t[5], t[6], t[7].toLong(), t[8].toLong(), t[9].toDouble(), t[10].toDouble(),
                    t[11].toDouble(), t[12].toDouble(), t[13].toInt(), t[14].toInt())
            }
        }
    }
}

internal object Messauswertung {
    const val SCALING_MIN_SPEEDUP = 1.6

    fun auswerten(
        zeilen: List<Laufergebnis>, auftraege: Int, paare: Int, ausgabe: (String) -> Unit = ::println,
    ): Int {
        val raster = Messprofil.entries.flatMap { p -> (1..paare).flatMap { n -> (1..2).map { Triple(p, n, it) } } }
        check(zeilen.size == raster.size && zeilen.map { Triple(it.profil, it.paar, it.replikate) }.toSet() == raster.toSet()) {
            "Messraster unvollständig oder doppelt"
        }
        check(zeilen.all {
            it.auftraege == auftraege && (it.dauer > 0 || it.dauer == 0L && it.urteil == "FAIL") &&
                it.urteil in setOf("PASS", "FAIL") &&
                it.digest.matches(Regex("[0-9a-f]{64}")) && it.innenMittel.isFinite() && it.aussenMittel.isFinite() &&
                it.innenP50.isFinite() && it.ladeP50.isFinite()
        }) { "Ungültige Laufdaten" }
        val erfolgreich = Messprofil.entries.map { p ->
            profil(p, zeilen.filter { it.profil == p }.sortedBy { it.paar }, paare, ausgabe)
        }
        return if (erfolgreich.all { it }) 0 else 1
    }

    private fun profil(p: Messprofil, zeilen: List<Laufergebnis>, paare: Int, ausgabe: (String) -> Unit): Boolean {
        val eins = zeilen.filter { it.replikate == 1 }
        val zwei = zeilen.filter { it.replikate == 2 }
        val digests = zeilen.map { it.digest }.distinct()
        ausgabe("AUSWERTUNG profil=$p paare=$paare ergebnisgleich=${digests.size == 1} digest=${digests.joinToString(",")} " +
            "restbestand=${zeilen.sumOf { it.rest }} mehrfach_uebernommen=${zeilen.sumOf { it.erneutUebernommen }}")
        if (zeilen.any { it.urteil != "PASS" }) {
            ausgabe("  BEFUND unvollständiges fachliches Ergebnis, Durchsatz und Vergleich sind nicht auswertbar")
            return false
        }
        val m1 = berechnen(eins, ausgabe)
        val m2 = berechnen(zwei, ausgabe)
        val quote = m1 / m2
        if (p == Messprofil.A) {
            val einzeln = eins.zip(zwei).map { (a, b) -> a.dauer.toDouble() / b.dauer }
            ausgabe("  QUOTE median_dauer_1/median_dauer_2=${format(quote, 3)} ziel=$SCALING_MIN_SPEEDUP " +
                "erreicht=${quote >= SCALING_MIN_SPEEDUP} paare=${einzeln.joinToString(",") { format(it, 3) }}")
        }
        return digests.size == 1 &&
            (p == Messprofil.B || quote >= SCALING_MIN_SPEEDUP)
    }

    private fun berechnen(gruppe: List<Laufergebnis>, ausgabe: (String) -> Unit): Double {
        val dauer = median(gruppe.map { it.dauer })
        val throughput = median(gruppe.map { it.auftraege * 1e9 / it.dauer })
        val rechte = median(gruppe.map { it.rechteSeriell.toDouble() / it.dauer })
        val kette = median(gruppe.map { it.ketteSeriell.toDouble() / it.dauer })
        val innen = median(gruppe.map { it.innenMittel })
        val aussen = median(gruppe.map { it.aussenMittel })
        val innenP50 = median(gruppe.map { it.innenP50 })
        val laden = median(gruppe.map { it.ladeP50 })
        ausgabe("  MEDIAN replikate=${gruppe.first().replikate} dauer_s=${format(dauer / 1e9, 3)} " +
            "je_s=${format(throughput, 2)} anteil_rechte_seriell=${format(rechte, 4)} " +
            "anteil_kette_seriell=${format(kette, 4)}")
        ausgabe("  JE_AUFTRAG median_der_laufmittel_innen_ms=${format(innen / 1e6, 3)} " +
            "median_der_laufmittel_aussen_ms=${format(aussen / 1e6, 3)} median_der_lauf_p50_innen_ms=${format(innenP50 / 1e6, 3)} " +
            "ladepruefung_median_der_lauf_p50_ms=${format(laden / 1e6, 3)}")
        return dauer
    }
}

internal fun format(wert: Double, stellen: Int): String = String.format(Locale.ROOT, "%.${stellen}f", wert)

internal fun median(werte: List<Number>): Double {
    if (werte.isEmpty()) return 0.0
    val sortiert = werte.map { it.toDouble() }.sorted()
    val mitte = sortiert.size / 2
    return if (sortiert.size % 2 == 1) sortiert[mitte] else (sortiert[mitte - 1] + sortiert[mitte]) / 2
}
