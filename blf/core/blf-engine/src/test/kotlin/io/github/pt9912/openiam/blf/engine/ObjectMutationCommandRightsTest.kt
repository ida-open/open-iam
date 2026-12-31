package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyDestruction
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Gemeinsame Objekt- und Relationsbestände mit protokollierten Sperren und Schreibzugriffen. */
internal abstract class ObjectMutationCommandFixture {
    protected val tenant = TenantId("t")
    protected val scope = TransactionScope.Tenant(tenant)
    protected val state = InMemoryState().apply { tenants += tenant }
    protected val unitOfWork = InMemoryUnitOfWork(state)
    protected val phases = mutableListOf<String>()

    private fun phase(name: String) {
        if (phases.lastOrNull() != name) phases += name
    }

    private val link = RegisteredRelation("note", RelationDefinition(LINK, "person", 0, null))
    private val peer = RegisteredRelation("note", RelationDefinition(PEER, "note", 0, null), removedWithTarget = true)
    private val owner = RegisteredRelation("note", RelationDefinition(OWNER, "person", 0, 1))
    private val note = SchemaSnapshot("note", "", listOf(
        PropertyDefinition("title", DataType.TEXT), PropertyDefinition("summary", DataType.TEXT, calculated = true),
        PropertyDefinition("mail", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
    ), listOf(link.definition, owner.definition, peer.definition))
    private val person = SchemaSnapshot("person", "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    protected val stub = StubCatalog(listOf(note, person))
    protected val catalog = object : CatalogView by stub {
        override fun relation(relationTypeId: String) =
            listOf(link, owner, peer).singleOrNull { it.definition.relationId == relationTypeId }

        override fun deletionDeclarations(typeId: String) = when (typeId) {
            "note" -> DeletionDeclarations(false, listOf(peer))
            "person" -> DeletionDeclarations(false, listOf(link))
            else -> null
        }
    }

    protected var model: ObjectMutationModel? = modelOf()
    protected val dormant = mutableSetOf<String>()
    protected var advantage = false
    protected var checkedChange: RightsChange? = null
    protected val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
            phase("Rechte öffnen")
            return object : RightsChangeHandle {}
        }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            phase("Rechte prüfen")
            checkedChange = change
            return if (advantage) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList()) else RightsCheck.Allow(setOf(0), emptyList())
        }
    }
    private val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { tx, tenant -> requireOwnTenant(tx, tenant); model },
        { tx, tenant -> requireOwnTenant(tx, tenant); RecalculationRights(null, emptyMap()) },
        rightsGuard,
    ) { tx, tenant, relations ->
        requireOwnTenant(tx, tenant)
        relations.map { it.relationTypeId in dormant }
    }

    protected val relationRows = mutableMapOf<UUID, RelationInstance>()
    private val readRelations = mutableSetOf<RelationInstance>()
    protected val relationStore = object : RelationStore {
        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
            relationRows[relationId]?.takeIf { it.relationTypeId == relationTypeId }
                .also { requireOwnTenant(tx, tenantId); phase("Lesen") }
                ?.also(readRelations::add)

        override fun between(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID,
        ) = relationRows.values.singleOrNull {
            it.relationTypeId == relationTypeId && it.sourceId == sourceId && it.targetId == targetId
        }.also { requireOwnTenant(tx, tenantId); phase("Lesen") }?.also(readRelations::add)

        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
            requireOwnTenant(tx, tenantId)
            phase("Schreiben")
            relationRows[relation.relationId] = relation
        }

        override fun delete(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
            causes: CauseSet,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            phase("Schreiben")
            return relationRows.remove(relationId) != null
        }

        override fun bySource(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
        ) = page(tx, tenantId, relationTypeId, after) { it.sourceId == sourceId }

        override fun byTarget(
            tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
        ) = page(tx, tenantId, relationTypeId, after) { it.targetId == targetId }

        private fun page(
            tx: Transaction, tenantId: TenantId, type: String, after: UUID?, end: (RelationInstance) -> Boolean,
        ): List<RelationInstance> {
            requireOwnTenant(tx, tenantId)
            phase("Lesen")
            if (after != null) return emptyList()
            return relationRows.values.filter { it.relationTypeId == type && end(it) }
                .sortedBy { it.relationId.toString() }
                .also(readRelations::addAll)
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

    /**
     * Steuert `ObjectStore.delete` des Doubles: `deleteGranted` falsch ist ein Löschen gegen eine andere Version
     * (`false`, `SPEC-441` Nr. 4 b)), `deleteFailure` ist die Verletzung des Speichers (`SPEC-441` Nr. 4 c)).
     */
    protected var deleteGranted = true
    protected var deleteFailure: RuntimeException? = null
    protected val memory = InMemoryObjects(state)
    protected val objects = object : ObjectStore by memory {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
            requireOwnTenant(tx, tenantId)
            phase("Lesen")
            return state.objects.keys.singleOrNull { it.first == tenantId && it.third == objectId }?.second
        }

        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            memory.find(tx, tenantId, typeId, objectId, forUpdate).also { phase("Lesen") }

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
            listOfNotNull(state.objects[Triple(tenantId, typeId, objectId)]).also { requireOwnTenant(tx, tenantId) }

        override fun delete(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
        ): Boolean {
            requireOwnTenant(tx, tenantId)
            phase("Schreiben")
            deleteFailure?.let { throw it }
            if (!deleteGranted) return false
            return state.objects.remove(Triple(tenantId, typeId, objectId)) != null
        }

        override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
            requireOwnTenant(tx, tenantId)
            requireOwnTenant(tx, entry.tenantId)
            deletions += entry
        }
    }

    protected val base = PermissionAuthorization(state)
    protected val authorization: AuthorizationStep = object : AuthorizationStep by base, MutationAuthorizationStep {
        override fun beginMutation(tx: Transaction, context: SecurityContext): Caller {
            phase("Mandant")
            return base.resolve(tx, context, LockMode.SHARED)
        }

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
            phase("Principal")
            return MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
        }
    }
    protected val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?):
            Long {
            requireOwnTenant(tx, tenantId)
            assertEquals(CounterKey.Rights, counter)
            phase("Rechtezähler $mode")
            return 0
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }
    protected val participated = mutableListOf<MutationChange>()

    /** Operation und genannter Mandant jedes Aufrufs eines Teilnehmers, in der Reihenfolge der Aufrufe. */
    protected val participantTenants = mutableListOf<Pair<String, TenantId>>()

    /** Die Einträge des Löschprotokolls, die der Speicher bekam. */
    protected val deletions = mutableListOf<DeletionEntry>()

    /** Ein Objektbefehl schreibt über `apply` mit; ohne ihn ruft keine Operation `apply`. */
    protected var objectCommands = false
    protected val participant = object : MutationParticipant {
        override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
            requireOwnTenant(tx, tenantId)
            participantTenants += "lock" to tenantId
            phase("Teilnehmersperre")
        }

        override fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) {
            requireOwnTenant(tx, tenantId)
            participantTenants += "lockBeforeObjects" to tenantId
        }

        override fun rejected(tx: Transaction, tenantId: TenantId, event: AuditEventDraft): AuditEventDraft {
            requireOwnTenant(tx, tenantId)
            participantTenants += "rejected" to tenantId
            return event
        }

        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            requireOwnTenant(tx, tenantId)
            check(objectCommands) { "nicht erwartet" }
            phase("Mitschreiben")
        }

        override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
            requireOwnTenant(tx, tenantId)
            participantTenants += "applied" to tenantId
            phase("Mitschreiben")
            participated += change
        }
    }
    protected var permit = true

    /** Die Änderungen, die der Guard vor der Wirkung zur Prüfung bekam (`SPEC-366` Nr. 1 a)). */
    protected val guarded = mutableListOf<GuardObservation>()
    protected val guard = testGuard { _, _, change ->
        guarded += GuardObservation(change, base.questions.toList(), readRelations.toSet())
        phase("MutationGuard")
        if (permit) MutationVerdict.Allow else MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)
    }
    protected val ledger = object : CommandLedger by InMemoryLedger(state) {
        override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) =
            requireOwnTenant(tx, tenantId)
    }
    /** [SUMMARY_RULE] liest `name` über [OWNER]; ohne aktiven Regelstand plant der Scheduler keinen Auftrag. */
    private val scheduler = RecalculationScheduler(
        RuleStands(catalog, ProcessDeclarations(emptyList())), InMemoryJobs(state), { Instant.EPOCH },
        relations = relationStore,
    )
    /** Schlüsselverwahrung mit einem aktiven MAC-Schlüssel, die der Befehlsdigest geschützter Attribute braucht. */
    private val keys = object : PseudonymKeyProvider {
        override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose) = "key-1"
        override fun keyState(tenantId: TenantId, keyId: String) =
            PseudonymKeyState(keyId, KeyPurpose.MAC, 256, Instant.EPOCH)

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray) = ByteArray(32)
        override fun keys(tenantId: TenantId): List<PseudonymKeyState> = error("nicht gebraucht")
        override fun seal(tenantId: TenantId, keyId: String, plaintext: ByteArray, aad: ByteArray) = error("nicht gebraucht")
        override fun open(tenantId: TenantId, keyId: String, sealed: ByteArray, aad: ByteArray) = error("nicht gebraucht")
        override fun randomBytes(n: Int) = error("nicht gebraucht")
        override fun destroyKeys(tenantId: TenantId): KeyDestruction = error("nicht gebraucht")
    }

    protected fun component(
        recalculation: RecalculationScheduler? = null, managedType: String? = null, managedRelation: String? = null,
    ) = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), authorization, InMemoryAudit(state), catalog,
        listOf(participant), { Instant.EPOCH }, recalculation = recalculation, ledger = ledger, counters = counters,
        isManagedType = { it == managedType }, guards = listOf(guard), relations = relationStore,
        relationAccess = { _, relation -> RelationPortAccess(managed = relation == managedRelation) },
        tenants = state.activeTenants(),
        rightsMutation = rights, versionProvenance = memory, pseudonymEquality = PseudonymValueEquality { tx, attribute, _, _, _, _ ->
            requireOwnTenant(tx, attribute.tenantId)
            true
        },
        pseudonymKeys = keys,
        standCauses = InMemoryStandCauses(state),
    )
    protected val port = component()

    /** Wie [port], mit [scheduler]; allein die Fälle zu Auftrag und Anlegen fahren ihn. */
    protected val scheduling = component(scheduler)
    protected val writer = EngineObjectWriter(
        objects, catalog, OutboxEventWriter(InMemoryOutbox(state)), { Instant.EPOCH }, UUID::randomUUID, null,
        rights = rights, versionProvenance = memory,
    )
    protected val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.read", "object.delete", "relation.create", "relation.delete"),
        authenticatedAt = Instant.EPOCH, correlationId = UUID.randomUUID().toString(),
    )

    protected val p = seed("person", UUID(0, 1), mapOf("name" to TypedValue.Text("P")))
    protected val q = seed("person", UUID(0, 2), mapOf("name" to TypedValue.Text("Q")))
    protected val n = seed("note", UUID(0, 3), mapOf("title" to TypedValue.Text("N")))
    protected val m = seed("note", UUID(0, 4), mapOf("title" to TypedValue.Text("M")))
    protected val linked = relation(LINK, n.id, p.id, UUID(0, 11))
    private val peered = relation(PEER, m.id, n.id, UUID(0, 12))

    private fun seed(typeId: String, id: UUID, values: Map<String, TypedValue>): ObjectInstance =
        ObjectInstance(tenant, id, typeId, "", 1, values).also { state.objects[Triple(tenant, typeId, id)] = it }

    private fun relation(type: String, source: UUID, target: UUID, id: UUID) =
        RelationInstance(tenant, id, type, source, target, 1).also { relationRows[id] = it }

    protected val creator = caller.copy(permissions = caller.permissions + "object.create")
}

/**
 * `delete`, `createRelation` und `deleteRelation` mit gebundener Rechteprüfung. Die Doubles protokollieren
 * die Aufrufe von Sperren, Wächtern und Speicher. Weitere Fälle lesen das Delta und die Aufträge
 * bei `create` und `update` mit eingebetteten Relationen.
 */
internal class ObjectMutationCommandRightsTest : ObjectMutationCommandFixture() {
    private fun mode(prepare: (Transaction) -> ObjectMutationRights.Prepared?): CounterMode =
        unitOfWork.execute(scope) { tx -> checkNotNull(prepare(tx)).mode }

    private fun deletion(typeId: String) = mode { writer.prepareDeletion(it, tenant, typeId) }

    private fun relationChange(relationTypeId: String) = mode { writer.prepareRelation(it, tenant, relationTypeId) }

    /**
     * Eine Relation aus einem Modellweg oder aktiven Regelleseweg wählt den erhöhenden Modus.
     *
     * @spec SPEC-386 Nr. 6 Sperrwahl des Relationsbefehls aus Modell und aktivem Regelstand
     */
    @Test
    fun `eine Relation eines Wegs oder Lesewegs macht den Relationsbefehl zum erhöhenden`() {
        assertEquals(CounterMode.SHARED, relationChange(LINK))
        model = modelOf(relations = setOf(LINK))
        assertEquals(CounterMode.ADVANCE, relationChange(LINK))
        assertEquals(CounterMode.SHARED, relationChange(PEER))

        model = modelOf(attributes = setOf(CalculatedAttributeRef("note", "summary")))
        assertEquals(CounterMode.SHARED, relationChange(OWNER))
        stub.activate(tenant, SUMMARY_RULE)
        assertEquals(CounterMode.ADVANCE, relationChange(OWNER))
        assertEquals(CounterMode.SHARED, relationChange(LINK))
    }

    /**
     * Die Sperrwahl beim Löschen liest relevante Attribute und beide Richtungen der Relationsdeklarationen.
     * `link` geht von `note` aus und endet an `person`. Eingehend an `note` ist `peer`.
     *
     * @spec SPEC-386 Nr. 6 Sperrwahl beim Löschen aus relevanten Attributen und Relationsdeklarationen
     */
    @Test
    fun `Löschen ist erhöhend mit rechterelevantem Attribut oder deklarierter rechterelevanter Relationsart`() {
        assertEquals(CounterMode.SHARED, deletion("note"))
        assertEquals(CounterMode.SHARED, deletion("person"))
        model = modelOf(attributes = setOf(CalculatedAttributeRef("note", "title")))
        assertEquals(CounterMode.ADVANCE, deletion("note"))
        assertEquals(CounterMode.SHARED, deletion("person"))
        model = modelOf(relations = setOf(LINK))
        assertEquals(CounterMode.ADVANCE, deletion("note"))
        assertEquals(CounterMode.ADVANCE, deletion("person"))
        model = modelOf(relations = setOf(PEER))
        assertEquals(CounterMode.ADVANCE, deletion("note"))
        assertEquals(CounterMode.SHARED, deletion("person"))
    }

    /** Rot ohne die Prüfung des Mandantenbereichs der Lesetransaktion. */
    @Test
    fun `die Sperrwahl liest allein im Bereich des Mandanten`() {
        for (prepare in listOf<(Transaction) -> Any?>(
            { writer.prepareDeletion(it, tenant, "note") }, { writer.prepareRelation(it, tenant, LINK) },
        )) {
            assertThrows<ScopeViolation> { unitOfWork.execute(TransactionScope.Installation) { prepare(it) } }
        }
    }

    private val opening = listOf("Rechtezähler ADVANCE", "Mandant", "Teilnehmersperre", "Principal", "Rechte öffnen")

    /** Erwarteter geteilter Rechtezähler nach der fachlichen Abweisung (SPEC-442 Nr. 1 c)). */
    private val auditTransaction = listOf("Rechtezähler SHARED")

    private val writing = listOf("Lesen", "MutationGuard", "Rechte prüfen", "Schreiben", "Mitschreiben")

    private fun deleteNote(expectedVersion: Long = 1) =
        port.delete(caller, ObjectDeletion("delete", "note", n.id, expectedVersion))

    private fun createLink(target: UUID = q.id) =
        port.createRelation(caller, RelationCreation("create", LINK, n.id, target))

    private fun deleteLink(expectedVersion: Long = 1) =
        port.deleteRelation(caller, RelationDeletion("remove", LINK, linked.relationId, expectedVersion))

    private val operations = listOf<Pair<String, () -> Any>>(
        "delete" to { deleteNote() }, "createRelation" to { createLink() }, "deleteRelation" to { deleteLink() },
    )

    private fun prepared() {
        model = modelOf(relations = setOf(LINK))
        phases.clear()
    }

    /**
     * Die protokollierten Phasen zeigen die Rechteöffnung vor dem ersten Lesen und die Prüfung nach `MutationGuard`.
     * Schreiben und Mitschreiben folgen auf die Prüfung.
     *
     * @spec SPEC-386 Nr. 6 Vorbereiteter erhöhender Rechtezähler vor Mandant und Teilnehmer
     * @spec SPEC-440 Nr. 5 a), d), i), k) und l) Phasenfolge bei delete, createRelation und deleteRelation
     */
    @Test
    fun `zulässige Operationen öffnen vor dem Lesen und prüfen nach MutationGuard und vor dem Schreiben`() {
        for ((name, operation) in operations) {
            val saved = state.snapshot()
            val rows = relationRows.toMap()
            prepared()
            operation()
            assertEquals(opening + writing, phases, name)
            state.restore(saved)
            relationRows.clear()
            relationRows.putAll(rows)
        }
    }

    /**
     * Die veraltete Version beendet den Aufruf nach dem Lesen. Die Rechteprüfung unterbleibt.
     *
     * @spec SPEC-440 Nr. 5 d), g) und k) Versionsabweisung vor der Rechteprüfung
     */
    @Test
    fun `veraltete Version endet vor der Rechteprüfung`() {
        advantage = true
        for (operation in listOf({ deleteNote(expectedVersion = 2) }, { deleteLink(expectedVersion = 2) })) {
            prepared()
            val failure = assertThrows<BlfException> { operation() }
            assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
            assertEquals(opening + "Lesen", phases)
        }
    }

    /**
     * Nach der Abweisung des `MutationGuard` folgt im Protokoll die geteilte Rechtezählersperre.
     *
     * @spec SPEC-440 Nr. 5 d), i) und k) Abweisung des MutationGuard vor der Rechteprüfung
     * @spec SPEC-442 Nr. 1 c) Geteilter Rechtezähler nach Abweisung
     */
    @Test
    fun `Abweisung des MutationGuard endet vor der Rechteprüfung`() {
        advantage = true
        permit = false
        for ((name, operation) in operations) {
            prepared()
            val failure = assertThrows<BlfException>(name) { operation() }
            assertEquals(ErrorCode.ACCESS_DENIED, failure.code, name)
            assertEquals(opening + listOf("Lesen", "MutationGuard") + auditTransaction, phases, name)
        }
    }

    /**
     * Bei der Abweisung bleiben Objekte, Relationen, Outbox und Befehlsaufzeichnung unverändert.
     * Das letzte Audit-Ereignis trägt den Abweisungsgrund und `rightsChange`.
     *
     * @spec SPEC-386 Nr. 2 und Nr. 5 Vorteileabweisung mit rightsChange
     * @spec SPEC-440 Nr. 5 i), k) und l) Abweisung nach MutationGuard vor Schreiben
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Vergleichsbestände, geteilte Sperre und Auditgrund
     */
    @Test
    fun `Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit`() {
        advantage = true
        for ((name, operation) in operations) {
            prepared()
            val objectsBefore = state.objects.toMap()
            val relationsBefore = relationRows.toMap()
            val outboxBefore = state.outbox.toList()
            val commandsBefore = state.commands.toMap()
            val failure = assertThrows<BlfException>(name) { operation() }
            assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code, name)
            assertEquals(opening + listOf("Lesen", "MutationGuard", "Rechte prüfen") + auditTransaction, phases, name)
            assertEquals(objectsBefore, state.objects, name)
            assertEquals(relationsBefore, relationRows, name)
            assertEquals(outboxBefore, state.outbox, name)
            assertEquals(commandsBefore, state.commands, name)
            assertTrue(participated.isEmpty(), name)
            val audit = state.audit.last()
            assertEquals(listOf("REJECTED", "OWN_ADVANTAGE_REJECTED"), listOf(audit.outcome, audit.reasonCode), name)
            assertEquals(AuditRightsChange(emptyList(), listOf(LINK)), audit.rightsChange, name)
        }
    }

    /**
     * Dieselbe `commandId` liefert das erste Ergebnis. Rechteprüfung, Schreiben und Mitschreiben laufen einmal.
     *
     * @spec SPEC-440 Nr. 5 c) Wiederholung liefert Aufzeichnung ohne erneute Wirkung
     */
    @Test
    fun `Wiederholung liefert das aufgezeichnete Ergebnis ohne erneute Prüfung und Wirkung`() {
        val ordered = listOf("createRelation", "deleteRelation", "delete")
            .map { name -> operations.first { it.first == name } }
        for ((name, operation) in ordered) {
            prepared()
            val first = operation()
            val objectsBefore = state.objects.toMap()
            val relationsBefore = relationRows.toMap()
            val audit = state.audit.size
            val outbox = state.outbox.size
            val applied = participated.size
            assertTrue("Rechte prüfen" in phases && "Schreiben" in phases, name)
            phases.clear()
            assertEquals(first, operation(), name)
            val effects = setOf("Rechte prüfen", "Schreiben", "Mitschreiben")
            assertEquals(emptyList<String>(), phases.filter { it in effects }, name)
            assertEquals(objectsBefore, state.objects, name)
            assertEquals(relationsBefore, relationRows, name)
            assertEquals(audit, state.audit.size, name)
            assertEquals(outbox, state.outbox.size, name)
            assertEquals(applied, participated.size, name)
        }
    }

    /**
     * Das Audit des abgewiesenen Löschens nennt das rechtewirksame Attribut im Feld `rightsChange`.
     *
     * @spec SPEC-386 Nr. 2 Kennung des relevanten Attributs im Audit
     */
    @Test
    fun `Abweisung des Löschens nennt die rechterelevanten Attribute des Objekts`() {
        prepared()
        model = modelOf(attributes = setOf(CalculatedAttributeRef("note", "title")))
        advantage = true
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, assertThrows<BlfException> { deleteNote() }.code)
        assertEquals(AuditRightsChange(listOf("title"), emptyList()), state.audit.last().rightsChange)
    }

    /**
     * Lehnt der Speicher das Löschen wegen der Version ab, meldet der Objektport `OBJECT_VERSION_CONFLICT`.
     * Objekt, Ereignisse und Befehlsaufzeichnung behalten ihren Stand.
     *
     * @spec SPEC-440 Nr. 3 OBJECT_VERSION_CONFLICT beim abgewiesenen Löschen
     */
    @Test
    fun `ein verlorenes Loeschen der Objektzeile ist OBJECT_VERSION_CONFLICT ohne Wirkung`() {
        prepared()
        deleteGranted = false
        val objectsBefore = state.objects.toMap()
        val outboxBefore = state.outbox.toList()
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, assertThrows<BlfException> { deleteNote() }.code)
        assertEquals(objectsBefore, state.objects)
        assertEquals(outboxBefore, state.outbox)
        assertEquals(emptyMap<Any, Any>(), state.commands)
    }

    /**
     * Der Objektport übersetzt die vom Speicher gemeldete Verletzung `OBJECT_REFERENCED` in seinen Fehlercode.
     * Das Objekt bleibt vorhanden.
     *
     * @spec SPEC-440 Nr. 3 OBJECT_REFERENCED aus der abgewiesenen Speicheroperation
     */
    @Test
    fun `eine Verletzung OBJECT_REFERENCED beim Loeschen der Objektzeile ist OBJECT_REFERENCED`() {
        prepared()
        deleteFailure = StoreViolation(StoreViolationCode.OBJECT_REFERENCED, "note")
        assertEquals(ErrorCode.OBJECT_REFERENCED, assertThrows<BlfException> { deleteNote() }.code)
        assertTrue(Triple(tenant, "note", n.id) in state.objects)
    }

    @Test
    fun `ohne gebundene Prüfung weist ein aktives Modell die drei Operationen ab`() {
        val withModel = object : CatalogView by catalog {
            override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent {
                if (scope != tx.scope) throw ScopeViolation()
                return RuleStandContent(RuleStand("policy", "1", "sha256:0", 1), "{}")
            }
        }
        val neutral = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), authorization, InMemoryAudit(state),
            withModel, listOf(participant), { Instant.EPOCH }, ledger = ledger, counters = counters,
            guards = listOf(guard), relations = relationStore,
            standCauses = InMemoryStandCauses(state),
        )
        val calls = listOf<() -> Any>(
            { neutral.delete(caller, ObjectDeletion("delete", "note", n.id, 1)) },
            { neutral.createRelation(caller, RelationCreation("create", LINK, n.id, q.id)) },
            { neutral.deleteRelation(caller, RelationDeletion("remove", LINK, linked.relationId, 1)) },
        )
        for (call in calls) {
            val objectsBefore = state.objects.toMap()
            val relationsBefore = relationRows.toMap()
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { call() }.code)
            assertEquals(objectsBefore, state.objects)
            assertEquals(relationsBefore, relationRows)
            assertEquals("REJECTED", state.audit.last().outcome)
        }
    }

    /**
     * Scheitert das Laden des aktiven Modells, weist die Operation mit `POLICY_UNAVAILABLE` ab, ohne zu schreiben. Das
     * Audit trägt `RULE_PACKAGE_CHANGE` mit `REJECTED`, dem Code des Ladefehlers als `reasonCode`, dem Stand mit
     * Übergang `LOADED` ohne Unterzeichner, dem Handelnden `system`/`catalog` und der Korrelationskennung des Aufrufs.
     *
     * @spec SPEC-041 i)
     */
    @Test
    fun `ein abgewiesenes Laden des Modells weist die Operation ab und steht im Audit`() {
        val failing = object : CatalogView by catalog {
            override fun activeModel(tx: Transaction, scope: TransactionScope): RuleStandContent {
                if (scope != tx.scope) throw ScopeViolation()
                throw RejectedModelLoad(RejectedStand("policy", "1", "sha256:0"), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            }
        }
        val neutral = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), authorization, InMemoryAudit(state),
            failing, listOf(participant), { Instant.EPOCH }, ledger = ledger, counters = counters,
            guards = listOf(guard), relations = relationStore,
            standCauses = InMemoryStandCauses(state),
        )
        val objectsBefore = state.objects.toMap()
        assertEquals(
            ErrorCode.POLICY_UNAVAILABLE,
            assertThrows<BlfException> { neutral.delete(caller, ObjectDeletion("delete", "note", n.id, 1)) }.code,
        )
        assertEquals(objectsBefore, state.objects)
        val event = state.audit.last()
        assertEquals("RULE_PACKAGE_CHANGE", event.action)
        assertEquals("REJECTED", event.outcome)
        assertEquals("RULE_PACKAGE_INTEGRITY_FAILED", event.reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, "1", "sha256:0"), event.ruleApproval)
        assertEquals(Actor("system", "catalog"), event.actor)
        assertEquals(caller.correlationId, event.correlationId)
    }

    /**
     * Der Guard erhält das Objekt und beide entfernten Relationen mit Vorherbild. Die Löschung entfernt sie.
     * `checked` ist für jeden vorhandenen Urheber der geschriebenen Outbox-Zeilen gesetzt.
     *
     * @spec SPEC-440 Nr. 5 k) und l) Geprüftes Löschdelta und geschriebene Wirkung
     */
    @Test
    fun `Löschen prüft das Objekt und alle entfernten Relationen und schreibt mit geprüftem Kontext`() {
        prepared()
        dormant += PEER
        val result = deleteNote()
        assertEquals(2L, result.version)
        assertEquals(PlannedChange(
            listOf(PlannedObjectChange(n, null, emptyMap())),
            listOf(
                PlannedRelationChange(RelationRef(PEER, m.id, n.id), RelationState(true), null),
                PlannedRelationChange(RelationRef(LINK, n.id, p.id), RelationState(false), null),
            ),
        ), checkNotNull(checkedChange).planned)
        assertNull(state.objects[Triple(tenant, "note", n.id)])
        assertTrue(relationRows.isEmpty())
        assertWrittenChecked(state, LINK, 3)
    }

    /**
     * Die Löschung nennt jedem Teilnehmer bei der Sperre, der Sperre vor den Objekten und dem Mitschreiben den
     * Mandanten des Aufrufs.
     *
     * @spec SPEC-300 Nr. 2 b)
     */
    @Test
    fun `die Löschung nennt den Teilnehmern den Mandanten des Aufrufs`() {
        prepared()
        deleteNote()
        assertEquals(setOf("lock", "lockBeforeObjects", "applied"), participantTenants.map { it.first }.toSet())
        assertEquals(setOf(tenant), participantTenants.map { it.second }.toSet())
    }

    /**
     * Die Löschung trägt den Mandanten des Aufrufs in den Eintrag des Löschprotokolls, den sie dem Speicher gibt.
     *
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `die Löschung trägt den Mandanten des Aufrufs in das Löschprotokoll`() {
        prepared()
        deleteNote()
        assertEquals(listOf(tenant), deletions.map { it.tenantId })
    }

    /**
     * Die Abweisung eines verwalteten Typs nennt dem Teilnehmer der Abweisung den Mandanten des Aufrufs.
     *
     * @spec SPEC-300 Nr. 2 b)
     */
    @Test
    fun `die Abweisung eines verwalteten Typs nennt dem Teilnehmer den Mandanten des Aufrufs`() {
        assertManagedRejected("Typ") {
            component(managedType = "note").delete(caller, ObjectDeletion("delete-managed", "note", n.id, 1))
        }
        assertEquals(listOf("rejected" to tenant), participantTenants.filter { it.first == "rejected" })
    }

    /**
     * Die Vorteileprüfung erhält die neue Relation mit abwesendem Vorherbild. Die Relation wird gespeichert.
     * `checked` ist für jeden vorhandenen Urheber der Outbox-Zeile gesetzt.
     *
     * @spec SPEC-440 Nr. 5 k) und l) Neue Relation im Prüfdelta und im Speicher
     */
    @Test
    fun `Anlegen einer Relation prüft die neue Relation und schreibt mit geprüftem Kontext`() {
        prepared()
        val result = createLink()
        assertEquals(
            PlannedChange(emptyList(), listOf(
                PlannedRelationChange(RelationRef(LINK, n.id, q.id), null, RelationState(false)),
            )),
            checkNotNull(checkedChange).planned,
        )
        assertEquals(RelationInstance(tenant, result.relationId, LINK, n.id, q.id, 1), relationRows[result.relationId])
        assertWrittenChecked(state, LINK, 1)
    }

    /**
     * Das Delta enthält die Relation mit ihrem bisherigen Ruhenszustand und abwesendem Nachherbild.
     * Die gespeicherte Relation entfällt. `checked` ist für jeden vorhandenen Urheber der Outbox-Zeile gesetzt.
     *
     * @spec SPEC-440 Nr. 5 k) und l) Entfernte Relation mit Vorherbild im Prüfdelta
     */
    @Test
    fun `Entfernen einer Relation prüft die entfernte Relation mit Ruhenszustand`() {
        prepared()
        dormant += LINK
        assertEquals(2L, deleteLink().version)
        assertEquals(
            PlannedChange(emptyList(), listOf(
                PlannedRelationChange(RelationRef(LINK, n.id, p.id), RelationState(true), null),
            )),
            checkNotNull(checkedChange).planned,
        )
        assertNull(relationRows[linked.relationId])
        assertWrittenChecked(state, LINK, 1)
    }

    /**
     * `update` gibt der Vorteileprüfung die bisherige und die neue Relation, einschließlich Ruhenszustand.
     * `create` gibt ihr die Relation des neu angelegten Objekts.
     *
     * @spec SPEC-440 Nr. 5 k) Eingebettete Relationsänderungen im Delta der Vorteileprüfung
     */
    @Test
    fun `Objektbefehl gibt eingebettete Relationen an den Guard`() {
        prepared()
        objectCommands = true
        val writer = caller.copy(permissions = caller.permissions + setOf("object.create", "object.update"))
        port.update(writer, ObjectUpdate("update", "note", n.id, 1, mapOf("title" to TypedValue.Text("N2")),
            addRelations = listOf(RelationAddition(LINK, q.id)),
            removeRelations = listOf(RelationToRemove(LINK, linked.relationId, 1))))
        val updated = checkNotNull(checkedChange).planned
        assertEquals(n, updated.objects.single().before)
        assertEquals(listOf(
            PlannedRelationChange(RelationRef(LINK, n.id, p.id), RelationState(false), null),
            PlannedRelationChange(RelationRef(LINK, n.id, q.id), null, RelationState(false)),
        ), updated.relations)
        checkedChange = null
        val created = port.create(writer, ObjectCreation("create-note", "note", mapOf("title" to TypedValue.Text("C")),
            relations = listOf(RelationAddition(LINK, p.id))))
        val planned = checkNotNull(checkedChange).planned
        assertNull(planned.objects.single().before)
        assertEquals(created.objectId, planned.objects.single().after?.id)
        val relation = PlannedRelationChange(RelationRef(LINK, created.objectId, p.id), null, RelationState(false))
        assertEquals(listOf(relation), planned.relations)
    }

    /**
     * Die Aktualisierung mit eingebetteten Relationen übergibt dem Guard die Kennung des verglichenen Attributs
     * am betroffenen Objekt. Bei alleiniger Änderung des Titels ist die Vergleichsinformation leer.
     */
    @Test
    fun `eine Aktualisierung mit Relationen gibt die verglichenen Pseudonyme an den Guard`() {
        prepared()
        objectCommands = true
        val stored = ObjectInstance(
            tenant, UUID(0, 5), "note", "", 1, mapOf("title" to TypedValue.Text("T"), "mail" to PseudonymizedValue("D1.k1.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")),
        ).also { state.objects[Triple(tenant, "note", it.id)] = it }
        val writer = caller.copy(permissions = caller.permissions + "object.update")
        port.update(writer, ObjectUpdate("u-mail", "note", stored.id, 1, mapOf("mail" to TypedValue.Text("ada@example.org")),
            addRelations = listOf(RelationAddition(LINK, q.id))))
        val reference = MutationObjectReference("note", stored.id)
        assertEquals(mapOf(reference to setOf("mail")), guarded.single().change.comparedPseudonymAttributes)
        guarded.clear()
        port.update(writer, ObjectUpdate("u-title", "note", stored.id, 2, mapOf("title" to TypedValue.Text("U")),
            addRelations = listOf(RelationAddition(LINK, p.id))))
        assertEquals(emptyMap<MutationObjectReference, Set<String>>(), guarded.single().change.comparedPseudonymAttributes)
    }

    /**
     * Der vorbereitete erhöhende Rechtezähler steht vor dem Mandantensatz und der Teilnehmersperre.
     * Teilnehmersperre und Rechteöffnung gehen dem ersten Lesen voraus. Am MutationGuard sind die Fragen
     * autorisiert und die bestehende Relation gelesen. Kennung, Version und Fachstand bleiben erhalten
     * und der Vorteilscheck erhält keine Änderung.
     *
     * @spec SPEC-341 Nr. 1 c) Teilnehmersperre vor erstem Lesen
     * @spec SPEC-386 Nr. 6 Erhöhender Rechtezähler vor Mandantensatz und Teilnehmersperre
     * @spec SPEC-388 Nr. 1 a) Öffnung nach Rechtezähler und vor erstem Lesen
     * @spec SPEC-440 Nr. 2 e) und Nr. 5 a), d), e), h), i) und k)
     */
    @Test
    fun `eine bestehende Relation anzulegen prüft nicht`() {
        prepared()
        advantage = true
        val before = state.snapshot()
        val relationsBefore = relationRows.toMap()
        val stand = StandKey.Edges("note", n.id, LINK)
        val prior = unitOfWork.execute(scope) { tx -> InMemoryStandCauses(state).read(tx, tenant, stand, null) }
        val result = createLink(target = p.id)
        assertExistingRelationGuardOrder(phases, guarded.firstOrNull(), linked)
        assertEquals(RelationWriteResult(linked.relationId, linked.version), result)
        assertNull(checkedChange)
        assertEquals(relationsBefore, relationRows)
        assertExistingRelationState(before, state, participated)
        assertEquals(CauseSet.of(prior.origins + CauseOrigin.COMMAND,
            prior.actors + ActorRecord(caller.issuer, caller.principalId), prior.unknown),
            state.standCauses[tenant to stand])
    }


    /** Modell mit [OWNER] als rechterelevanter Relationsart und aktivem [SUMMARY_RULE]; `create` schreibt mit. */
    private fun ownerPrepared() {
        model = modelOf(relations = setOf(OWNER))
        stub.activate(tenant, SUMMARY_RULE)
        objectCommands = true
        phases.clear()
    }

    private fun createOwned() = scheduling.create(creator, ObjectCreation("create-note", "note",
        mapOf("title" to TypedValue.Text("C")), relations = listOf(RelationAddition(OWNER, p.id))))

    private fun jobObjects() = state.jobs.values.map { it.objectId }.toSet()

    /**
     * Bei der Abweisung der Anlage bleiben fachliche Daten, Aufträge, Outbox und Befehlsaufzeichnung unverändert.
     * Das Audit der Abweisung nennt die Aktion der Anlage, den Grund und die rechtewirksame Relation.
     *
     * @spec SPEC-386 Nr. 2 und Nr. 5 Abgewiesene Anlage ohne Fachwirkung mit rightsChange
     */
    @Test
    fun `Abweisung des Anlegens zu eigenen Gunsten hinterlässt allein ihr Audit`() {
        ownerPrepared()
        advantage = true
        val objectsBefore = state.objects.toMap()
        val relationsBefore = relationRows.toMap()
        val jobsBefore = state.jobs.toMap()
        val outboxBefore = state.outbox.toList()
        val commandsBefore = state.commands.toMap()
        val failure = assertThrows<BlfException> { createOwned() }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code)
        assertEquals(objectsBefore, state.objects)
        assertEquals(relationsBefore, relationRows)
        assertEquals(jobsBefore, state.jobs)
        assertEquals(outboxBefore, state.outbox)
        assertEquals(commandsBefore, state.commands)
        assertTrue(participated.isEmpty())
        val audit = state.audit.last()
        assertEquals(listOf("OBJECT_CREATE", "REJECTED", "OWN_ADVANTAGE_REJECTED"),
            listOf(audit.action, audit.outcome, audit.reasonCode))
        assertEquals(AuditRightsChange(emptyList(), listOf(OWNER)), audit.rightsChange)
    }

    /**
     * Die erfolgreiche Anlage schreibt Objekt, Relation, Auftrag und Outbox. Die Outbox führt geprüfte Urheber.
     * Das Audit trägt `EXECUTED` und die rechtewirksame Relation.
     *
     * @spec SPEC-386 Nr. 2 rightsChange im Audit
     * @spec SPEC-440 Nr. 5 l) Objekt, Relation, Auftrag und Ereignisse der Anlage
     */
    @Test
    fun `zulässiges Anlegen schreibt Objekt, Relation, Auftrag, Outbox und Audit mit geprüftem Urheber`() {
        ownerPrepared()
        val outboxBefore = state.outbox.size
        val auditBefore = state.audit.size
        val created = createOwned()
        assertEquals("C", (state.objects[Triple(tenant, "note", created.objectId)]?.properties?.get("title")
            as TypedValue.Text).value)
        assertTrue(relationRows.values.any {
            it.relationTypeId == OWNER && it.sourceId == created.objectId && it.targetId == p.id
        })
        assertEquals(setOf(created.objectId), jobObjects())
        val written = state.outbox.drop(outboxBefore).map { it.second }
        assertTrue(written.isNotEmpty())
        assertTrue(written.all { entry -> entry.causes.actors.isNotEmpty() && entry.causes.actors.all { it.checked } })
        val audit = state.audit.drop(auditBefore)
        assertTrue(audit.isNotEmpty())
        assertTrue(audit.all { it.outcome == "EXECUTED" })
        assertEquals(AuditRightsChange(emptyList(), listOf(OWNER)), audit.first().rightsChange)
    }

    /**
     * Das Anlegen und das Entfernen der Relation erzeugen je einen Auftrag für deren Quellobjekt.
     *
     * @spec SPEC-440 Nr. 5 l) Auftrag bei Änderung einer benutzten Relation
     */
    @Test
    fun `Anlegen und Entfernen einer Relation legen je einen Auftrag am Quellobjekt an`() {
        ownerPrepared()
        val created = scheduling.createRelation(caller, RelationCreation("create-owner", OWNER, n.id, q.id))
        assertEquals(setOf(n.id), jobObjects())
        state.jobs.clear()
        scheduling.deleteRelation(caller, RelationDeletion("remove-owner", OWNER, created.relationId, created.version))
        assertEquals(setOf(n.id), jobObjects())
    }

    /**
     * Ein Schreibbefehl auf einen verwalteten Typ oder eine verwaltete Relation endet mit
     * `MANAGED_TYPE_WRITE_REJECTED`; Objekte, Relationen, Ereignisse und Aufzeichnungen bleiben unverändert, das Audit
     * der Abweisung trägt den Code (SPEC-440 Nr. 5 f), SPEC-442).
     */
    private fun assertManagedRejected(name: String, operation: () -> Any) {
        prepared()
        objectCommands = true
        val objectsBefore = state.objects.toMap()
        val relationsBefore = relationRows.toMap()
        val outboxBefore = state.outbox.toList()
        val commandsBefore = state.commands.toMap()
        val failure = assertThrows<BlfException>(name) { operation() }
        assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED, failure.code, name)
        assertEquals(objectsBefore, state.objects, name)
        assertEquals(relationsBefore, relationRows, name)
        assertEquals(outboxBefore, state.outbox, name)
        assertEquals(commandsBefore, state.commands, name)
        assertEquals(listOf("REJECTED", "MANAGED_TYPE_WRITE_REJECTED"),
            state.audit.last().let { listOf(it.outcome, it.reasonCode) }, name)
    }

    private val managedWriter = caller.copy(permissions = caller.permissions + setOf("object.create", "object.update"))

    /**
     * `create` weist einen verwalteten Typ und eine verwaltete eingebettete Relation ab. Der Aufbau des Falls
     * kennzeichnet den Typ `note` bzw. die Relation `link` als verwaltet.
     *
     * @spec SPEC-440 Nr. 5 f)
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Objekte, Relationen, Outbox und Befehlsaufzeichnung, Auditgrund
     */
    @Test
    fun `create weist einen verwalteten Typ und eine verwaltete Relation ab`() {
        val creation = ObjectCreation("create-managed", "note", mapOf("title" to TypedValue.Text("C")),
            relations = listOf(RelationAddition(LINK, p.id)))
        assertManagedRejected("Typ") { component(managedType = "note").create(managedWriter, creation) }
        assertManagedRejected("Relation") { component(managedRelation = LINK).create(managedWriter, creation) }
    }

    /**
     * `update` weist einen verwalteten Typ und eine verwaltete eingebettete Relation ab.
     *
     * @spec SPEC-440 Nr. 5 f)
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Objekte, Relationen, Outbox und Befehlsaufzeichnung, Auditgrund
     */
    @Test
    fun `update weist einen verwalteten Typ und eine verwaltete Relation ab`() {
        val update = ObjectUpdate("update-managed", "note", n.id, 1, mapOf("title" to TypedValue.Text("N2")),
            addRelations = listOf(RelationAddition(LINK, q.id)))
        assertManagedRejected("Typ") { component(managedType = "note").update(managedWriter, update) }
        assertManagedRejected("Relation") { component(managedRelation = LINK).update(managedWriter, update) }
    }

    /**
     * `delete` weist einen verwalteten Typ ab.
     *
     * @spec SPEC-440 Nr. 5 f)
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Objekte, Relationen, Outbox und Befehlsaufzeichnung, Auditgrund
     */
    @Test
    fun `delete weist einen verwalteten Typ ab`() {
        assertManagedRejected("Typ") {
            component(managedType = "note").delete(caller, ObjectDeletion("delete-managed", "note", n.id, 1))
        }
    }

    /**
     * `createRelation` weist eine Relation ab, deren Quelltyp verwaltet ist oder die selbst verwaltet ist.
     *
     * @spec SPEC-440 Nr. 5 f)
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Objekte, Relationen, Outbox und Befehlsaufzeichnung, Auditgrund
     */
    @Test
    fun `createRelation weist einen verwalteten Typ und eine verwaltete Relation ab`() {
        val creation = RelationCreation("create-managed", LINK, n.id, q.id)
        assertManagedRejected("Typ") { component(managedType = "note").createRelation(caller, creation) }
        assertManagedRejected("Relation") { component(managedRelation = LINK).createRelation(caller, creation) }
    }

    /**
     * `deleteRelation` weist eine Relation ab, deren Quelltyp verwaltet ist oder die selbst verwaltet ist.
     *
     * @spec SPEC-440 Nr. 5 f)
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Objekte, Relationen, Outbox und Befehlsaufzeichnung, Auditgrund
     */
    @Test
    fun `deleteRelation weist einen verwalteten Typ und eine verwaltete Relation ab`() {
        val deletion = RelationDeletion("remove-managed", LINK, linked.relationId, 1)
        assertManagedRejected("Typ") { component(managedType = "note").deleteRelation(caller, deletion) }
        assertManagedRejected("Relation") { component(managedRelation = LINK).deleteRelation(caller, deletion) }
    }
}

/** Mandantenprüfung und Sperrfolge mit einfacher und geteilter Autorisierung. */
internal class ObjectCommandTenantTest : ObjectMutationCommandFixture() {
    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung weist vor Lesetransaktion und Rechtezähler ab.
     * @spec SPEC-302 TENANT_SUSPENDED bei gesperrtem Mandanten
     * @spec SPEC-440 Nr. 5 a) Kein Ermitteln der Sperrart für die fünf abgewiesenen Befehle
     */
    @Test
    fun `alle Objektbefehle lesen beim gesperrten Mandanten allein den Mandantensatz`() {
        checkRejections(TenantState.SUSPENDED, ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung weist vor Lesetransaktion und Rechtezähler ab.
     * @spec SPEC-302 TENANT_UNKNOWN bei fehlendem oder gelöschtem Mandanten
     */
    @Test
    fun `alle Objektbefehle weisen fehlende und gelöschte Mandanten vor der Sperrwahl ab`() {
        checkRejections(null, ErrorCode.TENANT_UNKNOWN)
        checkRejections(TenantState.DELETED, ErrorCode.TENANT_UNKNOWN)
    }

    /**
     * @spec SPEC-300 Nr. 3 b), d) und e) Die Vorprüfung weist vor Lesetransaktion und Rechtezähler ab.
     * @spec SPEC-302 TENANT_SUSPENDED bei Löschvormerkung
     */
    @Test
    fun `alle Objektbefehle weisen vorgemerkte Mandanten vor der Sperrwahl ab`() {
        checkRejections(TenantState.DELETION_PENDING, ErrorCode.TENANT_SUSPENDED)
    }

    /**
     * @spec SPEC-300 Nr. 3 e) Die Sperre geht dem Fehler beim Modellladen vor.
     */
    @Test
    fun `auch bei nicht verfügbarem Modell weist die Vorprüfung den gesperrten Mandanten ab`() {
        checkRejections(TenantState.SUSPENDED, ErrorCode.TENANT_SUSPENDED, broken = true)
        val active = TenantPath(TenantState.ACTIVE, CounterMode.ADVANCE, split = true, broken = true)
        val failure = assertThrows<BlfException> { active.commands().first().invoke() }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        assertEquals(listOf("Aufruf", "Mandant NONE", "Lesen", "Modell"), active.trace)
    }

    private fun checkRejections(status: TenantState?, code: ErrorCode, broken: Boolean = false) {
        val path = TenantPath(status, CounterMode.ADVANCE, split = true, broken = broken)
        val before = state.snapshot()
        val rows = relationRows.toMap()
        for (command in path.commands()) {
            path.trace.clear()
            val failure = assertThrows<BlfException> { command() }
            assertEquals(code, failure.code)
            assertEquals(code.name, failure.message)
            assertEquals(listOf("Aufruf", "Mandant NONE"), path.trace)
            assertTrue(phases.isEmpty() && participantTenants.isEmpty() && base.questions.isEmpty())
            assertEquals(before.objects, state.objects)
            assertEquals(rows, relationRows)
            assertEquals(before.history, state.history)
            assertEquals(before.outbox, state.outbox)
            assertEquals(before.audit, state.audit)
            assertEquals(before.jobs, state.jobs)
            assertEquals(before.commands, state.commands)
        }
    }

    /**
     * @spec SPEC-300 Nr. 3 e) Erst NONE, dann Sperrwahl, nach dem Zähler SHARED vor den Versionslesungen
     * @spec SPEC-386 Nr. 6 Beide Zählermodi bei den Objekt- und Relationsbefehlen
     * @spec SPEC-440 Nr. 5 a) und b) Vorprüfung und erneute Prüfung über beide Autorisierungswege
     */
    @Test
    fun `aktive Mandanten durchlaufen bei allen Befehlen beide Prüfungen in Sperrfolge`() {
        objectCommands = true
        for (split in listOf(false, true)) {
            for (mode in listOf(CounterMode.SHARED, CounterMode.ADVANCE)) {
                val path = TenantPath(TenantState.ACTIVE, mode, split)
                for (command in path.commands()) {
                    val before = state.snapshot()
                    val rows = relationRows.toMap()
                    path.trace.clear()
                    command()
                    val opening = listOf("Aufruf", "Mandant NONE", "Lesen", "Modell", "Abbildungen", "Regeln",
                        "Aufruf", "Zähler $mode", "Mandant SHARED", "Modell", "Regeln", "Abbildungen")
                    assertEquals(opening, path.trace.take(opening.size))
                    assertEquals(1, path.trace.count { it == "Lesen" })
                    assertEquals(2, path.trace.count { it == "Aufruf" })
                    assertEquals(1, path.trace.count { it == "Mandant SHARED" })
                    assertEquals(split, "Principal" in path.trace)
                    assertTrue(state.outbox.size > before.outbox.size)
                    state.restore(before)
                    relationRows.clear()
                    relationRows.putAll(rows)
                }
            }
        }
    }

    private inner class TenantPath(status: TenantState?, mode: CounterMode, split: Boolean, broken: Boolean = false) {
        val trace = mutableListOf<String>()
        private val records = InMemoryTenants(mutableMapOf<TenantId, TenantState>().apply {
            if (status != null) put(tenant, status)
        })
        private val registry = object : TenantRegistry by records {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                assertEquals(tenant, tenantId)
                assertEquals(scope, tx.scope)
                trace += "Mandant $lock"
                return records.find(tx, tenantId, lock)
            }
        }
        private val basic = object : AuthorizationStep by base {
            override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
                check(registry.find(tx, TenantId(checkNotNull(context.tenantId)), lock)?.state == TenantState.ACTIVE)
                return base.resolve(tx, context, lock)
            }
        }
        private val twoSteps = object : AuthorizationStep by basic, MutationAuthorizationStep {
            override fun beginMutation(tx: Transaction, context: SecurityContext) = basic.resolve(tx, context, LockMode.SHARED)

            override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
                trace += "Principal"
                return MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
            }
        }
        private val revisions = object : CounterStore by counters {
            override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
                trace += "Zähler $mode"
                return counters.lock(tx, tenantId, counter, mode, expected)
            }
        }
        private val observed = object : CatalogView by catalog {
            override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
                trace += "Regeln"
                return catalog.activeStands(tx, tenantId)
            }
        }
        private val active = if (mode == CounterMode.ADVANCE) {
            modelOf(setOf(CalculatedAttributeRef("note", "title")), setOf(LINK))
        } else modelOf()
        private val binding = ObjectMutationRights(
            RuleStands(observed, ProcessDeclarations(emptyList())),
            { _, _ ->
                trace += "Modell"
                if (broken) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                active
            },
            { _, _ -> trace += "Abbildungen"; RecalculationRights(null, emptyMap()) },
            rightsGuard,
        )
        private fun access(name: String) = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                assertEquals(this@ObjectCommandTenantTest.scope, scope)
                trace += name
                return unitOfWork.execute(scope, work)
            }
        }

        private val target = ObjectComponent(
            access("Aufruf"), objects, OutboxEventWriter(InMemoryOutbox(state)), if (split) twoSteps else basic,
            InMemoryAudit(state), observed, listOf(participant), { Instant.EPOCH }, ledger = ledger, counters = revisions,
            readUnitOfWork = access("Lesen"), rightsMutation = binding, tenants = registry, relations = relationStore,
            versionProvenance = memory, standCauses = InMemoryStandCauses(state),
            relationAccess = { _, _ -> RelationPortAccess(managed = false) },
        )

        fun commands(): List<() -> Any> {
            val values = mapOf("title" to TypedValue.Text("Neu"))
            val editor = caller.copy(permissions = caller.permissions + "object.update")
            return listOf(
                { target.create(creator, ObjectCreation("create", "note", values)) },
                { target.update(editor, ObjectUpdate("update", "note", n.id, 1, values)) },
                { target.delete(caller, ObjectDeletion("delete", "note", n.id, 1)) },
                { target.createRelation(caller, RelationCreation("add", LINK, n.id, q.id)) },
                { target.deleteRelation(caller, RelationDeletion("remove", LINK, linked.relationId, 1)) },
            )
        }
    }
}

private val SUMMARY_RULE = """
    {"formatVersion":"1","packageId":"pfad","version":"1","schemaRefs":["note","person"],"rules":[
      {"ruleId":"summary","typeId":"note","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
        "attributeId":"summary","value":{"op":"attr","source":"resource","name":"name","path":["owner"]}}}
    ]}
""".trimIndent()
private const val LINK = "link"
private const val PEER = "peer"
private const val OWNER = "owner"

internal data class GuardObservation(
    val change: MutationChange,
    val questions: List<Question>,
    val relations: Set<RelationInstance>,
)

private fun assertExistingRelationGuardOrder(
    phases: List<String>, observed: GuardObservation?, relation: RelationInstance,
) {
    val counter = phases.indexOf("Rechtezähler ADVANCE")
    val tenant = phases.indexOf("Mandant")
    val locked = phases.indexOf("Teilnehmersperre")
    val opened = phases.indexOf("Rechte öffnen")
    val firstRead = phases.indexOf("Lesen")
    assertTrue(counter >= 0 && counter < tenant, "Erhöhender Rechtezähler vor Mandantensatz")
    assertTrue(tenant < locked && locked < firstRead, "Teilnehmersperre nach Mandantensatz und vor Lesen")
    assertTrue(counter >= 0 && counter < opened && opened < firstRead, "Rechteöffnung zwischen Zähler und Lesen")
    assertTrue(phases.indexOf("MutationGuard") > firstRead, "MutationGuard nach dem Lesen")
    assertTrue(relation in observed?.relations.orEmpty(), "Gelesene Relation vor MutationGuard")

    val questions = observed?.questions.orEmpty()
    val targetRead = questions.indexOfFirst { it.action == "object.read" && it.resource.objectId == relation.targetId }
    val relationCreate = questions.indexOfFirst {
        it.action == "relation.create" && it.resource.relationTypeId == relation.relationTypeId &&
            it.resource.objectId == relation.sourceId && it.resource.targetId == relation.targetId
    }
    assertTrue(targetRead >= 0, "Lesefrage des Ziels vor MutationGuard")
    assertTrue(relationCreate > targetRead, "Relationsfrage nach Ziel-Lesefrage und vor MutationGuard")
}

private fun assertExistingRelationState(
    before: InMemoryState.Snapshot, state: InMemoryState, participated: List<MutationChange>,
) {
    assertEquals(before.objects, state.objects)
    assertEquals(before.history, state.history)
    assertEquals(before.jobs, state.jobs)
    assertEquals(before.outbox, state.outbox)
    assertEquals(before.audit, state.audit)
    assertTrue(participated.all { it.objects.isEmpty() && it.addedRelations.isEmpty() && it.removedRelations.isEmpty() })
}

private fun assertWrittenChecked(state: InMemoryState, relationType: String, events: Int) {
    val written = state.outbox.map { it.second }
    assertEquals(events, written.size)
    assertTrue(written.all { entry -> entry.causes.actors.all { it.checked } })
    val audit = state.audit.takeLast(events)
    val rights = AuditRightsChange(emptyList(), listOf(relationType))
    assertTrue(audit.all { it.outcome == "EXECUTED" && it.rightsChange == rights })
}

private fun modelOf(attributes: Set<CalculatedAttributeRef> = emptySet(), relations: Set<String> = emptySet()) =
    ObjectMutationModel(ModelStand("policy", "1", 1), attributes, relations)
