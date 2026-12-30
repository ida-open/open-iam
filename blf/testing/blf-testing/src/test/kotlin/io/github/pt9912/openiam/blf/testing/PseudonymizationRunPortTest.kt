package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultPseudonymizationRuns
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PseudonymizationRunPortTest {
    /**
     * @spec SPEC-484 Nr. 4
     * @spec SPEC-443 Nr. 4
     * @spec SPEC-442 Nr. 1 und 3
     */
    @Test
    fun `nach Rechteentzug schreibt auch die Wiederholung ihre Abweisung in eigener Transaktion`() {
        val fixture = RunFixture()
        val tenant = TenantId("first")
        val user = fixture.principal(tenant, "operator", setOf("pseudonymization.run.resume"))
        val run = PseudonymizationRunScenarios.run(1, PseudonymizationRunStatus.QUARANTINED)
        fixture.seed(tenant, run)
        val port = fixture.subject().port
        port.resume(user, run.runId, "restart")
        val revoked = user.copy(permissions = emptySet())
        for (command in listOf("restart", "other")) {
            val denied = assertThrows<BlfException> { port.resume(revoked, run.runId, command) }
            assertEquals(ErrorCode.ACCESS_DENIED, denied.code)
        }
        assertEquals(listOf("RESUMED", "REJECTED", "REJECTED"), fixture.events.map { it.outcome })
        fixture.failure = true
        val error = assertThrows<BlfException> { port.resume(revoked, run.runId, "restart") }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, error.code)
    }

    /**
     * @spec SPEC-484 Nr. 3
     * @spec SPEC-241 Nr. 2
     */
    @Test
    fun `die Sicht trägt den arteigenen Schlüssel und die Seiten folgen den vorzeichenlosen Bytes`() {
        val fixture = RunFixture()
        val tenant = TenantId("first")
        val user = fixture.principal(tenant, "operator", setOf("pseudonymization.run.read"))
        val port = fixture.subject().port
        assertTrue(port.list(user, null, 1000).items.isEmpty())
        val purge = PseudonymizationRunScenarios.run(1, PseudonymizationRunStatus.RUNNING).copy(
            kind = PseudonymizationRunKind.PURGE_KEY_FORMS, sealKeyId = null, destroyedKeyId = "mac-1", total = null,
        )
        val vault = purge.copy(
            runId = UUID(Long.MIN_VALUE, 0), kind = PseudonymizationRunKind.REKEY_VAULT, sealKeyId = "vault-1",
            destroyedKeyId = null, total = 90, unreadable = 5,
        )
        fixture.seed(tenant, vault)
        fixture.seed(tenant, purge)
        assertEquals(purge, port.read(user, purge.runId))
        assertEquals(vault, port.read(user, vault.runId))
        val first = port.list(user, null, 1)
        assertEquals(listOf(purge), first.items)
        assertEquals(listOf(vault), port.list(user, checkNotNull(first.nextCursor), 1).items)
    }

    /**
     * @spec SPEC-484 Nr. 3 und 4
     * @spec SPEC-241 Nr. 2 a), e)
     * @spec PSEUDO-E2E-009 Teil Sicht vor der ersten Gruppe
     */
    @Test
    fun `vor der ersten Gruppe und nach Wiederaufnahme bleibt die Gesamtzahl des Tresorlaufs offen`() {
        val fixture = RunFixture()
        val tenant = TenantId("first")
        val rights = setOf("pseudonymization.run.read", "pseudonymization.run.resume")
        val user = fixture.principal(tenant, "operator", rights)
        val port = fixture.subject().port
        val pending = PseudonymizationRunScenarios.run(1, PseudonymizationRunStatus.PENDING).copy(
            processed = 0, total = null,
        )
        val held = PseudonymizationRunScenarios.run(2, PseudonymizationRunStatus.QUARANTINED).copy(
            processed = 0, total = null,
        )
        fixture.seed(tenant, pending)
        fixture.seed(tenant, held)
        assertEquals(pending, port.read(user, pending.runId))
        assertEquals(held, port.read(user, held.runId))
        assertEquals(8L, fixture.attempts(tenant, held.runId))
        fixture.advance(Duration.ofHours(1))
        port.resume(user, held.runId, "restart")
        val resumed = held.copy(status = PseudonymizationRunStatus.PENDING)
        assertEquals(resumed, port.read(user, held.runId))
        assertEquals(listOf(pending, resumed), port.list(user, null, null).items)
        assertEquals(0L, fixture.attempts(tenant, held.runId))
    }

    /** @spec SPEC-484 Nr. 3 bis 6, Nr. 8 */
    @Test
    fun `Port aus dem Kern besteht die Vertragsszenarien mit Datensätzen und Ledger`() {
        coreRunReport.assertPassed()
    }

    /** @spec SPEC-484 Nr. 3, 5 und 6 */
    @Test
    fun `ein fremder oder veränderter Cursor gibt keine Seite frei`() {
        val fixture = RunFixture()
        val tenant = TenantId("first")
        val user = fixture.principal(tenant, "operator", setOf("pseudonymization.run.read"))
        val other = user.copy(tenantId = "second")
        fixture.seed(TenantId("second"), PseudonymizationRunScenarios.run(3, PseudonymizationRunStatus.PENDING))
        fixture.seed(tenant, PseudonymizationRunScenarios.run(1, PseudonymizationRunStatus.PENDING))
        fixture.seed(tenant, PseudonymizationRunScenarios.run(2, PseudonymizationRunStatus.COMPLETED))
        val port = fixture.subject().port
        val after = checkNotNull(port.list(user, null, 1).nextCursor)
        for ((caller, cursor) in listOf(other to after, user to (after + "0"))) {
            val error = assertThrows<BlfException> { port.list(caller, cursor, 1) }
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, error.code)
        }
    }
}

internal val coreRunReport by lazy { PseudonymizationRunScenarios.run("core") { RunFixture().subject() } }

private class RunFixture : PseudonymizationRunFixture {
    private var ready = true
    private var now = Instant.parse("2030-01-01T00:00:00Z")
    private val clock = Clock { now }
    private val world = SatzWelt(clock = clock)
    private val tenants = mutableSetOf<TenantId>()
    private val states = mutableMapOf<TenantId, TenantState>()
    private val permissions = PermissionAuthorization(tenants)
    private val step = object : AuthorizationStep by permissions {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            authorization = tx
            val caller = permissions.resolve(tx, context, lock)
            when (states[caller.tenantId]) {
                TenantState.DELETED -> throw BlfException(ErrorCode.TENANT_UNKNOWN)
                TenantState.SUSPENDED, TenantState.DELETION_PENDING -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
                else -> return caller
            }
        }
    }

    override val commandIdRetention: Duration = Duration.ofDays(7)

    private var authorization: Transaction? = null
    private var shared: Transaction? = null
    private val counters = object : CounterStore by world.counters {
        override fun lock(
            tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
        ): Long {
            if (counter == CounterKey.Rights && mode == CounterMode.SHARED) shared = tx
            return world.counters.lock(tx, tenantId, counter, mode, expected)
        }
    }

    var failure = false
    val events = mutableListOf<AuditEventDraft>()
    private val writer = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            if (events.any { it.outcome == "REJECTED" }) {
                assertNotSame(authorization, tx)
                assertSame(shared, tx)
            }
            if (failure) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            world.writer.append(tx, scope, events)
            this@RunFixture.events.addAll(events)
        }
    }

    fun subject() = PseudonymizationRunSubject(
        DefaultPseudonymizationRuns(
            world.unit, step, counters, writer, clock,
            DefaultCommandLedger(MemoryCommandStore(null), clock), world.records, { ready }, CorrelationIdForm("128"),
        ), this,
    )

    override fun seed(tenantId: TenantId, run: PseudonymizationRunView) {
        register(tenantId)
        val attempts = if (run.status == PseudonymizationRunStatus.PENDING && run.processed == 0L) 0L else 8L
        val fields = mapOf(
            "run_id" to RecordValue.Uuid(run.runId), "kind" to TypedValue.Text(run.kind.name),
            "type_id" to TypedValue.Text(run.typeId), "attribute_id" to TypedValue.Text(run.attributeId),
            "seal_key_id" to run.sealKeyId?.let(TypedValue::Text), "status" to TypedValue.Text(run.status.name),
            "processed" to TypedValue.Integer(run.processed), "total" to run.total?.let(TypedValue::Integer),
            "destroyed_key_id" to run.destroyedKeyId?.let(TypedValue::Text),
            "unreadable" to run.unreadable?.let(TypedValue::Integer),
            "started_at" to RecordValue.DateTime(run.startedAt), "next_run_at" to RecordValue.DateTime(now),
            "attempts" to TypedValue.Integer(attempts), "lease_version" to TypedValue.Integer(attempts),
            "causes" to TypedValue.Text("{}"),
        )
        world.unit.execute(TransactionScope.Tenant(tenantId)) {
            world.records.insert(it, tenantId, "blf_pseudonymization_run", Record(fields))
        }
    }

    fun attempts(tenantId: TenantId, runId: UUID): Long = world.unit.execute(TransactionScope.Tenant(tenantId)) {
        val row = checkNotNull(world.records.get(
            it, tenantId, "blf_pseudonymization_run", listOf(RecordValue.Uuid(runId)), LockMode.NONE,
        ))
        (row.fields.getValue("attempts") as TypedValue.Integer).value
    }

    override fun principal(
        tenantId: TenantId, principalId: String, permissions: Set<String>, issuer: String,
    ): SecurityContext {
        register(tenantId)
        return SecurityContext(principalId, "USER", issuer, tenantId.value, null, permissions, Instant.EPOCH, "corr")
    }

    private fun register(id: TenantId) {
        if (tenants.add(id)) world.tenant(id)
    }

    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    override fun advance(by: Duration) {
        now = now.plus(by)
    }

    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        states[tenantId] = state
    }
}
