package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OperatorBindingPort
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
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
import org.junit.jupiter.api.assertThrows

/**
 * `changedBy` der Betreiberübergabe über der Datenhaltung im Speicher: wann das Entfernen eines Ziels einen
 * handelnden Principal verlangt, wen das Ereignis nennt und wann das Log eine Angabe meldet. Jeder Fall einer Tabelle
 * läuft in einem frischen [Aufbau]; jede Angabe, die keinen Principal nennt, trägt [WERT], soweit sie ein Zeichen hat.
 */
class OperatorBindingActorTest {
    /**
     * Ohne `changedBy` und mit jeder Angabe, die keinen handelnden Principal nennt, wird das Entfernen eines Ziels
     * abgewiesen; das eine Ereignis nennt den Systemakteur, und das Log meldet eine mitgegebene Angabe einmal ohne
     * ihren Wert. U+0000 in `principalId` nennt einen Principal.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-368
     */
    @Test
    fun `Entfernen eines Ziels ohne handelnden Principal ist OPERATOR_BINDING_ACTOR_MISSING`() {
        assertAll((KEINER + ("fehlt" to null)).map { (name, angabe) ->
            {
                val aufbau = Aufbau()
                aufbau.port.apply(A, listOf(ziel("eins")), emptyList(), null)
                aufbau.abgewiesen(ErrorCode.OPERATOR_BINDING_ACTOR_MISSING, name) {
                    aufbau.port.apply(A, emptyList(), listOf("eins"), angabe)
                }
                assertEquals(emptyList<Any>(), aufbau.ziele.entfernt, name)
                assertEquals(if (angabe == null) 0 else 1, aufbau.warnungen.size, name)
            }
        })
        val aufbau = Aufbau()
        aufbau.port.apply(A, listOf(ziel("eins")), emptyList(), null)
        aufbau.port.apply(A, emptyList(), listOf("eins"), MIT_NUL)
        assertEquals(listOf("eins"), aufbau.ziele.entfernt.map { it.first })
        assertEquals(MIT_NUL, aufbau.events().last().actor)
    }

    /**
     * Die Pflicht folgt dem entfernten Ziel, nicht der Herkunft der Kennung: aus dem Stand, allein aus
     * `targetsNaming`, erst mit der zweiten Kennung und neben dem Ersatz eines anderen Ziels.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `jede Kennung die ein Ziel entfernt verlangt den Principal`() {
        val stand = listOf(ziel("eins"), ziel("zwei"))
        val faelle = mapOf(
            "Kennung mit Stand" to (listOf(ziel("zwei")) to listOf("eins")),
            "Kennung ohne Stand" to (stand to listOf("weg-2")),
            "erst die zweite Kennung trifft" to (stand to listOf("weg-1", "weg-2")),
            "Ersatz des einen und Entfernen des anderen" to
                (listOf(ziel("eins-neu", targetId = "eins")) to listOf("eins", "zwei")),
        )
        assertAll(faelle.map { (name, uebergabe) ->
            {
                val aufbau = Aufbau()
                aufbau.ziele.genannt["weg-2"] = "frueher"
                aufbau.port.apply(A, stand, emptyList(), null)
                aufbau.abgewiesen(ErrorCode.OPERATOR_BINDING_ACTOR_MISSING, name) {
                    aufbau.port.apply(A, uebergabe.first, uebergabe.second, null)
                }
            }
        })
    }

    /**
     * Hinzufügen, Ändern, jeder Ersatz, das Entfernen einer Quelle und eine wirkungslose Kennung gelingen ohne
     * `changedBy` und ohne Logeintrag; sie entfernen kein Ziel.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-357 Nr. 4
     */
    @Test
    fun `eine Uebergabe die kein Ziel entfernt gelingt ohne changedBy`() {
        val eins = ziel("eins")
        val stand = listOf(eins, quelle())
        val faelle = mapOf(
            "Hinzufuegen" to (stand + ziel("zwei") to emptyList()),
            "Aendern" to (listOf(eins.copy(workloadIdentity = "w"), quelle()) to emptyList()),
            "Ersatz mit Stand" to (listOf(ziel("neu", targetId = "eins"), quelle()) to listOf("eins")),
            "Ersatz bei einer Kennung ohne Stand" to (stand + ziel("frueher") to listOf("weg")),
            "Entfernen einer Quelle" to (listOf(eins) to listOf("quelle")),
            "wirkungslose Kennung" to (stand to listOf("unbekannt")),
        )
        assertAll(faelle.map { (name, uebergabe) ->
            {
                val aufbau = Aufbau()
                aufbau.ziele.genannt["weg"] = "frueher"
                aufbau.port.apply(A, stand, emptyList(), null)
                aufbau.port.apply(A, uebergabe.first, uebergabe.second, null)
                assertEquals(uebergabe.first.toSet(), aufbau.port.adopted(A).toSet(), name)
                assertEquals(if (name == "wirkungslose Kennung") 1 else 2, aufbau.events().size, name)
                assertTrue(aufbau.events().all { it.outcome == "EXECUTED" && it.actor == SYSTEM }, name)
                assertTrue(aufbau.ziele.entfernt.isEmpty() && aufbau.warnungen.isEmpty(), name)
            }
        })
    }

    /**
     * Entfernt eine Übergabe ein Ziel ohne `changedBy` und ist sie außerdem ungültig, in der Form einer Kennung, in der
     * Vollständigkeit oder an der Belegung eines anderen Mandanten, geht `OPERATOR_BINDING_INVALID` vor.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `eine auch sonst ungueltige Uebergabe endet mit OPERATOR_BINDING_INVALID`() {
        val faelle = mapOf(
            "Form der bindingId" to listOf(quelle(), quelle().copy(bindingId = "a.b", location = "/data/a.csv")),
            "weggelassene Bindung" to emptyList(),
            "SecretRef eines anderen Mandanten" to
                listOf(quelle(), ziel("neu").copy(secretRefs = ziel("fremd").secretRefs)),
        )
        assertAll(faelle.map { (name, liste) ->
            {
                val aufbau = Aufbau()
                aufbau.port.apply(B, listOf(ziel("fremd").copy(tenantId = B)), emptyList(), null)
                aufbau.port.apply(A, listOf(ziel("eins"), quelle()), emptyList(), null)
                aufbau.abgewiesen(ErrorCode.OPERATOR_BINDING_INVALID, name) {
                    aufbau.port.apply(A, liste, listOf("eins"), null)
                }
            }
        })
    }

    /**
     * Ein fehlender und ein gesperrter Mandant gehen vor und hinterlassen kein Ereignis; die mitgegebene Angabe
     * ohne Principal meldet das Log trotzdem.
     *
     * @spec SPEC-300 Nr. 3 b)
     * @spec SPEC-300 Nr. 3 d)
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `ein nicht aktiver Mandant geht der Pruefung des Principals vor`() {
        val faelle = listOf(TenantId("unbekannt") to ErrorCode.TENANT_UNKNOWN, A to ErrorCode.TENANT_SUSPENDED)
        assertAll(faelle.flatMap { (mandant, code) ->
            listOf(null, KEINER.getValue("issuer leer")).map { angabe ->
                {
                    val aufbau = Aufbau()
                    aufbau.ziele.genannt["eins"] = "eins"
                    aufbau.port.apply(A, listOf(ziel("eins")), emptyList(), null)
                    aufbau.sperren(A)
                    val vorher = aufbau.events(mandant)
                    assertCode(code) { aufbau.port.apply(mandant, emptyList(), listOf("eins"), angabe) }
                    assertEquals(vorher, aufbau.events(mandant), "$code, $angabe")
                    val meldung = listOf(meldung(mandant)).takeIf { angabe != null }.orEmpty()
                    assertEquals(meldung, aufbau.warnungen, "$code, $angabe")
                }
            }
        })
    }

    /**
     * Entfernt eine Übergabe zwei Ziele, ändert eine Bindung und fügt eine hinzu, ändert die Abweisung nichts davon:
     * Stand, Version, Rechtezähler, Ziele und Zugang bleiben, und die neue `SecretRef` ist für einen anderen Mandanten
     * frei.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-357 Nr. 2 a)
     * @spec SPEC-357 Nr. 4 h)
     */
    @Test
    fun `die Abweisung uebernimmt auch den Rest der Liste nicht`() {
        val aufbau = Aufbau()
        aufbau.port.apply(A, STAND, emptyList(), null)
        val vorher = listOf(aufbau.port.adopted(A).toSet(), aufbau.version(), aufbau.revision())
        aufbau.abgewiesen(ErrorCode.OPERATOR_BINDING_ACTOR_MISSING, "gemischte Liste") {
            aufbau.port.apply(A, GEMISCHT, listOf("eins", "zwei"), null)
        }
        assertEquals(vorher, listOf(aufbau.port.adopted(A).toSet(), aufbau.version(), aufbau.revision()))
        assertTrue(aufbau.ziele.entfernt.isEmpty())
        assertEquals(ziel("eins"), aufbau.port.activeTarget(A, "eins", "eins", ADAPTER))
        val inB = ziel("anderer").copy(tenantId = B, secretRefs = ziel("neu").secretRefs)
        aufbau.port.apply(B, listOf(inB), emptyList(), null)
        assertEquals(listOf(inB), aufbau.port.adopted(B))
    }

    /**
     * Dieselbe Übergabe gelingt danach mit Principal: `removed` erhält jedes Ziel einmal mit der Betreiberhandlung und
     * ihm als Urheber, und das Ereignis nennt ihn.
     *
     * @spec SPEC-357 Nr. 4
     * @spec SPEC-357 Nr. 3
     * @spec SPEC-368
     */
    @Test
    fun `dieselbe Uebergabe mit Principal gelingt und nennt ihn je Ziel als Urheber`() {
        val aufbau = Aufbau()
        aufbau.port.apply(A, STAND, emptyList(), null)
        assertCode(ErrorCode.OPERATOR_BINDING_ACTOR_MISSING) {
            aufbau.port.apply(A, GEMISCHT, listOf("eins", "zwei"), null)
        }
        aufbau.port.apply(A, GEMISCHT, listOf("eins", "zwei"), U)
        assertEquals(GEMISCHT.toSet(), aufbau.port.adopted(A).toSet())
        val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), setOf(ActorRecord(U.issuer, U.principalId)))
        assertEquals(listOf("eins" to causes, "zwei" to causes), aufbau.ziele.entfernt)
        assertEquals("EXECUTED" to U, aufbau.events().last().let { it.outcome to it.actor })
        assertTrue(aufbau.warnungen.isEmpty())
    }

    /**
     * Lässt sich die Abweisung nicht erfassen, meldet die Übergabe `PERSISTENCE_UNAVAILABLE`, und die Instanz gibt
     * keinen Zugang, bis eine Übergabe gelingt; das Log meldet die mitgegebene Angabe trotzdem einmal.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-357 Nr. 3
     */
    @Test
    fun `eine nicht erfassbare Abweisung sperrt den Zugang bis eine Uebergabe gelingt`() {
        assertAll(listOf(null, KEINER.getValue("issuer leer")).map { angabe ->
            {
                val aufbau = Aufbau()
                val stand = listOf(ziel("eins"))
                aufbau.port.apply(A, stand, emptyList(), null)
                aufbau.anhaengen.fehler += TransactionFailed.Kind.UNAVAILABLE
                assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
                    aufbau.port.apply(A, emptyList(), listOf("eins"), angabe)
                }
                assertEquals(1, aufbau.events().size)
                assertEquals(stand, aufbau.port.adopted(A))
                assertNull(aufbau.port.activeTarget(A, "eins", "eins", ADAPTER))
                assertEquals(listOf(meldung(A)).takeIf { angabe != null }.orEmpty(), aufbau.warnungen)
                aufbau.port.apply(A, stand, emptyList(), null)
                assertEquals(stand.single(), aufbau.port.activeTarget(A, "eins", "eins", ADAPTER))
            }
        })
    }

    /**
     * Entfernt die Übergabe kein Ziel, macht keine Angabe sie ungültig. Das Ereignis nennt bei `EXECUTED` und
     * `REJECTED` den Principal der Angabe, sonst den Systemakteur; eine mitgegebene Angabe ohne Principal meldet das
     * Log je Übergabe einmal ohne ihren Wert, auch ohne Änderung, bei einer Abweisung und nach einem Konflikt.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-357 Nr. 3
     */
    @Test
    fun `das Ereignis nennt allein einen handelnden Principal und das Log meldet jede andere Angabe einmal`() {
        val angaben = KEINER + mapOf("fehlt" to null, "Principal" to U, "Principal mit U+0000" to MIT_NUL)
        assertAll(angaben.flatMap { (name, angabe) ->
            val akteur = if (name in KEINER || angabe == null) SYSTEM else angabe
            Uebergabe.entries.map { art ->
                {
                    val aufbau = Aufbau()
                    aufbau.port.apply(A, listOf(ziel("eins")), emptyList(), null)
                    aufbau.uebergeben(art, angabe)
                    val neu = aufbau.events().drop(1)
                    assertEquals(art.outcomes.map { it to akteur }, neu.map { it.outcome to it.actor }, "$name, $art")
                    assertTrue(name !in KEINER || neu.none { WERT in text(it) }, "$name, $art: Wert im Ereignis")
                    val meldungen = listOf(meldung(A)).takeIf { name in KEINER }.orEmpty()
                    assertEquals(meldungen, aufbau.warnungen, "$name, $art")
                }
            }
        })
    }

    private enum class Uebergabe(vararg val outcomes: String) {
        AENDERUNG("EXECUTED"), OHNE_AENDERUNG, UNGUELTIG("REJECTED"), NACH_KONFLIKT("EXECUTED"),
    }

    private fun Aufbau.uebergeben(art: Uebergabe, angabe: Actor?) {
        val geaendert = listOf(ziel("eins").copy(workloadIdentity = "w"))
        when (art) {
            Uebergabe.AENDERUNG -> port.apply(A, geaendert, emptyList(), angabe)
            Uebergabe.OHNE_AENDERUNG -> port.apply(A, listOf(ziel("eins")), emptyList(), angabe)
            Uebergabe.UNGUELTIG -> assertCode(ErrorCode.OPERATOR_BINDING_INVALID) {
                port.apply(A, emptyList(), emptyList(), angabe)
            }
            Uebergabe.NACH_KONFLIKT -> {
                anhaengen.fehler += TransactionFailed.Kind.CONFLICT
                port.apply(A, geaendert, emptyList(), angabe)
                assertTrue(anhaengen.fehler.isEmpty())
            }
        }
    }

    /** Eine Übernahme mit eigener Datenhaltung; [warnungen] hält ihre Meldungen ab `WARNING` fest. */
    private class Aufbau {
        private val welt = SatzWelt(INSTALLATION).also {
            it.tenant(A)
            it.tenant(B)
        }
        val anhaengen = Anhaengen(welt.writer)
        val ziele = Ziele()
        val warnungen = ArrayList<String>()
        val port = MitlesenderPort(AdoptOperatorBindings(welt.unit, welt.records, welt.tenants, welt.counters,
            anhaengen, welt.clock, targetRemoval = ziele, maxAttempts = 3), warnungen)

        fun events(tenantId: TenantId = A) =
            welt.records(TransactionScope.Tenant(tenantId)).map { it.event.draft }

        fun revision() = welt.unit.execute(TransactionScope.Tenant(A)) { tx ->
            welt.counters.lock(tx, A, CounterKey.Rights, CounterMode.READ)
        }

        fun version() = welt.unit.execute(TransactionScope.Tenant(A)) { tx ->
            welt.records.get(tx, A, STATE, listOf(TypedValue.Text("active")), LockMode.NONE)?.fields?.get("version")
        }

        fun sperren(tenantId: TenantId) = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            val tenant = checkNotNull(welt.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
            val gesperrt = tenant.copy(state = TenantState.SUSPENDED, version = tenant.version + 1)
            check(welt.tenants.update(tx, gesperrt, tenant.version))
        }

        /** [uebergabe] endet mit [code] und genau einem neuen Ereignis des Systemakteurs, das ihn als Grund nennt. */
        fun abgewiesen(code: ErrorCode, name: String, uebergabe: () -> Unit) {
            val vorher = events()
            val fehler = assertThrows<BlfException>(name) { uebergabe() }
            assertEquals(code, fehler.code, name)
            val neu = events().drop(vorher.size)
            assertEquals(listOf(Triple("REJECTED", code.name, SYSTEM)),
                neu.map { Triple(it.outcome, it.reasonCode, it.actor) }, name)
            assertFalse(neu.any { WERT in text(it) }, "$name: Wert im Ereignis")
            assertTrue(warnungen.all { it == meldung(A) }, "$name: $warnungen")
        }
    }

    /** Hält die Meldungen jeder Übergabe an [uebernahme] in [warnungen] fest. */
    private class MitlesenderPort(
        private val uebernahme: AdoptOperatorBindings,
        private val warnungen: MutableList<String>,
    ) : OperatorBindingPort {
        override fun apply(
            tenantId: TenantId,
            bindings: List<OperatorBinding>,
            removedBindingIds: List<String>,
            changedBy: Actor?,
        ) = mitlesen(warnungen) { uebernahme.apply(tenantId, bindings, removedBindingIds, changedBy) }

        fun adopted(tenantId: TenantId) = uebernahme.adopted(tenantId)

        fun activeTarget(tenantId: TenantId, targetId: String, bindingId: String, adapterType: String) =
            uebernahme.activeTarget(tenantId, targetId, bindingId, adapterType)
    }

    /** `AuditWriter` vor `ChainedAuditWriter`: Je Aufruf wirkt der nächste eingespielte Fehler. */
    private class Anhaengen(private val writer: AuditWriter) : AuditWriter {
        val fehler = ArrayDeque<TransactionFailed.Kind>()

        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            fehler.removeFirstOrNull()?.let { throw TransactionFailed(it) }
            writer.append(tx, scope, events)
        }
    }

    /** `TargetRemovalParticipant`: nennt zu einer Kennung ihr Ziel, hält entfernte Ziele mit ihren Ursachen fest. */
    private class Ziele : TargetRemovalParticipant {
        val genannt = HashMap<String, String>()
        val entfernt = ArrayList<Pair<String, CauseSet>>()

        override fun targetsNaming(tx: Transaction, tenantId: TenantId, bindingId: String) =
            listOfNotNull(genannt[bindingId])

        override fun removed(tx: Transaction, tenantId: TenantId, targetId: String, causes: CauseSet) {
            entfernt += targetId to causes
        }
    }

    private companion object {
        const val INSTALLATION = "operator-binding-actor"
        const val STATE = "blf_operator_binding_state"
        const val ADAPTER = "keycloak"
        const val WERT = "uebergebener-wert"
        val SYSTEM = Actor("system", "operator-binding")
        val U = Actor("https://issuer.example", "person")
        val MIT_NUL = Actor("https://issuer.example", "person\u0000")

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

        fun quelle() = OperatorBinding(A, "quelle", BindingKind.SOURCE, "csv", location = "/data/quelle.csv")

        /** Eine Zielbindung mit eigener `SecretRef` je Kennung. */
        fun ziel(id: String, targetId: String = id) = OperatorBinding(A, id, BindingKind.TARGET, ADAPTER,
            targetId = targetId, endpoints = listOf(Endpoint("https", "ziel.example", 443)),
            secretRefs = listOf(SecretRef("scope", id)))

        /** [GEMISCHT] entfernt aus [STAND] zwei Ziele, ändert eine Bindung und fügt eine hinzu. */
        val STAND = listOf(ziel("eins"), ziel("zwei"), ziel("drei"))
        val GEMISCHT = listOf(ziel("drei").copy(workloadIdentity = "w"), ziel("neu"))

        fun meldung(tenantId: TenantId) = "WARNING changedBy nennt keinen handelnden Principal " +
            "operation=applyOperatorBindings tenant_id=${tenantId.value}"

        fun text(event: AuditEventDraft) = CanonicalJson.write(AuditJson.eventContent(event, ""))

        fun assertCode(code: ErrorCode, action: () -> Unit) =
            assertEquals(code, assertThrows<BlfException> { action() }.code)

        /** Führt [action] aus und hängt jede Meldung der Übernahme ab `WARNING` mit ihrer Stufe an [ziel] an. */
        fun mitlesen(ziel: MutableList<String>, action: () -> Unit) {
            val logger = Logger.getLogger(AdoptOperatorBindings::class.java.name)
            val sammler = object : Handler() {
                override fun publish(record: LogRecord) {
                    if (record.level.intValue() < Level.WARNING.intValue()) return
                    ziel += "${record.level.name} ${record.message}"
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
        }
    }
}
