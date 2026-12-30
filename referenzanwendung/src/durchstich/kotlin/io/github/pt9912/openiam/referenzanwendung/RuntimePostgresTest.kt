package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Effect
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationRemoval
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import java.math.BigDecimal
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class RuntimePostgresTest {
    @BeforeAll
    fun schema(@TempDir work: Path) {
        val db = installDerivedSchema("runtime_read", Referenzschema.registry(ProtectedValuesFixture.registry), work)
        ProtectedValuesFixture.install(db)
    }

    private fun scenario(name: String, run: RuntimeDatabase.(String) -> Unit) {
        val url = createProbeDatabase("runtime_$name", "runtime_read")
        ProtectedValuesFixture(url, "runtime-$name").use { test ->
            RuntimeDatabase(test).use { it.run(url) }
        }
    }

    /**
     * @spec REG-E2E-012
     * @spec LH-FA-12 Happy gemeinsame Regelprüfung am Objekt und in der Simulation
     * @spec SPEC-466 REG-E2E-012 Abweisungen bei Prüfung und Simulation
     * @spec SPEC-456 Nr. 1 bis 3 Befunde und Simulation ohne Änderung des Zustands
     * @spec SPEC-461 Nr. 3 derselbe Validierungskern beim Schreiben
     */
    @Test
    fun `neuer und vorhandener Stand unterliegen denselben Validierungen wie der Befehl`() = scenario("validate") {
        val id = create()
        val changed = mapOf("name" to TypedValue.Text("blocked"))
        val condition = call("eq", attr("name"), """{"op":"literal","type":"TEXT","value":"blocked"}""")
        install(rule("z", reject, condition), rule("a", reject, condition), rule("d", decide, condition), version = "2")
        val before = test.rows()
        val rejected = listOf("a", "z").map { RuleRejection("pack", "2", it, "Refused") }
        val invalid = validation(id, changed)
        for (target in listOf(null, id)) {
            val result = runtime.validate(caller, invalid.copy(objectId = target))
            assertFalse(result.valid)
            assertTrue(result.decisions.isEmpty())
            assertEquals(rejected, result.rejections)
            val valid = if (target == null) test.creation().properties else emptyMap()
            assertTrue(runtime.validate(caller, validation(target, valid)).valid)
        }
        val request = simulation(invalid)
        fails(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(caller, request.copy(simulate = false)) }
        val result = runtime.evaluate(caller, request)
        assertEquals(rejected, result.rejections)
        assertEquals(listOf("d"), result.trace.matchedRuleIds)
        assertEquals(listOf(id), result.affectedObjects.map { it.objectId })
        assertFalse(result.trace.persisted)
        assertEquals(before, test.rows())
        val failure = assertThrows<ValidationRulesRejected> {
            app.commands.update(caller, test.change(id, "name" to "blocked"))
        }
        assertEquals(result.rejections, failure.rejections)
    }

    /**
     * @spec REG-E2E-012
     * @spec LH-FA-12 Happy Auswertung der veröffentlichten Version, Abweisung ohne aktiven Stand
     * @spec SPEC-466 REG-E2E-012 frühere, nie aktivierte und unzulässige Version sowie Regelwahl
     * @spec SPEC-456 Nr. 3 Auswahl im Katalog
     */
    @Test
    fun `die angegebene Version muss einmal aktiv gewesen sein`() = scenario("version") {
        val id = create()
        install(rule("old", decide))
        install(rule("active", decide), version = "2")
        install(rule("future", decide), version = "3", active = false)
        val before = test.rows()
        val earlier = query(id).copy(rulePackageVersion = "1")
        assertEquals(listOf("old"), runtime.evaluate(caller, earlier).trace.matchedRuleIds)
        fails(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) { runtime.evaluate(caller, earlier.copy(rulePackageVersion = "3")) }
        fails(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(caller, earlier.copy(rulePackageVersion = "x/y")) }
        fails(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(caller, query(id).copy(ruleId = "old")) }
        assertEquals(before, test.rows())
    }

    /**
     * @spec REG-E2E-012
     * @spec LH-FA-08 Negative abweichende Schemaversion
     * @spec SPEC-466 REG-E2E-012 Schema der Installation an beiden Aufrufen
     * @spec SPEC-456 Nr. 1 und 2 Typ, Pflichtangabe, Kardinalität, Ziel und Regelbefunde
     */
    @Test
    fun `beide Operationen prüfen die Schemaversion und die Validierung sammelt alle Befunde`() = scenario("schema") {
        val id = create()
        val second = create()
        install(rule("x", reject), rule("w", reject))
        val before = test.rows()
        fails(ErrorCode.UNSUPPORTED_CONTRACT_VERSION) { runtime.evaluate(caller, query(id).copy(schemaVersion = "x")) }
        fails(ErrorCode.UNSUPPORTED_CONTRACT_VERSION) {
            runtime.validate(caller, validation(id).copy(schemaVersion = "x"))
        }
        val missing = validation(null, mapOf("level" to TypedValue.Text("bad"))).copy(addRelations = listOf(
            RelationAddition(link, id), RelationAddition(link, second), RelationAddition(link, UUID.randomUUID())))
        val all = runtime.validate(caller, missing)
        assertEquals(listOf("w", "x"), all.rejections.map { it.ruleId })
        assertEquals(setOf(SchemaViolation("properties.level", "TYPE_MISMATCH"),
            SchemaViolation("properties.name", "REQUIRED_ATTRIBUTE_MISSING"),
            SchemaViolation("addRelations[2]", "RELATION_INVALID"),
            SchemaViolation("relations.$link", "RELATION_INVALID")),
            all.schemaViolations.toSet())
        assertEquals(before, test.rows())
    }

    /**
     * @spec LH-FA-12 Happy veröffentlichte Regel für eine Rollenzuweisung und ihre Folgeaktion
     * @spec LH-QA-07 Gleiche und ungleiche Vorgabe ohne Recht am Altwert
     * @spec SEC-79 geschützter Altwert im Vergleich der Simulation
     * @spec E2E-019
     * @spec SPEC-085 E2E-019 betroffene Berechnungen und leeres Effektjournal
     * @spec LH-QA-11 Erklärung, Reihenfolge und Folgeaktion aus dem Katalog
     * @spec SPEC-029 Entscheidung, Folgeaktion und Korrelation
     * @spec SPEC-456 Nr. 3 b) und 6 lesbare Teilmenge, ohne Recht keine Antwort
     */
    @Test
    fun `die Vorschau nennt allein die lesbaren betroffenen Objekte und löst keine Aktion aus`() = scenario("trace") {
        val source = create()
        val visible = create()
        val hidden = create()
        connect(visible, source)
        connect(hidden, source)
        val expr = attr("name", true)
        val value = """{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"label","value":$expr}"""
        val guard = call("eq", attr("name"), """{"op":"literal","type":"TEXT","value":"editor"}""")
        val role = """{"kind":"DECIDE","decision":"ALLOW","explanation":"editor requested"}"""
        val assign = """{"kind":"REQUEST_ACTION","action":"ASSIGN_EDITOR"}"""
        val other = call("not", guard)
        install(rule("calc", value), rule("z", role, guard), rule("f", follow, other), rule("a", assign, guard),
            rule("d", decide, other))
        install(rule("outside", decide), id = "other")
        val request = simulation(validation(source, mapOf("name" to TypedValue.Text("editor"))))
        val before = test.rows()
        val same = simulation(validation(source, mapOf("name" to TypedValue.Text("probe"))))
        for (blocked in listOf(false, true)) {
            hide = {
                it.action == "attribute.read" && it.resource.objectId == source && it.resource.attributeId == "name" ||
                    blocked && it.action == "object.read" && it.resource.objectId != source
            }
            denied { runtime.evaluate(caller, same) }
            denied { runtime.evaluate(caller, request) }
        }
        hide = { false }
        val unchanged = runtime.evaluate(caller, same)
        assertEquals(listOf(source), unchanged.affectedObjects.map { it.objectId })
        assertFalse(unchanged.restrictedToReadable)
        val result = runtime.evaluate(caller, request)
        assertEquals(setOf(source, visible, hidden), result.affectedObjects.map { it.objectId }.toSet())
        assertFalse(result.restrictedToReadable)
        assertEquals("1", result.trace.rulePackageVersion)
        assertEquals(listOf("z", "a"), result.trace.matchedRuleIds)
        assertEquals(listOf(Effect("pack", "z", EffectKind.DECIDE,
            decision = "ALLOW", explanation = "editor requested"),
            Effect("pack", "a", EffectKind.REQUEST_ACTION, action = "ASSIGN_EDITOR")), result.trace.effects)
        assertEquals(request.correlationId, result.trace.correlationId)
        assertFalse(result.trace.persisted)
        hide = { it.action == "object.read" && it.resource.objectId == hidden }
        val restricted = runtime.evaluate(caller, request)
        assertTrue(restricted.restrictedToReadable)
        assertEquals(setOf(source, visible), restricted.affectedObjects.map { it.objectId }.toSet())
        hide = { it.action == "object.read" && it.resource.objectId == source }
        denied { runtime.evaluate(caller, request) }
        assertEquals(before, test.rows())
        assertTrue(effects.isEmpty())
    }

    /**
     * @spec LH-FA-14 Negative manipuliertes Regelpaket
     * @spec SEC-02 Änderung des gespeicherten Inhalts vor beiden Leseoperationen
     * @spec SPEC-041 i) Integritätsfehler beim erneuten Laden
     * @spec SPEC-456 Nr. 1 genau ein Ereignis mit der Korrelation der Eingabe
     */
    @Test
    fun `ein Integritätsfehler bricht beide Aufrufe mit je einem Ereignis ab`() = scenario("load") { db ->
        val id = create()
        val stand = install(rule("d", decide))
        val v = validation(id)
        val e = query(id)
        runtime.validate(caller, v)
        runtime.evaluate(caller, e)
        DriverManager.getConnection(db).use { admin ->
            admin.createStatement().use { sql ->
                val change = "UPDATE blf_rule_package_receipt SET content = '{}' WHERE package_id = 'pack'"
                assertEquals(1, sql.executeUpdate(change))
            }
        }
        for (correlation in listOf(v.correlationId, e.correlationId)) {
            val seen = audit().size
            fails(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
                if (correlation == v.correlationId) runtime.validate(caller, v) else runtime.evaluate(caller, e)
            }
            val event = audit().drop(seen).single()
            assertEquals("RULE_PACKAGE_CHANGE", event.action)
            assertEquals("REJECTED", event.outcome)
            assertEquals("RULE_PACKAGE_INTEGRITY_FAILED", event.reasonCode)
            assertEquals(correlation, event.correlationId)
            val approval = checkNotNull(event.ruleApproval)
            assertEquals("LOADED", approval.transition.name)
            assertEquals(stand.version to stand.digest, approval.version to approval.digest)
            assertNull(approval.author)
            assertNull(approval.approver)
        }
    }

    /**
     * @spec LH-FA-08 Boundary Korrelationskennung ohne abweichende Festlegung
     * @spec E2E-039
     * @spec SPEC-042 h) unzulässige Korrelation im Kontext oder in der Eingabe ohne Audit oder Ausgabe
     */
    @Test
    fun `ungültige Kennungen erreichen weder das Audit noch die Protokolle`() = scenario("correlation") {
        val id = create()
        install(rule("d", decide))
        val correlation = caller.correlationId
        val samples = listOf(correlation.replace("-", ""), "{$correlation}", "g${correlation.drop(1)}")
        val rows = test.rows()
        val before = audit()
        val output = recordOutputs {
            for (bad in samples) {
                fails(ErrorCode.SCHEMA_VALIDATION_FAILED) {
                    runtime.validate(caller.copy(correlationId = bad), validation(id))
                }
                fails(ErrorCode.SCHEMA_VALIDATION_FAILED) {
                    runtime.evaluate(caller.copy(correlationId = bad), query(id))
                }
                fails(ErrorCode.SCHEMA_VALIDATION_FAILED) {
                    runtime.validate(caller, validation(id).copy(correlationId = bad))
                }
                fails(ErrorCode.SCHEMA_VALIDATION_FAILED) {
                    runtime.evaluate(caller, query(id).copy(correlationId = bad))
                }
            }
        }
        assertEquals(rows, test.rows())
        assertEquals(before, audit())
        val logs = output + test.capturedSignals() + test.logs.map { it.toString() }
        assertTrue(logs.none { line -> samples.any { it in line } })
    }

    /**
     * @spec LH-FA-12 Happy Simulation ohne Änderung der produktiven Daten
     * @spec REG-E2E-012 Simulation mit Änderung
     * @spec SPEC-456 Nr. 3 b) Werte aller Datentypen einschließlich Listen und Entfernen einer Property
     * @spec SPEC-001 gültige Sprachen für die Änderung
     */
    @Test
    fun `der gedachte Stand führt alle Werte und seine Relation nur im Aufruf`() = scenario("change") {
        val id = create("code" to TypedValue.Text("before"))
        val target = create()
        val properties = mapOf(
            "code" to null, "level" to TypedValue.Integer(17L), "flag" to TypedValue.Bool(true),
            "date" to ObjectValue.Date(LocalDate.EPOCH), "stamp" to ObjectValue.DateTime(Instant.EPOCH),
            "amount" to ObjectValue.Decimal(BigDecimal("1.12")), "notes" to ObjectValue.TextList(listOf("test")),
            "numbers" to ObjectValue.IntegerList(listOf(3L)), "uid" to TypedValue.Text(id.toString()),
            "amounts" to ObjectValue.DecimalList(listOf(BigDecimal("3.40"))), "status" to TypedValue.Text("OPEN"),
        )
        val rules = properties.keys.map { name ->
            rule(name, decide, call(if (name == "code") "isNull" else "exists", attr(name)))
        }
        install(*rules.toTypedArray(), rule("linked", follow, call("exists", attr("name", true))))
        val before = test.rows()
        val change = validation(id, properties).copy(addRelations = listOf(RelationAddition(link, target)))
        val request = simulation(change)
        val result = runtime.evaluate(caller, request)
        assertFalse(result.trace.persisted)
        assertEquals(properties.keys.toList() + "linked", result.trace.matchedRuleIds)
        assertTrue(runtime.evaluate(caller, request.copy(change = null)).trace.effects.isEmpty())
        val masked = PseudonymizedValue("D1.k." + "A".repeat(43))
        for (invalid in listOf("unknown" to null, "label" to null, "level" to TypedValue.Bool(true),
            "nick" to masked, "name" to UndeterminedValue)) {
            fails(ErrorCode.SCHEMA_VALIDATION_FAILED) {
                runtime.evaluate(caller, simulation(validation(id, mapOf(invalid))))
            }
        }
        assertEquals(before, test.rows())
    }

    /**
     * @spec LH-FA-12 Happy Simulation mit den Leserechten und Verweigerung bei verborgenem Wert
     * @spec SEC-79 a) gleiche Abweisung für beide Vorgaben und gespeicherte Werte
     * @spec SPEC-456 Nr. 6 a) und b) auch die Eingabe des neu berechneten Werts
     * @spec LH-QA-07 Keine Aussage über ein verborgenes Attribut
     */
    @Test
    fun `gleiche und verschiedene Werte geben keine Auskunft über das verborgene Attribut`() = scenario("hidden") {
        val same = create("code" to TypedValue.Text("probe"))
        val other = create("code" to TypedValue.Text("other"))
        val condition = call("eq", attr("name"), attr("code"))
        install(rule("refuse", reject, condition), rule("decide", decide, condition))
        for ((id, equal) in listOf(same to true, other to false)) {
            val value = TypedValue.Text(if (equal) "probe" else "other")
            val input = validation(same, mapOf("code" to value))
            hide = { it.action == "attribute.read" && it.resource.attributeId == "name" }
            denied { runtime.validate(caller, input) }
            denied { runtime.evaluate(caller, simulation(input)) }
            denied { runtime.evaluate(caller, query(id)) }
            hide = { false }
            assertEquals(equal, runtime.validate(caller, input).rejections.isNotEmpty())
            assertEquals(equal, runtime.evaluate(caller, simulation(input)).trace.effects.isNotEmpty())
            assertEquals(equal, runtime.evaluate(caller, query(id)).trace.effects.isNotEmpty())
        }
        val expr = call("concat", attr("name"), attr("name", true))
        val calc = """{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"label","value":$expr}"""
        connect(other, same)
        install(rule("label", calc), rule("derived", decide, call("exists", attr("label"))), version = "2")
        val simulated = simulation(validation(other, mapOf("name" to TypedValue.Text("changed"))))
        hide = { it.resource.objectId == same && it.resource.attributeId == "name" }
        denied { runtime.evaluate(caller, simulated) }
        hide = { false }
        assertEquals(listOf("derived"), runtime.evaluate(caller, simulated).trace.matchedRuleIds)
    }

    /**
     * @spec LH-FA-12 Happy Leserecht an allen erreichten Eingaben bei der Simulation
     * @spec LH-QA-07 Keine Aussage über ein gesperrtes Pfadziel
     * @spec SEC-79 b) gespeicherter und umgehängter Pfad
     * @spec SPEC-456 Nr. 6 a) alle Leserechte am geplanten Stand
     */
    @Test
    fun `auch der neu erreichte Wert verlangt sein Leserecht`() = scenario("paths") {
        val source = create()
        val target = create()
        val other = create("name" to TypedValue.Text("changed"))
        val edge = connect(source, target)
        val same = call("eq", attr("name"), attr("name", true))
        install(rule("pair", reject, same), rule("equal", decide, same))
        val before = validation(source)
        val after = before.copy(removeRelations = listOf(RelationRemoval(link, edge)),
            addRelations = listOf(RelationAddition(link, other)))
        for ((input, hidden) in listOf(before to target, after to other)) {
            hide = { it.resource.objectId == hidden && it.action == "object.read" }
            denied { runtime.validate(caller, input) }
            denied { runtime.evaluate(caller, simulation(input)) }
            if (input == before) denied { runtime.evaluate(caller, query(source)) }
            hide = { false }
            assertEquals(listOf("equal"), runtime.evaluate(caller, query(source)).trace.matchedRuleIds)
            assertEquals(input == before, runtime.validate(caller, input).rejections.isNotEmpty())
            assertEquals(input == before, runtime.evaluate(caller, simulation(input)).trace.effects.isNotEmpty())
        }
    }

    /**
     * @spec SEC-79 c) Recht und Audit bei gleichem und ungleichem Vorschlag
     * @spec LH-FA-33 Boundary Vergleich ohne Tresoreintrag, Abweisung ohne pseudonym.query
     * @spec SPEC-238 Nr. 3 e) Protokollierung vor der Antwort, Ausfall der Ablage
     * @spec SPEC-456 Nr. 6 c) am vorgegebenen Wert je eine Gleichheitsabfrage
     */
    @Test
    fun `die Gleichheitsabfrage verlangt das Recht und ein festgeschriebenes Ereignis`() = scenario("forms") {
        val source = create("nick" to TypedValue.Text("different"))
        val peer = create("nick" to TypedValue.Text("name"))
        connect(source, peer)
        val same = call("eq", attr("nick"), attr("nick", true))
        val token = call("eq", attr("pin"), attr("pin"))
        install(rule("same", reject, same), rule("yes", decide, same), rule("pair", reject, token),
            rule("token", follow, token))
        val before = test.rows().filterKeys { "audit" !in it }
        for (value in listOf("name", "other")) {
            val input = validation(source, mapOf("nick" to TypedValue.Text(value)))
            hide = { it.action == "pseudonym.query" }
            var count = test.searchAudit().size
            denied { runtime.validate(caller, input) }
            assertEquals("REJECTED ACCESS_DENIED", test.searchAudit().drop(count++).single())
            denied { runtime.evaluate(caller, simulation(input)) }
            assertEquals("REJECTED ACCESS_DENIED", test.searchAudit().drop(count++).single())
            runtime.evaluate(caller, query(source))
            assertEquals(count, test.searchAudit().size)
            hide = { false }
            assertEquals(value == "name", runtime.validate(caller, input).rejections.any { it.ruleId == "same" })
            assertEquals("EXECUTED", test.searchAudit().drop(count++).single())
            val trace = runtime.evaluate(caller, simulation(input)).trace
            assertEquals(value == "name", "yes" in trace.matchedRuleIds)
            assertEquals("EXECUTED", test.searchAudit().drop(count).single())
        }
        val proposed = validation(source, mapOf("pin" to TypedValue.Text("new")))
        assertTrue(runtime.validate(caller, proposed).rejections.any { it.ruleId == "pair" })
        assertTrue("token" in runtime.evaluate(caller, simulation(proposed)).trace.matchedRuleIds)
        assertEquals(before, test.rows().filterKeys { "audit" !in it })
        val events = audit()
        test.observed({ _, sql ->
            if ("INSERT INTO blf_audit " in sql) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        }) {
            fails(ErrorCode.PERSISTENCE_UNAVAILABLE) { runtime.validate(caller, proposed) }
            fails(ErrorCode.PERSISTENCE_UNAVAILABLE) { runtime.evaluate(caller, simulation(proposed)) }
        }
        assertEquals(events, audit())
    }
}
