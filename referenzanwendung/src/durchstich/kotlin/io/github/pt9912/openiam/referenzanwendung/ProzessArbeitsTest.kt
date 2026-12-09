package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows

/** Prozessarbeit gegen PostgreSQL mit steuerbarer Uhr und eigenem Mandantenbestand. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessArbeitsTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val tenants = Mandanten(8)
    private val freigabe = Freigabe()
    private var offset = Duration.ZERO
    private val clock = Clock { Instant.now().plus(offset) }
    private val app = Basiskomposition(connections, clock = clock)

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    @AfterAll
    fun closeApp() = app.close()

    private fun context(tenant: TenantId) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("iam-admin"), authenticatedAt = clock.now(),
        correlationId = UUID.randomUUID().toString(),
    )

    private fun tenant(): TenantId {
        val tenant = tenants.next()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        val packageBytes = """
            {"formatVersion":"1","packageId":"frist","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"frist","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                        "change":"UPDATED","timeoutSeconds":"60"}]}]}
        """.trimIndent().toByteArray()
        val stand = app.rules.submit(context(tenant), packageBytes, freigabe.nachweis(tenant, packageBytes)).stand
        app.rules.activate(context(tenant), stand.packageId, stand.version, stand.digest)
        return tenant
    }

    private fun <T> query(sql: String, vararg args: Any, read: (ResultSet) -> T): List<T> = connections().use { connection ->
        connection.prepareStatement(sql).use { statement ->
            args.forEachIndexed { index, arg -> statement.setObject(index + 1, arg) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
        }
    }

    private fun count(sql: String, tenant: TenantId): Int = query(sql, tenant.value) { it.getInt(1) }.single()

    /** Gleichzeitige Worker übernehmen eine WAKE-Generation einmal, auch solange der Adapteraufruf wartet. */
    @Test
    fun `zwei Worker rufen dieselbe Wake-Generation einmal auf`() {
        val tenant = tenant()
        val called = CountDownLatch(1)
        val release = CountDownLatch(1)
        val seen = ConcurrentLinkedQueue<ProcessExecutionRef>()
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                seen += execution
                called.countDown()
                check(release.await(10, TimeUnit.SECONDS))
            }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { external ->
            startWaiting(tenant, external)
            val work = WorkScope.Tenant(tenant)
            Executors.newSingleThreadExecutor().use { worker ->
                val first = worker.submit<Int> {
                    external.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed
                }
                try {
                    assertTrue(called.await(5, TimeUnit.SECONDS))
                    assertEquals(0, external.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
                    assertEquals(1, seen.size)
                } finally {
                    release.countDown()
                }
                assertEquals(1, first.get(5, TimeUnit.SECONDS))
            }
            assertEquals(0, external.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        }
    }

    /** Nach Verlust des Dispatch-Workers eröffnet die persistente Lease eine erneute Übernahme. */
    @Test
    fun `Wake bleibt nach Verlust des Workers bis zur Wiederaufnahme vorgemerkt`() {
        val tenant = tenant()
        var calls = 0
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                if (++calls == 1) throw DispatchWorkerLost()
            }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        val work = WorkScope.Tenant(tenant)
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { external ->
            startWaiting(tenant, external)
            assertThrows<DispatchWorkerLost> { external.processes.runDue(BackgroundWork.PROCESS_WAKE, work) }
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { restarted ->
            assertEquals(0, restarted.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            val previous = offset
            try {
                offset += ProcessKernel.STEP_TIMEOUT.plusSeconds(1)
                assertEquals(1, restarted.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
                assertEquals(2, calls)
                assertEquals(0, restarted.processes.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            } finally {
                offset = previous
            }
        }
    }

    private class DispatchWorkerLost : Error()

    /** Bei einem Speicherfehler eines Mandanten wird der nächste bereinigt, bevor der Lauf den Fehler meldet. */
    @Test
    fun `Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler`() {
        val (unavailable, healthy) = listOf(tenant(), tenant()).sortedBy { it.value }
        val event = processEvent(UUID.randomUUID(), UUID.randomUUID().toString(), "UPDATED", clock.now())
        app.unitOfWork.execute(TransactionScope.Tenant(healthy)) { tx -> app.processes.start(tx, healthy, event) }
        val seen = mutableListOf<TenantId>()
        val interruptedStorage = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope is TransactionScope.Tenant && scope.tenantId in listOf(unavailable, healthy)) {
                    seen += scope.tenantId
                    if (scope.tenantId == unavailable) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return app.unitOfWork.execute(scope, work)
            }
        }
        val cleaner = processWorker(unitOfWork = interruptedStorage)
        val previous = offset
        try {
            offset += Duration.ofDays(31)
            val error = assertThrows<BlfException> { cleaner.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.AllTenants) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
            assertEquals(listOf(unavailable, healthy), seen)
            assertEquals(0, count("SELECT count(*) FROM blf_expected_event WHERE tenant_id = ?", healthy))
        } finally {
            offset = previous
        }
    }

    /** Eine bereits gelesene Generation ist bis zur neu eingetragenen Fälligkeit nicht übernehmbar. */
    @Test
    fun `alte Auswahl ueberspringt eine neue Dispatch-Wartezeit nicht`() {
        val tenant = tenant()
        val records = PostgresRecordStore()
        var postpone = true
        var calls = 0
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) { calls++ }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        Basiskomposition(connections, clock = clock, processExecution = adapter).use { external ->
            val ref = startWaiting(tenant, external)
            val snapshot = object : RecordStore by records {
                override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                    val page = records.find(tx, tenantId, table, query)
                    if (postpone && page.records.isNotEmpty()) {
                        postpone = false
                        Executors.newSingleThreadExecutor().use { writer ->
                            writer.submit { postponeWake(ref, records) }.get(5, TimeUnit.SECONDS)
                        }
                    }
                    return page
                }
            }
            val worker = processWorker(records = snapshot, execution = adapter)
            val work = WorkScope.Tenant(tenant)
            assertEquals(0, worker.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
            assertEquals(0, calls)
            val previous = offset
            try {
                offset += Duration.ofSeconds(61)
                assertEquals(1, worker.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
                assertEquals(1, calls)
            } finally {
                offset = previous
            }
        }
    }

    private fun postponeWake(ref: ProcessExecutionRef, records: RecordStore) {
        app.unitOfWork.execute(TransactionScope.Tenant(ref.tenantId)) { tx ->
            val changed = records.update(
                tx, ref.tenantId, ProcessKernel.TABLE, listOf(RecordValue.Uuid(ref.instanceId)),
                Record(emptyMap()), Record(mapOf("execution_retry_at" to RecordValue.DateTime(clock.now().plusSeconds(60)))),
            )
            check(changed)
        }
    }

    private fun processWorker(
        unitOfWork: UnitOfWork = app.unitOfWork,
        records: RecordStore = PostgresRecordStore(),
        execution: ProcessExecution? = null,
    ) = ProcessKernel(
        unitOfWork, app.tenants, records, CatalogView { null },
        { _, _, _, _, _, _ -> error("keine Schrittauswertung") }, emptyList(),
        ProcessStepAudit(object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                error("kein Audit")
        }), clock,
        ledger = DefaultCommandLedger(PostgresCommandStore(), clock, 30),
        counters = PostgresCounterStore(), execution = execution,
    )

    /** Ein Restart erhält den Zeitpunkt der Vormerkung auf beiden Seiten des Fristendes. */
    @Test
    fun `nur vor Frist vorgemerkte Ereignisse koennen einen Warteschritt nach Restart fortsetzen`() {
        val tenant = tenant()
        val timely = startWaiting(tenant)
        val late = startWaiting(tenant)
        markUpdate(timely)
        val previous = offset
        try {
            offset += Duration.ofSeconds(61)
            markUpdate(late)
            Basiskomposition(connections, clock = clock).use { restarted ->
                assertEquals(ProcessNext.DONE, restarted.processSteps.advance(timely).next)
                assertEquals(ProcessNext.DONE, restarted.processSteps.advance(late).next)
                assertWaitResult(timely, "COMPLETED", "anfang")
                assertWaitResult(late, "FAILED", null)
            }
        } finally {
            offset = previous
        }
    }

    private fun startWaiting(tenant: TenantId, writer: Basiskomposition = app): ProcessExecutionRef {
        val correlation = UUID.randomUUID().toString()
        val trigger = processEvent(UUID.randomUUID(), correlation, "CREATED", clock.now())
        writer.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> writer.processes.start(tx, tenant, trigger) }
        return query(
            "SELECT instance_id FROM blf_process_instance WHERE tenant_id = ? AND correlation_id = ?",
            tenant.value, correlation,
        ) { ProcessExecutionRef(tenant, it.getObject(1, UUID::class.java), correlation) }.single()
    }

    private fun markUpdate(ref: ProcessExecutionRef) {
        val event = processEvent(UUID.randomUUID(), ref.correlationId, "UPDATED", clock.now())
        app.unitOfWork.execute(TransactionScope.Tenant(ref.tenantId)) { tx ->
            app.processes.start(tx, ref.tenantId, event)
        }
    }

    private fun assertWaitResult(ref: ProcessExecutionRef, status: String, consumedBy: String?) {
        val actual = query(
            "SELECT status, awaited FROM blf_process_instance WHERE tenant_id = ? AND instance_id = ?",
            ref.tenantId.value, ref.instanceId,
        ) {
            val event = (JsonReader.read(it.getString(2)) as List<*>).single() as Map<*, *>
            it.getString(1) to event["consumedBy"]
        }.single()
        assertEquals(status to consumedBy, actual)
    }

    private fun processEvent(subject: UUID, correlation: String, change: String, occurredAt: Instant): OutboxEntry {
        val eventId = UUID.randomUUID()
        val body = CanonicalJson.bytes(mapOf(
            "correlationId" to correlation,
            "payload" to mapOf("typeId" to "identity", "change" to change),
        ))
        return OutboxEntry(eventId, subject, occurredAt, "ObjectChanged.v2", subject.toString(), emptyMap(),
            null, body, Sha256.hex(body), CAUSES)
    }

    private companion object {
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zustellung")))
    }
}
