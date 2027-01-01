package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RightsCheck
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Der Rechtevergleich weist mit `ACCESS_DENIED` ab, einem Code, den sein Vertrag nicht nennt: beim Löschen eines
 * Objekts, an den Relationsbefehlen des Ports und des Prozesses, ohne und mit gemeldeten Auswertungen.
 *
 * @spec SPEC-388 Nr. 1 a) unbekannter Code wirkt wie POLICY_UNAVAILABLE
 * @spec SPEC-123 Ausgewertete Regeln a) und c) gemeldete Stände im Ereignis der Abweisung
 */
internal class RelationUnknownRightsAnswerTest : RelationCommandsFixture() {
    private val linked = relation(LINK, n.id, p.id, UUID(0, 11))

    /** Weder Fachstand noch Outbox, Aufzeichnung oder Mitschreiben ändern sich. */
    @Test
    fun `Loeschen und Relationsbefehle am Port enden mit POLICY_UNAVAILABLE ohne Wirkung`() {
        val port = component(counters = PortCounter)
        val caller = portCaller(tenant)
        val calls = mapOf<String, () -> Any>(
            "OBJECT_DELETE" to { port.delete(caller, ObjectDeletion("loeschen", "note", n.id, 1)) },
            "RELATION_CREATE" to { port.createRelation(caller, RelationCreation("anlegen", LINK, n.id, q.id)) },
            "RELATION_DELETE" to {
                port.deleteRelation(caller, RelationDeletion("entfernen", LINK, linked.relationId, 1))
            },
        )
        for ((action, call) in calls) for (reported in REPORTED_WITH_UNKNOWN) {
            val label = "$action $reported"
            rightsAnswer = RightsCheck.Reject(ErrorCode.ACCESS_DENIED, reported)
            val before = state.snapshot()
            assertUnavailableAtPort(label, call)
            assertEquals(before.objects, state.objects, label)
            assertEquals(mapOf(linked.relationId to linked), relationRows, label)
            assertEquals(before.outbox, state.outbox, label)
            assertEquals(before.commands, state.commands, label)
            assertEquals(emptyList<MutationChange>(), participated, label)
            val event = state.audit.drop(before.audit.size).single()
            assertReported(event, action, reported, label)
            assertEquals(AuditRightsChange(emptyList(), listOf(LINK)), event.rightsChange, label)
        }
        assertEquals(6, checked.size)
    }

    /** Der Prozessbefehl weist mit dem Ereignis ab, das der Prozesskern in jedem Durchlauf erfasst. */
    @Test
    fun `die Relationsbefehle eines Prozesses weisen mit POLICY_UNAVAILABLE und den gemeldeten Auswertungen ab`() {
        val commands = listOf(
            Triple(CREATE, fields(LINK, n.id, q.id), "RELATION_CREATE"),
            Triple(DELETE, fields(LINK, n.id, p.id), "RELATION_DELETE"),
            Triple(REPLACE, fields(LINK, n.id, q.id, previous = p.id), "RELATION_CREATE"),
        )
        for ((command, fields, action) in commands) for (reported in REPORTED_WITH_UNKNOWN) {
            rightsAnswer = RightsCheck.Reject(ErrorCode.ACCESS_DENIED, reported)
            val rejection = rejected(command, fields)
            assertEquals(listOf("POLICY_UNAVAILABLE", "POLICY_UNAVAILABLE", null),
                listOf(rejection.reasonCode, rejection.message, rejection.cause), "$command $reported")
            assertProcessEvent(rejection.event, action, "REJECTED", "POLICY_UNAVAILABLE")
            assertReported(rejection.event, action, reported, "$command $reported")
        }
        assertTrue(state.outbox.isEmpty())
        assertEquals(emptyList<MutationChange>(), participated)
        assertEquals(6, checked.size)
    }
}
