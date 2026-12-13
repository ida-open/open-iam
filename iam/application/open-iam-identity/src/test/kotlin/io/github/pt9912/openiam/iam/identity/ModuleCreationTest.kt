package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.IdentityWriteResult
import io.github.pt9912.openiam.iam.api.UnitWriteResult
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Anlage einer Person und einer wurzelständigen Organisationseinheit über die Bindung an die autoritative
 * Objektkomponente ([PersonCreation], [OrganisationRootCreation]). Der gebundene Eingang ist ein Lambda, das Kontext,
 * `commandId` und Werte festhält und ein Ergebnis der Objektkomponente liefert.
 */
class ModuleCreationTest {
    private val context = SecurityContext(
        "a-person", "USER", "https://idp.example", "t-1", null, emptySet(), Instant.EPOCH, "corr-1",
    )
    private val created = UUID.randomUUID()
    private val calls = mutableListOf<Triple<SecurityContext, String, Map<String, ObjectValue>>>()

    private fun bound(version: Long) = { binding: (io.github.pt9912.openiam.blf.api.BoundObjectCreator) -> Unit ->
        binding { ctx, commandId, values ->
            calls += Triple(ctx, commandId, values)
            ObjectWriteResult(created, version, "1.0.0", emptyList(), emptyList())
        }
    }

    /**
     * Die Anlage einer Person schreibt ein Objekt des Typs `identity` über die Objektkomponente, mit den Werten
     * unverändert, und liefert dessen Kennung und Version.
     *
     * @spec SPEC-338 Nr. 2
     * @spec LH-FA-49
     */
    @Test
    fun `die Anlage einer Person geht mit unveränderten Werten an die Objektkomponente`() {
        val person = PersonCreation()
        val binding = person.binding()
        bound(3)(binding.bind)
        val properties = mapOf("displayName" to TypedValue.Text("Ada"), "active" to TypedValue.Bool(true))

        val result = person.create(context, "cmd-1", properties)

        assertEquals("identity", binding.typeId)
        assertNull(binding.managedPermission)
        assertEquals(listOf(Triple(context, "cmd-1", properties as Map<String, ObjectValue>)), calls)
        assertEquals(IdentityWriteResult(created, 3), result)
    }

    /**
     * Die Anlage einer Einheit ohne übergeordnete schreibt ein Objekt des Typs `org_unit` mit allein `name`,
     * verlangt `organisation.manage` und liefert Kennung und Version.
     *
     * @spec SPEC-337 Nr. 1
     * @spec SPEC-337 Nr. 3
     * @spec LH-FA-47
     */
    @Test
    fun `die Anlage einer Einheit schreibt org_unit mit name und verlangt organisation_manage`() {
        val root = OrganisationRootCreation()
        val binding = root.binding()
        bound(1)(binding.bind)

        val result = root.create(context, "cmd-2", "Vertrieb")

        assertEquals("org_unit", binding.typeId)
        assertEquals("organisation.manage", binding.managedPermission)
        val name = mapOf<String, ObjectValue>("name" to TypedValue.Text("Vertrieb"))
        assertEquals(listOf(Triple(context, "cmd-2", name)), calls)
        assertEquals(UnitWriteResult(created, 1), result)
    }

    /**
     * Das Audit der Anlage ist `ORGANISATION_CHANGE` mit `CREATE_UNIT`; nach Erfolg trägt es die Einheit als
     * `unitId` und ohne `parentUnitId`, eine abgewiesene Anlage trägt keine `unitId`. Die übrigen Felder bleiben.
     *
     * @spec SPEC-341 Nr. 3
     */
    @Test
    fun `das Audit der Anlage ist CREATE_UNIT, mit unitId allein nach Erfolg`() {
        val draft = OrganisationRootCreation().binding().auditDraft!!
        val unit = UUID.randomUUID()
        val executed = event("EXECUTED", unit)
        val rejected = event("REJECTED", unit).copy(reasonCode = "ACCESS_DENIED")

        assertEquals(executed.copy(
            action = "ORGANISATION_CHANGE", organisation = AuditOrganisationChange("CREATE_UNIT", unitId = unit),
        ), draft(executed))
        assertEquals(rejected.copy(
            action = "ORGANISATION_CHANGE", organisation = AuditOrganisationChange("CREATE_UNIT"),
        ), draft(rejected))
    }

    private fun event(outcome: String, unit: UUID) = AuditEventDraft(
        tenantId = TenantId("t-1"), auditId = UUID.randomUUID(), actor = Actor("https://idp.example", "a-person"),
        action = "OBJECT_CREATE", objectRef = ObjectRef("OBJECT", "org_unit", unit.toString(), 1),
        occurredAt = Instant.EPOCH, correlationId = "corr-1", outcome = outcome,
    )
}
