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

    @Test
    fun `der Grund steht bei DISABLED, bei DELETED ist er LEFT, sonst fehlt er`() {
        fun lifecycle(state: LifecycleState, reason: LifecycleReason?) =
            IdentityLifecycle(UUID.randomUUID(), IdentityKind.PERSON, state, true, Instant.EPOCH, 1, reason)
        assertEquals(LifecycleReason.SECURITY_HOLD, lifecycle(LifecycleState.DISABLED, LifecycleReason.SECURITY_HOLD).reason)
        assertEquals(LifecycleReason.LEFT, lifecycle(LifecycleState.DELETED, LifecycleReason.LEFT).reason)
        assertThrows<IllegalArgumentException> { lifecycle(LifecycleState.DISABLED, null) }
        assertThrows<IllegalArgumentException> { lifecycle(LifecycleState.ACTIVE, LifecycleReason.LEFT) }
        assertThrows<IllegalArgumentException> { lifecycle(LifecycleState.DELETED, LifecycleReason.SECURITY_HOLD) }
    }
}
