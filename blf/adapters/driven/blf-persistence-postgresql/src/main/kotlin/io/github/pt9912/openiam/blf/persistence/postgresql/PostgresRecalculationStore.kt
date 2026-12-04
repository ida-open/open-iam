package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.ScopeViolation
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
 * `causes` steht als `CauseSetCodec`-Text, wie in der Outbox. `list` ordnet nach `job_id` (die Ordnung des Typs `uuid`
 * ist die der vorzeichenlosen Bytefolge); `countPending`, `countQuarantined` und `unfinished` lesen dieselbe Tabelle.
 *
 * Grenze: Das Schema des Durchstichs führt allein die Tabelle der Aufträge. `completeJob`, die Aktivierungsaufträge,
 * die offenen Urheber und die Vermerke sind nicht umgesetzt und enden mit [UnsupportedOperationException] nach der
 * Prüfung des Geltungsraums; `eraseTenant` entfernt allein Aufträge und zählt sie. Auflösung: Träger ist die Zeile
 * `wave-003-persistenz` der Roadmap.
 */
class PostgresRecalculationStore : RecalculationStore {
    private fun unsupported(tx: Transaction, tenantId: TenantId, operation: String): Nothing {
        tx.jdbc(tenantId)
        throw UnsupportedOperationException("$operation: nicht umgesetzt im Adapter des Durchstichs")
    }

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
        connection.prepareStatement(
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
            it.setString(9, CauseSetCodec.write(job.causes))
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
    ): Boolean {
        val connection = tx.jdbc(tenantId)
        if (job.tenantId != tenantId) throw ScopeViolation()
        return connection.prepareStatement(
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

    override fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID) =
        unsupported(tx, tenantId, "completeJob")

    override fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob) =
        unsupported(tx, tenantId, "insertActivation")

    override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> =
        unsupported(tx, tenantId, "openActivations")

    override fun updateActivation(
        tx: Transaction,
        tenantId: TenantId,
        activation: ActivationJob,
        expectedVersion: Long,
    ): Boolean = unsupported(tx, tenantId, "updateActivation")

    override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) =
        unsupported(tx, tenantId, "addOpenCause")

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> =
        unsupported(tx, tenantId, "openCauses")

    override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) =
        unsupported(tx, tenantId, "removeOpenCauses")

    override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) =
        unsupported(tx, tenantId, "attachJobs")

    override fun unattachedCauses(
        tx: Transaction,
        tenantId: TenantId,
        after: OpenInputCause?,
        limit: Int,
    ): List<OpenInputCause> = unsupported(tx, tenantId, "unattachedCauses")

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        tx.jdbc(tenantId).prepareStatement(
            "DELETE FROM blf_recalculation_job WHERE ctid IN " +
                "(SELECT ctid FROM blf_recalculation_job WHERE tenant_id = ? LIMIT ?)",
        ).use {
            it.setString(1, tenantId.value)
            it.setInt(2, limit)
            it.executeUpdate()
        }

    override fun findBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): RecalculationBlock? = unsupported(tx, tenantId, "findBlock")

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        unsupported(tx, tenantId, "blocksOf")

    override fun putBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: RecalculationBlock,
        expectedVersion: Long?,
    ): Boolean = unsupported(tx, tenantId, "putBlock")

    override fun removeBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
        expectedVersion: Long,
    ): Boolean = unsupported(tx, tenantId, "removeBlock")

    override fun blocks(tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int):
        List<RecalculationBlock> = unsupported(tx, tenantId, "blocks")

    private fun job(tenantId: TenantId, rows: ResultSet): RecalculationJob {
        return RecalculationJob(
            tenantId = tenantId,
            jobId = rows.getObject("job_id", UUID::class.java),
            objectId = rows.getObject("object_id", UUID::class.java),
            typeId = rows.getString("type_id"),
            ruleVersion = RuleVersion(rows.getString("rule_package_id"), rows.getString("rule_package_version")),
            causeId = rows.getObject("cause_id", UUID::class.java),
            causeVersion = rows.getLong("cause_version"),
            causes = CauseSetCodec.read(rows.getString("causes")),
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
