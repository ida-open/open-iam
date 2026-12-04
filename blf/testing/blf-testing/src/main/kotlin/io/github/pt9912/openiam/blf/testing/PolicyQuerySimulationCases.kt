package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SimulationActor
import io.github.pt9912.openiam.blf.api.SimulationRequest
import io.github.pt9912.openiam.blf.api.SimulationResult
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/** `PQP-SC-07` bis `PQP-SC-13`: `simulate` (SPEC-387 Nr. 6, Nr. 8, Nr. 9 c)). */
internal object PolicyQuerySimulationCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private const val DELETE = "object.delete"
    private const val WRITE = "attribute.write"
    private const val DRAFT_ONLY_TYPE = "draft-only-type"

    private fun resource(typeId: String) = Resource(ResourceKind.OBJECT, typeId, contractId(1))

    private fun self(action: String, typeId: String = TYPE) =
        SimulationRequest(SimulationActor.Subject(QuerySubject.Self), action, resource(typeId))

    private fun process(process: PolicyProcess, action: String, typeId: String = TYPE) =
        SimulationRequest(SimulationActor.Process(process), action, resource(typeId))

    private fun PolicyQuerySetup.simulate(draft: PackageRef, vararg requests: SimulationRequest) =
        port.simulate(caller, draft, requests.toList())

    private fun expectOutcomes(what: String, result: SimulationResult, draft: QueryOutcome, active: QueryOutcome?) {
        oracle(result.draft.outcome == draft) { "$what: draft ${result.draft.outcome}, erwartet $draft" }
        oracle(result.active?.outcome == active) { "$what: active ${result.active?.outcome}, erwartet $active" }
        oracle(result.differs == (active == null || draft != active)) { "$what: differs ${result.differs}" }
    }

    /** Je Eintrag `{ draft, active, differs }` in der Reihenfolge der Einträge; `active` trägt den aktiven Stand. */
    fun answersEveryEntryWithDraftAndActive(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val active = activate(allowance("a-read", READ), allowance("a-update", UPDATE))
        val draft = model(allowance("d-read", READ), allowance("d-delete", DELETE))
        val results = simulate(draft, self(UPDATE), self(READ), self(DELETE))
        oracle(results.size == 3) { "simulate liefert ${results.size} Ergebnisse für 3 Einträge" }
        expectOutcomes("Eintrag 1 (update)", results[0], QueryOutcome.DENY, QueryOutcome.ALLOW)
        expectOutcomes("Eintrag 2 (read)", results[1], QueryOutcome.ALLOW, QueryOutcome.ALLOW)
        expectOutcomes("Eintrag 3 (delete)", results[2], QueryOutcome.ALLOW, QueryOutcome.DENY)
        oracle(results.all { it.active?.model == active }) { "active nennt nicht den aktiven Stand $active" }
        oracle(results.all { it.draft.complete && it.draft.unconsidered.isEmpty() }) { "draft ist unvollständig" }
        oracle(results.all { it.active?.complete == true && it.active?.unconsidered?.isEmpty() == true }) {
            "active ist unvollständig"
        }
    }

    /** Der Entwurf wird nicht wirksam: der aktive Stand bleibt, und ein zweiter Aufruf liefert dasselbe. */
    fun leavesTheActiveModelAlone(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val active = activate(allowance("a-read", READ))
        val draft = model(allowance("d-update", UPDATE))
        val first = simulate(draft, self(READ), self(UPDATE))
        expectOutcomes("entfernte Erlaubnis", first[0], QueryOutcome.DENY, QueryOutcome.ALLOW)
        expectOutcomes("neue Erlaubnis", first[1], QueryOutcome.ALLOW, QueryOutcome.DENY)
        oracle(fixture.activeModel(tenantId) == active) { "nach simulate ist ${fixture.activeModel(tenantId)} aktiv" }
        val second = simulate(draft, self(READ), self(UPDATE))
        oracle(second == first) { "ein zweiter Aufruf liefert $second statt $first" }
    }

    /** Kennt der aktive Stand die Anfrage nicht, fehlt `active`, und `differs` ist wahr, auch bei `DENY` im Entwurf. */
    fun omitsTheActiveWhereItCannotEvaluate(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        activate(allowance("a-read", READ))
        val draft = model(allowance("d-read", READ), allowance("d-new", READ, DRAFT_ONLY_TYPE))
        val results = simulate(draft, self(READ, DRAFT_ONLY_TYPE), self(UPDATE, DRAFT_ONLY_TYPE), self(READ))
        expectOutcomes("Kennung allein im Entwurf, erlaubt", results[0], QueryOutcome.ALLOW, null)
        expectOutcomes("Kennung allein im Entwurf, ohne Erlaubnis", results[1], QueryOutcome.DENY, null)
        expectOutcomes("Kennung beider Stände", results[2], QueryOutcome.ALLOW, QueryOutcome.ALLOW)
    }

    /** Ein Prozess fragt allein mit Erlaubnissen, die ihn nennen; eine Erlaubnis ohne `process` gilt für keinen. */
    fun asksAsAProcess(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val x = PolicyProcess("package", "process-x")
        val y = PolicyProcess("package", "process-y")
        activate()
        val draft = model(allowance("d-x", WRITE).copy(process = x), allowance("d-plain", WRITE, "plain-type"))
        val results = simulate(
            draft,
            process(x, WRITE), self(WRITE, "plain-type"), process(y, WRITE), self(WRITE),
            process(x, WRITE, "plain-type"),
        )
        val expected = listOf(
            QueryOutcome.ALLOW, QueryOutcome.ALLOW, QueryOutcome.DENY, QueryOutcome.DENY, QueryOutcome.DENY,
        )
        val labels = listOf(
            "Prozess X", "Principal, Erlaubnis ohne process", "Prozess Y", "Principal, Erlaubnis mit process",
            "Prozess X, Erlaubnis ohne process",
        )
        results.forEachIndexed { index, result ->
            oracle(result.draft.outcome == expected[index]) {
                "${labels[index]}: draft ${result.draft.outcome}, erwartet ${expected[index]}"
            }
        }
        oracle(results.size == expected.size) { "simulate liefert ${results.size} Ergebnisse" }
    }

    /** Ein Eintrag, der sich nicht treffen lässt, ist `DENY` mit dem Code; die übrigen Einträge bleiben unberührt. */
    fun deniesAnEntryThatCannotBeDecided(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        activate()
        val draft = model(
            allowance("d-read", READ),
            allowance("d-update", UPDATE).copy(fails = ErrorCode.POLICY_UNAVAILABLE),
            allowance("d-delete", DELETE).copy(fails = ErrorCode.POLICY_LIMIT_EXCEEDED),
        )
        val results = simulate(draft, self(READ), self(UPDATE), self(DELETE))
        oracle(results.size == 3) { "simulate liefert ${results.size} Ergebnisse für 3 Einträge" }
        val draftOutcomes = results.map { it.draft.outcome }
        val expected = listOf(QueryOutcome.ALLOW, QueryOutcome.DENY, QueryOutcome.DENY)
        oracle(draftOutcomes == expected) { "draft ist $draftOutcomes, erwartet $expected" }
        val codes = results.map { it.draft.code }
        val expectedCodes = listOf(null, ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)
        oracle(codes == expectedCodes) { "code ist $codes, erwartet $expectedCodes" }
    }

    /** Ohne aktives Modell und ohne dessen Erlaubnis `policy.model.simulate` ist `simulate` `ACCESS_DENIED`. */
    fun needsAnActiveModelAndThePermission(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val draft = model(allowance("d-read", READ))
        expectDenied("simulate ohne aktives Modell") { simulate(draft, self(READ)) }
        activate(allowance("a-read", READ), granted = false)
        expectDenied("simulate, aktives Modell ohne die Erlaubnis") { simulate(draft, self(READ)) }
        activate(allowance("a-read", READ), packageId = "granting")
        val results = simulate(draft, self(READ))
        oracle(results.size == 1) { "simulate mit der Erlaubnis liefert ${results.size} Ergebnisse" }
    }

    /** Höchstens `POLICY_BATCH_MAX` Einträge: genau der Wert gelingt, einer darüber ist `SCHEMA_VALIDATION_FAILED`. */
    fun limitsTheBatch(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        activate(allowance("a-read", READ))
        val draft = model(allowance("d-read", READ))
        val max = fixture.batchMax
        oracle(simulate(draft).isEmpty()) { "simulate ohne Einträge liefert Ergebnisse" }
        val full = port.simulate(caller, draft, List(max) { self(READ) })
        oracle(full.size == max) { "simulate mit $max Einträgen liefert ${full.size} Ergebnisse" }
        expectInvalid("simulate mit ${max + 1} Einträgen") {
            port.simulate(caller, draft, List(max + 1) { self(READ) })
        }
    }
}
