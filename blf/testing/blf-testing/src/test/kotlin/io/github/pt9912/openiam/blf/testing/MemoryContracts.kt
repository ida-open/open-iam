package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.Defect
import io.github.pt9912.openiam.blf.testing.memory.Key
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import io.github.pt9912.openiam.blf.testing.memory.MemoryTransaction
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.PeerUnitOfWork
import java.time.Duration

/** Die Einstiege der Ports gegen die Testdoubles im Speicher; je Fall ein frischer Aufbau mit einer [Defect]. */
internal object MemoryContracts {
    private fun moduleUse(defect: Defect?, timing: ContractTiming): ModuleUseSubject {
        val database = MemoryDatabase(defect, timing.clock)
        val row = Key("module-row", "B", "contract")
        val artifacts = mutableSetOf("contract", "empty")
        val store = MemoryModuleUseStore(database) { tx, name ->
            name in artifacts && (name == "empty" || (tx as MemoryTransaction).get(row) == null)
        }
        return ModuleUseSubject(
            PeerUnitOfWork(MemoryUnitOfWork(database)), PeerUnitOfWork(MemoryUnitOfWork(database)), store, "contract", "empty",
            occupy = { (it as MemoryTransaction).put(row, true) },
            forgetProof = artifacts::clear,
            timing = timing,
        )
    }

    val fastTiming = ContractTiming(waitWindow = Duration.ofMillis(150), deadline = Duration.ofSeconds(2))

    /** Alle Ports laufen unter einer `adapterId`; der Bericht unterscheidet sie über `portId`. */
    const val ADAPTER = "memory"

    private fun persistence(defect: Defect?, timing: ContractTiming) = MemoryPersistence(defect, timing.onManualClock())

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val portEntries: List<Pair<String, (Defect?, ContractTiming) -> ContractReport>> = listOf(
        UnitOfWorkContract.PORT_ID to { defect, timing ->
            UnitOfWorkContract.run(ADAPTER) { persistence(defect, timing).unitOfWork() }
        },
        ObjectStoreContract.PORT_ID to { defect, timing ->
            ObjectStoreContract.run(ADAPTER) { persistence(defect, timing).objectStore() }
        },
        RelationStoreContract.PORT_ID to { defect, timing ->
            RelationStoreContract.run(ADAPTER) { persistence(defect, timing).relationStore() }
        },
        StandCauseStoreContract.PORT_ID to { defect, timing ->
            StandCauseStoreContract.run(ADAPTER) {
                StandCauseContractProbe.subject(persistence(defect, timing).standCauseStore(), defect)
            }
        },
        OutboxStoreContract.PORT_ID to { defect, timing ->
            OutboxStoreContract.run(ADAPTER) { persistence(defect, timing).outboxStore() }
        },
        RecalculationStoreContract.PORT_ID to { defect, timing ->
            RecalculationStoreContract.run(ADAPTER) { persistence(defect, timing).recalculationStore() }
        },
        ModuleUseContract.PORT_ID to { defect, timing ->
            ModuleUseContract.run(ADAPTER) { moduleUse(defect, timing.onManualClock()) }
        },
        InstallationManifestContract.PORT_ID to { defect, timing ->
            InstallationManifestContract.run(ADAPTER) {
                val subject = persistence(null, timing).installationManifestStore()
                if (defect == Defect.MANIFEST_NEUTRAL_VALUES) NeutralManifestContractProbe.subject(subject) else subject
            }
        },
        RecordStoreContract.PORT_ID to { defect, timing ->
            RecordStoreContract.run(ADAPTER) { persistence(defect, timing).recordStore() }
        },
        TenantRegistryContract.PORT_ID to { defect, timing ->
            TenantRegistryContract.run(ADAPTER) { persistence(defect, timing).tenantRegistry() }
        },
        AuditLogContract.PORT_ID to { defect, timing ->
            AuditLogContract.run(ADAPTER) { persistence(defect, timing).auditLog() }
        },
        AuditChainStoreContract.PORT_ID to { defect, timing ->
            AuditChainStoreContract.run(ADAPTER) { persistence(defect, timing).auditChainStore() }
        },
        CounterStoreContract.PORT_ID to { defect, timing ->
            CounterStoreContract.run(ADAPTER) { persistence(defect, timing).counterStore() }
        },
        CommandStoreContract.PORT_ID to { defect, timing ->
            CommandStoreContract.run(ADAPTER) { persistence(defect, timing).commandStore() }
        },
        SecretProviderContract.PORT_ID to { defect, timing ->
            SecretProviderContract.run(ADAPTER) { persistence(defect, timing).secretProvider() }
        },
        ClockContract.PORT_ID to { defect, _ ->
            ClockContract.run(ADAPTER) { MemoryPersistence(defect).clock() }
        },
    )

    val ports = portEntries.toMap()
}
