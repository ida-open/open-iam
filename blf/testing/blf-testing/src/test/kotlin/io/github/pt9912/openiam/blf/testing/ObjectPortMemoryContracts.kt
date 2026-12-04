package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.Defect
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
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

    /** Der Fall `OSR-CT-01` gegen den Objektspeicher im Speicher, mit der Verletzung [defect] der Persistenz-Ports. */
    fun runRecordTenant(defect: Defect?): ContractReport =
        ObjectStoreRecordTenantContract.run(ADAPTER) { MemoryPersistence(defect).objectStore() }

    fun runAll(): ContractReport =
        ports.values.map { it(null) }.reduce(ContractReport::plus) + runRecordTenant(null)

    /** Die Fixture-Kennungen je Port, die dieses Testkit für die Objekt-Ports führt. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        ObjectCommandScenarios.PORT_ID to (1..16).map { "OCP-SC-%02d".format(it) },
        ObjectQueryScenarios.PORT_ID to (1..7).map { "OQP-SC-%02d".format(it) },
        ObjectStoreRecordTenantContract.PORT_ID to listOf("OSR-CT-01"),
    )
}
