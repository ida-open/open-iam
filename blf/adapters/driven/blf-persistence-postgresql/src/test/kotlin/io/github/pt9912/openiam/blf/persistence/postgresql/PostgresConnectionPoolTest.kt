package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.SQLException
import java.sql.SQLTimeoutException
import java.time.Duration

/** Zusagen aus SPEC-441 Nr. 2 h) ohne Datenbank: Die Verbindungen sind Attrappen, die Uhr ist von Hand gestellt. */
class PostgresConnectionPoolTest {
    private class Fake {
        var valid = true
        var closed = false
        var autoCommit = true
        var rollbacks = 0
        var failWith: SQLException? = null

        val connection: Connection = Proxy.newProxyInstance(
            Connection::class.java.classLoader,
            arrayOf(Connection::class.java),
        ) { proxy, method, args ->
            when (method.name) {
                "isValid" -> valid
                "close" -> {
                    closed = true
                    null
                }
                "getAutoCommit" -> autoCommit
                "setAutoCommit" -> {
                    autoCommit = args!![0] as Boolean
                    null
                }
                "rollback" -> {
                    rollbacks++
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

    @Test
    fun `der Vorrat oeffnet bei der Initialisierung genau die gewaehlte Zahl und keine weitere`() {
        pool(size = 3).use { pool ->
            assertEquals(3, source.opened.size)
            val leases = List(3) { pool() }
            assertEquals(3, source.opened.size)
            assertEquals(3, leases.toSet().size)
        }
    }

    @Test
    fun `ohne freie Verbindung endet die Leihe fruehestens nach der Wartegrenze mit einer SQLException`() {
        pool(size = 1, wait = Duration.ofMillis(200)).use { pool ->
            pool()
            val start = System.nanoTime()
            assertThrows(SQLTimeoutException::class.java) { pool() }
            assertTrue(System.nanoTime() - start >= Duration.ofMillis(200).toNanos())
        }
    }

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
