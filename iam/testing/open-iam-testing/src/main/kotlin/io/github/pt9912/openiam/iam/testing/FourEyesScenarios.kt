package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AccessRequestState

/** Die Szenarien der Vier-Augen-Regel von `AccessRequestPort.decide` (SPEC-310 Nr. 4 c), SPEC-348 Nr. 5 und 6). */
internal object FourEyesScenarios {
    private val fourEyes = ErrorCode.FOUR_EYES_VIOLATION

    /** Antragsteller, Person des Antragstellers, Begünstigter, frühere Zustimmende, eine Person über zwei Stufen. */
    fun checksTheFourEyesRule(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        refusesTheRequester(run)
        refusesTheBeneficiary(run)
        refusesEarlierApprovers(run)
        refusesOnePersonInTwoStages(run)
        rejectsAfterAnEarlierApproval(run)
    }

    /** Derselbe Principal und dieselbe Person wie der Antragsteller; derselbe `principalId` eines anderen `issuer`. */
    private fun refusesTheRequester(run: RequestRun) {
        val elsewhere = run.cast.elsewhere
        run.fixture.identity(IdentitySeed(elsewhere.identityId, elsewhere.person))
        run.fixture.link(elsewhere.actor, elsewhere.identityId)
        val twin = run.cast.sameAsProposer
        val role = run.role(owners = listOf(run.approver, run.requester, twin, elsewhere).map { it.actor })
        val view = run.submit(role)
        run.refusedWith(fourEyes, "approve durch den Antragsteller", view) { run.approve(view, run.requester) }
        run.refusedWith(fourEyes, "reject durch den Antragsteller", view) { run.reject(view, run.requester) }
        run.refusedWith(fourEyes, "approve durch einen zweiten Principal der Person des Antragstellers", view) {
            run.approve(view, twin)
        }
        run.refusedWith(fourEyes, "reject durch einen zweiten Principal der Person des Antragstellers", view) {
            run.reject(view, twin)
        }
        val relinked = Member(run.requester.name, uuid(0x2A0), "person-relinked")
        run.fixture.identity(IdentitySeed(relinked.identityId, relinked.person))
        run.fixture.link(relinked.actor, relinked.identityId)
        run.refusedWith(fourEyes, "approve durch den Principal des Antragstellers mit neuer Identität", view) {
            run.approve(view, relinked)
        }
        val done = run.approve(view, elsewhere)
        oracle(done.state == AccessRequestState.APPROVED && done.approvals.single().issuer == elsewhere.issuer) {
            "approve durch denselben principalId eines anderen issuer: $done"
        }
    }

    /** Wer zur Person des Begünstigten gehört, entscheidet nicht über den Antrag eines Dritten für ihn. */
    private fun refusesTheBeneficiary(run: RequestRun) {
        val beneficiary = run.person()
        val twin = run.cast.member("beneficiary-b", beneficiary.person)
        val proposerTwin = run.cast.sameAsProposer
        val role = run.role(owners = listOf(run.approver, beneficiary, twin, proposerTwin).map { it.actor })
        val view = run.submit(role, identity = beneficiary.identityId, ctx = run.requester.context(REQ_OTHER))
        run.refusedWith(fourEyes, "approve durch einen zweiten Principal der Person des Antragstellers", view) {
            run.approve(view, proposerTwin)
        }
        run.refusedWith(fourEyes, "approve durch den Begünstigten", view) { run.approve(view, beneficiary) }
        run.refusedWith(fourEyes, "reject durch den Begünstigten", view) { run.reject(view, beneficiary) }
        run.refusedWith(fourEyes, "approve durch einen zweiten Principal der Person des Begünstigten", view) {
            run.approve(view, twin)
        }
        oracle(run.approve(view).state == AccessRequestState.APPROVED) { "approve durch eine dritte Person" }
    }

    /** Eine weitere Zustimmung gleich welcher Stufe: nicht derselbe Principal, nicht dieselbe Person. */
    private fun refusesEarlierApprovers(run: RequestRun) {
        val twin = run.cast.sameAsApprover
        val role = run.role(listOf(owners(2)), listOf(run.approver, run.third, twin).map { it.actor })
        val view = run.submit(role)
        val first = run.approve(view)
        run.refusedWith(fourEyes, "zweites approve desselben Principals", first) { run.approve(first) }
        run.refusedWith(fourEyes, "approve durch einen zweiten Principal der Person des früheren Zustimmenden", first) {
            run.approve(first, twin)
        }
        val done = run.approve(first, run.third)
        oracle(done.state == AccessRequestState.APPROVED) { "approve durch eine dritte Person: $done" }
    }

    /** Die frühere Zustimmung schließt `REJECT` durch die offene Stufe nicht aus (SPEC-310 Nr. 4 c), d)). */
    private fun rejectsAfterAnEarlierApproval(run: RequestRun) {
        val stages = listOf(owners(1), named(1, run.approver.actor))
        val first = run.approve(run.submit(run.role(stages)))
        val rejected = run.reject(first)
        oracle(rejected.state == AccessRequestState.REJECTED && run.peek(first) == rejected) {
            "reject des Zustimmenden der ersten Stufe in der offenen zweiten Stufe: $rejected"
        }
    }

    /** Wer zwei Stufen erfüllt, zählt in einer; sein zweites `APPROVE` ist `FOUR_EYES_VIOLATION`. */
    private fun refusesOnePersonInTwoStages(run: RequestRun) {
        val twin = run.cast.sameAsApprover
        val stages = listOf(owners(1), named(1, run.approver.actor, twin.actor, run.reader.actor))
        val view = run.submit(run.role(stages))
        val first = run.approve(view)
        run.refusedWith(fourEyes, "approve der zweiten Stufe durch den Zustimmenden der ersten", first) {
            run.approve(first)
        }
        run.refusedWith(fourEyes, "approve der zweiten Stufe durch dieselbe Person wie die erste Zustimmung", first) {
            run.approve(first, twin)
        }
        val done = run.approve(first, run.reader)
        oracle(done.state == AccessRequestState.APPROVED && done.approvals.map { it.stage } == listOf(1, 2)) {
            "approve der zweiten Stufe durch eine andere Person: $done"
        }
    }
}
