package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.CampaignDefinition
import io.github.pt9912.openiam.iam.api.CampaignItem
import io.github.pt9912.openiam.iam.api.CampaignReport
import io.github.pt9912.openiam.iam.api.CampaignReportItem
import io.github.pt9912.openiam.iam.api.CampaignStartPreview
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.api.CampaignView
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RecertificationDecision
import io.github.pt9912.openiam.iam.api.RecertificationItemStatus
import io.github.pt9912.openiam.iam.api.RecertificationPort
import io.github.pt9912.openiam.iam.api.ResponsibleView
import io.github.pt9912.openiam.iam.api.Representation
import io.github.pt9912.openiam.iam.testing.FIXED_NOW
import java.time.Instant
import java.util.UUID

private const val MANAGE = "recertification.manage"
private const val DECIDE = "recertification.decide"
private const val READ = "recertification.read"
private const val ESCALATION = "recertification.escalation.decide"

/** Eine Kampagne im Speicher. */
internal class CampaignEntry(
    val id: UUID,
    val roleIds: List<UUID>?,
    val offerIds: List<UUID>?,
    val identityIds: List<UUID>?,
    val reviewers: List<Actor>,
    val deadline: Instant,
    val autoRevoke: Boolean,
    val createdBy: ActorRecord,
) {
    var state = CampaignState.DRAFT
    var startedBy: ActorRecord? = null
    var startedAt: Instant? = null
    var closedAt: Instant? = null
    var version = 1L
}

/** Eine Position der Kampagne im Speicher; [grant] wahr: ein Zugriff, sonst eine Zuweisung. */
internal class ItemEntry(
    val campaignId: UUID,
    val assignmentId: UUID,
    val identityId: UUID,
    val roleId: UUID?,
    val offerId: UUID?,
    val targetId: UUID?,
    val grant: Boolean,
) {
    var status = RecertificationItemStatus.OPEN
    var decidedBy: ActorRecord? = null
    var decidedAt: Instant? = null
    var version = 1L
}

/**
 * `RecertificationPort` im Speicher nach SPEC-312 Nr. 1 bis 6 und 9 für Kampagnen ohne `autoRevoke`; der Start mit
 * `autoRevoke`, `previewStart`, `decideStart` und `withdrawStart` (SPEC-312 Nr. 7) tragen das Double nicht, ebenso
 * keine Zeitsteuerung der Fristen.
 */
internal class MemoryRecertifications(
    private val world: MemoryGovernanceWorld,
    private val defect: CampaignDefect? = null,
    command: CommandDefect? = null,
    private val paging: PageDefect? = null,
) : RecertificationPort {
    private val campaigns = LinkedHashMap<UUID, CampaignEntry>()
    private val items = HashMap<UUID, MutableList<ItemEntry>>()
    private val viewCommands = CommandGuard<CampaignView>(command)
    private val itemCommands = CommandGuard<CampaignItem>(command)
    private val access get() = world.access

    private fun on(x: CampaignDefect) = defect == x

    private fun find(c: SecurityContext, id: UUID, foreign: CampaignDefect): CampaignEntry? =
        campaigns[id]?.takeIf { access.inTenantA(c) || on(foreign) }

    private fun conflict() = rejected(ErrorCode.OBJECT_VERSION_CONFLICT)

    private fun denied() = rejected(ErrorCode.ACCESS_DENIED)

    private fun view(e: CampaignEntry) = CampaignView(
        e.id, if (on(CampaignDefect.ROLE_IDS_DROPPED)) null else e.roleIds,
        if (on(CampaignDefect.OFFER_IDS_DROPPED)) null else e.offerIds,
        if (on(CampaignDefect.IDENTITY_IDS_DROPPED)) null else e.identityIds,
        if (on(CampaignDefect.REVIEWERS_DROPPED)) e.reviewers.take(1) else e.reviewers,
        if (on(CampaignDefect.DEADLINE_SHIFTED)) e.deadline.plusSeconds(1) else e.deadline,
        e.autoRevoke && !on(CampaignDefect.AUTO_REVOKE_DROPPED),
        if (on(CampaignDefect.CREATED_BY_WITHOUT_IDENTITY)) ActorRecord(e.createdBy.issuer, e.createdBy.principalId)
        else e.createdBy,
        e.startedBy, null, if (on(CampaignDefect.STATE_NOT_DRAFT) && e.state == CampaignState.DRAFT) {
            CampaignState.PENDING
        } else {
            e.state
        },
        e.startedAt, e.closedAt, null, e.version,
    )

    override fun create(context: SecurityContext, definition: CampaignDefinition, commandId: String): CampaignView {
        val permitted = {
            if (!on(CampaignDefect.CREATE_UNCHECKED) && MANAGE !in context.permissions) throw denied()
        }
        return viewCommands.once(context, "create", commandId, definition, permitted) { build(context, definition) }
    }

    private fun build(c: SecurityContext, d: CampaignDefinition): CampaignView {
        val serviceFirst = on(CampaignDefect.SERVICE_CHECKED_FIRST)
        if (serviceFirst) checkServiceReviewers(c, d)
        checkScope(c, d)
        checkReviewers(c, d)
        checkDeadline(d)
        if (!serviceFirst) {
            checkSelfAppointment(c, d)
            checkServiceReviewers(c, d)
        }
        checkPolicy(d)
        val deadline = d.deadline
        val entry = CampaignEntry(
            access.nextId(), d.roleIds, d.offerIds, d.identityIds, d.reviewers, deadline, d.autoRevoke,
            world.actorRecord(c),
        )
        campaigns[entry.id] = entry
        return view(entry)
    }

    private fun invalid(): Nothing = throw rejectedByRule("CAMPAIGN_INVALID")

    private fun checkScope(c: SecurityContext, d: CampaignDefinition) {
        val lists = listOfNotNull(d.roleIds, d.offerIds, d.identityIds)
        val oneList = lists.size == 1 || (lists.isEmpty() && on(CampaignDefect.NO_LIST_ACCEPTED)) ||
            (lists.size > 1 && on(CampaignDefect.TWO_LISTS_ACCEPTED))
        if (!oneList) invalid()
        if (lists.any { it.isEmpty() } && !on(CampaignDefect.EMPTY_LIST_ACCEPTED)) invalid()
        val tenant = access.inTenantA(c) || on(CampaignDefect.CREATE_FOREIGN_TENANT)
        if (!tenant || !objectsExist(d)) invalid()
    }

    private fun objectsExist(d: CampaignDefinition) =
        d.roleIds.orEmpty().all { it in access.roles || on(CampaignDefect.UNKNOWN_ROLE_ACCEPTED) } &&
            d.offerIds.orEmpty().all { it in access.offers || on(CampaignDefect.UNKNOWN_OFFER_ACCEPTED) } &&
            d.identityIds.orEmpty().all { it in access.identities || on(CampaignDefect.UNKNOWN_IDENTITY_ACCEPTED) }

    private fun checkReviewers(c: SecurityContext, d: CampaignDefinition) {
        if (d.reviewers.isEmpty() && !on(CampaignDefect.NO_REVIEWERS_ACCEPTED)) invalid()
        if (d.reviewers.toSet().size != d.reviewers.size && !on(CampaignDefect.DUPLICATE_REVIEWERS_ACCEPTED)) invalid()
        val linked = d.reviewers.all { access.links[it] in access.identities }
        if (!linked && !on(CampaignDefect.REVIEWER_WITHOUT_IDENTITY_ACCEPTED)) invalid()
    }

    private fun checkDeadline(d: CampaignDefinition) {
        val now = if (on(CampaignDefect.DEADLINE_FROM_FIXED_NOW)) FIXED_NOW else world.now
        val future = when {
            on(CampaignDefect.DEADLINE_PAST_ACCEPTED) -> true
            on(CampaignDefect.DEADLINE_NOW_ACCEPTED) -> !d.deadline.isBefore(now)
            on(CampaignDefect.DEADLINE_ONE_SECOND_REFUSED) -> d.deadline.isAfter(now.plusSeconds(1))
            else -> d.deadline.isAfter(now)
        }
        if (!future) invalid()
    }

    private fun checkSelfAppointment(c: SecurityContext, d: CampaignDefinition) {
        val own = world.identityOf(c)
        val person = own?.let(world::person)
        val self = d.reviewers.any { reviewer ->
            val identity = access.links[reviewer]
            (reviewer.issuer == c.issuer && reviewer.principalId == c.principalId &&
                !on(CampaignDefect.SELF_REVIEWER_ACCEPTED)) ||
                (!on(CampaignDefect.SELF_PERSON_ACCEPTED) && person != null && identity != null &&
                    world.person(identity) == person)
        }
        if (self) throw rejectedByRule("SELF_APPOINTMENT_REJECTED")
    }

    private fun checkServiceReviewers(c: SecurityContext, d: CampaignDefinition) {
        if (on(CampaignDefect.SERVICE_REVIEWER_ACCEPTED)) return
        val service = d.reviewers.any { access.identities[access.links[it]]?.kind == IdentityKind.SERVICE }
        if (!service) return
        throw if (on(CampaignDefect.SERVICE_CODE_INVALID)) rejectedByRule("CAMPAIGN_INVALID") else denied()
    }

    private fun checkPolicy(d: CampaignDefinition) {
        if (on(CampaignDefect.REVIEWER_WITHOUT_POLICY_ACCEPTED)) return
        val checked = if (on(CampaignDefect.ONLY_FIRST_REVIEWER_CHECKED)) d.reviewers.take(1) else d.reviewers
        val allowed = checked.all {
            world.allows(it, DECIDE) || (on(CampaignDefect.REVIEWER_ANY_ACTION_ACCEPTED) && anyAction(it))
        }
        if (!allowed) invalid()
    }

    private fun anyAction(actor: Actor) =
        listOf("recertification.approve", MANAGE, READ).any { world.allows(actor, it) }

    override fun start(context: SecurityContext, campaignId: UUID, expectedVersion: Long, commandId: String):
        CampaignView {
        val known = find(context, campaignId, CampaignDefect.START_FOREIGN_TENANT)
        if (on(CampaignDefect.START_EXISTENCE_BEFORE_PERMISSION) && known == null) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val permitted = {
            if (!on(CampaignDefect.START_UNCHECKED) && MANAGE !in context.permissions) throw denied()
        }
        return viewCommands.once(
            context, "start", commandId, listOf(campaignId, expectedVersion), permitted,
            on(CampaignDefect.REPLAY_RECHECKS),
        ) {
            val e = find(context, campaignId, CampaignDefect.START_FOREIGN_TENANT)
                ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            startNow(context, e, expectedVersion)
        }
    }

    private fun startNow(c: SecurityContext, e: CampaignEntry, expectedVersion: Long): CampaignView {
        checkStartable(e, expectedVersion)
        if (e.autoRevoke) throw UnsupportedOperationException("start mit autoRevoke trägt das Double nicht")
        val positions = scope(e)
        items[e.id] = positions.toMutableList()
        val empty = positions.isEmpty() && !on(CampaignDefect.EMPTY_NOT_CLOSED)
        e.state = if (empty) CampaignState.CLOSED else CampaignState.RUNNING
        e.startedBy = world.actorRecord(c).takeUnless { on(CampaignDefect.STARTED_BY_MISSING) }
        e.startedAt = if (on(CampaignDefect.STARTED_AT_EPOCH)) Instant.EPOCH else world.now
        if (empty && !on(CampaignDefect.CLOSED_AT_MISSING)) e.closedAt = world.now
        if (!on(CampaignDefect.START_KEEPS_VERSION)) e.version++
        return view(e)
    }

    private fun checkStartable(e: CampaignEntry, expectedVersion: Long) {
        if (!on(CampaignDefect.START_VERSION_UNCHECKED) && expectedVersion != e.version) throw conflict()
        if (e.state != CampaignState.DRAFT && !on(CampaignDefect.START_STATE_UNCHECKED)) {
            throw rejectedByRule("CAMPAIGN_STATE_INVALID")
        }
        val late = when {
            on(CampaignDefect.START_DEADLINE_UNCHECKED) -> false
            on(CampaignDefect.START_DEADLINE_INCLUSIVE) -> world.now.isAfter(e.deadline)
            else -> !world.now.isBefore(e.deadline)
        }
        if (late) throw rejectedByRule("CAMPAIGN_STATE_INVALID")
    }

    private fun live(state: AssignmentState) = when {
        on(CampaignDefect.POSITIONS_INCLUDE_ENDED) -> true
        on(CampaignDefect.POSITIONS_ONLY_ACTIVE) -> state == AssignmentState.ACTIVE
        else -> state == AssignmentState.ACTIVE || state == AssignmentState.SCHEDULED
    }

    /** Je Zuweisung bzw. Zugriff des Umfangs, die bzw. der jetzt besteht oder vorgemerkt ist, eine Position `OPEN`. */
    private fun scope(e: CampaignEntry): List<ItemEntry> {
        val assignments = access.assignments.values.filter { live(it.state) }
        val grants = access.grants.values.filter { live(it.state) || (on(CampaignDefect.OFFER_SCOPE_INCLUDES_ENDED)) }
        return when {
            e.roleIds != null -> assignments.filter { it.roleId in e.roleIds }.map { assignmentItem(e, it) }
            e.offerIds != null -> offerItems(e, grants)
            else -> identityItems(e, assignments, grants)
        }
    }

    private fun assignmentItem(e: CampaignEntry, a: AssignmentEntry) = ItemEntry(
        e.id, a.id, if (on(CampaignDefect.ITEM_IDENTITY_WRONG)) a.id else a.identityId,
        if (on(CampaignDefect.ITEM_ROLE_DROPPED)) null else a.roleId, null, null, false,
    )

    private fun offerItems(e: CampaignEntry, grants: List<GrantEntry>): List<ItemEntry> {
        val relations = e.offerIds.orEmpty().mapNotNull { access.offers[it]?.def?.relationTypeId }.toSet()
        return grants.filter { it.relationTypeId in relations || on(CampaignDefect.OFFER_SCOPE_ALL_RELATIONS) }
            .map { grantItem(e, it) }
    }

    private fun identityItems(e: CampaignEntry, assignments: List<AssignmentEntry>, grants: List<GrantEntry>):
        List<ItemEntry> {
        val identities = e.identityIds.orEmpty().toSet()
        val own = assignments.filter { it.identityId in identities }
        val kept = if (on(CampaignDefect.IDENTITY_SCOPE_FIRST_ONLY)) own.groupBy { it.identityId }
            .values.mapNotNull { it.firstOrNull() } else own
        val access = grants.filter { it.identityId in identities }
        return kept.map { assignmentItem(e, it) } + access.map { grantItem(e, it) }
    }

    private fun grantItem(e: CampaignEntry, g: GrantEntry): ItemEntry {
        val offer = access.offers.entries.firstOrNull { it.value.def.relationTypeId == g.relationTypeId }?.key
        return ItemEntry(
            e.id, g.id, g.identityId, if (on(CampaignDefect.OFFER_ITEM_ROLE_SET)) UUID(0, 1) else null,
            if (on(CampaignDefect.OFFER_ITEM_WITHOUT_OFFER)) null else offer, g.targetId, true,
        )
    }

    override fun decide(
        context: SecurityContext,
        campaignId: UUID,
        assignmentId: UUID,
        decision: RecertificationDecision,
        representedIdentityId: UUID?,
        expectedVersion: Long,
        commandId: String,
    ): CampaignItem {
        val known = find(context, campaignId, CampaignDefect.DECIDE_FOREIGN_TENANT)
        if (on(CampaignDefect.DECIDE_EXISTENCE_BEFORE_PERMISSION) && known == null) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val content = listOf(campaignId, assignmentId, decision, representedIdentityId, expectedVersion)
        val permitted = { if (!on(CampaignDefect.DECIDE_UNCHECKED) && DECIDE !in context.permissions) throw denied() }
        return itemCommands.once(
            context, "decide", commandId, content, permitted, on(CampaignDefect.REPLAY_RECHECKS),
            beforeReplayComparison = {
                if (!on(CampaignDefect.REPLAY_CHECKS_IDENTITY_AFTER_CONTENT)) world.checkReplayIdentity(context)
            },
            replayCheck = {
                if (on(CampaignDefect.REPLAY_CHECKS_IDENTITY_AFTER_CONTENT)) world.checkReplayIdentity(context)
                if (!on(CampaignDefect.REPLAY_SKIPS_CONDITION)) checkCondition(world.replayContext(context))
            },
        ) {
            val campaign = find(context, campaignId, CampaignDefect.DECIDE_FOREIGN_TENANT)
                ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            val item = items[campaign.id].orEmpty().firstOrNull { it.assignmentId == assignmentId }
                ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            decideNow(context, campaign, item, decision, representedIdentityId, expectedVersion)
        }
    }

    private fun decideNow(
        c: SecurityContext,
        campaign: CampaignEntry,
        item: ItemEntry,
        decision: RecertificationDecision,
        represented: UUID?,
        expectedVersion: Long,
    ): CampaignItem {
        if (represented != null && !on(CampaignDefect.REPRESENTED_IGNORED)) throw denied()
        if (!on(CampaignDefect.REVIEWER_UNCHECKED) && Actor(c.issuer, c.principalId) !in campaign.reviewers) {
            throw denied()
        }
        checkInOrder(c, campaign, item, expectedVersion)
        checkStock(campaign, item)
        return conclude(c, campaign, item, decision)
    }

    /** Version, Zustand und Frist, Status, Bedingung, eigene Zuweisung; eine Verletzung vertauscht die Reihenfolge. */
    private fun checkInOrder(c: SecurityContext, campaign: CampaignEntry, item: ItemEntry, expectedVersion: Long) {
        val current = if (on(CampaignDefect.VERSION_OF_CAMPAIGN)) campaign.version else item.version
        val version = { if (!on(CampaignDefect.VERSION_UNCHECKED) && expectedVersion != current) throw conflict() }
        val state = { checkRunning(campaign) }
        val status = {
            if (!on(CampaignDefect.STATUS_UNCHECKED) && item.status != RecertificationItemStatus.OPEN) throw decided()
        }
        val condition = { if (!on(CampaignDefect.CONDITION_UNCHECKED)) checkCondition(c) }
        val own = { if (!on(CampaignDefect.OWN_UNCHECKED)) checkOwn(c, item) }
        val steps = when {
            on(CampaignDefect.VERSION_AFTER_STATE) -> listOf(state, version, status, condition, own)
            on(CampaignDefect.STATUS_BEFORE_VERSION) -> listOf(status, version, state, condition, own)
            on(CampaignDefect.CONDITION_BEFORE_STATUS) -> listOf(version, state, condition, status, own)
            on(CampaignDefect.OWN_BEFORE_CONDITION) -> listOf(version, state, status, own, condition)
            else -> listOf(version, state, status, condition, own)
        }
        steps.forEach { it() }
    }

    private fun decided() = rejectedByRule("RECERTIFICATION_ITEM_DECIDED")

    private fun checkRunning(campaign: CampaignEntry) {
        val late = when {
            on(CampaignDefect.DEADLINE_UNCHECKED) -> false
            on(CampaignDefect.DEADLINE_INCLUSIVE) -> world.now.isAfter(campaign.deadline)
            else -> !world.now.isBefore(campaign.deadline)
        }
        if (campaign.state != CampaignState.RUNNING || late) throw rejectedByRule("CAMPAIGN_STATE_INVALID")
    }

    private fun checkCondition(c: SecurityContext) {
        val identity = world.identityOf(c)
        if (identity == null) {
            throw rejected(
                if (on(CampaignDefect.CONDITION_CODE_DENIED)) ErrorCode.ACCESS_DENIED
                else ErrorCode.IDENTITY_CONTEXT_MISSING,
            )
        }
        val seed = access.identities[identity]
        val active = seed != null && (seed.assignable || on(CampaignDefect.CONDITION_IGNORES_STATE)) &&
            seed.everActive && seed.kind == IdentityKind.PERSON
        if (!active) throw denied()
    }

    private fun checkOwn(c: SecurityContext, item: ItemEntry) {
        val identity = world.identityOf(c)
        val own = if (on(CampaignDefect.OWN_BY_IDENTITY_ONLY)) {
            identity == item.identityId
        } else {
            val person = identity?.let(world::person)
            person != null && person == world.person(item.identityId)
        }
        if (own) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun ended(item: ItemEntry): Boolean =
        if (item.grant) access.grants[item.assignmentId]?.state == AssignmentState.ENDED
        else access.assignments[item.assignmentId]?.state == AssignmentState.ENDED

    /** Der Bestand der Zuweisung: sonst wird die Position `LAPSED`, das Ergebnis ist `RECERTIFICATION_ITEM_DECIDED`. */
    private fun checkStock(campaign: CampaignEntry, item: ItemEntry) {
        if (on(CampaignDefect.LAPSED_UNCHECKED) || !ended(item)) return
        if (!on(CampaignDefect.LAPSED_NOT_RECORDED)) {
            item.status = RecertificationItemStatus.LAPSED
            item.version++
            closeIfDone(campaign)
        }
        throw decided()
    }

    private fun conclude(
        c: SecurityContext,
        campaign: CampaignEntry,
        item: ItemEntry,
        decision: RecertificationDecision,
    ): CampaignItem {
        val revoke = decision == RecertificationDecision.REVOKE
        item.status = if (revoke) RecertificationItemStatus.REVOKED else RecertificationItemStatus.CONFIRMED
        applyEffect(item, revoke)
        item.decidedBy = world.actorRecord(c).let {
            if (on(CampaignDefect.DECIDED_BY_WITHOUT_IDENTITY)) ActorRecord(it.issuer, it.principalId) else it
        }
        item.decidedAt = if (on(CampaignDefect.DECIDED_AT_EPOCH)) Instant.EPOCH else world.now
        if (!on(CampaignDefect.DECIDE_KEEPS_VERSION)) item.version++
        closeIfDone(campaign)
        val represented = if (on(CampaignDefect.DECIDE_REPRESENTED_SET)) {
            Representation(UUID(0, 1), UUID(0, 2), null, null)
        } else {
            null
        }
        return CampaignItem(
            campaign.id, item.assignmentId, item.identityId, subjectPerson(item), item.roleId, item.offerId,
            item.targetId, item.status, null, item.decidedBy, item.decidedAt, represented, null, null, item.version,
        )
    }

    /** `REVOKE` beendet die Zuweisung bzw. den Zugriff mit `RECERTIFICATION`, `CONFIRM` ändert sie nicht. */
    private fun applyEffect(item: ItemEntry, revoke: Boolean) {
        val endAssignment = !item.grant && if (revoke) {
            !on(CampaignDefect.REVOKE_KEEPS_ASSIGNMENT)
        } else {
            on(CampaignDefect.CONFIRM_ENDS_ASSIGNMENT)
        }
        if (endAssignment) {
            if (revoke && on(CampaignDefect.REVOKE_ONLY_BUMPS_ASSIGNMENT_VERSION)) {
                access.assignments[item.assignmentId]?.let { it.version++ }
            } else {
                endAssignment(item.assignmentId)
            }
        }
        if (revoke && item.grant && !on(CampaignDefect.REVOKE_KEEPS_ACCESS)) endGrants(item)
    }

    private fun subjectPerson(item: ItemEntry): UUID = when {
        on(CampaignDefect.SUBJECT_PERSON_IS_IDENTITY) -> item.identityId
        on(CampaignDefect.SUBJECT_PERSON_MISSING) -> UUID(0, 0)
        else -> world.personId(world.person(item.identityId) ?: "")
    }

    private fun endAssignment(id: UUID) {
        access.assignments[id]?.let {
            it.state = AssignmentState.ENDED
            it.endReason = AssignmentEndReason.RECERTIFICATION
            it.version++
        }
    }

    private fun endGrants(item: ItemEntry) {
        val all = if (on(CampaignDefect.REVOKE_ENDS_ALL_ACCESS)) {
            access.grants.values.filter { it.identityId == item.identityId }
        } else {
            listOfNotNull(access.grants[item.assignmentId])
        }
        all.forEach {
            it.state = AssignmentState.ENDED
            it.endReason = "RECERTIFICATION"
            it.version++
        }
    }

    private fun closeIfDone(campaign: CampaignEntry) {
        val rest = items[campaign.id].orEmpty().none { it.status == RecertificationItemStatus.OPEN }
        val early = on(CampaignDefect.CLOSES_EARLY)
        if (campaign.state == CampaignState.RUNNING && (rest || early) && !on(CampaignDefect.CAMPAIGN_STAYS_RUNNING)) {
            campaign.state = CampaignState.CLOSED
            campaign.closedAt = if (on(CampaignDefect.CLOSED_BY_DECIDE_AT_MISSING)) null else world.now
            campaign.version++
        }
    }

    /** SPEC-312 Nr. 5: endet die Zuweisung sonst, wird die Position `LAPSED`; ohne offene Position `CLOSED`. */
    private fun refresh(campaign: CampaignEntry) {
        if (campaign.state != CampaignState.RUNNING && campaign.state != CampaignState.ESCALATED) return
        val list = items.getOrPut(campaign.id) { ArrayList() }
        if (on(CampaignDefect.POSITIONS_LIVE)) {
            list += scope(campaign).filter { s -> list.none { it.assignmentId == s.assignmentId } }
        }
        if (!on(CampaignDefect.LAPSED_NOT_RECORDED)) {
            val decidable = setOf(RecertificationItemStatus.OPEN, RecertificationItemStatus.CONFIRMED)
            list.filter { it.status in decidable && ended(it) }.forEach {
                it.status = RecertificationItemStatus.LAPSED
                it.version++
            }
        }
        closeIfDone(campaign)
    }

    private fun approveOnlyCanReport(c: SecurityContext) =
        on(CampaignDefect.APPROVE_CAN_REPORT) && "recertification.approve" in c.permissions

    private fun readable(c: SecurityContext, campaign: CampaignEntry): Boolean {
        if (on(CampaignDefect.GET_UNCHECKED) || on(CampaignDefect.REPORT_UNCHECKED)) return true
        val reviewer = Actor(c.issuer, c.principalId) in campaign.reviewers
        val perms = c.permissions
        return approveOnlyCanReport(c) || (READ in perms && !on(CampaignDefect.READ_PERMISSION_IGNORED)) ||
            (DECIDE in perms && (reviewer || on(CampaignDefect.DECIDE_PERMISSION_READS))) ||
            (reviewer && on(CampaignDefect.REVIEWER_WITHOUT_PERMISSION_READS)) ||
            (ESCALATION in perms && !on(CampaignDefect.ESCALATION_CANNOT_READ)) ||
            (MANAGE in perms && on(CampaignDefect.MANAGE_CAN_READ))
    }

    private fun mayRead(c: SecurityContext) =
        approveOnlyCanReport(c) || listOf(READ, DECIDE, ESCALATION).any { it in c.permissions } ||
            (on(CampaignDefect.MANAGE_CAN_READ) && MANAGE in c.permissions)

    override fun get(context: SecurityContext, campaignId: UUID): CampaignView {
        val campaign = find(context, campaignId, CampaignDefect.GET_FOREIGN_TENANT)
        if (on(CampaignDefect.GET_EXISTENCE_BEFORE_PERMISSION) && campaign == null) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val unchecked = on(CampaignDefect.GET_UNCHECKED) || on(CampaignDefect.REVIEWER_WITHOUT_PERMISSION_READS)
        val canApprove = "recertification.approve" in context.permissions && !on(CampaignDefect.APPROVE_CANNOT_GET)
        if (!mayRead(context) && !canApprove && !unchecked) throw denied()
        if (campaign == null) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        if (!canApprove && !readable(context, campaign)) throw denied()
        refresh(campaign)
        return view(campaign)
    }

    override fun report(context: SecurityContext, campaignId: UUID, cursor: String?, limit: Int?): CampaignReport {
        val known = find(context, campaignId, CampaignDefect.REPORT_FOREIGN_TENANT)
        if (on(CampaignDefect.REPORT_EXISTENCE_BEFORE_PERMISSION) && known == null) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val unchecked = on(CampaignDefect.REPORT_UNCHECKED) || on(CampaignDefect.REVIEWER_WITHOUT_PERMISSION_READS)
        val permit = { if (!mayRead(context) && !unchecked) throw denied() }
        return limitBetween(paging, limit, permit) {
            val campaign = find(context, campaignId, CampaignDefect.REPORT_FOREIGN_TENANT)
                ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            if (!readable(context, campaign)) throw denied()
            refresh(campaign)
            if (on(CampaignDefect.REPORT_BUMPS_VERSION)) campaign.version++
            reportOf(campaign, cursor, limit)
        }
    }

    private fun reportOf(campaign: CampaignEntry, cursor: String?, limit: Int?): CampaignReport {
        val ordered = byId(items[campaign.id].orEmpty(), { it.assignmentId }, paging)
        val page = pageOf(ordered, { it.assignmentId.toString() }, cursor, limit, paging)
        val state = if (on(CampaignDefect.HEADER_VARIES) && cursor != null) CampaignState.CLOSED else campaign.state
        val entries = when {
            cursor != null && on(CampaignDefect.REPORT_STALLS) -> IamPage(emptyList(), cursor)
            cursor != null && on(CampaignDefect.REPORT_REPEATS_ITEMS_WITH_NEW_CURSOR) ->
                IamPage(ordered.take(1).map(::reportItem), "$cursor.next")
            else -> IamPage(page.items.map(::reportItem), page.nextCursor)
        }
        return CampaignReport(campaign.id, state, null, entries)
    }

    private fun reportItem(i: ItemEntry): CampaignReportItem {
        val kind = if (on(CampaignDefect.ITEM_KIND_SERVICE)) IdentityKind.SERVICE else
            access.identities[i.identityId]?.kind ?: IdentityKind.PERSON
        return CampaignReportItem(
            i.assignmentId, i.identityId, i.roleId, i.offerId, i.targetId, i.status, null,
            if (on(CampaignDefect.ITEM_DECIDED_BY_DROPPED)) null else i.decidedBy, i.decidedAt, null,
            if (on(CampaignDefect.ITEM_VERSION_ZERO)) 0L else i.version, kind,
            if (on(CampaignDefect.ITEM_RESPONSIBLE_SET)) ResponsibleView(null, false) else null, emptyMap(),
        )
    }

    override fun previewStart(context: SecurityContext, campaignId: UUID, cursor: String?, limit: Int?):
        CampaignStartPreview = unsupported()

    override fun decideStart(
        context: SecurityContext,
        campaignId: UUID,
        decision: ApprovalDecision,
        previewDigest: String?,
        expectedVersion: Long,
        commandId: String,
    ): CampaignView = unsupported()

    override fun withdrawStart(context: SecurityContext, campaignId: UUID, expectedVersion: Long, commandId: String):
        CampaignView = unsupported()

    private fun <T> unsupported(): T =
        throw UnsupportedOperationException("Zustimmung zum Start mit autoRevoke trägt das Double nicht")
}
