package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PostgresArchiveTest {
    private val firstTenant = TenantId("rot")
    private val secondTenant = TenantId("blau")
    private val objectId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val time = Instant.parse("2026-02-20T08:07:06.654321987Z")
    private val timeParts = ArchiveTimestamp(OffsetDateTime.parse("2026-02-20T08:07:06.654321Z"), 987)

    /** @spec SPEC-411 Nr. 1 und 5 und 9 Mandant, Objektschlüssel und Löschzeit des Auftrags. */
    @Test
    fun bindetObjektUndMandantImLoeschauftrag() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val objectDeletion = DeletionEntry(firstTenant, objectId, time)
        val tenantDeletion = DeletionEntry(secondTenant, null, time)
        archive.append(objectDeletion)
        archive.append(tenantDeletion)

        val recordedAt = ArchiveTimestamp(OffsetDateTime.parse("2026-03-11T09:10:11.123456Z"), 789)
        assertEquals(listOf(
            ArchiveDeletionWrite(objectDeletion, objectId.toString(), timeParts, recordedAt),
            ArchiveDeletionWrite(tenantDeletion, "", timeParts, recordedAt),
        ), probe.committedDeletions)
    }

    /** @spec SPEC-411 Nr. 5 und 9 Vermerkschlüssel und Nutzlast-Digest je Mandant. */
    @Test
    fun bindetVermerkschluesselUndDigest() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val first = MarkEntry(firstTenant, MarkCategory.SOURCE_BLOCK, "quelle-a", MarkOp.SET, PAYLOAD, time)
        val second = MarkEntry(secondTenant, MarkCategory.SOURCE_HOLDBACK, "quelle-b", MarkOp.CLEAR, null, time)
        archive.append(first)
        archive.append(second)

        assertEquals(listOf(
            ArchiveMarkWrite(first, PAYLOAD_DIGEST, timeParts),
            ArchiveMarkWrite(second, EMPTY_DIGEST, timeParts),
        ), probe.committedMarks)
    }

    /** @spec SPEC-411 Nr. 5 und 9 Zeitgrenze, Mandant und letzter sichtbarer Löschschlüssel. */
    @Test
    fun setztLoeschseiteAmLetztenSichtbarenEintragFort() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val later = Instant.parse("2026-02-20T08:07:07Z")
        probe.deletionRows = listOf(ArchiveDeletionRow(null, timeParts), ArchiveDeletionRow(objectId, timeParts),
            ArchiveDeletionRow(null, ArchiveTimestamp.from(later)))

        val page = archive.list(firstTenant, time, null, 2)
        assertEquals(listOf(DeletionEntry(firstTenant, null, time), DeletionEntry(firstTenant, objectId, time)),
            page.entries)
        assertNotNull(page.nextCursor)
        assertEquals(ArchiveDeletionQuery(firstTenant, timeParts, null, 3), probe.deletionQueries.single())

        probe.deletionRows = listOf(ArchiveDeletionRow(null, ArchiveTimestamp.from(later)))
        val next = archive.list(firstTenant, time, page.nextCursor, 2)
        assertEquals(listOf(DeletionEntry(firstTenant, null, later)), next.entries)
        assertNull(next.nextCursor)
        assertEquals(ArchiveDeletionQuery(firstTenant, timeParts, ArchiveDeletionPosition(timeParts,
            objectId.toString()), 3), probe.deletionQueries.last())

        probe.deletionRows = emptyList()
        val empty = archive.list(secondTenant, later, null, Int.MAX_VALUE)
        assertTrue(empty.entries.isEmpty())
        assertNull(empty.nextCursor)
        assertEquals(ArchiveDeletionQuery(secondTenant, ArchiveTimestamp.from(later), null, 2_147_483_648L),
            probe.deletionQueries.last())
    }

    /** @spec SPEC-411 Nr. 5 und 9 Kategorie, Mandant und letzter sichtbarer Vermerkschlüssel. */
    @Test
    fun setztVermerkseiteMitAktionUndDigestFort() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val category = MarkCategory.SOURCE_BLOCK
        val first = ArchiveMarkRow("quelle", MarkOp.CLEAR, null, timeParts)
        val second = ArchiveMarkRow("quelle", MarkOp.SET, PAYLOAD, timeParts)
        val overflow = ArchiveMarkRow("weitere-quelle", MarkOp.SET, PAYLOAD, timeParts)
        probe.markRows = listOf(first, second, overflow)
        val page = archive.list(firstTenant, category, null, 2)
        assertEquals(listOf(MarkEntry(firstTenant, category, "quelle", MarkOp.CLEAR, null, time),
            MarkEntry(firstTenant, category, "quelle", MarkOp.SET, PAYLOAD, time)), page.entries)
        assertNotNull(page.nextCursor)
        assertEquals(ArchiveMarkQuery(firstTenant, category, null, 3), probe.markQueries.single())

        probe.markRows = listOf(overflow)
        val next = archive.list(firstTenant, category, page.nextCursor, 1)
        assertEquals(listOf(MarkEntry(firstTenant, category, "weitere-quelle", MarkOp.SET, PAYLOAD, time)),
            next.entries)
        assertNull(next.nextCursor)
        assertEquals(ArchiveMarkQuery(firstTenant, category, ArchiveMarkPosition("quelle", "SET", PAYLOAD_DIGEST), 2),
            probe.markQueries.last())

        probe.markRows = emptyList()
        assertTrue(archive.list(secondTenant, MarkCategory.SOURCE_HOLDBACK, null, 1).entries.isEmpty())
        assertEquals(ArchiveMarkQuery(secondTenant, MarkCategory.SOURCE_HOLDBACK, null, 2), probe.markQueries.last())
    }

    /** @spec SPEC-411 Nr. 1 und 5 Mindestlimit und letzte Seite ohne Cursor. */
    @Test
    fun prueftBeideSeitengrenzenVorDemLesen() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val category = MarkCategory.SOURCE_BLOCK
        listOf(-1, 0).forEach { limit ->
            assertThrows(IllegalArgumentException::class.java) { archive.list(firstTenant, time, null, limit) }
            assertThrows(IllegalArgumentException::class.java) { archive.list(firstTenant, category, null, limit) }
        }
        assertTrue(probe.deletionQueries.isEmpty())
        assertTrue(probe.markQueries.isEmpty())

        probe.deletionRows = listOf(ArchiveDeletionRow(null, timeParts))
        probe.markRows = listOf(ArchiveMarkRow("quelle", MarkOp.SET, PAYLOAD, timeParts))
        val deletions = archive.list(firstTenant, time, null, 1)
        val marks = archive.list(firstTenant, category, null, 1)
        assertEquals(1, deletions.entries.size)
        assertNull(deletions.nextCursor)
        assertEquals(1, marks.entries.size)
        assertNull(marks.nextCursor)
    }

    /** @spec SPEC-411 Nr. 5 und 9 Cursor bindet Port, Mandant und Filter aus dem Seitenauftrag. */
    @Test
    fun weistCursorAusFremdemGeltungsraumVorDemLesenAb() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val category = MarkCategory.SOURCE_BLOCK
        probe.deletionRows = listOf(ArchiveDeletionRow(null, timeParts), ArchiveDeletionRow(objectId, timeParts))
        probe.markRows = listOf(ArchiveMarkRow("a", MarkOp.SET, null, timeParts),
            ArchiveMarkRow("b", MarkOp.SET, PAYLOAD, timeParts))
        val deletionCursor = checkNotNull(archive.list(firstTenant, time, null, 1).nextCursor)
        val markCursor = checkNotNull(archive.list(firstTenant, category, null, 1).nextCursor)

        assertThrows(IllegalArgumentException::class.java) { archive.list(firstTenant, time, markCursor, 1) }
        assertThrows(IllegalArgumentException::class.java) { archive.list(secondTenant, time, deletionCursor, 1) }
        assertThrows(IllegalArgumentException::class.java) {
            archive.list(firstTenant, time.minusNanos(1), deletionCursor, 1)
        }
        assertThrows(IllegalArgumentException::class.java) { archive.list(firstTenant, category, deletionCursor, 1) }
        assertThrows(IllegalArgumentException::class.java) { archive.list(secondTenant, category, markCursor, 1) }
        assertThrows(IllegalArgumentException::class.java) {
            archive.list(firstTenant, MarkCategory.ACCOUNT_EXEMPTION, markCursor, 1)
        }
        assertEquals(1, probe.deletionQueries.size)
        assertEquals(1, probe.markQueries.size)
    }

    /** @spec SPEC-411 Nr. 6 a) und Nr. 9 Löschrolle und Bestandsantwort beziehen sich auf den Zielmandanten. */
    @Test
    fun trenntBestandsabfrageUndPurgeNachMandant() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        probe.existingDeletions += firstTenant
        assertTrue(archive.hasArchivedDeletions(firstTenant))
        assertFalse(archive.hasArchivedDeletions(secondTenant))
        archive.purge(secondTenant)
        assertTrue(archive.hasArchivedDeletions(firstTenant))
        assertEquals(listOf(firstTenant, secondTenant, firstTenant), probe.deletionChecks)
        assertEquals(listOf(secondTenant), probe.purgedTenants)
        assertEquals(listOf("writer", "writer", "writer", "purger", "writer"),
            probe.logins.map { it.credential.clientId })
    }

    /** @spec SPEC-411 Nr. 5 und 9 Cursorfehlform und falscher Geltungsbereich erreichen den Speicher nicht. */
    @Test
    fun verwirftFehlformUndPortwechselAuchBeiGleicherSchluessellaenge() {
        val probe = ArchiveProbe()
        val archive = probe.archive()
        val invalidScope = listOf("mark", firstTenant.value, time.toString())
        val wrongPort = ArchiveCursors.page(listOf("eins", "zwei"), 1, invalidScope) {
            listOf(time.toString(), objectId.toString())
        }
        val wrongCount = ArchiveCursors.page(listOf("eins", "zwei"), 1,
            listOf("deletion", firstTenant.value, time.toString())) { listOf(time.toString()) }
        for (cursor in listOf("!", checkNotNull(wrongPort.nextCursor), checkNotNull(wrongCount.nextCursor))) {
            assertThrows(IllegalArgumentException::class.java) { archive.list(firstTenant, time, cursor, 1) }
        }
        assertTrue(probe.deletionQueries.isEmpty())
    }

    private companion object {
        const val PAYLOAD = "{\"signal\":\"ä\"}"
        const val PAYLOAD_DIGEST = "cfcedef399d765b41469699e28f5bd7dea0cfa9a23ee5680d363d8b844773b16"
        const val EMPTY_DIGEST = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
    }
}
