package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

class PostgresCommandStoreTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))

    /** @spec SPEC-441 Nr. 8 a) · genaue Löschgrenze, höchstens das Limit und tatsächliche Löschanzahl */
    @Test
    fun `Bereinigung übergibt die Löschgrenze innerhalb einer Mikrosekunde und liefert die Anzahl`() {
        val batch = CommandBatchProbe(2)
        val store = PostgresCommandStore { _, _ -> batch }
        val cutoff = Instant.parse("2026-12-01T10:00:00.999999999Z")

        assertEquals(2, store.purge(tx, tenant, cutoff, 5))
        assertEquals(
            listOf(PurgeOrder(tenant, PostgresTimestamp(OffsetDateTime.parse("2026-12-01T10:00:00.999999Z"), 999L), 5)),
            batch.purgeOrders,
        )
        assertEquals(emptyList<Pair<TenantId, Int>>(), batch.eraseOrders)
    }

    /** @spec SPEC-441 Nr. 8 a) · volle Mikrosekunde als Grenze und leere Bereinigung */
    @Test
    fun `Bereinigung auf einer vollen Mikrosekunde liefert null gelöschte Aufzeichnungen`() {
        val batch = CommandBatchProbe(0)
        val store = PostgresCommandStore { _, _ -> batch }
        val cutoff = Instant.parse("2026-12-01T10:00:00.123456Z")

        assertEquals(0, store.purge(tx, tenant, cutoff, 1))
        assertEquals(
            listOf(PurgeOrder(tenant, PostgresTimestamp(cutoff.atOffset(ZoneOffset.UTC), 0L), 1)),
            batch.purgeOrders,
        )
    }

    /** @spec SPEC-441 Nr. 8 · begrenzte Mandantentilgung und tatsächliche Löschanzahl */
    @Test
    fun `Tilgung übergibt das Limit und liefert die Anzahl ohne Zeitgrenze`() {
        val batch = CommandBatchProbe(2)
        val store = PostgresCommandStore { _, _ -> batch }

        assertEquals(2, store.eraseTenant(tx, tenant, 3))
        assertEquals(listOf(tenant to 3), batch.eraseOrders)
        assertEquals(emptyList<PurgeOrder>(), batch.purgeOrders)
    }

    private data class PurgeOrder(val tenantId: TenantId, val cutoff: PostgresTimestamp, val limit: Int)

    private class CommandBatchProbe(private val deletedRows: Int) : CommandBatch {
        val purgeOrders = mutableListOf<PurgeOrder>()
        val eraseOrders = mutableListOf<Pair<TenantId, Int>>()

        override fun purge(tenantId: TenantId, cutoff: PostgresTimestamp, limit: Int): Int {
            purgeOrders.add(PurgeOrder(tenantId, cutoff, limit))
            return deletedRows
        }

        override fun eraseTenant(tenantId: TenantId, limit: Int): Int {
            eraseOrders.add(tenantId to limit)
            return deletedRows
        }
    }
}
