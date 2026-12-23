package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeletionLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryLookupKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymVault
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymizationRuns
import io.github.pt9912.openiam.blf.testing.memory.MemoryReidentification
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.PseudonymDefect
import io.github.pt9912.openiam.blf.testing.memory.RepetitionDefect
import io.github.pt9912.openiam.blf.testing.memory.ReidentificationPersonDefect

/** Die Einstiege der Ports von Pseudonymisierung und Ablage gegen die Testdoubles; je Fall ein frischer Aufbau. */
internal object PseudonymContracts {
    private const val ADAPTER = MemoryContracts.ADAPTER

    private fun vault(defect: PseudonymDefect?, timing: ContractTiming): PseudonymVaultSubject {
        val manual = timing.onManualClock()
        val database = MemoryDatabase(null, manual.clock, manual.deadline)
        return PseudonymVaultSubject(MemoryUnitOfWork(database), MemoryPseudonymVault(defect), manual)
    }

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val portEntries: List<Pair<String, (PseudonymDefect?, ContractTiming) -> ContractReport>> = listOf(
        PseudonymKeyContract.PORT_ID to { defect, _ ->
            PseudonymKeyContract.run(ADAPTER) { MemoryPseudonymKeys(defect).let { PseudonymKeySubject(it, it) } }
        },
        PseudonymVaultContract.PORT_ID to { defect, timing ->
            PseudonymVaultContract.run(ADAPTER) { vault(defect, timing) }
        },
        LookupKeyContract.PORT_ID to { defect, _ ->
            LookupKeyContract.run(ADAPTER) { MemoryLookupKeys(defect).let { LookupKeySubject(it, it) } }
        },
        DeletionLogContract.PORT_ID to { defect, _ ->
            DeletionLogContract.run(ADAPTER) { MemoryDeletionLog(defect).let { DeletionLogSubject(it, it) } }
        },
        MarkArchiveContract.PORT_ID to { defect, _ ->
            MarkArchiveContract.run(ADAPTER) { MemoryMarkArchive(defect).let { MarkArchiveSubject(it, it) } }
        },
        ReidentificationScenarios.PORT_ID to { defect, _ ->
            ReidentificationScenarios.run(ADAPTER) {
                MemoryReidentification(defect).let { ReidentificationSubject(it, it) }
            }
        },
        PseudonymizationRunScenarios.PORT_ID to { defect, _ ->
            PseudonymizationRunScenarios.run(ADAPTER) {
                MemoryPseudonymizationRuns(defect).let { PseudonymizationRunSubject(it, it) }
            }
        },
    )

    val ports = portEntries.toMap()

    /**
     * Der Lauf von [portId] mit der Verletzung [defect] aus einem der drei Kataloge: `PseudonymDefect` in jedem Port,
     * `ReidentificationPersonDefect` allein in `ReidentificationPort`, `RepetitionDefect` in beiden Ports.
     */
    fun run(portId: String, defect: Enum<*>, timing: ContractTiming): ContractReport = when (defect) {
        is ReidentificationPersonDefect -> ReidentificationScenarios.run(ADAPTER) {
            MemoryReidentification(null, personDefect = defect).let { ReidentificationSubject(it, it) }
        }
        is RepetitionDefect -> runRepetition(portId, defect)
        else -> ports.getValue(portId)(defect as PseudonymDefect, timing)
    }

    private fun runRepetition(portId: String, defect: RepetitionDefect): ContractReport = when (portId) {
        ReidentificationScenarios.PORT_ID -> ReidentificationScenarios.run(ADAPTER) {
            MemoryReidentification(null, repetitionDefect = defect).let { ReidentificationSubject(it, it) }
        }
        PseudonymizationRunScenarios.PORT_ID -> PseudonymizationRunScenarios.run(ADAPTER) {
            MemoryPseudonymizationRuns(null, defect).let { PseudonymizationRunSubject(it, it) }
        }
        else -> error("$portId führt keine Verletzung der Wiederholung")
    }

    /** Die Fixture-Kennungen je Port, die dieses Testkit für die Ports von Pseudonymisierung und Ablage führt. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        "pseudonym-key" to listOf("PKP-CT-01", "PKP-CT-02", "PKP-CT-03", "PKP-CT-04", "PKP-CT-05", "ISO-01"),
        "pseudonym-vault" to listOf(
            "VLT-CT-01", "VLT-CT-02", "VLT-CT-03", "VLT-CT-04", "VLT-CT-05", "VLT-CT-06", "VLT-CT-07",
            "ISO-01", "ISO-02", "ISO-03", "ISO-04", "ISO-06",
        ),
        "lookup-key" to listOf("LKP-CT-01", "LKP-CT-02", "LKP-CT-03", "ISO-01"),
        "deletion-log-archive" to listOf("DLA-CT-01", "DLA-CT-02", "ISO-01", "ISO-04", "ISO-06"),
        "durable-mark-archive" to listOf("DMA-CT-01", "DMA-CT-02", "DMA-CT-03", "ISO-01", "ISO-03", "ISO-04"),
        "reidentification" to (1..24).map { "PSEUDO-E2E-006.$it" },
        "pseudonymization-run" to (1..11).map { "PSEUDO-E2E-009.$it" },
    )
}
