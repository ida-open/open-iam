package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.time
import io.github.pt9912.openiam.blf.policy.ModelFixture.typed
import io.github.pt9912.openiam.blf.policy.ModelFixture.uuid
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import org.junit.jupiter.api.Test

/**
 * Typprüfung der Bedingung eines Modells für `if`, das Literal `UUID`, Attribute der Typen `UUID`, `DATE`, `ENUM` und
 * `LIST<TEXT>`, `containsItem` über Listen aus Zahlen und pseudonymisierte Attribute (SPEC-460 Nr. 4 bis 6,
 * SPEC-186 Nr. 5); ein Verstoß nennt die Regel und den Feldpfad seines Knotens (SPEC-387 Nr. 9 b) (1)).
 * [LH-FA-50] und [LH-FA-33] Boundary (Regeln).
 *
 * Sammlungs- und Datumstypen mit konkreter Wertsemantik belegt [ModelExpressionValuesTest].
 * Die Kennungen trägt jeder Fall selbst.
 */
class ModelExpressionTypesTest {
    private val node = "$RULE.condition"
    private val flag = attr("resource", "flag")
    private val label = attr("resource", "label")
    private val level = attr("resource", "level")
    private val ref = attr("resource", "ref")
    private val day = attr("resource", "day")
    private val due = attr("resource", "due")
    private val state = attr("resource", "state")
    private val tags = attr("resource", "tags")
    private val secret = attr("resource", "secret")
    private val someId = "00000000-0000-4000-8000-0000000000aa"

    private fun ticketRule(condition: Map<String, Any>, typeId: String = "ticket") =
        rule("bad", "object.read", resource = typed(typeId)) + ("condition" to condition)

    private fun checked(condition: Map<String, Any>, typeId: String = "ticket"): ModelCheckReport =
        check(model(rules = listOf(readRule(), ticketRule(condition, typeId))))

    /** Jede Bedingung in [conditions] wird angenommen; der Name nennt den Fall im Fehler. */
    private fun allAccepted(conditions: Map<String, Map<String, Any>>, typeId: String = "ticket") {
        for ((name, condition) in conditions) {
            runCatching { checked(condition, typeId).accepted() }.onFailure { throw AssertionError(name, it) }
        }
    }

    /** Jede Bedingung in [cases] ist genau ein Verstoß an ihrem Feldpfad mit der Regel. */
    private fun allRejected(cases: Map<String, Pair<Map<String, Any>, String>>) {
        for ((name, case) in cases) {
            val (condition, path) = case
            runCatching { checked(condition).rejected(path, "bad") }.onFailure { throw AssertionError(name, it) }
        }
    }

    /** @spec SPEC-460 Nr. 4, 5, 6 und 9 */
    @Test
    fun `neue Typen und Einheiten werden an der Bedingung geprueft`() {
        fun literal(type: String, value: Any) = mapOf("op" to "literal", "type" to type, "value" to value)
        val list = literal("LIST<DATE>", listOf("2026-02-28"))
        val states = literal("LIST<ENUM>", listOf("OPEN"))
        allAccepted(mapOf(
            "Datum in Sammlung" to op("in", day, list),
            "Deduplikation mit Typ" to op("containsItem", op("distinct", list), day),
            "Enum in seiner Domäne" to op("in", state, states),
            "Datum" to op("eq", op("dateAdd", day, integer("1"), text("MONTHS")), due),
            "Datumdiff" to op("eq", op("dateDiff", day, due, text("DAYS")), integer("1")),
        ))
        allRejected(mapOf(
            "falscher Elementtyp" to (op("containsItem", list, label) to node),
            "fremde Konstante" to (op("in", state, literal("LIST<ENUM>", listOf("FOREIGN"))) to node),
            "unzulässige Einheit" to (op("eq", op("dateAdd", day, integer("1"), text("HOURS")), due) to "$node.args[0]"),
            "berechnete Einheit" to (op("eq", op("dateAdd", day, integer("1"), label), due) to "$node.args[0]"),
            "falsche Sammlung" to (op("isEmpty", label) to node),
        ))
    }

    /**
     * T1, T2 (Z1): `if` verlangt eine boolesche Bedingung und zwei Zweige desselben Typs; sein Typ ist der der Zweige.
     * Zweige `INTEGER` und `DECIMAL` in beiden Reihenfolgen passen zueinander, und der Typ ist `DECIMAL`: `substring`
     * nimmt ihn als Beginn nicht an, den Typ `INTEGER` zweier ganzer Zweige schon. Eine Bedingung außerhalb von
     * `BOOLEAN` und ungleiche Zweige wie `INTEGER` und `TEXT` sind ein Verstoß am Knoten von `if`, nicht an einem
     * Argument. `if` steht in der Bedingung eines Modells.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei if
     * @spec SPEC-460 Nr. 6 if
     * @spec SPEC-186 Nr. 3 und 7
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `if verlangt boolesche Bedingung und Zweige desselben Typs`() {
        val mixed = op("if", flag, level, decimal("1.5"))
        val swapped = op("if", flag, decimal("1.5"), level)
        allAccepted(
            mapOf(
                "BOOLEAN" to op("if", flag, bool(true), bool(false)),
                "TEXT" to op("eq", op("if", flag, label, text("b")), text("a")),
                "INTEGER" to op("lt", op("if", flag, level, integer("1")), integer("2")),
                "INTEGER als Beginn" to op("eq", op("substring", label, op("if", flag, level, integer("1"))), label),
                "Zweige INTEGER und DECIMAL" to op("eq", mixed, integer("1")),
                "Zweige DECIMAL und INTEGER" to op("lt", swapped, integer("2")),
            ),
        )
        allRejected(
            mapOf(
                "Bedingung TEXT" to
                    (op("eq", op("if", label, text("a"), text("b")), text("a")) to "$node.args[0]"),
                "Zweige TEXT und INTEGER" to
                    (op("eq", op("if", flag, text("a"), integer("1")), text("a")) to "$node.args[0]"),
                "Zweige INTEGER und TEXT" to
                    (op("eq", op("if", flag, integer("1"), text("a")), text("a")) to "$node.args[0]"),
                "INTEGER und DECIMAL als Beginn" to
                    (op("eq", op("substring", label, mixed), label) to "$node.args[0]"),
                "DECIMAL und INTEGER als Beginn" to
                    (op("eq", op("substring", label, swapped), label) to "$node.args[0]"),
            ),
        )
    }

    /**
     * T2b (Z2, Z3): `coalesce` nimmt `INTEGER` und `DECIMAL` gemischt an, in jeder Stellung und mit mehr als zwei
     * Argumenten, und hat dann den Typ `DECIMAL`; `INTEGER` und `TEXT` ist ein Verstoß am Knoten von `coalesce`. Das
     * Ergebnis von `if` und `coalesce` steht unter `eq` und `lt` neben `INTEGER` und `DECIMAL`, und `add` darüber hat
     * den Typ `DECIMAL`: `substring` nimmt ihn als Beginn nicht an.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     * @spec SPEC-460 Nr. 6 coalesce, add
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `coalesce und Rechnung mischen INTEGER und DECIMAL`() {
        val mixed = op("coalesce", level, decimal("1.5"))
        val chosen = op("if", flag, level, decimal("1.5"))
        allAccepted(
            mapOf(
                "INTEGER, DECIMAL" to op("eq", mixed, integer("1")),
                "DECIMAL, INTEGER, INTEGER" to
                    op("eq", op("coalesce", decimal("1.5"), level, integer("2")), decimal("1")),
                "INTEGER, INTEGER als Beginn" to
                    op("eq", op("substring", label, op("coalesce", level, integer("2"))), label),
                "if unter eq mit DECIMAL" to op("eq", chosen, decimal("1.0")),
                "coalesce unter lt mit INTEGER" to op("lt", mixed, integer("2")),
                "add als Zahl" to op("gt", op("add", chosen, integer("1")), integer("0")),
            ),
        )
        allRejected(
            mapOf(
                "INTEGER und TEXT" to (op("eq", op("coalesce", level, text("a")), text("a")) to "$node.args[0]"),
                "coalesce als Beginn" to (op("eq", op("substring", label, mixed), label) to "$node.args[0]"),
                "add als Beginn" to
                    (op("eq", op("substring", label, op("add", chosen, integer("1"))), label) to "$node.args[0]"),
            ),
        )
    }

    /**
     * T3, T4: Das Literal `UUID` und ein Attribut `UUID` vergleichen sich unter `eq`; `DATE` ordnet sich gegen `DATE`.
     * `UUID` gegen `TEXT`, `UUID` unter `lt` und `DATE` gegen `DATETIME` sind Verstöße am Knoten.
     *
     * @spec SPEC-460 Nr. 5 und 6
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `UUID und DATE vergleichen sich nur mit ihrem Typ`() {
        allAccepted(
            mapOf(
                "UUID gegen Literal" to op("eq", ref, uuid(someId)),
                "UUID gegen UUID" to op("ne", ref, attr("resource", "origin")),
                "DATE unter eq" to op("eq", day, due),
                "DATE unter lt" to op("lt", day, due),
            ),
        )
        allRejected(
            mapOf(
                "UUID gegen TEXT" to (op("eq", ref, text(someId)) to node),
                "UUID unter lt" to (op("lt", ref, uuid(someId)) to node),
                "DATE gegen DATETIME" to (op("eq", day, time("2026-01-01T00:00:00Z")) to node),
                "DATE unter ge gegen DATETIME" to (op("ge", day, time("2026-01-01T00:00:00Z")) to node),
            ),
        )
    }

    /**
     * T5: Ein `ENUM` vergleicht sich allein mit demselben Attribut; ein anderes `ENUM` mit derselben Werteliste, `TEXT`
     * und `lt` sind Verstöße am Knoten.
     *
     * Eine Konstante der Werteliste als Literal `ENUM` passt zum Attribut; ein Literal `TEXT` ist keine.
     *
     * @spec SPEC-460 Nr. 5 und 6
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `ENUM vergleicht sich allein mit demselben Attribut`() {
        allAccepted(mapOf("dasselbe Attribut" to op("eq", state, state)))
        allRejected(
            mapOf(
                "anderes ENUM" to (op("eq", state, attr("resource", "phase")) to node),
                "TEXT" to (op("eq", state, text("OPEN")) to node),
                "lt" to (op("lt", state, state) to node),
            ),
        )
    }

    /**
     * T6, T7: `containsItem` sucht `TEXT` in einer Liste aus `TEXT` und eine Zahl jeden Typs in einer Liste aus
     * Zahlen. Eine Zahl in einer Liste aus `TEXT`, `TEXT` in einer Liste aus Zahlen und eine Liste unter `eq` sind
     * Verstöße am Knoten.
     *
     * @spec SPEC-460 Nr. 5 und 6
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `containsItem verlangt ein Element vom Typ der Liste`() {
        allAccepted(
            mapOf(
                "LIST<TEXT> mit TEXT" to op("containsItem", tags, text("a")),
                "LIST<INTEGER> mit DECIMAL" to op("containsItem", attr("resource", "codes"), decimal("1.5")),
                "LIST<DECIMAL> mit INTEGER" to op("containsItem", attr("resource", "rates"), integer("1")),
                "exists über LIST<TEXT>" to op("exists", tags),
            ),
        )
        allRejected(
            mapOf(
                "LIST<TEXT> mit INTEGER" to (op("containsItem", tags, integer("1")) to node),
                "LIST<TEXT> unter eq" to (op("eq", tags, tags) to node),
                "LIST<INTEGER> mit TEXT" to (op("containsItem", attr("resource", "codes"), text("1")) to node),
            ),
        )
    }

    /**
     * T10: Eine Textfunktion mit einem Argument falschen Typs ist ein Verstoß an ihrem Knoten, nicht am Argument; eine
     * falsche Zahl von Argumenten weist schon das Lesen der Form am Feld `args` ab. Eine Rechenfunktion nennt dagegen
     * das Argument.
     *
     * @spec SPEC-387 Nr. 9 b) (1)
     * @spec SPEC-460 Nr. 2 und 6
     */
    @Test
    fun `Textfunktion nennt bei falschem Argumenttyp ihren Knoten`() {
        val inner = "$node.args[0]"
        allRejected(
            mapOf(
                "concat mit INTEGER" to (op("eq", op("concat", label, level), text("a")) to inner),
                "lower mit INTEGER" to (op("eq", op("lower", level), text("a")) to inner),
                "length mit LIST" to (op("eq", op("length", tags), integer("1")) to inner),
                "startsWith mit BOOLEAN" to (op("startsWith", label, flag) to node),
                "lower mit zwei Argumenten" to (op("eq", op("lower", label, label), text("a")) to "$inner.args"),
                "add mit TEXT" to (op("eq", op("add", level, label), integer("1")) to "$inner.args[1]"),
            ),
        )
    }

    /**
     * T8: Ein pseudonymisiertes Attribut steht unter `exists`, `isNull` und in `eq` bzw. `ne` mit demselben Attribut,
     * auch `subject.*` gegen `resource.*` desselben Typs.
     *
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `pseudonymisiertes Attribut unter exists isNull und gegen dasselbe Attribut`() {
        allAccepted(
            mapOf(
                "exists" to op("exists", secret),
                "isNull" to op("isNull", secret),
                "eq" to op("eq", secret, secret),
                "ne" to op("ne", secret, secret),
            ),
        )
        allAccepted(
            mapOf("subject gegen resource" to op("eq", attr("subject", "alias"), attr("resource", "alias"))),
            typeId = "identity",
        )
    }

    /**
     * T9: Ein pseudonymisiertes Attribut gegen ein Literal, in `concat`, in `if` und in `coalesce` ist ein Verstoß an
     * seinem Argument; gegen ein anderes pseudonymisiertes Attribut ist jedes der beiden einer.
     *
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `pseudonymisiertes Attribut an anderer Stelle ist ein Verstoss am Argument`() {
        val inner = "$node.args[0]"
        allRejected(
            mapOf(
                "gegen Literal" to (op("ne", secret, text("x")) to "$node.args[0]"),
                "concat" to (op("eq", op("concat", text("a"), secret), text("x")) to "$inner.args[1]"),
                "if" to (op("eq", op("if", flag, secret, text("x")), text("x")) to "$inner.args[1]"),
                "coalesce" to (op("eq", op("coalesce", secret, text("x")), text("x")) to "$inner.args[0]"),
                "Bedingung von if" to (op("if", secret, bool(true), bool(false)) to "$node.args[0]"),
            ),
        )
        checked(op("eq", secret, attr("resource", "token")))
            .rejected(violation("$node.args[0]", "bad"), violation("$node.args[1]", "bad"))
    }
}
