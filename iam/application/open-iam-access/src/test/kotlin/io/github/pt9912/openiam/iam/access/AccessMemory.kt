package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ModuleContractAccess
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

/**
 * Bestand von Access über die gebundenen Doubles des Testkits: `RecordStore` über die Tabellen der Schemaressource des
 * Moduls, `ObjectStore` und `UnitOfWork` im Speicher. [records] und [objects] zählen jeden Aufruf in [accesses]; die
 * Anlage des Bestands geht an den Zählern vorbei.
 */
internal class AccessMemory {
    val unitOfWork = MemoryUnitOfWork(MemoryDatabase())
    private val storedRecords = MemoryRecordStore(null, RecordDeclarations.load())
    private val storedObjects = MemoryObjectStore(null)
    private val count = AtomicLong()
    val accesses = ModuleContractAccess { count.get() }
    val records: RecordStore = counted(storedRecords, RecordStore::class.java)
    val objects: ObjectStoreReads = counted(storedObjects, ObjectStoreReads::class.java)

    fun <T> write(tenantId: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId), work)

    fun insert(tx: Transaction, tenantId: TenantId, table: String, record: Record) =
        storedRecords.insert(tx, tenantId, table, record)

    fun addObject(tx: Transaction, tenantId: TenantId, type: String, id: UUID, values: Map<String, ObjectValue>) =
        storedObjects.insertFixture(tx, tenantId, ObjectInstance(tenantId, id, type, SCHEMA_VERSION, 1, values))

    /** Ersetzt die Werte eines gespeicherten Objekts und erhöht seine Version um 1. */
    fun replaceObject(tx: Transaction, tenantId: TenantId, type: String, id: UUID, values: Map<String, ObjectValue>) {
        val stored = checkNotNull(storedObjects.find(tx, tenantId, type, id, forUpdate = true))
        val next = stored.copy(version = stored.version + 1, properties = values)
        check(storedObjects.updateFixture(tx, tenantId, next, stored.version,
            removedProperties = stored.properties.keys - values.keys))
    }

    fun hasObject(tx: Transaction, tenantId: TenantId, type: String, id: UUID): Boolean =
        storedObjects.find(tx, tenantId, type, id, forUpdate = false) != null

    private fun <T : Any> counted(target: T, type: Class<T>): T = type.cast(Proxy.newProxyInstance(
        type.classLoader, arrayOf(type),
    ) { _, method, args ->
        count.incrementAndGet()
        try {
            method.invoke(target, *(args ?: emptyArray()))
        } catch (failure: InvocationTargetException) {
            throw failure.targetException
        }
    })

    companion object {
        const val SCHEMA_VERSION = "1"

        fun text(value: Any) = TypedValue.Text(value.toString())
    }
}
