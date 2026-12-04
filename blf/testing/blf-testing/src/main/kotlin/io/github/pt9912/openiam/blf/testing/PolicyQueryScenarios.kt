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
 * Szenarien des Driving Ports `PolicyQueryPort` (`portId` [PORT_ID]) für alle sechs Operationen (SPEC-387 Nr. 1 bis
 * Nr. 11): `PQP-SC-01` bis `-13` führen `checkModel` und `simulate`, `-14` bis `-18`, `-38`, `-44`, `-45`, `-50` und
 * `-51` `check` (mit `explain`), `-19` bis `-22` und `-41` bis `-43` `explain`, `-23` bis `-29`, `-39`, `-46` und `-48`
 * `objects`, `-30` bis `-36`, `-40`, `-47` und `-49` `identities` und `-37` die Antworten ohne aktives Modell; `ISO-10`
 * hält den aktiven Stand je Geltungsraum (SPEC-304 Nr. 1). Ein Szenario liest die Felder, die sein Orakel nennt:
 * `draft.model` und `active` lesen `PQP-SC-07` bis `-09`, `draft.outcome` und `draft.code` zusätzlich `PQP-SC-10` und
 * `-11`; eine Abweichung in einem Feld, das kein Orakel liest, färbt keines rot.
 *
 * Grenze: Der Aufbau hat keine Datenhaltung mit Werten, daher ist die Lesbarkeit von Werten und Objekten nach SPEC-387
 * Nr. 5 und Nr. 8 nicht beobachtbar; ein Kandidat ist lesbar, wenn `object.read` ihn erlaubt. Ohne Fall bleiben die
 * vorbehaltene Aktion und die Bedingung entscheidender Handlungen (Nr. 3), die Gültigkeit der Rollen zum Zeitpunkt des
 * Abrufs (Nr. 2), der gemeinsame Lesestand (Nr. 6), die Authentisierung des Cursors (Nr. 7 c)) und die Doppel in
 * `unconsidered` (der Aufbau kann keine herstellen). Eine leere `packageId` und eine mit 65 Zeichen sind von einem
 * unbekannten Stand am Port nicht zu unterscheiden, weil kein Stand mit ihnen besteht.
 */
object PolicyQueryScenarios {
    const val PORT_ID = "policy-query"
    private const val SEEN_READS = "ohne die Lesbarkeit der Werte (SPEC-387 Nr. 8: ohne Datenhaltung nicht sichtbar)"
    private const val SEEN_CHECK = "ohne vorbehaltene Aktion und entscheidende Handlungen (SPEC-387 Nr. 3), " +
        "Gültigkeit der Rollen (Nr. 2), gemeinsamen Lesestand (Nr. 6) und Lesbarkeit der Werte (Nr. 5, Nr. 8)"
    private const val SEEN_LIMITS = SEEN_CHECK + "; limits.effort nur als Untergrenze (die Zahl der geprüften " +
        "Beziehungen)"
    private const val SEEN_PATH = SEEN_CHECK + "; ein Knoten des Wegs gilt als lesbar (undisclosed ohne Fall), " +
        "path nennt einen kürzesten Weg nur dort, wo allein einer besteht"
    private const val SEEN_DEPTH = SEEN_PATH + "; die Seitenwahl nur bei ungleicher Zahl der Beziehungen " +
        "(Gleichstand ohne Fall), limits.effort nicht gelesen"
    private const val SEEN_MATCHED = SEEN_PATH + "; roleId und assignmentId nur als Abwesenheit bei einer Regel ohne " +
        "permission (der Aufbau hat keine Rollen und Zuweisungen)"
    private const val SEEN_ORDER = SEEN_CHECK + "; Mandantenkontext und Mandantenzustand (SPEC-387 Nr. 11 f) (1)) " +
        "ohne Fall"
    private const val SEEN_FAILED = SEEN_CHECK + "; unconsidered leer, wenn der Stand die Regeln nicht liefert " +
        "(Datenhaltung nicht lesbar, nicht registrierte Kennung, SPEC-385 Nr. 6): ohne Aufbau"
    private const val SEEN_CALLER = "ohne die Protokollierung der Abweisung (SPEC-128)"
    private const val SEEN_LIST = "ohne Authentisierung des Cursors (SPEC-387 Nr. 7 c)), Lesestand und Lesbarkeit " +
        "je Wert (Nr. 5, Nr. 8); lesbar ist, was object.read erlaubt"
    private const val SEEN_LIST_ORDER = SEEN_LIST + "; Mandantenkontext und Mandantenzustand (Nr. 11 f) (1)) ohne Fall"

    /** Führt die Szenarien gegen den Adapter [adapterId] aus; [factory] liefert je Szenario einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PolicyQuerySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, scenarios)

    /** Die Kennungen der Szenarien in der Reihenfolge des Katalogs. */
    val fixtureIds: List<String> get() = scenarios.map { it.fixtureId }

    private fun case(number: Int, remark: String, body: (PolicyQuerySubject) -> Unit) =
        ContractCase("PQP-SC-%02d".format(number), remark, body)

    private fun lists(first: Int, remark: String, body: (PolicyQueryKind) -> Unit, second: Int = first + 7) = listOf(
        case(first, remark) { body(ObjectsKind(PolicyQuerySetup(it))) },
        case(second, remark) { body(IdentitiesKind(PolicyQuerySetup(it))) },
    )

    private val scenarios = (listOf(
        ContractCase("PQP-SC-01", SEEN_READS, PolicyQueryModelCases::rightsRelevantAreAscendingAndDistinct),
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
        case(14, SEEN_CHECK, PolicyQueryCheckCases::decidesForTheCaller),
        case(15, SEEN_CHECK, PolicyQueryCheckCases::decidesForAnAbsentIdentity),
        case(16, SEEN_CHECK, PolicyQueryCheckCases::asksPolicyQueryPerEntry),
        case(17, SEEN_CHECK, PolicyQueryCheckCases::limitsTheBatch),
        case(18, SEEN_CHECK, PolicyQueryCheckCases::deniesAnIdentityThatIsNotActive),
        case(19, SEEN_CHECK, PolicyQueryExplainCases::namesEveryRuleThatApplies),
        case(20, SEEN_CHECK, PolicyQueryExplainCases::explainsAnAbsentIdentity),
        case(21, SEEN_LIMITS, PolicyQueryExplainCases::countsDepthAndEffort),
        case(22, SEEN_PATH, PolicyQueryExplainCases::namesThePathOfARule),
    ) + lists(23, SEEN_LIST, PolicyQueryListCases::listsReadableCandidatesInOrder) +
        lists(24, SEEN_LIST, PolicyQueryListCases::listsPossibleCandidatesOfAnAbsentIdentity) +
        lists(25, SEEN_LIST, PolicyQueryListCases::skipsIdentitiesThatAreNotActive) +
        lists(26, SEEN_LIST, PolicyQueryListCases::pagesThroughTheCandidates) +
        lists(27, SEEN_LIST, PolicyQueryListCases::scansAtMostTheScanSize) +
        lists(28, SEEN_LIST, PolicyQueryListCases::failsAsAWholeWithoutAPartialResult) +
        lists(29, SEEN_LIST, PolicyQueryListCases::checksTheFormAndPolicyQuery) +
        case(37, SEEN_LIST, PolicyQueryListCases::answersWithoutAnActiveModel) +
        listOf(
            case(38, SEEN_CHECK, PolicyQueryActorCases::completeFollowsTheActor),
            case(41, SEEN_MATCHED, PolicyQueryExplainDetailCases::namesTheMatchedRules),
            case(42, SEEN_PATH, PolicyQueryExplainDetailCases::namesTheDirectionOfEveryStep),
            case(43, SEEN_DEPTH, PolicyQueryExplainDetailCases::countsTheDepthOfABranchedPath),
            case(44, SEEN_CHECK, PolicyQueryFormCases::rejectsARequestWithoutItsFields),
            case(45, SEEN_ORDER, PolicyQueryFormCases::checksPolicyQueryBeforeTheForm),
            case(50, SEEN_FAILED, PolicyQueryActorCases::explainsFailedAndNotActive),
            case(51, SEEN_CALLER, PolicyQueryActorCases::refusesACallerThatIsNotActive),
        ) + lists(39, SEEN_LIST, PolicyQueryListOrderCases::completeFollowsTheActor, second = 40) +
        lists(46, SEEN_LIST_ORDER, PolicyQueryListOrderCases::checksPolicyQueryBeforeTheForm, second = 47) +
        lists(48, SEEN_LIST, PolicyQueryListOrderCases::refusesAListWithoutAnActiveModel, second = 49) +
        PolicyQueryIsolationCases.cases).sortedBy { it.fixtureId }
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

    /** Erlaubnis `policy.query` an den Identitätsobjekten [identities] (SPEC-387 Nr. 4). */
    fun queryGrant(vararg identities: Long) =
        allowance("r-query", PolicyQueryFixtures.QUERY, PolicyQueryFixtures.IDENTITY_TYPE)
            .copy(objects = idsOf(*identities))

    fun model(vararg rules: RuleSeed, packageId: String = "draft"): PackageRef =
        model(ModelSeed(rules.toList()), packageId)

    /** Aktiviert ein Modell mit [rules]; mit [granted] nennt es die Erlaubnis für `policy.model.simulate`. */
    fun activate(vararg rules: RuleSeed, granted: Boolean = true, packageId: String = "active"): PackageRef {
        val all = if (granted) listOf(simulationGrant) + rules else rules.toList()
        return model(ModelSeed(all), packageId).also { fixture.activate(tenantId, it) }
    }
}

/** Kennung der Identität bzw. des Knotens `n`; die Textform ordnet wie `n`. */
internal fun identityOf(number: Long): String = contractId(number).toString()

internal fun idsOf(vararg numbers: Long) = numbers.map { contractId(it) }.toSet()

internal fun allowance(ruleId: String, action: String, typeId: String? = TYPE) =
    RuleSeed(ruleId, RuleEffect.ALLOWANCE, action, typeId)

internal fun prohibition(ruleId: String, action: String, typeId: String? = TYPE) =
    RuleSeed(ruleId, RuleEffect.PROHIBITION, action, typeId)

internal fun expectInvalid(what: String, call: () -> Any?) = expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, what, call)

internal fun expectDenied(what: String, call: () -> Any?) = expectCode(ErrorCode.ACCESS_DENIED, what, call)
