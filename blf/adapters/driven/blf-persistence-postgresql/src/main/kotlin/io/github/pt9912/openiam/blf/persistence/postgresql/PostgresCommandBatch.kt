package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.PreparedStatement
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

internal interface CommandBatch {
    fun purge(tenantId: TenantId, cutoff: CommandTimestamp, limit: Int): Int

    fun eraseTenant(tenantId: TenantId, limit: Int): Int
}

internal data class CommandTimestamp(val utcMicros: OffsetDateTime, val submicroNanos: Long)

internal fun Instant.commandTimestamp() = CommandTimestamp(
    truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC),
    (nano % NANOS_PER_MICROSECOND).toLong(),
)

// Bereits gespeicherte Mikrosekundenwerte haben den Nanosekundenrest 0.
internal const val COMMAND_SUBMICRO_OR_ZERO = "COALESCE(created_at_submicro, 0)"

internal class JdbcCommandBatch(private val connection: Connection) : CommandBatch {
    override fun purge(tenantId: TenantId, cutoff: CommandTimestamp, limit: Int): Int =
        delete(tenantId, "AND caller LIKE 'P%' AND (created_at, $COMMAND_SUBMICRO_OR_ZERO) < (?, ?)") {
            it.setObject(2, cutoff.utcMicros)
            it.setLong(3, cutoff.submicroNanos)
            it.setInt(4, limit)
        }

    override fun eraseTenant(tenantId: TenantId, limit: Int): Int =
        delete(tenantId, "") { it.setInt(2, limit) }

    private fun delete(tenantId: TenantId, filter: String, bind: (PreparedStatement) -> Unit): Int =
        connection.prepareStatement(
            "DELETE FROM blf_command WHERE (tenant_id, caller, operation, command_id) IN (" +
                "SELECT tenant_id, caller, operation, command_id FROM blf_command WHERE tenant_id = ? $filter " +
                "ORDER BY created_at, $COMMAND_SUBMICRO_OR_ZERO, caller, operation, command_id LIMIT ? FOR UPDATE)",
        ).use {
            it.setString(1, tenantId.value)
            bind(it)
            it.executeUpdate()
        }
}
