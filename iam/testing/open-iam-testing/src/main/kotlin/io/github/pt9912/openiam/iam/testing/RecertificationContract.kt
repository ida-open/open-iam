package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.CampaignDefinition
import io.github.pt9912.openiam.iam.api.CampaignItem
import io.github.pt9912.openiam.iam.api.CampaignReport
import io.github.pt9912.openiam.iam.api.CampaignReportItem
import io.github.pt9912.openiam.iam.api.CampaignView
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.RecertificationDecision
import io.github.pt9912.openiam.iam.api.RecertificationPort
import io.github.pt9912.openiam.iam.api.RoleDefinition
import java.time.Instant
import java.util.UUID

/** Aufbau der Szenarien von `RecertificationPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class RecertificationSubject(val port: RecertificationPort, val fixture: GovernanceFixture)

internal const val CAMPAIGN_MANAGE = "recertification.manage"
internal const val CAMPAIGN_DECIDE = "recertification.decide"
internal const val CAMPAIGN_READ = "recertification.read"
internal const val CAMPAIGN_ESCALATION = "recertification.escalation.decide"
internal const val CAMPAIGN_APPROVE = "recertification.approve"

internal const val NO_CAMPAIGN_CODE =
    "ohne die Codes der Abweisung (CAMPAIGN_INVALID, CAMPAIGN_STATE_INVALID, RECERTIFICATION_ITEM_DECIDED, " +
        "SELF_APPOINTMENT_REJECTED), die ErrorCode nicht führt"

/** Szenarien für den Driving Port `RecertificationPort` (`portId` [PORT_ID]) nach SPEC-312 und SPEC-314. */
object RecertificationContract {
    const val PORT_ID = "recertification"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RecertificationSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("REC-SC-01", CreateScenarios::creates).partial(
                "ohne Audit (RECERTIFICATION_CHANGE) und Ereignis (RecertificationCampaignChanged.v1), ohne den " +
                    "absoluten Wert von version und ohne createdBy einer Dienstidentität",
            ),
            ContractCase("REC-SC-02", CreateScenarios::checksTheInput).partial(
                "$NO_CAMPAIGN_CODE; mit Erlaubnis am Kampagnenvorschlag, ohne Rollen und Systemrollen des Prüfenden, " +
                    "ohne ruhende Benennung und ohne die Reihenfolge von recertification.manage zu den Eingaben " +
                    "(Architect-Frage 6); ohne Bestandszählung nach abgewiesener Anlage",
            ),
            ContractCase("REC-SC-03", StartScenarios::starts).partial(
                "$NO_CAMPAIGN_CODE; ohne autoRevoke (Zustand PENDING, SPEC-312 Nr. 7), ohne die Zugriffe aus " +
                    "wirksamen Angeboten der Identität und ohne die Prüfreihenfolge von start (Architect-Frage 6)",
            ),
            ContractCase("REC-SC-04", DecideCampaignScenarios::decides).partial(
                "ohne die Entscheidung in Vertretung mit wirksamer Vertretung (SPEC-412 Nr. 6 b) bis g)), ohne " +
                    "Funktionstrennung bei CONFIRM (SPEC-311), Audit und Ereignis; ohne den Grund der Beendigung " +
                    "RECERTIFICATION einer Rollenzuweisung",
            ),
            ContractCase("REC-SC-05", DecideCampaignScenarios::checksTheOrder).partial(
                "$NO_CAMPAIGN_CODE; ohne die Zeitsteuerung (OVERDUE, ESCALATED, recertification.escalation.decide), " +
                    "ohne eine verantwortete Dienstidentität als eigene Zuweisung und ohne die Stellung der " +
                    "Benennung in der Prüfreihenfolge (Architect-Frage 2)",
            ),
            ContractCase("REC-SC-06", ReportScenarios::reads).partial(
                "ohne Dienstidentitäten (responsible), Attribute der Identität und autoRevokeBlocked (SPEC-312 Nr. " +
                    "8)",
            ),
            ContractCase("REC-SC-07", CampaignCommandScenarios::repeatsByCommandId),
        ),
    )
}

/** Der Ablauf eines Szenarios: der Aufbau, die Beteiligten und die Aufrufe der Operationen mit Voreinstellungen. */
internal class CampaignRun(subject: RecertificationSubject) {
    val port: RecertificationPort = subject.port
    val fixture: GovernanceFixture = subject.fixture
    val cast: Cast
    private var counter = 0
    private var fresh = 0
    private var roleCount = 0

    init {
        fixture.reset()
        cast = Cast(fixture)
    }

    /** Die Anlegende (Person 1), zwei Prüfende (Personen 2 und 3) und ein Leser (Person 4). */
    val creator = cast.proposer
    val reviewer = cast.approver
    val second = cast.third
    val reader = cast.other

    fun cmd() = "cmd-${++counter}"

    fun proposal(vararg members: Member) = ResourceRef.CampaignProposal(
        members.map { CampaignReviewerRef(it.identityId, dormant = false) },
    )

    fun person(kind: IdentityKind = IdentityKind.PERSON): Member {
        val n = ++fresh
        return cast.member("fresh-$n", "person-fresh-$n", kind)
    }

    fun role(): UUID = fixture.role(
        RoleDefinition(
            "role-${++roleCount}", "description", listOf("perm.a"), listOf(creator.actor), true, listOf(owners(1)),
            listOf(IdentityKind.PERSON), null, emptyMap(),
        ),
    ).roleId

    /** Eine Identität ohne Principal, der die Rolle zugewiesen ist; liefert Identität und `assignmentId`. */
    fun holder(role: UUID, validFrom: Instant? = null, person: String? = null): Pair<UUID, UUID> {
        val identity = uuid(0x4000L + ++fresh)
        fixture.identity(IdentitySeed(identity, person ?: "person-holder-$fresh"))
        return identity to fixture.assignment(identity, role, validFrom)
    }

    fun offer(relation: String): UUID {
        fixture.declareRelation(AccessRelation(relation, "target-type"))
        val definition = AccessOfferDefinition(
            "offer-${++roleCount}", "description", relation, true, listOf(owners(1)), listOf(IdentityKind.PERSON),
            null, null, null, emptyMap(),
        )
        return fixture.offer(definition).offerId
    }

    /** Die Definition mit den Erlaubnissen ihrer vorgesehenen Prüfenden für genau diesen Vorschlag. */
    fun preparedDefinition(
        roleIds: List<UUID>? = null,
        offerIds: List<UUID>? = null,
        identityIds: List<UUID>? = null,
        reviewers: List<Member> = listOf(reviewer),
        deadline: Instant = FIXED_NOW.plus(days(30)),
        autoRevoke: Boolean = false,
    ): CampaignDefinition {
        val proposed = proposal(*reviewers.toTypedArray())
        reviewers.forEach { fixture.allow(it.actor, CAMPAIGN_DECIDE, proposed) }
        return CampaignDefinition(roleIds, offerIds, identityIds, reviewers.map { it.actor }, deadline, autoRevoke)
    }

    fun create(
        definition: CampaignDefinition,
        who: Member = creator,
        commandId: String = cmd(),
        ctx: SecurityContext = who.context(CAMPAIGN_MANAGE),
    ): CampaignView = port.create(ctx, definition, commandId)

    fun start(
        view: CampaignView,
        version: Long = view.version,
        who: Member = creator,
        commandId: String = cmd(),
        ctx: SecurityContext = who.context(CAMPAIGN_MANAGE),
    ): CampaignView = port.start(ctx, view.campaignId, version, commandId)

    /** Legt eine Kampagne für [roleIds] an und startet sie. */
    fun started(roleIds: List<UUID>, reviewers: List<Member> = listOf(reviewer)): CampaignView =
        start(create(preparedDefinition(roleIds = roleIds, reviewers = reviewers)))

    fun decide(
        view: CampaignView,
        item: CampaignReportItem,
        decision: RecertificationDecision = RecertificationDecision.CONFIRM,
        who: Member = reviewer,
        represented: UUID? = null,
        version: Long = item.version,
        commandId: String = cmd(),
        ctx: SecurityContext = who.context(CAMPAIGN_DECIDE),
    ): CampaignItem = port.decide(ctx, view.campaignId, item.assignmentId, decision, represented, version, commandId)

    fun get(id: UUID, who: Member = reader, vararg permissions: String): CampaignView =
        port.get(who.context(*permissions), id)

    fun report(
        id: UUID,
        who: Member = reader,
        vararg permissions: String,
        cursor: String? = null,
        limit: Int? = null,
    ): CampaignReport = port.report(who.context(*permissions), id, cursor, limit)

    /** Alle Positionen der Kampagne für den Leser mit `recertification.read`. */
    fun items(view: CampaignView): List<CampaignReportItem> {
        val all = ArrayList<CampaignReportItem>()
        val progress = CampaignPageProgress()
        var cursor: String? = null
        do {
            val page = report(view.campaignId, reader, CAMPAIGN_READ, cursor = cursor).items
            progress.check(page)
            all += page.items
            cursor = page.nextCursor
        } while (cursor != null)
        return all
    }

    /** Die Position der Zuweisung [assignmentId] im Bericht. */
    fun item(view: CampaignView, assignmentId: UUID): CampaignReportItem =
        items(view).first { it.assignmentId == assignmentId }

    fun peek(view: CampaignView): CampaignView = get(view.campaignId, reader, CAMPAIGN_READ)

    /** Die Abweisung ändert Kampagne und Positionen nicht; liefert die Ausnahme. */
    fun refused(what: String, view: CampaignView, call: () -> Any?): BlfException {
        val items = items(view)
        val before = peek(view)
        val failure = expectRejected(what) { call() }
        oracle(peek(view) == before && items(view) == items) { "$what ändert die Kampagne oder ihre Positionen" }
        return failure
    }

    fun refusedWith(code: ErrorCode, what: String, view: CampaignView, call: () -> Any?) {
        val failure = refused(what, view, call)
        oracle(failure.code == code) { "$what endet mit ${failure.code}, erwartet $code" }
    }
}

/** Je Berichtslauf kommen jede Position und jeder Folgecursor einmal vor. */
internal class CampaignPageProgress {
    private val assignments = HashSet<UUID>()
    private val cursors = HashSet<String>()

    fun check(page: IamPage<CampaignReportItem>) {
        oracle(page.items.all { assignments.add(it.assignmentId) }) { "report wiederholt eine Position" }
        val next = page.nextCursor ?: return
        oracle(page.items.isNotEmpty() && cursors.add(next)) { "report liefert eine Seite ohne Fortschritt" }
    }
}
