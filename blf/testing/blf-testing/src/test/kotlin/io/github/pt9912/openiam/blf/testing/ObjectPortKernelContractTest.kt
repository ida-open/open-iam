package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.testing.ObjectCommandScenarios
import io.github.pt9912.openiam.blf.testing.ObjectQueryScenarios
import io.github.pt9912.openiam.blf.testing.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

class ObjectPortKernelContractTest {
    @TestFactory
    fun `allgemeine Objektbefehle und Abfragen gegen den Kern`(): List<DynamicTest> {
        val subject = { ObjectPortKernelFixture().subject() }
        val report = ObjectCommandScenarios.runObjectAndRelations("blf-engine", subject) +
            ObjectQueryScenarios.run("blf-engine", subject)
        return report.cases.map { result ->
            DynamicTest.dynamicTest(result.fixtureId) { assertEquals(Verdict.PASS, result.verdict, result.detail) }
        }
    }
}
