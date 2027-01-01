package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.CandidateStepInputsWithCauses
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.StepInputsWithCauses
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.random.Random

/**
 * Prozesskern über den Doubles des Testkits: Satzspeicher mit den Tabellen der Schemaressource von `blf-process`,
 * Mandanten, Zähler und Befehlsablage aus [SatzWelt]. Lokal sind Katalog, Schrittauswertung, Ports der Standwahl,
 * aufgezeichnetes Audit und der Handler `ASSIGN_ROLE`, Ports ohne Vertragsfälle. Die Uhr steht auf [START] plus
 * [offset]. [handlers] stehen neben `ASSIGN_ROLE`; das Feld ihres Schritts nennt [commandFields] je `stepId`, sein Wert
 * ist das auslösende Objekt. [literalFields] stellt stattdessen die Felder von `ASSIGN_ROLE` als Literale.
 * Ereignisse des Kerns der Typen [eventTypes] schreibt `OutboxEventWriter` nach [outbox]; er
 * startet Prozesse in derselben Transaktion. [objects] ist die Objektlesung dafür.
 */
internal class ProcessWorld(
    private val handlers: List<ProcessCandidateCommandHandler> = emptyList(),
    private val commandFields: Map<String, String> = emptyMap(),
    private val eventTypes: List<EventTypeDeclaration> = emptyList(),
    private val literalFields: Map<String, UUID> = emptyMap(),
) {
    val satz = SatzWelt()
    var offset: Duration = Duration.ZERO

    /** Läuft vor jeder Uhrzeit; der Kern liest sie auch zwischen Wirkung und Schreiben des Schrittausgangs. */
    var beforeTime: () -> Unit = {}
    val clock = Clock {
        beforeTime()
        START.plus(offset)
    }
    private val commands = MemoryCommandStore(null)
    private val packages = mutableMapOf<TenantId, RuleStandContent>()
    private val history = mutableMapOf<TenantId, MutableMap<Pair<String, String>, RuleStandContent>>()

    /** Mandant und Kennung jedes Befehls `ASSIGN_ROLE`, den ein Schritt ausführt. */
    val assigned = mutableListOf<Pair<TenantId, UUID>>()
    private val assign = object : ProcessCandidateCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = literalFields.keys.ifEmpty { setOf("identityId") }.map {
            FieldDeclaration(it, AttributeType.UUID, required = true)
        }

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>):
            CommandResult {
            assigned += context.tenantId to UUID.fromString((fields.getValue("identityId") as TypedValue.Text).value)
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand = Prepared(context.tenantId, fields)

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            val ready = prepared as Prepared
            assigned += ready.tenantId to
                UUID.fromString((ready.fields.getValue("identityId") as TypedValue.Text).value)
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }

    private class Prepared(val tenantId: TenantId, val fields: Map<String, ObjectValue>) : PreparedProcessCommand {
        override val outcome = CommandResult.Outcome.APPLIED
    }
    private val declarations = ProcessDeclarations.of(listOf(assign) + handlers).copy(eventTypes = eventTypes)
    val outbox = MemoryOutboxStore(satz.database)
    val objects = MemoryObjectStore(null)

    /** Die Testfälle beobachten getrennt die Verfügbarkeit des Inhalts und der Aktivierungsmetadaten. */
    val unavailableSequences = mutableSetOf<String>()
    val unavailableContent = mutableSetOf<String>()

    /** Versionen, deren Stand der Katalog nicht kennt. */
    val missingStands = mutableSetOf<String>()
    val contentReads = mutableListOf<String>()

    private val catalog = object : CatalogView {

        override fun snapshot(typeId: String) = null

        override fun relation(relationTypeId: String) =
            RegisteredRelation("identity", RelationDefinition(relationTypeId, "identity", 0, null))

        override fun activeStands(tx: Transaction, tenantId: TenantId) = listOfNotNull(packages[tenantId]?.stand)

        override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? {
            contentReads += version
            if (version in missingStands) return null
            return history[tenantId]?.get(packageId to version)?.let { bound ->
                if (version in unavailableContent) bound.copy(canonical = "{}") else bound
            }
        }

        override fun activatedSequence(
            tx: Transaction, tenantId: TenantId, packageId: String, version: String, digest: String,
        ): Long? = history[tenantId]?.get(packageId to version)?.stand
            ?.takeIf { version !in unavailableSequences && it.digest == digest }?.sequence

    }

    /** Ist es wahr, scheitert jede Auswertung eines Schritts mit [IllegalStateException]. */
    var evaluationFails = false

    /** Läuft vor jeder Auswertung eines Schritts mit dem auslösenden Objekt; der Kern hält dabei seine Transaktion. */
    @Volatile
    var beforeEvaluation: (UUID?) -> Unit = {}

    /** Schritte, für die der Kern eine Auswertung verlangte, und das Ergebnis jeder Regel. */
    val evaluated = mutableListOf<String>()
    var ruleMatches = true

    /** Urheber des Stands, den die Regel außer dem auslösenden Objekt liest. */
    var ruleReads: CauseSet? = null

    /** Je weiterem `EVALUATE_RULE` neben `check` die Urheber des Stands, den seine Regel liest. */
    val furtherRules = mutableMapOf<String, CauseSet>()
    var evaluationRejection: RejectedStand? = null

    /** Damit scheitert jede Auswertung eines Schritts, solange es gesetzt ist. */
    var evaluationFailure: RuntimeException? = null

    /**
     * `EVALUATE_RULE` trifft zu. `APPLY_COMMAND` erhält das Literal oder das auslösende Objekt. Mit [evaluationFails]
     * scheitert die Auswertung.
     */
    private val evaluation = object : StepCauseEvaluation {
        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subjectId: UUID?, results: Map<String, Boolean>,
            correlationId: String,
        ) = inputs(step.stepId, subjectId)

        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subjectId: UUID?, results: Map<String, Boolean>,
            correlationId: String,
        ) = StepInputsWithCauses(inputs(step.stepId, subjectId), subjectReads(step.stepId))
    }

    private val candidates = object : ProcessCandidateCauseEvaluation {
        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ) = CandidateStepInputs(inputs(step.stepId, subject.instance.id))

        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ) = CandidateStepInputsWithCauses(
            CandidateStepInputs(inputs(step.stepId, subject.instance.id)), null, subjectReads(step.stepId),
        )

        override fun evaluateRecorded(
            tx: Transaction, tenantId: TenantId, step: StepRef, field: String, inputs: RecordedFieldInputs,
        ): ObjectValue = throw UnsupportedOperationException()

        override fun calculationInputs(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>,
        ): Set<String> = attributeIds
    }

    /** Die Urheber von `$id` des auslösenden Objekts sind [CAUSES]; die Ausdrücke lesen keinen weiteren Stand. */
    private fun subjectReads(stepId: String): StepReadCauses {
        val none = ExpressionReadCauses(StandReadContribution.KnownEmpty)
        val subject = StandReadContribution.Causes(CAUSES)
        val rule = (furtherRules[stepId] ?: ruleReads)
            ?.let { ExpressionReadCauses(StandReadContribution.Causes(it)) } ?: none
        return if (stepId == "check" || stepId in furtherRules) StepReadCauses(subject, rule) else StepReadCauses(
            subject, fields = literalFields.keys.ifEmpty { setOf(commandField(stepId)) }.associateWith { none },
        )
    }

    private fun commandField(stepId: String) = commandFields[stepId] ?: "identityId"

    private fun inputs(stepId: String, subjectId: UUID?): StepInputs {
        evaluated += stepId
        beforeEvaluation(subjectId)
        check(!evaluationFails) { "eingespielter Auswertungsfehler" }
        evaluationFailure?.let { throw it }
        evaluationRejection?.let { stand ->
            LoadRejections.rules { throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) }
        }

        return when (stepId) {
            "check", in furtherRules -> StepInputs(ruleMatches, UUID(0, 1), emptyMap())
            else -> StepInputs(null, null, literalFields.ifEmpty { mapOf(commandField(stepId) to checkNotNull(subjectId)) }
                .mapValues { TypedValue.Text(it.value.toString()) })
        }
    }

    /**
     * Ports der Standwahl über ein unverändertes auslösendes Objekt: Die gesperrte Version ist die Ereignisversion 1
     * mit Herkunft, beide Kandidaten werten wie die Schrittauswertung aus und ergeben denselben Weg.
     */
    private val standwahl = StandwahlPorts(
        { _, tenantId, typeId, objectId -> ObjectInstance(tenantId, objectId, typeId, "1", 1, emptyMap()) },
        object : ObjectVersionProvenanceStore {
            override fun read(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long,
                throughVersion: Long,
            ) = (fromVersion..throughVersion).map { version ->
                ObjectVersionWithProvenance(
                    ObjectInstance(tenantId, objectId, typeId, "1", version, emptyMap()), ObjectVersionProvenance(CAUSES),
                )
            }

            override fun record(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
                provenance: ObjectVersionProvenance,
            ) = error("nicht erwartet")
        },
        candidates,
    )
    /** Jedes Auditereignis, das der Kern in einer Transaktion übergibt, auch einer später zurückgerollten. */
    val audited = mutableListOf<AuditEventDraft>()

    /** Die Transaktion zu jedem Eintrag in [audited], in derselben Folge. */
    val auditTransactions = mutableListOf<Transaction>()

    /** Damit scheitert jedes Audit, solange es gesetzt ist. */
    var auditFailure: RuntimeException? = null
    val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            auditFailure?.let { throw it }
            audited += events
            repeat(events.size) { auditTransactions += tx }
        }
    }

    fun kernel(
        unitOfWork: UnitOfWork = satz.unit,
        records: RecordStore = satz.records,
        execution: ProcessExecution? = null,
        claimSize: Int = ProcessKernel.EVENT_CAUSES_CLEANUP_BATCH_SIZE,
        ledger: CommandLedger = commandLedger(),
        counters: CounterStore = satz.counters,
        random: Random = Random.Default,
        transactionAttempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
        observability: ObservabilityPort? = null,
        eventTypes: List<EventTypeDeclaration> = this.eventTypes,
        eventWriter: EventWriter? = eventWriter(),
        objects: ObjectStoreReads? = this.objects,
        state: () -> LifecycleState = { LifecycleState.READY },
    ) = ProcessKernel(
        unitOfWork, satz.tenants, records, catalog, evaluation, listOf(assign) + handlers, ProcessStepAudit(audit),
        clock, claimSize = claimSize, random = random, transactionAttempts = transactionAttempts, ledger = ledger,
        counters = counters, execution = execution, standwahl = standwahl, observability = observability,
        eventTypes = eventTypes, eventWriter = eventWriter, objects = objects,
        state = state,
    ).also { starter = it }

    /** Der zuletzt gebaute Kern; ihn ruft [eventWriter] in der Transaktion des Schreibers. */
    private var starter: ProcessKernel? = null

    fun eventWriter(): EventWriter =
        OutboxEventWriter(outbox) { tx, tenantId, entry -> checkNotNull(starter).start(tx, tenantId, entry) }

    /** Die Zeilen der Outbox des Mandanten. */
    fun outboxRows(tenant: TenantId): List<OutboxEntry> =
        satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> outbox.unsent(tx, tenant, null, 1000) }

    fun commandLedger(): CommandLedger = DefaultCommandLedger(commands, clock, 30)

    /** Ein aktiver Mandant mit dem Paket [packageFile] als aktivem Stand. */
    fun tenant(name: String, packageFile: String): TenantId {
        val tenant = TenantId(name)
        satz.tenant(tenant)
        activate(tenant, packageFile, Actor("test", "aktivierung"), Instant.EPOCH)
        return tenant
    }

    /** Gültiger aktiver Stand im Fixture-Katalog und reguläre Übergabe an den tatsächlichen Teilnehmer. */
    fun activate(tenant: TenantId, packageFile: String, actor: Actor, at: Instant = clock.now()) {
        val read = RulePackageReader.read(packageFile.toByteArray(), declarations)
        val sequence = (packages[tenant]?.stand?.sequence ?: 0) + 1
        val stand = RuleStand(read.content.packageId, read.content.version, read.digest, sequence)
        val content = RuleStandContent(stand, read.canonical)
        satz.peer.execute(TransactionScope.Tenant(tenant)) { tx ->
            val causes = CauseSet.of(setOf(CauseOrigin.ACTIVATION), setOf(ActorRecord(actor.issuer, actor.principalId)))
            val participant = kernel()
            val hold = PackageLockAuthority.exclusive(satz.counters, tx, tenant, stand.packageId)
            val publication = RegularPublication.checked(
                hold, content, at, actor, causes, emptyList(), PublicationParticipation.read(participant),
            )
            participant.activated(publication)

        }
        history.getOrPut(tenant) { mutableMapOf() }[stand.packageId to stand.version] = content
        packages[tenant] = content
    }

    /** Startet die Instanzen, die ein Ereignis `ObjectChanged.v2` mit [change] an [subject] auslöst. */
    fun start(
        kernel: ProcessKernel, tenant: TenantId, subject: UUID, correlation: String, change: String,
        occurredAt: Instant = clock.now(),
    ) =
        satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, event(subject, correlation, change, occurredAt))
        }

    /** Setzt in eigener Transaktion die Instanzen fort, die auf [entry] warten. */
    fun process(kernel: ProcessKernel, tenant: TenantId, entry: OutboxEntry) =
        satz.unit.execute(TransactionScope.Tenant(tenant)) { tx -> kernel.process(tx, tenant, entry) }

    /** Startet eine wartende Instanz und nennt ihre Ausführung. */
    fun startWaiting(kernel: ProcessKernel, tenant: TenantId): ProcessExecutionRef {
        val correlation = UUID.randomUUID().toString()
        start(kernel, tenant, UUID.randomUUID(), correlation, "CREATED")
        val instance = instances(tenant).single { field(it, "correlation_id") == correlation }
        return ProcessExecutionRef(tenant, (instance.fields.getValue("instance_id") as RecordValue.Uuid).value,
            correlation)
    }

    /** Die Instanzen des Mandanten. */
    fun instances(tenant: TenantId) = table(tenant, ProcessKernel.TABLE)

    /**
     * [before] nach einer Wiederholung ohne Versuch (SPEC-124): Allein `step_deferrals` und `next_run_at` weichen ab. Die
     * Fälligkeit stammt aus der gespeicherten Zeile und liegt nach der Uhrzeit.
     */
    fun deferred(tenant: TenantId, before: Record): Record {
        val stored = instances(tenant).single { it.fields["instance_id"] == before.fields["instance_id"] }
        val due = stored.fields.getValue("next_run_at") as RecordValue.DateTime
        check(due.value > clock.now()) { "keine Wartezeit" }
        val count = (before.fields.getValue("step_deferrals") as TypedValue.Integer).value
        return Record(before.fields + mapOf("step_deferrals" to TypedValue.Integer(count + 1), "next_run_at" to due))
    }

    /** Die vorgemerkten Ereignisse des Mandanten. */
    fun expected(tenant: TenantId) = table(tenant, "blf_expected_event")

    fun field(record: Record, name: String) =
        (record.fields.getValue(name) as TypedValue.Text).value

    private fun table(tenant: TenantId, name: String) = satz.peer.execute(TransactionScope.Tenant(tenant)) { tx ->
        satz.records.find(tx, tenant, name, RecordQuery(limit = 1000)).records
    }

    fun event(subject: UUID, correlation: String, change: String, occurredAt: Instant = clock.now()): OutboxEntry {
        val body = CanonicalJson.bytes(mapOf(
            "aggregateVersion" to 1L,
            "correlationId" to correlation,
            "payload" to mapOf("typeId" to "identity", "change" to change),
        ))
        return OutboxEntry(UUID.randomUUID(), subject, occurredAt, "ObjectChanged.v2", subject.toString(), emptyMap(),
            null, body, Sha256.hex(body), CAUSES)
    }

    companion object {
        val START: Instant = Instant.parse("2026-03-01T08:00:00Z")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "zustellung")))

        /** Wartet nach der Anlage einer Identität höchstens 60 Sekunden auf ihre Änderung. */
        val WAITING = """
            {"formatVersion":"1","packageId":"frist","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"frist",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
              "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                        "change":"UPDATED","timeoutSeconds":"60"}]}]}
        """.trimIndent()

        /** Prüft die angelegte Identität und weist ihr bei Treffer die Rolle zu. */
        val ASSIGNING = """
            {"formatVersion":"1","packageId":"anzeigename","version":"1.1.0","schemaRefs":["identity"],
             "rules":[{"ruleId":"in_berichte","typeId":"identity",
               "when":{"op":"eq","args":[{"op":"attr","source":"resource","name":"x_department"},
                 {"op":"literal","type":"TEXT","value":"berichte"}]},
               "effect":{"kind":"DECIDE","decision":"BERICHTE","explanation":"Abteilung ist berichte"}}],
             "processes":[{"id":"rolle_bei_anlage",
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"CREATED"},
               "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"in_berichte"},
                 {"stepId":"route","type":"BRANCH","on":"check","then":"assign","otherwise":"END"},
                 {"stepId":"assign","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                   "identityId":{"op":"attr","source":"resource","name":"${'$'}id"}}}]}]}
        """.trimIndent()
    }
}
