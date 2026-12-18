package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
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
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Standwahl des fälligen `APPLY_COMMAND` (SPEC-401 Nr. 4) am Prozesskern mit Datensätzen, Objektversionen und Herkunft
 * im Speicher. Die Definition prüft die Abteilung (`dept` gleich `berichte`), verzweigt und weist dann zu; die
 * Auswertung der Kandidaten liest `dept` für die Regel, `owner` für `identityId` (ohne `owner` die Kennung des Objekts)
 * und `role` für `roleId`. Der Handler weist mit `OWN_ADVANTAGE_REJECTED` ab, wenn ein Urheber die Identität des
 * Befehls trägt oder sein Principal in [blocked] steht; sonst wirft er [prepareFailure], wenn gesetzt, eine
 * `RejectedRulePackageLoad` aus einem Ladevertrag, der sie im Vorgang vermerkt. Die Auswertung
 * der Kandidaten wirft [chooseFailure], die Anwendung [applyFailure], wenn gesetzt.
 *
 * Die Definition [WEGE] verzweigt nach `t_cmd` bzw. `o_cmd`, je ein Befehl, danach ein Zeitgeberschritt; `o_cmd` nennt
 * als `identityId` stets [OTHER]. Damit prüfen die Fälle Wegwechsel und Rückwechselgrenze (e)).
 *
 * @spec SPEC-401 Nr. 4
 */
class ProcessStandwahlTest {
    private val tenant = TenantId("t1")
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val subject = UUID.fromString("00000000-0000-0000-0000-0000000000a2")
    private val role = UUID.fromString("00000000-0000-0000-0000-0000000000b1")
    private val otherRole = UUID.fromString("00000000-0000-0000-0000-0000000000b2")
    private val p1 = actor("p1", UUID.fromString("00000000-0000-0000-0000-0000000000a1"))
    private val p2 = actor("p2", subject)
    private val p3 = actor("p3", UUID.fromString("00000000-0000-0000-0000-0000000000a3"))

    private val rows = mutableMapOf<String, Record>()
    private var committed = mapOf<String, Record>()
    private val commands = mutableMapOf<CommandKey, CommandReplay>()
    private val lockOrder = mutableListOf<String>()
    private val versions = sortedMapOf<Long, ObjectVersionWithProvenance>()
    private val prepared = mutableListOf<CauseSet>()
    private val applied = mutableListOf<Map<String, TypedValue>>()
    private val executed = mutableListOf<Map<String, TypedValue>>()
    private val blocked = mutableSetOf<String>()
    private var prepareFailure: RuntimeException? = null
    private var chooseFailure: RuntimeException? = null
    private var applyFailure: RuntimeException? = null
    private var historyMissing = false

    /** Das nächste `PROCESS_STEP_SELECTION` scheitert einmal mit `PERSISTENCE_UNAVAILABLE`. */
    private var selectionFailure = false
    private val appended = mutableListOf<AuditEventDraft>()

    /** Schritte der Definition; ein Fall setzt [WEGE] vor dem ersten Start. */
    private var steps = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
          {"stepId": "route", "type": "BRANCH", "on": "check", "then": "assign", "otherwise": "END"},
          ${command("assign")}]"""

    private val read by lazy {
        RulePackageReader.read(
            """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"],
            "rules": [{"ruleId": "r", "typeId": "identity",
              "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
            "processes": [{"id": "d", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
            "steps": $steps}]}""".toByteArray(),
            ProcessDeclarations.of(listOf(Handler())),
        )
    }
    private val stand by lazy { RuleStand("p", "1", read.digest, 1) }

    private val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            if (table != ProcessKernel.TABLE) null else (key.single() as RecordValue.Uuid).value.toString().let { id ->
                if (lock == LockMode.EXCLUSIVE) lockOrder += "instance"
                rows[id]
            }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            rows[(record.fields.getValue("instance_id") as RecordValue.Uuid).value.toString()] = record
        }

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
            changes: Record,
        ): Boolean {
            val id = (key.single() as RecordValue.Uuid).value.toString()
            val row = rows[id] ?: return false
            if (expected.fields.any { (column, value) -> row.fields[column] != value }) return false
            rows[id] = Record(row.fields + changes.fields)
            return true
        }

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record) = true

        override fun delete(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
        ): Boolean = throw UnsupportedOperationException()

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
            throw UnsupportedOperationException()

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage =
            RecordPage(
                if (query.index == ProcessKernel.DUE_INDEX) rows.values.filter {
                    it.fields["status"] == query.equals.single() &&
                        (it.fields.getValue("next_run_at") as RecordValue.DateTime).value <= now
                } else emptyList(),
            )
    }

    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            committed = rows.toMap()
            val ledger = commands.toMap()
            try {
                return work(object : Transaction {
                    override val scope = scope
                })
            } catch (failure: Throwable) {
                rows.clear()
                rows.putAll(committed)
                commands.clear()
                commands.putAll(ledger)
                throw failure
            }
        }
    }

    /** Der Handler bereitet vor, ohne zu schreiben; `apply` und `execute` halten die Felder fest. */
    private inner class Handler : ProcessCandidateCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = listOf(
            FieldDeclaration("identityId", AttributeType.UUID, required = true),
            FieldDeclaration("roleId", AttributeType.UUID, required = true),
        )

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>,
        ): CommandResult {
            executed += fields
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            prepared += context.causes
            val identity = UUID.fromString((fields.getValue("identityId") as TypedValue.Text).value)
            if (context.causes.actors.any { it.identityId == identity || it.principalId in blocked }) {
                throw CommandRejected("OWN_ADVANTAGE_REJECTED")
            }
            prepareFailure?.let { failure ->
                if (failure is RejectedRulePackageLoad) LoadRejections.rules { throw failure } else throw failure
            }
            return object : PreparedProcessCommand {
                override val outcome = CommandResult.Outcome.APPLIED
                val values = fields
            }.also { lastPrepared = it to fields }
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            applyFailure?.let { throw it }
            applied += checkNotNull(lastPrepared).second
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    private var lastPrepared: Pair<PreparedProcessCommand, Map<String, TypedValue>>? = null

    private fun latest() = versions.getValue(versions.lastKey()).instance

    private fun dept(instance: ObjectInstance) = (instance.properties["dept"] as? TypedValue.Text)?.value

    private val candidates = ProcessCandidateEvaluation { _, _, step, candidate, _, _ ->
        chooseFailure?.let { throw it }
        val instance = candidate.instance
        fun read(attribute: String) = CandidateRead("identity", instance.id, instance.version, attribute)
        if (step.stepId == "check") {
            CandidateStepInputs(
                StepInputs(dept(instance) == "berichte", UUID.randomUUID(), emptyMap()),
                ruleDependencies = CandidateDependencies(listOf(read("dept"))),
            )
        } else {
            CandidateStepInputs(
                StepInputs(null, null, fieldsOf(instance, step.stepId)),
                fieldDependencies = mapOf(
                    "identityId" to CandidateDependencies(listOf(read("owner"))),
                    "roleId" to CandidateDependencies(listOf(read("role"))),
                ),
            )
        }
    }

    /** Felder eines Befehls; `o_cmd` nennt als `identityId` stets [OTHER]. */
    private fun fieldsOf(instance: ObjectInstance, stepId: String): Map<String, TypedValue> = mapOf(
        "identityId" to TypedValue.Text(
            if (stepId == "o_cmd") OTHER.toString()
            else (instance.properties["owner"] as? TypedValue.Text)?.value ?: instance.id.toString(),
        ),
        "roleId" to TypedValue.Text((instance.properties["role"] as? TypedValue.Text)?.value ?: role.toString()),
    )

    private val kernel = ProcessKernel(
        unitOfWork = unitOfWork,
        tenants = object : TenantRegistry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) =
                Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH)

            override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

            override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean =
                error("nicht gebraucht")

            override fun list(tx: Transaction, state: TenantState?): List<Tenant> = error("nicht gebraucht")
        },
        records = records,
        catalog = object : CatalogView {
            override fun snapshot(typeId: String): SchemaSnapshot? = null

            override fun activeStands(tx: Transaction, tenantId: TenantId) = listOf(stand)

            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
                RuleStandContent(stand, read.canonical)
        },
        evaluation = StepEvaluation { _, _, step, _, _, _ ->
            if (step.stepId == "check") StepInputs(dept(latest()) == "berichte", UUID.randomUUID(), emptyMap())
            else StepInputs(null, null, fieldsOf(latest(), step.stepId))
        },
        handlers = listOf(Handler()),
        audit = ProcessStepAudit(object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                if (selectionFailure && events.any { it.action == "PROCESS_STEP_SELECTION" }) {
                    selectionFailure = false
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                appended += events
            }
        }),
        clock = Clock { now },
        ledger = object : CommandLedger {
            override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?) = commands[key]

            override fun record(
                tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>,
            ) {
                commands[key] = replay
            }

            override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = error("nicht gebraucht")

            override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
                commands.keys.removeAll { it.caller == caller }
            }
        },
        counters = object : CounterStore {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long = 0

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
        },
        standwahl = StandwahlPorts(
            { _, _, _, _ ->
                lockOrder += "object"
                latest()
            },
            object : ObjectVersionProvenanceStore {
                override fun read(
                    tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
                    throughVersion: Long,
                ): List<ObjectVersionWithProvenance> {
                    if (historyMissing) throw io.github.pt9912.openiam.blf.api.TransactionFailed(
                        io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.CONFLICT,
                    )
                    return versions.subMap(fromVersion, throughVersion + 1).values.toList()
                }

                override fun record(
                    tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
                    provenance: ObjectVersionProvenance,
                ) = error("nicht gebraucht")
            },
            candidates,
        ),
    )

    private fun actor(principal: String, identity: UUID) = ActorRecord("test", principal, identityId = identity)

    private fun causes(vararg actors: ActorRecord) = CauseSet.of(setOf(CauseOrigin.COMMAND), actors.toSet())

    /** Schreibt Version [version] mit [properties] und Herkunft der Urheber [by]; ohne [by] ohne Herkunft. */
    private fun version(
        version: Long, properties: Map<String, String>, vararg by: ActorRecord, ownOf: UUID? = null,
    ): UUID {
        val eventId = UUID.randomUUID()
        val provenance = if (by.isEmpty()) null else ObjectVersionProvenance(
            causes(*by), ObjectVersionEvent(eventId, now, "c-$version"),
            ownOf?.let { ProcessWriteProvenance(it, "x", "x", emptyList()) },
        )
        versions[version] = ObjectVersionWithProvenance(
            ObjectInstance(tenant, subject, "identity", "1", version,
                properties.mapValues { TypedValue.Text(it.value) as ObjectValue }),
            provenance,
        )
        return eventId
    }

    /** Legt die Instanz aus dem Ereignis der Version [eventVersion] an und führt den Regelschritt aus. */
    private fun started(eventVersion: Long, vararg by: ActorRecord): UUID {
        val id = start(eventVersion, *by, correlation = "c-$eventVersion")
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        return id
    }

    private fun start(eventVersion: Long, vararg by: ActorRecord, correlation: String): UUID {
        kernel.start(
            object : Transaction {
                override val scope = TransactionScope.Tenant(tenant)
            },
            tenant,
            Events.objectChanged(subject, "identity", "UPDATED", correlation, now, eventVersion, causes(*by)),
        )
        val instance = rows.values.map { ProcessInstances(records).decode(tenant, it) }
            .single { it.correlationId == correlation && it.followUpOf == null }
        return instance.instanceId
    }

    private fun dropEventVersion(instanceId: UUID) {
        val row = rows.getValue(instanceId.toString())
        rows[instanceId.toString()] = Record(row.fields + ("trigger_object_version" to null))
    }

    private fun stepAssign(instanceId: UUID): StepOutcome =
        kernel.step(kernel.claim(tenant).single { it.instanceId == instanceId })

    private fun instance(instanceId: UUID) =
        ProcessInstances(records).decode(tenant, rows.getValue(instanceId.toString()))

    /** Die Ereignisse `PROCESS_STEP_SELECTION` mit Ausgang, Grund, Kennungen und Versionen. */
    private fun selections() = appended.filter { it.action == "PROCESS_STEP_SELECTION" }

    private fun executedSelection(
        id: UUID, candidate: ProcessDecisionBasis.Candidate, reason: AuditProcessSelection.Reason, locked: Long,
        followUp: UUID? = null, step: String = "assign", branch: String? = null,
    ) = listOf(
        Triple("EXECUTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null),
            AuditProcessSelection(step, reason, 1, locked, candidate, branch, followUp)),
    )

    private fun followUps(parent: UUID) = rows.values.map { ProcessInstances(records).decode(tenant, it) }
        .filter { it.followUpOf?.instanceId == parent }

    /** Wegwechselzahl, Rückwechsel, Schritt und Status der Instanz [id]. */
    private fun wege(id: UUID) =
        instance(id).let { listOf(it.pathChanges, it.branchReturns, it.currentStep, it.status) }

    private fun observed() = selections().map { Triple(it.outcome, it.objectRef, it.processSelection) }

    /**
     * Gleicher Weg und gleiche Felder: O wirkt mit den Urhebern der Instanz; das Regelergebnis trägt `processBasis` mit
     * O, der Ereignisversion und der gesperrten Version, und kein `PROCESS_STEP_SELECTION` entsteht.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-456 Nr. 5 a)
     */
    @Test
    fun `gleicher Weg und gleiche Felder wirken mit O`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "other" to "x"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(1, applied.size)
        val basis = instance(id).results.single().processBasis
        assertEquals(ProcessDecisionBasis(ProcessDecisionBasis.Candidate.O, 1, emptyList(), 2), basis)
        assertEquals(emptyList<AuditEventDraft>(), selections())
    }

    /**
     * Gleicher Weg, verschiedene Felder ohne hinzugekommene Identität: N wirkt mit den Urhebern des Ereignisses und der
     * relevanten Fremdänderung; derselbe Commit schreibt `PROCESS_STEP_SELECTION` mit N und `FOREIGN_CHANGE`.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 b)
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `verschiedene Felder wirken mit N`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(otherRole.toString(), (applied.single().getValue("roleId") as TypedValue.Text).value)
        assertEquals(ProcessDecisionBasis.Candidate.N, instance(id).results.single().processBasis?.candidate)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2),
            observed(),
        )
        assertEquals(listOf("p" to "1"), selections().map { it.rulePackageId to it.rulePackageVersion })
    }

    /**
     * Eine Fremdänderung an einer Position, die N nicht liest, bringt ihre Urheber nicht in N; N wirkt hier wegen
     * einer späteren relevanten Änderung allein mit deren Urhebern.
     *
     * @spec SPEC-401 Nr. 4 b)
     */
    @Test
    fun `irrelevante Fremdaenderung bleibt ohne Urheber`() {
        val p4 = actor("p4", UUID.fromString("00000000-0000-0000-0000-0000000000a4"))
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "other" to "y"), p3)
        version(3, mapOf("dept" to "berichte", "other" to "y", "role" to otherRole.toString()), p4)
        blocked += "p3"

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p4)), prepared)
        assertEquals(otherRole.toString(), (applied.single().getValue("roleId") as TypedValue.Text).value)
    }

    /**
     * Wählt die Wahl N und führt N an `route` einen anderen Weg als den gelaufenen, schreibt der Commit den Wegwechsel
     * ohne Vorbereitung, Befehl und Ledger-Eintrag: Die Instanz steht am Ziel `o_cmd`, trägt das Regelergebnis von N
     * mit neuer `decisionId` und `processBasis`, `pathChanges` 1 und keinen Rückwechsel; `PROCESS_STEP_SELECTION` nennt
     * N, `FOREIGN_CHANGE` und den Branch. Der Zielbefehl läuft erst im nächsten Aufruf, mit den Urhebern von N und der
     * `commandId` `…:o_cmd:1`.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 3 c)
     * @spec SPEC-124
     */
    @Test
    fun `Wegwechsel zu N haelt Ziel, Ergebnisse und Zahl fest`() {
        steps = WEGE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val before = instance(id).results.single().decisionId
        version(2, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(listOf(1L, emptyList<ProcessInstance.BranchReturn>(), "o_cmd", ProcessKernel.RUNNING), wege(id))
        val result = instance(id).results.single()
        assertEquals("check" to false, result.stepId to result.matched)
        assertTrue(result.decisionId != before, "decisionId aus der Auswertung von N")
        assertEquals(ProcessDecisionBasis(ProcessDecisionBasis.Candidate.N, 2, emptyList(), 2), result.processBasis)
        assertEquals(emptyList<ProcessInstance>(), followUps(id))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                step = "t_cmd", branch = "route"),
            observed(),
        )

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(OTHER.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
        assertEquals(listOf("$id:o_cmd:1"), commands.keys.map { it.commandId })
        assertEquals(listOf(1L, emptyList<ProcessInstance.BranchReturn>(), "halt", ProcessKernel.RUNNING), wege(id))
    }

    /**
     * Beispiel aus der Bedrohung, beide Reihenfolgen: P1 setzt `vertrieb` (I1), P2 setzt sich auf `berichte` (I2).
     * I1 lief den Regelschritt auf `berichte`; der N-Befehl betrifft P2, das als Urheber hinzugekommen ist, also wählt
     * die Wahl O, und O endet an `route` ohne Befehl: Der Commit von I1 schreibt den Wegwechsel nach `END` mit dem
     * Rückwechsel (verlassenes Ziel `assign`, gesperrte Version 3), legt die Folgeinstanz zur Version 3 genau einmal an
     * und nennt sie in `PROCESS_STEP_SELECTION` mit O, `ADDED_IDENTITY` und dem Branch. I2 endet mit
     * `OWN_ADVANTAGE_REJECTED`. Keine Zuweisung entsteht.
     *
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung`() {
        for (i1First in listOf(true, false)) {
            rows.clear()
            versions.clear()
            prepared.clear()
            appended.clear()
            version(1, mapOf("dept" to "berichte"), p1)
            version(2, mapOf("dept" to "vertrieb"), p1)
            version(3, mapOf("dept" to "berichte"), p2)
            val i1 = start(2, p1, correlation = "i1-$i1First")
            val i2 = start(3, p2, correlation = "i2-$i1First")
            kernel.claim(tenant).forEach { assertEquals(StepOutcome.STEPPED, kernel.step(it)) }

            val claimed = kernel.claim(tenant).associateBy { it.instanceId }
            val order = if (i1First) listOf(i1, i2) else listOf(i2, i1)
            val expected = mapOf(i1 to StepOutcome.STEPPED, i2 to StepOutcome.FAILED)
            order.forEach { assertEquals(expected[it], kernel.step(claimed.getValue(it)), "i1First=$i1First") }

            assertEquals(listOf(causes(p2)), prepared)
            assertEquals(emptyList<Map<String, TypedValue>>(), applied)
            assertEquals(emptyList<Map<String, TypedValue>>(), executed)
            assertEquals(
                listOf(1L, listOf(ProcessInstance.BranchReturn("route", "assign", 3)), ProcessDefinition.END,
                    ProcessKernel.COMPLETED),
                wege(i1),
            )
            val followUp = followUps(i1).single()
            assertEquals(3L to causes(p2), followUp.triggerObjectVersion to followUp.triggerCauses)
            assertEquals(
                listOf(Triple("EXECUTED", ObjectRef("PROCESS_INSTANCE", null, i1.toString(), null),
                    AuditProcessSelection("assign", AuditProcessSelection.Reason.ADDED_IDENTITY, 2, 3,
                        ProcessDecisionBasis.Candidate.O, "route", followUp.instanceId))),
                observed(),
            )
        }
    }

    /**
     * Weist die Vorbereitung von N mit `OWN_ADVANTAGE_REJECTED` ab, bereitet der Schritt O mit dessen Urhebern vor und
     * wendet allein O an; der verworfene Versuch hinterlässt nichts, und `PROCESS_STEP_SELECTION` nennt O mit
     * `OWN_ADVANTAGE_FALLBACK`. Das Zweigziel bleibt gleich: kein Wegwechsel, kein Rückwechsel.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Abweisung von N faellt auf O zurueck`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)
        blocked += "p3"

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3), causes(p1)), prepared)
        assertEquals(role.toString(), (applied.single().getValue("roleId") as TypedValue.Text).value)
        assertEquals(ProcessDecisionBasis.Candidate.O, instance(id).results.single().processBasis?.candidate)
        assertEquals(
            executedSelection(
                id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.OWN_ADVANTAGE_FALLBACK, 2,
            ),
            observed(),
        )
        assertEquals(
            listOf(0L, emptyList<ProcessInstance.BranchReturn>(), ProcessDefinition.END, ProcessKernel.COMPLETED),
            wege(id),
            "die andere Grundlage bei unverändertem Zweigziel verbraucht keinen Rückwechsel",
        )
    }

    /**
     * Fällt der Rückgriff auf O und führt O einen anderen Weg als den gelaufenen, wechselt der Schritt den Weg nach e):
     * Der verworfene Versuch von N hinterlässt nichts, die Instanz endet an `route` ohne Befehl mit dem Rückwechsel,
     * ohne Folgeinstanz, und `PROCESS_STEP_SELECTION` nennt O, `OWN_ADVANTAGE_FALLBACK` und den Branch.
     *
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Fallback mit abweichendem Weg wechselt den Weg`() {
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)
        blocked += "p3"

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(
            listOf(1L, listOf(ProcessInstance.BranchReturn("route", "assign", 2)), ProcessDefinition.END,
                ProcessKernel.COMPLETED),
            wege(id),
        )
        assertEquals(emptyList<ProcessInstance>(), followUps(id))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.OWN_ADVANTAGE_FALLBACK,
                2, branch = "route"),
            observed(),
        )
    }

    /**
     * Enthält allein N den Befehl und geht N den gelaufenen Weg, wirkt N mit den Urhebern der Fremdänderung.
     *
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `Befehl allein in N wirkt mit N`() {
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3)), prepared)
        assertEquals(1, applied.size)
        assertEquals(ProcessDecisionBasis.Candidate.N, instance(id).results.single().processBasis?.candidate)
    }

    /**
     * Weist nach dem Rückgriff auch die Vorbereitung von O mit `OWN_ADVANTAGE_REJECTED` ab, endet die Instanz ohne
     * Wiederholung in `FAILED`, ohne Wirkung.
     *
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `Abweisung von O ist endgueltig`() {
        version(1, mapOf("dept" to "berichte", "owner" to p1.identityId.toString()), p1)
        val id = started(1, p1)
        val owner = p1.identityId.toString()
        version(2, mapOf("dept" to "berichte", "owner" to owner, "role" to otherRole.toString()), p3)

        assertEquals(StepOutcome.FAILED, stepAssign(id))

        assertEquals(listOf(causes(p1, p3), causes(p1)), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), applied)
        assertEquals(ProcessKernel.FAILED, instance(id).status)
    }

    /**
     * Eine `BlfException` aus der Vorbereitung erreicht die Fehlerbehandlung mit Code und Stand, beim ersten
     * vorbereiteten Kandidaten (O bei gleichem Weg und gleichen Feldern) wie bei O nach dem Rückgriff:
     * `POLICY_UNAVAILABLE` wiederholt den Schritt ohne Versuch, `CAUSES_MISSING` beendet ihn ohne Wiederholung in
     * `FAILED`, eine Ladeabweisung zählt den Versuch und erfasst `RULE_PACKAGE_CHANGE` mit `REJECTED` und ihrem Code.
     * Keine Zelle wendet an, legt einen Ledger-Eintrag an oder schreibt `PROCESS_STEP_SELECTION`.
     *
     * @spec SPEC-401 Nr. 3 e) (3)
     * @spec SPEC-041 i) Ladeabweisung allein aus dem Laden
     */
    @Test
    fun `Code und Stand aus der Vorbereitung entscheiden den Schritt`() {
        data class Zelle(
            val name: String, val failure: RuntimeException, val fallback: Boolean, val outcome: StepOutcome,
            val attempts: Long, val status: String, val events: List<Pair<String, String?>>,
        )
        val load = RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val zellen = listOf(
            Zelle("erste Vorbereitung, POLICY_UNAVAILABLE", BlfException(ErrorCode.POLICY_UNAVAILABLE), false,
                StepOutcome.RETRY, 0, ProcessKernel.RUNNING, emptyList()),
            Zelle("erste Vorbereitung, CAUSES_MISSING", BlfException(ErrorCode.CAUSES_MISSING), false,
                StepOutcome.FAILED, 1, ProcessKernel.FAILED, emptyList()),
            Zelle("erste Vorbereitung, Ladeabweisung", load, false, StepOutcome.RETRY, 1, ProcessKernel.RUNNING,
                listOf("RULE_PACKAGE_CHANGE" to "RULE_PACKAGE_INTEGRITY_FAILED")),
            Zelle("nach dem Rueckgriff, POLICY_UNAVAILABLE", BlfException(ErrorCode.POLICY_UNAVAILABLE), true,
                StepOutcome.RETRY, 0, ProcessKernel.RUNNING, emptyList()),
        )
        for (zelle in zellen) {
            rows.clear()
            versions.clear()
            prepared.clear()
            commands.clear()
            blocked.clear()
            prepareFailure = null
            version(1, mapOf("dept" to "berichte"), p1)
            val id = started(1, p1)
            if (zelle.fallback) {
                version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3)
                blocked += "p3"
            } else {
                version(2, mapOf("dept" to "berichte", "other" to "x"), p3)
            }
            appended.clear()
            prepareFailure = zelle.failure

            assertEquals(zelle.outcome, stepAssign(id), zelle.name)

            val expectedPrepared = if (zelle.fallback) listOf(causes(p1, p3), causes(p1)) else listOf(causes(p1))
            assertEquals(expectedPrepared, prepared, zelle.name)
            assertEquals(emptyList<Map<String, TypedValue>>(), applied, zelle.name)
            assertEquals(emptyMap<CommandKey, CommandReplay>(), commands, zelle.name)
            assertEquals(zelle.status, instance(id).status, zelle.name)
            assertEquals(
                TypedValue.Integer(zelle.attempts), rows.getValue(id.toString()).fields["step_attempts"], zelle.name,
            )
            assertEquals(zelle.events, appended.map { it.action to it.reasonCode }, zelle.name)
        }
        prepareFailure = null
    }

    /**
     * Ein Code aus der Auswertung der Kandidaten und aus der Anwendung erreicht den Kern wie einer aus der Vorbereitung:
     * `POLICY_UNAVAILABLE` aus der Wahl wiederholt ohne gezählten Versuch, `CAUSES_MISSING` aus der Anwendung endet
     * ohne Wiederholung in `FAILED`. Keiner zeichnet den Befehl auf.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-124
     */
    @Test
    fun `Code aus Wahl und Anwendung entscheidet den Schritt`() {
        for ((choose, apply) in listOf(BlfException(ErrorCode.POLICY_UNAVAILABLE) to null,
            null to BlfException(ErrorCode.CAUSES_MISSING))) {
            rows.clear()
            versions.clear()
            commands.clear()
            version(1, mapOf("dept" to "berichte"), p1)
            val id = started(1, p1)
            chooseFailure = choose
            applyFailure = apply

            val name = (choose ?: apply)?.message
            val expected = if (choose != null) StepOutcome.RETRY to 0L else StepOutcome.FAILED to 1L
            assertEquals(expected.first, stepAssign(id), name)
            assertEquals(TypedValue.Integer(expected.second), rows.getValue(id.toString()).fields["step_attempts"],
                name)
            assertEquals(emptyMap<CommandKey, CommandReplay>(), commands, name)
        }
        chooseFailure = null
        applyFailure = null
    }

    /**
     * Ein Befehl, der eine hinzugekommene Identität betrifft, wählt O, ohne N vorzubereiten; bei gleichem Weg wirkt O,
     * und derselbe Commit legt die Folgeinstanz mit `followUpOf` und dem Auslöser der gesperrten Version an und schreibt
     * `PROCESS_STEP_SELECTION` mit O, `ADDED_IDENTITY` und der Kennung der Folgeinstanz.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-124
     */
    @Test
    fun `hinzugekommene Identitaet waehlt O und legt die Folgeinstanz an`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val lockedEvent = version(2, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(subject.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
        val followUp = rows.values.map { ProcessInstances(records).decode(tenant, it) }.single { it.followUpOf != null }
        assertEquals(ProcessInstance.FollowUpOf(id, "assign"), followUp.followUpOf)
        assertEquals(lockedEvent, followUp.triggerEventId)
        assertEquals(2L, followUp.triggerObjectVersion)
        assertEquals(causes(p3), followUp.triggerCauses)
        assertEquals(StartKey.followUp(id, "assign"),
            (rows.getValue(followUp.instanceId.toString()).fields["start_key"] as TypedValue.Text).value)
        assertEquals(
            executedSelection(
                id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                followUp.instanceId,
            ),
            observed(),
        )
    }

    /**
     * Die Folgeinstanz ist je Elterninstanz und Schritt eindeutig: Liegt sie unter ihrer Kennung schon vor, legt der
     * Schritt keine zweite an und lässt die vorhandene unverändert; `PROCESS_STEP_SELECTION` nennt dann keine
     * Folgeinstanz.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `Folgeinstanz bleibt eindeutig`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p3)
        val key = StartKey.followUp(id, "assign")
        val followUpId = UUID.nameUUIDFromBytes("$tenant|$key".toByteArray())
        val present = Record(rows.getValue(id.toString()).fields + mapOf(
            "instance_id" to RecordValue.Uuid(followUpId), "start_key" to TypedValue.Text(key),
            "status" to TypedValue.Text(ProcessKernel.COMPLETED),
        ))
        rows[followUpId.toString()] = present

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertTrue(present === rows.getValue(followUpId.toString()))
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2),
            observed(),
        )
    }

    /**
     * Ein O-Befehl, der eine hinzugekommene Identität betrifft, wählt ebenso O.
     *
     * @spec SPEC-401 Nr. 4 c)
     */
    @Test
    fun `hinzugekommene Identitaet im O-Befehl waehlt O`() {
        version(1, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "owner" to p1.identityId.toString()), p3)

        stepAssign(id)

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(p3.identityId.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
    }

    /**
     * Fehlt die Herkunft der Ereignisversion, endet der Schritt ohne Wiederholung in `FAILED`, ohne Wirkung; der Commit
     * von `FAILED` schreibt `PROCESS_STEP_SELECTION` mit `REJECTED`, `EVALUATION_ERROR`, `PROVENANCE_MISSING`, beiden
     * Versionen und ohne Kandidaten.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `fehlende Herkunft der Ereignisversion`() {
        version(1, mapOf("dept" to "berichte"))
        val id = started(1, p1)

        assertEquals(StepOutcome.FAILED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        val missing = AuditProcessSelection("assign", AuditProcessSelection.Reason.PROVENANCE_MISSING, 1, 1)
        assertEquals(
            listOf(Triple("REJECTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null), missing)),
            observed(),
        )
        assertEquals(listOf("EVALUATION_ERROR"), selections().map { it.reasonCode })
    }

    /**
     * Fehlt die Herkunft einer relevanten Zwischenversion, endet der Schritt nach g).
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `fehlende Herkunft einer Zwischenversion`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()))

        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(emptyList<CauseSet>(), prepared)
    }

    /**
     * Eine relevante Version aus dieser Instanz ohne Positionsbeleg endet nach g).
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `eigene Schreibung ohne Positionsbeleg`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        version(2, mapOf("dept" to "berichte", "role" to otherRole.toString()), p3, ownOf = id)

        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(emptyList<CauseSet>(), prepared)
    }

    /**
     * Eine regulär gelöschte Ereignisversion folgt dem bisherigen `EVALUATION_ERROR`-Pfad: ein Versuch nach
     * `retryPolicy`, nicht endgültig.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `geloeschte Ereignisversion`() {
        version(1, mapOf("dept" to "berichte"), p1)
        version(2, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        versions.remove(1L)

        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(ProcessKernel.RUNNING, instance(id).status)
    }

    /**
     * Ein vorübergehender Lesefehler der Historie führt in den Wiederholungsweg ohne `FAILED`.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `voruebergehender Lesefehler wiederholt`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        historyMissing = true

        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertEquals(ProcessKernel.RUNNING, instance(id).status)
    }

    /**
     * Ein aufgezeichneter Befehl liefert sein erstes Ergebnis ohne Standwahl: kein Objekt wird gesperrt, nichts
     * vorbereitet.
     *
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `Replay ohne Standwahl`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        commands[CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:assign:0")] =
            CommandReplay(emptyList(), """{"outcome":"APPLIED"}""")
        lockOrder.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertTrue("object" !in lockOrder)
    }

    /**
     * Der Schritt sperrt das auslösende Objekt vor der Instanz (SPEC-386 Nr. 6, SPEC-454 Nr. 11).
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `Sperrfolge des Schritts`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        val claimed = kernel.claim(tenant).single { it.instanceId == id }
        lockOrder.clear()

        kernel.step(claimed)

        assertEquals("object", lockOrder.first())
        assertTrue(lockOrder.indexOf("instance") > 0)
    }

    /**
     * Eine Instanz unter `ObjectChanged.v2` ohne Ereignisversion endet am frischen Befehl nach g): `FAILED` ohne
     * Vorbereitung, ohne `execute`, ohne Aufzeichnung und ohne Folgeinstanz; `PROCESS_STEP_SELECTION` mit `REJECTED`,
     * `EVALUATION_ERROR`, `PROVENANCE_MISSING`, ohne Versionen und ohne Kandidaten. Ein schon aufgezeichneter Befehl
     * derselben Lage liefert sein Ergebnis unverändert.
     *
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-401 Nr. 3 b) Instanz ohne Ereignisgrundlage folgt Nr. 4 g), nicht execute
     * @spec SPEC-124 Fehlende Ereignisgrundlage folgt SPEC-401 Nr. 4 g)
     */
    @Test
    fun `Instanz ohne Ereignisversion ohne Standwahl`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        dropEventVersion(id)

        assertEquals(StepOutcome.FAILED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<Map<String, TypedValue>>(), executed)
        assertEquals(emptyMap<CommandKey, CommandReplay>(), commands)
        assertEquals(TypedValue.Text("FAILED"), rows.getValue(id.toString()).fields["status"])
        assertEquals(emptyList<UUID>(), rows.values.map { ProcessInstances(records).decode(tenant, it) }
            .filter { it.followUpOf != null }.map { it.instanceId })
        val missing = AuditProcessSelection("assign", AuditProcessSelection.Reason.PROVENANCE_MISSING)
        assertEquals(
            listOf(Triple("REJECTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null), missing)),
            observed(),
        )
        assertEquals(listOf("EVALUATION_ERROR"), selections().map { it.reasonCode })

        val replayed = start(1, p1, correlation = "c-replay")
        assertEquals(StepOutcome.STEPPED, stepAssign(replayed))
        dropEventVersion(replayed)
        val key = CommandKey(tenant, CommandCaller.Process(replayed), "ProcessCommands.execute", "$replayed:assign:0")
        commands[key] = CommandReplay(emptyList(), """{"outcome":"APPLIED"}""")
        assertEquals(StepOutcome.STEPPED, stepAssign(replayed))
        assertEquals(emptyList<Map<String, TypedValue>>(), executed)
        assertEquals(1, selections().size)
    }

    /**
     * Haben O und N gleichen Weg und gleiche Felder und lief der Regelschritt auf einer Zwischenversion, weicht der
     * gelaufene Weg ab: O wirkt mit dem Wegwechsel nach `o_cmd` und dem Rückwechsel, und `PROCESS_STEP_SELECTION` nennt
     * `BRANCH_CHANGE` und den Branch.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 e)
     */
    @Test
    fun `Wegwechsel ohne Kandidatenabweichung nennt BRANCH_CHANGE`() {
        steps = WEGE
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p3)
        val id = started(1, p1)
        version(3, mapOf("dept" to "vertrieb"), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(
            listOf(1L, listOf(ProcessInstance.BranchReturn("route", "t_cmd", 3)), "o_cmd", ProcessKernel.RUNNING),
            wege(id),
        )
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.BRANCH_CHANGE, 3,
                step = "t_cmd", branch = "route"),
            observed(),
        )
    }

    /**
     * Eine Instanz ohne `path_changes` gilt mit Wegwechselzahl 0: Ihr aufgezeichneter Befehl unter `…:assign:0` spielt
     * ab, ohne Vorbereitung.
     *
     * @spec SPEC-124
     * @spec SPEC-401 Nr. 3 c)
     */
    @Test
    fun `Instanz ohne Wegwechselzahl spielt den Befehl unter 0 ab`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields - "path_changes")
        commands[CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:assign:0")] =
            CommandReplay(emptyList(), """{"outcome":"APPLIED"}""")

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
    }

    /**
     * Scheitert der Commit eines Wegwechsels mit Folgeanlage, bleibt nichts davon: keine Wegwechselzahl, kein
     * Rückwechsel, keine Folgeinstanz, kein Auswahl-Audit. Der nächste Lauf schreibt den Wechsel mit Zahl 1 und legt
     * die Folgeinstanz genau einmal an.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `zurueckgerollter Wegwechsel verbraucht keine Zahl`() {
        val id = rueckwechsel(failFirst = true)

        assertEquals(
            listOf(1L, listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2)), "o_cmd", ProcessKernel.RUNNING),
            wege(id),
        )
        assertEquals(1, followUps(id).size)
        assertEquals(1, selections().size)
    }

    /**
     * Rückwechsel N→O: Der gelaufene Weg ging an `route` nach `t_cmd`, der N-Befehl beträfe die hinzugekommene P2,
     * also wechselt O nach `o_cmd`. Derselbe Commit hält Zahl 1 und den Rückwechsel (`t_cmd`, gesperrte Version 2)
     * fest und legt die Folgeinstanz an. Am nächsten Aufruf wählte die Wahl N nach `t_cmd` zurück; der Zweig ist ohne
     * neue relevante Fremdänderung gesperrt, also wirkt O mit `RETURN_LIMIT`, obwohl `o_cmd` keine hinzugekommene
     * Identität betrifft. Die gesperrte Wiederwahl legt keine Folgeinstanz an; Zahl und Rückwechsel bleiben.
     *
     * @spec SPEC-123 Auswahl eines Prozessschritts
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     * @spec SPEC-124
     */
    @Test
    fun `Rueckwechsel sperrt den N-Zweig bei unveraenderter Grundlage`() {
        val id = rueckwechsel()
        val returns = listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2))
        assertEquals(listOf(1L, returns, "o_cmd", ProcessKernel.RUNNING), wege(id))
        val followUp = followUps(id).single().instanceId
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.ADDED_IDENTITY, 2,
                followUp, step = "t_cmd", branch = "route"),
            observed(),
        )
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(OTHER.toString(), (applied.single().getValue("identityId") as TypedValue.Text).value)
        assertEquals(listOf(1L, returns, "halt", ProcessKernel.RUNNING), wege(id))
        assertEquals(listOf(followUp), followUps(id).map { it.instanceId })
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.RETURN_LIMIT, 2,
                step = "o_cmd"),
            observed(),
        )
    }

    /**
     * Eine Fremdänderung an einem Attribut, das die Regel von `route` nicht liest, hebt die Grenze nicht auf.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `irrelevante Fremdaenderung hebt die Grenze nicht auf`() {
        val id = rueckwechsel()
        version(3, mapOf("dept" to "berichte", "other" to "y"), p3)
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(listOf(causes(p1)), prepared)
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.O, AuditProcessSelection.Reason.RETURN_LIMIT, 3,
                step = "o_cmd"),
            observed(),
        )
    }

    /**
     * Eine danach festgeschriebene Fremdänderung an `dept` öffnet den N-Zweig: N wirkt mit `FOREIGN_CHANGE` und
     * wechselt zurück nach `t_cmd`, Zahl 2; der Rückwechsel bleibt bis zum nächsten Wechsel nach O stehen.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `neue relevante Fremdaenderung oeffnet den N-Zweig`() {
        val id = rueckwechsel()
        version(3, mapOf("dept" to "vertrieb"), p3)
        version(4, mapOf("dept" to "berichte"), p3)
        appended.clear()

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(
            listOf(2L, listOf(ProcessInstance.BranchReturn("route", "t_cmd", 2)), "t_cmd", ProcessKernel.RUNNING),
            wege(id),
        )
        assertEquals(
            executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 4,
                step = "o_cmd", branch = "route"),
            observed(),
        )
    }

    /**
     * Ein Rückwechsel an einem anderen Branch oder mit einem anderen verlassenen Ziel sperrt den N-Zweig an `route`
     * nicht: N wirkt mit `FOREIGN_CHANGE` und wechselt nach `t_cmd`.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Grenze gilt je Branch und Ziel`() {
        for (entry in listOf(ProcessInstance.BranchReturn("anderer", "t_cmd", 2),
            ProcessInstance.BranchReturn("route", "halt", 2))) {
            rows.clear()
            versions.clear()
            appended.clear()
            val id = rueckwechsel()
            rows[id.toString()] = Record(rows.getValue(id.toString()).fields +
                ("branch_returns" to ProcessInstances.encodeBranchReturns(listOf(entry))))
            appended.clear()

            assertEquals(StepOutcome.STEPPED, stepAssign(id), entry.toString())

            assertEquals("t_cmd", instance(id).currentStep, entry.toString())
            assertEquals(
                executedSelection(id, ProcessDecisionBasis.Candidate.N, AuditProcessSelection.Reason.FOREIGN_CHANGE, 2,
                    step = "o_cmd", branch = "route"),
                observed(),
                entry.toString(),
            )
        }
    }

    /**
     * Nach dem Rückwechsel und dem Befehl unter `RETURN_LIMIT` spielt ein erneuter Lauf desselben Schritts den
     * aufgezeichneten Befehl `…:o_cmd:1` ab: keine Vorbereitung, kein Auswahl-Audit, Zahl und Rückwechsel unverändert.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Replay nach Rueckwechsel bleibt bei O`() {
        val id = rueckwechsel()
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        val returns = instance(id).branchReturns
        prepared.clear()
        appended.clear()
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields + mapOf(
            "current_step" to TypedValue.Text("o_cmd"), "wait_until" to null,
            "next_run_at" to RecordValue.DateTime(now),
        ))

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        assertEquals(emptyList<CauseSet>(), prepared)
        assertEquals(emptyList<AuditEventDraft>(), selections())
        assertEquals(listOf(1L, returns, "halt", ProcessKernel.RUNNING), wege(id))
        assertEquals(listOf("$id:o_cmd:1"), commands.keys.map { it.commandId })
    }

    /**
     * Aufbau des Rückwechsels mit [WEGE]: P1 setzt `vertrieb` (Ereignis), P2 setzt `berichte`, der Regelschritt läuft
     * danach; der Schritt `t_cmd` wechselt nach O. Mit [failFirst] scheitert der erste Commit am Auswahl-Audit; der
     * Fall prüft dann den Stand dazwischen und lässt den Schritt erneut laufen.
     */
    private fun rueckwechsel(failFirst: Boolean = false): UUID {
        steps = WEGE
        version(1, mapOf("dept" to "vertrieb"), p1)
        version(2, mapOf("dept" to "berichte"), p2)
        val id = started(1, p1)
        if (failFirst) {
            selectionFailure = true
            assertEquals(StepOutcome.RETRY, stepAssign(id))
            assertEquals(listOf(0L, emptyList<ProcessInstance.BranchReturn>(), "t_cmd", ProcessKernel.RUNNING),
                wege(id))
            assertEquals(emptyList<ProcessInstance>(), followUps(id))
            assertEquals(emptyList<AuditEventDraft>(), selections())
            rows[id.toString()] = Record(rows.getValue(id.toString()).fields +
                ("next_run_at" to RecordValue.DateTime(now)))
        }
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        return id
    }

    private companion object {
        /** Die Identität, die `o_cmd` stets nennt. */
        val OTHER: UUID = UUID.fromString("00000000-0000-0000-0000-0000000000a9")

        fun command(stepId: String, next: String? = null) =
            """{"stepId": "$stepId", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE",""" +
                (next?.let { """ "next": "$it",""" } ?: "") +
                """ "fields": {
                "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
                "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}}}"""

        /** Zwei Zweige mit je einem Befehl; beide halten danach in einem Zeitgeberschritt. */
        val WEGE = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
          {"stepId": "route", "type": "BRANCH", "on": "check", "then": "t_cmd", "otherwise": "o_cmd"},
          ${command("t_cmd", "halt")}, ${command("o_cmd", "halt")},
          {"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}]"""
    }
}
