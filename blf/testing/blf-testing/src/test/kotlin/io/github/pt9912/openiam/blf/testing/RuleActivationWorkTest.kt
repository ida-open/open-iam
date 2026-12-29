package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RuleActivationWorkTest {
    private val tenant = TenantId("aktivierung-a")
    private val other = TenantId("aktivierung-b")
    private val scope = WorkScope.Tenant(tenant)
    private val fixture = RecalculationWorkFixture(tenant, other)
    private val world = fixture.world
    private val verifiedStands = mutableMapOf<Triple<TenantId, String, Long>, RuleStand>()

    private fun worker(
        initialized: Boolean = true,
        groupSize: Int = 2,
        load: (Transaction, TenantId, String, Long) -> RuleStand? = ::readStand,
        objects: ObjectStoreReads = world.objects,
        jobs: RecalculationStore = world.jobs,
        checks: TenantFailureChecks? = null,
        observer: TenantFailureChecks? = checks,
    ) = RuleActivationWork(
        world.memoryUnitOfWork, checks?.failing(world.tenants) ?: world.tenants,
        jobs, objects, load, fixture.clock, world.counters,
        { initialized }, world.audit, groupSize,
        observability = observer,
    )

    private fun readStand(tx: Transaction, tenantId: TenantId, packageId: String, sequence: Long): RuleStand? {
        check(tx.scope == TransactionScope.Tenant(tenantId))
        return verifiedStands[Triple(tenantId, packageId, sequence)]
    }

    /** @spec SPEC-486 Nr. 1 b) und c) Ein Auftrag bleibt offen, der nachfolgende ist verarbeitet. */
    @Test
    fun `Ausnahme ohne Code hält nur die betroffene Aktivierung an`() {
        fixture.storeObject(tenant, 1)
        fixture.storeObject(other, 2)
        val (_, pending) = activate()
        activate(other)
        val checks = TenantFailureChecks(tenant, other)
        val failing = worker(observer = checks, load = { tx, tenantId, packageId, sequence ->
            if (tenantId == tenant) error("ohne Fehlercode")
            readStand(tx, tenantId, packageId, sequence)
        })
        val failure = assertThrows<BlfException> {
            failing.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.AllTenants)
        }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(pending), open())
        assertTrue(open(other).isEmpty())
    }

    /** Der Eingang hält einen veröffentlichten Stand und seinen festgeschriebenen Aktivierungsauftrag. */
    private fun activate(
        tenantId: TenantId = tenant, version: String = "1", displayOperator: String = "trim",
    ): Pair<RuleStand, ActivationJob> {
        val stand = fixture.publish(tenantId, version, displayOperator)
        verifiedStands[Triple(tenantId, stand.packageId, stand.sequence)] = stand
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

    /** @spec SPEC-486 Nr. 1 b) und c) */
    @Test
    fun `RECALCULATION meldet den ausgefallenen Mandanten und erreicht die übrigen`() {
        val checks = TenantFailureChecks(tenant, other)
        checks.exercise(BackgroundWork.RECALCULATION, fixture.runner(1, checks = checks))
    }

    /** @spec SPEC-486 Nr. 1 b) und c) */
    @Test
    fun `RULE_ACTIVATION meldet den ausgefallenen Mandanten und erreicht die übrigen`() {
        val checks = TenantFailureChecks(tenant, other)
        checks.exercise(BackgroundWork.RULE_ACTIVATION, worker(checks = checks))
    }

    /**
     * Die erste Gruppe erhält den Cursor ihres letzten Objekts. Der nächste Worker setzt dahinter fort; der fremde
     * Typ und der fremde Mandant erhalten bei diesem Aufruf keine Aufgabe. Jedes Ergebnis trägt den Aktivierungsstand.
     *
     * @spec LH-FA-03.a Nr. 4
     * @spec SPEC-004 i) und k)
     * @spec SPEC-402 Nr. 3 CauseSet des Aktivierungsauftrags am Objektauftrag
     */
    @Test
    fun `Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort`() {
        val third = fixture.storeObject(tenant, 3)
        val first = fixture.storeObject(tenant, 1)
        val second = fixture.storeObject(tenant, 2)
        fixture.storeObject(tenant, 4, type = "team")
        fixture.storeObject(other, 5)
        val (stand, activation) = activate()
        activate(other)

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
     * Q6: Der Speicher liefert vor dem eigenen Aktivierungsauftrag einen fremden, der an der Reihe wäre. Der Aufruf
     * bearbeitet den eigenen und meldet keinen Rest; der fremde bleibt unberührt, auch wenn er allein steht.
     *
     * @spec SPEC-300 Nr. 5 fremder Aktivierungsauftrag
     */
    @Test
    fun `Ein fremder Aktivierungsauftrag haelt den eigenen nicht auf`() {
        val target = fixture.storeObject(tenant, 1)
        fixture.storeObject(other, 2)
        val (_, activation) = activate()
        activate(other)
        val foreign = activation.copy(tenantId = other, sequence = 0, version = 0)
        val mixed = object : RecalculationStore by world.jobs {
            override fun openActivations(tx: Transaction, tenantId: TenantId) =
                listOf(foreign) + world.jobs.openActivations(tx, tenantId)
        }

        assertEquals(WorkResult(1, false), worker(jobs = mixed).runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertEquals(WorkResult(0, false), worker(jobs = mixed).runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertEquals(listOf(target), fixture.jobs(tenant).map { it.objectId })
        assertTrue(open().isEmpty())
        assertTrue(fixture.jobs(other).isEmpty())
        assertEquals(1L, open(other).single().version)
    }

    /**
     * Bei einer vollen letzten Gruppe endet der Auftrag mit der Anlage der letzten Aufgabe. Ein weiterer offener
     * Auftrag eines späteren Stands ist getrennt bearbeitbar. Ein Auftrag ohne Objekte endet ebenfalls.
     *
     * @spec LH-FA-03.a Nr. 4
     * @spec SPEC-486 Nr. 1 Gruppen mit und ohne offenen Rest
     */
    @Test
    fun `Volle letzte Gruppen und getrennte Staende enden am richtigen Rand`() {
        fixture.storeObject(tenant, 1)
        fixture.storeObject(tenant, 2)
        val (earlier, _) = activate()
        assertEquals(WorkResult(2, false), worker().runDue(BackgroundWork.RULE_ACTIVATION, scope))
        assertTrue(open().isEmpty())

        val (later, _) = activate(version = "2", displayOperator = "lower")
        val (latest, _) = activate(version = "3", displayOperator = "upper")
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
        fixture.storeObject(tenant, 1)
        val (stand, activation) = activate()
        for (unavailable in listOf(null, stand.copy(packageId = "anderes-paket"), stand.copy(sequence = stand.sequence + 1))) {
            val checks = TenantFailureChecks(tenant, other)
            val failing = worker(load = { _, _, _, _ -> unavailable }, observer = checks)
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
                failing.runDue(BackgroundWork.RULE_ACTIVATION, scope)
            }.code)
            checks.activationFailure(tenant, ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
            assertEquals(listOf(activation), open())
            assertTrue(fixture.jobs(tenant).isEmpty())
        }
    }

    /**
     * Ein abgewiesener Ladevorgang hinterlässt die Aufträge des Mandanten unverändert und liefert ein Ladeaudit.
     * Der Sammelaufruf verarbeitet den anderen Mandanten und meldet anschließend den Ausfall.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `Ladeabweisung haelt den Auftrag an und die anderen Mandanten arbeiten weiter`() {
        fixture.storeObject(tenant, 1)
        val otherId = fixture.storeObject(other, 2)
        val (stand, activation) = activate()
        activate(other)
        val checks = TenantFailureChecks(tenant, other)
        val failing = worker(observer = checks, load = { tx, tenantId, packageId, sequence ->
            if (tenantId == tenant) throw RejectedRulePackageLoad(stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            readStand(tx, tenantId, packageId, sequence)
        })

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            failing.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.AllTenants)
        }.code)
        checks.activationFailure(tenant, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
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
     * Wirft das Lesen der Objektgruppe nach dem geprüften Stand eine Abweisung beim Laden, die nicht das Laden des
     * Aktivierungsstands geworfen hat, verlässt sie den Lauf unverändert: kein Ladeaudit, der Aktivierungsauftrag und
     * die Objektaufträge bleiben.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     */
    @Test
    fun `Ladeabweisung eines anderen Vertrags im Lauf ist kein Ladevorgang`() {
        fixture.storeObject(tenant, 1)
        val (_, activation) = activate()
        val foreign = RejectedRulePackageLoad(
            RejectedStand("fremd", "9", "sha256:" + "1".repeat(64)), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
        )
        val failingReads = object : ObjectStoreReads by world.objects {
            override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
                throw foreign
        }

        assertSame(foreign, assertThrows<BlfException> {
            worker(objects = failingReads).runDue(BackgroundWork.RULE_ACTIVATION, scope)
        }.cause)
        assertEquals(listOf(activation), open())
        assertTrue(fixture.jobs(tenant).isEmpty())
        assertTrue(world.state.audit.isEmpty())
    }

    /**
     * R12: Liefert der Speicher eine Objektseite außer der Ordnung oder mit doppelter Kennung, ist sie ein Ausfall; der
     * Aktivierungsauftrag behält seinen Cursor, und es entsteht kein Objektauftrag.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Seite bei der Aktivierung
     */
    @Test
    fun `eine vertragswidrige Objektseite hält die Aktivierungsarbeit an`() {
        fixture.storeObject(tenant, 1)
        fixture.storeObject(tenant, 2)
        val (_, activation) = activate()
        val broken = listOf<(List<ObjectEntry>) -> List<ObjectEntry>>({ it.reversed() }, { listOf(it[0], it[0]) })
        for (answer in broken) {
            val reads = object : ObjectStoreReads by world.objects {
                override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
                    world.objects.page(tx, tenantId, typeId, after, limit).let { if (after == null) answer(it) else it }
            }
            assertFailure(ErrorCode.PERSISTENCE_UNAVAILABLE, worker(objects = reads),
                BackgroundWork.RULE_ACTIVATION, scope)
            assertEquals(listOf(activation), open())
            assertTrue(fixture.jobs(tenant).isEmpty())
        }
    }

    /**
     * Der Lebenszyklus sperrt einen Aufruf vor der Initialisierung vor der Arbeits- und Scope-Auswahl. Nach Initialisierung
     * bleiben Aufträge bei gesperrtem oder zur Löschung vorgemerktem Mandanten stehen.
     *
     * @spec SPEC-428 Nr. 2 a)
     * @spec SPEC-486 Nr. 3
     * @spec SPEC-301 Nr. 6 a)
     * @spec SPEC-420 Mindestgrenze der Aktivierungsgruppe
     */
    @Test
    fun `Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant`() {
        fixture.storeObject(tenant, 1)
        val (_, activation) = activate()
        assertFailure(ErrorCode.NOT_INITIALIZED, worker(initialized = false), BackgroundWork.CLEANUP, WorkScope.Installation)
        assertFailure(ErrorCode.SCHEMA_VALIDATION_FAILED, worker(), BackgroundWork.CLEANUP, scope)
        assertFailure(ErrorCode.SCHEMA_VALIDATION_FAILED, worker(), BackgroundWork.RULE_ACTIVATION, WorkScope.Installation)
        val deleted = TenantId("geloescht")
        fixture.deletedTenant(deleted)
        for (gone in listOf(TenantId("unbekannt"), deleted)) {
            assertFailure(ErrorCode.TENANT_UNKNOWN, worker(), BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(gone))
        }
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, assertThrows<BlfException> { worker(groupSize = 0) }.code)
        assertEquals(WorkResult(0, false), worker(groupSize = 1).runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(other)))

        val states = mapOf(TenantState.SUSPENDED to fixture.now.minusSeconds(1), TenantState.DELETION_PENDING to fixture.now)
        for ((state, since) in states) {
            fixture.restTenant(tenant, state, since)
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
