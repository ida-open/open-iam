package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.process.ProcessInstanceQueries
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Lesesicht der Prozessinstanzen im autorisierten Mandanten über den Doubles des Testkits.
 *
 * @spec SPEC-491
 */
internal class ProcessInstanceQueriesTest {
    private val test = ProcessWorld()
    private val objects = MemoryObjectStore(null)

    @Test
    fun `der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter`() {
        val tenant = test.tenant("lesen", ProcessWorld.ASSIGNING)
        val foreign = test.tenant("fremd", ProcessWorld.ASSIGNING)
        val kernel = test.kernel()
        val firstSubject = subject(tenant)
        val secondSubject = subject(tenant)
        val foreignSubject = subject(foreign)
        for ((owner, subject) in listOf(tenant to firstSubject, tenant to secondSubject, foreign to foreignSubject)) {
            test.start(kernel, owner, subject, UUID.randomUUID().toString(), "CREATED")
        }
        val stored = test.instances(tenant)
        val read = ProcessInstanceQueries(
            test.satz.unit, test.satz.records, objects, PermissionAuthorization(setOf(tenant, foreign)),
            test.satz.counters,
        ) { true }
        val withSubject = context(tenant, "process.read", "object.read")
        val onlyProcess = context(tenant, "process.read")
        val filter = ProcessInstanceFilter(status = ProcessStatus.RUNNING)

        val first = read.list(withSubject, filter, limit = 1)
        val cursor = requireNotNull(first.nextCursor)
        val second = read.list(withSubject, filter, cursor = cursor, limit = 1)
        val ids = listOf(first.items.single(), second.items.single())
        assertEquals(setOf(firstSubject, secondSubject), ids.mapNotNull { it.subjectId }.toSet())
        assertEquals(ids.map { it.instanceId.toString() }.sorted(), ids.map { it.instanceId.toString() })
        assertNull(second.nextCursor)
        assertNull(read.get(onlyProcess, ids.first().instanceId).subjectId)
        val foreignInstance = test.instances(foreign).single()
            .let { (it.fields.getValue("instance_id") as RecordValue.Uuid).value }
        for (id in listOf(foreignInstance, UUID.randomUUID())) {
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { read.get(withSubject, id) }.code)
        }
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            read.list(context(tenant, "object.read"), filter, limit = 0)
        }.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
            read.list(withSubject, filter.copy(definitionId = "other"), cursor = cursor)
        }.code)
        val filtered = filter.copy(definitionId = ids.first().definitionId, correlationId = ids.first().correlationId)
        assertEquals(listOf(ids.first()), read.list(withSubject, filtered).items)
        assertEquals(stored, test.instances(tenant))
        assertEquals(listOf("check", "check"), stored.map { test.field(it, "current_step") })
    }

    private fun subject(tenant: TenantId): UUID = UUID.randomUUID().also { id ->
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insert(tx, tenant, ObjectInstance(tenant, id, "identity", "", 1, emptyMap()))
        }
    }

    private fun context(tenant: TenantId, vararg permissions: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = permissions.toSet(), authenticatedAt = Instant.EPOCH,
        correlationId = UUID(0, 3).toString(),
    )
}
