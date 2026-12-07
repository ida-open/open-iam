package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.AccessRequestKind
import io.github.pt9912.openiam.iam.api.AccessRequestPort
import io.github.pt9912.openiam.iam.api.AccessRequestSubmission
import io.github.pt9912.openiam.iam.api.AccessRequestView
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleDefinition
import java.time.Instant
import java.util.UUID

/** Aufbau der Szenarien von `AccessRequestPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class AccessRequestSubject(val port: AccessRequestPort, val fixture: GovernanceFixture)

internal const val REQ_SELF = "access.request.self"
internal const val REQ_OTHER = "access.request.other"
internal const val REQ_APPROVE = "access.request.approve"
internal const val REQ_READ = "access.request.read"

internal const val NO_REQUEST_CODE =
    "ohne die Codes der Abweisung (ACCESS_REQUEST_INVALID, ACCESS_REQUEST_STATE_INVALID, " +
        "ACCESS_REQUEST_DUPLICATE, ROLE_NOT_ASSIGNED, ASSIGNMENT_ALREADY_EXISTS, IDENTITY_NOT_ASSIGNABLE, " +
        "MANAGER_MISSING), die ErrorCode nicht führt"

/** Szenarien für den Driving Port `AccessRequestPort` (`portId` [PORT_ID]) nach SPEC-310 und SPEC-314. */
object AccessRequestContract {
    const val PORT_ID = "access-request"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AccessRequestSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("ARQ-SC-01", SubmitScenarios::submits).partial(
                "ohne Anfragen auf Zugriffe (offerId, targetId, grantId, bundleId), ohne Halter, Audit " +
                    "(ACCESS_REQUEST_CHANGE) und Ereignis (AccessRequestChanged.v1), ohne die Konfiguration von " +
                    "ACCESS_REQUEST_PERIOD und ohne den absoluten Wert von version",
            ),
            ContractCase("ARQ-SC-02", SubmitScenarios::checksThePermission).partial(
                "ohne Anträge der Verarbeitung (REQUEST_ASSIGNMENT), die keine Berechtigung fragen",
            ),
            ContractCase("ARQ-SC-03", SubmitScenarios::checksTheInput).partial(
                "$NO_REQUEST_CODE; ohne IDENTITY_KIND_NOT_ALLOWED, Gültigkeit und Höchstdauer, Funktionstrennung " +
                    "(SPEC-311), eine Dienstidentität ohne Verantwortliche und die Reihenfolge von Eingaben und " +
                    "Existenz (Architect-Frage 3)",
            ),
            ContractCase("ARQ-SC-04", DecideScenarios::decidesInStages).partial(
                "ohne Audit und Ereignis der Zustimmung, ohne die Ausführung nach APPROVED (SPEC-310 Nr. 6), ohne " +
                    "den Entfall von Zustimmungen (Nr. 9), die Änderung der Rolle während der Anfrage und die " +
                    "Entscheidung in Vertretung mit wirksamer Vertretung (SPEC-412 Nr. 6 b) bis g)); die Stellung " +
                    "der Bestimmung in der Prüfreihenfolge ist offen (Architect-Frage 2); " +
                    "ohne die weiteren Sachprüfungen nach SPEC-310 Nr. 4 e) außer dem Bestand der Zuweisung bei REVOKE",
            ),
            ContractCase("ARQ-SC-05", DecideScenarios::checksTheOrder).partial(
                "$NO_REQUEST_CODE; ohne die Zeitsteuerung, die eine Anfrage nach dueAt EXPIRED setzt (SPEC-315 " +
                    "Nr. 4)",
            ),
            ContractCase("ARQ-SC-06", FourEyesScenarios::checksTheFourEyesRule).partial(
                "ohne REVOKE (SPEC-310 Nr. 4 g), OWN_ADVANTAGE_REJECTED), ohne Anträge der Verarbeitung, ohne die " +
                    "Person, die die Vorgesetzte oder die Verantwortliche zuletzt gesetzt hat, und ohne Vertretung " +
                    "(SPEC-412 Nr. 6 d))",
            ),
            ContractCase("ARQ-SC-07", WithdrawScenarios::withdraws).partial(
                "$NO_REQUEST_CODE; ohne Anfragen der Verarbeitung, die niemand zurücknimmt (SPEC-310 Nr. 5), und " +
                    "ohne Audit und Ereignis; die Prüfreihenfolge der Rücknahme ist offen (Architect-Frage 4)",
            ),
            ContractCase("ARQ-SC-08", ReadScenarios::readsAndLists).partial(
                "ohne die Leser von Anfragen auf Zugriffe (SPEC-425 Nr. 3), ohne Vertretende als Leser (SPEC-310 " +
                    "Nr. 7 d)), ohne ruhende Benennung und ohne den Filter bundleId (SPEC-436 Nr. 6)",
            ),
            ContractCase("ARQ-SC-09", CommandScenarios::repeatsByCommandId),
        ),
    )
}

/** Der Ablauf eines Szenarios: der Aufbau, die Beteiligten und die Aufrufe der Operationen mit Voreinstellungen. */
internal class RequestRun(subject: AccessRequestSubject) {
    val port: AccessRequestPort = subject.port
    val fixture: GovernanceFixture = subject.fixture
    val cast: Cast
    private var counter = 0
    private var fresh = 0
    private var roleCount = 0

    init {
        fixture.reset()
        cast = Cast(fixture)
    }

    /** Antragsteller (Person 1), Verantwortlicher (Person 2), zweiter Verantwortlicher (Person 3), Leser (Person 4). */
    val requester = cast.proposer
    val approver = cast.approver
    val third = cast.third
    val reader = cast.other

    fun cmd() = "cmd-${++counter}"

    /** Eine Person mit eigener Identität, ohne Beziehung zu den übrigen. */
    fun person(kind: IdentityKind = IdentityKind.PERSON): Member {
        val n = ++fresh
        return cast.member("fresh-$n", "person-fresh-$n", kind)
    }

    /** Eine Rolle mit den Stufen [stages] und den Verantwortlichen [owners]; jede Rolle trägt einen eigenen Namen. */
    fun role(
        stages: List<ApprovalStage> = listOf(owners(1)),
        owners: List<Actor> = listOf(approver.actor, third.actor),
    ): UUID = fixture.role(
        RoleDefinition(
            "role-${++roleCount}", "description", listOf("perm.a"), owners, true, stages,
            listOf(IdentityKind.PERSON), null, emptyMap(),
        ),
    ).roleId

    fun submit(
        roleId: UUID?,
        who: Member = requester,
        identity: UUID = who.identityId,
        kind: AccessRequestKind = AccessRequestKind.ASSIGN,
        justification: String = "Begründung",
        from: Instant? = null,
        to: Instant? = null,
        commandId: String = cmd(),
        ctx: SecurityContext = who.context(if (identity == who.identityId) REQ_SELF else REQ_OTHER),
    ): AccessRequestView {
        val request = AccessRequestSubmission(kind, identity, roleId, null, null, justification, from, to)
        return port.submit(ctx, request, commandId)
    }

    fun decide(
        view: AccessRequestView,
        who: Member = approver,
        decision: ApprovalDecision = ApprovalDecision.APPROVE,
        reason: String? = null,
        represented: UUID? = null,
        version: Long = view.version,
        commandId: String = cmd(),
        ctx: SecurityContext = who.context(REQ_APPROVE),
    ): AccessRequestView = port.decide(ctx, view.requestId, decision, reason, represented, version, commandId)

    fun approve(view: AccessRequestView, who: Member = approver) = decide(view, who)

    fun reject(view: AccessRequestView, who: Member = approver, reason: String? = "Ablehnung") =
        decide(view, who, ApprovalDecision.REJECT, reason)

    fun withdraw(
        view: AccessRequestView,
        who: Member = requester,
        version: Long = view.version,
        commandId: String = cmd(),
        ctx: SecurityContext = who.context(),
    ): AccessRequestView = port.withdraw(ctx, view.requestId, version, commandId)

    fun get(id: UUID, who: Member = requester, vararg permissions: String): AccessRequestView =
        port.get(who.context(*permissions), id)

    /** Der Stand der Anfrage für den Leser mit `access.request.read`. */
    fun peek(view: AccessRequestView): AccessRequestView = get(view.requestId, reader, REQ_READ)

    fun page(who: Member = reader, vararg permissions: String, cursor: String? = null, limit: Int? = null) =
        port.list(who.context(*permissions), null, cursor, limit)

    /** Alle Anfragen des Mandanten A für den Leser mit `access.request.read`. */
    fun all(): List<AccessRequestView> = page(reader, REQ_READ).items

    /** Die Abweisung ändert die Anfrage [view] nicht und legt keine an; liefert die Ausnahme. */
    fun refused(what: String, view: AccessRequestView?, call: () -> Any?): BlfException {
        val before = all().size
        val failure = expectRejected(what) { call() }
        oracle(all().size == before) { "$what ändert die Zahl der Anfragen" }
        if (view != null) oracle(peek(view) == view) { "$what ändert die Anfrage" }
        return failure
    }

    /** Dieselbe Abweisung mit dem Code [code]. */
    fun refusedWith(
        code: ErrorCode,
        what: String,
        view: AccessRequestView?,
        call: () -> Any?,
    ) {
        val failure = refused(what, view, call)
        oracle(failure.code == code) { "$what endet mit ${failure.code}, erwartet $code" }
    }
}

internal fun owners(approvals: Int) = ApprovalStage(ApprovalStageKind.OWNERS, approvals, null)

internal fun named(approvals: Int, vararg approvers: Actor) =
    ApprovalStage(ApprovalStageKind.NAMED, approvals, approvers.toList())

internal fun manager() = ApprovalStage(ApprovalStageKind.MANAGER, 1, null)
