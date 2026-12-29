package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModel
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymEqualityForms
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.ACCOUNT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.texts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/**
 * Objektbefehle eines Prozesses über [ObjectPseudonymWorld]. Der Wächter weist ein geführtes Attribut aus [led] ab, wie
 * es der der Identitäten tut; die Prüfung eigener Vorteile entscheidet [advantage]. [guarded], [checked] und
 * [participated] halten fest, was Wächter, Prüfung und Teilnehmer sahen.
 */
internal class ProcessPseudonymWorld {
    val world = ObjectPseudonymWorld()
    val guarded = mutableListOf<MutationChange>()
    val checked = mutableListOf<PlannedObjectChange>()
    val participated = mutableListOf<PlannedObjectChange>()
    val led = mutableSetOf<String>()
    var advantage: (PlannedObjectChange) -> Boolean = { false }

    /** Ein Verdikt des Wächters vor dem zu [led]; ohne Ergebnis entscheidet dieser. */
    var verdict: (MutationChange) -> MutationVerdict? = { null }

    /** Code, mit dem die Prüfung eigener Vorteile ausfällt. */
    var unavailable: ErrorCode? = null

    /** Ohne Ergebnis vergleicht niemand, wie bei einem fehlenden Vergleich. */
    var compares = true
    private val forms = with(world.pseudonyms) { PseudonymEqualityForms(keys, vault, recorded) }
    private val equality = PseudonymValueEquality { tx, attribute, _, mode, stored, proposed ->
        if (compares && attribute.attributeId in led) forms.matches(tx, attribute, mode, stored, proposed) else null
    }
    private val guard = testGuard { _, _, change ->
        guarded += change
        val (before, after) = change.objects.single().let { it.before to checkNotNull(it.after) }
        val compared = change.comparedPseudonymAttributes[MutationObjectReference(after.typeId, after.id)].orEmpty()
        val changed = led.filter { before != null && before.properties[it] != after.properties[it] }
        verdict(change) ?: when {
            changed.isEmpty() -> MutationVerdict.Allow
            changed.all { it in compared } -> MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED)
            else -> MutationVerdict.Reject(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
    }
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle = object : RightsChangeHandle {}

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            val planned = change.planned.objects.single()
            checked += planned
            val code = unavailable ?: ErrorCode.OWN_ADVANTAGE_REJECTED.takeIf { advantage(planned) }
            return code?.let(RightsCheck::Reject) ?: RightsCheck.Allow(setOf(0))
        }
    }
    private val participant = object : MutationParticipant {
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

        override fun applied(
            tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String,
        ) {
            participated += change.objects
        }
    }
    val component = bind()

    /** Ohne [checking] ist keine Prüfung eigener Vorteile gebunden. */
    fun bind(checking: Boolean = true): ObjectComponent = world.fixture.bindComponent(
        listOf(participant), guards = listOf(guard), equality = equality,
        rights = ObjectMutationRights(
            RuleStands(world.fixture, ProcessDeclarations(emptyList())),
            { _, _ -> ObjectMutationModel(ModelStand("policy", "1", 1), setOf(COUNTED), emptySet()) },
            { _, _ -> RecalculationRights(null, emptyMap()) }, rightsGuard,
        ).takeIf { checking },
    )

    /** Ein Befehl mit seinen Feldern; ohne [id] ist es `CREATE_OBJECT`. */
    inner class Command(id: UUID?, vararg values: Pair<String, String>, component: ObjectComponent = this.component) {
        private val type = if (id == null) "CREATE_OBJECT" else "UPDATE_OBJECT"
        private val handler = component.processCommands.objects.handlers(null).single { it.commandType == type }
            as ProcessCandidateCommandHandler
        private val fields: Map<String, ObjectValue> = texts("typeId" to ACCOUNT) +
            texts(*values).mapKeys { "properties.${it.key}" } +
            (if (id == null) emptyMap() else texts("objectId" to id.toString()))
        private val provenance = values.map { ProcessFieldProvenance(it.first, emptyList(), emptyList(), emptyList()) }

        fun prepare(tx: Transaction): PreparedProcessCommand = handler.prepare(tx, CONTEXT, fields, provenance)

        fun apply(tx: Transaction, prepared: PreparedProcessCommand): CommandResult = handler.apply(tx, prepared)

        fun execute(tx: Transaction): CommandResult = handler.execute(tx, CONTEXT, fields)
    }

    /** Bereitet vor und schreibt in einer Transaktion; [between] läuft dazwischen. */
    fun run(command: Command, between: () -> Unit = {}): UUID = world.fixture.inTenant(TENANT) { tx ->
        val prepared = command.prepare(tx)
        between()
        val result = command.apply(tx, prepared)
        assertEquals(CommandResult.Outcome.APPLIED, result.outcome)
        checkNotNull(result.resourceId)
    }

    /** Die Abweisung aus der Vorbereitung; ihre Transaktion wird festgeschrieben, wie nach dem Rückgriff auf O. */
    fun refused(command: Command): CommandRejected {
        val before = world.effects()
        val rejection = world.fixture.inTenant(TENANT) { tx -> assertThrows<CommandRejected> { command.prepare(tx) } }
        assertEquals(before, world.effects(), rejection.reasonCode)
        return rejection
    }

    companion object {
        private val COUNTED = CalculatedAttributeRef(ACCOUNT, "nick")
        private val TRIGGER = ActorRecord("https://idp.example", "ausloesend", UUID(0, 1), UUID(0, 101))
        private val CONTEXT = ProcessCommandContext(
            TENANT, ProcessRef("paket", "pflegen", "1.2.0"), UUID(0, 50), "pflege", "${UUID(0, 50)}:pflege:0",
            UUID(0, 99), CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(TRIGGER)), "korrelation",
        )

        fun PlannedObjectChange.form(attribute: String): String? =
            (after?.properties?.get(attribute) as? PseudonymizedValue)?.form
    }
}

private fun testGuard(decide: (Transaction, WriteContext, MutationChange) -> MutationVerdict): MutationGuard =
    object : MutationGuard {
        override fun stands(tenantId: TenantId, change: MutationChange) = emptyList<StandKey>()
        override fun check(tx: Transaction, context: WriteContext, change: MutationChange) = decide(tx, context, change)
    }
