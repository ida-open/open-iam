package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.UUID

/** Aktivierungen und offene Urheber nach SPEC-441 Nr. 6. */
internal class PostgresRecalculationInputs : RecalculationStoreInputs {
    override fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob) {
        if (activation.tenantId != tenantId) throw ScopeViolation()
        tx.jdbc(tenantId).prepareStatement(
            "INSERT INTO blf_activation_job (tenant_id, package_id, sequence, type_id, causes, cursor, " +
                "completed, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, package_id, sequence, type_id) DO NOTHING",
        ).use {
            it.bindActivationKey(tenantId, activation, 1)
            it.bindActivationFields(activation, 5)
            it.executeUpdate()
        }
    }

    override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM blf_activation_job WHERE tenant_id = ? AND NOT completed " +
                "ORDER BY package_id, sequence, type_id",
        ).use {
            it.setString(1, tenantId.value)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) add(ActivationJob(
                        tenantId, rows.getString("package_id"), rows.getLong("sequence"), rows.getString("type_id"),
                        rows.recalculationCauses(), rows.getObject("cursor", UUID::class.java),
                        rows.getBoolean("completed"), rows.getLong("version"),
                    ))
                }
            }
        }

    override fun updateActivation(
        tx: Transaction,
        tenantId: TenantId,
        activation: ActivationJob,
        expectedVersion: Long,
    ): Boolean {
        if (activation.tenantId != tenantId) throw ScopeViolation()
        return tx.jdbc(tenantId).prepareStatement(
            "UPDATE blf_activation_job SET causes = ?, cursor = ?, completed = ?, version = ? WHERE tenant_id = ? " +
                "AND package_id = ? AND sequence = ? AND type_id = ? AND version = ?",
        ).use {
            it.bindActivationFields(activation, 1)
            it.bindActivationKey(tenantId, activation, 5)
            it.setLong(9, expectedVersion)
            it.executeUpdate() == 1
        }
    }

    private fun PreparedStatement.bindActivationKey(tenantId: TenantId, job: ActivationJob, first: Int) {
        setString(first, tenantId.value)
        setString(first + 1, job.packageId)
        setLong(first + 2, job.sequence)
        setString(first + 3, job.typeId)
    }

    private fun PreparedStatement.bindActivationFields(job: ActivationJob, first: Int) {
        bindRecalculationJson(first, CauseSetCodec.write(job.causes))
        setObject(first + 1, job.cursor)
        setBoolean(first + 2, job.completed)
        setLong(first + 3, job.version)
    }

    override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) {
        if (cause.tenantId != tenantId) throw ScopeViolation()
        val connection = tx.jdbc(tenantId)
        if (cause.jobs?.isEmpty() == true) return
        val inputKey = CanonicalJson.write(listOf(cause.attributeId, cause.relationTypeId, cause.targetId?.toString()))
        connection.prepareStatement(
            "INSERT INTO blf_open_input_cause (tenant_id, change_id, object_id, input_key, attribute_id, " +
                "relation_type_id, target_id, cause_id, cause_version, event_id, causes, jobs) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, change_id, object_id, input_key) DO NOTHING",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, cause.changeId)
            it.setObject(3, cause.objectId)
            it.setString(4, inputKey)
            it.setString(5, cause.attributeId)
            it.setString(6, cause.relationTypeId)
            it.setObject(7, cause.targetId)
            it.setObject(8, cause.causeId)
            it.setLong(9, cause.causeVersion)
            it.setObject(10, cause.eventId)
            it.bindRecalculationJson(11, CauseSetCodec.write(cause.causes))
            it.bindRecalculationJson(12, cause.jobs?.let(::jobArray))
            it.executeUpdate()
        }
    }

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
        val connection = tx.jdbc(tenantId)
        return connection.prepareStatement(
            "SELECT * FROM blf_open_input_cause WHERE tenant_id = ? AND object_id = ANY (?) ORDER BY $CAUSE_ORDER",
        ).use {
            it.setString(1, tenantId.value)
            it.setArray(2, connection.createArrayOf("uuid", objectIds.toTypedArray()))
            it.readCauses(tenantId)
        }
    }

    /** Die Zeilenfolge entspricht dem Abschluss eines Auftrags, der diese Urheber ebenfalls berührt. */
    override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        tx.jdbc(tenantId).prepareStatement(
            """
            WITH affected AS MATERIALIZED (
                SELECT tenant_id, change_id, object_id, input_key
                FROM blf_open_input_cause
                WHERE tenant_id = ? AND object_id = ?
                ORDER BY change_id, object_id, input_key COLLATE "C"
                FOR UPDATE
            )
            DELETE FROM blf_open_input_cause AS entry USING affected
            WHERE entry.tenant_id = affected.tenant_id AND entry.change_id = affected.change_id
              AND entry.object_id = affected.object_id AND entry.input_key = affected.input_key
            """.trimIndent(),
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, objectId)
            it.executeUpdate()
        }
    }

    override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) {
        val connection = tx.jdbc(tenantId)
        val predicate = "WHERE tenant_id = ? AND change_id = ? AND jobs IS NULL"
        if (jobIds.isEmpty()) {
            connection.prepareStatement("DELETE FROM blf_open_input_cause $predicate").use {
                it.setString(1, tenantId.value)
                it.setObject(2, changeId)
                it.executeUpdate()
            }
        } else {
            connection.prepareStatement("UPDATE blf_open_input_cause SET jobs = ? $predicate").use {
                it.bindRecalculationJson(1, jobArray(jobIds))
                it.setString(2, tenantId.value)
                it.setObject(3, changeId)
                it.executeUpdate()
            }
        }
    }

    override fun unattachedCauses(
        tx: Transaction,
        tenantId: TenantId,
        after: OpenInputCause?,
        limit: Int,
    ): List<OpenInputCause> {
        if (after != null && after.tenantId != tenantId) throw ScopeViolation()
        val cursor = if (after == null) "" else " AND ROW($CAUSE_ORDER) > ROW($CAUSE_CURSOR)"
        return tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM blf_open_input_cause WHERE tenant_id = ? AND jobs IS NULL$cursor " +
                "ORDER BY $CAUSE_ORDER LIMIT ?",
        ).use {
            it.setString(1, tenantId.value)
            if (after == null) {
                it.setInt(2, limit)
            } else {
                it.setObject(2, after.changeId)
                it.setObject(3, after.objectId)
                it.setBoolean(4, after.attributeId != null)
                it.setString(5, after.attributeId)
                it.setBoolean(6, after.relationTypeId != null)
                it.setString(7, after.relationTypeId)
                it.setBoolean(8, after.targetId != null)
                it.setObject(9, after.targetId)
                it.setInt(10, limit)
            }
            it.readCauses(tenantId)
        }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val connection = tx.jdbc(tenantId)
        var remaining = limit
        for ((table, key) in ERASE_TABLES) {
            if (remaining <= 0) break
            val deleted = connection.prepareStatement(
                "WITH batch AS MATERIALIZED (" +
                    "SELECT tenant_id, $key FROM $table WHERE tenant_id = ? ORDER BY $key LIMIT ? FOR UPDATE" +
                    ") DELETE FROM $table WHERE (tenant_id, $key) IN (SELECT tenant_id, $key FROM batch)",
            ).use {
                it.setString(1, tenantId.value)
                it.setInt(2, remaining)
                it.executeUpdate()
            }
            remaining -= deleted
        }
        return limit - remaining
    }

    private fun PreparedStatement.readCauses(tenantId: TenantId): List<OpenInputCause> =
        executeQuery().use { rows -> buildList { while (rows.next()) add(rows.cause(tenantId)) } }

    private fun ResultSet.cause(tenantId: TenantId): OpenInputCause = OpenInputCause(
        tenantId, getObject("change_id", UUID::class.java), getObject("object_id", UUID::class.java),
        getString("attribute_id"), getString("relation_type_id"), getObject("target_id", UUID::class.java),
        getObject("cause_id", UUID::class.java), getLong("cause_version"), getObject("event_id", UUID::class.java),
        recalculationCauses(), getString("jobs")?.let { json ->
            (JsonReader.read(json) as List<*>).map { UUID.fromString(it as String) }
        },
    )

    private fun jobArray(jobIds: List<UUID>): String = CanonicalJson.write(jobIds.map(UUID::toString))

    private companion object {
        const val EMPTY_UUID = "'00000000-0000-0000-0000-000000000000'::uuid"
        const val CAUSE_ORDER = "change_id, object_id, attribute_id IS NOT NULL, " +
            "convert_to(COALESCE(attribute_id, ''), 'UTF8'), relation_type_id IS NOT NULL, " +
            "convert_to(COALESCE(relation_type_id, ''), 'UTF8'), target_id IS NOT NULL, " +
            "COALESCE(target_id, $EMPTY_UUID)"
        const val CAUSE_CURSOR = "?, ?, ?, convert_to(COALESCE(?::text, ''), 'UTF8'), " +
            "?, convert_to(COALESCE(?::text, ''), 'UTF8'), ?, COALESCE(?::uuid, $EMPTY_UUID)"
        val ERASE_TABLES = listOf(
            "blf_recalculation_job" to "job_id",
            "blf_activation_job" to "package_id, sequence, type_id",
            "blf_open_input_cause" to "change_id, object_id, input_key",
            "blf_recalculation_block" to "object_id, attribute_id",
        )
    }
}
