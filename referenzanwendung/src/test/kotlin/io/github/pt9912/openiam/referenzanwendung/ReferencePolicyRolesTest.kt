package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ReferencePolicyRolesTest {
    private val tenant = TenantId("werkstatt")
    private val scope = TransactionScope.Tenant(tenant)
    private val tx = object : Transaction {
        override val scope = this@ReferencePolicyRolesTest.scope
    }
    private val view = NoPolicyData.view(tx, scope, null)
    private val identity = UUID.fromString("577fa01d-af76-4acd-8ac3-6eb5eb7398f9")
    private val callTime = Instant.parse("2026-03-05T07:00:00Z")
    private val request = PolicyRequest(
        tenantId = tenant,
        action = "object.read",
        subject = Subject(
            Principal("https://idp.invalid", "fachleserin", "USER"), emptySet(),
            CallerIdentity(identity.toString(), IdentityKind.PERSON, active = true),
        ),
        call = Call(callTime, setOf("object.read"), "7579eca2-0342-4041-9697-673c8c42c7e4"),
        resource = Resource(ResourceKind.OBJECT, "identity", UUID.fromString("87bf555d-753a-43c2-87d1-710164e91515")),
    )
    private val grants = listOf(RoleGrant(
        "084518cd-3fd4-4f4f-9654-5c0ca5b8730d", "f1c302c8-e189-4ac7-a937-ab48a2d9a83b", setOf("object.read"),
    ))
    private val roles = RoleReads(grants)

    /** @spec SPEC-388 Nr. 1 e) (1) Die Rollen der aufgelösten Identität erreichen die Anfrage aus ihrem Lesestand. */
    @Test
    fun `Die Rollenanreicherung übernimmt Transaktion Mandant Identität und Zeit des Aufrufs`() {
        val enriched = request.withEffectiveRoles(view, Clock { throw AssertionError("Der Aufruf führt seine Zeit") }) {
            roles
        }

        val lookup = roles.lookups.single()
        assertSame(tx, lookup.tx)
        assertEquals(Lookup(tx, tenant, identity, callTime), lookup)
        assertEquals(request.copy(subject = request.subject.copy(roles = grants)), enriched)
    }

    /** Die Rollenfrage über eine vertretene Person verwendet die Uhr der Komposition. */
    @Test
    fun `Die Rollenfrage über eine vertretene Person verwendet die gebundene Uhrzeit`() {
        val principal = checkNotNull(request.subject.principal).copy(principalType = null)
        val represented = request.copy(
            subject = request.subject.copy(principal = principal),
            call = null,
        )
        val fallback = Instant.parse("2026-03-06T09:30:00Z")
        var clockReads = 0
        val enriched = represented.withEffectiveRoles(view, Clock {
            clockReads++
            fallback
        }) { roles }

        val lookup = roles.lookups.single()
        assertSame(tx, lookup.tx)
        assertEquals(Lookup(tx, tenant, identity, fallback), lookup)
        assertEquals(1, clockReads)
        assertEquals(represented.copy(subject = represented.subject.copy(roles = grants)), enriched)
    }

    /** Eine Anfrage ohne aufgelöste Identität führt eine leere Rollenliste. */
    @Test
    fun `Ohne aufgelöste Identität bleiben die Rollen leer und die Quelle unberührt`() {
        val withoutIdentity = request.copy(subject = request.subject.copy(identity = null, roles = grants))

        val enriched = withoutIdentity.withEffectiveRoles(view, Clock { throw AssertionError("Keine Zeitabfrage") }) {
            throw AssertionError("Keine aufgelöste Identität für den Rollenbezug")
        }

        assertEquals(withoutIdentity.copy(subject = withoutIdentity.subject.copy(roles = emptyList())), enriched)
    }

    private data class Lookup(val tx: Transaction, val tenant: TenantId, val identity: UUID, val at: Instant)

    private class RoleReads(private val grants: List<RoleGrant>) : EffectiveRoleSource {
        val lookups = mutableListOf<Lookup>()

        override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> {
            lookups += Lookup(tx, tenantId, identityId, at)
            return grants
        }

        override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> =
            throw AssertionError("Die Anfrage liest die zum Aufrufzeitpunkt wirksamen Rollen")
    }
}
