package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import java.time.Instant
import java.util.UUID

/** Ein Änderungsvorschlag an einer Rolle oder einem Angebot, auf die Felder gekürzt, die beide tragen. */
internal data class ChangeRecord(
    val changeId: UUID,
    val objectId: UUID,
    val kind: ChangeKind,
    val state: CatalogChangeState,
    val version: Long,
    val baseVersion: Long?,
    val requestedBy: ActorRecord,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val proposedName: String?,
)

/** Eine Rolle oder ein Angebot, auf Kennung, `version` und `name` gekürzt. */
internal data class ObjectRecord(val id: UUID, val version: Long, val name: String)

/** Was ein Vorschlag als `proposed` trägt: nichts, eine gültige oder eine ungültige Definition. */
internal enum class Proposal { NONE, VALID, INVALID }

/** Die Operationen des Änderungsvorschlags, wie `RoleCatalogPort` und `AccessOfferPort` sie gleich führen. */
internal interface ChangeOps {
    val proposePermission: String
    val approvePermission: String
    val readPermission: String

    fun create(c: SecurityContext, name: String, commandId: String): ChangeRecord

    fun update(c: SecurityContext, id: UUID, name: String, expectedVersion: Long?, commandId: String): ChangeRecord

    fun delete(c: SecurityContext, id: UUID, expectedVersion: Long?, commandId: String): ChangeRecord

    /** Der Vorschlag in jeder Form, auch einer, die kein Aufruf von [create], [update] oder [delete] ist. */
    fun proposeRaw(
        c: SecurityContext,
        id: UUID?,
        kind: ChangeKind,
        proposal: Proposal,
        expectedVersion: Long?,
        commandId: String,
    ): ChangeRecord

    fun decide(
        c: SecurityContext,
        changeId: UUID,
        decision: ApprovalDecision,
        expectedVersion: Long,
        commandId: String,
    ): ChangeRecord

    fun withdraw(c: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String): ChangeRecord

    fun get(c: SecurityContext, id: UUID): ObjectRecord

    fun list(c: SecurityContext, cursor: String?, limit: Int?): Pair<List<ObjectRecord>, String?>

    /** Legt über die Fixture ein Objekt dieses Namens an, ohne Vorschlag. */
    fun seed(name: String): ObjectRecord
}

/**
 * Die Szenarien des Änderungsvorschlags, die `RoleCatalogPort` (SPEC-308 Nr. 2 und Nr. 3) und `AccessOfferPort`
 * (SPEC-423 Nr. 2 und Nr. 3) gleich verlangen: Vorschlag, Entscheidung durch eine zweite Person, Berechtigung,
 * Zustände, Version, Liste und `commandId`.
 */
internal class ChangeScenarios(private val ops: ChangeOps, private val cast: Cast) {
    private var counter = 0

    private fun cmd() = "cmd-${++counter}"

    private fun proposing() = cast.proposer.context(ops.proposePermission)

    private fun approving() = cast.approver.context(ops.approvePermission)

    private fun reading() = cast.other.context(ops.readPermission)

    private fun pending(name: String) = ops.create(proposing(), name, cmd())

    private fun ChangeRecord.expect(what: String, state: CatalogChangeState) =
        oracle(this.state == state) { "$what: Zustand ${this.state}, erwartet $state" }

    private fun expectGone(what: String, id: UUID) {
        expectCode(ErrorCode.OBJECT_NOT_FOUND, what) { ops.get(reading(), id) }
    }

    /** SPEC-308 Nr. 2 b), SPEC-423 Nr. 4: der Vorschlag ist `PENDING`; bis zur Freigabe gilt der bisherige Stand. */
    fun proposesPending() {
        val created = pending("n-1")
        created.expect("CREATE", CatalogChangeState.PENDING)
        oracle(created.kind == ChangeKind.CREATE && created.baseVersion == null && created.proposedName == "n-1") {
            "CREATE: ${created.kind}, baseVersion ${created.baseVersion}, proposed ${created.proposedName}"
        }
        oracle(created.requestedBy.issuer == ISSUER && created.requestedBy.principalId == cast.proposer.name) {
            "requestedBy ${created.requestedBy}, erwartet den Principal des Vorschlags"
        }
        oracle(created.decidedBy == null && created.decidedAt == null) {
            "decidedBy und decidedAt stehen vor der Entscheidung"
        }
        expectGone("get vor der Freigabe eines CREATE", created.objectId)
        val existing = ops.seed("existing")
        val update = ops.update(proposing(), existing.id, "renamed", existing.version, cmd())
        update.expect("UPDATE", CatalogChangeState.PENDING)
        oracle(update.kind == ChangeKind.UPDATE && update.objectId == existing.id &&
            update.baseVersion == existing.version) {
            "UPDATE: ${update.kind} an ${update.objectId}, baseVersion ${update.baseVersion}"
        }
        oracle(ops.get(reading(), existing.id).name == "existing") { "UPDATE ändert den Stand vor der Freigabe" }
        val doomed = ops.seed("doomed")
        val delete = ops.delete(proposing(), doomed.id, doomed.version, cmd())
        oracle(delete.state == CatalogChangeState.PENDING && delete.kind == ChangeKind.DELETE &&
            delete.proposedName == null && delete.baseVersion == doomed.version) { "DELETE: $delete" }
        oracle(ops.get(reading(), doomed.id).name == "doomed") { "DELETE nimmt das Objekt vor der Freigabe" }
    }

    /** SPEC-308 Nr. 2 und Nr. 5: `APPROVE` wirkt je Art, `REJECT` wirkt nicht. */
    fun appliesOrRejects() {
        val created = pending("n-1")
        val applied = ops.decide(approving(), created.changeId, ApprovalDecision.APPROVE, created.version, cmd())
        applied.expect("APPROVE CREATE", CatalogChangeState.APPLIED)
        oracle(applied.changeId == created.changeId && applied.decidedBy?.principalId == cast.approver.name &&
            applied.decidedAt != null) { "APPROVE: $applied" }
        oracle(applied.requestedBy == created.requestedBy) { "APPROVE ändert requestedBy: ${applied.requestedBy}" }
        val read = ops.get(reading(), created.objectId)
        oracle(read.id == created.objectId && read.name == "n-1") { "get nach APPROVE: $read" }
        val existing = ops.seed("existing")
        val update = ops.update(proposing(), existing.id, "renamed", existing.version, cmd())
        ops.decide(approving(), update.changeId, ApprovalDecision.APPROVE, update.version, cmd())
        val renamed = ops.get(reading(), existing.id)
        oracle(renamed.name == "renamed" && renamed.version > existing.version) { "get nach APPROVE UPDATE: $renamed" }
        val doomed = ops.seed("doomed")
        val delete = ops.delete(proposing(), doomed.id, doomed.version, cmd())
        ops.decide(approving(), delete.changeId, ApprovalDecision.APPROVE, delete.version, cmd())
        expectGone("get nach APPROVE DELETE", doomed.id)
        val second = pending("n-2")
        val rejected = ops.decide(approving(), second.changeId, ApprovalDecision.REJECT, second.version, cmd())
        rejected.expect("REJECT CREATE", CatalogChangeState.REJECTED)
        oracle(rejected.decidedBy?.principalId == cast.approver.name && rejected.decidedAt != null) {
            "REJECT: $rejected"
        }
        expectGone("get nach REJECT eines CREATE", second.objectId)
        val keep = ops.seed("keep")
        val reject = ops.update(proposing(), keep.id, "other-name", keep.version, cmd())
        ops.decide(approving(), reject.changeId, ApprovalDecision.REJECT, reject.version, cmd())
        oracle(ops.get(reading(), keep.id).name == "keep") { "REJECT eines UPDATE ändert den Stand" }
    }

    /**
     * SPEC-308 Nr. 3 a) und b), SPEC-314 Nr. 3: `APPROVE` verlangt eine zweite Person und die Identität. `REJECT`
     * verlangt die zweite Person nicht (SPEC-308 Nr. 2 Tabelle).
     */
    fun needsASecondPerson() {
        val created = pending("n-1")
        fun attempt(who: SecurityContext, expected: ErrorCode, what: String) =
            expectCode(expected, what) {
                ops.decide(who, created.changeId, ApprovalDecision.APPROVE, created.version, cmd())
            }
        attempt(cast.proposer.context(ops.approvePermission), ErrorCode.FOUR_EYES_VIOLATION,
            "APPROVE durch den Principal")
        attempt(cast.sameAsProposer.context(ops.approvePermission), ErrorCode.FOUR_EYES_VIOLATION,
            "APPROVE durch einen anderen Principal derselben Person")
        attempt(cast.approver.context(ops.approvePermission, identified = false),
            ErrorCode.IDENTITY_CONTEXT_MISSING, "APPROVE ohne Identität des Principals")
        val approved = ops.decide(approving(), created.changeId, ApprovalDecision.APPROVE, created.version, cmd())
        approved.expect("APPROVE nach den Abweisungen", CatalogChangeState.APPLIED)
        val second = pending("n-2")
        val rejected = ops.decide(cast.proposer.context(ops.approvePermission), second.changeId,
            ApprovalDecision.REJECT, second.version, cmd())
        rejected.expect("REJECT durch den Vorschlagenden", CatalogChangeState.REJECTED)
    }

    /** SPEC-314 Nr. 2: `propose`, `decide`, `withdraw`, `get`, `list` verlangen die Berechtigung vor der Existenz. */
    fun needsThePermission() {
        val existing = ops.seed("existing")
        val created = pending("n-1")
        val none = cast.other.context()
        val onlyApprove = cast.proposer.context(ops.approvePermission)
        val onlyPropose = cast.approver.context(ops.proposePermission)
        val denied = ErrorCode.ACCESS_DENIED
        expectCode(denied, "create ohne Berechtigung") { ops.create(onlyApprove, "n-2", cmd()) }
        expectCode(denied, "update ohne Berechtigung") {
            ops.update(onlyApprove, existing.id, "renamed", existing.version, cmd())
        }
        expectCode(denied, "delete ohne Berechtigung") { ops.delete(onlyApprove, existing.id, existing.version, cmd()) }
        expectCode(denied, "decide ohne Berechtigung") {
            ops.decide(onlyPropose, created.changeId, ApprovalDecision.APPROVE, created.version, cmd())
        }
        expectCode(denied, "decide eines unbekannten Vorschlags ohne Berechtigung") {
            ops.decide(onlyPropose, uuid(0x999), ApprovalDecision.APPROVE, 1, cmd())
        }
        expectCode(denied, "withdraw ohne Berechtigung durch den Vorschlagenden") {
            ops.withdraw(cast.proposer.context(ops.readPermission), created.changeId, created.version, cmd())
        }
        expectCode(denied, "update einer unbekannten Kennung ohne Berechtigung") {
            ops.update(onlyApprove, uuid(0x999), "renamed", 1, cmd())
        }
        expectCode(denied, "delete einer unbekannten Kennung ohne Berechtigung") {
            ops.delete(onlyApprove, uuid(0x999), 1, cmd())
        }
        expectCode(denied, "withdraw eines unbekannten Vorschlags ohne Berechtigung") {
            ops.withdraw(cast.proposer.context(ops.readPermission), uuid(0x999), 1, cmd())
        }
        expectCode(denied, "get ohne Berechtigung") { ops.get(none, existing.id) }
        expectCode(denied, "get einer unbekannten Kennung ohne Berechtigung") { ops.get(none, uuid(0x999)) }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get einer unbekannten Kennung mit Berechtigung") {
            ops.get(reading(), uuid(0x999))
        }
        expectCode(denied, "list ohne Berechtigung") { ops.list(none, null, null) }
        val update = ops.update(proposing(), existing.id, "renamed", existing.version, cmd())
        oracle(update.state == CatalogChangeState.PENDING) { "kein Vorschlag blieb von den Abweisungen übrig" }
        val approved = ops.decide(approving(), created.changeId, ApprovalDecision.APPROVE, created.version, cmd())
        approved.expect("decide nach den Abweisungen", CatalogChangeState.APPLIED)
    }

    /**
     * SPEC-308 Nr. 2 a) und c): Rücknahme allein durch den Principal des Vorschlags (`issuer` und `principalId`),
     * jeder andere ist `ACCESS_DENIED` und die Urheberschaft geht dem Zustand voraus; jeder andere Übergang ist
     * abgewiesen, der Zustand geht der Vier-Augen-Regel voraus (Nr. 3).
     */
    fun keepsTheStates() {
        val created = pending("n-1")
        val stranger = cast.other.context(ops.proposePermission)
        expectCode(ErrorCode.ACCESS_DENIED, "withdraw durch einen anderen Principal") {
            ops.withdraw(stranger, created.changeId, created.version, cmd())
        }
        expectCode(ErrorCode.ACCESS_DENIED, "withdraw durch einen anderen Principal derselben Person") {
            ops.withdraw(cast.sameAsProposer.context(ops.proposePermission), created.changeId, created.version, cmd())
        }
        expectCode(ErrorCode.ACCESS_DENIED, "withdraw durch dieselbe principalId eines anderen issuer") {
            ops.withdraw(cast.elsewhere.context(ops.proposePermission), created.changeId, created.version, cmd())
        }
        val withdrawn = ops.withdraw(proposing(), created.changeId, created.version, cmd())
        withdrawn.expect("withdraw", CatalogChangeState.WITHDRAWN)
        expectCode(ErrorCode.ACCESS_DENIED, "withdraw nach WITHDRAWN durch einen anderen Principal") {
            ops.withdraw(stranger, created.changeId, withdrawn.version, cmd())
        }
        expectRejected("APPROVE nach WITHDRAWN") {
            ops.decide(approving(), created.changeId, ApprovalDecision.APPROVE, withdrawn.version, cmd())
        }
        val late = expectRejected("APPROVE durch den Vorschlagenden nach WITHDRAWN") {
            ops.decide(cast.proposer.context(ops.approvePermission), created.changeId, ApprovalDecision.APPROVE,
                withdrawn.version, cmd())
        }
        oracle(late.code != ErrorCode.FOUR_EYES_VIOLATION) {
            "der Zustand geht der Vier-Augen-Regel voraus: ${late.code}"
        }
        expectRejected("withdraw nach WITHDRAWN") {
            ops.withdraw(proposing(), created.changeId, withdrawn.version, cmd())
        }
        expectGone("get nach WITHDRAWN", created.objectId)
        val second = pending("n-2")
        val applied = ops.decide(approving(), second.changeId, ApprovalDecision.APPROVE, second.version, cmd())
        expectRejected("REJECT nach APPLIED") {
            ops.decide(approving(), second.changeId, ApprovalDecision.REJECT, applied.version, cmd())
        }
        expectRejected("withdraw nach APPLIED") {
            ops.withdraw(proposing(), second.changeId, applied.version, cmd())
        }
        val rejected = pending("n-3").let {
            ops.decide(approving(), it.changeId, ApprovalDecision.REJECT, it.version, cmd())
        }
        expectRejected("APPROVE nach REJECTED") {
            ops.decide(approving(), rejected.changeId, ApprovalDecision.APPROVE, rejected.version, cmd())
        }
    }

    /**
     * SPEC-308 Nr. 2 a): je Rolle bzw. Angebot höchstens ein Vorschlag `PENDING`; ein zurückgenommener, abgelehnter
     * oder angewendeter sperrt nicht.
     */
    fun allowsOnePendingChange() {
        val first = ops.seed("first")
        val second = ops.seed("second")
        val change = ops.update(proposing(), first.id, "first-b", first.version, cmd())
        expectRejected("zweiter UPDATE bei offenem Vorschlag") {
            ops.update(proposing(), first.id, "first-c", first.version, cmd())
        }
        expectRejected("DELETE bei offenem Vorschlag") { ops.delete(proposing(), first.id, first.version, cmd()) }
        expectRejected("UPDATE bei offenem Vorschlag eines anderen Vorschlagenden") {
            ops.update(cast.sameAsProposer.context(ops.proposePermission), first.id, "first-d", first.version, cmd())
        }
        val other = ops.update(proposing(), second.id, "second-b", second.version, cmd())
        other.expect("UPDATE an einem anderen Objekt", CatalogChangeState.PENDING)
        pending("created-a").expect("erster CREATE", CatalogChangeState.PENDING)
        pending("created-b").expect("zweiter CREATE", CatalogChangeState.PENDING)
        ops.withdraw(proposing(), change.changeId, change.version, cmd())
        val again = ops.update(proposing(), first.id, "first-e", first.version, cmd())
        again.expect("UPDATE nach der Rücknahme", CatalogChangeState.PENDING)
        val rejected = ops.decide(approving(), other.changeId, ApprovalDecision.REJECT, other.version, cmd())
        rejected.expect("REJECT", CatalogChangeState.REJECTED)
        val afterReject = ops.update(proposing(), second.id, "second-c", second.version, cmd())
        afterReject.expect("UPDATE nach REJECT", CatalogChangeState.PENDING)
        ops.decide(approving(), afterReject.changeId, ApprovalDecision.APPROVE, afterReject.version, cmd())
        val current = ops.get(reading(), second.id)
        val afterApply = ops.update(proposing(), second.id, "second-d", current.version, cmd())
        afterApply.expect("UPDATE nach APPROVE", CatalogChangeState.PENDING)
    }

    /**
     * SPEC-308 Nr. 2 c), e) und f), Nr. 3: Berechtigung, Existenz, Urheberschaft, Version, dann Zustand und
     * Vier-Augen-Regel; beim Vorschlag Berechtigung, Existenz, Version, dann der offene Vorschlag und die Definition.
     * `baseVersion` ist die erwartete Version.
     */
    fun checksVersionAndExistenceInOrder() {
        val created = pending("n-1")
        val reachable = cast.proposer.context(ops.proposePermission, ops.readPermission)
        val conflict = ErrorCode.OBJECT_VERSION_CONFLICT
        checksTheExistenceOfAProposal(created)
        expectCode(conflict, "decide mit falscher Version") {
            ops.decide(approving(), created.changeId, ApprovalDecision.APPROVE, created.version + 1, cmd())
        }
        expectCode(conflict, "decide durch den Vorschlagenden mit falscher Version") {
            ops.decide(cast.proposer.context(ops.approvePermission), created.changeId, ApprovalDecision.APPROVE,
                created.version + 1, cmd())
        }
        expectCode(conflict, "withdraw mit falscher Version") {
            ops.withdraw(proposing(), created.changeId, created.version + 1, cmd())
        }
        expectCode(ErrorCode.ACCESS_DENIED, "withdraw durch einen anderen Principal mit falscher Version") {
            ops.withdraw(cast.other.context(ops.proposePermission), created.changeId, created.version + 1, cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "withdraw eines unbekannten Vorschlags") {
            ops.withdraw(reachable, uuid(0x999), 1, cmd())
        }
        val withdrawn = ops.withdraw(proposing(), created.changeId, created.version, cmd())
        expectCode(conflict, "decide nach WITHDRAWN mit falscher Version") {
            ops.decide(approving(), created.changeId, ApprovalDecision.APPROVE, withdrawn.version + 1, cmd())
        }
        expectCode(conflict, "withdraw nach WITHDRAWN mit falscher Version") {
            ops.withdraw(proposing(), created.changeId, withdrawn.version + 1, cmd())
        }
        checksTheVersionOfAProposal(reachable)
    }

    /**
     * SPEC-308 Nr. 2 f), SPEC-126: unbekannt ist `OBJECT_NOT_FOUND` mit Lesen, ohne `ACCESS_DENIED`; dasselbe gilt
     * für `decide` allein mit dem Recht zum Freigeben, und ein fremder Vorschlag ohne Lesen ist nicht unterscheidbar.
     */
    private fun checksTheExistenceOfAProposal(created: ChangeRecord) {
        val denied = ErrorCode.ACCESS_DENIED
        val unknown = uuid(0x999)
        val readingApprover = cast.approver.context(ops.approvePermission, ops.readPermission)
        expectCode(denied, "decide eines unbekannten Vorschlags ohne Lesen") {
            ops.decide(approving(), unknown, ApprovalDecision.APPROVE, 1, cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "decide eines unbekannten Vorschlags mit Lesen") {
            ops.decide(readingApprover, unknown, ApprovalDecision.APPROVE, 1, cmd())
        }
        val onlyPropose = cast.other.context(ops.proposePermission)
        expectCode(denied, "withdraw eines unbekannten Vorschlags ohne Lesen") {
            ops.withdraw(onlyPropose, unknown, 1, cmd())
        }
        expectCode(denied, "withdraw eines fremden Vorschlags ohne Lesen") {
            ops.withdraw(onlyPropose, created.changeId, created.version, cmd())
        }
    }

    private fun checksTheVersionOfAProposal(reachable: SecurityContext) {
        val conflict = ErrorCode.OBJECT_VERSION_CONFLICT
        val existing = ops.seed("existing")
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "UPDATE einer unbekannten Kennung") {
            ops.update(reachable, uuid(0x999), "renamed", 1, cmd())
        }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "DELETE einer unbekannten Kennung") {
            ops.delete(reachable, uuid(0x999), 1, cmd())
        }
        expectCode(conflict, "UPDATE mit falscher Version") {
            ops.update(proposing(), existing.id, "renamed", existing.version + 1, cmd())
        }
        expectCode(conflict, "DELETE mit falscher Version") {
            ops.delete(proposing(), existing.id, existing.version + 1, cmd())
        }
        val onlyApprove = cast.proposer.context(ops.approvePermission)
        expectCode(ErrorCode.ACCESS_DENIED, "UPDATE mit falscher Version ohne Berechtigung") {
            ops.update(onlyApprove, existing.id, "renamed", existing.version + 1, cmd())
        }
        val update = ops.update(proposing(), existing.id, "renamed", existing.version, cmd())
        update.expect("UPDATE nach den Abweisungen", CatalogChangeState.PENDING)
        expectCode(conflict, "UPDATE mit falscher Version bei offenem Vorschlag") {
            ops.update(proposing(), existing.id, "renamed-b", existing.version + 1, cmd())
        }
        expectCode(conflict, "UPDATE mit ungültiger Definition und falscher Version") {
            ops.proposeRaw(proposing(), existing.id, ChangeKind.UPDATE, Proposal.INVALID, existing.version + 1, cmd())
        }
        ops.decide(approving(), update.changeId, ApprovalDecision.APPROVE, update.version, cmd())
        val current = ops.get(reading(), existing.id).version
        val next = ops.update(proposing(), existing.id, "renamed-c", current, cmd())
        oracle(next.baseVersion == current) {
            "baseVersion nach einer Änderung: ${next.baseVersion}, erwartet $current"
        }
    }

    /**
     * SPEC-308 Nr. 2 d) und SPEC-440 Nr. 5: Form des Vorschlags je Art, vor der Berechtigung; ein Wert, der nicht
     * stehen soll, wird nicht ignoriert.
     */
    fun checksTheFormOfAProposal() {
        val existing = ops.seed("existing")
        val version = existing.version
        val create = ChangeKind.CREATE
        val update = ChangeKind.UPDATE
        val delete = ChangeKind.DELETE
        val bad: Map<String, (SecurityContext) -> ChangeRecord> = mapOf(
            "CREATE mit Kennung" to { c -> ops.proposeRaw(c, existing.id, create, Proposal.VALID, null, cmd()) },
            "CREATE mit erwarteter Version" to { c -> ops.proposeRaw(c, null, create, Proposal.VALID, version, cmd()) },
            "CREATE ohne Definition" to { c -> ops.proposeRaw(c, null, create, Proposal.NONE, null, cmd()) },
            "UPDATE ohne Kennung" to { c -> ops.proposeRaw(c, null, update, Proposal.VALID, version, cmd()) },
            "UPDATE ohne erwartete Version" to { c ->
                ops.proposeRaw(c, existing.id, update, Proposal.VALID, null, cmd())
            },
            "UPDATE ohne Definition" to { c -> ops.proposeRaw(c, existing.id, update, Proposal.NONE, version, cmd()) },
            "DELETE ohne Kennung" to { c -> ops.proposeRaw(c, null, delete, Proposal.NONE, version, cmd()) },
            "DELETE ohne erwartete Version" to { c ->
                ops.proposeRaw(c, existing.id, delete, Proposal.NONE, null, cmd())
            },
            "DELETE mit Definition" to { c ->
                ops.proposeRaw(c, existing.id, delete, Proposal.VALID, version, cmd())
            },
        )
        val none = cast.other.context()
        for ((label, call) in bad) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, label) { call(proposing()) }
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "$label ohne Berechtigung") { call(none) }
        }
        oracle(ops.get(reading(), existing.id).name == "existing") { "eine Abweisung ändert das Objekt" }
        val valid = ops.update(proposing(), existing.id, "renamed", version, cmd())
        valid.expect("UPDATE nach den Abweisungen", CatalogChangeState.PENDING)
        pending("n-1").expect("CREATE nach den Abweisungen", CatalogChangeState.PENDING)
    }

    /** SPEC-314 Nr. 8 e) und SPEC-300 Nr. 6: aufsteigend nach Kennung, seitenweise, nur der eigene Mandant. */
    fun listsInPages() {
        val ids = listOf("s-1", "s-2", "s-3").map { ops.seed(it).id }.sortedWith(UNSIGNED_ID_ORDER)
        val all = ops.list(reading(), null, null)
        oracle(all.first.map { it.id } == ids && all.second == null) {
            "list: ${all.first.map { it.id }}, ${all.second}"
        }
        val head = ops.list(reading(), null, 2)
        oracle(head.first.map { it.id } == ids.take(2) && head.second != null) { "erste Seite: $head" }
        val tail = ops.list(reading(), head.second, 2)
        oracle(tail.first.map { it.id } == ids.drop(2) && tail.second == null) { "zweite Seite: $tail" }
        oracle(ops.list(reading(), null, 3).second == null) { "nextCursor bei genau limit Einträgen" }
        val foreign = cast.other.context(ops.readPermission, tenant = TENANT_B)
        oracle(ops.list(foreign, null, null).first.isEmpty()) { "list im Mandanten B nennt Einträge des Mandanten A" }
        expectCode(ErrorCode.OBJECT_NOT_FOUND, "get im Mandanten B") { ops.get(foreign, ids.first()) }
        expectCode(ErrorCode.ACCESS_DENIED, "list mit limit 0 ohne Berechtigung") {
            ops.list(cast.other.context(), null, 0)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "list im Mandanten B mit limit 0") { ops.list(foreign, null, 0) }
        repeat(DEFAULT_LIMIT - ids.size + 1) { ops.seed("more-$it") }
        checksTheLimit("list", DEFAULT_LIMIT + 1) { limit ->
            ops.list(reading(), null, limit).let { it.first.size to (it.second != null) }
        }
    }

    /** SPEC-443 Nr. 1 bis 4: Form, Wiederholung, anderer Inhalt, Geltung je Principal. */
    fun repeatsByCommandId() {
        val first = ops.create(proposing(), "n-1", "dup")
        val again = ops.create(proposing(), "n-1", "dup")
        oracle(again.changeId == first.changeId && again.version == first.version) {
            "Wiederholung: $again, erwartet $first"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "dieselbe commandId mit anderem Inhalt") {
            ops.create(proposing(), "n-2", "dup")
        }
        val independent = ops.create(cast.sameAsProposer.context(ops.proposePermission), "n-3", "dup")
        oracle(independent.changeId != first.changeId) { "dieselbe commandId eines anderen Principals ist unabhängig" }
        val other = cast.sameAsProposer.context(ops.proposePermission)
        val withdrawn = ops.withdraw(other, independent.changeId, independent.version, "dup")
        oracle(withdrawn.changeId == independent.changeId) {
            "dieselbe commandId einer anderen Operation ist unabhängig"
        }
        for (bad in listOf("", "a b", "x".repeat(129))) {
            expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "commandId der Länge ${bad.length}") {
                ops.create(proposing(), "n-4", bad)
            }
        }
        ops.create(proposing(), "n-5", "x".repeat(128))
        ops.create(proposing(), "n-6", "A-z_0.9:")
        val decided = ops.decide(approving(), first.changeId, ApprovalDecision.APPROVE, first.version, "decide-1")
        val replay = ops.decide(approving(), first.changeId, ApprovalDecision.APPROVE, first.version, "decide-1")
        oracle(replay.state == CatalogChangeState.APPLIED && replay.version == decided.version) {
            "Wiederholung der Entscheidung: $replay, erwartet $decided"
        }
        expectCode(ErrorCode.COMMAND_ID_CONFLICT, "decide mit anderer Entscheidung") {
            ops.decide(approving(), first.changeId, ApprovalDecision.REJECT, first.version, "decide-1")
        }
    }
}

/** SPEC-288: `limit` ohne Angabe ist [DEFAULT_LIMIT], eine Zahl außerhalb von 1 bis [MAX_LIMIT] ist abgewiesen. */
internal const val DEFAULT_LIMIT = 100
internal const val MAX_LIMIT = 1000

/**
 * Prüft `limit` am Rand einer Liste mit [entries] Einträgen (mehr als [DEFAULT_LIMIT], höchstens [MAX_LIMIT]): [page]
 * liefert die Zahl der Einträge einer Seite und ob `nextCursor` steht.
 */
internal fun checksTheLimit(what: String, entries: Int, page: (Int?) -> Pair<Int, Boolean>) {
    check(entries in DEFAULT_LIMIT + 1..MAX_LIMIT) { "Aufbau von $what" }
    for (bad in listOf(0, -1, MAX_LIMIT + 1, Int.MAX_VALUE)) {
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "$what mit limit $bad") { page(bad) }
    }
    val one = page(1)
    oracle(one == 1 to true) { "$what mit limit 1: $one" }
    val most = page(MAX_LIMIT)
    oracle(most == entries to false) { "$what mit limit $MAX_LIMIT: $most, erwartet $entries Einträge ohne nextCursor" }
    val default = page(null)
    oracle(default == DEFAULT_LIMIT to true) { "$what ohne limit: $default, erwartet $DEFAULT_LIMIT Einträge" }
}
