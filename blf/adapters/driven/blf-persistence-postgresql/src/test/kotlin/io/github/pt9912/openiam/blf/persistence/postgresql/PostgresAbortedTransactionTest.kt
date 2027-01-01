package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.SQLException
import java.sql.SQLFeatureNotSupportedException
import java.sql.Savepoint
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Der Abbruchzustand der `JdbcTransaction` an einer Verbindung ohne Datenbank (SPEC-441 Nr. 2 a)). Die gestellte
 * Verbindung liefert für jede Schnittstelle aus `java.sql` ein gestelltes Objekt, nennt jeden Aufruf, der sie erreicht,
 * und wirft auf Wunsch an genau einer Methode eine `SQLException`.
 */
class PostgresAbortedTransactionTest {
    private val events = mutableListOf<String>()
    private val reached = mutableListOf<String>()
    private val failing = mutableSetOf<String>()
    private var failingState = "40001"
    private var rowFound = true
    private val savepoints = mutableListOf<Savepoint>()
    private var rolledBackTo: Any? = null
    private val unitOfWork = PostgresUnitOfWork({ fake(Connection::class.java) })
    private val scope = TransactionScope.Installation

    /**
     * Eine `SQLException` an der Verbindung selbst, an jeder Art von Anweisung, an Ergebnis, Metadaten aller Art,
     * Array, LOB und an einem über `unwrap` gelieferten Objekt bricht die Transaktion ab, auch wenn `work` sie fängt:
     * `execute` endet mit einer `IllegalStateException`, die Verbindung sieht kein `commit`.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `jede SQLException an einem beobachteten Objekt bricht die Transaktion ab`() {
        val points: Map<String, (Connection) -> Unit> = mapOf(
            "Connection.setSavepoint" to { c -> c.setSavepoint() },
            "Statement.execute" to { c -> c.createStatement().execute("SELECT 1") },
            "PreparedStatement.executeUpdate" to { c -> c.prepareStatement("UPDATE").executeUpdate() },
            "CallableStatement.execute" to { c -> c.prepareCall("CALL probe()").execute() },
            "ResultSet.next" to { c -> c.prepareStatement("SELECT").executeQuery().next() },
            "ResultSetMetaData.getColumnType" to { c ->
                c.prepareStatement("SELECT").executeQuery().metaData.getColumnType(1)
            },
            "ParameterMetaData.getParameterCount" to { c ->
                c.prepareStatement("SELECT").parameterMetaData.parameterCount
            },
            "DatabaseMetaData.getURL" to { c -> c.metaData.url },
            "Array.getArray" to { c -> c.createArrayOf("text", emptyArray()).array },
            "Blob.length" to { c -> c.createBlob().length() },
            "PreparedStatement.executeQuery" to { c ->
                c.prepareStatement("SELECT").unwrap(PreparedStatement::class.java).executeQuery()
            },
        )
        for ((point, action) in points) {
            events.clear()
            assertThrows<IllegalStateException>(point) {
                unitOfWork.execute(scope) { tx ->
                    val connection = tx.jdbc(null)
                    failing += point
                    assertThrows<SQLException>(point) { action(connection) }
                }
            }
            assertEquals(listOf("rollback"), events, point)
        }
    }

    /**
     * Nach dem Abbruch erreicht kein Aufruf die Verbindung, auch nicht über ein vorher geliefertes Objekt; allein das
     * Schließen, die Abfrage des Geschlossenseins und Freigeben laufen durch und erreichen die Verbindung; ihr Ergebnis
     * steht nach `execute` fest, unabhängig vom erwarteten Wurf. `jdbc`, `withinPolicyBudget` und
     * `PolicyDataSource.view` werfen.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `nach dem Abbruch erreicht kein Aufruf die Verbindung`() {
        var released: Result<Boolean>? = null
        var afterRelease: List<String>? = null
        assertThrows<IllegalStateException> {
            unitOfWork.execute(scope) { tx ->
                val c = tx.jdbc(null)
                val statement = c.createStatement()
                val prepared = c.prepareStatement("SELECT")
                val call = c.prepareCall("CALL probe()")
                val rows = prepared.executeQuery()
                val columns = rows.metaData
                val parameters = prepared.parameterMetaData
                val database = c.metaData
                val array = c.createArrayOf("text", emptyArray())
                val blob = c.createBlob()
                val savepoint = c.setSavepoint()
                failing += "Statement.execute"
                assertThrows<SQLException> { statement.execute("SELECT 1") }
                reached.clear()
                val blocked: Map<String, () -> Unit> = mapOf(
                    "createStatement" to { c.createStatement() },
                    "prepareStatement" to { c.prepareStatement("SELECT") },
                    "prepareCall" to { c.prepareCall("CALL probe()") },
                    "setSavepoint" to { c.setSavepoint() },
                    "rollback" to { c.rollback(savepoint) },
                    "releaseSavepoint" to { c.releaseSavepoint(savepoint) },
                    "getMetaData" to { c.metaData },
                    "Statement.execute" to { statement.execute("SELECT 1") },
                    "PreparedStatement.executeQuery" to { prepared.executeQuery() },
                    "CallableStatement.execute" to { call.execute() },
                    "ResultSet.next" to { rows.next() },
                    "ResultSetMetaData.getColumnType" to { columns.getColumnType(1) },
                    "ParameterMetaData.getParameterCount" to { parameters.parameterCount },
                    "DatabaseMetaData.getTables" to { database.getTables(null, null, "%", null) },
                    "Array.getArray" to { array.array },
                    "Blob.length" to { blob.length() },
                    "unwrap" to { prepared.unwrap(PreparedStatement::class.java) },
                    "jdbc" to { tx.jdbc(null) },
                    "withinPolicyBudget" to { (tx as JdbcTransaction).withinPolicyBudget(1_000) { 1 } },
                    "view" to { PostgresPolicyDataSource(emptyList()).view(tx, scope, null) },
                )
                for ((name, action) in blocked) assertThrows<IllegalStateException>(name) { action() }
                released = runCatching {
                    rows.close()
                    statement.close()
                    array.free()
                    rows.isClosed
                }
                afterRelease = reached.toList()
            }
        }
        assertEquals(true, released?.getOrThrow())
        assertEquals(listOf("ResultSet.close", "Statement.close", "Array.free", "ResultSet.isClosed"), afterRelease)
        assertEquals(listOf("rollback"), events)
    }

    /**
     * Ein beobachtetes Argument erreicht die Verbindung als das Objekt, das sie geliefert hat; `unwrap` auf einen Typ
     * außerhalb von `java.sql` ist abgewiesen, ohne abzubrechen; ohne Abbruch schreibt `execute` fest.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `beobachtete Argumente erreichen die Verbindung als sie selbst, ohne Abbruch wird festgeschrieben`() {
        unitOfWork.execute(scope) { tx ->
            val connection = tx.jdbc(null)
            connection.rollback(connection.setSavepoint())
            assertSame(savepoints.single(), rolledBackTo)
            assertThrows<SQLFeatureNotSupportedException> { connection.unwrap(String::class.java) }
        }
        assertEquals(listOf("commit"), events)
    }

    /**
     * Ein `CONFLICT`, das ein Speicher selbst meldet, bricht ab; an einer fremden Transaktion bleibt es unverändert.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `ein selbst gemeldetes CONFLICT bricht die Transaktion ab`() {
        val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
        assertThrows<IllegalStateException> {
            unitOfWork.execute(scope) { tx -> assertSame(conflict, tx.aborting(conflict)) }
        }
        assertSame(conflict, ProbeTransaction(scope).aborting(conflict))
        assertEquals(listOf("rollback"), events)
    }

    /**
     * Im Lesegang der Policy endet eine `SQLException`, die das Budget weiterreicht (hier `40001`), als `CONFLICT` und
     * bricht die Transaktion ab; ebenso bricht ein `TransactionFailed` aus dem gescheiterten Rückrollen auf den
     * Sicherungspunkt ab. `57014` meldet das Budget als `POLICY_UNAVAILABLE`, und die Transaktion schreibt danach fest.
     *
     * @spec SPEC-441 Nr. 2 a)
     * @spec SPEC-388 Nr. 7 e)
     */
    @Test
    fun `der Lesegang der Policy bricht ab ausser nach POLICY_UNAVAILABLE`() {
        aborted { tx ->
            val failure = assertThrows<TransactionFailed> {
                tx.withinPolicyBudget(1_000) { throw SQLException("probe", "40001") }
            }
            assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
        }
        assertEquals(listOf("rollback"), events)
        events.clear()
        aborted { tx ->
            failing += "Connection.rollback"
            assertThrows<TransactionFailed> { tx.withinPolicyBudget(1_000) { throw IllegalArgumentException("probe") } }
        }
        assertEquals(listOf("rollback"), events)
        events.clear()
        unitOfWork.execute(scope) { tx ->
            val failure = assertThrows<BlfException> {
                (tx as JdbcTransaction).withinPolicyBudget(1_000) { throw SQLException("probe", "57014") }
            }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        }
        assertEquals(listOf("commit"), events)
    }

    /**
     * Abbruchrichtung im Lesegang der Policy je Zustand: Beim Lesen bricht jeder Zustand der Klassen `08`, `25`, `2D`,
     * `3B`, `40` und `57` außer `57014` ab, ebenso ein `CONFLICT` außerhalb dieser Klassen (`55P03`); ein Fehler vor
     * dem Lesen bricht ab, auch mit einem Zustand außerhalb der Klassen. Der Abbruch endet als `TransactionFailed` mit
     * der Art des Zustands und der `SQLException` als Ursache. Ein Zustand außerhalb der Klassen beim Lesen, auch
     * `23505`, meldet `POLICY_UNAVAILABLE`, und die Transaktion schreibt danach fest.
     *
     * @spec SPEC-388 Nr. 7 e)
     * @spec SPEC-441 Nr. 2 a) und h) (5)
     */
    @Test
    fun `die Abbruchrichtung im Lesegang der Policy folgt Zustand und Zeitpunkt`() {
        val conflicts = setOf("40001", "40P01", "55P03")
        for (state in listOf("08006", "25P02", "2D000", "3B001", "40002", "57P01") + conflicts) {
            events.clear()
            aborted { tx ->
                val failure = assertThrows<TransactionFailed>(state) {
                    tx.withinPolicyBudget(1_000) { throw SQLException("probe", state) }
                }
                assertEquals(state in conflicts, failure.kind == TransactionFailed.Kind.CONFLICT, state)
                assertEquals(state !in conflicts, failure.kind == TransactionFailed.Kind.UNAVAILABLE, state)
                assertEquals(state, (failure.cause as SQLException).sqlState)
            }
            assertEquals(listOf("rollback"), events, state)
        }
        events.clear()
        failingState = "42P01"
        aborted { tx ->
            failing += "Statement.executeQuery"
            val failure = assertThrows<TransactionFailed> { tx.withinPolicyBudget(1_000) { 1 } }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
            assertEquals("42P01", (failure.cause as SQLException).sqlState)
        }
        assertEquals(listOf("rollback"), events)
        for (state in listOf("42P01", "23505")) {
            events.clear()
            unitOfWork.execute(scope) { tx ->
                val failure = assertThrows<BlfException>(state) {
                    (tx as JdbcTransaction).withinPolicyBudget(1_000) { throw SQLException("probe", state) }
                }
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
            }
            assertEquals(listOf("commit"), events, state)
        }
    }

    /**
     * Die fünf Operationen, die einen vom Aufrufer bestimmten Schlüssel neu anlegen: Eine Eindeutigkeitsverletzung ist
     * dort `CONFLICT`, bricht ab und trägt die `SQLException` als Ursache; ein anderer Fehler derselben Anweisung
     * bleibt `UNAVAILABLE`.
     *
     * @spec SPEC-441 Nr. 2 h) (5)
     */
    @Test
    fun `eine Eindeutigkeitsverletzung beim Anlegen eines gelesenen Schlüssels ist CONFLICT`() {
        rowFound = false
        for ((name, action) in creations) {
            assertEquals(TransactionFailed.Kind.CONFLICT, failingWrite("23505", name, action), name)
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failingWrite("23514", name, action), name)
        }
    }

    /**
     * Eine Eindeutigkeitsverletzung, die keine der anlegenden Operationen meldet und kein Speicher übersetzt, ist
     * `UNAVAILABLE`, auch beim Erhöhen eines geführten Zählers.
     *
     * @spec SPEC-441 Nr. 2 h) (5)
     */
    @Test
    fun `eine Eindeutigkeitsverletzung an einer anderen Operation ist UNAVAILABLE`() {
        rowFound = true
        val others = mapOf<String, (Transaction) -> Unit>(
            "CounterStore.lock an einem geführten Zähler" to creations.getValue("CounterStore.lock"),
            "TenantRegistry.update" to { tx -> PostgresTenantRegistry().update(tx, tenantRow, 1) },
            "RecalculationStore.updateActivation" to { tx ->
                PostgresRecalculationStore().updateActivation(tx, tenant, activation, 1)
            },
            "CommandStore.dropDigests" to { tx -> PostgresCommandStore().dropDigests(tx, tenant, UUID(0, 1)) },
        )
        for ((name, action) in others) {
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failingWrite("23505", name, action), name)
        }
    }

    private val tenant = TenantId("werkstatt")
    private val tenantRow = Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH)
    private val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val activation = ActivationJob(tenant, "profil", 1, "person", causes, null, false, 1)
    private val job = RecalculationJob(
        tenant, UUID(0, 1), UUID(0, 2), "person", RuleVersion("profil", "1"), RecalculationCause.Change(UUID(0, 3)), 1,
        causes, RecalculationStatus.PENDING, 0, Instant.EPOCH, 1, null,
    )
    private val record = CommandRecord(
        CommandKey(tenant, CommandCaller.Process(UUID(0, 4)), "op", "id"), Instant.EPOCH, null, null, emptyList(), "{}",
        emptyList(),
    )
    private val creations = mapOf<String, (Transaction) -> Unit>(
        "TenantRegistry.insert" to { tx -> PostgresTenantRegistry().insert(tx, tenantRow) },
        "CounterStore.lock" to { tx ->
            PostgresCounterStore().lock(tx, tenant, CounterKey.Package("profil"), CounterMode.ADVANCE, null)
        },
        "RecalculationStore.insert" to { tx -> PostgresRecalculationStore().insert(tx, tenant, job) },
        "RecalculationStore.insertActivation" to { tx ->
            PostgresRecalculationStore().insertActivation(tx, tenant, activation)
        },
        "CommandStore.put" to { tx -> PostgresCommandStore().put(tx, tenant, record) },
    )

    /** Die Ursache, mit der `execute` endet, wenn die erste Schreibanweisung von [action] mit [state] scheitert. */
    private fun failingWrite(state: String, name: String, action: (Transaction) -> Unit): TransactionFailed.Kind {
        events.clear()
        failing += "PreparedStatement.executeUpdate"
        failingState = state
        val failure = assertThrows<TransactionFailed>(name) { unitOfWork.execute(scope, action) }
        assertEquals(state, (failure.cause as SQLException).sqlState, name)
        assertEquals(listOf("rollback"), events, name)
        assertTrue(failing.isEmpty(), name)
        return failure.kind
    }

    /** [work] kehrt normal zurück; `execute` endet mit einer `IllegalStateException`. */
    private fun aborted(work: (JdbcTransaction) -> Unit) {
        assertThrows<IllegalStateException> { unitOfWork.execute(scope) { tx -> work(tx as JdbcTransaction) } }
    }

    private fun <T> fake(type: Class<T>): T = type.cast(
        Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { proxy, method, arguments ->
            if (method.declaringClass == Any::class.java) {
                objectMethod(proxy, method, arguments)
            } else {
                call(type, method, arguments.orEmpty())
            }
        },
    )

    private fun objectMethod(proxy: Any, method: Method, arguments: Array<out Any?>?): Any = when (method.name) {
        "hashCode" -> System.identityHashCode(proxy)
        "equals" -> proxy === arguments?.single()
        else -> "fake"
    }

    private fun call(type: Class<*>, method: Method, values: Array<out Any?>): Any? {
        val name = "${type.simpleName}.${method.name}"
        reached += name
        if (failing.remove(name)) throw SQLException(name, failingState)
        return if (type == Connection::class.java) connectionCall(method, values) else answerFor(method, values)
    }

    private fun connectionCall(method: Method, values: Array<out Any?>): Any? = when {
        method.name in setOf("commit", "rollback") && values.isEmpty() -> null.also { events += method.name }
        method.name == "rollback" -> null.also { rolledBackTo = values.single() }
        method.name == "setSavepoint" -> fake(Savepoint::class.java).also { savepoints += it }
        else -> answerFor(method, values)
    }

    private fun answerFor(method: Method, values: Array<out Any?>): Any? =
        if (method.name == "next") {
            rowFound
        } else if (method.name == "unwrap") {
            (values.single() as Class<*>).takeIf { it.isInterface }?.let { fake(it) }
        } else {
            answer(method.returnType)
        }

    private fun answer(type: Class<*>): Any? = when {
        type == Boolean::class.javaPrimitiveType -> true
        type == Int::class.javaPrimitiveType -> 1
        type == Long::class.javaPrimitiveType -> 0L
        type == String::class.java -> "probe"
        type.isInterface && type.packageName == "java.sql" -> fake(type)
        else -> null
    }
}
