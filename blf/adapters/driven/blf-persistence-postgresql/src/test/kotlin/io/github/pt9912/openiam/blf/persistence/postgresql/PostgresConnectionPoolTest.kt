package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.SQLException
import java.sql.SQLTimeoutException
import java.time.Duration

/** Zusagen des Verbindungsvorrats ohne Datenbank: Die Verbindungen sind Attrappen, die Uhr ist von Hand gestellt. */
class PostgresConnectionPoolTest {
    private class Fake {
        var valid = true
        var closed = false
        var autoCommit = true
        var rollbacks = 0
        var failWith: SQLException? = null
        var validThrows = false
        var rollbackFails = false
        var abortFails = false
        var validTimeouts = mutableListOf<Int>()

        val connection: Connection = Proxy.newProxyInstance(
            Connection::class.java.classLoader,
            arrayOf(Connection::class.java),
        ) { proxy, method, args ->
            when (method.name) {
                "isValid" -> {
                    validTimeouts += args!![0] as Int
                    if (validThrows) throw SQLException("Pruefung nicht moeglich", "08006")
                    valid
                }
                "close" -> {
                    closed = true
                    null
                }
                "abort" -> if (abortFails) throw SQLException("Abbruch scheitert") else null
                "getAutoCommit" -> autoCommit
                "setAutoCommit" -> {
                    autoCommit = args!![0] as Boolean
                    null
                }
                "rollback" -> {
                    rollbacks++
                    if (rollbackFails) throw SQLException("Rollback scheitert")
                    null
                }
                "commit" -> failWith?.let { throw it }
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args!![0]
                "toString" -> "Fake"
                else -> error("nicht erwartet: ${method.name}")
            }
        } as Connection
    }

    private class Source {
        val opened = mutableListOf<Fake>()
        val open: () -> Connection = { Fake().also { opened += it }.connection }
    }

    private var now = 0L
    private val source = Source()

    private fun pool(
        size: Int = 2,
        wait: Duration = Duration.ofMillis(50),
        lifetime: Duration = Duration.ofMinutes(30),
    ) = PostgresConnectionPool(source.open, PersistenceSettings(size, wait, lifetime)) { now }

    /** @spec SPEC-514 · ohne Einstellungen hält der Vorrat zehn Verbindungen */
    @Test
    fun `ohne Einstellungen oeffnet der Vorrat die voreingestellte Zahl`() {
        PostgresConnectionPool(source.open).use {
            assertEquals(10, source.opened.size)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (1) */
    @Test
    fun `der Vorrat oeffnet bei der Initialisierung genau die gewaehlte Zahl und keine weitere`() {
        pool(size = 3).use { pool ->
            assertEquals(3, source.opened.size)
            val leases = List(3) { pool() }
            assertEquals(3, source.opened.size)
            assertEquals(3, leases.toSet().size)
        }
    }

    /**
     * Die Untergrenze der Wartezeit und die `SQLTimeoutException` gelten so im Code; die Spezifikation nennt die
     * Obergrenze und das Ergebnis `UNAVAILABLE` von `execute`.
     *
     * @spec SPEC-441 Nr. 2 h) (3)
     */
    @Test
    fun `ohne freie Verbindung endet die Leihe nach der Wartegrenze, nicht frueher und nicht spaeter, mit einer SQLException`() {
        pool(size = 1, wait = Duration.ofMillis(200)).use { pool ->
            pool()
            val start = System.nanoTime()
            // Die obere Schranke setzt das Zeitlimit: Eine tausendfach laengere Wartegrenze endet als unterbrochenes Warten.
            assertThrows(SQLTimeoutException::class.java) { assertTimeoutPreemptively(Duration.ofSeconds(5)) { pool() } }
            assertTrue(System.nanoTime() - start >= Duration.ofMillis(200).toNanos())
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) */
    @Test
    fun `die Ersatzverbindung steht im Platz, die naechste Leihe oeffnet keine weitere und close schliesst sie`() {
        val pool = pool(size = 1)
        pool().close()
        source.opened.single().valid = false
        pool().close()
        assertEquals(2, source.opened.size)

        pool().close()
        assertEquals(2, source.opened.size)

        pool.close()
        assertTrue(source.opened.all { it.closed })
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · eine zweite Rückgabe derselben Leihe ist ohne Wirkung */
    @Test
    fun `ein zweites close derselben Leihe stellt den Platz nicht doppelt zurueck`() {
        pool(size = 2, wait = Duration.ofMillis(50)).use { pool ->
            val first = pool()
            pool()
            first.close()
            first.close()

            pool()
            assertThrows(SQLTimeoutException::class.java) { pool() }
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) · scheiterndes Zurückrollen bei der Rückgabe ist ein Fehler der Verbindung */
    @Test
    fun `scheitert das Rollback bei der Rueckgabe, gilt die Verbindung als unbrauchbar und wird ersetzt`() {
        pool(size = 1).use { pool ->
            val first = pool()
            first.autoCommit = false
            source.opened.single().rollbackFails = true
            first.close()

            pool()

            assertEquals(2, source.opened.size)
            assertTrue(source.opened[0].closed)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · scheitert der Abbruch der Sitzung, schließt die Rückgabe die Verbindung */
    @Test
    fun `auch nach fehlschlagendem abort wird die Sitzung bei der Rückgabe geschlossen`() {
        pool(size = 1).use { pool ->
            pool().use { lease ->
                source.opened.single().abortFails = true
                assertThrows(SQLException::class.java) { lease.abort(Runnable::run) }
            }
            assertTrue(source.opened.single().closed)
            pool().close()
            assertEquals(2, source.opened.size)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) · wirft die Prüfung, ist sie nicht bestanden */
    @Test
    fun `wirft die Pruefung eine Ausnahme, gilt die Verbindung als unbrauchbar und wird ersetzt`() {
        pool(size = 1).use { pool ->
            pool().close()
            source.opened.single().validThrows = true

            pool()

            assertEquals(2, source.opened.size)
            assertTrue(source.opened[0].closed)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) */
    @Test
    fun `die Pruefung vor dem Verleihen hat fuenf Sekunden Frist`() {
        pool(size = 1).use { pool ->
            pool().close()
            assertEquals(listOf(5), source.opened.single().validTimeouts)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · nach dem Schließen endet eine Leihe sofort */
    @Test
    fun `nach close endet jede Leihe sofort mit der Meldung des geschlossenen Vorrats, ohne zu warten`() {
        val pool = pool(size = 2, wait = Duration.ofSeconds(60))
        pool.close()

        val failure = assertThrows(SQLException::class.java) { assertTimeoutPreemptively(Duration.ofSeconds(5)) { pool() } }

        assertFalse(failure is SQLTimeoutException)
        assertEquals("08003", failure.sqlState)
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · die Unterbrechung des wartenden Fadens bleibt gesetzt */
    @Test
    fun `eine Unterbrechung beim Warten endet mit SQLException und laesst das Flag des Fadens gesetzt`() {
        pool(size = 1, wait = Duration.ofSeconds(60)).use { pool ->
            pool()
            Thread.currentThread().interrupt()
            try {
                val failure = assertThrows(SQLException::class.java) { pool() }
                assertTrue(failure.cause is InterruptedException)
                assertTrue(Thread.currentThread().isInterrupted)
            } finally {
                Thread.interrupted()
            }
        }
    }

    /**
     * Das Rollback einer offenen Transaktion bei der Rückgabe gilt so im Code; die Spezifikation nennt die Rückgabe
     * nach Commit oder Rollback.
     *
     * @spec SPEC-441 Nr. 2 h) (2)
     */
    @Test
    fun `eine zurueckgegebene Verbindung wird wieder verliehen, nach Rollback einer offenen Transaktion`() {
        pool(size = 1).use { pool ->
            val first = pool()
            val fake = source.opened.single()
            first.autoCommit = false
            first.close()
            assertEquals(1, fake.rollbacks)
            assertTrue(fake.autoCommit)
            assertTrue(first.isClosed)

            val second = pool()
            assertEquals(1, source.opened.size)
            assertFalse(second.isClosed)
            assertFalse(fake.closed)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) */
    @Test
    fun `eine Verbindung, deren Pruefung scheitert, wird geschlossen und durch eine neue ersetzt`() {
        pool(size = 1).use { pool ->
            pool().close()
            source.opened.single().valid = false

            val lease = pool()

            assertTrue(source.opened[0].closed)
            assertEquals(2, source.opened.size)
            assertFalse(source.opened[1].closed)
            assertFalse(lease.isClosed)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) */
    @Test
    fun `eine Verbindung, deren letzte Verwendung mit einem Fehler der Verbindung endete, wird ersetzt`() {
        pool(size = 1).use { pool ->
            val first = pool()
            source.opened.single().failWith = SQLException("Verbindung verloren", "08006")
            assertThrows(SQLException::class.java) { first.commit() }
            first.close()

            val second = pool()

            assertTrue(source.opened[0].closed)
            assertEquals(2, source.opened.size)
            assertNotSame(first, second)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) */
    @Test
    fun `ein Fehler ohne Bezug zur Verbindung laesst sie im Vorrat`() {
        pool(size = 1).use { pool ->
            val first = pool()
            source.opened.single().failWith = SQLException("Serialisierungsfehler", "40001")
            assertThrows(SQLException::class.java) { first.commit() }
            first.close()

            pool()

            assertEquals(1, source.opened.size)
            assertFalse(source.opened[0].closed)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (2) */
    @Test
    fun `eine Verbindung ueber dem Hoechstalter wird ersetzt, eine genau darauf nicht`() {
        pool(size = 1, lifetime = Duration.ofSeconds(10)).use { pool ->
            now = Duration.ofSeconds(10).toNanos()
            pool().close()
            assertEquals(1, source.opened.size)

            now = Duration.ofSeconds(10).toNanos() + 1
            pool().close()

            assertEquals(2, source.opened.size)
            assertTrue(source.opened[0].closed)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · der Platz bleibt frei für die nächste Leihe */
    @Test
    fun `scheitert das Oeffnen einer Ersatzverbindung, bleibt der Platz im Vorrat frei fuer den naechsten Versuch`() {
        var failing = false
        val pool = PostgresConnectionPool(
            { if (failing) throw SQLException("Datenbank nicht erreichbar", "08001") else source.open() },
            PersistenceSettings(1, Duration.ofMillis(50), Duration.ofMinutes(30)),
        ) { now }
        pool.use {
            pool().close()
            source.opened.single().valid = false
            failing = true
            assertThrows(SQLException::class.java) { pool() }

            failing = false
            pool().close()

            assertEquals(2, source.opened.size)
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · die schon geöffneten Verbindungen sind geschlossen */
    @Test
    fun `scheitert das Oeffnen beim Bau, schliesst der Vorrat die schon geoeffneten`() {
        var calls = 0
        assertThrows(SQLException::class.java) {
            PostgresConnectionPool({
                if (++calls == 3) throw SQLException("Datenbank nicht erreichbar", "08001") else source.open()
            }, PersistenceSettings(5))
        }
        assertEquals(2, source.opened.size)
        assertTrue(source.opened.all { it.closed })
    }

    /** @spec SPEC-441 Nr. 2 h) (4) · freie Verbindungen sind geschlossen, eine verliehene schließt ihre Rückgabe */
    @Test
    fun `nach dem Schliessen sind freie Verbindungen geschlossen, die verliehene schliesst ihre Rueckgabe, und eine Leihe scheitert`() {
        val pool = pool(size = 2)
        val lent = pool()
        pool.close()

        assertEquals(1, source.opened.count { it.closed })
        assertFalse(source.opened.all { it.closed })
        lent.close()
        assertTrue(source.opened.all { it.closed })
        assertThrows(SQLException::class.java) { pool() }
    }

    @Test
    fun `eine Ausnahme der verliehenen Verbindung kommt unverpackt beim Aufrufer an`() {
        pool(size = 1).use { pool ->
            val lease = pool()
            val failure = SQLException("Konflikt", "40001")
            source.opened.single().failWith = failure
            val thrown = assertThrows(SQLException::class.java) { lease.commit() }
            assertSame(failure, thrown)
        }
    }
}
