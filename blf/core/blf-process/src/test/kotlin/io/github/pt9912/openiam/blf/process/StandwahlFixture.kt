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
import io.github.pt9912.openiam.blf.api.CandidateSubject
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
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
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
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.ReadPackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Step
import java.lang.reflect.Proxy
import java.time.Instant
import java.util.SortedMap
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Prozesskern mit Datensätzen, Objektversionen und Herkunft im Speicher für die Standwahl des fälligen `APPLY_COMMAND`.
 * Die Vorgabe-Definition prüft die Abteilung (`dept` gleich `berichte`), verzweigt und weist dann zu; die Auswertung
 * der Kandidaten liest `dept` für die Regel, `owner` für `identityId` (ohne `owner` die Kennung des Objekts) und `role`
 * für `roleId`. Der Handler weist mit `OWN_ADVANTAGE_REJECTED` ab, wenn ein Urheber die Identität des Befehls trägt oder
 * sein Principal in [blocked] steht; sonst wirft er [prepareFailure], wenn gesetzt, eine `RejectedRulePackageLoad` aus
 * einem Ladevertrag, der sie im Vorgang vermerkt. Die Auswertung der Kandidaten wirft [chooseFailure], die Anwendung
 * [applyFailure], wenn gesetzt; das nächste `PROCESS_STEP_SELECTION` scheitert einmal mit [selectionFailure].
 *
 * Die Definition [WEGE] verzweigt nach `t_cmd` bzw. `o_cmd`, je ein Befehl, danach ein Zeitgeberschritt; `o_cmd` nennt
 * als `identityId` stets [OTHER]. [WEGE_REGELN] setzt vor beide Befehle je einen Regelschritt aus [ZUSATZREGELN]; er
 * trifft stets zu und liest `role`. [ZWEI_BEFEHLE] führt nach dem Branch zwei Befehle nacheinander. Beide
 * Befehle in [WEGE_UPDATE] sind je ein `UPDATE_OBJECT` am auslösenden Objekt, der `label` aus `owner` schreibt.
 *
 * Der Satzspeicher ist ein eigener Fake von `RecordStore` und `UnitOfWork`, kein gebundenes Double: `find` kennt den
 * Index der Fälligkeit und den eindeutigen Index `blf_process_instance_start`. Eine Einfügung mit belegtem `start_key`
 * wirft `RecordViolation` mit dem Namen dieses Index, und die Transaktion lässt sich danach allein zurückrollen
 * (SPEC-446 Nr. 3 g)): `execute` stellt den Stand davor wieder her und wirft, auch wenn die Arbeit die Verletzung
 * abgefangen hat. Den Abbruchzustand bildet der Fake allein für diesen Index nach.
 */
abstract class StandwahlFixture {
    protected val tenant = TenantId("t1")
    protected val now = Instant.parse("2026-12-01T10:00:00Z")
    protected val subject = UUID.fromString("00000000-0000-0000-0000-0000000000a2")
    protected val role = UUID.fromString("00000000-0000-0000-0000-0000000000b1")
    protected val otherRole = UUID.fromString("00000000-0000-0000-0000-0000000000b2")
    protected val p1 = actor("p1", UUID.fromString("00000000-0000-0000-0000-0000000000a1"))
    protected val p2 = actor("p2", subject)
    protected val p3 = actor("p3", UUID.fromString("00000000-0000-0000-0000-0000000000a3"))

    protected val rows = mutableMapOf<String, Record>()
    protected var committed = mapOf<String, Record>()
    protected val commands = mutableMapOf<CommandKey, CommandReplay>()
    protected val lockOrder = mutableListOf<String>()
    protected val completionLocks = mutableListOf<String>()
    protected val versions = sortedMapOf<Long, ObjectVersionWithProvenance>()

    /** Versionen anderer Objekte je Kennung. */
    protected val related = mutableMapOf<UUID, SortedMap<Long, ObjectVersionWithProvenance>>()
    protected val prepared = mutableListOf<CauseSet>()
    protected val contexts = mutableListOf<ProcessCommandContext>()
    protected val applied = mutableListOf<Map<String, ObjectValue>>()
    protected val executed = mutableListOf<Map<String, ObjectValue>>()
    protected val blocked = mutableSetOf<String>()
    protected var prepareFailure: RuntimeException? = null
    protected var previousRelation = false
    protected var rejectFields: (ProcessCommandContext, Map<String, ObjectValue>) -> CommandRejected? = { _, _ -> null }
    protected var chooseFailure: RuntimeException? = null
    protected var applyFailure: RuntimeException? = null
    protected var historyMissing = false

    /** Das auslösende Objekt besteht unter der Sperre nicht mehr. */
    protected var subjectMissing = false

    /** Antwort der Sperre des auslösenden Objekts und jede gelesene Version, wie der Speicher sie liefert. */
    protected var lockedRow: (ObjectInstance?) -> ObjectInstance? = { it }
    protected var historyRow: (ObjectVersionWithProvenance) -> ObjectVersionWithProvenance? = { it }

    /** Das nächste `PROCESS_STEP_SELECTION` scheitert einmal mit `PERSISTENCE_UNAVAILABLE`. */
    protected var selectionFailure = false

    /** Sperrmodi des Rechtezählers je Versuch, auch der zurückgerollten. */
    protected val rightsModes = mutableListOf<CounterMode>()
    protected var rightsAdvances = 0
    protected val appended = mutableListOf<AuditEventDraft>()

    /** Schritte der Definition; ein Fall setzt [WEGE] vor dem ersten Start. */
    protected var steps = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
          {"stepId": "route", "type": "BRANCH", "on": "check", "then": "assign", "otherwise": "END"},
          ${befehlsschritt("assign")}]"""

    /** Auslöser der Definition. */
    protected var trigger = """{"eventType": "ObjectChanged.v2", "typeId": "identity"}"""

    /** Bedingung der gebundenen Regel r für die Ermittlung ihrer direkten Eingänge. */
    protected var ruleCondition: String? = null
    protected var extraCondition: String? = null

    private var bound: ReadPackage? = null

    /** Das Paket aus den beim ersten Zugriff gesetzten Schritten und Bedingungen. */
    protected val read get() = bound ?: readPackage().also { bound = it }

    /** Der nächste Zugriff bildet das Paket neu. */
    protected fun redefine() {
        bound = null
    }

    private fun readPackage(): ReadPackage {
        val condition = ruleCondition?.let { """ "when":$it,""" }.orEmpty()
        val extra = extraCondition?.let {
            """,{"ruleId":"extra","typeId":"identity","when":$it,
                "effect":{"kind":"DECIDE","decision":"D","explanation":"Zusatz"}}"""
        }.orEmpty()
        return RulePackageReader.read(
            """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"],
            "rules": [{"ruleId": "r", "typeId": "identity",$condition
              "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}$extra],
            "processes": [{"id": "d", "trigger": $trigger,
            "steps": $steps}]}""".toByteArray(),
            ProcessDeclarations.of(listOf(
                Handler(), Handler(END_ASSIGNMENT), Handler(DELETE_RELATION), Handler(UPDATE_OBJECT),
                Handler("REPLACE_RELATION"), Handler("CREATE_RELATION"), Handler("CREATE_OBJECT"),
            )).copy(eventTypes = EVENTS),
        )
    }
    protected val stand get() = RuleStand("p", "1", read.digest, 1)

    protected val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            if (table == ProcessActivation.EFFECTIVE) {
                Record(mapOf(
                    "package_id" to key[0], "definition_id" to key[1],
                    "effective_from" to TypedValue.Text(Instant.EPOCH.toString()),
                ))
            } else if (table == "blf_process_correlation" && lock == LockMode.EXCLUSIVE) {
                completionLocks += "correlation:${(key.single() as TypedValue.Text).value}"
                null
            } else if (table != ProcessKernel.TABLE) null else (key.single() as RecordValue.Uuid).value.toString().let { id ->
                if (lock == LockMode.EXCLUSIVE) {
                    lockOrder += "instance"
                    completionLocks += "instance"
                }
                rows[id]
            }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            val key = record.fields["start_key"]
            if (key != null && rows.values.any { it.fields["start_key"] == key }) {
                throw RecordViolation(table, ProcessKernel.START_INDEX).also { aborted = it }
            }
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
                when (query.index) {
                    ProcessKernel.DUE_INDEX -> rows.values.filter {
                        it.fields["status"] == query.equals.single() &&
                            (it.fields.getValue("next_run_at") as RecordValue.DateTime).value <= now
                    }
                    CORRELATION_INDEX -> rows.values.filter {
                        listOf(it.fields["correlation_id"], it.fields["status"]) == query.equals
                    }
                    ProcessKernel.START_INDEX -> rows.values.filter { it.fields["start_key"] == query.equals.single() }
                        .take(query.limit)
                    else -> emptyList()
                },
            )
    }

    /** Die `RecordViolation` der laufenden Transaktion; danach lässt sie sich allein zurückrollen. */
    private var aborted: RecordViolation? = null

    protected val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            committed = rows.toMap()
            val ledger = commands.toMap()
            val history = versions.toMap()
            val advances = rightsAdvances
            aborted = null
            try {
                val result = work(object : Transaction {
                    override val scope = scope
                })
                aborted?.let { throw it }
                return result
            } catch (failure: Throwable) {
                rows.clear()
                rows.putAll(committed)
                commands.clear()
                commands.putAll(ledger)
                versions.clear()
                versions.putAll(history)
                rightsAdvances = advances
                throw failure
            }
        }
    }

    /** Der Handler der Art [type] bereitet vor, ohne zu schreiben; `apply` und `execute` halten die Felder fest. */
    protected inner class Handler(type: String = "ASSIGN_ROLE") : ProcessCandidateCommandHandler {
        override val commandType = type
        override val fields = if (type == UPDATE_OBJECT) listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, required = true),
            FieldDeclaration("objectId", AttributeType.UUID, required = true),
        ) else if (type == "CREATE_OBJECT") listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, required = true),
        ) else if (type == "REPLACE_RELATION" || type == "CREATE_RELATION" ||
            type == DELETE_RELATION && relationCommands()) listOf(
            FieldDeclaration("relationTypeId", AttributeType.TEXT, required = true),
            FieldDeclaration("sourceId", AttributeType.UUID, required = true),
            FieldDeclaration("targetId", AttributeType.UUID, required = true),
        ) + listOfNotNull(FieldDeclaration("previousTargetId", AttributeType.UUID, required = true)
            .takeIf { type == "REPLACE_RELATION" }) else listOf(
            FieldDeclaration("identityId", AttributeType.UUID, required = true),
            FieldDeclaration("roleId", AttributeType.UUID, required = true),
        )

        override fun execute(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
        ): CommandResult {
            rejectFields(context, fields)?.let { throw it }
            executed += fields
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            prepared += context.causes
            lastProvenance = fieldProvenance
            contexts += context
            rejectFields(context, fields)?.let { throw it }
            val named = when {
                commandType == UPDATE_OBJECT -> "objectId"
                "sourceId" in fields -> "sourceId"
                else -> "identityId"
            }
            if (commandType != "CREATE_OBJECT") {
                val identity = UUID.fromString((fields.getValue(named) as TypedValue.Text).value)
                rejection(commandType, context, identity)?.let { throw it }
            }
            prepareFailure?.let { failure ->
                if (failure is RejectedRulePackageLoad) LoadRejections.rules { throw failure } else throw failure
            }
            return object : PreparedProcessCommand {
                override val outcome = outcomeOf(fields)
                override val previousRelationPresent = previousRelation
                val values = fields
            }.also { lastPrepared = it to fields }
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            applyFailure?.let { throw it }
            applied += checkNotNull(lastPrepared).second
            return written(contexts.last(), checkNotNull(lastPrepared).second, lastProvenance)
        }
    }

    protected open fun rejection(type: String, context: ProcessCommandContext, identity: UUID): CommandRejected? =
        if (context.causes.actors.any { it.identityId == identity || it.principalId in blocked }) {
            CommandRejected("OWN_ADVANTAGE_REJECTED")
        } else null

    protected open fun relationCommands() = false

    protected open fun advances(type: String) = false

    protected var lastPrepared: Pair<PreparedProcessCommand, Map<String, ObjectValue>>? = null
    private var lastProvenance = emptyList<ProcessFieldProvenance>()

    /** Ausgang des vorbereiteten Befehls mit [fields]; [written] führt ihn aus. Die Vorgabe schreibt keine Version. */
    protected open fun outcomeOf(fields: Map<String, ObjectValue>) = CommandResult.Outcome.APPLIED

    protected open fun written(
        context: ProcessCommandContext, fields: Map<String, ObjectValue>, provenance: List<ProcessFieldProvenance>,
    ) = CommandResult(outcomeOf(fields))

    protected fun latest() = versions.getValue(versions.lastKey()).instance

    protected fun dept(instance: ObjectInstance) = (instance.properties["dept"] as? TypedValue.Text)?.value

    /** Urheberausgabe der Kandidatenauswertung zum Schritt und der Version, bis zu der der Kandidat liest. */
    protected var candidateReads: (StepRef, Long) -> StepReadCauses =
        { ref, _ -> subjectReads(read.content.stepOf(ref)) }
    private var candidateVersion = 0L

    /** Antwort auf die Frage nach den Eingängen berechneter Attribute; die Vorgabe kennt keine Regel. */
    internal var calculationInputs: CalculationInputs = { _, _, _, attributeIds -> attributeIds }

    /** Je Kandidatenauswertung die Transaktion und die ausgewertete Objektversion, in der Reihenfolge der Aufrufe. */
    protected val evaluatedIn = mutableListOf<Pair<Transaction, Long>>()

    protected val candidates: ProcessCandidateCauseEvaluation = withCandidateCauses({ tx, _, step, candidate, results, _ ->
        evaluatedIn += tx to candidate.inputObjectVersion
        chooseFailure?.let { throw it }
        candidateVersion = candidate.inputObjectVersion
        try {
            candidateInputs(step, candidate, results)
        } catch (read: OpenRead) {
            read.record(candidateReads(step, candidateVersion))
            throw read
        }
    }, { ref, candidate -> candidateNodes(ref, candidate) }, { ref, field, inputs -> recordedValue(ref, field, inputs) },
        { tx, owner, type, reads -> calculationInputs(tx, owner, type, reads) },
    ) { ref, _ -> candidateReads(ref, candidateVersion) }

    protected open fun candidateNodes(step: StepRef, candidate: CandidateSubject) =
        nodeReads(read.content.stepOf(step), candidate)

    protected open fun recordedValue(step: StepRef, field: String, inputs: RecordedFieldInputs): ObjectValue =
        inputs.subject.properties.getValue("owner")

    protected open fun candidateInputs(step: StepRef, candidate: CandidateSubject, results: Map<String, Boolean>): CandidateStepInputs {
        val instance = candidate.instance
        fun read(attribute: String) = CandidateRead("identity", instance.id, candidate.positionVersions[attribute] ?: candidate.inputObjectVersion, attribute)
        return if (step.stepId == "check") {
            CandidateStepInputs(
                StepInputs(dept(instance) == "berichte", UUID.randomUUID(), emptyMap()),
                ruleDependencies = CandidateDependencies(listOf(read("dept"))),
            )
        } else if (step.stepId in ZUSATZREGELN) {
            CandidateStepInputs(
                StepInputs(true, UUID.randomUUID(), emptyMap()),
                ruleDependencies = CandidateDependencies(listOf(read("role"))),
            )
        } else {
            CandidateStepInputs(
                StepInputs(null, null, fieldsOf(instance, step.stepId)),
                fieldDependencies = if (isUpdate(step.stepId)) mapOf(
                    "typeId" to CandidateDependencies(emptyList()), "objectId" to CandidateDependencies(emptyList()),
                    "properties.label" to CandidateDependencies(listOf(read("owner"))),
                ) else mapOf(
                    "identityId" to CandidateDependencies(listOf(read("owner"))),
                    "roleId" to CandidateDependencies(listOf(read("role"))),
                ),
            )
        }
    }

    /** Urheberausgabe der Auswertung am heutigen Stand. */
    protected open fun currentReads(step: StepRef): StepReadCauses = subjectReads(read.content.stepOf(step))

    /** Auswertung eines Schritts am heutigen Stand, ohne Standwahl. */
    protected open fun currentInputs(step: StepRef): StepInputs = when (step.stepId) {
        "check" -> StepInputs(dept(latest()) == "berichte", UUID.randomUUID(), emptyMap())
        in ZUSATZREGELN -> StepInputs(true, UUID.randomUUID(), emptyMap())
        else -> StepInputs(null, null, fieldsOf(latest(), step.stepId))
    }

    /** Felder eines Befehls; `o_cmd` nennt als `identityId` stets [OTHER]. */
    protected fun fieldsOf(instance: ObjectInstance, stepId: String): Map<String, ObjectValue> =
        if (isUpdate(stepId)) mapOf(
            "typeId" to TypedValue.Text("identity"), "objectId" to TypedValue.Text(instance.id.toString()),
            "properties.label" to (instance.properties["owner"] ?: TypedValue.Text("ohne")),
        ) else assignmentOf(instance, stepId)

    private fun isUpdate(stepId: String) =
        (read.content.processes.single().step(stepId) as? Step.ApplyCommand)?.commandType == UPDATE_OBJECT

    private fun assignmentOf(instance: ObjectInstance, stepId: String): Map<String, ObjectValue> = mapOf(
        "identityId" to TypedValue.Text(
            if (stepId == "o_cmd") OTHER.toString()
            else (instance.properties["owner"] as? TypedValue.Text)?.value ?: instance.id.toString(),
        ),
        "roleId" to TypedValue.Text((instance.properties["role"] as? TypedValue.Text)?.value ?: role.toString()),
    )

    protected val commandLedger = object : CommandLedger {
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
    }

    protected val provenanceStore: ObjectVersionProvenanceStore = object : ObjectVersionProvenanceStore {
        override fun read(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
            throughVersion: Long,
        ): List<ObjectVersionWithProvenance> {
            if (historyMissing) throw io.github.pt9912.openiam.blf.api.TransactionFailed(
                io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.CONFLICT,
            )
            return (if (objectId == subject) versions else related[objectId] ?: sortedMapOf())
                .subMap(fromVersion, throughVersion + 1).values.mapNotNull(historyRow)
        }

        override fun record(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
            provenance: ObjectVersionProvenance,
        ) = error("nicht gebraucht")
    }

    /** Zähler mit Name, Zuwachs und Attributen sowie die Logeinträge des Kerns. */
    protected val counted = mutableListOf<Triple<String, Long, Map<String, String>>>()
    protected val logged = mutableListOf<LogEntry>()

    /** Die Ereignisse, die `EMIT_EVENT` erzeugte. */
    protected val emitted = mutableListOf<EventDraft>()

    protected val kernel = ProcessKernel(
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
        evaluation = withCauses({ _, _, step, _, _, _ -> currentInputs(step) }) { ref -> currentReads(ref) },
        handlers = listOf(Handler(), Handler(END_ASSIGNMENT), Handler(DELETE_RELATION), Handler(UPDATE_OBJECT),
            Handler("REPLACE_RELATION"), Handler("CREATE_RELATION"), Handler("CREATE_OBJECT")),
        eventTypes = EVENTS,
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
        ledger = commandLedger,
        commandModes = ProcessCommandModes { _, _, type, _ -> if (advances(type)) CounterMode.ADVANCE else null },
        counters = object : CounterStore {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long {
                if (counter is CounterKey.Package) check(mode == CounterMode.SHARED)
                else {
                    rightsModes += mode
                    if (mode == CounterMode.ADVANCE) rightsAdvances++
                }
                return 0
            }

            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
        },
        standwahl = StandwahlPorts(
            { _, _, _, _ ->
                lockOrder += "object"
                lockedRow(latest().takeUnless { subjectMissing })
            },
            provenanceStore,
            candidates,
        ),
        eventWriter = EventWriter { _, _, event -> emitted += event },
        objects = object : ObjectStoreReads by unusedReads() {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ) = latest()
        },
        state = { LifecycleState.READY },
        observability = signals(),
    )

    private fun signals() = object : ObservabilityPort {
        override fun currentTraceContext(): TraceContext? = null
        override fun startSpan(span: SpanStart): Span = error("nicht gebraucht")
        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            counted += Triple(name, delta, attributes)
        }
        override fun record(name: String, value: Double, attributes: Map<String, String>) = error("nicht gebraucht")
        override fun gauge(name: String, read: () -> List<Sample>): Registration = error("nicht gebraucht")
        override fun log(entry: LogEntry) { logged += entry }
    }

    protected fun actor(principal: String, identity: UUID) = ActorRecord("test", principal, identityId = identity)

    /** Urheber [actors] mit dem Erzeuger, den auch die Menge des ausgewerteten Objekts trägt ([NO_ACTOR]). */
    protected fun causes(vararg actors: ActorRecord) =
        CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), actors.toSet())

    /** Schreibt Version [version] mit [properties] und Herkunft der Urheber [by]; ohne [by] ohne Herkunft. */
    protected fun version(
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
    protected fun started(eventVersion: Long, vararg by: ActorRecord): UUID {
        val id = start(eventVersion, *by, correlation = "c-$eventVersion")
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        return id
    }

    protected fun start(eventVersion: Long, vararg by: ActorRecord, correlation: String): UUID {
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

    protected fun dropEventVersion(instanceId: UUID) {
        val row = rows.getValue(instanceId.toString())
        rows[instanceId.toString()] = Record(row.fields + ("trigger_object_version" to null))
    }

    protected fun stepAssign(instanceId: UUID): StepOutcome =
        kernel.step(kernel.claim(tenant).single { it.instanceId == instanceId })

    protected fun instance(instanceId: UUID) =
        ProcessInstances(records).decode(tenant, rows.getValue(instanceId.toString()))

    /** Die Instanz, wie sie ein Kern ohne `originalState` anlegte. */
    protected fun withoutList(instanceId: UUID) = instance(instanceId).copy(originalState = null)

    /** Die Ereignisse `PROCESS_STEP_SELECTION` mit Ausgang, Grund, Kennungen und Versionen. */
    protected fun selections() = appended.filter { it.action == "PROCESS_STEP_SELECTION" }

    protected fun executedSelection(
        id: UUID, candidate: ProcessDecisionBasis.Candidate, reason: AuditProcessSelection.Reason, locked: Long,
        followUp: UUID? = null, step: String = "assign", branch: String? = null,
    ) = listOf(
        Triple("EXECUTED", ObjectRef("PROCESS_INSTANCE", null, id.toString(), null),
            AuditProcessSelection(step, reason, 1, locked, candidate, branch, followUp)),
    )

    protected fun followUps(parent: UUID) = rows.values.map { ProcessInstances(records).decode(tenant, it) }
        .filter { it.followUpOf?.instanceId == parent }

    /** Herkunft, Anlageschlüssel und Ereignisgrundlage der Zeile [instanceId]; die Lease-Felder ändert `claim`. */
    protected fun anlage(instanceId: UUID) = rows.getValue(instanceId.toString()).fields.filterKeys {
        it in setOf("follow_up_of", "start_key", "trigger_event_id", "trigger_object_version", "trigger_causes")
    }

    /** Wegwechselzahl, Rückwechsel, Schritt und Status der Instanz [id]. */
    protected fun wege(id: UUID) =
        instance(id).let { listOf(it.pathChanges, it.branchReturns, it.currentStep, it.status) }

    protected fun observed() = selections().map { Triple(it.outcome, it.objectRef, it.processSelection) }
}

/** Objektlesung, deren jede Operation scheitert. */
private fun unusedReads(): ObjectStoreReads = Proxy.newProxyInstance(
    ObjectStoreReads::class.java.classLoader, arrayOf(ObjectStoreReads::class.java),
) { _, method, _ -> error("${method.name} nicht gebraucht") } as ObjectStoreReads

/** Die Identität, die `o_cmd` stets nennt. */
internal val OTHER: UUID = UUID.fromString("00000000-0000-0000-0000-0000000000a9")

/** Ein `APPLY_COMMAND` der Art [command] mit Literalfeldern; [next] nennt den Folgeschritt. */
internal fun befehlsschritt(stepId: String, next: String? = null, command: String = "ASSIGN_ROLE") =
    """{"stepId": "$stepId", "type": "APPLY_COMMAND", "commandType": "$command",""" +
        (next?.let { """ "next": "$it",""" } ?: "") +
        """ "fields": {
        "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
        "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}}}"""

/** Zwei Zweige mit je einem Befehl; beide halten danach in einem Zeitgeberschritt. */
internal val WEGE = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
  {"stepId": "route", "type": "BRANCH", "on": "check", "then": "t_cmd", "otherwise": "o_cmd"},
  ${befehlsschritt("t_cmd", "halt")}, ${befehlsschritt("o_cmd", "halt")},
  {"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}]"""

/** Regelschritte hinter dem Branch in [WEGE_REGELN]. */
internal val ZUSATZREGELN = setOf("t_rule", "o_rule")

/** Wie [WEGE], mit je einem Regelschritt aus [ZUSATZREGELN] vor `t_cmd` und `o_cmd`. */
internal val WEGE_REGELN = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
  {"stepId": "route", "type": "BRANCH", "on": "check", "then": "t_rule", "otherwise": "o_rule"},
  {"stepId": "t_rule", "type": "EVALUATE_RULE", "ruleId": "r"}, ${befehlsschritt("t_cmd", "halt")},
  {"stepId": "o_rule", "type": "EVALUATE_RULE", "ruleId": "r"}, ${befehlsschritt("o_cmd", "halt")},
  {"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}]"""

/** Wie [WEGE], `t_cmd` und `o_cmd` sind je ein `UPDATE_OBJECT`. */
internal val WEGE_UPDATE = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
  {"stepId": "route", "type": "BRANCH", "on": "check", "then": "t_cmd", "otherwise": "o_cmd"},
  ${updateschritt("t_cmd")}, ${updateschritt("o_cmd")},
  {"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}]"""

/** Ein `UPDATE_OBJECT` am auslösenden Objekt vor `halt`, der `label` aus `owner` schreibt. */
private fun updateschritt(stepId: String) =
    """{"stepId": "$stepId", "type": "APPLY_COMMAND", "commandType": "$UPDATE_OBJECT", "next": "halt", "fields": {
        "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
        "objectId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
        "properties": {"label": {"op": "attr", "source": "resource", "name": "owner"}}}}"""

/** Nach dem Branch die Befehle `first_cmd` und `second_cmd` nacheinander. */
internal val ZWEI_BEFEHLE = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
  {"stepId": "route", "type": "BRANCH", "on": "check", "then": "first_cmd", "otherwise": "END"},
  ${befehlsschritt("first_cmd", "second_cmd")}, ${befehlsschritt("second_cmd")}]"""

/** Wie [WEGE], `t_cmd` beendet eine Zuweisung. */
internal val WEGE_ENDE = """[{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"},
  {"stepId": "route", "type": "BRANCH", "on": "check", "then": "t_cmd", "otherwise": "o_cmd"},
  ${befehlsschritt("t_cmd", "halt", END_ASSIGNMENT)}, ${befehlsschritt("o_cmd", "halt")},
  {"stepId": "halt", "type": "WAIT_FOR_TIMER", "durationSeconds": "86400"}]"""

private const val CORRELATION_INDEX = "blf_process_instance_correlation"

private val EVENTS = listOf(
    EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false),
    EventTypeDeclaration("Gemeldet.v1", declared = true),
)
private const val END_ASSIGNMENT = "END_ASSIGNMENT"
private const val DELETE_RELATION = "DELETE_RELATION"
private const val UPDATE_OBJECT = "UPDATE_OBJECT"
