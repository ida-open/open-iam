package io.github.pt9912.openiam.blf.testing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Berichtsform nach SPEC-081; den Kopf des JSON liest `tools/repo/contract-test.sh`. */
class ContractReportTest {
    private fun case(id: String, verdict: Verdict, detail: String? = null) =
        CaseResult("object-store", "memory/object-store", id, verdict, detail)

    @Test
    fun `ein Bericht ohne Fall ist ERROR und nie PASS`() {
        assertEquals(ReportStatus.ERROR, ContractReport(emptyList()).status)
        assertThrows<AssertionError> { ContractReport(emptyList()).assertPassed() }
    }

    @Test
    fun `ein gescheiterter Fall macht den Bericht zu FAIL und nennt den Grund`() {
        val report = ContractReport(listOf(case("ISO-01", Verdict.PASS), case("ISO-03", Verdict.FAIL, "Grund")))
        assertEquals(ReportStatus.FAIL, report.status)
        assertEquals("ISO-03 (memory/object-store): Grund", assertThrows<AssertionError> { report.assertPassed() }.message)
    }

    @Test
    fun `das JSON beginnt mit gate und status und fuehrt je Fall die Felder von SPEC-081`() {
        val json = ContractReport(listOf(case("PERS-CT-01", Verdict.PASS), case("ISO-01", Verdict.FAIL, "x"))).toJson()
        assertTrue(json.startsWith("{\"gate\":\"contract-test\",\"status\":\"FAIL\","), json)
        assertTrue(json.contains("{\"ruleId\":\"PERS-CT-01\",\"modul\":\"memory/object-store\",\"ergebnis\":\"PASS\",\"exceptionId\":null}"))
        assertEquals(2, Regex("\"ergebnis\":\"(PASS|FAIL)\"").findAll(json).count())
    }

    @Test
    fun `das JUnit XML maskiert den Grund und zaehlt Faelle und Fehlschlaege`() {
        val xml = ContractReport(listOf(case("ISO-01", Verdict.FAIL, "a < b & \"c\""))).toJUnitXml()
        assertTrue(xml.contains("<testsuite name=\"contract-test\" tests=\"1\" failures=\"1\">"), xml)
        assertTrue(xml.contains("message=\"a &lt; b &amp; &quot;c&quot;\""), xml)
    }

    @Test
    fun `ein Fall mit Ausnahme des Adapters ist FAIL mit dem Namen der Ausnahme`() {
        val report = runCases("p", "a", { 1 }, listOf(ContractCase("X-01") { error("kaputt") }, ContractCase("X-02") {}))
        assertEquals(listOf(Verdict.FAIL, Verdict.PASS), report.cases.map { it.verdict })
        assertEquals("IllegalStateException: kaputt", report.cases.first().detail)
    }
}
