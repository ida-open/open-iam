package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentOriginKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleAssignmentPort
import io.github.pt9912.openiam.iam.api.RoleAssignmentView
import io.github.pt9912.openiam.iam.api.RoleDefinition
import java.time.Instant
import java.util.UUID

/** Aufbau der Szenarien von `RoleAssignmentPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class RoleAssignmentSubject(val port: RoleAssignmentPort, val fixture: AccessFixture, val work: IamBackgroundWorkPort)

private const val ASSIGN = "role.assign"
private const val REVOKE = "role.revoke"
private const val READ = "access.report.read"

/** Szenarien für den Driving Port `RoleAssignmentPort` (`portId` [PORT_ID]) nach SPEC-309, SPEC-314 und SPEC-315. */
object RoleAssignmentContract {
    const val PORT_ID = "role-assignment"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RoleAssignmentSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("ASG-SC-01", ::createsAssignments).partial(
                "ohne die Relation `role_assignment`, ohne die Übernahme der ersten Aktivierung, ohne die " +
                    "Person (`personId`) in `causes.actors`, ohne Audit, Ereignis und Provisionierungsaufträge der " +
                    "Zuweisung (SPEC-309 Nr. 3) und ohne die Zeitsteuerung (SPEC-315 Nr. 4 bis 7)",
            ),
            ContractCase("ASG-SC-02", ::refusesAssignments).partial(
                "ohne SOD_CONFLICT, OWN_ADVANTAGE_REJECTED und die Rechte eines Mehrnutzerziels (SPEC-309 Nr. 3 g) " +
                    "bis j), Nr. 8) und ohne eine noch nicht freigegebene Rolle (Nr. 3 c)): die Fixture stellt " +
                    "keinen offenen Vorschlag her; $CODE_NOT_LISTED",
            ),
            ContractCase("ASG-SC-03", ::revokes),
            ContractCase("ASG-SC-04", ::needsThePermission),
            ContractCase("ASG-SC-05", ::checksTheRevoke).partial(CODE_NOT_LISTED),
            ContractCase("ASG-SC-06", ::repeatsByCommandId).partial("ohne die Form der commandId (SPEC-443 Nr. 1)"),
            ContractCase("ASG-SC-07", ::listsInPages).partial(
                "ohne eine Zuweisung, deren validTo erreicht ist (SPEC-315 Nr. 6): die Uhr steht auf now",
            ),
            ContractCase("ASG-SC-08", AccessDueScenarios::assignment).partial(
                "ohne Restore, gesperrte Mandanten, gleichzeitige Aufrufe und Gruppen mit Rest; " +
                    "ohne Provisionierungsaufträge und den vollständigen Arbeitskatalog anderer IAM-Module",
            ),
        ),
    )

    private class Run(val subject: RoleAssignmentSubject) {
        val cast: Cast
        val fixture = subject.fixture
        var counter = 0

        init {
            fixture.reset()
            cast = Cast(fixture)
        }

        val caller = cast.proposer
        val target = cast.third
        val port = subject.port

        fun cmd() = "cmd-${++counter}"

        fun assigning(vararg more: String) = caller.context(ASSIGN, *more)

        fun role(
            name: String,
            approvalRequired: Boolean = false,
            kinds: List<IdentityKind> = listOf(IdentityKind.PERSON),
            maxDays: Int? = null,
        ) = fixture.role(
            RoleDefinition(name, "description", listOf("perm.a"), listOf(cast.other.actor), approvalRequired,
                listOf(ApprovalStage(ApprovalStageKind.OWNERS, 1, null)), kinds, maxDays, emptyMap()),
        ).roleId

        fun assign(role: UUID, from: Instant? = null, to: Instant? = null, who: UUID = target.identityId,
            ctx: SecurityContext = assigning(), commandId: String = cmd()) =
            port.assign(ctx, who, role, from, to, commandId)

        fun assignmentsOf(who: UUID = target.identityId) =
            port.assignments(caller.context(READ), who, null, null).items

        fun revoke(view: RoleAssignmentView, version: Long = view.version, commandId: String = cmd(),
            ctx: SecurityContext = caller.context(REVOKE)) =
            port.revoke(ctx, view.identityId, view.assignmentId, version, commandId)
    }

    /** SPEC-309 Nr. 1, 2 und 4, SPEC-315 Nr. 1: Ergebnis, Zustand, Herkunft `DIRECT`, Beginn. */
    private fun createsAssignments(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val role = run.role("plain")
        val view = run.assign(role)
        oracle(view.identityId == run.target.identityId && view.roleId == role &&
            view.state == AssignmentState.ACTIVE && view.validFrom == FIXED_NOW && view.validTo == null &&
            view.endReason == null) { "assign: $view" }
        oracle(view.origin.kind == AssignmentOriginKind.DIRECT && view.origin.principal == run.caller.actor &&
            view.origin.requestId == null && view.origin.packageId == null) {
            "origin der direkten Zuweisung: ${view.origin}"
        }
        checksTheCauses(run, view)
        val listed = run.assignmentsOf()
        oracle(listed.map { it.assignmentId } == listOf(view.assignmentId)) { "assignments: $listed" }
        val later = run.assign(run.role("later"), from = FIXED_NOW.plus(days(1)))
        oracle(later.state == AssignmentState.SCHEDULED && later.validFrom == FIXED_NOW.plus(days(1)) &&
            later.version == 1L) { "assign mit validFrom nach now: $later" }
        val past = run.assign(run.role("past"), from = FIXED_NOW.minus(days(1)))
        oracle(past.state == AssignmentState.ACTIVE && past.validFrom == FIXED_NOW.minus(days(1))) {
            "assign mit validFrom vor now: $past"
        }
        val timed = run.assign(run.role("timed"), to = FIXED_NOW.plus(days(1)))
        oracle(timed.validTo == FIXED_NOW.plus(days(1)) && timed.state == AssignmentState.ACTIVE) { "validTo: $timed" }
        assignsAgain(run, role)
    }

    /** SPEC-309 Nr. 1 d) und Nr. 4: `version` 1 bei der Anlage, `causes` die Zeile `COMMAND` mit dem Aufrufer. */
    private fun checksTheCauses(run: Run, view: RoleAssignmentView) {
        val causes = view.origin.causes
        val actor = causes.actors.singleOrNull()
        oracle(causes.origins == setOf(CauseOrigin.COMMAND) && !causes.unknown && actor != null &&
            actor.issuer == ISSUER && actor.principalId == run.caller.name &&
            actor.identityId == run.caller.identityId) { "causes der direkten Zuweisung: $causes" }
        oracle(view.version == 1L) { "version bei der Anlage: ${view.version}, erwartet 1" }
    }

    private fun assignsAgain(run: Run, role: UUID) {
        val fresh = UUID(0, 0x3000)
        run.fixture.identity(IdentitySeed(fresh, "person-9", everActive = false))
        val neverActive = run.assign(role, who = fresh)
        oracle(neverActive.state == AssignmentState.SCHEDULED) {
            "assign an eine Identität ohne everActive: $neverActive"
        }
        val again = run.assign(run.role("again"))
        run.revoke(again)
        val renewed = run.assign(again.roleId)
        oracle(renewed.assignmentId != again.assignmentId && renewed.state == AssignmentState.ACTIVE) {
            "assign nach dem Ende: $renewed"
        }
    }

    private fun refusesAssignments(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val plain = run.role("plain")
        val before = { run.assignmentsOf().size }
        fun refused(what: String, call: () -> Any?) {
            val count = before()
            expectRejected(what) { call() }
            oracle(before() == count) { "$what ändert die Zuweisungen" }
        }
        refused("assign einer Rolle mit approvalRequired") { run.assign(run.role("approval", approvalRequired = true)) }
        val service = UUID(0, 0x3001)
        run.fixture.identity(IdentitySeed(service, "person-8", IdentityKind.SERVICE))
        refused("assign an eine Identität einer nicht erlaubten Art") { run.assign(plain, who = service) }
        val left = UUID(0, 0x3002)
        run.fixture.identity(IdentitySeed(left, "person-7", assignable = false))
        refused("assign an eine nicht zuweisbare Identität") { run.assign(plain, who = left) }
        val first = run.assign(plain)
        refused("assign einer bestehenden Zuweisung") { run.assign(plain) }
        val later = run.role("later")
        run.assign(later, from = FIXED_NOW.plus(days(1)))
        refused("assign einer vorgemerkten Zuweisung") { run.assign(later) }
        run.revoke(first)
        run.assign(plain)
        refusesUnknownTargets(run)
        refusesSelfAssignment(run)
        refusesInvalidValidity(run)
    }

    /**
     * SPEC-309 Nr. 3 b) und c), SPEC-126: Eine Identität oder Rolle, die der Mandant nicht führt, auch die eines
     * anderen Mandanten, ist `OBJECT_NOT_FOUND`, ohne uneingeschränkte Leseberechtigung des Typs `ACCESS_DENIED`; die
     * Identität geht der Rolle voraus, auch wenn beide unbekannt sind.
     */
    private fun refusesUnknownTargets(run: Run) {
        val plain = run.role("known")
        val count = run.assignmentsOf().size
        val readsBoth = run.assigning("role.read", "object.read")
        val notFound = ErrorCode.OBJECT_NOT_FOUND
        val denied = ErrorCode.ACCESS_DENIED
        expectCode(notFound, "assign einer unbekannten Rolle") { run.assign(uuid(0x777), ctx = readsBoth) }
        expectCode(denied, "assign einer unbekannten Rolle ohne role.read") {
            run.assign(uuid(0x777), ctx = run.assigning("object.read"))
        }
        expectCode(notFound, "assign an eine unbekannte Identität") {
            run.assign(plain, who = uuid(0x778), ctx = readsBoth)
        }
        expectCode(denied, "assign an eine unbekannte Identität ohne object.read") {
            run.assign(plain, who = uuid(0x778), ctx = run.assigning("role.read"))
        }
        expectCode(denied, "assign mit unbekannter Rolle und Identität, nur role.read") {
            run.assign(uuid(0x777), who = uuid(0x778), ctx = run.assigning("role.read"))
        }
        expectCode(notFound, "assign mit unbekannter Rolle und Identität, nur object.read") {
            run.assign(uuid(0x777), who = uuid(0x778), ctx = run.assigning("object.read"))
        }
        fun inB(vararg permissions: String) = run.caller.context(ASSIGN, *permissions, tenant = TENANT_B)
        expectCode(notFound, "assign einer Identität des Mandanten A im Mandanten B") {
            run.assign(plain, ctx = inB("role.read", "object.read"))
        }
        expectCode(denied, "assign einer Identität des Mandanten A im Mandanten B ohne object.read") {
            run.assign(plain, ctx = inB("role.read"))
        }
        oracle(run.assignmentsOf().size == count) { "die Abweisungen ändern die Zuweisungen" }
    }

    private fun refusesSelfAssignment(run: Run) {
        val plain = run.role("self-plain")
        val approval = run.role("self-approval", approvalRequired = true)
        val own = mapOf("die eigene Identität" to run.caller.identityId,
            "eine andere Identität der eigenen Person" to run.cast.sameAsProposer.identityId)
        for ((label, identity) in own) {
            expectCode(ErrorCode.FOUR_EYES_VIOLATION, "assign an $label") { run.assign(plain, who = identity) }
            expectCode(ErrorCode.FOUR_EYES_VIOLATION, "assign einer Rolle mit approvalRequired an $label") {
                run.assign(approval, who = identity)
            }
        }
        oracle(run.assignmentsOf(run.caller.identityId).isEmpty()) { "Selbstzuweisung ändert die Zuweisungen" }
        val other = run.assign(plain, who = run.cast.approver.identityId)
        oracle(other.state == AssignmentState.ACTIVE) { "assign an eine andere Person: $other" }
    }

    private fun refusesInvalidValidity(run: Run) {
        val plain = { run.role("v-${run.counter++}") }
        val from = FIXED_NOW.plus(days(1))
        val past = FIXED_NOW.minus(days(1))
        expectRejected("validTo gleich validFrom") { run.assign(plain(), from = from, to = from) }
        expectRejected("validTo vor validFrom") { run.assign(plain(), from = from, to = from.minusSeconds(1)) }
        expectRejected("validTo gleich now bei validFrom vor now") { run.assign(plain(), from = past, to = FIXED_NOW) }
        expectRejected("validTo vor now bei validFrom vor now") {
            run.assign(plain(), from = past, to = FIXED_NOW.minusSeconds(1))
        }
        val minimal = run.assign(plain(), from = from, to = from.plusSeconds(1))
        oracle(minimal.validTo == from.plusSeconds(1)) { "validTo eine Sekunde nach validFrom: $minimal" }
        val current = run.assign(plain(), from = past, to = FIXED_NOW.plusSeconds(1))
        oracle(current.state == AssignmentState.ACTIVE) { "validTo eine Sekunde nach now: $current" }
        val limited = { run.role("m-${run.counter++}", maxDays = 2) }
        expectRejected("Rolle mit Höchstdauer ohne validTo") { run.assign(limited()) }
        expectRejected("validTo über der Höchstdauer ab now") {
            run.assign(limited(), to = FIXED_NOW.plus(days(2)).plusSeconds(1))
        }
        val exact = run.assign(limited(), to = FIXED_NOW.plus(days(2)))
        oracle(exact.validTo == FIXED_NOW.plus(days(2))) { "validTo genau an der Höchstdauer: $exact" }
        expectRejected("validTo über der Höchstdauer ab validFrom") {
            run.assign(limited(), from = from, to = from.plus(days(2)).plusSeconds(1))
        }
        val shifted = run.assign(limited(), from = from, to = from.plus(days(2)))
        oracle(shifted.validTo == from.plus(days(2))) { "Höchstdauer ab validFrom: $shifted" }
    }

    /** SPEC-309 Nr. 5: der Entzug beendet genau diese Zuweisung mit `REVOKED`. */
    private fun revokes(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val keep = run.assign(run.role("keep"))
        val active = run.assign(run.role("active"))
        val peer = run.assign(active.roleId, who = run.cast.approver.identityId)
        val scheduled = run.assign(run.role("scheduled"), from = FIXED_NOW.plus(days(1)))
        for (view in listOf(active, scheduled)) {
            val ended = run.revoke(view)
            oracle(ended.assignmentId == view.assignmentId && ended.state == AssignmentState.ENDED &&
                ended.endReason == AssignmentEndReason.REVOKED && ended.version == view.version + 1) {
                "revoke von ${view.state}: $ended"
            }
        }
        val states = run.assignmentsOf().associate { it.assignmentId to it.state }
        oracle(states[keep.assignmentId] == AssignmentState.ACTIVE) {
            "revoke beendet die Zuweisung einer anderen Rolle"
        }
        oracle(active.assignmentId !in states && scheduled.assignmentId !in states) {
            "assignments nach revoke führt beendete Zuweisungen: $states"
        }
        oracle(run.assignmentsOf(peer.identityId).single().state == AssignmentState.ACTIVE) {
            "revoke beendet die Zuweisung derselben Rolle bei einer anderen Identität"
        }
    }

    /** SPEC-314 Nr. 2: `assign`, `revoke` und `assignments` verlangen ihre Berechtigung vor Existenz und Eingaben. */
    private fun needsThePermission(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val role = run.role("plain")
        val assigned = run.assign(role)
        val denied = ErrorCode.ACCESS_DENIED
        val without = { permission: String ->
            run.caller.context(*listOf(ASSIGN, REVOKE, READ).minus(permission).toTypedArray())
        }
        expectCode(denied, "assign ohne role.assign") {
            run.assign(run.role("other"), ctx = without(ASSIGN))
        }
        expectCode(denied, "assign ohne role.assign mit unbekannter Rolle") {
            run.assign(uuid(0x777), ctx = without(ASSIGN))
        }
        expectCode(denied, "revoke ohne role.revoke") { run.revoke(assigned, ctx = without(REVOKE)) }
        expectCode(denied, "revoke einer unbekannten Zuweisung ohne role.revoke") {
            run.port.revoke(without(REVOKE), run.target.identityId, uuid(0x779), 1, run.cmd())
        }
        expectCode(denied, "assignments einer unbekannten Identität ohne access.report.read") {
            run.port.assignments(without(READ), uuid(0x778), null, null)
        }
        expectCode(denied, "assignments ohne access.report.read") {
            run.port.assignments(without(READ), run.target.identityId, null, null)
        }
        oracle(run.assignmentsOf().single().state == AssignmentState.ACTIVE) {
            "die Abweisungen ändern die Zuweisungen"
        }
        val ended = run.revoke(assigned)
        oracle(ended.state == AssignmentState.ENDED) { "revoke nach den Abweisungen: $ended" }
    }

    /** SPEC-309 Nr. 5: ohne Zuweisung in `SCHEDULED` oder `ACTIVE` und bei falscher Version keine Wirkung. */
    private fun checksTheRevoke(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val first = run.assign(run.role("first"))
        val second = run.assign(run.role("second"), who = run.cast.approver.identityId)
        expectRejected("revoke mit falscher Version") { run.revoke(first, version = first.version + 1) }
        expectRejected("revoke einer unbekannten Zuweisung") {
            run.port.revoke(run.caller.context(REVOKE), run.target.identityId, uuid(0x779), 1, run.cmd())
        }
        expectRejected("revoke mit der Zuweisung einer anderen Identität") {
            run.port.revoke(run.caller.context(REVOKE), run.target.identityId, second.assignmentId, second.version,
                run.cmd())
        }
        oracle(run.assignmentsOf().single().state == AssignmentState.ACTIVE) { "die Abweisungen ändern die Zuweisung" }
        val ended = run.revoke(first)
        expectRejected("revoke einer beendeten Zuweisung") { run.revoke(first, version = ended.version) }
        oracle(run.assignmentsOf(run.cast.approver.identityId).single().state == AssignmentState.ACTIVE) {
            "revoke wirkt auf die Zuweisung einer anderen Identität"
        }
    }

    /** SPEC-443 Nr. 2 bis 4: Wiederholung liefert das erste Ergebnis, anderer Inhalt ist `COMMAND_ID_CONFLICT`. */
    private fun repeatsByCommandId(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val role = run.role("plain")
        val first = run.assign(role, commandId = "dup")
        val again = run.assign(role, commandId = "dup")
        oracle(again == first) { "Wiederholung von assign: $again, erwartet $first" }
        oracle(run.assignmentsOf().size == 1) { "Wiederholung von assign legt eine zweite Zuweisung an" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "assign mit anderem Inhalt") {
            run.assign(role, to = FIXED_NOW.plus(days(1)), commandId = "dup")
        }
        val another = run.assign(run.role("another"), ctx = run.cast.other.context(ASSIGN), commandId = "dup")
        oracle(another.roleId != role) { "dieselbe commandId eines anderen Principals ist unabhängig" }
        val peer = run.assign(run.role("peer"))
        val peerEnded = run.revoke(peer, commandId = "dup")
        oracle(peerEnded.state == AssignmentState.ENDED) { "dieselbe commandId einer anderen Operation: $peerEnded" }
        val ended = run.revoke(first, commandId = "end")
        val replay = run.revoke(first, commandId = "end")
        oracle(replay == ended) { "Wiederholung von revoke: $replay, erwartet $ended" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "revoke mit anderer Version") {
            run.revoke(first, version = first.version + 5, commandId = "end")
        }
    }

    /**
     * SPEC-314 Nr. 2 und Nr. 8 e): nicht beendete Zuweisungen, `SCHEDULED` und `ACTIVE`, aufsteigend nach
     * `assignmentId`, seitenweise, nur die Identität, nur der Mandant; `limit` nach SPEC-288. Eine unbekannte Identität
     * ist abgewiesen, eine bekannte ohne Zuweisung liefert eine leere Seite.
     */
    private fun listsInPages(subject: RoleAssignmentSubject) {
        val run = Run(subject)
        val ids = (listOf("a", "b", "c").map { run.assign(run.role(it)).assignmentId } +
            run.assign(run.role("e"), from = FIXED_NOW.plus(days(1))).assignmentId)
            .sortedWith(UNSIGNED_ID_ORDER)
        run.revoke(run.assign(run.role("gone")))
        run.assign(run.role("d"), who = run.cast.approver.identityId)
        val reader = run.caller.context(READ)
        val all = run.port.assignments(reader, run.target.identityId, null, null)
        oracle(all.items.map { it.assignmentId } == ids && all.nextCursor == null) { "assignments: $all" }
        val head = run.port.assignments(reader, run.target.identityId, null, 3)
        oracle(head.items.map { it.assignmentId } == ids.take(3) && head.nextCursor != null) { "erste Seite: $head" }
        val tail = run.port.assignments(reader, run.target.identityId, head.nextCursor, 3)
        oracle(tail.items.map { it.assignmentId } == ids.drop(3) && tail.nextCursor == null) { "zweite Seite: $tail" }
        oracle(run.port.assignments(reader, run.target.identityId, null, ids.size).nextCursor == null) {
            "nextCursor bei genau limit Einträgen"
        }
        listsOnlyKnownIdentities(run)
        checksTheLimitOrder(run)
        repeat(DEFAULT_LIMIT - ids.size + 1) { run.assign(run.role("more-$it")) }
        checksTheLimit("assignments", DEFAULT_LIMIT + 1) { limit ->
            val page = run.port.assignments(reader, run.target.identityId, null, limit)
            page.items.size to (page.nextCursor != null)
        }
    }

    /** SPEC-314 Nr. 2, SPEC-313 Nr. 1, SPEC-126: wie beim Bericht entscheidet allein `access.report.read`. */
    private fun listsOnlyKnownIdentities(run: Run) {
        val reading = run.caller.context(READ)
        val withoutRead = run.caller.context(ASSIGN, REVOKE, "object.read", "role.read")
        val notFound = ErrorCode.OBJECT_NOT_FOUND
        val denied = ErrorCode.ACCESS_DENIED
        expectCode(notFound, "assignments einer unbekannten Identität") {
            run.port.assignments(reading, uuid(0x778), null, null)
        }
        expectCode(denied, "assignments einer unbekannten Identität ohne access.report.read") {
            run.port.assignments(withoutRead, uuid(0x778), null, null)
        }
        expectCode(notFound, "assignments im Mandanten B") {
            run.port.assignments(run.caller.context(READ, tenant = TENANT_B), run.target.identityId, null, null)
        }
        expectCode(denied, "assignments im Mandanten B ohne access.report.read") {
            run.port.assignments(
                run.caller.context(ASSIGN, "object.read", tenant = TENANT_B), run.target.identityId, null, null,
            )
        }
        val none = run.port.assignments(reading, run.cast.other.identityId, null, null)
        oracle(none.items.isEmpty() && none.nextCursor == null) { "assignments einer Identität ohne Zuweisung: $none" }
    }

    /** SPEC-314 Nr. 8 e): `limit` außerhalb nach der Berechtigung und vor der Existenz der Identität. */
    private fun checksTheLimitOrder(run: Run) {
        val withoutRead = run.caller.context(ASSIGN, REVOKE)
        expectCode(ErrorCode.ACCESS_DENIED, "assignments mit limit 0 ohne access.report.read") {
            run.port.assignments(withoutRead, run.target.identityId, null, 0)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "assignments einer unbekannten Identität mit limit 0") {
            run.port.assignments(run.caller.context(READ), uuid(0x778), null, 0)
        }
    }
}
