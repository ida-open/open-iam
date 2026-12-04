package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyQuery
import io.github.pt9912.openiam.blf.testing.memory.PolicyQueryDefect

/** Der Einstieg von `PolicyQueryPort` gegen das Testdouble im Speicher, mit einer [PolicyQueryDefect]. */
internal object PolicyQueryMemoryContracts {
    const val ADAPTER = "memory"

    fun run(defect: PolicyQueryDefect?): ContractReport =
        PolicyQueryScenarios.run(ADAPTER) { MemoryPolicyQuery(defect).let { PolicyQuerySubject(it, it) } }

    fun runAll(): ContractReport = run(null)

    /** Die Fixture-Kennungen, die dieses Testkit für den Port führt. */
    val expectedFixtures: Map<String, List<String>> =
        mapOf(PolicyQueryScenarios.PORT_ID to (1..13).map { "PQP-SC-%02d".format(it) })
}
