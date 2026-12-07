package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.CampaignItem
import io.github.pt9912.openiam.iam.api.CampaignReportItem
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.api.CampaignView
import io.github.pt9912.openiam.iam.api.RecertificationDecision
import io.github.pt9912.openiam.iam.api.RecertificationItemStatus
import java.util.UUID

/** Die Szenarien von `RecertificationPort.decide` (SPEC-312 Nr. 3). */
internal object DecideCampaignScenarios {
    private val denied = ErrorCode.ACCESS_DENIED

    /** `CONFIRM` und `REVOKE`: wer entscheidet, die Position danach, die Wirkung auf die Zuweisung und den Zugriff. */
    fun decides(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        val twin = run.holder(role, person = "person-pair")
        val pair = run.holder(role, person = "person-pair")
        val single = run.holder(role)
        val view = run.started(listOf(role), listOf(run.reviewer.actor, run.second.actor))
        val items = run.items(view)
        val first = items.first { it.assignmentId == twin.second }
        refusesWhoMayNotDecide(run, view, first)
        val confirmed = confirms(run, view, first, twin, role)
        val sameSubject = run.decide(view, items.first { it.assignmentId == pair.second })
        oracle(sameSubject.subjectPersonId == confirmed.subjectPersonId) {
            "zwei Identitäten derselben Person tragen verschiedene subjectPersonId"
        }
        val revokedBefore = run.fixture.assignmentVersion(single.second)
        val singleItem = items.first { it.assignmentId == single.second }
        val revoked = run.decide(view, singleItem, RecertificationDecision.REVOKE, run.second)
        oracle(revoked.status == RecertificationItemStatus.REVOKED &&
            revoked.decidedBy?.principalId == run.second.name) { "decide REVOKE: $revoked" }
        oracle(revoked.subjectPersonId != confirmed.subjectPersonId) { "subjectPersonId verschiedener Personen gleich" }
        oracle(run.fixture.assignmentVersion(single.second) != revokedBefore) { "REVOKE ändert die Zuweisung nicht" }
        val closed = run.peek(view)
        oracle(closed.state == CampaignState.CLOSED && closed.closedAt == FIXED_NOW && closed.version > view.version) {
            "Kampagne nach der letzten Entscheidung: $closed"
        }
        val remaining = run.items(run.started(listOf(role))).map { it.assignmentId }.toSet()
        oracle(remaining == setOf(twin.second, pair.second)) {
            "Rollenzuweisungen im Umfang nach REVOKE: $remaining"
        }
        revokesAnAccess(run)
    }

    private fun refusesWhoMayNotDecide(run: CampaignRun, view: CampaignView, first: CampaignReportItem) {
        run.refusedWith(denied, "decide durch einen Leser ohne Benennung als Prüfender", view) {
            run.decide(view, first, who = run.reader)
        }
        run.refusedWith(denied, "decide durch einen Prüfenden ohne recertification.decide", view) {
            run.decide(view, first, ctx = run.reviewer.context(CAMPAIGN_READ, CAMPAIGN_MANAGE, CAMPAIGN_APPROVE))
        }
        run.refusedWith(denied, "decide in Vertretung ohne festgelegte Vertretung", view) {
            run.decide(view, first, represented = run.second.identityId)
        }
    }

    private fun confirms(
        run: CampaignRun,
        view: CampaignView,
        first: CampaignReportItem,
        holder: Pair<UUID, UUID>,
        role: UUID,
    ): CampaignItem {
        val before = run.fixture.assignmentVersion(holder.second)
        val confirmed = run.decide(view, first)
        oracle(confirmed.campaignId == view.campaignId && confirmed.assignmentId == holder.second &&
            confirmed.identityId == holder.first && confirmed.roleId == role) { "decide CONFIRM: $confirmed" }
        oracle(confirmed.status == RecertificationItemStatus.CONFIRMED && confirmed.version > first.version) {
            "Status und version nach CONFIRM: $confirmed"
        }
        val by = confirmed.decidedBy
        oracle(by != null && by.principalId == run.reviewer.name && by.identityId == run.reviewer.identityId &&
            by.personId != null && confirmed.decidedAt == FIXED_NOW) { "decidedBy und decidedAt: $confirmed" }
        oracle(confirmed.represented == null && confirmed.deputyshipId == null && confirmed.appointedBy == null &&
            confirmed.overdueAt == null) { "decide ohne Vertretung nennt Vertretung: $confirmed" }
        oracle(run.fixture.assignmentVersion(holder.second) == before) { "CONFIRM ändert die Zuweisung" }
        val report = run.item(view, holder.second)
        oracle(report.status == RecertificationItemStatus.CONFIRMED && report.version == confirmed.version &&
            report.decidedBy == by && report.decidedAt == FIXED_NOW) { "Bericht nach CONFIRM: $report" }
        return confirmed
    }

    /** `REVOKE` beendet einen Zugriff, `CONFIRM` lässt ihn; die Kampagne bleibt bis zur letzten Position `RUNNING`. */
    private fun revokesAnAccess(run: CampaignRun) {
        val offer = run.offer("rel.offer")
        val grantee = run.person().identityId
        val kept = run.fixture.grant(grantee, "rel.offer", uuid(0x500))
        val ended = run.fixture.grant(grantee, "rel.offer", uuid(0x501))
        val view = run.start(run.create(run.definition(offerIds = listOf(offer))))
        val items = run.items(view)
        oracle(items.size == 2) { "Positionen der Kampagne mit offerIds: $items" }
        run.decide(view, items.first { it.assignmentId == kept })
        oracle(run.fixture.grantRecord(kept)?.state == AssignmentState.ACTIVE) { "CONFIRM beendet den Zugriff" }
        oracle(run.peek(view).state == CampaignState.RUNNING) { "Kampagne mit offener Position nicht RUNNING" }
        val revoked = run.decide(view, items.first { it.assignmentId == ended }, RecertificationDecision.REVOKE)
        oracle(revoked.status == RecertificationItemStatus.REVOKED && revoked.offerId == offer &&
            revoked.roleId == null) {
            "decide REVOKE eines Zugriffs: $revoked"
        }
        oracle(run.fixture.grantRecord(ended)?.state == AssignmentState.ENDED) { "REVOKE beendet den Zugriff nicht" }
        oracle(run.fixture.grantRecord(kept)?.state == AssignmentState.ACTIVE) {
            "REVOKE beendet einen anderen Zugriff"
        }
    }

    /** SPEC-312 Nr. 3 a): Berechtigung, Existenz, `version`, Zustand und Frist, Status, Bedingung, eigene Zuweisung. */
    fun checksTheOrder(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        repeat(4) { run.holder(role) }
        val view = run.started(listOf(role))
        val items = run.items(view)
        checksPermissionAndExistence(run, view, items[0])
        checksVersionAndStatus(run, view, items[0])
        checksTheDeadline(run, view, items)
        checksTheCondition(run)
        checksTheOwnAssignment(run)
        checksTheLapsedAssignment(run)
    }

    private fun checksPermissionAndExistence(run: CampaignRun, view: CampaignView, item: CampaignReportItem) {
        val without = run.reviewer.context()
        run.refusedWith(denied, "decide ohne recertification.decide", view) { run.decide(view, item, ctx = without) }
        val unknown = uuid(0x777)
        expectCode(denied, "decide einer unbekannten Kampagne ohne recertification.decide") {
            run.port.decide(without, unknown, item.assignmentId, RecertificationDecision.CONFIRM, null, 1L, run.cmd())
        }
        val granted = run.reviewer.context(CAMPAIGN_DECIDE)
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "decide einer unbekannten Kampagne") {
            run.port.decide(granted, unknown, item.assignmentId, RecertificationDecision.CONFIRM, null, 1L, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "decide einer unbekannten Position") {
            run.port.decide(granted, view.campaignId, unknown, RecertificationDecision.CONFIRM, null, 1L, run.cmd())
        }
        val inB = run.reviewer.context(CAMPAIGN_DECIDE, tenant = TENANT_B, identified = false)
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "decide einer unbekannten Kampagne im Mandanten B") {
            run.port.decide(inB, unknown, item.assignmentId, RecertificationDecision.CONFIRM, null, 1L, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "decide im Mandanten B") { run.decide(view, item, ctx = inB) }
        expectCode(denied, "decide im Mandanten B ohne recertification.decide") {
            run.decide(view, item, ctx = run.reviewer.context(tenant = TENANT_B, identified = false))
        }
    }

    /** Die `version` der Position geht dem Status voraus; eine entschiedene Position bleibt entschieden. */
    private fun checksVersionAndStatus(run: CampaignRun, view: CampaignView, item: CampaignReportItem) {
        val conflict = ErrorCode.OBJECT_VERSION_CONFLICT
        run.refusedWith(conflict, "decide mit zu hoher version", view) {
            run.decide(view, item, version = item.version + 1)
        }
        run.refusedWith(conflict, "decide mit zu niedriger version", view) {
            run.decide(view, item, version = item.version - 1)
        }
        val decided = run.decide(view, item)
        run.refused("zweites decide mit der version nach der Entscheidung", view) {
            run.decide(view, item, RecertificationDecision.REVOKE, version = decided.version)
        }
        run.refusedWith(conflict, "zweites decide mit der version vor der Entscheidung", view) {
            run.decide(view, item, RecertificationDecision.REVOKE)
        }
        oracle(run.item(view, item.assignmentId).status == RecertificationItemStatus.CONFIRMED) {
            "die erste Entscheidung gilt"
        }
    }

    /** SPEC-312 Nr. 3: vor `deadline` entscheidet eine Position `OPEN`, ab `deadline` nicht, auch ohne den Lauf. */
    private fun checksTheDeadline(run: CampaignRun, view: CampaignView, items: List<CampaignReportItem>) {
        run.fixture.setNow(view.deadline.minusSeconds(1))
        oracle(run.decide(view, items[1]).status == RecertificationItemStatus.CONFIRMED) {
            "decide eine Sekunde vor deadline"
        }
        for (at in listOf(view.deadline, view.deadline.plusSeconds(1))) {
            run.fixture.setNow(at)
            run.refused("decide zu $at", view) { run.decide(view, items[2]) }
            run.refusedWith(ErrorCode.OBJECT_VERSION_CONFLICT, "decide zu $at mit falscher version", view) {
                run.decide(view, items[2], version = items[2].version + 1)
            }
        }
        run.fixture.setNow(FIXED_NOW)
    }

    /** SPEC-348 Nr. 2: ohne Identität `IDENTITY_CONTEXT_MISSING`, sonst `ACCESS_DENIED`; nach dem Status. */
    private fun checksTheCondition(run: CampaignRun) {
        val left = run.person()
        run.allow(left)
        val role = run.role()
        repeat(3) { run.holder(role) }
        val leftAssignment = run.fixture.assignment(left.identityId, role)
        val view = run.started(listOf(role), listOf(run.reviewer.actor, left.actor))
        val items = run.items(view)
        val missing = ErrorCode.IDENTITY_CONTEXT_MISSING
        val unidentified = run.reviewer.context(CAMPAIGN_DECIDE, identified = false)
        run.refusedWith(missing, "decide ohne zugeordnete Identität", view) {
            run.decide(view, items[0], ctx = unidentified)
        }
        run.refusedWith(denied, "decide ohne Identität und ohne recertification.decide", view) {
            run.decide(view, items[0], ctx = run.reviewer.context(identified = false))
        }
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        run.refusedWith(denied, "decide durch eine Identität in DISABLED mit LEFT", view) {
            run.decide(view, items[0], who = left)
        }
        run.refusedWith(denied, "decide über die eigene Zuweisung durch eine Identität in DISABLED mit LEFT", view) {
            run.decide(view, run.item(view, leftAssignment), who = left)
        }
        val decided = run.decide(view, items[1])
        val stale = run.refused("decide einer entschiedenen Position ohne zugeordnete Identität", view) {
            run.decide(view, items[1], version = decided.version, ctx = unidentified)
        }
        oracle(stale.code != missing && stale.code != denied) {
            "decide ohne Identität an einer entschiedenen Position endet mit ${stale.code}"
        }
    }

    /** SPEC-312 Nr. 3: niemand entscheidet über eine Zuweisung der eigenen Person, auch einer zweiten Identität. */
    private fun checksTheOwnAssignment(run: CampaignRun) {
        val role = run.role()
        val own = run.fixture.assignment(run.reviewer.identityId, role)
        val twin = run.fixture.assignment(run.cast.sameAsApprover.identityId, role)
        val foreign = run.holder(role).second
        val view = run.started(listOf(role), listOf(run.reviewer.actor, run.second.actor))
        val fourEyes = ErrorCode.FOUR_EYES_VIOLATION
        run.refusedWith(fourEyes, "decide über die eigene Zuweisung", view) { run.decide(view, run.item(view, own)) }
        run.refusedWith(fourEyes, "decide über die Zuweisung einer zweiten Identität der eigenen Person", view) {
            run.decide(view, run.item(view, twin), RecertificationDecision.REVOKE)
        }
        val others = run.decide(view, run.item(view, own), who = run.second)
        oracle(others.status == RecertificationItemStatus.CONFIRMED) { "decide über die Zuweisung eines anderen" }
        oracle(run.decide(view, run.item(view, foreign)).status == RecertificationItemStatus.CONFIRMED) {
            "decide über die Zuweisung einer fremden Person"
        }
    }

    /** SPEC-312 Nr. 3 a): endet die Zuweisung, wird die Position `LAPSED`, die Entscheidung ist abgewiesen. */
    private fun checksTheLapsedAssignment(run: CampaignRun) {
        val role = run.role()
        val gone = run.holder(role)
        val kept = run.holder(role)
        val view = run.started(listOf(role))
        val item = run.item(view, gone.second)
        run.fixture.endAssignment(gone.second)
        expectRejected("decide über eine beendete Zuweisung") { run.decide(view, item) }
        val lapsed = run.item(view, gone.second)
        oracle(lapsed.status == RecertificationItemStatus.LAPSED && lapsed.version > item.version) {
            "Position einer beendeten Zuweisung: $lapsed"
        }
        oracle(run.item(view, kept.second).status == RecertificationItemStatus.OPEN) {
            "Position einer bestehenden Zuweisung"
        }
        run.refused("decide über eine Position, die LAPSED ist", view) { run.decide(view, lapsed) }
    }
}
