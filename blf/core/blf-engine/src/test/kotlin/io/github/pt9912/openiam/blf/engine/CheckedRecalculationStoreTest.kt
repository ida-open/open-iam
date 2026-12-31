package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Der geprüfte Speicher der Neuberechnung über Doubles, die Zeilen zweier Mandanten liefern. Das Double weist einen
 * Cursor mit fremdem Mandanten ab wie der Adapter und hält je Lesung Position und Grenze fest.
 */
internal class CheckedRecalculationStoreTest {
    private val own = TenantId("eigen")
    private val stranger = TenantId("fremd")
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(own) }
    private val stand = RuleVersion("anzeige", "1")
    private val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

    /** Position (Nummer der letzten gelesenen Zeile, 0 am Anfang) und Grenze je Lesung. */
    private val fetched = mutableListOf<Pair<Int, Int>>()

    /** Mandant je Zeile; die erste Zeile trägt die Nummer 1, sie ist zugleich ihre Kennung. */
    private var tenants = emptyList<TenantId>()

    /** Die Nummern, die eine Seite statt der vertragsgemäßen liefert. */
    private var delivered: (List<Int>) -> List<Int> = { it }

    private fun id(number: Int) = UUID(0, number.toLong())

    private fun tenant(number: Int) = tenants[number - 1]

    private fun job(number: Int) = RecalculationJob(tenant(number), id(number), id(number), "note", stand,
        RecalculationCause.Change(id(number)), 1, causes, RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null)

    private fun cause(number: Int) = OpenInputCause(tenant(number), id(number), id(number), "name", null, null,
        id(number), 1, null, causes, null)

    private fun block(number: Int) = RecalculationBlock(tenant(number), id(number), "name", null, emptyList(), causes,
        emptyList(), Instant.EPOCH, 1)

    private fun portable(number: Int) = PortableRecalculationBlock(
        RecalculationBlockKey(tenant(number), id(number), "name"), ObjectValue.IntegerList(listOf(number.toLong())),
        emptyList(), causes, emptyList(), Instant.EPOCH, 1,
    )

    private fun <T> all(row: (Int) -> T): List<T> = tenants.indices.map { row(it + 1) }

    private fun <T> page(after: UUID?, limit: Int, row: (Int) -> T): List<T> {
        val position = after?.leastSignificantBits?.toInt() ?: 0
        fetched += position to limit
        check(fetched.size < 100) { "endlose Lesung" }
        return delivered((position + 1..tenants.size).take(limit)).map(row)
    }

    private fun requireOwn(tenantId: TenantId?) = check(tenantId == null || tenantId == own) { "Cursor von $tenantId" }

    private val plain = object : RecalculationStore by InMemoryJobs(InMemoryState()) {
        override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean) = all(::job).single()

        override fun findByCause(
            tx: Transaction, tenantId: TenantId, objectId: UUID, ruleVersion: RuleVersion, causeId: UUID,
            causeVersion: Long, forUpdate: Boolean,
        ) = all(::job).single()

        override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int) = page(null, limit, ::job)

        override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) = all(::job)

        override fun list(
            tx: Transaction, tenantId: TenantId, status: RecalculationStatus?, objectId: UUID?, after: UUID?, limit: Int,
        ) = page(after, limit, ::job)

        override fun openActivations(tx: Transaction, tenantId: TenantId) =
            all { ActivationJob(tenant(it), "anzeige", it.toLong(), "note", causes, null, false, 1) }

        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) = all(::cause)

        override fun unattachedCauses(tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int):
            List<OpenInputCause> {
            requireOwn(after?.tenantId)
            return page(after?.objectId, limit, ::cause)
        }

        override fun findBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
            all(::block).single()

        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = all(::block)

        override fun blocks(tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int):
            List<RecalculationBlock> {
            requireOwn(after?.tenantId)
            return page(after?.objectId, limit, ::block)
        }
    }

    private val written = mutableListOf<PortableRecalculationBlock>()

    private val extended = object : RecalculationStore by plain, PortableRecalculationBlocks {
        override fun findPortableBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
            all(::portable).single()

        override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = all(::portable)

        override fun putPortableBlock(
            tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
        ) = written.add(block)

        override fun portableBlocks(tx: Transaction, tenantId: TenantId, after: RecalculationBlockKey?, limit: Int):
            List<PortableRecalculationBlock> {
            requireOwn(after?.tenantId)
            return page(after?.objectId, limit, ::portable)
        }
    }

    private val portableAccess = extended.checked() as PortableRecalculationBlocks

    /** Nummern der gelieferten Zeilen je Lesung eines ganzen Bestands, für beide Arten von Speicher. */
    private fun bestandReads(store: RecalculationStore): Map<String, () -> List<Int>> = mapOf(
        "unfinished" to { store.unfinished(tx, own, emptyList()).map { number(it.jobId) } },
        "openActivations" to { store.openActivations(tx, own).map { it.sequence.toInt() } },
        "openCauses" to { store.openCauses(tx, own, emptyList()).map { number(it.objectId) } },
        "blocksOf" to { store.blocksOf(tx, own, id(1)).map { number(it.objectId) } },
    )

    /** Kennung je Lesung einer einzelnen Zeile. */
    private fun singleReads(store: RecalculationStore): Map<String, () -> Int?> = mapOf(
        "find" to { store.find(tx, own, id(1), false)?.let { number(it.jobId) } },
        "findByCause" to { store.findByCause(tx, own, id(1), stand, id(1), 1, false)?.let { number(it.jobId) } },
        "findBlock" to { store.findBlock(tx, own, id(1), "name")?.let { number(it.objectId) } },
    )

    /** Eine Seite hinter der eigenen Zeile mit der Nummer des ersten Arguments, 0 am Anfang. */
    private fun pageReads(store: RecalculationStore): Map<String, (Int, Int) -> List<Int>> = mapOf(
        "list" to { after, limit ->
            store.list(tx, own, null, null, at(after, ::id), limit).map { number(it.jobId) }
        },
        "unattachedCauses" to { after, limit ->
            store.unattachedCauses(tx, own, at(after, ::cause), limit).map { number(it.objectId) }
        },
        "blocks" to { after, limit ->
            store.blocks(tx, own, at(after, ::block), limit).map { number(it.objectId) }
        },
    )

    private val portablePage: (Int, Int) -> List<Int> = { after, limit ->
        portableAccess.portableBlocks(tx, own, at(after) { portable(it).key }, limit).map { number(it.key.objectId) }
    }

    private val pages = listOf(plain, extended).flatMap { pageReads(it.checked()).entries.map { read -> read.toPair() } } +
        ("portableBlocks" to portablePage)

    private fun <T> at(number: Int, row: (Int) -> T): T? = if (number == 0) null else row(number)

    private fun number(id: UUID) = id.leastSignificantBits.toInt()

    private fun dueOf(store: RecalculationStore, limit: Int) =
        store.checked().due(tx, own, Instant.EPOCH, limit).map { number(it.jobId) }

    /**
     * Q1 bis Q4, Q6: Ein Bestand aus einer fremden und einer eigenen Zeile ergibt allein die eigene, ein fremder
     * allein ist leer; je Lesung entsteht ein Logeintrag. Eine fremde einzelne Zeile gilt als nicht vorhanden.
     *
     * @spec SPEC-300 Nr. 5
     */
    @Test
    fun `fremde Zeilen sind verworfen und je Lesung einmal vermerkt`() {
        for (store in listOf(plain, extended)) {
            val portableOnly = if (store === plain) emptyMap() else mapOf(
                "portableBlocksOf" to { portableAccess.portableBlocksOf(tx, own, id(1)).map { number(it.key.objectId) } },
            )
            for ((name, read) in bestandReads(store.checked()) + portableOnly) {
                tenants = listOf(stranger, own)
                assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog { assertEquals(listOf(2), read(), name) }, name)
                tenants = listOf(stranger)
                assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog { assertEquals(emptyList<Int>(), read(), name) })
                tenants = listOf(own)
                assertEquals(emptyList<String>(), storeLog { assertEquals(listOf(1), read(), name) }, name)
            }
            val portableSingle = if (store === plain) emptyMap() else mapOf(
                "findPortableBlock" to {
                    portableAccess.findPortableBlock(tx, own, id(1), "name")?.let { number(it.key.objectId) }
                },
            )
            for ((name, read) in singleReads(store.checked()) + portableSingle) {
                tenants = listOf(stranger)
                assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog { assertEquals(null, read(), name) }, name)
                tenants = listOf(own)
                assertEquals(emptyList<String>(), storeLog { assertEquals(1, read(), name) }, name)
            }
        }
    }

    /**
     * Q1: Vor den eigenen stehen mehr fremde Aufträge als die Grenze; die Lesung verdoppelt sie, bis die
     * eigenen sie füllen oder der Speicher erschöpft ist, und liefert höchstens so viele wie verlangt. Sie schreibt
     * einen Logeintrag.
     *
     * @spec SPEC-300 Nr. 5 fremde Aufträge vor den eigenen
     */
    @Test
    fun `due liefert die eigenen hinter mehr fremden als der Grenze`() {
        for (store in listOf(plain, extended)) {
            fetched.clear()
            tenants = List(3) { stranger } + own + stranger + List(2) { own }
            assertEquals(listOf(StoreAnswers.FOREIGN_ROW), storeLog { assertEquals(listOf(4, 6), dueOf(store, 2)) })
            assertEquals(listOf(2, 4, 8), fetched.map { it.second })
            fetched.clear()
            storeLog { assertEquals(listOf(4, 6, 7), dueOf(store, 4)) }
            assertEquals(listOf(4, 8), fetched.map { it.second })
            tenants = List(3) { own }
            fetched.clear()
            assertEquals(listOf(1, 2), dueOf(store, 2))
            assertEquals(1, fetched.size)
        }
    }

    /**
     * Q2, Q3: Eine volle Seite fremder Zeilen und eine Seite, deren letzte Zeile fremd ist, füllt der Speicher dahinter
     * auf. Jede Zeile ist genau einmal gelesen, der Cursor trägt den eigenen Mandanten.
     *
     * @spec SPEC-300 Nr. 5 die Seite liest hinter der fremden Zeile weiter
     * @spec SPEC-441 Nr. 4 a) (2) und Nr. 6 e)
     */
    @Test
    fun `eine Seite fuellt sich hinter fremden Zeilen und liest jede einmal`() {
        for ((name, read) in pages) {
            fetched.clear()
            tenants = listOf(stranger, stranger, own, stranger, own, own, stranger)
            val log = storeLog {
                assertEquals(listOf(3, 5), read(0, 2), name)
                assertEquals(listOf(6), read(5, 2), name)
            }
            assertEquals(listOf(0 to 2, 2 to 2, 4 to 1, 5 to 2, 7 to 1), fetched, name)
            assertEquals(List(3) { StoreAnswers.FOREIGN_ROW }, log, name)
        }
    }

    /**
     * Q7: Mehr Zeilen als verlangt und eine Seite, die an ihrem Cursor stehen bleibt oder im Kreis zu ihm zurückkehrt,
     * enden mit `PERSISTENCE_UNAVAILABLE`, statt Zeilen zu übergehen oder endlos zu lesen.
     *
     * @spec SPEC-441 Nr. 1 a)
     */
    @Test
    fun `eine Seite ausserhalb ihres Vertrags ist PERSISTENCE_UNAVAILABLE`() {
        for ((name, read) in pages) {
            tenants = listOf(stranger, own, own, own)
            delivered = { it + 4 }
            broken(name) { read(0, 2) }
            tenants = listOf(stranger, stranger)
            delivered = { listOf(1) }
            broken(name) { read(0, 1) }
            delivered = { it.ifEmpty { listOf(1) } }
            broken(name) { read(0, 1) }
            delivered = { it }
        }
        tenants = List(4) { own }
        delivered = { it + 4 }
        broken("due") { dueOf(plain, 2) }
    }

    private fun broken(name: String, read: () -> Any?) {
        val log = storeLog {
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException>(name) { read() }.code, name)
        }
        assertEquals(StoreAnswers.BROKEN, log.last(), name)
    }

    /**
     * Q5: Der Zugang zu Vermerken mit jedem bestimmten Wert bleibt erhalten, auch nach erneutem Umhüllen, und fehlt,
     * wo der Speicher ihn nicht bietet.
     *
     * @spec SPEC-441 Nr. 6 i)
     */
    @Test
    fun `der Zugang zu Vermerken mit jedem bestimmten Wert bleibt erhalten`() {
        tenants = listOf(own)
        val checked = extended.checked()
        assertSame(checked, checked.checked())
        val block = checkNotNull(portableAccess.findPortableBlock(tx, own, id(1), "name"))
        assertEquals(ObjectValue.IntegerList(listOf(1)), block.baseline)
        portableAccess.putPortableBlock(tx, own, block, null)
        assertEquals(listOf(block), written)

        val withoutAccess = plain.checked()
        assertSame(withoutAccess, withoutAccess.checked())
        assertFalse(withoutAccess is PortableRecalculationBlocks)
    }
}
