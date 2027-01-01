package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.ALT
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.SIGNAL
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T1
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T2
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.T3
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.paket
import io.github.pt9912.openiam.blf.testing.AbloesungsWelt.Companion.wert
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.assertCode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Abbruchliste `processAborts` eines neuen Stands von `p` bei nicht ladenden früheren Ständen, mit dem Prozesskern als
 * Teilnehmer auf den gebundenen Fakes ([AbloesungsWelt]); der Abbruch ist die Zeile in `blf_process_abort`.
 */
class RegelpaketAbloesungAbbruchTest {
    private val warten = mapOf("warten" to SIGNAL)

    /**
     * Der nicht ladende Stand und ein heiler führten die Definition; der heile belegt sie in beiden Folgen des Lesens.
     *
     * @spec SPEC-005 Nr. 4 Beleg bei nicht lesbarem früheren Stand
     */
    @Test
    fun `ein heiler frueherer Stand belegt den Abbruch neben einem nicht ladenden`() {
        for ((heil, kaputt) in listOf("a" to "b", "b" to "a")) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            instanz.aktiv(paket("p", heil, prozesse = warten))
            w.beschaedige(instanz.aktiv(paket("p", kaputt, prozesse = warten)))
            val spaeter = instanz.aktiv(paket("p", "c", abbrueche = listOf("warten")))
            assertEquals(mapOf("p" to "c"), w.aktive())
            assertEquals(listOf("warten unter ${spaeter.sequence}"), w.abbrueche())
        }
    }

    /**
     * Allein ein unveränderter früherer Stand führte die Definition; seinen Typ registriert bzw. seinen Ereignistyp
     * deklariert die Anwendung nicht mehr. Er belegt sie ohne Ereignis zu einem früheren Stand.
     *
     * @spec SPEC-005 Nr. 4 allein auf den Aufbau gelesen
     */
    @Test
    fun `ein frueherer Stand belegt den Abbruch ohne seine Typen und Ereignistypen`() {
        val faelle = listOf(
            paket("p", "0", mapOf(T3 to wert("weg")), prozesse = warten),
            paket("p", "0", prozesse = mapOf("warten" to ALT)),
        )
        for (file in faelle) {
            val w = AbloesungsWelt()
            val frueher = w.Instanz(listOf(T1, T2, T3), listOf(SIGNAL, ALT))
            frueher.aktiv(file)
            frueher.aktiv(paket("p", "1"))
            val instanz = w.Instanz()
            val spaeter = instanz.submit(paket("p", "2", abbrueche = listOf("warten")))
            val ab = w.stand()
            instanz.activate(spaeter)
            assertEquals(listOf("warten unter ${spaeter.sequence}"), w.abbrueche())
            assertEquals(listOf("EXECUTED p/${spaeter.sequence}"), w.folge(ab))
        }
    }

    /**
     * Allein der nicht ladende Stand 1 führte die Definition: Die Aktivierung endet mit seinem Code, bei geändertem
     * Inhalt und fehlender Entgegennahme mit einem Ereignis zu ihm, bei nicht lesbarem Aufbau mit dem zu Stand 2.
     *
     * @spec SPEC-005 Nr. 4 unbelegt bei nicht lesbarem früheren Stand
     * @spec SPEC-041 i) Stand ohne Entgegennahme
     */
    @Test
    fun `ein allein vom nicht ladenden Stand gefuehrter Abbruch wird abgewiesen`() {
        val eingriffe = listOf<(AbloesungsWelt, RuleStand) -> Unit>(
            { w, alt -> w.beschaedige(alt) }, { w, alt -> w.entferneEntgegennahme(alt) },
        )
        for (eingriff in eingriffe) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            val alt = instanz.aktiv(paket("p", "1", prozesse = warten))
            val spaeter = instanz.submit(paket("p", "2", abbrueche = listOf("warten")))
            eingriff(w, alt)
            pruefeAbweisung(
                w, instanz, spaeter, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                "LOADED REJECTED p/1 RULE_PACKAGE_INTEGRITY_FAILED",
            )
        }
        val w = AbloesungsWelt()
        val aufbau = paket("p", "1", prozesse = warten).decodeToString().replace("WAIT_FOR_EVENT", "UNBEKANNT")
        w.altstand(aufbau.toByteArray())
        val instanz = w.Instanz()
        val spaeter = instanz.submit(paket("p", "2", abbrueche = listOf("warten")))
        pruefeAbweisung(
            w, instanz, spaeter, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE,
            "REJECTED p/${spaeter.sequence} RULE_SNAPSHOT_UNAVAILABLE",
        )
    }

    /**
     * Zwei frühere Stände laden mit verschiedenen Codes nicht, keiner belegt die Definition: Die Aktivierung endet mit
     * dem Code des zuerst gelesenen, und die Kette führt zu jedem ein Ereignis in der Folge des Lesens.
     *
     * @spec SPEC-005 Nr. 4 unbelegt bei nicht lesbarem früheren Stand
     * @spec SPEC-041 i) je Stand ein Ereignis
     */
    @Test
    fun `bei zwei nicht ladenden frueheren Staenden gilt der Code des zuerst gelesenen`() {
        val codes = listOf(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)
        for (folge in listOf(codes, codes.reversed())) {
            val w = AbloesungsWelt()
            val instanz = w.Instanz()
            val staende = listOf("0", "1").map { instanz.aktiv(paket("p", it, prozesse = warten)) }
            val spaeter = instanz.submit(paket("p", "2", abbrueche = listOf("warten")))
            staende.zip(folge).forEach { (stand, code) ->
                if (code == ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) w.beschaedige(stand)
                else w.welt.changeReceipt(w.scope, stand, "signatures") {
                    it.replace(KatalogWelt.INSTALLATION, "andere")
                }
            }
            pruefeAbweisung(
                w, instanz, spaeter, folge.first(), "LOADED REJECTED p/0 ${folge[0]}",
                "LOADED REJECTED p/1 ${folge[1]}",
            )
        }
    }

    private fun pruefeAbweisung(
        w: AbloesungsWelt, instanz: AbloesungsWelt.Instanz, stand: RuleStand, code: ErrorCode,
        vararg ereignisse: String,
    ) {
        val ab = w.stand()
        assertCode(code) { instanz.activate(stand) }
        assertEquals(ereignisse.toList(), w.folge(ab))
        assertEquals(mapOf("p" to "1"), w.aktive())
        assertEquals(emptyList<String>(), w.abbrueche())
    }

    /**
     * Sind alle früheren Stände lesbar und führte keiner die Definition, ist die Angabe ungültig. Lädt Stand 1 nicht
     * und führt sein Nachfolger die Definition, ohne sie abzubrechen, belegt dieser sie für den Stand danach.
     *
     * @spec SPEC-005 Nr. 4
     */
    @Test
    fun `eine unbekannte Angabe ist ungueltig und der Nachfolger belegt den Abbruch`() {
        val w = AbloesungsWelt()
        val instanz = w.Instanz()
        val alt = instanz.aktiv(paket("p", "1", prozesse = warten))
        val unbekannt = instanz.submit(paket("p", "2", abbrueche = listOf("fremd")))
        pruefeAbweisung(
            w, instanz, unbekannt, ErrorCode.PROCESS_DEFINITION_INVALID,
            "REJECTED p/${unbekannt.sequence} PROCESS_DEFINITION_INVALID",
        )
        w.beschaedige(alt)
        instanz.aktiv(paket("p", "3", prozesse = warten))
        assertEquals(emptyList<String>(), w.abbrueche())
        val letzter = instanz.aktiv(paket("p", "4", abbrueche = listOf("warten")))
        assertEquals(listOf("warten unter ${letzter.sequence}"), w.abbrueche())
    }
}
