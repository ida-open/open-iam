package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityStatus
import io.github.pt9912.openiam.blf.api.PolicyLimits
import io.github.pt9912.openiam.blf.api.QueryDecision
import io.github.pt9912.openiam.blf.api.QueryObject
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QueryRequest
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.PolicyQueryCheckCases.ask
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.IDENTITY_TYPE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.QUERY
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/**
 * `PQP-SC-38`, `PQP-SC-50` und `PQP-SC-51`: `complete`, die Erklärung bei `FAILED` und bei nicht aktiver Identität und
 * der Aufrufer, dessen Identität nicht aktiv ist (SPEC-387 Nr. 11 a), h), i)).
 */
internal object PolicyQueryActorCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private const val OWN = 1L
    private const val OTHER = 2L
    private const val GONE = 3L
    private const val REFUSED = 4L
    private val self = QuerySubject.Self

    private fun who(number: Long) = QuerySubject.Identity(identityOf(number))

    private fun expectDecision(
        what: String,
        found: QueryDecision,
        outcome: QueryOutcome,
        complete: Boolean,
        unconsidered: List<String> = emptyList(),
    ) {
        oracle(found.outcome == outcome) { "$what: outcome ${found.outcome}, erwartet $outcome" }
        oracle(found.complete == complete) { "$what: complete ${found.complete}, erwartet $complete" }
        oracle(found.unconsidered == unconsidered) {
            "$what: unconsidered ${found.unconsidered}, erwartet $unconsidered"
        }
    }

    /**
     * `complete` ist wahr genau dann, wenn die Frage über den Handelnden geht (`SELF` oder die eigene Identität), auch
     * wenn keine Regel `call.*` oder `principal.*` liest: Über eine abwesende Identität steht statt `ALLOW` `POSSIBLE`
     * mit `complete` falsch und `unconsidered` leer; das gilt für `check` und `explain`, für eine nicht aktive
     * Identität und für einen Eintrag ohne `policy.query`.
     */
    fun completeFollowsTheActor(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        listOf(OWN, OTHER, REFUSED).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        fixture.addIdentity(tenantId, identityOf(GONE), active = false)
        activate(allowance("a-read", READ), queryGrant(OTHER, GONE), granted = false)
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val entries = listOf(self, who(OWN), who(OTHER), who(GONE), who(REFUSED)).map { ask(it, READ) }
        val found = port.check(me, entries)
        oracle(found.size == entries.size) { "check liefert ${found.size} Ergebnisse für ${entries.size} Einträge" }
        val allow = QueryOutcome.ALLOW
        val deny = QueryOutcome.DENY
        expectDecision("SELF", found[0], allow, true)
        expectDecision("eigene Identität", found[1], allow, true)
        expectDecision("abwesende Identität ohne Regel mit call.*", found[2], QueryOutcome.POSSIBLE, false)
        expectDecision("nicht aktive Identität", found[3], deny, false)
        expectDecision("Identität ohne policy.query", found[4], deny, false)
        oracle(found[4].code == ErrorCode.ACCESS_DENIED) { "Eintrag ohne policy.query: code ${found[4].code}" }
        expectDecision("Erklärung von SELF", port.explain(me, entries[0]).decision, allow, true)
        expectDecision("Erklärung der eigenen Identität", port.explain(me, entries[1]).decision, allow, true)
        val absent = port.explain(me, entries[2]).decision
        expectDecision("Erklärung der abwesenden Identität", absent, QueryOutcome.POSSIBLE, false)
    }

    /**
     * Bei `FAILED` ist die Entscheidung `DENY` mit dem Code der Regel, auch neben einer zutreffenden Erlaubnis; die
     * Erklärung nennt kein `matched` und kein `reason`, und `complete` folgt allein dem Handelnden. `unconsidered`
     * nennt über eine abwesende Identität die Regeln mit `call.*` der Frage (hier `c-update`) und ist über den
     * Handelnden leer. Bei nicht aktiver Identität ist `matched` leer, `reason` fehlt, `limits` ist
     * `{ depth: 0, effort: 0 }`, `complete` ist falsch, und `unconsidered` nennt die Regeln mit `call.*` der Frage
     * (hier `c-read`); beides gilt auch neben zutreffenden Regeln.
     */
    fun explainsFailedAndNotActive(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        listOf(OWN, OTHER).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        fixture.addIdentity(tenantId, identityOf(GONE), active = false)
        val unavailable = ErrorCode.POLICY_UNAVAILABLE
        activate(
            allowance("a-read", READ), allowance("c-read", READ).copy(readsCaller = true),
            allowance("a-update", UPDATE), allowance("c-update", UPDATE).copy(readsCaller = true),
            allowance("f-update", UPDATE).copy(fails = unavailable), queryGrant(OTHER, GONE), granted = false,
        )
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val skipped = mapOf<QuerySubject, List<String>>(self to emptyList(), who(OTHER) to listOf("c-update"))
        for ((asked, complete) in listOf(self to true, who(OTHER) to false)) {
            val failed = port.explain(me, ask(asked, UPDATE))
            val what = "Erklärung bei FAILED über $asked"
            expectDecision(what, failed.decision, QueryOutcome.DENY, complete, skipped.getValue(asked))
            oracle(failed.decision.code == unavailable) { "$what: code ${failed.decision.code}" }
            oracle(failed.matched.isEmpty()) { "$what: matched ${failed.matched}" }
            oracle(failed.reason == null) { "$what: reason ${failed.reason}" }
            oracle(failed.identityStatus == null) { "$what: identityStatus ${failed.identityStatus}" }
        }
        val applies = port.explain(me, ask(who(OTHER), READ))
        oracle(applies.matched.map { it.ruleId } == listOf("a-read")) {
            "die Erklärung neben der nicht aktiven Identität nennt matched ${applies.matched}"
        }
        oracle(applies.decision.unconsidered == listOf("c-read")) {
            "die Erklärung neben der nicht aktiven Identität nennt unconsidered ${applies.decision.unconsidered}"
        }
        val inactive = port.explain(me, ask(who(GONE), READ))
        expectDecision(
            "Erklärung der nicht aktiven Identität", inactive.decision, QueryOutcome.DENY, false, listOf("c-read"),
        )
        oracle(inactive.identityStatus == IdentityStatus.NOT_ACTIVE) { "identityStatus ${inactive.identityStatus}" }
        oracle(inactive.matched.isEmpty()) { "nicht aktive Identität: matched ${inactive.matched}" }
        oracle(inactive.reason == null) { "nicht aktive Identität: reason ${inactive.reason}" }
        oracle(inactive.limits == PolicyLimits(0, 0)) { "nicht aktive Identität: limits ${inactive.limits}" }
        val checked = port.check(me, listOf(ask(who(GONE), READ), ask(who(OTHER), UPDATE)))
        expectDecision("check der nicht aktiven Identität", checked[0], QueryOutcome.DENY, false, listOf("c-read"))
        expectDecision(
            "check bei FAILED über eine abwesende Identität", checked[1], QueryOutcome.DENY, false, listOf("c-update"),
        )
    }

    private fun denied(what: String, call: () -> Any?) = expectDenied("$what des Aufrufers", call)

    /**
     * Ist dem Principal des Aufrufs eine Identität zugeordnet und nicht `active`, ist jede Operation `ACCESS_DENIED`,
     * auch für `SELF` und für die eigene Identität und vor der Prüfung der Form; ein Aufrufer mit aktiver Identität und
     * einer ohne Identität fragen dieselben Dinge, ohne abgewiesen zu werden.
     */
    fun refusesACallerThatIsNotActive(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val live = 1L
        val gone = 2L
        val other = 3L
        listOf(live, other).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        fixture.addIdentity(tenantId, identityOf(gone), active = false)
        fixture.addObject(tenantId, TYPE, contractId(1))
        val model = activate(
            allowance("a-read", READ), allowance("r-identity", READ, IDENTITY_TYPE), allowance("r-query", QUERY),
            queryGrant(live, other, gone),
        )
        val target = QueryObject(TYPE, contractId(1))
        for (context in listOf(caller, fixture.principalFor(tenantId, identityOf(live)))) {
            oracle(port.check(context, listOf(ask(self, READ))).single().outcome == QueryOutcome.ALLOW) {
                "check eines Aufrufers mit aktiver oder ohne Identität"
            }
            port.explain(context, ask(self, READ))
            oracle(objectsOf(context, self).items == listOf(contractId(1))) { "objects eines zugelassenen Aufrufers" }
            oracle(port.identities(context, READ, target, null, null, null, null, null).items.isNotEmpty()) {
                "identities eines zugelassenen Aufrufers"
            }
            oracle(port.checkModel(context, model).testResults.isEmpty()) { "checkModel eines zugelassenen Aufrufers" }
            oracle(port.simulate(context, model, emptyList()).isEmpty()) { "simulate eines zugelassenen Aufrufers" }
        }
        val me = fixture.principalFor(tenantId, identityOf(gone))
        for (asked in listOf(self, who(gone), who(other))) {
            denied("check über $asked") { port.check(me, listOf(ask(asked, READ))) }
            denied("explain über $asked") { port.explain(me, ask(asked, READ)) }
            denied("objects über $asked") { objectsOf(me, asked) }
        }
        denied("identities") { port.identities(me, READ, target, null, null, null, null, null) }
        denied("checkModel") { port.checkModel(me, model) }
        denied("simulate") { port.simulate(me, model, emptyList()) }
        denied("objects mit limit 0 (vor der Form)") { objectsOf(me, self, limit = 0) }
        denied("identities mit limit 0 (vor der Form)") {
            port.identities(me, READ, target, null, null, null, null, 0)
        }
        denied("check mit fehlendem attributeId (vor der Form)") { port.check(me, listOf(ask(self, READ).bare())) }
    }

    private fun PolicyQuerySetup.objectsOf(context: SecurityContext, asked: QuerySubject, limit: Int? = null) =
        port.objects(context, asked, READ, TYPE, null, null, null, null, limit)

    /** Dieselbe Frage nach `attribute.read`, ohne `attributeId`: eine Form, die der Aufruf nicht erfüllt. */
    private fun QueryRequest.bare() = copy(action = "attribute.read", resource = resource.copy(attributeId = null))
}
