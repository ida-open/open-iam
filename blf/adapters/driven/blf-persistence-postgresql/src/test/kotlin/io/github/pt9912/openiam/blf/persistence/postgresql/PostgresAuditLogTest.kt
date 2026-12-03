package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/** Die Spalten `governance` und `drift` von `blf_audit`, die `PostgresAuditLog` schreibt (SPEC-123 g), SPEC-441 Nr. 7). */
class PostgresAuditLogTest {
    private class Statement(val sql: String) {
        val parameters = mutableMapOf<Int, Any?>()
    }

    private fun resultSet(): ResultSet = Proxy.newProxyInstance(
        ResultSet::class.java.classLoader,
        arrayOf(ResultSet::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "next" -> true
            "getLong" -> 0L
            "getObject", "getString" -> null
            "close" -> null
            else -> error("nicht erwartet: ${method.name}")
        }
    } as ResultSet

    private fun statement(recorded: Statement): PreparedStatement = Proxy.newProxyInstance(
        PreparedStatement::class.java.classLoader,
        arrayOf(PreparedStatement::class.java),
    ) { _, method, args ->
        when (method.name) {
            "setString", "setLong", "setObject", "setTimestamp" -> recorded.parameters[args[0] as Int] = args[1]
            "setNull" -> recorded.parameters[args[0] as Int] = null
            "executeUpdate" -> 1
            "executeQuery" -> resultSet()
            "close" -> null
            else -> error("nicht erwartet: ${method.name}")
        }
    } as PreparedStatement

    private fun append(draft: AuditEventDraft): Statement {
        val statements = mutableListOf<Statement>()
        val connection = Proxy.newProxyInstance(
            Connection::class.java.classLoader,
            arrayOf(Connection::class.java),
        ) { _, method, args ->
            if (method.name != "prepareStatement") error("nicht erwartet: ${method.name}")
            statement(Statement(args[0] as String).also { statements += it })
        } as Connection
        val tenant = TenantId("a")
        val tx = JdbcTransaction(TransactionScope.Tenant(tenant), connection)
        PostgresAuditLog().append(tx, TransactionScope.Tenant(tenant)) { head ->
            AuditRecord(AuditEvent(draft, "p", "e"), Instant.EPOCH).also { assertNull(head.eventHash) }
        }
        return statements.single { it.sql.startsWith("INSERT INTO blf_audit (") }
    }

    private fun draft(governance: Map<String, String>, drift: Map<String, String>) = AuditEventDraft(
        TenantId("a"), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "provisioning-worker"),
        "DRIFT_REPORTED", ObjectRef("MAPPING", null, "kc", 1), Instant.EPOCH, "corr", "EXECUTED",
        governance = governance, drift = drift,
    )

    @Test
    fun `drift steht als Zeilen Schluessel=Wert aufsteigend in der Spalte drift, ohne drift ohne Wert`() {
        val with = append(draft(emptyMap(), mapOf("targetId" to "kc", "finding" to "ACCOUNT_REPLACED", "identityId" to "i")))

        assertTrue(with.sql.contains("governance, drift) VALUES"), with.sql)
        assertEquals("finding=ACCOUNT_REPLACED\nidentityId=i\ntargetId=kc", with.parameters[21])
        assertNull(with.parameters[20])
        val without = append(draft(mapOf("identityId" to "i"), emptyMap()))
        assertNull(without.parameters[21])
        assertEquals("identityId=i", without.parameters[20])
    }
}
