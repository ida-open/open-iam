package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.StoredAuditRecovery
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Collections
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Start der Komposition mit Restore-Angabe gegen PostgreSQL. Eine Sicherung ist eine Kopie der Datenbank, der Restore
 * eine neue Datenbank aus ihr; die Ablage behält ihren Stand.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RestoreAngabePostgresTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val restoredAt = now.minusSeconds(60).plusNanos(123_456)
    private val lookupKeys = PgLookupKeys()
    private val registry = Basiskomposition.registry(listOf(PrincipalReadTestTypes), "referenzanwendung")
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        installDerivedSchema(SCHEMA, Referenzschema.registry(registry), work)
        archive = ArchivePostgresFixture(work.resolve("restore-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * Nach dem Zurücksetzen der Datenhaltung scheitert der Start an der angehaltenen Ablage, ohne einen Restore zu
     * erfassen. Mit erreichbarer Ablage steht der Restore in jeder Kette vor der Löschung, und Löschung und Vermerk
     * wirken; ein dritter Start mit derselben Angabe erfasst nichts erneut.
     *
     * @spec SPEC-085 E2E-025 mit Restore-Angabe
     * @spec SPEC-428 Nr. 3 c), d), f) und g)
     * @spec LH-QA-08 a)
     * @spec LH-FA-06
     */
    @Test
    fun `Restore mit getrennter Ablage wird einmal erfasst und wendet Löschung und Vermerk an`() {
        val world = World("restore_archive_live")
        val target = world.start().use { app -> world.create(app) }
        val restored = world.restored("restore_archive_backup", "restore_archive_back")
        val mark = UUID.randomUUID()
        val stored = archive.archive()
        stored.append(DeletionEntry(world.tenant, target, now))
        stored.append(MarkEntry(world.tenant, MarkCategory.SOURCE_BLOCK, mark.toString(), MarkOp.SET, blockPayload(), now))

        archive.stop()
        try {
            val failure = assertThrows<InitializationFailed> { restored.start(notice(), stored) }
            assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, failure.code)
        } finally {
            archive.start()
        }
        assertTrue(restored.restores().isEmpty())
        assertNotNull(restored.stored(target))

        val back = archive.archive()
        repeat(2) {
            restored.start(notice(), back).use { app ->
                val report = checkNotNull(app.auditVerification)
                assertEquals(listOf(restored.tenant, null), report.map { it.tenantId })
                assertTrue(report.all { chain -> chain.findings.none { it.severity == FindingSeverity.MANIPULATION } })
                assertTrue(report.all { chain -> FindingCode.RESTORE_GAP in chain.findings.map { it.code } })
            }
            assertNull(restored.stored(target))
            assertTrue(restored.hasBlock(mark))
            val actions = restored.events(restored.scope).map { it.draft.action }
            assertEquals(1, actions.count { it == "AUDIT_RESTORE" })
            assertTrue(actions.indexOf("AUDIT_RESTORE") < actions.indexOf("OBJECT_DELETE"), actions.toString())
            assertEquals(listOf("AUDIT_RESTORE", "AUDIT_CHECKPOINT"),
                restored.events(TransactionScope.Installation).map { it.draft.action })
            assertNull(checkNotNull(restored.restores(TransactionScope.Installation).single().draft.chainMaintenance)
                .headAuditId)
        }
    }

    /**
     * Zwei gleichzeitig startende Instanzen mit derselben Angabe ergeben je Kette ein Ereignis und einen Prüfpunkt, und
     * beide führen die Prüfung.
     *
     * @spec SPEC-085 E2E-028, Teil `restore`
     * @spec SPEC-222 Nr. 5
     * @spec LH-QA-08 a)
     */
    @Test
    fun `zwei Instanzen mit derselben Angabe erfassen den Restore einmal`() {
        val world = World("restore_two_instances")
        world.start().close()
        world.signer.hold()

        val reports = together { world.start(notice()).use { app -> checkNotNull(app.auditVerification) } }

        for (report in reports) assertEquals(listOf(world.tenant, null), report.map { it.tenantId })
        for (scope in listOf(world.scope, TransactionScope.Installation)) {
            assertEquals(1, world.restores(scope).size)
            assertEquals(1, world.gapCheckpoints(scope).size)
        }
    }

    /**
     * Ohne erreichbaren Schlüssel startet die Instanz mit ausstehendem Prüfpunkt. Ein Start ohne Angabe oder mit
     * anderer Nummer holt ihn nicht nach; zwei gleichzeitige Nachholungen mit derselben Angabe in Nanosekunden ergeben
     * einen Prüfpunkt, eine andere `restoreId` erfasst erneut.
     *
     * @spec SPEC-222 Nr. 5
     * @spec LH-QA-08 a)
     */
    @Test
    fun `ein ausstehender Prüfpunkt entsteht allein mit derselben Angabe und einmal`() {
        val world = World("restore_pending")
        world.start().use { world.create(it) }
        world.signer.reachable = false
        world.start(notice()).use { app ->
            assertTrue(checkNotNull(app.auditVerification).all { chain ->
                FindingCode.CHECKPOINT_NEWEST_MISSING !in chain.findings.map { it.code }
            })
        }
        val event = world.restores().single()
        assertTrue(world.gapCheckpoints().isEmpty())
        world.event()
        world.signer.reachable = true

        world.start().close()
        world.start(notice(lastKnown = 5)).close()
        assertTrue(world.gapCheckpoints().isEmpty())
        assertTrue(world.signer.signed.none { it == world.scope })

        val head = world.event()
        world.signer.hold()
        together { world.recovery().recordRestore(world.tenant, RESTORE, restoredAt, 4) }.forEach(::assertTrue)

        val checkpoint = world.gapCheckpoints().single()
        val gap = checkNotNull(checkpoint.gap)
        assertEquals(checkNotNull(event.draft.chainMaintenance).gap, gap)
        assertEquals(restoredAt.truncatedTo(ChronoUnit.MILLIS), gap.to)
        assertEquals(5L to head.draft.auditId, checkpoint.sequence to checkpoint.headAuditId)
        assertEquals(listOf(event.draft.auditId), world.restores().map { it.draft.auditId })
        assertEquals(1, world.events(world.scope).count { it.draft.action == "AUDIT_CHECKPOINT" })

        world.start(notice(restoreId = "restore-2")).close()
        assertEquals(listOf(RESTORE, "restore-2"), world.restores().map { it.draft.chainMaintenance?.restoreId })
        assertEquals(2, world.gapCheckpoints().size)
    }

    /**
     * Ohne `INSTALLATION_ID` entfällt die nie geführte Kette der Installation; besteht sie, scheitert die
     * Initialisierung.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `ohne Kennung entscheidet der Kettenkopf der Installation in PostgreSQL`() {
        val world = World("restore_unbound")
        val unbound = world.recovery(installationId = null)
        assertFalse(unbound.includesInstallation())
        world.recovery().recordInstallationRestore(RESTORE, restoredAt, null)
        val failure = assertThrows<InitializationFailed> { unbound.includesInstallation() }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID to "INSTALLATION_ID", failure.code to failure.parameter)
    }

    /** Führt [work] in zwei Threads aus, die gemeinsam beginnen. */
    private fun <T> together(work: () -> T): List<T> = Executors.newFixedThreadPool(2).use { threads ->
        val start = CyclicBarrier(2)
        List(2) {
            threads.submit(Callable {
                start.await(WAIT_SECONDS, TimeUnit.SECONDS)
                work()
            })
        }.map { it.get(WAIT_SECONDS, TimeUnit.SECONDS) }
    }

    private fun notice(restoreId: String = RESTORE, lastKnown: Long = 4) =
        RestoreNotice(restoreId, restoredAt, lastKnownSequences = tenantNumbers(lastKnown), installationSequence = lastKnown)

    private fun tenantNumbers(lastKnown: Long) = known.associate { it.value to lastKnown }

    private val known = mutableListOf<TenantId>()

    private fun blockPayload() = CanonicalJson.write(mapOf("kind" to "UNLINKED", "sourceId" to UUID.randomUUID().toString(),
        "identityId" to UUID.randomUUID().toString(), "keyId" to "active", "mac" to "0".repeat(43)))

    /** Eine Installation in der Datenbank [database] mit einem Mandanten und ihren Schlüsseln. */
    private inner class World private constructor(
        private val database: String, private val url: String, val tenant: TenantId, val signer: HaltenderSigner,
    ) {
        val scope = TransactionScope.Tenant(tenant)
        private val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        private val chain = PostgresAuditChainStore(Basiskomposition.INSTALLATION_ID)
        private var next = 1L

        constructor(database: String) : this(
            database, createProbeDatabase(database, SCHEMA), TenantId("t-" + UUID.randomUUID().toString().take(8)),
            HaltenderSigner(),
        ) {
            unit.execute(TransactionScope.Installation) {
                PostgresTenantRegistry().insert(it, Tenant(tenant, TenantState.ACTIVE, 1, now.minusSeconds(3_600)))
            }
            known.clear()
            known += tenant
            lookupKeys.register(tenant)
            listOf(scope, TransactionScope.Installation).forEach(signer::introduce)
            event(now.minusSeconds(3_600))
        }

        /** Sicherung nach [backup] und Rücksetzung daraus in die neue Datenbank [database]. */
        fun restored(backup: String, database: String): World {
            createProbeDatabase(backup, this.database)
            return World(database, createProbeDatabase(database, backup), tenant, signer)
        }

        fun start(restore: RestoreNotice? = null, stored: PostgresArchive = archive.archive()) = Basiskomposition(
            { DriverManager.getConnection(url) }, GRANTS, clock = Clock { now }, registry = registry,
            identityLookupKeys = lookupKeys, identityDeletionArchive = stored, identityMarkArchive = stored,
            restore = restore, auditKeys = signer,
        )

        fun recovery(installationId: String? = Basiskomposition.INSTALLATION_ID) = StoredAuditRecovery(
            unit, PostgresAuditChainStore(installationId), PostgresTenantRegistry(),
            ChainedAuditWriter(PostgresAuditLog(installationId), installationId) { now }, signer, installationId,
            { now }, null,
        )

        fun create(app: Basiskomposition): UUID = app.commands.create(
            SecurityContext("a-person", "USER", "https://idp.example", tenant.value, null, setOf("iam-admin"), now,
                UUID.randomUUID().toString()),
            ObjectCreation(UUID.randomUUID().toString(), "principal_probe", emptyMap()),
        ).objectId

        fun event(at: Instant = now): AuditEvent {
            val draft = AuditEventDraft(tenantId = tenant, auditId = UUID(1, next++), actor = Actor("test", "principal"),
                action = "OBJECT_CREATE", objectRef = ObjectRef("OBJECT", null, "id-$next", 1), occurredAt = at,
                correlationId = "event-$next", outcome = "EXECUTED")
            val writer = ChainedAuditWriter(PostgresAuditLog(Basiskomposition.INSTALLATION_ID),
                Basiskomposition.INSTALLATION_ID) { at }
            unit.execute(scope) { writer.append(it, scope, listOf(draft)) }
            return events(scope).last()
        }

        fun events(of: TransactionScope): List<AuditEvent> =
            unit.execute(of) { chain.records(it, of, null, Int.MAX_VALUE) }.map { it.event }

        fun restores(of: TransactionScope = scope): List<AuditEvent> =
            events(of).filter { it.draft.action == "AUDIT_RESTORE" }

        fun gapCheckpoints(of: TransactionScope = scope): List<AuditCheckpoint> =
            unit.execute(of) { chain.checkpoints(it, of) }.filter { it.gap != null }

        fun stored(id: UUID) = unit.execute(scope) {
            PostgresRegisteredObjectStore(registry.snapshots).find(it, tenant, "principal_probe", id, false)
        }

        fun hasBlock(id: UUID): Boolean = unit.execute(scope) {
            PostgresRecordStore().get(it, tenant, "iam_source_block", listOf(RecordValue.Uuid(id)), LockMode.NONE)
        }?.fields?.get("kind") == TypedValue.Text("UNLINKED")
    }

    /**
     * Schlüssel im Speicher. Nach [hold] wartet der erste Lesende kurz auf einen zweiten; hält der erste die Sperre des
     * Kettenkopfs, läuft seine Frist ab.
     */
    private class HaltenderSigner : AuditKeyProvider {
        private val keys = MemoryAuditKeys(null)
        val signed: MutableList<TransactionScope> = Collections.synchronizedList(mutableListOf())
        @Volatile private var second = CountDownLatch(0)

        var reachable = true
            set(value) {
                field = value
                keys.setReachable(value)
            }

        fun introduce(scope: TransactionScope) =
            keys.introduce(scope, "audit-key", AuditKeyAlgorithm.ED25519, Instant.EPOCH, null)

        fun hold() {
            second = CountDownLatch(2)
        }

        override fun keys(scope: TransactionScope): List<AuditSigningKey> {
            second.countDown()
            second.await(HOLD_SECONDS, TimeUnit.SECONDS)
            return keys.keys(scope)
        }

        override fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray {
            signed += scope
            return keys.sign(scope, keyId, data)
        }
    }

    private companion object {
        const val SCHEMA = "restore_schema"
        const val RESTORE = "restore-1"
        const val HOLD_SECONDS = 2L
        const val WAIT_SECONDS = 60L
        val GRANTS = Basiskomposition.GRANTS + Grant("iam-admin", "object.create", "principal_probe")
    }
}
