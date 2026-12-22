package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.TargetGrant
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
import java.util.Locale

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

    private val revocations = listOf(
        ExemptionWrite("Deaktivieren", DISABLED, listOf(viewer)) { !own().enabled },
        ExemptionWrite("Entzug", ACTIVE, emptyList()) { own().roles.isEmpty() },
        ExemptionWrite("Löschen", DELETED, listOf(viewer)) { "u-1" !in target().users },
    )

    /** Entzug neben Anderem und Anderes allein; [ExemptionWrite.done] nennt den Stand allein nach den Entzügen. */
    private val mixed = listOf(
        ExemptionWrite("Entzug und neue Zuordnung", ACTIVE, listOf(editor)) { own().roles.isEmpty() },
        ExemptionWrite("Entzug und geändertes Attribut", ACTIVE, emptyList(), attribute = true) { own().roles.isEmpty() },
        ExemptionWrite("Aktivieren", ACTIVE, listOf(viewer), enabled = false) { !own().enabled && own().roles == setOf("viewer") },
    )

    /** Die Ausnehmung des fremden Kontos, deren Abgleichswert nicht vergleichbar ist: ohne und mit anderer Kennung. */
    private val incomparable = listOf<ExemptionWorld.() -> Unit>(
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
        ExemptionWorld().run {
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
        ExemptionWorld().run {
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
        listOf<ExemptionWorld.() -> Unit>(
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
        ExemptionWorld().run {
            exempt("u-9", match = OTHER, comparison = current())
            keys.available = false
            given(revocations.first())
            settled(OrderState.VERIFIED, null)
            assertFalse(own().enabled)
        }
        ExemptionWorld().run {
            exempt("u-9", match = OTHER, comparison = current(), named = false)
            keys.available = false
            given(revocations.first())
            waitsThenDisables { keys.available = true }
        }
        ExemptionWorld().run {
            exempt("u-9", match = ADA, comparison = current())
            exempt("u-8", match = null, comparison = null, named = false, keyId = "k-2")
            keys.remove("k-2")
            given(revocations.first())
            waitsThenDisables { keys.restore("k-2") }
        }
    }

    private fun ExemptionWorld.waitsThenDisables(back: () -> Unit) {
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
        ExemptionWorld().run {
            sameValue()
            given(write)
            settled(OrderState.VERIFIED, null, write.name)
            assertTrue(write.done(this), write.name)
            assertEquals(ExemptionWorld.FOREIGN, target().users["u-9"], write.name)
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
        ExemptionWorld().run {
            exempt("u-9", match = OTHER, comparison = current())
            target().undetermined += "u-1"
            given(revocations.first())
            settled(OrderState.VERIFIED, null)
            assertFalse(own().enabled)
        }
        ExemptionWorld().run {
            exempt("u-9", match = OTHER, comparison = current())
            target().undetermined += "u-1"
            given(ExemptionWrite("Attribut", ACTIVE, listOf(viewer), attribute = true) { true })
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
        ExemptionWorld().run {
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
    fun `ein angenommener, noch sichtbarer Entzug hält den Auftrag neben einer Ausnehmung offen`() = ExemptionWorld().run {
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
        ExemptionWorld().run {
            exempt("u-9", match = ADA, comparison = current())
            creation()
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertTrue(target().users.isEmpty())
        }
        ExemptionWorld().run {
            sameValue()
            creation()
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertEquals(setOf("u-9"), target().users.keys)
        }
    }

    /** @spec SPEC-365 Nr. 2 a) und Nr. 3 a) die gelieferte Kennung zählt zu den Kennungen des Paars */
    @Test
    fun `L-24 die Ausnehmung des Kontos mit der gelieferten Kennung hält den Auftrag auf`() = ExemptionWorld().run {
        exempt("u-9", match = null, comparison = null)
        delivered("u-9")
        creation()
        settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
        noWrite()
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
        val changes = listOf<Pair<ExemptionWorld.() -> Unit, String>>(
            incomparable.first() to "OPERATION_UNSUPPORTED",
            sameValue to "SCOPE_VIOLATION",
        )
        changes.forEach { (change, reason) ->
            ExemptionWorld().run {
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
        ExemptionWorld().run {
            given(mixed.first())
            target().onApply = { exempt("u-1", match = null, comparison = null) }
            run()
            assertEquals("SCOPE_VIOLATION", only().lastReasonCode)
            noWrite()
        }
        ExemptionWorld().run {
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
    fun `eine Ausnehmung nach dem ersten Schreiben hält jedes weitere auf`() = ExemptionWorld().run {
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
            ExemptionWrite("Entzug und neue Zuordnung", ACTIVE, listOf(editor)) { own().roles == setOf("editor") },
            ExemptionWrite("Aktivieren", ACTIVE, listOf(viewer), enabled = false) { own().enabled },
        )
        each(listOf(true, false), revocations + full) { named, write ->
            exempt("u-9", match = OTHER, comparison = current(), named = named)
            given(write)
            settled(OrderState.VERIFIED, null, write.name)
            assertTrue(write.done(this), write.name)
        }
        ExemptionWorld().run {
            exempt("u-9", match = OTHER, comparison = current())
            creation()
            settled(OrderState.VERIFIED, null)
            assertEquals(setOf("viewer"), target().user(ADA)?.roles)
        }
    }

    /**
     * Der Suchwert des Abgleichswerts entsteht aus der Vergleichsform des Ziels: Zwei Kodierungen desselben Werts
     * treffen dieselbe Ausnehmung, bei der Anlage der Wert der Vorgabe, am verwalteten Konto der gelesene.
     *
     * @spec SPEC-364 Nr. 5 a) · SPEC-450 Nr. 1
     */
    @Test
    fun `zwei Kodierungen des Abgleichswerts treffen dieselbe Ausnehmung`() = listOf(ADA, "Ada@Example.org").forEach { value ->
        ExemptionWorld().run {
            target().matchForm = { it.lowercase(Locale.ROOT) }
            exempt("u-9", match = ADA, comparison = current())
            pair(null)
            order(ACTIVE, listOf(viewer), value)
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION", value)
            noWrite()
        }
        ExemptionWorld().run {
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
        fun ExemptionWorld.slow(seconds: Long) {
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
        ExemptionWorld().run {
            slow(299)
            run()
            noWrite()
            assertEquals(OrderState.RETRYABLE, only().state)
            settled(OrderState.VERIFIED, null)
        }
        ExemptionWorld().run {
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
        val late = listOf<ExemptionWorld.() -> Unit>(
            { exempt("u-1", match = null, comparison = null) },
            { exempt("u-9", match = ADA, comparison = current()) },
            {
                exempt("u-9", match = null, comparison = null, named = false)
                keys.available = false
            },
        )
        late.forEachIndexed { index, exempted ->
            listOf(true, false).forEach { effective ->
                ExemptionWorld(WINDOW).run {
                    target().visibilityDelay = Duration.ofSeconds(60)
                    target().acceptWithoutEffect = !effective
                    given(ExemptionWrite("Zuordnung", ACTIVE, listOf(viewer, editor)) { true })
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
        val found = listOf<Pair<String, ExemptionWorld.() -> Unit>>(
            "SCOPE_VIOLATION" to {
                target().users["u-9"] = ExemptionWorld.FOREIGN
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
            ExemptionWorld(WINDOW).run {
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
        ExemptionWorld().run {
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
    fun `A-16 ohne Suchschlüssel wartet die Anlage`() = ExemptionWorld().run {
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
        val short = { world: ExemptionWorld ->
            object : LookupKeyProvider by world.keys {
                override fun mac(tenantId: TenantId, keyId: String, input: ByteArray) =
                    world.keys.mac(tenantId, keyId, input).copyOf(31)
            }
        }
        listOf<(ExemptionWorld) -> LookupKeyProvider?>(short, { null }).forEach { provider ->
            ExemptionWorld().run {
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
    fun `A-17 ein nicht verwalteter Fund mit nicht bestimmbarem Wert wird nicht übernommen`() = ExemptionWorld().run {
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
        val rest = listOf<ExemptionWorld.() -> Unit>(
            { given(ExemptionWrite("Attribut", ACTIVE, listOf(viewer), attribute = true) { true }) },
            { creation() },
        )
        each(permanent + transient, listOf(true, false)) { failure, known ->
            rest.forEach { order ->
                ExemptionWorld().run {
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
    fun `nach dem Entzug wartet der Rest auf die Vergleichsform`() = ExemptionWorld().run {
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
        ExemptionWorld().run {
            target().matchKeyFailure = unavailable
            exempt("u-1", match = null, comparison = null, named = named)
            given(mixed.first())
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
        }
        ExemptionWorld().run {
            target().matchKeyFailure = unavailable
            exempt("u-9", match = null, comparison = null, named = named)
            target().users["u-9"] = ExemptionWorld.FOREIGN.copy()
            creation()
            settled(OrderState.QUARANTINED, "SCOPE_VIOLATION")
            noWrite()
            assertEquals(setOf("u-9"), target().users.keys)
        }
        listOf<ExemptionWorld.() -> Unit>({ given(mixed.first()) }, { creation() }).forEach { order ->
            ExemptionWorld().run {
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
    fun `eine beendete Ausnehmung und die eines anderen Ziels gelten nicht`() = ExemptionWorld().run {
        exempt("u-1", match = ADA, comparison = current(), state = ExemptionState.ENDED)
        exempt("u-1", match = ADA, comparison = current(), targetId = "anderes")
        given(mixed.first())
        settled(OrderState.VERIFIED, null)
        assertEquals(setOf("editor"), own().roles)
    }

    private fun <A, B> each(first: List<A>, second: List<B>, case: ExemptionWorld.(A, B) -> Unit) =
        first.forEach { a -> second.forEach { b -> ExemptionWorld().case(a, b) } }

    private companion object {
        const val ADA = ExemptionWorld.ADA
        const val OTHER = "fremd@example.org"
        val WINDOW: Duration = Duration.ofSeconds(300)

        /** Die Ausnehmung von `u-9` führt den Abgleichswert des verwalteten Kontos; das Ziel zeigt `u-9` nicht. */
        val recordedValue: ExemptionWorld.() -> Unit = { exempt("u-9", match = ADA, comparison = current()) }

        /** [ExemptionWorld.sameValue] als Ausgangslage eines Falls. */
        val sameValue: ExemptionWorld.() -> Unit = ExemptionWorld::sameValue
    }
}
