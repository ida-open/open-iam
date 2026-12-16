package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.State
import io.github.pt9912.openiam.blf.policy.DecisionFixture.call
import io.github.pt9912.openiam.blf.policy.DecisionFixture.decide
import io.github.pt9912.openiam.blf.policy.DecisionFixture.model
import io.github.pt9912.openiam.blf.policy.DecisionFixture.request
import io.github.pt9912.openiam.blf.policy.DecisionFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.bool
import io.github.pt9912.openiam.blf.policy.ModelFixture.decimal
import io.github.pt9912.openiam.blf.policy.ModelFixture.integer
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Matrix der Argumente einer Bedingung nach SPEC-460 Nr. 10 a) bis d), SPEC-340 Nr. 7 b) und SPEC-385 Nr. 2, 4
 * und 6 ([LH-FA-50] b) und g)): je Funktion und Argumentstelle der Wert der Bedingung, wenn das Argument vorhanden ist,
 * fehlt, unbestimmt ist oder an einem Auswertungsfehler scheitert.
 *
 * Der Wert einer Bedingung ist aus zwei Modellen abgelesen: Eine Erlaubnis allein mit ihr trifft bei `wahr` zu, ein
 * Verbot neben `read_all` bei `falsch` nicht; `unbekannt` verweigert in beiden (SPEC-385 Nr. 4). `FAILED` steht für
 * `FAILED` mit `POLICY_UNAVAILABLE`. Das Argument ist `div(amount, d)` über das `DECIMAL`-Attribut `amount` mit dem
 * Wert 4: Mit `d` = 1 liefert es 4, mit `d` = 0 scheitert es an der Division durch null (SPEC-460 Nr. 7 a)); der Stand
 * „vorhanden“ ist die Kontrolle ohne Fehler. Eine Funktion mit Zahlenergebnis steht unter `isNull`, damit ein fehlendes
 * Ergebnis (`wahr`) von einem unbekannten unterscheidbar ist.
 *
 * Die Paarmatrix setzt zwei Argumente in alle 16 Paare der Stände; die Erwartung bildet die Rangfolge Fehler vor
 * unbestimmt vor fehlt (SPEC-460 Nr. 10 b), SPEC-385 Nr. 2, SPEC-340 Nr. 7 b)), die Gruppe trägt allein den Wert bei
 * „vorhanden“ und „fehlt“ (SPEC-460 Nr. 10 a) und c)).
 *
 * Grenze: Funktionen, die der Leser nicht annimmt, sind nicht geprüft; den Fehler eines `attr`-Knotens am Größenlimit
 * belegt [ModelPathDecisionTest].
 */
class ModelConditionMatrixTest {
    private val readAll = rule("read_all", "object.read")
    private val amount = attr("resource", "amount")
    private val rank = attr("resource", "rank")
    private val name = attr("resource", "name")
    private val four = decimal("4")

    /** Zahl 4 mit `d` = 1, Auswertungsfehler mit `d` = 0. */
    private fun number(d: String) = op("div", amount, decimal(d))

    /** Wahr mit `d` = 1, Auswertungsfehler mit `d` = 0. */
    private fun truth(d: String) = op("eq", number(d), four)

    /** Fehlt, weil `rank` nicht gesetzt ist; `DECIMAL` wie [number]. */
    private val absentNumber = op("add", rank, decimal("0"))

    /** Unbekannt, weil `rank` nicht gesetzt ist. */
    private val absentTruth = op("eq", rank, integer("1"))

    private fun isNull(arg: Map<String, Any>) = op("isNull", arg)

    private fun cell(label: String, condition: (String) -> Map<String, Any>) = label to condition

    private fun document(vararg values: Pair<String, ObjectValue>) =
        state().put("document", DOCUMENT, "name" to TypedValue.Text("4"), *values)

    private val present = document("amount" to ObjectValue.Decimal(BigDecimal("4")))
    private val absent = document()
    private val undetermined = document("amount" to UndeterminedValue)

    private fun valueOf(condition: Map<String, Any>, state: State, request: PolicyRequest = request()): String {
        val allowance = decide(model(rule("allow_if", "object.read") + ("condition" to condition)), request,
            state.view())
        if (allowance.outcome == Outcome.FAILED) {
            val failed = PolicyDecision(Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
            return if (allowance.copy(model = null) == failed) "FAILED" else "FAILED ${allowance.code}"
        }
        val prohibition = rule("deny_if", "object.read", effect = "PROHIBITION") + ("condition" to condition)
        val denied = decide(model(readAll, prohibition), request, state.view()).outcome
        return when {
            allowance.outcome == Outcome.ALLOW -> "wahr"
            denied == Outcome.ALLOW -> "falsch"
            else -> "unbekannt"
        }
    }

    /** Wert der Bedingung an den Ständen vorhanden, fehlt, unbestimmt und Fehler im Argument. */
    private fun row(condition: (String) -> Map<String, Any>) = listOf(
        valueOf(condition("1"), present),
        valueOf(condition("1"), absent),
        valueOf(condition("1"), undetermined),
        valueOf(condition("0"), present),
    )

    private fun check(rows: List<Pair<String, (String) -> Map<String, Any>>>, expected: List<String>) =
        rows.forEach { (label, condition) -> assertEquals(expected, row(condition), label) }

    /** @spec SPEC-460 Nr. 6 und Nr. 8 */
    @Test
    fun `Textoperationen in Bedingungen lesen Codepunkte und literale Teiltexte`() {
        val value = text("A😀.B")
        val checks = listOf(
            op("eq", op("length", value), integer("4")),
            op("eq", op("substring", value, integer("1"), integer("2")), text("😀")),
            op("contains", value, text("😀.")),
            op("startsWith", value, text("A😀")),
            op("endsWith", value, text(".B")),
            op("lt", text("\uE000"), text("😀")),
        )
        for (condition in checks) assertEquals("wahr", valueOf(condition, present))
    }

    /** @spec SPEC-460 Nr. 6 und Nr. 8 */
    @Test
    fun `Textoperationen in Bedingungen liefern kanonischen und literal ersetzten Text`() {
        val checks = listOf(
            op("eq", op("replaceLiteral", text("a.a."), text("."), text("\$")), text("a\$a\$")),
            op("eq", op("toText", decimal("1.250")), text("1.25")),
            op("eq", op("upper", op("trim", text("\u0085Straße\u00A0"))), text("STRASSE")),
            op("eq", op("lower", op("concat", text("I"), text("D"))), text("id")),
        )
        for (condition in checks) assertEquals("wahr", valueOf(condition, present))
    }

    /**
     * SPEC-460 Nr. 10 a), b) und e), SPEC-340 Nr. 7 b), SPEC-385 Nr. 4: Logik und Vergleich an jeder Stelle.
     * Ein fehlendes Argument macht die Bedingung unbekannt, auch hinter dem Glied, das `and` (falsch) oder `or` (wahr)
     * schon entscheidet, und unter `not`; ein unbestimmtes ebenso; ein Fehler ergibt `FAILED`.
     *
     * @spec SPEC-460 Nr. 10 a), b) und e)
     * @spec SPEC-340 Nr. 7 b)
     * @spec SPEC-385 Nr. 4
     * @spec LH-FA-50 c) fehlender Bedingungswert
     */
    @Test
    fun `Logik und Vergleich zaehlen jedes Argument`() {
        val t = bool(true)
        val f = bool(false)
        check(
            listOf(
                cell("eq 0") { d -> op("eq", number(d), four) }, cell("eq 1") { d -> op("eq", four, number(d)) },
                cell("ne 0") { d -> op("ne", number(d), decimal("5")) },
                cell("ne 1") { d -> op("ne", decimal("5"), number(d)) },
                cell("lt 0") { d -> op("lt", number(d), decimal("5")) },
                cell("lt 1") { d -> op("lt", decimal("3"), number(d)) },
                cell("le 0") { d -> op("le", number(d), four) }, cell("le 1") { d -> op("le", four, number(d)) },
                cell("gt 0") { d -> op("gt", number(d), decimal("3")) },
                cell("gt 1") { d -> op("gt", decimal("5"), number(d)) },
                cell("ge 0") { d -> op("ge", number(d), four) }, cell("ge 1") { d -> op("ge", four, number(d)) },
                cell("and wahr 0") { d -> op("and", truth(d), t) }, cell("and wahr 1") { d -> op("and", t, truth(d)) },
                cell("or falsch 0") { d -> op("or", truth(d), f) }, cell("or falsch 1") { d -> op("or", f, truth(d)) },
                cell("or wahr 0") { d -> op("or", truth(d), t) }, cell("or wahr 1") { d -> op("or", t, truth(d)) },
            ),
            listOf("wahr", "unbekannt", "unbekannt", "FAILED"),
        )
        check(
            listOf(
                cell("not") { d -> op("not", truth(d)) },
                cell("and falsch 0") { d -> op("and", truth(d), f) },
                cell("and falsch 1") { d -> op("and", f, truth(d)) },
            ),
            listOf("falsch", "unbekannt", "unbekannt", "FAILED"),
        )
    }

    /**
     * SPEC-460 Nr. 10 a) bis c), SPEC-340 Nr. 7 b), SPEC-385 Nr. 2 und 6: Rechnen an jeder Stelle und `isNull`. Ein
     * fehlendes Argument lässt das Ergebnis fehlen (`isNull` wahr), ein unbestimmtes macht es unbekannt, auch unter
     * `isNull`; ein Fehler ergibt `FAILED`.
     *
     * @spec SPEC-460 Nr. 10 a) bis c)
     * @spec SPEC-340 Nr. 7 b)
     * @spec SPEC-385 Nr. 2 und 6
     * @spec LH-FA-50 g) Auswertungsfehler in Argumenten
     */
    @Test
    fun `Rechnen und isNull zaehlen jedes Argument`() {
        val one = decimal("1")
        val two = decimal("2")
        check(
            listOf(
                cell("add 0") { d -> op("add", number(d), one) }, cell("add 1") { d -> op("add", one, number(d)) },
                cell("sub 0") { d -> op("sub", number(d), one) }, cell("sub 1") { d -> op("sub", one, number(d)) },
                cell("mul 0") { d -> op("mul", number(d), two) }, cell("mul 1") { d -> op("mul", two, number(d)) },
                cell("div 0") { d -> op("div", number(d), two) }, cell("div 1") { d -> op("div", two, number(d)) },
                cell("min 0") { d -> op("min", number(d), one) }, cell("min 1") { d -> op("min", one, number(d)) },
                cell("max 0") { d -> op("max", number(d), one) }, cell("max 1") { d -> op("max", one, number(d)) },
                cell("abs") { d -> op("abs", number(d)) }, cell("floor") { d -> op("floor", number(d)) },
                cell("ceil") { d -> op("ceil", number(d)) }, cell("round") { d -> op("round", number(d)) },
                cell("round mit Stellen") { d -> op("round", number(d), integer("2")) },
                cell("Argument selbst") { d -> number(d) },
            ).map { (label, value) -> cell(label) { d -> isNull(value(d)) } },
            listOf("falsch", "wahr", "unbekannt", "FAILED"),
        )
    }

    /**
     * SPEC-460 Nr. 10 b) und c), SPEC-340 Nr. 7 b): `coalesce` überspringt ein fehlendes Argument und liefert das erste
     * nicht fehlende; fehlen alle, fehlt das Ergebnis. Ein unbestimmter Wert und ein Fehler zählen an jeder Stelle,
     * auch hinter dem gewählten Argument.
     *
     * @spec SPEC-460 Nr. 10 b) bis d)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `coalesce zaehlt Fehler und unbestimmte Werte auch hinter dem gewaehlten Argument`() {
        val seven = decimal("7")
        check(listOf(cell("vorn") { d -> op("eq", op("coalesce", number(d), seven), four) }),
            listOf("wahr", "falsch", "unbekannt", "FAILED"))
        check(listOf(cell("hinter dem gewaehlten") { d -> op("eq", op("coalesce", seven, number(d)), seven) }),
            listOf("wahr", "wahr", "unbekannt", "FAILED"))
        check(listOf(cell("alle") { d -> isNull(op("coalesce", number(d), number(d))) }),
            listOf("falsch", "wahr", "unbekannt", "FAILED"))
    }

    /**
     * SPEC-460 Nr. 10 b): Neben einem fehlenden Argument wird jedes andere ausgewertet, und sein Fehler zählt, an jeder
     * Stelle. Die Kontrolle mit `d` = 1 hat den Wert nach Nr. 10 a) und c).
     *
     * @spec SPEC-460 Nr. 10 a) bis c)
     */
    @Test
    fun `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle`() {
        val m = absentNumber
        val predicates = listOf("eq", "ne", "lt", "le", "gt", "ge").flatMap { name ->
            listOf(cell("$name fehlt vorn") { d -> op(name, m, number(d)) },
                cell("$name fehlt hinten") { d -> op(name, number(d), m) })
        } + listOf("and", "or").flatMap { name ->
            listOf(cell("$name fehlt vorn") { d -> op(name, absentTruth, truth(d)) },
                cell("$name fehlt hinten") { d -> op(name, truth(d), absentTruth) })
        }
        val values = listOf("add", "sub", "mul", "div", "min", "max").flatMap { name ->
            listOf(cell("$name fehlt vorn") { d -> isNull(op(name, m, number(d))) },
                cell("$name fehlt hinten") { d -> isNull(op(name, number(d), m)) })
        }
        val chosen = listOf(
            cell("coalesce fehlt vorn") { d -> isNull(op("coalesce", m, number(d))) },
            cell("coalesce fehlt hinten") { d -> isNull(op("coalesce", number(d), m)) },
        )
        val expected = predicates.map { it.first to "unbekannt" } + values.map { it.first to "wahr" } +
            chosen.map { it.first to "falsch" }
        val actual = (predicates + values + chosen).map { (label, condition) ->
            label to valueOf(condition("1"), present)
        }
        assertEquals(expected, actual)
        (predicates + values + chosen).forEach { (label, condition) ->
            assertEquals("FAILED", valueOf(condition("0"), present), label)
        }
    }

    /**
     * SPEC-460 Nr. 10 a), c) und Nr. 7 a), SPEC-340 Nr. 7 b), SPEC-385 Nr. 3: Stellen, deren Argument ein `attr`-Knoten
     * ist; seinen Fehler am Größenlimit belegt [ModelPathDecisionTest]. `exists` ist bei fehlendem Wert falsch;
     * `containsItem` und `toNumber` sind bei fehlendem Text unbekannt bzw. fehlen, `min` und `max` über einer fehlenden
     * oder leeren Liste fehlen; ein unbestimmter Wert macht jede unbekannt. `toNumber` über einem nicht lesbaren Text
     * ergibt `FAILED`, mit einem lesbaren als Kontrolle.
     *
     * @spec SPEC-460 Nr. 7 a) und Nr. 10 a), c) und d)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `Stellen mit attr-Knoten folgen fehlendem und unbestimmtem Wert`() {
        val exists = op("exists", amount)
        assertEquals(listOf("wahr", "falsch", "unbekannt"), listOf(present, absent, undetermined).map {
            valueOf(exists, it)
        })
        val listed = op("containsItem", attr("call", "permissions"), name)
        val withCall = request(call = call("4"))
        assertEquals(listOf("wahr", "unbekannt", "unbekannt"), listOf(
            document(), state().put("document", DOCUMENT), document("name" to UndeterminedValue),
        ).map { valueOf(listed, it, withCall) })
        assertEquals("unbekannt", valueOf(listed, document()))
        val parsed = isNull(op("toNumber", name))
        assertEquals(listOf("falsch", "wahr", "unbekannt", "FAILED"), listOf(
            document(), state().put("document", DOCUMENT), document("name" to UndeterminedValue),
            document("name" to TypedValue.Text("vier")),
        ).map { valueOf(parsed, it) })
        listOf("min", "max").forEach { extremum ->
            val rates = isNull(op(extremum, attr("resource", "rates")))
            assertEquals(listOf("falsch", "wahr", "wahr", "unbekannt"), listOf(
                document("rates" to ObjectValue.DecimalList(listOf(BigDecimal.ONE))), document(),
                document("rates" to ObjectValue.DecimalList(emptyList())), document("rates" to UndeterminedValue),
            ).map { valueOf(rates, it) }, extremum)
        }
    }

    private enum class Stand { VORHANDEN, FEHLT, UNBESTIMMT, FEHLER }

    /** `div(attribute, d)`: der Wert des Attributs, mit `d` = 0 beim Stand [Stand.FEHLER] ein Auswertungsfehler. */
    private fun slot(attribute: String, stand: Stand) =
        op("div", attr("resource", attribute), decimal(if (stand == Stand.FEHLER) "0" else "1"))

    private fun entry(attribute: String, stand: Stand, value: ObjectValue): Pair<String, ObjectValue>? = when (stand) {
        Stand.FEHLT -> null
        Stand.UNBESTIMMT -> attribute to UndeterminedValue
        else -> attribute to value
    }

    /** `amount` = 4 im Stand [first], `rank` = 7 im Stand [second]. */
    private fun pairState(first: Stand, second: Stand) = document(
        *listOfNotNull(
            entry("amount", first, ObjectValue.Decimal(BigDecimal("4"))), entry("rank", second, TypedValue.Integer(7)),
        ).toTypedArray(),
    )

    /**
     * Erwartung nach der Rangfolge: ein Fehler `FAILED`, sonst ein unbestimmter Wert `unbekannt`, sonst der Wert
     * der Gruppe aus den vorhandenen (4 bzw. 7) und fehlenden (`null`) Argumenten.
     */
    private fun expected(first: Stand, second: Stand, value: (Int?, Int?) -> String) = when {
        Stand.FEHLER in listOf(first, second) -> "FAILED"
        Stand.UNBESTIMMT in listOf(first, second) -> "unbekannt"
        else -> value(4.takeIf { first == Stand.VORHANDEN }, 7.takeIf { second == Stand.VORHANDEN })
    }

    /** Prüft [conditions] über alle 16 Paare und gibt die Zahl der geprüften Paare zurück. */
    private fun pairs(conditions: List<Pair<String, (Map<String, Any>, Map<String, Any>) -> Map<String, Any>>>,
        value: Map<String, (Int?, Int?) -> String>): Int {
        var checked = 0
        conditions.forEach { (label, condition) ->
            Stand.entries.forEach { first ->
                Stand.entries.forEach { second ->
                    val expr = condition(slot("amount", first), slot("rank", second))
                    val actual = valueOf(expr, pairState(first, second))
                    assertEquals(expected(first, second, value.getValue(label)), actual, "$label $first $second")
                    checked++
                }
            }
        }
        return checked
    }

    private fun known(first: Int?, second: Int?, value: Boolean) =
        if (first == null || second == null) "unbekannt" else if (value) "wahr" else "falsch"

    private fun missing(first: Int?, second: Int?) = if (first == null || second == null) "wahr" else "falsch"

    /**
     * SPEC-460 Nr. 10 a), b), d) und e), SPEC-340 Nr. 7 b), SPEC-385 Nr. 2 und 4: `and` und `or` über alle 16 Paare,
     * mit wahren, falschen und gemischten Gliedern; ein fehlendes Glied macht sie unbekannt, auch neben dem
     * entscheidenden.
     *
     * @spec SPEC-460 Nr. 10 a), b), d) und e)
     * @spec SPEC-340 Nr. 7 b)
     * @spec SPEC-385 Nr. 2 und 4
     */
    @Test
    fun `Paarmatrix der Logik`() {
        val t4 = { a: Map<String, Any> -> op("eq", a, four) }
        val f4 = { a: Map<String, Any> -> op("eq", a, decimal("5")) }
        val t7 = { b: Map<String, Any> -> op("eq", b, decimal("7")) }
        val f7 = { b: Map<String, Any> -> op("eq", b, decimal("8")) }
        val conditions = listOf("and", "or").flatMap { name ->
            listOf(
                "$name ww" to { a: Map<String, Any>, b: Map<String, Any> -> op(name, t4(a), t7(b)) },
                "$name ff" to { a: Map<String, Any>, b: Map<String, Any> -> op(name, f4(a), f7(b)) },
                "$name wf" to { a: Map<String, Any>, b: Map<String, Any> -> op(name, t4(a), f7(b)) },
                "$name fw" to { a: Map<String, Any>, b: Map<String, Any> -> op(name, f4(a), t7(b)) },
            )
        }
        val value = conditions.associate { (label, _) ->
            val and = label.startsWith("and")
            val left = label.endsWith("ww") || label.endsWith("wf")
            val right = label.endsWith("ww") || label.endsWith("fw")
            label to { a: Int?, b: Int? -> known(a, b, if (and) left && right else left || right) }
        }
        assertEquals(128, pairs(conditions, value))
    }

    /**
     * SPEC-460 Nr. 10 a), b), d) und e), SPEC-340 Nr. 7 b): Vergleiche in beiden Argumentfolgen über alle 16 Paare.
     *
     * @spec SPEC-460 Nr. 10 a), b), d) und e)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `Paarmatrix der Vergleiche`() {
        val results = mapOf("eq" to (false to false), "ne" to (true to true), "lt" to (true to false),
            "le" to (true to false), "gt" to (false to true), "ge" to (false to true))
        val conditions = results.keys.flatMap { name ->
            listOf(
                "$name ab" to { a: Map<String, Any>, b: Map<String, Any> -> op(name, a, b) },
                "$name ba" to { a: Map<String, Any>, b: Map<String, Any> -> op(name, b, a) },
            )
        }
        val value = results.flatMap { (name, result) ->
            listOf("$name ab" to { a: Int?, b: Int? -> known(a, b, result.first) },
                "$name ba" to { a: Int?, b: Int? -> known(a, b, result.second) })
        }.toMap()
        assertEquals(192, pairs(conditions, value))
    }

    /**
     * SPEC-460 Nr. 10 a), b) und d), SPEC-340 Nr. 7 b): Rechenarten unter `isNull` in beiden Argumentfolgen.
     *
     * @spec SPEC-460 Nr. 10 a), b) und d)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `Paarmatrix der Rechenarten`() {
        val conditions = listOf("add", "sub", "mul", "div").flatMap { name ->
            listOf(
                "$name ab" to { a: Map<String, Any>, b: Map<String, Any> -> isNull(op(name, a, b)) },
                "$name ba" to { a: Map<String, Any>, b: Map<String, Any> -> isNull(op(name, b, a)) },
            )
        }
        assertEquals(128, pairs(conditions, conditions.associate { (label, _) -> label to ::missing }))
    }

    /**
     * SPEC-460 Nr. 10 b) bis d), SPEC-340 Nr. 7 b): `coalesce` liefert das erste nicht fehlende Argument; ein
     * unbestimmter Wert und ein Fehler zählen auch neben dem gewählten.
     *
     * @spec SPEC-460 Nr. 10 b) bis d)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `Paarmatrix von coalesce`() {
        val conditions = listOf(
            "isNull ab" to { a: Map<String, Any>, b: Map<String, Any> -> isNull(op("coalesce", a, b)) },
            "isNull ba" to { a: Map<String, Any>, b: Map<String, Any> -> isNull(op("coalesce", b, a)) },
            "eq ab" to { a: Map<String, Any>, b: Map<String, Any> -> op("eq", op("coalesce", a, b), four) },
            "eq ba" to { a: Map<String, Any>, b: Map<String, Any> -> op("eq", op("coalesce", b, a), decimal("7")) },
        )
        val chosen = { first: Int?, second: Int?, wanted: Int ->
            when (first ?: second) {
                null -> "unbekannt"
                wanted -> "wahr"
                else -> "falsch"
            }
        }
        val value = mapOf<String, (Int?, Int?) -> String>(
            "isNull ab" to { a, b -> if (a == null && b == null) "wahr" else "falsch" },
            "isNull ba" to { a, b -> if (a == null && b == null) "wahr" else "falsch" },
            "eq ab" to { a, b -> chosen(a, b, 4) },
            "eq ba" to { a, b -> chosen(b, a, 7) },
        )
        assertEquals(64, pairs(conditions, value))
    }

    /**
     * SPEC-460 Nr. 10 a), b) und d), SPEC-340 Nr. 7 b): `min` und `max` mit zwei Argumenten über alle 16 Paare.
     *
     * @spec SPEC-460 Nr. 10 a), b) und d)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `Paarmatrix von min und max`() {
        val conditions = listOf("min", "max").flatMap { name ->
            listOf(
                "$name ab" to { a: Map<String, Any>, b: Map<String, Any> -> isNull(op(name, a, b)) },
                "$name ba" to { a: Map<String, Any>, b: Map<String, Any> -> isNull(op(name, b, a)) },
                "$name eq" to { a: Map<String, Any>, b: Map<String, Any> ->
                    op("eq", op(name, a, b), if (name == "min") four else decimal("7"))
                },
            )
        }
        val value = conditions.associate { (label, _) ->
            label to if (label.endsWith("eq")) { a: Int?, b: Int? -> known(a, b, true) } else ::missing
        }
        assertEquals(96, pairs(conditions, value))
    }
}
