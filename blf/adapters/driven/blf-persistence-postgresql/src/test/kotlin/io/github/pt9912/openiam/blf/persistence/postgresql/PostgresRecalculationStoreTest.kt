package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.sql.Timestamp
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresRecalculationStoreTest {
    private val tenant = TenantId("werkstatt")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val probe = RecalculationAccessProbe()
    private val sql = probe.sql
    private val store = PostgresRecalculationStore({ scope, id ->
        assertEquals(tx, scope)
        assertEquals(tenant, id)
        probe
    })
    private val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "ada")))
    private val next = Instant.parse("2030-06-01T12:00:00.123456789Z")
    private val lease = Instant.parse("2030-06-01T12:00:01.987654321Z")
    private val nextMicros = Timestamp.from(Instant.parse("2030-06-01T12:00:00.123456Z"))
    private val leaseMicros = Timestamp.from(Instant.parse("2030-06-01T12:00:01.987654Z"))
    private val job = RecalculationJob(
        tenant, UUID(0, 7), UUID(0, 8), "person", RuleVersion("profil", "v2"),
        RecalculationCause.Change(UUID(0, 9)), 3, causes, RecalculationStatus.PENDING, 0, next, 2, null,
    )

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /** @spec SPEC-441 Nr. 6 · Auftrag nach Kennung oder Änderungsursache mit der gewählten Sperrform lesen */
    @Test
    fun `Suche bindet Auftragskennung und die vollständige Änderungsursache`() {
        val leased = job.copy(status = RecalculationStatus.IN_PROGRESS, leaseUntil = lease)
        sql.expectQuery("$FIND FOR UPDATE", listOf(tenant.value, job.jobId), rows(leased))
        sql.expectQuery(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND object_id = ? AND rule_package_id = ? " +
                "AND rule_package_version = ? AND cause_id = ? AND cause_version = ?",
            listOf(tenant.value, job.objectId, job.ruleVersion.packageId, job.ruleVersion.version, job.causeId, 3L),
            rows(),
        )

        assertEquals(leased, store.find(tx, tenant, job.jobId, true))
        assertNull(store.findByCause(tx, tenant, job.objectId, job.ruleVersion, job.causeId, 3, false))
    }

    /** @spec SPEC-004 i) · Änderungs-UUID und Paketkennung der Aktivierungsursache bezeichnen getrennte Schlüssel */
    @Test
    fun `Einfügen bindet gleichlautende Änderungs- und Aktivierungsursache an getrennte Spalten`() {
        val activation = job.copy(
            jobId = UUID(0, 10), ruleVersion = RuleVersion(job.causeId.toString(), job.ruleVersion.version),
            cause = RecalculationCause.Activation(job.causeId.toString()),
        )
        expectInsert(job, "cause_id", job.causeId, 1)
        expectInsert(activation, "activation_cause_package_id", job.causeId.toString(), 1)
        sql.expectQuery(FIND, listOf(tenant.value, activation.jobId), rows(activation))

        store.insert(tx, tenant, job)
        store.insert(tx, tenant, activation)
        assertEquals(activation, store.find(tx, tenant, activation.jobId, false))
    }

    /** @spec SPEC-441 Nr. 6 · wiederholtes Einfügen erhält die vorhandene Ursachenzuordnung */
    @Test
    fun `Wiederholung akzeptiert denselben Ursachenschlüssel und eine bereits anderweitig zugeordnete Ursache`() {
        expectInsert(job, "cause_id", job.causeId, 0)
        sql.expectQuery(FIND, listOf(tenant.value, job.jobId), rows(job.copy(attempts = 2)))
        val repeatedWithNewId = job.copy(jobId = UUID(0, 11))
        expectInsert(repeatedWithNewId, "cause_id", job.causeId, 0)
        sql.expectQuery(FIND, listOf(tenant.value, repeatedWithNewId.jobId), rows())

        store.insert(tx, tenant, job)
        store.insert(tx, tenant, repeatedWithNewId)
    }

    /** @spec SPEC-004 i) · belegte Auftragskennung mit abweichender Ursachenzuordnung führt zu Konflikt */
    @Test
    fun `Belegte Auftragskennung meldet Konflikt je abweichendem Teil der Ursachenzuordnung`() {
        val conflicts = listOf(
            job.copy(objectId = UUID(0, 10)),
            job.copy(ruleVersion = job.ruleVersion.copy(version = "v3")),
            job.copy(ruleVersion = job.ruleVersion.copy(packageId = "anderes-profil")),
            job.copy(cause = RecalculationCause.Change(UUID(0, 14))),
            job.copy(causeVersion = job.causeVersion + 1),
        )
        for (different in conflicts) {
            expectInsert(job, "cause_id", job.causeId, 0)
            sql.expectQuery(FIND, listOf(tenant.value, job.jobId), rows(different))

            assertEquals(TransactionFailed.Kind.CONFLICT,
                assertThrows<TransactionFailed> { store.insert(tx, tenant, job) }.kind)
        }
    }

    /** @spec SPEC-441 Nr. 2 g) (3) · Prüfung des Objektmandanten vor Auftragsschreibzugriff */
    @Test
    fun `Abweichender Mandant im Auftrag wird vor dem Schreibauftrag abgewiesen`() {
        val different = job.copy(tenantId = TenantId("labor"))

        assertThrows<ScopeViolation> { store.insert(tx, tenant, different) }
        assertThrows<ScopeViolation> { store.update(tx, tenant, different, 2L) }
    }

    /** @spec SPEC-441 Nr. 6 · Lease-Versionsvergleich und die davon getrennten neuen Werte */
    @Test
    fun `Lease-CAS übergibt die erwartete Version getrennt und meldet nur einen Treffer als Erfolg`() {
        val claimed = job.copy(status = RecalculationStatus.IN_PROGRESS, attempts = 3, leaseVersion = 4, leaseUntil = lease)
        val query = "UPDATE blf_recalculation_job SET status = ?, attempts = ?, next_run_at = ?, lease_version = ?, " +
            "lease_until = ?, causes = ?, next_run_at_submicro = ?, lease_until_submicro = ? " +
            "WHERE tenant_id = ? AND job_id = ? AND lease_version = ?"
        val fields = listOf("IN_PROGRESS", 3, nextMicros, 4L, leaseMicros,
            RecordJsonParameter(CauseSetCodec.write(causes)), 789, 321, tenant.value)
        sql.expectUpdate(query, fields + listOf(job.jobId, 2L), 0)
        sql.expectUpdate(query, fields + listOf(job.jobId, 3L), 1)
        val missing = claimed.copy(jobId = UUID(0, 12))
        sql.expectUpdate(query, fields + listOf(missing.jobId, 3L), 0)

        assertFalse(store.update(tx, tenant, claimed, 2))
        assertTrue(store.update(tx, tenant, claimed, 3))
        assertFalse(store.update(tx, tenant, missing, 3))
    }

    /** @spec SPEC-441 Nr. 6 · gemeinsame Nanosekundengrenze für fällige Aufträge und abgelaufene Leases */
    @Test
    fun `Fälligkeitsabfrage übergibt Zeitpunkt und Nanosekundenrest an beide Zweige`() {
        val leased = job.copy(jobId = UUID(0, 6), status = RecalculationStatus.IN_PROGRESS, leaseUntil = next)
        sql.expectQuery(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND " +
                "((status = 'PENDING' AND ROW(next_run_at, COALESCE(next_run_at_submicro, 0)) <= ROW(?, ?)) OR " +
                "(status = 'IN_PROGRESS' AND ROW(lease_until, COALESCE(lease_until_submicro, 0)) <= ROW(?, ?))) " +
                "ORDER BY next_run_at, COALESCE(next_run_at_submicro, 0), job_id LIMIT ? FOR UPDATE SKIP LOCKED",
            listOf(tenant.value, nextMicros, 789, nextMicros, 789, 2),
            rows(leased, job),
        )

        assertEquals(listOf(leased, job), store.due(tx, tenant, next, 2))
    }

    /** @spec SPEC-441 Nr. 6 b) · offene Zustände werden getrennt gezählt und nach Objektmenge ausgewählt */
    @Test
    fun `Zählungen trennen Status und Regelstand und unfertige Aufträge binden die Objektmenge`() {
        val query = "SELECT rule_package_id, rule_package_version, COUNT(*) FROM blf_recalculation_job " +
            "WHERE tenant_id = ? AND status = ? GROUP BY rule_package_id, rule_package_version"
        sql.expectQuery(query, listOf(tenant.value, "PENDING"), RecordRowsProbe(emptyList(),
            listOf(listOf("profil", "v1", 1L), listOf("profil", "v2", 3L))))
        sql.expectQuery(query, listOf(tenant.value, "QUARANTINED"), RecordRowsProbe(emptyList(),
            listOf(listOf("profil", "v2", 1L))))
        val objects = listOf(job.objectId, UUID(0, 20))
        sql.expectQuery(
            "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND object_id = ANY (?) " +
                "AND status IN ('PENDING', 'IN_PROGRESS', 'QUARANTINED') ORDER BY job_id",
            listOf(tenant.value, objects), rows(job),
        )

        assertEquals(mapOf(RuleVersion("profil", "v1") to 1L, job.ruleVersion to 3L), store.countPending(tx, tenant))
        assertEquals(mapOf(job.ruleVersion to 1L), store.countQuarantined(tx, tenant))
        assertEquals(listOf(job), store.unfinished(tx, tenant, objects))
    }

    /** @spec SPEC-441 Nr. 6 c) · Zustands- und Objektfilter sowie exklusiver Anker der Speicherseite */
    @Test
    fun `Speicherseite reicht die Filter unabhängig und gemeinsam weiter`() {
        val base = "SELECT * FROM blf_recalculation_job WHERE tenant_id = ?"
        val order = " ORDER BY job_id LIMIT ?"
        val discarded = job.copy(jobId = UUID(0, 9), causeVersion = 4L, status = RecalculationStatus.DISCARDED)
        val completed = job.copy(jobId = UUID(0, 10), causeVersion = 5L, status = RecalculationStatus.COMPLETED)
        sql.expectQuery(base + order, listOf(tenant.value, 4), rows(job, discarded, completed))
        for (status in RecalculationStatus.entries) {
            sql.expectQuery("$base AND status = ?$order", listOf(tenant.value, status.name, 2), rows(job.copy(status = status)))
        }
        sql.expectQuery("$base AND object_id = ?$order", listOf(tenant.value, job.objectId, 3), rows(job))
        sql.expectQuery("$base AND job_id > ?$order", listOf(tenant.value, job.jobId, 1), rows(completed))
        sql.expectQuery("$base AND status = ? AND object_id = ? AND job_id > ?$order",
            listOf(tenant.value, "COMPLETED", job.objectId, job.jobId, 1), rows(completed))

        assertEquals(listOf(job, discarded, completed), store.list(tx, tenant, null, null, null, 4))
        for (status in RecalculationStatus.entries) {
            assertEquals(listOf(job.copy(status = status)), store.list(tx, tenant, status, null, null, 2))
        }
        assertEquals(listOf(job), store.list(tx, tenant, null, job.objectId, null, 3))
        assertEquals(listOf(completed), store.list(tx, tenant, null, null, job.jobId, 1))
        assertEquals(listOf(completed), store.list(tx, tenant, RecalculationStatus.COMPLETED, job.objectId, job.jobId, 1))
    }

    private fun expectInsert(value: RecalculationJob, column: String, cause: Any, inserted: Int) {
        sql.expectUpdate(
            "INSERT INTO blf_recalculation_job (tenant_id, job_id, object_id, type_id, rule_package_id, " +
                "rule_package_version, $column, cause_version, causes, status, attempts, next_run_at, " +
                "lease_version, lease_until, next_run_at_submicro, lease_until_submicro) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (tenant_id, object_id, rule_package_id, rule_package_version, $column, cause_version) DO NOTHING",
            listOf(tenant.value, value.jobId, value.objectId, value.typeId, value.ruleVersion.packageId,
                value.ruleVersion.version, cause, value.causeVersion, RecordJsonParameter(CauseSetCodec.write(causes)),
                "PENDING", 0, nextMicros, value.leaseVersion, null, 789, 0),
            inserted,
        )
    }

    private fun rows(vararg values: RecalculationJob): RecordRowsProbe =
        RecordRowsProbe(COLUMNS, values.map { value ->
            listOf(value.jobId, value.objectId, value.typeId, value.ruleVersion.packageId, value.ruleVersion.version,
                (value.cause as? RecalculationCause.Change)?.id,
                (value.cause as? RecalculationCause.Activation)?.packageId, value.causeVersion,
                CauseSetCodec.write(value.causes), value.status.name, value.attempts.toLong(),
                value.nextRunAt.truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC), 789L, value.leaseVersion,
                value.leaseUntil?.truncatedTo(ChronoUnit.MICROS)?.atOffset(ZoneOffset.UTC),
                when (value.leaseUntil) { next -> 789L; lease -> 321L; else -> null })
        })

    private companion object {
        const val FIND = "SELECT * FROM blf_recalculation_job WHERE tenant_id = ? AND job_id = ?"
        val COLUMNS = listOf("job_id", "object_id", "type_id", "rule_package_id", "rule_package_version",
            "cause_id", "activation_cause_package_id", "cause_version", "causes", "status", "attempts",
            "next_run_at", "next_run_at_submicro", "lease_version", "lease_until", "lease_until_submicro")
            .map { RecordSqlColumn(it, "text") }
    }
}

internal class RecalculationAccessProbe : RecalculationAccess {
    override val sql = RecordSqlProbe()

    override fun <T> queryObjects(
        sql: String,
        tenantId: TenantId,
        objectIds: List<UUID>,
        read: (RecordRows) -> T,
    ): T = this.sql.query(sql, listOf(tenantId.value, objectIds), read)
}
