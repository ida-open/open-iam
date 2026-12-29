package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.testing.ContractEnvironment
import io.github.pt9912.openiam.blf.testing.Verdict
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.FieldKey
import io.github.pt9912.openiam.iam.api.IdentitySource
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.SourceRequest
import io.github.pt9912.openiam.iam.api.SourceSnapshot
import io.github.pt9912.openiam.iam.testing.memory.MemoryIdentitySource
import io.github.pt9912.openiam.iam.testing.memory.MemorySourceFixture
import java.io.IOException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class AdapterFailureTest {
    private val outages = listOf(
        TransactionFailed(TransactionFailed.Kind.UNAVAILABLE),
        TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN),
    )

    /**
     * @spec SPEC-087
     * @spec SPEC-299 Nr. 2 c)
     */
    @Test
    fun `Fehler beim Lesen und bei fieldKeys bleiben vom erwarteten Fehler der Quelle unterscheidbar`() {
        val failures = outages + IllegalStateException("kaputt") + TransactionFailed(TransactionFailed.Kind.CONFLICT)
        assertAll(failures.map { failure ->
            {
                val report = IdentitySourceContract.run("Quelle") {
                    val fixture = MemorySourceFixture(supportsAmbiguousValue = false)
                    val tenant = TenantId("contract-a")
                    val binding = OperatorBinding(tenant, "binding-1", BindingKind.SOURCE, "successfactors")
                    val source = MemoryIdentitySource(fixture, null, "successfactors")
                    val adapter = object : IdentitySource by source {
                        override fun open(
                            tenantId: TenantId,
                            binding: OperatorBinding,
                            request: SourceRequest,
                        ): SourceSnapshot {
                            if (fixture.unreachable || fixture.records.isEmpty()) throw failure
                            return source.open(tenantId, binding, request)
                        }

                        override fun fieldKeys(columns: List<String>): List<FieldKey> {
                            if (fixture.unreachable) throw failure
                            return source.fieldKeys(columns)
                        }
                    }
                    IdentitySourceSubject(adapter, fixture, tenant, binding)
                }
                val expected = if (failure in outages) Verdict.ERROR else Verdict.FAIL
                assertAll(listOf("SRC-CT-02", "SRC-CT-03", "SRC-CT-04").map { id ->
                    {
                        val case = report.cases.single { it.fixtureId == id }
                        assertEquals(expected, case.verdict, "$failure · $case")
                        assertEquals("${failure.javaClass.simpleName}: ${failure.message}", case.detail, id)
                        assertEquals(id == "SRC-CT-04" && expected == Verdict.FAIL, case.partial != null, id)
                    }
                })
            }
        })
    }

    /** @spec SPEC-087 */
    @Test
    fun `eine Ausnahme beim Lesen des Schreibzaehlers ist ein Fehler des Mittels`() {
        val report = MemoryContracts.target(controls = { fixture ->
            object : TargetFixture by fixture, ContractEnvironment by fixture {
                private var armed = false

                override fun loseNextCreationResponse() {
                    fixture.loseNextCreationResponse()
                    armed = true
                }

                override fun writes(): List<TargetWrite> {
                    if (armed) error("Schreibzähler")
                    return fixture.writes()
                }
            }
        })
        val case = report.cases.single { it.fixtureId == "TGT-CT-06" }
        assertEquals(Verdict.ERROR, case.verdict, case.detail)
        assertTrue(case.detail.orEmpty().contains("IllegalStateException: Schreibzähler"), case.detail)
    }

    /**
     * @spec SPEC-087
     * @spec TGT-CT-06
     */
    @Test
    fun `die Wiederholung nach verlorener Antwort verdeckt keinen Ausfall der Transaktion`() {
        val failures = outages + IOException("Antwort verloren")
        assertAll(failures.map { failure ->
            {
                val report = MemoryContracts.target(wrap = { target, _ ->
                    object : ProvisioningTarget by target {
                        override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
                            val result = target.apply(command, session)
                            if (result.failure?.errorClass == ConnectorFailure.ErrorClass.OUTCOME_UNKNOWN) throw failure
                            return result
                        }
                    }
                })
                val case = report.cases.single { it.fixtureId == "TGT-CT-06" }
                assertEquals(if (failure is IOException) Verdict.PASS else Verdict.ERROR, case.verdict, "$failure")
            }
        })
    }
}
