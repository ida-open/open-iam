package io.github.pt9912.openiam.referenzanwendung

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der Kern und der verteilte Lauf teilen sich die Beschreibung des Nachholens. */
class CatchupScenarioTest {
    /** @spec SPEC-083 Die Schrittfolge von E2E-042 bindet Auslöser und Aktionen vor der Ausführung. */
    @Test
    fun `Pause vor beiden Eingaben und genau eine Wiederaufnahme sind verbindlich`() {
        val steps = (scenario["steps"] as List<*>).map { it as ScenarioFields }
        val variants = CatchupSteps(steps).cases.map { it.command["operation"] to it.purge }
        assertEquals(
            listOf("update" to false, "update" to true, "deleteRelation" to false, "deleteRelation" to true),
            variants,
        )
        val beforePause = steps.slice(1..2) + steps.first() + steps.drop(3)
        assertThrows<IllegalArgumentException> { CatchupSteps(beforePause) }
        assertThrows<IllegalArgumentException> { CatchupSteps(steps + listOf(steps.last())) }
    }

    private val schema = CatchupScenario.read("scenario.schema")
    private val scenario = CatchupScenario.load()

    /** @spec SPEC-083 Pflichtfelder und Aktionen des Szenarios E2E-042 */
    @Test
    fun `Pflichtfelder und Aktionen entsprechen dem Vertrag`() {
        assertEquals(
            setOf("schemaVersion", "scenarioId", "requirementIds", "runtimeScope", "setup", "steps", "expected",
                "timeoutMs", "evidence"),
            schema["required"].asSet(),
        )
        val properties = schema.fields("properties")
        assertEquals(
            setOf("objectState", "decisionTrace", "processState", "audit", "outbox", "snapshotVersion", "externalEffects"),
            properties.fields("expected")["required"].asSet(),
        )
        val steps = properties.fields("steps").fields("items")["oneOf"] as List<*>
        val faults = steps.map { (it as ScenarioFields).fields("properties") }.single { "fault" in it }
        val actions = (faults.fields("fault")["oneOf"] as List<*>).associate {
            val action = it as ScenarioFields
            val key = action["required"].asSet().single() as String
            key to action.fields("properties").fields(key)["required"].asSet().single()
        }
        assertEquals(CatchupScenario.actions, actions)
        assertEquals("E2E-042", scenario["scenarioId"])
    }

    /** @spec SPEC-083 Fehlende Pflicht, unbegründete Ausnahme, fremde Felder und fremde Aktionen */
    @Test
    fun `ungültige Szenarien scheitern vor dem Lauf`() {
        val fields = scenario.entries.associate { it.key as String to it.value }
        val expected = fields.fields("expected").entries.associate { it.key as String to it.value }
        val badSteps = listOf(mapOf("fault" to mapOf("SKIP" to mapOf("role" to "recalculation"))))
        listOf(
            fields - "steps",
            fields + ("expected" to expected + ("externalEffects" to mapOf("notApplicable" to " "))),
            fields + ("expected" to expected + ("unknown" to 1)),
            fields + ("steps" to badSteps),
        ).forEach { invalid ->
            assertThrows<IllegalArgumentException> { CatchupScenario.validate(schema, invalid) }
        }
    }

    private fun Any?.asSet() = (this as List<*>).toSet()
}
