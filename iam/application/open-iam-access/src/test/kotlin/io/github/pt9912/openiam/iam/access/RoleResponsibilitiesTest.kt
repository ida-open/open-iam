package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.iam.access.AccessMemory.Companion.text
import java.util.Locale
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

    /** @spec SPEC-388 Nr. 1 e) (3) */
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

    /** @spec SPEC-388 Nr. 1 e) (3) */
    @Test
    fun `fehlende und leere Owner sind Fehler im Lesestand`() {
        for ((index, invalid) in listOf(null, ObjectValue.TextList(emptyList())).withIndex()) {
            val tenant = TenantId("invalid-roles-$index")
            val subject = UUID.randomUUID()
            val role = UUID.randomUUID()
            memory.write(tenant) { tx -> memory.addObject(tx, tenant, AssignmentGate.IDENTITY, subject, emptyMap()) }
            storeRole(tenant, role, invalid)

            val ownersFailure = assertThrows(BlfException::class.java) {
                memory.write(tenant) { tx -> responsibilities.ownersOf(tx, tenant, role.toString()) }
            }
            val rolesFailure = assertThrows(BlfException::class.java) {
                memory.write(tenant) { tx -> responsibilities.rolesOf(tx, tenant, subject) }
            }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, ownersFailure.code)
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, rolesFailure.code)
        }
    }

    /** @spec SPEC-388 Nr. 1 e) (4) */
    @Test
    fun `nur kanonischer UUID Text gelangt zum Rollenspeicher`() {
        val tenant = TenantId("uuid-roles")
        val role = UUID.fromString("12345678-abcd-4000-8000-0123456789ab")
        memory.write(tenant) { tx -> memory.addObject(tx, tenant, AssignmentGate.IDENTITY, identity, emptyMap()) }
        storeRole(tenant, role, ObjectValue.TextList(listOf(CanonicalJson.write(listOf(owner.issuer, owner.principalId)))))

        assertEquals(OwnersOfRole(1, listOf(Responsible(identity, false))), memory.write(tenant) { tx ->
            responsibilities.ownersOf(tx, tenant, role.toString())
        })
        val before = memory.accesses.accessCount()
        for (invalid in listOf(role.toString().uppercase(Locale.ROOT), "keine-uuid")) {
            assertEquals(OwnersOfRole(0, emptyList()), memory.write(tenant) { tx ->
                responsibilities.ownersOf(tx, tenant, invalid)
            })
        }
        assertEquals(before, memory.accesses.accessCount())
    }

    private fun storeRole(tenant: TenantId, role: UUID, storedOwners: ObjectValue.TextList?) = memory.write(tenant) { tx ->
        val properties = mapOf(
            "name" to text(role), "description" to text("Testrolle"),
            "permissions" to ObjectValue.TextList(listOf("p-read")),
            "approvalRequired" to TypedValue.Bool(true),
            "approvalStages" to ObjectValue.TextList(listOf("""["OWNERS",1]""")),
            "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
        )
        memory.addObject(tx, tenant, AssignmentGate.ROLE, role,
            if (storedOwners == null) properties else properties + ("owners" to storedOwners))
    }

}
