package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.AuditLogContract
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.InstallationManifestSubject
import java.util.UUID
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
import io.github.pt9912.openiam.blf.testing.StandCauseStoreSubject
import io.github.pt9912.openiam.blf.testing.TOKEN_ATTRIBUTE
import io.github.pt9912.openiam.blf.testing.TenantRegistrySubject
import io.github.pt9912.openiam.blf.testing.UnitOfWorkSubject

/** Eine Datenhaltung im Speicher mit allen Ports; [defect] spielt eine Verletzung in jeden Port ein, den sie betrifft. */
class MemoryPersistence(
    val defect: Defect? = null,
    private val timing: ContractTiming = ContractTiming(clock = ManualContractClock()),
) {
    private val database = MemoryDatabase(defect, timing.clock, timing.deadline)
    private val unitOfWork = MemoryUnitOfWork(database)
    private val objects = MemoryObjectStore(defect, tokenizedAttributes = setOf(TOKEN_ATTRIBUTE))
    private val relations = MemoryRelationStore(defect)
    private val outbox = MemoryOutboxStore(database)
    private val jobs = MemoryRecalculationStore(defect)
    private val table = RecordContractTable.PROBE
    private val records = MemoryRecordStore(defect, declarations)
    private val tenants = MemoryTenantRegistry(defect)
    private val audit = MemoryAuditLog(database, AuditLogContract.INSTALLATION)
    private val chain = MemoryAuditChainStore(database)
    private val counters = MemoryCounterStore(defect)
    private val commands = MemoryCommandStore(defect)
    private val secrets = MemorySecrets(defect)
    private val clock = MemoryClock(defect)

    fun unitOfWork() = UnitOfWorkSubject(unitOfWork, objects, tenants, database.faults, timing)

    fun objectStore() = ObjectStoreSubject(unitOfWork, objects, relations) { types, kinds ->
        val store = MemoryObjectStore(
            defect, setOf(STORE_OBJECT_TYPE).intersect(types), tokenizedAttributes = setOf(TOKEN_ATTRIBUTE),
        )
        val declared = MemoryRelationStore(defect, kinds)
        ObjectStoreReader(MemoryUnitOfWork(database), store, checkNotNull(store.registeredTypes), declared.registeredKinds)
    }

    fun relationStore() = RelationStoreSubject(unitOfWork, relations, objects)
    fun standCauseStore() = StandCauseStoreSubject(unitOfWork, MemoryStandCauseStore(), objects, relations, timing) {
        tx, instance -> objects.insertLegacyFixture(tx, instance.tenantId, instance)
    }

    fun outboxStore() = OutboxStoreSubject(unitOfWork, outbox, outbox.rows)

    fun recalculationStore() = RecalculationStoreSubject(unitOfWork, jobs, timing)

    fun recalculationStoreTypedOnly() = RecalculationStoreSubject(unitOfWork, TypedOnlyRecalculationStore(jobs), timing)

    fun recordStore() = RecordStoreSubject(unitOfWork, records, table, database.writeFaults, timing)
    fun installationManifestStore(): InstallationManifestSubject {
        val snapshot = SchemaSnapshot(
            STORE_OBJECT_TYPE, "", listOf(
                PropertyDefinition("email", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
            ), listOf(
                RelationDefinition("contract_relation", STORE_OBJECT_TYPE, 0, null),
                RelationDefinition("contract_relation_single", STORE_OBJECT_TYPE, 0, 1),
            ),
        )
        val layout = CurrentModuleLayout("manifest-probe", "blf-catalog", listOf(snapshot))
        val unreadable = CurrentModuleLayout("manifest-unavailable", "missing-probe", emptyList())
        val unproven = CurrentModuleLayout("manifest-unproven", "blf-catalog", listOf(snapshot))
        val identities = setOf(
            listOf("record", "blf_allowlist"), listOf("record", "blf_installation_allowlist"),
            listOf("record", "blf_rule_package_lifecycle"),
            listOf("record", "blf_rule_package_receipt"), listOf("record", "blf_rule_package_sequence"),
            listOf("record", "blf_rule_package_state"),
            listOf("object", STORE_OBJECT_TYPE), listOf("object-version", STORE_OBJECT_TYPE),
            listOf("relation", "contract_relation"), listOf("relation", "contract_relation_single"),
            listOf("object-forms", STORE_OBJECT_TYPE, "email"), listOf("object-forms", STORE_OBJECT_TYPE, "phone"),
            listOf(MemoryValueForms.KIND, STORE_OBJECT_TYPE, "email"),
            listOf(MemoryValueForms.KIND, STORE_OBJECT_TYPE, "phone"),
        ).mapTo(mutableSetOf()) { TableIdentity(CanonicalJson.write(it)) }
        val missingDirectory = MemoryInstallationManifestStore(RecordDeclarations.of(emptyMap()), emptyList())
        return InstallationManifestSubject(
            unitOfWork, MemoryInstallationManifestStore(
                declarations, listOf(layout, unreadable, unproven), provisioned = listOf(layout, unreadable),
            ), records, layout, identities, unreadable, unproven,
            occupy = { tx -> objects.insertFixture(tx, ContractTenants.B, ObjectInstance(
                ContractTenants.B, UUID(0, 17), STORE_OBJECT_TYPE, "", 1, emptyMap(),
            )) },
            unreadableDirectory = {
                unitOfWork.execute(TransactionScope.Installation) { tx -> missingDirectory.read(tx).readComplete() }
            },
            commitFaults = database.faults, timing = timing,
        )
    }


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
