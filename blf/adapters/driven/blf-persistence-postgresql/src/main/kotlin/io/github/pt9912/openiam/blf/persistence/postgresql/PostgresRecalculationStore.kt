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
import java.time.Instant
import java.util.UUID

/** Aufträge, offene Urheber und Vermerke nach SPEC-441 Nr. 6 mit Mandantengrenze (SPEC-300 Nr. 5). */
class PostgresRecalculationStore internal constructor(
    private val openAccess: (Transaction, TenantId) -> RecalculationAccess,
    blocks: PostgresRecalculationBlocks = PostgresRecalculationBlocks(openAccess),
) : RecalculationStore,
    RecalculationStoreInputs by PostgresRecalculationInputs(openAccess),
    RecalculationStoreBlocks by blocks,
    PortableRecalculationBlocks by blocks,
    RecalculationStoreStands by PostgresRecalculationStands() {
    constructor() : this(::openRecalculationAccess)

    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob? =
        openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND job_id = ?${lock(forUpdate)}",
            listOf(tenantId.value, jobId),
        ) { rows -> if (rows.next()) job(tenantId, rows) else null }

    override fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ): RecalculationJob? = openAccess(tx, tenantId).sql.query(
        "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND object_id = ? AND rule_package_id = ? " +
            "AND rule_package_version = ? AND cause_id = ? AND cause_version = ?${lock(forUpdate)}",
        listOf(tenantId.value, objectId, ruleVersion.packageId, ruleVersion.version, causeId, causeVersion),
    ) { rows -> if (rows.next()) job(tenantId, rows) else null }

    override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        val database = openAccess(tx, tenantId).sql
        if (job.tenantId != tenantId) throw ScopeViolation()
        val (causeColumn, causeValue) = when (val cause = job.cause) {
            is RecalculationCause.Change -> "cause_id" to cause.id
            is RecalculationCause.Activation -> "activation_cause_package_id" to cause.packageId
        }
        val inserted = tx.conflictOnDuplicate {
            database.update(
                "INSERT INTO blf_recalculation_job (tenant_id, job_id, object_id, type_id, rule_package_id, " +
                    "rule_package_version, $causeColumn, cause_version, causes, status, attempts, next_run_at, " +
                    "lease_version, lease_until, next_run_at_submicro, lease_until_submicro) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (tenant_id, object_id, rule_package_id, rule_package_version, " +
                    "$causeColumn, cause_version) DO NOTHING",
                listOf(
                    tenantId.value, job.jobId, job.objectId, job.typeId, job.ruleVersion.packageId,
                    job.ruleVersion.version, causeValue, job.causeVersion,
                    RecordJsonParameter(CauseSetCodec.write(job.causes)),
                    job.status.name, job.attempts, recalculationTimestamp(job.nextRunAt), job.leaseVersion,
                    recalculationTimestamp(job.leaseUntil), recalculationRemainder(job.nextRunAt),
                    recalculationRemainder(job.leaseUntil),
                ),
            )
        }
        if (inserted != 1) checkReplayedJobId(tx, tenantId, job)
    }

    private fun checkReplayedJobId(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        val existing = find(tx, tenantId, job.jobId, false) ?: return
        if (existing.objectId != job.objectId || existing.ruleVersion != job.ruleVersion ||
            existing.cause != job.cause || existing.causeVersion != job.causeVersion
        ) {
            throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        job: RecalculationJob,
        expectedLeaseVersion: Long,
    ): Boolean {
        val database = openAccess(tx, tenantId).sql
        if (job.tenantId != tenantId) throw ScopeViolation()
        return database.update(
            "UPDATE blf_recalculation_job SET status = ?, attempts = ?, next_run_at = ?, lease_version = ?, " +
                "lease_until = ?, causes = ?, next_run_at_submicro = ?, lease_until_submicro = ? " +
                "WHERE tenant_id = ? AND job_id = ? AND lease_version = ?",
            listOf(
                job.status.name, job.attempts, recalculationTimestamp(job.nextRunAt), job.leaseVersion,
                recalculationTimestamp(job.leaseUntil), RecordJsonParameter(CauseSetCodec.write(job.causes)),
                recalculationRemainder(job.nextRunAt), recalculationRemainder(job.leaseUntil),
                tenantId.value, job.jobId, expectedLeaseVersion,
            ),
        ) == 1
    }

    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> {
        val time = recalculationTimestamp(now)
        val remainder = recalculationRemainder(now)
        return openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND " +
                "((status = 'PENDING' AND ROW(next_run_at, COALESCE(next_run_at_submicro, 0)) <= ROW(?, ?)) OR " +
                "(status = 'IN_PROGRESS' AND ROW(lease_until, COALESCE(lease_until_submicro, 0)) <= ROW(?, ?))) " +
                "ORDER BY next_run_at, COALESCE(next_run_at_submicro, 0), job_id LIMIT ? FOR UPDATE SKIP LOCKED",
            listOf(tenantId.value, time, remainder, time, remainder, limit),
        ) { rows -> jobs(tenantId, rows) }
    }

    override fun countPending(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        count(tx, tenantId, RecalculationStatus.PENDING)

    override fun countQuarantined(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        count(tx, tenantId, RecalculationStatus.QUARANTINED)

    private fun count(tx: Transaction, tenantId: TenantId, status: RecalculationStatus): Map<RuleVersion, Long> =
        openAccess(tx, tenantId).sql.query(
            "SELECT rule_package_id, rule_package_version, COUNT(*) FROM blf_recalculation_job " +
                "WHERE tenant_id = ? AND status = ? GROUP BY rule_package_id, rule_package_version",
            listOf(tenantId.value, status.name),
        ) { rows ->
            buildMap {
                while (rows.next()) put(RuleVersion(checkNotNull(rows.text(1)), checkNotNull(rows.text(2))),
                    rows.integer(3) ?: 0L)
            }
        }

    override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> =
        tx.reading {
            openAccess(tx, tenantId).queryObjects(
                "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND object_id = ANY (?) " +
                    "AND status IN ('PENDING', 'IN_PROGRESS', 'QUARANTINED') ORDER BY job_id",
                tenantId, objectIds,
            ) { rows -> jobs(tenantId, rows) }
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
        return openAccess(tx, tenantId).sql.query(sql.toString(), arguments) { rows -> jobs(tenantId, rows) }
    }

    /** Betroffene Zeilen werden vor der Entscheidung zwischen Aktualisierung und Löschung gesperrt. */
    override fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID) {
        val key = jobId.toString()
        openAccess(tx, tenantId).sql.update(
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
            listOf(key, tenantId.value, key),
        )
    }

    private fun jobs(tenantId: TenantId, rows: RecordRows): List<RecalculationJob> =
        buildList { while (rows.next()) add(job(tenantId, rows)) }

    private fun job(tenantId: TenantId, rows: RecordRows) = RecalculationJob(
        tenantId = tenantId,
        jobId = checkNotNull(rows.recalculationUuid("job_id")),
        objectId = checkNotNull(rows.recalculationUuid("object_id")),
        typeId = rows.recalculationText("type_id"),
        ruleVersion = RuleVersion(
            rows.recalculationText("rule_package_id"), rows.recalculationText("rule_package_version"),
        ),
        cause = cause(rows),
        causeVersion = rows.recalculationLong("cause_version"),
        causes = rows.recalculationCauses(),
        status = RecalculationStatus.valueOf(rows.recalculationText("status")),
        attempts = rows.int32(rows.index("attempts")),
        nextRunAt = requireNotNull(rows.recalculationInstant("next_run_at")),
        leaseVersion = rows.recalculationLong("lease_version"),
        leaseUntil = rows.recalculationInstant("lease_until"),
    )

    private fun cause(rows: RecordRows): RecalculationCause {
        val change = rows.recalculationUuid("cause_id")
        val activation = rows.text(rows.index("activation_cause_package_id"))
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
