package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import java.math.BigDecimal
import java.nio.file.Path
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
class AusdruckWerteDurchstichTest {
    /** @spec REG-E2E-004 Division, Rundung, Text und Monatsgrenzen */
    @Test
    fun `Berechnungen schreiben die exakten Fachwerte`(@TempDir work: Path) {
        val url = probeDatabase("expression_values", work)
        assertAll({ numbers(url) }, { characters(url) }, { months(url) })
    }

    private fun numbers(url: String) {
        AusdruckFixture(url, "numbers").use { fixture ->
            fixture.install("numbers",
                calculate("result", call("div", attr("amount"), integer(3))),
                calculate("first", call("round", attr("input"))),
                calculate("second", call("round", call("sub", integer(0), attr("input")))),
                calculate("third", call("floor", call("sub", integer(1), attr("input")))),
            )
            val input = mapOf("amount" to TypedValue.Integer(1), "input" to decimal("2.5"))
            assertValues(fixture, input, mapOf(
                "result" to decimal("0.333333333333333333"), "first" to TypedValue.Integer(3),
                "second" to TypedValue.Integer(-3), "third" to TypedValue.Integer(-2),
            ))
        }
    }

    private fun characters(url: String) {
        AusdruckFixture(url, "characters").use { fixture ->
            fixture.install("characters",
                calculate("first", call("length", attr("text"))),
                calculate("label", call("substring", attr("text"), integer(0), integer(9))),
            )
            for ((text, length) in listOf("🦉" to 1L, "e\u0301" to 2L)) {
                val input = mapOf("text" to TypedValue.Text(text))
                assertValues(fixture, input, mapOf("first" to TypedValue.Integer(length), "label" to TypedValue.Text(text)))
            }
        }
    }

    private fun months(url: String) {
        AusdruckFixture(url, "months").use { fixture ->
            val months = """{"op":"literal","type":"TEXT","value":"MONTHS"}"""
            val february = """{"op":"literal","type":"DATE","value":"2026-02-28"}"""
            fixture.install("months",
                calculate("due", call("dateAdd", attr("start"), integer(1), months)),
                calculate("first", call("dateDiff", attr("start"), february, months)),
            )
            val input = mapOf("start" to ObjectValue.Date(LocalDate.parse("2026-01-31")))
            assertValues(fixture, input, mapOf(
                "due" to ObjectValue.Date(LocalDate.parse("2026-02-28")), "first" to TypedValue.Integer(0),
            ))
        }
    }

    /** @spec REG-E2E-004 Zahlenbereich und Nachkommastellen an Berechnung und Validierung */
    @Test
    fun `Grenzwerte werden gespeichert und Ueberlaeufe bleiben atomar`(@TempDir work: Path) {
        val url = probeDatabase("expression_bounds", work)
        val max = "9".repeat(38)
        assertAll(
            { boundary(url, "integer", "second", call("add", attr("amount"), integer(1)),
                "amount" to TypedValue.Integer(Long.MAX_VALUE - 1), TypedValue.Integer(Long.MAX_VALUE), TypedValue.Integer(Long.MAX_VALUE)) },
            { boundary(url, "decimal", "wide_result", call("add", attr("wide"), integer(1)),
                "wide" to decimal(max.dropLast(1) + "8"), decimal(max), decimal(max)) },
            { boundary(url, "scale", "scaled", attr("input"), "input" to decimal("1.23"), decimal("1.231"), decimal("1.23")) },
        )
    }

    private fun boundary(
        url: String, name: String, target: String, expression: String,
        valid: Pair<String, ObjectValue>, invalid: ObjectValue, expected: ObjectValue,
    ) {
        val rules = arrayOf(calculate("first", attr("other")), calculate(target, expression))
        val sibling = TypedValue.Integer(7)
        val good = mapOf(valid, "other" to sibling)
        val bad = good + (valid.first to invalid)
        AusdruckFixture(url, "ok-$name").use { fixture ->
            fixture.install(name, *rules)
            assertValues(fixture, good, mapOf("first" to sibling, target to expected))
        }
        AusdruckFixture(url, "overflow-$name").use { fixture ->
            fixture.install(name, *rules)
            val id = fixture.create(bad)
            val before = fixture.read(id)
            val events = fixture.outbox()
            val job = fixture.claim().single()
            assertEquals(JobOutcome.RETRY, fixture.app.recalculation.process(job))
            val saved = fixture.app.unitOfWork.execute(fixture.scope) { tx ->
                checkNotNull(PostgresRecalculationStore().find(tx, fixture.tenant, job.jobId, false))
            }
            assertEquals(RecalculationStatus.PENDING, saved.status)
            assertEquals(1, saved.attempts)
            assertEquals(before, fixture.read(id))
            assertEquals(events, fixture.outbox())
        }
        if (name != "scale") {
            AusdruckFixture(url, "validate-$name").use { fixture ->
                fixture.install(name, validateInput(call("eq", expression, integer(0))))
                val error = assertThrows<BlfException> { fixture.create(bad) }
                assertEquals(ErrorCode.EVALUATION_ERROR, error.code)
                fixture.create(good)
            }
        }
    }

    private fun AusdruckFixture.outbox() = app.unitOfWork.execute(scope) { tx ->
        PostgresOutboxStore().unhandled(tx, tenant, 100).map { it.eventId }
    }

    private fun decimal(value: String) = ObjectValue.Decimal(BigDecimal(value))

    private fun assertValues(
        fixture: AusdruckFixture, input: Map<String, ObjectValue>, values: Map<String, ObjectValue>,
    ) {
        val id = fixture.create(input)
        val job = fixture.claim().single()
        assertEquals(id, job.objectId)
        assertEquals(JobOutcome.COMPLETED, fixture.app.recalculation.process(job))
        val stored = fixture.read(id)
        assertEquals(2L, stored.version)
        assertAll(values.map { (key, value) -> { assertEquals(value, stored.properties[key], key) } })
    }
}
