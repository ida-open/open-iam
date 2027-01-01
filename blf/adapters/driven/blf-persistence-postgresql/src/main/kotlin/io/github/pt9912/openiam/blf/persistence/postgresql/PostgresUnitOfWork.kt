package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.lang.reflect.InvocationHandler
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.SQLException
import java.sql.SQLFeatureNotSupportedException
import java.sql.Wrapper

/**
 * `UnitOfWork` über JDBC (SPEC-441 Nr. 2): eine Verbindung je Transaktion aus [connections], dem
 * [PostgresConnectionPool] oder einer Quelle der Komposition (SPEC-441 Nr. 2 h)). Der öffentliche Konstruktor
 * verwendet `READ COMMITTED`. [rightsSnapshot] verwendet `REPEATABLE READ` nach der Rechtesperre und
 * [readOnlySnapshot] `REPEATABLE READ READ ONLY`. Der Commit folgt auf
 * die Rückkehr von `work`. Die Verbindung kehrt mit `close` zurück. Scheitert die Quelle mit einer `SQLException`, etwa
 * weil keine Verbindung frei wird, ist das `UNAVAILABLE`. Serialisierungsfehler, Deadlock und Sperrzeitgrenze sind
 * `CONFLICT`, jeder andere Fehler der Datenhaltung vor dem Commit `UNAVAILABLE`, während des Commits
 * `OUTCOME_UNKNOWN` (SPEC-441 Nr. 2 h) (5)). Die Lesungen der Speicher, die Wächter, Vorschau und Entscheidung
 * erreichen, stuft schon die lesende Operation so ein ([reading]), jede andere Anweisung `execute`. Eine andere
 * Ausnahme von `work` geht unverändert weiter. Kehrt `work` in einer abgebrochenen Transaktion
 * ([JdbcTransaction.aborted]) normal zurück, rollt `execute` zurück und endet mit einer `IllegalStateException`
 * (SPEC-441 Nr. 2 a)).
 */
class PostgresUnitOfWork private constructor(
    private val connections: () -> Connection,
    private val mode: IsolationMode,
    private val active: ThreadLocal<JdbcTransaction?> = ThreadLocal(),
) : UnitOfWork {
    constructor(connections: () -> Connection) : this(connections, IsolationMode.COMMITTED)

    /**
     * [Companion.rightsSnapshot] über dieselbe Quelle und denselben Vermerk der offenen Transaktion je Faden: Ein
     * Aufruf in einer Transaktion dieser oder einer anderen so gebildeten Instanz endet sofort mit einer
     * `IllegalStateException`, ohne Verbindung und ohne Sperre (SPEC-441 Nr. 2 b)).
     */
    fun rightsSnapshot(): UnitOfWork = PostgresUnitOfWork(connections, IsolationMode.RIGHTS, active)

    /** [Companion.readOnlySnapshot] über dieselbe Quelle und denselben Vermerk wie [rightsSnapshot]. */
    fun readOnlySnapshot(): UnitOfWork = PostgresUnitOfWork(connections, IsolationMode.READ_ONLY, active)

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
        messmarke(PostgresMarke.TX) { ausfuehren(scope, work) }

    private fun <T> ausfuehren(scope: TransactionScope, work: (Transaction) -> T): T {
        check(active.get() == null) { "verschachtelte Transaktionen gibt es nicht (SPEC-441 Nr. 2 b))" }
        val connection = try {
            connections()
        } catch (failure: SQLException) {
            throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE, failure)
        }
        connection.use {
            try {
                return if (mode == IsolationMode.RIGHTS) {
                    val tenant = (scope as? TransactionScope.Tenant)?.tenantId ?: throw ScopeViolation()
                    PostgresCounterStore.withSharedRights(it, tenant) { runTransaction(scope, it, work) }
                } else runTransaction(scope, it, work)
            } catch (failure: SQLException) {
                throw classify(failure)
            }
        }
    }

    private fun <T> runTransaction(scope: TransactionScope, connection: Connection, work: (Transaction) -> T): T {
        val tx = JdbcTransaction(scope, connection, prelockedRights = mode == IsolationMode.RIGHTS)
        active.set(tx)
        try {
            connection.autoCommit = false
            connection.transactionIsolation = Connection.TRANSACTION_READ_COMMITTED
            mode.transactionStart?.let { sql ->
                connection.createStatement().use { statement -> statement.execute(sql) }
            }
            val result = work(tx)
            tx.requireOpen()
            commit(connection)
            return result
        } catch (failure: Throwable) {
            rollback(connection)
            throw failure
        } finally {
            tx.closed = true
            active.remove()
        }
    }

    private fun commit(connection: Connection) {
        try {
            messmarke(PostgresMarke.JDBC_COMMIT) { connection.commit() }
        } catch (failure: SQLException) {
            val kind = classify(failure).kind
            throw TransactionFailed(
                if (kind == TransactionFailed.Kind.CONFLICT) kind else TransactionFailed.Kind.OUTCOME_UNKNOWN,
                failure,
            )
        }
    }

    private fun rollback(connection: Connection) {
        try {
            messmarke(PostgresMarke.JDBC_ROLLBACK) { connection.rollback() }
        } catch (ignored: SQLException) {
            // Ohne Commit bleibt nichts festgeschrieben; die Verbindung wird danach geschlossen.
        }
    }

    private enum class IsolationMode(val transactionStart: String?) {
        COMMITTED(null),
        RIGHTS("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ"),
        READ_ONLY("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY"),
    }

    companion object {
        /**
         * Ein Mandantenleser erwirbt die Rechtesperre vor dem Snapshot auf derselben Verbindung. Der Vermerk der
         * offenen Transaktion gilt allein für diese Instanz; eine Komposition bildet sie aus ihrer schreibenden.
         */
        fun rightsSnapshot(connections: () -> Connection): UnitOfWork =
            PostgresUnitOfWork(connections, IsolationMode.RIGHTS)

        /** Das Lesebild steht bis zum Transaktionsende fest, PostgreSQL weist Schreibversuche ab; eigener Vermerk. */
        fun readOnlySnapshot(connections: () -> Connection): UnitOfWork =
            PostgresUnitOfWork(connections, IsolationMode.READ_ONLY)

        /**
         * Serialisierungsfehler, Deadlock und Sperrzeitgrenze (SPEC-441 Nr. 2 h) (5)). Eine Eindeutigkeitsverletzung
         * stuft die Operation ein, die sie auslöst ([conflictOnDuplicate]); hier ist sie `UNAVAILABLE`.
         */
        private val CONFLICT_STATES = setOf("40001", "40P01", "55P03")

        fun classify(failure: SQLException): TransactionFailed {
            val state = failure.sqlState.orEmpty()
            val kind = when {
                state in CONFLICT_STATES -> TransactionFailed.Kind.CONFLICT
                else -> TransactionFailed.Kind.UNAVAILABLE
            }
            return TransactionFailed(kind, failure)
        }
    }
}

/**
 * Transaktion mit ihrer Verbindung; gültig, bis `execute` zurückkehrt. Sie ist abgebrochen ([aborted], SPEC-441
 * Nr. 2 a)), auch wenn `work` den Fehler fängt: nach einer `SQLException` aus einem beobachteten Objekt ([observe];
 * daraus folgen die Verletzungen der Speicher), nach einem `CONFLICT`, das ein Speicher selbst meldet ([aborting]),
 * nach einem `TransactionFailed` aus [reading] und wenn der Lesegang der Policy mit einem `TransactionFailed` endet.
 * Was der Lesegang bis zum Sicherungspunkt zurückrollt und als `POLICY_UNAVAILABLE` meldet, bricht nicht ab
 * (SPEC-388 Nr. 7 e)). Danach enden [connectionFor], [withinPolicyBudget] und jeder Aufruf an einem beobachteten
 * Objekt mit einer `IllegalStateException`, ohne die Verbindung zu erreichen; ausgenommen sind `close`, `isClosed`,
 * `free` und die Methoden von `Object`.
 */
internal class JdbcTransaction(
    override val scope: TransactionScope,
    private val connection: Connection,
    val prelockedRights: Boolean = false,
) : Transaction {
    internal val confirmationLocks = mutableSetOf<Pair<TenantId, StandKey>>()
    val writtenObjectVersions = HashSet<WrittenObjectVersion>()
    val excludedModules = mutableSetOf<String>()

    @Volatile
    var closed = false
    private var policyBudget: PostgresPolicyBudget? = null

    @Volatile
    var aborted = false
        private set

    private val observed: Connection by lazy(LazyThreadSafetyMode.NONE) {
        Connection::class.java.cast(observe(listOf(Connection::class.java), connection))
    }

    fun requireOpen() = check(!aborted) { "die Transaktion ist abgebrochen (SPEC-441 Nr. 2 a))" }

    fun abort() {
        aborted = true
    }

    /** Wahr, wenn die laufende Frist der Policy [failure] als `POLICY_UNAVAILABLE` meldet. */
    fun policyUnavailable(failure: SQLException): Boolean =
        policyBudget != null && PostgresPolicyBudget.isPolicyReadFailure(failure, reading = true)

    /**
     * Ein Fehler der Datenhaltung, den die Frist nicht als `POLICY_UNAVAILABLE` meldet, endet eingestuft als
     * `TransactionFailed`, auch am Sicherungspunkt und am Statement-Limit (SPEC-388 Nr. 7 e)).
     */
    fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T {
        check(!closed && policyBudget == null)
        requireOpen()
        val budget = PostgresPolicyBudget(connection, timeoutMillis, ::checkStatement)
        policyBudget = budget
        try {
            return budget.read(work)
        } catch (failure: SQLException) {
            aborted = true
            throw PostgresUnitOfWork.classify(failure)
        } catch (failure: TransactionFailed) {
            aborted = true
            throw failure
        } finally {
            policyBudget = null
        }
    }

    /**
     * Verbindung der Transaktion. Im Geltungsraum eines Mandanten ist ein anderer Mandant eine [ScopeViolation];
     * im Geltungsraum der Installation nimmt sie jeden an (SPEC-441 Nr. 2 g)).
     */
    fun connectionFor(tenantId: TenantId?): Connection {
        check(!closed) { "die Transaktion ist beendet" }
        requireOpen()
        scope.requireTenant(tenantId)
        return policyBudget?.statements ?: observed
    }

    /**
     * Reicht jeden Aufruf an [target] weiter, beobachtete Argumente als ihr Ziel. Endet er mit einer `SQLException`,
     * ist die Transaktion abgebrochen. Ein Ergebnis, das eine Schnittstelle aus `java.sql` trägt (Anweisung, Ergebnis,
     * Metadaten aller Art, Array, LOB, Savepoint, auch über `unwrap` und `getObject`), wird ebenso beobachtet; die
     * Verbindung selbst ist [observed]. `unwrap` auf einen Typ außerhalb von `java.sql` ist abgewiesen. Nach dem
     * Abbruch endet jeder Aufruf außer [RELEASING] und den Methoden von `Object` mit einer `IllegalStateException`.
     */
    private fun observe(types: List<Class<*>>, target: Any): Any =
        Proxy.newProxyInstance(types.first().classLoader, types.toTypedArray(), Observer(target))

    /** Die Lesesicht erlaubt nur die einzelnen SELECT-Anweisungen des Adapters einschließlich FOR SHARE.
     * Die schreibenden Funktionen des Tresors und schreibende CTEs gehören zum regulären Schreibweg.
     */
    private fun checkStatement(method: Method, values: Array<out Any?>) {
        if (!prelockedRights || method.name !in SQL_METHODS) return
        val sql = (values.firstOrNull() as? String)?.trimStart() ?: return
        val read = sql.startsWith("SELECT ") && ';' !in sql &&
            !sql.startsWith("SELECT $VAULT_SCHEMA.") && !WRITE_FUNCTION.containsMatchIn(sql)
        check(read) { "Schreibende Anweisung in der Rechte-Lesesicht" }
    }

    private inner class Observer(val target: Any) : InvocationHandler {
        override fun invoke(proxy: Any, method: Method, arguments: Array<out Any?>?): Any? {
            if (method.declaringClass != Any::class.java && method.name !in RELEASING) requireOpen()
            val values = arguments.orEmpty().map(::unobserved).toTypedArray()
            checkStatement(method, values)
            if (method.name == "unwrap") requireSql(values.single() as Class<*>)
            val result = try {
                method.invoke(target, *values)
            } catch (failure: InvocationTargetException) {
                val cause = failure.targetException
                if (cause is SQLException) aborted = true
                throw cause
            }
            return observed(result)
        }
    }

    private fun observed(result: Any?): Any? = when {
        result == null -> null
        result is Connection -> observed
        else -> SQL_INTERFACES.get(result.javaClass).takeIf { it.isNotEmpty() }?.let { observe(it, result) } ?: result
    }

    private fun unobserved(argument: Any?): Any? {
        if (argument == null || !Proxy.isProxyClass(argument.javaClass)) return argument
        return (Proxy.getInvocationHandler(argument) as? Observer)?.target ?: argument
    }

    private fun requireSql(type: Class<*>) {
        if (!isSql(type)) throw SQLFeatureNotSupportedException("unwrap auf ${type.name} ist abgewiesen")
    }

    private companion object {
        val SQL_METHODS = setOf("prepareStatement", "prepareCall", "execute", "executeUpdate",
            "executeQuery", "executeLargeUpdate", "addBatch")
        val WRITE_FUNCTION = Regex("""(?i)\b(nextval|setval)\s*\(|\bINTO\b""")
        val RELEASING = setOf("close", "isClosed", "free")

        fun isSql(type: Class<*>) = type.isInterface && type.packageName == "java.sql"

        /** Die Schnittstellen aus `java.sql`, die eine Klasse trägt, ohne `Wrapper`; je Klasse einmal bestimmt. */
        val SQL_INTERFACES = object : ClassValue<List<Class<*>>>() {
            override fun computeValue(type: Class<*>): List<Class<*>> {
                val found = LinkedHashSet<Class<*>>()
                val open = ArrayDeque<Class<*>>()
                generateSequence(type) { it.superclass }.forEach { open.addAll(it.interfaces) }
                while (open.isNotEmpty()) {
                    val next = open.removeFirst()
                    if (found.add(next)) open.addAll(next.interfaces)
                }
                return found.filter { isSql(it) && it != Wrapper::class.java }
            }
        }
    }
}

/**
 * Bricht die Transaktion ab und liefert [failure]: ein `CONFLICT`, das ein Speicher oder der `RecordStore` ohne Fehler
 * der Datenhaltung selbst meldet (SPEC-441 Nr. 2 a) (1)).
 */
internal fun <T : Throwable> Transaction.aborting(failure: T): T = failure.also { (this as? JdbcTransaction)?.abort() }

/**
 * Führt die Lesung in [work] aus. Ein Fehler der Datenhaltung bricht die Transaktion ab und endet als
 * `TransactionFailed` mit der Art nach SPEC-441 Nr. 2 h) (5). In der Frist der Policy geht roh weiter, was sie als
 * `POLICY_UNAVAILABLE` meldet (SPEC-388 Nr. 7 e)).
 */
internal inline fun <T> Transaction.reading(work: () -> T): T = try {
    work()
} catch (failure: SQLException) {
    throw readFailure(failure)
}

internal fun Transaction.readFailure(failure: SQLException): Exception =
    if ((this as? JdbcTransaction)?.policyUnavailable(failure) == true) failure
    else aborting(PostgresUnitOfWork.classify(failure))

/**
 * Führt das Anlegen in [work] aus; eine Eindeutigkeitsverletzung ist dort `CONFLICT` und bricht die Transaktion ab:
 * Zwei Transaktionen legen denselben Schlüssel an (SPEC-441 Nr. 2 d) und h) (5)). Jeder andere Fehler geht unverändert
 * weiter.
 */
internal inline fun <T> Transaction.conflictOnDuplicate(work: () -> T): T = try {
    work()
} catch (failure: SQLException) {
    if (failure.sqlState != DUPLICATE_KEY) throw failure
    throw aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT, failure))
}

internal const val DUPLICATE_KEY = "23505"

internal fun Transaction.jdbc(tenantId: TenantId?): Connection =
    (this as? JdbcTransaction ?: error("Transaktion stammt nicht aus PostgresUnitOfWork")).connectionFor(tenantId)

internal fun TransactionScope.requireTenant(tenantId: TenantId?) {
    if (tenantId != null && this is TransactionScope.Tenant && this.tenantId != tenantId) throw ScopeViolation()
}

/** Bezeichner einer Tabelle oder Spalte: Kleinbuchstaben, Ziffern, Unterstrich; sonst ein Fehler des Aufrufers. */
internal fun identifier(name: String): String {
    require(IDENTIFIER.matches(name)) { "unzulässiger Bezeichner" }
    return name
}

private val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,62}")

/** Benannte Serverfelder der PostgreSQL-Fehlermeldung unabhängig von der Sprache des Servers. */
internal fun SQLException.serverField(getter: String): String? = runCatching {
    val message = javaClass.getMethod("getServerErrorMessage").invoke(this)
    message?.javaClass?.getMethod(getter)?.invoke(message) as String?
}.getOrNull()
