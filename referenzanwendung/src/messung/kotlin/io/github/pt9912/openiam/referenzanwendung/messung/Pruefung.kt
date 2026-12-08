package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.sql.Connection
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

internal data class Pruefergebnis(
    val befunde: List<String>,
    val restbestand: Int,
    val mehrfachUebernommen: Int,
    val ergebnisDigest: String,
    val kettenglieder: Int,
    val rechteRevision: Long,
)

internal data class Messstand(val rechtsrevision: Long, val pakete: List<Paketmessstand>)

internal data class Paketmessstand(val paket: String, val version: String, val digest: String)

internal object Pruefung {
    private const val MANDANT = "t-messung"

    fun stand(v: Connection, profil: Messprofil): Messstand {
        val pakete = abfragen(v,
            "SELECT package_id, active_version, active_digest FROM blf_rule_package_state " +
                "WHERE tenant_id = ? AND active_digest IS NOT NULL ORDER BY package_id", MANDANT,
        ) { Paketmessstand(it.getString(1), it.getString(2), it.getString(3)) }
        check(pakete.map { it.paket }.toSet() == setOfNotNull(profil.regel, profil.modell)) {
            "Wirksame Pakete in Profil ${profil.name}: $pakete"
        }
        check(pakete.all { it.version.isNotBlank() && it.digest.matches(Regex("sha256:[0-9a-f]{64}")) })
        return Messstand(revision(v), pakete)
    }

    private fun revision(v: Connection) = abfragen(v,
        "SELECT revision FROM blf_policy_revision WHERE tenant_id = ?", MANDANT,
    ) { it.getLong(1) }.single()

    fun pruefen(v: Connection, anzahl: Int, profil: Messprofil, vor: Messstand): Pruefergebnis {
        val befunde = mutableListOf<String>()
        val objekte = objekte(v, profil)
        val ids = objekte.mapTo(mutableSetOf()) { it.id }
        val regel = vor.pakete.single { it.paket == profil.regel }
        val auftraege = auftraege(v, regel, profil, ids, befunde)
        val rest = auftraege.count { it.status != "COMPLETED" }
        befunde.zaehlen("auftraege", auftraege.size, anzahl)
        befunde.zaehlen("restbestand", rest, 0)
        befunde.zaehlen("objekte", objekte.size, anzahl)
        befunde.zaehlen("ergebnisabweichung", objekte.count { it.anzeige != it.berechnung() }, 0)
        befunde.zaehlen("version_nicht_2", objekte.count { it.version != 2L }, 0)
        befunde.zaehlen("historie_nicht_1_2", abweichendeHistorien(v, profil, ids), 0)
        befunde.zaehlen("outbox_nicht_1_2", abweichendeOutbox(v, ids), 0)
        val idsDerAuftraege = auftraege.associate { it.id to it.objektId }
        val audit = pruefeKette(v, profil, regel, idsDerAuftraege, befunde)
        befunde.zaehlen("offene_ursachen", abfragen(v,
            "SELECT count(*) FROM blf_open_input_cause WHERE tenant_id = ?", MANDANT,
        ) { it.getInt(1) }.single(), 0)
        val nach = stand(v, profil)
        if (nach.pakete != vor.pakete) befunde += "paketstand_geaendert"
        val erwartet = profil.rechteDelta(anzahl)
        val delta = nach.rechtsrevision - vor.rechtsrevision
        if (delta != erwartet) befunde += "rechte_delta=$delta statt $erwartet"
        val digest = Sha256.hex(objekte.joinToString("") { "${it.id}|${it.anzeige}|${it.version}\n" })
        return Pruefergebnis(befunde, rest, auftraege.count { it.versuche > 1 }, digest, audit, nach.rechtsrevision)
    }

    private data class Messobjekt(val id: String, val vorname: String?, val familie: String?, val anzeige: String?, val version: Long) {
        fun berechnung(): String? = if (vorname == null || familie == null) null else "${vorname.trim()} ${familie.trim()}"
    }

    private fun objekte(v: Connection, p: Messprofil): List<Messobjekt> {
        val prefix = p.spaltenpraefix
        return abfragen(v, "SELECT id, ${prefix}x_given_name, ${prefix}x_family_name, ${prefix}x_display_name, version " +
            "FROM ${p.tabelle} WHERE tenant_id = ? ORDER BY id", MANDANT,
        ) { Messobjekt(it.getObject(1, UUID::class.java).toString(), it.getString(2), it.getString(3), it.getString(4), it.getLong(5)) }
    }

    private data class Messauftrag(val id: String, val objektId: String, val status: String, val versuche: Int)

    private fun auftraege(
        v: Connection, regel: Paketmessstand, profil: Messprofil, objekte: Set<String>, befunde: MutableList<String>,
    ): List<Messauftrag> {
        var falsch = 0
        val auftraege = abfragen(v, "SELECT job_id, object_id, status, attempts, type_id, cause_id, cause_version, causes, " +
            "rule_package_id, rule_package_version FROM blf_recalculation_job WHERE tenant_id = ?", MANDANT,
        ) { row ->
            val objektId = row.getString(2)
            val causes = CauseSetCodec.read(row.getString(8))
            if (row.getString(5) != profil.typ || row.getString(6) != objektId || row.getLong(7) != 1L ||
                causes.unknown || causes.origins != setOf(CauseOrigin.COMMAND) || causes.actors.size != 1 ||
                row.getString(9) != regel.paket || row.getString(10) != regel.version
            ) falsch++
            Messauftrag(row.getString(1), objektId, row.getString(3), row.getInt(4))
        }
        befunde.zaehlen("auftrag_ursprung_oder_stand", falsch, 0)
        val gruppiert = auftraege.groupingBy { it.objektId }.eachCount()
        befunde.zaehlen("auftrag_objektbezug", (objekte + gruppiert.keys).count { it !in objekte || gruppiert[it] != 1 }, 0)
        return auftraege
    }

    private fun abweichendeHistorien(v: Connection, p: Messprofil, objekte: Set<String>): Int {
        val historie = abfragen(v, "SELECT id, version FROM ${p.historie} WHERE tenant_id = ? ORDER BY id, version", MANDANT) {
            it.getString(1) to it.getLong(2)
        }.groupBy({ it.first }, { it.second })
        return (objekte + historie.keys).count { it !in objekte || historie[it] != listOf(1L, 2L) }
    }

    private fun abweichendeOutbox(v: Connection, objekte: Set<String>): Int {
        val outbox = abfragen(v, "SELECT aggregate_id, body, type FROM blf_outbox WHERE tenant_id = ?", MANDANT) {
            val body = JsonReader.read(it.getString(2)) as Map<*, *>
            it.getString(1) to (body["aggregateVersion"] as? Long).takeIf { _ -> it.getString(3) == "ObjectChanged.v2" }
        }.groupBy({ it.first }, { it.second })
        return (objekte + outbox.keys).count { id ->
            id !in objekte || outbox[id]?.groupingBy { it }?.eachCount() != mapOf(1L to 1, 2L to 1)
        }
    }

    private fun MutableList<String>.zaehlen(kriterium: String, ist: Int, erwartet: Int) {
        if (ist != erwartet) add("$kriterium=$ist statt $erwartet")
    }

    private fun pruefeKette(
        v: Connection, p: Messprofil, regel: Paketmessstand, auftraege: Map<String, String>, befunde: MutableList<String>,
    ): Int {
        val kette = pruefeHashkette(v)
        befunde += kette.befunde
        val nachJob = kette.ereignisse.filter {
            it.correlationId in auftraege || it.action == "OBJECT_UPDATE" || it.actor.principalId == "recalculation"
        }.groupBy { it.correlationId }
        befunde.zaehlen("zurueckschreiben_nicht_1", nachJob.count { it.value.size != 1 }, 0)
        befunde.zaehlen("ohne_ereignis_des_zurueckschreibens", (auftraege.keys - nachJob.keys).size, 0)
        val erwartet = if (p == Messprofil.B) AuditRightsChange(listOf("x_display_name"), emptyList()) else null
        val falsch = nachJob.values.flatten().count { draft ->
            draft.action != "OBJECT_UPDATE" || draft.outcome != "EXECUTED" ||
                draft.objectRef != ObjectRef("OBJECT", p.typ, auftraege[draft.correlationId].orEmpty(), 2) ||
                draft.rulePackageId != regel.paket || draft.rulePackageVersion != regel.version || draft.rightsChange != erwartet
        }
        befunde.zaehlen("zurueckschreiben_auditinhalt", falsch, 0)
        return kette.ereignisse.size
    }

    private data class Kette(val ereignisse: List<AuditEventDraft>, val befunde: List<String>)

    private fun pruefeHashkette(v: Connection): Kette {
        var vorgaenger = Sha256.hex(MANDANT)
        var erwartet = 1L
        val befunde = mutableListOf<String>()
        val ereignisse = abfragen(v, "SELECT * FROM blf_audit WHERE tenant_id = ? ORDER BY sequence", MANDANT) { zeilen ->
            val entwurf = zeilen.auditEntwurf()
            val sequenz = zeilen.getLong("sequence")
            val vorher = zeilen.getString("previous_hash")
            val hash = zeilen.getString("event_hash")
            if (sequenz != erwartet && befunde.none { it.startsWith("kette_sequenz") }) befunde += "kette_sequenz=$sequenz"
            if (vorher != vorgaenger && befunde.none { it.startsWith("kette_anschluss") }) befunde += "kette_anschluss_bei=$sequenz"
            if (ChainedAuditWriter.eventHash(entwurf, vorher) != hash && befunde.none { it.startsWith("kette_hash") }) {
                befunde += "kette_hash_bei=$sequenz"
            }
            vorgaenger = hash
            erwartet = sequenz + 1
            entwurf
        }
        val kopf = abfragen(v, "SELECT sequence, event_hash FROM blf_audit_head WHERE tenant_id = ?", MANDANT) {
            it.getLong(1) to it.getString(2)
        }.singleOrNull()
        if (kopf != ((erwartet - 1) to vorgaenger)) befunde += "kettenkopf=${kopf?.first}"
        return Kette(ereignisse, befunde)
    }

    private fun ResultSet.auditEntwurf(): AuditEventDraft {
        val basis = when (val zeit = getObject("occurred_at")) {
            is Timestamp -> zeit.toInstant()
            is OffsetDateTime -> zeit.toInstant()
            is String -> Instant.parse(zeit)
            else -> error("Audit-Zeitpunkt fehlt")
        }
        val rest = getLong("occurred_at_submillis")
        check(rest in 0 until 1_000_000)
        val kopf = AuditJson.StoredHeader(TenantId(MANDANT), null, getObject("audit_id", UUID::class.java),
            getString("action"), basis.plusNanos(rest), getString("correlation_id"), getString("outcome"))
        val objekt = ObjectRef(getString("object_kind"), getString("object_type_id"), auditId("object_id"),
            getObject("object_version", Long::class.javaObjectType))
        val inhalt = AuditJson.InstallationPayload(Actor(getString("actor_issuer"), auditId("actor_principal_id")), objekt,
            getString("reason_code"), getString("rule_package_id"), getString("rule_package_version"),
            AuditJson.readGovernance(getString("governance")), AuditJson.readDrift(getString("drift")),
            AuditJson.readPolicyChange(getString("policy_change")))
        return AuditJson.readTenantDraft(kopf, inhalt, getString("payload"))
    }

    private fun ResultSet.auditId(spalte: String): String = getString(spalte).let {
        if (getBoolean("ids_are_json")) JsonReader.read(it) as String else it
    }

    fun <T> abfragen(v: Connection, sql: String, vararg werte: Any, lesen: (ResultSet) -> T): List<T> =
        v.prepareStatement(sql).use { anweisung ->
            werte.forEachIndexed { index, wert -> anweisung.setObject(index + 1, wert) }
            anweisung.executeQuery().use { zeilen -> buildList { while (zeilen.next()) add(lesen(zeilen)) } }
        }
}
