package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.testing.AuditVerifierContract
import io.github.pt9912.openiam.blf.testing.AuditVerifierSubject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.Base64
import java.util.concurrent.TimeUnit

/** Der Betreiber-Port liest echte PostgreSQL-Zeilen und prüft öffentlich verifizierbare Signaturen. */
class AuditVerifierDurchstichTest {
    @TempDir
    lateinit var work: Path

    /** @spec SPEC-482 Nr. 9 die drei Port-Vertragsfälle */
    @Test
    fun `die produktive Prüfung erfüllt die drei Fahrszenarien gegen PostgreSQL`() {
        val db = derived("audit_verify_contract")
        val report = AuditVerifierContract.run("postgres-audit-verifier") {
            db.clear()
            AuditVerifierSubject(db.verifier(), db)
        }
        assertEquals(setOf("AVR-SC-01", "AVR-SC-02", "AVR-SC-03"), report.cases.map { it.fixtureId }.toSet())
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

    private fun keyLine(key: io.github.pt9912.openiam.blf.api.AuditSigningKey): String =
        listOf(
            "key", "TENANT", checkNotNull(key.tenantId).value, key.keyId, key.algorithm.name,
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
