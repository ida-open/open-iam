package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityStatus
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.QueryDecision
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QueryRequest
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.IDENTITY_TYPE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.QUERY
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/** `PQP-SC-14` bis `PQP-SC-18`: `check` (SPEC-387 Nr. 2 bis Nr. 6, Nr. 9 f), Nr. 10 e), f)). */
internal object PolicyQueryCheckCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private const val DELETE = "object.delete"
    private const val WRITE = "attribute.write"
    private const val ATTRIBUTE_READ = "attribute.read"
    private const val CREATE = "object.create"
    private const val OWN = 1L
    private const val OTHER = 2L
    private const val GONE = 3L
    private val allow = QueryOutcome.ALLOW
    private val deny = QueryOutcome.DENY

    /** Frage nach [action] am Objekt 1; `attribute.*` nennt das Attribut `a` (SPEC-387 Nr. 1: Pflicht). */
    internal fun ask(
        who: QuerySubject,
        action: String,
        typeId: String = TYPE,
        attributeId: String? = null,
    ): QueryRequest {
        val named = attributeId ?: "a".takeIf { action.startsWith("attribute.") }
        return QueryRequest(who, action, Resource(ResourceKind.OBJECT, typeId, contractId(1), attributeId = named))
    }

    private fun expectDecision(
        what: String,
        found: QueryDecision,
        outcome: QueryOutcome,
        complete: Boolean,
        unconsidered: List<String>,
        model: PackageRef?,
    ) {
        oracle(found.outcome == outcome) { "$what: outcome ${found.outcome}, erwartet $outcome" }
        oracle(found.complete == complete) { "$what: complete ${found.complete}, erwartet $complete" }
        oracle(found.unconsidered == unconsidered) {
            "$what: unconsidered ${found.unconsidered}, erwartet $unconsidered"
        }
        oracle(found.model == model) { "$what: model ${found.model}, erwartet $model" }
    }

    /**
     * Der Handelnde: seine Regeln gelten vollständig, auch die mit `call.*` oder `principal.*`; die Entscheidung ist
     * `ALLOW`, `DENY` oder `HIDE` mit `complete` wahr, ein Verbot sticht die Erlaubnis, ohne Regel ist es `DENY`.
     * `SELF` und die eigene Identität antworten gleich.
     */
    fun decidesForTheCaller(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val own = identityOf(OWN)
        fixture.addIdentity(tenantId, own)
        val active = activate(
            allowance("a-read", READ), allowance("a-update", UPDATE), prohibition("p-update", UPDATE),
            prohibition("p-hide", ATTRIBUTE_READ), allowance("a-write", WRITE).copy(readsCaller = true),
            granted = false,
        )
        val me = fixture.principalFor(tenantId, own)
        val self = QuerySubject.Self
        val questions = listOf(
            ask(self, READ), ask(self, UPDATE), ask(self, ATTRIBUTE_READ, attributeId = "a"), ask(self, WRITE),
            ask(self, DELETE),
        )
        val expected = listOf(allow, deny, QueryOutcome.HIDE, allow, deny)
        for ((who, context) in mapOf("Aufrufer ohne Identität" to caller, "Aufrufer mit Identität" to me)) {
            val results = port.check(context, questions)
            oracle(results.size == questions.size) { "$who: check liefert ${results.size} Ergebnisse" }
            results.forEachIndexed { index, found ->
                expectDecision("$who, Eintrag ${index + 1}", found, expected[index], true, emptyList(), active)
            }
        }
        val named = port.check(me, questions.map { it.copy(subject = QuerySubject.Identity(own)) })
        oracle(named == port.check(me, questions)) { "die eigene Identität antwortet anders als SELF: $named" }
    }

    /**
     * Eine abwesende Identität: Regeln mit `call.*` oder `principal.*` bleiben unberücksichtigt und stehen in
     * `unconsidered` (aufsteigend, nur die der Aktion und des Typs der Frage), `complete` ist falsch; statt `ALLOW`
     * steht `POSSIBLE` (auch wenn allein ein Verbot unberücksichtigt bleibt), und trifft allein eine unberücksichtigte
     * Erlaubnis zu, ist es `DENY`.
     */
    fun decidesForAnAbsentIdentity(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        fixture.addIdentity(tenantId, identityOf(OTHER))
        val active = activate(
            allowance("a-read", READ), allowance("z-call", READ).copy(readsCaller = true),
            prohibition("b-call", READ).copy(readsCaller = true), allowance("w-call", WRITE).copy(readsCaller = true),
            allowance("t-call", READ, "other-type").copy(readsCaller = true),
            allowance("u-call", UPDATE).copy(readsCaller = true),
            prohibition("d-ban", DELETE), allowance("d-call", DELETE).copy(readsCaller = true),
            prohibition("h-ban", ATTRIBUTE_READ), allowance("h-call", ATTRIBUTE_READ).copy(readsCaller = true),
            allowance("n-allow", CREATE), prohibition("n-call", CREATE).copy(readsCaller = true),
            queryGrant(OTHER), granted = false,
        )
        val other = QuerySubject.Identity(identityOf(OTHER))
        val questions = listOf(
            ask(other, READ), ask(other, UPDATE), ask(other, DELETE), ask(other, ATTRIBUTE_READ, attributeId = "a"),
            ask(other, CREATE),
        )
        val found = port.check(caller, questions)
        oracle(found.size == questions.size) { "check liefert ${found.size} Ergebnisse" }
        val possible = QueryOutcome.POSSIBLE
        val rules = listOf("b-call", "z-call")
        expectDecision("Erlaubnis und unberücksichtigte Regeln", found[0], possible, false, rules, active)
        expectDecision("allein unberücksichtigte Erlaubnis", found[1], deny, false, listOf("u-call"), active)
        expectDecision("Verbot neben unberücksichtigter Erlaubnis", found[2], deny, false, listOf("d-call"), active)
        expectDecision("Verbot für das Attribut", found[3], QueryOutcome.HIDE, false, listOf("h-call"), active)
        val banned = listOf("n-call")
        expectDecision("Erlaubnis neben allein unberücksichtigtem Verbot", found[4], possible, false, banned, active)
        val self = port.check(caller, listOf(ask(QuerySubject.Self, READ)))
        expectDecision("derselbe Eintrag für den Handelnden", self[0], deny, true, emptyList(), active)
    }

    /**
     * `policy.query` am Identitätsobjekt, je Eintrag: ein Eintrag über eine Identität ohne Erlaubnis oder mit einem
     * Verbot ist `DENY` mit `ACCESS_DENIED`, die übrigen Einträge bleiben unberührt; `SELF` und die eigene Identität
     * brauchen sie nicht.
     */
    fun asksPolicyQueryPerEntry(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val (permitted, refused, banned) = listOf(OTHER, GONE, GONE + 1)
        val own = identityOf(OWN)
        listOf(OWN, permitted, refused, banned).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        activate(
            allowance("a-read", READ), allowance("c-read", READ).copy(readsCaller = true),
            queryGrant(permitted, banned), prohibition("p-query", QUERY, IDENTITY_TYPE).copy(objects = idsOf(banned)),
            granted = false,
        )
        val who = { id: Long -> QuerySubject.Identity(identityOf(id)) }
        val entries = listOf(
            ask(who(refused), READ), ask(who(permitted), READ), ask(QuerySubject.Self, READ), ask(who(banned), READ),
        )
        val found = port.check(caller, entries)
        oracle(found.size == 4) { "check liefert ${found.size} Ergebnisse für 4 Einträge" }
        val verdicts = found.map { it.outcome to it.code }
        val denied = deny to ErrorCode.ACCESS_DENIED
        val expected = listOf(denied, QueryOutcome.POSSIBLE to null, allow to null, denied)
        oracle(verdicts == expected) { "Entscheidungen $verdicts, erwartet $expected" }
        val me = fixture.principalFor(tenantId, own)
        val ownEntries = port.check(me, listOf(ask(QuerySubject.Identity(own), READ), ask(QuerySubject.Self, READ)))
        oracle(ownEntries.map { it.outcome } == listOf(allow, allow)) { "die eigene Identität braucht policy.query" }
    }

    /**
     * Höchstens `POLICY_BATCH_MAX` Einträge: die leere Liste und genau der Wert gelingen und liefern gleich viele
     * Ergebnisse, einer darüber ist `SCHEMA_VALIDATION_FAILED`.
     */
    fun limitsTheBatch(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        activate(allowance("a-read", READ), granted = false)
        val max = fixture.batchMax
        val entry = ask(QuerySubject.Self, READ)
        oracle(port.check(caller, emptyList()).isEmpty()) { "check ohne Einträge liefert Ergebnisse" }
        val full = port.check(caller, List(max) { entry })
        oracle(full.size == max) { "check mit $max Einträgen liefert ${full.size} Ergebnisse" }
        expectInvalid("check mit ${max + 1} Einträgen") { port.check(caller, List(max + 1) { entry }) }
    }

    /**
     * Eine nicht aktive Identität ist `DENY`, auch neben einer zutreffenden Erlaubnis; die Erklärung nennt allein
     * `identityStatus` `NOT_ACTIVE`, ohne Grund und Code, für eine aktive keinen Zustand.
     */
    fun deniesAnIdentityThatIsNotActive(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        fixture.addIdentity(tenantId, identityOf(OTHER))
        fixture.addIdentity(tenantId, identityOf(GONE), active = false)
        val active = activate(
            allowance("a-read", READ), allowance("c-read", READ).copy(readsCaller = true),
            queryGrant(OTHER, GONE), granted = false,
        )
        val live = ask(QuerySubject.Identity(identityOf(OTHER)), READ)
        val gone = ask(QuerySubject.Identity(identityOf(GONE)), READ)
        val found = port.check(caller, listOf(gone, live))
        oracle(found.map { it.outcome } == listOf(deny, QueryOutcome.POSSIBLE)) {
            "check liefert ${found.map { it.outcome }} für nicht aktive und aktive Identität"
        }
        val inactive = port.explain(caller, gone)
        oracle(inactive.decision.outcome == deny && inactive.decision.model == active) {
            "Erklärung der nicht aktiven Identität: ${inactive.decision}"
        }
        oracle(inactive.identityStatus == IdentityStatus.NOT_ACTIVE) { "identityStatus ${inactive.identityStatus}" }
        oracle(inactive.reason == null) { "die Erklärung nennt reason ${inactive.reason}" }
        oracle(inactive.decision.code == null) { "die Erklärung nennt code ${inactive.decision.code}" }
        val live2 = port.explain(caller, live)
        oracle(live2.identityStatus == null) { "eine aktive Identität nennt identityStatus ${live2.identityStatus}" }
    }
}
