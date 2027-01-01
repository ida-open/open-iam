package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.ALT
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.SIGNAL
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T1
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T2
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.name
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.paket
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.wert
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.assertCode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Ausnahmen der Datenhaltung, der Schlüsselquelle und der Aufträge während einer Aktivierung mit früherem Stand auf den
 * gebundenen Fakes ([AbloesungsWelt]): Keine gilt als nicht ladender Stand, der aktive Stand und die offenen Aufträge
 * bleiben.
 */
class RegelpaketAbloesungAusnahmenTest {
    /** Eine Ausnahme und der Code, mit dem der Aufruf endet; `null`, wenn sie ihn unverändert verlässt. */
    private class Art(val name: String, val code: ErrorCode?, val fehler: () -> RuntimeException)

    private val nichtVerfuegbar = ErrorCode.PERSISTENCE_UNAVAILABLE
    private val datenhaltung = listOf(
        Art("Konflikt", nichtVerfuegbar) { TransactionFailed(TransactionFailed.Kind.CONFLICT) },
        Art("Ausfall", nichtVerfuegbar) { TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) },
        Art("Code", nichtVerfuegbar) { BlfException(nichtVerfuegbar) },
    )
    private val lesen = datenhaltung + Art("Argument", null) { IllegalArgumentException("Satz") }
    private val schluessel = datenhaltung + listOf(
        Art("Snapshot", ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) { BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) },
        Art("fremder Stand", ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
            RejectedRulePackageLoad(RejectedStand("x", "9", "sha256:x"), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        },
        Art("fremdes Modell", ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
            RejectedModelLoad(RejectedStand("x", "9", "sha256:x"), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        },
        Art("Zustand", null) { IllegalStateException("Quelle") },
    )

    /**
     * Aktiver Stand 1 von `p` mit Aufträgen, früherer Stand 0 mit Prozess, aktives `q` und der spätere Stand 2. Mit
     * [belegt] führt auch Stand 1 den Prozess, den Stand 2 abbricht.
     */
    private class Aufbau(zugang: Boolean = true, regeln: Boolean = true, belegt: Boolean = false) {
        val w = AbloesungsWelt()
        private val bereit = w.Instanz()
        val instanz = w.Instanz(zugang = zugang)
        val frueher = bereit.aktiv(paket("p", "0", prozesse = mapOf("warten" to SIGNAL)))
        val alt = bereit.aktiv(
            paket(
                "p", "1", mapOf(T1 to wert("alt"), T2 to wert("bleibt")),
                prozesse = if (belegt) mapOf("warten" to SIGNAL) else emptyMap(),
            ),
        )
        private val q = bereit.aktiv(paket("q", "1", mapOf(T1 to wert("q")), "marke"))
        val spaeter: RuleStand = bereit.submit(
            paket("p", "2", if (regeln) mapOf(T1 to wert("neu")) else emptyMap(), abbrueche = listOf("warten")),
        )
        private val offen = auftraege()

        init {
            check(offen.size == 3 && frueher.sequence < q.sequence)
        }

        private fun auftraege() = w.read { w.welt.jobs.openActivations(it, w.tenant) }.toSet()

        /** Die Kette nach einer Abweisung mit [code], während zu [geduldet] ein Ereignis ansteht. */
        fun mitGeduldetem(geduldet: RuleStand, code: ErrorCode) = listOf(
            "LOADED REJECTED p/${geduldet.version} RULE_PACKAGE_INTEGRITY_FAILED",
            "REJECTED p/${spaeter.sequence} $code",
        )

        /** Der Aufruf endet wie [art]; [treffer] zählt die Störungen, [folge] sind die Ereignisse danach. */
        fun pruefe(art: Art, stelle: String, folge: List<String>? = null, treffer: () -> Int) {
            val name = "$stelle ${art.name}"
            val ab = w.stand()
            val code = art.code
            if (code == null) {
                val failure = assertThrows<RuntimeException>(name) { instanz.activate(spaeter) }
                assertEquals(art.fehler()::class, failure::class, name)
            } else {
                assertEquals(code, assertThrows<BlfException>(name) { instanz.activate(spaeter) }.code, name)
            }
            val versuche = if (art.name == "Konflikt") RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS else 1
            assertEquals(versuche, treffer(), name)
            unveraendert(ab, name, folge)
        }

        /** Nichts ist aktiviert oder abgeschlossen; ohne [folge] führt die Kette kein Ereignis zu einem Stand. */
        fun unveraendert(ab: Int, name: String, folge: List<String>? = null) {
            if (folge == null) assertTrue(w.folge(ab).none { it.startsWith("LOADED") }, name)
            else assertEquals(folge, w.folge(ab), name)
            assertEquals(mapOf("p" to "1", "q" to "1"), w.aktive(), name)
            assertEquals(listOf("PUBLISHED", "DRAFT"), listOf(alt, spaeter).map(w::status), name)
            assertEquals(offen, auftraege(), name)
            assertEquals(emptyList<String>(), w.abbrueche(), name)
        }
    }

    /**
     * Fehler beim Lesen der Entgegennahme und der Schlüssel zum aktiven, zum früheren und zum Stand eines anderen
     * Pakets beenden die Aktivierung mit ihrem eigenen Ausgang, ohne Ereignis zu einem Stand, auch wenn ein
     * anderer früherer Stand den Abbruch belegt.
     *
     * @spec SPEC-041 f) (4) Fehler beim Lesen ist keine gescheiterte Prüfung
     * @spec SPEC-041 i) kein Ereignis bei einem Fehler der Datenhaltung
     */
    @Test
    fun `ein Fehler beim Lesen eines Stands gilt nicht als nicht ladend`() {
        for (stand in listOf("p/1", "q/1", "p/0")) {
            for (art in lesen) {
                val aufbau = Aufbau(belegt = true)
                var treffer = 0
                aufbau.w.vorLesen = {
                    if (it.art == "get" && it.table == RulePackageCatalog.RECEIPT && name(it.key) == stand) {
                        treffer++
                        throw art.fehler()
                    }
                }
                aufbau.pruefe(art, "Entgegennahme $stand") { treffer }
            }
            for (art in schluessel) {
                val aufbau = Aufbau(belegt = true)
                var treffer = 0
                aufbau.w.vorSchluessel = {
                    if (it == stand) {
                        treffer++
                        throw art.fehler()
                    }
                }
                aufbau.pruefe(art, "Schlüssel $stand") { treffer }
            }
        }
    }

    /**
     * Fehler beim Lesen der aktiven Zustände und der Liste früherer Stände beenden die Aktivierung, ebenso eine Seite,
     * der ein Satz fehlt.
     *
     * @spec SPEC-041 f) (4) und (5) Fehler beim Lesen ist keine gescheiterte Prüfung
     * @spec SPEC-005 Nr. 4
     */
    @Test
    fun `ein Fehler beim Lesen der Staende beendet die Aktivierung`() {
        val stellen = listOf(RulePackageCatalog.STATE to 0, RulePackageCatalog.LIFECYCLE to 1)
        for ((table, equals) in stellen) {
            for (art in lesen) for (lesart in listOf("count", "find")) {
                val aufbau = Aufbau()
                var treffer = 0
                aufbau.w.vorLesen = {
                    if (it.art == lesart && it.table == table && it.key.size == equals) {
                        treffer++
                        throw art.fehler()
                    }
                }
                aufbau.pruefe(art, "$lesart $table") { treffer }
            }
            val aufbau = Aufbau()
            aufbau.w.nachFind = { stelle, page ->
                if (stelle == "$table$equals") RecordPage(page.records.drop(1).filterNot(::fruehester)) else page
            }
            val ab = aufbau.w.stand()
            assertCode(nichtVerfuegbar) { aufbau.instanz.activate(aufbau.spaeter) }
            aufbau.unveraendert(ab, "Seite $table")
        }
    }

    /** Der Satz zu Stand 0; ohne ihn endet das Lesen der früheren Stände nicht vorzeitig mit dem Beleg. */
    private fun fruehester(row: Record) =
        row.fields["version"] == TypedValue.Text("0")

    /**
     * Der aktive Stand lädt nicht. Scheitert eine der drei Operationen der Aktivierungsaufträge, ist nichts aktiviert
     * und kein Auftrag ersetzt. Weisen Abschluss oder Anlage mit einem Code ab, führt die Kette je ein Ereignis zum
     * aktiven Stand und zur Abweisung; bei einem Ausfall der Transaktion und vor dem Lesen des Stands keines zu ihm.
     *
     * @spec SPEC-041 f) (4) offene Aktivierungsaufträge
     * @spec SPEC-041 i) Ereignis auch bei abgewiesener Aktivierung
     */
    @Test
    fun `ein Fehler an den Aktivierungsauftraegen beendet die Abloesung`() {
        for (operation in listOf("open", "update", "insert")) {
            for (art in datenhaltung) {
                val aufbau = Aufbau()
                aufbau.w.beschaedige(aufbau.alt)
                var treffer = 0
                aufbau.w.vorAuftrag = {
                    if (it == operation) {
                        treffer++
                        throw art.fehler()
                    }
                }
                val vermerkt = operation != "open" && art.name == "Code"
                val folge = if (vermerkt) aufbau.mitGeduldetem(aufbau.alt, nichtVerfuegbar) else null
                aufbau.pruefe(art, operation, folge) { treffer }
            }
        }
    }

    /**
     * Der aktive Stand lädt, der früheste nicht, und der aktive belegt den Abbruch. Weist die Anlage des Auftrags ab,
     * führt die Kette das Ereignis zum frühesten Stand vor dem der Abweisung.
     *
     * @spec SPEC-041 i) Ereignis auch bei abgewiesener Aktivierung
     */
    @Test
    fun `das Ereignis zu einem frueheren Stand uebersteht eine abgewiesene Anlage`() {
        val aufbau = Aufbau(belegt = true)
        aufbau.w.beschaedige(aufbau.frueher)
        var treffer = 0
        aufbau.w.vorAuftrag = {
            if (it == "insert") {
                treffer++
                throw BlfException(nichtVerfuegbar)
            }
        }
        val code = datenhaltung.single { it.name == "Code" }
        aufbau.pruefe(code, "insert", aufbau.mitGeduldetem(aufbau.frueher, nichtVerfuegbar)) { treffer }
    }

    /**
     * Alle Stände laden. Weist die Anlage eines Auftrags mit einem Code ab, endet die Aktivierung mit ihm ohne Ereignis,
     * und nichts ist aktiviert.
     *
     * @spec SPEC-041 i) Ereignis allein zu einem nicht ladenden Stand
     */
    @Test
    fun `ohne nicht ladenden Stand hinterlaesst eine abgewiesene Anlage kein Ereignis`() {
        val aufbau = Aufbau()
        var treffer = 0
        aufbau.w.vorAuftrag = {
            if (it == "insert") {
                treffer++
                throw BlfException(nichtVerfuegbar)
            }
        }
        aufbau.pruefe(datenhaltung.single { it.name == "Code" }, "insert", emptyList()) { treffer }
    }

    /**
     * Die Schlüsselquelle liest beim Laden des aktiven Stands einen abgelösten Stand von `q`, der nicht ladbar bzw.
     * geändert ist. Der aktive Stand gilt deshalb nicht als nicht ladend: Die Aktivierung endet mit dem Code.
     *
     * @spec SPEC-041 f) (4) Fehler beim Lesen ist keine gescheiterte Prüfung
     */
    @Test
    fun `ein nicht ladender Stand aus der Schluesselquelle loest den aktiven nicht ab`() {
        val codes = listOf(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        for (code in codes) {
            val w = AbloesungsWelt()
            val frueher = w.Instanz(ereignisse = listOf(SIGNAL, ALT))
            val gelesen = frueher.aktiv(paket("q", "0", prozesse = mapOf("anderes" to ALT)))
            frueher.aktiv(paket("q", "1"))
            frueher.aktiv(paket("p", "1", mapOf(T1 to wert("alt"))))
            val instanz = w.Instanz()
            val spaeter = instanz.submit(paket("p", "2", mapOf(T1 to wert("neu"))))
            if (code == ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) w.beschaedige(gelesen)
            val offen = w.offen()
            val ab = w.stand()
            var treffer = 0
            w.vorSchluessel = {
                if (it == "p/1") {
                    w.vorSchluessel = null
                    treffer++
                    instanz.catalog.activationStand(checkNotNull(w.transaktion), w.tenant, "q", gelesen.sequence)
                }
            }
            assertCode(code) { instanz.activate(spaeter) }
            assertEquals(1, treffer)
            assertEquals(listOf("REJECTED p/${spaeter.sequence} $code"), w.folge(ab))
            assertEquals(mapOf("p" to "1", "q" to "1"), w.aktive())
            assertEquals(offen, w.offen())
        }
    }

    /**
     * Der aktive Stand lädt nicht, und der Teilnehmer der Aktivierung liest einen abgelösten Stand von `q`, der
     * ebenfalls nicht lädt. Die Aktivierung endet mit dessen Code; die Kette führt zu beiden Ständen je ein Ereignis, und
     * nichts ist aktiviert.
     *
     * @spec SPEC-041 i) Ereignis auch bei abgewiesener Aktivierung, je Stand eines
     */
    @Test
    fun `das vorgemerkte Ereignis uebersteht einen nicht ladenden Stand beim Teilnehmer`() {
        val w = AbloesungsWelt()
        val instanz = w.Instanz()
        val gelesen = instanz.aktiv(paket("q", "0"))
        instanz.aktiv(paket("q", "1"))
        val alt = instanz.aktiv(paket("p", "1", mapOf(T1 to wert("alt"))))
        val spaeter = instanz.submit(paket("p", "2", mapOf(T1 to wert("neu"))))
        listOf(gelesen, alt).forEach(w::beschaedige)
        instanz.teilnehmerArbeit = { tx -> instanz.catalog.activationStand(tx, w.tenant, "q", gelesen.sequence) }
        val offen = w.offen()
        val ab = w.stand()
        val code = ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
        assertCode(code) { instanz.activate(spaeter) }
        assertEquals(listOf("LOADED REJECTED p/1 $code", "LOADED REJECTED q/0 $code"), w.folge(ab))
        assertEquals(mapOf("p" to "1", "q" to "1"), w.aktive())
        assertEquals(offen, w.offen())
    }

    /**
     * Der Satz der Entgegennahme eines früheren Stands nennt einen anderen Stand oder eine `sequence` über der des
     * neuen: Das Lesen ist unvollständig, der Stand gilt nicht als nicht ladend.
     *
     * @spec SPEC-005 Nr. 4 Fehler der Datenhaltung
     */
    @Test
    fun `ein unpassender Satz eines frueheren Stands beendet die Aktivierung`() {
        val saetze = mapOf(
            "version" to TypedValue.Text("anders"), "sequence" to TypedValue.Integer(99),
        )
        for ((spalte, wert) in saetze) {
            val aufbau = Aufbau(belegt = true)
            aufbau.w.nachEntgegennahme = { name, row ->
                if (name == "p/0") Record(row.fields + (spalte to wert)) else row
            }
            val ab = aufbau.w.stand()
            assertCode(nichtVerfuegbar) { aufbau.instanz.activate(aufbau.spaeter) }
            aufbau.unveraendert(ab, spalte)
        }
    }

    /**
     * Ersetzt ein anderer den Auftrag zwischen Lesen und Abschluss, läuft die Aktivierung neu und schließt jeden
     * Auftrag genau einmal.
     *
     * @spec SPEC-041 f) (4) offene Aktivierungsaufträge
     */
    @Test
    fun `ein gleichzeitig ersetzter Auftrag wiederholt die Abloesung`() {
        val aufbau = Aufbau()
        val w = aufbau.w
        w.beschaedige(aufbau.alt)
        w.ersetzenScheitert = 1
        val ab = w.stand()
        aufbau.instanz.activate(aufbau.spaeter)
        assertEquals(0, w.ersetzenScheitert)
        assertEquals(listOf(T1, T2).map { "p/${aufbau.alt.sequence}/$it" }, w.ersetzt.map(w::kurz).sorted())
        assertTrue(w.ersetzt.all { it.completed && it.version == 2L })
        assertEquals("2", w.aktive()["p"])
        assertEquals(2, w.folge(ab).size)
    }

    /**
     * Ohne gebundenen Zugang zu den Aufträgen ist ein nicht ladender Stand nicht ablösbar, auch nicht durch einen Stand
     * ohne Regel eines berechneten Attributs; ein ladender ist es. Die Kette führt das Ereignis zum nicht ladenden
     * Stand vor dem der Abweisung.
     *
     * @spec SPEC-041 f) (4) offene Aktivierungsaufträge
     * @spec SPEC-041 i) Ereignis auch bei abgewiesener Aktivierung
     */
    @Test
    fun `ohne Zugang zu den Auftraegen bleibt ein nicht ladender Stand aktiv`() {
        val code = ErrorCode.PORT_NOT_CONFIGURED
        for (regeln in listOf(false, true)) {
            val kaputt = Aufbau(zugang = false, regeln = regeln)
            kaputt.w.beschaedige(kaputt.alt)
            val ab = kaputt.w.stand()
            assertCode(code) { kaputt.instanz.activate(kaputt.spaeter) }
            kaputt.unveraendert(ab, "$regeln", kaputt.mitGeduldetem(kaputt.alt, code))
        }
        val heil = Aufbau(zugang = false, regeln = false)
        heil.instanz.activate(heil.spaeter)
        assertEquals("2", heil.w.aktive()["p"])
    }
}
