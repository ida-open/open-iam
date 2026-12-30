package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExemptAt
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.tx
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.identity
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.THIRD
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.assignment
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/**
 * Prüfung einer Neuberechnung mit unbekannten Urhebern gegen jede Identität des Mandanten (SPEC-386 Nr. 3, SPEC-388
 * Nr. 1 a) und b)). Das Dokument wechselt `name` von `offen` auf `frei`. Die Regel [allowFree] erlaubt dann das Lesen
 * der Identität, die das Dokument über `document_owner` hält; ohne weitere Angabe ist das [OTHER_IDENTITY], die der
 * Dritte [THIRD] trägt. [IDENTITY] mit dem Handelnden [OWN] ist unbeteiligt.
 */
class UnknownCausesGuardTest {
    private val free = op("eq", attr("resource", "name"), text("frei"))
    private val ownerPath = listOf(step("document_owner"))
    private val allowFree = rule("allow_free", "object.read") +
        mapOf("permission" to PERMISSION, "path" to ownerPath, "condition" to free)
    private val allowOpen = rule("allow_open", "object.read") + mapOf("permission" to PERMISSION, "condition" to free)

    private val rejected = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val nobody = RightsCheck.Allow(emptySet(), guardModel)

    private fun world(
        vararg rules: Map<String, Any> = arrayOf(allowFree), holder: UUID? = OTHER_IDENTITY, dormant: Boolean = false,
    ) = GuardWorld(rules.toList(), DecisionFixture.state().apply {
        if (holder != null) link("document_owner", DOCUMENT, holder, dormant)
    })

    private fun writing(from: String, to: String, unknown: Boolean = true) = change(
        listOf(updated(document("name" to TypedValue.Text(from)), document("name" to TypedValue.Text(to)))),
        context = RightsCheckContext.RECALCULATION_WRITE, unknown = unknown,
    )

    private val freeing = writing("offen", "frei")
    private val knownFreeing = writing("offen", "frei", unknown = false)

    /**
     * Eine unbeteiligte Identität gewinnt über den Weg eine Erlaubnis; derselbe Weg ohne Gewinn besteht ohne Position.
     *
     * @spec SPEC-386 Nr. 3 unbekannte Urheber, Weg vom geänderten Objekt
     * @spec SPEC-388 Nr. 1 b) (1)
     * @spec LH-FA-50 l) und m)
     */
    @Test
    fun `Gewinn irgendeiner Identitaet ueber einen Weg weist ab, ein Wert ohne Gewinn besteht`() {
        assertEquals(rejected, world().check(freeing))
        assertEquals(nobody, world().check(writing("offen", "anders")))
        assertEquals(nobody, world(holder = null).check(freeing))
    }

    /**
     * Eine Regel ohne `path` weist ab, sobald eine Identität die Berechtigung hält und die Teile über `subject.*` für
     * sie nicht sicher falsch sind; hält sie niemand oder ist `subject.*` für jede falsch, besteht der Wert.
     *
     * @spec SPEC-386 Nr. 3 Regel ohne Weg mit resource
     */
    @Test
    fun `Regel ohne Weg zaehlt fuer jede Identitaet, deren uebrige Teile nicht sicher falsch sind`() {
        assertEquals(rejected, world(allowOpen, holder = null).check(freeing))
        val without = world(allowOpen, holder = null).apply { assignments.clear() }
        assertEquals(nobody, without.check(freeing))
        val named = allowOpen + ("condition" to op("and", free, op("eq", attr("subject", "clearance"), text("niemand"))))
        assertEquals(nobody, world(named, holder = null).check(freeing))
    }

    /**
     * Die Suche liest jede Seite der Identitäten: Allein eine der letzten hält die Berechtigung.
     *
     * @spec SPEC-386 Nr. 3 jede Identität des Mandanten
     */
    @Test
    fun `eine Identitaet hinter der ersten Seite zaehlt`() {
        val world = world(allowOpen, holder = null)
        world.assignments.clear()
        val last = UUID.fromString("ffffffff-0000-4000-8000-000000000001")
        repeat(FILLING) { world.state.put("identity", UUID(it + 1L, 1L)) }
        world.state.put("identity", last)
        assertEquals(nobody, world.check(freeing))
        world.assignments[last] = listOf(assignment(PERMISSION))
        assertEquals(rejected, world.check(freeing))
    }

    /**
     * Liest die Regel den Wert als `target.*` und hat `target` keinen `path`, zählt jede Identität, auch wenn die
     * Regel selbst einen `path` hat; mit `path` in `target` zählt allein die Identität an dessen Ende.
     *
     * @spec SPEC-386 Nr. 3 Regel ohne Weg mit target
     */
    @Test
    fun `Zielbedingung ohne Weg zaehlt trotz Weg der Regel`() {
        val condition = op("eq", attr("target", "name"), text("frei"))
        fun linking(target: Map<String, Any>) = rule("allow_link", "relation.create") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath, "relationTypes" to listOf("document_parent"),
            "target" to mapOf("typeId" to "document", "condition" to condition) + target,
        )
        val held = UUID.fromString("00000000-0000-4000-8000-000000000401")
        fun world(rule: Map<String, Any>) = GuardWorld(listOf(rule), DecisionFixture.state().put("document", held)
            .link("document_owner", held, OTHER_IDENTITY))
        assertEquals(rejected, world(linking(emptyMap())).check(freeing))
        assertEquals(nobody, world(linking(mapOf("path" to ownerPath))).check(freeing))
        assertEquals(rejected, world(linking(mapOf("path" to ownerPath)))
            .apply { state.link("document_owner", DOCUMENT, IDENTITY) }.check(freeing))
    }

    /**
     * Die letzte Beziehung des Wegs besteht allein als vorgemerkter Zugriff oder offene Anfrage, wie
     * `PlannedRelationSource` sie nennt, oder sie ruht.
     *
     * @spec SPEC-386 Nr. 3 und Nr. 4 c)
     * @spec SPEC-388 Nr. 1 e) (2) Prüfzeitpunkt und fehlende Rechtewirkung der Vormerkung
     */
    @Test
    fun `vorgemerkte und ruhende Beziehungen fuehren zur Identitaet`() {
        val pending = world(holder = null)
        pending.access[OTHER_IDENTITY] = listOf(RelationRef("document_owner", DOCUMENT, OTHER_IDENTITY))
        pending.accessUntil = freeing.at.plusSeconds(1)
        assertEquals(rejected, pending.check(freeing))
        assertEquals(nobody, pending.check(freeing.copy(at = freeing.at.plusSeconds(1))))

        pending.state.put("document", DOCUMENT, "name" to TypedValue.Text("frei"))
        val request = DecisionFixture.request(subject = DecisionFixture.subject(OTHER_IDENTITY))
        assertEquals(Outcome.DENY, pending.policy.decide(pending.state.view(), request).outcome)
        pending.state.link("document_owner", DOCUMENT, OTHER_IDENTITY)
        assertEquals(Outcome.ALLOW, pending.policy.decide(pending.state.view(), request).outcome)
        assertEquals(rejected, world(dormant = true).check(freeing))
    }

    /**
     * Das geänderte Objekt ist selbst die Identität, deren `subject.*` die Regel liest.
     *
     * @spec SPEC-386 Nr. 3 geändertes Objekt als Identität
     */
    @Test
    fun `die geaenderte Identitaet selbst zaehlt`() {
        val cleared = rule("allow_cleared", "object.read") + mapOf(
            "permission" to PERMISSION, "condition" to op("eq", attr("subject", "clearance"), text("hoch")),
        )
        fun raising(to: String) = change(
            listOf(updated(identity("clearance" to TypedValue.Text("keine")),
                identity("clearance" to TypedValue.Text(to)))),
            context = RightsCheckContext.RECALCULATION_WRITE, unknown = true,
        )
        assertEquals(rejected, world(cleared).check(raising("hoch")))
        assertEquals(nobody, world(cleared).check(raising("niedrig")))
    }

    /**
     * Ein entfallendes Verbot ist ein Vorteil wie eine hinzukommende Erlaubnis.
     *
     * @spec SPEC-386 Nr. 3 und Nr. 4
     */
    @Test
    fun `ein entfallendes Verbot weist ab`() {
        val denied = rule("deny_locked", "object.read", effect = "PROHIBITION") + mapOf(
            "permission" to PERMISSION, "path" to ownerPath,
            "condition" to op("eq", attr("resource", "name"), text("gesperrt")),
        )
        assertEquals(rejected, world(denied).check(writing("gesperrt", "offen")))
        assertEquals(nobody, world(denied).check(writing("offen", "gesperrt")))
    }

    /**
     * Neben einem bekannten, unbeteiligten Handelnden bleibt `P` jede Identität; ohne `unknown` zählt allein er.
     *
     * @spec SPEC-386 Nr. 3 bekannte neben unbekannten Urhebern
     */
    @Test
    fun `ein bekannter Handelnder verengt die Pruefung nicht`() {
        assertEquals(rejected, world().check(freeing, OWN))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world().check(knownFreeing, OWN))
    }

    /**
     * Keine Angabe eines bekannten Eintrags nimmt seine Identität aus, solange Urheber unbekannt sind.
     *
     * @spec SPEC-386 Nr. 3 kein onlyBy, checked oder exemptAt
     */
    @Test
    fun `onlyBy, checked und exemptAt nehmen bei unbekannten Urhebern niemanden aus`() {
        val exempt = ExemptAt(OTHER_IDENTITY, DOCUMENT, "document_owner", OTHER_IDENTITY)
        val entries = listOf(
            THIRD.copy(onlyBy = OnlyBy.Activation("paket")), THIRD.copy(checked = true), THIRD.copy(exemptAt = exempt),
        )
        for (entry in entries) {
            val world = world().apply { identities[entry] = setOf(OTHER_IDENTITY) }
            assertEquals(rejected, world.check(freeing, entry), entry.toString())
        }
    }

    /**
     * Genau an der Grenze besteht die Prüfung; eine gelesene Identität mehr zählt eins und überschreitet sie.
     *
     * @spec SPEC-386 Nr. 3 und Nr. 5 Aufwand der Suche
     * @spec SPEC-392 POLICY_CHANGE_CHECK_EFFORT
     */
    @Test
    fun `jede gelesene Identitaet zaehlt wie eine gepruefte Beziehung`() {
        val world = world()
        val unchanged = writing("offen", "anders")
        val need = world.need(unchanged, OWN)
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world.check(unchanged, OWN, limit = need))
        world.state.put("identity", UUID(0, 0x501))
        val exceeded = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel)
        assertEquals(exceeded, world.check(unchanged, OWN, limit = need))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), world.check(unchanged, OWN, limit = need + 1))
    }

    /**
     * Allein im anderen Mandanten führt der Weg von derselben Objektkennung zu einer Identität.
     *
     * @spec SPEC-386 Nr. 3 Identitäten des eigenen Mandanten
     * @spec LH-QA-07 Suche im eigenen Mandanten
     */
    @Test
    fun `die Suche bleibt im Mandanten der Pruefung`() {
        val world = world(holder = null)
        world.others[OTHER_TENANT] = DecisionFixture.state().put("identity", OTHER_IDENTITY)
            .link("document_owner", DOCUMENT, OTHER_IDENTITY)
        assertEquals(nobody, world.check(freeing))
    }

    /**
     * Ohne aktives Modell ist nichts rechterelevant; ein Lesefehler ist `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-388 Nr. 1 a)
     * @spec SPEC-386 Nr. 5
     */
    @Test
    fun `ohne Modell besteht die Pruefung, ein Lesefehler ist POLICY_UNAVAILABLE`() {
        assertEquals(RightsCheck.Allow(emptySet(), emptyList()), GuardWorld(null).check(freeing, OWN))
        val failing = world().apply { failure = { BlfException(ErrorCode.OWN_ADVANTAGE_REJECTED) } }
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList()), failing.check(freeing))
    }

    /**
     * Positionen nennt `Allow` allein für bekannte Einträge mit Identität, nicht für die gesuchten Identitäten.
     *
     * @spec SPEC-388 Nr. 1 a) unknown hat keine Position
     */
    @Test
    fun `gesuchte Identitaeten tragen keine Position bei`() {
        val without = ActorRecord(ISSUER, "ohne")
        assertEquals(RightsCheck.Allow(setOf(1), guardModel), world().check(writing("offen", "anders"), without, THIRD))
        assertEquals(nobody, world().check(writing("offen", "anders"), without))
    }

    /**
     * Ohne Handelnde und ohne `unknown` ist `P` leer.
     *
     * @spec SPEC-386 Nr. 3 leere actors ohne unknown
     */
    @Test
    fun `leere Handelnde ohne Angabe bestehen`() {
        assertEquals(RightsCheck.Allow(emptySet(), emptyList()), world().check(knownFreeing))
    }

    /**
     * `unknown` in jedem anderen Kontext ist `IllegalArgumentException` ohne Kennungen und ohne Zugriff nach `open`,
     * mit und ohne aktives Modell; `PROCESSING` nimmt die Angabe an.
     *
     * @spec SPEC-388 Nr. 1 b) (3)
     */
    @Test
    fun `unbekannte Urheber gelten allein beim Rueckschreiben und in der Verarbeitung`() {
        val contexts = listOf(
            RightsCheckContext.COMMAND, RightsCheckContext.PROCESS_REQUEST_DECISION,
            RightsCheckContext.CONFIRM_UNDETERMINED,
        )
        for (world in listOf(world(), GuardWorld(null))) {
            for (context in contexts) rejectsForm(world, freeing.copy(context = context))
            assertEquals(RightsCheck.Allow(emptySet(), emptyList()), world.check(freeing.copy(context = RightsCheckContext.PROCESSING)))
        }
    }

    private fun rejectsForm(world: GuardWorld, change: RightsChange) {
        val guard = world.guard()
        val tx = tx()
        val handle = guard.open(tx, TENANT)
        val opened = world.reads
        val failure = assertThrows<IllegalArgumentException> { guard.check(tx, handle, change, listOf(OWN)) }
        for (id in listOf(TENANT.value, DOCUMENT.toString(), IDENTITY.toString(), OWN.principalId)) {
            assertFalse(failure.message.orEmpty().contains(id), "${change.context} $id")
        }
        assertEquals(opened, world.reads, change.context.name)
    }

    private companion object {
        /** Mit den beiden Identitäten des Aufbaus mehr als eine Seite der Suche. */
        const val FILLING = 70
    }
}
