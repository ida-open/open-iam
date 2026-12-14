package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der Speicher ohne `PortableRecalculationBlocks` besteht den Vertragslauf von `RecalculationStore`. */
class TypedOnlyStoreContractTest {
    /**
     * @spec SPEC-441 Nr. 6 i)
     * @spec SPEC-441 Nr. 9
     */
    @Test
    fun `der Speicher der Aufträge ohne portablen Zugang besteht den Vertragslauf`() {
        val subject = MemoryPersistence().recalculationStoreTypedOnly()
        assertFalse(subject.store is PortableRecalculationBlocks)
        val report = RecalculationStoreContract.run("memory-typed-only") {
            MemoryPersistence(timing = MemoryContracts.fastTiming.onManualClock()).recalculationStoreTypedOnly()
        }
        assertEquals(ReportStatus.PASS, report.status, report.failures.toString() + report.errors)
        assertTrue(report.cases.isNotEmpty())
    }
}
