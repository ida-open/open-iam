package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.Approver
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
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
 * `PostgresAuditLog.append` gegen aufgezeichnete Statements, nicht gegen eine Datenbank (ein Lesen aus der Spalte liegt
 * in `KetteMitDriftIntegrationTest` unter `make integration-test`): die Spalten `governance` und `drift` von
 * `blf_audit`, Reihenfolge der Statements, Folgenummer, Kopf-UPDATE und Mandanten-Prüfung.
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
        governance: Governance? = null,
        drift: Drift? = null,
        tenant: String = "a",
    ) = AuditEventDraft(
        TenantId(tenant), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "provisioning-worker"),
        "DRIFT_REPORTED", ObjectRef("MAPPING", null, "kc", 1), Instant.EPOCH, "corr", "EXECUTED",
        governance = governance, drift = drift,
    )

    /**
     * Die Spalten und ihre JSON-Form wählt der Adapter; die Felder von `drift` und `governance` stehen darin.
     *
     * @spec SPEC-123 g)
     * @spec SPEC-441 Nr. 7
     */
    @Test
    fun `drift steht als kanonisches JSON in der Spalte drift, ohne drift ohne Wert`() {
        val with = append(draft(null, Drift("kc", "ACCOUNT_REPLACED", count = 2, identityId = "i", found = true)))

        assertTrue(with.sql.contains("governance, drift, policy_change, payload, occurred_at_submillis"), with.sql)
        assertTrue(with.sql.contains("appended_at_submicro, ids_are_json) VALUES"), with.sql)
        assertEquals(
            """{"count":2,"finding":"ACCOUNT_REPLACED","found":true,"identityId":"i","targetId":"kc"}""",
            with.parameters[21],
        )
        assertNull(with.parameters[20])
        val without = append(draft(Governance("CREATE", identityId = "i"), null))
        assertNull(without.parameters[21])
        assertEquals("""{"identityId":"i","transition":"CREATE"}""", without.parameters[20])
    }

    /** @spec SPEC-441 Nr. 7 */
    @Test
    fun `der gebundene Wert fuer governance liest sich unveraendert zurueck, geschachtelt, mit Zeilenumbruch und Gleichheit`() {
        val governance = Governance(
            transition = "END",
            endReason = "a=b\nc=d",
            validFrom = Instant.parse("2026-12-03T10:00:00.123Z"),
            approver = Approver("https://idp", "p=1\n2", "i"),
            before = mapOf("owners" to listOf("x=y\nz", "\"q\""), "approvalRequired" to true, "maxAssignmentDays" to 30L),
            after = mapOf("approvalStages" to listOf(mapOf("principals" to listOf("a\nb=c"), "stage" to 1L))),
        )

        val stored = append(draft(governance, null)).parameters[20] as String

        assertEquals(governance, AuditJson.readGovernance(stored))
        assertEquals(false, stored.contains('\n'), "der Zeilenumbruch im Wert steht maskiert in der Spalte")
    }

    /** @spec SPEC-123 Manipulationserkennung a) (3) */
    @Test
    fun `occurred_at traegt den Zeitpunkt in der Form des Hashes, auf Millisekunden abgeschnitten`() {
        val at = Instant.parse("2026-12-03T10:00:00.123456789Z")
        val stored = append(draft().copy(occurredAt = at)).parameters[11]

        assertEquals("2026-12-03T10:00:00.123Z", stored)
    }

    /**
     * Dass der Kopf zuerst angelegt wird, gilt so im Code; die Spezifikation nennt das Sperren, das Übergeben an `seal`
     * und das Speichern des neuen Kopfs.
     *
     * @spec SPEC-441 Nr. 7
     */
    @Test
    fun `die Kette entsteht in der Reihenfolge Kopf anlegen, Kopf sperren, einfuegen, Kopf fortschreiben`() {
        val statements = appendAll(draft())

        assertEquals(4, statements.size)
        assertTrue(statements[0].sql.startsWith("INSERT INTO blf_audit_head"), statements[0].sql)
        assertTrue(statements[1].sql.endsWith("FOR UPDATE"), statements[1].sql)
        assertTrue(statements[2].sql.startsWith("INSERT INTO blf_audit ("), statements[2].sql)
        assertTrue(statements[3].sql.startsWith("UPDATE blf_audit_head SET"), statements[3].sql)
        statements.forEach { assertEquals("a", it.parameters[if (it === statements[3]) 4 else 1]) }
    }

    /**
     * Die Folgenummer ist kein Feld des Ereignisses; ihre Zählung gilt so im Code. Die Spezifikation nennt, dass `seal`
     * den Kopf erhält.
     *
     * @spec SPEC-441 Nr. 7
     */
    @Test
    fun `die Folgenummer des Eintrags und des Kopfs ist die des Kopfs plus eins, seal sieht den Kopf`() {
        var sealed: AuditHead? = null
        val statements = appendAll(draft(), sequence = 41L) { sealed = it }

        assertEquals(42L, statements[2].parameters[2])
        assertEquals(42L, statements[3].parameters[1])
        assertEquals(AuditHead(headAuditId, "kopf-hash"), sealed)
    }

    /** @spec SPEC-441 Nr. 7 */
    @Test
    fun `der Kopf nimmt Audit-Id und Hash des Eintrags auf`() {
        val update = appendAll(draft()).last()

        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), update.parameters[2])
        assertEquals("e", update.parameters[3])
    }

    /**
     * Der Entwurf kommt aus `seal`; stammt er von einem anderen Mandanten als die Kette, wirft `append` eine
     * `IllegalStateException`, nachdem es den Kopf angelegt und gesperrt hat, und schreibt kein Ereignis. SPEC-441
     * Nr. 2 g) nennt für einen Mandanten, der nicht zum `scope` passt, die `ScopeViolation` vor jedem Zugriff; ob das
     * Ergebnis von `seal` darunter fällt, steht offen.
     */
    @Test
    fun `ein Entwurf eines anderen Mandanten führt zu keinem Ereignis-Insert`() {
        val statements = mutableListOf<Statement>()
        val error = assertThrows(IllegalStateException::class.java) {
            appendAll(draft(tenant = "b"), statements = statements)
        }

        assertEquals("Ereignis gehört nicht zur Kette", error.message)
        assertEquals(2, statements.size)
    }
}
