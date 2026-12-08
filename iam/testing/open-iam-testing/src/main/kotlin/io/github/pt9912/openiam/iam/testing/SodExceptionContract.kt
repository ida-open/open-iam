package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.SodConflictCause
import io.github.pt9912.openiam.iam.api.SodConflictException
import io.github.pt9912.openiam.iam.api.SodExceptionPort
import io.github.pt9912.openiam.iam.api.SodExceptionState
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.blf.model.AuditJson
import java.time.Instant
import java.util.UUID

/** Aufbau der Szenarien von `SodExceptionPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class SodExceptionSubject(
    val port: SodExceptionPort,
    val fixture: GovernanceChangeFixture,
    val work: IamBackgroundWorkPort,
)

private const val APPROVE = "sod.exception.approve"
private const val CONFLICTS = "sod.conflict.read"
private const val PACKAGE = "pkg-a"
private const val RULE = "rule-1"

private const val NO_CODE = "ohne den Code SOD_EXCEPTION_INVALID, den ErrorCode nicht führt"

/** Szenarien für den Driving Port `SodExceptionPort` (`portId` [PORT_ID]) nach SPEC-311, SPEC-314 und SPEC-443. */
object SodExceptionContract {
    const val PORT_ID = "sod-exception"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> SodExceptionSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("SOD-SC-01", ::approves).partial(
                "ohne Audit (SOD_EXCEPTION_CHANGE)",
            ),
            ContractCase("SOD-SC-02", ::checksTheOrder).partial(
                "ohne die Zuteilung allein an die Systemrolle security-officer und ohne den Vergleich mit den " +
                    "Zustimmenden einer zugehörigen Anfrage (SPEC-311 Nr. 4 a), Nr. 5 b))",
            ),
            ContractCase("SOD-SC-03", ::checksTheInput).partial(
                "$NO_CODE; ohne DELETED, SOD_EXCEPTION_MAX_DURATION ungleich 90 Tage und die Person nach einem " +
                    "Wechsel der Verantwortlichen (SPEC-311 Nr. 4 e))",
            ),
            ContractCase("SOD-SC-04", ::repeatsByCommandId).partial(
                "ohne die Geltung je Operation: der Port hat eine schreibende Operation",
            ),
            ContractCase("SOD-SC-05", ::reportsConflicts).partial(
                "ohne EXCEPTION_EXPIRED, causes, Audit und Ereignis der Meldung, Ausnahmen in EXPIRED und ENDED, " +
                    "die Ordnung nach den weiteren Spalten des Schlüssels und das Nachholen nach einem Ausfall " +
                    "(SPEC-311 Nr. 6, SPEC-316)",
            ),
            ContractCase("SOD-SC-06", ::expires).partial(
                "ohne Gruppengröße und Version des abgelaufenen Datensatzes in der Konfliktsicht",
            ),
            ContractCase("SOD-SC-07", ::recordsException).partial("ohne abgewiesene Genehmigung"),
            ContractCase("SOD-SC-08", ::endsOnDeparture).partial(
                "ohne Lesen des Zustands vor der Rückkehr, die Version in der Konfliktsicht, " +
                    "Löschen und Wechsel der Verantwortlichen",
            ),
            ContractCase("SOD-SC-09", ::expiresWithoutConflict).partial(
                "ohne die Version des abgelaufenen Datensatzes",
            ),
        ),
    )

    private class Run(subject: SodExceptionSubject) {
        val fixture = subject.fixture
        val port = subject.port
        val cast: Cast
        var counter = 0
        private var fresh = 0

        init {
            fixture.reset()
            cast = Cast(fixture, aliasesShareIdentity = true)
        }

        /** Die Genehmigende, die Person mit der Ausnahme samt Dienstidentität und eine zweite Genehmigende. */
        val officer = cast.proposer
        val person = cast.approver
        val service = UUID(0, 0x2000).also { fixture.identity(IdentitySeed(it, person.person, IdentityKind.SERVICE)) }
        val second = cast.other
        val roles = (1..5).map { fixture.role(roleDefinition("role-$it", listOf(cast.third.actor))).roleId }

        fun cmd() = "cmd-${++counter}"

        fun fresh(): Member {
            val n = ++fresh
            return cast.member("fresh-$n", "person-fresh-$n")
        }

        fun approve(
            on: UUID = person.identityId,
            rule: String = RULE,
            pkg: String = PACKAGE,
            justification: String = "because",
            until: Instant = FIXED_NOW.plus(days(10)),
            commandId: String = cmd(),
            ctx: SecurityContext = officer.context(APPROVE),
        ) = port.approve(ctx, on, pkg, rule, justification, until, commandId)

        fun rule(id: String, version: String, vararg roleIds: UUID, active: Boolean = true) =
            fixture.sodRule(SodRuleSeed(PACKAGE, id, roleIds.toList(), version, active))

        fun conflicts(ctx: SecurityContext = officer.context(CONFLICTS), cursor: String? = null, limit: Int? = null) =
            port.conflicts(ctx, cursor, limit)

        /** Die Abweisung legt keine Ausnahme zum Konflikt der Person an. */
        fun refused(what: String, call: () -> Any?) {
            expectRejected(what) { call() }
            val conflict = conflicts().items.single { it.identityId == person.identityId }
            oracle(conflict.exceptions.isEmpty()) { "$what legt eine Ausnahme an" }
        }
    }

    /** Zwei unverträgliche Rollen an der Person und ihrer Dienstidentität; liefert die zweite Zuweisung. */
    private fun Run.seedConflict(): UUID {
        fixture.assignment(person.identityId, roles[0])
        return fixture.assignment(service, roles[1])
    }

    /** Der Aufbau mit einem gemeldeten Konflikt der Person nach `RULE_ACTIVATION`; liefert die zweite Zuweisung. */
    private fun Run.withConflict(): UUID = seedConflict().also { rule(RULE, "v1", roles[0], roles[1]) }

    /** SPEC-311 Nr. 4 b), c): die Ausnahme in `ACTIVE`, die Identitäten der Person, wer genehmigt hat. */
    private fun approves(subject: SodExceptionSubject) {
        val run = Run(subject)
        run.withConflict()
        val until = FIXED_NOW.plus(days(10))
        val view = run.approve(until = until, justification = "because")
        oracle(view.identityId == run.person.identityId && view.packageId == PACKAGE && view.sodRuleId == RULE &&
            view.justification == "because" && view.validUntil == until) { "approve: $view" }
        oracle(view.state == SodExceptionState.ACTIVE && view.grantedAt == FIXED_NOW && view.version == 1L) {
            "Zustand nach approve: $view"
        }
        val identities = setOf(run.person.identityId, run.service)
        oracle(view.personId == run.person.identityId && view.identityIds.size == identities.size &&
            view.identityIds.toSet() == identities) { "Person und identityIds: $view" }
        val by = view.grantedBy
        oracle(by.issuer == ISSUER && by.principalId == run.officer.name && by.identityId == run.officer.identityId &&
            by.personId != null) { "grantedBy: $by" }
        val other = run.approve(on = run.fresh().identityId)
        oracle(other.identityIds.size == 1 && other.personId != view.personId) {
            "approve für eine andere Person: $other"
        }
        val viaService = run.approve(on = run.service)
        oracle(viaService.identityId == run.service && viaService.personId == view.personId &&
            viaService.identityIds.toSet() == view.identityIds.toSet()) {
            "approve für die Dienstidentität: $viaService"
        }
        val listed = run.conflicts().items.single().exceptions.map { it.exceptionId }.toSet()
        oracle(listed == setOf(view.exceptionId, viaService.exceptionId)) { "Ausnahmen des Konflikts: $listed" }
    }

    /** SPEC-311 Nr. 4 a): Berechtigung, Bedingung, Selbstausschluss, Eingaben in dieser Reihenfolge. */
    private fun checksTheOrder(subject: SodExceptionSubject) {
        val run = Run(subject)
        run.withConflict()
        val denied = ErrorCode.ACCESS_DENIED
        val without = run.officer.context(CONFLICTS, "role.assign")
        expectCode(denied, "approve ohne sod.exception.approve") { run.approve(ctx = without) }
        expectCode(denied, "approve einer unbekannten Identität ohne sod.exception.approve") {
            run.approve(on = uuid(0x777), ctx = without)
        }
        expectCode(denied, "approve einer unbekannten Regel ohne sod.exception.approve") {
            run.approve(rule = "unknown", ctx = without)
        }
        expectCode(denied, "approve für die eigene Identität ohne sod.exception.approve") {
            run.approve(on = run.officer.identityId, ctx = without)
        }
        expectCode(ErrorCode.IDENTITY_CONTEXT_MISSING, "approve ohne Identität des Principals") {
            run.approve(ctx = run.officer.context(APPROVE, identified = false))
        }
        expectCode(denied, "approve ohne Identität und ohne sod.exception.approve") {
            run.approve(ctx = run.officer.context(CONFLICTS, identified = false))
        }
        val left = run.fresh()
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        expectCode(denied, "approve durch eine Identität in DISABLED mit LEFT") {
            run.approve(ctx = left.context(APPROVE))
        }
        expectCode(denied, "approve für die eigene Identität in DISABLED mit LEFT") {
            run.approve(on = left.identityId, ctx = left.context(APPROVE))
        }
        val never = run.fresh()
        run.fixture.identity(IdentitySeed(never.identityId, never.person, everActive = false))
        expectCode(denied, "approve durch eine Identität, die nie ACTIVE war") {
            run.approve(ctx = never.context(APPROVE))
        }
        val service = run.cast.member("service-caller", "person-svc", IdentityKind.SERVICE)
        expectCode(denied, "approve durch eine Identität der Art SERVICE") {
            run.approve(ctx = service.context(APPROVE))
        }
        val ownService = UUID(0, 0x2001).also {
            run.fixture.identity(IdentitySeed(it, run.officer.person, IdentityKind.SERVICE))
        }
        val four = ErrorCode.FOUR_EYES_VIOLATION
        expectCode(four, "approve für die eigene Identität") { run.approve(on = run.officer.identityId) }
        expectCode(four, "approve für die eigene Person durch ihren zweiten Principal") {
            run.approve(on = run.officer.identityId, ctx = run.cast.sameAsProposer.context(APPROVE))
        }
        expectCode(four, "approve für die Dienstidentität der eigenen Person") { run.approve(on = ownService) }
        expectCode(four, "approve für die eigene Identität mit abgelehnter Eingabe") {
            run.approve(on = run.officer.identityId, justification = "")
        }
        run.refused("approve nach den Abweisungen mit unbekannter Regel") { run.approve(rule = "unknown") }
        val ok = run.approve()
        oracle(ok.state == SodExceptionState.ACTIVE) { "approve nach den Abweisungen: $ok" }
    }

    /** SPEC-311 Nr. 4 b), e): Begründung, `validUntil`, Regel, Identität, je auf der Grenze. */
    private fun checksTheInput(subject: SodExceptionSubject) {
        val run = Run(subject)
        run.withConflict()
        fun accepts(label: String, until: Instant = FIXED_NOW.plus(days(1)), justification: String = "because") {
            val view = run.approve(on = run.fresh().identityId, justification = justification, until = until)
            oracle(view.validUntil == until && view.justification == justification) { "$label: $view" }
        }
        accepts("Begründung mit einem Zeichen", justification = "x")
        accepts("Begründung mit 2000 Zeichen", justification = "x".repeat(2000))
        run.refused("Begründung ohne Zeichen") { run.approve(justification = "") }
        run.refused("Begründung mit 2001 Zeichen") { run.approve(justification = "x".repeat(2001)) }
        accepts("validUntil eine Sekunde nach now", until = FIXED_NOW.plusSeconds(1))
        run.refused("validUntil gleich now") { run.approve(until = FIXED_NOW) }
        run.refused("validUntil eine Sekunde vor now") { run.approve(until = FIXED_NOW.minusSeconds(1)) }
        val limit = FIXED_NOW.plus(days(90))
        accepts("Höchstdauer von 90 Tagen", until = limit)
        run.refused("Höchstdauer um eine Sekunde überschritten") { run.approve(until = limit.plusSeconds(1)) }
        run.refused("unbekannte Regel") { run.approve(rule = "unknown") }
        run.refused("unbekanntes Paket") { run.approve(pkg = "pkg-unknown") }
        run.refused("vertauschte Kennungen von Paket und Regel") { run.approve(pkg = RULE, rule = PACKAGE) }
        run.fixture.sodRule(SodRuleSeed("pkg-b", "rule-9", run.roles.take(2), "v1", active = false))
        run.refused("inaktive Regel") { run.approve(pkg = "pkg-b", rule = "rule-9") }
        run.refused("unbekannte Identität") { run.approve(on = uuid(0x777)) }
        val left = run.fresh()
        run.fixture.identity(IdentitySeed(left.identityId, left.person, assignable = false))
        run.refused("Identität in DISABLED mit LEFT") { run.approve(on = left.identityId) }
        run.refused("Identität im Mandanten B") { run.approve(ctx = run.officer.context(APPROVE, tenant = TENANT_B)) }
    }

    /** SPEC-443 Nr. 1 bis 4 für `approve`. */
    private fun repeatsByCommandId(subject: SodExceptionSubject) {
        val run = Run(subject)
        run.withConflict()
        val first = run.approve(commandId = "dup")
        oracle(run.approve(commandId = "dup") == first) { "Wiederholung von approve" }
        oracle(run.conflicts().items.single().exceptions.size == 1) { "Wiederholung von approve legt eine zweite an" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "approve mit anderem Inhalt") {
            run.approve(justification = "other", commandId = "dup")
        }
        val without = run.officer.context(CONFLICTS)
        expectCode(ErrorCode.ACCESS_DENIED, "Wiederholung von approve ohne sod.exception.approve") {
            run.approve(commandId = "dup", ctx = without)
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "approve mit anderem Inhalt ohne sod.exception.approve") {
            run.approve(justification = "other", commandId = "dup", ctx = without)
        }
        val independent = run.approve(ctx = run.second.context(APPROVE), commandId = "dup")
        oracle(independent.exceptionId != first.exceptionId && independent.grantedBy.principalId == run.second.name) {
            "dieselbe commandId eines anderen Principals: $independent"
        }
        for (bad in listOf("", "a b", "x".repeat(129))) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "approve mit commandId der Länge ${bad.length}") {
                run.approve(commandId = bad)
            }
        }
        for (good in listOf("x".repeat(128), "A-z_0.9:")) run.approve(on = run.fresh().identityId, commandId = good)
    }

    /** SPEC-311 Nr. 2, 6 d): Konflikte mit dem Stand der Ausnahmen, aufsteigend, seitenweise, Mandant. */
    private fun reportsConflicts(subject: SodExceptionSubject) {
        val run = Run(subject)
        oracle(run.conflicts().items.isEmpty()) { "conflicts ohne Regel und ohne Zuweisung" }
        expectCode(ErrorCode.ACCESS_DENIED, "conflicts ohne sod.conflict.read") {
            run.conflicts(run.officer.context(APPROVE))
        }
        val high = UUID(Long.MIN_VALUE, 1)
        val (r1, r2, r3) = run.roles
        val moment = FIXED_NOW.plus(days(5))
        val ofService = run.seedConflict()
        with(run.fixture) {
            identity(IdentitySeed(high, "person-b"))
            assignmentWith(high, r1, validTo = moment)
            assignment(high, r2, validFrom = moment.minusSeconds(1))
            fun person(id: Long, name: String) = UUID(0, id).also { identity(IdentitySeed(it, name)) }
            val adjacent = person(0x3001, "person-c")
            assignmentWith(adjacent, r1, validTo = moment)
            assignment(adjacent, r2, validFrom = moment)
            val ended = person(0x3002, "person-d")
            assignment(ended, r1)
            endAssignment(assignment(ended, r2))
            val past = person(0x3003, "person-e")
            assignment(past, r1, validFrom = FIXED_NOW.minus(days(2)))
            assignmentWith(past, r2, validFrom = FIXED_NOW.minus(days(1)), validTo = FIXED_NOW)
            val outside = person(0x3004, "person-f")
            assignment(outside, r1)
            assignment(outside, r3)
            val mid = UUID(0, 0x50).also { identity(IdentitySeed(it, "person-m")) }
            assignment(mid, r1)
            assignment(mid, r2)
            assignment(person(0x3005, "person-g"), r1)
            assignment(person(0x3006, "person-h"), r2)
        }
        run.rule(RULE, "v1", r1, r2)
        run.rule("rule-2", "v1", r2, r3)
        val found = run.conflicts().items
        val expected = listOf(run.person.identityId, high, UUID(0, 0x50)).sortedWith(UNSIGNED_ID_ORDER)
        oracle(found.map { it.identityId } == expected) {
            "conflicts: ${found.map { it.identityId }}"
        }
        val mine = found.single { it.identityId == run.person.identityId }
        oracle(mine.identityIds.toSet() == setOf(run.person.identityId, run.service) && mine.identityIds.size == 2 &&
            mine.packageId == PACKAGE && mine.sodRuleId == RULE && mine.roleIds.toSet() == setOf(r1, r2) &&
            mine.roleIds.size == 2 && mine.cause == SodConflictCause.RULE_ACTIVATION && mine.causeRef == "v1" &&
            mine.detectedAt == FIXED_NOW && mine.exceptions.isEmpty()) { "Meldung: $mine" }
        paging(run, found.map { it.identityId })
        reportsExceptions(run, ofService)
        reportsLateIdentity(run)
        limitsConflicts(run)
        expectCode(ErrorCode.ACCESS_DENIED, "conflicts mit limit 0 ohne sod.conflict.read") {
            run.conflicts(run.officer.context(APPROVE), limit = 0)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "conflicts im Mandanten B mit limit 0") {
            run.conflicts(run.officer.context(CONFLICTS, tenant = TENANT_B), limit = 0)
        }
        val inB = runCatching { run.conflicts(run.officer.context(CONFLICTS, tenant = TENANT_B)) }
        oracle(inB.exceptionOrNull() is BlfException || inB.getOrNull()?.items?.isEmpty() == true) {
            "conflicts im Mandanten B nennt Konflikte des Mandanten A"
        }
    }

    /** SPEC-288: `limit` ohne Angabe, 0, negativ und über der Obergrenze an einer Liste mit mehr als 100 Konflikten. */
    private fun limitsConflicts(run: Run) {
        val (r1, r2) = run.roles
        repeat(DEFAULT_LIMIT) {
            val identity = UUID(0, 0x4000L + it)
            run.fixture.identity(IdentitySeed(identity, "person-limit-$it"))
            run.fixture.assignment(identity, r1)
            run.fixture.assignment(identity, r2)
        }
        run.rule(RULE, "v2", r1, r2)
        val total = run.conflicts(limit = MAX_LIMIT).items.size
        checksTheLimit("conflicts", total) { limit ->
            val page = run.conflicts(limit = limit)
            page.items.size to (page.nextCursor != null)
        }
    }

    private fun paging(run: Run, ordered: List<UUID>) {
        val head = run.conflicts(limit = 1)
        oracle(head.items.map { it.identityId } == ordered.take(1) && head.nextCursor != null) { "erste Seite: $head" }
        val tail = run.conflicts(cursor = head.nextCursor, limit = ordered.size - 1)
        oracle(tail.items.map { it.identityId } == ordered.drop(1) && tail.nextCursor == null) { "zweite Seite: $tail" }
        oracle(run.conflicts(limit = ordered.size).nextCursor == null) { "nextCursor bei genau limit Konflikten" }
    }

    /** SPEC-311 Nr. 6 d): die Ausnahmen zu `(packageId, sodRuleId)`, die jede Identität des Konflikts nennen. */
    private fun reportsExceptions(run: Run, ofService: UUID) {
        val own = run.approve()
        run.approve(rule = "rule-2")
        run.fixture.sodRule(SodRuleSeed("pkg-b", RULE, run.roles.drop(3), "v1"))
        run.approve(pkg = "pkg-b", rule = RULE)
        run.approve(on = run.fresh().identityId)
        val listed = run.conflicts().items.single { it.identityId == run.person.identityId }.exceptions
        oracle(listed.map { it.exceptionId } == listOf(own.exceptionId)) { "Ausnahmen des Konflikts: $listed" }
        oracle(listed.single().state == SodExceptionState.ACTIVE && listed.single().validUntil == own.validUntil) {
            "Stand der Ausnahme: ${listed.single()}"
        }
        run.fixture.endAssignment(ofService)
        oracle(run.conflicts().items.none { it.identityId == run.person.identityId }) {
            "conflicts nennt einen Konflikt, dessen Zuweisung beendet ist"
        }
    }

    /** SPEC-311 Nr. 4 b): eine später zur Person gekommene Identität braucht eine neue Ausnahme. */
    private fun reportsLateIdentity(run: Run) {
        val (_, _, _, r4, r5) = run.roles
        val late = run.fresh()
        run.fixture.assignment(late.identityId, r4)
        run.rule("rule-late", "v1", r4, r5)
        val early = run.approve(on = late.identityId, rule = "rule-late")
        val later = UUID(0, 0x2002).also { run.fixture.identity(IdentitySeed(it, late.person, IdentityKind.SERVICE)) }
        run.fixture.assignment(later, r5)
        run.rule("rule-late", "v2", r4, r5)
        val mine = { run.conflicts().items.single { it.identityId == late.identityId && it.causeRef == "v2" } }
        oracle(mine().identityIds.toSet() == setOf(late.identityId, later) && mine().exceptions.isEmpty()) {
            "eine Ausnahme ohne die später hinzugekommene Identität deckt den Konflikt: ${mine()}"
        }
        val current = run.approve(on = late.identityId, rule = "rule-late")
        oracle(mine().exceptions.map { it.exceptionId } == listOf(current.exceptionId) &&
            early.exceptionId != current.exceptionId) { "Ausnahme nach der Hinzunahme: ${mine()}" }
    }
    private fun expires(subject: SodExceptionSubject) {
        val run = Run(subject)
        val person = run.fresh()
        val roleIds = run.roles.take(2)
        run.rule(RULE, "v1", *roleIds.toTypedArray())
        val until = FIXED_NOW.plusSeconds(60)
        val exception = run.approve(on = person.identityId, until = until)
        val assignments = roleIds.map { run.fixture.assignment(person.identityId, it) }
        val before = assignments.map { requireNotNull(run.fixture.assignmentRecord(it)) }
        val relations = roleIds.map { ResourceRef.Relation(it, "role_assignment", person.identityId) }
        oracle(relations.all(run.fixture::relationExists)) { "die Zuweisungsrelationen fehlen im Aufbau" }
        val start = AccessObservations(run.fixture)
        run.fixture.setNow(until.minusSeconds(1))
        subject.work.governanceDue(0)
        oracle(run.conflicts().items.isEmpty()) { "vor validUntil wurde ein Konflikt gemeldet" }
        run.fixture.setNow(until)
        subject.work.governanceDue(1)
        val notices = run.conflicts().items
        oracle(notices.size == 1) { "genau eine Konfliktmeldung nach Ablauf" }
        val notice = notices.single()
        oracle(notice.identityId == person.identityId && notice.identityIds == listOf(person.identityId) &&
            notice.packageId == PACKAGE && notice.sodRuleId == RULE &&
            notice.cause == SodConflictCause.EXCEPTION_EXPIRED && notice.causeRef == exception.exceptionId.toString() &&
            notice.roleIds.toSet() == roleIds.toSet() && notice.detectedAt == until) { "Meldung nach Ausnahmeablauf" }
        val expired = SodConflictException(exception.exceptionId, SodExceptionState.EXPIRED, until)
        oracle(notice.exceptions == listOf(expired)) { "die Ausnahme steht nicht auf EXPIRED" }
        oracle(assignments.map(run.fixture::assignmentRecord) == before &&
            relations.all(run.fixture::relationExists)) { "der Ablauf entzog eine Zuweisung oder ihre Relation" }
        subject.work.governanceDue(0)
        oracle(run.conflicts().items == listOf(notice)) { "die Meldung wurde wiederholt" }
        oracle(CauseOrigin.SCHEDULE in notice.causes.origins && notice.causes.containsMember(run.officer)) {
            "die Meldung nennt Ursprung oder Genehmigenden der Ausnahme nicht"
        }
        val audit = start.newAudit().filter { it.action == "SOD_CONFLICT_DETECTED" }
        oracle(audit.size == 1) { "genau ein Audit zur Meldung" }
        audit.single().checksSystemAudit("SOD_CONFLICT_DETECTED", "OBJECT", person.identityId)
        val events = start.newOutbox()
        val outboxRoleIds = (events.singleOrNull { it.type == "SodConflictDetected.v1" }
            ?.readEnvelope()?.get("payload") as? Map<*, *>)?.get("roleIds") as? List<*>
        oracle(outboxRoleIds != null && outboxRoleIds.size == roleIds.size &&
            outboxRoleIds.toSet() == roleIds.map(UUID::toString).toSet()) {
            "das Konfliktereignis nennt andere Rollen"
        }
        events.checkAccessEvent("SodConflictDetected.v1", person.identityId, "identityId",
            person.identityId, 1, mapOf("packageId" to PACKAGE, "sodRuleId" to RULE,
                "roleIds" to requireNotNull(outboxRoleIds), "detectedAt" to AuditJson.timestamp(until)))
        val causes = events.single { it.type == "SodConflictDetected.v1" }.causes
        oracle(CauseOrigin.SCHEDULE in causes.origins && causes.containsMember(run.officer)) {
            "das Ereignis nennt Ursprung oder Genehmigenden der Ausnahme nicht"
        }
    }

    private fun recordsException(subject: SodExceptionSubject) {
        val run = Run(subject)
        val person = run.fresh()
        run.rule(RULE, "v1", run.roles[0], run.roles[1])
        val start = AccessObservations(run.fixture)
        val exception = run.approve(on = person.identityId, justification = "confidential exception reason")
        subject.fixture.setNow(exception.validUntil)
        subject.work.governanceDue(1)
        val audit = start.newAudit().filter { it.action == "SOD_EXCEPTION_CHANGE" }
        oracle(audit.size == 2) { "Genehmigung und Ablauf erzeugen je ein Audit" }
        audit[0].checkAccessAudit("SOD_EXCEPTION_CHANGE", "SOD_EXCEPTION", exception.exceptionId, run.officer.actor,
            outcome = "EXECUTED")
        audit[1].checksSystemAudit("SOD_EXCEPTION_CHANGE", "SOD_EXCEPTION", exception.exceptionId)
        oracle(audit.map { it.governance?.toState } == listOf("ACTIVE", "EXPIRED") &&
            audit.none { "confidential exception reason" in it.toString() }) { "Audit-Zustände oder Datenschutz" }
    }

    private fun endsOnDeparture(subject: SodExceptionSubject) {
        val run = Run(subject)
        val person = run.fresh()
        run.rule(RULE, "v1", run.roles[0], run.roles[1])
        val exception = run.approve(on = person.identityId)
        val start = AccessObservations(run.fixture)
        subject.fixture.deactivate(person.identityId, DirectoryReason.LEFT)
        val audit = start.newAudit().filter { it.action == "SOD_EXCEPTION_CHANGE" }
        oracle(audit.size == 1 && audit.single().governance?.toState == "ENDED") { "Austritt beendet die Ausnahme" }
        audit.single().checksSystemAudit("SOD_EXCEPTION_CHANGE", "SOD_EXCEPTION", exception.exceptionId)
        subject.fixture.returnToActive(person.identityId)
        val roles = run.roles.take(2).toTypedArray()
        run.rule(RULE, "v2", *roles, active = false)
        roles.forEach { run.fixture.assignment(person.identityId, it) }
        run.rule(RULE, "v2", *roles)
        val notices = run.conflicts().items
        oracle(notices.size == 1 && notices.single().exceptions ==
            listOf(SodConflictException(exception.exceptionId, SodExceptionState.ENDED, exception.validUntil))) {
            "die Rückkehr muss die Ausnahme im Konfliktbericht als ENDED zeigen"
        }
        run.fixture.setNow(exception.validUntil)
        subject.work.governanceDue(0)
        oracle(start.newAudit().count { it.action == "SOD_EXCEPTION_CHANGE" } == 1) {
            "die Ausnahme lebt bei Rückkehr wieder auf"
        }
    }

    private fun expiresWithoutConflict(subject: SodExceptionSubject) {
        val run = Run(subject)
        val person = run.fresh()
        val roleIds = run.roles.take(2)
        run.rule(RULE, "v1", *roleIds.toTypedArray())
        val until = FIXED_NOW.plusSeconds(60)
        run.approve(on = person.identityId, until = until)
        val start = AccessObservations(run.fixture)
        run.fixture.setNow(until)
        subject.work.governanceDue(1)
        oracle(run.conflicts().items.isEmpty() && start.newAudit().none { it.action == "SOD_CONFLICT_DETECTED" } &&
            start.newOutbox().none { it.type == "SodConflictDetected.v1" }) {
            "ein Ablauf ohne Konflikt erzeugt eine Konfliktmeldung"
        }
    }

}
