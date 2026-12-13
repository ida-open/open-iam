package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

/** `CommandRejected` trägt `reasonCode` und `event?`. */
class CommandRejectedTest {
    private val event = AuditEventDraft(
        tenantId = TenantId("t"),
        auditId = UUID(0, 1),
        actor = Actor("issuer", "principal"),
        action = "object.update",
        objectRef = ObjectRef("OBJECT", "type", "id", null),
        occurredAt = Instant.EPOCH,
        correlationId = "corr",
        outcome = "REJECTED",
        reasonCode = "OBJECT_NOT_FOUND",
    )

    /**
     * Dass die Meldung der Ausnahme der Code ist, gilt so im Code; die Spezifikation nennt sie nicht.
     *
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `eine Abweisung ohne Ereignis traegt nur den Code`() {
        val rejected = CommandRejected("OBJECT_NOT_FOUND")
        assertEquals("OBJECT_NOT_FOUND", rejected.reasonCode)
        assertEquals("OBJECT_NOT_FOUND", rejected.message)
        assertNull(rejected.event)
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine Abweisung mit Ereignis traegt es unveraendert`() {
        val rejected = CommandRejected("OBJECT_NOT_FOUND", event)
        assertSame(event, rejected.event)
    }
}
