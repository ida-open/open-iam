package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId

internal interface CommandBatch {
    fun purge(tenantId: TenantId, cutoff: PostgresTimestamp, limit: Int): Int

    fun eraseTenant(tenantId: TenantId, limit: Int): Int
}

// Bereits gespeicherte Mikrosekundenwerte haben den Nanosekundenrest 0.
internal const val COMMAND_SUBMICRO_OR_ZERO = "COALESCE(created_at_submicro, 0)"
