package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.AssignmentOrigin
import io.github.pt9912.openiam.iam.api.AssignmentOriginKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.DeputyshipAppointedAs
import io.github.pt9912.openiam.iam.api.DeputyshipEndReason
import io.github.pt9912.openiam.iam.api.DeputyshipState
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.SodExceptionState
import io.github.pt9912.openiam.iam.api.SodConflictCause
import io.github.pt9912.openiam.iam.testing.AccessFixture
import io.github.pt9912.openiam.iam.testing.GovernanceFixture
import io.github.pt9912.openiam.iam.testing.IdentitySeed
import io.github.pt9912.openiam.iam.testing.ResourceRef
import io.github.pt9912.openiam.iam.testing.SodRuleSeed
import java.time.Instant
import java.util.UUID

/** Eine Vertretung im Speicher. */
class DeputyEntry(
    val id: UUID,
    val represented: UUID,
    val deputy: UUID,
    val validFrom: Instant,
    val validTo: Instant,
    val appointedBy: ActorRecord,
    val appointedAt: Instant,
    val appointedAs: DeputyshipAppointedAs,
    var state: DeputyshipState,
    var endReason: DeputyshipEndReason?,
    var endedBy: ActorRecord?,
    var endedAt: Instant?,
    var version: Long,
)

/** Eine Ausnahme der Funktionstrennung im Speicher. */
class ExceptionEntry(
    val id: UUID,
    val identityId: UUID,
    val personId: UUID,
    val identityIds: List<UUID>,
    val packageId: String,
    val sodRuleId: String,
    val justification: String,
    val grantedBy: ActorRecord,
    val grantedAt: Instant,
    val validUntil: Instant,
    var state: SodExceptionState,
    var version: Long,
)

/** Die Meldung eines Konflikts (SPEC-311 Nr. 6), mit Paketversion oder Ausnahmekennung als Auslöser. */
class ConflictNotice(
    val identityId: UUID,
    val packageId: String,
    val sodRuleId: String,
    val causeRef: String,
    val detectedAt: Instant,
    val cause: SodConflictCause = SodConflictCause.RULE_ACTIVATION,
    val causes: CauseSet = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
)

/**
 * Der Zustand der Testdoubles der Governance im Speicher, zugleich die Fixture des Aufrufers. Zugriff und Rollen hält
 * [access]; dieser Zustand kommt hinzu.
 */
class MemoryGovernanceWorld(val access: MemoryAccessWorld = MemoryAccessWorld()) :
    GovernanceFixture, AccessFixture by access {
    val managers = HashMap<UUID, UUID>()
    val formerManagers = HashSet<Pair<UUID, UUID>>()
    val deputies = LinkedHashMap<UUID, DeputyEntry>()
    val rules = ArrayList<SodRuleSeed>()
    val exceptions = LinkedHashMap<UUID, ExceptionEntry>()
    val notices = ArrayList<ConflictNotice>()
    internal val campaignPolicy = MemoryCampaignPolicy(access)
    val now: Instant get() = access.now

    override fun reset() {
        access.reset()
        managers.clear()
        formerManagers.clear()
        deputies.clear()
        rules.clear()
        exceptions.clear()
        notices.clear()
        campaignPolicy.reset()
    }

    override fun allow(actor: Actor, action: String, on: ResourceRef) {
        if (on is ResourceRef.Object) access.allow(actor, action, on)
        else campaignPolicy.allow(actor, action, on)
    }

    override fun manager(identityId: UUID, managerId: UUID) {
        managers[identityId]?.let { formerManagers += identityId to it }
        managers[identityId] = managerId
    }

    override fun assignmentWith(
        identityId: UUID,
        roleId: UUID,
        validFrom: Instant?,
        validTo: Instant?,
        version: Long,
    ): UUID {
        val start = validFrom ?: now
        val ever = access.identities[identityId]?.everActive ?: true
        val state = if (start.isAfter(now) || !ever) AssignmentState.SCHEDULED else AssignmentState.ACTIVE
        val actor = Actor("contract-issuer", "fixture")
        val origin = AssignmentOrigin(
            AssignmentOriginKind.DIRECT, actor, null, null, null, null, null,
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(actor.issuer, actor.principalId))), emptyList(),
        )
        val entry = AssignmentEntry(access.nextId(), identityId, roleId, start, validTo, state, null, origin, version)
        access.assignments[entry.id] = entry
        return entry.id
    }

    override fun endGrant(grantId: UUID) {
        access.grants[grantId]?.let {
            it.state = AssignmentState.ENDED
            it.relationPresent = false
            it.endReason = "REVOKED"
            it.version++
        }
    }

    override fun assignmentVersion(assignmentId: UUID): Long? = access.assignments[assignmentId]?.version

    /** Der Port der Ausnahmen bestimmt die Konflikte einer aktivierten Regel (SPEC-311 Nr. 6). */
    var onActivation: (SodRuleSeed) -> Unit = {}

    override fun sodRule(rule: SodRuleSeed) {
        rules.removeAll { it.packageId == rule.packageId && it.sodRuleId == rule.sodRuleId }
        rules += rule
        if (rule.active) onActivation(rule)
    }

    /** Die Person der Identität (SPEC-348 Nr. 5); `null` bei einer unbekannten. */
    fun person(identityId: UUID): String? = access.identities[identityId]?.person

    /** Die PERSON-Identität belegt `personId`. Mehrdeutige Alt-Fixtures behalten ihre gemeinsame Kennung. */
    fun personId(person: String): UUID {
        val identities = access.identities.values.filter { it.person == person }
        return identities.singleOrNull { it.kind == IdentityKind.PERSON }?.identityId
            ?: identities.singleOrNull()?.identityId ?: UUID.nameUUIDFromBytes("person/$person".toByteArray())
    }

    fun actorRecord(c: SecurityContext): ActorRecord {
        val identity = c.identityId?.let(UUID::fromString)
        return ActorRecord(c.issuer, c.principalId, identity, identity?.let(::person)?.let(::personId))
    }

    fun identityOf(c: SecurityContext): UUID? = c.identityId?.let(UUID::fromString)

    private fun linkedIdentity(c: SecurityContext): UUID? =
        if (access.inTenantA(c)) access.links[access.actorOf(c)] else null

    /** Mandant und aktuelle Zuordnung vor dem Inhaltsvergleich einer Wiederholung (SPEC-382 Nr. 2 a) bis c)). */
    fun checkReplayIdentity(c: SecurityContext) {
        val tenant = c.tenantId ?: throw rejected(ErrorCode.TENANT_CONTEXT_MISSING)
        if (tenant != ContractTenants.A.value && tenant != ContractTenants.B.value) throw rejected(ErrorCode.TENANT_UNKNOWN)
        val linked = linkedIdentity(c)
        if (c.identityId != null && identityOf(c) != linked) throw rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH)
        if (linked != null && access.identities[linked]?.let { it.everActive && it.assignable } != true) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
    }

    fun replayContext(c: SecurityContext) = c.copy(identityId = linkedIdentity(c)?.toString())

    /** Die Identität der Art `PERSON` der Person, sonst die erste ihrer Identitäten. */
    fun primary(person: String): UUID {
        val own = access.identities.values.filter { it.person == person }
        return (own.firstOrNull { it.kind == IdentityKind.PERSON } ?: own.first()).identityId
    }

    fun identitiesOf(person: String): List<UUID> =
        access.identities.values.filter { it.person == person }.map { it.identityId }
}
