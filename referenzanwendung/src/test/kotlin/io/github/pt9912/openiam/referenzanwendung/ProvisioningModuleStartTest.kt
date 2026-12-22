package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.iam.identity.DormantRelationWriter
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.Deregistration
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeletionLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryInstallationManifestStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryLookupKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemorySecrets
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.identity.IdentityMutationParticipant
import io.github.pt9912.openiam.iam.identity.RecordAssignmentRevision
import io.github.pt9912.openiam.iam.identity.RecordIdentityDirectory
import io.github.pt9912.openiam.iam.provisioning.DesiredStateRecorder
import io.github.pt9912.openiam.iam.provisioning.OrderState
import io.github.pt9912.openiam.iam.provisioning.ProvisioningOrder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import io.github.pt9912.openiam.referenzanwendung.komposition.IdentityArchiveStartup
import io.github.pt9912.openiam.referenzanwendung.komposition.ReplaySubjectBinding
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** @spec SPEC-125 g) (8) Der Archivstart mit Auftrag ohne Kontotyp verlangt das installierte Modul. */
class ProvisioningModuleStartTest {
    private val tenant = TenantId("werk-start")
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.parse("2026-04-03T10:00:00Z")
    private val subject = UUID.randomUUID()
    private val targetId = "ziel-werk"
    private val database = MemoryDatabase()
    private val work = MemoryUnitOfWork(database)
    private val tenants = MemoryTenantRegistry(null)
    private val types = Basiskomposition.registry()
    private val objects = MemoryObjectStore(null, types.snapshots.map { it.typeId }.toSet())
    private val relations = MemoryRelationStore(null)
    private val deletions = MemoryDeletionLog(null)
    private val marks = MemoryMarkArchive(null)
    private val clock = MemoryClock(null).apply { setSource(now) }.clock
    private val secrets = MemorySecrets(null).provider
    private var secretReads = 0
    private val records = MemoryRecordStore(null, RecordDeclarations.load())

    private fun declarations(artifact: String?): RecordDeclarations {
        if (artifact == null) return RecordDeclarations.of(emptyMap())
        val path = RecordDeclarations.RESOURCE_DIRECTORY + artifact + ".yaml"
        return RecordDeclarations.of(mapOf(path to checkNotNull(javaClass.classLoader.getResource(path)).readText()))
    }

    private inner class Composition(provisioning: Boolean, directorySource: RecordDeclarations? = null) {
        private val stores = referenceModuleStores(provisioning) { artifact ->
            MemoryRecordStore(null, declarations(artifact))
        }
        private val identity = stores.getValue("open-iam-identity")
        private val directory = RecordIdentityDirectory(identity, relations)
        private val participant = IdentityMutationParticipant(
            identity, directory, DormantRelationWriter(identity, MemoryStandCauseStore(), CatalogView(types::snapshot)),
            RecordAssignmentRevision(identity),
            CatalogView(types::snapshot), types.markings::portAccess, clock,
        )
        val modules = referenceModuleRegistry(work, types,
            stores.keys, emptyMap(), mapOf("open-iam-identity" to participant)) { layouts ->
            MemoryInstallationManifestStore(directorySource ?: RecordDeclarations.load(), layouts)
        }
        val desired = stores["open-iam-provisioning"]?.let { store ->
            val target = Basiskomposition.keycloak(tenant, Endpoint("https", "ziel.invalid", 443), targetId = targetId)
            val binding = target.mit { configured ->
                val mappings = configured.mapping.objects.map { mapping ->
                    mapping.copy(accountRule = AccountRule(AccountRule.Mode.ALL))
                }
                configured.copy(mapping = configured.mapping.copy(objects = mappings))
            }.bind(SecretProvider { reference ->
                secretReads += 1
                secrets.resolve(reference)
            })
            DesiredStateRecorder(objects, relations, store, directory, listOf(binding), clock,
                ChainedAuditWriter(MemoryAuditLog(database), "werk", clock))
        }

        fun start() {
            val probe = ReplaySubjectBinding(work, tenants, objects, MemoryCounterStore(null), listOf(participant),
                types.snapshots)
            IdentityArchiveStartup(deletions, marks, work, tenants, modules::requireReplayBinding, probe::applicable,
                { deletions.list(tenant, Instant.MIN, null, 1) },
                { marks.list(tenant, MarkCategory.SOURCE_BLOCK, null, 1) }).initialize(modules)
        }
    }

    @Test
    fun `Fehlendes Provisionierungsmodul hält vor der Anwendung des Auftrags ohne Kontotyp`() {
        val full = Composition(true)
        full.start()
        assertNull(types.snapshot("account"))
        val obj = seedIdentity()
        work.execute(scope) { tx ->
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "anlage")))
            checkNotNull(full.desired).changed(tx, tenant, listOf(subject), causes, "startprobe")
        }
        val order = savedOrder()
        assertEquals(OrderState.PENDING, order.state)
        assertEquals(subject, order.subjectId)
        val smaller = Composition(false)
        assertNull(smaller.desired)
        smaller.start()
        val entry = DeletionEntry(tenant, subject, now)
        deletions.append(entry)
        assertEquals(ModuleBinding.Complete, full.modules.deletionBinding())
        val complete = assertThrows<InitializationFailed> { full.start() }
        assertEquals("ArchiveRestore", complete.port)
        val missing = assertThrows<InitializationFailed> { smaller.start() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("open-iam-provisioning", missing.port)
        assertEquals(tenant, missing.tenantId)
        assertEquals(order, savedOrder())
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        assertEquals(listOf(entry), deletions.list(tenant, Instant.MIN, null, 2).entries)
    }

    @Test
    fun `Ohne Moduldaten ist die Bindung nötig bis die vollständige Komposition regulär austrägt`() {
        val full = Composition(true)
        full.start()
        val obj = seedIdentity()
        val smaller = Composition(false)
        val entry = DeletionEntry(tenant, subject, now)
        deletions.append(entry)
        val missing = assertThrows<InitializationFailed> { smaller.start() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("open-iam-provisioning", missing.port)
        assertEquals(tenant, missing.tenantId)
        assertEquals(Deregistration.DEREGISTERED, full.modules.deregister("open-iam-provisioning"))
        assertEquals(ModuleBinding.Complete, smaller.modules.deletionBinding())
        val readyForRestore = assertThrows<InitializationFailed> { smaller.start() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, readyForRestore.code)
        assertEquals("ArchiveRestore", readyForRestore.port)
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        assertEquals(listOf(entry), deletions.list(tenant, Instant.MIN, null, 2).entries)
    }

    @Test
    fun `Unlesbares Verzeichnis hält den Archivstart am betroffenen Vertrag an`() {
        val full = Composition(true)
        full.start()
        val obj = seedIdentity()
        val entry = DeletionEntry(tenant, subject, now)
        deletions.append(entry)
        val unreadable = RecordDeclarations.of(emptyMap())
        val missing = assertThrows<InitializationFailed> { Composition(false, unreadable).start() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("blf_installation_module", missing.port)
        assertEquals(tenant, missing.tenantId)
        assertEquals(ModuleBinding.Complete, full.modules.deletionBinding())
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        assertEquals(listOf(entry), deletions.list(tenant, Instant.MIN, null, 2).entries)
    }

    @AfterEach
    fun `Die Speicherprobe liest keine Zielgeheimnisse`() {
        assertEquals(0, secretReads)
    }

    private fun seedIdentity(): ObjectInstance {
        work.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        val obj = ObjectInstance(tenant, subject, "identity", checkNotNull(types.snapshot("identity")).version,
            1, mapOf("x_email" to TypedValue.Text("person@example.invalid")))
        work.execute(scope) { tx ->
            objects.insertFixture(tx, tenant, obj)
            records.insert(tx, tenant, "iam_identity_lifecycle", Record(mapOf(
                "identity_id" to TypedValue.Text(subject.toString()), "kind" to TypedValue.Text("PERSON"),
                "state" to TypedValue.Text("ACTIVE"), "since" to TypedValue.Text(now.toString()),
                "ever_active" to TypedValue.Bool(true), "version" to TypedValue.Integer(1),
            )))
        }
        return obj
    }

    private fun savedOrder(): ProvisioningOrder = work.execute(scope) { tx ->
        val id = ProvisioningOrder.orderId(ProvisioningOrder.commandId(targetId, subject, 1))
        val key = ProvisioningRecords.orderKey(id)
        val row = records.get(tx, tenant, ProvisioningRecords.ORDER_TABLE, key, LockMode.NONE)
        ProvisioningRecords.order(tenant, checkNotNull(row))
    }
}
