package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GrantPolicyTest {
    private val tenant = TenantId("a")
    private val policy = GrantPolicy(listOf(Grant("iam-admin", "object.create", "identity")))
    private val view = object : PolicyReadView {
        override val scope = TransactionScope.Tenant(tenant)
        override val transaction = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }

        override fun find(typeId: String, objectId: UUID): ObjectInstance? = error("GrantPolicy liest die Sicht nicht")

        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> = error("nicht gelesen")

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long = error("nicht gelesen")

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
            emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
            List<EqualityForm>? = error("nicht gelesen")

        override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int):
            List<ViewRelation> = error("nicht gelesen")
    }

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

    /**
     * Die Attributfrage folgt dem Recht am Objekt: Lesen `object.read`, Schreiben `object.update`, bei der Anlage
     * `object.create`. Ohne dieses Recht und mit `explicit` ist es beim Lesen `HIDE`, beim Schreiben `DENY`; eine
     * Zuteilung zur Attributaktion selbst wirkt nicht.
     *
     * @spec SPEC-382 Nr. 9 d)
     */
    @Test
    fun `die Attributfrage folgt dem Recht am Objekt`() {
        val reading = Grant("reader", "object.read", "identity")
        val updating = Grant("updater", "object.update", "identity")
        val creating = Grant("creator", "object.create", "identity")
        val own = listOf(Grant("own", "attribute.read", "identity"), Grant("own", "attribute.write", "identity"))
        val rights = GrantPolicy(listOf(reading, updating, creating) + own)
        fun asked(action: String, kind: ResourceKind, permission: String, explicit: Boolean = false, type: String) =
            rights.decide(view, request(action, type, permission).copy(
                resource = Resource(kind, type, attributeId = "email", explicit = explicit),
            )).outcome
        val existing = ResourceKind.ALL_OF_TYPE
        val cases = listOf(
            Triple("attribute.read", existing, "reader"), Triple("attribute.write", existing, "updater"),
            Triple("attribute.write", ResourceKind.NEW, "creator"),
        )
        for ((action, kind, holder) in cases) {
            val refused = if (action == "attribute.read") PolicyDecision.Outcome.HIDE else PolicyDecision.Outcome.DENY
            for (permission in listOf("reader", "updater", "creator", "own")) {
                val expected = if (permission == holder) PolicyDecision.Outcome.ALLOW else refused
                assertEquals(expected, asked(action, kind, permission, type = "identity"), "$action $kind $permission")
            }
            assertEquals(refused, asked(action, kind, holder, explicit = true, type = "identity"), "$action explicit")
            assertEquals(refused, asked(action, kind, holder, type = "role"), "$action an fremdem Typ")
        }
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
    fun `eine nicht aktive Identitaet wird verweigert, auch mit zugeteilter Berechtigung`() {
        fun asked(active: Boolean) = policy.decide(
            view,
            request("object.create", "identity", "iam-admin").let {
                it.copy(subject = Subject(null, emptySet(), CallerIdentity("identity-1", IdentityKind.PERSON, active)))
            },
        ).outcome
        assertEquals(PolicyDecision.Outcome.ALLOW, asked(true))
        assertEquals(PolicyDecision.Outcome.DENY, asked(false))
    }
}
