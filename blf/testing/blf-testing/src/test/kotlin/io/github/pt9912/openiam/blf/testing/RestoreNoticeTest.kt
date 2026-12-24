package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RestoreNotice
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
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
    fun `letzte bekannte Nummern liegen von 0 bis 10 hoch 15`() {
        val maximum = 1_000_000_000_000_000L
        val fields = mapOf<String, (Long) -> RestoreNotice>(
            "lastKnownSequences" to { RestoreNotice("r", Instant.EPOCH, linkedMapOf("a" to 1L, "b" to it)) },
            "installationSequence" to { RestoreNotice("r", Instant.EPOCH, emptyMap(), installationSequence = it) },
        )
        for ((field, notice) in fields) {
            for (valid in listOf(0L, maximum)) notice(valid)
            for (invalid in listOf(-1L, maximum + 1, Long.MAX_VALUE)) {
                val text = assertThrows(IllegalArgumentException::class.java, { notice(invalid) }, "$field $invalid").message
                assertTrue(checkNotNull(text).contains(field), text)
                assertFalse(text.contains(invalid.toString()), text)
            }
        }
    }

    @Test
    fun `restoredAt liegt in den Jahren 1970 bis 9999`() {
        val last = Instant.parse("9999-12-31T23:59:59.999999999Z")
        for (valid in listOf(Instant.EPOCH, last)) assertEquals(valid, RestoreNotice("r", valid, emptyMap()).restoredAt)
        for (invalid in listOf(Instant.EPOCH.minusNanos(1), last.plusNanos(1))) {
            val text = assertThrows(IllegalArgumentException::class.java) { RestoreNotice("r", invalid, emptyMap()) }.message
            assertTrue(checkNotNull(text).contains("restoredAt"), text)
            assertFalse(text.contains(invalid.toString()), text)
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
