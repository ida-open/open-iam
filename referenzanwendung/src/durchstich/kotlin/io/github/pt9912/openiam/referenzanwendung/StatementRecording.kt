package io.github.pt9912.openiam.referenzanwendung

import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.CallableStatement
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.Statement
import java.util.TreeMap
import java.util.concurrent.CopyOnWriteArrayList

/** Eine ausgeführte Anweisung mit den Werten ihrer Platzhalter in deren Reihenfolge. */
internal data class RecordedStatement(val sql: String, val values: List<Any?>) {
    /** Tabellen hinter `FROM`, `JOIN`, `INTO` und `UPDATE`. `FOR UPDATE` ist eine Sperre und nennt keine. */
    val tables: Set<String> = TABLE.findAll(sql).map { it.groupValues[1] }.toSet()

    private companion object {
        val TABLE = Regex("""(?:\bFROM|\bJOIN|\bINTO|(?<!FOR )\bUPDATE)\s+"?([a-z_][a-z0-9_]*)""")
    }
}

/**
 * Zeichnet auf, was der Thread von [during] über die Verbindungen von [lease] ausführt. Grenze: Anweisungen anderer
 * Threads, etwa der Zustellung an die Ablage, stehen nicht im Mitschnitt.
 */
internal class StatementRecording {
    private val entries = CopyOnWriteArrayList<RecordedStatement>()

    @Volatile
    private var recorded: Thread? = null

    fun lease(take: () -> Connection): () -> Connection = { observe(take()) }

    /** Die Anweisungen, die während [work] ausgeführt werden. */
    fun during(work: () -> Unit): List<RecordedStatement> {
        entries.clear()
        recorded = Thread.currentThread()
        try {
            work()
        } finally {
            recorded = null
        }
        return entries.toList()
    }

    private fun observe(connection: Connection): Connection = proxy(Connection::class.java) { method, args ->
        when (val result = method.call(connection, args)) {
            is CallableStatement -> observe(CallableStatement::class.java, result, args.first() as String)
            is PreparedStatement -> observe(PreparedStatement::class.java, result, args.first() as String)
            is Statement -> observe(Statement::class.java, result, null)
            else -> result
        }
    }

    /** Der Eintrag entsteht vor der Ausführung. Eine Anweisung, die scheitert, steht damit im Mitschnitt. */
    private fun <T : Statement> observe(type: Class<T>, statement: T, prepared: String?): T {
        val values = TreeMap<Int, Any?>()
        return proxy(type) { method, args ->
            val first = args.firstOrNull()
            if (method.name.startsWith("set") && first is Int && args.size > 1) {
                values[first] = if (method.name == "setNull") null else args[1]
            }
            if (method.name in EXECUTIONS && Thread.currentThread() === recorded) {
                entries += RecordedStatement(checkNotNull(first as? String ?: prepared), values.values.toList())
            }
            method.call(statement, args)
        }
    }

    private fun <T> proxy(type: Class<T>, answer: (Method, Array<out Any?>) -> Any?): T = type.cast(
        Proxy.newProxyInstance(StatementRecording::class.java.classLoader, arrayOf(type)) { _, method, args ->
            answer(method, args ?: emptyArray())
        },
    )

    private fun Method.call(target: Any, args: Array<out Any?>): Any? = try {
        invoke(target, *args)
    } catch (failure: InvocationTargetException) {
        throw failure.targetException
    }

    private companion object {
        /** `executeBatch` führt aus, was `addBatch` mit seinen Werten bereits eingetragen hat. */
        val EXECUTIONS = setOf("execute", "executeQuery", "executeUpdate", "executeLargeUpdate", "addBatch")
    }
}
