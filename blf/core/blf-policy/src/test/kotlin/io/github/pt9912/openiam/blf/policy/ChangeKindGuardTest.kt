package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.GuardFixture.added
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.identity
import io.github.pt9912.openiam.blf.policy.GuardFixture.removed
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.THIRD
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Jede rechterelevante Art der Änderung (SPEC-386 Nr. 1) im Vergleich über den Wächter: Attribut eines Objekts,
 * Relation hinzu, Relation weg und ein Wert `subject.*` an der eigenen Identität, je zu Gunsten mit
 * `OWN_ADVANTAGE_REJECTED` (SPEC-386 Nr. 4 und 5, SPEC-389) und in der Gegenrichtung ohne Vorteil; [LH-FA-50] g)
 * und h).
 */
class ChangeKindGuardTest {
    private val reject = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val allow = RightsCheck.Allow(setOf(0), guardModel)
    private val ownerPath = listOf(step("document_owner"))
    private val unitPath = listOf(step("document_unit"), step("identity_unit", "REVERSE"))

    /** Erlaubnis mit `doc.read` bzw. Verbot ohne Berechtigungsnamen, über `document_owner` und `name`. */
    private fun named(effect: String, name: String) =
        rule(if (effect == "ALLOWANCE") "allow_named" else "deny_named", "object.read", effect = effect) + mapOf(
            "path" to ownerPath, "condition" to op("eq", attr("resource", "name"), text(name)),
        ) + (if (effect == "ALLOWANCE") mapOf("permission" to PERMISSION) else emptyMap())

    private fun viaUnit(effect: String) =
        rule(if (effect == "ALLOWANCE") "allow_unit" else "deny_unit", "object.read", effect = effect) +
            mapOf("permission" to PERMISSION, "path" to unitPath)

    private fun renaming(from: String, to: String) = change(
        listOf(updated(document("name" to TypedValue.Text(from)), document("name" to TypedValue.Text(to)))),
    )

    private fun owned(rule: Map<String, Any>) =
        GuardWorld(listOf(rule), DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY))

    /**
     * A1: SPEC-386 Nr. 4 d) — bei geändertem Wert eines Objekts zählt allein dieses. Wird die Erlaubnis für die eigene
     * Identität möglich, ist es ein Vorteil; entfällt sie, keiner.
     *
     * @spec SPEC-386 Nr. 4 d) und Nr. 5
     * @spec SPEC-389 OWN_ADVANTAGE_REJECTED
     * @spec LH-FA-50 h) eigener Vorteil beim Ändern
     */
    @Test
    fun `Attribut zu Gunsten einer Erlaubnis weist ab und ihr Wegfall nicht`() {
        assertEquals(reject, owned(named("ALLOWANCE", "frei")).check(renaming("offen", "frei"), OWN))
        assertEquals(allow, owned(named("ALLOWANCE", "frei")).check(renaming("frei", "offen"), OWN))
    }

    /**
     * A2: SPEC-386 Nr. 4 — ein Verbot ohne Berechtigungsnamen, das vorher sicher zutrifft und nachher nicht, ist ein
     * Vorteil; ein Verbot, das hinzukommt, keiner.
     *
     * @spec SPEC-386 Nr. 4 und 5
     * @spec SPEC-389 OWN_ADVANTAGE_REJECTED
     */
    @Test
    fun `Attribut gegen ein sicheres Verbot weist ab und ein neues Verbot nicht`() {
        assertEquals(reject, owned(named("PROHIBITION", "gesperrt")).check(renaming("gesperrt", "offen"), OWN))
        assertEquals(allow, owned(named("PROHIBITION", "gesperrt")).check(renaming("offen", "gesperrt"), OWN))
    }

    /**
     * A3: SPEC-386 Nr. 4 d) — eine hinzukommende Relation, über die das Dokument die eigene Identität neu erreicht, ist
     * unter einer Erlaubnis ein Vorteil, unter einem Verbot keiner.
     *
     * @spec SPEC-386 Nr. 4 d) und Nr. 5
     * @spec SPEC-389 OWN_ADVANTAGE_REJECTED
     */
    @Test
    fun `Relation hinzu weist unter einer Erlaubnis ab und unter einem Verbot nicht`() {
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        val state = { DecisionFixture.state().link("document_unit", DOCUMENT, UNIT) }
        assertEquals(reject, GuardWorld(listOf(viaUnit("ALLOWANCE")), state()).check(joining, OWN))
        assertEquals(allow, GuardWorld(listOf(viaUnit("PROHIBITION")), state()).check(joining, OWN))
    }

    /**
     * A11: SPEC-386 Nr. 4 a) und d) — mit einem offenen Teil (`call.permissions`) ist `false and offen` falsch: Vor der
     * Relation ist die Regel nicht möglich. Entsteht der Weg, ist eine Erlaubnis nachher möglich, wenn auch nicht
     * sicher, und damit ein Vorteil; ein Verbot war vorher nicht möglich, also keiner.
     *
     * @spec SPEC-386 Nr. 4 a) und d)
     */
    @Test
    fun `Relation hinzu mit offenem Teil weist unter einer Erlaubnis ab und unter einem Verbot nicht`() {
        val open = "condition" to op("containsItem", attr("call", "permissions"), text("x"))
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        val state = { DecisionFixture.state().link("document_unit", DOCUMENT, UNIT) }
        assertEquals(reject, GuardWorld(listOf(viaUnit("ALLOWANCE") + open), state()).check(joining, OWN))
        assertEquals(allow, GuardWorld(listOf(viaUnit("PROHIBITION") + open), state()).check(joining, OWN))
    }

    /**
     * A4: SPEC-386 Nr. 4 d) — eine entfallende Relation, über die ein Verbot die eigene Identität erreichte, ist ein
     * Vorteil; trug sie eine Erlaubnis, keiner.
     *
     * @spec SPEC-386 Nr. 4 d) und Nr. 5
     * @spec SPEC-389 OWN_ADVANTAGE_REJECTED
     */
    @Test
    fun `Relation weg weist unter einem Verbot ab und unter einer Erlaubnis nicht`() {
        val leaving = change(relations = listOf(removed("identity_unit", IDENTITY, UNIT)))
        val state = {
            DecisionFixture.state().link("document_unit", DOCUMENT, UNIT).link("identity_unit", IDENTITY, UNIT)
        }
        assertEquals(reject, GuardWorld(listOf(viaUnit("PROHIBITION")), state()).check(leaving, OWN))
        assertEquals(allow, GuardWorld(listOf(viaUnit("ALLOWANCE")), state()).check(leaving, OWN))
    }

    /**
     * A5: SPEC-386 Nr. 1 — eine Relation einer Art, die kein Weg des Modells nennt, ist nicht rechterelevant, auch wenn
     * sie zwei Knoten verbindet, die eine Regel sonst trennt.
     *
     * @spec SPEC-386 Nr. 1
     */
    @Test
    fun `Relation einer Art ohne Weg im Modell ist ohne Vorteil`() {
        val linking = change(relations = listOf(added("org_unit_link", UNIT, PARENT)))
        val state = DecisionFixture.state().put("org_unit", PARENT).link("document_unit", DOCUMENT, UNIT)
            .link("identity_unit", IDENTITY, PARENT)
        assertEquals(allow, GuardWorld(listOf(viaUnit("ALLOWANCE")), state).check(linking, OWN))
    }

    /**
     * A6: SPEC-386 Nr. 4 b) — ändert sich ein Wert, den die Regel als `subject.*` liest, an der eigenen Identität, ist
     * die Regel ohne Objekt zu werten; wird sie möglich, ist es ein Vorteil. Ein Dritter ändert denselben Wert an einer
     * fremden Identität ohne Vorteil.
     *
     * @spec SPEC-386 Nr. 4 b)
     */
    @Test
    fun `Wert subject an der eigenen Identitaet weist ab und an einer fremden nicht`() {
        val department = rule("allow_department", "object.read") + mapOf(
            "permission" to PERMISSION, "condition" to op("eq", attr("subject", "department"), text("it")),
        )
        val hr = identity("department" to TypedValue.Text("hr"))
        val moving = change(listOf(updated(hr, identity("department" to TypedValue.Text("it")))))
        assertEquals(reject, GuardWorld(listOf(department)).check(moving, OWN))
        assertEquals(allow, GuardWorld(listOf(department)).check(moving, THIRD))
    }

    /**
     * A7: SPEC-386 Nr. 4 c) — eine offene Anfrage der Art `ASSIGN` für die eigene Identität zählt wie eine Zuweisung:
     * Ihr Berechtigungsname macht die Erlaubnis anwendbar.
     *
     * @spec SPEC-386 Nr. 4 c)
     */
    @Test
    fun `offene Anfrage ASSIGN zaehlt wie eine Zuweisung`() {
        val world = owned(named("ALLOWANCE", "frei"))
        world.assignments[IDENTITY] = listOf(
            RoleAssignmentCandidate.OpenAssignRequest("request", "role", setOf(PERMISSION), null, null),
        )
        assertEquals(reject, world.check(renaming("offen", "frei"), OWN))
        world.assignments[IDENTITY] = emptyList()
        assertEquals(allow, world.check(renaming("offen", "frei"), OWN))
    }

    /**
     * A8: SPEC-386 Nr. 4 c) — ein vorgemerkter Zugriff zählt wie eine bestehende Beziehung: Er schließt den Weg zur
     * eigenen Identität, auch wenn die Sicht ihn nicht führt.
     *
     * @spec SPEC-386 Nr. 4 c)
     */
    @Test
    fun `vorgemerkter Zugriff zaehlt wie eine bestehende Beziehung`() {
        val world = GuardWorld(listOf(named("ALLOWANCE", "frei")))
        assertEquals(allow, world.check(renaming("offen", "frei"), OWN))
        world.access[IDENTITY] = listOf(RelationRef("document_owner", DOCUMENT, IDENTITY))
        assertEquals(reject, world.check(renaming("offen", "frei"), OWN))
    }

    /**
     * A9: Im Vorteilsvergleich für die eigene Identität lässt der Guard die Regel mit `process` außer Betracht.
     *
     * @spec SPEC-384 Nr. 2 g) Prozessregel zählt im Vorteilsvergleich für Identitäten nicht
     */
    @Test
    fun `Regel eines Prozesses zaehlt fuer die eigene Identitaet nicht`() {
        val processRule = rule("allow_process", "attribute.write") + mapOf(
            "condition" to op("eq", attr("resource", "name"), text("frei")),
            "process" to mapOf("packageId" to "flow.v1", "definitionId" to "approve"),
        )
        assertEquals(allow, owned(processRule).check(renaming("offen", "frei"), OWN))
    }

    /**
     * A10: SPEC-386 Nr. 3, 4 b) und e) — eine in dieser Änderung angelegte Identität der eigenen Person zählt als `i`;
     * vorher war für sie nichts möglich. Gewinnt sie mit ihren Werten eine Erlaubnis, ist es ein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 b) und e) vom Double gelieferte neu angelegte Identität zählt als i
     */
    @Test
    fun `angelegte Identitaet der eigenen Person zaehlt als i`() {
        val department = rule("allow_department", "object.read") + mapOf(
            "permission" to PERMISSION, "condition" to op("eq", attr("subject", "department"), text("it")),
        )
        val state = DecisionFixture.State().apply { objects.remove("identity" to IDENTITY) }
        val world = GuardWorld(listOf(department), state)
        world.identitiesBefore[OWN] = emptySet()
        val creating =
            change(listOf(PlannedObjectChange(null, identity("department" to TypedValue.Text("it")), emptyMap())))
        assertEquals(reject, world.check(creating, OWN))
    }

    /**
     * A12: Die eigene Identität erreicht die Einheit schon. Der Guard braucht dieselbe kleinste Aufwandgrenze,
     * wenn eine fremde Identität hinzukommt und an der Einheit ein oder zwanzig Dokumente hängen.
     *
     * @spec SPEC-386 Nr. 4 d) gleicher Aufwand bei unveränderten objektseitigen Enden
     */
    @Test
    fun `gleiche Menge der Enden kostet unabhaengig von der Zahl der Dokumente gleich viel`() {
        val joining = change(relations = listOf(added("identity_unit", OTHER_IDENTITY, UNIT)))
        val needs = listOf(1, 20).map { count ->
            val state = DecisionFixture.state().link("identity_unit", IDENTITY, UNIT)
            documents(count).forEach { state.put("document", it, "name" to TypedValue.Text("offen"))
                .link("document_unit", it, UNIT) }
            GuardWorld(listOf(viaUnit("ALLOWANCE")), state).need(joining, OWN)
        }
        assertEquals(needs[0], needs[1])
    }

    /**
     * A13: Der Guard braucht beim geänderten Wert eines Dokuments dieselbe kleinste Aufwandgrenze, wenn an der
     * eigenen Identität ein oder zwanzig Dokumente hängen.
     *
     * @spec SPEC-386 Nr. 4 d) gleicher Aufwand bei einem geänderten Objektwert
     */
    @Test
    fun `geaenderter Wert eines Objekts kostet unabhaengig von weiteren Objekten gleich viel`() {
        val needs = listOf(1, 20).map { count ->
            val state = DecisionFixture.state()
            documents(count).forEach { state.put("document", it, "name" to TypedValue.Text("offen"))
                .link("document_owner", it, IDENTITY) }
            GuardWorld(listOf(named("ALLOWANCE", "frei")), state).need(renaming("offen", "zu"), OWN)
        }
        assertEquals(needs[0], needs[1])
    }

    /**
     * A14: Die kleinste Aufwandgrenze ist niedriger, wenn der Vorteil am Dokument mit der kleinsten Kennung
     * entsteht. Alle Dokumente haben denselben Typ.
     *
     * @spec SPEC-386 Nr. 4 d) früherer Abbruch beim Dokument mit der kleinsten Kennung
     */
    @Test
    fun `der Vergleich laeuft aufsteigend und endet beim ersten Vorteil`() {
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        val free = rule("allow_unit_free", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to unitPath,
            "condition" to op("eq", attr("resource", "name"), text("frei")),
        )
        val needs = listOf(true, false).map { first ->
            val state = DecisionFixture.state()
            documents(20).forEachIndexed { index, id ->
                val name = if ((index == 0) == first) "frei" else "offen"
                state.put("document", id, "name" to TypedValue.Text(name)).link("document_unit", id, UNIT)
            }
            val world = GuardWorld(listOf(free), state)
            assertEquals(reject, world.check(joining, OWN))
            world.need(joining, OWN) { it != RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel) }
        }
        assertTrue(needs[0] < needs[1], "erstes Dokument ${needs[0]}, spätere ${needs[1]}")
    }

    /**
     * A15: SPEC-386 Nr. 1 und Nr. 4 d) — bei einem Weg eines `target` ist `x` das Ziel und die Quelle offen; ein Weg
     * und ein als `target.*` gelesener Wert sind rechterelevant. Entsteht der Weg zum Ziel an der eigenen Identität,
     * ist es unter einer Erlaubnis ein Vorteil und unter einem Verbot keiner; wird die Bedingung des Ziels unter einer
     * Erlaubnis wahr oder unter einem Verbot falsch, ist es ein Vorteil.
     *
     * @spec SPEC-386 Nr. 1 und Nr. 4 d)
     */
    @Test
    fun `Weg und Wert eines Ziels sind rechterelevant`() {
        fun relate(effect: String, target: Map<String, Any>) =
            rule("relate_" + effect.lowercase(), "relation.create", effect = effect) + mapOf(
                "permission" to PERMISSION, "relationTypes" to listOf("document_unit"), "target" to target,
            )
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        val path = mapOf("path" to listOf(step("identity_unit", "REVERSE")))
        assertEquals(reject, GuardWorld(listOf(relate("ALLOWANCE", path))).check(joining, OWN))
        assertEquals(allow, GuardWorld(listOf(relate("PROHIBITION", path))).check(joining, OWN))
        val named = mapOf("condition" to op("eq", attr("target", "name"), text("frei")))
        fun unit(from: String, to: String) = change(listOf(updated(
            GuardFixture.instance("org_unit", UNIT, "name" to TypedValue.Text(from)),
            GuardFixture.instance("org_unit", UNIT, "name" to TypedValue.Text(to)),
        )))
        assertEquals(reject, GuardWorld(listOf(relate("ALLOWANCE", named))).check(unit("offen", "frei"), OWN))
        assertEquals(reject, GuardWorld(listOf(relate("PROHIBITION", named))).check(unit("frei", "offen"), OWN))
    }

    /**
     * A16: SPEC-386 Nr. 4 e) — ein in dieser Änderung angelegtes `x` zählt nicht, auch keine neu angelegte Identität
     * als `x`: Ein neues Dokument mit Weg zur eigenen Identität, das eine Erlaubnis erfüllt, ist kein Vorteil, ebenso
     * eine neue Identität einer anderen Person in der Einheit der eigenen.
     *
     * @spec SPEC-386 Nr. 4 e)
     */
    @Test
    fun `ein angelegtes Objekt zaehlt nicht als x`() {
        val fresh = UUID.fromString("00000000-0000-4000-8000-000000000777")
        val created = GuardFixture.instance("document", fresh, "name" to TypedValue.Text("frei"))
        val creating = change(
            listOf(PlannedObjectChange(null, created, emptyMap())),
            listOf(added("document_owner", fresh, IDENTITY)),
        )
        assertEquals(allow, GuardWorld(listOf(named("ALLOWANCE", "frei"))).check(creating, OWN))
        val colleague = rule("allow_colleague", "object.read", resource = typed("identity")) + mapOf(
            "permission" to PERMISSION,
            "path" to listOf(step("identity_unit"), step("identity_unit", "REVERSE")),
            "condition" to op("eq", attr("resource", "department"), text("it")),
        )
        val joining = change(
            listOf(PlannedObjectChange(null, identity("department" to TypedValue.Text("it"), id = fresh), emptyMap())),
            listOf(added("identity_unit", fresh, UNIT)),
        )
        val world = GuardWorld(listOf(colleague), DecisionFixture.state().link("identity_unit", IDENTITY, UNIT))
        assertEquals(allow, world.check(joining, OWN))
    }

    /**
     * A17: SPEC-386 Nr. 4 e) — ein in dieser Änderung gelöschtes Objekt zählt nicht als `x`, auch nicht mit einem
     * Verbot gegen die eigene Identität.
     *
     * @spec SPEC-386 Nr. 4 e)
     */
    @Test
    fun `ein geloeschtes Objekt zaehlt nicht als x auch nicht mit Verbot`() {
        val deleting = change(
            listOf(PlannedObjectChange(document("name" to TypedValue.Text("offen")), null, emptyMap())),
            listOf(removed("document_owner", DOCUMENT, IDENTITY)),
        )
        assertEquals(allow, owned(named("PROHIBITION", "offen")).check(deleting, OWN))
    }

    /**
     * A18: SPEC-388 Nr. 1 b) und SPEC-386 Nr. 4 a) — eine Änderung allein des Ruhens ist darstellbar und wird je Sicht
     * verglichen: Wacht die Beziehung zur eigenen Identität auf, entsteht in der Sicht ohne ruhende Beziehungen der Weg
     * einer Erlaubnis, und das ist ein Vorteil.
     *
     * @spec SPEC-388 Nr. 1 b) Delta für eine Änderung allein des Ruhens
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `eine Aenderung allein des Ruhens wird je Sicht verglichen`() {
        val world = GuardWorld(listOf(named("ALLOWANCE", "offen")),
            DecisionFixture.state().put("document", DOCUMENT, "name" to TypedValue.Text("offen"))
                .link("document_owner", DOCUMENT, IDENTITY, dormant = true))
        val waking = change(relations = listOf(PlannedRelationChange(
            RelationRef("document_owner", DOCUMENT, IDENTITY), RelationState(true), RelationState(false),
        )))
        assertEquals(reject, world.check(waking, OWN))
    }

    /**
     * A19: SPEC-386 Nr. 4 a) — `principal.*` ist offen wie `call.*`: Unter einer Erlaubnis mit offenem Teil ist der
     * neue Weg zur eigenen Identität möglich, ein Vorteil; unter einem Verbot nachher nicht sicher, vorher gab es
     * keinen Weg, kein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `principal ist offen`() {
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        fun open(effect: String) = viaUnit(effect) + ("condition" to op("eq", attr("principal", "issuer"), text("x")))
        fun world(effect: String) =
            GuardWorld(listOf(open(effect)), DecisionFixture.state().link("document_unit", DOCUMENT, UNIT))
        assertEquals(reject, world("ALLOWANCE").check(joining, OWN))
        assertEquals(allow, world("PROHIBITION").check(joining, OWN))
    }

    /**
     * `principal.systemRoles` ist offen: Eine Erlaubnis für die Systemrolle gilt mit dem neuen Weg als möglich, auch
     * wenn die handelnde Person die Rolle nicht trägt; ein Verbot ist nachher nicht sicher und damit kein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a) principal.systemRoles
     */
    @Test
    fun `systemRoles ist offen`() {
        val joining = change(relations = listOf(added("identity_unit", IDENTITY, UNIT)))
        val condition = op("containsItem", attr("principal", "systemRoles"), text("security-officer"))
        fun world(effect: String) = GuardWorld(
            listOf(viaUnit(effect) + ("condition" to condition)),
            DecisionFixture.state().link("document_unit", DOCUMENT, UNIT),
        )
        assertEquals(reject, world("ALLOWANCE").check(joining, OWN))
        assertEquals(allow, world("PROHIBITION").check(joining, OWN))
    }

    /**
     * A20: SPEC-386 Nr. 4 c) und Nr. 7 — ausgewertet wird mit allen nicht beendeten Zuweisungen, auch noch nicht
     * begonnenen: Verleiht allein eine künftige Zuweisung den Berechtigungsnamen, ist die neue Erlaubnis ein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 c) und Nr. 7
     */
    @Test
    fun `eine noch nicht begonnene Zuweisung zaehlt`() {
        val world = owned(named("ALLOWANCE", "frei"))
        world.assignments[IDENTITY] = listOf(RoleAssignmentCandidate.Assignment(
            "later", "role", setOf(PERMISSION), Instant.parse("2027-01-01T00:00:00Z"), null,
        ))
        assertEquals(reject, world.check(renaming("offen", "frei"), OWN))
    }

    /** [DOCUMENT] und weitere Dokumente, zusammen [count]. */
    private fun documents(count: Int): List<UUID> =
        listOf(DOCUMENT) + (1 until count).map { UUID.fromString("00000000-0000-4000-8000-%012x".format(0x700 + it)) }
}
