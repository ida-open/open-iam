package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TransactionFailed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Berichtsform; den Kopf des JSON liest `tools/repo/contract-test.sh`. */
class ContractReportTest {
    private fun case(id: String, verdict: Verdict, detail: String? = null, partial: String? = null) =
        CaseResult("object-store", "memory", id, verdict, detail, partial)

    /** @spec SPEC-081 */
    @Test
    fun `ein Bericht ohne Fall ist ERROR und nie PASS`() {
        assertEquals(ReportStatus.ERROR, ContractReport(emptyList()).status)
        assertThrows<AssertionError> { ContractReport(emptyList()).assertPassed() }
    }

    /** @spec SPEC-081 */
    @Test
    fun `ein gescheiterter Fall macht den Bericht zu FAIL und nennt den Grund`() {
        val report = ContractReport(listOf(case("ISO-01", Verdict.PASS), case("ISO-03", Verdict.FAIL, "Grund")))
        assertEquals(ReportStatus.FAIL, report.status)
        val message = assertThrows<AssertionError> { report.assertPassed() }.message
        assertEquals("FAIL object-store ISO-03 (memory): Grund", message)
    }

    /** @spec SPEC-081 */
    @Test
    fun `ein nicht beobachtbarer Fall macht den Bericht zu ERROR, auch neben einem gescheiterten`() {
        val report = ContractReport(listOf(case("ISO-01", Verdict.FAIL, "a"), case("ISO-03", Verdict.ERROR, "Frist")))
        assertEquals(ReportStatus.ERROR, report.status)
        assertEquals(listOf("ISO-03"), report.errors.map { it.fixtureId })
        assertTrue(assertThrows<AssertionError> { report.assertPassed() }.message.orEmpty().contains("ERROR"))
    }

    /** @spec SPEC-081 */
    @Test
    fun `das JSON beginnt mit gate und status und fuehrt je Fall die Felder von SPEC-081 und den Port`() {
        val json = ContractReport(listOf(case("PERS-CT-01", Verdict.PASS), case("ISO-01", Verdict.FAIL, "x"))).toJson()
        assertTrue(json.startsWith("{\"gate\":\"contract-test\",\"status\":\"FAIL\","), json)
        assertTrue(
            json.contains(
                "{\"ruleId\":\"PERS-CT-01\",\"portId\":\"object-store\",\"modul\":\"memory\"," +
                    "\"ergebnis\":\"PASS\",\"art\":\"PASS\",\"teil\":null,\"exceptionId\":null}",
            ),
            json,
        )
        assertEquals(2, Regex("\"ergebnis\":\"(PASS|FAIL)\"").findAll(json).count())
    }

    /** @spec SPEC-081 */
    @Test
    fun `ein nicht beobachtbarer Fall steht im JSON als FAIL mit art ERROR`() {
        val json = ContractReport(listOf(case("ISO-01", Verdict.ERROR, "Frist"))).toJson()
        assertTrue(json.startsWith("{\"gate\":\"contract-test\",\"status\":\"ERROR\","), json)
        assertTrue(json.contains("\"ergebnis\":\"FAIL\",\"art\":\"ERROR\""), json)
    }

    /** @spec SPEC-081 */
    @Test
    fun `ein Teil-Fall traegt seinen Vermerk im JSON und im Namen des JUnit-Falls`() {
        val report = ContractReport(listOf(case("PERS-CT-12", Verdict.PASS, partial = "nur \"due\"")))
        assertTrue(report.toJson().contains("\"teil\":\"nur \\\"due\\\"\""), report.toJson())
        assertTrue(report.toJUnitXml().contains("name=\"PERS-CT-12 (Teil)\""), report.toJUnitXml())
    }

    /** @spec SPEC-081 */
    @Test
    fun `das JUnit XML maskiert den Grund und zaehlt Faelle, Fehlschlaege und Fehler`() {
        val xml = ContractReport(
            listOf(case("ISO-01", Verdict.FAIL, "a < b & \"c\""), case("ISO-03", Verdict.ERROR, "Frist")),
        ).toJUnitXml()
        assertTrue(xml.contains("<testsuite name=\"contract-test\" tests=\"2\" failures=\"1\" errors=\"1\">"), xml)
        assertTrue(xml.contains("<failure message=\"a &lt; b &amp; &quot;c&quot;\"/>"), xml)
        assertTrue(xml.contains("<error message=\"Frist\"/>"), xml)
    }

    /**
     * Eine gewöhnliche Ausnahme des Adapters ist `FAIL`, ein `Error` nach `SPEC-087` `ERROR`; der Fall hält die
     * Ausnahme als `FAIL` fest.
     *
     * @spec SPEC-087
     */
    @Test
    fun `ein Fall mit Ausnahme des Adapters ist FAIL mit dem Namen der Ausnahme`() {
        val cases = listOf(ContractCase<Int>("X-01") { error("kaputt") }, ContractCase("X-02") {})
        val report = runCases("p", "a", { 1 }, cases)
        assertEquals(listOf(Verdict.FAIL, Verdict.PASS), report.cases.map { it.verdict })
        assertEquals("IllegalStateException: kaputt", report.cases.first().detail)
    }

    /** @spec SPEC-087 */
    @Test
    fun `eine verstrichene Frist und eine nicht erreichbare Infrastruktur sind ERROR, ein Konflikt ist FAIL`() {
        val report = runCases(
            "p",
            "a",
            { 1 },
            listOf(
                ContractCase("X-01") { throw ContractError("Frist") },
                ContractCase("X-02") { throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) },
                ContractCase("X-03") { throw RuntimeException("Hülle", java.io.IOException("Verbindung")) },
                ContractCase("X-04") { throw TransactionFailed(TransactionFailed.Kind.CONFLICT) },
                ContractCase("X-05") { throw ContractViolation("Orakel") },
            ),
        )
        assertEquals(
            listOf(Verdict.ERROR, Verdict.ERROR, Verdict.ERROR, Verdict.FAIL, Verdict.FAIL),
            report.cases.map { it.verdict },
        )
    }
}
