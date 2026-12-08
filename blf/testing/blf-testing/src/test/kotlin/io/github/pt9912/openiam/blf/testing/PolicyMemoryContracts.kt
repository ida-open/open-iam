package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicySystem
import io.github.pt9912.openiam.blf.testing.memory.ModuleScopeFault
import io.github.pt9912.openiam.blf.testing.memory.PolicyDefect

/**
 * Die Einstiege der Policy-Ports, der Systemrollen und der Verträge nach SPEC-388 Nr. 1 mit Daten gegen Testdoubles im
 * Speicher, mit einer [PolicyDefect].
 */
internal object PolicyMemoryContracts {
    const val ADAPTER = "memory"

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val portEntries: List<Pair<String, (PolicyDefect?) -> ContractReport>> = listOf(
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

    val ports = portEntries.toMap()

    /** Technische portId und ausführbarer Fallkatalog im Verzeichnis der Modulverträge (SPEC-388 Nr. 1 f)). */
    val moduleEntries: List<Pair<String, (PolicyDefect?, ModuleScopeFault?) -> ContractReport>> = listOf(
        RightsChangeGuardContract.PORT_ID to { defect, scopeFault ->
            RightsChangeGuardContract.run(ADAPTER) { MemoryPolicySystem(defect, scopeFault).rightsGuard() }
        },
        PolicyModelCompilerContract.PORT_ID to { defect, scopeFault ->
            PolicyModelCompilerContract.run(ADAPTER) { MemoryPolicySystem(defect, scopeFault).modelCompiler() }
        },
        CalculatedValuePreviewContract.PORT_ID to { defect, scopeFault ->
            CalculatedValuePreviewContract.run(ADAPTER) { MemoryPolicySystem(defect, scopeFault).preview() }
        },
        EffectiveRoleSourceContract.PORT_ID to { defect, scopeFault ->
            EffectiveRoleSourceContract.run(ADAPTER) { MemoryPolicySystem(defect, scopeFault).effectiveRoles() }
        },
        PlannedRelationSourceContract.PORT_ID to { defect, scopeFault ->
            PlannedRelationSourceContract.run(ADAPTER) { MemoryPolicySystem(defect, scopeFault).plannedRelations() }
        },
        ResponsibilitySourceContract.PORT_ID to { defect, scopeFault ->
            ResponsibilitySourceContract.run(ADAPTER) { MemoryPolicySystem(defect, scopeFault).responsibilities() }
        },
    )

    val modules by lazy { registerModules(*moduleEntries.toTypedArray()) }

    fun registerModules(
        vararg entries: Pair<String, (PolicyDefect?, ModuleScopeFault?) -> ContractReport>,
    ): Map<String, (PolicyDefect?, ModuleScopeFault?) -> ContractReport> = buildMap {
        for ((id, run) in entries) {
            check(!containsKey(id)) { "doppelte Modulvertragskennung $id" }
            put(id, run)
        }
    }

    val all: Map<String, (PolicyDefect?) -> ContractReport> by lazy {
        ports + modules.mapValues { (_, run) -> { defect: PolicyDefect? -> run(defect, null) } }
    }}
