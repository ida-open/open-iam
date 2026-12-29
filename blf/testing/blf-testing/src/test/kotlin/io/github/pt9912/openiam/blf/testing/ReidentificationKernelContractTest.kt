package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ReidentificationKernelContractTest {
    /**
     * @spec SPEC-300 Nr. 3 b) und d) Code und gespeicherte Freigaben
     * @spec SPEC-239 Nr. 3 f) keine Freigabe bei gesperrtem Mandanten
     */
    @Test
    fun `ein erstes request bei gesperrtem Mandanten hinterlässt keine Freigabe`() {
        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            val fixture = ReidentificationKernelFixture()
            val actors = ReidentificationScenarios.Actors(fixture.subject())
            actors.request()
            val before = fixture.grantCount(actors.tenantId)
            assertEquals(1L, before)
            fixture.setTenantState(actors.tenantId, state)
            val failure = assertThrows<BlfException> { actors.request() }
            assertEquals(ErrorCode.TENANT_SUSPENDED, failure.code, state.name)
            assertEquals(before, fixture.grantCount(actors.tenantId), state.name)
        }
    }
}
