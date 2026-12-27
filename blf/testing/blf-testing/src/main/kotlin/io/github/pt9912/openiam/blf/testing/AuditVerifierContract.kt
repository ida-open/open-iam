package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerifier
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Finding
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.FindingSeverity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.VerificationResult
import java.time.Duration
import java.time.Instant

/** Persistierte Prüfpunkte, unabhängig vom Betreiber-Port lesbar. */
interface AuditCheckpointFixture : AuditRecordFixture {
    /** Erzeugt einen signierten Prüfpunkt samt Audit-Ereignis. [head] ersetzt im Fehleraufbau den ermittelten Kopf. */
    fun appendCheckpoint(
        scope: TransactionScope, signedAt: Instant, head: AuditHead? = null, archived: Boolean = false,
    ): AuditCheckpoint

    fun checkpoints(scope: TransactionScope): List<AuditCheckpoint>
}

/** Die Fehlerinjektionen setzen Prüfdaten oder Verfügbarkeit der Schlüssel vor dem Aufruf. */
interface FixtureAuditVerifier : AuditCheckpointFixture {
    /** Lässt den jüngsten Prüfpunkt und alle Ereignisse hinter seinem geschützten Kopf fehlen. */
    fun loseLatestCheckpointAndTail(scope: TransactionScope)

    fun setVerificationKeysLoaded(scope: TransactionScope, loaded: Boolean)
}

class AuditVerifierSubject(val port: AuditVerifier, val fixture: FixtureAuditVerifier)

/** Betreiberprüfung einer Mandanten- oder Installationskette (SPEC-222 Nr. 4 und SPEC-482). */
object AuditVerifierContract {
    const val PORT_ID = "audit-verifier"

    fun run(adapterId: String, factory: () -> AuditVerifierSubject): ContractReport = runCases(PORT_ID, adapterId,
        factory, listOf(ContractCase("AVR-SC-01", ::scopes), ContractCase("AVR-SC-02", ::findings)
                .partial("Kopfversatz, fehlender jüngster Prüfpunkt und CHECKPOINT_OVERDUE als NOTICE. " +
                    "Weitere Befundursachen und der Exit der Prüfoperation bleiben offen."),
            ContractCase("AVR-SC-03", ::notExecuted),
            ContractCase("AVR-SC-04", ::missingTenant)))

    /** Nur die Installation meldet die Kette ohne Mandantensatz. */
    private fun missingTenant(subject: AuditVerifierSubject) = with(subject) {
        fixture.tenant(ContractTenants.A, TenantState.SUSPENDED)
        fixture.tenant(ContractTenants.B, TenantState.DELETED)
        val active = TransactionScope.Tenant(TenantId("audit-active"))
        fixture.tenant(active.tenantId, TenantState.ACTIVE)
        val missing = TransactionScope.Tenant(TenantId("audit-missing"))
        val known = listOf(auditA, auditB, active)
        (known + missing).forEachIndexed { index, scope ->
            fixture.append(auditDraft(index + 1L, scope), auditTime)
        }
        val report = verify(auditInstallation, null)
        val expected = Finding(FindingCode.TENANT_RECORD_MISSING, tenantId = missing.tenantId)
        oracle(report.result == VerificationResult.FINDINGS && report.findings == listOf(expected)) {
            "Allein die Kette ohne Mandantensatz ergibt einen Manipulationsbefund"
        }
        expectCode(ErrorCode.TENANT_UNKNOWN, "Kette ohne Mandantensatz") { verify(missing, null) }
        for (scope in known) {
            oracle(verify(scope, null).result == VerificationResult.OK) { "Geführte Kette ist intakt" }
        }
    }

    private data class VerificationProbe(
        val scope: TransactionScope, val first: AuditRecord, val last: AuditRecord, val unprotected: AuditRecord,
        val sequence: Long,
    )

    private fun scopes(subject: AuditVerifierSubject) = with(subject) {
        fixture.tenant(ContractTenants.A, TenantState.SUSPENDED)
        fixture.tenant(ContractTenants.B, TenantState.DELETED)
        val active = TenantId("audit-active")
        fixture.tenant(active, TenantState.ACTIVE)
        val scopes = listOf(auditA, auditB, TransactionScope.Tenant(active), auditInstallation)
        val probes = scopes.mapIndexed { index, scope ->
            val number = (index + 1L) * 10
            val first = fixture.append(auditDraft(number, scope, auditArchiveTime), auditArchiveTime, archived = true)
            val checkpoint = fixture.appendCheckpoint(scope, auditTime.plusSeconds(1))
            val unprotected = fixture.chain(scope).last()
            val last = if (scope == auditB) unprotected else fixture.append(auditDraft(number + 1, scope),
                auditTime.plusSeconds(2))
            VerificationProbe(scope, first, last, unprotected, checkpoint.sequence)
        }
        probes.forEach { probe -> checkHealthy(verify(probe.scope, probe.sequence), probe) }
        expectCode(ErrorCode.TENANT_UNKNOWN, "nie angelegter Mandant") {
            port.verifyChain(TenantId("audit-unknown"), null)
        }
    }

    private fun checkHealthy(report: ChainVerification, probe: VerificationProbe) {
        oracle(report.tenantId == probe.scope.auditTenant() && report.result == VerificationResult.OK &&
            report.findings.isEmpty()) { "eigene intakte Kette und ihr Geltungsraum" }
        oracle(report.checkedFromAuditId == probe.first.event.draft.auditId &&
            report.checkedToAuditId == probe.last.event.draft.auditId &&
            report.unprotectedFromAuditId == probe.unprotected.event.draft.auditId) {
            "Prüfbereich und ungeschützter Anfang"
        }
    }

    private fun findings(subject: AuditVerifierSubject) = with(subject) {
        fixture.activeTenants()
        fixture.append(auditDraft(1, auditA), auditTime)
        val latest = fixture.append(auditDraft(2, auditA), auditTime.plusSeconds(1))
        val signedWrongHead = fixture.appendCheckpoint(auditA, auditTime.plusSeconds(2),
            AuditHead(latest.event.draft.auditId, latest.event.previousHash))
        val report = verify(auditA, signedWrongHead.sequence)
        report.checkManipulation(ContractTenants.A, FindingCode.CHECKPOINT_HEAD_MISMATCH)
        oracle(verify(auditInstallation, null).findings.isEmpty()) { "der Befund bleibt in der betroffenen Kette" }
        fixture.append(auditDraft(3, auditB), auditTime)
        fixture.appendCheckpoint(auditB, auditTime.plusSeconds(1))
        val retained = fixture.chain(auditB)
        val retainedCheckpoints = fixture.checkpoints(auditB)
        val newest = fixture.appendCheckpoint(auditB, auditTime.plusSeconds(2))
        fixture.append(auditDraft(4, auditB), auditTime.plusSeconds(3))
        fixture.loseLatestCheckpointAndTail(auditB)
        oracle(fixture.chain(auditB) == retained && fixture.checkpoints(auditB) == retainedCheckpoints) {
            "der jüngste Prüfpunkt und sein nachfolgender Kettenteil fehlen im Bestand"
        }
        oracle(verify(auditB, null).result == VerificationResult.OK) {
            "ohne bekannte Sequenz fehlt der Beleg der Kürzung"
        }
        verify(auditB, newest.sequence).checkManipulation(ContractTenants.B, FindingCode.CHECKPOINT_NEWEST_MISSING)
        checkOverdueCheckpoint()
    }

    private fun AuditVerifierSubject.checkOverdueCheckpoint() {
        fixture.append(auditDraft(5, auditInstallation), auditTime)
        val first = fixture.appendCheckpoint(auditInstallation, auditTime.plusSeconds(1))
        oracle(verify(auditInstallation, first.sequence).result == VerificationResult.OK) {
            "der einzige gültige Prüfpunkt hinterlässt keinen Befund"
        }
        val overdueAt = first.signedAt.plus(Duration.ofHours(24)).plusSeconds(1)
        val last = fixture.appendCheckpoint(auditInstallation, overdueAt)
        val report = verify(auditInstallation, last.sequence)
        oracle(report.tenantId == null && report.result == VerificationResult.FINDINGS &&
            report.findings.map { it.code to it.severity } ==
            listOf(FindingCode.CHECKPOINT_OVERDUE to FindingSeverity.NOTICE)) {
            "der nachgeholte gültige Prüfpunkt ergibt FINDINGS mit genau einem CHECKPOINT_OVERDUE als NOTICE"
        }
    }

    private fun ChainVerification.checkManipulation(tenant: TenantId, code: FindingCode) {
        oracle(tenantId == tenant && result == VerificationResult.FINDINGS &&
            findings.map { it.code to it.severity } == listOf(code to FindingSeverity.MANIPULATION)) {
            "erwartet wird genau $code als Manipulation im betroffenen Mandanten"
        }
    }

    private fun notExecuted(subject: AuditVerifierSubject) = with(subject) {
        fixture.activeTenants()
        fixture.append(auditDraft(1, auditA), auditTime)
        val checkpoint = fixture.appendCheckpoint(auditA, auditTime.plusSeconds(1))
        fixture.setVerificationKeysLoaded(auditA, false)
        val expected = ChainVerification(ContractTenants.A, VerificationResult.NOT_EXECUTED)
        oracle(verify(auditA, checkpoint.sequence) == expected) {
            "nicht geladene Schlüssel lassen die Prüfung mit leerer Befundmenge und ohne Grenzen aus"
        }
        fixture.setVerificationKeysLoaded(auditA, true)
        oracle(verify(auditA, checkpoint.sequence).result == VerificationResult.OK) { "Prüfung mit geladenem Bestand" }
    }

    private fun AuditVerifierSubject.verify(scope: TransactionScope, lastKnown: Long?): ChainVerification =
        if (scope is TransactionScope.Tenant) port.verifyChain(scope.tenantId, lastKnown)
        else port.verifyInstallationChain(lastKnown)
}
