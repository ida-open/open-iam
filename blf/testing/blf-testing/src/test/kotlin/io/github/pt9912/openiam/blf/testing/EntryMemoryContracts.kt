package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.EntryDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryBackgroundWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryLifecycle
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecalculationJobs

/** Die Szenarien der Einstiegs-Ports des Kerns gegen Testdoubles im Speicher, mit einer [EntryDefect]. */
internal object EntryMemoryContracts {
    const val ADAPTER = MemoryContracts.ADAPTER

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val ports: Map<String, (EntryDefect?) -> ContractReport> = linkedMapOf(
        BackgroundWorkScenarios.PORT_ID to { defect ->
            val owned = if (defect == EntryDefect.WORK_ISSUER_UNOWNED_INSTALLATION) {
                MemoryBackgroundWork.KERNEL_WORK - MemoryBackgroundWork.SECURITY_WORK
            } else MemoryBackgroundWork.KERNEL_WORK
            BackgroundWorkScenarios.run(ADAPTER) {
                MemoryBackgroundWork(defect, owned).let { BackgroundWorkSubject(it, it) }
            }
        },
        RecalculationJobScenarios.PORT_ID to { defect ->
            RecalculationJobScenarios.run(ADAPTER) {
                MemoryRecalculationJobs(defect).let { RecalculationJobSubject(it, it) }
            }
        },
        LifecycleScenarios.PORT_ID to { defect ->
            LifecycleScenarios.runWithParticipants(ADAPTER) {
                MemoryLifecycle(defect).let { LifecycleParticipationSubject(it, it, it.participation) }
            }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)

    /** Die Fixture-Kennungen je Port, die dieses Testkit für die Einstiegs-Ports des Kerns führt. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        BackgroundWorkScenarios.PORT_ID to (1..9).map { "BGW-SC-%02d".format(it) },
        RecalculationJobScenarios.PORT_ID to (1..11).map { "RJP-SC-%02d".format(it) },
        LifecycleScenarios.PORT_ID to (1..23).map { "FLC-SC-%02d".format(it) },
    )
}
