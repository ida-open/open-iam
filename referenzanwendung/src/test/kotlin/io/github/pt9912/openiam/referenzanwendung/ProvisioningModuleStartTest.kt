package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.referenzanwendung.komposition.initialize
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ArchiveDeletionReplay
import io.github.pt9912.openiam.blf.engine.Deregistration
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryClock
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryCounterStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeletionLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryInstallationManifestStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryMarkArchive
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import io.github.pt9912.openiam.blf.testing.memory.MemorySecrets
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.access.AccessMutationParticipant
import io.github.pt9912.openiam.iam.access.AssignmentGate
import io.github.pt9912.openiam.iam.access.AssignmentPeople
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.identity.DormantRelationWriter
import io.github.pt9912.openiam.iam.identity.IdentityMutationParticipant
import io.github.pt9912.openiam.iam.identity.RecordAssignmentRevision
import io.github.pt9912.openiam.iam.identity.RecordIdentityDirectory
import io.github.pt9912.openiam.iam.provisioning.DesiredStateRecorder
import io.github.pt9912.openiam.iam.provisioning.OrderState
import io.github.pt9912.openiam.iam.provisioning.ProvisioningMutationParticipant
import io.github.pt9912.openiam.iam.provisioning.ProvisioningOrder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import io.github.pt9912.openiam.referenzanwendung.komposition.IdentityArchiveStartup
import io.github.pt9912.openiam.referenzanwendung.komposition.MarkReplay
import io.github.pt9912.openiam.referenzanwendung.komposition.ReplaySubjectBinding
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ProvisioningModuleStartTest {
    private val tenant = TenantId("werk-start")
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.parse("2026-04-03T10:00:00Z")
    private val subject = UUID.randomUUID()
    private val targetId = "ziel-werk"
    private val database = MemoryDatabase()
    private val work = MemoryUnitOfWork(database)
    private val tenants = MemoryTenantRegistry(null)
    private val types = Basiskomposition.registry(listOf(AccessTypeModule()))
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

    private inner class Composition(provisioning: Boolean, unreadableDirectory: Boolean = false) {
        private val stores = referenceModuleStores(provisioning) { artifact ->
            MemoryRecordStore(null, declarations(artifact))
        }
        private val identity = stores.getValue("open-iam-identity")
        private val directory = RecordIdentityDirectory(identity, relations)
        private val memory = MemoryStandCauseStore()
        val written = mutableListOf<StandKey.Offers>()
        var failAfterWrite = false
        private val stands = object : StandCauseStore by memory {
            override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
                memory.unite(tx, tenantId, stand, causes)
                if (stand is StandKey.Offers) {
                    written += stand
                    if (failAfterWrite) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
            }
        }

        fun offers(type: String) = work.execute(scope) { tx -> memory.read(tx, tenant, StandKey.Offers(type), null) }

        private val counters = MemoryCounterStore(null)
        private val auditLog = MemoryAuditLog(database, "werk")
        private val audit = ChainedAuditWriter(auditLog, "werk", clock)
        private val events = OutboxEventWriter(MemoryOutboxStore(database))
        private val catalog = object : CatalogView {
            override fun snapshot(typeId: String): SchemaSnapshot? = types.snapshot(typeId)
            override fun relation(relationTypeId: String): RegisteredRelation? = types.snapshots.asSequence().mapNotNull { snapshot ->
                snapshot.relationDefinitions.firstOrNull { it.relationId == relationTypeId }?.let { RegisteredRelation(snapshot.typeId, it) }
            }.firstOrNull()
            override fun deletionDeclarations(typeId: String): DeletionDeclarations? =
                types.snapshot(typeId)?.let { DeletionDeclarations(types.markings.isParticipantRequired(typeId), emptyList()) }
        }
        private val revisions = RecordAssignmentRevision(identity)
        private val participant = IdentityMutationParticipant(identity, directory, DormantRelationWriter(identity, stands, catalog),
            revisions, catalog, types.markings::portAccess, clock, stands)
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
                audit)
        }

        private val accessRecords = stores.getValue("open-iam-access")
        private val assignmentGate = AssignmentGate(objects, relations, accessRecords, events, audit, desired, clock,
            directory, revisions, AssignmentPeople.recorded(directory), accountRegistered = false, standCauses = stands)
        private val accessParticipant = AccessMutationParticipant(assignmentGate, accessRecords, catalog, objects, stands, events, clock)
        private val participants = buildMap<String, MutationParticipant?> {
            put("open-iam-access", accessParticipant)
            put("open-iam-identity", participant)
            stores["open-iam-provisioning"]?.let { store ->
                put("open-iam-provisioning", ProvisioningMutationParticipant(store, relations, catalog, checkNotNull(desired), clock, audit))
            }
        }
        val modules = referenceModuleRegistry(
            ModuleWriteSession(work, MemoryModuleUseStore(database) { _, _ -> true }), types, stores.keys, emptyMap(), IAM_PARTICIPANT_TYPES, participants) { layouts ->
            val directory = MemoryInstallationManifestStore(RecordDeclarations.load(), layouts, provisioned = layouts)
            val broken = MemoryInstallationManifestStore(RecordDeclarations.of(emptyMap()), layouts)
            if (!unreadableDirectory) directory
            else object : InstallationManifestStore by directory {
                override fun read(tx: Transaction): InstallationManifestRead = broken.read(tx)
            }
        }
        private var ready = false
        private val port = ObjectComponent(work, objects, events,
            DefaultAuthorizationStep(tenants, GrantPolicy(GRANTS), MemoryPolicyData(null, MemoryDeterminations()), clock),
            audit, catalog, participants.values.filterNotNull(), clock, ledger = DefaultCommandLedger(MemoryCommandStore(null), clock),
            counters = counters, relations = relations, initialized = { ready }, standCauses = stands)

        fun start() {
            modules.close()
            ready = false
            val probe = ReplaySubjectBinding(work, tenants, objects, counters, participants.values.filterNotNull(), types.snapshots)
            val replay = ArchiveDeletionReplay(deletions, port, modules, tenants, types.snapshots, null)
            val prepared = IdentityArchiveStartup(deletions, marks, work, tenants, modules::requireReplayBinding, probe::applicable,
                { deletions.list(tenant, Instant.MIN, null, 1) },
                { marks.list(tenant, MarkCategory.SOURCE_BLOCK, null, 1) }).initialize(modules, recordSettings = { ArchiveReport.Enabled(false) }, replayDeletions = replay::apply,
                    replayMarks = MarkReplay(emptySet(), { _, _ -> }, {}))
            modules.start(prepared.registration) { ready = true }
        }

        fun read(id: UUID): ObjectInstance = port.get(admin(), "identity", id)

        fun delete(id: UUID) = port.delete(admin(), ObjectDeletion(UUID.randomUUID().toString(), "identity", id, 1))

        private fun admin() = SecurityContext("werk-admin", "USER", "https://idp.example", tenant.value,
            null, setOf("iam-admin"), now, UUID.randomUUID().toString())

        fun archiveAudit() = auditLog.reader.chain(scope).map { it.event.draft }

    }

    /** @spec SPEC-125 g) (8) Der Archivstart mit Auftrag ohne Kontotyp verlangt das installierte Modul. */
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
        val missing = assertThrows<InitializationFailed> { smaller.start() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("open-iam-provisioning", missing.port)
        assertEquals(tenant, missing.tenantId)
        assertEquals(order, savedOrder())
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        assertEquals(listOf(entry), deletions.list(tenant, Instant.MIN, null, 2).entries)
        assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { smaller.read(subject) }.code)
        full.start()
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, assertThrows<BlfException> { full.read(subject) }.code)
        assertNull(work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        val discarded = savedOrder()
        assertEquals(OrderState.DISCARDED, discarded.state)
        assertEquals("SOURCE_OBJECT_DELETED", discarded.lastReasonCode)
        assertNull(discarded.desired)
        assertEquals(order.leaseVersion + 1, discarded.leaseVersion)
        assertEquals(CauseSet.of(order.causes.origins + CauseOrigin.DELETION, order.causes.actors, unknown = true),
            discarded.causes)
        assertEquals("startprobe", discarded.correlationId)
        val audit = full.archiveAudit().filter { it.action in setOf("OBJECT_DELETE", "PROVISIONING_DECISION", "CAUSES_UNKNOWN") }
        assertEquals(setOf("OBJECT_DELETE", "PROVISIONING_DECISION", "CAUSES_UNKNOWN"), audit.map { it.action }.toSet())
        assertEquals(1, audit.map { it.correlationId }.toSet().size)
        assertNotEquals(discarded.correlationId, audit.first().correlationId)
        val before = full.archiveAudit()
        full.start()
        assertEquals(before, full.archiveAudit())
        assertEquals(discarded, savedOrder())
    }

    /**
     * Der reguläre Löschbefehl erreicht keinen Auftrag: Aufträge entstehen allein zu Identitäten, und deren Löschung
     * weist der Kern ab, solange kein `IdentityRemovalParticipant` gebunden ist.
     *
     * @spec SPEC-440 Nr. 6 Abweisung eines teilnehmerpflichtigen Typs
     */
    @Test
    fun `L-13 der reguläre Löschbefehl für eine Identität endet mit POLICY_UNAVAILABLE und lässt den Auftrag stehen`() {
        val full = Composition(true)
        full.start()
        val obj = seedIdentity()
        work.execute(scope) { tx ->
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "anlage")))
            checkNotNull(full.desired).changed(tx, tenant, listOf(subject), causes, "loeschprobe")
        }
        val order = savedOrder()

        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { full.delete(subject) }.code)

        assertEquals(order, savedOrder())
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
    }

    /** @spec SPEC-125 g) (7) und (8) · vollständige registrierte kleinere Komposition erreicht READY nach der Löschwirkung. */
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
        full.modules.close()
        assertEquals(Deregistration.DEREGISTERED, full.modules.deregister("open-iam-provisioning"))
        assertEquals(ModuleBinding.Complete, smaller.modules.deletionBinding())
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        smaller.start()
        assertEquals(ErrorCode.OBJECT_NOT_FOUND, assertThrows<BlfException> { smaller.read(subject) }.code)
        assertNull(work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        assertEquals(listOf(entry), deletions.list(tenant, Instant.MIN, null, 2).entries)
    }

    /** @spec SPEC-125 g) (8) Das nach dem Eintragen nicht lesbare Verzeichnis beendet den Start vor der Anwendung. */
    @Test
    fun `Unlesbares Verzeichnis hält den Archivstart am betroffenen Vertrag an`() {
        val full = Composition(true)
        full.start()
        val obj = seedIdentity()
        val entry = DeletionEntry(tenant, subject, now)
        deletions.append(entry)
        val missing = assertThrows<InitializationFailed> { Composition(false, unreadableDirectory = true).start() }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("blf_installation_module", missing.port)
        assertEquals(tenant, missing.tenantId)
        assertEquals(ModuleBinding.Complete, full.modules.deletionBinding())
        assertEquals(obj, work.execute(scope) { tx -> objects.find(tx, tenant, "identity", subject, false) })
        assertEquals(listOf(entry), deletions.list(tenant, Instant.MIN, null, 2).entries)
    }

    private fun seedOffer(id: UUID, type: String, responsible: String? = null): ObjectInstance {
        val fields = buildMap {
            put("name", TypedValue.Text(type))
            put("relationTypeId", TypedValue.Text(type))
            if (responsible != null) put("responsibleRelationTypeId", TypedValue.Text(responsible))
        }
        val offer = ObjectInstance(tenant, id, "access_offer", checkNotNull(types.snapshot("access_offer")).version, 1, fields)
        work.execute(scope) { tx -> objects.insertFixture(tx, tenant, offer) }
        return offer
    }

    private fun stored(offer: ObjectInstance) =
        work.execute(scope) { tx -> objects.find(tx, tenant, offer.typeId, offer.id, false) }

    private val deleted = CauseSet.of(setOf(CauseOrigin.OPERATION, CauseOrigin.DELETION), emptySet(), unknown = true)

    /** @spec SPEC-423 Nr. 4 b) Beide Arten des gelöschten Angebots zählen auch bei einer weiteren Benennung. */
    @Test
    fun `der Archivstart vereinigt beide Angebotslagen genau einmal`() {
        val app = Composition(false)
        app.start()
        seedIdentity()
        val offer = seedOffer(UUID.randomUUID(), "membership", "owner")
        val kept = seedOffer(UUID.randomUUID(), "backup", "owner")
        deletions.append(DeletionEntry(tenant, offer.id, now))
        app.start()
        assertNull(stored(offer))
        assertEquals(kept, stored(kept))
        assertEquals(deleted, app.offers("membership"))
        assertEquals(deleted, app.offers("owner"))
        val before = app.archiveAudit()
        app.start()
        assertEquals(before, app.archiveAudit())
        assertEquals(listOf(StandKey.Offers("membership"), StandKey.Offers("owner")), app.written.sortedBy { it.relationTypeId })
    }

    /** @spec SPEC-423 Nr. 4 b) Andere Objekte lassen die Angebotslage unberührt, ein Angebot ohne Verantwortliche nennt eine Art. */
    @Test
    fun `nur die genannten Arten erhalten die Urheber der Löschung`() {
        val app = Composition(false)
        app.start()
        seedIdentity()
        val offer = seedOffer(UUID.randomUUID(), "membership")
        deletions.append(DeletionEntry(tenant, subject, now))
        app.start()
        assertEquals(emptyList<StandKey.Offers>(), app.written)
        deletions.append(DeletionEntry(tenant, offer.id, now))
        app.start()
        assertEquals(listOf(StandKey.Offers("membership")), app.written)
        assertEquals(deleted, app.offers("membership"))
        assertNull(stored(offer))
    }

    /** @spec SPEC-423 Nr. 4 b) Der Fehler nach dem Schreiben einer Angebotslage lässt Angebot und Stand unverändert. */
    @Test
    fun `bei Ausfall der Angebotslage scheitert der Start und die Löschung bleibt aus`() {
        val app = Composition(false)
        app.start()
        seedIdentity()
        val offer = seedOffer(UUID.randomUUID(), "membership")
        val previous = app.offers("membership")
        deletions.append(DeletionEntry(tenant, offer.id, now))
        app.failAfterWrite = true
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<InitializationFailed> { app.start() }.code)
        assertEquals(listOf(StandKey.Offers("membership")), app.written)
        assertEquals(offer, stored(offer))
        assertEquals(previous, app.offers("membership"))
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

    private companion object {
        /** Die Rechte der Komposition und das Löschen: So endet der Löschbefehl erst an der fachlichen Abweisung. */
        val GRANTS = Basiskomposition.GRANTS + Grant("iam-admin", "object.delete", "identity")
    }
}
