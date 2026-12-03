package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Timestamp
import java.sql.Types
import java.time.Instant
import java.util.UUID

/**
 * Neuberechnungsaufträge in `blf_recalculation_job` (SPEC-441 Nr. 6). Jede Abfrage nennt `tenant_id` (SPEC-300 Nr. 5).
 * `insert` legt einen Auftrag mit schon vorhandener Ursache `(objectId, ruleVersion, causeId, causeVersion)` nicht an.
 * `due` sperrt die gelieferten Zeilen mit `FOR UPDATE SKIP LOCKED`: gleichzeitige Übernahmen erhalten verschiedene.
 * `causes` steht als Text wie in der Outbox (`kind=id` je Zeile).
 */
class PostgresRecalculationStore : RecalculationStore {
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
        require(job.tenantId == tenantId) { "Auftrag eines anderen Mandanten" }
        tx.jdbc(tenantId).prepareStatement(
            "INSERT INTO blf_recalculation_job (tenant_id, job_id, object_id, type_id, rule_package_id, " +
                "rule_package_version, cause_id, cause_version, causes, status, attempts, next_run_at, " +
                "lease_version, lease_until) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, object_id, rule_package_id, rule_package_version, cause_id, cause_version) " +
                "DO NOTHING",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, job.jobId)
            it.setObject(3, job.objectId)
            it.setString(4, job.typeId)
            it.setString(5, job.ruleVersion.packageId)
            it.setString(6, job.ruleVersion.version)
            it.setObject(7, job.causeId)
            it.setLong(8, job.causeVersion)
            it.setString(9, job.causes.causes.joinToString("\n") { cause -> "${cause.kind}=${cause.id}" })
            it.setString(10, job.status.name)
            it.setInt(11, job.attempts)
            it.setTimestamp(12, Timestamp.from(job.nextRunAt))
            it.setLong(13, job.leaseVersion)
            timestamp(it, 14, job.leaseUntil)
            it.executeUpdate()
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        job: RecalculationJob,
        expectedLeaseVersion: Long,
    ): Boolean =
        tx.jdbc(tenantId).prepareStatement(
            "UPDATE blf_recalculation_job SET status = ?, attempts = ?, next_run_at = ?, lease_version = ?, " +
                "lease_until = ? WHERE tenant_id = ? AND job_id = ? AND lease_version = ?",
        ).use {
            it.setString(1, job.status.name)
            it.setInt(2, job.attempts)
            it.setTimestamp(3, Timestamp.from(job.nextRunAt))
            it.setLong(4, job.leaseVersion)
            timestamp(it, 5, job.leaseUntil)
            it.setString(6, tenantId.value)
            it.setObject(7, job.jobId)
            it.setLong(8, expectedLeaseVersion)
            it.executeUpdate() == 1
        }

    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND ((status = 'PENDING' AND next_run_at <= ?) " +
                "OR (status = 'IN_PROGRESS' AND lease_until <= ?)) ORDER BY next_run_at, job_id LIMIT ? FOR UPDATE " +
                "SKIP LOCKED",
        ).use {
            it.setString(1, tenantId.value)
            it.setTimestamp(2, Timestamp.from(now))
            it.setTimestamp(3, Timestamp.from(now))
            it.setInt(4, limit)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(job(tenantId, rows)) } }
        }

    private fun job(tenantId: TenantId, rows: ResultSet): RecalculationJob {
        val causes = rows.getString("causes").split("\n").map {
            val (kind, id) = it.split("=", limit = 2)
            CauseSet.Cause(kind, id)
        }
        return RecalculationJob(
            tenantId = tenantId,
            jobId = rows.getObject("job_id", UUID::class.java),
            objectId = rows.getObject("object_id", UUID::class.java),
            typeId = rows.getString("type_id"),
            ruleVersion = RuleVersion(rows.getString("rule_package_id"), rows.getString("rule_package_version")),
            causeId = rows.getObject("cause_id", UUID::class.java),
            causeVersion = rows.getLong("cause_version"),
            causes = CauseSet.of(causes.first(), *causes.drop(1).toTypedArray()),
            status = RecalculationStatus.valueOf(rows.getString("status")),
            attempts = rows.getInt("attempts"),
            nextRunAt = rows.getTimestamp("next_run_at").toInstant(),
            leaseVersion = rows.getLong("lease_version"),
            leaseUntil = rows.getTimestamp("lease_until")?.toInstant(),
        )
    }

    private fun lock(forUpdate: Boolean) = if (forUpdate) " FOR UPDATE" else ""

    private fun timestamp(statement: PreparedStatement, index: Int, value: Instant?) {
        if (value == null) statement.setNull(index, Types.TIMESTAMP_WITH_TIMEZONE)
        else statement.setTimestamp(index, Timestamp.from(value))
    }
}
