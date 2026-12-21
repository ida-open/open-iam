package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Das Doppel `MemoryRelationStore` hält den Vertrag von `RelationStore.bySource` mit dem Cursor `after`: aufsteigend
 * nach `relationId`, mit `after` allein die Relationen dahinter. Dieselben Fälle gegen PostgreSQL hält
 * `ProvisionierungsspeicherTest`.
 *
 * @spec SPEC-441 Nr. 4 e)
 */
class RelationStoreBlaetternTest {
    private val tenant = TenantId("t-1")
    private val other = TenantId("t-2")
    private val relations = MemoryRelationStore()
    private val uow = MemoryUnitOfWork(listOf(relations))
    private val source = UUID(0, 100)
    private val ids = List(5) { UUID(0, it + 1L) }

    init {
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            ids.reversed().forEach { relations.insert(tx, tenant, RelationInstance(tenant, it, "role_assignment", source, UUID(0, 200), 1), fixtureOperationCauses) }
            relations.insert(tx, tenant, RelationInstance(tenant, UUID(0, 6), "role_assignment", UUID(0, 101), UUID(0, 200), 1), fixtureOperationCauses)
            relations.insert(tx, other, RelationInstance(other, UUID(0, 7), "role_assignment", source, UUID(0, 200), 1), fixtureOperationCauses)
        }
    }

    private fun page(after: UUID?, limit: Int) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        relations.bySource(tx, tenant, "role_assignment", source, after, limit)
    }.map { it.relationId }

    @Test
    fun `ohne Cursor beginnt die Seite am Anfang der Ordnung nach relationId`() {
        assertEquals(ids.take(2), page(null, 2))
        assertEquals(ids, page(null, 10))
    }

    @Test
    fun `mit Cursor folgen allein die Relationen dahinter, der Cursor selbst gehört nicht dazu`() {
        assertEquals(listOf(ids[2], ids[3]), page(ids[1], 2))
        assertEquals(listOf(ids[4]), page(ids[3], 2))
    }

    @Test
    fun `Blättern liefert jede Relation der Quelle genau einmal`() {
        val seen = mutableListOf<UUID>()
        var cursor: UUID? = null
        for (round in 0..ids.size) {
            val next = page(cursor, 2)
            if (next.isEmpty()) break
            seen += next
            cursor = next.last()
        }
        assertEquals(ids, seen)
    }

    @Test
    fun `die Ordnung der Kennung ist die vorzeichenlose Bytefolge, auch mit gesetztem höchsten Bit`() {
        val high = UUID(0, 300)
        val ordered = listOf(UUID(1, 0), UUID(Long.MAX_VALUE, 0), UUID(Long.MIN_VALUE, 0), UUID(-1L, -1L))
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            ordered.reversed().forEach { relations.insert(tx, tenant, RelationInstance(tenant, it, "role_assignment", high, UUID(0, 200), 1), fixtureOperationCauses) }
        }
        fun page(after: UUID?) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.bySource(tx, tenant, "role_assignment", high, after, 2)
        }.map { it.relationId }

        assertEquals(ordered.take(2), page(null))
        assertEquals(ordered.drop(2), page(ordered[1]))
        assertEquals(listOf(ordered[3]), page(ordered[2]))
    }

    @Test
    fun `byTarget ordnet die Kennung als vorzeichenlose Bytefolge, auch mit gesetztem höchsten Bit`() {
        val target = UUID(0, 400)
        val ordered = listOf(UUID(1, 0), UUID(Long.MAX_VALUE, 0), UUID(Long.MIN_VALUE, 0), UUID(-1L, -1L))
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            ordered.reversed().forEach { relations.insert(tx, tenant, RelationInstance(tenant, it, "role_assignment", UUID(0, 500), target, 1), fixtureOperationCauses) }
        }

        val page = uow.execute(TransactionScope.Tenant(tenant)) { tx -> relations.byTarget(tx, tenant, "role_assignment", target, null, 2) }

        assertEquals(ordered.take(2), page.map { it.relationId })
    }

    @Test
    fun `ein Cursor hinter der letzten Relation ergibt eine leere Seite`() {
        assertTrue(page(ids.last(), 2).isEmpty())
    }
}
