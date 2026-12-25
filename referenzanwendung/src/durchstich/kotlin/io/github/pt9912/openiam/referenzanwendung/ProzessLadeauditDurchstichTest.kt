package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.iam.access.AssignmentGate
import java.sql.DriverManager
import java.sql.ResultSet
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows

/** PostgreSQL erfasst die Ladeabweisung eines gebundenen Prozessstands vor und nach der Übernahme. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessLadeauditDurchstichTest {
    private val jdbcUrl = System.getProperty("openiam.durchstich.jdbcUrl").orEmpty().also {
        check(it.isNotBlank()) { "openiam.durchstich.jdbcUrl fehlt" }
    }
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val freigabe = Freigabe()
    private val mandanten = Mandanten(4)
    private var offset = Duration.ZERO
    private val clock = Clock { Instant.now().plus(offset) }
    private val app = Basiskomposition(connections, clock = clock,
        identityLookupKeys = LegacyIdentityFixture.keys,
        identityDeletionArchive = LegacyIdentityFixture.archive, identityMarkArchive = LegacyIdentityFixture.archive,
    )

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    @AfterAll
    fun closeApp() = app.close()

    private fun start(correlationId: String, maxAttempts: Int? = null): TenantId {
        val tenant = mandanten.next()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(LegacyIdentityFixture.provision(tenant), TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        val context = SecurityContext(
            principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
            identityId = null, permissions = setOf("iam-admin"), authenticatedAt = clock.now(),
            correlationId = UUID.randomUUID().toString(),
        )
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            insertLegacyRole(tx, tenant, Basiskomposition.ROLLE_BERICHTE, "berichte", "reports.read", false)
        }
        val definition = Basiskomposition.anzeigenameMitRolle()
        val file = if (maxAttempts == null) definition else {
            val marker = "\"id\": \"rolle_bei_anlage\","
            val packageText = definition.decodeToString()
            check(marker in packageText)
            packageText.replaceFirst(marker, "$marker \"retryPolicy\": {\"maxAttempts\": \"$maxAttempts\"},")
                .encodeToByteArray()
        }
        val stand = app.rules.submit(context, file, freigabe.nachweis(tenant, file)).stand
        app.rules.activate(context, stand.packageId, stand.version, stand.digest)
        val properties = mapOf(
            "x_given_name" to TypedValue.Text("Ada"),
            "x_family_name" to TypedValue.Text("Lovelace"),
            "x_email" to TypedValue.Text("ada@example.org"),
            "x_department" to TypedValue.Text("berichte"),
        )
        app.commands.create(context.copy(correlationId = correlationId), ObjectCreation("anlage", "identity", properties))
        return tenant
    }

    private fun <T> query(sql: String, tenant: String, read: (ResultSet) -> T): List<T> =
        connections().use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, tenant)
                statement.executeQuery().use { rows -> buildList { while (rows.next()) add(read(rows)) } }
            }
        }

    private data class Instance(val status: String, val currentStep: String, val attempts: Long, val results: String)

    private fun instances(tenant: TenantId): List<Instance> =
        query("SELECT * FROM blf_process_instance WHERE tenant_id = ?", tenant.value) {
            Instance(it.getString("status"), it.getString("current_step"), it.getLong("step_attempts"), it.getString("results"))
        }

    /**
     * @spec SPEC-041 i) Abgewiesener Paketstand mit Digest, Grund und Korrelationskennung im Ladeaudit
     * @spec SPEC-442 Nr. 1 b) bis d) und Nr. 3 Die Ladeabweisung wird nach Rollback getrennt auditiert, Schreibfehler bleibt wiederholbar
     */
    @Test
    fun `Ladeabweisung im Prozessschritt uebersteht Rollback und wiederholten Auditversuch`() {
        val correlationId = "ABCDEF01-2345-6789-ABCD-EF0123456789"
        val tenant = start(correlationId)
        val scope = TransactionScope.Tenant(tenant)
        val catalog = app.rules as CatalogView
        val stand = app.unitOfWork.execute(scope) { tx -> catalog.activeStands(tx, tenant).single() }
        val correlation = query(
            "SELECT correlation_id FROM blf_process_instance WHERE tenant_id = ?", tenant.value,
        ) { it.getString(1) }.single()
        assertEquals(correlationId, correlation)
        val log = ChainedAuditWriter(
            PostgresAuditLog(Basiskomposition.INSTALLATION_ID), Basiskomposition.INSTALLATION_ID, clock,
        )
        val failingAudit = faultingAudit(log) { true }
        val initial = instances(tenant).single()
        val failed = assertThrows<BlfException> { loadWorker(stand, failingAudit).runLoadStep(tenant) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failed.code)
        assertEquals(initial.copy(attempts = initial.attempts + 1), instances(tenant).single())
        assertLoadHadNoEffect(tenant)
        assertEquals(emptyList<AuditEventDraft>(), rejectedLoads(tenant))
        assertEquals(0, loadWorker(stand, log).runLoadStep(tenant).processed)

        withExpiredClock {
            assertEquals(1, loadWorker(stand, log).runLoadStep(tenant).processed)
        }
        val event = rejectedLoads(tenant).single()
        assertEquals("RULE_PACKAGE_CHANGE", event.action)
        assertEquals(Actor("system", "catalog"), event.actor)
        assertEquals("REJECTED", event.outcome)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.reasonCode)
        assertEquals(stand.version, event.ruleApproval?.version)
        assertEquals(stand.digest, event.ruleApproval?.digest)
        assertNull(event.ruleApproval?.author)
        assertNull(event.ruleApproval?.approver)
        assertEquals(correlation, event.correlationId)
        assertLoadHadNoEffect(tenant)
    }

    /**
     * @spec SPEC-041 i) Audit der Ladeabweisung vor einer Prozessübernahme
     * @spec SPEC-442 Nr. 3 Audit-Fehler meldet PERSISTENCE_UNAVAILABLE ohne Änderung der Instanz
     * @spec SPEC-124 Übernahme nicht möglich: Wiederholung ohne Versuch, je Durchlauf ein Ereignis
     */
    @Test
    fun `Ladeabweisung vor Prozessuebernahme schreibt Audit und behaelt die offene Instanz`() {
        val tenant = start(UUID.randomUUID().toString())
        val scope = TransactionScope.Tenant(tenant)
        val catalog = app.rules as CatalogView
        val stand = app.unitOfWork.execute(scope) { tx -> catalog.activeStands(tx, tenant).single() }
        val log = ChainedAuditWriter(
            PostgresAuditLog(Basiskomposition.INSTALLATION_ID), Basiskomposition.INSTALLATION_ID, clock,
        )
        val initial = instances(tenant).single()
        val ref = executionRef(tenant)
        val failing = loadWorker(stand, faultingAudit(log) { true }, rejectBeforeClaim = true)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { failing.advance(ref) }.code)
        assertEquals(emptyList<AuditEventDraft>(), rejectedLoads(tenant))
        assertEquals(0L, deferrals(tenant))
        val worker = loadWorker(stand, log, rejectBeforeClaim = true)
        assertEquals(ProcessNext.WAIT, worker.advance(ref).next)
        assertEquals(1L, deferrals(tenant))
        val first = rejectedLoads(tenant).single()
        assertEquals(ref.correlationId, first.correlationId)
        assertEquals(stand.digest, first.ruleApproval?.digest)
        withExpiredClock { assertEquals(1, worker.runLoadStep(tenant).processed) }
        assertEquals(2, rejectedLoads(tenant).size)
        assertEquals(2L, deferrals(tenant))
        assertEquals(initial, instances(tenant).single())
        assertLoadHadNoEffect(tenant)
    }

    /**
     * @spec SPEC-442 Nr. 1 c) und Nr. 3 FAILED wird erst mit dem dauerhaften Audit der abgewiesenen Ladung festgeschrieben
     * @spec SPEC-041 i) Ungültiger Paketstand im Ladeaudit mit Digest und Korrelationskennung
     */
    @Test
    fun `nach letztem Versuch folgt FAILED erst mit dauerhafter Ladeabweisung im Audit`() {
        val correlationId = UUID.randomUUID().toString()
        val tenant = start(correlationId, maxAttempts = 1)
        val ref = executionRef(tenant)
        val scope = TransactionScope.Tenant(tenant)
        val catalog = app.rules as CatalogView
        val stand = app.unitOfWork.execute(scope) { tx -> catalog.activeStands(tx, tenant).single() }
        val log = ChainedAuditWriter(
            PostgresAuditLog(Basiskomposition.INSTALLATION_ID), Basiskomposition.INSTALLATION_ID, clock,
        )
        var auditUnavailable = true
        var readUnavailable = false
        val worker = loadWorker(stand, faultingAudit(log) { auditUnavailable }) {
            if (readUnavailable) TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            else RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { worker.advance(ref) }.code)
        val expired = instances(tenant).single()
        val expiredLease = lease(tenant)
        checkNotNull(expiredLease.second)
        assertEquals("RUNNING", expired.status)
        assertEquals(1L, expired.attempts)
        assertEquals(emptyList<AuditEventDraft>(), rejectedLoads(tenant))

        withExpiredClock {
            readUnavailable = true
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { worker.advance(ref) }.code)
            assertEquals(expired, instances(tenant).single())
            assertEquals(expiredLease, lease(tenant))
            readUnavailable = false
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { worker.runLoadStep(tenant) }.code)
            assertEquals(expired, instances(tenant).single())
            assertEquals(expiredLease, lease(tenant))
            assertEquals(emptyList<AuditEventDraft>(), rejectedLoads(tenant))
            auditUnavailable = false
            assertEquals(WorkResult(1, false), worker.runLoadStep(tenant))
            assertEquals(expired.copy(status = "FAILED"), instances(tenant).single())
            assertEquals(expiredLease.first to null, lease(tenant))
            assertEquals(ProcessNext.DONE, worker.advance(ref).next)
            assertEquals(WorkResult(0, false), worker.runLoadStep(tenant))
        }
        val event = rejectedLoads(tenant).single()
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.reasonCode)
        assertEquals(stand.digest, event.ruleApproval?.digest)
        assertEquals(correlationId, event.correlationId)
        assertLoadHadNoEffect(tenant)
    }

    /**
     * @spec SPEC-454 Nr. 3 a) und c) Die Zeitgrenze nach der letzten Lease beendet den Prozess ohne einen weiteren wirksamen Schritt
     */
    @Test
    fun `Auswertungszeitgrenze nach abgelaufener letzter Lease beendet den Prozess`() {
        val tenant = start(UUID.randomUUID().toString(), maxAttempts = 1)
        val ref = executionRef(tenant)
        val scope = TransactionScope.Tenant(tenant)
        val catalog = app.rules as CatalogView
        val stand = app.unitOfWork.execute(scope) { tx -> catalog.activeStands(tx, tenant).single() }
        val log = ChainedAuditWriter(
            PostgresAuditLog(Basiskomposition.INSTALLATION_ID), Basiskomposition.INSTALLATION_ID, clock,
        )
        val worker = loadWorker(stand, log) { BlfException(ErrorCode.EVALUATION_TIMEOUT) }
        val claim = worker.claim(tenant).single()
        withExpiredClock {
            assertEquals(ProcessNext.DONE, worker.advance(ref).next)
        }
        assertEquals("FAILED", instances(tenant).single().status)
        assertEquals(claim.leaseVersion to null, lease(tenant))
        assertEquals(emptyList<AuditEventDraft>(), rejectedLoads(tenant))
        assertLoadHadNoEffect(tenant)
    }

    private fun withExpiredClock(work: () -> Unit) {
        val previous = offset
        try {
            offset += ProcessKernel.STEP_TIMEOUT.plusSeconds(1)
            work()
        } finally {
            offset = previous
        }
    }

    private fun executionRef(tenant: TenantId): ProcessExecutionRef =
        query("SELECT instance_id, correlation_id FROM blf_process_instance WHERE tenant_id = ?", tenant.value) {
            ProcessExecutionRef(tenant, it.getObject(1, UUID::class.java), it.getString(2))
        }.single()

    private fun deferrals(tenant: TenantId): Long =
        query("SELECT step_deferrals FROM blf_process_instance WHERE tenant_id = ?", tenant.value) {
            it.getLong(1)
        }.single()

    private fun lease(tenant: TenantId): Pair<Long, Instant?> =
        query("SELECT lease_version, lease_until FROM blf_process_instance WHERE tenant_id = ?", tenant.value) {
            it.getLong(1) to it.getTimestamp(2)?.toInstant()
        }.single()

    private fun faultingAudit(log: AuditWriter, unavailable: () -> Boolean): AuditWriter =
        object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                log.append(tx, scope, events)
                if (unavailable()) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            }
        }

    private fun loadWorker(
        stand: RuleStand, audit: AuditWriter, rejectBeforeClaim: Boolean = false,
        failure: () -> RuntimeException = { RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) },
    ): ProcessKernel {
        val catalog = app.rules as CatalogView
        val unavailable = object : CatalogView by catalog {
            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? =
                throw failure()
        }
        val objects = PostgresObjectStore()
        val evaluation = ProcessStepEvaluation(
            RuleStands(unavailable, AssignmentGate.DECLARATIONS), objects, PostgresRelationStore(),
            PostgresStandCauseStore(objects),
        )
        return ProcessKernel(
            app.unitOfWork, app.tenants, PostgresRecordStore(), if (rejectBeforeClaim) unavailable else catalog,
            evaluation,
            listOf(app.access.assign, app.access.end), ProcessStepAudit(audit), clock,
            ledger = DefaultCommandLedger(PostgresCommandStore(), clock), counters = PostgresCounterStore(),
            eventTypes = AssignmentGate.DECLARATIONS.eventTypes,
            standwahl = StandwahlPorts(
                { tx, tenantId, typeId, objectId -> objects.find(tx, tenantId, typeId, objectId, forUpdate = true) },
                objects, evaluation,
            ),
            state = { LifecycleState.READY },
        )
    }

    private fun ProcessKernel.runLoadStep(tenant: TenantId) = runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(tenant))

    private fun rejectedLoads(tenant: TenantId): List<AuditEventDraft> {
        val scope = TransactionScope.Tenant(tenant)
        return app.unitOfWork.execute(scope) { tx ->
            app.auditChain.records(tx, scope, null, 100).map { it.event.draft }
                .filter { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        }
    }

    private fun assertLoadHadNoEffect(tenant: TenantId) {
        for (table in listOf("iam_role_assignment", "rel_role_assignment")) {
            assertEquals(0, query("SELECT count(*) FROM $table WHERE tenant_id = ?", tenant.value) { it.getInt(1) }.single())
        }
        assertEquals(0, query(
            "SELECT count(*) FROM blf_outbox WHERE tenant_id = ? AND type = 'RoleAssignmentChanged.v1'",
            tenant.value,
        ) { it.getInt(1) }.single())
    }
}
