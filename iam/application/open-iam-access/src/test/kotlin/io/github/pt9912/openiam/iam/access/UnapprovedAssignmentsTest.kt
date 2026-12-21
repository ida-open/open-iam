package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AssignmentOriginKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class UnapprovedAssignmentsTest {
    /** @spec SPEC-309 Nr. 8 f) Herkunft, Ende, Rollenberechtigung, Mandant und optionale Identitäten begrenzen die Abfrage. */
    @Test
    fun `Die Freigabeprüfung liest nicht beendete Zuweisungen mit passender Berechtigung`() {
        val tenant = TenantId("werk-a")
        val other = TenantId("werk-b")
        val role = UUID.randomUUID()
        val person = UUID.randomUUID()
        val permission = setOf("berichte.lesen")
        for (origin in AssignmentOriginKind.entries) {
            for (state in AssignmentState.entries) {
                val memory = AccessMemory()
                val source = RecordEffectiveRoles(memory.records, memory.objects)
                memory.write(tenant) { tx ->
                    memory.addObject(tx, tenant, "role", role, mapOf("permissions" to ObjectValue.TextList(permission.toList())))
                    memory.addObject(tx, tenant, "identity", person, emptyMap())
                    memory.insert(tx, tenant, AssignmentGate.TABLE, Record(mapOf(
                        "assignment_id" to TypedValue.Text(UUID.randomUUID().toString()),
                        "identity_id" to TypedValue.Text(person.toString()), "role_id" to TypedValue.Text(role.toString()),
                        "valid_from" to TypedValue.Text(Instant.EPOCH.toString()), "state" to TypedValue.Text(state.name),
                        "origin_kind" to TypedValue.Text(origin.name), "origin_causes" to TypedValue.Text("{}"),
                        "version" to TypedValue.Integer(1),
                    )))
                    val exists = state != AssignmentState.ENDED && origin != AssignmentOriginKind.REQUEST
                    assertEquals(exists, source.exists(tx, tenant, permission, null))
                    assertEquals(exists, source.exists(tx, tenant, permission, setOf(person)))
                    assertFalse(source.exists(tx, tenant, permission, emptySet()))
                    assertFalse(source.exists(tx, tenant, permission, setOf(UUID.randomUUID())))
                    assertFalse(source.exists(tx, tenant, setOf("berichte.schreiben"), null))
                }
                memory.write(other) { tx -> assertFalse(source.exists(tx, other, permission, null)) }
            }
        }
    }
}
