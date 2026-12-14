package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class CommandRecordJsonTest {
    /** @spec SPEC-443 Nr. 4 und Nr. 8 */
    @Test
    fun `Fragen behalten Reihenfolge und Ressourcenkennungen`() {
        val questions = listOf(
            Question("object.update", Resource(ResourceKind.OBJECT, "device", UUID(0, 1),
                attributeId = "name", explicit = true, relationTypeId = "assignment", targetId = UUID(0, 2))),
            Question("assignment.update", Resource(ResourceKind.RECORD, null,
                recordKind = RecordKind.ASSIGNMENT, recordId = "assignment/with\"quote")),
            Question("tenant.read", Resource(ResourceKind.TENANT, null)),
        )
        assertEquals(questions, CommandRecordJson.readQuestions(CommandRecordJson.questions(questions)))
    }

    /**
     * Der Fall prüft die Abweisung eines vorgeschlagenen Attributwerts. Die Ausnahme `IllegalArgumentException` gilt
     * so im Code; die Stelle sagt, dass `resource` allein Kennungen führt.
     *
     * @spec SPEC-443 Nr. 8
     */
    @Test
    fun `gespeicherte Fragen weisen vorgeschlagene Attributwerte ab`() {
        val question = Question("object.create", Resource(ResourceKind.NEW, "device",
            proposed = mapOf("name" to TypedValue.Text("vorgeschlagen"))))
        assertThrows(IllegalArgumentException::class.java) { CommandRecordJson.questions(listOf(question)) }
    }
}
