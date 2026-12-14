package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RecalculationRunnerClaimTest {
    private val tenant = TenantId("rechnen-a")

    /**
     * Die Übernahme schreibt höchstens zwei fällige Aufträge vor der Verarbeitung fest. Ein Auftrag in der Zukunft
     * behält seinen Anfangszustand. Versuch, Lease-Version und Frist stammen aus der Übernahme.
     *
     * @spec SPEC-004 b) und j)
     * @spec SPEC-510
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
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-004 j)
     */
    @Test
    fun `Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab`() {
        val fixture = RecalculationWorkFixture(tenant)
        val stand = fixture.publish(tenant)
        val jobs = (1L..3L).map { fixture.enqueue(tenant, it, stand) }
        val runner = fixture.runner(2)
        val scope = WorkScope.Tenant(tenant)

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
        assertEquals(emptyList<java.util.UUID>(), fixture.world.events())
    }

    /**
     * Ein Sammelaufruf verarbeitet dieselbe Objektkennung getrennt je aktivem Mandant. Aufträge gesperrter und zur
     * Löschung vorgemerkter Mandanten bleiben unverändert. Ein Einzelaufruf für einen nicht vorhandenen oder
     * gelöschten Mandanten scheitert, ebenso ungebundene Arbeit und der Installationsgeltungsraum.
     *
     * @spec SPEC-486 Nr. 1 und 3
     * @spec SPEC-301 Nr. 6 a)
     */
    @Test
    fun `Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen`() {
        val other = TenantId("rechnen-b")
        val suspended = TenantId("rechnen-c")
        val pending = TenantId("rechnen-d")
        val deleted = TenantId("rechnen-e")
        val missing = TenantId("rechnen-f")
        val fixture = RecalculationWorkFixture(tenant, other, suspended, pending, deleted)
        val original = listOf(tenant, other, suspended, pending).associateWith {
            fixture.enqueue(it, 1, fixture.publish(it))
        }
        fixture.world.memoryUnitOfWork.execute(TransactionScope.Installation) { tx ->
            val start = fixture.now
            val lock = listOf(TenantLock(start))
            val states = mapOf(suspended to TenantState.SUSPENDED, pending to TenantState.DELETION_PENDING,
                deleted to TenantState.DELETED)
            states.forEach { (id, state) ->
                val before = checkNotNull(fixture.world.tenants.find(tx, id, LockMode.EXCLUSIVE))
                val changed = before.copy(
                    state = state, version = 2, since = start, locks = lock,
                    deletionDueAt = start.takeIf { state == TenantState.DELETION_PENDING }?.plusSeconds(86_400),
                )
                check(fixture.world.tenants.update(tx, changed, 1))
            }
        }
        val runner = fixture.runner(2)

        assertEquals(WorkResult(2, false), runner.runDue(BackgroundWork.RECALCULATION, WorkScope.AllTenants))
        for (active in listOf(tenant, other)) {
            val completed = fixture.jobs(active).single()
            assertEquals(active, completed.tenantId)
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
