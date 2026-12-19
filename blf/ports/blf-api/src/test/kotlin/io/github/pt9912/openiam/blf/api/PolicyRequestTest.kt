package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/**
 * Welche `PolicyRequest` sich bilden lässt (SPEC-382 Nr. 1 h)): `explicit` allein bei `attribute.*` und `relation.*`,
 * und eine Frage `relation.*` nennt `relationTypeId` und `targetId`. Eine andere Form ist ein Programmfehler
 * (`IllegalArgumentException`), keine Entscheidung.
 *
 * @spec SPEC-382 Nr. 1 h) Form der Anfrage
 * @spec SPEC-385 Nr. 7 c) explicit und Relationsfrage ohne Ziel lassen sich nicht bilden
 */
class PolicyRequestTest {
    private val subject = Subject(Principal("https://idp.example", "operator", "USER"), emptySet())
    private val target = UUID(0, 21)
    private val document = Resource(ResourceKind.OBJECT, "document", UUID(0, 11))

    private fun request(action: String, resource: Resource) =
        PolicyRequest(TenantId("t1"), action, subject, null, resource)

    private fun relation(relationTypeId: String? = "document_unit", targetId: UUID? = target, explicit: Boolean) =
        document.copy(relationTypeId = relationTypeId, targetId = targetId, explicit = explicit)

    /**
     * Mit `explicit` bilden sich die Fragen `attribute.read`, `attribute.write`, `relation.create` und
     * `relation.delete`; `object.read`, `object.create`, `calculated.value.read` und `campaign.manage` weist das Bilden
     * ab. Ohne `explicit` bildet sich jede dieser Fragen.
     */
    @Test
    fun `explicit allein bei attribute und relation`() {
        val attribute = { explicit: Boolean -> document.copy(attributeId = "name", explicit = explicit) }
        val record = { explicit: Boolean ->
            Resource(ResourceKind.RECORD, null, recordKind = RecordKind.CAMPAIGN, recordId = "c1", explicit = explicit)
        }
        val newObject = { explicit: Boolean -> Resource(ResourceKind.NEW, "document", explicit = explicit) }
        val allowed = listOf(
            "attribute.read" to attribute, "attribute.write" to attribute,
            "relation.create" to { explicit: Boolean -> relation(explicit = explicit) },
            "relation.delete" to { explicit: Boolean -> relation(explicit = explicit) },
        )
        val refused = listOf(
            "object.read" to { explicit: Boolean -> document.copy(explicit = explicit) },
            "object.create" to newObject,
            "calculated.value.read" to attribute,
            "campaign.manage" to record,
        )
        for ((action, resource) in allowed + refused) {
            assertEquals(action, request(action, resource(false)).action, "$action ohne explicit")
        }
        for ((action, resource) in allowed) {
            assertEquals(true, request(action, resource(true)).resource.explicit, "$action mit explicit")
        }
        for ((action, resource) in refused) {
            assertThrows<IllegalArgumentException>("$action mit explicit") { request(action, resource(true)) }
        }
    }

    /**
     * Eine Frage `relation.create` bzw. `relation.delete` ohne `targetId`, ohne `relationTypeId` oder ohne beide weist
     * das Bilden ab, mit und ohne `explicit`; mit beiden Angaben bildet sie sich.
     */
    @Test
    fun `Relationsfrage ohne Art oder Ziel laesst sich nicht bilden`() {
        for (action in listOf("relation.create", "relation.delete")) for (explicit in listOf(false, true)) {
            val complete = request(action, relation(explicit = explicit))
            assertEquals(target, complete.resource.targetId, "$action mit Art und Ziel")
            val incomplete = listOf(
                "ohne targetId" to relation(targetId = null, explicit = explicit),
                "ohne relationTypeId" to relation(relationTypeId = null, explicit = explicit),
                "ohne beide" to relation(relationTypeId = null, targetId = null, explicit = explicit),
            )
            for ((what, resource) in incomplete) {
                val label = "$action $what, explicit $explicit"
                assertThrows<IllegalArgumentException>(label) { request(action, resource) }
            }
        }
    }
}
