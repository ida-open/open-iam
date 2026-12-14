package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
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
