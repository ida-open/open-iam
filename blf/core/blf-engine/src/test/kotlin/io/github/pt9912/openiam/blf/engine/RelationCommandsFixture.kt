package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/**
 * Die Relationsbefehle eines Prozesses aus [ObjectProcessCommands.relations] in der Transaktion eines Schritts. Die
 * Instanz trägt die Urheber [TRIGGER], [CREATOR] und [APPROVER]; die beiden letzten haben `onlyBy` `ACTIVATION`
 * desselben Pakets und sind verschiedene Personen. [persons] vergleicht Personen über `personId`. `link` führt von
 * `note` zu `person`, `owner` ebenso mit höchstens einem Ziel. Der Doppelgänger des Rechtevergleichs weist mit
 * [advantage] ab und hält Änderung und Handelnde fest.
 */
internal abstract class RelationCommandsFixture {
    protected val tenant = TenantId("t")
    protected val scope = TransactionScope.Tenant(tenant)
    protected val state = InMemoryState().apply { tenants += tenant }
    protected val unitOfWork = InMemoryUnitOfWork(state)

    protected val link = RegisteredRelation("note", RelationDefinition(LINK, "person", 0, null))
    protected val owner = RegisteredRelation("note", RelationDefinition(OWNER, "person", 0, 1))
    protected val note = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)),
        listOf(link.definition, owner.definition))
    protected val person = SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    protected val stub = StubCatalog(listOf(note, person))
    protected var activeModel: RuleStandContent? = null

    /** Ist es gesetzt, wirft `activeModel` des Katalogs diese Ausnahme. */
    protected var activeModelFailure: RuntimeException? = null
    protected val catalog = object : CatalogView by stub {
        override fun relation(relationTypeId: String) =
            listOf(link, owner).singleOrNull { it.definition.relationId == relationTypeId }

        override fun activeModel(tx: Transaction, scope: TransactionScope) =
            activeModelFailure?.let { throw it } ?: activeModel

        override fun deletionDeclarations(typeId: String) =
            DeletionDeclarations(false, if (typeId == "person") listOf(link, owner) else emptyList())
    }

    protected var model: ObjectMutationModel? = ObjectMutationModel(ModelStand("policy", "1", 1), emptySet(), setOf(LINK))
    protected var advantage = false

    /** Ist sie gesetzt, antwortet der Rechtevergleich damit, gleich welchen Wert [advantage] hat. */
    protected var rightsAnswer: RightsCheck? = null

    /** Ist sie gesetzt, endet `check` des Rechtevergleichs mit dieser Ausnahme. */
    protected var checkFailure: RuntimeException? = null
    protected val checked = mutableListOf<Pair<RightsChange, List<ActorRecord>>>()

    /** Ist es gesetzt, werfen `open` des Rechtevergleichs, die Quelle des Modells bzw. der Rechte diese Ausnahme. */
    protected var openFailure: RuntimeException? = null
    protected var modelFailure: RuntimeException? = null
    protected var rightsFailure: RuntimeException? = null
    protected val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
            openFailure?.let { throw it }
            return object : RightsChangeHandle {}
        }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            checked += change to actors
            checkFailure?.let { throw it }
            rightsAnswer?.let { return it }
            return if (advantage) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList()) else RightsCheck.Allow(setOf(0), emptyList())
        }
    }
    protected val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { tx, tenantId -> requireOwnTenant(tx, tenantId); modelFailure?.let { throw it } ?: model },
        { tx, tenantId ->
            requireOwnTenant(tx, tenantId)
            rightsFailure?.let { throw it } ?: RecalculationRights(null, emptyMap())
        },
        rightsGuard,
    ) { _, _, relations -> relations.map { false } }

    protected val relationRows = mutableMapOf<UUID, RelationInstance>()

    /**
     * Mit [insertViolation] meldet `insert` eine Verletzung mit diesem Code, mit [deleteConflict] `delete` einen
     * Versionskonflikt.
     */
    protected var insertViolation: StoreViolationCode? = null
    protected var deleteConflict = false
    /**
     * Je Eintrag der Blick einer der nächsten Lesungen auf jede gespeicherte Relation, `null` heißt nicht vorhanden;
     * ohne Eintrag sieht die Lesung den Bestand.
     */
    protected val sights = ArrayDeque<(RelationInstance) -> RelationInstance?>()
    private fun seen(rows: List<RelationInstance>) = sights.removeFirstOrNull()?.let(rows::mapNotNull) ?: rows
    protected val relationStore = object : RelationStore {
        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
            seen(listOfNotNull(relationRows[relationId]?.takeIf { it.relationTypeId == relationTypeId })).singleOrNull()

        override fun between(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID,
        ) = relationRows.values.singleOrNull {
            it.relationTypeId == relationTypeId && it.sourceId == sourceId && it.targetId == targetId
        }

        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
            requireOwnTenant(tx, tenantId)
            insertViolation?.let { throw StoreViolation(it, relationTypeId = relation.relationTypeId) }
            relationRows[relation.relationId] = relation
            InMemoryStandCauses(state).unite(tx, tenantId, StandKey.Edges("note", relation.sourceId, relation.relationTypeId), causes)
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
            causes: CauseSet,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            if (deleteConflict) return false
            val removed = relationRows.remove(relationId) ?: return false
            InMemoryStandCauses(state).unite(tx, tenantId, StandKey.Edges("note", removed.sourceId, relationTypeId), causes)
            return true
        }

        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = page(after) { it.relationTypeId == relationTypeId && it.sourceId == sourceId }

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = page(after) { it.relationTypeId == relationTypeId && it.targetId == targetId }

        private fun page(after: UUID?, matches: (RelationInstance) -> Boolean): List<RelationInstance> =
            if (after != null) emptyList()
            else seen(relationRows.values.filter(matches).sortedBy { it.relationId.toString() })

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    protected val memory = InMemoryObjects(state)

    /** Ist es gesetzt, wirft `typeOf` des Objektspeichers diese Ausnahme. */
    protected var typeOfFailure: RuntimeException? = null
    protected val objects = object : ObjectStore by memory {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
            requireOwnTenant(tx, tenantId)
            typeOfFailure?.let { throw it }
            return state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second
        }

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
            listOfNotNull(state.objects[Triple(tenantId, typeId, objectId)]).also { requireOwnTenant(tx, tenantId) }

        override fun delete(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            return state.objects.remove(Triple(tenantId, typeId, objectId)) != null
        }

        override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
            requireOwnTenant(tx, tenantId)
    }
    private val ledger = object : CommandLedger by InMemoryLedger(state) {
        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) = requireOwnTenant(tx, tenantId)
    }
    protected val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            error("Der Prozesskern hält den Rechtezähler")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    /** Die Änderungen, die der Teilnehmer nach der Wirkung erhielt. */
    protected val participated = mutableListOf<MutationChange>()

    /** Die Outbox, wie sie beim Aufruf von `applied` des Teilnehmers stand. */
    protected val outboxWhenApplied = mutableListOf<List<OutboxEntry>>()
    protected val participantContext = mutableListOf<Triple<TenantId, CauseSet, String>>()
    protected val locked = mutableListOf<MutationTargets>()
    protected val participant = object : MutationParticipant {
        override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
            requireOwnTenant(tx, tenantId)
            locked += targets
        }

        override fun rejected(tx: Transaction, tenantId: TenantId, event: AuditEventDraft): AuditEventDraft =
            event.copy(action = "MANAGED_${event.action}")

        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = error("nicht erwartet")

        override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
            requireOwnTenant(tx, tenantId)
            participated += change
            outboxWhenApplied += state.outbox.map { it.second }
            participantContext += Triple(tenantId, causes, correlationId)
        }
    }
    protected var verdict: MutationVerdict = MutationVerdict.Allow
    protected val guarded = mutableListOf<Pair<List<ActorRecord>, MutationChange>>()
    protected val guard = testGuard { _, context, change ->
        guarded += context.actors to change
        verdict
    }

    protected fun component(
        bound: ObjectMutationRights? = rights, managedType: String? = null, managedRelation: String? = null,
        validations: ObjectValidations? = null, counters: CounterStore = this.counters,
    ) = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, listOf(participant), { Instant.EPOCH }, ledger = ledger,
        counters = counters, isManagedType = { it == managedType }, guards = listOf(guard), relations = relationStore,
        relationAccess = { _, relation -> RelationPortAccess(managed = relation == managedRelation) },
        tenants = state.activeTenants(),
        rightsMutation = bound,
        standCauses = InMemoryStandCauses(state), validations = validations, versionProvenance = memory,
    )

    protected val n = seed("note", UUID(0, 3))
    protected val p = seed("person", UUID(0, 1))
    protected val q = seed("person", UUID(0, 2))

    protected fun seed(typeId: String, id: UUID): ObjectInstance =
        state.seed(ObjectInstance(tenant, id, typeId, "", 1, emptyMap()))

    protected fun relation(type: String, source: UUID, target: UUID, id: UUID) =
        RelationInstance(tenant, id, type, source, target, 1).also { relationRows[id] = it }

    protected val causes =
        CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(TRIGGER, CREATOR, APPROVER))
    protected var persons: ActorPersons? = ActorPersons { _, _, first, second ->
        first.personId != null && first.personId == second.personId
    }
    protected val decision = UUID(0, 99)

    protected fun context(with: CauseSet = causes, occurrence: Int = 0) = ProcessCommandContext(
        tenant, ProcessRef("paket", "verknuepfen", "1.2.0"), UUID(0, 50), "link", "${UUID(0, 50)}:link:$occurrence", decision,
        with, "korrelation", emptyList(),
    )

    protected fun fields(type: String, source: UUID, target: UUID, previous: UUID? = null) = buildMap {
        put("relationTypeId", TypedValue.Text(type))
        put("sourceId", TypedValue.Text(source.toString()))
        put("targetId", TypedValue.Text(target.toString()))
        previous?.let { put("previousTargetId", TypedValue.Text(it.toString())) }
    }

    protected fun run(
        commandType: String, fields: Map<String, TypedValue>, port: ObjectComponent = component(),
        with: CauseSet = causes, occurrence: Int = 0,
    ): CommandResult = unitOfWork.execute(scope) { tx ->
        val handler = port.processCommands.relations.handlers(persons).single { it.commandType == commandType }
        handler.execute(tx, context(with, occurrence), fields)
    }

    protected fun rejected(
        commandType: String, fields: Map<String, TypedValue>, port: ObjectComponent = component(),
        with: CauseSet = causes,
    ): CommandRejected {
        val rows = relationRows.toMap()
        val audit = state.audit.toList()
        val rejection = assertThrows<CommandRejected> { run(commandType, fields, port, with) }
        assertEquals(rows, relationRows, "keine Relation geändert")
        assertEquals(audit, state.audit, "kein Audit in der Transaktion des Schritts")
        return rejection
    }

    /** Ereignis eines Prozessschritts: Handelnder `system`/`process`, Paket, Entscheidung und Korrelation der Instanz. */
    protected fun assertParticipantContext() {
        val observed = participantContext.single()
        assertEquals(Triple(tenant, causes, context().correlationId), observed)
        assertEquals(listOf(observed.third), state.audit.map { it.correlationId }.distinct())
        assertTrue(state.outbox.all { (_, event) ->
            val body = io.github.pt9912.openiam.blf.model.JsonReader.read(event.body.decodeToString()) as Map<*, *>
            body["correlationId"] == observed.third && event.causes == observed.second
        })
    }

    protected fun assertProcessEvent(event: AuditEventDraft?, action: String, outcome: String, reason: String? = null) {
        checkNotNull(event)
        assertEquals(
            listOf(Actor("system", "process"), action, outcome, reason, "paket", "1.2.0", decision, "korrelation"),
            listOf(event.actor, event.action, event.outcome, event.reasonCode, event.rulePackageId,
                event.rulePackageVersion, event.decisionId, event.correlationId),
        )
    }

    companion object {
        val SEEN: (RelationInstance) -> RelationInstance? = { it }
        val UNSEEN: (RelationInstance) -> RelationInstance? = { null }
        const val CREATE = "CREATE_RELATION"
        const val DELETE = "DELETE_RELATION"
        const val REPLACE = "REPLACE_RELATION"
        const val LINK = "link"
        const val OWNER = "owner"
        val TRIGGER = ActorRecord("https://idp.example", "ausloesend", UUID(0, 1), UUID(0, 101))
        val CREATOR = ActorRecord(
            "https://idp.example", "erstellend", UUID(0, 4), UUID(0, 104), onlyBy = OnlyBy.Activation("paket"),
        )
        val APPROVER = ActorRecord(
            "https://idp.example", "freigebend", UUID(0, 5), UUID(0, 105), onlyBy = OnlyBy.Activation("paket"),
        )
    }
}
