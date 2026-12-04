package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.UnitOfWork

/** Mittel des Aufrufers hinter dem Vertrag: Modellstände im Geltungsraum eines Mandanten ablegen. */
fun interface ModelStands {
    /** Legt einen Stand mit Modell unter [packageId] und [version] im Mandanten ab; sein `digest` folgt dem Inhalt. */
    fun submit(tenantId: TenantId, model: ModelSeed, packageId: String, version: String): PackageRef
}

/** Aufbau der Fälle von `PolicyModelCompiler`: der Vertrag, die Ablage der Stände und die `UnitOfWork`. */
class PolicyModelCompilerSubject(
    val compiler: PolicyModelCompiler,
    val stands: ModelStands,
    val unitOfWork: UnitOfWork,
)

/**
 * Fälle des Vertrags `PolicyModelCompiler` (`portId` [PORT_ID]) nach SPEC-388 Nr. 1, SPEC-384 Nr. 3 bis Nr. 5 und
 * SPEC-304 Nr. 1 (`ISO-01`). `ISO-03` gilt nicht: Der Vertrag schreibt nichts.
 */
object PolicyModelCompilerContract {
    const val PORT_ID = "policy-model-compiler"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private const val READ = "object.read"
    private const val FIELD = "rules[0].actions[0]"
    private val inA = ModelSeed(
        rules = listOf(RuleSeed("rule-a", RuleEffect.ALLOWANCE, READ, relationTypeIds = setOf("relation-a"))),
        testCases = listOf(TestCaseSeed("case-1", READ, TestExpectation.ALLOW)),
    )
    private val inB = ModelSeed(
        rules = listOf(RuleSeed("rule-b", RuleEffect.PROHIBITION, READ, relationTypeIds = setOf("relation-b"))),
        testCases = listOf(TestCaseSeed("case-1", READ, TestExpectation.ALLOW)),
    )
    private val faultyInB = ModelSeed(
        rules = listOf(RuleSeed("rule-q", RuleEffect.ALLOWANCE, READ)),
        faults = listOf(FaultSeed(ErrorCode.RULE_PACKAGE_REJECTED, "rule-q", FIELD, "contract-secret")),
    )

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicyModelCompilerSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(ContractCase("ISO-01", ::resolvesStandsPerTenant))

    private fun result(actual: TestOutcome, passed: Boolean) =
        ModelTestResult("case-1", TestExpectation.ALLOW, actual, passed)

    private fun PolicyModelCompilerSubject.check(tenantId: TenantId, ref: PackageRef): ModelCheckReport? =
        unitOfWork.read(tenantId) { tx -> compiler.check(tx, tenantId, ref) }

    private fun PolicyModelCompilerSubject.expectNone(what: String, tenantId: TenantId, ref: PackageRef) {
        val report = check(tenantId, ref)
        oracle(report == null) { "check unter $tenantId mit $what liefert einen Bericht, erwartet keinen: $report" }
    }

    private fun PolicyModelCompilerSubject.expectReport(what: String, tenantId: TenantId, ref: PackageRef) =
        check(tenantId, ref) ?: throw ContractViolation("check unter $tenantId mit $what liefert keinen Bericht")

    /**
     * `ISO-01`: derselbe `packageId` und dieselbe Version mit verschiedenem Inhalt und `digest` in A und B (A: der
     * Prüffall besteht, B: er scheitert), dazu ein Stand `q`/1 mit einem Inhaltsfehler allein in B. Unter A liefert
     * `check` den Bericht von A, mit den rechterelevanten Kennungen von A; der Stand `q`/1 von B, `p`/1 mit dem
     * `digest` von B, eine unbekannte Version und ein Stand, der nur in A besteht, unter B sind wie nicht vorhanden
     * (derselbe Weg wie bei `checkModel` in `ISO-10`, SPEC-304 Nr. 1). Die Signatur ist eine Lesart von SPEC-388 Nr. 1.
     */
    private fun resolvesStandsPerTenant(subject: PolicyModelCompilerSubject) = with(subject) {
        val refA = stands.submit(A, inA, "p", "1")
        val refB = stands.submit(B, inB, "p", "1")
        val refFaulty = stands.submit(B, faultyInB, "q", "1")
        oracle(refA.digest != refB.digest) { "Aufbau: die Stände von A und B tragen denselben digest ${refA.digest}" }
        val reportA = expectReport("dem Stand von A", A, refA)
        oracle(reportA.contentErrors.isEmpty() && reportA.rightsRelevant.relationTypeIds == listOf("relation-a")) {
            "check unter A liefert nicht den Inhalt von A (ohne Inhaltsfehler, Relationsart relation-a): $reportA"
        }
        oracle(reportA.testResults == listOf(result(TestOutcome.ALLOW, true))) {
            "check unter A liefert für den Prüffall von A ${reportA.testResults}"
        }
        expectNone("dem Stand q/1 von B", A, refFaulty)
        expectNone("p/1 mit dem digest von B", A, refB)
        expectNone("p/2", A, refA.copy(version = "2"))
        expectNone("dem Stand von A", B, refA)
        val reportB = expectReport("dem Stand von B", B, refB)
        oracle(reportB.rightsRelevant.relationTypeIds == listOf("relation-b") && reportB.contentErrors.isEmpty()) {
            "check unter B liefert nicht den Inhalt von B (ohne Inhaltsfehler, Relationsart relation-b): $reportB"
        }
        oracle(reportB.testResults == listOf(result(TestOutcome.DENY, false))) {
            "check unter B liefert für den Prüffall von B ${reportB.testResults}"
        }
        val errors = expectReport("dem Stand q/1 von B", B, refFaulty).contentErrors
        oracle(errors == listOf(ModelContentError(ErrorCode.RULE_PACKAGE_REJECTED, "rule-q", FIELD))) {
            "check unter B liefert für q/1 die Inhaltsfehler $errors"
        }
    }
}
