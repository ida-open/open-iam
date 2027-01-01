package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.EvaluationBudgetExceeded
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class RuntimeBoundaryTest : RuleRuntimeFixture() {
    /**
     * @spec SPEC-456 Nr. 6 a) und b) Altwertprüfung vor dem Vergleich, reine Vorgabe ohne Prüfung
     * @spec SPEC-440 Nr. 2 d) Änderungen am gewöhnlichen Attribut
     */
    @Test
    fun `fehlender und vorhandener Altwert sind vor der Auswahl der Eingaben geschützt`() {
        extra = listOf(PropertyDefinition("derived", DataType.BOOLEAN, calculated = true))
        val expr = call("and", flag, call("exists", attr("score")))
        install(rule("set", calculated(expr)), rule("decision", decide, attr("derived")), rule("direct", deny, flag))
        for (outcome in listOf(PolicyDecision.Outcome.HIDE, PolicyDecision.Outcome.DENY)) {
            for ((name, value) in listOf("score" to TypedValue.Integer(1), "blank" to no())) {
                failure = { q -> PolicyDecision(outcome).takeIf { q.resource.attributeId == name } }
                for (candidate in listOf(value, null, first.properties[name])) {
                    failed(ErrorCode.ACCESS_DENIED) { runtime.evaluate(allowed, simulate(name to candidate)) }
                }
            }
        }
        val values = input.copy(properties = mapOf("blank" to yes()))
        assertEquals(listOf(denied("pack", "direct")), runtime.validate(allowed, values).rejections)
        install(rule("simple", decide, flag), version = "2")
        assertEquals(listOf("simple"), runtime.evaluate(allowed, simulate("blank" to yes())).trace.matchedRuleIds)
    }

    /**
     * @spec SPEC-456 Nr. 6 a) und b) Pfadrechte vor dem Budget der Eingaben
     * @spec SPEC-238 Nr. 3 e) abgewiesene Gleichheitsabfragen mit demselben Fehler
     */
    @Test
    fun `ein gesperrtes Ziel verrät seine Größe weder im Fehler noch im Abfrageaudit`() {
        limits = EngineLimits(maxInputBytes = 128)
        val large = seed("article", 3, "code" to TypedValue.Text("x".repeat(256)))
        val condition = call("and", call("exists", attr("code", "peer")), call("eq", attr("secret"), attr("secret")))
        install(rule("check", deny, condition), rule("decide", decide, condition))
        for (target in listOf(peer, large)) {
            val proposed = input.copy(properties = mapOf("secret" to clear),
                addRelations = listOf(RelationAddition("peer", target.id)))
            val request = query.copy(simulate = true, change = ProposedChange(
                proposed.properties, proposed.addRelations, emptyList()))
            for (action in listOf("object.read", "attribute.read")) {
                failure = { q -> PolicyDecision(PolicyDecision.Outcome.DENY).takeIf {
                    q.action == action && q.resource.objectId == target.id
                } }
                failed(ErrorCode.ACCESS_DENIED, 1) { runtime.validate(allowed, proposed) }
                failed(ErrorCode.ACCESS_DENIED, 1) { runtime.evaluate(allowed, request) }
                assertTrue(state.audit.all {
                    it.action == "PSEUDONYM_QUERY" && it.outcome == "REJECTED" && it.reasonCode == "ACCESS_DENIED"
                })
            }
        }
        assertTrue(event.isEmpty())
        failure = { null }
        link("peer", first, large, 1)
        checkBoth(ErrorCode.EVALUATION_BUDGET_EXCEEDED)
        failed(ErrorCode.EVALUATION_BUDGET_EXCEEDED, 1) { runtime.evaluate(allowed, simulate("secret" to clear)) }
        assertEquals("EVALUATION_BUDGET_EXCEEDED", state.audit.last().reasonCode)
    }

    /**
     * @spec SPEC-460 Nr. 7 c) Stellenzahl nach Übernahme eines INTEGER als DECIMAL
     * @spec SPEC-461 Nr. 2 Berechnung vor der Entscheidung
     */
    @Test
    fun `ein neu berechneter Wert muss in die deklarierte Stellenzahl passen`() {
        extra = listOf(PropertyDefinition("derived", DataType.DECIMAL, calculated = true,
            decimal = DecimalDefinition(3, 1)))
        install(rule("set", calculated(attr("score"))), rule("decision", decide, call("exists", attr("derived"))))
        val valid = runtime.evaluate(allowed, simulate("score" to TypedValue.Integer(99)))
        assertEquals(listOf("decision"), valid.trace.matchedRuleIds)
        failed(ErrorCode.EVALUATION_ERROR) { runtime.evaluate(allowed, simulate("score" to TypedValue.Integer(1000))) }
    }

    /** @spec SPEC-340 Nr. 3 d) und 7 a) unbestimmtes Zwischenergebnis vor Entscheidung und Aktion */
    @Test
    fun `ein unbestimmtes Attribut trägt auch bei gleichen Endergebnissen keine Wirkung`() {
        extra = listOf(PropertyDefinition("derived", DataType.BOOLEAN, calculated = true))
        link("peer", first, peer, 1)
        val expr = call("and", call("not", flag), call("exists", attr("code", "peer")))
        val exists = call("exists", attr("derived"))
        install(rule("set", calculated(expr)), rule("check", decide, exists), rule("send", notify, exists))
        val changed = simulate("blank" to no())
        val expected = listOf("check", "send")
        assertEquals(expected, runtime.evaluate(allowed, changed).trace.matchedRuleIds)
        dormant += RelationRef("peer", first.id, peer.id)
        for (id in expected) {
            failed(ErrorCode.EVALUATION_BASIS_DORMANT) { runtime.evaluate(allowed, changed.copy(ruleId = id)) }
        }
    }

    /**
     * @spec SPEC-456 Nr. 6 a) und b) alle erreichten Ziele auch jenseits der Schrittgrenze
     * @spec SPEC-043 f) berechtigt gilt die Schrittgrenze
     * @spec SPEC-238 Nr. 3 e) Vergleich mit einer eigenen Vorgabe auch bei Abweisung
     */
    @Test
    fun `das zweite Ziel nimmt der Rechteprüfung auch an der Schrittgrenze keine Eingabe`() {
        limits = EngineLimits(maxSteps = 3)
        val condition = call("isEmpty", attr("code", "readers"))
        install(rule("check", deny, condition), rule("decide", decide, condition))
        link("readers", first, peer, 1)
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.HIDE).takeIf { q.resource.attributeId == "code" } }
        checkBoth(ErrorCode.ACCESS_DENIED)
        val other = seed("article", 3, "code" to TypedValue.Text("other"))
        link("readers", first, other, 2)
        for (blocked in listOf(peer.id, other.id)) {
            failure = { q -> PolicyDecision(PolicyDecision.Outcome.DENY).takeIf {
                q.resource.objectId == blocked && q.resource.attributeId == "code"
            } }
            checkBoth(ErrorCode.ACCESS_DENIED)
        }
        checkPathLimit(condition, "maxSteps")
    }

    /**
     * @spec SPEC-456 Nr. 6 a) und b) das Pfadziel verlangt auch bei gesenkter Grenze ein Leserecht
     * @spec SPEC-043 e) ein tieferer Ausdruck bleibt ladbar
     * @spec SPEC-238 Nr. 3 e) die Ablehnung der Abfrage trägt den Fehlercode
     */
    @Test
    fun `eine niedrigere Tiefengrenze umgeht kein Pfadrecht`() {
        limits = EngineLimits(maxDepth = 1)
        val condition = call("exists", attr("code", "peer"))
        install(rule("check", deny, condition), rule("decide", decide, condition))
        link("peer", first, peer, 1)
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.DENY).takeIf { q.resource.objectId == peer.id } }
        checkBoth(ErrorCode.ACCESS_DENIED)
        checkPathLimit(condition, "maxDepth")
    }

    private fun checkPathLimit(condition: String, limit: String) {
        val same = call("eq", attr("secret"), attr("secret"))
        val both = call("and", condition, same)
        install(rule("check", deny, both), rule("decide", decide, both), version = "2")
        val request = input.copy(properties = mapOf("secret" to clear))
        failed(ErrorCode.ACCESS_DENIED, 1) { runtime.validate(allowed, request) }
        failed(ErrorCode.ACCESS_DENIED, 1) { runtime.evaluate(allowed, simulate("secret" to clear)) }
        failure = { null }
        val exceeded = ErrorCode.EVALUATION_BUDGET_EXCEEDED
        assertEquals(limit, (failed(exceeded, 1) { runtime.validate(allowed, request) } as EvaluationBudgetExceeded).limit)
        val error = failed(exceeded, 1) { runtime.evaluate(allowed, simulate("secret" to clear)) }
        assertEquals(limit, (error as EvaluationBudgetExceeded).limit)
        assertTrue(state.audit.all { it.action == "PSEUDONYM_QUERY" && it.outcome == "REJECTED" })
        assertEquals(listOf("ACCESS_DENIED", "ACCESS_DENIED", exceeded.name, exceeded.name),
            state.audit.map { it.reasonCode })
    }

    private fun calculated(expression: String) =
        """{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"derived","value":$expression}"""

    /**
     * Ein Verbot an einem Attribut ohne Kennzeichnung sperrt jede Auswertung, die es liest, bei jedem gespeicherten Wert
     * mit derselben Meldung und ohne Kennung einer Regel. Das Recht zum Schreiben entscheidet nicht mit.
     *
     * @spec SEC-79
     * @spec SPEC-456 Nr. 6 a)
     * @spec SPEC-382 Nr. 9 a) und c)
     */
    @Test
    fun `ein Verbot an einem gewöhnlichen Attribut verrät keinen gespeicherten Wert`() {
        val high = seed("article", 3, "score" to TypedValue.Integer(9))
        val low = seed("article", 4, "score" to TypedValue.Integer(1))
        val limit = call("gt", attr("score"), integer(5))
        install(rule("grenze", deny, limit), rule("entscheidung", decide, limit))
        val change = ProposedChange(mapOf("code" to clear), emptyList(), emptyList())
        val calls = listOf(high, low).flatMap { stored ->
            listOf(
                { runtime.validate(allowed, input.copy(objectId = stored.id)) },
                { runtime.validate(allowed, input.copy(objectId = stored.id, properties = change.properties)) },
                { runtime.evaluate(allowed, query.copy(objectId = stored.id)) },
                { runtime.evaluate(allowed, query.copy(objectId = stored.id, simulate = true, change = change)) },
            )
        }
        for (outcome in listOf(PolicyDecision.Outcome.HIDE, PolicyDecision.Outcome.DENY)) {
            failure = { q -> PolicyDecision(outcome).takeIf {
                q.action == "attribute.read" && q.resource.attributeId == "score"
            } }
            val messages = calls.map { failed(ErrorCode.ACCESS_DENIED, work = { it() }).message }
            assertEquals(1, messages.toSet().size, "$messages")
            assertTrue(messages.none { text -> listOf("grenze", "entscheidung").any { it in text.orEmpty() } })
        }
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.DENY).takeIf { q.action == "attribute.write" } }
        assertEquals(listOf(denied("pack", "grenze")), runtime.validate(allowed, input.copy(objectId = high.id)).rejections)
        assertEquals(emptyList<Any>(), runtime.validate(allowed, input.copy(objectId = low.id)).rejections)
        assertEquals(listOf("entscheidung"),
            runtime.evaluate(allowed, query.copy(objectId = high.id)).trace.matchedRuleIds)
    }

    /**
     * `validate` und `evaluate` öffnen die Transaktion des Lesewegs, sperren den Rechtezähler geteilt, dann den
     * Mandantensatz und keine Objektzeile.
     *
     * @spec SPEC-382 Nr. 10 b)
     * @spec SPEC-456 Nr. 1
     */
    @Test
    fun `die Laufzeit sperrt Rechtezaehler und Mandant in der Transaktion des Lesewegs`() {
        install(rule("grenze", decide, call("gt", attr("score"), integer(5))))
        for (call in listOf({ runtime.validate(allowed, input) }, { runtime.evaluate(allowed, query) })) {
            locks.clear()
            call()
            assertEquals(listOf("Lesestand", "Rights SHARED", "Mandant SHARED"), locks)
        }
    }
}
