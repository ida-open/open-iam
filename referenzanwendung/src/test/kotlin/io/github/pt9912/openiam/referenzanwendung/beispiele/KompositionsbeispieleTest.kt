package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationReport
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TlsDeviation
import io.github.pt9912.openiam.blf.testing.ObservabilityContract
import io.github.pt9912.openiam.blf.testing.ObservabilitySubject
import io.github.pt9912.openiam.blf.testing.ReceivedSignal
import io.github.pt9912.openiam.blf.testing.SignalReceiver
import io.github.pt9912.openiam.blf.testing.memory.MemoryLifecycle
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList

/** Führt die Beispiele der Anleitung zur Komposition aus, die allein Ports brauchen; dahinter stehen Doubles. */
@Timeout(20)
class KompositionsbeispieleTest {
    /** @spec SPEC-428 Nr. 1 */
    @Test
    fun `Uebergaben und Anfragen folgen auf die Initialisierung und der Bericht erreicht die Ueberwachung`() {
        val framework = Beobachtet()
        val ablauf = framework.ablauf
        initialisieren(
            framework, InitializationRequest(), ablauf::add,
            { ablauf += "Übergaben ${framework.state()}" }, { ablauf += "Anfragen ${framework.state()}" },
        )
        assertEquals(
            listOf(
                "initialize", "Nicht erreichbar: MessagePublisher",
                "Abweichung der Transportabsicherung: tls.rsaMinBits, oidc", "Übergaben READY", "Anfragen READY",
            ),
            ablauf,
        )
    }

    /**
     * Danach darf dieselbe Komposition erneut initialisieren.
     *
     * @spec SPEC-428 Nr. 4
     * @spec SPEC-428 Nr. 5
     */
    @Test
    fun `eine gescheiterte Initialisierung nennt Code und Gegenstand und nimmt keine Anfragen an`() {
        val framework = Beobachtet()
        val ablauf = framework.ablauf
        framework.speicher.failNextInitialization(
            InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "AuditKeyProvider"),
        )
        val starten = {
            initialisieren(
                framework, InitializationRequest(), ablauf::add, { ablauf += "Übergaben" }, { ablauf += "Anfragen" },
            )
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<InitializationFailed> { starten() }.code)
        assertEquals(
            listOf("initialize", "Initialisierung gescheitert: PORT_NOT_CONFIGURED [AuditKeyProvider]"), ablauf,
        )
        assertEquals(LifecycleState.CREATED, framework.state())

        starten()
        assertEquals("Anfragen", ablauf.last())
    }

    /**
     * Die Bean ist weder vor noch während der Initialisierung bereit, nach einem Fehler auch nicht.
     *
     * @spec SPEC-428 Nr. 4
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `die Bean ist allein zwischen Initialisierung und Abschalten bereit`() {
        val framework = Beobachtet()
        val bean = FrameworkBean(framework, InitializationRequest())
        val waehrend = mutableListOf<Boolean>()
        framework.waehrend = { waehrend += bean.bereit }
        framework.speicher.failNextInitialization(InitializationFailed(ErrorCode.PORT_UNAVAILABLE))
        assertFalse(bean.bereit)
        assertEquals(ErrorCode.PORT_UNAVAILABLE, assertThrows<InitializationFailed> { bean.starten() }.code)
        assertFalse(bean.bereit)

        bean.starten()
        assertTrue(bean.bereit)
        assertEquals(listOf(false, false), waehrend)

        repeat(2) {
            bean.close()
            assertFalse(bean.bereit)
            assertEquals(LifecycleState.CLOSED, framework.state())
        }
    }

    /**
     * Ein Container ruft beim Abbruch des Starts auch `close`.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `die Bean schliesst auch nach einem gescheiterten Start`() {
        val framework = Beobachtet()
        val bean = FrameworkBean(framework, InitializationRequest())
        framework.speicher.failNextInitialization(InitializationFailed(ErrorCode.PORT_UNAVAILABLE))
        assertThrows<InitializationFailed> { bean.starten() }
        bean.close()
        assertFalse(bean.bereit)
        assertEquals(LifecycleState.CLOSED, framework.state())
    }

    /**
     * Aussteller mit Liste, für alle Mandanten und ohne Angabe, je mit einem Mandanten in und außerhalb der Liste, je
     * von der Anmeldung ausgewiesen und nicht.
     *
     * @spec SPEC-300 Nr. 2 c)
     * @spec SPEC-300 Nr. 2 e)
     */
    @Test
    fun `ein Mandant gilt nur wenn Anmeldung und Aussteller ihn tragen und erfasst wird allein der Aussteller`() {
        val gelten = setOf(LISTE to "werkstatt", ALLE to "werkstatt", ALLE to "lager")
        for (issuer in listOf(LISTE, ALLE, UNBEKANNT)) for (mandant in listOf("werkstatt", "lager")) {
            for (ausgewiesen in listOf(true, false)) {
                val erfasst = Abweisungen()
                val wer = Angemeldet(issuer, "person-1", setOf(if (ausgewiesen) mandant else "anderer"))
                val code = codeOf { bindung(erfasst).pruefen(wer, mandant, "aufruf-1") }
                val erlaubt = issuer to mandant in gelten
                val fall = "$issuer $mandant $ausgewiesen"
                assertEquals(if (erlaubt && ausgewiesen) null else ErrorCode.ACCESS_DENIED, code, fall)
                val erwartet = listOf(listOf(issuer, "person-1", mandant, "aufruf-1"))
                assertEquals(if (ausgewiesen && !erlaubt) erwartet else emptyList(), erfasst.eintraege, fall)
            }
        }
    }

    /**
     * Ein Wert ohne die Form einer Mandantenkennung wird ohne Kennung erfasst.
     *
     * @spec SPEC-300 Nr. 2 e)
     */
    @Test
    fun `scheitert das Erfassen gilt dessen Fehler und eine ungueltige Angabe wird abgewiesen`() {
        val wer = Angemeldet(LISTE, "person-1", setOf("lager", "kein Mandant"))
        val gestoert = object : IssuerRejectionPort {
            override fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String) =
                throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, codeOf { bindung(gestoert).pruefen(wer, "lager", "aufruf-1") })

        val erfasst = Abweisungen()
        assertEquals(ErrorCode.ACCESS_DENIED, codeOf { bindung(erfasst).pruefen(wer, "kein Mandant", "aufruf-2") })
        assertEquals(listOf(listOf(LISTE, "person-1", null, "aufruf-2")), erfasst.eintraege)

        assertThrows<IllegalArgumentException> { Geltung.Mandanten(emptySet()) }
        for (leer in listOf("", "  ")) assertThrows<IllegalArgumentException> { Geltung.AlleMandanten(leer) }
    }

    /**
     * @spec SPEC-480 Nr. 2
     * @spec SPEC-480 Nr. 3
     */
    @Test
    fun `der Sicherheitskontext entsteht aus den Angaben des geprueften Tokens`() {
        val mitArray = token("mandant" to "werkstatt", "rechte" to listOf("a b", "", "c", "c"))
        val kontext = anmeldung("rechte").kontext(mitArray, "aufruf-1")
        assertEquals(listOf(LISTE, "person-1", "unknown", "werkstatt", null, "aufruf-1"), with(kontext) {
            listOf(issuer, principalId, principalType, tenantId, identityId, correlationId)
        })
        assertEquals(setOf("a b", "c"), kontext.permissions)
        assertEquals(ANGEMELDET, kontext.authenticatedAt)
        val ohne = token("mandant" to listOf("werkstatt"), "scope" to "lesen", angemeldetUm = null)
        with(anmeldung(null).kontext(ohne, "aufruf-2")) {
            assertEquals(AUSGESTELLT, authenticatedAt)
            assertEquals(emptySet<String>(), permissions)
        }
        assertEquals(emptySet<String>(), anmeldung("rechte").kontext(ohne, "aufruf-3").permissions)
        assertEquals(setOf("lesen"), anmeldung("scope").kontext(ohne, "aufruf-4").permissions)
        val text = token("mandant" to "werkstatt", "scope" to " lesen  schreiben lesen")
        assertEquals(setOf("lesen", "schreiben"), anmeldung("scope").kontext(text, "aufruf-5").permissions)
    }

    /**
     * Erfasst wird allein ein Aufruf, der jede übrige Prüfung besteht: Mit einem unlesbaren Berechtigungsclaim entsteht
     * kein Eintrag, auch bei einem Mandanten außerhalb der Geltung des Ausstellers.
     *
     * @spec SPEC-300 Nr. 2 c)
     * @spec SPEC-300 Nr. 2 e)
     * @spec SPEC-480 Nr. 5
     */
    @Test
    fun `ohne genau einen zulaessigen Mandanten entsteht kein Sicherheitskontext`() {
        val erfasst = Abweisungen()
        fun code(vararg claims: Pair<String, Any>) =
            codeOf { anmeldung("rechte", erfasst).kontext(token(*claims), "aufruf-1") }
        assertEquals(ErrorCode.TENANT_CONTEXT_MISSING, code())
        for (leer in listOf("", emptyList<String>(), 7)) {
            assertEquals(ErrorCode.TENANT_CONTEXT_MISSING, code("mandant" to leer))
        }
        assertEquals(ErrorCode.TENANT_CONTEXT_AMBIGUOUS, code("mandant" to listOf("werkstatt", "lager")))
        for (falsch in listOf(7, listOf("a", 7))) {
            for (mandant in listOf("werkstatt", "lager")) {
                assertEquals(ErrorCode.ACCESS_DENIED, code("mandant" to mandant, "rechte" to falsch))
            }
        }
        assertEquals(emptyList<List<String?>>(), erfasst.eintraege)
        assertEquals(ErrorCode.ACCESS_DENIED, code("mandant" to "lager"))
        assertEquals(listOf(listOf(LISTE, "person-1", "lager", "aufruf-1")), erfasst.eintraege)
    }

    /** @spec SPEC-455 Nr. 7 */
    @Test
    fun `die gepufferte Telemetrie besteht ihren Vertrag`() {
        ObservabilityContract.run("beispiel-telemetrie") {
            val empfaenger = Empfaenger()
            val telemetrie = GepufferteTelemetrie(Signalpuffer(PLAETZE, empfaenger::annehmen), Clock { ANGEMELDET })
            ObservabilitySubject(
                telemetrie, empfaenger, PLAETZE, telemetrie::exportieren, telemetrie::imKontext,
            )
        }.assertPassed()
    }

    /**
     * Der volle Puffer verwirft das neue Signal. Was wartet, kommt an, sobald der Empfänger wieder erreichbar ist.
     *
     * @spec SPEC-455 Nr. 4
     */
    @Test
    fun `ein voller Puffer verwirft und haelt das Wartende bis der Empfaenger erreichbar ist`() {
        val empfaenger = Empfaenger()
        val puffer = Signalpuffer(2, empfaenger::annehmen)
        val telemetrie = GepufferteTelemetrie(puffer, Clock { ANGEMELDET })
        empfaenger.setReachable(false)
        for (name in listOf("eins", "zwei", "drei")) telemetrie.count(name, 1)
        telemetrie.exportieren()
        assertEquals(emptyList<ReceivedSignal>(), empfaenger.received())

        empfaenger.setReachable(true)
        telemetrie.exportieren()
        assertEquals(listOf("eins", "zwei"), empfaenger.received().map { (it as ReceivedSignal.Counter).name })
    }

    /** Das Double mit einem nicht erreichbaren Port und einer Abweichung im Bericht; [ablauf] hält die Folge fest. */
    private class Beobachtet(
        val speicher: MemoryLifecycle = MemoryLifecycle(null),
    ) : FrameworkLifecycle by speicher {
        val ablauf = mutableListOf<String>()
        var waehrend: () -> Unit = {}

        override fun initialize(request: InitializationRequest): InitializationReport {
            ablauf += "initialize"
            waehrend()
            return speicher.initialize(request).copy(
                unreachable = listOf("MessagePublisher"),
                tlsDeviations = listOf(TlsDeviation("tls.rsaMinBits", "oidc", "2048", "3000", "ENT-1")),
            )
        }
    }

    private class Abweisungen : IssuerRejectionPort {
        val eintraege = mutableListOf<List<String?>>()

        override fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String) {
            eintraege += listOf(issuer, principalId, tenantId?.value, correlationId)
        }
    }

    /** Empfänger, der die Signale des Beispiels in die Form des Testkits bringt. */
    private class Empfaenger : SignalReceiver {
        private val erhalten = CopyOnWriteArrayList<ReceivedSignal>()

        @Volatile
        private var erreichbar = true

        override fun received() = erhalten.toList()
        override fun setReachable(reachable: Boolean) { erreichbar = reachable }

        fun annehmen(signal: Signal) {
            check(erreichbar) { "Empfänger nicht erreichbar" }
            erhalten += when (signal) {
                is Signal.Zaehler -> ReceivedSignal.Counter(signal.name, signal.anzahl, signal.attribute)
                is Signal.Verteilung -> ReceivedSignal.Distribution(signal.name, signal.wert, signal.attribute)
                is Signal.Momentwert -> ReceivedSignal.Gauge(signal.name, signal.wert.value, signal.wert.attributes)
                is Signal.Eintrag -> with(signal.eintrag) { ReceivedSignal.Log(level, timestamp, message, fields) }
                is Signal.Abschnitt -> with(signal) {
                    ReceivedSignal.Span(
                        start.name, kontext.traceparent.split('-')[1], start.attributes, ergebnis,
                    )
                }
            }
        }
    }

    private fun bindung(abweisungen: IssuerRejectionPort) = Mandantenbindung(
        mapOf(
            LISTE to Geltung.Mandanten(setOf(TenantId("werkstatt"))),
            ALLE to Geltung.AlleMandanten("ENT-1"),
        ),
        abweisungen,
    )

    private fun anmeldung(berechtigungClaim: String?, abweisungen: IssuerRejectionPort = Abweisungen()) =
        Anmeldung(bindung(abweisungen), "mandant", berechtigungClaim)

    private fun token(vararg claims: Pair<String, Any>, angemeldetUm: Instant? = ANGEMELDET) =
        GeprueftesToken(LISTE, "person-1", AUSGESTELLT, angemeldetUm, mapOf(*claims))

    private fun codeOf(aufruf: () -> Unit): ErrorCode? =
        (runCatching(aufruf).exceptionOrNull())?.let { (it as BlfException).code }

    private companion object {
        const val LISTE = "https://liste.example"
        const val ALLE = "https://alle.example"
        const val UNBEKANNT = "https://unbekannt.example"
        const val PLAETZE = 20
        val ANGEMELDET: Instant = Instant.parse("2026-02-03T04:05:06Z")
        val AUSGESTELLT: Instant = Instant.parse("2026-02-03T05:06:07Z")
    }
}
