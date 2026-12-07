package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AccessRequestKind
import io.github.pt9912.openiam.iam.api.AccessRequestState
import io.github.pt9912.openiam.iam.api.AccessRequestView

/** Die Szenarien von `AccessRequestPort.submit` (SPEC-310 Nr. 1 und 3). */
internal object SubmitScenarios {
    private val denied = ErrorCode.ACCESS_DENIED

    /** SPEC-310 Nr. 1 und 3: Datensatz nach dem Antrag, `dueAt` aus `requestedAt` und der Uhr, `get` danach. */
    fun submits(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        val role = run.role()
        val from = FIXED_NOW.plus(days(1))
        val to = FIXED_NOW.plus(days(30))
        val view = run.submit(role, justification = "Antrag auf die Rolle", from = from, to = to)
        oracle(view.kind == AccessRequestKind.ASSIGN && view.identityId == run.requester.identityId &&
            view.roleId == role) { "submit: $view" }
        oracle(view.offerId == null && view.targetId == null && view.grantId == null && view.bundleId == null) {
            "submit einer Anfrage auf eine Rolle nennt Angebot, Ziel, Zugriff oder Sammelanfrage: $view"
        }
        oracle(view.justification == "Antrag auf die Rolle") { "Begründung: ${view.justification}" }
        oracle(view.validFrom == from && view.validTo == to) { "Gültigkeit: ${view.validFrom} bis ${view.validTo}" }
        oracle(view.state == AccessRequestState.REQUESTED && view.approvals.isEmpty() && view.rejection == null &&
            view.failureReason == null && view.executedAt == null && view.assignmentId == null) {
            "Zustand nach submit: $view"
        }
        oracle(view.requestedAt == FIXED_NOW) { "requestedAt: ${view.requestedAt}" }
        oracle(view.dueAt == FIXED_NOW.plus(days(14))) { "dueAt ist requestedAt plus 14 Tage: ${view.dueAt}" }
        val by = view.requester
        oracle(by.issuer == ISSUER && by.principalId == run.requester.name) { "requester: $by" }
        oracle(by.identityId == run.requester.identityId && by.personId != null) { "requester ohne Identität: $by" }
        oracle(view.beneficiaryPersonId == by.personId) { "beneficiaryPersonId bei eigenem Antrag: $view" }
        oracle(run.get(view.requestId) == view) { "get nach submit: ${run.get(view.requestId)}" }
        submitsForOthers(run, view)
        submitsWithTheClock(run)
    }

    /** `requester` ist der Principal des Antrags, `beneficiaryPersonId` die Person des Begünstigten beim Antrag. */
    private fun submitsForOthers(run: RequestRun, own: AccessRequestView) {
        val view = run.submit(run.role(), who = run.approver, identity = run.requester.identityId)
        val by = view.requester
        oracle(by.principalId == run.approver.name && by.identityId == run.approver.identityId) {
            "requester eines Antrags für eine andere Identität: $by"
        }
        oracle(by.personId != own.requester.personId) { "requester und Begünstigter gelten als dieselbe Person: $view" }
        oracle(view.identityId == run.requester.identityId && view.beneficiaryPersonId == own.beneficiaryPersonId) {
            "Begünstigter eines Antrags für eine andere Identität: $view"
        }
        val twin = run.submit(run.role(), who = run.cast.sameAsProposer, identity = run.requester.identityId)
        oracle(twin.beneficiaryPersonId == own.beneficiaryPersonId) {
            "zwei Identitäten derselben Person tragen verschiedene beneficiaryPersonId: $twin"
        }
    }

    /** SPEC-315 Nr. 7: `requestedAt` und `dueAt` folgen der gesetzten Uhr, auch einer früheren. */
    private fun submitsWithTheClock(run: RequestRun) {
        val later = FIXED_NOW.plus(days(3))
        run.fixture.setNow(later)
        val view = run.submit(run.role())
        oracle(view.requestedAt == later && view.dueAt == later.plus(days(14))) { "submit nach setNow: $view" }
        val earlier = FIXED_NOW.minus(days(2))
        run.fixture.setNow(earlier)
        val before = run.submit(run.role())
        oracle(before.requestedAt == earlier && before.dueAt == earlier.plus(days(14))) {
            "submit nach setNow auf einen früheren Zeitpunkt: $before"
        }
    }

    /** SPEC-310 Nr. 3: `access.request.self` bzw. `.other` nach der Identität des Principals, vor der Existenz. */
    fun checksThePermission(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        val role = run.role()
        run.refusedWith(denied, "submit für sich mit access.request.other allein", null) {
            run.submit(role, ctx = run.requester.context(REQ_OTHER))
        }
        run.refusedWith(denied, "submit für eine andere Identität mit access.request.self allein", null) {
            run.submit(role, who = run.approver, identity = run.requester.identityId,
                ctx = run.approver.context(REQ_SELF))
        }
        run.refusedWith(denied, "submit für eine Identität derselben Person mit access.request.self allein", null) {
            run.submit(role, who = run.cast.sameAsProposer, identity = run.requester.identityId,
                ctx = run.cast.sameAsProposer.context(REQ_SELF))
        }
        run.refusedWith(denied, "submit ohne Berechtigung", null) { run.submit(role, ctx = run.requester.context()) }
        run.refusedWith(denied, "submit mit access.request.approve und .read allein", null) {
            run.submit(role, ctx = run.requester.context(REQ_APPROVE, REQ_READ))
        }
        val unknown = uuid(0x777)
        run.refusedWith(denied, "submit einer unbekannten Rolle ohne Berechtigung", null) {
            run.submit(unknown, ctx = run.requester.context())
        }
        run.refusedWith(denied, "submit einer unbekannten Identität mit access.request.self allein", null) {
            run.submit(role, identity = uuid(0x778), ctx = run.requester.context(REQ_SELF))
        }
        run.refusedWith(ErrorCode.OBJECT_NOT_FOUND, "submit einer unbekannten Rolle", null) { run.submit(unknown) }
        run.refusedWith(ErrorCode.OBJECT_NOT_FOUND, "submit einer unbekannten Identität", null) {
            run.submit(role, identity = uuid(0x778), ctx = run.requester.context(REQ_OTHER))
        }
        val inB = run.requester.context(REQ_SELF, REQ_OTHER, tenant = TENANT_B, identified = false)
        val missing = ErrorCode.OBJECT_NOT_FOUND
        run.refusedWith(missing, "submit im Mandanten B für Rolle und Identität des Mandanten A", null) {
            run.submit(role, ctx = inB)
        }
        run.refusedWith(denied, "submit im Mandanten B ohne Berechtigung", null) {
            run.submit(role, ctx = run.requester.context(tenant = TENANT_B, identified = false))
        }
        val view = run.submit(role)
        oracle(view.state == AccessRequestState.REQUESTED) { "submit nach den Abweisungen: $view" }
        val other = run.submit(run.role(), who = run.approver, identity = run.requester.identityId)
        oracle(other.state == AccessRequestState.REQUESTED) { "submit für eine andere Identität: $other" }
    }

    /** SPEC-310 Nr. 2 b), Nr. 3 a) bis c): Begründung, Art, Zuweisbarkeit, Vorgesetzte, eine offene Anfrage je Art. */
    fun checksTheInput(subject: AccessRequestSubject) {
        val run = RequestRun(subject)
        checksTheJustification(run)
        checksTheKind(run)
        val gone = run.person()
        run.fixture.identity(IdentitySeed(gone.identityId, gone.person, assignable = false))
        run.refused("submit ASSIGN für eine Identität in DISABLED mit LEFT", null) {
            run.submit(run.role(), who = run.approver, identity = gone.identityId)
        }
        val byManager = run.role(listOf(manager()))
        val staff = run.person()
        run.refused("submit ASSIGN einer Rolle mit Stufe MANAGER ohne wirksame Vorgesetzte", null) {
            run.submit(byManager, who = staff)
        }
        run.fixture.manager(staff.identityId, run.approver.identityId)
        val withManager = run.submit(byManager, who = staff)
        oracle(withManager.state == AccessRequestState.REQUESTED) { "submit mit Vorgesetzter: $withManager" }
        checksTheOpenRequests(run)
    }

    /** `justification` ist Pflicht und hat 1 bis 2000 Zeichen. */
    private fun checksTheJustification(run: RequestRun) {
        for (text in listOf("x", "x".repeat(2000))) {
            val view = run.submit(run.role(), justification = text)
            oracle(view.justification == text && view.state == AccessRequestState.REQUESTED) {
                "submit mit Begründung der Länge ${text.length}: $view"
            }
        }
        for (text in listOf("", "x".repeat(2001))) {
            run.refused("submit mit Begründung der Länge ${text.length}", null) {
                run.submit(run.role(), justification = text)
            }
        }
    }

    /** `REVOKE` nimmt keine Gültigkeit und verlangt eine Zuweisung; `ASSIGN` verlangt, dass keine besteht. */
    private fun checksTheKind(run: RequestRun) {
        val held = run.role()
        run.fixture.assignment(run.requester.identityId, held)
        run.refused("submit REVOKE mit validTo", null) {
            run.submit(held, kind = AccessRequestKind.REVOKE, to = FIXED_NOW.plus(days(5)))
        }
        run.refused("submit REVOKE mit validFrom", null) {
            run.submit(held, kind = AccessRequestKind.REVOKE, from = FIXED_NOW.plus(days(1)))
        }
        run.refused("submit REVOKE einer nicht zugewiesenen Rolle", null) {
            run.submit(run.role(), kind = AccessRequestKind.REVOKE)
        }
        run.refused("submit ASSIGN einer bereits ohne Ende zugewiesenen Rolle", null) { run.submit(held) }
        val revoke = run.submit(held, kind = AccessRequestKind.REVOKE)
        oracle(revoke.kind == AccessRequestKind.REVOKE && revoke.state == AccessRequestState.REQUESTED &&
            revoke.validFrom == null && revoke.validTo == null) { "submit REVOKE: $revoke" }
    }

    /** SPEC-310 Nr. 2 b): je Mandant, Identität, Rolle und Art höchstens eine offene Anfrage. */
    private fun checksTheOpenRequests(run: RequestRun) {
        val role = run.role()
        val first = run.submit(role)
        run.refused("zweiter submit derselben Identität, Rolle und Art", first) { run.submit(role) }
        run.refused("zweiter submit durch einen anderen Antragsteller", first) {
            run.submit(role, who = run.approver, identity = run.requester.identityId)
        }
        oracle(run.submit(role, who = run.approver).state == AccessRequestState.REQUESTED) {
            "submit derselben Rolle für eine andere Identität"
        }
        oracle(run.submit(run.role()).state == AccessRequestState.REQUESTED) { "submit einer anderen Rolle" }
        val withdrawn = run.withdraw(first)
        oracle(withdrawn.state == AccessRequestState.WITHDRAWN) { "withdraw: $withdrawn" }
        val again = run.submit(role)
        oracle(again.state == AccessRequestState.REQUESTED && again.requestId != first.requestId) {
            "submit nach withdraw: $again"
        }
        val rejectedRole = run.role()
        val toReject = run.submit(rejectedRole)
        oracle(run.reject(toReject).state == AccessRequestState.REJECTED) { "reject: ${run.peek(toReject)}" }
        oracle(run.submit(rejectedRole).state == AccessRequestState.REQUESTED) { "submit nach reject" }
        run.fixture.assignment(run.requester.identityId, role)
        val revoke = run.submit(role, kind = AccessRequestKind.REVOKE)
        oracle(revoke.state == AccessRequestState.REQUESTED) { "submit REVOKE neben einem offenen ASSIGN: $revoke" }
        run.refused("zweiter submit REVOKE", revoke) { run.submit(role, kind = AccessRequestKind.REVOKE) }
    }
}
