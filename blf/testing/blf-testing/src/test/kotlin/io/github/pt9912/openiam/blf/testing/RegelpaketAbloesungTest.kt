package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.ALT
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.SIGNAL
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T1
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T2
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T3
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.attribut
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.paket
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.wert
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.assertCode
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Aktivierung eines Regelpakets, wenn ein aktiver Stand nicht lädt, über `RulePackageCatalog` auf den gebundenen Fakes
 * ([AbloesungsWelt]). P ist das Paket `p` mit dem aktiven Stand 1 und dem späteren Stand 2, Q das Paket `q`.
 */
class RegelpaketAbloesungTest {
    private val beide = mapOf(T1 to wert("alt"), T2 to wert("bleibt"))
    private val neu = mapOf(T1 to wert("neu"), T2 to wert("bleibt"))

    /**
     * Stand 2 ändert allein die Regel an T1. Er ist aktiv und Stand 1 abgelöst, beide Typen erhalten einen Auftrag, und
     * die Kette führt vor der Aktivierung das Ereignis zu Stand 1 mit dem Akteur des Katalogs und der Korrelation des
     * Aufrufs.
     *
     * @spec SPEC-041 f) (4) aktiver Stand lädt nicht
     * @spec SPEC-041 i) Ereignis zum geduldeten Stand
     * @spec SPEC-461 Nr. 2 a)
     * @spec LH-FA-03.a Nr. 4
     */
    @Test
    fun `ein Stand mit geaendertem Inhalt wird abgeloest und jede Regel neu berechnet`() {
        val w = AbloesungsWelt()
        val instanz = w.Instanz()
        val alt = instanz.aktiv(paket("p", "1", beide))
        val spaeter = instanz.submit(paket("p", "2", neu))
        w.beschaedige(alt)
        val ab = w.stand()
        val context = w.welt.context(w.scope)
        instanz.activate(spaeter, context)

        assertEquals(mapOf("p" to "2"), w.aktive())
        assertEquals(listOf("RETIRED", "PUBLISHED"), listOf(alt, spaeter).map(w::status))
        assertEquals(setOf("p/${spaeter.sequence}/$T1", "p/${spaeter.sequence}/$T2"), w.offen())
        assertEquals(
            listOf("LOADED REJECTED p/1 RULE_PACKAGE_INTEGRITY_FAILED", "EXECUTED p/${spaeter.sequence}"), w.folge(ab),
        )
        val ereignis = w.ereignisse(ab).first()
        assertEquals(Actor("system", "catalog"), ereignis.actor)
        assertEquals(context.correlationId, ereignis.correlationId)
        assertEquals(alt.digest, ereignis.ruleApproval?.digest)
    }

    /**
     * Jede Weise, auf die die Prüfung beim Laden scheitert, löst Stand 1 ab; das Ereignis trägt ihren Code.
     *
     * @spec SPEC-041 f) (4) Entgegennahme, Nachweis, Schlüssel, Operation und Geltungsraum
     * @spec SPEC-041 i) Ereignis zum geduldeten Stand
     */
    @Test
    fun `jede gescheiterte Pruefung beim Laden laesst die Abloesung zu`() {
        fun nachweis(change: (String) -> String) = { w: AbloesungsWelt, alt: RuleStand ->
            w.welt.changeReceipt(w.scope, alt, "signatures", change)
            Unit
        }
        val integritaet = ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
        val faelle = listOf<Triple<String, (AbloesungsWelt, RuleStand) -> Unit, ErrorCode>>(
            Triple("Entgegennahme", { w, alt -> w.entferneEntgegennahme(alt) }, integritaet),
            Triple("unlesbar", nachweis { "kein json" }, integritaet),
            Triple("Schlüssel", nachweis { it.replace("\"${Freigabe.ERSTELLER}\",\"princ", "\"fremd\",\"princ")
                .replace("\"keyId\":\"${Freigabe.ERSTELLER}\"", "\"keyId\":\"fremd\"") }, integritaet),
            Triple("Unterschrift", nachweis { FALSCH.replace(it) { treffer -> treffer.value.dropLast(1) + "!" } },
                integritaet),
            Triple("Installation", nachweis { it.replace(KatalogWelt.INSTALLATION, "andere") },
                ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH),
            Triple("Mandant", nachweis { text -> text.replace(MANDANT, "\"tenantId\":\"anderer\"") },
                ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH),
        )
        for ((name, beschaedige, code) in faelle) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            val alt = instanz.aktiv(paket("p", "1", beide))
            val spaeter = instanz.submit(paket("p", "2", neu))
            beschaedige(w, alt)
            pruefeAbloesung(name, w, instanz, spaeter, "LOADED REJECTED p/1 $code")
        }
        val w = AbloesungsWelt()
        w.altstand(paket("p", "1", mapOf(T1 to """{"op":"unbekannt","args":[]}""", T2 to wert("bleibt"))))
        val instanz = w.Instanz()
        val spaeter = instanz.submit(paket("p", "2", neu))
        pruefeAbloesung("Operation", w, instanz, spaeter, "LOADED REJECTED p/1 $integritaet")
    }

    private fun pruefeAbloesung(
        name: String, w: AbloesungsWelt, instanz: AbloesungsWelt.Instanz, spaeter: RuleStand, vararg vorher: String,
    ) {
        val ab = w.stand()
        instanz.activate(spaeter)
        assertEquals(mapOf("p" to "2"), w.aktive(), name)
        assertEquals(listOf(T1, T2).map { "p/${spaeter.sequence}/$it" }.toSet(), w.offen(), name)
        assertEquals(vorher.toList() + "EXECUTED p/${spaeter.sequence}", w.folge(ab), name)
    }

    /**
     * Stand 1 besteht die Prüfung beim Laden, führt aber einen nicht mehr deklarierten Ereignistyp bzw. eine Regel an
     * einem nicht mehr registrierten Typ. Er wird ohne Ereignis abgelöst, seine offenen Aufträge enden, und die Arbeit
     * läuft danach bis ohne Rest.
     *
     * @spec SPEC-041 f) (4) Inhalt nicht ladbar und nicht typprüfbar, offene Aktivierungsaufträge
     * @spec SPEC-463 Nr. 5
     */
    @Test
    fun `ein nicht ladbarer oder nicht typpruefbarer Stand wird ohne Ereignis abgeloest`() {
        val faelle = mapOf(
            "Ereignistyp" to paket("p", "1", beide, prozesse = mapOf("warten" to ALT)),
            "Typ" to paket("p", "1", beide + (T3 to wert("weg"))),
        )
        for ((name, file) in faelle) {
            val w = AbloesungsWelt()
            w.Instanz(listOf(T1, T2, T3), listOf(SIGNAL, ALT)).aktiv(file)
            val instanz = w.Instanz()
            val alte = w.offen()
            pruefeAbloesung(name, w, instanz, instanz.submit(paket("p", "2", neu)))
            assertEquals(alte, w.ersetzt.filter { it.completed }.map(w::kurz).toSet(), name)
            arbeite(w, instanz)
            assertEquals(emptySet<String>(), w.offen(), name)
        }
    }

    /**
     * Führt Stand 2 keine Regel eines berechneten Attributs und ist kein Auftrag früherer Stände offen, wird Stand 1
     * nicht geladen: Die Kette führt allein die Aktivierung.
     *
     * @spec SPEC-041 f) (4) wann der abgelöste Stand geladen wird
     */
    @Test
    fun `ohne Regel und offenen Auftrag wird der abgeloeste Stand nicht geladen`() {
        val w = AbloesungsWelt()
        val instanz = w.Instanz()
        val alt = instanz.aktiv(paket("p", "1", prozesse = mapOf("warten" to SIGNAL)))
        val spaeter = instanz.submit(paket("p", "2"))
        w.beschaedige(alt)
        val ab = w.stand()
        instanz.activate(spaeter)
        assertEquals(mapOf("p" to "2"), w.aktive())
        assertEquals(listOf("EXECUTED p/${spaeter.sequence}"), w.folge(ab))
    }

    /**
     * Ein ladender Stand 1 wird mit Stand 2 verglichen: Allein T1 erhält einen Auftrag, die Aufträge von Stand 1
     * bleiben offen. Das gilt auch, wenn er einen Prozess führt und die aktivierende Komposition keinen
     * Prozesskern hat.
     *
     * @spec SPEC-461 Nr. 2 a) allein geänderte Regeln
     */
    @Test
    fun `ein ladender Stand gibt allein den geaenderten Regeln einen Auftrag`() {
        for (prozess in listOf(false, true)) {
            val w = AbloesungsWelt()
            val prozesse = if (prozess) mapOf("warten" to SIGNAL) else emptyMap()
            val alt = w.Instanz().aktiv(paket("p", "1", beide, prozesse = prozesse))
            val instanz = w.Instanz(ereignisse = if (prozess) null else listOf(SIGNAL))
            val spaeter = instanz.submit(paket("p", "2", neu))
            val ab = w.stand()
            instanz.activate(spaeter)
            assertEquals(
                setOf("p/${alt.sequence}/$T1", "p/${alt.sequence}/$T2", "p/${spaeter.sequence}/$T1"),
                w.offen(), "$prozess",
            )
            assertTrue(w.ersetzt.isEmpty())
            assertEquals(listOf("EXECUTED p/${spaeter.sequence}"), w.folge(ab))
        }
    }

    /**
     * Stand 1 lädt nicht, und Stand 2 ist selbst fehlerhaft: geänderter Inhalt, Zyklus über Q, fehlende Freigabe, eine
     * Prozessdefinition, die Q schon führt. Die Aktivierung endet mit dem Code zu Stand 2, Stand 1 bleibt aktiv.
     *
     * @spec SPEC-041 f) (4) Prüfungen des neuen Stands bleiben
     */
    @Test
    fun `ein fehlerhafter neuer Stand loest keinen nicht ladenden ab`() {
        for (fall in listOf("Inhalt", "Zyklus", "Freigabe", "Definition")) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            val alt = instanz.aktiv(paket("p", "1", beide))
            val prozess = mapOf("warten" to SIGNAL)
            instanz.aktiv(paket("q", "1", mapOf(T1 to attribut("label")), ziel = "marke", prozesse = prozess))
            val werte = if (fall == "Zyklus") mapOf(T1 to attribut("marke")) else neu
            val spaeter = instanz.submit(
                paket("p", "2", werte, prozesse = if (fall == "Definition") prozess else emptyMap()),
                freigabe = fall != "Freigabe",
            )
            w.beschaedige(alt)
            if (fall == "Inhalt") w.beschaedige(spaeter)
            val offen = w.offen()
            val code = when (fall) {
                "Inhalt" -> ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
                "Zyklus" -> ErrorCode.RULE_CYCLE_DETECTED
                "Definition" -> ErrorCode.PROCESS_DEFINITION_INVALID
                else -> ErrorCode.RULE_PACKAGE_NOT_APPROVED
            }
            assertCode(code) { instanz.activate(spaeter) }
            assertEquals(mapOf("p" to "1", "q" to "1"), w.aktive(), fall)
            assertEquals(offen, w.offen(), fall)
        }
    }

    /**
     * Die offenen Aufträge von Stand 1 und des Stands davor enden mit der Ablösung ohne weitere Aufgabe, der von Q und
     * ein Auftrag eines anderen Mandanten in der Antwort des Speichers bleiben. Die Arbeit läuft danach bis ohne Rest
     * und gibt jedem Objekt von T1 eine Aufgabe des neuen Stands, sofern dieser dort eine Regel führt.
     *
     * @spec SPEC-041 f) (4) offene Aktivierungsaufträge
     * @spec LH-FA-03.a Nr. 4
     * @spec SPEC-300 Nr. 5 fremder Aktivierungsauftrag
     */
    @Test
    fun `offene Auftraege bis zum abgeloesten Stand enden und die Arbeit laeuft durch`() {
        for (mitRegel in listOf(true, false)) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            val erster = instanz.aktiv(paket("p", "0", mapOf(T1 to wert("erster"))))
            val alt = instanz.aktiv(paket("p", "1", mapOf(T1 to wert("alt"))))
            val anderes = instanz.aktiv(paket("q", "1", mapOf(T1 to wert("q")), ziel = "marke"))
            val spaeter = instanz.submit(paket("p", "2", if (mitRegel) mapOf(T1 to wert("neu")) else emptyMap()))
            val vorher = w.read { w.welt.jobs.openActivations(it, w.tenant) }
            assertEquals(3, vorher.size)
            val eigene = vorher.filter { it.packageId == "p" }
            w.fremdeAuftraege = listOf(eigene.first().copy(tenantId = TenantId("fremd"), sequence = 0))
            w.beschaedige(erster)
            w.beschaedige(alt)
            instanz.activate(spaeter)

            val beendet = eigene.map { it.copy(completed = true, version = it.version + 1) }
            assertEquals(beendet.toSet(), w.ersetzt.toSet())
            val neue = if (mitRegel) setOf("p/${spaeter.sequence}/$T1") else emptySet()
            assertEquals(setOf("q/${anderes.sequence}/$T1") + neue, w.offen())
            assertTrue(vorher.single { it.packageId == "q" } in w.read { w.welt.jobs.openActivations(it, w.tenant) })

            val objekte = arbeite(w, instanz)
            val aufgaben = w.read { w.welt.jobs.list(it, w.tenant, null, null, null, 100) }
                .filter { it.ruleVersion.packageId == "p" }
            assertEquals(if (mitRegel) objekte else emptySet<UUID>(), aufgaben.map { it.objectId }.toSet())
            assertTrue(aufgaben.all { it.causeVersion == spaeter.sequence && it.ruleVersion.version == "2" })
            assertTrue(w.offen().isEmpty())
        }
    }

    /** Legt zwei Objekte von T1 an und fährt die Aktivierungsarbeit, bis kein Rest bleibt. */
    private fun arbeite(w: AbloesungsWelt, instanz: AbloesungsWelt.Instanz): Set<UUID> {
        val objects = MemoryObjectStore(null)
        val ids = setOf(UUID(0, 1), UUID(0, 2))
        w.read { tx ->
            ids.forEach { objects.insertFixture(tx, w.tenant, ObjectInstance(w.tenant, it, T1, "1", 1, emptyMap())) }
        }
        val work = RuleActivationWork(
            w.welt.unit, w.welt.welt.tenants, w.welt.jobs, objects, instanz.catalog::activationStand, w.welt.clock,
            w.welt.welt.counters, { true }, w.welt.audit, 1,
        )
        var runs = 0
        while (work.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(w.tenant)).more) check(++runs < 20)
        return ids
    }

    /**
     * Stand 1 lädt nicht und steht sowohl als abgelöster als auch als früherer Stand zur Abbruchliste an, die ein
     * heiler Stand belegt: Die Kette führt genau ein Ereignis zu ihm, in beiden Folgen des Lesens.
     *
     * @spec SPEC-041 i) je Stand ein Ereignis
     * @spec SPEC-005 Nr. 4
     */
    @Test
    fun `ein doppelt gelesener Stand erhaelt ein Ereignis`() {
        for ((heil, kaputt) in listOf("a" to "b", "b" to "a")) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            instanz.aktiv(paket("p", heil, beide, prozesse = mapOf("warten" to SIGNAL)))
            val alt = instanz.aktiv(paket("p", kaputt, beide, prozesse = mapOf("warten" to SIGNAL)))
            val spaeter = instanz.submit(paket("p", "c", neu, abbrueche = listOf("warten")))
            w.beschaedige(alt)
            val ab = w.stand()
            instanz.activate(spaeter)
            assertEquals(
                listOf("LOADED REJECTED p/$kaputt RULE_PACKAGE_INTEGRITY_FAILED", "EXECUTED p/${spaeter.sequence}"),
                w.folge(ab),
            )
        }
    }

    /**
     * Scheitert nach dem Lesen von Stand 1 der Teilnehmer, bleibt Stand 1 aktiv, und die Kette führt das Ereignis zu
     * ihm vor der Abweisung. Scheitert das Anhängen am Konflikt, gelingt der nächste Versuch mit je einem Ereignis.
     *
     * @spec SPEC-041 i) Ereignis auch bei abgewiesener Aktivierung
     */
    @Test
    fun `das Ereignis zum geduldeten Stand uebersteht Abweisung und Wiederholung`() {
        val w = AbloesungsWelt()
        val instanz = w.Instanz()
        val alt = instanz.aktiv(paket("p", "1", beide))
        val spaeter = instanz.submit(paket("p", "2", neu))
        w.beschaedige(alt)
        val offen = w.offen()
        val geduldet = "LOADED REJECTED p/1 RULE_PACKAGE_INTEGRITY_FAILED"
        var ab = w.stand()
        instanz.teilnehmerFehler = BlfException(ErrorCode.PROCESS_DEFINITION_INVALID)
        assertCode(ErrorCode.PROCESS_DEFINITION_INVALID) { instanz.activate(spaeter) }
        assertEquals(listOf(geduldet, "REJECTED p/${spaeter.sequence} PROCESS_DEFINITION_INVALID"), w.folge(ab))
        assertEquals(mapOf("p" to "1"), w.aktive())
        assertEquals(offen, w.offen())

        instanz.teilnehmerFehler = null
        var versuche = 0
        w.welt.scheitertAuditBei = { draft ->
            TransactionFailed(TransactionFailed.Kind.CONFLICT).takeIf { draft.outcome == "EXECUTED" && versuche++ == 0 }
        }
        ab = w.stand()
        instanz.activate(spaeter)
        assertEquals(2, versuche)
        assertEquals(listOf(geduldet, "EXECUTED p/${spaeter.sequence}"), w.folge(ab))
        assertEquals(mapOf("p" to "2"), w.aktive())
    }

    /**
     * Lädt der aktive Stand von Q nicht, weist die Aktivierung von P ab: bei geändertem Inhalt mit einem Ereignis, das
     * Q nennt, bei nicht ladbarem oder nicht typprüfbarem Inhalt mit `RULE_SNAPSHOT_UNAVAILABLE` und dem Ereignis zu P.
     *
     * @spec SPEC-041 f) (5) aktiver Stand eines anderen Pakets lädt nicht
     * @spec SPEC-463 Nr. 5
     */
    @Test
    fun `ein nicht ladender Stand eines anderen Pakets weist die Aktivierung ab`() {
        val marke = mapOf(T1 to wert("q"))
        val faelle = listOf(
            paket("q", "1", marke, "marke") to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            paket("q", "1", marke, "marke", mapOf("warten" to ALT)) to ErrorCode.RULE_SNAPSHOT_UNAVAILABLE,
            paket("q", "1", marke + (T3 to wert("q")), "marke") to ErrorCode.RULE_SNAPSHOT_UNAVAILABLE,
        )
        for ((file, code) in faelle) {
            val w = AbloesungsWelt()
            val frueher = w.Instanz(listOf(T1, T2, T3), listOf(SIGNAL, ALT))
            frueher.aktiv(paket("p", "1", beide))
            val q = frueher.aktiv(file)
            val instanz = w.Instanz()
            val spaeter = instanz.submit(paket("p", "2", neu))
            val inhalt = code == ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
            if (inhalt) w.beschaedige(q)
            val offen = w.offen()
            val ab = w.stand()
            assertCode(code) { instanz.activate(spaeter) }
            val ereignis = if (inhalt) "LOADED REJECTED q/1 $code" else "REJECTED p/${spaeter.sequence} $code"
            assertEquals(listOf(ereignis), w.folge(ab))
            assertEquals(mapOf("p" to "1", "q" to "1"), w.aktive())
            assertEquals(offen, w.offen())
        }
    }

    /**
     * Ist der Nachweis von Q der einer anderen Installation oder fehlt seine Entgegennahme, endet die Aktivierung von P
     * mit dem Code dazu. Ist Q nicht typprüfbar und Stand 2 selbst geändert, gilt der Code zu Q.
     *
     * @spec SPEC-041 f) (5) aktiver Stand eines anderen Pakets lädt nicht
     */
    @Test
    fun `der Code zum anderen Paket steht vor dem zum neuen Stand`() {
        val marke = mapOf(T1 to wert("q"))
        for (fall in listOf("Installation", "Entgegennahme", "Typ")) {
            val w = AbloesungsWelt()
            val q = w.Instanz(listOf(T1, T2, T3)).aktiv(
                paket("q", "1", if (fall == "Typ") marke + (T3 to wert("q")) else marke, "marke"),
            )
            val instanz = w.Instanz()
            val spaeter = instanz.submit(paket("p", "1", neu))
            val code = when (fall) {
                "Installation" -> ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH
                "Entgegennahme" -> ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED
                else -> ErrorCode.RULE_SNAPSHOT_UNAVAILABLE
            }
            when (fall) {
                "Installation" ->
                    w.welt.changeReceipt(w.scope, q, "signatures") { it.replace(KatalogWelt.INSTALLATION, "andere") }
                "Entgegennahme" -> w.entferneEntgegennahme(q)
                else -> w.beschaedige(spaeter)
            }
            val ab = w.stand()
            assertCode(code) { instanz.activate(spaeter) }
            val ereignis = if (fall == "Typ") "REJECTED p/${spaeter.sequence} $code" else "LOADED REJECTED q/1 $code"
            assertEquals(listOf(ereignis), w.folge(ab), fall)
            assertEquals(mapOf("q" to "1"), w.aktive(), fall)
        }
    }

    /**
     * Lädt allein Q nicht, löst der spätere Stand von Q ihn ab, danach gelingt die Aktivierung von P. Laden beide
     * nicht, wird jede Aktivierung mit dem Ereignis zum jeweils anderen Paket abgewiesen.
     *
     * @spec SPEC-041 f) (4) und (5)
     */
    @Test
    fun `ein nicht ladendes Paket wird zuerst abgeloest und zwei sperren einander`() {
        for (beideKaputt in listOf(false, true)) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            val p = instanz.aktiv(paket("p", "1", beide))
            val q = instanz.aktiv(paket("q", "1", mapOf(T1 to wert("q")), "marke"))
            val p2 = instanz.submit(paket("p", "2", neu))
            val q2 = instanz.submit(paket("q", "2", mapOf(T1 to wert("q2")), "marke"))
            w.beschaedige(q)
            if (!beideKaputt) {
                instanz.activate(q2)
                instanz.activate(p2)
                assertEquals(mapOf("p" to "2", "q" to "2"), w.aktive())
                continue
            }
            w.beschaedige(p)
            val ab = w.stand()
            for (stand in listOf(p2, q2)) {
                assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { instanz.activate(stand) }
            }
            assertEquals(mapOf("p" to "1", "q" to "1"), w.aktive())
            assertEquals(
                listOf("q", "p").map { "LOADED REJECTED $it/1 RULE_PACKAGE_INTEGRITY_FAILED" }, w.folge(ab),
            )
        }
    }

    private companion object {
        val FALSCH = Regex("\"signature\":\"[^\"]+")
        val MANDANT = Regex("\"tenantId\":\"[^\"]+\"")
    }
}
