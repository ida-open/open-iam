package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.OTHER
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Stabile Werte, Eindeutigkeit und Rechteprüfung beim Schreiben über den Objektport des Kerns. */
class ObjectPseudonymWriteTest {
    private val world = ObjectPseudonymWorld()
    private val checked = mutableListOf<PlannedObjectChange>()
    private val participated = mutableListOf<PlannedObjectChange>()
    private var advantage: (PlannedObjectChange) -> Boolean = { false }

    /**
     * Zwei lesbare Schlüssel, einer aktiv: Der Objektzustand trägt die Form des aktiven, die Datenhaltung je
     * lesbarem Schlüssel eine Gleichheitsform.
     *
     * @spec SPEC-235 Nr. 3
     * @spec SPEC-235 Nr. 7 a)
     * @spec SPEC-236 Nr. 1 · Speicherform und Gleichheitsformen aus demselben Schlüsselbestand
     * @spec SPEC-237 Nr. 3
     */
    @Test
    fun `die Anlage speichert die Form des aktiven Schlüssels und je lesbarem Schlüssel eine Gleichheitsform`() {
        world.rotate(KeyPurpose.MAC, "mac-2")
        val id = world.create("mail" to "ada@example.org")
        val forms = world.forms(id, "mail")
        assertEquals(listOf("mac-1", "mac-2"), forms.map { it.keyId })
        assertTrue(forms.all { it.form.startsWith("D1.${it.keyId}.") })
        assertEquals(forms.single { it.keyId == "mac-2" }.form, world.form(id, "mail"))
    }

    /**
     * Ersetzen bildet Form und Gleichheitsformen neu. Derselbe Wert erneut gesetzt ergibt eine neue Version, nach
     * einem Schlüsselwechsel mit der Form des neuen Schlüssels. Ein nicht genanntes Attribut behält Form und
     * Gleichheitsformen ohne Aufruf der Schlüsselverwaltung, ein entferntes verliert beide.
     *
     * @spec SPEC-235 Nr. 7 a)
     * @spec SPEC-235 Nr. 7 b)
     * @spec SPEC-235 Nr. 7 c)
     * @spec SPEC-440 Nr. 2 d)
     */
    @Test
    fun `ein stabiler Wert wird ersetzt neu gebildet beibehalten oder entfernt`() {
        val id = world.create("mail" to "alt@example.org", "title" to "eins")
        val first = world.form(id, "mail")
        assertEquals(2, world.update(id, "mail" to "neu@example.org"))
        val replaced = world.form(id, "mail")
        assertNotEquals(first, replaced)
        assertEquals(listOf(replaced), world.forms(id, "mail").map { it.form })

        assertEquals(3, world.update(id, "mail" to "neu@example.org"))
        assertEquals(replaced, world.form(id, "mail"))
        world.rotate(KeyPurpose.MAC, "mac-2")
        assertEquals(4, world.update(id, "mail" to "neu@example.org"))
        val rotated = world.form(id, "mail")
        assertTrue(rotated.startsWith("D1.mac-2."))
        assertEquals(listOf(replaced, rotated), world.forms(id, "mail").map { it.form })

        world.calls.clear()
        assertEquals(5, world.update(id, "title" to "zwei"))
        assertEquals(rotated, world.form(id, "mail"))
        assertEquals(listOf(replaced, rotated), world.forms(id, "mail").map { it.form })
        assertEquals(emptyList<String>(), world.calls)

        assertEquals(6, world.update(id, "mail" to null))
        assertFalse("mail" in world.current(id).properties)
        assertEquals(emptyList<Any>(), world.forms(id, "mail"))
        assertEquals(7, world.update(id, "mail" to null))
    }

    /**
     * Zusammengesetzte und zerlegte Zeichen ergeben dieselbe Form. Ein Text in der Gestalt einer gespeicherten Form
     * ist Klartext und bekommt ein eigenes Pseudonym.
     *
     * @spec SPEC-237 Nr. 1
     * @spec SPEC-235 Nr. 3
     */
    @Test
    fun `NFC und NFD ergeben dieselbe Form und ein Text in Gestalt einer Form ist Klartext`() {
        val composed = world.create("nick" to "\u00c5sa", "pin" to "\u00c5sa")
        val decomposed = world.create("nick" to "A\u030asa", "pin" to "A\u030asa")
        for (attribute in listOf("nick", "pin")) {
            assertEquals(world.form(composed, attribute), world.form(decomposed, attribute), attribute)
        }
        val stable = world.create("mail" to "form@example.org", "pin" to "1234")
        val copied = world.create("mail" to world.form(stable, "mail"), "pin" to world.form(stable, "pin"))
        for (attribute in listOf("mail", "pin")) {
            assertNotEquals(world.form(stable, attribute), world.form(copied, attribute), attribute)
        }
    }

    /**
     * Schema, Version, Recht und verwalteter Typ entscheiden vor der Formbildung: Jeder Fehler endet ohne Aufruf der
     * Schlüsselverwaltung und des Tresors, und die Meldung nennt den Pfad des Attributs, nie den Wert.
     *
     * @spec SPEC-235 Nr. 4 · Reihenfolge
     * @spec SPEC-443 Nr. 3
     * @spec SPEC-440 Nr. 5 g)
     */
    @Test
    fun `frühere Fehler enden ohne Schlüsselverwaltung und Tresor und ohne den Wert in der Meldung`() {
        val id = world.create("title" to "bestand")
        val nobody = world.fixture.principal(TENANT, "nobody", ObjectRights())
        val clear = "x".repeat(21)
        fun refused(code: ErrorCode, what: String, call: () -> Any?): String {
            world.calls.clear()
            val before = world.effects()
            val failure = world.failure(what, call)
            assertEquals(code, failure.code, what)
            assertEquals(emptyList<String>(), world.calls, what)
            assertEquals(before, world.effects(), what)
            assertFalse(clear in failure.message.orEmpty(), what)
            return failure.message.orEmpty()
        }
        for (value in listOf("", clear)) {
            val message = refused(ErrorCode.SCHEMA_VALIDATION_FAILED, "Länge ${value.length}") {
                world.create("nick" to value, "pin" to "1234")
            }
            assertTrue("properties.nick" in message, message)
        }
        refused(ErrorCode.OBJECT_VERSION_CONFLICT, "Version") {
            world.component.update(world.admin, world.change(id, "mail" to clear, "pin" to clear, version = 7))
        }
        val denied = world.creation("mail" to clear, "pin" to clear)
        refused(ErrorCode.ACCESS_DENIED, "Recht") { world.component.create(nobody, denied) }
        world.fixture.managedTypes += ObjectPseudonymWorld.ACCOUNT
        refused(ErrorCode.MANAGED_TYPE_WRITE_REJECTED, "verwalteter Typ") {
            world.component.create(world.admin, world.creation("mail" to clear, "pin" to clear))
        }
    }

    /**
     * Ein stabiler Wert ist auch dann vergeben, wenn der andere ihn vor einem Schlüsselwechsel gespeichert hat; ein
     * Token und ein gewöhnlicher Wert gelten über die Spalte. Der Fehler nennt den Attributpfad ohne Wert, bevor die
     * Rechteprüfung läuft, und schreibt nichts. Das eigene Objekt, ein fehlender Wert und ein anderer Mandant zählen
     * nicht. Der Speicher dieses Aufbaus führt für den Typ keinen eindeutigen Index.
     *
     * @spec SPEC-253 Nr. 6
     * @spec SPEC-440 Nr. 5 j)
     */
    @Test
    fun `die Eindeutigkeit prüft Formen und Spalten vor Rechten und Schreiben`() {
        val taken = arrayOf("mail" to "ada@example.org", "phone" to "+49 30 1", "slug" to "ada")
        val owner = world.create(*taken)
        val target = world.create("title" to "ziel")
        bindRights()
        for (rotated in listOf(false, true)) {
            if (rotated) world.rotate(KeyPurpose.MAC, "mac-2")
            for ((attribute, value) in taken) {
                for ((what, call) in listOf(
                    "Anlage" to { world.create(attribute to value) as Any },
                    "Änderung" to { world.update(target, attribute to value) as Any },
                )) {
                    val before = world.effects()
                    val failure = world.failure("$what $attribute", call)
                    assertEquals(ErrorCode.UNIQUENESS_VIOLATED, failure.code, "$what $attribute $rotated")
                    assertEquals("properties.$attribute", failure.message)
                    assertEquals(before, world.effects(), "$what $attribute")
                }
            }
        }
        assertEquals(emptyList<PlannedObjectChange>(), checked)
        assertEquals(2, world.update(owner, *taken))
        world.create("title" to "ohne Werte")
        world.create("title" to "wieder ohne Werte")
        world.create(*taken, context = world.admin(OTHER))
    }

    /**
     * Die Prüfung auf eigene Vorteile bekommt die Gleichheitsformen, die diese Mutation gebildet hat: Trägt die eigene
     * Identität den Klartext mit einer Form unter einem anderen Schlüssel, erkennt der Vergleich ihn und weist die
     * Änderung ohne Wirkung ab, bei einem Token über die Form in `after`. Zu Gunsten einer anderen Person gelingt sie.
     *
     * @spec SEC-530 (b)
     * @spec SPEC-235 Nr. 4 · Formen vor der Prüfung auf eigene Vorteile
     * @spec SPEC-440 Nr. 5 k)
     */
    @Test
    fun `die Prüfung auf eigene Vorteile vergleicht mit den Formen dieser Mutation`() {
        val own = world.create("nick" to "eigene", "pin" to "1111")
        val target = world.create("title" to "ziel")
        val stored = world.forms(own, "nick").map { it.form }.toSet()
        val token = world.form(own, "pin")
        world.rotate(KeyPurpose.MAC, "mac-2")
        advantage = { change ->
            change.afterEqualityForms["nick"].orEmpty().any { it.form in stored } ||
                (change.after?.properties?.get("pin") as? PseudonymizedValue)?.form == token
        }
        bindRights()
        for ((attribute, value) in listOf("nick" to "eigene", "pin" to "1111")) {
            val before = world.current(target)
            val entries = world.entries()
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, world.code { world.update(target, attribute to value) })
            assertEquals(before, world.current(target))
            assertEquals(entries, world.entries())
        }
        world.update(target, "nick" to "andere", "pin" to "2222")
        assertEquals(2, world.current(target).version)
    }

    /**
     * Genannt ist das gesetzte stabile Attribut mit seinen Formen aufsteigend nach `keyId`, der Prüfung und danach dem
     * Teilnehmer. Ein entferntes, ein nicht genanntes, ein mit gleicher Form erneut gesetztes und ein rückführbares
     * Attribut fehlen.
     *
     * @spec SPEC-388 Nr. 1 b) · Inhalt von `afterEqualityForms`
     */
    @Test
    fun `die vorgesehene Änderung nennt allein die Formen gesetzter stabiler Werte nach keyId`() {
        val id = world.create("mail" to "alt@example.org", "nick" to "alt", "title" to "eins")
        world.rotate(KeyPurpose.MAC, "a-mac")
        bindRights()
        world.update(id, "mail" to "neu@example.org", "phone" to "+49 30 2")
        val set = checked.removeLast().afterEqualityForms
        assertEquals(setOf("mail"), set.keys)
        assertEquals(listOf("a-mac", "mac-1"), set.getValue("mail").map { it.keyId })
        assertEquals(world.forms(id, "mail"), set.getValue("mail"))
        world.update(id, "mail" to null, "title" to "zwei")
        world.update(id, "title" to "drei")
        world.update(id, "nick" to "alt")
        assertEquals(setOf("nick"), checked.removeLast().afterEqualityForms.keys)
        world.update(id, "nick" to "alt")
        assertEquals(List(3) { emptySet<String>() }, checked.map { it.afterEqualityForms.keys })
        assertEquals(listOf(setOf("mail"), emptySet(), emptySet(), setOf("nick"), emptySet()),
            participated.map { it.afterEqualityForms.keys })
    }

    /**
     * Die Wiederholung liefert das erste Ergebnis, auch nach einem Schlüsselwechsel, ohne Formbildung, Verweis und
     * Version. Für `mail` und `pin` wird jeweils der Schlüsselzustand abgefragt und der MAC berechnet.
     * Ein anderer Klartext unter derselben `commandId` ist `COMMAND_ID_CONFLICT`.
     *
     * @spec SPEC-443 Nr. 3
     * @spec SPEC-443 Nr. 4
     */
    @Test
    fun `die Wiederholung bildet nichts erneut und erkennt einen anderen Klartext`() {
        val creation = world.creation("mail" to "ada@example.org", "pin" to "1234")
        val result = world.component.create(world.admin, creation)
        for (purpose in listOf(null, KeyPurpose.MAC, KeyPurpose.VAULT)) {
            if (purpose != null) world.rotate(purpose, "$purpose-2")
            val before = world.effects()
            world.calls.clear()
            assertEquals(result, world.component.create(world.admin, creation))
            assertEquals(before, world.effects())
            assertEquals(listOf("keyState", "mac", "keyState", "mac"), world.calls)
        }
        for (attribute in listOf("mail", "pin")) {
            val other = creation.copy(properties = creation.properties + (attribute to text("anders")))
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, world.code { world.component.create(world.admin, other) })
        }
        assertEquals(1, world.pseudonyms.entries(TENANT).single().refCount)
    }

    /**
     * Audit, Ereignis und Fehlermeldung tragen weder Klartext noch Form, bei gelungener, abgelehnter und gescheiterter
     * Mutation; der Tresor trägt den Klartext allein als Chiffrat. Grenze: Das Log belegt der Durchstich.
     *
     * @spec SPEC-235 Nr. 5
     * @spec SEC-23 (a)
     * @spec SEC-23 (d)
     */
    @Test
    fun `Klartext und Formen stehen weder in Audit Ereignis noch Fehlermeldung`() {
        val clear = listOf("klartext-mail", "klartext-pin", "klartext-slug")
        val values = arrayOf("mail" to clear[0], "pin" to clear[1], "slug" to clear[2])
        val id = world.create(*values)
        world.update(id, "mail" to clear[0], "pin" to clear[1])
        advantage = { true }
        bindRights()
        val messages = mutableListOf<String>()
        messages += world.failure { world.create("mail" to clear[0], "pin" to clear[1]) }.toString()
        messages += world.failure { world.update(id, "nick" to clear[0], "pin" to clear[1]) }.toString()
        world.pseudonyms.keys.faults.fail(TENANT, "seal") { IllegalStateException(clear[1]) }
        messages += world.failure { world.create("pin" to "${clear[1]}-neu") }.toString()
        val forms = world.forms(id, "mail").map { it.form } + world.form(id, "pin")
        val state = world.fixture.state
        val written = messages + state.audit.map { it.toString() } + state.outbox.map { it.body }
        assertTrue(state.audit.any { it.outcome == "REJECTED" }, state.audit.map { it.outcome }.toString())
        for (secret in clear + forms) {
            assertFalse(written.any { secret in it }, "$secret in $written")
        }
        for (entry in world.pseudonyms.entries(TENANT)) {
            assertFalse(entry.sealed.toString(Charsets.ISO_8859_1).contains(clear[1]))
            assertEquals(clear[1], world.opened(entry))
        }
    }

    /** Rechteprüfung über ein Modell, das jedes Attribut des Typs zählt; [advantage] entscheidet über die Abweisung. */
    private fun bindRights() {
        val guard = object : RightsChangeGuard {
            override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = object : RightsChangeHandle {}

            override fun check(
                tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
            ): RightsCheck {
                val planned = change.planned.objects.single()
                checked += planned
                return if (advantage(planned)) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
                else RightsCheck.Allow(setOf(0), emptyList())
            }
        }
        val counted = setOf(CalculatedAttributeRef(ObjectPseudonymWorld.ACCOUNT, "nick"))
        val rights = ObjectMutationRights(
            RuleStands(world.fixture, ProcessDeclarations(emptyList())),
            { _, _ -> ObjectMutationModel(ModelStand("policy", "1", 1), counted, emptySet()) },
            { _, _ -> RecalculationRights(null, emptyMap()) }, guard,
        )
        world.component = world.fixture.bindComponent(listOf(observer), rights = rights)
    }

    private val observer = object : MutationParticipant {
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

        override fun applied(
            tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String,
        ) {
            participated += change.objects
        }
    }

    private fun MutableList<PlannedObjectChange>.removeLast(): PlannedObjectChange = removeAt(lastIndex)
}
