package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.domain.IdentityKind
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import io.github.pt9912.openiam.iam.domain.LifecycleReason
import io.github.pt9912.openiam.iam.domain.LifecycleState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

/** Zustand und Grund aus dem Datensatz des Lebenszyklus (SPEC-224 Nr. 1, SPEC-341 Nr. 1 a)). */
class RecordIdentityDirectoryTest {
    private val tenant = TenantId("t-1")
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val store = SingleTable()
    private val directory = RecordIdentityDirectory(store)

    /** Datensätze einer Tabelle nach `identity_id`; mehr braucht der Vertrag nicht. */
    private class SingleTable : RecordStore {
        val rows = mutableMapOf<List<TypedValue>, Record>()

        override fun get(tx: Transaction, tenantId: TenantId, table: String, key: List<TypedValue>, lock: LockMode): Record? {
            require(table == IdentityLifecycleRecorder.TABLE)
            return rows[key]
        }

        override fun insert(tx: Transaction, tenantId: TenantId, table: String, record: Record) {
            rows[listOf(record.fields.getValue("identity_id")!!)] = record
        }

        override fun update(tx: Transaction, tenantId: TenantId, table: String, key: List<TypedValue>, expected: Record, changes: Record) =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId, table: String, equals: List<TypedValue>, limit: Int) =
            throw UnsupportedOperationException()

        override fun find(tx: Transaction, tenantId: TenantId, table: String, query: RecordQuery): RecordPage =
            throw UnsupportedOperationException()
    }

    private fun store(state: LifecycleState, reason: LifecycleReason?): UUID {
        val id = UUID.randomUUID()
        store.insert(tx, tenant, IdentityLifecycleRecorder.TABLE, IdentityLifecycleRecorder.record(
            IdentityLifecycle(id, IdentityKind.PERSON, state, true, Instant.EPOCH, 1, reason),
        ))
        return id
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
    fun `ohne Datensatz gibt es keinen Lebenszyklus, Personen liefert der Prinzipal-Link, der fehlt`() {
        val unknown = UUID.randomUUID()
        assertNull(directory.lifecycle(tx, tenant, unknown))
        assertTrue(directory.personIds(tx, tenant, unknown).isEmpty())
    }

    @Test
    fun `die Anlage über die Objektports schreibt ACTIVE ohne Grund, und das Verzeichnis liest es`() {
        val id = UUID.randomUUID()
        IdentityLifecycleRecorder(store, Clock { Instant.EPOCH }).apply(
            tx,
            tenant,
            listOf(ObjectChange(null, ObjectInstance("identity", id, 1, emptyMap()))),
        )

        assertEquals(DirectoryLifecycle(DirectoryState.ACTIVE, null), directory.lifecycle(tx, tenant, id))
    }
}
