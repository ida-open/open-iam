package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/**
 * `PostgresAuditLog.append` gegen aufgezeichnete Statements: die Spalten `governance` und `drift` von `blf_audit`
 * (SPEC-123 g), SPEC-441 Nr. 7), Reihenfolge der Statements, Folgenummer, Kopf-UPDATE und Mandanten-Prüfung.
 */
class PostgresAuditLogTest {
    private class Statement(val sql: String) {
        val parameters = mutableMapOf<Int, Any?>()
    }

    private val headAuditId = UUID.fromString("00000000-0000-0000-0000-0000000000aa")

    private fun resultSet(sequence: Long): ResultSet = Proxy.newProxyInstance(
        ResultSet::class.java.classLoader,
        arrayOf(ResultSet::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "next" -> true
            "getLong" -> sequence
            "getObject" -> headAuditId
            "getString" -> "kopf-hash"
            "close" -> null
            else -> error("nicht erwartet: ${method.name}")
        }
    } as ResultSet

    private fun statement(recorded: Statement, sequence: Long): PreparedStatement = Proxy.newProxyInstance(
        PreparedStatement::class.java.classLoader,
        arrayOf(PreparedStatement::class.java),
    ) { _, method, args ->
        when (method.name) {
            "setString", "setLong", "setObject", "setTimestamp" -> recorded.parameters[args[0] as Int] = args[1]
            "setNull" -> recorded.parameters[args[0] as Int] = null
            "executeUpdate" -> 1
            "executeQuery" -> resultSet(sequence)
            "close" -> null
            else -> error("nicht erwartet: ${method.name}")
        }
    } as PreparedStatement

    private fun appendAll(
        draft: AuditEventDraft,
        sequence: Long = 0L,
        statements: MutableList<Statement> = mutableListOf(),
        onSeal: (AuditHead) -> Unit = {},
    ): List<Statement> {
        val connection = Proxy.newProxyInstance(
            Connection::class.java.classLoader,
            arrayOf(Connection::class.java),
        ) { _, method, args ->
            if (method.name != "prepareStatement") error("nicht erwartet: ${method.name}")
            statement(Statement(args[0] as String).also { statements += it }, sequence)
        } as Connection
        val tenant = TenantId("a")
        val tx = JdbcTransaction(TransactionScope.Tenant(tenant), connection)
        PostgresAuditLog().append(tx, TransactionScope.Tenant(tenant)) { head ->
            onSeal(head)
            AuditRecord(AuditEvent(draft, "p", "e"), Instant.EPOCH)
        }
        return statements
    }

    private fun append(draft: AuditEventDraft): Statement =
        appendAll(draft).single { it.sql.startsWith("INSERT INTO blf_audit (") }

    private fun draft(
        governance: Map<String, String>,
        drift: Map<String, String>,
        tenant: String = "a",
    ) = AuditEventDraft(
        TenantId(tenant), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "provisioning-worker"),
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

    @Test
    fun `die Kette entsteht in der Reihenfolge Kopf anlegen, Kopf sperren, einfuegen, Kopf fortschreiben`() {
        val statements = appendAll(draft(emptyMap(), emptyMap()))

        assertEquals(4, statements.size)
        assertTrue(statements[0].sql.startsWith("INSERT INTO blf_audit_head"), statements[0].sql)
        assertTrue(statements[1].sql.endsWith("FOR UPDATE"), statements[1].sql)
        assertTrue(statements[2].sql.startsWith("INSERT INTO blf_audit ("), statements[2].sql)
        assertTrue(statements[3].sql.startsWith("UPDATE blf_audit_head SET"), statements[3].sql)
        statements.forEach { assertEquals("a", it.parameters[if (it === statements[3]) 4 else 1]) }
    }

    @Test
    fun `die Folgenummer des Eintrags und des Kopfs ist die des Kopfs plus eins, seal sieht den Kopf`() {
        var sealed: AuditHead? = null
        val statements = appendAll(draft(emptyMap(), emptyMap()), sequence = 41L) { sealed = it }

        assertEquals(42L, statements[2].parameters[2])
        assertEquals(42L, statements[3].parameters[1])
        assertEquals(AuditHead(headAuditId, "kopf-hash"), sealed)
    }

    @Test
    fun `der Kopf nimmt Audit-Id und Hash des Eintrags auf`() {
        val update = appendAll(draft(emptyMap(), emptyMap())).last()

        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), update.parameters[2])
        assertEquals("e", update.parameters[3])
    }

    @Test
    fun `ein Ereignis eines anderen Mandanten wird abgewiesen, ohne zu schreiben`() {
        val statements = mutableListOf<Statement>()
        val error = assertThrows(IllegalStateException::class.java) {
            appendAll(draft(emptyMap(), emptyMap(), tenant = "b"), statements = statements)
        }

        assertEquals("Ereignis eines anderen Mandanten", error.message)
        assertEquals(2, statements.size)
    }
}
