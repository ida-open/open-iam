package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.AuditEvaluation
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
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObservabilityPort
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
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WaitingProcesses
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.process.ProcessActivation.Decision
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.ProvisioningBackoff
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.TenantRun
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
 * bleibt. Die Instanz bindet den Stand (SPEC-005 Nr. 3) und beginnt beim ersten Schritt. Wartende Instanzen setzt
 * [process] in der Transaktion von `EVENT_PROCESSING` fort, [receive] in der des Brokereingangs.
 *
 * `runDue(PROCESS_STEP)` übernimmt je Mandant in einer Transaktion bis zu [claimSize] fällige Instanzen — Lease per
 * Compare-and-Set auf `leaseVersion`, `stepAttempts` + 1, Lease für den Timeout des Schritts — und schreibt fest; eine
 * Instanz, deren Versuche erschöpft sind, geht statt dessen nach `FAILED`. Danach führt je Instanz eine Transaktion den
 * offenen Schritt aus, mit Befehl und allem, was sein Handler schreibt, und schaltet die Instanz per Compare-and-Set
 * auf die eigene `leaseVersion` weiter; ein folgendes `BRANCH` entscheidet dieselbe Transaktion. Scheitert etwas, rollt
 * alles zurück; eine eigene Transaktion erfasst dann das Ereignis einer [CommandRejected] und setzt das Backoff bzw.
 * `FAILED`. Ein Absturz zählt als Versuch: Die Lease läuft ab, und die nächste Übernahme setzt am offenen Schritt fort.
 * Begann während der Lease eine Sperre des Mandanten, zählt er nicht (SPEC-454 Nr. 3 c)).
 * In einem Mandanten, der nicht `ACTIVE` ist, ruht die Arbeit (SPEC-454 Nr. 3 a)).
 *
 * Endet der Durchlauf mit einem Code aus [StepFailure.deferral], zählt er nicht als Versuch und hat keine Höchstzahl
 * (SPEC-124): Die Buchung setzt `stepAttempts` auf den Wert vor der Übernahme, erhöht `stepDeferrals` und bemisst
 * daraus die Wartezeit; nach ihrem Commit meldet [StepDeferralSignals] ihn an [observability].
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
 * Regelergebnisse gelten für den Kontext. Ausgewertete Ergebnisse tragen `processBasis`. Wählt die
 * Wahl O wegen einer hinzugekommenen Identität, legt derselbe Commit die Folgeinstanz an (f)). Fehlende Herkunft endet
 * nach g) ohne Wiederholung in `FAILED`. Bei einem Entzug im Zweifel bleibt das offene Regelergebnis ohne
 * Entscheidungskennung und Grundlage.
 *
 * Liest der gesperrte Stand an einem fälligen Befehl oder `EVALUATE_RULE` ein unbestimmtes Attribut, wirkt O, wenn sein
 * nächster Befehl ein Entzug ist (Nr. 4 a) (7)); sonst zählt der Versuch. Ein `EVALUATE_RULE` mit Ergebnis liest allein
 * den Stand beim Schritt, ohne Objektsperre und Historie.
 *
 * Die Auswertung liefert zu jedem Schritt die Urheber ihrer Lesungen ([StepCauseEvaluation], unter der Standwahl
 * [ProcessCandidateCauseEvaluation], SPEC-457 Nr. 6); fehlt eine dieser Bindungen, scheitert der Aufbau mit
 * `PORT_NOT_CONFIGURED`. Ein Regelresultat trägt sie in `results[].causes`, ein Befehl vereinigt sie mit den Urhebern
 * der Instanz. Ist eine gespeicherte Menge ungültig, endet die fällige Instanz ohne neuen Versuch in `FAILED`.
 *
 * Führt der gewählte Kandidat einen anderen Weg als den gelaufenen, schreibt der Commit den Wegwechsel ohne Befehl
 * (e)): Die Instanz steht am Ziel des ersten abweichenden `BRANCH` mit den Regelergebnissen des Kandidaten davor,
 * `pathChanges` wächst um eins und bei der Wahl von O hält `branchReturns` die Rückwechselgrenze; der Zielschritt
 * läuft beim nächsten fälligen Aufruf. Die `commandId` eines Befehls trägt die Wegwechselzahl.
 *
 * Ein `EMIT_EVENT` hängt sein Ereignis über [EventWriter] in der Transaktion des Schritts an ([ProcessEventStep]). Ist
 * ein Typ deklariert, verlangt der Aufbau dafür [EventWriter] und [ObjectStoreReads], sonst `PORT_NOT_CONFIGURED`.
 *
 * Jede neue Instanz beginnt mit leerem `originalState`; der Commit eines `UPDATE_OBJECT` unter der Standwahl verlängert
 * es (SPEC-401 Nr. 4 a) (1), (6)). Eine Instanz ohne Liste bleibt ohne.
 *
 * Die Wahl des abweichenden Kandidaten, der Rückgriff auf O, die Folgeanlage und der Wegwechsel schreiben im selben
 * Commit `PROCESS_STEP_SELECTION` mit `EXECUTED`; fehlende Herkunft schreibt es mit `REJECTED` im Commit von `FAILED`
 * (SPEC-123).
 *
 * Ein Konflikt der Pseudonymisierung wiederholt den ganzen Schritt samt Wahl höchstens einmal ([StepConflicts]).
 *
 * [runDue] und [advance] weisen außer im Zustand `READY` aus [state] mit `NOT_INITIALIZED` ab, und ein laufendes
 * [runDue] beginnt dann die Arbeit in keinem weiteren Mandanten. Übernommene Schritte schreiben fest, bis der Zustand
 * `CLOSED` ist ([LifecycleUnitOfWork], SPEC-428 Nr. 2 und Nr. 7).
 *
 * Grenze: Aktivitäten und Audit beim Übergang nach `FAILED` außer
 * bei fehlender Herkunft.
 */
class ProcessKernel(
    unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val records: RecordStore,
    private val catalog: CatalogView,
    evaluation: StepEvaluation,
    handlers: List<ProcessCommandHandler>,
    private val audit: ProcessStepAudit,
    private val clock: Clock,
    private val claimSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE,
    random: Random = Random.Default,
    private val transactionAttempts: Int = TRANSACTION_MAX_ATTEMPTS,
    ledger: CommandLedger? = null,
    counters: CounterStore? = null,
    eventTypes: List<EventTypeDeclaration> = emptyList(),
    private val execution: ProcessExecution? = null,
    eventRetention: Duration = Duration.ofDays(30),
    val commandModes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
    standwahl: StandwahlPorts? = null,
    observability: ObservabilityPort? = null,
    eventWriter: EventWriter? = null,
    objects: ObjectStoreReads? = null,
    state: () -> LifecycleState,
) : ProcessStarter, WaitingProcesses, BackgroundWorkPort, ProcessStepPort, ActivationParticipant {
    /** JVM-Konstruktor der Form ohne [state] samt Standardwerten; der Zustand ist dort immer `READY`. */
    @Deprecated("Frühere Parameterform", level = DeprecationLevel.HIDDEN)
    constructor(
        unitOfWork: UnitOfWork, tenants: TenantRegistry, records: RecordStore, catalog: CatalogView,
        evaluation: StepEvaluation, handlers: List<ProcessCommandHandler>, audit: ProcessStepAudit, clock: Clock,
        claimSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE, random: Random = Random.Default,
        transactionAttempts: Int = TRANSACTION_MAX_ATTEMPTS, ledger: CommandLedger? = null,
        counters: CounterStore? = null, eventTypes: List<EventTypeDeclaration> = emptyList(),
        execution: ProcessExecution? = null, eventRetention: Duration = Duration.ofDays(30),
        commandModes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
        standwahl: StandwahlPorts? = null, observability: ObservabilityPort? = null,
        eventWriter: EventWriter? = null, objects: ObjectStoreReads? = null,
    ) : this(
        unitOfWork, tenants, records, catalog, evaluation, handlers, audit, clock, claimSize, random,
        transactionAttempts, ledger, counters, eventTypes, execution, eventRetention, commandModes, standwahl,
        observability, eventWriter, objects, { LifecycleState.READY },
    )

    /** JVM-Konstruktor der Form ohne [EventWriter] und [ObjectStoreReads] samt Standardwerten. */
    @Deprecated("Frühere Parameterform", level = DeprecationLevel.HIDDEN)
    constructor(
        unitOfWork: UnitOfWork, tenants: TenantRegistry, records: RecordStore, catalog: CatalogView,
        evaluation: StepEvaluation, handlers: List<ProcessCommandHandler>, audit: ProcessStepAudit, clock: Clock,
        claimSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE, random: Random = Random.Default,
        transactionAttempts: Int = TRANSACTION_MAX_ATTEMPTS, ledger: CommandLedger? = null,
        counters: CounterStore? = null, eventTypes: List<EventTypeDeclaration> = emptyList(),
        execution: ProcessExecution? = null, eventRetention: Duration = Duration.ofDays(30),
        commandModes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
        standwahl: StandwahlPorts? = null, observability: ObservabilityPort? = null,
    ) : this(
        unitOfWork, tenants, records, catalog, evaluation, handlers, audit, clock, claimSize, random,
        transactionAttempts, ledger, counters, eventTypes, execution, eventRetention, commandModes, standwahl,
        observability, eventWriter = null, state = { LifecycleState.READY },
    )

    /** JVM-Konstruktor der Form ohne [ObservabilityPort] samt Standardwerten. */
    @Deprecated("Frühere Parameterform", level = DeprecationLevel.HIDDEN)
    constructor(
        unitOfWork: UnitOfWork, tenants: TenantRegistry, records: RecordStore, catalog: CatalogView,
        evaluation: StepEvaluation, handlers: List<ProcessCommandHandler>, audit: ProcessStepAudit, clock: Clock,
        claimSize: Int = EVENT_CAUSES_CLEANUP_BATCH_SIZE, random: Random = Random.Default,
        transactionAttempts: Int = TRANSACTION_MAX_ATTEMPTS, ledger: CommandLedger? = null,
        counters: CounterStore? = null, eventTypes: List<EventTypeDeclaration> = emptyList(),
        execution: ProcessExecution? = null, eventRetention: Duration = Duration.ofDays(30),
        commandModes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
        standwahl: StandwahlPorts? = null,
    ) : this(
        unitOfWork, tenants, records, catalog, evaluation, handlers, audit, clock, claimSize, random,
        transactionAttempts, ledger, counters, eventTypes, execution, eventRetention, commandModes, standwahl,
        observability = null, eventWriter = null, state = { LifecycleState.READY },
    )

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
        observability = null, eventWriter = null, state = { LifecycleState.READY },
    )

    private val unitOfWork = LifecycleUnitOfWork(unitOfWork, state)
    private val ledger = ledger ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val counters = counters ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val evaluation = evaluation as? StepCauseEvaluation ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
    private val handlers = handlers.associateBy { it.commandType }

    /** Fehlt genau dann, wenn kein Typ deklariert ist; ein Paket mit `EMIT_EVENT` lädt dann nicht. */
    private val emission =
        if (eventTypes.none { it.declared }) null else ProcessEventStep.of(eventWriter, objects, clock, catalog)

    /**
     * Befehle der gebundenen Handler und die Ereignistypen, mit denen der Kern Regelpakete liest. Ohne [standwahl] ist
     * keine Befehlsart `candidate`.
     */
    val declarations = declarations(handlers, eventTypes, standwahl != null)
    private val loaded = ConcurrentHashMap<String, List<LoadedProcessDefinition>>()
    private val activation = ProcessActivation(records, catalog, claimSize)
    private val instances = ProcessInstances(records)
    private val backoff = ProvisioningBackoff(random)
    private val deferralSignals = StepDeferralSignals(observability, clock)
    private val tenantRun = TenantRun(
        FrameworkLog(observability, clock, ProcessKernel::class.java.name), clock, "blf.work.tenant.failed",
    )
    private val claims = ProcessClaimPlanner(::definition, this.evaluation)
    private val booking = ProcessClaimBooking(activation, instances, audit, clock, backoff)
    private val declaredTypes = declarations.eventTypes.filter { it.declared }.map { it.type }.toSet()
    private val awaiting = ProcessAwaiting(records, clock, eventRetention, claimSize)
    private val dispatcher = execution?.let {
        ProcessDispatch(this.unitOfWork, records, this.counters, tenants, clock, it, claimSize, backoff)
    }
    private val aborts = ProcessAborts(activation, instances, records, audit, clock, claimSize,
        ::dispatchFields, ::clearCommands, ::lockPackage)
    private val events = ProcessEvents(records, catalog, activation, instances, awaiting, audit, clock, claimSize,
        ::definitions, ::definition, ::dispatchFields, ::clearCommands, aborts::finishAbort)
    private val commands = ProcessCommandStep(
        this.handlers, standwahl?.bind(this.ledger, instances) { tx, current -> definition(tx, current).definition }, commandModes,
        this.ledger, instances, awaiting, records, audit, clock, ::evaluate, events::insertInstance,
    )

    init {
        require(this.handlers.size == handlers.size) { "je Befehlsart höchstens ein Handler" }
        require(!eventRetention.isZero && !eventRetention.isNegative) { "EVENT_CAUSES_RETENTION ist positiv" }
        require(claimSize >= 1) { "claimSize ist mindestens 1 (SPEC-420)" }
        checkTransactionAttempts(transactionAttempts)
    }

    override fun declarations(): ProcessDeclarations = declarations

    override fun activated(publication: RegularPublication) = activation.activated(publication)

    override fun start(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        events.start(eventAuthority(tx, tenantId), EventTrigger.of(entry, entry.type in declaredTypes))
    }

    override fun process(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) =
        events.process(eventAuthority(tx, tenantId), EventTrigger.of(entry, entry.type in declaredTypes))

    /** Nimmt den bereits verifizierten Brokereingang in dessen Transaktion auf. */
    fun receive(
        tx: Transaction, tenantId: TenantId, eventId: UUID, type: String, body: ByteArray,
        occurredAt: Instant, causes: CauseSet,
    ) = events.accept(eventAuthority(tx, tenantId), EventTrigger.read(
        eventId, type, body, occurredAt, causes, aggregateId = null, declared = type in declaredTypes,
    ))

    private fun eventAuthority(tx: Transaction, tenantId: TenantId) =
        ProcessAuthority.Event(PackageLockAuthority.eventRights(counters, tx, tenantId))

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        unitOfWork.requireReady()
        if (work !in setOf(BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_ABORT,
                BackgroundWork.PROCESS_CLEANUP)) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        val listing = if (work == BackgroundWork.PROCESS_CLEANUP) null else TenantState.ACTIVE
        return when (scope) {
            is WorkScope.Tenant -> tenantRun.one(work.name, scope.tenantId) { runTenant(work, it) }
            WorkScope.AllTenants -> {
                val listed = persistence {
                    retrying(TransactionScope.Installation) { tx -> tenants.list(tx, listing) }
                }
                val open = listed.filter { it.state != TenantState.DELETED }.map { it.tenantId }
                tenantRun.all(work.name, open) {
                    unitOfWork.requireReady()
                    runTenant(work, it)
                }
            }
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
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

    /** Die Meldung einer Wiederholung ohne Versuch folgt nach dem Commit (SPEC-455 Nr. 2 b)). */
    private fun claimDue(tenantId: TenantId): Due = claimGroup(tenantId).also { due ->
        due.deferred.forEach { deferralSignals.deferred(it.current, it.code.name) }
    }

    private fun claimGroup(tenantId: TenantId): Due = auditedClaim({ closed -> readRemainingDue(tenantId, closed) }) {
        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            val locks = tenants.active(tx, tenantId)?.locks ?: return@retrying Due(emptyList(), 0, false)
            val now = clock.now()
            val page = records.find(tx, tenantId, TABLE, due(now, claimSize))
            val ordered = page.records.map { instances.decode(tenantId, it) }.sortedBy { it.instanceId.toString() }
            val decisions = ordered.associateWith { activation.abortFor(tx, it) }
            val marked = ordered.filter { decisions.getValue(it) is Decision.Marked }.mapTo(mutableSetOf()) { it.instanceId }
            val candidates = ordered.filter { it.instanceId !in marked }.associate { current ->
                current.instanceId to claimPlan(tx, current, now, decisions.getValue(current), locks)
            }

            ordered.filter { it.instanceId in marked || candidates[it.instanceId]?.terminal == true }
                .forEach { clearCommands(tx, it) }
            val holds = ordered.map { it.packageId }.distinct().sorted().associateWith { lockPackage(tx, tenantId, it) }
            val claimed = mutableListOf<ProcessInstance>()
            val deferred = mutableListOf<ClaimDeferral>()
            val audits = mutableListOf<AuditEventDraft>()
            var progressed = 0
            for (current in ordered) {
                val hold = holds.getValue(current.packageId)
                val decision = activation.abortFor(hold.tx, current)
                if (decision is Decision.Marked) {
                    if (current.instanceId !in marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    audits += aborts.finishAbort(AbortProcess.checked(activation, hold, current))

                    progressed++
                } else {
                    val candidate = candidates[current.instanceId]
                    if (candidate == null || decision != decisions.getValue(current)) {
                        throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    }
                    if (candidate is ClaimDeferral) {
                        booking.defer(hold, candidate, now)
                        deferred += candidate
                    } else if (candidate is ProcessClaimPlan) {
                        val taken = booking.claim(hold, candidate, now)
                        if (taken != null) claimed += taken
                        else if (candidate.waitChanges != null || candidate.invalidCauses) progressed++
                    }
                }
            }
            booking.append(tx, tenantId, audits, deferred)
            Due(claimed, progressed + deferred.size, page.next != null, deferred)
        }
    }

    /** Vor einem neuen Versuch ist die Zuordnung geklärt; eine geschuldete Abschlussbuchung bleibt möglich. */
    private fun claimPlan(
        tx: Transaction, current: ProcessInstance, now: Instant, decision: Decision, locks: List<TenantLock>,
    ): ProcessClaim {
        val plan = claims.plan(tx, current, now, locks)
        val open = decision == Decision.Unresolved && plan is ProcessClaimPlan && !plan.exhausted && !plan.invalidCauses
        return if (open) ClaimDeferral(current, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, stand = null) else plan
    }

    private fun readRemainingDue(tenantId: TenantId, closed: Boolean): Due = persistence {

        retrying(TransactionScope.Tenant(tenantId)) { tx ->
            val more = tenants.active(tx, tenantId) != null &&
                records.find(tx, tenantId, TABLE, due(clock.now(), 1)).records.isNotEmpty()
            Due(emptyList(), if (closed) 1 else 0, more)
        }
    }

    override fun advance(execution: ProcessExecutionRef): ProcessAdvance {
        unitOfWork.requireReady()
        val attempt = auditedClaim({ AdvanceRead(null, null) }) {
            retrying(TransactionScope.Tenant(execution.tenantId)) { tx ->
                counters.lock(tx, execution.tenantId, CounterKey.Rights, CounterMode.SHARED)
                val tenant = tenants.find(tx, execution.tenantId, LockMode.SHARED)
                if (tenant == null || tenant.state == TenantState.DELETED) return@retrying AdvanceRead(null, DONE)
                if (tenant.state != TenantState.ACTIVE) return@retrying AdvanceRead(null, wait(backoff(1)))
                val current = find(tx, execution) ?: return@retrying AdvanceRead(null, DONE)
                val now = clock.now()
                if (current.status != RUNNING) return@retrying AdvanceRead(null, DONE)
                val decision = activation.abortFor(tx, current)
                if (decision is Decision.Marked) {
                    aborts.finishMarked(tx, current)
                    return@retrying AdvanceRead(null, DONE)
                }
                if (current.nextRunAt > now) return@retrying AdvanceRead(null, status(current, now))
                val plan = claimPlan(tx, current, now, decision, tenant.locks)
                if (plan.terminal) clearCommands(tx, current)
                val hold = lockPackage(tx, current.tenantId, current.packageId)
                if (activation.abortFor(hold.tx, current) != decision) {
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
                advanceClaim(hold, plan, now)
            }
        }
        attempt.deferred?.let { deferralSignals.deferred(it.current, it.code.name) }
        attempt.response?.let { return it }
        attempt.claimed?.let(::step)
        return persistence {
            retrying(TransactionScope.Tenant(execution.tenantId)) { tx ->
                find(tx, execution)?.let { status(it, clock.now()) } ?: DONE
            }
        }
    }

    private fun advanceClaim(
        hold: ProcessAuthority.Package, plan: ProcessClaim, now: Instant,
    ): AdvanceRead = when (plan) {
        is ProcessClaimPlan -> AdvanceRead(booking.claim(hold, plan, now), null)
        is ClaimDeferral -> {
            val delay = booking.defer(hold, plan, now)
            booking.append(hold.tx, hold.tenantId, emptyList(), listOf(plan))
            AdvanceRead(null, wait(delay), plan)
        }
    }

    private fun find(tx: Transaction, ref: ProcessExecutionRef): ProcessInstance? =
        instances.read(tx, ref.tenantId, ref.instanceId, LockMode.NONE)
            ?.takeIf { it.correlationId == ref.correlationId }

    private fun dispatchFields(kind: String, now: Instant): DispatchMaintenance.Begin? =
        if (dispatcher == null) null else DispatchMaintenance.Begin.of(kind, now)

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
        val cancel = checkNotNull(dispatchFields(ProcessDispatch.CANCEL, clock.now()))
        if (!instances.write(InstanceTransition.AdapterCancellation(tx, current, cancel))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    private fun evaluate(
        tx: Transaction, instance: ProcessInstance, definition: ProcessDefinition, step: Step,
    ): BoundStepInputs {
        val output = evaluation.evaluateWithCauses(
            tx, instance.tenantId, instance.stepRef(step.stepId), instance.subjectId, instance.matched(),
            instance.correlationId,
        )
        return BoundStepInputs(output.result, ReadBinding(definition, step, output.readCauses))
    }

    /**
     * Führt den offenen Schritt einer von [claim] übernommenen Instanz aus. Definition, Wirkung und Wertung einer
     * Ausnahme laufen in einem Vorgang von [LoadRejections] (SPEC-041 i)).
     */
    fun step(claimed: ProcessInstance): StepOutcome = LoadRejections.within {
        var maxAttempts: Int? = null
        try {
            val scope = TransactionScope.Tenant(claimed.tenantId)
            val conflicts = StepConflicts(transactionAttempts)
            val loaded = retrying(scope, conflicts) { tx -> readLeasedDefinition(tx, claimed) }
                ?: return@within StepOutcome.ABORTED

            maxAttempts = loaded.definition.maxAttempts ?: MAX_ATTEMPTS
            val step = loaded.definition.step(claimed.currentStep)
            applyWithRights(scope, claimed, loaded, step, conflicts)
        } catch (resting: Resting) {
            StepOutcome.RESTING
        } catch (fenced: Fenced) {
            StepOutcome.DISCARDED
        } catch (ended: FinalWithoutEffect) {
            LOG.log(System.Logger.Level.WARNING, "EVALUATION_ERROR ${claimed.currentStep}: ${ended.reason}")
            finishFinal(claimed, maxAttempts, ended)
        } catch (failure: RuntimeException) {
            finishStepFailure(claimed, maxAttempts, failure)
        }
    }

    /** Der bereits festgelegte Abbruch braucht auch bei einer übernommenen Lease keinen Paketinhalt. */
    private fun readLeasedDefinition(tx: Transaction, claimed: ProcessInstance): LoadedProcessDefinition? {
        if (activation.abortFor(tx, claimed) !is Decision.Marked) return stepSource { definition(tx, claimed) }
        counters.lock(tx, claimed.tenantId, CounterKey.Rights, CounterMode.SHARED)
        if (tenants.active(tx, claimed.tenantId) == null) throw Resting()
        val current = held(tx, claimed) ?: throw Fenced()
        aborts.finishMarked(tx, current)
        return null
    }

    private fun finishFinal(claimed: ProcessInstance, maxAttempts: Int?, ended: FinalWithoutEffect): StepOutcome = try {
        fail(claimed, ended.events, maxAttempts, countAttempt = true, final = true, followUp = ended.followUp)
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
        if (failure is TransactionFailed && failure.kind == TransactionFailed.Kind.OUTCOME_UNKNOWN)
            return StepOutcome.DISCARDED
        val source = StepFailure(failure)
        val event = source.rejectedLoad
            ?.let { (stand, code) -> stand.loadRejection(claimed, code, clock.now()) } ?: source.event
        val knownLimit = maxAttempts ?: MAX_ATTEMPTS.takeIf { source.ruleLoad }
        return try {
            val events = listOfNotNull(event, source.additionalRejection)
            val outcome = fail(claimed, events, knownLimit, source.deferral == null, source.final)
            if (outcome == StepOutcome.RETRY) source.deferral?.let { deferralSignals.deferred(claimed, it) }
            outcome
        } catch (_: Fenced) {
            StepOutcome.DISCARDED
        } catch (failed: RuntimeException) {
            source.rejectedLoad?.let { (_, code) -> loadRejectionAuditUnavailable(code) }
            StepOutcome.DISCARDED
        }
    }

    private fun applyWithRights(
        scope: TransactionScope.Tenant,
        claimed: ProcessInstance,
        loaded: LoadedProcessDefinition,
        step: Step,
        conflicts: StepConflicts,
    ): StepOutcome {
        val ending = step is Step.ApplyCommand && step.commandType == END_ASSIGNMENT
        val key = if (step is Step.ApplyCommand) commandKey(claimed, step) else null
        var mode = if (ending) CounterMode.ADVANCE else CounterMode.SHARED
        var changes = 0
        while (true) {
            try {
                return retrying(scope, conflicts) { tx ->
                    counters.lock(tx, claimed.tenantId, CounterKey.Rights, mode)
                    if (tenants.active(tx, claimed.tenantId) == null) throw Resting()
                    val replay = key?.let { ledger.lookup(tx, it) }
                    val current = held(tx, claimed) ?: throw Fenced()
                    when {
                        mode == CounterMode.ADVANCE && replay != null -> throw ChangeRightsMode(CounterMode.SHARED)
                    }
                    val continuation = aborts.beforeEffect(tx, current, loaded) ?: return@retrying StepOutcome.ABORTED
                    audit.afterStep(continuation.tx) {
                        applyStep(continuation, key, replay, mode)
                    }
                }
            } catch (change: ChangeRightsMode) {
                // Der Moduswechsel beginnt nach dem Rollback mit einer neuen Transaktion.
                if (++changes > transactionAttempts) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                mode = change.mode
            }
        }
    }

    private fun applyStep(continuation: ContinueProcess, commandKey: CommandKey?, replay: CommandReplay?, held: CounterMode): StepOutcome {
        val tx = continuation.tx
        val current = continuation.current
        val definition = continuation.definition
        val step = definition.step(current.currentStep)
        stepSource { current.requireResultCauses() }
        var results = current.results
        var extra: PathProgress? = null
        var recorded = emptyList<OriginalStateEntry>()
        val next = when (step) {
            is Step.EvaluateRule -> {
                val ruled = if (current.originalState.orEmpty().any { it.omitted } &&
                    definition.trigger.eventType == EventTrigger.OBJECT_CHANGED
                ) {
                    commands.undetermined(continuation, null, held)
                } else try {
                    Gewaehlt(results.filter { it.stepId != step.stepId } + decided(tx, current, definition, step))
                } catch (failure: StepSourceFailure) {
                    commands.undetermined(continuation, failure, held)
                }
                results = ruled.results
                extra = ruled.changes
                ruled.target ?: step.next ?: definition.following(step)
            }
            is Step.ApplyCommand -> {
                val key = checkNotNull(commandKey)
                val chosen = commands.execute(continuation, key, replay, held)
                chosen?.let {
                    results = it.results
                    extra = it.changes
                    recorded = it.recorded
                }
                chosen?.target ?: step.next ?: definition.following(step)
            }
            is Step.EmitEvent -> checkNotNull(emission).emit(continuation, step)
            is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer -> error("Schritt benötigt keine Lease")
        }
        val following = settleBranches(definition, next, results.associate { it.stepId to it.matched })
        val now = clock.now()
        if (current.leaseUntil?.let { now >= it } == true) throw Fenced()
        if (following == ProcessDefinition.END) clearCommands(tx, current)
        instances.lockUnchanged(tx, current)
        val progress = InstanceTransition.StepProgress(continuation, following, results, now, extra, recorded)
        if (!instances.write(progress)) throw Fenced()
        return StepOutcome.STEPPED
    }

    private fun decided(
        tx: Transaction, current: ProcessInstance, definition: ProcessDefinition, step: Step.EvaluateRule,
    ): ProcessInstance.StepResult = stepSource {
        val evaluated = evaluate(tx, current, definition, step)
        ProcessInstance.StepResult(
            step.stepId, evaluated.inputs.matched == true, checkNotNull(evaluated.inputs.decisionId),
            causes = evaluated.reads.resultCauses(current.results),
        )
    }

    private fun lockPackage(tx: Transaction, tenantId: TenantId, packageId: String) =
        ProcessAuthority.Package(PackageLockAuthority.shared(counters, tx, tenantId, packageId))

    private fun abortGroup(tenantId: TenantId): WorkResult = retrying(TransactionScope.Tenant(tenantId)) { tx ->
        counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
        if (tenants.active(tx, tenantId) == null) return@retrying WorkResult(0, false)
        aborts.group(tx, tenantId)
    }

    private fun clearCommands(tx: Transaction, instance: ProcessInstance) =
        ledger.removeByCaller(tx, instance.tenantId, CommandCaller.Process(instance.instanceId))

    /**
     * Ereignis der Abweisung, Backoff nach `PROVISIONING_BACKOFF` (SPEC-166) bzw. `FAILED`, solange die Lease gehört;
     * mit [final] `FAILED` ohne Wiederholung. Das Backoff folgt den gezählten Versuchen, ohne [countAttempt] der Zahl
     * der aufeinanderfolgenden Durchläufe ohne Versuch.
     */
    private fun fail(
        claimed: ProcessInstance, events: List<AuditEventDraft>, maxAttempts: Int?, countAttempt: Boolean,
        final: Boolean = false, followUp: ProcessStandwahl.Folgegrundlage? = null,
    ): StepOutcome =
        retrying(TransactionScope.Tenant(claimed.tenantId)) { tx ->
            counters.lock(tx, claimed.tenantId, CounterKey.Rights, CounterMode.SHARED)
            if (tenants.active(tx, claimed.tenantId) == null) return@retrying StepOutcome.RESTING
            val current = held(tx, claimed) ?: return@retrying StepOutcome.DISCARDED
            if (activation.abortFor(tx, current) is Decision.Marked) {
                aborts.finishMarked(tx, current)
                return@retrying StepOutcome.ABORTED
            }
            val plan = failurePlan(tx, current, maxAttempts, countAttempt, final)
            if (plan.terminal) clearCommands(tx, current)
            val parent = followUp?.let {
                aborts.beforeEffect(tx, current, definition(tx, current)) ?: return@retrying StepOutcome.ABORTED
            }
            val hold = parent?.authority as? ProcessAuthority.Package
                ?: lockPackage(tx, current.tenantId, current.packageId)
            if (activation.abortFor(hold.tx, current) is Decision.Marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            val change = plan.transition(hold, current)
            if (followUp != null) commands.lockInstance(hold.tx, current, followUp)
            else instances.lockUnchanged(hold.tx, current)
            if (!instances.write(change)) throw Fenced()
            val child = followUp?.let { commands.insertFollowUp(checkNotNull(parent), it) }
            if (events.isNotEmpty()) audit.append(tx, TransactionScope.Tenant(current.tenantId),
                events.map { it.withChild(child) })
            plan.outcome
        }

    private fun failurePlan(
        tx: Transaction, current: ProcessInstance, maxAttempts: Int?, countAttempt: Boolean, final: Boolean,
    ): FailurePlan {
        val attempts = current.stepAttempts - if (countAttempt) 0 else 1
        val deferrals = if (countAttempt) 0 else current.stepDeferrals + 1
        val exhausted = final || countAttempt &&
            attempts >= (maxAttempts ?: definition(tx, current).definition.maxAttempts ?: MAX_ATTEMPTS)
        if (exhausted) return FailurePlan.Exhausted
        val delay = backoff(if (countAttempt) attempts else deferrals)
        return FailurePlan.Retry(attempts, deferrals, clock.now().plus(delay))
    }

    /** Die Folge-Transaktion schreibt Audit und Ende der erschöpften Instanz. */
    private fun <T> auditedClaim(afterExhausted: (Boolean) -> T, work: () -> T): T = try {
        persistence(work)
    } catch (rejection: ClaimLoadRejected) {
        afterExhausted(recordClaimRejection(rejection))
    }

    private fun recordClaimRejection(rejection: ClaimLoadRejected): Boolean {
        val tenantId = rejection.instance.tenantId
        val scope = TransactionScope.Tenant(tenantId)
        val stand = rejection.failure.rejectedStand
        val draft = stand.loadRejection(rejection.instance, rejection.failure.code, clock.now())
        return try {
            retrying(scope) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                if (!finishExpiredLease(tx, rejection.instance)) return@retrying false
                audit.append(tx, scope, listOf(draft))
                true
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
        if (tenants.active(tx, expired.tenantId) == null) return false
        val current = instances.read(tx, expired.tenantId, expired.instanceId, LockMode.NONE)
            ?.takeIf { it.correlationId == expired.correlationId } ?: return false
        val deadline = current.leaseUntil ?: return false
        if (current.status != RUNNING || current.leaseVersion != expired.leaseVersion ||
            current.currentStep != expired.currentStep || deadline != expired.leaseUntil || clock.now() < deadline
        ) return false
        clearCommands(tx, current)
        val hold = lockPackage(tx, current.tenantId, current.packageId)
        val decision = activation.abortFor(hold.tx, current)
        if (decision is Decision.Marked) {
            audit.append(tx, tx.scope, listOf(aborts.finishAbort(AbortProcess.checked(activation, hold, current))))
            return true
        }
        instances.lockUnchanged(hold.tx, current)
        if (!instances.write(InstanceTransition.ExpiredBudget(hold, current))) {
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

    private fun definition(tx: Transaction, instance: ProcessInstance): LoadedProcessDefinition =
        definitions(tx, instance.tenantId, instance.packageId, instance.definitionVersion, instance.packageDigest)
            .firstOrNull { it.definition.id == instance.definitionId }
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
    ): List<LoadedProcessDefinition> =
        loaded["$tenantId|$packageId|$version|$digest"] ?: LoadRejections.rules {
            val content = catalog.standContent(tx, tenantId, packageId, version)
                ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, "$packageId: Stand fehlt")
            LoadedProcessDefinition.read(tenantId, RejectedStand(packageId, version, digest), content, declarations)
                .also { loaded["$tenantId|$packageId|$version|$digest"] = it }
        }

    private fun <T> retrying(
        scope: TransactionScope,
        conflicts: StepConflicts = StepConflicts(transactionAttempts),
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

    companion object {
        const val TABLE = "blf_process_instance"
        const val DUE_INDEX = "blf_process_instance_due"

        /** Eindeutiger Index über `start_key` (SPEC-454 Nr. 11). */
        const val START_INDEX = "blf_process_instance_start"
        private val DONE = ProcessAdvance(ProcessNext.DONE)
        private val LOG: System.Logger = System.getLogger(ProcessKernel::class.java.name)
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
    }
}

private fun due(now: Instant, limit: Int) = RecordQuery(
    ProcessKernel.DUE_INDEX, listOf(text(ProcessKernel.RUNNING)),
    to = Bound(RecordValue.DateTime(now), inclusive = true), limit = limit,
)

private fun <T> persistence(block: () -> T): T = try {
    block()
} catch (failure: TransactionFailed) {
    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
}

private data class Due(
    val claimed: List<ProcessInstance>, val progressed: Int, val more: Boolean,
    val deferred: List<ClaimDeferral> = emptyList(),
)

private data class AdvanceRead(
    val claimed: ProcessInstance?, val response: ProcessAdvance?, val deferred: ClaimDeferral? = null,
)

/** Fehlerbuchung nach dem gelesenen Versuch und dem noch geschuldeten Budget. */
private sealed interface FailurePlan {
    val terminal: Boolean
    val outcome: StepOutcome
    fun transition(hold: ProcessAuthority.Package, current: ProcessInstance): InstanceTransition

    data object Exhausted : FailurePlan {
        override val terminal get() = true
        override val outcome get() = StepOutcome.FAILED
        override fun transition(hold: ProcessAuthority.Package, current: ProcessInstance): InstanceTransition =
            InstanceTransition.ExpiredBudget(hold, current)
    }

    class Retry(
        private val attempts: Long, private val deferrals: Long, private val retryAt: Instant,
    ) : FailurePlan {
        override val terminal get() = false
        override val outcome get() = StepOutcome.RETRY
        override fun transition(hold: ProcessAuthority.Package, current: ProcessInstance): InstanceTransition =
            InstanceTransition.FailedAttempt(hold, current, attempts, deferrals, retryAt)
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
    private val dispatchFields: (String, Instant) -> DispatchMaintenance.Begin?,
    private val clearCommands: (Transaction, ProcessInstance) -> Unit,
    private val lockPackage: (Transaction, TenantId, String) -> ProcessAuthority.Package,
) {
    fun finishMarked(tx: Transaction, current: ProcessInstance) {
        clearCommands(tx, current)
        val hold = lockPackage(tx, current.tenantId, current.packageId)
        audit.append(hold.tx, hold.tx.scope, listOf(finishAbort(AbortProcess.checked(activation, hold, current))))
    }

    /**
     * Eine Statusänderung trägt die Entscheidung, den Adapterauftrag und ihre einmalige Audit-Aussage gemeinsam.

     * Die Befehlsschlüssel hat der Aufrufer zuvor entfernt.
     */
    fun finishAbort(decision: AbortProcess): AuditEventDraft {
        val current = decision.current
        instances.lockUnchanged(decision.tx, current)
        val now = clock.now()
        val change = InstanceTransition.AbortInstance(decision, dispatchFields(ProcessDispatch.CANCEL, now))
        if (!instances.write(change)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        return AuditEventDraft(
            tenantId = current.tenantId, auditId = UUID.randomUUID(), actor = decision.abort.actor,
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
        val holds = ordered.map { it.packageId }.distinct().sorted().associateWith { lockPackage(tx, tenantId, it) }
        val audits = ordered.map { current -> finishAbort(AbortProcess.checked(activation, holds.getValue(current.packageId), current)) }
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
    fun beforeEffect(tx: Transaction, current: ProcessInstance, loaded: LoadedProcessDefinition): ContinueProcess? {
        if (activation.abortFor(tx, current) is Decision.Marked) {
            finishMarked(tx, current)
            return null
        }
        val hold = lockPackage(tx, current.tenantId, current.packageId)
        return stepSource { ContinueProcess.checked(activation, hold, current, loaded) }
    }
}

/**
 * Anlage in der Transaktion der Ereignisquelle und Fortsetzung wartender Instanzen ([ProcessWaitingEvents]): ohne Broker
 * in der Transaktion von `EVENT_PROCESSING`, beim Brokereingang zusammen mit der Anlage.
 */
private class ProcessEvents(
    private val records: RecordStore,
    private val catalog: CatalogView,
    private val activation: ProcessActivation,
    private val instances: ProcessInstances,
    private val awaiting: ProcessAwaiting,
    private val audit: ProcessStepAudit,
    private val clock: Clock,
    claimSize: Int,
    private val definitions: (Transaction, TenantId, String, String, String) -> List<LoadedProcessDefinition>,
    definition: (Transaction, ProcessInstance) -> LoadedProcessDefinition,
    private val dispatchFields: (String, Instant) -> DispatchMaintenance.Begin?,
    clearCommands: (Transaction, ProcessInstance) -> Unit,
    finishAbort: (AbortProcess) -> AuditEventDraft,
) {
    private val waiting = ProcessWaitingEvents(
        records, activation, instances, awaiting, clock, claimSize, definition, dispatchFields, clearCommands, finishAbort,
    )

    /** Verarbeitet einen Brokereingang samt Anlage; das Audit der Abbrüche folgt als letztes (SPEC-386 Nr. 6). */
    fun accept(authority: ProcessAuthority.Event, event: EventTrigger) {
        val abortAudits = waiting.advance(authority, event) ?: return
        create(authority, event)
        append(authority, abortAudits)
    }

    /** Legt die ausgelösten Instanzen an; die Sperre der Korrelation ordnet die Anlage zur Verarbeitung. */
    fun start(authority: ProcessAuthority.Event, event: EventTrigger) {
        awaiting.lock(authority.tx, authority.tenantId, event.correlationId)
        create(authority, event)
    }

    /** Setzt die wartenden Instanzen fort und legt keine an (SPEC-440 Nr. 6 h)). */
    fun process(authority: ProcessAuthority.Event, event: EventTrigger) {
        waiting.advance(authority, event)?.let { append(authority, it) }
    }

    private fun append(authority: ProcessAuthority.Event, audits: List<AuditEventDraft>) {
        if (audits.isNotEmpty()) audit.append(authority.tx, TransactionScope.Tenant(authority.tenantId), audits)
    }

    private fun create(authority: ProcessAuthority.Event, event: EventTrigger) {
        if (!event.canStart) return
        val tx = authority.tx
        val tenantId = authority.tenantId
        for (stand in catalog.activeStands(tx, tenantId)) {
            definitions(tx, tenantId, stand.packageId, stand.version, stand.digest)
                .mapNotNull { ProcessStart.NewStart.matching(activation, authority, stand, it, event) }
                .forEach { start ->
                    if (records.get(start.tx, start.tenantId, ProcessKernel.TABLE,
                            listOf(RecordValue.Uuid(start.instanceId)), LockMode.NONE) == null) insertInstance(start)
                }
        }
    }

    fun insertInstance(start: ProcessStart) {
        val tx = start.tx
        val tenantId = start.tenantId
        val bound = start.loaded.stand
        val definition = start.loaded.definition
        val event = start.event
        val first = settleBranches(definition, definition.steps.first().stepId, emptyMap())
        val now = clock.now()
        val fields = mapOf(
            "instance_id" to RecordValue.Uuid(start.instanceId),
            "package_id" to text(bound.packageId()),
            "definition_id" to text(definition.id),
            "definition_version" to text(bound.version()),
            "package_digest" to text(bound.digest()),
            "trigger_event_id" to RecordValue.Uuid(event.eventId),
            "trigger_occurred_at" to RecordValue.DateTime(event.occurredAt),
            "subject_id" to event.subjectId?.let(RecordValue::Uuid),
            "causes" to text(CauseSetCodec.write(event.causes)),
            "trigger_object_version" to event.objectVersion?.let(TypedValue::Integer),
            "trigger_causes" to text(CauseSetCodec.write(event.causes))
                .takeIf { event.type == EventTrigger.OBJECT_CHANGED },
            "path_changes" to TypedValue.Integer(0),
            "branch_returns" to ProcessInstances.encodeBranchReturns(emptyList()),
            "original_state" to ProcessEvidenceJson.encodeOriginalState(emptyList()),
            "start_key" to text(start.startKey),
            "awaited" to AwaitedEvent.encode(awaiting.forNewInstance(tx, tenantId, event, definition.steps)),
            "wait_until" to waitingDeadline(definition, first, now),
            "status" to text(if (first == ProcessDefinition.END) ProcessKernel.COMPLETED else ProcessKernel.RUNNING),
            "correlation_id" to text(event.correlationId),
            "current_step" to text(first),
            "results" to RecordValue.Json("[]"),
            "step_attempts" to TypedValue.Integer(0),
            "step_deferrals" to TypedValue.Integer(0),
            "next_run_at" to RecordValue.DateTime(now),
            "lease_version" to TypedValue.Integer(0),
            "lease_until" to null,
        )
        val wake = if (first == ProcessDefinition.END) null else dispatchFields(ProcessDispatch.WAKE, now)
        val followUp = start.followUpOf?.let { mapOf("follow_up_of" to ProcessInstances.encodeFollowUpOf(it)) }.orEmpty()
        records.insert(tx, tenantId, ProcessKernel.TABLE, Record(fields + followUp + wake?.fields().orEmpty()))
    }
}

/** Befehle der [handlers] mit [eventTypes]; `candidate` bleibt allein mit Standwahl ([standwahl]). */
private fun declarations(
    handlers: List<ProcessCommandHandler>, eventTypes: List<EventTypeDeclaration>, standwahl: Boolean,
) = ProcessDeclarations(
    ProcessDeclarations.of(handlers).commands.map { it.copy(candidate = it.candidate && standwahl) },
    eventTypes.toList(),
)

private fun status(current: ProcessInstance, now: Instant): ProcessAdvance = when {
    current.status != ProcessKernel.RUNNING -> ProcessAdvance(ProcessNext.DONE)
    current.nextRunAt > now -> wait(Duration.between(now, current.nextRunAt))
    else -> ProcessAdvance(ProcessNext.CONTINUE)
}

/** Der Mandant, wenn er `ACTIVE` ist; sein Satz bleibt bis zum Ende der Transaktion geteilt gesperrt. */
private fun TenantRegistry.active(tx: Transaction, tenantId: TenantId): Tenant? =
    find(tx, tenantId, LockMode.SHARED)?.takeIf { it.state == TenantState.ACTIVE }

private fun wait(duration: Duration): ProcessAdvance {
    val millis = duration.toMillis()
    val rounded = if (duration > Duration.ofMillis(millis)) millis + 1 else millis
    return ProcessAdvance(ProcessNext.WAIT, Duration.ofMillis(rounded))
}

/** [results] enthält die Regelschritte des gewählten Wegs bis zum Befehl (SPEC-401 Nr. 3 a)). */
internal fun commandContext(
    continuation: ContinueProcess, results: List<ProcessInstance.StepResult>, causes: CauseSet,
    step: Step = continuation.definition.step(continuation.current.currentStep),
): ProcessCommandContext {
    val instance = continuation.current
    val definition = continuation.definition
    return ProcessCommandContext(
        tenantId = instance.tenantId,
        process = ProcessRef(instance.packageId, instance.definitionId, instance.definitionVersion),
        instanceId = instance.instanceId,
        stepId = step.stepId,
        commandId = commandId(instance, step),
        decisionId = results.lastOrNull()?.decisionId,
        causes = causes,
        correlationId = instance.correlationId,
        evaluations = results.map { result ->
            val rule = definition.step(result.stepId) as Step.EvaluateRule
            val matched = if (result.matched && result.decisionId != null) listOf(rule.ruleId) else emptyList()
            AuditEvaluation(instance.packageId, instance.definitionVersion, result.decisionId, matched)
        },
    )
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

private class Fenced : RuntimeException("Lease nicht mehr gehalten")

private class Resting : RuntimeException()
/**
 * Ports der Standwahl nach SPEC-401 Nr. 4; ohne sie wirkt ein Befehl ohne Standwahl. [objects] liest das auslösende
 * Objekt am gesperrten Stand (`EXCLUSIVE`). [pseudonyms] vergleicht geschützte Positionen beim Aufbau der
 * Ereignisgrundlage.
 */
class StandwahlPorts @JvmOverloads constructor(
    val objects: LockedObjects,
    val versions: ObjectVersionProvenanceStore,
    val evaluation: ProcessCandidateEvaluation,
    val pseudonyms: ProcessPseudonymComparison? = null,
)

private fun StandwahlPorts.bind(
    ledger: CommandLedger, instances: ProcessInstances, definition: (Transaction, ProcessInstance) -> ProcessDefinition,
) = ProcessStandwahl(
    objects, versions,
    evaluation as? ProcessCandidateCauseEvaluation ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED), ledger,
    pseudonyms,
) { tx, tenant, id ->
    instances.read(tx, tenant, id, LockMode.NONE)?.let { writer -> definition(tx, writer) }
}

/** Liest ein Objekt mit Zeilensperre `EXCLUSIVE` (SPEC-386 Nr. 6); `null`, wenn es nicht besteht. */
fun interface LockedObjects {
    fun lock(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): ObjectInstance?
}

/** Die Kennung entsteht allein in der Transaktion, die den Fehler abschließt und das Kind neu anlegt. */
private fun AuditEventDraft.withChild(child: UUID?) =
    if (child == null || processSelection == null) this
    else copy(processSelection = checkNotNull(processSelection).copy(followUpInstanceId = child))
