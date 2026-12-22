package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.OnlyBy
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Die Objektbefehle eines Prozesses aus [ObjectProcessCommands.objects] in der Transaktion eines Schritts. Die
 * Instanz trägt die Urheber [TRIGGER] und [CREATOR]; der zweite hat `onlyBy` `OWN_ASSIGNMENT` und zählt nicht als
 * auslösend. `note` führt je Datentyp ein Attribut, `secret` pseudonymisiert und `summary` berechnet;
 * `level` ist eine Eingabe des Modells. Der Doppelgänger des Rechtevergleichs weist mit [advantage] ab und hält
 * Änderung und Handelnde fest; der Vergleich pseudonymisierter Werte nennt `geheim` gleich der gespeicherten Form.
 */
internal class ObjectProcessObjectCommandsTest {
    private val tenant = TenantId("t")
    private val scope = TransactionScope.Tenant(tenant)
    private val state = InMemoryState().apply { tenants += tenant }
    private val unitOfWork = InMemoryUnitOfWork(state)

    private val note = SchemaSnapshot("note", "3", listOf(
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
        PropertyDefinition("summary", DataType.TEXT, calculated = true),
        PropertyDefinition("code", DataType.TEXT, unique = true),
    ), emptyList())
    private val person = SchemaSnapshot("person", "1", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
    private val stub = StubCatalog(listOf(note, person))
    private var activeModel: RuleStandContent? = null
    private val catalog = object : CatalogView by stub {
        override fun activeModel(tx: Transaction, scope: TransactionScope) = activeModel
    }

    private var model: ObjectMutationModel? =
        ObjectMutationModel(ModelStand("policy", "1", 1), setOf(CalculatedAttributeRef("note", "level")), emptySet())
    private var advantage = false
    private val checked = mutableListOf<Pair<RightsChange, List<ActorRecord>>>()
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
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
        RuleStands(catalog, ProcessDeclarations(ObjectProcessObjectCommands.DECLARATIONS)),
        { tx, tenantId -> requireOwnTenant(tx, tenantId); model },
        { tx, tenantId -> requireOwnTenant(tx, tenantId); RecalculationRights(null, emptyMap()) },
        rightsGuard,
    ) { _, _, relations -> relations.map { false } }

    private val memoryObjects = InMemoryObjects(state)
    private var conflict = false

    /**
     * Der Speicher meldet `UNIQUENESS_VIOLATED`, wenn ein anderes Objekt des Typs denselben Wert von `code` trägt; mit
     * [conflict] meldet `update` einen Versionskonflikt.
     */
    private val objects = object : ObjectStore by memoryObjects {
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
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            error("Der Prozesskern hält den Rechtezähler")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }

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
    private val equality = PseudonymValueEquality { _, _, _, _, stored, proposed ->
        stored.form == STORED_SECRET && proposed.value == "geheim"
    }

    private fun component(
        bound: ObjectMutationRights? = rights, managedType: String? = null, provenance: ObjectVersionProvenanceStore? = null,
    ) = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), catalog, listOf(participant), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        counters = counters, isManagedType = { it == managedType }, guards = listOf(guard), rightsMutation = bound,
        pseudonymEquality = equality, versionProvenance = provenance ?: memoryObjects,
        standCauses = InMemoryStandCauses(state),
    )

    private val stored = seed("note", UUID(0, 3), mapOf("title" to TypedValue.Text("alt"), "level" to TypedValue.Integer(1)))
    private val other = seed("person", UUID(0, 4), mapOf("name" to TypedValue.Text("Ada")))

    private fun seed(typeId: String, id: UUID, values: Map<String, ObjectValue>, version: Long = 1): ObjectInstance =
        state.seed(ObjectInstance(tenant, id, typeId, "3", version, values))

    private fun current(id: UUID = stored.id): ObjectInstance = checkNotNull(state.objects[Triple(tenant, "note", id)])

    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND, CauseOrigin.OPERATION), setOf(TRIGGER, CREATOR))
    private val decision = UUID(0, 99)

    private fun context(with: CauseSet = causes) = ProcessCommandContext(
        tenant, ProcessRef("paket", "pflegen", "1.2.0"), UUID(0, 50), "pflege", "${UUID(0, 50)}:pflege:0", decision,
        with, "korrelation",
    )

    private fun create(vararg properties: Pair<String, ObjectValue>, typeId: String = "note") =
        mapOf("typeId" to TypedValue.Text(typeId)) + properties.associate { (id, value) -> "properties.$id" to value }

    private fun update(vararg properties: Pair<String, ObjectValue>, id: UUID = stored.id, typeId: String = "note") =
        create(*properties, typeId = typeId) + ("objectId" to TypedValue.Text(id.toString()))

    private fun handler(port: ObjectComponent, commandType: String) =
        port.processCommands.objects.handlers(null).single { it.commandType == commandType } as ProcessCandidateCommandHandler

    private fun run(
        commandType: String, fields: Map<String, ObjectValue>, port: ObjectComponent = component(),
        with: CauseSet = causes,
    ): CommandResult = unitOfWork.execute(scope) { tx -> handler(port, commandType).execute(tx, context(with), fields) }

    private fun rejected(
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
     * `CREATE_OBJECT` legt Version 1 mit der `schemaVersion` des Snapshots an; Ereignis und Audit nennen den Prozess
     * als Handelnden und die Ursachen der Instanz. Der Rechtevergleich erhält die Änderung im Kontext `PROCESSING`
     * mit dem auslösenden Urheber; die Teilnehmer sperren den Typ als Anlage und erhalten die Änderung.
     *
     * @spec SPEC-401 Nr. 1 CREATE_OBJECT
     * @spec SPEC-401 Nr. 1 e) (3)
     * @spec SPEC-401 Nr. 2 MutationGuard und Prüfung auf Vorteile ohne Frage an den Port
     * @spec SPEC-348 Nr. 11
     */
    @Test
    fun `CREATE_OBJECT legt mit dem Schema an und nennt den Prozess als Handelnden`() {
        val result = run(CREATE, create("title" to TypedValue.Text("neu"), "level" to TypedValue.Integer(2)))

        val created = state.objects.values.single { it.typeId == "note" && it.id != stored.id }
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, created.id), result)
        assertEquals(listOf("3", 1L), listOf(created.schemaVersion, created.version))
        assertEquals(mapOf("title" to TypedValue.Text("neu"), "level" to TypedValue.Integer(2)), created.properties)
        val event = state.audit.single()
        assertProcessEvent(event, "OBJECT_CREATE", "EXECUTED")
        assertEquals(AuditRightsChange(listOf("level"), emptyList()), event.rightsChange)
        val outbox = state.outbox.single().second
        assertEquals("ObjectChanged.v2", outbox.type)
        assertTrue(outbox.body.decodeToString().contains("\"change\":\"CREATED\""))
        assertEquals(causes, outbox.causes)
        val (change, actors) = checked.single()
        assertEquals(RightsCheckContext.PROCESSING, change.context)
        assertEquals(listOf(TRIGGER), actors)
        assertEquals(listOf(TRIGGER), guarded.single().first)
        assertEquals(listOf(MutationTargets("note", createsObject = true)), locked)
        assertEquals(created, participated.single().objects.single().after)
        assertParticipantContext()
    }

    /**
     * `UPDATE_OBJECT` schreibt mit der gesperrten Version die nächste, nicht genannte Attribute bleiben; gleichen die
     * Werte den gespeicherten, ist es `NO_EFFECT` mit der Kennung, ohne Version, Ereignis und Audit.
     *
     * @spec SPEC-401 Nr. 1 UPDATE_OBJECT
     * @spec SPEC-401 Nr. 1 e) (3)
     * @spec SPEC-440 Nr. 2 c)
     */
    @Test
    fun `UPDATE_OBJECT schreibt die naechste Version und ist mit gleichen Werten NO_EFFECT`() {
        seed("note", stored.id, stored.properties, version = 7)

        val result = run(UPDATE, update("title" to TypedValue.Text("neu")))

        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, stored.id), result)
        assertEquals(8L, current().version)
        assertEquals("3", current().schemaVersion)
        assertEquals(mapOf("title" to TypedValue.Text("neu"), "level" to TypedValue.Integer(1)), current().properties)
        assertProcessEvent(state.audit.single(), "OBJECT_UPDATE", "EXECUTED")
        assertParticipantContext()
        assertTrue(state.outbox.single().second.body.decodeToString().contains("\"change\":\"UPDATED\""))
        assertEquals(listOf(MutationTargets("note")), locked)

        assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT, stored.id),
            run(UPDATE, update("title" to TypedValue.Text("neu"))))
        assertEquals(8L, current().version)
        assertEquals(1, state.audit.size)
        assertEquals(1, state.outbox.size)
    }

    /**
     * Der festgeschriebene Objektbefehl trägt die Belege der geänderten Positionen. Ein unverändert angebotenes
     * Feld erzeugt keinen Positionsbeleg. Das mit unveränderter Testform geschriebene Pseudonym bindet einen Beleg,
     * die folgende wirkungslose Änderung der normalen Felder erzeugt weder Version noch Herkunft.
     *
     * @spec SPEC-441 Nr. 4 f) (3)
     * @spec SPEC-401 Nr. 3 b)
     */
    @Test
    fun `der vorbereitete Objektbefehl bindet die Belege an die geaenderte Version`() {
        val form = PseudonymizedValue(STORED_SECRET)
        seed("note", stored.id, stored.properties + ("secret" to form))
        val records = mutableListOf<ObjectVersionProvenance>()
        val provenance = object : ObjectVersionProvenanceStore {
            override fun read(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
            ): List<ObjectVersionWithProvenance> = error("kein Lesen durch den Handler")

            override fun record(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
                provenance: ObjectVersionProvenance,
            ) {
                assertEquals(scope, tx.scope)
                assertEquals(listOf(tenant, "note", stored.id), listOf(tenantId, typeId, objectId))
                assertEquals(2L + records.size, version)
                records += provenance
            }
        }
        val command = context()
        val title = ProcessFieldProvenance("title", listOf(ProcessPositionRead("note", stored.id, 1, "title")),
            emptyList(), emptyList())
        val level = ProcessFieldProvenance("level", emptyList(), emptyList(), emptyList())
        val fields = update("title" to TypedValue.Text("neu"), "level" to TypedValue.Integer(1))
        val handler = handler(component(provenance = provenance), UPDATE)
        val secret = ProcessFieldProvenance("secret", emptyList(), emptyList(), emptyList())
        unitOfWork.execute(scope) { tx ->
            val inputs = fields + ("properties.secret" to TypedValue.Text("geheim"))
            val incomplete = handler.prepare(tx, command, inputs, listOf(title, level))
            assertEquals("PROVENANCE_MISSING", assertThrows<CommandRejected> { handler.apply(tx, incomplete) }.reasonCode)
            assertEquals(emptyList<ObjectVersionProvenance>(), records)
            assertEquals(1L, current().version)
            val prepared = handler.prepare(tx, command, inputs, listOf(title, level, secret))
            assertEquals(CommandResult.Outcome.APPLIED, handler.apply(tx, prepared).outcome)
        }
        val applied = current()
        assertEquals(2L, applied.version)
        assertEquals(form, applied.properties["secret"])
        unitOfWork.execute(scope) { tx ->
            val prepared = handler.prepare(tx, command, fields, listOf(title, level))
            assertEquals(CommandResult.Outcome.NO_EFFECT, handler.apply(tx, prepared).outcome)
        }
        assertEquals(applied, current())
        val record = records.single()
        assertEquals(setOf("title", "secret"), record.changedAttributeIds)
        assertEquals(ProcessWriteProvenance(command.instanceId, command.stepId, command.commandId, listOf(title, secret)),
            record.processWrite)
        assertEquals(state.outbox.single().second.eventId, record.objectEvent?.eventId)
        assertEquals(causes, record.causes)
        fun activity(first: String, second: String) = unitOfWork.execute(scope) { tx ->
            handler.execute(tx, command, update("title" to TypedValue.Text(first + second)))
        }
        assertEquals(CommandResult.Outcome.APPLIED, activity("teil", "wert").outcome)
        assertEquals(TypedValue.Text("teilwert"), current().properties["title"])
        val direct = records.last()
        assertEquals(setOf("title"), direct.changedAttributeIds)
        assertEquals(state.outbox.last().second.eventId, direct.objectEvent?.eventId)
        assertEquals(command.correlationId, direct.objectEvent?.correlationId)
        assertEquals(null, direct.processWrite)
        assertEquals(causes, direct.causes)
        assertEquals(CommandResult.Outcome.NO_EFFECT, activity("teil", "wert").outcome)
        assertEquals(2, records.size)
    }

    /**
     * Je Datentyp: der gleiche Wert ist `NO_EFFECT`, ein anderer wirkt. Gleich ist der Wert, nicht die Kodierung:
     * `DECIMAL` `2.0` und `2.00`, ein `INTEGER` `2` an `DECIMAL` `2`, `LIST<DECIMAL>` `[1.0]` und `[1.00]` und eine
     * `DATETIME` mit Nanosekunden unter der Mikrosekunde.
     *
     * @spec SPEC-401 Nr. 1 e) (3)
     * @spec SPEC-401 Nr. 1 e) (5)
     * @spec SPEC-460 Nr. 5
     */
    @Test
    fun `gleich ist der Wert des Attributtyps, nicht seine Kodierung`() {
        val at = Instant.parse("2026-01-02T03:04:05.123456Z")
        val owner = UUID(0, 77).toString()
        val cases = listOf(
            Triple("title", TypedValue.Text("x"), listOf<ObjectValue>(TypedValue.Text("x")) to TypedValue.Text("y")),
            Triple("level", TypedValue.Integer(3), listOf<ObjectValue>(TypedValue.Integer(3)) to TypedValue.Integer(4)),
            Triple("amount", decimal("2.0"),
                listOf(decimal("2.00"), decimal("2")) to decimal("2.01")),
            Triple("amount", decimal("2"),
                listOf<ObjectValue>(TypedValue.Integer(2)) to TypedValue.Integer(3)),
            Triple("done", TypedValue.Bool(true), listOf<ObjectValue>(TypedValue.Bool(true)) to TypedValue.Bool(false)),
            Triple("due", ObjectValue.Date(LocalDate.of(2026, 1, 2)),
                listOf<ObjectValue>(ObjectValue.Date(LocalDate.of(2026, 1, 2))) to
                    ObjectValue.Date(LocalDate.of(2026, 1, 3))),
            Triple("at", ObjectValue.DateTime(at),
                listOf<ObjectValue>(ObjectValue.DateTime(at), ObjectValue.DateTime(at.plusNanos(300))) to
                    ObjectValue.DateTime(at.plusNanos(1000))),
            Triple("owner", TypedValue.Text(owner), listOf<ObjectValue>(TypedValue.Text(owner)) to
                TypedValue.Text(UUID(0, 78).toString())),
            Triple("kind", TypedValue.Text("a"), listOf<ObjectValue>(TypedValue.Text("a")) to TypedValue.Text("b")),
            Triple("tags", ObjectValue.TextList(listOf("a")),
                listOf<ObjectValue>(ObjectValue.TextList(listOf("a"))) to ObjectValue.TextList(listOf("a", "b"))),
            Triple("counts", ObjectValue.IntegerList(listOf(1)),
                listOf<ObjectValue>(ObjectValue.IntegerList(listOf(1))) to ObjectValue.IntegerList(listOf(2))),
            Triple("rates", ObjectValue.DecimalList(listOf(BigDecimal("1.0"))),
                listOf<ObjectValue>(ObjectValue.DecimalList(listOf(BigDecimal("1.00")))) to
                    ObjectValue.DecimalList(listOf(BigDecimal("1.5")))),
        )
        for ((attribute, value, expectation) in cases) {
            val (equal, different) = expectation
            seed("note", stored.id, mapOf(attribute to value))
            for (same in equal) {
                val outcome = runCatching { run(UPDATE, update(attribute to same)).outcome }
                    .getOrElse { throw AssertionError("$attribute $same", it) }
                assertEquals(CommandResult.Outcome.NO_EFFECT, outcome, "$attribute $same")
            }
            assertEquals(1L, current().version, attribute)
            assertEquals(CommandResult.Outcome.APPLIED, run(UPDATE, update(attribute to different)).outcome,
                attribute)
            assertEquals(2L, current().version, attribute)
        }
        seed("note", stored.id, emptyMap())
        run(UPDATE, update("amount" to TypedValue.Integer(5)))
        assertEquals(decimal("5"), current().properties["amount"])
    }

    /**
     * Eine Form, die nicht zum Attribut passt, auch Text in der Textform eines anderen Typs, ein
     * `PseudonymizedValue` und ein `UndeterminedValue`, ist `SCHEMA_VALIDATION_FAILED` ohne Ereignis und ohne Wirkung,
     * bei beiden Befehlen.
     *
     * @spec SPEC-401 Nr. 1 e) (5)
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `eine unpassende Wertform ist SCHEMA_VALIDATION_FAILED ohne Ereignis`() {
        val forms = listOf(
            "owner" to TypedValue.Text(UUID(0, 77).toString().uppercase()),
            "level" to TypedValue.Text("2"),
            "due" to TypedValue.Text("2026-01-02"),
            "kind" to TypedValue.Text("c"),
            "rates" to ObjectValue.IntegerList(listOf(1)),
            "counts" to TypedValue.Integer(1),
            "amount" to TypedValue.Text("2.0"),
            "title" to PseudonymizedValue(STORED_SECRET),
            "secret" to PseudonymizedValue(STORED_SECRET),
            "title" to UndeterminedValue,
        )
        for ((attribute, value) in forms) {
            for ((commandType, fields) in listOf(CREATE to create(attribute to value),
                UPDATE to update(attribute to value))) {
                val rejection = rejected(commandType, fields)
                assertEquals("SCHEMA_VALIDATION_FAILED", rejection.reasonCode, "$commandType $attribute $value")
                assertNull(rejection.event, "$commandType $attribute")
            }
        }
        assertEquals(0, state.outbox.size)
    }

    /**
     * Ein pseudonymisiertes Attribut zählt stets als Änderung: Mit dem gespeicherten Wert schreibt `UPDATE_OBJECT` eine
     * neue Version mit der gespeicherten Form, nie `NO_EFFECT`. Einen neuen Wert eines pseudonymisierten Attributs
     * schreibt der Befehl nicht: `PSEUDONYMIZATION_UNAVAILABLE` ist eine Abweisung ohne Ereignis.
     *
     * @spec SPEC-401 Nr. 1 e) (2)
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-440 Nr. 2 d)
     */
    @Test
    fun `ein pseudonymisiertes Attribut ist nie NO_EFFECT`() {
        seed("note", stored.id, mapOf("secret" to PseudonymizedValue(STORED_SECRET), "title" to TypedValue.Text("t")))

        val result = run(UPDATE, update("secret" to TypedValue.Text("geheim")))

        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, stored.id), result)
        assertEquals(2L, current().version)
        assertEquals(PseudonymizedValue(STORED_SECRET), current().properties["secret"])
        assertProcessEvent(state.audit.single(), "OBJECT_UPDATE", "EXECUTED")
        assertEquals(CommandResult.Outcome.APPLIED,
            run(UPDATE, update("secret" to TypedValue.Text("geheim"), "title" to TypedValue.Text("t"))).outcome)
        assertEquals(3L, current().version)

        val failure = rejected(UPDATE, update("secret" to TypedValue.Text("anders")))
        assertEquals("PSEUDONYMIZATION_UNAVAILABLE", failure.reasonCode)
        assertNull(failure.event)
        assertEquals(3L, current().version)
    }

    /**
     * Ein Wert eines eindeutigen Attributs, den ein anderes Objekt des Typs trägt, meldet der Objektport als
     * `UNIQUENESS_VIOLATED`; der Handler weist bei beiden Befehlen mit [CommandRejected] ohne Ereignis ab, ohne Objekt,
     * Ausgang und Audit. Derselbe Wert am Objekt, das ihn trägt, ist keine Verletzung.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-440 Nr. 3
     */
    @Test
    fun `ein vergebener eindeutiger Wert ist UNIQUENESS_VIOLATED als Abweisung ohne Ereignis`() {
        seed("note", stored.id, mapOf("code" to TypedValue.Text("A-1")))
        val holder = seed("note", UUID(0, 5), mapOf("code" to TypedValue.Text("B-2")))
        val outbox = state.outbox.size

        for ((commandType, fields) in listOf(
            CREATE to create("code" to TypedValue.Text("A-1")),
            UPDATE to update("code" to TypedValue.Text("A-1"), id = holder.id),
        )) {
            val rejection = rejected(commandType, fields)
            assertEquals("UNIQUENESS_VIOLATED", rejection.reasonCode, commandType)
            assertNull(rejection.event, commandType)
        }
        assertEquals(outbox, state.outbox.size)

        val result = run(UPDATE, update("code" to TypedValue.Text("A-1"), "title" to TypedValue.Text("neu")))
        assertEquals(CommandResult(CommandResult.Outcome.APPLIED, stored.id), result)
    }

    /**
     * Meldet der Objektspeicher beim Schreiben einen Versionskonflikt, weist `UPDATE_OBJECT` mit [CommandRejected]
     * `OBJECT_VERSION_CONFLICT` ohne Ereignis ab, ohne Objekt, Ausgang und Audit. Unter der Objektsperre tritt er
     * nicht auf; der Fall stellt ihn mit dem Speicher-Double.
     *
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-440 Nr. 3
     */
    @Test
    fun `ein Versionskonflikt des Speichers ist OBJECT_VERSION_CONFLICT als Abweisung ohne Ereignis`() {
        conflict = true
        val outbox = state.outbox.size

        val rejection = rejected(UPDATE, update("title" to TypedValue.Text("neu")))

        assertEquals("OBJECT_VERSION_CONFLICT", rejection.reasonCode)
        assertNull(rejection.event)
        assertEquals(outbox, state.outbox.size)
        assertEquals(1L, current().version)
    }

    /**
     * Ein verwalteter Typ ist `MANAGED_TYPE_WRITE_REJECTED`, ein Objekt, das fehlt oder zu einem anderen Typ gehört,
     * `OBJECT_NOT_FOUND`, ein unbekannter Typ, ein unbekanntes und ein berechnetes Attribut
     * `SCHEMA_VALIDATION_FAILED`; jede mit Ereignis `REJECTED` des Prozesses.
     *
     * @spec SPEC-401 Nr. 1 a)
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-401 Nr. 2 verwaltete Typen
     * @spec SPEC-123 e)
     */
    @Test
    fun `verwalteter Typ, fehlendes Objekt und unbekanntes Schema weisen mit Ereignis ab`() {
        val managed = component(managedType = "note")
        for ((commandType, fields) in listOf(CREATE to create("title" to TypedValue.Text("x")),
            UPDATE to update("title" to TypedValue.Text("x")))) {
            val rejection = rejected(commandType, fields, managed)
            assertEquals("MANAGED_TYPE_WRITE_REJECTED", rejection.reasonCode)
            val action = if (commandType == CREATE) "MANAGED_OBJECT_CREATE" else "MANAGED_OBJECT_UPDATE"
            assertProcessEvent(rejection.event, action, "REJECTED", "MANAGED_TYPE_WRITE_REJECTED")
        }
        for (fields in listOf(update("title" to TypedValue.Text("x"), id = UUID(0, 9)),
            update("title" to TypedValue.Text("x"), id = other.id))) {
            val rejection = rejected(UPDATE, fields)
            assertEquals("OBJECT_NOT_FOUND", rejection.reasonCode)
            assertProcessEvent(rejection.event, "OBJECT_UPDATE", "REJECTED", "OBJECT_NOT_FOUND")
        }
        val schema = listOf(
            CREATE to create("title" to TypedValue.Text("x"), typeId = "fremd"),
            UPDATE to update("title" to TypedValue.Text("x"), typeId = "fremd"),
            CREATE to create("unbekannt" to TypedValue.Text("x")),
            UPDATE to update("unbekannt" to TypedValue.Text("x")),
            CREATE to create("summary" to TypedValue.Text("x")),
            UPDATE to update("summary" to TypedValue.Text("x")),
        )
        for ((commandType, fields) in schema) {
            val rejection = rejected(commandType, fields)
            assertEquals("SCHEMA_VALIDATION_FAILED", rejection.reasonCode, "$fields")
            val action = if (commandType == CREATE) "OBJECT_CREATE" else "OBJECT_UPDATE"
            assertProcessEvent(rejection.event, action, "REJECTED", "SCHEMA_VALIDATION_FAILED")
        }
    }

    /**
     * Ein Feld außer `typeId`, `objectId` (allein bei `UPDATE_OBJECT`) und `properties.<attributeId>`, kein Feld
     * `properties.*` und Kennungen außerhalb ihrer Form sind `SCHEMA_VALIDATION_FAILED` ohne Ereignis, nie
     * `NO_EFFECT`.
     *
     * @spec SPEC-401 Nr. 1 e)
     */
    @Test
    fun `Felder ausserhalb der Form sind SCHEMA_VALIDATION_FAILED ohne Ereignis`() {
        val title = "title" to TypedValue.Text("alt")
        val cases = listOf(
            CREATE to create(title) + ("objectId" to TypedValue.Text(stored.id.toString())),
            UPDATE to update(title) + ("extra" to TypedValue.Text("x")),
            CREATE to create(),
            UPDATE to update(),
            UPDATE to update(title) - "objectId",
            UPDATE to update(title) + ("objectId" to TypedValue.Text("00000000-0000-0000-0000-00000000000A")),
            UPDATE to update(title) + ("objectId" to TypedValue.Integer(3)),
            CREATE to create(title) - "typeId",
            CREATE to create(title) + ("typeId" to TypedValue.Text("Note")),
            CREATE to create(title) + ("typeId" to TypedValue.Integer(1)),
            CREATE to create(title) + ("properties.Title" to TypedValue.Text("x")),
            CREATE to create(title) + ("properties." to TypedValue.Text("x")),
        )
        for ((commandType, fields) in cases) {
            val rejection = rejected(commandType, fields)
            assertEquals("SCHEMA_VALIDATION_FAILED", rejection.reasonCode, "$fields")
            assertNull(rejection.event, "$fields")
        }
    }

    /**
     * Zu eigenen Gunsten ist `OWN_ADVANTAGE_REJECTED` mit Ereignis und dem Rechtevermerk, ohne Objekt bzw. Änderung;
     * die Prüfung läuft auch bei `UPDATE_OBJECT` ohne Änderung, bevor der Befehl `NO_EFFECT` wäre. Für eine andere
     * Person wirkt derselbe Befehl.
     *
     * @spec SPEC-401 Nr. 2 Prüfung auf Vorteile
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `zu eigenen Gunsten ist OWN_ADVANTAGE_REJECTED, auch vor NO_EFFECT`() {
        advantage = true
        for ((commandType, fields) in listOf(CREATE to create("level" to TypedValue.Integer(5)),
            UPDATE to update("level" to TypedValue.Integer(5)))) {
            val rejection = rejected(commandType, fields)
            assertEquals("OWN_ADVANTAGE_REJECTED", rejection.reasonCode)
            val action = if (commandType == CREATE) "OBJECT_CREATE" else "OBJECT_UPDATE"
            assertProcessEvent(rejection.event, action, "REJECTED", "OWN_ADVANTAGE_REJECTED")
            assertEquals(AuditRightsChange(listOf("level"), emptyList()), rejection.event?.rightsChange)
        }
        val unchanged = rejected(UPDATE, update("level" to TypedValue.Integer(1)))
        assertEquals("OWN_ADVANTAGE_REJECTED", unchanged.reasonCode)
        assertEquals(3, checked.size)
        assertEquals(1, state.objects.values.count { it.typeId == "note" })

        advantage = false
        assertEquals(CommandResult.Outcome.APPLIED, run(UPDATE, update("level" to TypedValue.Integer(5))).outcome)
        assertEquals(TypedValue.Integer(5), current().properties["level"])
        assertProcessEvent(state.audit.single(), "OBJECT_UPDATE", "EXECUTED")
    }

    /**
     * Mit `unknown` führt kein Objektbefehl aus: `CAUSES_MISSING` mit Ereignis.
     *
     * @spec SPEC-402 Nr. 8
     */
    @Test
    fun `mit unknown ist ein Objektbefehl CAUSES_MISSING`() {
        val unknown = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(TRIGGER), unknown = true)
        for ((commandType, fields) in listOf(CREATE to create("title" to TypedValue.Text("x")),
            UPDATE to update("title" to TypedValue.Text("x")))) {
            val rejection = rejected(commandType, fields, with = unknown)
            assertEquals("CAUSES_MISSING", rejection.reasonCode)
            val action = if (commandType == CREATE) "OBJECT_CREATE" else "OBJECT_UPDATE"
            assertProcessEvent(rejection.event, action, "REJECTED", "CAUSES_MISSING")
        }
    }

    /**
     * Ein `MutationGuard` erhält die auslösenden Urheber und die geplante Objektänderung und weist mit seinem Code und
     * Ereignis ab.
     *
     * @spec SPEC-401 Nr. 2 MutationGuard
     */
    @Test
    fun `ein MutationGuard weist mit seinem Code ab`() {
        verdict = MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)

        val rejection = rejected(UPDATE, update("title" to TypedValue.Text("neu")))

        assertEquals("ACCESS_DENIED", rejection.reasonCode)
        assertProcessEvent(rejection.event, "OBJECT_UPDATE", "REJECTED", "ACCESS_DENIED")
        val (actors, change) = guarded.single()
        assertEquals(listOf(TRIGGER), actors)
        assertEquals(TypedValue.Text("neu"), change.objects.single().after?.properties?.get("title"))
    }

    /**
     * Ohne gebundene Prüfung weist ein aktives Modell eine Änderung mit `POLICY_UNAVAILABLE` ab; ohne Änderung bleibt
     * es `NO_EFFECT`, ohne aktives Modell wirkt der Befehl.
     *
     * @spec SPEC-386 Nr. 5
     * @spec SPEC-401 Nr. 3 e)
     */
    @Test
    fun `ohne gebundene Pruefung weist ein aktives Modell eine Aenderung ab`() {
        val unbound = component(bound = null)
        activeModel = RuleStandContent(RuleStand("policy", "1", "sha256:0", 1), "{}")
        for ((commandType, fields) in listOf(CREATE to create("title" to TypedValue.Text("x")),
            UPDATE to update("title" to TypedValue.Text("x")))) {
            val rejection = rejected(commandType, fields, unbound)
            assertEquals("POLICY_UNAVAILABLE", rejection.reasonCode)
            val action = if (commandType == CREATE) "OBJECT_CREATE" else "OBJECT_UPDATE"
            assertProcessEvent(rejection.event, action, "REJECTED", "POLICY_UNAVAILABLE")
        }
        assertEquals(CommandResult.Outcome.NO_EFFECT, run(UPDATE, update("title" to TypedValue.Text("alt")), unbound).outcome)

        activeModel = null
        assertEquals(CommandResult.Outcome.APPLIED, run(UPDATE, update("title" to TypedValue.Text("x")), unbound).outcome)
    }

    /**
     * Bei der Standwahl prüft `prepare` beide Befehle bis zum Rechtevergleich und schreibt weder Objekt noch Ereignis
     * noch Audit; erst `apply` schreibt. Ein vorbereitetes `NO_EFFECT` gibt `apply` ohne Schreiben zurück.
     *
     * @spec SPEC-401 Nr. 3 b) Vorbereitung schreibt nichts, Anwenden allein für den gewählten Kandidaten
     */
    @Test
    fun `Vorbereiten der Objektbefehle schreibt nichts, Anwenden schreibt`() {
        for ((commandType, fields) in listOf(CREATE to create("title" to TypedValue.Text("x")),
            UPDATE to update("title" to TypedValue.Text("x")))) {
            seed("note", stored.id, stored.properties)
            state.audit.clear()
            state.outbox.clear()
            val rows = state.objects.toMap()
            unitOfWork.execute(scope) { tx ->
                val handler = handler(component(), commandType)
                val title = ProcessFieldProvenance("title", emptyList(), emptyList(), emptyList())
                val prepared = handler.prepare(tx, context(), fields, listOf(title))
                assertEquals(rows, state.objects, commandType)
                assertEquals(emptyList<Any>(), state.audit, commandType)
                assertEquals(emptyList<Any>(), state.outbox, commandType)
                assertEquals(emptyList<Any>(), participated, commandType)
                assertEquals(CommandResult.Outcome.APPLIED, prepared.outcome, commandType)

                assertEquals(CommandResult.Outcome.APPLIED, handler.apply(tx, prepared).outcome, commandType)
                assertTrue(rows != state.objects, commandType)
                assertEquals(1, state.audit.size, commandType)
                assertEquals(1, state.outbox.size, commandType)
            }
            participated.clear()
            participantContext.clear()
        }

        unitOfWork.execute(scope) { tx ->
            val handler = handler(component(), UPDATE)
            val prepared = handler.prepare(tx, context(), update("title" to TypedValue.Text("x")), emptyList())
            assertEquals(CommandResult.Outcome.NO_EFFECT, prepared.outcome)
            val audit = state.audit.toList()
            assertEquals(CommandResult(CommandResult.Outcome.NO_EFFECT, stored.id), handler.apply(tx, prepared))
            assertEquals(audit, state.audit)
        }
    }

    /**
     * Die Sperrwahl des Rechtezählers: `ADVANCE`, wenn `UPDATE_OBJECT` ein gezähltes Attribut nennt oder
     * `CREATE_OBJECT` einen Typ mit gezähltem Attribut anlegt; sonst und ohne Modell `SHARED`, ebenso bei Feldern
     * außerhalb der Form. Eine andere Befehlsart nennt keine.
     *
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `die Sperrwahl folgt den genannten Attributen`() {
        val port = component()
        fun mode(commandType: String, fields: Map<String, ObjectValue>) = unitOfWork.execute(scope) { tx ->
            port.processCommands.objects.mode(tx, tenant, commandType, fields)
        }
        assertEquals(CounterMode.ADVANCE, mode(UPDATE, update("level" to TypedValue.Integer(2))))
        assertEquals(CounterMode.SHARED, mode(UPDATE, update("title" to TypedValue.Text("x"))))
        assertEquals(CounterMode.ADVANCE, mode(CREATE, create("title" to TypedValue.Text("x"))))
        assertEquals(CounterMode.SHARED, mode(UPDATE, update("level" to TypedValue.Integer(2)) - "objectId"))
        assertNull(mode("CREATE_RELATION", update("level" to TypedValue.Integer(2))))
        model = null
        assertEquals(CounterMode.SHARED, mode(UPDATE, update("level" to TypedValue.Integer(2))))
    }

    /**
     * Die Handler deklarieren allein `typeId` und bei `UPDATE_OBJECT` `objectId`, beide als Kandidaten der
     * Standwahl.
     *
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-401 Nr. 3 b)
     */
    @Test
    fun `die Handler deklarieren allein typeId und objectId`() {
        val typeId = FieldDeclaration("typeId", AttributeType.TEXT, true)
        val objectId = FieldDeclaration("objectId", AttributeType.UUID, true)
        assertEquals(
            listOf(CREATE to listOf(typeId), UPDATE to listOf(typeId, objectId)),
            ObjectProcessObjectCommands.DECLARATIONS.map { it.commandType to it.fields },
        )
        assertTrue(ObjectProcessObjectCommands.DECLARATIONS.all { it.candidate })
        assertEquals(ObjectProcessObjectCommands.DECLARATIONS.map { it.commandType to it.fields },
            component().processCommands.objects.handlers(null).map { it.commandType to it.fields })
    }

    /**
     * Ein aktiver Stand mit `UPDATE_OBJECT` lädt mit den Deklarationen der Objektbefehle, solange der Snapshot von
     * `typeId` das Attribut führt. Fehlt es nach der Aktivierung, ist der Stand nicht ladbar:
     * `RULE_SNAPSHOT_UNAVAILABLE`.
     *
     * @spec SPEC-401 Nr. 1 e) Schemaänderung zwischen Aktivierung und Ausführung
     * @spec SPEC-463 Nr. 5
     */
    @Test
    fun `ein Stand mit properties laedt nach einer Schemaaenderung nicht`() {
        val file = """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["note"],"rules":[],
            "processes":[{"id":"pflege","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},
            "steps":[{"stepId":"update","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
              "typeId":{"op":"literal","type":"TEXT","value":"note"},
              "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
              "properties":{"title":{"op":"literal","type":"TEXT","value":"neu"}}}}]}]}"""
        val declarations = ProcessDeclarations(ObjectProcessObjectCommands.DECLARATIONS)
        val withTitle = StubCatalog(listOf(note))
        withTitle.activate(tenant, file, declarations)
        val tx = object : Transaction {
            override val scope = this@ObjectProcessObjectCommandsTest.scope
        }
        assertEquals(1, RuleStands(withTitle, declarations).active(tx, tenant).size)

        val withoutTitle = StubCatalog(listOf(note.copy(
            propertyDefinitions = note.propertyDefinitions.filterNot { it.attributeId == "title" },
        )))
        withoutTitle.active.putAll(withTitle.active)
        val failure = assertThrows<BlfException> { RuleStands(withoutTitle, declarations).active(tx, tenant) }
        assertEquals(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE, failure.code)
    }

    /**
     * `UPDATE_OBJECT` liest das Bestehen des Objekts: `MutationGuard`, Rechtevergleich und Ereignis tragen die Urheber
     * seiner Position `$id` mit denen des Kontexts. `CREATE_OBJECT` liest keinen Stand und trägt allein die des
     * Kontexts.
     *
     * @spec SPEC-402 Nr. 7 f) `$id` des Objekts
     * @spec SPEC-402 Nr. 7 c) (3)
     */
    @Test
    fun `UPDATE_OBJECT traegt die Urheber von id, CREATE_OBJECT allein die des Kontexts`() {
        val creator = ActorRecord("https://idp.example", "angelegt")
        state.standCauses[tenant to StandKey.Position("note", stored.id)] =
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(creator))
        val own = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(TRIGGER))
        for ((command, fields, expected) in listOf(
            Triple(UPDATE, update("level" to TypedValue.Integer(5)), setOf(TRIGGER, creator)),
            Triple(CREATE, create("level" to TypedValue.Integer(5)), setOf(TRIGGER)),
        )) {
            listOf(checked, guarded, state.outbox).forEach { it.clear() }
            assertEquals(CommandResult.Outcome.APPLIED, run(command, fields, with = own).outcome, command)
            assertEquals(expected, guarded.single().first.toSet(), command)
            assertEquals(expected, checked.single().second.toSet(), command)
            assertEquals(setOf(expected), state.outbox.map { it.second.causes.actors }.toSet(), command)
        }
    }

    /**
     * `UPDATE_OBJECT` mit `NO_EFFECT` vereinigt die Urheber jeder genannten Position, ohne Version, Ereignis und Audit;
     * eine nicht genannte Position bleibt ohne Eintrag. `prepare` allein schreibt nichts.
     *
     * @spec SPEC-402 Nr. 7 b) Befehl ohne Wirkung schreibt den verlangten Stand
     */
    @Test
    fun `UPDATE_OBJECT ohne Aenderung vereinigt die Urheber der genannten Positionen`() {
        val level = tenant to StandKey.Position("note", stored.id, "level")
        val title = tenant to StandKey.Position("note", stored.id, "title")
        val port = component()
        val outcome = unitOfWork.execute(scope) { tx ->
            val handler = handler(port, UPDATE)
            val prepared = handler.prepare(tx, context(), update("level" to TypedValue.Integer(1)), emptyList())
            assertNull(state.standCauses[level])
            handler.apply(tx, prepared).outcome
        }
        assertEquals(CommandResult.Outcome.NO_EFFECT, outcome)
        assertEquals(causes, state.standCauses[level])
        assertNull(state.standCauses[title])
        assertEquals(stored, current())
        assertEquals(0, state.outbox.size + state.audit.size)
    }

    /**
     * Trägt `$id` des Objekts `unknown`, ist `UPDATE_OBJECT` `CAUSES_MISSING` mit Ereignis und ohne Wirkung.
     *
     * @spec SPEC-402 Nr. 7 i)
     * @spec SPEC-402 Nr. 8
     */
    @Test
    fun `UPDATE_OBJECT an einem Objekt ohne bekannte Urheber ist CAUSES_MISSING`() {
        state.standCauses.remove(tenant to StandKey.Position("note", stored.id))
        val rejection = rejected(UPDATE, update("level" to TypedValue.Integer(5)))
        assertEquals("CAUSES_MISSING", rejection.reasonCode)
        assertProcessEvent(rejection.event, "OBJECT_UPDATE", "REJECTED", "CAUSES_MISSING")
        assertEquals(stored, current())
    }

    /** Regulär gebundener Paketstand und Handler mit gemeinsamem Katalog und Objektspeicher. */
    internal fun evaluateLiteralUpdate(): Pair<CommandResult, ObjectInstance> {
        val declarations = ProcessDeclarations(ObjectProcessObjectCommands.DECLARATIONS)
        val file = """{"formatVersion":"1","packageId":"paket","version":"1.2.0","schemaRefs":["note"],"rules":[],
            "processes":[{"id":"pflegen","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},
            "steps":[{"stepId":"pflege","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
              "typeId":{"op":"literal","type":"TEXT","value":"note"},
              "objectId":{"op":"attr","source":"resource","name":"${'$'}id"},
              "properties":{"due":{"op":"literal","type":"DATE","value":"2026-02-28"},
                "at":{"op":"literal","type":"DATETIME","value":"2026-02-28T01:02:03.000001Z"},
                "kind":{"op":"literal","type":"ENUM","value":"a"}}}}]}]}"""
        val stand = stub.activate(tenant, file, declarations)
        val evaluation = ProcessStepEvaluation(
            RuleStands(catalog, declarations), objects, UnusedRelations, InMemoryStandCauses(state),
        )
        val ref = StepRef(stand.packageId, stand.version, stand.digest, "pflegen", "pflege")
        val port = component()
        val result = unitOfWork.execute(scope) { tx ->
            val inputs = evaluation.evaluate(tx, tenant, ref, stored.id, emptyMap(), "korrelation")
            handler(port, UPDATE).execute(tx, context(), inputs.values)
        }
        val read = unitOfWork.execute(scope) { tx -> checkNotNull(objects.find(tx, tenant, "note", stored.id, forUpdate = false)) }
        return result to read
    }

    private fun decimal(value: String) = ObjectValue.Decimal(BigDecimal(value))

    private companion object {
        const val CREATE = "CREATE_OBJECT"
        const val UPDATE = "UPDATE_OBJECT"
        const val STORED_SECRET = "D1.gespeichert.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        val TRIGGER = ActorRecord("https://idp.example", "ausloesend", UUID(0, 1), UUID(0, 101))
        val CREATOR = ActorRecord(
            "https://idp.example", "erstellend", UUID(0, 4), UUID(0, 104),
            onlyBy = OnlyBy.OwnAssignment("anfrage"),
        )
    }
}
