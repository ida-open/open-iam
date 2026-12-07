package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Duration
import java.time.Instant

/** Der Aufbau setzt die Zustände der Mandanten und liest die festgeschriebenen Ketten unabhängig vom Driving Port. */
interface AuditDrivingFixture : AuditReader {
    fun tenant(tenantId: TenantId, state: TenantState)
}

/** Aufbau existierender Ereignisse mit getrenntem Commit-Zeitpunkt und beobachtbarer Archivlage. */
interface AuditRecordFixture : AuditDrivingFixture {
    /** Fügt [draft] am Kettenkopf an; bereits überführte Ereignisse bilden den Anfang der Kette. */
    fun append(draft: AuditEventDraft, committedAt: Instant, archived: Boolean = false): AuditRecord

    /** Liefert den festgeschriebenen Archivteil unmittelbar aus dem Speicher. */
    fun archive(scope: TransactionScope): List<AuditRecord>
}

internal val auditA = TransactionScope.Tenant(ContractTenants.A)
internal val auditB = TransactionScope.Tenant(ContractTenants.B)
internal val auditInstallation = TransactionScope.Installation
internal val auditTime: Instant = Instant.parse("2033-01-02T03:04:05Z")
internal val auditArchiveTime: Instant = auditTime.minus(Duration.ofDays(500))

internal fun AuditDrivingFixture.activeTenants() {
    tenant(ContractTenants.A, TenantState.ACTIVE)
    tenant(ContractTenants.B, TenantState.ACTIVE)
}

internal fun TransactionScope.auditTenant() = (this as? TransactionScope.Tenant)?.tenantId

internal fun auditDraft(number: Long, scope: TransactionScope, occurredAt: Instant = auditTime): AuditEventDraft {
    val installation = scope == auditInstallation
    return AuditEventDraft(
        tenantId = scope.auditTenant(),
        auditId = contractId(number),
        actor = Actor("https://idp.example", "audit-fixture"),
        action = if (installation) "ISSUER_TENANT_REJECTED" else "OBJECT_CREATE",
        objectRef = if (installation) ObjectRef("TENANT", null, ContractTenants.A.value, null)
        else ObjectRef("OBJECT", "contract-object", contractId(number).toString(), 1),
        occurredAt = occurredAt,
        correlationId = contractId(number + 100_000).toString(),
        outcome = if (installation) "REJECTED" else "EXECUTED",
        reasonCode = "ACCESS_DENIED".takeIf { installation },
        installationId = AuditLogContract.INSTALLATION.takeIf { installation },
    )
}
