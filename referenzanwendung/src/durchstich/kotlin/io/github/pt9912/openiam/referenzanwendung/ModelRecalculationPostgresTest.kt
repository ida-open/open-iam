package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Steuerung, getrennte Replikate und Objektport im abgeleiteten neutralen PostgreSQL-Schema. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ModelRecalculationPostgresTest {
    private lateinit var url: String
    private lateinit var tenant: TenantId
    private lateinit var scope: TransactionScope.Tenant
    private lateinit var setup: BlfModelMeasurement
    private lateinit var keys: Freigabe
    private lateinit var app: BlfModelComposition
    private val jobs = PostgresRecalculationStore()
    private val outbox = PostgresOutboxStore()
    private val counter = PostgresCounterStore()
    private val store = PostgresRegisteredObjectStore(listOf(BlfModelComposition.snapshot))

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("model_recalculation_probe", BlfModelComposition.schema(), work)
    }

    @BeforeEach
    fun prepare() {
        tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        scope = TransactionScope.Tenant(tenant)
        app = BlfModelComposition(::connect, BlfModelMeasurement.INSTALLATION)
        keys = Freigabe(BlfModelMeasurement.INSTALLATION)
        setup = BlfModelMeasurement(app, tenant, keys)
    }

    @AfterEach
    fun closePool() = app.close()

    /** @spec SPEC-440 Nr. 6 g) Neutrale Modellkomposition ohne Prozesskern nimmt Prozessentwürfe entgegen. */
    @Test
    fun `neutrale Komposition nimmt Prozess und Abbruch als Entwurf an und weist Aktivierung ab`() {
        setup.initialize()
        val active = app.unitOfWork.execute(scope) { tx -> app.catalog.activeStands(tx, tenant) }
        val entries = listOf(
            """"processes":[{"id":"observe","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE"},
                "steps":[{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"10"}]}]""",
            """"processAborts":[{"definitionId":"observe"}]""",
        )
        for ((index, entry) in entries.withIndex()) {
            val file = """{"formatVersion":"1","packageId":"entwurf-$index","version":"1","schemaRefs":["$TYPE"],$entry}""".toByteArray()
            val stand = app.catalog.submit(setup.context(), file, keys.nachweis(tenant, file)).stand
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, assertThrows<BlfException> {
                app.catalog.activate(setup.context(), stand.packageId, stand.version, stand.digest)
            }.code)
            app.unitOfWork.execute(scope) { tx ->
                assertEquals(active, app.catalog.activeStands(tx, tenant))
                assertEquals(null, app.catalog.activatedSequence(tx, tenant, stand.packageId, stand.version, stand.digest))
            }
            connect().use { connection ->
                connection.prepareStatement("SELECT status FROM blf_rule_package_lifecycle WHERE tenant_id = ? AND package_id = ?").use { statement ->
                    statement.setString(1, tenant.value)
                    statement.setString(2, stand.packageId)
                    statement.executeQuery().use { row ->
                        assertTrue(row.next())
                        assertEquals("DRAFT", row.getString(1))
                        assertTrue(!row.next())
                    }
                }
            }
            val rejected = audits().last()
            assertEquals("RULE_PACKAGE_CHANGE", rejected.action)
            assertEquals("REJECTED", rejected.outcome)
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID.name, rejected.reasonCode)
        }
    }

    /**
     * I18: Der Worker der neutralen Komposition setzt `handledAt`, ohne dass jemand die Arbeit einzeln ruft.
     *
     * @spec SPEC-492 Nr. 6 Lauf ohne Prozesskern
     * @spec SPEC-440 Nr. 6 h) Arbeit ohne Prozesskern
     */
    @Test
    fun `Worker der neutralen Komposition verarbeitet die offenen Ereignisse`() {
        setup.initialize()
        create(1)
        fun open() = app.unitOfWork.execute(scope) { tx -> outbox.unhandled(tx, tenant, 10) }
        assertTrue(open().isNotEmpty())
        app.worker().start().use { worker ->
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
            while (open().isNotEmpty()) {
                check(System.nanoTime() < deadline) { "Ereignisse bleiben offen: ${worker.lastFailure.get()}" }
                Thread.sleep(20)
            }
        }
    }

    /** @spec SPEC-386 Nr. 5 Abweisung ohne auswertbare Vorschau */
    @Test
    fun `signiertes Modell mit Schreibrecht fuehrt rechtewirksame Eingabe nicht ohne Vorschau aus`() {
        setup.initialize()
        val id = create(1)
        val context = setup.context()
        val model = modelWithWritePermission(id, context.permissions.single())
        val stand = app.catalog.submit(context, model, keys.nachweis(tenant, model)).stand
        app.catalog.activate(context, stand.packageId, stand.version, stand.digest)
        val beforeRevision = revision()
        val pending = listed()
        val open = causes(id)
        val before = events()
        val ledgerBefore = commandCount()
        val storedBefore = app.unitOfWork.execute(scope) { store.find(it, tenant, TYPE, id, false) }
        val update = ObjectUpdate("aenderung", TYPE, id, 1, mapOf("x_given_name" to TypedValue.Text("Ada")))
        assertRejectionLocks(update, context)
        val direct = update.copy(commandId = "direkt", properties = mapOf(
            "x_email" to TypedValue.Text("neu@example.test"),
        ))
        assertEquals(ErrorCode.POLICY_UNAVAILABLE,
            assertThrows<BlfException> { app.objects.update(setup.context(), direct) }.code)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE,
            assertThrows<BlfException> { app.objects.create(setup.context(), command(2)) }.code)
        val rejected = audits().filter { it.reasonCode == ErrorCode.POLICY_UNAVAILABLE.name }
        assertEquals(listOf("OBJECT_CREATE", "OBJECT_UPDATE", "OBJECT_UPDATE"), rejected.map { it.action }.sorted())
        assertTrue(rejected.all { it.outcome == "REJECTED" && it.rightsChange == null })
        assertEquals(ledgerBefore, commandCount())
        val storedAfterDenials = app.unitOfWork.execute(scope) { store.find(it, tenant, TYPE, id, false) }
        assertEquals(storedBefore, storedAfterDenials)
        val noOp = update.copy(commandId = "identisch", properties = mapOf("x_given_name" to TypedValue.Text("Vorname1")))
        val noOpResult = app.objects.update(context, noOp)
        val afterNoOp = audits()
        assertEquals(noOpResult, app.objects.update(context, noOp))
        assertEquals(afterNoOp, audits())
        assertEquals(ledgerBefore + 1, commandCount())
        assertEquals(1L, version(id))
        assertEquals(1L, noOpResult.version)
        assertEquals(beforeRevision, revision())
        assertEquals(pending, listed())
        assertEquals(open, causes(id))
        assertEquals(before, events())
    }

    private fun assertRejectionLocks(update: ObjectUpdate, context: SecurityContext) {
        val statements = mutableListOf<String>()
        BlfModelComposition({ observedConnection(statements) }, BlfModelMeasurement.INSTALLATION).use { replica ->
            statements.clear()
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
                replica.objects.list(context, TYPE, null, null)
            }.code)
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> {
                replica.objects.update(context, update)
            }.code)
            assertTrue(statements.isEmpty())
            replica.attach(tenant)
            statements.clear()
            assertEquals(ErrorCode.POLICY_UNAVAILABLE,
                assertThrows<BlfException> { replica.objects.update(context, update) }.code)
        }
        val committed = statements.indexOf("commit")
        assertTrue(committed > 0)
        val rolledBack = statements.subList(0, committed).lastIndexOf("rollback")
        assertTrue(rolledBack >= 0)
        val rejection = statements.subList(rolledBack + 1, committed)
        val head = rejection.indexOfFirst { "FROM blf_audit_head" in it && "FOR UPDATE" in it }
        val rights = rejection.indexOfFirst { it.endsWith("/* rights:SHARED */") }
        assertTrue(rights > 0 && head > rights &&
            rejection.take(rights).all { it == "SELECT pg_try_advisory_xact_lock_shared(?)" },
            "Ablehnungs-Audit sperrt Rechtezähler SHARED vor Audit-Kettenkopf: $rejection")
    }

    private fun observedConnection(statements: MutableList<String>): Connection {
        val c = connect()
        return object : Connection by c {
            override fun prepareStatement(sql: String): PreparedStatement =
                c.prepareStatement(sql).also { statements.add(sql) }

            override fun rollback() = c.rollback().also { statements.add("rollback") }

            override fun commit() = c.commit().also { statements.add("commit") }
        }
    }

    private fun events() = app.unitOfWork.execute(scope) { tx -> outbox.unhandled(tx, tenant, 100).map { it.eventId } }

    /** @spec SPEC-386 Nr. 6 Zähler nach Auswertung im neuen Modell */
    @Test
    fun `geteilte Kontrolle und Modellwechsel zur ersten relevanten Bestimmung haben verschiedene Zaehlerwirkung`() {
        val emptyTenant = TenantId("t-ohne-modell")
        app.initialize(Tenant(emptyTenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        val deniedWithoutModel = assertThrows<BlfException> {
            app.objects.create(setup.context().copy(tenantId = emptyTenant.value), command(1))
        }
        assertEquals(ErrorCode.ACCESS_DENIED, deniedWithoutModel.code)
        setup.initialize()
        val control = create(2)
        val expected = create(1)
        val queued = claimJobs()
        val mark = revision()
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(queued.getValue(control)))
        assertEquals(mark, revision())
        assertNull(written(control).rightsChange)

        val beforeWrite = CountDownLatch(1)
        val switched = CountDownLatch(1)
        val armed = AtomicBoolean(false)
        val statements = ArrayList<String>()
        val connect = { connect() }
        val watch = { take: () -> Connection ->
            { PauseCommit(take(), armed, beforeWrite, switched, statements) }
        }
        BlfModelComposition(connect, BlfModelMeasurement.INSTALLATION, lease = watch).use { replica ->
            replica.attach(tenant)
            statements.clear()
            armed.set(true)
            Executors.newSingleThreadExecutor().use { thread ->
                val result = thread.submit<JobOutcome> { replica.recalculation.process(queued.getValue(expected)) }
                try {
                    assertTrue(beforeWrite.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                    setup.activateMeasurement()
                    val denied = assertThrows<BlfException> { app.objects.get(setup.context(), TYPE, expected) }
                    assertEquals(ErrorCode.ACCESS_DENIED, denied.code)
                    assertEquals(mark + 1, revision())
                } finally {
                    switched.countDown()
                }
                assertEquals(JobOutcome.COMPLETED, result.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            }
        }
        assertEquals(mark + 2, revision())
        assertLockOrder(statements)
        val visible = app.objects.get(setup.context(), TYPE, expected)
        assertEquals(TypedValue.Text(BlfModelMeasurement.EXPECTED), visible.properties["x_display_name"])
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { app.objects.get(setup.context(), TYPE, control) }.code)
        assertMeasurementAudit(expected, queued.getValue(expected))
    }

    /** @spec SPEC-386 Nr. 8 e) Bindung offener Urheber im Commit */
    @Test
    fun `Anlage Replay und offener Wert tragen denselben originaren Auftrag im Outbox-Commit`() {
        setup.initialize()
        val command = command(1)
        val id = app.objects.create(setup.context(), command).objectId
        val before = causes(id)
        val job = listed().single()
        assertEquals(setOf(null, "x_given_name", "x_family_name"), before.map { it.attributeId }.toSet())
        val event = before.first().changeId
        assertTrue(before.all {
            it.eventId == event && it.changeId == event && it.causeId == id && it.causeVersion == 1L &&
                it.causes == job.causes && it.jobs == listOf(job.jobId)
        })
        assertEquals(job.causes, app.unitOfWork.execute(scope) { tx -> outbox.trace(tx, tenant, event)?.causes })
        assertEquals(id, app.objects.create(setup.context(), command).objectId)
        assertEquals(before, causes(id))
        assertEquals(listOf(job), listed())
    }

    @Test
    fun `fehlende Anlage und unabgearbeiteter Urheber einer gelesenen Eingabe sperren Erstbestimmung`() {
        setup.initialize()
        val withoutCreation = create(1)
        val foreignInput = create(2)
        val irrelevantInput = create(3)
        val missingEvent = create(4)
        setup.activateMeasurement()
        deleteCreation(withoutCreation)
        invalidateEvent(missingEvent)
        addOpen(foreignInput, "x_given_name")
        val unrelated = addOpen(irrelevantInput, "x_email")
        val queued = claimJobs()
        val mark = revision()
        for (blocked in listOf(withoutCreation, foreignInput, missingEvent)) {
            val job = queued.getValue(blocked)
            val open = causes(blocked)
            assertEquals(JobOutcome.RETRY, app.recalculation.process(job))
            assertEquals(mark, revision())
            assertEquals(1L, version(blocked))
            assertEquals(open, causes(blocked))
            val restored = listed().single { it.jobId == job.jobId }
            assertEquals(RecalculationStatus.PENDING, restored.status)
            assertEquals(0, restored.attempts)
        }
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(queued.getValue(irrelevantInput)))
        assertEquals(setOf(unrelated), causes(irrelevantInput).map { it.changeId }.toSet())
        assertEquals(mark + 1, revision())
    }

    /** @spec SPEC-004 j) Kein Rückschreiben nach Leaseverlust und Auditfehler */
    @Test
    fun `verlorene Lease und abgewiesenes Audit lassen Ursachen und rechtenrelevanten Wert stehen`() {
        setup.initialize()
        val fenced = create(1)
        val auditError = create(2)
        val casRejected = create(3)
        setup.activateMeasurement()
        val queued = claimJobs()
        val stale = queued.getValue(fenced)
        renew(stale)
        val revision = revision()
        for (id in listOf(fenced, auditError, casRejected)) {
            val open = causes(id)
            val job = queued.getValue(id)
            val markers = app.unitOfWork.execute(scope) {
                jobs.completedSequences(it, tenant, id, job.ruleVersion.packageId)
            }
            val result = when (id) {
                fenced -> app.recalculation.process(job)
                auditError -> blockedAudit { app.recalculation.process(job) }
                else -> blockedCompletion { app.recalculation.process(job) }
            }
            assertEquals(if (id == auditError) JobOutcome.RETRY else JobOutcome.DISCARDED, result)
            assertEquals(1L, version(id))
            assertEquals(open, causes(id))
            assertEquals(markers, app.unitOfWork.execute(scope) {
                jobs.completedSequences(it, tenant, id, job.ruleVersion.packageId)
            })
            assertTrue(audits().none { it.action == "OBJECT_UPDATE" && it.objectRef.id == id.toString() })
        }
        assertEquals(revision, revision())
    }

    /** @spec SPEC-386 Nr. 8 e) Nur erledigte Kennung beim Abschluss entfernen */
    @Test
    fun `Abschluss entfernt allein das erledigte Token und erhaelt den zweiten Bezug`() {
        setup.initialize()
        val first = create(1)
        val second = create(2)
        val queued = claimJobs()
        val a = queued.getValue(first)
        val b = queued.getValue(second)
        val open = addOpen(first, "x_email", listOf(a.jobId, b.jobId))
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(a))
        assertEquals(listOf(b.jobId), causes(first).single { it.changeId == open }.jobs)
        assertEquals(JobOutcome.COMPLETED, app.recalculation.process(b))
        assertTrue(causes(first).isEmpty())
    }

    /**
     * @spec SPEC-004 h) Wiederholung bei fehlender Policy
     * @spec SPEC-041 i) Ladeaudit
     */
    @Test
    fun `fehlendes Modell und nachgewiesener Ladefehler haben getrennte Wiederholungswege`() {
        setup.initialize()
        val corrupted = create(1)
        val absent = create(2)
        val auditError = create(3)
        val model = setup.activateMeasurement()
        executeModelSql("UPDATE blf_rule_package_receipt SET content = '{}' WHERE tenant_id = ? AND package_id = ?",
            model.packageId)
        val queued = claimJobs()
        val mark = revision()
        val brokenJob = queued.getValue(corrupted)
        assertEquals(JobOutcome.RETRY, app.recalculation.process(brokenJob))
        val load = audits().single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, load.reasonCode)
        assertEquals(model.digest, load.ruleApproval?.digest)
        assertEquals(brokenJob.jobId.toString(), load.correlationId)
        val failed = queued.getValue(auditError)
        val failureCauses = causes(auditError)
        val refusedAudit = "NOT (tenant_id = '${tenant.value}' AND action = 'RULE_PACKAGE_CHANGE' AND outcome = 'REJECTED')"
        assertEquals(JobOutcome.DISCARDED, blockedAudit(refusedAudit) { app.recalculation.process(failed) })
        assertEquals(failed, listed().single { it.jobId == failed.jobId })
        assertEquals(failureCauses, causes(auditError))
        assertEquals(1L, version(auditError))
        executeModelSql("DELETE FROM blf_rule_package_state WHERE tenant_id = ? AND state_key = ?", "tenant-policy-model")
        assertEquals(JobOutcome.RETRY, app.recalculation.process(queued.getValue(absent)))
        assertEquals(1, audits().count { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
        assertEquals(mark, revision())
        for (id in listOf(corrupted, absent)) {
            assertEquals(1L, version(id))
            assertEquals(3, causes(id).size)
            val job = listed().single { it.objectId == id }
            assertEquals(0, job.attempts)
            assertEquals(RecalculationStatus.PENDING, job.status)
        }
    }

    /**
     * @spec SPEC-004 e) Quarantäne nach letzter Lease
     * @spec SPEC-041 i) Ladeaudit
     */
    @Test
    fun `letzte Lease macht Quarantaene und regulaeres Ladeaudit in PostgreSQL gemeinsam sichtbar`() {
        setup.initialize()
        val id = create(1)
        val queued = listed().single { it.objectId == id }
        val max = RecalculationRunner.MAX_RECALC_ATTEMPTS
        val stand = app.unitOfWork.execute(scope) { tx ->
            val packageStand = app.catalog.activeStands(tx, tenant).single()
            assertTrue(jobs.update(tx, tenant, queued.copy(attempts = max - 1), queued.leaseVersion))
            packageStand
        }
        var now = queued.nextRunAt.plusSeconds(1)
        BlfModelComposition(::connect, BlfModelMeasurement.INSTALLATION,
            workerCatalog = { failureAtStand(it, stand) }) { now }.use { worker ->
            worker.attach(tenant)
            val taken = requireNotNull(worker.recalculation.claim(tenant)).single()
            assertEquals(max, taken.attempts)
            val blocked = "NOT (tenant_id = '${tenant.value}' AND action = 'RULE_PACKAGE_CHANGE' AND outcome = 'REJECTED')"
            blockedAudit(blocked) {
                assertEquals(JobOutcome.DISCARDED, worker.recalculation.process(taken))
                now = requireNotNull(taken.leaseUntil).plusSeconds(1)
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
                    worker.recalculation.claim(tenant)
                }.code)
                assertEquals(taken, listed().single())
                assertTrue(audits().none { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
            }
            assertEquals(emptyList<RecalculationJob>(), worker.recalculation.claim(tenant))
            assertEquals(taken.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null), listed().single())
            assertEquals(JobOutcome.DISCARDED, worker.recalculation.process(taken))
            val loaded = audits().single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
            assertEquals(taken.jobId.toString(), loaded.correlationId)
            assertEquals(stand.digest, loaded.ruleApproval?.digest)
            assertEquals(1L, version(id))
            assertEquals(3, causes(id).size)
        }
    }

    private fun failureAtStand(catalog: CatalogView, stand: RuleStand): CatalogView = object : CatalogView by catalog {
        override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
            if (tenantId == tenant && packageId == stand.packageId && version == stand.version) {
                throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            } else catalog.standContent(tx, tenantId, packageId, version)
    }

    private fun assertLockOrder(statements: List<String>) {
        val cas = statements.indexOfLast { it.startsWith("UPDATE blf_recalculation_job SET status") }
        val open = statements.indexOfFirst { "blf_open_input_cause" in it && "FOR UPDATE" in it }
        val head = statements.indexOfFirst { "FROM blf_audit_head" in it && "FOR UPDATE" in it }
        assertTrue(cas >= 0 && open > cas && head > open, "Job-CAS, Kausalzeilen und Audit-Kettenkopf in dieser Folge")
    }

    private fun executeModelSql(sql: String, key: String) {
        connect().use { c ->
            c.prepareStatement(sql).use { s -> s.setString(1, tenant.value); s.setString(2, key); assertEquals(1, s.executeUpdate()) }
        }
    }

    private fun assertMeasurementAudit(id: UUID, job: RecalculationJob) {
        val audit = written(id)
        assertEquals("OBJECT_UPDATE", audit.action)
        assertEquals(TYPE, audit.objectRef.typeId)
        assertEquals(2L, audit.objectRef.version)
        assertEquals(BlfModelMeasurement.RULE_PACKAGE, audit.rulePackageId)
        assertEquals(AuditRightsChange(listOf("x_display_name"), emptyList()), audit.rightsChange)
        assertEquals(job.jobId.toString(), audit.correlationId)
        val events = app.unitOfWork.execute(scope) { outbox.unhandled(it, tenant, 100) }
        val write = events.single { it.aggregateId == id && it.body.decodeToString().contains("\"aggregateVersion\":2") }
        assertEquals(job.causes, write.causes)
        assertTrue(causes(id).isEmpty())
    }

    private fun renew(stale: RecalculationJob) {
        app.unitOfWork.execute(scope) { tx ->
            assertTrue(jobs.update(tx, tenant, stale.copy(leaseVersion = stale.leaseVersion + 1), stale.leaseVersion))
        }
    }

    /**
     * @spec SEC-29 f) und g) Gleichheitsauswahl, beide Konstellationen vor und nach dem Entzug
     * @spec SPEC-238 Nr. 3 c) Rechte am Typ, je Objekt und Attribut, vor Index und Treffer
     * @spec PSEUDO-E2E-004 Klartext mit und ohne Index
     * @spec E2E-010 gleicher eindeutiger Wert in zwei Mandanten
     * @spec REG-E2E-012 Rechte vor der Version
     */
    @Test
    fun `fuenf Principals sehen nur lesbare Seiten und kein Objekt des anderen Mandanten`() {
        setup.initialize()
        val initial = setup.context()
        val ids = (1L..3L).map { seed(tenant, it, "v", if (it == 2L) "Y" else "X") }
        val read = listOf(ids.first(), ids.last())
        val chosen = seed(tenant, 4L, "w", "X")
        val unrelated = seed(tenant, 5L, "anders", "Y")
        val prefix = seed(tenant, 7L, "vorne", "Y")
        val shown = seed(tenant, 8L, "vorne", "X")
        val suffix = seed(tenant, 9L, "vorne", "Y")
        val foreign = TenantId("fremd-" + tenant.value)
        BlfModelMeasurement(app, foreign, keys).initialize()
        val external = seed(foreign, 6L, "fremd", "X", "suchmarke-1")
        val before = otherEvents(foreign)
        val matrix = BlfModelMeasurement.queryMatrix()
        val stand = app.catalog.submit(initial, matrix, keys.nachweis(tenant, matrix)).stand
        app.catalog.activate(initial, stand.packageId, stand.version, stand.digest)
        val snapshot = BlfModelComposition.snapshot
        fun query(value: String) = AttributeQuery(tenant, TYPE, "x_given_name", TypedValue.Text(value),
            AddressUse.NONE, null, null, snapshot.version, initial.correlationId)
        fun page(number: Int, request: AttributeQuery): ObjectPage {
            val caller = initial.copy(principalId = "query-$number", permissions = setOf("query-$number"))
            return app.selection.findByAttribute(caller, request)
        }
        fun checkPage(number: Int, request: AttributeQuery, expected: List<UUID>, next: UUID? = null) {
            val response = page(number, request)
            assertEquals(expected, response.items.map { it.id }, "Principal $number")
            assertEquals(next?.toString(), response.nextCursor)
            assertFalse("suchmarke" in response.toString())
        }
        fun rejected(number: Int, request: AttributeQuery, code: ErrorCode = ErrorCode.ACCESS_DENIED) {
            val failure = assertThrows<BlfException> { page(number, request) }
            assertEquals(code, failure.code, "Principal $number")
            assertFalse("suchmarke" in failure.toString())
        }
        val v = query("v")
        val w = query("w")
        for (number in listOf(1, 2, 4)) {
            val visible = if (number == 2) read else ids
            checkPage(number, v, visible)
            checkPage(number, w, listOf(chosen))
            checkPage(number, v.copy(limit = 1), visible.take(1), visible.first())
            checkPage(number, v.copy(limit = 1, cursor = visible.first().toString()), listOf(visible[1]),
                visible[1].takeIf { visible.size == 3 })
        }
        checkPage(2, query("v").copy(cursor = ids.last().toString()), emptyList())
        checkPage(2, query("anders"), emptyList())
        checkPage(1, query("vorne"), listOf(prefix, shown, suffix))
        checkPage(2, query("vorne").copy(limit = 1), listOf(shown))
        checkPage(2, query("vorne").copy(cursor = prefix.toString()), listOf(shown))
        checkPage(2, query("vorne").copy(cursor = shown.toString()), emptyList())
        checkPage(1, query("fremd"), emptyList())
        checkPage(1, query("anders"), listOf(unrelated))
        checkPage(1, query("w").copy(cursor = ids.last().toString()), listOf(chosen))
        for (value in listOf("suchmarke-1", "suchmarke-fehlt")) {
            val hidden = query(value).copy(attributeId = "x_email")
            rejected(4, hidden)
            rejected(1, hidden, ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED)
        }
        for (q in listOf(v, w)) {
            rejected(3, q)
            rejected(5, q)
            rejected(5, q.copy(limit = 1))
        }
        val wrong = v.copy(schemaVersion = "anders")
        rejected(3, wrong)
        rejected(1, wrong, ErrorCode.UNSUPPORTED_CONTRACT_VERSION)
        rejected(1, v.copy(value = TypedValue.Bool(true)), ErrorCode.SCHEMA_VALIDATION_FAILED)
        rejected(1, v.copy(addressUse = AddressUse.OTHER), ErrorCode.SCHEMA_VALIDATION_FAILED)
        assertEquals(ids, page(1, v.copy(addressUse = AddressUse.VALUE)).items.map { it.id })
        assertEquals(before, otherEvents(foreign))
        assertTrue(external !in page(1, query("fremd")).items.map { it.id })
        assertTrue(audits().none { it.action == "PSEUDONYM_QUERY" })
    }

    private fun seed(
        owner: TenantId, number: Long, ref: String, area: String, canary: String = "suchmarke-$number",
    ): UUID {
        val id = UUID(0, number)
        val properties = mapOf("x_given_name" to TypedValue.Text(ref), "x_family_name" to TypedValue.Text(area),
            "x_email" to TypedValue.Text(canary))
        app.unitOfWork.execute(TransactionScope.Tenant(owner)) { tx ->
            val obj = ObjectInstance(owner, id, TYPE, BlfModelComposition.snapshot.version, 1, properties)
            val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
            store.insert(tx, owner, obj, emptyMap(), (properties.keys + "\$id").associateWith { causes })
        }
        return id
    }

    private fun otherEvents(other: TenantId) = app.unitOfWork.execute(TransactionScope.Tenant(other)) {
        app.auditChain.records(it, TransactionScope.Tenant(other), null, 100).map { entry -> entry.event.draft }
    }
    private fun version(id: UUID) = app.unitOfWork.execute(scope) { store.find(it, tenant, TYPE, id, false)?.version }
    private fun revision() = app.unitOfWork.execute(scope) { counter.lock(it, tenant, CounterKey.Rights, CounterMode.READ) }
    private fun listed() = app.unitOfWork.execute(scope) { jobs.list(it, tenant, null, null, null, 100) }
    private fun causes(id: UUID) = app.unitOfWork.execute(scope) { jobs.openCauses(it, tenant, listOf(id)) }
    private fun audits() = app.unitOfWork.execute(scope) { app.auditChain.records(it, scope, null, 100).map { r -> r.event.draft } }
    private fun written(id: UUID) = audits().single { it.action == "OBJECT_UPDATE" && it.objectRef.id == id.toString() }

    private fun claimJobs() = requireNotNull(app.recalculation.claim(tenant)).associateBy { it.objectId }

    private fun create(index: Int) = app.objects.create(setup.context(), command(index)).objectId

    private fun command(index: Int) = ObjectCreation(
        "anlage-$index", TYPE, mapOf("x_given_name" to TypedValue.Text("Vorname$index"),
            "x_family_name" to TypedValue.Text("Familie$index")),
    )

    private fun commandCount(): Int = connect().use { connection ->
        connection.prepareStatement("SELECT count(*) FROM blf_command WHERE tenant_id = ?").use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows ->
                check(rows.next())
                rows.getInt(1)
            }
        }
    }

    private fun connect() = DriverManager.getConnection(url)

    private fun deleteCreation(id: UUID) {
        connect().use { c ->
            c.prepareStatement("DELETE FROM blf_open_input_cause WHERE tenant_id = ? AND object_id = ? AND attribute_id IS NULL")
                .use { s -> s.setString(1, tenant.value); s.setObject(2, id); assertEquals(1, s.executeUpdate()) }
        }
    }

    private fun invalidateEvent(id: UUID) {
        val missing = UUID.randomUUID()
        val sql = "UPDATE blf_open_input_cause SET change_id = ?, event_id = ? WHERE tenant_id = ? AND object_id = ?"
        connect().use { c ->
            c.prepareStatement(sql).use { s ->
                s.setObject(1, missing)
                s.setObject(2, missing)
                s.setString(3, tenant.value)
                s.setObject(4, id)
                assertEquals(3, s.executeUpdate())
            }
        }
    }

    private fun addOpen(objectId: UUID, attr: String, attachments: List<UUID>? = null): UUID {
        val change = UUID.randomUUID()
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://messung.example", "zweiter")))
        app.unitOfWork.execute(scope) { tx ->
            jobs.addOpenCause(tx, tenant, OpenInputCause(
                tenant, change, objectId, attr, null, null, objectId, 2, change, causes, attachments,
            ))
        }
        return change
    }

    private fun <T> blockedAudit(
        predicate: String = "NOT (tenant_id = '${tenant.value}' AND action = 'OBJECT_UPDATE')", work: () -> T,
    ): T {
        val rule = "CHECK ($predicate) NOT VALID"
        connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit ADD CONSTRAINT test_model_update $rule") } }
        return try {
            work()
        } finally {
            connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit DROP CONSTRAINT test_model_update") } }
        }
    }

    private fun <T> blockedCompletion(work: () -> T): T {
        val function = "CREATE FUNCTION skip_calc_cas() RETURNS trigger LANGUAGE plpgsql AS " +
            "'BEGIN RETURN NULL; END;'"
        val trigger = "CREATE TRIGGER skip_calc_cas BEFORE UPDATE ON blf_recalculation_job FOR EACH ROW " +
            "WHEN (NEW.tenant_id = '${tenant.value}' AND NEW.status = 'COMPLETED') EXECUTE FUNCTION skip_calc_cas()"
        connect().use { c -> c.createStatement().use { s -> s.execute(function); s.execute(trigger) } }
        return try {
            work()
        } finally {
            connect().use { c ->
                c.createStatement().use { s ->
                    s.execute("DROP TRIGGER skip_calc_cas ON blf_recalculation_job")
                    s.execute("DROP FUNCTION skip_calc_cas()")
                }
            }
        }
    }

    private class PauseCommit(
        private val connection: Connection,
        private val armed: AtomicBoolean,
        private val prepared: CountDownLatch,
        private val released: CountDownLatch,
        private val statements: MutableList<String>,
    ) : Connection by connection {
        override fun prepareStatement(sql: String): PreparedStatement {
            statements.add(sql)
            return connection.prepareStatement(sql)
        }

        override fun commit() {
            connection.commit()
            if (armed.compareAndSet(true, false)) {
                prepared.countDown()
                check(released.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            }
        }
    }

    private companion object {
        const val TYPE = BlfModelComposition.TYPE
        const val TIMEOUT_SECONDS = 12L
    }
}
