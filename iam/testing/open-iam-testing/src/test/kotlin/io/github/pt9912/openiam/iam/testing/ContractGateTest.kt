package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Quelle des Berichts dieses Moduls von `make contract-test`: Die Fälle jedes Ports laufen
 * gegen das vertragskonforme Testdouble. Nennt die Umgebungsvariable OPENIAM_CONTRACT_BERICHT ein Verzeichnis,
 * schreibt der Test `open-iam-testing/contract-test.json` und `open-iam-testing/contract-test.xml` darunter;
 * `contract-test.sh` prüft das Katalogverzeichnis und führt die Berichte der Module zusammen. Der Lauf
 * von `make test` setzt die Variable auf einen Ordner des Arbeitsverzeichnisses des Test-Tasks, und
 * `tools/repo/stempel.sh` legt den Bericht neben dem Stempel ab (ADR-0094).
 */
class ContractGateTest {
    private companion object {
        val catalogs by lazy { MemoryContracts.catalogs() }
        val observedCases by lazy { catalogs.flatMap { it.report.cases } }
        val report by lazy {
            ContractReport(observedCases.distinctBy { Triple(it.portId, it.fixtureId, it.adapterId) })
        }

        val drivingIds get() = expectedFixtures.keys - setOf(
            TargetReferencesContract.PORT_ID, IdentitySourceContract.PORT_ID, ProvisioningTargetContract.PORT_ID,
        )

        /**
         * Die Fixture-Kennungen je Port, die dieses Testkit führt. Für `provisioning-target` ist das eine Teilmenge des
         * Katalogs `TGT-CT-01` bis `TGT-CT-17` (SPEC-450 Nr. 10).
         * Grenze: `TGT-CT-07` bis `TGT-CT-10`, `TGT-CT-13`, `TGT-CT-15` und `TGT-CT-17` prüfen Operationen und Felder, die
         * `ProvisioningTarget` nicht führt. Träger: die Zeile `wave-006-adapter` der Roadmap, für `TGT-CT-07` slice-250,
         * für `TGT-CT-08` slice-247, für `TGT-CT-17` slice-510.
         */
        val expectedFixtures: Map<String, List<String>> = linkedMapOf(
            "target-references" to (1..3).map { "REF-CT-%02d".format(it) },
            "identity-source" to (1..5).map { "SRC-CT-%02d".format(it) },
            "driving-adapter" to listOf("ISO-08", "ISO-09"),
            "provisioning-target" to listOf(1, 2, 3, 4, 5, 6, 11, 12, 14, 16).map { "TGT-CT-%02d".format(it) },
            "role-catalog" to (1..15).map { "ROL-SC-%02d".format(it) },
            "role-assignment" to (1..8).map { "ASG-SC-%02d".format(it) },
            "access-offer" to (1..13).map { "OFR-SC-%02d".format(it) },
            "access-grant" to (1..6).map { "GRT-SC-%02d".format(it) },
            "deputy" to (1..13).map { "DEP-SC-%02d".format(it) },
            "sod-exception" to (1..9).map { "SOD-SC-%02d".format(it) },
            "access-report" to (1..10).map { "RPT-SC-%02d".format(it) },
            "access-request" to (1..9).map { "ARQ-SC-%02d".format(it) },
            "recertification" to (1..7).map { "REC-SC-%02d".format(it) },
            "target-mapping" to (1..9).map { "MAP-SC-%02d".format(it) },
            "target-adoption" to (1..11).map { "ADP-SC-%02d".format(it) },
            "provisioning-order" to (1..16).map { "POR-SC-%02d".format(it) },
            "inventory" to (1..7).map { "INV-SC-%02d".format(it) },
        )
    }

    /** @spec OWN-ADAPTER-06 */
    @Test
    fun `der Maven-Verbraucher besteht mit genau den erwarteten roten Gegenfällen`() {
        val result = Path.of(checkNotNull(System.getProperty("openiam.vertragsverbraucher.ergebnisse")))
        assertEquals(listOf("OWN-ADAPTER-06 SRC-CT-03"), Files.readAllLines(result))
    }

    /**
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-081 Bericht von make contract-test
     */
    @Test
    fun `jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble`() {
        System.getenv("OPENIAM_CONTRACT_BERICHT")?.let { writeCatalogs(Path.of(it).resolve("open-iam-testing"), catalogs) }
        ContractReport(observedCases).assertPassed()
    }

    /** @spec SPEC-299 Nr. 2 Fallkatalog je Port */
    @Test
    fun `die beobachteten Portkataloge behalten ihre Fixture-Kennungen`() {
        val expected = expectedFixtures
        for ((id, entries) in catalogs.groupBy { it.portId }) {
            val entry = entries.singleOrNull() ?: continue
            val wanted = expected[id] ?: continue
            val results = entry.report.cases
            if (results.isNotEmpty() && results.all { it.portId == id } &&
                results.map { it.fixtureId }.distinct().size == results.size
            ) {
                assertEquals(wanted, results.map { it.fixtureId }, id)
            }
        }
        assertTrue(report.cases.map { it.portId }.toSet().containsAll(drivingIds))
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `ein Teil-Fall traegt im Bericht seinen Vermerk, ein ganzer Fall keinen`() {
        val partial = report.cases.filter { it.partial != null }.map { it.portId to it.fixtureId }.toSet()
        val expected = setOf(
            "target-references" to "REF-CT-01",
            "driving-adapter" to "ISO-09",
            "provisioning-target" to "TGT-CT-11",
            "provisioning-target" to "TGT-CT-12",
            "provisioning-target" to "TGT-CT-14",
        ) + mapOf(
            "role-catalog" to listOf(2, 3, 5, 6, 7, 10, 11, 14, 15).map { "ROL-SC-%02d".format(it) },
            "access-offer" to listOf(2, 3, 5, 6, 7, 10, 11, 13).map { "OFR-SC-%02d".format(it) },
            "role-assignment" to listOf(1, 2, 5, 6, 7, 8).map { "ASG-SC-%02d".format(it) },
            "access-grant" to listOf(1, 2, 4, 5, 6).map { "GRT-SC-%02d".format(it) },
            "deputy" to listOf(1, 2, 3, 4, 5, 6, 7, 10, 11, 12, 13).map { "DEP-SC-%02d".format(it) },
            "sod-exception" to (1..9).map { "SOD-SC-%02d".format(it) },
            "access-report" to listOf(1, 2, 3, 5, 7, 8, 9).map { "RPT-SC-%02d".format(it) },
            "access-request" to (1..8).map { "ARQ-SC-%02d".format(it) },
            "recertification" to (1..6).map { "REC-SC-%02d".format(it) },
            "target-mapping" to (1..9).map { "MAP-SC-%02d".format(it) },
            "target-adoption" to (1..11).map { "ADP-SC-%02d".format(it) },
            "provisioning-order" to (1..16).filterNot { it in 2..3 }.map { "POR-SC-%02d".format(it) },
            "inventory" to (1..7).map { "INV-SC-%02d".format(it) },
        ).flatMap { (port, ids) -> ids.map { port to it } }
        val observed = report.cases.map { it.portId to it.fixtureId }.toSet()
        assertEquals(expected.intersect(observed), partial)
        if ("target-references" to "REF-CT-01" in observed) {
            assertTrue(report.toJson().contains("\"teil\":\"Namen in anderer Schreibweise nicht geprüft"), report.toJson())
        }
        if ("driving-adapter" to "ISO-09" in observed) {
            assertTrue(report.toJson().contains("\"teil\":\"ohne das Ereignis ISSUER_TENANT_REJECTED"), report.toJson())
        }
    }

    /** @spec SPEC-081 JUnit XML */
    @Test
    fun `alle Ports unter einer adapterId ergeben je Port eindeutige classname und name im JUnit XML`() {
        val xml = report.toJUnitXml()
        val keys = Regex("<testcase classname=\"([^\"]*)\" name=\"([^\"]*)\"").findAll(xml).map { it.value }.toList()
        assertEquals(report.cases.size, keys.size)
        assertEquals(keys.size, keys.toSet().size, "doppelte testcase-Kombination")
    }
}
