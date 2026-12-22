package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RecordDurableMarkLedgerTest {
    private val work = MemoryUnitOfWork(MemoryDatabase())
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val ledger = RecordDurableMarkLedger(records)
    private val tenant = TenantId("werk-a")
    private val scope = TransactionScope.Tenant(tenant)
    private val entry = MarkEntry(
        tenant, MarkCategory.ACCOUNT_EXEMPTION, "4a645271-0bdf-463a-8dff-34e2c346c260", MarkOp.CLEAR, null, Instant.EPOCH.plusNanos(917),
    )

    /** @spec SPEC-362 Nr. 5 a) CLEAR und Rückstand werden gemeinsam zurückgerollt und idempotent festgeschrieben. */
    @Test
    fun `Der Abschluss und sein ausstehender Archiveintrag folgen der Transaktion des Anlasses`() {
        assertThrows<IllegalStateException> {
            work.execute(scope) { tx ->
                ledger.record(tx, tenant, entry)
                error("Anlass zurückgenommen")
            }
        }
        work.execute(scope) { tx ->
            assertFalse(ledger.closed(tx, tenant, entry.category, entry.markId))
            assertEquals(0L, records.count(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1)))
            ledger.record(tx, tenant, entry)
            ledger.record(tx, tenant, entry.copy(recordedAt = entry.recordedAt.plusSeconds(1)))
        }
        work.execute(scope) { tx ->
            assertTrue(ledger.closed(tx, tenant, entry.category, entry.markId))
            assertEquals(1L, records.count(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1)))
            val pending = records.find(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1)).records.single()
            assertEquals(RecordValue.DateTime(Instant.EPOCH), pending.fields["recorded_at"])
            assertEquals(TypedValue.Integer(917), pending.fields["recorded_at_submicro"])
        }
        val other = TenantId("werk-b")
        work.execute(TransactionScope.Tenant(other)) { tx ->
            assertFalse(ledger.closed(tx, other, entry.category, entry.markId))
        }
    }

    /** @spec SPEC-362 Nr. 5 a) und 6 b) der Abschluss eines `CLEAR` aus der Ablage wird nicht erneut ausstehend */
    @Test
    fun `Der Abschluss aus der Ablage schreibt allein den ClosedMark und bleibt beim ersten Zeitpunkt`() {
        work.execute(scope) { tx ->
            ledger.close(tx, tenant, entry.category, entry.markId, entry.recordedAt)
            ledger.close(tx, tenant, entry.category, entry.markId, entry.recordedAt.plusSeconds(1))

            assertTrue(ledger.closed(tx, tenant, entry.category, entry.markId))
            assertEquals(0L, records.count(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1)))
            val closed = records.find(tx, tenant, "iam_closed_mark", RecordQuery(limit = 2)).records.single()
            assertEquals(RecordValue.DateTime(Instant.EPOCH), closed.fields["closed_at"])
            assertEquals(TypedValue.Integer(917), closed.fields["closed_at_submicro"])
        }
    }

    /** @spec SPEC-441 Nr. 2 g) Ein fremder Mandant wird vor Lesen oder Schreiben des Vermerks abgewiesen. */
    @Test
    fun `Die Transaktion bindet Vermerk und Abschluss an denselben Mandanten`() {
        val other = TenantId("werk-b")
        work.execute(scope) { tx ->
            assertThrows<ScopeViolation> { ledger.record(tx, tenant, entry.copy(tenantId = other)) }
            assertThrows<ScopeViolation> { ledger.closed(tx, other, entry.category, entry.markId) }
            assertThrows<ScopeViolation> { ledger.close(tx, other, entry.category, entry.markId, entry.recordedAt) }
            assertEquals(0L, records.count(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1)))
            assertFalse(ledger.closed(tx, tenant, entry.category, entry.markId))
        }
    }

    /** @spec SPEC-362 Nr. 5 a) SET hinterlegt einen ausstehenden Eintrag und lässt den Vermerk offen. */
    @Test
    fun `Das Erfassen eines ausstehenden SET beendet den Vermerk nicht`() {
        work.execute(scope) { tx ->
            ledger.record(tx, tenant, entry.copy(op = MarkOp.SET, payload = """{"targetId":"planung"}"""))
            assertFalse(ledger.closed(tx, tenant, entry.category, entry.markId))
            assertEquals(1L, records.count(tx, tenant, "iam_mark_pending", RecordQuery(limit = 1)))
        }
    }
}
