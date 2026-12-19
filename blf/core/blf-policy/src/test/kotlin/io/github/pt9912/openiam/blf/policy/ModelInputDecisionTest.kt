package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.decide
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.outcome
import io.github.pt9912.openiam.blf.policy.DecisionFixture.relationResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.DecisionFixture.subject
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import java.math.BigDecimal
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Eingaben der Entscheidung über `PolicyPort.decide` ([LH-FA-50] b) bis d)): ein fehlender Wert in geschachtelten
 * Funktionen (SPEC-385 Nr. 4), ein gelesener `DECIMAL` über 38 Stellen (SPEC-460 Nr. 7 a)) sowie Identität und Ziel
 * einer Frage, die der Mandant nicht führt (SPEC-382 Nr. 1 c) und h)).
 */
class ModelInputDecisionTest {
    private val readAll = rule("read_all", "object.read")
    private val viaUnit = listOf(step("document_unit"), step("identity_unit", "REVERSE"))
    private val rank = attr("resource", "rank")

    private fun allowIf(condition: Map<String, Any>) = rule("allow_if", "object.read") + ("condition" to condition)

    private fun denyIf(condition: Map<String, Any>) =
        rule("deny_if", "object.read", effect = "PROHIBITION") + ("condition" to condition)

    /** Ausgangslage mit dem Dokument, dessen `name` `offen` ist, und den Werten [values]. */
    private fun document(vararg values: Pair<String, ObjectValue>) =
        state().put("document", DOCUMENT, "name" to TypedValue.Text("offen"), *values)

    /** Ausgang einer Erlaubnis allein mit [condition] am Dokument mit den Werten [values]. */
    private fun allowedIf(condition: Map<String, Any>, vararg values: Pair<String, ObjectValue>) =
        outcome(model(allowIf(condition)), state = document(*values))

    private fun eq(left: Map<String, Any>, right: Map<String, Any>) = op("eq", left, right)

    /**
     * SPEC-385 Nr. 4: Ein fehlender Wert reicht durch geschachtelte Funktionen; `isNull(eq(rank, 1))` und
     * `coalesce(eq(rank, 1), true)` sind wahr, `eq(rank, 1)` unbekannt. Unter einem Verbot neben `read_all` greift
     * `isNull(eq(rank, 1))` ebenso.
     *
     * @spec SPEC-385 Nr. 4 fehlender Wert in geschachtelten Funktionen
     * @spec SPEC-460 Nr. 10 a) und c)
     */
    @Test
    fun `fehlender Wert reicht durch geschachtelte Funktionen`() {
        val missing = eq(rank, integer("1"))
        assertEquals(Outcome.ALLOW, allowedIf(op("isNull", missing)))
        assertEquals(Outcome.ALLOW, allowedIf(op("coalesce", missing, ModelFixture.bool(true))))
        assertEquals(Outcome.DENY, allowedIf(missing))
        assertEquals(Outcome.DENY, outcome(model(readAll, denyIf(op("isNull", missing)))))
        assertEquals(Outcome.DENY, allowedIf(op("isNull", missing), "rank" to TypedValue.Integer(1)))
    }

    /**
     * SPEC-460 Nr. 7 a): Ein gelesener `DECIMAL` mit 38 und mit 39 Stellen innerhalb von `precision` seines Attributs
     * wird exakt gelesen und verglichen, auch unter `not(isNull(total))` und unter `coalesce`, `if`, `min` und `max`,
     * die ihn unverändert liefern. `add` berechnet einen Wert; mit 39 Stellen ist er `FAILED` mit `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-460 Nr. 7 a) gelesener Wert über 38 Stellen
     * @spec SPEC-385 Nr. 6 Auswertungsfehler eines berechneten Werts
     */
    @Test
    fun `gelesener DECIMAL ueber 38 Stellen wird exakt verglichen`() {
        val total = attr("resource", "total")
        val zero = integer("0")
        val passing = mapOf(
            "eq" to eq(total, total),
            "gt" to op("gt", total, zero),
            "isNull" to op("not", op("isNull", total)),
            "coalesce" to eq(op("coalesce", total, zero), total),
            "if" to eq(op("if", op("gt", total, zero), total, zero), total),
            "max" to eq(op("max", total, zero), total),
            "min" to eq(op("min", total, total), total),
        )
        for (digits in listOf(38, 39)) {
            val read = "total" to ObjectValue.Decimal(BigDecimal("9".repeat(digits)))
            for ((label, condition) in passing) {
                assertEquals(Outcome.ALLOW, allowedIf(condition, read), "$label mit $digits Stellen")
            }
            val sum = decide(model(allowIf(eq(op("add", total, zero), total))), view = document(read).view())
            val expected = if (digits == 38) PolicyDecision(Outcome.ALLOW) else
                PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
            assertEquals(expected, sum.copy(model = null), "add mit $digits Stellen")
        }
    }

    /**
     * SPEC-382 Nr. 1 h): Ein Ziel der Relationsfrage, das die Sicht des Mandanten nicht führt, ergibt `DENY`, unter
     * einer Erlaubnis für jedes Ziel und unter einem Verbot mit Weg vom Ziel zur Identität, das ohne Ziel nicht träfe,
     * neben dieser Erlaubnis. Mit vorhandenem Ziel erlaubt die Erlaubnis, und das Verbot greift über den Weg. Eine
     * Art, die das Schema nicht registriert, ergibt `DENY`; eine Frage ohne Ziel lässt sich nicht bilden.
     *
     * @spec SPEC-382 Nr. 1 h) unbekanntes und fehlendes Ziel
     * @spec SPEC-385 Nr. 7 c) Relationsfrage ohne Ziel
     */
    @Test
    fun `Relationsfrage mit unbekanntem Ziel ergibt DENY und ohne Ziel laesst sie sich nicht bilden`() {
        val any = rule("link_any", "relation.create") + ("target" to "ANY")
        val member = mapOf("path" to listOf(step("identity_unit", "REVERSE")))
        val denyMember = rule("deny_member", "relation.create", effect = "PROHIBITION") + ("target" to member)
        val unknownTarget = UUID(9, 9)
        val linked = { target: UUID -> state().link("identity_unit", IDENTITY, target) }
        val known = request("relation.create", relationResource())
        val unknown = request("relation.create", relationResource(target = unknownTarget))
        assertEquals(Outcome.ALLOW, outcome(model(any), known))
        assertEquals(Outcome.DENY, outcome(model(any, denyMember), known, linked(UNIT)))
        assertEquals(Outcome.ALLOW, outcome(model(any, denyMember), known))
        assertEquals(Outcome.DENY, outcome(model(any), unknown))
        assertEquals(Outcome.DENY, outcome(model(any, denyMember), unknown, linked(unknownTarget)))
        assertEquals(Outcome.DENY, outcome(model(any, denyMember), unknown))
        val unregistered = request("relation.create", relationResource(relation = "document_nowhere"))
        assertEquals(Outcome.DENY, outcome(model(any), unregistered))
        val withoutTarget = Resource(ResourceKind.OBJECT, "document", DOCUMENT, relationTypeId = "document_unit")
        assertThrows<IllegalArgumentException> { request("relation.create", withoutTarget) }
    }

    /**
     * SPEC-382 Nr. 1 c): Eine Identität, die die Sicht des Mandanten nicht führt, ergibt `DENY` bei `active` wahr und
     * falsch, unter einer Erlaubnis ohne Bezug zur Identität und unter einem Verbot mit Weg zur Identität, das ohne
     * Identität nicht träfe, neben ihr. Mit vorhandener Identität erlaubt die Erlaubnis, und das Verbot greift über den
     * Weg.
     *
     * @spec SPEC-382 Nr. 1 c) unbekannte Identität bei jedem active
     * @spec LH-FA-50 d) Identität, die im Mandanten nicht vorhanden ist
     */
    @Test
    fun `unbekannte Identitaet ergibt DENY bei jedem active`() {
        val pathDeny = rule("deny_path", "object.read", effect = "PROHIBITION") + ("path" to viaUnit)
        val stranger = UUID(9, 1)
        val linked = { identity: UUID ->
            state().link("document_unit", DOCUMENT, UNIT).link("identity_unit", identity, UNIT)
        }
        assertEquals(Outcome.ALLOW, outcome(model(readAll)))
        assertEquals(Outcome.ALLOW, outcome(model(readAll, pathDeny)))
        assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), state = linked(IDENTITY)))
        for (active in listOf(true, false)) {
            val unknown = request(subject = subject(identity = stranger, active = active))
            assertEquals(Outcome.DENY, outcome(model(readAll), unknown), "Erlaubnis, active $active")
            assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), unknown), "Verbot, active $active")
            assertEquals(Outcome.DENY, outcome(model(readAll, pathDeny), unknown, linked(stranger)), "Weg, $active")
        }
    }

    /**
     * SPEC-382 Nr. 1 c) und h): Vorhanden ist allein ein Objekt des verlangten Typs. Liegt unter der `identityId` ein
     * Objekt anderen Typs (`org_unit`) und kein Objekt `identity`, ergibt die Erlaubnis ohne Bezug zur Identität `DENY`
     * wie für eine nicht vorhandene Identität. Liegt unter der `targetId` einer Frage `relation.create` ein Objekt vom
     * Typ der Ressource (`document`) und keins vom Zieltyp der Relationsart (`org_unit`), ergibt die Erlaubnis für
     * jedes Ziel `DENY`; mit einem Objekt des Zieltyps erlaubt sie.
     *
     * @spec SPEC-382 Nr. 1 c) Objekt anderen Typs unter der identityId
     * @spec SPEC-382 Nr. 1 h) Objekt anderen Typs unter der targetId
     */
    @Test
    fun `ein Objekt anderen Typs mit derselben Kennung ist weder Identitaet noch Ziel`() {
        val foreignIdentity = state().apply { objects.remove("identity" to IDENTITY) }.put("org_unit", IDENTITY)
        assertEquals(Outcome.ALLOW, outcome(model(readAll)))
        assertEquals(Outcome.DENY, outcome(model(readAll), state = foreignIdentity))

        val any = rule("link_any", "relation.create") + ("target" to "ANY")
        val other = UUID(9, 5)
        val target = request("relation.create", relationResource(target = other))
        val asDocument = state().put("document", other, "name" to TypedValue.Text("anderes"))
        assertEquals(Outcome.DENY, outcome(model(any), target, asDocument))
        assertEquals(Outcome.ALLOW, outcome(model(any), target, state().put("org_unit", other)))
    }
}
