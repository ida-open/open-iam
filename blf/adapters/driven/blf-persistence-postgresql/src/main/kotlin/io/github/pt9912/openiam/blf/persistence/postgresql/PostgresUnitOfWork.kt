package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.sql.Connection
import java.sql.SQLException

/**
 * `UnitOfWork` über JDBC (SPEC-441 Nr. 2): eine Verbindung je Transaktion aus [connections], dem
 * [PostgresConnectionPool] oder einer Quelle der Komposition (SPEC-441 Nr. 2 h)). Der öffentliche Konstruktor
 * verwendet `READ COMMITTED`. [repeatableSnapshot] verwendet `REPEATABLE READ` und [readOnlySnapshot]
 * `REPEATABLE READ READ ONLY`. Der Commit folgt auf
 * die Rückkehr von `work`. Die Verbindung kehrt mit `close` zurück. Scheitert die Quelle mit einer `SQLException`, etwa
 * weil keine Verbindung frei wird, ist das `UNAVAILABLE`. Serialisierungsfehler, Deadlock, Sperrzeitgrenze und
 * Eindeutigkeitsverletzung sind `CONFLICT`, ein Verbindungsfehler vor dem Commit `UNAVAILABLE`, einer während des
 * Commits `OUTCOME_UNKNOWN`. Eine andere Ausnahme von `work` geht unverändert weiter.
 */
class PostgresUnitOfWork private constructor(
    private val connections: () -> Connection,
    private val mode: IsolationMode,
) : UnitOfWork {
    constructor(connections: () -> Connection) : this(connections, IsolationMode.COMMITTED)

    private val active = ThreadLocal<JdbcTransaction?>()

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
            val tx = JdbcTransaction(scope, it)
            active.set(tx)
            try {
                it.autoCommit = false
                it.transactionIsolation = Connection.TRANSACTION_READ_COMMITTED
                mode.transactionStart?.let { sql ->
                    it.createStatement().use { statement -> statement.execute(sql) }
                }
                val result = work(tx)
                commit(it)
                return result
            } catch (failure: SQLException) {
                rollback(it)
                throw classify(failure)
            } catch (failure: Throwable) {
                rollback(it)
                throw failure
            } finally {
                tx.closed = true
                active.remove()
            }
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
        REPEATABLE("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ"),
        READ_ONLY("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY"),
    }

    companion object {
        /** Konsistenter Stand für die reguläre Policy, auch bei vorhandenen Objekt- und Rechtesperren. */
        fun repeatableSnapshot(connections: () -> Connection): PostgresUnitOfWork =
            PostgresUnitOfWork(connections, IsolationMode.REPEATABLE)

        /** Das Lesebild steht bis zum Transaktionsende fest. PostgreSQL weist Schreibversuche ab. */
        fun readOnlySnapshot(connections: () -> Connection): UnitOfWork =
            PostgresUnitOfWork(connections, IsolationMode.READ_ONLY)


        /**
         * Serialisierungsfehler, Deadlock, Sperrzeitgrenze und Eindeutigkeitsverletzung: Die Verletzung entsteht, wenn
         * zwei Transaktionen denselben Schlüssel anlegen (SPEC-441 Nr. 2 d)).
         *
         * `PostgresRecordStore` meldet benannte Schlüsselverletzungen als `RecordViolation` (SPEC-446 Nr. 3 g)).
         * Hier wird eine vom Port weitergereichte Eindeutigkeitsverletzung zu `CONFLICT`.
         */
        private val CONFLICT_STATES = setOf("40001", "40P01", "55P03", "23505")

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

/** Transaktion mit ihrer Verbindung; gültig, bis `execute` zurückkehrt. */
internal class JdbcTransaction(override val scope: TransactionScope, private val connection: Connection) : Transaction {
    @Volatile
    var closed = false
    private var policyBudget: PostgresPolicyBudget? = null

    fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T {
        check(!closed && policyBudget == null)
        val budget = PostgresPolicyBudget(connection, timeoutMillis)
        policyBudget = budget
        try {
            return budget.read(work)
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
        val scope = scope
        if (tenantId != null && scope is TransactionScope.Tenant && scope.tenantId != tenantId) {
            throw ScopeViolation()
        }
        policyBudget?.beforeRead()
        return connection
    }
}

internal fun Transaction.jdbc(tenantId: TenantId?): Connection =
    (this as? JdbcTransaction ?: error("Transaktion stammt nicht aus PostgresUnitOfWork")).connectionFor(tenantId)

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
