package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorIdentities
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant
import java.util.UUID

/** Umsetzung der Principal-Auflösung und des Personenvergleichs aus dem Identitätsbestand. */
class RecordPrincipalIdentity(
    records: RecordStore,
    private val directory: RecordIdentityDirectory,
    keys: LookupKeyProvider,
) : PrincipalIdentity {
    private val links = PrincipalRecords(records, PrincipalKeys(keys))

    /** Sperrt die Zuordnungssicht vor dem Lesen von Objekt- und Relationsdaten. */
    fun lockAssignments(tx: Transaction, tenantId: TenantId) = links.lock(tx, tenantId)

    override fun resolve(
        tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?, at: Instant,
    ): CallerIdentity? {
        links.lock(tx, tenantId)
        if (principal.issuer == "system") throw BlfException(ErrorCode.ACCESS_DENIED)
        val link = links.find(tx, tenantId, principal)
        if (claimedIdentityId != null && claimedIdentityId != link?.identityId?.toString()) {
            throw BlfException(ErrorCode.IDENTITY_CONTEXT_MISMATCH)
        }
        if (link == null) return null
        return directory.callerIdentity(tx, tenantId, link.identityId, at)
            ?.takeIf { link.formerPersonId == null }
            ?: throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    /** Aktuelle Zuordnung für Stellungen im Katalog, einschließlich vorübergehend inaktiver Identitäten. */
    fun assignedIdentity(tx: Transaction, tenantId: TenantId, principal: Actor): UUID? {
        links.lock(tx, tenantId)
        val link = links.find(tx, tenantId, principal)?.takeIf { it.formerPersonId == null } ?: return null
        return link.identityId.takeIf { directory.includes(tx, tenantId, it) }
    }

    override fun actorRecord(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant): ActorRecord {
        return resolveActor(tx, tenantId, principal, null, at).second
    }

    /** Identität und Urheber aus derselben gesperrten Zuordnung (SPEC-348 Nr. 4). */
    fun resolveActor(
        tx: Transaction, tenantId: TenantId, principal: Actor, claimedIdentityId: String?, at: Instant,
    ): Pair<CallerIdentity?, ActorRecord> {
        val identity = resolve(tx, tenantId, principal, claimedIdentityId, at)
        val identityId = identity?.let { UUID.fromString(it.identityId) }
        return identity to ActorRecord(principal.issuer, principal.principalId, identityId,
            identityId?.let { directory.presentPerson(tx, tenantId, it) })
    }

    override fun requireDecisive(tx: Transaction, tenantId: TenantId, principal: Actor, at: Instant) {
        val identity = resolve(tx, tenantId, principal, null, at)
            ?: throw BlfException(ErrorCode.IDENTITY_CONTEXT_MISSING)
        if (identity.kind != IdentityKind.PERSON || !identity.active) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    override fun samePerson(tx: Transaction, tenantId: TenantId, first: ActorRecord, second: ActorRecord): Boolean {
        links.lock(tx, tenantId)
        if (first.issuer == second.issuer && first.principalId == second.principalId) return true
        val current = currentView(tx, tenantId)
        return current.people(first).intersect(current.people(second)).isNotEmpty()
    }

    override fun belongsTo(
        tx: Transaction, tenantId: TenantId, actor: ActorRecord, identityId: UUID, previousPersonId: UUID?,
    ): Boolean {
        links.lock(tx, tenantId)
        val current = currentView(tx, tenantId)
        val targetPeople = setOfNotNull(previousPersonId, directory.presentPerson(tx, tenantId, identityId))
        return current.people(actor).intersect(targetPeople).isNotEmpty()
    }

    override fun identitiesOfActors(
        tx: Transaction, tenantId: TenantId, actors: List<ActorRecord>, change: IdentityMembershipChange,
    ): List<ActorIdentities> {
        links.lock(tx, tenantId)
        val people = change.identities.associateBy { it.identityId }
        val principals = change.principalLinks.associateBy { it.principal }
        val before = ActorMembershipView(
            currentView(tx, tenantId), people.mapValues { it.value.beforePersonId },
            principals.mapValues { it.value.beforeIdentityId },
        )
        val after = ActorMembershipView(
            currentView(tx, tenantId), people.mapValues { it.value.afterPersonId },
            principals.mapValues { it.value.afterIdentityId },
        )
        return actors.map { ActorIdentities(before.identities(it), after.identities(it)) }
    }

    private fun currentView(tx: Transaction, tenantId: TenantId): PrincipalMembership =
        object : PrincipalMembership {
            override fun person(identityId: UUID) = directory.presentPerson(tx, tenantId, identityId)

            override fun link(principal: Actor) = links.find(tx, tenantId, principal)

            override fun members(personId: UUID) = directory.members(tx, tenantId, personId)
        }
}

internal interface PrincipalMembership {
    fun person(identityId: UUID): UUID?
    fun link(principal: Actor): StoredPrincipal?
    fun members(personId: UUID): Set<UUID>

    fun people(actor: ActorRecord): Set<UUID> {
        val stored = link(Actor(actor.issuer, actor.principalId))
        return setOfNotNull(actor.personId, actor.identityId?.let(::person),
            stored?.let { it.formerPersonId ?: person(it.identityId) })
    }
}

/** Legt allein die mitgegebenen Änderungen über den gehaltenen Zugehörigkeitsstand. */
private class ActorMembershipView(
    private val current: PrincipalMembership,
    private val people: Map<UUID, UUID?>,
    private val links: Map<Actor, UUID?>,
) : PrincipalMembership {
    override fun person(identityId: UUID): UUID? =
        if (identityId in people) people[identityId] else current.person(identityId)

    override fun link(principal: Actor): StoredPrincipal? =
        if (principal in links) links[principal]?.let { StoredPrincipal(it, null) } else current.link(principal)

    override fun members(personId: UUID): Set<UUID> =
        current.members(personId) - people.keys + people.filterValues { it == personId }.keys

    fun identities(actor: ActorRecord): Map<UUID, Set<UUID>> = people(actor).associateWith(::members)
}
