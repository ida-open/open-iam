package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Step
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/** Ausgang eines Schritts; `RESTING`: Der Mandant ist nicht `ACTIVE`, die Instanz bleibt unverändert. */
enum class StepOutcome { STEPPED, RETRY, FAILED, DISCARDED, RESTING }

/** Instanz (SPEC-124) in der Teilmenge des Wegs; `results` in der Reihenfolge der Ausführung. */
data class ProcessInstance(
    val tenantId: TenantId,
    val instanceId: UUID,
    val packageId: String,
    val definitionId: String,
    val definitionVersion: String,
    val packageDigest: String,
    val subjectId: UUID?,
    val causes: CauseSet,
    val status: String,
    val correlationId: String,
    val currentStep: String,
    val results: List<StepResult>,
    val stepAttempts: Long,
    val leaseVersion: Long,
) {
    data class StepResult(val stepId: String, val matched: Boolean, val decisionId: UUID)

    fun matched(): Map<String, Boolean> = results.associate { it.stepId to it.matched }
}

/**
 * Prozesskern ohne Prozess-Adapter (SPEC-124, SPEC-454 Nr. 3 und 7) über `RecordStore` in `blf_process_instance`.
 *
 * [start] legt in der Transaktion der Mutation je Definition eines aktiven Stands, deren Auslöser das Ereignis trifft,
 * genau eine Instanz an: `instanceId` folgt aus Mandant, Definition und Ereignis, ein schon bestehender Datensatz
 * bleibt. Die Instanz bindet den Stand (SPEC-005 Nr. 3) und beginnt beim ersten Schritt.
 *
 * `runDue(PROCESS_STEP)` übernimmt je Mandant in einer Transaktion bis zu [claimSize] fällige Instanzen — Lease per
 * Compare-and-Set auf `leaseVersion`, `stepAttempts` + 1, Lease für den Timeout des Schritts — und schreibt fest; eine
 * Instanz, deren Versuche erschöpft sind, geht statt dessen nach `FAILED`. Danach führt je Instanz eine Transaktion den
 * offenen Schritt aus, mit Befehl und allem, was sein Handler schreibt, und schaltet die Instanz per Compare-and-Set
 * auf die eigene `leaseVersion` weiter; ein folgendes `BRANCH` entscheidet dieselbe Transaktion. Scheitert etwas, rollt
 * alles zurück; eine eigene Transaktion erfasst dann das Ereignis einer [CommandRejected] und setzt das Backoff bzw.
 * `FAILED`. Ein Absturz zählt als Versuch: Die Lease läuft ab, und die nächste Übernahme setzt am offenen Schritt fort.
 * In einem Mandanten, der nicht `ACTIVE` ist, ruht die Arbeit (SPEC-454 Nr. 3 a)).
 *
 * Grenze: ohne Warteschritte, Activities, Abbruch, `ExpectedEvent`, Sperre der `correlationId`, Wirkbeginn und Audit
 * beim Übergang nach `FAILED`.
 */
class ProcessKernel(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val records: RecordStore,
    private val catalog: CatalogView,
    private val evaluation: StepEvaluation,
    handlers: List<ProcessCommandHandler>,
    private val audit: ProcessStepAudit,
    private val clock: Clock,
    private val claimSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE,
    private val random: Random = Random.Default,
    private val transactionAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    ledger: CommandLedger? = null,
    counters: CounterStore? = null,
    eventTypes: List<EventTypeDeclaration> = emptyList(),
) : ProcessStarter, BackgroundWorkPort {
    private val ledger = ledger ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val counters = counters ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val handlers = handlers.associateBy { it.commandType }
    private val declarations = ProcessDeclarations.of(handlers).copy(eventTypes = eventTypes.toList())
    private val loaded = ConcurrentHashMap<String, List<ProcessDefinition>>()

    init {
        require(this.handlers.size == handlers.size) { "je Befehlsart höchstens ein Handler" }
        require(claimSize >= 1) { "claimSize ist mindestens 1 (SPEC-420)" }
        require(transactionAttempts >= 1) { "transactionAttempts ist mindestens 1 (SPEC-445)" }
    }

    override fun start(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        val event = EventTrigger.of(entry)
        val subjectId = event.subjectId ?: return
        for (stand in catalog.activeStands(tx, tenantId)) {
            definitions(tx, tenantId, stand.packageId, stand.version, stand.digest)
                .filter { it.trigger.eventType == event.type && it.trigger.typeId == event.typeId }
                .filter { it.trigger.change == null || it.trigger.change == event.change }
                .forEach { definition ->
                    val instanceId = UUID.nameUUIDFromBytes("$tenantId|${definition.id}|${event.eventId}".toByteArray())
                    if (records.get(tx, tenantId, TABLE, listOf(RecordValue.Uuid(instanceId)), LockMode.NONE) != null)
                        return@forEach
                    val first = settle(definition, definition.steps.first().stepId, emptyMap())
                    val fields = mapOf(
                        "instance_id" to RecordValue.Uuid(instanceId),
                        "package_id" to text(stand.packageId),
                        "definition_id" to text(definition.id),
                        "definition_version" to text(stand.version),
                        "package_digest" to text(stand.digest),
                        "trigger_event_id" to RecordValue.Uuid(event.eventId),
                        "trigger_occurred_at" to RecordValue.DateTime(event.occurredAt),
                        "subject_id" to RecordValue.Uuid(subjectId),
                        "causes" to text(CauseSetCodec.write(event.causes)),
                        "status" to text(if (first == ProcessDefinition.END) COMPLETED else RUNNING),
                        "correlation_id" to text(event.correlationId),
                        "current_step" to text(first),
                        "results" to RecordValue.Json("[]"),
                        "step_attempts" to TypedValue.Integer(0),
                        "next_run_at" to RecordValue.DateTime(clock.now()),
                        "lease_version" to TypedValue.Integer(0),
                        "lease_until" to null,
                    )
                    records.insert(tx, tenantId, TABLE, Record(fields))
                }
        }
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (work != BackgroundWork.PROCESS_STEP) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        return when (scope) {
            is WorkScope.Tenant -> runTenant(scope.tenantId)
            WorkScope.AllTenants -> {
                val listed = persistence {
                    retrying(TransactionScope.Installation) { tx -> tenants.list(tx, TenantState.ACTIVE) }
                }
                var processed = 0
                var more = false
                listed.forEach {
                    val result = runTenant(it.tenantId)
                    processed += result.processed
                    more = more || result.more
                }
                WorkResult(processed, more)
            }
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    private fun runTenant(tenantId: TenantId): WorkResult {
        val claimed = claim(tenantId)
        val processed = claimed.count { step(it) !in setOf(StepOutcome.DISCARDED, StepOutcome.RESTING) }
        return WorkResult(processed, more = claimed.size >= claimSize)
    }

    /** Übernimmt fällige Instanzen des Mandanten; geliefert werden die übernommenen mit ihrer neuen `leaseVersion`. */
    fun claim(tenantId: TenantId): List<ProcessInstance> = persistence {
        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, tenantId)) return@retrying emptyList()
            val now = clock.now()
            val due = RecordQuery(
                DUE_INDEX,
                listOf(text(RUNNING)),
                to = Bound(RecordValue.DateTime(now), inclusive = true),
                limit = claimSize,
            )
            val ordered = records.find(tx, tenantId, TABLE, due).records.map { instance(tenantId, it) }
                .sortedBy { it.instanceId.toString() }.map { it to definition(tx, it) }
            val exhausted = ordered.filter { (instance, definition) ->
                instance.stepAttempts >= (definition.maxAttempts ?: MAX_ATTEMPTS)
            }.map { it.first }.toSet()
            exhausted.forEach { clearCommands(tx, it) }
            ordered.mapNotNull { (instance, definition) ->
                if (instance in exhausted) {
                    if (!write(tx, instance, mapOf("status" to text(FAILED), "lease_until" to null))) {
                        throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    }
                    null
                } else {
                    val leaseUntil =
                        now.plus(definition.stepTimeoutSeconds?.let(Duration::ofSeconds) ?: STEP_TIMEOUT)
                    val taken = instance.copy(
                        stepAttempts = instance.stepAttempts + 1,
                        leaseVersion = instance.leaseVersion + 1,
                    )
                    val changes = mapOf(
                        "step_attempts" to TypedValue.Integer(taken.stepAttempts),
                        "lease_version" to TypedValue.Integer(taken.leaseVersion),
                        "lease_until" to RecordValue.DateTime(leaseUntil),
                        "next_run_at" to RecordValue.DateTime(leaseUntil),
                    )
                    taken.takeIf { write(tx, instance, changes) }
                }
            }
        }
    }

    private fun evaluate(tx: Transaction, instance: ProcessInstance, ref: StepRef): StepInputs =
        evaluation.evaluate(
            tx, instance.tenantId, ref, instance.subjectId, instance.matched(), instance.correlationId,
        )

    /** Führt den offenen Schritt einer von [claim] übernommenen Instanz aus. */
    fun step(claimed: ProcessInstance): StepOutcome = try {
        val scope = TransactionScope.Tenant(claimed.tenantId)
        val conflicts = Conflicts(transactionAttempts)
        val definition = retrying(scope, conflicts) { definition(it, claimed) }
        val step = definition.step(claimed.currentStep)
        applyWithRights(scope, claimed, definition, step, conflicts)
    } catch (resting: Resting) {
        StepOutcome.RESTING
    } catch (fenced: Fenced) {
        StepOutcome.DISCARDED
    } catch (failure: RuntimeException) {
        if (failure is TransactionFailed && failure.kind == TransactionFailed.Kind.OUTCOME_UNKNOWN) {
            StepOutcome.DISCARDED
        } else {
            fail(claimed, (failure as? CommandRejected)?.event)
        }
    }

    private fun applyWithRights(
        scope: TransactionScope.Tenant,
        claimed: ProcessInstance,
        definition: ProcessDefinition,
        step: Step,
        conflicts: Conflicts,
    ): StepOutcome {
        val ending = step is Step.ApplyCommand && step.commandType == END_ASSIGNMENT
        val key = if (step is Step.ApplyCommand) commandKey(claimed, step) else null
        var mode = if (ending) CounterMode.ADVANCE else CounterMode.SHARED
        var changes = 0
        while (true) {
            try {
                return retrying(scope, conflicts) { tx ->
                    counters.lock(tx, claimed.tenantId, CounterKey.Rights, mode)
                    if (!active(tx, claimed.tenantId)) throw Resting()
                    val replay = key?.let { ledger.lookup(tx, it) }
                    val current = held(tx, claimed) ?: throw Fenced()
                    when {
                        mode == CounterMode.ADVANCE && replay != null -> throw ChangeRightsMode(CounterMode.SHARED)
                        ending && mode == CounterMode.SHARED && replay == null ->
                            throw ChangeRightsMode(CounterMode.ADVANCE)
                    }
                    audit.afterStep(tx) {
                        applyStep(tx, current, definition, step, key, replay)
                    }
                }
            } catch (change: ChangeRightsMode) {
                // Der Moduswechsel beginnt nach dem Rollback mit einer neuen Transaktion.
                if (++changes > transactionAttempts) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                mode = change.mode
            }
        }
    }

    private fun applyStep(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        step: Step,
        commandKey: CommandKey?,
        replay: CommandReplay?,
    ): StepOutcome {
        val ref = StepRef(
            current.packageId, current.definitionVersion, current.packageDigest, current.definitionId, step.stepId,
        )
        var results = current.results
        val next = when (step) {
            is Step.EvaluateRule -> {
                val inputs = evaluate(tx, current, ref)
                results = results.filter { it.stepId != step.stepId } +
                    ProcessInstance.StepResult(step.stepId, inputs.matched == true, checkNotNull(inputs.decisionId))
                step.next ?: definition.following(step)
            }
            is Step.ApplyCommand -> {
                executeCommand(tx, current, step, ref, checkNotNull(commandKey), replay)
                step.next ?: definition.following(step)
            }
            is Step.Branch -> step.stepId
        }
        val following = settle(definition, next, results.associate { it.stepId to it.matched })
        val changes = mapOf(
            "status" to text(if (following == ProcessDefinition.END) COMPLETED else RUNNING),
            "current_step" to text(following),
            "results" to RecordValue.Json(
                CanonicalJson.write(
                    results.map {
                        mapOf(
                            "stepId" to it.stepId,
                            "matched" to it.matched,
                            "decisionId" to it.decisionId.toString(),
                        )
                    },
                ),
            ),
            "step_attempts" to TypedValue.Integer(0),
            "lease_until" to null,
            "next_run_at" to RecordValue.DateTime(clock.now()),
        )
        if (following == ProcessDefinition.END) clearCommands(tx, current)
        if (!write(tx, current, changes)) throw Fenced()
        return StepOutcome.STEPPED
    }

    private fun executeCommand(
        tx: Transaction,
        current: ProcessInstance,
        step: Step.ApplyCommand,
        ref: StepRef,
        key: CommandKey,
        replay: CommandReplay?,
    ): CommandResult {
        if (replay != null) {
            val saved = JsonReader.read(replay.result) as Map<*, *>
            return CommandResult(CommandResult.Outcome.valueOf(saved["outcome"] as String),
                (saved["resourceId"] as String?)?.let(UUID::fromString))
        }
        val inputs = evaluate(tx, current, ref)
        val handler = handlers[step.commandType]
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.commandType}: kein Handler gebunden")
        val result = handler.execute(tx, context(current, step), inputs.values)
        val stored = CanonicalJson.write(buildMap {
            put("outcome", result.outcome.name)
            result.resourceId?.let { put("resourceId", it.toString()) }
        })
        ledger.record(tx, key, null, CommandReplay(emptyList(), stored), emptyList())
        return result
    }

    private fun commandKey(instance: ProcessInstance, step: Step.ApplyCommand) = CommandKey(
        instance.tenantId, CommandCaller.Process(instance.instanceId), "ProcessCommands.execute",
        commandId(instance, step),
    )

    private fun commandId(instance: ProcessInstance, step: Step) = "${instance.instanceId}:${step.stepId}:0"

    private fun clearCommands(tx: Transaction, instance: ProcessInstance) =
        ledger.removeByCaller(tx, instance.tenantId, CommandCaller.Process(instance.instanceId))

    /**
     * Ereignis der Abweisung, Backoff nach `PROVISIONING_BACKOFF` (SPEC-166) bzw. `FAILED`, solange die Lease gehört.
     */
    private fun fail(claimed: ProcessInstance, rejected: AuditEventDraft?): StepOutcome = try {
        retrying(TransactionScope.Tenant(claimed.tenantId)) { tx ->
            counters.lock(tx, claimed.tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, claimed.tenantId)) return@retrying StepOutcome.RESTING
            val current = held(tx, claimed) ?: return@retrying StepOutcome.DISCARDED
            val exhausted = current.stepAttempts >= (definition(tx, current).maxAttempts ?: MAX_ATTEMPTS)
            val changes = if (exhausted) {
                mapOf("status" to text(FAILED), "lease_until" to null)
            } else {
                mapOf(
                    "lease_until" to null,
                    "next_run_at" to RecordValue.DateTime(clock.now().plus(backoff(current.stepAttempts))),
                )
            }
            if (exhausted) clearCommands(tx, current)
            if (!write(tx, current, changes)) throw Fenced()
            rejected?.let { audit.append(tx, TransactionScope.Tenant(current.tenantId), listOf(it)) }
            if (exhausted) StepOutcome.FAILED else StepOutcome.RETRY
        }
    } catch (failure: RuntimeException) {
        StepOutcome.DISCARDED
    }

    /** Der Stand vor Ausführung. Das abschließende Compare-and-Set hält die Lease über die gesamte Wirkung. */
    private fun held(tx: Transaction, claimed: ProcessInstance): ProcessInstance? =
        records.get(tx, claimed.tenantId, TABLE, listOf(RecordValue.Uuid(claimed.instanceId)), LockMode.NONE)
            ?.let { instance(claimed.tenantId, it) }
            ?.takeIf {
                it.status == RUNNING && it.leaseVersion == claimed.leaseVersion && it.currentStep == claimed.currentStep
            }

    private fun context(instance: ProcessInstance, step: Step) = ProcessCommandContext(
        tenantId = instance.tenantId,
        process = ProcessRef(instance.packageId, instance.definitionId, instance.definitionVersion),
        instanceId = instance.instanceId,
        stepId = step.stepId,
        commandId = commandId(instance, step),
        decisionId = instance.results.lastOrNull()?.decisionId,
        causes = instance.causes,
        correlationId = instance.correlationId,
    )

    /** Folgt `BRANCH`-Schritten ab [from] bis zum ersten anderen Schritt oder `END` (SPEC-462 Nr. 3). */
    private fun settle(definition: ProcessDefinition, from: String, matched: Map<String, Boolean>): String {
        var current = from
        while (current != ProcessDefinition.END) {
            val step = definition.step(current) as? Step.Branch ?: return current
            current = if (matched[step.on] == true) step.then else step.otherwise
        }
        return current
    }

    /** Schreibt [changes] per Compare-and-Set auf die `leaseVersion` von [current]. */
    private fun write(tx: Transaction, current: ProcessInstance, changes: Map<String, RecordValue?>): Boolean =
        records.update(
            tx,
            current.tenantId,
            TABLE,
            listOf(RecordValue.Uuid(current.instanceId)),
            Record(mapOf("lease_version" to TypedValue.Integer(current.leaseVersion), "status" to text(current.status),
                "current_step" to text(current.currentStep))),
            Record(changes),
        )

    private fun definition(tx: Transaction, instance: ProcessInstance): ProcessDefinition =
        definitions(tx, instance.tenantId, instance.packageId, instance.definitionVersion, instance.packageDigest)
            .firstOrNull { it.id == instance.definitionId }
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${instance.packageId}/${instance.definitionId}")

    /** Definitionen des Stands; die gespeicherte kanonische Form muss den Digest des Stands haben (SPEC-463 Nr. 4). */
    private fun definitions(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
        digest: String,
    ): List<ProcessDefinition> =
        loaded["$tenantId|$packageId|$version|$digest"] ?: run {
            val content = catalog.standContent(tx, tenantId, packageId, version)
                ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "$packageId: Stand fehlt")
            val read = try {
                RulePackageReader.read(content.canonical.toByteArray(Charsets.UTF_8), declarations)
            } catch (failure: PackageFormatException) {
                throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, "$packageId: ${failure.message}")
            }
            if (content.stand.digest != digest || read.digest != digest)
                throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, packageId)
            read.content.processes.also { loaded["$tenantId|$packageId|$version|$digest"] = it }
        }

    private fun instance(tenantId: TenantId, record: Record): ProcessInstance {
        fun str(column: String) = (record.fields[column] as TypedValue.Text).value
        fun long(column: String) = (record.fields[column] as TypedValue.Integer).value
        val results = (JsonReader.read((record.fields["results"] as RecordValue.Json).value) as List<*>).map {
            val result = it as Map<*, *>
            ProcessInstance.StepResult(
                result["stepId"] as String,
                result["matched"] as Boolean,
                UUID.fromString(result["decisionId"] as String),
            )
        }
        return ProcessInstance(
            tenantId = tenantId,
            instanceId = (record.fields["instance_id"] as RecordValue.Uuid).value,
            packageId = str("package_id"),
            definitionId = str("definition_id"),
            definitionVersion = str("definition_version"),
            packageDigest = str("package_digest"),
            subjectId = (record.fields["subject_id"] as? RecordValue.Uuid)?.value,
            causes = CauseSetCodec.read(str("causes")),
            status = str("status"),
            correlationId = str("correlation_id"),
            currentStep = str("current_step"),
            results = results,
            stepAttempts = long("step_attempts"),
            leaseVersion = long("lease_version"),
        )
    }

    /** `PROVISIONING_BACKOFF` (SPEC-166): 2 s · 2^(Versuch − 1), Jitter ±20 %, höchstens 300 s auch nach dem Jitter. */
    private fun backoff(attempt: Long): Duration {
        val base = 2_000.0 * Math.pow(2.0, (attempt - 1).coerceIn(0, 30).toDouble())
        val jittered = minOf(base, BACKOFF_MAX_MILLIS.toDouble()) * (1.0 + random.nextDouble(-0.2, 0.2))
        return Duration.ofMillis(minOf(jittered.toLong(), BACKOFF_MAX_MILLIS))
    }

    /** Der Mandant ist `ACTIVE`; sein Satz bleibt bis zum Ende der Transaktion geteilt gesperrt. */
    private fun active(tx: Transaction, tenantId: TenantId): Boolean =
        tenants.find(tx, tenantId, LockMode.SHARED)?.state == TenantState.ACTIVE

    private fun <T> retrying(
        scope: TransactionScope,
        conflicts: Conflicts = Conflicts(transactionAttempts),
        work: (Transaction) -> T,
    ): T {
        while (true) {
            try {
                return unitOfWork.execute(scope, work)
            } catch (failed: TransactionFailed) {
                conflicts.retryOrThrow(failed)
            }
        }
    }

    /** Ein gemeinsames Konfliktbudget für Vorprüfung, Wirkung und Replay-Neuprüfung desselben Schritts. */
    private class Conflicts(private val maximum: Int) {
        private var attempt = 1

        fun retryOrThrow(failure: TransactionFailed) {
            if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt >= maximum) throw failure
            attempt++
        }
    }

    private fun <T> persistence(block: () -> T): T = try {
        block()
    } catch (failure: TransactionFailed) {
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun text(value: String) = TypedValue.Text(value)

    private class Fenced : RuntimeException("Lease nicht mehr gehalten")

    private class Resting : RuntimeException()

    private class ChangeRightsMode(val mode: CounterMode) : RuntimeException()

    companion object {
        const val TABLE = "blf_process_instance"
        const val DUE_INDEX = "blf_process_instance_due"
        const val RUNNING = "RUNNING"
        const val COMPLETED = "COMPLETED"
        const val FAILED = "FAILED"
        private const val END_ASSIGNMENT = "END_ASSIGNMENT"

        /** `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (SPEC-420): Gruppengröße nach SPEC-486 Nr. 1. */
        const val EVENT_CAUSES_CLEANUP_BATCH_SIZE = 500

        /** Höchstversuche je Schritt ohne `retryPolicy`: `MAX_RECALC_ATTEMPTS` (SPEC-007, SPEC-214). */
        const val MAX_ATTEMPTS = 8

        /** Timeout je Schritt ohne `timeoutPolicy`: `ORDER_LEASE_DURATION` (SPEC-164, SPEC-214). */
        val STEP_TIMEOUT: Duration = Duration.ofSeconds(300)

        /** `TRANSACTION_MAX_ATTEMPTS` (SPEC-445). */
        const val TRANSACTION_MAX_ATTEMPTS = 5

        private const val BACKOFF_MAX_MILLIS = 300_000L
    }
}
