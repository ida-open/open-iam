package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import io.github.pt9912.openiam.blf.testing.memory.PolicyDefect

/** Die Einstiege der Policy-Ports und der Systemrollen gegen Testdoubles im Speicher, je Fall mit einer [PolicyDefect]. */
internal object PolicyMemoryContracts {
    const val ADAPTER = "memory"

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val ports: Map<String, (PolicyDefect?) -> ContractReport> = linkedMapOf(
        PolicyContract.PORT_ID to { defect ->
            PolicyContract.run(ADAPTER) { MemoryPolicySystem(defect).policy() }
        },
        PolicyDataSourceContract.PORT_ID to { defect ->
            PolicyDataSourceContract.run(ADAPTER) { MemoryPolicySystem(defect).dataSource() }
        },
        SystemRoleContract.PORT_ID to { defect ->
            SystemRoleContract.run(ADAPTER) { MemoryPolicySystem(defect).systemRoles() }
        },
        CursorKeyContract.PORT_ID to { defect ->
            CursorKeyContract.run(ADAPTER) { MemoryPolicySystem(defect).cursorKeys() }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)
}
