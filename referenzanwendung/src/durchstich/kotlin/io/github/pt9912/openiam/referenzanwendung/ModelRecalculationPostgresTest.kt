package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Steuerung, getrennte Replikate und Objektport im abgeleiteten neutralen PostgreSQL-Schema. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ModelRecalculationPostgresTest {
    private lateinit var url: String
    private lateinit var tenant: TenantId
    private lateinit var scope: TransactionScope.Tenant
    private lateinit var setup: BlfModelMeasurement
    private lateinit var app: BlfModelComposition
    private val jobs = PostgresRecalculationStore()
    private val outbox = PostgresOutboxStore()
    private val counter = PostgresCounterStore()
    private val store = PostgresRegisteredObjectStore(listOf(BlfModelComposition.snapshot))

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("model_recalculation_probe", BlfModelComposition.schema(), work)
    }

    @BeforeEach
    fun prepare() {
        tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        scope = TransactionScope.Tenant(tenant)
        app = BlfModelComposition(::connect, BlfModelMeasurement.INSTALLATION)
        setup = BlfModelMeasurement(app, tenant)
    }

    @AfterEach
    fun closePool() = app.close()

    @Test
    fun `geteilte Kontrolle und Modellwechsel zur ersten relevanten Bestimmung haben verschiedene Zaehlerwirkung`() {
        val emptyTenant = TenantId("t-ohne-modell")
        app.initialize(Tenant(emptyTenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        val deniedWithoutModel = assertThrows<BlfException> {
            app.objects.create(setup.context().copy(tenantId = emptyTenant.value), command(1))
        }
        assertEquals(ErrorCode.ACCESS_DENIED, deniedWithoutModel.code)
        setup.initialize()
        val control = create(2)
        val expected = create(1)
        val queued = app.recalculation.claim(tenant).associateBy { it.objectId }
        val mark = revision()
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(queued.getValue(control)))
        assertEquals(mark, revision())
        assertNull(written(control).rightsChange)

        val beforeWrite = CountDownLatch(1)
        val switched = CountDownLatch(1)
        val armed = AtomicBoolean(true)
        val connect = { connect() }
        val watch = { take: () -> Connection ->
            { PauseCommit(take(), armed, beforeWrite, switched) }
        }
        BlfModelComposition(connect, BlfModelMeasurement.INSTALLATION, lease = watch).use { replica ->
            Executors.newSingleThreadExecutor().use { thread ->
                val result = thread.submit<JobOutcome> { replica.recalculation.process(queued.getValue(expected)) }
                try {
                    assertTrue(beforeWrite.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                    setup.activateMeasurement()
                    val denied = assertThrows<BlfException> { app.objects.get(setup.context(), TYPE, expected) }
                    assertEquals(ErrorCode.ACCESS_DENIED, denied.code)
                    assertEquals(mark + 1, revision())
                } finally {
                    switched.countDown()
                }
                assertEquals(JobOutcome.COMPLETED, result.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            }
        }
        assertEquals(mark + 2, revision())
        val visible = app.objects.get(setup.context(), TYPE, expected)
        assertEquals(TypedValue.Text(BlfModelMeasurement.EXPECTED), visible.properties["x_display_name"])
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { app.objects.get(setup.context(), TYPE, control) }.code)
        assertMeasurementAudit(expected, queued.getValue(expected))
    }

    @Test
    fun `Anlage Replay und offener Wert tragen denselben originaren Auftrag im Outbox-Commit`() {
        setup.initialize()
        val command = command(1)
        val id = app.objects.create(setup.context(), command).objectId
        val before = causes(id)
        val job = listed().single()
        assertEquals(setOf(null, "x_given_name", "x_family_name"), before.map { it.attributeId }.toSet())
        val event = before.first().changeId
        assertTrue(before.all {
            it.eventId == event && it.changeId == event && it.causeId == id && it.causeVersion == 1L &&
                it.causes == job.causes && it.jobs == listOf(job.jobId)
        })
        assertEquals(job.causes, app.unitOfWork.execute(scope) { tx -> outbox.trace(tx, tenant, event)?.causes })
        assertEquals(id, app.objects.create(setup.context(), command).objectId)
        assertEquals(before, causes(id))
        assertEquals(listOf(job), listed())
    }

    @Test
    fun `fehlende Anlage und unabgearbeiteter Urheber einer gelesenen Eingabe sperren Erstbestimmung`() {
        setup.initialize()
        val withoutCreation = create(1)
        val foreignInput = create(2)
        val irrelevantInput = create(3)
        setup.activateMeasurement()
        deleteCreation(withoutCreation)
        addOpen(foreignInput, "x_given_name")
        val unrelated = addOpen(irrelevantInput, "x_email")
        val queued = app.recalculation.claim(tenant).associateBy { it.objectId }
        val mark = revision()
        for (blocked in listOf(withoutCreation, foreignInput)) {
            val job = queued.getValue(blocked)
            val open = causes(blocked)
            assertEquals(JobOutcome.RETRY, app.recalculation.process(job))
            assertEquals(mark, revision())
            assertEquals(1L, version(blocked))
            assertEquals(open, causes(blocked))
            val restored = listed().single { it.jobId == job.jobId }
            assertEquals(RecalculationStatus.PENDING, restored.status)
            assertEquals(0, restored.attempts)
        }
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(queued.getValue(irrelevantInput)))
        assertEquals(setOf(unrelated), causes(irrelevantInput).map { it.changeId }.toSet())
        assertEquals(mark + 1, revision())
    }

    @Test
    fun `verlorene Lease und abgewiesenes Audit lassen Ursachen und rechtenrelevanten Wert stehen`() {
        setup.initialize()
        val fenced = create(1)
        val auditError = create(2)
        setup.activateMeasurement()
        val queued = app.recalculation.claim(tenant).associateBy { it.objectId }
        val stale = queued.getValue(fenced)
        renew(stale)
        val revision = revision()
        for (id in listOf(fenced, auditError)) {
            val open = causes(id)
            val job = queued.getValue(id)
            val result = if (id == fenced) app.recalculation.process(job) else blockedAudit { app.recalculation.process(job) }
            assertEquals(if (id == fenced) JobOutcome.DISCARDED else JobOutcome.RETRY, result)
            assertEquals(1L, version(id))
            assertEquals(open, causes(id))
            assertTrue(audits().none { it.action == "OBJECT_UPDATE" && it.objectRef.id == id.toString() })
        }
        assertEquals(revision, revision())
    }

    @Test
    fun `Abschluss entfernt allein das erledigte Token und erhaelt den zweiten Bezug`() {
        setup.initialize()
        val first = create(1)
        val second = create(2)
        val queued = app.recalculation.claim(tenant).associateBy { it.objectId }
        val a = queued.getValue(first)
        val b = queued.getValue(second)
        val open = addOpen(first, "x_email", listOf(a.jobId, b.jobId))
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(a))
        assertEquals(listOf(b.jobId), causes(first).single { it.changeId == open }.jobs)
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(b))
        assertTrue(causes(first).isEmpty())
    }

    private fun assertMeasurementAudit(id: UUID, job: RecalculationJob) {
        val audit = written(id)
        assertEquals("OBJECT_UPDATE", audit.action)
        assertEquals(TYPE, audit.objectRef.typeId)
        assertEquals(2L, audit.objectRef.version)
        assertEquals(BlfModelMeasurement.RULE_PACKAGE, audit.rulePackageId)
        assertEquals(AuditRightsChange(listOf("x_display_name"), emptyList()), audit.rightsChange)
        assertEquals(job.jobId.toString(), audit.correlationId)
        val events = app.unitOfWork.execute(scope) { outbox.unhandled(it, tenant, 100) }
        val write = events.single { it.aggregateId == id && it.body.decodeToString().contains("\"aggregateVersion\":2") }
        assertEquals(job.causes, write.causes)
        assertTrue(causes(id).isEmpty())
    }

    private fun renew(stale: RecalculationJob) {
        app.unitOfWork.execute(scope) { tx ->
            assertTrue(jobs.update(tx, tenant, stale.copy(leaseVersion = stale.leaseVersion + 1), stale.leaseVersion))
        }
    }

    private fun version(id: UUID) = app.unitOfWork.execute(scope) { store.find(it, tenant, TYPE, id, false)?.version }
    private fun revision() = app.unitOfWork.execute(scope) { counter.lock(it, tenant, CounterKey.Rights, CounterMode.READ) }
    private fun listed() = app.unitOfWork.execute(scope) { jobs.list(it, tenant, null, null, null, 100) }
    private fun causes(id: UUID) = app.unitOfWork.execute(scope) { jobs.openCauses(it, tenant, listOf(id)) }
    private fun audits() = app.unitOfWork.execute(scope) { app.auditChain.records(it, scope, null, 100).map { r -> r.event.draft } }
    private fun written(id: UUID) = audits().single { it.action == "OBJECT_UPDATE" && it.objectRef.id == id.toString() }

    private fun create(index: Int) = app.objects.create(setup.context(), command(index)).objectId

    private fun command(index: Int) = ObjectCreation(
        "anlage-$index", TYPE, mapOf("x_given_name" to TypedValue.Text("Vorname$index"),
            "x_family_name" to TypedValue.Text("Familie$index")),
    )

    private fun connect() = DriverManager.getConnection(url)

    private fun deleteCreation(id: UUID) {
        connect().use { c ->
            c.prepareStatement("DELETE FROM blf_open_input_cause WHERE tenant_id = ? AND object_id = ? AND attribute_id IS NULL")
                .use { s -> s.setString(1, tenant.value); s.setObject(2, id); assertEquals(1, s.executeUpdate()) }
        }
    }

    private fun addOpen(objectId: UUID, attr: String, attachments: List<UUID>? = null): UUID {
        val change = UUID.randomUUID()
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://messung.example", "zweiter")))
        app.unitOfWork.execute(scope) { tx ->
            jobs.addOpenCause(tx, tenant, OpenInputCause(
                tenant, change, objectId, attr, null, null, objectId, 2, change, causes, attachments,
            ))
        }
        return change
    }

    private fun <T> blockedAudit(work: () -> T): T {
        val rule = "CHECK (NOT (tenant_id = '${tenant.value}' AND action = 'OBJECT_UPDATE')) NOT VALID"
        connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit ADD CONSTRAINT test_model_update $rule") } }
        return try {
            work()
        } finally {
            connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit DROP CONSTRAINT test_model_update") } }
        }
    }

    private class PauseCommit(
        private val connection: Connection,
        private val armed: AtomicBoolean,
        private val prepared: CountDownLatch,
        private val released: CountDownLatch,
    ) : Connection by connection {
        override fun commit() {
            connection.commit()
            if (armed.compareAndSet(true, false)) {
                prepared.countDown()
                check(released.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            }
        }
    }

    private companion object {
        const val TYPE = BlfModelComposition.TYPE
        const val TIMEOUT_SECONDS = 12L
    }
}
