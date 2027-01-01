package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.referenzanwendung.komposition.initialize
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DeletionDeclarations
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ArchiveDeletionReplay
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
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.identity.RecordIdentityDirectory
import io.github.pt9912.openiam.iam.provisioning.DesiredStateRecorder
import io.github.pt9912.openiam.iam.provisioning.ProvisioningMutationParticipant
import io.github.pt9912.openiam.iam.provisioning.ProvisioningRecords
import io.github.pt9912.openiam.referenzanwendung.komposition.IdentityArchiveStartup
import io.github.pt9912.openiam.referenzanwendung.komposition.MarkReplay
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Folge der Sperren einer Änderung und einer Löschung aus dem Löschprotokoll durch die Objektkomponente mit dem
 * Provisionierungsteilnehmer und zwei Zielen, aufgezeichnet an Speicherdoubles (SPEC-386 Nr. 6, SPEC-440 Nr. 5 l)).
 * `instanz` steht für die Anlage der Prozessinstanzen eines Ereignisses in derselben Transaktion. Eine wartende Instanz
 * setzt die Referenzanwendung erst nach dem Commit fort, ihre Sperre kommt hier nicht vor.
 */
class SperrfolgeAmPortTest {
    private val tenant = TenantId("werk-folge")
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.parse("2026-04-03T10:00:00Z")
    private val subject = UUID.randomUUID()
    private val database = MemoryDatabase()
    private val work = MemoryUnitOfWork(database)
    private val tenants = MemoryTenantRegistry(null)
    private val types = Basiskomposition.registry()
    private val objects = MemoryObjectStore(null, types.snapshots.map { it.typeId }.toSet())
    private val relations = MemoryRelationStore(null)
    private val records = MemoryRecordStore(null, RecordDeclarations.load())
    private val clock = MemoryClock(null).apply { setSource(now) }.clock
    private val stands = MemoryStandCauseStore()
    private val steps = mutableListOf<String>()
    private var ready = true

    private val loggedCounters = object : CounterStore by MemoryCounterStore(null) {
        private val counters = MemoryCounterStore(null)

        override fun lock(
            tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
        ): Long {
            if (counter == CounterKey.Rights) steps += "rechte $mode"
            return counters.lock(tx, tenantId, counter, mode, expected)
        }
    }

    private val loggedObjects = object : ObjectStore by objects {
        override fun find(
            tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
        ): ObjectInstance? {
            if (forUpdate) steps += "objekt"
            return objects.find(tx, tenantId, typeId, objectId, forUpdate)
        }

        override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? {
            steps += "objekt"
            return objects.lockReplaySubject(tx, tenantId, objectId)
        }
    }

    private val loggedRecords = object : RecordStore by records {
        override fun get(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
        ): Record? {
            if (lock != LockMode.NONE) step(table, records.get(tx, tenantId, table, key, LockMode.NONE), key)
            return records.get(tx, tenantId, table, key, lock)
        }

        override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
            step(table, record, emptyList())
            records.insert(tx, tenantId, table, record)
        }

        override fun update(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
            changes: Record,
        ): Boolean {
            step(table, records.get(tx, tenantId, table, key, LockMode.NONE), key)
            return records.update(tx, tenantId, table, key, expected, changes)
        }

        private fun step(table: String, record: Record?, key: List<RecordValue>) {
            val target = (record?.fields?.get("target_id") ?: key.first()) as TypedValue.Text
            if (table == ProvisioningRecords.PAIR_TABLE) steps += "paar ${target.value}"
            if (table == ProvisioningRecords.ORDER_TABLE) steps += "auftrag ${target.value}"
        }
    }

    private val audit = object : AuditWriter {
        private val chained = ChainedAuditWriter(MemoryAuditLog(database, "werk"), "werk", clock)

        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            steps += "kettenkopf"
            chained.append(tx, scope, events)
        }
    }

    private val events = OutboxEventWriter(MemoryOutboxStore(database), ProcessStarter { _, _, _ ->
        steps += "instanz"
    })

    private val catalog = object : CatalogView {
        override fun snapshot(typeId: String): SchemaSnapshot? = types.snapshot(typeId)

        override fun relation(relationTypeId: String): RegisteredRelation? =
            types.snapshots.firstNotNullOfOrNull { snapshot ->
                snapshot.relationDefinitions.firstOrNull { it.relationId == relationTypeId }
                    ?.let { RegisteredRelation(snapshot.typeId, it) }
            }

        override fun deletionDeclarations(typeId: String): DeletionDeclarations? =
            types.snapshot(typeId)?.let { DeletionDeclarations(false, emptyList()) }
    }

    /** Die Konfiguration nennt `ziel-b` vor `ziel-a`. */
    private val desired = DesiredStateRecorder(loggedObjects, relations, loggedRecords,
        RecordIdentityDirectory(records, relations), listOf("ziel-b", "ziel-a").map(::target), clock, audit)
    private val participant = ProvisioningMutationParticipant(loggedRecords, relations, catalog, desired, clock, audit)
    private val port = ObjectComponent(work, loggedObjects, events,
        DefaultAuthorizationStep(tenants, GrantPolicy(GRANTS), MemoryPolicyData(null, MemoryDeterminations()), clock),
        audit, catalog, listOf(participant), clock,
        ledger = DefaultCommandLedger(MemoryCommandStore(null), clock), counters = loggedCounters,
        relations = relations, initialized = { ready }, versionProvenance = objects,
        standCauses = stands)

    private fun target(targetId: String) =
        Basiskomposition.keycloak(tenant, Endpoint("https", "ziel.invalid", 443), targetId = targetId).mit { bound ->
            bound.copy(mapping = bound.mapping.copy(objects = bound.mapping.objects.map { mapping ->
                mapping.copy(accountRule = AccountRule(AccountRule.Mode.ALL))
            }))
        }.bind(SecretProvider { error("Der Fall ruft kein Ziel") })

    /** Eine Identität mit einem offenen Auftrag je Ziel; danach ist die Aufzeichnung leer. */
    private fun seed() {
        work.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        val identity = ObjectInstance(tenant, subject, "identity", checkNotNull(types.snapshot("identity")).version,
            1, mapOf("x_email" to TypedValue.Text("person@example.invalid")))
        work.execute(scope) { tx ->
            objects.insertFixture(tx, tenant, identity)
            records.insert(tx, tenant, "iam_identity_lifecycle", Record(mapOf(
                "identity_id" to TypedValue.Text(subject.toString()), "kind" to TypedValue.Text("PERSON"),
                "state" to TypedValue.Text("ACTIVE"), "since" to TypedValue.Text(now.toString()),
                "ever_active" to TypedValue.Bool(true), "version" to TypedValue.Integer(1),
            )))
            val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "anlage")))
            desired.changed(tx, tenant, listOf(subject), causes, "folgeprobe")
        }
        assertTrue("auftrag ziel-a" in steps && "auftrag ziel-b" in steps, "je Ziel ein Auftrag: $steps")
        steps.clear()
    }

    /** @spec SPEC-440 Nr. 5 l) Objektzeile, Instanz, Paare mit Aufträgen, Kettenkopf */
    @Test
    fun `eine Änderung am Port sperrt Objektzeile, Prozessinstanz, Paare aufsteigend und zuletzt den Kettenkopf`() {
        seed()

        port.update(SecurityContext("werk-admin", "USER", "https://idp.example", tenant.value, null,
            setOf("iam-admin"), now, UUID.randomUUID().toString()),
            ObjectUpdate("folge", "identity", subject, 1, mapOf("x_email" to TypedValue.Text("neu@example.invalid"))))

        assertEquals(listOf("rechte SHARED", "objekt", "instanz", "paar ziel-a", "auftrag ziel-a", "paar ziel-b",
            "auftrag ziel-b", "kettenkopf"), steps.distinct())
    }

    /** @spec SPEC-125 g) (7) Folge beim Anwenden des Löschprotokolls unter erhöhtem Zähler */
    @Test
    fun `eine Löschung aus dem Löschprotokoll sperrt Objektzeile, Paare aufsteigend und zuletzt den Kettenkopf`() {
        seed()
        ready = false
        val deletions = MemoryDeletionLog(null)
        val marks = MemoryMarkArchive(null)
        val modules = referenceModuleRegistry(
            ModuleWriteSession(work, MemoryModuleUseStore(database) { _, _ -> true }), types, listOf("open-iam-provisioning"),
            emptyMap(), IAM_PARTICIPANT_TYPES, mapOf("open-iam-provisioning" to participant)) { layouts ->
            MemoryInstallationManifestStore(RecordDeclarations.load(), layouts)
        }
        val replay = ArchiveDeletionReplay(deletions, port, modules, tenants, types.snapshots, null)
        fun start() {
            modules.close()
            val prepared = IdentityArchiveStartup(deletions, marks, work, tenants, modules::requireReplayBinding,
                { true }, { deletions.list(tenant, Instant.MIN, null, 1) },
                { marks.list(tenant, MarkCategory.SOURCE_BLOCK, null, 1) }).initialize(modules,
                recordSettings = { ArchiveReport.Enabled(false) }, replayDeletions = replay::apply, replayMarks = MarkReplay(emptySet(), { _, _ -> }, {}))
            modules.start(prepared.registration) {}
        }
        start()
        deletions.append(DeletionEntry(tenant, subject, now))
        steps.clear()

        start()

        val locks = steps.distinct()
        assertEquals(listOf("rechte ADVANCE", "objekt", "paar ziel-a", "auftrag ziel-a", "paar ziel-b",
            "auftrag ziel-b"), locks.filter { it != "instanz" && it != "kettenkopf" })
        assertEquals("kettenkopf", steps.last())
        assertEquals(1, steps.count { it == "kettenkopf" })
    }

    private companion object {
        val GRANTS = Basiskomposition.GRANTS + Grant("iam-admin", "object.update", "identity")
    }
}
