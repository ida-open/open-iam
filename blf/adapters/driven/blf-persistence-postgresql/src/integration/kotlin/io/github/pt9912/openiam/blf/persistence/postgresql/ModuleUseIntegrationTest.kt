package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.Connection
import java.sql.DriverManager
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/** Gegenstelle und Arbeitsverbindungen arbeiten unabhängig von der Sitzung der Bindung. */
@ExtendWith(MitPersistenzUmgebung::class)
class ModuleUseIntegrationTest {
    private lateinit var url: String
    private val supply = { DriverManager.getConnection(url) }
    private val store = PostgresModuleUseStore(supply)
    private val writer = PostgresUnitOfWork(supply)
    private val tool = PostgresUnitOfWork(supply)
    private val installation = TransactionScope.Installation

    @BeforeEach
    fun prepare(umgebung: PersistenzTestumgebung) {
        url = umgebung.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
    }

    /** @spec SPEC-441 Nr. 2 i) U2 Die Schreibsperre endet mit Commit und Rollback auf der Arbeitsverbindung. */
    @Test
    fun `U2 Die Freigabe lässt schon aufgenommene Arbeit geschützt`() {
        for (rollback in listOf(false, true)) {
            val result = runCatching {
                store.bind(setOf(NAME, SECOND)).use { use ->
                    writer.execute(TransactionScope.Tenant(ContractTenants.A)) { tx ->
                        use.protect(tx)
                        use.close()
                        assertFalse(excluded())
                        assertFalse(excluded(SECOND))
                        if (rollback) throw Rollback()
                    }
                }
            }
            if (rollback) assertTrue(result.exceptionOrNull() is Rollback) else result.getOrThrow()
            assertTrue(excluded())
            assertTrue(excluded(SECOND))
        }
    }

    /** @spec SPEC-441 Nr. 2 i) U3, U5, U6 Sitzungsverlust bleibt auch bei verfügbarer Quelle endgültig. */
    @Test
    fun `U3 U5 U6 Die verlorene Sitzung hinterlässt keine Schreibberechtigung`() {
        val sources = mutableListOf<Connection>()
        val adapter = PostgresModuleUseStore { supply().also(sources::add) }
        adapter.bind(setOf(NAME)).use { old ->
            val pid = sources.single().pid()
            supply().use { admin ->
                admin.createStatement().use { sql ->
                    sql.executeQuery("SELECT pg_terminate_backend($pid, 5000)").use {
                        assertTrue(it.next() && it.getBoolean(1))
                    }
                }
            }
            expectLost(old)
            assertEquals(1, sources.size)
            assertTrue(sources.first().isClosed)
            assertTrue(excluded())
            adapter.bind(setOf(NAME)).use { current ->
                expectLost(old)
                writer.execute(installation, current::protect)
                assertFalse(excluded())
                assertEquals(2, sources.size)
            }
        }
    }

    /** @spec SPEC-441 Nr. 2 i) U4 Verlust zwischen Transaktionssperre und Bestätigung. */
    @Test
    fun `U4 Die Arbeit hält die Sperre bereits bei der Bestätigung`() {
        val session = supply()
        val adapter = PostgresModuleUseStore {
            Probe(session) {
                session.close()
                assertFalse(excluded())
                false
            }
        }
        adapter.bind(setOf(NAME)).use(::expectLost)
        assertTrue(excluded())
    }

    /** @spec SPEC-441 Nr. 2 i) U7 Auch der einzige Platz des Vorrats bleibt für die Arbeit frei. */
    @Test
    fun `U7 Eine Verbindung im Arbeitsvorrat reicht`() {
        PostgresConnectionPool(supply, PersistenceSettings(connections = 1)).use { pool ->
            store.bind(setOf(NAME)).use { binding ->
                PostgresUnitOfWork(pool).execute(installation) { tx -> binding.protect(tx) }
            }
        }
    }

    /** @spec SPEC-441 Nr. 2 i) U8 Der Fehlschlag nach der ersten Sperre schließt die ganze Sitzung. */
    @Test
    fun `U8 Teilsperre und Sitzung nach Fehler freigegeben`() {
        val session = supply()
        val adapter = PostgresModuleUseStore { session }
        tool.execute(installation) { tx ->
            assertTrue(store.tryExclude(tx, NAME))
            assertTimeoutPreemptively(Duration.ofMillis(500)) {
                unavailable { adapter.bind(setOf("a-first", NAME)).use { } }
            }
            assertTrue(session.isClosed)
            assertTrue(writer.execute(installation) { store.tryExclude(it, "a-first") })
        }
    }

    /** @spec SPEC-441 Nr. 2 i) U9 Der Treiber meldet Fristablauf, die nächste Antwort kann den Schutz nicht erneuern. */
    @Test
    fun `U9 Bestätigung hat eine Frist und ein Fehler ist endgültig`() {
        val session = supply()
        val checks = mutableListOf<Int>()
        val adapter = PostgresModuleUseStore {
            Probe(session) { seconds ->
                checks.add(seconds)
                checks.size > 1
            }
        }
        adapter.bind(setOf(NAME)).use { binding ->
            expectLost(binding)
            assertTrue(session.isClosed)
            expectLost(binding)
            assertEquals(listOf(5), checks)
            assertTrue(excluded())
        }
    }

    /** @spec SPEC-441 Nr. 2 i) U10 Bestätigung und Schließen schließen einander aus. */
    @Test
    fun `U10 Schließen während einer Bestätigung`() {
        val session = supply()
        val released = CountDownLatch(1)
        val started = CountDownLatch(1)
        val closer = Executors.newSingleThreadExecutor()
        lateinit var binding: ModuleUse
        val adapter = PostgresModuleUseStore {
            Probe(session) { seconds ->
                val answer = session.isValid(seconds)
                closer.submit {
                    started.countDown()
                    binding.close()
                    released.countDown()
                }
                check(started.await(10, TimeUnit.SECONDS))
                assertFalse(released.await(300, TimeUnit.MILLISECONDS))
                assertFalse(session.isClosed)
                answer
            }
        }
        try {
            binding = adapter.bind(setOf(NAME))
            writer.execute(installation) { tx ->
                binding.protect(tx)
                assertTrue(released.await(10, TimeUnit.SECONDS))
                assertFalse(excluded())
            }
            assertTrue(excluded())
            expectLost(binding)
        } finally {
            closer.shutdownNow()
            session.close()
        }
    }

    /** @spec SPEC-441 Nr. 2 i) U11 Ohne gültigen Nachweis bleibt die Transaktion offen. */
    @Test
    fun `U11 Veränderung fremder Stand und fehlende Nachweistabelle`(umgebung: PersistenzTestumgebung) {
        val changes = listOf("UPDATE $TABLE SET digest = repeat('0', 64)", "UPDATE $TABLE SET stand = repeat('1', 64)",
            "DROP TABLE $TABLE")
        for (change in changes) {
            val database = umgebung.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
            Modulnachweis.einrichten(database, Modulnachweis.ressourcen() + Modulnachweis.typen())
            val work = PostgresUnitOfWork { DriverManager.getConnection(database) }
            work.execute(installation) { tx ->
                assertTrue(store.tryExclude(tx, NAME))
                assertTrue(store.provenEmpty(tx, NAME))
            }
            umgebung.sql(database, change)
            work.execute(installation) { tx ->
                assertTrue(store.tryExclude(tx, NAME))
                assertFalse(store.provenEmpty(tx, NAME), change)
                assertTrue(store.tryExclude(tx, "after"))
            }
        }
    }

    private fun excluded(name: String = NAME) = tool.execute(installation) { store.tryExclude(it, name) }

    private fun expectLost(binding: ModuleUse) {
        var ran = false
        unavailable {
            writer.execute(installation) { tx ->
                binding.protect(tx)
                ran = true
            }
        }
        assertFalse(ran)
    }

    private fun unavailable(action: () -> Unit) {
        val failure = assertThrows<TransactionFailed>(action)
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
    }

    private fun Connection.pid(): Int = createStatement().use { sql ->
        sql.executeQuery("SELECT pg_backend_pid()").use { rows ->
            check(rows.next())
            rows.getInt(1)
        }
    }

    private class Probe(private val session: Connection, private val check: (Int) -> Boolean) : Connection by session {
        override fun isValid(timeout: Int): Boolean = check(timeout)
    }

    private class Rollback : RuntimeException()

    private companion object {
        const val SECOND = "z-second-module"
        const val NAME = "blf-catalog"
        const val TABLE = "blf_installation_module_origin"
    }
}
