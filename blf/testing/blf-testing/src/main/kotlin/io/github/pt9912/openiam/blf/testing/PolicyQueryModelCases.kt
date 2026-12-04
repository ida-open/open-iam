package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.api.SimulationActor
import io.github.pt9912.openiam.blf.api.SimulationRequest
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.SIMULATE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/** `PQP-SC-01` bis `PQP-SC-06`: `checkModel` und die Form von `packageRef` (SPEC-387 Nr. 8, Nr. 9 a), b)). */
internal object PolicyQueryModelCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private const val DELETE = "object.delete"
    private const val ATTRIBUTE_READ = "attribute.read"
    private val reference = Regex("[A-Za-z0-9._-]{64}")
    private const val LONGEST = 64

    private fun PolicyQuerySetup.check(ref: PackageRef) = port.checkModel(caller, ref)

    /**
     * Kennungen aus Regeln in anderer Reihenfolge und mit Wiederholung: jede Liste aufsteigend und ohne Doppel. Dazu
     * die Menge nach SPEC-386 Nr. 1: der Schritt `roleOwner` nennt die Relationsart `roleOwner` und das Attribut
     * `owners`, `reviewer` allein die Relationsart `reviewer`, und ein berechnetes Attribut, das eine Regel liest,
     * bringt alle Attribute und Beziehungen, die seine Berechnung transitiv liest; ein berechnetes Attribut, das keine
     * Regel liest, bringt nichts.
     */
    fun rightsRelevantAreAscendingAndDistinct(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val rules = listOf(
            allowance("r-1", READ).copy(
                attributeIds = setOf("zeta", "alpha"), relationTypeIds = setOf("member"), permission = "role.read",
            ),
            prohibition("r-2", UPDATE).copy(
                attributeIds = setOf("alpha", "mid"), relationTypeIds = setOf("manager", "member"),
                permission = "role.edit",
            ),
            allowance("r-3", DELETE).copy(permission = "role.edit"),
        )
        val report = check(model(ModelSeed(rules)))
        val expected = RightsRelevant(
            listOf("alpha", "mid", "zeta"), listOf("manager", "member"), listOf("role.edit", "role.read"),
        )
        oracle(report.rightsRelevant == expected) { "rightsRelevant ist ${report.rightsRelevant}, erwartet $expected" }
        val none = check(model(ModelSeed(listOf(allowance("r-4", READ))), packageId = "plain")).rightsRelevant
        oracle(none == RightsRelevant(emptyList(), emptyList(), emptyList())) {
            "ein Modell ohne Kennungen nennt rightsRelevant $none"
        }
        val steps = listOf(
            allowance("r-5", READ).copy(roleOwner = true, relationTypeIds = setOf("manager")),
            allowance("r-6", UPDATE).copy(reviewer = true),
            allowance("r-7", DELETE).copy(attributeIds = setOf("calc-a")),
        )
        val calculated = listOf(
            CalculatedSeed("calc-a", setOf("base-x", "calc-b"), setOf("calc-rel-1")),
            CalculatedSeed("calc-b", setOf("base-y"), setOf("calc-rel-2", "manager")),
            CalculatedSeed("calc-c", setOf("base-z"), setOf("calc-rel-3")),
        )
        val derived = check(model(ModelSeed(steps, calculated = calculated), packageId = "derived")).rightsRelevant
        val full = RightsRelevant(
            listOf("base-x", "base-y", "calc-a", "calc-b", "owners"),
            listOf("calc-rel-1", "calc-rel-2", "manager", "reviewer", "roleOwner"),
            emptyList(),
        )
        oracle(derived == full) { "rightsRelevant mit Schritten und berechnetem Attribut ist $derived, erwartet $full" }
    }

    /**
     * Verstöße mit Code, Regel und Feldpfad, ohne den Wert, nach `ruleId`, `fieldPath`, `code` geordnet (Bytefolge in
     * UTF-8, Fehlendes zuerst, Gleiches einmal); mit einem Verstoß ist `testResults` leer, ohne einen nicht.
     */
    fun reportsContentErrorsWithoutValues(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val wide = "r-\uFF5A"
        val supplementary = "r-\uD835\uDC9C"
        val rejected = ErrorCode.RULE_PACKAGE_REJECTED
        val missing = ErrorCode.POLICY_RELATION_TARGET_MISSING
        val faults = listOf(
            FaultSeed(missing, "r-b", "rules[2].target", "wert-eins"),
            FaultSeed(rejected, supplementary, "protectedAttributes[1]", "wert-zwei"),
            FaultSeed(rejected, "r-b", "rules[2].target", "wert-drei"),
            FaultSeed(rejected, null, "protectedAttributes[0]", "wert-vier"),
            FaultSeed(rejected, "r-b", null, "wert-fünf"),
            FaultSeed(rejected, wide, "protectedAttributes[1]", "wert-sechs"),
            FaultSeed(missing, "r-b", "rules[2].target", "wert-sieben"),
            FaultSeed(rejected, "r-Z", "rules[0].a", "wert-acht"),
        )
        val cases = listOf(TestCaseSeed("c-1", READ, TestExpectation.ALLOW))
        val report = check(model(ModelSeed(listOf(allowance("r-ok", READ)), cases, faults)))
        val expected = listOf(
            ModelContentError(rejected, null, "protectedAttributes[0]"),
            ModelContentError(rejected, "r-Z", "rules[0].a"),
            ModelContentError(rejected, "r-b", null),
            ModelContentError(missing, "r-b", "rules[2].target"),
            ModelContentError(rejected, "r-b", "rules[2].target"),
            ModelContentError(rejected, wide, "protectedAttributes[1]"),
            ModelContentError(rejected, supplementary, "protectedAttributes[1]"),
        )
        oracle(report.contentErrors == expected) { "contentErrors ist ${report.contentErrors}, erwartet $expected" }
        oracle(faults.none { report.toString().contains(it.value) }) { "der Bericht nennt den Wert eines Verstoßes" }
        oracle(report.testResults.isEmpty()) { "ein Modell mit Verstoß nennt testResults ${report.testResults}" }
        val clean = check(model(ModelSeed(listOf(allowance("r-ok", READ)), cases), packageId = "clean"))
        oracle(clean.contentErrors.isEmpty()) { "ein Modell ohne Verstoß nennt contentErrors ${clean.contentErrors}" }
        oracle(clean.testResults.size == 1) { "ein Modell ohne Verstoß nennt testResults ${clean.testResults}" }
    }

    /**
     * Ergebnisse in Reihenfolge der Fälle: bestanden, abweichend, `HIDE` erwartet, `HIDE` statt `ALLOW`, nicht
     * auswertbar neben einer zutreffenden Erlaubnis (`FAILED` besteht nie).
     */
    fun reportsTestResultsInTheOrderOfTheCases(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val rules = listOf(
            allowance("r-read", READ),
            prohibition("r-hide", ATTRIBUTE_READ),
            allowance("r-ok", DELETE),
            allowance("r-fail", DELETE).copy(fails = ErrorCode.POLICY_UNAVAILABLE),
        )
        val cases = listOf(
            TestCaseSeed("c-3", READ, TestExpectation.ALLOW),
            TestCaseSeed("c-1", UPDATE, TestExpectation.ALLOW),
            TestCaseSeed("c-2", ATTRIBUTE_READ, TestExpectation.HIDE),
            TestCaseSeed("c-9", DELETE, TestExpectation.DENY),
            TestCaseSeed("c-0", UPDATE, TestExpectation.DENY),
            TestCaseSeed("c-5", ATTRIBUTE_READ, TestExpectation.ALLOW),
        )
        val results = check(model(ModelSeed(rules, testCases = cases))).testResults
        val expected = listOf(
            ModelTestResult("c-3", TestExpectation.ALLOW, TestOutcome.ALLOW, true),
            ModelTestResult("c-1", TestExpectation.ALLOW, TestOutcome.DENY, false),
            ModelTestResult("c-2", TestExpectation.HIDE, TestOutcome.HIDE, true),
            ModelTestResult("c-9", TestExpectation.DENY, TestOutcome.FAILED, false),
            ModelTestResult("c-0", TestExpectation.DENY, TestOutcome.DENY, true),
            ModelTestResult("c-5", TestExpectation.ALLOW, TestOutcome.HIDE, false),
        )
        oracle(results == expected) { "testResults ist $results, erwartet $expected" }
    }

    /**
     * Mit aktivem Modell verlangt `checkModel` die Erlaubnis `policy.model.simulate`, ein Verbot dafür gilt; ohne eines
     * keine, dann entscheidet die Form der Referenz.
     */
    fun checkNeedsThePermissionWhileAModelIsActive(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val draft = model(allowance("r-read", READ))
        oracle(check(draft).contentErrors.isEmpty()) { "checkModel ohne aktives Modell liefert Verstöße" }
        val unknown = draft.copy(packageId = "unknown")
        expectInvalid("checkModel ohne aktives Modell, unbekannte Referenz") { check(unknown) }
        activate(allowance("r-read", READ), granted = false)
        expectDenied("checkModel, aktives Modell ohne die Erlaubnis") { check(draft) }
        activate(prohibition("p-ban", SIMULATE, null), packageId = "banned")
        expectDenied("checkModel, aktives Modell mit Erlaubnis und Verbot") { check(draft) }
        activate(allowance("r-read", READ), granted = true, packageId = "granting")
        oracle(check(draft).contentErrors.isEmpty()) { "checkModel mit der Erlaubnis liefert Verstöße" }
    }

    /**
     * Ein Stand, den es im Geltungsraum nicht gibt oder der kein Modell trägt, ist `SCHEMA_VALIDATION_FAILED`; ohne
     * die Erlaubnis `ACCESS_DENIED`, auch mit unbekanntem oder 65 Zeichen langem `packageId`.
     */
    fun refusesAReferenceThatNamesNoModel(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val draft = model(allowance("r-read", READ))
        val other = model(allowance("r-other", UPDATE), packageId = "other")
        val request = SimulationRequest(SimulationActor.Subject(QuerySubject.Self), READ, objectOf())
        activate(allowance("r-read", READ))
        check(draft)
        port.simulate(caller, draft, listOf(request))
        val installation = fixture.principal(null)
        val refused = mapOf(
            "unbekannte packageId" to draft.copy(packageId = "unknown"),
            "unbekannte version" to draft.copy(version = "2"),
            "fremder digest" to draft.copy(digest = other.digest),
            "Stand mit Regelpaket" to fixture.submitRulePackage(tenantId),
            "Stand eines anderen Mandanten" to model(ModelSeed(emptyList()), "only-b", "1", B),
            "Stand der Installation" to model(ModelSeed(emptyList()), "only-installation", "1", null),
        )
        for ((what, ref) in refused) {
            expectInvalid("checkModel mit $what") { check(ref) }
            expectInvalid("simulate mit $what") { port.simulate(caller, ref, listOf(request)) }
        }
        expectInvalid("checkModel der Installation mit dem Stand eines Mandanten") {
            port.checkModel(installation, draft)
        }
        val tooLong = draft.copy(packageId = "x".repeat(LONGEST + 1))
        expectInvalid("checkModel mit 65 Zeichen") { check(tooLong) }
        activate(allowance("r-read", READ), granted = false, packageId = "no-grant")
        val unknown = draft.copy(packageId = "unknown")
        for ((what, ref) in mapOf("unbekannte packageId" to unknown, "65 Zeichen" to tooLong)) {
            expectDenied("checkModel ohne die Erlaubnis, $what") { check(ref) }
        }
    }

    /** `packageId` und `version` aus 64 Zeichen der Menge `[A-Za-z0-9._-]` sind gültig. */
    fun acceptsTheLongestReference(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val id = "aZ09._-".repeat(LONGEST).take(LONGEST)
        val version = "-_.90Za".repeat(LONGEST).take(LONGEST)
        oracle(reference.matches(id) && reference.matches(version)) { "der Aufbau der Kennungen trifft die Form nicht" }
        val ref = model(ModelSeed(listOf(allowance("r-read", READ))), id, version)
        oracle(check(ref).contentErrors.isEmpty()) { "checkModel mit 64 Zeichen je Kennung liefert Verstöße" }
        activate(allowance("r-read", READ))
        val request = SimulationRequest(SimulationActor.Subject(QuerySubject.Self), READ, objectOf())
        oracle(port.simulate(caller, ref, listOf(request)).size == 1) { "simulate mit 64 Zeichen je Kennung" }
    }

    private fun objectOf() = Resource(ResourceKind.OBJECT, TYPE, contractId(1))
}
