package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.CONFLICT
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.UNAVAILABLE
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Savepoint
import java.sql.Statement
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Womit die Lesungen enden, die Wächter, Vorschau und Entscheidung erreichen, wenn ihre Anweisung scheitert, an einer
 * Verbindung ohne Datenbank: Nach [arm] wirft die nächste vorbereitete Anweisung, die nicht das Statement-Limit setzt.
 */
class PostgresReadFailureTest {
    private val events = mutableListOf<String>()
    private var armed: SQLException? = null
    private val unitOfWork = PostgresUnitOfWork({ connection() })
    private val tenant = TenantId("werkstatt")
    private val scope = TransactionScope.Tenant(tenant)
    private val id = UUID(0, 1)
    private val states = mapOf("40P01" to CONFLICT, "08006" to UNAVAILABLE, "42883" to UNAVAILABLE)

    private val snapshots = DdlFixtureQuellen.policyDataTypes
    private val registered = PostgresRegisteredObjectStore(snapshots)
    private val objects = PostgresObjectStore()
    private val records = PostgresRecordStore()
    private val relations = PostgresRelationStore(snapshots)
    private val recalculation = PostgresRecalculationStore()
    private val counters = PostgresCounterStore()

    /** Lesungen, die auch die Sicht der Policy stellt. */
    private val viewed = mapOf<String, (Transaction) -> Any?>(
        "find am registrierten Objekt" to { tx -> registered.find(tx, tenant, OBJECT, id, false) },
        "page am registrierten Objekt" to { tx -> registered.page(tx, tenant, OBJECT, null, 1) },
        "equalityForms" to { tx -> registered.equalityForms(tx, tenant, OBJECT, id, "pseudonym") },
        "valueEqualityForms" to { tx -> registered.valueEqualityForms(tx, tenant, OBJECT, id, "pseudonym", "form") },
        "count der Beziehungen" to { tx -> relations.count(tx, tenant, LINK, id, RelationEnd.SOURCE) },
        "bySource" to { tx -> relations.bySource(tx, tenant, LINK, id, null, 1) },
        "byTarget" to { tx -> relations.byTarget(tx, tenant, LINK, id, null, 1) },
    )
    private val reads = viewed + mapOf<String, (Transaction) -> Any?>(
        "Sperre des Zählers" to { tx -> counters.lock(tx, tenant, CounterKey.Rights, CounterMode.SHARED) },
        "Sperre eines Paketzählers" to { tx -> counters.lock(tx, tenant, CounterKey.Package("p"), CounterMode.SHARED) },
        "Lesen des Zählers" to { tx -> counters.lock(tx, tenant, CounterKey.Rights, CounterMode.READ) },
        "get der Datensätze" to { tx ->
            records.get(tx, tenant, RECORDS, listOf(RecordValue.Uuid(id)), LockMode.NONE)
        },
        "find der Datensätze" to { tx -> records.find(tx, tenant, RECORDS, RecordQuery(limit = 1)) },
        "count der Datensätze" to { tx -> records.count(tx, tenant, RECORDS, RecordQuery(limit = 1)) },
        "typeOf am registrierten Objekt" to { tx -> registered.typeOf(tx, tenant, id) },
        "pageByValue" to { tx ->
            registered.pageByValue(tx, tenant, OBJECT, "name", ValueMatch.COLUMN, listOf(TypedValue.Text("x")), null, 1)
        },
        "typeOf am Objekt" to { tx -> objects.typeOf(tx, tenant, id) },
        "find am Objekt" to { tx -> objects.find(tx, tenant, OBJECT, id, false) },
        "page am Objekt" to { tx -> objects.page(tx, tenant, OBJECT, null, 1) },
        "find der Beziehung" to { tx -> relations.find(tx, tenant, LINK, id) },
        "between" to { tx -> relations.between(tx, tenant, LINK, id, id) },
        "unfinished" to { tx -> recalculation.unfinished(tx, tenant, listOf(id)) },
        "openActivations" to { tx -> recalculation.openActivations(tx, tenant) },
        "openCauses" to { tx -> recalculation.openCauses(tx, tenant, listOf(id)) },
        "findBlock" to { tx -> recalculation.findBlock(tx, tenant, id, "name") },
        "blocksOf" to { tx -> recalculation.blocksOf(tx, tenant, id) },
    )

    /**
     * Außerhalb der Frist der Policy endet jede Lesung mit der Art zum Zustand und der `SQLException` als Ursache.
     * Fängt der Aufrufer den Fehler, bleibt die Transaktion abgebrochen.
     *
     * @spec SPEC-388 Nr. 7 e) Fehler außerhalb von withinPolicyBudget
     * @spec SPEC-441 Nr. 2 a) und h) (5)
     */
    @Test
    fun `jede Lesung endet eingestuft und bricht die Transaktion ab`() {
        for ((name, read) in reads) for ((state, kind) in states) {
            val original = SQLException("probe", state)
            events.clear()
            assertThrows<IllegalStateException>("$name $state") {
                unitOfWork.execute(scope) { tx ->
                    arm(original)
                    val failure = assertThrows<TransactionFailed>("$name $state") { read(tx) }
                    assertEquals(kind, failure.kind, "$name $state")
                    assertSame(original, failure.cause, "$name $state")
                }
            }
            assertEquals(listOf("rollback"), events, "$name $state")
        }
    }

    /**
     * In der Frist der Policy melden Ablauf und ein Fehler, der Verbindung und Transaktion nicht betrifft,
     * `POLICY_UNAVAILABLE`, und die Transaktion schreibt danach fest. Konflikt und Verbindungsverlust enden eingestuft
     * an der Lesung und am Ende der Frist; fängt die Policy den Fehler, endet sie trotzdem nicht mit einem Ergebnis.
     *
     * @spec SPEC-388 Nr. 7 e) Fehler in der Frist
     * @spec SPEC-382 Nr. 1 b) TransactionFailed während des Lesens
     */
    @Test
    fun `in der Frist der Policy bleibt roh, was sie als POLICY_UNAVAILABLE meldet`() {
        for ((name, read) in viewed) {
            for (state in listOf("57014", "42883")) {
                events.clear()
                unitOfWork.execute(scope) { tx ->
                    val failure = assertThrows<BlfException>("$name $state") {
                        budget(tx) { arm(SQLException("probe", state)); read(tx) }
                    }
                    assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code, "$name $state")
                }
                assertEquals(listOf("commit"), events, "$name $state")
            }
            for (state in listOf("40P01", "08006")) {
                events.clear()
                val inside = mutableListOf<Throwable?>()
                val failure = assertThrows<TransactionFailed>("$name $state") {
                    unitOfWork.execute(scope) { tx ->
                        budget(tx) {
                            arm(SQLException("probe", state))
                            inside += runCatching { read(tx) }.exceptionOrNull()
                            throw checkNotNull(inside.single())
                        }
                    }
                }
                assertSame(inside.single(), failure, "$name $state")
                assertEquals(states.getValue(state), failure.kind, "$name $state")
                assertEquals(listOf("rollback"), events, "$name $state")
            }
        }
        events.clear()
        assertThrows<IllegalStateException> {
            unitOfWork.execute(scope) { tx ->
                budget(tx) { arm(SQLException("probe", "40P01")); runCatching { viewed.values.first()(tx) } }
            }
        }
        assertEquals(listOf("rollback"), events)
    }

    private fun budget(tx: Transaction, work: () -> Any?) = (tx as JdbcTransaction).withinPolicyBudget(60_000, work)

    private fun arm(failure: SQLException) {
        armed = failure
    }

    private fun connection(): Connection = proxy(Connection::class.java) { method, arguments ->
        when (method.name) {
            "commit" -> null.also { events += "commit" }
            "rollback" -> null.also { if (arguments.isEmpty()) events += "rollback" }
            "setSavepoint" -> proxy(Savepoint::class.java) { call, _ -> error("kein Aufruf: $call") }
            "prepareStatement" ->
                statement(PreparedStatement::class.java, "statement_timeout" !in arguments[0] as String)
            "createStatement" -> statement(Statement::class.java, fails = false)
            else -> answer(method)
        }
    }

    private fun <T : Statement> statement(type: Class<T>, fails: Boolean): T = proxy(type) { method, _ ->
        if (fails && method.name.startsWith("execute")) armed.also { armed = null }?.let { throw it }
        if (method.name == "executeQuery") proxy(ResultSet::class.java) { row, _ -> answer(row) } else answer(method)
    }

    private fun answer(method: Method): Any? = when (method.returnType) {
        Boolean::class.javaPrimitiveType -> true
        Int::class.javaPrimitiveType -> 1
        Long::class.javaPrimitiveType -> 0L
        java.sql.Array::class.java -> proxy(java.sql.Array::class.java) { _, _ -> null }
        else -> null
    }

    private fun <T> proxy(type: Class<T>, call: (Method, Array<out Any?>) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, arguments ->
            call(method, arguments.orEmpty())
        })

    private companion object {
        const val OBJECT = "contract_object"
        const val LINK = "contract_link"
        const val RECORDS = "blf_process_instance"
    }
}
