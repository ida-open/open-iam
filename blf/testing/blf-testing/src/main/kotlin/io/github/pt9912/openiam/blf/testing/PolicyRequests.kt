package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Instant
import java.util.UUID

/** Typ, Principal und Anfragen der Fälle von `PolicyPort`. */
internal object PolicyFixtures {
    const val TYPE = "contract-type"
    const val IDENTITY_ID = "identity-1"
    val principal = Principal("https://idp.contract.example", "principal-1", "USER")
    val first: UUID = contractId(1)
    val second: UUID = contractId(2)

    fun call(permissions: Set<String> = emptySet()) = Call(Instant.parse("2030-01-01T00:00:00Z"), permissions, "corr-1")

    /** Person mit zugeordneter Identität; [systemRoles] nennt allein, was der Provider zuteilt (SPEC-382 Nr. 3). */
    fun person(active: Boolean = true, systemRoles: Set<SystemRole> = emptySet()) = Subject(
        principal, systemRoles, identity = CallerIdentity(IDENTITY_ID, IdentityKind.PERSON, active),
    )

    fun objectOf(id: UUID = first) = Resource(ResourceKind.OBJECT, TYPE, id)

    fun request(
        tenantId: TenantId,
        action: String,
        resource: Resource,
        subject: Subject = person(),
        call: Call? = call(),
    ) = PolicyRequest(tenantId, action, subject, call, resource)
}

internal fun allow(action: String, typeId: String? = PolicyFixtures.TYPE, objectId: UUID? = null) =
    Determination(Determination.Effect.ALLOWANCE, action, typeId = typeId, objectId = objectId)

internal fun prohibit(action: String, typeId: String? = PolicyFixtures.TYPE, objectId: UUID? = null) =
    Determination(Determination.Effect.PROHIBITION, action, typeId = typeId, objectId = objectId)

/** Entscheidet [request] und vergleicht das Ergebnis mit [expected]. */
internal fun PolicySubject.expect(what: String, request: PolicyRequest, expected: Outcome) =
    expectOutcome(what, decide(request), expected)

internal fun outcomes(decisions: List<PolicyDecision>): List<Outcome> = decisions.map { it.outcome }

/** Bedingt eine Entscheidung auf [expected]; die Meldung nennt die Frage in Worten des Falls. */
internal fun expectOutcome(what: String, actual: PolicyDecision, expected: Outcome) {
    oracle(actual.outcome == expected) { "$what: ${actual.outcome} (${actual.code}), erwartet $expected" }
}
