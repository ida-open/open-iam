package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryAssignee
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityKind as AssigneeKind
import io.github.pt9912.openiam.iam.domain.IdentityKind
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Zustand und Grund aus dem Datensatz des Lebenszyklus (SPEC-224 Nr. 1, SPEC-341 Nr. 1 a)). */
class RecordIdentityDirectoryTest {
    private val tenant = TenantId("t-1")
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val store = SingleTable()
    private val relations = Relations()
    private val directory = RecordIdentityDirectory(store, relations)

    /** Relationen im Speicher; `identity_responsible` ist die einzige, die der Vertrag liest. */
    private class Relations : RelationStore {
        val all = mutableListOf<RelationInstance>()

        override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance) {
            all += relation
        }

        override fun delete(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long) =
            throw UnsupportedOperationException()

        override fun byTarget(
            tx: Transaction,
            tenantId: TenantId,
            relationTypeId: String,
            targetId: UUID,
            after: UUID?,
            limit: Int,
        ) = throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
            throw UnsupportedOperationException()

        override fun between(
            tx: Transaction,
            tenantId: TenantId,
            relationTypeId: String,
            sourceId: UUID,
            targetId: UUID,
        ) = throw UnsupportedOperationException()

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) =
            throw UnsupportedOperationException()

        override fun bySource(tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int) =
            all.filter { it.relationTypeId == relationTypeId && it.sourceId == sourceId && (after == null || unsigned(it.relationId, after) > 0) }
                .sortedWith { a, b -> unsigned(a.relationId, b.relationId) }.take(limit)

        /** Vorzeichenlose Bytefolge der Kennung (SPEC-441 Nr. 4 e)). */
        private fun unsigned(a: UUID, b: UUID): Int =
            java.lang.Long.compareUnsigned(a.mostSignificantBits, b.mostSignificantBits).takeIf { it != 0 }
                ?: java.lang.Long.compareUnsigned(a.leastSignificantBits, b.leastSignificantBits)
    }

    /** Datensätze einer Tabelle nach `identity_id`; mehr braucht der Vertrag nicht. */
    private class SingleTable : RecordStore {
        val rows = mutableMapOf<List<RecordValue>, Record>()

        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record? {
            if (table == "iam_tenant_time_zone") return Record(mapOf("zone" to TypedValue.Text("UTC")))
            require(table == IdentityLifecycleRecorder.TABLE)
            return rows[key]
        }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            rows[listOf(record.fields.getValue("identity_id")!!)] = record
        }

        override fun update(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record, changes: Record) =
            throw UnsupportedOperationException()

        override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
            throw UnsupportedOperationException()

        override fun delete(
            tx: Transaction,
            tenantId: TenantId?,
            table: String,
            key: List<RecordValue>,
            expected: Record,
        ): Boolean = throw UnsupportedOperationException()

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long =
            throw UnsupportedOperationException()

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage =
            throw UnsupportedOperationException()
    }

    private fun store(
        state: LifecycleState, reason: LifecycleReason?, kind: IdentityKind = IdentityKind.PERSON, everActive: Boolean = true,
    ): UUID {
        val id = UUID.randomUUID()
        store.insert(tx, tenant, IdentityLifecycleRecorder.TABLE, IdentityLifecycleRecorder.record(
            IdentityLifecycle(id, kind, state, everActive, Instant.EPOCH, 1, reason),
        ))
        return id
    }

    private fun responsible(service: UUID, target: UUID) =
        relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "identity_responsible", service, target, 1))

    private fun dueExit(id: UUID) {
        val key = listOf<RecordValue>(TypedValue.Text(id.toString()))
        store.rows[key] = Record(store.rows.getValue(key).fields + ("exit_date" to RecordValue.Date(LocalDate.of(1969, 12, 31))))
    }

    @Test
    fun `die Schranke liest Art, Zustand, everActive und die Wirksamkeit der Verantwortlichen`() {
        val person = store(LifecycleState.ACTIVE, null)
        assertEquals(
            DirectoryAssignee(AssigneeKind.PERSON, DirectoryLifecycle(DirectoryState.ACTIVE, null), true, false),
            directory.assignee(tx, tenant, person, Instant.EPOCH),
        )
        val planned = store(LifecycleState.PLANNED, null, everActive = false)
        assertEquals(false, directory.assignee(tx, tenant, planned, Instant.EPOCH)?.everActive)
        assertNull(directory.assignee(tx, tenant, UUID.randomUUID(), Instant.EPOCH))

        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        assertEquals(false, directory.assignee(tx, tenant, service, Instant.EPOCH)?.responsibleEffective)
        responsible(service, person)
        assertEquals(
            DirectoryAssignee(AssigneeKind.SERVICE, DirectoryLifecycle(DirectoryState.ACTIVE, null), true, true),
            directory.assignee(tx, tenant, service, Instant.EPOCH),
        )
    }

    @Test
    fun `eine Verantwortliche ausser ACTIVE oder mit fälligem Austritt ist nicht wirksam`() {
        val held = store(LifecycleState.DISABLED, LifecycleReason.SECURITY_HOLD)
        val first = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        responsible(first, held)
        assertEquals(false, directory.assignee(tx, tenant, first, Instant.EPOCH)?.responsibleEffective)

        val leaving = store(LifecycleState.ACTIVE, null)
        dueExit(leaving)
        val second = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        responsible(second, leaving)
        assertEquals(false, directory.assignee(tx, tenant, second, Instant.EPOCH)?.responsibleEffective)
    }

    @Test
    fun `Zustand und Grund kommen aus dem Datensatz`() {
        assertEquals(DirectoryLifecycle(DirectoryState.ACTIVE, null), directory.lifecycle(tx, tenant, store(LifecycleState.ACTIVE, null)))
        assertEquals(
            DirectoryLifecycle(DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD),
            directory.lifecycle(tx, tenant, store(LifecycleState.DISABLED, LifecycleReason.SECURITY_HOLD)),
        )
        assertEquals(
            DirectoryLifecycle(DirectoryState.DISABLED, DirectoryReason.TEMPORARY_ABSENCE),
            directory.lifecycle(tx, tenant, store(LifecycleState.DISABLED, LifecycleReason.TEMPORARY_ABSENCE)),
        )
        assertEquals(
            DirectoryLifecycle(DirectoryState.DELETED, DirectoryReason.LEFT),
            directory.lifecycle(tx, tenant, store(LifecycleState.DELETED, LifecycleReason.LEFT)),
        )
    }

    @Test
    fun `Austritt bleibt nach der Rückstellung über Mitternacht fällig`() {
        val zone = ZoneId.of("America/St_Johns")
        val exitDate = LocalDate.of(2009, 10, 31)
        val due = Instant.parse("2009-11-01T02:30:00Z")
        val afterRollback = due.plusSeconds(60)

        assertEquals(exitDate, afterRollback.atZone(zone).toLocalDate())
        assertFalse(exitIsDue(exitDate, zone, due.minusNanos(1)))
        assertTrue(exitIsDue(exitDate, zone, due))
        assertTrue(exitIsDue(exitDate, zone, afterRollback))
    }

    @Test
    fun `das größte darstellbare Austrittsdatum hat keinen darstellbaren Folgetag`() {
        val zone = ZoneId.of("UTC")
        val startOfLastDay = LocalDate.MAX.atStartOfDay(zone).toInstant()

        assertTrue(exitIsDue(LocalDate.MAX.minusDays(1), zone, startOfLastDay))
        assertFalse(exitIsDue(LocalDate.MAX, zone, startOfLastDay))
    }

    @Test
    fun `ohne Datensatz gibt es keinen Lebenszyklus`() {
        assertNull(directory.lifecycle(tx, tenant, UUID.randomUUID()))
    }

    @Test
    fun `die Person einer Identität der Art PERSON ist sie selbst`() {
        val id = store(LifecycleState.ACTIVE, null)
        assertEquals(listOf(id.toString()), directory.personIds(tx, tenant, id))
    }

    @Test
    fun `die Person einer Dienstidentität ist das Ziel von identity_responsible`() {
        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        val responsible = store(LifecycleState.ACTIVE, null)
        relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "identity_responsible", service, responsible, 1))

        assertEquals(listOf(responsible.toString()), directory.personIds(tx, tenant, service))
    }

    @Test
    fun `bei mehreren identity_responsible gilt die erste Relation in der vorzeichenlosen Bytefolge der relationId`() {
        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        val first = store(LifecycleState.ACTIVE, null)
        val second = store(LifecycleState.ACTIVE, null)
        relations.insert(tx, tenant, RelationInstance(tenant, UUID(Long.MIN_VALUE, 0), "identity_responsible", service, second, 1))
        relations.insert(tx, tenant, RelationInstance(tenant, UUID(1, 0), "identity_responsible", service, first, 1))

        assertEquals(listOf(first.toString()), directory.personIds(tx, tenant, service))
    }

    @Test
    fun `ohne identity_responsible ist die Person die Identität selbst, die Liste nie leer`() {
        val service = store(LifecycleState.ACTIVE, null, IdentityKind.SERVICE)
        assertEquals(listOf(service.toString()), directory.personIds(tx, tenant, service))
        val unknown = UUID.randomUUID()
        assertEquals(listOf(unknown.toString()), directory.personIds(tx, tenant, unknown))
    }

    @Test
    fun `die Anlage über die Objektports schreibt ACTIVE ohne Grund, und das Verzeichnis liest es`() {
        val id = UUID.randomUUID()
        IdentityLifecycleRecorder(store, Clock { Instant.EPOCH }).apply(
            tx,
            tenant,
            listOf(ObjectChange(null, ObjectInstance(tenant, id, "identity", "", 1, emptyMap()))),
        )

        assertEquals(DirectoryLifecycle(DirectoryState.ACTIVE, null), directory.lifecycle(tx, tenant, id))
    }
}
