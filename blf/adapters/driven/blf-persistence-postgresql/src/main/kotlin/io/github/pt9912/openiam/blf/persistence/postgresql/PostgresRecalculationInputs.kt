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
import java.util.UUID

/** Aktivierungen und offene Urheber nach SPEC-441 Nr. 6. */
internal class PostgresRecalculationInputs(
    private val openAccess: (Transaction, TenantId) -> RecalculationAccess,
) : RecalculationStoreInputs {
    override fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob) {
        if (activation.tenantId != tenantId) throw ScopeViolation()
        val database = openAccess(tx, tenantId).sql
        tx.conflictOnDuplicate {
            database.update(
                "INSERT INTO blf_activation_job (tenant_id, package_id, sequence, type_id, causes, cursor, " +
                    "completed, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (tenant_id, package_id, sequence, type_id) DO NOTHING",
                activationKey(tenantId, activation) + activationFields(activation),
            )
        }
    }

    override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> = tx.reading {
        openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_activation_job WHERE tenant_id = ? AND NOT completed " +
                "ORDER BY package_id, sequence, type_id",
            listOf(tenantId.value),
        ) { rows ->
            buildList {
                while (rows.next()) add(ActivationJob(
                    tenantId, rows.recalculationText("package_id"), rows.recalculationLong("sequence"),
                    rows.recalculationText("type_id"), rows.recalculationCauses(), rows.recalculationUuid("cursor"),
                    rows.boolean(rows.index("completed")) == true, rows.recalculationLong("version"),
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
        return openAccess(tx, tenantId).sql.update(
            "UPDATE blf_activation_job SET causes = ?, cursor = ?, completed = ?, version = ? WHERE tenant_id = ? " +
                "AND package_id = ? AND sequence = ? AND type_id = ? AND version = ?",
            activationFields(activation) + activationKey(tenantId, activation) + expectedVersion,
        ) == 1
    }

    private fun activationKey(tenantId: TenantId, job: ActivationJob): List<Any> =
        listOf(tenantId.value, job.packageId, job.sequence, job.typeId)

    private fun activationFields(job: ActivationJob): List<Any?> =
        listOf(RecordJsonParameter(CauseSetCodec.write(job.causes)), job.cursor, job.completed, job.version)

    override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) {
        if (cause.tenantId != tenantId) throw ScopeViolation()
        val database = openAccess(tx, tenantId).sql
        if (cause.jobs?.isEmpty() == true) return
        val inputKey = CanonicalJson.write(listOf(cause.attributeId, cause.relationTypeId, cause.targetId?.toString()))
        database.update(
            "INSERT INTO blf_open_input_cause (tenant_id, change_id, object_id, input_key, attribute_id, " +
                "relation_type_id, target_id, cause_id, cause_version, event_id, causes, jobs) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, change_id, object_id, input_key) DO NOTHING",
            listOf(
                tenantId.value, cause.changeId, cause.objectId, inputKey, cause.attributeId,
                cause.relationTypeId, cause.targetId, cause.causeId, cause.causeVersion, cause.eventId,
                RecordJsonParameter(CauseSetCodec.write(cause.causes)), cause.jobs?.let(::jobArray),
            ),
        )
    }

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> =
        tx.reading {
            openAccess(tx, tenantId).queryObjects(
                "SELECT * FROM blf_open_input_cause WHERE tenant_id = ? AND object_id = ANY (?) ORDER BY $CAUSE_ORDER",
                tenantId, objectIds,
            ) { rows -> readCauses(tenantId, rows) }
        }

    /** Die Zeilenfolge entspricht dem Abschluss eines Auftrags, der diese Urheber ebenfalls berührt. */
    override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        openAccess(tx, tenantId).sql.update(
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
            listOf(tenantId.value, objectId),
        )
    }

    override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) {
        val database = openAccess(tx, tenantId).sql
        val predicate = "WHERE tenant_id = ? AND change_id = ? AND jobs IS NULL"
        val key = listOf(tenantId.value, changeId)
        if (jobIds.isEmpty()) {
            database.update("DELETE FROM blf_open_input_cause $predicate", key)
        } else {
            database.update("UPDATE blf_open_input_cause SET jobs = ? $predicate", listOf(jobArray(jobIds)) + key)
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
        val key = after?.let {
            listOf(it.changeId, it.objectId, it.attributeId != null, it.attributeId, it.relationTypeId != null,
                it.relationTypeId, it.targetId != null, it.targetId)
        }.orEmpty()
        return openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_open_input_cause WHERE tenant_id = ? AND jobs IS NULL$cursor " +
                "ORDER BY $CAUSE_ORDER LIMIT ?",
            listOf(tenantId.value) + key + limit,
        ) { rows -> readCauses(tenantId, rows) }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val database = openAccess(tx, tenantId).sql
        require(limit > 0) { "limit muss positiv sein" }
        var remaining = limit
        for ((table, key) in ERASE_TABLES) {
            if (remaining <= 0) break
            remaining -= database.update(
                "WITH batch AS MATERIALIZED (" +
                    "SELECT tenant_id, $key FROM $table WHERE tenant_id = ? ORDER BY $key LIMIT ? FOR UPDATE" +
                    ") DELETE FROM $table WHERE (tenant_id, $key) IN (SELECT tenant_id, $key FROM batch)",
                listOf(tenantId.value, remaining),
            )
        }
        return limit - remaining
    }

    private fun readCauses(tenantId: TenantId, rows: RecordRows): List<OpenInputCause> =
        buildList { while (rows.next()) add(cause(tenantId, rows)) }

    private fun cause(tenantId: TenantId, rows: RecordRows) = OpenInputCause(
        tenantId, checkNotNull(rows.recalculationUuid("change_id")), checkNotNull(rows.recalculationUuid("object_id")),
        rows.text(rows.index("attribute_id")), rows.text(rows.index("relation_type_id")),
        rows.recalculationUuid("target_id"), checkNotNull(rows.recalculationUuid("cause_id")),
        rows.recalculationLong("cause_version"), rows.recalculationUuid("event_id"),
        rows.recalculationCauses(), rows.text(rows.index("jobs"))?.let { json ->
            (JsonReader.read(json) as List<*>).map { UUID.fromString(it as String) }
        },
    )

    private fun jobArray(jobIds: List<UUID>) = RecordJsonParameter(CanonicalJson.write(jobIds.map(UUID::toString)))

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
