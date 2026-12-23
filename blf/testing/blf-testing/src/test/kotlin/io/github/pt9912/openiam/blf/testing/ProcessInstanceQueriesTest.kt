package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessInstanceQueryPort
import io.github.pt9912.openiam.blf.api.ProcessInstanceView
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.process.ProcessInstanceQueries
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Lesesicht der Prozessinstanzen im autorisierten Mandanten über den Doubles des Testkits.
 */
internal class ProcessInstanceQueriesTest {
    private val test = ProcessWorld()
    private val objects = MemoryObjectStore(null)

    /** @spec SPEC-491 */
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

    /**
     * @spec SPEC-491 Nr. 1
     * @spec SPEC-491 Nr. 2
     */
    @Test
    fun `get projiziert den gespeicherten Stand und verschweigt ein fehlendes Objekt`() {
        val tenant = test.tenant("ansicht", ProcessWorld.WAITING)
        val subject = subject(tenant)
        val correlation = UUID(0, 19).toString()
        test.start(test.kernel(), tenant, subject, correlation, "CREATED")
        val row = test.instances(tenant).single()
        val instance = (row.fields.getValue("instance_id") as RecordValue.Uuid).value
        val read = port(tenant)
        val caller = context(tenant, "process.read", "object.read")
        val expected = ProcessInstanceView(
            instance, "frist", "frist", "1", ProcessStatus.RUNNING, "anfang", correlation,
            subject, 0, ProcessWorld.START, ProcessWorld.START.plusSeconds(60),
        )

        assertEquals(expected, read.get(caller, instance))
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertTrue(objects.delete(tx, tenant, "identity", subject, 1))
        }
        assertEquals(expected.copy(subjectId = null), read.get(caller, instance))
        assertEquals(listOf(row), test.instances(tenant))
    }

    /** @spec SPEC-491 Nr. 3 */
    @Test
    fun `jeder Filter schließt seine eigene Gegenzeile vor der Seitengrenze aus`() {
        val tenant = test.tenant("filter", twoDefinitions())
        val kernel = test.kernel()
        val expired = test.startWaiting(kernel, tenant)
        test.offset = Duration.ofSeconds(60)
        assertEquals(ProcessNext.DONE, kernel.advance(expired).next)
        val failed = test.instances(tenant).single()
        assertEquals("FAILED", test.field(failed, "status"))
        val live = test.startWaiting(kernel, tenant)
        val template = test.instances(tenant).single {
            it.fields["instance_id"] == RecordValue.Uuid(live.instanceId)
        }
        val correlation = UUID(0, 20).toString()
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            val same = mapOf("correlation_id" to TypedValue.Text(correlation))
            insert(tx, tenant, failed, 1, same)
            insert(tx, tenant, template, 2, same + ("definition_id" to TypedValue.Text("andere_frist")))
            insert(tx, tenant, template, 3, mapOf("correlation_id" to TypedValue.Text(UUID(0, 21).toString())))
            insert(tx, tenant, template, 4, same)
            insert(tx, tenant, template, 5, same)
        }
        val read = port(tenant)
        val caller = context(tenant, "process.read")
        val filter = ProcessInstanceFilter(ProcessStatus.RUNNING, "frist", correlation)
        val before = test.instances(tenant)
        val scope = TransactionScope.Tenant(tenant)
        val rightsBefore = test.satz.unit.execute(scope) {
            test.satz.counters.lock(it, tenant, CounterKey.Rights, CounterMode.ADVANCE)
        }
        val first = read.list(caller, filter, limit = 1)
        assertEquals(listOf(UUID(0, 4)), first.items.map { it.instanceId })
        val second = read.list(caller, filter, cursor = requireNotNull(first.nextCursor), limit = 1)
        assertEquals(listOf(UUID(0, 5)), second.items.map { it.instanceId })
        assertNull(second.nextCursor)
        val empty = read.list(caller, filter.copy(correlationId = UUID(0, 22).toString()), limit = 1)
        assertEquals(emptyList<ProcessInstanceView>(), empty.items)
        assertNull(empty.nextCursor)
        assertEquals(before, test.instances(tenant))
        assertTrue(test.satz.records(scope).isEmpty())
        val rightsAfter = test.satz.unit.execute(scope) {
            test.satz.counters.lock(it, tenant, CounterKey.Rights, CounterMode.READ)
        }
        assertEquals(rightsBefore, rightsAfter, "Rechtezähler nach der Prozessliste")
    }

    /**
     * @spec SPEC-491 Nr. 3
     * @spec SPEC-288
     */
    @Test
    fun `Listenstandard schneidet bei hundert und die erlaubte Obergrenze ist tausend`() {
        val tenant = test.tenant("seitengroesse", ProcessWorld.WAITING)
        val kernel = test.kernel()
        test.startWaiting(kernel, tenant)
        val template = test.instances(tenant).single()
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            (1L..101L).forEach { insert(tx, tenant, template, it, emptyMap()) }
        }
        val read = port(tenant)
        val caller = context(tenant, "process.read")
        val filter = ProcessInstanceFilter()
        val ids = (1L..101L).map { UUID(0, it) } + (template.fields.getValue("instance_id") as RecordValue.Uuid).value
        val expected = ids.sortedBy(UUID::toString)

        val first = read.list(caller, filter)
        assertEquals(expected.take(100), first.items.map { it.instanceId })
        val rest = read.list(caller, filter, cursor = requireNotNull(first.nextCursor))
        assertEquals(expected.drop(100), rest.items.map { it.instanceId })
        assertNull(rest.nextCursor)
        val full = read.list(caller, filter, limit = 1000)
        assertEquals(expected, full.items.map { it.instanceId })
        assertNull(full.nextCursor)
        for (invalid in listOf(0, 1001)) {
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
                read.list(caller, filter, limit = invalid)
            }.code)
        }
    }

    /** @spec SPEC-491 Nr. 4 */
    @Test
    fun `Lesepfad hält Initialisierung, Kontext und Datenhaltungsfehler getrennt`() {
        val tenant = test.tenant("lesefehler", ProcessWorld.WAITING)
        val ref = test.startWaiting(test.kernel(), tenant)
        val caller = context(tenant, "process.read")
        assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
            port(tenant, initialized = false).get(caller, ref.instanceId)
        }.code)
        assertEquals(ErrorCode.TENANT_CONTEXT_MISSING, assertThrows<BlfException> {
            port(tenant).get(caller.copy(tenantId = null), ref.instanceId)
        }.code)
        assertEquals(ErrorCode.TENANT_UNKNOWN, assertThrows<BlfException> {
            port(tenant).get(caller.copy(tenantId = "ungueltig /"), ref.instanceId)
        }.code)
        val unavailable = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            port(tenant, unit = unavailable).get(caller, ref.instanceId)
        }.code)
    }

    /** @spec SPEC-491 Nr. 4 */
    @Test
    fun `fehlgeschlagene Objektleseentscheidung bleibt ein Portfehler`() {
        val tenant = test.tenant("lesepolicy", ProcessWorld.WAITING)
        val ref = test.startWaiting(test.kernel(), tenant)
        val subject = (test.instances(tenant).single().fields.getValue("subject_id") as RecordValue.Uuid).value
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, subject, "identity", "", 1, emptyMap()))
        }
        val denied = PermissionAuthorization(setOf(tenant))
        for (error in listOf(ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_LIMIT_EXCEEDED)) {
            val authorization = object : AuthorizationStep by denied {
                override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
                    if (questions.any { it.action == "object.read" }) throw BlfException(error)
                    return denied.authorize(tx, caller, questions)
                }
            }
            assertEquals(error, assertThrows<BlfException> {
                port(tenant, authorization = authorization).get(context(tenant, "process.read"), ref.instanceId)
            }.code)
        }
    }

    private fun port(
        tenant: TenantId,
        initialized: Boolean = true,
        unit: UnitOfWork = test.satz.unit,
        authorization: AuthorizationStep = PermissionAuthorization(setOf(tenant)),
    ): ProcessInstanceQueryPort =
        ProcessInstanceQueries(unit, test.satz.records, objects, authorization, test.satz.counters) { initialized }

    private fun insert(
        tx: Transaction,
        tenant: TenantId,
        template: Record,
        number: Long,
        changes: Map<String, RecordValue?>,
    ) {
        val event = UUID(1, number)
        val fields = template.fields + changes
        val definition = (fields.getValue("definition_id") as TypedValue.Text).value
        val copy = Record(fields + mapOf(
            "instance_id" to RecordValue.Uuid(UUID(0, number)),
            "trigger_event_id" to RecordValue.Uuid(event),
            "start_key" to TypedValue.Text(
                CanonicalJson.write(listOf("ordinary", definition, "$event")),
            ),
        ))
        test.satz.records.insert(tx, tenant, ProcessKernel.TABLE, copy)
    }

    private fun twoDefinitions() = ProcessWorld.WAITING.substringBeforeLast("]}") + """
        ,{"id":"andere_frist","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
          "steps":[{"stepId":"anfang","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                    "change":"UPDATED","timeoutSeconds":"60"}]}]}
    """.trimIndent()

    private fun subject(tenant: TenantId): UUID = UUID.randomUUID().also { id ->
        test.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, "identity", "", 1, emptyMap()))
        }
    }

    private fun context(tenant: TenantId, vararg permissions: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = permissions.toSet(), authenticatedAt = Instant.EPOCH,
        correlationId = UUID(0, 3).toString(),
    )
}
