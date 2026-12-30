package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Vorschau berechneter Werte im Wächter (SPEC-386 Nr. 4 f), g) und 5, SPEC-388 Nr. 1 d)): Ergebnis der Vorschau,
 * Rest und Buchung des Aufwands und die Wahl der Werte je Sicht mit und ohne ruhende Beziehungen (SPEC-386 Nr. 4 a));
 * [LH-FA-50] g).
 *
 * Die Regel erlaubt `object.read` an einem Dokument mit dem berechneten `score` über 3 der Identität, die es über
 * `document_owner` hält und `doc.read` trägt. Die Sicht führt `score` nicht; seinen Wert kennt allein die Vorschau.
 * Geändert wird `name` des Dokuments, das die Regel nicht liest.
 */
class GuardPreviewTest {
    private val scored = rule("allow_score", "object.read") + mapOf(
        "permission" to PERMISSION, "path" to listOf(step("document_owner")),
        "condition" to op("gt", attr("resource", "score"), integer("3")),
    )
    private val renaming = change(
        listOf(updated(document("name" to TypedValue.Text("offen")), document("name" to TypedValue.Text("zu")))),
    )
    private val score = CalculatedObjectAttributeRef("document", DOCUMENT, "score")
    private val previewed = listOf(AuditEvaluation("preview", "2", matchedRuleIds = listOf("score")))
    private val reject = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)
    private val allow = RightsCheck.Allow(setOf(0), guardModel)

    private fun world(dormant: Boolean = false) = GuardWorld(
        listOf(scored), DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY, dormant),
    )

    private fun pair(before: Long, after: Long) = PreviewValues(TypedValue.Integer(before), TypedValue.Integer(after))

    private fun values(all: PreviewValues, withoutDormant: PreviewValues = all, effort: Long = 0) =
        PreviewResult.Values(listOf(PreviewedValue(score, all, withoutDormant, false)), effort, emptyList())

    /**
     * V1 und V6: SPEC-386 Nr. 4 f) — die Prüfung nimmt den Wert der Vorschau. Ohne erreichte ruhende Beziehung sind
     * beide Paare gleich (SPEC-388 Nr. 1 d)); steigt `score` über 3, ist es ein Vorteil, bleibt er gleich, keiner.
     * Die Auswahl nennt die gelesene Definition.
     *
     * @spec SPEC-386 Nr. 4 f)
     * @spec SPEC-388 Nr. 1 d) Auswahl der gelesenen Attributdefinition
     */
    @Test
    fun `der Wert der Vorschau entscheidet ueber den Vorteil`() {
        val world = world()
        world.preview = { values(pair(1, 5)).copy(evaluations = previewed) }
        assertEquals(reject.copy(evaluations = guardModel + previewed), world.check(renaming, OWN))
        assertTrue(CalculatedAttributeRef("document", "score") in world.selections.single().affectedAttributes)
        world.preview = { values(pair(5, 5)).copy(evaluations = previewed) }
        assertEquals(allow.copy(evaluations = guardModel + previewed), world.check(renaming, OWN))
    }

    /**
     * V2: SPEC-388 Nr. 1 d) — bei `MissingInput` endet die Prüfung mit `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-388 Nr. 1 d) Guard-Ergebnis nach Rückgabe von MissingInput
     * @spec LH-FA-50 g) nicht auswertbare Vorschau
     */
    @Test
    fun `MissingInput der Vorschau ist POLICY_UNAVAILABLE`() {
        val world = world()
        world.preview = { PreviewResult.MissingInput(previewed) }
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, guardModel + previewed), world.check(renaming, OWN))
    }

    /** @spec SPEC-388 Nr. 1 d) Zeitüberschreitung der Vorschau beendet die Prüfung mit POLICY_UNAVAILABLE. */
    @Test
    fun `TimedOut der Vorschau weist die Änderung ab`() {
        val world = world()
        world.preview = { PreviewResult.TimedOut(previewed) }
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, guardModel + previewed), world.check(renaming, OWN))
    }

    /**
     * V3: SPEC-388 Nr. 1 d) — bei `LimitExceeded` meldet der Aufrufer `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-388 Nr. 1 d) Guard-Ergebnis nach Rückgabe von LimitExceeded
     * @spec LH-FA-50 g) Verweigerung nach gemeldetem Überschreiten der Aufwandgrenze
     */
    @Test
    fun `LimitExceeded der Vorschau ist POLICY_LIMIT_EXCEEDED`() {
        val world = world()
        world.preview = { PreviewResult.LimitExceeded(previewed) }
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel + previewed), world.check(renaming, OWN))
    }

    /**
     * V4: SPEC-388 Nr. 1 d) — `remainingEffort` ist der unverbrauchte Teil der Grenze. Der Verbrauch davor ist die
     * Grenze minus den Rest; ist die Grenze genau dieser Verbrauch, erhält die Vorschau den Rest null, eins darunter
     * endet die Prüfung vor der Vorschau mit `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `remainingEffort ist die Grenze minus den Verbrauch davor`() {
        val world = world()
        world.preview = { values(pair(5, 5)) }
        world.check(renaming, OWN, limit = 1000)
        val used = 1000 - world.selections.single().remainingEffort
        assertTrue(used in 1..999, "Verbrauch $used")
        world.check(renaming, OWN, limit = used)
        assertEquals(0L, world.selections.last().remainingEffort)
        val calls = world.selections.size
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel), world.check(renaming, OWN, limit = used - 1))
        assertEquals(calls, world.selections.size)
    }

    /**
     * V5: SPEC-386 Nr. 4 f) und 5, SPEC-388 Nr. 1 d) — der gemeldete `effort` zählt zur Grenze der Prüfung. Braucht die
     * Prüfung mit `effort` null genau `n`, besteht sie mit `effort` 7 bei der Grenze `n + 7` und ist eins darunter
     * `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-386 Nr. 4 f) und Nr. 5
     * @spec SPEC-388 Nr. 1 d) der Guard addiert den gemeldeten Aufwand
     * @spec LH-FA-50 g) Aufwandgrenze beim Vergleich
     */
    @Test
    fun `effort der Vorschau zaehlt zur Grenze genau und eins darueber`() {
        val world = world()
        world.preview = { values(pair(5, 5)) }
        val need = world.need(renaming, OWN)
        world.preview = { selection ->
            if (selection.remainingEffort < 7) PreviewResult.LimitExceeded(emptyList()) else values(pair(5, 5), effort = 7)
        }
        assertEquals(allow, world.check(renaming, OWN, limit = need + 7))
        assertEquals(RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, guardModel), world.check(renaming, OWN, limit = need + 6))
    }

    /**
     * V7: SPEC-386 Nr. 4 a) — je Sicht vergleicht der Wächter die Werte dieser Sicht. Hält die Identität das Dokument
     * allein über eine ruhende Beziehung, wirkt allein die Sicht mit allen: Steigt `score` dort, ist es ein Vorteil;
     * steigt er allein in der Sicht ohne ruhende Beziehungen, in der kein Weg besteht, keiner.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `die Werte je Sicht entscheiden in ihrer Sicht`() {
        val world = world(dormant = true)
        world.preview = { values(all = pair(1, 5), withoutDormant = pair(1, 1)) }
        assertEquals(reject, world.check(renaming, OWN))
        world.preview = { values(all = pair(1, 1), withoutDormant = pair(1, 5)) }
        assertEquals(allow, world.check(renaming, OWN))
    }

    /**
     * V8: Der berechnete Wert `clearance` an `subject.*` ist gespeichert `tief`. Die Vorprüfung lässt die Regel weiter
     * zu. Das Double meldet vorher `tief`, nachher `hoch` und `pending = false` (SPEC-386 Nr. 4 f)).
     *
     * @spec SPEC-386 Nr. 4 f) Vorfilter und Vergleich mit vorhergesagtem subject-Wert
     */
    @Test
    fun `berechneter Wert subject bleibt in der Vorpruefung offen`() {
        val cleared = rule("allow_clearance", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to listOf(step("document_owner")),
            "condition" to op("eq", attr("subject", "clearance"), text("hoch")),
        )
        val state = DecisionFixture.state().put("identity", IDENTITY, "clearance" to TypedValue.Text("tief"))
            .link("document_owner", DOCUMENT, IDENTITY)
        val world = GuardWorld(listOf(cleared), state)
        val clearance = CalculatedObjectAttributeRef("identity", IDENTITY, "clearance")
        val raised = PreviewValues(TypedValue.Text("tief"), TypedValue.Text("hoch"))
        world.preview = { PreviewResult.Values(listOf(PreviewedValue(clearance, raised, raised, false)), 0, emptyList()) }
        assertEquals(reject, world.check(renaming, OWN))
    }

    /**
     * V9: SPEC-386 Nr. 4 f) — bestimmt werden allein die Werte, die eine nach der Vorprüfung mögliche Regel liest.
     * Ohne den Berechtigungsnamen, mit einer Bedingung über `subject.*`, die vorher und nachher falsch ist, und ohne
     * eine Beziehung, an der der Weg an der Identität enden kann, ist die Regel nicht möglich, und die Vorschau wählt
     * nichts.
     *
     * @spec SPEC-386 Nr. 4 f)
     */
    @Test
    fun `eine durch die Vorpruefung ausgeschlossene Regel liest keine Werte`() {
        val withoutPermission = world()
        withoutPermission.assignments[IDENTITY] = emptyList()
        withoutPermission.check(renaming, OWN)
        val falseSubject = scored + ("condition" to op("and", op("eq", attr("subject", "department"), text("it")),
            op("gt", attr("resource", "score"), integer("3"))))
        val state = DecisionFixture.state().put("identity", IDENTITY, "department" to TypedValue.Text("hr"))
            .link("document_owner", DOCUMENT, IDENTITY)
        val excluded = GuardWorld(listOf(falseSubject), state)
        excluded.check(renaming, OWN)
        val withoutEnd = GuardWorld(listOf(scored))
        withoutEnd.check(renaming, OWN)
        assertEquals(listOf(0, 0, 0), listOf(withoutPermission, excluded, withoutEnd).map { it.selections.size })
        val possible = world()
        possible.check(renaming, OWN)
        assertEquals(1, possible.selections.size)
    }

    /**
     * V10: SPEC-386 Nr. 4 c) und f) — ein vorgemerkter Zugriff zählt in der Vorprüfung wie eine bestehende Beziehung:
     * Endet der Weg allein über ihn an der Identität, ist die Regel möglich, und die Vorschau bestimmt ihre Werte.
     *
     * @spec SPEC-386 Nr. 4 c) und f)
     */
    @Test
    fun `vorgemerkter Zugriff macht die Regel in der Vorpruefung moeglich`() {
        val proposed = GuardWorld(listOf(scored))
        proposed.access[IDENTITY] = listOf(RelationRef("document_owner", DOCUMENT, IDENTITY))
        proposed.check(renaming, OWN)
        assertEquals(1, proposed.selections.size)
    }

    /**
     * V11: SPEC-386 Nr. 4 f) — auch die Bedingung des Ziels gehört zur Vorprüfung: Ist sie über `subject.*` vorher und
     * nachher falsch, ist die Regel nicht möglich, und die Vorschau wählt nichts; ist sie wahr, bestimmt die Vorschau
     * die Werte der Regel.
     *
     * @spec SPEC-386 Nr. 4 f)
     */
    @Test
    fun `falsche Bedingung des Ziels schliesst die Regel in der Vorpruefung aus`() {
        val targeted = rule("relate_scored", "relation.create") + mapOf(
            "permission" to PERMISSION, "path" to listOf(step("document_owner")),
            "relationTypes" to listOf("document_owner"),
            "condition" to op("gt", attr("resource", "score"), integer("3")),
            "target" to mapOf("condition" to op("eq", attr("subject", "department"), text("it"))),
        )
        val selected = listOf("hr", "it").map { department ->
            val state = DecisionFixture.state().put("identity", IDENTITY, "department" to TypedValue.Text(department))
                .link("document_owner", DOCUMENT, IDENTITY)
            val world = GuardWorld(listOf(targeted), state)
            world.check(renaming, OWN)
            world.selections.size
        }
        assertEquals(listOf(0, 1), selected)
    }

    /**
     * V12: SPEC-386 Nr. 4 a) — gleich ist allein, was in beiden Sichten vorher und nachher gleich ist. Der Weg zur
     * eigenen Identität besteht in beiden Sichten, daneben erreicht die Prüfung eine ruhende Beziehung; steigt `score`
     * allein in der Sicht ohne ruhende Beziehungen über 3, ist es ein Vorteil.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `ein Vorteil allein in der Sicht ohne ruhende Beziehungen weist ab`() {
        val state = DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY)
            .link("document_editor", DOCUMENT, OTHER_IDENTITY, dormant = true)
        val world = GuardWorld(listOf(scored), state)
        world.preview = { values(all = pair(5, 5), withoutDormant = pair(1, 5)) }
        assertEquals(reject, world.check(renaming, OWN))
    }

    /**
     * V13: SPEC-388 Nr. 1 a) — eine vollständig ausgeführte Vorprüfung für einen berücksichtigten Eintrag zählt auch,
     * wenn sie alle Regeln ausschließt: Ohne Wegende an der Identität wählt die Vorschau nichts, und die Position des
     * Eintrags steht in `Allow`.
     *
     * @spec SPEC-388 Nr. 1 a)
     */
    @Test
    fun `eine Vorpruefung, die alle Regeln ausschliesst, zaehlt die Position`() {
        val world = GuardWorld(listOf(scored))
        assertEquals(allow, world.check(renaming, OWN))
        assertEquals(0, world.selections.size)
    }

    /**
     * V14: Die an das Vorschau-Double übergebene Auswahl nennt den gelesenen Wert des geänderten Objekts als
     * Kandidaten für ausstehende Neuberechnung.
     *
     * @spec SPEC-388 Nr. 1 d) übergebener pendingCandidates-Eintrag für das geänderte Objekt
     */
    @Test
    fun `die Auswahl nennt den gelesenen Wert des geaenderten Objekts als Kandidaten`() {
        val world = world()
        world.check(renaming, OWN)
        assertTrue(score in world.selections.single().pendingCandidates)
    }
}
