package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.TargetObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/**
 * Contract-Szenarien des Driving Ports `IamBackgroundWorkPort` für die Arbeit von `open-iam-provisioning`
 * (SPEC-531 Nr. 4, SPEC-486 Nr. 4): Bereich `TENANT` und `ALL_TENANTS` mit einem gesperrten und einem gelöschten
 * Mandanten, ein Mandant mit Ausfall, `INSTALLATION` und jede Arbeit eines anderen Moduls. Ein Auftrag, den ein Lauf
 * berührt, verlässt `PENDING`; ein Auftrag im ruhenden Mandanten bleibt dort. Die Aufträge der Mandanten ohne Bindung
 * enden ohne Zielwirkung `RETRYABLE` (SPEC-357 Nr. 5); die Fälle zählen, wessen Auftrag der Aufruf anfasst.
 */
class IamBackgroundWorkPortTest : ProvisioningFixture() {
    private val active = TenantId("t-2")
    private val suspended = TenantId("t-3")
    private val deleted = TenantId("t-4")
    private val unavailable = TenantId("t-0")
    private val registry = MemoryTenantRegistry(
        Tenant(tenant, TenantState.ACTIVE, 1),
        Tenant(active, TenantState.ACTIVE, 1),
        Tenant(suspended, TenantState.SUSPENDED, 1),
        Tenant(deleted, TenantState.DELETED, 1),
    )

    private class UnavailableFor(private val inner: UnitOfWork, private val tenantId: TenantId) : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            if (scope == TransactionScope.Tenant(tenantId)) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            return inner.execute(scope, work)
        }
    }

    private fun port(groupSize: Int = 10) = OrderProcessor(
        UnavailableFor(uow, unavailable), records, objects, relations, listOf(binding), clock, audit, registry,
        groupSize = groupSize, random = NO_JITTER,
    )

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

    @Test
    fun `TENANT bearbeitet die fälligen Aufträge dieses Mandanten und keine eines anderen`() {
        seed(tenant)
        seed(active)

        val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant))

        assertEquals(WorkResult(1, more = false), result)
        assertTrue(states(tenant).none { it == OrderState.PENDING })
        assertEquals(listOf(OrderState.PENDING), states(active))
    }

    @Test
    fun `ohne Fälliges ist processed 0`() {
        assertEquals(
            WorkResult(0, more = false),
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant)),
        )
    }

    @Test
    fun `Grenze - bei mehr Aufträgen als die Gruppe ist more wahr, bei genau so vielen wie die Gruppe falsch`() {
        seed(tenant)
        seed(tenant)

        assertEquals(
            WorkResult(1, more = true),
            port(groupSize = 1).runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant)),
        )
        assertEquals(1, states(tenant).count { it == OrderState.PENDING })
    }

    @Test
    fun `ein gesperrter Mandant ist kein Fehler, processed ist 0 und der Auftrag bleibt`() {
        seed(suspended)

        val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(suspended))

        assertEquals(WorkResult(0, more = false), result)
        assertEquals(listOf(OrderState.PENDING), states(suspended))
    }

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

    @Test
    fun `ALL_TENANTS bearbeitet jeden aktiven Mandanten, nicht den gesperrten und nicht den gelöschten`() {
        listOf(tenant, active, suspended, deleted).forEach { seed(it) }

        val result = port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)

        assertEquals(WorkResult(2, more = false), result)
        assertTrue(states(tenant).none { it == OrderState.PENDING })
        assertTrue(states(active).none { it == OrderState.PENDING })
        assertEquals(listOf(OrderState.PENDING), states(suspended))
        assertEquals(listOf(OrderState.PENDING), states(deleted))
    }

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

    @Test
    fun `scheitert ein Mandant mit PERSISTENCE_UNAVAILABLE, bearbeitet ALL_TENANTS die übrigen und endet mit diesem Code`() {
        registry.insert(object : Transaction {
            override val scope = TransactionScope.Installation
        }, Tenant(unavailable, TenantState.ACTIVE, 1))
        listOf(unavailable, tenant, active).forEach { seed(it) }

        val failure = assertThrows<BlfException> {
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(OrderState.PENDING), states(unavailable))
        assertTrue(states(tenant).none { it == OrderState.PENDING })
        assertTrue(states(active).none { it == OrderState.PENDING })
    }

    @Test
    fun `scheitert die Übernahme der Aufträge eines Mandanten, ist TENANT PERSISTENCE_UNAVAILABLE`() {
        val failure = assertThrows<BlfException> {
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(unavailable))
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
    }

    @Test
    fun `INSTALLATION ist SCHEMA_VALIDATION_FAILED, ohne dass ein Auftrag berührt wird`() {
        seed(tenant)

        val failure = assertThrows<BlfException> {
            port().runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Installation)
        }

        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code)
        assertEquals(listOf(OrderState.PENDING), states(tenant))
    }

    @Test
    fun `jede andere Arbeit ist SCHEMA_VALIDATION_FAILED in jedem Bereich, ohne dass ein Auftrag berührt wird`() {
        seed(tenant)
        val scopes = listOf(WorkScope.Tenant(tenant), WorkScope.AllTenants, WorkScope.Installation)

        IamBackgroundWork.entries.filter { it != IamBackgroundWork.PROVISIONING_ORDER }.forEach { foreign ->
            scopes.forEach { scope ->
                val failure = assertThrows<BlfException>("$foreign $scope") { port().runDue(foreign, scope) }
                assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code, "$foreign $scope")
            }
        }
        assertEquals(listOf(OrderState.PENDING), states(tenant))
    }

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
