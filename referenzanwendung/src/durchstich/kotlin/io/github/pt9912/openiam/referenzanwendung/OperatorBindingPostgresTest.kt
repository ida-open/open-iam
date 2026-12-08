package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditSingleHolderTransition
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Endpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SingleHolder
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.OperatorSourceProfile
import io.github.pt9912.openiam.blf.testing.BindingChange
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.OperatorBindingScenarios
import io.github.pt9912.openiam.blf.testing.OperatorBindingSourceFixture
import io.github.pt9912.openiam.blf.testing.OperatorBindingSubject
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Betreiberübergabe mit produktiver Persistenz, Rechtezähler und Audit. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OperatorBindingPostgresTest {
    private lateinit var url: String
    private val modules = listOf("blf-security", "durchstich-record")
    private val records = PostgresRecordStore(javaClass.classLoader, modules)
    private val tenants = PostgresTenantRegistry()
    private val counters = PostgresCounterStore()
    private val chain = PostgresAuditChainStore(INSTALLATION)
    private val clock = Clock { Instant.EPOCH }
    private val writer = ChainedAuditWriter(PostgresAuditLog(INSTALLATION), INSTALLATION, clock)
    private val uow = PostgresUnitOfWork(::connect)

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, modules)
        url = installDerivedSchema("operator_binding_probe", schema, work)
    }

    @BeforeEach
    fun reset() {
        connect().use { connection ->
            connection.createStatement().use { it.execute(
                "TRUNCATE blf_tenant, blf_policy_revision, blf_audit, blf_audit_head, " +
                    "blf_operator_binding, blf_operator_binding_state, blf_installation_binding_claim, " +
                    "blf_installation_durchstich_record",
            ) }
        }
        uow.execute(TransactionScope.Installation) { tx ->
            for (tenantId in listOf(A, B)) tenants.insert(tx, Tenant(tenantId, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
    }

    @Test
    fun `die Betreiberbindungs-Vertragsfälle laufen gegen PostgreSQL und die echte Auditkette`() {
        OperatorBindingScenarios.run("postgresql") {
            reset()
            val fixture = Fixture()
            OperatorBindingSubject(fixture.port, fixture)
        }.assertPassed()
    }

    @Test
    fun `unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen`() {
        val port = adoption()
        val source = OperatorBinding(A, "custom", BindingKind.SOURCE, "ghost", location = "/anders")
        assertEquals(ErrorCode.OPERATOR_BINDING_INVALID,
            assertThrows<BlfException> { port.apply(A, listOf(source), emptyList()) }.code)
        assertTrue(port.adopted(A).isEmpty())
        assertTrue(claims().isEmpty())
        assertNull(version(A))
    }

    @Test
    fun `eine unaufgeloeste Entfernen-ID ohne Teilnehmer sperrt den bisherigen Zugang bis zum Erfolg`() {
        val port = adoption()
        val accepted = target(A)
        port.apply(A, listOf(accepted), emptyList())
        assertNotNull(port.activeTarget(A, "target", "binding", "keycloak"))
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE,
            assertThrows<BlfException> { port.apply(A, listOf(accepted), listOf("restore-old")) }.code)
        assertEquals(listOf(accepted), port.adopted(A))
        assertEquals(1L, version(A))
        assertEquals(1, events(A).size)
        assertNull(port.activeTarget(A, "target", "binding", "keycloak"))
        port.apply(A, listOf(accepted), emptyList())
        assertNotNull(port.activeTarget(A, "target", "binding", "keycloak"))
        assertEquals(1, events(A).size)
    }

    @Test
    fun `ein freier Wert wartet auf Commit und nach Rollback uebernimmt der zweite Mandant`() {
        compete(rollback = false)
        reset()
        compete(rollback = true)
    }

    private fun compete(rollback: Boolean) {
        val reachedAudit = CountDownLatch(1)
        val release = CountDownLatch(1)
        val waitingPid = CompletableFuture<Int>()
        val first = adoption(audit = auditWriter { tx, scope, events ->
            reachedAudit.countDown()
            check(release.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            if (rollback) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            writer.append(tx, scope, events)
        })
        val second = adoption(transaction = PostgresUnitOfWork {
            connect().also { connection ->
                connection.createStatement().use { statement ->
                    statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
                        rows.next()
                        waitingPid.obtrudeValue(rows.getInt(1))
                    }
                }
            }
        })
        Executors.newFixedThreadPool(2).use { pool ->
            val accepted = pool.submit<ErrorCode?> { outcome { first.apply(A, listOf(target(A)), emptyList()) } }
            try {
                assertTrue(reachedAudit.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                val waiting = pool.submit<ErrorCode?> { outcome { second.apply(B, listOf(target(B)), emptyList()) } }
                awaitWait(waitingPid)
                assertFalse(waiting.isDone)
                release.countDown()
                assertEquals(if (rollback) ErrorCode.PERSISTENCE_UNAVAILABLE else null,
                    accepted.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertEquals(if (rollback) null else ErrorCode.OPERATOR_BINDING_INVALID,
                    waiting.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertEquals(listOf(if (rollback) B.value else A.value), claims().values.toList())
            } finally {
                release.countDown()
            }
        }
    }

    @Test
    fun `ein fehlender Mandant hinterlaesst auch nach Restore keinen reaktivierbaren Stand`() {
        val missing = TenantId("unregistered")
        val port = adoption()
        val binding = target(missing)
        assertEquals(ErrorCode.TENANT_UNKNOWN, outcome { port.apply(missing, listOf(binding), emptyList()) })
        assertNull(version(missing))
        assertTrue(port.adopted(missing).isEmpty())
        assertTrue(claims().isEmpty())
        assertTrue(events(missing).isEmpty())

        port.applyRestore(RestoreNotice("missing-tenant", Instant.EPOCH, emptyMap()))
        uow.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(missing, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        port.apply(B, listOf(target(B)), emptyList())
        assertEquals(ErrorCode.OPERATOR_BINDING_INVALID, outcome { port.apply(missing, listOf(binding), emptyList()) })
        assertEquals(listOf(B.value), claims().values.toList())
        assertNull(port.activeTarget(missing, "target", "binding", "keycloak"))
        assertNull(version(missing))
    }

    @Test
    fun `Claims werden erst nach dem letzten Verweis frei und Restore entwertet Vollstaende`() {
        val fixture = Fixture()
        val port = fixture.port
        val one = target(A)
        val two = one.copy(bindingId = "second", targetId = "another")
        port.apply(A, listOf(one, two), emptyList())
        port.apply(A, listOf(two), listOf(one.bindingId))
        assertEquals(listOf("target"), fixture.removedTargets(A))
        assertEquals(listOf(A.value), claims().values.toList())
        port.apply(B, listOf(target(B).copy(secretRefs = listOf(SecretRef("other", "credential")))), emptyList())
        uow.execute(TransactionScope.Installation) { assertEquals(1, port.releaseClaims(it, A, 3)) }
        assertEquals(listOf(B.value), claims().values.toList())
        assertNotNull(port.activeTarget(B, "target", "binding", "keycloak"))
        adoption().applyRestore(RestoreNotice("test-restore", Instant.EPOCH, emptyMap()))
        assertTrue(claims().isEmpty())
        assertTrue(port.adopted(A).isEmpty())
        assertTrue(port.adopted(B).isEmpty())
        assertNull(port.activeTarget(B, "target", "binding", "keycloak"))
    }

    @Test
    fun `Claim-Schluessel halten die drei kanonischen Vorräume auseinander`() {
        val port = adoption()
        val binding = target(A).copy(
            secretRefs = listOf(SecretRef("a/b", "c"), SecretRef("a", "b/c")),
            workloadIdentity = "shared",
            location = "shared",
        )
        port.apply(A, listOf(binding), emptyList())
        assertEquals(setOf(
            "a9eaa778722b92d6a0d3764f411ff6b52d2e260625298eadf37ab75539b8419e",
            "e98b50927cea9ad9661467ac8ee7a53a5ed26259e051c79ec7a276e525ebf5dc",
            "a6524646662dff7e7ba754a113c2c2a6de12834adffa10a04e1d1abd1191daa8",
            "5336752f84a54139a2c3dac0f3a93e3d3bf74a4ef713f4a6d54e86973cab21e1",
        ), claims().keys)
    }

    @Test
    fun `Erklaerungen aendern nach Wirkung den Rechtezaehler und jede Annahme mit Erklaerung warnt`() {
        val port = adoption()
        val first = target(A).copy(adapterType = "vault", singleHolder = SingleHolder("entity", "DEC-1"))
        val second = first.copy(singleHolder = SingleHolder("entity", "DEC-2"))
        val warnings = ArrayList<LogRecord>()
        val logger = Logger.getLogger(AdoptOperatorBindings::class.java.name)
        val collector = object : Handler() {
            override fun publish(record: LogRecord) { warnings.add(record) }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(collector)
        try {
            assertEquals(ErrorCode.OPERATOR_BINDING_INVALID, assertThrows<BlfException> {
                port.apply(A, listOf(first.copy(singleHolder = SingleHolder("User", "DEC-1"))), emptyList())
            }.code)
            port.apply(A, listOf(first), emptyList())
            assertEquals(1L, revision(A))
            port.apply(A, listOf(second), emptyList())
            assertEquals(1L, revision(A))
            port.apply(A, listOf(second), emptyList())
            assertEquals(2L, version(A))
            assertEquals(3, warnings.size)
            assertTrue(warnings.all { it.parameters.toList() == listOf("target", "entity") })
            val replacement = second.copy(bindingId = "replacement")
            port.apply(A, listOf(replacement), listOf(second.bindingId))
            assertEquals(2L, revision(A))
            port.apply(A, listOf(replacement.copy(singleHolder = null)), emptyList())
            assertEquals(3L, revision(A))
            val changes = events(A).mapNotNull { it.draft.bindingChange }.flatMap { it.singleHolder }
            assertEquals(listOf("DECLARED", "CHANGED", "WITHDRAWN", "DECLARED", "WITHDRAWN"),
                changes.map { it.change.name })
            assertTrue(changes.filter { it.change == AuditSingleHolderTransition.WITHDRAWN }
                .all { it.justification == null })
        } finally {
            logger.removeHandler(collector)
        }
    }

    @Test
    fun `eine spaetere lokale Stoerung kann nicht hinter einem fruehen Commit verschwinden`() {
        val afterCommit = CountDownLatch(1)
        val publishCommit = CountDownLatch(1)
        val secondStarts = CountDownLatch(1)
        val successfulWrite = ThreadLocal<Boolean>()
        val writes = AtomicInteger()
        val transaction = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                val result = uow.execute(scope, work)
                if (successfulWrite.get() == true) {
                    successfulWrite.remove()
                    afterCommit.countDown()
                    check(publishCommit.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                }
                return result
            }
        }
        val port = adoption(transaction, auditWriter { tx, scope, drafts ->
            if (drafts.single().tenantId == A) {
                if (writes.incrementAndGet() != 1) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                successfulWrite.set(true)
            }
            writer.append(tx, scope, drafts)
        })
        val binding = target(A)
        Executors.newFixedThreadPool(2).use { pool ->
            val first = pool.submit<ErrorCode?> { outcome { port.apply(A, listOf(binding), emptyList()) } }
            try {
                assertTrue(afterCommit.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                val second = pool.submit<ErrorCode?> {
                    secondStarts.countDown()
                    outcome { port.apply(A, listOf(binding.copy(technicalAccounts = listOf("account"))), emptyList()) }
                }
                assertTrue(secondStarts.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertThrows<TimeoutException> { second.get(500, TimeUnit.MILLISECONDS) }
                publishCommit.countDown()
                assertNull(first.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, second.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertNull(port.activeTarget(A, "target", "binding", "keycloak"))
                assertEquals(listOf(binding), port.adopted(A))
            } finally {
                publishCommit.countDown()
            }
        }
    }

    private inner class Fixture : OperatorBindingSourceFixture, TargetRemovalParticipant {
        private val named = HashMap<Pair<TenantId, String>, MutableList<String>>()
        private val fail = AtomicBoolean()
        private val audit = auditWriter { tx, scope, events ->
            if (fail.compareAndSet(true, false)) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            writer.append(tx, scope, events)
        }
        val port = adoption(audit = audit, removal = this)

        override fun adopted(tenantId: TenantId) = port.adopted(tenantId)

        override fun changes(tenantId: TenantId): List<BindingChange> = events(tenantId).map { event ->
            val draft = event.draft
            val diff = draft.bindingChange
            BindingChange(draft.outcome, draft.actor, diff?.added.orEmpty().toSet(), diff?.removed.orEmpty().toSet(),
                diff?.changed.orEmpty().toSet(), CanonicalJson.write(AuditJson.eventContent(draft, event.previousHash)))
        }

        override fun nameTarget(tenantId: TenantId, targetId: String, bindingId: String) {
            named.getOrPut(tenantId to bindingId) { ArrayList() }.add(targetId)
        }

        override fun removedTargets(tenantId: TenantId): List<String> = uow.execute(TransactionScope.Installation) { tx ->
            records.find(tx, null, TEST_TABLE, RecordQuery(limit = 100)).records.mapNotNull {
                val note = (it.fields["note"] as TypedValue.Text).value
                if (note.startsWith("${tenantId.value}:")) note.substringAfter(':') else null
            }.sorted()
        }

        override fun failNextAdoption() { fail.set(true) }

        override fun registerSourceType(adapterType: String, usesNetwork: Boolean) {
            check(PROFILES.getValue(adapterType).usesNetwork == usesNetwork)
        }

        override fun targetsNaming(tx: Transaction, tenantId: TenantId, bindingId: String): List<String> =
            named[tenantId to bindingId].orEmpty()

        override fun removed(tx: Transaction, tenantId: TenantId, targetId: String, causes: CauseSet) {
            records.insert(tx, null, TEST_TABLE, Record(mapOf(
                "id" to TypedValue.Text(UUID.randomUUID().toString()),
                "note" to TypedValue.Text("${tenantId.value}:$targetId"),
            )))
        }
    }

    private fun auditWriter(action: (Transaction, TransactionScope, List<AuditEventDraft>) -> Unit): AuditWriter =
        object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
                action(tx, scope, events)
        }

    private fun connect() = DriverManager.getConnection(url)

    private fun adoption(
        transaction: UnitOfWork = uow,
        audit: AuditWriter = writer,
        removal: TargetRemovalParticipant? = null,
    ) = AdoptOperatorBindings(transaction, records, tenants, counters, audit, clock, PROFILES, removal)

    private fun target(tenantId: TenantId) = OperatorBinding(tenantId, "binding", BindingKind.TARGET, "keycloak",
        targetId = "target", endpoints = listOf(Endpoint("https", "example.test", 443)),
        secretRefs = listOf(SecretRef("scope", "credential")))

    private fun events(tenantId: TenantId) = uow.execute(TransactionScope.Tenant(tenantId)) { tx ->
        chain.records(tx, tx.scope, null, 100).map { it.event }
    }

    private fun revision(tenantId: TenantId) = uow.execute(TransactionScope.Tenant(tenantId)) { tx ->
        counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.READ)
    }

    private fun claims(): Map<String, String> = connect().use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT claim_key, holder FROM blf_installation_binding_claim").use { rows ->
                buildMap { while (rows.next()) put(rows.getString(1), rows.getString(2)) }
            }
        }
    }

    private fun version(tenantId: TenantId): Long? = connect().use { connection ->
        connection.prepareStatement("SELECT version FROM blf_operator_binding_state WHERE tenant_id = ?").use { statement ->
            statement.setString(1, tenantId.value)
            statement.executeQuery().use { if (it.next()) it.getLong(1) else null }
        }
    }

    private fun awaitWait(waitingPid: CompletableFuture<Int>) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
        waitingPid.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        connect().use { connection ->
            connection.prepareStatement("SELECT EXISTS (SELECT 1 FROM pg_locks WHERE pid = ? AND NOT granted)")
                .use { statement ->
                    while (System.nanoTime() < deadline) {
                        statement.setInt(1, waitingPid.getNow(0))
                        if (statement.executeQuery().use { it.next(); it.getBoolean(1) }) return
                        Thread.sleep(10)
                    }
                }
        }
        error("Die konkurrierende Übernahme wartet nicht auf PostgreSQL")
    }

    private fun outcome(action: () -> Unit): ErrorCode? = try {
        action()
        null
    } catch (error: BlfException) {
        error.code
    }

    private companion object {
        const val INSTALLATION = "operator-binding-probe"
        const val TEST_TABLE = "blf_installation_durchstich_record"
        const val TIMEOUT_SECONDS = 8L
        val PROFILES = mapOf(
            "contract-local" to OperatorSourceProfile(false) { it == "contract-feed:/data" },
            "contract-network" to OperatorSourceProfile(true) { it == "https://feed.example/data" },
        )
    }
}
