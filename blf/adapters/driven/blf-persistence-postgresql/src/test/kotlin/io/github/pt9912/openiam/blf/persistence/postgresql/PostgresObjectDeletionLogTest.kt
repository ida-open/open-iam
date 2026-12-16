package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

class PostgresObjectDeletionLogTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val objectId = UUID.fromString("12345678-1000-0000-0000-000000000001")
    private val deletedAt = Instant.parse("2026-12-01T10:00:00.123456789Z")
    private val micros = OffsetDateTime.parse("2026-12-01T10:00:00.123456Z")
    private val probe = DeletionLogProbe()
    private val log = PostgresObjectDeletionLog { _, _ -> probe }

    /** @spec SPEC-441 Nr. 4 a) (4) · gemeinsamer fachlicher Schlüssel für Objektaufzeichnung und Bestätigung */
    @Test
    fun `Objektaufzeichnung und Bestätigung verwenden denselben Schlüssel`() {
        log.recordDeletion(tx, tenant, DeletionEntry(tenant, objectId, deletedAt))
        log.confirmArchived(tx, tenant, DeletionEntry(tenant, objectId, deletedAt.plusSeconds(1)))

        assertEquals(listOf(RecordOrder(objectId.toString(), objectId, PostgresTimestamp(micros, 789L))), probe.records)
        assertEquals(listOf(objectId.toString()), probe.confirmedKeys)
    }

    /** @spec SPEC-441 Nr. 4 a) (4) · Schlüssel des Mandanteneintrags ohne Objektkennung */
    @Test
    fun `Mandanteneintrag verwendet bei Aufzeichnung und Bestätigung keine Objektkennung`() {
        val entry = DeletionEntry(tenant, null, deletedAt)
        log.recordDeletion(tx, tenant, entry)
        log.confirmArchived(tx, tenant, entry)

        assertEquals(listOf(RecordOrder("", null, PostgresTimestamp(micros, 789L))), probe.records)
        assertEquals(listOf(""), probe.confirmedKeys)
    }

    /** @spec SPEC-441 Nr. 4 e) (3) · Seitengröße und Reihenfolge der ausstehenden Einträge */
    @Test
    fun `Löschprotokoll gibt die angeforderte Seite mit genauen Zeitpunkten zurück`() {
        probe.pendingRows = listOf(
            PendingDeletionRow(null, PostgresTimestamp(micros, 0L)),
            PendingDeletionRow(objectId, PostgresTimestamp(micros, 789L)),
        )

        assertEquals(
            listOf(DeletionEntry(tenant, null, micros.toInstant()), DeletionEntry(tenant, objectId, deletedAt)),
            log.pendingDeletions(tx, tenant, 2),
        )
        assertEquals(listOf(2), probe.limits)
    }

    private data class RecordOrder(val key: String, val objectId: UUID?, val deletedAt: PostgresTimestamp)

    private class DeletionLogProbe : ObjectDeletionLogAccess {
        val records = mutableListOf<RecordOrder>()
        val confirmedKeys = mutableListOf<String>()
        val limits = mutableListOf<Int>()
        var pendingRows = emptyList<PendingDeletionRow>()

        override fun record(tenantId: TenantId, key: String, objectId: UUID?, deletedAt: PostgresTimestamp) {
            records.add(RecordOrder(key, objectId, deletedAt))
        }

        override fun pending(tenantId: TenantId, limit: Int): List<PendingDeletionRow> {
            limits.add(limit)
            return pendingRows
        }

        override fun confirm(tenantId: TenantId, key: String) {
            confirmedKeys.add(key)
        }
    }
}
