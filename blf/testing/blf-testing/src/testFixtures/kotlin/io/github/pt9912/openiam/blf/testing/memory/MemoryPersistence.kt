package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.AuditChainStoreSubject
import io.github.pt9912.openiam.blf.testing.AuditLogSubject
import io.github.pt9912.openiam.blf.testing.ClockSubject
import io.github.pt9912.openiam.blf.testing.CommandStoreSubject
import io.github.pt9912.openiam.blf.testing.ContractTiming
import io.github.pt9912.openiam.blf.testing.ManualContractClock
import io.github.pt9912.openiam.blf.testing.CounterStoreSubject
import io.github.pt9912.openiam.blf.testing.ObjectStoreReader
import io.github.pt9912.openiam.blf.testing.STORE_OBJECT_TYPE
import io.github.pt9912.openiam.blf.testing.ObjectStoreSubject
import io.github.pt9912.openiam.blf.testing.OutboxStoreSubject
import io.github.pt9912.openiam.blf.testing.RecalculationStoreSubject
import io.github.pt9912.openiam.blf.testing.RecordContractTable
import io.github.pt9912.openiam.blf.testing.RecordStoreContract
import io.github.pt9912.openiam.blf.testing.RecordStoreSubject
import io.github.pt9912.openiam.blf.testing.RelationStoreSubject
import io.github.pt9912.openiam.blf.testing.SecretProviderSubject
import io.github.pt9912.openiam.blf.testing.TenantRegistrySubject
import io.github.pt9912.openiam.blf.testing.UnitOfWorkSubject

/** Eine Datenhaltung im Speicher mit allen Ports; [defect] spielt eine Verletzung in jeden Port ein, den sie betrifft. */
class MemoryPersistence(
    val defect: Defect? = null,
    private val timing: ContractTiming = ContractTiming(clock = ManualContractClock()),
) {
    private val database = MemoryDatabase(defect, timing.clock, timing.deadline)
    private val unitOfWork = MemoryUnitOfWork(database)
    private val objects = MemoryObjectStore(defect)
    private val relations = MemoryRelationStore(defect)
    private val outbox = MemoryOutboxStore(database)
    private val jobs = MemoryRecalculationStore(defect)
    private val table = RecordContractTable.PROBE
    private val records = MemoryRecordStore(defect, declarations)
    private val tenants = MemoryTenantRegistry(defect)
    private val audit = MemoryAuditLog(database)
    private val chain = MemoryAuditChainStore(database)
    private val counters = MemoryCounterStore(defect)
    private val commands = MemoryCommandStore(defect)
    private val secrets = MemorySecrets(defect)
    private val clock = MemoryClock(defect)

    fun unitOfWork() = UnitOfWorkSubject(unitOfWork, objects, tenants, database.faults, timing)

    fun objectStore() = ObjectStoreSubject(unitOfWork, objects, relations) { types, kinds ->
        val store = MemoryObjectStore(defect, setOf(STORE_OBJECT_TYPE).intersect(types))
        val declared = MemoryRelationStore(defect, kinds)
        ObjectStoreReader(MemoryUnitOfWork(database), store, checkNotNull(store.registeredTypes), declared.registeredKinds)
    }

    fun relationStore() = RelationStoreSubject(unitOfWork, relations, objects)

    fun outboxStore() = OutboxStoreSubject(unitOfWork, outbox, outbox.rows)

    fun recalculationStore() = RecalculationStoreSubject(unitOfWork, jobs, timing)

    fun recalculationStoreTypedOnly() = RecalculationStoreSubject(unitOfWork, TypedOnlyRecalculationStore(jobs), timing)

    fun recordStore() = RecordStoreSubject(unitOfWork, records, table, database.writeFaults, timing)

    fun tenantRegistry() = TenantRegistrySubject(unitOfWork, tenants, timing)

    fun auditLog() = AuditLogSubject(unitOfWork, audit, audit.reader, timing)

    fun auditChainStore() = AuditChainStoreSubject(unitOfWork, audit, chain, timing)

    fun counterStore() = CounterStoreSubject(unitOfWork, counters, timing)

    fun commandStore() = CommandStoreSubject(unitOfWork, commands, timing)

    fun secretProvider() = SecretProviderSubject(secrets.provider, secrets)

    fun clock() = ClockSubject(clock.clock, clock::setSource)

    private companion object {
        /** Die Schemaressourcen des Classpath und die Probetabellen der Fälle (SPEC-441 Nr. 9), einmal gelesen. */
        val declarations: RecordDeclarations by lazy {
            val probe = RecordStoreContract.PROBE_RESOURCE to RecordStoreContract.probeDeclaration()
            RecordDeclarations.load(declarations = mapOf(probe))
        }
    }
}
