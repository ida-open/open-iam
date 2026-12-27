package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.referenzanwendung.komposition.AuditVerificationComposition
import java.nio.file.Path
import java.sql.Connection
import java.time.Duration
import kotlin.system.exitProcess

/** Ausgabe der Offline-Prüfung mit Geltungsräumen und Befundstellen. */
object AuditChainVerification {
    @JvmStatic
    fun main(args: Array<String>) {
        exitProcess(runFromEnvironment(System::getenv, { ToolConnection.open(JDBC_URL, it) }, ::println))
    }

    /** Bindet die Betreiberkonfiguration vor der Abfrage der Geltungsräume. */
    internal fun runFromEnvironment(
        readEnv: (String) -> String?,
        connect: (String) -> Connection,
        emit: (String) -> Unit,
    ): Int = try {
        val jdbcUrl = required(readEnv, JDBC_URL)
        val installationId = required(readEnv, "OPENIAM_AUDIT_VERIFY_INSTALLATION_ID")
        val keys = Path.of(required(readEnv, "OPENIAM_AUDIT_VERIFY_KEYS"))
        val interval = readEnv("OPENIAM_AUDIT_VERIFY_SIGNING_INTERVAL")?.let(Duration::parse)
            ?: StoredAuditVerifier.MAX_SIGNING_INTERVAL
        run({ connect(jdbcUrl) }, installationId, keys, interval, emit)
    } catch (_: Exception) {
        emit("{\"result\":\"NOT_EXECUTED\",\"scope\":\"run\"}")
        2
    }

    internal fun run(
        connections: () -> Connection,
        installationId: String,
        publicKeys: Path,
        signingInterval: Duration,
        print: (String) -> Unit,
    ): Int {
        val keys = AuditOperatorKeyFile.load(publicKeys)
        val composition = AuditVerificationComposition(connections, installationId, keys, signingInterval) { true }
        return evaluate(composition.tenantIds(), composition.verifier, keys, print)
    }

    /** Prüft die gelesenen Geltungsräume und bildet den fachlichen Status aus den Portberichten. */
    internal fun evaluate(
        tenants: List<TenantId>,
        verifier: AuditVerifier,
        keys: AuditOperatorKeyFile,
        print: (String) -> Unit,
    ): Int {
        val reports = tenants.map { tenantId ->
            val known = keys.lastKnownSequence(TransactionScope.Tenant(tenantId))
            try {
                verifier.verifyChain(tenantId, known)
            } catch (_: BlfException) {
                ChainVerification(tenantId, VerificationResult.NOT_EXECUTED)
            }
        } + verifyInstallation(verifier, keys)
        reports.forEach { print(reportLine(it)) }
        return when {
            reports.any { report -> report.findings.any { it.severity == FindingSeverity.MANIPULATION } } -> 1
            reports.any { it.result == VerificationResult.NOT_EXECUTED } -> 2
            else -> 0
        }
    }

    private fun verifyInstallation(
        verifier: AuditVerifier, keys: AuditOperatorKeyFile,
    ): ChainVerification = try {
        verifier.verifyInstallationChain(keys.lastKnownSequence(TransactionScope.Installation))
    } catch (_: BlfException) {
        ChainVerification(null, VerificationResult.NOT_EXECUTED)
    }

    private fun reportLine(report: ChainVerification): String = CanonicalJson.write(buildMap<String, Any> {
        put("scope", if (report.tenantId == null) "installation" else "tenant")
        report.tenantId?.let { put("tenantId", it.value) }
        put("result", report.result.name)
        report.checkedFromAuditId?.let { put("checkedFromAuditId", it.toString()) }
        report.checkedToAuditId?.let { put("checkedToAuditId", it.toString()) }
        report.unprotectedFromAuditId?.let { put("unprotectedFromAuditId", it.toString()) }
        put("findings", report.findings.map { finding ->
            buildMap<String, Any> {
                put("code", finding.code.name)
                put("severity", finding.severity.name)
                finding.tenantId?.let { put("tenantId", it.value) }
                finding.auditId?.let { put("auditId", it.toString()) }
                finding.sequence?.let { put("sequence", it) }
                finding.windowFrom?.let { put("windowFrom", it.toString()) }
                finding.windowTo?.let { put("windowTo", it.toString()) }
            }
        })
    })

    private fun required(readEnv: (String) -> String?, name: String): String =
        checkNotNull(readEnv(name)).also { require(it.isNotBlank()) }

    private const val JDBC_URL = "OPENIAM_AUDIT_VERIFY_JDBC_URL"
}
