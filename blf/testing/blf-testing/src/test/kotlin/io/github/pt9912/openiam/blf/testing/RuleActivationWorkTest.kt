package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RuleActivationWorkTest {
    private val tenant = TenantId("aktivierung-a")
    private val other = TenantId("aktivierung-b")
    private val scope = WorkScope.Tenant(tenant)
    private val fixture = RecalculationWorkFixture(tenant, other)
    private val world = fixture.world
    private val published = mutableMapOf<Triple<TenantId, String, Long>, RuleStand>()

    private fun worker(
        initialized: Boolean = true,
        groupSize: Int = 2,
        load: (Transaction, TenantId, String, Long) -> RuleStand? = ::readStand,
    ) = RuleActivationWork(
        world.memoryUnitOfWork, world.tenants, world.jobs, world.objects, load, fixture.clock, world.counters,
        { initialized }, world.audit, groupSize,
    )

    private fun readStand(tx: Transaction, tenantId: TenantId, packageId: String, sequence: Long): RuleStand? {
        check(tx.scope == TransactionScope.Tenant(tenantId))
        return published[Triple(tenantId, packageId, sequence)]
    }

    /** Der Eingang hält einen veröffentlichten Stand und seinen festgeschriebenen Aktivierungsauftrag. */
    private fun activate(tenantId: TenantId = tenant, version: String = "1"): Pair<RuleStand, ActivationJob> {
        val stand = fixture.publish(tenantId, version)
        published[Triple(tenantId, stand.packageId, stand.sequence)] = stand
        val causes = CauseSet.of(setOf(CauseOrigin.ACTIVATION), setOf(
            ActorRecord("https://idp.example", "author-$version"),
            ActorRecord("https://idp.example", "approver-$version"),
            ActorRecord("https://idp.example", "activator-$version"),
        ))
        val pending = ActivationJob(tenantId, stand.packageId, stand.sequence, TYPE, causes, null, false, 1)
        fixture.inTenant(tenantId) { tx -> world.jobs.insertActivation(tx, tenantId, pending) }
        return stand to pending
    }

    private fun open(tenantId: TenantId = tenant) =
        fixture.inTenant(tenantId) { tx -> world.jobs.openActivations(tx, tenantId) }

    /**
     * Die erste Gruppe erhält den Cursor ihres letzten Objekts. Der nächste Worker setzt dahinter fort; der fremde
     * Typ und der fremde Mandant erhalten bei diesem Aufruf keine Aufgabe. Jedes Ergebnis trägt den Aktivierungsstand.
     *
     * @spec LH-FA-03.a Nr. 4
     * @spec SPEC-004 i) und k)
     * @spec SPEC-402 Nr. 2
     */
    @Test
    fun `Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort`() {
        val (stand, activation) = activate()
        activate(other)
        val third = fixture.storeObject(tenant, 3)
        val first = fixture.storeObject(tenant, 1)
        val second = fixture.storeObject(tenant, 2)
        fixture.storeObject(tenant, 4, type = "team")
        fixture.storeObject(other, 1)

        assertEquals(WorkResult(2, true), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertEquals(setOf(first, second), fixture.jobs(tenant).map { it.objectId }.toSet())
        assertEquals(listOf(activation.copy(cursor = second, version = 2)), open())
        assertEquals(WorkResult(1, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertTrue(open().isEmpty())
        assertEquals(WorkResult(0, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        val jobs = fixture.jobs(tenant)
        assertEquals(3, jobs.size)
        assertEquals(setOf(first, second, third), jobs.map { it.objectId }.toSet())
        for (job in jobs) {
            assertEquals(tenant, job.tenantId)
            assertEquals(TYPE, job.typeId)
            assertEquals(RuleVersion(stand.packageId, stand.version), job.ruleVersion)
            assertEquals(RecalculationCause.Activation(stand.packageId), job.cause)
            assertEquals(stand.sequence, job.causeVersion)
            assertEquals(activation.causes, job.causes)
            assertEquals(RecalculationStatus.PENDING, job.status)
            assertEquals(fixture.now, job.nextRunAt)
            assertEquals(0, job.attempts)
            assertEquals(0L, job.leaseVersion)
            assertEquals(null, job.leaseUntil)
        }
        assertTrue(fixture.jobs(other).isEmpty())
        assertEquals(1, open(other).size)
    }

    /**
     * Bei einer vollen letzten Gruppe endet der Auftrag mit der Anlage der letzten Aufgabe. Ein weiterer offener
     * Auftrag eines späteren Stands ist getrennt bearbeitbar. Ein Auftrag ohne Objekte endet ebenfalls.
     *
     * @spec LH-FA-03.a Nr. 4
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `Volle letzte Gruppen und getrennte Staende enden am richtigen Rand`() {
        val (earlier, _) = activate()
        fixture.storeObject(tenant, 1)
        fixture.storeObject(tenant, 2)
        assertEquals(WorkResult(2, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertTrue(open().isEmpty())

        val (later, _) = activate(version = "2")
        val (latest, _) = activate(version = "3")
        assertEquals(2, open().size)
        assertEquals(WorkResult(2, true), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertEquals(1, open().size)
        assertEquals(WorkResult(2, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertTrue(open().isEmpty())
        val byStand = fixture.jobs(tenant).groupBy { it.ruleVersion.version }
        assertEquals(
            mapOf(earlier.version to earlier.sequence, later.version to later.sequence, latest.version to latest.sequence),
            byStand.mapValues { (_, jobs) -> jobs.map { it.causeVersion }.distinct().single() },
        )
        assertTrue(byStand.values.all { jobs -> jobs.map { it.objectId }.toSet() == setOf(UUID(0, 1), UUID(0, 2)) })
        activate(other)
        assertEquals(WorkResult(0, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(other)))
        assertTrue(open(other).isEmpty())
    }

    /**
     * Die Referenz des Aktivierungsauftrags bindet Paket und Sequenz. Ein fehlender oder falsch zugeordneter Stand
     * lässt den Auftrag und die Objektwarteschlange unverändert.
     *
     * @spec LH-FA-03.a Nr. 4
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `Aktivierungsarbeit materialisiert keinen fehlenden oder fremden Stand`() {
        val (stand, activation) = activate()
        fixture.storeObject(tenant, 1)
        for (unavailable in listOf(null, stand.copy(packageId = "anderes-paket"), stand.copy(sequence = stand.sequence + 1))) {
            val failing = worker(load = { _, _, _, _ -> unavailable })
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
                failing.runDue(BackgroundWork.RULE_ACTIVATION, scope)
            }.code)
            assertEquals(listOf(activation), open())
            assertTrue(fixture.jobs(tenant).isEmpty())
        }
    }

    /**
     * Ein abgewiesener Ladevorgang hinterlässt die Aufträge des Mandanten unverändert und liefert ein Ladeaudit.
     * Der Sammelaufruf verarbeitet den anderen Mandanten und meldet anschließend den Ausfall.
     *
     * @spec LH-FA-14.a
     * @spec SPEC-041 i)
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `Ladeabweisung haelt den Auftrag an und die anderen Mandanten arbeiten weiter`() {
        val (stand, activation) = activate()
        activate(other)
        fixture.storeObject(tenant, 1)
        val otherId = fixture.storeObject(other, 1)
        val failing = worker(load = { tx, tenantId, packageId, sequence ->
            if (tenantId == tenant) throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            readStand(tx, tenantId, packageId, sequence)
        })

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            failing.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.AllTenants)
        }.code)
        assertEquals(listOf(activation), open())
        assertTrue(fixture.jobs(tenant).isEmpty())
        assertEquals(otherId, fixture.jobs(other).single().objectId)
        assertTrue(open(other).isEmpty())
        val event = world.state.audit.single()
        assertEquals(tenant, event.tenantId)
        assertEquals(Actor("system", "catalog"), event.actor)
        assertEquals("RULE_PACKAGE_CHANGE", event.action)
        assertEquals("REJECTED", event.outcome)
        assertEquals("RULE_PACKAGE_INTEGRITY_FAILED", event.reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, stand.version, stand.digest), event.ruleApproval)
    }

    /**
     * Der Lebenszyklus sperrt einen Aufruf vor der Initialisierung vor der Arbeits- und Scope-Auswahl. Nach Initialisierung
     * bleiben Aufträge bei gesperrtem oder zur Löschung vorgemerktem Mandanten stehen.
     *
     * @spec SPEC-428 Nr. 2 a)
     * @spec SPEC-486 Nr. 3
     * @spec SPEC-301 Nr. 6 a)
     * @spec SPEC-420
     */
    @Test
    fun `Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant`() {
        val (_, activation) = activate()
        fixture.storeObject(tenant, 1)
        assertFailure(ErrorCode.NOT_INITIALIZED, worker(initialized = false), BackgroundWork.CLEANUP, WorkScope.Installation)
        assertFailure(ErrorCode.SCHEMA_VALIDATION_FAILED, worker(), BackgroundWork.CLEANUP, scope)
        assertFailure(ErrorCode.SCHEMA_VALIDATION_FAILED, worker(), BackgroundWork.RULE_ACTIVATION, WorkScope.Installation)
        val deleted = TenantId("geloescht")
        fixture.inTenant(deleted) { tx ->
            world.tenants.insert(tx, Tenant(deleted, TenantState.DELETED, 4, fixture.now))
        }
        for (gone in listOf(TenantId("unbekannt"), deleted)) {
            assertFailure(ErrorCode.TENANT_UNKNOWN, worker(), BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(gone))
        }
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, assertThrows<BlfException> { worker(groupSize = 0) }.code)
        assertEquals(WorkResult(0, false), worker(groupSize = 1).runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(other)))

        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            fixture.inTenant(tenant) { tx ->
                val before = checkNotNull(world.tenants.find(tx, tenant, LockMode.EXCLUSIVE))
                val change = before.copy(
                    state = state, version = before.version + 1, since = fixture.now,
                    locks = listOf(TenantLock(fixture.now)),
                    deletionDueAt = fixture.now.plusSeconds(86_400).takeIf { state == TenantState.DELETION_PENDING },
                )
                check(world.tenants.update(tx, change, before.version))
            }
            assertEquals(WorkResult(0, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
            assertEquals(listOf(activation), open())
            assertTrue(fixture.jobs(tenant).isEmpty())
        }
    }

    private fun assertFailure(expected: ErrorCode, worker: RuleActivationWork, work: BackgroundWork, scope: WorkScope) {
        assertEquals(expected, assertThrows<BlfException> { worker.runDue(work, scope) }.code)
    }

    private companion object {
        const val TYPE = RecalculationWorkFixture.TYPE
    }
}
