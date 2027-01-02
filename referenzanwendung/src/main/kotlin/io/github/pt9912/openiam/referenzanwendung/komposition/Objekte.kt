package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModelSource
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.engine.QueryForms
import io.github.pt9912.openiam.blf.engine.RecalculationCatchup
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.RuleRuntime
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.referenzanwendung.modelAndTargetRecalculationRights
import java.time.Duration

/**
 * Angaben der Installation an [Objekte]. Der Bau weist eine unzulässige Aufbewahrung der Befehle ab; die Komposition legt
 * die Angaben deshalb vor der Datenhaltung an.
 */
internal class Objekteinstellungen(
    clock: Clock,
    val declarations: ProcessDeclarations = ProcessDeclarations(emptyList()),
    val limits: EngineLimits = EngineLimits(),
    val observability: ObservabilityPort? = null,
    val correlationIds: CorrelationIdForm = CorrelationIdForm(),
    commandRetentionDays: Int = DefaultCommandLedger.DEFAULT_RETENTION_DAYS,
    val claimSize: Int = RecalculationRunner.RECALCULATION_CLAIM_SIZE,
    val leaseDuration: Duration = RecalculationRunner.ORDER_LEASE_DURATION,
    val groupSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
    val cleanupInterval: Duration = RecalculationWorker.EVENT_CAUSES_CLEANUP_INTERVAL,
    val eventRetention: Duration = Duration.ofDays(BrokerIntakeBinding.DEFAULT_RETENTION_DAYS.toLong()),
    val workerCatalog: (CatalogView) -> CatalogView = { it },
    val pseudonymKeys: PseudonymKeyProvider? = null,
) {
    /** Befehlsbuch der Objekt-, Prozess- und Pseudonymbefehle. */
    val ledger: CommandLedger = DefaultCommandLedger(PostgresCommandStore(), clock, commandRetentionDays)
}

/** Was vor der Objektkomponente steht und Beiträge verwenden: Regelstände der Worker und Ereignisschreiber. */
internal class Regelstufe(val stands: RuleStands, val events: EventWriter)

/** Beiträge, die [Regelstufe] brauchen. [rightsGuard] vergleicht die Rechte vor und nach einer Änderung. */
internal class Mutationsbeitraege(
    val participants: List<MutationParticipant> = emptyList(), val rightsGuard: RightsChangeGuard? = null,
)

/** Formen pseudonymisierter Werte für Regeln, Abfragen, Vergleich und Schreiben. */
internal class Pseudonymformen(
    val rules: QueryForms, val queries: QueryForms, val equality: PseudonymValueEquality,
    val writes: PseudonymVersionForms,
)

/**
 * Beiträge anderer Teile an [Objekte]; jeder darf fehlen. [mutation] läuft genau einmal, nach Regelständen und
 * Ereignisschreiber und vor dem Bau der Objektkomponente. [processes] legt Instanzen im Commit der Änderung an, [waiting]
 * setzt wartende fort. Mit [brokerScheduling] plant der Broker die Folgeaufträge.
 */
internal class Objektbeitraege(
    val guards: List<MutationGuard> = emptyList(),
    val moduleCreations: List<ModuleObjectCreation> = emptyList(),
    val forms: Pseudonymformen? = null,
    val restricted: RestrictedRelationSource? = null,
    val processes: ProcessStarter? = null,
    val waiting: BackgroundWorkPort? = null,
    val brokerScheduling: Boolean = false,
    val targetRights: RecalculationRightsSource = RecalculationRightsSource { _, _ ->
        RecalculationRights(model = null, targets = emptyMap())
    },
    val mutation: (Regelstufe) -> Mutationsbeitraege = { Mutationsbeitraege() },
)

/**
 * Objektkomponente, Regelstände, Neuberechnung, Nachholen, Abhängigkeiten, Auswahl und Laufzeit über der Datenhaltung
 * [data], dem [store] und dem Regelkatalog. [jobs] ist der Auftragsspeicher des Regelkatalogs. [policyData] liest die
 * Auswertung, [model] ist die Modellquelle der Installation mit Mandantenmodell. Kein Start, kein Ende: Beides führt die
 * Datenhaltung.
 */
internal class Objekte(
    data: Datenhaltung,
    private val store: Objektspeicher,
    jobs: PostgresRecalculationStore,
    rules: Regelkatalog,
    authorization: AuthorizationStep,
    registry: TypeRegistry,
    private val settings: Objekteinstellungen,
    private val workerBinding: WorkerBinding,
    policyData: PolicyDataSource? = null,
    model: ObjectMutationModelSource? = null,
    private val contributions: Objektbeitraege = Objektbeitraege(),
) {
    private val clock = data.clock
    private val initialized = data.initialized
    private val catalog = rules.catalog

    /** Regelstände der Worker, der Auswertung und der Planung; die Laufzeit führt [runtimeStands]. */
    private val stands = stands(settings.workerCatalog(catalog))

    /**
     * Hängt für alle Module an die Outbox an. Mit [Objektbeitraege.processes] entstehen die ausgelösten Instanzen im
     * selben Commit.
     */
    val events: EventWriter = OutboxEventWriter(store.outbox, contributions.processes)
    private val mutation = contributions.mutation(Regelstufe(stands, events))

    /** Auswertung der Regeln für Objektport und Prozessschritt. */
    val evaluation = ProcessStepEvaluation(
        stands, store.objects, store.relations, store.standCauses, policyData,
        clearForms = contributions.forms?.rules,
        restricted = contributions.restricted,
    )
    val ruleActivation = RuleActivationWork(
        data.writes, data.tenants, jobs, store.objects, catalog::activationStand, clock, data.counters, initialized,
        data.audit, groupSize = settings.groupSize, observability = settings.observability,
    )
    private val modelRights =
        modelAndTargetRecalculationRights(model ?: ObjectMutationModelSource { _, _ -> null }, contributions.targetRights)

    /** Planung der Neuberechnung; die Brokerrolle plant über dieselbe. */
    val scheduler = RecalculationScheduler(
        stands, jobs, clock, trackOpenInputs = true, relations = store.relations,
        brokerScheduling = contributions.brokerScheduling, commandRights = modelRights.takeIf { model != null },
    )

    /** Fälliges Nachholen offener Eingaben über dieselbe Planung wie beim Broker. */
    val catchup: BackgroundWorkPort = RecalculationCatchup(
        data.writes, data.tenants, data.counters, jobs, store.outbox, store.objects, scheduler, clock, initialized,
        settings.eventRetention, settings.groupSize, observability = settings.observability, objectType = store::typeOf,
    )
    private val mutationRights = mutation.rightsGuard?.let { guard ->
        ObjectMutationRights(stands, checkNotNull(model), contributions.targetRights, guard, contributions.restricted)
    }
    val component = ObjectComponent(
        unitOfWork = data.writes,
        objects = store.objects,
        events = events,
        authorization = authorization,
        audit = data.audit,
        catalog = catalog,
        participants = mutation.participants,
        guards = contributions.guards,
        clock = clock,
        recalculation = scheduler,
        ledger = settings.ledger,
        counters = data.counters,
        isManagedType = registry.markings::isManaged,
        relations = store.relations,
        relationAccess = registry.markings::portAccess,
        initialized = initialized,
        deletionVault = store.vault,
        pseudonymKeys = settings.pseudonymKeys,
        pseudonymEquality = contributions.forms?.equality,
        pseudonymForms = contributions.forms?.writes,
        correlationIds = settings.correlationIds,
        versionProvenance = store.versionProvenance,
        standCauses = store.standCauses,
        moduleCreations = contributions.moduleCreations,
        readUnitOfWork = data.rightsReads,
        rightsMutation = mutationRights,
        tenants = data.tenants,
        validations = evaluation.validations(),
    )
    val commands: ObjectCommandPort = object : ObjectCommandPort by component {}
    val queries: ObjectQueryPort = object : ObjectQueryPort by component {}
    private val runtimeStands = stands(catalog)

    /** Liest die Regelabhängigkeiten im Mandanten des Aufrufs (SPEC-456 Nr. 7). */
    val dependencies = DependencyAnalysis(
        data.writes, authorization, runtimeStands, data.audit, data.counters, clock, initialized, data.rightsReads,
        settings.correlationIds,
    )

    /** Wertauswahl mit derselben Rechte- und Katalogsicht wie die Objektabfrage. */
    val selection = AttributeSelection(
        data.writes, store.objects, catalog, authorization, data.audit, data.counters, clock, initialized,
        data.rightsReads, settings.correlationIds, contributions.forms?.queries,
    )
    val runtime: BusinessLogicRuntime = RuleRuntime(
        data.writes, catalog, runtimeStands, store.objects, store.relations, authorization, data.audit, data.counters,
        clock, initialized, dependencies, selection, data.rightsReads, settings.correlationIds,
        contributions.restricted, policyData, contributions.forms?.rules,
    )

    /** Umsetzung von `BackgroundWorkPort` für die Neuberechnung; [RecalculationRunner.claim] und `process` einzeln. */
    val recalculation = RecalculationRunner(
        data.writes, data.tenants, jobs, store.objects, stands, component, clock, data.counters, modelRights,
        settings.claimSize, settings.leaseDuration, relations = store.relations,
        guard = mutationRights?.guardForRecalculation, evaluation = policyData, observability = settings.observability,
    )

    private fun stands(view: CatalogView) =
        RuleStands(view, settings.declarations, settings.limits, settings.observability, clock)

    /** Worker der Neuberechnung mit Aktivierung, Nachholen und [Objektbeitraege.waiting]; gestartet wird er vom Aufrufer. */
    fun worker(
        threads: Int = RecalculationWorker.RECALCULATION_WORKER_THREADS,
        idleWait: Duration = RecalculationWorker.RECALCULATION_IDLE_WAIT,
    ): RecalculationWorker = RecalculationWorker(
        recalculation.admittedWhen(initialized), threads, idleWait, ruleActivation, catchup, settings.cleanupInterval,
        contributions.waiting,
    ).also { workerBinding.bind(it.errors) }
}
