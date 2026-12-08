package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.TargetChangeKind
import io.github.pt9912.openiam.iam.api.TargetChangeState
import io.github.pt9912.openiam.iam.api.TargetChangeView
import io.github.pt9912.openiam.iam.api.TargetDerivationState
import io.github.pt9912.openiam.iam.api.TargetDerivationView
import io.github.pt9912.openiam.iam.api.TargetMapping
import java.util.UUID

/** Der wirksame Stand einer Art: die Version und der Inhalt (die Abbildung bzw. die Einstellung der Erstübernahme). */
internal data class Stand(val version: Long, val content: Any?)

/** Die Operationen einer Art von `TargetChange`, wie `TargetMappingPort` und `TargetAdoptionPort` sie gleich führen. */
internal class KindOps(
    val kind: TargetChangeKind,
    val propose: String,
    val approve: String,
    val initial: Any?,
    val applied: (Int) -> Any?,
    val proposedMapping: (Int) -> TargetMapping?,
    val read: (SecurityContext, String) -> Stand,
    val proposeChange: (SecurityContext, String, Long, Int, String) -> UUID,
    val openChange: (SecurityContext, String) -> TargetChangeView?,
    val derivation: (SecurityContext, String, String?, Int?) -> TargetDerivationView?,
    val approveChange: (SecurityContext, UUID, Long, String) -> Unit,
    val rejectChange: (SecurityContext, UUID, Long, String) -> Unit,
    val withdrawChange: (SecurityContext, UUID, Long, String) -> Unit,
    val resume: (SecurityContext, UUID, String) -> Unit,
)

internal fun mappingOps(s: TargetConfigSubject): KindOps = s.mapping.let { p ->
    KindOps(
        TargetChangeKind.MAPPING, "provisioning.mapping.change", "provisioning.mapping.approve", null,
        { s.fixture.mapping(it) }, { s.fixture.mapping(it) },
        { c, t -> p.read(c, t).let { Stand(it.mappingVersion, it.mapping) } },
        { c, t, v, n, id -> p.proposeMapping(c, t, s.fixture.mapping(n), v, id) },
        p::openChange, p::readDerivation, p::approve, p::reject, p::withdraw, p::resumeDerivation,
    )
}

internal fun adoptionOps(s: TargetConfigSubject): KindOps = s.adoption.let { p ->
    KindOps(
        TargetChangeKind.AUTO_ADOPT, "provisioning.adoption.configure", "provisioning.adoption.approve", false,
        { true }, { null },
        { c, t -> p.read(c, t).let { Stand(it.version, it.enabled) } },
        { c, t, v, _, id -> p.proposeAutomaticAdoption(c, t, v, id) },
        p::openChange, p::readDerivation, p::approve, p::reject, p::withdraw, p::resumeDerivation,
    )
}

/**
 * Die Szenarien der Änderung der Zielkonfiguration (SPEC-408), die `TargetMappingPort` und `TargetAdoptionPort`
 * gleich verlangen: Vorlegen, Freigeben, Ablehnen, Zurückziehen, Neuableitung und `commandId`. [kind] wählt die Art,
 * die der Aufruf prüft; die andere Art dient dem Gegenbeispiel (eine Änderung gilt je Ziel über beide Arten,
 * Kennungen der anderen Art sind unbekannt).
 */
internal class TargetChangeScenarios(private val subject: TargetConfigSubject, kind: TargetChangeKind) {
    private val fixture = subject.fixture
    private val ops = if (kind == TargetChangeKind.MAPPING) mappingOps(subject) else adoptionOps(subject)
    private val other = if (kind == TargetChangeKind.MAPPING) adoptionOps(subject) else mappingOps(subject)
    private val cast = run { fixture.reset(); Cast(fixture) }
    private var counter = 0
    private var fresh = 0

    init {
        listOf("t-1", "t-2", "t-3").forEach { fixture.target(it) }
        fixture.target("t-aws", autoAdoption = false)
    }

    private val denied = ErrorCode.ACCESS_DENIED
    private val notFound = ErrorCode.OBJECT_NOT_FOUND
    private val conflict = ErrorCode.OBJECT_VERSION_CONFLICT

    private fun cmd() = "cmd-${++counter}"

    private fun proposing() = cast.proposer.context(ops.propose)

    private fun approving() = cast.approver.context(ops.approve)

    private fun reader(o: KindOps = ops) = cast.third.context(o.approve)

    /** Ein zweiter Principal derselben Identität des Vorlegenden: dieselbe Person nach SPEC-348 Nr. 5. */
    private val twin = Member("proposer-twin", cast.proposer.identityId, cast.proposer.person).also {
        fixture.link(it.actor, it.identityId)
    }

    private fun member(kind: IdentityKind = IdentityKind.PERSON): Member {
        val n = ++fresh
        return cast.member("fresh-$n", "person-fresh-$n", kind)
    }

    private fun propose(
        target: String = "t-1",
        expected: Long = 0,
        n: Int = 1,
        c: SecurityContext = proposing(),
        commandId: String = cmd(),
    ) = ops.proposeChange(c, target, expected, n, commandId)

    private fun stand(target: String = "t-1", o: KindOps = ops) = o.read(reader(o), target)

    private fun open(target: String = "t-1", o: KindOps = ops) = o.openChange(reader(o), target)

    private fun derivation(target: String = "t-1", o: KindOps = ops) = o.derivation(reader(o), target, null, null)

    /** Die offene Änderung [id] des Ziels: `PENDING` mit der erwarteten Art; ihre `version` ist die der Änderung. */
    private fun pendingOf(id: UUID, target: String = "t-1", o: KindOps = ops): TargetChangeView {
        val view = o.openChange(reader(o), target)
        oracle(view != null && view.changeId == id && view.state == TargetChangeState.PENDING && view.kind == o.kind) {
            "openChange nach dem Vorlegen: $view"
        }
        return view!!
    }

    private fun approve(id: UUID, version: Long, c: SecurityContext = approving(), commandId: String = cmd()) =
        ops.approveChange(c, id, version, commandId)

    /** Gibt die offene Änderung der anderen Art frei, durch den Principal, der dazu berechtigt ist. */
    private fun approveOther(id: UUID, target: String) =
        other.approveChange(cast.approver.context(other.approve), id, pendingOf(id, target, other).version, cmd())

    private fun noPendingChange(what: String, target: String = "t-1", o: KindOps = ops) {
        val view = open(target, o)
        oracle(view == null) { "$what: openChange liefert $view" }
    }

    /** Die Abweisung mit der Version der Änderung und der um eins höheren (die Version nach einem Übergang). */
    private fun refusedAfter(what: String, version: Long, call: (Long) -> Unit) {
        expectCode(ErrorCode.OBJECT_VERSION_CONFLICT, "$what mit alter Version $version") { call(version) }
        val next = expectRejected("$what mit gespeicherter Version ${version + 1}") { call(version + 1) }
        oracle(next.code != ErrorCode.OBJECT_VERSION_CONFLICT) { "$what speichert den Versionsschritt nicht" }
    }

    /** SPEC-408 Nr. 1 und 2: die Änderung ist `PENDING`; bis zur Freigabe gilt der wirksame Stand. */
    fun proposesPending() {
        val id = propose(n = 1)
        val view = pendingOf(id)
        oracle(view.targetId == "t-1" && view.baseVersion == 0L && view.version == 1L) { "Änderung: $view" }
        val by = view.requestedBy
        oracle(by.issuer == ISSUER && by.principalId == cast.proposer.name &&
            by.identityId == cast.proposer.identityId && by.personId != null) { "requestedBy: $by" }
        oracle(view.requestedAt == FIXED_NOW && view.decidedBy == null && view.decidedAt == null &&
            view.expiredBy == null) { "Änderung vor der Entscheidung: $view" }
        oracle(view.mapping == ops.proposedMapping(1)) { "mapping der Änderung: ${view.mapping}" }
        if (ops.kind == TargetChangeKind.AUTO_ADOPT) {
            oracle(view.releasedFields.isEmpty()) { "releasedFields bei AUTO_ADOPT: ${view.releasedFields}" }
        }
        oracle(stand() == Stand(0, ops.initial)) { "wirksamer Stand vor der Freigabe: ${stand()}" }
        oracle(derivation() == null) { "readDerivation vor der Freigabe: ${derivation()}" }
        oracle(open("t-2") == null) { "openChange eines anderen Ziels: ${open("t-2")}" }
        oracle(open(o = other) == null) { "openChange der anderen Art: ${open(o = other)}" }
    }

    /** SPEC-408 Nr. 5 b), c), Nr. 7: `APPROVE` wirkt mit Version `baseVersion` + 1 und Neuableitung, `REJECT` nicht. */
    fun appliesOrRejects() {
        val first = propose(n = 2)
        approve(first, pendingOf(first).version)
        oracle(stand() == Stand(1, ops.applied(2))) { "Stand nach APPROVE: ${stand()}" }
        noPendingChange("nach APPROVE")
        val d1 = derivation()
        oracle(d1 != null && d1.changeId == first && d1.kind == ops.kind && d1.state == TargetDerivationState.RUNNING &&
            d1.failedCount == 0L && d1.failures.isEmpty() && !d1.restrictedToReadable && d1.nextCursor == null) {
            "readDerivation nach APPROVE: $d1"
        }
        val second = propose(expected = 1, n = 3)
        val pending = pendingOf(second)
        oracle(pending.baseVersion == 1L) { "baseVersion nach der Freigabe: ${pending.baseVersion}, erwartet 1" }
        ops.rejectChange(approving(), second, pending.version, cmd())
        noPendingChange("nach REJECT")
        oracle(stand() == Stand(1, ops.applied(2))) { "REJECT ändert den Stand: ${stand()}" }
        oracle(derivation()?.changeId == first) { "REJECT legt eine Neuableitung an: ${derivation()}" }
        val third = propose(expected = 1, n = 4)
        approve(third, pendingOf(third).version)
        oracle(stand() == Stand(2, ops.applied(4))) { "Stand nach der zweiten Freigabe: ${stand()}" }
        oracle(derivation()?.changeId == third) { "Neuableitung nach der zweiten Freigabe: ${derivation()}" }
        oracle(stand(o = other) == Stand(0, other.initial)) { "APPROVE ändert die andere Art: ${stand(o = other)}" }
        oracle(derivation(o = other) == null) { "APPROVE legt eine Neuableitung der anderen Art an" }
    }

    /** SPEC-408 Nr. 5 b), c), Nr. 6: Bedingung (SPEC-348 Nr. 2) vor dem Personenvergleich; nicht bei `propose`. */
    fun needsASecondPerson() {
        val id = propose()
        val v = pendingOf(id).version
        fun approveBy(c: SecurityContext) = approve(id, v, c)
        fun rejectBy(c: SecurityContext) = ops.rejectChange(c, id, v, cmd())
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "approve durch den Principal") {
            approveBy(cast.proposer.context(ops.approve))
        }
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "approve durch einen anderen Principal derselben Identität") {
            approveBy(twin.context(ops.approve))
        }
        val missing = ErrorCode.IDENTITY_CONTEXT_MISSING
        expectCode(missing, "approve ohne Identität des Principals") {
            approveBy(cast.approver.context(ops.approve, identified = false))
        }
        expectCode(missing, "approve durch den Principal des Vorlegenden ohne seine Identität") {
            approveBy(cast.proposer.context(ops.approve, identified = false))
        }
        expectCode(missing, "reject ohne Identität des Principals") {
            rejectBy(cast.approver.context(ops.approve, identified = false))
        }
        val service = member(IdentityKind.SERVICE)
        val left = member().also { fixture.identity(IdentitySeed(it.identityId, it.person, assignable = false)) }
        val never = member().also { fixture.identity(IdentitySeed(it.identityId, it.person, everActive = false)) }
        for ((label, m) in listOf("der Art SERVICE" to service, "in DISABLED mit LEFT" to left,
            "die nie ACTIVE war" to never)) {
            expectCode(denied, "approve durch eine Identität $label") { approveBy(m.context(ops.approve)) }
            expectCode(denied, "reject durch eine Identität $label") { rejectBy(m.context(ops.approve)) }
        }
        oracle(open()?.changeId == id && stand() == Stand(0, ops.initial)) { "die Abweisungen ändern die Änderung" }
        val sibling = cast.sameAsProposer
        approveBy(sibling.context(ops.approve))
        oracle(stand().version == 1L) { "approve durch eine zweite Identität der Art PERSON: ${stand()}" }
        rejectsOwnProposal()
        needsNoIdentityToProposeAndWithdraw()
    }

    private fun rejectsOwnProposal() {
        val id = propose("t-2")
        val version = pendingOf(id, "t-2").version
        ops.rejectChange(cast.proposer.context(ops.approve), id, version, cmd())
        noPendingChange("Ablehnung durch den berechtigten Vorlegenden", "t-2")
        oracle(stand("t-2") == Stand(0, ops.initial) && derivation("t-2") == null) {
            "die Selbstablehnung ändert den wirksamen Stand oder startet eine Neuableitung"
        }
    }

    /** SPEC-408 Nr. 6: allein `APPROVE` und `REJECT` sind entscheidende Handlungen; `propose` und `withdraw` nicht. */
    private fun needsNoIdentityToProposeAndWithdraw() {
        val unidentified = cast.proposer.context(ops.propose, identified = false)
        val id = propose("t-3", expected = 0, c = unidentified)
        val v = pendingOf(id, "t-3").version
        ops.withdrawChange(unidentified, id, v, cmd())
        noPendingChange("nach withdraw ohne Identität", "t-3")
    }

    private val none get() = cast.other.context()
    private val onlyApprove get() = cast.other.context(ops.approve)
    private val onlyPropose get() = cast.other.context(ops.propose)
    private val otherKind get() = cast.other.context(other.propose, other.approve)
    private val unknown = uuid(0x999)

    /** SPEC-408 Nr. 4 und 5: jede Operation verlangt die Berechtigung der Art vor Ziel und Änderung. */
    fun needsThePermission() {
        val id = propose()
        val v = pendingOf(id).version
        deniesWithoutPermission(id, v)
        deniesTheWrongPermission(id, v)
        findsOnlyWithPermission(id, v)
        staysInTenant(id, v)
        approve(id, v)
        val derived = derivation()!!
        val inB = cast.third.context(ops.approve, ops.propose, tenant = TENANT_B)
        expectCode(notFound, "resumeDerivation im Mandanten B") { ops.resume(inB, derived.derivationId, cmd()) }
        expectCode(denied, "resumeDerivation ohne Berechtigung") { ops.resume(none, derived.derivationId, cmd()) }
        expectCode(denied, "resumeDerivation mit der Berechtigung zum Vorlegen") {
            ops.resume(onlyPropose, derived.derivationId, cmd())
        }
        expectCode(denied, "resumeDerivation mit den Berechtigungen der anderen Art") {
            ops.resume(otherKind, derived.derivationId, cmd())
        }
    }

    private fun deniesWithoutPermission(id: UUID, v: Long) {
        val blind = cast.other.context(identified = false)
        expectCode(denied, "approve ohne Berechtigung und ohne Identität") { approve(id, v, blind) }
        expectCode(denied, "reject ohne Berechtigung und ohne Identität") { ops.rejectChange(blind, id, v, cmd()) }
        for ((label, c) in listOf("ohne Berechtigung" to none, "mit den Berechtigungen der anderen Art" to otherKind)) {
            expectCode(denied, "propose $label") { propose("t-2", c = c) }
            expectCode(denied, "propose eines unbekannten Ziels $label") { propose("t-x", c = c) }
            expectCode(denied, "approve $label") { approve(id, v, c) }
            expectCode(denied, "approve einer unbekannten Änderung $label") { approve(unknown, v, c) }
            expectCode(denied, "reject $label") { ops.rejectChange(c, id, v, cmd()) }
            expectCode(denied, "reject einer unbekannten Änderung $label") { ops.rejectChange(c, unknown, v, cmd()) }
            expectCode(denied, "withdraw $label") { ops.withdrawChange(c, id, v, cmd()) }
            expectCode(denied, "withdraw einer unbekannten Änderung $label") {
                ops.withdrawChange(c, unknown, v, cmd())
            }
            expectCode(denied, "read $label") { ops.read(c, "t-1") }
            expectCode(denied, "read eines unbekannten Ziels $label") { ops.read(c, "t-x") }
            expectCode(denied, "openChange $label") { ops.openChange(c, "t-1") }
            expectCode(denied, "openChange eines unbekannten Ziels $label") { ops.openChange(c, "t-x") }
            expectCode(denied, "readDerivation $label") { ops.derivation(c, "t-1", null, null) }
            expectCode(denied, "readDerivation eines unbekannten Ziels $label") { ops.derivation(c, "t-x", null, null) }
            expectCode(denied, "resumeDerivation einer unbekannten Neuableitung $label") {
                ops.resume(c, unknown, cmd())
            }
        }
    }

    private fun deniesTheWrongPermission(id: UUID, v: Long) {
        expectCode(denied, "propose mit der Berechtigung zum Freigeben") { propose("t-2", c = onlyApprove) }
        expectCode(denied, "withdraw mit der Berechtigung zum Freigeben") {
            ops.withdrawChange(onlyApprove, id, v, cmd())
        }
        expectCode(denied, "approve mit der Berechtigung zum Vorlegen") {
            approve(id, v, cast.approver.context(ops.propose))
        }
        expectCode(denied, "reject mit der Berechtigung zum Vorlegen") {
            ops.rejectChange(cast.approver.context(ops.propose), id, v, cmd())
        }
        for ((label, c) in listOf("zum Freigeben" to onlyApprove, "zum Vorlegen" to onlyPropose)) {
            oracle(ops.read(c, "t-1") == Stand(0, ops.initial)) { "read mit der Berechtigung $label" }
            oracle(ops.openChange(c, "t-1")?.changeId == id) { "openChange mit der Berechtigung $label" }
            oracle(ops.derivation(c, "t-1", null, null) == null) { "readDerivation mit der Berechtigung $label" }
        }
    }

    private fun findsOnlyWithPermission(id: UUID, v: Long) {
        expectCode(notFound, "propose eines unbekannten Ziels") { propose("t-x") }
        expectCode(notFound, "approve einer unbekannten Änderung") { approve(unknown, v) }
        expectCode(notFound, "reject einer unbekannten Änderung") { ops.rejectChange(approving(), unknown, v, cmd()) }
        expectCode(notFound, "withdraw einer unbekannten Änderung") {
            ops.withdrawChange(proposing(), unknown, v, cmd())
        }
        expectCode(notFound, "read eines unbekannten Ziels") { ops.read(onlyApprove, "t-x") }
        expectCode(notFound, "openChange eines unbekannten Ziels") { ops.openChange(onlyApprove, "t-x") }
        expectCode(notFound, "readDerivation eines unbekannten Ziels") {
            ops.derivation(onlyApprove, "t-x", null, null)
        }
    }

    private fun staysInTenant(id: UUID, v: Long) {
        val inB = cast.third.context(ops.approve, ops.propose, tenant = TENANT_B)
        expectCode(notFound, "read im Mandanten B") { ops.read(inB, "t-1") }
        expectCode(notFound, "openChange im Mandanten B") { ops.openChange(inB, "t-1") }
        expectCode(notFound, "propose im Mandanten B") { ops.proposeChange(inB, "t-1", 0, 1, cmd()) }
        expectCode(notFound, "approve im Mandanten B") { approve(id, v, inB) }
        expectCode(notFound, "readDerivation im Mandanten B") { ops.derivation(inB, "t-1", null, null) }
        expectCode(notFound, "reject im Mandanten B") { ops.rejectChange(inB, id, v, cmd()) }
        expectCode(notFound, "withdraw im Mandanten B") { ops.withdrawChange(inB, id, v, cmd()) }
        oracle(pendingOf(id).version == v) { "die Aufrufe im Mandanten B ändern die Änderung" }
    }

    /**
     * SPEC-408 Nr. 4, Nr. 5 d): Zurückziehen allein durch den Principal des Vorlegens; jeder andere Übergang aus einem
     * Endzustand ist abgewiesen, der Zustand geht der Vier-Augen-Regel und der Urheberschaft voraus.
     */
    fun keepsTheStates() {
        val id = propose()
        val v = pendingOf(id).version
        expectCode(denied, "withdraw durch einen anderen Principal") {
            ops.withdrawChange(cast.other.context(ops.propose), id, v, cmd())
        }
        expectCode(denied, "withdraw durch einen anderen Principal derselben Identität") {
            ops.withdrawChange(twin.context(ops.propose), id, v, cmd())
        }
        oracle(open()?.changeId == id) { "die Abweisungen lassen die Änderung nicht PENDING" }
        ops.withdrawChange(proposing(), id, v, cmd())
        noPendingChange("nach withdraw")
        refusedAfter("approve nach WITHDRAWN", v) { approve(id, it) }
        refusedAfter("reject nach WITHDRAWN", v) { ops.rejectChange(approving(), id, it, cmd()) }
        refusedAfter("withdraw nach WITHDRAWN", v) { ops.withdrawChange(proposing(), id, it, cmd()) }
        for (version in listOf(v, v + 1)) {
            val late = expectRejected("approve durch den Vorlegenden nach WITHDRAWN mit Version $version") {
                approve(id, version, cast.proposer.context(ops.approve))
            }
            oracle(late.code != ErrorCode.FOUR_EYES_VIOLATION) { "der Zustand geht der Vier-Augen-Regel voraus" }
            val foreign = expectRejected("withdraw durch einen anderen Principal nach WITHDRAWN, Version $version") {
                ops.withdrawChange(cast.other.context(ops.propose), id, version, cmd())
            }
            oracle(foreign.code != denied) { "der Zustand geht der Urheberschaft voraus (SPEC-408 Nr. 5 d))" }
        }
        oracle(stand() == Stand(0, ops.initial) && derivation() == null) { "die Abweisungen wirken" }
        val second = propose()
        val v2 = pendingOf(second).version
        approve(second, v2)
        refusedAfter("approve nach APPLIED", v2) { approve(second, it) }
        refusedAfter("reject nach APPLIED", v2) { ops.rejectChange(approving(), second, it, cmd()) }
        refusedAfter("withdraw nach APPLIED", v2) { ops.withdrawChange(proposing(), second, it, cmd()) }
        oracle(stand() == Stand(1, ops.applied(1)) && derivation()?.changeId == second) {
            "die Abweisungen nach APPLIED wirken: ${stand()}, ${derivation()}"
        }
        val third = propose(expected = 1)
        val v3 = pendingOf(third).version
        ops.rejectChange(approving(), third, v3, cmd())
        refusedAfter("approve nach REJECTED", v3) { approve(third, it) }
        refusedAfter("reject nach REJECTED", v3) { ops.rejectChange(approving(), third, it, cmd()) }
        refusedAfter("withdraw nach REJECTED", v3) { ops.withdrawChange(proposing(), third, it, cmd()) }
        oracle(stand() == Stand(1, ops.applied(1))) { "die Abweisungen nach REJECTED wirken: ${stand()}" }
    }

    /** SPEC-408 Nr. 2 d): je Ziel eine Änderung `PENDING` über beide Arten; jeder Ausgang gibt das Ziel frei. */
    fun allowsOnePendingChange() {
        val first = propose()
        val stranger = cast.other.context(ops.propose)
        expectRejected("zweites Vorlegen derselben Art") { propose() }
        expectRejected("Vorlegen durch einen anderen Principal") { propose(c = stranger) }
        expectRejected("Vorlegen der anderen Art bei offener Änderung") {
            other.proposeChange(cast.other.context(other.propose), "t-1", 0, 1, cmd())
        }
        expectCode(conflict, "Vorlegen mit falscher Version bei offener Änderung") { propose(expected = 1) }
        oracle(pendingOf(first).changeId == first) { "die Abweisungen ändern die offene Änderung" }
        val onOther = propose("t-2")
        pendingOf(onOther, "t-2")
        val otherKind = other.proposeChange(cast.other.context(other.propose), "t-3", 0, 1, cmd())
        pendingOf(otherKind, "t-3", other)
        ops.withdrawChange(proposing(), first, pendingOf(first).version, cmd())
        val second = propose()
        pendingOf(second)
        ops.rejectChange(approving(), second, pendingOf(second).version, cmd())
        val third = propose()
        approve(third, pendingOf(third).version)
        val fourth = propose(expected = 1)
        pendingOf(fourth)
    }

    /**
     * SPEC-408 Nr. 5: beim Vorlegen Berechtigung, Ziel, Version, offene Änderung; beim Entscheiden Berechtigung,
     * Änderung, Version, dann Bedingung und Personenvergleich; die Art der Kennung gehört zur Existenz.
     */
    fun checksTheOrder() {
        val none = cast.other.context()
        expectCode(denied, "propose eines unbekannten Ziels ohne Berechtigung") { propose("t-x", c = none) }
        expectCode(notFound, "propose eines unbekannten Ziels mit falscher Version") { propose("t-x", expected = 5) }
        expectCode(conflict, "propose mit falscher Version") { propose(expected = 1) }
        oracle(open() == null) { "propose mit falscher Version legt eine Änderung an: ${open()}" }
        val id = propose()
        val v = pendingOf(id).version
        val wrong = v + 5
        expectCode(notFound, "approve einer unbekannten Änderung") { approve(uuid(0x999), v) }
        expectCode(conflict, "approve mit falscher Version") { approve(id, wrong) }
        expectCode(conflict, "approve durch den Vorlegenden mit falscher Version") {
            approve(id, wrong, cast.proposer.context(ops.approve))
        }
        expectCode(conflict, "approve ohne Identität mit falscher Version") {
            approve(id, wrong, cast.approver.context(ops.approve, identified = false))
        }
        expectCode(conflict, "reject mit falscher Version") { ops.rejectChange(approving(), id, wrong, cmd()) }
        expectCode(conflict, "reject ohne Identität mit falscher Version") {
            ops.rejectChange(cast.approver.context(ops.approve, identified = false), id, wrong, cmd())
        }
        expectCode(conflict, "withdraw mit falscher Version") { ops.withdrawChange(proposing(), id, wrong, cmd()) }
        expectCode(conflict, "withdraw durch einen anderen Principal mit falscher Version") {
            ops.withdrawChange(cast.other.context(ops.propose), id, wrong, cmd())
        }
        oracle(open()?.changeId == id) { "die Abweisungen lassen die Änderung nicht PENDING" }
        val foreign = other.proposeChange(cast.other.context(other.propose), "t-2", 0, 1, cmd())
        val fv = pendingOf(foreign, "t-2", other).version
        expectCode(notFound, "approve einer Änderung der anderen Art") { approve(foreign, fv) }
        expectCode(notFound, "reject einer Änderung der anderen Art") {
            ops.rejectChange(approving(), foreign, fv, cmd())
        }
        expectCode(notFound, "withdraw einer Änderung der anderen Art") {
            ops.withdrawChange(proposing(), foreign, fv, cmd())
        }
        oracle(pendingOf(foreign, "t-2", other).changeId == foreign) { "eine Abweisung ändert die Änderung der Art" }
        approve(id, v)
        expectCode(conflict, "approve einer beendeten Änderung mit falscher Version") { approve(id, v + 100) }
        expectCode(conflict, "reject einer beendeten Änderung mit falscher Version") {
            ops.rejectChange(approving(), id, v + 100, cmd())
        }
        expectCode(conflict, "withdraw einer beendeten Änderung mit falscher Version") {
            ops.withdrawChange(proposing(), id, v + 100, cmd())
        }
        for (version in listOf(v, v + 1)) {
            val state = expectRejected("approve einer beendeten Änderung ohne Identität mit Version $version") {
                approve(id, version, cast.approver.context(ops.approve, identified = false))
            }
            oracle(state.code != ErrorCode.IDENTITY_CONTEXT_MISSING) { "der Zustand geht der Bedingung voraus" }
        }
    }

    /** SPEC-443 Nr. 1 bis 4: Form, Wiederholung, anderer Inhalt, je Principal, je Operation. */
    fun repeatsByCommandId() {
        val first = propose(commandId = "dup")
        oracle(propose(commandId = "dup") == first) { "Wiederholung von propose liefert eine andere Kennung" }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "propose mit anderem Inhalt") {
            propose(expected = 7, commandId = "dup")
        }
        val without = cast.proposer.context()
        expectCode(denied, "Wiederholung von propose ohne Berechtigung") { propose(c = without, commandId = "dup") }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "propose mit anderem Inhalt ohne Berechtigung") {
            propose(expected = 7, c = without, commandId = "dup")
        }
        val independent = propose("t-2", c = cast.other.context(ops.propose), commandId = "dup")
        oracle(independent != first) { "dieselbe commandId eines anderen Principals" }
        val v = pendingOf(first).version
        approve(first, v, commandId = "dup")
        oracle(stand() == Stand(1, ops.applied(1))) { "dieselbe commandId einer anderen Operation: ${stand()}" }
        val derived = derivation()!!
        approve(first, v, commandId = "dup")
        oracle(stand() == Stand(1, ops.applied(1)) && derivation() == derived) {
            "Wiederholung von approve wirkt erneut"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "approve mit anderer Version") {
            approve(first, v + 5, commandId = "dup")
        }
        expectCode(denied, "Wiederholung von approve ohne Berechtigung") {
            approve(first, v, cast.approver.context(), commandId = "dup")
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "approve mit anderer Version ohne Berechtigung") {
            approve(first, v + 5, cast.approver.context(), commandId = "dup")
        }
        val rejectedId = propose(expected = 1)
        val rv = pendingOf(rejectedId).version
        ops.rejectChange(approving(), rejectedId, rv, "stop")
        ops.rejectChange(approving(), rejectedId, rv, "stop")
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "reject mit anderer Version") {
            ops.rejectChange(approving(), rejectedId, rv + 5, "stop")
        }
        expectCode(denied, "Wiederholung von reject ohne Berechtigung") {
            ops.rejectChange(cast.approver.context(), rejectedId, rv, "stop")
        }
        val owner = cast.other.context(ops.propose)
        val wv = pendingOf(independent, "t-2").version
        ops.withdrawChange(owner, independent, wv, "dup")
        ops.withdrawChange(owner, independent, wv, "dup")
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "withdraw mit anderer Version") {
            ops.withdrawChange(owner, independent, wv + 5, "dup")
        }
        expectCode(denied, "Wiederholung von withdraw ohne Berechtigung") {
            ops.withdrawChange(cast.other.context(), independent, wv, "dup")
        }
        checksTheForm(derived.derivationId)
    }

    private fun checksTheForm(derivationId: UUID) {
        val pending = propose(expected = 1)
        val v = pendingOf(pending).version
        val form = ErrorCode.SCHEMA_VALIDATION_FAILED
        for (bad in listOf("", "a b", "x".repeat(129))) {
            val n = bad.length
            expectCode(form, "propose mit commandId der Länge $n") { propose("t-3", expected = 0, commandId = bad) }
            expectCode(form, "approve mit commandId der Länge $n") { approve(pending, v, commandId = bad) }
            expectCode(form, "reject mit commandId der Länge $n") { ops.rejectChange(approving(), pending, v, bad) }
            expectCode(form, "withdraw mit commandId der Länge $n") { ops.withdrawChange(proposing(), pending, v, bad) }
            expectCode(form, "resumeDerivation mit commandId der Länge $n") {
                ops.resume(approving(), derivationId, bad)
            }
        }
        oracle(open()?.changeId == pending && open("t-3") == null) { "die Abweisungen ändern Änderungen" }
        for ((n, good) in listOf("x".repeat(128), "A-z_0.9:").withIndex()) {
            val target = listOf("t-3", "t-2")[n]
            oracle(pendingOf(propose(target, expected = 0, commandId = good), target).targetId == target) {
                "propose mit gültiger commandId $good"
            }
        }
    }

    /** SPEC-408 Nr. 7 d) (4), (6), (7): jüngste Neuableitung der Art, Ablösung, `limit`, Wiederaufnahme. */
    fun readsTheDerivation() {
        val first = propose(n = 1)
        approve(first, pendingOf(first).version)
        val d1 = derivation()!!
        oracle(derivation(o = other) == null) { "readDerivation der anderen Art: ${derivation(o = other)}" }
        val second = propose(expected = 1, n = 2)
        approve(second, pendingOf(second).version)
        val d2 = derivation()!!
        val running = d2.state == TargetDerivationState.RUNNING
        oracle(d2.derivationId != d1.derivationId && d2.changeId == second && running) {
            "readDerivation nach der zweiten Freigabe: $d2"
        }
        expectRejected("resumeDerivation einer abgelösten Neuableitung") {
            ops.resume(approving(), d1.derivationId, cmd())
        }
        expectRejected("resumeDerivation ohne Fehleinträge") { ops.resume(approving(), d2.derivationId, cmd()) }
        val noIdentity = expectRejected("resumeDerivation ohne Identität") {
            ops.resume(cast.approver.context(ops.approve, identified = false), d2.derivationId, cmd())
        }
        oracle(noIdentity.code != ErrorCode.IDENTITY_CONTEXT_MISSING) {
            "resumeDerivation ist keine entscheidende Handlung"
        }
        expectCode(notFound, "resumeDerivation einer unbekannten Neuableitung") {
            ops.resume(approving(), uuid(0x999), cmd())
        }
        val foreign = other.proposeChange(cast.other.context(other.propose), "t-2", 0, 1, cmd())
        approveOther(foreign, "t-2")
        expectCode(notFound, "resumeDerivation einer Neuableitung der anderen Art") {
            ops.resume(approving(), derivation("t-2", other)!!.derivationId, cmd())
        }
        val c = reader()
        expectCode(denied, "readDerivation ohne Berechtigung vor limit und Ziel") {
            ops.derivation(cast.third.context(), "t-x", null, 0)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "readDerivation prüft limit vor Ziel") {
            ops.derivation(c, "t-x", null, 0)
        }
        for (bad in listOf(0, -1, MAX_LIMIT + 1, Int.MAX_VALUE)) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "readDerivation mit limit $bad") {
                ops.derivation(c, "t-1", null, bad)
            }
        }
        for (good in listOf(1, MAX_LIMIT, null)) {
            oracle(ops.derivation(c, "t-1", null, good) == d2) { "readDerivation mit limit $good" }
        }
    }

    /** SPEC-408 Nr. 4 a): Ausschalten ohne Freigabe, sofort, mit Version; offene Änderung der Art verfällt. */
    fun disables() {
        val adoption = subject.adoption
        val none = cast.other.context()
        expectCode(denied, "disableAutomaticAdoption ohne Berechtigung") {
            adoption.disableAutomaticAdoption(none, "t-1", cmd())
        }
        expectCode(denied, "disableAutomaticAdoption eines unbekannten Ziels ohne Berechtigung") {
            adoption.disableAutomaticAdoption(none, "t-x", cmd())
        }
        expectCode(denied, "disableAutomaticAdoption mit der Berechtigung zum Freigeben") {
            adoption.disableAutomaticAdoption(approving(), "t-1", cmd())
        }
        expectCode(notFound, "disableAutomaticAdoption eines unbekannten Ziels") {
            adoption.disableAutomaticAdoption(proposing(), "t-x", cmd())
        }
        adoption.disableAutomaticAdoption(proposing(), "t-1", cmd())
        oracle(stand() == Stand(0, false)) { "Ausschalten bei ausgeschalteter Erstübernahme: ${stand()}" }
        for (bad in listOf("", "a b", "x".repeat(129))) {
            val what = "disableAutomaticAdoption mit commandId der Länge ${bad.length}"
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, what) {
                adoption.disableAutomaticAdoption(proposing(), "t-1", bad)
            }
        }
        for (good in listOf("x".repeat(128), "A-z_0.9:")) adoption.disableAutomaticAdoption(proposing(), "t-1", good)
        val expiring = propose("t-2")
        val ev = pendingOf(expiring, "t-2").version
        val inB = cast.third.context(ops.propose, tenant = TENANT_B)
        expectCode(notFound, "disableAutomaticAdoption im Mandanten B") {
            adoption.disableAutomaticAdoption(inB, "t-2", cmd())
        }
        oracle(pendingOf(expiring, "t-2").version == ev) { "disableAutomaticAdoption im Mandanten B wirkt" }
        adoption.disableAutomaticAdoption(cast.proposer.context(ops.propose, identified = false), "t-2", cmd())
        noPendingChange("nach dem Ausschalten", "t-2")
        refusedAfter("approve einer verfallenen Änderung", ev) { approve(expiring, it) }
        oracle(stand("t-2") == Stand(0, false)) { "Ausschalten ändert die Version bei ausgeschalteter Erstübernahme" }
        disablesAnEnabledSetting()
    }

    private fun disablesAnEnabledSetting() {
        val adoption = subject.adoption
        val mapping = other.proposeChange(cast.other.context(other.propose), "t-1", 0, 1, cmd())
        approveOther(mapping, "t-1")
        val on = propose()
        approve(on, pendingOf(on).version)
        oracle(stand() == Stand(1, true)) { "Einschalten: ${stand()}" }
        val enabled = derivation()!!
        val pendingMapping = other.proposeChange(cast.other.context(other.propose), "t-1", 1, 2, cmd())
        adoption.disableAutomaticAdoption(proposing(), "t-1", cmd())
        val off = stand()
        oracle(off.content == false && off.version > 1) {
            "Ausschalten: $off, erwartet eine neue Version ohne Freigabe"
        }
        val superseded = derivation()
        val replaced = superseded?.state == TargetDerivationState.SUPERSEDED
        oracle(superseded?.derivationId == enabled.derivationId && replaced) {
            "readDerivation nach dem Ausschalten: $superseded"
        }
        oracle(derivation(o = other)?.state == TargetDerivationState.RUNNING) { "Ausschalten setzt die Abbildung ab" }
        pendingOf(pendingMapping, "t-1", other)
        adoption.disableAutomaticAdoption(proposing(), "t-1", cmd())
        oracle(stand() == off) { "erneutes Ausschalten ändert die Version: ${stand()}, erwartet $off" }
        approveOther(pendingMapping, "t-1")
        oracle(stand(o = other) == Stand(2, other.applied(2))) { "Freigabe der offenen Abbildung: ${stand(o = other)}" }
    }

    /** SPEC-408 Nr. 5 a), f): ein Ziel ohne Erstübernahme; der Inhalt geht Version und offener Änderung voraus. */
    fun refusesTargetsWithoutAdoption() {
        val content = ErrorCode.CONNECTOR_CONFIGURATION_INVALID
        expectCode(content, "propose für ein Ziel ohne Erstübernahme") { propose("t-aws") }
        expectCode(content, "propose für ein Ziel ohne Erstübernahme mit falscher Version") {
            propose("t-aws", expected = 3)
        }
        expectCode(denied, "propose für ein Ziel ohne Erstübernahme ohne Berechtigung") {
            propose("t-aws", c = cast.other.context())
        }
        oracle(open("t-aws") == null && stand("t-aws") == Stand(0, false)) { "die Abweisungen ändern das Ziel" }
        val mapping = other.proposeChange(cast.other.context(other.propose), "t-aws", 0, 1, cmd())
        pendingOf(mapping, "t-aws", other)
        expectCode(content, "propose bei offener Abbildung für ein Ziel ohne Erstübernahme") { propose("t-aws") }
        pendingOf(propose("t-1"))
    }
}
