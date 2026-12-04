package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import io.github.pt9912.openiam.blf.testing.memory.PolicyDefect

/**
 * Die Einstiege der Policy-Ports, der Systemrollen und der Verträge nach SPEC-388 Nr. 1 mit Daten gegen Testdoubles im
 * Speicher, mit einer [PolicyDefect].
 */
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
        RightsChangeGuardContract.PORT_ID to { defect ->
            RightsChangeGuardContract.run(ADAPTER) { MemoryPolicySystem(defect).rightsGuard() }
        },
        PolicyModelCompilerContract.PORT_ID to { defect ->
            PolicyModelCompilerContract.run(ADAPTER) { MemoryPolicySystem(defect).modelCompiler() }
        },
        CalculatedValuePreviewContract.PORT_ID to { defect ->
            CalculatedValuePreviewContract.run(ADAPTER) { MemoryPolicySystem(defect).preview() }
        },
        EffectiveRoleSourceContract.PORT_ID to { defect ->
            EffectiveRoleSourceContract.run(ADAPTER) { MemoryPolicySystem(defect).effectiveRoles() }
        },
        PlannedRelationSourceContract.PORT_ID to { defect ->
            PlannedRelationSourceContract.run(ADAPTER) { MemoryPolicySystem(defect).plannedRelations() }
        },
        ResponsibilitySourceContract.PORT_ID to { defect ->
            ResponsibilitySourceContract.run(ADAPTER) { MemoryPolicySystem(defect).responsibilities() }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)
}
