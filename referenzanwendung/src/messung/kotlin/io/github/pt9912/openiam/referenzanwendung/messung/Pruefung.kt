package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.sql.Connection
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/** Ergebnis der Prüfung eines Laufs; `ok` heißt: keine Befunde. */
class Pruefergebnis(
    val befunde: List<String>,
    val restbestand: Int,
    val mehrfachUebernommen: Int,
    val ergebnisDigest: String,
    val kettenglieder: Int,
) {
    val ok: Boolean get() = befunde.isEmpty()
}

/**
 * Prüft den Stand nach einem Lauf mit [anzahl] Aufträgen in dem einen Mandanten der Datenbank, über [verbindung] und
 * ohne Code des Produkts außer der Hash-Bildung der Kette ([ChainedAuditWriter.eventHash]). Befund ist:
 * - ein Auftrag, der nicht `COMPLETED` ist, oder eine andere Zahl von Aufträgen (Restbestand);
 * - ein `x_display_name`, der nicht `trim(x_given_name) + " " + trim(x_family_name)` ist (Ergebnisabweichung);
 * - eine Identität mit anderer Version als 2, anderer Zahl von Historienzeilen als 2 oder anderer Zahl von
 *   Ereignissen des Zurückschreibens als 1 (doppelte oder fehlende wirksame Änderung);
 * - eine Kette, deren Glied nicht an seinen Vorgänger anschließt, deren Hash nicht stimmt oder deren Kopf nicht auf
 *   das letzte Glied zeigt;
 * - eine andere Zahl von Outbox-Einträgen als zwei je Identität (Anlage und Zurückschreiben).
 *
 * Kein Befund ist ein Auftrag mit mehr als einem Versuch; [Pruefergebnis.mehrfachUebernommen] zählt sie.
 */
object Pruefung {
    fun pruefen(verbindung: Connection, anzahl: Int): Pruefergebnis {
        val befunde = mutableListOf<String>()
        val mandant = abfragen(verbindung, "SELECT tenant_id FROM blf_tenant") { it.getString(1) }.single()

        val status = abfragen(verbindung, "SELECT status, count(*) FROM blf_recalculation_job WHERE tenant_id = ? GROUP BY status", mandant) {
            it.getString(1) to it.getInt(2)
        }.toMap()
        val auftraege = status.values.sum()
        val restbestand = auftraege - (status["COMPLETED"] ?: 0)
        if (auftraege != anzahl) befunde += "auftraege=$auftraege statt $anzahl"
        if (restbestand != 0) befunde += "restbestand=$restbestand $status"
        val mehrfach = abfragen(verbindung, "SELECT count(*) FROM blf_recalculation_job WHERE tenant_id = ? AND attempts > 1", mandant) {
            it.getInt(1)
        }.single()

        val identitaeten = abfragen(
            verbindung,
            "SELECT id, x_given_name, x_family_name, x_display_name, version FROM obj_identity WHERE tenant_id = ? ORDER BY id",
            mandant,
        ) { Identitaet(it.getObject(1, UUID::class.java), it.getString(2), it.getString(3), it.getString(4), it.getLong(5)) }
        if (identitaeten.size != anzahl) befunde += "identitaeten=${identitaeten.size} statt $anzahl"
        val falsch = identitaeten.count { it.anzeigename != "${it.vorname.trim()} ${it.familienname.trim()}" }
        if (falsch != 0) befunde += "ergebnisabweichung=$falsch"
        val versionen = identitaeten.groupingBy { it.version }.eachCount().filterKeys { it != 2L }
        if (versionen.isNotEmpty()) befunde += "version_nicht_2=$versionen"
        val digest = Sha256.hex(identitaeten.joinToString("") { "${it.id}|${it.anzeigename}|${it.version}\n" })

        val historie = abfragen(
            verbindung,
            "SELECT count(*) FROM (SELECT id FROM obj_identity_history WHERE tenant_id = ? GROUP BY id HAVING count(*) <> 2) h",
            mandant,
        ) { it.getInt(1) }.single()
        if (historie != 0) befunde += "historie_nicht_2=$historie"

        val zurueckgeschrieben = abfragen(
            verbindung,
            "SELECT object_id, count(*) FROM blf_audit WHERE tenant_id = ? AND rule_package_id IS NOT NULL GROUP BY object_id",
            mandant,
        ) { it.getString(1) to it.getInt(2) }
        val mehrfachGeschrieben = zurueckgeschrieben.count { it.second != 1 }
        if (mehrfachGeschrieben != 0) befunde += "zurueckschreiben_nicht_1=$mehrfachGeschrieben"
        val ohneEreignis = identitaeten.map { it.id.toString() }.toSet() - zurueckgeschrieben.map { it.first }.toSet()
        if (ohneEreignis.isNotEmpty()) befunde += "ohne_ereignis_des_zurueckschreibens=${ohneEreignis.size}"

        val kette = kette(verbindung, mandant)
        befunde += kette.second
        val outbox = abfragen(verbindung, "SELECT count(*) FROM blf_outbox WHERE tenant_id = ?", mandant) { it.getInt(1) }.single()
        if (outbox != 2 * anzahl) befunde += "outbox=$outbox statt ${2 * anzahl}"

        return Pruefergebnis(befunde, restbestand, mehrfach, digest.take(16), kette.first)
    }

    private fun auditEntwurf(zeilen: ResultSet, mandant: String): AuditEventDraft {
        val version = zeilen.getLong(8).takeUnless { zeilen.wasNull() }
        val kopf = AuditJson.StoredHeader(
            TenantId(mandant), null, zeilen.getObject(1, UUID::class.java), zeilen.getString(4),
            Instant.parse(zeilen.getString(9)), zeilen.getString(10), zeilen.getString(11),
        )
        val inhalt = AuditJson.InstallationPayload(
            Actor(zeilen.getString(2), zeilen.getString(3)),
            ObjectRef(zeilen.getString(5), zeilen.getString(6), zeilen.getString(7), version),
            zeilen.getString(12), zeilen.getString(13), zeilen.getString(14),
            AuditJson.readGovernance(zeilen.getString(18)), AuditJson.readDrift(zeilen.getString(19)), null,
        )
        return AuditJson.readTenantDraft(kopf, inhalt, zeilen.getString(20))
    }

    /** Rechnet die Kette des Mandanten nach (SPEC-249): Wurzel, Anschluss, jeder Hash und der Kopf. */
    private fun kette(verbindung: Connection, mandant: String): Pair<Int, List<String>> {
        var vorgaenger = Sha256.hex(mandant)
        var erwartet = 1L
        val befunde = mutableListOf<String>()
        verbindung.prepareStatement(
            "SELECT audit_id, actor_issuer, actor_principal_id, action, object_kind, object_type_id, object_id, " +
                "object_version, occurred_at, correlation_id, outcome, reason_code, rule_package_id, rule_package_version, " +
                "previous_hash, event_hash, sequence, governance, drift, payload FROM blf_audit WHERE tenant_id = ? ORDER BY sequence",
        ).use { anweisung ->
            anweisung.setString(1, mandant)
            anweisung.fetchSize = 1000
            anweisung.executeQuery().use { zeilen ->
                while (zeilen.next()) {
                    val entwurf = auditEntwurf(zeilen, mandant)
                    val sequenz = zeilen.getLong(17)
                    if (sequenz != erwartet && befunde.size < 3) befunde += "kette_sequenz=$sequenz statt $erwartet"
                    if (zeilen.getString(15) != vorgaenger && befunde.size < 3) befunde += "kette_anschluss_bei=$sequenz"
                    if (ChainedAuditWriter.eventHash(entwurf, zeilen.getString(15)) != zeilen.getString(16) && befunde.size < 3) {
                        befunde += "kette_hash_bei=$sequenz"
                    }
                    vorgaenger = zeilen.getString(16)
                    erwartet = sequenz + 1
                }
            }
        }
        val kopf = abfragen(verbindung, "SELECT sequence, event_hash FROM blf_audit_head WHERE tenant_id = ?", mandant) {
            it.getLong(1) to it.getString(2)
        }.single()
        if (kopf != ((erwartet - 1) to vorgaenger)) befunde += "kettenkopf=${kopf.first}"
        return (erwartet - 1).toInt() to befunde
    }

    private class Identitaet(val id: UUID, val vorname: String, val familienname: String, val anzeigename: String?, val version: Long)

    fun <T> abfragen(verbindung: Connection, sql: String, vararg werte: Any, lesen: (ResultSet) -> T): List<T> =
        verbindung.prepareStatement(sql).use { anweisung ->
            werte.forEachIndexed { index, wert -> anweisung.setObject(index + 1, wert) }
            anweisung.executeQuery().use { zeilen -> buildList { while (zeilen.next()) add(lesen(zeilen)) } }
        }
}
