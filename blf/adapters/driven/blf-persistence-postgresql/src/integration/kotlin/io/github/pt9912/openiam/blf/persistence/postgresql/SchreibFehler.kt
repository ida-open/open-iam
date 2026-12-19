package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.ContractWriteFaults
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.CallableStatement
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.Statement
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Fehlerinjektion am Schreiben (SPEC-087, `ContractWriteFaults`): [verbindung] ist die Quelle der Verbindungen zur
 * Datenbank [url]. Nach `failNextWrite` setzt die nächste Anweisung, die eine Verbindung dieser Quelle ausführt,
 * vorher `SET TRANSACTION READ ONLY` in ihrer Transaktion. PostgreSQL weist das nächste Schreiben dieser Transaktion
 * selbst mit SQLState `25006` ab und bricht sie ab; die folgende Transaktion ist wieder regulär.
 */
internal class SchreibFehler(private val url: String) : ContractWriteFaults {
    private val scharf = AtomicBoolean(false)

    override fun failNextWrite() = scharf.set(true)

    fun verbindung(): Connection {
        val verbindung = DriverManager.getConnection(url)
        return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Connection::class.java)) { _, methode, argumente ->
            when (val ergebnis = aufrufen(verbindung, methode, argumente)) {
                is CallableStatement -> anweisung(CallableStatement::class.java, ergebnis, verbindung)
                is PreparedStatement -> anweisung(PreparedStatement::class.java, ergebnis, verbindung)
                is Statement -> anweisung(Statement::class.java, ergebnis, verbindung)
                else -> ergebnis
            }
        } as Connection
    }

    private fun <T : Statement> anweisung(typ: Class<T>, anweisung: T, verbindung: Connection): T =
        typ.cast(Proxy.newProxyInstance(javaClass.classLoader, arrayOf(typ)) { _, methode, argumente ->
            if (methode.name.startsWith("execute") && scharf.getAndSet(false)) {
                verbindung.createStatement().use { it.execute("SET TRANSACTION READ ONLY") }
            }
            aufrufen(anweisung, methode, argumente)
        })

    private fun aufrufen(ziel: Any, methode: Method, argumente: Array<out Any?>?): Any? = try {
        methode.invoke(ziel, *(argumente ?: emptyArray()))
    } catch (failure: InvocationTargetException) {
        throw failure.targetException
    }
}
