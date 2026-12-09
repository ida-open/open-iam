package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Identitäten je Person eines Handelnden vor und nach einer vorgesehenen Änderung (SPEC-348 Nr. 7 a)). */
data class ActorIdentities(val before: Map<UUID, Set<UUID>>, val after: Map<UUID, Set<UUID>>)

/** Principal-Auflösung und Vergleiche im Geltungsraum der Transaktion (SPEC-346 Nr. 3, SPEC-348 Nr. 7). */
interface PrincipalIdentity {
    fun resolve(
        tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?, at: Instant,
    ): CallerIdentity?

    fun actorRecord(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant): ActorRecord

    fun requireDecisive(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant)

    fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord): Boolean

    fun belongsTo(
        tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID, previousPersonId: UUID?,
    ): Boolean

    fun identitiesOfActors(
        tx: Transaction, tenantId: TenantId, actors: List<ActorRecord>, change: IdentityMembershipChange,
    ): List<ActorIdentities>
}
