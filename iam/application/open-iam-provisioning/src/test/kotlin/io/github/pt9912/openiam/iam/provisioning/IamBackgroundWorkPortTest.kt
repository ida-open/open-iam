package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.HaltedWork
import io.github.pt9912.openiam.blf.model.WorkFailure
import io.github.pt9912.openiam.iam.api.TargetObject
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Contract-Szenarien des Driving Ports `IamBackgroundWorkPort` für die Arbeit von `open-iam-provisioning`: Bereich
 * `TENANT` und `ALL_TENANTS` mit einem gesperrten, einem in Löschung und einem gelöschten Mandanten, ein Mandant mit
 * Ausfall, zwei Aufrufe derselben Arbeit, `INSTALLATION` und jede Arbeit eines anderen IAM-Moduls. Die vier eigenen
 * Arbeiten von `open-iam-provisioning`, die noch niemand baut, hält kein Fall fest (Träger `wave-005-iam`). Ein Auftrag,
 * den ein Lauf berührt, verlässt `PENDING`; ein Auftrag im ruhenden Mandanten bleibt dort. Die Aufträge der Mandanten
 * ohne Bindung enden ohne Zielwirkung `RETRYABLE`; die Fälle zählen, wessen Auftrag der Aufruf anfasst.
 */
class IamBackgroundWorkPortTest : ProvisioningFixture() {

    /** @spec SPEC-486 Nr. 1 b) Weder Ursache noch Ausnahmetext stehen im Log des Adapters. */
    @Test
    fun `der Worker behält die Ursache und meldet allein Arbeit und Code`() {
        val log = RecordingLogger()
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE, "intern").apply {
            initCause(IllegalStateException("geheim"))
        }
        val port = IamBackgroundWorkPort { _, _ -> throw failure }
        val worker = ProvisioningWorker(port, log = log)
        assertEquals(0, worker.runOnce())
        assertSame(failure, worker.lastFailure.get())
        val entry = log.entries.single()
        assertEquals("operation=PROVISIONING_ORDER code=PERSISTENCE_UNAVAILABLE", entry.message)
        assertEquals(null, entry.thrown)
    }

    private val active = TenantId("t-2")
    private val suspended = TenantId("t-3")
    private val deleted = TenantId("t-4")
    private val unavailable = TenantId("t-0")
    private val erasing = TenantId("t-5")
    private val broken = TenantId("t-6")
    private val registry = MemoryTenantRegistry(
        Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH),
        Tenant(active, TenantState.ACTIVE, 1, Instant.EPOCH),
        Tenant(suspended, TenantState.SUSPENDED, 1, Instant.EPOCH),
        Tenant(deleted, TenantState.DELETED, 1, Instant.EPOCH),
        Tenant(erasing, TenantState.DELETION_PENDING, 1, Instant.EPOCH),
    )

    private class UnavailableFor(private val inner: UnitOfWork, private val failing: TransactionScope) : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            if (scope == failing) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            return inner.execute(scope, work)
        }
    }

    /** `find` für [tenantId] scheitert mit [failure], die übrigen Aufrufe gehen an [inner]. */
    private class FindFails(
        private val inner: TenantRegistry,
        private val tenantId: TenantId,
        private val failure: RuntimeException,
    ) : TenantRegistry by inner {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) =
            if (tenantId == this.tenantId) throw failure else inner.find(tx, tenantId, lock)
    }

    private fun port(
        groupSize: Int = 10,
        failing: TransactionScope = TransactionScope.Tenant(unavailable),
        tenants: TenantRegistry = registry,
        observability: ObservabilityPort? = null,
    ) = OrderProcessor(
        UnavailableFor(uow, failing), records, objects, relations, listOf(binding), clock, audit, tenants, counters,
        groupSize = groupSize, random = NO_JITTER,
        standCauses = objects.standCauses, observability = observability,
    )

    private class WorkSignals : ObservabilityPort {
        override fun startSpan(span: SpanStart): Span = error("nicht erwartet")
        override fun record(name: String, value: Double, attributes: Map<String, String>) = error("nicht erwartet")
        val gauges = mutableMapOf<String, () -> List<Sample>>()

        override fun gauge(name: String, read: () -> List<Sample>): Registration {
            gauges[name] = read
            return Registration { gauges.remove(name) }
        }
        override fun currentTraceContext(): TraceContext? = null

        val reported = mutableListOf<Map<String, String>>()
        val counted = mutableListOf<Pair<String, Map<String, String>>>()

        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            assertEquals(1L, delta)
            counted += name to attributes
        }

        override fun log(entry: LogEntry) {
            reported += entry.fields
        }
    }

    /** @spec SPEC-531 Nr. 1 Ein fremder Fehler in einem Mandanten lässt spätere Aufträge zu. */
    @Test
    fun `ein Fehler ohne Code in t-0 hält t-2 nicht auf`() {
        registry.insert(installation, Tenant(unavailable, TenantState.ACTIVE, 1, Instant.EPOCH))
        seed(active)
        val log = WorkSignals()
        val failing = FindFails(registry, unavailable, IllegalStateException("geheim"))
        val worker = port(tenants = failing, failing = TransactionScope.Tenant(deleted), observability = log)
        val failure = assertThrows<BlfException> {
            worker.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf("iam.work.tenant.failed" to mapOf("work" to "PROVISIONING_ORDER")), log.counted)
        assertEquals(listOf(mapOf("operation" to "PROVISIONING_ORDER", "tenant_id" to unavailable.value)), log.reported)
        assertTrue(states(active).none { it == OrderState.PENDING })
    }

    /**
     * @spec SPEC-531 Nr. 1
     * @spec SPEC-486 Nr. 1 b) und c)
     */
    @Test
    fun `nur die Ausnahme zwischen zwei Fehlern zählt im IAM Namensraum`() {
        val order = listOf(unavailable, tenant, active).sortedBy { it.value }
        val (a, b, c) = order
        val data = MemoryTenantRegistry(*order.map { Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH) }.toTypedArray())
        for (problem in listOf(LinkageError(), OutOfMemoryError())) {
            val seen = mutableListOf<TenantId>()
            val errors = mapOf(a to problem, b to IllegalStateException(), c to LinkageError())
            val selection = object : TenantRegistry by data {
                override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                    seen += tenantId
                    throw errors.getValue(tenantId)
                }
            }
            val signals = WorkSignals()
            val processor = port(tenants = selection, failing = TransactionScope.Tenant(deleted), observability = signals)
            val work = IamBackgroundWork.PROVISIONING_ORDER
            assertSame(problem, assertThrows<Error> { processor.runDue(work, WorkScope.AllTenants) })
            if (problem is VirtualMachineError) {
                assertEquals(listOf(a), seen)
                assertTrue(signals.counted.isEmpty() && signals.reported.isEmpty())
            } else {
                assertEquals(order, seen)
                assertEquals(listOf("iam.work.tenant.failed" to mapOf("work" to work.name)), signals.counted)
                assertEquals(listOf(mapOf("operation" to work.name, "tenant_id" to b.value)), signals.reported)
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 a) bis d) Keine weitere Gruppe im selben Aufruf. */
    @Test
    fun `der Aufrufer sieht null Aufträge und allein gezählte Fehler erlauben den nächsten Lauf`() {
        for (leased in listOf(false, true)) for (fatal in listOf(true, false)) {
            val signals = WorkSignals()
            val error = if (fatal) OutOfMemoryError("Probe") else LinkageError("Probe")
            error.initCause(IllegalStateException("geheim"))
            val callbacks = mutableListOf<Error>()
            var calls = 0
            val port = IamBackgroundWorkPort { _, _ ->
                when (++calls) {
                    1 -> WorkResult(2, true)
                    2 -> if (leased) WorkFailure.counted<WorkResult> { throw error } else throw error
                    else -> WorkResult(1, false)
                }
            }
            val run = ProvisioningWorker(port)
            run.errors.bind(HaltedWork(), FrameworkLog(signals, clock, "test")) { callbacks += it }
            assertTrue(signals.gauges.isEmpty())
            assertEquals(0, run.runOnce())
            assertEquals(2, calls)
            val next = if (leased && !fatal) 1 else 0
            assertEquals(next, run.runOnce())
            assertEquals(2 + next, calls)
            signals.checkError(leased, error, callbacks)
            run.close()
            assertTrue(signals.gauges.isEmpty())
        }
    }

    private fun WorkSignals.checkError(leased: Boolean, error: Error, callbacks: List<Error>) {
        val fatal = error is VirtualMachineError
        if (fatal) assertSame(error, callbacks.single()) else assertTrue(callbacks.isEmpty())
        val kind = if (fatal) "VIRTUAL_MACHINE_ERROR" else "ERROR"
        val work = "PROVISIONING_ORDER"
        assertEquals(listOf(mapOf("operation" to work, "error" to kind)), reported)
        if (leased || fatal) assertTrue(gauges.isEmpty())
        else {
            assertEquals(setOf("iam.work.halted"), gauges.keys)
            assertEquals(listOf(Sample(1.0, mapOf("work" to work))), gauges.values.single()())
        }
    }

    /** @spec SPEC-486 Nr. 5 c) und d) Ohne Beobachtungsadapter nennt die Zeile keine Fehlerdaten. */
    @Test
    fun `ein Fehler vor der Übernahme hält die Arbeit ohne Adapter an`() {
        val log = RecordingLogger()
        val failure = LinkageError("Probe", IllegalArgumentException("geheim"))
        var calls = 0
        val registry = object : TenantRegistry by this.registry {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                calls++
                throw failure
            }
        }
        val run = ProvisioningWorker(port(tenants = registry), log = log)
        assertEquals(0, run.runOnce())
        assertTrue(calls > 0)
        val before = calls
        assertEquals(0, run.runOnce())
        assertEquals(before, calls)
        val entry = log.entries.single()
        assertEquals("Hintergrundarbeit mit Fehler beendet operation=PROVISIONING_ORDER error=ERROR", entry.message)
        assertEquals(null, entry.thrown)
        run.close()
    }

    /**
     * @spec SPEC-486 Nr. 5 b) und Nr. 5 c)
     * @spec SPEC-119 Nr. 3 a)
     * @spec SPEC-210
     */
    @Test
    fun `der Fehler beim Lesen oder nach dem ersten Schreibaufruf erschöpft nur den eigenen Auftrag`() {
        for (write in listOf(false, true)) IamBackgroundWorkPortTest().exhaust(write)
    }

    private fun exhaust(write: Boolean) {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "viewer")))
        val problem = LinkageError("Probe")
        var errors = 0
        if (write) target.afterWrite = {
            target.users.getValue("u-1").roles.clear()
            errors++
            throw problem
        } else target.onRead = {
            errors++
            throw problem
        }
        val run = ProvisioningWorker(port())
        val signals = WorkSignals()
        run.errors.bind(HaltedWork(), FrameworkLog(signals, clock, "test"))
        for (index in 1..40) {
            val before = errors
            val processed = run.runOnce()
            val order = orders().single()
            if (errors > before) {
                assertEquals(0, processed)
                assertEquals(clock.now + ProvisioningLimits.LEASE, order.leaseUntil)
            }
            if (order.state == OrderState.QUARANTINED) break
            clock.advance(ProvisioningLimits.LEASE.multipliedBy(2))
        }
        assertEquals(OrderState.QUARANTINED, orders().single().state)
        assertEquals(if (write) ProvisioningLimits.MAX_ATTEMPTS else ProvisioningLimits.MAX_READ_RETRIES + 1, errors)
        assertTrue(signals.gauges.isEmpty())
        assertEquals(errors, signals.reported.size)
        run.close()
    }

    private val installation = object : Transaction {
        override val scope = TransactionScope.Installation
    }

    private fun seed(tenantId: TenantId, subject: UUID = UUID.randomUUID()) {
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenantId)
        }
        records.insert(
            tx, tenantId, ProvisioningRecords.PAIR_TABLE,
            ProvisioningRecords.record(TargetPair("kc", subject, "fake", 1, null, 1)),
        )
        val desired = TargetObject(subject, "user", TypedValue.Text("x@example.org"))
        val order = pendingOrder(subject, desired).copy(tenantId = tenantId)
        records.insert(tx, tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
    }

    private fun states(tenantId: TenantId) = records.all(tenantId, ProvisioningRecords.ORDER_TABLE)
        .map { ProvisioningRecords.order(tenantId, it).state }

    /**
     * @spec SPEC-531 Nr. 1
     */
    @Test
    fun `TENANT bearbeitet die fälligen Aufträge dieses Mandanten und keine eines anderen`() {
        seed(tenant)
        seed(active)

        val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant))

        assertEquals(WorkResult(1, more = false), result)
        assertTrue(states(tenant).none { it == OrderState.PENDING })
        assertEquals(listOf(OrderState.PENDING), states(active))
    }

    /**
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-531 Nr. 4
     */
    @Test
    fun `ohne Fälliges ist processed 0`() {
        assertEquals(
            WorkResult(0, more = false),
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant)),
        )
    }

    /**
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-531 Nr. 4
     */
    @Test
    fun `Grenze - unter der Gruppe ist more falsch, über der Gruppe wahr und der Rest bleibt fällig`() {
        seed(tenant)
        assertEquals(
            WorkResult(1, more = false),
            port(groupSize = 2).runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant)),
        )

        repeat(3) { seed(active) }
        assertEquals(
            WorkResult(2, more = true),
            port(groupSize = 2).runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(active)),
        )
        assertEquals(1, states(active).count { it == OrderState.PENDING })
    }

    /**
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `bei genau einer Gruppe Fälligem ist more wahr, der nächste Aufruf bearbeitet nichts und meldet more falsch`() {
        seed(tenant)
        seed(tenant)
        val port = port(groupSize = 2)

        assertEquals(
            WorkResult(2, more = true),
            port.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant)),
        )
        assertEquals(
            WorkResult(0, more = false),
            port.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant)),
        )
    }

    /**
     * @spec SPEC-486 Nr. 3
     * @spec SPEC-531 Nr. 4
     */
    @Test
    fun `ein gesperrter Mandant und einer in Löschung sind kein Fehler, processed ist 0 und der Auftrag bleibt`() {
        listOf(suspended, erasing).forEach { ruhend ->
            seed(ruhend)

            val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(ruhend))

            assertEquals(WorkResult(0, more = false), result, "$ruhend")
            assertEquals(listOf(OrderState.PENDING), states(ruhend), "$ruhend")
        }
    }

    /**
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `ein unbekannter und ein gelöschter Mandant sind TENANT_UNKNOWN`() {
        seed(deleted)

        listOf(TenantId("t-9"), deleted).forEach { unknown ->
            val failure = assertThrows<BlfException> {
                port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(unknown))
            }
            assertEquals(ErrorCode.TENANT_UNKNOWN, failure.code)
        }
        assertEquals(listOf(OrderState.PENDING), states(deleted))
    }

    /**
     * @spec SPEC-486 Nr. 1 a)
     * @spec SPEC-531 Nr. 4
     */
    @Test
    fun `ALL_TENANTS bearbeitet jeden aktiven Mandanten, nicht den gesperrten, nicht den in Löschung, nicht den gelöschten`() {
        listOf(tenant, active, suspended, erasing, deleted).forEach { seed(it) }

        val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)

        assertEquals(WorkResult(2, more = false), result)
        assertTrue(states(tenant).none { it == OrderState.PENDING })
        assertTrue(states(active).none { it == OrderState.PENDING })
        assertEquals(listOf(OrderState.PENDING), states(suspended))
        assertEquals(listOf(OrderState.PENDING), states(erasing))
        assertEquals(listOf(OrderState.PENDING), states(deleted))
    }

    /**
     * @spec SPEC-486 Nr. 1 a)
     * @spec SPEC-531 Nr. 4
     */
    @Test
    fun `ALL_TENANTS vermischt die Daten der Mandanten nicht, more ist wahr, wenn ein Mandant mehr hat`() {
        seed(tenant)
        seed(tenant)
        seed(active)

        val result = port(groupSize = 1).runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)

        assertEquals(WorkResult(2, more = true), result)
        assertEquals(1, states(tenant).count { it == OrderState.PENDING })
        assertEquals(0, states(active).count { it == OrderState.PENDING })
    }

    /**
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `scheitert ein Mandant mit PERSISTENCE_UNAVAILABLE, bearbeitet ALL_TENANTS die übrigen und endet mit diesem Code`() {
        registry.insert(installation, Tenant(unavailable, TenantState.ACTIVE, 1, Instant.EPOCH))
        listOf(unavailable, tenant, active).forEach { seed(it) }

        val failure = assertThrows<BlfException> {
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(OrderState.PENDING), states(unavailable))
        assertTrue(states(tenant).none { it == OrderState.PENDING })
        assertTrue(states(active).none { it == OrderState.PENDING })
    }

    /**
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `scheitert das Lesen der Mandanten, ist ALL_TENANTS PERSISTENCE_UNAVAILABLE`() {
        seed(tenant)

        val failure = assertThrows<BlfException> {
            port(failing = TransactionScope.Installation).runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(OrderState.PENDING), states(tenant))
    }

    @Test
    fun `ALL_TENANTS meldet den anderen Fehlercode des Mandanten und endet mit PERSISTENCE_UNAVAILABLE`() {
        assertSchemaFailure(WorkScope.AllTenants)
    }

    /** @spec SPEC-486 Nr. 1 b) Der Einzelaufruf meldet die Ursache und setzt den Portcode um. */
    @Test
    fun `der Einzelaufruf meldet den Schemafehler und endet mit PERSISTENCE_UNAVAILABLE`() {
        assertSchemaFailure(WorkScope.Tenant(broken))
    }

    private fun assertSchemaFailure(scope: WorkScope) {
        registry.insert(installation, Tenant(broken, TenantState.ACTIVE, 1, Instant.EPOCH))
        val log = WorkSignals()
        val tenants = FindFails(registry, broken, BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED))

        val failure = assertThrows<BlfException> {
            port(tenants = tenants, failing = TransactionScope.Tenant(deleted), observability = log)
                .runDue(IamBackgroundWork.PROVISIONING_ORDER, scope)
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, (failure.cause as BlfException).code)
        val work = IamBackgroundWork.PROVISIONING_ORDER.name
        val code = ErrorCode.SCHEMA_VALIDATION_FAILED.name
        assertEquals(listOf("iam.work.tenant.failed" to mapOf("work" to work, "code" to code)), log.counted)
        val fields = mapOf("operation" to work, "tenant_id" to broken.value, "code" to code)
        assertEquals(listOf(fields), log.reported)
    }

    /**
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-531 Nr. 4
     */
    @Test
    fun `zwei gleichzeitige Aufrufe derselben Arbeit wirken je Auftrag einmal`() {
        assign()
        val port = port()
        var inner: WorkResult? = null
        target.onRead = {
            target.onRead = {}
            inner = port.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant))
        }

        val outer = port.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant))

        assertEquals(WorkResult(1, more = false), outer)
        assertEquals(WorkResult(0, more = false), inner, "der Auftrag trägt die Lease des ersten Aufrufs")
        assertEquals(1, target.users.size)
        assertEquals(2, target.calls.count { it != "read" }, "Anlage und Zuordnung je einmal: ${target.calls}")
        assertEquals(listOf(OrderState.VERIFIED), states(tenant))
    }

    /**
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `ein gelöschter Mandant mit Ausfall lässt ALL_TENANTS nicht scheitern, es öffnet für ihn keine Transaktion`() {
        registry.insert(object : Transaction {
            override val scope = TransactionScope.Installation
        }, Tenant(unavailable, TenantState.DELETED, 1, Instant.EPOCH))
        seed(tenant)

        val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)

        assertEquals(WorkResult(1, more = false), result)
    }

    /**
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `scheitert die Übernahme der Aufträge eines Mandanten, ist TENANT PERSISTENCE_UNAVAILABLE`() {
        val failure = assertThrows<BlfException> {
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(unavailable))
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
    }

    /**
     * @spec SPEC-531 Nr. 3
     */
    @Test
    fun `INSTALLATION ist SCHEMA_VALIDATION_FAILED, ohne dass ein Auftrag berührt wird`() {
        seed(tenant)

        val failure = assertThrows<BlfException> {
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Installation)
        }

        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code)
        assertEquals(listOf(OrderState.PENDING), states(tenant))
    }

    /**
     * @spec SPEC-531 Nr. 3 und Nr. 4
     */
    @Test
    fun `jede Arbeit eines anderen IAM-Moduls ist SCHEMA_VALIDATION_FAILED in jedem Bereich, ohne dass ein Auftrag berührt wird`() {
        seed(tenant)
        val scopes = listOf(WorkScope.Tenant(tenant), WorkScope.AllTenants, WorkScope.Installation)
        val own = setOf(
            IamBackgroundWork.PROVISIONING_ORDER, IamBackgroundWork.TARGET_DERIVATION, IamBackgroundWork.INVENTORY_RUN,
            IamBackgroundWork.DRIFT_CHECK, IamBackgroundWork.EXEMPTION_EXPIRY,
        )

        IamBackgroundWork.entries.filter { it !in own }.forEach { foreign ->
            scopes.forEach { scope ->
                val failure = assertThrows<BlfException>("$foreign $scope") { port().runDue(foreign, scope) }
                assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code, "$foreign $scope")
            }
        }
        assertEquals(listOf(OrderState.PENDING), states(tenant))
    }

    /**
     * @spec SPEC-531
     */
    @Test
    fun `der Port nennt die fünfzehn Arbeiten nach SPEC-531`() {
        assertEquals(15, IamBackgroundWork.entries.size)
        assertEquals(
            setOf(
                "LIFECYCLE_DUE", "TENANT_ERASURE", "PRINCIPAL_LINK_EXPIRY", "SOURCE_RUN", "SOURCE_HOLD_EXPIRY",
                "SOURCE_REPORT_CLEANUP", "ASSIGNMENT_DUE", "ROLE_RECALCULATION", "GOVERNANCE_DUE", "REQUEST_EXECUTION",
                "PROVISIONING_ORDER", "TARGET_DERIVATION", "INVENTORY_RUN", "DRIFT_CHECK", "EXEMPTION_EXPIRY",
            ),
            IamBackgroundWork.entries.map { it.name }.toSet(),
        )
    }
}
