package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.process.ProcessCommandModes
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Prozesskern mit den wirklichen Objekt- und Relationsbefehlen und den Validierungen aus [rules] am Typ [ARTICLE]. Die
 * Anlage eines Auftrags löst einen Prozess aus, dessen Befehl [kind] den Artikel nach dem Auftrag ändert; danach endet
 * eine Rolle. Eine spätere fremde Änderung des Auftrags macht N und O verschieden. Der Artikel gehört zur Abteilung
 * [department]. Mit [only] geht der Prozess allein dann zum Befehl, wenn der Auftrag diesen Namen trägt, sonst gleich
 * zum Ende der Rolle.
 */
internal class ProcessValidationKernelWorld(
    private val kind: Kind, private vararg val rules: String, maxAttempts: Int = 3,
    private val trigger: Trigger = Trigger.OBJECT, private val only: String? = null,
    private val protectedValue: Boolean = false, private val setSecret: Boolean = false,
    private val action: Condition? = null,
    private val ending: Boolean = true,
) {
    /** Der Befehl schreibt `name` des Artikels bzw. seine Leitung; [verdict] liest den so geschriebenen Namen. */
    enum class Kind(val verdict: String) {
        OBJECT(attribute("name")),
        RELATION(attribute("name", LEAD));

        /** Trifft zu, wenn der Befehl [value] schreibt. */
        fun writes(value: String) = """{"op":"eq","args":[$verdict,{"op":"literal","type":"TEXT","value":"$value"}]}"""
    }

    /** `ObjectChanged.v2` mit Standwahl; `RelationChanged.v2` ohne sie, der Befehl läuft über `execute`. */
    enum class Trigger { OBJECT, RELATION }

    enum class Condition { NAME, MISSING, ALWAYS }

    /** Code des Rechtevergleichs für die Änderung, die den genannten Namen schreibt, und ihre Handelnden. */
    var judge: (String?, List<ActorRecord>) -> ErrorCode? = { _, _ -> null }

    /** Fehler der nächsten Lesungen der Abteilung über einen Pfad. */
    val failing = ArrayDeque<ErrorCode>()

    /** Fehlende gemeinsame Form bzw. Ausfall an der Sicht. Beide Kandidaten lesen aus derselben Transaktion. */
    var noKey = false
    var offline = false
    var views = 0
        private set
    var lookups = 0
        private set

    private val source = PolicyDataSource { tx, scope, restricted ->
        views++
        val base = MemoryPolicyData(null, MemoryDeterminations()).view(tx, scope, restricted)
        object : PolicyReadView by base {
            override fun valueEqualityForms(
                typeId: String, objectId: UUID, attributeId: String, form: String,
            ): List<EqualityForm>? {
                lookups++
                if (offline) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                return if (noKey) emptyList() else base.valueEqualityForms(typeId, objectId, attributeId, form)
            }
        }
    }

    /** Zahl der angewandten `END_ASSIGNMENT`. */
    var ended = 0
        private set
    private val fixture = ObjectPortKernelFixture()
    private var now: Instant = Instant.EPOCH
    private var changes = 0
    private val counters = MemoryCounterStore(null)
    private val records = MemoryRecordStore(null, SatzWelt.deklarationen)
    private val acting = person("ausloesend")
    private val other = person("fremd")
    private val units = mutableMapOf<String, UUID>()
    private val objects = object : ObjectStore by fixture.storage {
        override fun find(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
        ): ObjectInstance? {
            if (!forUpdate && objectId == department) failing.removeFirstOrNull()?.let { throw BlfException(it) }
            return fixture.storage.find(tx, tenantId, typeId, objectId, forUpdate)
        }
    }
    private val guard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId) = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ) = judge(written(change.planned), actors)?.let { RightsCheck.Reject(it, listOf(AuditEvaluation("policy", "4", matchedRuleIds = emptyList()))) }
            ?: RightsCheck.Allow(actors.indices.toSet(), listOf(AuditEvaluation("policy", "4", matchedRuleIds = emptyList())))
    }
    private val end = object : ProcessCandidateCommandHandler {
        override val commandType = "END_ASSIGNMENT"
        override val fields = listOf(FieldDeclaration("assignmentId", AttributeType.UUID, required = true))

        override fun prepare(
            tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ) = object : PreparedProcessCommand {
            override val outcome = CommandResult.Outcome.APPLIED
        }

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult {
            ended++
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>) =
            apply(tx, prepare(tx, context, fields, emptyList()))
    }
    val catalog: PackageCatalog
    private val kernel: ProcessKernel
    val article: UUID
    val department: UUID
    private lateinit var order: UUID
    private lateinit var instance: ProcessExecutionRef

    init {
        val text = PropertyDefinition("name", DataType.TEXT)
        val secret = PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC)
        fixture.declareProperties(ARTICLE, if (protectedValue) listOf(text, secret) else listOf(text))
        if (protectedValue) fixture.declareRelation(RelationDeclaration("peer", ARTICLE, ARTICLE, max = 1))
        fixture.declareProperties(UNIT, listOf(text))
        fixture.declareProperties(ORDER, listOf(text, PropertyDefinition("target", DataType.UUID),
            PropertyDefinition("unit", DataType.UUID), PropertyDefinition("missing", DataType.BOOLEAN)))
        fixture.declareRelation(RelationDeclaration(DEPARTMENT, ARTICLE, UNIT, max = 1))
        fixture.declareRelation(RelationDeclaration(LEAD, ARTICLE, UNIT, max = 1))
        fixture.declareRelation(RelationDeclaration(MARK, ORDER, UNIT))
        val declared = ProcessDeclarations.of(
            fixture.component.processCommands.let { it.objects.handlers(null) + it.relations.handlers(null) } + end)
        catalog = PackageCatalog(TYPES.map { checkNotNull(fixture.snapshot(it)) }, declared)
        val stands = RuleStands(catalog, declared)
        val evaluation = ProcessStepEvaluation(
            stands, fixture.storage, MemoryRelationStore(null), MemoryStandCauseStore(), source,
        )
        val component = fixture.bindComponent(
            objects = objects, validations = evaluation.validations(),
            rights = ObjectMutationRights(stands,
                { _, _ -> ObjectMutationModel(MODEL, setOf(CalculatedAttributeRef(ARTICLE, "name")), setOf(LEAD)) },
                { _, _ -> RecalculationRights(null, emptyMap()) }, guard),
        )
        val commands = component.processCommands
        val handlers = commands.objects.handlers(null) + commands.relations.handlers(null) + end
        kernel = ProcessKernel(
            evaluation.withViews(fixture.unitOfWork), MemoryTenantRegistry(null), records, catalog, evaluation, handlers,
            ProcessStepAudit(fixture.audit), { now }, ledger = DefaultCommandLedger(fixture.commands, { now }),
            counters = counters,
            commandModes = ProcessCommandModes { tx, tenantId, type, fields ->
                commands.objects.mode(tx, tenantId, type, fields) ?: commands.relations.mode(tx, tenantId, type, fields)
            },
            standwahl = StandwahlPorts(
                { tx, tenantId, typeId, id -> fixture.storage.find(tx, tenantId, typeId, id, forUpdate = true) },
                MemoryObjectStore(null), evaluation,
            ),
            state = { LifecycleState.READY },
        )
        department = unit("offen")
        article = if (protectedValue) {
            val main = create(ARTICLE, "name" to TypedValue.Text("vorher"), "secret" to TypedValue.Text("vorher"))
            val peer = create(ARTICLE, "name" to TypedValue.Text("peer"), "secret" to TypedValue.Text("erlaubt"))
            fixture.component.createRelation(other, RelationCreation("paar", "peer", main, peer))
            main
        } else create(ARTICLE, "name" to TypedValue.Text("vorher"))
        fixture.component.createRelation(other, RelationCreation("abteilung", DEPARTMENT, article, department))
        catalog.activate(TENANT, process(maxAttempts))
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
        catalog.activate(TENANT, """{"formatVersion":"1","packageId":"$CHECK","version":"1",
            "schemaRefs":["$ARTICLE","$UNIT"],"rules":[${rules.withIndex().joinToString(",") { (index, condition) ->
                """{"ruleId":"r$index","typeId":"$ARTICLE","when":$condition,
                    "effect":{"kind":"REJECT","code":"Denied"}}"""
            }}]}""")
    }

    private fun person(id: String) = fixture.principal(TENANT, id, ObjectRights(
        readTypes = TYPES, create = TYPES, update = TYPES, createRelation = setOf(DEPARTMENT, MARK, "peer"),
    ))

    private fun create(typeId: String, vararg values: Pair<String, TypedValue>): UUID =
        fixture.component.create(other, ObjectCreation("anlage-${++changes}", typeId, mapOf(*values))).objectId

    /** Die Einheit mit Namen [name]; sie besteht höchstens einmal. */
    private fun unit(name: String) = units.getOrPut(name) { create(UNIT, "name" to TypedValue.Text(name)) }

    /**
     * Die auslösende Person verlangt [value]; danach ändert eine fremde Person den Auftrag auf [changed]. Damit ist
     * [value] der Wert von O und [changed] der von N.
     */
    fun order(value: String, changed: String? = null) {
        unit(value)
        order = fixture.component.create(acting, ObjectCreation("auftrag", ORDER, mapOf(
            "target" to TypedValue.Text("$article"), "name" to TypedValue.Text(value),
            "unit" to TypedValue.Text("${unit(value)}"),
        ))).objectId
        if (trigger == Trigger.RELATION) {
            fixture.component.createRelation(acting, RelationCreation("marke", MARK, order, department))
        }
        val type = if (trigger == Trigger.RELATION) "RelationChanged.v2" else "ObjectChanged.v2"
        val event = fixture.state.outbox.last { it.type == type }
        fixture.inTenant(TENANT) { tx ->
            kernel.start(tx, TENANT, OutboxEntry(event.eventId, event.aggregateId, now, event.type, event.key,
                emptyMap(), null, event.body.toByteArray(), event.messageDigest, event.causes))
        }
        if (changed != null) {
            change(ORDER, order, "name" to TypedValue.Text(changed), "unit" to TypedValue.Text("${unit(changed)}"))
        }
        val fields = row()
        instance = ProcessExecutionRef(TENANT, (fields.getValue("instance_id") as RecordValue.Uuid).value,
            (fields.getValue("correlation_id") as TypedValue.Text).value)
    }

    /** Ändert den Auftrag nach dem Regelschritt. */
    fun reorder(value: String) = change(ORDER, order, "name" to TypedValue.Text(value))

    /** Fachdaten und Nebenwirkungen außerhalb der Instanz. */
    fun snapshot() = with(fixture.state) {
        listOf(objects.toMap(), relations.toMap(), jobs.toMap(), outbox.toList(), audit.toList(), recorded())
    }

    fun results() = (JsonReader.read((row().getValue("results") as RecordValue.Json).value) as List<*>)
        .map { it as Map<*, *> }

    /** Die Person [by] gibt der Abteilung den Namen [name]. */
    fun rename(name: String, by: String = "fremd") =
        change(UNIT, department, "name" to TypedValue.Text(name), by = person(by))

    private fun change(
        typeId: String, id: UUID, vararg values: Pair<String, TypedValue>, by: SecurityContext = other,
    ) {
        val version = fixture.state.objects.getValue(Triple(TENANT, typeId, id)).version
        fixture.component.update(by, ObjectUpdate("fremd-${++changes}", typeId, id, version, mapOf(*values)))
    }

    /** Führt die Instanz eine Stunde nach dem vorigen Aufruf weiter und nennt danach Schritt, Status und Versuche. */
    fun advance(): State {
        now = now.plus(Duration.ofHours(1))
        kernel.advance(instance)
        val fields = row()
        return State((fields["current_step"] as TypedValue.Text).value, (fields["status"] as TypedValue.Text).value,
            (fields["step_attempts"] as TypedValue.Integer).value)
    }

    private fun row() = fixture.inTenant(TENANT) { tx ->
        records.find(tx, TENANT, ProcessKernel.TABLE, RecordQuery(limit = 2)).records.single().fields
    }

    /** Der Name, den [planned] schreibt: der des Artikels bzw. der der neuen Leitung. */
    private fun written(planned: PlannedChange): String? = when (kind) {
        Kind.OBJECT -> planned.objects.single().after?.name()
        Kind.RELATION -> nameOf(planned.relations.single().relation.targetId)
    }

    private fun nameOf(unit: UUID) = units.entries.single { it.value == unit }.key

    private fun ObjectInstance.name() = (properties["name"] as TypedValue.Text).value

    /** Was der Befehl festschrieb: Name des Artikels bzw. seiner Leitung; ohne Wirkung `null`. */
    fun effect(): String? = when (kind) {
        Kind.OBJECT -> fixture.state.objects.getValue(Triple(TENANT, ARTICLE, article)).name().takeIf { it != "vorher" }
        Kind.RELATION ->
            fixture.state.relations.values.singleOrNull { it.relationTypeId == LEAD }?.let { nameOf(it.targetId) }
    }

    /** Zahl der aufgezeichneten Befehle. */
    fun recorded(): Int = fixture.state.snapshot().commands.size

    /** Ereignisse des Befehls: am Artikel bzw. an seiner Leitung, vom Prozess. */
    fun events(): List<AuditEventDraft> = fixture.state.audit.filter {
        it.actor == Actor("system", "process") && it.action in setOf("OBJECT_UPDATE", "RELATION_CREATE")
    }

    /** Pakete der erfassten Ladeabweisungen. */
    fun loadRejections(): List<String?> =
        fixture.state.audit.filter { it.ruleApproval != null }.map { it.objectRef?.id }

    /** Grund und Kandidat jeder festgeschriebenen Auswahl. */
    fun selections(): List<Pair<AuditProcessSelection.Reason, ProcessDecisionBasis.Candidate?>> =
        fixture.state.audit.mapNotNull { it.processSelection }.map { it.basisReason to it.candidate }

    fun choice() = fixture.state.audit.mapNotNull { it.processSelection }.single()

    data class State(val step: String, val status: String, val attempts: Long)

    private fun process(maxAttempts: Int): String {
        val extra = if (setSecret) ""","secret":${attribute("name")}""" else ""
        val command = when (kind) {
            Kind.OBJECT -> """"commandType":"UPDATE_OBJECT","fields":{"typeId":${text(ARTICLE)},
                "objectId":${attribute("target")},"properties":{"name":${attribute("name")}$extra}}"""
            Kind.RELATION -> """"commandType":"CREATE_RELATION","fields":{"relationTypeId":${text(LEAD)},
                "sourceId":${attribute("target")},"targetId":${attribute("unit")}}"""
        }
        val event = when (trigger) {
            Trigger.OBJECT -> """{"eventType":"ObjectChanged.v2","typeId":"$ORDER","change":"CREATED"}"""
            Trigger.RELATION -> """{"eventType":"RelationChanged.v2","relationTypeId":"$MARK"}"""
        }
        if (action != null) return actionProcess(event, command, maxAttempts, action)
        val rule = if (only == null) "" else """{"ruleId":"weg","typeId":"$ORDER",
            "when":{"op":"eq","args":[${attribute("name")},${text(only)}]},
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"Weg"}}"""
        val branch = if (only == null) "" else """{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"weg"},
            {"stepId":"weg","type":"BRANCH","on":"pruefen","then":"setzen","otherwise":"beenden"},"""
        val end = if (!ending) "" else """,{"stepId":"beenden","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT",
            "fields":{"assignmentId":{"op":"literal","type":"UUID","value":"${UUID(0, 7)}"}}}"""
        return """{"formatVersion":"1","packageId":"$PACKAGE","version":"1","schemaRefs":["$ARTICLE","$ORDER"],
            "rules":[$rule],"processes":[{"id":"pflegen","retryPolicy":{"maxAttempts":"$maxAttempts"},"trigger":$event,
              "steps":[$branch{"stepId":"setzen","type":"APPLY_COMMAND",$command}$end]}]}"""
    }

    private fun actionProcess(event: String, command: String, attempts: Int, condition: Condition): String {
        val whenPart = when (condition) {
            Condition.NAME -> """"when":{"op":"ne","args":[${attribute("name")},${text("nein")}]},"""
            Condition.MISSING -> """"when":${attribute("missing")},"""
            Condition.ALWAYS -> ""
        }
        return """{"formatVersion":"1","packageId":"$PACKAGE","version":"1","schemaRefs":["$ARTICLE","$ORDER"],
          "rules":[{"ruleId":"send","typeId":"$ORDER",$whenPart"effect":{"kind":"REQUEST_ACTION","action":"Send"}},
             {"ruleId":"skip","typeId":"$ORDER","when":{"op":"eq","args":[${attribute("name")},${text("nie")}]},
              "effect":{"kind":"DECIDE","decision":"SKIP","explanation":"Nicht senden"}}],
          "processes":[{"id":"pflegen","retryPolicy":{"maxAttempts":"$attempts"},"trigger":$event,
            "steps":[{"stepId":"zuerst","type":"EVALUATE_RULE","ruleId":"send"},
                     {"stepId":"auch","type":"EVALUATE_RULE","ruleId":"skip"},
                     {"stepId":"weg","type":"BRANCH","on":"zuerst","then":"setzen","otherwise":"zusatz"},
                     {"stepId":"zusatz","type":"EVALUATE_RULE","ruleId":"skip"},
                     {"stepId":"setzen","type":"APPLY_COMMAND",$command},
                     {"stepId":"danach","type":"EVALUATE_RULE","ruleId":"send"}]}]}"""
    }

    companion object {
        const val ARTICLE = "article"
        const val UNIT = "unit"
        const val CHECK = "check"
        const val DEPARTMENT = "department"
        private const val LEAD = "lead"
        private const val MARK = "mark"
        private const val ORDER = "auftrag"
        private const val PACKAGE = "pflege"
        private val TYPES = setOf(ARTICLE, UNIT, ORDER)
        val MODEL = ModelStand("policy", "4", 7)
        val TENANT = TenantId("pruefung")

        fun attribute(name: String, vararg path: String): String {
            val steps = if (path.isEmpty()) "" else path.joinToString(",", ",\"path\":[", "]") { "\"$it\"" }
            return """{"op":"attr","source":"resource","name":"$name"$steps}"""
        }

        fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""
    }
}
