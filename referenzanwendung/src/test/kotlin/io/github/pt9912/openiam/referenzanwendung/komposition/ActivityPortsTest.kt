package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OperatorBindingPort
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.ActivityExecutionContext
import io.github.pt9912.openiam.referenzanwendung.komposition.ActivityPorts.betreiber
import io.github.pt9912.openiam.referenzanwendung.komposition.ActivityPorts.eingang
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Jede ändernde Operation jeder produktiven Umsetzung im Ausführungskontext einer Activity. Die Ports hinter der
 * Umsetzung zeichnen jeden Zugriff auf; den Aufruf einer registrierten Activity prüft slice-297.
 */
class ActivityPortsTest {
    /**
     * Vor der Bereitschaft gilt deren Abweisung, danach die Sperre. Beide berühren keinen Port und lesen keine
     * übergebene Liste. Der Logeintrag nennt allein Code, Operation und Geltungsraum.
     *
     * @spec SPEC-401 Nr. 3 d) Vorrang, Wirkung und Log an jedem Driving Port
     * @spec SPEC-486 Nr. 1 b) und Nr. 3 Abweisung vor Arbeit und Geltungsraum
     * @spec SPEC-531 Nr. 3
     * @spec SPEC-484 Nr. 2
     * @spec SPEC-300 Nr. 2 e)
     * @spec SPEC-128 Felder der Abweisung
     * @spec SEC-57 Abweisung an den Driving Ports
     */
    @Test
    fun `im Kontext endet jede aendernde Operation nach der Bereitschaft und vor jeder Wirkung`() {
        for (umsetzung in ActivityPorts.alle) pruefeAbweisung(umsetzung)
    }

    private fun <P : Any> pruefeAbweisung(umsetzung: Umsetzung<P>) {
        for (bereit in listOf(false, true)) for (aufruf in umsetzung.aufrufe()) {
            if (!bereit && !umsetzung.mitBereitschaft) continue
            val stelle = "$umsetzung ${aufruf.operation} ${aufruf.eingabe}, bereit=$bereit"
            val (ausgang, log) = mitlesen { umsetzung.rufen(bereit, aufruf, ActivityExecutionContext::run) }
            if (bereit) {
                abgewiesen(ausgang, ErrorCode.ACCESS_DENIED, stelle)
                assertEquals(listOf(meldung(aufruf.log)), log, stelle)
            } else {
                nichtBereit(umsetzung, ausgang, stelle)
                assertEquals(emptyList<String>(), log, stelle)
            }
            assertEquals(emptyList<String>(), ausgang.ports, stelle)
            assertFalse(aufruf.liste?.gelesen ?: false, stelle)
        }
    }

    /**
     * Derselbe Aufruf erreicht ohne Kontext einen Port oder endet mit dem Fehler seiner Eingabe. Auch die übergebene
     * Liste wird dann gelesen.
     *
     * @spec SPEC-401 Nr. 3 d) allein Aufrufe aus dem Kontext
     */
    @Test
    fun `ohne Kontext entscheidet die Umsetzung selbst`() {
        for (umsetzung in ActivityPorts.alle) pruefeOhneKontext(umsetzung)
    }

    private fun <P : Any> pruefeOhneKontext(umsetzung: Umsetzung<P>) {
        for (aufruf in umsetzung.aufrufe()) {
            val stelle = "$umsetzung ${aufruf.operation} ${aufruf.eingabe}"
            val (ausgang, log) = mitlesen { umsetzung.rufen(true, aufruf) }
            freigegeben(ausgang, aufruf, stelle)
            aufruf.liste?.let { assertTrue(it.gelesen, stelle) }
            assertTrue(log.none { "Activity" in it }, stelle)
        }
    }

    /**
     * Lesende Operationen erreichen auch aus dem Kontext ihre Ports.
     *
     * @spec SPEC-401 Nr. 3 d) allein ändernde Operationen
     */
    @Test
    fun `lesende Operationen bleiben im Kontext zugaenglich`() {
        val lesend = ActivityPorts.alle.filter { it.lesend.isNotEmpty() }
        assertEquals(listOf("DefaultPseudonymizationRuns/PseudonymizationRunPort"), lesend.map { it.name })
        for (umsetzung in lesend) pruefeLesend(umsetzung)
    }

    private fun <P : Any> pruefeLesend(umsetzung: Umsetzung<P>) {
        for (aufruf in umsetzung.lesend) {
            val (ausgang, log) = mitlesen { umsetzung.rufen(true, aufruf, ActivityExecutionContext::run) }
            freigegeben(ausgang, aufruf, "$umsetzung ${aufruf.operation}")
            assertEquals(emptyList<String>(), log)
        }
    }

    /**
     * Die Sperre gilt auf einem vom Aufruf gestarteten Plattform-Thread, einem virtuellen und dessen Kind. Ein schon
     * laufender Thread ruft zur selben Zeit dieselbe Operation ungehindert.
     *
     * @spec SPEC-401 Nr. 3 d) gestartete Threads und unabhängige Aufrufer
     * @spec SEC-57 Abweisung auf gestarteten Threads
     */
    @Test
    fun `gestartete Threads sind an jeder Operation gesperrt und fremde frei`() {
        for (umsetzung in ActivityPorts.alle) pruefeThreads(umsetzung)
    }

    private fun <P : Any> pruefeThreads(umsetzung: Umsetzung<P>) {
        for (aufruf in umsetzung.aufrufe()) {
            val stelle = "$umsetzung ${aufruf.operation} ${aufruf.eingabe}"
            Executors.newSingleThreadExecutor().use { fremd ->
                fremd.auf { }
                ActivityExecutionContext.run {
                    plattform().use { kind ->
                        abgewiesen(umsetzung.rufen(true, aufruf, auf(kind)), ErrorCode.ACCESS_DENIED, stelle)
                    }
                    virtuell().use { kind ->
                        abgewiesen(umsetzung.rufen(true, aufruf, auf(kind)), ErrorCode.ACCESS_DENIED, stelle)
                        val vomEnkel = umsetzung.rufen(true, aufruf) { ruf ->
                            kind.auf { virtuell().use { enkel -> enkel.auf(ruf) } }
                        }
                        abgewiesen(vomEnkel, ErrorCode.ACCESS_DENIED, stelle)
                    }
                    freigegeben(umsetzung.rufen(true, aufruf, auf(fremd)), aufruf, stelle)
                }
            }
        }
    }

    /**
     * Ein Thread, der nach dem Ende des Aufrufs weiterlebt, ist wieder frei, nach einer Rückkehr und nach einer
     * Ausnahme.
     *
     * @spec SPEC-401 Nr. 3 d) Ende des Kontexts an jedem Driving Port
     */
    @Test
    fun `nach dem Ende der Activity ruft ihr Thread jede Operation wieder frei`() {
        for (umsetzung in ActivityPorts.alle) for (ausnahme in listOf(false, true)) pruefeEnde(umsetzung, ausnahme)
    }

    private fun <P : Any> pruefeEnde(umsetzung: Umsetzung<P>, ausnahme: Boolean) {
        for (aufruf in umsetzung.aufrufe()) {
            val stelle = "$umsetzung ${aufruf.operation} ${aufruf.eingabe}, Ausnahme=$ausnahme"
            virtuell().use { kind ->
                val ende = runCatching {
                    ActivityExecutionContext.run {
                        abgewiesen(umsetzung.rufen(true, aufruf, auf(kind)), ErrorCode.ACCESS_DENIED, stelle)
                        check(!ausnahme) { ABBRUCH }
                    }
                }
                assertEquals(if (ausnahme) ABBRUCH else null, ende.exceptionOrNull()?.message, stelle)
                freigegeben(umsetzung.rufen(true, aufruf, auf(kind)), aufruf, stelle)
            }
        }
    }

    /**
     * Eine Angabe zum Handelnden ohne Principal wird genau einmal gewarnt: vor der Bereitschaft und im Kontext neben
     * der Abweisung, sonst neben dem weiteren Verlauf. Keine Meldung nennt den übergebenen Wert.
     *
     * @spec SPEC-357 Nr. 2 Warnung auch bei einer Abweisung
     * @spec SPEC-401 Nr. 3 d) Abweisung der Betreiberübergabe
     * @spec SPEC-128 operation und Mandant
     */
    @Test
    fun `die Betreiberuebergabe warnt genau einmal und unabhaengig von der Abweisung`() {
        val bindung = ActivityPorts.bindung
        val feld = "operation=applyOperatorBindings tenant_id=${ActivityPorts.TENANT}"
        for (angabe in ActivityPorts.handelnde) for (liste in listOf(listOf(bindung), listOf(bindung, bindung))) {
            val spur = Spur()
            val port: OperatorBindingPort = spur.betreiber(true)
            spur.gebaut = true
            val ruf = { port.apply(TenantId(ActivityPorts.TENANT), liste, emptyList(), angabe) }
            val warnung = "WARNING changedBy nennt keinen handelnden Principal $feld"
            val warnungen = if (angabe == ActivityPorts.ohnePrincipal) listOf(warnung) else emptyList()

            val (imKontext, log) = mitlesen { runCatching { ActivityExecutionContext.run(ruf) } }
            abgewiesen(Ausgang(null, imKontext.exceptionOrNull(), spur.aufrufe), ErrorCode.ACCESS_DENIED, "$angabe")
            assertEquals(emptyList<String>(), spur.aufrufe)
            assertEquals(warnungen + meldung(feld), log)

            val (_, ohneKontext) = mitlesen { runCatching(ruf) }
            assertTrue(spur.aufrufe.isNotEmpty())
            assertEquals(warnungen, ohneKontext.filter { "changedBy" in it })
            assertTrue(ohneKontext.none { "nicht-uebernehmen" in it || "Activity" in it })
            pruefeVorBereitschaft(liste, angabe, warnungen)
        }
    }

    private fun pruefeVorBereitschaft(liste: List<OperatorBinding>, angabe: Actor?, warnungen: List<String>) {
        val umgebungen = listOf<(() -> Any?) -> Any?>({ it() }, ActivityExecutionContext::run)
        for (umgebung in umgebungen) {
            val spur = Spur()
            val port: OperatorBindingPort = spur.betreiber(false)
            spur.gebaut = true
            val (ergebnis, log) = mitlesen {
                runCatching { umgebung { port.apply(TenantId(ActivityPorts.TENANT), liste, emptyList(), angabe) } }
            }
            abgewiesen(Ausgang(null, ergebnis.exceptionOrNull(), spur.aufrufe), ErrorCode.NOT_INITIALIZED, "$angabe")
            assertEquals(emptyList<String>(), spur.aufrufe)
            assertEquals(warnungen, log)
        }
    }

    /**
     * Eine abgewiesene Nachricht gibt ihre Annahme zurück, sonst wartete das Abschalten auf sie.
     *
     * @spec SPEC-401 Nr. 3 d) Abweisung am MessageIntakePort
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `eine abgewiesene Nachricht bleibt nicht als offene Annahme stehen`() {
        val spur = Spur()
        val eingang = spur.eingang(true)
        spur.gebaut = true
        val nachricht = InboundMessage("ObjectChanged.v2", emptyMap(), byteArrayOf())
        val ausnahme = runCatching { ActivityExecutionContext.run { eingang.receive("fremd", nachricht) } }
        abgewiesen(Ausgang(null, ausnahme.exceptionOrNull(), spur.aufrufe), ErrorCode.ACCESS_DENIED, "receive")
        assertEquals(0, eingang.pendingDeliveries())
    }

    private fun meldung(felder: String) = "WARNING Aufruf aus einer Activity abgewiesen code=ACCESS_DENIED $felder"

    private fun nichtBereit(umsetzung: Umsetzung<*>, ausgang: Ausgang, stelle: String) {
        if (umsetzung.port != MessageIntakePort::class.java) {
            return abgewiesen(ausgang, ErrorCode.NOT_INITIALIZED, stelle)
        }
        assertNull(ausgang.ausnahme, stelle)
        assertEquals(IntakeResult.RETRY, ausgang.ergebnis, stelle)
    }

    /** Code, Text, Ursache und Klasse der Ausnahme; eine Unterklasse trüge eigene Felder. */
    private fun abgewiesen(ausgang: Ausgang, code: ErrorCode, stelle: String) {
        val ausnahme = ausgang.ausnahme
        assertEquals(BlfException::class.java, ausnahme?.javaClass, "$stelle: $ausnahme")
        ausnahme as BlfException
        assertEquals(code, ausnahme.code, stelle)
        assertEquals(BlfException(code).message, ausnahme.message, stelle)
        assertNull(ausnahme.cause, stelle)
        assertEquals(0, ausnahme.suppressed.size, stelle)
    }

    private fun freigegeben(ausgang: Ausgang, aufruf: Aufruf<*>, stelle: String) {
        if (aufruf.ohneKontext == null && aufruf.antwort == null) {
            return assertTrue(ausgang.ports.isNotEmpty(), "$stelle: ${ausgang.ausnahme}")
        }
        assertEquals(aufruf.ohneKontext, (ausgang.ausnahme as? BlfException)?.code, "$stelle: ${ausgang.ausnahme}")
        assertEquals(aufruf.antwort, ausgang.ergebnis, stelle)
        assertEquals(emptyList<String>(), ausgang.ports, stelle)
    }

    private fun plattform() = Executors.newSingleThreadExecutor(Thread.ofPlatform().factory())

    private fun virtuell() = Executors.newSingleThreadExecutor(Thread.ofVirtual().factory())

    private fun auf(faden: ExecutorService): (() -> Any?) -> Any? = { ruf -> faden.auf(ruf) }

    private fun <T> ExecutorService.auf(ruf: () -> T): T = try {
        submit(Callable { ruf() }).get()
    } catch (gescheitert: ExecutionException) {
        throw checkNotNull(gescheitert.cause)
    }

    /** Alle Einträge des Frameworks während [arbeit], vom Systemlogger und vom gebundenen Beobachter. */
    private fun <T> mitlesen(arbeit: () -> T): Pair<T, List<String>> {
        val meldungen = mutableListOf<String>()
        val sammler = object : Handler() {
            override fun publish(record: LogRecord) {
                meldungen += "${record.level.name} ${record.message}"
            }

            override fun close() = Unit
            override fun flush() = Unit
        }
        ActivityPorts.beobachtet.clear()
        WURZEL.addHandler(sammler)
        val ergebnis = try {
            arbeit()
        } finally {
            WURZEL.removeHandler(sammler)
        }
        return ergebnis to meldungen + ActivityPorts.beobachtet
    }

    private companion object {
        const val ABBRUCH = "Ende der Activity"
        val WURZEL: Logger = Logger.getLogger("io.github.pt9912.openiam")
    }
}
