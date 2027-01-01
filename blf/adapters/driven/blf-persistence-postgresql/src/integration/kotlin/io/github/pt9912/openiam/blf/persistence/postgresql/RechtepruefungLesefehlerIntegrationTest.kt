package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BudgetedPolicyReadView
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.CONFLICT
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind.UNAVAILABLE
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.POLICYDATEN
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.SQLException
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Lesungen von Wächter, Vorschau und Entscheidung an PostgreSQL, wenn der Server sie mit einem Fehler beendet: Statt
 * der nächsten vorbereiteten Anweisung nach [Quelle.failNext], die nicht das Statement-Limit setzt, führt die
 * Verbindung einen Block aus, den der Server mit dem gewählten SQLState abbricht.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class RechtepruefungLesefehlerIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val snapshots = DdlFixtureQuellen.policyDataTypes
    private val source = PostgresPolicyDataSource(snapshots)
    private val records = PostgresRecordStore()
    private val recalculation = PostgresRecalculationStore()
    private val counters = PostgresCounterStore()
    private val tenant = ContractTenants.A
    private val scope = TransactionScope.Tenant(tenant)
    private val id = UUID(0, 1)
    private val states = mapOf("40P01" to CONFLICT, "08006" to UNAVAILABLE, "42883" to UNAVAILABLE)

    private val sicht = mapOf<String, (PolicyReadView) -> Any?>(
        "Objekt" to { it.find("contract_object", id) },
        "Seite der Objekte" to { it.page("contract_object", null, 1) },
        "Gleichheitsformen" to { it.equalityForms("contract_object", id, "pseudonym") },
        "Gleichheitsformen je Wert" to { it.valueEqualityForms("contract_object", id, "pseudonym", "form") },
        "Zahl der Beziehungen" to { it.count("contract_link", id, RelationEnd.SOURCE) },
        "Beziehungen der Quelle" to { it.relations("contract_link", id, RelationEnd.SOURCE, null, 1) },
        "Beziehungen des Ziels" to { it.relations("contract_link", id, RelationEnd.TARGET, null, 1) },
    )

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /**
     * Datensätze, aus denen der Wächter Rollen liest, und die Sperre des Rechtezählers.
     *
     * @spec SPEC-388 Nr. 1 a) TransactionFailed der übrigen Verträge
     * @spec SPEC-441 Nr. 2 h) (5)
     */
    @Test
    fun `Datensaetze und Sperre der Zaehler enden eingestuft`() = eingestuft(
        REFERENZSCHEMA,
        mapOf(
            "get" to { tx -> records.get(tx, tenant, SAETZE, listOf(RecordValue.Uuid(id)), LockMode.NONE) },
            "find" to { tx -> records.find(tx, tenant, SAETZE, RecordQuery(limit = 1)) },
            "count" to { tx -> records.count(tx, tenant, SAETZE, RecordQuery(limit = 1)) },
            "Sperre" to { tx -> counters.lock(tx, tenant, CounterKey.Rights, CounterMode.SHARED) },
            "Zähler" to { tx -> counters.lock(tx, tenant, CounterKey.Rights, CounterMode.READ) },
        ),
    )

    /**
     * Objekt, Gleichheitsformen und Beziehungen durch die Lesesicht, außerhalb der Frist der Policy.
     *
     * @spec SPEC-388 Nr. 1 a) TransactionFailed der Sicht
     * @spec SPEC-388 Nr. 7 e) Fehler außerhalb von withinPolicyBudget
     */
    @Test
    fun `die Lesesicht des Waechters endet eingestuft`() = eingestuft(
        POLICYDATEN, sicht.mapValues { (_, read) -> { tx -> read(source.view(tx, scope, null)) } },
    )

    /**
     * Offene Aufträge, Aktivierungen, Ursachen und Vermerke, die die Vorschau liest.
     *
     * @spec SPEC-388 Nr. 1 a) TransactionFailed der Vorschau
     * @spec SPEC-441 Nr. 2 h) (5)
     */
    @Test
    fun `die Lesungen der Neuberechnung enden eingestuft`() = eingestuft(
        REFERENZSCHEMA,
        mapOf(
            "unfinished" to { tx -> recalculation.unfinished(tx, tenant, listOf(id)) },
            "openActivations" to { tx -> recalculation.openActivations(tx, tenant) },
            "openCauses" to { tx -> recalculation.openCauses(tx, tenant, listOf(id)) },
            "findBlock" to { tx -> recalculation.findBlock(tx, tenant, id, "name") },
            "blocksOf" to { tx -> recalculation.blocksOf(tx, tenant, id) },
        ),
    )

    /**
     * Konflikt und Verbindungsverlust einer Lesung in der Frist der Policy.
     *
     * @spec SPEC-382 Nr. 1 b) TransactionFailed während des Lesens
     * @spec SPEC-388 Nr. 7 e) Verbindung und Transaktion in der Frist
     */
    @Test
    fun `Konflikt und Verbindungsverlust in der Frist enden eingestuft`() = eingestuft(
        POLICYDATEN,
        sicht.mapValues { (_, read) ->
            { tx ->
                val view = source.view(tx, scope, null) as BudgetedPolicyReadView
                view.withinPolicyBudget(FRIST_MILLIS) { read(view) }
            }
        },
        listOf("40P01", "08006"),
    )

    /**
     * Ablauf der Frist und ein Fehler, der Verbindung und Transaktion nicht betrifft: Die Transaktion liest danach
     * dieselbe Stelle und schreibt fest.
     *
     * @spec SPEC-388 Nr. 7 e) Fehler in der Frist
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `nach POLICY_UNAVAILABLE liest die Transaktion dieselbe Stelle`() {
        val quelle = Quelle(umgebung.datenbank(POLICYDATEN))
        for ((name, read) in sicht) for (state in listOf("57014", "42883")) {
            quelle.unit.execute(scope) { tx ->
                val view = source.view(tx, scope, null) as BudgetedPolicyReadView
                val failure = assertThrows<BlfException>("$name $state") {
                    view.withinPolicyBudget(FRIST_MILLIS) {
                        quelle.failNext(state)
                        read(view)
                    }
                }
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code, "$name $state")
                read(view)
            }
        }
    }

    private fun eingestuft(
        vorlage: String, reads: Map<String, (Transaction) -> Any?>, gewaehlt: Collection<String> = states.keys,
    ) {
        val quelle = Quelle(umgebung.datenbank(vorlage))
        for ((name, read) in reads) for (state in gewaehlt) {
            quelle.unit.execute(scope) { tx -> read(tx) }
            val seen = mutableListOf<Throwable>()
            val failure = assertThrows<TransactionFailed>("$name $state") {
                quelle.unit.execute(scope) { tx ->
                    quelle.failNext(state)
                    try {
                        read(tx)
                    } catch (failed: Exception) {
                        seen += failed
                        throw failed
                    }
                }
            }
            assertEquals(listOf<Throwable>(failure), seen, "$name $state")
            assertEquals(states.getValue(state), failure.kind, "$name $state")
            assertEquals(state, (failure.cause as SQLException).sqlState, "$name $state")
        }
    }

    /** Verbindungen zu [url] mit einem Serverfehler an der nächsten Anweisung nach [failNext]. */
    private class Quelle(private val url: String) {
        private var next: String? = null
        val unit = PostgresUnitOfWork { verbindung() }

        fun failNext(state: String) {
            next = state
        }

        private fun verbindung(): Connection {
            val connection = DriverManager.getConnection(url)
            return stellvertreter(Connection::class.java) { method, arguments ->
                val result = aufrufen(connection, method, arguments)
                if (result !is PreparedStatement || "statement_timeout" in arguments[0] as String) result
                else stellvertreter(PreparedStatement::class.java) { call, values ->
                    if (call.name.startsWith("execute")) abbrechen(connection)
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

    private companion object {
        const val SAETZE = "blf_process_instance"
        const val FRIST_MILLIS = 60_000L
    }
}
