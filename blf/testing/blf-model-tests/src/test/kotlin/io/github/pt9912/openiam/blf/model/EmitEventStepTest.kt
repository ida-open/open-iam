package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Form und Typ des Schritts `EMIT_EVENT` beim Lesen eines Regelpakets. */
class EmitEventStepTest {

    private fun triggered(fields: String): ByteArray = file(emit("melden")).decodeToString()
        .replace(""""eventType":"ObjectChanged.v2","typeId":"identity"""", fields).toByteArray()

    /**
     * @spec SPEC-005 Nr. 5 b)
     * @spec SPEC-462 Nr. 2 a)
     */
    @Test
    fun `deklarierter Auslöser lässt allein den Typfilter zu und hält ihn in der kanonischen Form`() {
        val event = """"eventType":"Gemeldet.v1""""
        for (type in listOf(null, "identity")) {
            val file = triggered(event + type?.let { ""","typeId":"$it"""" }.orEmpty())
            val read = RulePackageReader.read(file, declarations)
            assertEquals(Trigger("Gemeldet.v1", type, null), read.content.processes.single().trigger)
            val root = JsonReader.read(read.canonical) as Map<*, *>
            val definition = (root["processes"] as List<*>).single() as Map<*, *>
            val expected = mapOf("eventType" to "Gemeldet.v1", "typeId" to type).filterValues { it != null }
            assertEquals(expected, definition["trigger"])
            assertEquals(read.content, RulePackageReader.read(file, null).content)
        }
    }

    /** @spec SPEC-462 Nr. 2 a) */
    @Test
    fun `Fremdtyp und unzulässige Felder scheitern am Auslöser`() {
        val event = """"eventType":"Gemeldet.v1""""
        for ((key, value) in listOf("change" to "CREATED", "relationTypeId" to "chef", "typeId" to "", "typeId" to "a!")) {
            assertEquals("$.processes[0].trigger.$key", rejected(triggered("""$event,"$key":"$value"""")))
        }
        assertEquals("$.processes[0].trigger.eventType", rejected(triggered(""""eventType":"Fremd.v1"""")))
    }

    private val declarations = ProcessDeclarations(emptyList(), listOf(
        EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false),
        EventTypeDeclaration("Gemeldet.v1", declared = true),
    ))

    private fun file(vararg steps: String) = """{"formatVersion":"1","packageId":"p","version":"1",
        "schemaRefs":["identity"],"rules":[],"processes":[{"id":"ablauf",
        "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},"steps":[${steps.joinToString()}]}]}"""
        .toByteArray()

    private fun emit(stepId: String, more: String = "", type: String = """"eventType":"Gemeldet.v1"""") =
        """{"stepId":"$stepId","type":"EMIT_EVENT"${if (type.isEmpty()) "" else ",$type"}$more}"""

    private fun rejected(file: ByteArray, declarations: ProcessDeclarations? = this.declarations): String =
        assertThrows<PackageFormatException> { RulePackageReader.read(file, declarations) }
            .also { assertEquals(true, it.processDefinition, it.path) }.path

    /** @spec SPEC-462 Schritttabelle EMIT_EVENT */
    @Test
    fun `der Schritt wird mit und ohne next als erster und letzter gelesen`() {
        val timer = """{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        val read = RulePackageReader.read(
            file(emit("erster", ""","next":"letzter""""), timer, emit("letzter")), declarations,
        )
        val steps = read.content.processes.single().steps
        assertEquals(Step.EmitEvent("erster", "letzter", "Gemeldet.v1"), steps.first())
        assertEquals(Step.EmitEvent("letzter", null, "Gemeldet.v1"), steps.last())
        val canonical = JsonReader.read(read.canonical) as Map<*, *>
        val process = (canonical["processes"] as List<*>).single() as Map<*, *>
        assertEquals(
            mapOf("stepId" to "letzter", "type" to "EMIT_EVENT", "eventType" to "Gemeldet.v1"),
            (process["steps"] as List<*>).last(),
        )
    }

    /** @spec SPEC-005 Nr. 5 b) */
    @Test
    fun `ein nicht von der Komposition deklarierter Typ ist am Feld eventType abgewiesen`() {
        for (type in listOf("ObjectChanged.v2", "RoleAssignmentChanged.v1", "Unbekannt.v1")) {
            val steps = file(emit("erster"), emit("melden", type = """"eventType":"$type""""))
            assertEquals("$.processes[0].steps[1].eventType", rejected(steps), type)
        }
    }

    /**
     * @spec SPEC-462 Nr. 1 Sprünge
     * @spec SPEC-462 Nr. 8
     */
    @Test
    fun `fehlende, fremde und falsch springende Felder sind mit ihrem Pfad abgewiesen`() {
        val step = "$.processes[0].steps[1]"
        val cases = listOf(
            emit("melden", type = "") to "$step.eventType",
            emit("melden", type = """"eventType":""""") to "$step.eventType",
            emit("melden", ""","payload":{}""") to "$step.payload",
            emit("melden", ""","change":"CREATED"""") to "$step.change",
            emit("melden", ""","next":"melden"""") to step,
            emit("melden", ""","next":"erster"""") to step,
            emit("melden", ""","next":"fehlt"""") to step,
        )
        assertEquals(cases.map { it.second }, cases.map { (second, _) -> rejected(file(emit("erster"), second)) })
    }

    /** @spec SPEC-457 Nr. 3 */
    @Test
    fun `ohne Deklarationen prüft das Lesen allein die Form`() {
        val steps = RulePackageReader.read(file(emit("melden", type = """"eventType":"Unbekannt.v1"""")), null)
            .content.processes.single().steps
        assertEquals(listOf(Step.EmitEvent("melden", null, "Unbekannt.v1")), steps)
        assertEquals("$.processes[0].steps[0].payload", rejected(file(emit("melden", ""","payload":{}""")), null))
        val empty = file(emit("melden", type = """"eventType":"""""))
        assertEquals("$.processes[0].steps[0].eventType", rejected(empty, null))
    }
}
