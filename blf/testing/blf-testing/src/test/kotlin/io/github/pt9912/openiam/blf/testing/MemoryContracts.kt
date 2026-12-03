package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.Defect
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence

/** Die Einstiege der Ports gegen die Testdoubles im Speicher; je Fall ein frischer Aufbau mit der Verletzung [defect]. */
internal object MemoryContracts {
    val fastTiming = ContractTiming(waitWindow = java.time.Duration.ofMillis(150), deadline = java.time.Duration.ofSeconds(2))

    /** `portId` und Einstieg, je Port einer der zehn Ports des Bestands. */
    val ports: Map<String, (Defect?, ContractTiming) -> ContractReport> = linkedMapOf(
        UnitOfWorkContract.PORT_ID to { defect, timing ->
            UnitOfWorkContract.run(adapter(UnitOfWorkContract.PORT_ID)) { MemoryPersistence(defect, timing).unitOfWork() }
        },
        ObjectStoreContract.PORT_ID to { defect, timing ->
            ObjectStoreContract.run(adapter(ObjectStoreContract.PORT_ID)) { MemoryPersistence(defect, timing).objectStore() }
        },
        RelationStoreContract.PORT_ID to { defect, timing ->
            RelationStoreContract.run(adapter(RelationStoreContract.PORT_ID)) {
                MemoryPersistence(defect, timing).relationStore()
            }
        },
        OutboxStoreContract.PORT_ID to { defect, timing ->
            OutboxStoreContract.run(adapter(OutboxStoreContract.PORT_ID)) { MemoryPersistence(defect, timing).outboxStore() }
        },
        RecalculationStoreContract.PORT_ID to { defect, timing ->
            RecalculationStoreContract.run(adapter(RecalculationStoreContract.PORT_ID)) {
                MemoryPersistence(defect, timing).recalculationStore()
            }
        },
        RecordStoreContract.PORT_ID to { defect, timing ->
            RecordStoreContract.run(adapter(RecordStoreContract.PORT_ID)) { MemoryPersistence(defect, timing).recordStore() }
        },
        TenantRegistryContract.PORT_ID to { defect, timing ->
            TenantRegistryContract.run(adapter(TenantRegistryContract.PORT_ID)) {
                MemoryPersistence(defect, timing).tenantRegistry()
            }
        },
        AuditLogContract.PORT_ID to { defect, timing ->
            AuditLogContract.run(adapter(AuditLogContract.PORT_ID)) { MemoryPersistence(defect, timing).auditLog() }
        },
        SecretProviderContract.PORT_ID to { defect, timing ->
            SecretProviderContract.run(adapter(SecretProviderContract.PORT_ID)) {
                MemoryPersistence(defect, timing).secretProvider()
            }
        },
        ClockContract.PORT_ID to { defect, _ ->
            ClockContract.run(adapter(ClockContract.PORT_ID)) { MemoryPersistence(defect).clock() }
        },
    )

    private fun adapter(portId: String) = "memory/$portId"
}
