package io.github.pt9912.openiam.blf.testing

import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Quelle des Berichts von `make contract-test` (SPEC-081): Die Fälle jedes Ports laufen gegen das vertragskonforme
 * Testdouble im Speicher. Nennt die Umgebungsvariable OPENIAM_CONTRACT_BERICHT ein Verzeichnis, schreibt der Test dort
 * `contract-test.json` und `contract-test.xml`.
 */
class ContractGateTest {
    @Test
    fun `jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble`() {
        val report = MemoryContracts.ports.values.map { it(null, ContractTiming()) }.reduce(ContractReport::plus)
        System.getenv("OPENIAM_CONTRACT_BERICHT")?.let { write(Path.of(it), report) }
        report.assertPassed()
    }

    @Test
    fun `der Bericht fuehrt je Port genau die Fixture-Kennungen, die der Port fuehrt`() {
        val report = MemoryContracts.ports.values.map { it(null, ContractTiming()) }.reduce(ContractReport::plus)
        val byPort = report.cases.groupBy { it.portId }.mapValues { (_, cases) -> cases.map { it.fixtureId } }
        assertEquals(MemoryContracts.ports.keys, byPort.keys)
        byPort.forEach { (portId, ids) -> assertEquals(ids.toSet().size, ids.size, "doppelter Fall in $portId") }
    }

    private fun write(directory: Path, report: ContractReport) {
        Files.createDirectories(directory)
        Files.writeString(directory.resolve("contract-test.json"), report.toJson())
        Files.writeString(directory.resolve("contract-test.xml"), report.toJUnitXml())
    }
}
