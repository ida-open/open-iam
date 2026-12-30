package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.ALIAS
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.CARD
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.NOTE
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.PROBE
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.TEAM
import io.github.pt9912.openiam.referenzanwendung.PseudonymVergleichSpeicher.Companion.K
import io.github.pt9912.openiam.referenzanwendung.PseudonymVergleichSpeicher.Companion.L
import java.nio.file.Path
import java.util.Base64
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Ein Prozess schreibt neue Werte pseudonymisierter Attribute (`PSEUDO-E2E-024`), mit freigegebenem Modell, Standwahl,
 * Tresor und PostgreSQL. Die auslösende Person ändert den Auftrag nach dem Ereignis, sodass der spätere Stand N gilt.
 */
@ExtendWith(ReferenzStartarchiv::class)
class ProzessPseudonymDurchstichTest {
    private fun world(
        name: String, paket: String = ProzessPseudonymFixture.SETZEN,
        attempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS, use: ProzessPseudonymFixture.() -> Unit,
    ) = ProzessPseudonymFixture(url, name, ReferenzStartarchiv.archive, paket, attempts).use(use)

    /**
     * Die Karte aus dem Ereignis hat keinen Tresoreintrag. Der Prozess entzieht die Rolle auf O einmal.
     * Die Schreibung und die Folgeinstanz verweisen beide auf die Partnerkarte.
     *
     * @spec PSEUDO-E2E-024 (f)
     * @spec LH-FA-33
     * @spec LH-FA-04
     */
    @Test
    fun `die abweichende Karte des Ereignisses beendet die Rolle genau einmal`() {
        world("pseudonym-entzug", ProzessPseudonymFixture.ENTZUG) {
            val holder = identity()
            val partner = grant(holder)
            drain()
            assertEquals("ACTIVE", assignment(holder))
            assertEquals(1L, references(partner, ProzessPseudonymFixture.ORDER))
            val order = revoke(holder, partner)
            drain()
            assertEquals(listOf("COMPLETED", "COMPLETED"), statuses(order))
            assertEquals("ENDED", assignment(holder))
            assertEquals(listOf("CREATE", "END"), transitions())
            assertEquals(2, selections().count { it == "ADDED_IDENTITY O" })
            assertEquals(1L, vaultEntries())
            assertEquals(3L, references(partner, ProzessPseudonymFixture.ORDER))
        }
    }

    /**
     * Beide Befehle schreiben einen neuen stabilen und einen neuen rückführbaren Wert, und derselbe Wert erneut ergibt
     * eine neue Version mit derselben Form.
     *
     * @spec SPEC-401 Nr. 1 e) (2)
     */
    @Test
    fun `beide Befehle schreiben neue Werte`() {
        world("pseudonym-anlegen", ProzessPseudonymFixture.ANLEGEN) {
            val unused = identity()
            val before = vaultEntries()
            val order = order(unused, "", "neu")
            drain()
            assertEquals("COMPLETED" to 0L, instance(order))
            assertEquals(before + 1, vaultEntries())
            val created = withAlias().single()
            assertEquals(form(identity(CARD to "neu"), CARD), form(created, CARD))
            assertTrue(checkNotNull(form(created, ALIAS)).startsWith("D1.mac-1."))
        }
        world("pseudonym-erneut") {
            val target = identity()
            for ((attribute, prefix) in listOf(CARD to "T1.", ALIAS to "D1.mac-1.")) {
                val version = stored(target).version
                order(target, attribute, "neu")
                drain()
                val form = checkNotNull(form(target, attribute))
                assertTrue(form.startsWith(prefix), form)
                order(target, attribute, "neu")
                drain()
                assertEquals(version + 2 to form, stored(target).version to form(target, attribute), attribute)
            }
        }
    }

    /**
     * Ein erzeugtes Ereignis trägt weder Wert noch gespeicherte Form eines Attributs noch die auslösende Person; sie
     * steht in den Urhebern der Zeile. Das Modell gibt [CARD], [ALIAS], [TEAM] und [NOTE] nicht zum Lesen frei.
     *
     * @spec SPEC-465 Nr. 3
     */
    @Test
    fun `ein erzeugtes Ereignis trägt keinen Wert, keine Form und keine Person`() {
        val type = "Gemeldet.v1"
        ProzessPseudonymFixture(url, "pseudonym-ereignis", ReferenzStartarchiv.archive,
            ProzessPseudonymFixture.melden(type), declaredEventTypes = listOf(type)).use { world ->
            val values = mapOf(CARD to "karte-4711", ALIAS to "alias-0815", TEAM to "Mustermannschaft",
                NOTE to "erika.mustermann@example.org")
            val id = world.identity(*values.toList().toTypedArray())
            world.drain()
            val (visible, causes) = world.events(type).single()
            val forms = listOf(CARD, ALIAS).map { checkNotNull(world.form(id, it)) }
            for (secret in values.values + forms + world.person) assertFalse(visible.contains(secret), secret)
            assertTrue(visible.contains(""""payload":{"definitionId":"melden""""), visible)
            assertTrue(visible.contains("$id"))
            assertTrue(causes.contains(world.person), causes)
        }
    }

    /**
     * Setzt der spätere Stand den Klartext, den die Identität der auslösenden Person trägt, wirkt die
     * Ereignisgrundlage: bei einem Token und bei einem stabilen Wert, den die Identität allein unter dem abgelösten
     * Schlüssel trägt. Einen Klartext, den keine Identität trägt, schreibt der spätere Stand mit den Formen beider
     * lesbaren Schlüssel.
     *
     * @spec PSEUDO-E2E-024 (a) und (g)
     */
    @Test
    fun `der Klartext der eigenen Identität führt auf die Ereignisgrundlage`() = world("pseudonym-vorteil") {
        own(CARD to "eigen", ALIAS to "eigen")
        rotate()
        for (attribute in listOf(CARD, ALIAS)) {
            val target = identity()
            val order = order(target, attribute, "frei")
            change(order, "x_value" to "eigen")
            drain()
            assertEquals("COMPLETED" to 0L, instance(order), attribute)
            assertEquals("OWN_ADVANTAGE_FALLBACK O", selections().last(), attribute)
            assertEquals(form(identity(attribute to "frei"), attribute), form(target, attribute), attribute)
        }
        val target = identity()
        val order = order(target, ALIAS, "frei")
        change(order, "x_value" to "niemand")
        drain()
        assertEquals("FOREIGN_CHANGE N", selections().last())
        assertEquals(form(identity(ALIAS to "niemand"), ALIAS), form(target, ALIAS))
        val forms = equalityForms(target)
        assertEquals(listOf("mac-1", "mac-2"), forms.map { it.first })
        assertEquals(form(target, ALIAS), forms.last().second)
    }

    /**
     * Ohne Eintrag und ohne Vorteil wirkt der spätere Stand mit dem einen Token, das die Vorbereitung gezogen hat, und
     * der Tresor führt dazu einen Verweis.
     *
     * @spec PSEUDO-E2E-024 (b)
     */
    @Test
    fun `gespeichert wird das Token der Vorbereitung`() = world("pseudonym-form") {
        own()
        val target = identity()
        val order = order(target, CARD, "frei")
        change(order, "x_value" to "neu")
        drain()
        assertEquals(listOf("FOREIGN_CHANGE N"), selections())
        val drawn = Base64.getUrlEncoder().withoutPadding().encodeToString(keys.drawn.single())
        assertEquals("T1.$drawn", form(target, CARD))
        assertEquals(1L to 1L, references(target) to vaultEntries())
    }

    /**
     * Setzt der spätere Stand neben dem rückführbaren Wert ein gewöhnliches Attribut zu Gunsten der auslösenden Person,
     * wirkt die Ereignisgrundlage auf ihrem eigenen Weg; vom verworfenen Versuch bleibt weder Eintrag noch Siegelzeile.
     *
     * @spec PSEUDO-E2E-024 (c)
     */
    @Test
    fun `ein verworfener Versuch hinterlässt nichts im Tresor`() = world("pseudonym-verworfen") {
        own(TEAM to "team")
        val target = identity()
        val order = order(target, "", "neu")
        change(order, "x_way" to TEAM)
        drain()
        assertEquals("COMPLETED" to 0L, instance(order))
        assertTrue("OWN_ADVANTAGE_FALLBACK O" in selections(), "${selections()}")
        val stored = stored(target)
        assertEquals(2L to "Text(value=unbeteiligt)", stored.version to "${stored.properties[NOTE]}")
        assertNull(stored.properties[TEAM])
        assertEquals(0L to false, vaultEntries() to sealed())
    }

    /**
     * Legt eine andere Transaktion erst die Siegelzeile und in der Wiederholung den Suchschlüssel an, endet der Schritt
     * nach zwei Durchläufen ohne Teilzustand und ohne gezählten Versuch; der nächste verwendet den fremden Eintrag. Mit
     * einem einzigen erlaubten Durchlauf endet er nach dem ersten als gezählter Versuch. Den Durchlauf ohne Versuch
     * zählt die Komposition an ihrem Beobachter.
     *
     * @spec PSEUDO-E2E-024 (h)
     * @spec SPEC-237 Nr. 4
     * @spec SPEC-124
     * @spec SPEC-684
     */
    @Test
    fun `Konflikte an Siegelzeile und Suchschlüssel teilen sich eine Wiederholung`() {
        for (attempts in listOf(ProcessKernel.TRANSACTION_MAX_ATTEMPTS, 1)) {
            world("pseudonym-konflikt-$attempts", attempts = attempts) {
                own()
                val target = identity()
                val order = order(target, CARD, "frei")
                change(order, "x_value" to "neu")
                var peers = 0
                keys.onActiveSeal = {
                    seal()
                    keys.onSeal = {
                        peers++
                        entry("neu")
                    }
                }
                drain()

                val repeated = attempts > 1
                assertEquals("RUNNING" to if (repeated) 0L else 1L, instance(order), "$attempts")
                assertEquals(if (repeated) 1L else 0L, deferrals(order), "$attempts")
                val deferred = BrokerSignalsProbe.Count("blf.process.step.deferred",
                    mapOf("code" to "PSEUDONYMIZATION_UNAVAILABLE"))
                assertEquals(if (repeated) listOf(deferred) else emptyList(),
                    signals.counts.filter { it.name == deferred.name }, "$attempts")
                assertEquals(1L to null, stored(target).version to form(target, CARD), "$attempts")
                assertEquals(if (repeated) 1 else 0, peers, "$attempts")
                assertEquals(if (repeated) 1L else 0L, vaultEntries(), "$attempts")
                assertEquals(emptyList<String>(), selections(), "$attempts")
                assertEquals(if (repeated) 2 else 1, keys.drawn.size, "$attempts")

                keys.onSeal = null
                later()
                drain()
                assertEquals("COMPLETED" to 0L, instance(order), "$attempts")
                assertEquals(0L, deferrals(order), "$attempts")
                assertEquals(1L to if (repeated) 2L else 1L, vaultEntries() to references(target), "$attempts")
            }
        }
    }

    /**
     * Am geführten stabilen Attribut lässt der Schritt denselben Klartext nach einem Schlüsselwechsel zu und schreibt
     * die Form unter dem aktiven Schlüssel als neue Version; einen anderen Klartext weist der Wächter ohne Wirkung ab.
     *
     * @spec SPEC-356 Nr. 7
     * @spec SPEC-366 Nr. 1 a)
     */
    @Test
    fun `derselbe Klartext eines geführten Attributs erhält die Form des aktiven Schlüssels`() =
        world("pseudonym-gefuehrt") {
            val target = identity(ALIAS to "gleich")
            lead(target, ALIAS)
            val before = form(target, ALIAS)
            rotate()
            val same = order(target, ALIAS, "gleich")
            drain()
            val after = checkNotNull(form(target, ALIAS))
            assertEquals("COMPLETED" to 0L, instance(same))
            assertNotEquals(before, after)
            assertTrue(after.startsWith("D1.mac-2."), after)
            assertEquals(2L, stored(target).version)

            val other = order(target, ALIAS, "anders")
            drain()
            assertEquals("RUNNING" to 1L, instance(other))
            assertEquals(2L to after, stored(target).version to form(target, ALIAS))
            assertTrue("ATTRIBUTE_SOURCE_MANAGED" in rejections(), "${rejections()}")
        }

    /**
     * Endet eine Tresorfunktion mit einem SQL-Fehler, der kein Konflikt ist, beim Suchen wie beim Einfügen, ist der
     * Durchlauf ein gescheiterter Versuch ohne Abweisung, ohne Rückgriff und ohne Teilzustand; danach wirkt der spätere
     * Stand einmal.
     *
     * @spec SPEC-401 Nr. 3 e) · Ausfall der Datenhaltung
     * @spec SPEC-236 Nr. 8
     */
    @Test
    fun `ein SQL-Fehler des Tresors ist ein gescheiterter Versuch`() {
        for (function in listOf("find_entry", "insert_entry")) world("pseudonym-${function.replace('_', '-')}") {
            own()
            val target = identity()
            val order = order(target, CARD, "frei")
            change(order, "x_value" to "neu")
            withoutFunction(function) { drain() }
            assertEquals("RUNNING" to 1L, instance(order), function)
            assertEquals(1L to null, stored(target).version to form(target, CARD), function)
            assertEquals(0L to false, vaultEntries() to sealed(), function)
            assertEquals(emptyList<String>(), selections() + rejections(), function)

            later()
            drain()
            assertEquals("COMPLETED" to 0L, instance(order), function)
            assertEquals(listOf("FOREIGN_CHANGE N"), selections(), function)
            assertEquals(2L to 1L, stored(target).version to references(target), function)
        }
    }

    /**
     * Die erste Prüfung vergleicht den neuen Vorschlag mit dem vorhandenen anderen Token des Partners.
     * Beim Siegeln der vorbereiteten Form schreibt eine zweite Transaktion denselben Klartext am Partner.
     * Die Wiederholung prüft die Verschiedenheit erneut und weist ab.
     *
     * @spec PSEUDO-E2E-024 (d)
     * @spec SPEC-237 Nr. 4
     * @spec SPEC-461 Nr. 3 b)
     */
    @Test
    fun `das fremde Token führt zur erneuten Validierung`() =
        world("prozess-gleich", ProzessPseudonymFixture.setzenMitVergleich(true)) {
            own()
            val initial = "canary-v-1742"
            val partner = app.commands.create(caller, ObjectCreation("partner", PROBE,
                mapOf("kennung" to TypedValue.Text(initial)))).objectId
            val original = stored(PROBE, partner)
            val target = app.commands.create(caller, ObjectCreation("ziel", PROBE, mapOf("kennung" to TypedValue.Text(L)),
                relations = listOf(RelationAddition("partner", partner)))).objectId
            val before = stored(PROBE, target)
            val (oldPartner, unchanged, proposal, competing) = tokens(4)
            assertEquals(PseudonymizedValue(oldPartner), original.properties["kennung"])
            assertEquals(PseudonymizedValue(unchanged), before.properties["kennung"])
            assertNotEquals(oldPartner, proposal)
            assertNotEquals(competing, proposal)
            val order = order(target, "setzen", L.removePrefix("canary-"))
            change(order, "x_value" to K.removePrefix("canary-"))
            val reads = keys.sealReads.get()
            keys.onSeal = { writePartner(partner, K) }
            drain()

            val updated = stored(PROBE, partner)
            assertEquals(2L, updated.version)
            assertEquals(PseudonymizedValue(competing), updated.properties["kennung"])
            assertEquals(tokens(4), keys.drawn.map(::token))
            // Bei bestehender Siegelzeile prüft jede Vorbereitung die aktive Kennung zweimal im Schritt-Thread.
            assertEquals(4, keys.sealReads.get() - reads)
            assertEquals("RUNNING" to 1L, instance(order))
            assertEquals(listOf("VALIDATION_RULE_REJECTED"), rejections())
            assertEquals(emptyList<String>(), selections())
            assertEquals(before, stored(PROBE, target))
            assertEquals(3L, vaultEntries())
            for (form in listOf(oldPartner, unchanged, competing)) {
                val entry = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) {
                    app.pseudonymVault.get(it, tenant, AttributeContext(tenant, PROBE, "kennung"), form.removePrefix("T1."))
                }
                assertEquals(1L, entry?.refCount)
            }
            scan(initial)
        }

    private fun token(bytes: ByteArray) = "T1." + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

    private fun tokens(count: Int): List<String> {
        val stream = Random(242)
        return List(count) { token(stream.nextBytes(32)) }
    }

    /**
     * @spec PSEUDO-E2E-024 (e) Bei fehlendem Siegelschlüssel bleibt der spätere Stand gewählt.
     * @spec SPEC-124
     * @spec SPEC-684
     */
    @Test
    fun `nach Ausfall des Siegelschlüssels wirkt der spätere Stand einmal`() =
        world("prozess-warten", ProzessPseudonymFixture.setzenMitVergleich(false)) {
            own()
            val target = identity()
            val before = stored(target)
            val order = order(target, "setzen", L.removePrefix("canary-"))
            change(order, "x_value" to K.removePrefix("canary-"))
            keys.vaultUnavailable = true
            val reads = keys.sealReads.get()
            deferred(order) {
                assertEquals(deferrals(order), (keys.sealReads.get() - reads).toLong())
                assertEquals(before, stored(target))
                assertEquals(emptyList<String>(), selections() + rejections())
                assertEquals(0L to false, vaultEntries() to sealed())
            }
            keys.vaultUnavailable = false
            drain()
            assertEquals("COMPLETED" to 0L, instance(order))
            assertEquals(0L, deferrals(order))
            assertEquals(listOf("FOREIGN_CHANGE N"), selections())
            assertEquals(before.version + 1, stored(target).version)
            assertEquals(1L to 1L, references(target) to vaultEntries())
            assertEquals(tokens(1).single(), form(target, CARD))
            assertEquals(form(target, CARD), form(identity(CARD to K), CARD))
            scan()
        }

    companion object {
        private lateinit var url: String

        @BeforeAll
        @JvmStatic
        fun install(@TempDir work: Path) {
            url = installDerivedSchema("prozess_pseudonym", ProzessPseudonymFixture.schema(), work)
            ProzessPseudonymFixture.install(url)
        }
    }
}
