package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.IDENTITY_ID
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.TYPE
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.first
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.objectOf
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.person
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.principal
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.request
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.second

/** `POL-CT-01` bis `POL-CT-09`: Deny-by-default, Ausfall, Entzug, Mandant, Identität, Bedeutung von `explicit`. */
internal object PolicyEntryCases {
    val cases = listOf(
        ContractCase("POL-CT-01", ::deniesWithoutDetermination),
        ContractCase("POL-CT-02", ::failsWhenUnavailable),
        ContractCase("POL-CT-03", ::revocationActsAtOnceInEveryInstance),
        ContractCase("POL-CT-04", ::separatesTenants),
        ContractCase("POL-CT-05", ::deniesAnInactiveIdentity),
        ContractCase("POL-CT-07", ::explicitNeedsADeterminationThatNamesIt),
        ContractCase("POL-CT-08", ::anUndeterminedValueAllowsNothing),
        ContractCase("POL-CT-09", ::permissionsAllowNothingByThemselves),
    )

    /** Keine Festlegung; unbekannte Aktion und unbekannter Typ: `DENY`, einzeln und im Stapel. */
    private fun deniesWithoutDetermination(subject: PolicySubject) = with(subject) {
        val questions = listOf(
            request(A, "object.read", objectOf()),
            request(A, "contract.unknown-action", objectOf()),
            request(A, "object.read", Resource(ResourceKind.OBJECT, "contract-unknown-type", first)),
            request(A, "object.create", Resource(ResourceKind.NEW, TYPE)),
            request(A, "schema.read", Resource(ResourceKind.TENANT, null)),
        )
        questions.forEach { expectOutcome("${it.action} ohne Festlegung", decide(it), Outcome.DENY) }
        oracle(outcomes(decideBatch(A, questions)) == questions.map { Outcome.DENY }) {
            "ein Stapel ohne Festlegung liefert nicht durchgehend DENY"
        }
    }

    /** Nicht auswertbar: `FAILED` mit `POLICY_UNAVAILABLE`, nie `ALLOW`, auch nicht für eine zuvor erlaubte Frage. */
    private fun failsWhenUnavailable(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read"))
        val question = request(A, "object.read", objectOf())
        expectOutcome("vor dem Ausfall", decide(question), Outcome.ALLOW)
        determinations.setAvailable(false)
        oracle(endsUnavailable { decide(question) }) { "decide bei nicht auswertbaren Festlegungen ist nicht FAILED" }
        oracle(endsUnavailable { decideBatch(A, listOf(question)).single() }) {
            "decideBatch bei nicht auswertbaren Festlegungen ist nicht FAILED"
        }
        val installation = InstallationPolicyRequest("tenant.manage", principal, PolicyFixtures.call())
        oracle(endsUnavailable { decideInstallation(installation) }) {
            "decideInstallation bei nicht auswertbaren Festlegungen ist nicht FAILED"
        }
    }

    /** Erlaubnis, dann Entzug, danach Entscheidung auch über eine zweite Instanz: `DENY` ab dem ersten Aufruf. */
    private fun revocationActsAtOnceInEveryInstance(subject: PolicySubject) = with(subject) {
        val permit = allow("object.read")
        determinations.determine(A, permit)
        val question = request(A, "object.read", objectOf())
        expectOutcome("erste Instanz vor dem Entzug", decide(question), Outcome.ALLOW)
        expectOutcome("zweite Instanz vor dem Entzug", decide(question, secondInstance), Outcome.ALLOW)
        determinations.revoke(A, permit)
        expectOutcome("zweite Instanz nach dem Entzug", decide(question, secondInstance), Outcome.DENY)
        expectOutcome("erste Instanz nach dem Entzug", decide(question), Outcome.DENY)
    }

    /** Gleiche Kennungen und Erlaubnisse in A, Anfrage in B: `DENY`. */
    private fun separatesTenants(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read", objectId = first))
        expectOutcome("Anfrage in A", decide(request(A, "object.read", objectOf())), Outcome.ALLOW)
        expectOutcome("Anfrage in B", decide(request(B, "object.read", objectOf())), Outcome.DENY)
        val batchInB = decideBatch(B, listOf(request(B, "object.read", objectOf()))).single()
        expectOutcome("Stapel in B", batchInB, Outcome.DENY)
    }

    /** Erlaubnisse für eine Identität mit `active` falsch: `DENY`, auch mit Rollen und `permissions`. */
    private fun deniesAnInactiveIdentity(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read").copy(identityId = IDENTITY_ID))
        determinations.determine(B, allow("object.read"))
        val roles = listOf(RoleGrant("contract-role", "assignment-1", setOf("object.read")))
        for ((tenant, label) in listOf(A to "Erlaubnis für die Identität", B to "Erlaubnis für jeden")) {
            val active = person()
            val identity = CallerIdentity(IDENTITY_ID, IdentityKind.PERSON, false)
            val inactive = Subject(principal, emptySet(), identity, roles)
            val call = PolicyFixtures.call(setOf("object.read", "admin"))
            expect("$label, active wahr", request(tenant, "object.read", objectOf(), active), Outcome.ALLOW)
            expect("$label, active falsch", request(tenant, "object.read", objectOf(), inactive, call), Outcome.DENY)
        }
    }

    /** `attribute.write` bzw. `relation.create` mit `explicit` bei allein allgemeiner Erlaubnis: `DENY`. */
    private fun explicitNeedsADeterminationThatNamesIt(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("attribute.write"))
        determinations.determine(A, allow("relation.create"))
        val attribute = { explicit: Boolean ->
            request(A, "attribute.write", objectOf().copy(attributeId = "level", explicit = explicit))
        }
        val relation = { explicit: Boolean ->
            val target = objectOf().copy(relationTypeId = "member", targetId = second, explicit = explicit)
            request(A, "relation.create", target)
        }
        expectOutcome("attribute.write ohne explicit", decide(attribute(false)), Outcome.ALLOW)
        expectOutcome("relation.create ohne explicit", decide(relation(false)), Outcome.ALLOW)
        expectOutcome("attribute.write mit explicit, allgemeine Erlaubnis", decide(attribute(true)), Outcome.DENY)
        expectOutcome("relation.create mit explicit, allgemeine Erlaubnis", decide(relation(true)), Outcome.DENY)
        determinations.determine(A, allow("attribute.write").copy(attributeId = "level"))
        determinations.determine(A, allow("relation.create").copy(relationTypeId = "member"))
        expectOutcome("attribute.write explicit, Erlaubnis nennt das Attribut", decide(attribute(true)), Outcome.ALLOW)
        expectOutcome("relation.create explicit, Erlaubnis nennt die Art", decide(relation(true)), Outcome.ALLOW)
    }

    /** Eine Erlaubnis, die einen unbestimmten Wert braucht, erlaubt nichts; mit bestimmtem Wert erlaubt sie. */
    private fun anUndeterminedValueAllowsNothing(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read").copy(attributeId = "level"))
        val undetermined = contractId(31)
        val determined = contractId(32)
        unitOfWork.inTenant(A) { tx ->
            val open = mapOf("level" to UndeterminedValue)
            val level = mapOf("level" to TypedValue.Integer(3))
            seed.insert(tx, A, ObjectInstance(A, undetermined, TYPE, OBJECT_SCHEMA, 1, open))
            seed.insert(tx, A, ObjectInstance(A, determined, TYPE, OBJECT_SCHEMA, 1, level))
        }
        expectOutcome("Wert bestimmt", decide(request(A, "object.read", objectOf(determined))), Outcome.ALLOW)
        expectOutcome("Wert unbestimmt", decide(request(A, "object.read", objectOf(undetermined))), Outcome.DENY)
    }

    /** `permissions`, an die keine Festlegung knüpft: `DENY`. */
    private fun permissionsAllowNothingByThemselves(subject: PolicySubject) = with(subject) {
        val call = PolicyFixtures.call(setOf("object.read", "object.update", "admin"))
        for (action in listOf("object.read", "object.update")) {
            expect("$action nur mit permissions", request(A, action, objectOf(), call = call), Outcome.DENY)
        }
    }
}
