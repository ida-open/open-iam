package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditHeadTest.Call.ENSURE
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditHeadTest.Call.LOCK
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditHeadTest.Call.READ
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresAuditHeadTest {
    private val installation = "werkstatt"
    private val root = AuditJson.installationRoot(installation)
    private val auditId = UUID.fromString("00000000-0000-4000-8000-000000000005")
    private val eventHash = "ab".repeat(32)
    private val sequence = Int.MAX_VALUE.toLong() + 1
    private val entries = mapOf("sequence" to sequence, "audit_id" to auditId, "event_hash" to eventHash)
    private val installed = entries + mapOf("installation_id" to installation, "root_hash" to root)

    @Test
    fun `Schreibzugriff sichert die Kopfzeile vor der Sperre`() {
        val row = Row(mapOf("sequence" to 0L, "audit_id" to null, "event_hash" to null))
        val access = Access(row)

        assertEquals(0L to AuditHead(null, null), tenantHead(access).lockHead())

        assertEquals(listOf(ENSURE, LOCK), access.calls)
        assertEquals(listOf("sequence", "audit_id", "event_hash"), row.columns)
    }

    @Test
    fun `Lesen projiziert einen vorhandenen Kopf mit oder ohne Sperre`() {
        val row = Row(entries)
        val access = Access(row)
        val head = tenantHead(access)

        assertEquals(AuditHead(auditId, eventHash), head.readHead())
        assertEquals(sequence to AuditHead(auditId, eventHash), head.lockExistingHead())

        assertEquals(listOf(READ, LOCK), access.calls)
        assertEquals(List(2) { listOf("sequence", "audit_id", "event_hash") }.flatten(), row.columns)
    }

    @Test
    fun `Fehlender Kopf erhält verschiedene Ausgänge für Lese- und Schreibzugriffe`() {
        val access = Access(null)
        val head = tenantHead(access)

        assertNull(head.readHead())
        assertNull(head.lockExistingHead())
        val failure = assertThrows<IllegalStateException> { head.lockHead() }

        assertEquals("Kettenkopf fehlt", failure.message)
        assertEquals(listOf(READ, LOCK, ENSURE, LOCK), access.calls)
    }

    @Test
    fun `Installationsprüfung liest gültige Bindung vor der Projektion ohne Sperre`() {
        val row = Row(installed)
        val access = Access(row)
        val head = PostgresAuditHead(access, installation, root)

        tenantHead(access).verifyInstallation()
        head.verifyInstallation()
        assertEquals(sequence to AuditHead(auditId, eventHash), head.lockExistingHead())

        assertEquals(listOf(READ, LOCK), access.calls)
        val projected = listOf("installation_id", "root_hash", "sequence", "audit_id", "event_hash")
        assertEquals(projected + projected, row.columns)
    }

    @Test
    fun `Abweichende Installation oder Wurzel endet vor der Projektion`() {
        for ((column, value) in listOf("installation_id" to "labor", "root_hash" to "cd".repeat(32))) {
            val row = Row(installed + (column to value))
            val access = Access(row)
            val head = PostgresAuditHead(access, installation, root)

            val failure = assertThrows<BlfException> { head.verifyInstallation() }

            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals(listOf(READ), access.calls)
            assertEquals(listOf("installation_id", "root_hash"), row.columns)
        }
    }

    private fun tenantHead(access: AuditHeadAccess) = PostgresAuditHead(access, installationId = null, rootHash = null)

    private enum class Call { ENSURE, READ, LOCK }

    private class Access(private val row: AuditRow?) : AuditHeadAccess {
        val calls = mutableListOf<Call>()

        override fun ensure() {
            calls += ENSURE
        }

        override fun <T> read(lock: Boolean, project: (AuditRow) -> T): T? {
            calls += if (lock) LOCK else READ
            return row?.let(project)
        }
    }

    private class Row(private val entries: Map<String, Any?>) : AuditRow {
        val columns = mutableListOf<String>()

        override fun raw(column: String): Any? {
            columns += column
            return entries.getValue(column)
        }

        override fun text(column: String): String? = raw(column) as String?

        override fun integer(column: String): Long = raw(column) as Long

        override fun flag(column: String): Boolean = raw(column) as Boolean

        override fun <T : Any> value(column: String, type: Class<T>): T? = type.cast(raw(column))
    }
}
