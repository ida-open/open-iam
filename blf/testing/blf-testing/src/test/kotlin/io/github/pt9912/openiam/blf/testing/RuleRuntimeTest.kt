package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.Effect
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class RuleRuntimeTest : RuleRuntimeFixture() {
    /**
     * @spec SPEC-456 Nr. 1 und 4 Mandant, Rechte, Version und Existenz
     * @spec SPEC-126 Existenzaussagen
     */
    @Test
    fun `die erste verletzte Vorbedingung entscheidet an beiden Operationen`() {
        val missing = UUID(0, 9)
        val invalid = input.copy(objectId = missing, schemaVersion = "fremd")
        val version = query.copy(objectId = missing, schemaVersion = "fremd")
        val blind = allowed.copy(permissions = emptySet())
        ready = false
        checkBoth(ErrorCode.NOT_INITIALIZED, blind.copy(tenantId = null), invalid, version)
        ready = true
        val foreign = TenantId("unknown")
        checkBoth(ErrorCode.TENANT_UNKNOWN, blind.copy(tenantId = foreign.value),
            invalid.copy(tenantId = foreign), version.copy(tenantId = foreign))
        suspended = true
        checkBoth(ErrorCode.TENANT_SUSPENDED, blind, invalid, version)
        suspended = false
        checkBoth(ErrorCode.ACCESS_DENIED, blind, invalid, version)
        checkBoth(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, allowed, invalid, version)
        checkBoth(ErrorCode.OBJECT_NOT_FOUND, allowed, invalid.copy(schemaVersion = null),
            version.copy(schemaVersion = null))
        failed(ErrorCode.ACCESS_DENIED) { runtime.validate(blind, invalid.copy(objectId = null)) }
    }

    /**
     * @spec SPEC-456 Nr. 2 a) gemeinsamer Befund, keine Eindeutigkeit und keine Entscheidung
     * @spec SPEC-461 Nr. 3 b) Reihenfolge
     */
    @Test
    fun `Schema und alle Regeln melden ihre Befunde nebeneinander`() {
        requiredCode = true
        val fresh = input.copy(objectId = null, properties = mapOf("code" to clear))
        assertTrue(runtime.validate(allowed, fresh).valid)
        install(rule("z", deny), rule("a", deny))
        install(rule("b", deny), id = "aaa")
        val result = runtime.validate(allowed, fresh.copy(
            properties = mapOf("score" to clear, "other" to null),
            addRelations = listOf(RelationAddition("peer", first.id), RelationAddition("peer", peer.id),
                RelationAddition("department", first.id)),
        ))
        assertFalse(result.valid)
        assertEquals(emptyList<Any>(), result.decisions)
        assertEquals(listOf(denied("aaa", "b"), denied("pack", "a"), denied("pack", "z")), result.rejections)
        assertEquals(setOf(SchemaViolation("properties.score", "TYPE_MISMATCH"),
            SchemaViolation("properties.other", "UNKNOWN_ATTRIBUTE"),
            SchemaViolation("properties.code", "REQUIRED_ATTRIBUTE_MISSING"),
            SchemaViolation("addRelations[2]", "RELATION_INVALID"),
            SchemaViolation("relations.peer", "RELATION_INVALID")),
            result.schemaViolations.toSet())
    }

    /**
     * @spec SPEC-126 Die Kardinalität verrät die Existenz eines nicht lesbaren Relationsziels nicht
     * @spec SPEC-456 Nr. 2 Zielprüfung mit RELATION_INVALID
     */
    @Test
    fun `ein fehlendes und ein verborgenes neues Ziel ergeben denselben Befund`() {
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.DENY).takeIf { q.action == "object.read" && q.resource.objectId == peer.id } }
        for (target in listOf(peer.id, UUID.randomUUID())) {
            val proposed = input.copy(addRelations = listOf(
                RelationAddition("peer", first.id), RelationAddition("peer", target),
            ))
            val result = runtime.validate(allowed, proposed)
            assertFalse(result.valid)
            assertEquals(listOf(SchemaViolation("addRelations[1]", "RELATION_INVALID")), result.schemaViolations)
        }
    }

    /**
     * @spec SPEC-456 Nr. 2 b) Typbefund, fehlender Wert und Fehler im unabhängigen Argument
     * @spec SPEC-460 Nr. 10 b) kein Kurzschluss
     */
    @Test
    fun `falscher Typ ersetzt weder einen Wert noch den Fehler eines anderen Arguments`() {
        install(rule("first", deny, flag), rule("other", deny))
        val wrong = input.copy(properties = mapOf("blank" to clear))
        val result = runtime.validate(allowed, wrong)
        assertEquals(listOf(SchemaViolation("properties.blank", "TYPE_MISMATCH")), result.schemaViolations)
        assertFalse(result.valid)
        assertEquals(listOf(denied("pack", "other")), result.rejections)
        install(rule("broken", deny, call("and", flag, bad)), id = "zz")
        for (request in listOf(input, wrong)) {
            failed(ErrorCode.EVALUATION_ERROR) { runtime.validate(allowed, request) }
        }
    }

    /**
     * @spec SPEC-456 Nr. 4 und 6 a) und b) alle Leserechte vor der Rechnung, Fehler der Policy und Persistenz
     */
    @Test
    fun `auch ein entfernter gesperrter Wert geht dem Fehler des ersten Ausdrucks vor`() {
        link("peer", first, peer, 1)
        val condition = call("or", bad, call("and", flag, attr("blank", "peer")))
        install(rule("check", deny, condition), rule("decision", decide, condition))
        for (target in listOf(first, peer)) {
            for (outcome in listOf(PolicyDecision.Outcome.HIDE, PolicyDecision.Outcome.DENY)) {
                failure = { q -> PolicyDecision(outcome).takeIf {
                    q.resource.objectId == target.id && q.resource.attributeId == "blank"
                } }
                checkBoth(ErrorCode.ACCESS_DENIED)
            }
        }
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            failure = { q ->
                PolicyDecision(PolicyDecision.Outcome.FAILED, code).takeIf { q.action == "attribute.read" }
            }
            checkBoth(code)
        }
        offline = true
        checkBoth(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    /**
     * @spec SPEC-456 Nr. 6 a) Eingaben neu berechneter Attribute
     */
    @Test
    fun `die Leseberechtigung des Ergebnisses genügt nicht für die Eingabe`() {
        extra = listOf(PropertyDefinition("computed", DataType.BOOLEAN, calculated = true))
        val value = call("and", flag, call("exists", attr("score")))
        install(rule("derived", """{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"computed","value":$value}"""),
            rule("decision", decide, attr("computed")))
        val request = simulate("score" to TypedValue.Integer(1))
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.HIDE).takeIf { q.resource.attributeId == "blank" } }
        failed(ErrorCode.ACCESS_DENIED) { runtime.evaluate(allowed, request) }
        failure = { null }
        assertEquals(listOf("decision"), runtime.evaluate(allowed, request).trace.matchedRuleIds)
    }

    /** @spec SPEC-456 Nr. 4 Auswertungsgrenze je Operation */
    @Test
    fun `beide Operationen nutzen das vorgegebene Schrittbudget`() {
        limits = EngineLimits(maxSteps = 1)
        install(rule("check", deny, flag), rule("decision", decide, flag))
        checkBoth(ErrorCode.EVALUATION_BUDGET_EXCEEDED)
    }

    /**
     * @spec SPEC-456 Nr. 3 aktive, frühere und unbekannte Regel, Reihenfolge und Teilmenge
     * @spec SPEC-029 Entscheidung, Folgeaktion und Korrelation
     * @spec SPEC-461 Nr. 4 und 5 Wirkungen
     */
    @Test
    fun `Paket und Regel wählen die zutreffenden Wirkungen in Paketfolge`() {
        install(rule("old", decide))
        val negative = call("not", flag)
        install(rule("z", decide, flag), rule("a", notify, flag), rule("b", decide, negative),
            rule("c", notify, negative), rule("d", deny), rule("unit", decide, type = "unit"), version = "2")
        install(rule("foreign", decide), id = "second")
        val trace = runtime.evaluate(allowed, query).trace
        assertEquals(listOf("z", "a"), trace.matchedRuleIds)
        assertEquals(listOf(Effect("pack", "z", EffectKind.DECIDE, decision = "YES", explanation = "ok"),
            Effect("pack", "a", EffectKind.REQUEST_ACTION, action = "SEND")), trace.effects)
        assertEquals(query.correlationId, trace.correlationId)
        assertEquals("2", trace.rulePackageVersion)
        assertNotEquals(trace.decisionId, runtime.evaluate(allowed, query).trace.decisionId)
        val earlier = query.copy(rulePackageVersion = "1")
        assertEquals(listOf("old"), runtime.evaluate(allowed, earlier).trace.matchedRuleIds)
        assertEquals(listOf("a"), runtime.evaluate(allowed, query.copy(ruleId = "a")).trace.matchedRuleIds)
        assertTrue(runtime.evaluate(allowed, query.copy(ruleId = "b")).trace.effects.isEmpty())
        for (request in listOf(query.copy(ruleId = "d"), query.copy(ruleId = "unit"), earlier.copy(ruleId = "z"),
            query.copy(ruleId = "old"), query.copy(ruleId = "unknown"))) {
            failed(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(allowed, request) }
            failed(ErrorCode.ACCESS_DENIED) { runtime.evaluate(allowed.copy(permissions = emptySet()), request) }
        }
    }
}
