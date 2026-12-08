package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.AccessReportEntry
import io.github.pt9912.openiam.iam.api.AccessReportFilter
import io.github.pt9912.openiam.iam.api.AccessReportPort
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.ReportEntryKind
import io.github.pt9912.openiam.iam.api.ReportException
import io.github.pt9912.openiam.iam.api.SodExceptionView
import io.github.pt9912.openiam.iam.api.ReportOriginKind
import java.time.Instant
import java.util.UUID

/** Aufbau der Szenarien von `AccessReportPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class AccessReportSubject(val port: AccessReportPort, val fixture: AccessReportFixture)

/** Voraussetzungen für die Berichtsfelder aus SPEC-313 Nr. 2, im Mandanten A. */
interface AccessReportFixture : GovernanceFixture {
    /** Legt eine bestehende Angebotsbeziehung über den Relationsport an, ohne einen Zugriff zu erzeugen. */
    fun existingRelation(relation: ResourceRef.Relation)

    /** Genehmigt die Ausnahme über den Ausnahmeport mit dem Sicherheitskontext des Aufrufers. */
    fun reportException(
        context: SecurityContext,
        identityId: UUID,
        rule: SodRuleSeed,
        validUntil: Instant,
    ): SodExceptionView
}

private const val READ = "access.report.read"

private const val ENTRY_FIELDS = "ohne identityAttributes, responsible, lastRecertification, exceptions und origin " +
    "außer DIRECT einer Zuweisung (SPEC-313 Nr. 2, 3)"

/** Szenarien für den Driving Port `AccessReportPort` (`portId` [PORT_ID]) nach SPEC-313 und SPEC-314. */
object AccessReportContract {
    const val PORT_ID = "access-report"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AccessReportSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("RPT-SC-01", ::listsEntriesOfAnIdentity).partial(ENTRY_FIELDS),
            ContractCase("RPT-SC-02", ::filtersByRoleAndOffer).partial(ENTRY_FIELDS),
            ContractCase("RPT-SC-03", ::showsTheState).partial("ohne validFrom und validTo eines Zugriffs"),
            ContractCase("RPT-SC-04", ::needsThePermission),
            ContractCase("RPT-SC-05", ::isEmptyAndChangesNothing).partial("ohne Audit und Log (SPEC-313 Nr. 6)"),
            ContractCase("RPT-SC-06", ::ordersAndPages),
            ContractCase("RPT-SC-07", ::exports).partial("ohne die Form des JSON und den konsistenten Lesestand"),
            ContractCase("RPT-SC-08", ::carriesTheVersion).partial(
                "ohne die version eines Zugriffs gegen anderes als den Anfangswert",
            ),
            ContractCase("RPT-SC-09", ::carriesOriginsAndExceptions).partial(
                "ohne origin RULE und REQUEST, identityAttributes, responsible, lastRecertification " +
                    "und Ausnahme aus origin",
            ),
            ContractCase("RPT-SC-10", ::carriesGrantValidity),
        ),
    )

    private class Run(subject: AccessReportSubject) {
        val fixture = subject.fixture
        val port = subject.port
        val cast: Cast
        private var fresh = 0

        init {
            fixture.reset()
            cast = Cast(fixture, aliasesShareIdentity = true)
            fixture.declareRelation(AccessRelation("rel.a", "document"))
            fixture.declareRelation(AccessRelation("rel.b", "document"))
        }

        val reader = cast.proposer
        val subject = cast.third.identityId
        val peer = cast.other.identityId
        val roles = (1..6).map { fixture.role(roleDefinition("role-$it", listOf(cast.approver.actor))).roleId }
        val offerA = fixture.offer(offerDefinition("offer-a", "rel.a"))
        val offerB = fixture.offer(offerDefinition("offer-b", "rel.b"))
        val ctx: SecurityContext = reader.context(READ)

        fun target(n: Long) = uuid(0x6000 + n)

        /** Eine Identität der Person [name] mit Kennung [id]. */
        fun identity(id: UUID, kind: IdentityKind = IdentityKind.PERSON, everActive: Boolean = true): UUID {
            fixture.identity(IdentitySeed(id, "person-r${++fresh}", kind, everActive))
            return id
        }

        fun byIdentity(
            id: UUID = subject,
            ctx: SecurityContext = this.ctx,
            cursor: String? = null,
            limit: Int? = null,
        ) = port.byIdentity(ctx, id, cursor, limit)

        fun byRole(id: UUID, ctx: SecurityContext = this.ctx, cursor: String? = null, limit: Int? = null) =
            port.byRole(ctx, id, cursor, limit)

        fun byOffer(id: UUID, ctx: SecurityContext = this.ctx, cursor: String? = null, limit: Int? = null) =
            port.byOffer(ctx, id, cursor, limit)

        /** Alle Einträge einer Sicht, Seite für Seite zu je [limit]. */
        fun all(limit: Int = 2, page: (String?, Int) -> IamPage<AccessReportEntry>): List<AccessReportEntry> {
            val entries = mutableListOf<AccessReportEntry>()
            var cursor: String? = null
            do {
                val next = page(cursor, limit)
                entries += next.items
                cursor = next.nextCursor
            } while (cursor != null)
            return entries
        }
    }

    private fun List<AccessReportEntry>.of(kind: ReportEntryKind) = filter { it.kind == kind }

    /** SPEC-313 Nr. 1, 2: Zuweisungen und Zugriffe der Identität mit den Feldern des Eintrags. */
    private fun listsEntriesOfAnIdentity(subject: AccessReportSubject) {
        val run = Run(subject)
        val (r1) = run.roles
        val assignment = run.fixture.assignment(run.subject, r1)
        val grant = run.fixture.grant(run.subject, "rel.a", run.target(1))
        run.fixture.assignment(run.peer, r1)
        run.fixture.grant(run.peer, "rel.a", run.target(2))
        val service = run.identity(uuid(0x2000), IdentityKind.SERVICE)
        run.fixture.assignment(service, r1)
        val entries = run.byIdentity().items
        oracle(entries.size == 2 && entries.of(ReportEntryKind.ROLE).size == 1) { "byIdentity: $entries" }
        checkRoleEntry(run, entries.of(ReportEntryKind.ROLE).single(), r1, assignment)
        checkAccessEntry(run, entries.of(ReportEntryKind.ACCESS).single(), grant)
        val ofService = run.byIdentity(service).items.single()
        oracle(ofService.identityKind == IdentityKind.SERVICE) { "identityKind einer Dienstidentität: $ofService" }
    }

    private fun checkRoleEntry(run: Run, role: AccessReportEntry, roleId: UUID, assignment: UUID) {
        oracle(role.identityId == run.subject && role.identityKind == IdentityKind.PERSON && role.roleId == roleId &&
            role.roleName == "role-1" && role.offerId == null && role.targetId == null &&
            role.relationTypeId == null && role.assignmentId == assignment) { "Eintrag der Zuweisung: $role" }
        oracle(role.state == AssignmentState.ACTIVE && role.validFrom == FIXED_NOW && role.validTo == null &&
            role.origin.kind == ReportOriginKind.DIRECT && role.version == run.fixture.assignmentVersion(assignment)) {
            "Zustand und Herkunft der Zuweisung: $role"
        }
    }

    private fun checkAccessEntry(run: Run, access: AccessReportEntry, grant: UUID) {
        oracle(access.identityId == run.subject && access.offerId == run.offerA.offerId &&
            access.offerName == "offer-a" && access.targetId == run.target(1) && access.relationTypeId == "rel.a" &&
            access.assignmentId == grant && access.roleId == null && access.roleName == null) {
            "Eintrag des Zugriffs: $access"
        }
        oracle(access.state == AssignmentState.ACTIVE) { "Zustand des Zugriffs: $access" }
    }

    /** SPEC-313 Nr. 1: `byRole` nennt allein die Zuweisungen der Rolle, `byOffer` allein die Zugriffe der Art. */
    private fun filtersByRoleAndOffer(subject: AccessReportSubject) {
        val run = Run(subject)
        val (r1, r2) = run.roles
        with(run.fixture) {
            assignment(run.subject, r1)
            assignment(run.peer, r1)
            assignment(run.subject, r2)
            grant(run.subject, "rel.a", run.target(1))
            grant(run.peer, "rel.a", run.target(2))
            grant(run.subject, "rel.b", run.target(1))
        }
        val ofRole = run.byRole(r1).items
        oracle(ofRole.map { it.identityId }.toSet() == setOf(run.subject, run.peer) && ofRole.size == 2 &&
            ofRole.all { it.kind == ReportEntryKind.ROLE && it.roleId == r1 }) { "byRole: $ofRole" }
        val ofOther = run.byRole(r2).items
        oracle(ofOther.map { it.identityId } == listOf(run.subject) && ofOther.all { it.roleId == r2 }) {
            "byRole einer anderen Rolle: $ofOther"
        }
        val ofOffer = run.byOffer(run.offerA.offerId).items
        oracle(ofOffer.map { it.identityId }.toSet() == setOf(run.subject, run.peer) && ofOffer.size == 2 &&
            ofOffer.all { it.kind == ReportEntryKind.ACCESS && it.relationTypeId == "rel.a" &&
                it.offerId == run.offerA.offerId }) { "byOffer: $ofOffer" }
        val ofOtherOffer = run.byOffer(run.offerB.offerId).items
        oracle(ofOtherOffer.map { it.relationTypeId } == listOf("rel.b") &&
            ofOtherOffer.single().offerName == "offer-b") {
            "byOffer eines anderen Angebots: $ofOtherOffer"
        }
        oracle(run.byIdentity(run.peer).items.size == 2) { "byIdentity der anderen Identität" }
    }

    /** SPEC-313 Nr. 4: `SCHEDULED` und `ACTIVE` stehen; Beendete und `validTo` ≤ Abruf fehlen, an der Grenze. */
    private fun showsTheState(subject: AccessReportSubject) {
        val run = Run(subject)
        val (active, scheduled, revoked, lapsed, alive) = run.roles
        val planned = run.roles[5]
        val soon = FIXED_NOW.plusSeconds(1)
        with(run.fixture) {
            assignment(run.subject, active)
            assignment(run.subject, scheduled, validFrom = FIXED_NOW.plus(days(1)))
            endAssignment(assignment(run.subject, revoked))
            assignmentWith(run.subject, lapsed, validTo = FIXED_NOW)
            assignmentWith(run.subject, alive, validTo = soon)
        }
        val never = run.identity(uuid(0x2100), everActive = false)
        run.fixture.assignmentWith(never, planned)
        val shown = run.byIdentity().items.of(ReportEntryKind.ROLE).associate { it.roleId to it }
        oracle(shown.keys == setOf(active, scheduled, alive)) { "Zuweisungen im Bericht: ${shown.keys}" }
        oracle(shown.getValue(active).state == AssignmentState.ACTIVE && shown.getValue(alive).state ==
            AssignmentState.ACTIVE && shown.getValue(alive).validTo == soon) { "Zustand der aktiven: $shown" }
        val vorgemerkt = shown.getValue(scheduled)
        oracle(vorgemerkt.state == AssignmentState.SCHEDULED && vorgemerkt.validFrom == FIXED_NOW.plus(days(1))) {
            "Zustand der vorgemerkten: $vorgemerkt"
        }
        oracle(run.byIdentity(never).items.single().state == AssignmentState.SCHEDULED) {
            "Zuweisung einer Identität, die nie ACTIVE war"
        }
        oracle(run.byRole(lapsed).items.isEmpty() && run.byRole(revoked).items.isEmpty()) {
            "byRole nennt eine beendete Zuweisung"
        }
        with(run.fixture) {
            grant(run.subject, "rel.a", run.target(1))
            grant(run.subject, "rel.a", run.target(2), validFrom = FIXED_NOW.plus(days(1)))
            endGrant(grant(run.subject, "rel.a", run.target(3)))
        }
        val access = run.byOffer(run.offerA.offerId).items
        oracle(access.map { it.targetId }.toSet() == setOf(run.target(1), run.target(2)) && access.size == 2) {
            "byOffer nennt: ${access.map { it.targetId }}"
        }
        oracle(access.single { it.targetId == run.target(2) }.state == AssignmentState.SCHEDULED &&
            access.single { it.targetId == run.target(1) }.state == AssignmentState.ACTIVE) { "Zustand der Zugriffe" }
    }

    /** SPEC-313 Nr. 1, SPEC-126: `access.report.read` vor Existenz je Operation; unbekannt `OBJECT_NOT_FOUND`. */
    private fun needsThePermission(subject: AccessReportSubject) {
        val run = Run(subject)
        run.fixture.assignment(run.subject, run.roles[0])
        run.fixture.grant(run.subject, "rel.a", run.target(1))
        val without = run.reader.context("role.read", "access.offer.read", "deputy.read", "sod.conflict.read")
        val unknown = uuid(0x777)
        val denied = ErrorCode.ACCESS_DENIED
        val known = mapOf(
            "byIdentity" to { id: SecurityContext -> run.port.byIdentity(id, run.subject, null, null) },
            "byRole" to { id: SecurityContext -> run.port.byRole(id, run.roles[0], null, null) },
            "byOffer" to { id: SecurityContext -> run.port.byOffer(id, run.offerA.offerId, null, null) },
            "export" to { id: SecurityContext ->
                run.port.export(id, AccessReportFilter(run.subject, null, null))
            },
        )
        val missing = mapOf(
            "byIdentity" to { id: SecurityContext -> run.port.byIdentity(id, unknown, null, null) },
            "byRole" to { id: SecurityContext -> run.port.byRole(id, unknown, null, null) },
            "byOffer" to { id: SecurityContext -> run.port.byOffer(id, unknown, null, null) },
            "export" to { id: SecurityContext -> run.port.export(id, AccessReportFilter(null, unknown, null)) },
        )
        for ((name, call) in known) {
            expectCode(denied, "$name ohne access.report.read") { call(without) }
            oracle(runCatching { call(run.ctx) }.isSuccess) { "$name mit access.report.read" }
        }
        for ((name, call) in missing) {
            expectCode(denied, "$name einer unbekannten Kennung ohne access.report.read") { call(without) }
            expectCode(ErrorCode.OBJECT_NOT_FOUND, "$name einer unbekannten Kennung") { call(run.ctx) }
        }
        checksTheLimitOrder(run, without, unknown)
        val foreign = run.reader.context(READ, tenant = TENANT_B)
        for ((name, call) in known) expectCode(ErrorCode.OBJECT_NOT_FOUND, "$name im Mandanten B") { call(foreign) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "export einer unbekannten Identität") {
            run.port.export(run.ctx, AccessReportFilter(unknown, null, null))
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "export eines unbekannten Angebots") {
            run.port.export(run.ctx, AccessReportFilter(null, null, unknown))
        }
    }

    /** SPEC-314 Nr. 8 e): `limit` 0 nach der Berechtigung und vor der Existenz der Kennung und des Mandanten. */
    private fun checksTheLimitOrder(run: Run, without: SecurityContext, unknown: UUID) {
        val denied = ErrorCode.ACCESS_DENIED
        val schema = ErrorCode.SCHEMA_VALIDATION_FAILED
        val foreign = run.reader.context(READ, tenant = TENANT_B)
        expectCode(denied, "byIdentity mit limit 0 ohne access.report.read") {
            run.byIdentity(ctx = without, limit = 0)
        }
        expectCode(denied, "byRole mit limit 0 ohne access.report.read") {
            run.byRole(run.roles[0], without, limit = 0)
        }
        expectCode(denied, "byOffer mit limit 0 ohne access.report.read") {
            run.byOffer(run.offerA.offerId, without, limit = 0)
        }
        expectCode(schema, "byIdentity einer unbekannten Kennung mit limit 0") { run.byIdentity(unknown, limit = 0) }
        expectCode(schema, "byRole einer unbekannten Kennung mit limit 0") { run.byRole(unknown, limit = 0) }
        expectCode(schema, "byOffer einer unbekannten Kennung mit limit 0") { run.byOffer(unknown, limit = 0) }
        expectCode(schema, "byIdentity im Mandanten B mit limit 0") { run.byIdentity(ctx = foreign, limit = 0) }
        expectCode(schema, "byRole im Mandanten B mit limit 0") { run.byRole(run.roles[0], foreign, limit = 0) }
        expectCode(schema, "byOffer im Mandanten B mit limit 0") { run.byOffer(run.offerA.offerId, foreign, limit = 0) }
    }

    /** SPEC-313 Nr. 1: ohne Zuweisung und ohne Zugriff leer, kein Fehler; die Abrufe ändern nichts. */
    private fun isEmptyAndChangesNothing(subject: AccessReportSubject) {
        val run = Run(subject)
        val empty = run.byIdentity(run.peer)
        oracle(empty.items.isEmpty() && empty.nextCursor == null) { "byIdentity ohne Zuweisung und Zugriff: $empty" }
        oracle(run.byRole(run.roles[1]).items.isEmpty()) { "byRole ohne Zuweisung" }
        oracle(run.byOffer(run.offerB.offerId).items.isEmpty()) { "byOffer ohne Zugriff" }
        oracle(run.port.export(run.ctx, AccessReportFilter(run.peer, null, null)).entries.isEmpty()) { "export" }
        val assignment = run.fixture.assignmentWith(run.subject, run.roles[0], version = 4)
        val grant = run.fixture.grant(run.subject, "rel.a", run.target(1))
        val grantVersion = run.fixture.grantRecord(grant)?.version
        val before = run.byIdentity().items
        run.byRole(run.roles[0])
        run.byOffer(run.offerA.offerId)
        run.port.export(run.ctx, AccessReportFilter(run.subject, null, null))
        oracle(run.fixture.assignmentVersion(assignment) == 4L &&
            run.fixture.grantRecord(grant)?.version == grantVersion) { "Abrufe ändern die version" }
        oracle(run.byIdentity().items == before) { "Abrufe ändern den Bericht" }
        run.fixture.endAssignment(assignment)
        oracle(run.byIdentity(run.subject).items.of(ReportEntryKind.ROLE).isEmpty()) { "beendete Zuweisung im Bericht" }
    }

    /** SPEC-313 Nr. 5, SPEC-314 Nr. 8 e): aufsteigend nach Identität, Rolle bzw. Angebot, Kennung; seitenweise. */
    private fun ordersAndPages(subject: AccessReportSubject) {
        val run = Run(subject)
        val ids = listOf(UUID(Long.MIN_VALUE, 1), UUID(0, 0x500), UUID(0x7FFF_FFFF_FFFF_FFFFL, 1), UUID(-1L, -1L))
        val identities = ids.map { run.identity(it) }
        val (r1, r2, r3) = run.roles
        for ((n, id) in identities.withIndex()) {
            run.fixture.assignment(id, r1)
            run.fixture.grant(id, "rel.a", run.target(n.toLong()))
        }
        val ordered = identities.sortedWith(UNSIGNED_ID_ORDER)
        val byRole = run.byRole(r1)
        oracle(byRole.items.map { it.identityId } == ordered && byRole.nextCursor == null) { "byRole: $byRole" }
        val byOffer = run.byOffer(run.offerA.offerId)
        oracle(byOffer.items.map { it.identityId } == ordered && byOffer.nextCursor == null) { "byOffer: $byOffer" }
        val head = run.byRole(r1, limit = 3)
        oracle(head.items.map { it.identityId } == ordered.take(3) && head.nextCursor != null) { "erste Seite: $head" }
        val tail = run.byRole(r1, cursor = head.nextCursor, limit = 3)
        oracle(tail.items.map { it.identityId } == ordered.drop(3) && tail.nextCursor == null) { "zweite Seite: $tail" }
        oracle(run.byRole(r1, limit = 4).nextCursor == null) { "nextCursor bei genau limit Einträgen" }
        val offerHead = run.byOffer(run.offerA.offerId, limit = 1)
        oracle(offerHead.items.size == 1 && offerHead.nextCursor != null) { "byOffer mit limit 1: $offerHead" }
        with(run.fixture) {
            for (role in listOf(r2, r3)) assignment(identities[1], role)
            grant(identities[1], "rel.b", run.target(9))
            for (n in 20L..23L) grant(identities[1], "rel.a", run.target(n))
        }
        val own = run.byIdentity(identities[1]).items
        val roleIds = own.of(ReportEntryKind.ROLE).map { it.roleId!! }
        oracle(roleIds == roleIds.sortedWith(UNSIGNED_ID_ORDER) && roleIds.size == 3) {
            "Ordnung der Rollen: $roleIds"
        }
        val access = own.of(ReportEntryKind.ACCESS)
        val byOfferThenId = compareBy<AccessReportEntry, UUID>(UNSIGNED_ID_ORDER) { it.offerId!! }
            .thenBy(UNSIGNED_ID_ORDER) { it.assignmentId }
        oracle(access == access.sortedWith(byOfferThenId) && access.size == 6) {
            "Ordnung der Zugriffe nach Angebot und assignmentId: ${access.map { it.offerId to it.assignmentId }}"
        }
        val mixed = access + own.of(ReportEntryKind.ROLE)
        oracle(own == mixed) { "byIdentity ordnet ACCESS vor ROLE: $own" }
        val paged = run.all { cursor, limit -> run.byIdentity(identities[1], cursor = cursor, limit = limit) }
        oracle(paged == mixed) { "die Seiten von byIdentity ergeben den Bericht: $paged" }
        val filter = AccessReportFilter(identities[1], null, null)
        oracle(run.port.export(run.ctx, filter).entries == mixed) { "der Export ordnet ACCESS vor ROLE" }
        limitsTheViews(run, r1)
    }

    /** SPEC-288: `limit` ohne Angabe, 0, negativ und über der Obergrenze an drei Sichten mit mehr als 100 Einträgen. */
    private fun limitsTheViews(run: Run, role: UUID) {
        repeat(DEFAULT_LIMIT) {
            val id = run.identity(UUID(0, 0x7000L + it))
            run.fixture.assignment(id, role)
            run.fixture.grant(id, "rel.a", run.target(100L + it))
        }
        val roleTotal = run.byRole(role, limit = MAX_LIMIT).items.size
        checksTheLimit("byRole", roleTotal) { limit ->
            val page = run.byRole(role, limit = limit)
            page.items.size to (page.nextCursor != null)
        }
        val offerTotal = run.byOffer(run.offerA.offerId, limit = MAX_LIMIT).items.size
        checksTheLimit("byOffer", offerTotal) { limit ->
            val page = run.byOffer(run.offerA.offerId, limit = limit)
            page.items.size to (page.nextCursor != null)
        }
        val big = run.identity(UUID(0, 0x7F00))
        repeat(DEFAULT_LIMIT + 1) {
            val extra = run.fixture.role(roleDefinition("big-$it", listOf(run.cast.approver.actor)))
            run.fixture.assignment(big, extra.roleId)
        }
        checksTheLimit("byIdentity", DEFAULT_LIMIT + 1) { limit ->
            val page = run.byIdentity(big, limit = limit)
            page.items.size to (page.nextCursor != null)
        }
    }

    /** SPEC-313 Nr. 5, SPEC-314 Nr. 8 a): derselbe Inhalt wie die Sichten; genau ein Feld im Filter. */
    private fun exports(subject: AccessReportSubject) {
        val run = Run(subject)
        val (r1, r2) = run.roles
        with(run.fixture) {
            assignment(run.subject, r1)
            assignment(run.subject, r2)
            assignment(run.peer, r1)
            grant(run.subject, "rel.a", run.target(1))
            grant(run.peer, "rel.a", run.target(2))
        }
        val cases = mapOf(
            AccessReportFilter(run.subject, null, null) to run.all { c, l -> run.byIdentity(cursor = c, limit = l) },
            AccessReportFilter(null, r1, null) to run.all { c, l -> run.byRole(r1, cursor = c, limit = l) },
            AccessReportFilter(null, null, run.offerA.offerId) to
                run.all { c, l -> run.byOffer(run.offerA.offerId, cursor = c, limit = l) },
        )
        for ((filter, entries) in cases) {
            val report = run.port.export(run.ctx, filter)
            oracle(report.tenantId.value == TENANT_A && report.generatedAt == FIXED_NOW && report.filter == filter) {
                "Kopf des Exports: $report"
            }
            oracle(report.entries == entries && entries.isNotEmpty()) {
                "Einträge des Exports zu $filter: ${report.entries}"
            }
        }
        val schema = ErrorCode.SCHEMA_VALIDATION_FAILED
        val forms = mapOf(
            "kein Feld" to AccessReportFilter(null, null, null),
            "Identität und Rolle" to AccessReportFilter(run.subject, r1, null),
            "Identität und Angebot" to AccessReportFilter(run.subject, null, run.offerA.offerId),
            "Rolle und Angebot" to AccessReportFilter(null, r1, run.offerA.offerId),
            "drei Felder" to AccessReportFilter(run.subject, r1, run.offerA.offerId),
        )
        for ((label, filter) in forms) {
            expectCode(schema, "export mit $label") { run.port.export(run.ctx, filter) }
        }
    }

    /** SPEC-313 Nr. 2: `version` des Eintrags ist die des Datensatzes von Zuweisung und Zugriff. */
    private fun carriesTheVersion(subject: AccessReportSubject) {
        val run = Run(subject)
        val first = run.fixture.assignmentWith(run.subject, run.roles[0], version = 7)
        val second = run.fixture.assignmentWith(run.subject, run.roles[1], version = 12)
        val grant = run.fixture.grant(run.subject, "rel.a", run.target(1))
        val entries = run.byIdentity().items
        val versions = entries.of(ReportEntryKind.ROLE).associate { it.assignmentId to it.version }
        oracle(versions == mapOf(first to 7L, second to 12L)) { "version der Zuweisungen: $versions" }
        oracle(entries.of(ReportEntryKind.ACCESS).single().version == run.fixture.grantRecord(grant)?.version) {
            "version des Zugriffs: ${entries.of(ReportEntryKind.ACCESS)}"
        }
        oracle(run.byRole(run.roles[1]).items.single().version == 12L) { "version in byRole" }
    }
    private fun carriesOriginsAndExceptions(subject: AccessReportSubject) {
        val run = Run(subject)
        val roles = run.roles.take(2)
        val rule = SodRuleSeed("report-package", "report-rule", roles, "v1")
        run.fixture.sodRule(rule)
        val until = FIXED_NOW.plusSeconds(60)
        val officer = run.cast.approver.context("sod.exception.approve")
        val exception = run.fixture.reportException(officer, run.subject, rule, until)
        val relation = ResourceRef.Relation(run.subject, "rel.a", run.target(1))
        run.fixture.existingRelation(relation)
        oracle(run.fixture.relationExists(relation)) { "die bestehende Relation fehlt im Aufbau" }
        roles.forEach { run.fixture.assignment(run.subject, it) }
        val reportException = ReportException(exception.exceptionId, rule.packageId, rule.sodRuleId, until)
        checkReportEntries(run, roles, relation, listOf(reportException))
        run.fixture.setNow(until)
        checkReportEntries(run, roles, relation, emptyList())
        oracle(run.fixture.relationExists(relation)) { "der Bericht hat die bestehende Relation gelöscht" }
    }

    private fun checkReportEntries(
        run: Run,
        roles: List<UUID>,
        relation: ResourceRef.Relation,
        exceptions: List<ReportException>,
    ) {
        val identityEntries = run.byIdentity().items
        val roleEntries = roles.map { run.byRole(it).items.single() }
        val access = run.byOffer(run.offerA.offerId).items.single()
        val byRoleId = roleEntries.sortedWith(compareBy(UNSIGNED_ID_ORDER) { requireNotNull(it.roleId) })
        oracle(identityEntries == listOf(access) + byRoleId) {
            "die Sichten enthalten nicht dieselben Einträge in der Reihenfolge ACCESS, ROLE"
        }
        val filter = AccessReportFilter(run.subject, null, null)
        oracle(run.port.export(run.ctx, filter).entries == identityEntries) { "der Export weicht von der Sicht ab" }
        oracle(roleEntries.all { it.exceptions == exceptions }) { "die Rollen zeigen unpassende SoD-Ausnahmen" }
        oracle(access.origin.kind == ReportOriginKind.PREEXISTING && access.version == null &&
            access.validFrom == null && access.validTo == null && access.exceptions.isEmpty() &&
            access.state == AssignmentState.ACTIVE && access.targetId == relation.targetId &&
            access.relationTypeId == relation.relationTypeId) { "die bestehende Relation ist kein PREEXISTING-Zugriff" }
    }

    private fun carriesGrantValidity(subject: AccessReportSubject) {
        val run = Run(subject)
        val from = FIXED_NOW.minusSeconds(30)
        val to = FIXED_NOW.plusSeconds(60)
        val grant = run.fixture.grant(run.subject, "rel.a", run.target(1), from, to)
        val relation = ResourceRef.Relation(run.subject, "rel.a", run.target(1))
        val original = run.fixture.grantRecord(grant)
        oracle(original?.state == AssignmentState.ACTIVE && run.fixture.relationExists(relation)) {
            "der Aufbau enthält einen laufenden Zugriff und seine Relation"
        }
        run.fixture.setNow(to.minusSeconds(1))
        val before = run.byOffer(run.offerA.offerId).items.single()
        oracle(before.assignmentId == grant && before.validFrom == from && before.validTo == to &&
            before.state == AssignmentState.ACTIVE) { "Berichtsfelder des laufenden Zugriffs" }
        run.fixture.setNow(to)
        oracle(run.byIdentity().items.isEmpty() && run.byOffer(run.offerA.offerId).items.isEmpty()) {
            "der abgelaufene Zugriff steht auf der Grenze im Bericht"
        }
        val filter = AccessReportFilter(null, null, run.offerA.offerId)
        oracle(run.port.export(run.ctx, filter).entries.isEmpty()) { "der Export nennt den abgelaufenen Zugriff" }
        oracle(run.fixture.grantRecord(grant) == original && run.fixture.relationExists(relation)) {
            "der Bericht hat den Datensatz oder die Relation geändert"
        }
    }

}
