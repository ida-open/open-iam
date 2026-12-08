package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.DeputyPort
import io.github.pt9912.openiam.iam.api.DeputyshipAppointedAs
import io.github.pt9912.openiam.iam.api.DeputyshipEndReason
import io.github.pt9912.openiam.iam.api.DeputyshipState
import io.github.pt9912.openiam.iam.api.DeputyshipView
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.time.Instant
import java.util.UUID

/** Aufbau der Szenarien von `DeputyPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class DeputySubject(
    val port: DeputyPort,
    val fixture: GovernanceChangeFixture,
    val work: IamBackgroundWorkPort,
)

private const val APPOINT = "deputy.appoint"
private const val END = "deputy.end"
private const val READ = "deputy.read"
private const val OBJECT_READ = "object.read"

private const val NO_CODE = "ohne die Codes der Abweisung (DEPUTYSHIP_INVALID, DEPUTYSHIP_CONFLICT, " +
    "DEPUTYSHIP_STATE_INVALID, SELF_APPOINTMENT_REJECTED), die ErrorCode nicht führt"

/** Szenarien für den Driving Port `DeputyPort` (`portId` [PORT_ID]) nach SPEC-412 und SPEC-314. */
object DeputyContract {
    const val PORT_ID = "deputy"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> DeputySubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("DEP-SC-01", ::appointsBySelf).partial(
                "ohne Audit (DEPUTYSHIP_CHANGE), Ereignis und die assignmentRevision (SPEC-412 Nr. 7, 8)",
            ),
            ContractCase("DEP-SC-02", ::needsTheStanding).partial(
                "ohne SECURITY_HOLD, TEMPORARY_ABSENCE und PLANNED der Vorgesetzten; eine Vorgesetzte mit LEFT " +
                    "trifft hier auch die Bedingung, bei end prüft sie DEP-SC-07 (SPEC-337 Nr. 5)",
            ),
            ContractCase("DEP-SC-03", ::checksTheOrder).partial(
                "ohne fälligen Austritt (SPEC-348 Nr. 2)",
            ),
            ContractCase("DEP-SC-04", ::refusesSelfAppointment).partial(
                "$NO_CODE; ohne die Reihenfolge gegen Eingaben (SPEC-412 Nr. 3 a))",
            ),
            ContractCase("DEP-SC-05", ::checksTheInput).partial(
                "$NO_CODE; ohne DELETED, fälligen Austritt, Höchstdauer ungleich 90 Tage, die Art der " +
                    "vertretenen Identität und die Wirkung vor dem Commit (SPEC-412 Nr. 3 b))",
            ),
            ContractCase("DEP-SC-06", ::refusesOverlaps).partial(NO_CODE),
            ContractCase("DEP-SC-07", ::ends).partial(
                "$NO_CODE; ohne Audit und Ereignis",
            ),
            ContractCase("DEP-SC-08", ::readsAndLists),
            ContractCase("DEP-SC-09", ::repeatsByCommandId),
            ContractCase("DEP-SC-10", ::expires).partial("ohne Wirksamkeit bei der Entscheidung und Gruppengröße"),
            ContractCase("DEP-SC-11", ::lifecycleEnds).partial("ohne Löschung, CHANGE_REASON und PLANNED"),
            ContractCase("DEP-SC-12", ::managerChangeEnds).partial("ohne Entfernen und Austritt der Vorgesetzten"),
            ContractCase("DEP-SC-13", ::recordsChanges).partial(
                "ohne abgewiesene Versuche, Nebenläufigkeit und assignmentRevision",
            ),
        ),
    )

    private class Run(subject: DeputySubject) {
        val fixture = subject.fixture
        val port = subject.port
        val work = subject.work
        val cast: Cast
        var counter = 0
        private var fresh = 0

        init {
            fixture.reset()
            cast = Cast(fixture, aliasesShareIdentity = true)
        }

        /** Die vertretene Person, die vertretende, die Vorgesetzte der vertretenen und eine Person ohne Stellung. */
        val represented = cast.proposer
        val deputy = cast.approver
        val manager = cast.third
        val bystander = cast.other

        fun cmd() = "cmd-${++counter}"

        /** Eine Person mit eigener Identität, ohne Beziehung zu den übrigen. */
        fun person(kind: IdentityKind = IdentityKind.PERSON): Member {
            val n = ++fresh
            return cast.member("fresh-$n", "person-fresh-$n", kind)
        }

        fun appoint(
            who: Member = represented,
            on: UUID = represented.identityId,
            by: UUID = deputy.identityId,
            from: Instant? = null,
            to: Instant = FIXED_NOW.plus(days(10)),
            commandId: String = cmd(),
            ctx: SecurityContext = who.context(APPOINT),
        ) = port.appoint(ctx, on, by, from, to, commandId)

        fun end(
            view: DeputyshipView,
            who: Member = represented,
            version: Long = view.version,
            commandId: String = cmd(),
            ctx: SecurityContext = who.context(),
        ) = port.end(ctx, view.deputyshipId, version, commandId)

        fun get(id: UUID, who: Member = represented, vararg permissions: String) =
            port.get(who.context(*permissions), id)

        fun page(identity: UUID, who: Member = represented, cursor: String? = null, limit: Int? = null) =
            port.list(who.context(), identity, cursor, limit)

        fun count(who: Member = represented) = page(who.identityId, who).items.size

        /** Die Abweisung ändert die Vertretungen der Identität von [who] nicht. */
        fun refused(what: String, who: Member = represented, call: () -> Any?) {
            val before = page(who.identityId, who).items
            expectRejected(what) { call() }
            oracle(page(who.identityId, who).items == before) { "$what ändert die Vertretungen" }
        }
    }

    /** SPEC-412 Nr. 1 und 3: die vertretene Person legt fest; Datensatz, Beginn, Gültigkeit, `appointedBy`. */
    private fun appointsBySelf(subject: DeputySubject) {
        val run = Run(subject)
        val to = FIXED_NOW.plus(days(10))
        val view = run.appoint(to = to)
        oracle(view.representedIdentityId == run.represented.identityId &&
            view.deputyIdentityId == run.deputy.identityId && view.validFrom == FIXED_NOW && view.validTo == to) {
            "appoint: $view"
        }
        oracle(view.state == DeputyshipState.ACTIVE && view.appointedAs == DeputyshipAppointedAs.SELF &&
            view.appointedAt == FIXED_NOW && view.version == 1L &&
            view.endReason == null && view.endedBy == null && view.endedAt == null) {
            "Zustand nach appoint: $view"
        }
        val by = view.appointedBy
        oracle(by.issuer == ISSUER && by.principalId == run.represented.name &&
            by.identityId == run.represented.identityId && by.personId != null) { "appointedBy: $by" }
        oracle(run.get(view.deputyshipId) == view) { "get nach appoint: ${run.get(view.deputyshipId)}" }
        val from = FIXED_NOW.plus(days(20))
        val later = run.appoint(from = from, to = from.plus(days(5)), by = run.manager.identityId)
        oracle(later.validFrom == from && later.validTo == from.plus(days(5)) &&
            later.state == DeputyshipState.ACTIVE) { "appoint mit validFrom: $later" }
        oracle(run.page(run.represented.identityId).items.map { it.deputyshipId }.toSet() ==
            setOf(view.deputyshipId, later.deputyshipId)) { "list nach appoint" }
    }

    /** SPEC-412 Nr. 3: die vertretene Person oder ihre wirksame Vorgesetzte; jeder andere `ACCESS_DENIED`. */
    private fun needsTheStanding(subject: DeputySubject) {
        val run = Run(subject)
        val denied = ErrorCode.ACCESS_DENIED
        expectCode(denied, "appoint der Vorgesetzten ohne Vorgesetztenverhältnis") {
            run.appoint(who = run.manager)
        }
        run.fixture.manager(run.represented.identityId, run.manager.identityId)
        expectCode(denied, "appoint durch eine Person ohne Stellung") { run.appoint(who = run.bystander) }
        expectCode(denied, "appoint durch die vertretende Person") {
            run.appoint(who = run.deputy, by = run.manager.identityId)
        }
        expectCode(denied, "appoint der Vorgesetzten einer anderen Person") {
            run.appoint(who = run.manager, on = run.bystander.identityId)
        }
        oracle(run.count() == 0) { "die Abweisungen ändern die Vertretungen" }
        val view = run.appoint(who = run.manager)
        oracle(view.appointedAs == DeputyshipAppointedAs.MANAGER && view.representedIdentityId ==
            run.represented.identityId) { "appoint durch die Vorgesetzte: $view" }
        val by = view.appointedBy
        oracle(by.principalId == run.manager.name && by.identityId == run.manager.identityId) {
            "appointedBy der Vorgesetzten: $by"
        }
        run.fixture.manager(run.represented.identityId, run.bystander.identityId)
        expectCode(denied, "appoint einer früheren Vorgesetzten") {
            run.appoint(who = run.manager, by = run.bystander.identityId, from = FIXED_NOW.plus(days(30)),
                to = FIXED_NOW.plus(days(35)))
        }
        val current = run.appoint(who = run.bystander, by = run.deputy.identityId, from = FIXED_NOW.plus(days(30)),
            to = FIXED_NOW.plus(days(35)))
        oracle(current.appointedAs == DeputyshipAppointedAs.MANAGER) { "appoint der neuen Vorgesetzten: $current" }
    }

    /** SPEC-412 Nr. 3: Berechtigung, Existenz, Bedingung (SPEC-348 Nr. 2) in dieser Reihenfolge. */
    private fun checksTheOrder(subject: DeputySubject) {
        val run = Run(subject)
        val denied = ErrorCode.ACCESS_DENIED
        val without = run.represented.context(END, READ, OBJECT_READ)
        expectCode(denied, "appoint ohne deputy.appoint") { run.appoint(ctx = without) }
        expectCode(denied, "appoint einer unbekannten vertretenen Identität ohne deputy.appoint") {
            run.appoint(on = uuid(0x777), ctx = without)
        }
        expectCode(denied, "appoint einer unbekannten vertretenden Identität ohne deputy.appoint") {
            run.appoint(by = uuid(0x778), ctx = without)
        }
        val fullRead = run.represented.context(APPOINT, OBJECT_READ)
        val missing = ErrorCode.OBJECT_NOT_FOUND
        val unknownRepresented = uuid(0x777)
        val unknownDeputy = uuid(0x778)
        expectCode(denied, "appoint einer unbekannten vertretenen Identität ohne Leserecht") {
            run.appoint(on = unknownRepresented)
        }
        expectCode(denied, "appoint einer unbekannten vertretenden Identität ohne Leserecht") {
            run.appoint(by = unknownDeputy)
        }
        expectCode(missing, "appoint einer unbekannten vertretenen Identität mit Leserecht") {
            run.appoint(on = unknownRepresented, ctx = fullRead)
        }
        expectCode(missing, "appoint einer unbekannten vertretenden Identität mit Leserecht") {
            run.appoint(by = unknownDeputy, ctx = fullRead)
        }
        refusesUnknownPartyWithObjectRead(run, unknownRepresented, unknownDeputy)
        val nobody = run.cast.stranger.context(APPOINT, OBJECT_READ, identified = false)
        expectCode(missing, "appoint einer unbekannten Identität ohne Identität des Principals") {
            run.appoint(on = unknownRepresented, ctx = nobody)
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "appoint ohne Identität des Principals") {
            run.appoint(ctx = nobody)
        }
        expectCode(denied, "appoint ohne deputy.appoint und ohne Identität des Principals") {
            run.appoint(ctx = run.cast.stranger.context(END, READ, identified = false))
        }
        val left = run.person()
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        expectCode(denied, "appoint durch eine Identität in DISABLED mit LEFT") {
            run.appoint(who = left, on = left.identityId)
        }
        val never = run.person()
        run.fixture.identity(IdentitySeed(never.identityId, never.person, everActive = false))
        expectCode(denied, "appoint durch eine Identität, die nie ACTIVE war") {
            run.appoint(who = never, on = never.identityId)
        }
        val service = run.person(IdentityKind.SERVICE)
        expectCode(denied, "appoint durch eine Identität der Art SERVICE") {
            run.appoint(who = service, on = service.identityId)
        }
        oracle(run.count() == 0) { "die Abweisungen ändern die Vertretungen" }
        val view = run.appoint()
        oracle(view.state == DeputyshipState.ACTIVE) { "appoint nach den Abweisungen: $view" }
    }

    /** SPEC-412 Nr. 3 a): die vertretende Identität gehört nicht zur Person des Festlegenden. */
    private fun refusesSelfAppointment(subject: DeputySubject) {
        val run = Run(subject)
        run.refused("appoint der eigenen Identität als vertretende") {
            run.appoint(by = run.represented.identityId)
        }
        run.fixture.manager(run.represented.identityId, run.manager.identityId)
        run.refused("appoint der Vorgesetzten mit ihrer eigenen Identität als vertretende") {
            run.appoint(who = run.manager, by = run.manager.identityId)
        }
        val view = run.appoint(who = run.manager, by = run.deputy.identityId)
        oracle(view.deputyIdentityId == run.deputy.identityId) { "appoint der Vorgesetzten mit einer anderen Person" }
    }

    /** SPEC-412 Nr. 3 b), SPEC-433: Art, Zustand, `validTo`, Höchstdauer; je Eingabe auf der Grenze. */
    private fun checksTheInput(subject: DeputySubject) {
        val run = Run(subject)
        val max = days(90)
        fun accepts(label: String, from: Instant?, to: Instant, vararg members: Member): DeputyshipView {
            val rep = members.getOrNull(0) ?: run.person()
            val dep = members.getOrNull(1) ?: run.person()
            return run.appoint(who = rep, on = rep.identityId, by = dep.identityId, from = from, to = to)
                .also { oracle(it.validTo == to && it.state == DeputyshipState.ACTIVE) { "$label: $it" } }
        }
        fun refuses(label: String, from: Instant?, to: Instant) {
            val rep = run.person()
            val dep = run.person()
            expectRejected(label) {
                run.appoint(who = rep, on = rep.identityId, by = dep.identityId, from = from, to = to)
            }
            oracle(run.count(rep) == 0) { "$label ändert die Vertretungen" }
        }
        accepts("validTo eine Sekunde nach now", null, FIXED_NOW.plusSeconds(1))
        val earlier = FIXED_NOW.minus(days(1))
        val backdated = accepts("gültiger Beginn vor now", earlier, FIXED_NOW.plus(days(1)))
        oracle(backdated.validFrom == earlier && backdated.appointedAt == FIXED_NOW) {
            "der rückdatierte Beginn ändert den Zeitpunkt der Festlegung nicht: $backdated"
        }
        refuses("validTo gleich now", null, FIXED_NOW)
        refuses("validTo eine Sekunde vor now", null, FIXED_NOW.minusSeconds(1))
        refuses("validTo gleich now bei validFrom vor now", FIXED_NOW.minus(days(1)), FIXED_NOW)
        refuses("validTo vor now bei validFrom vor now", FIXED_NOW.minus(days(1)), FIXED_NOW.minusSeconds(1))
        val from = FIXED_NOW.plus(days(1))
        accepts("validTo eine Sekunde nach validFrom", from, from.plusSeconds(1))
        refuses("validTo gleich validFrom", from, from)
        refuses("validTo eine Sekunde vor validFrom", from, from.minusSeconds(1))
        accepts("Höchstdauer ab now", null, FIXED_NOW.plus(max))
        refuses("Höchstdauer ab now um eine Sekunde überschritten", null, FIXED_NOW.plus(max).plusSeconds(1))
        accepts("Höchstdauer ab validFrom", from, from.plus(max))
        refuses("Höchstdauer ab validFrom um eine Sekunde überschritten", from, from.plus(max).plusSeconds(1))
        val service = run.person(IdentityKind.SERVICE)
        val rep = run.person()
        run.refused("appoint mit einer vertretenden Identität der Art SERVICE", rep) {
            run.appoint(who = rep, on = rep.identityId, by = service.identityId)
        }
        val left = run.person()
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        expectRejected("appoint mit einer vertretenden Identität in DISABLED mit LEFT") {
            run.appoint(who = rep, on = rep.identityId, by = left.identityId)
        }
        checksTheInputOfManager(run)
    }

    /** Die Eingaben, die allein die Vorgesetzte treffen kann: dieselbe Identität, vertretene Identität mit LEFT. */
    private fun checksTheInputOfManager(run: Run) {
        val boss = run.person()
        val staff = run.person()
        run.fixture.manager(staff.identityId, boss.identityId)
        run.refused("appoint der Vorgesetzten mit derselben vertretenen und vertretenden Identität") {
            run.appoint(who = boss, on = staff.identityId, by = staff.identityId)
        }
        oracle(run.count(staff) == 0) { "appoint mit derselben Identität ändert die Vertretungen" }
        val gone = run.person()
        run.fixture.identity(IdentitySeed(gone.identityId, gone.person, assignable = false))
        run.fixture.manager(gone.identityId, boss.identityId)
        expectRejected("appoint der Vorgesetzten für eine vertretene Identität in DISABLED mit LEFT") {
            run.appoint(who = boss, on = gone.identityId, by = run.deputy.identityId)
        }
        oracle(run.count(gone) == 0) { "appoint für eine Identität mit LEFT ändert die Vertretungen" }
        val view = run.appoint(who = boss, on = staff.identityId, by = run.deputy.identityId)
        oracle(view.appointedAs == DeputyshipAppointedAs.MANAGER) { "appoint der Vorgesetzten: $view" }
    }

    /** SPEC-412 Nr. 3 c): je vertretener Identität überschneiden sich die Gültigkeiten `[validFrom, validTo)` nicht. */
    private fun refusesOverlaps(subject: DeputySubject) {
        val run = Run(subject)
        fun at(first: Long, last: Long) = FIXED_NOW.plus(days(first)) to FIXED_NOW.plus(days(last))
        val (from, to) = at(1, 5)
        val base = run.appoint(from = from, to = to)
        for ((label, window) in mapOf("überschneidend" to at(4, 8), "enthalten" to at(2, 3), "umfassend" to at(0, 9),
            "gleich" to at(1, 5), "um eine Sekunde" to (to.minusSeconds(1) to to.plus(days(1))))) {
            run.refused("appoint $label zur bestehenden Vertretung") {
                run.appoint(by = run.manager.identityId, from = window.first, to = window.second)
            }
            run.refused("appoint $label zur bestehenden Vertretung mit derselben vertretenden Identität") {
                run.appoint(from = window.first, to = window.second)
            }
        }
        val after = run.appoint(by = run.manager.identityId, from = to, to = to.plus(days(1)))
        oracle(after.validFrom == to) { "appoint im Anschluss an validTo: $after" }
        val before = run.appoint(by = run.manager.identityId, to = from)
        oracle(before.validTo == from) { "appoint mit validTo gleich dem Beginn der bestehenden: $before" }
        val other = run.appoint(who = run.bystander, on = run.bystander.identityId, from = from, to = to)
        oracle(other.state == DeputyshipState.ACTIVE) { "appoint einer anderen vertretenen Identität: $other" }
        run.end(base)
        val again = run.appoint(by = run.manager.identityId, from = at(2, 3).first, to = at(2, 3).second)
        oracle(again.state == DeputyshipState.ACTIVE) { "appoint im Fenster einer beendeten Vertretung: $again" }
    }

    /** Objektgebundenes Leserecht lässt beide unbekannten Identitätskennungen verdeckt (SPEC-126). */
    private fun refusesUnknownPartyWithObjectRead(run: Run, unknownRepresented: UUID, unknownDeputy: UUID) {
        run.fixture.allow(run.represented.actor, OBJECT_READ, ResourceRef.Object(run.deputy.identityId))
        expectCode(ErrorCode.ACCESS_DENIED, "appoint einer unbekannten vertretenen Identität mit Objektleserecht") {
            run.appoint(on = unknownRepresented)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "appoint einer unbekannten vertretenden Identität mit Objektleserecht") {
            run.appoint(by = unknownDeputy)
        }
    }

    /** SPEC-412 Nr. 4 a): wer beenden darf, Wirkung, Zustand, Version. */
    private fun ends(subject: DeputySubject) {
        val run = Run(subject)
        run.fixture.manager(run.represented.identityId, run.manager.identityId)
        fun window(n: Long) = FIXED_NOW.plus(days(10 * n)) to FIXED_NOW.plus(days(10 * n + 5))
        fun make(n: Long) = window(n).let { (from, to) -> run.appoint(from = from, to = to) }
        val first = make(0)
        val fourth = make(3)
        val ended = run.end(first)
        oracle(ended.deputyshipId == first.deputyshipId && ended.state == DeputyshipState.ENDED &&
            ended.endReason == DeputyshipEndReason.TERMINATED && ended.endedAt == FIXED_NOW &&
            first.version == 1L && ended.version == first.version + 1 && ended.validTo == first.validTo) {
            "end durch die vertretene Person: $ended"
        }
        oracle(ended.endedBy?.principalId == run.represented.name && ended.endedBy?.identityId ==
            run.represented.identityId) { "endedBy: ${ended.endedBy}" }
        val second = make(1)
        val byDeputy = run.end(second, who = run.deputy)
        oracle(byDeputy.state == DeputyshipState.ENDED && byDeputy.endedBy?.principalId == run.deputy.name) {
            "end durch die vertretende Person: $byDeputy"
        }
        val third = make(2)
        expectCode(ErrorCode.ACCESS_DENIED, "end der Vorgesetzten ohne deputy.end") {
            run.end(third, who = run.manager)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "end einer Person ohne Stellung mit deputy.end") {
            run.end(third, ctx = run.bystander.context(END, READ, APPOINT))
        }
        expectCode(ErrorCode.ACCESS_DENIED, "end der Person ohne Stellung mit falscher Version") {
            run.end(third, who = run.bystander, version = third.version + 1)
        }
        oracle(run.get(third.deputyshipId).state == DeputyshipState.ACTIVE) { "die Abweisungen beenden die Vertretung" }
        refusesDifferentVersions(run, third)
        val byManager = run.end(third, ctx = run.manager.context(END))
        oracle(byManager.state == DeputyshipState.ENDED && byManager.endReason == DeputyshipEndReason.TERMINATED) {
            "end der Vorgesetzten mit deputy.end: $byManager"
        }
        refusesAfterEnd(run, second, byDeputy, byManager)
        refusesUnknownEnd(run, fourth)
        oracle(run.get(fourth.deputyshipId).state == DeputyshipState.ACTIVE) { "end beendet eine andere Vertretung" }
        oracle(run.get(second.deputyshipId) == byDeputy) { "end einer beendeten Vertretung ändert sie" }
        endsNotByAFormerManager(run)
    }

    private fun refusesDifferentVersions(run: Run, active: DeputyshipView) {
        for (different in listOf(active.version + 1, active.version - 1)) {
            expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "end mit falscher Version $different") {
                run.end(active, version = different)
            }
            oracle(run.get(active.deputyshipId) == active) { "end mit falscher Version ändert die Vertretung" }
        }
    }

    private fun refusesAfterEnd(
        run: Run,
        second: DeputyshipView,
        byDeputy: DeputyshipView,
        byManager: DeputyshipView,
    ) {
        val endedAgain = expectRejected("end einer beendeten Vertretung") {
            run.end(second, version = byDeputy.version)
        }
        val endedWithStaleVersion = expectRejected("end einer beendeten Vertretung mit falscher Version") {
            run.end(second, version = second.version)
        }
        oracle(endedAgain.code != ErrorCode.OBJECT_VERSION_CONFLICT && endedWithStaleVersion.code == endedAgain.code) {
            "der Zustand einer beendeten Vertretung wird vor ihrer Version geprüft"
        }
        expectRejected("end einer beendeten Vertretung durch die Vorgesetzte") {
            run.end(byManager, ctx = run.manager.context(END), version = byManager.version)
        }
    }

    private fun refusesUnknownEnd(run: Run, known: DeputyshipView) {
        val unknown = uuid(0x779)
        expectCode(ErrorCode.ACCESS_DENIED, "end einer unbekannten Vertretung ohne deputy.end") {
            run.port.end(run.represented.context(), unknown, 1, run.cmd())
        }
        expectCode(ErrorCode.ACCESS_DENIED, "end einer unbekannten Vertretung allein mit deputy.read") {
            run.port.end(run.manager.context(READ), unknown, 1, run.cmd())
        }
        expectCode(ErrorCode.ACCESS_DENIED, "end einer unbekannten Vertretung mit deputy.end ohne Leserecht") {
            run.port.end(run.manager.context(END), unknown, 1, run.cmd())
        }
        run.fixture.allow(run.manager.actor, READ, ResourceRef.Object(known.deputyshipId))
        oracle(run.get(known.deputyshipId, run.manager) == known) { "die objektgebundene Leseerlaubnis wirkt nicht" }
        expectCode(ErrorCode.ACCESS_DENIED, "end einer unbekannten Vertretung mit deputy.end und Objektleserecht") {
            run.port.end(run.manager.context(END), unknown, 1, run.cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "end einer unbekannten Vertretung mit deputy.end und Leserecht") {
            run.port.end(run.manager.context(END, READ), unknown, 1, run.cmd())
        }
    }

    /** SPEC-337 Nr. 5, SPEC-412 Nr. 4 a): eine Vorgesetzte mit `LEFT` ist nicht wirksam, `end` verlangt sie wirksam. */
    private fun endsNotByAFormerManager(run: Run) {
        val staff = run.person()
        val boss = run.person()
        val view = run.appoint(who = staff, on = staff.identityId, by = run.deputy.identityId)
        run.fixture.manager(staff.identityId, boss.identityId)
        run.fixture.identity(IdentitySeed(boss.identityId, boss.person, assignable = false))
        expectCode(ErrorCode.ACCESS_DENIED, "end durch eine Vorgesetzte in DISABLED mit LEFT") {
            run.end(view, ctx = boss.context(END))
        }
        oracle(run.get(view.deputyshipId, staff).state == DeputyshipState.ACTIVE) {
            "die Abweisung beendet die Vertretung"
        }
    }

    /** SPEC-412 Nr. 7, SPEC-314 Nr. 8 e): wer lesen darf, `list` je Identität, aufsteigend, seitenweise, Mandant. */
    private fun readsAndLists(subject: DeputySubject) {
        val run = Run(subject)
        val view = run.appoint(to = FIXED_NOW.plus(days(5)))
        oracle(run.get(view.deputyshipId, run.deputy) == view) { "get durch die vertretende Person" }
        val denied = ErrorCode.ACCESS_DENIED
        expectCode(denied, "get einer fremden Vertretung ohne deputy.read") {
            run.get(view.deputyshipId, run.bystander)
        }
        expectCode(denied, "get einer fremden Vertretung mit anderen Erlaubnissen") {
            run.get(view.deputyshipId, run.bystander, APPOINT, END)
        }
        oracle(run.get(view.deputyshipId, run.bystander, READ) == view) {
            "get einer fremden Vertretung mit deputy.read"
        }
        expectCode(denied, "get einer unbekannten Kennung ohne deputy.read") { run.get(uuid(0x779), run.bystander) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer unbekannten Kennung mit deputy.read") {
            run.get(uuid(0x779), run.bystander, READ)
        }
        expectCode(denied, "list einer unbekannten Identität ohne deputy.read") {
            run.page(uuid(0x779), run.bystander)
        }
        val foreign = run.represented.context(READ, tenant = TENANT_B)
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get im Mandanten B") { run.port.get(foreign, view.deputyshipId) }
        listsDeputyships(run, view, foreign)
    }

    private fun listsDeputyships(run: Run, view: DeputyshipView, foreign: SecurityContext) {
        val ids = mutableListOf(view.deputyshipId)
        for ((n, who) in listOf(run.manager, run.bystander).withIndex()) {
            val from = FIXED_NOW.plus(days(10L * (n + 1)))
            ids += run.appoint(by = who.identityId, from = from, to = from.plus(days(5))).deputyshipId
        }
        val other = run.appoint(who = run.manager, on = run.manager.identityId, by = run.bystander.identityId)
        val sorted = ids.sortedWith(UNSIGNED_ID_ORDER)
        val all = run.page(run.represented.identityId)
        oracle(all.items.map { it.deputyshipId } == sorted && all.nextCursor == null) { "list der vertretenen: $all" }
        val head = run.page(run.represented.identityId, limit = 2)
        oracle(head.items.map { it.deputyshipId } == sorted.take(2) && head.nextCursor != null) { "erste Seite: $head" }
        val tail = run.page(run.represented.identityId, cursor = head.nextCursor, limit = 2)
        oracle(tail.items.map { it.deputyshipId } == sorted.drop(2) && tail.nextCursor == null) {
            "zweite Seite: $tail"
        }
        oracle(run.page(run.represented.identityId, limit = 3).nextCursor == null) { "nextCursor bei genau limit" }
        val asDeputy = run.page(run.deputy.identityId, run.deputy)
        oracle(asDeputy.items.map { it.deputyshipId } == listOf(view.deputyshipId)) {
            "list der vertretenden: $asDeputy"
        }
        val mine = run.page(run.bystander.identityId, run.bystander)
        oracle(mine.items.map { it.deputyshipId }.toSet() == setOf(ids[2], other.deputyshipId)) {
            "list als vertretende: $mine"
        }
        expectCode(ErrorCode.ACCESS_DENIED, "list einer fremden Identität trotz gemeinsamer Vertretung") {
            run.page(run.represented.identityId, run.bystander)
        }
        expectCode(ErrorCode.ACCESS_DENIED, "list mit unerlaubter Identität und ungültigem limit") {
            run.page(run.represented.identityId, run.bystander, limit = 0)
        }
        val read = run.port.list(run.bystander.context(READ), run.represented.identityId, null, null)
        oracle(read.items.size == ids.size) { "list einer fremden Identität mit deputy.read: $read" }
        val inB = runCatching { run.port.list(foreign, run.represented.identityId, null, null) }
        oracle(inB.exceptionOrNull() is BlfException ||
            inB.getOrNull()?.items?.isEmpty() == true) { "list im Mandanten B nennt Vertretungen des Mandanten A" }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list im Mandanten B mit limit 0") {
            run.port.list(foreign, run.represented.identityId, null, 0)
        }
        limitsTheList(run, ids.size)
    }

    /** SPEC-288: `limit` ohne Angabe, 0, negativ und über der Obergrenze an einer Liste mit mehr als 100 Einträgen. */
    private fun limitsTheList(run: Run, existing: Int) {
        repeat(DEFAULT_LIMIT + 1 - existing) {
            val from = FIXED_NOW.plus(days(100L + it))
            run.appoint(from = from, to = from.plus(days(1)))
        }
        checksTheLimit("list von deputy", DEFAULT_LIMIT + 1) { limit ->
            val page = run.port.list(run.represented.context(), run.represented.identityId, null, limit)
            page.items.size to (page.nextCursor != null)
        }
    }

    /** SPEC-443 Nr. 1 bis 4: Form, Wiederholung, anderer Inhalt, je Principal, je Operation. */
    private fun repeatsByCommandId(subject: DeputySubject) {
        val run = Run(subject)
        val to = FIXED_NOW.plus(days(10))
        val first = run.appoint(to = to, commandId = "dup")
        oracle(run.appoint(to = to, commandId = "dup") == first) { "Wiederholung von appoint" }
        oracle(run.count() == 1) { "Wiederholung von appoint legt eine zweite Vertretung an" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "appoint mit anderem Inhalt") {
            run.appoint(to = to.plus(days(1)), commandId = "dup")
        }
        val without = run.represented.context(END, READ)
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von appoint ohne deputy.appoint") {
            run.appoint(to = to, commandId = "dup", ctx = without)
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "appoint mit anderem Inhalt ohne deputy.appoint") {
            run.appoint(to = to.plus(days(1)), commandId = "dup", ctx = without)
        }
        run.fixture.manager(run.represented.identityId, run.manager.identityId)
        val from = FIXED_NOW.plus(days(20))
        val independent = run.appoint(who = run.manager, from = from, to = from.plus(days(1)), commandId = "dup")
        oracle(independent.deputyshipId != first.deputyshipId) { "dieselbe commandId eines anderen Principals" }
        val ended = run.end(first, commandId = "dup")
        oracle(ended.state == DeputyshipState.ENDED) { "dieselbe commandId einer anderen Operation: $ended" }
        val second = run.appoint(from = FIXED_NOW.plus(days(30)), to = FIXED_NOW.plus(days(35)))
        val stopped = run.end(second, commandId = "stop")
        oracle(run.end(second, commandId = "stop") == stopped) { "Wiederholung von end" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "end mit anderer Version") {
            run.end(second, version = second.version + 5, commandId = "stop")
        }
        val third = run.appoint(from = FIXED_NOW.plus(days(40)), to = FIXED_NOW.plus(days(45)))
        for (bad in listOf("", "a b", "x".repeat(129))) {
            val form = ErrorCode.SCHEMA_VALIDATION_FAILED
            expectCode(form, "appoint mit commandId der Länge ${bad.length}") {
                run.appoint(from = FIXED_NOW.plus(days(50)), to = FIXED_NOW.plus(days(55)), commandId = bad)
            }
            expectCode(form, "end mit commandId der Länge ${bad.length}") { run.end(third, commandId = bad) }
        }
        oracle(run.get(third.deputyshipId).state == DeputyshipState.ACTIVE) { "die Abweisungen beenden die Vertretung" }
        for ((n, good) in listOf("x".repeat(128), "A-z_0.9:").withIndex()) {
            val start = FIXED_NOW.plus(days(60L + 10 * n))
            run.appoint(from = start, to = start.plus(days(5)), commandId = good)
        }
    }
    private fun expires(subject: DeputySubject) {
        val run = Run(subject)
        val view = run.appoint()
        run.fixture.setNow(view.validTo.minusSeconds(1))
        run.work.governanceDue(0)
        oracle(run.get(view.deputyshipId) == view) { "die Vertretung verfällt vor validTo" }
        run.fixture.setNow(view.validTo)
        oracle(run.get(view.deputyshipId) == view) { "der Datensatz verfällt ohne Lauf" }
        run.work.governanceDue(1)
        val expired = run.get(view.deputyshipId)
        oracle(expired.state == DeputyshipState.EXPIRED && expired.version == view.version + 1) {
            "der Lauf setzt EXPIRED und erhöht die Version auf der Grenze"
        }
        run.work.governanceDue(0)
        oracle(run.get(view.deputyshipId) == expired) { "der Wiederholungslauf ändert die Vertretung" }
    }

    private fun lifecycleEnds(subject: DeputySubject) {
        val run = Run(subject)
        val manager = run.manager
        run.fixture.manager(run.represented.identityId, manager.identityId)
        val managed = run.appoint(who = manager)
        run.fixture.deactivate(manager.identityId, DirectoryReason.SECURITY_HOLD)
        run.checkAutomaticEnd(managed, DeputyshipEndReason.LIFECYCLE)
        run.fixture.returnToActive(manager.identityId)
        run.checkAutomaticEnd(managed, DeputyshipEndReason.LIFECYCLE)
        run.checkDeparture(run.deputy)
        run.checkDeparture(run.represented)
    }

    private fun Run.checkDeparture(party: Member) {
        val view = appoint()
        fixture.deactivate(party.identityId, DirectoryReason.LEFT)
        checkAutomaticEnd(view, DeputyshipEndReason.LIFECYCLE)
        fixture.returnToActive(party.identityId)
        checkAutomaticEnd(view, DeputyshipEndReason.LIFECYCLE)
    }

    private fun managerChangeEnds(subject: DeputySubject) {
        val run = Run(subject)
        val represented = run.represented.identityId
        run.fixture.manager(represented, run.manager.identityId)
        val managed = run.appoint(who = run.manager)
        val self = run.appoint(from = managed.validTo, to = managed.validTo.plus(days(1)))
        run.fixture.changeManager(represented, run.bystander.identityId)
        run.checkAutomaticEnd(managed, DeputyshipEndReason.MANAGER_CHANGED)
        oracle(run.get(self.deputyshipId) == self) { "die selbst festgelegte Vertretung wurde beendet" }
        run.fixture.changeManager(represented, run.manager.identityId)
        run.checkAutomaticEnd(managed, DeputyshipEndReason.MANAGER_CHANGED)
    }

    private fun Run.checkAutomaticEnd(view: DeputyshipView, reason: DeputyshipEndReason) {
        val ended = get(view.deputyshipId)
        oracle(ended.state == DeputyshipState.ENDED && ended.endReason == reason &&
            ended.version == view.version + 1) { "die Vertretung endet beim Anlass mit ${reason.name}" }
    }

    private fun recordsChanges(subject: DeputySubject) {
        val run = Run(subject)
        val start = AccessObservations(run.fixture)
        val view = run.appoint()
        checkEvidence(start, view, run.represented, CauseOrigin.COMMAND)
        val termination = AccessObservations(run.fixture)
        checkEvidence(termination, run.end(view), run.represented, CauseOrigin.COMMAND)
        val expiring = run.appoint()
        run.fixture.setNow(expiring.validTo)
        val expiration = AccessObservations(run.fixture)
        run.work.governanceDue(1)
        checkEvidence(expiration, run.get(expiring.deputyshipId), run.represented, CauseOrigin.SCHEDULE)
    }

    private fun checkEvidence(
        start: AccessObservations,
        view: DeputyshipView,
        cause: Member,
        origin: CauseOrigin,
    ) {
        val audit = start.newAudit().filter { it.action == "DEPUTYSHIP_CHANGE" }
        oracle(audit.size == 1) { "genau ein Audit-Ereignis je Änderung der Vertretung" }
        val record = audit.single()
        oracle(record.objectRef.kind == "DEPUTYSHIP" && record.objectRef.id == view.deputyshipId.toString() &&
            record.tenantId?.value == TENANT_A && record.outcome == "EXECUTED") { "Audit der falschen Vertretung" }
        val actor = if (origin == CauseOrigin.SCHEDULE) GOVERNANCE_SCHEDULER else cause.actor
        oracle(record.actor == actor) { "Audit-Auslöser" }
        val details = record.governance
        oracle(details != null && details.identityId == view.representedIdentityId.toString() &&
            details.deputyIdentityId == view.deputyIdentityId.toString() && details.validFrom == view.validFrom &&
            details.validTo == view.validTo && details.endReason == view.endReason?.name) { "Audit der Vertretung" }
        start.newOutbox().checkAccessEvent("DeputyshipChanged.v1", view.representedIdentityId,
            "deputyshipId", view.deputyshipId, view.version, mapOf(
                "representedIdentityId" to view.representedIdentityId.toString(),
                "deputyIdentityId" to view.deputyIdentityId.toString(),
                "state" to view.state.name, "validFrom" to view.validFrom, "validTo" to view.validTo,
            ))
        val event = start.newOutbox().single { it.type == "DeputyshipChanged.v1" }
        oracle(origin in event.causes.origins && event.causes.containsMember(cause)) {
            "das Ereignis enthält Ursprung oder Urheber der Vertretung nicht"
        }
    }

}
