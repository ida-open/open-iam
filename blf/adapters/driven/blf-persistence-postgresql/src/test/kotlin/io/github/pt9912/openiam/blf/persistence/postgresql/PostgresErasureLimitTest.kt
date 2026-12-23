package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Das `limit` jeder löschenden Operation der Speicher an einer Verbindung ohne Datenbank, die Anweisungen mitschreibt.
 * Jede Schreibanweisung nennt eine Zeile, jede Abfrage mit `LIMIT` liefert eine, eine andere keine. Den Tresor hält
 * `PostgresPseudonymVaultTest`.
 */
class PostgresErasureLimitTest {
    private val statements = mutableListOf<Statement>()
    private val unitOfWork = PostgresUnitOfWork({ connection() })
    private val tenant = TenantId("werkstatt")
    private val snapshots = listOf(SchemaSnapshot(
        "person", "schema",
        listOf(PropertyDefinition("mail", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC)),
        listOf(RelationDefinition("leads", "person", 0, null)),
    ))
    private val objects = PostgresRegisteredObjectStore(snapshots)
    private val records = PostgresRecordStore(
        emptySet(), setOf("blf_probe"),
        RecordErasure.of(mapOf("blf_probe" to SchemaTable(
            mapOf("tenant_id" to SchemaColumn(SchemaColumnType.TEXT, true)), listOf("tenant_id"),
        ))),
    )
    private val operations: Map<String, (Transaction, Int) -> Int> = mapOf(
        "ObjectStore.eraseTenant" to { tx, limit -> objects.eraseTenant(tx, tenant, limit) },
        "ObjectStore.removeForms" to { tx, limit -> objects.removeForms(tx, tenant, "person", "mail", "key", limit) },
        "RelationStore.eraseTenant" to { tx, limit -> PostgresRelationStore(snapshots).eraseTenant(tx, tenant, limit) },
        "StandCauseStore.eraseTenant" to { tx, limit -> PostgresStandCauseStore(objects).eraseTenant(tx, tenant, limit) },
        "CounterStore.eraseTenant" to { tx, limit -> PostgresCounterStore().eraseTenant(tx, tenant, limit) },
        "OutboxStore.eraseTenant" to { tx, limit -> PostgresOutboxStore().eraseTenant(tx, tenant, limit) },
        "OutboxStore.purgeSent" to { tx, limit -> PostgresOutboxStore().purgeSent(tx, tenant, Instant.EPOCH, limit) },
        "RecalculationStore.eraseTenant" to { tx, limit -> PostgresRecalculationStore().eraseTenant(tx, tenant, limit) },
        "CommandStore.eraseTenant" to { tx, limit -> PostgresCommandStore().eraseTenant(tx, tenant, limit) },
        "CommandStore.purge" to { tx, limit -> PostgresCommandStore().purge(tx, tenant, Instant.EPOCH, limit) },
        "RecordStore.eraseTenant" to { tx, limit -> records.eraseTenant(tx, tenant, limit) },
    )

    /**
     * @spec SPEC-441 Nr. 4 d) · ein `limit` unter 1 ist ein Programmfehler vor jedem Zugriff
     * @spec SPEC-446 Nr. 3 i) · dasselbe am `RecordStore`
     */
    @Test
    fun `ein Löschlimit unter 1 ist an jedem Speicher ein Programmfehler vor jeder Anweisung`() {
        for ((name, operation) in operations) {
            for (limit in listOf(0, -1)) {
                val failure = assertThrows<RuntimeException>("$name mit $limit") {
                    unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> operation(tx, limit) }
                }
                assertEquals(IllegalArgumentException::class.java, failure.javaClass, "$name mit $limit")
                assertEquals(emptyList<Statement>(), statements, "$name mit $limit")
            }
        }
    }

    /**
     * @spec SPEC-441 Nr. 4 d) · `limit` 1 entfernt höchstens einen Datensatz
     * @spec SPEC-446 Nr. 3 i) · dasselbe am `RecordStore`
     */
    @Test
    fun `ein Löschlimit von 1 bindet eins und endet nach einem Datensatz`() {
        for ((name, operation) in operations) {
            statements.clear()
            val removed = unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> operation(tx, 1) }

            assertEquals(1, removed, name)
            val limited = statements.filter { "LIMIT ?" in it.sql }
            if (name != "CounterStore.eraseTenant") assertEquals(1, limited.size, name)
            assertTrue(limited.all { it.parameters.values.last() == 1 }, name)
        }
    }

    private data class Statement(val sql: String, val parameters: MutableMap<Int, Any?> = sortedMapOf())

    private fun connection(): Connection = fake { method, arguments ->
        when (method.name) {
            "prepareStatement" -> prepared(Statement(arguments.first() as String).also { statements += it })
            "createStatement", "prepareCall" -> error("nicht erwartet: ${method.name}")
            else -> null
        }
    }

    private fun prepared(statement: Statement): PreparedStatement = fake { method, arguments ->
        when {
            method.name.startsWith("set") -> null.also { statement.parameters[arguments.first() as Int] = arguments[1] }
            method.name == "executeUpdate" -> 1
            method.name == "executeQuery" -> rows("LIMIT ?" in statement.sql)
            method.name == "execute" -> true
            else -> null
        }
    }

    private fun rows(filled: Boolean): ResultSet {
        var open = filled
        return fake { method, _ ->
            when (method.name) {
                "next" -> open.also { open = false }
                "getObject" -> UUID(0, 1)
                else -> null
            }
        }
    }

    private inline fun <reified T> fake(crossinline answer: (Method, Array<out Any?>) -> Any?): T = Proxy.newProxyInstance(
        T::class.java.classLoader, arrayOf(T::class.java),
    ) { _, method, arguments -> answer(method, arguments.orEmpty()) } as T
}
