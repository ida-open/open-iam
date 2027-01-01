package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.ActivityExecutionContext
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Übergaben am echten Port im Ausführungskontext. Den Aufruf einer registrierten Activity prüft slice-297. */
class ActivityAllowlistTest {
    /**
     * Die Bereitschaft entscheidet vor der Activity-Sperre. Beide Abweisungen gehen jeder Lesung der Liste vor.
     * Dieselbe Liste wird außerhalb des Kontexts gelesen und übernommen.
     *
     * @spec SPEC-401 Nr. 3 d) Vorrang und Wirkung am AllowlistPort
     */
    @Test
    fun `vor der Abweisung wird die Liste weder gelesen noch uebernommen`() {
        for (raum in raeume) {
            val aufbau = Aufbau(raum)
            val liste = Leseprobe(aufbau.fixture.allowlist)
            for (bereit in listOf(false, true)) {
                aufbau.bereit = bereit
                ActivityExecutionContext.run { aufbau.abgewiesen(liste) }
                assertFalse(liste.gelesen)
            }
            assertEquals(AllowlistState(1, true), aufbau.port.apply(raum, liste))
            assertTrue(liste.gelesen)
        }
    }

    /**
     * Eine fehlende Installationskennung, ein gesperrter Mandant und eine doppelte Schlüsselkennung
     * entscheiden erst außerhalb des Kontexts. Auch eine bestehende Aktivierungssperre bleibt erhalten.
     *
     * @spec SPEC-401 Nr. 3 d) Abweisung vor Eingabeprüfung und Transaktion
     */
    @Test
    fun `die Sperre geht anderen Fehlern vor und laesst auch eine gesperrte Aktivierung unveraendert`() {
        for (raum in raeume) {
            val aufbau = Aufbau(raum)
            val liste = aufbau.fixture.allowlist
            aufbau.port.apply(raum, liste.take(1))
            aufbau.fixture.auditFailure = IllegalStateException()
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, aufbau.fixture.handoverCode { aufbau.port.apply(raum, liste) })
            assertFalse(aufbau.port.canActivate(raum))
            for (bereit in listOf(false, true)) {
                aufbau.bereit = bereit
                ActivityExecutionContext.run {
                    aufbau.abgewiesen(liste)
                    aufbau.abgewiesen(liste + liste)
                }
            }
            assertEquals(ErrorCode.ALLOWLIST_INVALID, aufbau.fixture.handoverCode { aufbau.port.apply(raum, liste + liste) })
            val gesperrt = Aufbau(raum, installationId = null)
            gesperrt.fixture.tenantStates = mapOf(gesperrt.fixture.tenant to TenantState.SUSPENDED)
            for (bereit in listOf(false, true)) {
                gesperrt.bereit = bereit
                ActivityExecutionContext.run { gesperrt.abgewiesen(liste) }
            }
            val code = if (raum is TransactionScope.Tenant) ErrorCode.TENANT_SUSPENDED
            else ErrorCode.INSTALLATION_CONFIGURATION_INVALID
            assertEquals(code, gesperrt.fixture.handoverCode { gesperrt.port.apply(raum, liste) })
        }
    }

    /**
     * Bei einer Angabe ohne Principal warnt der Port auch vor der Initialisierung. Die Activity-Abweisung hat
     * eine eigene Meldung. Die vollständigen Einträge nennen den Geltungsraum und keine übergebenen Werte.
     *
     * @spec SPEC-336 Nr. 1 Warnung wegen changedBy
     * @spec SPEC-128 operation und Geltungsraum
     * @spec SPEC-401 Nr. 3 d) Abweisung im Log
     */
    @Test
    fun `die Meldung der Abweisung und die Warnung wegen changedBy sind unabhaengig`() {
        val ohnePrincipal = Actor("system", "nicht-uebernehmen")
        val angaben = listOf(null, ohnePrincipal, Actor(CatalogFixture.ISSUER, "vertraulich"))
        for (raum in raeume) for (bereit in listOf(false, true)) for (imKontext in listOf(false, true)) {
            for (angabe in angaben) {
                val aufbau = Aufbau(raum)
                aufbau.bereit = bereit
                val eintraege = mitlesen {
                    val liste = aufbau.fixture.allowlist
                    when {
                        imKontext -> ActivityExecutionContext.run { aufbau.abgewiesen(liste, angabe) }
                        bereit -> assertEquals(AllowlistState(1, true), aufbau.port.apply(raum, liste, angabe))
                        else -> aufbau.abgewiesen(liste, angabe)
                    }
                }
                val feld = if (raum is TransactionScope.Tenant) "tenant_id=a" else "scope=installation"
                val erwartet = buildList {
                    if (angabe == ohnePrincipal) {
                        add("WARNING changedBy nennt keinen handelnden Principal operation=applyAllowlist $feld")
                    }
                    if (bereit && imKontext) {
                        add("WARNING Aufruf aus einer Activity abgewiesen code=ACCESS_DENIED operation=applyAllowlist $feld")
                    }
                }
                assertEquals(erwartet.sorted(), eintraege.sorted(), "$raum, bereit=$bereit, Kontext=$imKontext")
            }
        }
    }

    /**
     * Eine Übergabe aus einem bestehenden Thread gelingt während des Aufrufs. Die vom Aufruf gestarteten
     * Plattform- und virtuellen Threads und das Kind des virtuellen Threads bleiben gesperrt.
     *
     * @spec SPEC-401 Nr. 3 d) Vererbung und unabhängiger Thread
     * @spec SEC-57 Abweisung im Kontext und auf gestarteten Threads am AllowlistPort
     */
    @Test
    fun `die Sperre erreicht auch das Kind des virtuellen Threads und laesst andere Threads frei`() {
        val aufbau = Aufbau()
        Executors.newSingleThreadExecutor().use { unabhaengig ->
            unabhaengig.ausfuehren { }
            ActivityExecutionContext.run {
                aufbau.abgewiesen()
                Executors.newSingleThreadExecutor(Thread.ofPlatform().factory()).use { kind ->
                    kind.ausfuehren { aufbau.abgewiesen() }
                }
                kind().use { virtuell ->
                    virtuell.ausfuehren {
                        aufbau.abgewiesen()
                        kind().use { enkel -> enkel.ausfuehren { aufbau.abgewiesen() } }
                    }
                }
                unabhaengig.ausfuehren { aufbau.uebernehmen() }
            }
        }
    }

    /**
     * Zwei Aufrufe überlappen sich. Nach Rückkehr und Ausnahme des ersten können sein Kind und er selbst
     * wieder übergeben, während der zweite Aufruf und sein Kind noch gesperrt sind.
     *
     * @spec SPEC-401 Nr. 3 d) getrenntes Ende der Sperren
     */
    @Test
    fun `jeder Aufruf gibt seinen Thread und sein Kind am eigenen Ende frei`() {
        for (ausnahme in listOf(false, true)) {
            val zweiter = Aufbau()
            Executors.newSingleThreadExecutor().use { erster ->
                erster.ausfuehren { }
                kind().use { zweitesKind ->
                    ActivityExecutionContext.run {
                        zweiter.abgewiesen()
                        zweitesKind.ausfuehren { zweiter.abgewiesen() }
                        erster.ausfuehren { bisZumEnde(ausnahme) }
                        zweiter.abgewiesen()
                        zweitesKind.ausfuehren { zweiter.abgewiesen() }
                    }
                    zweitesKind.ausfuehren { zweiter.uebernehmen() }
                }
            }
        }
    }

    /**
     * Bei geschachtelten Aufrufen bleibt nach dem inneren Ende auch ein im inneren Aufruf gestartetes Kind
     * bis zum äußeren Ende gesperrt.
     *
     * @spec SPEC-401 Nr. 3 d) Dauer des äußeren Kontexts
     */
    @Test
    fun `der aeussere Aufruf bleibt nach Rueckkehr und Ausnahme des inneren wirksam`() {
        for (ausnahme in listOf(false, true)) {
            val aufbau = Aufbau()
            kind().use { aussen ->
                kind().use { innen ->
                    ActivityExecutionContext.run {
                        aussen.ausfuehren { aufbau.abgewiesen() }
                        aufruf(ausnahme) {
                            aufbau.abgewiesen()
                            innen.ausfuehren { aufbau.abgewiesen() }
                        }
                        aufbau.abgewiesen()
                        aussen.ausfuehren { aufbau.abgewiesen() }
                        innen.ausfuehren { aufbau.abgewiesen() }
                    }
                    aussen.ausfuehren { aufbau.uebernehmen() }
                    innen.ausfuehren { aufbau.uebernehmen() }
                    aufbau.uebernehmen()
                }
            }
        }
    }

    /**
     * Ein Kind übergibt vor und nach dem Ende des Aufrufs. Die Ausnahme erreicht den Aufrufer unverändert.
     *
     * @spec SPEC-401 Nr. 3 d) Ende bei Rückkehr und Ausnahme
     */
    @Test
    fun `der weiterlaufende Thread kann nach Rueckkehr und Ausnahme wieder uebergeben`() {
        bisZumEnde(false)
        bisZumEnde(true)
    }

    private fun bisZumEnde(ausnahme: Boolean) {
        val aufbau = Aufbau()
        kind().use { kind ->
            aufruf(ausnahme) {
                aufbau.abgewiesen()
                kind.ausfuehren { aufbau.abgewiesen() }
            }
            kind.ausfuehren { aufbau.uebernehmen() }
            aufbau.uebernehmen()
        }
    }

    private fun aufruf(ausnahme: Boolean, arbeit: () -> Unit) {
        if (!ausnahme) return ActivityExecutionContext.run(arbeit)
        val fehler = IllegalStateException()
        assertSame(fehler, assertThrows<IllegalStateException> {
            ActivityExecutionContext.run {
                arbeit()
                throw fehler
            }
        })
    }

    /** Der erste Auftrag erzeugt den Thread. Alle weiteren Aufträge laufen auf demselben Thread. */
    private fun kind() = Executors.newSingleThreadExecutor(Thread.ofVirtual().factory())

    private fun ExecutorService.ausfuehren(arbeit: () -> Unit) {
        submit(Runnable(arbeit)).get()
    }

    private class Aufbau(
        val raum: TransactionScope = TransactionScope.Installation,
        installationId: String? = CatalogFixture.INSTALLATION,
    ) {
        val fixture = CatalogFixture()
        var bereit = true
        val port = fixture.allowlistPort(installationId) { bereit }
        private var version = 0L

        fun abgewiesen(liste: List<AllowlistEntry> = fixture.allowlist, angabe: Actor? = null) {
            val transaktionen = fixture.executions
            val stand = fixture.records.rows
            val aktivierbar = port.canActivate(raum)
            val audit = fixture.audit
            val ketten = fixture.auditScopes.toMap()
            val erwartet = if (bereit) ErrorCode.ACCESS_DENIED else ErrorCode.NOT_INITIALIZED
            assertEquals(erwartet, fixture.handoverCode { port.apply(raum, liste, angabe) })
            assertEquals(transaktionen, fixture.executions)
            assertEquals(stand, fixture.records.rows)
            assertEquals(aktivierbar, port.canActivate(raum))
            assertEquals(audit, fixture.audit)
            assertEquals(ketten, fixture.auditScopes)
        }

        fun uebernehmen() {
            val liste = if (version % 2 == 0L) fixture.allowlist else emptyList()
            version++
            assertEquals(AllowlistState(version, true), port.apply(raum, liste))
        }
    }

    private class Leseprobe(private val liste: List<AllowlistEntry>) : AbstractList<AllowlistEntry>() {
        var gelesen = false

        override val size: Int get() = liste.size.also { gelesen = true }
        override fun isEmpty() = liste.isEmpty().also { gelesen = true }
        override fun get(index: Int) = liste[index].also { gelesen = true }
        override fun iterator() = liste.iterator().also { gelesen = true }
    }

    private fun mitlesen(arbeit: () -> Unit): List<String> {
        val logger = Logger.getLogger(TenantAllowlist::class.java.name)
        val meldungen = mutableListOf<String>()
        val sammler = object : Handler() {
            override fun publish(record: LogRecord) {
                meldungen += "${record.level.name} ${record.message}"
            }
            override fun close() = Unit
            override fun flush() = Unit
        }
        logger.addHandler(sammler)
        try {
            arbeit()
        } finally {
            logger.removeHandler(sammler)
        }
        return meldungen
    }

    private val raeume = listOf(TransactionScope.Tenant(CatalogFixture().tenant), TransactionScope.Installation)
}
