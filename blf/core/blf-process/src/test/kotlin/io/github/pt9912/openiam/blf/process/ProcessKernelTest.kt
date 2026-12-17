package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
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
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

/** Prozesskern mit Datensätzen im Speicher: Anlage, Übernahme mit Lease, Schritte, Wiederholung und Abweisung. */
class ProcessKernelTest {
    private val tenant = TenantId("t1")
    private var now = Instant.parse("2026-12-01T10:00:00Z")
    private val rows = mutableMapOf<String, Record>()
    private val expectedEvents = mutableMapOf<UUID, Record>()
    private val commands = mutableMapOf<CommandKey, CommandReplay>()
    private val lockOrder = mutableListOf<String>()
    private val completedTransactions = mutableListOf<Transaction>()
    private val cleanupTransactions = mutableListOf<Transaction>()
    private val conflictsAt = ArrayDeque<CounterMode>()
    private var revision = 0L
    private val ledger = object : CommandLedger {
        override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?): CommandReplay? {
            lockOrder += "ledger"
            return commands[key]
        }

        override fun record(
            tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>,
        ) {
            check(content == null)
            commands[key] = replay
        }

        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) =
            error("Prozessschritte löschen keine Objektdigests")

        override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
            cleanupTransactions += tx
            commands.keys.removeAll { it.tenantId == tenantId && it.caller == caller }
        }
    }
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            check(counter == CounterKey.Rights)
            lockOrder += mode.name
            if (conflictsAt.firstOrNull() == mode) {
                conflictsAt.removeFirst()
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            if (mode == CounterMode.ADVANCE) revision++
            return revision
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }
    private var evaluations = 0
    private var evaluationFailure: BlfException? = null
    private val correlations = mutableListOf<String>()
    private val listed = mutableListOf<TenantState?>()

    private val assignmentFields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true),
        FieldDeclaration("roleId", AttributeType.UUID, required = true))

    private fun assignmentProcess(id: String, type: String, command: String) =
        """{"id": "$id", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "$type"},
        "steps": [{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "$command", "fields": {
          "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
          "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}
        }}, {"stepId": "after", "type": "APPLY_COMMAND", "commandType": "TEST_CMD", "fields": {}}]}"""

    private val read = RulePackageReader.read(
        """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity", "group", "role", "timer", "awaits"],
        "rules": [{"ruleId": "r", "typeId": "identity", "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
        "processes": [{"id": "d", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
        "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"}]},
        {"id": "timer", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "timer"},
        "steps": [{"stepId": "wait", "type": "WAIT_FOR_TIMER", "durationSeconds": "3"}]},
        {"id": "awaits", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "awaits", "change": "CREATED"},
        "steps": [{"stepId": "first", "type": "WAIT_FOR_EVENT", "eventType": "ObjectChanged.v2",
                   "change": "UPDATED", "timeoutSeconds": "5"},
                  {"stepId": "second", "type": "WAIT_FOR_EVENT", "eventType": "ObjectChanged.v2",
                   "change": "UPDATED", "timeoutSeconds": "5"}]},
        ${assignmentProcess("act", "group", "END_ASSIGNMENT")},
        ${assignmentProcess("assign", "role", "ASSIGN_ROLE")}]}""".toByteArray(),
        ProcessDeclarations(listOf(CommandDeclaration("TEST_CMD", emptyList()),
            CommandDeclaration("END_ASSIGNMENT", assignmentFields), CommandDeclaration("ASSIGN_ROLE", assignmentFields))),
    )
    private val stand = RuleStand("p", "1", read.digest, 1)

    /** Instanzen und erwartete Ereignisse der Testtransaktion. */
    private val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record? =
            if (table == ProcessKernel.TABLE) rows[(key.single() as RecordValue.Uuid).value.toString()] else null

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            rows[(record.fields.getValue("instance_id") as RecordValue.Uuid).value.toString()] = record
        }

        override fun update(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record): Boolean {
            val id = (key.single() as RecordValue.Uuid).value.toString()
            val row = rows[id] ?: return false
            if (expected.fields.any { (column, value) -> row.fields[column] != value }) return false
            rows[id] = Record(row.fields + changes.fields)
            if (changes.fields["status"] == TypedValue.Text("COMPLETED")) completedTransactions += tx
            return true
        }

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            expectedEvents.putIfAbsent((record.fields["event_id"] as RecordValue.Uuid).value, record) == null

        override fun delete(
            tx: Transaction,
            tenantId: TenantId?,
            table: String,
            key: List<RecordValue>,
            expected: Record,
        ): Boolean = throw UnsupportedOperationException()

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
            throw UnsupportedOperationException()

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            val matching = when (query.index) {
                "blf_process_instance_correlation" -> rows.values.filter {
                    listOf(it.fields["correlation_id"], it.fields["status"]) == query.equals
                }
                "blf_expected_event_correlation" -> expectedEvents.values.filter {
                    listOf(it.fields["correlation_id"]) == query.equals
                }
                else -> rows.values.filter {
                    it.fields["status"] == query.equals.single() &&
                        (it.fields.getValue("next_run_at") as RecordValue.DateTime).value <=
                            (query.to!!.value as RecordValue.DateTime).value
                }
            }
            return RecordPage(matching.take(query.limit))
        }
    }

    private val appended = mutableListOf<AuditEventDraft>()
    private var thrown: RuntimeException? = IllegalStateException("kein Befehl erwartet")
    private var handlerCalls = 0
    private val handlerInputs = mutableListOf<Pair<String, Map<String, TypedValue>>>()
    private var roleId = UUID(0, 2)

    private fun handler(type: String, declaration: List<FieldDeclaration>) = object : ProcessCommandHandler {
        override val commandType = type
        override val fields = declaration

        override fun execute(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, TypedValue>,
        ): CommandResult {
            handlerCalls++
            handlerInputs += type to fields
            thrown?.let { throw it }
            return CommandResult(CommandResult.Outcome.APPLIED, UUID(0, 5))
        }
    }

    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            val saved = rows.toMap()
            val savedCommands = commands.toMap()
            val savedRevision = revision
            try {
                return work(object : Transaction {
                    override val scope = scope
                })
            } catch (failure: Throwable) {
                rows.clear()
                rows.putAll(saved)
                commands.clear()
                commands.putAll(savedCommands)
                revision = savedRevision
                throw failure
            }
        }
    }

    private val kernel = kernel()

    private fun kernel(
        attempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
        modes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
    ) = ProcessKernel(
        unitOfWork = unitOfWork,
        tenants = object : TenantRegistry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant {
                lockOrder += "tenant"
                return Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH)
            }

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
        evaluation = StepEvaluation { _, _, ref, _, _, correlationId ->
            evaluations++
            evaluationFailure?.let { throw it }
            correlations += correlationId
            val values = if (ref.stepId == "apply") mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
                "roleId" to TypedValue.Text(roleId.toString())) else emptyMap()
            StepInputs(true, UUID.randomUUID(), values)
        },
        handlers = listOf(
            handler("TEST_CMD", emptyList()),
            handler("END_ASSIGNMENT", assignmentFields),
            handler("ASSIGN_ROLE", assignmentFields),
        ),
        audit = ProcessStepAudit(object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                appended += events
            }
        }),
        clock = Clock { now },
        ledger = ledger,
        counters = counters,
        transactionAttempts = attempts,
        commandModes = modes,
    )

    /** @spec SPEC-454 Nr. 3 c) und Nr. 11 */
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

    /**
     * @spec SPEC-124
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `die Instanz haelt das Objekt, das Ereignis und den Zeitpunkt aus der Zeile`() {
        val objectId = UUID.randomUUID()
        val entry = Events.objectChanged(objectId, "identity", "CREATED", "corr-1", now)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        val fields = rows.values.single().fields
        assertEquals(
            listOf(RecordValue.Uuid(objectId), RecordValue.Uuid(entry.eventId), RecordValue.DateTime(now), TypedValue.Text("corr-1")),
            listOf("subject_id", "trigger_event_id", "trigger_occurred_at", "correlation_id").map(fields::getValue),
        )
    }

    /** @spec SPEC-462 Nr. 2 a) */
    @Test
    fun `ein Ereignis eines anderen Typs und eines anderen Objekttyps legen keine Instanz an`() {
        val otherEvent = Events.entry("RecertificationEscalated.v1", UUID.randomUUID(), mapOf("campaignId" to "x"), "c", now)
        val otherType = Events.objectChanged(UUID.randomUUID(), "device", "CREATED", "c", now)

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, otherEvent)
            kernel.start(tx, tenant, otherType)
        }

        assertEquals(emptyMap<String, Record>(), rows)
    }

    /**
     * @spec SPEC-462 Nr. 2 a)
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `ein RoleAssignmentChanged erreicht den Typfilter und legt keine Instanz einer ObjectChanged-Definition an`() {
        val identityId = UUID.randomUUID()
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to identityId.toString()), "c", now,
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(emptyMap<String, Record>(), rows, "Objekt identity und kein change: allein der Typ hält es ab")
    }

    /**
     * @spec SPEC-462 Nr. 6 c)
     * @spec SPEC-124
     */
    @Test
    fun `trigger_occurred_at kommt unverkuerzt aus dem Feld der Zeile, nicht aus dem Umschlag`() {
        val exact = Instant.parse("2026-12-01T10:00:00.123456Z")
        val entry = Events.entry(
            "ObjectChanged.v2", UUID.randomUUID(), mapOf("typeId" to "identity", "change" to "CREATED"), "c", exact,
            envelopeOccurredAt = Instant.parse("2026-12-01T10:00:00.123Z"),
        )

        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, entry) }

        assertEquals(RecordValue.DateTime(exact), rows.values.single().fields["trigger_occurred_at"])
    }

    /**
     * Der Lauf listet allein aktive Mandanten; die Spezifikation nennt „ohne die in DELETED“.
     *
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `der Lauf ueber alle Mandanten fragt allein die aktiven`() {
        kernel.runDue(BackgroundWork.PROCESS_STEP, WorkScope.AllTenants)

        assertEquals(listOf<TenantState?>(TenantState.ACTIVE), listed)
    }

    /** @spec SPEC-454 Nr. 3 b), c) und d) */
    @Test
    fun `advance beendet nur die adressierte faellige Instanz und setzt keine Timerlease`() {
        val timer = Events.objectChanged(UUID.randomUUID(), "timer", "CREATED", "timer-1", now)
        val unrelated = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "other", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, timer)
            kernel.start(tx, tenant, unrelated)
        }
        val ref = ref("timer")
        val response = kernel.advance(ref)
        assertEquals(ProcessNext.WAIT, response.next)
        assertEquals(Duration.ofSeconds(3), response.delay)
        assertEquals(TypedValue.Integer(0), rows[ref.instanceId.toString()]?.fields?.get("lease_version"))
        assertEquals(TypedValue.Integer(0), rows[ref.instanceId.toString()]?.fields?.get("step_attempts"))
        now = now.plusSeconds(3)
        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
        assertEquals(TypedValue.Text("RUNNING"), rows[ref("d").instanceId.toString()]?.fields?.get("status"))
        assertEquals(0, evaluations)
    }

    /** @spec SPEC-462 Nr. 6 a), b) und c) */
    @Test
    fun `vorgemerktes Ereignis wird einmal verbraucht und Wiederzustellung weckt nicht erneut`() {
        val trigger = Events.objectChanged(UUID.randomUUID(), "awaits", "CREATED", "events", now)
        val awaited = Events.objectChanged(UUID.randomUUID(), "identity", "UPDATED", "events", now.plusSeconds(1))
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, awaited)
            kernel.start(tx, tenant, trigger)
        }
        val ref = ref("awaits")
        assertEquals(ProcessNext.CONTINUE, kernel.advance(ref).next)
        val wait = kernel.advance(ref)
        assertEquals(ProcessNext.WAIT, wait.next)
        assertEquals(Duration.ofSeconds(5), wait.delay)
        now = now.plusSeconds(1)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, awaited) }
        assertEquals(Duration.ofSeconds(4), kernel.advance(ref).delay)
        now = now.plusSeconds(4)
        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
        assertEquals(TypedValue.Text("FAILED"), rows[ref.instanceId.toString()]?.fields?.get("status"))
    }

    /**
     * Der Fall deckt `POLICY_UNAVAILABLE`, nicht `POLICY_LIMIT_EXCEEDED`.
     *
     * @spec SPEC-454 Nr. 3 c)
     * @spec SPEC-124
     */
    @Test
    fun `voruebergehend unlesbare Policy verbraucht keinen Schrittversuch`() {
        val trigger = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "policy", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, trigger) }
        val ref = ref("d")
        evaluationFailure = BlfException(ErrorCode.POLICY_UNAVAILABLE)
        assertEquals(ProcessNext.WAIT, kernel.advance(ref).next)
        assertEquals(TypedValue.Integer(0), rows[ref.instanceId.toString()]?.fields?.get("step_attempts"))
        evaluationFailure = null
        now = now.plusSeconds(3)
        assertEquals(ProcessNext.DONE, kernel.advance(ref).next)
    }

    private fun ref(definitionId: String): ProcessExecutionRef {
        val row = rows.values.single { it.fields["definition_id"] == TypedValue.Text(definitionId) }
        return ProcessExecutionRef(tenant, (row.fields["instance_id"] as RecordValue.Uuid).value,
            (row.fields["correlation_id"] as TypedValue.Text).value)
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

    /**
     * Die Sperrmodi je Versuch und die Stellung der Sperre der Aufzeichnung hinter dem Mandantensatz gelten so im Code;
     * die Spezifikation nennt den Rechtezähler vor dem Mandantensatz (SPEC-386 Nr. 6), nicht die Sperre der
     * Aufzeichnung in dieser Reihe und nicht den Modus je Befehl.
     *
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-443 Nr. 6 a) und c)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `END_ASSIGNMENT wiederholt unter SHARED und entfernt die Aufzeichnung im Abschlusscommit`() =
        assertCommandReplay(
            "group", "END_ASSIGNMENT", firstMode = "ADVANCE", expectedRevision = 1L,
            replayLocks = listOf("ADVANCE", "tenant", "ledger", "SHARED", "tenant", "ledger"),
        )

    /**
     * Die Sperrmodi je Versuch und die Stellung der Sperre der Aufzeichnung hinter dem Mandantensatz gelten so im Code;
     * die Spezifikation nennt den Rechtezähler vor dem Mandantensatz (SPEC-386 Nr. 6), nicht die Sperre der
     * Aufzeichnung in dieser Reihe und nicht den Modus je Befehl.
     *
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-443 Nr. 6 a) und c)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `ASSIGN_ROLE wiederholt ohne zweiten Handler und entfernt die Aufzeichnung im Abschlusscommit`() =
        assertCommandReplay(
            "role", "ASSIGN_ROLE", firstMode = "SHARED", expectedRevision = 0L,
            replayLocks = listOf("SHARED", "tenant", "ledger"),
        )

    private fun assertCommandReplay(
        typeId: String,
        commandType: String,
        firstMode: String,
        expectedRevision: Long,
        replayLocks: List<String>,
    ) {
        thrown = null
        val event = Events.objectChanged(UUID.randomUUID(), typeId, "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        val first = kernel.claim(tenant).single()
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, kernel.step(first))
        assertEquals(listOf(firstMode, "tenant", "ledger"), lockOrder)
        assertEquals(expectedRevision, revision)
        val command = CommandKey(tenant, CommandCaller.Process(first.instanceId),
            "ProcessCommands.execute", "${first.instanceId}:apply:0")
        val expected = CommandReplay(emptyList(),
            """{"outcome":"APPLIED","resourceId":"00000000-0000-0000-0000-000000000005"}""")
        assertEquals(mapOf(command to expected), commands)
        val effect = commandType to mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf(effect), handlerInputs)

        reopenApply(first)
        roleId = UUID(0, 3)
        thrown = IllegalStateException("bereits ausgeführter Handler")
        val retry = kernel.claim(tenant).single()
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, kernel.step(retry))
        assertEquals(replayLocks, lockOrder)
        assertEquals(expectedRevision, revision, "die Wiederholung schreibt keinen weiteren Rechtestand")
        assertEquals(listOf(effect), handlerInputs)
        assertEquals(1, evaluations)
        assertEquals(mapOf(command to expected), commands)

        thrown = null
        assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single()))
        assertEquals(listOf(effect, "TEST_CMD" to emptyMap<String, TypedValue>()), handlerInputs)
        assertEquals(TypedValue.Text("COMPLETED"), rows.getValue(first.instanceId.toString()).fields["status"])
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertSame(completedTransactions.single(), cleanupTransactions.single())
    }

    /** Die Fixture macht denselben Systembefehl nach belegter Erstwirkung erneut fällig. */
    private fun reopenApply(first: ProcessInstance) {
        val id = first.instanceId.toString()
        rows[id] = Record(rows.getValue(id).fields + ("current_step" to TypedValue.Text("apply")))
    }

    /**
     * Verlangt die Sperrwahl für einen Befehl mit seinen ausgewerteten Feldern `ADVANCE`, beginnt der Schritt nach der
     * geteilten Sperre neu und erhöht den Rechtezähler als erste Anweisung; der Handler läuft einmal. Die Wiederholung
     * mit Aufzeichnung wertet nichts aus und sperrt geteilt.
     *
     * @spec SPEC-386 Nr. 6
     * @spec SPEC-401 Nr. 3 c)
     */
    @Test
    fun `ein Befehl mit verlangtem ADVANCE beginnt erhoehend neu und laeuft einmal`() {
        thrown = null
        val asked = mutableListOf<Pair<String, Map<String, TypedValue>>>()
        val advancing = kernel(modes = { _, tenantId, commandType, fields ->
            assertEquals(tenant, tenantId)
            asked += commandType to fields
            if (commandType == "ASSIGN_ROLE") CounterMode.ADVANCE else null
        })
        val event = Events.objectChanged(UUID.randomUUID(), "role", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> advancing.start(tx, tenant, event) }
        val first = advancing.claim(tenant).single()
        lockOrder.clear()

        assertEquals(StepOutcome.STEPPED, advancing.step(first))

        assertEquals(listOf("SHARED", "tenant", "ledger", "ADVANCE", "tenant", "ledger"), lockOrder)
        assertEquals(1L, revision)
        assertEquals(1, handlerCalls)
        val fields = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf("ASSIGN_ROLE" to fields, "ASSIGN_ROLE" to fields), asked)

        reopenApply(first)
        val retry = advancing.claim(tenant).single()
        lockOrder.clear()
        assertEquals(StepOutcome.STEPPED, advancing.step(retry))
        assertEquals(listOf("SHARED", "tenant", "ledger"), lockOrder)
        assertEquals(1L, revision)
        assertEquals(1, handlerCalls)
    }

    /**
     * Das Umschalten der Sperre des Rechtezählers von `ADVANCE` auf `SHARED` bei der Wiederholung gilt so im Code; die
     * Spezifikation nennt die vorab bestimmte Sperre mit Neubeginn bei Abweichung, nicht das Umschalten zwischen den
     * beiden Modi.
     *
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Konflikte vor und nach Replay-Umschalten teilen das Limit von zwei Versuchen`() {
        val limited = kernel(attempts = 2)
        thrown = null
        val event = Events.objectChanged(UUID.randomUUID(), "group", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> limited.start(tx, tenant, event) }
        val first = limited.claim(tenant).single()
        assertEquals(StepOutcome.STEPPED, limited.step(first))
        reopenApply(first)
        val retry = limited.claim(tenant).single()
        lockOrder.clear()
        conflictsAt += listOf(CounterMode.ADVANCE, CounterMode.SHARED)

        assertEquals(StepOutcome.RETRY, limited.step(retry))
        assertEquals(listOf("ADVANCE", "ADVANCE", "tenant", "ledger", "SHARED", "SHARED", "tenant"), lockOrder)
        assertEquals(1L, revision)
        assertEquals(1, handlerCalls)
        assertEquals(TypedValue.Text("apply"), rows.getValue(first.instanceId.toString()).fields["current_step"])
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine Abweisung mit Ereignis erfasst es in eigener Transaktion, der Schritt wird wiederholt`() {
        thrown = CommandRejected("OBJECT_NOT_FOUND", rejection)

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(listOf(rejection), appended)
        assertEquals(TypedValue.Text("RUNNING"), rows.values.single().fields["status"])
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine Abweisung ohne Ereignis erfasst keines, der Schritt wird dennoch wiederholt`() {
        thrown = CommandRejected("OBJECT_NOT_FOUND")

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(emptyList<AuditEventDraft>(), appended)
        assertEquals(TypedValue.Text("RUNNING"), rows.values.single().fields["status"])
    }

    /** @spec SPEC-401 Nr. 3 e) */
    @Test
    fun `eine andere Ausnahme des Handlers erfasst kein Ereignis`() {
        thrown = IllegalStateException("Ausfall")

        assertEquals(StepOutcome.RETRY, rejectedAttempt())

        assertEquals(emptyList<AuditEventDraft>(), appended)
    }

    /**
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-402 Nr. 8
     * @spec SPEC-124
     */
    @Test
    fun `eine Abweisung wegen eigener Vorteile oder fehlender Urheber fuehrt ohne Wiederholung nach FAILED`() {
        for (code in listOf("OWN_ADVANTAGE_REJECTED", "CAUSES_MISSING")) {
            rows.clear()
            appended.clear()
            thrown = CommandRejected(code, rejection)

            assertEquals(StepOutcome.FAILED, rejectedAttempt(), code)

            assertEquals(listOf(rejection), appended, code)
            val row = rows.values.single().fields
            assertEquals(TypedValue.Text("FAILED"), row["status"], code)
            assertEquals(TypedValue.Integer(1), row["step_attempts"], "ein einziger Versuch: $code")
        }
    }
}
