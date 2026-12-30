package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDeclaration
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
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.RulePackageReader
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
    private val executed = mutableListOf<Map<String, ObjectValue>>()
    private val recorded = mutableListOf<CommandKey>()
    private var thrown: RuntimeException? = null
    private var outcome = CommandResult.Outcome.APPLIED
    private val fields = listOf(FieldDeclaration("identityId", AttributeType.UUID, required = true),
        FieldDeclaration("roleId", AttributeType.UUID, required = true))
    private val values = mapOf("identityId" to TypedValue.Text(UUID(0, 1).toString()),
        "roleId" to TypedValue.Text(UUID(0, 2).toString()))

    /**
     * Kandidaten-Handler der Art [type], dessen `execute` die Felder festhält, danach [thrown] wirft und sonst [outcome]
     * liefert; ohne Vorbereitung.
     */
    private fun handler(type: String) = object : ProcessCandidateCommandHandler {
        override val commandType = type
        override val fields = this@ProcessCommandStepTest.fields

        override fun execute(tx: Transaction, context: ProcessCommandContext, fields: Map<String, ObjectValue>):
            CommandResult {
            executed += fields
            thrown?.let { throw it }
            return CommandResult(outcome)
        }

        override fun prepare(
            tx: Transaction,
            context: ProcessCommandContext,
            fields: Map<String, ObjectValue>,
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
     * Definition `a` mit dem Schritt `apply` der Art [command], gelesen mit fremden Deklarationen: `ASSIGN_ROLE` und
     * `END_ASSIGNMENT` sind `candidate`.
     */
    private fun definition(
        trigger: String, command: String = "ASSIGN_ROLE", withRule: Boolean = false,
    ): LoadedProcessDefinition {
        val rule = if (withRule) """{"ruleId":"test","typeId":"identity",
            "when":{"op":"eq","args":[{"op":"attr","source":"resource","name":"x_department"},
                {"op":"literal","type":"TEXT","value":"a"}]},
            "effect":{"kind":"REQUEST_ACTION","action":"Send"}}""" else ""
        val check = if (withRule) """{"stepId":"check","type":"EVALUATE_RULE","ruleId":"test"},
            {"stepId":"weg","type":"BRANCH","on":"check","then":"apply","otherwise":"END"},""" else ""
        val stored = """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"],
            "rules": [$rule], "processes": [{"id": "a", "trigger": $trigger,
            "steps": [$check{"stepId": "apply", "type": "APPLY_COMMAND", "commandType": "$command", "fields": {
              "identityId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000001"},
              "roleId": {"op": "literal", "type": "UUID", "value": "00000000-0000-0000-0000-000000000002"}}}]}]}"""
        val foreign = ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", fields, candidate = true),
            CommandDeclaration("END_ASSIGNMENT", fields, candidate = true)),
            listOf(EventTypeDeclaration(ROLE_EVENT, declared = false)))
        val read = RulePackageReader.read(stored.toByteArray(), foreign)
        val stand = RuleStand("p", "1", read.digest, 1)
        return LoadedProcessDefinition.read(tenant, RejectedStand("p", "1", read.digest),
            RuleStandContent(stand, read.canonical), foreign).single()
    }

    /** Befehlsschritt ohne Standwahl mit der Sperrwahl [modes] und der Auswertung [evaluate]. */
    private fun commands(
        modes: ProcessCommandModes = ProcessCommandModes { _, _, _, _ -> null },
        evaluate: () -> StepInputs = { StepInputs(true, UUID(0, 3), values) },
    ): ProcessCommandStep {
        val records = untouched<RecordStore>()
        val clock = Clock { Instant.EPOCH }
        return ProcessCommandStep(
            listOf("ASSIGN_ROLE", "END_ASSIGNMENT").associateWith { handler(it) }, null, modes, ledger, ProcessInstances(records),
            ProcessAwaiting(records, clock, Duration.ofDays(30), 1), records, untouched<AuditWriter>(), clock,
            { _, _, definition, step ->
                BoundStepInputs(evaluate(), ReadBinding(definition, step, subjectReads(step)))
            },
            { error("keine Folgeinstanz erwartet") },
        )
    }

    private val instance = ProcessInstance(
        tenant, UUID(0, 7), "p", "a", "1", "d", UUID(0, 1), Events.CAUSES, "RUNNING", "c", "apply", emptyList(),
        0, 1, triggerObjectVersion = 1,
    )

    private fun ProcessCommandStep.run(
        definition: LoadedProcessDefinition,
        current: ProcessInstance = instance,
        held: CounterMode = CounterMode.SHARED,
    ): List<ProcessInstance.StepResult>? {
        val key = CommandKey(tenant, CommandCaller.Process(current.instanceId), "ProcessCommands.execute",
            "${current.instanceId}:apply:0")
        return execute(continuation(definition, current), key, null, held)?.results
    }

    private fun continuation(definition: LoadedProcessDefinition, current: ProcessInstance): ContinueProcess {
        val bound = current.copy(packageDigest = definition.stand.digest())
        val records = Proxy.newProxyInstance(RecordStore::class.java.classLoader, arrayOf(RecordStore::class.java)) { _, method, args ->
            check(method.name == "find" && args[0] === tx && args[1] == tenant && args[2] == ProcessActivation.ABORT)
            RecordPage(emptyList())
        } as RecordStore
        val counters = object : CounterStore {
            override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
                check(tx === this@ProcessCommandStepTest.tx && tenantId == tenant && counter == CounterKey.Package("p"))
                check(mode == CounterMode.SHARED)
                return 0
            }
            override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
        }
        val activation = ProcessActivation(records, untouched<CatalogView>(), 1)
        val hold = ProcessAuthority.Package(PackageLockAuthority.shared(counters, tx, tenant, bound.packageId))
        return ContinueProcess.checked(activation, hold, bound, definition)
    }

    /**
     * Nur die Abbildung eines vorgegebenen Resultats am Eingang von [commandContext]. Bei unbestimmter
     * Lesung auf N und offener Position auf O kann der Weg zum Entzug ohne Entscheidung feststehen.
     *
     * @spec SPEC-123 Ausgewertete Regeln a) Resultat ohne Entscheidung im Befehlskontext
     * @spec SPEC-401 Nr. 3 a) keine getroffene Regel ohne Entscheidung
     */
    @Test
    fun `der Befehlskontext laesst bei einem Resultat ohne Entscheidung Kennung und Treffer leer`() {
        val definition = definition(OBJECT_CHANGED, "END_ASSIGNMENT", withRule = true)
        val held = ProcessInstance.StepResult("check", true, null, causes = ResultCauses.Known(Events.CAUSES))
        val current = continuation(definition, instance.copy(results = listOf(held)))

        val context = commandContext(current, listOf(held), Events.CAUSES)

        assertEquals(null, context.decisionId)
        assertEquals(listOf(AuditEvaluation("p", "1", matchedRuleIds = emptyList())), context.evaluations)
    }

    /** @spec SPEC-457 Nr. 2 Der Zeitabbruch beendet den Auswertungsschritt vor Handler und Befehlsbuch. */
    @Test
    fun `kein Befehl und kein Eintrag nach Ablauf der Auswertungszeit`() {
        val timeout = BlfException(ErrorCode.EVALUATION_TIMEOUT)
        val step = commands(evaluate = { throw timeout })
        val role = definition("""{"eventType": "$ROLE_EVENT"}""")
        val failure = assertThrows<StepSourceFailure> { step.run(role, instance.copy(triggerObjectVersion = null)) }
        assertEquals(timeout, failure.failure)
        assertEquals(emptyList<Map<String, ObjectValue>>(), executed)
        assertEquals(emptyList<CommandKey>(), recorded)
    }

    /**
     * Ein Kern ohne Standwahl über einem Paket, in dem `ASSIGN_ROLE` `candidate` ist: Hält die Instanz unter
     * `ObjectChanged.v2` eine Ereignisversion fest, endet der Schritt mit `EVALUATION_ERROR` als [StepSourceFailure],
     * und `execute` läuft nicht.
     *
     * @spec SPEC-401 Nr. 3 b) Schritt unter Nr. 4 ohne Bindung folgt dem EVALUATION_ERROR-Pfad, nie execute
     */
    @Test
    fun `unter ObjectChanged endet ein Befehl ohne Standwahl mit Ereignisversion ohne execute`() {
        val failure = assertThrows<StepSourceFailure> { commands().run(definition(OBJECT_CHANGED)) }

        assertEquals(ErrorCode.EVALUATION_ERROR, (failure.failure as BlfException).code)
        assertEquals(emptyList<Map<String, ObjectValue>>(), executed)
        assertEquals(emptyList<CommandKey>(), recorded)
    }

    /**
     * Fehlt der Instanz unter `ObjectChanged.v2` die Ereignisversion, endet ihr frischer Befehl auch ohne Standwahl
     * mit fehlender Herkunft: [FinalWithoutEffect] mit `PROCESS_STEP_SELECTION`, `REJECTED`, `EVALUATION_ERROR`,
     * `PROVENANCE_MISSING`, ohne Versionen und ohne Kandidaten; `execute` läuft nicht, nichts wird aufgezeichnet.
     *
     * @spec SPEC-401 Nr. 3 b) Instanz ohne Ereignisgrundlage folgt Nr. 4 g), nicht execute
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-124 Fehlende Ereignisgrundlage folgt SPEC-401 Nr. 4 g)
     */
    @Test
    fun `ohne Ereignisversion endet ein Befehl unter ObjectChanged ohne Standwahl mit fehlender Herkunft`() {
        val unversioned = instance.copy(triggerObjectVersion = null)

        val ended = assertThrows<FinalWithoutEffect> { commands().run(definition(OBJECT_CHANGED), unversioned) }

        assertEquals("PROVENANCE_MISSING", ended.reason)
        val event = checkNotNull(ended.event)
        assertEquals(listOf("PROCESS_STEP_SELECTION", "REJECTED", "EVALUATION_ERROR"),
            listOf(event.action, event.outcome, event.reasonCode))
        assertEquals(AuditProcessSelection("apply", AuditProcessSelection.Reason.PROVENANCE_MISSING),
            event.processSelection)
        assertEquals(emptyList<Map<String, ObjectValue>>(), executed)
        assertEquals(emptyList<CommandKey>(), recorded)
    }

    /**
     * Unter einem anderen Auslöser ruft der Schritt `execute` und zeichnet das Ergebnis auf. Ein Code aus `execute`
     * und aus der Auswertung erreicht den Kern als [StepSourceFailure]; verlangt die Sperrwahl `ADVANCE` unter
     * geteiltem Rechtezähler, endet der Schritt vor `execute` mit [ChangeRightsMode].
     *
     * @spec SPEC-401 Nr. 3 b) Aufruf unter anderem Auslöser behält execute
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `unter einem anderen Ausloeser fuehren Code, Auswertungsfehler und Sperrwahl ueber execute`() {
        val role = definition("""{"eventType": "$ROLE_EVENT"}""")
        val unversioned = instance.copy(triggerObjectVersion = null)

        thrown = CommandRejected("OBJECT_NOT_FOUND")
        val rejected = assertThrows<StepSourceFailure> { commands().run(role, unversioned) }
        assertEquals("OBJECT_NOT_FOUND", (rejected.failure as CommandRejected).reasonCode)
        assertEquals(listOf(values), executed)

        thrown = null
        val evaluation = assertThrows<StepSourceFailure> {
            commands(evaluate = { throw BlfException(ErrorCode.POLICY_UNAVAILABLE) }).run(role, unversioned)
        }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, (evaluation.failure as BlfException).code)

        val mode = assertThrows<ChangeRightsMode> {
            commands(modes = { _, _, _, _ -> CounterMode.ADVANCE }).run(role, unversioned)
        }
        assertEquals(CounterMode.ADVANCE, mode.mode)
        assertEquals(listOf(values), executed)
        assertEquals(emptyList<CommandKey>(), recorded)

        assertEquals(null, commands().run(role, unversioned))
        assertEquals(listOf(values, values), executed)
        assertEquals(listOf("${unversioned.instanceId}:apply:0"), recorded.map { it.commandId })
    }

    /**
     * `END_ASSIGNMENT` unter einem anderen Auslöser sperrt den Rechtezähler nach seinem Ergebnis: Mit `NO_EFFECT` aus
     * `execute` verlangt der Schritt unter `ADVANCE` die geteilte Sperre und zeichnet nichts auf, unter `SHARED` zeichnet
     * er auf. Beendet `execute` unter `SHARED` eine Zuweisung, verlangt der Schritt `ADVANCE`; unter `ADVANCE` zeichnet
     * er auf.
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `END_ASSIGNMENT ohne Standwahl sperrt nach seinem Ergebnis`() {
        val end = definition("""{"eventType": "$ROLE_EVENT"}""", "END_ASSIGNMENT")
        val unversioned = instance.copy(triggerObjectVersion = null)
        outcome = CommandResult.Outcome.NO_EFFECT

        val shared = assertThrows<ChangeRightsMode> { commands().run(end, unversioned, CounterMode.ADVANCE) }
        assertEquals(CounterMode.SHARED, shared.mode)
        assertEquals(emptyList<CommandKey>(), recorded)
        assertEquals(null, commands().run(end, unversioned, CounterMode.SHARED))
        assertEquals(1, recorded.size)

        outcome = CommandResult.Outcome.APPLIED
        val advance = assertThrows<ChangeRightsMode> { commands().run(end, unversioned, CounterMode.SHARED) }
        assertEquals(CounterMode.ADVANCE, advance.mode)
        assertEquals(1, recorded.size)
        assertEquals(null, commands().run(end, unversioned, CounterMode.ADVANCE))
        assertEquals(2, recorded.size)
        assertEquals(List(4) { values }, executed)
    }

    private companion object {
        const val ROLE_EVENT = "RoleAssignmentChanged.v1"
        const val OBJECT_CHANGED = """{"eventType": "ObjectChanged.v2", "typeId": "identity"}"""
    }
}
