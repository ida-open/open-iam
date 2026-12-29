package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.Trigger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Kanten über deklarierte Ereignisse bewahren den Objekttyp über die gesamte Kette. */
class DeclaredEventCyclesTest {
    private fun edge(from: String, to: String, filter: String? = null) =
        ProcessDefinition(from, Trigger(from, filter, null), listOf(Step.EmitEvent("melden", null, to)), null, null)

    /** @spec SPEC-005 Nr. 5 d) */
    @Test
    fun `Objektänderungen durch Befehle zweier Prozesse schließen keinen Kreis deklarierter Ereignisse`() {
        fun writer(name: String, field: String) = ProcessDefinition(
            name, Trigger("ObjectChanged.v2", "ticket", "UPDATED"),
            listOf(Step.ApplyCommand("schreiben", null, "UPDATE_OBJECT", mapOf(
                "typeId" to Expr.Literal(AttributeType.TEXT, TypedValue.Text("ticket")),
                "objectId" to Expr.Attr(Expr.Attr.ID),
                "properties.$field" to Expr.Attr("eingabe"),
            ))), null, null,
        )
        DeclaredEventCycles.check(pack(writer("links", "status")), listOf(pack(writer("rechts", "name"))))
    }

    private fun pack(vararg definitions: ProcessDefinition) =
        RulePackage("paket", "1", emptyMap(), emptyList(), emptyList(), definitions.toList())

    private fun rejects(candidate: RulePackage, vararg active: RulePackage) {
        val problem = assertThrows<BlfException> { DeclaredEventCycles.check(candidate, active.toList()) }
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, problem.code)
        assertTrue(problem.message.orEmpty().contains("$.processes[0].steps[0].eventType"))
    }

    /** @spec SPEC-005 Nr. 5 d) */
    @Test
    fun `Warten auf B löst keinen Beginn durch B aus`() {
        val wait = Step.WaitForEvent("warten", null, "B", null, 60)
        val process = ProcessDefinition("wartend", Trigger("ObjectChanged.v2", "ticket", null),
            listOf(wait, Step.EmitEvent("melden", null, "A")), null, null)
        DeclaredEventCycles.check(pack(process), listOf(pack(edge("A", "B", "ticket"))))
    }

    /** @spec SPEC-005 Nr. 5 d) */
    @Test
    fun `Selbstkante und Kreis im selben Paket sind schon bei der Übergabe ungültig`() {
        rejects(pack(edge("A", "A")))
        rejects(pack(edge("A", "B"), edge("B", "A")))
    }

    /** @spec SPEC-005 Nr. 5 d) */
    @Test
    fun `das neue Paket liefert den Fehlerpfad, offene Filter erhalten den Typ der Kette`() {
        val first = pack(edge("A", "B", "ticket"))
        val second = pack(edge("B", "C"))
        rejects(pack(edge("B", "A", "ticket")), first)
        rejects(pack(edge("B", "A")), first)
        rejects(pack(edge("C", "A")), first, second)
        rejects(pack(edge("C", "A", "ticket")), first, second)
        rejects(pack(edge("C", "A")), pack(edge("A", "B")), second)
        DeclaredEventCycles.check(pack(edge("C", "A")), listOf(second))
    }

    /** @spec SPEC-005 Nr. 5 d) */
    @Test
    fun `ein Dreierkreis mit drei festen gleichen Filtern wird abgewiesen`() {
        val first = pack(edge("A", "B", "ticket"))
        rejects(pack(edge("C", "A", "ticket")), first, pack(edge("B", "C", "ticket")))
    }

    /** @spec SPEC-005 Nr. 5 d) */
    @Test
    fun `getrennte Objekttypen erlauben beide Richtungen auch hinter einem offenen Filter`() {
        val first = pack(edge("A", "B", "ticket"))
        val second = pack(edge("B", "C"))
        DeclaredEventCycles.check(pack(edge("B", "A", "identity")), listOf(first))
        DeclaredEventCycles.check(pack(edge("C", "A", "identity")), listOf(first, second))
    }
}
