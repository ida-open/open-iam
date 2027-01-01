package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/**
 * Die Objektbefehle eines Prozesses aus [ObjectProcessCommands.objects] in der Transaktion eines Schritts. Die
 * Instanz trägt die Urheber [TRIGGER] und [CREATOR]; der zweite hat `onlyBy` `OWN_ASSIGNMENT` und zählt nicht als
 * auslösend. `note` führt je Datentyp ein Attribut, `secret` und `pin` pseudonymisiert, `summary` berechnet;
 * `level` ist eine Eingabe des Modells. Der Doppelgänger des Rechtevergleichs weist mit [advantage] ab und hält
 * Änderung und Handelnde fest; der Vergleich pseudonymisierter Werte nennt `geheim` gleich der gespeicherten Form und
 * liefert für [UNCOMPARED] kein Ergebnis.
 */
internal abstract class ObjectCommandsFixture {
    protected val tenant = TenantId("t")
    protected val scope = TransactionScope.Tenant(tenant)
    protected val state = InMemoryState().apply { tenants += tenant }
    protected val unitOfWork = InMemoryUnitOfWork(state)

    protected val note = SchemaSnapshot("note", "3", listOf(
        PropertyDefinition("title", DataType.TEXT),
        PropertyDefinition("level", DataType.INTEGER),
        PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(10, 2)),
        PropertyDefinition("done", DataType.BOOLEAN),
        PropertyDefinition("due", DataType.DATE),
        PropertyDefinition("at", DataType.DATETIME),
        PropertyDefinition("owner", DataType.UUID),
        PropertyDefinition("kind", DataType.ENUM, enumValues = listOf("a", "b")),
        PropertyDefinition("tags", DataType.LIST, DataType.TEXT),
        PropertyDefinition("counts", DataType.LIST, DataType.INTEGER),
        PropertyDefinition("rates", DataType.LIST, DataType.DECIMAL, decimal = DecimalDefinition(10, 2)),
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        PropertyDefinition("pin", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
        PropertyDefinition("summary", DataType.TEXT, calculated = true),
        PropertyDefinition("code", DataType.TEXT, unique = true),
    ), emptyList())
    protected val person = SchemaSnapshot("person", "1", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    protected val stub = StubCatalog(listOf(note, person))
    protected var activeModel: RuleStandContent? = null
    protected val catalog = object : CatalogView by stub {
        override fun activeModel(tx: Transaction, scope: TransactionScope) = activeModel
    }

    protected var model: ObjectMutationModel? =
        ObjectMutationModel(ModelStand("policy", "1", 1), setOf(CalculatedAttributeRef("note", "level")), emptySet())
    protected var advantage = false

    /** Ist sie gesetzt, antwortet der Rechtevergleich damit, gleich welchen Wert [advantage] hat. */
    protected var rightsAnswer: RightsCheck? = null

    /** Ist sie gesetzt, endet `check` des Rechtevergleichs mit dieser Ausnahme. */
    protected var checkFailure: RuntimeException? = null
    protected val checked = mutableListOf<Pair<RightsChange, List<ActorRecord>>>()
    protected val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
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
        RuleStands(catalog, ProcessDeclarations(ObjectProcessObjectCommands.DECLARATIONS)),
        { tx, tenantId -> requireOwnTenant(tx, tenantId); model },
        { tx, tenantId -> requireOwnTenant(tx, tenantId); RecalculationRights(null, emptyMap()) },
        rightsGuard,
    ) { _, _, relations -> relations.map { false } }

    protected val memoryObjects = InMemoryObjects(state)
    protected var conflict = false

    /**
     * Der Speicher meldet `UNIQUENESS_VIOLATED`, wenn ein anderes Objekt des Typs denselben Wert von `code` trägt; mit
     * [conflict] meldet `update` einen Versionskonflikt.
     */
    protected val objects = object : ObjectStore by memoryObjects {
        override fun insert(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
            equalityForms: Map<String, List<EqualityForm>>,
            causes: StandCauses,
        ) = memoryObjects.insert(tx, tenantId, unique(instance), equalityForms, causes)

        override fun update(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
            equalityForms: Map<String, List<EqualityForm>>,
            writtenProperties: Map<String, ObjectValue?>,
            causes: StandCauses,
        ) = !conflict && memoryObjects.update(tx, tenantId, unique(instance), expectedVersion, equalityForms, writtenProperties, causes)

        private fun unique(instance: ObjectInstance): ObjectInstance {
            val code = instance.properties["code"] ?: return instance
            val taken = state.objects.values.any {
                it.typeId == instance.typeId && it.id != instance.id && it.properties["code"] == code
            }
            if (taken) throw StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, instance.typeId, "code")
            return instance
        }
    }
    protected val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            error("Der Prozesskern hält den Rechtezähler")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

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
    protected val equality = PseudonymValueEquality { _, _, _, _, stored, proposed ->
        if (proposed.value == UNCOMPARED) null else stored.form == STORED_SECRET && proposed.value == "geheim"
    }

    protected fun component(
        bound: ObjectMutationRights? = rights, managedType: String? = null, provenance: ObjectVersionProvenanceStore? = null,
        forms: PseudonymVersionForms? = null, validations: ObjectValidations? = null,
        counters: CounterStore = this.counters, recalculation: RecalculationScheduler? = null,
        keys: PseudonymKeyProvider? = null,
    ) = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, listOf(participant), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        tenants = state.activeTenants(),
        counters = counters, isManagedType = { it == managedType }, guards = listOf(guard), rightsMutation = bound,
        pseudonymEquality = equality, versionProvenance = provenance ?: memoryObjects,
        standCauses = InMemoryStandCauses(state), pseudonymForms = forms,
        validations = validations, recalculation = recalculation, pseudonymKeys = keys,
    )

    protected val stored = seed("note", UUID(0, 3), mapOf("title" to TypedValue.Text("alt"), "level" to TypedValue.Integer(1)))
    protected val other = seed("person", UUID(0, 4), mapOf("name" to TypedValue.Text("Ada")))

    protected fun seed(typeId: String, id: UUID, values: Map<String, ObjectValue>, version: Long = 1): ObjectInstance =
        state.seed(ObjectInstance(tenant, id, typeId, "3", version, values))

    protected fun current(id: UUID = stored.id): ObjectInstance = checkNotNull(state.objects[Triple(tenant, "note", id)])

    protected val causes = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(TRIGGER, CREATOR))
    protected val decision = UUID(0, 99)

    protected fun context(with: CauseSet = causes) = ProcessCommandContext(
        tenant, ProcessRef("paket", "pflegen", "1.2.0"), UUID(0, 50), "pflege", "${UUID(0, 50)}:pflege:0", decision,
        with, "korrelation", emptyList(),
    )

    protected fun create(vararg properties: Pair<String, ObjectValue>, typeId: String = "note") =
        mapOf("typeId" to TypedValue.Text(typeId)) + properties.associate { (id, value) -> "properties.$id" to value }

    protected fun update(vararg properties: Pair<String, ObjectValue>, id: UUID = stored.id, typeId: String = "note") =
        create(*properties, typeId = typeId) + ("objectId" to TypedValue.Text(id.toString()))

    protected fun handler(port: ObjectComponent, commandType: String) =
        port.processCommands.objects.handlers(null).single { it.commandType == commandType } as ProcessCandidateCommandHandler

    protected fun run(
        commandType: String, fields: Map<String, ObjectValue>, port: ObjectComponent = component(),
        with: CauseSet = causes,
    ): CommandResult = unitOfWork.execute(scope) { tx -> handler(port, commandType).execute(tx, context(with), fields) }

    protected fun rejected(
        commandType: String, fields: Map<String, ObjectValue>, port: ObjectComponent = component(),
        with: CauseSet = causes,
    ): CommandRejected {
        val rows = state.objects.toMap()
        val audit = state.audit.toList()
        val rejection = assertThrows<CommandRejected>("$commandType $fields") { run(commandType, fields, port, with) }
        assertEquals(rows, state.objects, "kein Objekt geändert")
        assertEquals(audit, state.audit, "kein Audit in der Transaktion des Schritts")
        return rejection
    }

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
        const val CREATE = "CREATE_OBJECT"
        const val UPDATE = "UPDATE_OBJECT"
        const val UNCOMPARED = "unklar"
        const val STORED_SECRET = "D1.gespeichert.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        val PROPOSED = PseudonymizedValue("T1." + "B".repeat(42) + "A")
        val TRIGGER = ActorRecord("https://idp.example", "ausloesend", UUID(0, 1), UUID(0, 101))
        val CREATOR = ActorRecord(
            "https://idp.example", "erstellend", UUID(0, 4), UUID(0, 104),
            onlyBy = OnlyBy.OwnAssignment("anfrage"),
        )
    }
}

/** Der Rechtezähler eines Aufrufs am Objektport, in beiden Sperrarten. */
internal object PortCounter : CounterStore {
    override fun lock(
        tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
    ): Long {
        requireOwnTenant(tx, tenantId)
        check(counter == CounterKey.Rights)
        return 0
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
}

/** Ein Principal am Objektport mit den Berechtigungen aller Objekt- und Relationsbefehle. */
internal fun portCaller(tenantId: TenantId) = SecurityContext(
    principalId = "principal", principalType = "USER", issuer = "https://idp.example", tenantId = tenantId.value,
    identityId = null,
    permissions = setOf("object.create", "object.read", "object.update", "object.delete", "relation.create",
        "relation.delete"),
    authenticatedAt = Instant.EPOCH, correlationId = "00000000-0000-0000-0000-000000000042",
)

/** Die vorhandenen Befehlsfälle verwenden den aktiven Bestand aus dem Aufbau ihrer Autorisierung. */
internal fun InMemoryState.activeTenants() = InMemoryTenants(tenants.associateWithTo(mutableMapOf()) { TenantState.ACTIVE })
