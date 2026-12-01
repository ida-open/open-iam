// Der Lastgenerator: laedt den Bestand ueber die Ports, faehrt das Lastprofil offen getaktet und misst die
// Berechtigungsabfragen. Gemessen wird am Client vom geplanten Sendezeitpunkt bis zur Antwort.
package beleg

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.LockSupport
import kotlin.random.Random

private const val BASIS = "http://anwendung:8080"

class Antwort(val status: Int, val koerper: String) {
    fun json(): Map<String, Any?> = Json.lesen(koerper).alsObjekt()
}

class Last(schluessel: Path) {
    private val privat = Token.privat(schluessel)
    private val ablauf = Instant.now().epochSecond + 24 * 3600
    private val tokens = ConcurrentHashMap<String, String>()
    private val client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
        .executor(Executors.newFixedThreadPool(4)).connectTimeout(Duration.ofSeconds(10)).build()
    private val objekte = (System.getenv("OBJEKTE") ?: "1000000").toLong()

    private fun token(principal: String) = tokens.computeIfAbsent(principal) { Token.signieren(privat, it, ablauf) }

    private fun anfrage(principal: String, methode: String, pfad: String, koerper: Any? = null, version: Long? = null): HttpRequest {
        val b = HttpRequest.newBuilder(URI.create(BASIS + pfad)).timeout(Duration.ofSeconds(120))
            .header("Authorization", "Bearer " + token(principal)).header("Content-Type", "application/json")
        if (version != null) b.header("If-Match", "\"$version\"").header("X-Command-Id", UUID.randomUUID().toString())
        val text = if (koerper == null) HttpRequest.BodyPublishers.noBody() else HttpRequest.BodyPublishers.ofString(Json.schreiben(koerper))
        return b.method(methode, text).build()
    }

    private fun rufen(principal: String, methode: String, pfad: String, koerper: Any? = null, version: Long? = null): Antwort {
        val r = client.send(anfrage(principal, methode, pfad, koerper, version), HttpResponse.BodyHandlers.ofString())
        return Antwort(r.statusCode(), r.body())
    }

    private fun intern(pfad: String, methode: String = "POST"): Map<String, Any?>? {
        val a = rufen("verwalter", methode, "/intern/$pfad")
        check(a.status == 200) { "intern/$pfad: ${a.status} ${a.koerper}" }
        return if (a.koerper.startsWith("{")) a.json() else null
    }

    private fun zeile(text: String) {
        println("${Instant.now()} $text")
        System.out.flush()
    }

    fun ausfuehren(phasen: List<String>) {
        warten()
        for (phase in phasen) {
            val t = phase.split(':')
            zeile("PHASE $phase")
            when (t[0]) {
                "laden" -> laden(t.getOrNull(1)?.toInt() ?: 8)
                "lauf" -> lauf(t[1], t[2], t[3].toLong(), t[4].toLong())
                "abfragen" -> abfragen(t[1].toLong(), t[2].toLong())
                "stand" -> zeile("STAND ${Json.schreiben(intern("stand", "GET"))}")
                else -> error("Phase unbekannt: $phase")
            }
        }
    }

    private fun warten() {
        repeat(120) {
            try {
                if (rufen("verwalter", "GET", "/intern/stand").status == 200) return
            } catch (_: Exception) {
                // Die Anwendung startet noch.
            }
            Thread.sleep(1000)
        }
        error("Anwendung nicht erreichbar")
    }

    // -----------------------------------------------------------------------------------------------------------
    // Laden ueber die Ports

    private fun parallel(name: String, anzahl: Long, faeden: Int, schritt: (Long) -> Unit) {
        val naechste = AtomicLong(0)
        val fehler = AtomicInteger(0)
        val reihe = Reihe("laden:$name")
        val t0 = System.nanoTime()
        val pool = Executors.newFixedThreadPool(faeden)
        repeat(faeden) {
            pool.submit {
                while (true) {
                    val k = naechste.getAndIncrement()
                    if (k >= anzahl) break
                    val s = System.nanoTime()
                    try {
                        schritt(k)
                        reihe.add(mikroSeit(s))
                    } catch (e: Exception) {
                        reihe.add(mikroSeit(s), true)
                        if (fehler.incrementAndGet() <= 5) zeile("FEHLER $name $k: ${e.message}")
                    }
                    if (k > 0 && k % 100_000 == 0L) zeile("FORTSCHRITT $name $k nach ${mikroSeit(t0) / 1_000_000} s")
                }
            }
        }
        pool.shutdown()
        pool.awaitTermination(1, TimeUnit.DAYS)
        val dauer = mikroSeit(t0) / 1e6
        zeile("GELADEN $name anzahl=$anzahl dauer_s=${"%.1f".format(dauer)} rate_s=${"%.0f".format(anzahl / dauer)} ${Json.schreiben(reihe.zusammenfassung())}")
        check(fehler.get() == 0) { "$name: ${fehler.get()} Fehler" }
    }

    private fun anlegen(id: Long, typ: String, eigenschaften: Map<String, Any?>, relationen: List<Pair<String, Long>>) {
        val a = rufen(
            "verwalter", "POST", "/v1/objects",
            linkedMapOf(
                "commandId" to UUID.randomUUID().toString(), "id" to id, "typeId" to typ, "properties" to eigenschaften,
                "relations" to relationen.map { mapOf("relationTypeId" to it.first, "targetId" to it.second) },
            ),
        )
        check(a.status == 201) { "anlegen $id: ${a.status} ${a.koerper}" }
    }

    private fun laden(faeden: Int) {
        val t0 = System.nanoTime()
        parallel("rollen", Bestand.ROLLEN.toLong(), 1) { k ->
            val r = Bestand.ROLLE_ERSTE + k
            anlegen(r, "rolle", mapOf("name" to "rolle-$r", "recht" to Bestand.rollenRecht(r)), emptyList())
        }
        // Eltern vor Kindern: ein Faden, Kennungen aufsteigend.
        parallel("einheiten", Bestand.EINHEITEN.toLong(), 1) { k ->
            val u = 1 + k
            anlegen(u, "einheit", mapOf("name" to "einheit-$u"), listOfNotNull(Bestand.einheitEltern(u)?.let { "teilVon" to it }))
        }
        parallel("gruppen", Bestand.GRUPPEN.toLong(), 1) { k ->
            val g = Bestand.GRUPPE_ERSTE + k
            anlegen(
                g, "gruppe", mapOf("name" to "gruppe-$g", "gesperrt" to (g == Bestand.GRUPPE_GESPERRT)),
                listOfNotNull(Bestand.gruppeEltern(g)?.let { "teilVon" to it }, "besitzt" to Bestand.gruppeBesitzt(g)),
            )
        }
        parallel("identitaeten", Bestand.IDENTITAETEN.toLong(), faeden) { k ->
            val j = k.toInt()
            anlegen(
                Bestand.IDENTITAET_ERSTE + j, "identitaet",
                mapOf("name" to "identitaet-$j", "abteilung" to Bestand.identitaetAbteilung(j)),
                listOf("mitglied" to Bestand.identitaetGruppe(j)),
            )
        }
        parallel("zuweisungen", 2L * Bestand.IDENTITAETEN, faeden) { k ->
            val j = (k / 2).toInt()
            val a = rufen(
                "verwalter", "POST", "/v1/relations",
                mapOf(
                    "commandId" to UUID.randomUUID().toString(), "relationTypeId" to "zuweisung",
                    "sourceId" to Bestand.IDENTITAET_ERSTE + j, "targetId" to Bestand.identitaetRollen(j)[(k % 2).toInt()],
                ),
            )
            check(a.status == 201) { "zuweisung $k: ${a.status} ${a.koerper}" }
        }
        parallel("principals", Bestand.IDENTITAETEN.toLong(), faeden) { k ->
            val j = k.toInt()
            val a = rufen(
                "verwalter", "POST", "/v1/principal-links",
                mapOf("commandId" to UUID.randomUUID().toString(), "principal" to Bestand.principal(j), "identityId" to Bestand.IDENTITAET_ERSTE + j),
            )
            check(a.status == 201) { "principal $k: ${a.status} ${a.koerper}" }
        }
        parallel("objekte", objekte, faeden) { o ->
            anlegen(
                Bestand.OBJEKT_ERSTES + o, Bestand.objektTyp(o), Bestand.objektEigenschaften(o),
                listOfNotNull("gehoertZu" to Bestand.objektEinheit(o), Bestand.objektEigentuemer(o)?.let { "eigentuemer" to it }),
            )
        }
        zeile("LADEN ueber Ports dauer_s=${"%.1f".format(mikroSeit(t0) / 1e6)}")
        zeile("NEUBERECHNUNG ${Json.schreiben(intern("neuberechnen?buendel=500"))}")
        zeile("PFLEGE ${Json.schreiben(intern("pflegen"))}")
        zeile("KETTE ${Json.schreiben(intern("pruefen"))}")
        zeile("STAND ${Json.schreiben(intern("stand", "GET"))}")
        zeile("LADEN gesamt dauer_s=${"%.1f".format(mikroSeit(t0) / 1e6)}")
    }

    // -----------------------------------------------------------------------------------------------------------
    // Lastprofil: 100 Requests/s, 90 % Lesen, 10 % Aendern, gleichverteilt, offen getaktet.

    private val versionen = ConcurrentHashMap<Long, Long>()

    private fun zufallsObjekt(z: Random): Long {
        while (true) {
            val o = z.nextLong(objekte)
            if (!Bestand.objektGesperrt(o)) return o
        }
    }

    private inner class Profil(val aenderung: String, seed: Long) {
        val zufall = Random(seed)
        val lesen = Reihe("client:lesen")
        val aendern = Reihe("client:aendern-$aenderung")
        val status = ConcurrentHashMap<String, AtomicInteger>()
        val offen = AtomicInteger(0)
        /** Gemessen wird, was ab diesem Zeitpunkt (System.nanoTime) geplant ist. */
        var messAb = 0L
        var gesendet = 0L
        var zaehler = 0L

        fun schicken(geplant: Long, messen: Boolean) {
            gesendet++
            val leseZugriff = zufall.nextInt(10) != 0
            val o = zufallsObjekt(zufall)
            val id = Bestand.OBJEKT_ERSTES + o
            val anfrage: HttpRequest
            val reihe: Reihe
            if (leseZugriff) {
                anfrage = anfrage(Bestand.principal(Bestand.lesePrincipal(o, zufall)), "GET", "/v1/objects/$id")
                reihe = lesen
            } else {
                zaehler++
                val werte: Map<String, Any?> = if (aenderung == "relevant") mapOf("stufe" to zufall.nextInt(99))
                else mapOf("beschreibung" to "geaendert $zaehler")
                val version = versionen[id] ?: 1L
                anfrage = anfrage(Bestand.principal(Bestand.aenderPrincipal(o, zufall)), "PATCH", "/v1/objects/$id", werte, version)
                reihe = aendern
            }
            offen.incrementAndGet()
            client.sendAsync(anfrage, HttpResponse.BodyHandlers.ofString()).whenComplete { r, fehler ->
                val dauer = (System.nanoTime() - geplant) / 1000
                offen.decrementAndGet()
                val code = r?.statusCode()?.toString() ?: ("X:" + fehler?.javaClass?.simpleName)
                if (r != null && !leseZugriff && r.statusCode() == 200) versionen[id] = Json.lesen(r.body()).alsObjekt()["version"].alsLong()
                if (messen && geplant >= messAb) {
                    reihe.add(dauer, r == null || r.statusCode() >= 400)
                    status.computeIfAbsent((if (leseZugriff) "lesen " else "aendern ") + code) { AtomicInteger() }.incrementAndGet()
                }
            }
        }

        /** Taktet `dauerSek` Sekunden lang alle 10 ms eine Anfrage; der Takt haengt nicht an den Antworten. */
        fun fahren(dauerSek: Long, messen: Boolean, abbruch: () -> Boolean = { false }) {
            gesendet = 0
            val start = System.nanoTime()
            val ende = start + dauerSek * 1_000_000_000
            var naechster = start
            while (naechster < ende && !abbruch()) {
                val jetzt = System.nanoTime()
                if (jetzt < naechster) LockSupport.parkNanos(naechster - jetzt)
                schicken(naechster, messen)
                naechster += 10_000_000
            }
            val frist = System.nanoTime() + 120_000_000_000
            while (offen.get() > 0 && System.nanoTime() < frist) Thread.sleep(50)
        }
    }

    /** Liest die Versionen der schon geaenderten Objekte, damit If-Match stimmt. */
    private fun versionenLaden() {
        val a = rufen("verwalter", "GET", "/intern/versionen")
        check(a.status == 200) { "versionen: ${a.status}" }
        for (paar in Json.lesen(a.koerper) as List<*>) {
            val (id, v) = (paar as List<*>).map { it.alsLong() }
            versionen[id] = v
        }
        zeile("VERSIONEN ${versionen.size} Objekte mit Version ueber 1")
    }

    private fun lauf(name: String, aenderung: String, dauerSek: Long, warmupSek: Long) {
        versionenLaden()
        zeile("VORWAERMEN ${Json.schreiben(intern("vorwaermen"))}")
        intern("verbraucher?an=true")
        tokensVorbereiten()
        val profil = Profil(aenderung, name.hashCode().toLong())
        profil.fahren(warmupSek, messen = false)
        intern("messwerte?zuruecksetzen=true", "GET")
        val vorher = intern("stand", "GET")
        val t0 = System.nanoTime()
        profil.fahren(dauerSek, messen = true)
        val dauer = mikroSeit(t0) / 1e6
        intern("verbraucher?an=false")
        val server = rufen("verwalter", "GET", "/intern/messwerte?zuruecksetzen=true")
        zeile("LAUF $name aenderung=$aenderung dauer_s=${"%.1f".format(dauer)} gesendet=${profil.gesendet} rate_s=${"%.1f".format(profil.gesendet / dauer)}")
        zeile("STAND vorher ${Json.schreiben(vorher)}")
        zeile("STAND nachher ${Json.schreiben(intern("stand", "GET"))}")
        for ((k, v) in profil.status.toSortedMap()) zeile("STATUS $name $k ${v.get()}")
        val lesen = profil.lesen.zusammenfassung()
        val aendern = profil.aendern.zusammenfassung()
        zeile("ERGEBNIS $name ${Json.schreiben(lesen)}")
        zeile("ERGEBNIS $name ${Json.schreiben(aendern)}")
        zeile("SERVER $name ${server.koerper}")
        val urteilLesen = if ((lesen["p95_ms"] as Double) < 200.0) "PASS" else "FAIL"
        val urteilAendern = if ((aendern["p95_ms"] as Double) < 500.0) "PASS" else "FAIL"
        zeile("URTEIL $name API_READ_P95_MS=200 $urteilLesen API_MUTATION_P95_MS=500 $urteilAendern")
        zeile("KETTE ${Json.schreiben(intern("pruefen"))}")
    }

    private fun tokensVorbereiten() {
        val t0 = System.nanoTime()
        (0 until Bestand.IDENTITAETEN).toList().parallelStream().forEach { token(Bestand.principal(it)) }
        token("pruefer")
        zeile("TOKENS ${tokens.size} in ${"%.1f".format(mikroSeit(t0) / 1e6)} s")
    }

    // -----------------------------------------------------------------------------------------------------------
    // Berechtigungsabfragen neben dem Lastprofil (SPEC-399 a)): Einzelentscheidung, Stapel mit 100 Eintraegen,
    // beide Listen je Seite und vollstaendig. Ein Faden, eine Abfrage zur Zeit.

    private fun abfragen(dauerSek: Long, warmupSek: Long) {
        versionenLaden()
        zeile("VORWAERMEN ${Json.schreiben(intern("vorwaermen"))}")
        intern("verbraucher?an=true")
        tokensVorbereiten()
        val ende = AtomicLong(Long.MAX_VALUE)
        val hintergrund = Profil("relevant", 36L)
        hintergrund.messAb = System.nanoTime() + warmupSek * 1_000_000_000
        val faden = Thread { hintergrund.fahren(warmupSek + dauerSek + 3600, messen = true) { System.nanoTime() > ende.get() } }
        faden.start()
        Thread.sleep(warmupSek * 1000)
        intern("messwerte?zuruecksetzen=true", "GET")
        val z = Random(51)
        val reihen = linkedMapOf<String, Reihe>()
        fun r(name: String) = reihen.getOrPut(name) { Reihe(name) }
        var abweichungen = 0
        val groessen = linkedMapOf<String, Reihe>()
        fun g(name: String) = groessen.getOrPut(name) { Reihe(name) }
        val stopp = System.nanoTime() + dauerSek * 1_000_000_000
        var runde = 0
        while (System.nanoTime() < stopp) {
            runde++
            val o = zufallsObjekt(z)
            val id = Bestand.OBJEKT_ERSTES + o
            val aenderer = Bestand.principal(Bestand.aenderPrincipal(o, z))
            val leser = Bestand.principal(Bestand.lesePrincipal(o, z))
            // Einzelentscheidung, je einmal erlaubt (Aendern) und einmal Lesen.
            for ((p, aktion) in listOf(aenderer to "aendern", leser to "lesen")) {
                val s = System.nanoTime()
                val a = rufen(p, "POST", "/v1/authz/decisions", mapOf("action" to aktion, "objectId" to id))
                r("einzel").add(mikroSeit(s), a.status != 200 || a.json()["allowed"] != true)
            }
            // Stapel: 100 Eintraege fuer den Aendernden, gemischt erlaubt und nicht erlaubt.
            run {
                val eintraege = (0 until 100).map {
                    val x = Bestand.OBJEKT_ERSTES + zufallsObjekt(z)
                    mapOf("action" to (if (it % 2 == 0) "aendern" else "lesen"), "objectId" to x)
                }
                val s = System.nanoTime()
                val a = rufen(aenderer, "POST", "/v1/authz/decisions:batch", mapOf("entries" to eintraege))
                r("stapel-100").add(mikroSeit(s), a.status != 200)
            }
            // Objektliste zum Aendern (Aendernder) und zum Lesen (Lesender): erste Seite und, jede fuenfte Runde, vollstaendig.
            for (aktion in listOf("aendern", "lesen")) {
                val p = if (aktion == "aendern") aenderer else leser
                val pfad = "/v1/authz/objects?action=$aktion&type=${Bestand.objektTyp(o)}&limit=500"
                val s = System.nanoTime()
                val erste = rufen(p, "GET", pfad)
                r("objekte-$aktion-seite").add(mikroSeit(s), erste.status != 200)
                if (aktion == "aendern" && erste.status == 200) {
                    // Uebereinstimmung mit der Einzelentscheidung (LH-FA-51 e)) an fuenf Eintraegen der Seite.
                    val items = (erste.json()["items"] as List<*>).map { it.alsLong() }
                    for (x in items.shuffled(z).take(5)) {
                        val e = rufen(p, "POST", "/v1/authz/decisions", mapOf("action" to aktion, "objectId" to x))
                        if (e.status != 200 || e.json()["allowed"] != true) abweichungen++
                    }
                }
                if (runde % 5 == 1) {
                    val (dauer, anzahl, ok) = vollstaendig(p, pfad)
                    r("objekte-$aktion-vollstaendig").add(dauer, !ok)
                    g("objekte-$aktion-treffer").add(anzahl)
                }
            }
            // Identitaetenliste zum Objekt, abgefragt durch den Pruefer.
            for (aktion in listOf("aendern", "lesen")) {
                val pfad = "/v1/authz/identities?action=$aktion&objectId=$id&limit=500"
                val s = System.nanoTime()
                val erste = rufen("pruefer", "GET", pfad)
                r("identitaeten-$aktion-seite").add(mikroSeit(s), erste.status != 200)
                if (runde % 5 == 1) {
                    val (dauer, anzahl, ok) = vollstaendig("pruefer", pfad)
                    r("identitaeten-$aktion-vollstaendig").add(dauer, !ok)
                    g("identitaeten-$aktion-treffer").add(anzahl)
                }
            }
        }
        ende.set(System.nanoTime())
        faden.join()
        intern("verbraucher?an=false")
        zeile("ABFRAGEN runden=$runde abweichungen_liste_einzel=$abweichungen")
        for (reihe in reihen.values) zeile("ABFRAGE ${Json.schreiben(reihe.zusammenfassung())}")
        for (reihe in groessen.values) zeile("GROESSE ${Json.schreiben(reihe.zusammenfassung())} (Werte sind Trefferzahlen/1000)")
        zeile("ERGEBNIS abfragen-hintergrund ${Json.schreiben(hintergrund.lesen.zusammenfassung())}")
        zeile("ERGEBNIS abfragen-hintergrund ${Json.schreiben(hintergrund.aendern.zusammenfassung())}")
        zeile("SERVER abfragen ${rufen("verwalter", "GET", "/intern/messwerte?zuruecksetzen=true").koerper}")
    }

    /** Blaettert bis zum Ende; liefert Dauer in Mikrosekunden, Trefferzahl und ob jede Seite gelang. */
    private fun vollstaendig(principal: String, pfad: String): Triple<Long, Long, Boolean> {
        val s = System.nanoTime()
        var nach: Long? = null
        var anzahl = 0L
        while (true) {
            val a = rufen(principal, "GET", pfad + (nach?.let { "&after=$it" } ?: ""))
            if (a.status != 200) return Triple(mikroSeit(s), anzahl, false)
            val j = a.json()
            anzahl += (j["items"] as List<*>).size
            nach = j["next"]?.alsLong() ?: return Triple(mikroSeit(s), anzahl, true)
        }
    }
}
