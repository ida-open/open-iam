package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Änderungen der Person einer Identität und der Identität eines Principals (SPEC-348 Nr. 7 a)). */
data class IdentityMembershipChange(
    val identities: List<IdentityPersonChange>,
    val principalLinks: List<PrincipalIdentityChange>,
)

data class IdentityPersonChange(val identityId: UUID, val beforePersonId: UUID?, val afterPersonId: UUID?)

data class PrincipalIdentityChange(val principal: Actor, val beforeIdentityId: UUID?, val afterIdentityId: UUID?)
