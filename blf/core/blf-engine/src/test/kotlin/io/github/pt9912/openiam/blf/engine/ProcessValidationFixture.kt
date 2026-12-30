package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/**
 * Objekt- und Relationsbefehle eines Prozesses über dem Bestand aus [ObjectValidationFixture], mit gebundenen
 * Validierungen und einem Doppelgänger des Rechtevergleichs. Die Instanz trägt [P] als Urheber. Der Rechtevergleich
 * weist ab, wenn [beneficiary] unter den Handelnden ist, bzw. mit [outage]; [judged] hält die Handelnden je Vergleich.
 * [MODEL] ist das Modell, nach dem er entscheidet.
 */
internal abstract class ProcessValidationFixture(
    resourceType: String = "article",
    probe: ValidationData? = null,
) : ObjectValidationFixture(resourceType, probe) {
    protected var beneficiary: ActorRecord? = null
    protected var previewEvaluations = emptyList<AuditEvaluation>()
    protected var outage: ErrorCode? = null
    protected val judged = mutableListOf<List<ActorRecord>>()
    private val guard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId) = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            judged += actors
            outage?.let { return RightsCheck.Reject(it, emptyList()) }
            return if (beneficiary in actors) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, listOf(POLICY) + previewEvaluations)
            else RightsCheck.Allow(actors.indices.toSet(), listOf(POLICY) + previewEvaluations)
        }
    }
    private val model = ObjectMutationModel(MODEL,
        setOf("blank", "code", "score").map { CalculatedAttributeRef(resourceType, it) }.toSet(),
        setOf("department", "reviewers"))

    /** Der Objektport mit den Prozessbefehlen dieser Fälle. */
    protected val process = withGuards(emptyList())

    protected fun withGuards(guards: List<MutationGuard>) = component(guards = guards, rights = ObjectMutationRights(
        stands, { _, _ -> model }, { _, _ -> RecalculationRights(null, emptyMap()) }, guard,
    ) { _, _, relations -> relations.map { false } })
    private val decisionId = UUID(0, 99)
    protected var decisions = emptyList<AuditEvaluation>()

    protected fun causes(vararg actors: ActorRecord, unknown: Boolean = false) =
        CauseSet.of(setOf(CauseOrigin.COMMAND), actors.toSet(), unknown)

    /** Setzt [actors] als Urheber von [stand]. */
    protected fun wrote(stand: StandKey, vararg actors: ActorRecord, unknown: Boolean = false) {
        state.standCauses[tenant to stand] = causes(*actors, unknown = unknown)
    }

    protected fun ObjectInstance.position(attributeId: String) = StandKey.Position(typeId, id, attributeId)
    protected fun ObjectInstance.edges(relationTypeId: String) = StandKey.Edges(typeId, id, relationTypeId)
    protected fun ObjectInstance.current() = state.objects.getValue(Triple(tenant, typeId, id))
    protected fun causesOf(stand: StandKey) = state.standCauses.getValue(tenant to stand)

    /** Ein Prozessbefehl mit seinen Feldern. */
    protected data class Command(val type: String, val fields: Map<String, TypedValue>)

    protected fun create(vararg values: Pair<String, TypedValue>) = Command("CREATE_OBJECT",
        mapOf("typeId" to TypedValue.Text(resourceType)) + values.associate { (id, value) -> "properties.$id" to value })

    protected fun update(target: ObjectInstance, vararg values: Pair<String, TypedValue>) =
        Command("UPDATE_OBJECT", create(*values).fields + ("objectId" to text(target)))

    protected fun relate(relation: String, source: ObjectInstance, target: ObjectInstance) =
        Command("CREATE_RELATION", ends(relation, source, target))

    protected fun unrelate(relation: String, source: ObjectInstance, target: ObjectInstance) =
        Command("DELETE_RELATION", ends(relation, source, target))

    protected fun replace(relation: String, source: ObjectInstance, from: ObjectInstance, to: ObjectInstance) =
        Command("REPLACE_RELATION", ends(relation, source, to) + ("previousTargetId" to text(from)))

    private fun ends(relation: String, source: ObjectInstance, target: ObjectInstance) = mapOf(
        "relationTypeId" to TypedValue.Text(relation), "sourceId" to text(source), "targetId" to text(target))

    private fun text(target: ObjectInstance) = TypedValue.Text(target.id.toString())

    /** Führt [command] an [component] aus. */
    protected fun run(command: Command, component: ObjectComponent = process): CommandResult =
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            val commands = component.processCommands
            val handlers: List<ProcessCommandHandler> =
                commands.objects.handlers(null) + commands.relations.handlers(null)
            handlers.single { it.commandType == command.type }.execute(tx, ProcessCommandContext(
                tenant, ProcessRef("paket", "pflegen", "1.2.0"), UUID(0, 50), "schritt", "${UUID(0, 50)}:schritt:0",
                decisionId, causes(P), "korrelation", decisions,
            ), command.fields)
        }

    protected fun applied(command: Command) =
        run(command).also { assertEquals(CommandResult.Outcome.APPLIED, it.outcome, "$command") }

    /** Der Befehl endet mit [code] und ändert nichts. */
    protected fun rejected(command: Command, code: ErrorCode): CommandRejected =
        unchanged { assertThrows<CommandRejected>("$command") { run(command) } }
            .also { assertEquals(code.name, it.reasonCode, "$command") }

    /** Der Befehl scheitert an [component] mit [code] ohne Abweisung und ändert nichts. */
    protected fun broken(command: Command, code: ErrorCode, component: ObjectComponent = process): BlfException =
        unchanged { assertThrows<BlfException>("$command") { run(command, component) } }
            .also { assertEquals(code, it.code, "$command") }

    private fun <T> unchanged(work: () -> T): T {
        val before = remains() to state.audit.toList()
        return work().also { assertEquals(before, remains() to state.audit.toList()) }
    }

    /** Ereignis des Prozessschritts mit Handelndem, Paket, Entscheidung und [evaluations]. */
    protected fun assertEvent(
        event: AuditEventDraft?, action: String, reason: ErrorCode?, evaluations: List<AuditEvaluation>?,
    ) {
        checkNotNull(event)
        assertEquals(
            listOf(action, if (reason == null) "EXECUTED" else "REJECTED", reason?.name, Actor("system", "process"),
                "paket", "1.2.0", decisionId, evaluations),
            listOf(event.action, event.outcome, event.reasonCode, event.actor, event.rulePackageId,
                event.rulePackageVersion, event.decisionId, event.evaluations),
        )
    }

    protected companion object {
        val P = ActorRecord("https://idp.example", "ausloesend", UUID(0, 1), UUID(0, 101))
        val U = ActorRecord("https://idp.example", "u", UUID(0, 2), UUID(0, 102))
        val V = ActorRecord("https://idp.example", "v", UUID(0, 3), UUID(0, 103))
        val MODEL = ModelStand("policy", "4", 7)
        val POLICY = AuditEvaluation("policy", "4", matchedRuleIds = emptyList())
    }
}
