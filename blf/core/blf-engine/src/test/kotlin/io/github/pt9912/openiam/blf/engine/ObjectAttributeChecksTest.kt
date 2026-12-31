package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationDenied
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Attributfragen des Objektports bei jeder Umsetzung der Policy: `get` fragt `object.read` und je Attribut
 * `attribute.read`, `create` je gesetztem Attribut `attribute.write` mit `NEW`.
 *
 * @spec SPEC-440 Nr. 4 a)
 */
class ObjectAttributeChecksTest {
    private val tenant = TenantId("a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val snapshot = SchemaSnapshot(
        "identity", "", listOf(
            PropertyDefinition("name", DataType.TEXT), PropertyDefinition("email", DataType.TEXT),
            PropertyDefinition("phone", DataType.TEXT),
        ), emptyList(),
    )
    private val base = PermissionAuthorization(state)
    private val asked = mutableListOf<Question>()
    private var hidden = setOf<String>()
    private var refusal = PolicyDecision(PolicyDecision.Outcome.HIDE)
    private var deniedAction: String? = null
    private val authorization = object : AuthorizationStep by base {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
            asked += questions
            if (questions.any { it.action == deniedAction }) throw AuthorizationDenied(ModelStand("modell", "1", 1))
            return questions.map {
                if (it.action == "attribute.read" && it.resource.attributeId in hidden) {
                    refusal
                } else PolicyDecision(PolicyDecision.Outcome.ALLOW)
            }
        }
    }
    private val checked = ObjectComponent(
        InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), StubCatalog(listOf(snapshot)), listOf(RecordingParticipant(state)), { Instant.EPOCH },
        ledger = InMemoryLedger(state), counters = SharedCounter,
    )

    private val context = SecurityContext(
        principalId = "p1", principalType = "USER", issuer = "https://idp.example", tenantId = "a", identityId = null,
        permissions = setOf("object.create", "object.read"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    private val values = mapOf(
        "phone" to TypedValue.Text("1"), "name" to TypedValue.Text("Ada"), "email" to TypedValue.Text("a@b"),
    )

    private fun created() = checked.create(context, ObjectCreation("c-1", "identity", values)).objectId

    /**
     * Nach `object.create` fragt das Framework je gesetztem Attribut `attribute.write` mit `NEW`. Die
     * Reihenfolge vergleicht dieser Fall nicht.
     *
     * @spec SPEC-385 Nr. 7
     */
    @Test
    fun `create fragt je gesetztem Attribut attribute_write mit NEW`() {
        created()
        val writes = asked.filter { it.action == "attribute.write" }
        assertEquals(setOf("email", "name", "phone"), writes.map { it.resource.attributeId }.toSet())
        assertEquals(setOf(ResourceKind.NEW), writes.map { it.resource.kind }.toSet())
    }

    /**
     * `HIDE` lässt das Attribut in der Antwort weg, die übrigen werden geliefert.
     *
     * @spec SPEC-126
     * @spec SPEC-440 Nr. 4 a)
     */
    @Test
    fun `get laesst ein Attribut mit HIDE weg und fragt jedes Attribut`() {
        val id = created()
        asked.clear()
        hidden = setOf("email")
        val read = checked.get(context, "identity", id)
        assertEquals(mapOf("name" to TypedValue.Text("Ada"), "phone" to TypedValue.Text("1")), read.properties)
        val reads = asked.filter { it.action == "attribute.read" }
        assertEquals(setOf("email", "name", "phone"), reads.map { it.resource.attributeId }.toSet())
        assertEquals(setOf(id), reads.map { it.resource.objectId }.toSet())
        assertEquals(listOf("object.read"), asked.map { it.action }.filter { it == "object.read" })
        hidden = values.keys
        assertEquals(emptyMap<String, Any>(), checked.get(context, "identity", id).properties)
        hidden = emptySet()
        assertEquals(3, checked.get(context, "identity", id).properties.size)
    }

    /**
     * Gibt ein eigener Autorisierungsschritt `DENY` als Entscheidung zurück, statt eine Ausnahme zu werfen, verweigert
     * das den ganzen Abruf; das Attribut fehlt nicht nur. `FAILED` behält seinen Code.
     *
     * @spec SPEC-126
     */
    @Test
    fun `get verweigert den Abruf bei DENY und FAILED eines eigenen Autorisierungsschritts`() {
        val id = created()
        hidden = setOf("email")
        val limit = ErrorCode.POLICY_LIMIT_EXCEEDED
        for ((decision, code) in listOf(PolicyDecision(PolicyDecision.Outcome.DENY) to ErrorCode.ACCESS_DENIED,
            PolicyDecision(PolicyDecision.Outcome.FAILED, limit) to limit)) {
            refusal = decision
            assertEquals(code, assertThrows<BlfException> { checked.get(context, "identity", id) }.code)
        }
    }

    /**
     * Wirft der Autorisierungsschritt bei einem Leserecht eine Abweisung mit Modellstand, erhält der Aufrufer von `get`
     * und `update` `ACCESS_DENIED` ohne ihn.
     *
     * @spec SPEC-126
     */
    @Test
    fun `eine Abweisung am Leserecht nennt keinen Modellstand`() {
        val id = created()
        val change = ObjectUpdate("u-1", "identity", id, 1, mapOf("name" to TypedValue.Text("Eva")))
        for (action in listOf("object.read", "attribute.read")) {
            deniedAction = action
            for (call in listOf({ checked.get(context, "identity", id) }, { checked.update(context, change) })) {
                val failure = assertThrows<BlfException>(action) { call() }
                assertEquals(ErrorCode.ACCESS_DENIED, failure.code, action)
                assertEquals(BlfException::class, failure::class, action)
            }
        }
    }

    /**
     * Die Komposition bindet einen Anwendungsfall des führenden Moduls an den Eingang der Object-Komponente: Der
     * gebundene Eingang legt das Objekt des Typs mit den Werten des Moduls an.
     *
     * @spec SPEC-440 Nr. 6
     */
    @Test
    fun `ein gebundener Eingang eines Moduls legt das Objekt seines Typs an`() {
        var bound: BoundObjectCreator? = null
        ObjectComponent(
            InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)), authorization,
            InMemoryAudit(state), StubCatalog(listOf(snapshot)), listOf(RecordingParticipant(state)), { Instant.EPOCH },
            ledger = InMemoryLedger(state), counters = SharedCounter,
            moduleCreations = listOf(ModuleObjectCreation("identity", "identity.create") { bound = it }),
        )
        val creator = checkNotNull(bound)
        val result = creator.create(context, "c-3", values)
        val stored = state.objects.getValue(Triple(TenantId("a"), "identity", result.objectId))
        assertEquals(setOf("name", "email", "phone"), stored.properties.keys)
    }

    /**
     * Die Anlage eines verwalteten Typs über den gebundenen Eingang wiederholt ihr Ergebnis allein mit dem Recht, das
     * das Modul nennt.
     *
     * @spec SPEC-443 Nr. 4
     */
    @Test
    fun `die Wiederholung einer Anlage des Moduls braucht dessen Recht`() {
        var bound: BoundObjectCreator? = null
        ObjectComponent(
            InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)), authorization,
            InMemoryAudit(state), StubCatalog(listOf(snapshot)), listOf(RecordingParticipant(state)), { Instant.EPOCH },
            ledger = InMemoryLedger(state), counters = SharedCounter, isManagedType = { it == "identity" },
            moduleCreations = listOf(ModuleObjectCreation("identity", "identity.create", MANAGE) { bound = it }),
        )
        val creator = checkNotNull(bound)
        val result = creator.create(context, "c-4", values)
        assertEquals(result, creator.create(context, "c-4", values))
        deniedAction = MANAGE
        assertEquals(ErrorCode.ACCESS_DENIED,
            assertThrows<BlfException> { creator.create(context, "c-4", values) }.code)
    }

    private companion object {
        const val MANAGE = "identity.manage"
    }
}
