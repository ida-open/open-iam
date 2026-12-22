package io.github.pt9912.openiam.blf.persistence.postgresql

import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.SQLException
import java.sql.SQLTimeoutException
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * Vorrat fester Größe je Replikat (SPEC-441 Nr. 2 h) (1) bis (4)): [PersistenceSettings.connections] Verbindungen,
 * geöffnet beim Bau über [open]. Der Aufruf leiht eine Verbindung für die Dauer einer Transaktion; `close` gibt sie zurück und rollt
 * eine offene Transaktion zurück. Vor dem Verleihen gilt eine Verbindung als unbrauchbar, wenn ihre Prüfung scheitert
 * oder wirft, ihre letzte Verwendung mit einem Fehler der Verbindung endete (SQLSTATE-Klasse `08` oder ein scheiterndes
 * Zurückrollen bei der Rückgabe) oder sie älter ist als
 * [PersistenceSettings.connectionMaxLifetime]; der Vorrat schließt sie und öffnet eine neue. Ist keine frei, endet der
 * Aufruf nach [PersistenceSettings.connectionWait] mit einer `SQLException`, die `PostgresUnitOfWork` als `UNAVAILABLE`
 * meldet.
 *
 * Grenze: Die Wartegrenze deckt das Warten auf einen freien Platz. Die Prüfung vor dem Verleihen hat höchstens
 * [CHECK_TIMEOUT_SECONDS] Sekunden, das Öffnen einer Ersatzverbindung die Frist der Quelle [open]; beides läuft nach
 * dem Warten und zählt nicht in die Wartegrenze. Eine geliehene Verbindung, die niemand zurückgibt, bleibt verliehen;
 * der Vorrat beendet sie nicht.
 */
class PostgresConnectionPool(
    private val open: () -> Connection,
    settings: PersistenceSettings = PersistenceSettings(),
    private val nanoTime: () -> Long = System::nanoTime,
) : () -> Connection, AutoCloseable {
    private val wait = settings.connectionWait.toNanos()
    private val maxLifetime = settings.connectionMaxLifetime.toNanos()
    private val free = ArrayBlockingQueue<Slot>(settings.connections)
    private val slots = List(settings.connections) { Slot() }

    @Volatile
    private var closed = false

    init {
        try {
            slots.forEach {
                it.held = fresh()
                free.add(it)
            }
        } catch (failure: SQLException) {
            close()
            throw failure
        }
    }

    override fun invoke(): Connection {
        if (closed) throw SQLException("der Vorrat der Verbindungen ist geschlossen", CONNECTION_DOES_NOT_EXIST)
        val slot = awaitFree()
        try {
            return Lease(slot, usable(slot)).connection
        } catch (failure: Throwable) {
            release(slot)
            throw failure
        }
    }

    private fun awaitFree(): Slot {
        val slot = try {
            messmarke(PostgresMarke.POOL_WAIT, ergebnis = { if (it == null) "TIMEOUT" else "OK" }) {
                free.poll(wait, TimeUnit.NANOSECONDS)
            }
        } catch (interrupted: InterruptedException) {
            Thread.currentThread().interrupt()
            throw SQLException(
                "unterbrochen beim Warten auf eine freie Verbindung",
                CONNECTION_DOES_NOT_EXIST,
                interrupted,
            )
        }
        return slot ?: throw SQLTimeoutException("keine freie Verbindung innerhalb von PERSISTENCE_CONNECTION_WAIT")
    }

    /** Schließt jede Verbindung, die gerade frei ist; eine verliehene schließt ihre Rückgabe. */
    override fun close() {
        closed = true
        slots.forEach { slot ->
            if (free.remove(slot)) discard(slot)
        }
    }

    private fun usable(slot: Slot): Held {
        val held = slot.held
        if (held != null && !held.failed && nanoTime() - held.openedAt <= maxLifetime && valid(held.connection))
            return held
        discard(slot)
        return fresh(replacement = true).also { slot.held = it }
    }

    private fun fresh(replacement: Boolean = false): Held {
        val connection = if (replacement) messmarke(PostgresMarke.POOL_OPEN) { open() } else open()
        return Held(connection, nanoTime())
    }

    private fun valid(connection: Connection): Boolean = try {
        messmarke(PostgresMarke.POOL_VALIDATE, ergebnis = { if (it) "OK" else "INVALID" }) {
            connection.isValid(CHECK_TIMEOUT_SECONDS)
        }
    } catch (ignored: SQLException) {
        false
    }

    private fun discard(slot: Slot) {
        val held = slot.held ?: return
        slot.held = null
        try {
            held.connection.close()
        } catch (ignored: SQLException) {
            // Die Verbindung ist ohnehin unbrauchbar oder wird nicht mehr gebraucht.
        }
    }

    private fun release(slot: Slot) {
        free.add(slot)
        if (closed && free.remove(slot)) discard(slot)
    }

    private class Held(val connection: Connection, val openedAt: Long) {
        @Volatile
        var failed = false
    }

    private class Slot {
        @Volatile
        var held: Held? = null
    }

    private inner class Lease(private val slot: Slot, private val held: Held) {
        private var returned = false

        val connection: Connection = Proxy.newProxyInstance(
            Connection::class.java.classLoader,
            arrayOf(Connection::class.java),
        ) { _, method, args ->
            when (method.name) {
                "close" -> {
                    returnConnection()
                    null
                }
                "isClosed" -> returned
                else -> try {
                    if (method.name == "abort") held.failed = true
                    method.invoke(held.connection, *(args ?: emptyArray()))
                } catch (failure: InvocationTargetException) {
                    val cause = failure.targetException
                    if (cause is SQLException && cause.sqlState?.startsWith(CONNECTION_EXCEPTION_CLASS) == true)
                        held.failed = true
                    throw cause
                }
            }
        } as Connection

        private fun returnConnection() {
            if (returned) return
            returned = true
            try {
                if (!held.connection.autoCommit) held.connection.rollback()
                held.connection.autoCommit = true
            } catch (failure: SQLException) {
                held.failed = true
            }
            if (held.failed) discard(slot)
            release(slot)
        }
    }

    private companion object {
        /** Frist der Prüfung einer Verbindung vor dem Verleihen. */
        const val CHECK_TIMEOUT_SECONDS = 5
        const val CONNECTION_EXCEPTION_CLASS = "08"
        const val CONNECTION_DOES_NOT_EXIST = "08003"
    }
}
