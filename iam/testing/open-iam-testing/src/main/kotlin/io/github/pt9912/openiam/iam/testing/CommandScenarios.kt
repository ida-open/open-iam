package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.AccessRequestView
import io.github.pt9912.openiam.iam.api.AccessRequestState
import io.github.pt9912.openiam.iam.api.ApprovalDecision

/** Die Szenarien der `commandId` von `submit`, `decide` und `withdraw` (SPEC-443 Nr. 1 bis 4). */
internal object CommandScenarios {
    private val conflict = ErrorCode.COMMAND_ID_CONFLICT

    /** Form, Wiederholung, anderer Inhalt, je Principal, je Operation, Berechtigung der Wiederholung. */
    fun repeatsByCommandId(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        repeatsSubmit(run)
        repeatsDecide(run)
        repeatsWithdraw(run)
        checksTheForm(run)
    }

    private fun repeatsSubmit(run: RequestRun) {
        val role = run.role()
        val first = run.submit(role, justification = "Aa", commandId = "dup")
        oracle(run.submit(role, justification = "Aa", commandId = "dup") == first) { "Wiederholung von submit" }
        oracle(run.all().size == 1) { "Wiederholung von submit legt eine zweite Anfrage an" }
        expectCode(conflict, "submit mit einem anderen Text trotz gleichem JVM-Hash") {
            run.submit(role, justification = "BB", commandId = "dup")
        }
        val without = run.requester.context()
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von submit ohne Berechtigung") {
            run.submit(role, justification = "Aa", commandId = "dup", ctx = without)
        }
        expectCode(conflict, "submit mit anderem Inhalt ohne Berechtigung") {
            run.submit(role, justification = "andere", commandId = "dup", ctx = without)
        }
        val independent = run.submit(role, who = run.approver, commandId = "dup")
        oracle(independent.requestId != first.requestId) { "dieselbe commandId eines anderen Principals: $independent" }
        val gone = run.withdraw(first, commandId = "dup")
        oracle(gone.state == AccessRequestState.WITHDRAWN) { "dieselbe commandId einer anderen Operation: $gone" }
    }

    private fun repeatsDecide(run: RequestRun) {
        val view = run.submit(run.role())
        run.fixture.setNow(view.dueAt.minusSeconds(2))
        val done = run.decide(view, commandId = "stop")
        oracle(done.state == AccessRequestState.APPROVED) { "decide: $done" }
        oracle(run.decide(view, commandId = "stop") == done) { "Wiederholung von decide" }
        expectCode(conflict, "decide mit anderer Entscheidung") {
            run.decide(view, decision = ApprovalDecision.REJECT, reason = "Grund", commandId = "stop")
        }
        expectCode(conflict, "decide mit anderer version") {
            run.decide(view, version = view.version + 7, commandId = "stop")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von decide ohne access.request.approve") {
            run.decide(view, commandId = "stop", ctx = run.approver.context())
        }
        expectCode(conflict, "decide mit anderem Inhalt ohne access.request.approve") {
            run.decide(view, version = view.version + 7, commandId = "stop", ctx = run.approver.context())
        }
        checksTheReplayIdentity(run, view, done)
        run.fixture.setNow(view.dueAt.plusSeconds(1))
        oracle(run.decide(view, commandId = "stop") == done) { "Wiederholung von decide nach dueAt: neue Prüfung" }
        oracle(run.peek(done) == done) { "Wiederholung von decide ändert die Anfrage" }
        run.fixture.setNow(FIXED_NOW)
    }

    private fun repeatsWithdraw(run: RequestRun) {
        val view = run.submit(run.role())
        val gone = run.withdraw(view, commandId = "back")
        oracle(run.withdraw(view, commandId = "back") == gone) { "Wiederholung von withdraw" }
        expectCode(conflict, "withdraw mit anderer version") {
            run.withdraw(view, version = view.version + 7, commandId = "back")
        }
        expectRejected("withdraw desselben commandId durch einen anderen Principal") {
            run.withdraw(view, run.approver, commandId = "back")
        }
    }

    private fun checksTheReplayIdentity(run: RequestRun, view: AccessRequestView, done: AccessRequestView) {
        val approver = run.approver
        run.fixture.identity(IdentitySeed(approver.identityId, approver.person, assignable = false))
        run.refusedWith(ErrorCode.ACCESS_DENIED, "Wiederholung von decide mit inaktiver Identität", done) {
            run.decide(view, commandId = "stop")
        }
        run.refusedWith(ErrorCode.ACCESS_DENIED, "Anderer Inhalt mit inaktiver Identität", done) {
            run.decide(view, commandId = "stop", version = view.version + 7)
        }
        run.fixture.identity(IdentitySeed(approver.identityId, approver.person))
        val service = run.person(IdentityKind.SERVICE)
        run.fixture.link(approver.actor, service.identityId)
        run.refusedWith(ErrorCode.IDENTITY_CONTEXT_MISMATCH, "Die alte Identitätsangabe vor Inhaltsvergleich", done) {
            run.decide(view, commandId = "stop", version = view.version + 7)
        }
        val context = approver.context(REQ_APPROVE).copy(identityId = service.identityId.toString())
        run.refusedWith(conflict, "Anderer Inhalt mit aktiver Dienstidentität", done) {
            run.decide(view, commandId = "stop", version = view.version + 7, ctx = context)
        }
        run.refusedWith(ErrorCode.ACCESS_DENIED, "Wiederholung der entscheidenden Handlung", done) {
            run.decide(view, commandId = "stop", ctx = context)
        }
        run.fixture.link(approver.actor, approver.identityId)
    }

    private fun checksTheForm(run: RequestRun) {
        val role = run.role()
        val view = run.submit(run.role())
        for (bad in listOf("", "a b", "x".repeat(129))) {
            val form = ErrorCode.SCHEMA_VALIDATION_FAILED
            expectCode(form, "submit mit commandId der Länge ${bad.length}") { run.submit(role, commandId = bad) }
            expectCode(form, "decide mit commandId der Länge ${bad.length}") { run.decide(view, commandId = bad) }
            expectCode(form, "withdraw mit commandId der Länge ${bad.length}") { run.withdraw(view, commandId = bad) }
        }
        oracle(run.peek(view) == view) { "die Abweisungen ändern die Anfrage" }
        oracle(run.all().none { it.roleId == role }) { "submit mit unzulässiger commandId legt eine Anfrage an" }
        for (good in listOf("x".repeat(128), "A-z_0.9:")) {
            oracle(run.submit(run.role(), commandId = good).state == AccessRequestState.REQUESTED) {
                "submit mit commandId der Länge ${good.length}"
            }
        }
    }
}
