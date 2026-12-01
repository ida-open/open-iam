package io.github.pt9912.openiam.iam.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

class IdentityLifecycleTest {
    @Test
    fun `Anlage ueber die Objektports ergibt PERSON, ACTIVE, Version 1`() {
        val id = UUID.randomUUID()
        val now = Instant.parse("2026-12-01T10:00:00Z")
        val lifecycle = IdentityLifecycle.createdViaObjectPorts(id, now)
        assertEquals(IdentityLifecycle(id, IdentityKind.PERSON, LifecycleState.ACTIVE, true, now, 1), lifecycle)
    }

    @Test
    fun `eine Identitaet mit everActive ist nie PLANNED`() {
        assertThrows<IllegalArgumentException> {
            IdentityLifecycle(UUID.randomUUID(), IdentityKind.PERSON, LifecycleState.PLANNED, true, Instant.EPOCH, 1)
        }
    }
}
