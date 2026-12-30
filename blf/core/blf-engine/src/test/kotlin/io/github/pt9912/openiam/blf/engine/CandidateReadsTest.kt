package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.lang.ref.ReferenceQueue
import java.lang.ref.WeakReference
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Bindung des Lesestands an das Objekt einer Transaktion. Die Speicher liefern je Aufruf eine höhere Nummer: als
 * Version des Objekts und der Kante und als Handelnden der Urhebermenge.
 *
 * @spec SPEC-457 Nr. 5 a)
 */
internal class CandidateReadsTest {
    /** Zwei Transaktionen desselben Geltungsraums sind gleich. */
    private data class EqualTransaction(override val scope: TransactionScope) : Transaction

    private val first = TenantId("eins")
    private val second = TenantId("zwei")
    private val id = UUID(0, 1)
    private var calls = 0L
    private var missing = false
    private val state = InMemoryState()
    private val reads = CandidateReads(EvaluationSources(
        object : ObjectStoreReads by InMemoryObjects(state) {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ): ObjectInstance? {
                calls++
                return if (missing) null else ObjectInstance(tenantId, objectId, typeId, "", calls, emptyMap())
            }
        },
        object : RelationStore by UnusedRelations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ) = listOf(RelationInstance(tenantId, id, relationTypeId, sourceId, id, ++calls))
        },
        object : StandCauseStore by InMemoryStandCauses(state) {
            override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?) =
                CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", "${++calls}")))
        },
    ))

    private fun transaction() = EqualTransaction(TransactionScope.Installation)

    private fun target(tx: Transaction, tenant: TenantId = first, type: String = "typ", lock: Boolean = false) =
        reads.of(tx).objects.find(tx, tenant, type, id, lock)?.version

    private fun edges(tx: Transaction, tenant: TenantId = first, relation: String = "art", source: UUID = id) =
        reads.of(tx).relations.bySource(tx, tenant, relation, source, null, 2).single().version

    private fun causes(tx: Transaction, tenant: TenantId = first, attribute: String = "name") = reads.of(tx)
        .standCauses.read(tx, tenant, StandKey.Position("typ", id, attribute), null).actors.single().principalId.toLong()

    /** @spec SPEC-441 Nr. 4 g) (7) Der Lesestand trennt aktuelle und verwendete Versionen. */
    @Test
    fun `dieselbe Position ist je Version genau einmal gebunden`() {
        val tx = transaction()
        fun caller(version: Long?) = reads.of(tx).standCauses
            .read(tx, first, StandKey.Position("typ", id, "name"), version).actors.single().principalId
        assertEquals(listOf("1", "2", "3", "2", "1", "3"), listOf(2L, null, 1L, null, 2L, 1L).map(::caller))
    }

    private fun every(tx: Transaction, tenant: TenantId = first) =
        listOf(target(tx, tenant), edges(tx, tenant), causes(tx, tenant))

    @Test
    fun `eine gleiche, aber andere Transaktion hat ihren eigenen Lesestand`() {
        val one = transaction()
        val other = transaction()
        assertEquals(one, other)
        assertEquals(listOf(1L, 2L, 3L), every(one))
        assertEquals(listOf(4L, 5L, 6L), every(other))
        assertEquals(listOf(1L, 2L, 3L), every(one))
        assertEquals(listOf(4L, 5L, 6L), every(other))
    }

    @Test
    fun `gleiche Kennungen in zwei Mandanten sind verschiedene Lesungen`() {
        val tx = transaction()
        assertEquals(listOf(1L, 2L, 3L), every(tx, first))
        assertEquals(listOf(4L, 5L, 6L), every(tx, second))
        assertEquals(listOf(1L, 2L, 3L), every(tx, first))
    }

    @Test
    fun `Typ, Relationsart, Quelle und Stand unterscheiden Lesungen`() {
        val tx = transaction()
        assertEquals(listOf(1L, 2L, 3L), every(tx))
        assertEquals(4L, target(tx, type = "anderer"))
        assertEquals(5L, edges(tx, relation = "andere"))
        assertEquals(6L, edges(tx, source = UUID(0, 2)))
        assertEquals(7L, causes(tx, attribute = "anderes"))
        assertEquals(listOf(1L, 2L, 3L), every(tx))
    }

    @Test
    fun `ein fehlendes Objekt bleibt in der Transaktion fehlend`() {
        val tx = transaction()
        missing = true
        assertNull(target(tx))
        missing = false
        assertNull(target(tx))
        assertEquals(2L, target(transaction()))
    }

    @Test
    fun `eine Lesung mit Sperre geht an den Speicher und ändert den Lesestand nicht`() {
        val tx = transaction()
        assertEquals(1L, target(tx))
        assertEquals(2L, target(tx, lock = true))
        assertEquals(1L, target(tx))
    }

    /** Der Lesestand hält weder die beendete Transaktion noch, nach dem nächsten Zugriff, die für sie gelesenen Werte. */
    @Test
    fun `eine beendete Transaktion wird samt ihrem Lesestand freigegeben`() {
        val queue = ReferenceQueue<Any>()
        val ended = transaction().let { tx ->
            val read = checkNotNull(reads.of(tx).objects.find(tx, first, "typ", id, false))
            setOf(WeakReference<Any>(tx, queue), WeakReference<Any>(read, queue))
        }
        val released = mutableSetOf<Any>()
        repeat(RELEASE_ATTEMPTS) {
            if (released.size < ended.size) {
                System.gc()
                target(transaction())
                queue.remove(RELEASE_WAIT_MILLIS)?.let(released::add)
            }
        }
        assertTrue(released.containsAll(ended))
    }

    private companion object {
        const val RELEASE_ATTEMPTS = 50
        const val RELEASE_WAIT_MILLIS = 100L
    }
}
