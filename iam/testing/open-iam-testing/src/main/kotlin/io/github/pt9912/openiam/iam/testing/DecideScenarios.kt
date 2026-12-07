package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AccessRejection
import io.github.pt9912.openiam.iam.api.AccessRequestKind
import io.github.pt9912.openiam.iam.api.AccessRequestState
import io.github.pt9912.openiam.iam.api.AccessRequestView
import io.github.pt9912.openiam.iam.api.ApprovalCapacity
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.util.UUID

/** Die Szenarien von `AccessRequestPort.decide` (SPEC-310 Nr. 4). */
internal object DecideScenarios {
    private val denied = ErrorCode.ACCESS_DENIED
    private val fourEyes = ErrorCode.FOUR_EYES_VIOLATION

    /** SPEC-310 Nr. 4 a), d), f): Stufen nacheinander, Zählen je Stufe, `REJECT` in jeder Stufe, Eigenschaft je Art. */
    fun decidesInStages(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        val second = run.person()
        val role = run.role(listOf(owners(1), named(2, run.reader.actor, second.actor)))
        val view = run.submit(role)
        val approverPerson = run.submit(run.role(), who = run.approver).requester.personId
        refusesTheWrongStage(run, view)
        val first = approvesTheFirstStage(run, view, approverPerson)
        run.fixture.setNow(first.dueAt.minusSeconds(2))
        val middle = approvesTheSecondStage(run, first)
        val done = run.approve(middle, second)
        oracle(done.state == AccessRequestState.APPROVED && done.version > middle.version) {
            "approve der letzten Zustimmung: $done"
        }
        oracle(done.approvals.map { it.sequence } == listOf(1, 2, 3) && done.approvals.map { it.stage } ==
            listOf(1, 2, 2)) { "Stufe und sequence der Zustimmungen: ${done.approvals}" }
        oracle(done.rejection == null && done.failureReason == null && done.executedAt == null &&
            done.assignmentId == null && run.peek(done) == done) { "APPROVED: $done" }
        oracle(done.approvals.all { it.represented == null && it.deputyshipId == null && it.appointedBy == null }) {
            "Zustimmung ohne Vertretung nennt Vertretung: ${done.approvals}"
        }
        run.refused("zweiter submit während APPROVED", done) { run.submit(role) }
        run.fixture.setNow(FIXED_NOW)
        decidesWithOwnersAndManagers(run)
        rejectsInEveryStage(run, approverPerson)
        rechecksTheAssignment(run)
    }

    /** Wer allein für eine spätere Stufe bestimmt ist oder keine Stellung hat, wird abgewiesen, auch mit `REJECT`. */
    private fun refusesTheWrongStage(run: RequestRun, view: AccessRequestView) {
        val outsider = run.person()
        run.refusedWith(denied, "approve durch einen benannten Genehmigenden der zweiten Stufe", view) {
            run.approve(view, run.reader)
        }
        run.refusedWith(denied, "reject durch einen benannten Genehmigenden der zweiten Stufe", view) {
            run.reject(view, run.reader)
        }
        run.refusedWith(denied, "approve durch eine Person ohne Stellung mit access.request.approve", view) {
            run.approve(view, outsider)
        }
        run.refusedWith(denied, "reject durch eine Person ohne Stellung mit access.request.approve", view) {
            run.reject(view, outsider)
        }
    }

    private fun approvesTheFirstStage(run: RequestRun, view: AccessRequestView, person: UUID?): AccessRequestView {
        val first = run.approve(view)
        oracle(first.requestId == view.requestId && first.state == AccessRequestState.REQUESTED) {
            "approve der ersten Stufe: $first"
        }
        oracle(first.version > view.version && run.peek(first) == first) { "version nach approve: $first" }
        val approval = first.approvals.singleOrNull()
        oracle(approval != null && approval.stage == 1 && approval.sequence == 1 &&
            approval.capacities == listOf(ApprovalCapacity.OWNER) && approval.decidedAt == FIXED_NOW) {
            "Zustimmung der ersten Stufe: ${first.approvals}"
        }
        oracle(approval != null && approval.issuer == ISSUER && approval.principalId == run.approver.name &&
            approval.identityId == run.approver.identityId && approval.personId == person) {
            "Zustimmender: $approval"
        }
        oracle(approval != null && approval.represented == null && approval.deputyshipId == null &&
            approval.appointedBy == null) { "Zustimmung ohne Vertretung nennt Vertretung: $approval" }
        run.refusedWith(denied, "approve durch einen Verantwortlichen nach erfüllter erster Stufe", first) {
            run.approve(first, run.third)
        }
        return first
    }

    private fun approvesTheSecondStage(run: RequestRun, first: AccessRequestView): AccessRequestView {
        val middle = run.approve(first, run.reader)
        oracle(middle.state == AccessRequestState.REQUESTED && middle.approvals.size == 2 &&
            middle.version > first.version) { "approve der ersten von zwei Zustimmungen der Stufe 2: $middle" }
        oracle(middle.approvals[0] == first.approvals[0]) { "approve ändert die frühere Zustimmung: $middle" }
        val named = middle.approvals[1]
        oracle(named.stage == 2 && named.sequence == 2 && named.capacities == listOf(ApprovalCapacity.NAMED) &&
            named.decidedAt == first.dueAt.minusSeconds(2)) { "Zustimmung der zweiten Stufe: $named" }
        run.refusedWith(fourEyes, "zweites approve desselben benannten Genehmigenden", middle) {
            run.approve(middle, run.reader)
        }
        return middle
    }

    /** `OWNERS` mit zwei Zustimmungen, `MANAGER`: die wirksame Vorgesetzte zum Zeitpunkt der Entscheidung. */
    private fun decidesWithOwnersAndManagers(run: RequestRun) {
        val twice = run.submit(run.role(listOf(owners(2))))
        val one = run.approve(twice)
        oracle(one.state == AccessRequestState.REQUESTED) { "approve der ersten von zwei Zustimmungen: $one" }
        val both = run.approve(one, run.third)
        oracle(both.state == AccessRequestState.APPROVED && both.approvals.map { it.stage } == listOf(1, 1)) {
            "approve der zweiten von zwei Zustimmungen: $both"
        }
        val staff = run.person()
        val current = run.person()
        val former = run.person()
        run.fixture.manager(staff.identityId, former.identityId)
        run.fixture.manager(staff.identityId, current.identityId)
        val byManager = run.submit(run.role(listOf(manager())), who = staff)
        run.refusedWith(denied, "approve durch eine frühere Vorgesetzte", byManager) { run.approve(byManager, former) }
        run.refusedWith(denied, "approve durch einen Verantwortlichen bei Stufe MANAGER", byManager) {
            run.approve(byManager)
        }
        val boss = run.person()
        run.fixture.manager(run.person().identityId, boss.identityId)
        run.refusedWith(denied, "approve durch die Vorgesetzte einer anderen Identität", byManager) {
            run.approve(byManager, boss)
        }
        run.fixture.identity(IdentitySeed(current.identityId, current.person, assignable = false))
        run.refusedWith(denied, "approve durch eine Vorgesetzte, deren Identität nicht ACTIVE ist", byManager) {
            run.approve(byManager, current)
        }
        run.fixture.identity(IdentitySeed(current.identityId, current.person))
        val approved = run.approve(byManager, current)
        oracle(approved.state == AccessRequestState.APPROVED &&
            approved.approvals.single().capacities == listOf(ApprovalCapacity.MANAGER)) {
            "approve der Vorgesetzten: $approved"
        }
    }

    /** `REJECT` beendet die Anfrage in der offenen Stufe, gleich in welcher. */
    private fun rejectsInEveryStage(run: RequestRun, approverPerson: UUID?) {
        val stages = listOf(owners(1), named(1, run.reader.actor))
        val inFirst = run.submit(run.role(stages))
        val rejected = run.reject(inFirst, reason = "Grund der ersten Stufe")
        oracle(rejected.state == AccessRequestState.REJECTED && rejected.version > inFirst.version &&
            run.peek(rejected) == rejected) { "reject der ersten Stufe: $rejected" }
        oracle(rejected.approvals.isEmpty() && rejected.failureReason == null) { "reject ändert die Zustimmungen" }
        checksTheRejection(run, rejected.rejection, approverPerson)
        val inSecond = run.approve(run.submit(run.role(stages)))
        val last = run.reject(inSecond, run.reader, "Grund der zweiten Stufe")
        oracle(last.state == AccessRequestState.REJECTED && last.rejection?.stage == 2 &&
            last.rejection?.reason == "Grund der zweiten Stufe" && last.rejection?.principalId == run.reader.name) {
            "reject der zweiten Stufe: ${last.rejection}"
        }
    }

    private fun checksTheRejection(run: RequestRun, by: AccessRejection?, approverPerson: UUID?) {
        oracle(by != null && by.stage == 1 && by.reason == "Grund der ersten Stufe" && by.decidedAt == FIXED_NOW) {
            "Ablehnung der ersten Stufe: $by"
        }
        oracle(by != null && by.issuer == ISSUER && by.principalId == run.approver.name &&
            by.identityId == run.approver.identityId && by.personId == approverPerson) { "Ablehnender: $by" }
        oracle(by != null && by.represented == null && by.deputyshipId == null && by.appointedBy == null) {
            "Ablehnung ohne Vertretung nennt Vertretung: $by"
        }
    }

    /** SPEC-310 Nr. 4: Berechtigung, Existenz, Version, Zustand und `dueAt`, Bedingung (SPEC-348 Nr. 2), `REJECT`. */
    fun checksTheOrder(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        val role = run.role(owners = listOf(run.approver.actor, run.third.actor, run.cast.stranger.actor))
        val view = run.submit(role)
        checksPermissionAndExistence(run, view)
        checksVersionAndState(run, run.submit(run.role()))
        checksTheDueDate(run)
        checksTheCondition(run)
        checksTheReason(run)
    }

    private fun checksPermissionAndExistence(run: RequestRun, view: AccessRequestView) {
        val without = run.approver.context()
        run.refusedWith(denied, "approve durch einen Verantwortlichen ohne access.request.approve", view) {
            run.decide(view, ctx = without)
        }
        run.refusedWith(denied, "approve mit anderen Erlaubnissen als access.request.approve", view) {
            run.decide(view, ctx = run.approver.context(REQ_READ, REQ_SELF, REQ_OTHER))
        }
        run.refusedWith(denied, "reject ohne access.request.approve", view) {
            run.decide(view, decision = ApprovalDecision.REJECT, reason = "Grund", ctx = without)
        }
        val unknown = uuid(0x777)
        val granted = run.approver.context(REQ_APPROVE)
        expectCode(denied, "approve einer unbekannten Kennung ohne access.request.approve") {
            run.port.decide(without, unknown, ApprovalDecision.APPROVE, null, null, 1L, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "approve einer unbekannten Kennung") {
            run.port.decide(granted, unknown, ApprovalDecision.APPROVE, null, null, 1L, run.cmd())
        }
        val inB = run.approver.context(REQ_APPROVE, tenant = TENANT_B, identified = false)
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "approve einer unbekannten Kennung im Mandanten B") {
            run.port.decide(inB, unknown, ApprovalDecision.APPROVE, null, null, 1L, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "approve im Mandanten B") { run.decide(view, ctx = inB) }
        expectCode(denied, "approve im Mandanten B ohne access.request.approve") {
            run.decide(view, ctx = run.approver.context(tenant = TENANT_B, identified = false))
        }
        oracle(run.peek(view) == view) { "die Abweisungen ändern die Anfrage" }
    }

    /** Version vor Zustand: eine beendete Anfrage mit falscher `version` ist ein Versionskonflikt. */
    private fun checksVersionAndState(run: RequestRun, view: AccessRequestView) {
        val conflict = ErrorCode.OBJECT_VERSION_CONFLICT
        run.refusedWith(conflict, "approve mit zu hoher version", view) {
            run.decide(view, version = view.version + 1)
        }
        run.refusedWith(conflict, "approve mit zu niedriger version", view) {
            run.decide(view, version = view.version - 1)
        }
        run.refusedWith(conflict, "reject mit falscher version", view) {
            run.decide(view, decision = ApprovalDecision.REJECT, reason = "Grund", version = view.version + 1)
        }
        val ended = run.withdraw(view)
        run.refusedWith(conflict, "approve einer zurückgezogenen Anfrage mit falscher version", ended) {
            run.decide(ended, version = ended.version + 1)
        }
        val failure = run.refused("approve einer zurückgezogenen Anfrage", ended) { run.approve(ended) }
        oracle(failure.code != conflict && failure.code != denied) {
            "approve einer zurückgezogenen Anfrage: $failure"
        }
        run.refused("reject einer zurückgezogenen Anfrage", ended) { run.reject(ended) }
        val nobody = run.cast.stranger
        val orphan = run.submit(run.role(owners = listOf(run.approver.actor, nobody.actor)))
        val gone = run.withdraw(orphan)
        val stale = run.refused("approve ohne zugeordnete Identität an einer zurückgezogenen Anfrage", gone) {
            run.decide(gone, nobody, ctx = nobody.context(REQ_APPROVE, identified = false))
        }
        oracle(stale.code != ErrorCode.IDENTITY_CONTEXT_MISSING && stale.code != denied) {
            "approve ohne Identität an einer zurückgezogenen Anfrage endet mit ${stale.code}, erwartet der Zustand"
        }
        val rejected = run.reject(run.submit(run.role()))
        run.refused("approve einer abgelehnten Anfrage", rejected) { run.approve(rejected) }
        val approved = run.approve(run.submit(run.role()))
        oracle(approved.state == AccessRequestState.APPROVED) { "approve: $approved" }
        run.refused("approve einer genehmigten Anfrage", approved) { run.approve(approved, run.third) }
        run.refused("reject einer genehmigten Anfrage", approved) { run.reject(approved, run.third) }
    }

    /** SPEC-310 Nr. 4: `now` < `dueAt` ohne den Lauf der Zeitsteuerung, auf der Grenze und eine Sekunde daneben. */
    private fun checksTheDueDate(run: RequestRun) {
        val before = run.submit(run.role())
        run.fixture.setNow(before.dueAt.minusSeconds(1))
        val late = run.approve(before)
        oracle(late.state == AccessRequestState.APPROVED) { "approve eine Sekunde vor dueAt: $late" }
        for ((label, at) in listOf("auf dueAt" to 0L, "eine Sekunde nach dueAt" to 1L)) {
            run.fixture.setNow(FIXED_NOW)
            val view = run.submit(run.role())
            run.fixture.setNow(view.dueAt.plusSeconds(at))
            run.refused("approve $label", view) { run.approve(view) }
            run.refused("reject $label", view) { run.reject(view) }
        }
        run.fixture.setNow(FIXED_NOW)
        val view = run.submit(run.role())
        run.fixture.setNow(view.dueAt.minusSeconds(2))
        oracle(run.approve(view).state == AccessRequestState.APPROVED) { "approve zwei Sekunden vor dueAt" }
        run.fixture.setNow(FIXED_NOW)
    }

    /** Die Zustimmung zu `REVOKE` prüft, ob die Rolle noch zugewiesen ist (SPEC-310 Nr. 4 e) und Nr. 3 b)). */
    private fun rechecksTheAssignment(run: RequestRun) {
        val role = run.role(listOf(owners(2)))
        val beneficiary = run.person().identityId
        val expiry = FIXED_NOW.plusSeconds(60)
        val assignment = run.fixture.assignmentWith(beneficiary, role, validTo = expiry)
        val request = run.submit(role, identity = beneficiary, kind = AccessRequestKind.REVOKE)
        val first = run.approve(request)
        run.fixture.endAssignment(assignment)
        val key = run.cmd()
        run.refused("zweite Zustimmung, nachdem die Zuweisung geendet hat", first) {
            run.decide(first, run.third, commandId = key)
        }
        val expiring = run.fixture.assignmentWith(beneficiary, role, validTo = expiry)
        run.fixture.setNow(expiry)
        val version = run.fixture.assignmentVersion(expiring)
        run.refused("zweite Zustimmung an validTo ohne Zeitsteuerung", first) {
            run.decide(first, run.third, commandId = key)
        }
        oracle(run.fixture.assignmentVersion(expiring) == version) { "die Abweisung ändert die Zuweisung" }
        run.fixture.endAssignment(expiring)
        run.fixture.assignment(beneficiary, role)
        val approved = run.decide(first, run.third, commandId = key)
        oracle(approved.state == AccessRequestState.APPROVED && approved.approvals.size == 2) {
            "Zustimmung nach Wiederherstellung der Zuweisung: $approved"
        }
    }

    /** SPEC-348 Nr. 2: ohne Identität `IDENTITY_CONTEXT_MISSING`, sonst `ACCESS_DENIED`; vor der Vier-Augen-Regel. */
    private fun checksTheCondition(run: RequestRun) {
        val nobody = run.cast.stranger
        val left = run.person()
        val never = run.person()
        val service = run.person(IdentityKind.SERVICE)
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        run.fixture.identity(IdentitySeed(never.identityId, never.person, everActive = false))
        val owners = listOf(nobody, left, never, service).map { it.actor }
        val view = run.submit(run.role(owners = listOf(run.approver.actor) + owners))
        val missing = ErrorCode.IDENTITY_CONTEXT_MISSING
        run.refusedWith(missing, "approve ohne zugeordnete Identität", view) {
            run.decide(view, nobody, ctx = nobody.context(REQ_APPROVE, identified = false))
        }
        run.refusedWith(missing, "reject ohne zugeordnete Identität", view) {
            val ctx = nobody.context(REQ_APPROVE, identified = false)
            run.decide(view, nobody, ApprovalDecision.REJECT, "Grund", ctx = ctx)
        }
        run.refusedWith(denied, "approve ohne Identität und ohne access.request.approve", view) {
            run.decide(view, nobody, ctx = nobody.context(identified = false))
        }
        run.refusedWith(denied, "approve durch eine Identität in DISABLED mit LEFT", view) { run.approve(view, left) }
        run.refusedWith(denied, "approve durch eine Identität, die nie ACTIVE war", view) { run.approve(view, never) }
        run.refusedWith(denied, "approve durch eine Identität der Art SERVICE", view) { run.approve(view, service) }
        run.refusedWith(denied, "reject durch eine Identität der Art SERVICE", view) { run.reject(view, service) }
        val own = run.submit(run.role(owners = listOf(nobody.actor, run.third.actor)), who = nobody,
            identity = run.requester.identityId, ctx = nobody.context(REQ_OTHER, identified = false))
        run.refusedWith(missing, "approve durch den Antragsteller ohne zugeordnete Identität", own) {
            run.decide(own, nobody, ctx = nobody.context(REQ_APPROVE, identified = false))
        }
        run.refusedWith(denied, "approve in Vertretung ohne festgelegte Vertretung", view) {
            run.decide(view, run.approver, represented = run.third.identityId)
        }
    }

    /** SPEC-310 Nr. 4 d): `REJECT` verlangt `reason` mit 1 bis 2000 Zeichen. */
    private fun checksTheReason(run: RequestRun) {
        val view = run.submit(run.role())
        for (reason in listOf(null, "", "x".repeat(2001))) {
            run.refused("reject mit Grund der Länge ${reason?.length}", view) { run.reject(view, reason = reason) }
        }
        for (reason in listOf("x", "x".repeat(2000))) {
            val fresh = run.submit(run.role())
            val rejected = run.reject(fresh, reason = reason)
            oracle(rejected.state == AccessRequestState.REJECTED && rejected.rejection?.reason == reason) {
                "reject mit Grund der Länge ${reason.length}: $rejected"
            }
        }
    }
}
