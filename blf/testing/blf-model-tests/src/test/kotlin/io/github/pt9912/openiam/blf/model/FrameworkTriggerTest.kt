package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.function.Executable

class FrameworkTriggerTest {
    private val types = mapOf(
        "IdentityLifecycleChanged.v1" to "identity", "RoleChanged.v1" to "role",
        "AccessRequestChanged.v1" to "identity", "SodConflictDetected.v1" to "identity",
        "DeputyshipChanged.v1" to "identity", "AccessOfferChanged.v1" to "access_offer",
        "AccessGrantChanged.v1" to "identity", "ServiceIdentityResponsibilityLost.v1" to "identity",
        "RecertificationCampaignChanged.v1" to null, "RecertificationEscalated.v1" to null, "SourceRunHeld.v1" to null,
    )

    private fun bound(type: String) = ProcessDeclarations(emptyList(), listOf(EventTypeDeclaration(type, false)))

    private fun read(
        type: String, extra: String = "", waitFor: String = type, declarations: ProcessDeclarations = bound(type),
    ) = RulePackageReader.read(
        """{"formatVersion":"1","packageId":"p","version":"1","processes":[{"id":"lauf",
          "trigger":{"eventType":"$type"$extra},"steps":[
          {"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$waitFor","timeoutSeconds":"60"}]}]}"""
            .toByteArray(), declarations,
    ).content.processes.single()

    private fun invalid(path: String, attempt: () -> Unit) {
        val failure = assertThrows<PackageFormatException> { attempt() }
        assertEquals(true, failure.processDefinition)
        assertEquals("$.processes[0].$path", failure.path)
    }

    /**
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-462 Nr. 2 a)
     * @spec SPEC-005 Nr. 5 b)
     */
    @Test
    fun `Auslöser und Warten mit Erzeuger lesen die Tabellenzeile`() = assertAll(types.map { (type, subject) ->
        Executable {
            val process = read(type)
            assertEquals(Trigger(type, subject, null, implicitType = subject != null), process.trigger, type)
            assertEquals(type, (process.steps.single() as Step.WaitForEvent).eventType)
            if (subject != null) {
                val explicit = read(type, ""","typeId":"$subject"""")
                assertEquals(Trigger(type, subject, null), explicit.trigger, type)
            }
        }
    })

    /**
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-005 Nr. 5 b)
     */
    @Test
    fun `ohne Erzeuger scheitern Auslöser und Warten jeweils am Ereignistyp`() = assertAll(types.keys.map { type ->
        Executable {
            invalid("trigger.eventType") { read(type, declarations = ProcessDeclarations(emptyList())) }
            invalid("steps[0].eventType") { read("RelationChanged.v2", waitFor = type) }
        }
    })

    /** @spec SPEC-462 Nr. 2 a) */
    @Test
    fun `ein fremder Typ, eine Änderung und eine Relationsart sind unzulässig`() = assertAll(types.keys.flatMap { type ->
        mapOf("typeId" to "fremd", "change" to "CREATED", "relationTypeId" to "member_of").map { (key, value) ->
            Executable { invalid("trigger.$key") { read(type, ""","$key":"$value"""") } }
        }
    })
}
