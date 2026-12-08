package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.CounterMode
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.TimeUnit

internal data class Lauf(
    val profil: Messprofil,
    val paar: Int,
    val replikate: Int,
    val anzahl: Int,
    val db: String,
    val signal: File,
    val diagnose: String? = null,
) {
    val name get() = "${profil.name}-lauf$paar-r$replikate"
}

internal class Laufmessung(private val url: (String) -> String, private val ergebnisse: File) {
    fun fahren(lauf: Lauf): Int {
        val stand = DriverManager.getConnection(url(lauf.db)).use { Pruefung.stand(it, lauf.profil) }
        println("START ${lauf.name} rechte_revision=${stand.rechtsrevision} pakete=${stand.pakete}")
        val ablauf = ausfuehren(lauf, stand)
        val pruefung = DriverManager.getConnection(url(lauf.db)).use {
            Pruefung.pruefen(it, lauf.anzahl, lauf.profil, stand)
        }.let { ergebnis ->
            ergebnis.copy(befunde = ablauf.seedBefunde + ergebnis.befunde)
        }
        val daten = Laufdaten.lesen(lauf)
        if (pruefung.befunde.isEmpty()) daten.pruefen(lauf, stand, ablauf.meldungen)
        val ergebnis = daten.melden(lauf, stand, pruefung, ablauf.meldungen)
        ergebnis.schreiben(ergebnisse)
        Markenpruefung.auswerten(lauf, ablauf.zeit, daten, ergebnis)
        return if (pruefung.befunde.isEmpty()) 0 else 1
    }

    private data class Ablauf(val meldungen: List<Endmeldung>, val seedBefunde: List<String>, val zeit: Long?)

    private fun ausfuehren(lauf: Lauf, stand: Messstand): Ablauf {
        val start = System.nanoTime()
        var grund: String? = null
        var zeit: Long? = null
        val seedBefunde = mutableListOf<String>()
        try {
            warten(DATEIGRENZE, "Replikate nicht bereit") {
                fehlerMeldung(lauf)?.let { error(it) }
                alleDateien(lauf, "bereit")
            }
            DriverManager.getConnection(url(lauf.db)).use { v ->
                val seed = auftragsstand(v)
                if (seed != mapOf("PENDING" to lauf.anzahl)) {
                    seedBefunde += "seed_auftraege=$seed statt ${lauf.anzahl} PENDING"
                }
                seedBefunde += Pruefung.seed(v, lauf.profil, lauf.anzahl, stand)
                if (seedBefunde.isEmpty()) {
                    val freigabe = if (lauf.diagnose != null) System.nanoTime() else 0L
                    File(lauf.signal, "start").writeText("${Uhr.jetzt()}\n")
                    var status = seed
                    warten(LAUFGRENZE, "Zeitgrenze mit laufenden Aufträgen") {
                        fehlerMeldung(lauf)?.let { error(it) }
                        status = auftragsstand(v)
                        amEnde(status)
                    }
                    if (lauf.diagnose != null) zeit = System.nanoTime() - freigabe
                    println("AUFTRAGSENDE ${lauf.name} status=$status")
                }
            }
        } catch (fehler: Exception) {
            grund = fehler.message ?: fehler::class.java.simpleName
        } finally {
            println("BEOBACHTET ${lauf.name} sekunden=${format((System.nanoTime() - start) / 1e9, 3)}")
            File(lauf.signal, "stopp").writeText("${Uhr.jetzt()}\n")
        }
        return try {
            warten(DATEIGRENZE, "Endmeldungen fehlen") { alleDateien(lauf, "fertig") }
            Ablauf(abschluss(lauf, grund), seedBefunde, zeit)
        } catch (fehler: Exception) {
            println("ABBRUCH ${lauf.name} grund=${grund ?: fehler.message}")
            throw fehler
        }
    }

    private fun warten(grenze: Long, grund: String, fertig: () -> Boolean) {
        val ab = System.nanoTime()
        while (!fertig()) {
            check(System.nanoTime() - ab < grenze) { grund }
            Thread.sleep(100)
        }
    }

    private fun alleDateien(lauf: Lauf, prefix: String) =
        (1..lauf.replikate).all { File(lauf.signal, "$prefix-$it").isFile }

    private fun fehlerMeldung(lauf: Lauf): String? =
        (1..lauf.replikate).firstNotNullOfOrNull { nr ->
            val datei = File(lauf.signal, "fertig-$nr")
            if (!datei.isFile) null else "Replikat $nr vorzeitig beendet: ${Endmeldung.lesen(datei).fehler}"
        }

    private companion object {
        val DATEIGRENZE = TimeUnit.MINUTES.toNanos(2)
        val LAUFGRENZE = TimeUnit.MINUTES.toNanos(30)
    }
}

internal fun auftragsstand(v: Connection): Map<String, Int> =
    Pruefung.abfragen(v, "SELECT status, count(*) FROM blf_recalculation_job WHERE tenant_id = ? GROUP BY status",
        "t-messung") { it.getString(1) to it.getInt(2) }.toMap()

internal fun amEnde(status: Map<String, Int>): Boolean =
    status.keys.none { it in setOf("PENDING", "IN_PROGRESS") }

internal data class Endmeldung(val verarbeitet: Int, val fehler: String, val grundeinstellung: String) {
    companion object {
        fun lesen(datei: File): Endmeldung {
            val zeilen = datei.readLines()
            check(zeilen.size == 3 && zeilen.map { it.substringBefore("=") } ==
                listOf("verarbeitet", "fehler", "grundeinstellung")) { "Ungültige Endmeldung ${datei.name}" }
            val (anzahl, fehler, setup) = zeilen.map { it.substringAfter("=", "").ifBlank { error("Leere Endmeldung") } }
            return Endmeldung(anzahl.toInt().also { check(it >= 0) }, fehler, setup)
        }
    }
}

internal fun abschluss(lauf: Lauf, grund: String?): List<Endmeldung> {
    val meldungen = (1..lauf.replikate).map { Endmeldung.lesen(File(lauf.signal, "fertig-$it")) }
    val fehler = meldungen.mapIndexedNotNull { i, meldung ->
        meldung.fehler.takeIf { it != "-" }?.let { "Replikat ${i + 1}: $it" }
    }
    check(grund == null && fehler.isEmpty()) { listOfNotNull(grund).plus(fehler).joinToString(" | ") }
    return meldungen
}

internal class Laufdaten private constructor(private val replikate: List<List<Ausleihe>>, private val laden: List<Ladeprobe>) {
    private val alle = replikate.flatten()
    private val schreiben = alle.filter { it.art == Art.SCHREIBEN && it.festgeschrieben }
    private val verworfen = alle.count { it.art == Art.SCHREIBEN && !it.festgeschrieben }
    private val rechte = schreiben.map { it.commitEnde - it.rechteErhalten }
    private val rechteWarten = schreiben.map { it.rechteErhalten - it.rechteAngefragt }
    private val kette = schreiben.map { it.commitEnde - it.kopfErhalten }
    private val ketteWarten = schreiben.map { it.kopfErhalten - it.kopfAngefragt }
    private val innen = schreiben.map { it.commitEnde - it.erhalten }

    fun schreibCommits(nr: Int): Int = replikate[nr - 1].count { it.art == Art.SCHREIBEN && it.festgeschrieben }

    fun pruefen(lauf: Lauf, stand: Messstand, meldungen: List<Endmeldung>) {
        check(schreiben.size == lauf.anzahl) {
            "Schreib-Commit-Marker=${schreiben.size}, erwartet=${lauf.anzahl}"
        }
        check(schreiben.all { it.markerVollstaendig(lauf.profil.modus) }) {
            "Rechte- oder Kettenkopf-Marker fehlt, Sperrfolge oder Modus unvollständig"
        }
        check(meldungen.all { it.grundeinstellung != "-" } && meldungen.sumOf { it.verarbeitet } >= lauf.anzahl) {
            "Verarbeitete Aufträge laut Endmeldungen: ${meldungen.map { it.verarbeitet }}"
        }
        val regel = stand.pakete.single { it.paket == lauf.profil.regel }
        check(laden.size >= lauf.anzahl && laden.all { it.paket == regel.paket && it.version == regel.version && it.status == "LOADED" }) {
            "Die produktive Regelpaket-Ladeprüfung meldet ${laden.size} Intervalle"
        }
    }

    fun melden(lauf: Lauf, stand: Messstand, p: Pruefergebnis, meldungen: List<Endmeldung>): Laufergebnis {
        val start = alle.minOfOrNull { it.angefordert } ?: 0L
        val dauer = schreiben.maxOfOrNull { it.commitEnde }?.minus(start) ?: 0L
        val aussen = if (schreiben.isEmpty()) 0.0 else (replikate.sumOf(::fenster) - innen.sum()) / schreiben.size.toDouble()
        val innenMittel = innen.average().takeIf(Double::isFinite) ?: 0.0
        val rate = if (dauer > 0) format(schreiben.size * 1e9 / dauer, 2) else "-"
        val schreibVerteilung = replikate.map { tx -> tx.count { it.art == Art.SCHREIBEN && it.festgeschrieben } }
        println("LAUF ${lauf.name} replikate=${lauf.replikate} auftraege=${lauf.anzahl} " +
            "start_ns=$start dauer_ns=$dauer je_s=$rate")
        println("  GRUNDEINSTELLUNG ${meldungen.joinToString(" | ") { it.grundeinstellung }}")
        println("  AUFTEILUNG abgeschlossene_commits=$schreibVerteilung verarbeitet=${meldungen.map { it.verarbeitet }} " +
            "schreib_rollback=$verworfen alle_rollback=${alle.count { it.rollbackEnde != 0L && !it.festgeschrieben }}")
        println("  COMMIT_ZEITEN_NS rechte_halten_summe=${rechte.sum()} rechte_warten_summe=${rechteWarten.sum()} " +
            "kette_halten_summe=${kette.sum()} kette_warten_summe=${ketteWarten.sum()} " +
            "schreib_tx_summe=${innen.sum()} schreib_tx_mittel=${format(innenMittel, 2)} " +
            "schreib_tx_p50=${median(innen)} ausserhalb_mittel=${format(aussen, 2)}")
        rollbackZeiten()
        println("  LADEPRUEFUNG regel=${lauf.profil.regel} anzahl=${laden.size} " +
            "summe_ns=${laden.sumOf { it.dauer }} p50_ns=${median(laden.map { it.dauer })}")
        val delta = p.rechteRevision - stand.rechtsrevision
        val urteil = if (p.befunde.isEmpty()) "PASS" else "FAIL"
        println("  PRUEFUNG status=$urteil restbestand=${p.restbestand} mehrfach_uebernommen=${p.mehrfachUebernommen} " +
            "digest=${p.ergebnisDigest} kettenglieder=${p.kettenglieder} revision_nach=${p.rechteRevision} " +
            "rechte_delta=$delta befunde=${p.befunde}")
        return Laufergebnis(lauf.profil, lauf.paar, lauf.replikate, lauf.anzahl, dauer, p.ergebnisDigest, urteil,
            if (lauf.profil == Messprofil.B) rechte.sum() else 0L, kette.sum(), innenMittel, aussen,
            median(innen), median(laden.map { it.dauer }), p.restbestand, p.mehrfachUebernommen)
    }

    private fun rollbackZeiten() {
        val rollbacks = alle.filter { !it.festgeschrieben && it.rollbackEnde != 0L }
        val rechte = rollbacks.filter { it.rechteErhalten > 0 }.groupBy { it.rechteModus }
        val shared = rechte[CounterMode.SHARED].orEmpty()
        val exklusiv = rechte[CounterMode.ADVANCE].orEmpty() + rechte[CounterMode.EXCLUSIVE].orEmpty()
        val kette = rollbacks.mapNotNull { tx -> tx.kopfErhalten.takeIf { it > 0 }?.let { tx.rollbackEnde - it } }
        println("  ROLLBACK_ZEITEN_NS rechte_shared_erworben=${shared.size} " +
            "rechte_shared_halten_summe=${shared.sumOf { it.rollbackEnde - it.rechteErhalten }} " +
            "rechte_exklusiv_erworben=${exklusiv.size} " +
            "rechte_exklusiv_halten_summe=${exklusiv.sumOf { it.rollbackEnde - it.rechteErhalten }} " +
            "kette_erworben=${kette.size} kette_halten_summe=${kette.sum()}")
    }

    private fun fenster(liste: List<Ausleihe>): Long {
        val zuletzt = liste.filter { it.art == Art.SCHREIBEN && it.festgeschrieben }.maxOfOrNull { it.commitEnde } ?: return 0
        return zuletzt - liste.minOf { it.angefordert }
    }

    companion object {
        fun lesen(lauf: Lauf): Laufdaten {
            val nummern = 1..lauf.replikate
            val replikate = nummern.map { nr -> zeilen(lauf, "ausleihen", nr, Ausleihe.KOPF).map { ausleihe(it, nr) } }
            val katalog = nummern.flatMap { nr -> zeilen(lauf, "katalog", nr, Katalogmessung.KOPF).map { ladeprobe(it, nr) } }
            return Laufdaten(replikate, katalog)
        }

        private fun zeilen(lauf: Lauf, name: String, nr: Int, kopf: String): List<List<String>> {
            val zeilen = File(lauf.signal, "$name-$nr.csv").readLines()
            check(zeilen.firstOrNull() == kopf) { "Ungültiger CSV-Kopf $name-$nr" }
            return zeilen.drop(1).map { it.split(",").also { werte -> check(werte.size == kopf.count { c -> c == ',' } + 1) } }
        }

        private fun ausleihe(t: List<String>, nr: Int): Ausleihe {
            check(t[0].toInt() == nr)
            return Ausleihe(t[2].toLong()).apply {
                val art = Art.valueOf(t[1])
                uebernahme = art == Art.UEBERNAHME
                schreibtOutbox = art == Art.SCHREIBEN
                erhalten = t[3].toLong()
                kopfAngefragt = t[4].toLong()
                kopfErhalten = t[5].toLong()
                commitBeginn = t[6].toLong()
                commitEnde = t[7].toLong()
                geschlossen = t[8].toLong()
                festgeschrieben = t[9] == "1"
                rechteModus = t[10].takeIf(String::isNotEmpty)?.let(CounterMode::valueOf)
                rechteAngefragt = t[11].toLong()
                rechteErhalten = t[12].toLong()
                rollbackBeginn = t[13].toLong()
                rollbackEnde = t[14].toLong()
            }
        }

        private fun ladeprobe(t: List<String>, nr: Int): Ladeprobe {
            check(t[0].toInt() == nr)
            val dauer = t[4].toLong() - t[3].toLong()
            check(dauer > 0)
            return Ladeprobe(t[1], t[2], dauer, t[5])
        }
    }
}

private data class Ladeprobe(val paket: String, val version: String, val dauer: Long, val status: String)

internal fun Ausleihe.markerVollstaendig(modus: CounterMode): Boolean =
    rechteModus == modus && angefordert > 0 && angefordert <= erhalten && erhalten <= rechteAngefragt &&
        rechteAngefragt <= rechteErhalten && rechteErhalten <= kopfAngefragt && kopfAngefragt <= kopfErhalten &&
        kopfErhalten <= commitBeginn && commitBeginn <= commitEnde && commitEnde <= geschlossen
