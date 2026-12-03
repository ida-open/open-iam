package io.github.pt9912.openiam.blf.testing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Die Fälle von Prozess, Messaging und Observability bestehen gegen das vertragskonforme Testdouble. */
class EngineContractsTest {
    private val report: ContractReport by lazy {
        MemoryEngineContracts.ports.values.map { it(null, ContractTiming()) }.reduce(ContractReport::plus)
    }

    @Test
    fun `jeder Fall besteht gegen das vertragskonforme Testdouble`() = report.assertPassed()

    @Test
    fun `der Bericht fuehrt je Port genau die Fixture-Kennungen der Liste`() {
        val byPort = report.cases.groupBy { it.portId }.mapValues { (_, cases) -> cases.map { it.fixtureId } }
        assertEquals(MemoryEngineContracts.expectedFixtures, byPort)
    }
}
