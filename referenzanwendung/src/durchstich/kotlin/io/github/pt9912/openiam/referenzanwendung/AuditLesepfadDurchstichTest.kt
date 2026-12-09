package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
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
import io.github.pt9912.openiam.blf.testing.AuditChainStoreContract
import io.github.pt9912.openiam.blf.testing.AuditChainStoreSubject
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordContract
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordFixture
import io.github.pt9912.openiam.blf.testing.IssuerKeyRecordSubject
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Audit-Leseverträge und persistente Trennkante zwischen Online-Bestand und Archiv auf PostgreSQL. */
class AuditLesepfadDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `PostgreSQL hält die Kettenverträge einschließlich PERS-CT-16`() {
        val db = derived("audit_chain_contract")
        val report = AuditChainStoreContract.run("postgres-audit-chain") {
            db.clear()
            AuditChainStoreSubject(db.unit, db.log, db.chain)
        }
        assertTrue(report.cases.any { it.fixtureId == "PERS-CT-16" })
        report.assertPassed()
    }

    @Test
    fun `das Archivpräfix ändert sich dauerhaft, monoton und in derselben Transaktion wie der Kopf`() {
        val db = derived("audit_chain_prefix")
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

    @Test
    fun `Altzeile und exakte Fachwerte behalten ihre Siegel im additiv erweiterten Referenzschema`() {
        val db = Probe(createProbeDatabase("audit_chain_legacy"))
        val tenant = TenantId("audit-reader-old")
        val scope = TransactionScope.Tenant(tenant)
        val root = "288f920ffaeb77597070d6f9203225eff902d188ef31e1f3314a912f13f1cfe8"
        val oldHash = "89584521e7cfe86a14112051a66bcc49413c16044e3c88ee19e2af4202f2e5f0"
        val newHash = "c896e471d1e575bff45acf6ee8e6f5e82dc12658a49973481e1afd90c9531f5d"
        val oldId = UUID(0, 199)
        val initialSchema = checkNotNull(javaClass.getResource("/schema/audit-writer-legacy.sql")).readText()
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
        db.execute(Basiskomposition.schema())
        val old = db.chain(scope).single()
        assertEquals(Actor("old", "a\\u0000b"), old.event.draft.actor)
        assertEquals("x\\u0000y", old.event.draft.objectRef.id)
        assertEquals(oldHash, old.event.eventHash)
        assertEquals(oldHash, ChainedAuditWriter.eventHash(old.event.draft, root))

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
        assertEquals(newHash, ChainedAuditWriter.eventHash(db.chain(scope).last().event.draft, oldHash))
        val verifierFixture = AuditVerifierPostgresFixture(db.url)
        verifierFixture.tenant(tenant, io.github.pt9912.openiam.blf.api.TenantState.ACTIVE)
        val verification = verifierFixture.verifier().verifyChain(tenant, null)
        assertEquals(io.github.pt9912.openiam.blf.api.VerificationResult.OK, verification.result)
        assertEquals(oldId, verification.checkedFromAuditId)
        assertEquals(event.auditId, verification.checkedToAuditId)
        assertCheckpointRoundTrip(db, scope, record)

        val added = draft(scope, 201).copy(decisionId = UUID(0, 991))
        val appended = db.append(added, COMMITTED)
        val expectedAddedHash = "51ddfb0b5d4ccfa664ef4fc82dcfec420f4474c19d75cb5036b9068044445c3d"
        assertEquals(AuditRecord(AuditEvent(added, newHash, expectedAddedHash), COMMITTED), appended)
        assertEquals(listOf(old, record, appended), db.chain(scope))
    }

    @Test
    fun `eine Installations-Altzeile bleibt lesbar und verkettet das nächste Glied`() {
        val db = derived("audit_installation_chain_legacy")
        val scope = TransactionScope.Installation
        val root = "82a9de4ba3e69fdb5c08a85870bbbd3142599f681d40679aa3e555945fd117f6"
        val oldHash = "4c74bca1f2474f54bca20fc269e28af01c38f223acdf617429e2991dfa29b324"
        val newHash = "be3ff6bea5bf795f1f1e0f51dafb1f8b17a871806afcde982b9e34fb56ba0f2f"
        val oldId = UUID(0, 301)
        db.execute(
            """
            INSERT INTO blf_installation_audit_head (singleton, installation_id, root_hash, sequence, audit_id, event_hash)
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
        assertEquals(oldHash, ChainedAuditWriter.eventHash(read.event.draft, root))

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
    fun `tief verschachtelte Governance bleibt vollständig lesbar und versiegelt`() {
        val db = derived("audit_chain_nested_governance")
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
                AuditRecord(AuditEvent(draft, root, ChainedAuditWriter.eventHash(draft, root)), COMMITTED)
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
        assertEquals(written.event.eventHash, ChainedAuditWriter.eventHash(read.event.draft, "root"))
    }

    @Test
    fun `ein fremder erster Installationsprüfpunkt wird beim Wechsel vom leeren Kopf nicht zurückgegeben`() {
        val db = derived("audit_chain_installation_binding")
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

    private fun assertCheckpointRoundTrip(db: Probe, scope: TransactionScope.Tenant, record: AuditRecord) {
        val checkpoint = AuditCheckpoint(
            scope.tenantId, 1, record.event.draft.auditId, record.event.eventHash, record.event.previousHash,
            COMMITTED, "test-key", AuditGap(1, 2, OCCURRED, COMMITTED), "c2lnbmF0dXJl",
        )
        db.unit.execute(scope) { db.chain.saveCheckpoint(it, scope, checkpoint) }
        assertEquals(listOf(checkpoint), db.unit.execute(scope) { db.chain.checkpoints(it, scope) })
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
            "SELECT COALESCE(ids_are_json, FALSE) FROM blf_audit WHERE tenant_id = '${scope.tenantId.value}' ORDER BY sequence",
        ).map { it as Boolean }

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

    private class Abort : RuntimeException()

    private companion object {
        const val INSTALLATION = "contract-installation"
        val OCCURRED: Instant = Instant.parse("2026-12-03T10:00:00.123456789Z")
        val COMMITTED: Instant = Instant.parse("2026-12-03T10:00:01.789123999Z")
    }
}
