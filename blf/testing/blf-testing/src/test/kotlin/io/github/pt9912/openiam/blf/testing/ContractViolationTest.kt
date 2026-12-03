package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.Defect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jeder Fall wird rot, wenn das Testdouble die Zusage bricht, die er prüft (SPEC-299 Nr. 2 c)): je Verletzung der
 * Port, in den sie eingespielt ist, und genau die Fälle, die rot werden müssen. Die Menge ist gleich, nicht Teilmenge:
 * ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall, der die Zusage nicht prüft.
 */
class ContractViolationTest {
    private class Violation(val portId: String, val defect: Defect, val failing: Set<String>)

    private fun v(portId: String, defect: Defect, vararg failing: String) = Violation(portId, defect, failing.toSet())

    private val violations = listOf(
        v("unit-of-work", Defect.ABORT_ERROR_WRAPPED, "PERS-CT-01"),
        v("unit-of-work", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-03"),
        v("unit-of-work", Defect.COMMIT_FAILURE_SWALLOWED, "PERS-CT-03"),
        v("unit-of-work", Defect.COMMIT_APPLIED_ON_UNAVAILABLE, "PERS-CT-03"),
        v("unit-of-work", Defect.COMMIT_WRONG_KIND, "PERS-CT-03"),
        v("unit-of-work", Defect.LOCK_NOT_HELD, "ISO-07"),
        v("unit-of-work", Defect.LOCK_IGNORES_TENANT, "ISO-07"),
        v("object-store", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("object-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-04"),
        v("object-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03"),
        v("object-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("relation-store", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("relation-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-04"),
        v("relation-store", Defect.IGNORES_TENANT_SELECTION, "ISO-01"),
        v("relation-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("outbox-store", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("outbox-store", Defect.CHANGES_VALUE, "PERS-CT-01", "ISO-01"),
        v("outbox-store", Defect.IGNORES_TENANT_WRITE, "ISO-01"),
        v("recalculation-store", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("recalculation-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-06"),
        v("recalculation-store", Defect.DUE_IGNORES_NEXT_RUN, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_LEASE, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_LIMIT, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_LOCKS, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_TENANT, "PERS-CT-12", "ISO-06"),
        v("recalculation-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03"),
        v("recalculation-store", Defect.IGNORES_TENANT_SELECTION, "ISO-02"),
        v("recalculation-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("record-store", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("record-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-09"),
        v("record-store", Defect.UPDATE_CREATES_RECORD, "PERS-CT-09"),
        v("record-store", Defect.LOCK_NOT_HELD, "PERS-CT-09"),
        v("record-store", Defect.LOCK_NO_PRIORITY, "PERS-CT-09"),
        v("record-store", Defect.LOCK_NO_REENTRY, "PERS-CT-09"),
        v("record-store", Defect.NULLS_FIRST, "PERS-CT-10"),
        v("record-store", Defect.IGNORES_TO_BOUND, "PERS-CT-10"),
        v("record-store", Defect.CASE_INSENSITIVE, "PERS-CT-14"),
        v("record-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03", "ISO-04"),
        v("record-store", Defect.IGNORES_TENANT_SELECTION, "ISO-02"),
        v("record-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("tenant-registry", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("tenant-registry", Defect.CHANGES_VALUE, "PERS-CT-01", "PERS-CT-11"),
        v("tenant-registry", Defect.LOCK_NOT_HELD, "PERS-CT-11", "ISO-07"),
        v("tenant-registry", Defect.LOCK_NO_PRIORITY, "PERS-CT-11"),
        v("tenant-registry", Defect.LOCK_IGNORES_TENANT, "ISO-07"),
        v("audit-log", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-07"),
        v("audit-log", Defect.HEAD_NOT_LOCKED, "PERS-CT-07"),
        v("audit-log", Defect.CHAIN_SHARED, "ISO-06"),
        v("secret", Defect.SCOPE_IGNORED, "SPV-CT-01"),
        v("secret", Defect.VALUE_CACHED, "SPV-CT-02"),
        v("secret", Defect.EMPTY_ON_UNKNOWN, "SPV-CT-03"),
        v("secret", Defect.VALUE_IN_MESSAGE, "SPV-CT-03"),
        v("secret", Defect.EMPTY_ON_UNREACHABLE, "SPV-CT-03"),
        v("secret", Defect.UNREACHABLE_VALUE_IN_MESSAGE, "SPV-CT-03"),
        v("clock", Defect.CLOCK_CACHED, "CLK-CT-01"),
    )

    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            val report = MemoryContracts.ports.getValue(it.portId)(it.defect, MemoryContracts.fastTiming)
            val failing = report.failures.map { failure -> failure.fixtureId }.toSet()
            assertEquals(it.failing, failing, report.failures.joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" })
        }
    }

    @TestFactory
    fun `jeder Fall jedes Ports ist durch mindestens eine Verletzung gedeckt`() = MemoryContracts.ports.keys.map { portId ->
        DynamicTest.dynamicTest(portId) {
            val covered = violations.filter { it.portId == portId }.flatMap { it.failing }.toSet()
            val all = MemoryContracts.ports.getValue(portId)(null, MemoryContracts.fastTiming).cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Fälle ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = Defect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) { assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt") }
    }
}
