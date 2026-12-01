// Steuerung: setzt den Datensatz zurueck, startet je Lauf die Worker, prueft das Ergebnis und fasst die Zeiten
// zusammen. Sie laeuft ausserhalb der CPU-Zuteilung von Datenbank und Workern.
package beleg

import java.io.File

/**
 * Eine Reihe des Plans. Zeilenform:
 * `name auftraege wiederholungen relevant k cpu_us n vk nebensperre innen_us form [buendel faeden]`; Zeilen ohne Leerzeile dazwischen bilden einen
 * Block, dessen Reihen sich je Wiederholung abwechseln.
 */
private data class Reihe(
    val name: String,
    val auftraege: Int,
    val wiederholungen: Int,
    val relevant: Boolean,
    val k: Int,
    val cpuUs: Int,
    val n: Int,
    val vk: Int,
    val nebensperre: Boolean,
    val innenUs: Int,
    val form: String,
    val buendel: Int,
    val faeden: Int,
)

private val PHASEN = listOf(
    "uebernahme", "uebernahme_commit", "aussen", "aussen_cpu", "schreib", "schreib_zaehlerwarten",
    "schreib_ab_zaehler", "pruefung", "kopf_warten", "seriell", "schreib_commit", "abschluss", "abschluss_commit",
    "neben_zaehlerwarten",
)

private fun median(werte: List<Double>): Double {
    val s = werte.sorted()
    return if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2
}

private fun f(wert: Double, stellen: Int = 2): String = "%.${stellen}f".format(java.util.Locale.ROOT, wert)

private fun last(): String = File("/proc/loadavg").readText().split(' ').first()

class Steuerung(private val planDatei: String) {
    private val sql = Sql(verbinden(autoCommit = true))
    private var laufId = 0
    private var letzte: Reihe? = null

    fun fahren() {
        einstellungen()
        val bloecke = File(planDatei).readText().trim().split(Regex("\n\\s*\n"))
        for (block in bloecke) {
            if (block.trim() == "gegenprobe") {
                gegenprobe()
                continue
            }
            val reihen = block.lines().filter { it.isNotBlank() && !it.startsWith("#") }.map(::reihe)
            if (reihen.isNotEmpty()) blockFahren(reihen)
        }
        println("ENDE")
    }

    private fun reihe(zeile: String): Reihe {
        val t = zeile.trim().split(Regex("\\s+"))
        return Reihe(
            t[0], t[1].toInt(), t[2].toInt(), t[3] == "ja", t[4].toInt(), t[5].toInt(), t[6].toInt(),
            t[7].toInt(), t[8] == "ja", t[9].toInt(), t[10], t.getOrElse(11) { "1" }.toInt(),
            t.getOrElse(12) { "1" }.toInt(),
        )
    }

    private fun einstellungen() {
        val namen = listOf(
            "server_version", "fsync", "synchronous_commit", "full_page_writes", "wal_sync_method",
            "shared_buffers", "max_wal_size", "default_transaction_isolation",
        )
        for (name in namen) {
            println("EINSTELLUNG $name=" + sql.lesen("SELECT current_setting(?)", name) { it.getString(1) }.single())
        }
        println("EINSTELLUNG java=${System.getProperty("java.runtime.version")} cpus_steuerung=" +
            Runtime.getRuntime().availableProcessors())
    }

    private fun blockFahren(reihen: List<Reihe>) {
        val dauern = LinkedHashMap<Pair<String, Int>, MutableList<Double>>()
        val wiederholungen = reihen.maxOf { it.wiederholungen }
        for (w in 1..wiederholungen) {
            for (r in reihen.filter { w <= it.wiederholungen }) {
                val folge = if (w % 2 == 1) listOf(1, 2) else listOf(2, 1)
                for (worker in folge) {
                    dauern.getOrPut(r.name to worker) { ArrayList() }.add(einLauf(r, worker, w))
                }
            }
        }
        for (r in reihen) {
            val eins = dauern.getValue(r.name to 1)
            val zwei = dauern.getValue(r.name to 2)
            val paare = eins.zip(zwei) { a, b -> a / b }
            println(
                "ERGEBNIS reihe=${r.name} auftraege=${r.auftraege} n_laeufe=${eins.size}" +
                    " median_dauer_1=${f(median(eins))}s median_dauer_2=${f(median(zwei))}s" +
                    " durchsatz_1=${f(r.auftraege / median(eins), 1)}/s durchsatz_2=${f(r.auftraege / median(zwei), 1)}/s" +
                    " quote_der_mediane=${f(median(eins) / median(zwei))}" +
                    " paare_min=${f(paare.min())} paare_median=${f(median(paare))} paare_max=${f(paare.max())}" +
                    " paare_ab_1_6=${paare.count { it >= 1.6 }}/${paare.size}",
            )
        }
    }

    private fun einLauf(r: Reihe, worker: Int, wiederholung: Int): Double {
        zuruecksetzen(r.auftraege)
        laufId++
        val vorher = last()
        sql.schreiben(
            "INSERT INTO lauf VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            laufId, worker, r.relevant, r.k, r.cpuUs, r.n, r.vk, r.nebensperre, r.innenUs, r.form, r.buendel,
            r.faeden,
        )
        var gewartet = 0
        while (sql.lesen("SELECT count(*) FROM fertig WHERE lauf = ?", laufId) { it.getInt(1) }.single() < worker) {
            Thread.sleep(200)
            gewartet++
            check(gewartet < 5 * 900) { "Lauf $laufId haengt" }
        }
        val nachher = last()
        val (befund, gut) = pruefen(r)
        check(gut) { "Lauf $laufId: $befund" }
        letzte = r
        val dauer = sql.lesen(
            "SELECT (max(ende_us) - min(start_us)) / 1e6 FROM messung WHERE lauf = ?", laufId,
        ) { it.getDouble(1) }.single()
        val anteile = sql.lesen(
            "SELECT count(*), sum(seriell) / 1e6, sum(schreib_ab_zaehler) / 1e6, sum(kopf_warten) / 1e6," +
                " count(*) FILTER (WHERE worker = 1) FROM messung WHERE lauf = ?",
            laufId,
        ) {
            "gemessen=${it.getInt(1)} anteil_seriell=${f(it.getDouble(2) / dauer)}" +
                " anteil_ab_zaehler=${f(it.getDouble(3) / dauer)} summe_kopf_warten=${f(it.getDouble(4))}s" +
                " auftraege_worker1=${it.getInt(5)}"
        }.single()
        println(
            "LAUF id=$laufId reihe=${r.name} w=$worker wdh=$wiederholung dauer=${f(dauer)}s" +
                " durchsatz=${f(r.auftraege / dauer, 1)}/s $anteile last_vorher=$vorher last_nachher=$nachher $befund",
        )
        perzentile(r, worker)
        return dauer
    }

    private fun perzentile(r: Reihe, worker: Int) {
        val spalten = PHASEN.joinToString(", ") {
            "percentile_cont(ARRAY[0.5, 0.95]) WITHIN GROUP (ORDER BY $it)"
        }
        val text = sql.lesen("SELECT $spalten FROM messung WHERE lauf = ?", laufId) { zeile ->
            PHASEN.indices.joinToString(" ") { i ->
                val p = zeile.getArray(i + 1).array as Array<*>
                "${PHASEN[i]}=${f((p[0] as Number).toDouble() / 1000)}/${f((p[1] as Number).toDouble() / 1000)}"
            }
        }.single()
        println("PHASEN id=$laufId reihe=${r.name} w=$worker ms_p50/p95 $text")
    }

    private fun zuruecksetzen(auftraege: Int) {
        sql.rufen("TRUNCATE auftrag, offene_ursache, outbox, audit_event, objekt, messung")
        sql.rufen("INSERT INTO objekt SELECT * FROM objekt_vorlage")
        sql.schreiben("UPDATE rechtezaehler SET revision = 0")
        sql.schreiben("UPDATE kettenkopf SET sequence = 0, hash = sha256(convert_to(tenant_id::text, 'UTF8'))")
        sql.schreiben(
            "INSERT INTO auftrag SELECT ?, i, i, 'paket-1:1', 30001 + i % 500, 2, 'p-' || (1 + i % 20), 'PENDING'," +
                " 0, now(), 0, NULL FROM generate_series(1, ?) i",
            MANDANT, auftraege,
        )
        sql.schreiben(
            "INSERT INTO offene_ursache SELECT ?, i, i, 'wert', 'p-' || (1 + i % 20), ARRAY[i]" +
                " FROM generate_series(1, ?) i",
            MANDANT, auftraege,
        )
        sql.rufen("VACUUM ANALYZE rechtezaehler, kettenkopf, mandant")
        sql.rufen("VACUUM ANALYZE auftrag, offene_ursache, objekt, outbox, audit_event")
        sql.rufen("CHECKPOINT")
    }

    /**
     * Verfaelscht den Stand des letzten Laufs je einmal in einer Transaktion, die zurueckgerollt wird, und gibt den
     * Befund der Pruefung aus: Jede Zeile muss `FEHL` zeigen, die letzte ohne Eingriff `OK`.
     */
    private fun gegenprobe() {
        val r = letzte ?: error("Gegenprobe braucht einen vorangehenden Lauf")
        val eingriffe = linkedMapOf(
            "falscher-wert" to "UPDATE objekt SET attribute = attribute || '{\"wert\": -1}' WHERE id = 1",
            "zweite-wirkung" to "UPDATE objekt SET version = version + 1 WHERE id = 1",
            "doppeltes-ereignis" to "INSERT INTO audit_event SELECT tenant_id, sequence + 1000000, job_id, inhalt," +
                " previous_hash, event_hash FROM audit_event WHERE sequence = 1",
            "ereignis-veraendert" to "UPDATE audit_event SET inhalt = inhalt || ' ' WHERE sequence = 1",
            "outbox-fehlt" to "DELETE FROM outbox WHERE job_id = 1",
            "auftrag-offen" to "UPDATE auftrag SET status = 'PENDING' WHERE job_id = 1",
            "ohne-eingriff" to "SELECT 1",
        )
        for ((name, eingriff) in eingriffe) {
            sql.rufen("BEGIN")
            sql.rufen(eingriff)
            println("GEGENPROBE $name: ${pruefen(r).first}")
            sql.rufen("ROLLBACK")
        }
    }

    /** Ergebnisabweichung, doppelte Wirkung, Vollstaendigkeit und Kette; liefert Befund und Urteil. */
    private fun pruefen(r: Reihe): Pair<String, Boolean> {
        fun zahl(text: String, vararg werte: Any?): Long = sql.lesen(text, *werte) { it.getLong(1) }.single()
        val offen = zahl("SELECT count(*) FROM auftrag WHERE status <> 'COMPLETED' OR attempts <> 1")
        val abweichung = zahl(
            """
            SELECT count(*) FROM objekt o JOIN (
              SELECT rel.quelle, sum((g.attribute ->> 'stufe')::int) AS soll
                FROM (SELECT quelle, ziel, row_number() OVER (PARTITION BY quelle ORDER BY id) AS nr
                        FROM relation WHERE typ = 'memberOf' AND quelle <= ?) rel
                JOIN objekt_vorlage g ON g.id = rel.ziel
               WHERE rel.nr <= ? GROUP BY rel.quelle) e ON e.quelle = o.id
             WHERE o.version <> 2 OR (o.attribute ->> 'wert')::int IS DISTINCT FROM e.soll
            """,
            r.auftraege, r.k,
        )
        val ereignisse = zahl("SELECT count(*) FROM audit_event")
        val doppelt = ereignisse - zahl("SELECT count(DISTINCT job_id) FROM audit_event")
        val outbox = zahl("SELECT count(*) FROM outbox")
        val outboxDoppelt = outbox - zahl("SELECT count(DISTINCT job_id) FROM outbox")
        val ursachen = zahl("SELECT count(*) FROM offene_ursache")
        val kette = zahl(
            """
            SELECT count(*) FROM (
              SELECT tenant_id, sequence, inhalt, previous_hash, event_hash,
                     lag(event_hash) OVER w AS vorgaenger, lag(sequence) OVER w AS vorige
                FROM audit_event WINDOW w AS (ORDER BY sequence)) k
             WHERE sequence <> coalesce(vorige, 0) + 1
                OR previous_hash <> coalesce(vorgaenger, sha256(convert_to(tenant_id::text, 'UTF8')))
                OR event_hash <> sha256(convert_to(inhalt, 'UTF8') || previous_hash)
            """,
        )
        val kopf = zahl(
            "SELECT count(*) FROM kettenkopf h JOIN audit_event e" +
                " ON e.sequence = h.sequence AND e.event_hash = h.hash",
        )
        val zaehler = zahl("SELECT revision FROM rechtezaehler")
        val fehler = zahl("SELECT coalesce(sum(fehler), 0) FROM fertig WHERE lauf = ?", laufId)
        val konflikte = zahl("SELECT coalesce(sum(konflikte), 0) FROM fertig WHERE lauf = ?", laufId)
        val unsichtbar = zahl("SELECT coalesce(sum(unsichtbar), 0) FROM fertig WHERE lauf = ?", laufId)
        val n = r.auftraege.toLong()
        val gut = unsichtbar == 0L && offen == 0L && abweichung == 0L && ereignisse == n && doppelt == 0L && outbox == n &&
            outboxDoppelt == 0L && ursachen == 0L && kette == 0L && kopf == 1L &&
            zaehler == (if (r.relevant) n else 0L) && fehler == 0L && konflikte == 0L
        val befund = "offen=$offen abweichung=$abweichung ereignisse=$ereignisse doppelt=$doppelt outbox=$outbox" +
            " outbox_doppelt=$outboxDoppelt offene_ursachen=$ursachen kettenfehler=$kette kopf=$kopf" +
            " zaehler=$zaehler fehler=$fehler konflikte=$konflikte unsichtbar=$unsichtbar" +
            " pruefung=${if (gut) "OK" else "FEHL"}"
        return befund to gut
    }
}
