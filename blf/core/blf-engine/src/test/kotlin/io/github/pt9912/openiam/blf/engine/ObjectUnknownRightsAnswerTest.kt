package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Der Rechtevergleich weist mit `ACCESS_DENIED` ab, einem Code, den sein Vertrag nicht nennt: an den Objektbefehlen des
 * Ports und des Prozesses, ohne und mit gemeldeten Auswertungen.
 *
 * @spec SPEC-388 Nr. 1 a) unbekannter Code wirkt wie POLICY_UNAVAILABLE
 * @spec SPEC-123 Ausgewertete Regeln a) und c) gemeldete Stände im Ereignis der Abweisung
 */
internal class ObjectUnknownRightsAnswerTest : ObjectCommandsFixture() {
    private val level = mapOf("level" to TypedValue.Integer(5))

    /** Weder Fachstand noch Outbox, Aufzeichnung oder Mitschreiben ändern sich. */
    @Test
    fun `Anlegen und Aendern am Port enden mit POLICY_UNAVAILABLE ohne Wirkung`() {
        val port = component(counters = PortCounter)
        val caller = portCaller(tenant)
        val calls = mapOf<String, () -> Any>(
            "OBJECT_CREATE" to { port.create(caller, ObjectCreation("anlegen", "note", level)) },
            "OBJECT_UPDATE" to { port.update(caller, ObjectUpdate("aendern", "note", stored.id, 1, level)) },
        )
        for ((action, call) in calls) for (reported in REPORTED_WITH_UNKNOWN) {
            val label = "$action $reported"
            rightsAnswer = RightsCheck.Reject(ErrorCode.ACCESS_DENIED, reported)
            val before = state.snapshot()
            assertUnavailableAtPort(label, call)
            assertEquals(before.objects, state.objects, label)
            assertEquals(before.history, state.history, label)
            assertEquals(before.outbox, state.outbox, label)
            assertEquals(before.commands, state.commands, label)
            assertEquals(emptyList<MutationChange>(), participated, label)
            val event = state.audit.drop(before.audit.size).single()
            assertReported(event, action, reported, label)
            assertEquals(AuditRightsChange(listOf("level"), emptyList()), event.rightsChange, label)
        }
        assertEquals(4, checked.size)
    }

    /** Der Prozessbefehl weist mit dem Ereignis ab, das der Prozesskern in jedem Durchlauf erfasst. */
    @Test
    fun `die Objektbefehle eines Prozesses weisen mit POLICY_UNAVAILABLE und den gemeldeten Auswertungen ab`() {
        val value = "level" to TypedValue.Integer(5)
        val commands = listOf(Triple(CREATE, create(value), "OBJECT_CREATE"),
            Triple(UPDATE, update(value), "OBJECT_UPDATE"))
        for ((command, fields, action) in commands) for (reported in REPORTED_WITH_UNKNOWN) {
            rightsAnswer = RightsCheck.Reject(ErrorCode.ACCESS_DENIED, reported)
            val outbox = state.outbox.toList()
            val rejection = rejected(command, fields)
            assertEquals(listOf("POLICY_UNAVAILABLE", "POLICY_UNAVAILABLE", null),
                listOf(rejection.reasonCode, rejection.message, rejection.cause), "$command $reported")
            assertProcessEvent(rejection.event, action, "REJECTED", "POLICY_UNAVAILABLE")
            assertReported(rejection.event, action, reported, "$command $reported")
            assertEquals(outbox, state.outbox)
        }
        assertEquals(emptyList<MutationChange>(), participated)
        assertEquals(4, checked.size)
    }
}
