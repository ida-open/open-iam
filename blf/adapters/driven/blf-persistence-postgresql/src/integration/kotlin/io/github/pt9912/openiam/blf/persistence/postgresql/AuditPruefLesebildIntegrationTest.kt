package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Das Lesebild der Kettenprüfung auf je einer Kopie des DDL-Fixtures `grundschema`: Seiten, Prüfpunkte und Kopf liest
 * eine schreibfreie Transaktion aus demselben Stand, eine beschädigte Zeile bleibt an ihrer Stelle sichtbar, Prüfpunkte
 * behalten Signaturzeit und große Sequenzen exakt, und das Lesen einer leeren Kette legt keinen Kopf an. Die Glieder
 * schreibt [Kettenglieder] über den Port; die Befunde aus diesem Lesebild bildet die Prüfung im Core.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuditPruefLesebildIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @Test
    fun `Seiten Prüfpunkte und Kopf bleiben bei gleichzeitigem Append und Archivwechsel in demselben Lesebild`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        (1L..103L).forEach { db.append(draft(scope, it), archived = it == 100L) }
        val checkpoint = db.checkpoint(scope, 1)
        val written = db.chain(scope)
        var pages = 0
        val (records, checkpoints, head) = db.snapshot(scope) { tx ->
            val read = db.storage.verificationCheckpoints(tx, scope)
            val all = mutableListOf<AuditVerificationRecord>()
            do {
                val page = db.storage.verificationRecords(tx, scope, all.lastOrNull()?.auditId, PAGE)
                if (pages++ == 0) db.append(draft(scope, 500), archived = true)
                all += page
            } while (page.size == PAGE)
            Triple(all, read, db.storage.readHead(tx, scope))
        }
        assertTrue(pages > 1)
        assertEquals(written.map { AuditVerificationRecord.Readable(it) }, records)
        assertEquals(listOf(AuditVerificationCheckpoint.Readable(checkpoint)), checkpoints)
        assertEquals(written.last().event.let { AuditHead(it.draft.auditId, it.eventHash) }, head)
        assertEquals(UUID(0, 500), db.verification(scope).last().auditId)

        db.execute(
            "UPDATE blf_audit SET correlation_id = 'changed' WHERE tenant_id = 'audit-records' AND sequence = 100",
        )
        val changed = db.verification(scope)[99] as AuditVerificationRecord.Readable
        assertEquals("changed", changed.record.event.draft.correlationId)
        val event = changed.record.event
        assertNotEquals(event.eventHash, Kettenglieder.hash(event.draft, event.previousHash))
        db.execute(
            "UPDATE blf_audit SET correlation_id = 'synthetic-canary-100', payload = '[false]' " +
                "WHERE tenant_id = 'audit-records' AND sequence = 100",
        )
        val damaged = db.verification(scope)
        assertEquals(AuditVerificationRecord.Damaged(UUID(0, 100)), damaged[99])
        assertEquals(UUID(0, 500), damaged.last().auditId)
        assertEquals(104, damaged.size)
        val ordinaryReadFailed = assertThrows(TransactionFailed::class.java) { db.chain(scope) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, ordinaryReadFailed.kind)
        db.execute("DELETE FROM blf_audit WHERE tenant_id = 'audit-records' AND sequence = 100")
        val broken = db.verification(scope).map { (it as AuditVerificationRecord.Readable).record.event }
        assertEquals(UUID(0, 101), broken[99].draft.auditId)
        assertNotEquals(broken[98].eventHash, broken[99].previousHash)
    }

    @Test
    fun `PostgreSQL erhält Signaturzeit und große Sequenzen für beide Verfahren exakt`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        for (algorithm in AuditKeyAlgorithm.entries) {
            for ((index, sequence) in listOf(9_007_199_254_740_992L, 9_007_199_254_740_993L, Long.MAX_VALUE)
                .withIndex()
            ) {
                val testedScope = TransactionScope.Tenant(TenantId("audit-${algorithm.name}-$index"))
                db.append(draft(testedScope, 1))
                val pair = keyPair(algorithm)
                val gap = AuditGap(1, sequence - 1, TIME, TIME.plusNanos(1))
                val unsigned = db.unsigned(testedScope, sequence, TIME.plusNanos(2), gap)
                val first = PruefpunktBytes.sign(unsigned, algorithm, pair)
                db.save(testedScope, first)
                assertEquals(first, db.checkpoints(testedScope).single())
                val readable = listOf(AuditVerificationCheckpoint.Readable(first))
                assertEquals(readable, db.verificationCheckpoints(testedScope))
                assertTrue(PruefpunktBytes.verifies(db.checkpoints(testedScope).single(), algorithm, pair.public))
                if (index == 1) {
                    db.append(draft(testedScope, 2), TIME.plusNanos(3))
                    val next = first.sequence + 2
                    val second = PruefpunktBytes.sign(
                        db.unsigned(testedScope, next, TIME.plusNanos(6), AuditGap(next - 1, next - 1,
                            TIME.plusNanos(4), TIME.plusNanos(5))),
                        algorithm, pair,
                    )
                    db.save(testedScope, second)
                    assertEquals(listOf(first, second), db.checkpoints(testedScope))
                    assertTrue(PruefpunktBytes.verifies(db.checkpoints(testedScope).last(), algorithm, pair.public))
                }
            }
        }
    }

    @Test
    fun `leere Ketten bleiben im Lesebild leer und der schreibfreie Adapter weist Kopf-Anlage ab`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val installation = TransactionScope.Installation
        for (tested in listOf(scope, installation)) {
            val read = db.snapshot(tested) { tx ->
                Triple(
                    db.storage.verificationRecords(tx, tested, null, PAGE),
                    db.storage.verificationCheckpoints(tx, tested),
                    db.storage.readHead(tx, tested),
                )
            }
            val empty = Triple(
                emptyList<AuditVerificationRecord>(), emptyList<AuditVerificationCheckpoint>(), AuditHead(null, null),
            )
            assertEquals(empty, read)
        }
        assertEquals(0, db.countHeads())
        assertThrows(TransactionFailed::class.java) {
            PostgresUnitOfWork.readOnlySnapshot(db::connect).execute(installation) {
                db.storage.lockHead(it, installation)
            }
        }
        assertEquals(0, db.countHeads())
    }

    private fun keyPair(algorithm: AuditKeyAlgorithm) = when (algorithm) {
        AuditKeyAlgorithm.ED25519 -> KeyPairGenerator.getInstance("Ed25519")
        AuditKeyAlgorithm.ECDSA_P256 -> KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }
    }.generateKeyPair()

    private fun draft(scope: TransactionScope, sequence: Long) = AuditEventDraft(
        tenantId = (scope as? TransactionScope.Tenant)?.tenantId, auditId = UUID(0, sequence),
        actor = Actor("fixture", "synthetic-operator"), action = "OBJECT_CREATE",
        objectRef = ObjectRef("OBJECT", "contract-object", "object-$sequence", 1), occurredAt = TIME,
        correlationId = "synthetic-canary-$sequence", outcome = "EXECUTED",
        installationId = INSTALLATION.takeIf { scope == TransactionScope.Installation },
    )

    private class Probe(private val url: String) {
        val unit = PostgresUnitOfWork(::connect)
        val storage = PostgresAuditChainStore(INSTALLATION)
        private val log = PostgresAuditLog(INSTALLATION)

        fun connect(): Connection = DriverManager.getConnection(url)

        fun <T> snapshot(scope: TransactionScope, read: (Transaction) -> T): T =
            PostgresUnitOfWork.readOnlySnapshot(::connect).execute(scope, read)

        fun append(draft: AuditEventDraft, at: Instant = TIME, archived: Boolean = false) {
            val scope = draft.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
            unit.execute(scope) { tx ->
                Kettenglieder(log, INSTALLATION) { at }.append(tx, scope, listOf(draft))
                if (archived) storage.archive(tx, scope, draft.auditId)
            }
        }

        fun chain(scope: TransactionScope): List<AuditRecord> =
            unit.execute(scope) { storage.records(it, scope, null, Int.MAX_VALUE) }

        fun verification(scope: TransactionScope): List<AuditVerificationRecord> =
            snapshot(scope) { storage.verificationRecords(it, scope, null, Int.MAX_VALUE) }

        fun unsigned(scope: TransactionScope, sequence: Long, at: Instant, gap: AuditGap?): AuditCheckpoint {
            val records = chain(scope)
            val head = records.last().event
            return AuditCheckpoint(
                (scope as? TransactionScope.Tenant)?.tenantId, sequence, head.draft.auditId, head.eventHash,
                records.first().event.previousHash, at, "Prüfschlüssel-😀", gap, "",
            )
        }

        fun checkpoint(scope: TransactionScope, sequence: Long): AuditCheckpoint =
            unsigned(scope, sequence, TIME.plusSeconds(1), null).copy(signature = "c2lnbmF0dXJl")
                .also { save(scope, it) }

        fun save(scope: TransactionScope, checkpoint: AuditCheckpoint) =
            unit.execute(scope) { storage.saveCheckpoint(it, scope, checkpoint) }

        fun checkpoints(scope: TransactionScope): List<AuditCheckpoint> =
            unit.execute(scope) { storage.checkpoints(it, scope) }

        fun verificationCheckpoints(scope: TransactionScope): List<AuditVerificationCheckpoint> =
            snapshot(scope) { storage.verificationCheckpoints(it, scope) }

        fun execute(sql: String) {
            connect().use { connection -> connection.createStatement().use { it.execute(sql) } }
        }

        fun countHeads(): Int = connect().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(
                    "SELECT (SELECT count(*) FROM blf_audit_head)+(SELECT count(*) FROM blf_installation_audit_head)",
                ).use { rows -> rows.next(); rows.getInt(1) }
            }
        }
    }

    private companion object {
        const val INSTALLATION = "contract-installation"
        const val PAGE = 50
        val TIME: Instant = Instant.parse("2033-01-02T03:04:05.123456789Z")
        val scope = TransactionScope.Tenant(TenantId("audit-records"))
    }
}
