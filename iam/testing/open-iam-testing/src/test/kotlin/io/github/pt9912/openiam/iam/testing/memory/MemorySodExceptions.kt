package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.SodConflictCause
import io.github.pt9912.openiam.iam.api.SodConflictException
import io.github.pt9912.openiam.iam.api.SodConflictView
import io.github.pt9912.openiam.iam.api.SodExceptionPort
import io.github.pt9912.openiam.iam.api.SodExceptionState
import io.github.pt9912.openiam.iam.api.SodExceptionView
import io.github.pt9912.openiam.iam.testing.SodRuleSeed
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.time.Instant
import java.util.UUID

/** Eingespielte Verletzung von `SodExceptionPort` (SPEC-311, SPEC-314 Nr. 2); ohne sie gilt der Vertrag. */
enum class SodDefect {
    EXPIRES_EARLY,
    INITIAL_VERSION_ZERO,
    SKIPS_EXPIRATION,
    NO_EXPIRATION_NOTICE,
    EXPIRATION_NOTICE_WITHOUT_CONFLICT,
    EXPIRATION_OMITS_CAUSE,
    EXPIRATION_OMITS_PERSON,
    EXPIRATION_EVENT_OMITS_CAUSE,
    EXPIRATION_ENDS_ASSIGNMENTS,
    EXPIRATION_REMOVES_ASSIGNMENT_RELATION,
    CONFLICT_AUDIT_MISSING,
    CONFLICT_EVENT_MISSING,
    EXCEPTION_AUDIT_MISSING,
    EXCEPTION_AUDIT_WRONG_OUTCOME,
    EXCEPTION_IGNORES_DEPARTURE,
    DEPARTURE_STORES_EXPIRED,
    APPROVE_UNCHECKED,
    EXISTENCE_BEFORE_PERMISSION,
    NO_IDENTITY_ACCEPTED,
    CONDITION_IGNORES_STATE,
    CONDITION_IGNORES_EVER_ACTIVE,
    CONDITION_IGNORES_KIND,
    SELF_UNCHECKED,
    SELF_BY_IDENTITY_ONLY,
    SELF_BEFORE_CONDITION,
    SELF_AFTER_INPUT,
    JUSTIFICATION_EMPTY_ACCEPTED,
    JUSTIFICATION_NO_MAXIMUM,
    JUSTIFICATION_MAXIMUM_TOO_SHORT,
    JUSTIFICATION_DROPPED,
    UNTIL_EQUALS_NOW_ACCEPTED,
    UNTIL_BEFORE_NOW_ACCEPTED,
    DURATION_UNCHECKED,
    DURATION_LIMIT_EXCLUSIVE,
    RULE_UNKNOWN_ACCEPTED,
    RULE_IGNORES_PACKAGE,
    RULE_INACTIVE_ACCEPTED,
    IDENTITY_UNKNOWN_ACCEPTED,
    IDENTITY_LEFT_ACCEPTED,
    FOREIGN_TENANT_ACCEPTED,
    IDENTITY_IDS_ONLY_NAMED,
    PERSON_ID_IS_IDENTITY,
    STATE_NOT_ACTIVE,
    GRANTED_BY_UNSTAMPED,
    VALID_UNTIL_SHIFTED,
    GRANTED_AT_EPOCH,
    IDENTITY_ID_IS_PRIMARY,
    DETECTED_AT_EPOCH,
    CONFLICTS_UNCHECKED,
    CONFLICT_ONE_ROLE,
    CONFLICT_ACROSS_PERSONS,
    CONFLICT_CLOSED_INTERVALS,
    CONFLICT_COUNTS_ENDED,
    CONFLICT_ENDS_INCLUSIVE,
    CONFLICT_ONLY_PERSON_IDENTITY,
    CONFLICT_STAYS_AFTER_END,
    CONFLICT_ROLE_IDS_EMPTY,
    CAUSE_REF_IS_PACKAGE,
    EXCEPTIONS_ALL,
    EXCEPTIONS_IGNORE_RULE,
    EXCEPTIONS_IGNORE_PACKAGE,
    EXCEPTIONS_IGNORE_IDENTITIES,
    EXCEPTIONS_NONE,
    CONFLICTS_FOREIGN_TENANT,
    CONFLICTS_UNSORTED,
    CONFLICTS_SIGNED_ORDER,
}

/** `SodExceptionPort` im Speicher nach SPEC-311 Nr. 4 und Nr. 6 d). */
class MemorySodExceptions(
    private val world: MemoryGovernanceWorld,
    private val defect: SodDefect? = null,
    command: CommandDefect? = null,
    private val paging: PageDefect? = null,
) : SodExceptionPort {
    private val commands = CommandGuard<SodExceptionView>(command)
    private val initialVersion = if (defect == SodDefect.INITIAL_VERSION_ZERO) 0L else 1L

    init {
        world.onActivation = ::detect
    }

    private fun on(x: SodDefect) = defect == x

    private fun known(identity: UUID) = identity in world.access.identities

    private fun ruleOf(packageId: String, sodRuleId: String) = world.rules.firstOrNull {
        it.sodRuleId == sodRuleId && (it.packageId == packageId || on(SodDefect.RULE_IGNORES_PACKAGE))
    }

    override fun approve(
        context: SecurityContext,
        identityId: UUID,
        packageId: String,
        sodRuleId: String,
        justification: String,
        validUntil: Instant,
        commandId: String,
    ): SodExceptionView {
        if (on(SodDefect.EXISTENCE_BEFORE_PERMISSION) && (!known(identityId) || ruleOf(packageId, sodRuleId) == null)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val permitted = {
            if (!on(SodDefect.APPROVE_UNCHECKED) && "sod.exception.approve" !in context.permissions) {
                throw rejected(ErrorCode.ACCESS_DENIED)
            }
        }
        val content = listOf(identityId, packageId, sodRuleId, justification, validUntil)
        return commands.once(context, "approve", commandId, content, permitted) {
            create(context, identityId, packageId, sodRuleId, justification, validUntil)
        }
    }

    private fun create(
        c: SecurityContext,
        identity: UUID,
        packageId: String,
        ruleId: String,
        text: String,
        until: Instant,
    ): SodExceptionView {
        val own = world.identityOf(c)
        val inTenant = world.access.inTenantA(c) || on(SodDefect.FOREIGN_TENANT_ACCEPTED)
        val exists = (known(identity) && inTenant) || on(SodDefect.IDENTITY_UNKNOWN_ACCEPTED)
        if (on(SodDefect.SELF_BEFORE_CONDITION) && exists) checkSelf(own, identity)
        checkCondition(own)
        if (!exists) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        if (!on(SodDefect.SELF_BEFORE_CONDITION) && !on(SodDefect.SELF_AFTER_INPUT)) checkSelf(own, identity)
        checkInput(identity, packageId, ruleId, text, until)
        if (on(SodDefect.SELF_AFTER_INPUT)) checkSelf(own, identity)
        val person = world.person(identity)
        val identities = person?.let(world::identitiesOf) ?: emptyList()
        val personId = if (on(SodDefect.PERSON_ID_IS_IDENTITY)) identity else person?.let(world::personId) ?: identity
        val entry = ExceptionEntry(
            world.access.nextId(), identity, personId,
            if (on(SodDefect.IDENTITY_IDS_ONLY_NAMED)) listOf(identity) else identities,
            packageId, ruleId, text, grantedBy(c), world.now, until,
            if (on(SodDefect.STATE_NOT_ACTIVE)) SodExceptionState.EXPIRED else SodExceptionState.ACTIVE,
            initialVersion,
        )
        world.exceptions[entry.id] = entry
        evidence(entry, "APPROVE", c)
        return entry.view()
    }

    private fun grantedBy(c: SecurityContext) = world.actorRecord(c).let {
        if (on(SodDefect.GRANTED_BY_UNSTAMPED)) it.copy(identityId = null, personId = null) else it
    }

    private fun checkCondition(own: UUID?) {
        if (own == null) {
            if (on(SodDefect.NO_IDENTITY_ACCEPTED)) return
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val seed = world.access.identities[own] ?: throw rejected(ErrorCode.ACCESS_DENIED)
        val active = seed.assignable || on(SodDefect.CONDITION_IGNORES_STATE)
        val ever = seed.everActive || on(SodDefect.CONDITION_IGNORES_EVER_ACTIVE)
        val person = seed.kind == IdentityKind.PERSON || on(SodDefect.CONDITION_IGNORES_KIND)
        if (!active || !ever || !person) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun checkSelf(own: UUID?, identity: UUID) {
        if (on(SodDefect.SELF_UNCHECKED) || own == null) return
        val same = if (on(SodDefect.SELF_BY_IDENTITY_ONLY)) identity == own
        else world.person(identity) != null && world.person(identity) == world.person(own)
        if (same) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun checkInput(identity: UUID, packageId: String, ruleId: String, text: String, until: Instant) {
        val invalid = rejectedByRule("SOD_EXCEPTION_INVALID")
        checkText(text, invalid)
        checkUntil(until, invalid)
        val rule = ruleOf(packageId, ruleId)
        if (rule == null && !on(SodDefect.RULE_UNKNOWN_ACCEPTED)) throw invalid
        if (rule != null && !rule.active && !on(SodDefect.RULE_INACTIVE_ACCEPTED)) throw invalid
        val seed = world.access.identities[identity]
        if (seed != null && !seed.assignable && !on(SodDefect.IDENTITY_LEFT_ACCEPTED)) throw invalid
    }

    private fun checkText(text: String, invalid: Throwable) {
        val max = if (on(SodDefect.JUSTIFICATION_MAXIMUM_TOO_SHORT)) 1999 else 2000
        val lengthOk = (text.isNotEmpty() || on(SodDefect.JUSTIFICATION_EMPTY_ACCEPTED)) &&
            (text.length <= max || on(SodDefect.JUSTIFICATION_NO_MAXIMUM))
        if (!lengthOk) throw invalid
    }

    private fun checkUntil(until: Instant, invalid: Throwable) {
        val afterNow = when {
            on(SodDefect.UNTIL_BEFORE_NOW_ACCEPTED) -> true
            on(SodDefect.UNTIL_EQUALS_NOW_ACCEPTED) -> !until.isBefore(world.now)
            else -> until.isAfter(world.now)
        }
        if (!afterNow) throw invalid
        val limit = world.now.plus(NINETY_DAYS)
        val exceeded = if (on(SodDefect.DURATION_LIMIT_EXCLUSIVE)) !until.isBefore(limit) else until.isAfter(limit)
        if (exceeded && !on(SodDefect.DURATION_UNCHECKED)) throw invalid
    }

    private fun ExceptionEntry.view() = SodExceptionView(
        id, if (on(SodDefect.IDENTITY_ID_IS_PRIMARY)) identityIds.first() else identityId, personId, identityIds,
        packageId, sodRuleId, justification.takeUnless { on(SodDefect.JUSTIFICATION_DROPPED) }, grantedBy,
        if (on(SodDefect.GRANTED_AT_EPOCH)) Instant.EPOCH else grantedAt,
        if (on(SodDefect.VALID_UNTIL_SHIFTED)) validUntil.minusSeconds(1) else validUntil, state, version,
    )

    /** Meldet die Konflikte einer aktivierten Regel (SPEC-311 Nr. 6): je Person mit Konflikt eine Meldung. */
    private fun detect(rule: SodRuleSeed) {
        for (person in world.access.identities.values.map { it.person }.distinct()) {
            if (conflictOf(person, rule) != null) {
                world.notices += ConflictNotice(
                    world.primary(person), rule.packageId, rule.sodRuleId, rule.packageVersion, world.now,
                )
            }
        }
    }

    /** Die Identitäten, an deren Zuweisungen der Konflikt der Person besteht (SPEC-311 Nr. 2); `null` ohne Konflikt. */
    private fun conflictOf(person: String, rule: SodRuleSeed): List<UUID>? {
        val mine = if (on(SodDefect.CONFLICT_ACROSS_PERSONS)) world.access.identities.keys
        else world.identitiesOf(person).toSet()
        val live = world.access.assignments.values.filter {
            it.identityId in mine && it.roleId in rule.roleIds &&
                (it.state != AssignmentState.ENDED || on(SodDefect.CONFLICT_COUNTS_ENDED)) &&
                (it.validTo == null || stillValid(it.validTo))
        }
        val clash = if (on(SodDefect.CONFLICT_ONE_ROLE)) live.isNotEmpty()
        else live.any { a -> live.any { b -> a.roleId != b.roleId && overlaps(a, b) } }
        if (!clash) return null
        val identities = live.map { it.identityId }.distinct()
        return if (on(SodDefect.CONFLICT_ONLY_PERSON_IDENTITY)) listOf(world.primary(person)) else identities
    }

    private fun stillValid(to: Instant) = if (on(SodDefect.CONFLICT_ENDS_INCLUSIVE)) !to.isBefore(world.now)
    else to.isAfter(world.now)

    private fun overlaps(a: AssignmentEntry, b: AssignmentEntry): Boolean {
        val closed = on(SodDefect.CONFLICT_CLOSED_INTERVALS)
        val aEndsAfterBStarts = a.validTo == null ||
            (if (closed) !a.validTo.isBefore(b.validFrom) else a.validTo.isAfter(b.validFrom))
        val bEndsAfterAStarts = b.validTo == null ||
            (if (closed) !b.validTo.isBefore(a.validFrom) else b.validTo.isAfter(a.validFrom))
        return aEndsAfterBStarts && bEndsAfterAStarts
    }

    override fun conflicts(context: SecurityContext, cursor: String?, limit: Int?): IamPage<SodConflictView> {
        val permitted = {
            if (!on(SodDefect.CONFLICTS_UNCHECKED) && "sod.conflict.read" !in context.permissions) {
                throw rejected(ErrorCode.ACCESS_DENIED)
            }
        }
        val foreign = limitBetween(paging, limit, permitted) {
            !world.access.inTenantA(context) && !on(SodDefect.CONFLICTS_FOREIGN_TENANT)
        }
        if (foreign) return IamPage(emptyList(), null)
        val views = world.notices.mapNotNull { notice ->
            val rule = world.rules.firstOrNull { it.packageId == notice.packageId && it.sodRuleId == notice.sodRuleId }
            val person = world.person(notice.identityId)
            val identities = if (rule == null || person == null) null else conflictOf(person, rule)
                ?: listOf(notice.identityId).takeIf { on(SodDefect.CONFLICT_STAYS_AFTER_END) }
            if (rule == null || identities == null) null else view(notice, rule, identities)
        }
        val ordered = when (defect) {
            SodDefect.CONFLICTS_UNSORTED -> views
            SodDefect.CONFLICTS_SIGNED_ORDER -> views.sortedWith(compareBy({ it.identityId }, { key(it) }))
            else -> views.sortedWith(
                compareBy<SodConflictView, UUID>(UNSIGNED_ID_ORDER) { it.identityId }.thenBy { key(it) },
            )
        }
        return pageOf(ordered, ::key, cursor, limit, paging)
    }

    private fun key(v: SodConflictView) = "${v.identityId}/${v.packageId}/${v.sodRuleId}/${v.cause}/${v.causeRef}"

    private fun view(notice: ConflictNotice, rule: SodRuleSeed, identities: List<UUID>): SodConflictView {
        val covering = world.exceptions.values.filter {
            (it.packageId == rule.packageId || on(SodDefect.EXCEPTIONS_IGNORE_RULE) ||
                on(SodDefect.EXCEPTIONS_IGNORE_PACKAGE)) &&
                (it.sodRuleId == rule.sodRuleId || on(SodDefect.EXCEPTIONS_IGNORE_RULE)) &&
                (it.identityIds.containsAll(identities) || on(SodDefect.EXCEPTIONS_IGNORE_IDENTITIES))
        }.filter { !on(SodDefect.EXCEPTIONS_NONE) }
        val listed = if (on(SodDefect.EXCEPTIONS_ALL)) world.exceptions.values.toList() else covering
        return SodConflictView(
            notice.identityId, identities, notice.packageId, notice.sodRuleId,
            rule.roleIds.takeUnless { on(SodDefect.CONFLICT_ROLE_IDS_EMPTY) } ?: emptyList(),
            notice.cause,
            if (on(SodDefect.CAUSE_REF_IS_PACKAGE)) notice.packageId else notice.causeRef,
            notice.detectedAt.takeUnless { on(SodDefect.DETECTED_AT_EPOCH) } ?: Instant.EPOCH,
            notice.causes,
            listed.sortedBy { it.id }.map { SodConflictException(it.id, it.state, it.validUntil) },
        )
    }

    internal fun expireDue(): Int {
        val due = world.exceptions.values.filter {
            it.state == SodExceptionState.ACTIVE &&
                it.validUntil <= if (on(SodDefect.EXPIRES_EARLY)) world.now.plusSeconds(1) else world.now
        }
        if (on(SodDefect.SKIPS_EXPIRATION)) return 0
        due.forEach(::expire)
        return due.size
    }

    private fun expire(entry: ExceptionEntry) {
        entry.state = SodExceptionState.EXPIRED
        entry.version++
        evidence(entry, "EXPIRE", null)
        val rule = ruleOf(entry.packageId, entry.sodRuleId)?.takeIf { it.active } ?: return
        val person = world.person(entry.identityId) ?: return
        val affected = conflictOf(person, rule)
            ?: listOf(entry.identityId).takeIf { on(SodDefect.EXPIRATION_NOTICE_WITHOUT_CONFLICT) } ?: return
        val identity = world.primary(person)
        if (!on(SodDefect.NO_EXPIRATION_NOTICE)) {
            val actor = when {
                on(SodDefect.EXPIRATION_OMITS_CAUSE) -> ActorRecord("system", "governance-scheduler")
                on(SodDefect.EXPIRATION_OMITS_PERSON) -> entry.grantedBy.copy(personId = null)
                else -> entry.grantedBy
            }
            val causes = CauseSet.of(setOf(CauseOrigin.SCHEDULE), setOf(actor))
            val notice = ConflictNotice(identity, rule.packageId, rule.sodRuleId, entry.id.toString(),
                world.now, SodConflictCause.EXCEPTION_EXPIRED, causes)
            world.notices += notice
            conflictEvidence(notice, rule)
        }
        if (on(SodDefect.EXPIRATION_ENDS_ASSIGNMENTS) || on(SodDefect.EXPIRATION_REMOVES_ASSIGNMENT_RELATION)) {
            world.access.assignments.values.filter { it.identityId in affected }.forEach {
                if (on(SodDefect.EXPIRATION_ENDS_ASSIGNMENTS)) world.endAssignment(it.id)
                else it.relationPresent = false
            }
        }
    }

    internal fun departed(identity: UUID) {
        if (on(SodDefect.EXCEPTION_IGNORES_DEPARTURE)) return
        world.exceptions.values.filter {
            it.state == SodExceptionState.ACTIVE && (it.identityId == identity || it.personId == world.person(identity)
                ?.let(world::personId) && world.primary(requireNotNull(world.person(identity))) == identity)
        }.forEach {
            it.state = if (on(SodDefect.DEPARTURE_STORES_EXPIRED)) SodExceptionState.EXPIRED else SodExceptionState.ENDED
            it.version++
            evidence(it, "END", null, SodExceptionState.ENDED)
        }
    }

    private fun evidence(
        entry: ExceptionEntry,
        transition: String,
        context: SecurityContext?,
        reportedState: SodExceptionState = entry.state,
    ) {
        if (on(SodDefect.EXCEPTION_AUDIT_MISSING)) return
        world.access.effects.audit(world.now, context, "SOD_EXCEPTION_CHANGE",
            ObjectRef("SOD_EXCEPTION", null, entry.id.toString(), entry.version),
            Governance(transition, toState = reportedState.name, identityId = entry.identityId.toString(),
                packageId = entry.packageId, sodRuleId = entry.sodRuleId),
            outcome = if (on(SodDefect.EXCEPTION_AUDIT_WRONG_OUTCOME)) "SUCCESS" else "EXECUTED")
    }

    private fun conflictEvidence(notice: ConflictNotice, rule: SodRuleSeed) {
        val id = notice.identityId.toString()
        if (!on(SodDefect.CONFLICT_AUDIT_MISSING)) {
            world.access.effects.audit(world.now, null, "SOD_CONFLICT_DETECTED", ObjectRef("OBJECT", "identity", id, null),
                Governance("DETECT", identityId = id, packageId = notice.packageId, sodRuleId = notice.sodRuleId),
                outcome = "EXECUTED")
        }
        if (!on(SodDefect.CONFLICT_EVENT_MISSING)) {
            world.access.effects.event(world.now, null, "SodConflictDetected.v1", notice.identityId, notice.identityId, 1,
                mapOf("identityId" to id, "packageId" to notice.packageId, "sodRuleId" to notice.sodRuleId,
                    "roleIds" to rule.roleIds.map(UUID::toString), "detectedAt" to AuditJson.timestamp(notice.detectedAt)),
                eventCauses = notice.causes.takeUnless { on(SodDefect.EXPIRATION_EVENT_OMITS_CAUSE) })
        }
    }
}
