package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Duration
import java.util.Properties
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
class RegelpaketeDurchstichTest {
    /** @spec REG-E2E-007 Ein Ziel gehört genau einem Paket und der Gesamtgraph bleibt zyklenfrei */
    @Test
    fun `zweiter Schreiber und gegenseitige Abhaengigkeit scheitern bei Aktivierung`(@TempDir work: Path) {
        val url = probeDatabase("calculation_conflicts", work)
        AusdruckFixture(url, "duplicate-output").use { fixture ->
            fixture.install("left", calculate("first", attr("amount")))
            val right = fixture.submit("right", calculate("first", attr("other")))
            val error = assertThrows<BlfException> { fixture.activate(right) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, error.code)
            assertEquals(listOf("left"), fixture.active())
        }
        AusdruckFixture(url, "cycle").use { fixture ->
            fixture.install("left", calculate("first", attr("second")))
            val right = fixture.submit("right", calculate("second", attr("first")))
            val error = assertThrows<BlfException> { fixture.activate(right) }
            assertEquals(ErrorCode.RULE_CYCLE_DETECTED, error.code)
            assertEquals(listOf("left"), fixture.active())
        }
    }

    /** @spec REG-E2E-007 Zwei Replikate prüfen den gemeinsamen Graphen unter der Aktivierungssperre */
    @Test
    fun `von zwei konkurrierenden Aktivierungen gewinnt genau eine`(@TempDir work: Path) {
        val url = probeDatabase("calculation_race", work)
        AusdruckFixture(url, "cycle-race").use { fixture ->
            val left = fixture.submit("left", calculate("first", attr("second")))
            val right = fixture.submit("right", calculate("second", attr("first")))
            probeApp(url).use { replica ->
                Executors.newVirtualThreadPerTaskExecutor().use { pool ->
                    val holder = PostgresUnitOfWork {
                        val properties = Properties().apply { setProperty("ApplicationName", fixture.tenant.value) }
                        DriverManager.getConnection(url, properties)
                    }
                    val pending = holder.execute(fixture.scope) { tx ->
                        PostgresCounterStore().lock(tx, fixture.tenant, CounterKey.Rights, CounterMode.EXCLUSIVE, null)
                        val futures = listOf(left to fixture.app, right to replica).map { (stand, instance) ->
                            pool.submit(Callable { attempt(fixture, stand, instance) })
                        }
                        awaitBoth(fixture)
                        futures
                    }
                    val results = pending.map { it.get(15, TimeUnit.SECONDS) }
                    val winner = results.single { it.second == null }.first
                    assertEquals(ErrorCode.RULE_CYCLE_DETECTED, results.single { it.first != winner }.second)
                    assertEquals(listOf(winner), fixture.active())
                }
            }
        }
    }

    private fun attempt(fixture: AusdruckFixture, stand: RuleStand, instance: Basiskomposition) = try {
        fixture.activate(stand, instance).packageId to null
    } catch (error: BlfException) {
        stand.packageId to error.code
    }

    private fun awaitBoth(fixture: AusdruckFixture) {
        val sql = """SELECT count(DISTINCT w.pid) FROM pg_locks w JOIN pg_locks h
            USING (database, classid, objid, objsubid, locktype)
            WHERE w.locktype = 'advisory' AND NOT w.granted AND h.granted AND h.mode = 'ExclusiveLock'
            AND h.database = (SELECT oid FROM pg_database WHERE datname = current_database())
            AND h.pid IN (SELECT pid FROM pg_stat_activity WHERE application_name = ?)"""
        val deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos()
        while (fixture.rows(sql) { it.getInt(1) }.single() != 2) {
            check(System.nanoTime() < deadline) { "Die Aktivierungen warten nicht beide am Rechtezähler" }
            Thread.sleep(10)
        }
    }

    /** @spec REG-E2E-007 Auswertung beider Validierungen und getrennte Aufträge mit eigener Herkunft */
    @Test
    fun `eine Aenderung traegt beide Auswertungen und jedes Rueckschreiben sein Paket`(@TempDir work: Path) {
        val url = probeDatabase("calculation_audit", work)
        AusdruckFixture(url, "two-packages").use { fixture ->
            fixture.install("right", calculate("second", attr("other")), validateInput(call("eq", attr("other"), integer(-1))))
            fixture.install("left", calculate("first", attr("amount")), validateInput(call("eq", attr("amount"), integer(-1))))
            val before = mapOf("amount" to TypedValue.Integer(1), "other" to TypedValue.Integer(2))
            val id = fixture.create(before)
            processBoth(fixture)
            val version = fixture.read(id).version
            val change = mapOf("amount" to TypedValue.Integer(3), "other" to TypedValue.Integer(4))
            fixture.app.commands.update(fixture.context, ObjectUpdate("change", PROBE_TYPE, id, version, change))
            processBoth(fixture)
            val stored = fixture.read(id)
            assertEquals(version + 3, stored.version)
            assertEquals(change["amount"], stored.properties["first"])
            assertEquals(change["other"], stored.properties["second"])
            val audit = fixture.rows(
                """SELECT rule_package_id, ARRAY(SELECT item ->> 'packageId'
                   FROM jsonb_array_elements(payload::jsonb -> 'evaluations') AS item)
                   FROM blf_audit WHERE tenant_id = ? AND action = 'OBJECT_UPDATE' AND object_version > $version
                   ORDER BY sequence""",
            ) { row -> row.getString(1) to (row.getArray(2).array as Array<*>).toList() }
            assertEquals(null to listOf("left", "right"), audit.first())
            assertEquals(listOf("left", "right"), audit.drop(1).map { it.first }.sortedBy { it })
        }
    }

    private fun processBoth(fixture: AusdruckFixture) {
        val jobs = fixture.claim()
        assertEquals(listOf("left", "right"), jobs.map { it.ruleVersion.packageId }.sorted())
        jobs.forEach { assertEquals(JobOutcome.COMPLETED, fixture.app.recalculation.process(it)) }
    }
}
