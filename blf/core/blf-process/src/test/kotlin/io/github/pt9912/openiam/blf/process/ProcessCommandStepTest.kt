package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.Step
import java.lang.reflect.Proxy
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Befehlsschritt des Kerns ohne Standwahl über einem Paket, das mit fremden Deklarationen gelesen ist. */
class ProcessCommandStepTest {
    private val tenant = TenantId("t1")
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val executed = mutableListOf<Map<String, TypedValue>>()
    private val recorded = mutableListOf<CommandKey>()
    private val fields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true),
        FieldDeclaration("roleId", AttributeType.UUID, required = true))
    private val values = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
        "roleId" to TypedValue.Text(UUID(0, 2).toString()))

    /** Kandidaten-Handler, dessen `execute` die Felder festhält; Vorbereitung und Anwendung laufen hier nicht. */
    private val assign = object : ProcessCandidateCommandHandler {
        override val commandType = "ASSIGN_ROLE"
        override val fields = this@ProcessCommandStepTest.fields

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, TypedValue>):
            CommandResult {
            executed += fields
            return CommandResult(CommandResult.Outcome.APPLIED)
        }

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, TypedValue>,
            fieldProvenance: List<ProcessFieldProvenance>,
        ): PreparedProcessCommand = throw AssertionError("keine Vorbereitung ohne Standwahl")

        override fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult =
            throw AssertionError("keine Anwendung ohne Standwahl")
    }

    private val ledger = object : CommandLedger {
        override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?): CommandReplay? = null

        override fun record(
            tx: Transaction,
            key: CommandKey,
            content: CommandDigest?,
            replay: CommandReplay,
            subjects: List<UUID>,
        ) {
            recorded += key
        }

        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = error("nicht gebraucht")

        override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) =
            error("nicht gebraucht")
    }

    private inline fun <reified T> untouched(): T = Proxy.newProxyInstance(
        T::class.java.classLoader, arrayOf(T::class.java),
    ) { _, method, _ -> throw AssertionError("nicht gebraucht: ${method.name}") } as T

    /**
     * Ein Kern ohne Standwahl, dessen Paket mit Deklarationen gelesen ist, in denen `ASSIGN_ROLE` `candidate` ist:
     * Hält die Instanz unter `ObjectChanged.v2` eine Ereignisversion fest, endet der Schritt mit `EVALUATION_ERROR`
     * als [StepSourceFailure], und `execute` läuft nicht. Ohne Ereignisversion ruft derselbe Schritt `execute` mit den
     * ausgewerteten Feldern und hält das Ergebnis im Befehlsledger fest.
     *
     * @spec SPEC-401 Nr. 3 b) Schritt unter Nr. 4 ohne Bindung folgt dem EVALUATION_ERROR-Pfad, nie execute
     * @spec SPEC-401 Nr. 3 b) Instanz ohne festgehaltene Ereignisversion behält execute
     */
    @Test
    fun `unter ObjectChanged endet ein Befehl ohne Standwahl mit Ereignisversion ohne execute`() {
        val stored = """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"],
            "rules": [], "processes": [{"id": "a", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
            "steps": [{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
              "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
              "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}}}]}]}"""
        val foreign = ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", fields, candidate = true)),
            emptyList())
        val definition = RulePackageReader.read(stored.toByteArray(), foreign).content.processes.single()
        val apply = definition.steps.single() as Step.ApplyCommand
        val records = untouched<RecordStore>()
        val clock = Clock { Instant.EPOCH }
        val commands = ProcessCommandStep(
            mapOf("ASSIGN_ROLE" to assign), null, ProcessCommandModes { _, _, _, _ -> null }, ledger,
            ProcessInstances(records), ProcessAwaiting(records, clock, Duration.ofDays(30), 1), records,
            untouched<AuditWriter>(), clock, { _, _, _ -> StepInputs(true, UUID(0, 3), values) },
            { instance, step ->
                ProcessCommandContext(tenant, ProcessRef("p", "a", "1"), instance.instanceId, step.stepId,
                    "${instance.instanceId}:${step.stepId}:0", null, instance.causes, instance.correlationId)
            },
            { _, _, _, _, _, _, _, _, _ -> error("keine Folgeinstanz erwartet") },
        )
        val instance = ProcessInstance(
            tenant, UUID(0, 7), "p", "a", "1", "d", UUID(0, 1), Events.CAUSES, "RUNNING", "c", "apply", emptyList(),
            0, 1, triggerObjectVersion = 1,
        )
        fun run(current: ProcessInstance): List<ProcessInstance.StepResult>? {
            val key = CommandKey(tenant, CommandCaller.Process(current.instanceId), "ProcessCommands.execute",
                "${current.instanceId}:apply:0")
            return commands.execute(tx, current, definition, apply, StepRef("p", "1", "d", "a", "apply"), key, null,
                CounterMode.SHARED)
        }

        val failure = assertThrows<StepSourceFailure> { run(instance) }
        assertEquals(ErrorCode.EVALUATION_ERROR, (failure.failure as BlfException).code)
        assertEquals(emptyList<Map<String, TypedValue>>(), executed)
        assertEquals(emptyList<CommandKey>(), recorded)

        val unversioned = instance.copy(instanceId = UUID(0, 8), triggerObjectVersion = null)
        assertEquals(null, run(unversioned))
        assertEquals(listOf(values), executed)
        assertEquals(listOf("${unversioned.instanceId}:apply:0"), recorded.map { it.commandId })
    }
}
