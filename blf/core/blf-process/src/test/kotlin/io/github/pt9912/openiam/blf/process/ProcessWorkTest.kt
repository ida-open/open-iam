package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Hintergrundarbeit des Prozesskerns je Mandant gegen Datensätze im Speicher, getrennt nach Mandant. */
class ProcessWorkTest {
    private var now = Instant.parse("2026-12-01T10:00:00Z")
    private val first = TenantId("erster")
    private val second = TenantId("zweiter")
    private val records = TenantRecords()
    private val tenants = object : TenantRegistry {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) =
            Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH).takeIf { tenantId in listOf(first, second) }

        override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

        override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long) = error("nicht gebraucht")

        override fun list(tx: Transaction, state: TenantState?) =
            listOf(first, second).map { Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH) }
    }
    private val store = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
            work(object : Transaction {
                override val scope = scope
            })
    }
    private val read = RulePackageReader.read(
        """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"],
        "rules": [{"ruleId": "r", "typeId": "identity", "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
        "processes": [{"id": "d", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
        "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"}]}]}""".toByteArray(),
        ProcessDeclarations(emptyList()),
    )
    private val stand = RuleStand("p", "1", read.digest, 1)
    private val evaluated = mutableListOf<TenantId>()

    private fun kernel(unitOfWork: UnitOfWork = store, execution: ProcessExecution? = null) = ProcessKernel(
        unitOfWork = unitOfWork,
        tenants = tenants,
        records = records,
        catalog = object : CatalogView {
            override fun snapshot(typeId: String) = null

            override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(stand)

            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
                RuleStandContent(stand, read.canonical)
        },
        evaluation = StepEvaluation { _, tenantId, _, _, _, _ ->
            evaluated += tenantId
            StepInputs(true, UUID.randomUUID(), emptyMap())
        },
        handlers = emptyList(),
        audit = ProcessStepAudit(object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                error("kein Audit")
        }),
        clock = Clock { now },
        ledger = object : CommandLedger {
            override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?) = null

            override fun record(
                tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>,
            ) = error("kein Befehl")

            override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = error("nicht gebraucht")

            override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) = Unit
        },
        counters = object : CounterStore {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ) = 0L

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht gebraucht")
        },
        execution = execution,
    )

    /** Bei einem Speicherfehler eines Mandanten wird der nächste bereinigt, bevor der Lauf den Fehler meldet. */
    @Test
    fun `Cleanup bearbeitet den naechsten Mandanten trotz Speicherfehler`() {
        val (unavailable, healthy) = listOf(first, second)
        for (tenant in listOf(unavailable, healthy)) records.expectedEvent(tenant, now.plus(Duration.ofDays(30)))
        val seen = mutableListOf<TenantId>()
        val interrupted = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope is TransactionScope.Tenant) {
                    seen += scope.tenantId
                    if (scope.tenantId == unavailable) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return store.execute(scope, work)
            }
        }
        now = now.plus(Duration.ofDays(31))
        val error = assertThrows<BlfException> {
            kernel(interrupted).runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
        assertEquals(listOf(unavailable, healthy), seen)
        assertEquals(0, records.rows(healthy, EXPECTED).size)
        assertEquals(1, records.rows(unavailable, EXPECTED).size)
    }

    /** Eine bereits gelesene Generation ist bis zur neu eingetragenen Fälligkeit nicht übernehmbar. */
    @Test
    fun `alte Auswahl ueberspringt eine neue Dispatch-Wartezeit nicht`() {
        var calls = 0
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                calls++
            }

            override fun cancel(execution: ProcessExecutionRef) = error("kein Abbruch")
        }
        val instance = records.waiting(first, now)
        records.afterFind = { table, page ->
            if (table == ProcessKernel.TABLE && page.records.isNotEmpty()) {
                records.afterFind = { _, _ -> }
                records.change(first, instance, "execution_retry_at", RecordValue.DateTime(now.plusSeconds(60)))
            }
        }
        val worker = kernel(execution = adapter)
        val work = WorkScope.Tenant(first)
        assertEquals(0, worker.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        assertEquals(0, calls)
        now = now.plusSeconds(61)
        assertEquals(1, worker.runDue(BackgroundWork.PROCESS_WAKE, work).processed)
        assertEquals(1, calls)
    }

    @Test
    fun `der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus`() {
        val kernel = kernel()
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        store.execute(TransactionScope.Tenant(first)) { tx -> kernel.start(tx, first, event) }

        assertEquals(0, kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(second)).processed)
        assertEquals(listOf("RUNNING" to "check"), records.rows(first, ProcessKernel.TABLE).map {
            text(it, "status") to text(it, "current_step")
        })
        assertEquals(emptyList<Record>(), records.rows(second, ProcessKernel.TABLE))
        assertEquals(emptyList<TenantId>(), evaluated)
        assertEquals(1, kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(first)).processed)
        assertEquals(listOf(first), evaluated)
        assertEquals(listOf("COMPLETED"), records.rows(first, ProcessKernel.TABLE).map { text(it, "status") })
        assertEquals(emptyList<Record>(), records.rows(second, ProcessKernel.TABLE))
    }

    private fun text(row: Record, field: String) = (row.fields[field] as TypedValue.Text).value

    /**
     * Datensätze je Mandant und Tabelle, geschlüsselt nach der ersten Spalte der Tabelle; [find] wertet die Indizes des
     * Prozesskerns aus: Gleichheit auf ihren Spalten und die obere Grenze auf ihrer Zeitspalte.
     */
    private class TenantRecords : RecordStore {
        private val tables = mutableMapOf<Pair<TenantId?, String>, MutableMap<RecordValue, Record>>()

        /** Läuft nach jedem [find] mit Tabelle und gelieferter Seite. */
        var afterFind: (String, RecordPage) -> Unit = { _, _ -> }

        fun rows(tenantId: TenantId, table: String) = tables[tenantId to table].orEmpty().values.toList()

        fun expectedEvent(tenantId: TenantId, expiresAt: Instant) {
            val id = RecordValue.Uuid(UUID.randomUUID())
            table(tenantId, EXPECTED)[id] = Record(mapOf("event_id" to id, "expires_at" to RecordValue.DateTime(expiresAt)))
        }

        fun waiting(tenantId: TenantId, due: Instant): UUID {
            val id = UUID.randomUUID()
            table(tenantId, ProcessKernel.TABLE)[RecordValue.Uuid(id)] = Record(mapOf(
                "instance_id" to RecordValue.Uuid(id), "correlation_id" to TypedValue.Text("wartend"),
                "status" to TypedValue.Text("RUNNING"), "execution_pending" to TypedValue.Text("WAKE"),
                "execution_generation" to RecordValue.Uuid(UUID.randomUUID()),
                "execution_attempts" to TypedValue.Integer(0), "execution_retry_at" to RecordValue.DateTime(due),
            ))
            return id
        }

        fun change(tenantId: TenantId, instance: UUID, field: String, value: RecordValue) {
            val rows = table(tenantId, ProcessKernel.TABLE)
            val key = RecordValue.Uuid(instance)
            rows[key] = Record(rows.getValue(key).fields + (field to value))
        }

        private fun table(tenantId: TenantId?, table: String) = tables.getOrPut(tenantId to table) { mutableMapOf() }

        private fun keyOf(table: String, record: Record): RecordValue =
            requireNotNull(record.fields[if (table == EXPECTED) "event_id" else "instance_id"])

        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            table(tenantId, table)[key.single()]

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            table(tenantId, table)[keyOf(table, record)] = record
        }

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            table(tenantId, table).putIfAbsent(keyOf(table, record), record) == null

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record,
        ): Boolean {
            val rows = table(tenantId, table)
            val row = rows[key.single()] ?: return false
            if (expected.fields.any { (column, value) -> row.fields[column] != value }) return false
            rows[key.single()] = Record(row.fields + changes.fields)
            return true
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
        ): Boolean {
            val rows = table(tenantId, table)
            val row = rows[key.single()] ?: return false
            if (expected.fields.any { (column, value) -> row.fields[column] != value }) return false
            rows.remove(key.single())
            return true
        }

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            val (equal, until) = INDEXES[query.index] ?: (emptyList<String>() to null)
            val upper = (query.to?.value as? RecordValue.DateTime)?.value
            val found = table(tenantId, table).values.filter { row ->
                equal.map { row.fields[it] } == query.equals && (until == null || upper == null ||
                    (row.fields[until] as? RecordValue.DateTime)?.value?.let { it <= upper } == true)
            }
            return RecordPage(found.take(query.limit)).also { afterFind(table, it) }
        }

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery) =
            error("nicht gebraucht")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht gebraucht")
    }

    private companion object {
        const val EXPECTED = "blf_expected_event"
        val INDEXES = mapOf(
            "blf_process_instance_correlation" to (listOf("correlation_id", "status") to null),
            ProcessKernel.DUE_INDEX to (listOf("status") to "next_run_at"),
            "blf_process_instance_pending" to (listOf("execution_pending") to "execution_retry_at"),
            "blf_expected_event_correlation" to (listOf("correlation_id") to null),
            "blf_expected_event_expiry" to (emptyList<String>() to "expires_at"),
        )
    }
}
