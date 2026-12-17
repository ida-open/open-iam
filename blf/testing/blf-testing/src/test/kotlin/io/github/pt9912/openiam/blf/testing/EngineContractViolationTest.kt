package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.EngineDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jeder Fall von `ProcessExecution`, `MessagePublisher` und `ObservabilityPort` wird rot, wenn das Testdouble die
 * Zusage bricht, die er prüft: je Verletzung der Port, in den sie eingespielt ist, und genau die
 * Fälle, die rot werden müssen. Die Menge ist gleich, nicht Teilmenge.
 */
class EngineContractViolationTest {
    private class Violation(
        val portId: String,
        val defect: EngineDefect,
        val failing: Set<String>,
        val verdict: Verdict,
    )

    private fun v(portId: String, defect: EngineDefect, vararg failing: String, verdict: Verdict = Verdict.FAIL) =
        Violation(portId, defect, failing.toSet(), verdict)

    private val violations = listOf(
        v("process-execution", EngineDefect.CALLS_AFTER_DONE, "PRC-CT-01", "PRC-CT-03"),
        v("process-execution", EngineDefect.IGNORES_DELAY, "PRC-CT-02"),
        v("process-execution", EngineDefect.WAKE_IGNORED_WHILE_WAITING, "PRC-CT-02"),
        v("process-execution", EngineDefect.WAIT_WITHOUT_DELAY_AWAITS_WAKE, "PRC-CT-02"),
        v("process-execution", EngineDefect.CANCEL_UNKNOWN_ENDS_OTHERS, "PRC-CT-05"),
        v("process-execution", EngineDefect.ABANDONS_AFTER_FAILURES, "PRC-CT-03"),
        v("process-execution", EngineDefect.RESTART_LOSES_EXECUTIONS, "PRC-CT-04"),
        v("process-execution", EngineDefect.CANCEL_KEEPS_RUNNING, "PRC-CT-05"),
        v("process-execution", EngineDefect.CANCEL_UNKNOWN_FAILS, "PRC-CT-05"),
        v("process-execution", EngineDefect.WAKE_SWALLOWS_UNREACHABLE, "PRC-CT-06"),
        v("process-execution", EngineDefect.CANCEL_SWALLOWS_UNREACHABLE, "PRC-CT-06"),
        v("process-execution", EngineDefect.WAKE_ERROR_ON_UNREACHABLE, "PRC-CT-06", verdict = Verdict.ERROR),
        v("process-execution", EngineDefect.CANCEL_ERROR_ON_UNREACHABLE, "PRC-CT-06", verdict = Verdict.ERROR),
        v("messaging", EngineDefect.PUBLISH_BEFORE_STORED, "MSG-CT-01"),
        v("messaging", EngineDefect.PUBLISH_OK_WHEN_FULL, "MSG-CT-02"),
        v("messaging", EngineDefect.PUBLISH_OK_WHEN_UNREACHABLE, "MSG-CT-02"),
        v("messaging", EngineDefect.CONFIRMS_WITH_ONE_COPY, "MSG-CT-01", "MSG-CT-13", "MSG-CT-14"),
        v("messaging", EngineDefect.LEADER_ONLY_COPY, "MSG-CT-01", "MSG-CT-14"),
        v("messaging", EngineDefect.NO_REDELIVERY_AFTER_RETRY, "MSG-CT-03", "MSG-CT-04", "MSG-CT-05", "MSG-CT-09"),
        v("messaging", EngineDefect.NO_REDELIVERY_AFTER_ABORT, "MSG-CT-03"),
        v("messaging", EngineDefect.DROPS_AFTER_MAX_DELIVERIES, "MSG-CT-04"),
        v("messaging", EngineDefect.ONE_ROLE_ONLY, "MSG-CT-02", "MSG-CT-05", "MSG-CT-06", "MSG-CT-07", "MSG-CT-14"),
        v("messaging", EngineDefect.ACKNOWLEDGE_REMOVES_FOR_ALL_ROLES, "MSG-CT-05"),
        v("messaging", EngineDefect.IGNORES_RELATION_TYPE, "MSG-CT-05", "MSG-CT-15"),
        v("messaging", EngineDefect.EMPTIES_BODY_ON_REDELIVERY, "MSG-CT-09", "MSG-CT-15"),
        v("messaging", EngineDefect.DROPS_WHILE_CONSUMERS_DOWN, "MSG-CT-06", "MSG-CT-07", "MSG-CT-14"),
        v("messaging", EngineDefect.SUBSCRIPTION_STARTS_AT_FIRST_RECEIVE, "MSG-CT-07"),
        v("messaging", EngineDefect.DROPS_HEADERS, "MSG-CT-08"),
        v("messaging", EngineDefect.CHANGES_KEY, "MSG-CT-08"),
        v("messaging", EngineDefect.CHANGES_BODY, "MSG-CT-09"),
        v("messaging", EngineDefect.CHANGES_TYPE, "MSG-CT-09", "MSG-CT-15"),
        v("messaging", EngineDefect.INTAKE_IGNORES_TYPE, "MSG-CT-15"),
        v("messaging", EngineDefect.INTAKE_IGNORES_BODY, "MSG-CT-15"),
        v("messaging", EngineDefect.RENAMES_SUBSCRIPTION, "MSG-CT-11", "MSG-CT-15"),
        v("messaging", EngineDefect.ACCEPTS_VIOLATING_TARGET, "MSG-CT-10", "MSG-CT-12"),
        v("messaging", EngineDefect.DEVIATION_STILL_CHECKED, "MSG-CT-10"),
        v("messaging", EngineDefect.IGNORES_MISSING_READ_RIGHT, "MSG-CT-10"),
        v("messaging", EngineDefect.CREATES_BEFORE_REJECTING, "MSG-CT-10"),
        v("messaging", EngineDefect.ERROR_WITHOUT_SETTING, "MSG-CT-10", "MSG-CT-12"),
        v("messaging", EngineDefect.ERROR_WITHOUT_TARGET, "MSG-CT-10", "MSG-CT-12"),
        v("messaging", EngineDefect.UNREACHABLE_AS_INVALID, "MSG-CT-12"),
        v("messaging", EngineDefect.UNREACHABLE_THEN_UNCHECKED, "MSG-CT-12"),
        v("observability", EngineDefect.ADDS_ATTRIBUTE, "OBS-CT-01"),
        v("observability", EngineDefect.CHANGES_NAME, "OBS-CT-01", "OBS-CT-02", "OBS-CT-04"),
        v("observability", EngineDefect.CHANGES_VALUE, "OBS-CT-01"),
        v("observability", EngineDefect.DROPS_LOG_FIELDS, "OBS-CT-01"),
        v("observability", EngineDefect.PARENT_IGNORED, "OBS-CT-02"),
        v("observability", EngineDefect.CURRENT_IGNORED, "OBS-CT-02"),
        v("observability", EngineDefect.THROWS_WHEN_UNREACHABLE, "OBS-CT-03"),
        v("observability", EngineDefect.BLOCKS_WHEN_FULL, "OBS-CT-03"),
        v("observability", EngineDefect.LOG_TIMESTAMP_AT_EXPORT, "OBS-CT-01"),
        v("observability", EngineDefect.END_RESULT_CONSTANT, "OBS-CT-01"),
        v("observability", EngineDefect.UNREGISTER_KEEPS_READING, "OBS-CT-04"),
        v("observability", EngineDefect.UNREGISTER_TWICE_THROWS, "OBS-CT-04"),
        v("observability", EngineDefect.FRESH_SPAN_JOINS_LAST_TRACE, "OBS-CT-02"),
        v("observability", EngineDefect.GAUGE_READ_ONCE, "OBS-CT-04"),
        v("observability", EngineDefect.GAUGE_FAILURE_DROPS_ALL, "OBS-CT-04"),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            val report = MemoryEngineContracts.ports.getValue(it.portId)(it.defect, MemoryEngineContracts.fastTiming)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            val failed = (report.failures + report.errors).associate { it.fixtureId to it.verdict }
            assertEquals(it.failing.associateWith { _ -> it.verdict }, failed, detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jeder Fall jedes Ports ist durch eine Verletzung gedeckt`() = MemoryEngineContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val run = MemoryEngineContracts.ports.getValue(port)(null, MemoryEngineContracts.fastTiming)
            val all = run.cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Fälle ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = EngineDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }
}
