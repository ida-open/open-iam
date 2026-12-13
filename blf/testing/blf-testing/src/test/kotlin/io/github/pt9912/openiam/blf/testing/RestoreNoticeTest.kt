package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RestoreNotice
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * Grenzen der Restore-Angabe am Werttyp.
 *
 * @spec SPEC-428 Nr. 6
 */
class RestoreNoticeTest {
    @Test
    fun `restoreId erlaubt die Randlängen und nur Zeichen ihrer Form`() {
        val maximum = "b2_-".repeat(16)
        listOf("a", maximum).forEach { valid ->
            assertEquals(valid, RestoreNotice(valid, Instant.EPOCH, emptyMap()).restoreId)
        }
        listOf("", maximum + "a", "a.b", "a b", "aä", "a\n").forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) {
                RestoreNotice(invalid, Instant.EPOCH, emptyMap())
            }
        }
    }

    @Test
    fun `die textuellen Mandantenschlüssel und die Installationssequenz sind getrennt`() {
        val lastKnown = mapOf("Tenant-A" to 4_294_967_296L, "tenant-a" to 5L)
        val restore = RestoreNotice("restore-1", Instant.EPOCH, lastKnown, installationSequence = 9L)
        assertEquals(lastKnown, restore.lastKnownSequences)
        assertEquals(9L, restore.installationSequence)
    }
}
