package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.QueryObject
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SimulationActor
import io.github.pt9912.openiam.blf.api.SimulationRequest
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.ContractTenants.C
import io.github.pt9912.openiam.blf.testing.PolicyQueryCheckCases.ask
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.IDENTITY_TYPE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.QUERY
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/** Der Isolationsfall `ISO-10` von `PolicyQueryPort` (SPEC-304 Nr. 1, SPEC-387 Nr. 11 j)). */
internal object PolicyQueryIsolationCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private val objectId = contractId(10)
    private val callerId = identityOf(11)
    private val onlyInB = contractId(12)
    private val identityOnlyInB = identityOf(13)

    private const val SEEN = "ohne die Lesbarkeit je Wert (SPEC-387 Nr. 5, Nr. 8: ohne Datenhaltung nicht sichtbar), " +
        "ohne die Seitenwahl bei Gleichstand und ohne den Rückfall auf den Stand der Installation bei check unter C"

    val cases = listOf(ContractCase("ISO-10", SEEN, ::activeStandIsPerScope))

    private fun PolicyQuerySubject.populate(tenant: TenantId) {
        fixture.addObject(tenant, TYPE, objectId)
        fixture.addIdentity(tenant, callerId)
    }

    private fun readAndQuery() = listOf(
        allowance("a-read", READ), allowance("a-read-identity", READ, IDENTITY_TYPE), allowance("a-query", QUERY),
    )

    private fun PolicyQuerySubject.checkUpdate(tenant: TenantId) =
        port.check(fixture.principalFor(tenant, callerId), listOf(ask(QuerySubject.Self, UPDATE, TYPE))).single()

    /**
     * `ISO-10`: Mandanten A, B und C und die Installation; die Identität des Aufrufers und das Objekt mit gleichen
     * Kennungen in A, B und C. In A ist der Stand `p`/1 aktiv und erlaubt `object.update` und
     * `policy.model.simulate`, in B der Stand `p`/1 mit anderem `digest`, der `object.update` verbietet und
     * `policy.model.simulate` nicht erlaubt. C hat keinen aktiven Stand und den nicht aktiven `c`/1, die Installation
     * den nicht aktiven Stand `q`/1; ein Objekt und eine Identität bestehen allein in B.
     *
     * Jede der sechs Operationen (`check`, `explain`, `objects`, `identities`, `checkModel`, `simulate`) antwortet
     * unter A mit dem Stand und dem Bestand von A und unter B mit dem von B; `checkModel` und `simulate` sind dort
     * `ACCESS_DENIED`, obwohl der Stand von A die Erlaubnis trägt. Unter C ohne Stand ist `check` und `explain` `DENY`
     * ohne `model`, `objects` über `SELF` leer ohne `model`, `identities` und `simulate` sind `ACCESS_DENIED`, und
     * `checkModel` verlangt keine Erlaubnis. `checkModel` und `simulate` weisen unter A die Stände von B, der
     * Installation und einen `digest`, den kein Stand trägt, mit `SCHEMA_VALIDATION_FAILED` ab; im Verwaltungskontext
     * gilt `checkModel` für `q`/1 und nicht für den Stand von A.
     */
    private fun activeStandIsPerScope(subject: PolicyQuerySubject) = with(subject) {
        listOf(A, B, C).forEach { populate(it) }
        fixture.addObject(B, TYPE, onlyInB)
        fixture.addIdentity(B, identityOnlyInB)
        val standA = PolicyQuerySetup(this, A).activate(
            *readAndQuery().toTypedArray(), allowance("a-update", UPDATE), packageId = "p",
        )
        val standB = PolicyQuerySetup(this, B).activate(
            *readAndQuery().toTypedArray(), prohibition("p-update", UPDATE), granted = false, packageId = "p",
        )
        val standC = fixture.submit(C, ModelSeed(listOf(allowance("a-read", READ))), "c", "1")
        val standQ = fixture.submit(null, ModelSeed(listOf(allowance("a-read", READ))), "q", "1")
        val unknown = standA.copy(digest = "f".repeat(DIGEST_LENGTH))
        oracle(listOf(standA.digest, standB.digest, unknown.digest).toSet().size == 3) {
            "Aufbau: die Stände von A und B tragen denselben digest ${standA.digest}"
        }
        readsStandAndStockOfA(standA)
        refusesForeignStands(standA, listOf(standB, unknown, standQ))
        readsStandAndStockOfB(standB)
        readsNoStandInC(standA, standC)
        val admin = fixture.principal(null)
        oracle(port.checkModel(admin, standQ).testResults.isEmpty()) { "checkModel der Installation mit q/1" }
        expectInvalid("checkModel der Installation mit dem Stand von A") { port.checkModel(admin, standA) }
    }

    private fun PolicyQuerySubject.asked() = SimulationRequest(
        SimulationActor.Subject(QuerySubject.Self), UPDATE, Resource(ResourceKind.OBJECT, TYPE, objectId),
    )

    private fun PolicyQuerySubject.readsStandAndStockOfB(standB: PackageRef) {
        val me = fixture.principalFor(B, callerId)
        val inB = checkUpdate(B)
        oracle(inB.outcome == QueryOutcome.DENY && inB.model == standB) {
            "check unter B: $inB, erwartet DENY mit $standB"
        }
        val explained = port.explain(me, ask(QuerySubject.Self, UPDATE, TYPE)).decision
        oracle(explained.outcome == QueryOutcome.DENY && explained.model == standB) {
            "explain unter B: $explained, erwartet DENY mit $standB"
        }
        val objects = port.objects(me, QuerySubject.Self, READ, TYPE, null, null, null, null, null)
        val objectsOfB = listOf(objectId, onlyInB).sortedBy { it.toString() }
        oracle(objects.items == objectsOfB && objects.model == standB) {
            "objects unter B nennt ${objects.items} mit ${objects.model}, erwartet $objectsOfB mit $standB"
        }
        val identities = port.identities(me, READ, QueryObject(TYPE, objectId), null, null, null, null, null)
        val identitiesOfB = listOf(callerId, identityOnlyInB).sorted()
        oracle(identities.items == identitiesOfB && identities.model == standB) {
            "identities unter B nennt ${identities.items} mit ${identities.model}, erwartet $identitiesOfB mit $standB"
        }
        expectDenied("checkModel unter B (der Stand von B erlaubt es nicht)") { port.checkModel(me, standB) }
        expectDenied("simulate unter B (der Stand von B erlaubt es nicht)") {
            port.simulate(me, standB, listOf(asked()))
        }
    }

    private fun PolicyQuerySubject.readsNoStandInC(standA: PackageRef, standC: PackageRef) {
        val me = fixture.principalFor(C, callerId)
        val inC = checkUpdate(C)
        oracle(inC.outcome == QueryOutcome.DENY && inC.model == null) {
            "check unter C: $inC, erwartet DENY ohne model"
        }
        val explained = port.explain(me, ask(QuerySubject.Self, UPDATE, TYPE)).decision
        oracle(explained.outcome == QueryOutcome.DENY && explained.model == null) {
            "explain unter C: $explained, erwartet DENY ohne model"
        }
        val objects = port.objects(me, QuerySubject.Self, READ, TYPE, null, null, null, null, null)
        oracle(objects.items.isEmpty() && objects.model == null) {
            "objects unter C nennt ${objects.items} mit ${objects.model}, erwartet keine ohne model"
        }
        expectDenied("identities unter C") {
            port.identities(me, READ, QueryObject(TYPE, objectId), null, null, null, null, null)
        }
        oracle(port.checkModel(me, standC).testResults.isEmpty()) { "checkModel unter C mit dem Stand von C" }
        expectInvalid("checkModel unter C mit dem Stand von A") { port.checkModel(me, standA) }
        expectDenied("simulate unter C (ohne aktiven Stand)") { port.simulate(me, standC, listOf(asked())) }
    }

    private fun PolicyQuerySubject.readsStandAndStockOfA(standA: PackageRef) {
        val me = fixture.principalFor(A, callerId)
        val allowed = checkUpdate(A)
        oracle(allowed.outcome == QueryOutcome.ALLOW && allowed.model == standA) {
            "check unter A: $allowed, erwartet ALLOW mit $standA"
        }
        val matched = port.explain(me, ask(QuerySubject.Self, UPDATE, TYPE)).matched.map { it.ruleId }
        oracle(matched == listOf("a-update")) { "explain unter A nennt matched $matched, erwartet a-update" }
        val objects = port.objects(me, QuerySubject.Self, UPDATE, TYPE, null, null, null, null, null).items
        oracle(objects == listOf(objectId)) { "objects unter A nennt $objects, erwartet allein $objectId" }
        val identities = port.identities(me, UPDATE, QueryObject(TYPE, objectId), null, null, null, null, null).items
        oracle(identities == listOf(callerId)) { "identities unter A nennt $identities, erwartet allein $callerId" }
        oracle(port.checkModel(me, standA).testResults.isEmpty()) { "checkModel unter A mit dem Stand von A" }
        val simulated = port.simulate(me, standA, listOf(asked())).single()
        oracle(simulated.active?.model == standA) { "simulate unter A nennt active.model ${simulated.active?.model}" }
    }

    private fun PolicyQuerySubject.refusesForeignStands(own: PackageRef, foreign: List<PackageRef>) {
        val me = fixture.principalFor(A, callerId)
        for (ref in foreign) {
            expectInvalid("checkModel unter A mit $ref neben $own") { port.checkModel(me, ref) }
            expectInvalid("simulate unter A mit $ref neben $own") { port.simulate(me, ref, listOf(asked())) }
        }
    }

    private const val DIGEST_LENGTH = 64
}
