package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class GrantPolicyTest {
    private val tenant = TenantId("a")
    private val policy = GrantPolicy(listOf(Grant("iam-admin", "object.create", "identity")))
    private val view = EmptyPolicyData.view(
        object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        },
        TransactionScope.Tenant(tenant),
        null,
    )

    private fun request(action: String, typeId: String, vararg permissions: String) = PolicyRequest(
        tenant, action, Subject(null, emptySet()),
        Call(Instant.EPOCH, permissions.toSet(), "c"), Resource(ResourceKind.NEW, typeId),
    )

    private fun decide(action: String, typeId: String, vararg permissions: String) =
        policy.decide(view, request(action, typeId, *permissions)).outcome

    @Test
    fun `erlaubt allein die zugeteilte Aktion am zugeteilten Typ`() {
        assertEquals(PolicyDecision.Outcome.ALLOW, decide("object.create", "identity", "iam-admin"))
        assertEquals(PolicyDecision.Outcome.DENY, decide("object.update", "identity", "iam-admin"))
        assertEquals(PolicyDecision.Outcome.DENY, decide("object.create", "role", "iam-admin"))
        assertEquals(PolicyDecision.Outcome.DENY, decide("object.create", "identity"))
    }

    @Test
    fun `ein Stapel gleicht den Einzelentscheidungen in der Reihenfolge der Anfragen`() {
        val requests = listOf(
            request("object.create", "identity", "iam-admin"),
            request("object.update", "identity", "iam-admin"),
            request("object.create", "role", "iam-admin"),
        )
        assertEquals(
            listOf(PolicyDecision.Outcome.ALLOW, PolicyDecision.Outcome.DENY, PolicyDecision.Outcome.DENY),
            policy.decideBatch(view, requests).map { it.outcome },
        )
        assertEquals(
            listOf(PolicyDecision.Outcome.DENY, PolicyDecision.Outcome.DENY, PolicyDecision.Outcome.ALLOW),
            policy.decideBatch(view, requests.reversed()).map { it.outcome },
        )
    }

    @Test
    fun `die Installation verweigert jede Aktion, auch eine zugeteilte`() {
        val installation = InstallationPolicyRequest(
            "tenant.manage", Principal("i", "p", null), Call(Instant.EPOCH, setOf("iam-admin"), "c"),
        )
        assertEquals(PolicyDecision.Outcome.DENY, policy.decideInstallation(view, installation).outcome)
    }

    @Test
    fun `die leere Sicht fuehrt weder Objekte noch Beziehungen`() {
        val id = UUID(0, 1)
        assertNull(view.find("identity", id))
        assertEquals(emptyList<Any>(), view.page("identity", null, 10))
        assertEquals(0L, view.count("member", id, RelationEnd.SOURCE))
        assertEquals(emptyList<Any>(), view.relations("member", id, RelationEnd.TARGET, null, 10))
    }
}
