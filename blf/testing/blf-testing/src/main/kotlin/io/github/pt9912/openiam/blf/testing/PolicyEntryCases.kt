package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.TYPE
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.first
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.identityId
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.objectOf
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.person
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.principal
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.request
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.second

/** `POL-CT-01` bis `POL-CT-09`: Deny-by-default, Ausfall, Entzug, Mandant, Identität, Bedeutung von `explicit`. */
internal object PolicyEntryCases {
    val cases = listOf(
        ContractCase("POL-CT-01", ::deniesWithoutDetermination),
        ContractCase("POL-CT-02", { missingFindFailureControl(it.dataSource) }, ::failsWhenUnavailable),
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

    /** Ausfall von Festlegungen oder Lesesicht: `FAILED` mit `POLICY_UNAVAILABLE` oder gewöhnliche Ausnahme. */
    private fun failsWhenUnavailable(subject: PolicySubject) = with(subject) {
        checkFindFailure(subject)
        determinations.determine(A, allow("object.read"))
        val question = request(A, "object.read", objectOf())
        expectOutcome("vor dem Ausfall", decide(question), Outcome.ALLOW)
        determinations.setAvailable(false)
        val single = observePolicyOutage("decide") { tryDecide(question) }
        oracle(single.endsUnavailable()) { "decide bei nicht auswertbaren Festlegungen ist nicht FAILED" }
        val batch = observePolicyOutage("decideBatch") { tryDecideBatch(A, listOf(question)) }
        oracle(batch.endsUnavailable(1)) { "decideBatch bei nicht auswertbaren Festlegungen ist nicht FAILED" }
        val installation = InstallationPolicyRequest("tenant.manage", principal, PolicyFixtures.call())
        val decision = observePolicyOutage("decideInstallation") { tryDecideInstallation(installation) }
        oracle(decision.endsUnavailable()) { "decideInstallation bei nicht auswertbaren Festlegungen ist nicht FAILED" }
    }

    /** Ein gewöhnlicher Lesefehler ist Ausfall. Fehler der Transaktion und der Laufzeit verlassen die Operation. */
    private fun checkFindFailure(subject: PolicySubject) = with(subject) {
        val control = dataSource as? PolicyFindFailureControl ?: return
        val id = contractId(30)
        determinations.determine(A, allow("object.update").copy(attributeId = "level"))
        unitOfWork.inTenant(A) { tx ->
            seed.insert(tx, A, ObjectInstance(A, id, TYPE, OBJECT_SCHEMA, 1, mapOf("level" to TypedValue.Integer(3))))
        }
        val question = request(A, "object.update", objectOf(id))
        expectOutcome("vor dem Lesefehler", decide(question), Outcome.ALLOW)
        try {
            control.setFindFailure(IllegalStateException("Datenhaltung nicht lesbar"))
            val result = observePolicyOutage("entscheidender Aufruf mit Lesefehler") { tryDecide(question) }
            oracle(result.endsUnavailable()) { "Lesefehler ergibt weder POLICY_UNAVAILABLE noch eine Ausnahme" }
            val boundaries = listOf(TransactionFailed(TransactionFailed.Kind.UNAVAILABLE), ScopeViolation(), Error())
            for (failure in boundaries) {
                control.setFindFailure(failure)
                val resultOfCall = runCatching { tryDecide(question) }
                oracle(resultOfCall.exceptionOrNull() === failure) {
                    "Lesen mit ${failure::class.java.simpleName} verlässt die Entscheidung nicht unverändert"
                }
            }
        } finally {
            control.setFindFailure(null)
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
        determinations.determine(A, allow("object.read").copy(identityId = identityId))
        determinations.determine(B, allow("object.read"))
        val roles = listOf(RoleGrant("contract-role", "assignment-1", setOf("object.read")))
        for ((tenant, label) in listOf(A to "Erlaubnis für die Identität", B to "Erlaubnis für jeden")) {
            val active = person()
            val identity = CallerIdentity(identityId, IdentityKind.PERSON, false)
            val inactive = Subject(principal, emptySet(), identity, roles)
            val call = PolicyFixtures.call(setOf("object.read", "admin"))
            expect("$label, active wahr", request(tenant, "object.read", objectOf(), active), Outcome.ALLOW)
            expect("$label, active falsch", request(tenant, "object.read", objectOf(), inactive, call), Outcome.DENY)
        }
    }

    /**
     * `attribute.write` bzw. `relation.create` mit `explicit` bei allein allgemeiner Erlaubnis: `DENY`. Das Ziel der
     * Relationsfrage besteht in A (SPEC-382 Nr. 1 h)).
     */
    private fun explicitNeedsADeterminationThatNamesIt(subject: PolicySubject) = with(subject) {
        val stored = ObjectInstance(A, second, TYPE, OBJECT_SCHEMA, 1, mapOf("name" to TypedValue.Text("x")))
        unitOfWork.inTenant(A) { tx -> seed.insert(tx, A, stored) }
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
