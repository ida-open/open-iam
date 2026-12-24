package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Audit-Leseverträge und persistente Trennkante zwischen Online-Bestand und Archiv auf je einer Kopie des
 * DDL-Fixtures `grundschema` und auf der Altform `audit-writer-legacy.sql`, die die Altform `durchstich-audit.sql`
 * additiv erweitert. Die Glieder schreibt [Kettenglieder] über den Port.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuditLesepfadIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /** @spec SPEC-441 Nr. 2 a), c) und Nr. 7 a), d), e) · Archivpräfix, Rollback, Seitenbildung und bleibender Kopf */
    @Test
    fun `das Archivpräfix ändert sich dauerhaft, monoton und in derselben Transaktion wie der Kopf`() {
        val db = derived()
        val scope = TransactionScope.Tenant(TenantId("audit-prefix"))
        val drafts = (1L..5L).map { draft(scope, it) }
        val events = drafts.map { db.append(it, COMMITTED) }
        val installed = db.append(
            policy(TransactionScope.Installation, 1, PolicyChangeParameter.TOKEN_RSA_MIN_BITS), COMMITTED,
        )
        val head = events.last().event
        assertNull(db.archiveBoundary(scope))

        assertThrows(Abort::class.java) {
            db.unit.execute(scope) {
                db.chain.archive(it, scope, drafts[1].auditId)
                throw Abort()
            }
        }
        assertNull(db.archiveBoundary(scope))

        db.unit.execute(scope) {
            db.chain.archive(it, scope, drafts[1].auditId)
            db.chain.archive(it, scope, drafts[0].auditId)
        }
        assertEquals(2L, db.archiveBoundary(scope))
        assertEquals(listOf(1L, 2L), db.partition(scope, archived = true))
        assertEquals(listOf(3L, 4L, 5L), db.partition(scope, archived = false))
        assertEquals(events, db.chain(scope))
        assertEquals(listOf(events[2], events[3]), db.unit.execute(scope) {
            db.chain.records(it, scope, drafts[1].auditId, 2)
        })

        val installation = TransactionScope.Installation
        db.unit.execute(installation) { db.chain.archive(it, installation, installed.event.draft.auditId) }
        assertEquals(1L, db.archiveBoundary(installation))
        assertEquals(listOf(installed), db.chain(installation))
        assertEquals(2L, db.archiveBoundary(scope))

        db.unit.execute(scope) { db.chain.remove(it, scope, drafts.last().auditId) }
        assertEquals(emptyList<AuditRecord>(), db.chain(scope))
        assertEquals(2L, db.archiveBoundary(scope))
        assertEquals(head.draft.auditId, db.unit.execute(scope) { db.chain.lockHead(it, scope) }.auditId)
        val next = db.append(draft(scope, 6), COMMITTED)
        assertEquals(head.eventHash, next.event.previousHash)
        assertEquals(listOf(6L), db.partition(scope, archived = false))
    }

    /** @spec SPEC-441 Nr. 7 · Inhalt der Altzeile und neuer Ereignisse über Lesen und Append */
    @Test
    fun `Altzeile und exakte Fachwerte behalten ihre Siegel im additiv erweiterten Referenzschema`() {
        val db = Probe(umgebung.leereDatenbank())
        val tenant = TenantId("audit-reader-old")
        val scope = TransactionScope.Tenant(tenant)
        val root = "288f920ffaeb77597070d6f9203225eff902d188ef31e1f3314a912f13f1cfe8"
        val oldHash = "89584521e7cfe86a14112051a66bcc49413c16044e3c88ee19e2af4202f2e5f0"
        val newHash = "c896e471d1e575bff45acf6ee8e6f5e82dc12658a49973481e1afd90c9531f5d"
        val oldId = UUID(0, 199)
        val initialSchema = PersistenzTestumgebung.altform("audit-writer-legacy.sql")
        db.execute(initialSchema)
        db.execute(
            """
            INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action, object_kind,
                object_id, occurred_at, correlation_id, outcome, previous_hash, event_hash, appended_at)
            VALUES ('audit-reader-old', 1, '$oldId', 'old', 'a\u0000b', 'OBJECT_CREATE', 'OBJECT', 'x\u0000y',
                '2026-12-03T10:00:00.123Z', 'read-199', 'EXECUTED', '$root', '$oldHash', '2026-12-03T10:00:01.789Z');
            INSERT INTO blf_audit_head (tenant_id, sequence, audit_id, event_hash)
            VALUES ('audit-reader-old', 1, '$oldId', '$oldHash');
            """.trimIndent(),
        )
        db.execute(PersistenzTestumgebung.altform("durchstich-audit.sql"))
        val old = db.chain(scope).single()
        assertEquals(Actor("old", "a\\u0000b"), old.event.draft.actor)
        assertEquals("x\\u0000y", old.event.draft.objectRef.id)
        assertEquals(oldHash, old.event.eventHash)
        assertEquals(oldHash, Kettenglieder.hash(old.event.draft, root))

        val governance = Governance(
            "CHANGE",
            before = mapOf("explicit" to emptyList<String>(), "branch" to mapOf("empty" to emptyMap<String, Any>())),
            after = emptyMap(),
            validTo = OCCURRED,
        )
        val event = draft(scope, 200).copy(
            action = "ROLE_CHANGE", actor = Actor("old", "a\u0000b"),
            objectRef = ObjectRef("OBJECT", null, "x\u0000y", 9), governance = governance,
        )
        val record = db.append(event, COMMITTED)
        assertEquals(AuditRecord(AuditEvent(event, oldHash, newHash), COMMITTED), record)
        db.unit.execute(scope) { db.chain.archive(it, scope, event.auditId) }
        assertEquals(listOf(old, record), db.chain(scope))
        assertEquals(listOf(false, true), db.idEncodings(scope))
        assertEquals(newHash, Kettenglieder.hash(db.chain(scope).last().event.draft, oldHash))
        val verification = PostgresUnitOfWork.readOnlySnapshot { DriverManager.getConnection(db.url) }
            .execute(scope) { db.chain.verificationRecords(it, scope, null, Int.MAX_VALUE) }
        assertEquals(listOf(old, record).map { AuditVerificationRecord.Readable(it) }, verification)
        assertCheckpointRoundTrip(db, scope, record)

        val added = draft(scope, 201).copy(decisionId = UUID(0, 991))
        val appended = db.append(added, COMMITTED)
        val expectedAddedHash = "51ddfb0b5d4ccfa664ef4fc82dcfec420f4474c19d75cb5036b9068044445c3d"
        assertEquals(AuditRecord(AuditEvent(added, newHash, expectedAddedHash), COMMITTED), appended)
        assertEquals(listOf(old, record, appended), db.chain(scope))
    }

    /** @spec SPEC-441 Nr. 7 und Nr. 7 a) · Altzeile, nächste Verkettung und Lesen hinter dem Cursor */
    @Test
    fun `eine Installations-Altzeile bleibt lesbar und verkettet das nächste Glied`() {
        val db = derived()
        val scope = TransactionScope.Installation
        val root = "82a9de4ba3e69fdb5c08a85870bbbd3142599f681d40679aa3e555945fd117f6"
        val oldHash = "4c74bca1f2474f54bca20fc269e28af01c38f223acdf617429e2991dfa29b324"
        val newHash = "be3ff6bea5bf795f1f1e0f51dafb1f8b17a871806afcde982b9e34fb56ba0f2f"
        val oldId = UUID(0, 301)
        db.execute(
            """
            INSERT INTO blf_installation_audit_head
                (singleton, installation_id, root_hash, sequence, audit_id, event_hash)
            VALUES (TRUE, '$INSTALLATION', '$root', 1, '$oldId', '$oldHash');
            INSERT INTO blf_installation_audit_event (installation_id, sequence, audit_id, action, occurred_at,
                correlation_id, outcome, previous_hash, event_hash, appended_at, payload)
            VALUES ('$INSTALLATION', 1, '$oldId', 'ISSUER_TENANT_REJECTED', '2026-12-03T10:00:00.123Z',
                'read-301', 'REJECTED', '$root', '$oldHash', '2026-12-03T10:00:01.789Z',
                '{"actor":{"issuer":"issuer","principalId":"principal"},
                  "objectRef":{"id":"old-requested","kind":"TENANT"},"reasonCode":"ACCESS_DENIED"}');
            """.trimIndent(),
        )
        val oldDraft = draft(scope, 301).copy(
            actor = Actor("issuer", "principal"), action = "ISSUER_TENANT_REJECTED",
            objectRef = ObjectRef("TENANT", null, "old-requested", null),
            occurredAt = Instant.parse("2026-12-03T10:00:00.123Z"), outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
        )
        val oldRecord = AuditRecord(AuditEvent(oldDraft, root, oldHash), Instant.parse("2026-12-03T10:00:01.789Z"))
        val read = db.chain(scope).single()
        assertEquals(oldRecord, read)
        assertEquals(oldHash, Kettenglieder.hash(read.event.draft, root))

        val newDraft = draft(scope, 302).copy(
            actor = Actor("system", "bootstrap"), action = "ARCHIVE_DISABLED",
            objectRef = ObjectRef("ARCHIVE", null, INSTALLATION, null),
            archiveChange = AuditDecisionJustification("decision-archive"),
        )
        val newRecord = AuditRecord(AuditEvent(newDraft, oldHash, newHash), COMMITTED)
        assertEquals(newRecord, db.append(newDraft, COMMITTED))
        db.unit.execute(scope) { db.chain.archive(it, scope, oldId) }
        assertEquals(listOf(oldRecord, newRecord), db.chain(scope))
        assertEquals(listOf(newRecord), db.unit.execute(scope) { db.chain.records(it, scope, oldId, 2) })
    }

    /** @spec SPEC-441 Nr. 7 · vollständiger Inhalt verschachtelter Governance */
    @Test
    fun `tief verschachtelte Governance bleibt vollständig lesbar und versiegelt`() {
        val db = derived()
        val scope = TransactionScope.Tenant(TenantId("audit-nested"))
        var nested: Any = "Blatt"
        repeat(96) { depth -> nested = listOf("Stufe-$depth", nested) }
        // Der Speicher erhält eine verschachtelte JSON-Feldgruppe direkt aus seal.
        val fields = Governance("CHANGE", before = mapOf("owners" to nested))
        val draft = draft(scope, 1).copy(
            action = "ROLE_CHANGE", governance = fields,
            objectRef = ObjectRef("ROLE_CHANGE_REQUEST", null, UUID(0, 17).toString(), null),
        )
        val written = db.unit.execute(scope) { tx ->
            db.log.append(tx, scope) {
                val root = "root"
                AuditRecord(AuditEvent(draft, root, Kettenglieder.hash(draft, root)), COMMITTED)
            }
        }
        val read = db.chain(scope).single()
        var level = read.event.draft.governance?.before?.get("owners")
        for (depth in 95 downTo 0) {
            val children = level as List<*>
            assertEquals(2, children.size)
            assertEquals("Stufe-$depth", children.first())
            level = children.last()
        }
        assertEquals("Blatt", level)
        assertEquals(written.event.eventHash, Kettenglieder.hash(read.event.draft, "root"))
    }

    @Test
    fun `ein fremder erster Installationsprüfpunkt wird beim Wechsel vom leeren Kopf nicht zurückgegeben`() {
        val db = derived()
        val scope = TransactionScope.Installation
        val foreign = PostgresAuditChainStore("new-installation")
        val checkpoint = AuditCheckpoint(
            null, 1, UUID(0, 1), "head", "anchor", COMMITTED, "test-key", null, "c2lnbmF0dXJl",
        )
        assertEquals(emptyList<AuditCheckpoint>(), db.unit.execute(scope) { db.chain.checkpoints(it, scope) })
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val reader = PostgresUnitOfWork {
                db.beforeFirstInstallationCheckpointQuery {
                    threads.submit { db.unit.execute(scope) { foreign.saveCheckpoint(it, scope, checkpoint) } }
                        .get(5, TimeUnit.SECONDS)
                }
            }
            val failure = assertThrows(BlfException::class.java) {
                reader.execute(scope) { db.chain.checkpoints(it, scope) }
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
        }
        assertEquals(listOf(checkpoint), db.unit.execute(scope) { foreign.checkpoints(it, scope) })
    }

    /**
     * Ohne `INSTALLATION_ID` nennt der Kettenkopf der Installation, ob ihre Kette besteht; Ereignisse und Sperre
     * verlangen die Kennung weiter.
     *
     * @spec SPEC-222 Nr. 5
     */
    @Test
    fun `der Kopf der Installation ist ohne Kennung lesbar, die Kette nicht`() {
        val db = derived()
        val scope = TransactionScope.Installation
        val unbound = PostgresAuditChainStore()
        fun head() = db.unit.execute(scope) { unbound.readHead(it, scope) }
        assertEquals(AuditHead(null, null), head())
        val written = db.append(draft(scope, 1), COMMITTED).event
        assertEquals(AuditHead(written.draft.auditId, written.eventHash), head())
        for (access in listOf<(Transaction) -> Any>(
            { unbound.lockHead(it, scope) }, { unbound.records(it, scope, null, 1) },
        )) {
            val failure = assertThrows(BlfException::class.java) { db.unit.execute(scope) { access(it) } }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
        }
        val tenant = TransactionScope.Tenant(TenantId("foreign"))
        assertThrows(ScopeViolation::class.java) { db.unit.execute(tenant) { unbound.readHead(it, scope) } }
    }

    private fun assertCheckpointRoundTrip(db: Probe, scope: TransactionScope.Tenant, record: AuditRecord) {
        val checkpoint = AuditCheckpoint(
            scope.tenantId, 1, record.event.draft.auditId, record.event.eventHash, record.event.previousHash,
            COMMITTED, "test-key", AuditGap(1, 2, OCCURRED, COMMITTED), "c2lnbmF0dXJl",
        )
        db.unit.execute(scope) { db.chain.saveCheckpoint(it, scope, checkpoint) }
        assertEquals(listOf(checkpoint), db.unit.execute(scope) { db.chain.checkpoints(it, scope) })
    }

    private fun derived(): Probe = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))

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

    private class Probe(val url: String) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val log = PostgresAuditLog(INSTALLATION)
        val chain = PostgresAuditChainStore(INSTALLATION)

        fun append(draft: AuditEventDraft, committedAt: Instant): AuditRecord {
            val scope = draft.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
            val writer = Kettenglieder(log, INSTALLATION) { committedAt }
            unit.execute(scope) { tx -> writer.append(tx, scope, listOf(draft)) }
            return chain(scope).last()
        }

        fun chain(scope: TransactionScope): List<AuditRecord> =
            unit.execute(scope) { chain.records(it, scope, null, Int.MAX_VALUE) }

        fun beforeFirstInstallationCheckpointQuery(before: () -> Unit): Connection {
            val connection = DriverManager.getConnection(url)
            var waiting = true
            return Proxy.newProxyInstance(
                Connection::class.java.classLoader,
                arrayOf(Connection::class.java),
            ) { _, method, args ->
                val sql = args?.firstOrNull() as? String
                if (waiting && method.name == "prepareStatement" &&
                    sql?.contains("blf_installation_audit_checkpoint") == true
                ) {
                    waiting = false
                    before()
                }
                try {
                    method.invoke(connection, *args.orEmpty())
                } catch (failure: InvocationTargetException) {
                    throw failure.targetException
                }
            } as Connection
        }

        fun archiveBoundary(scope: TransactionScope): Long? {
            val sql = if (scope is TransactionScope.Tenant) {
                "SELECT archived_through FROM blf_audit_head WHERE tenant_id = '${scope.tenantId.value}'"
            } else {
                "SELECT archived_through FROM blf_installation_audit_head WHERE singleton = TRUE"
            }
            return query(sql).singleOrNull() as Long?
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

        fun idEncodings(scope: TransactionScope.Tenant): List<Boolean> = query(
            "SELECT COALESCE(ids_are_json, FALSE) FROM blf_audit " +
                "WHERE tenant_id = '${scope.tenantId.value}' ORDER BY sequence",
        ).map { it as Boolean }

        fun execute(sql: String) {
            DriverManager.getConnection(url).use { it.createStatement().use { statement -> statement.execute(sql) } }
        }

        private fun query(sql: String): List<Any?> = DriverManager.getConnection(url).use {
            it.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getObject(1)) } }
            }
        }
    }

    private class Abort : RuntimeException()

    private companion object {
        const val INSTALLATION = "contract-installation"
        val OCCURRED: Instant = Instant.parse("2026-12-03T10:00:00.123456789Z")
        val COMMITTED: Instant = Instant.parse("2026-12-03T10:00:01.789123999Z")
    }
}
