package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValueMatch
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Instanzsicht des Prozesskerns gegen Instanzen zweier Mandanten im Speicher und eine Erlaubnis je Aktion. */
class ProcessInstanceQueriesTest {
    private val tenant = TenantId("sicht")
    private val foreign = TenantId("fremd")
    private val subjects = mutableMapOf<Pair<TenantId, UUID>, String>()
    private val instances = mutableMapOf<TenantId, MutableList<Record>>()
    private val records = object : RecordStore {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            rows(tenantId, table).singleOrNull { it.fields["instance_id"] == key.single() }

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            check(query.index == null && query.equals.isEmpty() && query.to == null)
            val lower = (query.from?.value as? RecordValue.Uuid)?.value?.toString()
            val sorted = rows(tenantId, table).sortedBy { id(it) }.filter { lower == null || id(it) > lower }
            val page = sorted.take(query.limit)
            val next = if (sorted.size > page.size) RecordCursor(listOf(page.last().fields["instance_id"])) else null
            return RecordPage(page, next)
        }

        private fun rows(tenantId: TenantId?, table: String): List<Record> {
            check(table == ProcessKernel.TABLE)
            return instances[tenantId].orEmpty()
        }

        private fun id(row: Record) = (row.fields["instance_id"] as RecordValue.Uuid).value.toString()

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) = error("schreibt nicht")

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record) =
            error("schreibt nicht")

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record,
        ) = error("schreibt nicht")

        override fun delete(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record) =
            error("schreibt nicht")

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery) =
            error("nicht gebraucht")

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht gebraucht")
    }
    private val objects = object : ObjectStoreReads {
        override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID) = subjects[tenantId to objectId]

        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            error("liest keine Werte")

        override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
            error("liest keine Werte")

        override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
            error("liest keine Werte")

        override fun pageByValue(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeId: String, match: ValueMatch,
            values: List<ObjectValue>, after: UUID?, limit: Int,
        ) = error("liest keine Werte")
    }

    /** Erlaubt eine Aktion, wenn die Berechtigungen des Aufrufs sie nennen; die Frage nach `object.read` zählt. */
    private val authorization = object : AuthorizationStep {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) = Caller(
            TenantId(checkNotNull(context.tenantId)), Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) = questions.map {
            if (it.action !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }
    private val unitOfWork = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = work(object : Transaction {
            override val scope = scope
        })
    }
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?) =
            0L.also { check(counter == CounterKey.Rights && mode == CounterMode.SHARED) }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = error("nicht gebraucht")
    }
    private val read = ProcessInstanceQueries(unitOfWork, records, objects, authorization, counters) { true }

    @Test
    fun `der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter`() {
        val firstSubject = instance(tenant)
        val secondSubject = instance(tenant)
        instance(foreign)
        val snapshot = instances.mapValues { it.value.toList() }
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
        val foreignInstance = (instances.getValue(foreign).single().fields["instance_id"] as RecordValue.Uuid).value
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
        assertEquals(snapshot, instances.mapValues { it.value.toList() })
    }

    /** Laufende Instanz derselben Definition am Schritt `check`, mit eigenem Objekt und eigener Korrelation; liefert das Objekt. */
    private fun instance(owner: TenantId): UUID {
        val subject = UUID.randomUUID()
        subjects[owner to subject] = "identity"
        instances.getOrPut(owner) { mutableListOf() } += Record(mapOf(
            "instance_id" to RecordValue.Uuid(UUID.randomUUID()), "package_id" to TypedValue.Text("p"),
            "definition_id" to TypedValue.Text("berechtigung"), "definition_version" to TypedValue.Text("1"),
            "status" to TypedValue.Text("RUNNING"), "current_step" to TypedValue.Text("check"),
            "correlation_id" to TypedValue.Text(UUID.randomUUID().toString()), "subject_id" to RecordValue.Uuid(subject),
            "step_attempts" to TypedValue.Integer(0), "next_run_at" to RecordValue.DateTime(Instant.EPOCH),
        ))
        return subject
    }

    private fun context(owner: TenantId, vararg permissions: String) = SecurityContext(
        "admin-1", "USER", "https://idp.example", owner.value, null, permissions.toSet(), Instant.EPOCH,
        UUID.randomUUID().toString(),
    )
}
