package io.github.pt9912.openiam.iam.identity.sourcelink

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

class RecordSourceLinksTest {
    private val work = MemoryUnitOfWork(MemoryDatabase())
    private val records: RecordStore = MemoryRecordStore(null, RecordDeclarations.load())
    private val stands = MemoryStandCauseStore()
    private val tenant = TenantId("werkstatt-a")
    private val scope = TransactionScope.Tenant(tenant)
    private val id = UUID(0, 1)
    private val first = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    private val second = CauseSet.of(setOf(CauseOrigin.DELETION), emptySet(), unknown = true)
    private val writer = RecordSourceLinks(records, stands)

    /** @spec SPEC-362 Nr. 4 e) Wegfall der Verknüpfung und Verknüpfungslage bilden einen gemeinsamen Commit. */
    @Test
    fun `Verknüpfungsentfernung schreibt die Ursachen und rollt mit ihnen zurück`() {
        work.execute(scope) { tx ->
            records.insert(tx, tenant, "iam_source_link", Record(mapOf(
                "source_id" to RecordValue.Uuid(UUID(0, 3)), "identity_id" to RecordValue.Uuid(id),
                "link_id" to RecordValue.Uuid(UUID(0, 2)), "key_id" to TypedValue.Text("fixture-key"),
                "correlation_mac" to TypedValue.Text("A".repeat(43)), "version" to TypedValue.Integer(1),
            )))
        }
        assertThrows<IllegalStateException> {
            work.execute(scope) { tx ->
                writer.remove(tx, tenant, checkNotNull(writer.lock(tx, tenant, id)), second)
                assertNull(writer.lock(tx, tenant, id))
                error("Transaktion zurückgenommen")
            }
        }
        work.execute(scope) { tx ->
            assertEquals(first, stands.read(tx, tenant, StandKey.Link(id), null))
            writer.remove(tx, tenant, checkNotNull(writer.lock(tx, tenant, id)), second)
        }
        work.execute(scope) { tx ->
            assertNull(writer.lock(tx, tenant, id))
            assertEquals(CauseSet.of(first.origins + second.origins, emptySet(), unknown = true),
                stands.read(tx, tenant, StandKey.Link(id), null))
        }
    }
}
