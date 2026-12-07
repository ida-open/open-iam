package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.CampaignDefinition
import io.github.pt9912.openiam.iam.api.CampaignState
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.util.UUID

/** Die Szenarien von `RecertificationPort.create` (SPEC-312 Nr. 2). */
internal object CreateScenarios {
    private val denied = ErrorCode.ACCESS_DENIED

    /** SPEC-312 Nr. 1, 2 und 9: der Datensatz in `DRAFT` je Umfang, `get` danach, die Berechtigung, der Mandant B. */
    fun creates(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        val deadline = FIXED_NOW.plus(days(30))
        val reviewers = listOf(run.reviewer.actor, run.second.actor)
        val view = run.create(run.definition(roleIds = listOf(role), reviewers = reviewers, deadline = deadline))
        oracle(view.state == CampaignState.DRAFT && view.roleIds == listOf(role) && view.offerIds == null &&
            view.identityIds == null) { "create mit roleIds: $view" }
        oracle(view.reviewers == reviewers && view.deadline == deadline && !view.autoRevoke) {
            "reviewers, deadline und autoRevoke: $view"
        }
        oracle(view.startedBy == null && view.approvedBy == null && view.startedAt == null && view.closedAt == null &&
            view.autoRevokeBlocked == null) { "create nennt Start, Zustimmung, Abschluss oder Sperre: $view" }
        val by = view.createdBy
        oracle(by.issuer == ISSUER && by.principalId == run.creator.name && by.identityId == run.creator.identityId &&
            by.personId != null) { "createdBy: $by" }
        oracle(run.get(view.campaignId, run.creator, CAMPAIGN_READ) == view) { "get nach create" }
        createsForOffersAndIdentities(run, role)
        checksThePermission(run, role)
    }

    private fun createsForOffersAndIdentities(run: CampaignRun, role: UUID) {
        val offer = run.offer("rel.a")
        val byOffer = run.create(run.definition(offerIds = listOf(offer), autoRevoke = true))
        oracle(byOffer.offerIds == listOf(offer) && byOffer.roleIds == null && byOffer.identityIds == null) {
            "create mit offerIds: $byOffer"
        }
        oracle(byOffer.autoRevoke && byOffer.state == CampaignState.DRAFT) { "create mit autoRevoke: $byOffer" }
        val identity = run.holder(role).first
        val byIdentity = run.create(run.definition(identityIds = listOf(identity)))
        oracle(byIdentity.identityIds == listOf(identity) && byIdentity.roleIds == null) {
            "create mit identityIds: $byIdentity"
        }
    }

    private fun checksThePermission(run: CampaignRun, role: UUID) {
        val definition = run.definition(roleIds = listOf(role))
        expectCode(denied, "create ohne Berechtigung") { run.create(definition, ctx = run.creator.context()) }
        val others = arrayOf(CAMPAIGN_READ, CAMPAIGN_DECIDE, CAMPAIGN_APPROVE)
        expectCode(denied, "create mit recertification.read, .decide und .approve allein") {
            run.create(definition, ctx = run.creator.context(*others))
        }
        expectRejected("create im Mandanten B mit Rolle des Mandanten A") {
            run.create(definition, ctx = run.creator.context(CAMPAIGN_MANAGE, tenant = TENANT_B, identified = false))
        }
        expectCode(denied, "create im Mandanten B ohne Berechtigung") {
            run.create(definition, ctx = run.creator.context(tenant = TENANT_B, identified = false))
        }
        oracle(run.create(definition).state == CampaignState.DRAFT) { "create nach den Abweisungen" }
    }

    /** SPEC-312 Nr. 2 a), c), d): Umfang, Prüfende, `deadline` auf der Grenze, Selbstbenennung, Dienstidentität. */
    fun checksTheInput(subject: RecertificationSubject) {
        val run = CampaignRun(subject)
        val role = run.role()
        val holder = run.holder(role).first
        fun refuses(label: String, definition: CampaignDefinition) {
            expectRejected("create $label") { run.create(definition) }
        }
        refuses("ohne Liste", run.definition())
        refuses("mit zwei Listen", run.definition(roleIds = listOf(role), identityIds = listOf(holder)))
        refuses("mit leerer Liste", run.definition(roleIds = emptyList()))
        refuses("mit unbekannter Rolle", run.definition(roleIds = listOf(uuid(0x777))))
        refuses("mit unbekanntem Angebot", run.definition(offerIds = listOf(uuid(0x777))))
        refuses("mit unbekannter Identität", run.definition(identityIds = listOf(uuid(0x777))))
        val valid = run.definition(roleIds = listOf(role))
        checksTheReviewers(run, valid)
        checksTheDeadline(run, valid)
        checksTheOrderOfTheChecks(run, valid)
        oracle(run.create(valid).state == CampaignState.DRAFT) { "create nach den Abweisungen" }
    }

    private fun checksTheReviewers(run: CampaignRun, valid: CampaignDefinition) {
        fun refuses(label: String, vararg reviewers: Actor) {
            expectRejected("create $label") { run.create(valid.copy(reviewers = reviewers.toList())) }
        }
        refuses("ohne Prüfende")
        refuses("mit doppeltem Prüfenden", run.reviewer.actor, run.reviewer.actor)
        run.fixture.allow(run.cast.stranger.actor, CAMPAIGN_DECIDE)
        refuses("mit einem Prüfenden ohne zugeordnete Identität", run.cast.stranger.actor)
        refuses("mit einem Prüfenden ohne Erlaubnis der Policy", run.reader.actor)
        run.fixture.allow(run.reader.actor, CAMPAIGN_APPROVE)
        refuses("mit einem Prüfenden, dem die Policy allein eine andere Aktion erlaubt", run.reader.actor)
        refuses("mit einem Prüfenden und einem ohne Erlaubnis", run.reviewer.actor, run.reader.actor)
        run.allow(run.creator, run.cast.sameAsProposer)
        refuses("mit der Anlegenden als Prüfende", run.creator.actor)
        expectRejected("create mit der Anlegenden als Prüfende ohne Identität im Kontext") {
            val anonymous = run.creator.context(CAMPAIGN_MANAGE, identified = false)
            run.create(valid.copy(reviewers = listOf(run.creator.actor)), ctx = anonymous)
        }
        refuses("mit einem zweiten Principal der Person der Anlegenden als Prüfenden", run.cast.sameAsProposer.actor)
        val service = run.person(IdentityKind.SERVICE)
        expectCode(denied, "create mit einem Prüfenden einer Dienstidentität ohne Erlaubnis der Policy") {
            run.create(valid.copy(reviewers = listOf(service.actor)))
        }
        run.allow(service)
        expectCode(denied, "create mit einem Prüfenden einer Dienstidentität mit Erlaubnis der Policy") {
            run.create(valid.copy(reviewers = listOf(service.actor)))
        }
    }

    /** `deadline` liegt in der Zukunft: eine Sekunde danach gilt, `now` und davor nicht. */
    private fun checksTheDeadline(run: CampaignRun, valid: CampaignDefinition) {
        val inFuture = run.create(valid.copy(deadline = FIXED_NOW.plusSeconds(1)))
        oracle(inFuture.deadline == FIXED_NOW.plusSeconds(1)) { "create mit deadline eine Sekunde nach now: $inFuture" }
        expectRejected("create mit deadline gleich now") { run.create(valid.copy(deadline = FIXED_NOW)) }
        expectRejected("create mit deadline eine Sekunde vor now") {
            run.create(valid.copy(deadline = FIXED_NOW.minusSeconds(1)))
        }
        run.fixture.setNow(FIXED_NOW.plus(days(10)))
        expectRejected("create mit deadline vor der gesetzten Uhr") {
            run.create(valid.copy(deadline = FIXED_NOW.plus(days(5))))
        }
        oracle(run.create(valid.copy(deadline = FIXED_NOW.plus(days(11)))).state == CampaignState.DRAFT) {
            "create mit deadline nach der gesetzten Uhr"
        }
        run.fixture.setNow(FIXED_NOW)
    }

    /** SPEC-312 Nr. 2 d): Eingaben nach a) vor der Dienstidentität vor der Policy (`ACCESS_DENIED` statt Ablehnung). */
    private fun checksTheOrderOfTheChecks(run: CampaignRun, valid: CampaignDefinition) {
        val service = run.person(IdentityKind.SERVICE)
        val failure = expectRejected("create mit abgelaufener deadline und einem Prüfenden einer Dienstidentität") {
            run.create(valid.copy(reviewers = listOf(service.actor), deadline = FIXED_NOW.minusSeconds(1)))
        }
        oracle(failure.code != denied) { "create mit abgelaufener deadline endet mit ACCESS_DENIED: a) geht voraus" }
    }
}
