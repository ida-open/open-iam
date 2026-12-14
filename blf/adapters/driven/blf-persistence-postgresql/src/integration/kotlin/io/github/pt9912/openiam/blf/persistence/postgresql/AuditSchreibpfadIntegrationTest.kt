package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Drift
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
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.security.MessageDigest
import java.sql.DriverManager
import java.sql.SQLException
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatterBuilder
import java.util.HexFormat
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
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
 * Audit-Schreibpfad auf einer Kopie des DDL-Fixtures `grundschema` und auf der Altform `audit-writer-legacy.sql`, die
 * die Altform `durchstich-audit.sql` additiv erweitert. Die Glieder schreibt [Kettenglieder] über den Port.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuditSchreibpfadIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    private val installation = "probe-installation"
    private val installationScope = TransactionScope.Installation
    private val tenant = TenantId("audit-writer-probe")
    private val tenantScope = TransactionScope.Tenant(tenant)
    private val occurred = Instant.parse("2026-12-03T10:00:00.123456Z")
    private val appended = Instant.parse("2026-12-03T10:00:01.789Z")
    private val stamp = DateTimeFormatterBuilder().appendInstant(3).toFormatter()

    /**
     * @spec SPEC-441 Nr. 2 b), d) und Nr. 7 · Ereignis, Kopf und Rollback
     * @spec SPEC-352 Nr. 1 · Bindung und Wurzel der Installationskette
     */
    @Test
    fun `beide Audit-Ketten binden ihre Wurzel, schreiben Rohwerte und rollen Ereignis samt Kopf zurück`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val log = PostgresAuditLog(installation)
        val writer = Kettenglieder(log, installation) { appended }

        assertInvalidAuditRollsBack(db, writer)
        assertThrows(Abort::class.java) {
            db.unit.execute(installationScope) { tx ->
                writer.append(tx, tenantScope, listOf(policy(2)))
                writer.append(tx, installationScope, listOf(policy(1, install = true)))
                throw Abort()
            }
        }
        assertEquals(emptyList<Any>(), db.rows("SELECT * FROM blf_installation_audit_head"))
        assertEquals(emptyList<Any>(), db.rows("SELECT * FROM blf_installation_audit_event"))
        assertEquals(emptyList<Any>(), db.rows("SELECT * FROM blf_audit_head"))
        assertEquals(emptyList<Any>(), db.rows("SELECT * FROM blf_audit"))

        db.unit.execute(tenantScope) { writer.append(it, tenantScope, listOf(drift())) }
        db.unit.execute(installationScope) { tx ->
            writer.append(tx, tenantScope, listOf(governance(), policy(2)))
            writer.append(tx, installationScope, listOf(policy(3, install = true)))
        }
        db.unit.execute(installationScope) {
            writer.append(it, installationScope, listOf(policy(4, install = true)))
        }
        assertRawFields(db)
        assertAuditTypes(db)
        assertInstalledNul(db)
        assertChain(db.rows("SELECT * FROM blf_audit ORDER BY sequence"), sha(tenant.value), installed = false)
        val installed = db.rows("SELECT * FROM blf_installation_audit_event ORDER BY sequence")
        assertChain(installed, sha("installation:$installation"), installed = true)
        val heads = assertHeads(db)
        assertMismatchedInstallation(db, log)

        assertThrows(Abort::class.java) {
            db.unit.execute(installationScope) { tx ->
                writer.append(tx, tenantScope, listOf(policy(5)))
                writer.append(tx, installationScope, listOf(policy(6, install = true)))
                throw Abort()
            }
        }
        assertEquals(heads, assertHeads(db))
        assertEquals(installed, db.rows("SELECT * FROM blf_installation_audit_event ORDER BY sequence"))
        assertEquals(3, db.rows("SELECT * FROM blf_audit").size)

        db.execute("UPDATE blf_installation_audit_event SET correlation_id = 'changed' WHERE sequence = 2")
        val changed = db.rows("SELECT * FROM blf_installation_audit_event WHERE sequence = 2").single()
        assertNotEquals(changed["event_hash"], rawHash(changed, installed = true))
    }

    /** @spec SPEC-441 Nr. 7 · konkurrierender Installationsappend am gesperrten Kettenkopf */
    @Test
    fun `der konkurrierende Installationsappend wartet am SELECT des vorhandenen Kopfs`() {
        val db = Database(umgebung.datenbank(GRUNDSCHEMA, mandanten = false))
        val log = PostgresAuditLog(installation)
        val writer = Kettenglieder(log, installation) { appended }

        db.unit.execute(installationScope) { writer.append(it, installationScope, listOf(policy(11, install = true))) }
        val holder = db.connectionAs("audit-holder")
        val waiter = db.connectionAs("audit-waiter")
        val lockedHead = CompletableFuture<UUID?>()
        val release = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val writing = threads.submit<AuditRecord> {
                holder.execute(installationScope) { tx ->
                    log.append(tx, installationScope) { head ->
                        lockedHead.complete(head.auditId)
                        check(release.await(10, TimeUnit.SECONDS)) {
                            "Der Beobachter gab den ersten Schreiber nicht frei"
                        }
                        val previousHash = requireNotNull(head.eventHash)
                        val draft = policy(12, install = true)
                        val hash = Kettenglieder.hash(draft, previousHash)
                        AuditRecord(AuditEvent(draft, previousHash, hash), appended)
                    }
                }
            }
            val waiting = try {
                assertEquals(policy(11, install = true).auditId, lockedHead.get(5, TimeUnit.SECONDS))
                threads.submit {
                    waiter.execute(installationScope) {
                        writer.append(it, installationScope, listOf(policy(13, install = true)))
                    }
                }.also(db::awaitAuditHeadSelect)
            } finally {
                release.countDown()
            }
            val written = writing.get(5, TimeUnit.SECONDS)
            waiting.get(5, TimeUnit.SECONDS)
            val rows = db.rows("SELECT * FROM blf_installation_audit_event ORDER BY sequence")
            assertEquals(listOf(11L, 12L, 13L).map { UUID(0, it).toString() }, rows.map { it["audit_id"] })
            assertEquals(written.event.eventHash, rows.last()["previous_hash"])
            assertChain(rows, sha("installation:$installation"), installed = true)
        }
    }

    /** @spec SPEC-441 Nr. 7 · Fortschreiben des vorhandenen Kettenkopfes */
    @Test
    fun `ein Altstand in der Referenztabelle wird ohne Neusiegelung fortgeschrieben`() {
        val db = Database(umgebung.leereDatenbank())
        val legacy = TenantId("audit-writer-old")
        val scope = TransactionScope.Tenant(legacy)
        val root = "635b4cc696dc1aa2c1dfe018429d8893e7845f0f87866cb72ba5a1d765cfb3fd"
        val legacyId = UUID(0, 7)
        // Fester JCS-Vektor für die Altzeile, unabhängig aus den unten eingesetzten ASCII-Feldern kanonisiert.
        val legacyHash = "eaa27b33084e91929b46bc1c9e98b389262543c867312268a28f7888687be481"
        val added = setOf("policy_change", "payload", "ids_are_json", "occurred_at_submillis", "appended_at_submicro")
        val legacyDdl = PersistenzTestumgebung.altform("audit-writer-legacy.sql")
        db.execute(legacyDdl)
        val oldColumns = db.auditColumns()
        assertTrue(oldColumns.containsAll(listOf("governance", "drift", "rule_package_id", "rule_package_version")))
        assertTrue(oldColumns.intersect(added).isEmpty())
        db.execute(
            "INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action, " +
                "object_kind, object_id, occurred_at, correlation_id, outcome, previous_hash, event_hash, " +
                "appended_at) " +
                "VALUES ('${legacy.value}', 1, '$legacyId', 'old', 'p', 'OBJECT_CREATE', 'OBJECT', 'o', " +
                "'2026-12-03T10:00:00.123Z', 'old', 'EXECUTED', '$root', '$legacyHash', '$appended')",
        )
        db.execute(
            "INSERT INTO blf_audit_head (tenant_id, sequence, audit_id, event_hash) " +
                "VALUES ('${legacy.value}', 1, '$legacyId', '$legacyHash')",
        )
        db.execute(PersistenzTestumgebung.altform("durchstich-audit.sql"))
        assertEquals(oldColumns + added, db.auditColumns())
        val oldQuery = "SELECT * FROM blf_audit WHERE tenant_id = '${legacy.value}' ORDER BY sequence"
        val original = db.rows(oldQuery).single()
        assertEquals(legacyHash, rawHash(original, installed = false))
        val writer = Kettenglieder(PostgresAuditLog()) { appended }
        db.unit.execute(scope) {
            writer.append(it, scope, listOf(policy(8).copy(tenantId = legacy)))
        }
        val rows = db.rows(oldQuery)
        assertEquals(original, rows.first())
        assertChain(rows, root, installed = false)
        assertEquals("2026-12-03T10:00:00.123Z", rows.last()["occurred_at"])
        assertEquals(legacyHash, rows.last()["previous_hash"])

        val both = Kettenglieder(PostgresAuditLog(installation), installation) { appended }
        db.unit.execute(installationScope) { tx ->
            both.append(tx, scope, listOf(governance().copy(tenantId = legacy)))
            both.append(tx, installationScope, listOf(policy(3, install = true)))
        }
        val governanceRow = db.rows(oldQuery).last()
        assertGovernanceNul(governanceRow)
        assertEquals(rawHash(governanceRow, installed = false), governanceRow["event_hash"])
        assertAuditTypes(db)
        assertInstalledNul(db)

        val former = db.rows("SELECT '{\"transition\":\"CHANGE\",\"stage\":7}'::jsonb AS governance").single()
        assertEquals(mapOf("stage" to 7L, "transition" to "CHANGE"), json(former["governance"]))
    }

    private fun assertInvalidAuditRollsBack(db: Database, writer: Kettenglieder) {
        val valid = policy(2)
        val invalid = policy(14).copy(objectRef = valid.objectRef.copy(version = 9_007_199_254_740_992L))
        assertThrows(IllegalArgumentException::class.java) {
            db.unit.execute(installationScope) { tx ->
                PostgresCounterStore().lock(tx, tenant, CounterKey.Package("effect"), CounterMode.ADVANCE, null)
                writer.append(tx, tenantScope, listOf(valid, invalid))
            }
        }
        assertEquals(emptyList<Any>(), db.rows("SELECT package_id FROM blf_package_counter"))
        assertEquals(emptyList<Any>(), db.rows("SELECT * FROM blf_audit"))
        assertEquals(emptyList<Any>(), db.rows("SELECT * FROM blf_audit_head"))
    }

    private fun assertMismatchedInstallation(db: Database, log: PostgresAuditLog) {
        val invalid = PostgresAuditLog("other-installation")
        val mismatch = assertThrows(BlfException::class.java) {
            db.unit.execute(installationScope) {
                invalid.append(it, installationScope) { error("seal wurde aufgerufen") }
            }
        }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, mismatch.code)
        val wrongScope = object : Transaction {
            override val scope: TransactionScope = tenantScope
        }
        assertThrows(ScopeViolation::class.java) {
            log.append(wrongScope, installationScope) { error("seal wurde aufgerufen") }
        }
        assertThrows(ScopeViolation::class.java) {
            log.append(wrongScope, TransactionScope.Tenant(TenantId("foreign"))) { error("seal wurde aufgerufen") }
        }
        for ((key, state) in listOf("FALSE" to "23514", "TRUE" to "23505")) {
            assertEquals(state, assertThrows(SQLException::class.java) {
                db.execute(
                    "INSERT INTO blf_installation_audit_head (singleton, installation_id, root_hash, sequence) " +
                        "VALUES ($key, 'other-installation', 'different-root', 0)",
                )
            }.sqlState)
        }
    }

    private fun assertHeads(db: Database): List<Map<String, String?>> {
        val tenantHead = db.rows("SELECT * FROM blf_audit_head").single()
        assertEquals("3", tenantHead["sequence"])
        assertEquals(policy(2).auditId.toString(), tenantHead["audit_id"])
        assertEquals(db.rows("SELECT event_hash FROM blf_audit WHERE sequence = 3").single()["event_hash"],
            tenantHead["event_hash"])
        val installationHead = db.rows("SELECT * FROM blf_installation_audit_head").single()
        assertEquals(installation, installationHead["installation_id"])
        assertEquals(sha("installation:$installation"), installationHead["root_hash"])
        assertEquals("2", installationHead["sequence"])
        assertEquals(policy(4, install = true).auditId.toString(), installationHead["audit_id"])
        val installationHash = db.rows("SELECT event_hash FROM blf_installation_audit_event WHERE sequence = 2")
            .single()["event_hash"]
        assertEquals(installationHash, installationHead["event_hash"])
        return listOf(tenantHead, installationHead)
    }

    private fun assertRawFields(db: Database) {
        val rows = db.rows("SELECT * FROM blf_audit ORDER BY sequence")
        assertEquals(listOf("DRIFT_REPORTED", "ROLE_CHANGE", "SECURITY_POLICY_RELAXED"), rows.map { it["action"] })
        assertEquals("rejection-code", rows[0]["reason_code"])
        assertEquals("rule-package", rows[0]["rule_package_id"])
        assertEquals("1.0", rows[0]["rule_package_version"])
        assertEquals(mapOf("targetId" to "test-target", "finding" to "COUNT", "count" to 2L), json(rows[0]["drift"]))
        assertGovernanceNul(rows[1])
        assertEquals(mapOf(
            "parameter" to "TOKEN_RSA_MIN_BITS", "scope" to "issuer:test", "previousValue" to 3000L,
            "newValue" to 3072L, "justification" to "decision-test",
        ), json(rows[2]["policy_change"]))
        assertTrue(rows.all { it["payload"] == "{}" })
        val installationPayload = json(db.rows("SELECT payload FROM blf_installation_audit_event WHERE sequence = 1")
            .single()["payload"]) as Map<*, *>
        assertEquals(json(rows[2]["policy_change"]), installationPayload["policyChange"])
        assertFalse("correlationId" in installationPayload)
    }

    private fun assertAuditTypes(db: Database) {
        for (fields in listOf(
            "blf_audit" to setOf("governance", "drift", "policy_change", "payload"),
            "blf_installation_audit_event" to setOf("payload"),
        )) {
            val types = db.rows(
                "SELECT column_name, data_type FROM information_schema.columns WHERE table_name = '${fields.first}'",
            ).filter { it["column_name"] in fields.second }
            val actual = types.associate { it["column_name"] to it["data_type"] }
            assertEquals(fields.second.associateWith { "text" }, actual)
        }
    }

    private fun assertGovernanceNul(row: Map<String, String?>) {
        val expected = mapOf("transition" to "CHANGE", "before" to mapOf("permissions" to listOf("entry\n=\u0000")))
        assertEquals(expected, json(row["governance"]))
        assertTrue(requireNotNull(row["governance"]).contains("\\u0000"))
    }

    private fun assertInstalledNul(db: Database) {
        val row = db.rows("SELECT * FROM blf_installation_audit_event WHERE sequence = 1").single()
        val payload = json(row["payload"]) as Map<*, *>
        assertEquals(mapOf("id" to "probe\u0000", "kind" to "SECURITY_POLICY", "version" to 1L), payload["objectRef"])
        assertTrue(requireNotNull(row["payload"]).contains("\\u0000"))
        // Derselbe extern berechnete Vektor gilt für das abgeleitete und das additive Referenzschema.
        val expected = "51c8d27c27d9798ced366693e62c616e1814cd7328ec9874b5b2bf795fae66b0"
        assertEquals(expected, rawHash(row, installed = true))
        assertEquals(expected, row["event_hash"])
    }

    private fun assertChain(rows: List<Map<String, String?>>, root: String, installed: Boolean) {
        var previous = root
        rows.forEachIndexed { index, row ->
            assertEquals((index + 1).toString(), row["sequence"])
            assertEquals(previous, row["previous_hash"])
            assertEquals("2026-12-03T10:00:00.123Z", occurrence(requireNotNull(row["occurred_at"])))
            assertEquals("2026-12-03T10:00:01.789Z", occurrence(requireNotNull(row["appended_at"])))
            assertEquals(rawHash(row, installed), row["event_hash"])
            previous = requireNotNull(row["event_hash"])
        }
    }

    /** Die Spalten sind die Quelle der Hash-Prüfung; das ergänzende JSON kopiert keine davon. */
    private fun rawHash(row: Map<String, String?>, installed: Boolean): String {
        fun value(column: String) = requireNotNull(row[column])
        val content = mutableMapOf<String, Any?>(
            "auditId" to value("audit_id"), "action" to value("action"), "correlationId" to value("correlation_id"),
            "occurredAt" to occurrence(value("occurred_at")), "outcome" to value("outcome"),
            "previousHash" to value("previous_hash"),
        )
        if (installed) {
            content["installationId"] = value("installation_id")
            val payload = json(row["payload"]) as Map<*, *>
            assertFalse(payload.keys.any { it in content.keys })
            payload.forEach { (key, field) -> content[key as String] = field }
        } else {
            content["tenantId"] = value("tenant_id")
            content["actor"] = mapOf("issuer" to value("actor_issuer"), "principalId" to value("actor_principal_id"))
            content["objectRef"] = mapOf(
                "kind" to value("object_kind"), "id" to value("object_id"), "typeId" to row["object_type_id"],
                "version" to row["object_version"]?.toLong(),
            ).filterValues { it != null }
            for ((key, column) in listOf("reasonCode" to "reason_code", "rulePackageId" to "rule_package_id",
                "rulePackageVersion" to "rule_package_version")) row[column]?.let { content[key] = it }
            val groups = listOf("governance" to "governance", "drift" to "drift", "policyChange" to "policy_change")
            for ((key, column) in groups) {
                json(row[column])?.let { content[key] = it }
            }
        }
        return sha(canonicalFixture(content))
    }

    /** Unabhängiger JCS-Ausdruck für die ASCII-Schlüssel, Texte, Wahrheitswerte und Ganzzahlen dieser Prüfdaten. */
    private fun canonicalFixture(value: Any?): String = when (value) {
        is String -> fixtureString(value)
        is Long, is Int, is Boolean -> value.toString()
        is List<*> -> value.joinToString(",", "[", "]", transform = ::canonicalFixture)
        is Map<*, *> -> value.entries.sortedBy { it.key as String }.joinToString(",", "{", "}") { (key, item) ->
            fixtureString(key as String) + ":" + canonicalFixture(item)
        }
        else -> error("Der JCS-Prüfwert ist außerhalb der Prüfdaten")
    }

    private fun fixtureString(value: String): String {
        check(value.all { it in ' '..'~' || it == '\n' || it == '\u0000' }) { "Text außerhalb der ASCII-Prüfdaten" }
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
            .replace("\u0000", "\\u0000")
        return "\"" + escaped + "\""
    }

    private fun occurrence(value: String): String {
        val iso = if (" " in value) value.replace(" ", "T") + if (value.endsWith("+00")) ":00" else "" else value
        return stamp.format(OffsetDateTime.parse(iso).toInstant())
    }

    private fun json(raw: String?): Any? = raw?.let { JsonReader.read(it) }

    private fun sha(value: String): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.encodeToByteArray()))

    private fun drift() = draft(9, "DRIFT_REPORTED").copy(
        reasonCode = "rejection-code", rulePackageId = "rule-package", rulePackageVersion = "1.0",
        drift = Drift("test-target", "COUNT", count = 2),
    )

    private fun governance() = draft(10, "ROLE_CHANGE").copy(
        governance = Governance("CHANGE", before = mapOf("permissions" to listOf("entry\n=\u0000"))),
    )

    private fun policy(number: Long, install: Boolean = false) = draft(number, "SECURITY_POLICY_RELAXED", install)

    private fun draft(number: Long, action: String, install: Boolean = false) = AuditEventDraft(
        tenantId = tenant.takeUnless { install }, installationId = installation.takeIf { install },
        auditId = UUID(0, number), actor = Actor("system", "bootstrap"), action = action,
        objectRef = ObjectRef(
            if (action == "SECURITY_POLICY_RELAXED") "SECURITY_POLICY" else "OBJECT",
            null, if (install) "probe\u0000" else "probe", 1,
        ),
        occurredAt = occurred, correlationId = "audit-probe", outcome = "EXECUTED",
        policyChange = if (action == "SECURITY_POLICY_RELAXED") PolicyChange(
            PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "issuer:test", PolicyChangeValue.RsaMinBits(3000),
            PolicyChangeValue.RsaMinBits(3072), "decision-test",
        ) else null,
    )

    private class Database(private val url: String) {
        val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }

        fun connectionAs(name: String) = PostgresUnitOfWork {
            val properties = java.util.Properties().apply { setProperty("ApplicationName", name) }
            DriverManager.getConnection(url, properties)
        }

        fun auditColumns(): Set<String> = rows(
            "SELECT column_name FROM information_schema.columns " +
                "WHERE table_schema = 'public' AND table_name = 'blf_audit'",
        ).mapTo(mutableSetOf()) { requireNotNull(it["column_name"]) }

        fun awaitAuditHeadSelect(waiting: Future<*>) {
            val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
            val waitingQuery =
                "SELECT CASE WHEN EXISTS (SELECT 1 FROM pg_stat_activity waiter JOIN pg_stat_activity holder " +
                    "ON holder.pid = ANY(pg_blocking_pids(waiter.pid)) " +
                    "WHERE waiter.application_name = 'audit-waiter' " +
                    "AND holder.application_name = 'audit-holder' AND waiter.wait_event_type = 'Lock' " +
                    "AND waiter.query LIKE 'SELECT sequence,%blf_installation_audit_head%FOR UPDATE') " +
                    "THEN 'waiting' ELSE 'running' END AS state"
            do {
                if (rows(waitingQuery).single()["state"] == "waiting") return
                check(!waiting.isDone) { "Der zweite Append erreichte den vorhandenen Kettenkopf ohne SELECT-Sperre" }
                Thread.sleep(10)
            } while (System.nanoTime() < until)
            error("PostgreSQL meldet keinen wartenden SELECT auf dem Installationskopf")
        }

        fun execute(sql: String) {
            DriverManager.getConnection(url).use { connection -> connection.createStatement().use { it.execute(sql) } }
        }

        fun rows(sql: String): List<Map<String, String?>> = DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery(sql).use { rows ->
                    buildList {
                        while (rows.next()) add((1..rows.metaData.columnCount).associate {
                            rows.metaData.getColumnLabel(it) to rows.getString(it)
                        })
                    }
                }
            }
        }
    }

    private class Abort : RuntimeException()
}
