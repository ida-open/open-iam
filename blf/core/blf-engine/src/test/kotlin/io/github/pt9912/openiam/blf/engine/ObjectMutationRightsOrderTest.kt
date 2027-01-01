package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Protokollierte Phasen und Fachstand einer Änderung über den Objektport mit erzwungener Vorteileprüfung. */
class ObjectMutationRightsOrderTest {
    private val tenant = TenantId("t")
    private val state = InMemoryState().apply { tenants += tenant }
    private val phases = mutableListOf<String>()
    private val base = PermissionAuthorization(state)
    private var authorizationModel: ModelStand? = null
    private val authorization = object : AuthorizationStep by base, MutationAuthorizationStep {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) =
            base.authorize(tx, caller, questions).map { it.copy(model = authorizationModel) }

        override fun beginMutation(tx: Transaction, context: SecurityContext): Caller {
            phases += "Mandant"
            return base.resolve(tx, context, LockMode.SHARED)
        }

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
            phases += "Principal"
            return MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
        }
    }
    private val memory = InMemoryObjects(state)
    private val objects = object : ObjectStore by memory {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            memory.find(tx, tenantId, typeId, objectId, forUpdate).also { phases += "Objekt" }
    }
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?):
            Long {
            requireOwnTenant(tx, tenantId)
            assertEquals(CounterKey.Rights, counter)
            phases += "Rechtezähler $mode"
            return 0
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }
    private val participant = object : MutationParticipant {
        override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
            requireOwnTenant(tx, tenantId)
            phases += "Teilnehmersperre"
        }

        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            requireOwnTenant(tx, tenantId)
            phases += "Mitschreiben"
            state.participated += changes.map { tenantId to it }
        }
    }
    private var permit = true
    private val guard = testGuard { _, _, _ ->
        phases += "MutationGuard"
        if (permit) MutationVerdict.Allow else MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)
    }
    private var advantage = false
    private var refusal = ErrorCode.OWN_ADVANTAGE_REJECTED
    private var evaluatedActors = setOf(0)
    private var answers = emptyList<AuditEvaluation>()
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
            phases += "Rechte öffnen"
            return object : RightsChangeHandle {}
        }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            phases += "Rechte prüfen"
            return if (advantage) RightsCheck.Reject(refusal, answers) else RightsCheck.Allow(evaluatedActors, answers)
        }
    }
    private val snapshot = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private val catalog = StubCatalog(listOf(snapshot))
    private val stands = RuleStands(catalog, ProcessDeclarations(emptyList()))
    private val model = ObjectMutationModel(
        ModelStand("policy", "1", 1), setOf(CalculatedAttributeRef("note", "title")), emptySet(),
    )
    private val rights = ObjectMutationRights(
        stands,
        { tx, tenant -> requireOwnTenant(tx, tenant); model },
        { tx, tenant -> requireOwnTenant(tx, tenant); RecalculationRights(null, emptyMap()) },
        rightsGuard,
    )
    private val port = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), catalog, listOf(participant), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        tenants = state.activeTenants(),
        counters = counters, guards = listOf(guard), rightsMutation = rights, versionProvenance = memory,
        standCauses = InMemoryStandCauses(state), validations = ObjectValidations(stands),
    )
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.create", "object.read", "object.update"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    private fun created(): ObjectWriteResult =
        port.create(caller, ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("Alt")))).also {
            phases.clear()
        }

    private fun update(created: ObjectWriteResult, expectedVersion: Long = created.version) =
        ObjectUpdate("update", "note", created.objectId, expectedVersion, mapOf("title" to TypedValue.Text("Neu")))

    private val opening = listOf("Rechtezähler ADVANCE", "Mandant", "Teilnehmersperre", "Principal")

    /** Erwarteter geteilter Rechtezähler nach der fachlichen Abweisung (SPEC-442 Nr. 1 c)). */
    private val auditTransaction = listOf("Rechtezähler SHARED")

    /**
     * Der vorbereitete Rechtezähler geht dem Öffnen voraus. Das Objekt wird danach gelesen, der `MutationGuard`
     * läuft, die Vorteileprüfung folgt und der Teilnehmer schreibt mit.
     *
     * @spec SPEC-440 Nr. 5 a), d), i), k) und l) Aufrufreihenfolge bei der erfolgreichen Änderung
     */
    @Test
    fun `zulässige Änderung öffnet vor dem Objekt und prüft nach Version und MutationGuard`() {
        val created = created()
        assertEquals(2L, port.update(caller, update(created)).version)
        assertEquals(
            opening + listOf("Rechte öffnen", "Objekt", "MutationGuard", "Rechte prüfen", "Mitschreiben"),
            phases,
        )
    }

    /**
     * Der Aufruf endet bei der veralteten Version. Das Phasenprotokoll endet am Lesen des Objekts.
     *
     * @spec SPEC-440 Nr. 5 d), g) und k) Versionsabweisung vor der Rechteprüfung
     */
    @Test
    fun `veraltete Version endet vor der Rechteprüfung`() {
        val created = created()
        advantage = true
        val failure = assertThrows<BlfException> { port.update(caller, update(created, expectedVersion = 0)) }
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
        assertEquals(opening + listOf("Rechte öffnen", "Objekt"), phases)
    }

    /**
     * Nach der Abweisung des `MutationGuard` folgt im Protokoll die geteilte Rechtezählersperre.
     *
     * @spec SPEC-440 Nr. 5 d), i) und k) Abweisung des MutationGuard vor der Rechteprüfung
     * @spec SPEC-442 Nr. 1 c) Geteilter Rechtezähler nach Abweisung
     */
    @Test
    fun `Abweisung des MutationGuard endet vor der Rechteprüfung`() {
        val created = created()
        advantage = true
        permit = false
        val failure = assertThrows<BlfException> { port.update(caller, update(created)) }
        assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
        assertEquals(opening + listOf("Rechte öffnen", "Objekt", "MutationGuard") + auditTransaction, phases)
    }

    /**
     * Die Vorteileprüfung weist die Objektänderung ab. Objekte, Historie, Outbox, Mitschreiben und Aufzeichnung
     * bleiben unverändert. Das Audit hält Abweisungsgrund und Kennung des rechtewirksamen Attributs.
     *
     * @spec SPEC-440 Nr. 5 i), k) und l) Abweisung nach MutationGuard, ausbleibendes Mitschreiben
     * @spec SPEC-442 Nr. 1 b) und c) Unveränderte Vergleichsbestände, geteilte Sperre und Auditgrund
     */
    @Test
    fun `Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit`() {
        val created = created()
        val objectsBefore = state.objects.toMap()
        val outboxBefore = state.outbox.toList()
        val participatedBefore = state.participated.toList()
        val commandsBefore = state.commands.toMap()
        val historyBefore = state.history.toList()
        advantage = true
        val failure = assertThrows<BlfException> { port.update(caller, update(created)) }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code)
        assertEquals(
            opening + listOf("Rechte öffnen", "Objekt", "MutationGuard", "Rechte prüfen") + auditTransaction, phases,
        )
        assertEquals(objectsBefore, state.objects)
        assertEquals(outboxBefore, state.outbox)
        assertEquals(participatedBefore, state.participated)
        assertEquals(commandsBefore, state.commands)
        assertEquals(historyBefore, state.history)
        val audit = state.audit.last()
        assertEquals(listOf("REJECTED", "OWN_ADVANTAGE_REJECTED"), listOf(audit.outcome, audit.reasonCode))
        assertEquals(AuditRightsChange(listOf("title"), emptyList()), audit.rightsChange)
    }

    /** Eine Regel an `note`: [title] weist ab, jeder andere Titel ist zulässig. */
    private fun forbid(title: String) = catalog.activate(tenant, """{"formatVersion":"1","packageId":"check",
        "version":"1","schemaRefs":["note"],"rules":[{"ruleId":"title","typeId":"note","when":{"op":"eq","args":[
        {"op":"attr","source":"resource","name":"title"},{"op":"literal","type":"TEXT","value":"$title"}]},
        "effect":{"kind":"REJECT","code":"Denied"}}]}""")

    private val checkStand = AuditEvaluation("check", "1", matchedRuleIds = emptyList())
    private val modelStand = AuditEvaluation("policy", "1", matchedRuleIds = emptyList())

    /**
     * Wächter, Validierung und Vorteileprüfung weisen zugleich ab; es gewinnt der Wächter, ohne ihn die Validierung.
     *
     * @spec SPEC-440 Nr. 5 i), j) und k) Validierung nach MutationGuard und vor der Rechteprüfung
     */
    @Test
    fun `eine Validierung laeuft nach dem MutationGuard und vor der Rechteprüfung`() {
        val created = created()
        forbid("Neu")
        advantage = true
        permit = false
        assertEquals(ErrorCode.ACCESS_DENIED,
            assertThrows<BlfException> { port.update(caller, update(created)) }.code)
        assertNull(state.audit.last().evaluations)
        permit = true
        phases.clear()
        assertEquals(ErrorCode.VALIDATION_RULE_REJECTED,
            assertThrows<BlfException> { port.update(caller, update(created)) }.code)
        assertEquals(opening + listOf("Rechte öffnen", "Objekt", "MutationGuard") + auditTransaction, phases)
        assertEquals(listOf(checkStand.copy(matchedRuleIds = listOf("title"))), state.audit.last().evaluations)
    }

    /**
     * Die Vorteileprüfung nennt ihr Modell, wo sie danach entschieden hat; die Validierungen davor stehen daneben.
     *
     * @spec SPEC-123 Ausgewertete Regeln a) und c) Prüfung auf eigene Vorteile, abgewiesene Änderung
     */
    @Test
    fun `das Ereignis der Vorteileprüfung führt Validierungen und Modell`() {
        val created = created()
        forbid("Alt")
        advantage = true
        val expected = mapOf(
            ErrorCode.OWN_ADVANTAGE_REJECTED to listOf(checkStand, modelStand),
            ErrorCode.POLICY_LIMIT_EXCEEDED to listOf(checkStand, modelStand),
            ErrorCode.POLICY_UNAVAILABLE to listOf(checkStand),
        )
        for ((code, evaluations) in expected) {
            answers = evaluations.drop(1)
            refusal = code
            assertEquals(code, assertThrows<BlfException> { port.update(caller, update(created)) }.code)
            assertEquals(code.name to evaluations, state.audit.last().let { it.reasonCode to it.evaluations })
        }
        authorizationModel = ModelStand("policy", "1", 1)
        val preview = AuditEvaluation("calc", "3", matchedRuleIds = listOf("compute"))
        val failed = preview.copy(matchedRuleIds = emptyList())
        answers = listOf(modelStand, preview, failed, failed)
        val combined = listOf(preview, failed, failed, checkStand, modelStand)
        for (code in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.ACCESS_DENIED, ErrorCode.OWN_ADVANTAGE_REJECTED,
                ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            refusal = code
            val expectedCode = if (code == ErrorCode.ACCESS_DENIED) ErrorCode.POLICY_UNAVAILABLE else code
            assertEquals(expectedCode, assertThrows<BlfException> { port.update(caller, update(created)) }.code)
            val rejected = state.audit.last()
            assertEquals("REJECTED" to expectedCode.name, rejected.outcome to rejected.reasonCode)
            assertEquals(combined, rejected.evaluations)
        }
        advantage = false
        port.update(caller, update(created))
        assertEquals(combined, state.audit.last().evaluations)
        authorizationModel = null
        answers = emptyList()
        evaluatedActors = emptySet()
        val later = mapOf("title" to TypedValue.Text("Neuer"))
        port.update(caller, ObjectUpdate("later", "note", created.objectId, 2, later))
        assertEquals(listOf(checkStand), state.audit.last().evaluations)
    }
}
