package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.DrivingDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryAllowlist
import io.github.pt9912.openiam.blf.testing.memory.MemoryOperatorBindings
import io.github.pt9912.openiam.blf.testing.memory.MemoryRuntime
import io.github.pt9912.openiam.blf.testing.memory.MemoryUndeterminedValues

/** Die Szenarien der Driving Ports ohne Träger gegen Testdoubles im Speicher, mit einer [DrivingDefect]. */
internal object DrivingMemoryContracts {
    const val ADAPTER = MemoryContracts.ADAPTER

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val ports: Map<String, (DrivingDefect?) -> ContractReport> = linkedMapOf(
        RuntimeScenarios.PORT_ID to { defect ->
            RuntimeScenarios.run(ADAPTER) { MemoryRuntime(defect).let { RuntimeSubject(it, it) } }
        },
        AllowlistScenarios.PORT_ID to { defect ->
            AllowlistScenarios.run(ADAPTER) { MemoryAllowlist(defect).let { AllowlistSubject(it, it) } }
        },
        OperatorBindingScenarios.PORT_ID to { defect ->
            OperatorBindingScenarios.run(ADAPTER) {
                MemoryOperatorBindings(defect).let { OperatorBindingSubject(it, it) }
            }
        },
        UndeterminedValueScenarios.PORT_ID to { defect ->
            UndeterminedValueScenarios.run(ADAPTER) {
                MemoryUndeterminedValues(defect).let { UndeterminedValueSubject(it, it) }
            }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)

    /** Die Fixture-Kennungen je Port, die dieses Testkit für die Driving Ports ohne Träger führt. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        RuntimeScenarios.PORT_ID to (1..12).map { "BLR-SC-%02d".format(it) },
        AllowlistScenarios.PORT_ID to (1..10).map { "ALW-SC-%02d".format(it) },
        OperatorBindingScenarios.PORT_ID to (1..10).map { "OBP-SC-%02d".format(it) },
        UndeterminedValueScenarios.PORT_ID to (1..11).map { "UVP-SC-%02d".format(it) },
    )
}
