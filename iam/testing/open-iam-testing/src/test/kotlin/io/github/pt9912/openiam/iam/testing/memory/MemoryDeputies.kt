package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.DeputyPort
import io.github.pt9912.openiam.iam.api.DeputyshipAppointedAs
import io.github.pt9912.openiam.iam.api.DeputyshipEndReason
import io.github.pt9912.openiam.iam.api.DeputyshipState
import io.github.pt9912.openiam.iam.api.DeputyshipView
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.time.Instant
import java.util.UUID

/** Eingespielte Verletzung von `DeputyPort` (SPEC-412, SPEC-314 Nr. 2); ohne sie gilt der Vertrag. */
enum class DeputyDefect {
    EXPIRES_EARLY,
    INITIAL_VERSION_ZERO,
    AUTOMATIC_VERSION_UNCHANGED,
    APPOINT_REVEALS_UNREADABLE_IDENTITY,
    APPOINT_OBJECT_READ_DISCLOSES_TYPE,
    PAST_START_REJECTED,
    END_VERSION_BEFORE_STATE,
    END_OBJECT_READ_DISCLOSES_TYPE,
    END_READ_SUFFICES_TO_DISCLOSE,
    END_ACCEPTS_STALE_VERSION,
    LIST_FOREIGN_EMPTY,
    SKIPS_DEPUTY_EXPIRATION,
    DEPUTY_IGNORES_DEPARTURE,
    DEPUTY_IGNORES_APPOINTER_HOLD,
    DEPUTY_IGNORES_MANAGER_CHANGE,
    MANAGER_CHANGE_ENDS_SELF,
    DEPUTY_AUDIT_MISSING,
    DEPUTY_AUDIT_WRONG_SYSTEM_ACTOR,
    DEPUTY_AUDIT_WRONG_OUTCOME,
    DEPUTY_EVENT_MISSING,
    DEPUTY_EVENT_OMITS_SCHEDULED_CAUSE,
    DEPUTY_EVENT_OMITS_SCHEDULED_PERSON,
    APPOINT_UNCHECKED,
    CONDITION_BEFORE_PERMISSION,
    APPOINT_EXISTENCE_BEFORE_PERMISSION,
    CONDITION_BEFORE_EXISTENCE,
    NO_IDENTITY_ACCEPTED,
    CONDITION_IGNORES_STATE,
    CONDITION_IGNORES_EVER_ACTIVE,
    CONDITION_IGNORES_KIND,
    ANY_CALLER_MAY_APPOINT,
    FORMER_MANAGER_MAY_APPOINT,
    ANY_MANAGER_MAY_APPOINT,
    SELF_APPOINTMENT_ALLOWED,
    SELF_NOT_CHECKED_FOR_MANAGER,
    DEPUTY_KIND_UNCHECKED,
    DEPUTY_LEFT_ACCEPTED,
    SAME_IDENTITY_ACCEPTED,
    REPRESENTED_LEFT_ACCEPTED,
    TO_BEFORE_FROM_ACCEPTED,
    TO_EQUALS_FROM_ACCEPTED,
    TO_BEFORE_NOW_ACCEPTED,
    TO_EQUALS_NOW_ACCEPTED,
    DURATION_UNCHECKED,
    DURATION_LIMIT_EXCLUSIVE,
    DURATION_FROM_NOW,
    FROM_IGNORED,
    OVERLAP_UNCHECKED,
    OVERLAP_ENDS_INCLUSIVE,
    OVERLAP_ONLY_SAME_DEPUTY,
    OVERLAP_BY_DEPUTY,
    OVERLAP_COUNTS_ENDED,
    APPOINTED_AS_ALWAYS_SELF,
    APPOINTED_BY_WITHOUT_IDENTITY,
    RESULT_PARTIES_SWAPPED,
    RESULT_VALID_TO_SHIFTED,
    APPOINTED_AT_EPOCH,
    END_UNCHECKED,
    END_ONLY_REPRESENTED,
    END_ONLY_DEPUTY,
    END_PARTY_NEEDS_PERMISSION,
    END_MANAGER_NEEDS_NO_PERMISSION,
    END_ANY_PERMISSION_HOLDER,
    END_EXISTENCE_BEFORE_PERMISSION,
    END_ALLOWS_ENDED,
    END_VERSION_UNCHECKED,
    END_WRONG_REASON,
    END_KEEPS_STATE,
    END_KEEPS_VERSION,
    END_UNSTAMPED,
    END_ENDS_ALL_OF_REPRESENTED,
    END_ENDS_ALL_ACTIVE_OF_REPRESENTED,
    MANAGER_LEFT_EFFECTIVE,
    GET_UNCHECKED,
    GET_PARTY_NEEDS_PERMISSION,
    GET_DEPUTY_NOT_PARTY,
    GET_EXISTENCE_BEFORE_PERMISSION,
    GET_FOREIGN_TENANT,
    LIST_UNCHECKED,
    LIST_ONLY_AS_REPRESENTED,
    LIST_ONLY_AS_DEPUTY,
    LIST_ALL_IDENTITIES,
    LIST_FOREIGN_TENANT,
}

/** `DeputyPort` im Speicher nach SPEC-412 Nr. 2 bis 4 und 7. */
class MemoryDeputies(
    private val world: MemoryGovernanceWorld,
    private val defect: DeputyDefect? = null,
    command: CommandDefect? = null,
    private val paging: PageDefect? = null,
) : DeputyPort {
    private val commands = CommandGuard<DeputyshipView>(command)
    private val initialVersion = if (defect == DeputyDefect.INITIAL_VERSION_ZERO) 0L else 1L

    private fun on(x: DeputyDefect) = defect == x

    private fun permit(c: SecurityContext, permission: String, unchecked: DeputyDefect) {
        if (!on(unchecked) && permission !in c.permissions) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun known(identity: UUID) = identity in world.access.identities

    override fun appoint(
        context: SecurityContext,
        representedIdentityId: UUID,
        deputyIdentityId: UUID,
        validFrom: Instant?,
        validTo: Instant,
        commandId: String,
    ): DeputyshipView {
        if (on(DeputyDefect.APPOINT_EXISTENCE_BEFORE_PERMISSION)) {
            checkPartiesExist(context, representedIdentityId, deputyIdentityId)
        }
        val named = known(representedIdentityId) && known(deputyIdentityId)
        if (on(DeputyDefect.CONDITION_BEFORE_PERMISSION) && named && world.identityOf(context) == null) {
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val content = listOf(representedIdentityId, deputyIdentityId, validFrom, validTo)
        val permitted = { permit(context, "deputy.appoint", DeputyDefect.APPOINT_UNCHECKED) }
        return commands.once(context, "appoint", commandId, content, permitted) {
            create(context, representedIdentityId, deputyIdentityId, validFrom, validTo)
        }
    }

    private fun create(c: SecurityContext, rep: UUID, dep: UUID, from: Instant?, to: Instant): DeputyshipView {
        val own = world.identityOf(c)
        if (on(DeputyDefect.CONDITION_BEFORE_EXISTENCE) && own == null) {
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        checkPartiesExist(c, rep, dep)
        checkCondition(own)
        val asSelf = own == rep
        val asManager = own != null && isManager(own, rep)
        if (!asSelf && !asManager && !on(DeputyDefect.ANY_CALLER_MAY_APPOINT)) throw rejected(ErrorCode.ACCESS_DENIED)
        checkSelfAppointment(own, dep, asManager)
        val start = if (on(DeputyDefect.FROM_IGNORED)) world.now else from ?: world.now
        checkInput(rep, dep, start, to)
        checkOverlap(rep, dep, start, to)
        val entry = DeputyEntry(
            world.access.nextId(), rep, dep, start, to, record(c), world.now,
            if (asSelf || on(DeputyDefect.APPOINTED_AS_ALWAYS_SELF)) DeputyshipAppointedAs.SELF
            else DeputyshipAppointedAs.MANAGER,
            DeputyshipState.ACTIVE, null, null, null, initialVersion,
        )
        world.deputies[entry.id] = entry
        evidence(entry, "APPOINT", c)
        return entry.view()
    }

    private fun checkPartiesExist(c: SecurityContext, represented: UUID, deputy: UUID) {
        if (world.access.inTenantA(c) && known(represented) && known(deputy)) return
        val mayRead = "object.read" in c.permissions || on(DeputyDefect.APPOINT_REVEALS_UNREADABLE_IDENTITY) ||
            on(DeputyDefect.APPOINT_OBJECT_READ_DISCLOSES_TYPE) && allowsObjectRead(c, "object.read")
        throw rejected(if (mayRead) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED)
    }

    private fun record(c: SecurityContext) = world.actorRecord(c).let {
        if (on(DeputyDefect.APPOINTED_BY_WITHOUT_IDENTITY)) it.copy(identityId = null) else it
    }

    private fun checkCondition(own: UUID?) {
        if (own == null) {
            if (on(DeputyDefect.NO_IDENTITY_ACCEPTED)) return
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val seed = world.access.identities[own] ?: throw rejected(ErrorCode.ACCESS_DENIED)
        val active = seed.assignable || on(DeputyDefect.CONDITION_IGNORES_STATE)
        val ever = seed.everActive || on(DeputyDefect.CONDITION_IGNORES_EVER_ACTIVE)
        val person = seed.kind == IdentityKind.PERSON || on(DeputyDefect.CONDITION_IGNORES_KIND)
        if (!active || !ever || !person) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    /** Die wirksame Vorgesetzte: die Relation besteht, die Vorgesetzte ist nicht `LEFT` (SPEC-337 Nr. 5). */
    private fun isManager(own: UUID, rep: UUID): Boolean {
        if (on(DeputyDefect.ANY_MANAGER_MAY_APPOINT) && own in world.managers.values) return true
        if (on(DeputyDefect.FORMER_MANAGER_MAY_APPOINT) && (rep to own) in world.formerManagers) return true
        val effective = world.access.identities[own]?.assignable == true || on(DeputyDefect.MANAGER_LEFT_EFFECTIVE)
        return world.managers[rep] == own && effective
    }

    private fun checkSelfAppointment(own: UUID?, dep: UUID, asManager: Boolean) {
        if (on(DeputyDefect.SELF_APPOINTMENT_ALLOWED) || own == null) return
        if (asManager && on(DeputyDefect.SELF_NOT_CHECKED_FOR_MANAGER)) return
        if (world.person(dep) == world.person(own)) throw rejectedByRule("SELF_APPOINTMENT_REJECTED")
    }

    private fun checkInput(rep: UUID, dep: UUID, from: Instant, to: Instant) {
        val invalid = rejectedByRule("DEPUTYSHIP_INVALID")
        val deputy = world.access.identities.getValue(dep)
        val represented = world.access.identities.getValue(rep)
        if (rep == dep && !on(DeputyDefect.SAME_IDENTITY_ACCEPTED)) throw invalid
        if (deputy.kind != IdentityKind.PERSON && !on(DeputyDefect.DEPUTY_KIND_UNCHECKED)) throw invalid
        if (!deputy.assignable && !on(DeputyDefect.DEPUTY_LEFT_ACCEPTED)) throw invalid
        if (!represented.assignable && !on(DeputyDefect.REPRESENTED_LEFT_ACCEPTED)) throw invalid
        checkWindow(from, to, invalid)
    }

    private fun checkWindow(from: Instant, to: Instant, invalid: Throwable) {
        if (from < world.now && on(DeputyDefect.PAST_START_REJECTED)) throw invalid
        val afterFrom = when {
            on(DeputyDefect.TO_BEFORE_FROM_ACCEPTED) -> true
            on(DeputyDefect.TO_EQUALS_FROM_ACCEPTED) -> !to.isBefore(from)
            else -> to.isAfter(from)
        }
        val afterNow = when {
            on(DeputyDefect.TO_BEFORE_NOW_ACCEPTED) -> true
            on(DeputyDefect.TO_EQUALS_NOW_ACCEPTED) -> !to.isBefore(world.now)
            else -> to.isAfter(world.now)
        }
        if (!afterFrom || !afterNow) throw invalid
        if (on(DeputyDefect.DURATION_UNCHECKED)) return
        val base = if (on(DeputyDefect.DURATION_FROM_NOW)) world.now else from
        val limit = base.plus(NINETY_DAYS)
        val exceeded = if (on(DeputyDefect.DURATION_LIMIT_EXCLUSIVE)) !to.isBefore(limit) else to.isAfter(limit)
        if (exceeded) throw invalid
    }

    private fun checkOverlap(rep: UUID, dep: UUID, from: Instant, to: Instant) {
        if (on(DeputyDefect.OVERLAP_UNCHECKED)) return
        val clash = world.deputies.values.any {
            val scope = when {
                on(DeputyDefect.OVERLAP_BY_DEPUTY) -> it.deputy == dep
                on(DeputyDefect.OVERLAP_ONLY_SAME_DEPUTY) -> it.represented == rep && it.deputy == dep
                else -> it.represented == rep
            }
            val live = it.state == DeputyshipState.ACTIVE || on(DeputyDefect.OVERLAP_COUNTS_ENDED)
            val closed = on(DeputyDefect.OVERLAP_ENDS_INCLUSIVE)
            val crossing = if (closed) !from.isAfter(it.validTo) && !it.validFrom.isAfter(to)
            else from.isBefore(it.validTo) && it.validFrom.isBefore(to)
            scope && live && crossing
        }
        if (clash) throw rejectedByRule("DEPUTYSHIP_CONFLICT")
    }

    private fun DeputyEntry.view(): DeputyshipView {
        val swapped = on(DeputyDefect.RESULT_PARTIES_SWAPPED)
        return DeputyshipView(
            id, if (swapped) deputy else represented, if (swapped) represented else deputy, validFrom,
            if (on(DeputyDefect.RESULT_VALID_TO_SHIFTED)) validTo.minusSeconds(1) else validTo, appointedBy,
            if (on(DeputyDefect.APPOINTED_AT_EPOCH)) Instant.EPOCH else appointedAt, appointedAs, state, endReason,
            endedBy, endedAt, version,
        )
    }

    override fun end(context: SecurityContext, deputyshipId: UUID, expectedVersion: Long, commandId: String):
        DeputyshipView {
        val entry = world.deputies[deputyshipId]?.takeIf { world.access.inTenantA(context) }
        if (entry == null) {
            throw rejected(missingEndCode(context))
        }
        val permitted = {
            if (!on(DeputyDefect.END_UNCHECKED) && !mayEnd(context, entry)) throw rejected(ErrorCode.ACCESS_DENIED)
        }
        return commands.once(context, "end", commandId, listOf(deputyshipId, expectedVersion), permitted) {
            if (on(DeputyDefect.END_VERSION_BEFORE_STATE)) checkVersion(entry, expectedVersion)
            if (entry.state != DeputyshipState.ACTIVE && !on(DeputyDefect.END_ALLOWS_ENDED)) {
                throw rejectedByRule("DEPUTYSHIP_STATE_INVALID")
            }
            checkVersion(entry, expectedVersion)
            finish(context, entry)
            entry.view()
        }
    }

    private fun missingEndCode(context: SecurityContext): ErrorCode {
        val mayEnd = "deputy.end" in context.permissions || on(DeputyDefect.END_READ_SUFFICES_TO_DISCLOSE)
        val mayRead = "deputy.read" in context.permissions ||
            on(DeputyDefect.END_OBJECT_READ_DISCLOSES_TYPE) && allowsObjectRead(context, "deputy.read")
        val disclose = mayEnd && mayRead || on(DeputyDefect.END_EXISTENCE_BEFORE_PERMISSION)
        return if (disclose) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED
    }

    private fun checkVersion(entry: DeputyEntry, expectedVersion: Long) {
        val mismatch = if (on(DeputyDefect.END_ACCEPTS_STALE_VERSION)) {
            expectedVersion > entry.version
        } else {
            expectedVersion != entry.version
        }
        if (mismatch && !on(DeputyDefect.END_VERSION_UNCHECKED)) {
            throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
        }
    }

    private fun mayEnd(c: SecurityContext, entry: DeputyEntry): Boolean {
        if (on(DeputyDefect.END_ANY_PERMISSION_HOLDER) && "deputy.end" in c.permissions) return true
        val own = world.identityOf(c) ?: return false
        val asRepresented = own == entry.represented && !on(DeputyDefect.END_ONLY_DEPUTY)
        val asDeputy = own == entry.deputy && !on(DeputyDefect.END_ONLY_REPRESENTED)
        val party = (asRepresented || asDeputy) &&
            (!on(DeputyDefect.END_PARTY_NEEDS_PERMISSION) || "deputy.end" in c.permissions)
        val manager = isManager(own, entry.represented) &&
            (on(DeputyDefect.END_MANAGER_NEEDS_NO_PERMISSION) || "deputy.end" in c.permissions)
        return party || manager
    }

    private fun finish(c: SecurityContext, entry: DeputyEntry) {
        val targets = world.deputies.values.filter {
            it === entry || (on(DeputyDefect.END_ENDS_ALL_OF_REPRESENTED) && it.represented == entry.represented) ||
                (on(DeputyDefect.END_ENDS_ALL_ACTIVE_OF_REPRESENTED) && it.represented == entry.represented &&
                    it.state == DeputyshipState.ACTIVE)
        }
        for (target in targets) {
            if (!on(DeputyDefect.END_KEEPS_STATE)) target.state = DeputyshipState.ENDED
            target.endReason = if (on(DeputyDefect.END_WRONG_REASON)) DeputyshipEndReason.LIFECYCLE
            else DeputyshipEndReason.TERMINATED
            if (!on(DeputyDefect.END_UNSTAMPED)) {
                target.endedBy = world.actorRecord(c)
                target.endedAt = world.now
            }
            if (!on(DeputyDefect.END_KEEPS_VERSION)) target.version++
            evidence(target, "END", c)
        }
    }

    internal fun expireDue(): Int {
        val due = world.deputies.values.filter {
            it.state == DeputyshipState.ACTIVE &&
                it.validTo <= if (on(DeputyDefect.EXPIRES_EARLY)) world.now.plusSeconds(1) else world.now
        }
        if (on(DeputyDefect.SKIPS_DEPUTY_EXPIRATION)) return 0
        due.forEach { finishAutomatically(it, DeputyshipState.EXPIRED, null) }
        return due.size
    }

    internal fun departed(identity: UUID) {
        if (on(DeputyDefect.DEPUTY_IGNORES_DEPARTURE)) return
        finishMatching(DeputyshipEndReason.LIFECYCLE) { it.represented == identity || it.deputy == identity }
        finishMatching(DeputyshipEndReason.MANAGER_CHANGED) {
            it.appointedAs == DeputyshipAppointedAs.MANAGER && it.appointedBy.identityId == identity
        }
    }

    internal fun securityHold(identity: UUID) {
        if (on(DeputyDefect.DEPUTY_IGNORES_APPOINTER_HOLD)) return
        val party = world.access.identities[identity] ?: return
        if (party.kind != IdentityKind.PERSON) return
        finishMatching(DeputyshipEndReason.LIFECYCLE) { it.appointedBy.personId == world.personId(party.person) }
    }

    internal fun managerChanged(identity: UUID, manager: UUID) {
        if (on(DeputyDefect.DEPUTY_IGNORES_MANAGER_CHANGE)) return
        finishMatching(DeputyshipEndReason.MANAGER_CHANGED) {
            it.represented == identity && it.appointedBy.identityId != manager &&
                (it.appointedAs == DeputyshipAppointedAs.MANAGER || on(DeputyDefect.MANAGER_CHANGE_ENDS_SELF))
        }
    }

    private fun finishMatching(reason: DeputyshipEndReason, matches: (DeputyEntry) -> Boolean) {
        world.deputies.values.filter { it.state == DeputyshipState.ACTIVE && matches(it) }
            .forEach { finishAutomatically(it, DeputyshipState.ENDED, reason) }
    }

    private fun finishAutomatically(entry: DeputyEntry, state: DeputyshipState, reason: DeputyshipEndReason?) {
        entry.state = state
        entry.endReason = reason
        entry.endedAt = world.now
        if (!on(DeputyDefect.AUTOMATIC_VERSION_UNCHANGED)) entry.version++
        evidence(entry, if (state == DeputyshipState.EXPIRED) "EXPIRE" else "END", null)
    }

    private fun evidence(entry: DeputyEntry, transition: String, context: SecurityContext?) {
        val id = entry.id.toString()
        val represented = entry.represented.toString()
        val deputy = entry.deputy.toString()
        if (!on(DeputyDefect.DEPUTY_AUDIT_MISSING)) {
            val actor = context?.let { Actor(it.issuer, it.principalId) }
                ?: Actor("system", if (on(DeputyDefect.DEPUTY_AUDIT_WRONG_SYSTEM_ACTOR)) "other" else "governance-scheduler")
            world.access.effects.audit(world.now, context, "DEPUTYSHIP_CHANGE",
                ObjectRef("DEPUTYSHIP", null, id, entry.version),
                Governance(transition, toState = entry.state.name, identityId = represented,
                    deputyIdentityId = deputy, validFrom = entry.validFrom, validTo = entry.validTo,
                    endReason = entry.endReason?.name), auditActor = actor,
                outcome = if (on(DeputyDefect.DEPUTY_AUDIT_WRONG_OUTCOME)) "SUCCESS" else "EXECUTED")
        }
        if (!on(DeputyDefect.DEPUTY_EVENT_MISSING)) {
            val causes = if (context == null && on(DeputyDefect.DEPUTY_EVENT_OMITS_SCHEDULED_CAUSE)) null
            else if (context == null) {
                val cause = if (on(DeputyDefect.DEPUTY_EVENT_OMITS_SCHEDULED_PERSON)) {
                    entry.appointedBy.copy(personId = null)
                } else entry.appointedBy
                CauseSet.of(setOf(CauseOrigin.SCHEDULE), setOf(cause))
            } else CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(world.actorRecord(context)))
            world.access.effects.event(world.now, context, "DeputyshipChanged.v1",
                entry.id, entry.represented, entry.version, mapOf(
                    "deputyshipId" to id, "representedIdentityId" to represented, "deputyIdentityId" to deputy,
                    "state" to entry.state.name, "validFrom" to entry.validFrom.toString(),
                    "validTo" to entry.validTo.toString(),
                ), eventCauses = causes)
        }
    }

    override fun get(context: SecurityContext, deputyshipId: UUID): DeputyshipView {
        val entry = world.deputies[deputyshipId]?.takeIf {
            world.access.inTenantA(context) || on(DeputyDefect.GET_FOREIGN_TENANT)
        }
        if (on(DeputyDefect.GET_EXISTENCE_BEFORE_PERMISSION) && entry == null) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val own = world.identityOf(context)
        val party = entry != null && own != null &&
            (own == entry.represented || (own == entry.deputy && !on(DeputyDefect.GET_DEPUTY_NOT_PARTY)))
        val allowed = (party && !on(DeputyDefect.GET_PARTY_NEEDS_PERMISSION)) || "deputy.read" in context.permissions ||
            (entry != null && allowsObjectRead(context, "deputy.read", deputyshipId)) || on(DeputyDefect.GET_UNCHECKED)
        if (!allowed) throw rejected(ErrorCode.ACCESS_DENIED)
        return (entry ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)).view()
    }

    private fun allowsObjectRead(context: SecurityContext, action: String, id: UUID? = null) =
        world.access.inTenantA(context) && world.access.allowsObject(world.access.actorOf(context), action, id)

    override fun list(context: SecurityContext, identityId: UUID, cursor: String?, limit: Int?):
        IamPage<DeputyshipView> {
        val own = world.identityOf(context)
        val allowed = own == identityId || "deputy.read" in context.permissions || on(DeputyDefect.LIST_UNCHECKED)
        if (!allowed && on(DeputyDefect.LIST_FOREIGN_EMPTY)) return IamPage(emptyList(), null)
        limitBetween(paging, limit, { if (!allowed) throw rejected(ErrorCode.ACCESS_DENIED) }) {
            if (!world.access.inTenantA(context) && !on(DeputyDefect.LIST_FOREIGN_TENANT)) {
                throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            }
        }
        val mine = world.deputies.values.filter {
            on(DeputyDefect.LIST_ALL_IDENTITIES) ||
                (it.represented == identityId && !on(DeputyDefect.LIST_ONLY_AS_DEPUTY)) ||
                (it.deputy == identityId && !on(DeputyDefect.LIST_ONLY_AS_REPRESENTED))
        }
        val page = pageOf(byId(mine, { it.id }, paging), { it.id.toString() }, cursor, limit, paging)
        return IamPage(page.items.map { it.view() }, page.nextCursor)
    }
}
