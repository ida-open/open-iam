package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
class AusdruckAbweisungDurchstichTest {
    /** @spec REG-E2E-003 Abweisung mit Pfad und wirksamer Grenzfall */
    @Test
    fun `nur der Ausdruck bis zur Tiefengrenze liefert einen aktiven Stand`(@TempDir work: Path) {
        val url = probeDatabase("expression_check", work)
        AusdruckFixture(url, "check-expression").use { fixture ->
            val text = attr("text")
            val limit = RulePackageReader.MAX_EXPRESSION_DEPTH
            val accepted = (1 until limit).fold(text) { value, _ -> call("trim", value) }
            fixture.install("boundary", calculate("label", accepted))
            val invalid = mapOf(
                "unknown" to call("unknown", text),
                "arity" to call("trim", text, text),
                "type" to call("trim", attr("amount")),
                "subject" to text.replace("resource", "subject"),
                "missing" to attr("missing"),
                "path" to text.dropLast(1) + ""","path":["unknown"]}""",
                "depth" to call("trim", accepted),
            )
            assertAll(invalid.map { (id, value) ->
                {
                    val failure = assertThrows<BlfException> { fixture.submit(id, calculate("label", value)) }
                    assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code, id)
                    assertTrue(failure.message.orEmpty().contains("rules[0].effect.value"), "$id: ${failure.message}")
                    assertEquals(listOf("boundary"), fixture.active())
                }
            })
            val id = fixture.create(mapOf("text" to TypedValue.Text(" ok ")))
            val job = fixture.claim().single()
            assertEquals("boundary", job.ruleVersion.packageId)
            assertEquals(JobOutcome.COMPLETED, fixture.app.recalculation.process(job))
            assertEquals(TypedValue.Text("ok"), fixture.read(id).properties["label"])
        }
    }
}
