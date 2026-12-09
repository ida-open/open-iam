package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RecalculationStoreStands
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/** Aufträge, offene Urheber und Vermerke nach SPEC-441 Nr. 6 mit Mandantengrenze (SPEC-300 Nr. 5). */
class PostgresRecalculationStore private constructor(blocks: PostgresRecalculationBlocks) :
    RecalculationStore,
    RecalculationStoreInputs by PostgresRecalculationInputs(),
    RecalculationStoreBlocks by blocks,
    PortableRecalculationBlocks by blocks,
    RecalculationStoreStands by PostgresRecalculationStands() {
    constructor() : this(PostgresRecalculationBlocks())

    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob? =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND job_id = ?${lock(forUpdate)}",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, jobId)
            it.executeQuery().use { rows -> if (rows.next()) job(tenantId, rows) else null }
        }

    override fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ): RecalculationJob? = tx.jdbc(tenantId).prepareStatement(
        "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND object_id = ? AND rule_package_id = ? " +
            "AND rule_package_version = ? AND cause_id = ? AND cause_version = ?${lock(forUpdate)}",
    ).use {
        it.setString(1, tenantId.value)
        it.setObject(2, objectId)
        it.setString(3, ruleVersion.packageId)
        it.setString(4, ruleVersion.version)
        it.setObject(5, causeId)
        it.setLong(6, causeVersion)
        it.executeQuery().use { rows -> if (rows.next()) job(tenantId, rows) else null }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        val connection = tx.jdbc(tenantId)
        if (job.tenantId != tenantId) throw ScopeViolation()
        val causeColumn = when (job.cause) {
            is RecalculationCause.Change -> "cause_id"
            is RecalculationCause.Activation -> "activation_cause_package_id"
        }
        val inserted = connection.prepareStatement(
            "INSERT INTO blf_recalculation_job (tenant_id, job_id, object_id, type_id, rule_package_id, " +
                "rule_package_version, $causeColumn, cause_version, causes, status, attempts, next_run_at, " +
                "lease_version, lease_until, next_run_at_submicro, lease_until_submicro) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, object_id, rule_package_id, rule_package_version, " +
                "$causeColumn, cause_version) " +
                "DO NOTHING",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, job.jobId)
            it.setObject(3, job.objectId)
            it.setString(4, job.typeId)
            it.setString(5, job.ruleVersion.packageId)
            it.setString(6, job.ruleVersion.version)
            when (val cause = job.cause) {
                is RecalculationCause.Change -> it.setObject(7, cause.id)
                is RecalculationCause.Activation -> it.setString(7, cause.packageId)
            }
            it.setLong(8, job.causeVersion)
            it.bindRecalculationJson(9, CauseSetCodec.write(job.causes))
            it.setString(10, job.status.name)
            it.setInt(11, job.attempts)
            it.bindRecalculationInstant(12, 15, job.nextRunAt)
            it.setLong(13, job.leaseVersion)
            it.bindRecalculationInstant(14, 16, job.leaseUntil)
            it.executeUpdate() == 1
        }
        if (!inserted) checkReplayedJobId(tx, tenantId, job)
    }

    private fun checkReplayedJobId(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        val existing = find(tx, tenantId, job.jobId, false) ?: return
        if (existing.objectId != job.objectId || existing.ruleVersion != job.ruleVersion ||
            existing.cause != job.cause || existing.causeVersion != job.causeVersion
        ) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        job: RecalculationJob,
        expectedLeaseVersion: Long,
    ): Boolean {
        val connection = tx.jdbc(tenantId)
        if (job.tenantId != tenantId) throw ScopeViolation()
        return connection.prepareStatement(
            "UPDATE blf_recalculation_job SET status = ?, attempts = ?, next_run_at = ?, lease_version = ?, " +
                "lease_until = ?, causes = ?, next_run_at_submicro = ?, lease_until_submicro = ? " +
                "WHERE tenant_id = ? AND job_id = ? AND lease_version = ?",
        ).use {
            it.setString(1, job.status.name)
            it.setInt(2, job.attempts)
            it.bindRecalculationInstant(3, 7, job.nextRunAt)
            it.setLong(4, job.leaseVersion)
            it.bindRecalculationInstant(5, 8, job.leaseUntil)
            it.bindRecalculationJson(6, CauseSetCodec.write(job.causes))
            it.setString(9, tenantId.value)
            it.setObject(10, job.jobId)
            it.setLong(11, expectedLeaseVersion)
            it.executeUpdate() == 1
        }
    }

    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND " +
                "((status = 'PENDING' AND ROW(next_run_at, COALESCE(next_run_at_submicro, 0)) <= ROW(?, ?)) OR " +
                "(status = 'IN_PROGRESS' AND ROW(lease_until, COALESCE(lease_until_submicro, 0)) <= ROW(?, ?))) " +
                "ORDER BY next_run_at, COALESCE(next_run_at_submicro, 0), job_id LIMIT ? FOR UPDATE SKIP LOCKED",
        ).use {
            it.setString(1, tenantId.value)
            it.bindRecalculationInstant(2, 3, now)
            it.bindRecalculationInstant(4, 5, now)
            it.setInt(6, limit)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(job(tenantId, rows)) } }
        }

    override fun countPending(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        count(tx, tenantId, RecalculationStatus.PENDING)

    override fun countQuarantined(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        count(tx, tenantId, RecalculationStatus.QUARANTINED)

    private fun count(tx: Transaction, tenantId: TenantId, status: RecalculationStatus): Map<RuleVersion, Long> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT rule_package_id, rule_package_version, COUNT(*) FROM blf_recalculation_job " +
                "WHERE tenant_id = ? AND status = ? GROUP BY rule_package_id, rule_package_version",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, status.name)
            it.executeQuery().use { rows ->
                buildMap { while (rows.next()) put(RuleVersion(rows.getString(1), rows.getString(2)), rows.getLong(3)) }
            }
        }

    override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> {
        val connection = tx.jdbc(tenantId)
        return connection.prepareStatement(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND object_id = ANY (?) " +
                "AND status IN ('PENDING', 'IN_PROGRESS', 'QUARANTINED') ORDER BY job_id",
        ).use {
            it.setString(1, tenantId.value)
            it.setArray(2, connection.createArrayOf("uuid", objectIds.toTypedArray()))
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(job(tenantId, rows)) } }
        }
    }

    override fun list(
        tx: Transaction,
        tenantId: TenantId,
        status: RecalculationStatus?,
        objectId: UUID?,
        after: UUID?,
        limit: Int,
    ): List<RecalculationJob> {
        val sql = StringBuilder("SELECT * FROM blf_recalculation_job WHERE tenant_id = ?")
        val arguments = mutableListOf<Any>(tenantId.value)
        status?.let { sql.append(" AND status = ?"); arguments += it.name }
        objectId?.let { sql.append(" AND object_id = ?"); arguments += it }
        after?.let { sql.append(" AND job_id > ?"); arguments += it }
        sql.append(" ORDER BY job_id LIMIT ?")
        arguments += limit
        return tx.jdbc(tenantId).prepareStatement(sql.toString()).use { statement ->
            arguments.forEachIndexed { index, argument -> statement.setObject(index + 1, argument) }
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(job(tenantId, rows)) } }
        }
    }

    /** Betroffene Zeilen werden vor der Entscheidung zwischen Aktualisierung und Löschung gesperrt. */
    override fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID) {
        tx.jdbc(tenantId).prepareStatement(
            """
            WITH affected AS MATERIALIZED (
                SELECT tenant_id, change_id, object_id, input_key, jobs - ?::text AS remaining
                FROM blf_open_input_cause
                WHERE tenant_id = ? AND jsonb_exists(jobs, ?)
                ORDER BY change_id, object_id, input_key COLLATE "C"
                FOR UPDATE
            ), removed AS (
                DELETE FROM blf_open_input_cause AS entry USING affected
                WHERE ($ENTRY_KEY) AND jsonb_array_length(affected.remaining) = 0
            )
            UPDATE blf_open_input_cause AS entry SET jobs = affected.remaining FROM affected
            WHERE ($ENTRY_KEY) AND jsonb_array_length(affected.remaining) > 0
            """.trimIndent(),
        ).use {
            it.setString(1, jobId.toString())
            it.setString(2, tenantId.value)
            it.setString(3, jobId.toString())
            it.executeUpdate()
        }
    }

    private fun job(tenantId: TenantId, rows: ResultSet): RecalculationJob {
        return RecalculationJob(
            tenantId = tenantId,
            jobId = rows.getObject("job_id", UUID::class.java),
            objectId = rows.getObject("object_id", UUID::class.java),
            typeId = rows.getString("type_id"),
            ruleVersion = RuleVersion(rows.getString("rule_package_id"), rows.getString("rule_package_version")),
            cause = cause(rows),
            causeVersion = rows.getLong("cause_version"),
            causes = rows.recalculationCauses(),
            status = RecalculationStatus.valueOf(rows.getString("status")),
            attempts = rows.getInt("attempts"),
            nextRunAt = requireNotNull(rows.recalculationInstant("next_run_at")),
            leaseVersion = rows.getLong("lease_version"),
            leaseUntil = rows.recalculationInstant("lease_until"),
        )
    }

    private fun cause(rows: ResultSet): RecalculationCause {
        val change = rows.getObject("cause_id", UUID::class.java)
        val activation = rows.getString("activation_cause_package_id")
        check((change == null) != (activation == null)) { "Neuberechnungsauftrag ohne eindeutigen Ursachentyp" }
        return if (change != null) RecalculationCause.Change(change)
        else RecalculationCause.Activation(checkNotNull(activation))
    }

    private fun lock(forUpdate: Boolean) = if (forUpdate) " FOR UPDATE" else ""

    private companion object {
        const val ENTRY_KEY = "entry.tenant_id = affected.tenant_id AND entry.change_id = affected.change_id " +
            "AND entry.object_id = affected.object_id AND entry.input_key = affected.input_key"
    }
}
