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
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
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
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Step
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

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

    /** Ist sie gesetzt, wirft das nächste `lock` des Rechtezählers sie einmal. */
    private var counterFailure: RuntimeException? = null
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
        ProcessDeclarations(listOf(CommandDeclaration("TEST_CMD", emptyList(), candidate = true),
            CommandDeclaration("END_ASSIGNMENT", assignmentFields, candidate = true),
            CommandDeclaration("ASSIGN_ROLE", assignmentFields, candidate = true))),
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

    /**
     * Handler einer Befehlsart. Unter der Standwahl zählt und prüft `prepare` wie `execute`, `apply` liefert dessen
     * Ergebnis; beide Wege tragen dieselben Beobachtungen in [handlerCalls] und [handlerInputs].
     */
    private fun handler(type: String, declaration: List<FieldDeclaration>) = object : ProcessCandidateCommandHandler {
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

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, TypedValue>,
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
    private val standwahl = StandwahlPorts(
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
        { _, _, ref, _, _, correlationId -> CandidateStepInputs(inputs(ref.stepId, correlationId)) },
    )

    /** Auswertung eines Schritts; [evaluations] und [correlations] halten jeden Aufruf. */
    private fun inputs(stepId: String, correlationId: String): StepInputs {
        evaluations++
        evaluationFailure?.let { throw it }
        correlations += correlationId
        val values = if (stepId == "apply") mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(roleId.toString())) else emptyMap()
        return StepInputs(true, UUID.randomUUID(), values)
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

            override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(loaded)

            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
                RuleStandContent(loaded, stored)
        },
        evaluation = StepEvaluation { _, _, ref, _, _, correlationId -> inputs(ref.stepId, correlationId) },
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
     * @spec SPEC-041 d) beim Laden sind packageId und version des Inhalts die des Stands
     * @spec SPEC-041 e) Abweichung ist RULE_PACKAGE_INTEGRITY_FAILED
     */
    @Test
    fun `ein Stand mit anderem Paket oder anderer Version als sein Inhalt wird beim Laden abgewiesen`() {
        for (other in listOf(stand.copy(packageId = "q"), stand.copy(version = "2"))) {
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
            val failure = assertThrows<RejectedRulePackageLoad> {
                unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel(loaded = other).start(tx, tenant, event) }
            }
            assertEquals(
                RejectedStand(other.packageId, other.version, other.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                failure.rejectedStand to failure.code,
            )
        }
        assertEquals(emptyMap<String, Record>(), rows)
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel(loaded = stand).start(tx, tenant, event) }
        assertEquals(1, rows.size, "derselbe Inhalt unter seinem Stand legt die Instanz an")
    }

    /** Stand des Pakets "p" in Version "1" mit dem Digest der kanonischen Form von [text], und diese Form. */
    private fun digested(text: String): Pair<RuleStand, String> {
        check(text != read.canonical) { "der Fall ändert den Inhalt nicht" }
        val envelope = PackageEnvelope.read(text.toByteArray())
        return RuleStand("p", "1", envelope.digest, 1) to envelope.canonical
    }

    private fun startWith(loaded: RuleStand, stored: String) {
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel(loaded = loaded, stored = stored).start(tx, tenant, event)
        }
    }

    /**
     * (O): Eine Operation eines Feldausdrucks, die an dieser Stelle nicht zugelassen ist (`dateAdd` aus der
     * geschlossenen Menge, eine unbekannte), wird beim Laden wie ein falscher Digest abgewiesen, auch wenn der Digest
     * des Stands zur kanonischen Form passt: `RejectedRulePackageLoad` mit dem Stand und `RULE_PACKAGE_INTEGRITY_FAILED`.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation beim Laden wie falscher digest
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `eine nicht zugelassene Operation wird beim Laden mit Stand abgewiesen`() {
        val literal = """{"op":"literal","type":"UUID","value":"00000000-0000-0000-0000-000000000001"}"""
        for (op in listOf("dateAdd", "unbekannt")) {
            val (loaded, stored) = digested(read.canonical.replaceFirst(literal, """{"args":[],"op":"$op"}"""))
            val failure = assertThrows<RejectedRulePackageLoad> { startWith(loaded, stored) }
            assertEquals(
                RejectedStand("p", "1", loaded.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                failure.rejectedStand to failure.code, op,
            )
        }
        assertEquals(emptyMap<String, Record>(), rows)
    }

    /**
     * N-1: Eine nicht zugelassene Operation entscheidet neben einem anderen Verstoß, gleich welcher zuerst gelesen
     * wird. „davor“: Der Befehl `FREMD` fehlt in den Deklarationen, der Leser weist ihn vor dem Feldausdruck mit
     * `dateAdd` ab. „danach“: Die Regel `r` mit `dateAdd` steht vor dem Prozess mit `FREMD`. Ohne Operation ist
     * derselbe fehlende Befehl nicht ladbar.
     *
     * @spec SPEC-041 d) nicht zugelassene Operation neben anderem Verstoß
     * @spec LH-FA-14 Negative · Paket mit nicht zugelassenem Operator wird beim Laden abgelehnt
     */
    @Test
    fun `eine nicht zugelassene Operation neben anderem Verstoss wird mit Stand abgewiesen`() {
        val step = """"commandType":"TEST_CMD","fields":{}"""
        fun foreign(field: String) = """"commandType":"FREMD","fields":{"x":$field}"""
        val text = """{"op":"literal","type":"TEXT","value":"x"}"""
        val cells = mapOf(
            "davor" to read.canonical.replaceFirst(step, foreign("""{"args":[],"op":"dateAdd"}""")),
            "danach" to read.canonical.replaceFirst(step, foreign(text)).replace(
                """"ruleId":"r","typeId":"identity"}""",
                """"ruleId":"r","typeId":"identity","when":{"args":[],"op":"dateAdd"}}""",
            ),
        )
        for ((cell, changed) in cells) {
            check(changed.contains("dateAdd") && changed.contains("FREMD")) { cell }
            val (loaded, stored) = digested(changed)
            val failure = assertThrows<RejectedRulePackageLoad> { startWith(loaded, stored) }
            assertEquals(
                RejectedStand("p", "1", loaded.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
                failure.rejectedStand to failure.code, cell,
            )
        }
        val (loaded, stored) = digested(read.canonical.replaceFirst(step, foreign(text)))
        val failure = assertThrows<BlfException> { startWith(loaded, stored) }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        assertEquals(false, failure is RejectedRulePackageLoad)
    }

    /**
     * Der Konstruktor der Form ohne Standwahl liegt mit seiner Parameterliste und dem synthetischen Konstruktor mit
     * Standardwerten vor. Ein Kern daraus führt keine Befehlsart als `candidate`.
     *
     * Kein Satz der Spezifikation nennt die JVM-Signatur des Kerns.
     */
    @Test
    fun `der Kern behaelt den Konstruktor der Form ohne Standwahl`() {
        fun <T> port(type: Class<T>): T = type.cast(
            java.lang.reflect.Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, _, _ ->
                error("nicht erwartet")
            },
        )
        val types = arrayOf<Class<*>>(
            UnitOfWork::class.java, TenantRegistry::class.java, RecordStore::class.java, CatalogView::class.java,
            StepEvaluation::class.java, List::class.java, ProcessStepAudit::class.java, Clock::class.java,
            Int::class.javaPrimitiveType!!, kotlin.random.Random::class.java, Int::class.javaPrimitiveType!!,
            CommandLedger::class.java, CounterStore::class.java, List::class.java, ProcessExecution::class.java,
            Duration::class.java, ProcessCommandModes::class.java,
        )
        val handlers = listOf(handler("ASSIGN_ROLE", assignmentFields))
        val values = arrayOf<Any?>(
            unitOfWork, port(TenantRegistry::class.java), records, port(CatalogView::class.java),
            port(StepEvaluation::class.java), handlers, ProcessStepAudit(port(AuditWriter::class.java)), Clock { now },
            1, kotlin.random.Random.Default, 1, ledger, counters, emptyList<EventTypeDeclaration>(), null,
            Duration.ofDays(1), ProcessCommandModes { _, _, _, _ -> null },
        )
        val type = ProcessKernel::class.java
        val previous = type.getConstructor(*types)
        assertEquals(true, previous.isSynthetic, "verborgen für neuen Quelltext, bindbar für bestehende Aufrufer")
        val built = previous.newInstance(*values)
        assertEquals(false, built.declarations.command("ASSIGN_ROLE")?.candidate)

        val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
        val defaults = type.getConstructor(*types, Int::class.javaPrimitiveType!!, marker)
        assertEquals(true, defaults.isSynthetic)
        val defaulted = listOf(8, 9, 10, 14, 15, 16)
        val withDefaults = values.copyOf()
        defaulted.forEach { withDefaults[it] = if (it == 8 || it == 10) 0 else null }
        val mask = defaulted.fold(0) { bits, index -> bits or (1 shl index) }
        val fromDefaults = defaults.newInstance(*withDefaults, mask, null)
        assertEquals(false, fromDefaults.declarations.command("ASSIGN_ROLE")?.candidate)
    }

    /** Ein Paket mit einer Definition unter [trigger], deren einziger Schritt `ASSIGN_ROLE` anwendet. */
    private fun assigning(trigger: String): Pair<RuleStand, String> {
        val envelope = PackageEnvelope.read("""{"formatVersion": "1", "packageId": "p", "version": "1",
            "schemaRefs": ["identity"], "rules": [], "processes": [{"id": "a", "trigger": $trigger,
            "steps": [{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
              "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
              "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}}}]}]}"""
            .toByteArray())
        return RuleStand("p", "1", envelope.digest, 1) to envelope.canonical
    }

    /** `ASSIGN_ROLE` allein mit `execute`, ohne Vorbereitung und Anwendung. */
    private val plainAssign = object : ProcessCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = assignmentFields

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>):
            CommandResult {
            handlerInputs += commandType to fields
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    /**
     * Unter `ObjectChanged.v2` lädt der Kern eine Definition mit `APPLY_COMMAND` allein mit Standwahl und
     * Kandidaten-Handler. Mit einem Handler allein für `execute` oder ohne Standwahl ist die Befehlsart nicht
     * `candidate`, das Lesen weist die Definition mit `processDefinition` ab, und der Stand ist nicht ladbar; es entsteht
     * keine Instanz, und kein Handler läuft. Mit beidem entsteht die Instanz.
     *
     * @spec SPEC-401 Nr. 3 b) fehlende Bindung des Kandidaten-Handlers ist PROCESS_DEFINITION_INVALID
     * @spec SPEC-041 d) übrige Prüfung des Inhalts ist nicht ladbar ohne Stand
     */
    @Test
    fun `unter ObjectChanged laedt der Kern einen Befehl allein mit Standwahl und Kandidaten-Handler`() {
        val (loaded, stored) = assigning("""{"eventType": "ObjectChanged.v2", "typeId": "identity"}""")
        val simple = kernel(loaded = loaded, stored = stored, bound = listOf(plainAssign))
        val without = kernel(loaded = loaded, stored = stored, ports = null)
        for (bound in listOf(simple, without)) {
            assertEquals(false, bound.declarations.command("ASSIGN_ROLE")?.candidate)
            val read = assertThrows<PackageFormatException> {
                RulePackageReader.read(stored.toByteArray(), bound.declarations)
            }
            assertEquals("$.processes[0].steps[0].commandType" to true, read.path to read.processDefinition)
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
            val failure = assertThrows<BlfException> {
                unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> bound.start(tx, tenant, event) }
            }
            assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        }
        assertEquals(emptyMap<String, Record>(), rows)

        val candidate = kernel(loaded = loaded, stored = stored)
        assertEquals(true, candidate.declarations.command("ASSIGN_ROLE")?.candidate)
        val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> candidate.start(tx, tenant, event) }
        assertEquals(1, rows.size)
        assertEquals(emptyList<Pair<String, Map<String, TypedValue>>>(), handlerInputs)
    }

    /**
     * Unter einem anderen Auslöser lädt der Kern ohne Standwahl dieselbe Definition mit einem Handler allein für
     * `execute`, und der Schritt ruft `execute`.
     *
     * @spec SPEC-401 Nr. 4 Regeln anderer Auslöser gelten weiter
     */
    @Test
    fun `unter einem anderen Ausloeser laedt und fuehrt der Kern einen Befehl ohne Standwahl mit execute aus`() {
        val roleEvent = EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)
        val (loaded, stored) = assigning("""{"eventType": "RoleAssignmentChanged.v1"}""")
        val bound = kernel(loaded = loaded, stored = stored, ports = null, bound = listOf(plainAssign),
            events = listOf(roleEvent))
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", UUID.randomUUID(), mapOf("identityId" to UUID(0, 9).toString()), "c", now,
        )
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> bound.start(tx, tenant, entry) }

        assertEquals(StepOutcome.STEPPED, bound.step(bound.claim(tenant).single()))
        val effect = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf("ASSIGN_ROLE" to effect), handlerInputs)
    }

    /**
     * Schritt eines Kerns ohne Standwahl, dessen Paket mit fremden Deklarationen gelesen ist: `ASSIGN_ROLE` ist dort
     * `candidate`, der Auslöser ist `ObjectChanged.v2`. Hält die Instanz eine Ereignisversion fest, endet der Schritt
     * mit `EVALUATION_ERROR` als [StepSourceFailure], und `execute` läuft nicht. Ohne Ereignisversion ruft derselbe
     * Schritt `execute` mit den ausgewerteten Feldern.
     *
     * @spec SPEC-401 Nr. 3 b) Schritt unter Nr. 4 ohne Bindung folgt dem EVALUATION_ERROR-Pfad, nie execute
     * @spec SPEC-401 Nr. 3 b) Instanz ohne festgehaltene Ereignisversion behält execute
     */
    @Test
    fun `unter ObjectChanged endet ein Befehl ohne Standwahl mit Ereignisversion ohne execute`() {
        val (_, stored) = assigning("""{"eventType": "ObjectChanged.v2", "typeId": "identity"}""")
        val foreign = ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", assignmentFields, candidate = true)),
            emptyList())
        val definition = RulePackageReader.read(stored.toByteArray(), foreign).content.processes.single()
        val apply = definition.steps.single() as Step.ApplyCommand
        val commands = ProcessCommandStep(
            mapOf("ASSIGN_ROLE" to handler("ASSIGN_ROLE", assignmentFields)), null,
            ProcessCommandModes { _, _, _, _ -> null }, ledger, ProcessInstances(records),
            ProcessAwaiting(records, Clock { now }, Duration.ofDays(30), 1), records,
            object : AuditWriter {
                override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                    appended += events
                }
            },
            Clock { now }, { _, instance, ref -> inputs(ref.stepId, instance.correlationId) },
            { instance, step -> ProcessCommandContext(tenant, ProcessRef("p", "a", "1"), instance.instanceId,
                step.stepId, "${instance.instanceId}:${step.stepId}:0", null, instance.causes,
                instance.correlationId) },
            { _, _, _, _, _, _, _, _, _ -> error("keine Folgeinstanz erwartet") },
        )
        val instance = ProcessInstance(
            tenant, UUID(0, 7), "p", "a", "1", "d", UUID(0, 1), Events.CAUSES, "RUNNING", "c", "apply", emptyList(),
            0, 1, triggerObjectVersion = 1,
        )
        fun run(current: ProcessInstance) = unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            val key = CommandKey(tenant, CommandCaller.Process(current.instanceId), "ProcessCommands.execute",
                "${current.instanceId}:apply:0")
            commands.execute(tx, current, definition, apply, StepRef("p", "1", "d", "a", "apply"), key, null,
                CounterMode.SHARED)
        }
        thrown = null

        val failure = assertThrows<StepSourceFailure> { run(instance) }
        assertEquals(ErrorCode.EVALUATION_ERROR, (failure.failure as BlfException).code)
        assertEquals(0, handlerCalls)

        assertEquals(null, run(instance.copy(instanceId = UUID(0, 8), triggerObjectVersion = null)))
        assertEquals(1, handlerCalls)
        val effect = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
            "roleId" to TypedValue.Text(UUID(0, 2).toString()))
        assertEquals(listOf("ASSIGN_ROLE" to effect), handlerInputs)
    }

    /**
     * (U): Weist das Lesen den Inhalt aus einem Grund außerhalb der Prüfung beim Laden ab (ein Ereignistyp, den die
     * Deklarationen nicht führen), ist der Stand nicht ladbar: `RULE_SNAPSHOT_UNAVAILABLE` ohne Stand.
     *
     * @spec SPEC-041 d) übrige Prüfung des Inhalts ist nicht ladbar ohne Stand
     * @spec SPEC-463 Nr. 5
     */
    @Test
    fun `ein Ereignistyp ohne Deklaration macht den Stand nicht ladbar`() {
        val (loaded, stored) = digested(read.canonical.replace(
            """"change":"UPDATED","eventType":"ObjectChanged.v2","stepId":"first"""",
            """"eventType":"Fremd.v1","stepId":"first"""",
        ))
        val failure = assertThrows<BlfException> { startWith(loaded, stored) }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
        assertEquals(false, failure is RejectedRulePackageLoad)
    }

    /**
     * (F): Ein gespeicherter Text, der nicht in kanonischer Form vorliegt, wird beim Laden wie ein falscher Digest
     * abgewiesen, obwohl seine kanonische Form den Digest des Stands hat.
     *
     * @spec SPEC-041 d) kanonische Form gehört zur Prüfung beim Laden
     * @spec LH-FA-14 Negative · nach Freigabe manipulierter Stand wird beim Laden abgelehnt
     */
    @Test
    fun `ein gespeicherter Text ausser kanonischer Form wird beim Laden mit Stand abgewiesen`() {
        val spaced = read.canonical.replaceFirst(":", ": ")
        val failure = assertThrows<RejectedRulePackageLoad> { startWith(stand, spaced) }
        assertEquals(
            RejectedStand("p", "1", stand.digest) to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            failure.rejectedStand to failure.code,
        )
    }

    /**
     * Klasse fremder Ausnahmen im Schritt: Eine `RejectedRulePackageLoad` oder eine `BlfException` mit dem Code
     * `OWN_ADVANTAGE_REJECTED` aus einem anderen Vertrag (hier dem Rechtezähler) trägt weder Stand noch Code: Der
     * Schritt erfasst kein Ladeaudit, zählt den Versuch und wird wiederholt.
     *
     * @spec SPEC-041 i) Ladeabweisung allein aus dem Laden
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `Stand oder Code aus einem fremden Vertrag entscheiden den Schritt nicht`() {
        val failures = listOf(
            RejectedRulePackageLoad(RejectedStand("p", "1", stand.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.OWN_ADVANTAGE_REJECTED),
        )
        for (failure in failures) {
            rows.clear()
            appended.clear()
            val event = Events.objectChanged(UUID.randomUUID(), "identity", "CREATED", "c", now)
            unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.start(tx, tenant, event) }
            val claimed = kernel.claim(tenant).single()
            counterFailure = failure

            assertEquals(StepOutcome.RETRY, kernel.step(claimed), "${failure.code}")

            assertEquals(emptyList<AuditEventDraft>(), appended, "${failure.code}")
            val row = rows.values.single().fields
            assertEquals(TypedValue.Text("RUNNING"), row["status"], "${failure.code}")
            assertEquals(TypedValue.Integer(1), row["step_attempts"], "${failure.code}")
        }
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
        assertEquals(2, evaluations, "O und N je einmal im ersten Lauf, die Wiederholung wertet nicht aus")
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
