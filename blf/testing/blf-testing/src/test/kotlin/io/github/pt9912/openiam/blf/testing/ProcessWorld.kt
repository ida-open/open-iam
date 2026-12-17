package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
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
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Prozesskern über den Doubles des Testkits: Satzspeicher mit den Tabellen der Schemaressource von `blf-process`,
 * Mandanten, Zähler und Befehlsablage aus [SatzWelt]. Lokal sind Katalog, Schrittauswertung, aufgezeichnetes Audit und
 * der Handler `ASSIGN_ROLE`, Ports ohne Vertragsfälle. Die Uhr steht auf [START] plus [offset].
 */
internal class ProcessWorld {
    val satz = SatzWelt()
    var offset: Duration = Duration.ZERO
    val clock = Clock { START.plus(offset) }
    private val commands = MemoryCommandStore(null)
    private val packages = mutableMapOf<TenantId, RuleStandContent>()

    /** Mandant und Kennung jedes Befehls `ASSIGN_ROLE`, den ein Schritt ausführt. */
    val assigned = mutableListOf<Pair<TenantId, UUID>>()
    private val assign = object : ProcessCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true))

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>):
            CommandResult {
            assigned += context.tenantId to UUID.fromString((fields.getValue("identityId") as TypedValue.Text).value)
            return CommandResult(CommandResult.Outcome.APPLIED)
        }
    }
    private val declarations = ProcessDeclarations.of(listOf(assign))
    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String) = null

        override fun activeStands(tx: Transaction, tenantId: TenantId) = listOfNotNull(packages[tenantId]?.stand)

        override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
            packages[tenantId]?.takeIf { it.stand.packageId == packageId && it.stand.version == version }
    }

    /** Ist es wahr, scheitert jede Auswertung eines Schritts mit [IllegalStateException]. */
    var evaluationFails = false

    /**
     * `EVALUATE_RULE` trifft zu; `APPLY_COMMAND` erhält das auslösende Objekt als `identityId`; mit [evaluationFails]
     * scheitert die Auswertung.
     */
    private val evaluation = StepEvaluation { _, _, step, subjectId, _, _ ->
        check(!evaluationFails) { "eingespielter Auswertungsfehler" }
        when (step.stepId) {
            "check" -> StepInputs(true, UUID(0, 1), emptyMap())
            else -> StepInputs(null, null, mapOf("identityId" to TypedValue.Text(checkNotNull(subjectId).toString())))
        }
    }
    /** Jedes Auditereignis, das der Kern in einer Transaktion übergibt, auch einer später zurückgerollten. */
    val audited = mutableListOf<AuditEventDraft>()
    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            audited += events
        }
    }

    fun kernel(
        unitOfWork: UnitOfWork = satz.unit,
        records: RecordStore = satz.records,
        execution: ProcessExecution? = null,
        claimSize: Int = ProcessKernel.EVENT_CAUSES_CLEANUP_BATCH_SIZE,
    ) = ProcessKernel(
        unitOfWork, satz.tenants, records, catalog, evaluation, listOf(assign), ProcessStepAudit(audit), clock,
        claimSize = claimSize, ledger = DefaultCommandLedger(commands, clock, 30), counters = satz.counters,
        execution = execution,
    )

    /** Ein aktiver Mandant mit dem Paket [packageFile] als aktivem Stand. */
    fun tenant(name: String, packageFile: String): TenantId {
        val tenant = TenantId(name)
        satz.tenant(tenant)
        val read = RulePackageReader.read(packageFile.toByteArray(), declarations)
        val stand = RuleStand(read.content.packageId, read.content.version, read.digest, 1)
        packages[tenant] = RuleStandContent(stand, read.canonical)
        return tenant
    }

    /** Startet die Instanzen, die ein Ereignis `ObjectChanged.v2` mit [change] an [subject] auslöst. */
    fun start(kernel: ProcessKernel, tenant: TenantId, subject: UUID, correlation: String, change: String) =
        satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            kernel.start(tx, tenant, event(subject, correlation, change))
        }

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

    /** Die vorgemerkten Ereignisse des Mandanten. */
    fun expected(tenant: TenantId) = table(tenant, "blf_expected_event")

    fun field(record: Record, name: String) =
        (record.fields.getValue(name) as TypedValue.Text).value

    private fun table(tenant: TenantId, name: String) = satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
        satz.records.find(tx, tenant, name, RecordQuery(limit = 1000)).records
    }

    private fun event(subject: UUID, correlation: String, change: String): OutboxEntry {
        val body = CanonicalJson.bytes(mapOf(
            "aggregateVersion" to 1L,
            "correlationId" to correlation,
            "payload" to mapOf("typeId" to "identity", "change" to change),
        ))
        return OutboxEntry(UUID.randomUUID(), subject, clock.now(), "ObjectChanged.v2", subject.toString(), emptyMap(),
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
