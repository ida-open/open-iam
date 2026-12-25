package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.blf.security.OperatorSourceProfile
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/**
 * Übernahme der Bindungen über der Datenhaltung im Speicher ([SatzWelt]), soweit die Szenarien `OBP-SC-*`
 * und `OperatorBindingAdoptionTest` sie nicht prüfen: Zugang zur Zielbindung, Zustand des Mandanten, Wiederholung bei
 * `CONFLICT`, Rechtezähler, Belegungen im Löschlauf und nach einem Restore. [Anhaengen] spielt vor `ChainedAuditWriter`
 * Fehler ein und zählt die Versuche; [Ziele] nennt Ziele zu Kennungen und hält entfernte Ziele fest.
 */
class OperatorBindingOperationsTest {
    private val welt = SatzWelt(INSTALLATION).also {
        it.tenant(A)
        it.tenant(B)
    }
    private val anhaengen = Anhaengen()
    private val ziele = Ziele()

    /**
     * Eine leere Liste ohne Stand ändert nichts, und keine Bindung gilt.
     *
     * @spec SPEC-357 Nr. 3
     * @spec SPEC-357 Nr. 5
     */
    @Test
    fun `leere Erstuebergabe schreibt weder Version noch Ereignis und gibt keinen Zugang`() {
        val port = port()
        repeat(2) { port.apply(A, emptyList(), emptyList(), null) }
        assertNull(version(A))
        assertTrue(events(A).isEmpty())
        assertTrue(port.adopted(A).isEmpty())
        assertNull(port.activeTarget(A, TARGET_ID, "ziel", ADAPTER))
    }

    /**
     * Den Zugang erhält allein die Zielbindung des Mandanten, die das Ziel und den Adapter
     * nennt; eine unbekannte, eine fremde, eine einem anderen Ziel oder Adapter geltende Bindung und eine Quellbindung,
     * auch mit derselben `targetId` und demselben Adapter, ist `CONNECTOR_CONFIGURATION_INVALID`.
     *
     * @spec SPEC-357 Nr. 6
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Zugang allein zur Zielbindung des Ziels und Adapters im eigenen Mandanten`() {
        val port = port(profiles = mapOf(ADAPTER to OperatorSourceProfile(false) { true }))
        val ziel = target(A)
        port.apply(A, listOf(ziel, source(A).copy(adapterType = ADAPTER, targetId = TARGET_ID)), emptyList(), null)
        port.apply(B, listOf(target(B).copy(bindingId = "nur-b", secretRefs = listOf(SecretRef("b", "b")))),
            emptyList(), null)
        assertEquals(ziel, port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        val ungueltig = listOf(
            Triple("anderes-ziel", ziel.bindingId, ADAPTER),
            Triple(TARGET_ID, ziel.bindingId, "vault"),
            Triple(TARGET_ID, "unbekannt", ADAPTER),
            Triple(TARGET_ID, "quelle", ADAPTER),
            Triple(TARGET_ID, "nur-b", ADAPTER),
        )
        assertAll(ungueltig.map { (targetId, bindingId, adapterType) ->
            {
                val code = assertThrows<BlfException> { port.activeTarget(A, targetId, bindingId, adapterType) }.code
                assertEquals(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, code, "$targetId/$bindingId/$adapterType")
            }
        })
    }

    /**
     * Scheitert die Transaktion einer Übernahme, bleibt der Stand, die Übergabe meldet
     * `PERSISTENCE_UNAVAILABLE`, und die Instanz gibt keinen Zugang, bis eine Übergabe gelingt, auch eine ohne
     * Änderung.
     *
     * @spec SPEC-357 Nr. 3
     */
    @Test
    fun `gescheiterte Uebernahme sperrt den Zugang bis eine Uebergabe gelingt`() {
        val port = port()
        val ziel = target(A)
        port.apply(A, listOf(ziel), emptyList(), null)
        val kette = events(A)
        anhaengen.fehler(TransactionFailed.Kind.UNAVAILABLE)
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
            port.apply(A, listOf(ziel.copy(workloadIdentity = "w")), emptyList(), null)
        }
        assertEquals(listOf(ziel), port.adopted(A))
        assertEquals(kette, events(A))
        assertNull(port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        port.apply(A, listOf(ziel), emptyList(), null)
        assertEquals(kette, events(A))
        assertEquals(ziel, port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
    }

    /**
     * Kann die Abweisung nicht erfasst werden, meldet die Übergabe
     * `PERSISTENCE_UNAVAILABLE` ohne Ereignis, der Stand bleibt, und die Instanz gibt keinen Zugang, bis eine Übergabe
     * gelingt.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-357 Nr. 3
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `nicht erfassbare Abweisung meldet PERSISTENCE_UNAVAILABLE und sperrt den Zugang`() {
        val port = port()
        val ziel = target(A)
        port.apply(A, listOf(ziel), emptyList(), null)
        val kette = events(A)
        anhaengen.fehler(TransactionFailed.Kind.UNAVAILABLE)
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
            port.apply(A, listOf(ziel.copy(bindingId = "a.b")), emptyList(), null)
        }
        assertEquals(kette, events(A))
        assertEquals(listOf(ziel), port.adopted(A))
        assertNull(port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        port.apply(A, listOf(ziel), emptyList(), null)
        assertEquals(ziel, port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
    }

    /**
     * Ein unbekannter oder gelöschter Mandant ergibt `TENANT_UNKNOWN`, ein gesperrter
     * `TENANT_SUSPENDED`, auch bei ungültiger Liste; weder Ereignis noch Stand noch Belegung entstehen.
     *
     * @spec SPEC-300 Nr. 3 b)
     * @spec SPEC-300 Nr. 3 d)
     */
    @Test
    fun `Zustand des Mandanten wird vor der Liste geprueft und hat keine Wirkung`() {
        val port = port()
        val faelle = mapOf(
            TenantId("unbekannt") to ErrorCode.TENANT_UNKNOWN,
            mandant("geloescht", TenantState.DELETED) to ErrorCode.TENANT_UNKNOWN,
            mandant("gesperrt", TenantState.SUSPENDED) to ErrorCode.TENANT_SUSPENDED,
            mandant("loeschend", TenantState.DELETION_PENDING) to ErrorCode.TENANT_SUSPENDED,
        )
        assertAll(faelle.flatMap { (tenant, code) ->
            listOf(target(tenant), target(tenant).copy(bindingId = "a.b")).map { binding ->
                {
                    assertCode(code) { port.apply(tenant, listOf(binding), emptyList(), null) }
                    assertTrue(events(tenant).isEmpty(), "$tenant: Ereignis")
                    assertNull(version(tenant), "$tenant: Stand")
                }
            }
        })
        assertTrue(claims().isEmpty())
    }

    /**
     * Bei `CONFLICT` läuft die Übernahme insgesamt höchstens so oft wie das Budget; danach und bei
     * `UNAVAILABLE` ohne Wiederholung ist das Ergebnis `PERSISTENCE_UNAVAILABLE`, und nichts ist geschrieben.
     *
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `CONFLICT wird bis zum Budget wiederholt und UNAVAILABLE nicht`() {
        val ziel = target(A)
        val drei = port(maxAttempts = 3)
        anhaengen.fehler(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.CONFLICT)
        drei.apply(A, listOf(ziel), emptyList(), null)
        assertEquals(3, anhaengen.versuche)
        assertEquals(listOf(ziel), drei.adopted(A))
        assertEquals(1, events(A).size)

        val geaendert = ziel.copy(workloadIdentity = "w")
        assertAll(
            listOf(
                Triple(3, List(3) { TransactionFailed.Kind.CONFLICT }, 3),
                Triple(1, listOf(TransactionFailed.Kind.CONFLICT), 1),
                Triple(3, listOf(TransactionFailed.Kind.UNAVAILABLE), 1),
            ).map { (budget, fehler, versuche) ->
                {
                    val port = port(maxAttempts = budget)
                    anhaengen.fehler(*fehler.toTypedArray())
                    assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
                        port.apply(A, listOf(geaendert), emptyList(), null)
                    }
                    assertEquals(versuche, anhaengen.versuche, "Budget $budget, $fehler")
                    assertEquals(listOf(ziel), port.adopted(A))
                    assertEquals(1, events(A).size)
                    assertEquals(1, claims().size)
                }
            },
        )
    }

    /**
     * Ohne Angabe des Budgets läuft die Übernahme bei `CONFLICT` insgesamt höchstens
     * `TRANSACTION_MAX_ATTEMPTS` = 5 mal; danach ist das Ergebnis `PERSISTENCE_UNAVAILABLE`, und nichts ist geschrieben.
     *
     * @spec SPEC-445
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `ohne Angabe wiederholt die Uebernahme CONFLICT bis zu fuenf Versuchen`() {
        val port = AdoptOperatorBindings(welt.unit, welt.records, welt.tenants, welt.counters, anhaengen, welt.clock)
        val ziel = target(A)
        anhaengen.fehler(*Array(STANDARD_BUDGET - 1) { TransactionFailed.Kind.CONFLICT })
        port.apply(A, listOf(ziel), emptyList(), null)
        assertEquals(STANDARD_BUDGET, anhaengen.versuche)
        assertEquals(listOf(ziel), port.adopted(A))
        assertEquals(1, events(A).size)
        anhaengen.fehler(*Array(STANDARD_BUDGET) { TransactionFailed.Kind.CONFLICT })
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
            port.apply(A, listOf(ziel.copy(workloadIdentity = "w")), emptyList(), null)
        }
        assertEquals(STANDARD_BUDGET, anhaengen.versuche)
        assertEquals(listOf(ziel), port.adopted(A))
        assertEquals(1, events(A).size)
    }

    /**
     * Ein Budget unter 1 ist beim Aufbau `INSTALLATION_CONFIGURATION_INVALID`; das Budget 1 ist zulässig.
     *
     * @spec SPEC-445
     */
    @Test
    fun `Budget unter 1 ist INSTALLATION_CONFIGURATION_INVALID beim Aufbau`() {
        assertAll(listOf(0, -1).map { budget ->
            { assertCode(ErrorCode.INSTALLATION_CONFIGURATION_INVALID) { port(maxAttempts = budget) } }
        })
        assertDoesNotThrow { port(maxAttempts = 1) }
    }

    /**
     * Ein Quellprofil unter `csv`, unter `successfactors` oder unter einer Kennung, die leer ist oder
     * allein aus Leerraum besteht, ist ein Programmfehler der Komposition (Ausnahme ohne Fehlercode), und die Übernahme
     * entsteht nicht; unter jeder anderen Kennung entsteht sie, auch unter der eines ausgelieferten Connectors.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `Quellprofil unter vorbehaltener oder nichts nennender Kennung verhindert den Aufbau`() {
        val profil = OperatorSourceProfile(false) { true }
        val verweigert = listOf("csv", "successfactors", "", "\u0009", "\u001F", " ", "\u2029")
        assertAll(verweigert.map { kennung ->
            {
                val fehler = assertThrows<RuntimeException> { port(profiles = mapOf(kennung to profil)) }
                assertFalse(fehler is BlfException, kennung)
            }
        } + listOf("eigen", "CSV", "\u0085", "keycloak", "vault").map { kennung ->
            { assertDoesNotThrow { port(profiles = mapOf(kennung to profil)) } }
        })
    }

    /**
     * Auch die Erfassung der Abweisung wiederholt `CONFLICT` bis zum Budget.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `Erfassung der Abweisung wiederholt CONFLICT bis zum Budget`() {
        val port = port(maxAttempts = 3)
        val ungueltig = target(A).copy(bindingId = "a.b")
        anhaengen.fehler(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.CONFLICT)
        assertCode(ErrorCode.OPERATOR_BINDING_INVALID) { port.apply(A, listOf(ungueltig), emptyList(), null) }
        assertEquals(3, anhaengen.versuche)
        assertEquals(listOf("REJECTED"), events(A).map { it.outcome })
        anhaengen.fehler(*Array(3) { TransactionFailed.Kind.CONFLICT })
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) { port.apply(A, listOf(ungueltig), emptyList(), null) }
        assertEquals(3, anhaengen.versuche)
        assertEquals(1, events(A).size)
    }

    /**
     * Nennt `targetsNaming` ein Ziel erst nach der Planung, wiederholt die Übernahme; das
     * Ziel ist entfernt, die Kennung steht bei den entfernten, und der Rechtezähler steigt um 1.
     *
     * @spec SPEC-357 Nr. 2
     * @spec SPEC-357 Nr. 4 h)
     */
    @Test
    fun `ein spaeter genanntes Ziel wiederholt die Uebernahme und nimmt den Rechtezaehler`() {
        val port = port(removal = ziele)
        val quelle = source(A)
        port.apply(A, listOf(quelle), emptyList(), null)
        val vorher = revision(A)
        ziele.nennen("weg", "spaet", abAufruf = 2)
        port.apply(A, listOf(quelle), listOf("weg"), ENTFERNENDER)
        assertEquals(listOf("spaet"), ziele.entfernt)
        assertEquals(listOf("weg"), events(A).last().bindingChange?.removed)
        assertEquals(vorher + 1, revision(A))
    }

    /**
     * Entfernen einer Zielbindung nimmt den Rechtezähler weiter, das einer Quellbindung nicht.
     *
     * @spec SPEC-357 Nr. 4 h)
     */
    @Test
    fun `Entfernen einer Zielbindung nimmt den Rechtezaehler und das einer Quellbindung nicht`() {
        val port = port(removal = ziele)
        val ziel = target(A)
        val quelle = source(A)
        port.apply(A, listOf(ziel, quelle), emptyList(), null)
        val start = revision(A)
        port.apply(A, listOf(ziel), listOf(quelle.bindingId), null)
        assertEquals(start, revision(A))
        port.apply(A, emptyList(), listOf(ziel.bindingId), ENTFERNENDER)
        assertEquals(start + 1, revision(A))
        assertEquals(listOf(TARGET_ID), ziele.entfernt)
    }

    /**
     * `removed` erhält jedes Ziel einmal, auch wenn zwei Kennungen der Übergabe es entfernen,
     * und das Ereignis nennt beide Kennungen bei den entfernten; zwei Kennungen mit verschiedenen Zielen entfernen
     * jedes Ziel einmal.
     *
     * @spec SPEC-357 Nr. 4
     * @spec SPEC-357 Nr. 3
     */
    @Test
    fun `ein Ziel zweier Kennungen wird einmal entfernt und das Ereignis nennt beide`() {
        val port = port(removal = ziele)
        val quelle = source(A)
        port.apply(A, listOf(quelle), emptyList(), null)
        ziele.nennen("weg-1", "gemeinsam", abAufruf = 1)
        ziele.nennen("weg-2", "gemeinsam", abAufruf = 1)
        port.apply(A, listOf(quelle), listOf("weg-1", "weg-2"), ENTFERNENDER)
        assertEquals(listOf("gemeinsam"), ziele.entfernt)
        assertEquals(listOf("weg-1", "weg-2"), events(A).last().bindingChange?.removed)
        ziele.entfernt.clear()
        ziele.nennen("weg-3", "erstes", abAufruf = 1)
        ziele.nennen("weg-4", "zweites", abAufruf = 1)
        port.apply(A, listOf(quelle), listOf("weg-3", "weg-4"), ENTFERNENDER)
        assertEquals(listOf("erstes", "zweites"), ziele.entfernt)
    }

    /**
     * Wechselt an derselben `bindingId` die `targetId` oder die Klasse mit dem `adapterType`, nennt
     * das Ereignis die Rücknahme der bisherigen und die Abgabe der neuen Erklärung, und die Übergabe nimmt den
     * Rechtezähler weiter.
     *
     * @spec SPEC-357 Nr. 7 c)
     */
    @Test
    fun `Wechsel von Ziel oder Klasse einer Erklaerung ist Ruecknahme und Abgabe`() {
        val port = port()
        val erklaert = target(A).copy(adapterType = "kubernetes", singleHolder = SingleHolder("User", "DEC-1"))
        port.apply(A, listOf(erklaert), emptyList(), null)
        val anderesZiel = erklaert.copy(targetId = "anderes")
        val andereKlasse = anderesZiel.copy(adapterType = "vault", singleHolder = SingleHolder("entity", "DEC-1"))
        val erwartet = listOf(
            anderesZiel to listOf(
                Triple("WITHDRAWN", TARGET_ID, "User"), Triple("DECLARED", "anderes", "User"),
            ),
            andereKlasse to listOf(
                Triple("WITHDRAWN", "anderes", "User"), Triple("DECLARED", "anderes", "entity"),
            ),
        )
        for ((binding, eintraege) in erwartet) {
            val start = revision(A)
            port.apply(A, listOf(binding), emptyList(), null)
            val change = checkNotNull(events(A).last().bindingChange)
            assertEquals(eintraege, change.singleHolder.map { Triple(it.change.name, it.targetId, it.objectClass) })
            assertEquals(start + 1, revision(A))
        }
    }

    /**
     * Solange der Mandant nicht `ACTIVE` ist, gibt die Übernahme für einen
     * Zielaufruf keine Zielbindung heraus. Gelang der Instanz eine Übergabe und endete seither keine mit
     * `TENANT_SUSPENDED` oder `TENANT_UNKNOWN`, gibt sie den Stand ohne erneute Übergabe heraus, sobald der Mandant
     * wieder `ACTIVE` ist.
     *
     * @spec SPEC-357 Nr. 5
     * @spec SPEC-301 Nr. 6 a)
     */
    @Test
    fun `nicht aktiver Mandant erhaelt keine Zielbindung bis er wieder ACTIVE ist`() {
        val port = port()
        val ziel = target(A)
        port.apply(A, listOf(ziel), emptyList(), null)
        val zugang = { port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER) }
        assertEquals(ziel, zugang())
        zustand(A, TenantState.SUSPENDED)
        assertNull(zugang())
        zustand(A, TenantState.ACTIVE)
        assertEquals(ziel, zugang())
        zustand(A, TenantState.DELETION_PENDING)
        assertNull(zugang())
        zustand(A, TenantState.DELETED)
        assertNull(zugang())
        assertEquals(1, events(A).size)
        assertEquals(listOf(ziel), port.adopted(A))
    }

    /**
     * Endet während der Sperre eine Übergabe mit `TENANT_SUSPENDED`, gibt die Instanz nach der Rückkehr
     * zu `ACTIVE` keine Zielbindung heraus, bis ihr eine Übergabe gelingt; eine neu gestartete Instanz ebenso.
     *
     * @spec SPEC-357 Nr. 5
     */
    @Test
    fun `Uebergabe waehrend der Sperre verlangt nach ACTIVE eine erneute Uebergabe`() {
        val port = port()
        val ziel = target(A)
        port.apply(A, listOf(ziel), emptyList(), null)
        zustand(A, TenantState.SUSPENDED)
        assertCode(ErrorCode.TENANT_SUSPENDED) { port.apply(A, listOf(ziel), emptyList(), null) }
        zustand(A, TenantState.ACTIVE)
        assertNull(port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        val neu = port()
        assertNull(neu.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        port.apply(A, listOf(ziel), emptyList(), null)
        assertEquals(ziel, port.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        assertNull(neu.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        neu.apply(A, listOf(ziel), emptyList(), null)
        assertEquals(ziel, neu.activeTarget(A, TARGET_ID, ziel.bindingId, ADAPTER))
        assertEquals(1, events(A).size)
    }

    /**
     * Ändert sich an einer Zielbindung mit Erklärung allein der Endpunkt,
     * nennt das Ereignis die Bindung als geändert ohne Eintrag zur Erklärung, und der Rechtezähler bleibt.
     *
     * @spec SPEC-357 Nr. 7 c)
     * @spec SPEC-366 Nr. 3 b)
     */
    @Test
    fun `Aenderung neben einer gleichen Erklaerung schreibt keinen Eintrag und laesst den Rechtezaehler`() {
        val port = port()
        val erklaert = target(A).copy(adapterType = "vault", singleHolder = SingleHolder("entity", "DEC-1"))
        port.apply(A, listOf(erklaert), emptyList(), null)
        val start = revision(A)
        port.apply(A, listOf(erklaert.copy(endpoints = listOf(Endpoint("https", "neu.example", PORT)))), emptyList(),
            null)
        val change = checkNotNull(events(A).last().bindingChange)
        assertEquals(listOf(erklaert.bindingId), change.changed)
        assertTrue(change.singleHolder.isEmpty())
        assertEquals(start, revision(A))
    }

    /**
     * Der Löschlauf gibt die Belegungen des Mandanten bis zur Grenze frei, in einer Transaktion des
     * Mandanten oder der Installation, und meldet ihre Zahl; danach bindet ein anderer Mandant jeden Wert.
     *
     * @spec SPEC-357 Nr. 2 a)
     */
    @Test
    fun `Loeschlauf gibt die Belegungen bis zur Grenze frei`() {
        val port = port()
        val gebunden = listOf(target(A).copy(workloadIdentity = "w"), source(A))
        port.apply(A, gebunden, emptyList(), null)
        assertEquals(3, claims().size)
        val freigegeben = listOf(TransactionScope.Tenant(A), TransactionScope.Installation, TransactionScope.Tenant(A))
            .map { scope -> welt.unit.execute(scope) { tx -> port.releaseClaims(tx, A, 2) } }
        assertEquals(listOf(2, 1, 0), freigegeben)
        assertTrue(claims().isEmpty())
        val inB = gebunden.map { it.copy(tenantId = B) }
        port.apply(B, inB, emptyList(), null)
        assertEquals(inB.toSet(), port.adopted(B).toSet())
    }

    /**
     * Die Freigabe für den Löschlauf entfernt je Aufruf höchstens die genannte Zahl ab 1; eine Zahl
     * unter 1 ist ein Programmfehler (Ausnahme ohne Fehlercode), und keine Belegung wird frei.
     *
     * @spec SPEC-357 Nr. 2 a)
     */
    @Test
    fun `Freigabe mit Grenze unter 1 ist ein Programmfehler und gibt nichts frei`() {
        val port = port()
        port.apply(A, listOf(target(A).copy(workloadIdentity = "w")), emptyList(), null)
        val vorher = claims()
        assertEquals(2, vorher.size)
        assertAll(listOf(0, -1).map { grenze ->
            {
                val fehler = assertThrows<RuntimeException> {
                    welt.unit.execute(TransactionScope.Tenant(A)) { tx -> port.releaseClaims(tx, A, grenze) }
                }
                assertFalse(fehler is BlfException, "Grenze $grenze")
                assertEquals(vorher, claims(), "Grenze $grenze")
            }
        })
        assertEquals(1, welt.unit.execute(TransactionScope.Tenant(A)) { tx -> port.releaseClaims(tx, A, 1) })
        assertEquals(1, claims().size)
    }

    /**
     * In der Transaktion eines anderen Mandanten gibt der Löschlauf nichts frei.
     *
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `Loeschlauf in der Transaktion eines anderen Mandanten ist ScopeViolation`() {
        val port = port()
        port.apply(A, listOf(target(A)), emptyList(), null)
        val vorher = claims()
        assertThrows<ScopeViolation> {
            welt.unit.execute(TransactionScope.Tenant(B)) { tx -> port.releaseClaims(tx, A, 2) }
        }
        assertEquals(vorher, claims())
    }

    /**
     * Nach `RestoreNotice` gilt kein Stand und keine Belegung, und kein
     * Zugang besteht; ein Wert von A ist für B frei, und die erneute Übergabe von A nennt jede Bindung als hinzugefügt
     * und macht den Zugang wirksam.
     *
     * @spec SPEC-357 Nr. 2 a)
     * @spec SPEC-357 Nr. 3
     * @spec SPEC-366 Nr. 8
     */
    @Test
    fun `Restore entfernt Staende und Belegungen bis zur erneuten Uebergabe`() {
        val port = port()
        val ziel = target(A)
        port.apply(A, listOf(ziel, source(A)), emptyList(), null)
        port.apply(B, listOf(target(B).copy(secretRefs = listOf(SecretRef("b", "b")))), emptyList(), null)
        port.applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(A, B))
        assertTrue(port.adopted(A).isEmpty() && port.adopted(B).isEmpty())
        assertTrue(claims().isEmpty())
        assertNull(version(A))
        assertNull(port.activeTarget(B, TARGET_ID, "ziel", ADAPTER))
        port.apply(B, listOf(target(B)), emptyList(), null)
        assertEquals(listOf(target(B)), port.adopted(B))
        val neu = ziel.copy(secretRefs = listOf(SecretRef("a", "neu")))
        port.apply(A, listOf(neu, source(A)), emptyList(), null)
        assertEquals(listOf("quelle", "ziel"), events(A).last().bindingChange?.added)
        assertEquals(neu, port.activeTarget(A, TARGET_ID, "ziel", ADAPTER))
    }

    /**
     * Je `restoreId` und Mandant wirkt der Restore einmal über alle Instanzen: Nach erneuter Übergabe bleiben Stand,
     * Belegungen und Zugang der ersten Instanz bei einer zweiten Instanz mit derselben Angabe, eine andere setzt erneut
     * zurück. Ein Mandant außerhalb der wiederhergestellten bleibt samt Zugang unberührt.
     *
     * @spec SPEC-366 Nr. 8
     * @spec SPEC-428 Nr. 3 d)
     */
    @Test
    fun `Restore setzt je Angabe und Mandant einmal zurueck`() {
        val first = port()
        val other = target(B).copy(secretRefs = listOf(SecretRef("b", "b")))
        first.apply(A, listOf(target(A)), emptyList(), null)
        first.apply(B, listOf(other), emptyList(), null)
        first.applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(A))
        assertNull(version(A))
        assertEquals(setOf(B.value), claims().values.toSet())
        assertEquals(other, first.activeTarget(B, TARGET_ID, "ziel", ADAPTER))
        first.apply(A, listOf(target(A)), emptyList(), null)
        val before = Triple(version(A), claims(), first.adopted(A))

        for (instance in listOf(port(), first)) {
            instance.applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(A))
        }
        assertEquals(before, Triple(version(A), claims(), first.adopted(A)))
        assertEquals(target(A), first.activeTarget(A, TARGET_ID, "ziel", ADAPTER))

        port().applyRestore(RestoreNotice("restore-2", Instant.EPOCH, emptyMap()), setOf(A))
        assertNull(version(A))
        assertEquals(setOf(B.value), claims().values.toSet())
    }

    /** @spec SPEC-428 Nr. 3 d) Beim Mandanten in `DELETED` entsteht keine Zeile über den Restore. */
    @Test
    fun `Restore hinterlaesst beim geloeschten Mandanten keine Zeile`() {
        val deleted = mandant("restored-deleted", TenantState.DELETED)
        val port = port()
        port.apply(A, listOf(target(A)), emptyList(), null)
        port.applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(A, deleted))
        fun rows(tenantId: TenantId) = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            welt.records.find(tx, tenantId, STATE, RecordQuery(limit = 10)).records.size
        }
        assertEquals(listOf(1, 0), listOf(A, deleted).map(::rows))
    }

    /**
     * Eine Löschung, die nach dem Lesen des Mandantenzustands beginnt, wartet auf den Restore und entfernt danach auch
     * dessen Zeile; beim Mandanten in `DELETED` bleibt keine stehen.
     *
     * @spec SPEC-428 Nr. 3 d)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Restore haelt den Mandantenzustand gegen eine gleichzeitige Loeschung`() {
        val timing = ContractTiming(waitWindow = Duration.ofMillis(150), deadline = Duration.ofSeconds(2))
        var deletion: Background<Unit>? = null
        var waited = false
        val racing = object : TenantRegistry by welt.tenants {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) =
                welt.tenants.find(tx, tenantId, lock).also {
                    if (deletion == null) {
                        deletion = Background(timing) { arrival -> delete(tenantId, arrival::reached) }
                        waited = checkNotNull(deletion).stillWaiting()
                    }
                }
        }
        restoring(racing, welt.records).applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(A))
        checkNotNull(deletion).result()

        assertEquals(emptyList<Record>(), stateRows(A))
        assertTrue(waited)
    }

    /** @spec SPEC-386 Nr. 6 Die Mandantensätze aller Mandanten sind gesperrt, bevor die erste Zeile entsteht. */
    @Test
    fun `Restore sperrt alle Mandantensaetze vor der ersten Zeile`() {
        val steps = mutableListOf<String>()
        val tenants = object : TenantRegistry by welt.tenants {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) =
                welt.tenants.find(tx, tenantId, lock).also { steps += "$lock ${tenantId.value}" }
        }
        val records = object : RecordStore by welt.records {
            override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record) =
                welt.records.insertIfAbsent(tx, tenantId, table, record).also { steps += "Zeile ${tenantId?.value}" }
        }
        restoring(tenants, records).applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(B, A))
        val order = listOf(A, B).map { it.value }.sorted()
        assertEquals(order.map { "SHARED $it" } + order.map { "Zeile $it" }, steps)
    }

    private fun restoring(tenants: TenantRegistry, records: RecordStore) =
        AdoptOperatorBindings(welt.unit, records, tenants, welt.counters, anhaengen, welt.clock)

    private fun stateRows(tenantId: TenantId) = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
        welt.records.find(tx, tenantId, STATE, RecordQuery(limit = 10)).records
    }

    /** Entfernt die Zeilen des Mandanten und setzt ihn auf `DELETED`, unter der ausschließlichen Sperre seines Satzes. */
    private fun delete(tenantId: TenantId, reached: () -> Unit) {
        welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            reached()
            val tenant = checkNotNull(welt.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
            for (row in welt.records.find(tx, tenantId, STATE, RecordQuery(limit = 10)).records) {
                check(welt.records.delete(tx, tenantId, STATE, listOf(row.fields.getValue("state_key")!!), row))
            }
            val deleted = tenant.copy(state = TenantState.DELETED, version = tenant.version + 1)
            check(welt.tenants.update(tx, deleted, tenant.version))
        }
    }

    /**
     * Scheitert das Zurücksetzen, bleibt der Stand, die Instanz gibt keinen Zugang, und dieselbe Angabe wirkt beim
     * nächsten Versuch.
     *
     * @spec SPEC-428 Nr. 3 d)
     */
    @Test
    fun `gescheiterter Restore wirkt mit derselben Angabe beim naechsten Versuch`() {
        val notice = RestoreNotice("restore", Instant.EPOCH, emptyMap())
        port().apply(A, listOf(target(A)), emptyList(), null)
        val broken = object : RecordStore by welt.records {
            override fun delete(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
            ): Boolean = throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        }
        val failing = port(records = broken)
        failing.apply(A, listOf(target(A)), emptyList(), null)
        assertThrows<TransactionFailed> { failing.applyRestore(notice, setOf(A)) }
        assertEquals(1L, version(A))
        assertNull(failing.activeTarget(A, TARGET_ID, "ziel", ADAPTER))

        port().applyRestore(notice, setOf(A))
        assertNull(version(A))
        assertTrue(claims().isEmpty())
    }

    /**
     * Ein Stand mit mehr Bindungen, als eine Seite des Satzspeichers fasst, wird ganz
     * gelesen; dieselbe Liste ändert nichts, und ein Restore entfernt jede Bindung und jede Belegung.
     *
     * @spec SPEC-357 Nr. 3
     * @spec SPEC-357 Nr. 2 a)
     */
    @Test
    fun `Stand ueber eine Seite hinaus wird ganz verglichen und ganz entfernt`() {
        val port = port()
        val viele = (1..VIELE).map { nummer ->
            OperatorBinding(A, "q-$nummer", BindingKind.SOURCE, "csv", location = "/data/q-$nummer.csv")
        }
        port.apply(A, viele.reversed(), emptyList(), null)
        assertEquals(viele.toSet(), port.adopted(A).toSet())
        port.apply(A, viele, emptyList(), null)
        assertEquals(1, events(A).size)
        assertEquals(VIELE, claims().size)
        port.applyRestore(RestoreNotice("restore", Instant.EPOCH, emptyMap()), setOf(A))
        assertTrue(port.adopted(A).isEmpty())
        assertTrue(claims().isEmpty())
    }

    /**
     * Ohne Zielpfad trifft eine Kennung ohne Stand auf kein Ziel und bleibt ohne Wirkung.
     *
     * @spec SPEC-357 Nr. 2
     */
    @Test
    fun `ohne Zielpfad bleibt eine Kennung ohne Stand ohne Wirkung`() {
        val port = port(targetPath = false)
        val quelle = source(A)
        port.apply(A, listOf(quelle), emptyList(), null)
        port.apply(A, listOf(quelle), listOf("weg"), null)
        assertEquals(1, events(A).size)
        assertEquals(listOf(quelle), port.adopted(A))
    }

    /** `AuditWriter` vor `ChainedAuditWriter`: Jeder Aufruf zählt als Versuch, eingespielte Fehler in ihrer Folge. */
    private inner class Anhaengen : AuditWriter {
        private val folge = ArrayDeque<TransactionFailed.Kind>()
        var versuche = 0
            private set

        fun fehler(vararg kinds: TransactionFailed.Kind) {
            folge.clear()
            folge.addAll(kinds)
            versuche = 0
        }

        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            versuche++
            folge.removeFirstOrNull()?.let { throw TransactionFailed(it) }
            welt.writer.append(tx, scope, events)
        }
    }

    /** `TargetRemovalParticipant`: nennt ein Ziel zu einer Kennung ab dem n-ten Aufruf, hält entfernte Ziele fest. */
    private class Ziele : TargetRemovalParticipant {
        private val genannt = HashMap<String, Pair<String, Int>>()
        private var aufrufe = 0
        val entfernt = ArrayList<String>()

        fun nennen(bindingId: String, targetId: String, abAufruf: Int) {
            genannt[bindingId] = targetId to abAufruf
            aufrufe = 0
        }

        override fun targetsNaming(tx: Transaction, tenantId: TenantId, bindingId: String): List<String> {
            aufrufe++
            val (targetId, ab) = genannt[bindingId] ?: return emptyList()
            return if (aufrufe >= ab) listOf(targetId) else emptyList()
        }

        override fun removed(tx: Transaction, tenantId: TenantId, targetId: String, causes: CauseSet) {
            entfernt.add(targetId)
        }
    }

    private fun port(
        maxAttempts: Int = 3,
        removal: TargetRemovalParticipant? = null,
        targetPath: Boolean = true,
        profiles: Map<String, OperatorSourceProfile> = emptyMap(),
        records: RecordStore = welt.records,
    ) = AdoptOperatorBindings(welt.unit, records, welt.tenants, welt.counters, anhaengen, welt.clock, profiles,
        targetRemoval = removal, targetPath = targetPath, maxAttempts = maxAttempts)

    private fun mandant(name: String, state: TenantState) = TenantId(name).also { welt.tenant(it, state) }

    private fun zustand(tenantId: TenantId, state: TenantState) {
        welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            val tenant = checkNotNull(welt.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
            check(welt.tenants.update(tx, tenant.copy(state = state, version = tenant.version + 1), tenant.version))
        }
    }

    private fun target(tenantId: TenantId) = OperatorBinding(tenantId, "ziel", BindingKind.TARGET, ADAPTER,
        targetId = TARGET_ID, endpoints = listOf(Endpoint("https", "ziel.example", PORT)),
        secretRefs = listOf(SecretRef("scope", "credential")))

    private fun source(tenantId: TenantId) =
        OperatorBinding(tenantId, "quelle", BindingKind.SOURCE, "csv", location = "/data/quelle.csv")

    private fun assertCode(code: ErrorCode, action: () -> Unit) =
        assertEquals(code, assertThrows<BlfException> { action() }.code)

    private fun events(tenantId: TenantId) = welt.records(TransactionScope.Tenant(tenantId)).map { it.event.draft }

    private fun revision(tenantId: TenantId) = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
        welt.counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.READ)
    }

    private fun claims(): Map<String, String> = welt.unit.execute(TransactionScope.Installation) { tx ->
        buildMap {
            var query = RecordQuery(limit = 100)
            do {
                val page = welt.records.find(tx, null, CLAIMS, query)
                for (row in page.records) {
                    put((row.fields["claim_key"] as TypedValue.Text).value, (row.fields["holder"] as TypedValue.Text).value)
                }
                query = query.copy(after = page.next)
            } while (query.after != null)
        }
    }

    private fun version(tenantId: TenantId): Long? = welt.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
        welt.records.get(tx, tenantId, STATE, listOf(TypedValue.Text("active")), LockMode.NONE)
            ?.let { (it.fields["version"] as TypedValue.Integer).value }
    }

    private companion object {
        const val INSTALLATION = "operator-binding-operations"
        const val CLAIMS = "blf_installation_binding_claim"
        const val STATE = "blf_operator_binding_state"
        const val TARGET_ID = "target"
        const val ADAPTER = "keycloak"
        const val PORT = 443
        const val VIELE = 201

        /** Handelnder Principal der Übergaben, die ein Ziel entfernen (SPEC-357 Nr. 2). */
        val ENTFERNENDER = Actor("https://issuer.example", "betreiber")

        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val STANDARD_BUDGET = 5
    }
}
