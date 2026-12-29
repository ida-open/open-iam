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
     * Die unerwartete Ausnahme des Adapters erscheint mit Klassennamen und Meldung im Bericht.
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
                ContractCase("X-06") { throw TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN) },
            ),
        )
        assertEquals(
            listOf(Verdict.ERROR, Verdict.ERROR, Verdict.FAIL, Verdict.FAIL, Verdict.FAIL, Verdict.ERROR),
            report.cases.map { it.verdict },
        )
    }

    /**
     * @spec SPEC-087
     * @spec SPEC-299 Nr. 2 d) (1)
     */
    @Test
    fun `eine fehlgeschlagene Vorprobe verhindert den Fall und schliesst den Aufbau`() {
        for (throws in listOf(false, true)) {
            val before = Probe(false, throws)
            val skipped = run(before) { error("darf nicht laufen") }
            assertEquals(Verdict.ERROR, skipped.verdict)
            assertEquals(listOf("Probe", "Schließen"), before.events)
        }
    }

    /**
     * @spec SPEC-087
     * @spec SPEC-299 Nr. 2 d) (1)
     */
    @Test
    fun `eine ausgefallene Testinstanz ersetzt PASS vor dem Schliessen durch ERROR`() {
        for (throws in listOf(false, true)) {
            val after = Probe(true, throws)
            val result = run(after) { after.available = false }
            assertEquals(Verdict.ERROR, result.verdict)
            assertEquals(listOf("Probe", "Fall", "Probe", "Schließen"), after.events)
        }
    }

    /** @spec SPEC-087 */
    @Test
    fun `eine gescheiterte Nachprobe laesst FAIL stehen und nennt die Testinstanz`() {
        for (throws in listOf(false, true)) {
            for (exception in listOf(ContractViolation("Orakel"), IllegalStateException("kaputt"))) {
                val damaged = Probe(true, throws)
                val failed = run(damaged) {
                    damaged.available = false
                    throw exception
                }
                assertEquals(Verdict.FAIL, failed.verdict)
                assertTrue(failed.detail.orEmpty().contains(exception.message!!))
                assertTrue(failed.detail.orEmpty().contains("Testinstanz"))
            }
        }
    }

    /** @spec SPEC-087 */
    @Test
    fun `eine unerwartete ConnectException des Adapters ist bei erreichbarer Testinstanz FAIL`() {
        val result = run(Probe(true, false)) { throw java.net.ConnectException("Verbindung") }
        assertEquals(Verdict.FAIL, result.verdict)
        assertEquals("ConnectException: Verbindung", result.detail)
    }

    /**
     * @spec SPEC-087
     * @spec SPEC-299 Nr. 2 c)
     */
    @Test
    fun `eine fehlerhafte Fabrik und eine gescheiterte Transaktion sind ERROR ohne Teilvermerk`() {
        val cases = listOf(ContractCase<Unit>("Teil") {
            throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        }.partial("ungetesteter Teil"))
        val failed = runCases("p", "a", { error("Fabrik") }, cases).cases.single()
        assertEquals(Verdict.ERROR, failed.verdict)
        assertTrue(failed.detail.orEmpty().contains("Fabrik"))
        val aborted = runCases("p", "a", { Unit }, cases).cases.single()
        assertEquals(Verdict.ERROR, aborted.verdict)
        assertEquals(null, aborted.partial)
        assertEquals(null, failed.partial)
    }

    private fun run(probe: Probe, body: () -> Unit): CaseResult {
        val case = ContractCase<Probe>("Probe") {
            it.events += "Fall"
            body()
        }
        return runCases("p", "a", { probe }, listOf(case)).cases.single()
    }

    private class Probe(var available: Boolean, val throws: Boolean) : ContractEnvironment, AutoCloseable {
        val events = mutableListOf<String>()

        override fun reachable(): Boolean {
            events += "Probe"
            if (!available && throws) error("Probe gescheitert")
            return available
        }

        override fun close() {
            events += "Schließen"
        }
    }
}
