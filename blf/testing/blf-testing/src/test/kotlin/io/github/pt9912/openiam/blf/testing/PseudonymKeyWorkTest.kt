package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyRecord
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Fälligkeit, Geltungsraum und Fehler des Abgleichs über `runDue`, im Speicher ([AbgleichWelt]), Uhr gesteuert. */
class PseudonymKeyWorkTest {
    private val welt = AbgleichWelt()
    private val a = TenantId("work-a").also(welt::tenant)
    private val sicht = GestellteSicht().apply { keys = listOf(key("k-1")) }

    /** @spec SPEC-486 Nr. 1 b) und c) */
    @Test
    fun `PSEUDONYMIZATION_RUN meldet den ausgefallenen Mandanten und erreicht die übrigen`() {
        val b = TenantId("work-b").also(welt::tenant)
        val checks = TenantFailureChecks(a, b)
        checks.exercise(BackgroundWork.PSEUDONYMIZATION_RUN) { welt.work(sicht, checks = checks) }
    }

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
        failing = a
        welt.now = welt.now.plusSeconds(60)
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) { work.runDue(RUN, WorkScope.AllTenants) }
        failing = null
        assertEquals(WorkResult(1, false), work.runDue(RUN, WorkScope.AllTenants))
    }

    /**
     * Geht der Mandant in den Löschlauf, nachdem der Aufruf ihn gelesen hat, erfasst die Transaktion nichts, und der
     * Abgleich zählt nicht als bearbeitet.
     *
     * @spec SPEC-236 Nr. 4 a)
     */
    @Test
    fun `geht der Mandant nach dem Lesen in den Löschlauf, erfasst der Abgleich nichts`() {
        val b = TenantId("work-b").also(welt::tenant)
        val scopes = listOf(a to WorkScope.Tenant(a), b to WorkScope.AllTenants)
        for ((tenantId, scope) in scopes) {
            val erasing = object : PseudonymKeyProvider by sicht {
                override fun keys(tenantId: TenantId): List<PseudonymKeyState> =
                    listOf(key("k-1").copy(destroyedAt = Instant.EPOCH)).also { erase(tenantId) }
            }
            assertEquals(WorkResult(0, false), welt.work(erasing).runDue(RUN, scope), "$scope")
            assertEquals(emptyList<PseudonymKeyRecord>(), welt.recorded(tenantId))
            assertEquals(emptyList<Any>(), welt.events(tenantId))
            assertEquals(emptyList<Any>(), welt.runs(tenantId))
        }
    }

    /**
     * Die Transaktion des Abgleichs sperrt den Rechtezähler geteilt und danach den Mandantensatz geteilt, beide vor dem
     * ersten Zugriff auf den Stand.
     *
     * @spec SPEC-236 Nr. 4 a)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `der Abgleich sperrt den Rechtezähler vor dem Mandantensatz und beide vor dem Stand`() {
        val calls = mutableListOf<String>()
        val counters = object : CounterStore by welt.welt.counters {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long {
                calls += "$counter $mode"
                return welt.welt.counters.lock(tx, tenantId, counter, mode, expected)
            }
        }
        val tenants = object : TenantRegistry by welt.welt.tenants {
            override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
                calls += "Mandant $lock"
                return welt.welt.tenants.find(tx, tenantId, lock)
            }
        }
        val records = object : RecordStore by welt.welt.records {
            override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
                calls += table
                return welt.welt.records.find(tx, tenantId, table, query)
            }
        }
        val work = welt.work(sicht, records = records, tenants = tenants, counters = counters)
        assertEquals(WorkResult(1, false), work.runDue(RUN, WorkScope.AllTenants))
        assertEquals(
            listOf("${CounterKey.Rights} ${CounterMode.SHARED}", "Mandant ${LockMode.SHARED}", "blf_pseudonym_key"),
            calls.take(3),
        )
    }

    /**
     * Läuft ein Abgleich, bearbeitet ein zweiter Aufruf derselben Instanz ihn nicht: weder während des Aufrufs am
     * Provider noch, wenn beide ihn als fällig gelesen haben und der andere eine spätere Uhrzeit trägt. Das gilt beim
     * ersten Abgleich und beim folgenden.
     *
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `ein gleichzeitiger zweiter Aufruf derselben Instanz bearbeitet den Abgleich nicht`() {
        var inKeys: (() -> Unit)? = null
        var inClock: (() -> Unit)? = null
        var read = 0
        val provider = object : PseudonymKeyProvider by sicht {
            override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
                read++
                inKeys?.also { inKeys = null }?.invoke()
                return sicht.keys(tenantId)
            }
        }
        val clock = Clock {
            welt.now.also { inClock?.also { inClock = null }?.invoke() }
        }
        val results = mutableListOf<WorkResult>()
        for (first in listOf(true, false)) {
            val work = welt.work(provider, clock = clock)
            if (!first) work.runTenant(a)
            welt.now = welt.now.plusSeconds(60)
            read = 0
            inKeys = { results += work.runTenant(a) }
            results += work.runTenant(a)
            assertEquals(listOf(WorkResult(0, false), WorkResult(1, false)), results, "beim Provider, erster $first")
            assertEquals(1, read)
            results.clear()

            val racing = welt.work(provider, clock = clock)
            if (!first) racing.runTenant(a)
            welt.now = welt.now.plusSeconds(60)
            read = 0
            inClock = {
                welt.now = welt.now.plusNanos(1)
                results += racing.runTenant(a)
            }
            results += racing.runTenant(a)
            assertEquals(listOf(WorkResult(1, false), WorkResult(0, false)), results, "beide fällig, erster $first")
            assertEquals(1, read)
            results.clear()
        }
    }

    /**
     * Wird der Faden während eines Aufrufs am Provider unterbrochen, bleibt er es, und der Aufruf geht zu keinem
     * weiteren Mandanten; erfasst ist nichts.
     *
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `ein Unterbrechen während des Aufrufs am Provider beendet den Durchgang`() {
        val b = TenantId("work-b").also(welt::tenant)
        val asked = mutableListOf<TenantId>()
        val interrupted = object : PseudonymKeyProvider by sicht {
            override fun keys(tenantId: TenantId): List<PseudonymKeyState> {
                asked += tenantId
                throw InterruptedException()
            }
        }
        try {
            welt.work(interrupted).runDue(RUN, WorkScope.AllTenants)
        } finally {
            assertTrue(Thread.interrupted())
        }
        assertEquals(listOf(a), asked)
        for (tenantId in listOf(a, b)) assertEquals(emptyList<PseudonymKeyRecord>(), welt.recorded(tenantId))
    }

    /**
     * 1 s und 300 s gelten, je eine Nanosekunde daneben, 0 s und 301 s sind `PSEUDONYMIZATION_CONFIGURATION_INVALID`
     * mit dem Namen des Werts; die zuvor gebaute Instanz gleicht danach in ihrem Abstand weiter ab.
     *
     * @spec SPEC-495
     * @spec SPEC-236 Nr. 6
     */
    @Test
    fun `ein Abstand außerhalb von 1 s bis 300 s wird abgewiesen, und die bisherige Konfiguration bleibt`() {
        val former = welt.work(sicht, interval = Duration.ofSeconds(1))
        assertEquals(WorkResult(1, false), former.runTenant(a))
        val low = Duration.ofSeconds(1)
        val high = Duration.ofSeconds(300)
        for (invalid in listOf(Duration.ZERO, low.minusNanos(1), high.plusNanos(1), Duration.ofSeconds(301))) {
            val failure = assertThrows<InitializationFailed>("$invalid") { welt.work(sicht, interval = invalid) }
            assertEquals(ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("PSEUDONYM_KEY_CHECK_INTERVAL", failure.parameter)
        }
        welt.now = welt.now.plus(low)
        assertEquals(WorkResult(1, false), former.runTenant(a))
        val longest = welt.work(sicht, interval = high)
        assertEquals(WorkResult(1, false), longest.runTenant(a))
        welt.now = welt.now.plus(high).minusNanos(1)
        assertEquals(WorkResult(0, false), longest.runTenant(a))
        welt.now = welt.now.plusNanos(1)
        assertEquals(WorkResult(1, false), longest.runTenant(a))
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
     * Verliert der Abgleich den Vergleich an der Siegelzeile, bleibt seine Transaktion ohne Wirkung, und die
     * Wiederholung erfasst Aktivierung, Zeile und Läufe einmal.
     *
     * @spec SPEC-236 Nr. 7 d)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `ein verlorener Vergleich an der Siegelzeile schreibt nichts, und die Wiederholung wechselt sie einmal`() {
        val later = Instant.EPOCH.plusSeconds(1)
        val vault = PseudonymKeyState("vault-1", KeyPurpose.VAULT, 256, Instant.EPOCH)
        sicht.keys = listOf(vault, vault.copy(keyId = "vault-2", validFrom = later))
        sicht.names(KeyPurpose.VAULT, "vault-1")
        welt.reconcile(a, sicht)
        sicht.names(KeyPurpose.VAULT, "vault-2")
        var updates = 0
        val losing = object : RecordStore by welt.welt.records {
            override fun update(
                tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, expected: Record,
                changes: Record,
            ): Boolean = (table != "blf_pseudonym_seal_state" || ++updates != 1) &&
                welt.welt.records.update(tx, tenantId, table, key, expected, changes)
        }
        assertEquals(WorkResult(1, false), welt.work(sicht, records = losing).runTenant(a))
        assertEquals(2, updates)
        assertEquals("vault-2", welt.seal(a)?.keyId)
        assertEquals(listOf(1L, 2L), welt.recorded(a).sortedBy { it.keyId }.map { it.version })
        assertEquals(setOf<Any?>(TypedValue.Text("vault-2")), welt.runs(a).map { it["seal_key_id"] }.toSet())
        assertEquals(2, welt.runs(a).size)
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

    /** Setzt am Mandanten den Beginn des Löschlaufs. */
    private fun erase(tenantId: TenantId) = welt.welt.unit.execute(TransactionScope.Installation) { tx ->
        val tenant = checkNotNull(welt.welt.tenants.find(tx, tenantId, LockMode.EXCLUSIVE))
        val erasing = tenant.copy(
            state = TenantState.DELETION_PENDING, version = tenant.version + 1, erasureStartedAt = welt.now,
        )
        check(welt.welt.tenants.update(tx, erasing, tenant.version))
    }

    private fun assertCode(code: ErrorCode, call: () -> Unit) =
        assertEquals(code, assertThrows<BlfException> { call() }.code)

    private fun PseudonymKeyWork.runTenant(tenantId: TenantId) = runDue(RUN, WorkScope.Tenant(tenantId))

    private fun key(keyId: String) = PseudonymKeyState(keyId, KeyPurpose.MAC, 256, Instant.EPOCH)

    private companion object {
        val RUN = BackgroundWork.PSEUDONYMIZATION_RUN
    }
}
