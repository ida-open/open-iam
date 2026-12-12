package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.security.AuditIssuerKeyRecord
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * `AuditIssuerKeyRecord` (`SPEC-480` Nr. 6 f), `SPEC-445`) über der Kette im Speicher ([AuditPruefBestand]). Die
 * Leseverträge der Kette in PostgreSQL prüft die Integration der Persistenz.
 */
class AuditIssuerKeyRecordTest {
    /**
     * Vertragsfälle `IKR-SC-01` (Treffer online und im Archiv) und `IKR-SC-02` (Lesestörung); dazu die Suche über die
     * erste Seite hinaus, an einem fremden Parameter vorbei, und die Abweisung vor der Initialisierung.
     */
    @Test
    fun `Ausstellerleser besteht die Vertragsfälle über der Kette im Speicher, liest über Seiten und Archiv und weist vor der Initialisierung ab`() {
        val report = IssuerKeyRecordContract.run("memory-chain-issuer-key-record") {
            val db = AuditPruefBestand()
            IssuerKeyRecordSubject(AuditIssuerKeyRecord(db.unit, db.store) { true }, db)
        }
        report.assertPassed()
        assertEquals(setOf("IKR-SC-01", "IKR-SC-02"), report.cases.map { it.fixtureId }.toSet())

        val db = AuditPruefBestand()
        val notReady = AuditIssuerKeyRecord(db.unit, db.store) { false }
        val failure = assertThrows(BlfException::class.java) {
            notReady.isRecorded(TenantId("audit-missing"), ISSUER, BITS)
        }
        assertEquals(ErrorCode.NOT_INITIALIZED, failure.code)

        val tenant = TenantId("audit-paged")
        val scope = TransactionScope.Tenant(tenant)
        (1L..100L).forEach { db.append(db.draft(scope, it), COMMITTED) }
        db.append(policy(db, scope, 102, PolicyChangeParameter.TRANSPORT_TLS_RSA_MIN_BITS), COMMITTED)
        val port = AuditIssuerKeyRecord(db.unit, db.store) { true }
        assertFalse(port.isRecorded(tenant, ISSUER, BITS))
        db.append(policy(db, scope, 103, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED, archived = true)
        assertTrue(port.isRecorded(tenant, ISSUER, BITS))
    }

    /** `SPEC-445`: `CONFLICT` startet eine neue Transaktion bis zur Grenze; jede andere Störung bricht sofort ab. */
    @Test
    fun `Ausstellerleser wiederholt nach Konflikt mit neuer Transaktion bis zur Grenze`() {
        val db = AuditPruefBestand()
        val tenant = TenantId("audit-conflict")
        val scope = TransactionScope.Tenant(tenant)
        db.append(policy(db, scope, 1, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED)
        val oneConflict = ReadFaults(db.unit, TransactionFailed.Kind.CONFLICT, 1)
        val recovered = AuditIssuerKeyRecord(oneConflict, db.store, maxAttempts = 2) { true }
        assertTrue(recovered.isRecorded(tenant, ISSUER, BITS))
        assertEquals(2, oneConflict.attempts.size)
        assertNotSame(oneConflict.attempts[0], oneConflict.attempts[1])

        for ((kind, count) in listOf(
            TransactionFailed.Kind.CONFLICT to 2,
            TransactionFailed.Kind.UNAVAILABLE to 1,
            TransactionFailed.Kind.OUTCOME_UNKNOWN to 1,
        )) {
            val faults = ReadFaults(db.unit, kind, failures = 3)
            val port = AuditIssuerKeyRecord(faults, db.store, maxAttempts = 2) { true }
            val failure = assertThrows(BlfException::class.java) { port.isRecorded(tenant, ISSUER, BITS) }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
            assertEquals(count, faults.attempts.size)
        }
    }

    private fun policy(
        db: AuditPruefBestand, scope: TransactionScope, number: Long, parameter: PolicyChangeParameter,
    ): AuditEventDraft = db.draft(scope, number).copy(
        action = "SECURITY_POLICY_RELAXED",
        policyChange = PolicyChange(
            parameter, "issuer:$ISSUER", PolicyChangeValue.RsaMinBits(3_000), PolicyChangeValue.RsaMinBits(BITS),
            "test:decision",
        ),
    )

    /** Lässt die ersten [failures] Transaktionen nach ihrer Arbeit mit [kind] scheitern und merkt jede Transaktion. */
    private class ReadFaults(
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
        const val ISSUER = "https://idp.example"
        const val BITS = 2_048
        val COMMITTED = pruefZeit
    }
}
