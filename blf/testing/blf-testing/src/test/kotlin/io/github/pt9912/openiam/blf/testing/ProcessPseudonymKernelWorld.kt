package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.QueryForms
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymEqualityForms
import io.github.pt9912.openiam.blf.security.pseudonym.ReadableEqualityForms
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.process.ProcessCommandModes
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.ACCOUNT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.texts
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import java.time.Duration
import io.github.pt9912.openiam.blf.testing.memory.inPeer
import java.time.Instant
import java.util.Base64
import java.util.UUID

/**
 * Prozesskern mit den Objektbefehlen aus [ProcessPseudonymWorld], über derselben Datenbank. Ein Auftrag nennt Ziel und
 * Wert; seine Anlage löst einen Prozess aus, der den Wert in [attribute] des Ziels schreibt und danach eine Rolle
 * beendet. [foreign] ändert den Wert nach dem Auslöser, sodass die Standwahl diesen Stand nimmt. [script] nennt je
 * Vorbereitung, was ihrem Durchlauf widerfährt. [original] setzt das geschützte Feld am Auftrag selbst und vergleicht
 * es auf der Ereignisgrundlage.
 */
internal class ProcessPseudonymKernelWorld(
    private val attribute: String,
    maxAttempts: Int = 8,
    transactionAttempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
    checking: Boolean = true,
    private val compare: PolicyDataSource? = null,
    private val original: OriginalPseudonymProcess? = null,
    private val ending: Boolean = true,
) {
    /** Konflikt an der Siegelzeile, am Suchschlüssel, am vorgesehenen Token, gewöhnlicher Konflikt, nichts. */
    enum class Event { SEAL, LOOKUP, TOKEN, PLAIN, NONE }

    val steps = ProcessPseudonymWorld()
    val world = steps.world
    private val fixture = world.fixture
    val script = ArrayDeque<Event>()
    private val observer = MemoryObservability(null)
    private val observations = mutableListOf<String>()
    private var partner: UUID? = null
    var beforeProtection = false
    val calculatedForms = mutableSetOf<String>()

    /** Läuft vor Rückgabe der Schlüsselliste für den Vergleich eines ausgerechneten Werts. */
    var beforeRuleKeys: () -> Unit = {}

    private fun ruleKeys(delegate: PseudonymKeyProvider) = object : PseudonymKeyProvider by delegate {
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> =
            delegate.keys(tenantId).also { beforeRuleKeys() }
    }

    /** Der Wert jeder Vorbereitung des Objektbefehls, in ihrer Reihenfolge. */
    val prepared = mutableListOf<String>()

    /** Läuft als gleichzeitiger Aufrufer zwischen Vorbereitung und Anwenden des Objektbefehls. */
    var beforeApply: () -> Unit = {}

    /** Läuft einmal nach der nächsten zurückgerollten Transaktion des Kerns. */
    var afterRollback: (() -> Unit)? = null

    /** Die Urheber am Kontext jedes vorbereiteten `END_ASSIGNMENT`. */
    val endedBy = mutableListOf<CauseSet>()

    /** Läuft vor jeder Auswertung eines Kandidaten mit Schritt und Objektversion. */
    var beforeCandidate: (String, Long) -> Unit = { _, _ -> }

    /** Zahl der angewandten `END_ASSIGNMENT`. */
    var ended = 0
        private set
    private var now: Instant = Instant.EPOCH
    private var tokens = 0
    private var commands = 0
    private val counters = MemoryCounterStore(null)
    private val records = MemoryRecordStore(null, SatzWelt.deklarationen)
    private val objects = steps.bind(checking).processCommands.objects
    private val acting = person("ausloesend")
    private val other = person("fremd")
    val target: UUID

    private val updating = objects.handlers(null).single { it.commandType == "UPDATE_OBJECT" }
        as ProcessCandidateCommandHandler
    private val update = object : ProcessCandidateCommandHandler by updating {
        private var event = Event.NONE

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            if ("properties.$attribute" in fields) {
                prepared += (fields.getValue("properties.$attribute") as TypedValue.Text).value
            }
            event = script.removeFirstOrNull() ?: Event.NONE
            when (event) {
                Event.SEAL -> world.pseudonyms.rows.hiddenSealReads = 1
                Event.LOOKUP -> world.pseudonyms.vault.conflict(TENANT, 1, winner = false)
                Event.TOKEN -> world.pseudonyms.keys.random += token(++tokens)
                Event.PLAIN, Event.NONE -> Unit
            }
            return updating.prepare(tx, context, fields, fieldProvenance)
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            inPeer(beforeApply)
            if (event == Event.TOKEN) {
                world.pseudonyms.keys.random += token(tokens)
                inPeer { world.create("pin" to "vergibt-$tokens") }
            }
            return updating.apply(tx, prepared).also {
                if (event == Event.PLAIN) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
        }
    }
    private val end = object : ProcessCandidateCommandHandler {
        override val commandType = "END_ASSIGNMENT"
        override val fields = if (original == null) listOf(FieldDeclaration("assignmentId", AttributeType.UUID, required = true))
            else listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true),
                FieldDeclaration("roleId", AttributeType.UUID, required = true))

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand {
            endedBy += context.causes
            return object : PreparedProcessCommand {
                override val outcome = CommandResult.Outcome.APPLIED
            }
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            ended++
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>) =
            error("END_ASSIGNMENT folgt der Standwahl")
    }
    private val work = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = try {
            fixture.unitOfWork.execute(scope, work)
        } catch (failed: TransactionFailed) {
            afterRollback.also { afterRollback = null }?.invoke()
            throw failed
        }
    }
    private val kernel: ProcessKernel
    private val instance: ProcessExecutionRef by lazy { started() }
    private val order: UUID by lazy {
        world.component.create(acting, ObjectCreation("auftrag", ORDER, texts(
            "target" to target.toString(), "wert" to first, "note" to "", *comparisonFields(),
        ))).objectId
    }
    private var first = "erster"

    private fun comparisonFields() = when {
        compare != null -> arrayOf("secret" to "gleich")
        original?.initial != null -> arrayOf("secret" to original.initial)
        else -> emptyArray()
    }

    fun note() = fixture.state.objects.getValue(Triple(TENANT, ORDER, order)).properties.getValue("note")
    fun noteVersion() = fixture.state.objects.getValue(Triple(TENANT, ORDER, order)).version

    init {
        fixture.declareProperties(ORDER, listOf(
            PropertyDefinition("target", DataType.UUID), PropertyDefinition("wert", DataType.TEXT),
            PropertyDefinition("note", DataType.TEXT),
            PropertyDefinition("secret", DataType.TEXT, pseudonymization = original?.mode ?: Pseudonymization.DETERMINISTIC),
        ))
        if (compare != null || original != null) fixture.declareRelation(RelationDeclaration("partner", ORDER, ORDER, max = 1))
        if (original != null) {
            val fields = checkNotNull(fixture.snapshot(ACCOUNT)).propertyDefinitions
            fixture.declareProperties(ACCOUNT, fields + PropertyDefinition("secret", DataType.TEXT))
        }
        target = world.create("title" to "ziel", "pin" to "vorher")
        val handlers = listOf(update, end) + objects.handlers(null).single { it.commandType == "CREATE_OBJECT" }
        val declarations = ProcessDeclarations.of(handlers)
        val catalog = PackageCatalog(listOf(ORDER, ACCOUNT).map { checkNotNull(fixture.snapshot(it)) }, declarations)
        val forms = with(world.pseudonyms) { PseudonymEqualityForms(ruleKeys(keys), vault, recorded) }
        val evaluation = ProcessStepEvaluation(
            RuleStands(catalog, declarations, original?.limits ?: EngineLimits(), observer = observer), fixture.storage, MemoryRelationStore(null),
            MemoryStandCauseStore(), compare ?: ReadableEqualityForms(
                MemoryPolicyData(null, MemoryDeterminations()), world.pseudonyms.keys,
            ), QueryForms { tx, attribute, mode, text ->
                forms.ruleForms(tx, attribute, mode, text).also { values ->
                    calculatedForms += values.map { it.form }
                }
            },
            restricted = RestrictedRelationSource { _, _, links -> links.map { original?.dormant == true } },
        )
        kernel = ProcessKernel(
            evaluation.withViews(work), MemoryTenantRegistry(null), records, catalog, evaluation, handlers,
            ProcessStepAudit(fixture.audit), { now }, transactionAttempts = transactionAttempts,
            ledger = DefaultCommandLedger(fixture.commands, { now }), counters = counters,
            commandModes = ProcessCommandModes { tx, tenantId, type, fields ->
                objects.mode(tx, tenantId, type, fields)
            },
            standwahl = StandwahlPorts(
                { tx, tenantId, typeId, id -> fixture.storage.find(tx, tenantId, typeId, id, forUpdate = true) },
                history(), observed(evaluation), evaluation::samePseudonym,
            ),
            observability = observer, state = { LifecycleState.READY },
        )
        catalog.activate(TENANT, original?.content ?: paket(attribute, maxAttempts, compare != null, ending))
        val content = catalog.active.getValue(TENANT).single()
        fixture.inTenant(TENANT) { tx ->
            val tenant = MemoryTenantRegistry(null).find(tx, TENANT, LockMode.NONE)
            check(tenant == Tenant(TENANT, TenantState.ACTIVE, 1, Instant.EPOCH))
            kernel.activated(RegularPublication.checked(
                PackageLockAuthority.exclusive(counters, tx, TENANT, PACKAGE), content, now,
                Actor("iss", "aktivierung"),
                CauseSet.of(setOf(CauseOrigin.ACTIVATION), setOf(ActorRecord("iss", "aktivierung"))), emptyList(),
                PublicationParticipation.read(kernel),
            ))
        }
    }

    private fun person(id: String): SecurityContext = setOf(ORDER).let {
        fixture.principal(TENANT, id, ObjectRights(readTypes = it, create = it, update = it))
    }

    /** Die auslösende Person legt den Auftrag mit [value] an. */
    fun order(value: String) {
        first = value
        instance
    }

    /** Eine andere Person ändert den Wert des Auftrags auf [value]. */
    fun foreign(value: String) {
        val version = fixture.state.objects.getValue(Triple(TENANT, ORDER, order)).version
        world.component.update(other,
            ObjectUpdate("fremd-${++commands}", ORDER, order, version, texts("wert" to value,
                *if (compare != null) arrayOf("secret" to value) else emptyArray())))
    }

    private fun started(): ProcessExecutionRef {
        val id = order
        if (compare != null || original != null) {
            val partner = world.component.create(acting, ObjectCreation("partner", ORDER, texts(
                "target" to target.toString(), "wert" to first, "note" to "", "secret" to (original?.peer ?: "partner"),
            ))).objectId
            this.partner = partner
            fixture.inTenant(TENANT) { tx ->
                val edge = RelationInstance(TENANT, UUID(0, 9), "partner", id, partner, 1)
                val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", "partner")))
                MemoryRelationStore(null).insert(tx, TENANT, edge, causes)
            }
        }
        val event = fixture.state.outbox.single { it.aggregateId == id }
        fixture.inTenant(TENANT) { tx ->
            kernel.start(tx, TENANT, OutboxEntry(event.eventId, event.aggregateId, now, event.type, event.key,
                emptyMap(), null, event.body.toByteArray(), event.messageDigest, event.causes))
        }
        val fields = row()
        return ProcessExecutionRef(TENANT, (fields.getValue("instance_id") as RecordValue.Uuid).value,
            (fields.getValue("correlation_id") as TypedValue.Text).value)
    }

    /** Führt die Instanz eine Stunde nach dem vorigen Aufruf weiter und nennt danach Schritt, Status und Zähler. */
    fun advance(): State {
        now = now.plus(Duration.ofHours(1))
        kernel.advance(instance)
        return state()
    }

    fun state(): State = row().let { fields ->
        State((fields["current_step"] as TypedValue.Text).value, (fields["status"] as TypedValue.Text).value,
            (fields["step_attempts"] as TypedValue.Integer).value,
            (fields["step_deferrals"] as TypedValue.Integer).value)
    }

    private fun rows() = fixture.inTenant(TENANT) { tx ->
        records.find(tx, TENANT, ProcessKernel.TABLE, RecordQuery(limit = 3)).records.map { it.fields }
    }

    private fun row() = rows().single { it["follow_up_of"] == null }

    fun results() = (row().getValue("results") as RecordValue.Json).value

    fun evidence() = (row().getValue("original_state") as RecordValue.Json).value

    fun signals(): String {
        observer.export()
        return listOf(rows(), fixture.state.audit, fixture.state.outbox, observations, observer.received()).toString()
    }

    fun writeProvenance() = fixture.inTenant(TENANT) { tx ->
        val version = noteVersion()
        checkNotNull(MemoryObjectStore(null).read(tx, TENANT, ORDER, order, version, version).single().provenance)
    }

    /** Trägt [actor] am Stand des Werts [attribute] am Auftrag ein. */
    fun contribute(attribute: String, actor: ActorRecord) = fixture.inTenant(TENANT) { tx ->
        MemoryStandCauseStore().unite(tx, TENANT, StandKey.Position(ORDER, order, attribute),
            CauseSet.of(setOf(CauseOrigin.OPERATION), setOf(actor)))
    }

    fun unknownPeer() = fixture.inTenant(TENANT) { tx ->
        MemoryStandCauseStore().unite(tx, TENANT, StandKey.Position(ORDER, checkNotNull(partner), "wert"),
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true))
    }

    fun removePeer() = fixture.inTenant(TENANT) { tx ->
        val actor = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", "partner")))
        check(MemoryRelationStore(null).delete(tx, TENANT, "partner", UUID(0, 9), 1, actor))
        check(fixture.storage.delete(tx, TENANT, ORDER, checkNotNull(partner), 1))
    }

    fun advanceChild() {
        val fields = rows().single { it["follow_up_of"] != null }
        val child = ProcessExecutionRef(TENANT, (fields.getValue("instance_id") as RecordValue.Uuid).value,
            (fields.getValue("correlation_id") as TypedValue.Text).value)
        repeat(5) { kernel.advance(child) }
        check(rows().single { it["follow_up_of"] != null }["status"] == TypedValue.Text("COMPLETED"))
    }

    /** Bei [OriginalPseudonymProcess.addedIdentity] trägt Version 2 die Identität des Rolleninhabers. */
    private fun history(): ObjectVersionProvenanceStore {
        val memory = MemoryObjectStore(null)
        if (original?.addedIdentity != true) return memory
        return object : ObjectVersionProvenanceStore by memory {
            override fun read(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
            ) = memory.read(tx, tenantId, typeId, objectId, fromVersion, throughVersion).map { row ->
                val item = row.instance
                if (beforeProtection && typeId == ORDER && item.version == 1L) {
                    row.copy(instance = item.copy(
                        properties = item.properties + ("secret" to TypedValue.Text(first)) + original.onEvent))
                } else if (objectId != order || item.version != 2L) row else {
                    val provenance = checkNotNull(row.provenance)
                    val actors = provenance.causes.actors.mapTo(mutableSetOf()) { it.copy(identityId = target) }
                    row.copy(provenance = provenance.copy(causes = CauseSet.of(provenance.causes.origins, actors)))
                }
            }
        }
    }

    private fun observed(engine: ProcessStepEvaluation) = object : ProcessCandidateCauseEvaluation by engine,
        ObservedProcessCandidateEvaluation by engine {
        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ) = engine.evaluate(tx, tenantId, step, subject, results, correlationId)

        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ) = try {
            beforeCandidate(step.stepId, subject.inputObjectVersion)
            engine.evaluateWithCauses(tx, tenantId, step, subject, results, correlationId).also { result ->
                val observed = checkNotNull(result.observed)
                observations += listOf(observed.ruleReads, observed.fieldReads, result.fieldNodes.values.flatten().map {
                    it.expressionPath to it.reads
                }).toString()
            }
        } catch (failure: Exception) {
            observations += failure.toString()
            throw failure
        }
    }

    /** Der festgeschriebene Wert des Ziels: der Klartext hinter dem Token, sonst der gespeicherte Wert. */
    fun written(): String? = when (val value = world.current(target).properties[attribute]) {
        null -> null
        is TypedValue.Text -> value.value
        else -> if (attribute in TOKENS) world.opened(world.entry(target, attribute)) else "$value"
    }

    /** Grund und Kandidat jeder festgeschriebenen Auswahl. */
    fun selections(): List<Pair<AuditProcessSelection.Reason, ProcessDecisionBasis.Candidate?>> =
        fixture.state.audit.mapNotNull { it.processSelection }.map { it.basisReason to it.candidate }

    data class State(val step: String, val status: String, val attempts: Long, val deferrals: Long = 0)

    companion object {
        const val ORDER = "auftrag"
        private const val PACKAGE = "pflege"
        private val TOKENS = setOf("pin", "phone")

        fun token(seed: Int) = ByteArray(32) { seed.toByte() }

        fun encoded(seed: Int) = "T1." + Base64.getUrlEncoder().withoutPadding().encodeToString(token(seed))

        private fun attribute(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

        private val COMPARISON = """{"stepId":"merke","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT",
            "fields":{"typeId":{"op":"literal","type":"TEXT","value":"$ORDER"},
              "objectId":${attribute("\$id")},"properties":{"note":{"op":"if","args":[{"op":"eq","args":[
                ${attribute("secret")},{"op":"attr","source":"resource","name":"secret","path":["partner"]}]},
                {"op":"literal","type":"TEXT","value":"gleich"},{"op":"literal","type":"TEXT","value":"anders"}]}}}},"""

        private fun paket(attribute: String, maxAttempts: Int, compare: Boolean, ending: Boolean): String {
            val end = if (!ending) "" else """,{"stepId":"beenden","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT",
                "fields":{"assignmentId":{"op":"literal","type":"UUID","value":"${UUID(0, 7)}"}}}"""
            return """
            {"formatVersion":"1","packageId":"$PACKAGE","version":"1","schemaRefs":["$ACCOUNT","$ORDER"],"rules":[],
             "processes":[{"id":"pflegen","retryPolicy":{"maxAttempts":"$maxAttempts"},
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"$ORDER","change":"CREATED"},
               "steps":[${if (compare) COMPARISON else ""}
                 {"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                   "typeId":{"op":"literal","type":"TEXT","value":"$ACCOUNT"},
                   "objectId":${attribute("target")},"properties":{
                     "$attribute":${attribute(if (compare) "note" else "wert")}}}}$end]}]}
            """.trimIndent()
        }
    }
}
