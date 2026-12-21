package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.decide
import io.github.pt9912.openiam.blf.policy.DecisionFixture.objectResource
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.TICKET
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import io.github.pt9912.openiam.blf.policy.ModelFixture.uuid
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Auswertung von `if`, `UUID`, `DATE`, `ENUM`, `LIST<TEXT>`, `containsItem` über Zahlen und pseudonymisierten Werten
 * in Prüffall und Entscheidung (SPEC-384 Nr. 4, SPEC-385 Nr. 4 und 6, SPEC-460 Nr. 10, SPEC-186 Nr. 5) und die
 * Textform ihrer Werte im Prüffall (SPEC-460 Nr. 4). [LH-FA-50] Boundary (Verbot und fehlender Wert) und Negative
 * (nicht auswertbar), [LH-FA-33] Boundary (Regeln).
 *
 * Grenze: `eq` und `ne` zweier pseudonymisierter Werte sind unbekannt, auch bei gleicher Form; einen Vergleich über
 * Gleichheitsformen belegt die Klasse nicht. Die Kennungen trägt jeder Fall selbst.
 */
class ModelExpressionValuesTest {
    private val flag = attr("resource", "flag")
    private val label = attr("resource", "label")
    private val secret = attr("resource", "secret")
    private val someId = "00000000-0000-4000-8000-0000000000aa"
    private val otherId = "00000000-0000-4000-8000-0000000000bb"
    private val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)

    private fun ticketRule(condition: Map<String, Any>) =
        rule("ticket_if", "object.read", resource = typed("ticket")) + ("condition" to condition)

    /** Prüffall [id] über das Lesen des Tickets mit den Werten [values], ohne Rolle. */
    private fun ticketCase(id: String, expected: String, values: Map<String, Any>) = case(
        id, expected, state(objects = listOf(obj("ticket", TICKET, values)), roles = emptyList()),
        ModelFixture.request(resource = ModelFixture.objectResource("ticket", TICKET)),
    )

    /** Ausgang einer Erlaubnis allein mit [condition] am Ticket mit den Werten [values] der Sicht. */
    private fun decided(condition: Map<String, Any>, vararg values: Pair<String, ObjectValue>): PolicyDecision {
        val view = DecisionFixture.state().put("ticket", TICKET, *values).view()
        val request = request(resource = objectResource("ticket", TICKET))
        return decide(DecisionFixture.model(ticketRule(condition)), request, view).copy(model = null)
    }

    private fun outcome(condition: Map<String, Any>, vararg values: Pair<String, ObjectValue>) =
        decided(condition, *values).outcome

    /**
     * A1: Je Familie besteht ein Prüffall mit `ALLOW` und einer mit `DENY` über `checkCandidate`; `containsItem` über
     * Zahlen vergleicht den Zahlenwert, nicht die Darstellung.
     *
     * @spec SPEC-384 Nr. 4
     * @spec SPEC-460 Nr. 6 und 7
     * @spec SPEC-186 Nr. 7
     */
    @Test
    fun `je Familie ein Pruefall mit ALLOW und DENY`() {
        val families = mapOf(
            "if" to Triple(
                op("eq", op("if", flag, label, text("b")), text("a")),
                mapOf("flag" to true, "label" to "a"), mapOf("flag" to false, "label" to "a"),
            ),
            "UUID" to Triple(
                op("eq", attr("resource", "ref"), uuid(someId)), mapOf("ref" to someId), mapOf("ref" to otherId),
            ),
            "DATE" to Triple(
                op("lt", attr("resource", "day"), attr("resource", "due")),
                mapOf("day" to "2026-02-28", "due" to "2026-03-01"),
                mapOf("day" to "2026-03-01", "due" to "2026-03-01"),
            ),
            "ENUM" to Triple(
                op("eq", op("toText", attr("resource", "state")), text("OPEN")),
                mapOf("state" to "OPEN"), mapOf("state" to "CLOSED"),
            ),
            "LIST<TEXT>" to Triple(
                op("containsItem", attr("resource", "tags"), text("a")), mapOf("tags" to listOf("b", "a")),
                mapOf("tags" to listOf("b")),
            ),
            "LIST<INTEGER> mit DECIMAL" to Triple(
                op("containsItem", attr("resource", "codes"), decimal("20.0")), mapOf("codes" to listOf("3", "20")),
                mapOf("codes" to listOf("3")),
            ),
            "LIST<DECIMAL> mit INTEGER" to Triple(
                op("containsItem", attr("resource", "rates"), integer("20")), mapOf("rates" to listOf("2.50", "20.00")),
                mapOf("rates" to listOf("2.5")),
            ),
        )
        for ((name, family) in families) {
            val (condition, allowed, denied) = family
            val cases = listOf(ticketCase("allow", "ALLOW", allowed), ticketCase("deny", "DENY", denied))
            runCatching { check(model(rules = listOf(ticketRule(condition)), cases = cases)).accepted() }
                .onFailure { throw AssertionError(name, it) }
        }
    }

    /** Ausgang einer Erlaubnis allein mit [condition] am Dokument mit den Werten [values] der Sicht. */
    private fun documentOutcome(condition: Map<String, Any>, vararg values: Pair<String, ObjectValue>): Outcome {
        val view = DecisionFixture.state().put("document", DOCUMENT, *values).view()
        val rule = rule("document_number", "object.read", resource = typed("document")) + ("condition" to condition)
        return decide(DecisionFixture.model(rule), request(resource = objectResource()), view).outcome
    }

    /**
     * A1b (Z1 bis Z3): Der gewählte `INTEGER`-Wert von `if` mit einem Zweig `DECIMAL` und von `coalesce` mit einem
     * Argument `DECIMAL` ist ein `DECIMAL` desselben Zahlenwerts, auch wenn das Argument `DECIMAL` fehlt. Beobachtet an
     * `add` mit dem größten `INTEGER`: Die Summe liegt über 64 Bit, ist ein `DECIMAL`, und die Erlaubnis gilt. `eq`
     * vergleicht den Zahlenwert (`1` gleicht `1.0`), `lt` ordnet; je ein Fall mit `ALLOW` und `DENY`. Ein `if` mit zwei
     * Zweigen `INTEGER` bleibt `INTEGER`: `substring` nimmt seinen Wert als Beginn.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei if und coalesce
     * @spec SPEC-460 Nr. 6 if, coalesce, add
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `gewaehlter INTEGER-Wert von if und coalesce ist DECIMAL`() {
        val largest = TypedValue.Integer(Long.MAX_VALUE)
        val level = attr("resource", "level")
        val yes = "flag" to TypedValue.Bool(true)
        val no = "flag" to TypedValue.Bool(false)
        val beyond = { value: Map<String, Any> -> op("gt", op("add", value, integer("1")), integer("0")) }
        assertEquals(Outcome.ALLOW, outcome(beyond(op("if", flag, level, decimal("1.5"))), yes, "level" to largest))
        assertEquals(Outcome.ALLOW, outcome(beyond(op("if", flag, decimal("1.5"), level)), no, "level" to largest))
        val rank = attr("resource", "rank")
        val amount = attr("resource", "amount")
        val rankValue = "rank" to largest
        assertEquals(Outcome.ALLOW, documentOutcome(beyond(op("coalesce", rank, amount)), rankValue))
        assertEquals(Outcome.ALLOW, documentOutcome(beyond(op("coalesce", amount, rank, rank)), rankValue))
        assertEquals(Outcome.DENY, documentOutcome(op("lt", op("coalesce", rank, amount), integer("0")), rankValue))
        val one = "level" to TypedValue.Integer(1)
        assertEquals(Outcome.ALLOW, outcome(op("eq", op("if", flag, level, decimal("1.5")), decimal("1.0")), yes, one))
        assertEquals(Outcome.DENY, outcome(op("eq", op("if", flag, level, decimal("1.5")), decimal("1.0")), no, one))
        assertEquals(Outcome.ALLOW, outcome(op("lt", op("if", flag, level, decimal("1.5")), integer("2")), no, one))
        assertEquals(Outcome.DENY, outcome(op("lt", op("if", flag, level, decimal("1.5")), integer("1")), no, one))
        val start = op("substring", label, op("if", flag, level, integer("1")))
        assertEquals(Outcome.ALLOW, outcome(op("eq", start, text("b")), yes, one, "label" to TypedValue.Text("ab")))
    }

    /**
     * A2: Ein unbestimmter Wert macht `if` unbekannt, auch im nicht gewählten Zweig; die Erlaubnis gilt dann nicht.
     * Ein fehlender Zweig macht `if` fehlend, sodass `isNull` wahr ist.
     *
     * @spec SPEC-460 Nr. 10 a), b), c) und d)
     * @spec SPEC-385 Nr. 4
     */
    @Test
    fun `if ist mit unbestimmtem Argument unbekannt und mit fehlendem fehlend`() {
        val chosen = op("eq", op("if", flag, text("a"), label), text("a"))
        val yes = "flag" to TypedValue.Bool(true)
        assertEquals(Outcome.ALLOW, outcome(chosen, yes, "label" to TypedValue.Text("b")))
        assertEquals(Outcome.DENY, outcome(chosen, yes, "label" to UndeterminedValue))
        val missing = op("isNull", op("if", flag, text("a"), label))
        assertEquals(Outcome.ALLOW, outcome(missing, yes))
        assertEquals(Outcome.DENY, outcome(missing, yes, "label" to TypedValue.Text("b")))
    }

    /**
     * A3: Ein pseudonymisierter Wert der Sicht eines Prüffalls ist unter `exists` vorhanden und unter `isNull` nicht
     * fehlend; `eq` zweier solcher Werte gleicher Textform ist wahr, `ne` und die Verneinung sind falsch.
     *
     * @spec SPEC-460 Nr. 10 c)
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-385 Nr. 4 a) Prüffall gleich bei gleicher Textform
     */
    @Test
    fun `pseudonymisierter Wert ist vorhanden und im Pruefall nach Textform gleich`() {
        val form = "secret" to PseudonymizedValue("form-1")
        assertEquals(Outcome.ALLOW, outcome(op("exists", secret), form))
        assertEquals(Outcome.DENY, outcome(op("exists", secret)))
        assertEquals(Outcome.DENY, outcome(op("isNull", secret), form))
        assertEquals(Outcome.ALLOW, outcome(op("isNull", secret)))
        val same = op("eq", secret, secret)
        assertEquals(Outcome.ALLOW, outcome(same, form))
        for (condition in listOf(op("not", same), op("ne", secret, secret))) {
            assertEquals(Outcome.DENY, outcome(condition, form), "$condition")
        }
    }

    /**
     * A3 im Prüffall: Der Wert eines pseudonymisierten Attributs steht als Form; `exists` ist mit ihm wahr und ohne
     * ihn falsch, `eq` mit demselben Attribut bei gleicher Textform wahr und `ne` falsch.
     *
     * @spec SPEC-384 Nr. 4
     * @spec SPEC-460 Nr. 10 c)
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-385 Nr. 4 a) Prüffall gleich bei gleicher Textform
     */
    @Test
    fun `Pruefall liest einen pseudonymisierten Wert als Form`() {
        val present = listOf(
            ticketCase("mit", "ALLOW", mapOf("secret" to "form-1")), ticketCase("ohne", "DENY", emptyMap()),
        )
        check(model(rules = listOf(ticketRule(op("exists", secret))), cases = present)).accepted()
        val compared = listOf(ticketCase("gleich", "ALLOW", mapOf("secret" to "form-1")))
        check(model(rules = listOf(ticketRule(op("eq", secret, secret))), cases = compared)).accepted()
        val differing = listOf(ticketCase("ungleich", "DENY", mapOf("secret" to "form-1")))
        check(model(rules = listOf(ticketRule(op("ne", secret, secret))), cases = differing)).accepted()
    }

    /**
     * A4: `eq` und `ne` über Text und Zahl der Sicht und `containsItem` über eine Liste aus `TEXT` mit einer Zahl der
     * Sicht sind Typfehler: `FAILED` mit `POLICY_UNAVAILABLE`.
     *
     * @spec SPEC-385 Nr. 6
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `Werte der Sicht ausserhalb der Signatur sind ein Typfehler`() {
        val five = "label" to TypedValue.Integer(5)
        for (name in listOf("eq", "ne")) {
            val condition = op(name, label, text("x"))
            assertEquals(Outcome.ALLOW, outcome(condition, "label" to TypedValue.Text(if (name == "eq") "x" else "y")))
            assertEquals(failed, decided(condition, five), name)
        }
        val contains = op("containsItem", attr("resource", "tags"), label)
        val tags = "tags" to ObjectValue.TextList(listOf("a"))
        assertEquals(Outcome.ALLOW, outcome(contains, tags, "label" to TypedValue.Text("a")))
        assertEquals(failed, decided(contains, tags, five))
    }

    private val values = "$STATE.objects[1].attributes"

    /** Prüfung mit dem Dokument und dem Ticket mit den Werten [values]; der Standardfall liest das Dokument. */
    private fun withTicket(values: Map<String, Any>): ModelCheckReport {
        val objects = listOf(obj("document", DOCUMENT, mapOf("name" to "offen")), obj("ticket", TICKET, values))
        return check(model(cases = listOf(case(state = state(objects = objects)))))
    }

    /** Jeder Wert in [invalid] ist genau ein Verstoß an seinem Feld unter `attributes` des Tickets. */
    private fun allRejected(invalid: List<Triple<String, Any, String>>) {
        for ((key, value, field) in invalid) {
            runCatching { withTicket(mapOf(key to value)).rejected("$values.$field") }
                .onFailure { throw AssertionError("$key = $value", it) }
        }
    }

    /**
     * W1 bis W5: Im Prüffall steht `BOOLEAN` als JSON-Wahrheitswert, `UUID` klein geschrieben in der Form 8-4-4-4-12,
     * `DATE` als `JJJJ-MM-TT` ab dem Jahr 0001 mit gültigem Tag, `ENUM` als Konstante der Werteliste und `LIST<TEXT>`
     * als Liste aus Zeichenketten innerhalb von `@Size`; jede andere Form ist ein Wert falschen Typs am Feld bzw. am
     * Element.
     *
     * @spec SPEC-460 Nr. 4
     * @spec SPEC-384 Nr. 4 a), d) und e) (4)
     */
    @Test
    fun `Werte im Pruefall in der Textform ihres Typs`() {
        withTicket(
            mapOf(
                "flag" to true, "ref" to someId, "day" to "2026-02-28", "state" to "CLOSED",
                "tags" to listOf("a", "b"), "secret" to "form-1",
            ),
        ).accepted()
        withTicket(mapOf("flag" to false, "tags" to emptyList<String>())).accepted()
        allRejected(
            listOf(
                Triple("flag", "true", "flag"),
                Triple("ref", someId.uppercase(), "ref"),
                Triple("ref", "nope", "ref"),
                Triple("day", "0000-01-01", "day"),
                Triple("day", "2026-02-30", "day"),
                Triple("day", "2026-2-1", "day"),
                Triple("day", "-0001-01-01", "day"),
                Triple("state", "DONE", "state"),
                Triple("tags", listOf("a", true), "tags[1]"),
                Triple("tags", listOf("a", "b", "c"), "tags"),
                Triple("tags", "a", "tags"),
            ),
        )
    }

    /**
     * W1 im Ausgang: `true` und `false` als JSON-Wert ergeben den gelesenen Wahrheitswert, in beiden Richtungen.
     *
     * @spec SPEC-460 Nr. 4 BOOLEAN
     * @spec SPEC-384 Nr. 4 a)
     */
    @Test
    fun `BOOLEAN im Pruefall traegt seinen Wert`() {
        val cases = listOf(
            ticketCase("wahr", "ALLOW", mapOf("flag" to true)), ticketCase("falsch", "DENY", mapOf("flag" to false)),
        )
        check(model(rules = listOf(ticketRule(op("eq", flag, bool(true)))), cases = cases)).accepted()
        val negated = listOf(
            ticketCase("wahr", "DENY", mapOf("flag" to true)), ticketCase("falsch", "ALLOW", mapOf("flag" to false)),
        )
        check(model(rules = listOf(ticketRule(op("not", flag))), cases = negated)).accepted()
    }

    /** @spec SPEC-460 Nr. 4 bis Nr. 6 und 9 */
    @Test
    fun `Sammlungs und Datumsfamilien haben je einen erlaubten und abgewiesenen Prueffall`() {
        fun literal(type: String, value: Any) = mapOf("op" to "literal", "type" to type, "value" to value)
        val values = literal("LIST<BOOLEAN>", listOf(true, true, false))
        val day = attr("resource", "day")
        val date = literal("DATE", "2026-02-28")
        val families = listOf(
            Triple(op("eq", op("size", op("distinct", values)), attr("resource", "level")), mapOf("level" to "2"), mapOf("level" to "1")),
            Triple(op("eq", op("isEmpty", attr("resource", "tags")), bool(true)), mapOf("tags" to emptyList<String>()), mapOf("tags" to listOf("a"))),
            Triple(op("eq", op("dateAdd", day, integer("1"), text("MONTHS")), date), mapOf("day" to "2026-01-31"), mapOf("day" to "2026-01-15")),
            Triple(op("eq", op("dateDiff", day, date, text("MONTHS")), integer("0")), mapOf("day" to "2026-01-31"), mapOf("day" to "2026-01-01")),
            Triple(op("eq", attr("resource", "state"), literal("ENUM", "OPEN")), mapOf("state" to "OPEN"), mapOf("state" to "CLOSED")),
        )
        for ((condition, allowed, denied) in families) {
            check(model(rules = listOf(ticketRule(condition)), cases =
                listOf(ticketCase("allow", "ALLOW", allowed), ticketCase("deny", "DENY", denied)))).accepted()
        }
        val membership = op("in", attr("resource", "level"), literal("LIST<DECIMAL>", listOf("20.0")))
        check(model(rules = listOf(ticketRule(membership)), cases = listOf(
            ticketCase("allow", "ALLOW", mapOf("level" to "20")), ticketCase("deny", "DENY", mapOf("level" to "21")),
        ))).accepted()
    }

}
