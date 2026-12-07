package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.CampaignReportItem
import io.github.pt9912.openiam.iam.api.CampaignDefinition
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.api.CampaignView
import io.github.pt9912.openiam.iam.api.RecertificationDecision
import io.github.pt9912.openiam.iam.api.RecertificationItemStatus

/** Die Szenarien der `commandId` von `create`, `start` und `decide` (SPEC-443 Nr. 1 bis 4). */
internal object CampaignCommandScenarios {
    private val conflict = ErrorCode.COMMAND_ID_CONFLICT

    fun repeatsByCommandId(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        repeat(2) { run.holder(role) }
        val definition = run.preparedDefinition(roleIds = listOf(role))
        val draft = repeatsCreate(run, definition)
        val started = repeatsStart(run, draft)
        repeatsDecide(run, started)
        checksTheForm(run, definition)
    }

    private fun repeatsCreate(run: CampaignRun, definition: CampaignDefinition) =
        run.create(definition, commandId = "dup").also { first ->
            oracle(run.create(definition, commandId = "dup") == first) { "Wiederholung von create" }
            expectCode(conflict, "create mit anderem Inhalt") {
                run.create(definition.copy(deadline = definition.deadline.plus(days(1))), commandId = "dup")
            }
            val without = run.creator.context()
            expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von create ohne recertification.manage") {
                run.create(definition, commandId = "dup", ctx = without)
            }
            expectCode(conflict, "create mit anderem Inhalt ohne recertification.manage") {
                run.create(definition.copy(autoRevoke = true), commandId = "dup", ctx = without)
            }
            val independent = run.create(definition, who = run.reader, commandId = "dup")
            oracle(independent.campaignId != first.campaignId) { "dieselbe commandId eines anderen Principals" }
        }

    private fun repeatsStart(run: CampaignRun, draft: CampaignView) =
        run.start(draft, commandId = "dup").also { started ->
            oracle(started.state == CampaignState.RUNNING) { "dieselbe commandId einer anderen Operation: $started" }
            oracle(run.start(draft, commandId = "dup") == started) { "Wiederholung von start nach dem Start" }
            expectCode(conflict, "start mit anderer version") {
                run.start(draft, version = draft.version + 7, commandId = "dup")
            }
            expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von start ohne recertification.manage") {
                run.start(draft, commandId = "dup", ctx = run.creator.context())
            }
        }

    private fun repeatsDecide(run: CampaignRun, started: CampaignView) {
        val item = run.items(started)[0]
        run.fixture.setNow(started.deadline.minusSeconds(1))
        val done = run.decide(started, item, commandId = "stop")
        oracle(done.status == RecertificationItemStatus.CONFIRMED) { "decide: $done" }
        oracle(run.decide(started, item, commandId = "stop") == done) { "Wiederholung von decide" }
        expectCode(conflict, "decide mit anderer Entscheidung") {
            run.decide(started, item, RecertificationDecision.REVOKE, commandId = "stop")
        }
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von decide ohne recertification.decide") {
            run.decide(started, item, commandId = "stop", ctx = run.reviewer.context())
        }
        expectCode(conflict, "decide mit anderem Inhalt ohne recertification.decide") {
            run.decide(started, item, RecertificationDecision.REVOKE, commandId = "stop", ctx = run.reviewer.context())
        }
        checksTheReplayIdentity(run, started, item)
        run.fixture.setNow(started.deadline.plusSeconds(1))
        oracle(run.decide(started, item, commandId = "stop") == done) { "Wiederholung von decide nach deadline" }
        oracle(run.item(started, item.assignmentId).status == RecertificationItemStatus.CONFIRMED) {
            "Wiederholung von decide ändert die Position"
        }
        run.fixture.setNow(FIXED_NOW)
    }

    private fun checksTheReplayIdentity(run: CampaignRun, started: CampaignView, item: CampaignReportItem) {
        val reviewer = run.reviewer
        run.fixture.identity(IdentitySeed(reviewer.identityId, reviewer.person, assignable = false))
        run.refusedWith(ErrorCode.ACCESS_DENIED, "Wiederholung von decide mit inaktiver Identität", started) {
            run.decide(started, item, commandId = "stop")
        }
        run.refusedWith(ErrorCode.ACCESS_DENIED, "Anderer Inhalt mit inaktiver Identität", started) {
            run.decide(started, item, commandId = "stop", decision = RecertificationDecision.REVOKE)
        }
        run.fixture.identity(IdentitySeed(reviewer.identityId, reviewer.person))
        val service = run.person(IdentityKind.SERVICE)
        run.fixture.link(reviewer.actor, service.identityId)
        val mismatch = ErrorCode.IDENTITY_CONTEXT_MISMATCH
        run.refusedWith(mismatch, "Die alte Identitätsangabe vor Inhaltsvergleich", started) {
            run.decide(started, item, commandId = "stop", decision = RecertificationDecision.REVOKE)
        }
        val context = reviewer.context(CAMPAIGN_DECIDE).copy(identityId = service.identityId.toString())
        run.refusedWith(conflict, "Anderer Inhalt mit aktiver Dienstidentität", started) {
            run.decide(started, item, commandId = "stop", decision = RecertificationDecision.REVOKE, ctx = context)
        }
        run.refusedWith(ErrorCode.ACCESS_DENIED, "Wiederholung der entscheidenden Handlung", started) {
            run.decide(started, item, commandId = "stop", ctx = context)
        }
        run.fixture.link(reviewer.actor, reviewer.identityId)
    }

    private fun checksTheForm(run: CampaignRun, definition: CampaignDefinition) {
        val draft = run.create(definition)
        val form = ErrorCode.SCHEMA_VALIDATION_FAILED
        val item = run.items(run.start(draft))
        for (bad in listOf("", "a b", "x".repeat(129))) {
            expectCode(form, "create mit commandId der Länge ${bad.length}") { run.create(definition, commandId = bad) }
            expectCode(form, "start mit commandId der Länge ${bad.length}") { run.start(draft, commandId = bad) }
            expectCode(form, "decide mit commandId der Länge ${bad.length}") {
                run.decide(draft, item[1], commandId = bad)
            }
        }
        for (good in listOf("x".repeat(128), "A-z_0.9:")) {
            oracle(run.create(definition, commandId = good).state == CampaignState.DRAFT) {
                "create mit commandId der Länge ${good.length}"
            }
        }
    }
}
