package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class GrantPolicyTest {
    private val policy = GrantPolicy(listOf(Grant("iam-admin", "object.create", "identity")))
    private val view = object : PolicyReadView {
        override val tenantId = TenantId("a")
    }

    private fun decide(action: String, typeId: String, vararg permissions: String) = policy.decide(
        view,
        PolicyRequest(TenantId("a"), action, Subject(null, emptySet()), Call(Instant.EPOCH, permissions.toSet(), "c"), Resource(ResourceKind.NEW, typeId)),
    ).outcome

    @Test
    fun `erlaubt allein die zugeteilte Aktion am zugeteilten Typ`() {
        assertEquals(PolicyDecision.Outcome.ALLOW, decide("object.create", "identity", "iam-admin"))
        assertEquals(PolicyDecision.Outcome.DENY, decide("object.update", "identity", "iam-admin"))
        assertEquals(PolicyDecision.Outcome.DENY, decide("object.create", "role", "iam-admin"))
        assertEquals(PolicyDecision.Outcome.DENY, decide("object.create", "identity"))
    }
}
