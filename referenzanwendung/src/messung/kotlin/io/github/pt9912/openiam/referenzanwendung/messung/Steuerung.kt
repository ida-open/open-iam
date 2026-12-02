package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.Freigabe
import java.io.File
import java.sql.DriverManager
import java.time.Instant
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Steuerung der Skalierungsmessung (SPEC-203 Nr. 2), ein Aufruf je Schritt; Aufrufer ist
 * `tools/repo/skalierungsmessung.sh`. Die Datenbank erreicht sie unter `MESSUNG_JDBC_BASIS` (ohne Datenbanknamen),
 * Ergebnisse je Lauf legt sie in `MESSUNG_ERGEBNISSE` ab.
 *
 * - `umgebung`: Version und Einstellungen der Datenbank.
 * - `laden <db> <anzahl>`: legt die Datenbank an und den Bestand allein über die Ports der `Basiskomposition`
 *   (Regelpaket über `RuleCatalogPort` mit dem Nachweis einer neuen `Freigabe`, deren öffentliche Schlüssel sie für die
 *   Replikate in [Freigeber] ablegt; Identitäten über `ObjectCommandPort`; den Mandanten, für den kein Driving Port
 *   besteht, über `TenantRegistry` wie der Durchstich). Danach zählt sie die offenen Aufträge und die Kettenglieder;
 *   die Kette prüft erst [Pruefung] nach jedem Lauf.
 * - `vorbereiten <quelle> <db>`: legt `<db>` als Kopie von `<quelle>` neu an.
 * - `messen <db> <lauf> <variante> <replikate> <anzahl> <signal>`: startet die bereiten Replikate, wartet auf den
 *   Abschluss aller Aufträge, hält sie an, wertet ihre Ausleihen aus und prüft den Stand ([Pruefung]).
 * - `gegenprobe <db> <anzahl>`: verfälscht den Stand je Fall in einer Transaktion, die zurückrollt; jeder Fall muss
 *   den Befund ergeben, der zu ihm gehört, der unveränderte Stand keinen. Exit 1 sonst.
 * - `auswerten`: Mediane je Konfiguration und Quote gegen `SCALING_MIN_SPEEDUP` (SPEC-190).
 *
 * Exit 1: ein Lauf mit Befund oder eine Gegenprobe ohne Befund; Exit 2: ein Schritt ist nicht ausführbar.
 */
object Steuerung {
    /** `SCALING_MIN_SPEEDUP` (SPEC-190). */
    const val SCALING_MIN_SPEEDUP = 1.6

    private const val LADE_FAEDEN = 4
    private val ABBRUCH_NACH = TimeUnit.MINUTES.toNanos(30)

    private val basis = System.getenv("MESSUNG_JDBC_BASIS")?.takeIf { it.isNotBlank() } ?: "jdbc:postgresql://postgres:5432"
    private val ergebnisse = File(System.getenv("MESSUNG_ERGEBNISSE")?.takeIf { it.isNotBlank() } ?: "/arbeit/ergebnisse.tsv")

    fun url(db: String) = "$basis/$db?user=postgres"

    @JvmStatic
    fun main(args: Array<String>) {
        Locale.setDefault(Locale.ROOT)
        val code = try {
            when (args.firstOrNull()) {
                "umgebung" -> umgebung()
                "laden" -> laden(args[1], args[2].toInt())
                "vorbereiten" -> vorbereiten(args[1], args[2])
                "messen" -> messen(args[1], args[2], args[3], args[4].toInt(), args[5].toInt(), File(args[6]))
                "gegenprobe" -> gegenprobe(args[1], args[2].toInt())
                "auswerten" -> auswerten()
                else -> {
                    System.err.println("Aufruf: umgebung | laden | vorbereiten | messen | gegenprobe | auswerten")
                    2
                }
            }
        } catch (fehler: Exception) {
            System.err.println("steuerung: ${fehler::class.java.simpleName}: ${fehler.message}")
            2
        }
        exitProcess(code)
    }

    private fun umgebung(): Int {
        DriverManager.getConnection(url("postgres")).use { v ->
            println("DATENBANK ${Pruefung.abfragen(v, "SELECT version()") { it.getString(1) }.single()}")
            val namen = listOf(
                "fsync", "synchronous_commit", "full_page_writes", "wal_sync_method", "shared_buffers", "max_wal_size",
                "default_transaction_isolation", "max_connections",
            )
            namen.forEach { name -> println("EINSTELLUNG $name=${Pruefung.abfragen(v, "SHOW $name") { it.getString(1) }.single()}") }
        }
        println("JVM ${System.getProperty("java.vm.name")} ${System.getProperty("java.runtime.version")}, " +
            "Prozessoren=${Runtime.getRuntime().availableProcessors()}, maxHeap=${Runtime.getRuntime().maxMemory() / 1_048_576} MiB")
        return 0
    }

    private fun laden(db: String, anzahl: Int): Int {
        DriverManager.getConnection(url("postgres")).use { v ->
            v.createStatement().use {
                it.execute("DROP DATABASE IF EXISTS $db WITH (FORCE)")
                it.execute("CREATE DATABASE $db")
            }
        }
        DriverManager.getConnection(url(db)).use { v -> v.createStatement().use { it.execute(Basiskomposition.schema()) } }

        val mandant = "t-messung"
        val beginn = System.nanoTime()
        Verbindungsvorrat(url(db), LADE_FAEDEN).use { vorrat ->
            val freigabe = Freigabe()
            Freigeber.schreiben(freigabe.eintraege)
            val app = Basiskomposition(vorrat, allowlist = freigabe.allowlist)
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(TenantId(mandant), TenantState.ACTIVE, 1))
            }
            val paket = Basiskomposition.anzeigename()
            val stand = app.rules.submit(kontext(mandant), paket, freigabe.nachweis(TenantId(mandant), paket)).stand
            app.rules.activate(kontext(mandant), stand.packageId, stand.version, stand.digest)
            val pool = Executors.newFixedThreadPool(LADE_FAEDEN)
            val aufgaben = (1..anzahl).map { i ->
                pool.submit {
                    val werte = mapOf("given_name" to TypedValue.Text("Vorname$i"), "family_name" to TypedValue.Text("Familie$i"))
                    app.commands.create(kontext(mandant), ObjectCreation("anlage-$i", "identity", werte))
                }
            }
            aufgaben.forEach { it.get() }
            pool.shutdown()
        }
        val dauer = (System.nanoTime() - beginn) / 1e9
        DriverManager.getConnection(url(db)).use { v ->
            v.createStatement().use { it.execute("VACUUM ANALYZE") }
            val offen = Pruefung.abfragen(v, "SELECT count(*) FROM blf_recalculation_job WHERE status = 'PENDING'") { it.getInt(1) }.single()
            val glieder = Pruefung.abfragen(v, "SELECT count(*) FROM blf_audit") { it.getInt(1) }.single()
            val groesse = Pruefung.abfragen(v, "SELECT pg_size_pretty(pg_database_size(current_database()))") { it.getString(1) }.single()
            println(
                "LADEN db=$db identitaeten=$anzahl dauer_s=${f(dauer, 1)} je_s=${f(anzahl / dauer, 0)} faeden=$LADE_FAEDEN " +
                    "auftraege_offen=$offen kettenglieder=$glieder groesse=$groesse weg=RuleCatalogPort,ObjectCommandPort",
            )
            if (offen != anzahl) {
                println("LADEN FEHL: $offen offene Aufträge statt $anzahl")
                return 1
            }
        }
        return 0
    }

    private fun vorbereiten(quelle: String, db: String): Int {
        DriverManager.getConnection(url("postgres")).use { v ->
            v.createStatement().use {
                it.execute("DROP DATABASE IF EXISTS $db WITH (FORCE)")
                it.execute("CREATE DATABASE $db TEMPLATE $quelle")
                it.execute("CHECKPOINT")
            }
        }
        return 0
    }

    private fun messen(db: String, lauf: String, variante: String, replikate: Int, anzahl: Int, signal: File): Int {
        val bereit = System.nanoTime()
        while ((1..replikate).any { !File(signal, "bereit-$it").exists() }) {
            check(System.nanoTime() - bereit < TimeUnit.MINUTES.toNanos(2)) { "Replikate nicht bereit" }
            Thread.sleep(5)
        }
        val start = Uhr.jetzt()
        File(signal, "start").writeText("$start\n")
        var abgeschlossen = 0
        var abgebrochen = false
        DriverManager.getConnection(url(db)).use { v ->
            while (abgeschlossen < anzahl) {
                Thread.sleep(250)
                abgeschlossen = Pruefung.abfragen(v, "SELECT count(*) FROM blf_recalculation_job WHERE status = 'COMPLETED'") {
                    it.getInt(1)
                }.single()
                if (Uhr.jetzt() - start > ABBRUCH_NACH) {
                    abgebrochen = true
                    break
                }
            }
        }
        val beobachtet = (Uhr.jetzt() - start) / 1e9
        File(signal, "stopp").writeText("${Uhr.jetzt()}\n")
        val ende = System.nanoTime()
        while ((1..replikate).any { !File(signal, "fertig-$it").exists() }) {
            check(System.nanoTime() - ende < TimeUnit.MINUTES.toNanos(2)) { "Replikate nicht beendet" }
            Thread.sleep(20)
        }

        val je = (1..replikate).associateWith { n ->
            File(signal, "ausleihen-$n.csv").readLines().drop(1).map(::ausleihe)
        }
        val meldung = (1..replikate).associateWith { n ->
            File(signal, "fertig-$n").readLines().associate { it.substringBefore("=") to it.substringAfter("=") }
        }
        val alle = je.values.flatten()
        val schreiben = alle.filter { it.art == Art.SCHREIBEN && it.festgeschrieben }
        val verworfen = alle.count { it.art == Art.SCHREIBEN && !it.festgeschrieben }
        val beginn = alle.minOf { it.angefordert }
        val schluss = schreiben.maxOf { it.commitEnde }
        val dauer = (schluss - beginn) / 1e9
        val innen = schreiben.map { it.commitEnde - it.erhalten }
        val seriell = schreiben.map { it.commitEnde - it.kopfErhalten }
        val warten = schreiben.map { it.kopfErhalten - it.kopfAngefragt }
        val commit = schreiben.map { it.commitEnde - it.commitBeginn }
        val vorKopf = schreiben.map { it.kopfAngefragt - it.erhalten }
        val halten = schreiben.map { it.commitBeginn - it.kopfErhalten }
        val verbindung = alle.map { it.erhalten - it.angefordert }
        val uebernahme = alle.filter { it.art == Art.UEBERNAHME && it.festgeschrieben }.map { it.commitEnde - it.erhalten }
        val fenster = je.values.sumOf { liste ->
            val eigene = liste.filter { it.art == Art.SCHREIBEN && it.festgeschrieben }
            if (eigene.isEmpty()) 0L else eigene.maxOf { it.commitEnde } - liste.minOf { it.angefordert }
        }
        val aussen = (fenster - innen.sum()) / schreiben.size.toDouble()
        val anteil = seriell.sum() / (schluss - beginn).toDouble()
        val verteilung = (1..replikate).joinToString("/") { n -> je.getValue(n).count { it.art == Art.SCHREIBEN && it.festgeschrieben }.toString() }
        val verarbeitet = (1..replikate).joinToString("/") { meldung.getValue(it)["verarbeitet"].orEmpty() }
        val fehler = (1..replikate).map { meldung.getValue(it)["fehler"].orEmpty() }.filter { it != "-" }

        val pruefung = DriverManager.getConnection(url(db)).use { Pruefung.pruefen(it, anzahl) }
        val befunde = befundeDesLaufs(pruefung.befunde, fehler, abgebrochen)
        val urteil = if (befunde.isEmpty()) "OK" else "FEHL"

        println(
            "LAUF $lauf variante=$variante replikate=$replikate auftraege=$anzahl dauer_s=${f(dauer, 3)} " +
                "je_s=${f(anzahl / dauer, 1)} beobachtet_s=${f(beobachtet, 2)} abgeschlossen_je_replikat=$verteilung " +
                "verarbeitet_je_replikat=$verarbeitet verworfen=$verworfen pruefung=$urteil",
        )
        println(
            "  ZEITEN_MS p50/p95 verbindung=${p(verbindung)} uebernahme_tx=${p(uebernahme)} schreibende_tx=${p(innen)} " +
                "vor_kettenkopf=${p(vorKopf)} warten_kettenkopf=${p(warten)} halten_bis_commit=${p(halten)} " +
                "commit_schreiben=${p(commit)} seriell=${p(seriell)}",
        )
        println(
            "  JE_AUFTRAG_MS innerhalb=${f(innen.average() / 1e6, 3)} ausserhalb=${f(aussen / 1e6, 3)} " +
                "anteil_seriell=${f(anteil, 3)} uebernahmen=${uebernahme.size} ausleihen=${alle.size}",
        )
        println(
            "  PRUEFUNG restbestand=${pruefung.restbestand} mehrfach_uebernommen=${pruefung.mehrfachUebernommen} " +
                "ergebnis=${pruefung.ergebnisDigest} kettenglieder=${pruefung.kettenglieder}" +
                (if (befunde.isEmpty()) "" else " befunde=${befunde.joinToString(";")}"),
        )
        ergebnisse.appendText(
            listOf(
                lauf, variante, replikate, anzahl, dauer, anzahl / dauer, anteil, verteilung, urteil, pruefung.restbestand,
                pruefung.mehrfachUebernommen, pruefung.ergebnisDigest, median(commit), median(warten), median(seriell),
                median(innen), aussen / 1e6, median(vorKopf), median(halten),
            ).joinToString("\t") + "\n",
        )
        return if (befunde.isEmpty()) 0 else 1
    }

    /** Befunde eines Laufs: die der [Pruefung], je Fehler eines Workers einer und einer für einen abgebrochenen Lauf. */
    private fun befundeDesLaufs(pruefung: List<String>, workerfehler: List<String>, abgebrochen: Boolean): List<String> =
        pruefung + workerfehler.map { "workerfehler=$it" } + (if (abgebrochen) listOf("abgebrochen") else emptyList())

    /**
     * Je Fall eine Verfälschung in einer Transaktion, die zurückrollt, und der Befund, den die Prüfung dazu melden muss;
     * richtig ist ein Fall, wenn dieser Befund unter den gemeldeten steht, beim unveränderten Stand, wenn keiner steht.
     * Der letzte Fall prüft ohne Datenbank, dass ein Fehler eines Workers den Lauf zum Befund macht.
     */
    private fun gegenprobe(db: String, anzahl: Int): Int {
        val erste = "(SELECT id FROM obj_identity ORDER BY id LIMIT 1)"
        val zweite = "(SELECT id FROM obj_identity ORDER BY id LIMIT 1 OFFSET 1)"
        val mitte = "(SELECT max(sequence) / 2 FROM blf_audit)"
        val zurueck = "rule_package_id IS NOT NULL AND object_id = $erste::text"
        val faelle = listOf(
            Triple("unveraendert", null, null),
            Triple("falscher Wert", "UPDATE obj_identity SET display_name = display_name || 'x' WHERE id = $erste", "ergebnisabweichung="),
            Triple("zweite wirksame Aenderung (Version)", "UPDATE obj_identity SET version = 3 WHERE id = $erste", "version_nicht_2="),
            Triple(
                "zweite wirksame Aenderung (Historie)",
                "INSERT INTO obj_identity_history (tenant_id, id, version, given_name, family_name, email, display_name) " +
                    "SELECT tenant_id, id, 3, given_name, family_name, email, display_name FROM obj_identity WHERE id = $erste",
                "historie_nicht_2=",
            ),
            Triple(
                "zweites Ereignis des Zurueckschreibens",
                "UPDATE blf_audit SET object_id = $zweite::text WHERE $zurueck",
                "zurueckschreiben_nicht_1=",
            ),
            Triple(
                "Ereignis des Zurueckschreibens fehlt",
                "UPDATE blf_audit SET rule_package_id = NULL, rule_package_version = NULL WHERE $zurueck",
                "ohne_ereignis_des_zurueckschreibens=",
            ),
            Triple("Auftrag offen", "UPDATE blf_recalculation_job SET status = 'PENDING' WHERE object_id = $erste", "restbestand="),
            Triple("Auftrag fehlt", "DELETE FROM blf_recalculation_job WHERE object_id = $erste", "auftraege="),
            Triple("Identitaet fehlt", "DELETE FROM obj_identity WHERE id = $erste", "identitaeten="),
            Triple("Kettenglied veraendert", "UPDATE blf_audit SET correlation_id = 'x' WHERE sequence = $mitte", "kette_hash_bei="),
            Triple("Kettenglied entfernt", "DELETE FROM blf_audit WHERE sequence = $mitte", "kette_sequenz="),
            Triple("Kettenkopf veraendert", "UPDATE blf_audit_head SET event_hash = 'x'", "kettenkopf="),
            Triple("Outbox-Eintrag fehlt", "DELETE FROM blf_outbox WHERE ctid = (SELECT ctid FROM blf_outbox LIMIT 1)", "outbox="),
        )
        var richtig = 0
        DriverManager.getConnection(url(db)).use { v ->
            v.autoCommit = false
            faelle.forEach { (name, sql, erwartet) ->
                if (sql != null) v.createStatement().use { it.executeUpdate(sql) }
                val befunde = Pruefung.pruefen(v, anzahl).befunde
                v.rollback()
                if (fall(name, befunde, erwartet)) richtig++
            }
        }
        val workerfehler = befundeDesLaufs(emptyList(), listOf("java.lang.IllegalStateException: Probe"), abgebrochen = false)
        if (fall("Fehler eines Workers", workerfehler, "workerfehler=")) richtig++
        val alle = faelle.size + 1
        println("GEGENPROBE $richtig von $alle richtig")
        return if (richtig == alle) 0 else 1
    }

    /** Gibt den Fall aus; richtig, wenn [erwartet] unter den [befunde]n steht bzw. ohne Erwartung keiner steht. */
    private fun fall(name: String, befunde: List<String>, erwartet: String?): Boolean {
        val passt = if (erwartet == null) befunde.isEmpty() else befunde.any { it.startsWith(erwartet) }
        println(
            "GEGENPROBE $name: ${if (befunde.isEmpty()) "OK" else "FEHL ${befunde.joinToString(";")}"} — " +
                "erwartet ${erwartet?.let { "FEHL mit $it" } ?: "OK"}, ${if (passt) "richtig" else "FALSCH"}",
        )
        return passt
    }

    private fun auswerten(): Int {
        val zeilen = ergebnisse.readLines().filter { it.isNotBlank() }.map { it.split("\t") }
        val varianten = zeilen.map { it[1] }.distinct()
        varianten.forEach { variante ->
            val eigene = zeilen.filter { it[1] == variante }
            val eins = eigene.filter { it[2] == "1" }
            val zwei = eigene.filter { it[2] == "2" }
            if (eins.isEmpty() || zwei.isEmpty()) return@forEach
            fun spalte(liste: List<List<String>>, i: Int) = liste.map { it[i].toDouble() }
            val m1 = median(spalte(eins, 4))
            val m2 = median(spalte(zwei, 4))
            val quote = m1 / m2
            val paare = eins.zip(zwei).map { (a, b) -> a[4].toDouble() / b[4].toDouble() }.sorted()
            val ok = eigene.all { it[8] == "OK" }
            val digests = eigene.map { it[11] }.distinct()
            println("AUSWERTUNG variante=$variante laeufe=${eins.size}+${zwei.size} pruefung=${if (ok) "alle OK" else "FEHL"}")
            println(
                "  MEDIAN dauer_s 1=${f(m1, 3)} 2=${f(m2, 3)}; je_s 1=${f(median(spalte(eins, 5)), 1)} " +
                    "2=${f(median(spalte(zwei, 5)), 1)}",
            )
            println(
                "  QUOTE ${f(quote, 3)} gegen SCALING_MIN_SPEEDUP $SCALING_MIN_SPEEDUP: " +
                    "${if (quote >= SCALING_MIN_SPEEDUP) "erreicht" else "nicht erreicht"}; Paare min/median/max " +
                    "${f(paare.first(), 3)}/${f(median(paare), 3)}/${f(paare.last(), 3)}, " +
                    "ab $SCALING_MIN_SPEEDUP: ${paare.count { it >= SCALING_MIN_SPEEDUP }} von ${paare.size}",
            )
            println(
                "  ANTEIL_SERIELL median 1=${f(median(spalte(eins, 6)), 3)} 2=${f(median(spalte(zwei, 6)), 3)}; " +
                    "ms median der Laufmediane commit 1=${f(median(spalte(eins, 12)) / 1e6, 2)} " +
                    "2=${f(median(spalte(zwei, 12)) / 1e6, 2)}, warten_kettenkopf 1=${f(median(spalte(eins, 13)) / 1e6, 2)} " +
                    "2=${f(median(spalte(zwei, 13)) / 1e6, 2)}, seriell 1=${f(median(spalte(eins, 14)) / 1e6, 2)} " +
                    "2=${f(median(spalte(zwei, 14)) / 1e6, 2)}",
            )
            println(
                "  JE_AUFTRAG_MS median innerhalb 1=${f(median(spalte(eins, 15)) / 1e6, 3)} " +
                    "2=${f(median(spalte(zwei, 15)) / 1e6, 3)}, ausserhalb 1=${f(median(spalte(eins, 16)), 3)} " +
                    "2=${f(median(spalte(zwei, 16)), 3)}; ms median der Laufmediane vor_kettenkopf " +
                    "1=${f(median(spalte(eins, 17)) / 1e6, 2)} 2=${f(median(spalte(zwei, 17)) / 1e6, 2)}, halten_bis_commit " +
                    "1=${f(median(spalte(eins, 18)) / 1e6, 2)} 2=${f(median(spalte(zwei, 18)) / 1e6, 2)}",
            )
            println(
                "  VERTEILUNG zwei Replikate ${zwei.joinToString(" ") { it[7] }}; RESTBESTAND ${eigene.sumOf { it[9].toInt() }}; " +
                    "MEHRFACH_UEBERNOMMEN ${eigene.sumOf { it[10].toInt() }}; ERGEBNIS ${digests.joinToString(",")} " +
                    "(${if (digests.size == 1) "gleich in allen Läufen" else "VERSCHIEDEN"})",
            )
        }
        return 0
    }

    private fun kontext(mandant: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = mandant, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    private fun ausleihe(zeile: String): Ausleihe {
        val t = zeile.split(",")
        return Ausleihe(t[2].toLong()).apply {
            erhalten = t[3].toLong()
            kopfAngefragt = t[4].toLong()
            kopfErhalten = t[5].toLong()
            commitBeginn = t[6].toLong()
            commitEnde = t[7].toLong()
            geschlossen = t[8].toLong()
            festgeschrieben = t[9] == "1"
            uebernahme = t[1] == Art.UEBERNAHME.name
        }
    }

    private fun f(wert: Double, stellen: Int) = String.format(Locale.ROOT, "%.${stellen}f", wert)

    private fun median(werte: List<Number>): Double {
        val sortiert = werte.map { it.toDouble() }.sorted()
        if (sortiert.isEmpty()) return Double.NaN
        val mitte = sortiert.size / 2
        return if (sortiert.size % 2 == 1) sortiert[mitte] else (sortiert[mitte - 1] + sortiert[mitte]) / 2
    }

    /** p50 und p95 (nächster Rang) in Millisekunden. */
    private fun p(nanos: List<Long>): String {
        if (nanos.isEmpty()) return "-"
        val sortiert = nanos.sorted()
        fun rang(q: Double) = sortiert[(Math.ceil(q * sortiert.size).toInt() - 1).coerceIn(0, sortiert.size - 1)] / 1e6
        return "${f(rang(0.50), 2)}/${f(rang(0.95), 2)}"
    }
}
