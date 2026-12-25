package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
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
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Step
import java.time.Instant
import java.util.UUID

/**
 * Aufbau der Fälle des Prozesskerns mit Datensätzen im Speicher: Doubles der Auswertung, der Handler, der Sperren und
 * des Audits, dazu die Hilfen für Start, ersten Versuch und vermerkte Ladeabweisungen.
 */
abstract class ProcessKernelFixture {
    protected val tenant = TenantId("t1")
    protected var now = Instant.parse("2026-12-01T10:00:00Z")
    protected val rows = mutableMapOf<String, Record>()
    protected val expectedEvents = mutableMapOf<UUID, Record>()
    protected val commands = mutableMapOf<CommandKey, CommandReplay>()
    protected val lockOrder = mutableListOf<String>()
    protected val completedTransactions = mutableListOf<Transaction>()
    protected val cleanupTransactions = mutableListOf<Transaction>()
    protected val conflictsAt = ArrayDeque<CounterMode>()

    /** Ist sie gesetzt, wirft das nächste `lock` des Rechtezählers sie einmal. */
    protected var counterFailure: RuntimeException? = null
    protected var revision = 0L
    protected val ledger = object : CommandLedger {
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
    protected val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
            if (counter is CounterKey.Package) {
                check(mode == CounterMode.SHARED)
                lockOrder += "package:${counter.packageId}"
                return 0
            }
            counterFailure?.let { counterFailure = null; throw it }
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
    protected var evaluations = 0
    protected var evaluationFailure: RuntimeException? = null

    /** Ist es wahr, werfen Auswertung, Handler und Sperrwahl ihre Ausnahme aus einem vermerkenden Ladevertrag. */
    protected var loadNoted = false
    protected val correlations = mutableListOf<String>()

    /** Zustand je Mandant; ein Mandant ohne Eintrag ist `ACTIVE`. */
    protected val tenantStates = linkedMapOf(tenant to TenantState.ACTIVE)

    /** Mandant je Instanz aus `insert`; eine Instanz ohne Eintrag gehört [tenant]. */
    private val rowTenants = mutableMapOf<String, TenantId?>()

    protected val assignmentFields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true),
        FieldDeclaration("roleId", AttributeType.UUID, required = true))

    protected fun assignmentProcess(id: String, type: String, command: String) =
        """{"id": "$id", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "$type"},
        "steps": [{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "$command", "fields": {
          "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
          "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}
        }}, {"stepId": "after", "type": "APPLY_COMMAND", "commandType": "TEST_CMD", "fields": {}}]}"""

    protected val read = RulePackageReader.read(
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
        ProcessDeclarations(listOf(CommandDeclaration("TEST_CMD", emptyList(), candidate = true),
            CommandDeclaration("END_ASSIGNMENT", assignmentFields, candidate = true),
            CommandDeclaration("ASSIGN_ROLE", assignmentFields, candidate = true))),
    )
    protected val stand = RuleStand("p", "1", read.digest, 1)

    /**
     * Instanzen und erwartete Ereignisse der Testtransaktion; ein eigener Fake, kein gebundenes Double. `find` kennt
     * die Indizes der Korrelation, erwarteten Ereignisse und des Instanzstarts, sonst die Fälligkeit.
     * Die vorbereiteten aktiven Definitionen gelten seit EPOCH und führen keine Abbruchfestlegung.
     */
    protected val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record? =
            when (table) {
                ProcessKernel.TABLE -> rows[(key.single() as RecordValue.Uuid).value.toString()]
                ProcessActivation.EFFECTIVE -> Record(mapOf(
                    "package_id" to key[0], "definition_id" to key[1],
                    "effective_from" to TypedValue.Text(Instant.EPOCH.toString()),
                ))
                else -> null
            }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            val id = (record.fields.getValue("instance_id") as RecordValue.Uuid).value.toString()
            rows[id] = record
            rowTenants[id] = tenantId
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
            if (table == ProcessActivation.ABORT) return RecordPage(emptyList())
            val matching = when (query.index) {
                "blf_process_instance_correlation" -> rows.values.filter {
                    listOf(it.fields["correlation_id"], it.fields["status"]) == query.equals
                }
                "blf_expected_event_correlation" -> expectedEvents.values.filter {
                    listOf(it.fields["correlation_id"]) == query.equals
                }
                ProcessKernel.START_INDEX -> rows.filter { (id, row) ->
                    rowTenants.getOrDefault(id, tenant) == tenantId && listOf(row.fields["start_key"]) == query.equals
                }.values
                else -> rows.filter { (id, row) ->
                    rowTenants.getOrDefault(id, tenant) == tenantId &&
                        row.fields["status"] == query.equals.single() &&
                        (row.fields.getValue("next_run_at") as RecordValue.DateTime).value <=
                            (query.to!!.value as RecordValue.DateTime).value
                }.values
            }
            return RecordPage(matching.take(query.limit))
        }
    }

    protected val appended = mutableListOf<AuditEventDraft>()
    protected var thrown: RuntimeException? = IllegalStateException("kein Befehl erwartet")
    protected var handlerCalls = 0
    protected val handlerInputs = mutableListOf<Pair<String, Map<String, ObjectValue>>>()
    protected var roleId = UUID(0, 2)

    /** Weitere Felder, die die Auswertung des Schritts `apply` liefert. */
    protected var extraValues: Map<String, ObjectValue> = emptyMap()

    /** Ergebnis jedes Handler-Aufrufs, das der Handler ohne [thrown] liefert. */
    protected var outcome: () -> CommandResult.Outcome = { CommandResult.Outcome.APPLIED }

    /**
     * Handler einer Befehlsart. Unter der Standwahl zählt und prüft `prepare` wie `execute`, `apply` liefert dessen
     * Ergebnis; beide Wege tragen dieselben Beobachtungen in [handlerCalls] und [handlerInputs].
     */
    protected fun handler(type: String, declaration: List<FieldDeclaration>) = object : ProcessCandidateCommandHandler {
        override val commandType = type
        override val fields = declaration

        override fun execute(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
        ): CommandResult {
            handlerCalls++
            handlerInputs += type to fields
            thrown?.let(::raise)
            return CommandResult(outcome(), UUID(0, 5))
        }

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            val result = execute(tx, context, fields)
            return Prepared(result.outcome, result)
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult =
            (prepared as Prepared).result
    }

    private class Prepared(override val outcome: CommandResult.Outcome, val result: CommandResult) :
        PreparedProcessCommand

    /**
     * Ports der Standwahl über ein unverändertes auslösendes Objekt: Die gesperrte Version ist die Ereignisversion 1,
     * ihre Herkunft liegt vor, beide Kandidaten werten wie [StepEvaluation] aus und ergeben denselben Weg.
     */
    protected val standwahl = StandwahlPorts(
        { _, tenantId, typeId, objectId -> ObjectInstance(tenantId, objectId, typeId, "1", 1, emptyMap()) },
        object : ObjectVersionProvenanceStore {
            override fun read(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
                throughVersion: Long,
            ) = (fromVersion..throughVersion).map { version ->
                ObjectVersionWithProvenance(
                    ObjectInstance(tenantId, objectId, typeId, "1", version, emptyMap()),
                    ObjectVersionProvenance(Events.CAUSES),
                )
            }

            override fun record(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
                provenance: ObjectVersionProvenance,
            ) = error("nicht erwartet")
        },
        withCandidateCauses(
            { _, _, ref, _, _, correlationId -> CandidateStepInputs(inputs(ref.stepId, correlationId)) },
        ) { ref, _ -> subjectReads(step(ref), causes = Events.CAUSES) },
    )

    /** Der Schritt der Kennung in [ref]; ein Paket eines Falls trägt unter derselben Kennung dieselben Felder. */
    private fun step(ref: StepRef): Step =
        read.content.processes.flatMap { it.steps }.first { it.stepId == ref.stepId }

    /** Auswertung eines Schritts; [evaluations] und [correlations] halten jeden Aufruf. */
    protected fun inputs(stepId: String, correlationId: String): StepInputs {
        evaluations++
        evaluationFailure?.let(::raise)
        correlations += correlationId
        val values = if (stepId == "apply") mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(roleId.toString())) + extraValues else emptyMap()
        return StepInputs(true, UUID.randomUUID(), values)
    }

    /** Urheberausgabe der Auswertung am gespeicherten Objekt. */
    protected var storedReads: (StepRef) -> StepReadCauses = { subjectReads(step(it), causes = Events.CAUSES) }

    protected val unitOfWork = object : UnitOfWork {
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

    protected val kernel = kernel()

    protected fun kernel(
        attempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
        loaded: RuleStand = stand,
        stored: String = read.canonical,
        modes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
        ports: StandwahlPorts? = standwahl,
        events: List<EventTypeDeclaration> = emptyList(),
        bound: List<ProcessCommandHandler> = listOf(
            handler("TEST_CMD", emptyList()),
            handler("END_ASSIGNMENT", assignmentFields),
            handler("ASSIGN_ROLE", assignmentFields),
        ),
        evaluation: StepEvaluation =
            withCauses({ _, _, ref, _, _, correlationId -> inputs(ref.stepId, correlationId) }) { storedReads(it) },
        state: () -> LifecycleState = { LifecycleState.READY },
    ) = ProcessKernel(
        unitOfWork = unitOfWork,
        tenants = object : TenantRegistry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant {
                lockOrder += "tenant"
                return Tenant(tenantId, tenantStates[tenantId] ?: TenantState.ACTIVE, 1, Instant.EPOCH)
            }

            override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

            override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean =
                error("nicht gebraucht")

            override fun list(tx: Transaction, state: TenantState?): List<Tenant> =
                tenantStates.map { (id, current) -> Tenant(id, current, 1, Instant.EPOCH) }
                    .filter { state == null || it.state == state }
        },
        records = records,
        catalog = object : CatalogView {
            override fun snapshot(typeId: String): SchemaSnapshot? = null

            override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(loaded)

            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
                RuleStandContent(loaded, stored)
        },
        evaluation = evaluation,
        handlers = bound,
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
        standwahl = ports,
        eventTypes = events,
        state = state,
    )


    /** Stand des Pakets "p" in Version "1" mit dem Digest der kanonischen Form von [text], und diese Form. */
    protected fun digested(text: String): Pair<RuleStand, String> {
        check(text != read.canonical) { "der Fall ändert den Inhalt nicht" }
        val envelope = PackageEnvelope.read(text.toByteArray())
        return RuleStand("p", "1", envelope.digest, 1) to envelope.canonical
    }

    protected fun startWith(loaded: RuleStand, stored: String) {
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel(loaded = loaded, stored = stored).start(tx, tenant, event)
        }
    }

    protected val rejection = AuditEventDraft(
        tenantId = tenant, auditId = UUID(0, 1), actor = Actor("system", "process"), action = "object.update",
        objectRef = ObjectRef("OBJECT", "group", "g", null), occurredAt = now, correlationId = "c",
        outcome = "REJECTED", reasonCode = "OBJECT_NOT_FOUND",
    )

    /** Der Schritt `apply` der Definition `act`: der Handler wirft [thrown]; Ergebnis des ersten Versuchs. */
    protected fun rejectedAttempt(): StepOutcome {
        val event = Events.objectChanged(UUID.randomUUID(), "group", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
        return kernel.step(kernel.claim(tenant).single())
    }

    /** Wirft [failure]; mit [loadNoted] aus einem Ladevertrag, der eine Ladeabweisung im Vorgang vermerkt. */
    protected fun raise(failure: RuntimeException): Nothing = when {
        !loadNoted -> throw failure
        failure is RejectedRulePackageLoad -> LoadRejections.rules { throw failure }
        failure is RejectedModelLoad -> LoadRejections.model { throw failure }
        else -> throw failure
    }
}
