package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Die Relationsbefehle eines Prozesses aus [ObjectProcessCommands.relations] in der Transaktion eines Schritts. Die
 * Instanz trägt die Urheber [TRIGGER], [CREATOR] und [APPROVER]; die beiden letzten haben `onlyBy` `ACTIVATION`
 * desselben Pakets und sind verschiedene Personen. [persons] vergleicht Personen über `personId`. `link` führt von
 * `note` zu `person`, `owner` ebenso mit höchstens einem Ziel. Der Doppelgänger des Rechtevergleichs weist mit
 * [advantage] ab und hält Änderung und Handelnde fest.
 */
internal class ObjectProcessRelationCommandsTest {
    private val tenant = TenantId("t")
    private val scope = TransactionScope.Tenant(tenant)
    private val state = InMemoryState().apply { tenants += tenant }
    private val unitOfWork = InMemoryUnitOfWork(state)

    private val link = RegisteredRelation("note", RelationDefinition(LINK, "person", 0, null))
    private val owner = RegisteredRelation("note", RelationDefinition(OWNER, "person", 0, 1))
    private val note = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)),
        listOf(link.definition, owner.definition))
    private val person = SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    private val stub = StubCatalog(listOf(note, person))
    private var activeModel: RuleStandContent? = null

    /** Ist es gesetzt, wirft `activeModel` des Katalogs diese Ausnahme. */
    private var activeModelFailure: RuntimeException? = null
    private val catalog = object : CatalogView by stub {
        override fun relation(relationTypeId: String) =
            listOf(link, owner).singleOrNull { it.definition.relationId == relationTypeId }

        override fun activeModel(tx: Transaction, scope: TransactionScope) =
            activeModelFailure?.let { throw it } ?: activeModel
    }

    private var model: ObjectMutationModel? = ObjectMutationModel(ModelStand("policy", "1", 1), emptySet(), setOf(LINK))
    private var advantage = false
    private val checked = mutableListOf<Pair<RightsChange, List<ActorRecord>>>()

    /** Ist es gesetzt, werfen `open` des Rechtevergleichs, die Quelle des Modells bzw. der Rechte diese Ausnahme. */
    private var openFailure: RuntimeException? = null
    private var modelFailure: RuntimeException? = null
    private var rightsFailure: RuntimeException? = null
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
            openFailure?.let { throw it }
            return object : RightsChangeHandle {}
        }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            checked += change to actors
            return if (advantage) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED) else RightsCheck.Allow(setOf(0))
        }
    }
    private val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { tx, tenantId -> requireOwnTenant(tx, tenantId); modelFailure?.let { throw it } ?: model },
        { tx, tenantId ->
            requireOwnTenant(tx, tenantId)
            rightsFailure?.let { throw it } ?: RecalculationRights(null, emptyMap())
        },
        rightsGuard,
    ) { _, _, relations -> relations.map { false } }

    private val relationRows = mutableMapOf<UUID, RelationInstance>()

    /**
     * Mit [insertViolation] meldet `insert` eine Verletzung mit diesem Code, mit [deleteConflict] `delete` einen
     * Versionskonflikt.
     */
    private var insertViolation: StoreViolationCode? = null
    private var deleteConflict = false
    private val relationStore = object : RelationStore {
        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
            relationRows[relationId]?.takeIf { it.relationTypeId == relationTypeId }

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
            if (after != null) emptyList() else relationRows.values.filter(matches).sortedBy { it.relationId }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    private val memory = InMemoryObjects(state)

    /** Ist es gesetzt, wirft `typeOf` des Objektspeichers diese Ausnahme. */
    private var typeOfFailure: RuntimeException? = null
    private val objects = object : ObjectStore by memory {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
            requireOwnTenant(tx, tenantId)
            typeOfFailure?.let { throw it }
            return state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second
        }
    }
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            error("Der Prozesskern hält den Rechtezähler")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    /** Die Änderungen, die der Teilnehmer nach der Wirkung erhielt. */
    private val participated = mutableListOf<MutationChange>()
    private val participantContext = mutableListOf<Triple<TenantId, CauseSet, String>>()
    private val locked = mutableListOf<MutationTargets>()
    private val participant = object : MutationParticipant {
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
            participantContext += Triple(tenantId, causes, correlationId)
        }
    }
    private var verdict: MutationVerdict = MutationVerdict.Allow
    private val guarded = mutableListOf<Pair<List<ActorRecord>, MutationChange>>()
    private val guard = MutationGuard { _, context, change ->
        guarded += context.actors to change
        verdict
    }

    private fun component(
        bound: ObjectMutationRights? = rights, managedType: String? = null, managedRelation: String? = null,
    ) = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, listOf(participant), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        counters = counters, isManagedType = { it == managedType }, guards = listOf(guard), relations = relationStore,
        relationAccess = { _, relation -> RelationPortAccess(managed = relation == managedRelation) },
        rightsMutation = bound,
        standCauses = InMemoryStandCauses(state),
    )

    private val n = seed("note", UUID(0, 3))
    private val p = seed("person", UUID(0, 1))
    private val q = seed("person", UUID(0, 2))

    private fun seed(typeId: String, id: UUID): ObjectInstance =
        state.seed(ObjectInstance(tenant, id, typeId, "", 1, emptyMap()))

    private fun relation(type: String, source: UUID, target: UUID, id: UUID) =
        RelationInstance(tenant, id, type, source, target, 1).also { relationRows[id] = it }

    private val causes =
        CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(TRIGGER, CREATOR, APPROVER))
    private var persons: ActorPersons? = ActorPersons { _, _, first, second ->
        first.personId != null && first.personId == second.personId
    }
    private val decision = UUID(0, 99)

    private fun context(with: CauseSet = causes, occurrence: Int = 0) = ProcessCommandContext(
        tenant, ProcessRef("paket", "verknuepfen", "1.2.0"), UUID(0, 50), "link", "${UUID(0, 50)}:link:$occurrence", decision,
        with, "korrelation",
    )

    private fun fields(type: String, source: UUID, target: UUID, previous: UUID? = null) = buildMap {
        put("relationTypeId", TypedValue.Text(type))
        put("sourceId", TypedValue.Text(source.toString()))
        put("targetId", TypedValue.Text(target.toString()))
        previous?.let { put("previousTargetId", TypedValue.Text(it.toString())) }
    }

    private fun run(
        commandType: String, fields: Map<String, TypedValue>, port: ObjectComponent = component(),
        with: CauseSet = causes, occurrence: Int = 0,
    ): CommandResult = unitOfWork.execute(scope) { tx ->
        val handler = port.processCommands.relations.handlers(persons).single { it.commandType == commandType }
        handler.execute(tx, context(with, occurrence), fields)
    }

    private fun rejected(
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
    private fun assertParticipantContext() {
        val observed = participantContext.single()
        assertEquals(Triple(tenant, causes, context().correlationId), observed)
        assertEquals(listOf(observed.third), state.audit.map { it.correlationId }.distinct())
        assertTrue(state.outbox.all { (_, event) ->
            val body = io.github.pt9912.openiam.blf.model.JsonReader.read(event.body.decodeToString()) as Map<*, *>
            body["correlationId"] == observed.third && event.causes == observed.second
        })
    }

    private fun assertProcessEvent(event: AuditEventDraft?, action: String, outcome: String, reason: String? = null) {
        checkNotNull(event)
        assertEquals(
            listOf(Actor("system", "process"), action, outcome, reason, "paket", "1.2.0", decision, "korrelation"),
            listOf(event.actor, event.action, event.outcome, event.reasonCode, event.rulePackageId,
                event.rulePackageVersion, event.decisionId, event.correlationId),
        )
    }

    /**
     * `CREATE_RELATION` legt die Relation an, übergibt dem Rechtevergleich die Beziehung im Kontext `PROCESSING` mit
     * dem auslösenden Urheber und schreibt Audit und Ereignis: Handelnder ist der Prozess, das Ereignis trägt die
     * `causes` der Instanz. Besteht sie schon, ist es `NO_EFFECT` ohne Prüfung und Audit.
     *
     * @spec SPEC-401 Nr. 1 CREATE_RELATION
     * @spec SPEC-401 Nr. 2 MutationGuard und Prüfung auf Vorteile ohne Frage an den Port
     * @spec SPEC-348 Nr. 11
     * @spec SPEC-388 Nr. 1 b) Kontext PROCESSING
     * @spec SPEC-386 Nr. 8 d) Ereignis eines Prozessbefehls mit den Ursachen der Instanz
     * @spec SPEC-402 Nr. 7 c) (3) Vollständige Ursachen der Wirkung im Träger der Kantenmenge
     */
    @Test
    fun `CREATE_RELATION wirkt mit den Urhebern der Instanz und ist bei bestehender Relation NO_EFFECT`() {
        val result = run(CREATE, fields(LINK, n.id, p.id))

        val created = relationRows.values.single()
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, created.relationId), result)
        assertEquals(listOf(LINK, n.id, p.id), listOf(created.relationTypeId, created.sourceId, created.targetId))
        val (change, actors) = checked.single()
        assertEquals(RightsCheckContext.PROCESSING, change.context)
        assertEquals(listOf(RelationRef(LINK, n.id, p.id)), change.planned.relations.map { it.relation })
        assertEquals(listOf(TRIGGER), actors)
        assertEquals(listOf(TRIGGER), guarded.single().first)
        assertEquals(listOf(RelationRef(LINK, n.id, p.id)), participated.single().addedRelations)
        val event = state.audit.single()
        assertProcessEvent(event, "RELATION_CREATE", "EXECUTED")
        assertEquals(AuditRightsChange(emptyList(), listOf(LINK)), event.rightsChange)
        assertEquals(causes, state.outbox.single().second.causes)
        assertParticipantContext()
        val stand = StandKey.Edges("note", n.id, LINK)
        val expected = causes
        assertEquals(expected, state.standCauses[tenant to stand])

        val another = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), setOf(TRIGGER.copy(principalId = "zweiter-lauf")))
        val enlarged = CauseSet.of(expected.origins + another.origins, expected.actors + another.actors,
            expected.unknown)
        assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT, created.relationId),
            run(CREATE, fields(LINK, n.id, p.id), with = another, occurrence = 1))
        assertEquals(created, relationRows.values.single())
        assertEquals(1, checked.size)
        assertEquals(1, state.audit.size)
        assertEquals(enlarged, state.standCauses[tenant to stand])
    }

    /**
     * Meldet der Relationsspeicher beim Einfügen eine Verletzung, weist `CREATE_RELATION` mit [CommandRejected]
     * `RELATION_INVALID` ohne Ereignis ab, ohne Relation und Audit; ebenso `REPLACE_RELATION` ohne bisherige Relation.
     * Unter den Sperren des Schritts tritt sie nicht auf; der Fall stellt sie mit dem Speicher-Double.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-440 Nr. 3
     */
    @Test
    fun `eine Verletzung beim Einfuegen ist RELATION_INVALID als Abweisung ohne Ereignis`() {
        insertViolation = StoreViolationCode.RELATION_INVALID
        val missing = UUID(0, 77)
        for ((commandType, previous) in listOf(CREATE to null, REPLACE to missing)) {
            val rejection = rejected(commandType, fields(LINK, n.id, p.id, previous))
            assertEquals("RELATION_INVALID", rejection.reasonCode, commandType)
            assertNull(rejection.event, commandType)
        }
    }

    /**
     * Meldet der Relationsspeicher beim Einfügen `UNIQUENESS_VIOLATED` (dieselbe `relationId` im Mandanten), weist
     * `CREATE_RELATION` mit [CommandRejected] `UNIQUENESS_VIOLATED` ohne Ereignis ab, ohne Relation und Audit. Der
     * Fall stellt die Verletzung mit dem Speicher-Double.
     *
     * @spec SPEC-401 Nr. 3 e) StoreViolation eines selbst schreibenden Handlers
     * @spec SPEC-441 Nr. 4 c)
     */
    @Test
    fun `eine doppelte relationId beim Einfuegen ist UNIQUENESS_VIOLATED als Abweisung ohne Ereignis`() {
        insertViolation = StoreViolationCode.UNIQUENESS_VIOLATED

        val rejection = rejected(CREATE, fields(LINK, n.id, p.id))

        assertEquals("UNIQUENESS_VIOLATED", rejection.reasonCode)
        assertNull(rejection.event)
    }

    /**
     * Meldet der Relationsspeicher beim Entfernen einen Versionskonflikt, weist `DELETE_RELATION` mit [CommandRejected]
     * `OBJECT_VERSION_CONFLICT` ohne Ereignis ab; die Relation bleibt, kein Audit.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-440 Nr. 3
     */
    @Test
    fun `ein Versionskonflikt beim Entfernen ist OBJECT_VERSION_CONFLICT als Abweisung ohne Ereignis`() {
        relation(LINK, n.id, p.id, UUID(0, 11))
        deleteConflict = true

        val rejection = rejected(DELETE, fields(LINK, n.id, p.id))

        assertEquals("OBJECT_VERSION_CONFLICT", rejection.reasonCode)
        assertNull(rejection.event)
    }

    /**
     * Weist der Rechtevergleich mit `OWN_ADVANTAGE_REJECTED` ab, endet `CREATE_RELATION` mit diesem Code und einem
     * Ereignis `REJECTED`; die Relation entsteht nicht. `FAILED` ohne Wiederholung hält der Prozesskern, die Auswertung
     * des Vorteils der Durchstich.
     *
     * @spec SPEC-401 Nr. 3 e) Abweisung mit Ereignis
     */
    @Test
    fun `CREATE_RELATION zu eigenen Gunsten ist OWN_ADVANTAGE_REJECTED mit Ereignis`() {
        advantage = true

        val rejection = rejected(CREATE, fields(LINK, n.id, p.id))

        assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode)
        assertProcessEvent(rejection.event, "RELATION_CREATE", "REJECTED", "OWN_ADVANTAGE_REJECTED")
        assertEquals(AuditRightsChange(emptyList(), listOf(LINK)), rejection.event?.rightsChange)
        assertEquals(RightsCheckContext.PROCESSING, checked.single().first.context)
    }

    /**
     * `DELETE_RELATION` entfernt die Relation zum genannten Ziel und übergibt den Wegfall dem Rechtevergleich; ohne sie
     * ist es `NO_EFFECT`. Weist der Rechtevergleich ab, bleibt die Relation, mit Ereignis `REJECTED`.
     *
     * @spec SPEC-401 Nr. 1 DELETE_RELATION
     * @spec SPEC-401 Nr. 3 e) Abweisung mit Ereignis
     */
    @Test
    fun `DELETE_RELATION entfernt, ist ohne Relation NO_EFFECT und bleibt zu eigenen Gunsten`() {
        val existing = relation(LINK, n.id, p.id, UUID(0, 11))
        advantage = true
        val own = rejected(DELETE, fields(LINK, n.id, p.id))
        assertEquals("OWN_ADVANTAGE_REJECTED", own.reasonCode)
        assertProcessEvent(own.event, "RELATION_DELETE", "REJECTED", "OWN_ADVANTAGE_REJECTED")

        advantage = false
        val result = run(DELETE, fields(LINK, n.id, p.id))

        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, existing.relationId), result)
        assertEquals(emptyMap<UUID, RelationInstance>(), relationRows)
        assertEquals(listOf(RelationRef(LINK, n.id, p.id)), checked.last().first.planned.relations.map { it.relation })
        assertNull(checked.last().first.planned.relations.single().after)
        assertProcessEvent(state.audit.single(), "RELATION_DELETE", "EXECUTED")
        assertParticipantContext()
        val stand = StandKey.Edges("note", n.id, LINK)
        val previous = checkNotNull(state.standCauses[tenant to stand])
        val another = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), setOf(TRIGGER.copy(principalId = "zweiter-lauf")))
        assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT), run(DELETE, fields(LINK, n.id, p.id), with = another, occurrence = 1))
        assertEquals(CauseSet.of(previous.origins + another.origins, previous.actors + another.actors, previous.unknown),
            state.standCauses[tenant to stand])
        assertTrue(relationRows.isEmpty())
        assertEquals(1, state.audit.size)
    }

    /**
     * `REPLACE_RELATION` entfernt die Relation zum bisherigen Ziel und legt die zum neuen in einer Transaktion an, auch
     * bei `max` 1; ohne bisherige legt es allein an. Besteht die neue und die bisherige nicht, ist es `NO_EFFECT`.
     * Weist der Rechtevergleich ab, bleiben beide unverändert, mit Ereignis `REJECTED`.
     *
     * @spec SPEC-401 Nr. 1 REPLACE_RELATION
     * @spec SPEC-401 Nr. 1 c)
     * @spec SPEC-401 Nr. 2 ganz oder gar nicht
     * @spec SPEC-401 Nr. 3 e) Abweisung mit Ereignis
     */
    @Test
    fun `REPLACE_RELATION wechselt, legt ohne bisherige an und ist ohne Wechsel NO_EFFECT`() {
        val previous = relation(OWNER, n.id, p.id, UUID(0, 11))
        advantage = true
        val own = rejected(REPLACE, fields(OWNER, n.id, q.id, p.id))
        assertEquals("OWN_ADVANTAGE_REJECTED", own.reasonCode)
        assertProcessEvent(own.event, "RELATION_CREATE", "REJECTED", "OWN_ADVANTAGE_REJECTED")

        advantage = false
        val replaced = run(REPLACE, fields(OWNER, n.id, q.id, p.id))

        val current = relationRows.values.single()
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, current.relationId), replaced)
        assertEquals(q.id, current.targetId)
        assertTrue(previous.relationId !in relationRows)
        assertProcessEvent(state.audit[0], "RELATION_DELETE", "EXECUTED")
        assertProcessEvent(state.audit[1], "RELATION_CREATE", "EXECUTED")
        assertParticipantContext()
        assertEquals(2, state.audit.size)
        assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT, current.relationId),
            run(REPLACE, fields(OWNER, n.id, q.id, p.id)))

        relationRows.clear()
        val created = run(REPLACE, fields(OWNER, n.id, q.id, p.id))
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, relationRows.values.single().relationId), created)
        assertEquals(listOf(OWNER, n.id, q.id), relationRows.values.single().let {
            listOf(it.relationTypeId, it.sourceId, it.targetId)
        })
    }

    /**
     * Bei der Standwahl prüft `prepare` jeden der drei Befehle bis zum Rechtevergleich und schreibt weder Relation
     * noch Ereignis noch Audit; erst `apply` des vorbereiteten Befehls schreibt. Ein vorbereitetes `NO_EFFECT` gibt
     * `apply` mit der Vereinigung des Kantenstands zurück, ohne Relation und Audit zu schreiben. Eine Abweisung
     * zu eigenen Gunsten kommt aus `prepare`.
     *
     * @spec SPEC-401 Nr. 3 b) Vorbereitung schreibt nichts, Anwenden allein für den gewählten Kandidaten
     */
    @Test
    fun `Vorbereiten der Relationsbefehle schreibt nichts, Anwenden schreibt`() {
        val previous = relation(OWNER, n.id, p.id, UUID(0, 11))
        val cases = listOf(
            CREATE to fields(LINK, n.id, p.id), DELETE to fields(OWNER, n.id, p.id),
            REPLACE to fields(OWNER, n.id, q.id, p.id),
        )
        for ((commandType, values) in cases) {
            relationRows.clear()
            relationRows[previous.relationId] = previous
            state.audit.clear()
            val rows = relationRows.toMap()
            unitOfWork.execute(scope) { tx ->
                val handler = component().processCommands.relations.handlers(persons)
                    .single { it.commandType == commandType } as ProcessCandidateCommandHandler
                val prepared = handler.prepare(tx, context(), values, emptyList())
                assertEquals(rows, relationRows, commandType)
                assertEquals(emptyList<Any>(), state.audit, commandType)
                assertEquals(emptyList<Any>(), participated, commandType)
                assertEquals(CommandResult.Outcome.APPLIED, prepared.outcome, commandType)

                assertEquals(CommandResult.Outcome.APPLIED, handler.apply(tx, prepared).outcome, commandType)
                assertTrue(rows != relationRows, commandType)
                assertTrue(state.audit.isNotEmpty(), commandType)
            }
            participated.clear()
            participantContext.clear()
        }

        relation(LINK, n.id, p.id, UUID(0, 12))
        unitOfWork.execute(scope) { tx ->
            val handler = component().processCommands.relations.handlers(persons)
                .single { it.commandType == CREATE } as ProcessCandidateCommandHandler
            val stand = StandKey.Edges("note", n.id, LINK)
            val before = InMemoryStandCauses(state).read(tx, tenant, stand)
            val another = CauseSet.of(setOf(CauseOrigin.SOURCE_RUN), setOf(TRIGGER.copy(principalId = "neuer-lauf")))
            val prepared = handler.prepare(tx, context(another, 1), fields(LINK, n.id, p.id), emptyList())
            assertEquals(CommandResult.Outcome.NO_EFFECT, prepared.outcome)
            assertEquals(before, InMemoryStandCauses(state).read(tx, tenant, stand))
            val audit = state.audit.toList()
            val relation = relationRows.toMap()
            assertEquals(CommandResult.Outcome.NO_EFFECT, handler.apply(tx, prepared).outcome)
            assertEquals(audit, state.audit)
            assertEquals(relation, relationRows)
            assertEquals(CauseSet.of(before.origins + another.origins, before.actors + another.actors, before.unknown),
                InMemoryStandCauses(state).read(tx, tenant, stand))
        }

        advantage = true
        val rows = relationRows.toMap()
        val rejection = assertThrows<CommandRejected> {
            unitOfWork.execute(scope) { tx ->
                val handler = component().processCommands.relations.handlers(persons)
                    .single { it.commandType == CREATE } as ProcessCandidateCommandHandler
                handler.prepare(tx, context(), fields(LINK, n.id, q.id), emptyList())
            }
        }
        assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode)
        assertEquals(rows, relationRows)
    }

    /**
     * `REPLACE_RELATION` mit `previousTargetId` gleich `targetId` lässt eine bestehende Relation mit Kennung und
     * Version stehen und endet mit `NO_EFFECT` und ihrer Kennung, ohne Rechtevergleich, Ereignis und Audit, auch bei
     * einer Relationsart auf einem Weg des Modells. Ohne sie legt es genau eine an.
     *
     * @spec SPEC-401 Nr. 1 d)
     */
    @Test
    fun `REPLACE_RELATION auf dasselbe Ziel ist bei bestehender Relation NO_EFFECT`() {
        val existing = relation(LINK, n.id, p.id, UUID(0, 11))

        val kept = run(REPLACE, fields(LINK, n.id, p.id, p.id))

        assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT, existing.relationId), kept)
        assertEquals(mapOf(existing.relationId to existing), relationRows)
        assertEquals(emptyList<Any>(), checked)
        assertEquals(emptyList<Any>(), state.audit)
        assertEquals(emptyList<Any>(), state.outbox)

        relationRows.clear()
        val created = run(REPLACE, fields(LINK, n.id, p.id, p.id))
        val single = relationRows.values.single()
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, single.relationId), created)
        val planned = checked.single().first.planned.relations
        assertEquals(listOf(RelationRef(LINK, n.id, p.id)), planned.map { it.relation })
    }

    /**
     * Eine verwaltete Relation und eine Relation eines verwalteten Quelltyps sind bei jedem der drei Befehle
     * `MANAGED_TYPE_WRITE_REJECTED` mit Ereignis, das die Teilnehmer ergänzen; der Rechtevergleich läuft nicht.
     *
     * @spec SPEC-401 Nr. 1 Ausschluss der vom Framework geführten Relationen
     * @spec SPEC-401 Nr. 2 verwaltete Typen und Relationen
     * @spec SPEC-123 e)
     */
    @Test
    fun `verwaltete Relation und verwalteter Quelltyp sind MANAGED_TYPE_WRITE_REJECTED`() {
        for (port in listOf(component(managedRelation = LINK), component(managedType = "note"))) {
            for (command in listOf(CREATE, DELETE, REPLACE)) {
                val rejection = rejected(command, fields(LINK, n.id, p.id, q.id), port)
                assertEquals("MANAGED_TYPE_WRITE_REJECTED", rejection.reasonCode)
                val action = if (command == DELETE) "RELATION_DELETE" else "RELATION_CREATE"
                assertProcessEvent(rejection.event, "MANAGED_$action", "REJECTED", "MANAGED_TYPE_WRITE_REJECTED")
            }
        }
        assertEquals(emptyList<Any>(), checked)
    }

    /**
     * Mit `unknown` führt allein `DELETE_RELATION` aus; die anderen Befehle sind `CAUSES_MISSING` mit Ereignis. Dass
     * ein entziehender Befehl bei einem Verbot unterbleibt, prüft dieser Fall nicht; Träger ist slice-354.
     *
     * @spec SPEC-402 Nr. 8 CAUSES_MISSING außer bei DELETE_RELATION
     */
    @Test
    fun `mit unknown wirkt allein DELETE_RELATION`() {
        val unknown =
            CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(TRIGGER), unknown = true)
        for (command in listOf(CREATE, REPLACE)) {
            val rejection = rejected(command, fields(LINK, n.id, p.id, q.id), with = unknown)
            assertEquals("CAUSES_MISSING", rejection.reasonCode)
            assertProcessEvent(rejection.event, "RELATION_CREATE", "REJECTED", "CAUSES_MISSING")
        }
        relation(LINK, n.id, p.id, UUID(0, 11))
        assertEquals(CommandResult.Outcome.APPLIED, run(DELETE, fields(LINK, n.id, p.id), with = unknown).outcome)
        assertEquals(emptyMap<UUID, RelationInstance>(), relationRows)
        assertEquals(unknown, state.outbox.single().second.causes)
    }

    /**
     * Unbekannte Relationsart und fehlende Quelle weisen mit Ereignis ab; eine Kennung außerhalb der Form, ein Ziel oder
     * eine Quelle anderen Typs und die Kardinalität ohne.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-123 e) und f)
     */
    @Test
    fun `Relationsart, Enden und Kardinalitaet weisen mit und ohne Ereignis ab`() {
        val unknownType = rejected(CREATE, fields("fremd", n.id, p.id))
        assertEquals("SCHEMA_VALIDATION_FAILED", unknownType.reasonCode)
        assertProcessEvent(unknownType.event, "RELATION_CREATE", "REJECTED", "SCHEMA_VALIDATION_FAILED")
        val missing = rejected(CREATE, fields(LINK, UUID(0, 77), p.id))
        assertEquals("OBJECT_NOT_FOUND", missing.reasonCode)
        assertProcessEvent(missing.event, "RELATION_CREATE", "REJECTED", "OBJECT_NOT_FOUND")

        relation(OWNER, n.id, p.id, UUID(0, 11))
        val withoutEvent = mapOf(
            "Form" to fields("Fremd", n.id, p.id),
            "Ziel" to fields(LINK, n.id, n.id),
            "Quelle" to fields(LINK, p.id, q.id),
            "Kardinalität" to fields(OWNER, n.id, q.id),
        )
        for ((name, invalid) in withoutEvent) {
            val rejection = rejected(CREATE, invalid)
            val expected = if (name == "Form") "SCHEMA_VALIDATION_FAILED" else "RELATION_INVALID"
            assertEquals(expected to null, rejection.reasonCode to rejection.event, name)
        }
    }

    /**
     * Ein `MutationGuard` erhält die auslösenden Urheber als Handelnde und weist mit seinem Code und Ereignis ab.
     *
     * @spec SPEC-401 Nr. 2 MutationGuard
     * @spec SPEC-348 Nr. 11
     */
    @Test
    fun `ein MutationGuard weist mit seinem Code ab`() {
        verdict = MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)

        val rejection = rejected(CREATE, fields(LINK, n.id, p.id))

        assertEquals("ACCESS_DENIED", rejection.reasonCode)
        assertProcessEvent(rejection.event, "RELATION_CREATE", "REJECTED", "ACCESS_DENIED")
        assertEquals(listOf(TRIGGER), guarded.single().first)
    }

    /**
     * Ohne gebundene Prüfung weist ein aktives Modell mit `POLICY_UNAVAILABLE` ab; ohne aktives Modell wirkt der Befehl.
     *
     * @spec SPEC-386 Nr. 5
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `ohne gebundene Pruefung weist ein aktives Modell ab`() {
        val unbound = component(bound = null)
        activeModel = RuleStandContent(RuleStand("policy", "1", "sha256:0", 1), "{}")
        val rejection = rejected(CREATE, fields(LINK, n.id, p.id), unbound)
        assertEquals("POLICY_UNAVAILABLE", rejection.reasonCode)
        assertProcessEvent(rejection.event, "RELATION_CREATE", "REJECTED", "POLICY_UNAVAILABLE")

        activeModel = null
        assertEquals(CommandResult.Outcome.APPLIED, run(CREATE, fields(LINK, n.id, p.id), unbound).outcome)
    }

    /**
     * Ohne gebundene Prüfung ist eine `RejectedModelLoad` aus dem Laden des aktiven Modells die Prüfung beim Laden: Der
     * Befehl endet mit `POLICY_UNAVAILABLE` und einem Ereignis `REJECTED` mit dem Code der Prüfung und dem Stand im
     * Übergang `LOADED`. Wirft das Lesen der Quelle dieselbe Ausnahme, eine `RejectedRulePackageLoad` oder eine
     * `BlfException`, verlässt sie den Befehl mit ihrem Code, ohne Abweisung mit Ereignis; eine
     * `IllegalArgumentException` unverändert. Keine Relation entsteht.
     *
     * @spec SPEC-386 Nr. 5 nicht auswertbares Modell
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     */
    @Test
    fun `ohne gebundene Pruefung traegt allein das Laden des Modells den Stand`() {
        val unbound = component(bound = null)
        val stand = RejectedStand("policy", "1", "sha256:0")
        activeModelFailure = RejectedModelLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        val loaded = rejected(CREATE, fields(LINK, n.id, p.id), unbound)
        activeModelFailure = null
        assertEquals("POLICY_UNAVAILABLE", loaded.reasonCode)
        val event = checkNotNull(loaded.event)
        assertEquals("REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED", event.outcome to event.reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, "1", "sha256:0"), event.ruleApproval)

        val foreign = RejectedStand("fremd", "9", "sha256:" + "1".repeat(64))
        for (failure in listOf(
            RejectedModelLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            RejectedRulePackageLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            IllegalArgumentException("Quelle unlesbar"),
        )) {
            typeOfFailure = failure
            val thrown = assertThrows<RuntimeException> { run(CREATE, fields(LINK, n.id, p.id), unbound) }
            typeOfFailure = null
            assertSame(failure, thrown, "${failure::class.simpleName}")
        }
        assertEquals(emptyMap<UUID, RelationInstance>(), relationRows)
        assertTrue(state.audit.isEmpty())
    }

    /**
     * Ein Ende in einem anderen Mandanten verhält sich wie ein nicht vorhandenes: Eine Quelle nur im Mandanten `b` ist
     * `OBJECT_NOT_FOUND` mit Ereignis, ein Ziel nur dort `RELATION_INVALID` ohne; keine Relation entsteht, und der
     * Rechtevergleich läuft nicht.
     *
     * @spec SPEC-401 Nr. 2 Enden im Mandanten der Instanz
     */
    @Test
    fun `ein Ende in einem anderen Mandanten verschafft keine Beziehung`() {
        val other = TenantId("b")
        val foreignNote = ObjectInstance(other, UUID(0, 31), "note", "", 1, emptyMap())
        val foreignPerson = ObjectInstance(other, UUID(0, 32), "person", "", 1, emptyMap())
        for (foreign in listOf(foreignNote, foreignPerson)) {
            state.objects[Triple(other, foreign.typeId, foreign.id)] = foreign
        }

        val source = rejected(CREATE, fields(LINK, foreignNote.id, p.id))
        assertEquals("OBJECT_NOT_FOUND", source.reasonCode)
        assertProcessEvent(source.event, "RELATION_CREATE", "REJECTED", "OBJECT_NOT_FOUND")
        val target = rejected(CREATE, fields(LINK, n.id, foreignPerson.id))
        assertEquals("RELATION_INVALID" to null, target.reasonCode to target.event)
        assertEquals(emptyList<Any>(), checked)
    }

    /**
     * Ein Eintrag mit `OWN_ASSIGNMENT` zählt nicht als auslösend; ein Eintrag ohne `onlyBy` derselben Person zählt
     * weiter.
     *
     * @spec SPEC-402 Nr. 9 e) OWN_ASSIGNMENT
     * @spec SPEC-402 Nr. 9 g) anderer Eintrag derselben Person hebt die Ausnahme auf
     */
    @Test
    fun `ein Eintrag mit OWN_ASSIGNMENT ist nicht ausloesend`() {
        val requester = TRIGGER.copy(principalId = "antragstellend", onlyBy = OnlyBy.OwnAssignment("anfrage"))
        assertEquals(listOf(TRIGGER), triggeringFor(requester, TRIGGER))
        assertEquals(emptyList<ActorRecord>(), triggeringFor(requester))
    }

    /**
     * Einträge mit `ACTIVATION` desselben Pakets zählen nicht, solange keine zwei von ihnen dieselbe Person sind; sind
     * es zwei, zählen alle. Ein einzelner Eintrag und ein Aufbau ohne Personenvergleich zählen.
     *
     * @spec SPEC-402 Nr. 9 e) ACTIVATION
     */
    @Test
    fun `Eintraege mit ACTIVATION zaehlen nur bei verschiedenen Personen nicht`() {
        assertBond { id -> OnlyBy.Activation(id) }
    }

    /**
     * Einträge mit `TARGET_CHANGE` derselben Zieländerung zählen nicht, solange keine zwei von ihnen dieselbe Person
     * sind; sind es zwei, zählen alle. Ein einzelner Eintrag und ein Aufbau ohne Personenvergleich zählen.
     *
     * @spec SPEC-402 Nr. 9 e) TARGET_CHANGE
     */
    @Test
    fun `Eintraege mit TARGET_CHANGE zaehlen nur bei verschiedenen Personen nicht`() {
        assertBond { id -> OnlyBy.TargetChange(id) }
    }

    private fun assertBond(bond: (String) -> OnlyBy) {
        val presenting = CREATOR.copy(onlyBy = bond("b"))
        val approving = APPROVER.copy(onlyBy = bond("b"))
        assertEquals(listOf(TRIGGER), triggeringFor(TRIGGER, presenting, approving))
        val samePerson = approving.copy(personId = presenting.personId)
        assertEquals(listOf(TRIGGER, presenting, samePerson), triggeringFor(TRIGGER, presenting, samePerson))
        assertEquals(listOf(TRIGGER, presenting), triggeringFor(TRIGGER, presenting))
        persons = null
        assertEquals(listOf(TRIGGER, presenting, approving), triggeringFor(TRIGGER, presenting, approving))
    }

    /** Die Handelnden, die `MutationGuard` und Rechtevergleich für `CREATE_RELATION` mit [actors] allein erhalten. */
    private fun triggeringFor(vararg actors: ActorRecord): List<ActorRecord> {
        relationRows.clear()
        state.standCauses.keys.removeAll { (_, stand) -> stand is StandKey.Edges }
        checked.clear()
        guarded.clear()
        run(CREATE, fields(LINK, n.id, p.id), with = CauseSet.of(setOf(CauseOrigin.COMMAND), actors.toSet()))
        assertEquals(guarded.single().first, checked.single().second)
        return checked.single().second
    }

    /**
     * Ein Befehl liest die Kantenmenge der Quelle und `$id` von Quelle und jedem Ziel: `MutationGuard`,
     * Rechtevergleich, Ereignis und Audit tragen deren Urheber mit denen des Kontexts. Bei `REPLACE_RELATION` zählt auch
     * das bisherige Ziel.
     *
     * @spec SPEC-402 Nr. 7 f) Kantenmenge, `$id` von Objekt und Ziel
     * @spec SPEC-402 Nr. 7 c) (3)
     */
    @Test
    fun `die geprueften Staende eines Relationsbefehls gehen in seine Urheber ein`() {
        val before = relation(OWNER, n.id, q.id, UUID(0, 11))
        val stands = listOf(StandKey.Edges("note", n.id, OWNER), StandKey.Position("note", n.id),
            StandKey.Position("person", p.id), StandKey.Position("person", q.id))
        val authors = stands.indices.map { ActorRecord("https://idp.example", "stand-$it") }
        val seeded = state.standCauses.toMap()
        for ((command, count) in listOf(CREATE to 3, REPLACE to 4)) {
            relationRows.clear()
            if (command == REPLACE) relationRows[before.relationId] = before
            listOf(checked, guarded, state.outbox, state.audit).forEach { it.clear() }
            state.standCauses.clear()
            state.standCauses.putAll(seeded)
            stands.zip(authors).forEach { (stand, author) ->
                state.standCauses[tenant to stand] = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(author))
            }
            val own = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(TRIGGER))

            assertEquals(CommandResult.Outcome.APPLIED,
                run(command, fields(OWNER, n.id, p.id, q.id.takeIf { command == REPLACE }), with = own).outcome, command)

            val expected = setOf(TRIGGER) + authors.take(count)
            assertEquals(expected, guarded.single().first.toSet(), command)
            assertEquals(expected, checked.single().second.toSet(), command)
            assertEquals(setOf(expected), state.outbox.map { it.second.causes.actors }.toSet(), command)
            assertTrue(state.standCauses.getValue(tenant to stands.first()).actors.containsAll(expected), command)
        }
    }

    /**
     * Trägt ein geprüfter Stand `unknown`, sind `CREATE_RELATION` und `REPLACE_RELATION` `CAUSES_MISSING` ohne Wirkung;
     * `DELETE_RELATION` wirkt, und die Kantenmenge trägt danach `unknown`.
     *
     * @spec SPEC-402 Nr. 7 i)
     * @spec SPEC-402 Nr. 8 CAUSES_MISSING außer bei DELETE_RELATION
     */
    @Test
    fun `ein gepruefter Stand mit unknown weist jeden Relationsbefehl ausser DELETE_RELATION ab`() {
        val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        val edges = StandKey.Edges("note", n.id, LINK)
        val seeded = state.standCauses.toMap() + ((tenant to edges) to SETUP_CAUSES)
        for (stand in listOf(edges, StandKey.Position("note", n.id), StandKey.Position("person", p.id))) {
            state.standCauses.clear()
            state.standCauses.putAll(seeded)
            state.standCauses[tenant to stand] = unknown
            for (command in listOf(CREATE, REPLACE)) {
                val rejection = rejected(command, fields(LINK, n.id, p.id, q.id))
                assertEquals("CAUSES_MISSING", rejection.reasonCode, "$command $stand")
                assertProcessEvent(rejection.event, "RELATION_CREATE", "REJECTED", "CAUSES_MISSING")
            }
            relation(LINK, n.id, p.id, UUID(0, 11))
            assertEquals(CommandResult.Outcome.APPLIED, run(DELETE, fields(LINK, n.id, p.id)).outcome, "$stand")
            assertEquals(true, state.standCauses.getValue(tenant to edges).unknown, "$stand")
            state.audit.clear()
        }
    }

    /**
     * Eine `RejectedModelLoad` aus `open` des Rechtevergleichs im Befehl und aus den Quellen von Modell und Rechten in
     * der Sperrwahl verlässt die Komponente unverändert und ist im Vorgang der Fangstelle vermerkt; eine aus dem Lesen
     * des Typs (`typeOf`) ist es nicht. Der Prozesskern wertet allein die vermerkte als Abweisung beim Laden.
     *
     * @spec SPEC-041 i) Ladeabweisung im Prozessschritt allein aus dem Laden
     */
    @Test
    fun `eine Ladeabweisung des Modells aus Befehl und Sperrwahl ist im Vorgang vermerkt`() {
        val port = component()
        val stand = RejectedStand("policy", "1", "sha256:0")
        val sources = listOf<Pair<String, (RuntimeException?) -> Unit>>(
            "open" to { openFailure = it }, "Modell" to { modelFailure = it }, "Rechte" to { rightsFailure = it },
            "typeOf" to { typeOfFailure = it },
        )
        for ((source, set) in sources) {
            val failure = RejectedModelLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            set(failure)
            val call: () -> Unit = if (source == "open" || source == "typeOf") {
                { run(CREATE, fields(LINK, n.id, p.id), port) }
            } else {
                {
                    unitOfWork.execute(scope) { tx ->
                        port.processCommands.relations.mode(tx, tenant, CREATE, fields(LINK, n.id, p.id))
                    }
                }
            }
            val noted = LoadRejections.within {
                val thrown = assertThrows<RejectedModelLoad>(source) { call() }
                assertSame(failure, thrown, source)
                LoadRejections.noted(thrown)
            }
            set(null)
            assertEquals(source != "typeOf", noted, source)
        }
        assertEquals(emptyMap<UUID, RelationInstance>(), relationRows)
    }

    /**
     * Die Sperrwahl eines Relationsbefehls folgt der Relationsart: `ADVANCE` auf einem Weg des Modells, sonst `SHARED`;
     * eine andere Befehlsart nennt keine.
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `die Sperrwahl folgt der Relationsart`() {
        val port = component()
        fun mode(commandType: String, type: String) = unitOfWork.execute(scope) { tx ->
            port.processCommands.relations.mode(tx, tenant, commandType, fields(type, n.id, p.id))
        }
        assertEquals(CounterMode.ADVANCE, mode(CREATE, LINK))
        assertEquals(CounterMode.ADVANCE, mode(REPLACE, LINK))
        assertEquals(CounterMode.SHARED, mode(DELETE, OWNER))
        assertNull(mode("ASSIGN_ROLE", LINK))
        model = null
        assertEquals(CounterMode.SHARED, mode(CREATE, LINK))
    }

    /**
     * Mit den Deklarationen der Objektkomponente liest ein Regelpaket die drei Relationsbefehle; ohne sie ist
     * `CREATE_RELATION` kein Befehl dieses Wegs.
     *
     * @spec SPEC-401 Nr. 3 b)
     * @spec SPEC-401 Nr. 1 a)
     */
    @Test
    fun `ein Regelpaket mit Relationsbefehlen wird mit den Deklarationen gelesen`() {
        val steps = listOf(CREATE, DELETE, REPLACE).joinToString(",") { command ->
            val previous = if (command == REPLACE) ""","previousTargetId":${uuid(q.id)}""" else ""
            """{"stepId":"${command.lowercase()}","type":"APPLY_COMMAND","commandType":"$command","fields":{
              "relationTypeId":{"op":"literal","type":"TEXT","value":"$LINK"},
              "sourceId":${uuid(n.id)},"targetId":${uuid(p.id)}$previous}}"""
        }
        val pkg = """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["note"],"rules":[],
            "processes":[{"id":"d","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},"steps":[$steps]}]}"""

        val declarations = ProcessDeclarations(ObjectProcessRelationCommands.DECLARATIONS)
        val read = RulePackageReader.read(pkg.toByteArray(), declarations)
        assertEquals("p", read.content.packageId)
        assertThrows<PackageFormatException> {
            RulePackageReader.read(pkg.toByteArray(), ProcessDeclarations(emptyList()))
        }
    }

    private fun uuid(id: UUID) = """{"op":"literal","type":"UUID","value":"$id"}"""

    private companion object {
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
