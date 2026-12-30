package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ErrorCode
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class ProcessCommandAuditTest : ProcessValidationFixture() {
    init {
        decisions = listOf(
            AuditEvaluation("paket", "1.2.0", UUID(0, 98), listOf("vorher")),
            AuditEvaluation("paket", "1.2.0", UUID(0, 99), emptyList()),
        )
    }

    /**
     * @spec SPEC-401 Nr. 3 a) jedes Ereignis der Objekt- und Relationsbefehle
     * @spec SPEC-123 Ausgewertete Regeln a), b) Reihenfolge zwischen Validierungen und Modell
     */
    @Test
    fun `jeder Befehl nennt die Regelschritte auch an beiden Ereignissen eines Wechsels`() {
        val stored = seed("article", 1, "blank" to yes())
        val old = seed("unit", 2)
        val new = seed("unit", 3)
        activate("check", "1", attr("blank"))
        activate("paket", "1.1.0", attr("blank"))
        applied(create("blank" to no()))
        applied(update(stored, "blank" to no()))
        applied(relate("department", stored, old))
        applied(replace("department", stored, old, new))
        applied(unrelate("department", stored, new))

        assertEquals(listOf("OBJECT_CREATE", "OBJECT_UPDATE", "RELATION_CREATE", "RELATION_DELETE",
            "RELATION_CREATE", "RELATION_DELETE"), state.audit.map { it.action })
        val expected = listOf(entry("check"), entry("paket", version = "1.1.0")) + decisions + POLICY
        for (event in state.audit) assertEvent(event, event.action, null, expected)
    }

    /**
     * Zwei Aufrufe je Abweisung am Handler. Die Wiederholungsentscheidung trifft der Prozesskern.
     *
     * @spec SPEC-123 Ausgewertete Regeln c)
     * @spec SPEC-401 Nr. 3 a), e) Regelschritte an der Abweisung
     */
    @Test
    fun `auch die Abweisungen durch Validierung und eigenen Vorteil nennen beide Regelschritte`() {
        val stored = seed("article", 1, "blank" to no())
        val command = update(stored, "blank" to yes())
        activate("check", "1", attr("blank"))
        for (reason in listOf(ErrorCode.VALIDATION_RULE_REJECTED, ErrorCode.OWN_ADVANTAGE_REJECTED)) {
            if (reason == ErrorCode.OWN_ADVANTAGE_REJECTED) beneficiary = P
            repeat(2) {
                val event = checkNotNull(rejected(command, reason).event)
                assertEquals("REJECTED", event.outcome)
                assertEquals(reason.name, event.reasonCode)
                assertEquals(decisions, event.evaluations.orEmpty().filter { it.packageId == "paket" })
            }
        }
    }
}
