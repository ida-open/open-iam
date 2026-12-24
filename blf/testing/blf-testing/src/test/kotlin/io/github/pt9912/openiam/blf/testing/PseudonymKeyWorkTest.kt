package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Fälligkeit, Geltungsraum und Fehler des Abgleichs über `runDue`, im Speicher ([AbgleichWelt]), Uhr gesteuert. */
class PseudonymKeyWorkTest {
    private val welt = AbgleichWelt()
    private val a = TenantId("work-a").also(welt::tenant)
    private val sicht = GestellteSicht().apply { keys = listOf(key("k-1")) }

    /**
     * Fällig ist der Abgleich beim ersten Aufruf und wieder nach 60 s, eine Nanosekunde davor nicht; ein bearbeiteter
     * zählt als eine Einheit, ein nicht fälliger als keine. Steht die Uhr vor dem letzten Abgleich, ist er fällig.
     *
     * @spec SPEC-236 Nr. 4
     * @spec SPEC-486 Nr. 1
     * @spec SPEC-495 Standardwert 60 s
     */
    @Test
    fun `der Abgleich ist beim ersten Aufruf und im Abstand fällig`() {
        val work = welt.work(sicht)
        val start = welt.now
        assertEquals(WorkResult(1, false), work.runTenant(a))
        sicht.keys = listOf(key("k-1"), key("k-2"))
        welt.now = start.plusSeconds(60).minusNanos(1)
        assertEquals(WorkResult(0, false), work.runTenant(a))
        assertEquals(listOf("k-1"), welt.recorded(a).map { it.keyId })
        welt.now = start.plusSeconds(60)
        assertEquals(WorkResult(1, false), work.runTenant(a))
        assertEquals(listOf("k-1", "k-2"), welt.recorded(a).map { it.keyId })
        welt.now = start
        assertEquals(WorkResult(1, false), work.runTenant(a))
    }

    /**
     * Ein gebundener Abstand ersetzt den Standardwert.
     *
     * @spec SPEC-236 Nr. 4
     */
    @Test
    fun `der gebundene Abstand bestimmt die Fälligkeit`() {
        val work = welt.work(sicht, interval = Duration.ofSeconds(1))
        assertEquals(WorkResult(1, false), work.runTenant(a))
        welt.now = welt.now.plusMillis(999)
        assertEquals(WorkResult(0, false), work.runTenant(a))
        welt.now = welt.now.plusMillis(1)
        assertEquals(WorkResult(1, false), work.runTenant(a))
    }

    /**
     * `ALL_TENANTS` gleicht jeden offenen Mandanten in seiner eigenen Transaktion ab, auch gesperrte und vorgemerkte,
     * lässt den im Löschlauf und den gelöschten aus und ist danach für keinen fällig.
     *
     * @spec SPEC-486 Nr. 1 a)
     * @spec SPEC-236 Nr. 4 a)
     */
    @Test
    fun `alle Mandanten gleicht der Aufruf je einmal ab`() {
        val suspended = TenantId("work-b").also { welt.tenant(it, TenantState.SUSPENDED) }
        val pending = TenantId("work-c").also { welt.tenant(it, TenantState.DELETION_PENDING) }
        val erasing = TenantId("work-d").also { welt.tenant(it, TenantState.DELETION_PENDING, Instant.EPOCH) }
        val deleted = TenantId("work-e").also { welt.tenant(it, TenantState.DELETED, Instant.EPOCH) }
        val scopes = mutableListOf<TransactionScope>()
        val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                scopes += scope
                return welt.welt.unit.execute(scope, work)
            }
        }
        val work = welt.work(sicht, unit = unit)
        assertEquals(WorkResult(3, false), work.runDue(RUN, WorkScope.AllTenants))
        val open = listOf(a, suspended, pending)
        assertEquals(listOf(TransactionScope.Installation) + open.map { TransactionScope.Tenant(it) }, scopes)
        for (tenant in open) assertEquals(listOf("k-1" to "INTRODUCED"), welt.events(tenant), tenant.value)
        for (tenant in listOf(erasing, deleted)) assertEquals(emptyList<PseudonymKeyRecord>(), welt.recorded(tenant))
        assertEquals(WorkResult(0, false), work.runDue(RUN, WorkScope.AllTenants))
    }

    /**
     * Fällt die Datenhaltung eines Mandanten aus, bearbeitet der Aufruf die übrigen und endet mit
     * `PERSISTENCE_UNAVAILABLE`. Der ausgefallene bleibt fällig, die übrigen nicht.
     *
     * @spec SPEC-486 Nr. 1 b)
     */
    @Test
    fun `der Ausfall eines Mandanten hält die übrigen nicht auf, und sein Abgleich bleibt fällig`() {
        val b = TenantId("work-b").also(welt::tenant)
        var failing: TenantId? = a
        val unit = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                if (scope == failing?.let(TransactionScope::Tenant)) {
                    throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
                }
                return welt.welt.unit.execute(scope, work)
            }
        }
        val work = welt.work(sicht, unit = unit)
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) { work.runDue(RUN, WorkScope.AllTenants) }
        assertEquals(emptyList<PseudonymKeyRecord>(), welt.recorded(a))
        assertEquals(listOf("k-1" to "INTRODUCED"), welt.events(b))
        failing = null
        assertEquals(WorkResult(1, false), work.runDue(RUN, WorkScope.AllTenants))
        assertEquals(listOf("k-1" to "INTRODUCED"), welt.events(a))
    }

    /**
     * Verliert der Abgleich den Vergleich am zweiten Schlüssel, bleibt seine Transaktion ohne Wirkung, und die
     * Wiederholung erfasst jede Änderung einmal.
     *
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `ein verlorener Vergleich schreibt nichts, und die Wiederholung erfasst je Änderung einmal`() {
        sicht.keys = listOf(key("k-1"), key("k-2"))
        var inserts = 0
        val losing = object : RecordStore by welt.welt.records {
            override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean =
                ++inserts != 2 && welt.welt.records.insertIfAbsent(tx, tenantId, table, record)
        }
        assertEquals(WorkResult(1, false), welt.work(sicht, records = losing).runTenant(a))
        assertEquals(4, inserts)
        assertEquals(listOf(1L, 1L), welt.recorded(a).map { it.version })
        assertEquals(listOf("k-1" to "INTRODUCED", "k-2" to "INTRODUCED"), welt.events(a))
    }

    /**
     * Vor `READY` ist es `NOT_INITIALIZED`, eine fremde Arbeit und der Geltungsraum der Installation
     * `SCHEMA_VALIDATION_FAILED`, ein unbekannter und ein gelöschter Mandant `TENANT_UNKNOWN`. Keiner der Aufrufe
     * erfasst etwas.
     *
     * @spec SPEC-486 Nr. 3
     */
    @Test
    fun `Fehler des Ports`() {
        val deleted = TenantId("work-deleted").also { welt.tenant(it, TenantState.DELETED, Instant.EPOCH) }
        val work = welt.work(sicht)
        assertCode(ErrorCode.TENANT_UNKNOWN) { work.runTenant(deleted) }
        assertCode(ErrorCode.TENANT_UNKNOWN) { work.runTenant(TenantId("work-unknown")) }
        assertCode(ErrorCode.SCHEMA_VALIDATION_FAILED) { work.runDue(RUN, WorkScope.Installation) }
        for (foreign in BackgroundWork.entries - RUN) {
            assertCode(ErrorCode.SCHEMA_VALIDATION_FAILED) { work.runDue(foreign, WorkScope.Tenant(a)) }
        }
        welt.ready = false
        assertCode(ErrorCode.NOT_INITIALIZED) { work.runTenant(a) }
        assertEquals(emptyList<PseudonymKeyRecord>(), welt.recorded(a))
    }

    private fun assertCode(code: ErrorCode, call: () -> Unit) =
        assertEquals(code, assertThrows<BlfException> { call() }.code)

    private fun PseudonymKeyWork.runTenant(tenantId: TenantId) = runDue(RUN, WorkScope.Tenant(tenantId))

    private fun key(keyId: String) = PseudonymKeyState(keyId, KeyPurpose.MAC, 256, Instant.EPOCH)

    private companion object {
        val RUN = BackgroundWork.PSEUDONYMIZATION_RUN
    }
}
