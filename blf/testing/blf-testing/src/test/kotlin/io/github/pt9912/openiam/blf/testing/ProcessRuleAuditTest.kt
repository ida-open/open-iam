package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Condition
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Kind
import io.github.pt9912.openiam.blf.testing.ProcessValidationKernelWorld.Trigger
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

internal class ProcessRuleAuditTest {
    private fun ProcessValidationKernelWorld.entries() = results().map { result ->
        val id = UUID.fromString(result["decisionId"] as String)
        AuditEvaluation("pflege", "1", id, if (result["matched"] == true) listOf("send") else emptyList())
    }

    private fun ProcessValidationKernelWorld.checkCommand(expected: String, candidate: String? = null) {
        assertEquals("danach", advance().step)
        assertEquals(expected, effect())
        val entries = entries()
        assertEquals(listOf("zuerst", "auch"), results().map { it["stepId"] })
        assertEquals(listOf(true, false), results().map { it["matched"] })
        assertEquals(setOf(candidate), results().map { (it["processBasis"] as Map<*, *>?)?.get("candidate") }.toSet())
        assertNotEquals(entries.first().decisionId, entries.last().decisionId)
        val event = events().single()
        assertEquals(entries.last().decisionId, event.decisionId)
        assertEquals(entries, event.evaluations.orEmpty().filter { it.packageId == "pflege" })
        assertEquals("COMPLETED", advance().status)
        assertEquals("danach", results().last()["stepId"])
        assertEquals(entries, events().single().evaluations.orEmpty().filter { it.packageId == "pflege" })
    }

    /**
     * @spec SPEC-461 Nr. 1 und 4 Fehlender Wert und fehlende Bedingung
     * @spec SPEC-462 Nr. 3 Treffer und Verzweigung
     * @spec SPEC-457 Nr. 1 keine Fachschreibung
     * @spec SPEC-401 Nr. 3 a) der Befehl ohne Standwahl übernimmt die Resultate der Instanz
     */
    @Test
    fun `die angeforderte Aktion bestimmt den Weg und schreibt selbst nichts`() {
        for ((condition, value, match) in listOf(
            Triple(Condition.NAME, "ja", true), Triple(Condition.NAME, "nein", false),
            Triple(Condition.MISSING, "ja", false), Triple(Condition.ALWAYS, "nein", true),
        )) for (kind in Kind.entries) {
            val world = ProcessValidationKernelWorld(kind, trigger = Trigger.RELATION, action = condition)
            world.order(value)
            val before = world.snapshot()
            assertEquals("auch", world.advance().step)
            assertEquals(match, world.results().single()["matched"])
            val decision = world.entries().single()
            assertEquals(if (match) "setzen" else "zusatz", world.advance().step)
            assertEquals(decision, world.entries().first())
            assertEquals(before, world.snapshot())
            if (match) world.checkCommand(value)
        }
    }

    /**
     * @spec SPEC-401 Nr. 3 a) und Nr. 4 d) Entscheidung aus N oder aus O nach eigenem Vorteil
     * @spec SPEC-123 Ausgewertete Regeln a), b) nur der gewählte Kandidat
     * @spec SPEC-456 Nr. 5 a) Kandidat der festgehaltenen Entscheidung
     */
    @Test
    fun `die Entscheidung des wirksamen Kandidaten steht an der Instanz und am Befehl`() {
        for (kind in Kind.entries) for (fallback in listOf(false, true)) {
            val world = ProcessValidationKernelWorld(kind, action = Condition.NAME)
            world.judge = { value, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { fallback && value == "neu" } }
            world.order("alt", "neu")
            assertEquals("auch", world.advance().step)
            assertEquals("setzen", world.advance().step)
            val before = world.entries()
            if (fallback) world.checkCommand("alt", "O") else world.checkCommand("neu", "N")
            assertNotEquals(before, world.entries().take(2))
        }
    }

    /**
     * @spec SPEC-401 Nr. 3 a) und Nr. 4 e) Wechsel des Wegs vor der Wirkung
     * @spec SPEC-123 Ausgewertete Regeln a) der verlassene Zweig fehlt
     */
    @Test
    fun `beim Wegwechsel entfaellt die Regel des verlassenen Zweigs`() {
        val world = ProcessValidationKernelWorld(Kind.OBJECT, action = Condition.NAME)
        world.order("nein")
        assertEquals("auch", world.advance().step)
        assertEquals("zusatz", world.advance().step)
        assertEquals("setzen", world.advance().step)
        assertEquals("zusatz", world.results().last()["stepId"])
        world.reorder("neu")
        assertEquals("setzen", world.advance().step)
        assertEquals(emptyList<Any>(), world.events())
        world.checkCommand("neu", "N")
    }

    /**
     * @spec SPEC-401 Nr. 3 e) (3) Wiederholung nur bei Validierung, unmittelbares Ende bei eigenem Vorteil
     * @spec SPEC-123 Ausgewertete Regeln c) jeder Versuch nennt die Regelschritte
     */
    @Test
    fun `jede Abweisung nennt die beiden vorangehenden Entscheidungen`() {
        for (own in listOf(false, true)) {
            val world = ProcessValidationKernelWorld(Kind.OBJECT, Kind.OBJECT.writes("ja"), maxAttempts = 2,
                trigger = Trigger.RELATION, action = Condition.NAME)
            if (own) world.judge = { _, _ -> ErrorCode.OWN_ADVANTAGE_REJECTED }
            world.order("ja")
            assertEquals("auch", world.advance().step)
            assertEquals("setzen", world.advance().step)
            val entries = world.entries()
            if (!own) assertEquals(1L, world.advance().attempts)
            assertEquals("FAILED", world.advance().status)
            assertEquals(if (own) 1 else 2, world.events().size)
            for (event in world.events()) {
                assertEquals("REJECTED", event.outcome)
                assertEquals(if (own) "OWN_ADVANTAGE_REJECTED" else "VALIDATION_RULE_REJECTED", event.reasonCode)
                assertEquals(entries, event.evaluations.orEmpty().filter { it.packageId == "pflege" })
            }
        }
    }
}
