package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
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

/** Fencing des Prozesskerns über `leaseVersion` (SPEC-454 Nr. 3 c) und Nr. 11), mit Datensätzen im Speicher. */
class ProcessKernelTest {
    private val tenant = TenantId("t1")
    private var now = Instant.parse("2026-12-01T10:00:00Z")
    private val rows = mutableMapOf<String, Record>()
    private var evaluations = 0
    private val correlations = mutableListOf<String>()
    private val listed = mutableListOf<TenantState?>()

    private val read = RulePackageReader.read(
        """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity", "group"], "rules": [{"ruleId": "r",
        "typeId": "identity", "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
        "processes": [{"id": "d", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
        "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"}]},
        {"id": "act", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "group"},
        "steps": [{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "TEST_CMD", "fields": {}}]}]}""".toByteArray(),
        ProcessDeclarations(listOf(CommandDeclaration("TEST_CMD", emptyList()))),
    )
    private val stand = RuleStand("p", "1", read.digest, 1)

    /** Allein `blf_process_instance` mit Schlüssel `instance_id` und dem Index der fälligen Instanzen. */
    private val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<TypedValue>, lock: LockMode): Record? =
            rows[(key.single() as TypedValue.Text).value]

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            rows[(record.fields.getValue("instance_id") as TypedValue.Text).value] = record
        }

        override fun update(tx: Transaction, tenantId: TenantId?, table: String, key: List<TypedValue>, expected: Record, changes: Record): Boolean {
            val id = (key.single() as TypedValue.Text).value
            val row = rows[id] ?: return false
            if (expected.fields.any { (column, value) -> row.fields[column] != value }) return false
            rows[id] = Record(row.fields + changes.fields)
            return true
        }

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            throw UnsupportedOperationException()

        override fun delete(
            tx: Transaction,
            tenantId: TenantId?,
            table: String,
            key: List<TypedValue>,
            expected: Record,
        ): Boolean = throw UnsupportedOperationException()

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
            throw UnsupportedOperationException()

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage = RecordPage(
            rows.values.filter {
                it.fields["status"] == query.equals.single() &&
                    (it.fields.getValue("next_run_at") as TypedValue.Integer).value <= (query.to!!.value as TypedValue.Integer).value
            }.take(query.limit),
        )
    }

    private val appended = mutableListOf<AuditEventDraft>()
    private var thrown: RuntimeException = IllegalStateException("kein Befehl erwartet")

    private val handler = object : ProcessCommandHandler {
        override val commandType = "TEST_CMD"
        override val fields = emptyList<FieldDeclaration>()

        override fun execute(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, TypedValue>,
        ): CommandResult = throw thrown
    }

    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            val saved = rows.toMap()
            try {
                return work(object : Transaction {
                    override val scope = scope
                })
            } catch (failure: Throwable) {
                rows.clear()
                rows.putAll(saved)
                throw failure
            }
        }
    }

    private val kernel = ProcessKernel(
        unitOfWork = unitOfWork,
        tenants = object : TenantRegistry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) = Tenant(tenantId,
                TenantState.ACTIVE, 1, Instant.EPOCH)

            override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

            override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean =
                error("nicht gebraucht")

            override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
                listed += state
                return listOf(Tenant(tenant, TenantState.ACTIVE, 1,
                    Instant.EPOCH)).filter { state == null || it.state == state }
            }
        },
        records = records,
        catalog = object : CatalogView {
            override fun snapshot(typeId: String): SchemaSnapshot? = null

            override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(stand)

            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) = RuleStandContent(stand, read.canonical)
        },
        evaluation = StepEvaluation { _, _, _, _, _, correlationId ->
            evaluations++
            correlations += correlationId
            StepInputs(true, UUID.randomUUID(), emptyMap())
        },
        handlers = listOf(handler),
        audit = object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                appended += events
            }
        },
        clock = Clock { now },
    )

    @Test
    fun `eine abgelaufene Uebernahme fuehrt keinen Schritt aus, die neue schon`() {
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val stale = kernel.claim(tenant).single()
        now = now.plus(Duration.ofSeconds(301))
        val current = kernel.claim(tenant).single()

        assertEquals(StepOutcome.DISCARDED, kernel.step(stale))
        assertEquals(0, evaluations, "ohne gültige Lease keine Auswertung")
        assertEquals(TypedValue.Text("check"), rows.values.single().fields["current_step"])
        assertEquals(StepOutcome.STEPPED, kernel.step(current))
        assertEquals(TypedValue.Text("COMPLETED"), rows.values.single().fields["status"])
        assertEquals(listOf("c"), correlations, "die Auswertung erhält die correlationId der Instanz")
    }

    @Test
    fun `die Instanz haelt das Objekt, das Ereignis und den Zeitpunkt aus der Zeile`() {
        val objectId = UUID.randomUUID()
        val entry = Events.objectChanged(objectId, "identity", "CREATED", "corr-1", now)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        val fields = rows.values.single().fields
        assertEquals(
            listOf(objectId.toString(), entry.eventId.toString(), now.toString(), "corr-1"),
            listOf("subject_id", "trigger_event_id", "trigger_occurred_at", "correlation_id").map { (fields.getValue(it) as TypedValue.Text).value },
        )
    }

    @Test
    fun `ein Ereignis eines anderen Typs und eines anderen Objekttyps legen keine Instanz an`() {
        val otherEvent = Events.entry("RecertificationEscalated.v1", UUID.randomUUID(), mapOf("campaignId" to "x"), "c", now)
        val otherType = Events.objectChanged(UUID.randomUUID(), "role", "CREATED", "c", now)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, otherEvent)
            kernel.start(tx, tenant, otherType)
        }

        assertEquals(emptyMap<String, Record>(), rows)
    }

    @Test
    fun `ein RoleAssignmentChanged erreicht den Typfilter und legt keine Instanz einer ObjectChanged-Definition an`() {
        val identityId = UUID.randomUUID()
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to identityId.toString()), "c", now,
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(emptyMap<String, Record>(), rows, "Objekt identity und kein change: allein der Typ hält es ab")
    }

    @Test
    fun `trigger_occurred_at kommt unverkuerzt aus dem Feld der Zeile, nicht aus dem Umschlag`() {
        val exact = Instant.parse("2026-12-01T10:00:00.123456Z")
        val entry = Events.entry(
            "ObjectChanged.v2", UUID.randomUUID(), mapOf("typeId" to "identity", "change" to "CREATED"), "c", exact,
            envelopeOccurredAt = Instant.parse("2026-12-01T10:00:00.123Z"),
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(TypedValue.Text(exact.toString()), rows.values.single().fields["trigger_occurred_at"])
    }

    @Test
    fun `der Lauf ueber alle Mandanten fragt allein die aktiven`() {
        kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants)

        assertEquals(listOf<TenantState?>(TenantState.ACTIVE), listed)
    }

    private val rejection = AuditEventDraft(
        tenantId = tenant, auditId = UUID(0, 1), actor = Actor("system", "process"), action = "object.update",
        objectRef = ObjectRef("OBJECT", "group", "g", null), occurredAt = now, correlationId = "c",
        outcome = "REJECTED", reasonCode = "OBJECT_NOT_FOUND",
    )

    /** Der Schritt `apply` der Definition `act`: der Handler wirft [thrown]; Ergebnis des ersten Versuchs. */
    private fun rejectedAttempt(): StepOutcome {
        val event = Events.objectChanged(UUID.randomUUID(), "group", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        return kernel.step(kernel.claim(tenant).single())
    }

    @Test
    fun `eine Abweisung mit Ereignis erfasst es in eigener Transaktion, der Schritt wird wiederholt`() {
        thrown = CommandRejected("OBJECT_NOT_FOUND", rejection)

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(listOf(rejection), appended)
        assertEquals(TypedValue.Text("RUNNING"), rows.values.single().fields["status"])
    }

    @Test
    fun `eine Abweisung ohne Ereignis erfasst keines, der Schritt wird dennoch wiederholt`() {
        thrown = CommandRejected("OBJECT_NOT_FOUND")

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(emptyList<AuditEventDraft>(), appended)
        assertEquals(TypedValue.Text("RUNNING"), rows.values.single().fields["status"])
    }

    @Test
    fun `eine andere Ausnahme des Handlers erfasst kein Ereignis`() {
        thrown = IllegalStateException("Ausfall")

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(emptyList<AuditEventDraft>(), appended)
    }
}
