package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RuleStandContent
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
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessAdvance
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RecordStore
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
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.process.ProcessActivation.Decision
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.model.loadRejectionAuditUnavailable
import io.github.pt9912.openiam.blf.model.checkTransactionAttempts
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/**
 * Sperrart des Rechtezählers für einen Befehl mit seinen ausgewerteten Feldern (SPEC-386 Nr. 6), bestimmt in der
 * Transaktion des Schritts nach der Sperre; `null` ist `SHARED`.
 */
fun interface ProcessCommandModes {
    fun mode(tx: Transaction, tenantId: TenantId, commandType: String, fields: Map<String, ObjectValue>): CounterMode?
}

/** Ausgang eines Schritts; `RESTING`: Der Mandant ist nicht `ACTIVE`, die Instanz bleibt unverändert. */
enum class StepOutcome { STEPPED, RETRY, FAILED, ABORTED, DISCARDED, RESTING }

/**
 * Prozesskern über die persistierte Instanz (SPEC-124, SPEC-454 Nr. 3 und 7).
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
 * Den Rechtezähler nimmt der Schritt als erste Anweisung (SPEC-386 Nr. 6): erhöhend für ein `END_ASSIGNMENT`, das eine
 * Zuweisung beendet, und für einen Befehl, für den [commandModes] `ADVANCE` nennt, sonst geteilt. Ein `END_ASSIGNMENT`
 * ohne Aufzeichnung beginnt erhöhend; beendet er im Wegwechsel oder mit `NO_EFFECT` nichts, beginnt er geteilt neu.
 * Verlangt der Befehl nach der Auswertung seiner Felder oder nach seinem Ergebnis einen anderen Modus als den
 * gehaltenen, beginnt der Schritt nach dem Rollback mit diesem neu; mehr als `transactionAttempts` Wechsel enden mit
 * `CONFLICT`.
 *
 * Warteschritte halten ihre Frist und den Ereignisverbrauch ohne Lease. Die Anlage und Vormerkung teilen die
 * Schlüssel-Sperre der Korrelation. Ein gebundener Adapter erhält offene Aufrufe nach Commit.
 *
 * Ist [standwahl] gebunden, wählt ein fälliger Befehl einer Instanz mit Ereignisversion und einem
 * [ProcessCandidateCommandHandler] seinen Stand nach SPEC-401 Nr. 4 ([ProcessStandwahl]): Er sperrt das auslösende
 * Objekt, danach die Instanz `EXCLUSIVE`, bereitet den gewählten Kandidaten vor und wendet ihn an. Weist die
 * Vorbereitung von N mit `OWN_ADVANTAGE_REJECTED` ab, bereitet er O mit dessen Urhebern vor (d)). Die Urheber und
 * Regelergebnisse des gewählten Kandidaten gelten für den Kontext, die Regelergebnisse tragen `processBasis`. Wählt die
 * Wahl O wegen einer hinzugekommenen Identität, legt derselbe Commit die Folgeinstanz an (f)). Fehlende Herkunft endet
 * nach g) ohne Wiederholung in `FAILED`.
 *
 * Führt der gewählte Kandidat einen anderen Weg als den gelaufenen, schreibt der Commit den Wegwechsel ohne Befehl
 * (e)): Die Instanz steht am Ziel des ersten abweichenden `BRANCH` mit den Regelergebnissen des Kandidaten davor,
 * `pathChanges` wächst um eins und bei der Wahl von O hält `branchReturns` die Rückwechselgrenze; der Zielschritt
 * läuft beim nächsten fälligen Aufruf. Die `commandId` eines Befehls trägt die Wegwechselzahl.
 *
 * Die Wahl des abweichenden Kandidaten, der Rückgriff auf O, die Folgeanlage und der Wegwechsel schreiben im selben
 * Commit `PROCESS_STEP_SELECTION` mit `EXECUTED`; fehlende Herkunft schreibt es mit `REJECTED` im Commit von `FAILED`
 * (SPEC-123).
 *
 * Grenze: Aktivitäten und Audit beim Übergang nach `FAILED` außer
 * bei fehlender Herkunft.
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
    private val execution: ProcessExecution? = null,
    eventRetention: Duration = Duration.ofDays(30),
    val commandModes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
    standwahl: StandwahlPorts? = null,
) : ProcessStarter, BackgroundWorkPort, ProcessStepPort, ActivationParticipant {
    /** JVM-Konstruktor der Form ohne [StandwahlPorts] samt Standardwerten. */
    @Deprecated("Frühere Parameterform", level = DeprecationLevel.HIDDEN)
    constructor(
        unitOfWork: UnitOfWork, tenants: TenantRegistry, records: RecordStore, catalog: CatalogView,
        evaluation: StepEvaluation, handlers: List<ProcessCommandHandler>, audit: ProcessStepAudit, clock: Clock,
        claimSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE, random: Random = Random.Default,
        transactionAttempts: Int = TRANSACTION_MAX_ATTEMPTS, ledger: CommandLedger? = null,
        counters: CounterStore? = null, eventTypes: List<EventTypeDeclaration> = emptyList(),
        execution: ProcessExecution? = null, eventRetention: Duration = Duration.ofDays(30),
        commandModes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
    ) : this(
        unitOfWork, tenants, records, catalog, evaluation, handlers, audit, clock, claimSize, random,
        transactionAttempts, ledger, counters, eventTypes, execution, eventRetention, commandModes, standwahl = null,
    )

    private val ledger = ledger ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val counters = counters ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val handlers = handlers.associateBy { it.commandType }
    /**
     * Befehle der gebundenen Handler und die Ereignistypen, mit denen der Kern Regelpakete liest. Ohne [standwahl] ist
     * keine Befehlsart `candidate`.
     */
    val declarations = declarations(handlers, eventTypes, standwahl != null)
    private val loaded = ConcurrentHashMap<String, List<ProcessDefinition>>()
    private val activation = ProcessActivation(records, catalog, claimSize)
    private val instances = ProcessInstances(records)
    private val claims = ProcessClaimPlanner(::definition, evaluation)
    private val awaiting = ProcessAwaiting(records, clock, eventRetention, claimSize)
    private val dispatcher = execution?.let {
        ProcessDispatch(unitOfWork, records, this.counters, tenants, clock, it, claimSize, ::backoff)
    }
    private val aborts = ProcessAborts(activation, instances, records, audit, clock, claimSize,
        ::dispatchFields, ::clearCommands, ::lockPackage)
    private val events = ProcessEvents(records, catalog, activation, instances, awaiting, audit, clock, claimSize,
        ::definitions, ::definition, ::dispatchFields, ::clearCommands, aborts::finishAbort)
    private val commands = ProcessCommandStep(

        this.handlers, standwahl?.let { ProcessStandwahl(it.objects, it.versions, it.evaluation) }, commandModes,
        this.ledger, instances, awaiting, records, audit, clock, ::evaluate, ::context, events::insertInstance,
    )

    init {
        require(this.handlers.size == handlers.size) { "je Befehlsart höchstens ein Handler" }
        require(!eventRetention.isZero && !eventRetention.isNegative) { "EVENT_CAUSES_RETENTION ist positiv" }
        require(claimSize >= 1) { "claimSize ist mindestens 1 (SPEC-420)" }
        checkTransactionAttempts(transactionAttempts)
    }

    override fun declarations(): ProcessDeclarations = declarations

    override fun activated(
        tx: Transaction, tenantId: TenantId, stand: RuleStandContent, activatedAt: Instant,
        actor: Actor, causes: CauseSet,
    ) = activation.activated(tx, tenantId, stand, activatedAt, actor, causes)

    override fun start(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        events.accept(tx, tenantId, EventTrigger.of(entry))
    }

    /** Nimmt den bereits verifizierten Brokereingang in dessen Transaktion auf. */
    fun receive(
        tx: Transaction, tenantId: TenantId, eventId: UUID, type: String, body: ByteArray,
        occurredAt: Instant, causes: CauseSet,
    ) = events.accept(tx, tenantId, EventTrigger.read(eventId, type, body, occurredAt, causes, aggregateId = null))

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (work !in setOf(BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_ABORT,
                BackgroundWork.PROCESS_CLEANUP)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        val state = if (work == BackgroundWork.PROCESS_CLEANUP) null else TenantState.ACTIVE
        return when (scope) {
            is WorkScope.Tenant -> runTenant(work, scope.tenantId)
            WorkScope.AllTenants -> {
                val listed = persistence {
                    retrying(TransactionScope.Installation) { tx -> tenants.list(tx, state) }
                }
                runAcrossTenants(work, listed)
            }
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    private fun runAcrossTenants(work: BackgroundWork, listed: List<Tenant>): WorkResult {
        var processed = 0
        var more = false
        var persistenceFailure: BlfException? = null
        listed.filter { it.state != TenantState.DELETED }.forEach { tenant ->
            try {
                val result = runTenant(work, tenant.tenantId)
                processed += result.processed
                more = more || result.more
            } catch (failure: BlfException) {
                if (failure.code != ErrorCode.PERSISTENCE_UNAVAILABLE) throw failure
                if (persistenceFailure == null) persistenceFailure = failure
            }
        }
        persistenceFailure?.let { throw it }
        return WorkResult(processed, more)
    }

    private fun runTenant(work: BackgroundWork, tenantId: TenantId): WorkResult = when (work) {
        BackgroundWork.PROCESS_CLEANUP ->
            persistence { retrying(TransactionScope.Tenant(tenantId)) { awaiting.cleanup(it, tenantId) } }
        BackgroundWork.PROCESS_WAKE -> persistence { dispatcher?.run(tenantId) ?: WorkResult(0, false) }
        BackgroundWork.PROCESS_ABORT -> persistence { abortGroup(tenantId) }
        BackgroundWork.PROCESS_STEP -> {
            if (execution != null) WorkResult(0, false) else {
                val picked = claimDue(tenantId)
                val executed = picked.claimed.count { step(it) !in setOf(StepOutcome.DISCARDED, StepOutcome.RESTING) }
                WorkResult(picked.progressed + executed, picked.more)
            }
        }
        else -> throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    /** Übernimmt fällige Instanzen des Mandanten; geliefert werden die übernommenen mit ihrer neuen `leaseVersion`. */
    fun claim(tenantId: TenantId): List<ProcessInstance> = claimDue(tenantId).claimed

    private data class Due(val claimed: List<ProcessInstance>, val progressed: Int, val more: Boolean)

    private fun claimDue(tenantId: TenantId): Due = auditedClaim(
        ErrorCode.PERSISTENCE_UNAVAILABLE, { closed -> readRemainingDue(tenantId, closed) },
    ) {
        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, tenantId)) return@retrying Due(emptyList(), 0, false)
            val now = clock.now()
            val page = records.find(tx, tenantId, TABLE, due(now, claimSize))
            val ordered = page.records.map { instances.decode(tenantId, it) }.sortedBy { it.instanceId.toString() }
            val decisions = ordered.associateWith { activation.abortFor(tx, it) }
            val marked = ordered.filter { decisions.getValue(it) is Decision.Marked }.mapTo(mutableSetOf()) { it.instanceId }
            val candidates = ordered.filter { it.instanceId !in marked }.associate { current ->
                current.instanceId to claimPlan(tx, current, now, decisions.getValue(current))
            }

            ordered.filter { it.instanceId in marked || candidates[it.instanceId]?.terminal == true }
                .forEach { clearCommands(tx, it) }
            ordered.map { it.packageId }.distinct().sorted().forEach { lockPackage(tx, tenantId, it) }
            val claimed = mutableListOf<ProcessInstance>()
            val audits = mutableListOf<AuditEventDraft>()
            var progressed = 0
            for (current in ordered) {
                val decision = activation.abortFor(tx, current)
                if (decision is Decision.Marked) {
                    if (current.instanceId !in marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    audits += aborts.finishAbort(tx, current, decision.abort)

                    progressed++
                } else {
                    val candidate = candidates[current.instanceId] ?: throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    requireClaimable(candidate, decision)
                    val taken = claimOne(tx, candidate, now)
                    if (taken != null) claimed += taken
                    else if (candidate.waitChanges != null) progressed++
                }
            }
            if (audits.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(tenantId), audits)
            Due(claimed, progressed, page.next != null)
        }
    }

    private fun claimPlan(tx: Transaction, current: ProcessInstance, now: Instant, decision: Decision): ProcessClaimPlan {
        val plan = claims.plan(tx, current, now)
        requireClaimable(plan, decision)
        return plan
    }

    /** Vor einem neuen Versuch ist die Zuordnung geklärt; eine geschuldete Abschlussbuchung bleibt möglich. */
    private fun requireClaimable(plan: ProcessClaimPlan, decision: Decision) {
        if (decision is Decision.Marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        if (decision == Decision.Unresolved && !plan.exhausted) sequenceUnavailable()
    }

    private fun readRemainingDue(tenantId: TenantId, closed: Boolean): Due = persistence {

        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            val more = active(tx, tenantId) &&
                records.find(tx, tenantId, TABLE, due(clock.now(), 1)).records.isNotEmpty()
            Due(emptyList(), if (closed) 1 else 0, more)
        }
    }

    private fun due(now: Instant, limit: Int) = RecordQuery(
        DUE_INDEX, listOf(text(RUNNING)), to = Bound(RecordValue.DateTime(now), inclusive = true), limit = limit,
    )

    /**
     * Sperrt die Instanz `EXCLUSIVE` (SPEC-454 Nr. 11), bevor einer der drei Wege schreibt; weicht der gesperrte Stand
     * vom gelesenen ab, ist das ein Konflikt.
     */
    private fun claimOne(tx: Transaction, plan: ProcessClaimPlan, now: Instant): ProcessInstance? {
        val current = plan.current
        instances.lockUnchanged(tx, current)
        if (plan.waitChanges != null) {
            if (!instances.write(tx, current, plan.waitChanges)) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            return null
        }
        if (plan.exhausted) {
            if (!instances.write(tx, current, mapOf("status" to text(FAILED), "lease_until" to null))) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            return null
        }
        val leaseUntil = now.plus(plan.definition.stepTimeoutSeconds?.let(Duration::ofSeconds) ?: STEP_TIMEOUT)
        val taken = current.copy(
            stepAttempts = current.stepAttempts + 1,
            leaseVersion = current.leaseVersion + 1,
            nextRunAt = leaseUntil,
            leaseUntil = leaseUntil,
        )
        val changes = mapOf(
            "step_attempts" to TypedValue.Integer(taken.stepAttempts),
            "lease_version" to TypedValue.Integer(taken.leaseVersion),
            "lease_until" to RecordValue.DateTime(leaseUntil),
            "next_run_at" to RecordValue.DateTime(leaseUntil),
        )
        if (!instances.write(tx, current, changes)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        return taken
    }

    override fun advance(execution: ProcessExecutionRef): ProcessAdvance {
        val attempt = auditedClaim(afterExhausted = { AdvanceRead(null, null) }) {
            retrying(TransactionScope.Tenant(execution.tenantId)) { tx ->
                counters.lock(tx, execution.tenantId, CounterKey.Rights, CounterMode.SHARED)
                val state = tenants.find(tx, execution.tenantId, LockMode.SHARED)?.state
                if (state == null || state == TenantState.DELETED) return@retrying AdvanceRead(null, DONE)
                if (state != TenantState.ACTIVE) return@retrying AdvanceRead(null, wait(backoff(1)))
                val current = find(tx, execution) ?: return@retrying AdvanceRead(null, DONE)
                val now = clock.now()
                if (current.status != RUNNING) return@retrying AdvanceRead(null, DONE)
                val decision = activation.abortFor(tx, current)
                if (decision is Decision.Marked) {
                    aborts.finishMarked(tx, current)
                    return@retrying AdvanceRead(null, DONE)
                }
                if (current.nextRunAt > now) return@retrying AdvanceRead(null, status(current, now))
                val plan = claimPlan(tx, current, now, decision)
                if (plan.terminal) clearCommands(tx, current)
                lockPackage(tx, current.tenantId, current.packageId)
                requireClaimable(plan, activation.abortFor(tx, current))
                AdvanceRead(claimOne(tx, plan, now), null)
            }
        }
        attempt.response?.let { return it }
        attempt.claimed?.let(::step)
        return persistence {
            retrying(TransactionScope.Tenant(execution.tenantId)) { tx ->
                find(tx, execution)?.let { status(it, clock.now()) } ?: DONE
            }
        }
    }

    private data class AdvanceRead(val claimed: ProcessInstance?, val response: ProcessAdvance?)

    private fun find(tx: Transaction, ref: ProcessExecutionRef): ProcessInstance? =
        instances.read(tx, ref.tenantId, ref.instanceId, LockMode.NONE)
            ?.takeIf { it.correlationId == ref.correlationId }

    private fun status(current: ProcessInstance, now: Instant): ProcessAdvance = when {
        current.status != RUNNING -> DONE
        current.nextRunAt > now -> wait(Duration.between(now, current.nextRunAt))
        else -> ProcessAdvance(ProcessNext.CONTINUE)
    }

    private fun dispatchFields(kind: String, now: Instant): Map<String, RecordValue?> =
        if (dispatcher == null) emptyMap() else ProcessDispatch.pending(kind, now)

    /** Merkt beim Initialisieren den offenen Adapteraufruf für jede laufende Instanz vor. */
    fun restoreExecutions() = persistence { dispatcher?.restore() }

    /**
     * Merkt in der Transaktion des Aufrufers den Adapter-Abbruch einer bereits `ABORTED` gewordenen Instanz vor.
     * Die Instanz liest der Aufruf unter `EXCLUSIVE` (SPEC-454 Nr. 11).
     */
    fun enqueueCancellation(tx: Transaction, execution: ProcessExecutionRef) {
        if (dispatcher == null) return
        val current = instances.read(tx, execution.tenantId, execution.instanceId, LockMode.EXCLUSIVE)
            ?.takeIf { it.correlationId == execution.correlationId && it.status == ABORTED } ?: return
        if (!instances.write(tx, current, dispatchFields(ProcessDispatch.CANCEL, clock.now()))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    private fun evaluate(tx: Transaction, instance: ProcessInstance, ref: StepRef): StepInputs =
        evaluation.evaluate(
            tx, instance.tenantId, ref, instance.subjectId, instance.matched(), instance.correlationId,
        )

    /**
     * Führt den offenen Schritt einer von [claim] übernommenen Instanz aus. Definition, Wirkung und Wertung einer
     * Ausnahme laufen in einem Vorgang von [LoadRejections] (SPEC-041 i)).
     */
    fun step(claimed: ProcessInstance): StepOutcome = LoadRejections.within {
        var maxAttempts: Int? = null
        try {
            val scope = TransactionScope.Tenant(claimed.tenantId)
            val conflicts = Conflicts(transactionAttempts)
            val definition = retrying(scope, conflicts) { tx -> readLeasedDefinition(tx, claimed) }
                ?: return@within StepOutcome.ABORTED

            maxAttempts = definition.maxAttempts ?: MAX_ATTEMPTS
            val step = definition.step(claimed.currentStep)
            applyWithRights(scope, claimed, definition, step, conflicts)
        } catch (resting: Resting) {
            StepOutcome.RESTING
        } catch (fenced: Fenced) {
            StepOutcome.DISCARDED
        } catch (ended: FinalWithoutEffect) {
            LOG.log(System.Logger.Level.WARNING, "EVALUATION_ERROR ${claimed.currentStep}: ${ended.reason}")
            finishFinal(claimed, maxAttempts, ended.event)
        } catch (failure: RuntimeException) {
            finishStepFailure(claimed, maxAttempts, failure)
        }
    }

    /** Der bereits festgelegte Abbruch braucht auch bei einer übernommenen Lease keinen Paketinhalt. */
    private fun readLeasedDefinition(tx: Transaction, claimed: ProcessInstance): ProcessDefinition? {
        if (activation.abortFor(tx, claimed) !is Decision.Marked) return stepSource { definition(tx, claimed) }
        counters.lock(tx, claimed.tenantId, CounterKey.Rights, CounterMode.SHARED)
        if (!active(tx, claimed.tenantId)) throw Resting()
        val current = held(tx, claimed) ?: throw Fenced()
        aborts.finishMarked(tx, current)
        return null
    }

    private fun finishFinal(claimed: ProcessInstance, maxAttempts: Int?, event: AuditEventDraft?): StepOutcome = try {
        fail(claimed, event, maxAttempts, countAttempt = true, final = true)
    } catch (_: Fenced) {
        StepOutcome.DISCARDED
    }

    /**
     * Ladeabweisung, Abweisungsereignis und Code kommen allein aus [StepSourceFailure]. Eine vermerkte
     * `RejectedRulePackageLoad` bzw. `RejectedModelLoad` erfasst `LOADED` mit ihrem Stand und Code; die des Modells ist
     * `POLICY_UNAVAILABLE` (SPEC-386 Nr. 5) und damit kein Versuch (SPEC-401 Nr. 3 e) (3)). Eine `BlfException` oder
     * `CommandRejected` eines anderen Vertrags (Datenhaltung, Zähler, Ledger) zählt als Versuch ohne Code und ohne
     * Stand.
     */
    private fun finishStepFailure(claimed: ProcessInstance, maxAttempts: Int?, failure: RuntimeException): StepOutcome {
        if (failure is TransactionFailed && failure.kind == TransactionFailed.Kind.OUTCOME_UNKNOWN) {
            return StepOutcome.DISCARDED
        }
        val source = (failure as? StepSourceFailure)?.failure
        val rejection = source as? CommandRejected
        val load = source as? RejectedRulePackageLoad
        val model = source as? RejectedModelLoad
        val loadEvent = load?.let { loadRejection(claimed, it.rejectedStand, it.code) }
            ?: model?.let { loadRejection(claimed, it.stand, it.code) }
        val event = loadEvent ?: rejection?.event
        val code = if (model != null) ErrorCode.POLICY_UNAVAILABLE.name
        else (source as? BlfException)?.code?.name ?: rejection?.reasonCode
        val knownLimit = maxAttempts ?: MAX_ATTEMPTS.takeIf { load != null }
        return try {
            fail(claimed, event, knownLimit, countAttempt = code !in POLICY_RETRY_CODES, final = code in FINAL_CODES)
        } catch (_: Fenced) {
            StepOutcome.DISCARDED
        } catch (failed: RuntimeException) {
            (load ?: model)?.let { loadRejectionAuditUnavailable(it.code) }
            StepOutcome.DISCARDED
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
                    }
                    if (aborts.stopBeforeEffect(tx, current)) return@retrying StepOutcome.ABORTED
                    audit.afterStep(tx) {
                        applyStep(tx, current, definition, step, key, replay, mode)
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
        held: CounterMode,
    ): StepOutcome {
        val ref = current.stepRef(step.stepId)
        var results = current.results
        var extra = emptyMap<String, RecordValue?>()
        val next = when (step) {
            is Step.EvaluateRule -> {
                val inputs = stepSource { evaluate(tx, current, ref) }
                results = results.filter { it.stepId != step.stepId } +
                    ProcessInstance.StepResult(step.stepId, inputs.matched == true, checkNotNull(inputs.decisionId))
                step.next ?: definition.following(step)
            }
            is Step.ApplyCommand -> {
                val key = checkNotNull(commandKey)
                val chosen = commands.execute(tx, current, definition, step, ref, key, replay, held)
                chosen?.let {
                    results = it.results
                    extra = it.changes
                }
                chosen?.target ?: step.next ?: definition.following(step)
            }
            is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer -> error("Schritt benötigt keine Lease")
        }
        val following = settleBranches(definition, next, results.associate { it.stepId to it.matched })
        val now = clock.now()
        if (current.leaseUntil?.let { now >= it } == true) throw Fenced()
        val changes = mapOf(
            "status" to text(if (following == ProcessDefinition.END) COMPLETED else RUNNING),
            "current_step" to text(following),
            "results" to ProcessInstances.encodeResults(results),
            "step_attempts" to TypedValue.Integer(0),
            "lease_until" to null,
            "wait_until" to waitingDeadline(definition, following, now),
            "next_run_at" to RecordValue.DateTime(now),
        ) + extra
        if (following == ProcessDefinition.END) clearCommands(tx, current)
        instances.lockUnchanged(tx, current)
        if (!instances.write(tx, current, changes)) throw Fenced()
        return StepOutcome.STEPPED
    }

    private fun lockPackage(tx: Transaction, tenantId: TenantId, packageId: String) {
        counters.lock(tx, tenantId, CounterKey.Package(packageId), CounterMode.SHARED)
    }

    private fun abortGroup(tenantId: TenantId): WorkResult = retrying(TransactionScope.Tenant(tenantId)) { tx ->
        counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
        if (!active(tx, tenantId)) return@retrying WorkResult(0, false)
        aborts.group(tx, tenantId)
    }

    private fun clearCommands(tx: Transaction, instance: ProcessInstance) =
        ledger.removeByCaller(tx, instance.tenantId, CommandCaller.Process(instance.instanceId))

    /**
     * Ereignis der Abweisung, Backoff nach `PROVISIONING_BACKOFF` (SPEC-166) bzw. `FAILED`, solange die Lease gehört;
     * mit [final] `FAILED` ohne Wiederholung.
     */
    private fun fail(
        claimed: ProcessInstance, rejected: AuditEventDraft?, maxAttempts: Int?, countAttempt: Boolean,
        final: Boolean = false,
    ): StepOutcome =
        retrying(TransactionScope.Tenant(claimed.tenantId)) { tx ->
            counters.lock(tx, claimed.tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (!active(tx, claimed.tenantId)) return@retrying StepOutcome.RESTING
            val current = held(tx, claimed) ?: return@retrying StepOutcome.DISCARDED
            if (activation.abortFor(tx, current) is Decision.Marked) {
                aborts.finishMarked(tx, current)
                return@retrying StepOutcome.ABORTED
            }
            val attempts = current.stepAttempts - if (countAttempt) 0 else 1
            val exhausted = final || countAttempt &&
                attempts >= (maxAttempts ?: definition(tx, current).maxAttempts ?: MAX_ATTEMPTS)
            val changes = failureChanges(exhausted, attempts)
            if (exhausted) clearCommands(tx, current)
            lockPackage(tx, current.tenantId, current.packageId)
            if (activation.abortFor(tx, current) is Decision.Marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)

            instances.lockUnchanged(tx, current)
            if (!instances.write(tx, current, changes)) throw Fenced()
            rejected?.let { audit.append(tx, TransactionScope.Tenant(current.tenantId), listOf(it)) }
            if (exhausted) StepOutcome.FAILED else StepOutcome.RETRY
        }

    private fun failureChanges(exhausted: Boolean, attempts: Long): Map<String, RecordValue?> =
        if (exhausted) {
            mapOf("status" to text(FAILED), "lease_until" to null)
        } else {
            mapOf(
                "lease_until" to null,
                "step_attempts" to TypedValue.Integer(attempts),
                "next_run_at" to RecordValue.DateTime(clock.now().plus(backoff(attempts))),
            )
        }

    private fun loadRejection(instance: ProcessInstance, stand: RejectedStand, code: ErrorCode): AuditEventDraft =
        stand.loadRejection(instance.tenantId, instance.correlationId, code, clock.now(), UUID.randomUUID())

    /** Die Folge-Transaktion schreibt Audit und gegebenenfalls das Ende der erschöpften Instanz. */
    private fun <T> auditedClaim(
        workerError: ErrorCode? = null, afterExhausted: (Boolean) -> T, work: () -> T,
    ): T = try {
        persistence(work)
    } catch (rejection: ClaimLoadRejected) {
        val closed = recordClaimRejection(rejection)
        if (rejection.exhausted) afterExhausted(closed)
        else throw BlfException(workerError ?: rejection.failure.code)
    }

    private fun recordClaimRejection(rejection: ClaimLoadRejected): Boolean {
        val tenantId = rejection.instance.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val draft = loadRejection(rejection.instance, rejection.failure.rejectedStand, rejection.failure.code)
        return try {
            retrying(scope) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                if (rejection.exhausted && !finishExpiredLease(tx, rejection.instance)) return@retrying false
                audit.append(tx, scope, listOf(draft))
                rejection.exhausted
            }
        } catch (failure: RuntimeException) {
            loadRejectionAuditUnavailable(rejection.failure.code)
        }
    }

    /**
     * Liest die Instanz ohne Sperre, entfernt ihre Befehlsschlüssel und sperrt sie danach `EXCLUSIVE` (Folge nach
     * SPEC-386 Nr. 6); weicht der gesperrte Stand vom gelesenen ab, ist das ein Konflikt.
     */
    private fun finishExpiredLease(tx: Transaction, expired: ProcessInstance): Boolean {
        if (!active(tx, expired.tenantId)) return false
        val current = instances.read(tx, expired.tenantId, expired.instanceId, LockMode.NONE)
            ?.takeIf { it.correlationId == expired.correlationId } ?: return false
        val deadline = current.leaseUntil ?: return false
        if (current.status != RUNNING || current.leaseVersion != expired.leaseVersion ||
            current.currentStep != expired.currentStep || deadline != expired.leaseUntil || clock.now() < deadline
        ) return false
        clearCommands(tx, current)
        lockPackage(tx, current.tenantId, current.packageId)
        val decision = activation.abortFor(tx, current)
        if (decision is Decision.Marked) {
            audit.append(tx, tx.scope, listOf(aborts.finishAbort(tx, current, decision.abort)))

            return true
        }
        instances.lockUnchanged(tx, current)
        if (!instances.write(tx, current, mapOf("status" to text(FAILED), "lease_until" to null))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        return true
    }

    /** Der Stand vor Ausführung. Das abschließende Compare-and-Set hält die Lease über die gesamte Wirkung. */
    private fun held(tx: Transaction, claimed: ProcessInstance): ProcessInstance? =
        instances.read(tx, claimed.tenantId, claimed.instanceId, LockMode.NONE)
            ?.takeIf {
                it.status == RUNNING && it.leaseVersion == claimed.leaseVersion &&
                    it.currentStep == claimed.currentStep &&
                    it.leaseUntil?.let { deadline -> clock.now() < deadline } == true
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

    private fun definition(tx: Transaction, instance: ProcessInstance): ProcessDefinition =
        definitions(tx, instance.tenantId, instance.packageId, instance.definitionVersion, instance.packageDigest)
            .firstOrNull { it.id == instance.definitionId }
            ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "${instance.packageId}/${instance.definitionId}")

    /**
     * Definitionen des Stands nach der Prüfung beim Laden ([PackageLoad], SPEC-041 d)): Weicht der Stand des Katalogs
     * ab oder scheitert der Umschlag oder eine Operation, ist das `RejectedRulePackageLoad` mit dem Stand; jede andere
     * Abweisung des Inhalts ist `RULE_SNAPSHOT_UNAVAILABLE`. Das Laden mit dem Katalog ist ein Ladevertrag: seine
     * `RejectedRulePackageLoad` ist in [LoadRejections] vermerkt.
     */
    private fun definitions(
        tx: Transaction,
        tenantId: TenantId,
        packageId: String,
        version: String,
        digest: String,
    ): List<ProcessDefinition> =
        loaded["$tenantId|$packageId|$version|$digest"] ?: LoadRejections.rules {
            val content = catalog.standContent(tx, tenantId, packageId, version)
                ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "$packageId: Stand fehlt")
            val ref = RejectedStand(packageId, version, digest)
            if (content.stand.digest != digest) {
                throw RejectedRulePackageLoad(ref, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            }
            val read = PackageLoad.read(content.canonical, ref, declarations)
            read.content.processes.also { loaded["$tenantId|$packageId|$version|$digest"] = it }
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

    companion object {
        const val TABLE = "blf_process_instance"
        const val DUE_INDEX = "blf_process_instance_due"

        /** Eindeutiger Index über `start_key` (SPEC-454 Nr. 11). */
        const val START_INDEX = "blf_process_instance_start"
        private val DONE = ProcessAdvance(ProcessNext.DONE)
        private val LOG: System.Logger = System.getLogger(ProcessKernel::class.java.name)
        private val POLICY_RETRY_CODES = setOf(ErrorCode.POLICY_UNAVAILABLE.name, ErrorCode.POLICY_LIMIT_EXCEEDED.name)

        /** Abweisungen ohne Wiederholung (SPEC-401 Nr. 3 e) (3), SPEC-402 Nr. 8). */
        private val FINAL_CODES = setOf(ErrorCode.OWN_ADVANTAGE_REJECTED.name, ErrorCode.CAUSES_MISSING.name)
        const val RUNNING = "RUNNING"
        const val COMPLETED = "COMPLETED"
        const val FAILED = "FAILED"
        const val ABORTED = "ABORTED"
        private const val END_ASSIGNMENT = ProcessCommandStep.END_ASSIGNMENT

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

/** Statuswechsel und wiederanlaufende Abarbeitung persistierter Prozessabbrüche. */
private class ProcessAborts(
    private val activation: ProcessActivation,
    private val instances: ProcessInstances,
    private val records: RecordStore,
    private val audit: ProcessStepAudit,
    private val clock: Clock,
    private val claimSize: Int,
    private val dispatchFields: (String, Instant) -> Map<String, RecordValue?>,
    private val clearCommands: (Transaction, ProcessInstance) -> Unit,
    private val lockPackage: (Transaction, TenantId, String) -> Unit,
) {
    private fun requireMarked(tx: Transaction, current: ProcessInstance): ProcessActivation.Abort =
        (activation.abortFor(tx, current) as? Decision.Marked)?.abort
            ?: throw TransactionFailed(TransactionFailed.Kind.CONFLICT)

    fun finishMarked(tx: Transaction, current: ProcessInstance) {
        clearCommands(tx, current)
        lockPackage(tx, current.tenantId, current.packageId)
        audit.append(tx, tx.scope, listOf(finishAbort(tx, current, requireMarked(tx, current))))
    }

    /**
     * Eine Statusänderung trägt die Entscheidung, den Adapterauftrag und ihre einmalige Audit-Aussage gemeinsam.

     * Die Befehlsschlüssel hat der Aufrufer zuvor entfernt.
     */
    fun finishAbort(tx: Transaction, current: ProcessInstance, decision: ProcessActivation.Abort): AuditEventDraft {
        instances.lockUnchanged(tx, current)
        val now = clock.now()
        val changes = mapOf("status" to text(ProcessKernel.ABORTED), "lease_until" to null, "wait_until" to null) +
            dispatchFields(ProcessDispatch.CANCEL, now)
        if (!instances.write(tx, current, changes)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        return AuditEventDraft(
            tenantId = current.tenantId, auditId = UUID.randomUUID(), actor = decision.actor,
            action = "PROCESS_INSTANCE_ABORT",
            objectRef = ObjectRef("PROCESS_INSTANCE", null, current.instanceId.toString(), null),
            occurredAt = now, correlationId = current.correlationId, outcome = "EXECUTED",
        )
    }

    /** In der laufenden Gruppentransaktion ist der Mandant aktiv und der Rechtezähler geteilt gesperrt. */
    fun group(tx: Transaction, tenantId: TenantId): WorkResult {
        if (activation.pending(tx, tenantId) == null) return WorkResult(0, false)
        val selected = selectGroup(tx, tenantId)
        val ordered = selected.instances.sortedBy { it.instanceId.toString() }
        ordered.forEach { clearCommands(tx, it) }
        ordered.map { it.packageId }.distinct().sorted().forEach { lockPackage(tx, tenantId, it) }
        val audits = ordered.map { current -> finishAbort(tx, current, requireMarked(tx, current)) }
        if (!selected.more && !selected.unresolved) activation.drainPending(tx, tenantId)
        if (audits.isNotEmpty()) audit.append(tx, tx.scope, audits)
        return WorkResult(audits.size, selected.more)
    }

    private data class Group(val instances: List<ProcessInstance>, val more: Boolean, val unresolved: Boolean)

    private fun selectGroup(tx: Transaction, tenantId: TenantId): Group {
        val selected = mutableListOf<ProcessInstance>()
        var more = false
        var unresolved = false
        var query = RecordQuery(ProcessKernel.DUE_INDEX, listOf(text(ProcessKernel.RUNNING)), limit = claimSize)
        do {
            val page = records.find(tx, tenantId, ProcessKernel.TABLE, query)
            for (row in page.records) {
                val current = instances.decode(tenantId, row)
                when (activation.abortFor(tx, current)) {
                    Decision.Clear -> Unit
                    Decision.Unresolved -> unresolved = true
                    is Decision.Marked -> {
                        if (selected.size == claimSize) {
                            more = true
                            break
                        }
                        selected += current
                    }
                }
            }
            query = query.copy(after = page.next)
        } while (query.after != null && !more)
        return Group(selected, more, unresolved)
    }

    /** Vor der Schrittwirkung unter der geteilten Katalogsperre gilt die persistierte Abbruchentscheidung. */
    fun stopBeforeEffect(tx: Transaction, current: ProcessInstance): Boolean {
        if (activation.abortFor(tx, current) is Decision.Marked) {
            finishMarked(tx, current)
            return true
        }
        lockPackage(tx, current.tenantId, current.packageId)
        when (activation.abortFor(tx, current)) {
            is Decision.Marked -> throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            Decision.Unresolved -> stepSource { sequenceUnavailable() }
            Decision.Clear -> Unit
        }
        return false
    }
}

/** Start und Ereignisfortsetzung in der Transaktion der Ereignisquelle. */
private class ProcessEvents(
    private val records: RecordStore,
    private val catalog: CatalogView,
    private val activation: ProcessActivation,
    private val instances: ProcessInstances,
    private val awaiting: ProcessAwaiting,
    private val audit: ProcessStepAudit,
    private val clock: Clock,
    private val claimSize: Int,
    private val definitions: (Transaction, TenantId, String, String, String) -> List<ProcessDefinition>,
    private val definition: (Transaction, ProcessInstance) -> ProcessDefinition,
    private val dispatchFields: (String, Instant) -> Map<String, RecordValue?>,
    private val clearCommands: (Transaction, ProcessInstance) -> Unit,
    private val finishAbort: (Transaction, ProcessInstance, ProcessActivation.Abort) -> AuditEventDraft,
) {
    fun accept(tx: Transaction, tenantId: TenantId, event: EventTrigger) {
        val prepared = prepareEventAborts(tx, tenantId, event)
        awaiting.lock(tx, tenantId, event.correlationId)
        if (!awaiting.record(tx, tenantId, event)) {
            if (prepared.isNotEmpty()) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            return
        }
        val abortAudits = markWaiting(tx, tenantId, event, prepared)
        val subjectId = event.subjectId
        if (subjectId != null) {
            for (stand in catalog.activeStands(tx, tenantId)) {
                definitions(tx, tenantId, stand.packageId, stand.version, stand.digest)
                    .filter { it.trigger.eventType == event.type && it.trigger.typeId == event.typeId }
                    .filter { it.trigger.change == null || it.trigger.change == event.change }
                    .filter { activation.effective(tx, tenantId, stand.packageId, it.id, event.occurredAt) }
                    .forEach { definition ->
                        val instanceId = UUID.nameUUIDFromBytes("$tenantId|${definition.id}|${event.eventId}".toByteArray())
                        if (records.get(tx, tenantId, ProcessKernel.TABLE, listOf(RecordValue.Uuid(instanceId)), LockMode.NONE) != null)
                            return@forEach
                        val bound = ProcessRef(stand.packageId, definition.id, stand.version)
                        val key = StartKey.ordinary(definition.id, event.eventId)
                        insertInstance(tx, tenantId, instanceId, bound, stand.digest, definition, event, key, emptyMap())
                    }
            }
        }
        if (abortAudits.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(tenantId), abortAudits)
    }

    fun insertInstance(
        tx: Transaction,
        tenantId: TenantId,
        instanceId: UUID,
        bound: ProcessRef,
        digest: String,
        definition: ProcessDefinition,
        event: EventTrigger,
        startKey: String,
        extra: Map<String, RecordValue?>,
    ) {
        val first = settleBranches(definition, definition.steps.first().stepId, emptyMap())
        val now = clock.now()
        val fields = mapOf(
            "instance_id" to RecordValue.Uuid(instanceId),
            "package_id" to text(bound.packageId),
            "definition_id" to text(definition.id),
            "definition_version" to text(bound.definitionVersion),
            "package_digest" to text(digest),
            "trigger_event_id" to RecordValue.Uuid(event.eventId),
            "trigger_occurred_at" to RecordValue.DateTime(event.occurredAt),
            "subject_id" to event.subjectId?.let(RecordValue::Uuid),
            "causes" to text(CauseSetCodec.write(event.causes)),
            "trigger_object_version" to event.objectVersion?.let(TypedValue::Integer),
            "trigger_causes" to text(CauseSetCodec.write(event.causes))
                .takeIf { event.type == EventTrigger.OBJECT_CHANGED },
            "path_changes" to TypedValue.Integer(0),
            "branch_returns" to ProcessInstances.encodeBranchReturns(emptyList()),
            "start_key" to text(startKey),
            "awaited" to AwaitedEvent.encode(awaiting.forNewInstance(tx, tenantId, event, definition.steps)),
            "wait_until" to waitingDeadline(definition, first, now),
            "status" to text(if (first == ProcessDefinition.END) ProcessKernel.COMPLETED else ProcessKernel.RUNNING),
            "correlation_id" to text(event.correlationId),
            "current_step" to text(first),
            "results" to RecordValue.Json("[]"),
            "step_attempts" to TypedValue.Integer(0),
            "next_run_at" to RecordValue.DateTime(now),
            "lease_version" to TypedValue.Integer(0),
            "lease_until" to null,
        )
        val wake = if (first == ProcessDefinition.END) emptyMap() else dispatchFields(ProcessDispatch.WAKE, now)
        records.insert(tx, tenantId, ProcessKernel.TABLE, Record(fields + extra + wake))
    }

    /** Bereitet die Ledger-Entfernung für persistierte Abbrüche vor Korrelation und Instanzsperren vor. */
    private fun prepareEventAborts(tx: Transaction, tenantId: TenantId, input: EventTrigger): Set<UUID> {
        if (activation.pending(tx, tenantId) == null || awaiting.recorded(tx, tenantId, input.eventId)) return emptySet()
        var query = correlated(input.correlationId)
        val affected = mutableListOf<ProcessInstance>()
        do {
            val page = records.find(tx, tenantId, ProcessKernel.TABLE, query)
            affected += page.records.map { instances.decode(tenantId, it) }.filter { activation.abortFor(tx, it) is Decision.Marked }
            query = query.copy(after = page.next)
        } while (query.after != null)
        affected.sortedBy { it.instanceId.toString() }.forEach { clearCommands(tx, it) }
        return affected.mapTo(mutableSetOf()) { it.instanceId }
    }

    private fun correlated(correlationId: String) = RecordQuery(
        "blf_process_instance_correlation", listOf(text(correlationId), text(ProcessKernel.RUNNING)), limit = claimSize,
    )

    private fun markWaiting(
        tx: Transaction, tenantId: TenantId, input: EventTrigger, prepared: Set<UUID>,
    ): List<AuditEventDraft> {
        val audits = mutableListOf<AuditEventDraft>()
        var query = correlated(input.correlationId)
        do {
            val page = records.find(tx, tenantId, ProcessKernel.TABLE, query)
            for (record in page.records) {
                val key = listOf(requireNotNull(record.fields["instance_id"]))
                val current = records.get(tx, tenantId, ProcessKernel.TABLE, key, LockMode.EXCLUSIVE)
                    ?.let { instances.decode(tenantId, it) } ?: continue
                if (current.status != ProcessKernel.RUNNING) continue
                when (val decision = activation.abortFor(tx, current)) {
                    is Decision.Marked -> {
                        if (current.instanceId !in prepared) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                        audits += finishAbort(tx, current, decision.abort)
                    }
                    Decision.Clear -> markOne(tx, current, AwaitedEvent.from(input, clock.now()), sequenceKnown = true)
                    Decision.Unresolved -> markOne(tx, current, AwaitedEvent.from(input, clock.now()), sequenceKnown = false)
                }
            }
            query = query.copy(after = page.next)
        } while (query.after != null)
        return audits
    }

    private fun markOne(tx: Transaction, current: ProcessInstance, event: AwaitedEvent, sequenceKnown: Boolean) {

        if (current.status != ProcessKernel.RUNNING || event.eventId == current.triggerEventId ||
            event.occurredAt < current.triggerOccurredAt || current.awaited.any { it.eventId == event.eventId }
        ) return
        val remaining = definition(tx, current).steps.dropWhile { it.stepId != current.currentStep }
        if (remaining.filterIsInstance<Step.WaitForEvent>().none(event::matches)) return
        if (!sequenceKnown) sequenceUnavailable()
        val changes = mutableMapOf<String, RecordValue?>("awaited" to AwaitedEvent.encode(current.awaited + event))
        val currentStep = remaining.firstOrNull() as? Step.WaitForEvent
        if (currentStep != null && current.waitUntil != null && event.matches(currentStep) &&
            event.markedAt < current.waitUntil
        ) {
            changes["next_run_at"] = RecordValue.DateTime(event.markedAt)
            changes += dispatchFields(ProcessDispatch.WAKE, event.markedAt)
        }
        if (!instances.write(tx, current, changes)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

}

/** Befehle der [handlers] mit [eventTypes]; `candidate` bleibt allein mit Standwahl ([standwahl]). */
private fun declarations(
    handlers: List<ProcessCommandHandler>, eventTypes: List<EventTypeDeclaration>, standwahl: Boolean,
) = ProcessDeclarations(
    ProcessDeclarations.of(handlers).commands.map { it.copy(candidate = it.candidate && standwahl) },
    eventTypes.toList(),
)

private fun wait(duration: Duration): ProcessAdvance {
    val millis = duration.toMillis()
    val rounded = if (duration > Duration.ofMillis(millis)) millis + 1 else millis
    return ProcessAdvance(ProcessNext.WAIT, Duration.ofMillis(rounded))
}

private fun commandKey(instance: ProcessInstance, step: Step.ApplyCommand) = CommandKey(
    instance.tenantId, CommandCaller.Process(instance.instanceId), "ProcessCommands.execute",
    commandId(instance, step),
)

/**
 * `commandId` nach SPEC-401 Nr. 3 c): Instanz, Schritt und die festgeschriebene Wegwechselzahl; ohne Wegwechsel,
 * auch unter einem anderen Auslöser, ist sie 0, die Ordnungszahl des einzigen Befehls im Schritt.
 */
private fun commandId(instance: ProcessInstance, step: Step) =
    "${instance.instanceId}:${step.stepId}:${instance.pathChanges}"

private fun text(value: String) = TypedValue.Text(value)

private fun sequenceUnavailable(): Nothing = throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)

private class Fenced : RuntimeException("Lease nicht mehr gehalten")

private class Resting : RuntimeException()
/**
 * Ports der Standwahl nach SPEC-401 Nr. 4; ohne sie wirkt ein Befehl ohne Standwahl. [objects] liest das auslösende
 * Objekt am gesperrten Stand (`EXCLUSIVE`).
 */
class StandwahlPorts(
    val objects: LockedObjects,
    val versions: ObjectVersionProvenanceStore,
    val evaluation: ProcessCandidateEvaluation,
)

/** Liest ein Objekt mit Zeilensperre `EXCLUSIVE` (SPEC-386 Nr. 6); `null`, wenn es nicht besteht. */
fun interface LockedObjects {
    fun lock(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): ObjectInstance?
}
