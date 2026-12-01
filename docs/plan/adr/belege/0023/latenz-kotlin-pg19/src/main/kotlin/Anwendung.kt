// Die Anwendung des Wegwerf-Prototyps: Driving Ports als HTTP, Policy aus der Datenhaltung, Prüfung auf eigene
// Vorteile, Rechtezaehler, Outbox und Audit-Kette. Sperrreihenfolge: Rechtezaehler, Mandantensatz, Schluessel der
// commandId, Objektzeilen, zuletzt der Kettenkopf (SPEC-386 Nr. 6).
package beleg

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.nio.file.Path
import java.security.MessageDigest
import java.security.PublicKey
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val ZAEHLERSPERRE = 4711L
private const val POLICY_CHANGE_CHECK_EFFORT = 100_000
private const val MODELLVERSION = "modell-1"

/** Ein abgewiesener Aufruf mit Status und Fehlerkennung. */
class Abweisung(val status: Int, val code: String) : RuntimeException(code)

class Entscheidung(val erlaubt: Boolean, val regel: String, val knoten: Int)

/** Berechtigungen, die die Anwendung Systemprincipals ohne Identitaet zuteilt (Konfiguration, kein Modell). */
private val SYSTEMPRINCIPALS = mapOf(
    "verwalter" to setOf("objekt.anlegen", "relation.anlegen", "principal.verknuepfen", "intern"),
    "pruefer" to setOf("authz.abfragen", "intern"),
)

/** Rechterelevant nach dem aktiven Modell: Wege, gelesene Werte, Eingaben des berechneten Sperrkennzeichens. */
private val RECHTERELEVANTE_ATTRIBUTE = setOf("abteilung", "gesperrt", "stufe", "zielrelevant", "kategorie")

/** Das berechnete Attribut des Modells: Sperrkennzeichen aus der Stufe. */
fun gesperrtAus(stufe: Long): Boolean = stufe == 99L

class Anwendung(schluessel: Path, private val poolGroesse: Int) {
    private val oeffentlich: PublicKey = Token.oeffentlich(schluessel)
    private val pool = Pool(poolGroesse, autoCommit = false)
    private val verbraucher = AtomicBoolean(false)
    private val zeitzone = ZoneId.of("Europe/Berlin")
    private val reihen = LinkedHashMap<String, Reihe>()

    private fun reihe(name: String): Reihe = synchronized(reihen) { reihen.getOrPut(name) { Reihe(name) } }

    fun starten() {
        val server = HttpServer.create(InetSocketAddress(8080), 512)
        server.executor = Executors.newVirtualThreadPerTaskExecutor()
        server.createContext("/") { austausch -> bedienen(austausch) }
        server.start()
        Thread.ofPlatform().daemon().start { neuberechnungSchleife() }
        println("anwendung: bereit, Pool $poolGroesse")
    }

    // -----------------------------------------------------------------------------------------------------------
    // Verteilung der Aufrufe

    private fun bedienen(a: HttpExchange) {
        val t0 = System.nanoTime()
        var art = "unbekannt"
        var status = 200
        var antwort: Any? = null
        try {
            val principal = authentisieren(a)
            reihe("authn").add(mikroSeit(t0))
            val pfad = a.requestURI.path
            val abfrage = parameter(a.requestURI.rawQuery)
            val koerper = if (a.requestMethod == "GET") null else String(a.requestBody.readAllBytes())
            val teile = pfad.trim('/').split('/')
            when {
                a.requestMethod == "POST" && pfad == "/v1/objects" -> {
                    art = "anlegen"; status = 201; antwort = anlegen(principal, Json.lesen(koerper!!).alsObjekt())
                }
                a.requestMethod == "GET" && teile.size == 3 && teile[1] == "objects" -> {
                    art = "lesen"; antwort = lesen(principal, teile[2].toLong())
                }
                a.requestMethod == "PATCH" && teile.size == 3 && teile[1] == "objects" -> {
                    val erwartet = a.requestHeaders.getFirst("If-Match")?.trim('"')?.toLong()
                        ?: throw Abweisung(428, "VERSION_REQUIRED")
                    val werte = Json.lesen(koerper!!).alsObjekt()
                    art = if (werte.keys.any { it in RECHTERELEVANTE_ATTRIBUTE }) "aendern-relevant" else "aendern-nicht"
                    antwort = aendern(principal, teile[2].toLong(), erwartet, werte, a.requestHeaders.getFirst("X-Command-Id"))
                }
                a.requestMethod == "POST" && pfad == "/v1/relations" -> {
                    art = "relation"; status = 201; antwort = relationAnlegen(principal, Json.lesen(koerper!!).alsObjekt())
                }
                a.requestMethod == "POST" && pfad == "/v1/principal-links" -> {
                    art = "verknuepfen"; status = 201; antwort = verknuepfen(principal, Json.lesen(koerper!!).alsObjekt())
                }
                a.requestMethod == "POST" && pfad == "/v1/authz/decisions" -> {
                    art = "einzel"; antwort = einzel(principal, Json.lesen(koerper!!).alsObjekt())
                }
                a.requestMethod == "POST" && pfad == "/v1/authz/decisions:batch" -> {
                    art = "stapel"; antwort = stapel(principal, Json.lesen(koerper!!).alsObjekt())
                }
                a.requestMethod == "GET" && pfad == "/v1/authz/objects" -> {
                    art = "liste-objekte"; antwort = objektliste(principal, abfrage)
                }
                a.requestMethod == "GET" && pfad == "/v1/authz/identities" -> {
                    art = "liste-identitaeten"; antwort = identitaetenliste(principal, abfrage)
                }
                pfad.startsWith("/intern/") -> {
                    if ("intern" !in (SYSTEMPRINCIPALS[principal] ?: emptySet())) throw Abweisung(403, "ACCESS_DENIED")
                    art = "intern"; antwort = intern(pfad.removePrefix("/intern/"), abfrage)
                }
                else -> throw Abweisung(404, "NOT_FOUND")
            }
        } catch (e: Abweisung) {
            status = e.status
            antwort = mapOf("code" to e.code)
        } catch (e: Exception) {
            status = 500
            antwort = mapOf("code" to "INTERNAL", "nachricht" to e.toString())
            e.printStackTrace()
        }
        val bytes = Json.schreiben(antwort).toByteArray()
        a.responseHeaders.add("Content-Type", "application/json")
        a.sendResponseHeaders(status, bytes.size.toLong())
        a.responseBody.use { it.write(bytes) }
        if (art != "intern") reihe("server:$art").add(mikroSeit(t0), status >= 400)
    }

    private fun parameter(roh: String?): Map<String, String> =
        roh?.split('&')?.filter { it.contains('=') }?.associate {
            val (k, v) = it.split('=', limit = 2)
            k to URLDecoder.decode(v, Charsets.UTF_8)
        } ?: emptyMap()

    private fun authentisieren(a: HttpExchange): String {
        val kopf = a.requestHeaders.getFirst("Authorization") ?: throw Abweisung(401, "UNAUTHENTICATED")
        return Token.pruefen(oeffentlich, kopf.removePrefix("Bearer "), Instant.now().epochSecond)
            ?: throw Abweisung(401, "UNAUTHENTICATED")
    }

    // -----------------------------------------------------------------------------------------------------------
    // Lesen aus der Datenhaltung, das die Policy braucht

    private fun identitaet(sql: Sql, principal: String): Long? = sql.lesen(
        "SELECT identity_id FROM principal_identitaet WHERE tenant_id = ?::uuid AND principal = ?", MANDANT, principal,
    ) { it.getLong(1) }.firstOrNull()

    private fun rechte(sql: Sql, i: Long): Set<String> = sql.lesen(
        "SELECT r.attribute->>'recht' FROM relation z JOIN objekt r ON r.tenant_id = z.tenant_id AND r.id = z.ziel " +
            "WHERE z.tenant_id = ?::uuid AND z.quelle = ? AND z.typ = 'zuweisung'",
        MANDANT, i,
    ) { it.getString(1) }.toSet()

    /** Gruppen der Identitaet, verschachtelt, mit Sperrkennzeichen. */
    private fun gruppen(sql: Sql, i: Long): Map<Long, Boolean> = sql.lesen(
        "WITH RECURSIVE g(id) AS (SELECT ziel FROM relation WHERE tenant_id = ?::uuid AND quelle = ? AND typ = 'mitglied' " +
            "UNION SELECT r.ziel FROM relation r JOIN g ON r.tenant_id = ?::uuid AND r.quelle = g.id AND r.typ = 'teilVon') " +
            "SELECT g.id, coalesce((o.attribute->>'gesperrt')::boolean, false) FROM g JOIN objekt o " +
            "ON o.tenant_id = ?::uuid AND o.id = g.id",
        MANDANT, i, MANDANT, MANDANT,
    ) { it.getLong(1) to it.getBoolean(2) }.toMap()

    /** Eigentuemerinnen der Einheit des Objekts und ihrer uebergeordneten Einheiten. */
    private fun eigentuemerGruppen(sql: Sql, x: Long): Set<Long> = sql.lesen(
        "WITH RECURSIVE e(id) AS (SELECT ziel FROM relation WHERE tenant_id = ?::uuid AND quelle = ? AND typ = 'gehoertZu' " +
            "UNION SELECT r.ziel FROM relation r JOIN e ON r.tenant_id = ?::uuid AND r.quelle = e.id AND r.typ = 'teilVon') " +
            "SELECT b.quelle FROM relation b WHERE b.tenant_id = ?::uuid AND b.typ = 'besitzt' AND b.ziel IN (SELECT id FROM e)",
        MANDANT, x, MANDANT, MANDANT,
    ) { it.getLong(1) }.toSet()

    private fun direkteEigentuemer(sql: Sql, x: Long): Set<Long> = sql.lesen(
        "SELECT ziel FROM relation WHERE tenant_id = ?::uuid AND quelle = ? AND typ = 'eigentuemer'", MANDANT, x,
    ) { it.getLong(1) }.toSet()

    private class Obj(val id: Long, val typ: String, val version: Long, val attribute: Map<String, Any?>)

    private fun objekt(sql: Sql, x: Long, sperren: Boolean = false): Obj? = sql.lesen(
        "SELECT id, typ, version, attribute::text FROM objekt WHERE tenant_id = ?::uuid AND id = ?" +
            if (sperren) " FOR UPDATE" else "",
        MANDANT, x,
    ) { Obj(it.getLong(1), it.getString(2), it.getLong(3), Json.lesen(it.getString(4)).alsObjekt()) }.firstOrNull()

    private fun zeitfenster(): Boolean {
        val stunde = Instant.now().atZone(zeitzone).hour
        return stunde in 6..21
    }

    // -----------------------------------------------------------------------------------------------------------
    // Policy: 20 Rollenregeln, Erlaubnisse E1 (Gruppe besitzt uebergeordnete Einheit, verschachtelte Mitgliedschaft,
    // gleiche Abteilung) und E2 (unmittelbares Eigentum, Zeitfenster), Verbote V1 (Sperrkennzeichen am Objekt) und
    // V2 (gesperrte Gruppe).

    private fun entscheiden(sql: Sql, i: Long, aktion: String, x: Obj, rechteVon: Set<String>? = null): Entscheidung {
        val rechte = rechteVon ?: rechte(sql, i)
        var knoten = rechte.size
        val gesperrt = x.attribute["gesperrt"]
        if (gesperrt != false) return Entscheidung(false, "V1", knoten + 1) // fehlt oder wahr: Verbot sicher
        when (aktion) {
            "lesen" -> return if ("lesen:${x.typ}" in rechte) Entscheidung(true, "R:lesen:${x.typ}", knoten + 2)
            else Entscheidung(false, "keine", knoten + 2)
            "aendern" -> {
                if ("objekt.aendern" !in rechte) return Entscheidung(false, "keine", knoten + 2)
                val gruppen = gruppen(sql, i)
                knoten += gruppen.size
                if (gruppen.values.any { it }) return Entscheidung(false, "V2", knoten)
                val eigentuemer = eigentuemerGruppen(sql, x.id)
                knoten += eigentuemer.size
                val abteilung = objekt(sql, i)?.attribute?.get("abteilung")
                if (eigentuemer.any { it in gruppen } && abteilung == x.attribute["abteilung"]) {
                    return Entscheidung(true, "E1", knoten + 2)
                }
                if (i in direkteEigentuemer(sql, x.id) && zeitfenster()) return Entscheidung(true, "E2", knoten + 2)
                return Entscheidung(false, "keine", knoten + 2)
            }
            else -> return Entscheidung(false, "keine", knoten)
        }
    }

    private fun erlauben(sql: Sql, principal: String, aktion: String, x: Obj): Long {
        val i = identitaet(sql, principal) ?: throw Abweisung(403, "IDENTITY_CONTEXT_MISSING")
        if (!entscheiden(sql, i, aktion, x).erlaubt) throw Abweisung(403, "ACCESS_DENIED")
        return i
    }

    private fun systemRecht(principal: String, recht: String) {
        if (recht !in (SYSTEMPRINCIPALS[principal] ?: emptySet())) throw Abweisung(403, "ACCESS_DENIED")
    }

    // -----------------------------------------------------------------------------------------------------------
    // Transaktionsrahmen: Rechtezaehler als erste Anweisung, Mandantensatz, commandId; Kette zuletzt.

    private inner class Befehl(val sql: Sql, val messung: String?) {
        private val sha = MessageDigest.getInstance("SHA-256")
        val urheber = ArrayList<String>()
        var zaehlerWarten = 0L
        var kopfWarten = 0L
        var seriell = 0L
        var commit = 0L
        private var zaehlerErhalten = 0L

        fun beginnen(exklusiv: Boolean, commandId: String?) {
            val t0 = System.nanoTime()
            if (exklusiv) {
                sql.rufen("SELECT pg_advisory_xact_lock(?)", ZAEHLERSPERRE)
                zaehlerErhalten = System.nanoTime()
                zaehlerWarten = mikroSeit(t0)
                sql.lesen("UPDATE rechtezaehler SET revision = revision + 1 WHERE tenant_id = ?::uuid RETURNING revision", MANDANT) { it.getLong(1) }
            } else {
                sql.rufen("SELECT pg_advisory_xact_lock_shared(?)", ZAEHLERSPERRE)
                zaehlerWarten = mikroSeit(t0)
                sql.lesen("SELECT revision FROM rechtezaehler WHERE tenant_id = ?::uuid", MANDANT) { it.getLong(1) }
            }
            val status = sql.lesen("SELECT status FROM mandant WHERE tenant_id = ?::uuid FOR SHARE", MANDANT) { it.getString(1) }
            if (status.singleOrNull() != "ACTIVE") throw Abweisung(423, "TENANT_SUSPENDED")
            if (commandId != null) {
                val neu = sql.schreiben(
                    "INSERT INTO befehl VALUES (?::uuid, ?::uuid) ON CONFLICT DO NOTHING", MANDANT, commandId,
                )
                if (neu == 0) throw Abweisung(409, "COMMAND_REPLAYED")
            }
        }

        fun outbox(art: String, objektId: Long, nutzlast: Map<String, Any?>) {
            sql.schreiben(
                "INSERT INTO outbox (tenant_id, event_id, nutzlast, urheber) VALUES (?::uuid, ?::uuid, ?, ?)",
                MANDANT, UUID.randomUUID().toString(),
                Json.schreiben(linkedMapOf("type" to art, "objectId" to objektId, "data" to nutzlast)),
                urheber.joinToString(","),
            )
        }

        /** Haengt ein Ereignis an die Kette und schreibt fest; die Kette ist die letzte Sperre. */
        fun abschliessen(aktion: String, principal: String, objektId: Long, version: Long?, rechte: Boolean) {
            val t0 = System.nanoTime()
            val (sequence, vorher) = sql.lesen(
                "SELECT sequence, hash FROM kettenkopf WHERE tenant_id = ?::uuid FOR UPDATE", MANDANT,
            ) { it.getLong(1) to it.getBytes(2) }.single()
            val erhalten = System.nanoTime()
            kopfWarten = (erhalten - t0) / 1000
            val inhalt = Json.schreiben(
                linkedMapOf(
                    "tenantId" to MANDANT, "auditId" to UUID.randomUUID().toString(),
                    "actor" to mapOf("issuer" to "messung", "principalId" to principal), "action" to aktion,
                    "objectRef" to mapOf("kind" to "OBJECT", "id" to objektId, "version" to version),
                    "occurredAt" to Instant.now().toString(), "correlationId" to UUID.randomUUID().toString(),
                    "outcome" to "SUCCESS", "rightsChange" to (if (rechte) mapOf("model" to MODELLVERSION) else null),
                ),
            )
            sha.reset()
            sha.update(inhalt.toByteArray())
            sha.update(vorher)
            val hash = sha.digest()
            sql.schreiben(
                "INSERT INTO audit_event VALUES (?::uuid, ?, ?, ?, ?)", MANDANT, sequence + 1, inhalt, vorher, hash,
            )
            sql.schreiben("UPDATE kettenkopf SET sequence = ?, hash = ? WHERE tenant_id = ?::uuid", sequence + 1, hash, MANDANT)
            val c0 = System.nanoTime()
            sql.commit()
            val ende = System.nanoTime()
            commit = (ende - c0) / 1000
            seriell = (ende - erhalten) / 1000
            if (messung != null) {
                reihe("$messung:zaehler-warten").add(zaehlerWarten)
                reihe("$messung:kopf-warten").add(kopfWarten)
                reihe("$messung:seriell").add(seriell)
                reihe("$messung:commit").add(commit)
                if (zaehlerErhalten != 0L) reihe("$messung:zaehler-halten").add((ende - zaehlerErhalten) / 1000)
            }
        }
    }

    private fun <T> befehl(messung: String?, arbeit: (Befehl) -> T): T = pool.mit { sql ->
        try {
            arbeit(Befehl(sql, messung))
        } catch (e: Exception) {
            sql.rollback()
            throw e
        }
    }

    // -----------------------------------------------------------------------------------------------------------
    // Driving Ports

    private fun anlegen(principal: String, k: Map<String, Any?>): Map<String, Any?> {
        systemRecht(principal, "objekt.anlegen")
        val id = k["id"].alsLong() // Der Lader vergibt die Kennungen, damit der Bestand reproduzierbar ist.
        val typ = k["typeId"] as String
        val eigenschaften = k["properties"].alsObjekt()
        val relationen = (k["relations"] as List<*>?).orEmpty().map { it.alsObjekt() }
        return befehl(null) { b ->
            b.urheber.add(principal)
            // Jede Relation des Modells ist Schritt eines Wegs und damit rechterelevant: Zaehler exklusiv.
            b.beginnen(exklusiv = relationen.isNotEmpty() || eigenschaften.keys.any { it in RECHTERELEVANTE_ATTRIBUTE }, k["commandId"] as String?)
            // Pruefung auf eigene Vorteile: Ein Principal ohne Identitaet hat keine Person (SPEC-386 Nr. 3); ein
            // angelegtes Objekt zaehlt nicht als x (Nr. 4 e)). Das Sperrkennzeichen bestimmt die Neuberechnung.
            b.sql.schreiben(
                "INSERT INTO objekt VALUES (?::uuid, ?, ?, 1, ?::jsonb)", MANDANT, id, typ, Json.schreiben(eigenschaften),
            )
            b.sql.schreiben(
                "INSERT INTO objekt_historie VALUES (?::uuid, ?, 1, ?::jsonb)", MANDANT, id, Json.schreiben(eigenschaften),
            )
            for (r in relationen) {
                b.sql.schreiben(
                    "INSERT INTO relation (tenant_id, typ, quelle, ziel) VALUES (?::uuid, ?, ?, ?)",
                    MANDANT, r["relationTypeId"] as String, id, r["targetId"].alsLong(),
                )
            }
            if (eigenschaften.containsKey("stufe")) {
                b.sql.schreiben("INSERT INTO neuberechnung (tenant_id, object_id) VALUES (?::uuid, ?)", MANDANT, id)
                b.sql.schreiben(
                    "INSERT INTO offene_ursache (tenant_id, object_id, attribut, urheber) VALUES (?::uuid, ?, 'gesperrt', ?)",
                    MANDANT, id, principal,
                )
            }
            b.outbox("ObjectCreated", id, eigenschaften)
            b.abschliessen("OBJECT_CREATE", principal, id, 1, rechte = relationen.isNotEmpty())
            mapOf("id" to id, "version" to 1)
        }
    }

    private fun relationAnlegen(principal: String, k: Map<String, Any?>): Map<String, Any?> {
        systemRecht(principal, "relation.anlegen")
        return befehl(null) { b ->
            b.urheber.add(principal)
            b.beginnen(exklusiv = true, k["commandId"] as String?)
            val id = b.sql.lesen(
                "INSERT INTO relation (tenant_id, typ, quelle, ziel) VALUES (?::uuid, ?, ?, ?) RETURNING id",
                MANDANT, k["relationTypeId"] as String, k["sourceId"].alsLong(), k["targetId"].alsLong(),
            ) { it.getLong(1) }.single()
            b.outbox("RelationCreated", k["sourceId"].alsLong(), k)
            b.abschliessen("RELATION_CREATE", principal, k["sourceId"].alsLong(), null, rechte = true)
            mapOf("id" to id)
        }
    }

    private fun verknuepfen(principal: String, k: Map<String, Any?>): Map<String, Any?> {
        systemRecht(principal, "principal.verknuepfen")
        return befehl(null) { b ->
            b.urheber.add(principal)
            b.beginnen(exklusiv = true, k["commandId"] as String?)
            b.sql.schreiben(
                "INSERT INTO principal_identitaet VALUES (?::uuid, ?, ?)", MANDANT, k["principal"] as String,
                k["identityId"].alsLong(),
            )
            b.abschliessen("PRINCIPAL_LINK_CHANGE", principal, k["identityId"].alsLong(), null, rechte = true)
            mapOf("principal" to k["principal"])
        }
    }

    private fun lesen(principal: String, x: Long): Map<String, Any?> = pool.mit { sql ->
        try {
            val t0 = System.nanoTime()
            val obj = objekt(sql, x) ?: throw Abweisung(404, "NOT_FOUND")
            erlauben(sql, principal, "lesen", obj)
            reihe("lesen:policy").add(mikroSeit(t0))
            sql.commit()
            mapOf("id" to obj.id, "typeId" to obj.typ, "version" to obj.version, "properties" to obj.attribute)
        } catch (e: Exception) {
            sql.rollback()
            throw e
        }
    }

    private fun aendern(principal: String, x: Long, erwartet: Long, werte: Map<String, Any?>, commandId: String?): Map<String, Any?> {
        val relevant = werte.keys.any { it in RECHTERELEVANTE_ATTRIBUTE }
        val messung = if (relevant) "aendern-relevant" else "aendern-nicht"
        return befehl(messung) { b ->
            b.urheber.add(principal)
            b.beginnen(exklusiv = relevant, commandId)
            // Die Entscheidung liest in der aendernden Transaktion vor ihrem ersten Schreiben am Objekt (SPEC-385
            // Nr. 10); sie laeuft unter dem Rechtezaehler.
            val t0 = System.nanoTime()
            val obj = objekt(b.sql, x, sperren = true) ?: throw Abweisung(404, "NOT_FOUND")
            val i = erlauben(b.sql, principal, "aendern", obj)
            reihe("$messung:policy").add(mikroSeit(t0))
            if (obj.version != erwartet) throw Abweisung(412, "VERSION_CONFLICT")
            val nachher = LinkedHashMap(obj.attribute).apply { putAll(werte) }
            if (relevant) {
                val t1 = System.nanoTime()
                pruefen(b.sql, i, obj, nachher)
                reihe("$messung:pruefung").add(mikroSeit(t1))
            }
            b.sql.schreiben(
                "UPDATE objekt SET attribute = attribute || ?::jsonb, version = version + 1 WHERE tenant_id = ?::uuid AND id = ?",
                Json.schreiben(werte), MANDANT, x,
            )
            b.sql.schreiben(
                "INSERT INTO objekt_historie SELECT tenant_id, id, version, attribute FROM objekt WHERE tenant_id = ?::uuid AND id = ?",
                MANDANT, x,
            )
            if (werte.containsKey("stufe")) {
                b.sql.schreiben("INSERT INTO neuberechnung (tenant_id, object_id) VALUES (?::uuid, ?)", MANDANT, x)
                b.sql.schreiben(
                    "INSERT INTO offene_ursache (tenant_id, object_id, attribut, urheber) VALUES (?::uuid, ?, 'gesperrt', ?)",
                    MANDANT, x, principal,
                )
            }
            if (obj.attribute["zielrelevant"] == true) {
                b.sql.schreiben(
                    "INSERT INTO provisionierung (tenant_id, identity_id, object_id, status) VALUES (?::uuid, ?, ?, 'PENDING')",
                    MANDANT, i, x,
                )
            }
            b.outbox("ObjectChanged", x, werte)
            b.abschliessen("OBJECT_UPDATE", principal, x, obj.version + 1, rechte = relevant)
            mapOf("id" to x, "version" to obj.version + 1)
        }
    }

    /**
     * Pruefung auf eigene Vorteile (SPEC-386 Nr. 4) und Zielvergleich (SPEC-404 Nr. 3) fuer P = {i}: Vorfilter je
     * Regel ohne Objektsuche, Vorabberechnung des Sperrkennzeichens, Vergleich vorher und nachher, Aufwandszaehlung.
     */
    private fun pruefen(sql: Sql, i: Long, vorher: Obj, nachher: Map<String, Any?>) {
        var aufwand = 0
        // Vorabberechnung (Nr. 4 f) und g)): ausstehende Neuberechnung lesen, Wert vorher und nachher im Speicher.
        val offen = sql.lesen(
            "SELECT count(*) FROM offene_ursache WHERE tenant_id = ?::uuid AND object_id = ?", MANDANT, vorher.id,
        ) { it.getLong(1) }.single()
        val gesperrtVorher = if (offen > 0) gesperrtAus(vorher.attribute["stufe"].alsLong()) else vorher.attribute["gesperrt"] == true
        val gesperrtNachher = gesperrtAus(nachher["stufe"].alsLong())
        aufwand += 4
        // Kontext nach Nr. 4 c): alle nicht beendeten Zuweisungen, vorgemerkte Zugriffe und offene Anfragen.
        val rechte = rechte(sql, i)
        val vorgemerkt = sql.lesen(
            "SELECT count(*) FROM relation WHERE tenant_id = ?::uuid AND quelle = ? AND typ = 'vorgemerkt'", MANDANT, i,
        ) { it.getLong(1) }.single()
        aufwand += rechte.size + vorgemerkt.toInt()
        // Vorfilter: welche Regeln lesen einen geaenderten Wert? 20 Rollenregeln lesen keinen Objektwert; E1 liest die
        // Abteilung, E2 nichts davon, V1 das Sperrkennzeichen, V2 Gruppenwerte.
        val geaendert = nachher.keys.filter { nachher[it] != vorher.attribute[it] }.toMutableSet()
        if (gesperrtVorher != gesperrtNachher) geaendert.add("gesperrt")
        aufwand += 24
        val v1 = "gesperrt" in geaendert || "stufe" in geaendert
        val e1 = "abteilung" in geaendert
        if (v1) {
            // Verbot vorher moeglich und nachher nicht sicher ist ein Vorteil.
            aufwand += 3
            if (gesperrtVorher && !gesperrtNachher) throw Abweisung(409, "OWN_ADVANTAGE_REJECTED")
        }
        if (e1 && "objekt.aendern" in rechte) {
            val ich = objekt(sql, i)?.attribute?.get("abteilung")
            aufwand += 3
            if (nachher["abteilung"] == ich && vorher.attribute["abteilung"] != ich) {
                val gruppen = gruppen(sql, i)
                val eigentuemer = eigentuemerGruppen(sql, vorher.id)
                aufwand += gruppen.size + eigentuemer.size
                if (eigentuemer.any { it in gruppen }) throw Abweisung(409, "OWN_ADVANTAGE_REJECTED")
            }
        }
        // Zielvergleich: Sollzustand von i vorher und nachher; Zuordnungen aus nicht gesperrten eigenen Objekten.
        val eigene = sql.lesen(
            "SELECT o.id, o.attribute->>'kategorie', coalesce((o.attribute->>'gesperrt')::boolean, true) FROM relation r " +
                "JOIN objekt o ON o.tenant_id = r.tenant_id AND o.id = r.quelle " +
                "WHERE r.tenant_id = ?::uuid AND r.ziel = ? AND r.typ = 'eigentuemer'",
            MANDANT, i,
        ) { Triple(it.getLong(1), it.getString(2), it.getBoolean(3)) }
        fun soll(nach: Boolean): Set<String> = eigene.mapNotNull { (id, kategorie, gesperrt) ->
            val g = if (id == vorher.id) (if (nach) gesperrtNachher else gesperrtVorher) else gesperrt
            if (g) null else (if (id == vorher.id && nach) nachher["kategorie"] as String else kategorie)
        }.toSet() + (if (rechte.isNotEmpty()) setOf("konto") else emptySet())
        aufwand += 2 * eigene.size + 2
        if (!soll(false).containsAll(soll(true))) throw Abweisung(409, "OWN_ADVANTAGE_REJECTED")
        if (aufwand > POLICY_CHANGE_CHECK_EFFORT) throw Abweisung(409, "POLICY_LIMIT_EXCEEDED")
        reihe("pruefung:aufwand").add(aufwand.toLong())
    }

    // -----------------------------------------------------------------------------------------------------------
    // Berechtigungsabfragen (LH-FA-51): Einzelentscheidung, Stapel, Objektliste, Identitaetenliste.

    private fun einzel(principal: String, k: Map<String, Any?>): Map<String, Any?> = pool.mit { sql ->
        try {
            val i = identitaet(sql, principal) ?: throw Abweisung(403, "IDENTITY_CONTEXT_MISSING")
            val x = objekt(sql, k["objectId"].alsLong()) ?: throw Abweisung(404, "NOT_FOUND")
            val e = entscheiden(sql, i, k["action"] as String, x)
            sql.commit()
            mapOf("allowed" to e.erlaubt, "rule" to e.regel, "modelVersion" to MODELLVERSION)
        } catch (e: Exception) {
            sql.rollback()
            throw e
        }
    }

    private fun stapel(principal: String, k: Map<String, Any?>): Map<String, Any?> = pool.mit { sql ->
        try {
            val i = identitaet(sql, principal) ?: throw Abweisung(403, "IDENTITY_CONTEXT_MISSING")
            val rechte = rechte(sql, i)
            val ergebnisse = (k["entries"] as List<*>).map { it.alsObjekt() }.map { eintrag ->
                val x = objekt(sql, eintrag["objectId"].alsLong())
                if (x == null) mapOf("allowed" to false, "code" to "NOT_FOUND")
                else entscheiden(sql, i, eintrag["action"] as String, x, rechte).let { mapOf("allowed" to it.erlaubt, "rule" to it.regel) }
            }
            sql.commit()
            mapOf("results" to ergebnisse, "modelVersion" to MODELLVERSION)
        } catch (e: Exception) {
            sql.rollback()
            throw e
        }
    }

    /** Objekte eines Typs, auf denen die Identitaet die Aktion darf; seitenweise nach Kennung. */
    private fun objektliste(principal: String, q: Map<String, String>): Map<String, Any?> = pool.mit { sql ->
        try {
            val ich = identitaet(sql, principal)
            val i = q["identityId"]?.toLong() ?: ich ?: throw Abweisung(403, "IDENTITY_CONTEXT_MISSING")
            if (i != ich) systemRecht(principal, "authz.abfragen")
            val typ = q.getValue("type")
            val nach = q["after"]?.toLong() ?: 0L
            val grenze = q["limit"]?.toInt() ?: 500
            val rechte = rechte(sql, i)
            val unberuecksichtigt = ArrayList<String>()
            val treffer: List<Long> = when (q.getValue("action")) {
                "lesen" -> if ("lesen:$typ" !in rechte) emptyList() else sql.lesen(
                    "SELECT id FROM objekt WHERE tenant_id = ?::uuid AND typ = ? AND id > ? " +
                        "AND attribute->>'gesperrt' = 'false' ORDER BY id LIMIT ?",
                    MANDANT, typ, nach, grenze,
                ) { it.getLong(1) }
                "aendern" -> {
                    val gruppen = gruppen(sql, i)
                    if ("objekt.aendern" !in rechte || gruppen.values.any { it }) emptyList() else {
                        val abteilung = objekt(sql, i)?.attribute?.get("abteilung") as String?
                        val e1 = sql.lesen(
                            "WITH RECURSIVE e(id) AS (SELECT ziel FROM relation WHERE tenant_id = ?::uuid AND typ = 'besitzt' " +
                                "AND quelle = ANY(?) UNION SELECT c.quelle FROM relation c JOIN e ON c.tenant_id = ?::uuid " +
                                "AND c.ziel = e.id AND c.typ = 'teilVon') " +
                                "SELECT o.id FROM relation r JOIN objekt o ON o.tenant_id = r.tenant_id AND o.id = r.quelle " +
                                "WHERE r.tenant_id = ?::uuid AND r.typ = 'gehoertZu' AND r.ziel IN (SELECT id FROM e) " +
                                "AND o.typ = ? AND o.id > ? AND o.attribute->>'gesperrt' = 'false' " +
                                "AND o.attribute->>'abteilung' = ? ORDER BY o.id LIMIT ?",
                            MANDANT, gruppen.keys.toLongArray(), MANDANT, MANDANT, typ, nach, abteilung, grenze,
                        ) { it.getLong(1) }
                        val zeitOk = if (i == ich) zeitfenster() else { unberuecksichtigt.add("E2:Zeitfenster"); false }
                        val e2 = if (!zeitOk) emptyList() else sql.lesen(
                            "SELECT o.id FROM relation r JOIN objekt o ON o.tenant_id = r.tenant_id AND o.id = r.quelle " +
                                "WHERE r.tenant_id = ?::uuid AND r.typ = 'eigentuemer' AND r.ziel = ? AND o.typ = ? " +
                                "AND o.id > ? AND o.attribute->>'gesperrt' = 'false' ORDER BY o.id LIMIT ?",
                            MANDANT, i, typ, nach, grenze,
                        ) { it.getLong(1) }
                        (e1 + e2).distinct().sorted().take(grenze)
                    }
                }
                else -> throw Abweisung(400, "ACTION_UNKNOWN")
            }
            sql.commit()
            linkedMapOf(
                "items" to treffer, "next" to (if (treffer.size == grenze) treffer.last() else null),
                "complete" to unberuecksichtigt.isEmpty(), "unconsidered" to unberuecksichtigt, "restrictedToReadable" to false,
            )
        } catch (e: Exception) {
            sql.rollback()
            throw e
        }
    }

    /** Identitaeten, die die Aktion am Objekt duerfen; seitenweise nach Kennung. Alle sind abwesend. */
    private fun identitaetenliste(principal: String, q: Map<String, String>): Map<String, Any?> = pool.mit { sql ->
        try {
            systemRecht(principal, "authz.abfragen")
            val x = objekt(sql, q.getValue("objectId").toLong()) ?: throw Abweisung(404, "NOT_FOUND")
            val nach = q["after"]?.toLong() ?: 0L
            val grenze = q["limit"]?.toInt() ?: 500
            val unberuecksichtigt = ArrayList<String>()
            val treffer: List<Long> = if (x.attribute["gesperrt"] != false) emptyList() else when (q.getValue("action")) {
                "lesen" -> sql.lesen(
                    "SELECT DISTINCT z.quelle FROM relation z JOIN objekt r ON r.tenant_id = z.tenant_id AND r.id = z.ziel " +
                        "WHERE z.tenant_id = ?::uuid AND z.typ = 'zuweisung' AND r.attribute->>'recht' = ? AND z.quelle > ? " +
                        "ORDER BY z.quelle LIMIT ?",
                    MANDANT, "lesen:${x.typ}", nach, grenze,
                ) { it.getLong(1) }
                "aendern" -> {
                    unberuecksichtigt.add("E2:Zeitfenster")
                    sql.lesen(
                        "WITH RECURSIVE e(id) AS (SELECT ziel FROM relation WHERE tenant_id = ?::uuid AND quelle = ? AND typ = 'gehoertZu' " +
                            "UNION SELECT r.ziel FROM relation r JOIN e ON r.tenant_id = ?::uuid AND r.quelle = e.id AND r.typ = 'teilVon'), " +
                            "b(id) AS (SELECT quelle FROM relation WHERE tenant_id = ?::uuid AND typ = 'besitzt' AND ziel IN (SELECT id FROM e) " +
                            "UNION SELECT c.quelle FROM relation c JOIN b ON c.tenant_id = ?::uuid AND c.ziel = b.id AND c.typ = 'teilVon'), " +
                            "kandidat(id) AS (SELECT m.quelle FROM relation m WHERE m.tenant_id = ?::uuid AND m.typ = 'mitglied' " +
                            "AND m.ziel IN (SELECT id FROM b)) " +
                            "SELECT k.id FROM kandidat k JOIN objekt p ON p.tenant_id = ?::uuid AND p.id = k.id " +
                            "WHERE k.id > ? AND p.attribute->>'abteilung' = ? " +
                            "AND EXISTS (SELECT 1 FROM relation z JOIN objekt r ON r.tenant_id = z.tenant_id AND r.id = z.ziel " +
                            "WHERE z.tenant_id = ?::uuid AND z.quelle = k.id AND z.typ = 'zuweisung' AND r.attribute->>'recht' = 'objekt.aendern') " +
                            "AND NOT EXISTS (WITH RECURSIVE g(id) AS (SELECT ziel FROM relation WHERE tenant_id = ?::uuid " +
                            "AND quelle = k.id AND typ = 'mitglied' UNION SELECT r.ziel FROM relation r JOIN g ON r.tenant_id = ?::uuid " +
                            "AND r.quelle = g.id AND r.typ = 'teilVon') SELECT 1 FROM g JOIN objekt go ON go.tenant_id = ?::uuid " +
                            "AND go.id = g.id WHERE go.attribute->>'gesperrt' = 'true') ORDER BY k.id LIMIT ?",
                        MANDANT, x.id, MANDANT, MANDANT, MANDANT, MANDANT, MANDANT, nach,
                        x.attribute["abteilung"], MANDANT, MANDANT, MANDANT, MANDANT, grenze,
                    ) { it.getLong(1) }
                }
                else -> throw Abweisung(400, "ACTION_UNKNOWN")
            }
            sql.commit()
            linkedMapOf(
                "items" to treffer, "next" to (if (treffer.size == grenze) treffer.last() else null),
                "complete" to unberuecksichtigt.isEmpty(), "unconsidered" to unberuecksichtigt, "restrictedToReadable" to false,
            )
        } catch (e: Exception) {
            sql.rollback()
            throw e
        }
    }

    // -----------------------------------------------------------------------------------------------------------
    // Neuberechnung des Sperrkennzeichens: Buendel je Transaktion, je Objekt ein Ereignis an der Kette.

    private fun neuberechnungSchleife() {
        while (true) {
            if (!verbraucher.get()) { Thread.sleep(200); continue }
            val n = try { neuberechnen(100) } catch (e: Exception) { e.printStackTrace(); 0 }
            if (n == 0) Thread.sleep(100)
        }
    }

    /** Arbeitet bis zu `buendel` Auftraege ab; liefert ihre Zahl. */
    fun neuberechnen(buendel: Int): Int = befehl("neuberechnung") { b ->
        val offen = b.sql.lesen("SELECT EXISTS (SELECT 1 FROM neuberechnung WHERE tenant_id = ?::uuid)", MANDANT) { it.getBoolean(1) }
        b.sql.commit()
        if (!offen.single()) return@befehl 0
        b.beginnen(exklusiv = true, null)
        val auftraege = b.sql.lesen(
            "SELECT id, object_id FROM neuberechnung WHERE tenant_id = ?::uuid ORDER BY id LIMIT ? FOR UPDATE SKIP LOCKED",
            MANDANT, buendel,
        ) { it.getLong(1) to it.getLong(2) }
        if (auftraege.isEmpty()) { b.sql.commit(); return@befehl 0 }
        val objekte = auftraege.map { it.second }.distinct().sorted().toLongArray()
        val stufen = b.sql.lesen(
            "SELECT id, (attribute->>'stufe')::bigint FROM objekt WHERE tenant_id = ?::uuid AND id = ANY(?) ORDER BY id FOR UPDATE",
            MANDANT, objekte,
        ) { it.getLong(1) to it.getLong(2) }
        val text = "UPDATE objekt SET attribute = attribute || jsonb_build_object('gesperrt', ?::boolean) " +
            "WHERE tenant_id = ?::uuid AND id = ?"
        b.sql.verbindung.prepareStatement(text).use { s ->
            for ((id, stufe) in stufen) {
                s.setBoolean(1, gesperrtAus(stufe)); s.setString(2, MANDANT); s.setLong(3, id); s.addBatch()
            }
            s.executeBatch()
        }
        b.sql.schreiben("DELETE FROM offene_ursache WHERE tenant_id = ?::uuid AND object_id = ANY(?)", MANDANT, objekte)
        b.sql.schreiben(
            "DELETE FROM neuberechnung WHERE tenant_id = ?::uuid AND id = ANY(?)", MANDANT,
            auftraege.map { it.first }.toLongArray(),
        )
        kettenBuendel(b.sql, stufen.map { it.first })
        b.sql.commit()
        auftraege.size
    }

    private fun kettenBuendel(sql: Sql, objekte: List<Long>) {
        val sha = MessageDigest.getInstance("SHA-256")
        var (sequence, vorher) = sql.lesen(
            "SELECT sequence, hash FROM kettenkopf WHERE tenant_id = ?::uuid FOR UPDATE", MANDANT,
        ) { it.getLong(1) to it.getBytes(2) }.single()
        sql.verbindung.prepareStatement("INSERT INTO audit_event VALUES (?::uuid, ?, ?, ?, ?)").use { s ->
            for (id in objekte) {
                val inhalt = Json.schreiben(
                    linkedMapOf(
                        "tenantId" to MANDANT, "auditId" to UUID.randomUUID().toString(),
                        "actor" to mapOf("issuer" to "system", "principalId" to "neuberechnung"),
                        "action" to "CALCULATED_VALUE_WRITE", "objectRef" to mapOf("kind" to "OBJECT", "id" to id),
                        "occurredAt" to Instant.now().toString(), "outcome" to "SUCCESS",
                        "rulePackageId" to "sperre", "rulePackageVersion" to "1", "rightsChange" to mapOf("model" to MODELLVERSION),
                    ),
                )
                sha.reset(); sha.update(inhalt.toByteArray()); sha.update(vorher)
                val hash = sha.digest()
                sequence++
                s.setString(1, MANDANT); s.setLong(2, sequence); s.setString(3, inhalt); s.setBytes(4, vorher); s.setBytes(5, hash)
                s.addBatch()
                vorher = hash
            }
            s.executeBatch()
        }
        sql.schreiben("UPDATE kettenkopf SET sequence = ?, hash = ? WHERE tenant_id = ?::uuid", sequence, vorher, MANDANT)
    }

    // -----------------------------------------------------------------------------------------------------------
    // Interne Aufrufe der Messung; keine Ports.

    private fun intern(was: String, q: Map<String, String>): Any? = when (was) {
        "neuberechnen" -> {
            val t0 = System.nanoTime()
            var summe = 0
            while (true) { val n = neuberechnen(q["buendel"]?.toInt() ?: 500); if (n == 0) break; summe += n }
            mapOf("auftraege" to summe, "dauer_s" to mikroSeit(t0) / 1e6)
        }
        "verbraucher" -> { verbraucher.set(q["an"] == "true"); mapOf("an" to verbraucher.get()) }
        "pruefen" -> pool.mit { sql -> kettePruefen(sql).also { sql.commit() } }
        "pflegen" -> pflegen()
        "vorwaermen" -> pool.mit { sql ->
            val seiten = listOf("objekt", "objekt_pkey", "objekt_typ", "relation", "relation_quelle", "relation_ziel").map { t ->
                t to sql.lesen("SELECT pg_prewarm(?)", t) { it.getLong(1) }.single()
            }
            sql.commit()
            seiten.toMap()
        }
        "messwerte" -> synchronized(reihen) {
            val aus = reihen.values.map { it.zusammenfassung() }
            if (q["zuruecksetzen"] == "true") reihen.clear()
            aus
        }
        "stand" -> pool.mit { sql -> stand(sql).also { sql.commit() } }
        "versionen" -> pool.mit { sql ->
            sql.lesen("SELECT id, version FROM objekt WHERE tenant_id = ?::uuid AND version > 1", MANDANT) {
                listOf(it.getLong(1), it.getLong(2))
            }.also { sql.commit() }
        }
        else -> throw Abweisung(404, "NOT_FOUND")
    }

    private fun zahl(sql: Sql, text: String): Long = sql.lesen(text) { it.getLong(1) }.single()

    private fun stand(sql: Sql): Map<String, Any?> = linkedMapOf(
        "objekte" to zahl(sql, "SELECT count(*) FROM objekt"),
        "relationen" to zahl(sql, "SELECT count(*) FROM relation"),
        "ereignisse" to zahl(sql, "SELECT count(*) FROM audit_event"),
        "outbox" to zahl(sql, "SELECT count(*) FROM outbox"),
        "neuberechnung_offen" to zahl(sql, "SELECT count(*) FROM neuberechnung"),
        "offene_ursachen" to zahl(sql, "SELECT count(*) FROM offene_ursache"),
        "provisionierung" to zahl(sql, "SELECT count(*) FROM provisionierung"),
        "rechtezaehler" to zahl(sql, "SELECT revision FROM rechtezaehler"),
        "datenbank_mb" to zahl(sql, "SELECT pg_database_size(current_database()) / 1048576"),
    )

    /** verifyChain als SQL: jedes Ereignis traegt den Hash des Vorgaengers, der Kopf zeigt auf das letzte. */
    private fun kettePruefen(sql: Sql): Map<String, Any?> {
        val t0 = System.nanoTime()
        val brueche = zahl(
            sql,
            """
            SELECT count(*) FROM (
              SELECT sequence, previous_hash, event_hash, inhalt,
                     lag(event_hash) OVER (ORDER BY sequence) AS vorgaenger, lag(sequence) OVER (ORDER BY sequence) AS vs
              FROM audit_event WHERE tenant_id = '$MANDANT') e
            WHERE (vs IS NOT NULL AND vs <> sequence - 1)
               OR previous_hash <> coalesce(vorgaenger, sha256(convert_to('$MANDANT', 'UTF8')))
               OR event_hash <> sha256(convert_to(inhalt, 'UTF8') || previous_hash)
            """.trimIndent(),
        )
        val kopf = zahl(
            sql,
            "SELECT count(*) FROM kettenkopf h JOIN audit_event e ON e.tenant_id = h.tenant_id " +
                "AND e.sequence = h.sequence AND e.event_hash = h.hash",
        )
        return linkedMapOf("verifyChain" to (if (brueche == 0L && kopf == 1L) "OK" else "BROKEN"), "brueche" to brueche, "dauer_s" to mikroSeit(t0) / 1e6)
    }

    private fun pflegen(): Map<String, Any?> {
        val t0 = System.nanoTime()
        val v = verbinden(autoCommit = true)
        v.use { c -> c.createStatement().use { it.execute("VACUUM ANALYZE"); it.execute("CHECKPOINT") } }
        return mapOf("dauer_s" to mikroSeit(t0) / 1e6)
    }
}
