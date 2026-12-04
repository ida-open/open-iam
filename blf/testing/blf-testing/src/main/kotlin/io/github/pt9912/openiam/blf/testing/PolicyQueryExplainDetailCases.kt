package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.PathStep
import io.github.pt9912.openiam.blf.api.QueryOutcome
import io.github.pt9912.openiam.blf.api.QuerySubject
import io.github.pt9912.openiam.blf.testing.PolicyQueryCheckCases.ask
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.IDENTITY_TYPE
import io.github.pt9912.openiam.blf.testing.PolicyQueryFixtures.TYPE

/**
 * `PQP-SC-41` bis `PQP-SC-43`: `matched`, die Richtung der Schritte von `path` und `limits.depth` bei Verzweigung
 * (SPEC-387 Nr. 11 c), d)).
 */
internal object PolicyQueryExplainDetailCases {
    private const val READ = "object.read"
    private const val UPDATE = "object.update"
    private const val DELETE = "object.delete"
    private const val OWN = 1L
    private const val OTHER = 2L
    private const val GROUP = "group-type"
    private const val WIDE = "r-\uFF5A"
    private const val SUPPLEMENTARY = "r-\uD835\uDC9C"
    private val self = QuerySubject.Self
    private val forward = PathDirection.FORWARD
    private val reverse = PathDirection.REVERSE

    /**
     * `matched` nennt je zutreffender Regel einen Eintrag, nicht je Berechtigung, aufsteigend nach `ruleId` in der
     * Bytefolge von UTF-8 (`Z-rule` vor `a-rule`, `U+FF5A` vor `U+1D49C`); `permission` steht bei einer Regel mit
     * Berechtigung und fehlt bei einer ohne, ebenso `roleId` und `assignmentId`. Eine Regel, die für eine abwesende
     * Identität unberücksichtigt bleibt, steht in `unconsidered` und nie in `matched`.
     */
    fun namesTheMatchedRules(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        listOf(OWN, OTHER).forEach { fixture.addIdentity(tenantId, identityOf(it)) }
        activate(
            allowance("a-rule", READ), allowance("Z-rule", READ).copy(permission = "role.edit"),
            allowance("b-rule", READ).copy(permission = "role.read"),
            allowance("c-twin", READ).copy(permission = "role.read"),
            allowance(WIDE, READ), allowance(SUPPLEMENTARY, READ), allowance("x-call", READ).copy(readsCaller = true),
            queryGrant(OTHER), granted = false,
        )
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val mine = port.explain(me, ask(self, READ)).matched
        val ids = listOf("Z-rule", "a-rule", "b-rule", "c-twin", WIDE, SUPPLEMENTARY, "x-call")
        oracle(mine.map { it.ruleId } == ids) { "matched des Handelnden: ${mine.map { it.ruleId }}, erwartet $ids" }
        val permissions = listOf("role.edit", null, "role.read", "role.read", null, null, null)
        oracle(mine.map { it.permission } == permissions) {
            "permission je Eintrag ${mine.map { it.permission }}, erwartet $permissions"
        }
        for (plain in mine.filter { it.permission == null }) {
            oracle(plain.roleId == null && plain.assignmentId == null) {
                "die Regel ${plain.ruleId} ohne permission nennt roleId ${plain.roleId} und assignmentId"
            }
        }
        val absent = port.explain(me, ask(QuerySubject.Identity(identityOf(OTHER)), READ))
        oracle(absent.matched.map { it.ruleId } == ids.dropLast(1)) {
            "matched der abwesenden Identität nennt ${absent.matched.map { it.ruleId }}, erwartet ${ids.dropLast(1)}"
        }
        oracle(absent.decision.unconsidered == listOf("x-call")) {
            "unconsidered der abwesenden Identität ${absent.decision.unconsidered}"
        }
    }

    /** Die Knoten des Wegs: das Objekt 1, der Knoten [GROUP] und die Identität; alle für den Aufrufer lesbar. */
    private fun PolicyQuerySetup.nodes(vararg groups: Long) {
        fixture.addObject(tenantId, TYPE, contractId(1))
        fixture.addIdentity(tenantId, identityOf(OWN))
        groups.forEach { fixture.addObject(tenantId, GROUP, contractId(it)) }
    }

    private fun readableNodes() = listOf(
        allowance("r-object", READ), allowance("r-node", READ, GROUP), allowance("r-identity", READ, IDENTITY_TYPE),
    )

    /**
     * Der Weg einer Regel beginnt am Objekt und endet an der Identität; `fromId` ist der Knoten, an dem der Schritt auf
     * diesem Weg beginnt, `toId` der, an dem er endet. Bei `FORWARD` ist `fromId` die Quelle und `toId` das Ziel der
     * Beziehung, bei `REVERSE` ist `fromId` das Ziel und `toId` die Quelle: `contains` führt vom Knoten zum Objekt, der
     * erste Schritt geht gegen die Beziehung, der zweite mit ihr.
     */
    fun namesTheDirectionOfEveryStep(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        val node = 40L
        nodes(node)
        fixture.relate(tenantId, "contains", contractId(node), contractId(1))
        fixture.relate(tenantId, "member", contractId(node), contractId(OWN))
        activate(
            allowance("a-path", UPDATE).copy(path = listOf(StepSeed("contains", reverse), StepSeed("member", forward))),
            *readableNodes().toTypedArray(), granted = false,
        )
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val matched = port.explain(me, ask(self, UPDATE)).matched.associateBy { it.ruleId }
        oracle(matched.keys == setOf("a-path")) { "matched nennt ${matched.keys}" }
        val expected = listOf(
            PathStep("contains", reverse, contractId(1), contractId(node)),
            PathStep("member", forward, contractId(node), contractId(OWN)),
        )
        oracle(matched.getValue("a-path").path == expected) {
            "path ${matched.getValue("a-path").path}, erwartet $expected"
        }
    }

    /**
     * `limits.depth` ist bei verzweigtem Weg die Summe der Tiefen beider Seiten nach SPEC-385 Nr. 5 und übersteigt die
     * Länge von `path`. Erstens der Schritt `{ R, FORWARD, ONE_OR_MORE }` allein: `R` verbindet `O` mit `A`, `A` mit
     * `B`, `B` mit `I`, `H` mit `I`, `A` mit `X`, `X` mit `Y` und `Y` mit `Z` (je von der Quelle zum Ziel). Von `O`
     * geht eine Beziehung aus, in `I` münden zwei: Die Seite des Objekts erweitert den Schritt ganz, bis `Z` (Tiefe 4),
     * die Seite der Identität bleibt bei 0; `path` nennt `O` nach `A`, `A` nach `B`, `B` nach `I`. Zweitens die zwei
     * Schritte `{ T, FORWARD, ONE_OR_MORE }`, `{ S, FORWARD }` einer anderen Aktion: `T` verbindet `O` mit `A` und mit
     * `D`, `A` mit `B`, `A` mit `X`, `X` mit `Y` und `Y` mit `Z`; `S` verbindet `B` mit `I`, `H` mit `I`, `A` mit `P`
     * und `X` mit `Q`. Beim ersten Schritt prüft die Seite des Objekts zwei Beziehungen, die der
     * Identität zwei (Gleichstand, die Seite des Objekts erweitert, Tiefe 4); beim zweiten prüft die Seite des Objekts
     * drei, die der Identität zwei, und die Seite der Identität erweitert mit Tiefe 1. `limits.depth` ist 5, `path`
     * hat drei Einträge, und die Tiefe der Seite des Objekts allein (4) ist verschieden von ihr.
     */
    fun countsTheDepthOfABranchedPath(subject: PolicyQuerySubject) = with(PolicyQuerySetup(subject)) {
        check(fixture.maxDepth >= DEPTH_TWO_SIDED) { "POLICY_MAX_DEPTH ${fixture.maxDepth} liegt unter der Tiefe" }
        nodes(A, B, X, Y, Z, H, D, P, Q)
        val relations = listOf(1L to A, A to B, B to OWN, H to OWN, A to X, X to Y, Y to Z)
        relations.forEach { (from, to) -> fixture.relate(tenantId, "R", contractId(from), contractId(to)) }
        val branches = listOf("T" to (1L to A), "T" to (1L to D), "T" to (A to B), "T" to (A to X), "T" to (X to Y))
        val ends = listOf("T" to (Y to Z), "S" to (B to OWN), "S" to (H to OWN), "S" to (A to P), "S" to (X to Q))
        (branches + ends).forEach { (name, edge) ->
            fixture.relate(tenantId, name, contractId(edge.first), contractId(edge.second))
        }
        val twoSteps = listOf(StepSeed("T", forward, repeated = true), StepSeed("S", forward))
        activate(
            allowance("a-path", UPDATE).copy(path = listOf(StepSeed("R", forward, repeated = true))),
            allowance("a-two-sided", DELETE).copy(path = twoSteps),
            *readableNodes().toTypedArray(), granted = false,
        )
        val me = fixture.principalFor(tenantId, identityOf(OWN))
        val found = port.explain(me, ask(self, UPDATE))
        oracle(found.decision.outcome == QueryOutcome.ALLOW) { "Entscheidung ${found.decision.outcome}" }
        oracle(found.limits.depth == DEPTH) { "limits.depth ist ${found.limits.depth}, erwartet $DEPTH" }
        val expected = listOf(1L to A, A to B, B to OWN).map { (from, to) ->
            PathStep("R", forward, contractId(from), contractId(to))
        }
        oracle(found.matched.single().path == expected) { "path ${found.matched.single().path}, erwartet $expected" }
        val both = port.explain(me, ask(self, DELETE))
        oracle(both.decision.outcome == QueryOutcome.ALLOW) { "Entscheidung beider Seiten ${both.decision.outcome}" }
        oracle(both.limits.depth == DEPTH_TWO_SIDED) {
            "limits.depth bei zwei Schritten ist ${both.limits.depth}, erwartet $DEPTH_TWO_SIDED"
        }
        val twoSided = listOf(
            PathStep("T", forward, contractId(1), contractId(A)), PathStep("T", forward, contractId(A), contractId(B)),
            PathStep("S", forward, contractId(B), contractId(OWN)),
        )
        oracle(both.matched.single().path == twoSided) { "path ${both.matched.single().path}, erwartet $twoSided" }
    }

    private const val DEPTH = 4
    private const val DEPTH_TWO_SIDED = 5
    private const val A = 41L
    private const val B = 42L
    private const val X = 43L
    private const val Y = 44L
    private const val Z = 45L
    private const val H = 46L
    private const val D = 47L
    private const val P = 48L
    private const val Q = 49L
}
