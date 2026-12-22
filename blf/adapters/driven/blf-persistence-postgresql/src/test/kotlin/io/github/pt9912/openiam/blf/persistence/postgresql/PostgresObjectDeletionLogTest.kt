package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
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

        assertEquals(listOf(RecordOrder(tenant, objectId.toString(), objectId, PostgresTimestamp(micros, 789L))), probe.records)
        assertEquals(listOf(tenant to objectId.toString()), probe.confirmOrders)
    }

    /** @spec SPEC-441 Nr. 4 a) (4) · Schlüssel des Mandanteneintrags ohne Objektkennung */
    @Test
    fun `Mandanteneintrag verwendet bei Aufzeichnung und Bestätigung keine Objektkennung`() {
        val entry = DeletionEntry(tenant, null, deletedAt)
        log.recordDeletion(tx, tenant, entry)
        log.confirmArchived(tx, tenant, entry)

        assertEquals(listOf(RecordOrder(tenant, "", null, PostgresTimestamp(micros, 789L))), probe.records)
        assertEquals(listOf(tenant to ""), probe.confirmOrders)
    }

    /** @spec SPEC-441 Nr. 4 e) (3) · Limit-Weitergabe und Erhalt der gelieferten Reihenfolge */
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
        assertEquals(listOf(tenant to 2), probe.limits)
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Mandanten vor Aufzeichnung und Bestätigung im Löschprotokoll */
    @Test
    fun `Abweichender Protokollmandant wird vor einem Speicherauftrag abgewiesen`() {
        val differentlyAssigned = DeletionEntry(TenantId("labor"), objectId, deletedAt)

        assertThrows<ScopeViolation> { log.recordDeletion(tx, tenant, differentlyAssigned) }
        assertThrows<ScopeViolation> { log.confirmArchived(tx, tenant, differentlyAssigned) }
        assertEquals(emptyList<RecordOrder>(), probe.records)
        assertEquals(emptyList<Pair<TenantId, String>>(), probe.confirmOrders)
    }

    /** @spec SPEC-441 Nr. 4 e) (4) · Der vollständige Rückstand ist ein Long-Wert. */
    @Test
    fun `Vollständiger Rückstand behält einen Wert oberhalb von Int`() {
        probe.pendingCount = Int.MAX_VALUE.toLong() + 41L
        assertEquals(probe.pendingCount, log.countPendingDeletions(tx, tenant))
        assertEquals(listOf(tenant), probe.countTenants)
        assertEquals(emptyList<Pair<TenantId, Int>>(), probe.limits)
    }

    private data class RecordOrder(val tenantId: TenantId, val key: String, val objectId: UUID?, val deletedAt: PostgresTimestamp)

    private class DeletionLogProbe : ObjectDeletionLogAccess {
        val records = mutableListOf<RecordOrder>()
        val confirmOrders = mutableListOf<Pair<TenantId, String>>()
        val limits = mutableListOf<Pair<TenantId, Int>>()
        var pendingRows = emptyList<PendingDeletionRow>()
        var pendingCount = 0L
        val countTenants = mutableListOf<TenantId>()

        override fun countPending(tenantId: TenantId): Long {
            countTenants.add(tenantId)
            return pendingCount
        }

        override fun record(tenantId: TenantId, key: String, objectId: UUID?, deletedAt: PostgresTimestamp) {
            records.add(RecordOrder(tenantId, key, objectId, deletedAt))
        }

        override fun pending(tenantId: TenantId, limit: Int): List<PendingDeletionRow> {
            limits.add(tenantId to limit)
            return pendingRows
        }

        override fun confirm(tenantId: TenantId, key: String) {
            confirmOrders.add(tenantId to key)
        }
    }
}
