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
 * Matrix der Argumente einer Bedingung nach SPEC-460 Nr. 10 a) bis d), SPEC-340 Nr. 7 a) und b) und SPEC-385 Nr. 2, 4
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
 * Grenze: Funktionen, die der Leser nicht annimmt, und ein unbestimmter Wert neben einem Fehler sind nicht geprüft.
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

    /**
     * SPEC-460 Nr. 10 a), b) und e), SPEC-340 Nr. 7 a) und b), SPEC-385 Nr. 4: Logik und Vergleich an jeder Stelle.
     * Ein fehlendes Argument macht die Bedingung unbekannt, auch hinter dem Glied, das `and` (falsch) oder `or` (wahr)
     * schon entscheidet, und unter `not`; ein unbestimmtes ebenso; ein Fehler ergibt `FAILED`.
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
     * SPEC-460 Nr. 10 a) bis c), SPEC-340 Nr. 7 a), SPEC-385 Nr. 2 und 6: Rechnen an jeder Stelle und `isNull`. Ein
     * fehlendes Argument lässt das Ergebnis fehlen (`isNull` wahr), ein unbestimmtes macht es unbekannt, auch unter
     * `isNull`; ein Fehler ergibt `FAILED`.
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
     * SPEC-460 Nr. 10 b) und c), SPEC-340 Nr. 7 a): `coalesce` überspringt ein fehlendes Argument und liefert das erste
     * nicht fehlende; fehlen alle, fehlt das Ergebnis. Ein unbestimmter Wert und ein Fehler zählen an jeder Stelle,
     * auch hinter dem gewählten Argument.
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
     * SPEC-460 Nr. 10 a), c) und Nr. 7 a), SPEC-340 Nr. 7 a), SPEC-385 Nr. 3: Stellen ohne erzeugbaren Fehler im
     * Argument. `exists` ist bei fehlendem Wert falsch; `containsItem` und `toNumber` sind bei fehlendem Text unbekannt
     * bzw. fehlen, `min` und `max` über einer fehlenden oder leeren Liste fehlen; ein unbestimmter Wert macht jede
     * unbekannt. `toNumber` über einem nicht lesbaren Text ergibt `FAILED`, mit einem lesbaren als Kontrolle.
     */
    @Test
    fun `Stellen ohne erzeugbaren Fehler folgen fehlendem und unbestimmtem Wert`() {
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
}
