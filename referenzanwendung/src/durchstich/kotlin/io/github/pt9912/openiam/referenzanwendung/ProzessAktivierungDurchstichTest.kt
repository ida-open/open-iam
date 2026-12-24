package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import java.time.temporal.ChronoUnit
import io.github.pt9912.openiam.blf.api.BackgroundWork

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.process.StepOutcome
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Reguläre Paketaktivierung, Objektereignisse und Prozessarbeit der Referenzkomposition gegen PostgreSQL. */
@ExtendWith(ReferenzStartarchiv::class)
class ProzessAktivierungDurchstichTest {
    private val registry = TypeRegistry.register("referenzanwendung", listOf(RuleActivationPostgresTest.Types()))
    private val tenant = TenantId("prozess-aktivierung")
    private val scope = WorkScope.Tenant(tenant)

    /**
     * @spec SPEC-005 Nr. 4 b) Schrittcommit vor Aktivierungscommit bleibt; danach greift Abbruch
     * @spec SPEC-441 Nr. 3 a) und b) Gemeinsame Sperren bis Transaktionsende
     */
    @Test
    fun `regulaere Schrittausfuehrung und Paketaktivierung halten Commit-Reihenfolge`(@TempDir work: Path) {
        val url = database("prozess_aktivierung_reihenfolge", work)
        val gate = CommitGate()
        Scene(url, connection = { gate.wrap(DriverManager.getConnection(url)) }).use { scene ->
            scene.activate("1", listOf("a"), evaluate = true)
            scene.start()
            scene.start()
            val claimed = scene.app.processes.claim(tenant).sortedBy { it.instanceId.toString() }
            assertEquals(2, claimed.size)
            val submitted = scene.submit("2", listOf("a"), listOf("a"), evaluate = true)
            Executors.newSingleThreadExecutor { Thread(it, "prozess-289-schritt") }.use { stepThread ->
                Executors.newSingleThreadExecutor { Thread(it, "prozess-289-aktivierung") }.use { activator ->
                    val step = stepThread.submit<StepOutcome> { scene.app.processes.step(claimed.first()) }
                    try {
                        assertTrue(gate.entered.await(10, TimeUnit.SECONDS))
                        assertEquals("RUNNING", scene.rows().single { it.id == claimed.first().instanceId }.status)
                        assertTrue(gate.stepPackage.await(5, TimeUnit.SECONDS))
                        val activation = activator.submit<RuleStand> { scene.activate(submitted, "admin-neu") }
                        assertTrue(gate.activationRights.await(5, TimeUnit.SECONDS))

                        assertThrows(TimeoutException::class.java) { activation.get(250, TimeUnit.MILLISECONDS) }
                        assertEquals("1", scene.activeVersion())
                        gate.release.countDown()
                        assertEquals(StepOutcome.STEPPED, step.get(10, TimeUnit.SECONDS))
                        assertEquals(submitted, activation.get(10, TimeUnit.SECONDS))
                        assertTrue(gate.activationPackage.await(5, TimeUnit.SECONDS))
                    } finally {
                        gate.release.countDown()
                    }
                }
            }
            assertEquals(StepOutcome.ABORTED, scene.app.processes.step(claimed.last()))
            val first = scene.rows().single { it.id == claimed.first().instanceId }
            val second = scene.rows().single { it.id == claimed.last().instanceId }
            assertEquals("COMPLETED", first.status)
            assertEquals("ABORTED", second.status)
            assertEquals(1, first.results)
            assertEquals(0, second.results)
            assertEquals(listOf(second.id to actor("admin-neu")), scene.abortAudits())
        }
    }

    /** @spec SPEC-005 Nr. 4 a) und c), Nr. 6 Atomare Aktivierung, erste erfassende Festlegung und Worker */
    @Test
    fun `Auditabweisung rollt Wirkbeginne und Abbruch zurueck und Folgefestlegungen behalten ihre Actoren`(@TempDir work: Path) {
        val url = database("prozess_aktivierung_audit", work)
        Scene(url).use { scene ->
            val beginning = scene.now
            scene.activate("1", listOf("a", "b"))
            scene.start()
            val submitted = scene.submit("2", listOf("a", "b", "c"), listOf("a"))
            assertEquals(mapOf("a" to beginning, "b" to beginning), scene.effectiveBeginnings())

            val previous = scene.snapshot()
            scene.sql("""
                CREATE FUNCTION reject_activation_audit() RETURNS trigger LANGUAGE plpgsql AS ${'$'}${'$'}
                BEGIN RAISE EXCEPTION 'Test: Audit nicht speicherbar'; END; ${'$'}${'$'};
                CREATE TRIGGER reject_activation_audit BEFORE INSERT ON blf_audit
                    FOR EACH ROW EXECUTE FUNCTION reject_activation_audit();
            """.trimIndent())
            try {
                assertThrows(RuntimeException::class.java) { scene.activate(submitted, "admin-erste") }
                assertEquals(previous, scene.snapshot())
            } finally {
                scene.sql("DROP TRIGGER reject_activation_audit ON blf_audit; DROP FUNCTION reject_activation_audit();")
            }
            scene.now = scene.now.plusSeconds(1)
            scene.activate(submitted, "admin-erste")
            val firstAbort = scene.now
            assertEquals(mapOf("a" to beginning, "b" to beginning, "c" to firstAbort), scene.effectiveBeginnings())
            scene.start()
            scene.now = scene.now.plusSeconds(1)
            val third = scene.activate("3", listOf("b"), listOf("a"), actor = "admin-zweite")
            assertEquals(mapOf("b" to beginning), scene.effectiveBeginnings())
            assertEquals(listOf(
                abortMark(submitted.sequence, firstAbort, "admin-erste"),
                abortMark(third.sequence, scene.now, "admin-zweite"),
            ), scene.abortMarks())

            scene.now = Instant.ofEpochSecond(scene.now.epochSecond + 5, 123_456_789L)
            val executedAt = scene.now
            scene.drain(BackgroundWork.PROCESS_ABORT)
            val aborted = scene.rows().filter { it.definition == "a" }.associateBy { it.version }
            assertEquals(setOf("1", "2"), aborted.keys)
            assertTrue(aborted.values.all { it.status == "ABORTED" })
            assertEquals(setOf(aborted.getValue("1").id to actor("admin-erste"), aborted.getValue("2").id to actor("admin-zweite")),
                scene.abortAudits().toSet())
            assertEquals(aborted.values.associate { it.id to executedAt }, scene.abortAuditTimes().toMap())
            assertEquals(2, scene.abortAudits().size)
            assertEquals(0, scene.app.processes.runDue(BackgroundWork.PROCESS_ABORT, scope).processed)
            scene.now = scene.now.plusSeconds(31)
            scene.drain(BackgroundWork.PROCESS_STEP)
            val continuing = scene.rows().filter { it.definition == "b" }
            assertEquals(2, continuing.size)
            assertTrue(continuing.all { it.status == "RUNNING" && it.step == "again" })
            scene.now = scene.now.plusSeconds(61)
            scene.drain(BackgroundWork.PROCESS_STEP)
            assertTrue(scene.rows().filter { it.definition == "b" }.all { it.status == "COMPLETED" })
        }
    }

    /** @spec SPEC-005 Nr. 4 a) und c) Fälliger Timer vollzieht auch nach späterer Aktivierung den früheren Abbruch. */
    @Test
    fun `faelliger Timer beendet alte Festlegung nach einem Folgestand ohne Abbruchangabe`(@TempDir work: Path) {
        val url = database("prozess_aktivierung_timer", work)
        Scene(url).use { scene ->
            val start = scene.now
            scene.activate("1", listOf("a"))
            scene.start()
            val original = scene.rows().single()
            scene.now = start.plusSeconds(1)
            scene.activate("2", emptyList(), listOf("a"), actor = "admin-erste")
            scene.now = start.plusSeconds(2)
            scene.activate("3", emptyList())
            assertEquals("RUNNING", scene.rows().single().status)
            scene.now = start.plusSeconds(31)
            assertEquals(1, scene.app.processes.runDue(BackgroundWork.PROCESS_STEP, scope).processed)
            val row = scene.rows().single()
            assertEquals(original.id, row.id)
            assertEquals("ABORTED", row.status)
            assertEquals("wait", row.step)
            assertEquals(0, row.results)
            assertEquals(listOf(original.id to actor("admin-erste")), scene.abortAudits())
            assertEquals(0, scene.app.processes.runDue(BackgroundWork.PROCESS_ABORT, scope).processed)
        }
    }

    /** @spec SPEC-005 Nr. 6 Regulär geschriebenes Ereignis vor und am Wirkbeginn, ohne Messaging. */
    @Test
    fun `direkte Ereignisse beachten Wirkbeginn mit und ohne Prozessadapter`(@TempDir work: Path) {
        for (bound in listOf(false, true)) {
            val adapter = object : ProcessExecution {
                override fun wake(execution: ProcessExecutionRef) = Unit
                override fun cancel(execution: ProcessExecutionRef) = Unit
            }
            val url = database("prozess_aktivierung_wirkbeginn_$bound", Files.createDirectory(work.resolve("$bound")))
            val beginning = Instant.now().plusSeconds(5).truncatedTo(ChronoUnit.MICROS)
            Scene(url, initial = beginning, execution = adapter.takeIf { bound }).use { scene ->
                scene.activate("1", listOf("a"))
                // Der Ereignisschreiber eines Replikats kann eine frühere Uhrzeit tragen.
                scene.now = beginning.minus(1, ChronoUnit.MICROS)
                scene.start()
                assertTrue(scene.rows().isEmpty())
                scene.now = beginning
                scene.start()
                assertEquals(1, scene.rows().size)
                assertEquals(listOf(beginning), scene.triggerTimes())
                assertEquals(listOf(beginning.minus(1, ChronoUnit.MICROS), beginning), scene.createdEventTimes())
            }
        }
    }

    /** @spec SPEC-005 Nr. 4 d) Wiederherstellung vor Abbruchaktivierung und erneute Freigabe */
    @Test
    fun `Restore vor der Aktivierung setzt die gebundene Instanz bis zur erneuten Aktivierung fort`(@TempDir work: Path) {
        val source = "prozess_aktivierung_restore"
        val url = database(source, work)
        val permission = Freigabe()
        val before: Instant
        val id: UUID
        val projection: Map<String, List<String>>
        Scene(url, permission).use { scene ->
            scene.activate("1", listOf("a"))
            scene.start()
            id = scene.rows().single().id
            before = scene.now
            projection = scene.snapshot()
        }
        val restored = createProbeDatabase("prozess_aktivierung_restored", template = source)
        Scene(url, permission, createTenant = false, initial = before.plusSeconds(1)).use { scene ->
            scene.activate("2", emptyList(), listOf("a"))
            scene.drain(BackgroundWork.PROCESS_ABORT)
            assertEquals("ABORTED", scene.rows().single().status)
        }
        Scene(restored, permission, createTenant = false, initial = before.plusSeconds(31)).use { scene ->
            assertEquals(projection, scene.snapshot())
            assertEquals(id, scene.rows().single().id)
            scene.drain(BackgroundWork.PROCESS_STEP)
            assertEquals("RUNNING", scene.rows().single().status)
            assertEquals("again", scene.rows().single().step)
            assertTrue(scene.abortAudits().isEmpty())
            scene.activate("2", emptyList(), listOf("a"))
            scene.drain(BackgroundWork.PROCESS_ABORT)
            assertEquals("ABORTED", scene.rows().single().status)
            assertEquals(listOf(id to actor("admin")), scene.abortAudits())
        }
    }

    /** @spec SPEC-005 Nr. 4 Abbruch einer früheren Definition und Nr. 6 neuer Wirkbeginn nach Wiedereinführung */
    @Test
    fun `nach Altbestandseinrichtung wirkt reguläre Neuaktivierung mit früherer Abbruch-ID`(@TempDir work: Path) {
        val url = database("prozess_aktivierung_upgrade", Files.createDirectory(work.resolve("full")))
        val permission = Freigabe()
        val waiting: UUID
        val previous: Instant
        Scene(url, permission).use { scene ->
            scene.activate("1", listOf("a"))
            scene.start()
            waiting = scene.rows().single().id
            scene.activate("2", emptyList())
            previous = scene.now
            // Die beiden leeren Tabellen werden aus der eigens erzeugten historischen Testdatenbank entfernt.
            assertTrue(scene.values("SELECT count(*)::text FROM blf_process_abort").single() == "0")
            assertTrue(scene.values("SELECT count(*)::text FROM blf_process_effective").single() == "0")
        }
        DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { it.execute("DROP TABLE blf_process_abort, blf_process_effective") }
        }
        val migration = Files.createDirectory(work.resolve("upgrade"))
        generatePostgresDdl(migration, Referenzschema.processActivation().toByteArray())
        Referenzschema.installProcessActivation(migration.resolve("schema.sql")) { DriverManager.getConnection(url) }
        Scene(url, permission, createTenant = false, initial = previous.plusSeconds(1)).use { scene ->
            assertEquals(waiting, scene.rows().single().id)
            scene.activate("3", listOf("a"), listOf("a"))
            assertEquals(listOf(scene.now.toString()), scene.values("SELECT effective_from FROM blf_process_effective"))
            scene.start()
            scene.drain(BackgroundWork.PROCESS_ABORT)
            assertEquals("ABORTED", scene.rows().single { it.id == waiting }.status)
            assertEquals("RUNNING", scene.rows().single { it.id != waiting }.status)
            assertEquals(listOf(waiting to actor("admin")), scene.abortAudits())
        }
    }

    /** @spec SPEC-005 Nr. 4 c) Ruhezustand, nächster Adapteraufruf und dauerhafte CANCEL-Vormerkung */
    @Test
    fun `gesperrter Mandant ruht und Adapter beendet die beiden Instanzen nach Wiederaufnahme`(@TempDir work: Path) {
        val url = database("prozess_aktivierung_cancel", work)
        val permission = Freigabe()
        val cancelled = mutableListOf<UUID>()
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = Unit
            override fun cancel(execution: ProcessExecutionRef) { cancelled += execution.instanceId }
        }
        val expected: Set<UUID>
        Scene(url, permission, execution = adapter).use { scene ->
            scene.activate("1", listOf("a"))
            scene.start()
            scene.start()
            expected = scene.rows().map { it.id }.toSet()
            scene.activate("2", emptyList(), listOf("a"))
            scene.setState(TenantState.SUSPENDED)
            assertEquals(0, scene.app.processes.runDue(BackgroundWork.PROCESS_ABORT, scope).processed)
            assertTrue(scene.rows().all { it.status == "RUNNING" })
            scene.setState(TenantState.ACTIVE)
            val first = scene.rows().first()
            assertEquals(ProcessNext.DONE, scene.app.processes.advance(ProcessExecutionRef(tenant, first.id, first.correlation)).next)
            scene.drain(BackgroundWork.PROCESS_ABORT)
            assertTrue(scene.rows().all { it.status == "ABORTED" })
            assertEquals(listOf("CANCEL", "CANCEL"), scene.values("SELECT execution_pending FROM blf_process_instance"))
            assertTrue(cancelled.isEmpty())
        }
        Scene(url, permission, createTenant = false, execution = adapter).use { scene ->
            scene.drain(BackgroundWork.PROCESS_WAKE)
            assertEquals(expected, cancelled.toSet())
            assertEquals(2, cancelled.size)
            assertEquals(2, scene.abortAudits().size)
            assertEquals(0, scene.app.processes.runDue(BackgroundWork.PROCESS_WAKE, scope).processed)
        }
    }

    /** @spec SPEC-005 Nr. 4 c) Nächstes zutreffendes Ereignis führt den Abbruch ohne weitere Prozessschritte aus. */
    @Test
    fun `naechstes regulaeres Objektereignis bricht wartende Altinstanz vor Worker ab`(@TempDir work: Path) {
        val url = database("prozess_aktivierung_ereignis", work)
        Scene(url).use { scene ->
            scene.activate("1", listOf("a"), waitEvent = true)
            val correlation = UUID.randomUUID().toString()
            scene.start(correlation)
            val original = scene.rows().single()
            assertEquals("RUNNING", original.status)
            scene.activate("2", emptyList(), listOf("a"))
            scene.start(correlation)
            assertEquals(listOf(original), scene.rows())
            assertEquals(2, scene.app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, scope).processed)
            assertEquals(original.id, scene.rows().single().id)
            assertEquals("ABORTED", scene.rows().single().status)
            assertEquals(listOf(original.id to actor("admin")), scene.abortAudits())
            assertEquals(0, scene.app.processes.runDue(BackgroundWork.PROCESS_ABORT, scope).processed)
        }
    }

    private fun database(name: String, work: Path): String = installDerivedSchema(name, Referenzschema.registry(registry), work)

    private fun actor(name: String) = Actor(Freigabe.ISSUER, name)

    private data class AbortMark(val sequence: Long, val at: Instant, val actor: Actor, val causes: CauseSet)

    private fun abortMark(sequence: Long, at: Instant, name: String) = AbortMark(sequence, at, actor(name), CauseSet.of(
        setOf(CauseOrigin.PROCESS_ABORT),
        setOf(Freigabe.FREIGEBER, Freigabe.ERSTELLER, name).mapTo(mutableSetOf()) { ActorRecord(Freigabe.ISSUER, it) },
    ))

    private data class ProcessRow(

        val id: UUID, val definition: String, val version: String, val status: String, val step: String,
        val results: Int, val correlation: String,
    )

    private inner class Scene(
        private val url: String,
        private val permission: Freigabe = Freigabe(),
        createTenant: Boolean = true,
        initial: Instant = Instant.now().plusSeconds(5),
        connection: () -> Connection = { DriverManager.getConnection(url) },
        execution: ProcessExecution? = null,
    ) : AutoCloseable {
        var now = initial
        private val clock = Clock { now }
        val app = Basiskomposition(connection, registry = registry, clock = clock, processExecution = execution,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            grants = Basiskomposition.GRANTS + Grant("iam-admin", "object.create", TYPE))

        init {
            if (createTenant) {
                app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
                }
                app.allowlistPort.apply(TransactionScope.Tenant(tenant), permission.eintraege)
            }
        }

        private fun context(actor: String = "admin", correlation: String = UUID.randomUUID().toString()) = SecurityContext(
            principalId = actor, principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
            identityId = null, permissions = setOf("iam-admin"), authenticatedAt = now, correlationId = correlation,
        )

        fun submit(
            version: String, definitions: List<String>, aborts: List<String> = emptyList(),
            evaluate: Boolean = false, waitEvent: Boolean = false,
        ): RuleStand {
            val bytes = file(version, definitions, aborts, evaluate, waitEvent)
            return app.rules.submit(context(), bytes, permission.nachweis(tenant, bytes)).stand
        }

        fun activate(stand: RuleStand, actor: String) = app.rules.activate(context(actor), stand.packageId, stand.version, stand.digest)

        fun activate(version: String, definitions: List<String>, aborts: List<String> = emptyList(),
            actor: String = "admin", evaluate: Boolean = false, waitEvent: Boolean = false,
        ) = activate(submit(version, definitions, aborts, evaluate, waitEvent), actor)

        fun start(correlation: String = UUID.randomUUID().toString()) =
            app.commands.create(context(correlation = correlation), ObjectCreation(UUID.randomUUID().toString(), TYPE, emptyMap()))

        fun rows(): List<ProcessRow> = query(
            "SELECT instance_id, definition_id, definition_version, status, current_step, jsonb_array_length(results), correlation_id " +
                "FROM blf_process_instance ORDER BY instance_id",
        ) { ProcessRow(it.getObject(1, UUID::class.java), it.getString(2), it.getString(3), it.getString(4), it.getString(5), it.getInt(6), it.getString(7)) }

        fun setState(state: TenantState) = app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            val previous = checkNotNull(app.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
            assertTrue(app.tenants.update(tx, previous.copy(state = state, version = previous.version + 1), previous.version))
        }

        fun activeVersion(): String = values("SELECT active_version FROM blf_rule_package_state").single()

        fun abortAudits(): List<Pair<UUID, Actor>> = query(
            "SELECT object_id, actor_issuer, actor_principal_id FROM blf_audit " +
                "WHERE action = 'PROCESS_INSTANCE_ABORT' ORDER BY sequence",
        ) { UUID.fromString(it.getString(1)) to Actor(it.getString(2), it.getString(3)) }

        fun abortAuditTimes(): List<Pair<UUID, Instant>> = query(
            "SELECT object_id, occurred_at, occurred_at_submillis FROM blf_audit " +
                "WHERE action = 'PROCESS_INSTANCE_ABORT' ORDER BY sequence",
        ) { UUID.fromString(it.getString(1)) to it.getTimestamp(2).toInstant().plusNanos(it.getLong(3)) }

        fun abortMarks() = query(
            "SELECT below_sequence, activated_at, actor_issuer, actor_principal_id, causes " +
                "FROM blf_process_abort ORDER BY below_sequence",
        ) { AbortMark(it.getLong(1), Instant.parse(it.getString(2)), Actor(it.getString(3), it.getString(4)), CauseSetCodec.read(it.getString(5))) }

        fun effectiveBeginnings() = query("SELECT definition_id, effective_from FROM blf_process_effective") {
            it.getString(1) to Instant.parse(it.getString(2))
        }.toMap()

        fun triggerTimes() = query("SELECT trigger_occurred_at FROM blf_process_instance") { it.getTimestamp(1).toInstant() }

        fun createdEventTimes() = query("SELECT occurred_at FROM blf_outbox WHERE type = 'ObjectChanged.v2' ORDER BY occurred_at") {
            it.getTimestamp(1).toInstant()
        }

        fun snapshot() = listOf("blf_rule_package_state", "blf_rule_package_lifecycle", "blf_rule_package_receipt",
            "blf_rule_package_sequence", "blf_process_effective", "blf_process_abort", "blf_process_instance",
            "blf_process_correlation", "blf_expected_event", "blf_outbox", "blf_command", "blf_package_counter",
            "blf_policy_revision", "blf_tenant", "blf_audit", "blf_audit_head").associateWith { table ->
            values("SELECT row_to_json(t)::text FROM $table AS t ORDER BY 1")
        }

        fun sql(statement: String) = DriverManager.getConnection(url).use { it.createStatement().use { s -> s.execute(statement) } }

        fun values(sql: String) = query(sql) { it.getString(1) }

        private fun <T> query(sql: String, read: (ResultSet) -> T): List<T> = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(read(rows)) } }
            }
        }

        fun drain(work: BackgroundWork) {
            repeat(30) { if (!app.processes.runDue(work, scope).more) return }
            error("Prozessarbeit endet nicht: $work")
        }

        override fun close() = app.close()
    }

    /** Wartet am tatsächlichen Commit einer normalen, schreibenden Schritttransaktion. */
    private class CommitGate {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val stepPackage = CountDownLatch(1)
        val activationRights = CountDownLatch(1)
        val activationPackage = CountDownLatch(1)

        fun wrap(connection: Connection): Connection = object : Connection by connection {
            private var wroteProcess = false
            private var acquired: LockMode? = null

            override fun prepareStatement(sql: String): PreparedStatement {
                val statement = connection.prepareStatement(sql)
                val thread = Thread.currentThread().name
                if (sql.startsWith("UPDATE", ignoreCase = true) && sql.contains("blf_process_instance")) wroteProcess = true
                // Der Paketzähler wird erst nach Rückkehr des tatsächlichen Advisory-Lock-Aufrufs gelesen.
                if (sql.startsWith("SELECT counter_value FROM blf_package_counter")) {
                    if (thread == "prozess-289-schritt") {
                        assertEquals(LockMode.SHARED, acquired)
                        stepPackage.countDown()
                    } else if (thread == "prozess-289-aktivierung") {
                        assertEquals(LockMode.EXCLUSIVE, acquired)
                        activationPackage.countDown()
                    }
                }
                val mode = when (sql) {
                    "SELECT pg_advisory_xact_lock_shared(?)" -> LockMode.SHARED
                    "SELECT pg_advisory_xact_lock(?)" -> LockMode.EXCLUSIVE
                    else -> null
                }
                val rights = thread == "prozess-289-aktivierung" && sql.contains("/* rights:ADVANCE */")
                if (mode == null && !rights) return statement
                return object : PreparedStatement by statement {
                    override fun execute(): Boolean {
                        if (rights) activationRights.countDown()
                        return statement.execute().also { if (mode != null) acquired = mode }
                    }
                }
            }

            override fun commit() {
                if (wroteProcess && Thread.currentThread().name == "prozess-289-schritt") {
                    entered.countDown()
                    check(release.await(10, TimeUnit.SECONDS))
                }
                connection.commit()
                wroteProcess = false
                acquired = null
            }
            override fun rollback() {
                connection.rollback()
                wroteProcess = false
                acquired = null
            }
        }
    }

    private fun file(version: String, definitions: List<String>, aborts: List<String>, evaluate: Boolean, waitEvent: Boolean): ByteArray {
        val steps = when {
            evaluate -> """{"stepId":"check","type":"EVALUATE_RULE","ruleId":"observe"}"""
            waitEvent -> """{"stepId":"wait","type":"WAIT_FOR_EVENT","eventType":"ObjectChanged.v2",
                "change":"CREATED","timeoutSeconds":"60"}"""
            else -> """{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"30"},
                {"stepId":"again","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        }
        val processes = definitions.joinToString { id ->
            """{"id":"$id","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE","change":"CREATED"},"steps":[$steps]}"""
        }
        val marks = aborts.joinToString { """{"definitionId":"$it"}""" }
        return """{"formatVersion":"1","packageId":"frist","version":"$version","schemaRefs":["$TYPE"],
            "rules":[{"ruleId":"observe","typeId":"$TYPE","effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
            "processes":[$processes],"processAborts":[$marks]}""".toByteArray()
    }

    private companion object {
        const val TYPE = RuleActivationPostgresTest.FIRST
    }
}
