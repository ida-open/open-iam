// Worker-Replikate und ihre Faeden: je Auftrag Uebernahme, Auswertung, schreibende Transaktion, Abschluss.
// Reihenfolge der Sperren: Rechtezaehler, Mandantensatz, Auftrag, Objekt, zuletzt der Kettenkopf (SPEC-386 Nr. 6).
package beleg

import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

private class Auftrag(val jobId: Long, val objectId: Long, val causes: String, val leaseVersion: Long)

private class Ergebnis(val version: Long, val wert: Long, val cpuNanos: Long)

/** Zeiten eines Auftrags in Mikrosekunden; die Reihenfolge entspricht den Spalten der Tabelle `messung`. */
class Zeiten(val jobId: Long) {
    var start = 0L
    var ende = 0L
    var uebernahme = 0L
    var uebernahmeCommit = 0L
    var aussen = 0L
    var aussenCpu = 0L
    var schreib = 0L
    var zaehlerWarten = 0L
    var abZaehler = 0L
    var pruefung = 0L
    var kopfWarten = 0L
    var kopfErhaltenNanos = 0L
    var seriell = 0L
    var schreibCommit = 0L
    var abschluss = 0L
    var abschlussCommit = 0L
    var nebenWarten = 0L

    fun werte(): LongArray = longArrayOf(
        start, ende, uebernahme, uebernahmeCommit, aussen, aussenCpu, schreib, zaehlerWarten, abZaehler,
        pruefung, kopfWarten, seriell, schreibCommit, abschluss, abschlussCommit, nebenWarten,
    )
}

private fun mikro(vonNanos: Long, bisNanos: Long): Long = (bisNanos - vonNanos) / 1000

private fun epocheMikro(): Long = Instant.now().let { it.epochSecond * 1_000_000 + it.nano / 1000 }

/** Ein Replikat als Prozess: wartet auf Laeufe und arbeitet sie mit `faeden` Faeden ab, je mit eigenen Verbindungen. */
class Replikat(private val nummer: Int) {
    private val lese = Sql(verbinden(autoCommit = true))
    private val ablage = Sql(verbinden(autoCommit = false))
    private val faeden = ArrayList<Worker>()

    fun dienen() {
        println("worker $nummer: Eichung ${"%.2f".format(Rechenlast.eichen())} Auswertungen je Mikrosekunde")
        var letzter = lese.lesen("SELECT coalesce(max(id), 0) FROM lauf") { it.getInt(1) }.single()
        while (true) {
            val lauf = naechsterLauf(letzter)
            if (lauf == null) {
                Thread.sleep(20)
                continue
            }
            letzter = lauf.id
            if (nummer <= lauf.worker) bearbeiten(lauf)
        }
    }

    private fun bearbeiten(lauf: Lauf) {
        while (faeden.size < lauf.faeden) faeden.add(Worker(nummer))
        val aktive = faeden.take(lauf.faeden)
        val laeufer = aktive.map { arbeiter -> Thread { arbeiter.abarbeiten(lauf) } }
        laeufer.forEach { it.start() }
        laeufer.forEach { it.join() }
        ablegen(lauf, aktive)
    }

    private fun naechsterLauf(nach: Int): Lauf? = lese.lesen(
        "SELECT id, worker, relevant, k, cpu_us, n, vk, nebensperre, innen_us, form, buendel, faeden FROM lauf " +
            "WHERE id > ? ORDER BY id LIMIT 1",
        nach,
    ) {
        Lauf(
            it.getInt(1), it.getInt(2), it.getBoolean(3), it.getInt(4), it.getInt(5), it.getInt(6), it.getInt(7),
            it.getBoolean(8), it.getInt(9), it.getString(10), it.getInt(11), it.getInt(12),
        )
    }.firstOrNull()

    private fun ablegen(lauf: Lauf, aktive: List<Worker>) {
        val text = "INSERT INTO messung VALUES (" + List(19) { "?" }.joinToString(",") + ")"
        ablage.verbindung.prepareStatement(text).use { anweisung ->
            for (zeiten in aktive.flatMap { it.messungen }) {
                anweisung.setInt(1, lauf.id)
                anweisung.setInt(2, nummer)
                anweisung.setLong(3, zeiten.jobId)
                zeiten.werte().forEachIndexed { i, wert -> anweisung.setLong(4 + i, wert) }
                anweisung.addBatch()
            }
            anweisung.executeBatch()
        }
        ablage.schreiben(
            "INSERT INTO fertig VALUES (?, ?, ?, ?, ?)",
            lauf.id, nummer, aktive.sumOf { it.fehler }, aktive.sumOf { it.konflikte },
            aktive.sumOf { it.unsichtbar },
        )
        ablage.verbindung.commit()
    }
}

/** Ein Faden eines Replikats. */
class Worker(private val nummer: Int) {
    private val tx = Sql(verbinden(autoCommit = false))
    private val lese = Sql(verbinden(autoCommit = true))
    private val sha = MessageDigest.getInstance("SHA-256")
    private val regelVorher = baum(5, 2)
    private val regelNachher = baum(5, 3)
    val messungen = ArrayList<Zeiten>(10_000)
    var konflikte = 0
        private set
    var fehler = 0
        private set
    var unsichtbar = 0
        private set

    @Volatile
    private var befund = 0L

    fun abarbeiten(lauf: Lauf) {
        konflikte = 0
        fehler = 0
        unsichtbar = 0
        messungen.clear()
        while (fehler < 20) {
            try {
                val begonnen = epocheMikro()
                val t0 = System.nanoTime()
                asynchron(lauf)
                var nebenWarten = zaehlerNeben(lauf)
                val auftraege = if (lauf.buendel > 1) uebernehmenBuendel(lauf.buendel) else listOfNotNull(uebernehmen())
                if (auftraege.isEmpty()) {
                    tx.verbindung.commit()
                    break
                }
                val t1 = System.nanoTime()
                if (lauf.form != "ohne-commit") tx.verbindung.commit()
                val t2 = System.nanoTime()
                auftraege.forEachIndexed { i, auftrag ->
                    val zeiten = Zeiten(auftrag.jobId)
                    zeiten.start = if (i == 0) begonnen else epocheMikro()
                    if (i == 0) {
                        zeiten.uebernahme = mikro(t0, t2)
                        zeiten.uebernahmeCommit = mikro(t1, t2)
                        zeiten.nebenWarten = nebenWarten
                        nebenWarten = 0
                    }
                    verarbeiten(lauf, auftrag, zeiten)
                }
            } catch (e: java.sql.SQLException) {
                fehler++
                println("worker $nummer: ${e.sqlState} ${e.message}")
                tx.verbindung.rollback()
            }
        }
    }

    private fun verarbeiten(lauf: Lauf, auftrag: Auftrag, zeiten: Zeiten) {
        if (lauf.buendel > 1) sichtbarkeitPruefen(auftrag)
        val a0 = System.nanoTime()
        val ergebnis = auswerten(lauf, auftrag)
        zeiten.aussen = mikro(a0, System.nanoTime())
        zeiten.aussenCpu = ergebnis.cpuNanos / 1000

        if (!zurueckschreiben(lauf, auftrag, ergebnis, zeiten)) {
            konflikte++
            return
        }

        if (lauf.form != "zwei" && lauf.form != "ohne-commit") {
            val t4 = System.nanoTime()
            asynchron(lauf)
            zeiten.nebenWarten += zaehlerNeben(lauf)
            mandantSperren()
            leasePruefen(auftrag)
            abschliessen(auftrag)
            val t5 = System.nanoTime()
            tx.verbindung.commit()
            val t6 = System.nanoTime()
            zeiten.abschluss = mikro(t4, t6)
            zeiten.abschlussCommit = mikro(t5, t6)
        }
        zeiten.ende = epocheMikro()
        messungen.add(zeiten)
    }

    /**
     * Zaehlt Auftraege, deren Uebernahme eine zweite Sitzung vor der Verarbeitung nicht als festgeschrieben sieht
     * (SPEC-004 b)).
     */
    private fun sichtbarkeitPruefen(auftrag: Auftrag) {
        val stand = lese.lesen(
            "SELECT status, attempts, lease_version FROM auftrag WHERE tenant_id = ? AND job_id = ?",
            MANDANT, auftrag.jobId,
        ) { Triple(it.getString(1), it.getInt(2), it.getLong(3)) }.single()
        if (stand != Triple("IN_PROGRESS", 1, auftrag.leaseVersion)) unsichtbar++
    }

    /**
     * Mehrere faellige Auftraege in einer Transaktion: `due` mit `limit`, danach je Auftrag ein Compare-and-Set auf
     * die `leaseVersion` (SPEC-441 Nr. 6).
     */
    private fun uebernehmenBuendel(hoechstens: Int): List<Auftrag> {
        mandantSperren()
        val faellig = tx.lesen(
            "SELECT job_id, object_id, causes, lease_version FROM auftrag " +
                "WHERE tenant_id = ? AND status = 'PENDING' AND next_run_at <= now() " +
                "ORDER BY job_id FOR UPDATE SKIP LOCKED LIMIT ?",
            MANDANT, hoechstens,
        ) { Auftrag(it.getLong(1), it.getLong(2), it.getString(3), it.getLong(4)) }
        return faellig.map { auftrag ->
            val getroffen = tx.schreiben(
                "UPDATE auftrag SET status = 'IN_PROGRESS', attempts = attempts + 1, " +
                    "lease_version = lease_version + 1, lease_until = now() + interval '60 seconds' " +
                    "WHERE tenant_id = ? AND job_id = ? AND lease_version = ?",
                MANDANT, auftrag.jobId, auftrag.leaseVersion,
            )
            check(getroffen == 1)
            Auftrag(auftrag.jobId, auftrag.objectId, auftrag.causes, auftrag.leaseVersion + 1)
        }
    }

    private fun asynchron(lauf: Lauf) {
        if (lauf.form == "async") tx.rufen("SET LOCAL synchronous_commit TO off")
    }

    /** Geteilte Sperre auf den Rechtezaehler fuer Uebernahme und Abschluss; liefert die Wartezeit. */
    private fun zaehlerNeben(lauf: Lauf): Long {
        if (!lauf.nebensperre) return 0
        val t0 = System.nanoTime()
        tx.rufen("SELECT pg_advisory_xact_lock_shared(?)", ZAEHLERSPERRE)
        val t1 = System.nanoTime()
        tx.lesen("SELECT revision FROM rechtezaehler WHERE tenant_id = ?", MANDANT) { it.getLong(1) }
        return mikro(t0, t1)
    }

    private fun mandantSperren() {
        val status = tx.lesen("SELECT status FROM mandant WHERE tenant_id = ? FOR SHARE", MANDANT) { it.getString(1) }
        check(status.single() == "ACTIVE")
    }

    /** PENDING nach IN_PROGRESS mit Lease; `attempts` steigt im Commit der Uebernahme (SPEC-004 b)). */
    private fun uebernehmen(): Auftrag? {
        mandantSperren()
        return tx.lesen(
            """
            UPDATE auftrag SET status = 'IN_PROGRESS', attempts = attempts + 1, lease_version = lease_version + 1,
                   lease_until = now() + interval '60 seconds'
             WHERE tenant_id = ? AND job_id = (
                   SELECT job_id FROM auftrag
                    WHERE tenant_id = ? AND status = 'PENDING' AND next_run_at <= now()
                    ORDER BY job_id FOR UPDATE SKIP LOCKED LIMIT 1)
            RETURNING job_id, object_id, causes, lease_version
            """,
            MANDANT, MANDANT,
        ) { Auftrag(it.getLong(1), it.getLong(2), it.getString(3), it.getLong(4)) }.firstOrNull()
    }

    private fun objekt(sql: Sql, id: Long): Pair<Long, String> = sql.lesen(
        "SELECT version, attribute::text FROM objekt WHERE tenant_id = ? AND id = ?", MANDANT, id,
    ) { it.getLong(1) to it.getString(2) }.single()

    private fun ziele(sql: Sql, quelle: Long, typ: String, hoechstens: Int): LongArray = sql.lesen(
        "SELECT ziel FROM relation WHERE tenant_id = ? AND quelle = ? AND typ = ? ORDER BY id LIMIT ?",
        MANDANT, quelle, typ, hoechstens,
    ) { it.getLong(1) }.toLongArray()

    private fun stufe(attribute: String): Long =
        attribute.substringAfter("\"stufe\": ").takeWhile { it.isDigit() }.toLong()

    /** Der berechnete Wert: Summe der Stufen der ersten `k` Gruppen, jede einzeln gelesen. */
    private fun berechnen(sql: Sql, objectId: Long, k: Int): Long {
        var summe = 0L
        for (gruppe in ziele(sql, objectId, "memberOf", k)) summe += stufe(objekt(sql, gruppe).second)
        return summe
    }

    private fun auswerten(lauf: Lauf, auftrag: Auftrag): Ergebnis {
        val (version, _) = objekt(lese, auftrag.objectId)
        val wert = berechnen(lese, auftrag.objectId, lauf.k)
        val t0 = System.nanoTime()
        Rechenlast.last(lauf.cpuUs)
        return Ergebnis(version, wert, System.nanoTime() - t0)
    }

    private fun zurueckschreiben(lauf: Lauf, auftrag: Auftrag, ergebnis: Ergebnis, zeiten: Zeiten): Boolean {
        val t0 = System.nanoTime()
        if (lauf.relevant) {
            tx.rufen("SELECT pg_advisory_xact_lock(?)", ZAEHLERSPERRE)
        } else {
            tx.rufen("SELECT pg_advisory_xact_lock_shared(?)", ZAEHLERSPERRE)
        }
        val gesperrt = System.nanoTime()
        zaehler(lauf)
        mandantSperren()
        leasePruefen(auftrag)
        val version = tx.lesen(
            "SELECT version FROM objekt WHERE tenant_id = ? AND id = ? FOR UPDATE", MANDANT, auftrag.objectId,
        ) { it.getLong(1) }.single()
        if (version != ergebnis.version) {
            tx.verbindung.rollback()
            return false
        }
        val vermerkt = tx.lesen(
            "SELECT 1 FROM vermerk WHERE tenant_id = ? AND object_id = ? AND attribute_id = 'wert'",
            MANDANT, auftrag.objectId,
        ) { it.getInt(1) }
        check(vermerkt.isEmpty())
        val p0 = System.nanoTime()
        vorteilePruefen(lauf, auftrag, ergebnis.wert)
        zeiten.pruefung = mikro(p0, System.nanoTime())

        val getroffen = tx.schreiben(
            "UPDATE objekt SET version = version + 1, attribute = attribute || jsonb_build_object('wert', ?) " +
                "WHERE tenant_id = ? AND id = ? AND version = ?",
            ergebnis.wert, MANDANT, auftrag.objectId, ergebnis.version,
        )
        check(getroffen == 1)
        val eventId = UUID.randomUUID()
        val neu = ergebnis.version + 1
        tx.schreiben(
            "INSERT INTO outbox (tenant_id, event_id, job_id, nutzlast, causes) VALUES (?, ?, ?, ?, ?)",
            MANDANT, eventId, auftrag.jobId,
            """{"type":"ObjectChanged.v2","objectId":${auftrag.objectId},"version":$neu}""", auftrag.causes,
        )
        if (lauf.form == "zwei" || lauf.form == "ohne-commit") abschliessen(auftrag)
        anhaengen(auftrag, neu, zeiten)
        val c0 = System.nanoTime()
        tx.verbindung.commit()
        val c1 = System.nanoTime()
        zeiten.zaehlerWarten = mikro(t0, gesperrt)
        zeiten.abZaehler = mikro(gesperrt, c1)
        zeiten.schreib = mikro(t0, c1)
        zeiten.schreibCommit = mikro(c0, c1)
        zeiten.seriell = mikro(zeiten.kopfErhaltenNanos, c1)
        return true
    }

    private fun zaehler(lauf: Lauf) {
        val text = if (lauf.relevant) {
            "UPDATE rechtezaehler SET revision = revision + 1 WHERE tenant_id = ? RETURNING revision"
        } else {
            "SELECT revision FROM rechtezaehler WHERE tenant_id = ?"
        }
        tx.lesen(text, MANDANT) { it.getLong(1) }
    }

    private fun leasePruefen(auftrag: Auftrag) {
        val stand = tx.lesen(
            "SELECT status, lease_version FROM auftrag WHERE tenant_id = ? AND job_id = ? FOR UPDATE",
            MANDANT, auftrag.jobId,
        ) { it.getString(1) to it.getLong(2) }.single()
        check(stand.first == "IN_PROGRESS" && stand.second == auftrag.leaseVersion)
    }

    /**
     * Nachbildung der Pruefung auf eigene Vorteile beim Zurueckschreiben (SPEC-004 h), SPEC-404): Urheber des
     * Auftrags und offene Urheber, deren Identitaeten, Filter ohne Objektsuche; bei rechterelevantem Wert je
     * Identitaet Zuweisungen, Vorgemerktes, der Weg vom Objekt ueber zwei Schritte, die Identitaet selbst, ein
     * Vorabwert im Speicher und eine Auswertung vorher und nachher.
     */
    private fun vorteilePruefen(lauf: Lauf, auftrag: Auftrag, wert: Long) {
        val urheber = LinkedHashSet<String>()
        urheber.addAll(auftrag.causes.split(','))
        tx.lesen(
            "SELECT causes FROM offene_ursache WHERE tenant_id = ? AND object_id = ?", MANDANT, auftrag.objectId,
        ) { it.getString(1) }.forEach { urheber.addAll(it.split(',')) }
        val identitaeten = tx.lesen(
            "SELECT identity_id FROM principal_identitaet WHERE tenant_id = ? AND principal = ANY(?)",
            MANDANT, urheber.toList(),
        ) { it.getLong(1) }
        if (lauf.innenUs > 0) Rechenlast.last(lauf.innenUs)
        if (!lauf.relevant) return
        for (identitaet in identitaeten) {
            val zuweisungen = ziele(tx, identitaet, "zuweisung", 1000)
            var summe = 0L
            for (rolle in zuweisungen.take(lauf.n)) summe += objekt(tx, rolle).second.length.toLong()
            val vorgemerkt = ziele(tx, identitaet, "vorgemerkt", 1000)
            val gruppen = ziele(tx, auftrag.objectId, "memberOf", lauf.k)
            val verantwortliche = tx.lesen(
                "SELECT ziel FROM relation WHERE tenant_id = ? AND quelle = ANY(?) AND typ = 'owner'",
                MANDANT, gruppen,
            ) { it.getLong(1) }
            val selbst = objekt(tx, identitaet).second.length.toLong()
            val vorab = berechnen(tx, auftrag.objectId, lauf.vk)
            val umgebung = longArrayOf(summe, vorgemerkt.size.toLong(), selbst, vorab, wert, zuweisungen.size.toLong())
            val vorher = regelVorher.wert(umgebung)
            val nachher = regelNachher.wert(umgebung)
            befund = vorher + nachher + if (identitaet in verantwortliche) 1 else 0
        }
    }

    /** Haengt das Ereignis an die Kette: Kopf sperren, Hash bilden, Ereignis und Kopf schreiben. */
    private fun anhaengen(auftrag: Auftrag, version: Long, zeiten: Zeiten) {
        val t0 = System.nanoTime()
        val (sequence, vorgaenger) = tx.lesen(
            "SELECT sequence, hash FROM kettenkopf WHERE tenant_id = ? FOR UPDATE", MANDANT,
        ) { it.getLong(1) to it.getBytes(2) }.single()
        val t1 = System.nanoTime()
        val inhalt = """{"tenantId":"$MANDANT","auditId":"${UUID.randomUUID()}",""" +
            """"actor":{"issuer":"system","principalId":"recalculation"},"action":"OBJECT_UPDATE",""" +
            """"objectRef":{"kind":"OBJECT","typeId":"identity","id":${auftrag.objectId},"version":$version},""" +
            """"occurredAt":"${Instant.now()}","correlationId":"${UUID.randomUUID()}","outcome":"EXECUTED",""" +
            """"rulePackageId":"paket-1","rulePackageVersion":"1"}"""
        sha.update(inhalt.toByteArray(Charsets.UTF_8))
        val hash = sha.digest(vorgaenger)
        tx.schreiben(
            "INSERT INTO audit_event (tenant_id, sequence, job_id, inhalt, previous_hash, event_hash) " +
                "VALUES (?, ?, ?, ?, ?, ?)",
            MANDANT, sequence + 1, auftrag.jobId, inhalt, vorgaenger, hash,
        )
        tx.schreiben("UPDATE kettenkopf SET sequence = ?, hash = ? WHERE tenant_id = ?", sequence + 1, hash, MANDANT)
        zeiten.kopfWarten = mikro(t0, t1)
        zeiten.kopfErhaltenNanos = t1
    }

    /** IN_PROGRESS nach COMPLETED und Austragen aus den offenen Urhebern (SPEC-386 Nr. 8 e)). */
    private fun abschliessen(auftrag: Auftrag) {
        tx.schreiben(
            "UPDATE auftrag SET status = 'COMPLETED', lease_until = NULL WHERE tenant_id = ? AND job_id = ?",
            MANDANT, auftrag.jobId,
        )
        tx.schreiben(
            "UPDATE offene_ursache SET jobs = array_remove(jobs, ?) WHERE tenant_id = ? AND object_id = ?",
            auftrag.jobId, MANDANT, auftrag.objectId,
        )
        tx.schreiben(
            "DELETE FROM offene_ursache WHERE tenant_id = ? AND object_id = ? AND jobs = '{}'",
            MANDANT, auftrag.objectId,
        )
    }
}
