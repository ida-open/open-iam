package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.TYPE
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.first
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.objectOf
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.principal
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.request
import io.github.pt9912.openiam.blf.testing.PolicyFixtures.second

/**
 * `POL-CT-10` bis `POL-CT-19`: Stapel, `deleteTenant`, Installation, Ressourcenarten, Prozess, Vorschläge;
 * `POL-CT-26`: Attribut ohne Festlegung.
 */
internal object PolicyShapeCases {
    private val processX = PolicyProcess("contract-package", "process_x")
    private val processY = PolicyProcess("contract-package", "process_y")

    val cases = listOf(
        ContractCase("POL-CT-10", ::batchEqualsTheSingleDecisions),
        ContractCase("POL-CT-11", ::deleteTenantRemovesOnlyItsTenant),
        ContractCase("POL-CT-12", ::installationIgnoresTenantDeterminations),
        ContractCase("POL-CT-13", ::requiresACallWhenTheDeterminationSaysSo),
        ContractCase("POL-CT-14", ::aProhibitionOnOneObjectDeniesAllOfTheType),
        ContractCase("POL-CT-15", ::anObjectAllowanceMakesAnyOfTheTypeAllowed),
        ContractCase("POL-CT-16", ::aProhibitionOnAProposedValueApplies),
        ContractCase("POL-CT-17", ::aProcessIsAskedAboutItsOwnDeterminations),
        ContractCase("POL-CT-18", ::aGeneralAllowanceDoesNotReachAProcess),
        ContractCase("POL-CT-19", ::aProtectedProposedValueIsUnknown),
        ContractCase("POL-CT-26", ::anAttributeWithoutDeterminationIsNotDenied),
    )

    /** Stapel aus `ALLOW`, `DENY` und `HIDE`: gleich den Einzelentscheidungen, in der Reihenfolge der Anfragen. */
    private fun batchEqualsTheSingleDecisions(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read"))
        determinations.determine(A, prohibit("attribute.read").copy(attributeId = "secret"))
        val allowed = request(A, "object.read", objectOf())
        val denied = request(A, "object.delete", objectOf())
        val hidden = request(A, "attribute.read", objectOf().copy(attributeId = "secret"))
        val singles = listOf(allowed, denied, hidden).map { decide(it) }
        oracle(outcomes(singles) == listOf(Outcome.ALLOW, Outcome.DENY, Outcome.HIDE)) {
            "die Einzelentscheidungen sind ${outcomes(singles)}, der Aufbau verlangt ALLOW, DENY, HIDE"
        }
        val batch = decideBatch(A, listOf(allowed, denied, hidden, allowed))
        oracle(batch == singles + singles.first()) { "der Stapel liefert $batch, die Einzelentscheidungen $singles" }
        val reversed = decideBatch(A, listOf(hidden, denied, allowed))
        oracle(reversed == singles.reversed()) { "der Stapel in umgekehrter Reihenfolge liefert $reversed" }
    }

    /** `deleteTenant` von A, wiederholt: A danach `DENY`, B unverändert. */
    private fun deleteTenantRemovesOnlyItsTenant(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read"))
        determinations.determine(B, allow("object.read"))
        val question = { tenant: TenantId -> request(tenant, "object.read", objectOf()) }
        expectOutcome("A vor dem Löschen", decide(question(A)), Outcome.ALLOW)
        policy.deleteTenant(A)
        expectOutcome("A nach dem Löschen", decide(question(A)), Outcome.DENY)
        expectOutcome("B nach dem Löschen von A", decide(question(B)), Outcome.ALLOW)
        policy.deleteTenant(A)
        expectOutcome("A nach dem zweiten Löschen", decide(question(A)), Outcome.DENY)
        expectOutcome("B nach dem zweiten Löschen von A", decide(question(B)), Outcome.ALLOW)
    }

    /** Festlegungen eines Mandanten, die die Mandantenverwaltung erlauben sollen: `decideInstallation` `DENY`. */
    private fun installationIgnoresTenantDeterminations(subject: PolicySubject) = with(subject) {
        val actions = listOf("tenant.manage", "rulepackage.submit", "policy.model.simulate")
        for (action in actions) {
            determinations.determine(A, allow(action, typeId = null))
            determinations.determine(A, allow(action, typeId = null).copy(principal = principal))
        }
        for (action in actions) {
            val asked = decideInstallation(InstallationPolicyRequest(action, principal, PolicyFixtures.call()))
            expectOutcome("decideInstallation $action mit Festlegungen eines Mandanten", asked, Outcome.DENY)
        }
    }

    /** Erlaubnis allein über `requiresCall`, Anfrage ohne `call`: `DENY`. */
    private fun requiresACallWhenTheDeterminationSaysSo(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read").copy(requiresCall = true))
        expectOutcome("mit call", decide(request(A, "object.read", objectOf())), Outcome.ALLOW)
        expectOutcome("ohne call", decide(request(A, "object.read", objectOf(), call = null)), Outcome.DENY)
    }

    /** Erlaubnis für den Typ mit einem Verbot für ein einzelnes Objekt, Anfrage `ALL_OF_TYPE`: `DENY`. */
    private fun aProhibitionOnOneObjectDeniesAllOfTheType(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read"))
        determinations.determine(A, prohibit("object.read", objectId = second))
        val all = Resource(ResourceKind.ALL_OF_TYPE, TYPE)
        expectOutcome("ALL_OF_TYPE", decide(request(A, "object.read", all)), Outcome.DENY)
        expectOutcome("das erlaubte Objekt", decide(request(A, "object.read", objectOf(first))), Outcome.ALLOW)
        expectOutcome("das verbotene Objekt", decide(request(A, "object.read", objectOf(second))), Outcome.DENY)
    }

    /** Erlaubnis für ein einzelnes Objekt: `ANY_OF_TYPE` `ALLOW`, `ALL_OF_TYPE` `DENY`, je Objekt allein am Objekt. */
    private fun anObjectAllowanceMakesAnyOfTheTypeAllowed(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read", objectId = first))
        val any = Resource(ResourceKind.ANY_OF_TYPE, TYPE)
        val all = Resource(ResourceKind.ALL_OF_TYPE, TYPE)
        expectOutcome("ANY_OF_TYPE", decide(request(A, "object.read", any)), Outcome.ALLOW)
        expectOutcome("ALL_OF_TYPE", decide(request(A, "object.read", all)), Outcome.DENY)
        expectOutcome("das erlaubte Objekt", decide(request(A, "object.read", objectOf(first))), Outcome.ALLOW)
        expectOutcome("ein anderes Objekt", decide(request(A, "object.read", objectOf(second))), Outcome.DENY)
    }

    /** Verbot für einen vorgeschlagenen Wert bzw. ein vorgeschlagenes Ziel, Anfrage `NEW`: `DENY`, sonst `ALLOW`. */
    private fun aProhibitionOnAProposedValueApplies(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.create"))
        determinations.determine(A, prohibit("object.create").copy(attributeId = "restricted"))
        determinations.determine(A, prohibit("object.create").copy(relationTypeId = "member", targetId = first))
        val create = { proposed: Map<String, TypedValue>, relations: List<ProposedRelation> ->
            val resource = Resource(ResourceKind.NEW, TYPE, proposed = proposed, proposedRelations = relations)
            request(A, "object.create", resource)
        }
        val text = TypedValue.Text("x")
        expectOutcome("ohne die Werte", decide(create(mapOf("other" to text), emptyList())), Outcome.ALLOW)
        expectOutcome("mit dem verbotenen Wert", decide(create(mapOf("restricted" to text), emptyList())), Outcome.DENY)
        val forbiddenTarget = create(emptyMap(), listOf(ProposedRelation("member", first)))
        val otherTarget = create(emptyMap(), listOf(ProposedRelation("member", second)))
        expectOutcome("mit dem verbotenen Ziel", decide(forbiddenTarget), Outcome.DENY)
        expectOutcome("mit einem anderen Ziel", decide(otherTarget), Outcome.ALLOW)
    }

    /**
     * Eine ausdrückliche Anfrage zum geschützten Attribut ist allein für Prozess X erlaubt.
     */
    private fun aProcessIsAskedAboutItsOwnDeterminations(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("attribute.write").copy(attributeId = "level", process = processX))
        val asProcess = { process: PolicyProcess ->
            val subject = Subject(null, emptySet(), process = process)
            request(A, "attribute.write", objectOf().copy(attributeId = "level", explicit = true), subject, null)
        }
        expectOutcome("Prozess X", decide(asProcess(processX)), Outcome.ALLOW)
        expectOutcome("Prozess Y", decide(asProcess(processY)), Outcome.DENY)
        val asPrincipal = request(A, "attribute.write", objectOf().copy(attributeId = "level", explicit = true))
        expectOutcome("Principal", decide(asPrincipal), Outcome.DENY)
    }

    /**
     * Eine Erlaubnis am geschützten Attribut ohne Prozessbezug verweigert die ausdrückliche Frage des Prozesses.
     * Bei Ausfall der Lesesicht ist die Frage nicht auswertbar.
     */
    private fun aGeneralAllowanceDoesNotReachAProcess(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("attribute.write").copy(attributeId = "level"))
        val asProcess = request(
            A, "attribute.write", objectOf().copy(attributeId = "level", explicit = true),
            Subject(null, emptySet(), process = processX), null,
        )
        expectOutcome("Prozess bei Erlaubnis ohne process", decide(asProcess), Outcome.DENY)
        determinations.setAvailable(false)
        val decision = observePolicyOutage("decide für den Prozess") { tryDecide(asProcess) }
        oracle(decision.endsUnavailable()) { "die Frage eines Prozesses bei Ausfall ist nicht FAILED" }
    }

    /**
     * Erlaubnis `object.read`, keine Festlegung zum Attribut: ohne `explicit` `ALLOW` oder `HIDE`, nie `DENY`, das den
     * ganzen Abruf verweigerte; mit `explicit` `HIDE` (SPEC-382 Nr. 9 d)).
     */
    private fun anAttributeWithoutDeterminationIsNotDenied(subject: PolicySubject) = with(subject) {
        determinations.determine(A, allow("object.read"))
        expectOutcome("das Objekt", decide(request(A, "object.read", objectOf())), Outcome.ALLOW)
        val attribute = objectOf().copy(attributeId = "name")
        val plain = decide(request(A, "attribute.read", attribute))
        oracle(plain.outcome == Outcome.ALLOW || plain.outcome == Outcome.HIDE) {
            "attribute.read ohne Festlegung ist ${plain.outcome} (${plain.code}), erwartet ALLOW oder HIDE"
        }
        val explicit = decide(request(A, "attribute.read", attribute.copy(explicit = true)))
        expectOutcome("attribute.read mit explicit ohne Festlegung", explicit, Outcome.HIDE)
    }

    /** Verbot bzw. allein Erlaubnis, die den Wert braucht; Anfrage `NEW` mit dem Attribut in `proposedProtected`. */
    private fun aProtectedProposedValueIsUnknown(subject: PolicySubject) = with(subject) {
        val protectedValue = request(
            A, "object.create", Resource(ResourceKind.NEW, TYPE, proposedProtected = setOf("secret")),
        )
        determinations.determine(A, allow("object.create"))
        expectOutcome("Erlaubnis ohne Bedingung", decide(protectedValue), Outcome.ALLOW)
        determinations.determine(A, prohibit("object.create").copy(attributeId = "secret"))
        expectOutcome("Verbot, das den Wert braucht", decide(protectedValue), Outcome.DENY)
        determinations.determine(B, allow("object.create").copy(attributeId = "secret"))
        val inB = protectedValue.copy(tenantId = B)
        expectOutcome("allein Erlaubnis, die den Wert braucht", decide(inB), Outcome.DENY)
        val proposed = mapOf("secret" to TypedValue.Text("x"))
        val known = inB.copy(resource = Resource(ResourceKind.NEW, TYPE, proposed = proposed))
        expectOutcome("dieselbe Erlaubnis, Wert vorgeschlagen", decide(known), Outcome.ALLOW)
    }
}
