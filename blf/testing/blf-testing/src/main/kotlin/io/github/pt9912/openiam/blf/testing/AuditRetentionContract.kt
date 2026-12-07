package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditRetention
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RetentionFinding
import io.github.pt9912.openiam.blf.api.RetentionReport
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

/** Kontrollierte Aufbewahrungsfristen und Fehler des Signaturwegs (SPEC-123, SPEC-222). */
interface FixtureAuditRetention : AuditCheckpointFixture {
    fun retention(now: Instant, onlineMonths: Int, archiveMonths: Int?)

    fun setSigningAvailable(scope: TransactionScope, available: Boolean)
}

class AuditRetentionSubject(val port: AuditRetention, val fixture: FixtureAuditRetention)

/** Aufbewahrung und Prüfung nach Commit an den Betreiber-Eingängen (SPEC-482). */
object AuditRetentionContract {
    const val PORT_ID = "audit-retention"
    private const val ONLINE_MONTHS = 12
    private const val ARCHIVE_MONTHS = 24

    fun run(adapterId: String, factory: () -> AuditRetentionSubject): ContractReport = runCases(PORT_ID, adapterId,
        factory, listOf(ContractCase("ART-SC-01", ::archivesAndRemoves)
            .partial("Die typisierte Zusatznutzlast von AUDIT_RETENTION gehört zum Ereignisformat der Umsetzung."),
            ContractCase("ART-SC-02", ::signingUnavailable),
            ContractCase("ART-SC-03", ::scopes)
                .partial("Wirkung und vorhandene Felder; die Zusatznutzlast von AUDIT_CHAIN_REMOVED bleibt offen.")))

    private fun monthsAgo(months: Int) = auditTime.atOffset(ZoneOffset.UTC).minusMonths(months.toLong()).toInstant()

    private fun FixtureAuditRetention.start() {
        activeTenants()
        retention(auditTime, ONLINE_MONTHS, ARCHIVE_MONTHS)
    }

    private fun archivesAndRemoves(subject: AuditRetentionSubject) = with(subject) {
        fixture.start()
        val expired = fixture.append(auditDraft(1, auditA, monthsAgo(26)), monthsAgo(25), archived = true)
        val archived = fixture.append(auditDraft(2, auditA, monthsAgo(23)), monthsAgo(20), archived = true)
        // Dieser spätere Append trägt eine frühere Commit-Zeit und liegt hinter dem aufzubewahrenden Glied.
        val laterExpired = fixture.append(auditDraft(3, auditA, monthsAgo(26)), monthsAgo(25), archived = true)
        val toArchive = fixture.append(auditDraft(4, auditA, monthsAgo(30)), monthsAgo(13))
        val young = fixture.append(auditDraft(5, auditA, monthsAgo(29)), monthsAgo(3))
        val report = port.run(ContractTenants.A)
        val remaining = fixture.chain(auditA)
        val retained = listOf(archived, laterExpired, toArchive, young)
        oracle(report.archived == 1L && report.removed == 1L && report.finding == null &&
            fixture.archive(auditA) == retained.dropLast(1) && remaining.take(retained.size) == retained &&
            expired !in remaining) { "ein abgelaufenes Glied hinter einem nicht abgelaufenen bleibt erhalten" }
        val checkpointId = checkCheckpoint(remaining, retained.size, expired.event.eventHash)
        checkPostCommit(report, remaining, checkpointId)
    }

    private fun AuditRetentionSubject.checkCheckpoint(
        remaining: List<AuditRecord>, retainedCount: Int, expectedAnchor: String,
    ): UUID {
        val actions = remaining.drop(retainedCount).map { it.event.draft.action }
        oracle(actions.toSet() == setOf("AUDIT_RETENTION", "AUDIT_CHECKPOINT") && actions.size == 2) {
            "der Lauf und sein Prüfpunkt stehen je einmal in der Kette"
        }
        val checkpoint = fixture.checkpoints(auditA).singleOrNull()
        val checkpointIndex = remaining.indexOfFirst { it.event.draft.action == "AUDIT_CHECKPOINT" }
        oracle(checkpointIndex > 0) { "der Prüfpunkt folgt einem vorhandenen Kopf" }
        val priorHead = remaining[checkpointIndex - 1].event
        oracle(checkpoint != null && checkpoint.tenantId == ContractTenants.A && checkpoint.sequence == 1L &&
            checkpoint.headAuditId == priorHead.draft.auditId && checkpoint.headHash == priorHead.eventHash &&
            checkpoint.anchorHash == expectedAnchor && checkpoint.signedAt == auditTime) {
            "Prüfpunkt nennt den Kopf vor seinem Append und den Hash des entfernten Vorgängers"
        }
        return remaining[checkpointIndex].event.draft.auditId
    }

    private fun checkPostCommit(report: RetentionReport, remaining: List<AuditRecord>, checkpointId: UUID) {
        val verification = report.verification
        oracle(verification != null && verification.tenantId == ContractTenants.A &&
            verification.result == VerificationResult.OK && verification.findings.isEmpty() &&
            verification.checkedFromAuditId == remaining.first().event.draft.auditId &&
            verification.checkedToAuditId == remaining.last().event.draft.auditId &&
            verification.unprotectedFromAuditId == checkpointId) {
            "der Bericht prüft den festgeschriebenen Bestand"
        }
    }

    private fun signingUnavailable(subject: AuditRetentionSubject) = with(subject) {
        fixture.start()
        val expired = fixture.append(auditDraft(1, auditA, monthsAgo(26)), monthsAgo(25), archived = true)
        val young = fixture.append(auditDraft(2, auditA, monthsAgo(2)), monthsAgo(1))
        fixture.setSigningAvailable(auditA, false)
        val report = port.run(ContractTenants.A)
        val remaining = fixture.chain(auditA)
        oracle(report.finding == RetentionFinding.CHECKPOINT_SIGNING_UNAVAILABLE && report.removed == 0L &&
            report.archived == 0L && fixture.archive(auditA) == listOf(expired) &&
            remaining.take(2) == listOf(expired, young) && fixture.checkpoints(auditA).isEmpty()) {
            "ohne Signatur bleibt der abgelaufene Anfang erhalten"
        }
        oracle(remaining != listOf(expired, young) || report.verification == null) {
            "ohne Commit fehlt die nachgelagerte Prüfung"
        }
    }

    private fun scopes(subject: AuditRetentionSubject) = with(subject) {
        fixture.retention(auditTime, ONLINE_MONTHS, ARCHIVE_MONTHS)
        fixture.tenant(ContractTenants.A, TenantState.SUSPENDED)
        fixture.tenant(ContractTenants.B, TenantState.DELETED)
        val suspended = fixture.append(auditDraft(1, auditA, monthsAgo(14)), monthsAgo(13))
        fixture.append(auditDraft(2, auditB, monthsAgo(26)), monthsAgo(25), archived = true)
        val lastCheckpoint = fixture.appendCheckpoint(auditB, monthsAgo(25).plusSeconds(1), archived = true)
        val installed = fixture.append(auditDraft(3, auditInstallation, monthsAgo(14)), monthsAgo(13))
        val beforeRemoved = fixture.chain(auditB)
        val installation = port.runInstallation()
        oracle(installation.archived == 1L && installation.removed == 0L &&
            installation.verification?.result == VerificationResult.OK && installation.verification?.tenantId == null &&
            fixture.archive(auditInstallation) == listOf(installed) && fixture.chain(auditA) == listOf(suspended) &&
            fixture.chain(auditB) == beforeRemoved) { "Installationslauf führt allein seine Kette über" }
        checkDeletedChain(beforeRemoved.size, lastCheckpoint.sequence)
        val a = port.run(ContractTenants.A)
        oracle(a.archived == 1L && a.verification?.tenantId == ContractTenants.A &&
            fixture.archive(auditA) == listOf(suspended)) { "Aufbewahrung bleibt bei Sperrung zulässig" }
        expectCode(ErrorCode.TENANT_UNKNOWN, "nie angelegter Mandant") { port.run(TenantId("audit-unknown")) }
    }
    private fun AuditRetentionSubject.checkDeletedChain(priorSize: Int, sequence: Long) {
        val b = port.run(ContractTenants.B)
        oracle(b.archived == 0L && b.removed == priorSize.toLong() &&
            b.verification == null && fixture.chain(auditB).isEmpty() && fixture.checkpoints(auditB).isEmpty()) {
            "entfernte Kette hat keine Prüfpunkte und keinen Prüfbericht"
        }
        val removed = fixture.chain(auditInstallation).map { it.event.draft }
            .filter { it.action == "AUDIT_CHAIN_REMOVED" }
        oracle(removed.size == 1 && removed.single().objectRef ==
            ObjectRef("AUDIT_CHAIN", null, ContractTenants.B.value, sequence) &&
            removed.single().actor == Actor("system", "audit-retention") && removed.single().outcome == "EXECUTED" &&
            removed.single().tenantId == null &&
            removed.single().installationId == AuditLogContract.INSTALLATION) {
            "die Installation hält die Entfernung des Mandanten fest"
        }
    }

}
