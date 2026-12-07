package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleCatalogPort
import io.github.pt9912.openiam.iam.api.RoleChangeView
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.api.RoleDefinitionInput
import io.github.pt9912.openiam.iam.api.RoleView
import java.time.Duration
import java.util.UUID

/** Aufbau für `RoleCatalogPort`: Rollenport, Fixture und Worker-Port desselben Adapters. */
class RoleCatalogSubject(val port: RoleCatalogPort, val fixture: AccessFixture, val work: IamBackgroundWorkPort)

private val OWNERS_ONE = listOf(ApprovalStage(ApprovalStageKind.OWNERS, 1, null))

internal fun roleInput(
    name: String,
    owners: List<Actor>,
    permissions: List<String> = listOf("perm.a"),
    stages: List<ApprovalStage>? = null,
    kinds: List<IdentityKind>? = null,
    approvalRequired: Boolean? = null,
    maxDays: Int? = null,
) = RoleDefinitionInput(name, "description", permissions, owners, approvalRequired, stages, kinds, maxDays, emptyMap())

internal fun roleDefinition(name: String, owners: List<Actor>) = RoleDefinition(
    name, "description", listOf("perm.a"), owners, true, OWNERS_ONE, listOf(IdentityKind.PERSON), null, emptyMap(),
)

private fun RoleChangeView.record() = ChangeRecord(
    changeId, roleId, kind, state, version, baseVersion, requestedBy, decidedBy, decidedAt, proposed?.name,
)

private class RoleOps(private val port: RoleCatalogPort, private val cast: Cast) : ChangeOps {
    override val proposePermission = "role.change.propose"
    override val approvePermission = "role.change.approve"
    override val readPermission = "role.read"
    private val owners = listOf(cast.third.actor)

    private fun full(name: String) = roleInput(name, owners, approvalRequired = true, stages = OWNERS_ONE,
        kinds = listOf(IdentityKind.PERSON))

    override fun create(c: SecurityContext, name: String, commandId: String) =
        port.propose(c, null, ChangeKind.CREATE, roleInput(name, owners), null, commandId).record()

    override fun update(c: SecurityContext, id: UUID, name: String, expectedVersion: Long?, commandId: String) =
        port.propose(c, id, ChangeKind.UPDATE, full(name), expectedVersion, commandId).record()

    override fun delete(c: SecurityContext, id: UUID, expectedVersion: Long?, commandId: String) =
        port.propose(c, id, ChangeKind.DELETE, null, expectedVersion, commandId).record()

    override fun proposeRaw(c: SecurityContext, id: UUID?, kind: ChangeKind, proposal: Proposal,
        expectedVersion: Long?, commandId: String): ChangeRecord {
        val input = when (proposal) {
            Proposal.NONE -> null
            Proposal.VALID -> full("form-$commandId")
            Proposal.INVALID -> roleInput("form-$commandId", emptyList())
        }
        return port.propose(c, id, kind, input, expectedVersion, commandId).record()
    }

    override fun decide(c: SecurityContext, changeId: UUID, decision: ApprovalDecision, expectedVersion: Long,
        commandId: String) = port.decide(c, changeId, decision, expectedVersion, commandId).record()

    override fun withdraw(c: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        port.withdraw(c, changeId, expectedVersion, commandId).record()

    override fun get(c: SecurityContext, id: UUID) =
        port.get(c, id).let { ObjectRecord(it.roleId, it.version, it.definition.name) }

    override fun list(c: SecurityContext, cursor: String?, limit: Int?) = port.list(c, cursor, limit).let { page ->
        page.items.map { ObjectRecord(it.roleId, it.version, it.definition.name) } to page.nextCursor
    }

    override fun seed(name: String) = cast.fixture.role(roleDefinition(name, owners)).let {
        ObjectRecord(it.roleId, it.version, name)
    }
}

/** Szenarien für den Driving Port `RoleCatalogPort` (`portId` [PORT_ID]) nach SPEC-308 und SPEC-314. */
object RoleCatalogContract {
    const val PORT_ID = "role-catalog"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RoleCatalogSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            shared("ROL-SC-01") { it.proposesPending() },
            shared("ROL-SC-02") { it.appliesOrRejects() }.partial(
                "ohne den Ruheeintrag, den Neuberechnungsauftrag, das Audit-Ereignis und RoleChanged.v1 der " +
                    "Wirkung (SPEC-308 Nr. 5), ohne den Weg über Objekt- und Relationsports (Nr. 6) und ohne " +
                    "ROLE_IN_USE bei DELETE (Nr. 4)",
            ),
            shared("ROL-SC-03") { it.needsASecondPerson() }.partial(
                "ohne die Identität des Vorschlagenden (SPEC-308 Nr. 3 a)) und ohne OWN_ADVANTAGE_REJECTED",
            ),
            shared("ROL-SC-04") { it.needsThePermission() },
            shared("ROL-SC-05") { it.keepsTheStates() }.partial(CODE_NOT_LISTED),
            shared("ROL-SC-06") { it.allowsOnePendingChange() }.partial(CODE_NOT_LISTED),
            shared("ROL-SC-07") { it.checksVersionAndExistenceInOrder() }.partial(CODE_NOT_LISTED),
            shared("ROL-SC-08") { it.listsInPages() },
            shared("ROL-SC-09") { it.repeatsByCommandId() },
            ContractCase("ROL-SC-10", ::acceptsOnlyValidDefinitions).partial(
                "ohne die Erweiterungsattribute `x_`, ohne den Namen, die Beschreibung und die Länge von `owners` " +
                    "über der Zahl der Zustimmungen aller Stufen $CODE_NOT_LISTED",
            ),
            ContractCase("ROL-SC-11", ::needsAThirdPersonAsOwner).partial(CODE_NOT_LISTED),
            ContractCase("ROL-SC-12", ::readsAChange),
            shared("ROL-SC-13") { it.checksTheFormOfAProposal() },
            ContractCase("ROL-SC-14", ::refusesTheApprovalOfAnOwnRole).partial(
                "ohne den Halter einer offenen Anfrage auf die Rolle (SPEC-308 Nr. 3 d) (2)), ohne eine Zuweisung " +
                    "mit erreichtem validTo (SPEC-315 Nr. 6), ohne die Erhöhung der assignmentRevision, ohne " +
                    "ROLE_IN_USE bei DELETE und ohne ROLE_APPROVAL_REQUIRED, SELF_APPOINTMENT_REJECTED und " +
                    "OWN_ADVANTAGE_REJECTED der Freigabe",
            ),
            ContractCase("ROL-SC-15", ::recordsTheChanges).partial(
                "ohne abgewiesene Versuche, Gruppen mit Rest, Wiederanlauf nach Abbruch, " +
                    "Inhalt des berechneten Sollzustands und atomaren Fehlerfall",
            ),
        ),
    )

    private fun recordsTheChanges(subject: RoleCatalogSubject) {
        subject.fixture.reset()
        val cast = Cast(subject.fixture)
        RoleRecalculationScenarios.check(subject, cast)
        val owner = cast.third.actor
        val before = mapOf(
            "permissions" to listOf("perm.a"),
            "owners" to listOf(mapOf("issuer" to owner.issuer, "principalId" to owner.principalId)),
            "approvalRequired" to true,
            "approvalStages" to listOf(mapOf("kind" to "OWNERS", "approvals" to 1L)),
            "identityKinds" to listOf("PERSON"),
        )
        val after = before + ("permissions" to listOf("perm.b"))
        val ops = RoleOps(subject.port, cast)
        CatalogEvidenceScenarios.check(ops, cast, CatalogEvidence.ROLE, CatalogAuditDefinitions(before, after)) {
            context, existing ->
            val input = roleInput(existing.name, listOf(owner), listOf("perm.b"), OWNERS_ONE,
                listOf(IdentityKind.PERSON), approvalRequired = true)
            subject.port.propose(context, existing.id, ChangeKind.UPDATE, input, existing.version, "evidence-update")
                .record()
        }
    }

    private fun shared(id: String, body: (ChangeScenarios) -> Unit) = ContractCase<RoleCatalogSubject>(id) {
        it.fixture.reset()
        val cast = Cast(it.fixture)
        body(ChangeScenarios(RoleOps(it.port, cast), cast))
    }

    private class Run(val subject: RoleCatalogSubject) {
        val cast: Cast
        var counter = 0

        init {
            subject.fixture.reset()
            cast = Cast(subject.fixture)
        }

        fun propose(input: RoleDefinitionInput?, kind: ChangeKind = ChangeKind.CREATE, id: UUID? = null,
            expectedVersion: Long? = null): RoleChangeView =
            subject.port.propose(cast.proposer.context("role.change.propose"), id, kind, input, expectedVersion,
                "cmd-${++counter}")

        fun decide(who: Member, change: RoleChangeView, decision: ApprovalDecision) =
            subject.port.decide(who.context("role.change.approve"), change.changeId, decision, change.version,
                "cmd-${++counter}")
    }

    private fun acceptsOnlyValidDefinitions(subject: RoleCatalogSubject) {
        val run = Run(subject)
        val defaultOwners = listOf(run.cast.third.actor)
        val namedList = listOf(run.cast.other.actor)
        val two = listOf(run.cast.third.actor, run.cast.other.actor)
        val stage = ApprovalStage(ApprovalStageKind.OWNERS, 1, null)
        fun stages(vararg s: ApprovalStage) = s.toList()
        fun named(approvals: Int, approvers: List<Actor>?) =
            ApprovalStage(ApprovalStageKind.NAMED, approvals, approvers)
        fun manager(approvals: Int, approvers: List<Actor>? = null) =
            ApprovalStage(ApprovalStageKind.MANAGER, approvals, approvers)
        var n = 0
        fun input(owners: List<Actor> = defaultOwners, permissions: List<String> = listOf("perm.a"),
            stages: List<ApprovalStage>? = null, kinds: List<IdentityKind>? = null, maxDays: Int? = null) =
            roleInput("role-${++n}", owners, permissions, stages, kinds, maxDays = maxDays)
        val valid = mapOf(
            "Berechtigungsname mit 128 Zeichen" to input(permissions = listOf("p".repeat(128))),
            "Berechtigungsname mit einem Zeichen" to input(permissions = listOf("p")),
            "Berechtigungsname aus den erlaubten Zeichen" to input(permissions = listOf("Az09_.:-")),
            "drei Stufen" to input(stages = stages(manager(1), stage, named(1, namedList))),
            "Stufe OWNERS mit zwei Zustimmungen" to input(owners = two, stages = stages(stage.copy(approvals = 2))),
            "Stufe NAMED mit zwei Zustimmungen" to input(stages = stages(named(2, listOf(run.cast.other.actor,
                run.cast.approver.actor)))),
            "Höchstdauer 1" to input(maxDays = 1),
            "beide Identitätsarten" to input(kinds = listOf(IdentityKind.PERSON, IdentityKind.SERVICE)),
        )
        for ((label, definition) in valid) {
            val change = run.propose(definition)
            oracle(change.state == CatalogChangeState.PENDING && change.proposed != null) {
                "CREATE mit $label: $change"
            }
        }
        val invalid = mapOf(
            "Berechtigungsname mit Leerzeichen" to input(permissions = listOf("bad perm")),
            "leerer Berechtigungsname" to input(permissions = listOf("")),
            "Berechtigungsname mit 129 Zeichen" to input(permissions = listOf("p".repeat(129))),
            "doppelte Berechtigungsnamen" to input(permissions = listOf("a", "a")),
            "Berechtigungsname mit Zeichen zwischen Z und a" to input(permissions = listOf("p[q")),
            "keine Stufe" to input(stages = emptyList()),
            "vier Stufen" to input(stages = stages(stage, stage, stage, stage)),
            "Stufe MANAGER mit zwei Zustimmungen" to input(stages = stages(manager(2))),
            "zwei Stufen MANAGER" to input(stages = stages(manager(1), manager(1))),
            "Stufe MANAGER mit Benannten" to input(stages = stages(manager(1, namedList))),
            "Stufe OWNERS mit Benannten" to input(stages = stages(stage.copy(approvers = namedList))),
            "Stufe OWNERS ohne Zustimmung" to input(stages = stages(stage.copy(approvals = 0))),
            "Stufe OWNERS mit drei Zustimmungen" to input(owners = two + run.cast.approver.actor,
                stages = stages(stage.copy(approvals = 3))),
            "Stufe NAMED mit drei Zustimmungen" to input(stages = stages(named(3, two + run.cast.approver.actor))),
            "Stufe NAMED ohne Benannte" to input(stages = stages(named(1, null))),
            "Stufe NAMED mit weniger Benannten als Zustimmungen" to input(stages = stages(named(2, namedList))),
            "Stufe NAMED mit doppelten Benannten" to input(stages = stages(named(1, namedList + namedList))),
            "weniger owners als Zustimmungen" to input(stages = stages(stage.copy(approvals = 2))),
            "doppelte owners" to input(owners = defaultOwners + defaultOwners),
            "keine Identitätsart" to input(kinds = emptyList()),
            "doppelte Identitätsart" to input(kinds = listOf(IdentityKind.PERSON, IdentityKind.PERSON)),
            "Höchstdauer 0" to input(maxDays = 0),
        )
        for ((label, definition) in invalid) {
            expectRejected("CREATE mit $label") { run.propose(definition) }
        }
        checksTheDefaults(run, defaultOwners)
        checksUpdateAndName(run, defaultOwners)
    }

    private fun checksTheDefaults(run: Run, owners: List<Actor>) {
        val defaults = run.propose(roleInput("defaults", owners)).proposed
        oracle(defaults != null && defaults.approvalRequired && defaults.approvalStages == OWNERS_ONE &&
            defaults.identityKinds == listOf(IdentityKind.PERSON) && defaults.maxAssignmentDays == null) {
            "Voreinstellung bei CREATE: $defaults"
        }
        val explicit = run.propose(roleInput("explicit", owners, approvalRequired = false,
            kinds = listOf(IdentityKind.SERVICE))).proposed
        oracle(explicit != null && !explicit.approvalRequired &&
            explicit.identityKinds == listOf(IdentityKind.SERVICE)) {
            "genannte Felder bei CREATE: $explicit"
        }
    }

    private fun checksUpdateAndName(run: Run, owners: List<Actor>) {
        val role = run.subject.fixture.role(roleDefinition("taken", owners))
        val full = roleInput("taken-b", owners, approvalRequired = true, stages = OWNERS_ONE,
            kinds = listOf(IdentityKind.PERSON))
        val gaps = mapOf(
            "approvalRequired" to full.copy(approvalRequired = null),
            "approvalStages" to full.copy(approvalStages = null),
            "identityKinds" to full.copy(identityKinds = null),
            "owners" to full.copy(owners = emptyList(), approvalStages = listOf(ApprovalStage(
                ApprovalStageKind.MANAGER, 1, null))),
        )
        for ((label, definition) in gaps) {
            expectRejected("UPDATE ohne $label") {
                run.propose(definition, ChangeKind.UPDATE, role.roleId, role.version)
            }
        }
        expectRejected("CREATE mit dem Namen einer vorhandenen Rolle") { run.propose(roleInput("taken", owners)) }
        val update = run.propose(full, ChangeKind.UPDATE, role.roleId, role.version)
        oracle(update.state == CatalogChangeState.PENDING && update.proposed?.name == "taken-b") {
            "UPDATE mit allen Feldern: $update"
        }
    }

    /** SPEC-308 Nr. 1 b) und Nr. 3 c): `owners` nennt eine dritte Person, zum Vorschlag und zur Freigabe. */
    private fun needsAThirdPersonAsOwner(subject: RoleCatalogSubject) {
        val run = Run(subject)
        val cast = run.cast
        val bad = mapOf(
            "den Vorschlagenden" to listOf(cast.proposer.actor),
            "einen anderen Principal der Person des Vorschlagenden" to listOf(cast.sameAsProposer.actor),
            "einen Principal ohne zugeordnete Identität" to listOf(cast.stranger.actor),
        )
        for ((label, owners) in bad) {
            expectRejected("CREATE mit owners allein $label") { run.propose(roleInput("role-x", owners)) }
        }
        val mixed = run.propose(roleInput("role-mixed", listOf(cast.proposer.actor, cast.third.actor)))
        oracle(mixed.state == CatalogChangeState.PENDING) { "CREATE mit owners auch einer dritten Person: $mixed" }
        val approvers = mapOf("der Freigebende" to cast.approver, "ein anderer Principal seiner Person" to
            cast.sameAsApprover)
        for ((index, entry) in approvers.entries.withIndex()) {
            val pending = run.propose(roleInput("role-$index", listOf(entry.value.actor)))
            val approving = cast.approver.context("role.change.approve")
            expectRejected("APPROVE mit owners allein ${entry.key}") {
                subject.port.decide(approving, pending.changeId, ApprovalDecision.APPROVE, pending.version, "a-$index")
            }
            val retry = subject.port.decide(cast.other.context("role.change.approve"), pending.changeId,
                ApprovalDecision.APPROVE, pending.version, "r-$index")
            oracle(retry.state == CatalogChangeState.APPLIED) { "APPROVE durch eine vierte Person: $retry" }
        }
    }

    /**
     * SPEC-314 Nr. 2 und Nr. 8: `change` verlangt `role.read` und liefert den Vorschlag in `PENDING`, `APPLIED`,
     * `REJECTED` und `WITHDRAWN`; die Berechtigung geht der Existenz voraus.
     */
    private fun readsAChange(subject: RoleCatalogSubject) {
        val run = Run(subject)
        val all = run.cast.proposer.context("role.read", "role.change.propose", "role.change.approve")
        val created = run.propose(roleInput("role-1", listOf(run.cast.third.actor)))
        oracle(subject.port.change(all, created.changeId) == created) { "change nach propose" }
        val applied = subject.port.decide(run.cast.approver.context("role.change.approve"), created.changeId,
            ApprovalDecision.APPROVE, created.version, "approve-1")
        oracle(subject.port.change(all, created.changeId) == applied) { "change nach APPROVE" }
        val approving = run.cast.approver.context("role.change.approve")
        val second = run.propose(roleInput("role-2", listOf(run.cast.third.actor)))
        val rejected = subject.port.decide(approving, second.changeId, ApprovalDecision.REJECT, second.version, "rej-2")
        oracle(subject.port.change(all, second.changeId) == rejected) { "change nach REJECT" }
        val third = run.propose(roleInput("role-3", listOf(run.cast.third.actor)))
        val withdrawn = subject.port.withdraw(run.cast.proposer.context("role.change.propose"), third.changeId,
            third.version, "wd-3")
        oracle(subject.port.change(all, third.changeId) == withdrawn) { "change nach withdraw" }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "change einer unbekannten Kennung") {
            subject.port.change(all, uuid(0x999))
        }
        val denied = ErrorCode.ACCESS_DENIED
        val others = run.cast.proposer.context("role.change.propose", "role.change.approve")
        expectCode(denied, "change ohne role.read") { subject.port.change(others, created.changeId) }
        expectCode(denied, "change ohne Berechtigung") {
            subject.port.change(run.cast.other.context(), created.changeId)
        }
        expectCode(denied, "change einer unbekannten Kennung ohne role.read") {
            subject.port.change(others, uuid(0x999))
        }
    }

    /**
     * SPEC-308 Nr. 3 d): `APPROVE` jeder Art wird abgewiesen, solange für eine Identität der Person des Freigebenden
     * eine nicht beendete Zuweisung der Rolle besteht, auch einer verantworteten Dienstidentität; `REJECT` prüft es
     * nicht.
     */
    private fun refusesTheApprovalOfAnOwnRole(subject: RoleCatalogSubject) {
        val run = Run(subject)
        val cast = run.cast
        val fixture = subject.fixture
        var n = 0
        fun role() = fixture.role(roleDefinition("owned-${++n}", listOf(cast.third.actor)))
        fun update(role: RoleView) = run.propose(roleInput("renamed-${++n}", listOf(cast.third.actor),
            approvalRequired = true, stages = OWNERS_ONE, kinds = listOf(IdentityKind.PERSON)), ChangeKind.UPDATE,
            role.roleId, role.version)
        val tomorrow = FIXED_NOW.plus(Duration.ofDays(1))
        val own = role()
        fixture.assignment(cast.approver.identityId, own.roleId)
        val change = update(own)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei eigener Zuweisung") {
            run.decide(cast.approver, change, ApprovalDecision.APPROVE)
        }
        val rejected = run.decide(cast.approver, change, ApprovalDecision.REJECT)
        oracle(rejected.state == CatalogChangeState.REJECTED) { "REJECT bei eigener Zuweisung: $rejected" }
        val person = role().also { fixture.assignment(cast.sameAsApprover.identityId, it.roleId) }
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei Zuweisung einer anderen Identität der Person") {
            run.decide(cast.approver, update(person), ApprovalDecision.APPROVE)
        }
        val service = uuid(0x5100)
        fixture.identity(IdentitySeed(service, "person-2", IdentityKind.SERVICE))
        val owned = role().also { fixture.assignment(service, it.roleId) }
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei Zuweisung einer verantworteten Dienstidentität") {
            run.decide(cast.approver, update(owned), ApprovalDecision.APPROVE)
        }
        val scheduled = role().also { fixture.assignment(cast.approver.identityId, it.roleId, tomorrow) }
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei vorgemerkter Zuweisung") {
            run.decide(cast.approver, update(scheduled), ApprovalDecision.APPROVE)
        }
        val doomed = role()
        val deletion = run.propose(null, ChangeKind.DELETE, doomed.roleId, doomed.version)
        fixture.assignment(cast.approver.identityId, doomed.roleId)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE eines DELETE bei eigener Zuweisung") {
            run.decide(cast.approver, deletion, ApprovalDecision.APPROVE)
        }
        val ended = role()
        fixture.endAssignment(fixture.assignment(cast.approver.identityId, ended.roleId))
        val free = mapOf(
            "beendeter Zuweisung" to ended, "Zuweisung einer anderen Rolle" to role(),
            "Zuweisung einer anderen Person" to role().also { fixture.assignment(cast.third.identityId, it.roleId) },
        )
        for ((label, target) in free) {
            val applied = run.decide(cast.approver, update(target), ApprovalDecision.APPROVE)
            oracle(applied.state == CatalogChangeState.APPLIED) { "APPROVE bei $label: $applied" }
        }
    }
}
