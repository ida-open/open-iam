package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyQuery
import io.github.pt9912.openiam.blf.testing.memory.PolicyQueryAnswerDefect
import io.github.pt9912.openiam.blf.testing.memory.PolicyQueryDefect

/** Der Einstieg von `PolicyQueryPort` gegen das Testdouble im Speicher, mit einer Verletzung je Liste. */
internal object PolicyQueryMemoryContracts {
    const val ADAPTER = "memory"

    fun run(defect: PolicyQueryDefect?, answerDefect: PolicyQueryAnswerDefect? = null): ContractReport =
        PolicyQueryScenarios.run(ADAPTER) {
            MemoryPolicyQuery(defect, answerDefect = answerDefect).let { PolicyQuerySubject(it, it) }
        }

    fun runAll(): ContractReport = run(null)

    /** Die Fixture-Kennungen, die dieses Testkit für den Port führt. */
    val expectedFixtures: Map<String, List<String>> =
        mapOf(PolicyQueryScenarios.PORT_ID to PolicyQueryScenarios.fixtureIds)
}
