package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.security.MessageDigest
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Instant
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Feldgruppen über Append, Archivpräfix und Cursor mit festen JSON-Orakeln (SPEC-123, SPEC-441 Nr. 7) auf je einer
 * Kopie des DDL-Fixtures `grundschema`; die Glieder schreibt [Kettenglieder] über den Port.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuditSupplementIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val appended = Instant.parse("2026-07-08T09:10:13.123456789Z")
    private val expected = checkNotNull(javaClass.getResource("/audit/supplement-vectors.tsv")).readText()
        .lineSequence().filter { it.isNotEmpty() }.associate { line ->
            val (name, canonical, stored) = line.split('\t', limit = 3)
            name to Fields(rawFields(canonical), rawFields(stored))
        }

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    /**
     * @spec SPEC-123 Manipulationserkennung a) (1) · vollständige kanonische Audit-Ergänzungen
     * @spec SPEC-441 Nr. 7 · unveränderte Felder über Append, Lesen und Archiv
     */
    @Test
    fun `alle Ergänzungen behalten Bytes und exakte Fachwerte in beiden PostgreSQL-Ketten`() {
        val db = derived()
        val tenantVectors = AuditSupplementVectors.tenant()
        val installationVectors = AuditSupplementVectors.installation()
        assertEquals(expected.keys, (tenantVectors + installationVectors).map { it.name }.toSet())
        exerciseChain(db, TransactionScope.Tenant(SUPPLEMENT_TENANT), tenantVectors, SUPPLEMENT_TENANT.value)
        exerciseChain(db, TransactionScope.Installation, installationVectors, "installation:$SUPPLEMENT_INSTALLATION")
    }

    private fun exerciseChain(
        db: Probe,
        scope: TransactionScope,
        vectors: List<AuditSupplementVector>,
        rootText: String,
    ) {
        db.append(scope, vectors.map { it.draft })
        val records = db.records(scope)
        assertEquals(vectors.map { it.draft }, records.map { it.event.draft })
        assertEquals(vectors.map { payload(it) }, db.payloads(scope))
        var previous = hash(rootText)
        vectors.zip(records).forEach { (vector, record) ->
            val content = canonicalContent(vector, previous)
            val actual = CanonicalJson.write(AuditJson.eventContent(record.event.draft, previous))
            assertEquals(content, actual, vector.name)
            assertEquals(previous, record.event.previousHash, vector.name)
            assertEquals(hash(content), record.event.eventHash, vector.name)
            assertEquals(appended, record.appendedAt, vector.name)
            previous = record.event.eventHash
        }
        val lastArchived = records[records.lastIndex - 1].event.draft.auditId
        db.unit.execute(scope) { db.chain.archive(it, scope, lastArchived) }
        assertEquals(records.size.toLong() - 1, db.archiveBoundary(scope))
        assertEquals(records, db.records(scope))
        assertEquals(records.takeLast(1), db.unit.execute(scope) { db.chain.records(it, scope, lastArchived, 2) })
    }

    /** @spec SPEC-441 Nr. 7 · gewöhnliches Lesen unlesbarer Audit-Zeilen */
    @Test
    fun `fremde Kernschlüssel und fehlerhafte Ergänzungen machen die Audit-Zeile unlesbar`() {
        val db = derived()
        val tenant = TransactionScope.Tenant(SUPPLEMENT_TENANT)
        val installation = TransactionScope.Installation
        val evaluated = AuditSupplementVectors.tenant().first()
        val installed = AuditSupplementVectors.installation().first()
        db.append(tenant, listOf(evaluated.draft))
        db.append(installation, listOf(installed.draft))
        val tenantPayload = payload(evaluated)
        val decisionId = requireNotNull(evaluated.draft.decisionId).toString()
        checkFailures(db, tenant, listOf(
            tenantPayload.replace(decisionId, "fehlerhafter-pruefwert"),
            withField(tenantPayload, "tenantId", quote("other-tenant")),
            withField(tenantPayload, "previousHash", quote("wrong-hash")),
            withField(tenantPayload, "actor", "{}"),
            withField(tenantPayload, "unbekannt", "true"),
            withField(tenantPayload, "decisionId", "null"),
            withField(tenantPayload, "decisionId", quote(decisionId)),
            withField(tenantPayload, "evaluations", "[]"),
            tenantPayload.replace("\"matchedRuleIds\":[],", "\"matchedRuleIds\":[],\"matchedRuleIds\":[],"),
            tenantPayload.replace("\"matchedRuleIds\":[]", "\"matchedRuleIds\":2"),
            tenantPayload.replace("\"matchedRuleIds\":[],", ""),
        ), tenantPayload)
        val installedPayload = payload(installed)
        checkFailures(db, installation, listOf(
            withField(installedPayload, "sequence", "27"),
            withField(installedPayload, "installationId", quote("other-installation")),
            withField(installedPayload, "eventHash", quote("wrong-hash")),
            withField(installedPayload, "archiveChange", "null"),
            withField(installedPayload, "archiveChange", """{"justification":"decision-01"}"""),
        ), installedPayload)
        assertEquals(listOf(evaluated.draft), db.records(tenant).map { it.event.draft })
        assertEquals(listOf(installed.draft), db.records(installation).map { it.event.draft })
    }

    private fun checkFailures(db: Probe, scope: TransactionScope, invalid: List<String>, valid: String) {
        invalid.forEach { payload ->
            db.replacePayload(scope, payload)
            val error = assertThrows(TransactionFailed::class.java) { db.records(scope) }
            assertEquals(TransactionFailed.Kind.UNAVAILABLE, error.kind)
            assertEquals("UNAVAILABLE", error.message)
            val cause = assertInstanceOf(SQLException::class.java, error.cause)
            assertEquals("Die Audit-Zeile ist nicht lesbar", cause.message)
            assertNull(cause.cause)
            assertNull(cause.nextException)
        }
        db.replacePayload(scope, valid)
    }

    private fun withField(payload: String, key: String, value: String): String =
        "{${quote(key)}:$value," + payload.drop(1)

    private fun derived(): Probe = Probe(umgebung.datenbank(GRUNDSCHEMA, mandanten = false), appended)

    private fun payload(vector: AuditSupplementVector): String {
        val known = expected.getValue(vector.name).stored
        return objectText(if (vector.draft.tenantId == null) basePayload(vector.draft) + known else known)
    }

    private fun canonicalContent(vector: AuditSupplementVector, previous: String): String {
        val draft = vector.draft
        val scope = if (draft.tenantId == null) "installationId" to quote(requireNotNull(draft.installationId))
        else "tenantId" to quote(requireNotNull(draft.tenantId).value)
        val header = mapOf(
            scope, "auditId" to quote(draft.auditId.toString()), "action" to quote(draft.action),
            "occurredAt" to quote("2026-07-08T09:10:11.123Z"), "correlationId" to quote("supplement"),
            "outcome" to quote(draft.outcome), "previousHash" to quote(previous),
        )
        return objectText(header + basePayload(draft) + expected.getValue(vector.name).canonical)
    }

    private fun basePayload(draft: AuditEventDraft): Map<String, String> = buildMap {
        val actor = draft.actor
        put("actor", objectText(mapOf("issuer" to quote(actor.issuer), "principalId" to quote(actor.principalId))))
        val ref = draft.objectRef
        val fields = mutableMapOf("kind" to quote(ref.kind), "id" to quote(ref.id))
        ref.typeId?.let { fields["typeId"] = quote(it) }
        ref.version?.let { fields["version"] = it.toString() }
        put("objectRef", objectText(fields))
        draft.reasonCode?.let { put("reasonCode", quote(it)) }
    }

    private fun quote(value: String): String {
        require(value.none { it == '"' || it == '\\' || it < ' ' })
        return "\"$value\""
    }

    private fun objectText(fields: Map<String, String>): String = fields.toSortedMap().entries.joinToString(
        prefix = "{", postfix = "}", separator = ",",
    ) { (key, value) -> "${quote(key)}:$value" }

    private fun rawFields(line: String): Map<String, String> = if (line == "{}") emptyMap() else line.split('|')
        .associate { it.substringBefore(':').removeSurrounding("\"") to it.substringAfter(':') }

    private fun hash(text: String): String = HexFormat.of().formatHex(
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)),
    )

    private data class Fields(val canonical: Map<String, String>, val stored: Map<String, String>)

    private class Probe(private val url: String, appended: Instant) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
        val chain = PostgresAuditChainStore(SUPPLEMENT_INSTALLATION)
        private val writer = Kettenglieder(PostgresAuditLog(SUPPLEMENT_INSTALLATION), SUPPLEMENT_INSTALLATION) {
            appended
        }

        fun append(scope: TransactionScope, drafts: List<AuditEventDraft>) =
            unit.execute(scope) { writer.append(it, scope, drafts) }

        fun records(scope: TransactionScope): List<AuditRecord> =
            unit.execute(scope) { chain.records(it, scope, null, 100) }

        fun payloads(scope: TransactionScope): List<String> = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT payload FROM ${eventTable(scope)} ORDER BY sequence").use { rows ->
                    buildList { while (rows.next()) add(rows.getString(1)) }
                }
            }
        }

        fun replacePayload(scope: TransactionScope, payload: String) {
            DriverManager.getConnection(url).use { connection ->
                connection.prepareStatement("UPDATE ${eventTable(scope)} SET payload = ?").use { statement ->
                    statement.setString(1, payload)
                    assertEquals(1, statement.executeUpdate())
                }
            }
        }

        fun archiveBoundary(scope: TransactionScope): Long = DriverManager.getConnection(url).use { connection ->
            val table = if (scope is TransactionScope.Tenant) "blf_audit_head" else "blf_installation_audit_head"
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT archived_through FROM $table").use { rows ->
                    check(rows.next())
                    rows.getLong(1)
                }
            }
        }

        private fun eventTable(scope: TransactionScope) = if (scope is TransactionScope.Tenant) "blf_audit"
        else "blf_installation_audit_event"
    }
}
