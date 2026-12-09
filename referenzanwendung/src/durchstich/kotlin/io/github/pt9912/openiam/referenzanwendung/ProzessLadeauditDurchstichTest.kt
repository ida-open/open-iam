package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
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
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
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
    private val mandanten = Mandanten(2)
    private var offset = Duration.ZERO
    private val clock = Clock { Instant.now().plus(offset) }
    private val app = Basiskomposition(connections, clock = clock)

    @BeforeAll
    fun schema() {
        connections().use { it.createStatement().use { statement -> statement.execute(Basiskomposition.schema()) } }
    }

    @AfterAll
    fun closeApp() = app.close()

    private fun start(correlationId: String): TenantId {
        val tenant = mandanten.next()
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), freigabe.eintraege)
        val context = SecurityContext(
            principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
            identityId = null, permissions = setOf("iam-admin"), authenticatedAt = clock.now(),
            correlationId = UUID.randomUUID().toString(),
        )
        connections().use { connection ->
            connection.prepareStatement(
                "INSERT INTO obj_role (tenant_id, id, schema_version, version, name, approval_required, permissions) " +
                    "VALUES (?, ?, '', 1, 'berichte', false, '[\"reports.read\"]')",
            ).use {
                it.setString(1, tenant.value)
                it.setObject(2, Basiskomposition.ROLLE_BERICHTE)
                it.executeUpdate()
            }
        }
        val file = Basiskomposition.anzeigenameMitRolle()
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
        val failingAudit = object : AuditWriter {
            override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
                log.append(tx, scope, events)
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            }
        }
        val initial = instances(tenant).single()
        val failed = assertThrows<BlfException> { loadWorker(stand, failingAudit).runLoadStep(tenant) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failed.code)
        assertEquals(initial.copy(attempts = initial.attempts + 1), instances(tenant).single())
        assertLoadHadNoEffect(tenant)
        assertEquals(emptyList<AuditEventDraft>(), rejectedLoads(tenant))
        assertEquals(0, loadWorker(stand, log).runLoadStep(tenant).processed)

        val previous = offset
        try {
            offset += ProcessKernel.STEP_TIMEOUT.plusSeconds(1)
            assertEquals(1, loadWorker(stand, log).runLoadStep(tenant).processed)
        } finally {
            offset = previous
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
        val worker = loadWorker(stand, log, rejectBeforeClaim = true)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { worker.runLoadStep(tenant) }.code)
        assertEquals(initial, instances(tenant).single())
        assertLoadHadNoEffect(tenant)
        assertEquals(stand.digest, rejectedLoads(tenant).single().ruleApproval?.digest)
    }

    private fun loadWorker(stand: RuleStand, audit: AuditWriter, rejectBeforeClaim: Boolean = false): ProcessKernel {
        val catalog = app.rules as CatalogView
        val unavailable = object : CatalogView by catalog {
            override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? =
                throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        }
        return ProcessKernel(
            app.unitOfWork, app.tenants, PostgresRecordStore(), if (rejectBeforeClaim) unavailable else catalog,
            ProcessStepEvaluation(RuleStands(unavailable, AssignmentGate.DECLARATIONS), PostgresObjectStore()),
            listOf(app.access.assign, app.access.end), ProcessStepAudit(audit), clock,
            ledger = DefaultCommandLedger(PostgresCommandStore(), clock), counters = PostgresCounterStore(),
            eventTypes = AssignmentGate.DECLARATIONS.eventTypes,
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
