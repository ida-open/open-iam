package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

internal class RecalculationRunnerClaimTest {
    private val tenant = TenantId("rechnen-a")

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

        assertEquals(WorkResult(1, true), runner.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(listOf(
            exhausted.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null),
            second.copy(status = RecalculationStatus.COMPLETED, attempts = 1, leaseVersion = 1),
            remaining,
        ), fixture.jobs(tenant))
        assertEquals(WorkResult(1, false), runner.runDue(BackgroundWork.RECALCULATION, scope))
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
