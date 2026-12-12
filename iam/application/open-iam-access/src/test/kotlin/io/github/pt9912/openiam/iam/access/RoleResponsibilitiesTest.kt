package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.iam.access.AccessMemory.Companion.text
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/**
 * [RoleResponsibilities] über dem gebundenen Double von `ObjectStore` (SPEC-388 Nr. 1 e)). Die Zuordnung eines
 * Owner-Principals liefert [owners] für jeden Principal als dieselbe aktive Identität.
 */
class RoleResponsibilitiesTest {
    private val memory = AccessMemory()
    private val owner = Actor("https://idp.example", "ä-owner")
    private val identity = UUID.randomUUID()
    private val owners = RoleOwnerSource { _, _, _, _ -> Responsible(identity, false) }
    private val responsibilities = RoleResponsibilities(memory.objects, owners)

    @Test
    fun `Owner-Paare verlangen die kanonische Schreibweise`() {
        val tenant = TenantId("tenant-owner")
        val role = UUID.randomUUID()
        val nonCanonical = CanonicalJson.write(listOf(owner.issuer, owner.principalId)).replaceFirst(",", ", ")
        memory.write(tenant) { tx ->
            memory.addObject(tx, tenant, AssignmentGate.IDENTITY, identity, emptyMap())
            memory.addObject(tx, tenant, AssignmentGate.ROLE, role, mapOf(
                "name" to text(role), "description" to text("Testrolle"),
                "permissions" to ObjectValue.TextList(listOf("p-read")),
                "owners" to ObjectValue.TextList(listOf(nonCanonical)),
                "approvalRequired" to TypedValue.Bool(true),
                "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
                "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
            ))
        }
        val exception = assertThrows(BlfException::class.java) {
            memory.write(tenant) { tx -> responsibilities.ownersOf(tx, tenant, role.toString()) }
        }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, exception.code)
    }
}
