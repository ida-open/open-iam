package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.GuardFixture.added
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.instance
import io.github.pt9912.openiam.blf.policy.GuardFixture.removed
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.ACTOR
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.GROUP
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.GROUP_MEMBER
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.GROUP_OWNS
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.LINK
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.OPERATOR
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.OTHER
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.PERMISSION
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.PROBE
import io.github.pt9912.openiam.blf.policy.OwnAdvantageModel.TYPE
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Prüfung auf Vorteile über eine Lesesicht, die Zeilen eines anderen Mandanten liefert oder zu einer Beziehung kein
 * Objekt führt (SPEC-300 Nr. 5 und 6, SPEC-388 Nr. 1 a), SPEC-441 Nr. 1 b)). Die Gruppe [HOLDER] hält [PROBE] über
 * [GROUP_OWNS]; ein Mitglied nennt sie über [GROUP_MEMBER].
 */
class ForeignRowsGuardTest {
    private val allow = RightsCheck.Allow(setOf(0), guardModel)
    private val advantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val unavailable = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())

    private val groupPath = "path" to listOf(step(GROUP_OWNS, "REVERSE"), step(GROUP_MEMBER))
    private val joining = change(relations = listOf(added(GROUP_MEMBER, HOLDER, ACTOR)))

    private fun state() = OwnAdvantageModel.state().put(GROUP, HOLDER)

    private fun held() = state().link(GROUP_OWNS, HOLDER, PROBE)

    private fun check(
        state: DecisionFixture.State, change: RightsChange, rules: List<Map<String, Any>>, vararg foreign: UUID,
    ): RightsCheck = OwnAdvantageModel.world(rules, state).apply { mixed = { MixedView(it, foreign.toSet()) } }
        .check(change, OPERATOR)

    /** Lesen von [PROBE] über [groupPath], mit [condition] an `resource.name`. */
    private fun reading(condition: Boolean, effect: String = "ALLOWANCE") = listOf(
        rule("read", "object.read", resource = typed(TYPE), effect = effect) +
            groupPath + ("permission" to PERMISSION) +
            if (condition) mapOf("condition" to op("eq", attr("resource", "name"), text("vorher"))) else emptyMap(),
    )

    /** Relation auf [PROBE] als Ziel, über [groupPath] und mit einer Bedingung an `target.name`. */
    private val targeting = listOf(
        rule("own", "relation.create", resource = typed(GROUP)) + mapOf(
            "permission" to PERMISSION, "relationTypes" to listOf(GROUP_OWNS),
            "target" to mapOf(
                "typeId" to TYPE, "condition" to op("eq", attr("target", "name"), text("vorher")), groupPath,
            ),
        ),
    )

    /**
     * P5: Die Mitgliedschaft gibt über die eigene Beziehung der Gruppe ein Recht, über eine fremde keines.
     *
     * @spec SPEC-300 Nr. 5 fremde Beziehung bei der Prüfung auf Vorteile
     */
    @Test
    fun `eine fremde Beziehung begruendet keinen Vorteil`() {
        val state = held()
        assertEquals(advantage, check(state, joining, reading(condition = false)))
        val log = viewLog {
            assertEquals(allow, check(state, joining, reading(condition = false), state.edges.last().id))
        }
        assertEquals(setOf(FOREIGN_ROW), log.toSet())
    }

    /**
     * P5: Bei unbekannten Urhebern zählt eine fremde Identität nicht; eine eigene hinter einer vollen Seite fremder
     * zählt.
     *
     * @spec SPEC-300 Nr. 5 fremde Identität bei unbekannten Urhebern, Seite liest weiter
     */
    @Test
    fun `eine fremde Identitaet zaehlt nicht, eine eigene hinter ihnen schon`() {
        val free = op("eq", attr("resource", "name"), text("frei"))
        val rule = rule("allow_open", "object.read") + mapOf("permission" to PERMISSION, "condition" to free)
        val written = change(
            listOf(updated(document("name" to TypedValue.Text("offen")), document("name" to TypedValue.Text("frei")))),
            context = RightsCheckContext.RECALCULATION_WRITE, unknown = true,
        )
        val first = List(PAGE) { UUID(0, it + 1L) }
        val last = UUID.fromString("ffffffff-0000-4000-8000-000000000001")
        fun checked(holder: UUID, foreign: Set<UUID>): RightsCheck {
            val state = DecisionFixture.state()
            for (id in first + last) state.put("identity", id)
            return GuardWorld(listOf(rule), state).apply {
                assignments.clear()
                assignments[holder] = listOf(GuardWorld.assignment(PERMISSION))
                mixed = { MixedView(it, foreign) }
            }.check(written)
        }
        viewLog {
            assertEquals(advantage, checked(first.first(), emptySet()))
            assertEquals(RightsCheck.Allow(emptySet(), guardModel), checked(first.first(), first.toSet()))
            assertEquals(advantage, checked(last, first.toSet()))
        }
    }

    /**
     * P6, Q4: Die Mitgliedschaft erreicht ein Objekt, dessen Wert die Bedingung als `resource.*` bzw. `target.*` liest.
     * Vorhanden wirkt sie zu Gunsten; ist es fremd oder fehlt es, ist die Prüfung `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-441 Nr. 1 b) fehlendes Objekt hinter einer Relation bei der Prüfung auf Vorteile
     */
    @Test
    fun `ein gelesenes Objekt hinter der Beziehung, das fremd ist oder fehlt, ist ein Ausfall`() {
        for (rules in listOf(reading(condition = true), targeting)) {
            val kind = rules.single()["ruleId"].toString()
            assertEquals(advantage, check(held(), joining, rules), kind)
            val foreign = viewLog { assertEquals(unavailable.copy(evaluations = guardModel), check(held(), joining, rules, PROBE), kind) }
            assertEquals(listOf(FOREIGN_ROW), foreign, kind)
            val missing = viewLog { assertEquals(unavailable.copy(evaluations = guardModel), check(withoutProbe(), joining, rules), kind) }
            assertEquals(emptyList<String>(), missing, kind)
        }
    }

    /**
     * Liest die Regel keinen Wert des erreichten Objekts, zählt die Relation als bestehend, auch wenn es fremd ist oder
     * fehlt.
     *
     * @spec SPEC-441 Nr. 1 b) Objekt, von dem allein die Kennung gebraucht wird
     */
    @Test
    fun `ohne gelesenen Wert wirkt die Beziehung zu einem fehlenden Objekt`() {
        assertEquals(advantage, check(held(), joining, reading(condition = false), PROBE))
        assertEquals(advantage, check(withoutProbe(), joining, reading(condition = false)))
    }

    /**
     * P6, Gegenprobe: In derselben Änderung angelegt oder gelöscht zählt das Objekt nicht als `x`, und die Prüfung
     * fällt nicht aus.
     *
     * @spec SPEC-386 Nr. 4 e) angelegtes und gelöschtes Objekt hinter einer geänderten Beziehung
     */
    @Test
    fun `ein in der Aenderung angelegtes oder geloeschtes Objekt ist kein Ausfall`() {
        val probe = instance(TYPE, PROBE, "name" to TypedValue.Text("vorher"))
        val absent = state().apply { objects.remove(TYPE to PROBE) }
        val creating = change(
            listOf(PlannedObjectChange(null, probe, emptyMap())),
            listOf(added(GROUP_OWNS, HOLDER, PROBE), added(GROUP_MEMBER, HOLDER, ACTOR)),
        )
        val deleting = change(
            listOf(PlannedObjectChange(probe, null, emptyMap())), listOf(removed(GROUP_OWNS, HOLDER, PROBE)),
        )
        for (rules in listOf(reading(condition = true), targeting)) assertEquals(allow, check(absent, creating, rules))
        val prohibited = reading(condition = true, effect = "PROHIBITION")
        assertEquals(allow, check(held().link(GROUP_MEMBER, HOLDER, ACTOR), deleting, prohibited))
    }

    /**
     * P7, Q4: Ein Objekt mit Vorherbild und jedes Ende einer geplanten Beziehung liegt in der Mandantensicht; eine
     * fremde und eine unbenutzte Kennung sind `POLICY_UNAVAILABLE`. Ein in der Änderung angelegtes Ende wird
     * verglichen.
     *
     * @spec SPEC-388 Nr. 1 a) fremde und unbekannte Kennung gleich
     */
    @Test
    fun `ein fremdes Objekt der Aenderung gleicht einer unbenutzten Kennung`() {
        val rules = OwnAdvantageModel.rules(plainRead = true)
        fun named(id: UUID, name: String) = instance(TYPE, id, "name" to TypedValue.Text(name))
        val changes = mapOf<String, Pair<UUID, (UUID) -> RightsChange>>(
            "Vorherbild" to (PROBE to { id -> change(listOf(updated(named(id, "vorher"), named(id, "nachher")))) }),
            "Quelle" to (PROBE to { id -> change(relations = listOf(added(LINK, id, OTHER))) }),
            "Ziel" to (OTHER to { id -> change(relations = listOf(added(LINK, PROBE, id))) }),
        )
        for ((kind, entry) in changes) {
            val (id, planned) = entry
            assertEquals(allow, check(state(), planned(id), rules), kind)
            val foreign = viewLog { assertEquals(unavailable, check(state(), planned(id), rules, id), kind) }
            assertEquals(listOf(FOREIGN_ROW), foreign, kind)
            val unused = viewLog { assertEquals(unavailable, check(state(), planned(UNUSED), rules), kind) }
            assertEquals(emptyList<String>(), unused, kind)
        }
        val created = PlannedObjectChange(null, named(UNUSED, "neu"), emptyMap())
        val linked = change(listOf(created), listOf(added(LINK, UNUSED, OTHER)))
        assertEquals(allow, check(state(), linked, rules))
    }

    private fun withoutProbe() = held().apply { objects.remove(TYPE to PROBE) }

    private companion object {
        const val PAGE = 64
        val HOLDER: UUID = UUID.fromString("00000000-0000-4000-8000-0000000003a1")
        val UNUSED: UUID = UUID.fromString("00000000-0000-4000-8000-0000000003ff")
    }
}
