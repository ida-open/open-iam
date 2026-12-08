package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect
import io.github.pt9912.openiam.blf.testing.memory.memoryObjectPorts

/** Die Szenarien der Objekt-Ports gegen das Testdouble im Speicher, mit einer [ObjectPortDefect]. */
internal object ObjectPortMemoryContracts {
    const val ADAPTER = MemoryContracts.ADAPTER

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val ports: Map<String, (ObjectPortDefect?) -> ContractReport> = linkedMapOf(
        ObjectCommandScenarios.PORT_ID to { defect ->
            ObjectCommandScenarios.run(ADAPTER) { memoryObjectPorts(defect) }
        },
        ObjectQueryScenarios.PORT_ID to { defect ->
            ObjectQueryScenarios.run(ADAPTER) { memoryObjectPorts(defect) }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)

    /** Die Fixture-Kennungen je Port, die dieses Testkit für die Objekt-Ports führt. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        ObjectCommandScenarios.PORT_ID to (1..26).map { "OCP-SC-%02d".format(it) },
        ObjectQueryScenarios.PORT_ID to (1..7).map { "OQP-SC-%02d".format(it) },
    )
}
