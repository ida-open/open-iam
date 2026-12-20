package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.CounterMode
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager

internal class Gegenprobe(private val url: (String) -> String) {
    fun pruefen(p: Messprofil, bestand: String, db: String, anzahl: Int): Int {
        val vor = DriverManager.getConnection(url(bestand)).use { Pruefung.stand(it, p) }
        val faelle = faelle(p)
        val daten = DriverManager.getConnection(url(db)).use { v ->
            v.autoCommit = false
            faelle.map { fall ->
                try {
                    fall.sql?.let { sql -> v.createStatement().use { it.executeUpdate(sql) } }
                    val befunde = Pruefung.pruefen(v, anzahl, p, vor).befunde
                    val passt = fall.erwartet?.let { e -> befunde.any { it.startsWith(e) } } ?: befunde.isEmpty()
                    melden(fall.name, passt, befunde.toString())
                } finally {
                    v.rollback()
                }
            }
        }
        val alle = daten + if (p == Messprofil.A) messaufbau() else emptyList()
        println("GEGENPROBE profil=$p richtig=${alle.count { it }}/${alle.size}")
        return if (alle.all { it }) 0 else 1
    }

    private fun faelle(p: Messprofil): List<Fall> {
        val objekt = "(SELECT id FROM ${p.tabelle} ORDER BY id LIMIT 1)"
        val job = "(SELECT job_id FROM blf_recalculation_job WHERE object_id = $objekt)"
        val schreiben = "OBJECT_UPDATE"
        val falscherWert = if (p == Messprofil.B) "to_jsonb('falsch'::text)" else "'falsch'"
        val mitte = "(SELECT max(sequence) / 2 FROM blf_audit)"
        val anderer = CauseSetCodec.write(CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(p.urheber.copy(principalId = "anderer"))))
        return listOf(
            Fall("unverändert", null, null),
            Fall("falscher Wert", "UPDATE ${p.tabelle} SET ${p.spaltenpraefix}x_display_name = $falscherWert WHERE id = $objekt",
                "ergebnisabweichung="),
            Fall("zweite wirksame Version", "UPDATE ${p.tabelle} SET version = 3 WHERE id = $objekt", "version_nicht_2="),
            Fall("falsche Historienversion", "UPDATE ${p.historie} SET version = 3 WHERE id = $objekt AND version = 2",
                "historie_nicht_1_2="),
            Fall("vollständig fehlende Historie", "DELETE FROM ${p.historie} WHERE id = $objekt", "historie_nicht_1_2="),
            Fall("doppeltes Audit zum Auftrag", "UPDATE blf_audit SET correlation_id = $job::text " +
                "WHERE action = 'OBJECT_CREATE' AND object_id = $objekt::text", "zurueckschreiben_nicht_1="),
            Fall("fehlendes Zurückschreib-Audit", "DELETE FROM blf_audit WHERE action = '$schreiben' " +
                "AND correlation_id = $job::text", "ohne_ereignis_des_zurueckschreibens="),
            Fall("falsch markiertes Audit", "UPDATE blf_audit SET object_version = 3, rule_package_version = '0.0.0' " +
                "WHERE correlation_id = $job::text", "zurueckschreiben_auditinhalt="),
            Fall("falsches Rechte-Audit", "UPDATE blf_audit SET payload = " + if (p == Messprofil.B) {
                "'{}' WHERE correlation_id = $job::text"
            } else {
                """'{"rightsChange":{"attributeIds":["x_display_name"],"relationTypeIds":[]}}' WHERE correlation_id = $job::text"""
            }, "zurueckschreiben_auditinhalt="),
            Fall("offener Auftrag", "UPDATE blf_recalculation_job SET status = 'PENDING' WHERE object_id = $objekt", "restbestand="),
            Fall("fehlender Auftrag", "DELETE FROM blf_recalculation_job WHERE object_id = $objekt", "auftraege="),
            Fall("abweichende Outbox-Urheber", "UPDATE blf_outbox SET causes = '$anderer' WHERE aggregate_id = $objekt",
                "outbox_nicht_1_2="),
            Fall("falsche Ursachenversion", "UPDATE blf_recalculation_job SET cause_version = 2 WHERE object_id = $objekt",
                "auftrag_ursprung_oder_stand="),
            Fall("fehlendes Objekt", "DELETE FROM ${p.tabelle} WHERE id = $objekt", "objekte="),
            Fall("verändertes Kettenglied", "UPDATE blf_audit SET correlation_id = 'x' WHERE sequence = $mitte", "kette_hash_bei="),
            Fall("fehlendes Kettenglied", "DELETE FROM blf_audit WHERE sequence = $mitte", "kette_sequenz="),
            Fall("falscher Auditkopf", "UPDATE blf_audit_head SET event_hash = 'x'", "kettenkopf="),
            Fall("fehlende Outbox-Zeile", "DELETE FROM blf_outbox WHERE ctid = (SELECT ctid FROM blf_outbox LIMIT 1)",
                "outbox_nicht_1_2="),
            Fall("falscher Rechtezähler", "UPDATE blf_policy_revision SET revision = revision + 1", "rechte_delta="),
        )
    }

    private fun messaufbau(): List<Boolean> {
        val signal = Files.createTempDirectory("messfehler").toFile()
        return try {
            endproben(signal) + matrixproben() + markerproben()
        } finally {
            signal.deleteRecursively()
        }
    }

    private fun endproben(signal: File): List<Boolean> {
        val lauf = Lauf(Messprofil.A, 1, 1, 2, "lauf", signal)
        val meldung = File(signal, "fertig-1")
        meldung.writeText("verarbeitet=0\nfehler=java.lang.IllegalStateException: Probe\ngrundeinstellung=-\n")
        val worker = runCatching { abschluss(lauf, null) }.exceptionOrNull()?.message.orEmpty()
        meldung.writeText("verarbeitet=1\nfehler=-\ngrundeinstellung=faeden=1\n")
        val abbruch = runCatching { abschluss(lauf, "Zeitgrenze mit laufenden Aufträgen") }.exceptionOrNull()?.message.orEmpty()
        meldung.writeText("verarbeitet=1\nfehler=-\n")
        val unvollstaendig = runCatching { abschluss(lauf, null) }.exceptionOrNull()?.message.orEmpty()
        meldung.delete()
        return listOf(
            melden("Workerfehler über fertig-Datei bei null Commits", "IllegalStateException: Probe" in worker, worker),
            melden("Abbruch bei Teilfortschritt", "Zeitgrenze" in abbruch, abbruch),
            melden("unvollständige Endmeldung", "Ungültige Endmeldung" in unvollstaendig, unvollstaendig),
            melden("fehlende Endmeldung", runCatching { abschluss(lauf, null) }.isFailure, meldung.name),
        )
    }

    private fun matrixproben(): List<Boolean> {
        val a = Laufergebnis(Messprofil.A, 1, 1, 2, 20, "a".repeat(64), "PASS", 0, 4, 2.0, 3.0, 2.0, 2.0, 0, 0)
        val b = a.copy(profil = Messprofil.B, dauer = 40, rechteSeriell = 10, digest = "b".repeat(64))
        val matrix = listOf(a, a.copy(replikate = 2, dauer = 10), b, b.copy(replikate = 2, dauer = 50))
        val korrekt = Messauswertung.auswerten(matrix, 2, 1) {} == 0
        val quote = Messauswertung.auswerten(matrix.map { if (it.profil == Messprofil.A) it.copy(dauer = 20) else it }, 2, 1) {} == 1
        val digest = Messauswertung.auswerten(matrix.dropLast(1) + matrix.last().copy(digest = "c".repeat(64)), 2, 1) {} == 1
        val ohneCommits = Messauswertung.auswerten(matrix.map {
            if (it.profil == Messprofil.A && it.replikate == 1) it.copy(dauer = 0, urteil = "FAIL") else it
        }, 2, 1) {} == 1
        val fehlend = runCatching { Messauswertung.auswerten(matrix.dropLast(1), 2, 1) {} }.isFailure
        return listOf(
            melden("korrekte Matrix mit B ohne Ziel", korrekt, ""),
            melden("zu geringe A-Quote", quote, ""),
            melden("abweichender Ergebnisdigest", digest, ""),
            melden("fachlicher Befund ohne Schreib-Commits", ohneCommits, ""),
            melden("fehlende Rasterzelle", fehlend, ""),
        )
    }

    private fun markerproben(): List<Boolean> {
        val tx = Ausleihe(1).apply {
            erhalten = 2
            rechteModus = CounterMode.ADVANCE
            rechteAngefragt = 3
            rechteErhalten = 4
            kopfAngefragt = 5
            kopfErhalten = 6
            commitBeginn = 7
            commitEnde = 8
            geschlossen = 9
        }
        val vollstaendig = tx.markerVollstaendig(CounterMode.ADVANCE)
        val falsch = !tx.markerVollstaendig(CounterMode.SHARED)
        tx.kopfErhalten = 0
        return listOf(melden("falscher Modus", vollstaendig && falsch, ""),
            melden("fehlender Kettenkopf-Marker", !tx.markerVollstaendig(CounterMode.ADVANCE), ""))
    }

    private fun melden(name: String, passt: Boolean, befunde: String): Boolean {
        println("GEGENPROBE $name: ${if (passt) "richtig" else "FALSCH"} $befunde")
        return passt
    }

    private data class Fall(val name: String, val sql: String?, val erwartet: String?)
}
