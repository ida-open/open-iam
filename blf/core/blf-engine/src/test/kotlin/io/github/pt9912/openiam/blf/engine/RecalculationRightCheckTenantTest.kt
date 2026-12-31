package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Jeder Aufruf der Rechteprüfung des Rückschreibens an Speicher und Wächter nennt den Mandanten des Auftrags.
 *
 * Der Aufbau der Fälle: Der Auftrag gehört dem Mandanten `b`; der Mandant `a` führt unter denselben Objektkennungen
 * eigene Urheber und Vermerke. Die Doubles nehmen allein den Mandanten des Geltungsraums (`ScopeViolation` sonst) und
 * halten den genannten Mandanten je Operation fest; der Speicher liefert je Mandant nur dessen Zeilen.
 */
class RecalculationRightCheckTenantTest {
    private val own = TenantId("b")
    private val foreign = TenantId("a")
    private val state = InMemoryState().apply { tenants += own; tenants += foreign }
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val objectId = UUID.randomUUID()
    private val change = UUID.randomUUID()
    private val jobId = UUID.randomUUID()
    private val creator = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "anleger")))
    private val foreignCauses =
        CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fremder-mandant")))
    private val titleInput = RecalculationBlockInput(objectId, "title", null, null, rewritten = false)
    private val since = Instant.parse("2020-01-02T03:04:05Z")

    /** Operation und genannter Mandant jedes Aufrufs, in der Reihenfolge der Aufrufe. */
    private val calls = mutableListOf<Pair<String, TenantId>>()
    private val causesOf = mapOf(
        own to listOf(
            OpenInputCause(own, change, objectId, null, null, null, objectId, 1, change, creator, listOf(jobId)),
            OpenInputCause(own, change, objectId, "title", null, null, objectId, 1, change, creator, listOf(jobId)),
        ),
        foreign to listOf(
            OpenInputCause(foreign, change, objectId, "title", null, null, objectId, 1, change, foreignCauses,
                listOf(jobId)),
        ),
    )
    private val blocksOf = mutableMapOf<TenantId, MutableList<RecalculationBlock>>(
        own to mutableListOf(), foreign to mutableListOf(),
    )
    private val store = object : RecalculationStore by InMemoryJobs(state) {
        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
            requireOwnTenant(tx, tenantId)
            calls += "openCauses" to tenantId
            return causesOf.getValue(tenantId).filter { it.objectId in objectIds }
        }

        override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> {
            requireOwnTenant(tx, tenantId)
            calls += "blocksOf" to tenantId
            return blocksOf.getValue(tenantId).filter { it.objectId == objectId }
        }

        override fun putBlock(
            tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            check(block.tenantId == tenantId)
            calls += "putBlock" to tenantId
            return true
        }

        override fun removeBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String, expectedVersion: Long,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            calls += "removeBlock" to tenantId
            return true
        }
    }
    /** Der Speicher mit der Erweiterung für bestimmte Objektwerte: Lesen und Schreiben der Vermerke gehen darüber. */
    private val portableStore = object : RecalculationStore by store, PortableRecalculationBlocks {
        override fun findPortableBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
        ): PortableRecalculationBlock? = error("nicht gebraucht")

        override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID):
            List<PortableRecalculationBlock> {
            requireOwnTenant(tx, tenantId)
            calls += "portableBlocksOf" to tenantId
            return emptyList()
        }

        override fun putPortableBlock(
            tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            check(block.key.tenantId == tenantId)
            calls += "putPortableBlock" to tenantId
            return true
        }

        override fun portableBlocks(
            tx: Transaction, tenantId: TenantId, after: RecalculationBlockKey?, limit: Int,
        ): List<PortableRecalculationBlock> = error("nicht gebraucht")
    }
    private var verdict: RightsCheck = RightsCheck.Allow(setOf(0), emptyList())
    private val guard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
            calls += "guard.open" to tenantId
            return object : RightsChangeHandle {}
        }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck = verdict
    }
    private val rightCheck = RecalculationRightCheck(guard, store, { Instant.EPOCH })
    private val stored = ObjectInstance(own, objectId, "note", "", 1, mapOf("title" to TypedValue.Text("t")))
    private val job = RecalculationJob(
        own, jobId, objectId, "note", RuleVersion("calc", "1"), RecalculationCause.Change(objectId), 1, creator,
        RecalculationStatus.IN_PROGRESS, 0, Instant.EPOCH, 1, null,
    )

    private fun run(rightCheck: RecalculationRightCheck = this.rightCheck): RecalculationRightCheck.Decision {
        val after = stored.copy(properties = stored.properties + ("summary" to TypedValue.Text("neu")))
        val prepared = RecalculationPreparation.Prepared(
            null, stored.version, after, CounterMode.ADVANCE, relevant = setOf("summary"),
            readAttributes = setOf(objectId to "title"),
        )
        return unitOfWork.execute(TransactionScope.Tenant(own)) { tx ->
            rightCheck.check(tx, job, rightCheck.open(tx, job), stored, after, prepared)
        }
    }

    private fun tenantsOf(operation: String) = calls.filter { it.first == operation }.map { it.second }

    /** Jeder Aufruf der Operation nennt den Mandanten des Auftrags; die Zahl der Aufrufe legt kein Satz fest. */
    private fun assertOnlyOwn(operation: String) {
        val tenants = tenantsOf(operation)
        assertTrue(tenants.isNotEmpty(), operation)
        assertEquals(emptyList<TenantId>(), tenants.filter { it != own }, operation)
    }

    private fun blockOf(tenant: TenantId, baseline: TypedValue) =
        RecalculationBlock(tenant, objectId, "summary", baseline, listOf(titleInput), creator, emptyList(),
            since, 3)

    /**
     * `guard.open` nennt den Mandanten des Auftrags; ein anderer ist `ScopeViolation` des Wächters.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-388 Nr. 1 a)
     */
    @Test
    fun `die Rechteprüfung öffnet den Wächter im Mandanten des Auftrags`() {
        run()
        assertOnlyOwn("guard.open")
    }

    /**
     * Die offenen Urheber liest der Aufruf im Mandanten des Auftrags; die Urheber des anderen Mandanten unter
     * derselben Objektkennung gehen nicht in die Prüfung ein.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `die offenen Urheber liest die Prüfung im Mandanten des Auftrags`() {
        run()
        assertOnlyOwn("openCauses")
    }

    /**
     * Die Vermerke des Objekts liest der Aufruf im Mandanten des Auftrags.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `die Vermerke des Objekts liest die Prüfung im Mandanten des Auftrags`() {
        run()
        assertOnlyOwn("blocksOf")
    }

    /**
     * Ein bestandenes Rückschreiben entfernt den Vermerk eines Attributs, dessen Wert dem Ausgangswert gleicht, im
     * Mandanten des Auftrags; der Vermerk des anderen Mandanten bleibt.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `ein bestandenes Rückschreiben entfernt den Vermerk im Mandanten des Auftrags`() {
        blocksOf.getValue(own) += blockOf(own, TypedValue.Text("neu"))
        blocksOf.getValue(foreign) += blockOf(foreign, TypedValue.Text("neu"))
        run()
        assertOnlyOwn("removeBlock")
    }

    /**
     * Ein abgewiesenes Rückschreiben schreibt den Vermerk im Mandanten des Auftrags, und der Vermerk trägt ihn in
     * seinem Schlüssel.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `ein abgewiesenes Rückschreiben schreibt den Vermerk im Mandanten des Auftrags`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        run()
        assertOnlyOwn("putBlock")
    }
    /**
     * Mit dem Speicher für bestimmte Objektwerte liest die Prüfung die Vermerke des Objekts im Mandanten des Auftrags.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `die Vermerke des Objekts liest die Prüfung mit dem Speicher für bestimmte Werte im Mandanten des Auftrags`() {
        run(RecalculationRightCheck(guard, portableStore, { Instant.EPOCH }))
        assertOnlyOwn("portableBlocksOf")
    }

    /**
     * Mit dem Speicher für bestimmte Objektwerte schreibt ein abgewiesenes Rückschreiben den Vermerk im Mandanten des
     * Auftrags.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-300 Nr. 2 d)
     */
    @Test
    fun `ein abgewiesenes Rückschreiben schreibt den Vermerk mit dem Speicher für bestimmte Werte im Mandanten`() {
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        run(RecalculationRightCheck(guard, portableStore, { Instant.EPOCH }))
        assertOnlyOwn("putPortableBlock")
    }

    /**
     * Q2, Q3 je Art von Speicher: Neben den eigenen offenen Urhebern stehen fremde, und das Attribut trägt allein einen
     * fremden Vermerk. Der Urheber des fremden Mandanten geht nicht ein, und die Prüfung läuft ohne Vermerk.
     *
     * @spec SPEC-300 Nr. 5 fremder Vermerk und fremder offener Urheber beim Rückschreiben
     */
    @Test
    fun `fremde Vermerke und offene Urheber gehen in die Prüfung nicht ein`() {
        val typed = object : RecalculationStore by store {
            override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
                causesOf.values.flatten()

            override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
                listOf(blockOf(foreign, TypedValue.Text("alt")))
        }
        val portable = object : RecalculationStore by typed, PortableRecalculationBlocks by portableStore {
            override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
                listOf(portableBlock(foreign))
        }
        for (store in listOf(typed, portable)) {
            calls.clear()
            val log = storeLog {
                val decision = run(RecalculationRightCheck(guard, store, { Instant.EPOCH }))
                assertEquals(listOf("anleger"), decision.causes.actors.map { it.principalId })
                assertEquals(setOf("summary"), decision.written)
            }
            assertEquals(1, tenantsOf("guard.open").size)
            assertEquals(emptyList<TenantId>(), tenantsOf("removeBlock"))
            assertEquals(setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
        }
    }

    private fun portableBlock(tenant: TenantId) = PortableRecalculationBlock(
        RecalculationBlockKey(tenant, objectId, "summary"), ObjectValue.IntegerList(listOf(1)), listOf(titleInput),
        creator, emptyList(), since, 3,
    )

    /**
     * Q5: Ein eigener Vermerk mit einer Liste als Ausgangswert ist gelesen, und nach der Ablehnung trägt der
     * geschriebene Vermerk diesen Ausgangswert weiter.
     *
     * @spec SPEC-441 Nr. 6 i) Ausgangswert außerhalb von TypedValue
     */
    @Test
    fun `ein Vermerk mit einer Liste als Ausgangswert ist lesbar und fortgeschrieben`() {
        val written = mutableListOf<PortableRecalculationBlock>()
        val portable = object : RecalculationStore by store, PortableRecalculationBlocks by portableStore {
            override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID) =
                listOf(portableBlock(own))

            override fun putPortableBlock(
                tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
            ) = written.add(block)
        }
        verdict = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
        run(RecalculationRightCheck(guard, portable, { Instant.EPOCH }))
        assertEquals(ObjectValue.IntegerList(listOf(1)), written.single().baseline)
        assertEquals(4L, written.single().version)
    }
}
