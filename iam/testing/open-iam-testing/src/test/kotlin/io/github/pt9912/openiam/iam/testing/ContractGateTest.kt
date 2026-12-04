package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Quelle des Berichts dieses Moduls von `make contract-test` (SPEC-081, SPEC-299 Nr. 2): Nennt die Umgebungsvariable
 * OPENIAM_CONTRACT_BERICHT ein Verzeichnis, schreibt der Test `open-iam-testing/contract-test.json` und
 * `open-iam-testing/contract-test.xml` darunter, auch ohne Fall; `contract-test.sh` führt die Berichte der Module
 * zusammen und verlangt Fälle in der Summe, nicht je Modul.
 */
class ContractGateTest {
    private companion object {
        /** Der Lauf der Fälle je Port in `open-iam-api`; er ist leer, solange das Modul keinen Fall trägt. */
        val runs: List<() -> ContractReport> = emptyList()

        val report: ContractReport by lazy {
            runs.map { it() }.fold(ContractReport(emptyList()), ContractReport::plus)
        }
    }

    @Test
    fun `kein Fall des Moduls ist gescheitert oder nicht beobachtbar`() {
        System.getenv("OPENIAM_CONTRACT_BERICHT")?.let { write(Path.of(it).resolve("open-iam-testing"), report) }
        val bad = report.failures + report.errors
        assertTrue(bad.isEmpty(), bad.joinToString("\n") { "${it.verdict} ${it.portId} ${it.fixtureId}: ${it.detail}" })
    }

    private fun write(directory: Path, report: ContractReport) {
        Files.createDirectories(directory)
        Files.writeString(directory.resolve("contract-test.json"), report.toJson())
        Files.writeString(directory.resolve("contract-test.xml"), report.toJUnitXml())
    }
}
