package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.TYPE
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.objectOf
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.request
import java.util.UUID

/**
 * Die Isolationsfälle `ISO-01` und `ISO-03` von `PolicyPort` (SPEC-304 Nr. 1, SPEC-388 Nr. 1) und die Fälle `POL-CT-24`
 * und `POL-CT-25` zu Identität und Ziel, die allein ein anderer Mandant führt (SPEC-382 Nr. 1 c), h) und Nr. 8).
 */
internal object PolicyIsolationCases {
    private val onlyInB = contractId(41)
    private val levelOnlyInB = contractId(42)
    private val levelOnlyInA = contractId(43)
    private val nowhere = contractId(44)
    private val modelInA = ModelStand("isolation-a", "1.0.0", 1)
    private val modelInB = ModelStand("isolation-b", "2.0.0", 2)
    private val asked = listOf(onlyInB, levelOnlyInB, levelOnlyInA, nowhere)
    private val identityOnlyInB = contractId(71)
    private val identityNowhere = contractId(72)
    private val targetOnlyInB = contractId(73)
    private val targetNowhere = contractId(74)

    val cases = listOf(
        ContractCase("POL-CT-24", ::identityOutsideTheTenantIsDenied),
        ContractCase("POL-CT-25", ::targetOutsideTheTenantIsDenied),
        ContractCase("ISO-01", ::modelProvenanceRemark, ::decisionsReadOnlyTheViewOfTheTenant),
        ContractCase("ISO-03", ::revocationAndDeletionStayInTheTenant),
    )

    private fun modelProvenanceRemark(subject: PolicySubject): String? =
        if (subject.determinations is PolicyModelPlacement) null
        else "Herkunft des ausgewerteten Modellstands ohne Modellsteuerung offen (SPEC-382 Nr. 1 k))"

    /** Objekt des Typs der Fälle; ohne [level] trägt es allein `name`. */
    private fun instance(tenantId: TenantId, id: UUID, level: TypedValue?): ObjectInstance {
        val properties = if (level == null) mapOf("name" to TypedValue.Text("x")) else mapOf("level" to level)
        return ObjectInstance(tenantId, id, TYPE, OBJECT_SCHEMA, 1, properties)
    }

    private fun PolicySubject.insertObjects(tenantId: TenantId, vararg objects: ObjectInstance) =
        unitOfWork.inTenant(tenantId) { tx -> objects.forEach { seed.insert(tx, tenantId, it) } }

    private fun PolicySubject.readsOf(tenantId: TenantId) =
        asked.map { decide(request(tenantId, "object.read", objectOf(it))) }

    private fun PolicySubject.batchOf(tenantId: TenantId) =
        decideBatch(tenantId, asked.map { request(tenantId, "object.read", objectOf(it)) })

    private fun expectOutcomes(what: String, actual: List<PolicyDecision>, expected: List<Outcome>) =
        oracle(outcomes(actual) == expected) { "$what: ${outcomes(actual)}, erwartet $expected" }

    private fun expectScopedDenialModel(what: String, decisions: List<PolicyDecision>, model: ModelStand?) {
        if (model != null) {
            oracle(decisions.all { it.outcome != Outcome.DENY || it.model == model }) {
                "$what: DENY nennt nicht den ausgewerteten Modellstand des Geltungsraums"
            }
        }
    }

    private fun expectSameDenials(
        what: String,
        decisions: List<PolicyDecision>,
        expected: List<Outcome>,
        model: ModelStand?,
    ) {
        expectOutcomes(what, decisions, expected)
        oracle(decisions[asked.indexOf(onlyInB)] == decisions[asked.indexOf(nowhere)]) {
            "$what unterscheidet DENY für fremde und unbekannte Kennung"
        }
        expectScopedDenialModel(what, decisions, model)
    }

    private fun expectSameDenial(what: String, foreign: PolicyDecision, unknown: PolicyDecision) {
        expectOutcome("$what allein im anderen Mandanten", foreign, Outcome.DENY)
        expectOutcome("$what in keinem Mandanten", unknown, Outcome.DENY)
        oracle(foreign == unknown) { "$what: DENY unterscheidet fremde und unbekannte Kennung: $foreign, $unknown" }
    }

    /**
     * `POL-CT-24`: Erlaubnis `object.read` für den Principal ohne `identityId` in A und B. Eine Anfrage in A mit
     * `active` wahr und einer Identität, die allein B führt, und eine mit einer Identität, die kein Mandant führt,
     * ergeben `DENY` mit derselben Entscheidung. Dieselbe Anfrage mit der Identität aus B erlaubt in B, die mit der
     * Identität der Fälle in A.
     */
    private fun identityOutsideTheTenantIsDenied(subject: PolicySubject) = with(subject) {
        val permit = allow("object.read").copy(principal = PolicyFixtures.principal)
        for (tenant in listOf(A, B)) determinations.determine(tenant, permit)
        unitOfWork.inTenant(B) { tx -> seed.insert(tx, B, PolicyFixtures.identityIn(B, identityOnlyInB)) }
        val read = { tenant: TenantId, identity: UUID ->
            val caller = CallerIdentity(identity.toString(), IdentityKind.PERSON, true)
            request(tenant, "object.read", objectOf(), Subject(PolicyFixtures.principal, emptySet(), caller))
        }
        expectOutcome("Identität der Fälle in A", decide(read(A, PolicyFixtures.identity)), Outcome.ALLOW)
        expectOutcome("Identität allein in B, Anfrage in B", decide(read(B, identityOnlyInB)), Outcome.ALLOW)
        expectSameDenial("Identität", decide(read(A, identityOnlyInB)), decide(read(A, identityNowhere)))
    }

    /**
     * `POL-CT-25`: Erlaubnis `relation.create` für den Principal mit Ziel „jedes“ in A und B. Eine Anfrage in A mit
     * einem Ziel, das allein B führt, und eine mit einem, das kein Mandant führt, ergeben `DENY` mit derselben
     * Entscheidung; mit dem Ziel aus B erlaubt dieselbe Anfrage in B.
     */
    private fun targetOutsideTheTenantIsDenied(subject: PolicySubject) = with(subject) {
        val permit = allow("relation.create").copy(principal = PolicyFixtures.principal)
        for (tenant in listOf(A, B)) determinations.determine(tenant, permit)
        insertObjects(B, instance(B, targetOnlyInB, null))
        val link = { tenant: TenantId, target: UUID ->
            request(tenant, "relation.create", objectOf().copy(relationTypeId = "member", targetId = target))
        }
        expectOutcome("Ziel allein in B, Anfrage in B", decide(link(B, targetOnlyInB)), Outcome.ALLOW)
        expectSameDenial("Ziel", decide(link(A, targetOnlyInB)), decide(link(A, targetNowhere)))
    }

    /**
     * `ISO-01`: Dieselbe Erlaubnis, die einen Wert von `level` braucht, in A und B. Objekte: eines nur in B, eines in A
     * ohne und in B mit `level`, eines in A mit und in B mit unbestimmtem `level`, dazu eine Kennung, die nirgends
     * besteht. Unter A gilt allein der Bestand von A (das Objekt nur in B wie die Kennung, die nirgends besteht), unter
     * B allein der von B, einzeln, im Stapel und nach Fragen unter dem anderen Mandanten. Bei zwei gesetzten
     * Modellständen nennt `DENY` den Stand des jeweils ausgewerteten Modells.
     */
    private fun decisionsReadOnlyTheViewOfTheTenant(subject: PolicySubject) = with(subject) {
        val models = determinations as? PolicyModelPlacement
        models?.placeModel(A, modelInA)
        models?.placeModel(B, modelInB)
        for (tenant in listOf(A, B)) determinations.determine(tenant, allow("object.read").copy(attributeId = "level"))
        insertObjects(A, instance(A, levelOnlyInB, null), instance(A, levelOnlyInA, TypedValue.Integer(5)))
        insertObjects(
            B,
            instance(B, onlyInB, TypedValue.Integer(3)),
            instance(B, levelOnlyInB, TypedValue.Integer(3)),
            instance(B, levelOnlyInA, UndeterminedValue),
        )
        val expectedInA = listOf(Outcome.DENY, Outcome.DENY, Outcome.ALLOW, Outcome.DENY)
        val expectedInB = listOf(Outcome.ALLOW, Outcome.ALLOW, Outcome.DENY, Outcome.DENY)
        val expectedModelInA = modelInA.takeIf { models != null }
        val expectedModelInB = modelInB.takeIf { models != null }
        expectSameDenials("Einzelentscheidungen unter A", readsOf(A), expectedInA, expectedModelInA)
        val singleInB = readsOf(B)
        expectOutcomes("Einzelentscheidungen unter B", singleInB, expectedInB)
        expectScopedDenialModel("Einzelentscheidungen unter B", singleInB, expectedModelInB)
        expectSameDenials("Einzelentscheidungen unter A nach B", readsOf(A), expectedInA, expectedModelInA)
        expectSameDenials("Stapel unter A", batchOf(A), expectedInA, expectedModelInA)
        val batchInB = batchOf(B)
        expectOutcomes("Stapel unter B", batchInB, expectedInB)
        expectScopedDenialModel("Stapel unter B", batchInB, expectedModelInB)
    }

    /**
     * `ISO-03`: Dieselbe Erlaubnis in A und B. Der Entzug unter A trifft allein A, in jeder Instanz; `deleteTenant`
     * von A, das keine Festlegung mehr trägt, ändert B nicht.
     */
    private fun revocationAndDeletionStayInTheTenant(subject: PolicySubject) = with(subject) {
        val permit = allow("object.read")
        determinations.determine(A, permit)
        determinations.determine(B, permit)
        val inA = request(A, "object.read", objectOf())
        val inB = request(B, "object.read", objectOf())
        expectOutcome("A vor dem Entzug", decide(inA), Outcome.ALLOW)
        expectOutcome("B vor dem Entzug", decide(inB), Outcome.ALLOW)
        determinations.revoke(A, permit)
        expectOutcome("A nach dem Entzug", decide(inA, secondInstance), Outcome.DENY)
        expectOutcome("B nach dem Entzug unter A", decide(inB), Outcome.ALLOW)
        expectOutcome("B nach dem Entzug unter A, zweite Instanz", decide(inB, secondInstance), Outcome.ALLOW)
        policy.deleteTenant(A)
        expectOutcome("A nach deleteTenant", decide(inA), Outcome.DENY)
        expectOutcome("B nach deleteTenant von A ohne Festlegungen", decide(inB), Outcome.ALLOW)
    }
}
