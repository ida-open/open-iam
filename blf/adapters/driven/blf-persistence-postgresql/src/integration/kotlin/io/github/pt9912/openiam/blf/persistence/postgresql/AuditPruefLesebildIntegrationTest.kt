package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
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
 * behalten Signaturzeit und große Sequenzen exakt, und das Lesen einer leeren Kette legt keinen Kopf an. Je ein Fall
 * gilt dem beschädigten Prüfpunkt, der nicht lesbaren Kette und den Rohformen der Governance. Die Glieder schreibt
 * [Kettenglieder] über den Port; die Befunde aus diesem Lesebild bildet die Prüfung im Core.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuditPruefLesebildIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** @spec SPEC-441 Nr. 7 · die Kennung entscheidet bei gleicher Position über die Seitenfolge */
    @Test
    fun `kleinere eigene und größere Kennung an derselben Position erscheinen je einmal`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val installation = TransactionScope.Installation
        for (index in 1L..4L) db.append(draft(installation, index))
        db.execute("UPDATE blf_installation_audit_event SET installation_id = 'aaa', sequence = 2 WHERE sequence = 1")
        db.execute("UPDATE blf_installation_audit_event SET installation_id = 'zzz', sequence = 2 WHERE sequence = 3")
        db.snapshot(installation) { tx ->
            var after: UUID? = null
            for (index in 1L..4L) {
                val row = db.storage.verificationRecords(tx, installation, after, 1).single()
                assertEquals(UUID(0, index), row.auditId)
                after = row.auditId
            }
            assertTrue(db.storage.verificationRecords(tx, installation, after, 1).isEmpty())
        }
    }

    /** @spec SPEC-441 Nr. 7 · eine fremde Zeile zwischen eigenen bleibt an ihrer Position */
    @Test
    fun `eine geänderte Kennung in der Mitte verschiebt das Ereignis nicht`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val installation = TransactionScope.Installation
        for (index in 1L..3L) db.append(draft(installation, index))
        db.execute("UPDATE blf_installation_audit_event SET installation_id = 'other' WHERE sequence = 2")
        val page = db.verification(installation).map { (it as AuditVerificationRecord.Readable).record.event.draft }
        assertEquals(listOf(UUID(0, 1), UUID(0, 2), UUID(0, 3)), page.map { it.auditId })
        assertEquals(listOf(INSTALLATION, "other", INSTALLATION), page.map { it.installationId })
    }

    /** @spec SPEC-441 Nr. 7 · der gewöhnliche Leseweg bindet Zeilen und Cursor an die Installation */
    @Test
    fun `eine fremde Zeile ist im gewöhnlichen Lesen weder Glied noch Cursor`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val installation = TransactionScope.Installation
        db.append(draft(installation, 1))
        db.append(draft(installation, 2))
        db.execute("UPDATE blf_installation_audit_event SET installation_id = 'other' WHERE sequence = 2")
        assertEquals(listOf(UUID(0, 1)), db.chain(installation).map { it.event.draft.auditId })
        assertThrows(AuditCursorNotFound::class.java) {
            db.snapshot(installation) { tx -> db.storage.records(tx, installation, UUID(0, 2), 1) }
        }
    }

    /** @spec SPEC-441 Nr. 7 · eine beschädigte fremde Zeile bleibt als Cursor nutzbar */
    @Test
    fun `hinter einer beschädigten fremden Zeile folgt das eigene Glied`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val installation = TransactionScope.Installation
        db.append(draft(installation, 1))
        db.append(draft(installation, 2))
        db.execute(
            "UPDATE blf_installation_audit_event SET installation_id = 'other', payload = '[]' WHERE sequence = 1",
        )
        db.snapshot(installation) { tx ->
            val first = db.storage.verificationRecords(tx, installation, null, 1).single()
            assertEquals(AuditVerificationRecord.Damaged(UUID(0, 1)), first)
            val next = db.storage.verificationRecords(tx, installation, first.auditId, 1).single()
            assertEquals(UUID(0, 2), next.auditId)
        }
    }

    /** @spec SPEC-441 Nr. 7 · beide Lesewege trennen die Ereignisse der Mandanten */
    @Test
    fun `Ereignisse des zweiten Mandanten bleiben außerhalb beider Seiten`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        db.append(draft(scope, 1))
        db.append(draft(TransactionScope.Tenant(TenantId("other")), 2))
        assertEquals(listOf(UUID(0, 1)), db.chain(scope).map { it.event.draft.auditId })
        assertEquals(listOf(UUID(0, 1)), db.verification(scope).map { it.auditId })
    }

    /** @spec SPEC-441 Nr. 7 · die Prüfung liest fremde Installationskennungen aus dem Bestand */
    @Test
    fun `hinter dem letzten Glied bleibt ein fremdes Ereignis mit seiner Kennung sichtbar`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val installation = TransactionScope.Installation
        db.append(draft(installation, 1))
        db.append(draft(installation, 2))
        db.execute("UPDATE blf_installation_audit_event SET installation_id = 'other' WHERE sequence = 2")
        val page = db.verification(installation)
        assertEquals(listOf(UUID(0, 1), UUID(0, 2)), page.map { it.auditId })
        assertEquals("other", (page.last() as AuditVerificationRecord.Readable).record.event.draft.installationId)
    }

    /** @spec SPEC-441 Nr. 7 · beide Lesewege liefern Positionen vor der ersten regulären Position */
    @Test
    fun `die erste Seite beginnt bei minus eins und die zweite bei null`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        for (tested in listOf(scope, TransactionScope.Installation)) {
            db.append(draft(tested, 1))
            db.append(draft(tested, 2))
            val table = if (tested == scope) "blf_audit" else "blf_installation_audit_event"
            db.execute("UPDATE $table SET sequence = sequence - 2")
            db.snapshot(tested) { tx ->
                for (after in listOf(null, UUID(0, 1))) {
                    val expected = listOf(if (after == null) UUID(0, 1) else UUID(0, 2))
                    assertEquals(expected, db.storage.records(tx, tested, after, 1).map { it.event.draft.auditId })
                    assertEquals(expected, db.storage.verificationRecords(tx, tested, after, 1).map { it.auditId })
                }
            }
        }
    }

    /** @spec SPEC-441 Nr. 7 · gemeinsames schreibfreies Lesebild und beschädigte Ereignisse */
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

    /**
     * Der gelesene Prüfpunkt gleicht einschließlich Signaturzeit, Sequenz und Lücke der Eingabe.
     * `PruefpunktBytes` signiert die Eingabe und verifiziert den gelesenen Prüfpunkt.
     *
     * @spec SPEC-441 Nr. 7 · vollständiger Prüfpunkt nach dem Speichern im Lese- und Prüfpfad
     */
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

    /** @spec SPEC-441 Nr. 7 · Lesen leerer Ketten ohne Kopf-Anlage und schreibfreies Lesebild */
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

    /**
     * Ein beschädigter Prüfpunkt bleibt im Prüflesen an seiner Sequenz sichtbar.
     *
     * @spec SPEC-441 Nr. 7 · beschädigte Prüfpunktstruktur mit sichtbarer Sequenz
     */
    @Test
    fun `ein Prüfpunkt mit leerem Gap wird als Damaged seiner Sequenz gelesen und das gewöhnliche Lesen scheitert`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        db.append(draft(scope, 1))
        val first = db.checkpoint(scope, 1)
        val gap = AuditGap(2, 2, TIME, TIME.plusSeconds(2))
        val third = db.unsigned(scope, 3, TIME.plusSeconds(3), gap).copy(signature = "c2lnbmF0dXJl")
        db.save(scope, third)
        val readable = listOf(AuditVerificationCheckpoint.Readable(first), AuditVerificationCheckpoint.Readable(third))
        assertEquals(readable, db.verificationCheckpoints(scope))

        db.execute("UPDATE blf_audit_checkpoint SET gap = '[]' WHERE tenant_id = 'audit-records' AND sequence = 3")
        assertEquals(
            listOf(AuditVerificationCheckpoint.Readable(first), AuditVerificationCheckpoint.Damaged(3)),
            db.verificationCheckpoints(scope),
        )
        val ordinaryReadFailed = assertThrows(TransactionFailed::class.java) { db.checkpoints(scope) }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, ordinaryReadFailed.kind)
    }

    /**
     * Eine nicht lesbare Kette ergibt beim Prüflesen und gewöhnlichen Lesen einen Datenhaltungsfehler.
     *
     * @spec SPEC-441 Nr. 7 · Datenzugriffsfehler beim Prüflesen und gewöhnlichen Lesen
     */
    @Test
    fun `eine nicht lesbare Kette meldet jedes Lesen der Glieder als TransactionFailed`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        db.append(draft(scope, 1))
        db.checkpoint(scope, 1)
        db.execute("ALTER TABLE blf_audit RENAME TO blf_audit_unreadable")
        val reads = listOf<() -> Unit>({ db.verification(scope) }, { db.chain(scope) })
        for (read in reads) {
            val failure = assertThrows(TransactionFailed::class.java) { read() }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
        }
    }

    /**
     * Das Lesen unterscheidet ein leeres Governance-Feld von einem fehlenden. Beide Rohformen
     * ergeben dieselbe Projektion und denselben Ereignis-Hash.
     *
     * @spec SPEC-441 Nr. 7 · gespeicherte Governance vollständig lesen
     * @spec SPEC-314 Nr. 4 c) · leere Governance-Teilfelder in der Hashprojektion
     */
    @Test
    fun `gespeicherte Governance mit leerem und ohne Feld wird getrennt gelesen und ergibt dieselbe Projektion`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val fields = mapOf(
            "approvalRequired" to true, "approvalStages" to listOf(mapOf("approvals" to 1L, "kind" to "OWNERS")),
            "identityKinds" to listOf("PERSON"), "owners" to listOf(listOf("issuer", "owner")),
            "permissions" to emptyList<String>(),
        )
        db.append(
            draft(scope, 1).copy(action = "ROLE_CHANGE", governance = Governance("ACTIVATE", after = fields)),
            archived = true,
        )
        val expected = "7cc05a6aa4f223d0bcba786b439ca1cb0dfa378907edc51a5f1f39f577fdde1e"
        fun read(): AuditEvent {
            val event = db.chain(scope).single().event
            val verified = (db.verification(scope).single() as AuditVerificationRecord.Readable).record.event
            assertEquals(event, verified)
            assertEquals(event.eventHash, Kettenglieder.hash(event.draft, event.previousHash))
            val projection = AuditJson.eventContent(event.draft, event.previousHash).getValue("governance")
            assertEquals(expected, Sha256.hex(CanonicalJson.bytes(projection)))
            return event
        }
        assertEquals(emptyList<String>(), checkNotNull(read().draft.governance?.after)["permissions"])
        db.execute(
            "UPDATE blf_audit SET governance = (governance::jsonb #- '{after,permissions}')::text " +
                "WHERE tenant_id = 'audit-records' AND sequence = 1",
        )
        assertFalse(checkNotNull(read().draft.governance?.after).containsKey("permissions"))
    }

    private fun keyPair(algorithm: AuditKeyAlgorithm) = when (algorithm) {
        AuditKeyAlgorithm.ED25519 -> KeyPairGenerator.getInstance("Ed25519")
        AuditKeyAlgorithm.ECDSA_P256 -> KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }
    }.generateKeyPair()

    /** @spec SPEC-222 Nr. 4 i) Ereignisse ohne Kopf liefern die gespeicherte Kennung in Bytefolge. */
    @Test
    fun `Kennungen ohne Kopf bleiben auch bei ungültiger Form sichtbar`() {
        val db = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        db.execute("CREATE COLLATION audit_en (provider = icu, locale = 'en')")
        db.execute("ALTER TABLE blf_audit ALTER COLUMN tenant_id TYPE varchar(64) COLLATE audit_en")
        db.execute("ALTER TABLE blf_audit_checkpoint ALTER COLUMN tenant_id TYPE varchar(64) COLLATE audit_en")
        db.execute("ALTER TABLE blf_audit_head ALTER COLUMN tenant_id TYPE varchar(64) COLLATE audit_en")
        val expected = listOf("contract-E", "contract-d", "invalid one", "invalid two")
        for ((index, id) in expected.reversed().withIndex()) {
            db.append(draft(scope, index + 1L))
            db.execute("UPDATE blf_audit SET tenant_id = '$id' WHERE tenant_id = 'audit-records'")
            db.execute("DELETE FROM blf_audit_head WHERE tenant_id = 'audit-records'")
        }
        val sorted = db.snapshot(TransactionScope.Installation) { tx -> db.storage.chainTenantIds(tx) }
        assertEquals(expected, sorted)
    }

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
