package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AccessRequestState
import io.github.pt9912.openiam.iam.api.AccessRequestView

/** Die Szenarien von `AccessRequestPort.withdraw` (SPEC-310 Nr. 5). */
internal object WithdrawScenarios {
    private val denied = ErrorCode.ACCESS_DENIED

    /** Nur der Antragsteller, nur in `REQUESTED`, mit der erwarteten `version`; Mandant B wie nicht vorhanden. */
    fun withdraws(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        val view = run.submit(run.role(listOf(owners(1), named(1, run.reader.actor))))
        refusesOthers(run, view)
        val conflict = ErrorCode.OBJECT_VERSION_CONFLICT
        run.refusedWith(conflict, "withdraw mit zu hoher version", view) {
            run.withdraw(view, version = view.version + 1)
        }
        run.refusedWith(conflict, "withdraw mit zu niedriger version", view) {
            run.withdraw(view, version = view.version - 1)
        }
        val one = run.approve(view)
        oracle(one.state == AccessRequestState.REQUESTED && one.approvals.size == 1) { "approve der Stufe 1: $one" }
        val gone = run.withdraw(one)
        oracle(gone.requestId == one.requestId && gone.state == AccessRequestState.WITHDRAWN &&
            gone.version > one.version) { "withdraw: $gone" }
        oracle(gone.approvals == one.approvals && gone.rejection == null && gone.failureReason == null &&
            gone.assignmentId == null) { "withdraw ändert Zustimmungen, Ablehnung oder Ausführung: $gone" }
        oracle(run.peek(gone) == gone) { "get nach withdraw: ${run.peek(gone)}" }
        run.refused("withdraw einer zurückgezogenen Anfrage", gone) { run.withdraw(gone) }
        val approved = run.approve(run.submit(run.role()))
        run.refused("withdraw einer genehmigten Anfrage", approved) { run.withdraw(approved) }
        val rejected = run.reject(run.submit(run.role()))
        run.refused("withdraw einer abgelehnten Anfrage", rejected) { run.withdraw(rejected) }
        refusesUnknownAndForeign(run, run.submit(run.role()))
    }

    /** `(issuer, principalId)` des Antragstellers: nicht die Person, nicht der Begünstigte, nicht der `principalId`. */
    private fun refusesOthers(run: RequestRun, view: AccessRequestView) {
        val elsewhere = run.cast.elsewhere
        run.fixture.identity(IdentitySeed(elsewhere.identityId, elsewhere.person))
        run.fixture.link(elsewhere.actor, elsewhere.identityId)
        run.refusedWith(denied, "withdraw durch einen Verantwortlichen", view) { run.withdraw(view, run.approver) }
        run.refusedWith(denied, "withdraw durch einen Leser mit access.request.read", view) {
            run.withdraw(view, ctx = run.reader.context(REQ_READ, REQ_APPROVE))
        }
        run.refusedWith(denied, "withdraw durch einen zweiten Principal der Person des Antragstellers", view) {
            run.withdraw(view, run.cast.sameAsProposer)
        }
        run.refusedWith(denied, "withdraw durch denselben principalId eines anderen issuer", view) {
            run.withdraw(view, elsewhere)
        }
        val forBeneficiary = run.submit(run.role(), who = run.approver, identity = run.requester.identityId)
        run.refusedWith(denied, "withdraw durch den Begünstigten", forBeneficiary) {
            run.withdraw(forBeneficiary, run.requester)
        }
        val own = run.withdraw(forBeneficiary, run.approver)
        oracle(own.state == AccessRequestState.WITHDRAWN) { "withdraw durch den Antragsteller für einen anderen: $own" }
    }

    /** SPEC-300 Nr. 6: ein Datensatz eines anderen Mandanten verhält sich wie nicht vorhanden. */
    private fun refusesUnknownAndForeign(run: RequestRun, view: AccessRequestView) {
        val inB = run.requester.context(tenant = TENANT_B, identified = false)
        val unknown = expectRejected("withdraw einer unbekannten Kennung im Mandanten B") {
            run.port.withdraw(inB, uuid(0x777), view.version, run.cmd())
        }
        val foreign = expectRejected("withdraw im Mandanten B") { run.withdraw(view, ctx = inB) }
        oracle(foreign.code == unknown.code) {
            "withdraw im Mandanten B endet mit ${foreign.code}, einer unbekannten Kennung mit ${unknown.code}"
        }
        oracle(run.peek(view) == view) { "withdraw im Mandanten B ändert die Anfrage" }
        oracle(run.withdraw(view).state == AccessRequestState.WITHDRAWN) { "withdraw nach den Abweisungen" }
    }
}
