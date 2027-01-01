package io.github.pt9912.openiam.blf.persistence.postgresql

import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement

/**
 * Verbindungen zu [url] mit einem Serverfehler: Statt der nächsten vorbereiteten Anweisung nach [failNext], die auf
 * die gewählte Stelle passt und nicht das Statement-Limit setzt, bricht der Server mit dem gewählten SQLState ab.
 */
internal class Lesefehlerquelle(private val url: String) {
    private var next: String? = null
    private var at: (String) -> Boolean = { true }
    val unit = PostgresUnitOfWork { verbindung() }

    /** Ohne [at] trifft der Fehler die nächste Anweisung; sonst die nächste, deren Text [at] annimmt. */
    fun failNext(state: String, at: (String) -> Boolean = { true }) {
        next = state
        this.at = at
    }

    private fun verbindung(): Connection {
        val connection = DriverManager.getConnection(url)
        return stellvertreter(Connection::class.java) { method, arguments ->
            val result = aufrufen(connection, method, arguments)
            if (result !is PreparedStatement || "statement_timeout" in arguments[0] as String) result
            else stellvertreter(PreparedStatement::class.java) { call, values ->
                if (call.name.startsWith("execute") && at(arguments[0] as String)) abbrechen(connection)
                aufrufen(result, call, values)
            }
        }
    }

    private fun abbrechen(connection: Connection) {
        val state = next ?: return
        next = null
        connection.createStatement().use {
            it.execute("DO $$ BEGIN RAISE EXCEPTION 'probe' USING ERRCODE = '$state'; END $$")
        }
    }

    private fun <T> stellvertreter(type: Class<T>, call: (Method, Array<out Any?>) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, arguments ->
            call(method, arguments.orEmpty())
        })

    private fun aufrufen(target: Any, method: Method, arguments: Array<out Any?>): Any? = try {
        method.invoke(target, *arguments)
    } catch (failure: InvocationTargetException) {
        throw failure.targetException
    }
}
