package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import java.util.UUID
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

internal class RecalculationRunnerClaimTest {
    private val tenant = TenantId("rechnen-a")

    /** @spec SPEC-486 Nr. 1 b) Die gescheiterte Prüfung der letzten Lease schreibt den Auftrag nicht fort. */
    @Test
    fun `ein fremder Code der letzten Prüfung lässt den Auftrag und die übrigen Mandanten zu`() {
        val other = TenantId("rechnen-b")
        val fixture = RecalculationWorkFixture(tenant, other)
        val first = fixture.enqueue(tenant, 1, fixture.publish(tenant))
        val exhausted = first.copy(
            status = RecalculationStatus.IN_PROGRESS,
            attempts = RecalculationRunner.MAX_RECALC_ATTEMPTS,
            leaseUntil = fixture.now,
            leaseVersion = RecalculationRunner.MAX_RECALC_ATTEMPTS.toLong(),
        )
        fixture.inTenant(tenant) { tx ->
            assertTrue(fixture.world.jobs.update(tx, tenant, exhausted, first.leaseVersion))
        }
        fixture.enqueue(other, 2, fixture.publish(other))
        val runner = fixture.runner(2, rights = { _, id ->
            if (id == tenant) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
            RecalculationRights(null, emptyMap())
        })
        val failure = assertThrows<BlfException> { runner.runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(listOf(exhausted), fixture.jobs(tenant))
        assertEquals(RecalculationStatus.COMPLETED, fixture.jobs(other).single().status)
    }

    /**
     * @spec SPEC-004 j) Wiederholung ohne Wirkung, Vermerk bei Policygrenze und reguläres Ende im Commit
     * @spec SPEC-386 Nr. 9 a) (3) Auftrags- und Auditwirkung der Policygrenze
     * @spec SPEC-402 Nr. 7 c) (2) Urheber der geschuldeten Wirkung je Ergebnisposition
     */
    @Test
    fun recordsCalculationCausesWithTheRequiredMarkerAndCompletion() {
        val fixture = RecalculationWorkFixture(tenant)
        val world = fixture.world
        val job = fixture.enqueue(tenant, 1, fixture.publish(tenant), inputName = "Bea")
        val position = StandKey.Position(job.typeId, job.objectId, "display")
        val store = MemoryStandCauseStore()
        fun read() = fixture.inTenant(tenant) { tx -> store.read(tx, tenant, position, null) }
        var verdict: RightsCheck = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())
        val guard = guardReturning { verdict }
        val model = ModelRecalculationRights(ModelStand("neutral", "1", 1), mapOf(job.typeId to setOf("display")))
        val runner = fixture.runner(1, rights = { _, _ -> RecalculationRights(model, emptyMap()) }, guard = guard)
        val scope = WorkScope.Tenant(tenant)
        val original = world.versions(tenant, job.objectId)
        val auditBefore = world.state.audit
        val initialCauses = read()
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(original, world.versions(tenant, job.objectId))
        assertEquals(auditBefore, world.state.audit)
        assertTrue(world.state.blocks.isEmpty())
        assertEquals(initialCauses, read())
        assertEquals(0, fixture.jobs(tenant).single().attempts)

        fixture.advanceTo(fixture.jobs(tenant).single().nextRunAt)
        verdict = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList())
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        val marked = world.versions(tenant, job.objectId).last()
        assertEquals(4L, marked.version)
        assertEquals(UndeterminedValue, marked.properties["display"])
        assertEquals(TypedValue.Text("Ada"), world.state.blocks.single().baseline)
        assertEquals(ErrorCode.POLICY_LIMIT_EXCEEDED.name, world.state.audit.last().reasonCode)
        val expected = CauseSet.of(initialCauses.origins + job.causes.origins, initialCauses.actors + job.causes.actors)
        assertEquals(expected, read())
        assertEquals(RecalculationStatus.PENDING, fixture.jobs(tenant).single().status)
        assertEquals(0, fixture.jobs(tenant).single().attempts)

        val restoredBy = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://example.invalid", "editor")))
        fixture.inTenant(tenant) { tx ->
            val restored = marked.copy(version = 5, properties = marked.properties + ("name" to TypedValue.Text("Ada")))
            assertTrue(world.objects.update(tx, tenant, restored, 4, emptyMap(), mapOf("name" to restored.properties["name"]),
                mapOf("name" to restoredBy)))
        }
        fixture.advanceTo(fixture.jobs(tenant).single().nextRunAt)
        verdict = RightsCheck.Allow(setOf(0), emptyList())
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        val result = world.versions(tenant, job.objectId).last()
        assertEquals(6L, result.version)
        assertEquals(TypedValue.Text("Ada"), result.properties["display"])
        assertTrue(world.state.blocks.isEmpty())
        assertEquals(RecalculationStatus.COMPLETED, fixture.jobs(tenant).single().status)
        assertEquals(CauseSet.of(expected.origins + restoredBy.origins, expected.actors + restoredBy.actors), read())
    }

    /**
     * @spec SPEC-123 Ausgewertete Regeln c) unveränderter Vermerk ohne Anwendung des Modells
     * @spec SPEC-004 j) Eine gehaltene Ausgabeposition behält ihren Träger bei Abschluss weiterer Ausgaben
     * @spec SPEC-386 Nr. 9 a) (3) Abschluss mit fortbestehendem Vermerk und REJECTED-Audit
     */
    @Test
    fun keepsAnUnchangedMarkerWhileAnotherResultIsWritten() {
        val fixture = RecalculationWorkFixture(tenant)
        val world = fixture.world
        val mixed = fixture.publishMixed(tenant)
        val basis = fixture.publishBasis(tenant)
        val job = fixture.enqueue(tenant, 1, mixed, inputName = "Bea", previousCalculatedValues = mapOf(
            "basis" to TypedValue.Text("Bea"), "other" to TypedValue.Text("alt"),
        ))
        var verdict: RightsCheck = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList())
        val guard = guardReturning { verdict }
        val model = ModelRecalculationRights(ModelStand("neutral", "1", 1),
            mapOf(job.typeId to setOf("display", "basis")))
        val runner = fixture.runner(1, rights = { _, _ -> RecalculationRights(model, emptyMap()) }, guard = guard)
        val scope = WorkScope.Tenant(tenant)
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        val pending = fixture.jobs(tenant).single()
        val marked = world.versions(tenant, job.objectId).last()
        assertEquals(UndeterminedValue, marked.properties["display"])
        assertEquals(TypedValue.Text("Ada"), world.state.blocks.single().baseline)
        val store = MemoryStandCauseStore()
        val display = StandKey.Position(job.typeId, job.objectId, "display")
        val initialDisplay = fixture.inTenant(tenant) { tx -> store.read(tx, tenant, display, null) }

        fixture.advanceTo(fixture.now.plusSeconds(1))
        val inputCause = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://example.invalid", "editor")))
        val updated = marked.copy(version = marked.version + 1, properties = marked.properties +
            ("name" to TypedValue.Text("Cora")))
        val source = job.copy(jobId = UUID(1, 2), ruleVersion = RuleVersion(basis.packageId, basis.version),
            causeVersion = updated.version, causes = inputCause, nextRunAt = fixture.now)
        fixture.inTenant(tenant) { tx ->
            assertTrue(world.objects.update(tx, tenant, updated, marked.version, emptyMap(),
                mapOf("name" to updated.properties["name"]), mapOf("name" to inputCause)))
            world.jobs.insert(tx, tenant, source)
        }
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        val before = world.versions(tenant, job.objectId).last()
        assertEquals(UndeterminedValue, before.properties["basis"])
        val retained = world.state.blocks.single { it.key.attributeId == "display" }
        fixture.advanceTo(pending.nextRunAt)
        verdict = RightsCheck.Allow(setOf(0), emptyList())
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        val after = world.versions(tenant, job.objectId).last()
        assertEquals(before.version + 1, after.version)
        assertEquals(UndeterminedValue, after.properties["display"])
        assertEquals(TypedValue.Text("Cora"), after.properties["other"])
        assertEquals(retained, world.state.blocks.single { it.key.attributeId == "display" })
        assertEquals(RecalculationStatus.COMPLETED, fixture.jobs(tenant).single { it.jobId == job.jobId }.status)
        val audit = world.state.audit.single { it.objectRef.version == after.version }
        assertEquals("REJECTED", audit.outcome)
        val rules = listOf(AuditEvaluation("mixed", "1", matchedRuleIds = listOf("display", "other")))
        assertEquals(rules, audit.evaluations)
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, audit.reasonCode)
        fixture.inTenant(tenant) { tx ->
            assertEquals(initialDisplay, store.read(tx, tenant, display, null))
            val expected = CauseSet.of(fixtureOperationCauses.origins + job.causes.origins + inputCause.origins,
                job.causes.actors + inputCause.actors)
            assertEquals(expected, store.read(tx, tenant, StandKey.Position(job.typeId, job.objectId, "other"), null))
        }
        verdict = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())
        assertUnchangedFollowUp(fixture, runner, job, rules)
    }

    private fun guardReturning(verdict: () -> RightsCheck) = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId) = object : RightsChangeHandle {}
        override fun check(tx: Transaction, handle: RightsChangeHandle, change: RightsChange,
            actors: List<ActorRecord>,
        ): RightsCheck = verdict()
    }

    /** Der Folgeauftrag findet beide Werte unverändert und hält denselben Vermerk. */
    private fun assertUnchangedFollowUp(
        fixture: RecalculationWorkFixture, runner: RecalculationRunner, job: RecalculationJob,
        rules: List<AuditEvaluation>,
    ) {
        val world = fixture.world
        val after = world.versions(tenant, job.objectId).last()
        val retained = world.state.blocks.single { it.key.attributeId == "display" }
        val count = world.state.audit.size
        fixture.inTenant(tenant) { tx ->
            world.jobs.insert(tx, tenant, job.copy(jobId = UUID(1, 3), causeVersion = after.version,
                nextRunAt = fixture.now))
        }
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(tenant)))
        assertEquals(after, world.versions(tenant, job.objectId).last())
        assertEquals(retained, world.state.blocks.single { it.key.attributeId == "display" })
        val unchanged = world.state.audit.drop(count).single()
        assertEquals("REJECTED", unchanged.outcome)
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED.name, unchanged.reasonCode)
        assertEquals(rules, unchanged.evaluations)
    }

    /**
     * Die Übernahme schreibt höchstens zwei fällige Aufträge vor der Verarbeitung fest. Ein Auftrag mit späterem Retry
     * behält Versuch und Lease-Version. Versuch, Lease-Version und Frist stammen aus der Übernahme.
     *
     * @spec SPEC-004 b) und j) zur Übernahme fälliger Aufträge
     * @spec SPEC-510 konfigurierte Höchstzahl der Übernahme
     */
    @Test
    fun `Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest`() {
        for (numberDue in 0..3) {
            val fixture = RecalculationWorkFixture(tenant)
            val stand = fixture.publish(tenant)
            val due = (1L..numberDue.toLong()).map { fixture.enqueue(tenant, it, stand) }
            val future = fixture.enqueue(tenant, 4L, stand, fixture.now.plusNanos(1_000))
            val claimed = checkNotNull(fixture.runner(2).claim(tenant))

            val expected = due.take(2).map { job ->
                job.copy(
                    status = RecalculationStatus.IN_PROGRESS,
                    attempts = 1,
                    leaseVersion = 1,
                    leaseUntil = fixture.now.plus(RecalculationWorkFixture.LEASE),
                )
            }
            assertEquals(expected, claimed, "fällige Aufträge: $numberDue")
            assertEquals(expected + due.drop(2) + future, fixture.jobs(tenant))
        }
    }

    /**
     * Drei fällige Aufträge teilen sich in eine volle Gruppe mit Rest und eine Teilgruppe. Bei unveränderten Werten
     * beendet die Verarbeitung jeden Auftrag, ohne das Objekt erneut zu schreiben.
     *
     * @spec SPEC-486 Nr. 1 Gruppen mit und ohne Rest
     * @spec SPEC-004 j) Abschluss bei gleicher Berechnung ohne Objektschreiben
     */
    @Test
    fun `Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab`() {
        val fixture = RecalculationWorkFixture(tenant)
        val stand = fixture.publish(tenant)
        val jobs = (1L..3L).map { fixture.enqueue(tenant, it, stand) }
        val runner = fixture.runner(2)
        val scope = WorkScope.Tenant(tenant)
        val histories = jobs.associate { it.objectId to fixture.world.versions(tenant, it.objectId) }
        val outbox = fixture.world.events()

        assertEquals(WorkResult(2, true), runner.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(
            listOf(RecalculationStatus.COMPLETED, RecalculationStatus.COMPLETED, RecalculationStatus.PENDING),
            fixture.jobs(tenant).map { it.status },
        )
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(WorkResult(0, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(
            jobs.map { it.copy(status = RecalculationStatus.COMPLETED, attempts = 1, leaseVersion = 1) },
            fixture.jobs(tenant),
        )
        fixture.inTenant(tenant) { tx ->
            for (job in jobs) {
                val before = histories.getValue(job.objectId)
                assertEquals(listOf(1L, 2L, 3L), before.map { it.version })
                assertEquals(before.last(), fixture.world.objects.find(tx, tenant, job.typeId, job.objectId, false))
                assertEquals(before, fixture.world.versions(tenant, job.objectId))
                val expected = CauseSet.of(fixtureOperationCauses.origins + job.causes.origins, job.causes.actors)
                assertEquals(expected, MemoryStandCauseStore().read(tx, tenant,
                    StandKey.Position(job.typeId, job.objectId, "display"), null))
            }
        }
        assertEquals(outbox, fixture.world.events())
    }

    /** @spec SPEC-486 Nr. 1 volle letzte Gruppe ohne weiteren bearbeitbaren Auftrag im Geltungsraum */
    @Test
    fun `Volle letzte Gruppe meldet keinen Rest trotz spaeterer und fremder Arbeit`() {
        val other = TenantId("rechnen-b")
        val fixture = RecalculationWorkFixture(tenant, other)
        val stand = fixture.publish(tenant)
        val leased = fixture.enqueue(tenant, 1, stand)
        val held = checkNotNull(fixture.runner(1).claim(tenant)).single()
        val due = (2L..3L).map { fixture.enqueue(tenant, it, stand) }
        val future = fixture.enqueue(tenant, 4, stand, fixture.now.plusNanos(1))
        val foreign = fixture.enqueue(other, 5, fixture.publish(other))

        assertEquals(leased.jobId, held.jobId)
        assertEquals(WorkResult(2, false), fixture.runner(2).runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(tenant)))
        assertEquals(listOf(held) + due.map {
            it.copy(status = RecalculationStatus.COMPLETED, attempts = 1, leaseVersion = 1)
        } + future, fixture.jobs(tenant))
        assertEquals(listOf(foreign), fixture.jobs(other))
    }

    /** @spec SPEC-486 Nr. 1 fälliger Rest nach einer Gruppe mit einer erschöpften Lease */
    @Test
    fun `Uebersprungener Kandidat verkuerzt die Gruppe und der dritte Auftrag bleibt faellig`() {
        val fixture = RecalculationWorkFixture(tenant)
        val stand = fixture.publish(tenant)
        val first = fixture.enqueue(tenant, 1, stand)
        val exhausted = first.copy(
            status = RecalculationStatus.IN_PROGRESS,
            attempts = RecalculationRunner.MAX_RECALC_ATTEMPTS,
            leaseUntil = fixture.now,
            leaseVersion = RecalculationRunner.MAX_RECALC_ATTEMPTS.toLong(),
        )
        fixture.inTenant(tenant) { tx ->
            assertTrue(fixture.world.jobs.update(tx, tenant, exhausted, first.leaseVersion))
        }
        val second = fixture.enqueue(tenant, 2, stand)
        val remaining = fixture.enqueue(tenant, 3, stand)
        val runner = fixture.runner(2)
        val scope = WorkScope.Tenant(tenant)

        assertEquals(WorkResult(0, true), runner.runDue(BackgroundWork.RECALCULATION, scope))
        val closed = exhausted.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null)
        assertEquals(listOf(closed, second, remaining), fixture.jobs(tenant))
        assertEquals(WorkResult(2, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(listOf(closed) + listOf(second, remaining).map {
            it.copy(status = RecalculationStatus.COMPLETED, attempts = 1, leaseVersion = 1)
        }, fixture.jobs(tenant))
    }

    /** @spec SPEC-486 Nr. 1 a) Rest eines aktiven Mandanten zählt im Sammelergebnis */
    @Test
    fun `Sammelaufruf meldet Rest des ersten aktiven Mandanten`() {
        val other = TenantId("rechnen-b")
        val fixture = RecalculationWorkFixture(tenant, other)
        val stand = fixture.publish(tenant)
        (1L..3L).forEach { fixture.enqueue(tenant, it, stand) }
        fixture.enqueue(other, 4, fixture.publish(other))
        val runner = fixture.runner(2)

        assertEquals(WorkResult(3, true), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants))
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants))
    }

    /** @spec SPEC-486 Nr. 1 ein Auftrag wird bei gleichzeitigen Aufrufen einmal bearbeitet */
    @Test
    @Timeout(10)
    fun `Zwei gleichzeitige Aufrufe verarbeiten den einzigen Auftrag einmal`() {
        val fixture = RecalculationWorkFixture(tenant)
        val due = fixture.enqueue(tenant, 1, fixture.publish(tenant))
        val runner = fixture.runner(2)
        val ready = CyclicBarrier(2)

        val results = Executors.newFixedThreadPool(2).use { pool ->
            (1..2).map {
                pool.submit<WorkResult> {
                    ready.await()
                    runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(tenant))
                }
            }.map { it.get() }
        }

        assertEquals(setOf(WorkResult(1, false), WorkResult(0, false)), results.toSet())
        assertEquals(due.copy(status = RecalculationStatus.COMPLETED, attempts = 1, leaseVersion = 1),
            fixture.jobs(tenant).single())
    }

    /**
     * Ein Sammelaufruf verarbeitet die getrennten Aufträge der aktiven Mandanten. Aufträge gesperrter und zur
     * Löschung vorgemerkter Mandanten bleiben unverändert. Ein Einzelaufruf für einen nicht vorhandenen oder
     * gelöschten Mandanten scheitert, ebenso ungebundene Arbeit und der Installationsgeltungsraum.
     *
     * @spec SPEC-486 Nr. 1 a) und Nr. 3 Geltungsraum, ruhende Arbeit und Fehlercodes
     * @spec SPEC-301 Nr. 6 a)
     */
    @Test
    fun `Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen`() {
        val other = TenantId("rechnen-b")
        val suspended = TenantId("rechnen-c")
        val pending = TenantId("rechnen-d")
        val deleted = TenantId("rechnen-e")
        val missing = TenantId("rechnen-f")
        val fixture = RecalculationWorkFixture(tenant, other, suspended, pending)
        val original = listOf(tenant, other, suspended, pending).mapIndexed { index, id ->
            id to fixture.enqueue(id, index + 1L, fixture.publish(id))
        }.toMap()
        fixture.restTenant(suspended, TenantState.SUSPENDED)
        fixture.restTenant(pending, TenantState.DELETION_PENDING)
        fixture.deletedTenant(deleted)
        val runner = fixture.runner(2)

        assertEquals(WorkResult(2, false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants))
        for (active in listOf(tenant, other)) {
            val completed = fixture.jobs(active).single()
            assertEquals(active, completed.tenantId)
            assertEquals(original.getValue(active).objectId, completed.objectId)
            assertEquals(RecalculationStatus.COMPLETED, completed.status)
        }
        for (resting in listOf(suspended, pending)) {
            assertEquals(WorkResult(0, false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(resting)))
            assertEquals(original.getValue(resting), fixture.jobs(resting).single())
        }
        for (gone in listOf(deleted, missing)) {
            val failure = assertThrows<BlfException> { runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(gone)) }
            assertEquals(ErrorCode.TENANT_UNKNOWN, failure.code)
        }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
            runner.runDue(BackgroundWork.RECALCULATION, WorkScope.Installation)
        }.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
            runner.runDue(BackgroundWork.RULE_ACTIVATION, WorkScope.Tenant(tenant))
        }.code)
    }
}
