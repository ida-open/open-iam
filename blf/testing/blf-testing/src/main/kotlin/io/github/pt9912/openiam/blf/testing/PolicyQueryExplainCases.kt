package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExplanationReason
import io.github.pt9912.openiam.blf.api.MatchedRule
import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PathStep
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.api.RuleEffect
import io.github.pt9912.openiam.blf.testing.PolicyQueryCheckCases.ask
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.IDENTITY_TYPE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/** `PQP-SC-19` bis `PQP-SC-22`: `explain` (SPEC-387 Nr. 4 bis Nr. 6, Nr. 9 d), e), Nr. 10 e), g)). */
internal object PolicyQueryExplainCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private const val DELETE = "object.delete"
    private const val WRITE = "attribute.write"
    private const val ATTRIBUTE_READ = "attribute.read"
    private const val OWN = 1L
    private const val OTHER = 2L
    private const val REFUSED = 3L
    private const val NODE = 40L
    private val self = QuerySubject.Self
    private val member = StepSeed("member", PathDirection.FORWARD)
    private val holder = StepSeed("holder", PathDirection.REVERSE)

    private fun matchedOf(rules: List<MatchedRule>) = rules.map { it.ruleId to it.effect }.toSet()

    /**
     * `matched` nennt jede zutreffende Regel, nicht allein die entscheidende, und keine, deren Objekt, Aktion oder Typ
     * nicht passt; `NO_PERMIT` steht allein bei `DENY` ohne zutreffendes Verbot.
     */
    fun namesEveryRuleThatApplies(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        activate(
            allowance("a-read-1", READ), allowance("a-read-2", READ),
            allowance("a-read-else", READ).copy(objects = idsOf(7)), allowance("a-read-type", READ, "other-type"),
            allowance("a-write", WRITE), allowance("a-update", UPDATE), prohibition("p-update", UPDATE),
            prohibition("p-hide", ATTRIBUTE_READ), allowance("a-hide", ATTRIBUTE_READ), granted = false,
        )
        val allowed = RuleEffect.ALLOWANCE
        val banned = RuleEffect.PROHIBITION
        val cases = listOf(
            Triple(ask(self, READ), setOf("a-read-1" to allowed, "a-read-2" to allowed), null),
            Triple(ask(self, UPDATE), setOf("a-update" to allowed, "p-update" to banned), null),
            Triple(
                ask(self, ATTRIBUTE_READ, attributeId = "a"), setOf("p-hide" to banned, "a-hide" to allowed), null,
            ),
            Triple(ask(self, DELETE), emptySet(), ExplanationReason.NO_PERMIT),
        )
        for ((request, matched, reason) in cases) {
            val found = port.explain(caller, request)
            oracle(matchedOf(found.matched) == matched && found.matched.size == matched.size) {
                "${request.action}: matched ${found.matched}, erwartet $matched"
            }
            oracle(found.reason == reason) { "${request.action}: reason ${found.reason}, erwartet $reason" }
        }
    }

    /**
     * Für eine abwesende Identität gilt dieselbe Entscheidung wie bei `check` (`POSSIBLE`, `unconsidered`,
     * `complete`, `model`); ohne `policy.query` am Identitätsobjekt ist die Erklärung `ACCESS_DENIED`, für den
     * Handelnden und seine eigene Identität nicht.
     */
    fun explainsAnAbsentIdentity(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        listOf(OWN, OTHER, REFUSED).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        val active = activate(
            allowance("a-read", READ), allowance("c-read", READ).copy(readsCaller = true), queryGrant(OTHER),
            granted = false,
        )
        val found = port.explain(caller, ask(QuerySubject.Identity(identityOf(OTHER)), READ)).decision
        oracle(found.outcome == QueryOutcome.POSSIBLE && !found.complete) { "Erklärung der Abwesenden: $found" }
        oracle(found.unconsidered == listOf("c-read") && found.model == active) { "Erklärung der Abwesenden: $found" }
        val mine = port.explain(caller, ask(self, READ)).decision
        oracle(mine.outcome == QueryOutcome.ALLOW && mine.complete && mine.unconsidered.isEmpty()) {
            "Erklärung des Handelnden: $mine"
        }
        expectDenied("explain über eine Identität ohne policy.query") {
            port.explain(caller, ask(QuerySubject.Identity(identityOf(REFUSED)), READ))
        }
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val own = port.explain(me, ask(QuerySubject.Identity(identityOf(OWN)), READ)).decision
        oracle(own.outcome == QueryOutcome.ALLOW) { "Erklärung über die eigene Identität: $own" }
    }

    /** `member` führt vom Objekt zum Knoten, `holder` von der Identität zum Knoten: ein Weg mit zwei Schritten. */
    private fun PolicyQuerySetup.connect(identity: Long) {
        fixture.addObject(tenantId, TYPE, contractId(1))
        fixture.addObject(tenantId, "group-type", contractId(NODE))
        fixture.addIdentity(tenantId, identityOf(identity))
        fixture.relate(tenantId, "member", contractId(1), contractId(NODE))
        fixture.relate(tenantId, "holder", contractId(identity), contractId(NODE))
    }

    /** Erlaubnis `object.read` an den Knoten des Wegs: der Knoten vom Typ `group-type` und die Identitäten. */
    private fun readableNodes() =
        listOf(allowance("r-node", READ, "group-type"), allowance("r-identity", READ, IDENTITY_TYPE))

    /**
     * `limits.depth` ist 0 ohne Beziehungsweg und die Zahl der Beziehungen des Wegs ohne Verzweigung (zwei Schritte:
     * zwei); `limits.effort` ist nie negativ und mindestens so groß wie die Zahl der geprüften Beziehungen; scheitert
     * eine Regel an `POLICY_MAX_DEPTH` bzw. `POLICY_MAX_EFFORT`, ist die Entscheidung `DENY` mit
     * `POLICY_LIMIT_EXCEEDED` und das jeweilige Feld gleich der Grenze.
     */
    fun countsDepthAndEffort(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        connect(OWN)
        val exceeded = ErrorCode.POLICY_LIMIT_EXCEEDED
        val tooDeep = allowance("f-depth", DELETE).copy(fails = exceeded, exceeds = RuleLimit.DEPTH)
        val tooMuch = allowance("f-effort", WRITE).copy(fails = exceeded, exceeds = RuleLimit.EFFORT)
        activate(
            allowance("a-path", READ).copy(path = listOf(member, holder)), allowance("a-plain", UPDATE),
            tooDeep, tooMuch, *readableNodes().toTypedArray(), granted = false,
        )
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val plain = port.explain(me, ask(self, UPDATE)).limits
        oracle(plain.depth == 0 && plain.effort >= 0) { "limits ohne Weg: $plain" }
        val walked = port.explain(me, ask(self, READ)).limits
        oracle(walked.depth == 2) { "limits.depth eines Wegs mit zwei Beziehungen ist ${walked.depth}" }
        oracle(walked.effort >= 2) { "limits.effort eines Wegs mit zwei Beziehungen ist ${walked.effort}" }
        val depth = port.explain(me, ask(self, DELETE))
        oracle(depth.decision.outcome == QueryOutcome.DENY && depth.decision.code == exceeded) {
            "Entscheidung bei POLICY_MAX_DEPTH: ${depth.decision}"
        }
        oracle(depth.limits.depth == fixture.maxDepth) {
            "limits.depth ist ${depth.limits.depth}, erwartet ${fixture.maxDepth}"
        }
        val effort = port.explain(me, ask(self, WRITE))
        oracle(effort.decision.code == exceeded) { "Entscheidung bei POLICY_MAX_EFFORT: ${effort.decision}" }
        oracle(effort.limits.effort == fixture.maxEffort) {
            "limits.effort ist ${effort.limits.effort}, erwartet ${fixture.maxEffort}"
        }
    }

    /**
     * `path` steht bei einer zutreffenden Regel mit Beziehungsweg und nennt dessen Schritte vom Objekt zur Identität
     * mit Beziehungsart und Richtung; eine Regel ohne Weg trägt keinen, eine mit einem Weg, der nicht besteht oder
     * an einem anderen Knoten als der Identität endet, trifft nicht zu. Die Knoten des Wegs sind lesbar
     * (`object.read`); ein nicht lesbarer Knoten macht die Regel zu `undisclosed` (SPEC-387 Nr. 9 e)), was der Aufbau
     * nicht prüft. Bei `REVERSE` ist `fromId` das Ziel der Beziehung und `toId` die Quelle (SPEC-387 Nr. 11 d)).
     */
    fun namesThePathOfARule(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        connect(OWN)
        activate(
            allowance("a-path", READ).copy(path = listOf(member, holder)), allowance("a-plain", READ),
            allowance("a-nowhere", READ).copy(path = listOf(StepSeed("unused", PathDirection.FORWARD))),
            allowance("a-elsewhere", READ).copy(path = listOf(member)), *readableNodes().toTypedArray(),
            granted = false,
        )
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val matched = port.explain(me, ask(self, READ)).matched.associateBy { it.ruleId }
        oracle(matched.keys == setOf("a-path", "a-plain")) { "matched nennt ${matched.keys}" }
        oracle(matched.getValue("a-plain").path == null) {
            "eine Regel ohne Weg trägt path ${matched["a-plain"]?.path}"
        }
        val steps = matched.getValue("a-path").path.orEmpty()
        val expectedSteps = listOf("member" to member.direction, "holder" to holder.direction)
        oracle(steps.map { it.relationId to it.direction } == expectedSteps) { "path nennt $steps" }
        oracle(steps[0] == PathStep("member", PathDirection.FORWARD, contractId(1), contractId(NODE))) {
            "der erste Schritt beginnt nicht am Objekt: ${steps[0]}"
        }
        oracle(steps[1] == PathStep("holder", PathDirection.REVERSE, contractId(NODE), contractId(OWN))) {
            "der letzte Schritt endet nicht an der Identität: ${steps[1]}"
        }
    }
}
