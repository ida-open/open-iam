package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelTestResult
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RightsRelevant
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/** Geprüfte Referenz und kanonischer Inhalt vor der Entgegennahme (SPEC-388 Nr. 1 c)). */
data class PreparedModelStand(val ref: PackageRef, val canonicalContent: String)

/**
 * Eingebetteter Modellprüffall (SPEC-384 Nr. 4). [principal] stellt die Anfrage ohne Rollen und Systemrollen.
 * Bei [relation] ist die Quelle das abgefragte Objekt vom Typ [PolicyQueryFixtures.TYPE], das Ziel die aktive
 * PERSON-Identität des Principals. Der Prüffall führt diese Objekte und die eine wirksame Relation in seinem
 * Anfangszustand. Ohne [relation] ist die Ressource TENANT und der Principal hat keine Identität.
 */
data class CompilerModelSeed(
    val rules: List<RuleSeed>,
    val test: TestCaseSeed,
    val principal: Actor,
    val relation: RelationRef?,
)

/** Mittel des Aufrufers zur Vorbereitung und Entgegennahme von Regelpaketen. */
interface ModelStands {
    /**
     * Bereitet die kanonische Form mit dem eingebetteten Prüffall und dessen Ausgangslage vor. Der Typsnapshot
     * kennt die in einem Mandantenmodell verwendeten Objekt- und Relationsarten. Ohne [model] ist es ein Regelpaket.
     */
    fun prepare(
        scope: TransactionScope,
        packageId: String,
        version: String,
        model: CompilerModelSeed?,
    ): PreparedModelStand

    /** Legt den bestätigten Stand im Geltungsraum ab, ohne ihn zu aktivieren. */
    fun receive(scope: TransactionScope, stand: PreparedModelStand)
}

/** Frischer Aufbau für die Compiler-Fälle, auch mit einem Katalog der Installation. */
class PolicyModelCompilerSubject(
    val compiler: PolicyModelCompiler,
    val stands: ModelStands,
    val unitOfWork: UnitOfWork,
    val accesses: ModuleContractAccess,
)

/** Isolationsfall des PolicyModelCompiler aus SPEC-304 Nr. 1. */
object PolicyModelCompilerContract {
    const val PORT_ID = "policy-model-compiler"
    private val a = tenantScope(ContractTenants.A)
    private val b = tenantScope(ContractTenants.B)
    private val installation = TransactionScope.Installation
    private const val READ = "object.read"
    private val principal = Actor("contract-issuer", "contract-principal")

    fun run(adapterId: String, factory: () -> PolicyModelCompilerSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("ISO-01", ::isolation)))

    private fun model(relation: String, effect: RuleEffect): CompilerModelSeed {
        val rules = buildList {
            if (effect == RuleEffect.PROHIBITION) add(RuleSeed("contract-base", RuleEffect.ALLOWANCE, READ))
            val path = listOf(StepSeed(relation, PathDirection.FORWARD))
            add(RuleSeed("contract-rule", effect, READ, path = path))
        }
        return CompilerModelSeed(
            rules = rules,
            test = TestCaseSeed("contract-case", READ, TestExpectation.ALLOW),
            principal = principal,
            relation = RelationRef(relation, contractId(1), contractId(2)),
        )
    }

    private fun installationModel(caseId: String, action: String) = CompilerModelSeed(
        rules = listOf(RuleSeed("contract-rule", RuleEffect.ALLOWANCE, action, typeId = null)),
        test = TestCaseSeed(caseId, action, TestExpectation.ALLOW, typeId = null),
        principal = principal,
        relation = null,
    )

    private fun report(caseId: String, outcome: TestOutcome, vararg relations: String) = ModelCheckReport(
        emptyList(),
        listOf(ModelTestResult(caseId, TestExpectation.ALLOW, outcome, outcome == TestOutcome.ALLOW)),
        RightsRelevant(emptyList(), relations.toList(), emptyList()),
    )

    private fun ModelStands.receive(scope: TransactionScope, id: String, model: CompilerModelSeed?) =
        prepare(scope, id, "1", model).also { receive(scope, it) }

    private fun PolicyModelCompilerSubject.expectReport(
        what: String,
        scope: TransactionScope,
        ref: PackageRef,
        expected: ModelCheckReport?,
    ) {
        val actual = unitOfWork.execute(scope) { tx -> compiler.check(tx, scope, ref) }
        oracle(actual == expected) { "check $what liefert $actual, erwartet $expected" }
    }

    private fun isolation(subject: PolicyModelCompilerSubject) = with(subject) {
        val standA = stands.receive(a, "contract-shared", model("relation-a", RuleEffect.ALLOWANCE))
        val standB = stands.receive(b, "contract-shared", model("relation-b", RuleEffect.PROHIBITION))
        val onlyB = stands.receive(b, "contract-only-b", model("relation-b", RuleEffect.ALLOWANCE))
        val noModel = stands.receive(a, "contract-rules-only", null)
        val installed = stands.receive(
            installation, "contract-installation", installationModel("contract-established", "tenant.manage"),
        )
        oracle(standA.ref.digest != standB.ref.digest) { "die Stände von A und B haben denselben Digest" }
        expectReport("unter A", a, standA.ref, report("contract-case", TestOutcome.ALLOW, "relation-a"))
        expectReport("unter B", b, standB.ref, report("contract-case", TestOutcome.DENY, "relation-b"))
        expectReport(
            "mit einem weiteren Stand unter B", b, onlyB.ref, report("contract-case", TestOutcome.ALLOW, "relation-b"),
        )
        expectReport(
            "in der Installation", installation, installed.ref, report("contract-established", TestOutcome.ALLOW),
        )
        missingReferences(standA.ref, standB.ref, onlyB.ref, noModel.ref, installed.ref)
        val candidate = stands.prepare(
            installation, "contract-candidate", "1",
            installationModel("contract-proposed", "policy.model.simulate"),
        )
        checkCandidate(candidate)
        invalidBindings(standA, standB, candidate)
    }

    private fun PolicyModelCompilerSubject.missingReferences(
        refA: PackageRef,
        refB: PackageRef,
        onlyB: PackageRef,
        noModel: PackageRef,
        installed: PackageRef,
    ) {
        expectReport("unter A mit Stand allein in B", a, onlyB, null)
        expectReport("unter A mit fremdem Digest", a, refB, null)
        expectReport("unter A mit unbekanntem Digest", a, refA.copy(digest = "f".repeat(64)), null)
        expectReport("unter A mit unbekannter Version", a, refA.copy(version = "2"), null)
        expectReport("unter A mit unbekanntem Paket", a, refA.copy(packageId = "contract-absent"), null)
        expectReport("unter A mit Paket ohne Modell", a, noModel, null)
        expectReport("unter A mit Installationsstand", a, installed, null)
        expectReport("unter B mit Digest von A", b, refA, null)
        listOf(refA, refB, onlyB).forEach {
            expectReport("in der Installation mit Mandantenstand", installation, it, null)
        }
    }

    private fun PolicyModelCompilerSubject.checkCandidate(candidate: PreparedModelStand) {
        val expected = report("contract-proposed", TestOutcome.ALLOW)
        expectReport("vor der Entgegennahme", installation, candidate.ref, null)
        val actual = unitOfWork.execute(installation) { tx ->
            compiler.checkCandidate(tx, installation, candidate.ref, candidate.canonicalContent)
        }
        oracle(actual == expected) { "checkCandidate liefert $actual, erwartet $expected" }
        expectReport("nach Kandidatenprüfung, vor der Entgegennahme", installation, candidate.ref, null)
        stands.receive(installation, candidate)
        expectReport("nach Entgegennahme", installation, candidate.ref, expected)
    }

    private fun PolicyModelCompilerSubject.invalidBindings(
        standA: PreparedModelStand,
        standB: PreparedModelStand,
        installed: PreparedModelStand,
    ) {
        checkMismatch(a, b, standB)
        checkMismatch(a, installation, installed)
        checkMismatch(installation, a, standA)
    }

    private fun PolicyModelCompilerSubject.checkMismatch(
        transactionScope: TransactionScope,
        scope: TransactionScope,
        stand: PreparedModelStand,
    ) = unitOfWork.execute(transactionScope) { tx ->
        val identifiers = arrayOf(ContractTenants.A, ContractTenants.B, stand.ref.packageId, stand.ref.digest)
        accesses.expectScopeRejection("check mit abweichendem Geltungsraum $scope", *identifiers) {
            compiler.check(tx, scope, stand.ref)
        }
        accesses.expectScopeRejection("checkCandidate mit abweichendem Geltungsraum $scope", *identifiers) {
            compiler.checkCandidate(tx, scope, stand.ref, stand.canonicalContent)
        }
    }
}
