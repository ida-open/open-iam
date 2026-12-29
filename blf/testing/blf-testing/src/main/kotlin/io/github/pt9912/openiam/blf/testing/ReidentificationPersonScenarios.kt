package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.APPROVE
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.Actors
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.REQUEST
import io.github.pt9912.openiam.blf.testing.ReidentificationScenarios.purpose
import java.util.UUID

/** Eine Fixture, die Zuordnungen mit [assign] schon vor [bindIdentityManagement] vorbereiten kann. */
interface ReidentificationUnboundAssignments : ReidentificationFixture

/**
 * Die Szenarien von `ReidentificationPort` zur Person bei der Freigabe und zur genannten Identität (SPEC-348 Nr. 5,
 * SPEC-346 Nr. 3 b), SPEC-239 Nr. 3 c)); die Person je Zuordnung stellt `ReidentificationFixture.assign` her.
 */
internal object ReidentificationPersonScenarios {
    private val attributes = listOf("email")

    internal const val UNBOUND =
        "Person ohne eingebundene Identitätsverwaltung (SPEC-346 Nr. 3 f)) mit dieser Fixture nicht herstellbar"
    private const val NOT_VISIBLE = "Ereignis IDENTITY_CONTEXT_REJECTED (SPEC-346 Nr. 3 e)) am Port nicht sichtbar"
    private const val ADMINISTRATION = "echter Verwaltungskontext (SPEC-346 Nr. 3 e), wave-005-iam)"
    internal const val NO_LOOKUP_OBSERVATION = "Zugriffe auf Principal-Zuordnungen bei fehlendem Mandanten"

    fun cases(seen: String) = listOf(
        ContractCase(
            "PSEUDO-E2E-006.19",
            partialWhen = { if (it.fixture is ReidentificationUnboundAssignments) seen else "$seen; $UNBOUND" },
            body = ::approvalByTheSamePerson,
        ),
        ContractCase(
            "PSEUDO-E2E-006.20",
            partialWhen = { subject ->
                val remark = "$seen; $NOT_VISIBLE; $ADMINISTRATION"
                if (subject.fixture is ReidentificationIdentityObservations) remark else "$remark; $NO_LOOKUP_OBSERVATION"
            },
            body = ::namedIdentityIsTheAssignedOne,
        ),
    )

    /** Eine `PERSON`-Identität mit Kennung `n`: ihre eigene Person. */
    private fun person(n: Long) = AssignedIdentity.person(UUID(31L, n))

    /** Eine Dienstidentität mit Kennung `n`, deren Verantwortlicher [responsible] ist. */
    private fun service(n: Long, responsible: AssignedIdentity) = AssignedIdentity.serviceOf(UUID(32L, n), responsible)

    /** Ein Principal mit seiner Zuordnung: der Sicherheitskontext und die Identität, der er zugeordnet ist. */
    private class Seat(val context: SecurityContext, val identity: AssignedIdentity)

    private fun Actors.seat(
        principalId: String,
        permission: String,
        assignment: IdentityAssignment,
        identity: AssignedIdentity,
    ): Seat {
        val context = subject.fixture.principal(tenantId, principalId, setOf(permission))
        subject.fixture.assign(context, assignment, identity)
        return Seat(context, identity)
    }

    private fun Actors.requestAs(context: SecurityContext, commandId: String, attributeIds: List<String> = attributes) =
        subject.port.request(context, objectRef.typeId, objectRef.id, attributeIds, purpose, commandId)

    private fun Actors.stateOf(viewer: SecurityContext, grantId: UUID) = subject.port.read(viewer, grantId).status

    private fun Actors.named(context: SecurityContext, identity: AssignedIdentity) =
        context.copy(identityId = identity.id.toString())

    /**
     * Die Freigabe (`APPROVE`) durch einen Principal derselben Person wie der Anfordernde ist
     * `REIDENTIFICATION_DENIED`, die Freigabe bleibt `REQUESTED` (SPEC-239 Nr. 3 c), SPEC-348 Nr. 5, bei eingebundener
     * Identitätsverwaltung); eine andere Person gibt frei. Der Stand des Handelnden trägt Identität und Person
     * (SPEC-348 Nr. 4). Ein berechtigter zweiter Principal derselben Person darf die offene Anfrage ablehnen.
     */
    private fun approvalByTheSamePerson(subject: ReidentificationSubject) = with(Actors(subject)) {
        if (subject.fixture is ReidentificationUnboundAssignments) {
            val same = person(70)
            subject.fixture.assign(requester, IdentityAssignment.ACTIVE_PERSON, same)
            subject.fixture.assign(approver, IdentityAssignment.ACTIVE_PERSON, same)
            val unbound = request()
            decide(approver, unbound)
            oracle(status(unbound) == GrantStatus.APPROVED) { "Person vor der Einbindung verglichen" }
        }
        subject.fixture.bindIdentityManagement()
        if (subject.fixture is ReidentificationUnboundAssignments) {
            val bound = request()
            expectCode(ErrorCode.REIDENTIFICATION_DENIED, "dieselbe Person nach Einbindung") { decide(approver, bound) }
        }
        otherPersonsApprove()
        sameIdentityIsDenied()
        sameResponsibleOfTwoIdentitiesIsDenied()
        everyPersonOfTheRequesterCounts()
        conditionPrecedesTheComparison()
    }

    /** Anfordernder auf einer anderen `PERSON` und auf einer Dienstidentität mit anderem Verantwortlichen: gelingt. */
    private fun Actors.otherPersonsApprove() {
        val decider = seat("approver-a", APPROVE, IdentityAssignment.ACTIVE_PERSON, person(1))
        val askers = listOf(
            seat("requester-a1", REQUEST, IdentityAssignment.ACTIVE_PERSON, person(2)),
            seat("requester-a2", REQUEST, IdentityAssignment.ACTIVE_SERVICE, service(2, person(3))),
        )
        for (asker in askers) {
            val grantId = requestAs(asker.context, "cmd-${commands++}")
            val asked = subject.port.read(decider.context, grantId).requestedBy
            oracle(asked.identityId == asker.identity.id && asked.personId == asker.identity.personId) {
                "requestedBy trägt die Identität ${asked.identityId} und die Person ${asked.personId}, erwartet " +
                    "${asker.identity.id} und ${asker.identity.personId}"
            }
            decide(decider.context, grantId)
            val approved = subject.port.read(decider.context, grantId)
            oracle(approved.status == GrantStatus.APPROVED) {
                "APPROVE einer anderen Person ist ${approved.status}, erwartet APPROVED"
            }
            oracle(approved.approvedBy?.identityId == decider.identity.id) {
                "approvedBy trägt die Identität ${approved.approvedBy?.identityId}, erwartet ${decider.identity.id}"
            }
            oracle(approved.approvedBy?.personId == decider.identity.personId) {
                "approvedBy trägt die Person ${approved.approvedBy?.personId}, erwartet ${decider.identity.personId}"
            }
        }
    }

    /** Zwei Principals derselben `PERSON` dürfen ablehnen. Freigeben darf eine andere Person. */
    private fun Actors.sameIdentityIsDenied() {
        val shared = person(10)
        val asker = seat("requester-b", REQUEST, IdentityAssignment.ACTIVE_PERSON, shared)
        val decider = seat("approver-b", APPROVE, IdentityAssignment.ACTIVE_PERSON, shared)
        val grantId = requestAs(asker.context, "cmd-${commands++}")
        expectCode(ErrorCode.REIDENTIFICATION_DENIED, "APPROVE durch einen zweiten Principal derselben Person") {
            decide(decider.context, grantId)
        }
        oracle(stateOf(asker.context, grantId) == GrantStatus.REQUESTED) {
            "die abgewiesene Freigabe derselben Person ändert den Zustand"
        }
        decide(seat("approver-b2", APPROVE, IdentityAssignment.ACTIVE_PERSON, person(11)).context, grantId)
        oracle(stateOf(asker.context, grantId) == GrantStatus.APPROVED) {
            "APPROVE einer anderen Person nach der Abweisung gelingt nicht"
        }
        val pending = requestAs(asker.context, "cmd-${commands++}")
        decide(decider.context, pending, GrantDecision.REJECT)
        val rejected = subject.port.read(asker.context, pending)
        oracle(rejected.status == GrantStatus.REJECTED && rejected.approvedBy == null) {
            "REJECT durch einen berechtigten zweiten Principal derselben Person muss ablehnen"
        }
    }

    /** Dieselbe Person über zwei Identitäten: Anfordernder auf der Dienstidentität, Freigebender auf der Person. */
    private fun Actors.sameResponsibleOfTwoIdentitiesIsDenied() {
        val responsible = person(20)
        val asker = seat("requester-c", REQUEST, IdentityAssignment.ACTIVE_SERVICE, service(20, responsible))
        val decider = seat("approver-c", APPROVE, IdentityAssignment.ACTIVE_PERSON, responsible)
        val grantId = requestAs(asker.context, "cmd-${commands++}")
        expectCode(ErrorCode.REIDENTIFICATION_DENIED, "APPROVE durch den Verantwortlichen der Dienstidentität") {
            decide(decider.context, grantId)
        }
        oracle(stateOf(asker.context, grantId) == GrantStatus.REQUESTED) {
            "die abgewiesene Freigabe des Verantwortlichen ändert den Zustand"
        }
    }

    /**
     * Die Personen des Anfordernden (SPEC-348 Nr. 5): die beim Anfordern festgehaltene, die heutige der festgehaltenen
     * Identität und die heutige der heutigen Zuordnung. Der Anfordernde hält die Dienstidentität `S` (Verantwortlicher
     * `P1`), danach wechselt ihr Verantwortlicher zu `P2` und der Anfordernde zieht auf `P3`; ein Freigebender je
     * `P1`, `P2` und `P3` ist dieselbe Person, einer mit `P4` eine andere.
     */
    private fun Actors.everyPersonOfTheRequesterCounts() {
        val first = person(30)
        val second = person(31)
        val third = person(32)
        val dutyService = service(30, first)
        val asker = seat("requester-h", REQUEST, IdentityAssignment.ACTIVE_SERVICE, dutyService)
        val grantId = requestAs(asker.context, "cmd-${commands++}")
        seat("stand-in-h", REQUEST, IdentityAssignment.ACTIVE_SERVICE, AssignedIdentity(dutyService.id, second.id))
        subject.fixture.assign(asker.context, IdentityAssignment.ACTIVE_PERSON, third)
        val paths = listOf(
            "die beim Anfordern festgehaltene Person" to first,
            "die heutige Person der festgehaltenen Identität" to second,
            "die heutige Person der heutigen Zuordnung" to third,
        )
        for ((index, path) in paths.withIndex()) {
            val decider = seat("approver-h$index", APPROVE, IdentityAssignment.ACTIVE_PERSON, path.second)
            expectCode(ErrorCode.REIDENTIFICATION_DENIED, "APPROVE durch ${path.first}") {
                decide(decider.context, grantId)
            }
            oracle(stateOf(asker.context, grantId) == GrantStatus.REQUESTED) {
                "die Abweisung für ${path.first} ändert den Zustand"
            }
        }
        decide(seat("approver-h3", APPROVE, IdentityAssignment.ACTIVE_PERSON, person(33)).context, grantId)
        oracle(stateOf(asker.context, grantId) == GrantStatus.APPROVED) {
            "APPROVE einer Person ohne Überschneidung gelingt nicht"
        }
    }

    /** Erfüllt die Identität des Freigebenden die Bedingung nicht, ist das Ergebnis `ACCESS_DENIED`, nicht `DENIED`. */
    private fun Actors.conditionPrecedesTheComparison() {
        val responsible = person(40)
        val asker = seat("requester-g", REQUEST, IdentityAssignment.ACTIVE_SERVICE, service(40, responsible))
        val decider = seat("approver-g", APPROVE, IdentityAssignment.ACTIVE_SERVICE, service(41, responsible))
        val grantId = requestAs(asker.context, "cmd-${commands++}")
        expectCode(ErrorCode.ACCESS_DENIED, "APPROVE derselben Person mit aktiver Dienstidentität") {
            decide(decider.context, grantId)
        }
        oracle(stateOf(asker.context, grantId) == GrantStatus.REQUESTED) {
            "die Abweisung der nicht aktiven Identität ändert den Zustand"
        }
    }

    /**
     * Nennt der Sicherheitskontext eine Identität, die nicht die der Zuordnung ist, endet jede Operation mit
     * `IDENTITY_CONTEXT_MISMATCH` und ohne weitere Wirkung (SPEC-346 Nr. 3 b), e), f)): ohne eingebundene Verwaltung,
     * bei einem Principal ohne Zuordnung, mit der Identität eines anderen und mit einer anderen Identität derselben
     * Person; vor der Berechtigung, nach `NOT_INITIALIZED`. Die genannte gleich der zugeordneten Identität und keine
     * genannte gelingen.
     */
    private fun namedIdentityIsTheAssignedOne(subject: ReidentificationSubject) = with(Actors(subject)) {
        refusesWithoutBinding()
        subject.fixture.bindIdentityManagement()
        val mine = person(60)
        val his = person(61)
        subject.fixture.assign(requester, IdentityAssignment.ACTIVE_PERSON, mine)
        subject.fixture.assign(approver, IdentityAssignment.ACTIVE_PERSON, his)
        acceptsTheAssignedIdentity(mine, his)
        refusesAnotherIdentity(mine, his)
        val other = seat("context-control", REQUEST, IdentityAssignment.ACTIVE_PERSON, person(62)).identity
        for (assignment in listOf(IdentityAssignment.ABSENT_IN_TENANT, IdentityAssignment.INACTIVE_PERSON)) {
            comparesBeforeCheckingAssignedIdentity(mine, his, other, assignment)
        }
        requiresATenant(mine, his)
    }

    private fun Actors.comparesBeforeCheckingAssignedIdentity(
        mine: AssignedIdentity,
        his: AssignedIdentity,
        other: AssignedIdentity,
        assignment: IdentityAssignment,
    ) {
        val fixture = subject.fixture
        val pending = request()
        val approved = request().also { decide(approver, it) }
        val pendingBefore = subject.port.read(requester, pending)
        val approvedBefore = subject.port.read(requester, approved)
        fixture.assign(requester, assignment, mine)
        fixture.assign(approver, assignment, his)
        val commandId = "context-${commands++}"
        refusesAssignedIdentity(
            named(requester, other), named(approver, other), pending, approved, commandId,
            ErrorCode.IDENTITY_CONTEXT_MISMATCH,
        )
        refusesAssignedIdentity(
            named(requester, mine), named(approver, his), pending, approved, commandId, ErrorCode.ACCESS_DENIED,
        )
        refusesAssignedIdentity(requester, approver, pending, approved, commandId, ErrorCode.ACCESS_DENIED)
        fixture.assign(requester, IdentityAssignment.ACTIVE_PERSON, mine)
        fixture.assign(approver, IdentityAssignment.ACTIVE_PERSON, his)
        oracle(subject.port.read(requester, pending) == pendingBefore &&
            subject.port.read(requester, approved) == approvedBefore) { "$assignment veränderte eine Freigabe" }
        val recovered = requestAs(named(requester, mine), commandId, listOf("phone"))
        oracle(subject.port.read(requester, recovered).attributeIds == listOf("phone")) {
            "$assignment hat die Befehlskennung einer abgewiesenen Anforderung belegt"
        }
    }

    private fun Actors.refusesAssignedIdentity(
        asking: SecurityContext,
        deciding: SecurityContext,
        pending: UUID,
        approved: UUID,
        commandId: String,
        expected: ErrorCode,
    ) {
        expectCode(expected, "request bei der genannten Identität") { requestAs(asking, commandId) }
        expectCode(expected, "read bei der genannten Identität") { subject.port.read(asking, pending) }
        expectCode(expected, "decide bei der genannten Identität") { decide(deciding, pending) }
        expectCode(expected, "execute bei der genannten Identität") { execute(asking, approved) }
    }

    private fun Actors.requiresATenant(mine: AssignedIdentity, his: AssignedIdentity) {
        val pending = request()
        val approved = request().also { decide(approver, it) }
        val pendingBefore = subject.port.read(requester, pending)
        val approvedBefore = subject.port.read(requester, approved)
        val noTenant = named(requester, his).copy(tenantId = null)
        val deniedContext = noTenant.copy(permissions = emptySet())
        val noDecidingTenant = named(approver, mine).copy(tenantId = null)
        val commandId = "no-tenant-${commands++}"
        val expected = ErrorCode.TENANT_CONTEXT_MISSING
        val observations = subject.fixture as? ReidentificationIdentityObservations
        val lookups = observations?.identityLookupCount()
        expectCode(expected, "request ohne Mandanten und mit fremder Identität") { requestAs(noTenant, commandId) }
        expectCode(expected, "request ohne Mandanten und ohne Berechtigung") { requestAs(deniedContext, commandId) }
        expectCode(expected, "request ohne Mandanten und mit leerer Befehlskennung") { requestAs(noTenant, "") }
        expectCode(expected, "read ohne Mandanten") { subject.port.read(noTenant, pending) }
        expectCode(expected, "decide ohne Mandanten und mit leerer Befehlskennung") {
            subject.port.decide(noDecidingTenant, pending, GrantDecision.APPROVE, "")
        }
        expectCode(expected, "execute ohne Mandanten") { execute(noTenant, approved) }
        oracle(observations?.identityLookupCount() == lookups) {
            "ein Aufruf ohne Mandanten hat eine Principal-Zuordnung gelesen"
        }
        val recovered = requestAs(named(requester, mine), commandId, listOf("phone"))
        if (observations != null && lookups != null) {
            oracle(observations.identityLookupCount() > lookups) {
                "der gültige Kontrollaufruf hat keine beobachtbare Zuordnung gelesen"
            }
        }
        oracle(subject.port.read(requester, recovered).attributeIds == listOf("phone") &&
            subject.port.read(requester, pending) == pendingBefore &&
            subject.port.read(requester, approved) == approvedBefore) {
            "ein Aufruf ohne Mandanten belegt die Befehlskennung in A oder verändert eine Freigabe"
        }
    }

    /** Ohne eingebundene Verwaltung gibt es keine Identität: eine genannte ist `MISMATCH` (SPEC-346 Nr. 3 f). */
    private fun Actors.refusesWithoutBinding() {
        val pending = request()
        val approved = request().also { decide(approver, it) }
        val someone = person(50)
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISMATCH, "request mit genannter Identität ohne Einbindung") {
            requestAs(named(requester, someone), "mm-1")
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISMATCH, "read mit genannter Identität ohne Einbindung") {
            subject.port.read(named(requester, someone), pending)
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISMATCH, "decide mit genannter Identität ohne Einbindung") {
            decide(named(approver, someone), pending)
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISMATCH, "execute mit genannter Identität ohne Einbindung") {
            execute(named(requester, someone), approved)
        }
        oracle(status(pending) == GrantStatus.REQUESTED && status(approved) == GrantStatus.APPROVED) {
            "eine Abweisung wegen der genannten Identität ändert eine Freigabe"
        }
        requestAs(requester, "mm-1", listOf("phone"))
        oracle(execute(requester, approved).values.isNotEmpty()) { "execute nach der Abweisung liefert nichts" }
        decide(approver, pending)
        oracle(status(pending) == GrantStatus.APPROVED) { "decide nach der Abweisung gelingt nicht" }
    }

    /** Die genannte gleich der zugeordneten Identität gelingt an jeder Operation, auch bei einer Dienstidentität. */
    private fun Actors.acceptsTheAssignedIdentity(mine: AssignedIdentity, his: AssignedIdentity) {
        val ownRequester = named(requester, mine)
        val grantId = requestAs(ownRequester, "ok-1")
        oracle(subject.port.read(ownRequester, grantId).status == GrantStatus.REQUESTED) {
            "read mit der zugeordneten Identität liefert nicht die Freigabe"
        }
        decide(named(approver, his), grantId)
        oracle(status(grantId) == GrantStatus.APPROVED) { "decide mit der zugeordneten Identität gelingt nicht" }
        oracle(execute(ownRequester, grantId).values.isNotEmpty()) {
            "execute mit der zugeordneten Identität liefert nichts"
        }
        val duty = seat("svc-ok", REQUEST, IdentityAssignment.ACTIVE_SERVICE, service(60, mine))
        requestAs(named(duty.context, duty.identity), "ok-2")
    }

    /** Die Identität eines anderen, einer anderen Identität derselben Person und ohne Zuordnung: `MISMATCH`. */
    private fun Actors.refusesAnotherIdentity(mine: AssignedIdentity, his: AssignedIdentity) {
        val forRead = request()
        val forDecide = request()
        val forExecute = request().also { decide(approver, it) }
        val wrongRequester = named(requester, his)
        val mismatch = ErrorCode.IDENTITY_CONTEXT_MISMATCH
        expectCode(mismatch, "request mit der Identität eines anderen Principals") { requestAs(wrongRequester, "mm-2") }
        expectCode(mismatch, "read mit der Identität eines anderen Principals") {
            subject.port.read(wrongRequester, forRead)
        }
        expectCode(mismatch, "decide mit der Identität eines anderen Principals") {
            decide(named(approver, mine), forDecide)
        }
        expectCode(mismatch, "execute mit der Identität eines anderen Principals") {
            execute(wrongRequester, forExecute)
        }
        val outsider = subject.fixture.principal(tenantId, "outsider", emptySet())
        expectCode(mismatch, "request ohne Zuordnung und ohne Berechtigung") {
            requestAs(named(outsider, mine), "mm-3")
        }
        expectCode(mismatch, "decide ohne Zuordnung und ohne Berechtigung") { decide(named(outsider, mine), forDecide) }
        expectCode(mismatch, "read ohne Zuordnung und ohne Berechtigung") {
            subject.port.read(named(outsider, mine), forRead)
        }
        expectCode(mismatch, "execute ohne Zuordnung und ohne Berechtigung") {
            execute(named(outsider, mine), forExecute)
        }
        val duty = seat("svc-mm", REQUEST, IdentityAssignment.ACTIVE_SERVICE, service(61, mine))
        expectCode(mismatch, "request mit einer anderen Identität derselben Person") {
            requestAs(named(duty.context, mine), "mm-4")
        }
        subject.fixture.setReady(false)
        expectCode(ErrorCode.NOT_INITIALIZED, "request mit fremder Identität vor READY") {
            requestAs(wrongRequester, "mm-5")
        }
        expectCode(ErrorCode.NOT_INITIALIZED, "read mit fremder Identität vor READY") {
            subject.port.read(wrongRequester, forRead)
        }
        expectCode(ErrorCode.NOT_INITIALIZED, "decide mit fremder Identität vor READY") {
            decide(named(approver, mine), forDecide)
        }
        expectCode(ErrorCode.NOT_INITIALIZED, "execute mit fremder Identität vor READY") {
            execute(wrongRequester, forExecute)
        }
        subject.fixture.setReady(true)
        oracle(status(forDecide) == GrantStatus.REQUESTED && status(forExecute) == GrantStatus.APPROVED) {
            "eine Abweisung wegen der genannten Identität ändert eine Freigabe"
        }
        requestAs(requester, "mm-2", listOf("phone"))
        oracle(execute(requester, forExecute).values.isNotEmpty()) { "execute nach der Abweisung liefert nichts" }
        decide(approver, forDecide)
        oracle(status(forDecide) == GrantStatus.APPROVED) { "decide nach der Abweisung gelingt nicht" }
    }
}
