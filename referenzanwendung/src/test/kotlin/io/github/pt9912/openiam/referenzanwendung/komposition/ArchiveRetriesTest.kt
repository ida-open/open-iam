package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ArchiveRetriesTest {
    private val now = Instant.EPOCH
    private val installation = ArchiveQueue(null, ArchiveKind.MARK)
    private val marks = ArchiveQueue(TenantId("werk-a"), ArchiveKind.MARK)
    private val deletions = ArchiveQueue(TenantId("werk-a"), ArchiveKind.DELETION)
    private val other = ArchiveQueue(TenantId("werk-b"), ArchiveKind.MARK)
    private val all = listOf(installation, marks, deletions, other)
    private val retries = ArchiveRetries { Duration.ofSeconds(it.toLong()) }

    private fun due(at: Instant = now) = all.filter { retries.due(it, at) }

    /** @spec SPEC-411 Nr. 2 jeder Rückstand, auch der der Installation, wartet für sich */
    @Test
    fun `Ein Fehlschlag verschiebt allein den eigenen Rückstand und ein Erfolg setzt allein ihn zurück`() {
        for (failing in all) {
            retries.failed(failing, now)
            assertEquals(all - failing, due())
            retries.succeeded(failing)
            assertEquals(all, due())
        }

        repeat(2) { retries.failed(installation, now) }
        retries.failed(marks, now)
        (all - installation).forEach(retries::succeeded)
        assertEquals(all - installation, due())
        retries.failed(installation, now)
        assertEquals(Duration.ofSeconds(3), retries.untilNext(now), "der dritte Fehlschlag in Folge")
        assertEquals(all, due(now.plusSeconds(3)))
    }

    /** @spec SPEC-411 Nr. 2 ein nicht mehr geführter Rückstand hält das Warten nicht auf */
    @Test
    fun `Ein nicht mehr geführter Rückstand wird vergessen`() {
        retries.failed(marks, now)
        retries.failed(other, now)
        retries.retain(listOf(installation, other))
        assertEquals(listOf(installation, marks, deletions), due())
        retries.succeeded(other)
        assertEquals(null, retries.untilNext(now))
    }
}
