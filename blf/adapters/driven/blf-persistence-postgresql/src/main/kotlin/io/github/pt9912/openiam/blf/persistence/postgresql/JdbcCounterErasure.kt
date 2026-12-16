package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection

internal class JdbcCounterErasure(
    private val connection: Connection,
    private val tenantId: TenantId,
) : CounterErasure {
    override fun eraseRights(): Int =
        connection.prepareStatement("DELETE FROM blf_policy_revision WHERE tenant_id = ?").use {
            it.setString(1, tenantId.value)
            it.executeUpdate()
        }

    override fun erasePackages(limit: Int): Int = connection.prepareStatement(
        "DELETE FROM blf_package_counter WHERE tenant_id = ? AND package_id IN (" +
            "SELECT package_id FROM blf_package_counter WHERE tenant_id = ? ORDER BY package_id LIMIT ?)",
    ).use {
        it.setString(1, tenantId.value)
        it.setString(2, tenantId.value)
        it.setInt(3, limit)
        it.executeUpdate()
    }
}
