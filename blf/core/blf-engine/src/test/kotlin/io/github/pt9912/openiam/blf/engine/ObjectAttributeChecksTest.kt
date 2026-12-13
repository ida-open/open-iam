package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectCreation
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

/**
 * Attributfragen des Objektports bei aktivem Modell (SPEC-440 Nr. 5): `get` fragt `object.read` und je Attribut
 * `attribute.read`, und `HIDE` lässt das Attribut weg (SPEC-126); `create` fragt je gesetztem Attribut
 * `attribute.write` mit `NEW` (SPEC-385 Nr. 7).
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
    private val authorization = object : AuthorizationStep by base {
        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
            asked += questions
            return questions.map {
                if (it.action == "attribute.read" && it.resource.attributeId in hidden) {
                    PolicyDecision(PolicyDecision.Outcome.HIDE)
                } else PolicyDecision(PolicyDecision.Outcome.ALLOW)
            }
        }
    }
    private val checked = component(true)
    private val plain = component(false)

    private fun component(attributeChecks: Boolean) = ObjectComponent(
        InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), StubCatalog(listOf(snapshot)), listOf(RecordingParticipant(state)), { Instant.EPOCH },
        ledger = InMemoryLedger(state), counters = SharedCounter, modelAttributeChecks = attributeChecks,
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

    /** SPEC-385 Nr. 7: Je gesetztem Attribut eine Frage `attribute.write` mit `NEW`, nach der Kennung geordnet. */
    @Test
    fun `create fragt je gesetztem Attribut attribute_write in Reihenfolge der Kennung`() {
        created()
        val writes = asked.filter { it.action == "attribute.write" }
        assertEquals(listOf("email", "name", "phone"), writes.map { it.resource.attributeId })
        assertEquals(setOf(ResourceKind.NEW), writes.map { it.resource.kind }.toSet())
        asked.clear()
        plain.create(context, ObjectCreation("c-2", "identity", values))
        assertEquals(emptyList<Question>(), asked.filter { it.action == "attribute.write" })
    }

    /** SPEC-440 Nr. 5, SPEC-126: `HIDE` lässt ein Attribut weg, die übrigen und das Objekt bleiben. */
    @Test
    fun `get laesst ein Attribut mit HIDE weg und fragt jedes in Reihenfolge der Kennung`() {
        val id = created()
        asked.clear()
        hidden = setOf("email")
        val read = checked.get(context, "identity", id)
        assertEquals(mapOf("name" to TypedValue.Text("Ada"), "phone" to TypedValue.Text("1")), read.properties)
        val reads = asked.filter { it.action == "attribute.read" }
        assertEquals(listOf("email", "name", "phone"), reads.map { it.resource.attributeId })
        assertEquals(setOf(id), reads.map { it.resource.objectId }.toSet())
        assertEquals(listOf("object.read"), asked.map { it.action }.filter { it == "object.read" })
        hidden = values.keys
        assertEquals(emptyMap<String, Any>(), checked.get(context, "identity", id).properties)
        hidden = emptySet()
        assertEquals(3, checked.get(context, "identity", id).properties.size)
    }

    /** SPEC-440 Nr. 5: Ohne aktives Modell fragt `get` kein Attribut und zeigt alle. */
    @Test
    fun `get ohne Attributpruefung fragt kein Attribut und laesst nichts weg`() {
        val id = created()
        asked.clear()
        hidden = setOf("email")
        assertEquals(3, plain.get(context, "identity", id).properties.size)
        assertEquals(emptyList<Question>(), asked.filter { it.action == "attribute.read" })
    }
}
