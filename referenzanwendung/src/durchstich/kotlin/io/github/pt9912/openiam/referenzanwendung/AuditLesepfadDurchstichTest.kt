package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.AuditIssuerKeyRecord
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordContract
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordFixture
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordSubject
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Ausstellerleser über PostgreSQL-Ketten (Core `blf-security`): Treffer im Online-Bestand und im Archiv, Lesestörung und
 * Wiederholung nach Konflikt. Die Leseverträge der Kette prüft die Integrationseinheit der Persistenz.
 */
class AuditLesepfadDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `Ausstellerleser belegt Online-Treffer, Archiv-Treffer und die Lesestörung nach Bestätigung`() {
        val db = derived("issuer_key_record_contract")
        val report = IssuerKeyRecordContract.run("postgres-issuer-key-record") {
            db.clear()
            IssuerKeyRecordSubject(AuditIssuerKeyRecord(db.unit, db.chain) { true }, db)
        }
        report.assertPassed()
        val notReady = AuditIssuerKeyRecord(db.unit, db.chain) { false }
        val failure = assertThrows(BlfException::class.java) {
            notReady.isRecorded(TenantId("audit-missing"), "https://idp.example", 2_048)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)

        db.clear()
        val tenant = TenantId("audit-paged")
        val scope = TransactionScope.Tenant(tenant)
        val writer = ChainedAuditWriter(db.log, INSTALLATION) { COMMITTED }
        db.unit.execute(scope) { tx -> writer.append(tx, scope, (1L..100L).map { draft(scope, it) }) }
        val transport = policy(scope, 102, PolicyChangeParameter.TRANSPORT_TLS_RSA_MIN_BITS)
        db.append(transport, COMMITTED)
        val port = AuditIssuerKeyRecord(db.unit, db.chain) { true }
        assertFalse(port.isRecorded(tenant, "https://idp.example", 2_048))
        val matching = db.append(policy(scope, 103, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED)
        db.unit.execute(scope) { db.chain.archive(it, scope, matching.event.draft.auditId) }
        assertTrue(port.isRecorded(tenant, "https://idp.example", 2_048))
    }

    @Test
    fun `Ausstellerleser wiederholt nach Konflikt mit neuer Transaktion bis zur Grenze`() {
        val db = derived("audit_chain_issuer_conflict")
        val tenant = TenantId("audit-conflict")
        val scope = TransactionScope.Tenant(tenant)
        db.append(policy(scope, 1, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED)
        val oneConflict = IssuerReadFaults(db.unit, TransactionFailed.Kind.CONFLICT, 1)
        val recovered = AuditIssuerKeyRecord(oneConflict, db.chain, maxAttempts = 2) { true }
        assertTrue(recovered.isRecorded(tenant, "https://idp.example", 2_048))
        assertEquals(2, oneConflict.attempts.size)
        assertFalse(oneConflict.attempts[0] === oneConflict.attempts[1])

        for ((kind, count) in listOf(
            TransactionFailed.Kind.CONFLICT to 2,
            TransactionFailed.Kind.UNAVAILABLE to 1,
            TransactionFailed.Kind.OUTCOME_UNKNOWN to 1,
        )) {
            val faults = IssuerReadFaults(db.unit, kind, failures = 3)
            val port = AuditIssuerKeyRecord(faults, db.chain, maxAttempts = 2) { true }
            val failure = assertThrows(BlfException::class.java) {
                port.isRecorded(tenant, "https://idp.example", 2_048)
            }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
            assertEquals(count, faults.attempts.size)
        }
    }

    private fun derived(database: String): Probe =
        Probe(installDerivedSchema(database, PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList()), work))

    private fun draft(scope: TransactionScope, number: Long) = AuditEventDraft(
        tenantId = (scope as? TransactionScope.Tenant)?.tenantId,
        installationId = INSTALLATION.takeIf { scope == TransactionScope.Installation },
        auditId = UUID(0, number), actor = Actor("test", "principal"),
        action = "OBJECT_CREATE", objectRef = ObjectRef("OBJECT", null, "id-$number", null),
        occurredAt = OCCURRED, correlationId = "read-$number", outcome = "EXECUTED",
    )

    private fun policy(scope: TransactionScope, number: Long, parameter: PolicyChangeParameter): AuditEventDraft =
        draft(scope, number).copy(
            action = "SECURITY_POLICY_RELAXED",
            policyChange = PolicyChange(
                parameter, "issuer:https://idp.example", PolicyChangeValue.RsaMinBits(3_000),
                PolicyChangeValue.RsaMinBits(2_048), "test:decision",
            ),
        )

    private class Probe(val url: String) : IssuerKeyRecordFixture {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val log = PostgresAuditLog(INSTALLATION)
        val chain = PostgresAuditChainStore(INSTALLATION)

        override fun append(draft: AuditEventDraft, committedAt: Instant, archived: Boolean): AuditRecord {
            val scope = draft.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
            val writer = ChainedAuditWriter(log, INSTALLATION) { committedAt }
            unit.execute(scope) { tx ->
                writer.append(tx, scope, listOf(draft))
                if (archived) chain.archive(tx, scope, draft.auditId)
            }
            return chain(scope).last()
        }

        override fun chain(scope: TransactionScope): List<AuditRecord> =
            unit.execute(scope) { chain.records(it, scope, null, Int.MAX_VALUE) }

        override fun archive(scope: TransactionScope): List<AuditRecord> =
            chain(scope).take(partition(scope, archived = true).size)

        override fun tenant(tenantId: TenantId, state: TenantState) {
            // Der reine Audit-Leseweg hat keine Abhängigkeit von der Mandantenverwaltung.
        }

        override fun setChainReadable(tenantId: TenantId, readable: Boolean) {
            if (readable) execute("ALTER TABLE blf_audit_unreadable RENAME TO blf_audit")
            else execute("ALTER TABLE blf_audit RENAME TO blf_audit_unreadable")
        }

        fun partition(scope: TransactionScope, archived: Boolean): List<Long> {
            require(scope is TransactionScope.Tenant)
            val relation = if (archived) "e.sequence <= h.archived_through" else
                "(h.archived_through IS NULL OR e.sequence > h.archived_through)"
            return query(
                "SELECT e.sequence FROM blf_audit e JOIN blf_audit_head h USING (tenant_id) " +
                    "WHERE e.tenant_id = '${scope.tenantId.value}' AND $relation ORDER BY e.sequence",
            ).map { it as Long }
        }

        fun clear() = execute(
            "TRUNCATE blf_audit, blf_audit_head, blf_audit_checkpoint, " +
                "blf_installation_audit_event, blf_installation_audit_head, blf_installation_audit_checkpoint",
        )

        fun execute(sql: String) {
            DriverManager.getConnection(url).use { it.createStatement().use { statement -> statement.execute(sql) } }
        }

        private fun query(sql: String): List<Any?> = DriverManager.getConnection(url).use {
            it.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getObject(1)) } }
            }
        }
    }

    private class IssuerReadFaults(
        private val unit: UnitOfWork,
        private val kind: TransactionFailed.Kind,
        private var failures: Int,
    ) : UnitOfWork {
        val attempts = mutableListOf<Transaction>()

        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
            unit.execute(scope) { tx ->
                attempts += tx
                val result = work(tx)
                if (failures > 0) {
                    failures--
                    throw TransactionFailed(kind)
                }
                result
            }
    }

    private companion object {
        const val INSTALLATION = "contract-installation"
        val OCCURRED: Instant = Instant.parse("2026-12-03T10:00:00.123456789Z")
        val COMMITTED: Instant = Instant.parse("2026-12-03T10:00:01.789123999Z")
    }
}
