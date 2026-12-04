package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.SIMULATE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/**
 * Szenarien des Driving Ports `PolicyQueryPort` (`portId` [PORT_ID]) für `checkModel` und `simulate`
 * (SPEC-387 Nr. 8, Nr. 9, Nr. 10). Ein Szenario liest die Felder, die sein Orakel nennt: `draft.model` und `active`
 * lesen `PQP-SC-07` bis `PQP-SC-09`, `draft.outcome` und `draft.code` zusätzlich `PQP-SC-10` und `PQP-SC-11`; eine
 * Abweichung in einem Feld, das kein Orakel liest, färbt keines rot.
 *
 * Grenze: `check`, `explain`, `objects` und `identities` führen keine Szenarien; `limits` und `path` der Erklärung,
 * `unconsidered` einer abwesenden Identität, die Berechtigung `policy.query`, `owners`, `reviewer` und die transitive
 * Hülle von `rightsRelevant` bleiben ohne Fall (Träger `slice-177`). Beide Operationen lesen am Port ohne
 * Datenhaltung keine Objekte, daher ist die Lesbarkeit der Werte nach SPEC-387 Nr. 8 nicht beobachtbar. Der aktive
 * Stand je Geltungsraum ist am Double nicht gesichert (Träger `slice-163`); eine leere `packageId` und eine mit 65
 * Zeichen sind von einem unbekannten Stand am Port nicht zu unterscheiden, weil kein Stand mit ihnen besteht.
 */
object PolicyQueryScenarios {
    const val PORT_ID = "policy-query"
    private const val SEEN_READS = "ohne die Lesbarkeit der Werte (SPEC-387 Nr. 8: ohne Datenhaltung nicht sichtbar)"
    private const val SEEN_RIGHTS =
        "$SEEN_READS; ohne owners, reviewer und die transitive Hülle von rightsRelevant (SPEC-387 Nr. 10 i): slice-177)"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicyQuerySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    private val scenarios = listOf(
        ContractCase("PQP-SC-01", SEEN_RIGHTS, PolicyQueryModelCases::rightsRelevantAreAscendingAndDistinct),
        ContractCase("PQP-SC-02", SEEN_READS, PolicyQueryModelCases::reportsContentErrorsWithoutValues),
        ContractCase("PQP-SC-03", SEEN_READS, PolicyQueryModelCases::reportsTestResultsInTheOrderOfTheCases),
        ContractCase("PQP-SC-04", SEEN_READS, PolicyQueryModelCases::checkNeedsThePermissionWhileAModelIsActive),
        ContractCase("PQP-SC-05", SEEN_READS, PolicyQueryModelCases::refusesAReferenceThatNamesNoModel),
        ContractCase("PQP-SC-06", SEEN_READS, PolicyQueryModelCases::acceptsTheLongestReference),
        ContractCase("PQP-SC-07", SEEN_READS, PolicyQuerySimulationCases::answersEveryEntryWithDraftAndActive),
        ContractCase("PQP-SC-08", SEEN_READS, PolicyQuerySimulationCases::leavesTheActiveModelAlone),
        ContractCase("PQP-SC-09", SEEN_READS, PolicyQuerySimulationCases::omitsTheActiveWhereItCannotEvaluate),
        ContractCase("PQP-SC-10", SEEN_READS, PolicyQuerySimulationCases::asksAsAProcess),
        ContractCase("PQP-SC-11", SEEN_READS, PolicyQuerySimulationCases::deniesAnEntryThatCannotBeDecided),
        ContractCase("PQP-SC-12", SEEN_READS, PolicyQuerySimulationCases::needsAnActiveModelAndThePermission),
        ContractCase("PQP-SC-13", SEEN_READS, PolicyQuerySimulationCases::limitsTheBatch),
    )
}

/** Aufbau der Szenarien im Mandanten [tenantId]: Aufrufer, Modelle und aktiver Stand. */
internal class PolicyQuerySetup(val subject: PolicyQuerySubject, val tenantId: TenantId = A) {
    val port = subject.port
    val fixture = subject.fixture
    val caller: SecurityContext = fixture.principal(tenantId)

    /** Regel, die dem Modell die Erlaubnis für `checkModel` und `simulate` gibt (SPEC-384 Nr. 6 b)). */
    val simulationGrant = RuleSeed("r-simulate", RuleEffect.ALLOWANCE, SIMULATE, typeId = null)

    fun model(
        model: ModelSeed,
        packageId: String = "draft",
        version: String = "1",
        tenant: TenantId? = tenantId,
    ): PackageRef = fixture.submit(tenant, model, packageId, version)

    fun model(vararg rules: RuleSeed, packageId: String = "draft"): PackageRef =
        model(ModelSeed(rules.toList()), packageId)

    /** Aktiviert ein Modell mit [rules]; mit [granted] nennt es die Erlaubnis für `policy.model.simulate`. */
    fun activate(vararg rules: RuleSeed, granted: Boolean = true, packageId: String = "active"): PackageRef {
        val all = if (granted) listOf(simulationGrant) + rules else rules.toList()
        return model(ModelSeed(all), packageId).also { fixture.activate(tenantId, it) }
    }
}

internal fun allowance(ruleId: String, action: String, typeId: String? = TYPE) =
    RuleSeed(ruleId, RuleEffect.ALLOWANCE, action, typeId)

internal fun prohibition(ruleId: String, action: String, typeId: String? = TYPE) =
    RuleSeed(ruleId, RuleEffect.PROHIBITION, action, typeId)

internal fun expectInvalid(what: String, call: () -> Any?) = expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, what, call)

internal fun expectDenied(what: String, call: () -> Any?) = expectCode(ErrorCode.ACCESS_DENIED, what, call)
