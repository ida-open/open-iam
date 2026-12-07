package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.api.CampaignView
import io.github.pt9912.openiam.iam.api.RecertificationItemStatus
import java.util.UUID

/** Die Szenarien von `RecertificationPort.start` ohne `autoRevoke` (SPEC-312 Nr. 2 b)). */
internal object StartScenarios {
    private val denied = ErrorCode.ACCESS_DENIED

    /** `DRAFT` nach `RUNNING`, je Zuweisung des Umfangs eine Position `OPEN`, ohne Position `CLOSED`, `deadline`. */
    fun starts(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        val held = listOf(run.holder(role), run.holder(role), run.holder(role, validFrom = FIXED_NOW.plus(days(5))))
        run.fixture.endAssignment(run.holder(role).second)
        val draft = run.create(run.preparedDefinition(roleIds = listOf(role)))
        checksPermissionAndExistence(run, draft)
        run.refused("start mit falscher version", draft) { run.start(draft, version = draft.version + 1) }
        val started = run.start(draft)
        oracle(started.campaignId == draft.campaignId && started.state == CampaignState.RUNNING &&
            started.version > draft.version) { "start: $started" }
        oracle(started.startedAt == FIXED_NOW && started.startedBy?.principalId == run.creator.name &&
            started.startedBy?.identityId == run.creator.identityId) { "startedBy und startedAt: $started" }
        oracle(started.approvedBy == null && started.closedAt == null && started.autoRevokeBlocked == null) {
            "start nennt Zustimmung, Abschluss oder Sperre: $started"
        }
        oracle(run.peek(started) == started) { "get nach start" }
        val items = run.items(started)
        val expected = held.map { it.second }.sortedWith(UNSIGNED_ID_ORDER)
        oracle(items.map { it.assignmentId } == expected) { "Positionen: ${items.map { it.assignmentId }}" }
        val open = items.all { it.status == RecertificationItemStatus.OPEN && it.decidedBy == null }
        val plain = items.all { it.overdueAt == null && it.decidedAt == null && it.offerId == null }
        oracle(open && plain && items.all { it.roleId == role && it.targetId == null }) {
            "Positionen nach start: $items"
        }
        oracle(items.associate { it.assignmentId to it.identityId } == held.associate { it.second to it.first }) {
            "identityId der Positionen: $items"
        }
        run.holder(role)
        oracle(run.items(started).size == held.size) { "eine Zuweisung nach dem Start gehört nicht zur Kampagne" }
        run.refused("start einer laufenden Kampagne", started) { run.start(started) }
        startsEmptyAndLate(run, role)
        startsForIdentitiesAndOffers(run)
    }

    private fun checksPermissionAndExistence(run: CampaignRun, draft: CampaignView) {
        run.refusedWith(denied, "start ohne recertification.manage", draft) {
            run.start(draft, ctx = run.creator.context())
        }
        run.refusedWith(denied, "start mit recertification.read, .decide und .approve allein", draft) {
            run.start(draft, ctx = run.creator.context(CAMPAIGN_READ, CAMPAIGN_DECIDE, CAMPAIGN_APPROVE))
        }
        val unknown = uuid(0x777)
        expectCode(denied, "start einer unbekannten Kennung ohne recertification.manage") {
            run.port.start(run.creator.context(), unknown, 1L, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "start einer unbekannten Kennung") {
            run.port.start(run.creator.context(CAMPAIGN_MANAGE), unknown, 1L, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "start im Mandanten B") {
            run.start(draft, ctx = run.creator.context(CAMPAIGN_MANAGE, tenant = TENANT_B, identified = false))
        }
        expectCode(denied, "start im Mandanten B ohne recertification.manage") {
            run.start(draft, ctx = run.creator.context(tenant = TENANT_B, identified = false))
        }
    }

    /** Ohne Position ist die Kampagne `CLOSED`; `start` verlangt eine `deadline` in der Zukunft. */
    private fun startsEmptyAndLate(run: CampaignRun, role: UUID) {
        val empty = run.start(run.create(run.preparedDefinition(roleIds = listOf(run.role()))))
        oracle(empty.state == CampaignState.CLOSED && empty.closedAt == FIXED_NOW && run.items(empty).isEmpty()) {
            "start ohne Position: $empty"
        }
        val deadline = FIXED_NOW.plus(days(10))
        val late = run.create(run.preparedDefinition(roleIds = listOf(role), deadline = deadline))
        run.fixture.setNow(deadline)
        run.refused("start ab deadline", late) { run.start(late) }
        run.fixture.setNow(deadline.minusSeconds(1))
        oracle(run.start(late).state == CampaignState.RUNNING) { "start eine Sekunde vor deadline" }
        run.fixture.setNow(FIXED_NOW)
    }

    /** `identityIds`: die nicht beendeten Zuweisungen der Identität; `offerIds`: die Zugriffe der Beziehungsart. */
    private fun startsForIdentitiesAndOffers(run: CampaignRun) {
        val first = run.role()
        val second = run.role()
        val (identity, a1) = run.holder(first)
        val a2 = run.fixture.assignment(identity, second)
        run.fixture.endAssignment(run.fixture.assignment(identity, run.role()))
        val byIdentity = run.start(run.create(run.preparedDefinition(identityIds = listOf(identity))))
        val items = run.items(byIdentity)
        oracle(items.map { it.assignmentId }.toSet() == setOf(a1, a2) && items.all { it.identityId == identity }) {
            "Positionen der Kampagne mit identityIds: $items"
        }
        oracle(items.associate { it.assignmentId to it.roleId } == mapOf(a1 to first, a2 to second)) {
            "roleId der Positionen: $items"
        }
        val offer = run.offer("rel.offer")
        run.fixture.declareRelation(AccessRelation("rel.other", "target-type"))
        val grantee = run.person().identityId
        val target = uuid(0x500)
        val g1 = run.fixture.grant(grantee, "rel.offer", target)
        val g2 = run.fixture.grant(grantee, "rel.offer", uuid(0x501))
        run.fixture.grant(grantee, "rel.other", uuid(0x502))
        run.fixture.endGrant(run.fixture.grant(grantee, "rel.offer", uuid(0x503)))
        val byOffer = run.start(run.create(run.preparedDefinition(offerIds = listOf(offer))))
        val grants = run.items(byOffer)
        oracle(grants.map { it.assignmentId }.toSet() == setOf(g1, g2)) { "Positionen mit offerIds: $grants" }
        oracle(grants.all { it.offerId == offer && it.roleId == null && it.identityId == grantee }) {
            "offerId, roleId und identityId der Positionen: $grants"
        }
        oracle(grants.first { it.assignmentId == g1 }.targetId == target) { "targetId der Position: $grants" }
    }
}
