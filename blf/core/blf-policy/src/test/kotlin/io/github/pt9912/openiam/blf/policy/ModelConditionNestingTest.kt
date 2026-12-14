package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ObjectValue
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
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Schachtelungsmatrix nach SPEC-460 Nr. 10 a) bis e), SPEC-340 Nr. 7 b) und SPEC-385 Nr. 2, 4 und 6 ([LH-FA-50] b) und
 * g)): je Stand des Arguments einer inneren Funktion aus Logik, Vergleich und `containsItem` der Wert unter `isNull`,
 * `coalesce` an beiden Stellen und `not`.
 *
 * Der Wert einer Bedingung ist aus zwei Modellen abgelesen: Eine Erlaubnis allein mit ihr trifft bei `wahr` zu, ein
 * Verbot neben `read_all` bei `falsch` nicht; `unbekannt` verweigert in beiden (SPEC-385 Nr. 4). Ein `FAILED` nennt
 * seine Fehlerkennung.
 *
 * Grenze: Das fehlende innere Ergebnis unter `isNull` und `coalesce` ist nicht geprüft; dort weicht der Code ab
 * (slice-330 §6, A1).
 */
class ModelConditionNestingTest {
    private enum class Stand { VORHANDEN, FEHLT, UNBESTIMMT, FEHLER }

    /** Innere Funktion mit ihrem Wert beim Stand vorhanden; [text] setzt den Stand an `name`, sonst an `amount`. */
    private class Inner(
        val label: String,
        val value: Boolean,
        val text: Boolean = false,
        val request: PolicyRequest = request(),
        val build: (Map<String, Any>) -> Map<String, Any>,
    )

    private class Wrapper(
        val label: String,
        val wrap: (Map<String, Any>, Boolean) -> Map<String, Any>,
        val expected: (Stand, Boolean) -> String?,
    )

    private val readAll = rule("read_all", "object.read")
    private val name = attr("resource", "name")

    private fun valueOf(condition: Map<String, Any>, state: State, request: PolicyRequest): String {
        val allowance = decide(model(rule("allow_if", "object.read") + ("condition" to condition)), request,
            state.view())
        if (allowance.outcome == Outcome.FAILED) return "FAILED ${allowance.code}"
        val prohibition = rule("deny_if", "object.read", effect = "PROHIBITION") + ("condition" to condition)
        val denied = decide(model(readAll, prohibition), request, state.view()).outcome
        return when {
            allowance.outcome == Outcome.ALLOW -> "wahr"
            denied == Outcome.ALLOW -> "falsch"
            else -> "unbekannt"
        }
    }

    private fun truth(value: Boolean) = if (value) "wahr" else "falsch"

    /** `div(amount, d)` mit `amount` = 4; `d` = 0 beim Stand [Stand.FEHLER]. */
    private fun number(stand: Stand) =
        op("div", attr("resource", "amount"), decimal(if (stand == Stand.FEHLER) "0" else "1"))

    private fun state(inner: Inner, stand: Stand): State {
        val attribute = if (inner.text) "name" else "amount"
        val present: ObjectValue =
            if (inner.text) TypedValue.Text(if (stand == Stand.FEHLER) "a".repeat(1_048_577) else "4")
            else ObjectValue.Decimal(BigDecimal("4"))
        val values = when (stand) {
            Stand.FEHLT -> emptyArray()
            Stand.UNBESTIMMT -> arrayOf<Pair<String, ObjectValue>>(attribute to UndeterminedValue)
            else -> arrayOf(attribute to present)
        }
        return state().put("document", DOCUMENT, *values)
    }

    private fun inners(): List<Inner> {
        val t = bool(true)
        val f = bool(false)
        val listed = op("containsItem", attr("call", "permissions"), name)
        fun eq(n: Map<String, Any>, v: String) = op("eq", n, decimal(v))
        return listOf(
            Inner("and wahr", true) { n -> op("and", eq(n, "4"), t) },
            Inner("and falsch", false) { n -> op("and", eq(n, "5"), t) },
            Inner("or wahr", true) { n -> op("or", eq(n, "4"), f) },
            Inner("or falsch", false) { n -> op("or", eq(n, "5"), f) },
            Inner("not falsch", false) { n -> op("not", eq(n, "4")) },
            Inner("not wahr", true) { n -> op("not", eq(n, "5")) },
            Inner("eq", true) { n -> eq(n, "4") },
            Inner("ne", false) { n -> op("ne", n, decimal("4")) },
            Inner("lt", true) { n -> op("lt", n, decimal("5")) },
            Inner("le", false) { n -> op("le", n, decimal("3")) },
            Inner("gt", true) { n -> op("gt", n, decimal("3")) },
            Inner("ge", false) { n -> op("ge", n, decimal("5")) },
            Inner("containsItem wahr", true, text = true, request = request(call = call("4"))) { listed },
            Inner("containsItem falsch", false, text = true, request = request(call = call("x"))) { listed },
        )
    }

    private fun wrappers(): List<Wrapper> = listOf(
        Wrapper("isNull", { inner, _ -> op("isNull", inner) }) { stand, _ ->
            if (stand == Stand.FEHLT) null else "falsch"
        },
        Wrapper("coalesce vorn", { inner, value -> op("coalesce", inner, bool(!value)) }) { stand, value ->
            if (stand == Stand.FEHLT) null else truth(value)
        },
        Wrapper("coalesce hinten", { inner, value -> op("coalesce", bool(!value), inner) }) { stand, value ->
            if (stand == Stand.FEHLT) null else truth(!value)
        },
        Wrapper("not", { inner, _ -> op("not", inner) }) { stand, value ->
            if (stand == Stand.FEHLT) "unbekannt" else truth(!value)
        },
    )

    /**
     * Mit vorhandenem innerem Ergebnis ist `isNull` falsch, `coalesce` nimmt das erste Argument und `not` verneint.
     * Ein unbestimmtes Argument macht die Schachtelung unbekannt, ein Fehler ergibt `FAILED` mit Fehlerkennung,
     * auch hinter dem gewählten Argument von `coalesce`. Ein fehlendes inneres Ergebnis macht `not` unbekannt.
     * Bei `isNull` und beiden Stellungen von `coalesce` entfällt dieser Stand im Test. Träger der Abweichung A1 aus
     * slice-330 ist slice-375.
     *
     * @spec SPEC-460 Nr. 10 a), b), c) und e) fehlendes unter not, vorhandenes und fehlerhaftes Argument
     * @spec SPEC-340 Nr. 7 b) unbestimmtes Argument in der Schachtelung
     * @spec SPEC-385 Nr. 2, 4 und 6 unbekannte Bedingung sowie Auswertungs- und Grenzfehler
     * @spec LH-FA-50 g) Auswertungsfehler in geschachtelten Bedingungen
     */
    @Test
    fun `Schachtelungsmatrix unter isNull coalesce und not`() {
        var checked = 0
        inners().forEach { inner ->
            val failed = if (inner.text) "FAILED POLICY_LIMIT_EXCEEDED" else "FAILED POLICY_UNAVAILABLE"
            wrappers().forEach { wrapper ->
                Stand.entries.forEach { stand ->
                    val expected = when (stand) {
                        Stand.UNBESTIMMT -> "unbekannt"
                        Stand.FEHLER -> failed
                        else -> wrapper.expected(stand, inner.value)
                    }
                    if (expected != null) {
                        val condition = wrapper.wrap(inner.build(number(stand)), inner.value)
                        val actual = valueOf(condition, state(inner, stand), inner.request)
                        assertEquals(expected, actual, "${wrapper.label} ${inner.label} $stand")
                        checked++
                    }
                }
            }
        }
        assertEquals(182, checked)
    }
}
