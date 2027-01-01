package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.ArchiveState
import io.github.pt9912.openiam.blf.engine.RestoreInitialization
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.StoredAuditRecovery
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditChainStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditLog
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryInstallationManifestStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryTenantRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.IAM_PARTICIPANT_TYPES
import io.github.pt9912.openiam.referenzanwendung.referenceModuleRegistry
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Reihenfolge der Startschritte von `IdentityArchiveStartup` über Kette und Modulverzeichnis im Speicher. */
class RestoreStartReihenfolgeTest {
    private val tenant = TenantId("werkstatt")
    private val scope = TransactionScope.Tenant(tenant)
    private val now = Instant.parse("2026-04-03T10:00:00Z")
    private val steps = mutableListOf<String>()
    private var next = 1L

    /**
     * Mit Angabe steht der Restore in jeder Kette vor dem ersten Ereignis des Starts, und Teilnehmer wirken danach und
     * vor der Ablage; ohne Angabe entfallen Erfassen, Teilnehmer und Prüfung.
     *
     * @spec SPEC-428 Nr. 3 c), d), f) und g)
     */
    @Test
    fun `der Restore steht vor den Wirkungen der Ablage und entfällt ohne Angabe`() {
        val world = World()
        val plain = world.start(null)
        assertEquals(listOf("reachable", "delete", "mark"), steps)
        assertNull(plain.auditVerification)
        assertEquals(listOf("OBJECT_DELETE", "OBJECT_UPDATE"), world.actions(scope))
        assertTrue(world.actions(TransactionScope.Installation).isEmpty())

        steps.clear()
        val restored = world.start(RestoreNotice("restore-1", now, emptyMap()))
        assertEquals(listOf("reachable", "participant", "delete", "mark"), steps)
        assertEquals(listOf("AUDIT_RESTORE", "AUDIT_CHECKPOINT", "OBJECT_DELETE", "OBJECT_UPDATE"),
            world.actions(scope).drop(2))
        assertEquals("AUDIT_RESTORE", world.actions(TransactionScope.Installation).first())
        assertEquals(listOf(tenant, null), checkNotNull(restored.auditVerification).map { it.tenantId })
        assertEquals(world.lastEvent(), checkNotNull(restored.auditVerification).first().checkedToAuditId)
    }

    /**
     * Das Modulverzeichnis entsteht nach der Prüfung der Ablage und vor dem Restore und der Löschung.
     *
     * @spec SPEC-428 Nr. 3 c), d) und f)
     */
    @Test
    fun `die Module sind vor Restore und Ablage eingetragen, aber nicht ohne erreichbare Ablage`() {
        for (restore in listOf(null, RestoreNotice("restore-1", now, emptyMap()))) {
            val world = World()
            world.reachable = false
            assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, assertThrows<InitializationFailed> { world.start(restore) }.code)
            assertTrue(world.artifacts().isEmpty())

            world.reachable = true
            world.deletionFails = true
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<InitializationFailed> { world.start(restore) }.code)
            assertTrue("open-iam-identity" in world.artifacts())
            assertEquals(if (restore == null) 0 else 1, world.actions(scope).count { it == "AUDIT_RESTORE" })
        }
    }

    /**
     * @spec SPEC-222 Nr. 5 · Wiederholung derselben Angabe
     * @spec SPEC-428 Nr. 3 d) bis g) · Erfassung und Prüfung auch ohne Ablage
     * @spec SPEC-411 Nr. 10 b) und e) · erneuter Start mit und ohne Ablage
     */
    @Test
    fun `Abschaltung folgt Restore und Prüfpunkt und die Wiederanbindung wiederholt den Restore nicht`() {
        val world = World()
        val notice = RestoreNotice("restore-2", now, emptyMap())
        val installation = TransactionScope.Installation
        world.start(null, disabled = true)
        val restored = world.start(notice, disabled = true)
        val actions = listOf("ARCHIVE_DISABLED", "AUDIT_RESTORE", "AUDIT_CHECKPOINT", "ARCHIVE_DISABLED")
        assertEquals(actions, world.actions(installation))
        assertEquals(listOf("participant"), steps)
        assertEquals(ArchiveReport.Disabled("CHG"), restored.archive)
        assertEquals(listOf(tenant, null), checkNotNull(restored.auditVerification).map { it.tenantId })
        assertEquals(world.lastEvent(installation), checkNotNull(restored.auditVerification).last().checkedToAuditId)
        steps.clear()
        val enabled = world.start(notice)
        assertEquals(listOf("reachable", "participant", "delete", "mark"), steps)
        assertEquals(ArchiveReport.Enabled(true), enabled.archive)
        assertEquals(actions, world.actions(installation))
        assertEquals(1, world.actions(scope).count { it == "AUDIT_RESTORE" })
        assertEquals(world.lastEvent(), checkNotNull(enabled.auditVerification).first().checkedToAuditId)
    }

    /**
     * @spec SPEC-352 Nr. 2 · Abbruch nach Zeile und nach Audit
     * @spec SPEC-428 Nr. 4 · Initialisierungsfehler beim Schreiben
     * @spec SPEC-446 Nr. 3 · ausschließliche Schlüsselsperre auch ohne Zeile
     */
    @Test
    fun `Fehler nach dem Schreiben von Zustand oder Ereignis rollen beides zurück`() {
        val database = MemoryDatabase()
        val work = MemoryUnitOfWork(database)
        val store = MemoryRecordStore(null, RecordDeclarations.load())
        val chain = MemoryAuditChainStore(database)
        val audit = ChainedAuditWriter(MemoryAuditLog(database, INSTALLATION), INSTALLATION) { now }
        val installation = TransactionScope.Installation
        val table = "blf_installation_archive_state"
        for (failAudit in listOf(false, true)) {
            var locks = 0
            var writes = 0
            val records = object : RecordStore by store {
                override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode): Record? {
                    assertEquals(LockMode.EXCLUSIVE, lock)
                    locks++
                    return store.get(tx, tenantId, table, key, lock)
                }
                override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
                    store.insert(tx, tenantId, table, record)
                    writes++
                    if (!failAudit) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
            }
            val writer = object : AuditWriter by audit {
                override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                    audit.append(tx, scope, events)
                    appends++
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
                var appends = 0
            }
            val state = ArchiveState(work, records, writer, { StoredAuditVerifier.requireInstallationBinding(chain, it) },
                INSTALLATION, { now }, null)
            val failure = assertThrows<InitializationFailed> { state.record(AuditDecisionJustification("CHG")) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
            assertEquals(1, locks)
            assertEquals(1, writes)
            assertEquals(if (failAudit) 1 else 0, writer.appends)
            work.execute(installation) {
                assertTrue(chain.records(it, installation, null, 1).isEmpty())
                assertEquals(0L, store.count(it, null, table, RecordQuery(limit = 1)))
            }
        }
    }

    private inner class World {
        private val database = MemoryDatabase()
        private val work = MemoryUnitOfWork(database)
        private val tenants = MemoryTenantRegistry(null)
        private val chain = MemoryAuditChainStore(database)
        private val audit = ChainedAuditWriter(MemoryAuditLog(database, INSTALLATION), INSTALLATION) { now }
        private val keys = MemoryAuditKeys(null)
        private val manifest = mutableListOf<MemoryInstallationManifestStore>()
        private val modules = referenceModuleRegistry(
            ModuleWriteSession(work, MemoryModuleUseStore(database) { _, _ -> true }), Basiskomposition.registry(), setOf("open-iam-identity"), emptyMap(),
            IAM_PARTICIPANT_TYPES,
        ) { layouts -> MemoryInstallationManifestStore(RecordDeclarations.load(), layouts).also { manifest += it } }
        var reachable = true
        var deletionFails = false

        init {
            work.execute(TransactionScope.Installation) { tenants.insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now)) }
            for (scope in listOf(scope, TransactionScope.Installation)) {
                keys.introduce(scope, "key", AuditKeyAlgorithm.ED25519, Instant.EPOCH, null)
            }
        }

        fun artifacts(): Set<String> = work.execute(TransactionScope.Installation) { tx ->
            manifest.single().read(tx).readComplete().artifactNames
        }

        fun actions(of: TransactionScope): List<String> =
            work.execute(of) { chain.records(it, of, null, Int.MAX_VALUE) }.map { it.event.draft.action }

        fun lastEvent(of: TransactionScope = scope): UUID? = work.execute(of) { chain.readHead(it, of) }.auditId

        private val state = ArchiveState(work, MemoryRecordStore(null, RecordDeclarations.load()), audit,
            { StoredAuditVerifier.requireInstallationBinding(chain, it) }, INSTALLATION, { now }, null)

        fun start(notice: RestoreNotice?, disabled: Boolean = false): PreparedStart {
            modules.close()
            return startAttempt(notice, disabled)
        }

        private fun startAttempt(notice: RestoreNotice?, disabled: Boolean): PreparedStart = IdentityArchiveStartup(
            work, tenants, ::checkArchive, null, { true }, { _, category -> category == MarkCategory.SOURCE_BLOCK }, {},
        ).takeUnless { disabled }.initialize(
            modules, restore = notice?.let(::step), replayDeletions = ::delete,
            recordSettings = { state.record(if (disabled) AuditDecisionJustification("CHG") else null) },
            replayMarks = MarkReplay(MarkCategory.entries.toSet(), { _, _ -> applied("mark", "OBJECT_UPDATE") }, {}),
        )

        private fun step(notice: RestoreNotice): RestoreStep {
            val recovery = StoredAuditRecovery(work, chain, tenants, audit, keys, INSTALLATION, { now }, null)
            val verifier = StoredAuditVerifier(work, chain, tenants, keys, INSTALLATION) { true }
            val participant = object : InitializationParticipant {
                override fun applyRestore(restore: RestoreNotice, restoredTenants: Set<TenantId>) {
                    assertEquals(setOf(tenant), restoredTenants)
                    assertTrue("AUDIT_RESTORE" in actions(TransactionScope.Installation))
                    steps += "participant"
                }
            }
            val initialization =
                RestoreInitialization(work, tenants, recovery, recovery::includesInstallation, verifier, null) { now }
            return RestoreStep(notice, initialization, listOf(participant))
        }

        private fun checkArchive() {
            steps += "reachable"
            if (!reachable) throw BlfException(ErrorCode.ARCHIVE_UNAVAILABLE)
        }

        private fun delete(tenantId: TenantId) {
            assertEquals(tenant, tenantId)
            if (deletionFails) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            applied("delete", "OBJECT_DELETE")
        }

        private fun applied(step: String, action: String) {
            steps += step
            val event = AuditEventDraft(tenantId = tenant, auditId = UUID(0, next++), actor = Actor("system", "archive"),
                action = action, objectRef = ObjectRef("OBJECT", "identity", "object", 1), occurredAt = now,
                correlationId = "start", outcome = "EXECUTED")
            work.execute(scope) { audit.append(it, scope, listOf(event)) }
        }
    }

    private companion object {
        const val INSTALLATION = "werk"
    }
}
