package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetObjectState.ACTIVE
import io.github.pt9912.openiam.iam.api.TargetObjectState.DELETED
import io.github.pt9912.openiam.iam.api.TargetObjectState.DISABLED
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.HexFormat
import java.util.Locale
import java.util.UUID

/**
 * Schutz ausgenommener Konten am Schreibpfad (SPEC-364 Nr. 5, SPEC-365 Nr. 2 f) bis h)): tatsächlicher
 * [OrderProcessor], Ziel und Fachspeicher der Ausnehmungen im Speicher. Das eigene Konto ist `u-1`, das ausgenommene
 * fremde `u-9`; beide tragen, wo der Fall es nennt, denselben Abgleichswert.
 * Grenze: Die Zielvorgabe führt keine Felder; das Entfernen eines Feldwerts ist nicht gefahren, und eine Änderung eines
 * Felds steht als gelesene Differenz. Erstübernahme und bestätigte Zuordnung führt der Schreibpfad nicht; ihre Fälle
 * prüfen den Fund ohne beide.
 */
class AusnehmungsschutzTest {
    private val viewer = TargetGrant("REALM_ROLE", "viewer")
    private val editor = TargetGrant("REALM_ROLE", "editor")

    /** Eine Schreibart am verwalteten Konto: der Auftrag und was danach im Ziel gelten soll. */
    private class Write(
        val name: String, val state: TargetObjectState?, val wanted: List<TargetGrant>?, val enabled: Boolean = true,
        val attribute: Boolean = false, val done: World.() -> Boolean,
    )

    private val revocations = listOf(
        Write("Deaktivieren", DISABLED, listOf(viewer)) { !own().enabled },
        Write("Entzug", ACTIVE, emptyList()) { own().roles.isEmpty() },
        Write("Löschen", DELETED, listOf(viewer)) { "u-1" !in target().users },
    )

    /** Entzug neben Anderem und Anderes allein; [Write.done] nennt den Stand allein nach den Entzügen. */
    private val mixed = listOf(
        Write("Entzug und neue Zuordnung", ACTIVE, listOf(editor)) { own().roles.isEmpty() },
        Write("Entzug und geändertes Attribut", ACTIVE, emptyList(), attribute = true) { own().roles.isEmpty() },
        Write("Aktivieren", ACTIVE, listOf(viewer), enabled = false) { !own().enabled && own().roles == setOf("viewer") },
    )

    /** Die Ausnehmung des fremden Kontos, deren Abgleichswert nicht vergleichbar ist: ohne und mit anderer Kennung. */
    private val incomparable = listOf<World.() -> Unit>(
        { exempt("u-9", match = OTHER, comparison = null) },
        { exempt("u-9", match = OTHER, comparison = target().comparisonId("andere")) },
    )

    /**
     * A-1: Jeder Entzug wirkt am verwalteten Konto auch neben einer nicht vergleichbaren fremden Ausnehmung.
     *
     * @spec SPEC-365 Nr. 2 g) und h) · SPEC-364 Nr. 5 c)
     */
    @Test
    fun `A-1 ein Entzug läuft bei ungeklärter Ausnehmung`() = each(incomparable, revocations) { foreign, write ->
        foreign()
        given(write)
        settled(OrderState.VERIFIED, null, write.name)
        assertTrue(write.done(this), write.name)
    }

    /**
     * A-2: Neben den Entzügen bleibt alles andere ungeschrieben; der Auftrag endet mit dem Fehler der Prüfung.
     *
     * @spec SPEC-365 Nr. 2 g) und h) · SPEC-364 Nr. 5 c)
     */
    @Test
    fun `A-2 der Rest unterbleibt bei ungeklärter Ausnehmung`() = each(incomparable, mixed) { foreign, write ->
        foreign()
        given(write)
        settled(OrderState.QUARANTINED, "OPERATION_UNSUPPORTED", write.name)
        assertTrue(write.done(this), write.name)
        assertTrue(target().calls.none { it.startsWith("write:assign") || it == "write:enable" }, write.name)
    }

    /**
     * A-3: Eine Anlage unterbleibt neben einer nicht vergleichbaren fremden Ausnehmung.
     *
     * @spec SPEC-365 Nr. 2 g) · SPEC-364 Nr. 5 c)
     */
    @Test
    fun `A-3 eine Anlage unterbleibt bei ungeklärter Ausnehmung`() = incomparable.forEach { foreign ->
        World().run {
            foreign()
            creation()
            settled(OrderState.QUARANTINED, "OPERATION_UNSUPPORTED")
            noWrite()
        }
    }

    /**
     * A-4: Ein Konto, dessen Anlage allein das Kennzeichen nachweist, ist verwaltet; die Sperre wirkt neben einer
     * ungeklärten Prüfung und neben einem Treffer allein über den Abgleichswert.
     *
     * @spec SPEC-365 Nr. 2 f) (1) und h) · SPEC-365 Nr. 3 c)
     */
    @Test
    fun `A-4 die Sperre eines nachweislich angelegten Kontos wirkt`() = (incomparable + recordedValue).forEach { foreign ->
        World().run {
            foreign()
            target().users["u-1"] = FakeTarget.User("u-1", ADA, true, mutableSetOf(), marker = "nachweis")
            pair(null)
            proof("nachweis")
            order(DISABLED, emptyList())
            settled(OrderState.VERIFIED, null)
            assertFalse(own().enabled)
        }
    }

    /**
     * A-5: Eine Ausnehmung mit der Kennung des verwalteten Kontos hält jedes Schreiben auf, ohne Vergleichskennung und
     * mit gleichem Abgleichswert.
     *
     * @spec SPEC-364 Nr. 5 a) (1) · SPEC-365 Nr. 2 a) und g)
     */
    @Test
    fun `A-5 ein Treffer der Kennung hält jedes Schreiben auf`() = each(
        listOf<World.() -> Unit>(
            { exempt("u-1", match = ADA, comparison = null) },
            { exempt("u-1", match = ADA, comparison = current()) },
            { exempt("u-1", match = ADA, comparison = null, named = false) },
        ),
        revocations + mixed,
    ) { exemption, write ->
        exemption()
        given(write)
        settled(OrderState.QUARANTINED, "SCOPE_VIOLATION", write.name)
        noWrite()
    }

    /**
     * A-6: Ohne Suchschlüssel wirkt der Austritt, wo die Ausnehmung ihre Kennung führt. Sonst wartet er ohne Schreiben,
     * auch neben einem Treffer allein über den Abgleichswert, und wirkt mit dem Schlüssel.
     *
     * @spec SPEC-365 Nr. 2 f) (2) und g) · SPEC-364 Nr. 5 b) und c)
     */
    @Test
    fun `A-6 ohne Suchschlüssel wartet der Austritt allein bei nicht vergleichbarer Kennung`() {
        World().run {
            exempt("u-9", match = OTHER, comparison = current())
            keys.available = false
            given(revocations.first())
            settled(OrderState.VERIFIED, null)
            assertFalse(own().enabled)
        }
        World().run {
            exempt("u-9", match = OTHER, comparison = current(), named = false)
            keys.available = false
            given(revocations.first())
            waitsThenDisables { keys.available = true }
        }
        World().run {
            exempt("u-9", match = ADA, comparison = current())
            exempt("u-8", match = null, comparison = null, named = false, keyId = "k-2")
            keys.remove("k-2")
            given(revocations.first())
            waitsThenDisables { keys.restore("k-2") }
        }
    }

    private fun World.waitsThenDisables(back: () -> Unit) {
        run()
        assertEquals(OrderState.RETRYABLE, only().state)
        assertEquals(1, only().readRetries)
        noWrite()
        back()
        settled(OrderState.VERIFIED, null)
        assertFalse(own().enabled)
    }

    /**
     * A-7: Trifft eine Ausnehmung das verwaltete Konto allein über den Abgleichswert, wirkt jeder Entzug an ihm; das
     * ausgenommene Konto bleibt.
     *
     * @spec SPEC-365 Nr. 2 g) und h) · SPEC-364 Nr. 5 a) (2)
     */
    @Test
    fun `A-7 ein Entzug läuft bei einem Treffer allein über den Abgleichswert`() = revocations.forEach { write ->
        World().run {
            sameValue()
            given(write)
            settled(OrderState.VERIFIED, null, write.name)
            assertTrue(write.done(this), write.name)
            assertEquals(FOREIGN, target().users["u-9"], write.name)
        }
    }

    /**
     * A-8: Ist der Abgleichswert des verwalteten Kontos nicht bestimmbar, wirkt der Austritt; eine Änderung endet mit
     * `MATCH_VALUE_UNDETERMINED`, auch im Audit.
     *
     * @spec SPEC-364 Nr. 5 c) · SPEC-365 Nr. 2 h) · SPEC-139
     */
    @Test
    fun `A-8 ein nicht bestimmbarer Abgleichswert hält allein die Änderung auf`() {
        World().run {
            exempt("u-9", match = OTHER, comparison = current())
            target().undetermined += "u-1"
            given(revocations.first())
            settled(OrderState.VERIFIED, null)
            assertFalse(own().enabled)
        }
        World().run {
            exempt("u-9", match = OTHER, comparison = current())
            target().undetermined += "u-1"
            given(Write("Attribut", ACTIVE, listOf(viewer), attribute = true) { true })
            settled(OrderState.QUARANTINED, "MATCH_VALUE_UNDETERMINED")
            noWrite()
        }
    }

    /**
     * A-9: Neben einem Treffer allein über den Abgleichswert unterbleibt alles außer den Entzügen; der Auftrag endet
     * mit `SCOPE_VIOLATION`. Grenze: Eine Wiederaufnahme führt das Modul nicht; der Auftrag bleibt in `QUARANTINED`.
     *
     * @spec SPEC-365 Nr. 2 g) und h)
     */
    @Test
    fun `A-9 der Rest unterbleibt bei einem Treffer allein über den Abgleichswert`() = mixed.forEach { write ->
        World().run {
            sameValue()
            given(write)
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION", write.name)
            assertTrue(write.done(this), write.name)
            val calls = target().calls.toList()
            run()
            assertEquals(calls, target().calls, "nach dem Ende kein weiterer Aufruf")
        }
    }

    /**
     * Zeigt das Lesen nach einem angenommenen Entzug ihn noch als offen, endet der Auftrag nicht mit dem Grund der
     * Ausnehmung; der nächste Versuch entzieht erneut, danach endet er mit ihm.
     *
     * @spec SPEC-365 Nr. 2 h)
     */
    @Test
    fun `ein angenommener, noch sichtbarer Entzug hält den Auftrag neben einer Ausnehmung offen`() = World().run {
        sameValue()
        given(mixed.first())
        target().acceptWithoutEffect = true
        run()
        assertEquals(OrderState.RECONCILING, only().state)
        assertEquals(setOf("viewer"), own().roles)
        target().acceptWithoutEffect = false
        settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
        assertTrue(own().roles.isEmpty())
    }

    /**
     * A-10: Eine Anlage mit dem Abgleichswert einer Ausnehmung und ein nicht verwalteter Fund mit ihm enden ohne
     * Schreiben, ohne zweites Konto.
     *
     * @spec SPEC-365 Nr. 2 a) und g) · SPEC-364 Nr. 5 a) (2)
     */
    @Test
    fun `A-10 Anlage und Fund mit ausgenommenem Abgleichswert enden mit SCOPE_VIOLATION`() {
        World().run {
            exempt("u-9", match = ADA, comparison = current())
            creation()
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertTrue(target().users.isEmpty())
        }
        World().run {
            sameValue()
            creation()
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertEquals(setOf("u-9"), target().users.keys)
        }
    }

    /**
     * A-11: Ein nicht verwalteter Fund endet mit `SCOPE_VIOLATION`, gleich ob die Prüfung ungeklärt ist oder nicht
     * trifft und ob der Auftrag aktiviert oder deaktiviert.
     *
     * @spec SPEC-365 Nr. 2 e) und g)
     */
    @Test
    fun `A-11 ein nicht verwalteter Fund bleibt unberührt`() {
        val foreign = incomparable + { exempt("u-9", match = OTHER, comparison = current()) }
        each(foreign, listOf(ACTIVE, DISABLED)) { exemption, state ->
            exemption()
            target().users["u-5"] = FakeTarget.User("u-5", ADA, true, mutableSetOf())
            pair(null)
            order(state, if (state == ACTIVE) listOf(viewer) else emptyList())
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
        }
    }

    /**
     * A-12: Wird die Prüfung zwischen Vorprüfung und erstem Schreiben ungeklärt oder zum Treffer allein über den
     * Abgleichswert, endet der Versuch mit `STOP` und nicht dauerhaft; der nächste führt allein den Entzug aus.
     *
     * @spec SPEC-365 Nr. 2 h) · SPEC-450 Nr. 6 b)
     */
    @Test
    fun `A-12 ein Wechsel vor dem ersten Schreiben lässt dem nächsten Versuch die Entzüge`() {
        val changes = listOf<Pair<World.() -> Unit, String>>(
            incomparable.first() to "OPERATION_UNSUPPORTED",
            sameValue to "SCOPE_VIOLATION",
        )
        changes.forEach { (change, reason) ->
            World().run {
                given(mixed.first())
                target().onApply = {
                    target().onApply = {}
                    change()
                }
                run()
                assertEquals(OrderState.RETRYABLE, only().state)
                assertNull(only().lastReasonCode)
                assertEquals(0, only().attempts)
                noWrite()
                settled(OrderState.QUARANTINED, reason)
                assertEquals(listOf("write:revoke:REALM_ROLE:viewer"), target().calls.filter { it != "read" })
            }
        }
    }

    /**
     * A-13: Entsteht zwischen Vorprüfung und erstem Schreiben eine Ausnehmung mit der Kennung des Kontos bzw. beim
     * Anlegen eine mit seinem Abgleichswert, geht kein Schreiben, und der Versuch endet mit ihrem Grund.
     *
     * @spec SPEC-365 Nr. 2 a) und g) · SPEC-450 Nr. 6 b)
     */
    @Test
    fun `A-13 eine Ausnehmung vor dem ersten Schreiben hält es auf`() {
        World().run {
            given(mixed.first())
            target().onApply = { exempt("u-1", match = null, comparison = null) }
            run()
            assertEquals("SCOPE_VIOLATION", only().lastReasonCode)
            noWrite()
        }
        World().run {
            creation()
            target().onApply = { exempt("u-9", match = ADA, comparison = current()) }
            run()
            assertEquals("SCOPE_VIOLATION", only().lastReasonCode)
            noWrite()
        }
    }

    /**
     * Entsteht die Ausnehmung nach dem ersten Schreiben eines Auftrags, geht kein weiteres; der gesendete Aufruf wird
     * zuerst gelesen, danach endet der Auftrag mit ihrem Grund.
     *
     * @spec SPEC-365 Nr. 2 h) · SPEC-450 Nr. 6 b)
     */
    @Test
    fun `eine Ausnehmung nach dem ersten Schreiben hält jedes weitere auf`() = World().run {
        given(mixed.first())
        target().afterWrite = { exempt("u-1", match = null, comparison = null) }
        run()
        assertEquals(OrderState.RECONCILING, only().state)
        settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
        assertEquals(1, target().writes)
        assertTrue(own().roles.isEmpty())
    }

    /**
     * A-14: Neben einer vergleichbaren fremden Ausnehmung ohne Treffer wirkt jede Schreibart regulär.
     *
     * @spec SPEC-364 Nr. 5 b) · SPEC-365 Nr. 2 g)
     */
    @Test
    fun `A-14 ohne Treffer wirkt jede Schreibart`() {
        val full = listOf(
            Write("Entzug und neue Zuordnung", ACTIVE, listOf(editor)) { own().roles == setOf("editor") },
            Write("Aktivieren", ACTIVE, listOf(viewer), enabled = false) { own().enabled },
        )
        each(listOf(true, false), revocations + full) { named, write ->
            exempt("u-9", match = OTHER, comparison = current(), named = named)
            given(write)
            settled(OrderState.VERIFIED, null, write.name)
            assertTrue(write.done(this), write.name)
        }
        World().run {
            exempt("u-9", match = OTHER, comparison = current())
            creation()
            settled(OrderState.VERIFIED, null)
            assertEquals(setOf("viewer"), target().user(ADA)?.roles)
        }
    }

    /**
     * A-15: Ist das verwaltete Konto verschwunden und trägt ein ausgenommenes seinen Abgleichswert, endet die Sperre
     * ohne Schreiben `VERIFIED` und meldet beide Konten mit ihren Suchwerten; `ACTIVE` ist an ihm `SCOPE_VIOLATION`.
     *
     * @spec SPEC-450 Nr. 2 g) (1) und (2) · SPEC-365 Nr. 2 · SPEC-123 g)
     */
    @Test
    fun `A-15 die Sperre eines verschwundenen Kontos berührt das ausgenommene nicht`() {
        listOf(DISABLED, DELETED).forEach { state ->
            World().run {
                sameValue()
                pair("u-1")
                order(state, emptyList())
                settled(OrderState.VERIFIED, null, state.name)
                noWrite()
                assertEquals(FOREIGN, target().users["u-9"])
                assertEquals(listOf(missing(accountRef = ref("u-1"), found = true, foundAccountRef = ref("u-9"))), drifts())
            }
        }
        World().run {
            sameValue()
            pair("u-1")
            order(ACTIVE, listOf(viewer))
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertEquals(emptyList<Drift>(), drifts())
        }
    }

    /**
     * Ohne ein anderes Konto an seiner Stelle meldet die Sperre das verschwundene Konto, das Löschen nicht; das
     * `account` führt nach der Sperre `DISABLED`.
     *
     * @spec SPEC-450 Nr. 2 g) (1) · SPEC-123 g)
     */
    @Test
    fun `ein verschwundenes Konto ohne ein anderes meldet allein die Sperre`() {
        World().run {
            pair("u-1")
            order(DISABLED, emptyList())
            settled(OrderState.VERIFIED, null)
            noWrite()
            assertEquals("DISABLED", accountState())
            assertEquals(listOf(missing(accountRef = ref("u-1"), found = false)), drifts())
        }
        World().run {
            pair("u-1")
            order(DELETED, emptyList())
            settled(OrderState.VERIFIED, null)
            noWrite()
            assertEquals(emptyList<Drift>(), drifts())
        }
    }

    /**
     * Ohne verfügbaren Suchschlüssel entsteht die Meldung ohne Suchwerte.
     *
     * @spec SPEC-123 g)
     */
    @Test
    fun `die Meldung des verschwundenen Kontos entsteht ohne Suchschlüssel`() {
        listOf<World.() -> Unit>({ keys.available = false }, { use(null) }).forEach { without ->
            World().run {
                without()
                target().users["u-9"] = FOREIGN
                pair("u-1")
                order(DISABLED, emptyList())
                settled(OrderState.VERIFIED, null)
                assertEquals(listOf(missing(accountRef = null, found = true)), drifts())
            }
        }
    }

    /**
     * Scheitert das Anfügen der Meldung, sind weder `VERIFIED` noch das `account` geschrieben; der nächste Versuch
     * schreibt beides mit genau einer Meldung.
     *
     * @spec SPEC-450 Nr. 2 g) (1) · SPEC-253 Nr. 10 c)
     */
    @Test
    fun `die Meldung des verschwundenen Kontos steht in der Transaktion von VERIFIED`() = World().run {
        sameValue()
        pair("u-1")
        order(DISABLED, emptyList())
        failDrift(true)
        run()
        assertEquals(OrderState.RETRYABLE, only().state)
        assertNull(accountState())
        assertEquals(0, events())
        failDrift(false)
        settled(OrderState.VERIFIED, null)
        assertEquals("DISABLED", accountState())
        assertEquals(1, drifts().size)
    }

    /**
     * Der Suchwert des Abgleichswerts entsteht aus der Vergleichsform des Ziels: Zwei Kodierungen desselben Werts
     * treffen dieselbe Ausnehmung, bei der Anlage der Wert der Vorgabe, am verwalteten Konto der gelesene.
     *
     * @spec SPEC-364 Nr. 5 a) · SPEC-450 Nr. 1
     */
    @Test
    fun `zwei Kodierungen des Abgleichswerts treffen dieselbe Ausnehmung`() = listOf(ADA, "Ada@Example.org").forEach { value ->
        World().run {
            target().matchForm = { it.lowercase(Locale.ROOT) }
            exempt("u-9", match = ADA, comparison = current())
            pair(null)
            order(ACTIVE, listOf(viewer), value)
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION", value)
            noWrite()
        }
        World().run {
            target().matchForm = { it.lowercase(Locale.ROOT) }
            exempt("u-9", match = ADA, comparison = current())
            given(mixed.first())
            target().users["u-1"] = own().copy(username = value)
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION", value)
            assertEquals(emptySet<String>(), own().roles, value)
        }
    }

    /**
     * Verbraucht die Schlüsselverwahrung die Lease, ergeht kein Schreiben; sonst verlängert die Zusage die Lease ab
     * dem Ende der Prüfung.
     *
     * @spec SPEC-119 Nr. 3
     */
    @Test
    fun `die Lease gilt nach der Ausnehmungsprüfung`() {
        fun World.slow(seconds: Long) {
            exempt("u-9", match = OTHER, comparison = current())
            given(revocations.first())
            target().onApply = {
                target().onApply = {}
                keys.onMac = {
                    keys.onMac = {}
                    advance(Duration.ofSeconds(seconds))
                }
            }
        }
        World().run {
            slow(299)
            run()
            noWrite()
            assertEquals(OrderState.RETRYABLE, only().state)
            settled(OrderState.VERIFIED, null)
        }
        World().run {
            slow(100)
            var lease: Instant? = null
            target().afterWrite = { lease = only().leaseUntil }
            run()
            assertEquals(now().plusSeconds(300), lease)
        }
    }

    /**
     * Ein gesendeter Aufruf mit offenem Ausgang geht der Ausnehmung vor: Im Sichtbarkeitsfenster wartet der Auftrag,
     * mit sichtbarer Wirkung ist er verifiziert, ohne sie endet er nach dem Fenster mit dem Grund der Ausnehmung.
     *
     * @spec SPEC-365 Nr. 2 · SPEC-138 Nr. 5
     */
    @Test
    fun `eine Ausnehmung beendet keinen Auftrag im offenen Sichtbarkeitsfenster`() {
        val late = listOf<World.() -> Unit>(
            { exempt("u-1", match = null, comparison = null) },
            { exempt("u-9", match = ADA, comparison = current()) },
            {
                exempt("u-9", match = null, comparison = null, named = false)
                keys.available = false
            },
        )
        late.forEachIndexed { index, exempted ->
            listOf(true, false).forEach { effective ->
                World(WINDOW).run {
                    target().visibilityDelay = Duration.ofSeconds(60)
                    target().acceptWithoutEffect = !effective
                    given(Write("Zuordnung", ACTIVE, listOf(viewer, editor)) { true })
                    run()
                    exempted()
                    advance(Duration.ofSeconds(10))
                    run()
                    assertEquals(OrderState.RECONCILING to null, only().state to only().lastReasonCode, "Fall $index")
                    if (effective) {
                        settled(OrderState.VERIFIED, null, "Fall $index")
                    } else {
                        advance(WINDOW)
                        run()
                        val reason = if (index == 2) "PRINCIPAL_KEY_UNAVAILABLE" else "SCOPE_VIOLATION"
                        if (index < 2) assertEquals(reason, only().lastReasonCode, "Fall $index")
                        else assertEquals(OrderState.RETRYABLE, only().state, "Fall $index")
                    }
                }
            }
        }
    }

    /**
     * Auch der Fund eines fremden Kontos und ein Grund des Auftrags selbst beenden ihn erst nach dem Fenster.
     *
     * @spec SPEC-365 Nr. 2 · SPEC-138 Nr. 5
     */
    @Test
    fun `kein dauerhafter Grund beendet einen Auftrag mit offenem Ausgang im Sichtbarkeitsfenster`() {
        val forbidden = listOf(viewer, TargetGrant("REALM_ROLE", "verboten"))
        val found = listOf<Pair<String, World.() -> Unit>>(
            "SCOPE_VIOLATION" to {
                target().users["u-9"] = FOREIGN
                pair(null)
                order(ACTIVE, listOf(viewer), sent = true)
            },
            "PRIVILEGE_EXCEEDED" to {
                pair(null)
                order(ACTIVE, forbidden, sent = true)
            },
            "PRIVILEGE_EXCEEDED" to {
                target().users["u-1"] = FakeTarget.User("u-1", ADA, true, mutableSetOf())
                pair("u-1")
                order(ACTIVE, forbidden, sent = true)
            },
        )
        found.forEachIndexed { index, (reason, setup) ->
            World(WINDOW).run {
                setup()
                run()
                assertEquals(OrderState.RECONCILING to null, only().state to only().lastReasonCode, "Fall $index")
                advance(WINDOW)
                settled(OrderState.QUARANTINED, reason, "Fall $index")
                noWrite()
            }
        }
    }

    /**
     * Ein Objekt an der Kennung des Paars mit anderer `stableId` ist nicht das verwaltete.
     *
     * @spec SPEC-365 Nr. 2 f) (1)
     */
    @Test
    fun `ein Objekt mit anderer stableId ist nicht verwaltet`() = listOf("s-1", "s-2").forEach { stable ->
        World().run {
            target().users["u-1"] = FakeTarget.User("u-1", ADA, true, mutableSetOf(), stableId = stable)
            pair("u-1", stableId = "s-1")
            order(ACTIVE, listOf(viewer))
            if (stable == "s-1") settled(OrderState.VERIFIED, null)
            else settled(OrderState.QUARANTINED, "SCOPE_VIOLATION").also { noWrite() }
        }
    }

    /**
     * A-16: Fehlt der Suchschlüssel, wartet die Anlage und gelingt mit ihm.
     *
     * @spec SPEC-364 Nr. 5 c) · SPEC-365 Nr. 2 g)
     */
    @Test
    fun `A-16 ohne Suchschlüssel wartet die Anlage`() = World().run {
        exempt("u-9", match = OTHER, comparison = current(), named = false)
        keys.available = false
        creation()
        run()
        assertEquals(OrderState.RETRYABLE, only().state)
        noWrite()
        keys.available = true
        settled(OrderState.VERIFIED, null)
        assertEquals(setOf("viewer"), target().user(ADA)?.roles)
    }

    /**
     * Ein Port, der einen Suchwert ohne 32 Bytes liefert, gilt wie nicht verfügbar; ebenso ein fehlender.
     *
     * @spec SPEC-346 Nr. 2 b) · SPEC-364 Nr. 5 c)
     */
    @Test
    fun `ein kurzer Suchwert und ein fehlender Port sind kein Vergleich`() {
        val short = { world: World ->
            object : LookupKeyProvider by world.keys {
                override fun mac(tenantId: TenantId, keyId: String, input: ByteArray) =
                    world.keys.mac(tenantId, keyId, input).copyOf(31)
            }
        }
        listOf<(World) -> LookupKeyProvider?>(short, { null }).forEach { provider ->
            World().run {
                use(provider(this))
                exempt("u-9", match = ADA, comparison = current(), named = false)
                creation()
                run()
                assertEquals(OrderState.RETRYABLE, only().state)
                noWrite()
            }
        }
    }

    /**
     * A-17: Ein nicht verwalteter Fund, dessen Abgleichswert nicht bestimmbar ist, wird ohne Erstübernahme nicht
     * übernommen und nicht beschrieben.
     *
     * @spec SPEC-365 Nr. 2 e)
     */
    @Test
    fun `A-17 ein nicht verwalteter Fund mit nicht bestimmbarem Wert wird nicht übernommen`() = World().run {
        exempt("u-9", match = OTHER, comparison = current())
        target().users["u-5"] = FakeTarget.User("u-5", ADA, true, mutableSetOf())
        target().undetermined += "u-5"
        creation()
        settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
        noWrite()
    }

    /**
     * A-18: Liefert das Ziel keine Vergleichsform, wirkt der Austritt; Änderung und Anlage unterbleiben mit dem
     * gelieferten Code. Ein vorübergehender Fehler lässt den Auftrag offen, außer die Vergleichskennung fehlt.
     *
     * @spec SPEC-364 Nr. 5 c) · SPEC-365 Nr. 2 g) und h) · SPEC-239 Nr. 2 c) (1)
     */
    @Test
    fun `A-18 ohne Vergleichsform laufen allein die Entzüge`() {
        val permanent = listOf("OPERATION_UNSUPPORTED", "MAPPING_VIOLATION").map {
            ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, it)
        }
        val transient = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)
        each(permanent + transient, listOf(true, false)) { failure, known ->
            exempt("u-9", match = OTHER, comparison = current().takeIf { known })
            target().matchKeyFailure = failure
            given(revocations.first())
            settled(OrderState.VERIFIED, null)
            assertFalse(own().enabled)
        }
        val rest = listOf<World.() -> Unit>(
            { given(Write("Attribut", ACTIVE, listOf(viewer), attribute = true) { true }) },
            { creation() },
        )
        each(permanent + transient, listOf(true, false)) { failure, known ->
            rest.forEach { order ->
                World().run {
                    exempt("u-9", match = OTHER, comparison = current().takeIf { known })
                    target().matchKeyFailure = failure
                    order()
                    if (failure == transient && known) {
                        run()
                        assertEquals(OrderState.RETRYABLE, only().state)
                    } else {
                        settled(OrderState.QUARANTINED, failure.reasonCode ?: "OPERATION_UNSUPPORTED")
                    }
                    noWrite()
                }
            }
        }
    }

    /**
     * Neben einem vorübergehenden Fehler der Vergleichsform zählt der Versuch mit gesendetem Entzug als Versuch und
     * bleibt offen; danach wirkt der Rest.
     *
     * @spec SPEC-365 Nr. 2 h) · SPEC-239 Nr. 2 c) (2)
     */
    @Test
    fun `nach dem Entzug wartet der Rest auf die Vergleichsform`() = World().run {
        exempt("u-9", match = OTHER, comparison = current())
        target().matchKeyFailure = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE)
        given(mixed.first())
        run()
        assertEquals(OrderState.RETRYABLE, only().state)
        assertEquals(1 to 0, only().attempts to only().readRetries)
        assertTrue(own().roles.isEmpty())
        target().matchKeyFailure = null
        settled(OrderState.VERIFIED, null)
        assertEquals(setOf("editor"), own().roles)
    }

    /**
     * A-19: Eine Ausnehmung ohne Suchwert des Abgleichswerts, mit und ohne überlieferte Kennung, schützt ihr Konto und
     * hält ohne Vergleichsform kein anderes auf.
     *
     * @spec SPEC-364 Nr. 5 a) (1), b) und d) · SPEC-365 Nr. 2 g)
     */
    @Test
    fun `A-19 eine Ausnehmung allein über die Kennung hält allein ihr Konto auf`() = listOf(true, false).forEach { named ->
        val unavailable = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "OPERATION_UNSUPPORTED")
        World().run {
            target().matchKeyFailure = unavailable
            exempt("u-1", match = null, comparison = null, named = named)
            given(mixed.first())
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
        }
        World().run {
            target().matchKeyFailure = unavailable
            exempt("u-9", match = null, comparison = null, named = named)
            target().users["u-9"] = FOREIGN.copy()
            creation()
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertEquals(setOf("u-9"), target().users.keys)
        }
        listOf<World.() -> Unit>({ given(mixed.first()) }, { creation() }).forEach { order ->
            World().run {
                target().matchKeyFailure = unavailable
                exempt("u-9", match = null, comparison = null, named = named)
                order()
                settled(OrderState.VERIFIED, null)
            }
        }
    }

    /**
     * Eine beendete Ausnehmung und die eines anderen Ziels halten nichts auf.
     *
     * @spec SPEC-364 Nr. 6
     */
    @Test
    fun `eine beendete Ausnehmung und die eines anderen Ziels gelten nicht`() = World().run {
        exempt("u-1", match = ADA, comparison = current(), state = ExemptionState.ENDED)
        exempt("u-1", match = ADA, comparison = current(), targetId = "anderes")
        given(mixed.first())
        settled(OrderState.VERIFIED, null)
        assertEquals(setOf("editor"), own().roles)
    }

    private fun <A, B> each(first: List<A>, second: List<B>, case: World.(A, B) -> Unit) =
        first.forEach { a -> second.forEach { b -> World().case(a, b) } }

    /** Ein frischer Aufbau je Lauf eines Falls. */
    private class World(private val window: Duration? = null) : ProvisioningFixture() {
        val keys = FakeLookupKeys("k-1", "k-2")
        private val deleting = binding.copy(mapping = mapping.copy(allowDelete = true), visibilityWindow = window)
        private var guarded = processor(keys)
        private var exempted = 0L

        private fun processor(provider: LookupKeyProvider?) = OrderProcessor(uow, records, objects, relations,
            listOf(deleting), clock, audit, activeTenants(tenant), random = NO_JITTER,
            standCauses = objects.standCauses, lookupKeys = provider)

        fun use(provider: LookupKeyProvider?) {
            guarded = processor(provider)
        }

        fun target() = target

        fun own() = target.users.getValue("u-1")

        fun current() = target.comparisonId(target.comparisonRule)

        fun only() = orders().single()

        fun run() = guarded.runProvisioning(tenant)

        fun pair(externalId: String?, stableId: String? = null) =
            pairOf(externalId, stableId, everManaged = externalId != null, desiredVersion = 1)

        fun proof(marker: String) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            Accounts(objects, relations, records, clock, objects.standCauses)
                .recordCreation(tx, tenant, "kc", identity, CreationProof(marker))
        }

        /** Der Auftrag; mit [sent] ist ein Aufruf mit offenem Ausgang gesendet, und das Sichtbarkeitsfenster läuft. */
        fun order(
            state: TargetObjectState?, wanted: List<TargetGrant>?, value: String = ADA, sent: Boolean = false,
        ) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val desired = TargetObject(identity, "user", TypedValue.Text(value), state = state, assignments = wanted)
            val pending = pendingOrder(identity, desired)
            val order = if (!sent) pending else pending.copy(state = OrderState.RECONCILING, attempts = 1,
                outcomeUnknown = true, visibleUntil = clock.now().plus(checkNotNull(window)))
            records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
        }

        /** Das verwaltete Konto `u-1` mit der Rolle `viewer` und der Auftrag der Schreibart. */
        fun given(write: Write) {
            target.users["u-1"] = FakeTarget.User("u-1", ADA, write.enabled, mutableSetOf("viewer"))
            pair("u-1")
            if (write.attribute) target.extraDifferences =
                listOf(Difference(DifferenceKind.ATTRIBUTE, "phone", new = listOf(TypedValue.Text("1"))))
            order(write.state, write.wanted)
        }

        fun creation() {
            pair(null)
            order(ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer")))
        }

        /** Eine Ausnehmung des Kontos [account]; ohne [named] führt sie wie nach einem Restore keine `externalId`. */
        fun exempt(
            account: String, match: String?, comparison: String?, named: Boolean = true, keyId: String = "k-1",
            state: ExemptionState = ExemptionState.ACTIVE, targetId: String = "kc",
        ) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            fun mac(kind: String, value: String) = HexFormat.of().formatHex(FakeLookupKeys.hmac(keyId,
                "[\"account-exemption\",\"t-1\",\"$targetId\",\"$kind\",\"$value\"]".toByteArray()))
            records.insert(tx, tenant, RecordAccountExemptions.TABLE, AccountExemption(
                UUID(0, ++exempted), targetId, account.takeIf { named }, keyId, mac("ID", account),
                match?.let { mac("MATCH", it) }, null, null, state, null,
                CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true), 1, comparison,
            ).record())
        }

        /** Fährt den Auftrag bis zu seinem Ende und prüft Zustand, Code und das Ereignis des Ergebnisses. */
        fun settled(state: OrderState, reason: String?, message: String = "") {
            repeat(ROUNDS) {
                if (only().state !in setOf(OrderState.VERIFIED, OrderState.QUARANTINED)) {
                    clock.advance(Duration.ofSeconds(301))
                    run()
                }
            }
            assertEquals(state to reason, only().state to only().lastReasonCode, message)
            val event = audit.of("PROVISIONING_RESULT").single()
            assertEquals(if (reason == null) "VERIFIED" else "PERMANENT_FAILURE", event.outcome, message)
            assertEquals(reason, event.reasonCode, message)
        }

        fun advance(duration: Duration) = clock.advance(duration)

        fun now(): Instant = clock.now()

        /** Das Anfügen einer Meldung `DRIFT_REPORTED` scheitert, solange [fails] gilt. */
        fun failDrift(fails: Boolean) {
            audit.failOn = { if (fails && it.action == "DRIFT_REPORTED") IllegalStateException("Anfügen") else null }
        }

        fun events() = audit.events.size

        fun drifts() = audit.of("DRIFT_REPORTED").map { it.drift }

        fun missing(accountRef: String?, found: Boolean, foundAccountRef: String? = null) = Drift("kc", "ACCOUNT_MISSING",
            identityId = identity.toString(), accountRef = accountRef, found = found, foundAccountRef = foundAccountRef)

        /** Der Suchwert der Kennung [account] unter dem aktiven Schlüssel. */
        fun ref(account: String): String = Base64.getUrlEncoder().withoutPadding().encodeToString(
            FakeLookupKeys.hmac("k-1", "[\"account-exemption\",\"t-1\",\"kc\",\"ID\",\"$account\"]".toByteArray()))

        fun accountState() = (account()?.properties?.get("state") as TypedValue.Text?)?.value

        fun noWrite() = assertEquals(emptyList<String>(), target.calls.filter { it != "read" })
    }

    private companion object {
        const val ADA = "ada@example.org"
        const val OTHER = "fremd@example.org"
        const val ROUNDS = 12
        val WINDOW: Duration = Duration.ofSeconds(300)
        val FOREIGN get() = FakeTarget.User("u-9", ADA, true, mutableSetOf("viewer"))

        /** Die Ausnehmung von `u-9` führt den Abgleichswert des verwalteten Kontos; das Ziel zeigt `u-9` nicht. */
        val recordedValue: World.() -> Unit = { exempt("u-9", match = ADA, comparison = current()) }

        /** Das ausgenommene Konto `u-9` trägt denselben Abgleichswert wie das verwaltete, bei gleicher Vergleichsform. */
        val sameValue: World.() -> Unit = {
            target().users["u-9"] = FOREIGN
            exempt("u-9", match = ADA, comparison = current())
        }
    }
}
