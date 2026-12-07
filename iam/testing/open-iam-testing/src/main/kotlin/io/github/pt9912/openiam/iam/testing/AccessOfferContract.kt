package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.AccessOfferChangeView
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.AccessOfferDefinitionInput
import io.github.pt9912.openiam.iam.api.AccessOfferPort
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.time.Duration
import java.util.UUID

/** Aufbau der Szenarien von `AccessOfferPort`: der Port des Aufrufers und die Mittel, den Zustand herzustellen. */
class AccessOfferSubject(val port: AccessOfferPort, val fixture: AccessFixture)

private const val TARGET_TYPE = "document"
private const val RESPONSIBLE = "rel.responsible"
private val MANAGER_ONE = listOf(ApprovalStage(ApprovalStageKind.MANAGER, 1, null))
private val OWNERS_ONE = listOf(ApprovalStage(ApprovalStageKind.OWNERS, 1, null))

internal fun offerInput(
    name: String,
    relation: String,
    description: String = "description",
    stages: List<ApprovalStage>? = MANAGER_ONE,
    kinds: List<IdentityKind>? = null,
    approvalRequired: Boolean? = null,
    maxDays: Int? = null,
    responsible: String? = null,
) = AccessOfferDefinitionInput(
    name, description, relation, approvalRequired, stages, kinds, maxDays, responsible, null, emptyMap(),
)

internal fun offerDefinition(name: String, relation: String) = AccessOfferDefinition(
    name, "description", relation, true, MANAGER_ONE, listOf(IdentityKind.PERSON), null, null, null, emptyMap(),
)

private fun AccessOfferChangeView.record() = ChangeRecord(
    changeId, offerId, kind, state, version, baseVersion, requestedBy, decidedBy, decidedAt, proposed?.name,
)

private class OfferOps(private val port: AccessOfferPort, private val cast: Cast) : ChangeOps {
    override val proposePermission = "access.offer.change.propose"
    override val approvePermission = "access.offer.change.approve"
    override val readPermission = "access.offer.read"
    private val relations = HashMap<UUID, String>()

    private fun declare(relation: String) = cast.fixture.declareRelation(AccessRelation(relation, TARGET_TYPE))

    private fun full(name: String, relation: String) = offerInput(name, relation, approvalRequired = true,
        kinds = listOf(IdentityKind.PERSON))

    override fun create(c: SecurityContext, name: String, commandId: String): ChangeRecord {
        declare("rel.$name")
        return port.propose(c, null, ChangeKind.CREATE, offerInput(name, "rel.$name"), null, commandId).record()
            .also { relations[it.objectId] = "rel.$name" }
    }

    override fun update(c: SecurityContext, id: UUID, name: String, expectedVersion: Long?, commandId: String) =
        port.propose(c, id, ChangeKind.UPDATE, full(name, relations[id] ?: "rel.unknown"), expectedVersion, commandId)
            .record()

    override fun delete(c: SecurityContext, id: UUID, expectedVersion: Long?, commandId: String) =
        port.propose(c, id, ChangeKind.DELETE, null, expectedVersion, commandId).record()

    override fun proposeRaw(c: SecurityContext, id: UUID?, kind: ChangeKind, proposal: Proposal,
        expectedVersion: Long?, commandId: String): ChangeRecord {
        val name = "form-$commandId"
        val relation = relations[id] ?: "rel.$name".also { declare(it) }
        val input = when (proposal) {
            Proposal.NONE -> null
            Proposal.VALID -> full(name, relation)
            Proposal.INVALID -> offerInput("", relation)
        }
        return port.propose(c, id, kind, input, expectedVersion, commandId).record()
    }

    override fun decide(c: SecurityContext, changeId: UUID, decision: ApprovalDecision, expectedVersion: Long,
        commandId: String) = port.decide(c, changeId, decision, expectedVersion, commandId).record()

    override fun withdraw(c: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        port.withdraw(c, changeId, expectedVersion, commandId).record()

    override fun get(c: SecurityContext, id: UUID) =
        port.get(c, id).let { ObjectRecord(it.offerId, it.version, it.definition.name) }

    override fun list(c: SecurityContext, cursor: String?, limit: Int?) = port.list(c, cursor, limit).let { page ->
        page.items.map { ObjectRecord(it.offerId, it.version, it.definition.name) } to page.nextCursor
    }

    override fun seed(name: String): ObjectRecord {
        declare("rel.$name")
        return cast.fixture.offer(offerDefinition(name, "rel.$name")).let {
            relations[it.offerId] = "rel.$name"
            ObjectRecord(it.offerId, it.version, name)
        }
    }
}

/** Szenarien für den Driving Port `AccessOfferPort` (`portId` [PORT_ID]) nach SPEC-423 und SPEC-314. */
object AccessOfferContract {
    const val PORT_ID = "access-offer"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> AccessOfferSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            shared("OFR-SC-01") { it.proposesPending() },
            shared("OFR-SC-02") { it.appliesOrRejects() }.partial(
                "ohne den Ruheeintrag OFFER_APPROVER, das Audit-Ereignis und AccessOfferChanged.v1 der Wirkung " +
                    "(SPEC-423 Nr. 4), ohne den Weg über Objekt- und Relationsports (Nr. 5) und ohne " +
                    "ACCESS_OFFER_IN_USE bei DELETE",
            ),
            shared("OFR-SC-03") { it.needsASecondPerson() }.partial(
                "ohne die Identität des Vorschlagenden (SPEC-308 Nr. 3 a)) und ohne OWN_ADVANTAGE_REJECTED",
            ),
            shared("OFR-SC-04") { it.needsThePermission() },
            shared("OFR-SC-05") { it.keepsTheStates() }.partial(CODE_NOT_LISTED),
            shared("OFR-SC-06") { it.allowsOnePendingChange() }.partial(CODE_NOT_LISTED),
            shared("OFR-SC-07") { it.checksVersionAndExistenceInOrder() }.partial(CODE_NOT_LISTED),
            shared("OFR-SC-08") { it.listsInPages() },
            shared("OFR-SC-09") { it.repeatsByCommandId() },
            ContractCase("OFR-SC-10", ::acceptsOnlyValidDefinitions).partial(
                "ohne die Erweiterungsattribute `x_`, ohne displayAttributeId, ohne die Stufen NAMED mit zwei " +
                    "Zustimmungen, ohne die Prüfung der Zielart (Nr. 1 a), d)) und ohne den Code " +
                    "ACCESS_OFFER_INVALID mit Pfad relationTypeId vor UNIQUENESS_VIOLATED (Nr. 1 b)) $CODE_NOT_LISTED",
            ),
            ContractCase("OFR-SC-11", ::refusesTheApprovalOfAnOwnGrant).partial(
                "ohne offene Anfrage des Freigebenden auf das Angebot, ohne ruhende Zugriffe, ohne " +
                    "SELF_APPOINTMENT_REJECTED und ohne OWN_ADVANTAGE_REJECTED",
            ),
            shared("OFR-SC-12") { it.checksTheFormOfAProposal() },
            ContractCase("OFR-SC-13", ::recordsTheChanges).partial(
                "ohne abgewiesene Versuche und atomaren Fehlerfall",
            ),
        ),
    )

    private fun recordsTheChanges(subject: AccessOfferSubject) {
        subject.fixture.reset()
        val cast = Cast(subject.fixture)
        val relation = "rel.evidence-update"
        val before = mapOf(
            "relationTypeId" to relation,
            "approvalRequired" to true,
            "approvalStages" to listOf(mapOf("kind" to "MANAGER", "approvals" to 1L)),
            "identityKinds" to listOf("PERSON"),
        )
        val after = before + ("maxAccessDays" to 14L)
        val ops = OfferOps(subject.port, cast)
        CatalogEvidenceScenarios.check(ops, cast, CatalogEvidence.OFFER, CatalogAuditDefinitions(before, after)) {
            context, existing ->
            val input = offerInput(existing.name, relation, approvalRequired = true,
                kinds = listOf(IdentityKind.PERSON), maxDays = 14)
            subject.port.propose(context, existing.id, ChangeKind.UPDATE, input, existing.version, "evidence-update")
                .record()
        }
    }

    private fun shared(id: String, body: (ChangeScenarios) -> Unit) = ContractCase<AccessOfferSubject>(id) {
        it.fixture.reset()
        val cast = Cast(it.fixture)
        body(ChangeScenarios(OfferOps(it.port, cast), cast))
    }

    private class Run(val subject: AccessOfferSubject) {
        val cast: Cast
        private var counter = 0

        init {
            subject.fixture.reset()
            cast = Cast(subject.fixture)
            subject.fixture.declareRelation(AccessRelation(RESPONSIBLE, TARGET_TYPE))
        }

        fun relation(name: String): String =
            "rel.$name".also { subject.fixture.declareRelation(AccessRelation(it, TARGET_TYPE)) }

        fun propose(input: AccessOfferDefinitionInput?, kind: ChangeKind = ChangeKind.CREATE, id: UUID? = null,
            expectedVersion: Long? = null): AccessOfferChangeView =
            subject.port.propose(cast.proposer.context("access.offer.change.propose"), id, kind, input,
                expectedVersion, "cmd-${++counter}")

        fun decide(who: Member, change: AccessOfferChangeView, decision: ApprovalDecision) =
            subject.port.decide(who.context("access.offer.change.approve"), change.changeId, decision, change.version,
                "cmd-${++counter}")
    }

    private fun acceptsOnlyValidDefinitions(subject: AccessOfferSubject) {
        val run = Run(subject)
        var n = 0
        val named = listOf(run.cast.other.actor)
        fun named(approvals: Int, approvers: List<Actor>?) =
            ApprovalStage(ApprovalStageKind.NAMED, approvals, approvers)
        fun input(name: String? = null, description: String = "description",
            stages: List<ApprovalStage>? = MANAGER_ONE, kinds: List<IdentityKind>? = null, maxDays: Int? = null,
            responsible: String? = null, relation: String? = null): AccessOfferDefinitionInput {
            val id = ++n
            return offerInput(name ?: "o-$id", relation ?: run.relation("o-$id"), description, stages, kinds,
                maxDays = maxDays, responsible = responsible)
        }
        val valid = mapOf(
            "Name mit 255 Zeichen" to input(name = "n".repeat(255)),
            "Name mit einem Zeichen" to input(name = "n"),
            "Beschreibung mit 1024 Zeichen" to input(description = "d".repeat(1024)),
            "Beschreibung mit einem Zeichen" to input(description = "d"),
            "drei Stufen mit Verantwortlichen" to input(stages = MANAGER_ONE + OWNERS_ONE + named(1, named),
                responsible = RESPONSIBLE),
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
            "eine nicht deklarierte Beziehungsart" to input(relation = "rel.undeclared"),
            "leerer Name" to input(name = ""),
            "Name mit 256 Zeichen" to input(name = "n".repeat(256)),
            "leere Beschreibung" to input(description = ""),
            "Beschreibung mit 1025 Zeichen" to input(description = "d".repeat(1025)),
            "keine Stufe" to input(stages = emptyList()),
            "vier Stufen" to input(stages = List(4) { named(1, named) }),
            "Stufe MANAGER mit zwei Zustimmungen" to input(stages = listOf(ApprovalStage(ApprovalStageKind.MANAGER,
                2, null))),
            "Stufe OWNERS mit drei Zustimmungen" to input(stages = listOf(ApprovalStage(ApprovalStageKind.OWNERS,
                3, null)), responsible = RESPONSIBLE),
            "Stufe NAMED mit weniger Benannten als Zustimmungen" to input(stages = listOf(named(2, named))),
            "Stufe OWNERS ohne Verantwortliche" to input(stages = OWNERS_ONE),
            "Verantwortliche ohne Stufe OWNERS" to input(responsible = RESPONSIBLE),
            "Verantwortliche gleich der Beziehungsart" to input(stages = OWNERS_ONE, responsible = "rel.same",
                relation = run.relation("same")),
            "nicht deklarierte Verantwortliche" to input(stages = OWNERS_ONE, responsible = "rel.nope"),
            "keine Identitätsart" to input(kinds = emptyList()),
            "doppelte Identitätsart" to input(kinds = listOf(IdentityKind.PERSON, IdentityKind.PERSON)),
            "Höchstdauer 0" to input(maxDays = 0),
        )
        for ((label, definition) in invalid) {
            expectRejected("CREATE mit $label") { run.propose(definition) }
        }
        checksTheDefaults(run)
        checksUniquenessAndUpdate(run)
    }

    private fun checksTheDefaults(run: Run) {
        val defaults = run.propose(offerInput("defaults", run.relation("defaults"), stages = null,
            responsible = RESPONSIBLE)).proposed
        oracle(defaults != null && defaults.approvalRequired && defaults.approvalStages == OWNERS_ONE &&
            defaults.identityKinds == listOf(IdentityKind.PERSON) && defaults.maxAccessDays == null) {
            "Voreinstellung bei CREATE: $defaults"
        }
        val explicit = run.propose(offerInput("explicit", run.relation("explicit"), approvalRequired = false,
            kinds = listOf(IdentityKind.SERVICE))).proposed
        oracle(explicit != null && !explicit.approvalRequired &&
            explicit.identityKinds == listOf(IdentityKind.SERVICE)) { "genannte Felder bei CREATE: $explicit" }
    }

    private fun checksUniquenessAndUpdate(run: Run) {
        val relation = run.relation("taken")
        val offer = run.subject.fixture.offer(offerDefinition("taken", relation))
        expectRejected("CREATE mit der Beziehungsart eines vorhandenen Angebots") {
            run.propose(offerInput("taken-b", relation))
        }
        val pendingRelation = run.relation("pending")
        run.propose(offerInput("pending-a", pendingRelation))
        expectRejected("CREATE mit der Beziehungsart eines offenen Vorschlags") {
            run.propose(offerInput("pending-b", pendingRelation))
        }
        val otherRelation = run.relation("other")
        run.subject.fixture.offer(offerDefinition("other", otherRelation))
        val full = offerInput("taken-c", relation, approvalRequired = true, kinds = listOf(IdentityKind.PERSON))
        val gaps = mapOf(
            "approvalRequired" to full.copy(approvalRequired = null),
            "approvalStages" to full.copy(approvalStages = null, responsibleRelationTypeId = RESPONSIBLE),
            "identityKinds" to full.copy(identityKinds = null),
            "relationTypeId (andere Beziehungsart)" to full.copy(relationTypeId = run.relation("moved")),
            "relationTypeId (Beziehungsart eines anderen Angebots)" to full.copy(relationTypeId = otherRelation),
        )
        for ((label, definition) in gaps) {
            expectRejected("UPDATE mit $label") {
                run.propose(definition, ChangeKind.UPDATE, offer.offerId, offer.version)
            }
        }
        val update = run.propose(full, ChangeKind.UPDATE, offer.offerId, offer.version)
        oracle(update.state == CatalogChangeState.PENDING && update.proposed?.name == "taken-c") {
            "UPDATE mit allen Feldern: $update"
        }
    }

    /** SPEC-423 Nr. 3 a): kein `APPROVE`, solange für eine Identität der Person des Freigebenden ein Zugriff besteht */
    private fun refusesTheApprovalOfAnOwnGrant(subject: AccessOfferSubject) {
        val run = Run(subject)
        val cast = run.cast
        val target = uuid(0x5000)
        val fixture = subject.fixture
        fun pending(name: String) = run.propose(offerInput(name, run.relation(name)))
        val own = pending("own")
        fixture.grant(cast.approver.identityId, "rel.own", target)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei eigenem Zugriff") {
            run.decide(cast.approver, own, ApprovalDecision.APPROVE)
        }
        val rejected = run.decide(cast.approver, own, ApprovalDecision.REJECT)
        oracle(rejected.state == CatalogChangeState.REJECTED) { "REJECT bei eigenem Zugriff: $rejected" }
        val person = pending("person")
        fixture.grant(cast.sameAsApprover.identityId, "rel.person", target)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei Zugriff einer anderen Identität der Person") {
            run.decide(cast.approver, person, ApprovalDecision.APPROVE)
        }
        val approved = run.decide(cast.other, person, ApprovalDecision.APPROVE)
        oracle(approved.state == CatalogChangeState.APPLIED) { "APPROVE durch eine Person ohne Zugriff: $approved" }
        val foreign = pending("foreign")
        fixture.grant(cast.approver.identityId, "rel.elsewhere", target)
        val free = run.decide(cast.approver, foreign, ApprovalDecision.APPROVE)
        oracle(free.state == CatalogChangeState.APPLIED) { "APPROVE bei Zugriff einer anderen Beziehungsart: $free" }
        val scheduled = pending("scheduled")
        fixture.grant(cast.approver.identityId, "rel.scheduled", target, FIXED_NOW.plus(Duration.ofDays(1)))
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE bei vorgemerktem Zugriff") {
            run.decide(cast.approver, scheduled, ApprovalDecision.APPROVE)
        }
        fixture.declareRelation(AccessRelation("rel.doomed", TARGET_TYPE))
        val doomed = fixture.offer(offerDefinition("doomed", "rel.doomed"))
        fixture.grant(cast.approver.identityId, "rel.doomed", target)
        val deletion = run.propose(null, ChangeKind.DELETE, doomed.offerId, doomed.version)
        expectCode(ErrorCode.FOUR_EYES_VIOLATION, "APPROVE eines DELETE bei eigenem Zugriff") {
            run.decide(cast.approver, deletion, ApprovalDecision.APPROVE)
        }
    }
}
