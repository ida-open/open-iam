package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class PseudonymizationWorkContractTest {
    /**
     * @spec SPEC-486 Nr. 4 und 4 a)
     * @spec SPEC-236 Nr. 4 a)
     * @spec PSEUDO-E2E-015 Teil ruhende Läufe gesperrter und vorgemerkter Mandanten
     */
    @Test
    fun `der Kern bearbeitet eine Gruppe je Mandant und gleicht auch in der Sperre ab`() {
        val report = BackgroundWorkScenarios.run("core") {
            val fixture = WorkFixture()
            BackgroundWorkSubject(fixture.port, fixture)
        }
        report.assertPassed()
        report.cases.forEach { assertNull(it.partial, it.fixtureId) }
    }
}

/** Der Aufbau beobachtet festgeschriebene Übernahmen am Auftrag und die Liste des Providers je Mandant. */
private class WorkFixture : PseudonymRunCompletionFixture {
    private val world = SatzWelt()
    private var ready = true
    private var now = Instant.parse("2030-07-12T10:00:00Z")
    private val failures = mutableMapOf<TenantId, RuntimeException>()
    private val reconciled = mutableMapOf<TenantId, Int>()
    private val planned = mutableSetOf<TenantId>()
    private val done = mutableListOf<ProcessedUnit>()
    private var hold: Boundary? = null
    private val objects = MemoryObjectStore(null)
    private val keys = object : PseudonymKeyProvider by GestellteSicht() {
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
            planned.remove(tenantId)
            reconciled[tenantId] = completedKeyReconciliations(tenantId) + 1
            return emptyList()
        }
    }

    private val records = object : RecordStore by world.records {
        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            failures[tenantId]?.let { throw it }
            return world.records.find(tx, tenantId, table, query)
        }
    }

    private val store = object : ObjectStore by objects {
        override fun removeForms(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, keyId: String, limit: Int,
        ): Int {
            hold?.let { it.pause() }
            val count = objects.removeForms(tx, tenantId, typeId, attributeId, keyId, limit)
            done += ProcessedUnit((tx.scope as TransactionScope.Tenant).tenantId, tenantId, keyId)
            return count
        }
    }

    val port = PseudonymKeyWork(
        world.unit, world.tenants, world.counters, records, emptyList(), keys, world.writer,
        Clock { now }, { ready }, objects = store,
    )

    override val ownedWork = setOf(BackgroundWork.PSEUDONYMIZATION_RUN)

    override fun groupSize(work: BackgroundWork) = 1

    override fun tenant(tenantId: TenantId, state: TenantState) {
        world.unit.execute(TransactionScope.Installation) { tx ->
            val tenant = world.tenants.find(tx, tenantId, LockMode.EXCLUSIVE)
            if (tenant == null) world.tenants.insert(tx, Tenant(tenantId, state, 1, now))
            else {
                val changed = tenant.copy(state = state, version = tenant.version + 1)
                check(world.tenants.update(tx, changed, tenant.version))
            }
        }
        // Ohne ausdrückliche Fälligkeit des Abgleichs misst jedes Szenario allein Gruppen.
        if (tenantId !in reconciled) port.runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.AllTenants)
    }

    override fun makeDue(work: BackgroundWork, tenantId: TenantId, count: Int) {
        world.unit.execute(TransactionScope.Tenant(tenantId)) { tx ->
            repeat(count) {
                val id = UUID.randomUUID()
                val fields = mapOf(
                    "run_id" to RecordValue.Uuid(id), "kind" to TypedValue.Text("PURGE_KEY_FORMS"),
                    "type_id" to TypedValue.Text("person"), "attribute_id" to TypedValue.Text("mail"),
                    "destroyed_key_id" to TypedValue.Text(id.toString()), "status" to TypedValue.Text("PENDING"),
                    "attempts" to TypedValue.Integer(0), "lease_version" to TypedValue.Integer(0),
                    "processed" to TypedValue.Integer(0), "started_at" to RecordValue.DateTime(now),
                    "next_run_at" to RecordValue.DateTime(now), "causes" to TypedValue.Text("{}"),
                )
                world.records.insert(tx, tenantId, TABLE, Record(fields))
            }
        }
    }

    override fun due(work: BackgroundWork, tenantId: TenantId): Int = world.unit.execute(
        TransactionScope.Tenant(tenantId),
    ) { tx ->
        world.records.find(tx, tenantId, TABLE, RecordQuery(limit = 100)).records.count {
            it.fields["status"] != TypedValue.Text("COMPLETED")
        }
    }

    override fun processed(work: BackgroundWork) = done.toList()

    override fun completedRuns() = reconciled.keys.flatMap { tenant ->
        world.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            world.records.find(tx, tenant, TABLE, RecordQuery(limit = 100)).records
                .filter { it.fields["status"] == TypedValue.Text("COMPLETED") }
                .map { ProcessedUnit(tenant, tenant, (it.fields["destroyed_key_id"] as TypedValue.Text).value) }
        }
    }

    override fun holdNextProcessing(work: BackgroundWork): ProcessingHold = Boundary().also { hold = it }

    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun setUnavailable(tenantId: TenantId, unavailable: Boolean) {
        if (unavailable) failGroup(tenantId, TransactionFailed(TransactionFailed.Kind.UNAVAILABLE))
        else failures.remove(tenantId)
    }

    override fun failGroup(tenantId: TenantId, failure: RuntimeException) {
        failures[tenantId] = failure
    }

    override fun makeKeyReconciliationDue(tenantId: TenantId) {
        now = now.plusSeconds(301)
        planned += tenantId
    }

    override fun keyReconciliationDue(tenantId: TenantId) = tenantId in planned

    override fun completedKeyReconciliations(tenantId: TenantId) = reconciled[tenantId] ?: 0

    private class Boundary : ProcessingHold {
        private val released = CountDownLatch(1)
        @Volatile
        override var reached = false

        fun pause() {
            reached = true
            check(ContractClock.wall().awaitUntil(Duration.ofSeconds(15)) { released.count == 0L })
        }

        override fun release() = released.countDown()
    }

    private companion object {
        const val TABLE = "blf_pseudonymization_run"
    }
}
