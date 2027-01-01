package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryReidentification
import io.github.pt9912.openiam.blf.testing.memory.MemoryRuntime
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.ModuleScopeFault
import io.github.pt9912.openiam.blf.testing.memory.PolicyDefect
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Quelle des Berichts von `make contract-test`: Die Fälle jedes Ports laufen gegen das vertragskonforme
 * Testdouble im Speicher. Nennt die Umgebungsvariable OPENIAM_CONTRACT_BERICHT ein Verzeichnis, schreibt der Test
 * `blf-testing/contract-test.json` und `blf-testing/contract-test.xml` darunter; `contract-test.sh` führt sie mit dem
 * Bericht von `open-iam-testing` zusammen. Der Lauf von `make test` setzt die Variable auf einen Ordner des
 * Arbeitsverzeichnisses des Test-Tasks, und `tools/repo/stempel.sh` legt den Bericht neben dem Stempel ab (ADR-0094).
 */
class ContractGateTest {
    private companion object {
        private val pseudoDriving = setOf(ReidentificationScenarios.PORT_ID, PseudonymizationRunScenarios.PORT_ID)

        val catalogs by lazy {
            val (pseudoDrivingEntries, pseudoDrivenEntries) = PseudonymContracts.portEntries.partition { (id, _) ->
                id in pseudoDriving
            }
            catalogs("driven", MemoryContracts.portEntries) { it(null, ContractTiming()) } +
                catalogs("driven", MemoryEngineContracts.portEntries) { it(null, ContractTiming()) } +
                catalogs("driven", pseudoDrivenEntries) { it(null, ContractTiming()) } +
                GateCatalog("driven", TargetConnectorContract.PORT_ID, FakeConnectorWorld().run().report) +
                pseudoDrivingEntries.map { (id, run) ->
                    val additional = when (id) {
                        ReidentificationScenarios.PORT_ID -> mapOf("core" to ReidentificationScenarios.run("core") {
                            ReidentificationKernelFixture().subject()
                        })
                        PseudonymizationRunScenarios.PORT_ID -> mapOf("core" to coreRunReport)
                        else -> error("Unbekannter Driving Port: $id")
                    }
                    GateCatalog("driving", id, run(null, ContractTiming()), additional)
                } +
                PolicyMemoryContracts.portEntries.map { (id, run) ->
                    val additional = if (id == PolicyContract.PORT_ID) {
                        mapOf("blf-policy" to PolicyContract.run("blf-policy") { ModelContractWorld().subject() })
                    } else emptyMap()
                    GateCatalog("driven", id, run(null), additional)
                } +
                catalogs("module", PolicyMemoryContracts.moduleEntries) { it(null, null) } +
                catalogs("driving", EntryMemoryContracts.portEntries) { it(null) } +
                catalogs("driving", DrivingMemoryContracts.portEntries) { it(null) } +
                GateCatalog("driving", PolicyQueryScenarios.PORT_ID, PolicyQueryMemoryContracts.run(null)) +
                catalogs("driving", ObjectPortMemoryContracts.portEntries) { it(null) } +
                catalogs("driven", AuditMemoryContracts.portEntries) { it(null) } +
                catalogs("driving", AuditDrivingMemoryContracts.portEntries) { it(null) }
        }

        val observedCases by lazy { catalogs.flatMap { it.outcomes } }
        val report by lazy {
            ContractReport(observedCases.distinctBy { Triple(it.portId, it.fixtureId, it.adapterId) })
        }

        private fun <T> catalogs(
            directory: String,
            entries: List<Pair<String, T>>,
            run: (T) -> ContractReport,
        ): List<GateCatalog> = entries.map { (id, runner) -> GateCatalog(directory, id, run(runner)) }

        val drivingIds = pseudoDriving + EntryMemoryContracts.expectedFixtures.keys +
            DrivingMemoryContracts.expectedFixtures.keys + PolicyQueryMemoryContracts.expectedFixtures.keys +
            ObjectPortMemoryContracts.expectedFixtures.keys + AuditDrivingMemoryContracts.expectedFixtures.keys

        val moduleIds = setOf(
            RightsChangeGuardContract.PORT_ID, PolicyModelCompilerContract.PORT_ID,
            CalculatedValuePreviewContract.PORT_ID, EffectiveRoleSourceContract.PORT_ID,
            PlannedRelationSourceContract.PORT_ID, ResponsibilitySourceContract.PORT_ID,
        )

        /** Die Fixture-Kennungen je Port, die dieses Testkit führt. */
        val expectedFixtures: Map<String, List<String>> = linkedMapOf(
            "policy" to (1..19).filter { it != 6 }.map { "POL-CT-%02d".format(it) } +
                listOf("POL-CT-26", "POL-CT-24", "POL-CT-25", "ISO-01", "ISO-03"),
            "policy-data-source" to (1..7).map { "PDS-CT-%02d".format(it) } + "ISO-01",
            "system-role" to (1..3).map { "SRP-CT-%02d".format(it) } + listOf("ISO-01", "ISO-03"),
            "cursor-key" to (1..3).map { "CKP-CT-%02d".format(it) } + listOf("ISO-01", "ISO-03"),
            "unit-of-work" to listOf("PERS-CT-01", "PERS-CT-03", "ISO-07", "PERS-CT-27"),
            "object-store" to listOf(
                "PERS-CT-01", "PERS-CT-04", "PERS-CT-18", "PERS-CT-20", "PERS-CT-21", "PERS-CT-22",
                "ISO-01", "ISO-02", "ISO-03", "ISO-04", "ISO-06",
            ),
            "relation-store" to
                listOf("PERS-CT-01", "PERS-CT-04", "PERS-CT-18", "ISO-01", "ISO-03", "ISO-05", "PERS-CT-28"),
            "stand-cause-store" to listOf("PERS-CT-29", "PERS-CT-18", "ISO-01", "ISO-03"),
            "outbox-store" to
                listOf(
                    "PERS-CT-01", "PERS-CT-05", "PERS-CT-13", "PERS-CT-18", "PERS-CT-23", "ISO-01", "ISO-03", "ISO-06",
                ),
            "recalculation-store" to listOf(
                "PERS-CT-01", "PERS-CT-06", "PERS-CT-12", "PERS-CT-18", "PERS-CT-24", "PERS-CT-25", "PERS-CT-26",
                "ISO-01", "ISO-02", "ISO-03", "ISO-06", "PERS-CT-28",
            ),
            "module-use-store" to listOf("PERS-CT-30"),
            "installation-manifest-store" to listOf("PERS-CT-31", "PERS-CT-32", "PERS-CT-33"),
            "record-store" to listOf(
                "PERS-CT-01", "PERS-CT-09", "PERS-CT-10", "PERS-CT-14", "PERS-CT-18", "ISO-01", "ISO-02", "ISO-03",
                "ISO-04", "PERS-CT-28",
            ),
            "tenant-registry" to listOf("PERS-CT-01", "PERS-CT-11", "PERS-CT-18", "ISO-07"),
            "audit-log" to listOf("PERS-CT-01", "PERS-CT-07", "ISO-06"),
            "audit-chain-store" to
                listOf("PERS-CT-01", "PERS-CT-07", "PERS-CT-16", "PERS-CT-18", "ISO-01", "ISO-03", "ISO-06"),
            "counter-store" to
                listOf("PERS-CT-01", "PERS-CT-02", "PERS-CT-15", "PERS-CT-18", "ISO-01", "ISO-03", "PERS-CT-28"),
            "command-store" to
                listOf("PERS-CT-01", "PERS-CT-08", "PERS-CT-17", "PERS-CT-18", "PERS-CT-19", "ISO-01", "ISO-03"),
            "secret" to listOf("SPV-CT-01", "SPV-CT-02", "SPV-CT-03"),
            "clock" to listOf("CLK-CT-01"),
            TargetConnectorContract.PORT_ID to
                listOf("01", "02", "04", "05", "06", "07", "12", "19", "22", "38").map { "PTC-CT-$it" },
        ) + PseudonymContracts.expectedFixtures + EntryMemoryContracts.expectedFixtures +
            DrivingMemoryContracts.expectedFixtures +
            PolicyQueryMemoryContracts.expectedFixtures + ObjectPortMemoryContracts.expectedFixtures +
            AuditMemoryContracts.expectedFixtures + AuditDrivingMemoryContracts.expectedFixtures
    }

    /**
     * Die Ergebnisdatei des Maven-Verbrauchers nennt genau drei rote Gegenfälle, darunter `OWN-ADAPTER-04` mit
     * `POL-CT-05`, dem Gegenfall der eigenen Umsetzung des Policy-Ports.
     *
     * @spec POL-E2E-019 Vertragsfall OWN-ADAPTER-04
     * @spec LH-FA-50 Vertragsfall OWN-ADAPTER-04
     */
    @Test
    fun `der Maven-Verbraucher besteht mit genau den erwarteten roten Gegenfällen`() {
        val result = Path.of(checkNotNull(System.getProperty("openiam.vertragsverbraucher.ergebnisse")))
        assertEquals(listOf("OWN-ADAPTER-01 SPV-CT-03", "OWN-ADAPTER-02 BLR-SC-06", "OWN-ADAPTER-04 POL-CT-05"), Files.readAllLines(result))
    }

    /**
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-441 Nr. 6 Vertragsfall PERS-CT-12 (due nach eigener Änderung in derselben Transaktion)
     * @spec PERS-CT-29 Sperre, Bestätigung und Suche nach unbekannten Urhebern
     * @spec SPEC-441 Nr. 9 Vertragsfall PERS-CT-30 (Schutz und Ausschluss von Modulen)
     */
    @Test
    fun `jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble`() {
        System.getenv("OPENIAM_CONTRACT_BERICHT")?.let { writeCatalogs(Path.of(it).resolve("blf-testing"), catalogs) }
        ContractReport(observedCases).assertPassed()
    }

    /**
     * Je Port mit genau einem Katalog entspricht die Folge der Fixture-Kennungen der Liste, und die Driving Ports der
     * Liste führen Fälle im Bericht. Ein Port ohne Katalog überspringt der Fall; dass ein Port ohne Fall ein Fehler des
     * Prüfaufbaus ist, belegt er nicht, der Tag nennt allein die gleiche Menge Fälle je Port.
     *
     * @spec SPEC-299 Nr. 2 b)
     * @spec SPEC-299 Nr. 2 d)
     */
    @Test
    fun `die beobachteten Portkataloge behalten ihre Fixture-Kennungen`() {
        val expected = expectedFixtures + MemoryEngineContracts.expectedFixtures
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

    /**
     * @spec SPEC-382 Nr. 5 f) Ausdrückliche Attributfragen des Prozesses in POL-CT-17 und POL-CT-18
     * @spec SPEC-382 Nr. 8 Port-Contract-Fixtures der ausgelieferten Umsetzung
     */
    @Test
    fun `der Policy-Vertrag laeuft mit gleichem Katalog gegen Double und Modell`() {
        val byAdapter = report.cases.filter { it.portId == PolicyContract.PORT_ID }.groupBy { it.adapterId }
        for (adapter in listOf("memory", "blf-policy")) {
            assertEquals(expectedFixtures.getValue(PolicyContract.PORT_ID), byAdapter[adapter]?.map { it.fixtureId })
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `die Modulvertragsfälle tragen keinen Teil-Vermerk`() {
        assertTrue(report.cases.none { it.portId in moduleIds && it.partial != null })
    }

    /**
     * `registerModules` aus der Testquelle wirft bei einer doppelten Kennung eine `IllegalStateException`. Den Fehler
     * des Prüfaufbaus mit Exit 2 für eine doppelt registrierte Kennung hält `make contract-test`, nicht dieser Fall.
     */
    @Test
    fun `eine doppelte Modulvertragskennung scheitert beim Registrieren`() {
        val id = RightsChangeGuardContract.PORT_ID
        val entry = id to { _: PolicyDefect?, _: ModuleScopeFault? -> ContractReport(emptyList()) }
        val failure = assertThrows(IllegalStateException::class.java) {
            PolicyMemoryContracts.registerModules(entry, entry)
        }
        assertEquals("doppelte Modulvertragskennung $id", failure.message)
    }

    /**
     * @spec SPEC-299 Nr. 2 c)
     * @spec SPEC-081
     */
    @Test
    fun `ein Teil-Fall traegt im Bericht seinen Vermerk, ein ganzer Fall keinen`() {
        val partial = report.cases.filter { it.partial != null }.map { it.portId to it.fixtureId }
        val observed = report.cases.map { it.portId to it.fixtureId }.toSet()
        val requiredPartial = setOf(
            "object-store" to "PERS-CT-04", "relation-store" to "PERS-CT-04", "object-store" to "ISO-06",
            "relation-store" to "ISO-05", "record-store" to "PERS-CT-28", "relation-store" to "PERS-CT-28",
            "counter-store" to "PERS-CT-28", "recalculation-store" to "PERS-CT-28",
        )
        assertTrue(partial.containsAll(requiredPartial.intersect(observed)), "$partial")
        assertTrue(report.cases.none { it.portId == "stand-cause-store" && it.partial != null }, "$partial")
        assertTrue(report.cases.none { it.portId == "tenant-registry" && it.partial != null }, "$partial")
        val recordPartial = report.cases.filter { it.portId == "record-store" && it.partial != null }
        assertEquals(listOf("PERS-CT-28"), recordPartial.map { it.fixtureId }.distinct(), "$partial")
        assertTrue(report.cases.none { it.portId == "outbox-store" && it.partial != null }, "$partial")
        val jobsPartial = report.cases.filter { it.portId == "recalculation-store" && it.partial != null }
        assertEquals(listOf("PERS-CT-28"), jobsPartial.map { it.fixtureId }.distinct(), "$partial")
        assertTrue(("unit-of-work" to "ISO-07") !in partial && ("tenant-registry" to "ISO-07") !in partial, "$partial")
        val persistence = listOf("object-store", "relation-store")
        assertTrue(persistence.none { it to "PERS-CT-18" in partial }, "$partial")
        assertTrue(report.cases.none { it.portId == "clock" && it.partial != null })
        if ("object-store" to "PERS-CT-04" in observed) {
            assertTrue(report.toJson().contains("\"teil\":\"ohne RELATION_INVALID"), report.toJson())
        }
    }

    /**
     * @spec SPEC-299 Nr. 2 b) bis d) Adapter, Kennungen und Teil-Vermerke
     * @spec SPEC-081 Bericht je Adapter
     * @spec PSEUDO-E2E-009 Portfälle
     */
    @Test
    fun `der Bericht enthält die Laufszenarien am Double und am Kern mit der Grenze der Portprüfung`() {
        val port = PseudonymizationRunScenarios.PORT_ID
        val byAdapter = catalogs.single { it.portId == port }.outcomes.groupBy { it.adapterId }
        assertEquals(setOf("core", "memory"), byAdapter.keys)
        for ((adapter, cases) in byAdapter) {
            assertEquals(expectedFixtures.getValue(port), cases.map { it.fixtureId }, adapter)
            ContractReport(cases).assertPassed()
            for (case in cases) {
                val partial = case.partial.orEmpty()
                assertTrue("Gruppen" in partial && "MIGRATION" in partial, case.fixtureId)
            }
        }
    }

    /**
     * @spec SPEC-299 Nr. 2 b) bis d) Adapter, Kennungen und Teil-Vermerke
     * @spec SPEC-081 Bericht je Adapter
     * @spec PSEUDO-E2E-006 Portfälle
     * @spec SPEC-239 Nr. 3 bis 4 Anforderung, Entscheidung und Ausführung
     * @spec SPEC-443 Nr. 4 und 5 Wiederholung
     * @spec SPEC-346 Nr. 3 f) Freigabe vor der Einbindung
     */
    @Test
    fun `die Rückführung führt die Fälle auch mit der bisherigen Fixture aus`() {
        val portId = ReidentificationScenarios.PORT_ID
        val limitations = mapOf(
            "PSEUDO-E2E-006.19" to ReidentificationPersonScenarios.UNBOUND,
            "PSEUDO-E2E-006.22" to ReidentificationRepetitionScenarios.OBJECT_LEVEL,
            "PSEUDO-E2E-006.20" to ReidentificationPersonScenarios.NO_LOOKUP_OBSERVATION,
            "PSEUDO-E2E-006.16" to ReidentificationCodeScenarios.NO_RESOLUTION_OBSERVATION,
        )
        val legacyReport = ReidentificationScenarios.run("memory-legacy-fixture") {
            val memory = MemoryReidentification(null)
            val legacy = object : ReidentificationFixture by memory {}
            ReidentificationSubject(memory, legacy)
        }
        legacyReport.assertPassed()
        val byAdapter = report.cases.filter { it.portId == portId }.groupBy { it.adapterId }
        assertEquals(setOf("core", "memory"), byAdapter.keys)
        val expected = expectedFixtures.getValue(portId)
        assertEquals(expected, legacyReport.cases.map { it.fixtureId })
        for ((adapter, cases) in byAdapter) {
            assertEquals(expected, cases.map { it.fixtureId }, adapter)
            ContractReport(cases).assertPassed()
            for ((result, legacy) in cases.zip(legacyReport.cases)) {
                val partial = result.partial.orEmpty()
                assertTrue("Audit" in partial && "Scanner" in partial, result.fixtureId)
                assertTrue(limitations.values.none { it in partial }, result.fixtureId)
                val missing = limitations[result.fixtureId]
                assertEquals(if (missing == null) partial else "$partial; $missing", legacy.partial, result.fixtureId)
            }
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `Laufzeit prüft die Existenzaussagen auch im bisherigen Aufbau`() {
        val report = RuntimeScenarios.run("base-runtime") {
            val adapter = MemoryRuntime(null)
            RuntimeSubject(adapter, object : RuntimeFixture by adapter {})
        }
        val lookup = report.cases.single { it.fixtureId == "BLR-SC-08" }
        assertEquals(Verdict.PASS, lookup.verdict, lookup.detail)
        assertTrue("ohne Existenzaussagen mit ALL_OF_TYPE" in lookup.partial.orEmpty(), lookup.partial)
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `die Szenarien von BusinessLogicRuntime nennen die Regelauswahl je Typ im Teil-Vermerk`() {
        val runtime = report.cases.filter { it.portId == RuntimeScenarios.PORT_ID }
        assertTrue(runtime.isNotEmpty() && runtime.all { "Regelauswahl je Typ" in it.partial.orEmpty() }, "$runtime")
    }

    /** @spec SPEC-081 */
    @Test
    fun `alle Ports unter einer adapterId ergeben je Port eindeutige classname und name im JUnit XML`() {
        val xml = report.toJUnitXml()
        val keys = Regex("<testcase classname=\"([^\"]*)\" name=\"([^\"]*)\"").findAll(xml).map { it.value }.toList()
        assertEquals(report.cases.size, keys.size)
        assertEquals(keys.size, keys.toSet().size, "doppelte testcase-Kombination")
        assertEquals(setOf("memory", "core", "blf-policy"), report.cases.map { it.adapterId }.toSet())
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `ein Adapter mit Pruefung des Geltungsraums und der Installationsform besteht die Faelle von AuditLog`() {
        val checked = AuditLogContract.run("memory-checking") {
            val subject = MemoryPersistence().auditLog()
            AuditLogSubject(subject.unitOfWork, ChainChecking(subject.log), subject.reader, subject.timing)
        }
        checked.assertPassed()
    }

    /** `append` prüft die Kettenkennung und die spezifikationskonforme Form der Installations-Fixture. */
    private class ChainChecking(private val delegate: AuditLog) : AuditLog {
        override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) =
            delegate.append(tx, scope) { head ->
                seal(head).also { record ->
                    val draft = record.event.draft
                    val matches = when (scope) {
                        is TransactionScope.Tenant -> draft.tenantId == scope.tenantId
                        TransactionScope.Installation -> draft.installationId == AuditLogContract.INSTALLATION &&
                            draft.action == "AUDIT_CHECKPOINT" && draft.outcome == "EXECUTED"
                    }
                    check(matches) { "Die Kettenkennung des Ereignisses weicht vom Geltungsraum ab" }
                }
            }
    }
}
