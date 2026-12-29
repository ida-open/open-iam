package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ReidentificationKernelContractTest {
    /**
     * @spec SPEC-239 Nr. 4 b) Versuche der Auflösung je Backend, auch vor einer Abweisung
     * @spec SPEC-299 Nr. 2 c) Zähler der Kernfixture
     */
    @Test
    fun `die Fixture zählt auch Schlüsselzustand Zufall und Mandantenoperationen je Backend`() {
        val fixture = ReidentificationKernelFixture()
        val tenant = ContractTenants.A
        val keys = fixture.pseudo.keys
        val vault = fixture.pseudo.vault
        fun counts() = ResolutionOutage.entries.associateWith(fixture::resolutionCallCount)
        fun checkCall(backend: ResolutionOutage, name: String, call: () -> Unit) {
            val before = counts()
            call()
            assertEquals(before + (backend to before.getValue(backend) + 1), counts(), name)
        }
        checkCall(ResolutionOutage.KEY_PROVIDER, "keyState") { keys.keyState(tenant, "vault-1") }
        checkCall(ResolutionOutage.KEY_PROVIDER, "randomBytes") { keys.randomBytes(32) }
        checkCall(ResolutionOutage.KEY_PROVIDER, "destroyKeys") {
            assertThrows<IllegalStateException> { keys.destroyKeys(tenant) }
        }
        checkCall(ResolutionOutage.VAULT, "eraseTenant") {
            fixture.world.unit.execute(TransactionScope.Tenant(tenant)) { vault.eraseTenant(it, tenant, 1) }
        }
    }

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
