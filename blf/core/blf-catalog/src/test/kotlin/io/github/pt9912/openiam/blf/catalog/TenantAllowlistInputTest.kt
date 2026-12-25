package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ISSUER
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

/** Was die Übergabe der Freigeberschlüssel mit `changedBy` und mit den Zeichen von `keyId` und `principal` macht. */
class TenantAllowlistInputTest {
    /**
     * Das Ereignis nennt bei `EXECUTED` und `REJECTED` den Principal der Angabe, sonst den Systemakteur, und keine
     * Angabe macht die Liste ungültig. Eine mitgegebene Angabe ohne Principal meldet das Log je Übergabe einmal ohne
     * ihren Wert: auch ohne Änderung, bei jeder Abweisung, nach einem Konflikt und bei gescheiterter Erfassung.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 3
     */
    @Test
    fun `das Ereignis nennt allein einen handelnden Principal und das Log meldet jede andere Angabe einmal`() {
        val angaben = KEINER + mapOf("fehlt" to null, "Principal" to U, "Principal mit U+0000" to MIT_NUL)
        assertAll(RAEUME.flatMap { (raum, felder) -> angaben.flatMap { (name, angabe) ->
            val akteur = if (name in KEINER || angabe == null) SYSTEM else angabe
            Uebergabe.entries.filter { it != Uebergabe.GESPERRT || raum is TransactionScope.Tenant }.map { art ->
                {
                    val aufbau = Aufbau(raum)
                    val meldungen = aufbau.uebergeben(art, angabe)
                    val neu = aufbau.fixture.audit.drop(1)
                    assertEquals(listOfNotNull(art.outcome).map { it to akteur }, neu.map { it.outcome to it.actor }, "$name, $art")
                    assertTrue(name !in KEINER || neu.none { WERT in text(it) }, "$name, $art: Wert im Ereignis")
                    val meldung = "$MELDUNG_TEXT operation=applyAllowlist $felder"
                    assertEquals(listOf(meldung).takeIf { name in KEINER }.orEmpty(), meldungen, "$raum, $name, $art")
                    assertEquals(art != Uebergabe.NICHT_ERFASST, aufbau.port.canActivate(raum), "$raum, $name, $art")
                }
            }
        } })
    }

    /**
     * Der Logeintrag zu einer Übergabe für die Installation trägt `scope` statt `tenant_id`, auch wenn sie ohne
     * gültige Kennung der Installation abgewiesen wird.
     *
     * @spec SPEC-128
     */
    @Test
    fun `der Logeintrag zur Installation nennt scope statt des Mandanten`() {
        val fixture = CatalogFixture()
        val meldungen = mitlesen {
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, fixture.handoverCode {
                fixture.allowlistPort(installationId = null)
                    .apply(TransactionScope.Installation, fixture.allowlist, KEINER.getValue("issuer system"))
            })
        }
        assertEquals(listOf("$MELDUNG_TEXT operation=applyAllowlist scope=installation"), meldungen)
    }

    /**
     * Ein Zeichen, das ein Audit-Ereignis bzw. ein Principal nicht führt, macht die Liste ungültig, an jeder Stelle der
     * Liste. Erfasst ist genau eine Abweisung, die weder `keyId` noch `principal` der Liste nennt; der bisherige Stand
     * gilt weiter, und eine Aktivierung gegen ihn gelingt.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein ausgeschlossenes Zeichen in keyId oder principal macht die Liste ungueltig und sperrt nichts`() {
        val ausgeschlossen = mapOf("Surrogat" to "\uD800", "U+FFFF" to "\uFFFF", "U+FDD0" to "\uFDD0")
        val formen = buildMap<String, (AllowlistEntry) -> AllowlistEntry> {
            for ((name, zeichen) in ausgeschlossen) {
                put("keyId $name") { it.copy(keyId = WERT + zeichen) }
                put("issuer $name") { it.copy(principal = Actor(WERT + zeichen, WERT)) }
                put("principalId $name") { it.copy(principal = Actor(ISSUER, WERT + zeichen)) }
            }
            put("issuer U+0000") { it.copy(principal = Actor("$WERT\u0000", WERT)) }
        }
        assertAll(formen.flatMap { (name, form) ->
            listOf(true, false).map { zuerst ->
                {
                    val aufbau = Aufbau()
                    val fixture = aufbau.fixture
                    val catalog = fixture.catalog(aufbau.port)
                    val datei = fixture.pkg()
                    val stand = catalog.submit(fixture.context(), datei, fixture.approval(datei)).stand
                    val vorher = fixture.audit.size
                    val ungueltig = form(NEU.entry("neu", U))
                    val liste = if (zuerst) listOf(ungueltig) + fixture.allowlist else fixture.allowlist + ungueltig

                    assertEquals(ErrorCode.ALLOWLIST_INVALID, fixture.handoverCode { aufbau.uebergeben(liste) }, name)

                    val event = fixture.audit.drop(vorher).single()
                    assertEquals("ALLOWLIST_CHANGE" to "REJECTED", event.action to event.outcome, name)
                    assertNull(event.allowlistChange, name)
                    assertFalse(WERT in text(event), name)
                    assertEquals(1L to fixture.allowlist.toSet(), aufbau.stand(), name)
                    assertEquals(stand, catalog.activate(fixture.context(), stand.packageId, stand.version, stand.digest), name)
                }
            }
        })
    }

    /**
     * Ausgeschlossen sind allein die genannten Zeichen: U+0000 in `keyId` und in `principalId`, ein Surrogatpaar und
     * der Aussteller `system` eines Schlüssels machen die Liste nicht ungültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `zulaessige Zeichen und der Aussteller system eines Schluessels werden uebernommen`() {
        val formen = mapOf<String, (AllowlistEntry) -> AllowlistEntry>(
            "keyId U+0000" to { it.copy(keyId = "neu\u0000") },
            "principalId U+0000" to { it.copy(principal = Actor(ISSUER, "neu\u0000")) },
            "Surrogatpaar" to { it.copy(keyId = "neu\uD83D\uDE00", principal = Actor(ISSUER, "neu\uD83D\uDE00")) },
            "issuer system" to { it.copy(principal = Actor("system", "neu")) },
        )
        assertAll(formen.map { (name, form) ->
            {
                val aufbau = Aufbau()
                val liste = aufbau.fixture.allowlist + form(NEU.entry("neu", U))
                assertEquals(AllowlistState(2, true), aufbau.uebergeben(liste), name)
                assertEquals(2L to liste.toSet(), aufbau.stand(), name)
                assertTrue(aufbau.port.canActivate(aufbau.raum), name)
            }
        })
    }

    private enum class Uebergabe(val outcome: String?, val code: ErrorCode? = null) {
        AENDERUNG("EXECUTED"), UNGUELTIG("REJECTED", ErrorCode.ALLOWLIST_INVALID), OHNE_AENDERUNG(null),
        NACH_KONFLIKT("EXECUTED"), GESPERRT(null, ErrorCode.TENANT_SUSPENDED),
        NICHT_ERFASST(null, ErrorCode.PERSISTENCE_UNAVAILABLE),
        VOR_INITIALISIERUNG(null, ErrorCode.NOT_INITIALIZED),
    }

    /** Ein Geltungsraum mit zwei übernommenen Schlüsseln; ihre Übernahme ist das erste Ereignis. */
    private class Aufbau(val raum: TransactionScope = MANDANT) {
        val fixture = CatalogFixture()
        private var initialized = true
        val port = fixture.allowlistPort { initialized }
        val geaendert = fixture.allowlist + NEU.entry("neu", U)

        init {
            uebergeben(fixture.allowlist)
        }

        fun uebergeben(liste: List<AllowlistEntry>, angabe: Actor? = null) =
            port.apply(raum, liste, angabe)

        fun stand() = fixture.read(raum) { tx -> port.current(tx, raum) }.let { it.version to it.entries.toSet() }

        /** Übergibt nach [art] und liefert die Meldungen; Fehlercode und Stand danach folgen aus [art]. */
        fun uebergeben(art: Uebergabe, angabe: Actor?): List<String> {
            val liste = when (art) {
                Uebergabe.OHNE_AENDERUNG -> fixture.allowlist.reversed()
                Uebergabe.UNGUELTIG -> geaendert + NEU.entry("neu", U)
                else -> geaendert
            }
            when (art) {
                Uebergabe.NACH_KONFLIKT -> fixture.conflicts = 1
                Uebergabe.GESPERRT -> fixture.tenantStates = mapOf(fixture.tenant to TenantState.SUSPENDED)
                Uebergabe.NICHT_ERFASST -> fixture.auditFailure = IllegalStateException("Audit nicht erreichbar")
                Uebergabe.VOR_INITIALISIERUNG -> initialized = false
                else -> Unit
            }
            val meldungen = mitlesen {
                if (art.code == null) uebergeben(liste, angabe)
                else assertEquals(art.code, fixture.handoverCode { uebergeben(liste, angabe) }, art.name)
            }
            assertEquals(0, fixture.conflicts)
            val erwartet = if (art.outcome == "EXECUTED") 2L to geaendert.toSet() else 1L to fixture.allowlist.toSet()
            assertEquals(erwartet, stand(), art.name)
            return meldungen
        }
    }

    private companion object {
        const val WERT = "uebergebener-wert"
        const val MELDUNG_TEXT = "WARNING changedBy nennt keinen handelnden Principal"
        val MANDANT = TransactionScope.Tenant(CatalogFixture().tenant)

        /** Je Geltungsraum das Feld, das ihn im Logeintrag nennt. */
        val RAEUME = mapOf(MANDANT to "tenant_id=a", TransactionScope.Installation to "scope=installation")
        val SYSTEM = Actor("system", "allowlist")
        val U = Actor(ISSUER, "person")
        val MIT_NUL = Actor(ISSUER, "person\u0000")
        val NEU = TestKey()

        /** Je Klasse eine Angabe, die keinen handelnden Principal nennt. */
        val KEINER: Map<String, Actor> = buildMap {
            val nichts = mapOf(
                "leer" to "", "Leerraum" to " \u0009\u2003", "Surrogat" to "$WERT\uD800", "U+FFFF" to "$WERT\uFFFF",
                "U+FDD0" to "$WERT\uFDD0",
            )
            for ((klasse, text) in nichts) {
                put("issuer $klasse", Actor(text, WERT))
                put("principalId $klasse", Actor(WERT, text))
            }
            put("issuer U+0000", Actor("$WERT\u0000", WERT))
            put("issuer system", Actor("system", "$WERT-provisioning-worker"))
        }

        fun text(event: AuditEventDraft) = CanonicalJson.write(AuditJson.eventContent(event, CatalogFixture.INSTALLATION))

        /** Führt [action] aus und liefert jede Meldung der Übernahme ab `WARNING` mit ihrer Stufe. */
        fun mitlesen(action: () -> Unit): List<String> {
            val meldungen = mutableListOf<String>()
            val logger = Logger.getLogger(TenantAllowlist::class.java.name)
            val sammler = object : Handler() {
                override fun publish(record: LogRecord) {
                    if (record.level.intValue() >= Level.WARNING.intValue()) {
                        meldungen += "${record.level.name} ${record.message}"
                    }
                }
                override fun flush() = Unit
                override fun close() = Unit
            }
            logger.addHandler(sammler)
            try {
                action()
            } finally {
                logger.removeHandler(sammler)
            }
            return meldungen
        }
    }
}
