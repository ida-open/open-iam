package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ArchivePolicy
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Die Datenhaltung ist eine eigene Datenbank je Fall. Die Ablage bleibt über die Kopien der Datenhaltung hinweg stehen. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ArchivabschaltungPostgresTest {
    private val now = Instant.parse("2099-12-11T00:00:00Z")
    private val registry = Basiskomposition.registry(listOf(PrincipalReadTestTypes), "referenzanwendung")
    private val grants = Basiskomposition.GRANTS + listOf("object.create", "object.delete", "object.read")
        .map { Grant("iam-admin", it, TYPE) }
    private val keys = PgLookupKeys()
    private val installation = TransactionScope.Installation
    private val policy = ArchivePolicy(true, "CHG:316")
    private lateinit var fixture: ArchivePostgresFixture
    private lateinit var bound: PostgresArchive

    @BeforeAll
    fun schema(@TempDir work: Path) {
        installDerivedSchema(SCHEMA, Referenzschema.registry(registry), work)
        fixture = ArchivePostgresFixture(work.resolve("ablage"))
        bound = fixture.archive()
    }

    @AfterAll
    fun close() {
        if (::fixture.isInitialized) fixture.close()
    }

    /**
     * @spec E2E-029 · bis auf das Löschen des Mandanten (slice-458)
     * @spec SEC-70 · keine stille oder unbegründete Abschaltung, Meldungen und Audit
     * @spec LH-FA-02 Boundary (Ablage abgeschaltet)
     * @spec SPEC-411 Nr. 10 a) bis f) · Löschung und Sperrvermerk
     * @spec SPEC-354 · fehlende Kennung
     * @spec SPEC-362 Nr. 5 · SET, CLEAR und ClosedMark
     */
    @Test
    fun `ausstehende Einträge überdauern den Wiederanschluss aber nicht das Zurücksetzen ohne Ablage`() {
        val live = fresh("abschaltung_live")
        live.reject(ErrorCode.PORT_NOT_CONFIGURED, "DeletionLogArchive", null)
        live.reject(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, JUSTIFICATION, ArchivePolicy(true))
        live.reject(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, JUSTIFICATION, ArchivePolicy(true, "kein Verweis"))
        live.reject(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, "archive.disabled", policy, deletions = bound)
        live.reject(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, "INSTALLATION_ID", policy, id = null)
        assertEquals(0, live.number("blf_installation_module"))
        assertEquals(0, live.number(STATE))
        assertTrue(live.events().isEmpty())

        val other = live.addTenant()
        val target = live.disabled(0) { app -> live.create(app) }
        live.disabled(0) {}
        assertEquals(1, live.number(STATE))
        assertEquals(List(2) { policy.justification }, live.events().map { it.archiveChange?.justification })
        createProbeDatabase("abschaltung_sicherung", live.database)
        val first = UUID.randomUUID()
        live.disabled(0) { app ->
            live.delete(app, target)
            live.set(app, first)
            assertTrue(live.block(first))
            live.clear(app, first)
            assertFalse(live.block(first))
            assertTrue(live.closed(app, first))
            live.set(app, UUID.randomUUID(), other)
        }
        live.disabled(4) { app ->
            assertFalse(live.exists(target))
            assertTrue(live.closed(app, first))
            assertEquals(3, live.number("iam_mark_pending"))
            assertEquals(1, live.number("blf_deletion_log WHERE NOT archived"))
        }
        assertTrue(live.deletions().isEmpty())
        assertTrue(live.marks().isEmpty())

        val restored = live.restore("abschaltung_zurueck", "abschaltung_sicherung")
        val kept = UUID.randomUUID()
        restored.disabled(0) { app ->
            assertTrue(restored.exists(target))
            assertFalse(restored.closed(app, first))
            restored.delete(app, target)
            restored.set(app, kept)
        }
        repeat(2) { round ->
            restored.enabled(round == 0, if (round == 0) 2L else 0L) {
                restored.awaitTransport()
                assertEquals(listOf(target), restored.deletions().map { it.objectId })
                assertEquals(listOf(kept.toString() to MarkOp.SET), restored.marks().map { it.markId to it.op })
            }
        }
        val again = live.restore("abschaltung_zweiter_restore", "abschaltung_sicherung")
        assertTrue(again.exists(target))
        assertFalse(again.block(kept))
        again.enabled(true, 1) {
            assertFalse(again.exists(target))
            assertTrue(again.block(kept))
        }
    }

    /**
     * @spec LH-FA-02 · Löschung und Vermerk nach Restore mit Ablage
     * @spec SEC-70 · Restore ohne Angabe lässt Gelöschtes und Beendetes nicht wieder aufleben
     * @spec SPEC-362 Nr. 5 · ClosedMark vor späterer Übertragung des CLEAR
     * @spec SPEC-428 Nr. 3 f) · Anwendung vor Freigabe
     * @spec SPEC-411 Nr. 10 d) und e) · Beendigung bei abgeschalteter Ablage
     */
    @Test
    fun `eine vor der Abschaltung übertragene Sperre bleibt nach ihrem Ende und nach Restore beendet`() {
        val live = fresh("abschaltung_ende")
        val mark = UUID.randomUUID()
        val target = live.enabled(false, 0) { app ->
            val id = live.create(app)
            live.set(app, mark)
            live.awaitTransport()
            assertEquals(listOf(MarkOp.SET), live.marks().map { it.op })
            id
        }
        createProbeDatabase("abschaltung_ende_sicherung", live.database)
        live.disabled(0) { app ->
            live.clear(app, mark)
            live.delete(app, target)
        }
        repeat(2) { round ->
            live.enabled(round == 0, if (round == 0) 2L else 0L) { app ->
                assertFalse(live.block(mark))
                assertTrue(live.closed(app, mark))
                live.awaitTransport()
                assertEquals(listOf(MarkOp.CLEAR, MarkOp.SET), live.marks().map { it.op })
            }
        }
        val restored = live.restore("abschaltung_ende_zurueck", "abschaltung_ende_sicherung")
        assertTrue(restored.exists(target))
        assertTrue(restored.block(mark))
        restored.enabled(false, 1) { app ->
            assertNull(app.auditVerification)
            assertFalse(restored.exists(target))
            assertFalse(restored.block(mark))
            assertTrue(restored.closed(app, mark))
            assertEquals(ErrorCode.OBJECT_NOT_FOUND, assertThrows<BlfException> {
                app.queries.get(restored.caller(), TYPE, target)
            }.code)
        }
    }

    /**
     * @spec LH-QA-08 a) · Restore-Ereignis der Installation und Prüfung beider Ketten
     * @spec SPEC-222 Nr. 5 · Restore der Installation mit Prüfpunkt
     * @spec SPEC-428 Nr. 3 d), e) und g) · Abschaltung nach dem Prüfpunkt und vor der Prüfung
     */
    @Test
    fun `auch ohne Ablage erfasst der Start den Restore vor der Abschaltung und prüft beide Ketten`() {
        val live = fresh("abschaltung_restore")
        live.disabled(0) { app -> live.create(app) }
        val restore = RestoreNotice("restore-1", now, emptyMap())
        live.start(restore = restore).use { app ->
            assertEquals(listOf("ARCHIVE_DISABLED", "AUDIT_RESTORE", "AUDIT_CHECKPOINT", "ARCHIVE_DISABLED"),
                live.events().map { it.action })
            val reports = checkNotNull(app.auditVerification)
            assertEquals(listOf(live.tenant, null), reports.map { it.tenantId })
            assertEquals(live.events().last().auditId, reports.last().checkedToAuditId)
            assertTrue(reports.all { it.findings.none { finding -> finding.severity == FindingSeverity.MANIPULATION } })
        }
    }

    /**
     * @spec LH-FA-02 · Meldung und Audit bei jeder Abschaltung
     * @spec SPEC-428 Nr. 5 · gleichzeitiges Initialisieren
     * @spec SPEC-411 Nr. 10 b) und e) · zwei Ereignisse und genau ein Wiederanschluss
     */
    @Test
    fun `gleichzeitige Instanzen schreiben eine Zeile und melden den Wiederanschluss genau einmal`() {
        val live = fresh("abschaltung_parallel")
        live.together { live.disabled(0) {} }
        assertEquals(1, live.number(STATE))
        assertEquals(List(2) { "ARCHIVE_DISABLED" }, live.events().map { it.action })
        val results = live.together {
            Signals().use { signals ->
                live.start(null, bound, bound, signals = signals).use { app ->
                    app.archive to signals.warnings()
                }
            }
        }
        assertEquals(setOf(ArchiveReport.Enabled(true) to 1, ArchiveReport.Enabled(false) to 0), results.toSet())
        assertEquals(0, live.number(STATE))
        assertEquals(2, live.events().size)
    }

    /**
     * @spec LH-FA-02 · Löschung und Rückstand bei Ausfall der Ablage
     * @spec SEC-70 · Ausfall im Betrieb schaltet die Ablage nicht ab
     * @spec SPEC-411 Nr. 2 · Löschung bei Ausfall und ausstehender Eintrag
     * @spec SPEC-422 · Altersmetrik der Löschungen
     */
    @Test
    fun `Ausfall während des Betriebs lässt das Archiv aktiv und meldet das Alter der Löschung`(@TempDir work: Path) {
        val live = fresh("abschaltung_ausfall")
        ArchivePostgresFixture(work.resolve("ausfall")).use { failed ->
            val archive = failed.archive()
            Signals().use { signals ->
                live.start(null, archive, archive, signals = signals).use { app ->
                    val id = live.create(app)
                    failed.stop()
                    live.delete(app, id)
                    signals.now = now.plusSeconds(301)
                    live.await { signals.pendingWarning() }
                    assertFalse(live.exists(id))
                    assertEquals(1, live.number("blf_deletion_log WHERE NOT archived"))
                    val samples = checkNotNull(signals.age) { "Altersmetrik nach Ausfall abgemeldet" }.invoke()
                    assertEquals(301.0, samples.single { it.attributes["kind"] == "deletion" }.value)
                    assertEquals(ArchiveReport.Enabled(false), app.archive)
                    assertTrue(live.events().isEmpty())
                    assertEquals(0, live.number(STATE))
                }
            }
        }
    }

    /**
     * @spec LH-FA-02 · getrennte Datenbank für die Ablage
     * @spec SEC-70 · Datenbank der Datenhaltung als Ablage
     * @spec SPEC-411 Nr. 3 · Mandantentabelle im Systemkatalog
     */
    @Test
    fun `die Datenhaltung als Archiv endet vor dem Eintragen von Modulen`(@TempDir work: Path) {
        ArchivePostgresFixture(work.resolve("geteilte-datenbank")).use { shared ->
            val archive = shared.archive()
            shared.sql(generatePostgresDdl(work, Referenzschema.registry(registry).toByteArray()))
            assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, assertThrows<BlfException> { shared.archive() }.code)
            val connection = shared.dataConnection()
            val failure = assertThrows<InitializationFailed> {
                Basiskomposition(connection, registry = registry, identityLookupKeys = keys,
                    identityDeletionArchive = archive, identityMarkArchive = archive).close()
            }
            assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
            for (table in listOf("blf_installation_module", STATE, "blf_installation_audit_event", "abl.blf_archive_deletion",
                "abl.blf_archive_mark")) {
                assertEquals("0", shared.sql("SELECT count(*) FROM $table;").trim())
            }
        }
    }

    private fun fresh(name: String): World {
        val world = World(name, createProbeDatabase(name, SCHEMA), newTenant())
        world.addTenant(world.tenant)
        return world
    }

    private fun newTenant() = TenantId("t-" + UUID.randomUUID().toString().take(12))

    private inner class World(val database: String, private val url: String, val tenant: TenantId) {
        private val scope = TransactionScope.Tenant(tenant)
        private val work = PostgresUnitOfWork { DriverManager.getConnection(url) }
        private val records = PostgresRecordStore()
        private val audit = PostgresAuditChainStore(INSTALLATION)
        private val signer = MemoryAuditKeys(null).apply {
            for (chain in listOf(scope, installation)) {
                introduce(chain, "key", AuditKeyAlgorithm.ED25519, Instant.EPOCH, null)
            }
        }

        fun addTenant(id: TenantId = newTenant()): TenantId {
            work.execute(installation) {
                PostgresTenantRegistry().insert(it, Tenant(id, TenantState.ACTIVE, 1, now.minusSeconds(1_000)))
            }
            keys.register(id)
            return id
        }

        fun restore(name: String, backup: String) = World(name, createProbeDatabase(name, backup), tenant)

        fun start(
            decision: ArchivePolicy? = policy,
            deletions: PostgresArchive? = null,
            marks: PostgresArchive? = null,
            id: String? = INSTALLATION,
            signals: Signals? = null,
            restore: RestoreNotice? = null,
        ) = Basiskomposition(
            { DriverManager.getConnection(url) }, grants, clock = { signals?.now ?: now }, registry = registry,
            installationId = id, archivePolicy = decision, identityDeletionArchive = deletions, identityMarkArchive = marks,
            identityLookupKeys = keys, archiveObservability = signals, restore = restore, auditKeys = signer,
        )

        fun reject(code: ErrorCode, subject: String, decision: ArchivePolicy?, deletions: PostgresArchive? = null,
            id: String? = INSTALLATION) {
            val failure = assertThrows<InitializationFailed> { start(decision, deletions, id = id).close() }
            assertEquals(code, failure.code)
            assertEquals(subject, failure.port ?: failure.parameter)
        }

        fun <T> disabled(pending: Long, use: (Basiskomposition) -> T): T = Signals().use { signals ->
            start(signals = signals).use { app ->
                assertEquals(ArchiveReport.Disabled(checkNotNull(policy.justification)), app.archive)
                assertEquals(pending, app.pendingArchiveEntries)
                assertEquals(1, signals.warnings())
                assertNull(signals.age)
                assertEquals("ARCHIVE_DISABLED", events().last().action)
                use(app)
            }
        }

        fun <T> enabled(reenabled: Boolean, pending: Long, use: (Basiskomposition) -> T): T = Signals().use { signals ->
            val before = events().map { it.auditId }
            start(null, bound, bound, signals = signals).use { app ->
                assertEquals(ArchiveReport.Enabled(reenabled), app.archive)
                assertEquals(if (reenabled) 1 else 0, signals.warnings())
                assertEquals(before, events().map { it.auditId })
                assertEquals(0, number(STATE))
                val result = use(app)
                assertEquals(pending, app.pendingArchiveEntries)
                result
            }
        }

        fun events() = work.execute(installation) { tx ->
            audit.records(tx, installation, null, 100).map { it.event.draft }
        }

        fun caller() = SecurityContext("admin", "USER", "https://idp.example", tenant.value, null,
            setOf("iam-admin"), now, UUID.randomUUID().toString())

        fun create(app: Basiskomposition): UUID =
            app.commands.create(caller(), ObjectCreation(UUID.randomUUID().toString(), TYPE, emptyMap())).objectId

        fun delete(app: Basiskomposition, target: UUID) {
            app.commands.delete(caller(), ObjectDeletion(UUID.randomUUID().toString(), TYPE, target, 1))
        }

        fun exists(id: UUID): Boolean = work.execute(scope) {
            PostgresRegisteredObjectStore(registry.snapshots).find(it, tenant, TYPE, id, false) != null
        }

        fun set(app: Basiskomposition, mark: UUID, owner: TenantId = tenant) {
            val source = UUID.randomUUID()
            val identity = UUID.randomUUID()
            val mac = "0".repeat(43)
            val payload = CanonicalJson.write(mapOf("kind" to "UNLINKED", "sourceId" to source.toString(),
                "identityId" to identity.toString(), "keyId" to "active", "mac" to mac))
            work.execute(TransactionScope.Tenant(owner)) { tx ->
                records.insert(tx, owner, BLOCKS, Record(mapOf(
                    "block_id" to RecordValue.Uuid(mark), "kind" to TypedValue.Text("UNLINKED"),
                    "source_id" to RecordValue.Uuid(source), "identity_id" to RecordValue.Uuid(identity),
                    "key_id" to TypedValue.Text("active"), "mac" to TypedValue.Text(mac),
                    "created_at" to RecordValue.DateTime(now),
                )))
                app.durableMarkLedger.record(tx, owner, MarkEntry(owner, CATEGORY, mark.toString(), MarkOp.SET, payload, now))
            }
        }

        fun block(mark: UUID): Boolean = work.execute(scope) {
            records.get(it, tenant, BLOCKS, listOf(RecordValue.Uuid(mark)), LockMode.NONE) != null
        }

        fun clear(app: Basiskomposition, mark: UUID) {
            work.execute(scope) { tx ->
                assertTrue(records.delete(tx, tenant, BLOCKS, listOf(RecordValue.Uuid(mark)), Record(emptyMap())))
                app.durableMarkLedger.record(tx, tenant, MarkEntry(tenant, CATEGORY, mark.toString(), MarkOp.CLEAR, null, now))
            }
        }

        fun closed(app: Basiskomposition, mark: UUID) = work.execute(scope) {
            app.durableMarkLedger.closed(it, tenant, CATEGORY, mark.toString())
        }

        fun marks() = bound.list(tenant, CATEGORY, null, 100).entries
        fun deletions() = bound.list(tenant, Instant.MIN, null, 100).entries

        fun number(from: String): Int = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT count(*) FROM $from").use { rows -> check(rows.next()); rows.getInt(1) }
            }
        }

        fun awaitTransport() = await {
            number("blf_deletion_log WHERE NOT archived") == 0 && number("iam_mark_pending") == 0
        }

        /** Die vorgeschaltete Schlüsselsperre hält beide Instanzen bis zu ihrem Zugriff auf denselben Zustand. */
        fun <T> together(start: () -> T): List<T> = Executors.newFixedThreadPool(2).use { threads ->
            val store = PostgresRecordStore(javaClass.classLoader, listOf("blf-engine"))
            val tasks = work.execute(installation) { tx ->
                store.get(tx, null, STATE, listOf(TypedValue.Text("archive")), LockMode.EXCLUSIVE)
                val tasks = List(2) { threads.submit(Callable { start() }) }
                await {
                    tasks.filter { it.isDone }.forEach { it.get(); error("Start ohne Sperre in $database") }
                    number("(SELECT 1 FROM pg_locks l JOIN pg_database d ON d.oid = l.database " +
                        "WHERE d.datname = current_database() AND l.locktype = 'advisory' AND NOT l.granted " +
                        "AND l.mode = 'ExclusiveLock' GROUP BY l.classid, l.objid, l.objsubid HAVING count(*) = 2) waits") == 1
                }
                tasks
            }
            tasks.map { it.get(60, TimeUnit.SECONDS) }
        }

        fun await(ready: () -> Boolean) {
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(60)
            while (!ready()) {
                check(System.nanoTime() < deadline) { "Frist für $database abgelaufen" }
                Thread.sleep(25)
            }
        }
    }

    private inner class Signals(private val receiver: MemoryObservability = MemoryObservability(null)) :
        ObservabilityPort by receiver, AutoCloseable by receiver {
        private val logs = ConcurrentLinkedQueue<LogEntry>()
        @Volatile var now = this@ArchivabschaltungPostgresTest.now
        @Volatile var age: (() -> List<Sample>)? = null

        override fun log(entry: LogEntry) {
            logs += entry
            receiver.log(entry)
        }

        override fun gauge(name: String, read: () -> List<Sample>): Registration {
            if (name != "blf.archive.pending.age") return receiver.gauge(name, read)
            age = read
            return Registration { age = null }
        }

        fun warnings() = logs.count { it.level == LogLevel.WARN }
        fun pendingWarning() = logs.any { it.level == LogLevel.WARN && it.message == "Archive delivery pending" }
    }

    private companion object {
        const val SCHEMA = "abschaltung_schema"
        const val INSTALLATION = "Werk"
        const val TYPE = "principal_probe"
        const val STATE = "blf_installation_archive_state"
        const val BLOCKS = "iam_source_block"
        const val JUSTIFICATION = "archive.disabledJustification"
        val CATEGORY = MarkCategory.SOURCE_BLOCK
    }
}
