package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.DecimalChoices
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import io.github.pt9912.openiam.blf.policy.GuardFixture.change
import io.github.pt9912.openiam.blf.policy.GuardFixture.document
import io.github.pt9912.openiam.blf.policy.GuardFixture.updated
import io.github.pt9912.openiam.blf.policy.GuardWorld.Companion.OWN
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Dreiwertige Auswertung der Bedingungen im Vergleich vorher und nachher (SPEC-386 Nr. 4 a)): offene Teile nach der
 * Logik der drei Werte, der Restausdruck, fehlende und unbestimmte Werte wie in SPEC-385 Nr. 3 und 4, die Vergleiche
 * nach SPEC-460 Nr. 7 und 8 und der Aufwand nach SPEC-172; [LH-FA-50] g).
 *
 * Offen sind hier die Namen `call.*`; Werte liefert [values], ein fehlender Name ist ein fehlender Wert.
 */
class MutationConditionReaderTest {
    private var steps = 0
    private val values = mutableMapOf<String, ObjectValue>()
    private val sources = HashMap<String, PseudonymSource>()
    private val reader =
        MutationConditionReader(values::get, { it.startsWith("call.") }, sources::get, emptySet()) { steps++ }

    private val open = Expr.Attr("call.flag")
    private val yes = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(true))
    private val no = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(false))
    private val unknown = MutationCondition.Fixed(UndeterminedValue)

    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())

    private fun fixed(value: Boolean) = MutationCondition.Fixed(TypedValue.Bool(value))

    private fun literal(value: String) = Expr.Literal(AttributeType.TEXT, TypedValue.Text(value))

    private fun literal(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))

    private fun decimal(value: String) = Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal(value)))

    private fun time(value: String) = Expr.DateTimeLiteral(ObjectValue.DateTime(Instant.parse(value)))

    /**
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-460 Nr. 6 und 10
     */
    @Test
    fun `bestimmte interne Sammlung und fehlende Werte bleiben verschieden`() {
        val flags = Expr.ListLiteral(ExpressionCollection(DataType.BOOLEAN, listOf(TypedValue.Bool(true))))
        val empty = Expr.ListLiteral(ExpressionCollection(DataType.BOOLEAN, emptyList()))
        assertEquals(fixed(true), reader.read(call("containsItem", flags, yes)))
        assertEquals(fixed(false), reader.read(call("containsItem", empty, yes)))
        assertEquals(MutationCondition.Fixed(null), reader.read(call("containsItem", flags, Expr.Attr("missing"))))
        assertEquals(fixed(true), reader.read(call("isEmpty", empty)))
        assertEquals(MutationCondition.Fixed(TypedValue.Integer(1)), reader.read(call("size", flags)))
        val day = Expr.DateLiteral(ObjectValue.Date(LocalDate.parse("2026-01-31")))
        assertEquals(MutationCondition.Fixed(ObjectValue.Date(LocalDate.parse("2026-02-28"))),
            reader.read(call("dateAdd", day, literal(1), literal("MONTHS"))))
    }

    /**
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `offene Restwerte behalten Elementtyp und fachlich gleiche portable Darstellung`() {
        val flagList = ExpressionCollection(DataType.BOOLEAN, listOf(TypedValue.Bool(true)))
        val expression = call("containsItem", Expr.ListLiteral(flagList), open)
        val expected = MutationCondition.Call("containsItem", listOf(
            MutationCondition.FixedCollection(flagList), MutationCondition.Open("call.flag"),
        ))
        assertEquals(expected, reader.read(expression))
        assertEquals(expected, reader.read(call("containsItem", Expr.ListLiteral(
            ExpressionCollection(DataType.BOOLEAN, listOf(TypedValue.Bool(true)))), open)))
        val empty = Expr.ListLiteral(ExpressionCollection(DataType.BOOLEAN, emptyList()))
        assertNotEquals(expected, reader.read(call("containsItem", empty, open)))

        val portable = ObjectValue.TextList(listOf("a"))
        values["tags"] = portable
        val literalList = Expr.ListLiteral(ExpressionCollection(DataType.TEXT, listOf(TypedValue.Text("a"))))
        val known = MutationCondition.Fixed(portable)
        assertEquals(MutationCondition.Call("if", listOf(MutationCondition.Open("call.flag"), known, known)),
            reader.read(call("if", open, literalList, Expr.Attr("tags"))))
        val now = Expr.Attr("call.time")
        assertEquals(MutationCondition.Call("dateAdd", listOf(MutationCondition.Open("call.time"),
            MutationCondition.Fixed(TypedValue.Integer(1)), MutationCondition.Fixed(TypedValue.Text("DAYS")))),
            reader.read(call("dateAdd", now, literal(1), literal("DAYS"))))
    }

    /**
     * L1: SPEC-386 Nr. 4 a) — `false and offen` ist falsch in beiden Reihenfolgen, `true or offen` wahr; sonst bleibt
     * der offene Teil als Rest stehen.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `offene Teile folgen der Logik der drei Werte`() {
        assertEquals(fixed(false), reader.read(call("and", no, open)))
        assertEquals(fixed(false), reader.read(call("and", open, no)))
        assertEquals(fixed(true), reader.read(call("or", open, yes)))
        assertEquals(MutationCondition.Open("call.flag"), reader.read(call("and", yes, open)))
        assertEquals(MutationCondition.Open("call.flag"), reader.read(call("or", no, open)))
    }

    /**
     * L3: SPEC-386 Nr. 4 a) mit SPEC-385 Nr. 4 — `exists`, `isNull` und `coalesce` bestimmen einen fehlenden Wert;
     * außerhalb von ihnen fehlt das Ergebnis (SPEC-460 Nr. 10 a)), und die Bedingung ist unbekannt. `exists` über eine
     * leere Liste ist falsch (SPEC-460 Nr. 10 c)), über einen unbestimmten Wert unbekannt.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-385 Nr. 4 Behandlung fehlender und unbestimmter Werte im Vergleich
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `fehlender Wert ist in exists isNull und coalesce bestimmt und sonst unbekannt`() {
        val missing = Expr.Attr("name")
        assertEquals(fixed(false), reader.read(call("exists", missing)))
        assertEquals(fixed(true), reader.read(call("isNull", missing)))
        val first = reader.read(call("coalesce", missing, literal("x")))
        assertEquals(MutationCondition.Fixed(TypedValue.Text("x")), first)
        assertEquals(MutationCondition.Fixed(null), reader.read(call("eq", missing, literal("x"))))
        values["codes"] = ObjectValue.TextList(emptyList())
        assertEquals(fixed(false), reader.read(call("exists", Expr.Attr("codes"))))
        values["name"] = UndeterminedValue
        assertEquals(unknown, reader.read(call("exists", missing)))
    }

    /**
     * L5: SPEC-460 Nr. 8 — Text vergleicht Codepunkte: U+FFFF liegt vor U+1F600, obwohl seine UTF-16-Einheit größer ist
     * als das erste Surrogat von U+1F600.
     *
     * @spec SPEC-460 Nr. 8
     */
    @Test
    fun `Ordnung von Text vergleicht Codepunkte`() {
        assertEquals(fixed(true), reader.read(call("lt", literal("￿"), literal("😀"))))
        assertEquals(fixed(false), reader.read(call("ge", literal("￿"), literal("😀"))))
        assertEquals(fixed(true), reader.read(call("ne", literal("a"), literal("b"))))
    }

    /**
     * L5: SPEC-460 Nr. 7 und `AGENTS.md` §3.9 — Dezimalzahlen gleichen sich bei zwei Kodierungen desselben Werts, ganze
     * Zahlen vergleichen ihren Zahlenwert. SPEC-460 Nr. 6 mit SPEC-001 — `lt` bis `ge` vergleichen zwei `DATETIME`, und
     * ein `DATETIME` ist ein UTC-Zeitpunkt: der frühere liegt vor dem späteren. Je Grenze gleich und eins daneben.
     *
     * @spec SPEC-460 Nr. 6 und 7
     */
    @Test
    fun `Zahlen und Zeitpunkte vergleichen ihren Wert`() {
        assertEquals(fixed(true), reader.read(call("eq", decimal("1.0"), decimal("1.00"))))
        assertEquals(fixed(true), reader.read(call("le", decimal("1.0"), decimal("1.00"))))
        assertEquals(fixed(false), reader.read(call("lt", decimal("1.0"), decimal("1.00"))))
        assertEquals(fixed(true), reader.read(call("gt", literal(4), literal(3))))
        assertEquals(fixed(false), reader.read(call("gt", literal(3), literal(3))))
        assertEquals(fixed(true), reader.read(call("ge", literal(3), literal(3))))
        val early = time("2026-01-01T00:00:00Z")
        val late = time("2026-01-01T00:00:01Z")
        assertEquals(fixed(true), reader.read(call("lt", early, late)))
        assertEquals(fixed(false), reader.read(call("lt", late, late)))
        assertEquals(fixed(true), reader.read(call("not", call("lt", late, early))))
    }

    /**
     * L6: SPEC-172 — jeder ausgewertete Ausdrucksknoten zählt einen Schritt, `containsItem` zusätzlich einen je
     * verarbeitetem Element: drei Knoten und drei Elemente.
     *
     * @spec SPEC-172 Zählung der Knoten und Sammlungselemente
     */
    @Test
    fun `containsItem zaehlt je Element einen Schritt`() {
        values["codes"] = ObjectValue.TextList(listOf("a", "b", "c"))
        assertEquals(fixed(false), reader.read(call("containsItem", Expr.Attr("codes"), literal("x"))))
        assertEquals(6, steps)
    }

    /**
     * A5: SPEC-386 Nr. 4 a) mit SPEC-460 Nr. 10 — `if` mit offener Bedingung bleibt als Restausdruck stehen; ein
     * fehlender Zweig macht `if` fehlend, bestimmt wie mit offener Bedingung, und `isNull` darüber ist wahr. Bestimmt
     * wählt `if` den Zweig nach der Bedingung.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-460 Nr. 10 a)
     */
    @Test
    fun `if bleibt mit offener Bedingung stehen und ist mit fehlendem Zweig fehlend`() {
        val a = literal("a")
        val b = literal("b")
        val residue = MutationCondition.Call(
            "if",
            listOf(MutationCondition.Open("call.flag"), MutationCondition.Fixed(TypedValue.Text("a")),
                MutationCondition.Fixed(TypedValue.Text("b"))),
        )
        assertEquals(residue, reader.read(call("if", open, a, b)))
        assertEquals(MutationCondition.Fixed(TypedValue.Text("b")), reader.read(call("if", no, a, b)))
        val missing = Expr.Attr("name")
        assertEquals(MutationCondition.Fixed(null), reader.read(call("if", yes, a, missing)))
        assertEquals(MutationCondition.Fixed(null), reader.read(call("if", open, a, missing)))
        assertEquals(fixed(true), reader.read(call("isNull", call("if", no, a, missing))))
    }

    /**
     * Z4 im Leser: Ein bestimmter Aufruf `if` aus `decimalChoices` ergibt den gewählten `INTEGER`-Zweig als `DECIMAL`
     * desselben Zahlenwerts. Mit offener Bedingung bleibt `if` mit seinen Argumenten stehen, jedes mit dem Typ seines
     * eigenen Ausdrucks.
     *
     * @spec SPEC-386 Nr. 4 a) Typ eines Zahlenwerts im Restausdruck
     * @spec SPEC-460 Nr. 5 Umwandlung bei if
     */
    @Test
    fun `bestimmtes if vom Typ DECIMAL liefert DECIMAL und offenes behaelt seine Zweige`() {
        val chosen = call("if", yes, literal(1), decimal("1.5"))
        val residue = call("if", open, literal(1), decimal("1.5"))
        val choices = DecimalChoices.set().apply {
            add(chosen)
            add(residue)
        }
        val typed = MutationConditionReader(values::get, { it.startsWith("call.") }, sources::get, choices) { steps++ }
        assertEquals(MutationCondition.Fixed(ObjectValue.Decimal(BigDecimal.ONE)), typed.read(chosen))
        val branches = listOf(
            MutationCondition.Open("call.flag"), MutationCondition.Fixed(TypedValue.Integer(1)),
            MutationCondition.Fixed(ObjectValue.Decimal(BigDecimal("1.5"))),
        )
        assertEquals(MutationCondition.Call("if", branches), typed.read(residue))
    }

    /**
     * Z4 im Vergleich: Ein Verbot hält einen Zahlenwert neben einem offenen Teil im Restausdruck. Er stammt aus `if`
     * mit den Zweigen `1` und `1.0`; die Änderung des Namens wählt vorher den Zweig `INTEGER` und nachher den Zweig
     * `DECIMAL`. Beide Werte tragen den Typ des Knotens, `DECIMAL` 1, der Restausdruck ist gleich, und die Änderung ist
     * kein Vorteil. Mit den Zweigen `1` und `2` ändert sich der Wert, und das Verbot ist nachher nicht mehr sicher.
     *
     * @spec SPEC-386 Nr. 4 a) Typ eines Zahlenwerts im Restausdruck
     * @spec SPEC-460 Nr. 5 Umwandlung bei if
     */
    @Test
    fun `gewaehlter Zweig traegt im Restausdruck den Typ des Knotens`() {
        val permitted = op("containsItem", attr("call", "permissions"), text("x"))
        val prohibition = { other: Map<String, Any> ->
            val chosen = op("if", op("eq", attr("resource", "name"), text("b")), integer("1"), other)
            rule("deny_number", "object.read", effect = "PROHIBITION") + mapOf(
                "path" to ownerPath,
                "condition" to op("eq", op("if", permitted, chosen, integer("2")), integer("1")),
            )
        }
        val renamed = renaming("b", "c")
        val equalOther = ownedWorld(prohibition(ModelFixture.decimal("1.0")))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), equalOther.check(renamed, OWN))
        assertEquals(reject, ownedWorld(prohibition(integer("2"))).check(renamed, OWN))
    }

    /**
     * Z3 in der Auswahl der Verbote: Der Teil über `subject.*` rechnet `add` über `coalesce(subject.level, 1.5)` mit
     * dem größten `INTEGER`; der gewählte Wert ist ein `DECIMAL`, die Summe liegt über 64 Bit, und das Verbot zählt.
     * Sein Teil über den Namen ändert den Restausdruck, die Änderung ist ein Vorteil.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `Verbot ueber subject rechnet mit dem gewaehlten INTEGER-Wert als DECIMAL`() {
        val level = op("coalesce", attr("subject", "level"), ModelFixture.decimal("1.5"))
        val sized = rule("deny_sized", "object.read", effect = "PROHIBITION") + mapOf(
            "path" to ownerPath,
            "condition" to op("and", op("gt", op("add", level, integer("1")), integer("0")),
                op("containsItem", attr("call", "permissions"), attr("resource", "name"))),
        )
        val state = DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY)
            .put("identity", IDENTITY, "level" to TypedValue.Integer(Long.MAX_VALUE))
        assertEquals(reject, GuardWorld(listOf(sized), state).check(renaming("b", "c"), OWN))
    }

    /**
     * A5: SPEC-386 Nr. 4 a) mit SPEC-460 Nr. 10 c) — ein pseudonymisierter Wert ist unter `exists` vorhanden und unter
     * `isNull` nicht fehlend; ohne Herkunft aus einem Objekt der Sicht ist `eq` zweier solcher Werte unbekannt, gegen
     * einen Text ebenso.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-460 Nr. 10 c)
     */
    @Test
    fun `pseudonymisierter Wert ist im Vergleich vorhanden und ohne Herkunft unbekannt`() {
        values["secret"] = PseudonymizedValue("D1.k1.a")
        val secret = Expr.Attr("secret")
        assertEquals(fixed(true), reader.read(call("exists", secret)))
        assertEquals(fixed(false), reader.read(call("isNull", secret)))
        assertEquals(unknown, reader.read(call("eq", secret, secret)))
        assertEquals(unknown, reader.read(call("eq", secret, literal("D1.k1.a"))))
    }

    private fun d1(key: String, tag: String) = PseudonymizedValue("D1.$key.$tag")

    private fun forms(vararg pairs: Pair<String, String>) =
        PseudonymSource.Stored { pairs.map { (key, tag) -> EqualityForm(key, "D1.$key.$tag") } }

    /** Liest `eq` und `ne` von `left` und `right` mit den Werten und Herkünften des Falls. */
    private fun compared(
        left: PseudonymizedValue, leftSource: PseudonymSource?,
        right: PseudonymizedValue, rightSource: PseudonymSource?,
    ): Pair<MutationCondition, MutationCondition> {
        values["left"] = left
        values["right"] = right
        sources.clear()
        leftSource?.let { sources["left"] = it }
        rightSource?.let { sources["right"] = it }
        val (l, r) = Expr.Attr("left") to Expr.Attr("right")
        return reader.read(call("eq", l, r)) to reader.read(call("ne", l, r))
    }

    /**
     * P1 bis P4 im Vergleich vorher und nachher: Beide Werte bestimmt, mit den Formen ihrer Herkunft. Gemeinsame Form
     * gleich, verschiedene Form unter gemeinsamem Schlüssel ungleich, ohne gemeinsamen Schlüssel, `D1` neben `T1` und
     * ohne Herkunft unbekannt, `T1` nach der Form.
     *
     * @spec SPEC-386 Nr. 4 a) pseudonymisierte Werte nach SPEC-385 Nr. 4 a)
     * @spec SPEC-385 Nr. 4 a)
     */
    @Test
    fun `bestimmte pseudonymisierte Werte vergleicht der Leser nach ihren Formen`() {
        val equal = fixed(true) to fixed(false)
        val unequal = fixed(false) to fixed(true)
        val undetermined = unknown to unknown
        assertEquals(equal, compared(d1("k1", "a"), forms("k1" to "a"), d1("k2", "b"), forms("k1" to "a", "k2" to "b")))
        assertEquals(unequal, compared(d1("k1", "a"), forms("k1" to "a"), d1("k1", "c"), forms("k1" to "c")))
        assertEquals(undetermined, compared(d1("k1", "a"), forms("k1" to "a"), d1("k2", "a"), forms("k2" to "a")))
        assertEquals(undetermined, compared(d1("k1", "a"), forms("k1" to "a"), PseudonymizedValue("T1.t"), forms()))
        assertEquals(undetermined, compared(d1("k1", "a"), null, d1("k1", "a"), forms("k1" to "a")))
        val token = PseudonymizedValue("T1.t")
        assertEquals(equal, compared(token, forms(), token, forms()))
        assertEquals(unequal, compared(token, forms(), PseudonymizedValue("T1.u"), forms()))
    }

    /**
     * P7w im Leser: Fehlen nachher die Formen eines gesetzten Werts (`Pending`), ist der Vergleich offen; er bleibt
     * als Aufruf mit beiden Werten stehen und ist möglich, nicht sicher.
     *
     * @spec SPEC-386 Nr. 4 a) fehlende Formen nachher machen den Vergleich offen
     */
    @Test
    fun `fehlende Formen nachher machen den Vergleich offen`() {
        val (eq, ne) = compared(d1("k2", "b"), PseudonymSource.Pending, d1("k1", "a"), forms("k1" to "a"))
        for (condition in listOf(eq, ne)) {
            assertTrue(condition is MutationCondition.Call, "$condition")
            assertTrue(condition.possible(false) && !condition.certain(false), "$condition")
        }
    }

    /**
     * P7 (ii) und (iii) im Leser: Ein pseudonymisierter Wert in `eq` neben einem offenen Teil bleibt mit seinen Formen
     * im Restausdruck. Zwei Restausdrücke sind gleich, wenn SPEC-385 Nr. 4 a) ihre Werte gleich nennt: gleicher
     * Klartext unter verschiedenen Schlüsseln mit gemeinsamer Gleichheitsform; ein anderer Klartext ist ein anderer
     * Restausdruck.
     *
     * @spec SPEC-386 Nr. 4 a) pseudonymisierter Wert neben offenem Teil
     */
    @Test
    fun `pseudonymisierter Wert neben offenem Teil bleibt im Restausdruck`() {
        val condition = call("eq", Expr.Attr("call.secret"), Expr.Attr("secret"))
        fun residue(value: PseudonymizedValue, source: PseudonymSource): MutationCondition {
            values["secret"] = value
            sources["secret"] = source
            return reader.read(condition)
        }
        val before = residue(d1("k1", "y"), forms("k1" to "y"))
        assertTrue(before is MutationCondition.Call && before.args[1] is MutationCondition.Pseudonym, "$before")
        assertEquals(before, residue(d1("k2", "z"), forms("k1" to "y", "k2" to "z")))
        assertNotEquals(before, residue(d1("k1", "x"), forms("k1" to "x")))
        assertNotEquals(before, residue(d1("k2", "z"), forms("k2" to "z")))
    }

    private val ownerPath = listOf(step("document_owner"))
    private val reject = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, guardModel)

    private fun ownedWorld(rule: Map<String, Any>) =
        GuardWorld(listOf(rule), DecisionFixture.state().link("document_owner", DOCUMENT, IDENTITY))

    private fun renaming(from: String, to: String) = change(
        listOf(updated(document("name" to TypedValue.Text(from)), document("name" to TypedValue.Text(to)))),
    )

    /**
     * L2: SPEC-386 Nr. 4 a) — ein Verbot mit `call.permissions` bleibt vorher und nachher offen. Ist der Restausdruck
     * gleich, ist es kein Vorteil; hängt er am geänderten Wert, ist er ein anderer, und das Verbot ist nachher nicht
     * mehr sicher.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `gleicher Restausdruck ist kein Vorteil und ein geaenderter einer`() {
        val permissions = attr("call", "permissions")
        val same = rule("deny_same", "object.read", effect = "PROHIBITION") + mapOf(
            "path" to ownerPath,
            "condition" to op("or", op("containsItem", permissions, text("x")),
                op("eq", attr("resource", "name"), text("a"))),
        )
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), ownedWorld(same).check(renaming("b", "c"), OWN))
        val moved = rule("deny_moved", "object.read", effect = "PROHIBITION") + mapOf(
            "path" to ownerPath, "condition" to op("containsItem", permissions, attr("resource", "name")),
        )
        assertEquals(reject, ownedWorld(moved).check(renaming("b", "c"), OWN))
    }

    /**
     * L4: SPEC-386 Nr. 4 a) — bei einem Verbot zählt unbekannt als sicher: Trifft es vorher über einen fehlenden Wert
     * zu und nachher nicht, ist es ein Vorteil. Eine Erlaubnis, die nachher unbekannt ist, ist nicht möglich.
     *
     * @spec SPEC-386 Nr. 4 a)
     */
    @Test
    fun `unbekannt ist im Verbot sicher und in der Erlaubnis nicht moeglich`() {
        val ranked = { effect: String ->
            rule("rank_rule", "object.read", effect = effect) + mapOf(
                "permission" to PERMISSION, "path" to ownerPath,
                "condition" to op("eq", attr("resource", "rank"), integer("1")),
            )
        }
        val setting = change(listOf(updated(document(), document("rank" to TypedValue.Integer(2)))))
        val clearing = change(listOf(updated(document("rank" to TypedValue.Integer(2)), document())))
        assertEquals(reject, ownedWorld(ranked("PROHIBITION")).check(setting, OWN))
        assertEquals(RightsCheck.Allow(setOf(0), guardModel), ownedWorld(ranked("ALLOWANCE")).check(clearing, OWN))
    }
}
