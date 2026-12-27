package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.testing.AuditVerifierContract
import io.github.pt9912.openiam.blf.testing.AuditVerifierSubject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.Base64
import java.util.concurrent.TimeUnit

/** Der Betreiber-Port liest echte PostgreSQL-Zeilen und prüft öffentlich verifizierbare Signaturen. */
class AuditVerifierDurchstichTest {
    @TempDir
    lateinit var work: Path

    /**
     * @spec SPEC-482 Nr. 9 die Port-Vertragsfälle
     * @spec SPEC-222 Nr. 4 i) Kette ohne Mandantensatz
     */
    @Test
    fun `die produktive Prüfung erfüllt die Fahrszenarien gegen PostgreSQL`() {
        val db = derived("audit_verify_contract")
        val report = AuditVerifierContract.run("postgres-audit-verifier") {
            db.clear()
            AuditVerifierSubject(db.verifier(), db)
        }
        assertEquals(setOf("AVR-SC-01", "AVR-SC-02", "AVR-SC-03", "AVR-SC-04"), report.cases.map { it.fixtureId }.toSet())
        report.assertPassed()
    }

    /**
     * @spec SPEC-482 Nr. 2 Prüfoperation des Betreibers
     * @spec SPEC-222 Nr. 4 Prüfung des Kettenkopfs
     */
    @Test
    fun `Operator-JVM meldet 0 1 und 2 über PostgreSQL und reale konfigurierbare Prüf-Schlüssel`() {
        val db = derived("audit_verify_operator")
        db.tenant(tenant, TenantState.ACTIVE)
        val other = TenantId("audit-other")
        db.tenant(other, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        val checkpoint = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(1))
        val keyFile = work.resolve("operator-keys.tsv")
        val emptyScopes = "scope\tINSTALLATION\t-\t-\nscope\tTENANT\t${other.value}\t-\n"
        val tenantConfig = "scope\tTENANT\t${tenant.value}\t${checkpoint.sequence}\n"
        Files.writeString(keyFile, emptyScopes + tenantConfig + keyLine(db.keys.keys(scope).single()))
        val healthy = operator(db, keyFile)
        assertEquals(0, healthy.first, healthy.second)
        assertTrue(healthy.second.contains("\"scope\":\"installation\""))
        assertTrue(healthy.second.contains("\"tenantId\":\"audit-other\""))
        val shared = db.keys.keys(scope).single().copy(tenantId = other)
        val unpadded = keyLine(shared).split('\t').mapIndexed { index, field ->
            if (index == 5) field.trimEnd('=') else field
        }.joinToString("\t")
        Files.writeString(keyFile, emptyScopes + tenantConfig + keyLine(db.keys.keys(scope).single()) + unpadded)
        val duplicate = operator(db, keyFile)
        assertEquals(2, duplicate.first, duplicate.second)
        assertFalse(duplicate.second.contains("\"result\":\"OK\""))
        Files.writeString(keyFile, emptyScopes)
        val unavailable = operator(db, keyFile)
        assertEquals(2, unavailable.first, unavailable.second)
        assertTrue(unavailable.second.lineSequence().any {
            it.contains("\"tenantId\":\"audit-records\"") && it.contains("\"result\":\"NOT_EXECUTED\"")
        })
        val newestExpected = checkpoint.sequence + 1
        val newerScope = "scope\tTENANT\t${tenant.value}\t$newestExpected\n"
        Files.writeString(keyFile, emptyScopes + newerScope + keyLine(db.keys.keys(scope).single()))
        db.execute(
            "UPDATE blf_audit SET payload = '[\"synthetic-malformed-payload\"]' " +
                "WHERE tenant_id = 'audit-records' AND sequence = 1",
        )
        val damaged = operator(db, keyFile)
        assertEquals(1, damaged.first, damaged.second)
        assertTrue(damaged.second.contains(
            "\"code\":\"CHECKPOINT_NEWEST_MISSING\",\"sequence\":$newestExpected,\"severity\":\"MANIPULATION\"",
        ))
        val findings = damaged.second.lineSequence().filter { it.contains("HASH_MISMATCH") }.toList()
        assertEquals(1, findings.size)
        assertTrue(findings.single().contains("\"tenantId\":\"audit-records\""))
        assertFalse(damaged.second.contains("synthetic-canary"))
        assertFalse(damaged.second.contains("synthetic-malformed-payload"))

        db.execute("ALTER TABLE blf_audit RENAME TO blf_audit_unreadable")
        val sqlFailure = operator(db, keyFile)
        assertEquals(2, sqlFailure.first, sqlFailure.second)
        assertTrue(sqlFailure.second.lineSequence().any {
            it.contains("\"tenantId\":\"audit-records\"") && it.contains("\"result\":\"NOT_EXECUTED\"")
        })
        assertFalse(sqlFailure.second.contains("HASH_MISMATCH"))
    }

    /** @spec SPEC-222 Nr. 4 f) Prüfpunktverspätung */
    @Test
    fun `Operator-JVM meldet allein die Prüfpunktverspätung mit Fenster und Exit 0`() {
        val db = derived("audit_verify_operator_notice")
        db.tenant(tenant, TenantState.ACTIVE)
        db.append(db.draft(scope, 1), auditVerifyTime)
        val first = db.appendCheckpoint(scope, auditVerifyTime.plusSeconds(5))
        val next = db.appendCheckpoint(scope, first.signedAt.plus(Duration.ofHours(24)).plusNanos(1))
        val keyFile = work.resolve("operator-notice-keys.tsv")
        val scopes = "scope\tINSTALLATION\t-\t-\nscope\tTENANT\t${tenant.value}\t${next.sequence}\n"
        Files.writeString(keyFile, scopes + keyLine(db.keys.keys(scope).single()))

        val (exit, output) = operator(db, keyFile)
        assertEquals(0, exit, output)
        val reports = output.lineSequence().filter { it.isNotBlank() }.map { JsonReader.read(it) as Map<*, *> }.toList()
        assertEquals(listOf("tenant", "installation"), reports.map { it["scope"] })
        val (tenantReport, installationReport) = reports
        assertEquals(tenant.value, tenantReport["tenantId"])
        assertEquals("FINDINGS", tenantReport["result"])
        assertEquals(listOf(mapOf(
            "auditId" to next.headAuditId.toString(),
            "code" to "CHECKPOINT_OVERDUE",
            "sequence" to next.sequence,
            "severity" to "NOTICE",
            "windowFrom" to first.signedAt.toString(),
            "windowTo" to next.signedAt.toString(),
        )), tenantReport["findings"])
        assertEquals("OK", installationReport["result"])
        assertEquals(emptyList<Any>(), installationReport["findings"])
    }

    /**
     * @spec SPEC-222 Nr. 4 a), b) (2) und e) · das eingefügte Glied erzeugt einen Befund an seiner Audit-Kennung
     */
    @Test
    fun `der Betreiber sieht den Kettenbruch am fremden Ereignis mit Exit 1`() {
        val db = derived("audit_verify_foreign")
        val installation = TransactionScope.Installation
        db.append(db.draft(installation, 1), auditVerifyTime)
        val checkpoint = db.appendCheckpoint(installation, auditVerifyTime.plusSeconds(1))
        val head = db.chain(installation).last().event
        val inserted = db.draft(installation, 3, auditVerifyTime.plusSeconds(2))
        db.append(inserted, inserted.occurredAt)
        db.execute(
            "UPDATE blf_installation_audit_event SET installation_id = 'foreign-canary' " +
                "WHERE audit_id = '${inserted.auditId}'",
        )
        db.execute(
            "UPDATE blf_installation_audit_head SET sequence = 2, audit_id = '${head.draft.auditId}', " +
                "event_hash = '${head.eventHash}'",
        )
        val file = work.resolve("foreign-keys.tsv")
        val config = "scope\tINSTALLATION\t-\t${checkpoint.sequence}\n"
        Files.writeString(file, config + keyLine(db.keys.keys(installation).single()))

        val (exit, output) = operator(db, file)

        assertEquals(1, exit, output)
        val line = output.lineSequence().single { it.contains("\"scope\":\"installation\"") }
        val report = JsonReader.read(line) as Map<*, *>
        val findings = report["findings"] as List<*>
        assertTrue(findings.filterIsInstance<Map<*, *>>().any {
            it["code"] == "CHAIN_BROKEN" && it["auditId"] == inserted.auditId.toString()
        }, output)
        assertFalse(output.contains("foreign-canary"))
    }

    /** @spec SPEC-482 Nr. 1 SEC-13 (l) Die Ausgabe verdeckt eine formwidrige Kennung samt Datenbanktext. */
    @Test
    fun `Installationsbefunde nennen nur gültige Kennungen und beschädigte Mandantensätze ergeben Exit 2`() {
        val db = derived("audit_verify_missing")
        db.tenant(tenant, TenantState.DELETED)
        db.append(db.draft(scope, 9), auditVerifyTime)
        val keyFile = work.resolve("missing-keys.tsv")
        val scopes = "scope\tINSTALLATION\t-\t-\nscope\tTENANT\t${tenant.value}\t-\n"
        Files.writeString(keyFile, scopes + keyLine(db.keys.keys(scope).single()))
        for ((index, id) in listOf("missing-A", "missing-b", "damaged").withIndex()) {
            val owner = TransactionScope.Tenant(TenantId(id))
            db.append(db.draft(owner, index + 1L), auditVerifyTime)
        }
        db.execute("UPDATE blf_audit SET tenant_id = 'invalid text' WHERE tenant_id = 'damaged'")
        db.execute("DELETE FROM blf_audit_head WHERE tenant_id = 'damaged'")
        val (exit, output) = operator(db, keyFile)
        assertEquals(1, exit, output)
        assertEquals(3, Regex("TENANT_RECORD_MISSING").findAll(output).count())
        assertTrue(output.contains("\"tenantId\":\"missing-A\""))
        assertTrue(output.contains("\"tenantId\":\"missing-b\""))
        assertFalse(output.contains("invalid text"))

        db.execute("UPDATE blf_tenant SET tenant_id = 'invalid text'")
        val failed = operator(db, keyFile)
        assertEquals(2, failed.first)
        assertFalse(failed.second.contains("invalid text"))
        db.execute("UPDATE blf_tenant SET tenant_id = 'audit-records', state = 'corrupt-state'")
        val damagedState = operator(db, keyFile)
        assertEquals(2, damagedState.first)
        assertFalse(damagedState.second.contains("corrupt-state"))
        assertEquals(VerificationResult.NOT_EXECUTED, db.verifier().verifyInstallationChain(null).result)
    }

    /** @spec SPEC-222 Nr. 4 i) Neue Kette und Mandantensatz werden beim nächsten Lesestand gemeinsam sichtbar. */
    @Test
    fun `ein neuer Mandant mit Ereignis zwischen beiden Abfragen bleibt ohne Befund`() {
        val db = derived("audit_verify_snapshot")
        val old = TenantId("snapshot-old")
        db.tenant(old, TenantState.ACTIVE)
        db.append(db.draft(TransactionScope.Tenant(old), 2), auditVerifyTime)
        val registered = PostgresTenantRegistry()
        val concurrent = object : TenantRegistry by registered {
            override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
                db.execute("DELETE FROM blf_tenant WHERE tenant_id = 'snapshot-old'")
                val current = registered.list(tx, state)
                db.unit.execute(scope) { writer ->
                    registered.insert(writer, Tenant(tenant, TenantState.ACTIVE, 1, auditVerifyTime))
                    val log = PostgresAuditLog(AUDIT_VERIFY_INSTALLATION)
                    val audit = ChainedAuditWriter(log, AUDIT_VERIFY_INSTALLATION) { auditVerifyTime }
                    audit.append(writer, scope, listOf(db.draft(scope, 1)))
                }
                return current
            }
        }
        val report = db.verifier(concurrent).verifyInstallationChain(null)
        assertEquals(VerificationResult.OK, report.result)
        val ids = db.unit.execute(TransactionScope.Installation) { db.storage.chainTenantIds(it) }
        assertEquals(listOf(tenant.value, old.value), ids)
        assertEquals(VerificationResult.FINDINGS, db.verifier().verifyInstallationChain(null).result)
    }

    private fun keyLine(key: io.github.pt9912.openiam.blf.api.AuditSigningKey): String =
        listOf(
            "key", if (key.tenantId == null) "INSTALLATION" else "TENANT", key.tenantId?.value ?: "-",
            key.keyId, key.algorithm.name,
            Base64.getEncoder().encodeToString(key.publicKey.encoded), key.validFrom.toString(), "-", "-", "-",
        ).joinToString("\t", postfix = "\n")

    private fun operator(db: AuditVerifierPostgresFixture, file: Path): Pair<Int, String> {
        val javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val classpath = checkNotNull(System.getProperty("openiam.audit.verify.classpath"))
        val output = Files.createTempFile(work, "operator", ".log")
        val process = ProcessBuilder(
            javaBin, "-cp", classpath, "io.github.pt9912.openiam.referenzanwendung.AuditChainVerification",
        ).redirectErrorStream(true).redirectOutput(output.toFile()).apply {
            environment()["OPENIAM_AUDIT_VERIFY_JDBC_URL"] = db.url
            environment()["OPENIAM_AUDIT_VERIFY_INSTALLATION_ID"] = AUDIT_VERIFY_INSTALLATION
            environment()["OPENIAM_AUDIT_VERIFY_KEYS"] = file.toString()
            environment()["OPENIAM_AUDIT_VERIFY_SIGNING_INTERVAL"] = Duration.ofHours(24).toString()
        }.start()
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            error("Die Operator-JVM antwortet nicht")
        }
        return process.exitValue() to Files.readString(output)
    }

    private fun derived(database: String): AuditVerifierPostgresFixture {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        return AuditVerifierPostgresFixture(installDerivedSchema(database, schema, work))
    }

    private companion object {
        val tenant = TenantId("audit-records")
        val scope = TransactionScope.Tenant(tenant)
    }
}
